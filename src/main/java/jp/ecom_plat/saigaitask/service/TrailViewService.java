




package jp.ecom_plat.saigaitask.service;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.text.MessageFormat;

import jakarta.annotation.Resource;

import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

import jp.ecom_plat.map.db.AttrInfo;
import jp.ecom_plat.map.db.ExMapDB;
import jp.ecom_plat.map.db.LayerGroupInfo;
import jp.ecom_plat.map.db.LayerInfo;
import jp.ecom_plat.map.db.MapDB;
import jp.ecom_plat.map.db.MapInfo;
import jp.ecom_plat.map.db.MapLayerInfo;
import jp.ecom_plat.map.db.ViewInfo;
import jp.ecom_plat.map.file.SLDFile;
import jp.ecom_plat.saigaitask.util.SaigaiTaskDBLang;

@org.springframework.stereotype.Service
public class TrailViewService {
	private static final Logger logger = LogManager.getLogger(TrailViewService.class);
	private static final String VIEW_SUFFIX = "_trail";
	private static final MapDB mapDB = MapDB.getMapDB();
	private static final String SELECT_ALL_COLUMNS = "SELECT * FROM {0} WHERE false";
	private static final String DROP_VIEW = "DROP VIEW IF EXISTS {0}";
	private static final String CHECKIF_LAYER_EXISTS = "SELECT 1 FROM _layer WHERE layer_id = ?";
	private static final String INSERT_VIEW = "INSERT INTO _view (community_id, view_id, table_id, view_type, createuser, created) VALUES (?,?,?,?,?,now())";
	private static final String DELETE_VIEW = "DELETE FROM _view WHERE view_id = ?";
	/*
	private static final String CREATE_VIEW =
			  "CREATE OR REPLACE VIEW {0} AS\n"
			+ "SELECT {1} \n"
				// 次のレコードの time_from - 1msec を time_to とする、災害終了時刻を越えないように制限
			+ "	least(lead(time_from - interval '1 msec', 1, 'infinity') OVER (PARTITION BY _orgid, td.id ORDER BY time_from), td.endtime) time_to,\n"
				// POINT の集合より LINESTRING を生成する
			+ "	st_removerepeatedpoints(st_makeline(the_geom) OVER (PARTITION BY _orgid, td.id ORDER BY time_from))::geometry(LINESTRING) the_geom\n"
			+ "FROM {2} t1 INNER JOIN (\n"
				// track_data と join する
			+ "	SELECT id, starttime,\n"
					// null を 'infinity' で置き換える、また同時刻に複数の災害がある場合の対策
			+ "		least(coalesce(endtime, 'infinity'), lead(starttime) over (order by starttime) - interval '1 msec') endtime\n"
			+ "	FROM track_data\n"
			+ "	WHERE localgovinfoid = {3}\n"
				// 訓練 or 本番？
			+ "	AND trainingplandataid IS {4} NULL\n"
			+ "	AND NOT deleted\n"
			+ ") td\n"
			// time_from が災害の開始～終了に含まれるものを選択
			+ "ON t1.time_from BETWEEN td.starttime and td.endtime\n";
	*/
	/*
	// 上記 view の速度を改善
	private static final String CREATE_VIEW =
			  "CREATE OR REPLACE VIEW {0} AS\n"
			+ "SELECT {1}\n"
			+ "	t4._orgid, t4.gid, t4.time_from, t4.time_to, t4.the_geom\n"
			+ "FROM (\n"
			+ "	SELECT t2._orgid, t2.gid, t2.time_from, t2.time_to,\n"
					// POINT の集合より LINESTRING を生成する（高速化のため集計方法を変更））
			+ "		st_removerepeatedpoints(st_makeline(t3.the_geom ORDER BY t3.time_from))::geometry(LineString, 4326) the_geom\n"
			+ "	FROM (\n"
			+ "		SELECT t1._orgid, t1.gid, t1.time_from,\n"
						// 次のレコードの time_from - 1msec を time_to とする、災害終了時刻を越えないように制限
			+ "			LEAST(lead((t1.time_from - interval '1 msec'), 1, 'infinity') OVER (PARTITION BY t1._orgid, td.id ORDER BY t1.time_from), td.endtime) time_to,\n"
			+ "			td.starttime td_starttime\n"
			+ "		FROM {2} t1 INNER JOIN (\n"
						// track_data と join する
			+ "		 	SELECT id, starttime,\n"
							// null を 'infinity' で置き換える、また同時刻に複数の災害がある場合の対策
			+ "				LEAST(COALESCE(endtime, 'infinity'), (lead(starttime) OVER (ORDER BY starttime) - interval '1 msec')) endtime\n"
			+ "			FROM track_data\n"
			+ "			WHERE localgovinfoid = {3}\n"
						// 訓練 or 本番？
			+ "			AND trainingplandataid IS {4} NULL\n"
			+ "			AND NOT deleted\n"
			+ "		) td\n"
					// time_from が災害の開始～終了に含まれるものを選択
			+ "		ON t1.time_from BETWEEN td.starttime AND td.endtime\n"
				// 軌跡のデータを追加する
			+ "	) t2 INNER JOIN {2} t3\n"
			+ "	ON t2._orgid = t3._orgid\n"
				// 軌跡１つ（軌跡レイヤの１レコード）分のデータを集める
			+ "	AND t3.time_from BETWEEN t2.td_starttime AND t2.time_to\n"
				// 軌跡レイヤのレコードごとに GROUP BY
			+ "	GROUP BY t2._orgid, t2.gid, t2.time_from, t2.time_to\n"
			// time_from, time_to, the_geom, gid, _orgid 以外のカラムを追加する
			+ ") t4 INNER JOIN {2} t5\n"
			+ "ON t4.gid = t5.gid\n";
	*/
	// 軌跡を、多数の LINESTRING の集まりとして表示する
	private static final String CREATE_VIEW = """
			CREATE OR REPLACE VIEW {0} AS
			SELECT {1}
				-- １つ前のレコードの time_from を starttime として出力する
				to_char(lag(t1.time_from, 1, t1.time_to) OVER (PARTITION BY _orgid, td.id ORDER BY time_from), 'YYYY/MM/DD HH24:MI:SS') starttime,
				-- このレコードの time_from を endtime として出力する
				to_char(t1.time_from, 'YYYY/MM/DD HH24:MI:SS') endtime,
				-- 軌跡レイヤの time_to は災害の終了時刻とする（端末位置レイヤの time_to ではない）
				t1.time_from, td.endtime time_to,
				-- 別々の地物にするため _orgid を gid と同一にする
				t1.gid _orgid, t1.gid,
				-- 隣接する２点を結ぶ LINESTRING を生成する
				st_makeline(lag(t1.the_geom, 1, t1.the_geom) OVER (PARTITION BY _orgid, td.id ORDER BY time_from), t1.the_geom)::geometry(LINESTRING, 4326) the_geom
				FROM {2} t1 INNER JOIN (
					-- track_data と join する
					SELECT id, starttime,
						-- null を 'infinity' で置き換える、また同時刻に複数の災害がある場合の対策
						LEAST(COALESCE(track_data.endtime::timestamp with time zone, 'infinity'), lead(starttime) OVER (ORDER BY starttime) - interval '1 msec') endtime
					FROM track_data
					WHERE localgovinfoid = {3}
					-- 訓練 or 本番？
					AND trainingplandataid IS {4} NULL
					AND NOT deleted
				) td
				-- time_from が災害の開始～終了に含まれるものを選択
				ON t1.time_from BETWEEN td.starttime AND td.endtime
			""";
	// GeoServer に登録するための仮の view
	private static final String CREATE_DUMMY_VIEW = """
			CREATE OR REPLACE VIEW {0} AS
			SELECT {1}
				null::text starttime,
				null::text endtime,
				null::timestamp with time zone time_from, null::timestamp with time zone time_to,
				null::bigint _orgid, null::bigint gid,
				null::geometry(LineString, 4326) the_geom
			WHERE false
		""";
	private static final String INSERT_GEOMETRYTYPE = "INSERT INTO _geometry_type VALUES (?,?)";
	private static final String CREATE_TABLE = "CREATE TABLE {0} (gid bigint)";

	@Resource
	protected SaigaiTaskDBLang lang;
	@Resource
	TrackdataidAttrService trackdataidAttrService;
	@Resource
	EdituserAttrService edituserAttrService;
	@Resource
	protected SitecodeAttrService sitecodeAttrService;
	@Resource
	protected ParentfidAttrService parentfidAttrService;

	/**
	 *　Ｅxception 定義
	 * @author admin
	 *
	 */
	public static class TrailViewException extends RuntimeException {
		private static final long serialVersionUID = 1L;
		public TrailViewException(String msg) {
			super(msg);
		}
	};

	/**
	 * view の存在チェック
	 * @param localgovInfoId
	 * @param layerId
	 * @return
	 */
	public boolean exists(long localgovInfoId, String layerId) {
		try (Connection conn = ExMapDB.getDataSourceConnection();
			PreparedStatement pstmt = conn.prepareStatement(CHECKIF_LAYER_EXISTS)) {
			pstmt.setString(1, layerId + VIEW_SUFFIX);
			ResultSet resultSet = pstmt.executeQuery();
			return resultSet.next();
		} catch (SQLException e) {
			logger.error("", e);
			return false;
		}
	}

	/**
	 * レイヤID の事前チェック
	 * @param layerId
	 * @throws Exception
	 */
	public void createTest(String layerId) throws Exception {
		LayerInfo layerInfo = mapDB.getLayerInfo(layerId);
		if (layerInfo == null)
			throw new TrailViewException(lang.__("The layer {0} not exists.", layerId));
		if (layerInfo.type != LayerInfo.TYPE_LOCAL)
			throw new TrailViewException(lang.__("The layer {0} needs to be a registration info layer to create a trail layer.", layerId));
		if (!"POINT".equals(layerInfo.getGeometryType()))
			throw new TrailViewException(lang.__("Trail layer needs layer {0} Point type layer.", layerId));
		if (layerInfo.timeSeriesType != LayerInfo.TimeSeriesType.HISTORY)
			throw new TrailViewException(lang.__("The layer {0} needs to be time series layer to create a trail layer.", layerId));
		//if (exists(localgovInfoId, layerId))
		//	throw new TrailViewException(lang.__("trail view already created"));
	}

	/**
	 * view の作成
	 * @param localgovInfoId
	 * @param mapId
	 * @param layerId
	 * @param isTraining
	 * @throws Exception
	 */
	public void create(long localgovInfoId, long mapId, String layerId, boolean isTraining) throws Exception {
		try (Connection conn = ExMapDB.getDataSourceConnection();
			Statement stmt = conn.createStatement()) {
			createTest(layerId);

			// trackdataid/st_edituser カラムを追加
			trackdataidAttrService.alterTableAddTrackdataidColumnIfNotExists(layerId);
			edituserAttrService.alterTableAddEdituserColumnIfNotExists(layerId);
			sitecodeAttrService.alterTableAddSitecodeColumnIfNotExists(layerId);
			parentfidAttrService.alterTableAddParendfidColumnIfNotExists(layerId);

			// レイヤ情報追加
			LayerInfo layerInfo = mapDB.getLayerInfo(layerId);
			String viewLayerId = layerId + VIEW_SUFFIX;
			LayerInfo viewLayerInfo = layerInfo.cloneLayerInfo();
			viewLayerInfo.layerId = viewLayerId;
			viewLayerInfo.name = layerInfo.name + lang.__("(trail)");
			mapDB.insertLayerInfo(viewLayerInfo);

			// 「通過開始」「通過終了」の属性を追加する
			for (String[] attr : new String[][] {{"starttime", lang.__("通過開始")}, {"endtime", lang.__("通過終了")}}) {
				AttrInfo attrInfo = new AttrInfo(attr[0], attr[1], AttrInfo.STATUS_DEFAULT, 20, 0, AttrInfo.DATATYPE_DATETIME, "", true);
				mapDB.insertAttrInfo(viewLayerInfo, attrInfo);
			}
			
			// _view テーブルに登録されている場合は一旦削除する
			PreparedStatement pstmt = conn.prepareStatement(DELETE_VIEW);
			pstmt.setString(1, viewLayerId);
			pstmt.executeUpdate();
			pstmt.close();

			// veiw が存在する場合は一旦削除する
			String dropView = MessageFormat.format(DROP_VIEW, viewLayerId);
			stmt.executeUpdate(dropView);

			// 全カラムを取得
			ResultSet resultSet = stmt.executeQuery(MessageFormat.format(SELECT_ALL_COLUMNS, layerId));
			ResultSetMetaData meta = resultSet.getMetaData();
			StringBuilder columns = new StringBuilder();
			StringBuilder selectList = new StringBuilder();
			int colCount = meta.getColumnCount();
			for (int i = 0; i < colCount; i++) {
				String colName = meta.getColumnName(i + 1);
				// time_to, the_geom 等を除外
				if ("time_to".equals(colName) || "the_geom".equals(colName) || "time_from".equals(colName) ||
						"gid".equals(colName) || "_orgid".equals(colName))
					continue;
				columns.append(colName).append(",");

				// GeoServer に登録する仮の view のための select list
				selectList.append("null::").append(meta.getColumnTypeName(i + 1))
					.append(" ").append(colName).append(",");
			}

			// 地図情報を追加
			MapInfo mapInfo = mapDB.getMapInfo(mapId);
			MapLayerInfo mapLayerInfo = mapDB.getMapLayerInfo(mapId, layerId);
			MapLayerInfo viewMapLayerInfo = mapLayerInfo.cloneMapLayerInfo();
			viewMapLayerInfo.layerId = viewLayerId;
			viewMapLayerInfo.layerName = viewLayerInfo.name;
			viewMapLayerInfo.attrNameId = "starttime";
			mapDB.insertMapLayerInfo(mapInfo, viewMapLayerInfo);
			mapDB.updateMapInfoModified(mapInfo, new Timestamp(System.currentTimeMillis()));
			mapDB.updateLayerInfo(viewLayerInfo);

			// _geometry_type 追加
			pstmt = conn.prepareStatement(INSERT_GEOMETRYTYPE);
			pstmt.setString(1, viewLayerId);
			pstmt.setString(2, "LINESTRING");
			pstmt.executeUpdate();
			pstmt.close();

			//　_grouplayer 追加
			LayerGroupInfo.insert(mapInfo.communityId, mapInfo.groupId, viewLayerId, LayerGroupInfo.SHARE_ALL);

			// _view テーブルに追加
			pstmt = conn.prepareStatement(INSERT_VIEW);
			pstmt.setInt(1, mapInfo.communityId);
			pstmt.setString(2, viewLayerId);
			pstmt.setString(3, layerId);
			pstmt.setInt(4, ViewInfo.ViewType.NORMAL.value());
			pstmt.setInt(5, mapInfo.userId);
			pstmt.executeUpdate();
			pstmt.close();

			// 0 行を返す仮の view を作成する（正式の view は登録に時間がかかりタイムアウトすることがあるため）
			String emptyView = MessageFormat.format(CREATE_DUMMY_VIEW.replace("'", "''"), viewLayerId, selectList);
			stmt.executeUpdate(emptyView);

			// GeoServer に登録
			// 念のため一旦削除
			try {
				mapDB.deleteGeoServerFeature(viewLayerId);
			}catch(Exception e) {
			}
			mapDB.createGeoServerFeature(viewLayerId);

			// 時系列化
			mapDB.setTimeSeriesType(viewLayerInfo);

			// 仮の view を正式のものに差換える
			String createView = MessageFormat.format(CREATE_VIEW.replace("'", "''"), viewLayerId, columns, layerId,
				String.valueOf(localgovInfoId), isTraining ? "NOT" : "");
			stmt.executeUpdate(createView);

			// SLDファイルをコピーする
			//File sldFile = SLDFile.getCommunitySldFile(mapInfo.communityId, viewLayerId);
			File sldFile = new File(SLDFile.getCommunitySldPath(mapInfo.communityId, viewLayerId, null/* String styleId*/));
			//File defaultSldFile = SLDFile.getDefaultSldFile("LINESTRING");
			File defaultSldFile = new File(SLDFile.getDefaultSldPath("LINESTRING"));
			FileUtils.copyFile(defaultSldFile, sldFile);

		}
	}

	/**
	 * view 削除
	 * @param mapId
	 * @param layerId
	 * @throws Exception
	 */
	public void drop(long mapId, String layerId) throws Exception {
		try (Connection conn = ExMapDB.getDataSourceConnection();
				Statement stmt = conn.createStatement()) {
			String viewLayerId = layerId + VIEW_SUFFIX;
			MapInfo mapInfo = mapDB.getMapInfo(mapId);

			// 全カラムを取得
			ResultSet resultSet = stmt.executeQuery(MessageFormat.format(SELECT_ALL_COLUMNS, layerId));
			ResultSetMetaData meta = resultSet.getMetaData();
			StringBuilder selectList = new StringBuilder();
			int colCount = meta.getColumnCount();
			for (int i = 0; i < colCount; i++) {
				String colName = meta.getColumnName(i + 1);
				// time_to, the_geom 等を除外
				if ("time_to".equals(colName) || "the_geom".equals(colName) || "time_from".equals(colName) ||
						"gid".equals(colName) || "_orgid".equals(colName))
					continue;

				// GeoServer に登録する仮の view のための select list
				selectList.append("null::").append(meta.getColumnTypeName(i + 1))
					.append(" ").append(colName).append(",");
			}

			// 0 行を返す仮の view に置き換える（正式の view は削除に時間がかかることがあるため）
			try {
				stmt.executeUpdate(MessageFormat.format(DROP_VIEW, viewLayerId));
				String emptyView = MessageFormat.format(CREATE_DUMMY_VIEW.replace("'", "''"), viewLayerId, selectList);
				stmt.executeUpdate(emptyView);
			} catch (Exception e) {
				logger.error("", e);
			}

			// GeoServer のレイヤを削除
			try {
				mapDB.deleteGeoServerFeature(viewLayerId);
			} catch (Exception e) {
				logger.error("", e);
			}

			// 仮の view を削除
			try {
				stmt.executeUpdate(MessageFormat.format(DROP_VIEW, viewLayerId));
			} catch (Exception e) {
				logger.error("", e);
			}

			// _view テーブルから削除
			try {
				PreparedStatement pstmt = conn.prepareStatement(DELETE_VIEW);
				pstmt.setString(1, viewLayerId);
				pstmt.executeUpdate();
				pstmt.close();
			} catch (Exception e) {
				logger.error("", e);
			}

			// エラー回避のためダミーのテーブルを作成
			stmt.executeUpdate(MessageFormat.format(CREATE_TABLE, viewLayerId));

			// レイヤと関連テーブルを削除
			mapDB.deleteLayerRelation(mapInfo.communityId, viewLayerId, mapId);
		}
	}
}
