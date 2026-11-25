package jp.ecom_plat.saigaitask.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import jakarta.annotation.Resource;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONObject;
import org.seasar.framework.beans.util.BeanMap;

import jp.ecom_plat.saigaitask.entity.Names;
import jp.ecom_plat.saigaitask.entity.db.CkanautoimportInfo;
import jp.ecom_plat.saigaitask.entity.db.GeojsonimportInfo;
import jp.ecom_plat.saigaitask.entity.db.TrackData;
import jp.ecom_plat.saigaitask.service.db.CkanautoimportInfoService;
import jp.ecom_plat.saigaitask.service.db.GeojsonimportInfoService;
import jp.ecom_plat.saigaitask.service.db.TrackDataService;
import jp.ecom_plat.saigaitask.util.CKANUtil;
import jp.ecom_plat.saigaitask.util.Config;

@org.springframework.stereotype.Service
public class CkanautoimportService {

	private static final int DEFAULT_INTERVAL_SECONDS = 120;
	private Logger logger = LogManager.getLogger(CkanautoimportService.class);

	@Resource
	protected CkanautoimportInfoService ckanautoimportInfoService;
	@Resource
	protected GeojsonimportInfoService geojsonimportInfoService;
	@Resource
	protected TrackDataService trackDataService;
	@Resource
	protected CkanService ckanService;
	@Resource
	protected CkanPollingService ckanPollingService;
	@Resource
	protected GeojsonImportService geojsonImportService;

	/**
	 * CKAN 自動取込情報を元に、SIP4D-ZIP の GeoJSON取込設定を登録する。
	 */
	public void exec() {

		// CKAN 自動取込情報を検索し、自治体ID ごとに集める
		Map<Long, List<CkanautoimportInfo>> autoimoprtInfoMap = new HashMap<Long, List<CkanautoimportInfo>>();
		BeanMap conditions = new BeanMap();
		conditions.put(Names.ckanautoimportInfo().valid().toString(), true);
		List<CkanautoimportInfo> list = ckanautoimportInfoService.findByCondition(conditions, null, null, null, null);
		for (CkanautoimportInfo info : list) {
			autoimoprtInfoMap.computeIfAbsent(info.localgovinfoid, k -> new ArrayList<CkanautoimportInfo>()).add(info);
		}

		// 自治体ID ごとに処理
		for (Map.Entry<Long, List<CkanautoimportInfo>> entry : autoimoprtInfoMap.entrySet()) {
			Long localgovinfoid = entry.getKey();
			List<CkanautoimportInfo> autoimportInfoList = entry.getValue();

			// 災害を取得
			List<TrackData> trackDataList = trackDataService.findByCurrentTrackDatas(localgovinfoid);
			TrackData trackData = null;
			if (trackDataList.size() == 0)
				trackDataList = trackDataService.findByCurrentTrackDatas(localgovinfoid, true);
			if (trackDataList.size() > 0)
				trackData = trackDataList.get(0);
			if (trackData == null)
				continue;
			boolean isTraining = trackData.isTraining();

			// CKAN URL と API Key を取得
			String ckanurl = isTraining ? Config.getString("CKAN_URL_TRAINING") : Config.getString("CKAN_URL");
			if (StringUtils.isEmpty(ckanurl))
				continue;
			String apiKey = ckanService.getApiKey(localgovinfoid, isTraining);

			for (CkanautoimportInfo info : autoimportInfoList) {
				registerFromCkanQuery(localgovinfoid, ckanurl, apiKey, info.query, info.alertlayer != null && info.alertlayer, info.menuinfoid);
			}
		}
	}

	/**
	 * CKAN 自動取込情報の Solr クエリを OR で結合して返す
	 * @param infos
	 * @param alert
	 * @return
	 */
	private String extractQueries(List<CkanautoimportInfo> infos, boolean alert) {
		StringBuilder sb = new StringBuilder();
		for (CkanautoimportInfo info : infos) {
			String q = info.query;
			if (StringUtils.isNotBlank(q)) {
				if (sb.length() > 0) 
					sb.append(" OR ");
				sb.append('(').append(q.trim()).append(')');
			}
		}
		return sb.toString();
	}

	/**
	 * CKAN の Solr クエリを実行し、SIP4D-ZIP の GeoJSON取込設定を登録する
	 * @param localgovinfoid
	 * @param ckanurl
	 * @param apiKey
	 * @param solrQuery
	 */
	private void registerFromCkanQuery(Long localgovinfoid, String ckanurl, String apiKey, String solrQuery,
			boolean isAlertlayer, Long menuinfoid) {
		if (StringUtils.isBlank(solrQuery)) {
			return;
		}
		List<List<JSONObject>> resourcesList = CKANUtil.searchResourcesBySolrQuery(ckanurl, apiKey, solrQuery);
		for (List<JSONObject> resources : resourcesList) {
	
			// GeoJSON 取込設定を検索
			BeanMap conditions = new BeanMap();
			conditions.put(Names.geojsonimportInfo().localgovinfoid().toString(), localgovinfoid);
			conditions.put(Names.geojsonimportInfo().valid().toString(), true);
			for (JSONObject resource : resources) {
				String format = resource.optString("format", null);
				if (!"SIP4D-ZIP".equals(format))
					continue;
				String resourceid = resource.optString("id", null);
				conditions.put(Names.geojsonimportInfo().resourceid().toString(), resourceid);
				List<GeojsonimportInfo> list = geojsonimportInfoService	.findByCondition(conditions, null, null, null, null);
				// 登録済みのリソースがある場合
				if (list.size() > 0) {
					// メニューに追加
					if (menuinfoid != null) {
						geojsonImportService.addLayerToMenu(list.get(0).id, menuinfoid, 1.0f, isAlertlayer);
					}
					return;
				}
			}
	
			GeojsonimportInfo geojsonimportInfo = null;
			for (JSONObject resource : resources) {
				if (resource == null) {
					continue;
				}
	
				String format = resource.optString("format", null);
				if (!"SIP4D-ZIP".equals(format)) {
					continue;
				}
	
				String resourceid = resource.optString("id", null);
				if (StringUtils.isBlank(resourceid)) {
					continue;
				}
	
				String url = resource.optString("url", null);
				if (StringUtils.isBlank(url)) {
					continue;
				}
	
				// url が "ftp", "http", "sftp" で始まる場合意外は除外
				if (!(url.startsWith("ftp:") || url.startsWith("http:") || url.startsWith("https:") || url.startsWith("sftp:"))) {
					continue;
				}
	
				geojsonimportInfo = null;
				try {
	
					// FTP の場合はユーザ名とパスワードを取得する
					String[] userPass = null;
					if (url.startsWith("ftp://")) {
						userPass = geojsonImportService.getFtpUserPassword(localgovinfoid, url, "GEOJSON_IMPORT_FTPUSERPASSWORD");
					}
	
					// SIP4D-ZIP 取込処理を開始
					geojsonimportInfo = new GeojsonimportInfo();
					geojsonimportInfo.localgovinfoid = localgovinfoid;
					geojsonimportInfo.resourceid = resourceid;
					geojsonimportInfo.format = GeojsonImportService.FORMAT_SIP4DZIP;
					geojsonimportInfo.flag = 1;
					geojsonimportInfo.valid = true;
					geojsonimportInfo.interval = DEFAULT_INTERVAL_SECONDS;
					geojsonimportInfo.pollinginterval = DEFAULT_INTERVAL_SECONDS;
					geojsonimportInfo.url = url;
					if (userPass != null) {
						geojsonimportInfo.ftpuser = userPass[0];
						geojsonimportInfo.ftppassword = userPass[1];
					}
					geojsonimportInfo.resourcename = resource.optString("name", null);
	
					geojsonimportInfoService.insert(geojsonimportInfo);
					ckanPollingService.reschedule(geojsonimportInfo, true);
					geojsonImportService.reschedule(geojsonimportInfo, true, false, false, true);
	
					// メニューに追加
					if (menuinfoid != null) {
						geojsonImportService.addLayerToMenu(geojsonimportInfo.id, menuinfoid, 1.0f, isAlertlayer);
					}
					break;
	
				} catch (Exception e) {
					logger.error("CKAN auto import registration failed. localgovinfoid=" + localgovinfoid + " resourceid=" + resourceid, e);
					try {
						if (geojsonimportInfo != null) {
							geojsonimportInfoService.delete(geojsonimportInfo);
						}
					} catch (Exception ignored) {
					}
	
					// 通信エラーの場合は、次のリソースの登録を試みる
					if (e instanceof GeojsonImportService.GeojsonImportException) {
						GeojsonImportService.GeojsonImportException gie = (GeojsonImportService.GeojsonImportException) e;
						if (!gie.isCommunicationError())
							break;
					}
				}
			}
		}
	}

}
