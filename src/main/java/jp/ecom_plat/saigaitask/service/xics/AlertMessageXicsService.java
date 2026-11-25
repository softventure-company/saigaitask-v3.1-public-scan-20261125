package jp.ecom_plat.saigaitask.service.xics;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import jakarta.annotation.Resource;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.json.JSONArray;
import org.json.JSONObject;
import org.seasar.framework.beans.util.BeanMap;

import org.locationtech.jts.geom.Geometry;
import jp.ecom_plat.map.db.FeatureDB;
import jp.ecom_plat.map.db.FeatureResult;
import jp.ecom_plat.map.db.FeatureResultList;
import jp.ecom_plat.map.db.LayerInfo;
import jp.ecom_plat.map.db.MapDB;
import jp.ecom_plat.saigaitask.entity.db.LocalgovInfo;
import jp.ecom_plat.saigaitask.entity.db.MapmasterInfo;
import jp.ecom_plat.saigaitask.entity.db.TablemasterInfo;
import jp.ecom_plat.saigaitask.entity.db.TrackData;
import jp.ecom_plat.saigaitask.entity.db.TracktableInfo;
import jp.ecom_plat.saigaitask.entity.names.TablemasterInfoNames;
import jp.ecom_plat.saigaitask.service.H3indexService;
import jp.ecom_plat.saigaitask.service.LocationInfoService;
import jp.ecom_plat.saigaitask.service.db.LocalgovInfoService;
import jp.ecom_plat.saigaitask.service.db.TablemasterInfoService;
import jp.ecom_plat.saigaitask.service.db.TracktableInfoService;
import jp.ecom_plat.saigaitask.util.Config;
import jp.ecom_plat.saigaitask.util.SaigaiTaskDBLang;
import jp.ecom_plat.saigaitask.util.XicsUtil;

@org.springframework.stereotype.Service
public class AlertMessageXicsService {
	private static final String[] XICS_ALERTMSG_TABLE = { "xedge_alertmsg", "xedge_training_alertmsg" };
	private Logger logger = LogManager.getLogger(DeviceLocationXicsService.class);
	private MapDB mapDB = MapDB.getMapDB();

	private static int ALERTMAG_MIN_INTERVAL = Integer.parseInt(Config.getString("DEVICELOCATION_ALERTMAG_MIN_INTERVAL", "0"));
	private static final DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");

	@Resource
	protected SaigaiTaskDBLang lang;
	@Resource
	protected TablemasterInfoService tablemasterInfoService;
	@Resource
	protected LocationInfoService locationInfoService;
	@Resource
	protected TracktableInfoService tracktableInfoService;
	@Resource
	protected XicsService xicsService;
	@Resource
	protected LocalgovInfoService localgovInfoService;
	@Resource
	protected H3indexService h3indexService;

	public void exec() {

		try {
			if (!XicsUtil.isEnable())
				return;
			long now = System.currentTimeMillis();

			// アラート範囲レイヤ検索
			Map<Long, List<TablemasterInfo>> alertAreaMap = new HashMap<>();
			BeanMap condition = new BeanMap();
			condition.put(TablemasterInfoNames.alertarea().toString(), true);
			condition.put(TablemasterInfoNames.deleted().toString(), false);
			for (TablemasterInfo tablemasterInfo : tablemasterInfoService.findByCondition(condition, null, null, null, null, true)) {
				List<TablemasterInfo> tablemasterInfoList = alertAreaMap.computeIfAbsent(tablemasterInfo.mapmasterInfo.localgovinfoid, k -> new ArrayList<>());
				tablemasterInfoList.add(tablemasterInfo);
			}

			// 端末位置情報レイヤ検索
			List<TablemasterInfo> devicelocationTableList = new ArrayList<>();
			Map<Long, TrackData> trackDataMap = new HashMap<>();
			//Map<Long, Long> mapidMap = new HashMap<>();
			condition = new BeanMap();
			condition.put(TablemasterInfoNames.devicelocation().toString(), true);
			condition.put(TablemasterInfoNames.deleted().toString(), false);
			for (TablemasterInfo tablemasterInfo : tablemasterInfoService.findByCondition(condition, null, null, null, null)) {
				MapmasterInfo mapmasterInfo = tablemasterInfo.mapmasterInfo;
				Long localgovInfoId = mapmasterInfo.localgovinfoid;
				// 端末位置情報レイヤとアラート範囲レイヤの両方が存在する自治体を選択
				if (alertAreaMap.containsKey(localgovInfoId)) {
					// 災害取得
					TrackData trackData = locationInfoService.getTrackData(localgovInfoId);
					// 災害が起動中の自治体を選択
					if (trackData != null) {
						devicelocationTableList.add(tablemasterInfo);
						trackDataMap.put(tablemasterInfo.id, trackData);
						//mapidMap.put(tablemasterInfo.id, mapmasterInfo.mapid);
					}
				}
			}
			if (devicelocationTableList.size() == 0)
				return;

			// 該当する全自治体で実行する
			for (TablemasterInfo devicelocationTable : devicelocationTableList) {
				for (TablemasterInfo alertareaTable : alertAreaMap.get(devicelocationTable.mapmasterInfo.localgovinfoid)) {
					TrackData trackData = trackDataMap.get(devicelocationTable.id);
					//Long mapid = mapidMap.get(devicelocationTable.id);
					LocalgovInfo localgovInfo = localgovInfoService.findById(trackData.localgovinfoid);
					boolean isTraining = (localgovInfo.testflgmode != null && localgovInfo.testflgmode != 0) || trackData.isTraining();
					String table = XICS_ALERTMSG_TABLE[isTraining ? 1 : 0];
	
					// アラート範囲レイヤを検索
					TracktableInfo tracktableInfo = tracktableInfoService.findByTablemasterInfoIdAndTrackDataId(alertareaTable.id, trackData.id);
					if (tracktableInfo == null)
						continue;
					String alertareaLayerId = tracktableInfo.layerid;
					Vector<LayerInfo> vecLayerInfo = new Vector<LayerInfo>();
					vecLayerInfo.add(mapDB.getLayerInfo(alertareaLayerId));
					FeatureResultList areaFeatures = FeatureDB.searchFeatureBbox(null, /*tracktableInfo.trackmapInfo.mapid*/0, vecLayerInfo,
							null, null, null, 0, 0, false, FeatureDB.GEOM_TYPE_GEOM, null, false, null, false, null);
	
					// 端末位置レイヤを検索
					tracktableInfo = tracktableInfoService.findByTablemasterInfoIdAndTrackDataId(devicelocationTable.id, trackData.id);
					String devicelocationLayerId = tracktableInfo.layerid;
					vecLayerInfo = new Vector<LayerInfo>();
					vecLayerInfo.add(mapDB.getLayerInfo(devicelocationLayerId));
					FeatureResultList deviceFeatures = FeatureDB.searchFeatureBbox(null, /*tracktableInfo.trackmapInfo.mapid*/0, vecLayerInfo,
							null, null, null, 0, 0, false, FeatureDB.GEOM_TYPE_GEOM, null, false, null, false, null);
	
					// 端末位置レイヤの地物でループ
					for (FeatureResult deviceFeature : deviceFeatures.getResultIteratable()) {
						//JSONArray json = deviceFeature.toJSON(FeatureDB.GEOM_TYPE_CENTER);
						Geometry geomDevice = deviceFeature.getGeometry();
						String deviceId = deviceFeature.getAttrResult(LocationInfoService.ATTR_DEVICE_ID).getAttrValue();
	
						// アラート範囲レイヤの地物でループ
						for (FeatureResult areaFeature : areaFeatures.getResultIteratable()) {
							Geometry geomArea = areaFeature.getGeometry();
							String areaId = alertareaLayerId + areaFeature.featureId;
	
							// アラート範囲に含まれる場合
							if (geomArea.intersects(geomDevice)) {
	
								// 最新のアラートメッセージを検索
								JSONObject cond= new JSONObject();
								cond.put("where", "device_id = '" + deviceId + "' and area_id = '" + areaId + "'");
								cond.put("order_by", "time_update desc limit 1");
								JSONObject json = xicsService.search(table, cond);
								if (json.has("body")) {
									JSONObject body = json.getJSONObject("body");
									if (body.has("recs")) {
										JSONArray recs = body.getJSONArray("recs");
										if (recs.length() > 0) {
											// アラート範囲が同一で、既定の時間を経過していない場合は出力しない
											JSONObject rec = recs.getJSONObject(0);
											if (dateFormat.parse(rec.optString("alert_date")).getTime() + ALERTMAG_MIN_INTERVAL * 1000 > now)
												continue;
										}
									}
								}
	
								// アラートメッセージテーブルに出力する
								JSONObject attrs = new JSONObject();
								attrs.put("area_id", areaId);
								attrs.put("device_id", deviceId);
								attrs.put("title", areaFeature.getAttrResult(LocationInfoService.ATTR_TITLE).getAttrValue());
								attrs.put("message", areaFeature.getAttrResult(LocationInfoService.ATTR_MESSAGE).getAttrValue());
								attrs.put("alert_level", areaFeature.getAttrResult(LocationInfoService.ATTR_ALERT_LEVEL).getAttrValue());
								String val = areaFeature.getAttrResult(LocationInfoService.ATTR_SIZE).getAttrValue();
								attrs.put("size", "大".equals(val) ? "18" : "中".equals(val) ? "16" : "小".equals(val) ? "12" : JSONObject.NULL);
								val = areaFeature.getAttrResult(LocationInfoService.ATTR_BELL).getAttrValue();
								attrs.put("bell", "true".equalsIgnoreCase(val) ? "true" : "false");
								attrs.put("url", areaFeature.getAttrResult(LocationInfoService.ATTR_URL).getAttrValue());
								attrs.put("h3_index", h3indexService.geomToCell(geomDevice));
								/*
								String alertDate = json.getJSONArray(5).getString(7); // time_from
								if (alertDate != null)
									alertDate = utcToLocalTime(alertDate);
								else {
									alertDate = json.getJSONArray(5).getString(6); // modified
									if (StringUtils.isEmpty(alertDate))
										alertDate = json.getJSONArray(5).getString(3); // created
								}
								*/
								attrs.put("alert_date", dateFormat.format(new Date(now)));
								xicsService.insert(table, attrs);
								//break;
							}
						}
					}
				}
			}

		} catch (Exception e) {
			logger.error("AlertMessageXicsService failed.", e);
		}
	}

	/**
	 * UTC 時刻文字列をローカル時刻に変換する
	 * @param timeStr
	 * @return
	 */
	/*
	private static final SimpleDateFormat formatterUTC = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
	static {
		formatterUTC.setTimeZone(TimeZone.getTimeZone("UTC"));
	}
	private static final SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
	public String utcToLocalTime(String timeStr) throws ParseException {
		String fraction = "";
		int p = timeStr.indexOf(".");
		if (p >= 0) {
			fraction = timeStr.substring(p, timeStr.length());
			timeStr = timeStr.substring(0, p);
		}
		return formatter.format(formatterUTC.parse(timeStr)) + fraction;
	}
	*/

}
