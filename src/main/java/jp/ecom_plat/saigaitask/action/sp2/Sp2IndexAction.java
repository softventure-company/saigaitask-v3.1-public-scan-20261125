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

	@RequestMapping(value={"/sp2","/sp2/index"})
	public String index(Map<String,Object> model, MapForm mapForm) {
		model.put("MENUID_KYUUJO", MENUID_KYUUJO);
		model.put("MENUID_BUSSI", MENUID_BUSSI);
		model.put("MENUID_SONOTA", MENUID_SONOTA);
		model.put("MENUID_ALL", MENUID_ALL);
		model.put("menuid", mapForm.menuid);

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
			@PathVariable String page) {
		try {
			initMenuprocessInfos();

			// 地図のデータを取得
			mapAction.index(model, mapForm, bindingResult);

			// レイアID からメニューID への変換表 を作成する
			JSONObject json = new JSONObject();
			for (int menuId : new int[] { MENUID_KYUUJO, MENUID_BUSSI, MENUID_SONOTA }) {
				BeanMap conditions = new BeanMap();
				conditions.put("menuinfoid", menuId);
				conditions.put("deleted", false);
				List<MaplayerInfo> maplayerInfoList = maplayerInfoService.findByCondition(conditions);
				TablemasterInfo tablemasterInfo = tablemasterInfoService.findById(maplayerInfoList.get(0).tablemasterinfoid);
				json.put(tablemasterInfo.layerid, menuId);
			}
			model.put("layerIdIToMenuId", json.toString());

			model.put("MENUID_KYUUJO", MENUID_KYUUJO);
			model.put("MENUID_BUSSI", MENUID_BUSSI);
			model.put("MENUID_SONOTA", MENUID_SONOTA);
			model.put("MENUID_ALL", MENUID_ALL);
			model.put("menuid", mapForm.menuid);
			model.put("page", page);

		} catch (Exception e) {
			logger.error("", e);
		}

		return "/sp2/map";
	}
}
