package jp.ecom_plat.map.servlet;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.security.NoSuchAlgorithmException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.Map;
import java.util.Vector;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.apache.commons.lang3.RandomStringUtils;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.geotools.api.referencing.crs.CRSAuthorityFactory;
import org.geotools.geometry.jts.JTS;
import org.geotools.referencing.CRS;
import org.json.JSONObject;
import org.postgresql.PGStatement;

import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.Point;

import jp.ecom_plat.map.db.AttrInfo;
import jp.ecom_plat.map.db.AuthInfo;
import jp.ecom_plat.map.db.FeatureDB;
import jp.ecom_plat.map.db.FeatureResult;
import jp.ecom_plat.map.db.FeatureResult.AttrResult;
import jp.ecom_plat.map.osw.WMSUtils;
import jp.ecom_plat.map.db.FeatureResultList;
import jp.ecom_plat.map.db.LayerInfo;
import jp.ecom_plat.map.db.LayerInfo.TimeSeriesType;
import jp.ecom_plat.map.log.LogFormatter;
import jp.ecom_plat.map.db.MapDB;
import jp.ecom_plat.map.db.UserInfo;
import jp.ecom_plat.map.security.UserAuthorization;
import jp.ecom_plat.map.util.DBLang;
import jp.ecom_plat.map.util.FormUtils;
import jp.ecom_plat.map.util.GeometryUtils;
import jp.ecom_plat.map.util.LangUtils;


/**
 * 帳票出力用Servlet
 *
 */
public class ReportServlet extends HttpServlet
{
	private static final long serialVersionUID = 1L;

	// Logger
	private static Logger logger = LogManager.getLogger(ReportServlet.class.getName());
	
	//単票の場合の最大出力数　(Excelの列の上限：256まで)
	private int maxSizeForSingle = 100;
	//一覧の場合の最大出力数　(Excelの行の上限：65,536まで)
	private int maxSizeForList = 65536;
	
	//キー(システムで一意)とスレッドのハッシュ
	//private static Hashtable<String, HSSFWriterThread> threadMap = new Hashtable<String, HSSFWriterThread>();
	
	
	@Override
	public void init() throws ServletException
	{
		super.init();
		
		try{
			String tmp = MapDB.getMapDB().getOption("MAXSIZE_FOR_SINGLE");
			if(tmp != null) maxSizeForSingle = Integer.parseInt(tmp.trim());
		}catch(Exception ex){
			logger.error(ex);
		}
		try{
			String tmp = MapDB.getMapDB().getOption("MAXSIZE_FOR_LIST");
			if(tmp != null) maxSizeForList = Integer.parseInt(tmp.trim());
		}catch(Exception ex){
			logger.error(ex);
		}
	}
	
	public void doGet(HttpServletRequest request, HttpServletResponse response)
	{
		doService(request,response);
	}
	
	public void doPost(HttpServletRequest request, HttpServletResponse response)
	{
		doService(request,response);
	}
	
	/**
	 * 帳票出力（帳票ファイルのダウンロード）
	 * @throws Exception 
	 */
	public void doService(HttpServletRequest request, HttpServletResponse response)
	{
		RequestParams params = new RequestParams(request);
		
		//////////////////////////////////////////////////////////////////////////////////////////
		//sync ... 同期／非同期設定
		//    true  : 従来動作(ファイル生成〜ダウンロードまで待つ)
		//    false : 非同期でファイル生成を行い、キー文字列を返す。check=trueでprogress:100のときダウンロード可。
		//////////////////////////////////////////////////////////////////////////////////////////
		boolean sync = params.getBoolean("sync",true);
		
		//////////////////////////////////////////////////////////////////////////////////////////
		//check ... 非同期選択時の進捗チェック
		//////////////////////////////////////////////////////////////////////////////////////////
		/*boolean check = params.getBoolean("check");
		//進捗チェック
		if(check){
			String key = params.get("key");
			HSSFWriterThread thread = threadMap.get(key);
			if(thread==null){
				printProgress(request,response,key,-1);
			}
			else{
				printProgress(request,response,key,thread.getProgress());
			}
			return;
		}*/
		
		//////////////////////////////////////////////////////////////////////////////////////////
		//download ... 非同期選択時のダウンロード要求
		//////////////////////////////////////////////////////////////////////////////////////////
		/*boolean download = params.getBoolean("download",false);
		if(download){
			downloadExcel(request, response, null);
			return;
		}*/
		
		//////////////////////////////////////////////////////////////////////////////////////////
		//cancel ... 非同期選択時のキャンセル要求
		//////////////////////////////////////////////////////////////////////////////////////////
		/*boolean cancel = params.getBoolean("cancel",false);
		if(cancel){
			cancelDownloadExcel(request, response);
			return;
		}*/
		
		//ユーザ情報
		UserInfo userInfo = null;
		try {
			userInfo = MapDB.getMapDB().getAuthIdUserInfo(UserAuthorization.getAuthorizedId(request));
			if(userInfo == null) userInfo = UserInfo.createGuestUser();
		}
		catch (NoSuchAlgorithmException ex) {
			ex.printStackTrace();
			logger.error(ex);
		}
		
		//サイトID
		int communityId = 1;
		try {
			HttpSession session = request.getSession();
			if (request.getParameter("cid") == null) {
				if (session.getAttribute("communityid") != null)
					communityId = Integer.parseInt(session.getAttribute("communityid").toString());
			}
			else {
				communityId = params.getInt("cid");
			}
		} catch (Exception e) { e.printStackTrace(); }

		//レイヤID
		String layerId = params.get("layerid");
		LayerInfo layerInfo = MapDB.getMapDB().getLayerInfo(layerId);
		try{
			if (layerInfo == null) {
				ServletUtil.printError(response, 500, "No layer : "+jp.ecom_plat.map.util.StringUtils.escapeHTML(layerId));
				return;
			}
			if (!AuthInfo.authLayerView(userInfo, communityId, layerInfo, true)) {
				ServletUtil.printError(response, 401, "No layer visible capability : "+layerInfo.layerId);
				return;
			}
		}
		catch(Exception ex){
			logger.error(request.getRequestURL() + LogFormatter.format(ex, true));
			ex.printStackTrace();
		}
		
		//帳票スタイルIDが指定されている場合、帳票スタイル取得
		/*ReportStyleInfo reportStyleInfo = null;
		String styleIdStr = params.get("styleid");
		//logger.debug("styleId:"+styleIdStr);
		if(styleIdStr != null){
			try{
				long styleId = Long.parseLong(styleIdStr);
				reportStyleInfo = ReportStyleInfo.getReportStyleInfo(userInfo, layerId, styleId);
			}catch(Exception ex){
				logger.error(request.getRequestURL() + LogFormatter.format(ex, true));
			}
		}*/
		
		//背景地図(Excel単票の場合のみ)
		String basemapLayerId = params.get("basemaplayerid");
		
		//出力ファイル形式(csv or xls)
		String docType = request.getParameter("doctype");
		String delimiter = "comma";
		String quotation = "double";
		String chcode = "sjis";
		String linefeed = "crlf";
		String epsg = "EPSG:4326";
		boolean lonlat = params.getBoolean("lonlat", true); //指定なしでも表示
		int limit = 0;
		int offset = 0;
		Date[] timeParam = null;
		
		if (params.getBoolean( "timeall")) {
			//履歴の場合は全期間
			if (layerInfo.timeSeriesType == TimeSeriesType.HISTORY)
				timeParam = new Date[]{new Date(PGStatement.DATE_NEGATIVE_INFINITY), new Date(PGStatement.DATE_POSITIVE_INFINITY)};
		} else {
			String time = params.get("time");
			if (time != null) try {
				timeParam = WMSUtils.parseWMSTimes(time);
				//時系列履歴は時点のみ
				if (layerInfo.timeSeriesType == TimeSeriesType.HISTORY && timeParam != null && timeParam.length>1) {
					timeParam = new Date[]{timeParam[0]};
				}
			} catch (Exception e) {}
		}
		if("csv".equalsIgnoreCase(docType)){
			//制限なし
			limit = 0;
			//区切り文字、引用符、改行コード、文字コード読み込み
			delimiter = params.get("delimiter", "comma");
			quotation = params.get("quotation", "double");
			chcode = params.get("chcode", "sjis");
			linefeed = params.get("linefeed", "crlf");
			int epsgCode = params.getInt("epsg", 4326);
			epsg = "EPSG:"+ Integer.toString(epsgCode);
		}
		//else{
		//	limit = (reportStyleInfo.type == ReportStyleInfo.TYPE_SINGLE) ? maxSizeForSingle : maxSizeForList;
		//}
		
		//ID（選択行の場合のみ）
		String gids = request.getParameter("gid");
		
		//フィーチャ取得
		FeatureResultList featureResultList = null;
		try {
			Vector<LayerInfo> vecLayerInfo = new Vector<LayerInfo>();
			vecLayerInfo.add(layerInfo);
			
			boolean hasGeomType = (layerInfo.getGeometryType() != null);
			int geomType = FeatureDB.GEOM_TYPE_GEOM;
			if(!hasGeomType) geomType = -1;
			
			if(gids != null && gids.trim().length() > 0){
				featureResultList = new FeatureResultList(limit,0);
				String[] gidArray = gids.split(",");
				FeatureResult fr = null;
				for(String gid : gidArray){
					long featureId = Long.parseLong(gid);
					fr = FeatureDB.getFeatureContent(layerInfo, featureId, false, geomType, null, timeParam);
					if(fr != null) featureResultList.addResult(fr);
				}
			}
			else{
				featureResultList = FeatureDB.searchFeatureBbox(null, 0, vecLayerInfo, null, null, null, limit, offset, false, geomType, "gid", false, null, false, timeParam);
			}
		}
		catch (Exception ex) {
			ex.printStackTrace();
		}
		
		//一時ファイルに帳票出力
		try {
		File tempfile = File.createTempFile("report_", docType);
		//システム終了時に削除
		tempfile.deleteOnExit();
		
		//CSV or タブ
		if("csv".equalsIgnoreCase(docType)){
			createReportAsCSV( request, tempfile, featureResultList, delimiter, quotation, chcode, linefeed, epsg, lonlat);
			//CSVの場合は同期のみ
			if (delimiter.equalsIgnoreCase("tab")){
				downloadTabText(request,response,layerId,tempfile, timeParam);
			}
			else{
				downloadCSV(request,response,layerId,tempfile, timeParam);
			}
		}
		// Excel
		/*else{
			String key = createReportAsExcel( request, tempfile,  featureResultList, reportStyleInfo, communityId, basemapLayerId, sync);
			if(sync){
				//ファイル生成〜ダウンロードまで待つ(同期)
				downloadExcel(request,response, timeParam);
			}
			else{
				//処理開始のみですぐに応答を返す(非同期)
				printProgress(request,response,key,0);
			}
		}*/
		
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	/**
	 * （非同期のみ）進捗問い合わせ&ファイルダウンロード用アクセスキーの生成
	 * @return
	 */
	/*private String createAccessKey()
	{
		String key = RandomStringUtils.randomAlphanumeric(10);
		while(threadMap.get(key)!=null) key = RandomStringUtils.randomAlphanumeric(10);
		return key;
	}*/
	
	/**
	 * (非同期のみ）ファイル生成の進捗状況をJSON形式で返す
	 * 
	 * @param request
	 * @param response
	 * @param progress
	 */
	private void printProgress(HttpServletRequest request, HttpServletResponse response, String key, int progress)
	{
		try{
			response.setContentType("application/json; charset=UTF-8");
	        PrintWriter writer = response.getWriter();
	        JSONObject result = new JSONObject();
			result.put("key",key);
			result.put("progress",progress);
	        writer.println(result.toString());
	        writer.flush();
		}
		catch(Exception ex){
			logger.error(request.getRequestURL() + LogFormatter.format(ex, true));
		}
	}
	
	private void downloadFile(HttpServletRequest request, HttpServletResponse response, File file, String downloadFilename, Date[] timeParam, String ext)
	{
		String fileName = downloadFilename;
		if (timeParam != null) {
			SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd_HHmmss");
			if (timeParam.length > 0) fileName += "-"+dateFormat.format(timeParam[0]);
			if (timeParam.length > 1) fileName += "-"+dateFormat.format(timeParam[1]);
		}
		if (ext != null) fileName += "."+ext;
		
		response.setHeader("Content-Disposition", "attachment; filename=\""+ fileName +"\"");
		
		FileInputStream fis = null;
		OutputStream os = null;
		try {
			fis = new FileInputStream(file);
			os = response.getOutputStream();
			int len = 0;  
	        byte[] buffer = new byte[1024];
	        while ((len = fis.read(buffer)) >= 0) {  
	            os.write(buffer,0, len);  
	        }
	        os.flush();
	        fis.close();
		}
		catch (FileNotFoundException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
		finally{
			try {
				os.close();
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}
	
	private void downloadCSV(HttpServletRequest request, HttpServletResponse response, String layerId, File tempfile, Date[] timeParam)
	{
		response.setContentType("text/comma-separated-values");
		downloadFile(request, response, tempfile, layerId, timeParam, "csv");
	}
	
	private void downloadTabText(HttpServletRequest request, HttpServletResponse response, String layerId, File tempfile, Date[] timeParam)
	{
		response.setContentType("text/plain");
		downloadFile(request, response, tempfile, layerId, timeParam, "txt");
	}
	
	/*private boolean downloadExcel(HttpServletRequest request, HttpServletResponse response, Date[] timeParam)
	{
		String key = FormUtils.getStringParameter(request,"key");
		if(key == null) return false;
		HSSFWriterThread thread = threadMap.remove(key);
		if(thread == null) return false;
		File tempfile = thread.getTemporaryFile();
		if(tempfile == null) return false;
		
		LayerInfo layerInfo = thread.getHSSFWriter().getLayerInfo();
		
		response.setContentType("application/vnd.ms-excel");
		downloadFile(request, response, tempfile, layerInfo.layerId, timeParam, ".xls");
		thread = null;
		return true;
	}*/
	
	//Excelファイル生成処理をキャンセル
	/*private boolean cancelDownloadExcel(HttpServletRequest request, HttpServletResponse response)
	{
		String key = FormUtils.getStringParameter(request,"key");
		if(key == null) return false;
		HSSFWriterThread thread = threadMap.remove(key);
		thread.cancel();
		try{
			response.setContentType("application/json; charset=UTF-8");
	        PrintWriter writer = response.getWriter();
	        JSONObject result = new JSONObject();
			result.put("key",key);
			result.put("cancel",true);
	        writer.println(result.toString());
	        writer.flush();
		}
		catch(Exception ex){
			logger.error(request.getRequestURL() + LogFormatter.format(ex, true));
		}
		thread = null;
		return true;
	}*/
	
	//帳票ファイルをCSV形式で作成
	private void createReportAsCSV(HttpServletRequest request, File outfile, FeatureResultList featureResultList, String delimiter, String quotation, String chcode, String linefeed, String epsg, boolean lonlat)
	{
		DBLang lang = LangUtils.initServlet(request);
		
		String encoding = "MS932";
		if (chcode.equalsIgnoreCase("utf")){
			encoding = "UTF-8";
		}
		//final String CRLF = System.getProperty("line.separator");
		final String CRLF = "\r\n";
		final String CR = "\r";
		final String LF = "\n";
		String lineFeed = CRLF;
		if (linefeed.equalsIgnoreCase("crlf")){
			lineFeed = CRLF;
		} else if (linefeed.equalsIgnoreCase("cr")){
			lineFeed = CR;
		} else {
			lineFeed = LF;
		}
		final boolean hasTitleRow = true;
		String DQ = "\"";
		String DQDQ = "\"\"";
		if (quotation.equalsIgnoreCase("single")){
			DQ = "'";
			DQDQ = "''";
		} else if (quotation.equalsIgnoreCase("double")){
			DQ = "\"";
			DQDQ = "\"\"";
		} else {
			DQ = "";
			DQDQ = "";
		}
		String DELIM = ",";
		if (delimiter.equalsIgnoreCase("tab")){
			DELIM = "\t";
		}
		
		String layerId = request.getParameter("layerId");
		LayerInfo layerInfo = MapDB.getMapDB().getLayerInfo(layerId);
		boolean hasGeomType = (layerInfo.getGeometryType() != null);
		
		OutputStreamWriter writer = null;
		try {
			FileOutputStream fos = new FileOutputStream(outfile);
			//UTF-8の場合はBOMあり
			if("utf".equals(chcode) && delimiter.equalsIgnoreCase("comma")){
				fos.write(0xef);
				fos.write(0xbb);
				fos.write(0xbf);
				fos.flush();
			}
			writer = new OutputStreamWriter(fos, encoding);
			
			//タイトル行
			if(hasTitleRow){
				StringBuffer title = new StringBuffer();
				//主キー
				title.append(DQ).append(lang.__("Primary Key")).append(DQ);
				//UUID
				if (layerInfo.uuidEnabled) {
					title.append(DELIM).append(DQ).append("UUID").append(DQ);
				}
				
				//位置情報(WKT)
				if(hasGeomType){
					title.append(DELIM).append(DQ).append(lang.__("Shape")).append("(WKT)").append(DQ);
					//経度緯度
					if (lonlat) {
						title.append(DELIM).append(DQ).append("LON").append(DQ);
						title.append(DELIM).append(DQ).append("LAT").append(DQ);
					}
				}
				//属性
				for(AttrInfo attrInfo : layerInfo.getAttrIterable()){
					if (attrInfo.isGroup()){
						continue;
					}
					String attrName = attrInfo.name;
					//区切り文字が含まれていれば変換（" ===> ""）or (' ===> '')
					attrName = attrName.replaceAll(DQ,DQDQ);
					attrName = convert(attrName);
					title.append(DELIM).append(DQ).append( attrName ).append(DQ);
				}
				//公開状態
				if (layerInfo.getPubView() != null) {
					title.append(DELIM).append(DQ).append(lang.__("Public")).append(DQ);
				}
				//メタ情報
				title.append(DELIM).append(DQ).append(lang.__("Start Date Time")).append(DQ);
				title.append(DELIM).append(DQ).append(lang.__("End Date Time")).append(DQ);
				title.append(DELIM).append(DQ).append(lang.__("Creator")).append(DQ);
				title.append(DELIM).append(DQ).append(lang.__("Creation Date Time")).append(DQ);
				title.append(DELIM).append(DQ).append(lang.__("Modifier")).append(DQ);
				title.append(DELIM).append(DQ).append(lang.__("Modified Date Time")).append(DQ);
				
				title.append(lineFeed);
				writer.write(title.toString());
				writer.flush();
				
				// Open-Xedgeカスタマイズ用。項目説明を追加する。
				writeDescriptionRow(request, outfile, featureResultList, delimiter, quotation, chcode, linefeed, epsg, lonlat,
						lang, lineFeed, DQ, DQDQ, DELIM, layerInfo, hasGeomType, writer);
			}
			
			DateFormat dateTimeFormat = FormUtils.getDateTimeFormat();
			
			String pubTrue = lang.__("Public"); //公開
			String pubFalse = lang.__("Private"); //非公開
			
			//データ
			if(featureResultList != null){
				for(FeatureResult result : featureResultList.getResultIteratable()){
					StringBuffer record = new StringBuffer();
					
					//主キー
					record.append(DQ).append(result.featureId).append(DQ);
					
					//UUID
					if (layerInfo.uuidEnabled) {
						record.append(DELIM).append(DQ).append(result.metaInfo.uuid).append(DQ);
					}
					
					//位置情報(WKT)
					if(hasGeomType){
						String wkt = result.getWKT();
						Point centroid = null;
						try {
							//座標変換
							if(wkt != null && (epsg != null && !epsg.equals("EPSG:4326") || lonlat)){
								Geometry geom = GeometryUtils.getGeometryFromWKT(wkt);
								//経度緯度 EPSG:4326で出力
								if (lonlat) {
									centroid = geom.getCentroid();
								}
								//座標変換
								if (epsg != null && !epsg.equals("EPSG:4326")) {
									CRSAuthorityFactory csrFactory = CRS.getAuthorityFactory(true);
									geom = JTS.transform(geom, CRS.findMathTransform(csrFactory.createCoordinateReferenceSystem("EPSG:4326"), csrFactory.createCoordinateReferenceSystem("EPSG:"+epsg)));
									wkt = geom.toText();
								}
							}
						}
						catch (Exception e) {
							e.printStackTrace();
							wkt = null;
						}
						
						if(wkt == null) wkt = "";
						record.append(DELIM).append(DQ).append(wkt).append(DQ);
						if (lonlat) {
							if (centroid == null) {
								record.append(DELIM);
								record.append(DELIM);
							} else {
								record.append(DELIM).append(DQ).append(centroid.getX()).append(DQ);
								record.append(DELIM).append(DQ).append(centroid.getY()).append(DQ);
							}
						}
					}
					
					////// 属性 //////
					for(AttrInfo attrInfo : layerInfo.getAttrIterable()){
						if (attrInfo.isGroup()){
							continue;
						}
						AttrResult attr = result.getAttrResult(attrInfo.attrId);
						String val = "";
						if (attr != null) {
							val = attr.getAttrValue();
							//値内の区切り文字は二重化（" ===> ""）or (' ===> '')
							val = val.replaceAll(DQ,DQDQ);
							val = convert(val);
						}
						record.append(DELIM).append(DQ).append(val).append(DQ);
					}
					
					////// 公開状態 //////
					if (layerInfo.getPubView() != null) {
						record.append(DELIM).append(DQ).append(result.getPublic()?pubTrue:pubFalse).append(DQ);
					}
					
					////// メタ情報 //////
					
					//開始期間
					if (result.metaInfo.time_from != null){
						record.append(DELIM).append(DQ).append(dateTimeFormat.format(result.metaInfo.time_from)).append(DQ);
					}
					else{
						record.append(DELIM).append(DQ).append(DQ);
					}
					
					//終了期間
					if (result.metaInfo.time_to != null){
						record.append(DELIM).append(DQ).append(dateTimeFormat.format(result.metaInfo.time_to)).append(DQ);
					}else{
						record.append(DELIM).append(DQ).append(DQ);
					}
					
					//ユーザ名
					UserInfo resultUserInfo = null;
					if (result.metaInfo.userid > 0){
						resultUserInfo = MapDB.getMapDB().getUserInfo(result.metaInfo.userid);
					}
					if(resultUserInfo != null){
						record.append(DELIM).append(DQ).append(resultUserInfo.name).append(DQ);
					}else{
						record.append(DELIM).append(DQ).append(DQ);
					}
					//作成日時
					if (result.metaInfo.created != null){
						record.append(DELIM).append(DQ).append(dateTimeFormat.format(result.metaInfo.created)).append(DQ);
					}else{
						record.append(DELIM).append(DQ).append(DQ);
					}
					//更新ユーザ名
					UserInfo modUserInfo = null;
					if (result.metaInfo.moduserid > 0) {
						modUserInfo = MapDB.getMapDB().getUserInfo(result.metaInfo.moduserid);
					}
					if(modUserInfo != null){
						record.append(DELIM).append(DQ).append(modUserInfo.name).append(DQ);
					}else{
						record.append(DELIM).append(DQ).append(DQ);
					}
					//更新日時
					if (result.metaInfo.modified != null){
						record.append(DELIM).append(DQ).append(dateTimeFormat.format(result.metaInfo.modified)).append(DQ);
					}else{
						record.append(DELIM).append(DQ).append(DQ);
					}
					
					//ファイルURLとタイトル出力
					String serverRootUrl = ServletUtil.getServerRootURL(request);
					if (result.countFileResult() > 0) {
						for (int j=0; j<result.countFileResult(); j++) {
							FeatureResult.FileResult fileResult = result.getFileResult(j);
							record.append(DELIM).append(DQ);
							if (fileResult.url.startsWith("/")) record.append(serverRootUrl);
							record.append(fileResult.url);
							record.append(DQ).append(DELIM).append(DQ);
							record.append(fileResult.title);
							record.append(DQ);
						}
					}
					
					record.append(lineFeed);
					writer.write(record.toString());
				}
			}
		}
		catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		}
		catch (FileNotFoundException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}finally{
			try {
				if(writer != null){
					writer.flush();
					writer.close();
				}
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}
	
	/**
	 * 帳票ファイルをExcel形式で作成
	 */
	/*private String createReportAsExcel(HttpServletRequest request, File outfile, FeatureResultList featureResultList, ReportStyleInfo reportStyleInfo, int communityId, String basemapLayerId, boolean sync)
	{
		String key = createAccessKey();
		try {
			HSSFWriter writer = new HSSFWriter(reportStyleInfo, communityId);
			HSSFWriterThread thread = new HSSFWriterThread(this.getServletContext(), writer, outfile, featureResultList, basemapLayerId);
			if(sync){
				thread.run();	//同期
			}else{
				thread.start();	//非同期
			}
			threadMap.put(key, thread);
		}
		catch (Exception ex) {
			logger.error(request.getRequestURL() + LogFormatter.format(ex, true));
			ex.printStackTrace();
		}
		return key;
	}*/
	
    private static String convert(String value) throws UnsupportedEncodingException
    {
        Map<String, String> conversion = createConversionMap();
        char oldChar;
        char newChar;
        String key;
        for (Iterator<String> itr = conversion.keySet().iterator() ; itr.hasNext() ;) {
            key = itr.next();
            oldChar = toChar(key);
            newChar = toChar(conversion.get(key));
            value = value.replace(oldChar, newChar);
        }
        return value;
    }

    private static Map<String, String> createConversionMap() throws UnsupportedEncodingException
    {
    	Map<String, String> conversion = new HashMap<String, String>();

		// －（全角マイナス）
		conversion.put("U+2212", "U+FF0D");
		// ～（全角チルダ）
		conversion.put("U+301C", "U+FF5E");
		// ￠（セント）
		conversion.put("U+00A2", "U+FFE0");
		// ￡（ポンド）
		conversion.put("U+00A3", "U+FFE1");
		// ￢（ノット）
		conversion.put("U+00AC", "U+FFE2");
		// ―（全角マイナスより少し幅のある文字）
		conversion.put("U+2014", "U+2015");
		// ∥（半角パイプが2つ並んだような文字）
		conversion.put("U+2016", "U+2225");

		return conversion;
    }
	
    private static char toChar(String value) {
        return (char)Integer.parseInt(value.trim().substring("U+".length()), 16);
    }
    
    // Open-Xedgeカスタマイズ用
    public void writeDescriptionRow(HttpServletRequest request, File outfile, FeatureResultList featureResultList, String delimiter, String quotation, String chcode, String linefeed, String epsg, boolean lonlat,
			DBLang lang, String lineFeed, String DQ, String DQDQ, String DELIM,
			LayerInfo layerInfo, boolean hasGeomType, OutputStreamWriter writer) throws IOException {
    	// SaigaiTaskReportServletで実装する
    }

}
