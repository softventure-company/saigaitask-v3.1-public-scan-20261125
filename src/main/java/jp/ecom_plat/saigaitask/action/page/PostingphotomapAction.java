package jp.ecom_plat.saigaitask.action.page;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeMap;
import java.util.Vector;

import jakarta.annotation.Resource;
import jakarta.transaction.Status;
import jakarta.transaction.UserTransaction;
import jakarta.validation.Valid;

import org.apache.struts.action.ActionMessage;
import org.apache.struts.action.ActionMessages;
import org.geotools.geometry.jts.JTSFactoryFinder;
import org.geotools.api.style.StyledLayerDescriptor;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.seasar.framework.beans.util.BeanMap;
import jp.ecom_plat.saigaitask.util.SaigaiTaskPropertiesUtil;
import org.seasar.framework.util.StringUtil;
import org.seasar.struts.util.ActionMessagesUtil;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.Polygon;
import org.locationtech.jts.io.ParseException;
import org.locationtech.jts.io.WKTReader;

import jp.ecom_plat.map.db.AttrInfo;
import jp.ecom_plat.map.db.ExMapDB;
import jp.ecom_plat.map.db.FeatureDB;
import jp.ecom_plat.map.db.FeatureResult;
import jp.ecom_plat.map.db.LayerInfo;
import jp.ecom_plat.map.db.MapDB;
import jp.ecom_plat.map.db.UserInfo;
import jp.ecom_plat.map.db.FeatureResult.FileResult;
import jp.ecom_plat.map.db.LayerInfo.TimeSeriesType;
import jp.ecom_plat.map.servlet.SLDServlet;
import jp.ecom_plat.map.servlet.SLDServlet2;
import jp.ecom_plat.saigaitask.action.ServiceException;
import jp.ecom_plat.saigaitask.dto.ListEditDto;
import jp.ecom_plat.saigaitask.entity.db.MaplayerInfo;
import jp.ecom_plat.saigaitask.entity.db.MapmasterInfo;
import jp.ecom_plat.saigaitask.entity.db.MenutableInfo;
import jp.ecom_plat.saigaitask.entity.db.PostingphotolayerData;
import jp.ecom_plat.saigaitask.entity.db.PostingphotolayerInfo;
import jp.ecom_plat.saigaitask.entity.db.TablemasterInfo;
import jp.ecom_plat.saigaitask.entity.db.TrackData;
import jp.ecom_plat.saigaitask.entity.db.TrackmapInfo;
import jp.ecom_plat.saigaitask.entity.db.TracktableInfo;
import jp.ecom_plat.saigaitask.form.page.MapForm;
import jp.ecom_plat.saigaitask.service.db.MenutableInfoService;
import jp.ecom_plat.saigaitask.service.db.PostingphotolayerDataService;
import jp.ecom_plat.saigaitask.service.db.PostingphotolayerInfoService;
import jp.ecom_plat.saigaitask.service.ecommap.FileUploadService;
import jp.ecom_plat.saigaitask.util.Config;
import jp.ecom_plat.saigaitask.util.TimeUtil;

/**
 * 写真地図ページを表示するアクションクラスです.
 *
 */
@jp.ecom_plat.saigaitask.action.RequestScopeController
@RequestMapping("/page/postingphotomap")
public class PostingphotomapAction extends MapAction {

	private static Properties properties = SaigaiTaskPropertiesUtil.getProperties();

	/** ページ種別 */
	public static final String PAGE_TYPE = "postingphotomap";

	@Resource
	protected MenutableInfoService menutableInfoService;
	@Resource
	protected PostingphotolayerInfoService postingphotolayerInfoService;
	@Resource
	protected PostingphotolayerDataService postingphotolayerDataService;
	/** アップロードサービス */
	@Resource
	protected FileUploadService fileUploadService;
	@Resource
    protected UserTransaction userTransaction;

	/** 検索結果（表示対象） */
	public List<BeanMap> result;

	public PostingphotolayerInfo photolayerInfo;

	public List<BeanMap> aryselectStrs;

	public long nowTabNo;
	public long selectedGID;

	public List<BeanMap> result_noncheck;
	public List<BeanMap> result_adopt;
	public List<BeanMap> result_picture;
	public List<BeanMap> result_nonadopt;
	public List<BeanMap> result_neighbor;

	public String disasterTypeLabel; // 2019.07.24 kawada

	public void setupModel(Map<String,Object>model) {
		super.setupModel(model);
		model.put("result", result);
		model.put("result_noncheck", result_noncheck);
		model.put("result_adopt", result_adopt);
		model.put("result_picture", result_picture);
		model.put("result_nonadopt", result_nonadopt);
		model.put("result_neighbor", result_neighbor);
		model.put("aryselectStrs", aryselectStrs);
		model.put("nowTabNo", nowTabNo);
		model.put("selectedGID", selectedGID);
		model.put("disasterTypeLabel", disasterTypeLabel); // 2019.07.24 kawada
		//model.put("photolayerInfo", photolayerInfo);
	}

	@Override
	protected String getPageType() {
		return PAGE_TYPE;
	}

	/**
	* 写真地図ページを表示する.
	 * @return フォワード先 リストページ
	 */
	//@org.springframework.web.bind.annotation.RequestMapping(value={"","/index"})
	@Override
	public String index(Map<String,Object>model, @Valid @ModelAttribute MapForm mapForm, BindingResult bindingResult) {
		this.nowTabNo = 0;
		this.mapForm = mapForm;
		getContentData(model, mapForm, bindingResult,false);

		loadallphotodata();

		setupModel(model);

		return "page/postingphotomap/index";
	}

	/**
	* 投稿写真全リストを読み込む
	 *
	 */
	public void loadallphotodata() {
		long menuid = pageDto.getMenuInfo().id;
//		long taskid = pageDto.getMenutaskInfo().id;
		// メニューテーブル情報をDBから取得
		List<MenutableInfo> mtbllist = menutableInfoService.findByMenuInfoId(menuid);
		//テーブル取得
		List<TracktableInfo> ttbllist = new ArrayList<TracktableInfo>();
		for (MenutableInfo mtbl : mtbllist) {
			// 削除フラグが設定されていれば何もしない
			if(mtbl.deleted) continue;
			//TablemasterInfo tmi = tablemasterInfoService.findById(mtbl.tablemasterinfoid);
			TracktableInfo ttbl = tracktableInfoService.findByTablemasterInfoIdAndTrackDataId(mtbl.tablemasterinfoid, loginDataDto.getTrackdataid());

			// 平常時用
			TablemasterInfo master = tablemasterInfoService.findById(mtbl.tablemasterinfoid);
			if (ttbl == null /*&& loginDataDto.isMaster() && !pageDto.isViewMode()*/) {//マスタ確認モード
				ttbl = new TracktableInfo();
				ttbl.tablemasterinfoid = master.id;
				ttbl.layerid = master.layerid;
				ttbl.tablename = master.tablename;
				ttbl.trackmapinfoid = 0L;
			}

			if(ttbl != null)ttbllist.add(ttbl);
// 2019.07.24 kawada削除
//			// 記録テーブル情報がみつからない
//			else {
//				// 災害時に記録テーブル情報がみつからない
//				if(0<loginDataDto.getTrackdataid()) {
//					// TODO: 対応中の災害であればコピーする
//					// 過去の災害であれば、エラーメッセージを表示
//					TablemasterInfo tablemasterInfo = tablemasterInfoService.findById(mtbl.tablemasterinfoid);
//					ActionMessages errors = new ActionMessages();
//					errors.add(ActionMessages.GLOBAL_MESSAGE, new ActionMessage("\""+tablemasterInfo.name+"\"" + lang.__("Table not found in this disaster."), false));
//					ActionMessagesUtil.addErrors(session, errors);
//				}
//			}
		}

		//
		// 投稿写真レイヤ設定の取得（※設定がある前提）
		//
		try {

			List<PostingphotolayerInfo> photolayerInfoList = postingphotolayerInfoService.findByLocalgovInfoId(loginDataDto.getLocalgovinfoid());
			if (photolayerInfoList.size() > 0)
				photolayerInfo = photolayerInfoList.get(0);
			else
				throw new ServiceException(lang.__("No configuration of posted photo layer"));

//			long phototableid = photolayerInfo.tablemasterinfoid;
//			TablemasterInfo tableInfo = tablemasterInfoService.findById(phototableid);

//			// 投稿写真レイヤがコピーしない想定なので、コピーしている場合は警告表示
//			if(!table.equals(tableInfo.layerid)) {
//				ActionMessages errors = new ActionMessages();
//				errors.add(ActionMessages.GLOBAL_MESSAGE, new ActionMessage(lang.__("Copy flag of posted photo layer must be false."), false));
//				ActionMessagesUtil.addErrors(bindingResult, errors);
//			}

		} catch(ServiceException e) {
			logger.error(loginDataDto.logInfo()+ "\n" + lang.__("Unable to display list."), e);
			ActionMessages errors = new ActionMessages();
			errors.add(ActionMessages.GLOBAL_MESSAGE, new ActionMessage(e.getMessage(), false));
//			ActionMessagesUtil.addErrors(bindingResult, errors);
		}

		Timestamp disasstartstamp = null;

		//
		// 被災の種類取得
		//
		aryselectStrs = new ArrayList<BeanMap>();
//		MapDB mapDB = MapDB.getMapDB();
		MapmasterInfo mapmaster = mapmasterInfoService.findByLocalgovInfoId(loginDataDto.getLocalgovinfoid());
//		UserInfo userInfo = mapDB.getAuthIdUserInfo(loginDataDto.getEcomUser());
		List<TrackData> tracklist = trackDataService.findByCurrentTrackDatas(loginDataDto.getLocalgovinfoid(), false);
		tracklist.addAll(trackDataService.findByCurrentTrackDatas(loginDataDto.getLocalgovinfoid(), true));
		long trackid = 0;
		String copylayerId = null;
		TrackData heiji = new TrackData();//平常時
		heiji.id = 0l;
		tracklist.add(heiji);
		for (TrackData track : tracklist) {
			if( loginDataDto.getTrackdataid() != track.id )
				continue;
			TracktableInfo tracktableInfo = tracktableInfoService.findByTablemasterInfoIdAndTrackDataId(photolayerInfo.copytablemasterinfoid, track.id);
			long mapid = 0;
			trackid = track.id;
			if (track.id == 0l) {//平常時
				mapid = mapmaster.mapid;
				TablemasterInfo tminfo = tablemasterInfoService.findById(photolayerInfo.copytablemasterinfoid);
				if (tminfo != null)
					copylayerId = tminfo.layerid;
			}
			else {
				disasstartstamp = track.starttime;
				TrackmapInfo tmap = trackmapInfoService.findById(tracktableInfo.trackmapinfoid);
				mapid = tmap.mapid;
				if (tracktableInfo != null)
					copylayerId = tracktableInfo.layerid;
			}

			break;
		}
		// 列情報を設定
		LayerInfo linfo = null;
		// 平時のテーブル情報を取得
		String layerid = copylayerId;
		//eコミマップのレイヤ
		if (StringUtil.isNotEmpty(layerid)) {
			linfo = layerService.getLayerInfo(layerid);
			if(linfo==null) {
				ActionMessages errors = new ActionMessages();
				errors.add(ActionMessages.GLOBAL_MESSAGE, new ActionMessage(lang.__("Layer ({0}) not found.", layerid), false));
				ActionMessagesUtil.addErrors(session, errors);
			}
			else {
				AttrInfo attr = linfo.getAttrInfo(photolayerInfo.disastertypeAttrid);
				// 一括変更情報に追加
				if(attr!=null) {
					disasterTypeLabel = attr.name; // 2019.07.24 kawada
					mapService.addEcomColumn(slimerDto, linfo, attr, true, true, true, true, true);
					try {
						JSONObject column = slimerDto.getColumn(linfo.layerId, photolayerInfo.disastertypeAttrid);
						if(column!=null) {
							Map<String, String> selMap = new HashMap<String, String>();
							if(column.has("selectOptions")) {
								JSONArray selectOptions = column.getJSONArray("selectOptions");
								String[] selectStrs = new String[selectOptions.length()];
								String[] selectVals = new String[selectOptions.length()];
								for(int selectOptionIdx=0; selectOptionIdx<selectOptions.length(); selectOptionIdx++) {
									JSONObject selectOption = selectOptions.getJSONObject(selectOptionIdx);
									selectStrs[selectOptionIdx] = selectOption.optString("text");
									selectVals[selectOptionIdx] = selectOption.optString("value");
									selMap.put(selectOption.optString("value"), selectOption.optString("text"));

									BeanMap temp = new BeanMap();
									temp.put( "disaid", selectOptionIdx );
									temp.put( "disaname", selectOption.optString("text") );
									aryselectStrs.add( temp );
								}
							}
						}
					} catch (JSONException e) {
						logger.error(e.getMessage(), e);
					}
				}
			}
		}

		//
		// 投稿写真レイヤ全取得
		//
		result_noncheck = new ArrayList<BeanMap>();
		result_adopt = new ArrayList<BeanMap>();
		result_picture = new ArrayList<BeanMap>();
		result_nonadopt = new ArrayList<BeanMap>();
		result_neighbor = new ArrayList<BeanMap>();

		result = new ArrayList<BeanMap>();
		result = tableService.selectAll( ttbllist.get(0).layerid , "desc" , photolayerInfo.timeAttrid );
		for (BeanMap map : result) {
			Vector<FileResult> filelist;
			try {
				// レイヤコピーフラグがtrueなら、tracktable_infoの方のレイヤから添付ファイルリストを取得する。
				// （投稿先はコピー元のはず）
				filelist = FeatureDB.getFeatureFileList(ttbllist.get(0).layerid, (long)map.get("gid"));
				String fileurl = null;
				if (filelist.size() > 0) {
					FileResult fileres = filelist.get(0);
					fileurl = fileres.url;
					String strecommapurl = Config.getEcommapURL();
					fileurl = strecommapurl + fileres.url;
					fileurl = fileurl.replace( "//map", "/map" );
				}
				map.put("_feature_files", fileurl);
				map.put("_layer_id", ttbllist.get(0).layerid);

				// 撮影時間が古いのはもう必要なし
				String strregisttime = (String)map.get( photolayerInfo.timeAttrid );
				if( strregisttime == null ) { // 2019.08.02 kawada 撮影時刻がＮＵＬＬの場合は出す
					Date d = new Date();
					SimpleDateFormat d1 = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
					strregisttime = d1.format(d);
				}
				strregisttime = strregisttime.replace("-","/"); // 2019.08.02 kawada 別フォーマット対応
				Timestamp photoregiststamp = new Timestamp(new SimpleDateFormat("yyyy/MM/dd HH:mm:ss").parse(strregisttime).getTime());
				if( disasstartstamp == null ) {
					Date nowdate = new Date();
					Calendar calendar = Calendar.getInstance();
					calendar.setTime(nowdate);
					calendar.add(Calendar.YEAR, -1);
					nowdate = calendar.getTime();
					disasstartstamp = new Timestamp(nowdate.getTime());
				}
				if( photoregiststamp.getTime() < disasstartstamp.getTime() )
					break;

				// 採用済の投稿写真は現在登録されている被災の種類を取得
				String strDisasType = "";
				long lOrgid = (long)map.get("_orgid");
				PostingphotolayerData photo = postingphotolayerDataService.findByCopytrackDataIdAndPhotoGId(trackid, lOrgid);
				if( photo != null ) {
					List<BeanMap> tmpresult = tableService.selectById(photo.copylayerid, "_orgid", photo.copygid);
					for (BeanMap maptmp : tmpresult) {
						strDisasType = (String)maptmp.get(photolayerInfo.disastertypeAttrid);
						break;
					}
				}
				map.put("_disas_type", strDisasType);

				// 2019.07.24 kawada ＡＴＴＲ属性設定対応
				map.put("_comment_", map.get(photolayerInfo.commentAttrid));
				map.put("_groupname_", map.get(photolayerInfo.groupAttrid));
				map.put("_senduser_", map.get(photolayerInfo.nameAttrid));
				map.put("_sendusertel_", map.get(photolayerInfo.contactAttrid));
				map.put("_registtime_", map.get(photolayerInfo.timeAttrid));

				// タブ毎に選別
				String strStatus = (String)map.get("adoptionstate");
				if( strStatus == null || strStatus.equals("") ) {
					result_noncheck.add( map );
					continue; // ※ここで次に行く事に注意！！！！
				}
				if( strStatus.equals("採用") ) {
					result_adopt.add( map );
				}
				if( strStatus.equals("写真登録済") ) {
					result_picture.add( map );
				}
				if( strStatus.equals("非採用") ) {
					result_nonadopt.add( map );
				}
			} catch (Exception e) {
				logger.error(e.getMessage(), e);
			}
		}
	}

	/**
	 * サムネイル画像選択
	 * @return
	 */
	@org.springframework.web.bind.annotation.RequestMapping("/imageselect/{menuid}/{layerid}/{featureid}/{tabno}")
//	@ResponseBody
	public String imageselect(Map<String,Object>model, @Valid @ModelAttribute MapForm mapForm, BindingResult bindingResult, @PathVariable("menuid") long menuid, @PathVariable("layerid") String layerid, @PathVariable("featureid") long featureid, @PathVariable("tabno") long tabno ) {
		this.nowTabNo = tabno;
		this.mapForm = mapForm;
		this.selectedGID = featureid;
		getContentData(model, mapForm, bindingResult,false);

		if( layerid.equals("null") ) {
			setupModel(model);
			return "page/postingphotomap/neighbor";
		}

//		long taskid = pageDto.getMenutaskInfo().id;
		// メニューテーブル情報をDBから取得
		List<MenutableInfo> mtbllist = menutableInfoService.findByMenuInfoId(menuid);
		//テーブル取得
		List<TracktableInfo> ttbllist = new ArrayList<TracktableInfo>();
		for (MenutableInfo mtbl : mtbllist) {
			// 削除フラグが設定されていれば何もしない
			if(mtbl.deleted) continue;
			//TablemasterInfo tmi = tablemasterInfoService.findById(mtbl.tablemasterinfoid);
			TracktableInfo ttbl = tracktableInfoService.findByTablemasterInfoIdAndTrackDataId(mtbl.tablemasterinfoid, loginDataDto.getTrackdataid());

			// 平常時用
			TablemasterInfo master = tablemasterInfoService.findById(mtbl.tablemasterinfoid);
			if (ttbl == null /*&& loginDataDto.isMaster() && !pageDto.isViewMode()*/) {//マスタ確認モード
				ttbl = new TracktableInfo();
				ttbl.tablemasterinfoid = master.id;
				ttbl.layerid = master.layerid;
				ttbl.tablename = master.tablename;
				ttbl.trackmapinfoid = 0L;
			}

			if(ttbl != null)ttbllist.add(ttbl);
// 2019.07.24 kawada削除
//			// 記録テーブル情報がみつからない
//			else {
//				// 災害時に記録テーブル情報がみつからない
//				if(0<loginDataDto.getTrackdataid()) {
//					// TODO: 対応中の災害であればコピーする
//					// 過去の災害であれば、エラーメッセージを表示
//					TablemasterInfo tablemasterInfo = tablemasterInfoService.findById(mtbl.tablemasterinfoid);
//					ActionMessages errors = new ActionMessages();
//					errors.add(ActionMessages.GLOBAL_MESSAGE, new ActionMessage("\""+tablemasterInfo.name+"\"" + lang.__("Table not found in this disaster."), false));
//					ActionMessagesUtil.addErrors(session, errors);
//				}
//			}
		}

		//
		// 投稿写真レイヤ設定の取得（※設定がある前提）
		//
		try {

			List<PostingphotolayerInfo> photolayerInfoList = postingphotolayerInfoService.findByLocalgovInfoId(loginDataDto.getLocalgovinfoid());
			if (photolayerInfoList.size() > 0)
				photolayerInfo = photolayerInfoList.get(0);
			else
				throw new ServiceException(lang.__("No configuration of posted photo layer"));

//			long phototableid = photolayerInfo.tablemasterinfoid;
//			TablemasterInfo tableInfo = tablemasterInfoService.findById(phototableid);

//			// 投稿写真レイヤがコピーしない想定なので、コピーしている場合は警告表示
//			if(!table.equals(tableInfo.layerid)) {
//				ActionMessages errors = new ActionMessages();
//				errors.add(ActionMessages.GLOBAL_MESSAGE, new ActionMessage(lang.__("Copy flag of posted photo layer must be false."), false));
//				ActionMessagesUtil.addErrors(bindingResult, errors);
//			}

		} catch(ServiceException e) {
			logger.error(loginDataDto.logInfo()+ "\n" + lang.__("Unable to display list."), e);
			ActionMessages errors = new ActionMessages();
			errors.add(ActionMessages.GLOBAL_MESSAGE, new ActionMessage(e.getMessage(), false));
//			ActionMessagesUtil.addErrors(bindingResult, errors);
		}

		Timestamp disasstartstamp = null;

		//
		// 災害起動時間取得
		//
		MapmasterInfo mapmaster = mapmasterInfoService.findByLocalgovInfoId(loginDataDto.getLocalgovinfoid());
		List<TrackData> tracklist = trackDataService.findByCurrentTrackDatas(loginDataDto.getLocalgovinfoid(), false);
		tracklist.addAll(trackDataService.findByCurrentTrackDatas(loginDataDto.getLocalgovinfoid(), true));
		String copylayerId = null;
		TrackData heiji = new TrackData();//平常時
		heiji.id = 0l;
		tracklist.add(heiji); // 除外
		long mapid = 0;
		for (TrackData track : tracklist) {
			if( loginDataDto.getTrackdataid() != track.id )
				continue;
			TracktableInfo tracktableInfo = tracktableInfoService.findByTablemasterInfoIdAndTrackDataId(photolayerInfo.copytablemasterinfoid, track.id);
			if (track.id == 0l) {//平常時
				mapid = mapmaster.mapid;
				TablemasterInfo tminfo = tablemasterInfoService.findById(photolayerInfo.copytablemasterinfoid);
				if (tminfo != null)
					copylayerId = tminfo.layerid;
			}
			else {
				disasstartstamp = track.starttime;
				TrackmapInfo tmap = trackmapInfoService.findById(tracktableInfo.trackmapinfoid);
				mapid = tmap.mapid;
				if (tracktableInfo != null)
					copylayerId = tracktableInfo.layerid;
			}

			break;
		}

		//
		// 中心地点取得
		//
		List<PostingphotolayerInfo> photolayerInfoList = postingphotolayerInfoService.findByLocalgovInfoId(loginDataDto.getLocalgovinfoid());
		if (photolayerInfoList.size() > 0)
			photolayerInfo = photolayerInfoList.get(0);
		else
			throw new ServiceException(lang.__("No configuration of posted photo layer"));
		TrackData trackData = trackDataService.findById(loginDataDto.getTrackdataid());
		if( trackData == null ) {
			trackData = new TrackData();//平常時
			trackData.id = 0l;
		}
//		TrackmapInfo mapInfo = trackmapInfoService.findByTrackDataId(trackData.id); // ※平常時はnullになる
		String strwkt;
		GeometryFactory gf = new GeometryFactory();
		Coordinate coord = new Coordinate( 0.0 , 0.0 );
		Point pt = gf.createPoint( coord );

		String layerId = layerid;
		long gid = featureid; // これは＿ＯＲＧＩＤ

		// 被災写真投稿レイヤの写真振り分け画面は時系列対応の必要なしだが、時間パラメータを渡すようにしておく
		Date[] timeParam = mapForm.timeParams();
		JSONObject jobj = mapService.getContents(loginDataDto.getEcomUser(), mapid, layerId, gid, timeParam);
		JSONArray jgeom;
		try {
			jgeom = (JSONArray)jobj.get("geom");
			strwkt = jgeom.get(0).toString();
			Geometry gm = getGeometryFromWKT(strwkt);
			pt = gm.getCentroid();
		} catch (JSONException | ParseException e1) {
			// TODO 自動生成された catch ブロック
			e1.printStackTrace();
		}

		//
		// 近隣検索
		//
		result_neighbor = new ArrayList<BeanMap>();
		ArrayList<Long> arraygid = new ArrayList<Long>();
		ArrayList<Double> arraydist = new ArrayList<Double>();
		double dval = 100.0;
		String strval = properties.getProperty("POSTING_PHOTO_MAP_NEIGHBOR_DISTANCE");
		if( strval != null ) {
			if( !strval.isEmpty() ) {
				dval = Double.parseDouble( strval );
			}
		}
		Map<String, String> sldFilterQueryMap = null;
		List<JSONArray> results = new ArrayList<>();
		List<String> layers = Arrays.asList(layerId);
		// 通常の検索
		double bbox[] = {141.87870609864788, 39.27668428660879, 142.88213932619212, 40.27934189039752}; // 初期はダミー値
//		double ido1m = 0.000008983148616;
//		double keido1m = 0.000010966382364;
//		bbox[ 0 ] = pt.getX() - keido1m * dval;
//		bbox[ 1 ] = pt.getY() - ido1m * dval;
//		bbox[ 2 ] = pt.getX() + keido1m * dval;
//		bbox[ 3 ] = pt.getY() + ido1m * dval;
		Point pt_topright = latlonmove( pt.getY() , pt.getX() , dval*Math.sqrt(2.0) , 45.0 );
		Point pt_bottomleft = latlonmove( pt.getY() , pt.getX() , dval*Math.sqrt(2.0) , 225.0 );
		bbox[ 0 ] = pt_bottomleft.getY();
		bbox[ 1 ] = pt_bottomleft.getX();
		bbox[ 2 ] = pt_topright.getY();
		bbox[ 3 ] = pt_topright.getX();
		if(0<layers.size()) {
			JSONArray json = mapService.getEMapContents(
					session,
					mapForm.mapid,
					layers.toArray(new String[layers.size()]),
					bbox,
					100,
					0,
					mapForm.timeParams(),
					sldFilterQueryMap
			);
			results.add(json);
		}
		JSONArray json = null;
//		if(results.size()==1) json = results.get(0);
		// 複数検索の場合は結果をマージする
		// ※offset はどの検索のものか不明になるので、利用できなくなる
//		else {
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
			try {
				for(JSONArray result : results) {
					JSONArray countJson;
					countJson = result.getJSONArray(0);
					total += countJson.getLong(0); // 足し算
					limit = countJson.getLong(1);
					offset = countJson.getLong(2); // とりあえず代入

					JSONArray featureResults = result.getJSONArray(1);
					for(int idx=0; idx<featureResults.length(); idx++) {
						JSONArray featureResult = featureResults.getJSONArray(idx);
						int frIdx = 0;
						String strlayerId = featureResult.optString(frIdx++);
						String strfeatureId = featureResult.optString(frIdx++);
						JSONArray geomArray = featureResult.getJSONArray(2);
						double distance = geomArray.getDouble(geomArray.length()-1); // 最後が distance
						mix.put(distance, featureResult);
						if( distance <= dval ) {
							arraygid.add( Long.parseLong( strfeatureId ) );
							arraydist.add( distance );

							// 近隣写真結果作成
							List<BeanMap> tmpresult = tableService.selectById(strlayerId, "_orgid", Long.parseLong(strfeatureId));
							for (BeanMap map : tmpresult) {
								Vector<FileResult> filelist;
								try {
									// 撮影時間が古いのは必要なし
									String strregisttime = (String)map.get( photolayerInfo.timeAttrid );
									if( strregisttime == null ) { // 2019.08.02 kawada 撮影時刻がＮＵＬＬの場合は出す
										Date d = new Date();
										SimpleDateFormat d1 = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
										strregisttime = d1.format(d);
									}
									strregisttime = strregisttime.replace("-","/"); // 2019.08.02 kawada 別フォーマット対応
									Timestamp photoregiststamp = new Timestamp(new SimpleDateFormat("yyyy/MM/dd HH:mm:ss").parse(strregisttime).getTime());
									if( disasstartstamp == null ) {
										Date nowdate = new Date();
										Calendar calendar = Calendar.getInstance();
										calendar.setTime(nowdate);
										calendar.add(Calendar.YEAR, -1);
										nowdate = calendar.getTime();
										disasstartstamp = new Timestamp(nowdate.getTime());
									}
									if( photoregiststamp.getTime() < disasstartstamp.getTime() )
										continue;

									// レイヤコピーフラグがtrueなら、tracktable_infoの方のレイヤから添付ファイルリストを取得する。
									// （投稿先はコピー元のはず）
									filelist = FeatureDB.getFeatureFileList(ttbllist.get(0).layerid, (long)map.get("gid"));
									String fileurl = null;
									if (filelist.size() > 0) {
										FileResult fileres = filelist.get(0);
										fileurl = fileres.url;
										String strecommapurl = Config.getEcommapURL();
										fileurl = strecommapurl + fileres.url;
										fileurl = fileurl.replace( "//map", "/map" );
									}
									map.put("_feature_files", fileurl);
									map.put("_layer_id", ttbllist.get(0).layerid);

									// 同じタブ内の写真だけを抽出
									String strStatus = (String)map.get("adoptionstate");
									if( strStatus == null || strStatus.equals("") ) {
										if( tabno == 0 )
											result_neighbor.add( map );
										continue; // ※ここで次に行く事に注意！！！！
									}
									if( strStatus.equals("採用") ) {
										if( tabno == 1 )
											result_neighbor.add( map );
										continue; // ※ここで次に行く事に注意！！！！
									}
									if( strStatus.equals("写真登録済") ) {
										if( tabno == 2 )
											result_neighbor.add( map );
										continue; // ※ここで次に行く事に注意！！！！
									}
									if( strStatus.equals("非採用") ) {
										if( tabno == 3 )
											result_neighbor.add( map );
										continue; // ※ここで次に行く事に注意！！！！
									}
								} catch (Exception e) {
									logger.error(e.getMessage(), e);
								}
							}
						}
					}
				}
			} catch (JSONException e) {
				// TODO 自動生成された catch ブロック
				e.printStackTrace();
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
//		}
		// 出力の準備
//		response.setContentType("application/json");
//		response.setCharacterEncoding("UTF-8");
//		String strjson = json.toString();

		setupModel(model);
		return "page/postingphotomap/neighbor";
	}

	public Point latlonmove( double dlat , double dlon , double dDistance , double dDirection ) {
		final double EARTH_RADIUS = 6378150.0;
		// 緯線上の移動距離
		double latitude_distance = dDistance * Math.cos(dDirection * Math.PI / 180.0);
		// 1mあたりの緯度
		double earth_circle = 2.0 * Math.PI * EARTH_RADIUS;
		double latitude_per_meter = 360.0 / earth_circle;
		// 緯度の変化量
		double latitude_delta = latitude_distance * latitude_per_meter;
		double new_latitude = dlat + latitude_delta;
		// 経線上の移動距離
		double longitude_distance = dDistance * Math.sin(dDirection * Math.PI / 180.0);
		// 1mあたりの経度
		double earth_radius_at_longitude = EARTH_RADIUS * Math.cos(new_latitude * Math.PI / 180.0);
		double earth_circle_at_longitude = 2.0 * Math.PI * earth_radius_at_longitude;
		double longitude_per_meter = 360.0 / earth_circle_at_longitude;
		// 経度の変化量
		double longitude_delta = longitude_distance * longitude_per_meter;
		double new_longitude = dlon + longitude_delta;
		GeometryFactory gf = new GeometryFactory();
		Coordinate coord = new Coordinate( new_latitude , new_longitude );
		Point pt = gf.createPoint( coord );
		return pt;
	}

	/**
	 * 投稿写真データを採用する
	 * @return
	 */
	@Transactional(propagation=Propagation.NEVER)
	@org.springframework.web.bind.annotation.RequestMapping("/adoptphotodata/{menuid}/{layerid}/{featureid}/{disastertype}/{tabno}")
	public String adoptphotodata(Map<String,Object>model, @Valid @ModelAttribute MapForm mapForm, BindingResult bindingResult, @PathVariable("menuid") long menuid, @PathVariable("layerid") String layerid, @PathVariable("featureid") long featureid, @PathVariable("disastertype") String disastertype, @PathVariable("tabno") long tabno ) {
		this.nowTabNo = tabno;
		this.mapForm = mapForm;
		getContentData(model, mapForm, bindingResult,false);

		MapDB mapDB = MapDB.getMapDB();
		List<PostingphotolayerInfo> photolayerInfoList = postingphotolayerInfoService.findByLocalgovInfoId(loginDataDto.getLocalgovinfoid());
		if (photolayerInfoList.size() > 0)
			photolayerInfo = photolayerInfoList.get(0);
		else
			throw new ServiceException(lang.__("No configuration of posted photo layer"));
		TrackData trackData = trackDataService.findById(loginDataDto.getTrackdataid());
		if( trackData == null ) {
			trackData = new TrackData();//平常時
			trackData.id = 0l;
		}
//		TrackmapInfo mapInfo = trackmapInfoService.findByTrackDataId(trackData.id); // ※平常時はnullになる
		String serverRootUrl = fileUploadService.getEcommapServerRootUrl();
		MapmasterInfo mapmaster = mapmasterInfoService.findByLocalgovInfoId(loginDataDto.getLocalgovinfoid());
		UserInfo userInfo = mapDB.getAuthIdUserInfo(loginDataDto.getEcomUser());

		long fid = 0;
		try {
			//コミットされる前にページの読み込みが走る場合があるので。トランザクションを別管理にする。
			userTransaction.begin();

			//登録、削除
			List<TrackData> tracklist = trackDataService.findByCurrentTrackDatas(loginDataDto.getLocalgovinfoid(), false);
			tracklist.addAll(trackDataService.findByCurrentTrackDatas(loginDataDto.getLocalgovinfoid(), true));
			TrackData heiji = new TrackData();//平常時
			heiji.id = 0l;
			tracklist.add(heiji); // 除外
			long mapid = 0;
			for (TrackData track : tracklist) {
				if( loginDataDto.getTrackdataid() != track.id )
					continue;
				TracktableInfo tracktableInfo = tracktableInfoService.findByTablemasterInfoIdAndTrackDataId(photolayerInfo.copytablemasterinfoid, track.id);
				String copylayerId = null;
				if (track.id == 0l) {//平常時
					mapid = mapmaster.mapid;
					TablemasterInfo tminfo = tablemasterInfoService.findById(photolayerInfo.copytablemasterinfoid);
					if (tminfo != null)
						copylayerId = tminfo.layerid;
				}
				else {
					TrackmapInfo tmap = trackmapInfoService.findById(tracktableInfo.trackmapinfoid);
					mapid = tmap.mapid;
					if (tracktableInfo != null)
						copylayerId = tracktableInfo.layerid;
				}
				LayerInfo layerInfo = mapDB.getLayerInfo(copylayerId);
				//新規
				String layerId = layerid;
				long gid = featureid; // これは＿ＯＲＧＩＤ
				PostingphotolayerData photo = postingphotolayerDataService.findByCopytrackDataIdAndPhotoGId(track.id, gid);

				List<BeanMap> result = tableService.selectById(copylayerId, "gid", gid);
				if( result.size() == 0 ) {
					photo = null;
				}

				if (photo == null) {
					// 被災写真投稿レイヤの写真振り分け画面は時系列対応の必要なしだが、時間パラメータを渡すようにしておく
					Date[] timeParam = mapForm.timeParams();
					JSONObject jobj = mapService.getContents(loginDataDto.getEcomUser(), mapid, layerId, gid, timeParam);

					HashMap<String, String> attributes = new HashMap<String, String>();

					if (StringUtil.isNotEmpty(photolayerInfo.copycommentAttrid))
						attributes.put(photolayerInfo.copycommentAttrid, getValue(jobj, photolayerInfo.commentAttrid));
					if (StringUtil.isNotEmpty(photolayerInfo.copygroupAttrid))
						attributes.put(photolayerInfo.copygroupAttrid, getValue(jobj, photolayerInfo.groupAttrid));
					if (StringUtil.isNotEmpty(photolayerInfo.copynameAttrid))
						attributes.put(photolayerInfo.copynameAttrid, getValue(jobj, photolayerInfo.nameAttrid));
					if (StringUtil.isNotEmpty(photolayerInfo.copycontactAttrid))
						attributes.put(photolayerInfo.copycontactAttrid, getValue(jobj, photolayerInfo.contactAttrid));
					if (StringUtil.isNotEmpty(photolayerInfo.copytimeAttrid))
						attributes.put(photolayerInfo.copytimeAttrid, getValue(jobj, photolayerInfo.timeAttrid));
					if (StringUtil.isNotEmpty(photolayerInfo.copydirectionAttrid) && StringUtil.isNotEmpty(photolayerInfo.directionAttrid))
						attributes.put(photolayerInfo.copydirectionAttrid, getValue(jobj, photolayerInfo.directionAttrid));
					if (StringUtil.isNotEmpty(photolayerInfo.copyheightAttrid) && StringUtil.isNotEmpty(photolayerInfo.heightAttrid))
						attributes.put(photolayerInfo.copyheightAttrid, getValue(jobj, photolayerInfo.heightAttrid));
					if (!disastertype.equals("null")) {
						attributes.put(photolayerInfo.disastertypeAttrid, disastertype);
					}

					JSONArray jgeom = (JSONArray)jobj.get("geom");
					String wkt = jgeom.get(0).toString();
					if (layerInfo.getGeometryType().equals("POLYGON")) {
						Geometry pt = getGeometryFromWKT(wkt);
						Polygon pgn = pointToPolygon(pt);
						wkt = pgn.toString();
					}
					else if (layerInfo.getGeometryType().equals("MULTIPOLYGON")) {
						Geometry pt = getGeometryFromWKT(wkt);
						Polygon pgn = pointToPolygon(pt);
						Polygon polys[] = new Polygon[1];
						polys[0] = (Polygon)pgn;
						GeometryFactory gf = new GeometryFactory();
						Geometry mpoly = gf.createMultiPolygon(polys);
						wkt = mpoly.toString();
					}

					fid = mapService.insertFeature(userInfo.authId, copylayerId, wkt, attributes);

					if (fid > 0l) {
						//写真アップロード
						Vector<FileResult> filelist = FeatureDB.getFeatureFileList(layerId, gid);
						if (filelist.size() > 0) {
							FileResult fres = filelist.get(0);
							mapDB.insertFeatureFile(copylayerId, fid, mapid, userInfo.userId, fres.getUrl(), fres.getTitle(), serverRootUrl);
						}

						//写真コピー情報
						PostingphotolayerData postData = new PostingphotolayerData();
						postData.postingphotolayerinfoid = photolayerInfo.id;
						postData.layerid = layerId;
						postData.photogid = gid;
						postData.copygid = fid;
						postData.copylayerid = copylayerId;
						postData.copytime = new Timestamp(System.currentTimeMillis());
						postData.copytrackdataid = track.id;

						postingphotolayerDataService.insert(postData);
					}
				}

				break;
			}

			// 採用状態フィールド更新
			HashMap<String, String> attribute = new HashMap<String, String>();
			attribute.put("adoptionstate", "採用");
			FeatureDB.updateFeatureAttribute(userInfo, layerid, featureid, attribute, null);

			loadallphotodata();

			setupModel(model);

//			return null;
			return "page/postingphotomap/toplist";

		} catch (Exception e) {
			e.printStackTrace();
			logger.error(loginDataDto.logInfo(), e);
			try {
				userTransaction.setRollbackOnly();
			} catch (Exception e1) {
				logger.error(loginDataDto.logInfo(), e1);
			}
		} finally {
			try {
				if (userTransaction.getStatus() == Status.STATUS_ACTIVE) {
					userTransaction.commit();
				} else {
					userTransaction.rollback();
				}
			} catch (Exception e) {
				logger.error(loginDataDto.logInfo(), e);
			}
		}

		loadallphotodata();

		setupModel(model);

//		return null;
		return "page/postingphotomap/toplist";
	}

	/**
	 * 登録：採用した投稿写真データの被災の種類を変える
	 * @return
	 */
	@Transactional(propagation=Propagation.NEVER)
	@org.springframework.web.bind.annotation.RequestMapping("/registphotodata/{menuid}/{layerid}/{featureid}/{disastertype}/{tabno}")
	public String registphotodata(Map<String,Object>model, @Valid @ModelAttribute MapForm mapForm, BindingResult bindingResult, @PathVariable("menuid") long menuid, @PathVariable("layerid") String layerid, @PathVariable("featureid") long featureid, @PathVariable("disastertype") String disastertype, @PathVariable("tabno") long tabno ) {
		this.nowTabNo = tabno;
		MapDB mapDB = MapDB.getMapDB();
		List<PostingphotolayerInfo> photolayerInfoList = postingphotolayerInfoService.findByLocalgovInfoId(loginDataDto.getLocalgovinfoid());
		if (photolayerInfoList.size() > 0)
			photolayerInfo = photolayerInfoList.get(0);
		else
			throw new ServiceException(lang.__("No configuration of posted photo layer"));
		TrackData trackData = trackDataService.findById(loginDataDto.getTrackdataid());
		if( trackData == null ) {
			trackData = new TrackData();//平常時
			trackData.id = 0l;
		}
//		TrackmapInfo mapInfo = trackmapInfoService.findByTrackDataId(trackData.id);
		MapmasterInfo mapmaster = mapmasterInfoService.findByLocalgovInfoId(loginDataDto.getLocalgovinfoid());
		UserInfo userInfo = mapDB.getAuthIdUserInfo(loginDataDto.getEcomUser());

		try {
			//コミットされる前にページの読み込みが走る場合があるので。トランザクションを別管理にする。
			userTransaction.begin();

			//登録
			List<TrackData> tracklist = trackDataService.findByCurrentTrackDatas(loginDataDto.getLocalgovinfoid(), false);
			tracklist.addAll(trackDataService.findByCurrentTrackDatas(loginDataDto.getLocalgovinfoid(), true));
			TrackData heiji = new TrackData();//平常時
			heiji.id = 0l;
			tracklist.add(heiji); // 除外
			for (TrackData track : tracklist) {
				if( loginDataDto.getTrackdataid() != track.id )
					continue;
				TracktableInfo tracktableInfo = tracktableInfoService.findByTablemasterInfoIdAndTrackDataId(photolayerInfo.copytablemasterinfoid, track.id);
				long mapid = 0;
				String copylayerId = null;
				if (track.id == 0l) {//平常時
					mapid = mapmaster.mapid;
					TablemasterInfo tminfo = tablemasterInfoService.findById(photolayerInfo.copytablemasterinfoid);
					if (tminfo != null)
						copylayerId = tminfo.layerid;
				}
				else {
					TrackmapInfo tmap = trackmapInfoService.findById(tracktableInfo.trackmapinfoid);
					mapid = tmap.mapid;
					if (tracktableInfo != null)
						copylayerId = tracktableInfo.layerid;
				}
				long gid = featureid; // これは＿ＯＲＧＩＤ
				PostingphotolayerData photo = postingphotolayerDataService.findByCopytrackDataIdAndPhotoGId(track.id, gid);
				if (photo != null) {
					// 被災の種類フィールド更新
					if (!disastertype.equals("null")) {
						HashMap<String, String> attribute = new HashMap<String, String>();
						attribute.put(photolayerInfo.disastertypeAttrid, disastertype);
						FeatureDB.updateFeatureAttribute(userInfo, photo.copylayerid, photo.copygid, attribute, null);
					}
				}

				break;
			}

			return null;

		} catch (Exception e) {
			e.printStackTrace();
			logger.error(loginDataDto.logInfo(), e);
			try {
				userTransaction.setRollbackOnly();
			} catch (Exception e1) {
				logger.error(loginDataDto.logInfo(), e1);
			}
		} finally {
			try {
				if (userTransaction.getStatus() == Status.STATUS_ACTIVE) {
					userTransaction.commit();
				} else {
					userTransaction.rollback();
				}
			} catch (Exception e) {
				logger.error(loginDataDto.logInfo(), e);
			}
		}

		return null;
	}

	/**
	 * 投稿写真データを未チェックとする
	 * @return
	 */
	@Transactional(propagation=Propagation.NEVER)
	@org.springframework.web.bind.annotation.RequestMapping("/deletephotodata/{menuid}/{layerid}/{featureid}/{tabno}")
	public String deletephotodata(Map<String,Object>model, @Valid @ModelAttribute MapForm mapForm, BindingResult bindingResult, @PathVariable("menuid") long menuid, @PathVariable("layerid") String layerid, @PathVariable("featureid") long featureid, @PathVariable("tabno") long tabno ) {
		this.nowTabNo = tabno;
		this.mapForm = mapForm;
		getContentData(model, mapForm, bindingResult,false);

		MapDB mapDB = MapDB.getMapDB();
		List<PostingphotolayerInfo> photolayerInfoList = postingphotolayerInfoService.findByLocalgovInfoId(loginDataDto.getLocalgovinfoid());
		if (photolayerInfoList.size() > 0)
			photolayerInfo = photolayerInfoList.get(0);
		else
			throw new ServiceException(lang.__("No configuration of posted photo layer"));
		MapmasterInfo mapmaster = mapmasterInfoService.findByLocalgovInfoId(loginDataDto.getLocalgovinfoid());
		UserInfo userInfo = mapDB.getAuthIdUserInfo(loginDataDto.getEcomUser());

		try {
			//コミットされる前にページの読み込みが走る場合があるので。トランザクションを別管理にする。
			userTransaction.begin();

			//削除
			List<TrackData> tracklist = trackDataService.findByCurrentTrackDatas(loginDataDto.getLocalgovinfoid(), false);
			tracklist.addAll(trackDataService.findByCurrentTrackDatas(loginDataDto.getLocalgovinfoid(), true));
			TrackData heiji = new TrackData();//平常時
			heiji.id = 0l;
			tracklist.add(heiji); // 除外
			for (TrackData track : tracklist) {
				if( loginDataDto.getTrackdataid() != track.id )
					continue;
				TracktableInfo tracktableInfo = tracktableInfoService.findByTablemasterInfoIdAndTrackDataId(photolayerInfo.copytablemasterinfoid, track.id);
				long mapid = 0;
				String copylayerId = null;
				if (track.id == 0l) {//平常時
					mapid = mapmaster.mapid;
					TablemasterInfo tminfo = tablemasterInfoService.findById(photolayerInfo.copytablemasterinfoid);
					if (tminfo != null)
						copylayerId = tminfo.layerid;
				}
				else {
					TrackmapInfo tmap = trackmapInfoService.findById(tracktableInfo.trackmapinfoid);
					mapid = tmap.mapid;
					if (tracktableInfo != null)
						copylayerId = tracktableInfo.layerid;
				}
				//削除
				long gid = featureid; // これは＿ＯＲＧＩＤ
				PostingphotolayerData photo = postingphotolayerDataService.findByCopytrackDataIdAndPhotoGId(track.id, gid);
				if (photo != null) {
//					List<BeanMap> result = tableService.selectById(copylayerId, "gid", photo.copygid);

					FeatureDB.deleteFeature(userInfo, photo.copylayerid, photo.copygid, new Timestamp(System.currentTimeMillis()));
//					Timestamp timeTo = new Timestamp(TimeUtil.newDate().getTime());
//					// 削除実行
//					boolean ret = FeatureDB.deleteFeature(userInfo, photo.copylayerid, 25, /*timestamp*/ null, timeTo);

					postingphotolayerDataService.delete(photo);
				}

				break;
			}

			// 採用状態フィールド更新
			HashMap<String, String> attribute = new HashMap<String, String>();
			attribute.put("adoptionstate", "");
			FeatureDB.updateFeatureAttribute(userInfo, layerid, featureid, attribute, null);

			loadallphotodata();

			setupModel(model);

//			return null;
			return "page/postingphotomap/toplist";

		} catch (Exception e) {
			e.printStackTrace();
			logger.error(loginDataDto.logInfo(), e);
			try {
				userTransaction.setRollbackOnly();
			} catch (Exception e1) {
				logger.error(loginDataDto.logInfo(), e1);
			}
		} finally {
			try {
				if (userTransaction.getStatus() == Status.STATUS_ACTIVE) {
					userTransaction.commit();
				} else {
					userTransaction.rollback();
				}
			} catch (Exception e) {
				logger.error(loginDataDto.logInfo(), e);
			}
		}

		loadallphotodata();

		setupModel(model);

//		return null;
		return "page/postingphotomap/toplist";
	}

	/**
	 * 投稿写真データを非採用とする
	 * @return
	 */
	@Transactional(propagation=Propagation.NEVER)
	@org.springframework.web.bind.annotation.RequestMapping("/nonadoptphotodata/{menuid}/{layerid}/{featureid}/{tabno}")
	public String nonadoptphotodata(Map<String,Object>model, @Valid @ModelAttribute MapForm mapForm, BindingResult bindingResult, @PathVariable("menuid") long menuid, @PathVariable("layerid") String layerid, @PathVariable("featureid") long featureid, @PathVariable("tabno") long tabno ) {
		this.nowTabNo = tabno;
		this.mapForm = mapForm;
		getContentData(model, mapForm, bindingResult,false);

		MapDB mapDB = MapDB.getMapDB();
		List<PostingphotolayerInfo> photolayerInfoList = postingphotolayerInfoService.findByLocalgovInfoId(loginDataDto.getLocalgovinfoid());
		if (photolayerInfoList.size() > 0)
			photolayerInfo = photolayerInfoList.get(0);
		else
			throw new ServiceException(lang.__("No configuration of posted photo layer"));
		MapmasterInfo mapmaster = mapmasterInfoService.findByLocalgovInfoId(loginDataDto.getLocalgovinfoid());
		UserInfo userInfo = mapDB.getAuthIdUserInfo(loginDataDto.getEcomUser());

		try {
			//コミットされる前にページの読み込みが走る場合があるので。トランザクションを別管理にする。
			userTransaction.begin();

			//削除
			List<TrackData> tracklist = trackDataService.findByCurrentTrackDatas(loginDataDto.getLocalgovinfoid(), false);
			tracklist.addAll(trackDataService.findByCurrentTrackDatas(loginDataDto.getLocalgovinfoid(), true));
			TrackData heiji = new TrackData();//平常時
			heiji.id = 0l;
			tracklist.add(heiji); // 除外
			for (TrackData track : tracklist) {
				if( loginDataDto.getTrackdataid() != track.id )
					continue;
				TracktableInfo tracktableInfo = tracktableInfoService.findByTablemasterInfoIdAndTrackDataId(photolayerInfo.copytablemasterinfoid, track.id);
				long mapid = 0;
				String copylayerId = null;
				if (track.id == 0l) {//平常時
					mapid = mapmaster.mapid;
					TablemasterInfo tminfo = tablemasterInfoService.findById(photolayerInfo.copytablemasterinfoid);
					if (tminfo != null)
						copylayerId = tminfo.layerid;
				}
				else {
					TrackmapInfo tmap = trackmapInfoService.findById(tracktableInfo.trackmapinfoid);
					mapid = tmap.mapid;
					if (tracktableInfo != null)
						copylayerId = tracktableInfo.layerid;
				}
				//削除
				long gid = featureid; // これは＿ＯＲＧＩＤ
				PostingphotolayerData photo = postingphotolayerDataService.findByCopytrackDataIdAndPhotoGId(track.id, gid);
				if (photo != null) {
//					List<BeanMap> result = tableService.selectById(copylayerId, "gid", photo.copygid);

					FeatureDB.deleteFeature(userInfo, photo.copylayerid, photo.copygid, new Timestamp(System.currentTimeMillis()));
//					Timestamp timeTo = new Timestamp(TimeUtil.newDate().getTime());
//					// 削除実行
//					boolean ret = FeatureDB.deleteFeature(userInfo, photo.copylayerid, 25, /*timestamp*/ null, timeTo);

					postingphotolayerDataService.delete(photo);
				}

				break;
			}

			// 採用状態フィールド更新
			HashMap<String, String> attribute = new HashMap<String, String>();
			attribute.put("adoptionstate", "非採用");
			FeatureDB.updateFeatureAttribute(userInfo, layerid, featureid, attribute, null);

			loadallphotodata();

			setupModel(model);

//			return null;
			return "page/postingphotomap/toplist";

		} catch (Exception e) {
			e.printStackTrace();
			logger.error(loginDataDto.logInfo(), e);
			try {
				userTransaction.setRollbackOnly();
			} catch (Exception e1) {
				logger.error(loginDataDto.logInfo(), e1);
			}
		} finally {
			try {
				if (userTransaction.getStatus() == Status.STATUS_ACTIVE) {
					userTransaction.commit();
				} else {
					userTransaction.rollback();
				}
			} catch (Exception e) {
				logger.error(loginDataDto.logInfo(), e);
			}
		}

		loadallphotodata();

		setupModel(model);

//		return null;
		return "page/postingphotomap/toplist";
	}

	/**
	 * 投稿写真データのみを登録する
	 * @return
	 */
	@Transactional(propagation=Propagation.NEVER)
	@org.springframework.web.bind.annotation.RequestMapping("/picturedata/{menuid}/{layerid}/{featureid}/{targetlayerid}/{targetfeatureid}/{tabno}")
	public String picturedata(Map<String,Object>model, @Valid @ModelAttribute MapForm mapForm, BindingResult bindingResult, @PathVariable("menuid") long menuid, @PathVariable("layerid") String layerid, @PathVariable("featureid") long featureid, @PathVariable("targetlayerid") String targetlayerid, @PathVariable("targetfeatureid") long targetfeatureid, @PathVariable("tabno") long tabno ) {
		this.nowTabNo = tabno;
		this.mapForm = mapForm;
		getContentData(model, mapForm, bindingResult,false);

		MapDB mapDB = MapDB.getMapDB();
		String serverRootUrl = fileUploadService.getEcommapServerRootUrl();
		MapmasterInfo mapmaster = mapmasterInfoService.findByLocalgovInfoId(loginDataDto.getLocalgovinfoid());
		List<PostingphotolayerInfo> photolayerInfoList = postingphotolayerInfoService.findByLocalgovInfoId(loginDataDto.getLocalgovinfoid());
		if (photolayerInfoList.size() > 0)
			photolayerInfo = photolayerInfoList.get(0);
		else
			throw new ServiceException(lang.__("No configuration of posted photo layer"));
		TrackData trackData = trackDataService.findById(loginDataDto.getTrackdataid());
		if( trackData == null ) {
			trackData = new TrackData();//平常時
			trackData.id = 0l;
		}
//		TrackmapInfo mapInfo = trackmapInfoService.findByTrackDataId(trackData.id);
		UserInfo userInfo = mapDB.getAuthIdUserInfo(loginDataDto.getEcomUser());

		long fid = 0;
		try {
			//コミットされる前にページの読み込みが走る場合があるので。トランザクションを別管理にする。
			userTransaction.begin();

			//登録、削除
			List<TrackData> tracklist = trackDataService.findByCurrentTrackDatas(loginDataDto.getLocalgovinfoid(), false);
			tracklist.addAll(trackDataService.findByCurrentTrackDatas(loginDataDto.getLocalgovinfoid(), true));
			TrackData heiji = new TrackData();//平常時
			heiji.id = 0l;
			tracklist.add(heiji); // 除外
			for (TrackData track : tracklist) {
				if( loginDataDto.getTrackdataid() != track.id )
					continue;
				TracktableInfo tracktableInfo = tracktableInfoService.findByTablemasterInfoIdAndTrackDataId(photolayerInfo.copytablemasterinfoid, track.id);
				long mapid = 0;
				String copylayerId = targetlayerid;
				if (track.id == 0l) {//平常時
					mapid = mapmaster.mapid;
				}
				else {
					TrackmapInfo tmap = trackmapInfoService.findById(tracktableInfo.trackmapinfoid);
					mapid = tmap.mapid;
				}
				//新規
				String layerId = layerid;
				long gid = featureid;

				fid = targetfeatureid; // これは＿ＯＲＧＩＤ → ＧＩＤを取得する必要がある

				// 時間パラメータを渡すようにしておく
//				Date[] timeParam = mapForm.timeParams();
				long targetgid = ExMapDB.getHistoryFeatureId(targetlayerid, fid, null); // 最後の引数：timeParamsがnullだと最新(一番大きな値)のgid値を返す ＿ＯＲＧＩＤ → ＧＩＤ

				//写真アップロード
				Vector<FileResult> filelist = FeatureDB.getFeatureFileList(layerId, gid);
				if (filelist.size() > 0) {
					FileResult fres = filelist.get(0);
					mapDB.insertFeatureFile(copylayerId, targetgid, mapid, userInfo.userId, fres.getUrl(), fres.getTitle(), serverRootUrl);
				}

				//写真コピー情報
				PostingphotolayerData postData = new PostingphotolayerData();
				postData.postingphotolayerinfoid = photolayerInfo.id;
				postData.layerid = layerId;
				postData.photogid = gid;
				postData.copygid = fid;
				postData.copylayerid = copylayerId;
				postData.copytime = new Timestamp(System.currentTimeMillis());
				postData.copytrackdataid = track.id;

				postingphotolayerDataService.insert(postData);

				break;
			}

			// 採用状態フィールド更新
			HashMap<String, String> attribute = new HashMap<String, String>();
			attribute.put("adoptionstate", "写真登録済");
			FeatureDB.updateFeatureAttribute(userInfo, layerid, featureid, attribute, null);

			loadallphotodata();

			setupModel(model);

//			return null;
			return "page/postingphotomap/toplist";

		} catch (Exception e) {
			e.printStackTrace();
			logger.error(loginDataDto.logInfo(), e);
			try {
				userTransaction.setRollbackOnly();
			} catch (Exception e1) {
				logger.error(loginDataDto.logInfo(), e1);
			}
		} finally {
			try {
				if (userTransaction.getStatus() == Status.STATUS_ACTIVE) {
					userTransaction.commit();
				} else {
					userTransaction.rollback();
				}
			} catch (Exception e) {
				logger.error(loginDataDto.logInfo(), e);
			}
		}

		loadallphotodata();

		setupModel(model);

//		return null;
		return "page/postingphotomap/toplist";
	}

	/**
	 * タブ切替
	 * @return
	 */
	@org.springframework.web.bind.annotation.RequestMapping("/changetab/{menuid}/{nowtabno}/{featureid}")
	public String changetab(Map<String,Object>model, @Valid @ModelAttribute MapForm mapForm, BindingResult bindingResult, @PathVariable("menuid") long menuid, @PathVariable("nowtabno") long nowtabno, @PathVariable("featureid") long featureid ) {
		this.selectedGID = featureid;
		this.nowTabNo = nowtabno;
		this.mapForm = mapForm;
		getContentData(model, mapForm, bindingResult,false);

		loadallphotodata();

//		return null;
		setupModel(model);
		return "page/postingphotomap/toplist";
	}

	protected String getValue(JSONObject jobj, String attrid) throws JSONException
	{
		JSONArray ary = jobj.getJSONArray("attrs");
		for (int i = 0; i < ary.length(); i++) {
			JSONObject attr = ary.getJSONObject(i);
			String key = attr.optString("attrId");
			if (key.equals(attrid)) {
				return attr.optString("attrValue");
			}
		}
		return null;
	}

	public Polygon pointToPolygon(Geometry point)
	{
		double d = 3600000d;
		GeometryFactory gf = new GeometryFactory();
		Coordinate[] coords = new Coordinate[4];
		double x = point.getCoordinate().x*d;
		double y = point.getCoordinate().y*d;
		coords[0] = new Coordinate(x/d, y/d);
		coords[1] = new Coordinate((x+1)/d, y/d);
		coords[2] = new Coordinate(x/d, (y+1)/d);
		coords[3] = new Coordinate(x/d, y/d);
		Polygon pgn = gf.createPolygon(coords);
		return pgn;
	}

	public static Geometry getGeometryFromWKT(String wkt) throws org.locationtech.jts.io.ParseException
	{
		if (wkt == null) return null;
		GeometryFactory geometryFactory = JTSFactoryFinder.getGeometryFactory( null );
		WKTReader reader = new WKTReader( geometryFactory );
		return (Geometry) reader.read(wkt);
	}
}
