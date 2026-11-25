package jp.ecom_plat.saigaitask.service;

import jp.ecom_plat.map.db.AttrInfo;
import jp.ecom_plat.map.db.FeatureDB;
import jp.ecom_plat.map.db.FeatureDBWriter;
import jp.ecom_plat.map.db.FeatureResult;
import jp.ecom_plat.map.db.FeatureResult.AttrResult;
import jp.ecom_plat.map.db.FeatureResultList;
import jp.ecom_plat.map.db.LayerInfo;
import jp.ecom_plat.map.db.MapDB;
import jp.ecom_plat.map.db.writer.FeatureGeoJSONWriter;
import jp.ecom_plat.saigaitask.entity.db.GeojsonexportInfo;
import jp.ecom_plat.saigaitask.util.ReschedulableExecutor;
import jp.ecom_plat.saigaitask.util.SaigaiTaskDBLang;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.Vector;

import jakarta.annotation.Resource;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.postgresql.PGStatement;
import org.seasar.framework.beans.util.BeanMap;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;

import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.Session;
import com.jcraft.jsch.SftpException;
import jp.ecom_plat.saigaitask.service.db.GeojsonexportInfoService;
import jp.ecom_plat.saigaitask.service.db.GeojsonimportInfoService;
import jp.ecom_plat.saigaitask.service.db.MapmasterInfoService;
import jp.ecom_plat.saigaitask.service.db.TablemasterInfoService;
import jp.ecom_plat.saigaitask.util.Config;

@org.springframework.stereotype.Service
public class GeojsonExportService implements ApplicationRunner {
	private Map<Long, ReschedulableExecutor> schedulerMap;
	private Map<Long, String> errorMap = new HashMap<Long, String>();
	private Logger logger = LogManager.getLogger(GeojsonExportService.class);

	/**
	 * クラス内部で使用する Exception
	 */
	private class GeojsonExportException extends Exception {
		private static final long serialVersionUID = 1L;
		private GeojsonExportException(String msg) {
			super(msg);
		}
	}

	@Resource
	protected GeojsonexportInfoService geojsonexportInfoService;
	@Resource
	protected GeojsonimportInfoService geojsonimportInfoService;
	@Resource
	protected TablemasterInfoService tablemasterInfoService;
	@Resource
	protected MapmasterInfoService maplemasterInfoService;
	// @Resource
	// protected GeojsonImportService geojsonImportService;
	@Resource
	protected TableService tableServece;
	@Resource
	protected SaigaiTaskDBLang lang;

	/**
	 * 一定時間間隔で実行される処理
	 */
	private class TimerTask implements Runnable {
		private GeojsonexportInfo geojsonexportInfo;

		private TimerTask(GeojsonexportInfo geojsonexportInfo) {
			this.geojsonexportInfo = geojsonexportInfo;
			geojsonexportInfo.tablemasterInfo = tablemasterInfoService.findById(geojsonexportInfo.tablemasterinfoid);
			geojsonexportInfo.tablemasterInfo.setMapmasterInfo(maplemasterInfoService.findById(geojsonexportInfo.tablemasterInfo.getMapmasterinfoid()));
		}

		@Override
		public void run() {
			Session session = null;
			ChannelSftp channel = null;
			try {
				MapDB mapDB = MapDB.getMapDB();
				Long mapId = geojsonexportInfo.tablemasterInfo.getMapmasterInfo().getMapid();
				LayerInfo layerInfo = mapDB.getLayerInfo(geojsonexportInfo.tablemasterInfo.layerid);
				Date lastModifiedDate = null;
				
				// レイヤの全レコードを取得（削除された地物を含む）
				List<BeanMap> featureList = tableServece.selectAll(geojsonexportInfo.getTablemasterInfo().getTablename(), (String)null, (String)null,
						new Date[] { new Timestamp(PGStatement.DATE_NEGATIVE_INFINITY), new Timestamp(PGStatement.DATE_POSITIVE_INFINITY) });
				// time_from, time_to の（infinity, -infinity を除いて）最も新しいものを、レイヤの更新時刻とする
				for (BeanMap feature : featureList) {
					Timestamp timeTo = (Timestamp)feature.get("timeTo");
					if (timeTo != null && timeTo.getTime() != PGStatement.DATE_POSITIVE_INFINITY) {
						if (lastModifiedDate == null || lastModifiedDate.compareTo(timeTo) < 0)
							lastModifiedDate = timeTo;
					}
					Timestamp timeFrom = (Timestamp)feature.get("timeFrom");
					if (timeFrom != null && timeFrom.getTime() != PGStatement.DATE_NEGATIVE_INFINITY) {
						if (lastModifiedDate == null || lastModifiedDate.compareTo(timeFrom) < 0)
							lastModifiedDate = timeFrom;
					}
				}
				
				// URL を解析
				String url = geojsonexportInfo.getUrl();
				if (!url.startsWith("sftp://")) {
					throw new GeojsonExportException(lang.__("Invalid URL"));
				}
				String path[] = url.substring(7).split("/");
				if (path.length < 2) {
					throw new GeojsonExportException(lang.__("Invalid URL"));
				}
				
				// アップロードファイル名を作成
				String fileName = path[path.length - 1];
	            if (geojsonexportInfo.saveformat >= 2 && lastModifiedDate != null) {
	            	SimpleDateFormat format = new SimpleDateFormat("yyyyMMddHHmmss");
	            	format.setTimeZone(TimeZone.getTimeZone("UTC"));
	            	String baseName = fileName.replaceAll("\\.[^\\.]*$", "");
	            	String suffix = fileName.substring(baseName.length());
	            	fileName = baseName + "-" + format.format(lastModifiedDate) + suffix;
	            }
	            
	            String lastUpload = geojsonexportInfoService.findById(geojsonexportInfo.id).getLastmodified();

				// SFTP 接続
				JSch jsch = new JSch();
				session = jsch.getSession(geojsonexportInfo.getUserid(), path[0], geojsonexportInfo.getPort());
				// known_hosts のチェックをスキップ
	            session.setConfig("StrictHostKeyChecking", "no");
	            session.setPassword(geojsonexportInfo.getPassword());
	            session.connect();

	            channel = (ChannelSftp) session.openChannel("sftp");
	            channel.connect();

	            // ディレクトリ移動
            	if (path[1].isEmpty())
            		channel.cd("/");
            	else if ("~".equals(path[1]))
            		;
            	else
            		channel.cd(path[1]);
	            for (int i = 2; i < path.length - 1; i++) {
            		channel.cd(path[i]);
	            }
	            
	            // ファイルの存在チェック
	            boolean exists = true;
	            try {
	                channel.lstat(fileName);
	            } catch (SftpException e) {
	            	exists = false;
	            }
	            
	            // ファイルが存在しない、または更新時刻が変わっている場合にアップロードする
	            if (!exists || lastModifiedDate == null || !lastModifiedDate.toString().equals(lastUpload)) {
					byte[] byteArray;

					// CSV 作成
					if (geojsonexportInfo.getFileformat() == 2) {
						StringBuilder sb = new StringBuilder();

						// ヘッダ
						sb.append("x,y");
						for(AttrInfo attrInfo : layerInfo.getAttrIterable()) {
							sb.append(",").append(attrInfo.attrId);
						}
						sb.append("\r\n");

						// 地物を検索
						Vector<LayerInfo> vecLayerInfo = new Vector<LayerInfo>();
						vecLayerInfo.add(layerInfo);
						FeatureResultList resutList = FeatureDB.searchFeatureBbox(null, mapId, vecLayerInfo, null, null, null, -1, -1,
								false, FeatureDB.GEOM_TYPE_CENTER, null, false, null, true, null);
						for (int i = 0; i < resutList.countResult(); i++) {
							FeatureResult result = resutList.getResult(i);

							// 座標
							double[] lonlat = result.getLonLat();
							sb.append(lonlat[0]).append(",").append(lonlat[1]);
							
							// 属性
							for (AttrInfo attrInfo : layerInfo.getAttrIterable()) {
								if (attrInfo.isGroup())
									continue;
								AttrResult attr = result.getAttrResult(attrInfo.attrId);
								String val = "";
								if (attr != null) {
									val = attr.getAttrValue();
									if (val == null) {
										val = "";
									}
									else if (val.contains(",") || val.contains("\"")) {
										val = "\"" + val.replaceAll("\"", "\"\"") + "\"";
									}
								}
								sb.append(",").append(val);
							}
							sb.append("\r\n");
						}
						byteArray = sb.toString().getBytes("MS932");
					}
					
					// GeoJSON 作成
					else {
						ByteArrayOutputStream bos = new ByteArrayOutputStream();
						FeatureGeoJSONWriter jsonwriter = new FeatureGeoJSONWriter(bos, "");
						FeatureDBWriter writer = new FeatureDBWriter(jsonwriter);
						// synchronized (geojsonImportService.getLockObject(geojsonexportInfo.getLocalgovinfoid())) {
						writer.writeBbox(null, mapId, layerInfo, null, null, 0, 0, null);
						bos.flush();
						byteArray = bos.toByteArray();
					}
	
		            // ファイルアップロード
		            ByteArrayInputStream bis = new ByteArrayInputStream(byteArray);
		            channel.put(bis, fileName);
		            
		            // lastmodified を更新する
		            geojsonexportInfoService.updateLastmodified(geojsonexportInfo.id, lastModifiedDate.toString());
	            }

				// エラーがなければ errorMap から削除
				synchronized(errorMap) {
					errorMap.remove(geojsonexportInfo.getLocalgovinfoid());
				}

			} catch (Exception e) {
				// errorMap に追加
				String error = e instanceof GeojsonExportException ? e.getMessage() : e.toString();
				synchronized(errorMap) {
					errorMap.put(geojsonexportInfo.getLocalgovinfoid(), error);
				}
				logger.error(e.getClass().getCanonicalName() + ": " + e.getMessage());

			} finally {
	            if (channel != null)
	            	channel.disconnect();
	            if (session != null)
	            	session.disconnect();
			}
		}
	}

	/**
	 * サーバ起動時にスケジューラを起動する
	 */
	@Override
	public void run(ApplicationArguments args) throws Exception {
		String delayStr = Config.getString("GEOJSONIMPORT_INITIAL_DELAY");
		long delay = delayStr == null ? 0 : Long.parseLong(delayStr);
		schedulerMap = new HashMap<Long, ReschedulableExecutor>();
		List<GeojsonexportInfo> infoList = geojsonexportInfoService.findAll();
		for (GeojsonexportInfo geojsonExportInfo : infoList) {
			if (geojsonExportInfo.getValid() && geojsonExportInfo.getInterval() != null && geojsonExportInfo.getInterval() > 0) {
				ReschedulableExecutor scheduler = new ReschedulableExecutor();
				schedulerMap.put(geojsonExportInfo.id, scheduler);
				scheduler.start(new TimerTask(geojsonExportInfo), geojsonExportInfo.getInterval(), delay);
			}
		}
	}

	/**
	 * 管理画面より変更された設定をスケジューラに反映する
	 * 
	 * @param localgovinfoid
	 */
	public void reschedule(GeojsonexportInfo geojsonExportInfo) {
		ReschedulableExecutor scheduler = schedulerMap.get(geojsonExportInfo.id);
		if (geojsonExportInfo.getValid() && geojsonExportInfo.getInterval() != null && geojsonExportInfo.getInterval() > 0) {
			synchronized (schedulerMap) {
				if (scheduler == null) {
					scheduler = new ReschedulableExecutor();
					schedulerMap.put(geojsonExportInfo.getLocalgovinfoid(), scheduler);
				}
			}
			TimerTask timerTask = new TimerTask(geojsonExportInfo);
			scheduler.start(timerTask, geojsonExportInfo.getInterval(), 0);
			return;
		}

		else if (scheduler != null)
			scheduler.start(null, 0, 0);
	}

    /**
     * GeoJSON 出力処理で発生したエラーを取得する
     * 
     * @param localgovinfoid
     * @return
     */
    public String getError(Long localgovinfoid) {
    	synchronized (errorMap) {
    		return errorMap.get(localgovinfoid);
    	}
    }

}
