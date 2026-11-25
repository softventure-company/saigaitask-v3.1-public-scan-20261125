package jp.ecom_plat.saigaitask.service;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.ResourceBundle;

import jakarta.annotation.Resource;
import jakarta.servlet.ServletContext;

import org.apache.log4j.Logger;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

import jp.ecom_plat.map.db.MapDB;
import jp.ecom_plat.saigaitask.dto.LoginDataDto;
import jp.ecom_plat.saigaitask.dto.MapInitDto;
import jp.ecom_plat.saigaitask.dto.MapInitDto.JSONLayerInfo;
import jp.ecom_plat.saigaitask.dto.MapInitDto.MapInitConfig;
import jp.ecom_plat.saigaitask.dto.PageDto;
import jp.ecom_plat.saigaitask.entity.db.AimapquestionData;
import jp.ecom_plat.saigaitask.entity.db.MapmasterInfo;
import jp.ecom_plat.saigaitask.entity.db.TrackData;
import jp.ecom_plat.saigaitask.entity.db.TrackmapInfo;
import jp.ecom_plat.saigaitask.service.db.AimapquestionDataService;
import jp.ecom_plat.saigaitask.service.db.MapmasterInfoService;
import jp.ecom_plat.saigaitask.service.db.TrackDataService;
import jp.ecom_plat.saigaitask.service.db.TrackmapInfoService;
import jp.ecom_plat.saigaitask.service.ecommap.MapService;


@Service
public class CopilotMapService {
	@Resource protected LoginDataDto loginDataDto;
	@Resource protected PageDto pageDto;
	@Resource protected AimapquestionDataService aimapquestionDataService;
	@Resource protected MapmasterInfoService mapmasterInfoService;
	@Resource protected TrackDataService trackDataService;
	@Resource protected TrackmapInfoService trackmapInfoService;
	@Resource protected MapService mapService;

	Logger logger = Logger.getLogger(CopilotMapService.class);

	public Map<String, Object> load(Long questionId, ServletContext context) throws IOException {
		AimapquestionData question = aimapquestionDataService.findById(questionId);
		if (question == null || !Objects.equals(question.localgovinfoid, loginDataDto.getLocalgovinfoid())) {
			logger.error("Question not found or does not belong to the current local government.");
		}
		long trackId = question.trackdataid == null ? 0L : question.trackdataid;
		if (trackId != loginDataDto.getTrackdataid()) {
			logger.error("Track ID does not match the current user's track data ID.");
		}
		if (!"Completed".equals(question.status) || question.questiontime == null) {
			logger.error("The map result is not ready.");
		}

		TrackData track = trackId > 0 ? trackDataService.findById(trackId) : null;
		long mapId;
		if (trackId > 0) {
			if (track == null || track.trackmapinfoid == null) {
				logger.error("Disaster map not found.");
				return null;
			}
			TrackmapInfo trackMap = trackmapInfoService.findByIdLeftJoinNotDeletedTrackDatas(track.trackmapinfoid);
			if (trackMap == null) {
				logger.error("Disaster map not found.");
				return null;
			}
			mapId = trackMap.mapid;
		} else {
			MapmasterInfo master = mapmasterInfoService.findByLocalgovInfoId(question.localgovinfoid);
			if (master == null) {
				logger.error("Map master not found.");
				return null;
			}
			mapId = master.mapid;
		}

		pageDto.setDefault();
		pageDto.setTrackData(track);
		MapInitDto init = new MapInitDto();
		boolean training = track != null && track.isTraining();
		mapService.loadLayerInfos(mapId, null, init, null, null, training, false);
		if (init.baseLayerInfos.isEmpty() && trackId > 0) {
			MapmasterInfo master = mapmasterInfoService.findByLocalgovInfoId(question.localgovinfoid);
			if (master != null && master.mapid != mapId) {
				MapInitDto masterInit = new MapInitDto();
				mapService.loadLayerInfos(master.mapid, null, masterInit, null, null, training, false);
				init.baseLayerInfos.addAll(masterInit.baseLayerInfos);
			}
		}
		Map<String, JSONLayerInfo> availableLayers = init.getJSONLayerInfoMap();
		MapInitConfig config = new MapInitConfig();
		JSONArray layers = new JSONArray();
		JSONArray missingLayers = new JSONArray();

		String date = question.questiontime.toLocalDateTime().toLocalDate().format(DateTimeFormatter.BASIC_ISO_DATE);
		String path = context.getRealPath("/WEB-INF/data/" + question.localgovinfoid + "/aimap/" + date + "/" + question.id);
		if (path == null) {
			logger.error("Map result directory unavailable.");
			return null;
		}
		File[] files = new File(path).listFiles((directory, name) -> name.endsWith(".geojson"));
		if (files != null) {
			Arrays.sort(files, (left, right) -> left.getName().compareTo(right.getName()));
			for (File file : files) {
				String layerId = file.getName().substring(0, file.getName().length() - ".geojson".length());
				JSONObject geojson = new JSONObject(Files.readString(file.toPath(), StandardCharsets.UTF_8));
				if (!"FeatureCollection".equals(geojson.optString("type")) || geojson.optJSONArray("features") == null) continue;
				if (geojson.getJSONArray("features").length() == 0) continue;
				if (!availableLayers.containsKey(layerId)) {
					missingLayers.put(layerId);
					continue;
				}
				config.layerIds.add(layerId);
				config.hiddenLayerIds.add(layerId);
				config.expandLayerIds.add(layerId);
				if (loginDataDto.isEdiable()) {
					config.editableLayerIds.add(layerId);
				}
				layers.put(new JSONObject().put("layerId", layerId).put("geojson", geojson));
			}
		}
		boolean visibleBackground = false;
		for (JSONLayerInfo background : init.baseLayerInfos) {
			config.layerIds.add(background.layerId);
			if (visibleBackground) config.hiddenLayerIds.add(background.layerId);
			visibleBackground = true;
		}
		config.config(init, false);
		JSONObject options = mapService.getInitData(init, null);
		JSONArray mapLayers = options.getJSONObject("mapInfo").getJSONArray("MapLayerInfo");
		for (JSONLayerInfo background : init.baseLayerInfos) {
			boolean included = false;
			for (int layerIndex = 0; layerIndex < mapLayers.length(); layerIndex++) {
				if (background.layerId.equals(mapLayers.getJSONObject(layerIndex).getString("layerId"))) {
					included = true;
					break;
				}
			}
			if (!included) {
				mapLayers.put(new JSONObject()
						.put("layerId", background.layerId)
						.put("opacity", background.mapLayerInfo.opacity)
						.put("closed", background.mapLayerInfo.closed));
			}
		}
		ResourceBundle paths = ResourceBundle.getBundle("PathInfo", Locale.getDefault());
		String wfsUrl = paths.getString("GEOSERVER_WFS");
		if (!wfsUrl.isEmpty()) {
			if (!wfsUrl.startsWith("http")) wfsUrl = paths.getString("LOCAL_ROOT_URL") + wfsUrl;
			options.put("wfsURL", wfsUrl);
		}
		options.put("copilotGeoJsonLayers", layers);
		options.put("questionText", question.questiontext);
		options.put("missingLayers", missingLayers);
		options.put("training", training);
		options.put("standalone", true);
		options.put("coordinateDecimal", loginDataDto.getLocalgovInfo().coordinatedecimal);
		options.put("geocoder", loginDataDto.getGeocoder());
		options.put("googleMapsApiUrl", getGoogleMapsApiUrl());
		Map<String, Object> model = new HashMap<>();
		model.put("questionId", question.id);
		model.put("questionText", question.questiontext);
		model.put("copilotMapOptions", options.toString());
		return model;
	}

	public String getGoogleMapsApiUrl() {
		try {
			String googleClientId = MapDB.getMapDB().getOption("GOOGLE_CLIENT_ID");
			String googleApiKey = MapDB.getMapDB().getOption("GOOGLE_API_KEY");
			UriComponentsBuilder googleMapsUrl = UriComponentsBuilder.fromUriString("https://maps.googleapis.com/maps/api/js")
					.queryParam("region", "JP");
			if (googleClientId != null && !googleClientId.trim().isEmpty()) {
				googleMapsUrl.queryParam("client", googleClientId.trim());
			} else if (googleApiKey != null && !googleApiKey.trim().isEmpty()) {
				googleMapsUrl.queryParam("key", googleApiKey.trim());
			}
			return googleMapsUrl.build().encode().toUriString();
		} catch (Exception exception) {
			org.apache.logging.log4j.LogManager.getLogger(CopilotMapService.class)
					.warn("Google Maps configuration could not be loaded.", exception);
		}
		return null;
	}
}