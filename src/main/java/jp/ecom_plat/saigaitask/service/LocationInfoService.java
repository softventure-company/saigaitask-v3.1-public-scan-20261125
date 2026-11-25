package jp.ecom_plat.saigaitask.service;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.Vector;
import jakarta.annotation.Resource;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.seasar.framework.beans.util.BeanMap;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;

import jp.ecom_plat.map.db.AttrInfo;
import jp.ecom_plat.map.db.ExMapDB;
import jp.ecom_plat.map.db.FeatureDB;
import jp.ecom_plat.map.db.FeatureResult;
import jp.ecom_plat.map.db.FeatureResultList;
import jp.ecom_plat.map.db.LayerInfo;
import jp.ecom_plat.map.db.MapDB;
import jp.ecom_plat.map.db.UserInfo;
import jp.ecom_plat.saigaitask.dto.LoginDataDto;
import jp.ecom_plat.saigaitask.dto.PageDto;
import jp.ecom_plat.saigaitask.entity.db.LocalgovInfo;
import jp.ecom_plat.saigaitask.entity.db.MapmasterInfo;
import jp.ecom_plat.saigaitask.entity.db.TablemasterInfo;
import jp.ecom_plat.saigaitask.entity.db.TrackData;
import jp.ecom_plat.saigaitask.entity.db.TracktableInfo;
import jp.ecom_plat.saigaitask.entity.names.TablemasterInfoNames;
import jp.ecom_plat.saigaitask.service.db.LocalgovInfoService;
import jp.ecom_plat.saigaitask.service.db.MapmasterInfoService;
import jp.ecom_plat.saigaitask.service.db.TablemasterInfoService;
import jp.ecom_plat.saigaitask.service.db.TrackDataService;
import jp.ecom_plat.saigaitask.service.db.TrackmapInfoService;
import jp.ecom_plat.saigaitask.service.db.TracktableInfoService;
import jp.ecom_plat.saigaitask.service.xics.XicsService;
import jp.ecom_plat.saigaitask.util.Config;
import jp.ecom_plat.saigaitask.util.XicsUtil;

@org.springframework.stereotype.Service
public class LocationInfoService {
	private static final Logger logger = LogManager.getLogger(LocationInfoService.class);
	private static final String LOCAL_FLAG_TRUE = "◎";
	private static final String LOCAL_FLAG_FALSE = "-";
	private static final int RECEIVE_TIMEOUT = Integer.parseInt(Config.getString("DEVICELOCATION_RECEIVE_TIMEOUT", "-1"));
	private static final int ALERTMSG_DURATION = Integer.parseInt(Config.getString("DEVICELOCATION_ALERTMSG_DURATION", "60"));
	public static final String ATTR_DEVICE_ID = Config.getString("DEVICELOCATION_ATTR_DEVICE_ID", "device_id");
	public static final String ATTR_USER = Config.getString("DEVICELOCATION_ATTR_USER", "device_user");
	//public static final String ATTR_GROUP_NAME = Config.getString("DEVICELOCATION_ATTR_USER", "group_name");
	public static final String ATTR_ORGANIZATION = Config.getString("DEVICELOCATION_ATTR_ORGANIZATION", "organization");
	public static final String ATTR_LOCAL_FLAG = Config.getString("DEVICELOCATION_ATTR_LOCAL_FLAG", "local_flag");
	public static final String ATTR_MOVE_BY = Config.getString("DEVICELOCATION_ATTR_MOVE_BY", "move_by");
	public static final String ATTR_TITLE = Config.getString("DEVICELOCATION_ATTR_TITLE", "title");
	public static final String ATTR_MESSAGE = Config.getString("DEVICELOCATION_ATTR_MESSAGE", "message");
	public static final String ATTR_ALERT_LEVEL = Config.getString("DEVICELOCATION_ATTR_ALERT_LEVEL", "alert_level");
	public static final String ATTR_SIZE = Config.getString("DEVICELOCATION_ATTR_SIZE", "size");
	public static final String ATTR_BELL = Config.getString("DEVICELOCATION_ATTR_BELL", "bell");
	public static final String ATTR_URL = Config.getString("DEVICELOCATION_ATTR_URL", "url");
	public static final String ATTR_ALERT_DATE = Config.getString("DEVICELOCATION_ATTR_ALERT_DATE", "alert_date");
	public static final String MOVEBY_OPTIONS = Config.getString("MOVEBY_OPTIONS");
	private static final String SQL_DELETE_BY_TIMEFROM = "DELETE FROM $layerid WHERE $user = ? and st_edituser = ? and time_from > ?";
	private static final String SQL_DELETE_BY_TIMEFROM_SYNC = "DELETE FROM $layerid WHERE $deviceid = ? and time_from > ?";
	private static final String SQL_SELECT_NEWEST = "SELECT * FROM $layerid WHERE $user = ? and st_edituser = ? AND time_to >= ? ORDER BY time_from DESC LIMIT 1";
	private static final String SQL_SELECT_NEWEST2 = "SELECT * FROM $layerid WHERE $user = ? and st_edituser = ? AND ? BETWEEN time_from AND time_to ORDER BY time_from DESC LIMIT 1";
	private static final String SQL_SELECT_NEWEST_SYNC = "SELECT * FROM $layerid WHERE $deviceid = ? AND time_to >= ? ORDER BY time_from DESC LIMIT 1";
	private static final String SQL_UPDATE_BY_TIMETO = "UPDATE $layerid SET time_to = 'infinity' WHERE _orgid = ? and time_to >= ?";
	private static final String SQL_UPDATE_BY_GID = "UPDATE $layerid SET time_to = 'infinity', the_geom = ST_GeomFromText(?, 4326) WHERE gid = ?";
	private static final String SQL_DONOT_SYNC = "SELECT true FROM $layerid WHERE " + ATTR_DEVICE_ID + " = ? AND (" + ATTR_LOCAL_FLAG + " = '" + LOCAL_FLAG_TRUE + "' OR " + ATTR_LOCAL_FLAG + " IS NULL AND " + ATTR_USER + " <> '') LIMIT 1";
	private static final boolean XICS_UPDATE = Boolean.parseBoolean(Config.getString("DEVICELOCATION_XICS_UPDATE", "true"));
	private static final String[] XICS_DEVICE_TABLE = { "xedge_device", "xedge_training_device" };
	private static final String[] XICS_ALERTMSG_TABLE = { "xedge_alertmsg", "xedge_training_alertmsg" };
	private static final DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");

	private MapDB mapDB = MapDB.getMapDB();
	private GeometryFactory geometryFactory = new GeometryFactory();

	@Resource
	protected MapmasterInfoService mapmasterInfoService;
	@Resource
	protected TablemasterInfoService tablemasterInfoService;
	@Resource
	protected TrackDataService trackDataService;
	@Resource
	protected TrackmapInfoService trackmapInfoService;
	@Resource
	protected TracktableInfoService tracktableInfoService;
	@Resource
	protected XicsService xicsService;
	@Resource
	protected LocalgovInfoService localgovInfoService;
	@Resource
	protected H3indexService h3indexService;

	public void setConfig(PageDto pageDto) {
		net.sf.json.JSONObject json = new net.sf.json.JSONObject();
		for (String key : new String[] {
				"DEVICELOCATION_MIN_IINTERVAL",
				"DEVICELOCATION_MAX_IINTERVAL",
				"DEVICELOCATION_MAX_XICS_INTERVAL",
				"DEVICELOCATION_MIN_DISTANCE",
				"DEVICELOCATION_ALERT_INHIBIT_PERIOD",
				"DEVICELOCATION_DIALOG_RED",
				"DEVICELOCATION_DIALOG_YELLOW",
				"DEVICELOCATION_DIALOG_BLUE",
				"DEVICELOCATION_FONTSIZE_L",
				"DEVICELOCATION_FONTSIZE_M",
				"DEVICELOCATION_FONTSIZE_S",
				"DEVICELOCATION_ALERT_SOUND"
		}) {
			String value = Config.getString(key);
			if (value == null)
				return;
			json.put(key, value);
		}
		pageDto.setLocationInfoConfig(json);
	}

	/**
	 * 端末位置情報を更新する
	 * @param loginDataDto
	 * @param registername
	 * @param longitude
	 * @param latitude
	 * @param time
	 * @return
	 */
	public JSONObject update(LoginDataDto loginDataDto, LocalgovInfo localgovInfo, Double longitude, Double latitude, Date time, String deviceId, boolean sync,
			boolean xicsOnly) {
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet resultSet = null;
		JSONObject result = new JSONObject();
		try {
			String registername = loginDataDto.getRegistername();
			MapmasterInfo mapmasterInfo = mapmasterInfoService.findByLocalgovInfoId(localgovInfo.id);

			// 災害取得
			TrackData trackData = getTrackData(localgovInfo.id);

			// 端末位置レイヤを取得
			BeanMap condition = new BeanMap();
			condition.put(TablemasterInfoNames.mapmasterinfoid().toString(), mapmasterInfo.id);
			condition.put(TablemasterInfoNames.devicelocation().toString(), true);
			condition.put(TablemasterInfoNames.deleted().toString(), false);
			List<TablemasterInfo> tablemasterInfoList = tablemasterInfoService.findByCondition(condition);
			String devicelocationLayerId = null;
			if (tablemasterInfoList.size() > 0) {
				if (trackData != null) {
					TracktableInfo tracktableInfo = tracktableInfoService.findByTablemasterInfoIdAndTrackDataId(tablemasterInfoList.get(0).id, trackData.id);
					devicelocationLayerId = tracktableInfo.layerid;
				}
				else
					devicelocationLayerId = tablemasterInfoList.get(0).layerid;
			}
			else {
				return result;
			}

			// 移動方法
			String moveby = loginDataDto.getMoveby();
			if (moveby == null)
				moveby = "";

			// 端末位置の更新時刻
			Timestamp updateTime;
			if (time != null)
				updateTime = new Timestamp(time.getTime());
			else
				updateTime = new Timestamp(System.currentTimeMillis());
			int zoneOffset = Calendar.getInstance().get(Calendar.ZONE_OFFSET);

			conn = ExMapDB.getDataSourceConnection();
			boolean isTraining = (localgovInfo.testflgmode != null && localgovInfo.testflgmode != 0) || trackData != null && trackData.isTraining();
			int paramI = 1;

			// XICS からの取得用に deviceId と isTraining の取得のみを行う
			if (xicsOnly) {
				String sql = SQL_SELECT_NEWEST2.replace("$layerid", devicelocationLayerId).replace("$user", ATTR_USER);
				pstmt = conn.prepareStatement(sql);
				pstmt.setString(paramI++, registername);
				pstmt.setString(paramI++, loginDataDto.getLoginName());
				pstmt.setTimestamp(paramI++, updateTime);
				resultSet = pstmt.executeQuery();
				if (resultSet.next()) {
					deviceId = resultSet.getString(ATTR_DEVICE_ID);
				}
				pstmt.close();
				pstmt = null;
				result.put("deviceId", deviceId);
				result.put("isTraining", isTraining);
				return result;
			}

			// time_from が更新時刻より未来のレコードを削除する
			paramI = 1;
			// 位置情報受信
			if (!sync) {
				// 位置情報受信では入力者名とログイン名で削除する
				String sql = SQL_DELETE_BY_TIMEFROM.replace("$layerid", devicelocationLayerId).replace("$user", ATTR_USER);
				pstmt = conn.prepareStatement(sql);
				pstmt.setString(paramI++, registername);
				pstmt.setString(paramI++, loginDataDto.getLoginName());
			}
			// X-ICS　同期
			else {
				// 端末ID が同一で localflag が true のレコードがある場合は自分で保存したデータなので同期しない
				String sql = SQL_DONOT_SYNC.replace("$layerid", devicelocationLayerId);
				pstmt = conn.prepareStatement(sql);
				pstmt.setString(paramI++, deviceId);
				resultSet = pstmt.executeQuery();
				if (resultSet.next())
					return result;
				pstmt.close();
				pstmt = null;
				// X-ICS の同期では端末ID で削除する
				paramI = 1;
				sql = SQL_DELETE_BY_TIMEFROM_SYNC.replace("$layerid", devicelocationLayerId).replace("$deviceid", ATTR_DEVICE_ID);
				pstmt = conn.prepareStatement(sql);
				pstmt.setString(paramI++, deviceId);
			}
			pstmt.setTimestamp(paramI++, updateTime);
			pstmt.executeUpdate();
			pstmt.close();
			pstmt = null;

			// 指定された更新時刻以降の最新のレコードを検索する
			paramI = 1;
			// 位置情報ｊ受信
			if (!sync) {
				String sql = SQL_SELECT_NEWEST.replace("$layerid", devicelocationLayerId).replace("$user", ATTR_USER);
				pstmt = conn.prepareStatement(sql);
				pstmt.setString(paramI++, registername);
				pstmt.setString(paramI++, loginDataDto.getLoginName());
			}
			// X-ICS 同期
			else {
				String sql = SQL_SELECT_NEWEST_SYNC.replace("$layerid", devicelocationLayerId).replace("$deviceid", ATTR_DEVICE_ID);
				pstmt = conn.prepareStatement(sql);
				pstmt.setString(paramI++, deviceId);
			}
			pstmt.setTimestamp(paramI++, updateTime);
			resultSet = pstmt.executeQuery();
			Long featureId = null;
			Timestamp timeFrom = null;
			Long gid = null;
			String lastMoveby = "";
			//String deviceId = null;
			if (resultSet.next()) {
				featureId = resultSet.getLong("_orgid");
				deviceId = resultSet.getString(ATTR_DEVICE_ID);
				lastMoveby = resultSet.getString(ATTR_MOVE_BY);
				if (lastMoveby == null)
					lastMoveby = "";
				timeFrom = resultSet.getTimestamp("time_from");
				gid = resultSet.getLong("gid");
			}
			pstmt.close();
			pstmt = null;

			UserInfo userInfo = mapDB.getAuthIdUserInfo(loginDataDto.getEcomUser());
			Point point = geometryFactory.createPoint(new Coordinate(longitude, latitude));
			String wkt = point.toText();
			
			// 指定された更新時刻に地物が存在する場合、端末位置を更新
			if (featureId != null) {
	
				// 更新時刻が既存のレコードの time_from と同一の場合（ｅコミマップの関数では更新できない）
				if (updateTime.equals(timeFrom)) {
					String sql = SQL_UPDATE_BY_GID.replace("$layerid", devicelocationLayerId);
					pstmt = conn.prepareStatement(sql);
					pstmt.setString(1, wkt);
					pstmt.setLong(2, gid);
					pstmt.executeUpdate();
					pstmt.close();
					pstmt = null;
				}
				else {
					// time_to（削除予定時刻）が設定されている場合、それを 'infinity' に書き換える
					String sql = SQL_UPDATE_BY_TIMETO.replace("$layerid", devicelocationLayerId);
					pstmt = conn.prepareStatement(sql);
					pstmt.setLong(1, featureId);
					pstmt.setTimestamp(2, updateTime);
					pstmt.executeUpdate();
					pstmt.close();
					pstmt = null;
					// 端末位置を更新（ｅコミマップの API ではタイムゾーンの補正が必要）
					HashMap<String, String> attributes = new HashMap<>();
					attributes.put(ATTR_ORGANIZATION, localgovInfo.organization);
					//attributes.put(ATTR_MOVE_BY, moveby);
					attributes.put("time_from", new Timestamp(updateTime.getTime() - zoneOffset).toString());
					FeatureDB.updateFeature(userInfo, devicelocationLayerId, featureId, wkt, attributes, null);
				}
	
				// 「移動方法」が変化した場合
				if (!moveby.equals(lastMoveby)) {
					// １ミリ秒後に削除とする
					FeatureDB.deleteFeature(userInfo, devicelocationLayerId, featureId, null, new Timestamp(updateTime.getTime() + 1 - zoneOffset));
					// 地物を新規作成
					featureId = null;
				}
			}

			// 指定された更新時刻に地物が存在しない場合（削除済みを含む）、地物を新規作成
			if (featureId == null) {
				HashMap<String, String> attributes = new HashMap<>();
				if (deviceId == null)
					deviceId = UUID.randomUUID().toString();
				attributes.put(ATTR_DEVICE_ID, deviceId);
				attributes.put(ATTR_ORGANIZATION, localgovInfo.organization);
				attributes.put(ATTR_MOVE_BY, moveby);
				if (!sync) {
					attributes.put(EdituserAttrService.EDITUSER_ATTR_ID, loginDataDto.getLoginName());
					attributes.put(SitecodeAttrService.SITECODE_ATTR_ID, loginDataDto.getLocalgovInfo().sitecode);
					attributes.put(ATTR_LOCAL_FLAG, LOCAL_FLAG_TRUE);
				}
				else {
					attributes.put(ATTR_LOCAL_FLAG, LOCAL_FLAG_FALSE);
				}
				attributes.put(ATTR_USER, registername);
				attributes.put("time_from", new Timestamp(updateTime.getTime() - zoneOffset).toString());
				featureId = FeatureDB.insertFeature(userInfo, devicelocationLayerId, wkt, attributes);
			}

			// 未来の削除予定時刻（time_to）を設定する
			if (RECEIVE_TIMEOUT > 0) {
				Timestamp futureTime = new Timestamp(updateTime.getTime() + RECEIVE_TIMEOUT * 1000);
				FeatureDB.deleteFeature(userInfo, devicelocationLayerId, featureId, null, new Timestamp(futureTime.getTime() - zoneOffset));
			}

			// X-ICS テーブル更新
			//boolean isTraining = (localgovInfo.testflgmode != null && localgovInfo.testflgmode != 0) || trackData != null && trackData.isTraining();
			if (XicsUtil.isEnable() && XICS_UPDATE && !sync) {
				xicsUpdate(isTraining, deviceId, longitude, latitude, updateTime, localgovInfo.organization, loginDataDto.getRegistername(), moveby);
			}

			result.put("deviceId", deviceId);
			result.put("isTraining", isTraining);

		} catch (Exception e) {
			logger.error("LocationInfoAction", e);
			try {
				result.put("error", e.toString() );
			} catch (JSONException e1) {
			}

		} finally {
			try {
				if (pstmt != null)
					pstmt.close();
				if (conn != null)
					conn.close();
			} catch (SQLException e) {
			}
		}
		return result;
	}

	/**
	 * アラート範囲の検索を行う
	 * @param loginDataDto
	 * @param registername
	 * @param longitude
	 * @param latitude
	 * @param time
	 * @return
	 */
	public JSONObject alert(long localgovInfoId, Double longitude, Double latitude) {
		JSONObject result = new JSONObject();
		try {
			MapmasterInfo mapmasterInfo = mapmasterInfoService.findByLocalgovInfoId(localgovInfoId);
			result.put("alert", false);

			// 災害取得
			TrackData trackData = getTrackData(localgovInfoId);

			// アラート範囲レイヤを取得
			BeanMap condition = new BeanMap();
			condition.put(TablemasterInfoNames.mapmasterinfoid().toString(), mapmasterInfo.id);
			condition.put(TablemasterInfoNames.alertarea().toString(), true);
			condition.put(TablemasterInfoNames.deleted().toString(), false);
			List<TablemasterInfo> tablemasterInfoList = tablemasterInfoService.findByCondition(condition);
			List<String> alertareaLayerIds = new ArrayList<>();
			if (tablemasterInfoList.size() > 0) {
				for (TablemasterInfo tablemasterInfo : tablemasterInfoList) {
					if (trackData != null) {
						TracktableInfo tracktableInfo = tracktableInfoService.findByTablemasterInfoIdAndTrackDataId(tablemasterInfo.id, trackData.id);
						if (tracktableInfo == null)
							continue;
						alertareaLayerIds.add(tracktableInfo.layerid);
					}
					else
						alertareaLayerIds.add(tablemasterInfo.layerid);
				}
			}
			else {
				return result;
			}

			// アラート範囲レイヤを検索
			Point point = geometryFactory.createPoint(new Coordinate(longitude, latitude));
			Vector<LayerInfo> vecLayerInfo = new Vector<LayerInfo>();
			for (String alertareaLayerId : alertareaLayerIds)
				vecLayerInfo.add(mapDB.getLayerInfo(alertareaLayerId));
			//Long mapid = trackData != null && trackData.isTraining() ? mapmasterInfo.trainingmapid : mapmasterInfo.mapid;
			FeatureResultList alertFeatures = FeatureDB.searchFeatureBbox(null, /*mapid*/0, vecLayerInfo, null, null, null,
					0, 0, false, FeatureDB.GEOM_TYPE_GEOM, null, false, null, false, null);
			JSONArray alerts = new JSONArray();
			result.put("alerts",  alerts);
			for (FeatureResult featureR : alertFeatures.getResultIteratable()) {
				Geometry geom = featureR.getGeometry();
				// 範囲に含まれる場合はメッセージを出力
				if (geom.intersects(point)) {
					JSONObject alert = new JSONObject();
					result.put("alert", true);
					alert.put("title", featureR.getAttrResult(ATTR_TITLE).getAttrValue());
					alert.put("message", featureR.getAttrResult(ATTR_MESSAGE).getAttrValue());
					alert.put("alertLevel", featureR.getAttrResult(ATTR_ALERT_LEVEL).getAttrValue());
					alert.put("size", featureR.getAttrResult(ATTR_SIZE).getAttrValue());
					String val = featureR.getAttrResult(ATTR_BELL).getAttrValue();
					if (val != null)
						val = val.toLowerCase();
					alert.put("bell", val);
					alert.put("url", featureR.getAttrResult(ATTR_URL).getAttrValue());
					alerts.put(alert);
				}
			}

		} catch (Exception e) {
			logger.error("LocationInfoAction", e);
			try {
				result.put("error", e.toString());
			} catch (JSONException e1) {
			}
		}
		return result;
	}

	/**
	 * 現在の災害を取得する
	 * @param loginDataDto
	 * @return
	 */
	public TrackData getTrackData(long localgovInfoId) {

        // 災害取得
		List<TrackData> trackDataList = trackDataService.findByCurrentTrackDatas(localgovInfoId, false);
		List<TrackData> trainingTrackDataList = trackDataService.findByCurrentTrackDatas(localgovInfoId, true);
		if (trackDataList.size() > 0) {
			return trackDataList.get(0);
		}
		else if (trainingTrackDataList.size() > 0) {
			return trainingTrackDataList.get(0);
		}
		else
			return null;
	}

	/**
	 * X-ICS 端末位置テーブル更新
	 * @param loginDataDto
	 * @param registername
	 * @param longitude
	 * @param latitude
	 * @param time
	 * @throws JSONException
	 * @throws IOException
	 */
	private void xicsUpdate(boolean isTraining, String deviceId, Double longitude, Double latitude, Date time,
			String organization, String registername, String moveby) throws JSONException, IOException {
		String table = XICS_DEVICE_TABLE[isTraining ? 1 : 0];
		/*
		JSONObject condition = new JSONObject();
		condition.put("device_id", deviceId);
		JSONObject result = xicsService.search(table, condition);
		JSONObject body = result.has("body") ? result.getJSONObject("body") : new JSONObject();
		JSONArray recs = body.has("recs") ? body.getJSONArray("recs") : new JSONArray();
		*/
		JSONObject attrs = new JSONObject();
		attrs.put("device_id", deviceId);
		attrs.put("user", registername);
		attrs.put("location_date", dateFormat.format(time));
		attrs.put("longitude", StringUtils.substring(longitude.toString(), 0, 16));
		attrs.put("latitude", StringUtils.substring(latitude.toString(), 0, 16));
		attrs.put("organization", organization);
		attrs.put("move_by", moveby);
		attrs.put("h3_index", h3indexService.lonlatToCell(longitude, latitude));
		/*
		if (recs.length() > 0) {
			xicsService.update(table, recs.getJSONObject(0).getString("id_record"), attrs);
		}
		else {
		*/
			xicsService.insert(table, attrs);
		/*
		}
		*/
	}

	/**
	 * X-ICS アラートメッセージテーブルを検索する
	 * @param deviceId
	 * @param isTraining
	 * @return
	 * @throws JSONException
	 * @throws IOException
	 */
	public JSONObject alertFromXics(String deviceId, boolean isTraining) throws Exception {
		JSONObject result = new JSONObject();
		result.put("alert", false);
		if (!XicsUtil.isEnable())
			return result;
		String table = XICS_ALERTMSG_TABLE[isTraining ? 1 : 0];
		JSONObject condition= new JSONObject();
		condition.put("where", "device_id = '" + deviceId + "'");
		condition.put("order_by", "time_update desc limit 1");
		JSONObject json = xicsService.search(table, condition);
		if (json.has("body")) {
			JSONObject body = json.getJSONObject("body");
			if (body.has("recs")) {
				JSONArray recs = body.getJSONArray("recs");
				if (recs.length() > 0) {
					JSONArray alerts = new JSONArray();
					result.put("alerts", alerts);
					for (int i = 0; i < recs.length(); i++) {
						JSONObject rec = recs.getJSONObject(i);
						if (!rec.isNull("area_id")) {
							Date alertDate = dateFormat.parse(rec.optString("alert_date"));
							if (alertDate.getTime() + ALERTMSG_DURATION * 1000 >= new Date().getTime()) {
								JSONObject alert = new JSONObject();
								result.put("alert", true);
								alert.put("title", rec.optString("title"));
								alert.put("message", rec.optString("message"));
								alert.put("alertLevel", rec.optString("alert_level"));
								String size = rec.optString("size");
								alert.put("size", "18".equals(size) ? "大" : "16".equals(size) ? "中" : "12".equals(size) ? "小" : "中");
								alert.put("bell", "true".equalsIgnoreCase(rec.optString("bell")) ? "true" : "false");
								alert.put("url", rec.optString("url"));
								alerts.put(alert);
							}
						}
					}
				}
			}
		}

		return result;
	}

	/**
	 * 「移動方法」の選択肢を取得する
	 * @param localgovInfoId
	 * @param isTraining
	 * @return
	 */
	public String[] getMovebyOptions() {
		if (StringUtils.isNotEmpty(MOVEBY_OPTIONS)) {
			return MOVEBY_OPTIONS.split(",");
		}
		return null;
	}

}
