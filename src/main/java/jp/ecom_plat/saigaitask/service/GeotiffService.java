package jp.ecom_plat.saigaitask.service;

import java.awt.image.RenderedImage;
import java.io.File;
import java.io.IOException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;

import jakarta.annotation.Resource;

import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.apache.tomcat.util.buf.StringUtils;
import org.geotools.coverage.grid.GridCoverage2D;
import org.geotools.gce.geotiff.GeoTiffReader;
import org.geotools.referencing.CRS;
import org.geotools.referencing.crs.DefaultGeographicCRS;
import org.geotools.geometry.jts.ReferencedEnvelope;
import org.geotools.api.referencing.crs.CoordinateReferenceSystem;
import org.seasar.framework.util.StringUtil;
import org.locationtech.jts.geom.Envelope;

import jp.ecom_plat.saigaitask.action.ServiceException;
import jp.ecom_plat.saigaitask.action.page.map.IndexAction;
import jp.ecom_plat.saigaitask.dto.LoginDataDto;
import jp.ecom_plat.saigaitask.entity.db.AlarmmessageData;
import jp.ecom_plat.saigaitask.entity.db.GeotifflayerInfo;
import jp.ecom_plat.saigaitask.form.page.map.MapApiForm;
import jp.ecom_plat.saigaitask.service.db.AlarmmessageDataService;
import jp.ecom_plat.saigaitask.service.db.GeotifflayerInfoService;
import jp.ecom_plat.saigaitask.util.Config;
import jp.ecom_plat.saigaitask.util.FileUtil;
import jp.ecom_plat.saigaitask.util.SaigaiTaskDBLang;
import jp.ecom_plat.saigaitask.util.SaigaiTaskLangUtils;
import jp.ecom_plat.saigaitask.util.SpringContext;
import jp.ecom_plat.saigaitask.util.TimeUtil;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;

/**
 * GeoTIFFレイヤ情報の関連サービス
 * GeoTIFFからXYZタイルを作成するなど
 */
@org.springframework.stereotype.Service
public class GeotiffService extends BaseService {
	
	Logger logger = LogManager.getLogger(GeotiffService.class);

	@Resource protected FileService fileService;
	@Resource protected GeotifflayerInfoService geotifflayerInfoService;
	@Resource protected AsyncService asyncService;
	@Resource protected AlarmmessageDataService alarmmessageDataService;

	/**
	 * XYZタイル生成Future管理Map
	 */
	public static Map<Long, Future<Boolean>> futureMap = new HashMap<>();

	
	/**
	 * TIFFファイルをアップロードするディレクトリを取得
	 * アップロードディレクトリは WEB-INF/data/自治体ID/raster/YYYY/MM/DD
	 * @return
	 */
	public File getUploadDir(long localgovinfoid) {
		// アップロードディレクトリは WEB-INF/data/自治体ID/raster/YYYY/MM/DD
		File uploadRasterDir = fileService.getFileOnLocalgovDataDir(localgovinfoid, FileService.RASTER_DIR);
		File uploadDir = fileService.getFileOnYearMonthDate(uploadRasterDir, new Date());
		return uploadDir;
	}

	/**
	 * GeoTIFFファイルからBBOX・解像度などを取得できればGeoTIFFレイヤ情報を作成してDBに登録する。
	 * @param loginDataDto
	 * @param tiffFile
	 * @param originalFilename
	 * @param layerName
	 * @return DBに登録できた場合はGeotifflayerInfo
	 */
	public GeotifflayerInfo upsertGeotifflayerInfo(GeotifflayerInfo geotifflayerInfo, LoginDataDto loginDataDto, File tiffFile, String originalFilename, String layerName) {
		// 登録自治体と災害ID
		geotifflayerInfo.localgovinfoid = loginDataDto.getLocalgovinfoid();
		geotifflayerInfo.trackdataid = loginDataDto.getTrackdataid();

		// レイヤ名称は、指定されていなければファイル名にする
		geotifflayerInfo.name = layerName;
		if(StringUtil.isEmpty(geotifflayerInfo.name)) {
			geotifflayerInfo.name = originalFilename;
		}
		// オリジナルファイル名称
		geotifflayerInfo.filename = originalFilename;
		// 相対パスとする
		String relativeFilePath = fileService.getFileRealRelativePath(tiffFile);
		geotifflayerInfo.filepath = relativeFilePath;

		// タイル未作成
		geotifflayerInfo.tilestatus = GeotifflayerInfo.TILESTATUS_NONE;

		// SIP4D未登録
		geotifflayerInfo.sip4dstatus = GeotifflayerInfo.SIP4DSTATUS_NONE;

		// 登録日時
		geotifflayerInfo.registtime = new Timestamp(System.currentTimeMillis());

		// 表示順は初期は空欄
		//geotifflayerInfo.disporder // 未使用
		geotifflayerInfo.valid = true;
		geotifflayerInfo.deleted = false;

		// GeoTIFFファイルをロードする
		try {
			GeoTiffReader reader = new GeoTiffReader(tiffFile);
			logger.debug("start load "+tiffFile.getPath());

			// 座標系、範囲情報
			GridCoverage2D coverage = (GridCoverage2D) reader.read(null);
			CoordinateReferenceSystem crs = coverage.getCoordinateReferenceSystem2D();
			System.out.println("CRS: "+crs.getName().getCode()); // CRS: WGS 84 / UTM zone 17N
		    Integer epsg = CRS.lookupEpsgCode(crs, false);
			System.out.println("EPSG: "+epsg); // 32617
			//Envelope env = coverage.getEnvelope();
			ReferencedEnvelope env = new ReferencedEnvelope(coverage.getEnvelope2D());

			
			if(epsg==null) {
				throw new ServiceException(lang.__("Unable to read due to unknown coordinate system.")
						+" CRS: "+crs.getName().getCode()
						+" EPSG: "+epsg);
			}

			// 範囲情報（緯度経度）
			ReferencedEnvelope env4326 = env.transform(DefaultGeographicCRS.WGS84, true);
			geotifflayerInfo.bbox = env4326.getMinX() + "," + env4326.getMinY() + "," +
			                         env4326.getMaxX() + "," + env4326.getMaxY();

			// XYZタイルはメルカトル（EPSG:3857）になるので、
			// 範囲情報をEPSG:3857に座標変換する
			CoordinateReferenceSystem crs3857 = CRS.decode("EPSG:3857", /*longitudeFirst*/true);
			ReferencedEnvelope env3857 = env.transform(crs3857, true);

			// image size
			RenderedImage image = coverage.getRenderedImage();
			int size_w = image.getWidth();
			int size_h = image.getHeight();

			// @see OpenGIS Envelope
			// https://docs.geotools.org/stable/userguide/library/main/envelope.html
			double xMin = env3857.getMinimum(0);
			double yMin = env3857.getMinimum(1);
			double xMax = env3857.getMaximum(0);
			double yMax = env3857.getMaximum(1);

			// 1ピクセル辺りの解像度を計算
			double xReso = (double) ((xMax-xMin)/size_w);
			double yReso = (double) ((yMax-yMin)/size_h);

			// EPSG:3857のズームレベル計算式
			// Math.log2(156543.03392804097 / 解像度)
			// Math.log2(x) = Math.log(x) / Math.log(2)

			// 八捨九入でズームレベルを求める。
			// Math.round(val - 0.4)
			// 10.1 - 10.8 は切り捨ててズームレベル10とする。
			// 10.9        は切り上げでズームレベル11とする。

			// X/Yの両方で解像度からズームレベルを求める
			long xZoom = Math.round((Math.log(156543.03392804097/xReso)/Math.log(2)) - 0.4);
			long yZoom = Math.round((Math.log(156543.03392804097/yReso)/Math.log(2)) - 0.4);
			logger.debug("xZoom: "+xZoom);
			logger.debug("yZoom: "+yZoom);

			// eコミマップでは最大ズームレベルは21
			// Open-Xedgeは最大で28
			// 最大ズームレベルは一旦、eコミマップの21に合わせる
			final long MAX_ZOOM = 21L;
			logger.debug("maxZoom: "+MAX_ZOOM);

			// ズームレベルが小さい方に合わせる
			geotifflayerInfo.minzoom = 0;
			geotifflayerInfo.maxzoom = (int) Math.min(Math.min(xZoom, yZoom), MAX_ZOOM);
			logger.debug("minzoom: "+geotifflayerInfo.minzoom);
			logger.debug("maxzoom: "+geotifflayerInfo.maxzoom);
			
			logger.debug("end load "+tiffFile.getPath());
			
		} catch(Exception e) {
			// エラー時はアップロードファイルを削除する
			if(tiffFile.exists()) {
				tiffFile.delete();
			}
			throw new ServiceException(lang.__("Unable to read GeoTIFF file.")+e.getMessage(), e);
		}

		// データベースに保存
		if(geotifflayerInfo.id==null) {
			geotifflayerInfoService.insert(geotifflayerInfo);
		}
		else {
			geotifflayerInfoService.update(geotifflayerInfo);
		}
		logger.debug(geotifflayerInfo.id);
		logger.debug(geotifflayerInfo.name);
		logger.debug(geotifflayerInfo.filepath);

		return geotifflayerInfo;
	}

	/**
	 * 指定したGeoTIFFレイヤ情報のXYZタイルのルートディレクトリを取得
	 * @param geotifflayerinfoid
	 * @return
	 */
	public String getXYZDirPath(Long geotifflayerinfoid) {
		String GEOTIFF_XYZ_DIR = Config.getString("GEOTIFF_XYZ_DIR", "/var/www/html/xyz/geotifflayer");
		return GEOTIFF_XYZ_DIR+"/"+geotifflayerinfoid;
	}

	/**
	 * 指定したGeoTIFFレイヤ情報のXYZタイルのルートディレクトリを取得
	 * @param geotifflayerinfoid
	 * @return
	 */
	public String getXYZUrl(Long geotifflayerinfoid) {
		String DEFAULT_GEOTIFF_XYZ_URL = Config.getEcommapURL()+"xyz/geotifflayer";
		String GEOTIFF_XYZ_URL = Config.getString("GEOTIFF_XYZ_URL", DEFAULT_GEOTIFF_XYZ_URL);
		return GEOTIFF_XYZ_URL+"/"+geotifflayerinfoid+"/${z}/${x}/${y}.png";
	}

	/**
	 * XYZタイルを作成プロセスを起動する
	 * @param geotifflayerInfo
	 */
	public void startCreateXYZTileProcess(GeotifflayerInfo geotifflayerInfo) {

		synchronized(futureMap) {
			// 実行中か確認
			Future<Boolean> future = futureMap.get(geotifflayerInfo.id);
			if(future!=null) {
				throw new ServiceException(lang.__("XYZ tile generation is in progress."));
			}

			boolean isWindows = System.getProperty("os.name").indexOf("Windows") != -1;
			if(isWindows) {
				// Windows はサポートしないので、実行無視する
				return; // ※Windowsで非同期実行の動作確認をしたい場合はこのreturnをコメントアウトすること。
			}
			
			// タイルステータス更新（実行中）
			updateTileStatus(geotifflayerInfo.id, GeotifflayerInfo.TILESTATUS_WIP); 

			// 別スレッドで使用する lang をここで取得する
			SaigaiTaskDBLang lang = SaigaiTaskLangUtils.getSessionLang();

			// タイル生成ジョブを非同期実行
			future = asyncService.execute(new Callable<Boolean>() {
				@Override
				public Boolean call()  {
					 try {
						String outputpath = getXYZDirPath(geotifflayerInfo.id);

						File tiffFile = fileService.getFileBy(geotifflayerInfo.filepath);

						// @see https://gdal.org/programs/gdal2tiles.html
						// Usage: gdal2tiles.py [options] input_file [output]
						// @cmd gdal2tiles.py -z1-21 --xyz inputfile.tif outputpath
						
						List<String> commands = new ArrayList<>();
						commands.add(Config.getString("GEOTIFF_GDAL2TILES", "gdal2tiles.py"));
						// [options]

						// Zoom levels to render (format:’2-5’, ‘10-‘ or ‘10’).
						commands.add("-z"+geotifflayerInfo.minzoom+"-"+geotifflayerInfo.maxzoom);

						// デフォルトのプロセス数はCPUコア数の半分とした。
						// Number of parallel processes to use for tiling, to speed-up the computation.
						int cores = Runtime.getRuntime().availableProcessors();
						String defaultValue = 1<cores ? String.valueOf((int)cores/2) : "1";
						commands.add("--processes="+Config.getString("GEOTIFF_XYZTILE_PROCESSES", defaultValue));
						// Generate XYZ tiles (OSM Slippy Map standard) instead of TMS.
						// In the default mode (TMS), tiles at y=0 are the southern-most tiles,
						// whereas in XYZ mode (used by OGC WMTS too), tiles at y=0 are the northern-most tiles.
						commands.add("--xyz");
						// input_file
						commands.add(tiffFile.getPath());
						// [output]
						commands.add(outputpath);
						
						String encoding = "UTF-8";

						boolean isWindows = System.getProperty("os.name").indexOf("Windows") != -1;
						if(isWindows) {
							// Windows のgdal2tilesはサポートしない
							// 代わりに非同期実行の動作確認用コマンドをセットする

							// gdal2tilesコマンドを一旦クリア
							commands.clear();
							// テスト用で30秒スリープさせる
							int sleepSec = 30;
							commands.add("cmd");
							commands.add("/c");
							// スリープコマンド（pingで代用）
							String cmd = "ping 127.0.0.1 -n "+sleepSec+" > nul";
							// 成功用コマンド
							cmd += " & echo Sleep "+sleepSec;
							// 失敗用コマンド(exitValue=1)
							//cmd += " & DIR /0 2>NUL";
							commands.add(cmd);

							// 文字コードはSJIS
							encoding = "SJIS";
						}
						Map<String, String> environment = new HashMap<>();

						// コマンド実行
						logger.info("process start[GeotifflayerInfo.id="+geotifflayerInfo.id+"] : "+StringUtils.join(commands, ' '));
						ProcessBuilder pb = new ProcessBuilder(commands);
						pb.environment().putAll(environment);

						Process p = null;
						String stderr = null;
						try {
							p = pb.start();
							//int timeout = 60;
							//boolean isTimeout = !p.waitFor(timeout, TimeUnit.SECONDS);
							//logger.info("コマンド実行"+(p.exitValue()==0?"OK":"NG"));
							//if(isTimeout) logger.warn("コマンド実行がタイムアウトしました。");
							int exitValue = p.waitFor();
							logger.debug("gdal2tiles process exitValue: "+exitValue+" "+(exitValue==0?"OK":"NG"));
							String stdout = IOUtils.toString(p.getInputStream(), encoding);
							stderr = IOUtils.toString(p.getErrorStream(), encoding);
							if(StringUtil.isNotEmpty(stdout)) logger.info(stdout);
							if(StringUtil.isNotEmpty(stderr)) logger.error(stderr);
							if(p.exitValue()==0) {
								// タイルステータス更新
								updateTileStatus(geotifflayerInfo.id, GeotifflayerInfo.TILESTATUS_DONE);

								// アラート表示
								AlarmmessageData alarm = new AlarmmessageData();
								alarm.trackdataid = geotifflayerInfo.trackdataid;
								alarm.sendgroupid = 0L;
								alarm.groupid = 0L; // 宛先（班）
								alarm.localgovinfoid = geotifflayerInfo.localgovinfoid;
								alarm.showmessage = true;
								alarm.duration = 0;
								alarm.registtime = new Timestamp(System.currentTimeMillis());
								alarm.deleted = false;
								alarm.noticeto = "";
								alarm.message = lang.__("You can now display \"{0}\" on the map.\n You can add it from the GeoTIFF layer list of the map add button.\n If already been added, reload the map screen.", geotifflayerInfo.name);
								alarm.messagetype = "information";
								alarmmessageDataService.insert(alarm);

								return true;
							}
						} catch (/*IOException | InterruptedException*/ Exception e) {
							// プロセス起動失敗や、プロセス実行中にジョブがキャンセルされた場合
							// プロセス実行中なら強制停止する
							if(p.isAlive()) p.destroy();
							stderr = e.getMessage();
							logger.error("startCreateXYZTileProcess error", e);
						}

						// タイルステータス更新
						updateTileStatus(geotifflayerInfo.id, GeotifflayerInfo.TILESTATUS_ERROR);

						// エラーメッセージ表示
						String msg = lang.__("An error occurred during the XYZ tile creation process.")
								+" GeotifflayerInfo.id="+geotifflayerInfo.id
								+" "+stderr;
						logger.error(msg);
						//throw new ServiceException(msg);
						return false;
					} finally {
						// XYZタイル生成Future管理Mapから削除
						futureMap.remove(geotifflayerInfo.id);
					}
				}
			});
			// XYZタイル生成Future管理Mapに登録
			futureMap.put(geotifflayerInfo.id, future);
		}
	}

	/**
	 * XYZタイル変換処理を停止する
	 * @param geotifflayerInfo
	 */
	public void stopCreateXYZTileProcess(long geotifflayerinfoid) {
		synchronized(futureMap) {
			// 実行中か確認
			Future<Boolean> future = futureMap.get(geotifflayerinfoid);
			if(future!=null) {
				logger.info(lang.__("Cancels the XYZ tile conversion process."));
				future.cancel(true);
			}
		}
	}

	/**
	 * タイルステータス更新
	 * @param geotifflayerInfo
	 * @param tilestatus
	 */
	public void updateTileStatus(long geotifflayerinfoid, int tilestatus) {
		// Tomcat停止時で作成エラーとなった場合はDBに保存できないので、ログに残しておく
		// DB上は作成中のままとなるので、ユーザの方でタイル再作成をしてもらう必要あり。
		logger.info("geotifflayerinfo.id="+geotifflayerinfoid+" tilestatus="+tilestatus);

		// データを取得しなおす
		GeotifflayerInfo geotifflayerInfo = geotifflayerInfoService.findById(geotifflayerinfoid);
		geotifflayerInfo.tilestatus = tilestatus;
		// 作業開始時刻と、作業終了時刻
		if(tilestatus==GeotifflayerInfo.TILESTATUS_WIP ||
				tilestatus==GeotifflayerInfo.TILESTATUS_DONE) {
			geotifflayerInfo.tilecreated = new Timestamp(System.currentTimeMillis());
		}
		geotifflayerInfoService.updateOnlyTilestatus(geotifflayerInfo);
	}

	/**
	 * 地図追加を行う。
	 * @param geotifflayerInfo
	 * @param state
	 *               追加しない：remove
	 *               この地図に追加：add
	 *               全ての地図に追加：add-all
	 * @param layeropacity 透過度
	 * @param menuinfoid 「この地図に追加：add」の場合は必要
	 */
	public void updateSessionMetadata(GeotifflayerInfo geotifflayerInfo, String state, Double layeropacity, Long menuinfoid) {
		JSONArray records = new JSONArray();
		JSONObject record = new JSONObject();
		// メタデータIDを「geotifflayerinfo<ID>」とする。
		record.put("metadataid", "geotifflayerinfo"+geotifflayerInfo.id);
		record.put("geotifflayerinfoid", geotifflayerInfo.id); // GeoTIFFレイヤ情報ID
		record.put("menuinfoid", menuinfoid);
		record.put("state", state);
		record.put("visible", true);
		record.put("closed", true);
		record.put("userUpdateTime", TimeUtil.iso8601Formatter.format(new Date()));
		record.put("name", geotifflayerInfo.name);
		String xyzUrl = getXYZUrl(geotifflayerInfo.id);
		record.put("wmsurl", xyzUrl);
		record.put("layeropacity", layeropacity==null?1:layeropacity);
		records.add(record);
		
		IndexAction indexAction = SpringContext.getApplicationContext().getBean(IndexAction.class);
		MapApiForm mapApiForm = new MapApiForm();
		mapApiForm.records  = records.toString();
		indexAction.sessionMetadata(/*model*/null, mapApiForm);
	}
	
	/**
	 * GeoTIFFレイヤ情報を削除する際にファイル削除などを行う。
	 * @param geotifflayerInfo
	 * @return
	 */
	public boolean delete(long geotifflayerinfoid) {
		//・GeoTIFFレイヤ情報は論理削除とする
		//→地図からレイヤを削除する
		//→SIP4D-ZIPアップロードが無効化される
		GeotifflayerInfo geotifflayerInfo = geotifflayerInfoService.findById(geotifflayerinfoid);
		geotifflayerInfo.deleted = true;
		geotifflayerInfoService.updateWithoutTilestatus(geotifflayerInfo);

		// TIFF画像は削除する
		deleteTiffFile(geotifflayerInfo);

		// ・XYZタイル画像は削除する
		deleteXYZTile(geotifflayerInfo);

		// ・CKANにアップロードしたメタデータを削除する
		//→削除は不要。（CKAN連携は登録・更新のみ）
		return true;
	}

	public boolean deleteTiffFile(GeotifflayerInfo geotifflayerInfo) {
		File tiffFile = fileService.getFileBy(geotifflayerInfo.filepath);
		if(tiffFile.exists()) {
			boolean ret = tiffFile.delete();
			if(!ret) logger.warn("Failed to delete file: "+tiffFile.getPath());

			// 年月日フォルダも削除する
			File dir = tiffFile.getParentFile();
			while(dir!=null && dir.exists()) {
				File[] files = dir.listFiles();

				// ファイル残っているディレクトリは削除しない
				if(0<files.length) {
					break;
				}

				// ファイルが無ければディレクトリ削除
				ret = dir.delete();
				if(!ret) logger.warn("Failed to delete dir: "+dir.getPath());
				dir = dir.getParentFile();
			}
		}
		return !tiffFile.exists();
	}

	public boolean deleteXYZTile(GeotifflayerInfo geotifflayerInfo) {
		File xyzDir = new File(getXYZDirPath(geotifflayerInfo.id));
		if(xyzDir.exists()) {
			FileUtil.dirDelete(xyzDir);
		}
		return !xyzDir.exists();
	}
}
