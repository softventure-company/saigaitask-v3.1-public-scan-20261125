package jp.ecom_plat.saigaitask.service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.DecimalFormat;
import java.text.MessageFormat;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import jakarta.annotation.Resource;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.json.JSONArray;
import org.json.JSONObject;
import org.seasar.extension.jdbc.JdbcManager;
import org.seasar.framework.beans.util.BeanMap;
import org.seasar.framework.util.StringUtil;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.MultiPolygon;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.Polygon;
import org.locationtech.jts.util.GeometricShapeFactory;

import jp.ecom_plat.map.db.AttrInfo;
import jp.ecom_plat.map.db.LayerInfo;
import jp.ecom_plat.map.db.MapDB;
import jp.ecom_plat.map.util.GeometryUtils;
import jp.ecom_plat.saigaitask.entity.db.TablemasterInfo;
import jp.ecom_plat.saigaitask.service.db.TablemasterInfoService;
import jp.ecom_plat.saigaitask.service.ecommap.MapService;
import jp.ecom_plat.saigaitask.util.Config;
import jp.ecom_plat.saigaitask.util.SaigaiTaskDBLang;

@org.springframework.stereotype.Service
public class SafiePocketService {
	private static final String SAFIEPOCKET_URL = Config.getString("SAFIEPOCKET_URL");
	private static final String SAFIEPOCKET_API_KEY = Config.getString("SAFIEPOCKET_API_KEY");
	private static final String SAFIEPOCKET_SETTINGS = Config.getString("SAFIEPOCKET_SETTINGS");
	private static final int CONNECTION_TIMEOUT = 60;
	private static final int READ_TIMEOUT = 60;
	private static Logger logger = LogManager.getLogger(SafiePocketService.class);

	@Resource
	protected JdbcManager jdbcManager;
	@Resource
	protected SaigaiTaskDBLang lang;
	@Resource
	protected TableService tableService;
	@Resource
	protected MapService mapService;
	@Resource
	protected TablemasterInfoService tablemasterInfoService;

	/**
	 * タイマーにより実行される処理
	 */
	public void exec() {
		try {
			// SAFIEPOCKET_SETTINGSからJSONArrayを作成
			JSONArray safiepocketSettings = new JSONArray(SAFIEPOCKET_SETTINGS);
			for(int i = 0; i < safiepocketSettings.length(); i++) {
				JSONObject row = safiepocketSettings.getJSONObject(i);
				// 対象レイヤID
				String layerId = row.optString("layerId");
				LayerInfo layerInfo = MapDB.getMapDB().getLayerInfo(layerId);
				// レイヤが存在しない場合はスキップ
				if(layerInfo == null) {
					logger.error(lang.__("Safie Pocket request failed, layer:{0} not found.", layerId));
					continue;
				}
				// デバイスIDを格納する属性の属性名称
				String attrName = row.optString("attrName");
				// 属性名称から属性IDを取得
				String deviceidAttrId = "";
				for(AttrInfo attrInfo : layerInfo.getAttrIterable()) {
					if(StringUtils.isNotBlank(attrInfo.name) && attrInfo.name.equals(attrName) ) {
						deviceidAttrId = attrInfo.attrId;
						break;
					}
				}
				// 属性IDを取得できなかった場合はスキップ
				if(StringUtils.isBlank(deviceidAttrId)) {
					logger.error(lang.__("Safie Pocket request failed, layer:{0} has no attribution name {1}.", layerId, attrName));
					continue;
				}

				// テーブルマスタ情報を取得
				TablemasterInfo master =  tablemasterInfoService.findByLayerId(layerId);
				if(master == null) {
					logger.error(lang.__("Safie Pocket request failed, layer:{0} has no tablemasterInfo.", layerId));
					continue;
				}

				// 対象デバイスID
				Set<String> deviceIds = null;
				JSONArray deviceIdsArray = row.getJSONArray("deviceids");
				if (deviceIdsArray.length() > 0) {
					deviceIds = new LinkedHashSet<String>();
					for(int j = 0; j < deviceIdsArray.length(); j++) {
						deviceIds.add(deviceIdsArray.optString(j));
					}
				}

				// DB 検索
				List<BeanMap> featureList = tableService.selectAll(layerId);
				for (BeanMap feature : featureList) {
					String deviceId = "";
					try {
						if(feature.get(deviceidAttrId) != null) {
							deviceId = (String)feature.get(deviceidAttrId);
						}
						if (deviceIds != null) {
							if (!deviceIds.contains(deviceId)){
								continue;
							}
							deviceIds.remove(deviceId);
						}

						// Safie Pocket リクエスト
						URL url = new URL(MessageFormat.format(SAFIEPOCKET_URL, deviceId));
						HttpURLConnection conn = (HttpURLConnection)url.openConnection();
						conn.setConnectTimeout(CONNECTION_TIMEOUT * 1000);
						conn.setReadTimeout(READ_TIMEOUT * 1000);
						conn.setRequestMethod("GET");
						// APIキー
						conn.setRequestProperty("Safie-API-Key", SAFIEPOCKET_API_KEY);
						conn.setRequestProperty("accept", "application/json");
						// ステータスコードをチェック
						int code = conn.getResponseCode();
						if (code != 200) {
							// エラー詳細取得
							String type = "";
							String message = "";
							try {
								BufferedReader br = new BufferedReader(new InputStreamReader(conn.getErrorStream(), "UTF-8"));
								String jsonStr = br.lines().collect(Collectors.joining("\n"));
								JSONObject json = new JSONObject(jsonStr);
								if(json.has("detail")) {
									JSONObject detailJson = json.getJSONObject("detail");
									type = detailJson.optString("type");
									message = detailJson.optString("message");
								}
							}catch(Exception e) {
								logger.error(ExceptionUtils.getStackTrace(e));
							}
							logger.error(lang.__("Safie Pocket request failed, device id: {0}, response code: {1}, type: {2}, message: {3}", deviceId, code, type, message));
							continue;
						}

						// レスポンスより経度緯度を取得
						BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
						String jsonStr = br.lines().collect(Collectors.joining("\n"));
						JSONObject json = new JSONObject(jsonStr);

						// gps_status:activeであれば位置情報を取得出来ている
						String status = json.optString("gps_status");
						if("active".equals(status)) {
							HashMap<String, String> attribute = new HashMap<String, String>();
							JSONObject location = json.getJSONObject("location");

							// 今回の登録対象レイヤはMULTIPOLIGON
							// String wkt = "POINT (" + location.getString("longitude") + " " + location.getString("latitude") + ")";
							double lon = location.getDouble("longitude");	// LON
							double lat = location.getDouble("latitude");	// LAT
							String lonStr = String.format("%.7f", lon);
							lon = Double.parseDouble(lonStr);
							String latStr = String.format("%.7f", lat);
							lat = Double.parseDouble(latStr);
							String pointWkt = "POINT (" + lonStr + " " + latStr + ")";
							// 10m程度の円を作成
							Polygon circle = createCircleOfTenmeters(lon, lat);
							MultiPolygon mpgn = toMultiPolygon(circle);
							String wkt = mpgn.toString();

							try {
								//座標をカラムに登録
								if(!StringUtil.isEmpty(master.coordinatecolumn)){
									String xy = null;
									if(StringUtil.isNotEmpty(pointWkt)) {
										Geometry geom = GeometryUtils.getGeometryFromWKT(pointWkt);
										Point pt = geom.getCentroid();
										DecimalFormat df = new DecimalFormat("0.00000");
										xy = "("+df.format(pt.getX())+","+ df.format(pt.getY())+")";
									}
									attribute.put(master.coordinatecolumn, xy);
								}
								if (StringUtil.isNotEmpty(master.mgrscolumn)) {
									String mgrs = tableService.getCoordinateNoSpace(pointWkt, true, master.mgrsdigit);
									attribute.put(master.mgrscolumn, mgrs);
								}
							}catch(Exception e) {
								logger.error(lang.__("Safie Pocket request success but coordinatecolumn or mgrscolumn set failed. layer id:{0}, device id: {1}", layerId, deviceId), e);
								continue;
							}

							// 時系列の場合は _orgid を使用する
							Long gid = (Long)feature.get("gid");
							if (feature.containsKey("_orgid"))
								gid = (Long)feature.get("_orgid");
							// 地物を更新
							mapService.updateFeature("admin", layerId, gid, wkt, attribute);
							logger.info(lang.__("Safie Pocket request success gid: {0}, device id {1}, the_geom: {2}", gid, deviceId, wkt));
						}else {
							logger.info(lang.__("Safie Pocket request success but GPS not active. device id: {0}", deviceId));
						}
					} catch (Exception e) {
						// エラーの場合でも処理を継続
						logger.error(lang.__("Safie Pocket device {0} failed.", deviceId), e);
					}
				}

				// レイヤに登録されていないデバイスID
				if (deviceIds != null && !deviceIds.isEmpty()) {
					logger.warn(lang.__("Safie Pocket device id not found: " + deviceIds.toString()));
				}

			}
		} catch (Exception e) {
			logger.error(lang.__("SafiePocketService failed."), e);
		}
	}

	/**
	 * 経度/緯度から10m程度の円を作成して返す．
	 * @param lon
	 * @param lat
	 * @return circle
	 */
	private Polygon createCircleOfTenmeters(double lon, double lat) {
		GeometricShapeFactory shapeFactory = new GeometricShapeFactory();
		  shapeFactory.setNumPoints(32);
		  shapeFactory.setCentre(new Coordinate(lon, lat));
		  // 縦幅と横幅を揃えると、縦長の楕円になってしまうので、横幅を少し大きくした。
		  shapeFactory.setHeight(0.0001);
		  shapeFactory.setWidth(0.000125);
		  Polygon circle = shapeFactory.createCircle();

		  return circle;
	}

	/**
	 * PolygonからMultiPolygonに変換
	 * @param polygon
	 * @return multiPolygon
	 */
	private MultiPolygon toMultiPolygon(Polygon polygon) {
		Polygon[] polygons = new Polygon[1];
		polygons[0] = polygon;
		GeometryFactory gf = new GeometryFactory();
		MultiPolygon multiPolygon = gf.createMultiPolygon(polygons);

		return multiPolygon;
	}
}
