package jp.ecom_plat.saigaitask.action.admin;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;

import jakarta.annotation.Resource;

import org.geotools.geojson.geom.GeometryJSON;
import org.json.JSONArray;
import org.json.JSONObject;
import org.seasar.framework.util.StringUtil;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.io.WKTReader;

import jp.ecom_plat.saigaitask.action.ServiceException;
import jp.ecom_plat.saigaitask.entity.db.GeojsonimportInfo;
import jp.ecom_plat.saigaitask.entity.db.LocalgovInfo;
import jp.ecom_plat.saigaitask.service.CkanService;
import jp.ecom_plat.saigaitask.service.db.GeojsonimportInfoService;
import jp.ecom_plat.saigaitask.util.CKANUtil;
import jp.ecom_plat.saigaitask.util.Config;

@jp.ecom_plat.saigaitask.action.RequestScopeController
@RequestMapping("/admin/ckan")
public class CkanAction extends AbstractAdminAction<LocalgovInfo> {
	private static final int MAX_GET_RECORDS = 1024;
	
	@Resource
	protected CkanService ckanService;
	@Resource
	protected GeojsonimportInfoService geojsonimportInfoService;

	/**
	 * CKANで地図を検索するAJAXサービス。
	 *
	 * @throws ServiceException
	 */
	@RequestMapping(value="/search", method=org.springframework.web.bind.annotation.RequestMethod.POST)
	@ResponseBody
	public String search() throws ServiceException {
   	try {
		String keyword = (String)request.getParameter("keyword");
		String orderby = (String)request.getParameter("orderby");
		String restrictDownloadable = (String)request.getParameter("restrictDownloadable");
		String restrictSpatial = (String)request.getParameter("restrictSpatial");
		String startPosition = (String)request.getParameter("startPosition");
		String maxRecords = (String)request.getParameter("maxRecords");
		Boolean isTraining = "true".equalsIgnoreCase(request.getParameter("training"));
		String mapExtent = request.getParameter("mapExtent");
		Boolean sip4donly = "true".equalsIgnoreCase(request.getParameter("sip4donly"));

		if (orderby == null) orderby = "5";
		if (StringUtil.isEmpty(startPosition)) startPosition = "1";

    	logger.info("[search clearinghouse] keyword:" + keyword + ", orderby:" + orderby + ", startPosition:" + startPosition + ", maxRecords:" + maxRecords);

    	try {
			// 災害モードと訓練モードでクリアリングハウスの登録先を変更する
			String ckanurl = isTraining ? Config.getString("CKAN_URL_TRAINING") : Config.getString("CKAN_URL");
			String ckandataseturl = isTraining ? Config.getString("CKAN_DATASET_URL_TRAINING") : Config.getString("CKAN_DATASET_URL");
			if (ckandataseturl == null || ckandataseturl.isEmpty()) {
				ckandataseturl = ckanurl.replaceAll("/api/./action", "/dataset");
			}

			// 「取込可能に限定」の場合は、リクエストの件数を２倍にする
			int searchMax = Integer.parseInt(maxRecords);
			if (restrictDownloadable != null || restrictSpatial != null || sip4donly)
				searchMax *= 2;
    		String jsonStr =  CKANUtil.getRecords(ckanurl, ckanService.getApiKey(isTraining), keyword, null, Integer.parseInt(startPosition), searchMax, Integer.parseInt(orderby));
    		JSONObject json = new JSONObject(jsonStr);
    		
    		// GeoJSON として取得可能なリソース ID を取得する
    		JSONObject geojsonResources = new JSONObject();
    		JSONObject geojsonUserPasswd = new JSONObject();
    		List<GeojsonimportInfo> list = geojsonimportInfoService.findByLocalgovinfoid(loginDataDto.getLocalgovinfoid());
    		for (GeojsonimportInfo info : list) {
    			if (info.getValid() && info.getResourceid() != null && !info.getResourceid().isEmpty()) {
    				geojsonResources.put(info.getResourceid(), info.getId());
    				if (info.getFtpuser() != null && !info.getFtpuser().isEmpty() &&
    					info.getFtppassword() != null && !info.getFtppassword().isEmpty()) {
    					geojsonUserPasswd.put(info.getResourceid(), true);
    				}
    			}
    		}
       		json.put("geojsonresources", geojsonResources);
       		json.put("geojsonuserpasswd", geojsonUserPasswd);
       		
       		int nextPosition = Integer.parseInt(startPosition) + Integer.parseInt(maxRecords);
       		int totalCnt = json.getJSONObject("result").getInt("count");

    		// 取込可能に限定
        	String formats = Config.getString("CKAN_DOWNLOADABLE_FORMATS", "OGC WMS,WMS,XYZ,GEOJSON,SIP4D-ZIP,SIP4D-IMAGE,SIP4D-ZIP-MAP");
        	if (mapExtent != null)
        		formats += ",SIP4D-IMAGE";
        	if (sip4donly)
        		formats = "SIP4D-ZIP";
        	String regexp = formats.replaceAll(" *, *", "|").replaceAll(" +", " \\*").replaceAll("^", "^ \\*(").replaceAll("$", ") \\*\\$");
    		if (restrictDownloadable != null || restrictSpatial != null) {
    			JSONArray newResults = new JSONArray();
	        	int maxRec = Integer.parseInt(maxRecords);
	        	int startPos = Integer.parseInt(startPosition);
    			// 地図の表示範囲（Polygon）
    			Geometry mapExtentGeom = null;
    			if (mapExtent != null)
    				mapExtentGeom = (new WKTReader()).read(mapExtent);
	        	int cnt = 0;
	        	JSONObject jsonTmp = json;
	        	// 最大レコード数に達するまで、繰り返し CKAN より取得する
	        	while (true) {
		        	JSONArray results = jsonTmp.getJSONObject("result").getJSONArray("results");
		        	totalCnt = jsonTmp.getJSONObject("result").getInt("count");
		        	for (int i = 0; i < results.length(); i++) {
		        		startPos++;
		        		boolean found = true;

		        		// 取込み対象のリソースが存在するか？
		        		if (restrictDownloadable != null) {
		        			found = false;
			        		JSONArray resources = results.getJSONObject(i).getJSONArray("resources");
			        		for (int j = 0; j < resources.length(); j++) {
			        			JSONObject resource = resources.getJSONObject(j);
			        			String format = resource.optString("format").toUpperCase();
			        			if (format.matches(regexp)) {
			        				// GeoJSON の場合は、「GeoJSON取込設定」に登録されているもののみ
			        				if (!format.equals("GEOJSON") || geojsonResources.has(resource.optString("id"))) {
				        				found = true;
				        				break;
			        				}
			        			}
			        		}
		        		}

		        		// 表示範囲を検索範囲にする
		        		if (found && restrictSpatial != null && mapExtentGeom != null) {
		        			found = false;
		        			// "extras" より "spatial" を探す
		        			if (results.getJSONObject(i).has("extras")) {
			        			JSONArray extras = results.getJSONObject(i).getJSONArray("extras");
			        			for (int j = 0; j < extras.length();j++) {
			        				JSONObject extra = extras.getJSONObject(j);
			        				if ("spatial".equals(extra.get("key"))) {
			        					// spatial の文字列（GeoJSON）をパーズする
			        					Geometry geom;
										try {
											geom = (new GeometryJSON()).read(extra.optString("value"));
										} catch (Exception e) {
											continue;
										}
			        					// spatial が地図の範囲と交差する場合は検索対象とする
			        					if (mapExtentGeom.intersects(geom))
			        						found = true;
			        					break;
			        				}
			        			}
			        		}
		        		}

		        		// 存在する場合はレコードを追加
		        		if (found) {
		        			newResults.put(results.getJSONObject(i));
		        			if (++cnt >= maxRec)
		        				break;
		        		}
		        	}
		        	if (startPos >= totalCnt || cnt >= maxRec)
		        		break;
		        	// 反復ごとに取得件数を２倍にする
		        	searchMax *= 2;
		        	if (searchMax > MAX_GET_RECORDS)
		        		searchMax = MAX_GET_RECORDS;
		    		jsonStr = CKANUtil.getRecords(ckanurl, ckanService.getApiKey(isTraining), keyword, null, startPos, searchMax, Integer.parseInt(orderby));
		    		jsonTmp = new JSONObject(jsonStr);
	        	}
	        	json.getJSONObject("result").put("results", newResults);
	        	nextPosition = startPos;
	        }

    		// 情報日時の変換用
    		DateFormat formatParse = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
    		formatParse.setTimeZone(TimeZone.getTimeZone("UTC"));
			DateFormat formatGen = new SimpleDateFormat("yyyy/MM/dd HH:mm");

			JSONArray results = json.getJSONObject("result").getJSONArray("results");
        	for (int i = 0; i < results.length(); i++) {
        		JSONObject result = results.getJSONObject(i);

        		// notes の加工
        		if (!result.isNull("notes")) {
	        		String notes = result.optString("notes")
			        	// HTML タグをすべて削除する
	        			.replaceAll("<[^>]*>", "")
	        			// # の次に空白がない場合に空白を挿入する
	        			.replaceAll("#([^ #])", "# $1");
	        		result.put("notes", notes);
        		}

        		// 情報日時を JSP に変換
        		JSONArray extras = result.getJSONArray("extras");
        		for (int j = 0; j < extras.length(); j++) {
        			JSONObject extra = extras.getJSONObject(j);
        			if ("information_date".equals(extra.optString("key"))) {
    					Date date = formatParse.parse(extra.optString("value"));
    					result.put("information_date", formatGen.format(date));
        			}
        		}
        	}

    		json.getJSONObject("result").put("searchstart", Integer.parseInt(startPosition));
    		json.getJSONObject("result").put("searchnext", nextPosition);

        	json.put("ckandataseturl", ckandataseturl);
        	json.put("downloadableregexp", regexp);
    		jsonStr = json.toString();
    		responseService.response(jsonStr);
    	}
		catch (Exception ex) {
			logger.error(ex.getMessage(), ex);
		}

	} catch(Exception ex){
		logger.error(ex.getMessage());
	}

	return null;
}

}
