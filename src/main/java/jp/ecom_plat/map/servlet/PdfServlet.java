/* Copyright (c) 2009 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
package jp.ecom_plat.map.servlet;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.security.NoSuchAlgorithmException;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Properties;
import java.util.ResourceBundle;

import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.json.JSONObject;

import com.lowagie.text.Document;
import com.lowagie.text.PageSize;
import com.lowagie.text.Utilities;
import com.lowagie.text.pdf.BadPdfFormatException;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfCopy;
import com.lowagie.text.pdf.PdfImportedPage;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.pdf.RandomAccessFileOrArray;

import jp.ecom_plat.map.db.MapDB;
import jp.ecom_plat.map.db.MapInfo;
import jp.ecom_plat.map.db.UserInfo;
import jp.ecom_plat.map.file.KeyFile;
import jp.ecom_plat.map.log.LogFormatter;
import jp.ecom_plat.map.osw.WMSUtils;
import jp.ecom_plat.map.pdf.PdfMapWriter;
import jp.ecom_plat.map.security.UserAuthorization;
import jp.ecom_plat.map.util.DBLang;
import jp.ecom_plat.map.util.FormUtils;
import jp.ecom_plat.map.util.LangUtils;
import lombok.Getter;
import lombok.Setter;

/**
 * Open-Xedgeで拡張しやすいように手を加えた eコミマップのPdfServlet.
 * Open-Xedgeの処理はここで実装せずに {@link SaigaiTaskPdfServlet} で実装すること！ 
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
@Getter @Setter
public class PdfServlet extends HttpServlet
{
	/** 
	 * <div lang="ja">tmpファイル名prefix 。</div>
	 * <div lang="en">Prefix of tmp filename.</div>*/
	private static final String TMP_PREFIX = "ecommap";
	/**  tmpファイル削除期限 48時間 */
	private static final long TMP_EXP = 48*3600*1000;
	
	/** 同時印刷処理数 */
	private static int PDF_MAX_REQUEST = 8;
	/** 印刷待ち秒数 */
	private static int PDF_MAX_TIMEOUT = 300;
	/** 処理中のカウント */
	private static long processingCount = 0;
	
	// Logger
	private static Logger logger = LogManager.getLogger(PdfServlet.class.getName());
	private static final long serialVersionUID = 1L;
	
	//private String alphaImageUrl;
	private String localRootUrl;
	
	private String legendServletURL;
	private String localLegendUrl;
	
	private String localWmsUrl;
	
	private String thumbServletUrl;
	
	private String nameSpace;
	
	private MapDB mapDB;
	
	BaseFont baseFont = null;
	
	/**<div lang="ja">Progressカウント用。</div> 
	 * <div lang="en">For count progress.</div>*/
	HashMap<String, int[]> progressMap = new HashMap<String, int[]>();
	
	/**<div lang="ja">TMPファイル名保存用 String[]{ファイルパス, タイトル}。</div> 
	 * <div lang="en">For count progress.</div>*/
	HashMap<String, String[]> fileNameMap = new HashMap<String, String[]>();
	
	/** セッションで動作中のPdfMapWriterのwiterIdを保持 */
	HashMap<String, String> writerIdMap = new HashMap<String, String>();
	/** セッションで動作中のPdfMapWriterのwiterIdを保持 プレビュー用 */
	HashMap<String, String> previewWriterIdMap = new HashMap<String, String>();
	
	/** キャンセルチェック キーはPdfMapWriterのwriterId */
	HashMap<String, Boolean> cancelMap = new HashMap<String, Boolean>();
	
	/** email 通知用 */
	HashMap<String, String> emailMap = new HashMap<String, String>();
	
	@Override
	public void init() throws ServletException
	{
		super.init();
		
		ResourceBundle pathBundle = ResourceBundle.getBundle("PathInfo", Locale.getDefault());
		this.localRootUrl = pathBundle.getString("LOCAL_ROOT_URL");
		this.legendServletURL = this.localRootUrl+pathBundle.getString("LEGEND_URL");
		this.localLegendUrl = pathBundle.getString("GEOSERVER_LEGEND");
		if (this.localLegendUrl.startsWith("/")) this.localLegendUrl = this.localRootUrl + this.localLegendUrl;
		
		String geoserverURL = pathBundle.getString("LOCAL_ROOT_URL");
		if (pathBundle.containsKey("GEOSERVER_URL")) geoserverURL = pathBundle.getString("GEOSERVER_URL");
		this.localWmsUrl = geoserverURL+pathBundle.getString("GEOSERVER_WMS");
		
		this.thumbServletUrl = pathBundle.getString("LOCAL_ROOT_URL")+pathBundle.getString("THUMBNAIL_URL");
		
		this.mapDB = MapDB.getMapDB();
		
		//Init Font
		ResourceBundle bundle2 = ResourceBundle.getBundle("ResourceInfo", Locale.getDefault());
		this.nameSpace = bundle2.getString("NAMESPACE");
		String fontFilePath = null;
		if (this.baseFont == null) {
			fontFilePath = getServletContext().getRealPath("/")+bundle2.getString("FONT");//bundle2.getString("FONT_LINUX");
			try {
				this.baseFont = BaseFont.createFont(fontFilePath, BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
				//this.baseFont = BaseFont.createFont("HeiseiKakuGo-W5", "UniJIS-UCS2-H",false);
			} catch (Exception e1) {
				try {
					this.baseFont = BaseFont.createFont(fontFilePath, BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
					//this.baseFont = BaseFont.createFont("HeiseiKakuGo-W5", "UniJIS-UCS2-H",false);
				} catch (Exception e2) {
					e2.printStackTrace();
				}
			}
		}
		
		ResourceBundle resourceBundle = ResourceBundle.getBundle("ResourceInfo", Locale.getDefault());
		try {
			if (resourceBundle.containsKey("PDF_MAX_REQUEST")) {
				String value = resourceBundle.getString("PDF_MAX_REQUEST");
				if (value != null) PDF_MAX_REQUEST = Integer.parseInt(value);
			}
		} catch (Exception e) {}
		try {
			if (resourceBundle.containsKey("PDF_MAX_TIMEOUT")) {
				String value = resourceBundle.getString("PDF_MAX_TIMEOUT");
				if (value != null) PDF_MAX_TIMEOUT = Integer.parseInt(value);
			}
		} catch (Exception e) {}
		
	}
	
	public void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException
	{
		//<div lang="ja">セッションIDに応じたダウンロード状況を返す</div>
		//<div lang="en">Return download status associated with session ID</div>
		String sessionId = request.getParameter("sid");
		if (sessionId == null) sessionId = request.getSession().getId();
		
		if (request.getParameter("cancel") != null) {
			DBLang lang = LangUtils.initServlet(request);
			//進行状況を削除
			synchronized (this.progressMap) {
				this.progressMap.remove(sessionId);
			}
			response.setContentType("application/json; charset=UTF-8");
			synchronized (this.writerIdMap) {
				String writerId = this.writerIdMap.get(sessionId);
				if (writerId != null) {
					this.cancelMap.put(writerId, true);
					response.getWriter().print("{error:\'"+lang.__("Canceled")+"\'}");
					return;
				}
			}
			synchronized (this.previewWriterIdMap) {
				String writerId = this.previewWriterIdMap.get(sessionId);
				if (writerId != null) {
					this.cancelMap.put(writerId, true);
					response.getWriter().print("{error:\'"+lang.__("Canceled")+"\'}");
					return;
				}
			}
			response.getWriter().print("{error:\'"+lang.__("Canceled")+"\'}");
			return;
		}
		
		//パラメータ取得
		RequestParams params = new RequestParams(request);
		
		//<div lang="ja">ファイルを再ダウンロード</div>
		//<div lang="en">Redownload file</div>
		if (request.getParameter("download") != null) {
			synchronized (this.fileNameMap) {
				String[] fileInfo = this.fileNameMap.get(sessionId);
				if (fileInfo == null) return;
				File file = new File(fileInfo[0]);
				if (!file.exists()) return;
				this.outputFile(request, response, file, fileInfo[1]);
				return;
			}
		}
		
		//通知先email変更時
		if (request.getParameter("notice") != null) {
			String email = params.get("email");
			response.setContentType("application/json; charset=UTF-8");
			if (email != null) {
				synchronized (this.emailMap) {
					this.emailMap.put(sessionId, email);
				}
				response.getWriter().print("{success:\"set email\"}");
			} else {
				//nullなら登録解除
				synchronized (this.emailMap) {
					this.emailMap.remove(sessionId);
				}
				response.getWriter().print("{success:\"remove email\"}");
			}
			return;
		}
		
		response.setContentType("text/html");
		int[] counts = null;
		synchronized (this.progressMap) {
			counts = this.progressMap.get(sessionId);
		}
		try {
			if (counts == null) response.getWriter().println("[0,0]");
			else {
				response.getWriter().println("["+counts[0]+","+counts[1]+"]");
				if (counts[0] >= counts[1]) {
					//進行状況を削除
					synchronized (this.progressMap) {
						this.progressMap.remove(sessionId);
					}
				}
			}
		} catch (Exception e) { e.printStackTrace();}
	}
	
	@Override
	public void doPost(HttpServletRequest request, HttpServletResponse response)
	{
		//パラメータ取得
		RequestParams params = new RequestParams(request);
		//プレビューとチェックの時はウェイト無し
		if (params.getBoolean("preview") || params.getBoolean("check")) {
			try {
			this._doPost(request, response, params);
			} catch (IOException e) {
				logger.error(request.getRequestURL() + LogFormatter.format(e, true));
				e.printStackTrace();
			}
			return;
		}
		String sessionId = request.getSession().getId();
		
		//[0,1]で進行状況を生成
		int[] progressCounts = new int[]{0, 1};
		synchronized (this.progressMap) {
			this.progressMap.put(sessionId, progressCounts);
		}
		
		//同時接続制限
		int waitCount = 0;
		while (processingCount >= PDF_MAX_REQUEST) {
			try {
				Thread.sleep(1000);
				logger.debug("=====Wait count="+waitCount+" Processing="+processingCount+" PDF_MAX_TIMEOUT="+PDF_MAX_TIMEOUT);
			} catch (InterruptedException e) {}
			//キャンセルされている場合はprogressMapから進行状況が削除される
			synchronized (this.progressMap) {
				int[] counts = this.progressMap.get(sessionId);
				if (counts == null) {
					return;
				}
			}			
			if (waitCount++ > PDF_MAX_TIMEOUT) {
				response.setStatus(504);//Gateway Timeout
				return;
			}
		}
		
		try {
			//処理中のカウントを増やして処理実行
			processingCount++;
			this._doPost(request, response, params);
			
		} catch (IOException e) {
			logger.error(request.getRequestURL() + LogFormatter.format(e, true));
			e.printStackTrace();
		} finally {
			processingCount = Math.max(0, processingCount-1);
		}
	}
	
	public void _doPost(HttpServletRequest request, HttpServletResponse response, RequestParams params) throws IOException
	{
		DBLang lang = LangUtils.initServlet(request);
		
		//<div lang="ja">ユーザチェック</div>
		//<div lang="en">Check user</div>
		String authId;
		UserInfo userInfo = null;
		try {
			authId = UserAuthorization.getAuthorizedId(request);
			userInfo = mapDB.getAuthIdUserInfo(authId);
		} catch (NoSuchAlgorithmException e3) { e3.printStackTrace(); }
		
		if (userInfo == null) {
			if (request.getServerName().equals("localhost")) {
				userInfo = new UserInfo("offline", lang.__("Off line user"), UserInfo.LEVEL_ADMIN);
			} else {
				userInfo = UserInfo.createGuestUser();
			}
		}
		
		//<div lang="ja">Progressとキャンセルチェック用sessionid</div>
		//<div lang="en">sessionid for Progress</div>
		String sessionId = request.getParameter("sid");
		if (sessionId == null) sessionId = request.getSession().getId();
		
		//<div lang="ja">プレビュー画像作成モード</div>
		//<div lang="en">Preview image generating mode</div>
		boolean preview = params.getBoolean("preview");
		//パラメータチェックモード
		boolean check = request.getParameter("check") != null;
		
		HashMap<String, String> idMap = preview ? this.previewWriterIdMap : this.writerIdMap;
		String writerId = null;
		if (!check) {
			writerId = idMap.get(sessionId);
			//既に動作しているPdfMapWriterがあればキャンセル
			if (writerId != null) this.cancelMap.put(writerId, true);
		}
		//<div lang="ja">地図印刷権限チェック</div>
		//<div lang="en">Check map printing permission</div>
		String markerPath = localRootUrl+request.getContextPath()+"/map/";
		
		//cid
		int cid = params.getInt("cid");
		
		//mapId
		long mapId =  params.getLong("mid");
		if (mapId == 0) {
			response.setContentType("application/json; charset=UTF-8");
			response.getWriter().print("{error:\'"+lang.__("No map ID")+"\'}");
			return;
		}
		MapInfo mapInfo = mapDB.getMapInfo(mapId);
		
		//登録情報取得用URLに時間パラメータを設定
		String contentsWmsUrl = localWmsUrl;
		
		//PdfMapWriterを特定する新規writerIDをセッションに設定
		if (!check) {
			writerId = request.getSession().getId()+"_"+System.currentTimeMillis();
			synchronized (idMap) {
				//キーが同じなら時間がずれるまで待つ
				int limit = 1000;
				while (writerId.equals(idMap.get(sessionId))) {
					writerId = request.getSession().getId()+"_"+System.currentTimeMillis();
					if (limit-- < 0) {
						response.setContentType("application/json; charset=UTF-8");
						response.getWriter().print("{error:\'"+"Can not create writerId"+"\'}");
						return;
					}
				}
				idMap.put(sessionId, writerId);
			}
		}
		//<div lang="ja">出力用クラス初期化 リクエストごとに生成</div>
		//<div lang="en">Initializatioin class for output   Generate for each request</div>
		PdfMapWriter pdfMapWriter = new PdfMapWriter(writerId, this.cancelMap, request.getSession(), cid, mapInfo, userInfo, localRootUrl, legendServletURL, localLegendUrl, contentsWmsUrl, thumbServletUrl, nameSpace, mapDB, baseFont, markerPath);
		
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
		//時間パラメータを設定
		pdfMapWriter.setTimeParams(contentsTimeParam, layerTimeParams);
		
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
		pdfMapWriter.setStyleParams(layerStyleParams);
		
		////////////////////////////////////////////////////////////////
		//	<div lang="ja">パラメータ</div>
		//<div lang="en">Parameter</div>
		////////////////////////////////////////////////////////////////
		try {
			
			//<div lang="ja">タイルサイズ取得</div>
			//<div lang="en">Get tile resize</div>
			String tileSizeOption = mapDB.getOption("TILESIZE", mapInfo.communityId);
			if (tileSizeOption != null) try { pdfMapWriter.setTileSize(Integer.parseInt(tileSizeOption)); } catch (Exception e) {e.printStackTrace();}
			
			//<div lang="ja">印刷種別</div>
			//<div lang="en">Printing type</div>
			boolean printMap = params.getBoolean("printmap", false);
			boolean printLegend = params.getBoolean("printlegend", false);
			boolean printList = params.getBoolean("printlist", false);
			pdfMapWriter.setMapOutput(
				printMap, printLegend, printList,
				params.getBoolean("printindex", false)
			);
			
			//地図のEPSG
			int epsg = params.getInt("epsg", 900913); 
			
			//<div lang="ja">カンマ区切りBBOX文字列 4326座標系 (指定が無ければ地図初期範囲)</div>
			//<div lang="en">BBOX Param. If it is not specified, use map initialize boundary</div>
			pdfMapWriter.setBbox(params.getBbox("bbox"));
			
			//地図編集キー
			String mapkey = params.get("mapkey");
			if (mapkey != null && !KeyFile.hasKeyInfo(mapkey)) mapkey = null;
			if (mapkey != null) pdfMapWriter.setMapKey(mapkey);
			
			//<div lang="ja">用紙</div>
			//<div lang="en">Paper size</div>
			pdfMapWriter.setPaperSize(params.get("pagesize", "a4"), params.getBoolean("rotate"));
			
			//長さ0の文字列なら出力しない
			setLayers(request, params, pdfMapWriter, mapInfo);
			//塗り分け表示切替パラメータ設定
			if (params.has("rule")) {
				pdfMapWriter.setRuleVisible(params.get("rule"));
			}
			
			////////////////////////////////////////////////////////////////
			//<div lang="ja">タイトル 空欄の場合は出力しない</div>
			//<div lang="en">Title</div>
			pdfMapWriter.mapTitle = params.get("maptitle", "");
			if (request.getParameter("maptitle") == null) pdfMapWriter.mapTitle = mapInfo.title;
			pdfMapWriter.titleAlign = params.getInt("titlealign", 0);
			pdfMapWriter.titleFontSize = 0;
			if (!params.getBoolean("titlefontauto")) pdfMapWriter.titleFontSize = params.getFloat("titlefontsize");
			
			////////////////////////////////////////////////////////////////
			//<div lang="ja">説明</div>
			//<div lang="en">Description</div>
			pdfMapWriter.description = params.get("description", "");
			pdfMapWriter.descAlign = params.getInt("descalign", PdfMapWriter.ALIGN_LT);
			pdfMapWriter.descFontSize = params.getFloat("descfontsize");
			if (params.getBoolean("descfontauto")) pdfMapWriter.descFontSize = 0;
			//<div lang="ja">最大表示幅のページに対するパーセント</div>
			//<div lang="en">Maximum percentage for page display</div>
			pdfMapWriter.descPageWidth = params.getFloat("descpagewidth", 50);
			
			////////////////////////////////////////////////////////////////
			//<div lang="ja">地物ポップアップ</div>
			//<div lang="en">Feature popup</div>
			pdfMapWriter.featureDescription = params.get("feature_desc");
			pdfMapWriter.featureDescAlign = params.getInt("feature_descalign", PdfMapWriter.ALIGN_LT);
			pdfMapWriter.featureDescFontSize = params.getFloat("feature_descfontsize");
			if (params.getBoolean("feature_descfontauto")) pdfMapWriter.featureDescFontSize = 0;
			//<div lang="ja">最大表示幅のページに対するパーセント</div>
			//<div lang="en">Maximum percentage for page display</div>
			pdfMapWriter.featureDescPageWidth = params.getFloat("feature_descpagewidth", 50);
			
			//<div lang="ja">マーカー</div>
			//<div lang="en">Marker</div>
			pdfMapWriter.popupMarker = params.get("popup_marker");
			pdfMapWriter.popupMarkerSize = params.getFloat("popup_marker_size");
			pdfMapWriter.featureLonLat = null;
			if (pdfMapWriter.popupMarker != null)
				pdfMapWriter.featureLonLat = new double[]{params.getDouble("feature_lon", 0), params.getDouble("feature_lat", 0)};
			pdfMapWriter.drawPopupLine = params.getBoolean("popup_line");

			////////////////////////////////
			//fit Page
			pdfMapWriter.fitToPage = params.getBoolean("fitpage", true);
			
			pdfMapWriter.innerTitle = params.getBoolean("innertitle", true);
			
			//layout type
			
			//<div lang="ja">アイコンの倍率 ((ページ解像度*pageScaleRate)/タイル画像描画解像度)*iconTextRate = 倍率;</div>
			//<div lang="en">Icon scale ((Page resolution * pageScaleRate) / Tile image drawing resolution) * iconTextRate = scale;</div>
			double defaultRate = pdfMapWriter.iconTextDefaultRate;
			if (!preview) defaultRate *= pdfMapWriter.pageScaleRate;
			pdfMapWriter.iconRate = defaultRate * params.getDouble("iconrate", 1.0);
			pdfMapWriter.lineRate = defaultRate * params.getDouble("linerate", pdfMapWriter.iconRate);
			pdfMapWriter.textRate = defaultRate * params.getDouble("textrate", pdfMapWriter.iconRate);
			//タイルの関係上ラベルは実解像度の5倍までに制限
			if (pdfMapWriter.textRate > 5) pdfMapWriter.textRate = 5;
			
			//<div lang="ja">地図分割数</div>
			//<div lang="en">Map's number of partition</div>
			pdfMapWriter.pageCols = params.getInt("cols", 1);
			pdfMapWriter.pageRows = params.getInt("rows", 1);
			
			////////////////////////////////
			//<div lang="ja">スケール</div>
			//<div lang="en">Scale</div>
			pdfMapWriter.scaleAlign = params.getInt("scalealign", PdfMapWriter.ALIGN_RB);
			pdfMapWriter.scaleAllPage = params.getBoolean("scalepages");
			
			////////////////////////////////
			//<div lang="ja">凡例</div>
			//<div lang="en">Legend</div>
			pdfMapWriter.setLegendParams(params.getBoolean("legendcolauto")?0:params.getInt("legendcols", 0),
					params.getFloat("legendrate", 1.0f),
					params.getShort("legendpos", PdfMapWriter.ALIGN_LB),
					params.getBoolean("legendposchk"),
					params.getShort("legendcontents"), 
					params.getShort("legendref"), 
					params.getShort("legendbase") 
			);
			
			////////////////////////////////
			//<div lang="ja">帳票表示</div>
			//<div lang="en">Display form</div>
			//int listType = -1;
			//try { listType = Integer.parseInt(request.getParameter("listtype")); } catch (Exception e) {}
			pdfMapWriter.listFontSize = 9;
			pdfMapWriter.listColumnWidth = 180;
			pdfMapWriter.listColumnNum = 0;
			if (!params.getBoolean("listcolauto")) {
				pdfMapWriter.listColumnNum = params.getInt("listcols");
			}
			pdfMapWriter.listFileNum = params.getInt("listfile");
			
			//<div lang="ja">地図ページマージン {marginLeft, marginRight, marginTop, marginBottom}</div>
			//<div lang="en">Map page margin {marginLeft, marginRight, marginTop, marginBottom}</div>
			boolean noFrame = params.getBoolean("noframe");
			float[] pageMargin;
			if (noFrame) {
				pageMargin = new float[]{0, 0, 0, 0};
			} else {
				pageMargin = new float[]{
					Utilities.millimetersToPoints(params.getFloat("mapml", 5)),
					Utilities.millimetersToPoints(params.getFloat("mapmr", 5)),
					Utilities.millimetersToPoints(params.getFloat("mapmt", 5)),
					Utilities.millimetersToPoints(params.getFloat("mapmb", 5))
				};
			}
			pdfMapWriter.pageMargin = pageMargin;
			
			//<div lang="ja">凡例を地図内に表示ならtrue</div>
			//<div lang="en">If the legend is displayed inside the map, then true</div>
			boolean legendNoFrame = params.getBoolean("legendnoframe");
			//<div lang="ja">凡例のマージン</div>
			//<div lang="en">Legend margin</div>
			if (legendNoFrame) {
				pdfMapWriter.legendMargin = new float[]{0, 0, 0, 0};
			} else {
				pdfMapWriter.legendMargin = new float[]{
					Utilities.millimetersToPoints(params.getFloat("legendml", 10)),
					Utilities.millimetersToPoints(params.getFloat("legendmr", 10)),
					Utilities.millimetersToPoints(params.getFloat("legendmt", 10)),
					Utilities.millimetersToPoints(params.getFloat("legendmb", 10))
				};
			}
			
			//<div lang="ja">地図内凡例マージン</div>
			//<div lang="en">Legend margin inside the map</div>
			pdfMapWriter.legendMapMargin = new float[]{
				Utilities.millimetersToPoints(params.getFloat("legendmapml", 5)),
				Utilities.millimetersToPoints(params.getFloat("legendmapmr", 5)),
				Utilities.millimetersToPoints(params.getFloat("legendmapmt", 5)),
				Utilities.millimetersToPoints(params.getFloat("legendmapmb", 5))
			};
			
			//<div lang="ja">地物がある場合のみ凡例表示</div>
			pdfMapWriter.legendDisplay = FormUtils.getShortParameter(request, "legenddisplay", PdfMapWriter.LEGEND_INCLUDING_ONLY);
			
			//<div lang="ja">一覧のマージン</div>
			//<div lang="en">List margin</div>
			boolean listNoFrame = params.getBoolean("listnoframe");
			if (listNoFrame) {
				pdfMapWriter.listMargin = new float[]{0, 0, 0, 0};
			} else {
				pdfMapWriter.listMargin = new float[]{
					Utilities.millimetersToPoints(params.getFloat("listml", 15)),
					Utilities.millimetersToPoints(params.getFloat("listmr", 15)),
					Utilities.millimetersToPoints(params.getFloat("listmt", 15)),
					Utilities.millimetersToPoints(params.getFloat("listmb", 15))
				};
			}
			//<div lang="ja">地図のマージン （初期値はpageMarginと同じだが、タイトルの地図外表示、ページに合わせない時の縦横比で余白ができる場合はあとで変更する）</div>
			//<div lang="en">Map margin (Initialized value is the same to pageMargin, but the title is displayed outside the map, if the page is not suitable, the vertical and horizontal margin may be adjusted later)</div>
			pdfMapWriter.mapOuterMargin = new float[]{ pageMargin[0], pageMargin[1], pageMargin[2], pageMargin[3] };
			
			//<div lang="ja">ヘッダ</div>
			//<div lang="en">Header</div>
			pdfMapWriter.headerLeftType = params.get("header_l", ""); if ("null".equals(pdfMapWriter.headerLeftType)) pdfMapWriter.headerLeftType = "";
			pdfMapWriter.headerCenterType = params.get("header_c", ""); if ("null".equals(pdfMapWriter.headerCenterType)) pdfMapWriter.headerCenterType = "";
			pdfMapWriter.headerRightType = params.get("header_r", ""); if ("null".equals(pdfMapWriter.headerRightType)) pdfMapWriter.headerRightType = "";
			pdfMapWriter.headerLeftText = params.get("header_l_text", "");
			pdfMapWriter.headerCenterText = params.get("header_c_text", "");
			pdfMapWriter.headerRightText = params.get("header_r_text", "");
			
			//<div lang="ja">
			//フッタ
			//ページ番号</div>
			//<div lang="en">
			//Footer
			//Page number
			//</div>
			pdfMapWriter.footerPage = params.getBoolean("fpage");
			pdfMapWriter.footerMapPage = params.getBoolean("fmappage");
			
			//<div lang="ja">プレビュー作成パラメータ</div>
			//<div lang="en">Parameter for preview</div>
			pdfMapWriter.prevRow = 0;
			pdfMapWriter.prevCol = 0;
			if (preview) {
				pdfMapWriter.prevRow = params.getInt("prev_row");
				pdfMapWriter.prevCol = params.getInt("prev_col");
			}
			
			//<div lang="ja">インデックス表示</div>
			//<div lang="en">Display index</div>
			pdfMapWriter.indexEnabled = params.getBoolean("index_enabled");
			pdfMapWriter.indexTypeH = params.getShort("index_h", PdfMapWriter.INDEX_NONE);
			pdfMapWriter.indexTypeV = params.getShort("index_v", PdfMapWriter.INDEX_NONE);
			pdfMapWriter.indexCols = params.getShort("index_cols", (short)1);
			pdfMapWriter.indexRows = params.getShort("index_rows", (short)1);
			pdfMapWriter.indexSize = Utilities.millimetersToPoints(params.getFloat("index_size", 5));
			pdfMapWriter.indexMargin = new float[4];
			try {
				pdfMapWriter.indexMargin[0] = Utilities.millimetersToPoints(params.getFloat("indexml", pdfMapWriter.pageMargin[0]));
				pdfMapWriter.indexMargin[1] = Utilities.millimetersToPoints(params.getFloat("indexmr", pdfMapWriter.pageMargin[1]));
				pdfMapWriter.indexMargin[2] = Utilities.millimetersToPoints(params.getFloat("indexmt", pdfMapWriter.pageMargin[2]));
				pdfMapWriter.indexMargin[3] = Utilities.millimetersToPoints(params.getFloat("indexmb", pdfMapWriter.pageMargin[3]));
			} catch (Exception e) {e.printStackTrace();}
			
			////////////////////////////////////////////////////////////////
			//シート結合 append sheet pdf
			//シートのファイルパスはセッションから取得する
			File preSheetFile = null;
			File sufSheetFile = null;
			if (params.getBoolean("pre_sheet")) {
				preSheetFile = (File)request.getSession().getAttribute("pdf_pre_sheet");
				if (preSheetFile != null && !preSheetFile.isFile()) preSheetFile =  null;
			}
			if (params.getBoolean("suf_sheet")) {
				sufSheetFile = (File)request.getSession().getAttribute("pdf_suf_sheet");
				if (sufSheetFile != null && !sufSheetFile.isFile()) sufSheetFile =  null;
			}
			
			////////////////////////////////////////////////////////////////
			// メール設定
			String email = params.get("email");
			if (email == null) this.emailMap.remove(sessionId);
			else this.emailMap.put(sessionId, email);
			
			////////////////////////////////////////////////////////////////
			// パラメータチェック Check parameter
			////////////////////////////////////////////////////////////////
			//<div lang="ja">分割表示時の全体サイズをチェック</div>
			//<div lang="en">When displaying partition, check the whole size</div>
			float maxHeight = PageSize.B0.getHeight(); 	//B0 1456
			if (userInfo.hasSuperUserCapability()) maxHeight *= 8; 	//B0 8x8 11648
			else if (userInfo.hasManagerCapability(cid)) maxHeight *= 3; 	//B0 3x3 4368
			if (printMap &&  Math.max(pdfMapWriter.pageRect.getHeight()*pdfMapWriter.pageRows, pdfMapWriter.pageRect.getWidth()*pdfMapWriter.pageCols) > maxHeight * maxHeight) {
				response.setContentType("application/json; charset=UTF-8");
				response.getWriter().print("{error:\'"+lang.__("Too much output data size")+"\'}");
				return;
			}
			
			////////////////////////////////
			//ベースレイヤの種類で印刷制限 Limit to base layer type
			/*LayerInfo baseLayerInfo = pdfMapWriter.getBaseLayerInfo();
			if (baseLayerInfo != null) {
				switch (baseLayerInfo.type) {
				case LayerInfo.TYPE_BASE_WEBTIS:
					//電子国土 (WEBTIS) A3制限
					if (printMap && PageSize.A3.getWidth()*PageSize.A3.getHeight() < pdfMapWriter.pageRect.getWidth()*pdfMapWriter.pageRect.getHeight()) {
						response.setContentType("application/json; charset=UTF-8");
						response.getWriter().print("{error:\'"+lang.__("Paper size is restricted to A3")+"\'}");
						return;
					}
					break;
				}
			}*/
			
			////////////////////////////////
			//地図なしのプレビュー Preview without map
			if (preview && !printMap) {
				response.setContentType("text/html");
				response.getWriter().print("{}");
				return;
			}
			
			//チェックなら終了 If check is true, finish
			if (check) {
				response.setContentType("text/html");
				response.getWriter().print("{success:true}");
				return;
			}
			
			////////////////////////////////////////////////////////////////
			//印刷開始
			////////////////////////////////////////////////////////////////
			
			logger.info(sessionId+":"+userInfo.userId+":Print Start\t"+FormUtils.getParametersString(request));
			
			//<div lang="ja">ProgressBarのカウント 地図表示時は地図出力タイル数計算後に設定 PDFの生成完了時に+1するので初期値は1</div>
			//<div lang="en">Count of ProgressBar   When displaying map, after calculating number of tile to display the map, default value is 1 because +1 when finish generating the setting PDF</div>
			int[] progressCounts = new int[]{0, 1};
			if (!preview) {
				if (printLegend) progressCounts[1] += 1;
				if (printList) progressCounts[1] += pdfMapWriter.getListLayerSize();
				synchronized (this.progressMap) {
					this.progressMap.put(sessionId, progressCounts);
				}
			}
			
			////////////////////////////////
			//<div lang="ja">一旦ファイルに出力</div>
			//<div lang="en">Output the file</div>
			File tmpFile = File.createTempFile(TMP_PREFIX, ".pdf");
			OutputStream out = new FileOutputStream(tmpFile);
			
			////////////////////////////////
			try {
				
				////////////////////////////////
				//<div lang="ja">文書オブジェクトを生成</div>
				//<div lang="en">Create Document object</div>
				Document doc = new Document(pdfMapWriter.pageRect);
				BufferedOutputStream bos = new BufferedOutputStream(out);
				PdfWriter pdfWriter = PdfWriter.getInstance(doc, bos);
				try {
					
					//<div lang="ja">PDFを出力</div>
					//<div lang="en">Output PDF</div>
					try {
						if (preview) {
							try {
								JSONObject prevJSON = pdfMapWriter.getPreviewInfo(doc, pdfWriter, pdfMapWriter.pageRect, epsg);
								response.setContentType("application/json; charset=UTF-8");
								response.getWriter().print(prevJSON.toString());
								if (tmpFile.exists()) tmpFile.delete();
								return;
							} catch (Exception e) {
								e.printStackTrace();
							}
						} else {
							doc.open();
							pdfMapWriter.printMapPdf(doc, pdfWriter, pdfMapWriter.pageRect, progressCounts, epsg);
						}
						
					} catch (Exception e) {
						logger.warn(userInfo.userId+LogFormatter.format(e, true));
						e.printStackTrace();
					}
				} finally {
					//<div lang="ja">PDF出力終了</div>
					//<div lang="en">Finish outputing PDF</div>
					pdfMapWriter = null;
					
					synchronized (this.cancelMap) {
						//<div lang="ja">キャンセルされている</div>
						//<div lang="en">Already cancelled</div>
						Boolean canceled = this.cancelMap.get(writerId);
						if (canceled != null && canceled.booleanValue()) {
							logger.info(sessionId+":PDF Download Canceled : writerId="+writerId);
							bos.close();
							return;
						}
						pdfWriter.flush();
					}
					try {
					doc.close();
					bos.close();
					} catch (Exception e) { e.printStackTrace(); }
				}
				
				//<div lang="ja">Tmpファイルから出力</div>
				//<div lang="en">Output from Tmp file</div>
				if (tmpFile.exists()) {
					//読めるようになるまで待つ
					if (!tmpFile.canRead()) {
						logger.warn("pdf Can not Read");
						Thread.sleep(500);
						if (!tmpFile.canRead()) {
							logger.warn("pdf Can not Read");
							Thread.sleep(500);
						}
					}
					
					//シートを結合
					try {
					if (preSheetFile != null || sufSheetFile != null) {
						File newTempFile = File.createTempFile(TMP_PREFIX, ".pdf");
						bos = new BufferedOutputStream(new FileOutputStream(newTempFile));
						try {
							PdfCopy copy = new PdfCopy(doc, bos);
							doc.open();
							if (preSheetFile != null) this.appendPdfFile(copy, preSheetFile);
							this.appendPdfFile(copy, tmpFile);
							if (sufSheetFile != null) this.appendPdfFile(copy, sufSheetFile);
							doc.close();
							//入れ替え
							tmpFile.delete();
							tmpFile = newTempFile;
						} finally {
							bos.close();
						}
					}
					} catch (Exception e) {
						logger.warn(LogFormatter.format(e, true));
					}
					
					progressCounts[0]++;
					
					this.fileNameMap.put(sessionId, new String[]{tmpFile.getPath(), mapInfo.title});
					
					//メール送信
					email = this.emailMap.get(sessionId);
					if (email != null) {
						try {
							this.sendEmail(lang, request, sessionId, cid, mapInfo, tmpFile, email);
						} catch (Exception e) {
							logger.error(email + LogFormatter.format(e, true));
							e.printStackTrace();
						}
					}
					
					//<div lang="ja">出力</div>
					//<div lang="en">Output</div>
					this.outputFile(request, response, tmpFile, mapInfo.title);
					
					////////////////////////////////
					//<div lang="ja">利用Log</div>
					//<div lang="en">Write log</div>
					logger.info(sessionId+":"+userInfo.userId+":Printed\t"+FormUtils.getParametersString(request));
					
				}
			} finally {
				if (writerId != null) {
					//キャンセルチェック用のIDとフラグを削除
					synchronized(idMap) {
						if (writerId.equals(idMap.get(sessionId))) idMap.remove(sessionId);
					}
					this.cancelMap.remove(writerId);
				}
				if (!preview && !check) {
					// geoserver/bin/startup.shのGC_OPTでGCは要調整
					System.gc();
					//Delete Old tempFile
					this.removeTempFiles();
				}
			}
		} catch (Exception e) {
			//ServletUtil.printError(response, 500, "PDF Error");
			logger.error(request.getRequestURL() + LogFormatter.format(e, true));
			e.printStackTrace();
			return;
		}
	}
	
	//ダウンロード用のURLを生成してメール送信
	private void sendEmail(DBLang lang, HttpServletRequest request, String sessionId, int cid, MapInfo mapInfo, File tmpFile, String email) throws Exception
	{
		//ダウンロード用のキーを生成してTempファイル情報をキーに設定
		String emailKey = null;
		while (emailKey == null) {
			emailKey = UserAuthorization.createLayerAuthorizedKey(sessionId+System.currentTimeMillis());
			if (this.fileNameMap.containsKey(emailKey)) emailKey = null;
			else this.fileNameMap.put(emailKey, new String[]{tmpFile.getPath(), mapInfo.title});
		}
		
		String url = ServletUtil.getServerRootURL(request)+request.getContextPath()+"/map/pdfload?download=1&sid="+emailKey;
		
		//送信元
		String from = mapDB.getOption("MAIL_FROM", cid);
		if (from == null) from = mapDB.getOption("MAIL_FROM");
		if (from == null) from = "info@ecom-plat.jp";
		//件名
		String subject = lang.__("e-Community map PDF download")+" : "+mapInfo.title;
		//ダウンロード期限
		String expDateTime =  FormUtils.getDateTimeFormat().format(new Date(tmpFile.lastModified()+TMP_EXP));
		//本文
		String message = lang.__("We inform you that PDF was ready.")+"\n"+lang.__("You can download PDF file from following link.")+"\n\n"
			+lang.__("Map title")+" : \n  "+mapInfo.title+"\n"
			+lang.__("PDF downroad URL")+" : \n  "+URLDecoder.decode(url, "UTF-8")+"\n"
			+lang.__("Download expiry")+" : \n  "+expDateTime;
		
		//SMTPサーバーの指定
		Properties props = System.getProperties();
		props.put("mail.smtp.host", "localhost");
		MimeMessage msg = new MimeMessage(Session.getDefaultInstance(props, null));
		
		//宛先
		msg.addRecipients(MimeMessage.RecipientType.TO, InternetAddress.parse(email, false));
		
		//送信元
		msg.setFrom(new InternetAddress(from));
		msg.setSentDate(new Date());
		
		msg.setSubject(subject,"ISO-2022-JP");
		msg.setText(message,"ISO-2022-JP");
		Transport.send(msg);
		
		logger.info("PDF email : "+email);
		logger.info("PDF url : "+url);
	}
	
	/** <div lang="ja">
	 * 48時間以上前のtmpファイルを削除 。
	 * </div>
	 * 
	 * <div lang="en">
	 * If the tmp file is older than 48 hour or more, delete it.
	 * </div>  
	 * */
	private void removeTempFiles() throws IOException
	{
		File tmpFile = File.createTempFile(TMP_PREFIX, "");
		File tmpPath = tmpFile.getParentFile();
		tmpFile.delete();
		
		File[] files = tmpPath.listFiles();
		if (files != null) {
			long now = System.currentTimeMillis();
			for (File file : files) {
				if (file.getName().startsWith(TMP_PREFIX)) {
					if (now - file.lastModified() > TMP_EXP) {
						file.delete();
					}
				}
			}
		}
	}
	
	/** <div lang="ja">
	 * tmpファイルからPDFを出力 。
	 * </div>
	 * 
	 * <div lang="en">
	 * Output PDF from tmp file.
	 * </div>  
	 * */
	private void outputFile(HttpServletRequest request, HttpServletResponse response, File file, String title) throws IOException
	{
		//<div lang="ja">出力設定</div>
		//<div lang="en">Set output</div>
		response.setContentType("application/pdf");
		//response.setContentType("application/octet-stream");
		String fileName = title.replaceAll(" |#|\\?|\\/|\\\"|\\\\'", "");
		//WindowsのFirefox
		if (request.getHeader("User-Agent").indexOf("Firefox") > -1 && request.getHeader("User-Agent").indexOf("Windows") > -1) {
			fileName = new String((fileName+".pdf").getBytes("Shift-JIS"), "iso-8859-1");
		} else {
			//fileName =  MimeUtility.encodeWord(fileName+".pdf", "ISO-2022-JP", "B");
			fileName = URLEncoder.encode(fileName+".pdf", "UTF-8");
		}
		response.setHeader("Content-Disposition", "attachment; filename=" + fileName);
		
		response.setContentLength((int)file.length());
		int length;
		BufferedOutputStream bos = new BufferedOutputStream(response.getOutputStream());
		BufferedInputStream bis = new BufferedInputStream(new FileInputStream(file));
		
		byte[] b = new byte[1024];
		while ((length = bis.read(b)) != -1) {
			bos.write(b, 0, length);
		}
		bis.close();
		bos.flush();
		bos.close();
	}
	
	/** pdfファイルを結合
	 * コピー用ストリームでdocをopenしてからファイルの追加のみ行う。
	 * pdfWriterでの出力は別ファイルに出力後に結合
	 * @throws IOException 
	 * @throws BadPdfFormatException */
	private void appendPdfFile(PdfCopy copy, File appendFile) throws IOException, BadPdfFormatException
	{
		RandomAccessFileOrArray raf = new RandomAccessFileOrArray(appendFile.getAbsolutePath());
		try {
			PdfReader reader = new PdfReader(raf, null);
			reader.consolidateNamedDestinations();
			int numberOfPages = reader.getNumberOfPages();
			for (int i=1; i<=numberOfPages; i++) {
				PdfImportedPage page = copy.getImportedPage(reader, i);
				copy.addPage(page);
			}
			reader.close();
		} finally {
			raf.close();
		}
	}

	protected void setLayers(HttpServletRequest request, RequestParams params, PdfMapWriter pdfMapWriter, MapInfo mapInfo) throws Exception {
		pdfMapWriter.setLayes(getServletContext(), request.getParameter("baselayer"), request.getParameter("overlaylayers"),
				request.getParameter("reflayers"), request.getParameter("kmllayers"),
				request.getParameter("contentslayers"), request.getParameterValues("listlayers[]"),
				params.getBoolean("memovisible", true),
				params.getInt("mgrsprecision", -1),
				params.getInt("mgrsdisplaytype", -1),
				request.getCookies()
		);
	}
}
