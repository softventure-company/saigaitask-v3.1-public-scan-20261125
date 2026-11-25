/* Copyright (c) 2009 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
package jp.ecom_plat.map.servlet;

import java.awt.image.BufferedImage;
import java.io.BufferedOutputStream;
import java.io.File;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.Vector;

import javax.imageio.ImageIO;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.json.JSONArray;

import de.micromata.opengis.kml.v_2_2_0.Feature;
import jp.ecom_plat.map.db.AuthInfo;
import jp.ecom_plat.map.db.LayerInfo;
import jp.ecom_plat.map.db.MapDB;
import jp.ecom_plat.map.db.MapInfo;
import jp.ecom_plat.map.db.MapLayerInfo;
import jp.ecom_plat.map.db.UserInfo;
import jp.ecom_plat.map.file.KeyFile;
import jp.ecom_plat.map.file.MemoFile;
import jp.ecom_plat.map.image.MapImageBuilder;
import jp.ecom_plat.map.log.LogFormatter;
import jp.ecom_plat.map.osw.WMSUtils;
import jp.ecom_plat.map.security.UserAuthorization;
import jp.ecom_plat.map.util.KMLCache;
import jp.ecom_plat.map.util.KMLUtils;

/**
 * <div lang="ja">
 * 地図を画像として生成するためのServlet。<br/>
 * </div>
 * <div lang="en">
 * Servlet to generate map as images. <br/>
 * </div>  
 */
public class PrintImageServlet extends HttpServlet
{
	// Logger
	private static Logger logger = LogManager.getLogger(PrintImageServlet.class.getName());
	private static final long serialVersionUID = 1L;
	
	/** DB */ 
	private MapDB mapDB;
	
	private String localRootUrl;
	
	@Override
	public void init() throws ServletException
	{
		//Initialization
		super.init();
		//MapDB
		this.mapDB = MapDB.getMapDB();
		
		ResourceBundle bundle = ResourceBundle.getBundle("PathInfo", Locale.getDefault());
		this.localRootUrl = bundle.getString("LOCAL_ROOT_URL");
	}
	
	/**
	 * 印刷ダイアログからの画像出力
	 */
	public void doGet(HttpServletRequest request, HttpServletResponse response)
	{
		this.doRequest(request, response);
	}
	public void doPost(HttpServletRequest request, HttpServletResponse response)
	{
		this.doRequest(request, response);
	}
	
	public void doRequest(HttpServletRequest request, HttpServletResponse response)
	{
		try {
			//Parameter
			RequestParams params = new RequestParams(request);
			int cid = params.getInt("cid");
			long mapId = params.getLong("mid");
			double imgWidth = params.getDouble("width");
			double imgHeight = params.getDouble("height");
			double resize = params.getDouble("resize");
			float contentsRate = params.getFloat("rate", 1.0f);
			int scale = params.getInt("scale");
			int epsg = params.getInt("epsg", 4326);
			String format = params.get("format");
			boolean memo = params.getBoolean("memo");
			boolean transparent = params.getBoolean("transparent");
			boolean download = params.getBoolean("download");
			double[] bbox = params.getBbox("bbox");
			
			//サイズ制限
			if (imgWidth*imgHeight > 4096*4096) {
				ServletUtil.printError(response, 500, "Image size is too big.");
				return;
			}
			
			//出力するレイヤID 透明度等の情報を含む 空文字とnullを区別するためgetParameterで取得
			String baseLayerParam = request.getParameter("baselayer");
			String overlayLayersParam = request.getParameter("overlaylayers");
			String refLayersParam = request.getParameter("reflayers");
			String kmllayersParam = request.getParameter("kmllayers");
			String contentsLayersParam = request.getParameter("contentslayers");
			int mgrsPrecision = params.getInt("mgrsPrecision");
			
			//メモ用のキー
			String mapkey = params.get("mapkey");
			if (mapkey != null && !KeyFile.hasKeyInfo(mapkey)) mapkey = null;
			
			MapInfo mapInfo = mapDB.getMapInfo(mapId);
			UserInfo userInfo = mapDB.getAuthIdUserInfo(UserAuthorization.getAuthorizedId(request));
			if (userInfo == null) userInfo = UserInfo.createGuestUser();
			
			if (!AuthInfo.authMapView(userInfo, cid, mapInfo)) {
				return;
			}

			// 
			Map<String, String> map = prepareLayerParam(request, params, mapInfo);
			for(Map.Entry<String, String> entry : map.entrySet()) {
				switch(entry.getKey()) {
				case "reflayers": refLayersParam = entry.getValue(); break;
				case "overlaylayers": overlayLayersParam = entry.getValue(); break;
				case "contentslayers": contentsLayersParam = entry.getValue(); break;
				default: break;
				}
			}
			
			
			//レイヤ情報取得
			Vector<LayerInfo> vecLayerInfo = new Vector<LayerInfo>();
			Vector<Feature> kmlFeatures = new Vector<Feature>();
			
			//出力用
			MapInfo printMapInfo = new MapInfo();
			//サイトとマップIDを設定 (MapImageBuilderで利用)
			printMapInfo.communityId = cid;
			printMapInfo.mapId = mapId;
			
			//MGRS Layer
			if(mgrsPrecision >= 0){
				LayerInfo mgrsLayer = new LayerInfo();
				mgrsLayer.layerId = "mrgs_layer";
				mgrsLayer.wmsURL = localRootUrl+"/map/mgrswms?precision="+ mgrsPrecision;
				mgrsLayer.type = LayerInfo.TYPE_REFERENCE_WMS;
				vecLayerInfo.add(mgrsLayer);
				printMapInfo.addMapLayerInfo(new MapLayerInfo("mrgs_layer", "mrgs_layer", LayerInfo.TYPE_REFERENCE_WMS, null));
			}
			
			//<div lang="ja">SLDServletに渡すオプション付きパラメータ</div>
			//<div lang="en">Parameters with attached options passed to SLDServlet</div>
			if (contentsLayersParam == null) {
				//指定無しなら地図の初期状態
				for (MapLayerInfo mapLayerInfo : mapInfo.getMapLayerIterable()) {
					if (mapLayerInfo.getLayerType() == LayerInfo.TYPE_LOCAL && mapLayerInfo.visible) {
						LayerInfo layerInfo = mapDB.getLayerInfo(mapLayerInfo.layerId);
						if (layerInfo != null) {
							if (AuthInfo.authLayerView(userInfo, mapInfo.communityId, layerInfo)) {
								vecLayerInfo.add(layerInfo);
								printMapInfo.addMapLayerInfo(mapLayerInfo);
							}
						}
					}
				}
			} else if (contentsLayersParam.length() >0) {
				String[] contentsLayers = contentsLayersParam.split(",");
				for (int i=0; i<contentsLayers.length; i++) {
					int idx = contentsLayers[i].indexOf(":");
					if (idx == -1) contentsLayers[i] = contentsLayers[i];
					else contentsLayers[i] = contentsLayers[i].substring(0, idx);
					String layerId = contentsLayers[i];
					LayerInfo layerInfo = mapDB.getLayerInfo(layerId);
					//if (layerInfo == null) layerInfo = LayerInfo.getSessionLayerInfo(request.getSession(), layerId);//登録情報はセッション保存されない
					if (layerInfo != null && AuthInfo.authLayerView(userInfo, mapInfo.communityId, layerInfo)) {
						vecLayerInfo.add(layerInfo);
						MapLayerInfo mapLayerInfo = mapInfo.getMapLayerInfo(layerId);
						mapLayerInfo.visible = true;
						printMapInfo.addMapLayerInfo(mapLayerInfo);
					}
				}
			}
			
			//Layers KML
			if (kmllayersParam == null) {
				for (MapLayerInfo mapLayerInfo : mapInfo.getMapLayerIterable()) {
					if (LayerInfo.getGroupType(mapLayerInfo.getLayerType()) == LayerInfo.GROUPTYPE_KML && mapLayerInfo.visible) {
						LayerInfo layerInfo = mapDB.getLayerInfo(mapLayerInfo.layerId);
						if (layerInfo != null) {
							File kmlFile = KMLCache.getKMLFile(KMLCache.getCacheRealPath(getServletContext()), layerInfo.wfsURL);
							kmlFeatures.add(KMLUtils.getFeature(kmlFile));
							vecLayerInfo.add(layerInfo);
							printMapInfo.addMapLayerInfo(mapLayerInfo);
						}
					}
				}
			} else if (kmllayersParam.length() > 0) {
				//KMLレイヤ 透明度が:の後に付く
				String[] kmlLayers = kmllayersParam.split(",");
				for (int i=0; i<kmlLayers.length; i++) {
					String[] values = kmlLayers[i].split(":");
					String layerId = values[0];
					LayerInfo layerInfo = mapDB.getLayerInfo(layerId);
					if (layerInfo != null) {
						File kmlFile = KMLCache.getKMLFile(KMLCache.getCacheRealPath(getServletContext()), layerInfo.wfsURL);
						kmlFeatures.add(KMLUtils.getFeature(kmlFile));
						vecLayerInfo.add(layerInfo);
						MapLayerInfo mapLayerInfo = mapInfo.getMapLayerInfo(layerId);
						if (values.length > 1) {
							try { mapLayerInfo.opacity = Float.parseFloat(values[1]); } catch (Exception e) {}
						}
						mapLayerInfo.visible = true;
						printMapInfo.addMapLayerInfo(mapLayerInfo);
					}
				}
			}
			
			//Layers Ref
			//レイヤ情報には親レイヤに子レイヤのIDをつけたWMS画像として登録
			//凡例は子レイヤのみ
			if (refLayersParam == null) {
				for (MapLayerInfo mapLayerInfo : mapInfo.getMapLayerIterable()) {
					if (mapLayerInfo.getGroupType() == LayerInfo.GROUPTYPE_REFERENCE) {
						LayerInfo layerInfo = mapDB.getLayerInfo(mapLayerInfo.layerId);
						if (layerInfo.type == LayerInfo.TYPE_REFERENCE_WMS) {
							String AuthorizedUrl = AuthProxyServlet.getAuthorizedUrlString(layerInfo.wmsURL, userInfo);
							if (AuthorizedUrl != null) {
								layerInfo.wmsURL = AuthorizedUrl;
							}
						}
						vecLayerInfo.add(layerInfo);
						printMapInfo.addMapLayerInfo(mapLayerInfo);
					}
				}
			} else if (refLayersParam.length() > 0) {
				//パラメータはJSON形式
				JSONArray refJSON = new JSONArray(refLayersParam);
				for (int i=0; i<refJSON.length(); i++) {
					JSONArray jsonArray = refJSON.getJSONArray(i);
					String layerId = jsonArray.optString(0);
					if (jsonArray.length() <= 2) continue;
					String layers = jsonArray.optString(2);
					if (layers.length() == 0) continue;
					//<div lang="ja">リロード対応</div>
					//<div lang="en">Support reloading</div>
					/*boolean reloadable = false;
					try {
						if (mapLayerInfo != null && mapLayerInfo.reload != null) {
							JSONObject reloadJson = new JSONObject(mapLayerInfo.reload);
							if (!reloadJson.isNull("caps")) reloadable = reloadJson.getBoolean("caps");
						}
					} catch (Exception e) { logger.warn(e); }*/
					LayerInfo layerInfo = mapDB.getLayerInfo(layerId);
					if (layerInfo == null) layerInfo = LayerInfo.getSessionLayerInfo(request.getSession(), layerId);
					if (layerInfo != null) {
						String AuthorizedUrl = AuthProxyServlet.getAuthorizedUrlString(layerInfo.wmsURL, userInfo);
						if (AuthorizedUrl != null) {
							vecLayerInfo.add(layerInfo);
							MapLayerInfo mapLayerInfo = mapInfo.getMapLayerInfo(layerId);
							try { mapLayerInfo.opacity = (float)jsonArray.getDouble(1); } catch (Exception e) {}
							mapLayerInfo.visible = true;
							printMapInfo.addMapLayerInfo(mapLayerInfo);
							String[] childrenLayer = layers.split(",");
							for (int j=0; j<childrenLayer.length; j++) {
								LayerInfo childLayerInfo = null;
								childLayerInfo = mapDB.getLayerInfo(childrenLayer[j]);
								if (childLayerInfo == null) childLayerInfo = LayerInfo.getSessionLayerInfo(request.getSession(), childrenLayer[j]);
								if (childLayerInfo != null) {
									vecLayerInfo.add(childLayerInfo);
									MapLayerInfo childMapLayerInfo = mapInfo.getMapLayerInfo(childLayerInfo.layerId);
									childMapLayerInfo.visible = true;
									printMapInfo.addMapLayerInfo(childMapLayerInfo);
								}
							}
						}
					}
				}
			}
			
			//Layers Overlay
			if (overlayLayersParam == null) {
				for (MapLayerInfo mapLayerInfo : mapInfo.getMapLayerIterable()) {
					if (LayerInfo.getGroupType(mapLayerInfo.getLayerType()) == LayerInfo.GROUPTYPE_OVERLAY && mapLayerInfo.visible) {
						LayerInfo layerInfo = mapDB.getLayerInfo(mapLayerInfo.layerId);
						if (layerInfo != null) {
							String authorizedUrl = AuthProxyServlet.getAuthorizedUrlString(layerInfo.wmsURL, userInfo);
							if (authorizedUrl != null || layerInfo.wmsURL == null) {
								layerInfo.wmsURL = authorizedUrl;
								vecLayerInfo.add(layerInfo);
								printMapInfo.addMapLayerInfo(mapLayerInfo);
							}
						}
					}
				}
			} else if (overlayLayersParam.length() > 0) {
				String[] overlayLayers = overlayLayersParam.split(",");
				for (int i=0; i<overlayLayers.length; i++) {
					String[] values = overlayLayers[i].split(":");
					String layerId = values[0];
					LayerInfo layerInfo = mapDB.getLayerInfo(layerId);
					if (layerInfo == null) layerInfo = LayerInfo.getSessionLayerInfo(request.getSession(), layerId);
					if (layerInfo != null) {
						String authorizedUrl = AuthProxyServlet.getAuthorizedUrlString(layerInfo.wmsURL, userInfo);
						if (authorizedUrl != null) {
							layerInfo.wmsURL = authorizedUrl;
							vecLayerInfo.add(layerInfo);
							MapLayerInfo mapLayerInfo = mapInfo.getMapLayerInfo(layerId);
							if (values.length > 1) {
								try { mapLayerInfo.opacity = Float.parseFloat(values[1]); } catch (Exception e) {}
							}
							mapLayerInfo.visible = true;
							printMapInfo.addMapLayerInfo(mapLayerInfo);
						}
					}
				}
			}
			
			//Layers Base
			if (baseLayerParam == null) {
				LayerInfo baseLayerInfo = null;
				for (MapLayerInfo mapLayerInfo : mapInfo.getMapLayerIterable()) {
					if (LayerInfo.getGroupType(mapLayerInfo.getLayerType()) == LayerInfo.GROUPTYPE_BASE) {
						if (mapLayerInfo.visible) {
							baseLayerInfo = mapDB.getLayerInfo(mapLayerInfo.layerId);
							break;
						} else if (baseLayerInfo == null) {
							//先頭は必ず追加
							baseLayerInfo = mapDB.getLayerInfo(mapLayerInfo.layerId);
						}
					}
				}
				if (baseLayerInfo != null) {
					String authorizedUrl = AuthProxyServlet.getAuthorizedUrlString(baseLayerInfo.wmsURL, userInfo);
					if (authorizedUrl != null || baseLayerInfo.wmsURL == null) {
						baseLayerInfo.wmsURL = authorizedUrl;
						vecLayerInfo.add(mapDB.getLayerInfo(baseLayerInfo.layerId));
						printMapInfo.addMapLayerInfo(mapInfo.getMapLayerInfo(baseLayerInfo.layerId));
					}
				}
			} else {
				String[] values = baseLayerParam.split(":");
				String baseLayerId = values[0];
				String layerId = baseLayerId;
				LayerInfo baseLayerInfo = mapDB.getLayerInfo(layerId);
				if (baseLayerInfo == null) baseLayerInfo = LayerInfo.getSessionLayerInfo(request.getSession(), layerId);
				if (baseLayerInfo != null) {
					String authorizedUrl = AuthProxyServlet.getAuthorizedUrlString(baseLayerInfo.wmsURL, userInfo);
					if (authorizedUrl != null || baseLayerInfo.wmsURL == null) {
						baseLayerInfo.wmsURL = authorizedUrl;
						vecLayerInfo.add(baseLayerInfo);
						MapLayerInfo mapLayerInfo = mapInfo.getMapLayerInfo(layerId);
						if (values.length > 1) {
							try { mapLayerInfo.opacity = Float.parseFloat(values[1]); } catch (Exception e) {}
						}
						mapLayerInfo.visible = true;
						printMapInfo.addMapLayerInfo(mapLayerInfo);
					}
				}
			}
			
			
			//権限チェック 削除するので後ろから=上に描画されている物から
			for (int i=vecLayerInfo.size()-1; i>=0; i--) {
				LayerInfo layerInfo = vecLayerInfo.get(i);
				try {
					switch (layerInfo.type) {
					case LayerInfo.TYPE_KML :
						File kmlFile = KMLCache.getKMLFile(KMLCache.getCacheRealPath(getServletContext()), layerInfo.wfsURL);
						kmlFeatures.add(KMLUtils.getFeature(kmlFile));
						break;
					}
				} catch (Exception e) { e.printStackTrace(); }
			}
			
			//メモ描画
			File memoFile = null;
			if (memo) {
				memoFile = MemoFile.getMemoFile(mapId, mapkey);
			}
			
			//塗り分け表示切替パラメータ設定
			String ruleVisible = params.get("rule");
			
			//登録情報の時間パラメータ
			String contentsTimeParam = params.get("time");
			if (contentsTimeParam == null) {
				contentsTimeParam = WMSUtils.formatWMSTime(WMSUtils.getCurrentUTCDate());
			}
			//レイヤ個別の時間パラメータ 登録情報はレイヤ単位、主題図はサーバ単位、主題図画像はレイヤ単位
			//カンマ区切り "レイヤID1,時間1,レイヤID2,時間2"
			HashMap<String, String> layerTimeParams = new HashMap<String, String>();
			if (params.has("layertimes")) {
				String val = params.get("layertimes");
				if (val != null) {
					String[] values = val.split(",");
					for (int i=1; i<values.length; i=i+2) {
						layerTimeParams.put(values[i-1], values[i]);
					}
				}
			}
			
			MapImageBuilder mapImageBuilder = new MapImageBuilder();
			prepareMapImageBuilder(request, mapImageBuilder);
			//時間パラメータを設定
			mapImageBuilder.setTimeParams(contentsTimeParam, layerTimeParams);
			
			//レイヤ個別のスタイルIDパラメータ 登録情報はレイヤ単位
			//カンマ区切り "レイヤID1,スタイル1,レイヤID2,スタイル2"
			HashMap<String, String> layerStyleParams = new HashMap<String, String>();
			if (params.has("layerstyles")) {
				String val = params.get("layerstyles");
				if (val != null) {
					String[] values = val.split(",");
					for (int i=1; i<values.length; i=i+2) {
						layerStyleParams.put(values[i-1], values[i]);
					}
				}
			}
			//スタイルパラメータを設定
			mapImageBuilder.setStyleParams(layerStyleParams);
			
			BufferedImage imgBase = mapImageBuilder.createMapImage(mapDB, printMapInfo, vecLayerInfo, ruleVisible, bbox, 4326, imgWidth, imgHeight, scale, resize, contentsRate, kmlFeatures, epsg, memoFile, transparent, null);
			
			//Output
			if (download) {
				String fileName = mapInfo.title.replaceAll(" |#|\\?|\\/|\\\"|\\\\'", "");
				//WindowsのFirefox
				if (request.getHeader("User-Agent").indexOf("Firefox") > -1 && request.getHeader("User-Agent").indexOf("Windows") > -1) {
					fileName = new String((fileName).getBytes("Shift-JIS"), "iso-8859-1");
				} else {
					fileName = URLEncoder.encode(fileName, "UTF-8");
				}
				if ("image/jpeg".equals(format)) fileName += ".jpg";
				else fileName += ".png";
				response.setHeader("Content-Disposition", "attachment; filename=" + fileName);
			}
			
			BufferedOutputStream out = new BufferedOutputStream(response.getOutputStream());
			if ("image/jpeg".equals(format)) {
				response.setContentType("image/jpeg");
				/*JPEGEncodeParam encodeParam = new JPEGEncodeParam();
				encodeParam.setQuality(0.90f);
				ImageEncoder encoder = JPEGCodec.createImageEncoder("jpeg", out, encodeParam);
				encoder.encode(imgBase);*/
				ImageOutputStream ios = ImageIO.createImageOutputStream(out);
				ImageWriter iw = (ImageWriter) ImageIO.getImageWritersByFormatName("jpeg").next();
				iw.setOutput(ios);
				iw.write(imgBase);
				ios.close();
			} else {
				response.setContentType("image/png");
				ImageOutputStream ios = ImageIO.createImageOutputStream(out);
				ImageWriter iw = (ImageWriter) ImageIO.getImageWritersByFormatName("png").next();
				iw.setOutput(ios);
				iw.write(imgBase);
				ios.close();
			}
			out.close();
			
		} catch (Exception e) {
			logger.error(request.getRequestURL()+LogFormatter.format(e, true));
			e.printStackTrace();
		}
	}

	protected void prepareMapImageBuilder(HttpServletRequest request, MapImageBuilder mapImageBuilder) throws Exception {
	}

	protected Map<String, String> prepareLayerParam(HttpServletRequest request, RequestParams params, MapInfo mapInfo) throws Exception {
		return new HashMap<>();
	}
	
}
