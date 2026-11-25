package jp.ecom_plat.saigaitask.action.page.map;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.json.JSONArray;
import org.seasar.framework.util.StringUtil;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;

import jp.ecom_plat.map.db.AttrInfo;
import jp.ecom_plat.map.db.FeatureDB;
import jp.ecom_plat.map.db.FeatureResultList;
import jp.ecom_plat.map.db.FeatureSearchCondition;
import jp.ecom_plat.map.db.LayerInfo;
import jp.ecom_plat.map.db.MapDB;
import jp.ecom_plat.map.db.MapLayerInfo;
import jp.ecom_plat.map.db.SessionGeometry;
import jp.ecom_plat.saigaitask.action.AbstractAction;
import jp.ecom_plat.saigaitask.beans.StringToListEditor;
import jp.ecom_plat.saigaitask.dto.PageDto;
import jp.ecom_plat.saigaitask.form.page.map.MapApiForm;

@jp.ecom_plat.saigaitask.action.RequestScopeController
public class GraphAction extends AbstractAction {

	protected MapApiForm mapApiForm;
	
	@Resource protected HttpSession session;
	
    @InitBinder("mapApiForm")
    public void initBinder(WebDataBinder binder, HttpServletRequest request) {
        binder.registerCustomEditor(List.class, "wkt", new StringToListEditor());
    }
	
	//@org.springframework.web.bind.annotation.RequestMapping(value="/page/map/ecommap/contents/graph", method=org.springframework.web.bind.annotation.RequestMethod.GET)
    /**
     * GET/POST 両方に対応
     * @param model
     * @param mapApiForm
     * @return
     */
	@org.springframework.web.bind.annotation.RequestMapping("/page/map/ecommap/contents/graph")
	//@ResponseBody
	public String index(Map<String,Object>model, @Valid @ModelAttribute MapApiForm mapApiForm, BindingResult bindingResult) {

		MapDB mapDB = MapDB.getMapDB();

		// パラメータチェック
		if(mapApiForm.mapId==0) {
			addRequestErrorMessage(bindingResult, lang.__("Specify mapID"));
		}
		if(StringUtil.isEmpty(mapApiForm.layer)) {
			addRequestErrorMessage(bindingResult, lang.__("Specify layerID."));
		}
		if(mapApiForm.attrIds==null || mapApiForm.attrIds.size()==0) {
			addRequestErrorMessage(bindingResult, lang.__("Specify graph data"));
		}
		if(mapApiForm.wkt==null || mapApiForm.wkt.size()==0) {
			addRequestErrorMessage(bindingResult, lang.__("Specify range.<!--2-->"));
		}

		// エラー無ければ処理実行
		if(bindingResult.getErrorCount()==0) {
			// SessionGeometry
			List<Long> times = new ArrayList<>();
			final String sessionId = session.getId(); 
			final short rangeType = SessionGeometry.TYPE_SEARCH; // 検索範囲
			
			try {
				// WKTを検索範囲として SessionGeometry に登録
				{
					List<String> wktArray = mapApiForm.wkt;
					if(wktArray!=null && 0<wktArray.size()) {
						for(String wkt : wktArray) {
							if(StringUtil.isNotEmpty(wkt)) {
								try {
									long time = SessionGeometry.insertGeometry(sessionId, rangeType, wkt);
									times.add(time);
								} catch (Exception e) {
									logger.error(e.getLocalizedMessage(), e);
								}
							}
						}
					}
				}

				// 検索対象レイヤ
				LayerInfo layerInfo = mapDB.getLayerInfo(mapApiForm.layer);
				MapLayerInfo mapLayerInfo = mapDB.getMapLayerInfo(mapApiForm.mapId, mapApiForm.layer); 
				Vector<LayerInfo> vecLayerInfo = new Vector<LayerInfo>();
				vecLayerInfo.add(layerInfo);

				// 名称属性を取得
				String nameAttrId = mapLayerInfo.attrNameId;
				if(StringUtil.isEmpty(nameAttrId)) {
					AttrInfo attrInfo = layerInfo.getFirstAttrInfo();
					if(attrInfo!=null) nameAttrId = attrInfo.attrId;
				}
				// 名称属性
				model.put("nameAttrId", nameAttrId);
				
				// 検索実行
				Map<String,String> layerQueryWhere = null;
				int attrStatus = AttrInfo.STATUS_DEFAULT;
				Vector<FeatureSearchCondition> keywords = null;
				int limit = 0;
				int offset = 0;
				boolean nameOnly = false;
				int resultGeomType = 0; // no geometry
				String sortAttrId = nameAttrId; // 名称属性でソート
				boolean desc = false;
				boolean isNot = false;
				short spatialType = 2; // 範囲に完全に含まれる //case 2: return lang.__("Include totally in range");
				double buffer = 0;
				JSONArray spatialLayer = null;
				Vector<Long> filterdFeatureIds = null;
				String attach = null;
				Date[] timeParam = mapApiForm.getTimeParams();
				FeatureResultList featureResultList = FeatureDB.searchFeatureSessionGeometry(0<times.size() ? session : null,
						mapApiForm.mapId, vecLayerInfo, layerQueryWhere, attrStatus, keywords, limit, offset,
						nameOnly, resultGeomType, sortAttrId, desc, isNot, rangeType, spatialType, buffer,
						spatialLayer, filterdFeatureIds, attach, timeParam);
				
				int geomType = 0; // no geometry
				JSONArray json = featureResultList.toJSON(geomType);

				// 出力の準備
				//response.setContentType("application/json");
				//response.setCharacterEncoding("UTF-8");
				//return json.toString();

				// グラフ表示データ属性ID
				String valueAttrId = mapApiForm.attrIds.get(0);
				AttrInfo valueAttr = layerInfo.getAttrInfo(valueAttrId);
				
				// 集計グループ
				List<String> traceNames = new ArrayList<>();
				traceNames.add(valueAttr.name);
				model.put("traceNames", net.sf.json.JSONArray.fromObject(traceNames).toString());

				model.put("times", null);

				//JSONObject graphJSON = json;
				model.put("graphJSON", json);
				

				setupModel(model);
				PageDto pageDto = new PageDto();
				//pageDto.setFormJSONFromForm(mapApiForm);
				model.put("pageDto", pageDto);

			} catch(Exception e) {
				logger.error(lang.__("Search failed."), e);
				addRequestErrorMessage(bindingResult, lang.__("Search failed.")+" :"+e.getLocalizedMessage());
			} finally {
				// SessionGeometry を削除
				for(Long time : times) {
					try {
						SessionGeometry.deleteGeometry(sessionId, rangeType, time);
					} catch(Exception e) {
						logger.error("failed to delete SessionGeometry: sessionId="+sessionId+", rangeType="+rangeType+", time="+time, e);
					}
				}
			}
		}

		return "/page/map/graph/index";
	}
}
