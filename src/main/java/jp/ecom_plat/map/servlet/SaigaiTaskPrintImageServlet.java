package jp.ecom_plat.map.servlet;

import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;
import java.util.Vector;

import jakarta.servlet.http.HttpServletRequest;

import org.seasar.framework.util.StringUtil;

import jp.ecom_plat.map.db.LayerInfo;
import jp.ecom_plat.map.db.MapDB;
import jp.ecom_plat.map.db.MapInfo;
import jp.ecom_plat.map.db.MapLayerInfo;
import jp.ecom_plat.map.image.MapImageBuilder;
import jp.ecom_plat.map.util.FormUtils;
import jp.ecom_plat.map.util.StringUtils;
import jp.ecom_plat.saigaitask.dto.FilterDto;

/**
 * Open-Xedge用の地図画像出力サーブレット
 */
public class SaigaiTaskPrintImageServlet extends PrintImageServlet {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	protected Map<String, String> prepareLayerParam(HttpServletRequest request, RequestParams params, MapInfo mapInfo) throws Exception {
		Map<String, String> map = new HashMap<>();
		
		// 登録情報：公開のみ印刷の場合
		String contentsLayersParam = SaigaiTaskPdfServlet.getContentsLayersParam(request, mapInfo);
		map.put("contentslayers", contentsLayersParam);

		SaigaiTaskPdfServlet.initExternalLayers(request, params, mapInfo);
		String refLayersParam = SaigaiTaskPdfServlet.getRefLayersParam(request);
		String overlayLayersParam = SaigaiTaskPdfServlet.getOverlayLayersParam(request);
		map.put("reflayers", refLayersParam);
		map.put("overlaylayers", overlayLayersParam);
		
		
		////////////////////////////////////////////////////////////////
		//ダウンロードファイル名を調整
		String mapTitle = request.getParameter("maptitle");
		if(StringUtil.isNotEmpty(mapTitle)) mapInfo.title = mapTitle;

		return map;
	}

	@Override
	protected void prepareMapImageBuilder(HttpServletRequest request, MapImageBuilder mapImageBuilder) throws Exception {
		////////////////////////////////////////////////////////////////
		//フィルタレイヤの設定
		String filterkey = FormUtils.getStringParameter(request, "filterkey");
		String filterLayerId = FormUtils.getStringParameter(request, "filterLayerId");
		if(filterkey!=null && 0<filterkey.length() && filterLayerId!=null && 0<filterLayerId.length()) {
			//Vector<Long> featureIds = FilteredFeatureId.getFilteredFeatureId(request.getSession(), filterkey);
			//pdfMapWriter.setFilter(filterLayerId, featureIds, FormUtils.getBooleanParameter(request, "grayout"));
			
			//時間パラメータ
			String timeParam = FormUtils.getStringParameter(request, "time");
			// CQLフィルター
			String cqlQuery = FilterDto.getCQLQuery(request.getSession(), filterkey, timeParam);
			if(StringUtil.isNotEmpty(cqlQuery)) {
				double grayout = FormUtils.getDoubleParameter(request, "grayout", 0);
				mapImageBuilder.setCQLFilter(filterLayerId, URLEncoder.encode(cqlQuery, "UTF-8"),  0<grayout);
			}
		}
	}

	/**
	 * <div lang="ja">
	 * layersに含まれている参照レイヤのみのWMSリクエストURL生成
	 * @param mapInfo
	 * @param layers レイヤ順は下から順に入っている
	 * @return
	 * </div>
	 * 
	 * <div lang="en">
	 * Genareta a WMS request for the reference layer included in "layers"
	 * @param mapInfo
	 * @param layers the layers are in the order from the bottom
	 * @return
	 * </div>
	 */
	public Vector<String[]> getReferenceWMSLayersUrl(HttpServletRequest request, MapInfo mapInfo, String[] layers)
	{
		MapDB mapDB = MapDB.getMapDB();
		Vector<String[]> vecUrl = new Vector<String[]>();
		
		String wmsLayerId = null;
		String wmsURL = null;
		StringBuilder wmsUrlBuffer = new StringBuilder();
		for (int i=layers.length-1; i>=0; i--) {
			MapLayerInfo mapLayerInfo = mapInfo.getMapLayerInfo(layers[i]);
			if (mapLayerInfo != null) {
				switch (mapLayerInfo.getLayerType()) {
				case LayerInfo.TYPE_REFERENCE :
					//<div lang="ja">親を取得</div>
					//<div lang="en">get the parent</div>
					String parent = mapLayerInfo.parent;
					while (true) {
						MapLayerInfo pMapLayerInfo = mapInfo.getMapLayerInfo(parent);
						if (pMapLayerInfo == null) break; //<div lang="ja">親が地図内になければ追加しない</div><div lang="en">if the parent is not in the map, we do not add</div>
						if (pMapLayerInfo.parent == null) {
							LayerInfo pLayerInfo = mapDB.getLayerInfo(pMapLayerInfo.layerId);
							if(pLayerInfo==null) pLayerInfo = LayerInfo.getSessionLayerInfo(request.getSession(), pMapLayerInfo.layerId);
							if (!pLayerInfo.layerId.equals(wmsLayerId)) {
								//<div lang="ja">親が違う場合でかつ最初以外はvecUrlに追加</div>
								//<div lang="en">if the parent is different and not the first, we add this to vecUrl</div>
								if (wmsUrlBuffer.length() > 0) vecUrl.add(new String[]{wmsLayerId, wmsURL+"&LAYERS="+wmsUrlBuffer.toString()});
								//<div lang="ja">次の親の情報設定</div>
								//<div lang="en">set the information of the next parent</div>
								wmsUrlBuffer.setLength(0);
								wmsLayerId = pLayerInfo.layerId;
								wmsURL = StringUtils.concatUrl(pLayerInfo.wmsURL, "FORMAT=" + pLayerInfo.wmsFormat);
							}
							//<div lang="ja">逆順追加 forが逆周りなのでappend</div>
							//<div lang="en">Add in reverse order. we "append" since "for" loops in reverse </div>
							if (wmsUrlBuffer.length() > 0) wmsUrlBuffer.append(",");
							LayerInfo layerInfo = mapDB.getLayerInfo(mapLayerInfo.layerId);
							if (layerInfo == null) layerInfo = LayerInfo.getSessionLayerInfo(request.getSession(), mapLayerInfo.layerId);
							if (layerInfo != null) wmsUrlBuffer.append(layerInfo.featuretypeId);
							break;
						}
						parent = pMapLayerInfo.parent;
					}
					break;
				}
			}
		}
		//<div lang="ja">最後</div>
		//<div lang="en">the last</div>
		if (wmsUrlBuffer.length() > 0) vecUrl.add(new String[]{wmsLayerId, wmsURL+"&LAYERS="+wmsUrlBuffer.toString()});
		
		return vecUrl;
	}
}
