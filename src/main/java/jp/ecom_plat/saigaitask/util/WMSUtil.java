package jp.ecom_plat.saigaitask.util;
 
import java.awt.image.BufferedImage;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URLEncoder;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Vector;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
 
import javax.imageio.ImageIO;
 
import jp.ecom_plat.map.db.LayerInfo;
import jp.ecom_plat.map.osw.WMSUtils;
import jp.ecom_plat.map.servlet.ServletUtil;
import jp.ecom_plat.saigaitask.action.ServiceException;
import jp.ecom_plat.saigaitask.entity.db.AuthorizationInfo;
import jp.ecom_plat.saigaitask.service.ClearinghouseService;
 
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.geotools.ows.wms.CRSEnvelope;
import org.geotools.ows.wms.Layer;
import org.geotools.data.ows.Service;
import org.geotools.data.ows.OperationType;
import org.geotools.ows.wms.StyleImpl;
import org.geotools.ows.wms.WMSCapabilities;
import org.geotools.ows.wms.response.WMSGetCapabilitiesResponse;
import org.geotools.geometry.jts.JTS;
import org.geotools.referencing.CRS;
import org.geotools.api.referencing.crs.CRSAuthorityFactory;
import org.geotools.api.referencing.crs.CoordinateReferenceSystem;
import org.geotools.api.referencing.operation.MathTransform;
import org.seasar.framework.util.ArrayUtil;
import org.seasar.framework.util.Base64Util;
 
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
 
/**
 *
 */
public class WMSUtil extends WMSUtils {
 
	static Logger logger = LogManager.getLogger(WMSUtil.class);
 
	/**
	 * CapabilitiesのURLから範囲を取得 
	 * @param wmsCapsUrl 
	 * @param layerId 
	 * @return 
	 * @throws IOException 
	 * @throws NoSuchAlgorithmException 
	 * @throws MalformedURLException 
	 * @throws KeyManagementException
	 */
	public static CRSEnvelope getWMSBoundingBox(String wmsCapsUrl, String layerId)
			throws KeyManagementException, MalformedURLException, NoSuchAlgorithmException, IOException, URISyntaxException
	{
		WMSCapabilities caps = null;
		CRSEnvelope bbox = null;
		
		//GetCapabilitiesリクエストパラメータ追加
		//クリアリングハウス検索の結果の場合はcswidがあるので除外
		String chkUrl = wmsCapsUrl.replace('?','&').toUpperCase();//パラメータ確認のマッチング用に?を&に置換
		if (chkUrl.indexOf("&SERVICE=CSW") == -1 && !wmsCapsUrl.endsWith(".xml")) {
			if (wmsCapsUrl.indexOf("?") == -1) wmsCapsUrl += "?";
			if (chkUrl.indexOf("&REQUEST=") == -1) wmsCapsUrl += "&REQUEST=GetCapabilities";
			else wmsCapsUrl = wmsCapsUrl.replaceAll("REQUEST=[^\\&]+","&REQUEST=GetCapabilities");
			if (chkUrl.indexOf("&SERVICE=") == -1) wmsCapsUrl += "&SERVICE=WMS";
			if (chkUrl.indexOf("&VERSION=") == -1) wmsCapsUrl += "&VERSION=1.1.1";
		}
 
		logger.debug("wmsCapsUrl: "+wmsCapsUrl);
		logger.debug("layerId: "+layerId);
 
		HttpURLConnection conn = ServletUtil.getHttpConnection(wmsCapsUrl, false);
		//conn.setRequestProperty("Referer", siteUrl);//クリアリングハウス対応
		//WMSCapabilities取得
		caps = WMSUtils.getWMSCapabilities(new URI(wmsCapsUrl).toURL());
		conn.disconnect();
 
		if(caps!=null) {
			bbox = caps.getLayer().getLatLonBoundingBox();
 
			// レイヤID指定があれば対象レイヤから範囲を取得する
			if(StringUtils.isNotEmpty(layerId)) {
				List<Layer> layers = caps.getLayerList();
				for(Layer layer : layers) {
					if(layerId.equals(layer.getName())) {
						bbox = layer.getLatLonBoundingBox();
					}
				}
			}
		}
 
		return bbox;
	}
 
	/**
	 * CapabilitiesのURLからLayerInfoを生成
	 * @param wmsCapsUrl 
	 * @param metadataUrl 
	 * @param siteUrl 
	 * @param layerId 
	 * @param layerIds 特定のレイヤだけ取得する場合は配列でレイヤIDを指定する.
	 * @return 
	 * @throws SQLException 
	 * @throws KeyManagementException 
	 * @throws MalformedURLException 
	 * @throws NoSuchAlgorithmException 
	 * @throws IOException 
	 */
	public static Vector<LayerInfo> getWMSCapsLayerInfo(String wmsCapsUrl, String metadataUrl, String siteUrl, String layerId, String[] layerIds, AuthorizationInfo authorizationInfo)
			throws SQLException, KeyManagementException, MalformedURLException, NoSuchAlgorithmException, IOException, URISyntaxException
	{
		WMSCapabilities caps = null;
		OperationType getMap = null;
		//String wmsName = "";
		String wmsTitle = "";
		String wmsGetMapURL = "";
		String wmsLegendURL = "";
		String wmsFeatureURL = "";
		
		//CRSEnvelope bbox = null;
		
		String wmsAbstract = "";
		String attribution = "";
		
		//GetCapabilitiesリクエストパラメータ追加
		//クリアリングハウス検索の結果の場合はcswidがあるので除外
		String chkUrl = wmsCapsUrl.replace('?','&').toUpperCase();//パラメータ確認のマッチング用に?を&に置換
		if (chkUrl.indexOf("&SERVICE=CSW") == -1 && !wmsCapsUrl.endsWith(".xml")) {
			if (wmsCapsUrl.indexOf("?") == -1) wmsCapsUrl += "?";
			if (chkUrl.indexOf("&REQUEST=") == -1) wmsCapsUrl += "&REQUEST=GetCapabilities";
			else {
				wmsCapsUrl = wmsCapsUrl.replaceAll("REQUEST=[^\\&]+","&REQUEST=GetCapabilities");
				wmsCapsUrl = wmsCapsUrl.replaceAll("request=[^\\&]+","&REQUEST=GetCapabilities");
			}
			if (chkUrl.indexOf("&SERVICE=") == -1) wmsCapsUrl += "&SERVICE=WMS";
			if (chkUrl.indexOf("&VERSION=") == -1) wmsCapsUrl += "&VERSION=1.1.1";
			if (chkUrl.indexOf("&FORMAT=") == -1) wmsCapsUrl += "&FORMAT=text/xml";
			else {
				// wmsCapsUrlにGetMapURLが指定されている場合に format=image/png が指定されているのでxml指定で上書きする
				wmsCapsUrl = wmsCapsUrl.replaceAll("FORMAT=[^\\&]+","&FORMAT=text/xml");
				wmsCapsUrl = wmsCapsUrl.replaceAll("format=[^\\&]+","&FORMAT=text/xml");
			}
		}
		// 連続した&を除去する
		while(0<wmsCapsUrl.indexOf("&&")) {
			wmsCapsUrl = wmsCapsUrl.replaceAll("&&", "&");
		}
		
		logger.debug("wmsCapsUrl: "+wmsCapsUrl);
		logger.debug("layerId: "+layerId);
 
		HttpURLConnection conn = ServletUtil.getHttpConnection(wmsCapsUrl, false);
		conn.setRequestProperty("Referer", siteUrl);//クリアリングハウス対応
		if(authorizationInfo!=null) {
			String authData = authorizationInfo.username + ":" + authorizationInfo.userpass;
			String authorizationHeader = "Basic " + Base64Util.encode(authData.getBytes());
			conn.setRequestProperty("Authorization", authorizationHeader);
		}
		//WMSCapabilities取得
		caps = WMSUtils.getWMSCapabilities(new URI(wmsCapsUrl).toURL());
		conn.disconnect();
 
		if(caps==null) {
			logger.error("wmsCapsUrl: "+wmsCapsUrl);
			return new Vector<LayerInfo>();
		}
		//bbox = caps.getLayer().getLatLonBoundingBox();
		
		//WMS URLs
		try {
			getMap = caps.getRequest().getGetMap();
			wmsGetMapURL = getMap.getGet().toString();
			if (wmsGetMapURL.endsWith(".xml?")) wmsGetMapURL = wmsGetMapURL.substring(0, wmsGetMapURL.length()-1);
			else if (wmsGetMapURL.indexOf('?') != wmsGetMapURL.length()-1) wmsGetMapURL.substring(0, wmsGetMapURL.length()-1);
		} catch (Exception e) {}
		try {
			OperationType getLegendGraphic = caps.getRequest().getGetLegendGraphic();
			if (getLegendGraphic != null ) {
				if(getLegendGraphic.getGet() != null)
					wmsLegendURL = getLegendGraphic.getGet().toString();
			}
		} catch (Exception e) {}
		try {
			OperationType getFeatureInfo = caps.getRequest().getGetFeatureInfo();
			if (getFeatureInfo != null && getFeatureInfo.getGet() != null) wmsFeatureURL = getFeatureInfo.getGet().toString();
		} catch (Exception e) {}
		
		Service service = caps.getService();
		if (service != null) {
			//wmsName = service.getName();
			wmsTitle = service.getTitle();
			if (wmsAbstract.length() == 0) wmsAbstract = service.get_abstract();
		}
		if (wmsAbstract == null)  wmsAbstract = "";
		
		Vector<LayerInfo> vecLayerInfo = new Vector<LayerInfo>();
		
		vecLayerInfo.add(
			LayerInfo.createRemoteLayerInfo(
				layerId, wmsTitle, wmsAbstract, LayerInfo.STATUS_DEFAULT, ClearinghouseService.LAYER_TYPE_EXTERNALMAP_WMS, 0, 0, attribution, null,
				null, null, null, wmsGetMapURL, "image/png", wmsLegendURL, wmsFeatureURL,
				null, null, metadataUrl)
		);
		
		//子のレイヤ
		//List<Layer> layers = caps.getLayerList(); // ※ getLayerList() は親レイヤ＋すべての子レイヤを取得する
		List<Layer> layers = new ArrayList<>(Arrays.asList(caps.getLayer().getChildren()));
		int idx = 0;
		for (int i=0; i<layers.size(); i++) {
			// 親レイヤの場合
			List<Layer> children = layers.get(i).getLayerChildren();
			if(children!=null && 0<children.size()) {
				layers.addAll(children);
				// layersが階層構造になっているレイヤIDもWMS指定可能なため、continueせず、レイヤ情報を作成する
				//continue;
			}
			
			String featureTypeId = layers.get(i).getName();
			if (featureTypeId != null) {
				// LAYERS にレイヤIDの指定がある場合は、指定されたレイヤIDのみレイヤ情報を取得する
				if(layerIds!=null && 0<layerIds.length) {
					if(ArrayUtil.indexOf(layerIds, featureTypeId)==-1) {
						continue;
					}
				}
				String childId = layerId+"_"+(idx++);
				String name = layers.get(i).getTitle();
				LayerInfo childLayer = LayerInfo.createReferenceLayerInfo(childId, name, null, LayerInfo.STATUS_DEFAULT, ClearinghouseService.LAYER_TYPE_EXTERNALMAP_WMS_LAYERS, 0, 0, attribution, featureTypeId);
				// CKANの外部地図追加時に先にXYZレイヤを追加されると、親レイヤのWMS URLが使えないため、
				// 子レイヤの WMS URL に設定しておく
				childLayer.wmsURL = wmsGetMapURL;
				try {
					Layer layer = layers.get(i);
					// 子スタイルを優先したいため、親レイヤのスタイルは一旦解除しておく
					// 子スタイルと親スタイルのスタイル名が同じだと、親スタイルが優先されてしまうため
					Layer parent = layer.getParent();
					List<StyleImpl> parentStyles = null;
					if(parent!=null) {
						parentStyles = parent.getStyles();
						parent.setStyles(new ArrayList<StyleImpl>());
					}
					// get style
					List<StyleImpl> styles = layer.getStyles();
					StyleImpl style = null;
					if(0<styles.size()) style = styles.get(0);
					// 子レイヤのスタイルが取得できなかった場合、親レイヤのスタイルを戻して再取得
					else if(parent!=null) {
						parent.setStyles(parentStyles);
						styles = layer.getStyles();
						if(0<styles.size()) style = styles.get(0);
					}
					if(1<styles.size()) { // 複数ある場合
				        if (parent != null) {
				            for(StyleImpl styleImpl : styles) {
				            	// 親スタイルなら採用しない
				            	if(parentStyles.contains(styleImpl)) continue;
				            	// 自分のスタイルを優先して取得
				            	style = styleImpl;
				            	break;
				            }
				        }
					}
					// get LegendURL
					String childLegendURL = style.getLegendURLs().get(0).toString();
					if(StringUtils.isNotEmpty(childLegendURL)) {
						childLayer.wmsLegendURL = childLegendURL;
					}
				} catch(Exception e) {
					// do nothing
				}
 
				vecLayerInfo.add(childLayer);
			}
		}
		
		return vecLayerInfo;
	}
 
	/** URLから画像を取得 
	 * @param url 
	 * @return 画像
	 * @throws KeyManagementException 
	 * @throws NoSuchAlgorithmException 
	 * @throws IOException */
	static public BufferedImage getImage(String url) throws KeyManagementException, NoSuchAlgorithmException, IOException
	{
		BufferedImage image = null;
		try {
			BufferedInputStream bis;
			HttpURLConnection conn = ServletUtil.getHttpConnection(url, false);
			conn.setConnectTimeout(10000);
			bis = new BufferedInputStream(conn.getInputStream());
			image = ImageIO.read(bis);
			bis.close();
			return image;
		} catch (Exception e) {
		}
		//Retry
		BufferedInputStream bis;
		HttpURLConnection conn = ServletUtil.getHttpConnection(url, false);
		conn.setConnectTimeout(10000);
		bis = new BufferedInputStream(conn.getInputStream());
		image = ImageIO.read(bis);
		bis.close();
		return image;
	}
	
	/**
	 * メートルバッファを度バッファに変換します.
	 * バッファ計算する基点をWGS84のXY座標で指定する必要があります.
	 * @param bufferMeter 
	 * @param x
	 * @param y
	 * @return 度バッファ
	 */
	static public double convertBufferMeterToDegree(double bufferMeter, double x, double y) {
		Logger logger = LogManager.getLogger(WMSUtil.class);
		
		// メートルバッファ
		logger.debug("メートルバッファ："+bufferMeter);
		// 中心位置でバッファ計算するので緯度経度(WGS84 EPSG:4326) で取得
		Point lonlatDegree1 = createPoint(4326, x, y);
		// メートルに変換してバッファ計算
		Point lonlatMeter1 = transform(lonlatDegree1, 3857);
		Point lonlatMeter2 = buffer(lonlatMeter1, bufferMeter);
		// バッファ計算した座標を緯度経度(WGS84 EPSG:4326) で取得
		Point lonlatDegree2 = transform(lonlatMeter2, 4326);
		// 経度と緯度それぞれで度バッファを計算し中間値を取得
		double lonDiff = lonlatDegree2.getX() - lonlatDegree1.getX();
		double latDiff = lonlatDegree2.getY() - lonlatDegree1.getY();
		double bufferDegree = (lonDiff+latDiff)/2;
		logger.debug("度バッファ："+bufferDegree);
		// 誤差を計算
		Point lonlatDegree3 = buffer(lonlatDegree1, bufferDegree);
		Point lonlatMeter3 = transform(lonlatDegree3, 3857);
		double realLonDiff = lonlatMeter3.getX() - lonlatMeter1.getX();
		double realLatDiff = lonlatMeter3.getY() - lonlatMeter1.getY();
		logger.debug("バッファLonLat: "+realLonDiff+"m "+realLatDiff+"m");
		logger.debug("誤差LonLat: "+(realLonDiff-bufferMeter)+"m "+(realLatDiff-bufferMeter)+"m");
		return bufferDegree;
	}
	
	static public Point createPoint(int srid, double x, double y) {
        GeometryFactory factory = new GeometryFactory(new PrecisionModel(), srid);
		return factory.createPoint(new Coordinate(x, y));
	}
 
	/**
	 * Pointを指定のEPSGに座標変換します.
	 * @param point SRIDがセットされているPoint
	 * @param epsg 座標変換したいEPSGコード
	 * @return 座標変換したPoint
	 */
	static public Point transform(Point point, int epsg) {
		try {
			boolean longitudeFirst = true;
			CRSAuthorityFactory factory = CRS.getAuthorityFactory(longitudeFirst);
	        CoordinateReferenceSystem sourceCRS = factory.createCoordinateReferenceSystem("EPSG:"+point.getSRID());
	        CoordinateReferenceSystem targetCRS = factory.createCoordinateReferenceSystem("EPSG:"+epsg);
	        MathTransform transform = CRS.findMathTransform(sourceCRS, targetCRS, false);
			Point tPoint = (Point) JTS.transform(point, transform);
			tPoint.setSRID(epsg);
			return tPoint;
		} catch(Exception e) {
			throw new ServiceException("transform failed: "+e.getMessage(), e);
		}
	}
 
	/**
	 * Pointに指定バッファを加算したPointを取得します.
	 * @param point
	 * @param buffer
	 * @return
	 */
	static public Point buffer(Point point, double buffer) {
		return createPoint(point.getSRID(), point.getX()+buffer, point.getY()+buffer);
	}
	
	/**
	 * APIキーによる認証チェック
	 * @param wmsCapsUrl
	 * @param apiKey
	 * @return
	 */
	public static int wmsAuthorize(String wmsCapsUrl, String apiKey) {
		
		//GetCapabilitiesリクエストパラメータ追加
		String chkUrl = wmsCapsUrl.replace('?','&').toUpperCase(); //パラメータ確認のマッチング用に?を&に置換
		if (wmsCapsUrl.indexOf("?") == -1)
			wmsCapsUrl += "?";
		if (chkUrl.indexOf("&REQUEST=") == -1)
			wmsCapsUrl += "&REQUEST=GetCapabilities";
		if (chkUrl.indexOf("&SERVICE=") == -1)
			wmsCapsUrl += "&SERVICE=WMS";
		if (chkUrl.indexOf("&VERSION=") == -1)
			wmsCapsUrl += "&VERSION=1.1.1";
 
		// リクエストを実行し、ステータスコードを取得する
		HttpURLConnection conn = null;
		try {
			conn = ServletUtil.getHttpConnection(wmsCapsUrl, false);
			int code = conn.getResponseCode();
			if (code == HttpURLConnection.HTTP_OK) {
				// 認証不要
				return 0;
			}
			else if (code == HttpURLConnection.HTTP_FORBIDDEN) {
				if (StringUtils.isNotEmpty(apiKey)) {
					// 認証が必要
					wmsCapsUrl += "&api-key=" + URLEncoder.encode(apiKey, "UTF-8");
					conn = ServletUtil.getHttpConnection(wmsCapsUrl, false);
					code = conn.getResponseCode();
					if (code == HttpURLConnection.HTTP_OK) {
						// 認証成功
						return HttpURLConnection.HTTP_OK;
					}
				}
				// 認証失敗
				return HttpURLConnection.HTTP_FORBIDDEN;
			}
			else if (code == HttpURLConnection.HTTP_NOT_FOUND)
				// 404 エラー
				return HttpURLConnection.HTTP_NOT_FOUND;
		}
		catch (Exception e) {
			e.printStackTrace();
		}
		finally {
			if (conn != null) {
				conn.disconnect();
			}
		}
		// その他のエラー
		return -1;
	}
 
}