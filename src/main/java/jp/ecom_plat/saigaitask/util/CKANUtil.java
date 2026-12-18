package jp.ecom_plat.saigaitask.util;

import java.awt.image.BufferedImage;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.imageio.ImageIO;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import jakarta.xml.bind.DatatypeConverter;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.geotools.referencing.CRS;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.geotools.api.referencing.crs.CoordinateReferenceSystem;
import org.geotools.api.referencing.operation.MathTransform;
import org.seasar.framework.util.StringUtil;

import jp.ecom_plat.map.db.ExMapDB;
import jp.ecom_plat.map.db.LayerInfo;
import jp.ecom_plat.map.db.LayoutInfo;
import jp.ecom_plat.map.db.MapDB;
import jp.ecom_plat.map.db.MapInfo;
import jp.ecom_plat.map.db.MapLayerInfo;
import jp.ecom_plat.map.image.MapImageBuilder;
import jp.ecom_plat.map.image.layer.LayerImageBuilder;
import jp.ecom_plat.map.image.layer.XYZImageBuilder;

public class CKANUtil {
    static final Logger logger = LogManager.getLogger(CSWUtil.class);
	private static SaigaiTaskDBLang lang = new SaigaiTaskDBLang();

	static final String ORGANIZATION_DATA = "organizationData";
	static final String THUMBNAILE_DIR = "files/ckan/thumb";
	static final int THUMBNAIL_WIDTH = 300;
	static final int THUMBNAIL_HEIGHT = 220;
	static final double EARTH_RADIUS = 6378136.6;
	static final double EQUATOR_LENGTH = EARTH_RADIUS * 2.0 * Math.PI;

	/**
     * メタデータ検索
     *
	 * @param ckanurl
	 * @param apikey TODO
	 * @param keyword
	 * @param resourceUrl
	 * @param name TODO
	 * @param startPosition
	 * @param maxRecords
	 * @param orderby
	 * @return
	 */
	public static String getRecords(String ckanurl, String apikey, String keyword, String resourceUrl, int startPosition, int maxRecords, int orderby) {
		return getRecords(ckanurl, apikey, keyword, resourceUrl, null, startPosition, maxRecords, orderby);
	}
	public static String getRecords(String ckanurl, String apikey, String keyword, String resourceUrl, String name, int startPosition, int maxRecords, int orderby) {
		return getRecords(ckanurl, apikey, keyword, resourceUrl, resourceUrl, startPosition, maxRecords, orderby, false);
	}
	public static String getRecords(String ckanurl, String apikey, String keyword, String resourceUrl, String name, int startPosition, int maxRecords, int orderby, boolean myOrganization) {
        try{
        	JSONObject json = new JSONObject();
     		String separator = "";
        	StringBuilder query = new StringBuilder();

            // キーワード（AND）
            if (keyword != null && !keyword.isEmpty()){
            	/*
				  String[] keywords = keyword.split("[ 　]", -1);
				  if (keywords.length > 0) {
				  for (String word : keywords) {
				  query.append(separator);
				  searchFields(query, word);
				  separator = " AND ";
				  }
				  }
            	*/
            	// 2021/03/25 上記のキーワードを分解して検索する方式をやめて、
            	// CKANのように q=キーワード　という単純なキーワード指定に変更した。
            	// 「解析雨量GPV　3/25」といった検索を行うと、CKANでは検索がうまくいくが、
            	// 上記のキーワード分解の検索だと検索結果が0件になるため。
            	// 恐らく、Apache Solrの / の扱いの問題？
            	// CKANの検索と合わせたい、とのことなのでキーワード単純指定にしておく。
            	query.append(keyword);
           	}

            // 編集可能な組織のみ検索
            if(myOrganization) {
                List<JSONObject> organizationList = getOrganizetionList(apikey, ckanurl, /*all*/false);
            	query.append(separator);
            	query.append("(");
            	boolean first=true;
            	for(JSONObject organization : organizationList) {
            		if(first) first=false;
            		else query.append(" OR ");
                	query.append("owner_org:");
                	query.append(organization.get("id"));
            	}
            	query.append(")");
        		separator = " AND ";
            }

            // リソース URL
            if (resourceUrl != null && !resourceUrl.isEmpty()) {
            	query.append(separator);
            	query.append("res_url:");
            	query.append(resourceUrl.replaceAll(":", "\\\\:"));
        		separator = " AND ";
            }

            // name （メタデータID）
            if (name != null && !name.isEmpty()) {
            	query.append("name:");
            	query.append(name);
            	separator = " AND ";
            }

            if (query.length() > 0) {
        		json.put("q", query.toString());
            }

            // ソート順
            switch(orderby) {
				// 自動
            case 5:
            	break;
				// 最終更新日が新しいもの
            case 11:
            	json.put("sort", "metadata_modified desc");
            	break;
				// 最終更新日が古いもの
            case 10:
            	json.put("sort", "metadata_modified asc");
            	break;
            }

            if (startPosition > 1) {
            	json.put("start", startPosition - 1);
            }
            json.put("rows", maxRecords);

            // 非公開データセットを含める
            json.put("include_private", true);

            // CKAN API 実行
            StringBuilder sb = new StringBuilder();
            int st = sendHttpRequest(ckanurl + "/package_search", apikey, json, sb);
            if (st == HttpURLConnection.HTTP_OK) {
            	JSONObject result = new JSONObject(sb.toString());

            	// リソースに ttid の情報を追加する
            	JSONArray results = result.getJSONObject("result").getJSONArray("results");
            	for (int i = 0; i < results.length(); i++) {
            		JSONObject metadata = results.getJSONObject(i);
            		JSONArray extras = metadata.getJSONArray("extras");
    				JSONArray resources = metadata.getJSONArray("resources");
        			// ttid を取得
    				String ttid = null;
            		for (int j = 0; j < extras.length(); j++) {
            			JSONObject extra = extras.getJSONObject(j);
            			if ("ttid".equals(extra.optString("key"))) {
            				ttid = extra.optString("value");
            				break;
            			}
            		}
    				// ttid がある場合は、リソースID を <ttid>:<リソースの順番> の形式に置き換える
					if (ttid != null) {
	    				for (int j = 0; j < resources.length(); j++) {
	    					JSONObject resource = resources.getJSONObject(j);
    						resource.put("id", ttid + ":" + j);
	    				}
    				}
            	}
                return result.toString();
            }

        } catch (JSONException e) {
        	e.printStackTrace();
        } finally {
        }
        return null;
	}

    /**
     * メタデータ検索（CSW 互換）
     *
     * @param ckanurl
     * @param apiKey TODO
     * @param condition
     * @param startpos
     * @param maxrec
     * @param orderby
     * @param orderby
     * @return
     */
    public static String getRecords(String ckanurl, String apiKey, Map<String,String> condition, int startpos, int maxrec, int orderby,
									String formats) {
        try{
        	JSONObject json = new JSONObject();
     		String and = "";
        	StringBuilder query = new StringBuilder();

            // 範囲（地理境界ボックス）
            if (condition.get("BBOX") != null) {
            	JSONObject extras = new JSONObject();
            	extras.put("ext_bbox", condition.get("BBOX"));
            	json.put("extras", extras);
            }

            // メタデータの更新日時（システムが管理）による検索
            if (condition.get("UPDATETERM") != null) {
            	query.append(and);
            	String[] updateterm = condition.get("UPDATETERM").split(",");
            	query.append("metadata_modified:[");
            	query.append(updateterm[0]);
            	query.append(" TO ");
            	query.append(updateterm[1]);
            	query.append("]");
        		and = " AND ";
            }

            // キーワード（AND）
            if (condition.get("KEYWORD") != null) {
            	String[] keywords = condition.get("KEYWORD").split("[ 　]", -1);
        		for (String word : keywords) {
        			query.append(and);
        			searchFields(query, word);
            		and = " AND ";
            	}
           	}

            // キーワード（OR）
            if (condition.get("KEYWORDOR") != null) {
            	String[] keywords = condition.get("KEYWORDOR").split("[ 　]", -1);
            	if (keywords.length > 0) {
            		String or = "";
        			query.append(and);
                	if (keywords.length > 1)
                		query.append("(");
            		for (String word : keywords) {
            			query.append(or);
            			searchFields(query, word);
            			or = " OR ";
            		}
                	if (keywords.length > 1)
                		query.append(")");
            		and = " AND ";
            	}
           	}

            // キーワード（NOT）
            if (condition.get("KEYWORDNOT") != null) {
            	String[] keywords = condition.get("KEYWORDNOT").split("[ 　]", -1);
            	if (keywords.length > 0) {
            		for (String word : keywords) {
            			query.append(and);
            			query.append("NOT ");
            			searchFields(query, word);
	            		and = " AND ";
            		}
            	}
           	}

            if (query.length() > 0) {
        		json.put("q", query.toString());
            }

            // 更新が新しい順
            json.put("sort", "metadata_modified desc");

            if (startpos > 1) {
            	json.put("start", startpos - 1);
            }
            json.put("rows", maxrec);

            // 非公開データセットを含める
            json.put("include_private", true);

            // CKAN API 実行
            StringBuilder sb = new StringBuilder();
            int st = sendHttpRequest(ckanurl + "/package_search", apiKey, json, sb);
            if (st == HttpURLConnection.HTTP_OK) {
                return GetRecordsResponseToJSON(sb.toString(), startpos, formats);
            }

        } catch (JSONException e) {
        	e.printStackTrace();
        } finally {
        }
        return null;
	}

    /**
     * キーワードが含まれる可能性のある全部のフィールドを含む条件式を作成する
     *
     * @param query
     * @param word
     */
    private static void searchFields(StringBuilder query, String word) {
       	word = word.replaceAll("([+\\-&|!(){}\\[\\]\\^\"~*?:\\\\])", "\\\\$1");
    	query
			.append("(title:").append(word)
			.append(" OR notes:").append(word)
			.append(" OR tags:").append(word)
			.append(" OR autor:").append(word)
			.append(" OR maintainer:").append(word)
			.append(" OR organization:").append(word)
			.append(" OR disaster_name:*").append(word)
			.append("*)");
    }

    /**
     * CKAN からのレスポンスを、従来の CSW に互換の形式に変換する
     *
     * @param sb
     * @param startpos
     * @return
     */
	private static String GetRecordsResponseToJSON(String jsonStr, int startpos, String formats) {
		try {
			JSONObject json = new JSONObject(jsonStr);
			JSONObject result = json.getJSONObject("result");
			if (json.getBoolean("success") && result != null) {
				JSONObject items = new JSONObject();
				//items.put("requestId", recid);
				JSONArray results = result.getJSONArray("results");
				JSONArray record = new JSONArray();
				items.put("numMatch", result.optString("count"));
				items.put("numReturn", String.valueOf(results.length()));
				int nextRecord = startpos + results.length();
				String nextrec = nextRecord > result.getInt("count") ? "0" : String.valueOf(nextRecord);
				items.put("nextRecord", nextrec);

				// メタデータ更新通知するリソースフォーマットを設定ファイルから取得
				if (formats == null)
					formats = Config.getString("CKAN_DOWNLOADABLE_FORMATS", "OGC WMS,WMS,XYZ,GEOJSON,SIP4D-ZIP,SIP4D-IMAGE");
				String regexp = formats.replaceAll(" *, *", "|").replaceAll(" +", " \\*").replaceAll("^", "^ \\*(").replaceAll("$", ") \\*\\$");

				for (int i = 0; i < results.length(); i++) {
					JSONObject rec = new JSONObject();
					JSONObject e = results.getJSONObject(i);
					rec.put("metadataId", e.optString("id"));
					rec.put("updateTime", e.optString("metadata_modified"));
					rec.put("fileIdentifier", e.optString("name"));
					rec.put("contactname", e.optString("author"));
					rec.put("title", e.optString("title"));
					rec.put("abstract", e.optString("notes"));
					rec.put("private", e.getBoolean("private"));
					// メタデータが新しく登録された場合は「新規」、更新されたメタデータの場合は「更新」とする
					try {
						rec.put("status", lang.__("New"));
						String metadata_created = e.optString("metadata_created");
						String metadata_modified = e.optString("metadata_modified");
						if(!metadata_created.equals(metadata_modified)) {
							rec.put("status", lang.__("Update<!--2-->"));
						}
					} catch(Exception e2) {
						logger.error("can't get status", e2);
					}
					// ttid 取得
					JSONArray extras = e.getJSONArray("extras");
					String ttid = null;
					for (int j = 0; j < extras.length(); j++) {
						JSONObject extra = extras.getJSONObject(j);
						String key = extra.optString("key");
						if ("ttid".equals(key)) {
							ttid = extra.optString("value");
							break;
						}
					}
					JSONArray resources = e.getJSONArray("resources");
					for (int j = 0; j < resources.length(); j++) {
						JSONObject resource = resources.getJSONObject(j);
						// メタデータ更新通知するリソースフォーマットは設定ファイルで指定したものとする
						//if (resource.getString("format").toUpperCase().matches("^ *(OGC *WMS|WMS|XYZ|XYZTILE|GEOJSON) *$")) {
						String format = resource.optString("format").toUpperCase();
						if (format.matches(regexp)) {
							JSONArray urls;
							if (!rec.has("wmsurls"))
								rec.put("wmsurls", (urls = new JSONArray()));
							else {
								urls = rec.getJSONArray("wmsurls");
								items.put("wmsMoreThanOne", true);
							}
							JSONObject jsonUrl = new JSONObject();
							jsonUrl.put("url", resource.optString("url"));
							jsonUrl.put("name", resource.optString("name"));
							// ttid がある場合は resourceid を iitd:index に置き換える
							if (StringUtils.isEmpty(ttid))
								jsonUrl.put("ckanresourceid", resource.get("id"));
							else
								jsonUrl.put("ckanresourceid", ttid + ":" + j);
							jsonUrl.put("ckanresourceformat", resource.optString("format"));
							urls.put(jsonUrl);
						}
						else if ("thumbnail.png".equals(resource.optString("name"))) {
							rec.put("thumbnail", resource.optString("url"));
						}
					}

					// WMS/XYZ/GeoJSON があるのもののみ追加する
					if (rec.has("wmsurls"))
						record.put(rec);
				}
				items.put("record", record);
				return items.toString();
			}
		}
		catch (JSONException e) {
		}
		return null;
	}

	/**
	 * 画面に表示する「地図情報」を設定する
	 *
	 * @param layerId
	 * @param json
	 */
	public static void getSpatial(Long mapId, String layerId, JSONObject json) {
		MapDB mapDB = MapDB.getMapDB();

		double[] bbox;
		try {
			// レイヤ内の全データの外接矩形を取得
			//bbox = mapDB.getFeatureDataExtent(layerId);
			// 履歴レイヤの場合は最新データで外接矩形を取得するように修正
			// ※被災レイヤの場合だと、過去災害の地物が範囲に含まれてしまうため。
			bbox = ExMapDB.getFeatureDataExtent(layerId, /*timeParam*/null);
			if (bbox != null) {
				bbox = scaleBBox(bbox, (bbox[2] - bbox[0]) * 1.1, (bbox[3] - bbox[1]) * 1.1);
				getSpatial("spatial", bbox, json);
			}
			// データがない場合は「地図情報」を削除
			else {
				/*
				LayoutInfo layout = mapDB.getLayoutInfo(mapId);
				if (layout != null) {
					bbox = layout.mapExtent;
					if (bbox == null)
						return;
				}
				*/
				json.remove("spatial");
			}
		} catch (Exception e) {
		}
	}
	public static void getSpatial(String key, double[] bbox, JSONObject json) {
		try {
			json.put(key,"{\"type\":\"Polygon\",\"coordinates\":[[["
					 + bbox[0] + "," + bbox[1] + "], ["
					 + bbox[2] + "," + bbox[1] + "], ["
					 + bbox[2] + "," + bbox[3] + "], ["
					 + bbox[0] + "," + bbox[3] + "], ["
					 + bbox[0] + "," + bbox[1] + "]]]}");
		} catch (Exception e) {
		}
	}

	/**
	 * 地物がない場合のサムネイル用にマップの表示範囲を取得する
	 * @param mapId
	 * @param json
	 */
	public static void getSpatialForThum(Long mapId, JSONObject json) {
		try {
			MapDB mapDB = MapDB.getMapDB();
			LayoutInfo layout = mapDB.getLayoutInfo(mapId);
			if (layout != null) {
				double[] bbox = layout.mapExtent;
				if (bbox != null)
					getSpatial("spatialForThum", bbox, json);
			}
		} catch (JSONException e) {
		}
	}

	/**
     * HTTP GET/POST リクエストを送信する
     *
     * @param cswurl 送信先クリアリングハウスのURL
     * @param user ユーザ名
     * @param passwd パスワード
     * @param query 送信するクエリ（GET/POST）またはデータ（POST）
     * @param method GETまたはPOSTを指定
     * @param response レスポンスを格納する（出力）
     * @return HTTP Status
     */
    static int sendHttpRequest(String ckanwurl, String apikey, JSONObject json, StringBuilder response){
		long starttime = System.currentTimeMillis();
        int httpstatus;
        HttpURLConnection urlcon = null;
        String url = null;
        String method = "POST";
        try{
            url = ckanwurl;
            URL urlobj = new URL(url);
            urlcon = (HttpURLConnection)urlobj.openConnection();
            urlcon.setUseCaches(false);
            urlcon.setDefaultUseCaches(false);
            urlcon.setInstanceFollowRedirects(true);

            if (StringUtil.isNotEmpty(apikey)) {
                urlcon.setRequestProperty("Authorization", apikey);
            }
            urlcon.setRequestMethod(method);
            if ("POST".equals(method)){
            	// 22/06/17 CKAN 2.8.3から2.9.4へのアップデートで content-type を明示的に指定する必要あり
                urlcon.setRequestProperty("Content-Type", "application/json");
                urlcon.setDoOutput(true);
                BufferedOutputStream reqbos = new BufferedOutputStream(urlcon.getOutputStream());
                reqbos.write(json.toString().getBytes("UTF-8"));
                reqbos.close();
            }
            httpstatus = urlcon.getResponseCode();
            logger.info("--- sendHttpRequest statuscode: "+httpstatus);
            byte[] buff = new byte[4096];
            int len;
            if(httpstatus == HttpURLConnection.HTTP_OK){
                BufferedInputStream bis = new BufferedInputStream(urlcon.getInputStream());
                while ((len = bis.read(buff, 0, buff.length)) > 0)
                	response.append(new String(buff, 0, len, "UTF-8"));
            }
            else {
            	InputStream is = urlcon.getErrorStream();
            	if (is != null) {
                    BufferedInputStream bis = new BufferedInputStream(is);
                    while ((len = bis.read(buff, 0, buff.length)) > 0)
                    	response.append(new String(buff, 0, len, "UTF-8"));
            	}
            	logger.warn("url: "+url+" body: "+json.toString()+" response: "+response);
            }
            return httpstatus;
        }catch(Exception e){
        	logger.error("url: "+url);
            logger.error(e,e);
            return -1;
        }finally{
        	// https の場合、SSLオーバヘッドでリクエスト時間が延びるため、disconnectしてしまうとリクエストのたびにオーバヘッドがかかってしまう。
        	// リクエストが複数連続する場合は KeepAlive を利用してSSLのオーバヘッドを少なくするために disconnect() で接続を切らないようにする。
        	//if(urlcon != null)
        	//urlcon.disconnect();
    		long endtime = System.currentTimeMillis();
    		logger.info("[MethodDuration] CKANUtil.sendHttpRequest elapsed: "+String.format("%.2f", (double)(endtime-starttime)/1000)+"s (start at "+new SimpleDateFormat("yyyy/MM/dd HH:mm:ss").format(new Date(starttime))+")");
        }
    }

    public static Map<String, Object> json2Items(JSONObject json) {
    	Map<String, Object> items = new HashMap<>();
    	@SuppressWarnings("unchecked")
			Iterator<String> it = json.keys();
    	while(it.hasNext()) {
    		try {
        		String key = (String) it.next();
        		Object value = json.get(key);
        		if(key.equals("notes")) key = "abstr";
        		else if(key.equals("private")) {
        			key = "isOpen";
        			value = ((Boolean) value) ? "1" : "0";
        		}
        		else if(key.equals("license_id")) key = "licenseInfo";
        		else if(key.equals("owner_org")) key = "organization";
        		else if(key.equals("author_email")) key = "authorEmail";
        		else if(key.equals("maintainer_email")) key = "maintainerEmail";
        		else if(key.equals("tags")) {
        			StringBuffer sb = new StringBuffer();
        			JSONArray tags = (JSONArray) value;
        			for(int idx=0; idx<tags.length(); idx++) {
        				String tag = tags.optString(idx);
        				if(0<sb.length()) sb.append(",");
        				sb.append(tag);
        			}
        			value = sb.toString();
        		}
        		// TODO: thumnailUrl
        		items.put(key, value);
    		} catch(Exception e) {
    			logger.error("CKAN json2Items error", e);
    		}
    	}
    	return items;
    }

	/**
	 * メタデータ登録・更新
	 * @param items
	 * @return
	 */
	public static boolean uploadMetadata(String ckanurl, String apikey, Map<String, Object> items, boolean update, boolean isTraining) {
		try {
			JSONObject json = new JSONObject() {
					public JSONObject put(String key, Object value) throws JSONException {
						// 値が null でなく空文字列でない場合のみ put する
						if (value != null && !(value instanceof String && ((String)value).isEmpty())) {
							super.put(key, value);
						}
						return this;
					}
				};

			// 標準フィールド
			json.put("name", items.get("name"));
			json.put("title", items.get("title"));
			json.put("url", items.get("systemUrl"));
			json.put("notes", items.get("abstr"));
			json.put("private", !"1".equals(items.get("isOpen")));
			json.put("license_id", items.get("licenseInfo"));
			json.put("version", items.get("version"));
			json.put("owner_org", items.get("organization"));
			json.put("author",  items.get("author"));
			json.put("author_email", items.get("authorEmail"));
			json.put("maintainer", items.get("maintainer"));
			json.put("maintainer_email", items.get("maintainerEmail"));
			json.put("state", "active");

			// タグ
			JSONArray tags = null;
			String strTags = (String)items.get("tags");
			if (strTags != null && !strTags.isEmpty()) {
				tags = new JSONArray();
				for (String strTag : strTags.split(",")) {
					JSONObject tag = new JSONObject();
					tag.put("name", strTag);
					tags.put(tag);
				}
				json.put("tags", tags);
				json.put("num_tags", tags.length());
			}

			// カスタムフィールド
			JSONArray extras = new JSONArray();
			putCustom(extras, "information_type", items.get("infoType"));
			putCustom(extras, "depend_information_type", items.get("depInfoType"));
//			putCustom(extras, "disaster_name", items.get("disasterName"));
//			putCustom(extras, "disaster_id", items.get("disasterId"));
			putCustom(extras, "system_name", items.get("systemName"));
//			putCustom(extras, "system_url", items.get("systemUrl"));
			putCustom(extras, "language", items.get("language"));
//			putCustom(extras, "minx", items.get("minx"));
//			putCustom(extras, "miny", items.get("miny"));
//			putCustom(extras, "maxx", items.get("maxx"));
//			putCustom(extras, "maxy", items.get("maxy"));
			putCustom(extras, "spatial", items.get("spatial"));
			putCustom(extras, "information_date", items.get("informationDate"));
			json.put("extras", extras);

			// メタデータを登録する
			StringBuilder sb = new StringBuilder();
			int st;
        	sb = new StringBuilder();
        	// 更新
			if (update) {
            	json.put("id", items.get("name"));
            	st = sendHttpRequest(ckanurl + "/package_update", apikey, json, sb);
			}
			// 新規
			else {
				// 念のため、あらかじめ削除する
				deleteMetadata((String)items.get("name"), apikey, isTraining);
				st = sendHttpRequest(ckanurl + "/package_create", apikey, json, sb);
			}

            // 結果を JSON に変換
            JSONObject data = null;
            String strData = null;
            if (sb.length() > 0) {
				strData = sb.toString();
				try {
					data = new JSONObject(strData);
				} catch (JSONException e) {
				}
	        }

            // エラー？
            if (st != HttpURLConnection.HTTP_OK || !data.getBoolean("success")) {
            	if (data != null)
            		items.put("error", data.getJSONObject("error").toString());
            	else if (strData != null)
            		items.put("error", strData);
            	return false;
            }

            // サムネイルを追加する
            String thumnailUrl = (String)items.get("thumnailUrl");
            if (thumnailUrl != null && !thumnailUrl.isEmpty()) {
	            json = new JSONObject();
	            json.put("package_id", data.getJSONObject("result").optString("id"));
	            json.put("name", "thumbnail.png");
	            json.put("format", "PNG");
	            json.put("url", thumnailUrl);
	            json.put("description", lang.__("Thumbnail URL"));
	            json.put("mimetype", "image/png");
	            json.put("upload", "fils_data");
	            sb = new StringBuilder();
	            st = sendHttpRequest(ckanurl + "/resource_create", apikey, json, sb);
            }

            // WMS URL
            String wmsUrl = (String)items.get("wms");
            String wmsId = (String)items.get("wmsId");
            if (wmsUrl != null && !wmsUrl.isEmpty()) {
	            json = new JSONObject();
            	if (wmsId != null && !wmsId.isEmpty()) {
            		json.put("id", wmsId);
            	}
	            json.put("package_id", data.getJSONObject("result").optString("id"));
	            json.put("name", "OGC WMS");
	            json.put("format", "OGC WMS");
	            json.put("url", wmsUrl);
	            json.put("description", "WMS URL");
	            sb = new StringBuilder();
	            st = sendHttpRequest(ckanurl + "/resource_create", apikey, json, sb);
            }

            // WFS URL
            String wfsUrl = (String)items.get("wfs");
            String wfsId = (String)items.get("wfsId");
            if (wfsUrl != null && !wfsUrl.isEmpty()) {
	            json = new JSONObject();
            	if (wfsId != null && !wfsId.isEmpty()) {
            		json.put("id", wfsId);
            	}
	            json.put("package_id", data.getJSONObject("result").optString("id"));
	            json.put("name", "OGC WFS");
	            json.put("format", "OGC WFS");
	            json.put("url", wfsUrl);
	            json.put("description", "WFS URL");
	            sb = new StringBuilder();
	            st = sendHttpRequest(ckanurl + "/resource_create", apikey, json, sb);
            }

            // GeoJSON URL
            String geoJsonUrl = (String)items.get("geojson");
            String geoJsonId = (String)items.get("geojsonId");
            if (geoJsonUrl != null && !geoJsonUrl.isEmpty()) {
	            json = new JSONObject();
            	if (geoJsonId != null && !geoJsonId.isEmpty()) {
            		json.put("id", geoJsonId);
            	}
	            json.put("package_id", data.getJSONObject("result").optString("id"));
	            json.put("name", "GeoJSON");
	            json.put("format", "GeoJSON");
	            json.put("url", geoJsonUrl);
	            json.put("description", "GeoJSON URL");
	            sb = new StringBuilder();
	            st = sendHttpRequest(ckanurl + "/resource_create", apikey, json, sb);
            }

            // XYZ URL
            String xyzUrl = (String)items.get("xyz");
            String xyzId = (String)items.get("xyzId");
            if (xyzUrl != null && !xyzUrl.isEmpty()) {
	            json = new JSONObject();
            	if (xyzId != null && !xyzId.isEmpty()) {
            		json.put("id", xyzId);
            	}
	            json.put("package_id", data.getJSONObject("result").optString("id"));
	            json.put("name", "XYZ");
	            json.put("format", "XYZ");
	            json.put("url", xyzUrl);
	            json.put("description", "XYZ URL");
	            sb = new StringBuilder();
	            st = sendHttpRequest(ckanurl + "/resource_create", apikey, json, sb);
            }
            return true;

		} catch (JSONException e) {
			items.put("error", e.toString());
			return false;
		}
	}

	/**
	 * サムネイルを作成する
	 * @param wms
	 * @param cid
	 * @param mapId
	 * @param layerId
	 * @param epsgCode
	 * @return
	 */
	public static String thumbnailUrl(String matadataId, int cid, long mapId, String layerId, double[] bbox, int epsgCode) {

		if (bbox == null)
			return null;

		MapDB mapDB = MapDB.getMapDB();
		try {

			// サイズがゼロの場合
			if (bbox[0] == bbox[2] && bbox[1] == bbox[3]) {
				bbox = new double[] { bbox[0] - 0.01, bbox[1] - 0.01, bbox[2] + 0.01, bbox[3] + 0.01 };
			}

			// 座標変換
			if (epsgCode != 4326) {
				CoordinateReferenceSystem crsFrom = CRS.decode("EPSG:4326");
				CoordinateReferenceSystem crsTo = CRS.decode("EPSG:" + epsgCode);
				MathTransform transform = CRS.findMathTransform(crsFrom, crsTo, true);
				double[] newBbox = new double[4];
				transform.transform(bbox, 0, newBbox, 0, 2);
				bbox = newBbox;
			}

			// bbox の縦横比をサムネイルに合うように調整する
			double bboxWidth = bbox[2] - bbox[0];
			double bboxHeight = bbox[3] - bbox[1];
			if (THUMBNAIL_WIDTH * bboxHeight >= THUMBNAIL_HEIGHT * bboxWidth)
				bboxWidth = bboxHeight * ((double)THUMBNAIL_WIDTH / (double)THUMBNAIL_HEIGHT);
			else
				bboxHeight = bboxWidth * ((double)THUMBNAIL_HEIGHT / (double)THUMBNAIL_WIDTH);

			bbox = scaleBBox(bbox, bboxWidth, bboxHeight);

			/*
			// WMW リクエストを作成する
			StringBuilder sb = new StringBuilder()
				.append(wms.replaceAll("\\?.*$", ""))
				.append("?SERVICE=WMS&TRANSPARENT=FALSE&SERVICE=WMS&VERSION=1.1.1&REQUEST=GetMap&FORMAT=image%2Fpng")
				.append("&SRS=EPSG%3A" + epsgCode)
				.append("&cid=").append(cid)
				.append("&mid=").append(mapId)
				.append("&LAYERS=").append(layerId)
				.append("&BBOX=").append(BigDecimal.valueOf(bbox[0]).toPlainString())
				.append(",").append(BigDecimal.valueOf(bbox[1]).toPlainString())
				.append(",").append(BigDecimal.valueOf(bbox[2]).toPlainString())
				.append(",").append(BigDecimal.valueOf(bbox[3]).toPlainString())
				.append("&WIDTH=").append(thumbnailWidth)
				.append("&HEIGHT=").append(thumbnailHeight);
			return sb.toString();
			*/

			// ｅコミマップのベースレイヤを取得する
			MapInfo mapInfo = mapDB.getMapInfo(mapId);
			LayerInfo baseLayerInfo = null;
			for (int i = 0; i < mapInfo.countMapLayerInfo(); i++) {
				MapLayerInfo mapLayerInfo = mapInfo.getMapLayerInfo(i);
				if (LayerInfo.getGroupType(mapLayerInfo.getLayerType()) == LayerInfo.GROUPTYPE_BASE) {
					LayerInfo layerInfo = mapDB.getLayerInfo(mapLayerInfo.layerId);
					if (baseLayerInfo == null)
						baseLayerInfo = layerInfo;
					if (mapLayerInfo.visible) {
						baseLayerInfo = layerInfo;
						break;
					}
				}

				else if (mapLayerInfo.layerId.equals(layerId)) {
				}
			}
			String layers = layerId;
			if (baseLayerInfo != null)
				layers += "," + baseLayerInfo.layerId;

			// サムネイルのイメージを作成する
			MapImageBuilder mapImageBuilder = new MapImageBuilder();
			// time_from=-infinity/time_to=infinity の地物が表示されない問題への対応
			mapImageBuilder.setTimeParams("9000-01-01", null);
			BufferedImage image = mapImageBuilder.createMapImage(mapDB, null, mapId, layers,
																 bbox, THUMBNAIL_WIDTH, THUMBNAIL_HEIGHT, 1, 1.0, epsgCode, null);

			/*
			// イメージを png 形式で出力する
	        ByteArrayOutputStream baos = new ByteArrayOutputStream();
	        BufferedOutputStream bos = new BufferedOutputStream(baos);
	        ImageIO.write(image, "png", bos);
	        bos.flush();
	        bos.close();
	        return baos.toByteArray();
	        */

	        /*
	        // base64 形式に変換する
	        byte[] bImage = baos.toByteArray();
	        byte[] encoded = new Base64().encode(bImage);
	        String url = "data:image/png;base64," + new String(encoded);
	        return url;
	        */

			// イメージを PNG 形式でファイルに書き込む
			File thumbnailDir = new File(Config.getMapDir() + "/" + THUMBNAILE_DIR);
			thumbnailDir.mkdirs();
			File thumbnailFile = new File(thumbnailDir, matadataId + ".png");
			FileOutputStream fos = new FileOutputStream(thumbnailFile);
			BufferedOutputStream bos = new BufferedOutputStream(fos);
			ImageOutputStream ios = ImageIO.createImageOutputStream(bos);
			ImageWriter iw = (ImageWriter) ImageIO.getImageWritersByFormatName("png").next();
			iw.setOutput(ios);
			iw.write(image);
			ios.flush();
			ios.close();
			bos.close();
			return Config.getEcommapURL(null) + "map/" + THUMBNAILE_DIR + "/" + matadataId + ".png";

		} catch (Exception e) {
			// TODO 自動生成された catch ブロック
			e.printStackTrace();
			return null;
		}
	}

	/**
	 * XYZタイルよりサムネイルを作成する（未使用）
	 * @param matadataId
	 * @param xyzUrl
	 * @param bbox
	 * @param epsgCode
	 * @return
	 */
	public static String thumbnailUrlFromXyz(String matadataId, String xyzUrl, double[] bbox, int epsgCode) {
		if (bbox == null)
			return null;

		try {

			// 座標変換
			if (epsgCode != 4326) {
				CoordinateReferenceSystem crsFrom = CRS.decode("EPSG:4326");
				CoordinateReferenceSystem crsTo = CRS.decode("EPSG:" + epsgCode);
				MathTransform transform = CRS.findMathTransform(crsFrom, crsTo, true);
				double[] newBbox = new double[4];
				transform.transform(bbox, 0, newBbox, 0, 2);
				bbox = newBbox;
			}

			// bbox の縦横比をサムネイルに合うように調整する
			double bboxWidth = bbox[2] - bbox[0];
			double bboxHeight = bbox[3] - bbox[1];
			if (THUMBNAIL_WIDTH * bboxHeight >= THUMBNAIL_HEIGHT * bboxWidth)
				bboxWidth = bboxHeight * ((double)THUMBNAIL_WIDTH / (double)THUMBNAIL_HEIGHT);
			else
				bboxHeight = bboxWidth * ((double)THUMBNAIL_HEIGHT / (double)THUMBNAIL_WIDTH);
			bbox = scaleBBox(bbox, bboxWidth, bboxHeight);

			// ズームレベルを決定
			int zoomLevel = (int)(Math.log(EQUATOR_LENGTH / bboxWidth) / Math.log(2.0));
			double resolution = EQUATOR_LENGTH / 256.0 * Math.pow(0.5, zoomLevel);

			// サムネイルのイメージを作成する
			LayerImageBuilder builder = new XYZImageBuilder(xyzUrl, epsgCode, 0);
			BufferedImage image = builder.getImage(null, bbox, resolution, zoomLevel);

			// イメージを PNG 形式でファイルに書き込む
			File thumbnailDir = new File(Config.getMapDir() + "/" + THUMBNAILE_DIR);
			thumbnailDir.mkdirs();
			File thumbnailFile = new File(thumbnailDir, matadataId + ".png");
			ImageIO.write(image, "png", thumbnailFile);
			return Config.getEcommapURL(null) + "map/" + THUMBNAILE_DIR + "/" + matadataId + ".png";

		} catch (Exception e) {
			// TODO 自動生成された catch ブロック
			e.printStackTrace();
			return null;
		}
	}

	/**
	 * データURL よりサムネイルを作成する
	 * @param matadataId
	 * @param dataUrl
	 * @return
	 */
	public static String thumbnailUrlFromDataUrl(String matadataId, String dataUrl) {
		try {
			byte[] imagedata = DatatypeConverter.parseBase64Binary(dataUrl.substring(dataUrl.indexOf(",") + 1));
			BufferedImage image = ImageIO.read(new ByteArrayInputStream(imagedata));
			File thumbnailDir = new File(Config.getMapDir() + "/" + THUMBNAILE_DIR);
			thumbnailDir.mkdirs();
			File thumbnailFile = new File(thumbnailDir, matadataId + ".png");
			ImageIO.write(image, "png", thumbnailFile);
			return Config.getEcommapURL(null) + "map/" + THUMBNAILE_DIR + "/" + matadataId + ".png";

		} catch (IOException e) {
			// TODO 自動生成された catch ブロック
			e.printStackTrace();
			return null;
		}
	}

	/**
	 * bbox を、中心位置を固定して拡大／縮小する
	 *
	 * @param bbox
	 * @param width
	 * @param height
	 * @return
	 */
	private static double[] scaleBBox(double[] bbox, double width, double height) {
		return new double[] {
			(bbox[0] + bbox[2] - width) * 0.5,
			(bbox[1] + bbox[3] - height) * 0.5,
			(bbox[0] + bbox[2] + width) * 0.5,
			(bbox[1] + bbox[3] + height) * 0.5
		};
	}

	private static void putCustom(JSONArray array, String key, Object value) throws JSONException {
		if (value != null && !((String)value).isEmpty()) {
			JSONObject json = new JSONObject();
			json.put("key", key);
			json.put("value", value);
			array.put(json);
		}
	}

    /**
     * メタデータ削除
     * クリアリングハウスに DeleteMetadata リクエストを送信してメタデータを削除する。
     *
     * @param cswurl 送信先クリアリングハウスのURL
     * @param user ユーザ名
     * @param passwd パスワード
     * @param id 削除するメタデータのファイル識別子
     * @return 削除結果、true/false
     */
	public static boolean deleteMetadata(String mdFileID, String apikey, boolean isTraining) {
		try {
		    String ckanurl = Config.getString(isTraining ? "CKAN_URL_TRAINING" : "CKAN_URL");

	        JSONObject json = new JSONObject();
	        json.put("id", mdFileID);
	        StringBuilder sb = new StringBuilder();
	        int st = sendHttpRequest(ckanurl + "/package_delete", apikey, json, sb);
	        if (st != HttpURLConnection.HTTP_OK)
	            return false;

	        //サムネイル画像ファイルを削除する
			new File(Config.getMapDir() + "/" + THUMBNAILE_DIR + "/" + mdFileID + ".png").delete();

			// レイヤを非公開に設定する

	        return true;
		}
		catch (JSONException e) {
			//e.printStackTrace();
			return false;
		}
	}

    /**
     * メタデータ取得
     * 指定したクリアリングハウスに GetRecordById リクエストを送信してメタデータを取得する。
     * @param ckanresourceid TODO
     * @param result TODO
     * @param id メタデータのファイル識別子
     * @return メタデータ（MD_Metadata XML）
     */
	public static JSONObject getRecordById(String ckanurl, String apikey, String metadataid, String ckanresourceid) {
		return getRecordById(ckanurl, apikey, metadataid, ckanresourceid, null, null);
	}
	public static JSONObject getRecordById(String ckanurl, String apikey, String metadataid, String ckanresourceid, JSONObject result, Map<String, JSONObject> organizationMap) {

		try {
			JSONObject json;
			StringBuilder sb = new StringBuilder();

			if (result == null) {
				// 最初に ttid で検索を試みる
				json = searchByTtid(ckanurl, apikey, ckanresourceid); 
				if (json != null) {
					result = json.getJSONObject("result");
					ckanresourceid = json.getJSONObject("resource").optString("id");
				}
				else {
					json = new JSONObject();
					json.put("id", metadataid);
			        int st = sendHttpRequest(ckanurl + "/package_show", apikey, json, sb);
			        if (st != HttpURLConnection.HTTP_OK)
			        	return null;
			        JSONObject data = new JSONObject(sb.toString());
			        if (!data.getBoolean("success"))
			        	return null;
					result = data.getJSONObject("result");
				}
			}

			// 組織の一覧を取得する（バックグラウンド処理用）
			if (organizationMap != null && organizationMap.isEmpty()) {
				List<JSONObject> list = getOrganizetionList(apikey, ckanurl, true);
				if (list != null) {
					for (JSONObject roganization : list) {
						try {
							organizationMap.put(roganization.optString("id"), roganization);
						} catch (JSONException e) {
						}
					}
				}
				// 取得済みであることを示すため、最低１個は追加する
				if (organizationMap.isEmpty()) {
					organizationMap.put("",  null);
				}
			}

			// 組織ID から組織のデータを取得する
			String organizationId = getString(result, "owner_org");
			JSONObject organizationData = null;
			// 取得済みの組織一覧（organizationMap）より取得を試みる
			if (organizationMap != null && organizationId != null && organizationMap.containsKey(organizationId)) {
				organizationData = new JSONObject("{\"success\": true}");
				organizationData.put("result", organizationMap.get(organizationId));
			}
			// CKAN より取得する
			if (organizationData == null) {
				organizationData = getOrganizetion(ckanurl, apikey, organizationId);
			}

			// 標準フィールド
	        json = new JSONObject();
			json.put("infoType", getString(result, "name"));
			json.put("title", getString(result, "title"));
			json.put("systemUrl", getString(result, "url"));
			json.put("abstr", getString(result, "notes"));
			json.put("isOpen", result.getBoolean("private") ? "2" : "1");
			json.put("version", getString(result, "version"));
			json.put("author",  getString(result, "author"));
			json.put("authorEmail", getString(result, "author_email"));
			json.put("maintainer", getString(result, "maintainer"));
			json.put("maintainerEmail", getString(result, "maintainer_email"));
			json.put("metadataCreated", getString(result, "metadata_created"));
			json.put("metadataModified", getString(result, "metadata_modified"));
			json.put("organization", getString(result, "owner_org"));
			json.put(ORGANIZATION_DATA, organizationData);
			json.put("licenseInfo", getString(result, "license_id"));

			// タグ
			JSONArray tags = result.getJSONArray("tags");
			if (tags != null && tags.length() > 0) {
				sb = new StringBuilder();
				for (int i = 0; i < tags.length(); i++) {
					JSONObject tag = tags.getJSONObject(i);
					if ("active".equals(tag.optString("state"))) {
						sb.append(",");
						sb.append(tag.optString("name"));
					}
				}
				json.put("tags", sb.substring(1));
			}

			// カスタムフィールド
			Map<String, String> custom = new HashMap<String, String>();
			custom.put("information_type", "infoType");
			custom.put("depend_information_type", "depInfoType");
//			custom.put("disaster_name", "disasterName");
//			custom.put("disaster_id", "disasterId");
			custom.put("system_name", "systemName");
//			custom.put("system_url", "systemUrl");
			custom.put("language", "language");
//			custom.put("minx", "minx");
//			custom.put("miny", "miny");
//			custom.put("maxx", "maxx");
//			custom.put("maxy", "maxy");
			custom.put("spatial", "spatial");
			custom.put("information_date", "informationDate");
			JSONArray extras = result.getJSONArray("extras");
			for (int i = 0; i < extras.length(); i++) {
				JSONObject extra = extras.getJSONObject(i);
				String key = extra.optString("key");
				String name = custom.get(key);
				if (name != null) {
					json.put(name, getString(extra, "value"));
				}
			}

			// リソース
	        JSONArray resources = result.getJSONArray("resources");
	        if (resources != null) {
		        for (int i = 0; i < resources.length(); i++) {
		        	JSONObject resource = resources.getJSONObject(i);
		        	String format = resource.optString("format");
		        	if (format.toUpperCase().matches("^ *(OGC *WMS|WMS) *$")) {
						if (ckanresourceid == null || ckanresourceid.equals(getString(resource, "id"))) {
					        json.put("wmsurl", getString(resource, "url"));
					        json.put("wms", getString(resource, "url"));
					        json.put("wmsid", getString(resource, "id"));

					        if (ckanresourceid == null && !json.has("ckanresourceid")) {
					        	json.put("ckanresourceid", getString(resource, "id"));
					        }
						}
		        	}
		        	else if (format.toUpperCase().matches("^ *(XYZ|XYZTILE) *$")) {
						if (ckanresourceid == null || ckanresourceid.equals(getString(resource, "id"))) {
					        json.put("xyzurl", getString(resource, "url"));
						}
					}
		        	else if (format.toUpperCase().matches("^ *GEOJSON *$")) {
						if (ckanresourceid == null || ckanresourceid.equals(getString(resource, "id"))) {
					        json.put("geojson", getString(resource, "url"));
					        json.put("geojsonid", getString(resource, "id"));
						}
					}
		        	else if (format.toUpperCase().matches("^ *(SIP4D|SIP4D *ZIP|SIP4D_ZIP|SIP4D-ZIP) *$")) {
						if (ckanresourceid == null || ckanresourceid.equals(getString(resource, "id"))) {
					        json.put("sip4dzip", getString(resource, "url"));
						}
					}
		        	else if (format.toUpperCase().matches("^ *(OGC *WFS|WFS) *$")) {
				        json.put("wfsurl", getString(resource, "url"));
				        json.put("wfs", getString(resource, "url"));
				        json.put("wfsid", getString(resource, "id"));
		        	}
		        }
	        }

	        return json;
	 	}
		catch (JSONException e) {
			e.printStackTrace();
			return null;
		}
	}

	/**
	 * メタデータ取得結果のJSONから組織名を取得
	 * @param record メタデータ取得結果のJSON
	 * @return 組織名（取得失敗時は null）
	 */
	public static String getOrganizationNameByRecord(JSONObject record) {
		if(record.isNull(ORGANIZATION_DATA))
			return null;
		try {
			JSONObject organizationData = record.getJSONObject(ORGANIZATION_DATA);
			JSONObject result = organizationData.getJSONObject("result");
			//String organizationName = result.getString("name");
			String organizationName = result.optString("display_name");
			return organizationName;
		} catch(JSONException e) {
			logger.error("json error", e);
			return null;
		}
	}

	/**
	 * JSONObject の getString が　null 値に対して "null" という文字列を返すことへの対応
	 * @param json
	 * @param name
	 * @return
	 */
	private static String getString(JSONObject json, String name) {
		try {
			if (json.isNull(name))
				return null;
			else
				return json.optString(name);
		} catch (JSONException e) {
			return null;
		}
	}

	/**
	 * 組織の一覧を取得する
	 * @param all TODO
	 * @return
	 */
	public static List<JSONObject> getOrganizetionList(String apikey, boolean isTraining, boolean all) {
	    String ckanurl = Config.getString(isTraining ? "CKAN_URL_TRAINING" : "CKAN_URL");
	    return getOrganizetionList(apikey, ckanurl, all);
	}
	public static List<JSONObject> getOrganizetionList(String apikey, String ckanurl, boolean all) {
        try {
		    JSONObject json = new JSONObject();
		    String api;
		    if (all) {
		    	json.put("all_fields", true);
		    	api = "/organization_list";
		    }
		    else {
				json.put("permission", "create_dataset");
				api = "/organization_list_for_user";
		    }
	        StringBuilder sb = new StringBuilder();
	        int st = sendHttpRequest(ckanurl + api, apikey, json, sb);
	        if (st != HttpURLConnection.HTTP_OK)
	        	return null;
	    	JSONObject data = new JSONObject(sb.toString());
	        if (!data.getBoolean("success"))
	        	return null;
	        JSONArray result = data.getJSONArray("result");
	        List<JSONObject> list = new ArrayList<JSONObject>();
	        for (int i = 0; i < result.length(); i++) {
	        	list.add(result.getJSONObject(i));
	        }
	        return list;
		} catch (JSONException e) {
			return null;
		}
	}

	/**
	 * 組織情報を取得する
	 * @return
	 */
	public static JSONObject getOrganizetion(String ckanurl, String apikey, String id) {
        try {
		    JSONObject json = new JSONObject();
			json.put("id", id);
	        StringBuilder sb = new StringBuilder();
	        int st = sendHttpRequest(ckanurl + "/organization_show", apikey, json, sb);
	        if (st != HttpURLConnection.HTTP_OK)
	        	return null;
	    	JSONObject data = new JSONObject(sb.toString());
	        if (!data.getBoolean("success"))
	        	return null;
	        return data;
		} catch (JSONException e) {
			return null;
		}
	}

	/**
	 * ライセンスの一覧を取得する
	 * @return
	 */
	public static List<JSONObject> getLicenseList(boolean isTraining) {
        try {
		    String ckanurl = Config.getString(isTraining ? "CKAN_URL_TRAINING" : "CKAN_URL");
		    JSONObject json = new JSONObject();
	        StringBuilder sb = new StringBuilder();
	        int st = sendHttpRequest(ckanurl + "/license_list", null, json, sb);
	        if (st != HttpURLConnection.HTTP_OK)
	        	return null;
	    	JSONObject data = new JSONObject(sb.toString());
	        if (!data.getBoolean("success"))
	        	return null;
	        JSONArray result = data.getJSONArray("result");
	        List<JSONObject> list = new ArrayList<JSONObject>();
	        for (int i = 0; i < result.length(); i++) {
	        	list.add(result.getJSONObject(i));
	        }
	        return list;
		} catch (JSONException e) {
			return null;
		}
	}

	/**
     * id を指定してメタデータを取得する
     *
	 * @param ckanurl
     * @param id
	 * @return
	 */
	public static JSONObject getRecord(String ckanurl, String apiKey, String id) {
        try{
        	JSONObject json = new JSONObject();
    		json.put("id", id);

            // CKAN API 実行
            StringBuilder sb = new StringBuilder();
            int st = sendHttpRequest(ckanurl + "/package_show", apiKey, json, sb);
            if (st == HttpURLConnection.HTTP_OK) {
    	    	json = new JSONObject(sb.toString());
    	    	JSONObject result = json.getJSONObject("result");
    	        if (json.getBoolean("success") && result != null) {
    	        	return result;
    	        }
            }
        } catch (JSONException e) {
        	e.printStackTrace();
        }
        return null;
	}

	/**
	 * Solr クエリを指定して CKAN を検索する
	 */
	public static List<List<JSONObject>> searchResourcesBySolrQuery(String ckanurl, String apiKey, String solrQuery) {
		return searchResourcesBySolrQuery(ckanurl, apiKey, solrQuery, 1000);
	}
	public static List<List<JSONObject>> searchResourcesBySolrQuery(String ckanurl, String apiKey, String solrQuery, int rows) {
		List<List<JSONObject>> resourcesList = new ArrayList<>();
		if (solrQuery != null)
			solrQuery = solrQuery.replaceAll("[\r\n]+", " ").trim();
		if (StringUtils.isEmpty(ckanurl) || StringUtils.isEmpty(solrQuery)) {
			return resourcesList;
		}

		try {
			JSONObject request = new JSONObject();
			request.put("q", solrQuery);
			request.put("include_private", true);
			request.put("rows", rows > 0 ? rows : 1000);

			StringBuilder sb = new StringBuilder();
			int st = sendHttpRequest(ckanurl + "/package_search", apiKey, request, sb);
			if (st != HttpURLConnection.HTTP_OK) {
				return resourcesList;
			}

			JSONObject response = new JSONObject(sb.toString());
			if (!response.optBoolean("success")) {
				return resourcesList;
			}

			JSONArray results = response.getJSONObject("result").optJSONArray("results");
			if (results == null) {
				return resourcesList;
			}

			for (int i = 0; i < results.length(); i++) {
				JSONObject dataset = results.optJSONObject(i);
				if (dataset == null) {
					continue;
				}
				JSONArray datasetResources = dataset.optJSONArray("resources");
				if (datasetResources == null) {
					continue;
				}
				JSONObject metadata = results.getJSONObject(i);
				JSONArray extras = metadata.getJSONArray("extras");

				// ttid を取得
				String ttid = null;
				for (int j = 0; j < extras.length(); j++) {
					JSONObject extra = extras.getJSONObject(j);
					if ("ttid".equals(extra.optString("key"))) {
						ttid = extra.optString("value");
						break;
					}
				}
				List<JSONObject> resources = new ArrayList<>();
				for (int j = 0; j < datasetResources.length(); j++) {
					JSONObject resource = datasetResources.optJSONObject(j);
					if (resource != null) {
						// ttid がある場合は、リソースID を <ttid>:<リソースの順番> の形式に置き換える
						if (ttid != null)
							resource.put("id", ttid + ":" + j);
						resources.add(resource);
					}
				}
				if (resources.size() > 0)
					resourcesList.add(resources);
			}
			
		} catch (Exception e) {
			logger.error("CKAN resource search failed.", e);
		}

		return resourcesList;
	}

	/**
     * id を指定してリソースを取得する
     *
	 * @param ckanurl
     * @param id
	 * @return
	 */
	public static JSONObject getResource(String ckanurl, String apiKey, String id) {
        try{

        	// 最初に ttid で検索を試みる
        	JSONObject json = searchByTtid(ckanurl, apiKey, id); 
			if (json != null) {
				return json.getJSONObject("resource");
			}

			json = new JSONObject();
    		json.put("id", id);

            // CKAN API 実行
            StringBuilder sb = new StringBuilder();
            int st = sendHttpRequest(ckanurl + "/resource_show", apiKey, json, sb);
            if (st == HttpURLConnection.HTTP_OK) {
    	    	json = new JSONObject(sb.toString());
    	    	JSONObject result = json.getJSONObject("result");
    	        if (json.getBoolean("success") && result != null) {
    	        	return result;
    	        }
            }
        } catch (JSONException e) {
        	e.printStackTrace();
        }
        return null;
	}

	/**
	 * メタデータを更新する
	 *
	 * @param ckanurl
	 * @param apiKey
	 * @param json
	 * @return
	 */
	public static boolean updateRrcord(String ckanurl, String apiKey, JSONObject json) {
        try{
			StringBuilder sb = new StringBuilder();
			int st = sendHttpRequest(ckanurl + "/package_update", apiKey, json, sb);
            if (st == HttpURLConnection.HTTP_OK) {
				return true;
	        }
        } catch (Exception e) {
        	e.printStackTrace();
        }
        return false;
	}
	
	/**
	 * ttid で検索する
	 * 
	 * @param ckanurl
	 * @param apikey
	 * @param resourceId
	 * @param sb
	 * @return
	 * @throws JSONException
	 */
	private static JSONObject searchByTtid(String ckanurl, String apikey, String resourceId) throws JSONException {
		if (resourceId == null)
			return null;
		String[] resourceModified = resourceId.split(":", -1);
		if (resourceModified.length != 2)
			return null;
		JSONObject json = new JSONObject();
		json.put("q", "ttid:" + resourceModified[0]);
		json.put("include_private", true);
		json.put("sort", "metadata_modified desc");
		json.put("rows", 1);
		StringBuilder sb = new StringBuilder();
        int st = sendHttpRequest(ckanurl + "/package_search", apikey, json, sb);
        if (st != HttpURLConnection.HTTP_OK)
        	return null;
        JSONObject data = new JSONObject(sb.toString());
        if (!data.getBoolean("success"))
        	return null;
        JSONArray results = data.getJSONObject("result").getJSONArray("results");
        if (results.length() <= 0)
        	return null;

        json = new JSONObject();
        JSONObject result = results.getJSONObject(0);
        json.put("result", result);
        JSONArray resources = result.getJSONArray("resources");
        int index = Integer.parseInt(resourceModified[1]);
    	JSONObject resource = resources.getJSONObject(index);
   		json.put("resource", resource);
        return json;

	}
}
