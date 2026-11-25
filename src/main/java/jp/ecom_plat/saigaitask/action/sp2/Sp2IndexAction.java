package jp.ecom_plat.saigaitask.action.sp2;

import java.util.List;
import java.util.Map;
import jakarta.annotation.Resource;

import org.json.JSONObject;
import org.seasar.framework.beans.util.BeanMap;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import jp.ecom_plat.saigaitask.action.page.AbstractPageAction;
import jp.ecom_plat.saigaitask.action.page.MapAction;
import jp.ecom_plat.saigaitask.entity.db.MaplayerInfo;
import jp.ecom_plat.saigaitask.entity.db.TablemasterInfo;
import jp.ecom_plat.saigaitask.form.page.MapForm;
import jp.ecom_plat.saigaitask.service.db.MaplayerInfoService;
import jp.ecom_plat.saigaitask.service.db.TablemasterInfoService;
import jp.ecom_plat.saigaitask.util.Config;
//20261007 SV ADD START
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;

import jakarta.servlet.http.Cookie;

import org.json.JSONArray;
import org.seasar.framework.util.StringUtil;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import jp.ecom_plat.saigaitask.entity.db.MapmasterInfo;
import jp.ecom_plat.saigaitask.form.page.map.MapApiForm;
import jp.ecom_plat.saigaitask.service.Sp2Service;
import jp.ecom_plat.saigaitask.service.db.MapmasterInfoService;
import jp.ecom_plat.saigaitask.service.ecommap.MapService;
//20261007 ADD END


/**
 * 簡易スマホサイトのクラス
 */
@jp.ecom_plat.saigaitask.action.RequestScopeController
public class Sp2IndexAction extends AbstractPageAction {
	private int MENUID_KYUUJO = Integer.parseInt(Config.getString("SP2_MENUID_KYUUJO"));
	private int MENUID_BUSSI = Integer.parseInt(Config.getString("SP2_MENUID_BUSSI"));
	private int MENUID_SONOTA = Integer.parseInt(Config.getString("SP2_MENUID_SONOTA"));
	private int MENUID_ALL = Integer.parseInt(Config.getString("SP2_MENUID_ALL"));

	@Resource
	protected MapAction mapAction;
	@Resource
	protected MaplayerInfoService maplayerInfoService;
	@Resource TablemasterInfoService tablemasterInfoService;

	//20261007 SV ADD START
	/** 属性ID（SaigaiTask.properties） */
	private final String ATTR_MESSAGE = Config.getString("SP2_ATTR_MESSAGE", "attr0");
	private final String ATTR_NAME = Config.getString("SP2_ATTR_NAME", "attr1");
	private final String ATTR_STATUS = Config.getString("SP2_ATTR_STATUS", "attr2");
	private final String ATTR_POSTER = Config.getString("SP2_ATTR_POSTER", "attr3");
	private final String ATTR_ADDRESS = Config.getString("SP2_ATTR_ADDRESS", "attr4");
	private final String ATTR_KIND = Config.getString("SP2_ATTR_KIND", "attr5");
	private final String ATTR_HIDDEN = Config.getString("SP2_ATTR_HIDDEN", "attr6");
	/** 対応状況の初期値 */
	private final String STATUS_DEFAULT = Config.getString("SP2_STATUS_DEFAULT", "未対応");
	/** 種別の値 */
	private final String KIND_HINAN = Config.getString("SP2_KIND_HINAN", "避難の依頼");
	private final String KIND_BUSSI = Config.getString("SP2_KIND_BUSSI", "物資の依頼");
	/** 投稿者IDを保存するクッキー名 */
	private final String POSTER_COOKIE = Config.getString("SP2_POSTER_COOKIE", "sp2posterid");
	/** 投稿一覧に表示するカテゴリ名 */
	private static final String LABEL_BUSSI_TEIKYOU = "物資の提供";
	private static final String LABEL_SONOTA = "その他";
	private static final String LABEL_KYUUJO = "救助";

	@Resource protected MapmasterInfoService mapmasterInfoService;
	@Resource protected MapService mapService;
	@Resource protected Sp2Service sp2Service;
	/** 地物の更新・削除処理を再利用するための地図画面アクション */
	@Resource protected jp.ecom_plat.saigaitask.action.page.map.IndexAction mapIndexAction;
	//20261007 ADD END

	//20261026 SV ADD START
	/**
	 * wkt パラメータ内のカンマで List が分割されないようにする（page/map/IndexAction と同じ）.
	 * 再編集での位置変更（/sp2/api/mypost/update の wkt）で使用する。
	 */
	@org.springframework.web.bind.annotation.InitBinder("mapApiForm")
	public void initBinder(org.springframework.web.bind.WebDataBinder binder) {
		binder.registerCustomEditor(List.class, "wkt", new jp.ecom_plat.saigaitask.beans.StringToListEditor());
	}
	//20261026 ADD END

	@RequestMapping(value={"/sp2","/sp2/index"})
	public String index(Map<String,Object> model, MapForm mapForm) {
		model.put("MENUID_KYUUJO", MENUID_KYUUJO);
		model.put("MENUID_BUSSI", MENUID_BUSSI);
		model.put("MENUID_SONOTA", MENUID_SONOTA);
		model.put("MENUID_ALL", MENUID_ALL);
		model.put("menuid", mapForm.menuid);
		//20261007 SV ADD START
		putSp2Config(model);
		//20261007 ADD END

		return "/sp2/index";
	}

	/**
	 * 地図の画面を表示する
	 * @param model
	 * @param mapForm
	 * @param bindingResult
	 * @param page
	 * @return
	 */
	@RequestMapping(value="/sp2/map/{page}")
	public String map(Map<String,Object> model, MapForm mapForm, BindingResult bindingResult,
			//20261007 SV UPDATE START
			//@PathVariable String page) {
			@PathVariable String page, @RequestParam(value="kind", required=false) String kind) {
			//20261007 UPDATE END
		try {
			initMenuprocessInfos();

			// 地図のデータを取得
			mapAction.index(model, mapForm, bindingResult);

			// レイアID からメニューID への変換表 を作成する
			JSONObject json = new JSONObject();
			for (int menuId : new int[] { MENUID_KYUUJO, MENUID_BUSSI, MENUID_SONOTA }) {
				//20261007 SV UPDATE START
				//BeanMap conditions = new BeanMap();
				//conditions.put("menuinfoid", menuId);
				//conditions.put("deleted", false);
				//List<MaplayerInfo> maplayerInfoList = maplayerInfoService.findByCondition(conditions);
				//TablemasterInfo tablemasterInfo = tablemasterInfoService.findById(maplayerInfoList.get(0).tablemasterinfoid);
				//json.put(tablemasterInfo.layerid, menuId);
				String layerId = getLayerIdOfMenu(menuId);
				if (layerId != null) json.put(layerId, menuId);
				//20261007 UPDATE END
			}
			model.put("layerIdIToMenuId", json.toString());

			model.put("MENUID_KYUUJO", MENUID_KYUUJO);
			model.put("MENUID_BUSSI", MENUID_BUSSI);
			model.put("MENUID_SONOTA", MENUID_SONOTA);
			model.put("MENUID_ALL", MENUID_ALL);
			model.put("menuid", mapForm.menuid);
			model.put("page", page);

			//20261007 SV ADD START
			putSp2Config(model);
			// 種別（救助のみ：hinan=避難の依頼、bussi=物資の依頼）
			model.put("kind", StringUtil.isEmpty(kind) ? "" : kind);
			model.put("kindValue", "bussi".equals(kind) ? KIND_BUSSI : KIND_HINAN);
			// 現在のメニューの投稿先レイヤIDと地図ID（住所入力画面は地図を表示しないため、サーバ側で渡す）
			String layerId = mapForm.menuid != null ? getLayerIdOfMenu(mapForm.menuid.intValue()) : null;
			model.put("sp2LayerId", layerId == null ? "" : layerId);
			MapmasterInfo mapmaster = mapmasterInfoService.findByLocalgovInfoId(loginDataDto.getLocalgovinfoid());
			model.put("sp2MapId", mapmaster != null ? mapmaster.mapid : 0);
			// 住所入力画面のジオコーディングは Google Geocoding API をサーバ側（/sp2/api/geocode）で呼ぶ。
			// キーはブラウザに渡さず、SaigaiTask.properties の SP2_GOOGLE_MAPS_API_KEY を使う。Google 以外は想定しない。
			//20261007 ADD END

		} catch (Exception e) {
			logger.error("", e);
		}

		return "/sp2/map";
	}

	//20261007 SV ADD START
	/**
	 * 「過去の自分の投稿一覧」画面を表示する
	 * @param model
	 * @return
	 */
	@RequestMapping(value="/sp2/mylist")
	public String mylist(Map<String,Object> model) {
		putSp2Config(model);
		MapmasterInfo mapmaster = mapmasterInfoService.findByLocalgovInfoId(loginDataDto.getLocalgovinfoid());
		model.put("sp2MapId", mapmaster != null ? mapmaster.mapid : 0);
		return "/sp2/mylist";
	}

	/**
	 * 自分の投稿一覧を JSON で返す（投稿者IDで絞り込み、新しい順）
	 * @param posterId 投稿者ID（未指定ならクッキーから取得）
	 * @return JSON {"posts":[{layer,fid,orgid,menuid,category,status,message,name,hidden,created,lon,lat}...]}
	 */
	@RequestMapping(value="/sp2/api/myposts", method=RequestMethod.GET)
	@ResponseBody
	public String myposts(@RequestParam(value="posterid", required=false) String posterId) {
		JSONObject result = new JSONObject();
		try {
			posterId = resolvePosterId(posterId);
			List<String> attrIds = Arrays.asList(ATTR_MESSAGE, ATTR_NAME, ATTR_STATUS, ATTR_ADDRESS, ATTR_KIND, ATTR_HIDDEN);
			SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd");
			SimpleDateFormat timeFormat = new SimpleDateFormat("H時mm分ss秒");

			// 作成日時の新しい順に並べるため、全カテゴリの行をまとめてからソートする
			List<JSONObject> posts = new ArrayList<JSONObject>();
			for (int menuId : new int[] { MENUID_KYUUJO, MENUID_BUSSI, MENUID_SONOTA }) {
				String layerId = getLayerIdOfMenu(menuId);
				if (layerId == null) continue;
				List<BeanMap> rows = sp2Service.findPostsByPoster(layerId, ATTR_POSTER, posterId, attrIds);
				for (BeanMap row : rows) {
					JSONObject post = new JSONObject();
					post.put("layer", layerId);
					// 履歴レイヤの地物IDは _orgid（更新しても変わらない）。無ければ gid
					Object orgid = row.get("_orgid");
					post.put("fid", orgid != null ? orgid : row.get("gid"));
					post.put("gid", row.get("gid"));
					post.put("orgid", orgid);
					post.put("menuid", menuId);
					post.put("category", categoryLabel(menuId, str(row.get(ATTR_KIND))));
					post.put("status", str(row.get(ATTR_STATUS)));
					post.put("message", str(row.get(ATTR_MESSAGE)));
					post.put("name", str(row.get(ATTR_NAME)));
					post.put("address", str(row.get(ATTR_ADDRESS)));
					post.put("hidden", "1".equals(str(row.get(ATTR_HIDDEN))));
					java.util.Date created = (java.util.Date) row.get("created");
					post.put("createdMillis", created != null ? created.getTime() : 0);
					post.put("date", created != null ? dateFormat.format(created) : "");
					post.put("time", created != null ? timeFormat.format(created) : "");
					post.put("lon", row.get("lon"));
					post.put("lat", row.get("lat"));
					posts.add(post);
				}
			}
			posts.sort((a, b) -> Long.compare(b.optLong("createdMillis"), a.optLong("createdMillis")));

			result.put("success", true);
			result.put("posts", new JSONArray(posts));
		} catch (Exception e) {
			logger.error("", e);
			result = onfailJSONResponse(e);
		}
		return json(result);
	}

	/**
	 * 自分の投稿を1件取得する（本人の投稿でなければエラー）
	 * @return 登録情報 JSON（/page/map/ecommap/contents/get と同じ形式）
	 */
	@RequestMapping(value="/sp2/api/mypost/get", method=RequestMethod.GET)
	@ResponseBody
	public String mypostGet(@ModelAttribute MapApiForm mapApiForm,
			@RequestParam(value="posterid", required=false) String posterId) {
		JSONObject result = new JSONObject();
		try {
			checkOwner(mapApiForm.layer, mapApiForm.fid, posterId);
			JSONObject content = mapService.getContents(loginDataDto.getEcomUser(), mapApiForm.mid, mapApiForm.layer, mapApiForm.fid, null);
			if (content == null) throw new jp.ecom_plat.saigaitask.action.ServiceException("投稿が見つかりません。");
			result = content;
			result.put("success", true);
		} catch (Exception e) {
			logger.error("", e);
			result = onfailJSONResponse(e);
		}
		return json(result);
	}

	/**
	 * 自分の投稿を更新する（本人の投稿でなければエラー）.
	 * パラメータは /page/map/ecommap/contents/update と同じ（layer, mid, fid, attrIds, v_属性ID）
	 */
	@RequestMapping(value="/sp2/api/mypost/update", method=RequestMethod.POST)
	@ResponseBody
	public String mypostUpdate(Map<String,Object> model, @ModelAttribute MapApiForm mapApiForm,
			@RequestParam(value="posterid", required=false) String posterId) {
		try {
			checkOwner(mapApiForm.layer, mapApiForm.fid, posterId);
			// 投稿者ID・対応状況は市民側から書き換えさせない
			if (mapApiForm.attrIds != null) {
				List<String> attrIds = new ArrayList<String>(mapApiForm.attrIds);
				attrIds.remove(ATTR_POSTER);
				attrIds.remove(ATTR_STATUS);
				mapApiForm.attrIds = attrIds;
			}
			// 地図画面の更新処理をそのまま使う（結果は {"success":..,"msg":..} の JSON 文字列）
			String result = mapIndexAction.updateEMapContents(model, mapApiForm);
			response.setContentType("application/json");
			response.setCharacterEncoding("UTF-8");
			return result != null ? result : json(onfailJSONResponse(new jp.ecom_plat.saigaitask.action.ServiceException("更新できませんでした。")));
		} catch (Exception e) {
			logger.error("", e);
			return json(onfailJSONResponse(e));
		}
	}

	/**
	 * 自分の投稿を削除する（本人の投稿でなければエラー）.
	 * パラメータは /page/map/ecommap/contents/delete と同じ（layer, fid）
	 */
	@RequestMapping(value="/sp2/api/mypost/delete", method=RequestMethod.POST)
	@ResponseBody
	public String mypostDelete(Map<String,Object> model, @ModelAttribute MapApiForm mapApiForm,
			@RequestParam(value="posterid", required=false) String posterId) {
		JSONObject result = new JSONObject();
		try {
			checkOwner(mapApiForm.layer, mapApiForm.fid, posterId);
			mapIndexAction.deleteEMapContents(model, mapApiForm);
			// 削除処理は例外をログに出すだけなので、現在有効な投稿に残っていないかを確認する
			boolean stillExists = sp2Service.findPostsByPoster(mapApiForm.layer, ATTR_POSTER, resolvePosterId(posterId), new ArrayList<String>())
					.stream().anyMatch(row -> mapApiForm.fid == toLong(row.get("_orgid")) || mapApiForm.fid == toLong(row.get("gid")));
			if (stillExists) {
				throw new jp.ecom_plat.saigaitask.action.ServiceException("削除できませんでした。");
			}
			result.put("success", true);
		} catch (Exception e) {
			logger.error("", e);
			result = onfailJSONResponse(e);
		}
		return json(result);
	}

	//20261008 SV ADD START
	/**
	 * 住所（または郵便番号）を Google Geocoding API で検索する（住所入力画面用）.
	 * API キーは SaigaiTask.properties の SP2_GOOGLE_MAPS_API_KEY を使い、ブラウザには渡さない。
	 * @param address 住所または郵便番号（例：830-0037）
	 * @return {"success":true,"lon":..,"lat":..,"pref":"福岡県","city":"久留米市","town":"諏訪野町","formatted":"..."}
	 *         見つからなければ {"success":false,"status":"ZERO_RESULTS"}
	 */
	@RequestMapping(value="/sp2/api/geocode", method=RequestMethod.GET)
	@ResponseBody
	public String geocode(@RequestParam("address") String address) {
		JSONObject result = new JSONObject();
		try {
			String apiKey = Config.getString("SP2_GOOGLE_MAPS_API_KEY", "");
			if (StringUtil.isEmpty(apiKey)) {
				throw new jp.ecom_plat.saigaitask.action.ServiceException("Google API キー（SP2_GOOGLE_MAPS_API_KEY）が設定されていません。");
			}
			String url = "https://maps.googleapis.com/maps/api/geocode/json"
					+ "?address=" + java.net.URLEncoder.encode(address, "UTF-8")
					+ "&components=country:JP&region=jp&language=ja"
					+ "&key=" + java.net.URLEncoder.encode(apiKey.trim(), "UTF-8");
			java.net.http.HttpClient client = java.net.http.HttpClient.newBuilder()
					.connectTimeout(java.time.Duration.ofSeconds(10)).build();
			java.net.http.HttpRequest httpRequest = java.net.http.HttpRequest.newBuilder(java.net.URI.create(url))
					.timeout(java.time.Duration.ofSeconds(15)).GET().build();
			java.net.http.HttpResponse<String> httpResponse = client.send(httpRequest,
					java.net.http.HttpResponse.BodyHandlers.ofString(java.nio.charset.StandardCharsets.UTF_8));
			JSONObject json = new JSONObject(httpResponse.body());
			String status = json.optString("status");
			result.put("status", status);
			if ("OK".equals(status) && json.optJSONArray("results") != null && json.getJSONArray("results").length() > 0) {
				JSONObject first = json.getJSONArray("results").getJSONObject(0);
				// 該当なしの住所でも「日本」「福岡県」「久留米市」といった粗い結果が返るため、
				// 国・都道府県・市区町村レベルの結果は見つからなかった扱いにする（市役所の位置に要請が立つのを防ぐ）
				List<Object> resultTypes = first.optJSONArray("types") != null ? first.getJSONArray("types").toList() : new ArrayList<Object>();
				if (resultTypes.contains("country") || resultTypes.contains("administrative_area_level_1")
						|| resultTypes.contains("administrative_area_level_2") || resultTypes.contains("locality")) {
					result.put("success", false);
					result.put("status", "ZERO_RESULTS");
					return json(result);
				}
				JSONObject location = first.getJSONObject("geometry").getJSONObject("location");
				result.put("success", true);
				result.put("lon", location.getDouble("lng"));
				result.put("lat", location.getDouble("lat"));
				result.put("formatted", first.optString("formatted_address"));
				// 都道府県・市区町村・町名以下（sublocality は小さい順に並ぶので逆順に連結）
				String pref = "", city = "";
				List<String> town = new ArrayList<String>();
				JSONArray components = first.optJSONArray("address_components");
				for (int i = 0; components != null && i < components.length(); i++) {
					JSONObject c = components.getJSONObject(i);
					List<Object> types = c.getJSONArray("types").toList();
					String name = c.optString("long_name");
					if (types.contains("administrative_area_level_1")) pref = name;
					else if (types.contains("locality")) city = name;
					else if (types.stream().anyMatch(t -> String.valueOf(t).startsWith("sublocality"))) town.add(0, name);
					else if (types.contains("administrative_area_level_2") && StringUtil.isEmpty(city)) city = name;
				}
				result.put("pref", pref);
				result.put("city", city);
				result.put("town", String.join("", town));
			}
			else {
				result.put("success", false);
				result.put("message", json.optString("error_message"));
				logger.warn("geocode failed: status=" + status + " " + json.optString("error_message"));
			}
		} catch (Exception e) {
			logger.error("", e);
			result = onfailJSONResponse(e);
		}
		return json(result);
	}
	//20261008 ADD END

	/**
	 * JSON をレスポンスとして返す（@ResponseBody 用）
	 */
	private String json(JSONObject json) {
		response.setContentType("application/json");
		response.setCharacterEncoding("UTF-8");
		return json.toString();
	}

	private static long toLong(Object value) {
		return value instanceof Number ? ((Number) value).longValue() : -1L;
	}

	/**
	 * sp2 画面共通の設定値をモデルに入れる
	 */
	private void putSp2Config(Map<String,Object> model) {
		model.put("MENUID_KYUUJO", MENUID_KYUUJO);
		model.put("MENUID_BUSSI", MENUID_BUSSI);
		model.put("MENUID_SONOTA", MENUID_SONOTA);
		model.put("MENUID_ALL", MENUID_ALL);
		model.put("ATTR_MESSAGE", ATTR_MESSAGE);
		model.put("ATTR_NAME", ATTR_NAME);
		model.put("ATTR_STATUS", ATTR_STATUS);
		model.put("ATTR_POSTER", ATTR_POSTER);
		model.put("ATTR_ADDRESS", ATTR_ADDRESS);
		model.put("ATTR_KIND", ATTR_KIND);
		model.put("ATTR_HIDDEN", ATTR_HIDDEN);
		model.put("STATUS_DEFAULT", STATUS_DEFAULT);
		model.put("KIND_HINAN", KIND_HINAN);
		model.put("KIND_BUSSI", KIND_BUSSI);
		model.put("POSTER_COOKIE", POSTER_COOKIE);
		model.put("DETAIL_ATTRS", Config.getString("SP2_DETAIL_ATTRS", ""));
		model.put("INFO_URL", Config.getString("SP2_INFO_URL", ""));
		model.put("HELP_URL", Config.getString("SP2_HELP_URL", ""));
		// 状況地図で非表示投稿を除くための CQL（WMS の CQL_FILTER パラメータに渡す。空白を含めない）
		model.put("HIDDEN_CQL", ATTR_HIDDEN + "<>'1'");
	}

	/**
	 * メニューの投稿先レイヤIDを返す（メニューに設定された先頭の地図レイヤ）
	 * @param menuId メニューID
	 * @return レイヤID。無ければ null
	 */
	private String getLayerIdOfMenu(int menuId) {
		BeanMap conditions = new BeanMap();
		conditions.put("menuinfoid", menuId);
		conditions.put("deleted", false);
		List<MaplayerInfo> maplayerInfoList = maplayerInfoService.findByCondition(conditions);
		if (maplayerInfoList == null || maplayerInfoList.isEmpty()) return null;
		TablemasterInfo tablemasterInfo = tablemasterInfoService.findById(maplayerInfoList.get(0).tablemasterinfoid);
		return tablemasterInfo != null ? tablemasterInfo.layerid : null;
	}

	/**
	 * 投稿一覧に表示するカテゴリ名
	 */
	private String categoryLabel(int menuId, String kind) {
		if (menuId == MENUID_KYUUJO) return StringUtil.isNotEmpty(kind) ? kind : LABEL_KYUUJO;
		if (menuId == MENUID_BUSSI) return LABEL_BUSSI_TEIKYOU;
		return LABEL_SONOTA;
	}

	/**
	 * 投稿者IDを決める（パラメータ優先、無ければクッキー）
	 */
	private String resolvePosterId(String posterId) {
		if (StringUtil.isNotEmpty(posterId)) return posterId;
		Cookie[] cookies = request.getCookies();
		if (cookies != null) {
			for (Cookie cookie : cookies) {
				if (POSTER_COOKIE.equals(cookie.getName())) return cookie.getValue();
			}
		}
		return null;
	}

	/**
	 * 本人の投稿か確認する。違えば例外。
	 */
	private void checkOwner(String layerId, long fid, String posterId) {
		posterId = resolvePosterId(posterId);
		if (!sp2Service.isOwner(layerId, fid, ATTR_POSTER, posterId)) {
			throw new jp.ecom_plat.saigaitask.action.ServiceException("この投稿は編集できません。");
		}
	}

	private static String str(Object value) {
		return value == null ? "" : value.toString();
	}
	//20261007 ADD END
}
