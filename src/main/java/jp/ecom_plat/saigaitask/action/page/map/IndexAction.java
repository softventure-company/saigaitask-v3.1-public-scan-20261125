/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
package jp.ecom_plat.saigaitask.action.page.map;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.Vector;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.sql.DataSource;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.geoserver.util.ISO8601Formatter;
import org.geotools.api.style.StyledLayerDescriptor;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.seasar.framework.beans.util.BeanMap;
import org.seasar.framework.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;

import com.google.code.geocoder.Geocoder;
import com.google.code.geocoder.GeocoderRequestBuilder;
import com.google.code.geocoder.model.GeocodeResponse;
import com.google.code.geocoder.model.GeocoderRequest;
import com.google.code.geocoder.model.GeocoderResult;
import com.google.code.geocoder.model.LatLng;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.io.ParseException;

import gov.nasa.worldwind.avlist.AVKey;
import gov.nasa.worldwind.geom.Angle;
import gov.nasa.worldwind.geom.LatLon;
import gov.nasa.worldwind.geom.coords.MGRSCoord;
import gov.nasa.worldwind.geom.coords.TMCoord;
import gov.nasa.worldwind.geom.coords.UTMCoord;
import jp.ecom_plat.map.db.AttrInfo;
import jp.ecom_plat.map.db.ExMapDB;
import jp.ecom_plat.map.db.FeatureDB;
import jp.ecom_plat.map.db.FeatureResult;
import jp.ecom_plat.map.db.FeatureResultList;
import jp.ecom_plat.map.db.FeatureResult.AttrResult;
import jp.ecom_plat.map.db.LayerInfo;
import jp.ecom_plat.map.db.LayerInfo.TimeSeriesType;
import jp.ecom_plat.map.db.LayoutInfo;
import jp.ecom_plat.map.db.MapDB;
import jp.ecom_plat.map.db.UserInfo;
import jp.ecom_plat.map.servlet.SLDServlet;
import jp.ecom_plat.map.servlet.SLDServlet2;
import jp.ecom_plat.map.util.FormUtils;
import jp.ecom_plat.map.util.GeometryUtils;
import jp.ecom_plat.saigaitask.action.ServiceException;
import jp.ecom_plat.saigaitask.action.page.AbstractPageAction;
import jp.ecom_plat.saigaitask.beans.StringToListEditor;
import jp.ecom_plat.saigaitask.dto.UndoDto;
import jp.ecom_plat.saigaitask.entity.db.DatatransferInfo;
import jp.ecom_plat.saigaitask.entity.db.HistorytableInfo;
import jp.ecom_plat.saigaitask.entity.db.LandmarkData;
import jp.ecom_plat.saigaitask.entity.db.LandmarkInfo;
import jp.ecom_plat.saigaitask.entity.db.MapmasterInfo;
import jp.ecom_plat.saigaitask.entity.db.MapreferencelayerInfo;
import jp.ecom_plat.saigaitask.entity.db.MenutableInfo;
import jp.ecom_plat.saigaitask.entity.db.TablecalculateInfo;
import jp.ecom_plat.saigaitask.entity.db.TablecalculatecolumnInfo;
import jp.ecom_plat.saigaitask.entity.db.TablemasterInfo;
import jp.ecom_plat.saigaitask.entity.db.TrackData;
import jp.ecom_plat.saigaitask.entity.db.TracktableInfo;
import jp.ecom_plat.saigaitask.entity.names.LandmarkDataNames;
import jp.ecom_plat.saigaitask.form.page.map.MapApiForm;
import jp.ecom_plat.saigaitask.service.AskGeminiService;
import jp.ecom_plat.saigaitask.service.ClearinghouseService;
import jp.ecom_plat.saigaitask.service.DataTransferService;
import jp.ecom_plat.saigaitask.service.EdituserAttrService;
import jp.ecom_plat.saigaitask.service.EvalService;
import jp.ecom_plat.saigaitask.service.HistoryTableService;
import jp.ecom_plat.saigaitask.service.ParentfidAttrService;
import jp.ecom_plat.saigaitask.service.Sip4dZipMicroService;
import jp.ecom_plat.saigaitask.service.SitecodeAttrService;
import jp.ecom_plat.saigaitask.service.SpatialService;
import jp.ecom_plat.saigaitask.service.TableFeatureService.Parent2ChildUpdateOpts;
import jp.ecom_plat.saigaitask.service.TrackdataidAttrService;
import jp.ecom_plat.saigaitask.service.TriggerAlertService;
import jp.ecom_plat.saigaitask.service.db.DatatransferInfoService;
import jp.ecom_plat.saigaitask.service.db.ExternalmapdataInfoService;
import jp.ecom_plat.saigaitask.service.db.LandmarkDataService;
import jp.ecom_plat.saigaitask.service.db.LandmarkInfoService;
import jp.ecom_plat.saigaitask.service.db.MapmasterInfoService;
import jp.ecom_plat.saigaitask.service.db.MapreferencelayerInfoService;
import jp.ecom_plat.saigaitask.service.db.MenutableInfoService;
import jp.ecom_plat.saigaitask.service.db.SessionmetadataDataService;
import jp.ecom_plat.saigaitask.service.db.TablecalculateInfoService;
import jp.ecom_plat.saigaitask.service.db.TablecalculatecolumnInfoService;
import jp.ecom_plat.saigaitask.service.ecommap.FileUploadService;
import jp.ecom_plat.saigaitask.service.ecommap.MapService;
import jp.ecom_plat.saigaitask.util.Config;
import jp.ecom_plat.saigaitask.util.HttpUtil;
import jp.ecom_plat.saigaitask.util.TimeUtil;

/**
 * 地図関連のJSON API のアクションクラスです.
 */
@jp.ecom_plat.saigaitask.action.RequestScopeController("/page/map")
public class IndexAction extends AbstractPageAction {

	protected MapApiForm mapApiForm;

	// Service
	@Resource protected MapService mapService;
	@Resource protected FileUploadService fileUploadService;
	@Resource protected HistoryTableService historyTableService;
	@Resource protected ClearinghouseService clearinghouseService;
	@Resource protected TablecalculateInfoService tablecalculateInfoService;
	@Resource protected TablecalculatecolumnInfoService tablecalculatecolumnInfoService;
	@Resource protected EvalService evalService;
	@Resource protected MapmasterInfoService mapmasterInfoService;
	@Resource protected SpatialService spatialService;
	@Resource protected LandmarkInfoService landmarkInfoService;
	@Resource protected LandmarkDataService landmarkDataService;
	@Resource protected TrackdataidAttrService trackdataidAttrService;
	@Resource protected EdituserAttrService edituserAttrService;
	@Resource protected ParentfidAttrService parentfidAttrService;
	@Resource protected TriggerAlertService triggerAlertService;
	@Resource protected DatatransferInfoService datatransferInfoService;
	@Resource protected DataTransferService dataTransferService;
	@Resource protected ExternalmapdataInfoService externalmapdataInfoService;
	@Resource protected MapreferencelayerInfoService mapreferencelayerInfoService;
	@Resource protected SessionmetadataDataService sessionmetadataDataService;
	@Resource protected MenutableInfoService menutableInfoService;
	@Resource protected Sip4dZipMicroService sip4dZipMicroService;
	@Autowired 
	protected DataSource dataSource;
	@Resource
	protected AskGeminiService askGeminiService;

    @InitBinder("mapApiForm")
    public void initBinder(WebDataBinder binder, HttpServletRequest request) {
        binder.registerCustomEditor(List.class, "wkt", new StringToListEditor());
    }

	/**
	 * eコミマップの登録情報を１件JSONで取得します.
	 * eMapContents.jsp に対応しています.
	 * 参照系のためCSRF対策不要
	 * @return String
	 */
	@org.springframework.web.bind.annotation.RequestMapping(value="/page/map/ecommap/contents/get", method=org.springframework.web.bind.annotation.RequestMethod.GET)
	@ResponseBody
	public String getEMapContents(Map<String,Object>model, @Valid @ModelAttribute MapApiForm mapApiForm){

		try{
			String authId = loginDataDto.getEcomUser();
			JSONObject json = mapService.getContents(authId, mapApiForm.mid, mapApiForm.layer, mapApiForm.fid, mapApiForm.getTimeParams());
			// AI処理用の属性を追加する場合はここに記述する


			// マスタレイヤ情報を取得
			TablemasterInfo master = null;
			String realLayerId = ExMapDB.convertLayerIdByPubview(mapApiForm.layer, false); // 公開ビューレイヤIDの場合は _pub を外して実レイヤIDにする
			if(loginDataDto.getTrackdataid()==0L) {
				master =  tablemasterInfoService.findByLayerId(realLayerId);
			}
			else {
				// 災害マップのレイヤIDから取得
				master = tracktableInfoService.findByLayerId(realLayerId).get(0).tablemasterInfo;
			}

			//座標表示変換（毎回情報を検索するのは、無駄な気もするが。。。）
			try {
				if (!loginDataDto.getLocalgovInfo().coordinatedecimal) {
					String ccolmn = master.coordinatecolumn;
					if (StringUtil.isNotEmpty(ccolmn)) {
						JSONArray aary = json.getJSONArray("attrs");
						for (int i = 0; i < aary.length(); i++) {
							JSONObject attr = aary.getJSONObject(i);
							if (attr.optString("attrId").equals(ccolmn)) {
								String val = to60Digree(attr.optString("attrValue"));
								attr.put("attrValue", val);
							}
						}
					}
				}
			} catch(Exception e) {
				logger.error(loginDataDto.logInfo()+" transform coordinatedecimal error: "+e.getMessage(), e);
			}

			// 更新通知時間(分)以内に変更があった属性に赤矢印を追加するための処理
			if (master.alerttime != null // テーブルマスター情報の更新通知時間(分)が指定されている場合
					// かつ、時系列履歴レイヤの場合
					&& (json!=null&&json.has("timeSeriesType")&&json.getInt("timeSeriesType")==TimeSeriesType.HISTORY.value())) {
				final long MILLIS_PER_MIN = TimeUnit.MINUTES.toMillis(1L);	// 1分をミリ秒数で表したもの
				long alertTimeByMillis = master.alerttime * MILLIS_PER_MIN;	// 更新通知時間(分)をミリ秒単位に変換したもの

				Date nowDate = new Date();	// 現在の日時を取得

				final TrackData trackData = trackDataService.findById(loginDataDto.getTrackdataid());
				boolean isTraining = trackData != null && trackData.trainingplandataid != null && trackData.trainingplandataid > 0;
				// 訓練災害の開始直後かどうかの確認
				boolean isImmediateOfTrainingStart = false;
				if (isTraining) {	// 訓練中の場合
					Date timeTrackStarted = (Date)trackData.getStarttime();
					long diffTimesOfTrackCreated =  nowDate.getTime() - timeTrackStarted.getTime();	// 現在時刻と訓練災害の開始日時の差
					if (diffTimesOfTrackCreated <= alertTimeByMillis) {	// 訓練災害の開始時刻が更新通知時間(分)以内の場合
						isImmediateOfTrainingStart = true;
					}
				}

				// 現在日時-更新通知時間(分)から現在日時までを表すものを作成
				Date[] dateparam = new Date[2];
				dateparam[0] = Config.isAvailableUTCTimeZone() ? TimeUtil.newUTCDate(System.currentTimeMillis() - alertTimeByMillis) : new Date(System.currentTimeMillis() - alertTimeByMillis);
				dateparam[1] = Config.isAvailableUTCTimeZone() ? TimeUtil.newUTCDate(System.currentTimeMillis()) : new Date();

				// 現在日時-更新通知時間(分)から現在日時までの履歴を取得
				List<BeanMap> resultHistory = new ArrayList<BeanMap>();	// 履歴データを格納するためのリスト
				String table = String.valueOf(json.get("layerId"));
				Long orgid = (Long)json.get("featureId");
				resultHistory = tableService.selectById(table, "_orgid", orgid, null, null, dateparam);

				// 指定時間以内に変更があったものを判定する処理
				JSONArray aary = json.getJSONArray("attrs");
				for (int i = 0; i < aary.length(); i++) {
					JSONObject attr = aary.getJSONObject(i);
					String val = attr.optString("attrValue");
					Boolean up = false;	// 変更があったかどうかの判定フラグ
					String id = attr.optString("attrId");
					for (BeanMap bean : resultHistory) {
						Date timeCreated = (Date)bean.get("created");
						long diffTimesOfCreated = nowDate.getTime() -  timeCreated.getTime();
						if ((diffTimesOfCreated <= alertTimeByMillis) && !isImmediateOfTrainingStart)	// 現在日時と作成日時の差が指定された更新通知時間より小さい場合（※訓練モード起動直後のデータは除く）、フラグを立てる
							up = true;
						String hVal = null;	// 過去の属性値
						if (bean.containsKey(id)) {
							if(id.equals("_pub"))
								hVal = (Boolean)bean.get(id) ? lang.__("Public") : lang.__("Private");
							// 親IDは_orgidからUUIDになったため保留
//							else if(id.equals("_orgid"))
//								hVal = String.valueOf(bean.get(id)); // Long to String
							// 親IDのためのUUID
							else if(id.equals("_uuid"))
							hVal = bean.get(id)!=null ? bean.get(id).toString() : null; // UUID to String
							else
								hVal = (String)bean.get(id);	// 右辺がnullになる可能性があり、.toString()が使えなかったので、(String)のキャストでString型に変えた
							hVal = StringUtils.defaultString(hVal);
							if (!hVal.equals(val))	// 現在の値と1個前の履歴の値が異なる場合、フラグを立てる
								up = true;
						}
					}
					if (up) {	// もし指定時間以内に変更があったら、属性値に矢印を付け加える
						attr.put("attrUp", true);
					}
					attr.put("attrValue", val);
				}
			}

			// 出力の準備
			response.setContentType("application/json");
			response.setCharacterEncoding("UTF-8");
			//PrintWriter out = response.getWriter();
			//out.print( json.toString() );
			return json.toString();

		}catch(Exception e){
			logger.error(e.getMessage(), e);
		}
		return null;
	}

	/**
	 * eコミマップの登録情報を１件登録します.
	 * @return String
	 */
	@org.springframework.web.bind.annotation.RequestMapping(value="/page/map/ecommap/contents/create", method = RequestMethod.POST)
	@ResponseBody
	public String createEMapContents(Map<String,Object>model, @Valid @ModelAttribute MapApiForm mapApiForm){
		boolean success = false;
		String msg = null;
		boolean isTraining = false;
		if(loginDataDto.getTrackdataid()!=0L) {
			TrackData trackData = trackDataService.findById(loginDataDto.getTrackdataid());
			isTraining = trackData!=null&&trackData.trainingplandataid!=null && trackData.trainingplandataid > 0;
		}

		try {
			String layerId = mapApiForm.layer;
			// TODO: 認証
			UserInfo userInfo = MapDB.getMapDB().getAuthIdUserInfo(loginDataDto.getEcomUser());
			// 属性
			HashMap<String, String> attributes = new HashMap<String, String>();
			if(mapApiForm.attrIds!=null) {
				for(String attrId : mapApiForm.attrIds) {
					// 属性IDと予約パラメータの衝突回避のためv_を付ける　例）xパラメータなど
					String value = request.getParameter("v_"+attrId);
					if(value!=null) {
						attributes.put(attrId, value);
					}
				}
			}

			LayerInfo layerInfo = MapDB.getMapDB().getLayerInfo(layerId);

			// 属性チェック
			trackdataidAttrService.checkIfExists(layerInfo);
			edituserAttrService.checkIfExists(layerInfo);

			// trackdataid 属性の値が設定されていないか
			if(StringUtil.isEmpty(attributes.get(TrackdataidAttrService.TRACKDATA_ATTR_ID))) {
				// trackdataid 属性の値が入っていなければ、ログイン中の trackdataid を設定
				if(0<loginDataDto.getTrackdataid()) {
					attributes.put(TrackdataidAttrService.TRACKDATA_ATTR_ID, String.valueOf(loginDataDto.getTrackdataid()));
				}
			}

			// 編集者 属性の値が設定されていないか
			if(StringUtil.isEmpty(attributes.get(EdituserAttrService.EDITUSER_ATTR_ID))) {
				// edituser 属性の値が入っていなければ、ログイン名を設定
				attributes.put(EdituserAttrService.EDITUSER_ATTR_ID, loginDataDto.getLoginName());
			}

			// サイトコードされていないか
			if(StringUtil.isEmpty(attributes.get(SitecodeAttrService.SITECODE_ATTR_ID))) {
				// sitecode 属性の値が入っていなければ、サイトコードを設定
				attributes.put(SitecodeAttrService.SITECODE_ATTR_ID, loginDataDto.getLocalgovInfo().sitecode);
			}

			// WKT
			String wkt = null;
			if(mapApiForm.wkt!=null&&mapApiForm.wkt.size()==1) {
				wkt = mapApiForm.wkt.get(0);
			}

			//座標をカラムに登録
			MapmasterInfo mastermap = mapmasterInfoService.findByLocalgovInfoId(loginDataDto.getLocalgovinfoid());
			TracktableInfo ttbl = tracktableInfoService.findByTrackDataIdAndTablename(loginDataDto.getTrackdataid(), mapApiForm.layer);
			TablemasterInfo master = null;
			HistorytableInfo htbl = null;
			if (ttbl == null) {
				master = tablemasterInfoService.findByMapmasterInfoIdAndLayerId(mastermap.id, mapApiForm.layer);
				if (master == null) throw new ServiceException(lang.__("Registration not completed."));
			}
			else {
				htbl = historyTableService.findOrCreateByTracktableInfo(ttbl, layerInfo);
				master = tablemasterInfoService.findById(ttbl.tablemasterinfoid);
			}

			// 管理番号自動附番
			Integer maxnumber = 0;
			if (StringUtil.isNotEmpty(master.controlnumbercolumn)) {
				List<BeanMap> maps = tableService.selectAll(mapApiForm.layer, "", master.controlnumbercolumn);
				String table = mapApiForm.layer;
				String controlnumbercolumn = master.controlnumbercolumn;
				for(BeanMap map : maps) {
					try {
						if( StringUtil.isNotEmpty((String)map.get(controlnumbercolumn)) ) {
							int controlnumber = Integer.valueOf( map.get(controlnumbercolumn).toString() );
							if ( controlnumber > maxnumber )
								maxnumber = controlnumber;
						}
					} catch(Exception e) {
						logger.warn("controlnumbercolumn Integer parse error: "
							+table+" "
							+(map.containsKey("id") ? "id="+map.containsKey("id")+" " : "")
							+(map.containsKey("gid") ? "gid="+map.containsKey("gid")+" " : "")
							+(map.containsKey("_orgid") ? "_orgid="+map.containsKey("_orgid")+" " : "")
							+controlnumbercolumn+" "
							+map.get(controlnumbercolumn));
					}
				}
				// 現在の管理番号の最大値の+1を自動附番
				maxnumber += 1;
				attributes.put(master.controlnumbercolumn, maxnumber.toString());
			}

			try {
				if(!StringUtil.isEmpty(master.coordinatecolumn) && wkt!=null){
					Geometry geom = GeometryUtils.getGeometryFromWKT(wkt);
					Point pt = geom.getCentroid();
					DecimalFormat df = new DecimalFormat("0.00000");
					String xy = "("+df.format(pt.getX())+","+ df.format(pt.getY())+")";
					attributes.put(master.coordinatecolumn, xy);
				}
				if (StringUtil.isNotEmpty(master.mgrscolumn) && StringUtil.isNotEmpty(wkt)) {
					String mgrs = tableService.getCoordinateNoSpace(wkt, true, master.mgrsdigit);
					attributes.put(master.mgrscolumn, mgrs);
				}
			} catch (ParseException e) {
				logger.error(loginDataDto.logInfo(), e);
				throw new ServiceException(e);
			}

			try {
				long featureId = FeatureDB.insertFeature(userInfo, layerId, wkt, attributes);
				//履歴テーブルに記録
				if(htbl != null)
					historyTableService.log(ttbl, htbl, featureId, layerInfo);

				if(featureId!=-1) {
					// fileList
					fileUploadService.updateFeatureFileList(mapApiForm.mid, layerInfo, featureId, mapApiForm.fileList, mapApiForm.getTimeParams());
				}

				//UNDO情報をセッションに保存する
				setUndo(master.id, layerId, featureId, featureId, UndoDto.CREATE);

				//計算
				List<TablecalculateInfo> calcList = tablecalculateInfoService.findByTablemasterInfoId(master.id);
				for (TablecalculateInfo calc : calcList) {
					Object val = evalService.eval(calc, layerId, layerId, featureId);
					TablecalculatecolumnInfo ccol = tablecalculatecolumnInfoService.findById(calc.tablecalculatecolumninfoid);
					if (val != null)
						tableService.update(layerId, ccol.columnname, "gid", featureId, val.toString());
					else
						tableService.update(layerId, ccol.columnname, "gid", featureId, null);
				}

				// 更新後のデータ
				FeatureResult afterFeatureResult = FeatureDB.getFeatureContent(layerInfo, featureId, true, FeatureDB.GEOM_TYPE_GEOM, null, /*Date[] timeParam*/null);
				// 更新後の属性情報で走査
				for(int idx=0; idx<afterFeatureResult.countAttrResult(); idx++) {
					AttrResult afterAttrResult = afterFeatureResult.getAttrResult(idx);
					String attrId = afterAttrResult.getAttrId();
					String afterValue = afterAttrResult.getAttrValue();
					// 更新後、データが登録されているなら
					if(StringUtil.isNotEmpty(afterValue)) {
						triggerAlertService.trigger(master.id, attrId, afterValue);
					}
				}
				//データ転送
				DatatransferInfo transinfo = datatransferInfoService.findByTablemasterInfoIdAndValid(master.id);
				if (transinfo != null)
					dataTransferService.transferData(transinfo, loginDataDto.getTrackdataid());

				success = true;
				testAskMaplayer(layerId, String.valueOf(featureId), isTraining);
			} catch (Exception e) {
				success = false;
				msg = e.getMessage();
				logger.error(e.getMessage(), e);
			}

			// 結果JSONを生成
			JSONObject result = new JSONObject();
			result.put("success", success);
			result.put("msg", msg);
			

			// 出力の準備
			// @see https://www.sencha.com/forum/showthread.php?132949-Fileupload-Invalid-JSON-string
			// The server response is parsed by the browser to create the document for the IFRAME.
			// If the server is using JSON to send the return object,
			// then the Content-Type header must be set to "text/html" in order to tell the browser to insert the text unchanged into the document body.
			// content-type should be set to text/html
			response.setContentType("text/html");
			response.setCharacterEncoding("UTF-8");
			//PrintWriter out = response.getWriter();
			//out.print(result.toString());
			return result.toString();

		} catch(Exception e) {
			logger.error(e.getMessage(), e);
			throw new ServiceException(e.getMessage(), e);
		}
	}

	/**
	 * eコミのフィーチャにファイルをアップロードします.
	 * レスポンス結果は JSONであるが、ExtJS FormPanel がIFRAMEを使う都合により、
	 * content-type は application/json ではなく、text/html とする。
	 * @return null(フォワードしない)
	 */
	@org.springframework.web.bind.annotation.RequestMapping("/page/map/ecommap/contents/uploadFile")
	@ResponseBody
	public String uploadEMapContents(Map<String,Object>model, @Valid @ModelAttribute MapApiForm mapApiForm) {
		//TODO:validateUploadEMapContents
		try {
			boolean success = false;
			String msg = null;
			JSONArray fileList =  null;

			// ファイルアップロード
			try {
				fileList = fileUploadService.uploadContents(mapApiForm.layer, mapApiForm.files);
				success = true;
				msg = lang.__("File uploaded.");
			} catch(ServiceException e) {
				success = false;
				msg = e.getMessage();
				logger.error("/page/map/ecommap/contents/uploadFile error: "+e.getMessage(), e);
			}

			// 結果JSONを生成
			JSONObject result = new JSONObject();
			result.put("success", success);
			result.put("msg", msg);
			result.put("fileList", fileList);

			// 出力の準備
			// @see https://www.sencha.com/forum/showthread.php?132949-Fileupload-Invalid-JSON-string
			// The server response is parsed by the browser to create the document for the IFRAME.
			// If the server is using JSON to send the return object,
			// then the Content-Type header must be set to "text/html" in order to tell the browser to insert the text unchanged into the document body.
			// content-type should be set to text/html
			response.setContentType("text/html");
			response.setCharacterEncoding("UTF-8");
			//PrintWriter out = response.getWriter();
			//out.print(result.toString());
			return result.toString();
		//} catch (IOException e) {
		//	logger.error("localgovermentid : "+loginDataDto.getLocalgovinfoid()+", groupid : "+loginDataDto.getGroupid());
		//	logger.error("", e);
		} catch (JSONException e) {
			logger.error("localgovermentid : "+loginDataDto.getLocalgovinfoid()+", groupid : "+loginDataDto.getGroupid());
			logger.error("", e);
		}
		return null;
	}

	/**
	 * eコミマップの登録情報を１件更新します.
	 * @return String
	 */
	@org.springframework.web.bind.annotation.RequestMapping("/page/map/ecommap/contents/update")
	@ResponseBody
	public String updateEMapContents(Map<String,Object>model, @Valid @ModelAttribute MapApiForm mapApiForm){
		boolean success = false;
		String msg = null;
		boolean isTraining = false;
		if(loginDataDto.getTrackdataid() != 0L) {
			TrackData trackData = trackDataService.findById(loginDataDto.getTrackdataid());
			isTraining = trackData!=null&&trackData.trainingplandataid!=null && trackData.trainingplandataid > 0;
		}

		try {
			try {
				String layerId = mapApiForm.layer;
				long featureId = mapApiForm.fid;
				// TODO: 認証
				UserInfo userInfo = MapDB.getMapDB().getAuthIdUserInfo(loginDataDto.getEcomUser());
				// 属性
				HashMap<String, String> attributes = new HashMap<String, String>();
				if(mapApiForm.attrIds!=null) {
					for(String attrId : mapApiForm.attrIds) {
						// 属性IDと予約パラメータの衝突回避のため_を付ける　例）xパラメータなど
						attributes.put(attrId, request.getParameter("v_"+attrId));
					}
				}
				// 親IDが レイヤID.fid 形式の場合、UUIDに変換する
				if(attributes.containsKey(ParentfidAttrService.PARENTFID_ATTR_ID)) {
					String val = attributes.get(ParentfidAttrService.PARENTFID_ATTR_ID);
					try {
						String[] elems = val.split("\\.");
						if(elems.length==2) {
							String parentLayerId = elems[0];
							// 親IDのレイヤIDが一致するか念のためチェック
							if(layerId.equals(parentLayerId)==false) {
								throw new ServiceException(lang.__("Invalid parent ID"));
							}
							Long parentFid = Long.valueOf(elems[1]);
							LayerInfo parentLayerInfo = MapDB.getMapDB().getLayerInfo(parentLayerId);
							FeatureResult featureResult = FeatureDB.getFeatureContent(parentLayerInfo, parentFid, true, FeatureDB.GEOM_TYPE_GEOM, /*bbox*/null, mapApiForm.getTimeParams());
							attributes.put(ParentfidAttrService.PARENTFID_ATTR_ID, featureResult.metaInfo.uuid.toString());
						}
					} catch(Exception e) {
						logger.warn("parse error st_parentfid=\""+val+"\"");
					}
				}
				// 編集者 属性の値が設定されていないか
				if(StringUtil.isEmpty(attributes.get(EdituserAttrService.EDITUSER_ATTR_ID))) {
					// edituser 属性の値が入っていなければ、ログイン名を設定
					attributes.put(EdituserAttrService.EDITUSER_ATTR_ID, loginDataDto.getLoginName());
				}
				// WKT
				String wkt = null;
				if(mapApiForm.wkt!=null&&mapApiForm.wkt.size()==1) {
					wkt = mapApiForm.wkt.get(0);
				}
				else if(mapApiForm.wkt!=null&&mapApiForm.wkt.size()==0) {
					wkt = ""; // 地物の削除
				}

				String realLayerId = ExMapDB.convertLayerIdByPubview(mapApiForm.layer, false);  // 公開ビューレイヤIDの場合は _pub を外して実レイヤIDにする
				MapmasterInfo mastermap = mapmasterInfoService.findByLocalgovInfoId(loginDataDto.getLocalgovinfoid());
				TracktableInfo ttbl = tracktableInfoService.findByTrackDataIdAndTablename(loginDataDto.getTrackdataid(), realLayerId);
				TablemasterInfo master = null;
				HistorytableInfo htbl = null;
				LayerInfo layerInfo = MapDB.getMapDB().getLayerInfo(realLayerId);
				if (ttbl == null) {
					master = tablemasterInfoService.findByMapmasterInfoIdAndLayerId(mastermap.id, realLayerId);
					if (master == null) return null;
				}
				else {
					htbl = historyTableService.findOrCreateByTracktableInfo(ttbl, layerInfo);
					master = tablemasterInfoService.findById(ttbl.tablemasterinfoid);
				}


				// 親子連動フラグ
				boolean parent2childUpdate = true;

				// 親ID属性の対応
				Parent2ChildUpdateOpts parent2ChildUpdateOpts = null;
				 {
					// 親IDにはUUIDを設定するため、UUID属性の有効であれば、親ID属性の対応が必要
					if(layerInfo!=null && layerInfo.uuidEnabled && parentfidAttrService.hasParentfidAttr(layerInfo)) {
						parent2ChildUpdateOpts = new Parent2ChildUpdateOpts(); 
					}
					// それ以外は、親ID属性の対応は不要のためフラグをfalseにしておく
					else {
						// 親ID属性機能は無効化でよい
						parent2childUpdate = false;
					}
				}

				 success = _updateEMapContents(
						 mapApiForm,
						 layerId, featureId, userInfo, attributes, wkt,
						 ttbl, layerInfo, htbl, master,
						// 親ID属性の対応
						parent2childUpdate, parent2ChildUpdateOpts
						);
				 
				 if(success==false) {
					 msg = lang.__("Update failed.");
				 }
				logger.info("Update success: " + success);
				if (success) {
					testAskMaplayer(realLayerId, String.valueOf(featureId), isTraining);
				}

			} catch(ServiceException e) {
				logger.error(e.getMessage(), e);
				msg = e.getMessage();
			} catch(Exception e) {
				logger.error(e.getMessage(), e);
			}


			// 結果JSONを生成
			JSONObject result = new JSONObject();
			result.put("success", success);
			result.put("msg", msg);

			// 出力の準備
			// @see https://www.sencha.com/forum/showthread.php?132949-Fileupload-Invalid-JSON-string
			// The server response is parsed by the browser to create the document for the IFRAME.
			// If the server is using JSON to send the return object,
			// then the Content-Type header must be set to "text/html" in order to tell the browser to insert the text unchanged into the document body.
			// content-type should be set to text/html
			response.setContentType("text/html");
			response.setCharacterEncoding("UTF-8");
			//PrintWriter out = response.getWriter();
			//out.print(result.toString());
			return result.toString();

		} catch(Exception e) {
			logger.error(e.getMessage(), e);
		}

		return null;
	}

	private void testAskMaplayer(String realLayerId, String featureId, boolean isTraining) {
		try {
			long localgovinfoid = loginDataDto.getLocalgovinfoid();
			List<TablemasterInfo> tablemasterInfos = tablemasterInfoService.findByAiflagtype(1, localgovinfoid);
			String layerId ="";
			for (TablemasterInfo tmi : tablemasterInfos) {
				layerId = tmi.layerid;
				if(isTraining){
					layerId = tmi.traininglayerid;
				}
				logger.info("tablemasterInfo:"+ layerId + "realLayerId: " + realLayerId + " featureId: " + featureId);
				if (!realLayerId.equals(layerId)){
					logger.info("realLayerId does not match tablemasterInfo layerid, skipping.");
					continue; // レイヤIDが一致しない場合はスキップ
				} 
				List<UUID> uuids = new ArrayList<>();
				String sql = "SELECT _uuid FROM " + jp.ecom_plat.map.util.StringUtils.escapeSql(realLayerId) + " WHERE _orgid = ? order by time_to desc limit 1";
				try (Connection conn = dataSource.getConnection();
						PreparedStatement ps = conn.prepareStatement(sql)) {
					ps.setLong(1, Long.parseLong(featureId));
					try (ResultSet rs = ps.executeQuery()) {
						if (rs.next() && rs.getString("_uuid") != null) {
							logger.info("uuid: " + rs.getString("_uuid"));
							uuids.add(UUID.fromString(rs.getString("_uuid")));
						}else{
							logger.info("uuid not found for featureId: " + featureId);
						}
					}
				}
				if (!uuids.isEmpty()) {
					askGeminiService.askMaplayerAsync(List.copyOf(uuids), localgovinfoid,
						loginDataDto.getEcomUser(), loginDataDto.getLoginName(), loginDataDto.getTrackdataid());
				}
				break;
			}
		} catch(Exception e) {
			logger.error(e.getMessage(), e);
		}
	}

	public boolean _updateEMapContents(
			MapApiForm mapApiForm,
			String layerId, long featureId, UserInfo userInfo, HashMap<String, String> attributes, String wkt,
			TracktableInfo ttbl,
			LayerInfo layerInfo, 
			HistorytableInfo htbl,
			TablemasterInfo master,
			// 親ID属性の対応
			boolean parent2childUpdate, Parent2ChildUpdateOpts parent2ChildUpdateOpts
			){
		boolean success = false;
		//String msg = null;
		try {
			// 更新前のデータ
			FeatureResult beforeFeatureResult = FeatureDB.getFeatureContent(layerInfo, featureId, /*attrGrouped*/true, /*attrAll*/ false, FeatureDB.GEOM_TYPE_GEOM, /*bbox*/null);//, /*nextOrder*/null, /*timeParam*/null);

			// 親ID属性の対応
			if(parent2ChildUpdateOpts!=null) {
				// 親IDが未指定（＝ユーザがブラウザで入力）の場合は、子の直接編集はNG
				if(StringUtil.isEmpty(parent2ChildUpdateOpts.parentid)) {
					// 親ID属性が空で指定された場合
					if(attributes.containsKey(ParentfidAttrService.PARENTFID_ATTR_ID) &&
							StringUtil.isEmpty(attributes.get(ParentfidAttrService.PARENTFID_ATTR_ID))) {
						// 親IDの解除は可能とする。編集OK。
					}
					// 親IDを設定済みの場合
					else if(parentfidAttrService.hasParent(beforeFeatureResult)) {
						// 親IDのみ変更の場合
						if(parentfidAttrService.isUpdateOnlyParentfid(attributes)) {
							// 親IDが設定済みでも、親IDのみ変更は許可する
						}
						else {
							// 親が登録されている地物は、直接編集不可のため、ここで更新処理終了。
							logger.debug("[parent2ChildUpdate] skip update fid="+featureId+" (hasParent)");

							//return featureId;
							return false;
						}
					}
					else {
						// 親IDが未設定なら、直接編集してOKのためこのまま更新処理を続行する
					}

					// ただし、親IDを新規設定の場合は、循環していないかチェックする
					if(attributes.containsKey(ParentfidAttrService.PARENTFID_ATTR_ID) &&
							StringUtil.isNotEmpty(attributes.get(ParentfidAttrService.PARENTFID_ATTR_ID))) {

						// 編集地物のUUID
						String uuid = beforeFeatureResult.metaInfo.uuid.toString();

						// 地物ID方式の循環チェック（数値で判定なので高速？）　ただし、_uuidで検索できないので保留。
//							// 親地物IDリスト
//							List<Long> parentfids = new ArrayList<Long>();
//							
//							// 今回保存しようとしている親ID(UUID)の地物を検索
//							// 親IDリストに追加
//							String parentid = attribute.get(ParentfidAttrService.PARENTFID_ATTR_ID);
//							FeatureResultList featureResultList = parentfidAttrService.searchFeature(layerid, parentid);
//							if(featureResultList!=null && 0<featureResultList.countResult()) {
//								// 親地物IDリストに登録
//								for(int featureResultListIdx=0; featureResultListIdx<featureResultList.countResult(); featureResultListIdx++) {
//									FeatureResult parentFeature = featureResultList.getResult(featureResultListIdx);
//									parentfids.add(parentFeature.featureId);
//								}
//							}
//
//							// 子地物を検索して循環チェック
//							if(parentfidAttrService.isCirculated(layerid, uuid, parentfids)) {
//								throw new ServiceException(lang.__("Cannot save due to circular parent ID."));
//							}

						// UUID方式で循環チェック（文字列で判定）
						// 親UUIDリスト
						List<String> parentuuids = new ArrayList<>();
						// 今回保存しようとしている親ID(UUID)をUUIDリストに登録
						String parentuuid = attributes.get(ParentfidAttrService.PARENTFID_ATTR_ID);
						parentuuids.add(parentuuid);

						// 自分自身のUUIDを設定した場合
						boolean isSelfUUID = parentuuid.equals(uuid);
						
						// 自分自身のUUIDまたは、子地物を検索して循環チェック
						if(isSelfUUID || parentfidAttrService.isCirculatedByUUID(layerId, uuid, parentuuids)) {
							throw new ServiceException(lang.__("Cannot save due to circular parent ID."));
						}

					}
				}
				// 親ID指定時は、親の更新属性情報を使って、子の連動処理を行う
				else {
					attributes = parent2ChildUpdateOpts.updateAttribute;
				}
			}

			if(wkt!=null) {
				//座標をカラムに登録
				if(!StringUtil.isEmpty(master.coordinatecolumn)){
					String xy = null;
					if(StringUtil.isNotEmpty(wkt)) {
						Geometry geom = GeometryUtils.getGeometryFromWKT(wkt);
						Point pt = geom.getCentroid();
						DecimalFormat df = new DecimalFormat("0.00000");
						xy = "("+df.format(pt.getX())+","+ df.format(pt.getY())+")";
					}
					attributes.put(master.coordinatecolumn, xy);
				}
				if (StringUtil.isNotEmpty(master.mgrscolumn)) {
					String mgrs = tableService.getCoordinateNoSpace(wkt, true, master.mgrsdigit);
					attributes.put(master.mgrscolumn, mgrs);
				}
				FeatureDB.updateFeature(userInfo, layerId, featureId, wkt, attributes, null);
			}
			else {
				FeatureDB.updateFeatureAttribute(userInfo, layerId, featureId, attributes, null);
			}

			//計算
			List<TablecalculateInfo> calcList = tablecalculateInfoService.findByTablemasterInfoId(master.id);
			for (TablecalculateInfo calc : calcList) {
				Object val = evalService.eval(calc, layerId, layerId, featureId);
				TablecalculatecolumnInfo ccol = tablecalculatecolumnInfoService.findById(calc.tablecalculatecolumninfoid);
				tableService.update(layerId, ccol.columnname, "gid", featureId, val!=null?val.toString():null);
			}

			//履歴テーブルに記録
			if(htbl != null)
				historyTableService.log(ttbl, htbl, featureId, layerInfo);

			// 履歴レイヤの場合は、更新すると gid が変化するので、更新時に指定した time_from から gid を取得する。
			long gid = 0;
			if(LayerInfo.TimeSeriesType.HISTORY==layerInfo.timeSeriesType) {
				Timestamp time = new Timestamp(TimeUtil.newDate().getTime());
				gid = ExMapDB.getHistoryFeatureId(layerId, featureId, new Date[]{time});
			}

			//UNDO情報をセッションに保存する
			setUndo(master.id, layerId, featureId, gid, UndoDto.MODIFY);

			// 更新後のデータ
			FeatureResult afterFeatureResult = FeatureDB.getFeatureContent(layerInfo, featureId, /*attrGrouped*/true, /*attrAll*/ false, FeatureDB.GEOM_TYPE_GEOM, null);
			// 更新後の属性情報で走査
			for(int idx=0; idx<afterFeatureResult.countAttrResult(); idx++) {
				AttrResult afterAttrResult = afterFeatureResult.getAttrResult(idx);
				String attrId = afterAttrResult.getAttrId();
				String afterValue = afterAttrResult.getAttrValue();
				// 更新後、データが登録されているなら
				if(StringUtil.isNotEmpty(afterValue)) {
					AttrResult beforeAttrResult = beforeFeatureResult.getAttrResult(attrId);
					if(beforeAttrResult!=null) {
						String beforeValue = beforeAttrResult.getAttrValue();
						// 更新前との値を比較して変更されていれば、アラートトリガーを起動する
						if(!afterValue.equals(beforeValue)) {
							triggerAlertService.trigger(master.id, attrId, afterValue);
						}
					}
				}
			}

			//データ転送
			DatatransferInfo transinfo = datatransferInfoService.findByTablemasterInfoIdAndValid(master.id);
			if (transinfo != null)
				dataTransferService.transferData(transinfo, loginDataDto.getTrackdataid());

			// fileList
			fileUploadService.updateFeatureFileList(mapApiForm.mid, layerInfo, featureId, mapApiForm.fileList, mapApiForm.getTimeParams());


			// 親ID属性の対応
			if(parent2ChildUpdateOpts!=null) {

				// 親地物ID　_orgid or gid
				Long parentfid = featureId;

				// 更新済みの地物IDとして追加
				parent2ChildUpdateOpts.fids.add(parentfid);
				logger.debug("[parent2ChildUpdate] #"+parent2ChildUpdateOpts.fids.size()
					+" UPDATE featureId="+parentfid
					+" LV"+parent2ChildUpdateOpts.level
					+" parentid="+parent2ChildUpdateOpts.parentid);

				// 更新属性から連動不要な属性を抜く（念のため）
				// 親ID属性は連動しない
				attributes.remove(ParentfidAttrService.PARENTFID_ATTR_ID);

				// 親UUID
				String parentid = afterFeatureResult.metaInfo.uuid.toString();

				// このUUIDの子地物を検索する
				HashMap<String, String> searchattr = new HashMap<String, String>();
				searchattr.put(ParentfidAttrService.PARENTFID_ATTR_ID, parentid);
				FeatureResultList featureResultList = mapService.searchFeatureList(0L, "admin", layerId, searchattr);
				if (featureResultList != null && featureResultList.countResult() >= 1) {
					// 
					for(int featureResultListIdx=0; featureResultListIdx<featureResultList.countResult(); featureResultListIdx++) {
						FeatureResult childFeature = featureResultList.getResult(featureResultListIdx);
						// 更新済みであればスキップ
						if(parent2ChildUpdateOpts.fids.contains(childFeature.featureId)) {
							logger.warn("[parent2ChildUpdate] skip childFeature featureId="+childFeature.featureId+" (already update)");
							continue;
						}
						// 未更新であれば更新を実行
						else {
							// 更新した地物が親となり、次の子に連動する（再帰呼び出し）
							Parent2ChildUpdateOpts opts = new Parent2ChildUpdateOpts();
							opts.level = parent2ChildUpdateOpts.level+1;
							opts.parentid = parentid;
							opts.updateAttribute = attributes;
							opts.fids = parent2ChildUpdateOpts.fids;
							
							// 図形は連動しない
							wkt = null;

							// 子地物の新規登録、更新、削除などを行う
							Long childfid = childFeature.featureId;
							 success = _updateEMapContents(
									 mapApiForm,
									 layerId, childfid, userInfo, attributes, wkt,
									 ttbl, layerInfo, htbl, master,
									// 親ID属性の対応
									parent2childUpdate, opts
									);
							 if(success==false) return false;
						}
					}
				}
			}

			success = true;
		} catch (ServiceException e) {
			throw e;
			// 親ID循環エラーなどのServiceExceptionはそのままthrowする
		} catch (Exception e) {
			success = false;
			//msg = e.getMessage();
			logger.error(e.getMessage(), e);
		}

		return success;
	}

	/**
	 * UNDO情報をセッションに保存する
	 * @param tableid
	 * @param layerId
	 * @param orgid
	 * @param gid
	 */
	protected void setUndo(Long tableid, String layerId, Long orgid, Long gid, Integer editmode) {
		//UNDO情報の設定
		UndoDto undo = new UndoDto();
		undo.tablemasterinfoid = tableid;
		undo.layerid = layerId;
		undo.orgid = orgid;
		undo.gid = gid;
		undo.editmode = editmode;
		loginDataDto.getUndoList().add(undo);
	}

	/**
	 * eコミマップの登録情報を１件削除します.
	 * @return String
	 */
	@org.springframework.web.bind.annotation.RequestMapping("/page/map/ecommap/contents/delete")
	@ResponseBody
	public String deleteEMapContents(Map<String,Object>model, @Valid @ModelAttribute MapApiForm mapApiForm){
		try {
			// TODO: 認証
			MapDB mapDB = MapDB.getMapDB();
			UserInfo userInfo = mapDB.getAuthIdUserInfo(loginDataDto.getEcomUser());
			LayerInfo layerInfo = mapDB.getLayerInfo(mapApiForm.layer);

			// 履歴レイヤの場合は、更新すると gid が変化するので、更新時に指定した time_from から gid を取得する。
			long gid = 0;
			if(LayerInfo.TimeSeriesType.HISTORY==layerInfo.timeSeriesType) {
				Timestamp time = new Timestamp(TimeUtil.newDate().getTime());
				gid = ExMapDB.getHistoryFeatureId(mapApiForm.layer, mapApiForm.fid, new Date[]{time});
			}

			// 削除処理
			mapService.deleteFeature(userInfo, layerInfo, mapApiForm.fid);

			// UNDO用に情報を取得
			MapmasterInfo mastermap = mapmasterInfoService.findByLocalgovInfoId(loginDataDto.getLocalgovinfoid());
			TracktableInfo ttbl = tracktableInfoService.findByTrackDataIdAndTablename(loginDataDto.getTrackdataid(), mapApiForm.layer);
			TablemasterInfo master = null;
			if (ttbl == null) {//平常時
				master = tablemasterInfoService.findByMapmasterInfoIdAndLayerId(mastermap.id, mapApiForm.layer);
				if (master == null) throw new ServiceException(lang.__("Registration not completed."));
			}
			else {
				master = tablemasterInfoService.findById(ttbl.tablemasterinfoid);
			}

			// X-ICS同期
			sip4dZipMicroService.export(loginDataDto, master.id, mapApiForm.fid, new Vector(), new Vector());

			//UNDO情報をセッションに保存する
			setUndo(master.id, mapApiForm.layer, mapApiForm.fid, gid, UndoDto.DELETE);

		} catch (Exception e) {
			logger.error(loginDataDto.logInfo(), e);
		}
		return null;
	}

	/**
	 * eコミマップの登録情報を矩形で検索してJSONで取得します.
	 * eMapContents.jsp に対応しています.
	 * 参照系のためCSRF対策不要
	 * @return String
	 * @throws Exception
	 */
	@org.springframework.web.bind.annotation.RequestMapping(value="/page/map/ecommap/contents/bbox", method=org.springframework.web.bind.annotation.RequestMethod.GET)
	@ResponseBody
	public String eMapContents(Map<String,Object>model, @Valid @ModelAttribute MapApiForm mapApiForm) throws Exception {

		// TODO: 認証

		// ruleパラメータがあれば検索クエリMapを取得する
		Map<String, String> sldFilterQueryMap = null;
		if(StringUtil.isNotEmpty(mapApiForm.rule)) {
			try {
				HashMap<String, HashSet<String>> ruleVisible = mapApiForm.ruleVisible();
				StyledLayerDescriptor sld = SLDServlet.getSld(mapApiForm.cid, mapApiForm.mid, mapApiForm.getLayersArray(), mapApiForm.getStylesArray(), ruleVisible, /*pageRate*/1.0f, /*iconRate*/1.0f, /*lineRate*/1.0f, /*textRate*/1.0f, /*iconMaxSize*/0);
				sldFilterQueryMap = SLDServlet2.getSLDFilterQueryMap(sld);
				logger.debug(sldFilterQueryMap);
			} catch(Exception e) {
				logger.error(e.getMessage(), e);
			}
		}

		List<JSONArray> results = new ArrayList<>();

		// レイヤ個別の時間指定
		// ※本来は eコミマップの関数の方で対応すべきだが、未対応なので検索を分割して結果をマージする。
		List<String> layers = new LinkedList<String>(Arrays.asList(mapApiForm.getLayersArray()));
		mapApiForm.layertime("");
		if(mapApiForm.layertimesMap!=null) {
			Set<String> layertimeLayerIds = mapApiForm.layertimesMap.keySet();
			for(String layertimeLayerId : layertimeLayerIds) {
				JSONArray json = mapService.getEMapContents(
						session,
						mapApiForm.mid,
						new String[]{layertimeLayerId},
						mapApiForm.getBboxDoubleArray(),
						mapApiForm.limit,
						mapApiForm.offset,
						mapApiForm.getTimeParams(layertimeLayerId),
						sldFilterQueryMap
				);
				results.add(json);
			}
			layers.removeAll(layertimeLayerIds);
		}

		// 通常の検索
		if(0<layers.size()) {
			JSONArray json = mapService.getEMapContents(
					session,
					mapApiForm.mid,
					layers.toArray(new String[layers.size()]),
					mapApiForm.getBboxDoubleArray(),
					mapApiForm.limit,
					mapApiForm.offset,
					mapApiForm.getTimeParams(),
					sldFilterQueryMap
			);
			results.add(json);
		}

		JSONArray json = null;
		if(results.size()==1) json = results.get(0);
		// 複数検索の場合は結果をマージする
		// ※offset はどの検索のものか不明になるので、利用できなくなる
		else {
			// [
			//    [2,10,0],
			//    [
			//         ["c9233",36,[141.891585326036,39.2783754744925,0],[["attr0","名称","82",12]],[],[0,0,null,"2014-04-24 20:43:50.504617",1,"システム管理者","2016-12-22 14:32:25.583356","2016-12-22 14:32:25.0",null]],
			//         ["c9256",102,[141.891190844171,39.2769860163112,26.011112213134766],[["attr0","名称","4",12]],[],[0,0,null,"2014-03-11 09:42:31.563211",1,"システム管理者","2016-12-26 15:35:40.184399","2016-12-26 06:35:40.265",null]]]
			//    ]

			// キーを distance にして、距離順 Map を生成
			long total = 0;
			long limit = 0;
			long offset = 0;
			TreeMap<Double, JSONArray> mix = new TreeMap<>();
			for(JSONArray result : results) {
				JSONArray countJson = result.getJSONArray(0);
				total += countJson.getLong(0); // 足し算
				limit = countJson.getLong(1);
				offset = countJson.getLong(2); // とりあえず代入

				JSONArray featureResults = result.getJSONArray(1);
				for(int idx=0; idx<featureResults.length(); idx++) {
					JSONArray featureResult = featureResults.getJSONArray(idx);
					//int frIdx = 0;
					//String layerId = featureResult.getString(frIdx++);
					//String featureId = featureResult.getString(frIdx++);
					JSONArray geomArray = featureResult.getJSONArray(2);
					double distance = geomArray.getDouble(geomArray.length()-1); // 最後が distance
					mix.put(distance, featureResult);
				}
			}

			// 距離順でJSONを生成
			json = new JSONArray();
			// count
			JSONArray countJson = new JSONArray();
			countJson.put(total);
			countJson.put(limit);
			countJson.put(offset);
			json.put(countJson);
			// feature results
			JSONArray featureResults = new JSONArray();
			for(Map.Entry<Double, JSONArray> entry : mix.entrySet()) {
				JSONArray featureResult = entry.getValue();
				featureResults.put(featureResult);
			}
			json.put(featureResults);
		}

		// 出力の準備
		response.setContentType("application/json");
		response.setCharacterEncoding("UTF-8");
		//PrintWriter out = response.getWriter();
		//out.print(json.toString());

		return json.toString();
	}

	/**
	 * 属性情報をJSONで取得します.
	 * @return String
	 */
	@org.springframework.web.bind.annotation.RequestMapping("/page/map/ecommap/attrInfo")
	@ResponseBody
	public String attrInfo(Map<String,Object>model, @Valid @ModelAttribute MapApiForm mapApiForm) {
		//TODO: validateAttrInfo
		// TODO: 認証
		try {
			JSONObject json = mapService.getAttrInfo(mapApiForm.layer);

			// 出力の準備
			response.setContentType("application/json");
			response.setCharacterEncoding("UTF-8");
			//PrintWriter out = response.getWriter();
			if(json!=null) {
				// マスタレイヤ情報を取得
				TablemasterInfo master = null;
				String realLayerId = ExMapDB.convertLayerIdByPubview(mapApiForm.layer, false); // 公開ビューレイヤIDの場合は _pub を外して実レイヤIDにする
				if(loginDataDto.getTrackdataid()==0L) {
					master =  tablemasterInfoService.findByLayerId(realLayerId);
				}
				else {
					// 災害マップのレイヤIDから取得
					master = tracktableInfoService.findByLayerId(realLayerId).get(0).tablemasterInfo;
				}

				//out.print(json.toString());
				// 入力者名を追加
				json.put("registernamecolumn", master.registernamecolumn);
				// 管理番号の自動附番
				json.put("controlnumbercolumn", master.controlnumbercolumn);
				return json.toString();
			}
			else {
				json = new JSONObject();
				json.put("error", lang.__("Attribute info of layer ID ({0}) is not found.", mapApiForm.layer));
				//out.print(json);
				return json.toString();
			}
		//} catch (IOException e) {
		//	logger.error(loginDataDto.logInfo(), e);
		} catch (JSONException e) {
			logger.error(loginDataDto.logInfo(), e);
		}

		return null;
	}

	/**
	 * 指定レイヤの最終更新日時をJSONで取得します.
	 * @return JSONレスポンス
	 */
	@org.springframework.web.bind.annotation.RequestMapping("/page/map/ecommap/updatetime")
	@ResponseBody
	public String layerLastUpdateTime(Map<String,Object>model, @Valid @ModelAttribute MapApiForm mapApiForm) {
		try {
			String layerId = mapApiForm.layer;
			String updatecolumn = null;
			if(mapApiForm.attrIds!=null&&mapApiForm.attrIds.size()>0)
				updatecolumn = mapApiForm.attrIds.get(0);
			Timestamp lasttime = tableService.getEcomDataLastUpdateTime(layerId, updatecolumn, mapApiForm.getTimeParams());
			String updatetime = getUpdateTimeBy(lasttime);

			JSONObject json = new JSONObject();
			// 指定レイヤ
			json.put("layerId", layerId);
			// 最終更新日時の属性ID
			json.put("updatecolumn", updatecolumn);
			// 指定時間パラメータ
			json.put("time", mapApiForm.time);
			// その時点での最終更新日時
			json.put("updateTime", updatetime);


			// 出力の準備
			response.setContentType("application/json");
			response.setCharacterEncoding("UTF-8");
			//PrintWriter out = response.getWriter();
			//out.print(json.toString());
			return json.toString();
		} catch(Exception e) {
			logger.error(loginDataDto.logInfo(), e);
		}
		return null;

	}

	/**
	 * eコミマップのWFSに代理で問い合わせる.
	 * rev1392 以降のeコミマップでのみ動作する.
	 * それ以前は WFS:GetFeature が GETのみの対応のため、
	 * WFSProxyServlet の POST に GetFeature の処理を追記する必要がある。
	 * (getWFSLayerId関数 が NullPointerException になるので
	 * nodeListが長さ0の場合はnullを返すように修正する)
	 * @return String
	 */
	@org.springframework.web.bind.annotation.RequestMapping(value="/page/map/ecommap/wfsProxy"/*, method = RequestMethod.POST OpenLayersがGETでリクエストするため*/)
	public ResponseEntity<byte[]> wfsProxy(){
		try {
			String body = IOUtils.toString(request.getInputStream(), request.getCharacterEncoding());
			String url = request.getParameter("url");
			String metadataId = request.getParameter("metadataid");
			String authorizationHeader = "";
			System.out.println("url: "+url);
			metadataId = metadataId == null ? "" : metadataId;
			if(session.getAttribute("Externalmapdatainfoid_" + loginDataDto.getLocalgovinfoid() + "_" + metadataId) != null){
				authorizationHeader = (String)session.getAttribute("Externalmapdatainfoid_" + loginDataDto.getLocalgovinfoid() + "_" + metadataId);
			}
			// TODO: ローカルのGeoServerへのリクエストならユーザ認証する
			// プロキシする
			String method = request.getMethod();
			String contentType = "application/xml; charset=UTF-8";
			boolean useCaches = false;
			try {
				String postData = body;
				HttpURLConnection http = HttpUtil.httpProxy(url, method,
						contentType, postData, useCaches, authorizationHeader);
				InputStream is = null;
				logger.debug(http.getResponseCode()+" "+url);
				if(http.getResponseCode()<400) {
					is = http.getInputStream();
				} else {
					is = http.getErrorStream();
				}

				// レスポンスのMIMEタイプを設定する
				//response.setContentType(http.getContentType());
				//response.setCharacterEncoding(http.getContentEncoding());
		    	final HttpHeaders headers= new HttpHeaders();
				headers.setContentType(MediaType.parseMediaType(http.getContentType()));

				//PrintWriter writer = response.getWriter();
				//writer.write(IOUtils.toString(is, http.getContentEncoding()));

				// SaigaiTaskのサーバのGeoServerにリクエストして 404 Not Found の場合は警告を出す.
				if(http.getResponseCode()==404) {
					ResourceBundle pathBundle = ResourceBundle.getBundle("PathInfo", Locale.getDefault());
					String localRootURL = pathBundle.getString("LOCAL_ROOT_URL");
					if(url.startsWith(localRootURL)) {
						String msg = url + " : http 404 Not Found.";
						msg += lang.__("In case not to open port, you should set GEOSERVER_WFS in PathInfo.properties to \"http://localhost:port number/geoserver/wfs?\".");
						logger.warn(msg);
					}
				}

				return new ResponseEntity<byte[]>(IOUtils.toByteArray(is), headers, HttpStatus.OK);

			} catch (Exception e) {
				logger.error(loginDataDto.logInfo(), e);
			}
		} catch (IOException e) {
			logger.error(loginDataDto.logInfo(), e);
		}

		return null;
	}

	/**
	 * 指定レイヤのSLDをHTTPレスポンスする
	 * @return null(フォワードしない)
	 */
	@org.springframework.web.bind.annotation.RequestMapping("/page/map/ecommap/sld")
	@ResponseBody
	public String sld(){
		try {
			String mid = request.getParameter("mid");
			Long mapId = Long.parseLong(mid);
			String layerId = request.getParameter("layer");
			String sld = mapService.getSld(mapId, layerId);

			// レスポンスのMIMEタイプを設定する
			response.setContentType("text/xml");
			response.setCharacterEncoding("UTF-8");
			response.setContentLength(sld.getBytes("UTF-8").length);
			IOUtils.write(sld, response.getOutputStream(), "UTF-8");
		} catch (FileNotFoundException e) {
			logger.error(loginDataDto.logInfo(), e);
		} catch (IOException e) {
			logger.error(loginDataDto.logInfo(), e);
		} catch (Exception e) {
			logger.error(loginDataDto.logInfo(), e);
		}
		return null;
	}

	/**
	 * 災害用レイヤIDを指定してメタデータを更新する.
	 * 地図ページのフィーチャ更新時に呼ばれる.
	 * @return null(フォワードしない)
	 */
	@org.springframework.web.bind.annotation.RequestMapping("/page/map/updatemetadata")
	@ResponseBody
	public String updatemetadata(Map<String,Object>model, @Valid @ModelAttribute MapApiForm mapApiForm){
		long trackmapinfoid = 0;
		if(loginDataDto!=null && loginDataDto.getTrackdataid()!=0L) {
			TrackData trackData = trackDataService.findById(loginDataDto.getTrackdataid());
			trackmapinfoid = trackData!=null&&trackData.trackmapinfoid!=null ? trackData.trackmapinfoid : 0L;
		}
		String layerId = mapApiForm.layer;
		boolean ret = clearinghouseService.updatemetadataByLayerId(layerId, trackmapinfoid);
		//ResponseUtil.write(""+ret,"text/plain","UTF-8");
		return ""+ret;
		//return null;
	}

	/**
	 * 凡例別の表示切替のチェック状態のセッション保存
	 * @return なし
	 */
	@org.springframework.web.bind.annotation.RequestMapping(value="/page/map/sessionSLDRule", method=org.springframework.web.bind.annotation.RequestMethod.POST)
	@ResponseBody
	public String sessionSLDRule(Map<String,Object>model, @Valid @ModelAttribute MapApiForm mapApiForm) {

		// ruleMap
		Map<String, String> ruleMap = loginDataDto.getRuleMap();
		if(ruleMap==null) {
			loginDataDto.setRuleMap(new HashMap<>());
			ruleMap = loginDataDto.getRuleMap();
		}

		// set state
		if(StringUtil.isNotEmpty(mapApiForm.rule)) {
			for(String layerRule : mapApiForm.rule.split(",")) {
				String[] ruleElems = layerRule.split(":");
				if(0<ruleElems.length) {
					// 最初の要素がレイヤID
					String ruleLayerId = ruleElems[0];
					ruleMap.put(ruleLayerId, layerRule);
				}
			}
		}

		// clearrule
		if(StringUtil.isNotEmpty(mapApiForm.clearrule)) {
			for(String layerId : mapApiForm.clearrule.split(",")) {
				ruleMap.remove(layerId);
			}
		}

		// 凡例の表示状態をサブタスク単位で維持するようにする
		long menutaskinfoid = FormUtils.getLongParameter(request, "menutaskinfoid");
		if(0<menutaskinfoid) {
			String key = "menutaskinfoid"+menutaskinfoid;

			// 凡例の表示チェックボックス
			String param = 	request.getParameter("nondispJSON");
			if(StringUtil.isNotEmpty(param)) {
				try {
					JSONObject json = new JSONObject(param);
					if(0<json.length()) {
						// セッションに保存されたデータを用意する
						org.json.JSONObject layerandback = loginDataDto.getLayerandback();
						if(layerandback==null) {
							layerandback = new org.json.JSONObject();
							loginDataDto.setLayerandback(layerandback);
						}
						if(!layerandback.has(key)) layerandback.put(key, new org.json.JSONObject());
						org.json.JSONObject sessionJSON = (org.json.JSONObject) layerandback.get(key);

						// ユーザから送られた状態で上書き保存する
						@SuppressWarnings("unchecked")
						Iterator<String> it = json.keys();
						while(it.hasNext()) {
							String layerId = it.next();
							boolean nondisp = json.getBoolean(layerId);
							// 公開のみ表示の場合、公開ビューレイヤIDになっているので実レイヤIDに戻す
							layerId = ExMapDB.convertLayerIdByPubview(layerId, false);
							// 実レイヤIDで保存する
							sessionJSON.put(layerId, nondisp);
						}
					}
				} catch(Exception e) {
					logger.error("failed to save nondispJSON", e);
				}
			}
			// 凡例の折り畳み状態
			param =	request.getParameter("expandedJSON");
			if(StringUtil.isNotEmpty(param)) {
				try {
					JSONObject json = new JSONObject(param);
					if(0<json.length()) {
						// セッションに保存されたデータを用意する
						org.json.JSONObject expandedlayers = loginDataDto.getExpandedlayers();
						if(expandedlayers==null) {
							expandedlayers = new org.json.JSONObject();
							loginDataDto.setExpandedlayers(expandedlayers);
						}
						if(!expandedlayers.has(key)) expandedlayers.put(key, new org.json.JSONObject());
						org.json.JSONObject sessionJSON = (org.json.JSONObject) expandedlayers.get(key);

						// ユーザから送られた状態で上書き保存する
						@SuppressWarnings("unchecked")
						Iterator<String> it = json.keys();
						while(it.hasNext()) {
							String layerId = it.next();
							boolean expanded = json.getBoolean(layerId);
							// 公開のみ表示の場合、公開ビューレイヤIDになっているので実レイヤIDに戻す
							layerId = ExMapDB.convertLayerIdByPubview(layerId, false);
							// 実レイヤIDで保存する
							sessionJSON.put(layerId, expanded);
						}
					}
				} catch(Exception e) {
					logger.error("failed to save expandedJSON", e);
				}
			}
		}

		return null;
	}

	/**
	 * 外部地図をメニュー別でセッションで管理する.
	 * @return null(フォワードしない)
	 */
	@org.springframework.web.bind.annotation.RequestMapping(value="/page/map/sessionMetadata", method = RequestMethod.POST)
	@ResponseBody
	public String sessionMetadata(Map<String,Object>model, @Valid @ModelAttribute MapApiForm mapApiForm) {
		boolean success = false;
		String errorMsg = null;
		try{
			boolean isTraining = false;
			if(loginDataDto.getTrackdataid()!=0L) {
				TrackData trackData = trackDataService.findById(loginDataDto.getTrackdataid());
				isTraining = trackData!=null&&trackData.trainingplandataid!=null && trackData.trainingplandataid > 0;
			}

			//net.sf.json.JSONArray records = mapApiForm.records;
			//org.json.JSONArray records = (org.json.JSONArray)net.sf.json.JSONSerializer.toJSON(mapApiForm.records);
			org.json.JSONArray records = new JSONArray(mapApiForm.records);

			if(records.length()==1) {
				// net.sf.json.JSONArray の場合、配列が2重になってしまうことがあるので、
				// 2重になってたら外す
				Object first = records.get(0);
				if(first instanceof org.json.JSONArray) {
					records = (org.json.JSONArray) first;
				}
			}
			// net.sf.json.JSONObject sessionMetadatas = isTraining ? loginDataDto.getTrainingsessionMetadatas() : loginDataDto.getSessionMetadatas();
			org.json.JSONObject sessionMetadatas = isTraining ? sessionmetadataDataService.getTrainingsessionMetadatas() : sessionmetadataDataService.getSessionMetadatas();
			ISO8601Formatter formatter = new ISO8601Formatter();
			String userUpdateTime = formatter.format(new Date());
			for(int i=0; i<records.length(); i++) {
				try {
					org.json.JSONObject record =  records.getJSONObject(i);
					// eコミマップのレイヤ
					if(record.has("layerId")) {
						Long menuinfoid = record.getLong("menuinfoid");
						String layerId = record.getString("layerId");
						String state = record.getString("state");
						if(state.equals("update")) {

							// 透明度
							Double layeropacity = null;
							if(record.has("layeropacity")) {
								layeropacity = record.getDouble("layeropacity");
							}

							// 対象レイヤを検索してアップデート
							List<MapreferencelayerInfo> mapreferencelayerInfos = mapreferencelayerInfoService.findByMenuidAndLayerid(menuinfoid, layerId);
							for(MapreferencelayerInfo mapreferencelayerInfo : mapreferencelayerInfos) {
								if(!layeropacity.equals(mapreferencelayerInfo.layeropacity)) {
									mapreferencelayerInfo.layeropacity = layeropacity;
									mapreferencelayerInfoService.update(mapreferencelayerInfo);
								}
							}
						}
					}
					// 外部地図
					else {
						// セッションに保存された外部地図レイヤか
						boolean sessionExternalMapLayer = true;
						if(record.has("sessionExternalMapLayer")) sessionExternalMapLayer = record.getBoolean("sessionExternalMapLayer");
						if(sessionExternalMapLayer){
							Long menuinfoid = record.getLong("menuinfoid");
							String metadataid = record.getString("metadataid");
							String ckanresourceid = record.has("ckanresourceid") ? record.getString("ckanresourceid") : null;
							String sessionRecordsKey = metadataid + (StringUtil.isNotEmpty(ckanresourceid) ? "["+ckanresourceid+"]" : "");
							String state = record.getString("state");
							if(state.equals("update")) {
								// 更新の場合は userUpdateTime は変えない（凡例の表示順が変わってしまうため）
								// 更新先のキーを取得
								List<String> keys = new ArrayList<String>();
								keys.add(String.valueOf(menuinfoid)); // この地図に追加したレコードを取得
								keys.add("all"); // すべての地図に追加したレコードを取得
								for(String key : keys) {
									if(sessionMetadatas.has(key)) {
										org.json.JSONObject sessionRecords = sessionMetadatas.getJSONObject(key);
										if(sessionRecords.has(sessionRecordsKey)) {
											org.json.JSONObject sessionRecord = sessionRecords.getJSONObject(sessionRecordsKey);
											// 透過度を更新
											String recordKey = "layeropacity";
											if(record.has(recordKey)) {
												sessionRecord.put(recordKey, record.get(recordKey));
											}
											// 更新
											sessionRecords.put(sessionRecordsKey, sessionRecord);
											// 更新できればそこで終了
											break;
										}
									}
								}
							}
							else {
								record.put("userUpdateTime", userUpdateTime); // ユーザ操作日時を記録
								// 追加先のキーを取得
								String key = String.valueOf(menuinfoid);
								if("add-all".equals(state) || "add-map".equals(state) || "remove-map".equals(state)) key = "all"; // 全ての地図に追加の場合は、メニューIDではなく、allに追加する
								// なければ作成
								if(sessionMetadatas.has(key)==false) {
									sessionMetadatas.put(key, new org.json.JSONObject());
								}
								org.json.JSONObject sessionRecords = sessionMetadatas.getJSONObject(key);
								// 更新
								sessionRecords.put(sessionRecordsKey, record);
								// すべてに追加時に削除レコードがあるメニューには追加されないので、削除レコードを消しておく
								if("add-all".equals(state) || "add-map".equals(state) || "remove-map".equals(state)) {
									try {
										Iterator<?> it = sessionMetadatas.keys();
										while(it.hasNext()) {
											key = (String) it.next();
											if(key.equals("all")) continue;
											// メニューごとの設定は削除しておく（removeもaddも）
											// 余計なデータが溜まらないように add もついでに削除する
											sessionRecords = sessionMetadatas.getJSONObject(key);
											if(sessionRecords.has(sessionRecordsKey)) {
												sessionRecords.remove(sessionRecordsKey);
											}
										}
									} catch(Exception e) {
										// do nothing
									}
								}
							}
						} else {
							externalmapdataInfoService.setLayeropacity(record.getString("metadataid"), record.getDouble("layeropacity"));
						}
					}
				} catch (org.json.JSONException e) {
					logger.error(loginDataDto.logInfo(), e);
				}
			}

			// DB に保存する
			if (isTraining)
				sessionmetadataDataService.setTrainingsessionMetadatas(sessionMetadatas);
			else
				sessionmetadataDataService.setSessionMetadatas(sessionMetadatas);
			logger.debug(sessionMetadatas);

			success = true;
		}catch(Exception e){
			logger.error(e.getMessage(), e);
			success = false;
			errorMsg = e.getMessage();
		}

		try {
			JSONObject ret = new JSONObject();
			ret.put("success", success);
			ret.put("info", errorMsg);

			// 出力の準備
			// application/json で返しても、なぜか<pre>が付いてしまい、JSONで出力できない。
			// uncaught exception: You're trying to decode an invalid JSON String: <pre>{"success":true,"errorCode":-1,"error":""}</pre>
			// そのため、text/htmlで送信する
			response.setContentType("text/html");
			response.setCharacterEncoding("UTF-8");
			//PrintWriter out = response.getWriter();
			//out.print( ret.toString() );
			return ret.toString();
		} catch (JSONException e1) {
			e1.printStackTrace();
		//} catch (IOException e1) {
		//	e1.printStackTrace();
		}

		return null;

	}

	/* *
	 * エラーメッセージ出力
	 * @return null(フォワードしない)
	 * /
	@org.springframework.web.bind.annotation.RequestMapping("/page/map/ecommap/error")
	@ResponseBody
	public String error() {
		String errorMsg = null;
		SizeLimitExceededException e = (SizeLimitExceededException) request.getAttribute(S2MultipartRequestHandler.SIZE_EXCEPTION_KEY);
		if (e != null) {
			NumberFormat format = NumberFormat.getInstance();
			format.setMaximumFractionDigits(2);
			String limit  = format.format((double)e.getPermittedSize()/1024/1024)+"MB";
			String actual = format.format((double)e.getActualSize()/1024/1024)+"MB";
			errorMsg = lang.__("File upload size ({0}) exceed limit ({1}).", actual, limit);
		}

		try {
			JSONObject ret = new JSONObject();
			ret.put("success", false);
			ret.put("info", errorMsg);

			// 出力の準備
			// application/json で返しても、なぜか<pre>が付いてしまい、JSONで出力できない。
			// uncaught exception: You're trying to decode an invalid JSON String: <pre>{"success":true,"errorCode":-1,"error":""}</pre>
			// そのため、text/htmlで送信する
			response.setContentType("text/html");
			response.setCharacterEncoding("UTF-8");
			//PrintWriter out = response.getWriter();
			//out.print( ret.toString() );
			return ret.toString();
		} catch (JSONException e1) {
			e1.printStackTrace();
		//} catch (IOException e1) {
		//	e1.printStackTrace();
		}

		// JSON形式に不要な preタグ等を出さないようにする
		request.setAttribute("org.apache.struts.action.ERROR", null);
		request.setAttribute("org.apache.struts.action.MESSAGE", null);

		return null;
	}*/

	/**
	 * 指定したジオメトリをレイヤで切り出します.
	 * @return null(フォワードしない)
	 */
	@org.springframework.web.bind.annotation.RequestMapping(value="/page/map/intersection", produces="application/json")
	@ResponseBody
	public ResponseEntity<String> intersection(Map<String,Object>model, @Valid @ModelAttribute MapApiForm mapApiForm) {
		final HttpHeaders httpHeaders= new HttpHeaders();
		httpHeaders.setContentType(MediaType.APPLICATION_JSON_UTF8);

		// TODO: 認証
		try{
			// 切り出されるジオメトリのWKT
			String wkt = null;
			if(mapApiForm.wkt!=null && 0<mapApiForm.wkt.size()) {
				wkt = mapApiForm.wkt.get(0);
			}
			// 切り出しレイヤID
			String intersectLayerId = mapApiForm.layer;

			// 切り出す
			String intersectionWKT = spatialService.intersect(wkt, intersectLayerId);

			// 出力の準備
			JSONObject json = new JSONObject();
			json.put("wkt", intersectionWKT);
			return new ResponseEntity<String>(json.toString(), httpHeaders, HttpStatus.OK);
		}catch(Exception e){
			logger.error(loginDataDto.logInfo(), e);
			throw new ServiceException(e);
		}
	}

	/**
	 * 地図画面の「この場所について」で位置情報やUTMコードを取得する.
	 * @return null(フォワードしない)
	 */
	@org.springframework.web.bind.annotation.RequestMapping(value="/page/map/pointinfo", method = RequestMethod.POST)
	@ResponseBody
	public String pointinfo(){

		JSONArray ary = new JSONArray();
		int w = 250;

		String lat = request.getParameter("lat");
		String lon = request.getParameter("lon");
		if (lat == null || lon == null) return null;
		// CodeQL java/tainted-numeric-cast(#149, #150)対応:
		// 外部入力の経緯度を検証してから使う。NaN/Infinity/範囲外の緯度は 400 を返す。
		// 経度は地図の横方向の繰り返し表示(wrapX)で ±180 を超えて届くことがあるため、-180〜180 に正規化する。
		double dlon = normalizeLongitude(parseCoordinate(lon));
		double dlat = parseCoordinate(lat);
		if (dlat < -90.0 || dlat > 90.0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid coordinate");
		}

		//住所
		String geocoderType = Config.getGeocoder();
		boolean isGoogleGeocoder = geocoderType!=null && geocoderType.toUpperCase().equals("GOOGLE");
		if(isGoogleGeocoder) {
			try {
				//Geocoder geocoder = new Geocoder();
				Geocoder geocoder = null;
                // 無償プランのAPIキー
				String googleApiKey = jp.ecom_plat.map.db.MapDB.getMapDB().getOption("GOOGLE_API_KEY");
				if(StringUtil.isNotEmpty(googleApiKey)) geocoder = new Geocoder(googleApiKey);
                // 有償プランのクライアントID
				String googleClientId = jp.ecom_plat.map.db.MapDB.getMapDB().getOption("GOOGLE_CLIENT_ID");
				String googlePrivateKey = jp.ecom_plat.map.db.MapDB.getMapDB().getOption("GOOGLE_PRIVATE_KEY");
                if(StringUtil.isNotEmpty(googleClientId) && StringUtil.isNotEmpty(googlePrivateKey)) {
    				geocoder = new Geocoder(googleClientId, googlePrivateKey);
                }

                if(geocoder!=null) {
                    LatLng latlon = new LatLng();
    				latlon.setLat(new BigDecimal(dlat));
    				latlon.setLng(new BigDecimal(dlon));
    				GeocoderRequest geocoderRequest = new GeocoderRequestBuilder().setLocation(latlon).setLanguage("ja").getGeocoderRequest();
    				GeocodeResponse geocoderResponse = geocoder.geocode(geocoderRequest);
    				List<GeocoderResult> reslist = geocoderResponse.getResults();
    				if (reslist.size() > 0) {
    					GeocoderResult res = reslist.get(0);
    					String addr = res.getFormattedAddress();
    					if (addr != null) {
    						if (addr.indexOf(',') > 0)
    							addr = addr.substring(addr.indexOf(',')+1).trim();
    						JSONObject jobj = pointinfoJSON(lang.__("Address"), w, addr);
    						ary.put(jobj);
    					}
    				}
                }
			} catch (Exception e) {
				logger.error(loginDataDto.logInfo(), e);
			}
		}

		//座標
		try {
			DecimalFormat df = new DecimalFormat("0.00000");
			String xy = df.format(dlon)+","+ df.format(dlat);
			if (!loginDataDto.getLocalgovInfo().coordinatedecimal) {//60進法で表示
				df = new DecimalFormat("0.0");
				xy = toDms(dlon, df)+" "+toDms(dlat, df);
			}
			JSONObject jobj = pointinfoJSON(lang.__("Coordinates<!--2-->"), w, xy);
			ary.put(jobj);
		} catch (Exception e) {
			logger.error(loginDataDto.logInfo(), e);
		}
		// 入力文字列をそのまま連結せず、検証済みの数値から WKT を組み立てる
		String wkt = "POINT("+BigDecimal.valueOf(dlon).toPlainString()+" "+BigDecimal.valueOf(dlat).toPlainString()+")";
		//グリッド
		try {
			// 17/07/25 自衛隊は３ケタまでしか使わないので4桁を3桁に変更
			// 2021/08 ４桁に変更
			String mgrs = tableService.getCoordinate(wkt, true, 4);
			JSONObject jobj = pointinfoJSON(lang.__("Grid"), w, mgrs);
			ary.put(jobj);
		} catch (Exception e) {
			logger.error(loginDataDto.logInfo(), e);
		}


		//try {
			response.setContentType("application/json");
			response.setCharacterEncoding("UTF-8");
			//PrintWriter out = response.getWriter();
			//out.print(ary.toString());

			return ary.toString();
		//} catch (IOException e) {
		//	logger.error(loginDataDto.logInfo(), e);
		//	throw new ServiceException(e);
		//}

		//return null;
	}

	/**
	 * 経度・緯度の文字列を数値に変換する.
	 * 数値でない値、NaN、Infinity は 400(Bad Request)とする。
	 * 例外メッセージに入力値は含めない。
	 * @param value 経度または緯度の文字列
	 * @return 有限の double 値
	 */
	static double parseCoordinate(String value) {
		double d;
		try {
			d = Double.parseDouble(value);
		} catch (NumberFormatException e) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid coordinate");
		}
		if (Double.isNaN(d) || Double.isInfinite(d)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid coordinate");
		}
		return d;
	}

	/**
	 * 経度を -180〜180 の範囲に正規化する.
	 * 範囲内の値はそのまま返す。
	 * @param lon 有限の経度
	 * @return 正規化した経度
	 */
	static double normalizeLongitude(double lon) {
		if (-180.0 <= lon && lon <= 180.0) return lon;
		double n = ((lon + 180.0) % 360.0 + 360.0) % 360.0 - 180.0;
		return n;
	}

	/**
	 * 度(10進)を度分秒(60進)の文字列にする.
	 * 正の値は従来と同じ表示になる。負の値は符号を先頭にだけ付ける(例: -139°30'0.0)。
	 * @param deg 経度または緯度(-180〜180)
	 * @param df 秒の書式
	 * @return 度分秒の文字列
	 */
	static String toDms(double deg, DecimalFormat df) {
		double a = Math.abs(deg);
		// int へ縮小する前に範囲を確認する(NaN もここで弾く)
		if (Double.isNaN(a) || a > 180.0) {
			throw new IllegalArgumentException("coordinate out of range");
		}
		int d = (int) a;
		int m = (int) ((a - d) * 60);
		String s = df.format(((a - d) * 60 - m) * 60);
		return (deg < 0 ? "-" : "") + d + "°" + m + "'" + s;
	}

	/**
	 * 位置情報JSONを生成する.
	 * @param name 名称
	 * @param w
	 * @param value
	 * @return 位置情報JSON
	 * @throws JSONException
	 */
	public JSONObject pointinfoJSON(String name, int w, String value) throws JSONException {
		JSONObject jobj = new JSONObject();
		jobj.put("fieldLabel", name);
		jobj.put("width", w);
		jobj.put("value", value);

		return jobj;
	}

	/**
	 * MGRSコードから経緯度を取得する
	 * @return null(フォワードしない)
	 */
	@org.springframework.web.bind.annotation.RequestMapping("/page/map/mgrs2lonlat")
	@ResponseBody
	public String mgrs2lonlat(Map<String,Object>model, @Valid @ModelAttribute MapApiForm mapApiForm) {
		JSONObject json = new JSONObject();
		if(StringUtil.isNotEmpty(mapApiForm.mgrs)) {
			String mgrs = mapApiForm.mgrs;
			try {
				MGRSCoord mgrs2degCoord = MGRSCoord.fromString(mgrs, null);
				// LonLat
				json.put("lon", mgrs2degCoord.getLongitude().degrees);
				json.put("lat", mgrs2degCoord.getLatitude().degrees);
				// MGRS code
				json.put("mgrs", mgrs2degCoord.toString());
				if(StringUtil.isNotEmpty(mgrs2degCoord.toString())) {
					try {
						String code = mgrs2degCoord.toString();

						// Grid Zone Designation
						//               (utm )(latBand )
						String regex = "^(\\d+)([A-Za-z])";
						Pattern pattern = Pattern.compile(regex);
						Matcher matcher = pattern.matcher(code);
						if(matcher.find()) {
							//String utmZone = matcher.group(1);    // UTMグリッドのゾーン番号
							//String utmLatBand = matcher.group(2); // UTMグリッドの横線
							code = matcher.replaceFirst(""); // 抽出部分を削除

							if(StringUtil.isNotEmpty(code)) {
								// 100km Grid Square ID
								regex = "^([A-Za-z])([A-Za-z])";
								pattern = Pattern.compile(regex);
								matcher = pattern.matcher(code);
								if(matcher.find()) {
									//String utm100kmLonBand = matcher.group(1); // Lon Band
									//String utm100kmLatBand = matcher.group(2); // Lat Band
									code = matcher.replaceFirst(""); // 抽出部分を削除
									int digits = 0;

									if(StringUtil.isNotEmpty(code)) {
										// Numerical location
										String numericalLocation = code; // easting + northing
										if(StringUtil.isNotEmpty(numericalLocation)) {
											// 長さが偶数かどうか
											if(numericalLocation.length()%2!=0) {
												logger.warn(lang.__("The length of MGRS code numerical location is odd. ") + " \""+numericalLocation+"\"");
											}
											else {
												digits = numericalLocation.length()/2;
											}
										}
									}

									json.put("mgrs_digits", digits);
								}
							}
						}
					} catch(Exception e) {
						logger.warn(lang.__("Failed to judge digits of MGRS code. MGRS: \"{0}\"", mgrs2degCoord.toString()));
					}
				}
			} catch(Exception e) {
				logger.warn(lang.__("Unable to convert MGRS code into coordinates. MGRS: \"{0}\"", mgrs));
			}
		}

		//try {
			// 出力の準備
			//response.setContentType("application/json");
			//response.setCharacterEncoding("UTF-8");
			//PrintWriter out = response.getWriter();
			//out.print(json.toString());
			return json.toString();
		//} catch (IOException e) {
		//	logger.error(loginDataDto.logInfo(), e);
		//}

		//return null;
	}

	/**
	 * UTMの省略表記よりフル表記と経度緯度を求める
	 * @return
	 */
	@org.springframework.web.bind.annotation.RequestMapping("/page/map/utmcheck")
	@ResponseBody
	public String utmcheck(Map<String,Object>model, @Valid @ModelAttribute MapApiForm mapApiForm) {
		MapDB mapDB = MapDB.getMapDB();
		JSONObject json = new JSONObject();
		try {
			json.put("success", false);
			String mgrs = request.getParameter("text");
			String menuid = request.getParameter("menuid");
			String center = request.getParameter("center");
			int nDigits = 4;
			String str = request.getParameter("ndigits");
			if (StringUtil.isNotEmpty(str))
				nDigits = Integer.parseInt(str);
			Angle longitude = null;
			Angle latitude = null;

			MenutableInfo menutableInfo = null;
			if (StringUtil.isNotEmpty(menuid)) {
				List<MenutableInfo> menutableList = menutableInfoService.findByMenuInfoId(Long.valueOf(menuid));
				menutableInfo = menutableList.get(0);
			}

			// 数字のみの場合（省略表記）
			if (mgrs.matches("^[0-9 ]*$")) {

				// 地図の中心の座標を取得
				double centerLon;
				double centerLat ;
				if (center != null) {
					String[] lonlat = center.split(",");
					centerLon = Double.parseDouble(lonlat[0]);
					centerLat = Double.parseDouble(lonlat[1]);
				}
				// 地図の中心座標が得られない場合はマスタマップの中心座標を使用する
				else {
					MapmasterInfo mapmasterInfo = mapmasterInfoService.findById(menutableInfo.tablemasterInfo.mapmasterinfoid);
					LayoutInfo layoutInfo = mapDB.getLayoutInfo(mapmasterInfo.mapid);
					centerLon = (layoutInfo.mapExtent[0] + layoutInfo.mapExtent[2]) * 0.5;
					centerLat = (layoutInfo.mapExtent[1] + layoutInfo.mapExtent[3]) * 0.5;
				}

				// UTM省略表記を２つの数値に分解する
				mgrs = mgrs.replaceAll(" ", "");
				double mgrsX;
				double mgrsY;
				switch (mgrs.length()) {
				case 6:
					mgrsX = Double.parseDouble(mgrs.substring(0, 3)) * 100;
					mgrsY = Double.parseDouble(mgrs.substring(3, 6)) * 100;
					break;
				case 8:
					mgrsX = Double.parseDouble(mgrs.substring(0, 4)) * 10;
					mgrsY = Double.parseDouble(mgrs.substring(4, 8)) * 10;
					break;
				default:
					json.put("msg", lang.__("UTM form incorrect."));
					return json.toString();
				}

				// 地図の中心座標とゾーン番号
				Angle centerLonAngle = Angle.fromDegreesLongitude(centerLon);
				Angle centerLatAngle = Angle.fromDegreesLongitude(centerLat);
				LatLon centerLatLon = new LatLon(centerLatAngle, centerLonAngle);
				int centerZone = (int)(180.0 + centerLon) / 6 + 1;

				// 地図中心に最も近い地点を探す
				Angle minDist = null;
				UTMCoord utmBest = null;
				// ゾーンの境界付近を考慮し、隣接するゾーンを含めて３ゾーンを調べる
				for (int dZone = -1; dZone <= 1; dZone++) {
					// 地図中心の経度緯度を UTM 座標に変換する
					Angle centralMeridian = Angle.fromDegrees(6 * (centerZone + dZone) - 183);
					TMCoord tm = TMCoord.fromLatLon(centerLatAngle, centerLonAngle, null, null, null, Angle.ZERO, centralMeridian, 500000, 0, /*0.9996*/1.0);
					// 地図中心を含む 100km ブロックの左下の座標
					int x = (int)tm.getEasting() / 100000 * 100000;
					int y = (int)tm.getNorthing() / 100000 * 100000;

					// 西東南北に隣接する９ブロックを調べる
					for (int dx = -1; dx <= 1; dx++) {
						for (int dy = -1; dy <= 1; dy++) {
							double easting = x + dx * 100000.0 + mgrsX;
							double northing = y + dy * 100000.0 + mgrsY;
							UTMCoord utm = UTMCoord.fromUTM(centerZone + dZone, AVKey.NORTH, easting, northing);
							// ゾーンが異なる場合は除外
							if (utm.getZone() != (int)(180.0 + utm.getLongitude().getDegrees()) / 6 + 1)
								continue;
							// 地図中心との距離を計算する
							Angle dist = LatLon.greatCircleDistance(centerLatLon, new LatLon(utm.getLatitude(), utm.getLongitude()));
							if (minDist == null || dist.compareTo(minDist) < 0) {
								utmBest = utm;
								minDist = dist;
							}
						}
					}
				}
				longitude = utmBest.getLongitude();
				latitude = utmBest.getLatitude();
			}

			// エリアコードが指定されている場合
			else {
				MGRSCoord mgrsCoord;
				try {
					mgrsCoord = MGRSCoord.fromString(mgrs, null);
				} catch (IllegalArgumentException e) {
					json.put("msg", lang.__("UTM form incorrect."));
					return json.toString();
				}
				longitude = mgrsCoord.getLongitude();
				latitude = mgrsCoord.getLatitude();
			}

			mgrs = MGRSCoord.fromLatLon(latitude, longitude, nDigits).toString();
			json.put("lon", longitude.getDegrees());
			json.put("lat", latitude.getDegrees());
			json.put("utm", mgrs);
			if (menutableInfo != null)
				json.put("geomtype", menutableInfo.tablemasterInfo.geometrytype);
			json.put("success", true);

		} catch (Exception e) {
			try {
				json.put("msg", e.toString());
			} catch (JSONException e1) {
			}
			logger.error("", e);
		}
		return json.toString();
	}

	/**
	 * ランドマークデータ検索機能が有効か無効かをチェックする
	 * @return ランドマークデータ検索機能の有効フラグ
	 */
	@org.springframework.web.bind.annotation.RequestMapping(value="/page/map/landmark/valid", method = RequestMethod.POST)
	@ResponseBody
	public String landmarkValid(){
		try{
			//住所検索機能が有効か
			LandmarkInfo lInfo = landmarkInfoService.findByLocalgovinfoId(loginDataDto.getLocalgovinfoid());

			// 出力の準備
			JSONObject json = new JSONObject();
			response.setContentType("application/json");
			response.setCharacterEncoding("UTF-8");

			//有効
			if(lInfo != null && lInfo.valid){
				json.put("valid", 1);
			}else{
				json.put("valid", 0);
			}

			//結果をjsonで出力
			//PrintWriter out = response.getWriter();
			//out.print(json.toString());

			return json.toString();

		}catch(Exception e){
			logger.error(e.getMessage(), e);
			throw new ServiceException(e);
		}
	}


	/**
	 * 1件のランドマークデータを登録する
	 * @return 登録結果
	 */
	@org.springframework.web.bind.annotation.RequestMapping(value="/page/map/landmark/regist")
	@ResponseBody
	public String landmarkRegist(Map<String,Object>model, @Valid @ModelAttribute MapApiForm mapApiForm){
		try{
			//住所検索機能が有効か
			LandmarkInfo lInfo = landmarkInfoService.findByLocalgovinfoId(loginDataDto.getLocalgovinfoid());

			// 出力の準備
			JSONObject json = new JSONObject();
			response.setContentType("application/json");
			response.setCharacterEncoding("UTF-8");

			//有効
			if(lInfo != null && lInfo.valid){

				//org.json.JSONArray landmarkData = (org.json.JSONArray)net.sf.json.JSONSerializer.toJSON(mapApiForm.landmarkData);
				org.json.JSONArray landmarkData = new JSONArray(mapApiForm.landmarkData);

				if(landmarkData.length()==1) {
					// net.sf.json.JSONArray の場合、配列が2重になってしまうことがあるので、
					// 2重になってたら外す
					Object first = landmarkData.get(0);
					if(first instanceof org.json.JSONArray) {
						landmarkData = (org.json.JSONArray) first;
					}
				}

				String landmark = "";//返り値用

				for(int i=0; i<landmarkData.length(); i++) {
					org.json.JSONObject record = landmarkData.getJSONObject(i);
					landmark = record.getString("landmark");
					double lon = record.getDouble("lon");
					double lat = record.getDouble("lat");

					//重複チェック
					BeanMap conditions = new BeanMap();
					conditions.put(LandmarkDataNames.landmarkinfoid().toString(), lInfo.id);
					conditions.put(LandmarkDataNames.landmark().toString(), landmark);
					if(landmarkDataService.getCount(conditions) > 0) {
						json.put("error", lang.__("Land mark name [{0}] is already registered!", landmark));
						PrintWriter out = response.getWriter();
						out.print(json.toString());
						return null;
					}

					//データセット
					LandmarkData lData = new LandmarkData();
					lData.landmarkinfoid = lInfo.id;
					lData.groupid = loginDataDto.getGroupid();
					lData.landmark = landmark;
					lData.latitude = lat;
					lData.longitude = lon;

					//登録
					landmarkDataService.insert(lData);

				}

				//結果をjsonで出力
				json.put("landmark", landmark);
				//PrintWriter out = response.getWriter();
				//out.print(json.toString());
				return json.toString();

			//無効
			}else{
				//jsonとして何も出力しないとfail（reject）とみなされるが、
				//何かを出力するとdone（resolved）とみなされるので、返り値の扱いに注意
				json.put("error", lang.__("Landmark search function is not enabled."));
				//PrintWriter out = response.getWriter();
				//out.print(json.toString());
				return json.toString();
			}

		}catch(Exception e){
			logger.error(e.getMessage(), e);
			throw new ServiceException(e);
		}
	}

	/**
	 * ランドマークデータを検索する
	 * @return 検索結果
	 */
	@org.springframework.web.bind.annotation.RequestMapping("/page/map/landmark/search")
	@ResponseBody
	public String landmarkSearch(Map<String,Object>model, @Valid @ModelAttribute MapApiForm mapApiForm){
		try{
			//住所検索機能が有効か
			LandmarkInfo lInfo = landmarkInfoService.findByLocalgovinfoId(loginDataDto.getLocalgovinfoid());

			// 出力の準備
			response.setContentType("application/json");
			response.setCharacterEncoding("UTF-8");

			//有効
			if(lInfo != null && lInfo.valid){

				//net.sf.json.JSONArray landmarkData = mapApiForm.landmarkData;
				//org.json.JSONArray landmarkData = (org.json.JSONArray)net.sf.json.JSONSerializer.toJSON(mapApiForm.landmarkData);
				org.json.JSONArray landmarkData = new JSONArray(mapApiForm.landmarkData);

				if(landmarkData.length()==1) {
					// net.sf.json.JSONArray の場合、配列が2重になってしまうことがあるので、
					// 2重になってたら外す
					Object first = landmarkData.get(0);
					if(first instanceof org.json.JSONArray) {
						landmarkData = (org.json.JSONArray) first;
					}
				}

				//結果をjsonArrayで出力
				JSONArray jsonArr = new JSONArray();

				for(int i=0; i<landmarkData.length(); i++) {
					org.json.JSONObject record = landmarkData.getJSONObject(i);

					//データセット
					LandmarkData lData = new LandmarkData();
					lData.landmarkinfoid = lInfo.id;;
					lData.landmark = record.getString("landmark");

					//検索
					List<LandmarkData> dataList = landmarkDataService.findByLandmark(lData);
					//検索された全件を返す
					if(dataList.size()>0){
						for(LandmarkData data : dataList){
							JSONObject json = new JSONObject();
							json.put("landmark", data.landmark);
							json.put("lon", data.longitude.toString());
							json.put("lat", data.latitude.toString());
							jsonArr.put(json);
						}
					//無ければ空のまま
					}else{
					}
				}

				//結果をjsonで出力
				//PrintWriter out = response.getWriter();
				//out.print(jsonArr.toString());
				return jsonArr.toString();

			//無効
			}else{
				//検索時に都度有効でないメッセージが表示されるとおかしいので、無効時には何も表示しない。
				//JSONObject json = new JSONObject();
				//json.put("error", "ランドマーク検索機能が有効になっていません。");
				//PrintWriter out = response.getWriter();
				//out.print(json.toString());

				return null;
			}

		}catch(Exception e){
			logger.error(e.getMessage(), e);
			throw new ServiceException(e);
		}
	}

	/**
	 * wktからグリッドを取得する
	 * @param wkt
	 * @return グリッド
	 */
	@org.springframework.web.bind.annotation.RequestMapping(value="/page/map/getGrid", method = RequestMethod.GET)
	@ResponseBody
	public String getGrid(){

		JSONObject obj = new JSONObject();

		String wkt = request.getParameter("wkt");
		//グリッド
		try {
			String mgrs = tableService.getCoordinate(wkt, true, 3);
			obj.put("wkt", mgrs);
		} catch (Exception e) {
			logger.error(loginDataDto.logInfo(), e);
		}

		response.setContentType("application/json");
		response.setCharacterEncoding("UTF-8");

		return obj.toString();
	}

	/**
	 * レイヤのデータダウンロード
	 * @return
	 */
	@org.springframework.web.bind.annotation.RequestMapping("/page/map/ecommap/contents/report")
	public String report(){
		//long menuid = Long.parseLong(request.getParameter("menuid"));
		String layerId = request.getParameter("layerId");
		MapmasterInfo mapmasterInfo = mapmasterInfoService.findByLocalgovInfoId(loginDataDto.getLocalgovinfoid());
		if(mapmasterInfo!=null) {
			TablemasterInfo tablemasterInfo = tablemasterInfoService.findByMapmasterInfoIdAndLayerId(mapmasterInfo.id, layerId);
			if(tablemasterInfo!=null) {
				//OperationlogInfo logInfo = operationlogInfoService.findByTablemasterInfoId(tablemasterInfo.id);
				TracktableInfo ttbl = tracktableInfoService.findByTrackDataIdAndTablename(loginDataDto.getTrackdataid(), layerId);
				if(ttbl==null) {
					ttbl = new TracktableInfo();
					ttbl.tablemasterinfoid = tablemasterInfo.id;
					ttbl.tablename = layerId;
				}
				//operationlogDataService.operation_log_all(logInfo, Operation.OUTCSV, menuid, ttbl, "gid");
			}
		}
		return "forward:/ReportServlet";
	}

	/**
	 * 指定したジオメトリにbufferをつけて返却します
	 * @return null(フォワードしない)
	 */
	@org.springframework.web.bind.annotation.RequestMapping(value="/page/map/wktbuffer", method=org.springframework.web.bind.annotation.RequestMethod.POST)
	@ResponseBody
	public String wktbuffer(Map<String,Object>model, @Valid @ModelAttribute MapApiForm mapApiForm) {
		// TODO: 認証
		try{
			String wkt = null;
			if(mapApiForm.wkt!=null && 0<mapApiForm.wkt.size()) {
				wkt = mapApiForm.wkt.get(0);
			}
			String bufferWKT = spatialService.buffer(wkt, 2.5);

			// 出力の準備
			response.setContentType("application/json");
			response.setCharacterEncoding("UTF-8");
			PrintWriter out = response.getWriter();
			JSONObject json = new JSONObject();
			json.put("wkt", bufferWKT);
			out.print(json.toString());
		}catch(Exception e){
			logger.error(loginDataDto.logInfo(), e);
			throw new ServiceException(e);
		}
		return null;
	}
}
