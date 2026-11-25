package jp.ecom_plat.saigaitask.service;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.regex.Pattern;

import jakarta.annotation.Resource;
import org.json.JSONObject;
import org.seasar.framework.beans.util.BeanMap;
import org.seasar.framework.util.StringUtil;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.google.code.geocoder.Geocoder;
import com.google.code.geocoder.GeocoderRequestBuilder;
import com.google.code.geocoder.model.GeocodeResponse;
import com.google.code.geocoder.model.GeocoderRequest;
import com.google.code.geocoder.model.GeocoderResult;
import com.google.code.geocoder.model.LatLng;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.LineString;
import org.locationtech.jts.geom.MultiLineString;
import org.locationtech.jts.geom.MultiPoint;
import org.locationtech.jts.geom.MultiPolygon;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.Polygon;
import org.locationtech.jts.util.GeometricShapeFactory;

import facebook4j.internal.logging.Logger;
import gov.nasa.worldwind.geom.Angle;
import gov.nasa.worldwind.geom.LatLon;
import gov.nasa.worldwind.geom.coords.MGRSCoord;
import io.micrometer.core.instrument.util.StringUtils;
import jp.ecom_plat.map.db.AttrInfo;
import jp.ecom_plat.map.db.ExMapDB;
import jp.ecom_plat.map.db.LayerInfo;
import jp.ecom_plat.map.db.LayoutInfo;
import jp.ecom_plat.map.db.UserInfo;
import jp.ecom_plat.map.util.DBLang;
import jp.ecom_plat.map.util.LangUtils;
import jp.ecom_plat.saigaitask.config.WebMvcConfig;
import jp.ecom_plat.saigaitask.entity.db.TablecalculateInfo;
import jp.ecom_plat.saigaitask.entity.db.TablecalculatecolumnInfo;
import jp.ecom_plat.saigaitask.entity.db.TablemasterInfo;
import jp.ecom_plat.saigaitask.entity.db.TrackmapInfo;
import jp.ecom_plat.saigaitask.entity.db.TracktableInfo;
import jp.ecom_plat.saigaitask.form.page.ListForm;
import jp.ecom_plat.saigaitask.service.db.MapmasterInfoService;
import jp.ecom_plat.saigaitask.service.db.MenutableInfoService;
import jp.ecom_plat.saigaitask.service.db.TablecalculateInfoService;
import jp.ecom_plat.saigaitask.service.db.TablecalculatecolumnInfoService;
import jp.ecom_plat.saigaitask.service.db.TablelistcolumnInfoService;
import jp.ecom_plat.saigaitask.service.db.TablemasterInfoService;
import jp.ecom_plat.saigaitask.service.db.TrackmapInfoService;
import jp.ecom_plat.saigaitask.service.db.TracktableInfoService;
import jp.ecom_plat.saigaitask.service.ecommap.MapService;
import jp.ecom_plat.saigaitask.util.Config;
import jp.ecom_plat.saigaitask.util.CsvBufferedReader;
import jp.ecom_plat.saigaitask.util.SaigaiTaskDBLang;
import jp.ecom_plat.saigaitask.util.SaigaiTaskLangUtils;

/**
 * 非同期処理でCSVアップロードするサービス
 */
@Service
public class AsyncUpcsvService {
	
	Logger logger = Logger.getLogger(getClass());
	
	// 非同期処理なのでここではセッションスコープ・リクエストスコープは @Resource でDIできない
	// ※つまり、 LoginDataDto などは使えない、ということ
	
	// Dto
	//@Resource protected LoginDataDto loginDataDto;
	
	// Service
	@Resource protected MenutableInfoService menutableInfoService;
	@Resource protected TracktableInfoService tracktableInfoService;
	@Resource protected TablemasterInfoService tablemasterInfoService;
	@Resource protected TablelistcolumnInfoService tablelistcolumnInfoService;
	@Resource protected TrackmapInfoService trackmapInfoService;
	@Resource protected MapmasterInfoService mapmasterInfoService;
	@Resource protected MapService mapService;
	@Resource protected TableService tableService;
	@Resource protected TablecalculateInfoService tablecalculateInfoService;
	@Resource protected TablecalculatecolumnInfoService tablecalculatecolumnInfoService;
	@Resource protected EvalService evalService;
	@Resource protected HistoryTableService historytableService;
	
	/**
	 * ステータス管理Map
	 */
	public static Map<String, JSONObject> statusMap = new HashMap<>();
	
	/**
	 * 実行可能であればロックする
	 * @param layerInfo
	 * @return JSONステータス
	 */
	public JSONObject lock(LayerInfo layerInfo, SaigaiTaskDBLang lang) {
		String layerId = layerInfo.layerId;
		JSONObject status = statusMap.get(layerId);
		
		// すでに実行中かチェック
		boolean complete = true;
		if (status != null) {
			if (status.has("complete")) {
				try {
					complete = status.getBoolean("complete");
				} catch(Exception e) {
					logger.error("", e);
				}
			}
		}
		if (complete == false) {
			return createErrorResponse(lang.__("already running. Try again after a while."));
		}
		
		// 実行されていなければロックする
		status = createOkResponse(lang.__("Prepare to run."));
		statusMap.put(layerId, status);
		return status;
	}
	
	/**
	 * OKレスポンスの確認
	 * @param json
	 * @return OKレスポンスかどうか
	 */
	public boolean isOK(JSONObject json) {
		if (json == null) return false;
		try {
			if ("ok".equals(json.optString("result")))
				return true;
		} catch (Exception e) {
			logger.error("json error", e);
		}
		return false;
	}
	
	/**
	 * 実行可能レスポンスの生成
	 * @param ingo
	 * @return 実行可能レスポンス
	 */
	public JSONObject createOkResponse(String info) {
		JSONObject json = new JSONObject();
		try {
			json.put("result", "ok");
			json.put("info", info);
		} catch (Exception e) {
			logger.error("json error", e);
		}
		return json;
	}
	
	/**
	 * 実行中レスポンスの生成
	 * @param info
	 * @param complete
	 * @return 実行中レスポンス
	 */
	public JSONObject createProgressResponse(String info, boolean complete) {
		JSONObject json = new JSONObject();
		try {
			json.put("result", "ok");
			json.put("complete", complete);
			json.put("info", info);
		} catch (Exception e) {
			logger.error("json error", e);
		}
		return json;
	}
	
	/**
	 * 実行エラーレスポンスの作成
	 * @param info
	 * @return 実行エラーレスポンス
	 */
	public JSONObject createErrorResponse(String info) {
		JSONObject json = new JSONObject();
		try {
			json.put("result", "error");
			json.put("info", info);
		} catch (Exception e) {
			logger.error("json error", e);
		}
		return json;
	}
	
	/**
	 * CSVアップロードを別スレッドで非同期処理で実行する。
	 * 
	 * 実行スレッドは {@link WebMvcConfig#configureAsyncSupport(org.springframework.web.servlet.config.annotation.AsyncSupportConfigurer)} で
	 * 定義しているスレッドプールの mvcAsyncExecutor を利用する。
	 * また、非同期処理のため下記の点に注意する
	 * ・セッションスコープやリクエストスコープは利用できない
	 * ・DBのトランザクションはActionとは別管理となる
	 * 
	 * @param listForm
	 * @param master
	 * @param tmap
	 * @param ttbl
	 * @param layerInfo
	 * @param userInfo
	 * @param layoutInfo
	 * @param csvFileBytes
	 * @param langCode
	 * @param registername
	 * @param trackdataid
	 * @param unitName
	 * @return
	 */
	@Async(WebMvcConfig.MVC_ASYNC_EXECUTOR)
	public void upcsv(ListForm listForm,
			TablemasterInfo master, TrackmapInfo tmap,
			TracktableInfo ttbl, LayerInfo layerInfo,
			UserInfo userInfo,LayoutInfo layoutInfo,
			byte[] csvFileBytes, String langCode,
			String registername, String trackdataid,
			String loginName, DBLang ecomlang) {
		
		logger.debug("Start Async processing.");
		
		// 現在の時刻を取得
		Timestamp time = new Timestamp(System.currentTimeMillis());
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
		String nowStr = sdf.format(time);
		
		// 現在の時刻をUTC時間に変換
        SimpleDateFormat utcSdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        utcSdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        String utcNowStr = utcSdf.format(time);
		
		DecimalFormat percentFormat = new DecimalFormat("#.#");
		
		SaigaiTaskDBLang lang = SaigaiTaskLangUtils.getSiteDBLang(langCode);
		LangUtils.setCurrAdminLangCode(langCode);
		//DBLang ecomlang = LangUtils.getSiteDBLang();
		
		CsvBufferedReader br = null;
		try {
			// マップの作成
			Map<String, String> attrnameMap = new HashMap<>();	// 属性名称を属性IDに変換するためのマップ
			Map<String, Boolean> attrMarkMap = new HashMap<>();	// 読み込んだ属性名称をマークするためのマップ（属性名称の重複読み込みを防ぐため）
			for (AttrInfo attr : layerInfo.getAttrIterable()) {
				attrnameMap.put(attr.name, attr.attrId);
				attrMarkMap.put(attr.name, false);
			}
			
			if (csvFileBytes != null && StringUtil.isNotEmpty(ttbl.layerid)) {
				try {
					// ===== インポートの前準備 =====
					// 文字コードの判定
					String chcode = listForm.chcode;
					String encoding = "Windows-31J";
					if (chcode.equalsIgnoreCase("utf")){
						encoding = "UTF-8";
					}
					ByteArrayInputStream input = new ByteArrayInputStream(csvFileBytes);
					br = new CsvBufferedReader(new InputStreamReader(input, encoding));
					// 1行目の属性項目の順番を取得
					String[] cellsOfColumnName = jp.ecom_plat.saigaitask.util.StringUtil.splitLineWithComma(br.readLine());
					List<String> columnNames = new ArrayList<>();
					for (String cell : cellsOfColumnName) {
						if (cell.length() != 0) {
							columnNames.add(cell);
						}
					}
					// データ数のカウント
					long total = 0;	// データの行数
					int RownumExceptData = 1;	// データ以外の行数
					if (listForm.ignoreTworow) {	// CSVの2行目を注釈として無視する場合
						br.readLine();			// 注釈行をスキップ
						RownumExceptData = 2;	// データ以外の行数を修正
					}
					String line = null;
					while ((line = br.readLine()) != null) {
						// 空行は飛ばす
						if (StringUtil.isEmpty(line)) continue;
						total++;
					}
					input.close();
					br.close();
					
					
					
					
					
					
					
					// 各行のエラーチェック
					// UTM(MGRSグリッド)の100km四方ブロックで使われるアルファベット（※IとOは1と0と間違えやすいため欠番）
					final char[] MGRS_BLOCK_ALPHABETS = {'A','B','C','D','E','F','G','H','J','K','L','M','N','P','Q','R','S','T','U','V','W','X','Y','Z'};
					// ジオメトリタイプの判定
					String geometryType = master.geometrytype;
					boolean isPoint = geometryType.matches("^.*POINT$");			// 点レイヤかどうか
					boolean isPolygon = geometryType.matches("^.*POLYGON$");		// ポリゴンレイヤかどうか
					boolean isLineString = geometryType.matches("^.*LINESTRING$");	// 線レイヤかどうか
					boolean isError = false;	// エラーが発生したかどうかのフラグ
					String errMsg = "";
					long rowNum = 0;
					input = new ByteArrayInputStream(csvFileBytes);
					br = new CsvBufferedReader(new InputStreamReader(input, encoding));
					br.readLine();	// 項目行をスキップ
					if (listForm.ignoreTworow) {	// CSVの2行目を注釈として無視する場合
						br.readLine();	// 注釈行をスキップ
					}
					while ((line = br.readLine()) != null) {
						for (AttrInfo attr : layerInfo.getAttrIterable()) {
							attrMarkMap.put(attr.name, false);
						}
						String[] cells = jp.ecom_plat.saigaitask.util.StringUtil.splitLineWithComma(line);
						
						// 進捗状況
						rowNum++;
						String info = lang.__("Checking errors in the CSV file to be loaded.");
						JSONObject status = createProgressResponse(info, false);
						statusMap.put(layerInfo.layerId, status);
						
						// 空行は飛ばす
						if (StringUtil.isEmpty(line)) continue;
						
						String attrid = null;		// 属性名
						boolean newFlag = false;	// 新規登録かどうかのフラグ
						Long fid = null;			// フィーチャID
						double lon = 0d;			// LON
						double lat = 0d;			// LAT
						String colName = null;
						for (int i = 0; i < cells.length; i++) {
							attrid = null;
							if (i < columnNames.size()) {
								colName = columnNames.get(i);
								if (attrnameMap.containsKey(colName)) {
									if (attrMarkMap.get(colName)) {
										// 同じ項目名が複数ある場合は、エラー
										isError = true;
										errMsg = System.lineSeparator()+"【"+1+lang.__("Line:")+colName+"】 "+lang.__("This item name is duplicated!");
										break;
									}
									attrid = attrnameMap.get(colName);
									attrMarkMap.put(colName, true);
								} else {	// eコミマップのシステム属性の場合
									if (colName.equals(ecomlang.__("FeatureID"))) {
										attrid = "fid";
									} else if (colName.equals(ecomlang.__("Shape")+"(WKT)")) {
										attrid = "wkt";
									} else if (colName.equals("LON")) {
										attrid = "lon";
									} else if (colName.equals("LAT")) {
										attrid = "lat";
									} else if (colName.equals(ecomlang.__("Start Date Time"))) {
										attrid = "time_from";
									} else if (colName.equals(ecomlang.__("End Date Time"))) {
										attrid = "time_to";
									} else if (colName.equals(ecomlang.__("Creator"))) {
										attrid = "userid";
									} else if (colName.equals(ecomlang.__("Creation Date Time"))) {
										attrid = "created";
									} else if (colName.equals(ecomlang.__("Modifier"))) {
										attrid = "moduserid";
									} else if (colName.equals(ecomlang.__("Modified Date Time"))) {
										attrid = "modified";
									//} else if (colName.equals(ecomlang.__("Public"))) {
									} else if (colName.equals(ExMapDB.getPublicAttrName(lang))) {
										attrid = "_pub";
									} else {
										// CSV項目名と属性名が一致しない場合は、エラー
										isError = true;
										errMsg = System.lineSeparator()+"【"+1+lang.__("Line:")+colName+"】 "+lang.__("No attribute to the entered item name!");
										break;
									}
								}
								
								if (attrid != null) {
									String val = cells[i];
									
									// 先頭と末尾に「"」がついている場合、除去
									if (val.indexOf('"') == 0 && val.lastIndexOf('"') == val.length()-1)
										val = val.substring(1, val.length()-1);
									
									// 「フィーチャID」項目のエラーチェック
									if (attrid.equals("fid")) {
										if (StringUtil.isEmpty(val)) {	// 新規登録の場合
											newFlag = true;
										} else {	// 更新の場合
											try {
												fid = Long.parseLong(val);
											} catch (Exception e) {
												logger.error("", e);
												
												isError = true;
												errMsg += System.lineSeparator()+"【"+(rowNum+RownumExceptData)+lang.__("Line:")+colName+"】 "+lang.__("An incorrect value for the feature ID!");
											} 
										}
									}
									// 「LON」項目のエラーチェック
									if (attrid.equals("lon")) {
										if (StringUtil.isNotEmpty(val)) {
											try {
												lon = Double.parseDouble(val);
											} catch (Exception e) {
												logger.error("", e);
												
												isError = true;
												errMsg += System.lineSeparator()+"【"+(rowNum+RownumExceptData)+lang.__("Line:")+colName+"】 "+lang.__("Invalid value in LON!");
											}
										}
									}
									// 「LAT」項目のエラーチェック
									if (attrid.equals("lat")) {
										if (StringUtil.isNotEmpty(val)) {
											try {
												lat = Double.parseDouble(val);
											} catch (Exception e) {
												logger.error("", e);
												
												isError = true;
												errMsg += System.lineSeparator()+"【"+(rowNum+RownumExceptData)+lang.__("Line:")+colName+"】 "+lang.__("Invalid value in LAT!");
											}
										}
									}
									// 「UTM(MGRSグリッド)」項目のエラーチェック
									if (StringUtil.isNotEmpty(master.mgrscolumn)) {
										if (attrid.equals(master.mgrscolumn)) {
											if (StringUtil.isNotEmpty("val")) {
												if (val.matches("^[0-6][0-9][CDEFGHJKLMNPQRSTUVWX][ABCDEFGHJKLMNPQRSTUVWXYZ]{2}[0-9 ]*[0-9 ]*$")) {	// 100km平方地域コードが入力されている場合
													val = val.replace(" ", "");
													try {
														MGRSCoord.fromString(val, null);
													} catch (IllegalArgumentException e) {
														logger.error("", e);
														
														isError = true;
														errMsg += System.lineSeparator()+"【"+(rowNum+RownumExceptData)+lang.__("Line:")+colName+"】 "+lang.__("UTM form incorrect.");
													}
												} else if (val.matches("^[0-9 ]*$")) {	// 省略表記の場合、補完処理を行う
													// 省略表記のUTM(MGRSグリッド)から100kmブロックの原点(南西/左下隅)からの位置(2つの数値)を取り出す
													String block = val.replace(" ", "");
													int len = block.length();
													if (len % 2 != 0) {	// 2つの数値を合わせた桁数が偶数でなければ、UTM(MGRSグリッド)のフォーマットエラー
														isError = true;
														errMsg += System.lineSeparator()+"【"+(rowNum+RownumExceptData)+lang.__("Line:")+colName+"】 "+lang.__("UTM form incorrect.");
													}
												} else {
													isError = true;
													errMsg += System.lineSeparator()+"【"+(rowNum+RownumExceptData)+lang.__("Line:")+colName+"】 "+lang.__("UTM form incorrect.");
												}
											}
										}
									}
									// 「住所」項目（逆ジオコーディング）のエラーチェック
									if (StringUtil.isNotEmpty(master.addresscolumn)) {
										if (attrid.equals(master.addresscolumn)) {
											if (StringUtil.isEmpty(val)) {
												// ジオコーダ(GOOGLE)から住所取得
												String geocoderType = Config.getGeocoder();
												boolean isGoogleGeocoder = geocoderType != null && geocoderType.toUpperCase().equals("GOOGLE");
												if (isGoogleGeocoder) {
													try {
														Geocoder geocoder = new Geocoder();
														LatLng latlon = new LatLng();
														latlon.setLat(new BigDecimal(lat));
														latlon.setLng(new BigDecimal(lon));
														GeocoderRequest geocoderRequest = new GeocoderRequestBuilder().setLocation(latlon).setLanguage(langCode).getGeocoderRequest();
														GeocodeResponse geocoderResponse = geocoder.geocode(geocoderRequest);
														List<GeocoderResult> reslist = geocoderResponse.getResults();
														if (reslist.size() <= 0) {
															isError = true;
															errMsg += System.lineSeparator()+"【"+(rowNum+RownumExceptData)+lang.__("Line:")+lang.__("Address")+"】 "+lang.__("Reverse geocoding failed!");
														}
													} catch (Exception e) {
														logger.error("", e);
														
														isError = true;
														errMsg += System.lineSeparator()+"【"+(rowNum+RownumExceptData)+lang.__("Line:")+lang.__("Address")+"】 "+lang.__("Reverse geocoding failed!");
													}
												}
											}
										}
									}
									// 「公開」項目のエラーチェック
									if (attrid.equals("_pub")) {
										// 空欄または公開/非公開以外の場合は、エラー
										if (!(StringUtil.isEmpty(val) || val.equals(lang.__("Public")) || val.equals(lang.__("Private")))) {
											isError = true;
											errMsg += System.lineSeparator()+"【"+(rowNum+RownumExceptData)+lang.__("Line:")+colName+"】 "+lang.__("Public or private is required.");
										}
									}
									
									AttrInfo attrInfo = layerInfo.getAttrInfo(attrid);
									
									// データ型に対するエラーチェック
									if (attrInfo != null) {
										// 必須項目が空欄の場合は、エラー
										if (!attrInfo.nullable) {
											if (StringUtil.isEmpty(val)) {
												isError = true;
												errMsg += System.lineSeparator()+"【"+(rowNum+RownumExceptData)+lang.__("Line:")+attrInfo.name+"】 "+lang.__("No value in the required fields!");
											}
										}
										// 選択型の場合
										if (attrInfo.dataType == AttrInfo.DATATYPE_SELECT) {
											// 選択肢に無い場合は、エラー
											if (StringUtils.isNotEmpty(val)) {
												String[] options = jp.ecom_plat.saigaitask.util.StringUtil.splitLineWithComma(attrInfo.dataExp);
												if (!Arrays.asList(options).contains(val)) {
													isError = true;
													errMsg += System.lineSeparator()+"【"+(rowNum+RownumExceptData)+lang.__("Line:")+attrInfo.name+"】 "+lang.__("Invalid value entered!");
												}
											}
										}
										// 数値(整数)型の場合
										else if (attrInfo.dataType == AttrInfo.DATATYPE_INTEGER) {
											// 数値(整数)チェック
											if (StringUtils.isNotEmpty(val)) {
												Pattern pattern = Pattern.compile("^[0-9]+$|-[0-9]+$");
												if (!pattern.matcher(val).matches()) {
													isError = true;
													errMsg += System.lineSeparator()+"【"+(rowNum+RownumExceptData)+lang.__("Line:")+attrInfo.name+"】 "+lang.__("A non-integer value!");
												}
											}
										}
										// 数値型の場合
										else if (attrInfo.dataType == AttrInfo.DATATYPE_FLOAT) {
											// 数値チェック
											if (StringUtils.isNotEmpty(val)) {
												Pattern pattern = Pattern.compile("^([1-9]\\d*|0)(\\.\\d+)?$|^(-[1-9]\\d*|0)(\\.\\d+)?$");
												if (!pattern.matcher(val).matches()) {
													isError = true;
													errMsg += System.lineSeparator()+"【"+(rowNum+RownumExceptData)+lang.__("Line:")+attrInfo.name+"】 "+lang.__("A non-numeric value!");
												}
											}
										}
										// 日付型の場合
										else if (attrInfo.dataType == AttrInfo.DATATYPE_DATE) {
											// 書式を「yyyy/MM/dd」に補正する
											if(StringUtil.isNotEmpty(val)) {
												// CSVファイルをエクセルで編集すると、
												// 日付・時間の月日の0埋めが消えてしまうため補正する
												if(val.matches("..../.{1,2}/.{1,2}")) {
													String[] parts = val.split("/");
													String year = parts[0];
													String month = parts[1];
													if (month.length()==1) month = "0"+month;
													String day = parts[2];
													if (day.length()==1) day = "0"+day;
													val = year+"/"+month+"/"+day;
													DateFormat format = DateFormat.getDateInstance(DateFormat.SHORT);
											        format.setLenient(false);
											        try {
											            format.parse(val);
											        } catch (Exception e) {
														logger.error("", e);
														
														isError = true;
														errMsg += System.lineSeparator()+"【"+(rowNum+RownumExceptData)+lang.__("Line:")+attrInfo.name+"】 "+lang.__("Invalid date!");
											        }
												} else {
													isError = true;
													errMsg += System.lineSeparator()+"【"+(rowNum+RownumExceptData)+lang.__("Line:")+attrInfo.name+"】 "+lang.__("Date format is incorrect!")+System.lineSeparator()+lang.__("Enter in the format of \"yyyy / MM / dd\".");
												}
											}
										}
										// 日付と時刻型の場合
										else if (attrInfo.dataType == AttrInfo.DATATYPE_DATETIME) {
											// 書式を「yyyy/mm/dd HH:mm:ss」に補正する
											if (StringUtil.isNotEmpty(val)) {
												// CSVファイルをエクセルで編集すると、
												// 日付・時刻の月日の0埋めが消えてしまうため補正する
												// ssが0の場合、省略されてしまうため補正する
												if (val.matches("..../.{1,2}/.{1,2} .{1,2}:.{1,2}:?.{0,2}")) {
													String[] parts = val.split("[/ :]");
													String year = parts[0];
													String month = parts[1];
													if (month.length() == 1) month = "0"+month;
													String day = parts[2];
													if (day.length() == 1) day = "0"+day;
													String hour = parts[3];
													if (hour.length() == 1) hour = "0"+hour;
													String min = parts[4];
													if (min.length() == 1) min = "0"+min;
													String sec = "00";
													if (parts.length == 6) {	// ssが省略されていない場合
														sec = parts[5];
														if (sec.length() == 1) sec = "0"+sec;
													}
													val = year+"/"+month+"/"+day+" "+hour+":"+min+":"+sec;
													DateFormat format = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT);
											        format.setLenient(false);
											        try {
											            format.parse(val);
											        } catch (Exception e) {
														logger.error("", e);
														
														isError = true;
														errMsg += System.lineSeparator()+"【"+(rowNum+RownumExceptData)+lang.__("Line:")+attrInfo.name+"】 "+lang.__("Invalid date and time!");
											        }
												} else {
													isError = true;
													errMsg += System.lineSeparator()+"【"+(rowNum+RownumExceptData)+lang.__("Line:")+attrInfo.name+"】 "+lang.__("Date and time format is incorrect!")+System.lineSeparator()+lang.__("Enter in the format of \"yyyy / mm / dd HH: mm: ss\".");
												}
											} 
										}
										// チェックボックス型の場合
										else if (attrInfo.dataType == AttrInfo.DATATYPE_CHECKBOX) {
											// チェック値以外は、エラー
											if (StringUtils.isNotEmpty(val)) {
												String[] options = jp.ecom_plat.saigaitask.util.StringUtil.splitLineWithComma(attrInfo.dataExp);
												if (!Arrays.asList(options).contains(val)) {
													isError = true;
													errMsg += System.lineSeparator()+"【"+(rowNum+RownumExceptData)+lang.__("Line:")+attrInfo.name+"】 "+lang.__("Invalid value!");
												}
											}
										}
										// URL型の場合
										else if (attrInfo.dataType == AttrInfo.DATATYPE_URL) {
											// 「<a href="URL">リンク名</a>」のフォーマットチェック
											if (StringUtils.isNotEmpty(val)) {
												if (!val.matches("^https?://.*$")) {
													isError = true;
													errMsg += System.lineSeparator()+"【"+(rowNum+RownumExceptData)+lang.__("Line:")+attrInfo.name+"】 "+lang.__("Incorrect URL format!");
												}
											}
										}
										// 選択型(数値型)の場合
										else if (attrInfo.dataType == AttrInfo.DATATYPE_SELECT_INTEGER) {
											if (StringUtils.isNotEmpty(val)) {
												String[] options = jp.ecom_plat.saigaitask.util.StringUtil.splitLineWithComma(attrInfo.dataExp);
												if (!Arrays.asList(options).contains(val)) {
													isError = true;
													errMsg += System.lineSeparator()+"【"+(rowNum+RownumExceptData)+lang.__("Line:")+attrInfo.name+"】 "+lang.__("Invalid value entered!");
												}
											}
										}
									}
								}
							}
						}
						
						// フィーチャーIDが存在するかチェック
						if (!newFlag) {	// 更新の場合
							if (fid == null || tableService.getEcomColValue(ttbl.tablename, "gid", fid.toString()) == null) {
								// フィーチャIDが存在しない（削除された）場合は、エラー
								isError = true;
								errMsg += System.lineSeparator()+"【"+(rowNum+RownumExceptData)+lang.__("Line:")+ecomlang.__("FeatureID")+"】 "+lang.__("Feature ID you entered does not exist!");
							}
						}
					}
					
					// エラーが発生していた場合、登録中止
					if (isError) {
						JSONObject errInfo = createErrorResponse(lang.__("An error occurred." )+errMsg);
						statusMap.put(layerInfo.layerId, errInfo);
					}
					input.close();
					br.close();
					
					// ===== エラーが無ければ、インポート開始 =====
					if (!isError) {
						List<BeanMap> tempResult;	// 自動採番の管理番号を求めるために一時的に用いる一時的なリスト
						Long maxControlnumber = 0l;	// 自動採番の管理番号
						isError = false;	// エラーが発生したかどうかのフラグ
						
						// 各行のインポート
						rowNum = 0;
						input = new ByteArrayInputStream(csvFileBytes);
						br = new CsvBufferedReader(new InputStreamReader(input, encoding));
						br.readLine();	// 項目行をスキップ
						if (listForm.ignoreTworow)	// CSVの2行目を注釈として無視する場合
							br.readLine();	// 注釈行をスキップ
						while ((line = br.readLine()) != null) {
							isError = false;
							String[] cells = jp.ecom_plat.saigaitask.util.StringUtil.splitLineWithComma(line);
							
							// 進捗状況
							rowNum++;
							double ratio = rowNum * 100 / (double) total;
							String info = percentFormat.format(ratio)+"％ ["+rowNum+"/"+total+"] "+lang.__("while importing");
							JSONObject status = createProgressResponse(info, false);
							statusMap.put(layerInfo.layerId, status);
							
							// 空行は飛ばす
							if (StringUtil.isEmpty(line)) continue;
							
							String attrid = null;		// 属性名
							boolean newFlag = false;	// 新規登録かどうかのフラグ
							Long fid = null;			// フィーチャID
							String wkt = null;			// 形状(WKT）
							double lon = 0d;			// LON
							double lat = 0d;			// LAT
							String utm = null;			// UTM(MGRSグリッド)
							String address = null;		// 住所
							HashMap<String, String> attributes = new HashMap<String, String>();
							String colName = null;
							for (int i = 0; i < cells.length; i++) {
								attrid = null;
								if (i < columnNames.size()) {
									colName = columnNames.get(i);
									if (attrnameMap.containsKey(colName)) {
										attrid = attrnameMap.get(colName);
									} else {	// eコミマップのシステム属性の場合
										if (colName.equals(ecomlang.__("FeatureID"))) {
											attrid = "fid";
										} else if (colName.equals(ecomlang.__("Shape")+"(WKT)")) {
											attrid = "wkt";
										} else if (colName.equals("LON")) {
											attrid = "lon";
										} else if (colName.equals("LAT")) {
											attrid = "lat";
										} else if (colName.equals(ecomlang.__("Start Date Time"))) {
											attrid = "time_from";
										} else if (colName.equals(ecomlang.__("End Date Time"))) {
											attrid = "time_to";
										} else if (colName.equals(ecomlang.__("Creator"))) {
											attrid = "userid";
										} else if (colName.equals(ecomlang.__("Creation Date Time"))) {
											attrid = "created";
										} else if (colName.equals(ecomlang.__("Modifier"))) {
											attrid = "moduserid";
										} else if (colName.equals(ecomlang.__("Modified Date Time"))) {
											attrid = "modified";
										//} else if (colName.equals(ecomlang.__("Public"))) {
										} else if (colName.equals(ExMapDB.getPublicAttrName(lang))) {
											attrid = "_pub";
										}
									}
									
									if (attrid != null) {
										String val = cells[i];
										
										// 先頭と末尾に「"」がついている場合、除去
										if (val.indexOf('"') == 0 && val.lastIndexOf('"') == val.length()-1)
											val = val.substring(1, val.length()-1);
										
										// 「フィーチャID」項目の場合
										if (attrid.equals("fid")) {
											if (StringUtil.isEmpty(val))	// 新規登録の場合
												newFlag = true;
											else	// 更新の場合
												fid = Long.parseLong(val);
											continue;	// フィーチャーIDは、属性として登録する必要がないためスキップ
										}
										// 「LON」項目の場合
										if (attrid.equals("lon")) {
											if (StringUtil.isNotEmpty(val))
												lon = Double.parseDouble(val);
											continue;	// UTM(MGRSグリッド)から求める可能性があるため、一旦スキップ
										}
										// 「LAT」項目の場合
										if (attrid.equals("lat")) {
											if (StringUtil.isNotEmpty(val))
												lat = Double.parseDouble(val);
											continue;	// UTM(MGRSグリッド)から求める可能性があるため、一旦スキップ
										}
										// 「UTM(MGRSグリッド)」項目の場合
										if (StringUtil.isNotEmpty(master.mgrscolumn)) {
											if (attrid.equals(master.mgrscolumn)) {
												if (StringUtil.isNotEmpty("val"))
													utm = val;
												continue;	// 補完処理が必要な可能性があるため、一旦スキップ
											}
										}
										// 「形状(WKT)」項目の場合
										if (attrid.equals("wkt")) {
											if (!newFlag && StringUtil.isNotEmpty(val))	// 更新 かつ 図形を持っている場合
												wkt = val;
											continue;	// 形状(WKT)は、UTM(MGRSグリッド)やLON/LATから決めるため、一旦スキップ
										}
										// 「公開」項目の場合
										if (attrid.equals("_pub")) {
											if (StringUtil.isEmpty(val)) {
												val = null;
											} else if (val.equals(lang.__("Public"))) {
												val = "true";
											} else if (val.equals(lang.__("Private"))) {
												val = "false";
											}
										}
										
										AttrInfo attrInfo = layerInfo.getAttrInfo(attrid);
										
										if (attrInfo != null) {
											if (attrInfo.dataType == AttrInfo.DATATYPE_DATE) {
												// 書式を「yyyy/MM/dd」に補正する
												if(StringUtil.isNotEmpty(val)) {
													// CSVファイルをエクセルで編集すると、
													// 日付・時間の月日の0埋めが消えてしまうため補正する
													String[] parts = val.split("/");
													String year = parts[0];
													String month = parts[1];
													if (month.length()==1) month = "0"+month;
													String day = parts[2];
													if (day.length()==1) day = "0"+day;
													val = year+"/"+month+"/"+day;
												}
											} else if (attrInfo.dataType == AttrInfo.DATATYPE_DATETIME) {
												// 書式を「yyyy/mm/dd HH:mm:ss」に補正する
												if (StringUtil.isNotEmpty(val)) {
													// CSVファイルをエクセルで編集すると、
													// 日付・時刻の月日の0埋めが消えてしまうため補正する
													// ssが0の場合、省略されてしまうため補正する
													String[] parts = val.split("[/ :]");
													String year = parts[0];
													String month = parts[1];
													if (month.length() == 1) month = "0"+month;
													String day = parts[2];
													if (day.length() == 1) day = "0"+day;
													String hour = parts[3];
													if (hour.length() == 1) hour = "0"+hour;
													String min = parts[4];
													if (min.length() == 1) min = "0"+min;
													String sec = "00";
													if (parts.length == 6) {	// ssが省略されていない場合
														sec = parts[5];
														if (sec.length() == 1) sec = "0"+sec;
													}
													val = year+"/"+month+"/"+day+" "+hour+":"+min+":"+sec;
												} 
											}
										}
										
										// 自動/半自動入力項目
										// 「管理番号」項目の場合
										if (StringUtil.isNotEmpty(master.controlnumbercolumn)) {
											if (attrid.equals(master.controlnumbercolumn)) {
												// 自動採番（ListAction.javaのやり方に揃えた）
												tempResult = tableService.selectAll(ttbl.tablename, "", master.controlnumbercolumn);
												Long controlnumber = 0l;
												for (BeanMap map : tempResult) {
													try {
														if( StringUtil.isNotEmpty((String)map.get(master.controlnumbercolumn)) ) {
															controlnumber = Long.valueOf(map.get(master.controlnumbercolumn).toString());
															if (controlnumber > maxControlnumber)
																maxControlnumber = controlnumber;
														}
													} catch(Exception e) {
														logger.warn("controlnumbercolumn Integer parse error: "
															+ttbl.tablename+" "
															+(map.containsKey("id") ? "id="+map.containsKey("id")+" " : "")
															+(map.containsKey("gid") ? "gid="+map.containsKey("gid")+" " : "")
															+(map.containsKey("_orgid") ? "_orgid="+map.containsKey("_orgid")+" " : "")
															+master.controlnumbercolumn+" "
															+map.get(master.controlnumbercolumn));
													}
												}
												if (newFlag) {	// 新規登録の場合
													// 現在の管理番号の最大値に1を加えたものを登録
													maxControlnumber++;
													val = maxControlnumber.toString();
												} else {	// 更新の場合
													// 何もしない
												}
											}
										}
										// 「座標」項目の場合
										if (StringUtil.isNotEmpty(master.coordinatecolumn)) {
											if (attrid.equals(master.coordinatecolumn))
												continue;	// 図形の重心位置を登録するために、形状(WKT)の値が必要なので、一旦スキップ
										}
										// 「入力者項目」の場合
										if (StringUtil.isNotEmpty(master.registernamecolumn)) {
											if (attrid.equals(master.registernamecolumn))
												// CSV入力を実行したユーザーの名称を登録
												val = registername;
										}
										// 「最終更新日時」項目の場合
										if (StringUtil.isNotEmpty(master.updatecolumn)) {
											if (attrid.equals(master.updatecolumn))
												// CSV入力を実行した日時を登録
												val = nowStr;
										}
										// 「住所」項目の場合
										if (StringUtil.isNotEmpty(master.addresscolumn)) {
											if (attrid.equals(master.addresscolumn)) {
												if (StringUtil.isNotEmpty(val))	// 入力されている場合、入力値を登録
													address = val;
												continue;	// 入力が無ければ、ジオコーダ(GOOGLE)から取得するので、一旦スキップ
											}
										}
										// 「記録ID」項目の場合
										if (attrid.equals(attrnameMap.get(lang.__("Record ID")))) {
											// ログイン中の災害IDを登録
											val = trackdataid;
										}
										// 編集班項目の場合
										if (attrid.equals(attrnameMap.get(lang.__("EDITUSERATTR_NAME")))) {
											// ログイン中の班/課名を登録
											val = loginName;
										}
										// 「期間開始日時」項目の場合
										if (attrid.equals("time_from")) {
											val = utcNowStr;	// UTCの現在時刻を登録
										}
										// 「期間終了日時」項目の場合
										if (attrid.equals("time_to")) {
											val = "infinity";
										}
										
										attributes.put(attrid, jp.ecom_plat.saigaitask.util.StringUtil.ztrim(val).trim());
									}
								}
							}
							
							// 登録する図形の形状(WKT)を求める
							boolean haveWKT = StringUtil.isNotEmpty(wkt);	// 図形を持っているかどうか
							Point centroid = null;	// 図形の重心位置
							if (StringUtil.isNotEmpty(utm)) {	// UTMが指定されている場合
								if (utm.matches("^[0-6][0-9][CDEFGHJKLMNPQRSTUVWX][ABCDEFGHJKLMNPQRSTUVWXYZ]{2}[0-9 ]*[0-9 ]*$")) {	// 100km平方地域コードが入力されている場合
									utm = utm.replace(" ", "");
									MGRSCoord MGRS = MGRSCoord.fromString(utm, null);
									utm = MGRS.toString();
									lon = MGRS.getLongitude().getDegrees();
									lat = MGRS.getLatitude().getDegrees();
									// LON/LATの桁数の違いが原因で、属性値に変更があったと判定されないように桁数を固定にした
									String lonStr = String.format("%.7f", lon);
									lon = Double.parseDouble(lonStr);
									String latStr = String.format("%.7f", lat);
									lat = Double.parseDouble(latStr);
								} else if (utm.matches("^[0-9 ]*$")) {	// 省略表記の場合、補完処理を行う
									// 省略表記のUTM(MGRSグリッド)から100kmブロックの原点(南西/左下隅)からの位置(2つの数値)を取り出す
									String block = utm.replace(" ", "");
									int len = block.length();
									String blockX = block.substring(0, len/2);
									String blockY = block.substring(len/2, len);
									
									// ホーム範囲の中心点を取得
									double centerLon = (layoutInfo.mapExtent[0] + layoutInfo.mapExtent[2]) * 0.5;
									double centerLat = (layoutInfo.mapExtent[1] + layoutInfo.mapExtent[3]) * 0.5;
									
									// ホーム範囲の中心点のUTM(MGRSグリッド)を求める
									Angle centerLonAngle = Angle.fromDegreesLongitude(centerLon);
									Angle centerLatAngle = Angle.fromDegreesLatitude(centerLat);
									LatLon centerLatLon = new LatLon(centerLatAngle, centerLonAngle);
									MGRSCoord centerMGRS = MGRSCoord.fromLatLon(centerLatAngle, centerLonAngle);
									String centerMgrsStr = centerMGRS.toString();
									String centerLonZone = centerMgrsStr.substring(0, 2);	// ホーム範囲の中心点の属する経度帯
									String centerLatZone = centerMgrsStr.substring(2, 3);	// ホーム範囲の中心点の属する緯度帯
									String centerBlock = centerMgrsStr.substring(3, 5);		// ホーム範囲の中心点の属する100kmブロック
									
									// 省略された100km平方地域コードの候補として、ホーム範囲の中心点とその隣接するブロックの合計9ブロックのUTM(MGRSグリッド)を取得
									ArrayList<String> candidateMgrsStrs = new ArrayList<>();
									candidateMgrsStrs.add(centerLonZone+centerLatZone+centerBlock+" "+blockX+" "+blockY);
									for (int j = 0; j < MGRS_BLOCK_ALPHABETS.length; j++) {
										if (centerBlock.charAt(0) == MGRS_BLOCK_ALPHABETS[j]) {
											candidateMgrsStrs.add(centerLonZone+centerLatZone+MGRS_BLOCK_ALPHABETS[j-1]+centerBlock.charAt(1)+" "+blockX+" "+blockY);
											candidateMgrsStrs.add(centerLonZone+centerLatZone+MGRS_BLOCK_ALPHABETS[j+1]+centerBlock.charAt(1)+" "+blockX+" "+blockY);
											for (int k = 0; k < MGRS_BLOCK_ALPHABETS.length; k++) {
												if (centerBlock.charAt(1) == MGRS_BLOCK_ALPHABETS[k]) {
													candidateMgrsStrs.add(centerLonZone+centerLatZone+MGRS_BLOCK_ALPHABETS[j-1]+MGRS_BLOCK_ALPHABETS[k-1]+" "+blockX+" "+blockY);
													candidateMgrsStrs.add(centerLonZone+centerLatZone+MGRS_BLOCK_ALPHABETS[j-1]+MGRS_BLOCK_ALPHABETS[k+1]+" "+blockX+" "+blockY);
													candidateMgrsStrs.add(centerLonZone+centerLatZone+MGRS_BLOCK_ALPHABETS[j+1]+MGRS_BLOCK_ALPHABETS[k-1]+" "+blockX+" "+blockY);
													candidateMgrsStrs.add(centerLonZone+centerLatZone+MGRS_BLOCK_ALPHABETS[j+1]+MGRS_BLOCK_ALPHABETS[k+1]+" "+blockX+" "+blockY);
												}
											}
										}
										if (centerBlock.charAt(1) == MGRS_BLOCK_ALPHABETS[j]) {
											candidateMgrsStrs.add(centerLonZone+centerLatZone+centerBlock.charAt(0)+MGRS_BLOCK_ALPHABETS[j-1]+" "+blockX+" "+blockY);
											candidateMgrsStrs.add(centerLonZone+centerLatZone+centerBlock.charAt(0)+MGRS_BLOCK_ALPHABETS[j+1]+" "+blockX+" "+blockY);
										}
									}
									
									// ホーム範囲の中心点から各候補地への距離を求め、その中から最も近い点を採用する
									Angle minDistance = null;
									MGRSCoord nearestMGRS = null;
									for (int j = 0; j < candidateMgrsStrs.size(); j++) {
										MGRSCoord candidateMGRS = MGRSCoord.fromString(candidateMgrsStrs.get(j), null);
										Angle distance = LatLon.greatCircleDistance(centerLatLon, new LatLon(candidateMGRS.getLatitude(), candidateMGRS.getLongitude()));
										if (j == 0 || distance.compareTo(minDistance) < 0) {
											minDistance = distance;
											nearestMGRS = candidateMGRS;
										}
									}
									utm = nearestMGRS.toString();
									lon = nearestMGRS.getLongitude().getDegrees();
									lat = nearestMGRS.getLatitude().getDegrees();
									// LON/LATの桁数の違いが原因で、属性値に変更があったと判定されないように桁数を固定にした
									String lonStr = String.format("%.7f", lon);
									lon = Double.parseDouble(lonStr);
									String latStr = String.format("%.7f", lat);
									lat = Double.parseDouble(latStr);
								}
								if (isPoint) {	// 点レイヤの場合
									// 点を作成
									Point p = createPoint(lon, lat);
									
									// マルチレイヤに対応
									if (geometryType.matches("^MULTIPOINT$")) {
										MultiPoint mp = toMultiPoint(p);
										centroid = mp.getCentroid();
										if (newFlag || !haveWKT)	// 新規登録 または 図形を持っていないならば、登録
											wkt = mp.toString();
									} else {
										centroid = p.getCentroid();
										if (newFlag || !haveWKT)	// 新規登録 または 図形を持っていないならば、登録
											wkt = p.toString();
									}
								} else if (isPolygon) {	// ポリゴンレイヤの場合
									// 10m程度の円を作成
									Polygon circle = createCircleOfTenmeters(lon, lat);
									
									// マルチレイヤに対応
									if (geometryType.matches("^MULTIPOLYGON$")) {
										MultiPolygon mpgn = toMultiPolygon(circle);
										centroid = mpgn.getCentroid();
										if (newFlag || !haveWKT)	// 新規登録 または 図形を持っていないならば、登録
											wkt = mpgn.toString();
									} else {
										centroid = circle.getCentroid();
										if (newFlag || !haveWKT)	// 新規登録 または 図形を持っていないならば、登録
											wkt = circle.toString();
									}
								} else if (isLineString) {	// 線レイヤの場合
									// 10m程度の水平線(東西に5m延長)を作成
									LineString lns = createLineStringOfTenMeters(lon, lat);
									
									// マルチレイヤに対応
									if (geometryType.matches("^MULTILINESTRING$")) {
										MultiLineString mlns = toMultiLineString(lns);
										centroid = mlns.getCentroid();
										if (newFlag || !haveWKT)	// 新規登録 または 図形を持っていないならば、登録
											wkt = mlns.toString();
									} else {
										centroid = lns.getCentroid();
										if (newFlag || !haveWKT)	// 新規登録 または 図形を持っていないならば、登録
											wkt = lns.toString();
									}
								}
							} else {	// UTMが未指定の場合
								if (lon > 0d && lat > 0d) {	// UTMが未指定 かつ LON/LATの座標が指定されている場合
									if (isPoint) {	// 	点レイヤの場合
										// 点を作成
										Point p = createPoint(lon, lat);
										
										// マルチレイヤに対応
										if (geometryType.matches("^MULTIPOINT$")) {
											MultiPoint mp = toMultiPoint(p);
											centroid = mp.getCentroid();
											if (newFlag || !haveWKT)	// 新規登録 または 図形を持っていないならば、登録
												wkt = mp.toString();
										} else {
											centroid = p.getCentroid();
											if (newFlag || !haveWKT)	// 新規登録 または 図形を持っていないならば、登録
												wkt = p.toString();
										}
									} else if (isPolygon) {	// ポリゴンレイヤの場合
										// 10m程度の円を作成
										Polygon circle = createCircleOfTenmeters(lon, lat);
										
										// マルチレイヤに対応
										if (geometryType.matches("^MULTIPOLYGON$")) {
											MultiPolygon mpgn = toMultiPolygon(circle);
											centroid = mpgn.getCentroid();
											if (newFlag || !haveWKT)	// 新規登録 または 図形を持っていないならば、登録
												wkt = mpgn.toString();
										} else {
											centroid = circle.getCentroid();
											if (newFlag || !haveWKT)	// 新規登録 または 図形を持っていないならば、登録
												wkt = circle.toString();
										}
									} else if (isLineString) {	// 線レイヤの場合
										// 10m程度の水平線(東西に5m延長)を作成
										LineString lns = createLineStringOfTenMeters(lon, lat);
										
										// マルチレイヤに対応
										if (geometryType.matches("^MULTILINESTRING$")) {
											MultiLineString mlns = toMultiLineString(lns);
											centroid = mlns.getCentroid();
											if (newFlag || !haveWKT)	// 新規登録 または 図形を持っていないならば、登録
												wkt = mlns.toString();
										} else {
											centroid = lns.getCentroid();
											if (newFlag || !haveWKT)	// 新規登録 または 図形を持っていないならば、登録
												wkt = lns.toString();
										}
									}
								} else {	// UTMが未指定 かつ LON/LATの座標が未指定の場合
									if (newFlag || !haveWKT)	// 新規登録 または 図形を持っていないならば、図形なしで登録
										wkt = null;
								}
							}
							
							// 「UTM(MGRSグリッド)項目」の追加
							if (StringUtil.isNotEmpty(master.mgrscolumn))
								attributes.put(master.mgrscolumn, utm);
							
							// 「座標」項目の追加
							String coordinate = null;
							if (StringUtil.isNotEmpty(master.coordinatecolumn)) {
								// 図形の重心位置を登録
								if (centroid != null)
									coordinate = "("+centroid.getX()+","+centroid.getY()+")";
								attributes.put(master.coordinatecolumn, coordinate);
							}
							
							// 「住所」項目の追加
							if (StringUtil.isEmpty(address)) {	// 入力がない場合
								// 「住所」項目を設定時
								if (StringUtil.isNotEmpty(master.addresscolumn)) {
									// ジオコーダ(GOOGLE)から住所取得
									String geocoderType = Config.getGeocoder();
									boolean isGoogleGeocoder = geocoderType != null && geocoderType.toUpperCase().equals("GOOGLE");
									if (isGoogleGeocoder) {
										Geocoder geocoder = new Geocoder();
										LatLng latlon = new LatLng();
										latlon.setLat(new BigDecimal(lat));
										latlon.setLng(new BigDecimal(lon));
										GeocoderRequest geocoderRequest = new GeocoderRequestBuilder().setLocation(latlon).setLanguage(langCode).getGeocoderRequest();
										GeocodeResponse geocoderResponse = geocoder.geocode(geocoderRequest);
										List<GeocoderResult> reslist = geocoderResponse.getResults();
										if(reslist!=null && 0<reslist.size()) {
											GeocoderResult res = reslist.get(0);
											address = res.getFormattedAddress();
										}
									} else {
										address = "";
									}
								}
							}
							if (StringUtil.isNotEmpty(master.addresscolumn))
								attributes.put(master.addresscolumn, address);
							
							if (isError) {	// エラーが発生している場合、登録中止
								break;
							}
							
							if (newFlag) {	// 新規登録の場合
								fid = mapService.insertFeature(userInfo.authId, ttbl.layerid, wkt, attributes);
								if (fid <= 0l) {
									// 新規登録に失敗した場合は、エラー
									isError = true;
									JSONObject errInfo = createErrorResponse(lang.__("An error occurred." )+System.lineSeparator()+"【"+(rowNum+RownumExceptData)+lang.__("Line:")+ecomlang.__("FeatureID")+"】 "+lang.__("Failed to register a new feature!"));
									statusMap.put(layerInfo.layerId, errInfo);
									break;
								}
							} else {	// 更新の場合
								fid = mapService.updateFeature(userInfo.authId, ttbl.layerid, fid, wkt, attributes);
								if (fid <= 0l) {
									// 更新に失敗した場合は、エラー
									isError = true;
									JSONObject errInfo = createErrorResponse(lang.__("An error occurred." )+System.lineSeparator()+"【"+(rowNum+RownumExceptData)+lang.__("Line:")+ecomlang.__("FeatureID")+"】 "+lang.__("Failed to update the feature!"));
									statusMap.put(layerInfo.layerId, errInfo);
									break;
								}
							}
							
							if (fid > 0l) {
								// 計算
								List<TablecalculateInfo> calcList = tablecalculateInfoService.findByTablemasterInfoId(master.id);
								for (TablecalculateInfo calc : calcList) {
									Object val = evalService.eval(calc, ttbl.layerid, ttbl.tablename, fid);
									TablecalculatecolumnInfo ccol = tablecalculatecolumnInfoService.findById(calc.tablecalculatecolumninfoid);
									if (val != null)
										tableService.update(ttbl.tablename, ccol.columnname, "gid", fid, val.toString());
									else
										tableService.update(ttbl.tablename, ccol.columnname, "gid", fid, (String)null);
								}
							}
						}
						br.close();
						
						if (!isError) {	// 最後までエラーが無ければ、完了レスポンス
							// 進捗状況
							JSONObject status = createProgressResponse(lang.__("completed."), true);
							statusMap.put(layerInfo.layerId, status);
						}
					}
				} catch (IOException e) {
					logger.error("", e);
					
					JSONObject status = createErrorResponse(lang.__("An error occurred." )+ e.getMessage());
					statusMap.put(layerInfo.layerId, status);
				}
			}
		} catch (Exception e) {
			logger.error("", e);

			JSONObject status = createErrorResponse(lang.__("An error occurred." )+e.getMessage());
			statusMap.put(layerInfo.layerId, status);
		} finally {
			try {
				if (br != null)
					br.close();
			} catch (IOException e2) {}
			
			logger.debug("End Async processing.");
		}
		
	}
	
	/**
	 * 経度/緯度から点を作成して返す．
	 * @param lon
	 * @param lat
	 * @return point
	 */
	public Point createPoint(double lon, double lat)
	{
		GeometryFactory gf = new GeometryFactory();
		Coordinate coord = new Coordinate();
		coord = new Coordinate(lon, lat);
		Point point = gf.createPoint(coord);
		
		return point;
	}
	
	/**
	 * PointからMultiPointに変換
	 * @param point
	 * @return multiPoint
	 */
	public MultiPoint toMultiPoint(Point point) {
		Point[] points = new Point[1];
		points[0] = point;
		GeometryFactory gf = new GeometryFactory();
		MultiPoint multiPoint = gf.createMultiPoint(points);
		
		return multiPoint;
	}
	
	/**
	 * 経度/緯度から10m程度の円を作成して返す．
	 * @param lon
	 * @param lat
	 * @return circle
	 */
	public Polygon createCircleOfTenmeters(double lon, double lat) {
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
	public MultiPolygon toMultiPolygon(Polygon polygon) {
		Polygon[] polygons = new Polygon[1];
		polygons[0] = polygon;
		GeometryFactory gf = new GeometryFactory();
		MultiPolygon multiPolygon = gf.createMultiPolygon(polygons);
		
		return multiPolygon;
	}
	
	/**
	 * 経度/緯度から10m程度の水平線(東西に5m延長)を作成して返す．
	 * @param lon
	 * @param lat
	 * @return lineString
	 */
	public LineString createLineStringOfTenMeters(double lon, double lat) {
		// 0.0001度＝11m (約10m)
		GeometryFactory gf = new GeometryFactory();
		Coordinate[] coords = new Coordinate[2];
		coords[0] = new Coordinate(lon+0.00005, lat);	// 東へ5m進めた座標
		coords[1] = new Coordinate(lon-0.00005, lat);	// 西へ5m進めた座標
		LineString lineString  = gf.createLineString(coords);
		
		return lineString;
	}
	
	/**
	 * lineStringからMultiLineStringに変換
	 * @param lineString
	 * @return multiLineString
	 */
	public MultiLineString toMultiLineString(LineString lineString) {
		LineString[] lineStrings = new LineString[1];
		lineStrings[0] = lineString;
		GeometryFactory gf = new GeometryFactory();
		MultiLineString multiLineString = gf.createMultiLineString(lineStrings);
		
		return multiLineString;
	}
}