package jp.ecom_plat.saigaitask.service;

import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

import jakarta.annotation.Resource;

import org.apache.logging.log4j.Logger;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.geotools.geojson.geom.GeometryJSON;
import org.json.JSONArray;
import org.json.JSONObject;
import org.seasar.extension.jdbc.JdbcManager;
import org.seasar.framework.beans.util.BeanMap;

import org.locationtech.jts.geom.Envelope;

import jp.ecom_plat.saigaitask.entity.db.CkanmetadataInfo;
import jp.ecom_plat.saigaitask.entity.db.MapmasterInfo;
import jp.ecom_plat.saigaitask.entity.db.TablemasterInfo;
import jp.ecom_plat.saigaitask.service.db.CkanmetadataInfoService;
import jp.ecom_plat.saigaitask.service.db.MapmasterInfoService;
import jp.ecom_plat.saigaitask.service.db.TablemasterInfoService;
import jp.ecom_plat.saigaitask.util.CKANUtil;
import jp.ecom_plat.saigaitask.util.Config;

@org.springframework.stereotype.Service
public class MetadataUpdateService {
	private Logger logger = LogManager.getLogger(MetadataUpdateService.class);
	private static final SimpleDateFormat datetimeFormatUTC = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
	static {
		datetimeFormatUTC.setTimeZone(TimeZone.getTimeZone("UTC"));
	}
	
	@Resource
	protected CkanmetadataInfoService ckanmetadataInfoService;
	@Resource
	protected TablemasterInfoService tablemasterInfoService;
	@Resource
	protected MapmasterInfoService mapmasterInfoService;
	@Resource
	protected CkanService ckanService;
	@Resource
	protected JdbcManager jdbcManager;

	public void exec() {
		
		for (CkanmetadataInfo ckanmetadataInfo : ckanmetadataInfoService.findAll()) {
			try {
				// GeoTIFFレイヤは除外
				if (ckanmetadataInfo.tablemasterinfoid == null)
					continue;
				
				/*
				// 訓練モード
				List<TrackData> trainingTrackDatas = trackDataService.findByCurrentTrackDatas(ckanmetadataInfo.getLocalgovinfoid(), true);
				boolean isTraining = 0 < trainingTrackDatas.size();
				// CKAN URL
				String ckanurl = isTraining ? Config.getString("CKAN_URL_TRAINING") : Config.getString("CKAN_URL");
				*/

				// レイヤID、マップID を取得
				String layerId = ckanmetadataInfo.getLayerid();
				Long tablemasterInfIid = ckanmetadataInfo.getTablemasterinfoid();
				TablemasterInfo tablemasterInfo = tablemasterInfoService.findById(tablemasterInfIid);
				if (tablemasterInfo == null) {
					logger.warn("MetadataUpdateService: tablemasterInfo not found.");
					continue;
				}
				MapmasterInfo mapmasterInfo = mapmasterInfoService.findById(tablemasterInfo.getMapmasterinfoid());
				//Long mapId = mapmasterInfo.getMapid();
				Integer cid = mapmasterInfo.getCommunityid();

				// 訓練モード
				boolean isTraining = !layerId.equals(tablemasterInfo.layerid) && layerId.equals(tablemasterInfo.traininglayerid);
				Long mapId = isTraining ? mapmasterInfo.trainingmapid : mapmasterInfo.mapid;
				// CKAN URL
				String ckanurl = isTraining ? Config.getString("CKAN_URL_TRAINING") : Config.getString("CKAN_URL");

				// メタデータ取得
				String metadataId = ckanmetadataInfo.getName();
				String apiKey = ckanService.getApiKey(ckanmetadataInfo.getLocalgovinfoid(), isTraining);
				JSONObject metaData = CKANUtil.getRecord(ckanurl, apiKey, metadataId);
				if (metaData == null)
					continue;
				
				// メタデータの更新時刻
				String strModified = metaData.optString("metadata_modified");
				DateFormat format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
				format.setTimeZone(TimeZone.getTimeZone("UTC"));
				Date mettadataModified = format.parse(strModified);
				
				// レイヤの更新時刻
				Date layerModified = getLayerFeaturesModified(layerId);

				// レイヤの更新時刻がメタデータの更新時刻より古い場合は何もしない
				if (layerModified != null && layerModified.getTime() <= mettadataModified.getTime())
					continue;

				// spatial を計算する
				JSONObject obj = new JSONObject();
				CKANUtil.getSpatial(mapId, layerId, obj);
				//String spatial = obj.getString("spatial");

				// 旧 spatial を取得する
				JSONArray extras = metaData.getJSONArray("extras");
				JSONArray extrasWithoutSpatial = new JSONArray();
				JSONObject extraSpatial = null;
				for (int i = 0; i < extras.length(); i++) {
					JSONObject extra = extras.getJSONObject(i);
					if ("spatial".equals(extra.optString("key")))
						extraSpatial = extras.getJSONObject(i);
					else
						extrasWithoutSpatial.put(extra);
				}

				// 変化があったか？
				boolean sptialChanged = !(
						extraSpatial == null && !obj.has("spatial") ||
						extraSpatial != null && extraSpatial.has("value") && obj.has("spatial") && 
						obj.optString("spatial").equals(extraSpatial.optString("value")));

				String spatial = null;
				if (obj.has("spatial")) {
					// spatila を追加
					if (extraSpatial == null) {
						extraSpatial = new JSONObject("{\"key\":\"spatial\"}");
						extras.put(extraSpatial);
					}
					// spatial を変更
					spatial = obj.optString("spatial");
					extraSpatial.put("value", spatial);
				}
				// spatial を削除
				else {
					if (extraSpatial != null) {
						metaData.put("extras", extrasWithoutSpatial);
					}
				}

				// 情報日時を検索
				JSONObject extraInfomationDate = null;
				for (int i = 0; i < extras.length(); i++) {
					JSONObject extra = extras.getJSONObject(i);
					if ("information_date".equals(extra.optString("key"))) {
						extraInfomationDate = extra;
						break;
					}
				}
				// ない場合は追加する
				if (extraInfomationDate == null) {
					extraInfomationDate = new JSONObject("{\"key\":\"information_date\"}");
					extras.put(extraInfomationDate);
				}
				// 情報日時を更新
				extraInfomationDate.put("value", datetimeFormatUTC.format(layerModified));

				// メタデータ更新
				metaData.put("id", metadataId);
				boolean ret = CKANUtil.updateRrcord(ckanurl, apiKey, metaData);
				if (!ret) {
					logger.error("Metadata update failed.");
					continue;
				}

		  		// spatial が変化した場合はサムネイルを作り直す
				if (sptialChanged) {
					// 空の場合は地図の表示範囲
					if (StringUtils.isEmpty(spatial)) {
						CKANUtil.getSpatialForThum(mapId, obj);
						spatial = obj.optString("spatialForThum");
					}
		  			try {
		  				Envelope e = (new GeometryJSON()).read(spatial).getEnvelopeInternal();
		  				double[] bbox = new double[] { e.getMinX(), e.getMinY(), e.getMaxX(), e.getMaxY() }; 
			  			CKANUtil.thumbnailUrl(metadataId, cid, mapId, layerId, bbox, 900913);
		  			} catch (Exception e) {
						logger.error("Thumbnail creation failed.", e);
		  			}
				}
			}
			catch (Exception e) {
				logger.error("Metadata update failed.", e);
			}
		}
	}

	public Timestamp getLayerFeaturesModified(String layerId) {
		String sql = "select greatest(max(created), max(modified)) modified from " + layerId;
		BeanMap beanMap = jdbcManager.selectBySql(BeanMap.class, sql).getSingleResult();
		return (Timestamp)beanMap.get("modified");
	}
}
