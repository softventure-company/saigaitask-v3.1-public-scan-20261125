package jp.ecom_plat.saigaitask.action.api.v2;

import java.util.List;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import jp.ecom_plat.map.db.AttrInfo;
import jp.ecom_plat.map.db.FeatureDB;
import jp.ecom_plat.map.db.FeatureResult;
import jp.ecom_plat.map.db.FeatureResult.FileResult;
import jp.ecom_plat.map.db.LayerInfo;
import jp.ecom_plat.map.db.MapDB;
import jp.ecom_plat.saigaitask.action.RequestScopeController;
import jp.ecom_plat.saigaitask.action.api.AbstractApiAction;
import jp.ecom_plat.saigaitask.entity.db.MenuInfo;
import jp.ecom_plat.saigaitask.entity.db.MenutableInfo;
import jp.ecom_plat.saigaitask.entity.db.MenutaskmenuInfo;
import jp.ecom_plat.saigaitask.entity.db.TablelistcolumnInfo;
import jp.ecom_plat.saigaitask.entity.db.TablelistkarteInfo;
import jp.ecom_plat.saigaitask.entity.db.TablemasterInfo;
import jp.ecom_plat.saigaitask.service.TableService;
import jp.ecom_plat.saigaitask.service.db.MapmasterInfoService;
import jp.ecom_plat.saigaitask.service.db.MenuInfoService;
import jp.ecom_plat.saigaitask.service.db.MenutableInfoService;
import jp.ecom_plat.saigaitask.service.db.MenutaskmenuInfoService;
import jp.ecom_plat.saigaitask.service.db.MobileqrcodeInfoService;
import jp.ecom_plat.saigaitask.service.db.TablelistcolumnInfoService;
import jp.ecom_plat.saigaitask.service.db.TablelistkarteInfoService;
import jp.ecom_plat.saigaitask.service.db.TablemasterInfoService;
import org.json.JSONArray;
import org.json.JSONObject;

@RequestScopeController
public class ListFeaturesKarteAction extends AbstractApiAction {

	/** タスクメニュー情報サービス */
	@Resource
	protected MenutaskmenuInfoService menutaskmenuInfoService;

	/** メニュー情報サービス */
	@Resource
	protected MenuInfoService menuInfoService;

	/** メニューテーブル情報サービス */
	@Resource
	protected MenutableInfoService menutableInfoService;

	/** 地図マスター情報サービス */
	@Resource
	protected MapmasterInfoService mapmasterInfoService;

	/** テーブルマスター情報サービス */
	@Resource
	protected TablemasterInfoService tablemasterInfoService;

	@Resource
	protected TableService tableService;

	/** テーブルリストカルテ情報サービス */
	@Resource
	protected TablelistkarteInfoService tablelistkarteInfoService;

	/** テーブルリスト項目情報サービス */
	@Resource
	protected TablelistcolumnInfoService tablelistcolumnInfoService;

	/** 投稿アプリ認証QR情報サービス */
    @Resource
    protected MobileqrcodeInfoService mobileqrcodeInfoService;

	@RequestMapping("/api/v2/listFeaturesKarte")
	@Transactional(propagation=Propagation.NEVER)
	@ResponseBody
	public String index(@RequestParam(name = "taskmenuinfoid", required = true) long taskmenuinfoid,
			@RequestParam(name = "gid", required = true) long gid) {

		// 認証
		if(apiDto.authorize()==false) {
			return apiDto.error401NotAuthorized(response);
		}

		if(isGetMethod()) {
			dataSet(taskmenuinfoid, gid);
		}else {
			response.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
		}
		return null;
	}

	/**
	 * カルテ情報API (QRCode認証有)
	 * @param menutaskinfoid
	 * @param qrcodeid
	 * @return
	 */
	@RequestMapping("/api/v2/listFeaturesKarte/{qrcodeid}")
	@Transactional(propagation=Propagation.NEVER)
	@ResponseBody
	public String index(@RequestParam(name = "taskmenuinfoid", required = true) long taskmenuinfoid,
			@RequestParam(name = "gid", required = true) long gid, @PathVariable long qrcodeid) {

		// 認証
		if(apiDto.authorize()==false) {
			return apiDto.error401NotAuthorized(response);
		}

		if(isGetMethod()) {
			// 有効期限内なので処理継続
			if(mobileqrcodeInfoService.getCountByNoExpiredId(qrcodeid) > 0) {
				// JSON構築
				dataSet(taskmenuinfoid, gid);
			}else {
				logger.warn("API ERROR : "+"id="+qrcodeid+" expired ");
				response.setStatus(HttpServletResponse.SC_GONE);
				return null;
			}
		}else {
			response.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
		}
		return null;
	}

	/**
	 * 返却するJSONを構築
	 * @param menutaskinfoid
	 */
	private String dataSet(long taskmenuinfoid, long gid) {
		MapDB mapDB = MapDB.getMapDB();
		JSONArray results = new JSONArray();
		JSONObject result = new JSONObject();

		MenutaskmenuInfo menutaskmenuInfo = menutaskmenuInfoService.findById(taskmenuinfoid);
		// タスクメニュー情報がみつからなければ終了
		if(menutaskmenuInfo == null) {
			result.put("addable", "");
			result.put("deletable", "");
			result.put("attrinfos", new JSONArray());
			result.put("values", new JSONArray());
			result.put("files", new JSONArray());
			results.put(result);
			return responseJSONObject(results);
		}
		long menuinfoid = menutaskmenuInfo.menuinfoid;
		MenuInfo menuInfo = menuInfoService.findByNotDeletedId(menuinfoid);

		List<MenutableInfo> menutableInfos = menutableInfoService.findByMenuInfoId(menuInfo.id);

		try {
			for(MenutableInfo menutableInfo : menutableInfos) {
				List<TablelistkarteInfo> columnList = tablelistkarteInfoService.findByMenutableInfoId(menutableInfo.id);

				TablemasterInfo tablemasterInfo = tablemasterInfoService.findById(menutableInfo.tablemasterinfoid);
				String layerid = tablemasterInfo.layerid;
				LayerInfo layerInfo = mapDB.getLayerInfo(layerid);

				// 属性名称一覧
				JSONArray attrInfos = new JSONArray();
				// 添付ファイル一覧を格納
				JSONArray files = new JSONArray();
				FeatureResult resultList = FeatureDB.getFeatureContent(layerInfo, gid, false, true, FeatureDB.GEOM_TYPE_CENTER, null);

				// 添付ファイル一覧を取得
				files = filesSet(resultList);

				// カルテ情報有
				if(columnList.size() > 0) {

					// フィーチャリストを取得する
					for(TablelistkarteInfo tablelistkarteInfo : columnList) {
						JSONObject obj = new JSONObject();
						String attrid = tablelistkarteInfo.attrid;
						String value = resultList == null ? "" : resultList.getAttrResult(attrid).getAttrValue();

						AttrInfo attr = layerInfo.getAttrInfo(attrid);
						obj.put("attrId", attrid);
						if(!(attr.dataType == AttrInfo.DATATYPE_SELECT || attr.dataType == AttrInfo.DATATYPE_CHECKBOX))
							obj.put("dataExp", "");
						else
							obj.put("dataExp", attr.dataExp);
						obj.put("dataType", attr.dataType);
						obj.put("name", attr.name);
						obj.put("nullable", attr.nullable);
						obj.put("editable", tablelistkarteInfo.editable);
						// 値をカラム情報と一緒に格納
						obj.put("value", value);
						attrInfos.put(obj);
					}
				}
				// カルテ情報がなければ、テーブルリストカラム情報の設定を流用
				else {
					List<TablelistcolumnInfo> tablelistcolumnInfos = tablelistcolumnInfoService.findByMenutableInfoId(menutableInfo.id);

					for(TablelistcolumnInfo colinfo : tablelistcolumnInfos) {
						//JSONObject obj = new JSONObject();
						JSONObject obj = new JSONObject();
						String attrid = colinfo.attrid;
						String value = resultList == null ? "" : resultList.getAttrResult(attrid).getAttrValue();

						AttrInfo attr = layerInfo.getAttrInfo(attrid);
						obj.put("attrId", attrid);
						if(!(attr.dataType == AttrInfo.DATATYPE_SELECT || attr.dataType == AttrInfo.DATATYPE_CHECKBOX))
							obj.put("dataExp", "");
						else
							obj.put("dataExp", attr.dataExp);
						obj.put("dataType", attr.dataType);
						obj.put("name", attr.name);
						obj.put("nullable", attr.nullable);
						obj.put("editable", colinfo.editable);
						// 値をカラム情報と一緒に格納
						obj.put("value", value);
						attrInfos.put(obj);
					}
				}
				// 出力準備
				result.put("addable", menutableInfo.addable);
				result.put("deletable", menutableInfo.deletable);
				// gidはvalueからここへ変更
				result.put("gid", gid);
				result.put("attrinfos", attrInfos);
				result.put("files", files);
				results.put(result);
				responseJSONObject(results);
			}
		}catch (Exception e) {
			return Response.sendJSONError(e.getMessage(), HttpServletResponse.SC_BAD_REQUEST).execute(response);
		}
		return null;
	}

	/**
	 * 添付ファイル一覧をJSONArrayで返却する
	 * @param layerInfo
	 * @param gid
	 * @return
	 * @throws Exception
	 */
	private JSONArray filesSet(FeatureResult resultList){
		JSONArray files = new JSONArray();

		if(resultList == null) return files;
		for (int i = 0;i < resultList.countFileResult();i++) {
			JSONObject obj = new JSONObject();
			FileResult fileResult = resultList.getFileResult(i);
			obj.put("title", fileResult.title);
			obj.put("url", fileResult.url);
			files.put(obj);
		}
		return files;
	}
}
