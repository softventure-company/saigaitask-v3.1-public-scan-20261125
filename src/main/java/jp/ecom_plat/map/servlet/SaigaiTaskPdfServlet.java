/* Copyright (c) 2009 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
package jp.ecom_plat.map.servlet;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLEncoder;
import java.sql.SQLException;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.Vector;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.json.JSONArray;
import org.json.JSONObject;
import org.seasar.framework.util.Base64Util;
import org.seasar.framework.util.StringUtil;

import com.lowagie.text.pdf.BaseFont;

import jp.ecom_plat.map.db.LayerInfo;
import jp.ecom_plat.map.db.MapDB;
import jp.ecom_plat.map.db.MapInfo;
import jp.ecom_plat.map.db.MapLayerInfo;
import jp.ecom_plat.map.db.ViewInfo.ViewType;
import jp.ecom_plat.map.pdf.PdfMapWriter;
import jp.ecom_plat.map.util.FormUtils;
import jp.ecom_plat.saigaitask.dto.FilterDto;
import jp.ecom_plat.saigaitask.dto.LoginDataDto;
import jp.ecom_plat.saigaitask.service.ClearinghouseService;
import jp.ecom_plat.saigaitask.util.Config;
import jp.ecom_plat.saigaitask.util.EcommapServletContext;
import jp.ecom_plat.saigaitask.util.SaigaiTaskDBLang;
import jp.ecom_plat.saigaitask.util.SaigaiTaskLangUtils;

/**
 * レイヤのグレーアウトに対応したPDF出力サーブレット.
 * eコミの PdfServlet を移植して、グレーアウト処理を追加してある.
 * [マージ履歴]
 * 2016/10/18 trunk@3880
 *
 * <div lang="ja">
 * 地図印刷用のPFDを出力するServlet。<br/>
 * Postでのレスポンス出力の他、後からダウンロードできるように一旦ファイルで出力し、セッションにPDFファイルのパスを登録しておく。
 * </div>
 *
 * <div lang="en">
 * Servlet to output PDF for printint map. <br/>
 * To output other than POST response, first output the file, then save PDF file path to session to support later download.
 * </div>
 */
public class SaigaiTaskPdfServlet extends PdfServlet
{

	private static Logger logger = LogManager.getLogger(SaigaiTaskPdfServlet.class.getName());

	@Override
	public void init() throws ServletException
	{
		super.init();

		ResourceBundle bundle = ResourceBundle.getBundle("PathInfo", Locale.getDefault());
		String localRootUrl = Config.getGeoServerURL();

		// Open-Xedgeでは httpから始まるフルURL指定が可能
		String localLegendUrl = bundle.getString("GEOSERVER_LEGEND");
		if(!localLegendUrl.startsWith("http")) localLegendUrl = localRootUrl + localLegendUrl;
		setLocalLegendUrl(localLegendUrl);
		
		// Open-Xedgeでは httpから始まるフルURL指定が可能
		String localWmsUrl = bundle.getString("GEOSERVER_WMS");
		if(!localWmsUrl.startsWith("http")) localWmsUrl = localRootUrl + localWmsUrl;
		setLocalWmsUrl(localWmsUrl);
	}

	@Override
	public void _doPost(HttpServletRequest request, HttpServletResponse response, RequestParams params) throws IOException
	{
		// 凡例画像取得はOpen-XedgeのLegendAction経由にする（外部地図対応のため）
		String legendServletURL = Config.getRequestContextURL(request)+"/page/map/legend?";
		setLegendServletURL(legendServletURL);
		
		super._doPost(request, response, params);
	}
	
	/**
	 * 外部地図レイヤを exlayersパラメータから読み込み、reflayers・overlaylayersに追加する。
	 * 外部地図レイヤのLayerInfoはセッション上に作成する。
	 * 主題図の個別透明度に対応（セッション上で透明度変更）
	 * 
	 * @param request
	 * @param params
	 * @param mapInfo
	 * @throws Exception
	 */
	protected static void initExternalLayers(HttpServletRequest request, RequestParams params, MapInfo mapInfo) throws Exception {
		SaigaiTaskDBLang lang = SaigaiTaskLangUtils.initLang(request);
		
		// SaigaiTask 主題図の個別透明度対応
		String refLayersParam = request.getParameter("reflayers");
		{
			JSONArray refJSON = new JSONArray();
			if (refLayersParam.length() > 0) {
				refJSON = new JSONArray(refLayersParam);
				for (int i=0; i<refJSON.length(); i++) {
					JSONArray jsonArray = refJSON.getJSONArray(i);
					// eコミマップの主題図レイヤは透明度を個別で設定することができない
					// そのため、透明度を個別で設定するにはレイヤを分ける必要がある。
					// リクエストでは分ける必要があるレイヤIDは ref10#1 の様にレイヤIDの後ろに＃区切りでナンバリングして一意にしている。
					// ref10#1 というレイヤIDの場合は、ref10 のレイヤ情報をコピーしてセッションに保存する
					String layerId = jsonArray.optString(0);
					if(layerId.indexOf("#")!=-1) {
						String cloneLayerId = layerId;
						layerId  = layerId.substring(0, layerId.indexOf("#"));
						//String cloneNum = layerId.substring(layerId.indexOf("#"));
						LayerInfo layerInfo = MapDB.getMapDB().getLayerInfo(layerId);
						layerInfo.layerId = cloneLayerId; // レイヤIDだけ変える
						LayerInfo.setSessionLayerInfo(request.getSession(), layerInfo);
					}
				}
			}
		}
		// SaigaiTask 主題図画像の透明度対応
		// SaigaiTask 外部地図印刷機能
		String overlayLayersParam = request.getParameter("overlaylayers");
		{
			// 外部地図は主題図(reference)または主題図画像(overlay)に追加する
			JSONArray refJSON = new JSONArray();
			if (refLayersParam.length() > 0) {
				refJSON = new JSONArray(refLayersParam);
			}

			// MapInfo.MapLayerInfo
			Vector<MapLayerInfo> mapLayerInfos = (Vector<MapLayerInfo>) mapInfo.getMapLayerIterable();
			String key = null; // JSON のキー

			// 外部地図のLayerInfo をリクエストパラメータから作成し、セッションに保存する.
			String exLayersParam = request.getParameter("exlayers");
			if (exLayersParam!=null && exLayersParam.length() > 0) {
				JSONArray exJSON = new JSONArray(exLayersParam);
				for (int i=0; i<exJSON.length(); i++) {
					JSONArray jsonArray = exJSON.getJSONArray(i);
					String layerId = jsonArray.optString(0);

					// リクエストパラメータからレイヤ情報を生成
					JSONObject layerInfoJSON = new JSONObject(request.getParameter("layerInfo."+layerId));
					System.out.println(layerInfoJSON);

					// レイヤ種別の取得
					short layerType = 0;
					key = "type"; if(layerInfoJSON.has(key)) layerType = (short) layerInfoJSON.getInt(key);
					
					float opacity = (float) (layerInfoJSON.has("opacity") ? layerInfoJSON.getDouble("opacity") : 1);

					// 印刷リクエストに追加
					if(layerType==ClearinghouseService.LAYER_TYPE_EXTERNALMAP_WMS) {
						refJSON.put(jsonArray); // 主題図に追加
					}
					else if(layerType==ClearinghouseService.LAYER_TYPE_EXTERNALMAP_WMS_OVERLAY) { //主題図画像項目に追加
						if(StringUtil.isNotEmpty(overlayLayersParam)) overlayLayersParam+=",";
						overlayLayersParam+=layerId+":"+opacity;
					}
					else if(layerType==ClearinghouseService.LAYER_TYPE_EXTERNALMAP_XYZ) {
						if(StringUtil.isNotEmpty(overlayLayersParam)) overlayLayersParam+=",";
						overlayLayersParam+=layerId+":"+opacity;
					}
					else {
						logger.error(lang.__("External map of {0} not support for print function.", "LayerInfo.type"+layerType));
						continue;
					}

					// レイヤ情報を生成する
					LayerInfo layerInfo = new LayerInfo();
					MapLayerInfo mapLayerInfo;
					// 認証情報用
					String authData = "";
					boolean parentAuth = false;
					{
						// レイヤ情報を作成し、登録
						if(layerType==ClearinghouseService.LAYER_TYPE_EXTERNALMAP_WMS) {
							layerInfo.type = LayerInfo.TYPE_REFERENCE_WMS;
						}
						else if(layerType==ClearinghouseService.LAYER_TYPE_EXTERNALMAP_WMS_OVERLAY) {
							layerInfo.type = LayerInfo.TYPE_OVERLAY_WMS;
							key = "name"; if(layerInfoJSON.has(key)) layerInfo.name = layerInfoJSON.optString(key);
							key = "featuretypeId"; if(layerInfoJSON.has(key)) layerInfo.featuretypeId = layerInfoJSON.optString(key);
							key = "wmsLegendURL"; if(layerInfoJSON.has(key)) layerInfo.wmsLegendURL = layerInfoJSON.optString(key);
						}
						else if(layerType==ClearinghouseService.LAYER_TYPE_EXTERNALMAP_XYZ) {
							layerInfo.type = LayerInfo.TYPE_OVERLAY_XYZ;
						}
						else logger.fatal("unexpected error at PdfServlet LayerInfo.type mapping.");
						layerInfo.layerId = layerId;
						layerInfo.name = layerInfoJSON.has("name") ? layerInfoJSON.optString("name") : null;
						layerInfo.wmsURL = layerInfoJSON.has("wmsURL") ? layerInfoJSON.optString("wmsURL") : null;
						layerInfo.wmsFormat = layerInfoJSON.has("wmsFormat") ? layerInfoJSON.optString("wmsFormat") : null;
						layerInfo.params = layerInfoJSON.has("params") ? layerInfoJSON.optString("params") : null;
						String metadataId = layerInfoJSON.has("metadataId") ? layerInfoJSON.optString("metadataId") : "";
						// 認証情報があれば取得
						//String wmsProxy = layerInfoJSON.has("wmsproxy") ? layerInfoJSON.getString("wmsproxy") : null;
						if(!metadataId.equals("")){
							// username:userpassの形式に戻す
							String decodeStr = authorizationDecode(request.getSession(), metadataId);
							// こちらで認証出来ているかのフラグ
							// 子レイヤ側にのみmetadataidが登録されている場合、wmsURLは子レイヤの処理で修正する為
							if(!decodeStr.equals("")) parentAuth = true;
							layerInfo.wmsURL = setAuthorityURL(layerInfo.wmsURL, decodeStr);
						}
						layerInfo.maxZoomLevel = layerInfoJSON.has("maxZoomLevel") ? Integer.parseInt(layerInfoJSON.optString("maxZoomLevel")) : 0;
						LayerInfo.setSessionLayerInfo(request.getSession(), layerInfo);

						// 地図レイヤ情報をリクエストパラメータから作成し登録
						// type は地図画像出力で必要
						mapLayerInfo = new MapLayerInfo(layerId, layerInfo.name, layerInfo.type, /*parent*/null);
						mapLayerInfo.opacity = opacity;
						//mapLayerInfos.add(mapLayerInfo);
						mapInfo.addMapLayerInfo(mapLayerInfo);
						MapLayerInfo.setSessionMapLayerInfo(request.getSession(), mapInfo.mapId, mapLayerInfo);
					}

					// WMS の LAYERS用のレイヤ情報を生成する
					String layers = jsonArray.optString(2);
					if (layers.length()>0) {
						String[] childrenLayer = layers.split(",");
						for (int j=0; j<childrenLayer.length; j++) {
							String childLayerId = childrenLayer[j];
							// レイヤ情報
							LayerInfo childLayerInfo = layerInfo.cloneLayerInfo();
							childLayerInfo.type = LayerInfo.TYPE_REFERENCE;
							childLayerInfo.layerId = childLayerId;
							// リクエストパラメータから得られたレイヤ情報を設定
							JSONObject childLayerInfoJSON = null;
							String childLayerInfoJSONString = request.getParameter("layerInfo."+childLayerId);
							if(StringUtil.isNotEmpty(childLayerInfoJSONString)) {
								childLayerInfoJSON = new JSONObject(childLayerInfoJSONString);
								key = "name"; if(childLayerInfoJSON.has(key)) childLayerInfo.name = childLayerInfoJSON.optString(key);
								key = "featuretypeId"; if(childLayerInfoJSON.has(key)) childLayerInfo.featuretypeId = childLayerInfoJSON.optString(key);
								key = "wmsLegendURL"; if(childLayerInfoJSON.has(key)) childLayerInfo.wmsLegendURL = childLayerInfoJSON.optString(key);
								// 認証情報を確認
								String metadataId = "";
								key = "metadataId"; if(childLayerInfoJSON.has(key)) metadataId = childLayerInfoJSON.optString(key);
								if(!metadataId.equals("")){
									// username:userpassの形式に戻す
									String decodeStr = authorizationDecode(request.getSession(), metadataId);
									// 子レイヤ側にのみmetadataidが登録されている場合、wmsURLは子レイヤの処理で修正する為
									if(!parentAuth){
										layerInfo.wmsURL = setAuthorityURL(layerInfo.wmsURL, decodeStr);
									}
									layerInfo.wmsLegendURL = setAuthorityURL(layerInfo.wmsLegendURL, decodeStr);
								}
							}
							// セッションに保存
							LayerInfo.setSessionLayerInfo(request.getSession(), childLayerInfo);

							// 地図レイヤ情報をリクエストパラメータから作成し登録
							// type は地図画像出力で必要
							MapLayerInfo childMapLayerInfo = new MapLayerInfo(
									childLayerInfo.layerId,
									/*name*/null,
									childLayerInfo.type,
									/*parent*/layerInfo.layerId);
							childMapLayerInfo.opacity = mapLayerInfo.opacity;
							//mapLayerInfos.add(mapLayerInfo);
							mapInfo.addMapLayerInfo(childMapLayerInfo);
							MapLayerInfo.setSessionMapLayerInfo(request.getSession(), mapInfo.mapId, childMapLayerInfo);
						}
					}
				}
			}

			// reflayers に外部地図レイヤを含める
			refLayersParam = refJSON.toString();
		}
		
		setRefLayersParam(request, refLayersParam);
		setOverlayLayersParam(request, overlayLayersParam);
	}
	
	
	@Override
	protected void setLayers(HttpServletRequest request, RequestParams params, PdfMapWriter pdfMapWriter, MapInfo mapInfo) throws Exception {
		// 登録情報：公開のみ印刷の場合
		String contentsLayersParam = getContentsLayersParam(request, mapInfo);

		// 外部地図のパラメータを初期化
		initExternalLayers(request, params, mapInfo);
		String refLayersParam = getRefLayersParam(request);
		String overlayLayersParam = getOverlayLayersParam(request);

		//長さ0の文字列なら出力しない
		EcommapServletContext ecommapServletContext = new EcommapServletContext();
		pdfMapWriter.setLayes(ecommapServletContext, request.getParameter("baselayer"), overlayLayersParam,
				refLayersParam, request.getParameter("kmllayers"),
				contentsLayersParam, request.getParameterValues("listlayers[]"),
				params.getBoolean("memoVisible", true),
				params.getInt("mgrsPrecision", -1),
				params.getInt("mgrsDisplayType", -1),
				request.getCookies()
		);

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
				pdfMapWriter.setCQLFilter(filterLayerId, URLEncoder.encode(cqlQuery, "UTF-8"),  0<grayout);
			}
		}

		////////////////////////////////////////////////////////////////
		//ダウンロードファイル名を調整
		String mapTitle = request.getParameter("maptitle");
		if(StringUtil.isNotEmpty(mapTitle)) mapInfo.title = mapTitle;
	}
	
	public static final String KEY_REFLAYERS = "saigaitask_reflayers";
	protected static void setRefLayersParam(HttpServletRequest request, String refLayersParam) {
		request.setAttribute(KEY_REFLAYERS, refLayersParam);
	}
	protected static String getRefLayersParam(HttpServletRequest request) {
		String refLayersParam = (String) request.getAttribute(KEY_REFLAYERS);
		return refLayersParam;
	}

	public static final String KEY_OVERLAYLAYERS = "saigaitask_overlayerlayers";
	protected static void setOverlayLayersParam(HttpServletRequest request, String overlayLayersParam) {
		request.setAttribute(KEY_OVERLAYLAYERS, overlayLayersParam);
	}
	protected static String getOverlayLayersParam(HttpServletRequest request) {
		String overlayLayersParam = (String) request.getAttribute(KEY_OVERLAYLAYERS);
		return overlayLayersParam;
	}

	protected static String getContentsLayersParam(HttpServletRequest request, MapInfo mapInfo) {
		MapDB mapDB = MapDB.getMapDB();

		// 登録情報：公開のみ印刷の場合
		String contentsLayersParam = request.getParameter("contentslayers");
		if("1".equals(request.getParameter("onlyPubView"))) {
			StringBuffer onlyPubViewParamas = new StringBuffer();
			// contentslayers=c3,c2,c1
			String[] contentsLayers = contentsLayersParam.split(",");
			for (int i=0; i<contentsLayers.length; i++) {
				LayerInfo layerInfo = mapDB.getLayerInfo(contentsLayers[i]);

				// 登録情報レイヤで公開ビューレイヤを持っている場合
				if(layerInfo.isContentLayer() && StringUtil.isNotEmpty(layerInfo.getPubView())) {
					// レイヤ情報を公開ビューレイヤに入れ替える
					layerInfo = mapDB.getLayerInfo(layerInfo.getPubView());
				}
				
				// 公開ビューレイヤの場合
				if(layerInfo.isViewLayer() && layerInfo.getViewType().equals(ViewType.PUBLIC)) {
					if(0<onlyPubViewParamas.length()) onlyPubViewParamas.append(",");
						onlyPubViewParamas.append(layerInfo.layerId);
					// 地図に追加しておく（地図画像出力で必要）
					if(mapInfo.getMapLayerInfo(layerInfo.layerId)==null) {
						// type は地図画像出力で必要
						try {
							MapLayerInfo mapLayerInfo = new MapLayerInfo(layerInfo.layerId, layerInfo.name, layerInfo.type, /*parent*/null);
							mapInfo.addMapLayerInfo(mapLayerInfo);
						} catch (SQLException e) {
							logger.error("failed to add pubview maplayerinfo", e);
						}
					}
				}
			}
			contentsLayersParam = onlyPubViewParamas.toString();
		}
		return contentsLayersParam;
	}

	private static String authorizationDecode(HttpSession httpSession, String metadataId){
		String decodeStr = "";
		if(!metadataId.equals("")){
			if(httpSession.getAttribute("loginDataDto") != null){
				LoginDataDto loginDataDto = (LoginDataDto)httpSession.getAttribute("loginDataDto");
				String authData = (String)httpSession.getAttribute("Externalmapdatainfoid_" + loginDataDto.getLocalgovinfoid() + "_" + metadataId);
				// 認証情報を分解
				if(authData != null){
					authData = authData.replace("Basic ", "");
					// Decode
					byte[] decodeArr = Base64Util.decode(authData);
					decodeStr = new String(decodeArr);
				}
			}
		}
		return decodeStr;
	}

	private static String setAuthorityURL(String baseurl, String auth){
		if(baseurl==null) return null;
		String authUrl = "";
		if(!baseurl.equals("")){
			try {
				URL url = new URL(baseurl);
				StringBuffer sb = new StringBuffer();
				sb.append(url.getProtocol());
				sb.append("://");
				sb.append(auth + "@");
				sb.append(url.getAuthority());
				sb.append(url.getFile());
				sb.append(url.getRef());
				authUrl = sb.toString();
			} catch (MalformedURLException e) {
				logger.error(e.getMessage());
				//e.printStackTrace();
			}
		}
		return authUrl;
	}
}
