package jp.ecom_plat.saigaitask.service;

import java.io.BufferedOutputStream;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.KeyStore;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import jakarta.annotation.Resource;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import jakarta.transaction.UserTransaction;

import org.apache.commons.io.output.TeeOutputStream;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.json.JSONObject;
import org.seasar.framework.beans.util.BeanMap;

import jp.ecom_plat.saigaitask.entity.db.LocalgovInfo;
import jp.ecom_plat.saigaitask.entity.db.Sip4dinfotypeInfo;
import jp.ecom_plat.saigaitask.entity.db.Sip4duploadInfo;
import jp.ecom_plat.saigaitask.entity.db.SoboexportInfo;
import jp.ecom_plat.saigaitask.entity.db.SoboexportlayerInfo;
import jp.ecom_plat.saigaitask.entity.db.TrackData;
import jp.ecom_plat.saigaitask.entity.db.TracktableInfo;
import jp.ecom_plat.saigaitask.entity.names.SoboexportlayerInfoNames;
import jp.ecom_plat.saigaitask.service.GeojsonImportService.GeojsonImportException;
import jp.ecom_plat.saigaitask.service.Sip4dExportService.TimerTask;
import jp.ecom_plat.saigaitask.service.db.LocalgovInfoService;
import jp.ecom_plat.saigaitask.service.db.Sip4dinfotypeInfoService;
import jp.ecom_plat.saigaitask.service.db.Sip4duploadInfoService;
import jp.ecom_plat.saigaitask.service.db.SoboexportInfoService;
import jp.ecom_plat.saigaitask.service.db.SoboexportlayerInfoService;
import jp.ecom_plat.saigaitask.service.db.TrackDataService;
import jp.ecom_plat.saigaitask.service.db.TracktableInfoService;
import jp.ecom_plat.saigaitask.util.SaigaiTaskDBLang;
import net.schmizz.sshj.SSHClient;
import net.schmizz.sshj.sftp.OpenMode;
import net.schmizz.sshj.sftp.RemoteFile;
import net.schmizz.sshj.sftp.SFTPClient;
import net.schmizz.sshj.transport.verification.PromiscuousVerifier;
import net.schmizz.sshj.userauth.keyprovider.KeyProvider;

/**
 * SOBO-ZIP 出力
 */
@org.springframework.stereotype.Service
public class SoboExportService {
	private static final Logger logger = LogManager.getLogger(Sip4dExportService.class);
	private static final SimpleDateFormat filenameDateFormat = new SimpleDateFormat("yyyyMMdd");
	private static final SimpleDateFormat filenameDatetimeFormat = new SimpleDateFormat("yyyyMMddHHmmss");
	private static final SimpleDateFormat metaDatetimeFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ");
	private static final SimpleDateFormat sip4dDatetimeFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");

	@Resource
	protected UserTransaction userTransaction;
	@Resource
	protected SaigaiTaskDBLang lang;
	@Resource
	protected SoboexportInfoService soboexportInfoService;
	@Resource
	protected SoboexportlayerInfoService soboexportlayerInfoService;
	@Resource
	protected Sip4dinfotypeInfoService sip4dinfotypeInfoService;
	@Resource
	protected LocalgovInfoService localgovInfoService;
	@Resource
	TrackDataService trackDataService;
	@Resource
	protected TracktableInfoService tracktableInfoService;
	@Resource
	protected Sip4dExportService sip4dExportService;
	@Resource
	protected Sip4duploadInfoService sip4duploadInfoService;

	/**
	 * クラス内部で使用する Exception
	 */
	protected class SoboExportException extends RuntimeException {
		private static final long serialVersionUID = 1L;
		protected SoboExportException(String msg) {
			super(msg);
		}
		protected SoboExportException(String msg, Exception e) {
			super(msg, e);
		}
	}

	/**
	 * SOBO-ZIP の作成・アップロードを行う
	 */
	public void exec() {
		logger.info("sobo export start.");
		try {
			TrackData trackData;

			Date now = new Date();
			String filenamedate = filenameDateFormat.format(now);
			String filenamedatetime = filenameDatetimeFormat.format(now);

			// 「SOBO出力設定」検索
			BeanMap condigitons = new BeanMap();
			List<SoboexportInfo> soboexportInfoList = soboexportInfoService.findByCondition(condigitons, null, null, null, null);
			for (SoboexportInfo soboexportInfo : soboexportInfoList) {
				if (!soboexportInfo.valid)
					continue;
				LocalgovInfo localgovInfo = localgovInfoService.findById(soboexportInfo.localgovinfoid);

				// 災害取得
				List<TrackData> trackDataList = trackDataService.findByCurrentTrackDatas(soboexportInfo.localgovinfoid, false);
				List<TrackData> trainingTrackDataList = trackDataService.findByCurrentTrackDatas(soboexportInfo.localgovinfoid, true);
				boolean isTraining;
				if (trainingTrackDataList.size() > 0) {
					isTraining = true;
					trackData = trainingTrackDataList.get(0);
				}
				else if (trackDataList.size() > 0) {
					isTraining = false;
					trackData = trackDataList.get(0);
				}
				else
					continue;

				// 「SOBO出力レイヤ設定」検索
				BeanMap conditions = new BeanMap();
				conditions.put(SoboexportlayerInfoNames.soboexportinfoid().toString(), soboexportInfo.id);
				List<SoboexportlayerInfo> soboexportlayerInfoList = soboexportlayerInfoService.findByCondition(conditions);
				for (SoboexportlayerInfo soboexportlayerInfo : soboexportlayerInfoList) {
					if (!soboexportlayerInfo.valid)
						continue;
					Sip4dinfotypeInfo sip4dinfotypeInfo = sip4dinfotypeInfoService.findById(soboexportlayerInfo.sip4dinfotypeinfoid);
					if (sip4dinfotypeInfo.getTablemasterInfo() == null)
						continue;

					// ファイル名のカウントを更新する
					Sip4duploadInfo sip4duploadInfo = sip4duploadInfoService.findByIdAndUpdateCount(soboexportInfo.localgovinfoid, sip4dinfotypeInfo.sip4duploadinfoid, filenamedate, 1);

					// SIP4-ZIP を作成する TimerTask インスタンスの準備
					TracktableInfo tracktableInfo = tracktableInfoService.findByTablemasterInfoIdAndTrackDataId(sip4dinfotypeInfo.tablemasterinfoid, trackData.id);
					TimerTask timerTask = sip4dExportService.new TimerTask(sip4duploadInfo, true, null);
					timerTask.localgovInfo = localgovInfo;
					timerTask.isTraining = isTraining;
					timerTask.trackData = trackData;

					// SIP4-ZIP 作成、アップロード
					try (Uploader uploader = getUploader(soboexportInfo)) {
						if (uploader == null)
							continue;

						// SOBO-ZIP 作成
						String zipFileName = "sobo_" + filenamedatetime + "_" + soboexportlayerInfo.id + ".zip";
						OutputStream os = uploader.getOutputStream(zipFileName);
						try (ZipOutputStream zos = new ZipOutputStream(os);) {

							// SIP4D-ZIP 作成
							String sip4dzipCount = String.format("%07d", sip4duploadInfo.filenamecount++);
							String sip4dzipFileName = sip4duploadInfo.providercode + "_" + filenamedate + "_" + sip4dzipCount + ".zip";
							zos.putNextEntry(new ZipEntry(sip4dzipFileName));
							timerTask.uploadZip(sip4dinfotypeInfo,
									new BufferedOutputStream(zos) {
										// uploadZip() が OutputStream を close するのを回避
										@Override
										public void close() throws IOException {
											this.flush();
										}
									},
									tracktableInfo, localgovInfo.getSip4dversion());

							// SOBO メタデータ作成
							zos.putNextEntry(new ZipEntry("meta/"));
							zos.putNextEntry(new ZipEntry("meta/sobo_meta.json"));
							makeSoboMeta(soboexportInfo, soboexportlayerInfo, zos, isTraining, now, localgovInfo, timerTask.metaData);
							zos.closeEntry();
							zos.closeEntry();
						}
					}
				}
			}
		} catch (Exception e) {
			logger.error("sobo export failed.", e);
		} finally {
			logger.info("sobo export upload end.");
		}
	}

	/**
	 * SOBOメタデータを作成する
	 * @param soboexportInfo
	 * @param soboexportlayerInfo
	 * @param os
	 * @param isTraining
	 * @param now
	 * @param localgovInfo
	 * @param sip4dmeta
	 * @throws Exception
	 */
	private void makeSoboMeta(SoboexportInfo soboexportInfo, SoboexportlayerInfo soboexportlayerInfo, OutputStream os,
			boolean isTraining, Date now, LocalgovInfo localgovInfo, JSONObject sip4dmeta) throws Exception {
		JSONObject meta = new JSONObject();
		meta.put("dataID", "UUID:" + UUID.randomUUID().toString());
		meta.put("dataType", soboexportlayerInfo.datatype);
		JSONObject dataLabel = new JSONObject();
		dataLabel.put("system", localgovInfo.systemname);
		if (StringUtils.isNotEmpty(soboexportlayerInfo.eeiclass))
			dataLabel.put("eeiClass", soboexportlayerInfo.eeiclass);
		if (StringUtils.isNotEmpty(soboexportlayerInfo.eeisubdivision))
			dataLabel.put("eeiSubdivision", soboexportlayerInfo.eeisubdivision);
		if (StringUtils.isNotEmpty(soboexportInfo.prefcode))
			dataLabel.put("prefCode", soboexportInfo.prefcode);
		if (StringUtils.isNotEmpty(soboexportInfo.prefname))
			dataLabel.put("prefName", soboexportInfo.prefname);
		meta.put("dataLabel", dataLabel);
		//meta.put("registrationType", soboexportlayerInfo.lastupdated == null ? "登録" : "更新");
		meta.put("registrationType", "登録");
		Date updatedAt = sip4dDatetimeFormat.parse(sip4dmeta.optString("information_date"));
		//meta.put("updateType", updatedAt.equals(soboexportlayerInfo.lastupdated) ? "shallow" : "deep");
		String operationType = isTraining ? "訓練" : "本番";
		if (localgovInfo.getTestflgmode() != null) {
			if (localgovInfo.getTestflgmode() == 1)
				operationType = "訓練";
			else if (localgovInfo.getTestflgmode() == 2)
				operationType = "試験";
		}
		meta.put("operationType", operationType);
		meta.put("createdAt", metaDatetimeFormat.format(now));
		meta.put("lastUpdatedAt", metaDatetimeFormat.format(updatedAt));
		meta.put("sharedAt", metaDatetimeFormat.format(now));
		meta.put("systemAccount", soboexportInfo.systemaccount);
		meta.put("senderAccount", soboexportInfo.senderaccount);
		meta.put("informationOfficerTag", soboexportInfo.informationofficertag.split(","));
		meta.put("usePossibility", soboexportlayerInfo.usepossibility.split(","));
		meta.put("secondaryUsePossibility", soboexportlayerInfo.secondaryusepossibility.split(","));
		meta.put("tertiaryUsePossibility", soboexportlayerInfo.tertiaryusepossibility);
		meta.put("isArchiveOnly", soboexportlayerInfo.isarchiveonly);
		if (StringUtils.isNotEmpty(soboexportInfo.sourcecredit))
			meta.put("sourceCredit", soboexportInfo.sourcecredit);
		os.write(meta.toString().getBytes("UTF-8"));

		// 最終更新時刻を保存する
		soboexportlayerInfo.lastupdated = new Timestamp(updatedAt.getTime());
		soboexportlayerInfoService.update(soboexportlayerInfo);
	}

	/**
	 * SFTP送信／HTTPS送信／ローカルファイル保存共通のスーパークラス
	 */
	protected abstract class Uploader implements AutoCloseable {
		protected boolean error = false;

		/**
		 * コンストラクタ
		 * @throws Exception
		 */
		protected Uploader() {
		}

		/**
		 * ファイル出力用の OutputStream を返す
		 * @param fileName
		 * @return
		 * @throws Exception
		 */
		protected abstract OutputStream getOutputStream(String fileName);

		/**
		 * 接続を終了する
		 */
		@Override
		public abstract void close();

		/**
		 * エラーメッセージ
		 * @return
		 */
		public String message() {
			return "";
		}
	}

	/**
	 * Uploader のインスタンスを取得する
	 * @param sip4duploadInfo
	 * @param directory
	 * @return
	 * @throws Exception
	 */
	public Uploader getUploader(SoboexportInfo soboexportInfo) throws Exception {
		if (soboexportInfo.url != null) {

			// SFTP
			if (soboexportInfo.url.startsWith("sftp")) {
				// SFTP 送信と同時にローカルのディレクトリに保存
				if (StringUtils.isNotEmpty(soboexportInfo.directory))
					return new TeeUploader(new SftpUploader(soboexportInfo), new LocalUploader(soboexportInfo));
				// SFTP 送信のみ
				else
					return new SftpUploader(soboexportInfo);
			}
	
			// HTTPS
			else if (soboexportInfo.url.startsWith("https")) {
				// HTTPS 送信と同時にローカルのディレクトリに保存
				if (StringUtils.isNotEmpty(soboexportInfo.directory))
					return new TeeUploader(new HttpsUploader(soboexportInfo), new LocalUploader(soboexportInfo));
				// HTTPS 送信のみ
				else
					return new HttpsUploader(soboexportInfo);
			}
	
			// エラー
			else
				throw new SoboExportException(lang.__("Invalid URL"));
		}

		// ローカルのディレクトリに保存
		else if (StringUtils.isNotEmpty(soboexportInfo.directory)) {
			return new LocalUploader(soboexportInfo);
		}

		else
			return null;
	}

	/**
	 *　SFTP でファイルを送信するクラス
	 */
	protected class SftpUploader extends Uploader {
		private SSHClient ssh = null;
		private SFTPClient sftpClient = null;
		private String url = null;
		private String userid = null;
		private String privatekeyfile = null;
		private String directory = null;

		public SftpUploader(SoboexportInfo soboexportInfo) {
			try {
				url = soboexportInfo.url;
				userid = soboexportInfo.soboauthInfo.sftpuserid;
				privatekeyfile = soboexportInfo.soboauthInfo.sftpprivatekeyfile;

				// URL 解析
				URL urlObj = new URL(url.replaceAll("^sftp:", "ftp:"));
				String sftpHost = urlObj.getHost();
				int sftpPort = urlObj.getPort();
				if (true)
					sftpPort = 22;
				directory = urlObj.getPath();
				if (directory.length() > 0)
					directory = directory.substring(1);

				// 接続
				ssh = new SSHClient();
				ssh.useCompression();
				ssh.addHostKeyVerifier(new PromiscuousVerifier());
				ssh.connect(sftpHost, sftpPort);
				ssh.setTimeout(5 * 60 * 1000);

				// 公開鍵認証
				String privateKeyFile = privatekeyfile;
				if (privateKeyFile == null)
					throw new GeojsonImportException(lang.__("SFTP private key file has not been set."));
				KeyProvider keyProvider = ssh.loadKeys(privateKeyFile);
				ssh.authPublickey(userid, keyProvider);
				sftpClient = ssh.newSFTPClient();
			} catch (Exception e) {
				logger.error(message(), e);
				error = true;
			}
		}

		@Override
		public OutputStream getOutputStream(String fileName) {
			OutputStream os = null;
			if (!error) {
				try {
					String path = directory + "/" + fileName;
					RemoteFile remoteFile = sftpClient.open(path, EnumSet.of(OpenMode.WRITE, OpenMode.CREAT));
					os = remoteFile.new RemoteFileOutputStream(0);
				} catch (Exception e) {
					logger.error(message(), e);
					error = true;
				}
			}
			return new CoveredOutputStream(os, message());
		}

		@Override
		public void close() {
			try {
				if (sftpClient != null) {
					sftpClient.close();
					sftpClient = null;
				}
				if (ssh != null) {
					ssh.close();
					ssh = null;
				}
			} catch (Exception e) {
				if (!error) {
					logger.error(message(), e);
					error = true;
				}
			}
		}

		@Override
		public String message() {
			return "Sftp upload failed.";
		}
	}

	/**
	 * HTTPS（multipart/form-data）でファイルを送信するクラス
	 */
	protected class HttpsUploader extends Uploader {
		private String httpUrl;
		private String p12FilePath;
		private String p12FilePassword;
		private String boundary;
		private HttpURLConnection connection = null;
		private OutputStream out = null;
		private int count = 0;

		/**
		 * コンストラクタ
		 * @param sip4duploadInfo
		 * @throws Exception
		 */
		public HttpsUploader(SoboexportInfo soboexportInfo) {
			httpUrl = soboexportInfo.url;
			p12FilePath = soboexportInfo.soboauthInfo.httpsclientcert;
			p12FilePassword = soboexportInfo.soboauthInfo.httpsclientcertpass;
			boundary = UUID.randomUUID().toString().replaceAll("-", "");
		}

		@Override
		public OutputStream getOutputStream(String fileName) {
			OutputStream os = null;
			if (!error) {
				try {
					if (connection == null) {
						URL url = new URL(httpUrl);
						connection = (HttpURLConnection)url.openConnection();
						connection.setDoInput(true);
						connection.setDoOutput(true);
						connection.setUseCaches(false);
						connection.setRequestMethod("POST");
						connection.setRequestProperty("Connection", "Keep-Alive");
						connection.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);
	
						// クライアント認証
						if	(connection instanceof HttpsURLConnection && p12FilePath != null) {
							KeyStore keyStore = KeyStore.getInstance("PKCS12");
							InputStream p12is = new FileInputStream(p12FilePath);
							keyStore.load(p12is, p12FilePassword != null ? p12FilePassword.toCharArray() : null);
							KeyManagerFactory keyManagerFactory = KeyManagerFactory.getInstance("SunX509");
							keyManagerFactory.init(keyStore, p12FilePassword.toCharArray());
							SSLContext sslContext = SSLContext.getInstance("TLS");
							sslContext.init(keyManagerFactory.getKeyManagers(), null, null);
							((HttpsURLConnection)connection).setSSLSocketFactory(sslContext.getSocketFactory());
						}
					}
	
					out = connection.getOutputStream();
					BufferedWriter br = new BufferedWriter(new OutputStreamWriter(out));
	
					// part ヘッダ
					br.write("\r\n--" + boundary + "\r\n");
					br.write("Content-Disposition: form-data; name=\"file" + count++ + "\"; filename=\"" + fileName + "\"\r\n");
					br.write("Content-Type: application/zip\r\n\r\n");
					br.flush();
	
					os = new BufferedOutputStream(out) {
						// 呼び出し元が outputstream を close するのを回避
						@Override
						public void close() throws IOException {
							flush();
						}
					};
	
				} catch (Exception e) {
					logger.error(message(), e);
					error = true;
				}
			}
			return new CoveredOutputStream(os, message());
		}

		@Override
		public void close() {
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
					throw new SoboExportException(lang.__("HTTPS upload error, status code=") + code, null);
				}
			} catch (Exception e) {
				if (!error) {
					logger.error(message(), e);
					error = true;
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

		public String message() {
			return "Https upload failed.";
		}
	}

	/**
	 * ローカルのディレクトリにファイルを保存するクラス
	 */
	protected class LocalUploader extends Uploader {
		private String directory = null;

		/**
		 * コンストラクタ
		 * @param directory
		 * @throws Exception
		 */
		LocalUploader(SoboexportInfo soboexportInfo){
			this.directory = soboexportInfo.directory;
		}

		@Override
		public OutputStream getOutputStream(String fileName) {
			OutputStream os = null;
			try {
				os = new BufferedOutputStream(new FileOutputStream(new File(new File(directory), fileName)));
			} catch (FileNotFoundException e) {
				logger.error(message(), e);;
				error = true;
			}
			return new CoveredOutputStream(os, message());
		}

		@Override
		public void close() {
		}

		@Override
		public String message() {
			return "Local file upload failed.";
		}
	}

	/**
	 * ２つの送信先に同時に送信するクラス
	 */
	protected class TeeUploader extends Uploader {
		Uploader uploader1;
		Uploader uploader2;

		TeeUploader(Uploader uploader1, Uploader uploader2) {
			this.uploader1 = uploader1;
			this.uploader2 = uploader2;
		}

		@Override
		public OutputStream getOutputStream(String fileName) {
			return new TeeOutputStream(uploader1.getOutputStream(fileName), uploader2.getOutputStream(fileName));
		}

		@Override
		public void close() {
			uploader1.close();
			uploader2.close();
		}
	}

	/**
	 * Exception を発生しない OutputStream のラッパークラス
	 */
	private class CoveredOutputStream extends OutputStream {
		private OutputStream os = null;
		private String message = null;
		private boolean exceptionOccurred = false;

		public CoveredOutputStream(OutputStream os, String message) {
			this.os = os;
			this.message = message;
			exceptionOccurred = os == null;
		}

		@Override
		public void write(byte[] b) {
			if (!exceptionOccurred) {
				try {
					os.write(b);
				}
				catch (Exception e) {
					logger.error(message, e);
					exceptionOccurred = true;
				}
			}
		}

		@Override
		public void write(byte[] buf, int off, int len) {
			if (!exceptionOccurred) {
				try {
					os.write(buf, off, len);
				}
				catch (Exception e) {
					logger.error(message, e);
					exceptionOccurred = true;
				}
			}
		}

		@Override
		public void write(int b) {
			if (!exceptionOccurred) {
				try {
					os.write(b);
				}
				catch (Exception e) {
					logger.error(message, e);
					exceptionOccurred = true;
				}
			}
		}

		@Override
		public void close() throws IOException {
			if (os != null) {
				try {
					os.close();
				} catch (Exception e) {
					if (!exceptionOccurred) {
						logger.error(message, e);
						exceptionOccurred = true;
					}
				}
			}
		}
	}
}
