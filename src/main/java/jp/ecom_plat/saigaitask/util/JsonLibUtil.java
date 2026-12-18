package jp.ecom_plat.saigaitask.util;

import org.json.JSONArray;

/**
 * net.sf.json.* → org.json.* 移行のためのユーティリティクラス
 */
public class JsonLibUtil {
	
	/**
	 * net.sf.json.JSONArray#subList(int, int) メソッドの代替
	 * @param jsonArray
	 * @param fromIndex
	 * @param toIndex
	 * @return
	 */
	public static JSONArray subList(JSONArray jsonArray, int fromIndex, int toIndex) {
		JSONArray subList = new JSONArray();
		for (int i = fromIndex; i < toIndex; i++) {
			subList.put(jsonArray.get(i));
		}
		return subList;
	}

	/**
	 * net.sf.json.JSONArray#contains(Object) メソッドの代替
	 * @param jsonArray
	 * @param obj
	 * @return
	 */
	public static boolean contains(JSONArray jsonArray, Object obj) {
		for (int i = 0; i < jsonArray.length(); i++) {
			if (jsonArray.get(i).equals(obj)) {
				return true;
			}
		}
		return false;
	}

}
