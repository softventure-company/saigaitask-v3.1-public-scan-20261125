package jp.ecom_plat.saigaitask.action.page.map;

import java.util.HashMap;
import java.util.Map;
import jakarta.annotation.Resource;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import jp.ecom_plat.saigaitask.action.AbstractAction;
import jp.ecom_plat.saigaitask.service.LocationInfoService;

/**
 * 位置情報受信
 */
@jp.ecom_plat.saigaitask.action.RequestScopeController
public class LocationInfoAction extends AbstractAction {
	private static Map<String, Object> syncObjects = new HashMap<>();
	private static int entryConut = 0;

	@Resource
	LocationInfoService locationInfoService;
	
	@RequestMapping("/page/map/location/update")
	@ResponseBody
	public String update(Map<String,Object> model,
			@RequestParam Double longitude,
			@RequestParam Double latitude,
			@RequestParam Boolean xicsOnly) throws Exception {

		JSONObject result = new JSONObject();
		long localgovInfoId = loginDataDto.getLocalgovinfoid();
		String deviceId = null;
		boolean isTraining = false;

		try {

			// 「入力者名」ごとに同期用のオブジェクトを生成
			Object syncObj = null;
			synchronized (syncObjects) {
				entryConut++;
				syncObj = syncObjects.get(loginDataDto.getRegistername());
				if (syncObj == null) {
					syncObj = new Object();
					syncObjects.put(loginDataDto.getRegistername(), syncObj);
				}
			}

			// 同一の入力者名どうしで排他を行う
			synchronized (syncObj) {
				// 位置情報の更新
				JSONObject ret = locationInfoService.update(loginDataDto, loginDataDto.getLocalgovInfo(), longitude, latitude, null, null, false, xicsOnly);
				result.put("update", ret);
				if (ret.has("deviceId"))
					deviceId = ret.optString("deviceId");
				if (ret.has("isTraining"))
					isTraining = ret.getBoolean("isTraining");
			}
		} finally {
			synchronized (syncObjects) {
				if (--entryConut == 0)
					syncObjects.clear();
			}
		}

		// アラート範囲のチェック
		JSONObject alert = new JSONObject("{\"alert\":false}");
		if (!xicsOnly)
			alert = locationInfoService.alert(localgovInfoId, longitude, latitude);

		// X-ICS アラートメッセージテーブル検索
		JSONObject alert2 = locationInfoService.alertFromXics(deviceId, isTraining);

		// 両方の結果をマージする
		if (alert.getBoolean("alert")) {
			if (alert2.getBoolean("alert")) {
				JSONArray alerts1 = alert.getJSONArray("alerts");
				JSONArray alerts2 = alert2.getJSONArray("alerts");
				for (int i = 0; i < alerts2.length(); i++) {
					alerts1.put(alerts2.get(i));
				}
			}
		}
		else {
			alert = alert2;
		}

		result.put("alert", alert);

		return result.toString();
	}

}
