/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
package jp.ecom_plat.saigaitask.service;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.seasar.framework.beans.util.BeanMap;
import org.seasar.framework.util.StringUtil;

import jp.ecom_plat.map.db.LayerInfo;
import jp.ecom_plat.map.db.MapDB;
import jp.ecom_plat.map.db.MapLayerInfo;
import jp.ecom_plat.saigaitask.dto.LoginDataDto;
import jp.ecom_plat.saigaitask.dto.MapInitDto.JSONLayerInfo;
import jp.ecom_plat.saigaitask.entity.Names;
import jp.ecom_plat.saigaitask.entity.db.CkanauthInfo;
import jp.ecom_plat.saigaitask.entity.db.ExternalmapcacheData;
import jp.ecom_plat.saigaitask.entity.db.ExternalmapdataInfo;
import jp.ecom_plat.saigaitask.entity.db.GeojsonimportInfo;
import jp.ecom_plat.saigaitask.entity.db.LocalgovInfo;
import jp.ecom_plat.saigaitask.entity.db.MapmasterInfo;
import jp.ecom_plat.saigaitask.entity.db.TablemasterInfo;
import jp.ecom_plat.saigaitask.service.db.CkanauthInfoService;
import jp.ecom_plat.saigaitask.service.db.GeojsonimportInfoService;
import jp.ecom_plat.saigaitask.service.db.MapmasterInfoService;
import jp.ecom_plat.saigaitask.service.db.TablemasterInfoService;
import jp.ecom_plat.saigaitask.util.CKANUtil;
import jp.ecom_plat.saigaitask.util.Config;

/**
 * クリアリングハウスの検索を行うサービスクラスです.
 */
@org.springframework.stereotype.Service
public class CkanService extends ClearinghouseService {

    @Resource
    private LoginDataDto loginDataDto;
	@Resource
	protected CkanauthInfoService ckanauthInfoService;
	@Resource
	protected GeojsonimportInfoService geojsonimportInfoService;
	@Resource
	protected TablemasterInfoService tablemasterInfoService;
	@Resource
	protected MapmasterInfoService mapmasterInfoService;
	@Resource
	protected CkanService ckanService;

    /**
     * クリアリングハウスよりメタデータを取得する
     * @param metadataid メタデータID
     * @param isTraining 訓練フラグ
     * @return メタデータのJSONObject
     * @throws JSONException
     */
	@Override
    public JSONObject getRecordById(String metadataid, boolean isTraining, String ckanresourceid, Map<String, JSONObject> metadataMap, Map<String, JSONObject> organizationMap) throws JSONException {
		long starttime = System.currentTimeMillis();

		JSONObject result = null;
		if (metadataMap != null) {
			result = metadataMap.get(metadataid);
			if (result == null)
				return null;
		}

		String ckanurl = getCkanUrl(isTraining);
		if (ckanurl == null) {
			return null;
		}
		JSONObject json;
		// SOBO
		if (metadataid.equals("## SOBO")) {
			json = new JSONObject("{\"sip4dzip\":\"SOBO\"}");
		}
		// CKAN
		else {
			json = CKANUtil.getRecordById(ckanurl, result == null ? getApiKey(isTraining) : null, metadataid, ckanresourceid, result, organizationMap);
		}
		if (json == null) {
			return null;
		}

		// リソースＩＤ を追加する
		if (ckanresourceid != null) {
			json.put("ckanresourceid", ckanresourceid);
		}

		// GeoJSON の場合はｅコミマップに対する WMS リクエストに置き換える
		if (json.has("geojson")) {
			BeanMap condition = new BeanMap();
			condition.put(Names.geojsonimportInfo().localgovinfoid().toString(), loginDataDto.getLocalgovinfoid());
			condition.put(Names.geojsonimportInfo().resourceid().toString(), ckanresourceid);
			StringBuilder sb = new StringBuilder();
			Long mapId = null;
			for (GeojsonimportInfo  info : geojsonimportInfoService.findByCondition(condition)) {
				for (Long id : new Long[] {
					info.getTablemasterinfoid(),
					info.getLinestringtableid(),
					info.getPolygontableid(),
					info.getMultipointtableid(),
					info.getMultilinestringtableid(),
					info.getMultipolygontableid()
				}) {
					if (id != null) {
						TablemasterInfo tableInfo = tablemasterInfoService.findById(id);
						if (sb.length() == 0) {
							mapId = mapmasterInfoService.findById(tableInfo.getMapmasterinfoid()).getMapid();
						}
						else {
							sb.append(",");
						}
						sb.append(tableInfo.getLayerid());
					}
				}
				// 自治体情報のドメインでeコミURLを取得
				LocalgovInfo localgovInfo = localgovInfoService.findById(info.localgovinfoid);
				String url = ckanService.getWMSURL(null, localgovInfo, mapId, sb.toString());
				json.put("wmsurl", url);
				break;
			}
		}

		// SIP4D_ZIP の場合はｅコミマップに対する WMS リクエストに置き換える
		else if (json.has("sip4dzip")) {
			MapDB mapDB = MapDB.getMapDB();
			// 専用マップID を取得
			MapmasterInfo mapmasterInfo = mapmasterInfoService.findByLocalgovInfoId(loginDataDto.getLocalgovinfoid());
			Long mapId = mapmasterInfo.sip4dimportmapid;
			if (mapId == null) {
				String mapidStr = Config.getString("SIP4D_IMPORT_MAP_ID");
				// マップIDが指定されていない場合はマスタマップを使用
				if (mapidStr == null || mapidStr.isEmpty()) {
					List<MapmasterInfo> mapmasterInfoList = mapmasterInfoService.findByLocalgovinfoid(loginDataDto.getLocalgovinfoid());
					mapId = mapmasterInfoList.get(0).getMapid();
				}
				else
					mapId = Long.valueOf(mapidStr);
			}
			BeanMap condition = new BeanMap();
			condition.put(Names.geojsonimportInfo().localgovinfoid().toString(), loginDataDto.getLocalgovinfoid());
			condition.put(Names.geojsonimportInfo().resourceid().toString(), ckanresourceid);
			StringBuilder sb = new StringBuilder();
			for (GeojsonimportInfo  info : geojsonimportInfoService.findByCondition(condition)) {
				boolean parentFound = false;
				for (String geomType : new String[] { "POINT", "LINESTRING", "POLYGON", "MULTIPOINT", "MULTILINESTRING", "MULTIPOLYGON" }) {
					String layerId = info.getLayerId(geomType);
					if (layerId != null) {
						if (sb.length() > 0) {
							sb.append(",");
						}
						sb.append(layerId);
						// グループ対応
						if (!parentFound) {
							MapLayerInfo maplayerInfo = mapDB.getMapLayerInfo(mapId, layerId);
							if (maplayerInfo != null && maplayerInfo.parent != null) {
								parentFound = true;
								LayerInfo parentLayerInfo = mapDB.getLayerInfo(maplayerInfo.parent);
								json.put("parentlayerid", maplayerInfo.parent);
								json.put("parentlayername", parentLayerInfo.name);
							}
						}
					}
				}
				if (sb.length() == 0) {
					json = null;
				}
				else {
					// 自治体情報のドメインでeコミURLを取得
					LocalgovInfo localgovInfo = localgovInfoService.findById(info.localgovinfoid);
					String url = ckanService.getWMSURL(null, localgovInfo, mapId, sb.toString());
					json.put("wmsurl", url);
				}
				json.put("foldername",  info.getFoldername());
				break;
			}
		}

		long endtime = System.currentTimeMillis();
		logger.info("[MethodDuration] CkanService.getRecordById elapsed: "+String.format("%.2f", (double)(endtime-starttime)/1000)+"s (start at "+new SimpleDateFormat("yyyy/MM/dd HH:mm:ss").format(new Date(starttime))+")");

		return json;
	}

	// メタデータの一括取得
    @Override
	protected Map<String, JSONObject> getAllMetadata(List<ExternalmapdataInfo> list, boolean isTraining) {
    	Map<String, JSONObject> metadataMap = new HashMap<String, JSONObject>();
		if (list.size() == 0) {
			return metadataMap;
		}

		String ckanurl = getCkanUrl(isTraining);
		if (ckanurl == null) {
			return metadataMap;
		}

		StringBuilder sb = new StringBuilder("(");
		for (ExternalmapdataInfo info : list) {
			if (info.metadataid != null && !info.metadataid.isEmpty()) {
				if (sb.length() > 1)
					sb.append(" OR ");
				sb.append(info.metadataid);
			}
		}
		sb.append(")");

		String jsonStr = CKANUtil.getRecords(ckanurl, getApiKey(isTraining), null, null, sb.toString(), 0, list.size(), 0);
		if (jsonStr != null) {
			try {
				JSONObject json = new JSONObject(jsonStr);
	        	JSONArray results = json.getJSONObject("result").getJSONArray("results");
	        	for (int i = 0; i < results.length(); i++) {
	        		JSONObject result = results.getJSONObject(i);
	        		metadataMap.put(result.optString("name"), result);
	        	}
			} catch (JSONException e) {
				e.printStackTrace();
			}
		}

		return metadataMap;
	}

    // OGC 標準の WMS パラメータ
    private static final Set<String> ogcParams = new HashSet<String>(Arrays.asList(
        	"SERVICE", "VERSION", "REQUEST", "LAYERS", "STYLES", "SRS", "CRS", "BBOX", "WIDTH", "HEIGHT", "FORMAT", "TRANSPARENT", "BGCOLOR", "EXCEPTIONS", "TIME", "ELEVATION", "SLD"
    ));

    @Override
	public List<JSONLayerInfo> createWMSJSONLayerInfos(ExternalmapdataInfo info, List<ExternalmapdataInfo> childs, String wmsCapsUrl, String extLayerId, String[] layerIds, ExternalmapcacheData cache, boolean background) {
		List<JSONLayerInfo> layerInfoList = super.createWMSJSONLayerInfos(info, childs, wmsCapsUrl, extLayerId, layerIds, cache, background);

		// GetCapabilities の URL より、OGC 仕様にないパラメータを抽出する（SIP4D LEVEL= パラメータに対応）
		Map<String, String> params = extractParams(wmsCapsUrl);
		Map<String, String> additionalParams = new HashMap<String, String>();
		for (Entry<String, String> param : params.entrySet()) {
			// VERSIONパラメータは引き継ぐ
			if ("VERSION".equals(param.getKey().toUpperCase())) {
				additionalParams.put(param.getKey().toUpperCase(), param.getValue());
				continue;
			}
			if (!ogcParams.contains(param.getKey().toUpperCase())) {
				additionalParams.put(param.getKey(), param.getValue());
			}
		}

		// GetMap/GetFeatureInfo の URL に抽出したパラメータを追加する（すでに存在するパラメータは追加しない）
		if (!additionalParams.isEmpty()) {
			for (JSONLayerInfo layerInfo : layerInfoList) {
				for (Entry<String, String> param : additionalParams.entrySet()) {
					if (layerInfo.layerInfo.wmsURL != null && !extractParams(layerInfo.layerInfo.wmsURL).containsKey(param.getKey())) {
						layerInfo.layerInfo.wmsURL += param.getKey() + "=" + param.getValue() + "&";
					}
					if (layerInfo.layerInfo.wmsFeatureURL != null && !extractParams(layerInfo.layerInfo.wmsFeatureURL).containsKey(param.getKey())) {
						layerInfo.layerInfo.wmsFeatureURL += param.getKey() + "=" + param.getValue() + "&";
					}
				}
			}
		}

		return layerInfoList;
	}

	/**
	 * URL のパラメータを抽出する
	 *
	 * @param url
	 * @return
	 */
	private Map<String, String> extractParams(String url) {
		Map<String, String> result = new HashMap<String, String>();
		int queryIdx = url.indexOf("?") + 1;
		String query = url.substring(queryIdx);
		if (StringUtil.isNotEmpty(query)) {
			String[] params = query.split("&");
			for (String param : params) {
				String[] elems = param.split("=");
				if (elems.length==2) {
					result.put(elems[0], elems[1]);
				}
			}
		}
		return result;
	}

    /**
     * CKAN の API キーを取得する
     * @return
     */
    public String getApiKey(boolean isTraining) {
    	return getApiKey(loginDataDto.getLocalgovinfoid(), isTraining);
    }

    public String getApiKey(long localgovinfoid, boolean isTraining) {
    	List<CkanauthInfo> list = ckanauthInfoService.findByLocalgovinfoid(localgovinfoid);
    	for (CkanauthInfo info : list) {
    		return isTraining ? info.getTrainingauthkey() : info.getAuthkey();
    	}
		//throw new ServiceException(lang.__("API key can't be acquired."));
    	return null;
    }

	/**
	 * GeoJSON 出力用の URL を取得する
	 * @param request
	 * @param cid
	 * @param mapId
	 * @param layerId
	 * @return
	 */
    public String getGeoJSONURL(HttpServletRequest request, LocalgovInfo localgovInfo, int cid, Long mapId, String layerId) {
		//String ecomimapUrl = Config.getEcommapURL(request);
		// 自治体情報のドメインでeコミURLを取得
		String ecomimapUrl = Config.getEcommapURL(request, localgovInfo);
		String geojson = ecomimapUrl + "map/export/?format=geojson&cid=" + cid + "&mid=" + mapId + "&layer=" + layerId;
		// ArcGIS Online が座標系の指定がEPSGでないとエラーになってしまうため、
		// "urn:ogc:def:crs:CRS:1.3:CRS84"　を　"EPSG:4326" に変換するパラメータを付与する
		geojson += "&epsg=4326&crs=EPSG:4326";
		return geojson;
	}

//	/**
//	 * 組織の一覧を取得する
//	 * @param isTraining
//	 * @return
//	 */
//	public Map<String, JSONObject> getOrganizationMap(boolean isTraining) {
//		List<JSONObject> list = CKANUtil.getOrganizetionList(getApiKey(isTraining), isTraining, true);
//		Map<String, JSONObject> map = new HashMap<String, JSONObject>();
//		if (list != null) {
//			for (JSONObject json : list) {
//				try {
//					map.put(json.getString("id"), json);
//				} catch (JSONException e) {
//				}
//			}
//		}
//		return map;
//	}
//
	/**
	 * CKAN の URL を取得する
	 * @param isTraining
	 * @param isTraining
	 * @return
	 */
	private String getCkanUrl(boolean isTraining) {
		String ckanurl = isTraining ? Config.getString("CKAN_URL_TRAINING") : Config.getString("CKAN_URL");
		if (ckanurl == null || ckanurl.isEmpty()) {
			ckanurl = null;
			if (isTraining) {
				ckanurl = Config.getString("CKAN_URL");
				if (ckanurl == null || ckanurl.isEmpty()) {
					ckanurl = null;
				}
			}
		}
		return ckanurl;
	}

	/**
	 * 訓練モードと通常モードでキャッシュを共有するか？
	 * @return
	 */
	public boolean shareTrainingMetadata() {
		return
			StringUtil.isEmpty(Config.getString("CKAN_URL_TRAINING")) ||
			Config.getString("CKAN_URL_TRAINING").equals(Config.getString("CKAN_URL")) && getApiKey(true).equals(getApiKey(false));
	}

}
