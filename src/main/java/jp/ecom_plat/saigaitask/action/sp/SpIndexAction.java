package jp.ecom_plat.saigaitask.action.sp;

import java.util.List;
import java.util.Map;

import jakarta.annotation.Resource;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jp.ecom_plat.saigaitask.action.page.AbstractPageAction;
import jp.ecom_plat.saigaitask.action.page.MapAction;
import jp.ecom_plat.saigaitask.dto.MapDto;
import jp.ecom_plat.saigaitask.entity.db.MenuInfo;
import jp.ecom_plat.saigaitask.entity.db.MenuprocessInfo;
import jp.ecom_plat.saigaitask.entity.db.MenutableInfo;
import jp.ecom_plat.saigaitask.entity.db.MenutaskInfo;
import jp.ecom_plat.saigaitask.entity.db.MenutaskmenuInfo;
import jp.ecom_plat.saigaitask.entity.db.TrackmapInfo;
import jp.ecom_plat.saigaitask.entity.db.TracktableInfo;
import jp.ecom_plat.saigaitask.form.page.MapForm;
import jp.ecom_plat.saigaitask.service.LocationInfoService;
import jp.ecom_plat.saigaitask.service.db.MenutableInfoService;
import jp.ecom_plat.saigaitask.service.db.TablemasterInfoService;
import jp.ecom_plat.saigaitask.service.db.TrackmapInfoService;
import jp.ecom_plat.saigaitask.service.db.TracktableInfoService;


@jp.ecom_plat.saigaitask.action.RequestScopeController
public class SpIndexAction extends AbstractPageAction {
	public JSONArray menuprocessArray;

	@Resource
	protected MapAction mapAction;
	@Resource
	protected MenutableInfoService menutableInfoService;
	@Resource
	protected TracktableInfoService tracktableInfoService;
	@Resource
	protected TrackmapInfoService trackmapInfoService;
	@Resource
	protected TablemasterInfoService tablemasterInfoService;
	@Resource
	protected LocationInfoService locationInfoService;

	public void setupModel(Map<String,Object>model) {
		super.setupModel(model);
	}

	/**
	 * スマートフォン版の画面を表示する
	 * @param model
	 * @param mapForm
	 * @param bindingResult
	 * @return
	 */
	@RequestMapping(value={"/sp","/sp/index"})
	public String index(Map<String,Object> model, MapForm mapForm, BindingResult bindingResult) {

		try {
			checkTrackData();
			initMenuprocessInfos();

			// 地図がないメニューを削除する
			Long menuid = null;
			List<MenuprocessInfo> menuProcessInfoList = pageDto.getMenuprocessInfos();
			if (menuProcessInfoList != null) {
				for (int i = 0; i < menuProcessInfoList.size(); i++) {
					MenuprocessInfo menuProcessInfo = menuProcessInfoList.get(i);
					List<MenutaskInfo> menutaskInfoList = menuProcessInfo.getMenutaskInfos();
					for (int j = 0; j < menutaskInfoList.size(); j++) {
						MenutaskInfo menutaskInfo  = menutaskInfoList.get(j);
						List<MenutaskmenuInfo> menutaskmenuInfoList = menutaskInfo.getMenutaskmenuInfos();
						for (int k = 0; k < menutaskmenuInfoList.size(); k++) {
							MenutaskmenuInfo menutaskmenuInfo = menutaskmenuInfoList.get(k);
							MenuInfo menuInfo = menutaskmenuInfo.getMenuInfo();
							Integer menutypeid = menuInfo.menutypeid;
							// 地図があるメニュー
							if (menutypeid != null && (menutypeid == 1 || menutypeid == 3 || menutypeid == 4)) {
								// 最初のメニューを選択する
								if (menuid == null)
									menuid = menuInfo.id;
							}
							// 地図がないメニューを削除
							else {
								menutaskmenuInfoList.remove(k);
								k--;
							}
						}
						// メニュー情報が全部削除された場合はメニュータスク情報を削除する
						if (menutaskmenuInfoList.size() == 0) {
							menutaskInfoList.remove(j);
							j--;
						}
					}
					// メニュータスク情報が全部削除された場合はメニュープロセス情報を削除する
					if (menutaskInfoList.size() == 0) {
						menuProcessInfoList.remove(i);
						i--;
					}
				}
			}

			// メニューが１件もない場合はエラー
			if (menuid == null) {
				throw new RuntimeException(lang.__("Menu has not been set."));
			}

			// 地図のデータを取得
			mapForm.menuid = menuid;
			mapAction.index(model, mapForm, bindingResult);
			addMenuTableId(model, mapForm.menuid);

			// 位置情報送信の設定値を取得
			locationInfoService.setConfig(pageDto);

			// ジオコーダ
			pageDto.getFormJSON().put("geocoder", loginDataDto.getGeocoder());

		} catch (Exception e) {
			logger.error("", e);
		}

		return "/sp/index";
	}

	/**
	 * メニューの選択時にレイヤの情報を取得する
	 * @param model
	 * @param mapForm
	 * @param bindingResult
	 * @return
	 */
	@RequestMapping(value={"/sp/content"})
	public String getMap(Map<String,Object> model, MapForm mapForm, BindingResult bindingResult) {
		mapAction.index(model, mapForm, bindingResult);
		addMenuTableId(model, mapForm.menuid);
		return "/sp/content";
	}

	/**
	 * メニューテーブル情報を取得する
	 * @param model
	 * @param menuid
	 */
	private void addMenuTableId(Map<String,Object> model, Long menuid) {
		try {
			String menuTableLayer;
			List<MenutableInfo> menutableInfoList = menutableInfoService.findByMenuInfoId(menuid);
			if (menutableInfoList.isEmpty())
				return;
			MenutableInfo menutableInfo = menutableInfoList.get(0);
			if (loginDataDto.getTrackdataid() > 0) {
				TrackmapInfo trackmapInfo = trackmapInfoService.findByTrackDataId(loginDataDto.getTrackdataid());
				TracktableInfo tracktableInfo = tracktableInfoService.findByTrackmapInfoIdAndTablemasterinfoid(trackmapInfo.id, menutableInfo.tablemasterinfoid);
				menuTableLayer = tracktableInfo.layerid;
			}
			else {
				menuTableLayer = tablemasterInfoService.findById(menutableInfo.tablemasterinfoid).layerid;
			}
			MapDto mapDto = (MapDto)model.get("mapDto");
			JSONObject ecommapInfoJSON;
			ecommapInfoJSON = new JSONObject(mapDto.getEcommapInfoJSON());
			ecommapInfoJSON.put("menuTableLayer", menuTableLayer);
			mapDto.setEcommapInfoJSON(ecommapInfoJSON.toString());

		} catch (JSONException e) {
			logger.error("", e);
		}
	}

	/**
	 * 添付ファイルの画像を表示する
	 * @param model
	 * @param imageUrl
	 * @return
	 */
	@RequestMapping(value={"/sp/image"})
	public String image(Map<String,Object> model, @RequestParam String url) {
		model.put("imageUrl", url);
		return "/sp/image";
	}
}
