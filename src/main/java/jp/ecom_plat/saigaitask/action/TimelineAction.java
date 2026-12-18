/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
package jp.ecom_plat.saigaitask.action;

import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import jakarta.annotation.Resource;

import org.apache.commons.lang3.StringUtils;
import org.seasar.framework.beans.util.BeanMap;
import org.seasar.framework.util.StringUtil;

import jp.ecom_plat.map.db.AttrInfo;
import jp.ecom_plat.map.db.LayerInfo;
import jp.ecom_plat.map.db.MapDB;
import jp.ecom_plat.saigaitask.constant.NoticeType;
import jp.ecom_plat.saigaitask.entity.db.MapmasterInfo;
import jp.ecom_plat.saigaitask.entity.db.StationlayerInfo;
import jp.ecom_plat.saigaitask.entity.db.TablemasterInfo;
import jp.ecom_plat.saigaitask.entity.db.TablerowstyleInfo;
import jp.ecom_plat.saigaitask.entity.db.TimelinetableInfo;
import jp.ecom_plat.saigaitask.entity.db.TrackData;
import jp.ecom_plat.saigaitask.entity.db.TracktableInfo;
import jp.ecom_plat.saigaitask.service.HistoryTableService;
import jp.ecom_plat.saigaitask.service.TableService;
import jp.ecom_plat.saigaitask.service.db.HistorytableInfoService;
import jp.ecom_plat.saigaitask.service.db.MapmasterInfoService;
import jp.ecom_plat.saigaitask.service.db.MenuInfoService;
import jp.ecom_plat.saigaitask.service.db.MenuloginInfoService;
import jp.ecom_plat.saigaitask.service.db.MenuprocessInfoService;
import jp.ecom_plat.saigaitask.service.db.MenutableInfoService;
import jp.ecom_plat.saigaitask.service.db.MenutaskInfoService;
import jp.ecom_plat.saigaitask.service.db.MenutaskmenuInfoService;
import jp.ecom_plat.saigaitask.service.db.StationlayerInfoService;
import jp.ecom_plat.saigaitask.service.db.TablecolumnMasterService;
import jp.ecom_plat.saigaitask.service.db.TablelistcolumnInfoService;
import jp.ecom_plat.saigaitask.service.db.TablemasterInfoService;
import jp.ecom_plat.saigaitask.service.db.TablerowstyleInfoService;
import jp.ecom_plat.saigaitask.service.db.TimelinetableInfoService;
import jp.ecom_plat.saigaitask.service.db.TrackDataService;
import jp.ecom_plat.saigaitask.service.db.TracktableInfoService;
import jp.ecom_plat.saigaitask.service.ecommap.LayerService;
import jp.ecom_plat.saigaitask.service.ecommap.MapService;

import org.json.JSONObject;

/**
 * タイムラインを表示するアクションクラスです.
 */
@jp.ecom_plat.saigaitask.action.RequestScopeController
public class TimelineAction extends AbstractAction {
	@Resource
	protected TablemasterInfoService tablemasterInfoService;
	@Resource
	protected MenutableInfoService menutableInfoService;
	@Resource
	protected MenuInfoService menuInfoService;
	@Resource
	protected MenutaskInfoService menutaskInfoService;
	@Resource
	protected MenutaskmenuInfoService menutaskmenuInfoService;
	@Resource
	protected MenuprocessInfoService menuprocessInfoservice;
	@Resource
	protected MenuloginInfoService menuloginInfoService;
	@Resource
	protected TracktableInfoService tracktableInfoService;
	@Resource
	protected TablelistcolumnInfoService tablelistcolumnInfoService;
	@Resource
	protected TablerowstyleInfoService tablerowstyleInfoService;
	@Resource
	protected LayerService layerService;
	@Resource
	protected MapService mapService;
	@Resource
	protected TablecolumnMasterService tablecolumnMasterService;
	@Resource
	protected HistorytableInfoService historytableInfoService;
	@Resource
	protected HistoryTableService historyTableService;
	@Resource
	protected TableService tableService;
	@Resource
	protected TimelinetableInfoService timelinetableInfoService;
	@Resource
	protected MapmasterInfoService mapmasterInfoService;
	@Resource
	protected StationlayerInfoService stationlayerInfoService;
	@Resource
	protected TrackDataService trackDataService;

	
	private boolean htmlMode = true;

	static class TimelineMenue {
		static final int TYPE_LIST = 0;
		static final int TYPE_STAT = 1;
		static final int TYPE_TIME = 2;
		int id;
		String name;
		int type;
		List<TimelinetableInfo> tables;// TYPE_STATおよびTYPE_TIMEのとき
		String tablename;// TYPE＿LISTのとき
		String filterColumn;
		String filterData;
		List<TimelineColumn> columns;
		String statColumn;
		/** 状態メニューの状態カラム */
		String statTimecolumn = "timeFrom";
		String startTimecolumn = "timeFrom";
		String endTimecolumn = "timeTo";
		String statuses;
		boolean numericStatus = false;
		int timeInterval;// ミリ秒
		Long menuinfoid;
		String filter;
		boolean hasHistoryLink = false;
	}

	static class TimelineColumn {
		int id;
		String attrid;
	}
	
	static class LayerData {
		Date start;
		List<String> content;
		
		public LayerData(){
			
		}
		
		public LayerData(Date start, List<String> content) {
			this.start = start;
			this.content = content;
		}
		
		
		public Date getDate(){
			return start;
		}
		
	}


	/**
	 * タイムラインのデフォルトメニューを生成します. 
	 * TYPE_LIST は、もともとシステム用のメニューだったが 体制のレイヤ化により、 
	 * タイムラインテーブル情報で設定できるようにした.
	 * 
	 * @return デフォルトタイムラインメニューリスト
	 */
	public List<TimelineMenue> createDefaultTimelineMenues() {
		// 各自治体ごとにタイムラインテーブル情報の設定で menues が書き換わるため、static にはしない.
		List<TimelineMenue> menues = new ArrayList<TimelineMenue>();
		TimelineMenue menue;
		TimelineColumn col;
		int menueid = 0;
		int colid = 0;
		// 避難勧告・避難指示
		menue = new TimelineMenue();
		menue.id = menueid++;
		menue.name = lang.__("Evacuation advisory/order");
		menue.type = TimelineMenue.TYPE_TIME;
		menue.tables = new ArrayList<TimelinetableInfo>();
		menue.statuses = "";
		menue.columns = new ArrayList<TimelineColumn>();
		col = new TimelineColumn();
		col.id = colid++;
		col.attrid = "attr0"; // 地区名
		menue.columns.add(col);
		menue.statColumn = "attr4";
		menue.timeInterval = 0;
		menues.add(menue);
		// 人命救助
		colid = 0;
		menue = new TimelineMenue();
		menue.id = menueid++;
		menue.name = lang.__("Life-saving");
		menue.type = TimelineMenue.TYPE_STAT;
		menue.tables = new ArrayList<TimelinetableInfo>();
		menue.statuses = "";
		menue.columns = new ArrayList<TimelineColumn>();
		col = new TimelineColumn();
		col.id = colid++;
		col.attrid = "attr0"; // 施設名称
		menue.columns.add(col);
		col = new TimelineColumn();
		col.id = colid++;
		col.attrid = "attr1"; //地区名
		menue.columns.add(col);
		menue.statColumn = "attr4"; // 救助状況
		menue.timeInterval = 0;
		menues.add(menue);
		// 体制
		colid = 0;
		menue = new TimelineMenue();
		menue.id = menueid++; // ID=3
		menue.name = lang.__("System");
		menue.type = TimelineMenue.TYPE_STAT;
		menue.tables = new ArrayList<TimelinetableInfo>();
		menue.tablename = ("stationorder_data");
		menue.statuses = "";
		menue.columns = new ArrayList<TimelineColumn>();
		menue.statColumn = ""; // 体制区分
		menue.timeInterval = 0;
		menues.add(menue);
		// 避難所の開設
		colid = 0;
		menue = new TimelineMenue();
		menue.id = menueid++;
		menue.name = lang.__("Open shelter");
		menue.type = TimelineMenue.TYPE_STAT;
		menue.tables = new ArrayList<TimelinetableInfo>();
		menue.statuses = "";
		menue.columns = new ArrayList<TimelineColumn>();
		col = new TimelineColumn();
		col.id = colid++;
		col.attrid = "attr0"; // 施設名称
		menue.columns.add(col);
		col = new TimelineColumn();
		col.id = colid++;
		col.attrid = "attr1"; // 地区名
		menue.columns.add(col);
		menue.statColumn = "attr4"; // 開設状況
		menue.timeInterval = 0;
		menues.add(menue);
		// 避難所の入所者数
		colid = 0;
		menue = new TimelineMenue();
		menue.id = menueid++;
		menue.name = lang.__("Number of Residents in shelter");
		menue.type = TimelineMenue.TYPE_TIME;
		menue.tables = new ArrayList<TimelinetableInfo>();
		menue.statuses = "";
		menue.numericStatus = true;
		menue.columns = new ArrayList<TimelineColumn>();
		col = new TimelineColumn();
		col.id = colid++;
		col.attrid = "attr0"; // 施設名称
		menue.columns.add(col);
		col = new TimelineColumn();
		col.id = colid++;
		col.attrid = "attr1"; // 収容定員数
		menue.columns.add(col);
		menue.statColumn = "attr4"; // 実収容者数
		menue.timeInterval = 60 * 60 * 1000;
		menues.add(menue);
		// 道路規制・啓開
		colid = 0;
		menue = new TimelineMenue();
		menue.id = menueid++;
		menue.name = lang.__("Road restrictions/clearing");
		menue.type = TimelineMenue.TYPE_STAT;
		menue.tables = new ArrayList<TimelinetableInfo>();
		menue.statuses = "";
		menue.columns = new ArrayList<TimelineColumn>();
		col = new TimelineColumn();
		col.id = colid++;
		col.attrid = "attr0"; // 路線（区間）名称
		menue.columns.add(col);
		col = new TimelineColumn();
		col.id = colid++;
		col.attrid = "attr1"; // 規制区間の起点
		menue.columns.add(col);
		col = new TimelineColumn();
		col.id = colid++;
		col.attrid = "attr2"; // 規制区間の終点
		menue.columns.add(col);
		menue.statColumn = "attr4"; // 規制・啓開状況
		menue.timeInterval = 0;
		menues.add(menue);
		// 公共情報コモンズ発信(メディア)
		colid = 0;
		menue = new TimelineMenue();
		menue.id = menueid++;
		menue.name = lang.__("L-Alert notice (media)");
		menue.type = TimelineMenue.TYPE_LIST;
		menue.tables = new ArrayList<TimelinetableInfo>();
		menue.tablename = ("noticemail_data");
		menue.filterColumn = "noticetypeid";
		menue.filterData = "5";
		menue.statuses = "";
		menue.columns = new ArrayList<TimelineColumn>();
		col = new TimelineColumn();
		col.id = colid++;
		col.attrid = "title"; // 通知タイトル
		menue.columns.add(col);
		col = new TimelineColumn();
		col.id = colid++;
		col.attrid = "sendtime"; // 送信時間
		menue.columns.add(col);
		col = new TimelineColumn();
		col.id = colid++;
		col.attrid = "content"; // 内容
		menue.columns.add(col);
		menue.statColumn = "";
		menue.timeInterval = 0;
		menues.add(menue);
		// 公共情報コモンズ発信(緊急速報メール)
		colid = 0;
		menue = new TimelineMenue();
		menue.id = menueid++;
		menue.name = lang.__("L-Alert send (emergency e-mail)");
		menue.type = TimelineMenue.TYPE_LIST;
		menue.tables = new ArrayList<TimelinetableInfo>();
		menue.tablename = ("noticemail_data");
		menue.filterColumn = "noticetypeid";
		menue.filterData = "4";
		menue.statuses = "";
		menue.columns = new ArrayList<TimelineColumn>();
		col = new TimelineColumn();
		col.id = colid++;
		col.attrid = "title"; // 通知タイトル
		menue.columns.add(col);
		col = new TimelineColumn();
		col.id = colid++;
		col.attrid = "sendtime"; // 送信時間
		menue.columns.add(col);
		col = new TimelineColumn();
		col.id = colid++;
		col.attrid = "content"; // 内容
		menue.columns.add(col);
		menue.statColumn = "";
		menue.timeInterval = 0;
		menues.add(menue);
		// SNS発信
		colid = 0;
		menue = new TimelineMenue();
		menue.id = menueid++;
		menue.name = lang.__("Send SNS");
		menue.type = TimelineMenue.TYPE_LIST;
		menue.tables = new ArrayList<TimelinetableInfo>();
		menue.tablename = ("noticemail_data");
		menue.filterColumn = "noticetypeid";
		menue.filterData = "6,7";
		menue.statuses = "";
		menue.columns = new ArrayList<TimelineColumn>();
		col = new TimelineColumn();
		col.id = colid++;
		col.attrid = "title"; // 通知タイトル
		menue.columns.add(col);
		col = new TimelineColumn();
		col.id = colid++;
		col.attrid = "sendtime"; // 送信時間
		menue.columns.add(col);
		col = new TimelineColumn();
		col.id = colid++;
		col.attrid = "noticetypeid"; // SNS種別
		menue.columns.add(col);
		col = new TimelineColumn();
		col.id = colid++;
		col.attrid = "content"; // 内容
		menue.statColumn = "";
		menue.timeInterval = 0;
		menues.add(menue);

		return menues;
	}

	/** 設定が必要なメニュー */
	private static final int rewriteMenues[] = { 0, 1, 2, 3, 4, 5 };

	/** タイムラインメニューリスト */
	public List<HashMap<String, String>> menuelist = new ArrayList<HashMap<String, String>>();

	public JSONObject json = new JSONObject();
	public List<JSONObject> jarray = new ArrayList<JSONObject>();

	/** イベントのカラー情報 **/
	public BeanMap colormap = new BeanMap();
	public List<BeanMap> colormaplist = new ArrayList<BeanMap>();
	
	public JSONObject colorjson = new JSONObject();
	public List<JSONObject> colorjsonlist = new ArrayList<JSONObject>();

	
	public String startdisasterdate;
	public String enddisasterdate;
	
	private BeanMap statemap = new BeanMap();
	private long statecount = 0;

	private int contentsum = 0;
	private int attrsum = 0;
	private int layercount = 1;

	public int menucount = 0;

	private SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
	
	private JSONObject setcmailjson = new JSONObject();
	private List<JSONObject> cmaillist = new ArrayList<JSONObject>();
	private JSONObject cmailjson = new JSONObject();
	
	private JSONObject setcmediajson = new JSONObject();
	private List<JSONObject> cmedialist = new ArrayList<JSONObject>();
	private JSONObject cmediajson = new JSONObject();
	
	private JSONObject snsjson = new JSONObject();
	private JSONObject setsnsjson = new JSONObject();
	private List<JSONObject> snslist = new ArrayList<JSONObject>();

	
	/** エラーメッセージ */
	public String[] errorMessages;

	public void setupModel(Map<String, Object> model) {
		super.setupModel(model);
		model.put("errorMessages", errorMessages);
		model.put("menucount", menucount);
		model.put("colorjsonlist", colorjsonlist);
		model.put("jarray", jarray);
		model.put("startdisasterdate", startdisasterdate);
		model.put("enddisasterdate", enddisasterdate);
	}

	void setDatasJson() throws ParseException {

		List<TimelineMenue> menues = createDefaultTimelineMenues();
		MapmasterInfo mapmasterInfo = mapmasterInfoService.findByLocalgovInfoId(loginDataDto.getLocalgovinfoid());

		menucount = menues.size();
		
		// メニュー分＋属性行スタイルのエラーメッセージ分
		errorMessages = new String[menues.size() +1];
		
		for (int menueId : rewriteMenues) {
			List<TimelinetableInfo> tables = menues.get(menueId).tables;
			tables.clear();
			List<TimelinetableInfo> tltis = timelinetableInfoService.findByTimelinemenueMasterId(Long.valueOf(menueId + 1));
			for (TimelinetableInfo tlti : tltis) {
					TablemasterInfo tmi = tablemasterInfoService.findByNotDeletedId(tlti.tablemasterinfoid);
					if (tmi != null && tmi.mapmasterinfoid.equals(mapmasterInfo.id)) {
						tables.add(tlti);
					}
					
			}
		}
		
		// 属性行スタイル情報からデータを取得する
		setcolor(menues.size());

		long initdate = new Date( 100000 ).getTime();
		// データがなくても表示できるよう、過去の日時で発信記録を入れておく
		

		setcmailjson.put("group", lang.__("L-Alert send (emergency e-mail)"));
		setcmailjson.put("start", sdf.format(new Timestamp(initdate)));
		setcmailjson.put("end", JSONObject.NULL);
		setcmailjson.put("content", "");
		
		cmaillist.add(setcmailjson);
		

		setcmediajson.put("group", lang.__("L-Alert notice (media)"));
		setcmediajson.put("start", sdf.format(new Timestamp(initdate)));
		setcmediajson.put("end", JSONObject.NULL);
		setcmediajson.put("content", "");
		
		cmedialist.add(setcmediajson);

		setsnsjson.put("group", lang.__("Send SNS") + "<button id='togglebtn" + layercount + "' class='togglebtn'>+</button></div>");
		setsnsjson.put("start", sdf.format(new Timestamp(initdate)));
		setsnsjson.put("end", JSONObject.NULL);
		setsnsjson.put("content", "");
		
		
		for (int menuindex = 0; menuindex < menues.size(); menuindex++) {
			TimelineMenue menue = menues.get(menuindex);
			createMenuJson(menue, menuindex);
		}

	}

	void createMenuJson(TimelineMenue menue, int menuindex) {


		if (menue != null) {
			// エラーメッセージ用
			errorMessages[menuindex] = "";
			// テーブル取得
			List<TablemasterInfo> masterlist = new ArrayList<TablemasterInfo>();
			List<TracktableInfo> ttbllist = new ArrayList<TracktableInfo>();

			
			for (TimelinetableInfo table : menue.tables) {

				Long tablemasterinfoid = table.tablemasterinfoid;

				// 記録テーブルを取得
				TablemasterInfo master = tablemasterInfoService.findById(tablemasterinfoid);
				masterlist.add(master);
				TracktableInfo ttbl = tracktableInfoService.findByTablemasterInfoIdAndTrackDataId(tablemasterinfoid, loginDataDto.getTrackdataid());
				ttbllist.add(ttbl);

				// eコミのレイヤかどうか
				boolean isLayerTable = master != null && StringUtil.isNotEmpty(master.layerid);

				// eコミのレイヤの場合は、列名は属性名で再設定する
				if (isLayerTable) {
					// レイヤ情報を取得
					String layerId = master.layerid;
					if (ttbl != null && StringUtil.isNotEmpty(ttbl.layerid)) {
						layerId = ttbl.layerid;
					}
					LayerInfo layerInfo = MapDB.getMapDB().getLayerInfo(layerId);

					// 表示する列は設定で決める
					menue.columns.clear();
					List<String> attrIds = new ArrayList<String>();
					attrIds.add(table.column1);
					attrIds.add(table.column2);
					attrIds.add(table.column3);
					for (int attrIdsIdx = 0; attrIdsIdx < attrIds.size(); attrIdsIdx++) {
						String attrId = attrIds.get(attrIdsIdx);
						if (StringUtil.isNotEmpty(attrId)) {
							TimelineColumn timelineColumn = new TimelineColumn();
							menue.columns.add(timelineColumn);
							timelineColumn.id = attrIdsIdx;
							timelineColumn.attrid = attrId;
						}
					}

					// 体制のタイムラインメニューであれば、stationTimecolumn を更新
					final int ID_STATION_MENU = 2;
					if (menue.id == ID_STATION_MENU) {
						StationlayerInfo stationlayerInfo = stationlayerInfoService.findByLocalgovInfoId(loginDataDto.getLocalgovinfoid());
						if (stationlayerInfo != null && StringUtil.isNotEmpty(stationlayerInfo.stationclassattrid)) {
							AttrInfo attrInfo = layerInfo.getAttrInfo(stationlayerInfo.shifttimeattrid);
							if (attrInfo == null) {
								logger.debug(lang.__("Log time is shown in system timeline, not transition time due to shifttimeattrid of system layer info unconfigured."));
							} else {
								// 体制レイヤ情報に移行時間の属性IDが指定されていれば、移行時間でタイムラインを表示する
								menue.statTimecolumn = attrInfo.attrId;
							}
						}
					}
				}
			}


			JSONObject datajson = new JSONObject();
			List<JSONObject> datajosnlist = new ArrayList<JSONObject>();
			JSONObject setdatajson = new JSONObject();
			
			// テーブルデータ取得

			if (menue.type == TimelineMenue.TYPE_LIST) {
				// メール発信など、点で表示するメニュー
				
				List<BeanMap> datas = null;

				// テーブルマスター情報に登録されたテーブルかどうか
				if (masterlist.size() != 0) {

					for (int index = 0; index < masterlist.size(); index++) {
						setdatajson = new JSONObject();

						TablemasterInfo tablemasterInfo = masterlist.get(index);
						boolean isLayerTable = tablemasterInfo != null && StringUtil.isNotEmpty(tablemasterInfo.layerid);
						// eコミマップレイヤテーブル
						if (isLayerTable) {
							// データ取得
							String layerId = tablemasterInfo.layerid;
							TracktableInfo tracktableInfo = ttbllist.get(index);
							if (tracktableInfo != null && StringUtil.isNotEmpty(tracktableInfo.layerid)) {
								layerId = tracktableInfo.layerid;
							}
							datas = tableService.selectAll(layerId);
						}
					}
				}

				// レイヤからデータがとれなかった場合は、システムテーブル
				if (datas == null) {
					datas = tableService.selectByTrackdataid(menue.tablename, loginDataDto.getTrackdataid());
				}

				
				// フィルタリング
				if (menue.filterColumn != null && menue.filterColumn.length() > 0) {
					String[] filterDatas = menue.filterData.split(",");

					for (BeanMap beanMap : datas) {
						Object val = beanMap.get(menue.filterColumn);
						if (val != null) {

							for (String f : filterDatas) {

								setcmailjson = new JSONObject();
								setcmediajson = new JSONObject();
								
								setdatajson = new JSONObject();
								setsnsjson = new JSONObject();

								int dispmode = 0;
								if (val.toString().equals(f)) {

									// 送信日時
									Timestamp sdate = (Timestamp) beanMap.get("sendtime");
									
									long stime = sdate.getTime();
									stime = stime / (1000 * 60) * 1000 * 60;// 分毎に丸める
									
									
									// 通知種別がFacebookのとき
									if (beanMap.get("noticetypeid") == NoticeType.FACEBOOK) {
										setdatajson.put("group", "<div class='groupchild menue_" + menue.id + "'>Facebook</div>");
										setdatajson.put("classname", "facebook");
										setdatajson.put("start", sdf.format(new Timestamp(stime)));
										setdatajson.put("end", JSONObject.NULL);
										setdatajson.put("content", "");
										// SNS発信レイヤー情報
										setsnsjson.put("group", lang.__("Send SNS") + "<div id='togglebtn"  + layercount + "' class='togglebtn'>+</div>");
										setsnsjson.put("start", sdf.format(new Timestamp(stime)));
										setsnsjson.put("end", JSONObject.NULL);
										setsnsjson.put("content", "");
										
										dispmode = 0;
										
										datajosnlist.add(setdatajson);
										snslist.add(setsnsjson);
										
										datajson.put("data", datajosnlist);
										datajson.put("dispmode", dispmode);
										
									} else if (beanMap.get("noticetypeid") == NoticeType.TWITTER) {
										// 通知種別がTwitterのとき
										setdatajson.put("group", "<div class='groupchild menue_" + menue.id + "'>Twitter</div>");
										setdatajson.put("classname", "twitter");										
										setdatajson.put("start", sdf.format(new Timestamp(stime)));
										setdatajson.put("end", JSONObject.NULL);
										setdatajson.put("content", "");
										// SNS発信レイヤー情報
										setsnsjson.put("group", lang.__("Send SNS") + "<div id='togglebtn"  + layercount + "' class='togglebtn'>+</div>");
										setsnsjson.put("start", sdf.format(new Timestamp(stime)));
										setsnsjson.put("end", JSONObject.NULL);
										setsnsjson.put("content", "");
										
										dispmode = 0;
										
										datajosnlist.add(setdatajson);
										snslist.add(setsnsjson);

										datajson.put("data", datajosnlist);
										datajson.put("dispmode", dispmode);
									} else if(beanMap.get("noticetypeid") == NoticeType.COMMONSMAIL){
										setcmailjson.put("group", lang.__("L-Alert send (emergency e-mail)"));
										setcmailjson.put("start", sdf.format(new Timestamp(stime)));
										setcmailjson.put("end", JSONObject.NULL);
										setcmailjson.put("content", "");
										cmaillist.add(setcmailjson);
										
									} else if(beanMap.get("noticetypeid") == NoticeType.COMMONSMADIA) {
										setcmediajson.put("group", lang.__("L-Alert notice (media)"));
										setcmediajson.put("start", sdf.format(new Timestamp(stime)));
										setcmediajson.put("end", JSONObject.NULL);
										setcmediajson.put("content", "");
										cmedialist.add(setcmediajson);
										
									}

								}
							}

						}
					}

					cmailjson.put("data", cmaillist);
					cmailjson.put("dispmode", 1);
					
					cmediajson.put("data", cmedialist);
					cmediajson.put("dispmode", 1);
					
					snsjson.put("data", snslist);
					snsjson.put("dispmode", 1);

					
				}

				if(lang.__("L-Alert send (emergency e-mail)").equals(menue.name)) {

					jarray.add(cmailjson);
					// メニュー間のスペースを作成する
					setspace(menue);
					layercount++;
					
					
				}else if(lang.__("L-Alert notice (media)").equals(menue.name)) {

					jarray.add(cmediajson);
					// メニュー間のスペースを作成する
					setspace(menue);
					layercount++;
					
				}
				else {

					jarray.add(snsjson);
					jarray.add(datajson);
					layercount++;

				}



			} else {
				if (masterlist.size() == 0) {
					errorMessages[menuindex] += lang.__("This table is no setting.") + (htmlMode ? "<br>" : "") + "\n";
				}
				for (int i = 0; i < masterlist.size(); i++) {
					boolean badTableInfo = false;
					TracktableInfo tracktableInfo = ttbllist.get(i);
					// 平常時モードだとタイムラインが開けないので、
					// とりあえず処理をとばす
					if (tracktableInfo == null)
						continue;
					TimelinetableInfo tltbl = menue.tables.get(i);
					List<List<BeanMap>> adatas = new ArrayList<List<BeanMap>>();

					String message = lang.__("Settings of the timeline table is invalid. %s of tablemasterinfoid:%d has not been set.")
							+ (htmlMode ? "<br>" : "") + "%n";
					if (tltbl.column1 == null || tltbl.column1.isEmpty()) {
						// TODO:errorMessages[menuindex] += String.format(message,htbl.tablemasterinfoid,"column1");
						badTableInfo = true;
					}
					if (menue.columns.size() >= 2) {
						if (tltbl.column2 == null || tltbl.column2.isEmpty()) {
							// TODO:errorMessages[menuindex] += String.format(message,htbl.tablemasterinfoid,"column2");
							badTableInfo = true;
						}
					}
					if (menue.columns.size() >= 3) {
						if (tltbl.column3 == null || tltbl.column3.isEmpty()) {
							// TODO:errorMessages[menuindex] += String.format(message,htbl.tablemasterinfoid,"column3");
							badTableInfo = true;
						}
					}
					if (tltbl.statecolumn == null || tltbl.statecolumn.isEmpty()) {
						// TODO:errorMessages[menuindex] += String.format(message,htbl.tablemasterinfoid,"statecolumn");
						badTableInfo = true;
					}

					if (!badTableInfo) {

						// タイムラインテーブル情報が設定されていればデータを作成する。

						// 記録テーブルデータ
						TrackData trackData = trackDataService.findById(loginDataDto.getTrackdataid());
						java.util.Date[] dateparam = new java.util.Date[2];

						dateparam[0] = new java.util.Date(trackData.starttime.getTime());

						if (trackData.endtime != null)
							dateparam[1] = new java.util.Date(trackData.endtime.getTime());
						else
							dateparam[1] = new java.util.Date();
						List<BeanMap> datalist = tableService.selectAll(tracktableInfo.layerid, "", "_orgid,-gid", dateparam);

						// 取得データをグループid順で並び替える
						adatas = groupById(datalist);

						//災害発令を格納するJSONObject
						JSONObject disarstordatajson = new JSONObject();

						disarstordatajson.put("group", trackData.name);
						disarstordatajson.put("starttime", dateparam[0]);
						disarstordatajson.put("endtime", dateparam[1]);
						
						List<JSONObject> disarstorjosnlist = new ArrayList<JSONObject>();
						disarstorjosnlist.add(disarstordatajson);
						
						
						// 各イベントを格納するJSONObject
						datajson = new JSONObject();

						// イベントを格納するリスト
						datajosnlist = new ArrayList<JSONObject>();

						String group = "";
						String attr = "";
						String attr2 = "";
						String content = "";

						int peoplenum = 0;
						int capacitynum = 0;
						// long ntime = new Timestamp(System.currentTimeMillis()).getTime();
						long dstime = dateparam[0].getTime()/ (1000 * 60) * 1000 * 60;
						long detime = dateparam[1].getTime()/ (1000 * 60) * 1000 * 60;
						long minslong = 0;

						startdisasterdate = sdf.format(dstime);
						enddisasterdate = sdf.format(detime);
						
						HashMap<String, Integer> tempmap = new HashMap<String, Integer>();

						for (List<BeanMap> datas : adatas) {
							for (BeanMap m : datas) {

								if (menue.columns.size() >= 1) {
									if (tltbl.column1 != null && !tltbl.column1.isEmpty()) {
										if (m.get(tltbl.column1) != null) {
											group = "<div class='groupchild menue_" + menue.id + "'>" + m.get(tltbl.column1) + "</div>";
										} else {
											continue;
										}
									}
								}
								if (menue.columns.size() >= 2) {
									if (tltbl.column2 != null && !tltbl.column2.isEmpty()) {
										if (m.get(tltbl.column2) != null) {
											attr = (String) m.get(tltbl.column2);
											
											// 数値を表示するメニューなら文字列から数値に変換
											if (menue.numericStatus) {

												try {
													capacitynum = Integer.parseInt(attr);

												} catch (Exception e) {

												}
											}

										}
									}
								}
								if (menue.columns.size() >= 3) {
									if (tltbl.column3 != null && !tltbl.column3.isEmpty()) {
										if (m.get(tltbl.column3) != null) {
											attr2 = (String) m.get(tltbl.column3);
										}
									}
								}

								if (tltbl.statecolumn != null && !tltbl.statecolumn.isEmpty()) {
									if (m.get(tltbl.statecolumn) != null && !"未開設".equals((String) m.get(tltbl.statecolumn))
											&& !"なし".equals((String) m.get(tltbl.statecolumn))) {

										content = (String) m.get(tltbl.statecolumn);
										if (menue.numericStatus) {

											try {

												// 数値を表示するメニューなら文字列から数値に変換
												peoplenum = Integer.parseInt(content);

											} catch (Exception e) {

											}
										}

										statemap.put(content, statecount++);

										if (menue.id == rewriteMenues[4]) {
											content = "実収容者数" + content + " /定員" + attr;
											
										}
									} else {
										continue;
									}

								}
								
								
								if (menue.id == rewriteMenues[1]) { // 人命救助
									group = group + "：" + attr;
								} else if (menue.id == rewriteMenues[5]) { // 道路規制・啓開
									group = group + " " + attr + "～" + attr2;

								}
								
								// 各イベントをセットするJSONObjectを初期化
								setdatajson = new JSONObject();

								setdatajson.put("group", group);

								Timestamp sdate = (Timestamp) m.get(menue.startTimecolumn);

								long stime = sdate.getTime();
								stime = stime / (1000 * 60) * 1000 * 60;// 分毎に丸める

								// イベントの開始時間が一番最小の値を保持する
								if (minslong == 0 || stime < minslong) {
									minslong = stime;
								}

								// イベントの開始時間が災害開始時刻より小さい場合、災害開始時刻に設定する
								if ( stime < dstime) {

									setdatajson.put("start", sdf.format(dstime));
									setdatajson.put("startlong", dstime);
									
								} else {
									setdatajson.put("start", sdf.format(stime));
									setdatajson.put("startlong", stime);
								}
								

								Timestamp edate = (Timestamp) m.get(menue.endTimecolumn);

								long etime = edate.getTime();
								
								etime = etime / (1000 * 60) * 1000 * 60;
								
								// イベントの終了時間が災害終了時刻より大きい場合、災害終了時刻に設定する
								if (detime < etime) {
									setdatajson.put("end", sdf.format(detime));
									setdatajson.put("endlong", detime);
									
								} else {
									setdatajson.put("end", sdf.format(etime));
									setdatajson.put("endlong", etime);
								}

								if (menue.numericStatus) {

									setdatajson.put("people", peoplenum);
									setdatajson.put("capacity", capacitynum);
									
									try {
										contentsum += capacitynum;
										attrsum += peoplenum;
									} catch (Exception e) {
									}
								}
								
								// 表示日時まで続くイベントの個数を数える
								int count = 1;

								if (tempmap.containsKey(content)) {
									count += tempmap.get(content);
								}

								tempmap.put(content, count);

								setdatajson.put("content", content);
								
								// 属性行スタイル情報にtimeline用のカラー設定があれば、JSONObjectに
								// クラス情報を追加する
								for (BeanMap map : colormaplist) {
									String key = "timeline:" + content;
									if (map.containsKey(key) && map.get(key) != null) {
										setdatajson.put("className", map.get("timeline:" + content));
									}
								}

								Boolean addflg = false;
								
								if(datajosnlist.size()>0) {
									
									// 同じ状態なら連続するタイムラインを作成する
									for(i=0; i < datajosnlist.size(); i++) {
										
										if( datajosnlist.get(i).get("group").toString().equals( setdatajson.get("group").toString()) 
												&& datajosnlist.get(i).get("content").toString().equals( setdatajson.get("content").toString()) ) {

											addflg = false;
											
											long slistDate;
											long ssetDate;
											
											long elistDate;
											long esetDate;
											
											slistDate = Long.parseLong(datajosnlist.get(i).get("startlong").toString());
											ssetDate = Long.parseLong(setdatajson.get("startlong").toString());

											if( ssetDate<=slistDate ) {
												datajosnlist.get(i).put("start", sdf.format(ssetDate));
												datajosnlist.get(i).put("startlong", ssetDate);
											}
											
											elistDate = Long.parseLong(datajosnlist.get(i).get("endlong").toString());
											esetDate = Long.parseLong(setdatajson.get("endlong").toString()) ;
											
											if( elistDate<=esetDate ) {
												datajosnlist.get(i).put("end", sdf.format(esetDate));
												datajosnlist.get(i).put("endlong", esetDate);
											}
											
										}else {
											addflg = true;
										}
									}
								}else {
									addflg = true;
								}
								
								if(addflg) {
									// 各イベントをリストに格納する
									datajosnlist.add(setdatajson);
								
								}
							}
							// 表示用JSONObjectにデータを格納する
							datajson.put("data", datajosnlist);
							datajson.put("dispmode", 0);
						}

						// レイヤー情報JSONObjectを作成する
						setlayer(menue,datajosnlist, dstime, detime, layercount, tempmap);
						layercount++;
						jarray.add(datajson);

						// 項目間のスペースのJSONObjectを作成する
						setspace(menue);

					}
				}
			}

		}
	}
	
	/**
	 * タイムライン画面を表示する.
	 * 
	 * @return フォワード先
	 * @throws ParseException
	 */
	@org.springframework.web.bind.annotation.RequestMapping(value = { "/timeline", "/timeline/index" })
	public String index(Map<String, Object> model) throws ParseException {
		menuelist = new ArrayList<HashMap<String, String>>();

		setDatasJson();
		setupModel(model);
		return "/timeline/index";
	}

	long parseDate(String str) throws ParseException {
		SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
		SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		try {
			return sdf1.parse(str).getTime();
		} catch (ParseException e) {
			return sdf2.parse(str).getTime();
		}
	}

	private List<List<BeanMap>> groupById(List<BeanMap> datas) {
		Long lastId = null;
		List<List<BeanMap>> a = new ArrayList<List<BeanMap>>();
		List<BeanMap> datasForId = new ArrayList<BeanMap>();
		for (BeanMap data : datas) {
			Long nowId = (Long) data.get("_orgid");
			if (lastId == null) {
				lastId = (Long) data.get("_orgid");
			} else if (!lastId.equals(nowId)) {
				lastId = (Long) data.get("_orgid");
				a.add(datasForId);
				datasForId = new ArrayList<BeanMap>();
			}
			datasForId.add(data);
		}
		if (lastId != null)
			a.add(datasForId);

		return a;
	}

	// タイムラインのメニューごとにスペースを入れる
	private void setspace(TimelineMenue menue) {

		JSONObject json = new JSONObject();
		List<JSONObject> jlist = new ArrayList<JSONObject>();
		JSONObject spacejson = new JSONObject();


		Timestamp enddate = new Timestamp(System.currentTimeMillis());

		java.util.Calendar cal = java.util.Calendar.getInstance();
		cal.setTime(enddate);
		cal.add(java.util.Calendar.DATE, -1);

		long stime = cal.getTime().getTime() / (1000 * 60) * 1000 * 60;
		long etime = enddate.getTime() / (1000 * 60) * 1000 * 60;

		json.put("group", "<div id='" + menue.name + "'> </div>");
		json.put("start", sdf.format(new Timestamp(stime)));
		json.put("end", sdf.format(new Timestamp(etime)));
		json.put("content", "<div class='timespace'> </div>");
		json.put("className", "spacegroup");
		jlist.add(json);
		spacejson.put("data", jlist);
		spacejson.put("dispmode", 1);
		jarray.add(spacejson);
	}

	// タイムラインのレイヤ情報を作成する
	private void setlayer(TimelineMenue menue, List<JSONObject> datalist , long dstart, long dend, int count, HashMap<String, Integer> tempmap) {

		JSONObject json = new JSONObject();
		List<JSONObject> jlist = new ArrayList<JSONObject>();
		JSONObject layerjson = new JSONObject();
		
		Map<Long, List<String>> eventmap = new TreeMap<>();
		List<String> statelist = new ArrayList<>();
		List<HashMap.Entry<Long, List<String>>> eventlist = new ArrayList< HashMap.Entry<Long, List<String>>>();
		
		Set<Long> startkeyset = new TreeSet<>();
		List<Long> startkeylist = new ArrayList<>();

		if(!datalist.isEmpty()) {

			for(int i=0; i < datalist.size() ; i++) {
				
				long startkey;
				startkey = Long.parseLong(datalist.get(i).get("startlong").toString()) ;
				startkeyset.add(startkey);
				
			}
			
			for (Long entry : startkeyset) {
				startkeylist.add(entry);
			}
			
			
			for(int i =0; i < startkeylist.size(); i++) {
				
				long startkey;
				long endkey ;
				
				long checkstart;
				long checkend;

				statelist = new ArrayList<String>();
				
				int capasitysum = 0;
				int peoplesum = 0;
				
				startkey = startkeylist.get(i);
				endkey = i +1 < startkeylist.size()?
						startkeylist.get(i+1)
						:dend;
				
				for(int s = 0; s < datalist.size(); s++) {
					
					checkstart= Long.parseLong(datalist.get(s).get("startlong").toString());
					checkend = Long.parseLong(datalist.get(s).get("endlong").toString());
					
					if(checkstart<=startkey && checkend >=endkey){
						
						if (menue.id == rewriteMenues[4]) {
							peoplesum += (int) datalist.get(s).get("people");
							capasitysum += (int) datalist.get(s).get("capacity");
							
						}else {
							statelist.add(datalist.get(s).get("content").toString());
						}
						
					}

				}
				if (menue.id == rewriteMenues[4]) {
					statelist.add("定員合計：" + Integer.toString(capasitysum) + "/" +Integer.toString(i));
					statelist.add("実収容者数合計：" + Integer.toString(peoplesum));
				}

				if(!statelist.isEmpty()) {
					eventmap.put(startkey, statelist);
				}
					
			}
		
			for (HashMap.Entry<Long, List<String>> entry : eventmap.entrySet()) {
				eventlist.add(entry);
			}
			
			for(int i = 0; i < eventlist.size() ; i++) {
				
				json = new JSONObject();
				json.put("group", menue.name + "<div id='togglebtn" + count + "' class='togglebtn'>+</button></div>");
				
				long eventstart = eventlist.get(i).getKey();
				
				json.put("start", sdf.format(eventstart));
				
				if(i+1 < eventlist.size()) {
					long eventend = eventlist.get(i+1).getKey();
					json.put("end", sdf.format(eventend));
				}else {
					json.put("end", sdf.format(dend));
				}	
				
				
				List<String> eventvalue = eventlist.get(i).getValue();
				
				Map<String, Integer> contentmap = new HashMap<>();
				
				for(int j = 0; j < eventvalue.size(); j++) {
					
					int contentcount = 1;
					String contentkey = eventvalue.get(j);
					
					//if (contentmap.containsKey(contentkey)) {
					//	contentcount += contentmap.get(contentkey);
					//}
					if (menue.id == rewriteMenues[4]) {

					}else {
						if (contentmap.containsKey(contentkey)) {
							contentcount += contentmap.get(contentkey);
						}
					}
					contentmap.put(contentkey, contentcount);
				}
				// イベントの個数を表示する
				Iterator<String> iterator = contentmap.keySet().iterator();

				String contesnttext1 = "";
				
				while (iterator.hasNext()) {
					
					String key = iterator.next();
					Integer value = contentmap.get(key);
					
					if (menue.id == rewriteMenues[4]) {
						contesnttext1 += key + "/";
					}else {
						contesnttext1 += key + ":" + value + "/<br>";
					}
				}
				if (menue.id == rewriteMenues[4]) {
					
					json.put("content", contesnttext1.replaceAll("/[0-9]+/$", ""));
				}else {
					json.put("content", contesnttext1.replaceAll("/<br>$", ""));
				}
				
				jlist.add(json);
			}
			
		}
		
		// 地物が生成される前のレイヤ作成
		json = new JSONObject();
		
		json.put("group", menue.name + "<div id='togglebtn" + count + "' class='togglebtn'>+</button></div>");
		
		json.put("start", sdf.format(dstart));
		
		if(!eventlist.isEmpty()) {
			json.put("end", sdf.format(eventlist.get(0).getKey()));
		}else {
			json.put("end", sdf.format(dend));
		}
		String contesnttext = "";

		// 表示日時まで続くイベントの個数を表示する
		Iterator<String> iterator = tempmap.keySet().iterator();

		while (iterator.hasNext()) {
			String key = iterator.next();
			Integer value = tempmap.get(key);
			contesnttext += key + ":" + value + "/<br>";
		}

		if(menue.id == rewriteMenues[0]) {
			contesnttext = "発令なし";
		}
		else if(menue.id == rewriteMenues[1]) {
			contesnttext = "救助状況なし";
		}else if(menue.id == rewriteMenues[2]) {
			contesnttext = "発令なし";
		}else if(menue.id == rewriteMenues[3]) {
			contesnttext = "開設・閉鎖なし";
		}else if (menue.id == rewriteMenues[4]) {
			contesnttext = "実収容者数合計：0/定員合計：0";
		}else{
			contesnttext = "規制なし";
		}
		
		json.put("content",contesnttext.replaceAll("/<br>$", ""));
		
		if(contesnttext.equals("")) {
			json.put("className", "spacegroup");
		}
		
		jlist.add(json);
		layerjson.put("data", jlist);
		layerjson.put("dispmode", 1);

		jarray.add(layerjson);

		
	}

	// 属性行スタイル情報テーブルから、項目にtimelineが含まれるものを取得する
	private void setcolor(int menucount) {

		BeanMap conditions = new BeanMap();

		String parentgridRefkey = (String) request.getParameter("parentgrid_refkey");
		String parentId = (String) request.getParameter("parentId");

		if (StringUtils.isNotEmpty(parentId)) {
			// 検索条件をセット
			conditions.put(parentgridRefkey, parentId);
		}

		// 一覧件数取得
		int count = tablelistcolumnInfoService.getCount(conditions);

		// 一覧内容取得
		List<TablerowstyleInfo> list = new ArrayList<TablerowstyleInfo>();
		if (count > 0) {
			list = tablerowstyleInfoService.findByCondition(conditions, "", "", null, null);
		}
		
		String message = "";

		for (int i = 0; i < list.size(); i++) {
			TablerowstyleInfo info = list.get(i);
			colorjson = new JSONObject();
			// 項目にtimelineが含まれていれば、MapとJsonに詰める
			if (info.val.contains("timeline")) {

				
				if(info.style.matches("#[0-9a-fA-F]{3}|#[0-9a-fA-F]{6}")) {

					colormap.put(info.val, "eventclass" + Integer.toString(i));
					colormaplist.add(colormap);
					
					colorjson.put("classname", "eventclass" + Integer.toString(i));
					colorjson.put("colorcord", info.style);
					colorjsonlist.add(colorjson);
				}else{
					// 16進数のカラーコード以外なら項目のidと値を格納する
					message += info.id + "：" + info.val + ",";
					
				}
				
				
			}
		}
		
		String trimmessage = message.replaceAll(",$", "");

		if(trimmessage.length() != 0) {
			// カラーコード以外の値があったらエラーメッセージを格納する
			errorMessages[menucount] = lang.__("Check attribute item [{0}] settings.", trimmessage) + "\n";
		}

	}


}
