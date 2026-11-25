package jp.ecom_plat.saigaitask.service;

import java.io.BufferedOutputStream;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;

import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.SocketException;
import java.net.URL;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TimeZone;
import java.util.UUID;
import java.util.Vector;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import jakarta.annotation.Resource;
import javax.net.ssl.SSLException;
import jakarta.transaction.HeuristicMixedException;
import jakarta.transaction.HeuristicRollbackException;
import jakarta.transaction.RollbackException;
import jakarta.transaction.SystemException;
import jakarta.transaction.UserTransaction;

import org.apache.commons.io.output.TeeOutputStream;
import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPReply;
import org.apache.commons.net.ftp.FTPSClient;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.geotools.filter.AndImpl;
import org.geotools.filter.AttributeExpressionImpl;
import org.geotools.filter.IsEqualsToImpl;
import org.geotools.filter.IsGreaterThanImpl;
import org.geotools.filter.IsGreaterThanOrEqualToImpl;
import org.geotools.filter.IsLessThenImpl;
import org.geotools.filter.IsLessThenOrEqualToImpl;
import org.geotools.filter.LiteralExpressionImpl;
import org.geotools.api.style.ExternalGraphic;
import org.geotools.api.style.FeatureTypeStyle;
import org.geotools.api.style.Fill;
import org.geotools.styling.GraphicImpl;
import org.geotools.api.style.LineSymbolizer;
import org.geotools.api.style.Mark;
import org.geotools.api.style.NamedLayer;
import org.geotools.api.style.PointSymbolizer;
import org.geotools.api.style.PolygonSymbolizer;
import org.geotools.api.style.Rule;
import org.geotools.xml.styling.SLDParser;
import org.geotools.api.style.Stroke;
import org.geotools.api.style.StyleFactory;
import org.geotools.styling.StyleFactoryImpl;
import org.geotools.api.style.StyledLayerDescriptor;
import org.geotools.api.style.Symbolizer;
import org.geotools.api.style.TextSymbolizer;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.geotools.api.filter.BinaryComparisonOperator;
import org.geotools.api.filter.Filter;
import org.geotools.api.filter.expression.Expression;
import org.geotools.api.filter.expression.Function;
import org.geotools.api.style.GraphicalSymbol;
import org.seasar.extension.jdbc.JdbcManager;
import org.seasar.extension.jdbc.manager.JdbcManagerImplementor;
import org.seasar.framework.beans.util.BeanMap;
import org.seasar.framework.util.StringUtil;
import org.springframework.context.annotation.Lazy;

import com.google.common.io.ByteStreams;
import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.Session;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.io.ParseException;

import jp.ecom_plat.map.db.AttrInfo;
import jp.ecom_plat.map.db.AttrUpdatedInfo;
import jp.ecom_plat.map.db.ExMapDB;
import jp.ecom_plat.map.db.LayerInfo;
import jp.ecom_plat.map.db.LayerInfo.TimeSeriesType;
import jp.ecom_plat.map.db.MapDB;
import jp.ecom_plat.map.db.MapInfo;
import jp.ecom_plat.map.db.writer.FeatureGeoJSONWriter;
import jp.ecom_plat.map.db.writer.FeatureWriter;
import jp.ecom_plat.map.file.SLDFile;
import jp.ecom_plat.map.util.GeoJSONUtils;
import jp.ecom_plat.map.util.GeometryUtils;
import jp.ecom_plat.map.util.StringUtils;
import jp.ecom_plat.saigaitask.entity.db.GeotifflayerInfo;
import jp.ecom_plat.saigaitask.entity.db.LocalgovInfo;
import jp.ecom_plat.saigaitask.entity.db.Sip4dinfotypeInfo;
import jp.ecom_plat.saigaitask.entity.db.Sip4duploadInfo;
import jp.ecom_plat.saigaitask.entity.db.TablemasterInfo;
import jp.ecom_plat.saigaitask.entity.db.TrackData;
import jp.ecom_plat.saigaitask.entity.db.TracktableInfo;
import jp.ecom_plat.saigaitask.entity.names.Sip4dinfotypeInfoNames;
import jp.ecom_plat.saigaitask.service.db.GeotifflayerInfoService;
import jp.ecom_plat.saigaitask.service.db.LocalgovInfoService;
import jp.ecom_plat.saigaitask.service.db.MapmasterInfoService;
import jp.ecom_plat.saigaitask.service.db.Sip4dinfotypeInfoService;
import jp.ecom_plat.saigaitask.service.db.Sip4duploadInfoService;
import jp.ecom_plat.saigaitask.service.db.TablemasterInfoService;
import jp.ecom_plat.saigaitask.service.db.TrackDataService;
import jp.ecom_plat.saigaitask.service.db.TrackmapInfoService;
import jp.ecom_plat.saigaitask.service.db.TracktableInfoService;
import jp.ecom_plat.saigaitask.util.Config;
import jp.ecom_plat.saigaitask.util.SaigaiTaskDBLang;

@org.springframework.stereotype.Service
public class Sip4dExportService {
	private static final Logger logger = LogManager.getLogger(Sip4dExportService.class);
	private static final String columnsFileDirectory = "template/sip4d_columns";
	private static final SimpleDateFormat filenameFormat = new SimpleDateFormat("yyyyMMdd");
	private static final SimpleDateFormat datetimeFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
	private static final SimpleDateFormat datetimeFormatUTC = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
	static {
		datetimeFormatUTC.setTimeZone(TimeZone.getTimeZone("UTC"));
	}
	private Map<Long, Date> lastExecution = new HashMap<>();

	@Resource
	protected SaigaiTaskDBLang lang;
	@Resource
	protected JdbcManager jdbcManager;
	@Resource
	protected Sip4duploadInfoService sip4duploadInfoService;
	@Resource
	protected Sip4dinfotypeInfoService sip4dinfotypeInfoService;
	@Resource
	protected LocalgovInfoService localgovInfoService;
	@Resource
	protected TablemasterInfoService tablemasterInfoService;
	@Resource
	protected MapmasterInfoService mapmasterInfoService;
	@Lazy
	@Resource
	protected TrackDataService trackDataService;
	@Resource
	protected TrackmapInfoService trackmapInfoService;
	@Resource
	protected TracktableInfoService tracktableInfoService;
	@Lazy
	@Resource
	protected MetadataUpdateService metadataUpdateService;
	@Resource
	protected UserTransaction userTransaction;
	@Resource
	protected FileService fileService;
	@Resource
	protected GeotifflayerInfoService geotifflayerInfoService;
	@Resource
	protected TableService tableService;

	/**
	 * クラス内部で使用する Exception
	 */
	private class Sip4dUploadException extends Exception {
		private static final long serialVersionUID = 1L;
		private Sip4dUploadException(String msg, Exception e) {
			super(msg, e);
		}
	}

	/**
	 * 一定時間間隔で実行される処理
	 */
	protected class TimerTask implements Runnable {
		private final MapDB mapDB = MapDB.getMapDB();
		private final BigDecimal DEFAULT_MIN_VALUE = new BigDecimal("-999999999999999999");

		private Sip4duploadInfo sip4duploadInfo;
		private boolean background;
		protected LocalgovInfo localgovInfo;
		protected boolean isTraining;
		protected TrackData trackData;
		private Long sip4dinfotypeinfoid;
		protected Map<UUID, Map<String, Timestamp>> uuidAttrUpdatedMap;
		protected Map<String, String> oldestTimeFrom;
		protected JSONObject metaData;
		protected String singleWkt = null;

		protected TimerTask(Sip4duploadInfo sip4duploadInfo, boolean background, Long sip4dinfotypeinfoid) {
			this.sip4duploadInfo = sip4duploadInfo;
			this.background = background;
			this.sip4dinfotypeinfoid = sip4dinfotypeinfoid;
		}

		@Override
		public void run() {
			localgovInfo = localgovInfoService.findById(sip4duploadInfo.getLocalgovinfoid());
			logger.debug("sip4d upload: sip4duploadInfo.id=" + sip4duploadInfo.id + " name=" + sip4duploadInfo.name);
	        Sender sender = null;
			String filenamedate = filenameFormat.format(new Date());

            // 災害取得
			List<TrackData> trackDataList = trackDataService.findByCurrentTrackDatas(sip4duploadInfo.localgovinfoid, false);
			List<TrackData> trainingTrackDataList = trackDataService.findByCurrentTrackDatas(sip4duploadInfo.localgovinfoid, true);
			if (trackDataList.size() > 0) {
				isTraining = false;
				trackData = trackDataList.get(0);
			}
			else if (trainingTrackDataList.size() > 0) {
				isTraining = true;
				trackData = trainingTrackDataList.get(0);
			}
			else
				return;
			logger.debug("sip4d upload: trackData.id=" + trackData.id + " name=" + trackData.name);

			try {
				logger.info("sip4d upload start.");

	            // sip4dinfotype_info 検索
	            BeanMap conditions = new BeanMap();
	            conditions.put(Sip4dinfotypeInfoNames.sip4duploadinfoid().toString(), sip4duploadInfo.getId());
	            conditions.put(Sip4dinfotypeInfoNames.valid().toString(), true);
	            List<Sip4dinfotypeInfo> infoList = sip4dinfotypeInfoService.findByCondition(conditions, null, null, null, null);
	            logger.debug("sip4d upload: sip4dinfotypeInfo.size()=" + infoList.size());

	            // ファイル名のカウントを更新する
	            logger.debug("sip4d upload: update file name counter done.");
				try {
					if (background)
						userTransaction.begin();
		            int increment = (sip4duploadInfo.getRaster() != null && sip4duploadInfo.getRaster()) ? 1 : infoList.size();
		            sip4duploadInfo = sip4duploadInfoService.findByIdAndUpdateCount(sip4duploadInfo.getLocalgovinfoid(), sip4duploadInfo.id, filenamedate, increment);
				}
				finally {
					if (background)
						userTransaction.commit();
				}
	            logger.debug("sip4d upload: sip4duploadInfo(2).id=" + sip4duploadInfo.id + " name=" + sip4duploadInfo.name);

	            // SIP4D-ZIP アップロード
	            if (!(sip4duploadInfo.getRaster() != null && sip4duploadInfo.getRaster())) {
		            for (Sip4dinfotypeInfo sip4dinfotypeInfo : infoList) {
		            	logger.debug("sip4d upload: sip4dinfotypeInfo.id=" + sip4dinfotypeInfo.id + " title=" + sip4dinfotypeInfo.title);
		            	if (sip4dinfotypeInfo.getTablemasterInfo() == null)
		            		continue;

		            	/*
		                // 災害取得
		    			isTraining = sip4dinfotypeInfo.training;
		    			if (isTraining) {
			    			if (trainingTrackDataList.size() <= 0)
			    				continue;
			    			trackData = trainingTrackDataList.get(0);
		    			}
		    			else {
		    				if (trackDataList.size() <= 0)
		    					continue;
			    			trackData = trackDataList.get(0);
		    			}
		    			*/

		    			TracktableInfo tracktableInfo = tracktableInfoService.findByTablemasterInfoIdAndTrackDataId(sip4dinfotypeInfo.tablemasterinfoid, trackData.id);
		            	logger.debug("sip4d upload: tracktableInfo.layerid=" + tracktableInfo.layerid);

		    			// 公開ビューが設定されていない場合は出力しない
		    			LayerInfo layerInfo = mapDB.getLayerInfo(tracktableInfo.layerid);
		    			if ((sip4dinfotypeInfo.sourcelayer == null || sip4dinfotypeInfo.sourcelayer == 0) &&
		    					(layerInfo == null || StringUtil.isEmpty(layerInfo.getPubView())))
		    				continue;
		            	logger.debug("sip4d upload: public view=" + layerInfo.getPubView());

		    			// SIP4-ZIP 作成、アップロード
		    			if (sender == null)
		    				sender = getSender(sip4duploadInfo, false);
						String count = String.format("%07d", sip4duploadInfo.filenamecount++);
						String zipFileName = sip4duploadInfo.providercode + "_" + filenamedate + "_" + count + ".zip";
						OutputStream os = sender.getOutputStream(zipFileName);
						logger.debug("sip4d upload: upload... filename=" + zipFileName);
						uploadZip(sip4dinfotypeInfo, os, tracktableInfo, localgovInfo.getSip4dversion());
						logger.info("sip4d uploaded: " + zipFileName);
					}
	            }

	            // SIP4D-IMAGE アップロード
	            else {
		            for (Sip4dinfotypeInfo sip4dinfotypeInfo : infoList) {
		            	if (sip4dinfotypeInfo.getGeotifflayerInfo() == null)
		            		continue;
		            	if (sip4dinfotypeinfoid != null && !sip4dinfotypeinfoid.equals(sip4dinfotypeInfo.id))
		            		continue;
						try {
							updateSip4dStatus(GeotifflayerInfo.SIP4DSTATUS_WIP, sip4dinfotypeInfo);

							// SIP4-ZIP 作成、アップロード
							if (sender == null)
								sender = getSender(sip4duploadInfo, false);
							String count = String.format("%07d", sip4duploadInfo.filenamecount++);
							String zipFileName = sip4duploadInfo.providercode + "_" + filenamedate + "_" + count + ".zip";
							OutputStream os = sender.getOutputStream(zipFileName);
							uploadImageZip(sip4dinfotypeInfo, os);
							updateSip4dStatus(GeotifflayerInfo.SIP4DSTATUS_DONE, sip4dinfotypeInfo);
							logger.info("sip4d uploaded successfully: " + zipFileName);
						}
						catch (Exception e) {
							updateSip4dStatus(GeotifflayerInfo.SIP4DSTATUS_ERROR, sip4dinfotypeInfo);
							throw e;
						}
					}
	            }

	            // アップロード対象がなかった場合
	            if (sender == null)
	            	return;
	            sender.close();
	            sender = null;

			} catch (Exception e) {
				logger.error("sip4d upload failed. {}", e);
			} finally {
				if (sender != null) {
					try {
						sender.close();
					} catch (Exception e) {
					}
				}
		        logger.info("sip4d upload end.");
			}
		}

		/**
		 * SIP4D ZIP の作成
		 * @param sip4dinfotypeInfo
		 * @param os
		 * @throws Exception
		 */
		protected void uploadZip(Sip4dinfotypeInfo sip4dinfotypeInfo, OutputStream os, TracktableInfo tracktableInfo, String version) throws Sip4dUploadException {
			Long mapId = trackmapInfoService.findById(tracktableInfo.getTrackmapinfoid()).mapid;
			LayerInfo layerInfo = mapDB.getLayerInfo(tracktableInfo.layerid);
			MapInfo mapInfo = mapDB.getMapInfo(mapId);
			int cid = mapInfo.communityId;
			logger.debug("sip4d upload: uploadZip start. layerid=" + tracktableInfo.layerid + " mapid=" + mapId + " cid=" + cid);

			String entryFileName = layerInfo.getPubView();
			if (StringUtil.isEmpty(entryFileName))
				entryFileName = layerInfo.layerId;
			logger.debug("sip4d upload: entryFileName=" + entryFileName);

			// ｅコミマップの属性情報を取得
			Map<String, AttrInfo> attrMap = new HashMap<String, AttrInfo>();
			for (AttrInfo attrInfo : layerInfo.getEditVisibleAttrInfo(false)) {
				attrMap.put(attrInfo.attrId, attrInfo);
			}
			logger.debug("sip4d upload: ecommap attrs count=" + attrMap.size());

			// uuid と属性更新時刻（xxx_update）を出力するか？
			boolean addAttrUpdate = sip4dinfotypeInfo.addfeaturetimestamp != null && sip4dinfotypeInfo.addfeaturetimestamp;

			// zip データを作成
			try (ZipOutputStream zos = new ZipOutputStream(os);) {
				Map<String, String> attrToName = new HashMap<String, String>();

				// レイヤの更新時刻を取得
				Date modified = null;
				TablemasterInfo tablemasterInfo = sip4dinfotypeInfo.getTablemasterInfo();
				//if (tablemasterInfo != null && StringUtils.isNotEmpty(tablemasterInfo.updatecolumn))
				// 時系列レイヤの最終更新日時はtime_fromから取得に変更
				if (tablemasterInfo != null)
					modified = tableService.getEcomDataLastUpdateTime(layerInfo.layerId, tablemasterInfo.updatecolumn, null);

				// レイヤの更新時刻を取得できない場合（更新日時項目名が設定されていない場合）
				if (modified == null)
					modified = metadataUpdateService.getLayerFeaturesModified(layerInfo.layerId);

				// レイヤの更新時刻を取得できない場合（地物がない場合）は現在時刻を取得
				if (modified == null)
					modified = new Date();
				logger.debug("sip4d upload: layer modified time=" + (new java.sql.Timestamp(modified.getTime())).toString());

				// その他の追加ファイル
				makeOtherFile(layerInfo, zos, addAttrUpdate, modified);

				// 属性定義ファイル, Geojson ファイル作成
				makeColumnInfo(sip4duploadInfo.getLocalgovinfoid(), mapId, sip4dinfotypeInfo, layerInfo, zos, entryFileName, attrMap, attrToName, addAttrUpdate);

				// スタイル定義ファイル作成
				if(makeStyleInfo()) {
					makeStyleInfo(cid, mapId,  layerInfo, zos, entryFileName, attrMap, attrToName);
				}

				// メタデータ作成
				makeMetaData(sip4dinfotypeInfo, modified, layerInfo.layerId, entryFileName + ".geojson", zos, version);
				logger.debug("sip4d upload: uploadZip end.");
			}
			catch (Exception e) {
				logger.debug("sip4d upload: uploadZip fail.", e);
				throw new Sip4dUploadException(lang.__("Zip file creation error"), e);
			}
		}

		protected void makeOtherFile(LayerInfo layerInfo, ZipOutputStream zos, boolean addAttrUpdate, Date modified) throws Exception {
		}

		protected boolean makeStyleInfo() {
			return true;
		}

		/**
		 * 属性定義ファイル作成
		 * @param localgovinfoid
		 * @param zos
		 * @param entryFileName
		 * @throws Exception
		 */
		public void makeColumnInfo(Long localgovinfoid, Long mapId, Sip4dinfotypeInfo info, LayerInfo layerInfo, ZipOutputStream zos,
				String entryFileName, Map<String, AttrInfo> attrMap, Map<String, String> attrToName, boolean addAttrUpdate) throws Sip4dUploadException {
			try {
				logger.info("sip4d upload: making columns.json start.");

				// WEB_INF ディレクトリを取得
				File dir = new File(this.getClass().getClassLoader().getResource("").getPath());
				while (!"WEB-INF".equals(dir.getName()))
					dir = dir.getParentFile();

				// 属性定義テンプレートファイルを読み込み
				JSONObject columnInfo;
				File file = new File(dir, columnsFileDirectory + "/" + localgovinfoid + "/" + info.getId() + ".json");
				if (file.exists()) {
					byte[] jsonBytes;
				    try (InputStream is = new FileInputStream(file)) {
				    	jsonBytes = ByteStreams.toByteArray(is);
				    }
				    columnInfo = new JSONObject(new String(jsonBytes, "UTF-8"));
					logger.debug("sip4d upload: read columns template file done.");

					// GeoJSON 作成
					JSONArray columns = columnInfo.getJSONArray("columns");
					makeGeoJson(mapId, layerInfo, zos, entryFileName, columns, info.searchcondition, info.getTablemasterinfoid(), attrMap,
							attrToName, true, addAttrUpdate);

					for (int i = 0; i < columns.length(); i++) {
						JSONObject column = columns.getJSONObject(i);
						// "attrid" を削除
						if (column.has("attrid"))
							column.remove("attrid");
						// "show" のデフォルト値 true
						if (!column.has("show"))
							column.put("show", true);
					}

					// 属性の個数を設定
					columnInfo.put("num_column", columnInfo.getJSONArray("columns").length());
				}
				// アップロードされた属性定義ファイルを取得
				else if (StringUtil.isNotEmpty(info.getColumnsjson())) {
					columnInfo = new JSONObject(info.getColumnsjson());
					logger.debug("sip4d upload: get uploaded columns.json file done.");

					// 属性定義ファイル変更（オーバーライド用）
					modifyColumns(columnInfo);

					// GeoJSON 作成
					JSONArray columns = columnInfo.getJSONArray("columns");
					makeGeoJson(mapId, layerInfo, zos, entryFileName, columns, info.searchcondition, info.getTablemasterinfoid(),
							attrMap, attrToName, false, addAttrUpdate);
				}
				else
					throw new Sip4dUploadException(lang.__("template file or uploaded attr definition file not found."), null);

				// zip に出力
				logger.debug("sip4d upload: write columns.json...");
				zos.putNextEntry(new ZipEntry(entryFileName + "_columns.json"));
				zos.write(columnInfo.toString().getBytes("UTF-8"));
				zos.closeEntry();
				logger.info("sip4d upload: making columns.json end.");

			} catch (Exception e) {
				logger.info("sip4d upload: making columns.json fail.", e);
				throw new Sip4dUploadException(lang.__("attr definition file meta data  creation error"), e);
			}
		}

		protected void modifyColumns(JSONObject columnInfo) throws Exception {
		}

		/**
		 * 地図情報本体ファイル（GeoJSON）作成
		 * @param mapId
		 * @param layerInfo
		 * @param zos
		 * @param entryFileName
		 * @throws Sip4dUploadException
		 */
		public void makeGeoJson(Long mapId, LayerInfo layerInfo, ZipOutputStream zos, String entryFileName, JSONArray columns, String cond,
				Long tablemasterinfoid, Map<String, AttrInfo> attrMap, Map<String, String> attrToName, boolean isTemplate, boolean addAttrUpdate) throws Sip4dUploadException {
			byte[] JSON_HEADER = "\"type\":\"FeatureCollection\"".getBytes();
			try {
				logger.info("sip4d upload: making geojson start.");
				zos.putNextEntry(new ZipEntry(entryFileName + ".geojson"));

				// FeatureGeoJSONWriter のサブクラスとして実装
				FeatureGeoJSONWriter jsonWriter = new FeatureGeoJSONWriter(zos, "") {
					public void write(LayerInfo layerInfo, ResultSet result) throws SQLException, IOException {
						try {
							jp.ecom_plat.saigaitask.service.Sip4dExportService.logger.debug("sip4d upload: FeatureGeoJSONWriter#write start.");
							ResultSetMetaData meta = result.getMetaData();

							/*
							// ID→名称変換用の Map を作成
							Map<String, Map<String, String>> idNameMap = new HashMap<String, Map<String, String>>();
							for (int i = 0; i < columns.length(); i++) {
								JSONObject column = columns.getJSONObject(i);
								if (column.has("attrid")) {
									String attrid = column.getString("attrid");
									if (attrid.matches("to_name(.*)")) {
										attrid = attrid.replaceAll("^to_name\\((.*)\\)$", "$1");
										// テーブル属性テーブル検索
										TableattrInfo tableattrInfo = tableattrInfoService.findByTablemasterInfoIdAndAttrId(tablemasterinfoid, attrid);
										if (tableattrInfo != null && StringUtil.isNotEmpty(tableattrInfo.selecttable)) {
											List<BeanMap> rows = selectAll(tableattrInfo.selecttable, tableattrInfo.selectidcolumn, tableattrInfo.selectnamecolumn);
											Map<String, String> map = new HashMap<String, String>();
											for (BeanMap row : rows) {
												map.put((String)row.get(tableattrInfo.selectidcolumn), (String)row.get(tableattrInfo.selectnamecolumn));
											}
											idNameMap.put(column.getString("name"), map);
										}
										column.put("attrid", attrid);
									}
								}
							}
							*/

							out.write('{');
							out.write(JSON_HEADER);
							out.write(",\"features\": [".getBytes());

							JSONObject properties = new JSONObject();
							boolean f = true;
							while (result.next()) {

								// ジオメトリがないデータは除外する
								String the_geom = result.getString(2);
								if (the_geom == null)
									continue;

								// 位置情報
								Geometry geom = GeometryUtils.getGeometryFromWKT(the_geom);
								Point center = geom.getCentroid();

								for (int i = 0; i < columns.length(); i++) {
									JSONObject column = columns.getJSONObject(i);
									String name = column.optString("name");
									String attrid;
									AttrInfo attrInfo = null;

									// テンプレートを使用する場合
									if (isTemplate) {

										if (column.has("attrid")) {
											attrid = column.optString("attrid");
										}
										else {
											// attrid の指定がない場合は name を使用する
											attrid = name;

											// longitude/latitude （the_geom より）
											if ("longitude".equals(name)) {
												properties.put(name, center.getX());
												continue;
											}
											else if ("latitude".equals(name)) {
												properties.put(name, center.getY());
												continue;
											}
										}

										// ｅコミマップの属性情報を取得
										attrInfo = attrMap.get(attrid);

										// jname がない場合は、ｅコミマップの name を使用する
										if (attrInfo != null && !column.has("jname"))
											column.put("jname", attrInfo.name);
									}

									// テンプレートを使用しない場合
									else {
										attrid = name;

										// ｅコミマップの属性情報を取得
										attrInfo = attrMap.get(attrid);
									}

									// uuid と属性更新時刻は別扱い
									if (addAttrUpdate) {
										// uuid
										if ("uuid".equals(attrid)) {
											properties.put("uuid", result.getString("_uuid"));
											continue;
										}
										// time_to
										else if ("time_to".equals(attrid)) {
											if (layerInfo.timeSeriesType == TimeSeriesType.HISTORY) {
												Timestamp timeTo = result.getTimestamp("time_to");
												properties.put("time_to", timeTo == null ? JSONObject.NULL : timeTo.toString().replace(" ", "T"));
											}
											else
												properties.put(attrid, JSONObject.NULL);
											continue;
										}
										// xxx_update
										else if (attrid.endsWith("_update")) {
											String uuid = result.getString("_uuid");
											Map<String, Timestamp> attrUpdatedMap = null;
											if (StringUtil.isNotEmpty(uuid))
												attrUpdatedMap = uuidAttrUpdatedMap.get(UUID.fromString(uuid));
											String baseName = attrid.replaceAll("_update$", "");
											// geometry
											if ("geometry".equals(baseName)) {
												Timestamp updated = attrUpdatedMap != null ? attrUpdatedMap.get("the_geom") : null;
												properties.put(attrid, updated == null ?
													oldestTimeFrom.containsKey(uuid) ? oldestTimeFrom.get(uuid) : JSONObject.NULL :
													DateTimeFormatter.ISO_INSTANT.format(updated.toInstant()));
												continue;
											}
											// time_to
											else if ("time_to".equals(baseName)) {
												Timestamp updated = attrUpdatedMap != null ? attrUpdatedMap.get(null) : null;
												properties.put(attrid, updated == null ?
													oldestTimeFrom.containsKey(uuid) ? oldestTimeFrom.get(uuid) : JSONObject.NULL :
													DateTimeFormatter.ISO_INSTANT.format(updated.toInstant()));
												continue;
											}
											// その他の属性
											else if (attrMap.get(baseName) != null || "_pub".equals(baseName)) {
												Timestamp updated = attrUpdatedMap != null ? attrUpdatedMap.get(baseName) : null;
												properties.put(attrid, updated == null ?
													oldestTimeFrom.containsKey(uuid) ? oldestTimeFrom.get(uuid) : JSONObject.NULL :
													DateTimeFormatter.ISO_INSTANT.format(updated.toInstant()));
												continue;
											}
										}
									}

									attrToName.put(attrid, name);

									// 属性値とデータ型を取得
									String value = null;
									int columnType = 0;
									try {
										int index = result.findColumn('_' + name);
										value = result.getString(index);
										columnType = meta.getColumnType(index);
									}
									catch (SQLException e) {
									}

									if (value == null) {
										properties.put(name, JSONObject.NULL);
									}

									// 式の場合
									if (attrInfo == null) {
										if (columnType == Types.BIGINT || columnType == Types.INTEGER || columnType == Types.DECIMAL ||
											columnType == Types.NUMERIC || columnType == Types.FLOAT || columnType == Types.DATALINK ||
											columnType == Types.REAL) {
											try {
												properties.put(name, new BigDecimal(value));
											} catch(Exception e){
												properties.put(name, JSONObject.NULL);
											}
										}
										else {
											properties.put(name, value);
										}
									}

									/*
									// ID→名称変換
									else if (idNameMap.containsKey(name)) {
										properties.put(name, idNameMap.get(name).get(value));
									}
									*/

									// 型確認
									else if (attrInfo.dataType == AttrInfo.DATATYPE_INTEGER) {
										try {
											properties.put(name, Integer.parseInt(value));
										} catch(Exception e){
											properties.put(name, JSONObject.NULL);
										}
									}
									else if (attrInfo.dataType == AttrInfo.DATATYPE_FLOAT) {
										try {
											properties.put(name, new BigDecimal(value));
										} catch(Exception e){
											properties.put(name, JSONObject.NULL);
										}
									}
									else if (attrInfo.dataType == AttrInfo.DATATYPE_DATE) {
										properties.put(name, dateVal(value));
									}
									else if (attrInfo.dataType == AttrInfo.DATATYPE_DATETIME ||
											attrInfo.dataType == AttrInfo.DATATYPE_TIMESTAMP) {
										properties.put(name, dateTimeVal(value));
									}
									else {
										properties.put(name, value);
									}
								}

								// その他の追加属性
								addOtherProperties(this, layerInfo, result, properties);

								JSONObject feature = GeoJSONUtils.getFeatureJSON(geom, properties, false);
								if (!f)
									out.write(',');
								f = false;
								out.write(feature.toString().getBytes("UTF-8"));

								// 存在している（削除されていない）地物を uuidAttrUpdatedMap より削除する
								if (addAttrUpdate) {
									String uuid = result.getString("_uuid");
									uuidAttrUpdatedMap.remove(uuid);
								}

								// H3インデックス用に WKT を保存する
								if (singleWkt == null)
									singleWkt = the_geom;
							}

							// 時系列でないレイヤの場合は _attr_update の  attr_id = null のレコードを削除された地物として追加する
							if (layerInfo.timeSeriesType != TimeSeriesType.HISTORY) {
								for (Entry<UUID, Map<String, Timestamp>> ent : uuidAttrUpdatedMap.entrySet()) {
									if (!ent.getValue().containsKey(null))
										continue;
									//if (uuidAttrUpdatedMap.containsKey(ent.getKey()))
									//	continue;
									properties = new JSONObject();
									Timestamp updated = ent.getValue().get(null);
									for (int i = 0; i < columns.length(); i++) {
										JSONObject column = columns.getJSONObject(i);
										String name = column.optString("name");
										if ("uuid".equals(name)) {
											properties.put(name, ent.getKey());
										}
										else if ("time_to".equals(name)) {
											properties.put(name, updated.toString().replace(" ", "T"));
										}
										else if ("time_to_update".equals(name)) {
											properties.put(name, DateTimeFormatter.ISO_INSTANT.format(updated.toInstant()));
										}
										else {
											properties.put(name, JSONObject.NULL);
										}
									}
									// ダミーの Geometry を作成
									String wkt = switch (layerInfo.getGeometryType()) {
									case "POINT" -> "POINT(0 0)";
									case "MULTIPOINT" -> "MULTIPOINT((0 0))";
									case "LINESTRING" -> "LINESTRING(0 0,0 0)";
									case "MULTILINESTRING" -> "MULTILINESTRING ((0 0,0 0))";
									case "POLYGON" -> "POLYGON((0 0,0 0,0 0))";
									case "MULTIPOLYGON" -> "MULTIPOLYGON (((0 0,0 0,0 0)))";
										default -> "POINT(0 0)";
									};
									Geometry geom = GeometryUtils.getGeometryFromWKT(wkt);
									JSONObject feature = GeoJSONUtils.getFeatureJSON(geom, properties, false);
									if (!f)
										out.write(',');
									f = false;
									out.write(feature.toString().getBytes("UTF-8"));
								}
							}

							out.write(']');
							out.write('}');
							jp.ecom_plat.saigaitask.service.Sip4dExportService.logger.debug("sip4d upload: FeatureGeoJSONWriter#write end.");

						} catch (JSONException e) {
							jp.ecom_plat.saigaitask.service.Sip4dExportService.logger.debug("sip4d upload: FeatureGeoJSONWriter#write fail 1.", e);
							throw new IOException(e);
						} catch (ParseException e) {
							jp.ecom_plat.saigaitask.service.Sip4dExportService.logger.debug("sip4d upload: FeatureGeoJSONWriter#write fail 2.", e);
							throw new IOException(e);
						}
					}
				};

				writeFeature(mapId, layerInfo, cond, columns, jsonWriter, attrMap, isTemplate, addAttrUpdate);
				zos.closeEntry();
				logger.info("sip4d upload: making geojson end.");

			} catch (Exception e) {
				logger.info("sip4d upload: making geojson fail.", e);
				throw new Sip4dUploadException(lang.__("GeoJSON creation error"), e);
			}
		}

		protected void addOtherProperties(FeatureGeoJSONWriter writer, LayerInfo layerInfo, ResultSet result, JSONObject properties) throws IOException {
		}

		/**
		 * フィーチャを条件検索してFeatureWriterで出力（jp.ecom_plat.map.db.FeatureDBWriter より移植）
		 * @param mapId
		 * @param layerInfo
		 * @param queryWhere
		 * @param columns
		 * @param writer
		 * @throws SQLException
		 * @throws JSONException
		 * @throws IOException
		 * @throws SystemException
		 * @throws HeuristicRollbackException
		 * @throws HeuristicMixedException
		 * @throws RollbackException
		 * @throws IllegalStateException
		 * @throws SecurityException
		 */
		private void writeFeature(long mapId, LayerInfo layerInfo, String queryWhere, JSONArray columns, FeatureWriter writer,
				Map<String, AttrInfo> attrMap, boolean isTemplate, boolean addAttrUpdate) throws Exception
		{
			logger.info("sip4d upload: writing features start.");
			if (!background)
				userTransaction.commit();
			Connection conn = ((JdbcManagerImplementor)jdbcManager).getDataSource().getConnection();

			try {
				StringBuilder queryBuf = new StringBuilder(4096);
				String sqlLayerId = StringUtils.escapeSql(layerInfo.layerId);
				queryBuf.append("SELECT ");

				// 時系列履歴なら _orgid をgidとして出力
				if (layerInfo.timeSeriesType == TimeSeriesType.HISTORY) {
					queryBuf.append("_orgid AS gid");
				} else {
					queryBuf.append("gid");
				}
				queryBuf.append(",ST_AsText(the_geom) AS the_geom");

				// uuid カラムを追加
				if (addAttrUpdate) {
					queryBuf.append(",_uuid");
					// time_to を追加する（infinity は null で置き換える）
					if (layerInfo.timeSeriesType == TimeSeriesType.HISTORY)
						queryBuf.append(",nullif(time_to,'infinity') AS time_to");
				}

				for (int i = 0; i < columns.length(); i++) {
					JSONObject column = columns.getJSONObject(i);
					String attrid;
					if (isTemplate) {
						if (column.has("attrid")) {
							attrid = column.optString("attrid");
							// to_name(xxx) を xxx に置き換える
							if (attrid.matches("to_name(.*)"))
								attrid = attrid.replaceAll("^to_name\\((.*)\\)$", "$1");
						}
						else {
							attrid = column.optString("name");
						}
						// longitude, latitude を除外
						if (attrid.matches("[a-z]*") && !attrMap.containsKey(attrid))
							continue;
					}
					else
						attrid = column.optString("name");

					if (addAttrUpdate) {
						// uuid カラムを除外する
						if (attrid.endsWith("uuid"))
							continue;

						// xxx_update カラムを除外する
						if (attrid.endsWith("_update")) {
							// xxx_update という属性がある場合の救済措置
							String baseName = attrid.replaceAll("_update$", "");
							if ("geometry".equals(baseName) || "_pub".equals(baseName) || "time_to".equals(baseName) || attrMap.get(baseName) != null)
								continue;
						}

						// 追加の除外処理 (オーバーライド用)
						if(excludeAttrid(attrid))
							continue;
					}

					queryBuf.append(",attr(").append(attrid).append(") AS _").append(column.optString("name"));
				}

				queryBuf.append(" FROM \"").append(sqlLayerId).append("\"");

				StringBuilder whereBuf = new StringBuilder();

				//WHERE
				whereBuf.append(" WHERE ");
				whereBuf.append("(");
				if (!StringUtil.isEmpty(queryWhere))
					whereBuf.append(queryWhere);
				else
					whereBuf.append("true");
				whereBuf.append(")");

				//　追加検索条件
				featureSelectCondition(layerInfo, whereBuf);

				//時間条件追加
				if (layerInfo.timeSeriesType == TimeSeriesType.HISTORY) {
					if (addAttrUpdate)
						// 履歴の最新のレコードを選択する（削除された地物を含める）
						whereBuf.append(" AND gid IN (SELECT first_value(gid) OVER (PARTITION BY _orgid ORDER BY time_to DESC) gid FROM " + sqlLayerId + ")");
					else
						whereBuf.append(" AND time_to = 'infinity'");
				}
				queryBuf.append(whereBuf);
				logger.debug("sip4d upload: query=" + queryBuf.toString());

				Statement statement = conn.createStatement();
				ResultSet result = statement.executeQuery(queryBuf.toString());
				
				// 「カラム更新情報」を検索し、カラム名→更新時刻の Map を作成する
				Vector<AttrUpdatedInfo> attrUpdateInfoVec = ExMapDB.getAttrUpdatedInfoList(layerInfo.layerId);
				uuidAttrUpdatedMap = new HashMap<>();
				for (AttrUpdatedInfo attrUpdatedInfo : attrUpdateInfoVec) {
					Map<String, Timestamp> attrUpdated = uuidAttrUpdatedMap.get(attrUpdatedInfo.getUUID());
					if (attrUpdated == null) {
						attrUpdated = new HashMap<>();
						uuidAttrUpdatedMap.put(attrUpdatedInfo.getUUID(), attrUpdated);
					}
					attrUpdated.put(attrUpdatedInfo.getAttrId(), attrUpdatedInfo.getUpdated());
				}

				// uuid ごとに最古の time_from の値（地物の新規作成の時刻）を取得する
				oldestTimeFrom = new HashMap<>();
				if (addAttrUpdate) {
					queryBuf = new StringBuilder();
					queryBuf.append("SELECT _uuid, min(time_from) FROM \"").append(sqlLayerId).append("\"");
					queryBuf.append(" WHERE time_from > '-infinity' GROUP BY _uuid");
					Statement stmt = conn.createStatement();
					ResultSet resultSet = stmt.executeQuery(queryBuf.toString());
					while (resultSet.next()) {
						oldestTimeFrom.put(resultSet.getString(1),
								DateTimeFormatter.ISO_INSTANT.format(resultSet.getTimestamp(2).toInstant()));
					}
				}

				//出力
				writer.write(layerInfo, result);

				result.close();
				logger.info("sip4d upload: writing features end.");
			} catch (Exception e) {
				logger.info("sip4d upload: writing features fail.", e);
				throw e;
			} finally {
				conn.close();
				if (!background)
					userTransaction.begin();
			}
		}

		protected boolean excludeAttrid(String attrid) {
			return false;
		}

		/**
		 * 検索条件を追加する
		 * @param whereBuf
		 */
		protected void featureSelectCondition(LayerInfo layerInfo, StringBuilder whereBuf) throws SQLException, JSONException, IOException {
			// 公開フラグ
			if (StringUtil.isNotEmpty(layerInfo.getPubView()))
				whereBuf.append(" AND _pub");
		}

		/*
		private List<BeanMap> selectAll(String tablename, String col1, String col2) {
			LayerInfo layerInfo = MapDB.getMapDB().getLayerInfo(tablename);
			String sql = "select \"" + col1 + "\", \"" + col2 + "\" from \"" + tablename + "\"";
			if (layerInfo != null && TimeSeriesType.HISTORY.equals(layerInfo.timeSeriesType)) {
				return jdbcManager.selectBySql(BeanMap.class, sql + " where time_to = 'infinity'").getResultList();
			}
			else {
				return jdbcManager.selectBySql(BeanMap.class, sql).getResultList();
			}
		}
		*/

		/**"
		 * スタイル定義ファイル作成
		 * @param cid
		 * @param mid
		 * @param layerId
		 * @param zos
		 * @param entryFileName
		 * @throws Sip4dUploadException
		 */
		public void makeStyleInfo(int cid, Long mapId, LayerInfo layerInfo, ZipOutputStream zos, String entryFileName, Map<String, AttrInfo> attrMap, Map<String, String> attrToName) throws Sip4dUploadException {
			try {
				logger.info("sip4d upload: making style.json start.");
				JSONObject styleJson = new JSONObject();
				int imgFileCount = 1;

				// レイヤのジオメトリタイプ
				String geomType = layerInfo.getGeometryType();
				String type;
				if (geomType.equals("POINT") || geomType.equals("MULTIPOINT"))
					type = "point";
				else if (geomType.equals("LINE") || geomType.equals("LINESTRING") || geomType.equals("MULTILINESTRING"))
					type = "line";
				else if (geomType.equals("POLYGON") || geomType.equals("MULTIPOLYGON"))
					type = "polygon";
				else
					return;
				styleJson.put("type", type);

				// SLDファイル
				//File sldFile = SLDFile.getSldFile(mapId.toString(), layerInfo.layerId);
				File sldFile = SLDFile.getMapDrawingSldFile(cid, mapId, layerInfo.layerId, null/*String styleId*/);

				// SLDファイルがなければサイトの共通スタイル取得
				if (!sldFile.exists()) {
					//sldFile = SLDFile.getCommunitySldFile(cid, layerInfo.layerId);
					sldFile = new File(SLDFile.getSldPath(mapId, layerInfo.layerId));
					// 共通スタイルがなければデフォルトを取得
					if (!sldFile.exists()) {
						//sldFile = SLDFile.getDefaultSldFile();
						sldFile = new File(SLDFile.getDefaultSldPath());
					}
				}

				// SLD パース
				StyleFactory factory = new StyleFactoryImpl();
				StyledLayerDescriptor styledLayerDescriptor;
				try {
					styledLayerDescriptor = new SLDParser(factory, sldFile).parseSLD();
				} catch (Exception e) {
					//　パースエラー時はデフォルトに戻す
					logger.warn(lang.__("SLD parse error"), e);
					//sldFile = SLDFile.getDefaultSldFile();
					sldFile = new File(SLDFile.getDefaultSldPath());
					styledLayerDescriptor = new SLDParser(factory, sldFile).parseSLD();
				}

				NamedLayer namedLayer = (NamedLayer)styledLayerDescriptor.getStyledLayers()[0];
				List<FeatureTypeStyle> ftypeStyle =  namedLayer.getStyles()[0].featureTypeStyles();
				List<Rule> sldRules = ftypeStyle.get(0).rules();

				if (sldRules.size() == 0) {
					//sldFile = SLDFile.getDefaultSldFile();
					sldFile = new File(SLDFile.getDefaultSldPath());
					styledLayerDescriptor = new SLDParser(factory, sldFile).parseSLD();
					namedLayer = (NamedLayer)styledLayerDescriptor.getStyledLayers()[0];
					ftypeStyle = namedLayer.getStyles()[0].featureTypeStyles();
					sldRules = ftypeStyle.get(0).rules();
				}
				logger.debug("sip4d upload: get SLD file done.");

				String attrName = null;
				boolean range = false;
				BigDecimal minValue = null;
				JSONArray classesJson = new JSONArray();
				for (Rule rule :  sldRules) {
					JSONObject classJson = new JSONObject();
					classJson.put("title", rule.getDescription().getTitle());

					Filter filter = rule.getFilter();
					List<Filter> filters = null;
					if (filter == null) {
						filters = new ArrayList<Filter>();
					}
					// "<predicate>"　または "<predicate> AND <predicate>" の型式以外は無視
					else if (filter instanceof BinaryComparisonOperator) {
						filters = new ArrayList<Filter>();
						filters.add(filter);
					}
					else if (filter instanceof AndImpl) {
						filters = ((AndImpl)filter).getChildren();
					}
					else
						continue;

					String strValue = null;
					BigDecimal lowerValue = null;
					BigDecimal upperValue = null;
					for (Filter compareOp : filters) {

						// "<属性> <比較OP> <リテラル>" または  "<リテラル> <比較OP> <属性>"　の型式以外は無視
						BigDecimal value = null;
						int op = 0;
						if (compareOp instanceof IsEqualsToImpl) {
						}
						else if (compareOp instanceof IsLessThenImpl || compareOp instanceof IsLessThenOrEqualToImpl) {
							op = -1;
							range = true;
						}
						else if (compareOp instanceof IsGreaterThanImpl || compareOp instanceof IsGreaterThanOrEqualToImpl) {
							op = 1;
							range = true;
						}
						else
							continue;

						for (Expression exp : new Expression[] {
								((BinaryComparisonOperator)compareOp).getExpression1(),
								((BinaryComparisonOperator)compareOp).getExpression2()
							}) {

							if (exp instanceof Function) {
								List<Expression> params = ((Function)exp).getParameters();
								if (params.size() > 0)
									exp = params.get(0);
							}

							// 属性名
							if (exp instanceof AttributeExpressionImpl) {
								String name = ((AttributeExpressionImpl)exp).getPropertyName();
								if (attrName == null)
									attrName = name;
								// 属性名が異なる場合は無視
								else if (!attrName.equals(name))
									continue;
							}

							// リテラル
							else if (exp instanceof LiteralExpressionImpl) {
								// 「識別子」の値
								strValue = ((LiteralExpressionImpl)exp).getValue().toString();
								if (range) {
									try {
										value = new BigDecimal(strValue);
										// 「閾値」の下限値
										if (op < 0)
											lowerValue = value;
										// 「閾値」の上限値
										if (op > 0)
											upperValue = value;
									} catch (NumberFormatException e) {
										// 数値以外は無視
										continue;
									}
								}
							}
							else
								continue;

							op = -op;
						}
					}

					// 閾値指定の場合
					if (range) {
						classJson.put("value", upperValue);

						// value の小さい順に並ぶように、適切な位置に挿入する
						for (int i = classesJson.length(); i >= 0; i--) {
							if (i == 0 || upperValue == null || !classesJson.getJSONObject(i - 1).has("value") ||
									upperValue.compareTo((BigDecimal)classesJson.getJSONObject(i - 1).get("value")) > 0) {
								classesJson.put(i, classJson);
								if (i == 0)
									minValue = lowerValue;
								break;
							}
							classesJson.put(i, classesJson.get(i - 1));
						}
					}

					// 識別子指定の場合
					else {
						if (attrName != null) {
							// ｅコミマップの型情報で、数値とそれ以外を識別する
							AttrInfo attrInfo = attrMap.get(attrName);
							if (attrInfo != null && (attrInfo.isInt() || attrInfo.isFloat())) {
								classJson.put("value", new BigDecimal(strValue));
							}
							else {
								classJson.put("value", strValue);
							}
						}
						classesJson.put(classJson);
					}


					Symbolizer[] symbolizers = rule.getSymbolizers();
					for (Symbolizer symbolizer : symbolizers) {

						// Point
						if (symbolizer instanceof PointSymbolizer && type.equals("point")) {
							PointSymbolizer pointsym = (PointSymbolizer)symbolizer;
							GraphicImpl pointGraphic = (GraphicImpl)pointsym.getGraphic();
							List<GraphicalSymbol> graphicSymbols = pointGraphic.graphicalSymbols();
							classJson.put("size", new BigDecimal(pointGraphic.getSize().toString()));
							if (graphicSymbols != null & !graphicSymbols.isEmpty()) {

								// アイコン
								if (graphicSymbols.get(0) instanceof ExternalGraphic) {
									classJson.put("point_type", "icon");
									ExternalGraphic exGraphic = (ExternalGraphic)graphicSymbols.get(0);
									// icon ファイル名
									String url = exGraphic.getLocation().toString();
									String filePath = URLDecoder.decode(url.substring(url.indexOf(Config.getPathInfoProperty("ICON_PATH"))), "UTF-8");
									filePath = Config.getString("MAPDIR") + filePath;
									classJson.put("point_type", "icon");
									// ファイルの拡張子
									File file = new File(filePath);
									int dot = file.getName().lastIndexOf('.');
									String extension = null;
									if (dot >= 0)
										extension = file.getName().substring(dot);
									// 出力ファイル名
									String fileName = "icon-" + imgFileCount++ + extension;
									classJson.put("icon", fileName);

									// 画像ファイルを zip に出力
									zos.putNextEntry(new ZipEntry(fileName));
									try (InputStream is = (new FileInputStream(file))) {
										byte[] buf = new byte[4096];
										int len;
										while ((len = is.read(buf)) > 0) {
											zos.write(buf, 0, len);
										}
									}
									zos.closeEntry();
								}

								// シンボル
								else if (graphicSymbols.get(0) instanceof Mark) {
									Mark mark = (Mark)graphicSymbols.get(0);
									String iconMark = mark.getWellKnownName().toString();
									classJson.put("point_type", iconMark);
									Fill fill = mark.getFill();
									// 塗りつぶし
									if (fill != null/* && !type.equals("polygon")*/) {
										classJson.put("fill", fill.getColor().toString().substring(1));
										classJson.put("fill_opacity", new BigDecimal(fill.getOpacity().toString()));
									}
									// 線
									Stroke stroke = mark.getStroke();
									if (stroke != null && type.equals("point")) {
										classJson.put("color", stroke.getColor().toString().substring(1));
										classJson.put("stroke", new BigDecimal(stroke.getWidth().toString()));
										classJson.put("stroke_opacity", new BigDecimal(stroke.getOpacity().toString()));
									}
								}
								else
									continue;
							}
							else
								continue;
						}

						// Line
						else if(symbolizer instanceof LineSymbolizer) {
							LineSymbolizer linesym = (LineSymbolizer)symbolizer;
							Stroke stroke = linesym.getStroke();
							if (stroke != null) {
								classJson.put("color", stroke.getColor().toString().substring(1));
								classJson.put("stroke", new BigDecimal(stroke.getWidth().toString()));
								classJson.put("stroke_opacity", new BigDecimal(stroke.getOpacity().toString()));
							}
						}

						// Polygon
						else if(symbolizer instanceof PolygonSymbolizer) {
							PolygonSymbolizer polygonsym = (PolygonSymbolizer)symbolizer;
							Fill fill = polygonsym.getFill();
							// 塗りつぶし
							if (fill != null) {
								classJson.put("fill", fill.getColor().toString().substring(1));
								classJson.put("fill_opacity", new BigDecimal(fill.getOpacity().toString()));
							}
							// 線
							Stroke stroke = polygonsym.getStroke();
							if (stroke != null) {
								classJson.put("color", stroke.getColor().toString().substring(1));
								classJson.put("stroke", new BigDecimal(stroke.getWidth().toString()));
								classJson.put("stroke_opacity", new BigDecimal(stroke.getOpacity().toString()));
							}
						}

						// Text （未使用）
						else if(symbolizer instanceof TextSymbolizer) {
							/*
							TextSymbolizer textSymbolizer = (TextSymbolizer)symbolizer;
							String label = textSymbolizer.getLabel().toString();
							*/
						}
					}
				}

				styleJson.put("num_class", classesJson.length());
				if (attrName != null)
					styleJson.put("column", attrToName.get(attrName));
				if (range)
					styleJson.put("minvalue", minValue != null ? minValue : DEFAULT_MIN_VALUE);
				styleJson.put("classes", classesJson);

				// style.json を zip に出力
				logger.debug("sip4d upload: write style.json...");
				zos.putNextEntry(new ZipEntry(entryFileName + "_style.json"));
				zos.write(styleJson.toString().getBytes("UTF-8"));
				zos.closeEntry();
				logger.info("sip4d upload: making style.json end.");

			} catch (Exception e) {
				logger.info("sip4d upload: making style.json fail.", e);
				throw new Sip4dUploadException(lang.__("style definition reation error"), e);
			}
		}

		/**
		 * メタデータ作成
		 * @param layerInfo
		 * @param zos
		 * @param entryFileName
		 * @throws Sip4dUploadException
		 */
		public void makeMetaData(Sip4dinfotypeInfo info, Date modified, String layerId, String fileName, ZipOutputStream zos) throws Sip4dUploadException {
			// GeoTIFF の場合
			// v2.9リリースではSIP4D-IMAGEのメタ情報のversionは1のまま。
			makeMetaData(info, modified, layerId, fileName, zos, "1");
		}

		/**
		 * メタデータ作成
		 * @param layerInfo
		 * @param zos
		 * @param entryFileName
		 * @param SIP4D-ZIP version
		 * @throws Sip4dUploadException
		 */
		public void makeMetaData(Sip4dinfotypeInfo info, Date modified, String layerId, String fileName, ZipOutputStream zos, String version) throws Sip4dUploadException {
			try {
				logger.info("sip4d upload: maing meta.json start.");
				boolean isRaster = info.geotifflayerinfoid != null;

				// レイヤの更新時刻を取得
				String updated = null;
				if (modified != null)
					updated = datetimeFormat.format(modified);

				// 現在時刻
				String now = datetimeFormat.format(new Date());

				// ttid
				String uuidName = "SIP4DTTID:" + localgovInfo.getId() + " " + localgovInfo.getDomain() + " " + layerId + " " + trackData.getId() + " Hl2Lva>05&2<_RK8{9XXIob3~>&%Nb";
				String ttid = UUID.nameUUIDFromBytes(uuidName.getBytes("UTF-8")).toString();

				// testflg
				String testflg = isTraining ? "訓練" : "通常";
				if (localgovInfo.getTestflgmode() != null) {
					if (localgovInfo.getTestflgmode() == 1)
						testflg = "訓練";
					else if (localgovInfo.getTestflgmode() == 2)
						testflg = "試験";
				}

				JSONObject meta = new JSONObject("{entry:[]}");
				meta.put("version", "1.1".equals(version) ? version : Config.getString("SIP4D_UPLOAD_VERSION"));
				meta.put("title", info.title);
				meta.put("updated", now);
				if (StringUtil.isNotEmpty(info.informationdate))
					// UTC を JST に変換
					meta.put("information_date", datetimeFormat.format(datetimeFormatUTC.parse(info.informationdate)));
				else
					meta.put("information_date", updated);
				if (!isRaster) {
					meta.put("code", info.infotypecode);
					meta.put("category", info.category);
				}
				meta.put("format", isRaster ? "SIP4D-IMAGE" : "SIP4D-ZIP");
				if ("1.1".equals(version)) {
					// 空文字またはnullの場合は"VECTOR"
					meta.put("payload_type", StringUtil.isNotEmpty(info.payloadtype) ? info.payloadtype : "VECTOR");
				}
				JSONObject author = new JSONObject();
				author.put("name", info.authorname);
				author.put("e-mail", info.authoremail);
				meta.put("author", author);
				JSONObject maintainer = new JSONObject();
				maintainer.put("name", info.maintainername);
				maintainer.put("e-mail", info.maintaineremail);
				meta.put("maintainer", maintainer);
				JSONObject disaster = new JSONObject();
				if ("1.1".equals(version)) {
					disaster.put("id", trackData.id.toString());	// 将来的には内閣府の統一IDが払い出される。
				}
				disaster.put("name", trackData.name);
				meta.put("disaster", disaster);
				meta.put("openflg", info.openflg);
				meta.put("ttid", ttid);
				meta.put("license_id", info.licenseid);
				meta.put("tags", toArray(info.tags));
				meta.put("credit", toArray(info.credit));
				meta.put("testflg", testflg);
				meta.put("character", "UTF-8");
				meta.put("note", info.note);
				meta.put("entry_num", 1);
				if ("1.1".equals(version)) {
					meta.put("remark", info.remark);
					meta.put("license_note", info.licensenote);
				}
				JSONObject entry = new JSONObject();
				entry.put("type", isRaster ? "GeoTIFF" : "GeoJSON");
				entry.put("title", info.entryname);
				entry.put("file", fileName);
				entry.put("updated", now);
				meta.getJSONArray("entry").put(entry);

				// オーバーライド用の追加処理
				modifyMetaData(meta);

				// meta.json を zip に出力
				logger.debug("sip4d upload: write meta.json...");
				zos.putNextEntry(new ZipEntry(isRaster ? "sip4d_image_meta.json" : "sip4d_zip_meta.json"));
				zos.write(meta.toString().getBytes("UTF-8"));
				zos.closeEntry();
				metaData = meta;
				logger.info("sip4d upload: maing meta.json end.");

			} catch (Exception e) {
				logger.info("sip4d upload: maing meta.json fail.", e);
				throw new Sip4dUploadException(lang.__("meta data  creation error"), e);
			}
		}

		protected void modifyMetaData(JSONObject meta) throws Exception {
		}

		/**
		 * SIP4D-IMAGE の作成
		 * @param sip4dinfotypeInfo
		 * @param os
		 * @throws Exception
		 */
		private void uploadImageZip(Sip4dinfotypeInfo sip4dinfotypeInfo, OutputStream os) throws Sip4dUploadException {
			GeotifflayerInfo geotifflayerInfo = geotifflayerInfoService.findById(sip4dinfotypeInfo.getGeotifflayerinfoid());

			// GeoTIFF ファイルの更新時刻を取得
			File file = fileService.getFileBy(geotifflayerInfo.getFilepath());
			Date modified = new Date(file.lastModified());

			// zip データを作成
			try (ZipOutputStream zos = new ZipOutputStream(os);) {

				// メタデータ作成
				makeMetaData(sip4dinfotypeInfo, modified, "" + geotifflayerInfo.getId(), geotifflayerInfo.getFilename(), zos);

				// GeoTIFF ファイルをアップロードする
				byte[] buf = new byte[10240];
				InputStream is = new FileInputStream(file);
				zos.putNextEntry(new ZipEntry(geotifflayerInfo.getFilename()));
				int len;
				while ((len = is.read(buf)) > 0)
					zos.write(buf, 0, len);
				zos.closeEntry();
				is.close();
			}
			catch (Exception e) {
				throw new Sip4dUploadException(lang.__("Zip file creation error"), e);
			}

		}

		private void updateSip4dStatus(int status, Sip4dinfotypeInfo info) {
			GeotifflayerInfo geotifflayerInfo = geotifflayerInfoService.findById(info.geotifflayerinfoid);
			geotifflayerInfo.sip4dstatus = status;
			geotifflayerInfoService.update(geotifflayerInfo);
		}

		/**
		 * 日付データの型式を変換する
		 * @param value
		 * @return
		 */
		private String dateVal(String value) {
			//return value.replaceAll("-", "/");
			return value;
		}

		/**
		 * 日付時刻データの型式を変換する
		 * @param value
		 * @return
		 */
		private String dateTimeVal(String value) {
			if (StringUtil.isEmpty(value))
				return value;
			return (value.replaceAll("/", "-") + ":00:00").substring(0, 19).replace(" ", "T");
		}

		/**
		 * カンマ区切り文字列を JSON 配列に変換する
		 * @param list
		 * @return
		 * @throws JSONException
		 */
		private JSONArray toArray(String list) throws JSONException {
			JSONArray array = new JSONArray();
			if (StringUtil.isNotEmpty(list)) {
				for (String tag : list.split(","))
					array.put(tag);
			}
			return array;
		}
	}

	/**
	 * タイマーにより実行される処理
	 */
	public void exec() {
		try {
			List<Sip4duploadInfo> infoList = sip4duploadInfoService.findAll();
			Date now = new Date();
			for (Sip4duploadInfo sip4duploadInfo : infoList) {
				if (sip4duploadInfo.getValid() && sip4duploadInfo.getInterval() != null && !(sip4duploadInfo.getRaster() != null && sip4duploadInfo.getRaster())) {
					// 前回の実行から「間隔」の時間が経過していない場合は実行しない
					synchronized(lastExecution) {
						Date lastExec = lastExecution.get(sip4duploadInfo.id);
						if (lastExec != null && lastExec.getTime() + sip4duploadInfo.getInterval() * 1000 > now.getTime())
							continue;
						lastExecution.put(sip4duploadInfo.id, now);
					}
					TimerTask timerTask = new TimerTask(sip4duploadInfo, true, null);
					timerTask.run();
				}
			}
		} catch (Exception e) {
			logger.error(lang.__("SIP4D upload:background process failed."), e);
		}
	}

	/**
	 * 管理画面より変更された設定をスケジューラに反映する
	 * @param sip4duploadInfo
	 */
	public void reschedule(Sip4duploadInfo sip4duploadInfo) {
		reschedule(sip4duploadInfo, 0l);
	}
	public void reschedule(Sip4duploadInfo sip4duploadInfo, long sip4dinfotypeinfoid) {
		logger.info("sip4d upload: reschedule: sip4duploadInfo.id=" + sip4duploadInfo.id + " name=" + sip4duploadInfo.name);

		// バックグラウンドで１回だけ実行（ラスター版 SIP4D）
		if (sip4duploadInfo.getValid() && (sip4duploadInfo.getRaster() != null && sip4duploadInfo.getRaster())) {
			TimerTask timerTask = new TimerTask(sip4duploadInfo, true, sip4dinfotypeinfoid);
			ExecutorService executor = Executors.newSingleThreadExecutor();
			executor.execute(timerTask);
		}

		// １回だけ実行（テスト用）
		else if (sip4duploadInfo.getValid() && sip4duploadInfo.getInterval() != null && sip4duploadInfo.getInterval() < 0) {
			new TimerTask(sip4duploadInfo, false, null).run();
		}
	}

	/**
	 * Sip4dアップロード情報が削除されたときの処理
	 * @param sip4duploadInfo
	 */
	public void delete(Sip4duploadInfo sip4duploadInfo) {
		synchronized(lastExecution) {
			lastExecution.remove(sip4duploadInfo.id);
		}
	}

	/**
	 * 定期応答
	 *
	 * @throws Exception
	 */
	public void periodicSending() throws Exception {
		logger.info("sip4d upload: periodic responding...");
		Sender sender = null;
		try {
			List<Sip4duploadInfo> sip4duploadInfoList = sip4duploadInfoService.findAll();
			for (Sip4duploadInfo sip4duploadInfo : sip4duploadInfoList) {
				if (!sip4duploadInfo.getValid())
					continue;

			    // 災害中？
				if (trackDataService.findByCurrentTrackDatas(sip4duploadInfo.localgovinfoid, false).isEmpty() &&
					trackDataService.findByCurrentTrackDatas(sip4duploadInfo.localgovinfoid, true).isEmpty())
					continue;

				String fileName = sip4duploadInfo.providercode + "_" + filenameFormat.format(new Date()) + ".test";

				// 空ファイルを送信する
				sender = getSender(sip4duploadInfo, true);
				try (OutputStream os = sender.getOutputStream(fileName)) {
				}
			}
		} catch (Exception e) {
			throw e;
		}
		finally {
			if (sender != null)
				sender.close();
		}
	}

	/**
	 * 属性定義ファイルの自動生成
	 * @param tablemasterinfoid
	 * @return
	 * @throws JSONException
	 * @throws Sip4dUploadException
	 */
	private static final Set<String> ATTRS_EXCLUDED = new HashSet<String>(Arrays.asList(new String[] {
			TrackdataidAttrService.TRACKDATA_ATTR_ID,
			EdituserAttrService.EDITUSER_ATTR_ID,
			SitecodeAttrService.SITECODE_ATTR_ID
	}));
	public String generateColumns(Long tablemasterinfoid, String infotypecode, String version) throws JSONException, Sip4dUploadException {
		TablemasterInfo tablemasterImfo = tablemasterInfoService.findById(tablemasterinfoid);
		MapDB mapDB = MapDB.getMapDB();
		LayerInfo layerInfo = mapDB.getLayerInfo(tablemasterImfo.getLayerid());
		if (layerInfo == null)
			return null;

		JSONArray columns = new JSONArray();
		if (StringUtil.isNotEmpty(layerInfo.getPubView()))
			layerInfo = mapDB.getLayerInfo(layerInfo.getPubView());
		for (AttrInfo attrInfo : layerInfo.getEditVisibleAttrInfo(false)) {
			// "trackdataid" と "st_edituser", "st_sitecode" を除外する
			if (ATTRS_EXCLUDED.contains(attrInfo.attrId))
				continue;
			String type = switch (attrInfo.dataType) {
			default: yield "String";
			case AttrInfo.DATATYPE_INTEGER: yield "Integer";
			case AttrInfo.DATATYPE_FLOAT: yield "Double";
			case AttrInfo.DATATYPE_SELECT:
			case AttrInfo.DATATYPE_SELECT_INTEGER:
			case AttrInfo.DATATYPE_CHECKBOX: yield "List";
			case AttrInfo.DATATYPE_DATETIME: yield "Datetime";
			};
			JSONObject column = new JSONObject();
			column.put("show", true);
			column.put("name", attrInfo.attrId);
			column.put("jname", attrInfo.name);
			column.put("type", type);
			if (type.equals("List")) {
				String[] strAry =  (attrInfo.dataExp != null ? attrInfo.dataExp : "").split(",");
				if (attrInfo.dataType == AttrInfo.DATATYPE_CHECKBOX)
					strAry = new String[] { "", strAry[0] };
				JSONArray list = new JSONArray(strAry);
				column.put("num_key", list.length());
				column.put("key_list", list);
				column.put("value_list", list);
			}
			columns.put(column);
		}
		JSONObject columnsJson = new JSONObject();
		columnsJson.put("version",  version);
		columnsJson.put("code", infotypecode);
		columnsJson.put("num_column", columns.length());
		columnsJson.put("columns", columns);
		return columnsJson.toString(4);
	}

	/**
	 * 属性定義ファイルの自動生成
	 * 更新カラムを追加
	 * @param tablemasterinfoid
	 * @return
	 * @throws JSONException
	 * @throws Sip4dUploadException
	 */
	public String generateColumnsAddUpdated(Long tablemasterinfoid, String infotypecode, String version) throws JSONException, Sip4dUploadException {
		TablemasterInfo tablemasterImfo = tablemasterInfoService.findById(tablemasterinfoid);
		MapDB mapDB = MapDB.getMapDB();
		LayerInfo layerInfo = mapDB.getLayerInfo(tablemasterImfo.getLayerid());
		if (layerInfo == null)
			return null;

		JSONArray columns = new JSONArray();
		if (StringUtil.isNotEmpty(layerInfo.getPubView())) {
			layerInfo = mapDB.getLayerInfo(layerInfo.getPubView());

			// _puｂ  を追加
			JSONObject pubColumn = new JSONObject();
			pubColumn.put("show", false);
			pubColumn.put("name", "_pub");
			pubColumn.put("jname", "公開フラグ");
			pubColumn.put("type", "List");
			pubColumn.put("num_key", 2);
			pubColumn.put("key_list", new JSONArray("[\"false\",\"true\"]"));
			pubColumn.put("value_list", new JSONArray("[\"false\",\"true\"]"));
			columns.put(pubColumn);

			// _pub_update を追加
			pubColumn = new JSONObject();
			pubColumn.put("show", false);
			pubColumn.put("name", "_pub_update");
			pubColumn.put("jname", "公開フラグ更新日時");
			pubColumn.put("type", "Datetime");
			pubColumn.put("description", "ISO8601(UTC)");
			columns.put(pubColumn);
		}

		// uuid を追加​
		JSONObject uuidColumn = new JSONObject();
		uuidColumn.put("show", false);
		uuidColumn.put("name", "uuid");
		uuidColumn.put("jname", "UUID");
		uuidColumn.put("type", "String");
		columns.put(uuidColumn);

		// geometru_update を追加​
		JSONObject geomColumn = new JSONObject();
		geomColumn.put("show", false);
		geomColumn.put("name", "geometry_update");
		geomColumn.put("jname", lang.__("geometry update time"));
		geomColumn.put("type", "Datetime");
		geomColumn.put("description", "ISO8601(UTC)");
		columns.put(geomColumn);

		// time_to を追加​
		JSONObject timetoColumn = new JSONObject();
		timetoColumn.put("show", false);
		timetoColumn.put("name", "time_to");
		timetoColumn.put("jname", lang.__("delete time"));
		timetoColumn.put("type", "Datetime");
		columns.put(timetoColumn);

		// time_to_update を追加​
		timetoColumn = new JSONObject();
		timetoColumn.put("show", false);
		timetoColumn.put("name", "time_to_update");
		timetoColumn.put("jname", lang.__("delete-time update time"));
		timetoColumn.put("description", "ISO8601(UTC)");
		timetoColumn.put("type", "Datetime");
		columns.put(timetoColumn);

		for (AttrInfo attrInfo : layerInfo.getEditVisibleAttrInfo(false)) {
			// "trackdataid" と "st_edituser", "st_sitecode" を除外する
			if (ATTRS_EXCLUDED.contains(attrInfo.attrId))
				continue;
			String type = switch (attrInfo.dataType) {
			default: yield "String";
			case AttrInfo.DATATYPE_INTEGER: yield "Integer";
			case AttrInfo.DATATYPE_FLOAT: yield "Double";
			case AttrInfo.DATATYPE_SELECT:
			case AttrInfo.DATATYPE_SELECT_INTEGER:
			case AttrInfo.DATATYPE_CHECKBOX: yield "List";
			case AttrInfo.DATATYPE_DATETIME: yield "Datetime";
			};
			JSONObject column = new JSONObject();
			column.put("show", true);
			column.put("name", attrInfo.attrId);
			column.put("jname", attrInfo.name);
			column.put("type", type);
			if (type.equals("List")) {
				String[] strAry =  (attrInfo.dataExp != null ? attrInfo.dataExp : "").split(",");
				if (attrInfo.dataType == AttrInfo.DATATYPE_CHECKBOX)
					strAry = new String[] { "", strAry[0] };
				JSONArray list = new JSONArray(strAry);
				column.put("num_key", list.length());
				column.put("key_list", list);
				column.put("value_list", list);
			}
			columns.put(column);

			// すべての属性の更新日時属性を追加する。​
			JSONObject addColumn = new JSONObject();
			addColumn.put("show", false);
			addColumn.put("name", attrInfo.attrId + "_update");
			addColumn.put("jname", attrInfo.name + "更新日時");
			addColumn.put("type", "Datetime");
			addColumn.put("description", "ISO8601(UTC)");
			columns.put(addColumn);

		}
		JSONObject columnsJson = new JSONObject();
		columnsJson.put("version", version);
		columnsJson.put("code", infotypecode);
		columnsJson.put("num_column", columns.length());
		columnsJson.put("columns", columns);
		return columnsJson.toString(4);
	}

	/**
	 * Sender のインスタンスを取得する
	 * @param sip4duploadInfo
	 * @param directory
	 * @return
	 * @throws Exception
	 */
	public Sender getSender(Sip4duploadInfo sip4duploadInfo, boolean periodicResp) throws Exception {
		String host = sip4duploadInfo.getSftphost();
		String url = sip4duploadInfo.getUrl();
		String directory = sip4duploadInfo.getFiledirectory();

		// HTTP/FTP 送信
		if (url != null && !url.isEmpty()) {

			// FTP
			if (url.startsWith("ftp")) {
				// FTP 送信と同時にローカルのディレクトリに保存
				if (/*(host == null || host.isEmpty()) && */directory != null && !directory.isEmpty())
					return new TeeSender(sip4duploadInfo, new FtpSender(sip4duploadInfo), new LocalSender(sip4duploadInfo));
				// FTP 送信のみ
				else
					return new FtpSender(sip4duploadInfo);
			}

			// HTTP
			else {
				// HTTP 送信と同時にローカルのディレクトリに保存
				if (/*(host == null || host.isEmpty()) && */directory != null && !directory.isEmpty())
					return new TeeSender(sip4duploadInfo, new HttpSender(sip4duploadInfo), new LocalSender(sip4duploadInfo));
				// HTTP 送信のみ
				else
					return new HttpSender(sip4duploadInfo);
			}
		}

		// SFTP 送信
		else if (host != null && !host.isEmpty()) {
			// SFTP 送信と同時にローカルのディレクトリに保存
			if (directory != null && !directory.isEmpty())
				return new TeeSender(sip4duploadInfo, new SftpSender(sip4duploadInfo, periodicResp), new LocalSender(sip4duploadInfo));
			// SFTP 送信のみ
			else
				return new SftpSender(sip4duploadInfo, periodicResp);
		}

		// ローカルのディレクトリに保存
		else if (sip4duploadInfo.filedirectory != null && !sip4duploadInfo.filedirectory.isEmpty()) {
			return new LocalSender(sip4duploadInfo);
		}

		else {
			throw new Sip4dUploadException(lang.__("Incorrect transmission method setting"), null);
		}
	}


	/**
	 * SFTP送信／ローカルファイル保存／HTTP送信の共通クラス
	 */
	private abstract class Sender {

		/**
		 * コンストラクタ
		 * @param sip4duploadInfo
		 * @throws Exception
		 */
		private Sender(Sip4duploadInfo sip4duploadInfo) throws Exception {
		}

		/**
		 * ファイル出力用の OutputStream を返す
		 * @param fileName
		 * @return
		 * @throws Exception
		 */
		public abstract OutputStream getOutputStream(String fileName) throws Exception;

		/**
		 * SFTP 接続を終了する
		 */
		public abstract void close() throws Exception;
	}

	/**
	 *　SFTP でファイルを送信するクラス
	 */
	private class SftpSender extends Sender {
		Session session = null;
		ChannelSftp channel = null;

		/**
		 * コンストラクタ
		 * @param sip4duploadInfo
		 * @param directory
		 * @throws Exception
		 */
		private SftpSender(Sip4duploadInfo sip4duploadInfo, boolean periodicResp) throws Exception {
			super(sip4duploadInfo);
			JSch jsch = new JSch();
			String directory = periodicResp ? sip4duploadInfo.getPeriodicdatadir() : sip4duploadInfo.getSftpdirectory();

			// 公開鍵認証（プライベートキーファイルを指定）
			String privateKeyFile = sip4duploadInfo.getSftpprivatekey();
			jsch.addIdentity(privateKeyFile);
			/*
			String keyName = new File(privateKeyFile).getName();
			byte[] priKey = Files.readAllBytes(new File(privateKeyFile).toPath());
			byte[] pubKey = Files.readAllBytes(new File(privateKeyFile + ".pub").toPath());
			jsch.addIdentity(keyName, priKey, pubKey, null);
			*/
			session = jsch.getSession(sip4duploadInfo.getSftpuser(), sip4duploadInfo.getSftphost(), sip4duploadInfo.getSftpport());

			// known_hosts のチェックをスキップ
		    session.setConfig("StrictHostKeyChecking", "no");

			// SSH 接続
		    session.connect();
		    session.setTimeout(60000);
		    channel = (ChannelSftp) session.openChannel("sftp");
		    channel.connect();

            // ディレクトリ移動
            channel.cd(directory);
		}

		@Override
		public OutputStream getOutputStream(String fileName) throws Exception {
			return new BufferedOutputStream(channel.put(fileName));
		}

		@Override
		public void close() {
	        if (channel != null)
	        	channel.disconnect();
	        if (session != null)
	        	session.disconnect();
		}
	}

	/**
	 * ローカルのディレクトリにファイルを保存するクラス
	 */
	private class LocalSender extends Sender {
		private String directory = null;

		/**
		 * コンストラクタ
		 * @param sip4duploadInfo
		 * @param directory
		 * @throws Exception
		 */
		private LocalSender(Sip4duploadInfo sip4duploadInfo) throws Exception {
			super(sip4duploadInfo);
			logger.debug("sip4d upload: LocalSender constructor.");
			this.directory = sip4duploadInfo.filedirectory;
		}

		@Override
		public OutputStream getOutputStream(String fileName) throws Exception {
			logger.debug("sip4d upload: LocalSender getOutputStream.");
			return new BufferedOutputStream(new FileOutputStream(new File(new File(directory), fileName)));
		}

		@Override
		public void close() {
			logger.debug("sip4d upload: LocalSender close.");
		}

	}

	/**
	 * HTTP（multipart/form-data）でファイルを送信するクラス
	 */
	private class HttpSender extends Sender {
		private String httpUrl;
		private String username;
		private String password;
		private String boundary;
		private HttpURLConnection connection = null;
		private OutputStream out = null;
		private int count = 0;

		/**
		 * コンストラクタ
		 * @param sip4duploadInfo
		 * @throws Exception
		 */
		private HttpSender(Sip4duploadInfo sip4duploadInfo) throws Exception {
			super(sip4duploadInfo);
			httpUrl = sip4duploadInfo.url;
			username = sip4duploadInfo.username;
			password = sip4duploadInfo.password;
			boundary = UUID.randomUUID().toString().replaceAll("-", "");
		}

		@Override
		public OutputStream getOutputStream(String fileName) throws Exception {
			if (connection == null) {
	            URL url = new URL(httpUrl);
	            connection = (HttpURLConnection)url.openConnection();
	            connection.setDoInput(true);
	            connection.setDoOutput(true);
	            connection.setUseCaches(false);
	            connection.setRequestMethod("POST");
	            connection.setRequestProperty("Connection", "Keep-Alive");
	            connection.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);

	            // BASIC 認証
	            if (!StringUtil.isEmpty(username) && !StringUtil.isEmpty(password)) {
	            	String auth = Base64.getEncoder().encodeToString((username + ":" + password).getBytes(StandardCharsets.UTF_8));
	            	connection.setRequestProperty("Authorization", "Basic " + auth);
	            }
			}

            out = connection.getOutputStream();
            BufferedWriter br = new BufferedWriter(new OutputStreamWriter(out));

            // part ヘッダ
            br.write("\r\n--" + boundary + "\r\n");
            br.write("Content-Disposition: form-data; name=\"file" + count++ + "\"; filename=\"" + fileName + "\"\r\n");
            br.write("Content-Type: application/zip\r\n\r\n");
            br.flush();

			return new BufferedOutputStream(out) {
	            // 呼び出し元が outputstream を close するのを回避
				@Override
            	public void close() throws IOException {
            		flush();
            	}
            };
		}

		@Override
		public void close() throws Exception {
			try {
				if (out == null)
					return ;
	            BufferedWriter br = new BufferedWriter(new OutputStreamWriter(out));

	            // 最終行を出力する
	            br.write("\r\n--" + boundary + "--\r\n");
	            br.flush();

	            // ステータスコードをチェック
	            int code = connection.getResponseCode();
	            if (code != 200) {
	            	throw new Sip4dUploadException(lang.__("HTTP upload error, status code=") + code, null);
	            }
			}
			finally {
				if (connection != null) {
					connection.disconnect();
				}
				if (out != null) {
					try {
						out.close();
					} catch (IOException e) {
					}
				}
			}
		}
	}

	/**
	 * FTPでファイルを送信するクラス
	 */
	private class FtpSender extends Sender {
		private FTPClient ftp = null;
		private Thread thread = null;
		private PipedInputStream pis = null;
		private PipedOutputStream pos = null;

		/**
		 * コンストラクタ
		 * @param sip4duploadInfo
		 * @throws Exception
		 */
		private FtpSender(Sip4duploadInfo sip4duploadInfo) throws Exception {
			super(sip4duploadInfo);
			logger.debug("sip4d upload: FtpSender constructor start.");
			String passive = Config.getString("SIP4D_UPLOAD_FTP_PASSIVEMODE");
			boolean ftpPassive = passive != null ? Boolean.parseBoolean(passive) : true;

			// URL 解析
			URL urlObj = new URL(sip4duploadInfo.url.replaceAll("^ftps:", "ftp:"));
			String ftpHost = urlObj.getHost();
			int ftpPort = urlObj.getPort();
			String ftpDirectory = urlObj.getPath();
			if (ftpDirectory.length() >= 2)
				ftpDirectory = ftpDirectory.substring(1);
			else
				ftpDirectory = null;

			// 最初 FTPS で接続し、失敗したら再度 FTP で接続する
			if (!connectFtps(ftpHost, ftpPort))
				connectFtp(ftpHost, ftpPort);
			logger.debug("sip4d upload: ftp connect done.");

			// ログイン
			if (!ftp.login(sip4duploadInfo.username, sip4duploadInfo.password)) {
				throw new Sip4dUploadException(lang.__("FTP login failed."), null);
			}
			logger.debug("sip4d upload: ftp login done.");

			// passive/active モードセット
			if (ftpPassive)
				ftp.enterLocalPassiveMode();
			else
				ftp.enterLocalActiveMode();

			ftp.setFileType(FTP.BINARY_FILE_TYPE);

            // ディレクトリ移動
			if (ftpDirectory != null) {
				if (!ftp.changeWorkingDirectory(ftpDirectory)) {
					throw new Sip4dUploadException(lang.__("FTP folder failed to move."), null);
				}
			}
			logger.debug("sip4d upload: FtpSender constructor end.");
		}

		/**
		 * FTP で接続する
		 * @param ftpHost
		 * @param ftpPort
		 * @return
		 * @throws SocketException
		 * @throws IOException
		 * @throws Sip4dUploadException
		 */
		protected void connectFtp(String ftpHost, int ftpPort) throws SocketException, IOException, Sip4dUploadException {
			logger.debug("sip4d upload: connectFtp start.");
			ftp = new FTPClient();
			ftp.setConnectTimeout(60000);
			ftp.connect(ftpHost, ftpPort < 0 ? 21 : ftpPort);
			if (!FTPReply.isPositiveCompletion(ftp.getReplyCode())) {
				ftp.disconnect();
				logger.debug("sip4d upload: connectFtp fail.");
				throw new Sip4dUploadException(lang.__("FTP connection failed."), null);
			}
			ftp.setDataTimeout(60000);
			logger.debug("sip4d upload: connectFtp end.");
		}

		/**
		 * FTPS で接続する
		 * @param ftpHost
		 * @param ftpPort
		 * @return
		 * @throws SocketException
		 * @throws IOException
		 * @throws Sip4dUploadException
		 */
		private boolean connectFtps(String ftpHost, int ftpPort) throws SocketException, IOException, Sip4dUploadException {
			logger.debug("sip4d upload: connectFtps start.");
			FTPSClient ftps = new FTPSClient("TLS", false);
			ftps.setConnectTimeout(60000);
			try {
				ftps.connect(ftpHost, ftpPort < 0 ? 21 : ftpPort);
			} catch (SSLException e) {
				logger.debug("sip4d upload: connectFtps fail 1.", e);
				return false;
			}

			if (!FTPReply.isPositiveCompletion(ftps.getReplyCode())) {
				ftps.disconnect();
				logger.debug("sip4d upload: connectFtps fail 2.");
				throw new Sip4dUploadException(lang.__("FTP connection failed."), null);
			}
			ftps.setDataTimeout(60000);
			ftps.execPBSZ(0);
			ftps.execPROT("P");
			ftp =  ftps;
			logger.debug("sip4d upload: connectFtps done.");
			return true;
		}

		@Override
		public OutputStream getOutputStream(String fileName) throws Exception {
			logger.debug("sip4d upload: getOutputStream start.");
			// ftp.storeFileStream(...) は、OutputStreeam が close されると FTP が切断されるため、
			// ftp.storeFile(...) を別スレッドで実行し、PipedInputStream/PipedOutputStream で接続する
			pis = new PipedInputStream(4096);
			pos = new PipedOutputStream(pis) {
				public void close() throws IOException {
					super.close();
					logger.debug("sip4d upload: getOutputStream close start.");
					if (thread != null) {
						try {
							thread.join();
						} catch (InterruptedException e) {
						}
						thread = null;
					}
					pos = null;
					logger.debug("sip4d upload: getOutputStream close end.");
				}
			};

			thread = new Thread() {
				public void run() {
					logger.debug("sip4d upload: ftp thread start.");
					try {
						if (!ftp.storeFile(fileName, pis)) {
							throw new IOException(ftp.getReplyString());
						}
						logger.debug("sip4d upload: ftp thread end.");
					} catch (IOException e) {
						logger.debug("sip4d upload: ftp thread failed.", e);
						logger.error(lang.__("FTP upload failed."), e);
					} finally {
						try {
							pis.close();
							pis = null;
						} catch (IOException e) {
						}
					}
				}
			};

			logger.debug("sip4d upload: getOutputStream thread.start.");
			thread.start();
			logger.debug("sip4d upload: getOutputStream end.");
			return pos;
		}

		@Override
		public void close() throws Exception {
			if (ftp != null && ftp.isConnected()) {
				try {
					ftp.disconnect();
				} catch (IOException e1) {
				}
			}
			logger.debug("sip4d upload: FtpSender close done.");
		}
	}

	/**
	 * ２つの送信先に同時に送信するクラス
	 */
	private class TeeSender extends Sender {
		Sender sender1;
		Sender sender2;

		private TeeSender(Sip4duploadInfo sip4duploadInfo, Sender sender1, Sender sender2) throws Exception {
			super(sip4duploadInfo);
			this.sender1 = sender1;
			this.sender2 = sender2;
		}

		@Override
		public OutputStream getOutputStream(String fileName) throws Exception {
			return new TeeOutputStream(sender1.getOutputStream(fileName), sender2.getOutputStream(fileName));
		}

		@Override
		public void close() throws Exception {
			sender1.close();
			sender2.close();
		}
	}

}