package jp.ecom_plat.saigaitask.service.xics;


import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.annotation.Resource;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.json.JSONArray;
import org.json.JSONObject;
import jp.ecom_plat.saigaitask.dto.LoginDataDto;
import jp.ecom_plat.saigaitask.entity.db.LocalgovInfo;
import jp.ecom_plat.saigaitask.entity.db.Sip4duploadInfo;
import jp.ecom_plat.saigaitask.entity.db.TrackData;
import jp.ecom_plat.saigaitask.form.xics.XicsGeospatialForm;
import jp.ecom_plat.saigaitask.service.LocationInfoService;
import jp.ecom_plat.saigaitask.service.Sip4dZipMicroService;
import jp.ecom_plat.saigaitask.service.db.LocalgovInfoService;
import jp.ecom_plat.saigaitask.service.db.MapmasterInfoService;
import jp.ecom_plat.saigaitask.service.db.Sip4duploadInfoService;
import jp.ecom_plat.saigaitask.service.db.TablemasterInfoService;
import jp.ecom_plat.saigaitask.service.db.TracktableInfoService;
import jp.ecom_plat.saigaitask.service.db.XicstableDataService;
import jp.ecom_plat.saigaitask.util.Config;
import jp.ecom_plat.saigaitask.util.SaigaiTaskDBLang;
import jp.ecom_plat.saigaitask.util.XicsUtil;


@org.springframework.stereotype.Service
public class GeospatialXicsService {
	private static final String[] XICS_GEOSPATIAL_TABLE = { "xedge_feature", "xedge_training_feature" };
	private static final  String XICS_ATTACHEFILE_PATH = Config.getString("XICS_ATTACHEFILE_PATH");
	private Logger logger = LogManager.getLogger(GeospatialXicsService.class);

	@Resource
	protected SaigaiTaskDBLang lang;
	@Resource
	protected XicsService xicsService;
	@Resource
	protected TracktableInfoService tracktableInfoService;
	@Resource
	protected Sip4dZipMicroService sip4dZipMicroService;
	@Resource
	protected Sip4duploadInfoService sip4duploadInfoService;
	@Resource
	protected LocalgovInfoService localgovInfoService;
	@Resource
	protected MapmasterInfoService mapmasterInfoService;
	@Resource
	protected LocationInfoService locationInfoService;
	@Resource
	protected TablemasterInfoService tablemasterInfoService;
	@Resource
	protected XicstableDataService xicstableDataService; 


	public void exec() {
		try {
			if (!XicsUtil.isEnable())
				return;

			// 前回の更新時刻（time_update）をテーブルより読み込む
			Map<String, Long>[] lastUpdates = xicstableDataService.getLastUpdates(XICS_GEOSPATIAL_TABLE);
			@SuppressWarnings("unchecked")
			List<JSONObject>[] records = new List[] { new ArrayList<JSONObject>(), new ArrayList<JSONObject>() };

			// 本番と訓練について実行
			for (int training = 0; training < 2; training++) {
				Map<String, Long> maxUpdates = new HashMap<>(lastUpdates[training]);
				String table = XICS_GEOSPATIAL_TABLE[training];

				// X-ICS 地理空間情報テーブル検索
				JSONObject result = xicsService.getIds(table);
				JSONObject body = result.has("body") ? result.getJSONObject("body") : new JSONObject();
				JSONArray ids = body.has("ids") ? body.getJSONArray("ids") : new JSONArray();
				for (int i = 0; i < ids.length(); i++) {
					String id = ids.getJSONObject(i).optString("id_record");
					JSONObject record = xicsService.readRecoed(table, id);
					JSONObject rec = record.getJSONObject("body").getJSONArray("recs").getJSONObject(0);
					
					// sip4d_zip が nullのレコードはスキップする
					if (StringUtils.isEmpty(rec.optString("sip4d_zip")))
						continue;

					// ノードID と更新時刻を取得
					String nodeId = rec.optString("id_node_update");
					Long lastUpdate = lastUpdates[training].get(nodeId);
					Long maxUpdate = maxUpdates.get(nodeId);
					Long timeUpdate = rec.getLong("time_update");

					// 前回の更新時刻より未来の場合のみ更新を行う
					if (lastUpdate == null || lastUpdate < timeUpdate) {
						if (maxUpdate == null || maxUpdate < timeUpdate)
							maxUpdates.put(nodeId, timeUpdate);
						records[training].add(rec);
						logger.debug("GeospatialXicsService: trainig=" + training + " zip=" + rec.optString("sip4d_zip"));
					}
				}
				lastUpdates[training] = maxUpdates;
			}

			// 今回の time_update の最大値をテーブルに保存する
			xicstableDataService.saveLastUpdates(XICS_GEOSPATIAL_TABLE, lastUpdates);

			if (records[0].size() == 0 && records[1].size() == 0)
				return;

			// SIP4Dアップロード設定検索
			List<Sip4duploadInfo> sip4duploadInfoList = sip4duploadInfoService.findAll();
			for (Sip4duploadInfo sip4duploadInfo : sip4duploadInfoList) {
				// 有効無効設定をチェック
				if (!sip4duploadInfo.getValid())
					continue;

				// 自治体情報取得
				LocalgovInfo localgovInfo = localgovInfoService.findById(sip4duploadInfo.getLocalgovinfoid());

				// 災害取得 (起動中の災害名とX-ICSの災害名の一致は考慮しない)
				TrackData trackData = locationInfoService.getTrackData(localgovInfo.id);
				if (trackData == null)
					continue;

				// μSIP4D-ZIP インポート処理を呼出す
				for (JSONObject rec : records[trackData.isTraining() || (localgovInfo.testflgmode != null && localgovInfo.testflgmode != 0) ? 1 : 0]) {
				// for (JSONObject rec : records[trackData.isTraining() ? 1 : 0]) {
					// みちのくアラート暫定処置
					// サイトコードは必須とする
					if (StringUtils.isEmpty(localgovInfo.sitecode) || StringUtils.isEmpty(rec.optString("sitecode")) )
						continue;
					// 自ノードかつサイトコードが同じの場合はインポートしない
					if (xicsService.retMine(rec) && localgovInfo.sitecode.equals(rec.optString("sitecode")))
						continue;

					LoginDataDto loginDataDto = new LoginDataDto();
					loginDataDto.setLocalgovinfoid(localgovInfo.id);

					XicsGeospatialForm xicsGeospatialForm = new XicsGeospatialForm();
					xicsGeospatialForm.setTtid(rec.optString("ttid"));
					xicsGeospatialForm.setUploaded(rec.optString("uploaded"));
					xicsGeospatialForm.setInformationDate(rec.optString("information_date"));
					xicsGeospatialForm.setDisasterName(rec.optString("disaster_name"));
					xicsGeospatialForm.setCode(rec.optString("code"));
					File zipfile = new File(rec.optString("sip4d_zip"));
					String zip = XICS_ATTACHEFILE_PATH + File.separator + zipfile.getName();
					xicsGeospatialForm.setSip4dZip(zip);
					xicsGeospatialForm.setSitecode(rec.optString("sitecode"));
					xicsGeospatialForm.setOrganization(rec.optString("organization"));

					logger.debug("GeospatialXicsService call sip4dZipMicroService");
					sip4dZipMicroService.importMicroSIP4DZip(loginDataDto, xicsGeospatialForm, sip4duploadInfo);
				}
			}

		} catch (Exception e) {
			logger.error(lang.__("GeospatialXicsService failed."), e);
		}
	}

}
