package jp.ecom_plat.saigaitask.service;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.Writer;
import java.lang.reflect.Field;
import java.net.HttpURLConnection;
import java.net.SocketException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import java.util.Set;
import java.util.TimeZone;
import java.util.UUID;
import java.util.Vector;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import jakarta.annotation.Resource;
import javax.net.ssl.SSLException;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPReply;
import org.apache.commons.net.ftp.FTPSClient;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.seasar.extension.jdbc.JdbcManager;
import org.seasar.extension.jdbc.name.PropertyName;
import org.seasar.framework.beans.util.BeanMap;
import org.seasar.framework.util.StringUtil;
import org.springframework.web.multipart.MultipartFile;

import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.Session;
import com.jcraft.jsch.SftpATTRS;
import jp.ecom_plat.map.db.AttrInfo;
import jp.ecom_plat.map.db.AttrUpdatedInfo;
import jp.ecom_plat.map.db.ExMapDB;
import jp.ecom_plat.map.db.FeatureDB;
import jp.ecom_plat.map.db.FeatureResult;
import jp.ecom_plat.map.db.FeatureResultList;
import jp.ecom_plat.map.db.LayerGroupInfo;
import jp.ecom_plat.map.db.LayerInfo;
import jp.ecom_plat.map.db.LayerInfo.TimeSeriesType;
import jp.ecom_plat.map.db.MapDB;
import jp.ecom_plat.map.db.MapGroupInfo;
import jp.ecom_plat.map.db.MapInfo;
import jp.ecom_plat.map.db.MapLayerInfo;
import jp.ecom_plat.map.db.UserInfo;
import jp.ecom_plat.map.file.ContentsFile;
import jp.ecom_plat.map.file.SLDFile;
import jp.ecom_plat.map.util.FileUploadUtil;
import jp.ecom_plat.map.util.GeoJSONFileUtils;
import jp.ecom_plat.saigaitask.action.page.map.GeotiffAction;
import jp.ecom_plat.saigaitask.dto.LoginDataDto;
import jp.ecom_plat.saigaitask.entity.Names;
import jp.ecom_plat.saigaitask.entity.db.GeojsonimportInfo;
import jp.ecom_plat.saigaitask.entity.db.LocalgovInfo;
import jp.ecom_plat.saigaitask.entity.db.MaplayerInfo;
import jp.ecom_plat.saigaitask.entity.db.MaplayerattrInfo;
import jp.ecom_plat.saigaitask.entity.db.MapmasterInfo;
import jp.ecom_plat.saigaitask.entity.db.TablemasterInfo;
import jp.ecom_plat.saigaitask.entity.db.TrackData;
import jp.ecom_plat.saigaitask.entity.db.TracktableInfo;
import jp.ecom_plat.saigaitask.entity.names.GeojsonimportInfoNames;
import jp.ecom_plat.saigaitask.entity.names.MaplayerInfoNames;
import jp.ecom_plat.saigaitask.entity.names.MaplayerattrInfoNames;
import jp.ecom_plat.saigaitask.entity.names.TablemasterInfoNames;
import jp.ecom_plat.saigaitask.form.page.map.GeoTiffForm;
import jp.ecom_plat.saigaitask.service.ConnidService.Converter;
import jp.ecom_plat.saigaitask.service.GeojsonImportService.GeojsonImportException;
import jp.ecom_plat.saigaitask.service.db.GeojsonimportInfoService;
import jp.ecom_plat.saigaitask.service.db.LocalgovInfoService;
import jp.ecom_plat.saigaitask.service.db.MaplayerInfoService;
import jp.ecom_plat.saigaitask.service.db.MaplayerattrInfoService;
import jp.ecom_plat.saigaitask.service.db.MapmasterInfoService;
import jp.ecom_plat.saigaitask.service.db.TablemasterInfoService;
import jp.ecom_plat.saigaitask.service.db.TrackDataService;
import jp.ecom_plat.saigaitask.service.db.TracktableInfoService;
import jp.ecom_plat.saigaitask.service.ecommap.FileUploadService;
import jp.ecom_plat.saigaitask.service.ecommap.MapService;
import jp.ecom_plat.saigaitask.util.Config;
import jp.ecom_plat.saigaitask.util.SaigaiTaskDBLang;
import jp.ecom_plat.saigaitask.util.SaigaiTaskLangUtils;
import jp.ecom_plat.saigaitask.util.SpringContext;
import jp.ecom_plat.saigaitask.util.HttpUtil;
import jp.ecom_plat.saigaitask.util.OutboundHostValidator;
import jp.ecom_plat.saigaitask.util.UrlSchemeValidator;

@org.springframework.stereotype.Service
public class GeojsonImportService {
	private static final String ICON_DIR_NAME = "/files/icons/sip4d/";
	protected static final String[] GEOMETRY_TYPES = { "POINT", "LINESTRING", "POLYGON", "MULTIPOINT", "MULTILINESTRING", "MULTIPOLYGON" };
	private static final Set<String> RESERVED_ATTRID = Set.of((Config.getString("SIP4D_ZIP_RESERVED_COLUMN_NAME") + "," + Config.getString("SIP4D_ZIP_RESERVED_ATTRID")).split(","));
	private static final PropertyName<?>[] updateExcludesAry = {
			Names.geojsonimportInfo().localgovinfoid(),
			Names.geojsonimportInfo().tablemasterinfoid(),
			Names.geojsonimportInfo().url(),
			Names.geojsonimportInfo().authkey(),
			Names.geojsonimportInfo().interval(),
			Names.geojsonimportInfo().valid(),
			Names.geojsonimportInfo().note(),
			Names.geojsonimportInfo().flag(),
			Names.geojsonimportInfo().linestringtableid(),
			Names.geojsonimportInfo().polygontableid(),
			Names.geojsonimportInfo().multipointtableid(),
			Names.geojsonimportInfo().multilinestringtableid(),
			Names.geojsonimportInfo().multipolygontableid(),
			Names.geojsonimportInfo().resourceid(),
			Names.geojsonimportInfo().pollinginterval(),
			Names.geojsonimportInfo().trackdataid(),
			Names.geojsonimportInfo().format(),
			Names.geojsonimportInfo().ftpuser(),
			Names.geojsonimportInfo().ftppassword(),
			Names.geojsonimportInfo().importmode()
	};

	public static final int FORMAT_GEOJSON = 1;
	public static final int FORMAT_SIP4DZIP = 2;
	public static final int FORMAT_ATOMFEED = 3;
	protected static final int F_GEOJSON = 0;
	protected static final int F_COLUMNS = 1;
	protected static final int F_STYLE = 2;

	public Map<Long, JSONObject> errorMap = new HashMap<Long, JSONObject>();
	private Logger logger = LogManager.getLogger(GeojsonImportService.class);
	private TablemasterInfo[] tablemasterInfos;
	private MapDB mapDB = MapDB.getMapDB();
	private Map<Long, Date> lastExecution = new HashMap<>();

	@Resource
	protected JdbcManager jdbcManager;
	@Resource
	protected LoginDataDto loginDataDto;
	@Resource
	protected GeojsonimportInfoService geojsonimportInfoService;
	@Resource
	protected TablemasterInfoService tablemasterInfoService;
	@Resource
	protected TrackDataService trackDataService;
	@Resource
	protected MapService mapService;
	@Resource
	protected SaigaiTaskDBLang lang;
	@Resource
	protected MapmasterInfoService mapmasterInfoService;
	@Resource
	protected TrackdataidAttrService trackdataidAttrService;
	@Resource
	protected EdituserAttrService edituserAttrService;
	@Resource
	protected ParentfidAttrService parentfidAttrService;
	@Resource
	protected CkanPollingService ckanPollingService;
	@Resource
	protected Sip4dMapImportService sip4dMapImportService;
	@Resource
	protected TableService tableService;
	@Resource
	protected GeotiffAction geotiffAction;
	@Resource
	protected FileUploadService fileUploadService;
	@Resource
	protected SitecodeAttrService sitecodeAttrService;
	@Resource
	protected LocalgovInfoService localgovInfoService;
	@Resource
	protected MaplayerInfoService maplayerInfoService;
	@Resource
	protected MaplayerattrInfoService maplayerattrInfoService;
	@Resource
	protected TracktableInfoService tracktableInfoService;
	@Resource
	protected ConnidService connidService;
	@Resource 
	protected AskGeminiService askGeminiService;

	/**
	 * クラス内部で使用する Exception
	 */
	public static class GeojsonImportException extends Exception {
		private static final long serialVersionUID = 1L;
		private boolean loginError = false;
		private boolean communicationError = false;
		public GeojsonImportException(String msg) {
			super(msg);
		}
		public GeojsonImportException(JSONObject result) throws JSONException {
			super(result.optString("error"));
			if (result.has("loginError"))
				this.loginError = result.getBoolean("loginError");
			if (!result.has("connectOK"))
				this.communicationError = true;
		}
		public boolean isLoginError() {
			return loginError;
		}
		public boolean isCommunicationError() {
			return communicationError;
		}
	}

	/**
	 * 一定時間間隔で実行される処理
	 */
	protected class TimerTask implements Runnable {
		private GeojsonimportInfo geojsonimportInfo;
		private LoginDataDto loginDataDto = new LoginDataDto();
		private Integer menuinfoid;
		private boolean raster = false;
		private boolean sip4dmap = false;
		private Exception exception = null;
		private boolean background = true;
		private Long mapid = null;
		private boolean useUUID = false;
		private String siteCode = null;
		private boolean allowModifyLayer = false;
		private Timestamp defaultUpdated = null;
		private String sip4dLayerName = null;
		private JSONObject metaJson = null;
		private boolean layerPublish = false;

		protected TimerTask(GeojsonimportInfo geojsonImportInfo, Integer menuinfoid, boolean sip4dmap) {
			this.geojsonimportInfo = geojsonImportInfo;
			this.menuinfoid = menuinfoid;
			this.sip4dmap = sip4dmap;

			if (geojsonImportInfo.tablemasterinfoid != null)
				geojsonImportInfo.tablemasterInfo = tablemasterInfoService.findById(geojsonImportInfo.tablemasterinfoid);
			if (geojsonImportInfo.linestringtableid != null)
				geojsonImportInfo.linestringtableInfo = tablemasterInfoService.findById(geojsonImportInfo.linestringtableid);
			if (geojsonImportInfo.polygontableid != null)
				geojsonImportInfo.polygontableInfo = tablemasterInfoService.findById(geojsonImportInfo.polygontableid);
			if (geojsonImportInfo.multipointtableid != null)
				geojsonImportInfo.multipointtableInfo = tablemasterInfoService.findById(geojsonImportInfo.multipointtableid);
			if (geojsonImportInfo.multilinestringtableid != null)
				geojsonImportInfo.multilinestringtableInfo = tablemasterInfoService.findById(geojsonImportInfo.multilinestringtableid);
			if (geojsonImportInfo.multipolygontableid != null)
				geojsonImportInfo.multipolygontableInfo = tablemasterInfoService.findById(geojsonImportInfo.multipolygontableid);
		}

		@Override
		public void run() {

			// 訓練中の災害がある場合は何もしない
//			List<TrackData> trainingTrackDataList = trackDataService.findByCurrentTrackDatas(geojsonimportInfo.localgovinfoid, true);
//			if (trainingTrackDataList.size() > 0)
//				return;

			raster = menuinfoid != null;

			// 点・線・面のレイヤID
			tablemasterInfos = new TablemasterInfo[] {
					geojsonimportInfo.getTablemasterInfo(),
					geojsonimportInfo.getLinestringtableInfo(),
					geojsonimportInfo.getPolygontableInfo(),
					geojsonimportInfo.getMultipointtableInfo(),
					geojsonimportInfo.getMultilinestringtableInfo(),
					geojsonimportInfo.getMultipolygontableInfo()
			};

			// 動的取込
			if (geojsonimportInfo.getFlag() == 1) {
				importDynamic();
			}

			// URL 指定取込
			else {
				importByUrl();
			}
		}

		/**
		 * URL 指定取込
		 */
		private void importByUrl() {

			// SIP4D-ZIP は除外
			if (geojsonimportInfo.format == FORMAT_SIP4DZIP)
				return;

			// 災害がない場合は何もしない
			List<TrackData> trackDataList = trackDataService.findByCurrentTrackDatas(geojsonimportInfo.localgovinfoid);
			if (trackDataList.size() == 0)
				return;
			TrackData trackData = trackDataList.get(0);

			loginDataDto.setLocalgovinfoid(geojsonimportInfo.localgovinfoid);
			loginDataDto.setTrackdataid(trackData.getId());

			try {

				// HTTP リクエストを送出する
				JSONObject result;
				if (geojsonimportInfo.url.startsWith("http")) {
					result = sendHttpRequest(null, geojsonimportInfo.url, geojsonimportInfo, null, null);
					if (result.has("error")) {
						throw new GeojsonImportException(result);
					}
				}

				// FTP リクエストを送出する
				else if (geojsonimportInfo.url.startsWith("ftp")) {
					result = sendFtpRequest(null, geojsonimportInfo.url, geojsonimportInfo, null, null);
					if (result.has("error")) {
						throw new GeojsonImportException(result);
					}
				}

				// SFTP リクエストを送出する
				else if (geojsonimportInfo.url.startsWith("sftp")) {
					result = sendSftpRequest(null, geojsonimportInfo.url, geojsonimportInfo, null, null);
					if (result.has("error")) {
						throw new GeojsonImportException(result);
					}
				}

				else {
					throw new GeojsonImportException(lang.__("Invalid URL"));
				}

				// ファイルの変更時刻を比較する
				String lastModified = result.optString("lastModified");
				GeojsonimportInfo info = geojsonimportInfoService.findById(geojsonimportInfo.id);
				boolean modified = lastModified == null || info != null && !lastModified.equals(info.getLastmodified());

				// ファイルの更新時刻が前回と異なる場合
				if (modified) {
					logger.info("geojson import start");

					// 地物を追加する
					addFeature(result, null, trackData.getId(), info.importmode == 1);

					//　ファイルの更新時刻を保存する
					geojsonimportInfoService.updateLastmodified(geojsonimportInfo.id, lastModified, trackData.id);

					logger.info("geojson import end");
				}

				// エラーがなければ errorMap から削除
				synchronized(errorMap) {
					errorMap.remove(geojsonimportInfo.getLocalgovinfoid());
				}

			} catch (Exception e) {

				// errorMap に追加
				if (background) {
					String error = e instanceof GeojsonImportException ? e.getMessage() : e.toString();
					JSONObject json = new JSONObject();
					try {
						json.put("error", error);
						json.put("infoid", geojsonimportInfo.getId());
						json.put("flag", geojsonimportInfo.getFlag());
						synchronized(errorMap) {
							errorMap.put(geojsonimportInfo.getLocalgovinfoid(), json);
						}
					} catch (JSONException e1) {
					}
					logger.error(error, e);
				}

				// フォアグラウンド処理のエラーを画面に通知する
				else {
					exception = e;
				}
			}
		}

		/**
		 * 動的取込
		 */
		private void importDynamic() {
			GeojsonimportInfo info = geojsonimportInfoService.findById(geojsonimportInfo.id);
			if (info == null || !info.getValid())
				return;
			List<TrackData> trackDataList = trackDataService.findByCurrentTrackDatas(geojsonimportInfo.localgovinfoid);
			TrackData trackData = null;
			// 本番災害がない場合は訓練情報を検索
			if (trackDataList.size() == 0)
				trackDataList = trackDataService.findByCurrentTrackDatas(geojsonimportInfo.localgovinfoid, true);
			if (trackDataList.size() > 0) {
				trackData = trackDataList.get(0);
			}

			// バックグラウンド処理用に loginDataDto を用意する
			loginDataDto.setLocalgovinfoid(geojsonimportInfo.localgovinfoid);
			loginDataDto.setTrackdataid(trackData == null ? 0 : trackData.getId());
			if (!background) {
				loginDataDto.setUnitInfo(GeojsonImportService.this.loginDataDto.getUnitInfo());
				loginDataDto.setGroupInfo(GeojsonImportService.this.loginDataDto.getGroupInfo());
			}
			//UserInfo userInfo = mapDB.getAuthIdUserInfo(loginDataDto.getEcomUser());

			try {

				/* 2021/02/03 沖縄県での実証実験にて仕様変更。
				 * 静的データの場合もあるため、災害終了しても削除しないように修正。
				 *
				 * ※仕様変更詳細
				 * 「[FTP]沖縄県_避難所情報(2021/01/29 16:46)」を、
				 * 災害「操作訓練210201」	2021年02月01日 16時02分 ～2021年02月03日 15時02分 にて追加し、
				 * その後、新しい災害「操作訓練210203」を2021年02月03日 15時02分 開始	で起動した。
				 *
				 * この時に、新しい災害「操作訓練210203」でまた「[FTP]沖縄県_避難所情報(2021/01/29 16:46)」を地図追加すると、
				 * 凡例にレイヤが追加されたが、地図上になにも表示されない状態となった。
				 * しばらくすると、定期更新により地図上に避難所が表示された。（少しラグが発生した）
				 *
				 * それと、同じファイルを追加したため、過去の災害で閲覧すると、データが二重で見えてしまう問題があった。
				 * ecommap_saigaitask_task3=# select time_from, time_to, count(time_from) from c23512 group by time_from, time_to order by time_to;
				 *        time_from        |          time_to           | count
				 * ------------------------+----------------------------+-------
				 *  2021-01-29 16:47:42+09 | 2021-02-03 15:02:31.999+09 |  1817
				 *  2021-02-03 15:02:32+09 | 2021-02-03 15:02:32+09     |  1817
				 *  2021-01-29 16:47:42+09 | infinity                   |  1817
				 *  (3 行)
				 *
				// 災害が終了したときの処理
				if (info.trackdataid != null && (trackDataList.size() == 0 || !trackDataList.get(0).getId().equals(info.trackdataid))) {
					TrackData deleteTrackData = trackDataService.findById(info.trackdataid);

					// 全レイヤの地物を削除
					deleteAllLayerFeatures(info, userInfo, deleteTrackData);

					//　trackdataid をクリアする
					geojsonimportInfoService.updateLastmodified(geojsonimportInfo.id, null, null);
				}
				 */

				// 災害がない場合は何もしない
				if (trackDataList.size() == 0)
					return;

				// 情報日時を比較する
				String url = info.getUrl();
				if (url == null)
					return;
				String informationDate = info.getInformationdate();
				boolean modified = url != null && (informationDate == null || !informationDate.equals(info.getLastmodified()));

				// ファイルの更新時刻が前回と異なる場合
				if (modified) {
					logger.info("geojson import start");
					// 情報日時（UTC）をパーズする
					DateFormat format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
					format.setTimeZone(TimeZone.getTimeZone("UTC"));
					Date date = informationDate != null ? format.parse(informationDate) : null;

					// HTTP リクエストを送出する
					JSONObject result;
					if (url.startsWith("http")) {
						result = sendHttpRequest(loginDataDto, url, info, date, trackData.getId());
						if (result.has("error")) {
							try {
								logger.warn("GeojsonImport failed geojsonimportinfoid=" + info.id + " url=" + url + " date=" + date);
							} catch (Exception e) {
							}
							throw new GeojsonImportException(result);
						}
					}

					// FTP リクエストを送出する
					else if (url.startsWith("ftp")) {
						result = sendFtpRequest(loginDataDto, url, info, date, trackData.getId());
						if (result.has("error")) {
							try {
								logger.warn("GeojsonImport failed geojsonimportinfoid=" + info.id + " url=" + url + " date=" + date);
							} catch (Exception e) {
							}
							throw new GeojsonImportException(result);
						}
					}

					// SFTP リクエストを送出する
					else if (url.startsWith("sftp")) {
						result = sendSftpRequest(loginDataDto, url, info, date, trackData.getId());
						if (result.has("error")) {
							try {
								logger.warn("GeojsonImport failed geojsonimportinfoid=" + info.id + " url=" + url + " date=" + date);
							} catch (Exception e) {
							}
							throw new GeojsonImportException(result);
						}
					}

					else {
						try {
							logger.warn("GeojsonImport failed geojsonimportinfoid=" + info.id + " url=" + url + " date=" + date);
						} catch (Exception e) {
						}
						throw new GeojsonImportException(lang.__("Invalid URL"));
					}

					// 地物を追加する
					if (result.has("response")) {
						addFeature(result, date, trackData.getId(), info.importmode == 1);
					}

					// 情報日時を保存する
					geojsonimportInfoService.updateLastmodified(geojsonimportInfo.id, informationDate, trackData.id);

					logger.info("geojson import end");
				}

				// エラーがなければ errorMap から削除
				synchronized(errorMap) {
					errorMap.remove(geojsonimportInfo.getLocalgovinfoid());
				}

			} catch (Exception e) {

				// errorMap に追加
				if (background) {
					String error = e instanceof GeojsonImportException ? e.getMessage() : e.toString();
					JSONObject json = new JSONObject();
					try {
						json.put("error", error);
						json.put("infoid", geojsonimportInfo.getId());
						json.put("flag", geojsonimportInfo.getFlag());
						synchronized (errorMap) {
							errorMap.put(geojsonimportInfo.getLocalgovinfoid(), json);
						}
					} catch (JSONException e1) {
					}
					exception = e;
					logger.error(error, e);
				}

				// フォアグラウンド処理のエラーを画面に通知する
				else {
					exception = e;
				}
			}
		}

		/**
		 * 地物を追加する（GeoJSON 取得）
		 *
		 * @param result
		 * @param date
		 * @param trackdataid
		 * @throws Exception
		 */
		private void addFeature(JSONObject result, Date date, Long trackdataid, boolean deleteCompletely) throws Exception {
			//MapDB mapDB = MapDB.getMapDB();

			// 点・線・面の各レイヤについて実行する
			for (int j = 0; j < tablemasterInfos.length; j++) {
				if (tablemasterInfos[j] == null)
					continue;

				// 対象のジオメトリ型のみを含む JeoJSON を作成する
				LayerInfo layerInfo = mapDB.getLayerInfo(tablemasterInfos[j].getLayerid());
				String geoJsonStr = result.optString("response");
				JSONObject geoJson = new JSONObject(geoJsonStr);
				JSONArray features = geoJson.getJSONArray("features");
				JSONArray featuresNew = new JSONArray();
				for (int i = 0; i < features.length(); i++) {
					JSONObject feature = features.getJSONObject(i);
					if (feature.getJSONObject("geometry").optString("type").compareToIgnoreCase(layerInfo.getGeometryType()) == 0) {
						featuresNew.put(feature);
					}
				}
				geoJson.put("features", featuresNew);

				// 地物を追加
				addFeature(loginDataDto, date, trackdataid, geoJson, layerInfo, null, null, null, null, null, deleteCompletely, layerInfo.getGeometryType(), null);
			}
		}

		/**
		 * 地物を追加する（共通）
		 * 
		 * @param loginDataDto
		 * @param date
		 * @param trackdataid
		 * @param geoJson
		 * @param layerInfo
		 * @param deleteCompletely TODO
		 * @throws Exception
		 */
		protected void addFeature(LoginDataDto loginDataDto, Date date, Long trackdataid, JSONObject geoJson,
				LayerInfo layerInfo, List<UUID> uuidList, List<Map<String, Timestamp>> updatedList,
				List<String> attrIdList, Map<String, String> fileAttrIdToTitle, Map<String, byte[]> iconData,
				boolean deleteCompletely, String geomType, Converter converter) throws Exception {
			logger.debug("GeojsonImportSeervice#addFeature start");
			File jsonFile = null;
			File txtFile = null;
			BufferedReader br = null;
			try {
				//MapDB mapDB = MapDB.getMapDB();
				UserInfo userInfo = mapDB.getAuthIdUserInfo(loginDataDto.getEcomUser());

				// 属性の名称と ID の List を作成する
				List<String> attrNameList;
				if (attrIdList == null) {
					attrIdList = new ArrayList<String>();
					attrNameList = new ArrayList<String>();
					for (int i = 0; i < layerInfo.countAttrInfo(); i++) {
						AttrInfo attrInfo = layerInfo.getAttrInfo(i);
						attrIdList.add(attrInfo.attrId);
						attrNameList.add(attrInfo.name);
					}
				} else {
					attrNameList = attrIdList;
				}

				// JeoJSON を一時ファイルに書き出す
				jsonFile = File.createTempFile("GJI", ".json");
				PrintWriter pw = new PrintWriter(jsonFile, "UTF-8");
				//geoJson.write(pw);
				pw.write(geoJson.toString());
				pw.close();

				// GeoJSON ファイルより全地物を抽出する
				boolean writeHeader = false; // ヘッダ無しでよい？
				// 複数ジオメトリ形状の対応
				boolean point2Polygon = false;
				boolean line2Polygon = false;
				boolean point2Line = false;
				txtFile = GeoJSONFileUtils.getImportFile(jsonFile, 0, geomType, 0, attrNameList, writeHeader, 5.0f,
						point2Polygon, line2Polygon, point2Line);
				br = new BufferedReader(new FileReader(txtFile));

				// UUID を使用して地物を更新する
				logger.debug("GeojsonImportSeervice#addFeature useUUID=" + useUUID);
				if (useUUID) {
					if (!layerInfo.uuidEnabled) {
						throw new GeojsonImportException(lang.__("UUID invalid"));
					}
					logger.debug("GeojsonImportService#addFeature call updateFeature");
					updateFeature(loginDataDto, date, trackdataid, geoJson, layerInfo, uuidList, updatedList, br, attrIdList, fileAttrIdToTitle, iconData, converter);
					return;
				}

				// 既存の全地物を削除
				deleteAllFeatures(userInfo, layerInfo, date, deleteCompletely);
				logger.debug("GeojsonImportSeervice#addFeature deleteAllFeatures done");

				// GeoJSON より抽出した地物を追加する
				String line;
				while ((line = br.readLine()) != null) {
					logger.debug("GeojsonImportSeervice#addFeature line=" + (line.length() > 100 ? line.subSequence(0, 100) + "..." : line));
					try {
						HashMap<String, String> attrs = new HashMap<String, String>();
						String geom = null;

						// 災害ID
						attrs.put(TrackdataidAttrService.TRACKDATA_ATTR_ID, trackdataid.toString());
						// 編集者
						attrs.put(EdituserAttrService.EDITUSER_ATTR_ID, getLoginName(loginDataDto));
						// サイトコード
						attrs.put(SitecodeAttrService.SITECODE_ATTR_ID, siteCode);

						// tab区切り
						String[] values = line.split("\t", -1);
						for (int i = 0; i < values.length; i++) {
							String value = values[i];
							if (value.isEmpty())
								value = null;
							// １つめは geometry
							if (i == 0) {
								geom = value;
								if ("NULL".equals(geom))
									geom = null;
							}
							else {
								String attrId = attrIdList.get(i - 1);
								if (converter != null)
									value = converter.getListValueByConnid(attrId, value);
								attrs.put(attrId, value);
							}
						}
						/*
						// 情報日時
						if (date != null) {
							// 文字列（UTC）に変換
							DateFormat format = FormUtils.getTimestampFormat();
							format.setTimeZone(TimeZone.getTimeZone("UTC"));
							String timeStr = format.format(date);
							attrs.put("time_from", timeStr);
						}
						 */

						// 地物を追加
						logger.debug("GeojsonImportService#addFeature call insertFeature");
						mapService.insertFeature(loginDataDto.getEcomUser(), layerInfo.layerId, geom, attrs);

					} catch (Exception e) {
						logger.error(e.toString(), e);
					}
				}

			} finally {
				if (br != null)
					try {
						br.close();
					} catch (IOException e) {
					}
				if (jsonFile != null)
					jsonFile.delete();
				if (txtFile != null)
					txtFile.delete();
			}
			logger.debug("GeojsonImportSeervice#addFeature end");
		}

		/**
		 * uuid と属性更新情報を使用して地物を更新する
		 * @param loginDataDto
		 * @param date
		 * @param trackdataid
		 * @param geoJson
		 * @param layerInfo
		 * @param br
		 * @param attrIdList
		 * @param useAttrId
		 * @param uuidUpdatedList
		 * @throws Exception
		 */
		protected void updateFeature(LoginDataDto loginDataDto, Date date, Long trackdataid, JSONObject geoJson, LayerInfo layerInfo, List<UUID> uuidList, List<Map<String,
						Timestamp>> updatedList, BufferedReader br, List<String> attrIdList, Map<String, String> fileAttrIdToTitle, Map<String, byte[]> iconData, Converter converter) throws Exception {

			/*
			// 既存の地物を検索する
			Vector<LayerInfo> layerVec = new Vector<LayerInfo>();
			layerVec.add(layerInfo);
			FeatureResultList featureResultList = FeatureDB.searchFeatureBbox(null, 0, layerVec, null, null, null, 0, 0,
					false, FeatureDB.GEOM_TYPE_GEOM, null, false, null, false, null);

			// 属性の値の Map を作成する
			Map<UUID, Map<String, String>> attrValueMapMap = new HashMap<>();
			for (int i = 0; i < featureResultList.countResult(); i++) {
				FeatureResult featureResult = featureResultList.getResult(i);
				UUID uuid = featureResult.metaInfo.uuid;
				Map<String, String> attrValueMap = new HashMap<>();
				if (uuid != null) {
					attrValueMapMap.put(uuid, attrValueMap);

					// 属性の値を保存
					for (int j = 0; j < featureResult.countAttrResult(); j++) {
						AttrResult attrResult = featureResult.getAttrResult(j);
						attrValueMap.put(attrResult.getAttrId(), attrResult.getAttrValue());
					}
				}
			}
			 */

			// GeoJSON より抽出した地物を追加／変更する
			Timestamp now = Timestamp.from(Instant.now());
			List<Map<String, String>> attrValueMapList = new ArrayList<>();
			String line;
			while ((line = br.readLine()) != null) {

				// tab区切り
				String[] values = line.split("\t", -1);
				Map<String, String> attrValueMap = new HashMap<>();
				for (int i = 0; i < values.length; i++) {
					String attrId;
					String value = values[i];
					if (value.isEmpty())
						value = null;
					// １つめは geometry
					if (i == 0) {
						attrId = "the_geom";
						if ("NULL".equals(value))
							value = null;
						logger.debug("GeojsonImportService#updateFeature geom=" + (value == null ? "(null)" : value.length() > 100 ? value.subSequence(0, 100) + "..." : value));
					}
					else {
						attrId = attrIdList.get(i - 1);

						// 添付ファイルを保存する
						if (isAtatchFile(attrId)) {
							String newName = uploadFile(loginDataDto, layerInfo.layerId, value, iconData.get(value));
							iconData.remove(value);
							value = newName;
						}

						// connis による List型の変換
						else if (converter != null)
							value = converter.getListValueByConnid(attrId, value);
					}
					attrValueMap.put(attrId, value);
				}
				attrValueMapList.add(attrValueMap);
			}

			Map<String, String> defaultAttrValues = new HashMap<>();
			// 災害ID
			defaultAttrValues.put(TrackdataidAttrService.TRACKDATA_ATTR_ID, trackdataid.toString());
			// 編集者
			defaultAttrValues.put(EdituserAttrService.EDITUSER_ATTR_ID, getLoginName(loginDataDto));
			// サイトコード
			defaultAttrValues.put(SitecodeAttrService.SITECODE_ATTR_ID, siteCode);

			// 属性の更新処理
			updateFeatureByUuid(loginDataDto, mapid, layerInfo, uuidList, attrValueMapList, updatedList, defaultAttrValues, now, fileAttrIdToTitle, defaultUpdated);
		}

		/**
		 * 添付ファイルを保存する
		 * 
		 * @param loginDataDto
		 * @param layerId
		 * @param fileName
		 * @param fileData
		 * @return
		 * @throws IOException
		 */
		private String uploadFile(LoginDataDto loginDataDto, String layerId, String fileName, byte[] fileData) throws IOException {

			// ファイルアップロードディレクトリ
			UserInfo userInfo = mapDB.getAuthIdUserInfo(loginDataDto.getEcomUser());
			File fileDir = new File(ContentsFile.getContentsDir(userInfo.userId, layerId));

			// ディレクトリ作成
			fileDir.mkdirs();

			// 拡張子取得
			String fileBaseName = fileName;
			String ext = "";
			int dotIdx = fileName.lastIndexOf('.');
			if (dotIdx > 0) {
				fileBaseName = fileName.substring(0, dotIdx);
				ext = fileName.substring(dotIdx + 1);
			}

			// 重複のないファイル名を取得
			File outFile = FileUploadUtil.getUniqFile(fileDir.getPath() + File.separator, fileBaseName, ext);

			// ファイルの書き込み
			try (OutputStream os = new FileOutputStream(outFile)) {
				os.write(fileData);
			}

			// ファイル名を返す
			return outFile.getName();
		}

		/**
		 * 全レイヤの地物を削除する
		 *
		 * @param userInfo
		 * @param trackData
		 * @throws Exception
		 */
		protected void deleteAllLayerFeatures(GeojsonimportInfo geojsonimportInfo, UserInfo userInfo, TrackData trackData) throws Exception {

			// SIP4D-ZIP
			if (geojsonimportInfo.format != FORMAT_GEOJSON) {
				// 点・線・面の各レイヤについて実行する
				for (String geomType : GEOMETRY_TYPES) {
					String layerId = geojsonimportInfo.getLayerId(geomType);
					if (layerId == null)
						continue;
					LayerInfo layerInfo = mapDB.getLayerInfo(layerId);
					deleteAllFeatures(userInfo, layerInfo, trackData.getEndtime(), false);
				}
			}

			// GeoJSON
			else {
				// 点・線・面の各レイヤについて実行する
				for (int j = 0; j < tablemasterInfos.length; j++) {
					if (tablemasterInfos[j] == null)
						continue;
					LayerInfo layerInfo = mapDB.getLayerInfo(tablemasterInfos[j].getLayerid());
					deleteAllFeatures(userInfo, layerInfo, trackData.getEndtime(), false);
				}
			}
		}

		/**
		 * 特定の地物を全部削除する
		 * 
		 * @param deleteCompletely TODO
		 * @param info
		 * @param trackDataList
		 *
		 * @throws Exception
		 */
		protected void deleteAllFeatures(UserInfo userInfo, LayerInfo layerInfo, Date date, boolean deleteCompletely) throws Exception {

			// 完全削除（時系列管理なし）
			if (deleteCompletely) {
				jdbcManager.updateBySql("DELETE FROM " + layerInfo.layerId).execute();
			}

			else {

				// 既存の全地物を検索
				Vector<LayerInfo> layerVec = new Vector<LayerInfo>();
				layerVec.add(layerInfo);
				FeatureResultList featureResultList = FeatureDB.searchFeatureBbox(null, 0, layerVec, null, null, null, 0, 0,
						false, FeatureDB.GEOM_TYPE_GEOM, null, false, null, false, null);

				// 時刻指定がない場合は現在時刻
				//if (date == null) {
					date = new Date();
				//}

				// FeatureDB の動作に合わせるための補正
				date = new Date(date.getTime() - TimeZone.getDefault().getOffset(date.getTime()));

				// 既存の全地物を削除
				for (int i = 0; i < featureResultList.countResult(); i++) {
					FeatureResult featureResult = featureResultList.getResult(i);
					FeatureDB.deleteFeature(userInfo, featureResult.layerId, featureResult.featureId, null, date);
				}
			}
		}

		/**
		 * HTTP リクエストを送出する
		 *
		 * @param url
		 * @return
		 */
		protected JSONObject sendHttpRequest(LoginDataDto loginDataDto, String url, GeojsonimportInfo geojsonimportInfo, Date date, Long trackdataid) {
			int httpstatus;
			HttpURLConnection urlcon = null;
			JSONObject result = new JSONObject();
			try {
				// SSRF対策: 接続前にURIスキーム(http/https)を検証する
				URL urlobj = UrlSchemeValidator.toHttpUrl(url);
				Map<String, String> requestHeaders = new HashMap<String, String>();

				// BASIC 認証
				String basicAuth = Config.getString(geojsonimportInfo.getLocalgovinfoid() + ".GEOJSON_IMPORT_BASICAUTH");
				if (basicAuth == null)
					basicAuth = Config.getString("GEOJSON_IMPORT_BASICAUTH");
				if (basicAuth != null && !basicAuth.isEmpty()) {
					for (String userPassUrls : basicAuth.split(",")) {
						String[] userPassUrl = userPassUrls.split("@");
						if (url.startsWith(userPassUrl[1])) {
							String auth = Base64.getEncoder().encodeToString((userPassUrl[0]).getBytes(StandardCharsets.UTF_8));
							requestHeaders.put("Authorization", "Basic " + auth);
							break;
						}
					}
				}

				// SSRF対策: 接続先ホストの検証、リダイレクトの追従は HttpUtil.openFollowing で行う
				urlcon = HttpUtil.openFollowing(urlobj, "GET", requestHeaders, null, false,
						HttpUtil.DEFAULT_CONNECT_TIMEOUT, HttpUtil.DEFAULT_READ_TIMEOUT);
				urlcon.setDefaultUseCaches(false);
				httpstatus = urlcon.getResponseCode();
				StringBuilder sb = new StringBuilder();
				String line;
				if (httpstatus == HttpURLConnection.HTTP_OK) {
					String lastModified = urlcon.getHeaderField("Last-Modified");
					result.put("connectOK", true);

					// SIP4D-ZIP
					if (geojsonimportInfo.format == FORMAT_SIP4DZIP) {
						processSip4dZipOrMap(loginDataDto, urlcon.getInputStream(), geojsonimportInfo, date, trackdataid, url);
					}

					// GeoJSON
					else {
						BufferedReader br = new BufferedReader(new InputStreamReader(urlcon.getInputStream(), "UTF-8"));
						while ((line = br.readLine()) != null)
							sb.append(line);
						String jsonStr = sb.toString();
						JSONObject jsonObj = new JSONObject(jsonStr);
						result.put("success", true);
						result.put("response", jsonObj);
						result.put("lastModified", lastModified);
					}
				}
				else {
					InputStream is = urlcon.getErrorStream();
					if (is != null) {
						BufferedReader br = new BufferedReader(new InputStreamReader(urlcon.getInputStream(), "UTF-8"));
						while ((line = br.readLine()) != null)
							sb.append(line);
					}
					result.put("success", false);
					result.put("error", sb.toString());
				}
			} catch (Exception e) {
				try {
					result.put("success", false);
					result.put("error", e.toString());
					logger.error("geojson import error (HTTP)", e);
				} catch (JSONException e1) {
				}
			} finally {
			}
			return result;
		}

		/**
		 * FTP リクエストを送出する
		 *
		 * @param url
		 * @return
		 */
		protected JSONObject sendFtpRequest(LoginDataDto loginDataDto, String url, GeojsonimportInfo geojsonimportInfo, Date date, Long trackdataid) {
			JSONObject result = new JSONObject();
			try {

				// URL 解析
				// SSRF対策: 接続前にURIスキーム(ftp/ftps)を検証する
				UrlSchemeValidator.checkScheme(url, UrlSchemeValidator.FTP_SCHEMES);
				URL urlObj = new URL(url.replaceAll("^ftps:", "ftp:"));
				String ftpHost = urlObj.getHost();
				int ftpPort = urlObj.getPort();
				String file = urlObj.getPath().substring(1);

				// 最初 FTPS で接続し、失敗したら再度 FTP で接続する
				FTPClient ftp;
				if ((ftp = connectFtps(ftpHost, ftpPort)) == null)
					ftp = connectFtp(ftpHost, ftpPort);

				// ログイン
				if (!ftp.login(geojsonimportInfo.ftpuser, geojsonimportInfo.ftppassword)) {
					GeojsonImportException e = new GeojsonImportException(lang.__("FTP login failed."));
					e.loginError = true;
					throw e;
				}

				// passive/active モードセット
				boolean passiveMode = Boolean.parseBoolean(Config.getString("GEOJSONIMPORT_FTP_PASSIVEMODE", "true"));
				if (passiveMode)
					ftp.enterLocalPassiveMode();
				else
					ftp.enterLocalActiveMode();

				ftp.setFileType(FTP.BINARY_FILE_TYPE);

				// フィアルの更新時刻を取得
				String lastModified = ftp.getModificationTime(file);
				if (lastModified == null) {
					throw new GeojsonImportException(lang.__("Failed to get file."));
				}
				result.put("connectOK", true);

				// SIP4D-ZIP
				if (geojsonimportInfo.format == FORMAT_SIP4DZIP) {
					processSip4dZipOrMap(loginDataDto, ftp.retrieveFileStream(file), geojsonimportInfo, date, trackdataid, url);
				}

				// GeoJSON
				else {
					BufferedReader reader = new BufferedReader(new InputStreamReader(ftp.retrieveFileStream(file), "UTF-8"));
					StringBuilder sb = new StringBuilder();
					String line;
					while ((line = reader.readLine()) != null)
						sb.append(line);
					String jsonStr = sb.toString();
					JSONObject jsonObj = new JSONObject(jsonStr);
					result.put("response", jsonObj);
					reader.close();
				}

				result.put("success", true);
				result.put("lastModified", lastModified);

			} catch (Exception e) {
				try {
					result.put("success", false);
					if (e instanceof GeojsonImportException) {
						result.put("error", e.getMessage());
						result.put("loginError", ((GeojsonImportException) e).loginError);
					}
					else {
						result.put("error", e.toString());
					}
					logger.error("geojson import error", e);
				} catch (JSONException e1) {
				}
			}
			return result;
		}

		/**
		 * FTP で接続する
		 * 
		 * @param ftpHost
		 * @param ftpPort
		 * @return
		 * @throws SocketException
		 * @throws IOException
		 * @throws Sip4dUploadException
		 */
		protected FTPClient connectFtp(String ftpHost, int ftpPort) throws SocketException, IOException, GeojsonImportException {
			// SSRF対策: 接続前に接続先ホストを検証する
			OutboundHostValidator.checkHost(ftpHost);
			FTPClient ftp = new FTPClient();
			ftp.setRemoteVerificationEnabled(true); // データ接続の接続元IPを検証する(既定値と同じ)
			ftp.setConnectTimeout(60000);
			ftp.connect(ftpHost, ftpPort < 0 ? 21 : ftpPort);
			if (!FTPReply.isPositiveCompletion(ftp.getReplyCode())) {
				ftp.disconnect();
				throw new GeojsonImportException(lang.__("FTP connection failed."));
			}
			ftp.setDataTimeout(60000);
			return ftp;
		}

		/**
		 * FTPS で接続する
		 * 
		 * @param ftpHost
		 * @param ftpPort
		 * @return
		 * @throws SocketException
		 * @throws IOException
		 * @throws Sip4dUploadException
		 */
		private FTPClient connectFtps(String ftpHost, int ftpPort) throws SocketException, IOException, GeojsonImportException {
			// SSRF対策: 接続前に接続先ホストを検証する
			OutboundHostValidator.checkHost(ftpHost);
			FTPSClient ftps = new FTPSClient("TLS", false);
			ftps.setRemoteVerificationEnabled(true); // データ接続の接続元IPを検証する(既定値と同じ)
			ftps.setConnectTimeout(60000);
			try {
				ftps.connect(ftpHost, ftpPort < 0 ? 21 : ftpPort);
			} catch (SSLException e) {
				return null;
			}

			if (!FTPReply.isPositiveCompletion(ftps.getReplyCode())) {
				ftps.disconnect();
				throw new GeojsonImportException(lang.__("FTP connection failed."));
			}
			ftps.setDataTimeout(60000);
			ftps.execPBSZ(0);
			ftps.execPROT("P");
			return ftps;
		}

		/**
		 * SFTP リクエストを送出する
		 *
		 * @param url
		 * @return
		 */
		protected JSONObject sendSftpRequest(LoginDataDto loginDataDto, String url, GeojsonimportInfo geojsonimportInfo, Date date, Long trackdataid) {
			JSONObject result = new JSONObject();
			try {

				// URL 解析
				// SSRF対策: 接続前にURIスキーム(sftp)を検証する
				UrlSchemeValidator.checkScheme(url, UrlSchemeValidator.SFTP_SCHEMES);
				URL urlObj = new URL(url.replaceAll("^sftp:", "ftp:"));
				String sftpHost = urlObj.getHost();
				int sftpPort = urlObj.getPort();
				if (sftpPort < 0)
					sftpPort = 22;
				String file = urlObj.getPath().substring(1);
				JSch jsch = new JSch();

				// 公開鍵認証（プライベートキーファイルを指定）
				String privateKeyFile = Config.getString(geojsonimportInfo.getLocalgovinfoid() + ".GEOJSON_IMPORT_PRIVATEKEYFILE");
				if (privateKeyFile == null) {
					privateKeyFile = Config.getString("GEOJSON_IMPORT_PRIVATEKEYFILE");
					if (privateKeyFile == null) {
						throw new GeojsonImportException(lang.__("SFTP private key file has not been set."));
					}
				}
				jsch.addIdentity(privateKeyFile);
				String[] userPass = getFtpUserPassword(geojsonimportInfo.getLocalgovinfoid(), url, "GEOJSON_IMPORT_SFTPUSER");
				if (userPass == null) {
					throw new GeojsonImportException(lang.__("Unable to get SFTP user"));
				}
				// SSRF対策: 接続前に接続先ホストを検証する
				OutboundHostValidator.checkHost(sftpHost);
				Session session = jsch.getSession(userPass[0], sftpHost, sftpPort);

				// known_hosts のチェックをスキップ
				session.setConfig("StrictHostKeyChecking", "no");

				// SSH 接続
				session.connect();
				session.setTimeout(60000);
				ChannelSftp channel = (ChannelSftp) session.openChannel("sftp");
				channel.connect();

				// フィアルの更新時刻を取得
				SftpATTRS attr = channel.stat(file);
				String lastModified = attr.getMtimeString();

				if (lastModified == null) {
					throw new GeojsonImportException(lang.__("Failed to get file."));
				}
				result.put("connectOK", true);

				InputStream is = channel.get(file);

				// SIP4D-ZIP
				if (geojsonimportInfo.format == FORMAT_SIP4DZIP) {
					processSip4dZipOrMap(loginDataDto, is, geojsonimportInfo, date, trackdataid, url);
				}

				// GeoJSON
				else {
					BufferedReader reader = new BufferedReader(new InputStreamReader(is, "UTF-8"));
					StringBuilder sb = new StringBuilder();
					String line;
					while ((line = reader.readLine()) != null)
						sb.append(line);
					String jsonStr = sb.toString();
					JSONObject jsonObj = new JSONObject(jsonStr);
					result.put("response", jsonObj);
					reader.close();
				}

				result.put("success", true);
				result.put("lastModified", lastModified);

			} catch (Exception e) {
				try {
					result.put("success", false);
					if (e instanceof GeojsonImportException)
						result.put("error", e.getMessage());
					else
						result.put("error", e.toString());
					logger.error("geojson import error", e);
				} catch (JSONException e1) {
				}
			}
			return result;
		}

		/**
		 * SIP4D-ZIP/SIP4D-ZIP-MAP の処理
		 *
		 * @param loginDataDto
		 * @param is
		 * @param info
		 * @param date
		 * @param trackdataid
		 * @param url
		 * @throws GeojsonImportException
		 */
		private File geotiffFile = null;
		private String geotiffFileName = null;

		protected void processSip4dZipOrMap(LoginDataDto loginDataDto, InputStream is, GeojsonimportInfo geojsonimportInfo, Date date, Long trackdataid, String url) throws GeojsonImportException {
			logger.debug("task.processSip4dZip processSip4dZipOrMap: start");

			// SIP4D-MAP
			if (sip4dmap)
				sip4dMapImportService.processSip4dMap(loginDataDto, is, geojsonimportInfo, date, trackdataid, url);

			// SIP4D-ZIP
			else
				processSip4dZip(loginDataDto, is, geojsonimportInfo, date, trackdataid, url);

		}

		/**
		 * SIP4D-ZIP の処理
		 *
		 * @param loginDataDto
		 * @param is
		 * @param info
		 * @param date
		 * @param trackdataid
		 * @param url
		 * @throws GeojsonImportException
		 */
		public void processSip4dZip(LoginDataDto loginDataDto, InputStream is, GeojsonimportInfo geojsonimportInfo, Date date, Long trackdataid, String url) throws GeojsonImportException {
			processSip4dZip(loginDataDto, is, geojsonimportInfo, date, trackdataid, url, false /* askGemini */);
		}

		/**
		 * SIP4D-ZIP の処理
		 *
		 * @param loginDataDto
		 * @param is
		 * @param info
		 * @param date
		 * @param trackdataid
		 * @param url
		 * @param askGemini trueの場合、Geminiに質問する
		 * @throws GeojsonImportException
		 */
		public void processSip4dZip(LoginDataDto loginDataDto, InputStream is, GeojsonimportInfo geojsonimportInfo, Date date, Long trackdataid, String url, boolean askGemini) throws GeojsonImportException {
			try {
				logger.debug("task.processSip4dZip start: trackdataid=" + trackdataid);
				String zipFileName = url.replaceAll(".*/", "").replaceAll("\\..*$", "");
				Map<String, JSONObject[]> fileMap = new HashMap<String, JSONObject[]>();
				Map<String, byte[]> iconData = new HashMap<String, byte[]>();
				JSONObject metaJson = null;

				// UUID を使用するマージまたはレイヤを指定したインポート
				boolean isExistingLayer = useUUID && !allowModifyLayer ||
						// SIP4D-ZIP-MAP は除外
						geojsonimportInfo.mapid != null && geojsonimportInfo.geojsonimportinfoid == null;

				// サイトコードが指定されていない場合は自サイトのサイトコードを設定する
				if (StringUtils.isEmpty(siteCode)) {
					LocalgovInfo localgovInfo = loginDataDto.getLocalgovInfo();
					if (localgovInfo == null)
						localgovInfo = localgovInfoService.findById(loginDataDto.getLocalgovinfoid());
					siteCode = localgovInfo.sitecode;
				}

				// mapid が保存されている場合
				if (geojsonimportInfo.mapid != null)
					mapid = geojsonimportInfo.mapid;
				else if (mapid == null) {
					// 専用マップID を取得
					MapmasterInfo mapmasterInfo = mapmasterInfoService.findByLocalgovInfoId(geojsonimportInfo.getLocalgovinfoid());
					mapid = mapmasterInfo.sip4dimportmapid;
					if (mapid == null) {
						String mapidStr = Config.getString("SIP4D_IMPORT_MAP_ID");
						// マップIDが指定されていない場合はマスタマップを使用
						if (mapidStr == null || mapidStr.isEmpty()) {
							List<MapmasterInfo> mapmasterInfoList = mapmasterInfoService.findByLocalgovinfoid(geojsonimportInfo.getLocalgovinfoid());
							mapid = mapmasterInfoList.get(0).getMapid();
						}
						else
							mapid = Long.valueOf(mapidStr);
					}
				}
				MapInfo mapInfo = mapDB.getMapInfo(mapid);
				Set<String> geomTypes = new HashSet<String>();
				for (String type : GEOMETRY_TYPES)
					geomTypes.add(type);

				// レイヤ名またはグループ名
				String resourceName = geojsonimportInfo.getResourcename();
				if (resourceName == null || resourceName.isEmpty())
					resourceName = zipFileName;

				// ZIP を展開する
				ZipInputStream zis = new ZipInputStream(is);
				ZipEntry entry;
				while ((entry = zis.getNextEntry()) != null) {
					String fileName = entry.getName();
					String layerName = null;

					// データをメモリ上に読み込む（GeoTIFFファイル以外）
					byte[] buf = null;
					if (!raster || !fileName.endsWith(".tif")) {
						int size = (int)entry.getSize();
						if (size == -1) { // サイズが不明な場合の対応
							System.out.println("unknown size: " + entry.getName());
							buf = IOUtils.toByteArray(zis);
						}
						else {
							buf = new byte[(int)entry.getSize()];
							for (int offset = 0; offset < size; ) {
								offset += zis.read(buf, offset, size - offset);
							}
						}
					}

					// GeoTIFFファイルはサイズが大きい場合があるのでメモリ上には読み込まない
					else {
						// メタデータが読込み済みの場合は GeoTIFFレイヤ作成に進む
						if (metaJson != null) {
							makeGeotiffLayer(geojsonimportInfo, metaJson, zis, entry.getSize(), entry.getName());
						}
						// それ以外の場合は、一旦テンポラリファイルに保存する
						else {
							geotiffFile = File.createTempFile("SIP4DIMG", ".tif");
							geotiffFileName = entry.getName();
							byte[] buffer = new byte[10240];
							try (OutputStream os = new FileOutputStream(geotiffFile)) {
								int len;
								while ((len = zis.read(buffer)) > 0)
									os.write(buffer, 0, len);
							}
						}
						continue;
					}

					// GoeJSON ファイル
					if (fileName.endsWith(".geojson")) {
						JSONObject geoJson = new JSONObject(new String(buf, "UTF-8"));
						layerName = fileName.replaceAll("\\.geojson$", "");
						if (!fileMap.containsKey(layerName)) {
							fileMap.put(layerName, new JSONObject[3]);
						}
						fileMap.get(layerName)[F_GEOJSON] = geoJson;
					}

					// カラム対応表
					else if (fileName.endsWith("_columns.json")) {
						JSONObject columnsJson = new JSONObject(new String(buf, "UTF-8"));
						layerName = fileName.replaceAll("_columns\\.json$", "");
						if (!fileMap.containsKey(layerName)) {
							fileMap.put(layerName, new JSONObject[3]);
						}
						fileMap.get(layerName)[F_COLUMNS] = columnsJson;
					}

					// スタイル情報一覧
					else if (fileName.endsWith("_style.json")) {
						JSONObject styleJson = new JSONObject(new String(buf, "UTF-8"));
						layerName = fileName.replaceAll("_style\\.json$", "");
						if (!fileMap.containsKey(layerName)) {
							fileMap.put(layerName, new JSONObject[3]);
						}
						fileMap.get(layerName)[F_STYLE] = styleJson;
					}

					// メタデータ
					else if (fileName.equals(raster ? "sip4d_image_meta.json" : "sip4d_zip_meta.json")) {
						this.metaJson = metaJson = new JSONObject(new String(buf, "UTF-8"));
						geojsonimportInfo.setFoldername(metaJson.getJSONObject("author").optString("name"));

						// GeoTIFF ファイルが読込み済みの場合は GeoTIFFレイヤ作成に進む
						if (geotiffFile != null)
							makeGeotiffLayer(geojsonimportInfo, metaJson, new FileInputStream(geotiffFile), geotiffFile.length(), geotiffFileName);
					}

					// その他（アイコンファイル）
					else {
						iconData.put(fileName, buf);
					}
				}

				// ラスター版 SIP4D
				if (raster)
					return;

				// レイヤ名
				String layerName = resourceName;
				if (metaJson != null) {
					layerName = metaJson.optString("title");
					logger.debug("GeojsonImportService#processSip4dZip title=" + layerName);
					if (date != null) {
						DateFormat format = new SimpleDateFormat("yyyy/MM/dd HH:mm");
						layerName += '(' + format.format(date) + ')';
					}
				}
				sip4dLayerName = layerName;

				// 既存のレイヤと区別するために、レイヤ名に【追加】を付与する（SIP4D-ZIP-MAP の場合と Kafka の場合は除外）
				if (geojsonimportInfo.geojsonimportinfoid == null && !layerPublish)
					layerName = lang.__("【追加】") + layerName;

				Set<String> geomTypeSet = new HashSet<String>();
				// 生成済みのレイヤのジオメトリ型を集める
				for (String geomType : GEOMETRY_TYPES) {
					if (geojsonimportInfo.getLayerId(geomType) != null)
						geomTypeSet.add(geomType);
				}
				// SIP4D-ZIP 内のレイヤのジオメトリ型を追加する
				for (String geomtype : fileMap.keySet()) {
					JSONArray features = fileMap.get(geomtype)[F_GEOJSON].getJSONArray("features");
					if (features.length() > 0) {
						String geomType = features.getJSONObject(0).getJSONObject("geometry").optString("type").toUpperCase();
						if (geomType != null)
							geomTypeSet.add(geomType.toUpperCase());
					}
				}
				// 複数のジオメトリ型がある場合はマルチレイヤとする
				boolean multilayer = geomTypeSet.size() > 1;

				// レイヤが複数の場合はグループを作成
				String groupLayerId = null;
				if (!isExistingLayer && multilayer) {
					groupLayerId = geojsonimportInfo.getGrouplayerid();
					LayerInfo layerInfo = null;
					if (groupLayerId != null)
						layerInfo = mapDB.getLayerInfo(groupLayerId);
					if (layerInfo == null) {
						layerInfo = new LayerInfo();
						groupLayerId = mapDB.createFeatureTableName(LayerInfo.getLayerPrefix(mapid, LayerInfo.TYPE_LOCAL_GROUP));
						layerInfo.layerId = groupLayerId;
						layerInfo.type = LayerInfo.TYPE_LOCAL_GROUP;
						layerInfo.name = layerName;
						layerInfo.ownerMapId = mapid;
						mapDB.insertLayerInfo(layerInfo);
						// 地図情報に追加
						MapLayerInfo mapLayerInfo = new MapLayerInfo(groupLayerId, layerInfo.name, layerInfo.type, null, 0, 0, null);
						mapLayerInfo.visible = true;
						mapLayerInfo.opacity = 1.0f;
						mapLayerInfo.closed = true;
						mapDB.insertMapLayerInfo(mapInfo, mapLayerInfo);
						mapDB.updateMapInfoModified(mapInfo, new Timestamp(System.currentTimeMillis()));
						// GeoJSON取込設定に レイヤを登録
						geojsonimportInfo.setGrouplayerid(groupLayerId);
					}
				}

				boolean featureFound = false;
				for (Entry<String, JSONObject[]> ent : fileMap.entrySet()) {
					JSONObject geoJson = ent.getValue()[F_GEOJSON];
					JSONObject columnsJson = ent.getValue()[F_COLUMNS];
					JSONObject styleJson = ent.getValue()[F_STYLE];
					if (geoJson == null || columnsJson == null)
						throw new GeojsonImportException(lang.__("Not enough ZIP files."));

					JSONArray features = ent.getValue()[F_GEOJSON].getJSONArray("features");
					if (features.length() == 0)
						continue;
					featureFound = true;

					// columns.json に uuid がある場合はマージ扱いとする
					if (!isExistingLayer) {
						useUUID = false;
						JSONArray columnArray = columnsJson.getJSONArray("columns");
						for (int i = 0; i < columnArray.length(); i++) {
							JSONObject column = columnArray.getJSONObject(i);
							String name = column.optString("name");
							if ("uuid".equals(name)) {
								useUUID = true;
								defaultUpdated = new Timestamp(date.getTime());
								break;
							}
						}
					}

					// レイヤID 取得
					String geomType = features.getJSONObject(0).getJSONObject("geometry").optString("type") .toUpperCase();
					String layerId = geojsonimportInfo.getLayerId(geomType);
					logger.debug("GeojsonImportService#processSip4dZip geomType=" + geomType + " layerId=" + layerId);
					LayerInfo layerInfo = null;
					MapLayerInfo mapLayerInfo = null;
					if (layerId != null) {
						layerInfo = mapDB.getLayerInfo(layerId);
						mapLayerInfo = mapDB.getMapLayerInfo(mapInfo.mapId, layerId);
					}
					geomTypes.remove(geomType);

					// レイヤ名
					if (multilayer)
						layerName = ent.getKey();

					// レイヤがない場合は新規作成
					if (layerInfo == null || mapLayerInfo == null) {
						if (isExistingLayer)
							throw new GeojsonImportException(lang.__("the layer not exists"));
						layerInfo = new LayerInfo();
						layerId = mapDB.createFeatureTableName(LayerInfo.getLayerPrefix(mapid, LayerInfo.GROUPTYPE_LOCAL));
						layerInfo.layerId = layerId;
						layerInfo.type = LayerInfo.TYPE_LOCAL;
						layerInfo.name = layerName;
						layerInfo.timeSeriesType = TimeSeriesType.HISTORY;
						layerInfo.ownerMapId = mapid;
						layerInfo.status = LayerInfo.STATUS_DEFAULT;
						layerInfo.uuidEnabled = useUUID;
						if (useUUID)
							layerInfo.attrUpdatedType = LayerInfo.ATTRUPDATED_ENABLED;
						mapDB.insertLayerInfo(layerInfo);
						mapDB.createGeometryTable(layerInfo, geomType);
						// GeoServer に登録
						mapDB.createGeoServerFeature(layerId);
						// グループ管理権限追加
						LayerGroupInfo.insert(mapInfo.communityId, mapInfo.groupId, layerId, LayerGroupInfo.SHARE_ALL);
						// 時系列化
						mapDB.setTimeSeriesType(layerInfo);
						layerInfo = mapDB.getLayerInfo(layerId);

						// _uuid カラムを追加
						if (layerInfo.uuidEnabled)
							mapDB.insertAttrColumn(layerId, "_uuid", "UUID");

						// edit_userカラムの追加
						trackdataidAttrService.alterTableAddTrackdataidColumnIfNotExists(layerId);
						edituserAttrService.alterTableAddEdituserColumnIfNotExists(layerId);
						sitecodeAttrService.alterTableAddSitecodeColumnIfNotExists(layerId);
						// 属性ID 親ID（st_parentfid） が未追加なら追加する
						parentfidAttrService.alterTableAddParendfidColumnIfNotExists(layerId);
						mapDB.updateLayerInfo(layerInfo);
						layerInfo = mapDB.getLayerInfo(layerId);

						// インターネットに公開
						if (layerPublish)
							LayerGroupInfo.insert(mapInfo.communityId, LayerGroupInfo.TARGET_INTERNET, layerId,LayerGroupInfo.SHARE_READ);

						// 地図情報に追加
						mapLayerInfo = new MapLayerInfo(layerId, layerInfo.name, layerInfo.type, null, 0, 0, null);
						mapLayerInfo.visible = true;
						mapLayerInfo.opacity = 1.0f;
						mapLayerInfo.closed = true;
						mapLayerInfo.parent = multilayer ? groupLayerId : null;
						mapDB.insertMapLayerInfo(mapInfo, mapLayerInfo);
						mapDB.updateMapInfoModified(mapInfo, new Timestamp(System.currentTimeMillis()));
						mapDB.updateLayerInfo(layerInfo);

						// 地図をインターネットに公開する
						if (layerPublish)
							MapGroupInfo.insert(mapInfo.communityId, MapGroupInfo.TARGET_INTERNET, mapInfo.mapId,MapGroupInfo.TYPE_OPEN);

						// GeoJSON取込設定に レイヤを登録
						geojsonimportInfo.setLayerId(geomType, layerId);

						// ※スタイル情報がない場合もあるためデフォルトスタイルを設定しておく
						// 共通SLDにデフォルトSLDを設定
						//File sldFile = SLDFile.getCommunitySldFile(mapInfo.communityId, layerId);
						File sldFile = new File(SLDFile.getCommunitySldPath(mapInfo.communityId, layerId, null/*String styleId*/));
						//File defaultSldFile = SLDFile.getDefaultSldFile(geomType);
						File defaultSldFile = new File(SLDFile.getDefaultSldPath(geomType));
						FileUtils.copyFile(defaultSldFile, sldFile);
					}

					// グループが変更された場合
					else if (!isExistingLayer && groupLayerId != null && mapLayerInfo.parent != groupLayerId) {
						layerInfo.name = layerName;
						mapDB.updateLayerInfo(layerInfo);
						mapLayerInfo.parent = groupLayerId;
						mapLayerInfo.layerName = layerName;
						mapDB.updateMapLayerInfo(mapInfo, mapLayerInfo);
						mapDB.updateMapInfoModified(mapInfo, new Timestamp(System.currentTimeMillis()));
					}

					// レイヤ名が変更された場合
					else if (!isExistingLayer && !layerName.equals(layerInfo.name)) {
						layerInfo.name = layerName;
						mapDB.updateLayerInfo(layerInfo);
						mapLayerInfo.layerName = layerName;
						mapLayerInfo.parent = multilayer ? groupLayerId : null;
						mapDB.updateMapLayerInfo(mapInfo, mapLayerInfo);
						mapDB.updateMapInfoModified(mapInfo, new Timestamp(System.currentTimeMillis()));
					}

					// conid 変換器を取得する
					ConnidService.Converter converter = null;
					if (!isExistingLayer && metaJson != null && metaJson.has("code")) {
						converter = connidService.getConverter(metaJson.getString("code"), columnsJson);
					}

					// 属性を更新
					Map<String, String> attrNameToId = new HashMap<String, String>();
					Map<String, String> attrNameToType = new HashMap<String, String>();
					Map<String, String> attrNameToUpdateName = new HashMap<String, String>();
					Map<String, String> fileAttrIdToTitle = new HashMap<String, String>();
					List<String> attrIdList = new ArrayList<>();
					if (true) {
						Map<String, AttrInfo> attrIdMap = new HashMap<String, AttrInfo>();
						Map<String, AttrInfo> attrNameMap = new HashMap<String, AttrInfo>();

						// 既存の属性の一覧を取得する
						int nextAttrId = 0;
						for (AttrInfo attrInfo : layerInfo.getAttrIterable()) {
							//if (attrInfo.attrId.equals("trackdataid") || attrInfo.attrId.equals("st_edituser"))
							//	continue;
							attrIdMap.put(attrInfo.attrId, attrInfo);
							attrNameMap.put(attrInfo.name, attrInfo);

							// attrId の最大値 + 1 を求める
							if (attrInfo.attrId.matches("^attr[0-9]+$")) {
								int id = Integer.parseInt(attrInfo.attrId.replaceAll("^attr", ""));
								if (id >= nextAttrId)
									nextAttrId = id + 1;
							}
						}
						JSONArray columnArray = columnsJson.getJSONArray("columns");

						// 全属性のセット
						Set<String> allColumns = new HashSet<>();
						for (int i = 0; i < columnArray.length(); i++) {
							JSONObject column = columnArray.getJSONObject(i);
							String name = column.optString("name");
							if ("uuid".equals(name))
								continue;
							allColumns.add(name);
						}
						allColumns.add("geometry");

						// 属性の追加・更新
						for (int i = 0; i < columnArray.length(); i++) {
							JSONObject column = columnArray.getJSONObject(i);
							// GeoJSON の属性名
							String name = column.optString("name");
							String connid = column.optString("connid", null);

							// 属性の更新日時
							if (useUUID) {
								// uuid カラムｊを除外
								if (name.equals("uuid"))
									continue;
								// xxx_updated カラムを除外
								else if (name.endsWith("_update")) {
									String baseName = name.replaceAll("_update$", "");
									// xxx という属性がない場合は xxx_update を属性名と見なす
									if (allColumns.contains(baseName) || isAtatchFile(baseName)) {
										attrNameToUpdateName.put(baseName, name);
										continue;
									}
								}
							}

							// 日本語名（ｅコミマップの属性名）
							String jname = name;
							if (column.has("jname"))
								jname = column.optString("jname");

							// 対応するｅコミマップの属性を求める
							AttrInfo attrInfo = null;
							String attrId = null;
							// conid がある場合は connid を attrId とする
							if (connid != null)
								attrId = connid;
							// それ以外は name を attrId とする
							else {
								attrId = name;
								// 自動で追加されるカラム名と重複する場合は attrId に連番を付与する
								if (RESERVED_ATTRID.contains(attrId)) {
									for (int n = 2; ; n++) {
										attrId = name + n;
										if (!allColumns.contains(attrId))
											break;
									}
								}
							}
							attrInfo = attrIdMap.get(attrId);

							// データ型
							int dataType = AttrInfo.DATATYPE_TEXT;
							String dataExp = "";
							if (column.has("type")) {
								switch (column.optString("type")) {
								case "String":
									break;
								case "Integer":
									dataType = AttrInfo.DATATYPE_INTEGER;
									break;
								case "Double":
									dataType = AttrInfo.DATATYPE_FLOAT;
									break;
								case "List":
									JSONArray valueList = column.getJSONArray("value_list");
									if (converter != null)
										valueList = converter.getValueList(column);
									dataType = AttrInfo.DATATYPE_SELECT;
									StringBuilder sb = new StringBuilder(valueList.optString(0));
									for (int j = 1; j < valueList.length(); j++)
										sb.append(",").append(valueList.optString(j));
									dataExp = sb.toString();
									break;
								case "Datetime":
									dataType = AttrInfo.DATATYPE_DATETIME;
									break;
								}

								attrNameToType.put(name, column.optString("type"));
							}

							// ファイル追加
							if (isAtatchFile(name)) {
								attrInfo = new AttrInfo(name, jname, AttrInfo.STATUS_DEFAULT, 20, 0, dataType, null, true);
								fileAttrIdToTitle.put(name, jname);
							}
							// _pub（公開フラグ）
							else if (isPubFlag(name)) {
								if (StringUtils.isEmpty(layerInfo.getPubView()))
									continue;
								attrInfo = new AttrInfo(name, jname, AttrInfo.STATUS_DEFAULT, 20, 0, dataType, dataExp, true);
								attrInfo.attrId = name;
							}
							// time_to
							else if ("time_to".equals(name)) {
								attrInfo = new AttrInfo(name, jname, AttrInfo.STATUS_DEFAULT, 20, 0, dataType, null, true);
							}
							// 既存レイヤの場合は更新/追加しない
							else if (isExistingLayer) {
								if (attrInfo == null) {
									logger.debug("GeojsonImportService#processSip4dZip attrInfo==null: name=" + name);
									continue;
								}
							}
							// 更新
							else if (attrInfo != null) {
								attrIdMap.remove(attrInfo.attrId);
								if (!(jname == null ? "" : jname).equals(attrInfo.name == null ? "" : attrInfo.name)) {
									attrInfo.name = jname;
									attrInfo.dataType = dataType;
									attrInfo.dataExp = dataExp;
									mapDB.updateAttrInfo(layerInfo, attrInfo);
								}
							}
							// 追加
							else {
								//String attrId = "attr" + nextAttrId++;
								attrInfo = new AttrInfo(attrId, jname, AttrInfo.STATUS_DEFAULT, 20, 0, dataType, dataExp, true);
								mapDB.insertAttrInfo(layerInfo, attrInfo);
								layerInfo = mapDB.getLayerInfo(layerId);
								mapDB.insertAttrColumn(layerId, attrId, "text");
							}
							attrNameToId.put(name, attrInfo.attrId);
							attrIdList.add(attrInfo.attrId);
						}
						// 削除
//						for (AttrInfo attrInfo : attrIdMap.values()) {
//							mapDB.deleteAttrInfo(layerInfo, attrInfo.attrId);
//							mapDB.dropAttrColumn(layerInfo.layerId, attrInfo.attrId);
//						}
						mapDB.updateGeoServerFeature(layerInfo);
					}

					// スタイルを更新
					//if (true) {
					// SIP4D-ZIP だとスタイル情報がオプションになった
					if (styleJson != null) {
						// ディレクトリ作成
						File sldFile = new File(SLDFile.getCommunitySldPath(mapInfo.communityId, layerId, null/*String styleId*/));
						sldFile.getParentFile().mkdirs();
						try (Writer sldWriter = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(sldFile), "UTF-8")) {
							private int level = -1;
							private boolean newline = true;

							// インデンテーション
							public void write(String str) throws IOException {
								int next;
								for (int i = 0; i < str.length(); i = next) {
									if (str.charAt(i) == '<' && str.charAt(i + 1) == '/')
										level--;
									if (newline && level > 0)
										super.write("                                                                ".substring(0, level * 2));
									next = str.indexOf("<", i + 1);
									if (next < 0)
										next = str.length();
									if (str.charAt(i) == '<' && str.charAt(i + 1) != '/')
										level++;
									int end = str.indexOf(">", i + 1);
									if (end >= 0 && str.charAt(end - 1) == '/')
										level--;
									super.write(str, i, next - i);
									newline = str.charAt(next - 1) == '\n';
								}
							}
						}) {
							sldWriter.write("""
									<?xml version="1.0" encoding="UTF-8"?>
									<StyledLayerDescriptor xmlns="http://www.opengis.net/sld" xmlns:ogc="http://www.opengis.net/ogc" xmlns:gml="http://www.opengis.net/gml" version="1.0.0">
									<NamedLayer>
									<UserStyle>
									<Title>SIP4D SLD</Title>
									<FeatureTypeStyle>
									<Name>""");
							sldWriter.write(layerInfo.name);
							sldWriter.write("</Name>\n");

							// "point", "line", "polygon"
							String type = styleJson.optString("type");

							// 最小値
							Object minvalue = null;
							String comparisonType = "String";
							if (styleJson.has("minvalue")) {
								minvalue = styleJson.get("minvalue");
								comparisonType = "Double";
							}

							// 凡例の対象属性名
							String column = null;
							if (styleJson.has("column")) {
								column = styleJson.optString("column");
								// 比較で使用するデータ型
								String attrType = attrNameToType.get(column);
								if (attrType != null) {
									switch (attrType) {
									case "Integer":
										comparisonType = "Integer";
										break;
									case "Double":
										comparisonType = "Double";
										break;
									case "List":
										break;
									default:
										comparisonType = "String";
										break;
									}
								}
							}

							// Filter 内の比較で使用するデータ型
							String function = "";
							String functionEnd = "";
							switch (comparisonType) {
							case "Double":
								function = "<ogc:Function name=\"parseDouble\">\n";
								functionEnd = "</ogc:Function>\n";
								break;
							case "Integer":
								function = "<ogc:Function name=\"parseInt\">\n";
								functionEnd = "</ogc:Function>\n";
								break;
							}

							JSONArray classes = styleJson.getJSONArray("classes");
							for (int i = 0; i < classes.length(); i++) {
								JSONObject rule = classes.getJSONObject(i);

								// "value" を connid を使用して変換する
								String value = null;
								if (rule.has("value")) {
									value = rule.optString("value");
									if (converter != null && value != null)
										value = converter.getListValueByName(column, value);
									/*
									// 同じ値のルールが複数ある場合は最初のルールのみ有効にする
									if (filterValueSet.contains(value))
										continue;
									filterValueSet.add(value);
									*/
								}

								// Rule
								sldWriter.write("<Rule>\n");
								if (rule.has("title")) {
									sldWriter.write("<Title>");
									String title = rule.optString("title");
									sldWriter.write(title);
									sldWriter.write("</Title>\n");
								}

								// Filter
								if (column != null) {
									// 識別子の場合
									if (minvalue == null) {
										if (rule.has("value")) {
											sldWriter.write("<ogc:Filter>\n<ogc:PropertyIsEqualTo>\n");
											sldWriter.write(function);
											sldWriter.write("<ogc:PropertyName>");
											sldWriter.write(attrNameToId.get(column));
											sldWriter.write("</ogc:PropertyName>\n");
											sldWriter.write(functionEnd);
											sldWriter.write("<ogc:Literal>");
											sldWriter.write(value);
											sldWriter.write("</ogc:Literal>\n</ogc:PropertyIsEqualTo>\n</ogc:Filter>\n");
										}
										// デフォルト値
										else if (classes.length() >= 2) {
											sldWriter.write("<ogc:Filter>\n<ogc:And>\n");
											for (int j = 0; j < classes.length(); j++) {
												JSONObject rule2 = classes.getJSONObject(j);
												if (rule2.has("value")) {
													sldWriter.write("<ogc:PropertyIsNotEqualTo>\n");
													sldWriter.write(function);
													sldWriter.write("<ogc:PropertyName>");
													sldWriter.write(attrNameToId.get(column));
													sldWriter.write("</ogc:PropertyName>\n");
													sldWriter.write(functionEnd);
													sldWriter.write("<ogc:Literal>");
													value = rule2.optString("value");
													if (converter != null)
														value = converter.getListValueByName(column, value);	
													sldWriter.write(value);
													sldWriter.write("</ogc:Literal>\n</ogc:PropertyIsNotEqualTo>\n");
												}
											}
											sldWriter.write("</ogc:And>\n</ogc:Filter>\n");
										}
									}
									// 閾値の場合
									else {
										if (rule.has("value")) {
											sldWriter.write("<ogc:Filter>\n<ogc:And>\n<ogc:PropertyIsGreaterThan>\n");
											sldWriter.write(function);
											sldWriter.write("<ogc:PropertyName>");
											sldWriter.write(attrNameToId.get(column));
											sldWriter.write("</ogc:PropertyName>\n");
											sldWriter.write(functionEnd);
											sldWriter.write("<ogc:Literal>");
											sldWriter.write(minvalue.toString());
											sldWriter.write("</ogc:Literal>\n</ogc:PropertyIsGreaterThan>\n<ogc:PropertyIsLessThanOrEqualTo>\n");
											sldWriter.write(function);
											sldWriter.write("<ogc:PropertyName>");
											sldWriter.write(attrNameToId.get(column));
											sldWriter.write("</ogc:PropertyName>\n");
											sldWriter.write(functionEnd);
											sldWriter.write("<ogc:Literal>");
											sldWriter.write(rule.optString("value"));
											sldWriter.write("</ogc:Literal>\n</ogc:PropertyIsLessThanOrEqualTo>\n</ogc:And>\n</ogc:Filter>\n");
											minvalue = rule.get("value");
										}
									}
								}

								// POINT
								if ("point".equals(type)) {
									sldWriter.write("<PointSymbolizer>\n<Graphic>\n");

									// シンボルタイプ
									if (rule.has("point_type")) {
										String poinType = rule.optString("point_type");
										// icon 以外
										if (!"icon".equals(poinType)) {
											sldWriter.write("<Mark>\n<WellKnownName>");
											sldWriter.write(poinType);
											sldWriter.write("</WellKnownName>\n");
											// fill/stroke/color
											writeFillStroke(sldWriter, rule);
											sldWriter.write("</Mark>\n");
										}
									}
									// icon
									if (rule.has("icon")) {
										String icon = rule.optString("icon");
										String format = icon.replaceAll("^.*\\.", "");
										sldWriter.write("<ExternalGraphic>\n<OnlineResource xmlns:xlink=\"http://www.w3.org/1999/xlink\" xlink:type=\"simple\" xlink:href=\"");
										String sldUrl = Config.getPathInfoProperty("SLD_SERVER_URL");
										sldWriter.write((sldUrl != null ? sldUrl : Config.getLocalRootURL()) + "/map" + ICON_DIR_NAME
												+ (geojsonimportInfo.getId() != null ? geojsonimportInfo.getId() : layerId) + "/" + icon);
										sldWriter.write("\"/>\n");
										sldWriter.write("<Format>image/");
										sldWriter.write(format);
										sldWriter.write("</Format>\n</ExternalGraphic>\n");
									}
									// size
									if (rule.has("size")) {
										sldWriter.write("<Size>");
										sldWriter.write(String.valueOf(rule.opt("size")));
										sldWriter.write("</Size>\n");
									}
									sldWriter.write("</Graphic>\n</PointSymbolizer>\n");
								}

								// LINE
								else if ("line".equals(type)) {
									sldWriter.write("<LineSymbolizer>\n");
									// stroke/color
									writeFillStroke(sldWriter, rule);
									sldWriter.write("</LineSymbolizer>\n");
								}

								// POLYGON
								else if ("polygon".equals(type)) {
									sldWriter.write("<PolygonSymbolizer>\n");
									// fill/stroke/color
									writeFillStroke(sldWriter, rule);
									sldWriter.write("</PolygonSymbolizer>\n");
								}

								sldWriter.write("</Rule>\n");
							}

							sldWriter.write("</FeatureTypeStyle></UserStyle>\n</NamedLayer>\n</StyledLayerDescriptor>\n");
						} catch (Exception e) {
							throw e;
						}
					}

					// GeoJSON 内の属性名を属性ID に書き換える
					features = geoJson.getJSONArray("features");
					List<UUID> uuidList = new ArrayList<>();
					List<Map<String, Timestamp>> updatedList = new ArrayList<>();
					for (int i = 0; i < features.length(); i++) {
						JSONObject props = features.getJSONObject(i).getJSONObject("properties");
						JSONObject newProps = new JSONObject();
						Map<String, Timestamp> updateTimeMap = new HashMap<>();
						for (Iterator<?> it = props.keys(); it.hasNext();) {
							String key = (String) it.next();
							String attrId = attrNameToId.get(key);
							if (StringUtil.isEmpty(attrId)) {
								//throw new GeojsonImportException(lang.__("attr ID not found for {0} key.", key) + " " + attrNameToId.toString());
								// columns.json に定義されていない属性は無視する
								continue;
							}

							// 属性の更新時刻
							if (useUUID) {
								String updateAttr = attrNameToUpdateName.get(key);
								if (updateAttr != null && props.has(updateAttr) && !props.isNull(updateAttr)) {
									String updateStr = props.optString(updateAttr);
									if (StringUtil.isNotEmpty(updateStr))
										updateTimeMap.put(attrId, Timestamp.from(Instant.from(DateTimeFormatter.ISO_INSTANT.parse(updateStr))));
								}
							}

							if (props.isNull(key))
								newProps.put(attrId, JSONObject.NULL);
							else
								newProps.put(attrId, props.get(key).toString());
						}

						if (useUUID) {

							// UUID を取得
							UUID uuid;
							if (props.has("uuid") && !props.isNull("uuid"))
								uuid = UUID.fromString(props.optString("uuid"));
							// ない場合は生成する
							else
								uuid = UUID.randomUUID();
							uuidList.add(uuid);

							// the_geom の更新時刻
							if (props.has("geometry_update") && !props.isNull("geometry_update")) {
								String updateStr = props.optString("geometry_update");
								if (StringUtil.isNotEmpty(updateStr))
									updateTimeMap.put("the_geom", Timestamp.from(Instant.from(DateTimeFormatter.ISO_INSTANT.parse(updateStr))));
							}
							updatedList.add(updateTimeMap);
						}

						features.getJSONObject(i).put("properties", newProps);
					}

					// 地物を追加
					layerInfo = mapDB.getLayerInfo(layerId);
					addFeature(loginDataDto, date, trackdataid, geoJson, layerInfo, uuidList, updatedList, attrIdList, fileAttrIdToTitle, iconData,
							geojsonimportInfo.importmode == 1, geomType, converter);
					if(askGemini){
						askGeminiService.askMaplayer(uuidList, loginDataDto);
					}
					// アイコンファイルの書き込み
					if (iconData.size() > 0) {
						// アイコンファイルディレクトリ
						File iconDir = new File(Config.getMapDir() + ICON_DIR_NAME
								+ (geojsonimportInfo.getId() != null ? geojsonimportInfo.getId() : layerId));
						// ディレクトリ作成
						iconDir.mkdirs();
						// ファイル書き込み
						for (Entry<String, byte[]> iconEnt : iconData.entrySet()) {
							File iconFile = new File(iconDir, iconEnt.getKey());
							try (OutputStream os = new FileOutputStream(iconFile)) {
								os.write(iconEnt.getValue());
							}
						}
					}
				}

				// 地物が１件もない場合はエラーにする
				if (geomTypeSet.isEmpty()) {
					throw new GeojsonImportException(lang.__("No feature."));
				}

				if (!isExistingLayer) {

					// 使用されていないレイヤを削除する
					for (String geomType : geomTypes) {
						String layerId = geojsonimportInfo.getLayerId(geomType);
						if (layerId != null) {
							mapDB.deleteMapLayerInfo(mapInfo, layerId);
							mapDB.deleteLayerInfo(layerId);
							geojsonimportInfo.setLayerId(geomType, null);
						}
					}

					// グループを削除する
					if (fileMap.size() <= 1) {
						String layerId = geojsonimportInfo.getGrouplayerid();
						if (layerId != null) {
							mapDB.deleteMapLayerInfo(mapInfo, layerId);
							mapDB.deleteLayerInfo(layerId);
							geojsonimportInfo.setGrouplayerid(null);
						}
					}
				}

			} catch (Exception e) {
				if (e instanceof GeojsonImportException)
					throw (GeojsonImportException)e;
				else {
					logger.error(e.getMessage(), e);
					throw new GeojsonImportException(e.toString());
				}
			} finally {
				// GeoJSON取込設定を更新
				geojsonimportInfoService.update(geojsonimportInfo, updateExcludesAry);
				// テンポラリファイル削除
				if (geotiffFile != null && geotiffFile.exists()) {
					geotiffFile.delete();
					geotiffFile = null;
				}
			}
		}

		/**
		 * GeotiffAction を利用するための MultipartFile クラス
		 */
		private class GeotiffMultipartFile implements MultipartFile {
			private String fileName;
			private InputStream is;
			private long size;

			/**
			 * コンストラクタ
			 * 
			 * @param metaJson
			 * @param is
			 * @param size
			 */
			public GeotiffMultipartFile(String fileName, InputStream is, long size) {
				this.fileName = fileName;
				this.is = is;
				this.size = size;
			}

			@Override
			public String getName() {
				return fileName;
			}

			@Override
			public String getOriginalFilename() {
				return fileName;
			}

			@Override
			// （未使用）
			public String getContentType() {
				return "image/tiff";
			}

			@Override
			// （未使用）
			public boolean isEmpty() {
				return size != 0;
			}

			@Override
			// （未使用）
			public long getSize() {
				// ZIPファイルよりサイズを取得できなかった場合は、一時ファイルを作成しサイズを求める
				if (size < 0 && geotiffFile == null) {
					try {
						geotiffFile = File.createTempFile("SIP4DIMG", ".tif");
						byte[] buffer = new byte[10240];
						try (OutputStream os = new FileOutputStream(geotiffFile)) {
							int len;
							while ((len = is.read(buffer)) > 0)
								os.write(buffer, 0, len);
						}
						size = geotiffFile.length();
						is = new FileInputStream(geotiffFile);
					} catch (IOException e) {
						logger.error("", e);
					}
				}
				return size;
			}

			@Override
			// （未使用）
			public byte[] getBytes() throws IOException {
				return IOUtils.toByteArray(is);
			}

			@Override
			// （未使用）
			public InputStream getInputStream() throws IOException {
				return is;
			}

			@Override
			public void transferTo(File dest) throws IOException, IllegalStateException {
				byte[] buffer = new byte[10240];
				try (OutputStream os = new FileOutputStream(dest)) {
					int len;
					while ((len = is.read(buffer)) > 0)
						os.write(buffer, 0, len);
				}
			}
		};

		/**
		 * GeoTIFFレイヤ作成
		 * 
		 * @param geojsonimportInfo
		 * @param metaJson
		 * @param is
		 * @param size
		 * @param fileName
		 * @throws JSONException
		 * @throws GeojsonImportException
		 */
		private void makeGeotiffLayer(GeojsonimportInfo geojsonimportInfo, JSONObject metaJson, InputStream is, long size, String fileName) throws JSONException, GeojsonImportException {
			GeoTiffForm geoTiffForm = new GeoTiffForm();
			geoTiffForm.name = metaJson.optString("title");
			geoTiffForm.menuinfoid = "" + menuinfoid;
			geoTiffForm.layeropacity = 1.0d;
			geoTiffForm.addlayer = "add";
			geoTiffForm.file = new GeotiffMultipartFile(fileName, is, size);
			geoTiffForm.id = geojsonimportInfo.getPointlayerid();

			Map<String, Object> model = new HashMap<String, Object>();
			String resultStr = geotiffAction.registPOST(model, geoTiffForm, null);
			JSONObject result = new JSONObject(resultStr);
			if (!result.getBoolean("success")) {
				throw new GeojsonImportException(result.optString("msg"));
			}
			geojsonimportInfo.setPointlayerid(result.optString("geotifflayerinfoid"));
		}

		protected void setMapId(Long mapid) {
			this.mapid = mapid;
		}

		/**
		 * SOBO用に設定
		 * 
		 * @param useUUID
		 * @param defaultUpdated
		 */
		protected void setForSobo(boolean useUUID, Timestamp defaultUpdated) {
			this.useUUID = useUUID;
			this.allowModifyLayer = true;
			this.defaultUpdated = defaultUpdated;
		}

		/**
		 * レイヤを「インターネットに公開」
		 */
		protected void setLayerPublish() {
			this.layerPublish = true;
		}

		/**
		 * SIP4D-ZIP で作成されるレイヤのレイヤ名を返す
		 * @return
		 */
		protected String getLayerName() {
			return sip4dLayerName;
		}

		/**
		 * sip4d_zip_meta.json の内容を返す
		 * @return
		 */
		protected JSONObject getMetaJson() {
			return metaJson;
		}
	}

	private void writeFillStroke(Writer sldWriter, JSONObject rule) throws IOException, JSONException {

		// fill
		if (rule.has("fill")) {
			sldWriter.write("<Fill>\n<CssParameter name=\"fill\">#");
			sldWriter.write(rule.optString("fill"));
			sldWriter.write("</CssParameter>\n");
			// fill_opacity
			if (rule.has("fill_opacity")) {
				String fillOpacity = rule.optString("fill_opacity");
				if (Double.parseDouble(fillOpacity) != 1.0) {
					sldWriter.write("<CssParameter name=\"fill-opacity\">");
					sldWriter.write(fillOpacity);
					sldWriter.write("</CssParameter>\n");
				}
			}
			sldWriter.write("</Fill>\n");
		}

		// color
		if (rule.has("color")) {
			sldWriter.write("<Stroke>\n<CssParameter name=\"stroke\">#");
			sldWriter.write(rule.optString("color"));
			sldWriter.write("</CssParameter>\n");
			// stroke
			if (rule.has("stroke")) {
				sldWriter.write("<CssParameter name=\"stroke-width\">");
				sldWriter.write(rule.optString("stroke"));
				sldWriter.write("</CssParameter>\n");
			}
			// stroke_opacity
			if (rule.has("stroke_opacity")) {
				String strokeOpacity = rule.optString("stroke_opacity");
				if (Double.parseDouble(strokeOpacity) != 1.0) {
					sldWriter.write("<CssParameter name=\"stroke-opacity\">");
					sldWriter.write(strokeOpacity);
					sldWriter.write("</CssParameter>\n");
				}
			}
			sldWriter.write("</Stroke>\n");
		}
	}

	/**
	 * タイマーにより実行される処理
	 */
	public synchronized void exec() {

		// 現在起動中でない災害の GeoJSON 取込設定を削除する
		geojsonimportInfoService.deleteNotCurrentDisaster(new Integer[] {
				GeojsonImportService.FORMAT_GEOJSON,
				GeojsonImportService.FORMAT_SIP4DZIP
		});

		List<GeojsonimportInfo> infoList = geojsonimportInfoService.findAll();
		Date now = new Date();
		for (GeojsonimportInfo geojsonimportInfo : infoList) {
			if (geojsonimportInfo.format != GeojsonImportService.FORMAT_ATOMFEED &&
				geojsonimportInfo.getValid() && geojsonimportInfo.getInterval() != null && geojsonimportInfo.getInterval() > 0) {
				// 前回の実行から「間隔」の時間が経過していない場合は実行しない
				synchronized(lastExecution) {
					Date lastExec = lastExecution.get(geojsonimportInfo.id);
					if (lastExec != null && lastExec.getTime() + geojsonimportInfo.getInterval() * 1000 > now.getTime())
						continue;
					lastExecution.put(geojsonimportInfo.id, now);
				}
				TimerTask timerTask = new TimerTask(geojsonimportInfo, null, geojsonimportInfo.menuinfoid != null);
				timerTask.run();
				addLayerToMenu(geojsonimportInfo.id, null, null, null);
			}
		}
	}

	/**
	 * 管理画面より変更された設定をスケジューラに反映する
	 *
	 * @param localgovinfoid
	 */
	public void reschedule(GeojsonimportInfo geojsonimportInfo) {
		try {
			reschedule(geojsonimportInfo, false, false, false);
		} catch (Exception e) {
		}
	}
	public void reschedule(GeojsonimportInfo geojsonimportInfo, boolean execImmediately, boolean sip4dmap, boolean useUUID) throws Exception {
		reschedule(geojsonimportInfo, execImmediately, sip4dmap, useUUID, false);
	}
	public synchronized void reschedule(GeojsonimportInfo geojsonimportInfo, boolean execImmediately, boolean sip4dmap, boolean useUUID, boolean backround) throws Exception {
		if (geojsonimportInfo.getValid() && geojsonimportInfo.getInterval() != null && geojsonimportInfo.getInterval() > 0) {
			if (execImmediately) {
				TimerTask timerTask = new TimerTask(geojsonimportInfo, null, sip4dmap);
				timerTask.background = backround;
				timerTask.useUUID = useUUID;
				timerTask.run();
				if (timerTask.exception != null)
					throw timerTask.exception;
			}
			return;
		}
	}

	/**
	 * スケジューラを使用しないで１回だけ実行する（ラスタ版SIP4D）
	 * 
	 * @param geojsonimportInfo
	 * @param menuinfoid
	 * @throws Exception
	 */
	public synchronized void execOnce(GeojsonimportInfo geojsonimportInfo, Integer menuinfoid) throws Exception {
		TimerTask timerTask = new TimerTask(geojsonimportInfo, menuinfoid, false);
		timerTask.background = false;
		timerTask.run();
		if (timerTask.exception != null)
			throw timerTask.exception;
	}

	/**
	 * GroJSON 取込設定が削除されたときの処理
	 *
	 * @param geojsonimportInfo
	 */
	public void delete(GeojsonimportInfo geojsonimportInfo) {

		// SIP4D-ZIP-MAP に所属する SIP4D-ZIP の取込情報を削除する
		BeanMap conditions = new BeanMap();
		conditions.put(GeojsonimportInfoNames.geojsonimportinfoid().toString(), geojsonimportInfo.id);
		List<GeojsonimportInfo> infoList = geojsonimportInfoService.findByCondition(conditions);
		for (GeojsonimportInfo info : infoList) {
			delete(info);
			geojsonimportInfoService.delete(info);
		}

		synchronized(lastExecution) {
			lastExecution.remove(geojsonimportInfo.id);
		}
		// 削除したらエラーメッセージも削除
		synchronized(errorMap) {
			errorMap.remove(geojsonimportInfo.getLocalgovinfoid());
		}
	}

	/**
	 * GeoJSON 取込処理で発生したエラーを取得する
	 *
	 * @param localgovinfoid
	 * @return
	 */
	public JSONObject getError(Long localgovinfoid) {
		synchronized (errorMap) {
			return errorMap.get(localgovinfoid);
		}
	}

	/**
	 * GroJSON 取込設定を削除し、バックグラウンド処理を停止する
	 * 
	 * @param id
	 */
	public void delete(Long id) {
		GeojsonimportInfo entity = geojsonimportInfoService.findById(id);

		// 管理画面でGeoJSON取込設定を手動で削除した場合
		if (entity == null) {
			// データベースの設定削除は不要だが、
			// エラーメッセージを削除するために、一時的にentityを作成する。
			entity = new GeojsonimportInfo();
			entity.id = id;
			LoginDataDto loginDataDto = SpringContext.getApplicationContext().getBean(LoginDataDto.class);
			entity.setLocalgovinfoid(loginDataDto.getLocalgovinfoid());
		}
		// 設定があれば削除
		else {
			geojsonimportInfoService.delete(entity);
		}

		// バックグラウンド処理に反映
		entity.setValid(false);
		this.delete(entity);
		ckanPollingService.delete(entity);
	}

	public String[] getFtpUserPassword(Long localgovinfoid, String url, String key) {
		String ftpUserPass = Config.getString(localgovinfoid + "." + key);
		if (ftpUserPass == null)
			ftpUserPass = Config.getString(key);
		if (ftpUserPass != null && !ftpUserPass.isEmpty()) {
			for (String userPassUrls : ftpUserPass.split(",")) {
				String[] userPassUrl = userPassUrls.split("@");
				if (url.startsWith(userPassUrl[1])) {
					String userPass[] = userPassUrl[0].split(":");
					return userPass;
				}
			}
		}
		return null;
	}

	/**
	 * TimerTask インスタンスを生成
	 * 
	 * @param info
	 * @return
	 */
	protected TimerTask newTimerTask(GeojsonimportInfo info) {
		return new TimerTask(info, null, false);
	}

	/**
	 *
	 * @param loginDataDto
	 * @param mapId
	 * @param geojsonimportInfo
	 * @param is
	 * @param useUUID
	 * @throws GeojsonImportException
	 */
	public void processSip4dZip(LoginDataDto _loginDataDto, long mapId, GeojsonimportInfo geojsonimportInfo, InputStream is, boolean useUUID, boolean background,
			String siteCode) throws GeojsonImportException {
				processSip4dZip(_loginDataDto, mapId, geojsonimportInfo, is, useUUID, background, siteCode, false /* askGemini */);
			}

	/**
	 *
	 * @param loginDataDto
	 * @param mapId
	 * @param geojsonimportInfo
	 * @param is
	 * @param useUUID
	 * @param askGemini
	 * @throws GeojsonImportException
	 */
	public void processSip4dZip(LoginDataDto _loginDataDto, long mapId, GeojsonimportInfo geojsonimportInfo, InputStream is, boolean useUUID, boolean background,
			String siteCode, Boolean askGemini) throws GeojsonImportException {
		logger.debug("GeojsonImportService#processSip4dZip start: ");

		List<TrackData> trackDataList = trackDataService.findByCurrentTrackDatas(_loginDataDto.getLocalgovinfoid());
		TrackData trackData = null;
		// 本番災害がない場合は訓練情報を検索
		if (trackDataList.size() == 0)
			trackDataList = trackDataService.findByCurrentTrackDatas(_loginDataDto.getLocalgovinfoid(), true);
		if (trackDataList.size() > 0) {
			trackData = trackDataList.get(0);
		}

		LoginDataDto loginDataDto = new LoginDataDto();
		loginDataDto.setLocalgovinfoid(geojsonimportInfo.localgovinfoid);
		loginDataDto.setTrackdataid(trackData == null ? 0 : trackData.getId());
		loginDataDto.setUnitInfo(_loginDataDto.getUnitInfo());
		loginDataDto.setGroupInfo(_loginDataDto.getGroupInfo());

		GeojsonImportService.TimerTask task = newTimerTask(geojsonimportInfo);
		task.background = background;
		task.mapid = mapId;
		task.loginDataDto = loginDataDto;
		task.useUUID = useUUID;
		task.siteCode = siteCode;
		logger.debug("GeojsonImportService#processSip4dZip call task.processSip4dZip: localgovinfoid=" + geojsonimportInfo.localgovinfoid + " mapId=" + mapId + " siteCode=" + siteCode + " askGemini=" + askGemini);
		task.processSip4dZip(loginDataDto, is, geojsonimportInfo, (Date) null, trackData.id, "", askGemini);
	}

	/**
	 * uuid と属性更新時刻を使用して属性値を更新する
	 * 
	 * @param loginDataDto      TODO
	 * @param layerInfo
	 * @param uuidList
	 * @param newValueMapList
	 * @param newUpdatedMapList
	 * @throws Exception
	 */
	public void updateFeatureByUuid(LoginDataDto loginDataDto, Long mapId, LayerInfo layerInfo, List<UUID> uuidList,
			List<Map<String, String>> newValueMapList, List<Map<String, Timestamp>> newUpdatedMapList, Map<String, String> defaultAttrValueMap,
			Timestamp now, Map<String, String> fileAttrIdToTitle, Timestamp defaultUpdated) throws Exception {
		logger.debug("GeojsonImportService#updateFeatureByUuid start");

		// 属性更新情報を取得する
		Vector<AttrUpdatedInfo> attrUpdateInfoVec = ExMapDB.getAttrUpdatedInfoList(layerInfo.layerId);

		try (Connection conn = ExMapDB.getDataSourceConnection()) {
			conn.setAutoCommit(false);

			// 属性更新情報より検索用の Map を作成する
			Map<UUID, Map<String, Timestamp>> uuidAttrUpdatedMap = new HashMap<>();
			for (AttrUpdatedInfo attrUpdatedInfo : attrUpdateInfoVec) {
				UUID uuid = attrUpdatedInfo.getUUID();
				Map<String, Timestamp> attrUpdatedMap = uuidAttrUpdatedMap.get(uuid);
				if (attrUpdatedMap == null) {
					attrUpdatedMap = new HashMap<>();
					uuidAttrUpdatedMap.put(uuid, attrUpdatedMap);
				}
				attrUpdatedMap.put(attrUpdatedInfo.getAttrId(), attrUpdatedInfo.getUpdated());
			}

			for (int inx = 0; inx < uuidList.size(); inx++) {
				UUID uuid = uuidList.get(inx);
				Map<String, String> newValueMap = newValueMapList.get(inx);
				Map<String, Timestamp> newUpdatedMap = newUpdatedMapList.get(inx);
				Map<String, Timestamp> oldUpdatedMap = uuidAttrUpdatedMap.get(uuid);

				// 属性ID/属性値を更新時刻毎に集める
				Map<Timestamp, Map<String, String>> timeAttridValueMap = new HashMap<>();
				Timestamp maxUpdated = null;
				Timestamp timetoUpdated = null;
				String timetoValue = null;
				for (String attrId : newValueMap.keySet()) {
					// レイヤの属性更新時刻（_attr_updated より）
					Timestamp oldUpdated = oldUpdatedMap == null ? null : oldUpdatedMap.get(attrId);
					// GeoJSON の属性更新時刻（xxx_update）
					Timestamp newUpdated = newUpdatedMap.get(attrId);
					/*
					// xxx_update が null の場合はなにもしない
					if (newUpdated == null)
						;
					 */
					// xxx_update が存在しない場合のデフォルト値（SOBO 用）
					if (newUpdated == null && defaultUpdated != null)
						newUpdated = defaultUpdated;
					// time_to の値と更新時刻を記録する
					if ("time_to".equals(attrId)) {
						timetoUpdated = newUpdated;
						timetoValue = newValueMap.get(attrId);
					}
					// レイヤの属性更新時刻が GeoJSON の属性更新時刻より新しい場合は更新しない
					else if (oldUpdated != null && (newUpdated == null || !newUpdated.after(oldUpdated)))
						;
					else {
						// 属性更新時刻（xxx_update）の最大値を求める
						if (maxUpdated == null || newUpdated != null && !maxUpdated.after(newUpdated))
							maxUpdated = newUpdated;
						// xxx_update が null の場合は -infinity とする
						if (newUpdated == null)
							newUpdated = ExMapDB.negativeInfinity;
						// 更新時刻をキーとする Map を作成
						Map<String, String> attridValueMap = timeAttridValueMap.get(newUpdated);
						if (attridValueMap == null) {
							attridValueMap = new HashMap<>();
							timeAttridValueMap.put(newUpdated, attridValueMap);
						}
						attridValueMap.put(attrId, newValueMap.get(attrId));
					}
					// レイヤの属性更新時刻の最大値を求める
					if (maxUpdated == null || oldUpdated != null && !maxUpdated.after(oldUpdated))
						maxUpdated = oldUpdated;
				}

				// 履歴データのマージ
				for (Entry<Timestamp, Map<String, String>> ent : timeAttridValueMap.entrySet()) {
					insertHistory(loginDataDto, conn, mapId, layerInfo, uuid, ent.getKey(), ent.getKey(),ent.getValue(), defaultAttrValueMap, fileAttrIdToTitle);
				}

				// 地物の削除
				if (StringUtils.isNotEmpty(timetoValue)) {
					Timestamp timeTo = Timestamp.valueOf(timetoValue.replace("T", " "));
					// time_to（削除時刻）は、すべての属性の更新時刻より未来の場合に有効とする
					if (maxUpdated == null || timetoUpdated != null && timetoUpdated.after(maxUpdated) && timeTo.after(maxUpdated)) {
						timeAttridValueMap.clear();
						Map<String, String> attridValueMap = new HashMap<>();
						attridValueMap.put("time_to", timetoValue);
						insertHistory(loginDataDto, conn, mapId, layerInfo, uuid, timeTo, timetoUpdated, attridValueMap, defaultAttrValueMap, fileAttrIdToTitle);
					}
				}
			}

			conn.commit();
		}
	}

	/**
	 * 時系列の途中に履歴データを挿入する
	 * 
	 * @param loginDataDto
	 * @param uuid
	 * @param time
	 * @param attrValues
	 * @param layerId
	 * @throws Exception
	 */
	public void insertHistory(LoginDataDto loginDataDto, Connection conn, Long mapId, LayerInfo layerInfo, UUID uuid, Timestamp time, Timestamp updated,
			Map<String, String> attrValues, Map<String, String> defaultAttrValueMap, Map<String, String> fileAttrIdToTitle) throws Exception {
		logger.debug("GeojsonImportService#insertHistory start");
		String layerId = layerInfo.layerId;
		boolean uuidEnabled = layerInfo.uuidEnabled; // true
		boolean attrUpdatedEnabled = layerInfo.attrUpdatedType == LayerInfo.ATTRUPDATED_ENABLED;
		// StringBuilder に文字列を追加する（必要に応じてカンマを挿入する）
		BiConsumer<StringBuilder, String> append = (sb, s) -> {
			if (sb.length() > 0)
				sb.append(",");
			sb.append(s);
		};

		// 時系列レイヤの場合
		if (TimeSeriesType.HISTORY.equals(layerInfo.timeSeriesType)) {
			Long orgid = null;
			Long gid = null;
			Timestamp timeFrom = null;
			Timestamp timeTo = null;
			ResultSetMetaData meta = null;

			// 指定時刻の直前（同一時刻を含む）の履歴を検索
			try (PreparedStatement pstmt = conn.prepareStatement("SELECT * FROM " + layerId + " WHERE _uuid=? AND time_from<=? ORDER BY time_from DESC, time_to DESC LIMIT 1")) {
				pstmt.setObject(1, uuid);
				pstmt.setTimestamp(2, time);
				ResultSet result = pstmt.executeQuery();
				meta = result.getMetaData();
				if (result.next()) {
					orgid = result.getLong("_orgid");
					gid = result.getLong("gid");
					timeFrom = result.getTimestamp("time_from");
					timeTo = result.getTimestamp("time_to");
				}
			}

			// 指定時刻のｌ直後（同一時刻を含まない）の履歴を検索
			Timestamp timeFromNext = null;
			try (PreparedStatement pstmt = conn.prepareStatement("SELECT time_from, _orgid FROM " + layerId + " WHERE _uuid=? AND time_from>? ORDER BY time_from, time_to LIMIT 1")) {
				pstmt.setObject(1, uuid);
				pstmt.setTimestamp(2, time);
				ResultSet result = pstmt.executeQuery();
				if (result.next()) {
					orgid = result.getLong("_orgid");
					timeFromNext = result.getTimestamp(1);
				}
			}

			// time_to より未来のレコードがある場合は time_to を無効とする
			if (attrValues.containsKey("time_to") && (timeFromNext != null || time.equals(timeFrom)))
				return;

			// 同一時刻の履歴がある場合
			if (time.equals(timeFrom)) {
				// 既存のレコードを UPDATE
				StringBuilder sql = new StringBuilder("UPDATE " + layerId + " SET modified=now() WHERE _uuid=? AND gid=?");
				int inx = 1;
				try (PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
					pstmt.setObject(inx++, uuid);
					pstmt.setLong(inx++, gid);
					pstmt.executeUpdate();
				}
			}

			// 直前の履歴がない場合
			else if (timeFrom == null || timeTo.before(time)) {
				// レコードを作成（INSERT...VALUES文）
				StringBuilder sql = new StringBuilder("INSERT INTO " + layerId + "(");
				StringBuilder cols = new StringBuilder();
				StringBuilder vals = new StringBuilder();
				List<Object> params = new ArrayList<>();
				// _uuid
				if (uuidEnabled) {
					cols.append("_uuid");
					vals.append("?");
					params.add(uuid);
				}
				// _orgid
				if (orgid != null) {
					append.accept(cols, "_orgid");
					append.accept(vals, "?");
					params.add(orgid);
				}
				// _pub
				if (StringUtils.isNotEmpty(layerInfo.getPubView())) {
					append.accept(cols, "_pub");
					append.accept(vals, "?");
					params.add(true);
				}
				// デフォルト値
				for (Entry<String, String> ent : defaultAttrValueMap.entrySet()) {
					append.accept(cols, ent.getKey());
					append.accept(vals, "?");
					params.add(ent.getValue());
				}
				// time_from, time_to
				append.accept(cols, "time_from,time_to");
				append.accept(vals, "?,?::Timestamp");
				params.add(time);
				if (timeFromNext != null)
					params.add(new Timestamp(timeFromNext.getTime() - 1));
				else
					params.add("infinity");
				sql.append(cols).append(",created) VALUES (").append(vals).append(",now())");
				try (PreparedStatement pstmt = conn.prepareStatement(sql.toString(), Statement.RETURN_GENERATED_KEYS)) {
					int inx = 1;
					for (Object param : params)
						pstmt.setObject(inx++, param);
					// SQL 実行
					pstmt.executeUpdate();
					// 自動生成された gid を取得
					ResultSet result = pstmt.getGeneratedKeys();
					if (result.next()) {
						gid = result.getLong("gid");
					}
				}

				// orgid がない場合は gid の値を設定する
				if (orgid == null) {
					try (PreparedStatement pstmt = conn.prepareStatement("UPDATE " + layerId + " SET _orgid=gid WHERE gid=?")) {
						pstmt.setLong(1, gid);
						pstmt.executeUpdate();
						orgid = gid;
					}
				}
			}

			// 直前の履歴がある場合
			else {
				// レコードを作成（INSERT...SELECT文）
				StringBuilder sql = new StringBuilder("INSERT INTO " + layerId + "(");
				StringBuilder cols = new StringBuilder();
				StringBuilder vals = new StringBuilder();
				List<Object> params = new ArrayList<>();
				for (int inx = 1; inx <= meta.getColumnCount(); inx++) {
					String colName = meta.getColumnName(inx);
					// gid は除外
					if ("gid".equals(colName))
						continue;
					append.accept(cols, colName);
					// time_from
					if ("time_from".equals(colName)) {
						append.accept(vals, "?");
						params.add(time);
					}
					// time_to
					else if ("time_to".equals(colName) && !attrValues.containsKey("time_to")) {
						append.accept(vals, "?::Timestamp");
						if (timeFromNext != null)
							params.add(new Timestamp(timeFromNext.getTime() - 1));
						else
							params.add("infinity");
					}
					// modified
					else if ("modified".equals(colName)) {
						append.accept(vals, "now()");
					}
					// その他のカラム
					else {
						append.accept(vals, colName);
					}
				}
				sql.append(cols).append(") SELECT ").append(vals);
				sql.append(" FROM " + layerId + " WHERE gid=?");
				params.add(gid);
				Long newGid = null;
				try (PreparedStatement pstmt = conn.prepareStatement(sql.toString(), new String[] { "gid" })) {
					int inx = 1;
					for (Object param : params)
						pstmt.setObject(inx++, param);
					// SQL 実行
					pstmt.executeUpdate();
					ResultSet rs = pstmt.getGeneratedKeys();
					if (rs.next())
						newGid = rs.getLong(1);
				}

				// 直前のレコードの time_to を変更する
				sql = new StringBuilder("UPDATE " + layerId + " SET time_to=? WHERE gid=?");
				try (PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
					pstmt.setTimestamp(1, new Timestamp(time.getTime() - 1));
					pstmt.setLong(2, gid);
					pstmt.executeUpdate();
				}

				// _feature_files にレコードを追加する
				try (PreparedStatement pstmt = conn.prepareStatement("SELECT * FROM _feature_files WHERE layerid = ? AND gid = ?")) {
					pstmt.setString(1, layerId);
					pstmt.setLong(2, gid);
					ResultSet result = pstmt.executeQuery();
					ResultSetMetaData filesMeta = result.getMetaData();
					while (result.next()) {
						cols = new StringBuilder();
						vals = new StringBuilder();
						params = new ArrayList<>();
						for (int inx = 1; inx <= filesMeta.getColumnCount(); inx++) {
							String colName = filesMeta.getColumnName(inx);
							append.accept(cols, colName);
							append.accept(vals, "?");
							// gid
							if ("gid".equals(colName)) {
								params.add(newGid);
							}
							// その他のカラム
							else {
								params.add(result.getObject(inx));
							}
						}
						// INSERT 実行
						sql = new StringBuilder("INSERT INTO _feature_files (");
						sql.append(cols).append(") VALUES(").append(vals).append(")");
						try (PreparedStatement pstmt2 = conn.prepareStatement(sql.toString())) {
							int inx = 1;
							for (Object param : params)
								pstmt2.setObject(inx++, param);
							pstmt2.executeUpdate();
						}
					}
				}
			}

			// 属性の値を更新する
			StringBuilder sql = new StringBuilder("UPDATE " + layerId + " SET ");
			StringBuilder sets = new StringBuilder();
			int inx = 1;
			for (Entry<String, String> ent : attrValues.entrySet()) {
				// 添付ファイルを追加
				if (isAtatchFile(ent.getKey())) {
					//addFile(loginDataDto, conn, ent.getKey(), ent.getValue(), mapId, layerId, orgid, time, fileAttrIdToTitle);
					try (PreparedStatement pstmt = conn.prepareStatement("SELECT gid FROM " + layerId + " WHERE _orgid=? AND time_from>=?")) {
						pstmt.setLong(1, orgid);
						pstmt.setTimestamp(2, time);
						ResultSet result = pstmt.executeQuery();
						while (result.next()) {
							addFile(loginDataDto, conn, ent.getKey(), ent.getValue(), mapId, layerId, result.getLong(1), time, fileAttrIdToTitle);
						}
					}
					continue;
				}
				append.accept(sets, ent.getKey());
				if ("the_geom".equals(ent.getKey()))
					sets.append("=ST_GeomFromText(?)");
				else
					sets.append("=?");
			}
			if (sets.length() > 0) {
				sql.append(sets).append(" WHERE _orgid=? AND time_from>=?");
				try (PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
					inx = 1;
					for (Entry<String, String> ent : attrValues.entrySet()) {
						if (isAtatchFile(ent.getKey()))
							continue;
						if ("time_to".equals(ent.getKey()))
							pstmt.setTimestamp(inx++, Timestamp.valueOf(ent.getValue().replace("T", " ")));
						else if (isPubFlag(ent.getKey()))
							pstmt.setBoolean(inx++, Boolean.parseBoolean(ent.getValue()));
						else
							pstmt.setString(inx++, ent.getValue());
					}
					pstmt.setLong(inx++, orgid);
					pstmt.setTimestamp(inx++, time);
					pstmt.executeUpdate();
				}
			}
		}

		// 時系列レイヤでない場合
		else {
			// 削除
			if (attrValues.containsKey("time_to")) {
				try (PreparedStatement pstmt = conn.prepareStatement("DELETE FROM " + layerId + " WHERE _uuid = ?")) {
					pstmt.setObject(1, uuid);
					pstmt.executeUpdate();
				}
			}

			// 削除以外
			else {
				// 最初に update を試みる
				long gid = 0;
				StringBuilder sql = new StringBuilder("UPDATE " + layerId + " SET ");
				StringBuilder sets = new StringBuilder();
				List<Object> params = new ArrayList<>();
				for (Entry<String, String> ent : attrValues.entrySet()) {
					if (isAtatchFile(ent.getKey()))
						continue;
					// カラム名のリストに追加
					append.accept(sets, ent.getKey());
					if ("the_geom".equals(ent.getKey()))
						sets.append("=ST_GeomFromText(?)");
					else
						sets.append("=?");
					// 値のリストに追加
					if (isPubFlag(ent.getKey()))
						params.add(Boolean.valueOf(ent.getValue()));
					else
						params.add(ent.getValue());
				}

				if (params.size() > 0) {
					sql.append(sets).append(",modified=now() WHERE _uuid=?");
					params.add(uuid);
					try (PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
						int inx = 1;
						for (Object value : params)
							pstmt.setObject(inx++, value);
						pstmt.executeUpdate();
					}
				}

				// gid を取得する
				try (PreparedStatement pstmt = conn.prepareStatement("SELECT gid from " + layerId + " WHERE _uuid=?")) {
					pstmt.setObject(1, uuid);
					ResultSet result = pstmt.executeQuery();
					if (result.next())
						gid = result.getLong(1);
				}

				// 0件の場合は insert
				if (gid == 0) {
					sql = new StringBuilder("INSERT INTO " + layerId + " (");
					StringBuilder cols = new StringBuilder();
					StringBuilder vals = new StringBuilder();
					params = new ArrayList<>();
					if (uuidEnabled) {
						cols.append("_uuid");
						vals.append("?");
						params.add(uuid);
					}
					for (Entry<String, String> ent : attrValues.entrySet()) {
						if (isAtatchFile(ent.getKey()))
							continue;
						// カラム名のリストに追加
						append.accept(cols, ent.getKey());
						if ("the_geom".equals(ent.getKey()))
							append.accept(vals, "ST_GeomFromText(?)");
						else
							append.accept(vals, "?");
						// 値のリストに追加
						if (isPubFlag(ent.getKey()))
							params.add(Boolean.valueOf(ent.getValue()));
						else
							params.add(ent.getValue());
					}
					// デフォルト値
					for (Entry<String, String> ent : defaultAttrValueMap.entrySet()) {
						if (!attrValues.containsKey(ent.getKey())) {
							append.accept(cols, ent.getKey());
							append.accept(vals, "?");
							params.add(ent.getValue());
						}
					}
					sql.append(cols).append(",created) VALUES (").append(vals).append(",now())");
					try (PreparedStatement pstmt = conn.prepareStatement(sql.toString(),Statement.RETURN_GENERATED_KEYS)) {
						int inx = 1;
						for (Object param : params)
							pstmt.setObject(inx++, param);
						pstmt.executeUpdate();

						// 自動生成された gid を取得
						ResultSet result = pstmt.getGeneratedKeys();
						if (result.next()) {
							gid = result.getLong("gid");
						}
					}
				}

				// 添付ファイルを追加
				for (Entry<String, String> ent : attrValues.entrySet()) {
					if (isAtatchFile(ent.getKey())) {
						addFile(loginDataDto, conn, ent.getKey(), ent.getValue(), mapId, layerId, gid, time, fileAttrIdToTitle);
					}
				}
			}
		}

		// 属性更新情報を更新する
		if (attrUpdatedEnabled && !updated.equals(ExMapDB.negativeInfinity)) {
			for (String attrId : attrValues.keySet()) {
				// 添付ファイルは除外
				if (isAtatchFile(attrId))
					continue;
				// 「削除」は attrId を null として記録する
				if ("time_to".equals(attrId))
					attrId = null;
				StringBuilder sql = new StringBuilder("UPDATE _attr_updated SET updated=? WHERE uuid=? AND layer_id = ? AND attr_id=?");
				int cnt;
				try (PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
					int inx = 1;
					pstmt.setTimestamp(inx++, updated);
					pstmt.setString(inx++, uuid.toString());
					pstmt.setString(inx++, layerId);
					pstmt.setString(inx++, attrId);
					cnt = pstmt.executeUpdate();
				}
				if (cnt == 0) {
					sql = new StringBuilder("INSERT INTO _attr_updated (layer_id, uuid, attr_id, updated) VALUES (?,?,?,?)");
					try (PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
						int inx = 1;
						pstmt.setString(inx++, layerId);
						pstmt.setString(inx++, uuid.toString());
						pstmt.setString(inx++, attrId);
						pstmt.setTimestamp(inx++, updated);
						pstmt.executeUpdate();
					}
				}
			}
		}
	}

	/**
	 * _feature_files にレコードを追加する
	 * 
	 * @param loginDataDto      TODO
	 * @param conn
	 * @param fileName
	 * @param mapId
	 * @param layerId
	 * @param orgid
	 * @param time
	 * @param fileAttrIdToTitle
	 * @throws Exception
	 */
	private void addFile_(LoginDataDto loginDataDto, Connection conn, String attrId, String fileName, Long mapId,
			String layerId, Long orgid, Timestamp time, Map<String, String> fileAttrIdToTitle) throws Exception {
		String fileTitle = fileAttrIdToTitle.get(attrId);
		String serverRootUrl = fileUploadService.getEcommapServerRootUrl();
		UserInfo userInfo = mapDB.getAuthIdUserInfo(loginDataDto.getEcomUser());
		String contentsDirUrl = ContentsFile.getContentsDirUrl(userInfo.userId, layerId);
		String fileUrl = /*serverRootUrl + */ContentsFile.getFileUrl("/map", contentsDirUrl, fileName);
		try (PreparedStatement pstmt = conn.prepareStatement("SELECT gid FROM " + layerId + " WHERE _orgid=? AND time_from>=?")) {
			pstmt.setLong(1, orgid);
			pstmt.setTimestamp(2, time);
			ResultSet result = pstmt.executeQuery();
			while (result.next()) {
				Long gid = result.getLong(1);

				// order の最大値を取得
				int order = 0;
				Statement stmt = conn.createStatement();
				String query = "SELECT max(file_order) FROM _feature_files WHERE gid=" + gid + " AND layerid='" + layerId + "'";
				try (ResultSet rs = stmt.executeQuery(query)) {
					if (rs.next())
						order = rs.getInt(1) + 1;
				}

				// insert 実行
				try (PreparedStatement _pstmt = conn.prepareStatement(
						"INSERT INTO _feature_files (gid, mid, layerid, userid, status, type, time_upload, title, url, file_order) VALUES (?,?,?,?,0,0,?,?,?,?)")) {
					int idx = 1;
					_pstmt.setLong(idx++, gid);
					_pstmt.setLong(idx++, mapId);
					_pstmt.setString(idx++, layerId);
					_pstmt.setInt(idx++, userInfo.userId);
					_pstmt.setTimestamp(idx++, time);
					_pstmt.setString(idx++, fileTitle);
					_pstmt.setString(idx++, fileUrl);
					_pstmt.setShort(idx++, (short)order);
					_pstmt.executeUpdate();
				}
			}
		}
	}

	/**
	 * _feature_files にレコードを追加する
	 * 
	 * @param loginDataDto
	 * @param conn
	 * @param attrId
	 * @param fileName
	 * @param mapId
	 * @param layerId
	 * @param gid
	 * @param time
	 * @param fileAttrIdToTitle
	 * @throws Exception
	 */
	private void addFile(LoginDataDto loginDataDto, Connection conn, String attrId, String fileName, Long mapId,
			String layerId, Long gid, Timestamp time, Map<String, String> fileAttrIdToTitle) throws Exception {
		String fileTitle = fileAttrIdToTitle.get(attrId);
		UserInfo userInfo = mapDB.getAuthIdUserInfo(loginDataDto.getEcomUser());
		String contentsDirUrl = ContentsFile.getContentsDirUrl(userInfo.userId, layerId);
		boolean delete = false;
		if (fileName.endsWith("-")) {
			delete = true;
			fileName = fileName.substring(0, fileName.length() - 1);
		}
		String fileUrl = /*serverRootUrl + */ContentsFile.getFileUrl("/map", contentsDirUrl, fileName);

		// order の最大値を取得
		int order = 0;
		Statement stmt = conn.createStatement();
		String query = "SELECT max(file_order) FROM _feature_files WHERE gid=" + gid + " AND layerid='" + layerId + "'";
		try (ResultSet rs = stmt.executeQuery(query)) {
			if (rs.next())
				order = rs.getInt(1) + 1;
		}

		// delete 実行
		try (PreparedStatement _pstmt = conn.prepareStatement(
				"DELETE FROM _feature_files WHERE gid=? AND layerid=? AND url=?")) {
			int idx = 1;
			_pstmt.setLong(idx++, gid);
			_pstmt.setString(idx++, layerId);
			_pstmt.setString(idx++, fileUrl);
			_pstmt.executeUpdate();
		}
		if (delete)
			return;

		// insert 実行
		try (PreparedStatement _pstmt = conn.prepareStatement(
				"INSERT INTO _feature_files (gid, mid, layerid, userid, status, type, time_upload, title, url, file_order) VALUES (?,?,?,?,0,0,?,?,?,?)")) {
			int idx = 1;
			_pstmt.setLong(idx++, gid);
			_pstmt.setLong(idx++, mapId);
			_pstmt.setString(idx++, layerId);
			_pstmt.setInt(idx++, userInfo.userId);
			_pstmt.setTimestamp(idx++, time);
			_pstmt.setString(idx++, fileTitle);
			_pstmt.setString(idx++, fileUrl);
			_pstmt.setShort(idx++, (short) order);
			_pstmt.executeUpdate();
		}
	}

	/**
	 * 属性ID より、添付ファイルか通常の属性かを返す
	 * 
	 * @param attrId
	 * @return
	 */
	private boolean isAtatchFile(String attrId) {
		return attrId.startsWith("file ");
	}

	/**
	 * 属性ID より、公開フラグ（_pub）か通常の属性かを返す
	 * 
	 * @param attrId
	 * @return
	 */
	private boolean isPubFlag(String attrId) {
		return attrId.equals("_pub");
	}

	/**
	 * レイヤが geojsonimport_info に登録されているか調べる
	 * 
	 * @param layerId
	 * @return
	 */
	public String layerRegistered(String layerId, long localgovInfoId) {
		LayerInfo layerInfo = mapDB.getLayerInfo(layerId);
		MapmasterInfo mapmasterInfo = mapmasterInfoService.findByLocalgovInfoId(localgovInfoId);
		Long mapId = mapmasterInfo.mapid;
		MapLayerInfo maplayerInfo = mapDB.getMapLayerInfo(mapId, layerId);
		if (layerInfo == null || maplayerInfo == null)
			return "error";

		BeanMap conditions = new BeanMap();
		switch (layerInfo.getGeometryType()) {
		case "POINT":
			conditions.put("pointlayerid", layerId);
			break;
		case "LINESTRING":
			conditions.put("linestringlayerid", layerId);
			break;
		case "POLYGON":
			conditions.put("polygonlayerid", layerId);
			break;
		case "MULTIPOINT":
			conditions.put("multipointlayerid", layerId);
			break;
		case "MULTILINESTRING":
			conditions.put("multilinestringlayerid", layerId);
			break;
		case "MULTIPOLYGON":
			conditions.put("multipolygonlayerid", layerId);
			break;
		default:
			return "error";
		}
		conditions.put("valid", true);
		List<GeojsonimportInfo> infoList = geojsonimportInfoService.findByCondition(conditions);
		if (infoList.size() == 0)
			return "false";
		return "true";
	}

	/**
	 * ログイン名を求める
	 * バックグラウンド実行で loginDataDto.getLoginName が正しく動作しないことの対応
	 * 
	 * @param loginDataDto
	 * @return
	 */
	private String getLoginName(LoginDataDto loginDataDto) {
		if (loginDataDto.isUsual() && loginDataDto.getUnitInfo() != null)
			return loginDataDto.getUnitInfo().name;
		else if (!loginDataDto.isUsual() && loginDataDto.getGroupInfo() != null)
			return loginDataDto.getGroupInfo().name;
		SaigaiTaskDBLang _lang = SaigaiTaskLangUtils.getSiteDBLang(lang.getLangCode());
		return _lang.__("System<!--2-->");
	}

	/**
	 * テーブルマスタ情報、地図レイヤ情報、地図レイヤ属性情報を追加する
	 * @param geojsonimportinfoid
	 * @param opacity 
	 * @param isAlertlayer TODO
	 * @param menuinfoid
	 */
	public void addLayerToMenu(Long geojsonimportinfoid, Long menuid, Float opacity, Boolean isAlertlayer) {
		try {
			BeanMap conditions;
			GeojsonimportInfo geojsonimportInfo = geojsonimportInfoService.findById(geojsonimportinfoid);
			List<MapmasterInfo> mapmasterInfoList = mapmasterInfoService.findByLocalgovinfoid(geojsonimportInfo.localgovinfoid);
			MapmasterInfo mapmasterInfo = mapmasterInfoList.get(0);

			// 災害取得
			/*
			TrackData trackData = trackDataService.findById(loginDataDto.getTrackdataid());
			boolean isTraining = trackData.isTraining();
			*/
			List<TrackData> trackDataList = trackDataService.findByCurrentTrackDatas(geojsonimportInfo.localgovinfoid);
			TrackData trackData = null;
			// 本番災害がない場合は訓練情報を検索
			if (trackDataList.size() == 0)
				trackDataList = trackDataService.findByCurrentTrackDatas(geojsonimportInfo.localgovinfoid, true);
			if (trackDataList.size() > 0)
				trackData = trackDataList.get(0);
			if (trackData == null)
				return;
			boolean isTraining = trackData.isTraining();

			// メニューID が指定されている場合（新規追加）
			List<Long> menuinfoidList = new ArrayList<>();
			if (menuid != null) {
				menuinfoidList.add(menuid);
			}
			// この SIP4D-ZIP を表示しているメニュー情報ID の一覧を取得（定期更新）
			else {
				// 設定されているレイヤID を１つ取り出す
				String layerId = /*geojsonimportInfo.grouplayerid*/null;
				if (layerId == null) {
					for (int i = 0; i < GEOMETRY_TYPES.length; i++)
						if ((layerId = geojsonimportInfo.getLayerId(GEOMETRY_TYPES[i])) != null)
							break;
				}
				// このレイヤID を使用しているメニューIDの一覧を作成
				if (layerId != null) {
					conditions = new BeanMap();
					if (isTraining)
						conditions.put(MaplayerInfoNames.tablemasterInfo().traininglayerid().toString(), layerId);
					else
						conditions.put(MaplayerInfoNames.tablemasterInfo().layerid().toString(), layerId);
					List<MaplayerInfo> maplayerInfoList = maplayerInfoService.findByCondition(conditions, null, null, null, null);
					for (MaplayerInfo maplayerInfo : maplayerInfoList) {
						menuinfoidList.add(maplayerInfo.menuinfoid);
					}
				}
			}

			// 全レイヤで実行
			for (int i = -1/*0*/; i < GEOMETRY_TYPES.length; i++) {
				String layerId;
				String geomType;
				// グループレイヤID
				if (i < 0) {
					layerId = geojsonimportInfo.grouplayerid;
					geomType = null;
				}
				// ジオメトリタイプごとのレイヤID
				else {
					geomType = GEOMETRY_TYPES[i];
					layerId = geojsonimportInfo.getLayerId(geomType);
				}
				if (layerId == null)
					continue;
				LayerInfo layerInfo = mapDB.getLayerInfo(layerId);

				// テーブルマスタ情報を検索
				conditions = new BeanMap();
				conditions.put(TablemasterInfoNames.mapmasterinfoid().toString(), mapmasterInfo.id);
				if (isTraining)
					conditions.put(TablemasterInfoNames.traininglayerid().toString(), layerId);
				else
					conditions.put(TablemasterInfoNames.layerid().toString(), layerId);
				List<TablemasterInfo> tablemasterInfoList = tablemasterInfoService.findByCondition(conditions);
				TablemasterInfo tablemasterInfo = null;
				// テーブルマスタ情報を更新
				if (tablemasterInfoList.size() > 0) {
					tablemasterInfo = tablemasterInfoList.get(0);
					tablemasterInfo.name = layerInfo.name;
					if (isAlertlayer != null)
						tablemasterInfo.alertarea = isAlertlayer;
					tablemasterInfoService.update(tablemasterInfo);
				}
				// テーブルマスタ情報を追加
				else {
					tablemasterInfo = new TablemasterInfo();
					setBooleanNullToFalse(tablemasterInfo);
					tablemasterInfo.mapmasterinfoid = mapmasterInfo.id;
					tablemasterInfo.imported = true;
					if (geomType != null)
						tablemasterInfo.geometrytype = geomType.toUpperCase();
					tablemasterInfo.mgrsdigit = 4;
					tablemasterInfo.paging = true;
					tablemasterInfo.copy = 1;
					tablemasterInfo.name = layerInfo.name;
					tablemasterInfo.aiflagtype = 0;
					if (isTraining) {
						tablemasterInfo.traininglayerid = layerId;
						tablemasterInfo.trainingtablename = layerId;
					}
					else {
						tablemasterInfo.layerid = layerId;
						tablemasterInfo.tablename = layerId;
					}
					tablemasterInfo.alertarea = isAlertlayer != null && isAlertlayer;
					tablemasterInfoService.insert(tablemasterInfo);

					// 記録テーブル情報を追加
					TracktableInfo tracktableInfo = new TracktableInfo();
					setBooleanNullToFalse(tracktableInfo);
					tracktableInfo.tablemasterinfoid = tablemasterInfo.id;
					tracktableInfo.layerid = layerId;
					tracktableInfo.tablename = layerId;
					if (trackData != null)
						tracktableInfo.trackmapinfoid = trackData.trackmapinfoid;
					tracktableInfoService.insert(tracktableInfo);
				}

				for (Long menuinfoid : menuinfoidList) {
				
					// 地図レイヤ情報を検索
					conditions = new BeanMap();
					conditions.put(MaplayerInfoNames.menuinfoid().toString(), menuinfoid);
					conditions.put(MaplayerInfoNames.tablemasterinfoid().toString(), tablemasterInfo.id);
					List<MaplayerInfo> maplayerInfoList = maplayerInfoService.findByCondition(conditions);
					// 地図レイヤ情報を更新
					MaplayerInfo maplayerInfo = null;
					if (maplayerInfoList.size() > 0) {
						maplayerInfo = maplayerInfoList.get(0);
						maplayerInfo.opacity = opacity;
						maplayerInfoService.update(maplayerInfo);
					}
					// 地図レイヤ情報追加
					else {
						maplayerInfo = new MaplayerInfo();
						setBooleanNullToFalse(maplayerInfo);
						maplayerInfo.menuinfoid = menuinfoid;
						maplayerInfo.tablemasterinfoid = tablemasterInfo.id;
						//maplayerInfo.tablemasterInfo = tablemasterInfo;
						maplayerInfo.valid = true;
						maplayerInfo.visible = true;
						maplayerInfo.editable = true;
						maplayerInfo.searchable = true;
						maplayerInfo.opacity = opacity;
						conditions = new BeanMap();
						conditions.put(MaplayerInfoNames.menuinfoid().toString(), menuinfoid);
						maplayerInfo.disporder = maplayerInfoService.getLargestDisporder(conditions) + 10;
						maplayerInfoService.insert(maplayerInfo);
					}
	
					// 地図レイヤ属性情報作成
					conditions = new BeanMap();
					conditions.put(MaplayerattrInfoNames.maplayerinfoid().toString(), maplayerInfo.id);
					for (AttrInfo attrInfo : layerInfo.getAttrIterable()) {
						if (RESERVED_ATTRID.contains(attrInfo.attrId))
							continue;

						// 地図レイヤ属性情報を検索
						conditions.put(MaplayerattrInfoNames.attrid().toString(), attrInfo.attrId);
						List<MaplayerattrInfo> mapLayerAttrInfoList = maplayerattrInfoService.findByCondition(conditions);
						MaplayerattrInfo maplayerattrInfo = null;
						// 地図レイヤ属性情報を更新
						if (mapLayerAttrInfoList.size() > 0) {
							maplayerattrInfo = mapLayerAttrInfoList.get(0);
							if (!maplayerattrInfo.name.equals(attrInfo.name)) {
								maplayerattrInfo.name = attrInfo.name;
								maplayerattrInfoService.update(maplayerattrInfo);
							}
						}
						// 地図レイヤ属性情報を追加
						else {
							maplayerattrInfo = new MaplayerattrInfo();
							setBooleanNullToFalse(maplayerattrInfo);
							maplayerattrInfo.maplayerinfoid = maplayerInfo.id;
							maplayerattrInfo.attrid = attrInfo.attrId;
							maplayerattrInfo.name = attrInfo.name;
							maplayerattrInfo.editable = true;
							conditions = new BeanMap();
							conditions.put(MaplayerattrInfoNames.maplayerinfoid().toString(), maplayerInfo.id);
							maplayerattrInfo.disporder = maplayerattrInfoService.getLargestDisporder(conditions) + 10;
							maplayerattrInfoService.insert(maplayerattrInfo);
						}
					}
				}
			}

		} catch (Exception e) {
			logger.error("GeojsonImportService#addLayerToMenu: ", e);
			throw e;
		}
	}

	/**
	 * boolean 型の null を false に設定する
	 * @throws Exception 
	 */
	private void setBooleanNullToFalse(Object object) {
		Field[] fields = object.getClass().getDeclaredFields();
		for (Field field : fields) {
			try {
				if (field.getType() == Boolean.class && field.get(object) == null)
					field.set(object, Boolean.valueOf(false));
			} catch (IllegalArgumentException | IllegalAccessException e) {
			}
		}
	}

}
