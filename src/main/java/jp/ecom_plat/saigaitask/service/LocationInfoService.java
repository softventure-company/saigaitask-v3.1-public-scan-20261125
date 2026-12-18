package jp.ecom_plat.saigaitask.service;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.UUID;
import java.util.Vector;

import javax.sql.DataSource;

import jakarta.annotation.Resource;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.seasar.extension.jdbc.JdbcManager;
import org.seasar.extension.jdbc.manager.JdbcManagerImpl;
import org.seasar.framework.beans.util.BeanMap;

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
import jp.ecom_plat.saigaitask.service.db.TracktableInfoService;
import jp.ecom_plat.saigaitask.service.xics.DeviceLocationXicsService.LocationInfoParam;
import jp.ecom_plat.saigaitask.service.xics.XicsService;
import jp.ecom_plat.saigaitask.util.Config;
import jp.ecom_plat.saigaitask.util.XicsUtil;
import net.postgis.jdbc.PGgeometry;

@org.springframework.stereotype.Service
public class LocationInfoService {
	private static final Logger logger = LogManager.getLogger(LocationInfoService.class);
	private static final String LOCAL_FLAG_TRUE = "◎";
	private static final String LOCAL_FLAG_FALSE = "-";
	private static final int RECEIVE_TIMEOUT = Integer.parseInt(Config.getString("DEVICELOCATION_RECEIVE_TIMEOUT", "-1"));
	private static final int ALERTMSG_DURATION = Integer.parseInt(Config.getString("DEVICELOCATION_ALERTMSG_DURATION", "60"));
	public static final String ATTR_DEVICE_ID = Config.getString("DEVICELOCATION_ATTR_DEVICE_ID", "device_id");
	public static final String ATTR_USER = Config.getString("DEVICELOCATION_ATTR_USER", "device_user");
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
	private static final String SQL_SELECT_NEWEST = "SELECT * FROM $layerid WHERE $user = ? and st_edituser = ? AND ? BETWEEN time_from AND time_to ORDER BY time_from DESC LIMIT 1";
	private static final String SQL_SELECT_NEWEST_SYNC = "SELECT * FROM $layerid WHERE $deviceid = ? AND ? BETWEEN time_from AND time_to ORDER BY time_from DESC LIMIT 1";
	private static final String SQL_DELETE_BY_TIMETO = "DELETE FROM $layerid WHERE $user = ? and st_edituser = ? and time_to >= ?";
	private static final String SQL_DELETE_BY_TIMETO_SYNC = "DELETE FROM $layerid WHERE $deviceid = ? AND time_to >= ?";
	private static final String SQL_DONOT_SYNC = "SELECT true FROM $layerid WHERE " + ATTR_DEVICE_ID + " = ? AND (" + ATTR_LOCAL_FLAG + " = '" + LOCAL_FLAG_TRUE + "' OR " + ATTR_LOCAL_FLAG + " IS NULL AND " + ATTR_USER + " <> '') LIMIT 1";
	private static final String SQL_GET_GIDSEQ = "SELECT nextval('$layerid_gid_seq')";
	private static final String SQL_SET_GIDSEQ = "SELECT setval('$layerid_gid_seq', ?)";
	private static final String SQL_INSERT = "INSERT INTO $layerid (userid,moduserid,created,modified,time_from,time_to,gid,_orgid, the_geom,"
			+ ATTR_USER + ", " + ATTR_DEVICE_ID + "," + ATTR_ORGANIZATION + "," + ATTR_MOVE_BY + "," + ATTR_LOCAL_FLAG + ",st_edituser,trackdataid,st_sitecode" + ") "
			+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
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
	protected TracktableInfoService tracktableInfoService;
	@Resource
	protected XicsService xicsService;
	@Resource
	protected LocalgovInfoService localgovInfoService;
	@Resource
	protected JdbcManager jdbcManager;

	public void setConfig(PageDto pageDto) {
		org.json.JSONObject json = new org.json.JSONObject();
		for (String key : new String[] {
				"DEVICELOCATION_MIN_IINTERVAL",
				"DEVICELOCATION_MAX_IINTERVAL",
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

	private class LayerData {
		public LayerData(long _orgid, long gid, net.postgis.jdbc.geometry.Geometry theGeom, Timestamp timeFrom, Timestamp timeTo, String moveBy,
				String organization, String user, Timestamp created) {
			this._orgid = _orgid;
			this.gid = gid;
			this.theGeom = theGeom;
			this.timeFrom = timeFrom;
			this.timeTo = timeTo;
			this.moveBy = moveBy;
			this.user = user;
			this.organization = organization;
			this.created = created;
		}
		private long _orgid;
		private long gid;
		private net.postgis.jdbc.geometry.Geometry theGeom;
		private Timestamp timeFrom;
		private Timestamp timeTo;
		private String moveBy;
		private String organization;
		private String user;
		private Timestamp created;
	}

	/**
	 * 位置情報受信
	 * @param loginDataDto
	 * @param localgovInfo2 
	 * @param localgovInfo
	 * @param longitude
	 * @param latitude
	 * @param xicsOnly 
	 * @param b 
	 * @param object 
	 * @return
	 */
	public JSONObject update(LoginDataDto loginDataDto, LocalgovInfo localgovInfo2, Double longitude, Double latitude, Date time,
			boolean xicsOnly) {
		Connection conn = null;
		JSONObject result = new JSONObject();
		try {
			LocalgovInfo localgovInfo = loginDataDto.getLocalgovInfo();

			// 災害取得
			TrackData trackData = getTrackData(localgovInfo.id);

			// 端末位置レイヤを取得
			String devicelocationLayerId = getDeviceLocationLayer(localgovInfo.id, trackData);
			if (devicelocationLayerId == null)
				return result;

			// 端末位置の更新時刻
			Timestamp updateTime;
			if (time != null)
				updateTime = new Timestamp(time.getTime());
			else
				updateTime = new Timestamp(System.currentTimeMillis());

			// Connection 取得
			DataSource dataSource = ((JdbcManagerImpl)jdbcManager).getDataSource();
			conn = dataSource.getConnection();

			// XICS からの取得用に deviceId と isTraining の取得のみを行う
			if (xicsOnly) {
				String sql = SQL_SELECT_NEWEST.replace("$layerid", devicelocationLayerId).replace("$user", ATTR_USER);
				PreparedStatement pstmt = conn.prepareStatement(sql);
				int paramI = 1;
				pstmt.setString(paramI++, loginDataDto.getRegistername());
				pstmt.setString(paramI++, loginDataDto.getLoginName());
				pstmt.setTimestamp(paramI++, updateTime);
				ResultSet resultSet = pstmt.executeQuery();
				String deviceId = null;
				if (resultSet.next()) {
					deviceId = resultSet.getString(ATTR_DEVICE_ID);
				}
				pstmt.close();
				pstmt = null;
				result.put("deviceId", deviceId);
				result.put("isTraining", trackData.isTraining());
				return result;
			}

			List<LocationInfoParam> paramList = new ArrayList<>();
			if (updateTime == null)
				 updateTime = new Timestamp(System.currentTimeMillis());
			paramList.add(new LocationInfoParam(
					null,
					updateTime,
					longitude,
					latitude,
					loginDataDto.getMoveby(),
					localgovInfo.organization,
					loginDataDto.getRegistername()
			));

			// 更新系 SQL の Prepare
			String sql = SQL_DELETE_BY_TIMETO.replace("$layerid", devicelocationLayerId).replace("$user", ATTR_USER);
			PreparedStatement pstmtDelete = conn.prepareStatement(sql);
			sql = SQL_INSERT.replace("$layerid", devicelocationLayerId);
			PreparedStatement pstmtInsert = conn.prepareStatement(sql);

			// 端末位置更新を実行
			update(localgovInfo.id, null, paramList, conn, false, pstmtDelete, pstmtInsert, devicelocationLayerId, result,
					loginDataDto.getLoginName(), loginDataDto.getLoginName(), trackData.id, localgovInfo.getSitecode());

			// 更新系 SQL の実行
			pstmtDelete.executeBatch();
			pstmtInsert.executeBatch();
			pstmtDelete.close();
			pstmtInsert.close();

			// X-ICS テーブル更新
			if (XicsUtil.isEnable() && XICS_UPDATE) {
				boolean isTraining = (localgovInfo.testflgmode != null && localgovInfo.testflgmode != 0) || trackData != null && trackData.isTraining();
				xicsUpdate(isTraining, result.getString("deviceId"), longitude, latitude, updateTime, localgovInfo.organization, loginDataDto.getRegistername(), loginDataDto.getMoveby());
			}

		} catch (Exception e) {
			logger.error("LocationInfoService04", e);
			result.put("error", e.toString() );

		} finally {
			try {
				if (conn != null) {
					conn.close();
				}
			} catch (SQLException e) {
			}
		}
		return result;
	}

	/**
	 * X-ICS 同期
	 * @param localgovInfoId
	 * @param deviceIdParamListMap
	 */
	public void update(Long localgovInfoId, Map<String, List<LocationInfoParam>> deviceIdParamListMap) {
		Connection conn = null;
		try {

			// 災害取得
			TrackData trackData = getTrackData(localgovInfoId);

			// 端末位置レイヤを取得
			String devicelocationLayerId = getDeviceLocationLayer(localgovInfoId, trackData);
			if (devicelocationLayerId == null)
				return;

			// Connection 取得
			DataSource dataSource = ((JdbcManagerImpl)jdbcManager).getDataSource();
			conn = dataSource.getConnection();
			conn.setAutoCommit(false);

			// 更新系の SQL は、バッチ更新を利用して全デバイス分をまとめて実行する
			String sql = SQL_DELETE_BY_TIMETO_SYNC.replace("$layerid", devicelocationLayerId).replace("$deviceid", ATTR_DEVICE_ID);
			PreparedStatement pstmtDelete = conn.prepareStatement(sql);
			sql = SQL_INSERT.replace("$layerid", devicelocationLayerId);
			PreparedStatement pstmtInsert = conn.prepareStatement(sql);

			// 端末位置更新を実行
			for (Entry<String, List<LocationInfoParam>> ent : deviceIdParamListMap.entrySet()) {
				update(localgovInfoId, ent.getKey(), ent.getValue(), conn, true, pstmtDelete, pstmtInsert, devicelocationLayerId, new JSONObject(),
						null, null, trackData.id, null);
			}

			// DELETE のバッチ実行
			int[] ret = pstmtDelete.executeBatch();

			// INSERT のバッチ実行
			ret = pstmtInsert.executeBatch();

			pstmtDelete.close();
			pstmtInsert.close();
			conn.commit();

		} catch (Exception e) {
			logger.error("LocationInfoService04", e);

		} finally {
			try {
				if (conn != null) {
					conn.setAutoCommit(true);
					conn.close();
				}
			} catch (SQLException e) {
			}
		}
	}

	/**
	 * 端末位置レイヤを取得する
	 * @param localgovInfoId
	 * @param trackData
	 * @return
	 */
	private String getDeviceLocationLayer(Long localgovInfoId, TrackData trackData) {
		MapmasterInfo mapmasterInfo = mapmasterInfoService.findByLocalgovInfoId(localgovInfoId);
		BeanMap condition = new BeanMap();
		condition.put(TablemasterInfoNames.mapmasterinfoid().toString(), mapmasterInfo.id);
		condition.put(TablemasterInfoNames.devicelocation().toString(), true);
		condition.put(TablemasterInfoNames.deleted().toString(), false);
		List<TablemasterInfo> tablemasterInfoList = tablemasterInfoService.findByCondition(condition);
		if (tablemasterInfoList.size() > 0) {
			if (trackData != null) {
				TracktableInfo tracktableInfo = tracktableInfoService.findByTablemasterInfoIdAndTrackDataId(tablemasterInfoList.get(0).id, trackData.id);
				return tracktableInfo.layerid;
			}
			else
				return tablemasterInfoList.get(0).layerid;
		}
		else {
			return null;
		}
	}

	/**
	 * 端末位置情報を更新する（共通）
	 * @param loginDataDto
	 * @param registername
	 * @param longitude
	 * @param latitude
	 * @param time
	 * @return
	 * @throws SQLException 
	 */
	private void update(Long localgovInfoId, String deviceId, List<LocationInfoParam> paramList, Connection conn, boolean sync,
			PreparedStatement pstmtDelete, PreparedStatement pstmtInsert, String devicelocationLayerId, JSONObject result,
			String loginName, String loginUser, Long trackDataId, String siteCode) throws SQLException {
		PreparedStatement pstmt = null;
		ResultSet resultSet = null;
		try {
			UserInfo userInfo = mapDB.getAuthIdUserInfo(new LoginDataDto().getEcomUser());
			List<LayerData> layerDataList = new ArrayList<>();
			String lastMoveby = "";

			// 端末位置の更新時刻
			Timestamp updateTime = paramList.get(0).time;
			String registername = paramList.get(0).user;

			// time_to が更新時刻より未来のレコードを削除する
			int paramI = 1;
			// 位置情報受信
			if (!sync) {
				// 位置情報受信では入力者名とログイン名で削除する
				pstmtDelete.setString(paramI++, registername);
				pstmtDelete.setString(paramI++, loginName);
			}
			// X-ICS 同期
			else {
				// 端末ID が同一で localflag が true のレコードがある場合は自分で保存したデータなので同期しない
				String sql = SQL_DONOT_SYNC.replace("$layerid", devicelocationLayerId);
				pstmt = conn.prepareStatement(sql);
				pstmt.setString(paramI++, deviceId);
				resultSet = pstmt.executeQuery();
				if (resultSet.next())
					return;
				pstmt.close();
				pstmt = null;
				// X-ICS の同期では端末ID で削除する
				paramI = 1;
				pstmtDelete.setString(paramI++, deviceId);
			}
			pstmtDelete.setTimestamp(paramI++, updateTime);
			pstmtDelete.addBatch();

			// 指定された更新時刻が time_from と time_to の間にあるレコードを検索する
			paramI = 1;
			// 位置情報ｊ受信
			if (!sync) {
				String sql = SQL_SELECT_NEWEST.replace("$layerid", devicelocationLayerId).replace("$user", ATTR_USER);
				pstmt = conn.prepareStatement(sql);
				pstmt.setString(paramI++, registername);
				pstmt.setString(paramI++, loginName);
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

			// 指定された更新時刻に地物が存在する場合
			if (resultSet.next()) {
				lastMoveby = resultSet.getString(ATTR_MOVE_BY);
				if (lastMoveby == null)
					lastMoveby = "";

				// そのレコードをメモリ上に読み込む
				layerDataList.add(new LayerData(
						resultSet.getLong("_orgid"),
						resultSet.getLong("gid"),
						((PGgeometry)resultSet.getObject("the_geom")).getGeometry(),
						resultSet.getTimestamp("time_from"),
						resultSet.getTimestamp("time_to"),
						lastMoveby,
						resultSet.getString(ATTR_ORGANIZATION),
						resultSet.getString(ATTR_USER),
						resultSet.getTimestamp("created")
				));
				deviceId = resultSet.getString(ATTR_DEVICE_ID);
			}
			pstmt.close();
			pstmt = null;

			// gid 用の sequence を取得
			String sql = SQL_GET_GIDSEQ.replace("$layerid", devicelocationLayerId);
			pstmt = conn.prepareStatement(sql);
			resultSet = pstmt.executeQuery();
			resultSet.next();
			long gidSeq = resultSet.getLong(1);

			// 全入力データの一括処理
			for (LocationInfoParam param : paramList) {
				registername = param.user;

				// 移動方法
				String moveby = param.moveBy;
				if (moveby == null)
					moveby = "";

				// 端末位置の更新時刻
				updateTime = param.time;

				// 指定された更新時刻以降の最新のレコードを検索する
				paramI = 1;
				featureId = null;
				net.postgis.jdbc.geometry.Point point = new net.postgis.jdbc.geometry.Point(param.longitude, param.latitude);
				LayerData layerData = layerDataList.isEmpty() ? null : layerDataList.get(layerDataList.size() - 1);

				// 指定された更新時刻に地物が存在する場合
				if (layerData != null && layerData.timeTo.getTime() >= updateTime.getTime()) {
					featureId = layerData._orgid;
					//deviceId = layerData.deviceId;
					lastMoveby = layerData.moveBy;
					if (lastMoveby == null)
						lastMoveby = "";
					timeFrom = layerData.timeFrom;

					// 更新時刻が既存のレコードの time_from と同一の場合
					if (updateTime.equals(timeFrom)) {
						layerData.theGeom = point;
						layerData.timeTo = new Timestamp(updateTime.getTime() + RECEIVE_TIMEOUT * 1000);
					}
					else {
						// time_to を、指定時刻 - 1ms に設定する
						layerData.timeTo = new Timestamp(updateTime.getTime() - 1);
						// レコード追加
						layerData = new LayerData(
								featureId,
								gidSeq++,
								point,
								updateTime,
								new Timestamp(updateTime.getTime() + RECEIVE_TIMEOUT * 1000),
								lastMoveby,
								layerData.organization,
								layerData.user,
								null
						);
						layerDataList.add(layerData);
					}

					// 「移動方法」が変化した場合
					if (!moveby.equals(lastMoveby)) {
						// １ミリ秒後に削除とする
						//FeatureDB.deleteFeature(userInfo, devicelocationLayerId, featureId, null, new Timestamp(updateTime.getTime() + 1 - zoneOffset));
						layerData.timeTo = new Timestamp(updateTime.getTime() + 1);
						// 地物を新規作成
						featureId = null;
					}
				}

				// 指定された更新時刻に地物が存在しない場合（削除済みを含む）、地物を新規作成
				if (featureId == null) {
					HashMap<String, String> attributes = new HashMap<>();
					if (deviceId == null)
						deviceId = UUID.randomUUID().toString();
					featureId = gidSeq++;
					layerData = new LayerData(
							featureId,
							featureId,
							point,
							updateTime,
							new Timestamp(updateTime.getTime() + RECEIVE_TIMEOUT * 1000),
							moveby,
							param.organization,
							param.user,
							null
					);
					layerDataList.add(layerData);
				}

				result.put("deviceId", deviceId);
			}

			// DB 更新
			Timestamp now = new Timestamp(System.currentTimeMillis());
			for (LayerData _layerData : layerDataList) {
				paramI = 1;
				pstmtInsert.setInt(paramI++, userInfo.userId);							// userid
				// 既存レコードの更新
				if (_layerData.created != null) {
					pstmtInsert.setInt(paramI++, userInfo.userId);						// moduserid
					pstmtInsert.setTimestamp(paramI++, _layerData.created);				// created
					pstmtInsert.setTimestamp(paramI++, now);								// modified
				}
				// 新規追加
				else {
					pstmtInsert.setNull(paramI++, Types.INTEGER);						// moduserid
					pstmtInsert.setTimestamp(paramI++, now);								// created
					pstmtInsert.setNull(paramI++, Types.TIMESTAMP);						// modified
				}
				pstmtInsert.setTimestamp(paramI++, _layerData.timeFrom);					// time_from
				pstmtInsert.setTimestamp(paramI++, _layerData.timeTo);					// time_to
				pstmtInsert.setLong(paramI++, _layerData.gid);							// gid
				pstmtInsert.setLong(paramI++, _layerData._orgid);							// _orgid
				pstmtInsert.setObject(paramI++, new PGgeometry(_layerData.theGeom));		// the_geom
				pstmtInsert.setString(paramI++, _layerData.user);							// 使用者
				pstmtInsert.setString(paramI++, deviceId);								// デバイスID
				pstmtInsert.setString(paramI++, _layerData.organization);					// 組織
				pstmtInsert.setString(paramI++, _layerData.moveBy);						// 移動方法
				pstmtInsert.setString(paramI++, sync ? LOCAL_FLAG_FALSE : LOCAL_FLAG_TRUE);
																						// ローカルフラグ
				pstmtInsert.setString(paramI++, loginUser);								// st_edituser
				pstmtInsert.setLong(paramI++, trackDataId);								// trackdataid
				pstmtInsert.setString(paramI++, siteCode);
				pstmtInsert.addBatch();
			}

			// gid 用の sequence を更新
			sql = SQL_SET_GIDSEQ.replace("$layerid", devicelocationLayerId);
			pstmt = conn.prepareStatement(sql);
			pstmt.setLong(1, gidSeq - 1);
			pstmt.executeQuery();
			pstmt.close();
			pstmt = null;

		} finally {
			try {
				if (pstmt != null)
					pstmt.close();
			} catch (SQLException e) {
			}
		}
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
			String alertareaLayerId = null;
			if (tablemasterInfoList.size() > 0) {
				if (trackData != null) {
					TracktableInfo tracktableInfo = tracktableInfoService.findByTablemasterInfoIdAndTrackDataId(tablemasterInfoList.get(0).id, trackData.id);
					alertareaLayerId = tracktableInfo.layerid;
				}
				else
					alertareaLayerId = tablemasterInfoList.get(0).layerid;
			}
			else {
				return result;
			}

			// アラート範囲レイヤを検索
			Point point = geometryFactory.createPoint(new Coordinate(longitude, latitude));
			Vector<LayerInfo> vecLayerInfo = new Vector<LayerInfo>();
			vecLayerInfo.add(mapDB.getLayerInfo(alertareaLayerId));
			Long mapid = trackData != null && trackData.isTraining() ? mapmasterInfo.trainingmapid : mapmasterInfo.mapid;
			FeatureResultList alertFeatures = FeatureDB.searchFeatureBbox(null, mapid, vecLayerInfo, null, null, null,
					0, 0, false, FeatureDB.GEOM_TYPE_GEOM, null, false, null, false, null);
			for (FeatureResult featureR : alertFeatures.getResultIteratable()) {
				Geometry geom = featureR.getGeometry();
				// 範囲に含まれる場合はメッセージを出力
				if (geom.intersects(point)) {
					result.put("alert", true);
					result.put("title", featureR.getAttrResult(ATTR_TITLE).getAttrValue());
					result.put("message", featureR.getAttrResult(ATTR_MESSAGE).getAttrValue());
					result.put("alertLevel", featureR.getAttrResult(ATTR_ALERT_LEVEL).getAttrValue());
					result.put("size", featureR.getAttrResult(ATTR_SIZE).getAttrValue());
					result.put("bell", featureR.getAttrResult(ATTR_BELL).getAttrValue());
					result.put("url", featureR.getAttrResult(ATTR_URL).getAttrValue());
					break;
				}
			}

		} catch (Exception e) {
			logger.error("LocationInfoService04", e);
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
					JSONObject rec = recs.getJSONObject(0);
					if (!rec.isNull("area_id")) {
						Date alertDate = dateFormat.parse(rec.getString("alert_date"));
						if (alertDate.getTime() + ALERTMSG_DURATION * 1000 >= new Date().getTime()) {
							result.put("alert", true);
							result.put("title", rec.getString("title"));
							result.put("message", rec.getString("message"));
							result.put("alertLevel", rec.getString("alert_level"));
							String size = rec.getString("size");
							result.put("size", "18".equals(size) ? "大" : "16".equals(size) ? "中" : "12".equals(size) ? "小" : "中");
							result.put("bell", "true".equals(rec.getString("bell")) ? "あり" : "なし");
							result.put("url", rec.getString("url"));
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
