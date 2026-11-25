package jp.ecom_plat.saigaitask.service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.annotation.Resource;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import jp.ecom_plat.saigaitask.entity.db.GeojsonimportInfo;
import jp.ecom_plat.saigaitask.entity.db.TrackData;
import jp.ecom_plat.saigaitask.service.db.GeojsonimportInfoService;
import jp.ecom_plat.saigaitask.service.db.TablemasterInfoService;
import jp.ecom_plat.saigaitask.service.db.TrackDataService;
import jp.ecom_plat.saigaitask.util.CKANUtil;
import jp.ecom_plat.saigaitask.util.Config;
import jp.ecom_plat.saigaitask.util.SaigaiTaskDBLang;

@org.springframework.stereotype.Service
public class CkanPollingService {
	private Logger logger = LogManager.getLogger(CkanPollingService.class);
	private Map<Long, Date> lastExecution = new HashMap<>();

	@Resource
	protected SaigaiTaskDBLang lang;
	@Resource
	protected GeojsonimportInfoService geojsonimportInfoService;
	@Resource
	protected TablemasterInfoService tablemasterInfoService;
	@Resource
	protected TrackDataService trackDataService;
	@Resource
	protected CkanService ckanService;

	/**
	 * 一定時間間隔で実行される処理
	 */
	private class TimerTask implements Runnable {
		private GeojsonimportInfo geojsonimportInfo;

		private TimerTask(GeojsonimportInfo geojsonImportInfo) {
			this.geojsonimportInfo = geojsonImportInfo;
			if (geojsonImportInfo.tablemasterinfoid != null) {
				geojsonImportInfo.tablemasterInfo = tablemasterInfoService.findById(geojsonImportInfo.tablemasterinfoid);
			}
		}

		@Override
		public void run() {
			logger.info("CKAN polling start"+geojsonimportInfo.id);

			try {

				// 訓練モード
				List<TrackData> trainingTrackDatas = trackDataService.findByCurrentTrackDatas(geojsonimportInfo.getLocalgovinfoid(), true);
				boolean isTraining = 0 < trainingTrackDatas.size();
				// CKAN URL
				String ckanurl = isTraining ? Config.getString("CKAN_URL_TRAINING") : Config.getString("CKAN_URL");

				// リソースを取得
				String apiKey = ckanService.getApiKey(geojsonimportInfo.getLocalgovinfoid(), isTraining);
				JSONObject resource = CKANUtil.getResource(ckanurl, apiKey, geojsonimportInfo.getResourceid());
				if (resource == null) {
					logger.warn("CKAN polling id="+geojsonimportInfo.id+" error resource is null");
					return;
				}
				String url = resource.optString("url");
				if (url == null) {
					logger.warn("CKAN polling id="+geojsonimportInfo.id+" error url is null");
					return;
				}

				// リソース名
				String resourcename = resource.optString("name");

				// GeoJSON or SIP4D_ZIP ?
				int format = GeojsonImportService.FORMAT_GEOJSON;
				if (resource.optString("format").toUpperCase().matches(" *(SIP4D|SIP4D *ZIP|SIP4D_ZIP|SIP4D-ZIP|SIP4D-IMAGE|SIP4D-ZIP-MAP) *"))
					format = GeojsonImportService.FORMAT_SIP4DZIP;

				// メタデータを取得
				JSONObject record = CKANUtil.getRecord(ckanurl, apiKey, resource.optString("package_id"));

				// 情報日時を取得
				JSONArray extras = record.getJSONArray("extras");
				String informationdate = null;
				if (extras != null) {
					for (int i = 0; i < extras.length(); i++) {
						if ("information_date".equals(extras.getJSONObject(i).optString("key"))) {
							informationdate = extras.getJSONObject(i).optString("value");
							break;
						}
					}
				}

				// 情報日時を取得を取得できない場合はリソースの "last_modified" または "created" を使用
				if (informationdate == null) {
					informationdate = resource.optString("last_modified");
					if (informationdate == null || informationdate.equals("null")) {
						informationdate = resource.optString("created");
						if (informationdate == null || informationdate.equals("null")) {
							logger.warn("CKAN polling id="+geojsonimportInfo.id+" error informationdate is null");
							return;
						}
					}
				}

				// DB 更新
				geojsonimportInfoService.updateUrlInformationdate(geojsonimportInfo.getId(), url, informationdate, format, resourcename);
				logger.info("CKAN polling id="+geojsonimportInfo.id+" complete");

			} catch (JSONException e) {
				e.printStackTrace();
				logger.error(e.toString());
			} finally {
				logger.info("CKAN polling end"+geojsonimportInfo.id);
			}
		}
	}

	/**
	 * タイマーにより実行される処理
	 */
	public void exec() {
		try {
			List<GeojsonimportInfo> infoList = geojsonimportInfoService.findAll();
			Date now = new Date();
			for (GeojsonimportInfo geojsonimportInfo : infoList) {
				if (geojsonimportInfo.format != GeojsonImportService.FORMAT_ATOMFEED &&
						geojsonimportInfo.getValid() && geojsonimportInfo.getFlag() == 1 &&
						geojsonimportInfo.getResourceid() != null && !geojsonimportInfo.getResourceid().isEmpty()) {
					if (geojsonimportInfo.getPollinginterval() != null && geojsonimportInfo.getPollinginterval() > 0) {
						// 前回の実行から「CKANポーリング間隔」の時間が経過していない場合は実行しない
						synchronized(lastExecution) {
							Date lastExec = lastExecution.get(geojsonimportInfo.id);
							if (lastExec != null && lastExec.getTime() + geojsonimportInfo.getPollinginterval() * 1000 > now.getTime())
								continue;
							lastExecution.put(geojsonimportInfo.id, now);
						}
					}
					TimerTask timerTask = new TimerTask(geojsonimportInfo);
					timerTask.run();
				}
			}
		} catch (Exception e) {
			logger.error(lang.__("CkanPolling:background process failed."), e);
		}
	}

	/**
	 * 管理画面より変更された設定をスケジューラに反映する
	 * 
	 * @param localgovinfoid
	 */
	public void reschedule(GeojsonimportInfo geojsonimportInfo) {
		reschedule(geojsonimportInfo, false);
	}
	public void reschedule(GeojsonimportInfo geojsonimportInfo, boolean execImmediately) {
		if (geojsonimportInfo.getValid() && geojsonimportInfo.getFlag() == 1 &&
				geojsonimportInfo.getPollinginterval() != null && geojsonimportInfo.getPollinginterval() > 0) {
			if (execImmediately) {
				TimerTask timerTask = new TimerTask(geojsonimportInfo);
				timerTask.run();
			}
		}
	}

	public void execOnce(GeojsonimportInfo geojsonimportInfo) {
		TimerTask timerTask = new TimerTask(geojsonimportInfo);
		timerTask.run();
	}

	/**
	 * GroJSON 取込設定が削除されたときの処理
	 * 
	 * @param geojsonimportInfo
	 */
	public void delete(GeojsonimportInfo geojsonimportInfo) {
		synchronized(lastExecution) {
			lastExecution.remove(geojsonimportInfo.id);
		}
	}

}
