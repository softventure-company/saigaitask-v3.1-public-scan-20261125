package jp.ecom_plat.saigaitask.service;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.KeyStore;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import jakarta.annotation.Resource;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

import jp.ecom_plat.saigaitask.dto.LoginDataDto;
import jp.ecom_plat.saigaitask.entity.db.GeojsonimportInfo;
import jp.ecom_plat.saigaitask.entity.db.SoboatomfeedInfo;
import jp.ecom_plat.saigaitask.entity.db.SoboauthInfo;
import jp.ecom_plat.saigaitask.entity.db.TrackData;
import jp.ecom_plat.saigaitask.service.GeojsonImportService.TimerTask;
import jp.ecom_plat.saigaitask.service.db.GeojsonimportInfoService;
import jp.ecom_plat.saigaitask.service.db.SoboatomfeedInfoService;
import jp.ecom_plat.saigaitask.service.db.TrackDataService;
import jp.ecom_plat.saigaitask.util.SaigaiTaskDBLang;
import jp.ecom_plat.saigaitask.util.SoboUtil;
import jp.ecom_plat.saigaitask.util.SoboUtil.AtomFeed;
import net.schmizz.sshj.SSHClient;
import net.schmizz.sshj.sftp.FileAttributes;
import net.schmizz.sshj.sftp.RemoteFile;
import net.schmizz.sshj.sftp.SFTPClient;
import net.schmizz.sshj.transport.verification.PromiscuousVerifier;
import net.schmizz.sshj.userauth.keyprovider.KeyProvider;

/**
 * 
 */
@org.springframework.stereotype.Service
public class SoboImportService {
	private Logger logger = Logger.getLogger(this.getClass());
	
	@Resource
	protected SaigaiTaskDBLang lang;
	@Resource
	protected TrackDataService trackDataService;
	@Resource
	protected GeojsonimportInfoService geojsonimportInfoService;
	@Resource
	protected GeojsonImportService geojsonImportService;
	@Resource
	protected SoboatomfeedInfoService soboatomfeedInfoService;

	/**
	 * クラス内部で使用する Exception
	 */
	protected class SoboImportException extends RuntimeException {
		private static final long serialVersionUID = 1L;
		protected SoboImportException(String msg) {
			super(msg);
		}
		protected SoboImportException(String msg, Exception e) {
			super(msg, e);
		}
	}
	
	/**
	 * タイマーにより定期的に実行される処理
	 */
	public void exec() {

		// 現在起動中でない災害の GeoJSON 取込設定を削除する
		geojsonimportInfoService.deleteNotCurrentDisaster(new Integer[] { GeojsonImportService.FORMAT_ATOMFEED });

		for (GeojsonimportInfo geojsonimportInfo : geojsonimportInfoService.findAll()) {
			if (geojsonimportInfo.getValid() && geojsonimportInfo.format == GeojsonImportService.FORMAT_ATOMFEED) {
				try {
					processEntry(geojsonimportInfo, true);
					geojsonImportService.addLayerToMenu(geojsonimportInfo.id, null, null, false);
				} catch (Exception e) {
				}
			}
		}
	}

	/**
	 * 初回実行（「地図追加」より）
	 * @param geojsonimportInfo
	 * @throws Exception
	 */
	public void reschedule(GeojsonimportInfo geojsonimportInfo, Long menuid, Float opacity) throws Exception {
		geojsonimportInfo = geojsonimportInfoService.findById(geojsonimportInfo.id);
		processEntry(geojsonimportInfo, false);
		geojsonImportService.addLayerToMenu(geojsonimportInfo.id, menuid, opacity, false);
	}

	/**
	 * entry １つの処理を行う
	 * @param geojsonimportInfo
	 * @param background
	 * @throws Exception
	 */
	protected void processEntry(GeojsonimportInfo geojsonimportInfo, boolean background) throws Exception {

		// 本番災害がない場合は訓練情報を検索
		TrackData trackData = null;
		List<TrackData> trackDataList = trackDataService.findByCurrentTrackDatas(geojsonimportInfo.localgovinfoid);
		if (trackDataList.size() == 0)
			trackDataList = trackDataService.findByCurrentTrackDatas(geojsonimportInfo.localgovinfoid, true);
		if (trackDataList.size() > 0) {
			trackData = trackDataList.get(0);
		}

		// 災害がない場合は何もしない
		if (trackDataList.size() == 0)
			return;

		// バックグラウンド処理用に loginDataDto を用意する
		LoginDataDto loginDataDto = new LoginDataDto();
		loginDataDto.setLocalgovinfoid(geojsonimportInfo.localgovinfoid);
		loginDataDto.setTrackdataid(trackData == null ? 0 : trackData.getId());

		try {

			// 情報日時を比較する
			String urls = geojsonimportInfo.getUrl();
			if (urls == null)
				return;
			String informationDate = geojsonimportInfo.getInformationdate();
			boolean modified = urls != null && (informationDate == null || !informationDate.equals(geojsonimportInfo.getLastmodified()));

			// ファイルの更新時刻が前回と異なる場合
			if (modified) {
				logger.info("sobo import start");
				TimerTask timerTask = geojsonImportService.new TimerTask(geojsonimportInfo, null, false);

				// 情報日時（ローカル時刻）をパーズする
				DateFormat format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
				Date date = informationDate != null ? format.parse(informationDate) : null;

				// 複数の URL を順に試す
				Boolean wasSip4dzip = null;
				for (String url : urls.split(",")) {

					// 拡張子をチェック
					String suffix = url.substring(url.lastIndexOf(".") + 1).toUpperCase();
					if (!"ZIP".equals(suffix))
						throw new SoboImportException(lang.__("Unsupported file format."));

					try {
						// Downloader インスタンスを取得する
						SoboatomfeedInfo soboatomfeedInfo = soboatomfeedInfoService.findById(SoboUtil.getAtomfeedInfoId(geojsonimportInfo.resourceid));
						Downloader downloader = getDownloaderByUrl(soboatomfeedInfo, url);

						// リクエストを送出する
						downloader.sendRequest();

						// ZIP ファイルの処理
						wasSip4dzip = processZip(downloader, date, trackData.id, loginDataDto, geojsonimportInfo, timerTask);
						break;

					} catch (Exception e) {
						logger.warn("", e);
						// 失敗した場合は別の URL を試す
					}
				}
				
				if (wasSip4dzip == null)
					throw new SoboImportException(lang.__("SOBO import failed."));

				// SIP4D-ZIP 以外の場合
				if (!wasSip4dzip)
					throw new SoboImportException(lang.__("Unsupported file format."));

				//　情報日時を保存する
				geojsonimportInfoService.updateLastmodified(geojsonimportInfo.id, informationDate, trackData.id);
				logger.info("sobo import end");
			}

			// エラーがなければ errorMap から削除
			synchronized(geojsonImportService.errorMap) {
				geojsonImportService.errorMap.remove(geojsonimportInfo.getLocalgovinfoid());
			}

		} catch (Exception e) {

			// errorMap に追加
			if (background) {
				String error = e instanceof SoboImportException ? e.getMessage() : e.toString();
				JSONObject json = new JSONObject();
				try {
					json.put("error", error);
					json.put("infoid", geojsonimportInfo.getId());
					json.put("flag", geojsonimportInfo.getFlag());
					synchronized(geojsonImportService.errorMap) {
						geojsonImportService.errorMap.put(geojsonimportInfo.getLocalgovinfoid(), json);
					}
				} catch (JSONException e1) {
				}
				logger.error(error, e);
			}

			// フォアグラウンド処理のエラーを画面に通知する
			else {
				throw e;
			}
		}
	}

	/**
	 * ZIP ファイルの処理
	 * @param fileMap
	 * @param downloader
	 * @param date
	 * @param trackdataid
	 * @param loginDataDto
	 * @param geojsonimportInfo
	 * @param timerTask
	 * @return
	 * @throws Exception
	 */
	private boolean processZip(Downloader downloader, Date date, Long trackdataid,
			LoginDataDto loginDataDto, GeojsonimportInfo geojsonimportInfo, TimerTask timerTask) throws Exception {
		// 一旦 zip ファイル全体をメモリ上に読み込む
		byte[] allBytes = null;
		try (InputStream is = downloader.getInputStream()) {
			allBytes = IOUtils.toByteArray(is);
		}

		// zip ファイルを展開して内容を調べる
		boolean isSip4dzip = false;
		JSONArray columnArray = null;
		try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(allBytes))) {
			ZipEntry entry;
			while ((entry = zis.getNextEntry()) != null) {
				// "sip4d_zip_meta.json" ファイルががある場合は SIP4D-ZIP と見なす
				String name = entry.getName();
				if (name.equals("sip4d_zip_meta.json")) {
					isSip4dzip = true;
				}
				// columns.json ファイルを抽出する
				else if (name.endsWith("_columns.json")) {
					byte[] bytes = IOUtils.toByteArray(zis);
					JSONObject columnsJson = new JSONObject(new String(bytes, "UTF-8"));
					columnArray = columnsJson.getJSONArray("columns");
				}
			}
		}

		// columns.json に uuid がある場合はマージ扱いとする（ない場合は全削除＋全追加）
		boolean useUUID = false;
		if (isSip4dzip && columnArray != null) {
			for (int i = 0; i < columnArray.length(); i++) {
				JSONObject column = columnArray.getJSONObject(i);
				String name = column.optString("name");
				if ("uuid".equals(name)) {
					useUUID = true;
					continue;
				}
			}
		}
		InputStream is = new ByteArrayInputStream(allBytes);

		// SIP4D-ZIP の処理を呼出す
		if (isSip4dzip) {
			timerTask.setForSobo(useUUID, new Timestamp(date.getTime()));
			timerTask.processSip4dZip(loginDataDto, is, geojsonimportInfo, date, trackdataid, "");
			return true;
		}
		return false;
	}

	/**
	 * データのダウンロードを行うクラス
	 */
	protected abstract class Downloader {
		protected InputStream inputStream = null;
		protected SoboatomfeedInfo soboatomfeedInfo;
		protected SoboauthInfo soboauthInfo;
		protected String url;
		protected String lastModified = null;

		public Downloader(SoboatomfeedInfo soboatomfeedInfo, String url) {
			this.soboatomfeedInfo = soboatomfeedInfo;
			this.soboauthInfo = soboatomfeedInfo.soboauthInfo;
			this.url = url;
		}

		/**
		 * リクエストを送出する
		 * @param url
		 * @param geojsonimportInfo
		 * @return
		 */
		public abstract void sendRequest() throws Exception;

		/**
		 * レスポンスを InputStream として取得する
		 * @return
		 */
		public InputStream getInputStream() throws Exception {
			return inputStream;
		}

		/**
		 *  レスポンスを JSONObject として取得する
		 * @return
		 * @throws Exception
		 */
		protected JSONObject getJson() throws Exception {
			try (InputStream inputStream = getInputStream()) {
				return new JSONObject(new JSONTokener(new InputStreamReader(inputStream, "UTF-8")));
			}
		}
	}

	protected class HttpsDownloader extends Downloader {

		public HttpsDownloader(SoboatomfeedInfo soboatomfeedInfo, String url) {
			super(soboatomfeedInfo, url);
		}

		@Override
		public void sendRequest() throws Exception {
			URL urlobj = new URL(url);
			HttpURLConnection urlcon = (HttpURLConnection) urlobj.openConnection();
			urlcon.setUseCaches(false);
			urlcon.setDefaultUseCaches(false);
			urlcon.setInstanceFollowRedirects(true);
			urlcon.setRequestMethod("GET");

			// クライアント認証
			if  (urlcon instanceof HttpsURLConnection && StringUtils.isNotEmpty(soboauthInfo.httpsclientcert)) {
				KeyStore keyStore = KeyStore.getInstance("PKCS12");
				try (InputStream p12is = new FileInputStream(soboauthInfo.httpsclientcert)) {
					keyStore.load(p12is, soboauthInfo.httpsclientcertpass.toCharArray());
					KeyManagerFactory keyManagerFactory = KeyManagerFactory.getInstance("SunX509");
					keyManagerFactory.init(keyStore, soboauthInfo.httpsclientcertpass.toCharArray());
					SSLContext sslContext = SSLContext.getInstance("TLS");
					sslContext.init(keyManagerFactory.getKeyManagers(), null, null);
					((HttpsURLConnection)urlcon).setSSLSocketFactory(sslContext.getSocketFactory());
				}
			}

			// レスポンスを取得
			int httpstatus = urlcon.getResponseCode();
			StringBuilder sb = new StringBuilder();
			String line;
			if (httpstatus == HttpURLConnection.HTTP_OK) {
				lastModified = urlcon.getHeaderField("Last-Modified");
			 	inputStream =  urlcon.getInputStream();
			}

			// エラーが返った場合
			else {
				InputStream is = urlcon.getErrorStream();
				if (is != null) {
					BufferedReader br = new BufferedReader(new InputStreamReader(is));
					while ((line = br.readLine()) != null)
						sb.append(line);
				}
				throw new IOException(sb.toString());
			}
		}
	}

	protected class SftpDownloader extends Downloader {

		public SftpDownloader(SoboatomfeedInfo soboatomfeedInfo, String url) {
			super(soboatomfeedInfo, url);
		}

		@Override
		public void sendRequest() throws Exception {

			// URL 解析
			URL urlObj = new URL(url.replaceAll("^sftp:", "ftp:"));
			String sftpHost = urlObj.getHost();
			int sftpPort = urlObj.getPort();
			if (sftpPort < 0)
				sftpPort = 22;
			String file = urlObj.getPath().substring(1);

			// 接続
			SSHClient ssh = new SSHClient();
			ssh.useCompression();
			ssh.addHostKeyVerifier(new PromiscuousVerifier());
			ssh.connect(sftpHost, sftpPort);
			ssh.setTimeout(5 * 60 * 1000);

			// 公開鍵認証
			String privateKeyFile = soboauthInfo.sftpprivatekeyfile;
			if (privateKeyFile == null) {
				throw new SoboImportException(lang.__("SFTP private key file has not been set."));
			}
			KeyProvider keyProvider = ssh.loadKeys(privateKeyFile);
			ssh.authPublickey(soboauthInfo.sftpuserid, keyProvider);

			// リモートファイルを InputStream で受取る
			SFTPClient sftpClient = ssh.newSFTPClient();
			RemoteFile remoteFile = sftpClient.open(file);
			InputStream is = remoteFile.new RemoteFileInputStream();

			// close 処理を追加
			inputStream = new BufferedInputStream(is) {
				@Override
				public void close() throws IOException {
					super.close();
					is.close();
					//sftpClient.close();
					ssh.disconnect();
					ssh.close();
				}
			};

			// 更新時刻を取得
			FileAttributes attrs = sftpClient.stat(file);
			lastModified = "" + attrs.getMtime();
		}
	}

	protected Downloader getDownloaderByUrl(SoboatomfeedInfo soboatomfeedInfo, String url) {
		if (url.startsWith("https"))
			return new HttpsDownloader(soboatomfeedInfo, url);
		else if (url.startsWith("sftp"))
			return new SftpDownloader(soboatomfeedInfo, url);
		else
			throw new SoboImportException(lang.__("Invalid URL"));
	}

	/**
	 * Atomフィードをダウンロードする
	 * @param url
	 * @return
	 * @throws Exception
	 */
	public AtomFeed downloadAtomFeed(Long soboatomfeedinfoid) throws Exception {
		SoboatomfeedInfo soboatomfeedInfo = soboatomfeedInfoService.findById(soboatomfeedinfoid);
		HttpsDownloader downloader = new HttpsDownloader(soboatomfeedInfo, soboatomfeedInfo.url);
		downloader.sendRequest();
		try (InputStream is = downloader.getInputStream()) {
			return SoboUtil.parseAtom(is, soboatomfeedinfoid);
		}
	}
}
