package jp.ecom_plat.saigaitask.service.xics;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import jakarta.annotation.Resource;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.json.JSONArray;
import org.json.JSONObject;
import org.seasar.framework.beans.util.BeanMap;

import jp.ecom_plat.saigaitask.dto.LoginDataDto;
import jp.ecom_plat.saigaitask.entity.db.GroupInfo;
import jp.ecom_plat.saigaitask.entity.db.LocalgovInfo;
import jp.ecom_plat.saigaitask.entity.db.TablemasterInfo;
import jp.ecom_plat.saigaitask.entity.db.TrackData;
import jp.ecom_plat.saigaitask.entity.db.XicstableData;
import jp.ecom_plat.saigaitask.entity.names.TablemasterInfoNames;
import jp.ecom_plat.saigaitask.entity.names.XicstableDataNames;
import jp.ecom_plat.saigaitask.service.LocationInfoService;
import jp.ecom_plat.saigaitask.service.db.LocalgovInfoService;
import jp.ecom_plat.saigaitask.service.db.TablemasterInfoService;
import jp.ecom_plat.saigaitask.service.db.XicstableDataService;
import jp.ecom_plat.saigaitask.util.Config;
import jp.ecom_plat.saigaitask.util.SaigaiTaskDBLang;
import jp.ecom_plat.saigaitask.util.XicsUtil;

@org.springframework.stereotype.Service
public class DeviceLocationXicsService {
	private static final String[] XICS_DEVICE_TABLE = { "xedge_device", "xedge_training_device" };
	private static final DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
	private static final int MAX_RECORDS = Integer.parseInt(Config.getString("DEVICELOCATION_MAX_RECORDS", "1000"));
	private Logger logger = LogManager.getLogger(DeviceLocationXicsService.class);
	//private Map<String, Long> lastUpdates = new HashMap<>();

	public static StringBuilder tms = new StringBuilder();

	@Resource
	protected SaigaiTaskDBLang lang;
	@Resource
	protected XicsService xicsService;
	@Resource
	protected LocationInfoService locationInfoService;
	@Resource
	protected TablemasterInfoService tablemasterInfoService;
	@Resource
	protected LocalgovInfoService localgovInfoService;
	@Resource
	protected XicstableDataService xicstableDataService;

	public void exec() {
		try {
			if (!XicsUtil.isEnable())
				return;

			// 前回の更新時刻（time_update）をテーブルより読み込む
			Map<String, Long>[] lastUpdates = xicstableDataService.getLastUpdates(XICS_DEVICE_TABLE);

			// 大量のデータを分割して取得する
			while (!execLimited(lastUpdates))
				;

			// 今回の time_update の最大値をテーブルに保存する
			xicstableDataService.saveLastUpdates(XICS_DEVICE_TABLE, lastUpdates);

		} catch (Exception e) {
			logger.error("DeviceLocationXicsService failed.", e);
		}
	}

	private boolean execLimited(Map<String, Long>[] lastUpdatesAry) throws Exception {
		@SuppressWarnings("unchecked")
		List<JSONObject>[] records = new List[] { new ArrayList<JSONObject>(), new ArrayList<JSONObject>() };

		// 本番と訓練について実行
		boolean complete = true;
		for (int training = 0; training < 2; training++) {
			String table = XICS_DEVICE_TABLE[training];
			Map<String, Long> lastUpdates = lastUpdatesAry[training];

			// 検索条件を作成する
			StringBuilder nodeIds = new StringBuilder();
			StringBuilder where = new StringBuilder();
			// 最大更新時刻が記録されている全ノードID について実行する
			for (Entry<String, Long> ent : lastUpdates.entrySet()) {
				// 前回の更新時刻より未来のものを選択する
				if (where.length() > 0)
					where.append(" or ");
				where.append("id_node_update=x'").append(ent.getKey()).append("' and time_update > ").append(ent.getValue());
				// ノードID のカンマ区切りリストを作成
				if (nodeIds.length() > 0)
					nodeIds.append(",");
				nodeIds.append("x'").append(ent.getKey()).append("'");
			}
			// 最大更新時刻が記録されていない場合は無条件に選択
			if (nodeIds.length() > 0)
				where.append(" or id_node_update not in (").append(nodeIds).append(")");

			// search メソッド用の condition を作成
			JSONObject fsonCond = new JSONObject();
			if (where.length() > 0)
				fsonCond.put("where", where.toString());
			// 大量データを分割取得するため１回の件数を制限する
			fsonCond.put("order_by", "time_update limit " + MAX_RECORDS);

			// X-ICS 端末位置テーブル検索
		    JSONObject result = xicsService.search(table, fsonCond);
			JSONObject body = result.has("body") ? result.getJSONObject("body") : new JSONObject();
			JSONArray recs = body.has("recs") ? body.getJSONArray("recs") : new JSONArray();
			complete = complete && recs.length() <= MAX_RECORDS / 2;
			for (int i = 0; i < recs.length(); i++) {
				JSONObject record = recs.getJSONObject(i);
				records[training].add(record);

				// ノードID と更新時刻を取得
				String nodeId = record.optString("id_node_update");
				Long maxUpdate = lastUpdates.get(nodeId);
				Long timeUpdate = record.getLong("time_update");
				// 更新時刻の最大値をノードID別に記録する
				if (maxUpdate == null || maxUpdate < timeUpdate)
					lastUpdates.put(nodeId, timeUpdate);
			}
		}

		if (records[0].size() == 0 && records[1].size() == 0)
			return complete;

		// テーブルマスタ情報検索
		BeanMap conditions = new BeanMap();
		conditions.put(TablemasterInfoNames.devicelocation().toString(), true);
		conditions.put(TablemasterInfoNames.deleted().toString(), false);
		List<TablemasterInfo> tablemasterInfoList = tablemasterInfoService.findByCondition(conditions, null, null, null, null);
		for (TablemasterInfo tablemasterInfo : tablemasterInfoList) {
			Long localgovInfoId = tablemasterInfo.mapmasterInfo.localgovinfoid;

			// 災害取得
			TrackData trackData = locationInfoService.getTrackData(localgovInfoId);
			if (trackData == null)
				continue;
			LocalgovInfo localgovInfo = localgovInfoService.findById(localgovInfoId);

			// 位置情報更新処理を呼出す
			boolean isTraining = (localgovInfo.testflgmode != null && localgovInfo.testflgmode != 0) || trackData.isTraining();
			for (JSONObject rec : records[isTraining ? 1 : 0]) {

				// device_id が空のレコードは無視する
				if (StringUtils.isEmpty(rec.optString("device_id", null)))
					continue;

				// 疑似的な LoginDataDto を作成
				LoginDataDto loginDataDto = new LoginDataDto();
				loginDataDto.setLocalgovinfoid(localgovInfoId);
				GroupInfo groupInfo = new GroupInfo();
				groupInfo.ecomuser = loginDataDto.getEcomUser();
				loginDataDto.setGroupInfo(groupInfo);
				loginDataDto.setRegistername(rec.optString("user"));
				loginDataDto.setMoveby(rec.optString("move_by"));

				// 疑似的な LocalgovInfo を作成
				LocalgovInfo _localgovInfo = new LocalgovInfo();
				_localgovInfo.setId(localgovInfoId);
				_localgovInfo.setOrganization(rec.optString("organization"));

				// 位置情報レイヤへ登録
				locationInfoService.update(loginDataDto, _localgovInfo, rec.getDouble("longitude"), rec.getDouble("latitude"),
						dateFormat.parse(rec.optString("location_date")), rec.optString("device_id"), true, false);
			}
		}
		return complete;
	}

}
