package jp.ecom_plat.saigaitask.service;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Vector;

import jakarta.annotation.Resource;
import jakarta.servlet.ServletContext;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONArray;
import org.json.JSONObject;
import org.locationtech.jts.geom.LineString;
import org.locationtech.jts.geom.MultiLineString;
import org.locationtech.jts.geom.MultiPoint;
import org.locationtech.jts.geom.MultiPolygon;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.Polygon;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import jp.ecom_plat.saigaitask.entity.db.TablemasterInfo;
import jp.ecom_plat.saigaitask.entity.db.TrackData;
import jp.ecom_plat.map.db.AttrInfo;
import jp.ecom_plat.map.db.FeatureDB;
import jp.ecom_plat.map.db.FeatureDBWriter;
import jp.ecom_plat.map.db.FeatureResult;
import jp.ecom_plat.map.db.FeatureResultList;
import jp.ecom_plat.map.db.LayerInfo;
import jp.ecom_plat.map.db.MapDB;
import jp.ecom_plat.map.db.UserInfo;
import jp.ecom_plat.map.db.writer.FeatureGeoJSONWriter;
import jp.ecom_plat.saigaitask.dto.LoginDataDto;
import jp.ecom_plat.saigaitask.dto.SlimerDto;
import jp.ecom_plat.saigaitask.entity.db.AimapquestionData;
import jp.ecom_plat.saigaitask.entity.db.AipromptmngInfo;
import jp.ecom_plat.saigaitask.entity.db.MapmasterInfo;
import jp.ecom_plat.saigaitask.entity.db.TrackmapInfo;
import jp.ecom_plat.saigaitask.service.db.AimapquestionDataService;
import jp.ecom_plat.saigaitask.service.db.AipromptmngInfoService;
import jp.ecom_plat.saigaitask.service.db.MapmasterInfoService;
import jp.ecom_plat.saigaitask.service.db.TablemasterInfoService;
import jp.ecom_plat.saigaitask.service.db.TrackDataService;
import jp.ecom_plat.saigaitask.service.db.TrackmapInfoService;
import jp.ecom_plat.saigaitask.service.ecommap.FileUploadService;
import jp.ecom_plat.saigaitask.service.ecommap.MapService;
import jp.ecom_plat.saigaitask.util.Config;

@Service
@org.springframework.stereotype.Repository
public class AskGeminiService {
	Logger logger = LogManager.getLogger(AskGeminiService.class);
	private static final Logger aiThoughtLogger = LogManager.getLogger("saigaitask-ai");
	private final RestTemplate restTemplate = new RestTemplate();

	private static String apiKey = Config.getString("gemini.api.key");
	private static String apiUrl = Config.getString("gemini.api.url");
	private static String layerConfidenceThresholdString = Config.getString("gemini.layer.confidence.threshold");
	private static String attrConfidenceThresholdString = Config.getString("gemini.attr.confidence.threshold");
	private static String findGeometryString = Config.getString("gemini.find.geometry");
	private static String raisedbynameAttr = Config.getString("gemini.raisedbyname.attr");
	private static String contentAttr = Config.getString("gemini.content.attr");
	private static final String ACTION = "action";
	private static final String CHECK_DISPLAY = "checkDisplay";
	private static final String DATA_EXP = "dataExp";
	private static final String NAME = "name";
	private static final String PROPERTIES = "properties";
	private static final String GEOMETRY = "geometry";
	private static final String GEOMETRIES = "geometries";
	private static final String TYPE = "type";
	private static final String FEATURES = "features";
	private static final String COORDINATES = "coordinates";
	private static final String DATATYPE = "dataType";
	private static final String FEATUREID = "featureid";
	private static final String LAYER_ID = "layerId";
	private static final String DISPLAY_ATTRIBUTES = "displayAttributes";
	private static final String DISTANCE_FROM_REPORT_M = "distanceFromReportM";
	private static final String CODE = "code";
	private static final String CONFIDENCE = "confidence";
	private static final String MAX_LENGTH = "maxLength";
	private static final String NULLABLE = "nullable";
	private static final String SELECTOPTIONS = "selectOptions";
	private static final String VALUE = "value";
	private static final String LAYERS = "layers";
	private static final String UPDATED_ATTRIBUTES = "updatedAttributes";
	private static final String TARGET_FEATURE_ID = "targetFeatureId";
	private static final String _UUID = "_uuid";
	private static final String USAGEMETADATA = "usageMetadata";
	private static final int JUDGE_LAYER = 1;
	private static final int JUDGE_REGIST = 2;
	private static final int JUDGE_ATTR = 3;
	private static final int JUDGE_DOWNSTREAM = 4;

	@Resource 
	protected ObjectMapper mapper;
	@Resource
	protected TablemasterInfoService tablemasterInfoService;
	@Resource
	protected AipromptmngInfoService aipromptmngInfoService;
	@Resource
	protected AimapquestionDataService aimapquestionDataService;
	@Resource
	protected AsyncUpcsvService asyncUpcsvService;
	@Resource
	protected MapService mapService;
	@Resource
	protected TrackDataService trackDataService;
	@Resource
	protected MapmasterInfoService mapmasterInfoService;
	@Resource
	protected TrackmapInfoService trackmapInfoService;
	@Resource
	protected FileUploadService fileUploadService;

	// 前段処理
	// X-ICSのtimer処理から呼び出すので、リクエストスコープの扱いに注意
	public void askMaplayer(List<UUID> uuidList,LoginDataDto loginDataDto) {
		askMaplayer(uuidList, loginDataDto.getLocalgovinfoid(), loginDataDto.getEcomUser(), loginDataDto.getLoginName(), loginDataDto.getTrackdataid());
	}

	//テスト用
	@Async
	public void askMaplayerAsync(List<UUID> uuidList, long localgovinfoid, String ecomUser, String loginName,long trackdataid) {
		askMaplayer(uuidList, localgovinfoid, ecomUser, loginName, trackdataid);
	}

	private void askMaplayer(List<UUID> uuidList, long localgovinfoid, String ecomUser, String loginName, long trackdataid) {
		boolean otherLayerRegist = false;
		String otherLayerId = "";
		MapDB mapDB = MapDB.getMapDB();
		JsonNode attrAnswer = null;
		boolean isTraining = false;
		UserInfo userInfo = mapDB.getAuthIdUserInfo(ecomUser);
		double layerConfidenceThreshold = StringUtils.hasLength(layerConfidenceThresholdString) ? Double.parseDouble(layerConfidenceThresholdString) : 0;
		double attrConfidenceThreshold = StringUtils.hasLength(attrConfidenceThresholdString) ? Double.parseDouble(attrConfidenceThresholdString) : 0;
		int findGeometry = StringUtils.hasLength(findGeometryString) ? Integer.parseInt(findGeometryString) : 50; // デフォルトは50
		logger.info("started UpStream at : {}",LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss")));
		if(trackdataid!=0L) {
			logger.info("Fetching track data for trackdataid: " + trackdataid);
			TrackData trackData = trackDataService.findById(trackdataid);
			isTraining = trackData!= null&&trackData.trainingplandataid!=null && trackData.trainingplandataid > 0;
		}
		logger.info("isTraining: " + isTraining);
		for (UUID uuid : uuidList) {
			String loginfo = localgovinfoid + ":" + uuid + ":" + loginName;
			try {
				String registGeoJson = null;
				String sourceLayerId = null;
				List<TablemasterInfo> firstLayerNames = tablemasterInfoService.findByAiflagtype(1, localgovinfoid);
				if(firstLayerNames == null || firstLayerNames.isEmpty()) {
					logger.debug(loginfo + " No first layer names found.");
					break;
				}
				// 一次レイヤからuuidに合うGeoJsonを取得
				for (TablemasterInfo layer : firstLayerNames) {
					String layerId = isTraining ? layer.traininglayerid : layer.layerid;
					String candidateGeoJson = getGeoJsonFromLayer(layerId, uuid);
					if (StringUtils.hasLength(candidateGeoJson)) {
						registGeoJson = candidateGeoJson;
						sourceLayerId = layerId;
						break;
					}
				}
				if(registGeoJson == null || registGeoJson.isEmpty()){
					logger.warn("result: " + loginfo + " No GeoJson found for UUID: " + uuid);
					continue;
				}
				JsonNode registGeoJsonNode = mapper.readTree(registGeoJson);
				// GeoJSONから必要な情報を抽出する
				String raisedbyname = registGeoJsonNode.path(PROPERTIES).path(raisedbynameAttr) != null
						? registGeoJsonNode.path(PROPERTIES).path(raisedbynameAttr).asText()
						: "";
				String content = registGeoJsonNode.path(PROPERTIES).path(contentAttr).asText();
				double lon = registGeoJsonNode.path(GEOMETRY).path(COORDINATES).get(0).asDouble();
				double lat = registGeoJsonNode.path(GEOMETRY).path(COORDINATES).get(1).asDouble();
				JsonNode geometry = registGeoJsonNode.path(GEOMETRY);
				JsonNode point = geometry.path(COORDINATES);
				String wkt = String.format("POINT(%s %s)", point.get(0).asDouble(), point.get(1).asDouble());
				// AI判定対象レイヤをリスト化
				StringBuilder sb = new StringBuilder();
				List<TablemasterInfo> aiLayers = tablemasterInfoService.findByAiflagtype(2, localgovinfoid);
				String selectLayerName = "";
				for (TablemasterInfo layer : aiLayers) {
					selectLayerName = layer.layerid;
					if(isTraining) {
						selectLayerName = layer.traininglayerid;
					}
					sb.append(selectLayerName).append(": ").append(layer.name).append("\r\n");
				}
				String layerDefinitions = sb.toString();
				// 該当レイヤーをAIに質問文の組み立て
				String questionSentence = makeQuestionSentence(content, JUDGE_LAYER, layerDefinitions, null, localgovinfoid,
						raisedbyname, null, registGeoJson);
				// Gemini APIに質問して回答を得る
				JsonNode layerAnswer = geminiAsk(questionSentence, uuid.toString(), "", JUDGE_LAYER);
				JsonNode layers = layerAnswer.get(LAYERS);				
				List<String> tableNames = new ArrayList<>();
				for (JsonNode layer : layers) {
					String tableName = layer.path(CODE).asText();
					double layerConidence = layer.path(CONFIDENCE).asDouble();
					// レイヤーの信頼度が閾値未満、またはレイヤ判定で何も判定されなかったの場合の処理
					if(layerConidence >= layerConfidenceThreshold){
						tableNames.add(tableName);
					}
				}
				if(tableNames.size() == 0){
					List<TablemasterInfo> otherLayers = tablemasterInfoService.findByAiflagtype(3, localgovinfoid);
					for (TablemasterInfo otherLayer : otherLayers) {
						logger.debug("Other layer: " + otherLayer.layerid);
						otherLayerId = otherLayer.layerid;
						if(isTraining) otherLayerId = otherLayer.traininglayerid;
					}
					// その他レイヤ未設定の場合
					if(otherLayerId == null || otherLayerId.isEmpty()) {
						logger.info("result: " + loginfo + " No other layer found for localgovinfoid: " + localgovinfoid);
						continue;
					}
					tableNames.add(otherLayerId);
					logger.debug(loginfo + " No layers found, adding other layer: " + otherLayerId);
				}
				for (String tableName : tableNames) {
					// その他レイヤであれば地物判定せず、新規登録のみの処理
					if(tableName.equals(otherLayerId)){
						LayerInfo layerInfo = mapDB.getLayerInfo(otherLayerId);
						if (layerInfo == null || otherLayerRegist){
							logger.debug("result: " + loginfo + " LayerInfo is null or otherLayerRegist is true, skipping layer: " + otherLayerId);
							continue;
						}
						// レイヤーのジオメトリタイプを取得
						String geometryType = layerInfo.getGeometryType();
						ArrayNode definitions = createAttributeDefinitions(layerInfo);
						// 新規地物登録する場合の処理またはどこのレイヤにも属さない場合の地物をその他レイヤに登録する処理
						insertNewFeature(userInfo, otherLayerId, wkt, content, localgovinfoid, raisedbyname, definitions, registGeoJson, uuid, geometryType, lon, lat, layerInfo, loginName, sourceLayerId, trackdataid);
						otherLayerRegist = true;
						logger.info("result: " + loginfo + " Inserting new feature into other layer: " + otherLayerId);
						continue;
					}
					logger.debug(loginfo + " Processing layer: " + tableName);
					LayerInfo layerInfo = mapDB.getLayerInfo(tableName);
					if (layerInfo == null){
						logger.warn("result: " + loginfo + " LayerInfo is null for layer: " + tableName);
						continue;
					}
					// レイヤーのジオメトリタイプを取得
					String geometryType = layerInfo.getGeometryType();
					// 近辺検索
					ByteArrayOutputStream bos = new ByteArrayOutputStream();
					FeatureGeoJSONWriter jsonWriter = new FeatureGeoJSONWriter(bos, "");
					FeatureDBWriter dbWriter = new FeatureDBWriter(jsonWriter);
					dbWriter.writeDistance(null, 0L, layerInfo, lon, lat, findGeometry, null, 0, 0,
							null);
					bos.flush();
					JsonNode geoJsonNode = mapper.readTree(bos.toString(StandardCharsets.UTF_8));
					// 各地物に登録位置からの距離(m)を付与し、近い順に並べ替える
					addDistanceAndSort(geoJsonNode, layerInfo, lon, lat, findGeometry);
					String geoJson = geoJsonNode.toString();
					logger.info("result: " + loginfo + " GeoJSON for layer " + tableName + ": " + geoJson);
					// AIにレイヤ定義文字列を渡すために、レイヤ名とgeoJsonを結合して文字列化する
					String layerDefinition = "Layer: " + tableName + "\n" + "geoJson: " + geoJson;
					// ここで地物判定のプロンプト文を作成する
					questionSentence = makeQuestionSentence(content, JUDGE_REGIST, layerDefinition, null, localgovinfoid, raisedbyname, null, registGeoJson);
					JsonNode featureAnswer = geminiAsk(questionSentence, uuid.toString(), tableName, JUDGE_REGIST);
					String actionStr = featureAnswer.path(ACTION).asText();
					ArrayNode definitions = createAttributeDefinitions(layerInfo);
					// 地物の属性を更新する場合
					if ("update".equals(actionStr)) {
						String targetFeatureId = featureAnswer.path(TARGET_FEATURE_ID).asText();
						String targetDefinition = null;
						for (JsonNode feature : geoJsonNode.path(FEATURES)) {
							if (feature.path(PROPERTIES).path(FEATUREID).asText().equals(targetFeatureId)) {
								ObjectNode targetProperties = feature.path(PROPERTIES).deepCopy();
								targetProperties.remove(DISTANCE_FROM_REPORT_M);
								targetDefinition = targetProperties.toString();
							}
						}

						questionSentence = makeQuestionSentence(content, JUDGE_ATTR, targetDefinition, tableName,
								localgovinfoid, raisedbyname, definitions.toPrettyString(), registGeoJson);
						attrAnswer = geminiAsk(questionSentence, uuid.toString(),tableName, JUDGE_ATTR);
						double attrConfidence = attrAnswer.path(CONFIDENCE).asDouble();
						Long targetFeatureIdLong = Long.parseLong(targetFeatureId);
						// 信頼度が閾値以上の場合のみ更新属性を取得
						HashMap<String, String> updateAttr = attrConfidence >= attrConfidenceThreshold ? getUpdatedAttributes(attrAnswer, layerInfo, loginName) : new HashMap<>() ;
						JSONArray sourceFiles = getSourceAttachments(sourceLayerId, registGeoJson);
						// 更新処理
						boolean updated = FeatureDB.updateFeatureAttribute(userInfo, tableName, targetFeatureIdLong,
								updateAttr, null);
						if (!updated) {
							logger.error("result: Failed to update feature attributes: layer=" + tableName + ", featureId=" + targetFeatureId);
							continue;
						}
						logger.info(
								"result: Updated feature attributes: layer=" + tableName + ", featureId=" + targetFeatureId);
						try {
							appendAttachments(userInfo, layerInfo, targetFeatureIdLong, sourceFiles, localgovinfoid, trackdataid);
						} catch (Exception e) {
							logger.error("result: Feature attributes were updated, but appending attachments failed: layer="
									+ tableName + ", featureId=" + targetFeatureId + ", sourceUuid=" + uuid, e);
						}
					} else {
						insertNewFeature(userInfo, tableName, wkt, content, localgovinfoid, raisedbyname, definitions, registGeoJson, uuid, geometryType, lon, lat, layerInfo, loginName, sourceLayerId, trackdataid);
					}
				}
			} catch (Exception e) {
				logger.error("Failed to process AI feature update", e);
			}
		}
			logger.info("end UpStream at : {}", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss")));
	}

	/**
	 * 近辺検索結果のGeoJSONの各地物に、基準位置(lon, lat)からの最短距離(m)を
	 * properties.distanceFromReportM として付与し、距離の昇順に並べ替える。
	 * 距離はFeatureDB.searchFeatureDistanceがDB側(UTM座標系のST_Distance)で算出した値を使う。
	 */
	private void addDistanceAndSort(JsonNode geoJsonNode, LayerInfo layerInfo, double lon, double lat,
			double distance) throws Exception {
		if (!(geoJsonNode.path(FEATURES) instanceof ArrayNode features) || features.isEmpty()) {
			return;
		}
		FeatureResultList results = FeatureDB.searchFeatureDistance(null, 0L, new Vector<>(List.of(layerInfo)), null,
				lon, lat, distance, null, 0, 0, false, FeatureDB.GEOM_TYPE_CENTER, null, false, null);
		Map<Long, Double> distances = new HashMap<>();
		for (FeatureResult result : results.getResultIteratable()) {
			distances.put(result.featureId, Math.round(result.distance * 10) / 10.0);
		}
		List<JsonNode> sorted = new ArrayList<>();
		for (JsonNode feature : features) {
			Double d = distances.get(feature.path(PROPERTIES).path(FEATUREID).asLong());
			if (d != null && feature.path(PROPERTIES) instanceof ObjectNode properties) {
				properties.put(DISTANCE_FROM_REPORT_M, d);
			}
			sorted.add(feature);
		}
		sorted.sort(Comparator.comparingDouble(f -> f.path(PROPERTIES).path(DISTANCE_FROM_REPORT_M).asDouble(Double.MAX_VALUE)));
		features.removeAll();
		features.addAll(sorted);
	}

	private ArrayNode createAttributeDefinitions(LayerInfo layerInfo) {
		ArrayNode definitions = mapper.createArrayNode();
		SlimerDto attributeDto = new SlimerDto();
		for (AttrInfo attr : layerInfo.getAttrIterable()) {
			if (attr.status < AttrInfo.STATUS_SEARCHHIDE) continue;
			mapService.addEcomColumn(attributeDto, layerInfo, attr,
					true, false, false, false, false);
			JSONObject column = attributeDto.getColumn(layerInfo.layerId, attr.attrId);
			ObjectNode definition = mapper.createObjectNode();
			definition.put(NAME, column.getString(NAME));
			definition.put(DATATYPE, column.getString(DATATYPE));
			definition.put(NULLABLE, column.getBoolean(NULLABLE));
			if (column.has(SELECTOPTIONS)) {
				JSONArray options = column.getJSONArray(SELECTOPTIONS);
				List<String> values = new ArrayList<>();
				for (int i = 0; i < options.length(); i++) {
					JSONObject option = options.getJSONObject(i);
					values.add(option.getString(VALUE));
				}
				definition.put(DATA_EXP, String.join(",", values));
			}
			if (column.has(CHECK_DISPLAY)) {
				definition.put(CHECK_DISPLAY, column.getString(CHECK_DISPLAY));
			}
			definition.put(MAX_LENGTH, attr.maxLength);
			definitions.add(definition);
		}
		return definitions;
	}

	private String getGeoJsonFromLayer(String tableName, UUID targetUuid) {
		MapDB mapDB = MapDB.getMapDB();
		LayerInfo layerInfo = mapDB.getLayerInfo(tableName);
		logger.info("Getting GeoJSON from layer: " + tableName);
		logger.info("layerInfo: " + layerInfo);
		if (layerInfo == null)
			return null;
		try {
			ByteArrayOutputStream bos = new ByteArrayOutputStream();
			FeatureGeoJSONWriter jsonWriter = new FeatureGeoJSONWriter(bos, "");
			FeatureDBWriter dbWriter = new FeatureDBWriter(jsonWriter);
			dbWriter.writeBbox(null, 0L, layerInfo, null, null, 0, 0, null);
			bos.flush();
			String geoJson = bos.toString(StandardCharsets.UTF_8);
			JsonNode geoJsonNode = new ObjectMapper().readTree(geoJson);
			JsonNode features = geoJsonNode.path(FEATURES);
			for (JsonNode feature : features) {
				String uuid = feature.path(PROPERTIES).path(_UUID).asText();
				if (targetUuid.toString().equals(uuid)) {
					logger.debug("Found target feature with UUID: " + targetUuid.toString());
					return feature.toString();
				}
				logger.warn("Not Found target feature with UUID " + uuid);
			}
		} catch (Exception e) {
			logger.error("result: Failed to get GeoJSON from layer", e);
		}
		return null;
	}

	private HashMap<String, String> getUpdatedAttributes(JsonNode attrAnswer, LayerInfo layerInfo, String loginName) {
		HashMap<String, String> attributes = new HashMap<>();
		Iterator<String> fieldNames = attrAnswer.path(UPDATED_ATTRIBUTES).fieldNames();

		HashMap<String, String> attrMap = new HashMap<>();
		for (AttrInfo attr : layerInfo.getAttrIterable()) {
			attrMap.put(attr.name, attr.attrId);
		}
		while (fieldNames.hasNext()) {
			String fieldName = fieldNames.next();
			String fieldValue = attrAnswer.path(UPDATED_ATTRIBUTES).path(fieldName).asText();
			if (attrMap.containsKey(fieldName)) {
				attributes.put(attrMap.get(fieldName), fieldValue);
			}
		}
		if (layerInfo.getAttrInfo(EdituserAttrService.EDITUSER_ATTR_ID) != null) {
			attributes.put(EdituserAttrService.EDITUSER_ATTR_ID, loginName);
		}
		return attributes;
	}

	private void insertNewFeature(UserInfo userInfo, String tableName, String wkt,String content, long localgovinfoid, String raisedbyname, JsonNode definitions, String registGeoJson,UUID uuid,String geometryType,double lon,double lat,LayerInfo layerInfo, String loginName, String sourceLayerId, long trackdataid) {
		// 新規地物登録する場合の処理またはどこのレイヤにも属さない場合の地物をその他レイヤに登録する処理
		String questionSentence = makeQuestionSentence(content, 3, "", tableName, localgovinfoid, raisedbyname, definitions.toPrettyString(), registGeoJson);
		JsonNode attrAnswer = geminiAsk(questionSentence, uuid.toString(),tableName, JUDGE_ATTR);
		if (geometryType.matches("^.*POINT$")) {	
			// 点レイヤの場合
			// 点を作成
			Point p = asyncUpcsvService.createPoint(lon, lat);
			// マルチレイヤに対応
			if (geometryType.matches("^MULTIPOINT$")) {
				MultiPoint mp = asyncUpcsvService.toMultiPoint(p);
				wkt = mp.toString();
				logger.info("Created MultiPoint: " + mp.toString());
			} else {
				wkt = p.toString();
				logger.info("Created Point: " + p.toString());
			}
		}
		// POLYGONの場合
		if(geometryType.matches("^.*POLYGON$")){
			Polygon circle = asyncUpcsvService.createCircleOfTenmeters(lon, lat);
			// マルチレイヤに対応
			if (geometryType.matches("^MULTIPOLYGON$")) {
				MultiPolygon mpgn = asyncUpcsvService.toMultiPolygon(circle);
				wkt = mpgn.toString();
				logger.info("Created MultiPolygon: " + mpgn.toString());
			} else {
				wkt = circle.toString();
				logger.info("Created Polygon: " + circle.toString());
			}
		}
		// LINESTRINGの場合
		if(geometryType.matches("^.*LINESTRING$")){
			LineString line = asyncUpcsvService.createLineStringOfTenMeters(lon, lat);
			// マルチレイヤに対応
			if (geometryType.matches("^MULTILINESTRING$")) {
				MultiLineString mls = asyncUpcsvService.toMultiLineString(line);
				wkt = mls.toString();
				logger.info("Created MultiLineString: " + mls.toString());
			} else {
				wkt = line.toString();
				logger.info("Created LineString: " + line.toString());
			}
		}
		HashMap<String, String> attributes = getUpdatedAttributes(attrAnswer, layerInfo, loginName);
		// 新規地物登録処理
		long featureId;
		JSONArray sourceFiles = new JSONArray();
		try {
			sourceFiles = getSourceAttachments(sourceLayerId, registGeoJson);
			featureId = FeatureDB.insertFeature(userInfo, tableName, wkt, attributes);
			if (featureId <= 0) {
				logger.error("Feature insertion returned an invalid ID: " + featureId);
			}
			logger.info("result: Inserted new feature: layer=" + tableName + ", featureId=" + featureId);
		} catch (Exception e) {
			logger.error("result: Failed to insert new feature: layer=" + tableName, e);
			return;
		}
		if (sourceFiles.length() > 0) {
			try {
				appendAttachments(userInfo, layerInfo, featureId, sourceFiles, localgovinfoid, trackdataid);
			} catch (Exception e) {
				logger.error("result: Feature was inserted, but copying attachments failed: layer=" + tableName
						+ ", featureId=" + featureId + ", sourceUuid=" + uuid, e);
			}
		}
	}

	private JSONArray getSourceAttachments(String sourceLayerId, String registGeoJson) throws Exception {
		long sourceFeatureId = Long.parseLong(mapper.readTree(registGeoJson).path(PROPERTIES).path(FEATUREID).asText());
		LayerInfo sourceLayerInfo = MapDB.getMapDB().getLayerInfo(sourceLayerId);
		if (sourceLayerInfo == null) {
			logger.error("Source layer not found: " + sourceLayerId);
		}
		JSONArray sourceFiles = new JSONArray();
		for (FeatureResult.FileResult file : FeatureDB.getFeatureFileList(sourceLayerInfo, sourceFeatureId, null)) {
			if (!StringUtils.hasText(file.getUrl())) {
				logger.error("Attachment URL is empty: layer=" + sourceLayerId + ", featureId=" + sourceFeatureId);
			}
			sourceFiles.put(new JSONArray().put(file.getUrl()).put(file.getTitle()));
		}
		return sourceFiles;
	}

	private void appendAttachments(UserInfo userInfo, LayerInfo layerInfo, long featureId, JSONArray sourceFiles, long localgovinfoid, long trackdataid) throws Exception {
		if (sourceFiles.length() == 0) {
			return;
		}
		String serverRootUrl = fileUploadService.getEcommapServerRootUrl();
		JSONArray files = new JSONArray();
		HashSet<String> urls = new HashSet<>();
		for (FeatureResult.FileResult file : FeatureDB.getFeatureFileList(layerInfo, featureId, null)) {
			files.put(new JSONArray().put(file.getUrl()).put(file.getTitle()).put(file.time_upload));
			urls.add(normalizeAttachmentUrl(file.getUrl(), serverRootUrl));
		}
		int added = 0;
		for (int i = 0; i < sourceFiles.length(); i++) {
			JSONArray file = sourceFiles.getJSONArray(i);
			if (urls.add(normalizeAttachmentUrl(file.getString(0), serverRootUrl))) {
				files.put(file);
				added++;
			}
		}
		if (added == 0) {
			return;
		}
		long mapId = getAttachmentMapId(localgovinfoid, trackdataid);
		// APIは一覧を置き換えるため、既存の添付も含めて渡す。
		int count = MapDB.getMapDB().updateFeatureFileList(layerInfo, featureId, mapId,
				userInfo.userId, files, serverRootUrl, null);
		if (count != files.length()) {
			logger.error("Expected " + files.length() + " attachments, but inserted " + count);
		}
		logger.info("result: Appended attachments: layer={}, featureId={}, added={}, total={}",
				layerInfo.layerId, featureId, added, count);
	}

	private String normalizeAttachmentUrl(String url, String serverRootUrl) {
		if (!StringUtils.hasText(url)) {
			logger.error("Attachment URL is empty");
		}
		String normalized = url.replace("+", "%20");
		if (StringUtils.hasLength(serverRootUrl) && normalized.startsWith(serverRootUrl + "/")) {
			return normalized.substring(serverRootUrl.length());
		}
		return normalized;
	}

	private long getAttachmentMapId(long localgovinfoid, long trackdataid) {
		if (trackdataid != 0L) {
			TrackmapInfo trackmapInfo = trackmapInfoService.findByTrackDataId(trackdataid);
			if (trackmapInfo == null || trackmapInfo.mapid == null || trackmapInfo.mapid <= 0) {
				logger.error("Map not found for trackdataid=" + trackdataid);
				return 0L; // マップが見つからない場合は0を返す
			}
			return trackmapInfo.mapid;
		}
		MapmasterInfo mapmasterInfo = mapmasterInfoService.findByLocalgovInfoId(localgovinfoid);
		if (mapmasterInfo == null || mapmasterInfo.mapid == null || mapmasterInfo.mapid <= 0) {
			logger.error("Map not found for localgovinfoid=" + localgovinfoid);
			return 0L; // マップが見つからない場合は0を返す
		}
		return mapmasterInfo.mapid;
	}

	// 後段処理を記述
	// 非同期処理
	@Async
	public void geminiMapOpen(String question, AimapquestionData data, ServletContext context, Date[] timeParams) {
		logger.info("started  at DownStream : {}",LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss")));
		JsonNode root = null;
		boolean isTraining = false; // 訓練用フラグを初期化
		if(data.trackdataid != 0L) {
			logger.info("Fetching track data for trackdataid: " + data.trackdataid);
			TrackData trackData = trackDataService.findById(data.trackdataid);
			isTraining = trackData!=null && trackData.trainingplandataid!=null && trackData.trainingplandataid > 0;
		}
		List<String> aiLayerList = new ArrayList<>();
		// 自治体IDを取得 data.localgovinfoid
		String localgovinfoid = String.valueOf(data.localgovinfoid);
		// フォルダ作成 WEB-INF/data/<自治体ID>/aimap/<YYYYMMDD>/<相談ID>
		String date = data.questiontime.toLocalDateTime().toLocalDate().format(DateTimeFormatter.BASIC_ISO_DATE);
		String geojsonDirPath = context
				.getRealPath("/WEB-INF/data/" + localgovinfoid + "/aimap/" + date + "/" +
						data.id);
		File geojsonDir = new File(geojsonDirPath);
		try {
			List<TablemasterInfo> aiLayers = tablemasterInfoService.findByAiflagtype(2, data.localgovinfoid);
			int aiLayersCount = aiLayers.size(); // 抽出するレイヤのすべての数を取得
			int i = 0;
			for (TablemasterInfo layer : aiLayers) {
				String tableName = isTraining ? layer.traininglayerid : layer.layerid;
				MapDB mapDB = MapDB.getMapDB();
				LayerInfo layerInfo = mapDB.getLayerInfo(tableName);
				if (layerInfo == null)
					continue;
				ByteArrayOutputStream bos = new ByteArrayOutputStream();
				FeatureGeoJSONWriter jsonWriter = new FeatureGeoJSONWriter(bos, "");
				FeatureDBWriter dbWriter = new FeatureDBWriter(jsonWriter);
				dbWriter.writeBbox(null, 0L, layerInfo, null, null, 0, 0, timeParams);
				bos.flush();
				String geoJson = bos.toString(StandardCharsets.UTF_8);
				dbWriter.writeBbox(null, 0L, layerInfo, null, null, 0, 0, null);
				bos.flush();
				String layerIdStr = layerInfo.layerId;
				String questionSentence = makeQuestionSentence(question, JUDGE_DOWNSTREAM, geoJson, layerIdStr, data.localgovinfoid, null, null, null);
				// Geminiに質問開始、回答
				root = geminiAsk(questionSentence ,"後段処理のためなし" ,layerIdStr, JUDGE_DOWNSTREAM);
				// AIの回答(layerId/featureid/displayAttributes形式)を元地物のGeoJSONに組み替える
				root = buildGeoJsonFromDownstreamAnswer(root, geoJson, layerIdStr);
				// データを設定
				double progress = ((double) (i + 1) / aiLayersCount) * 100;
				progress = Math.round(progress);
				data.progress = progress;
				data.status = "Analyzing";
				aimapquestionDataService.update(data);
				i++;
				if (root == null || root.isNull()) {
					logger.warn("後段処理の回答がnullです。");
					data.status = "Completed";
					continue;
				}
				int correctedCoordinates = normalizeCopilotGeoJson(root);
				if (correctedCoordinates > 0) {
					logger.warn("Corrected reversed GeoJSON coordinates: layer={}, positions={}",
							layerIdStr, correctedCoordinates);
				}
				// GeoJSONファイルを保存
				if (!geojsonDir.exists()) {
					geojsonDir.mkdirs();
					logger.info("GeoJSONディレクトリを作成しました: " + geojsonDirPath);
				}

				File geojsonFile = new File(geojsonDir, layerIdStr + ".geojson");
				try (FileOutputStream fos = new FileOutputStream(geojsonFile)) {
					fos.write(root.toString().getBytes(StandardCharsets.UTF_8));
					aiLayerList.add(layerIdStr);
				} catch (IOException e) {
					logger.error("Error occurred while saving GeoJSON file: " + geojsonFile.getAbsolutePath(), e);
				}
			}
			if (aiLayerList.isEmpty()) {
				data.progress = 100;
				data.status = "Completed";
				aimapquestionDataService.update(data);
				return;
			}
			// データ更新完了、DB書き換え
			data.progress = 100;
			data.status = "Completed";
			aimapquestionDataService.update(data);
		} catch (Exception e) {
			data.status = "Error";
			aimapquestionDataService.update(data);
			logger.error("Error occurred while processing Gemini request", e);
		}
		logger.info("end at DownStream : {}",LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss")));
	}

	/**
	 * 後段処理のAI回答を、地図表示用のGeoJSON(FeatureCollection)に組み替える。
	 * 回答は {layerId, featureid, displayAttributes, reason, confidence} のオブジェクト、またはその配列。
	 * layerIdとfeatureidで元レイヤの地物を引き当て、ジオメトリを引き継ぎ、
	 * displayAttributesに含まれる属性のみをpropertiesに残す。
	 * 従来形式(FeatureCollection)の回答はそのまま返す。該当地物がない場合は null を返す。
	 */
	private JsonNode buildGeoJsonFromDownstreamAnswer(JsonNode answer, String layerGeoJson, String layerId) throws IOException {
		if (answer == null || answer.isNull()) return null;
		if ("FeatureCollection".equals(answer.path(TYPE).asText())) return answer;
		Map<String, JsonNode> sourceFeatures = new HashMap<>();
		for (JsonNode feature : mapper.readTree(layerGeoJson).path(FEATURES)) {
			sourceFeatures.put(feature.path(PROPERTIES).path(FEATUREID).asText(), feature);
		}
		ArrayNode features = mapper.createArrayNode();
		for (JsonNode item : answer.isArray() ? answer : mapper.createArrayNode().add(answer)) {
			if (item.isNull() || !item.hasNonNull(FEATUREID)) continue;
			String itemLayerId = item.path(LAYER_ID).asText();
			if (!itemLayerId.isEmpty() && !itemLayerId.equals(layerId)) {
				logger.warn("Layer id in downstream answer differs: expected={}, actual={}", layerId, itemLayerId);
				continue;
			}
			String featureId = item.path(FEATUREID).asText();
			JsonNode source = sourceFeatures.get(featureId);
			if (source == null) {
				logger.warn("Feature in downstream answer not found: layer={}, featureid={}", layerId, featureId);
				continue;
			}
			ObjectNode properties = mapper.createObjectNode();
			properties.set(FEATUREID, source.path(PROPERTIES).path(FEATUREID));
			for (JsonNode attrName : item.path(DISPLAY_ATTRIBUTES)) {
				String name = attrName.asText();
				if (source.path(PROPERTIES).has(name)) {
					properties.set(name, source.path(PROPERTIES).get(name));
				}
			}
			ObjectNode feature = mapper.createObjectNode();
			feature.put(TYPE, "Feature");
			feature.set(GEOMETRY, source.path(GEOMETRY));
			feature.set(PROPERTIES, properties);
			features.add(feature);
			logger.info("Downstream result: layer={}, featureid={}, confidence={}, reason={}", layerId, featureId,
					item.path(CONFIDENCE).asDouble(), item.path("reason").asText());
		}
		if (features.isEmpty()) return null;
		ObjectNode collection = mapper.createObjectNode();
		collection.put(TYPE, "FeatureCollection");
		collection.set(FEATURES, features);
		return collection;
	}

	private int normalizeCopilotGeoJson(JsonNode geoJson) {
		if (!"FeatureCollection".equals(geoJson.path(TYPE).asText())
				|| !geoJson.path(FEATURES).isArray()) {
			throw new IllegalArgumentException("Expected a GeoJSON FeatureCollection");
		}
		int corrected = 0;
		for (JsonNode feature : geoJson.path(FEATURES)) {
			if (!"Feature".equals(feature.path(TYPE).asText()) || !feature.has(GEOMETRY)) {
				throw new IllegalArgumentException("Invalid GeoJSON Feature");
			}
			corrected += normalizeCopilotGeometry(feature.get(GEOMETRY));
		}
		return corrected;
	}

	private int normalizeCopilotGeometry(JsonNode geometry) {
		if (geometry.isNull()) return 0;
		int depth;
		switch (geometry.path(TYPE).asText()) {
			case "Point": depth = 0; break;
			case "MultiPoint":
			case "LineString": depth = 1; break;
			case "MultiLineString":
			case "Polygon": depth = 2; break;
			case "MultiPolygon": depth = 3; break;
			case "GeometryCollection":
				if (!geometry.path(GEOMETRIES).isArray()) {
					logger.warn("Invalid GeoJSON GeometryCollection");
				}
				int corrected = 0;
				for (JsonNode child : geometry.path(GEOMETRIES)) {
					corrected += normalizeCopilotGeometry(child);
				}
				return corrected;
			default:
				logger.warn("Unsupported GeoJSON geometry: " + geometry.path(TYPE).asText());
				throw new IllegalArgumentException("Unsupported GeoJSON geometry: " + geometry.path(TYPE).asText());
		}
		return normalizeCopilotCoordinates(geometry.path(COORDINATES), depth);
	}

	private int normalizeCopilotCoordinates(JsonNode coordinates, int depth) {
		if (!coordinates.isArray()) {
			logger.debug("GeoJSON coordinates must be an array");
		}
		if (coordinates.isEmpty()) return 0;
		if (depth > 0) {
			int corrected = 0;
			for (JsonNode child : coordinates) {
				corrected += normalizeCopilotCoordinates(child, depth - 1);
			}
			return corrected;
		}
		if (coordinates.size() < 2 || !coordinates.get(0).isNumber() || !coordinates.get(1).isNumber()) {
			logger.warn("GeoJSON position must contain longitude and latitude: " + coordinates);
		}
		double longitude = coordinates.get(0).asDouble();
		double latitude = coordinates.get(1).asDouble();
		if (!Double.isFinite(longitude) || !Double.isFinite(latitude)) {
			logger.warn("GeoJSON position must be finite: " + coordinates);
		}
		if (Math.abs(longitude) <= 180 && Math.abs(latitude) <= 90) return 0;
		// Swap only when the original order is invalid and the reversed order is valid.
		if (Math.abs(latitude) <= 180 && Math.abs(longitude) <= 90) {
			ArrayNode position = (ArrayNode) coordinates;
			JsonNode first = position.get(0);
			position.set(0, position.get(1));
			position.set(1, first);
			return 1;
		}
		logger.debug("GeoJSON position out of range: " + coordinates);
		return 0;
	}

	// Gemini APIに質問して回答を得る
	private JsonNode geminiAsk(String question,String uuid ,String layerId ,int judgeContent) {
		String url = apiUrl + apiKey;
		Map<String, Object> request = Map.of(
				"contents", new Object[] {
						Map.of("parts", new Object[] {
								Map.of("text", question)
						})
				},
				"generationConfig",
				Map.of(
						"temperature", 0.2,
						"thinkingConfig", Map.of(
								"includeThoughts", true)

				));
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);
		JsonNode root = null;
		try {
			ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
			root = mapper.readTree(response.getBody());
			String text = root.path("candidates").get(0).path("content").path("parts").get(0).path("text").asText();
			// ここで思考の内容を取得する
			JsonNode parts = root.path("candidates")
					.get(0)
					.path("content")
					.path("parts");
			JsonNode token = root.path(USAGEMETADATA);

			// thought summaryとanswerを分ける
			StringBuilder thoughts = new StringBuilder();
			StringBuilder answer = new StringBuilder();

			for (JsonNode part : parts) {
				String partText = part.path("text").asText();
				if (part.path("thought").asBoolean(false)) {
					thoughts.append(partText)
							.append("\n");
				} else {
					answer.append(partText)
							.append("\n");
				}
			}
			String thoughtText = thoughts.toString();
			if (!thoughtText.isBlank()) {
				aiThoughtLogger.info("thought summary:\n{}", thoughtText);
			}
			text = answer.toString();
			// AIから回答をもらった時マークダウン形式で渡されることがあるため、コードブロックを除去する
			text = text.replaceAll("(?s)^```(?:json)?\\s*|\\s*```$", "").trim();
			String judgeContentStr = "";
			switch (judgeContent) {
				case JUDGE_LAYER:
					judgeContentStr = "【前段LLM】Layer判定";
					break;
				case JUDGE_REGIST:
					judgeContentStr = "【前段LLM】地物登録更新判定";
					break;
				case JUDGE_ATTR:
					judgeContentStr = "【前段LLM】属性判定";
					break;
				case JUDGE_DOWNSTREAM:
					judgeContentStr = "後段処理";
					break;
				default:
					break;
			}
			logger.info("judgeContent: " + judgeContentStr);
			logger.info(judgeContentStr+"\nlayerID: "+ layerId + "\n" + " uuid: " + uuid +"\n" + " answer:\n" + text + "\n token:\n" + token.toPrettyString());
			root = mapper.readTree(text);
		} catch (Exception e) {
			logger.error("Error occurred while processing Gemini request", e);
		}
		return root;
	}

	// プロンプト文を作成する
	private String makeQuestionSentence(String reportText, int id, String layerDefinitions, String layerId,
			long localgovinfoid, String raisedbyname, String attrDefinitions, String geoJsonText) {
		String questionSentence = LayerJudge(layerDefinitions, reportText, id, layerId, localgovinfoid, raisedbyname,
				attrDefinitions, geoJsonText);
		return questionSentence;
	}

	// id :JUDGE_LAYER マスタレイヤ判定のプロンプト文を作成
	// id :JUDGE_REGIST 地物判定のプロンプト文を作成
	// id :JUDGE_ATTR 属性判定のプロンプト文を作成
	// id :JUDGE_DOWNSTREAM 後段処理のプロンプト文を作成
	private String LayerJudge(String layerDefinitions, String reportText, int id, String layerId, long localgovinfoid,
			String raisedbyname, String attrDefinitions, String geoJsonText) {
		logger.info("LayerJudge called with id=" + id);
		AipromptmngInfo prompts = aipromptmngInfoService.findByType(id, localgovinfoid);
		if (prompts == null) {
			logger.info("Use the prompt configured by the admin");
			prompts = aipromptmngInfoService.findByType(id, 0); // デフォルトのプロンプトを取得
		}
		StringBuilder promptSb = new StringBuilder();
		promptSb.append(prompts.text).append("\r\n");
		String promptText = promptSb.toString();
		switch (id) {
			case JUDGE_LAYER:
				promptText = promptText.replace("{{LAYER_DEFINITIONS}}", layerDefinitions)
						.replace("{{REPORTER_ID}}", raisedbyname).replace("{{REPORT_TEXT}}", reportText)
						.replace("{{RAW_DATA_PROPERTIES}}", geoJsonText);
				break;
			case JUDGE_REGIST:
				promptText = promptText.replace("{{REPORTER_ID}}", raisedbyname).replace("{{REPORT_TEXT}}", reportText)
						.replace("{{RAW_DATA_PROPERTIES}}", geoJsonText)
						.replace("{{NEARBY_FEATURES_PROPERTIES}}", layerDefinitions);
				break;
			case JUDGE_ATTR:
				promptText = promptText.replace("{{REPORTER_ID}}", raisedbyname).replace("{{REPORT_TEXT}}", reportText)
						.replace("{{RAW_DATA_PROPERTIES}}", geoJsonText)
						.replace("{{ATTRIBUTE_DEFINITIONS}}", attrDefinitions)
						.replace("{{TARGET_FEATURE_PROPERTIES}}", layerDefinitions);
				break;
			case JUDGE_DOWNSTREAM:
				promptText = promptText.replace("{{FEATURE_PROPERTIES}}", layerDefinitions).replace("{{USER_QUERY}}",
						reportText).replace("{{LAYER_ID}}", layerId);
				break;
		}
		logger.info("prompt: " + promptText);
		return promptText;
	}
}
