/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
package jp.ecom_plat.saigaitask.action.admin.setupper;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import jakarta.annotation.Resource;
import jakarta.transaction.Status;
import jakarta.transaction.UserTransaction;
import jakarta.validation.Valid;

import org.apache.commons.lang3.StringUtils;
import org.apache.struts.action.ActionMessage;
import org.apache.struts.action.ActionMessages;
import org.seasar.framework.beans.util.BeanMap;
import org.seasar.framework.util.StringUtil;
import org.seasar.struts.util.ActionMessagesUtil;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;

import jp.ecom_plat.map.db.AttrInfo;
import jp.ecom_plat.map.db.FeatureDB;
import jp.ecom_plat.map.db.LayerInfo;
import jp.ecom_plat.map.db.MapDB;
import jp.ecom_plat.map.db.MapInfo;
import jp.ecom_plat.map.db.MapLayerInfo;
import jp.ecom_plat.map.db.UserInfo;
import jp.ecom_plat.map.file.LegendFile;
import jp.ecom_plat.map.file.SLDFile;
import jp.ecom_plat.saigaitask.action.ServiceException;
import jp.ecom_plat.saigaitask.dto.ListDto;
import jp.ecom_plat.saigaitask.entity.db.MapmasterInfo;
import jp.ecom_plat.saigaitask.entity.db.TablemasterInfo;
import jp.ecom_plat.saigaitask.entity.db.TrackData;
import jp.ecom_plat.saigaitask.entity.db.TrackmapInfo;
import jp.ecom_plat.saigaitask.entity.db.TracktableInfo;
import jp.ecom_plat.saigaitask.form.admin.setupper.TrainingmapSettingForm;
import jp.ecom_plat.saigaitask.service.EdituserAttrService;
import jp.ecom_plat.saigaitask.service.MeteoricEarthQuakeService;
import jp.ecom_plat.saigaitask.service.SitecodeAttrService;
import jp.ecom_plat.saigaitask.service.ParentfidAttrService;
import jp.ecom_plat.saigaitask.service.TableService;
import jp.ecom_plat.saigaitask.service.TrackdataidAttrService;
import jp.ecom_plat.saigaitask.service.TrailViewService;
import jp.ecom_plat.saigaitask.service.db.MapmasterInfoService;
import jp.ecom_plat.saigaitask.service.db.TablemasterInfoService;
import jp.ecom_plat.saigaitask.service.db.TrackDataService;
import jp.ecom_plat.saigaitask.service.db.TrackmapInfoService;
import jp.ecom_plat.saigaitask.service.db.TracktableInfoService;
import jp.ecom_plat.saigaitask.service.ecommap.LayerService;
import jp.ecom_plat.saigaitask.service.ecommap.MapService;
import jp.ecom_plat.saigaitask.util.SaigaiTaskDBLang;
import net.sf.json.JSONObject;

/**
 * 自治体セットアッパーの訓練マップ設定アクション
 */
@jp.ecom_plat.saigaitask.action.RequestScopeController
public class TrainingmapSettingAction extends AbstractSetupperAction {

	@Resource protected MapmasterInfoService mapmasterInfoService;
	@Resource protected TablemasterInfoService tablemasterInfoService;
	@Resource protected MapService mapService;
	@Resource protected TableService tableService;
	@Resource protected TrackdataidAttrService trackdataidAttrService;
	@Resource protected EdituserAttrService edituserAttrService;
	@Resource protected ParentfidAttrService parentfidAttrService;
	@Resource protected MeteoricEarthQuakeService meteoricEarthQuakeService;
	@Resource protected LayerService layerService;
	@Resource protected UserTransaction userTransaction;
	@Resource protected TrailViewService trailViewService;
	@Resource protected SitecodeAttrService sitecodeAttrService;
	@Resource protected TracktableInfoService tracktableInfoService;
	@Resource protected TrackDataService trackDataService;
	@Resource protected TrackmapInfoService trackmapInfoService;

	// ActionForm
	TrainingmapSettingForm trainingmapSettingForm;

	// for JSP
	/** 災害地図情報リスト */
	public List<TrackmapInfo> trackmapInfos;

	/** 訓練地図リスト */
	public ListDto trainingmapListDto;
	/** 履歴レイヤリスト */
	public EcommapHistoryContentsLayerListDto historyLayerListDto;
	/** 地図マスター情報 */
	public MapmasterInfo mapmasterInfo;

	// for convert
	/** レイヤID変換マップ<マスタレイヤID, 時系列レイヤID> */
	public Map<String, String> layerIdMap = null;

	DateFormat dfYYYY_MM_DD_HH_MM_SS = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

	public void setupModel(Map<String,Object>model) {
		super.setupModel(model);

		model.put("trainingmapListDto", trainingmapListDto);
		model.put("historyLayerListDto", historyLayerListDto);
		model.put("layerIdMap", layerIdMap);
		model.put("mapmasterInfo", mapmasterInfo);

	}
	/**
	 * 時系列化画面
	 *
	 * @return 表示ページ
	 */
	@org.springframework.web.bind.annotation.RequestMapping(value={"/admin/setupper/trainingmapSetting","/admin/setupper/trainingmapSetting/index"})
	public String index(Map<String,Object>model,
			@Valid @ModelAttribute TrainingmapSettingForm trainingmapSettingForm, BindingResult bindingResult) {
		this.trainingmapSettingForm = trainingmapSettingForm;
		// セットアッパーの初期化
		initSetupper();

		// 表示内容の取得
		content(model, trainingmapSettingForm, bindingResult);
		
		setupModel(model);
		return "/admin/setupper/trainingmapSetting/index";
	}

	/**
	 * 時系列化画面.
	 *
	 * @return 表示ページ
	 */
	@ExceptionHandler(MethodArgumentNotValidException.class)
	@org.springframework.web.bind.annotation.RequestMapping("/admin/setupper/trainingmapSetting/content")
	public String content(Map<String,Object>model,
			@Valid @ModelAttribute TrainingmapSettingForm trainingmapSettingForm, BindingResult bindingResult) {
		this.trainingmapSettingForm = trainingmapSettingForm;
		try {
			if(loginDataDto.isAdmin()==false) {
				throw new ServiceException(lang.__("Admin privilege is required."));
			}

			long localgovinfoid = loginDataDto.getLocalgovinfoid();
			if(localgovinfoid==0) throw new ServiceException(lang.__("Select local gov.<!--2-->"));

			// マスタマップ情報
			mapmasterInfo = mapmasterInfoService.findByLocalgovInfoId(localgovinfoid);
			if(mapmasterInfo==null) throw new ServiceException(lang.__("No master map is configured."));

			// 震度レイヤ情報
			List<String> earthquakeLayerList = meteoricEarthQuakeService.earthquakeLayerDataList();

			// マスタマップレイヤー一覧
			historyLayerListDto = new EcommapHistoryContentsLayerListDto(lang, mapmasterInfo.mapid, earthquakeLayerList);
			for(String msg : historyLayerListDto.msgs) {
				addRequestErrorMessage(bindingResult, msg);
			}
			
			trainingmapListDto = new ListDto();
			
			// 訓練マスタマップレイヤー一覧
			if (mapmasterInfo.trainingmapid != null) {
				trainingmapListDto = new EcommapHistoryContentsLayerListDto(lang, mapmasterInfo.trainingmapid, earthquakeLayerList);
				List<List<String>> sortedTraining = new ArrayList<>();
				for (List<String> values : historyLayerListDto.columnValues) {
					String name = values.get(1);
					boolean isPub = values.get(0).contains("_pub");
					String layerid = "";
					// マスタマップレイヤ一覧順にソート
					for (List<String> trainingValues : trainingmapListDto.columnValues) {
						// 訓練マップにも同名レイヤがあればレイヤIDを表示する。無ければ空欄にする。
						if (name.equals(trainingValues.get(1)) && isPub == trainingValues.get(0).contains("_pub")) {
							layerid = trainingValues.get(0);
							// 同名レイヤが存在した場合先に見つかったレイヤIDが表示されてしまうのでbreakしない
							// break;
						}
					}
					sortedTraining.add(Arrays.asList(layerid,name));
				}
				trainingmapListDto.columnValues = sortedTraining;
			}
			trainingmapListDto.title = lang.__("drill map layer list");
		} catch(Exception e) {
			// エラーをキャッチしたら、ログ出力、ユーザへのエラーメッセージを追加
			logger.error(loginDataDto.logInfo()+ "\n" + lang.__("Can't run history transformation."), e);
			ActionMessages errors = new ActionMessages();
			errors.add(ActionMessages.GLOBAL_MESSAGE, new ActionMessage(e.getMessage(), false));
			//ActionMessagesUtil.addErrors(SpringContext.getRequest(), errors);
			ActionMessagesUtil.addErrors(bindingResult, errors);
		}
		setupModel(model);
		return "/admin/setupper/trainingmapSetting/content";
	}

	/**
	 * 履歴登録情報レイヤリスト
	 */
	public static class EcommapHistoryContentsLayerListDto extends ListDto {

		/** アラームメッセージリスト */
		public List<String> msgs = new ArrayList<String>();

		/** 履歴レイヤでないものを含んでいるか */
		public Boolean containsNONETimeSeriesType = false;

		/**
		 * 指定したeコミマップの地図の履歴登録情報レイヤリストを作成する
		 * @param mapId 地図ID
		 */
		public EcommapHistoryContentsLayerListDto(SaigaiTaskDBLang lang, Long mapId, List<String> earthquakeLayerList) {
			MapDB mapDB = MapDB.getMapDB();

			// リストの作成
			EcommapHistoryContentsLayerListDto listDto = this; //new ListDto();
			listDto.styleId = "ecommap_mapid"+mapId+"_list";
			listDto.title = lang.__("Master map layer list");
			
			//
			// 列情報の設定
			//
			listDto.columnNames.add(lang.__("Layer ID"));
			listDto.typeItems.put(listDto.columnNames.get(listDto.columnNames.size()-1), "text");
			listDto.columnNames.add(lang.__("Layer name<!--2-->"));
			listDto.typeItems.put(listDto.columnNames.get(listDto.columnNames.size()-1), "text");
			// MapLayerInfo
			MapInfo mapInfo = mapDB.getMapInfo(mapId);
			if(mapInfo==null) {
				msgs.add(lang.__("mapID={0} not found.", mapId));
			}
			else {
				for(MapLayerInfo mapLayerInfo : mapInfo.getMapLayerIterable()) {
					if(mapLayerInfo.getLayerType()!=LayerInfo.TYPE_LOCAL) continue;
					// 震度レイヤはリストに出さない
					if(earthquakeLayerList.contains(mapLayerInfo.layerId)) continue;

					// リストへ一行追加
					List<String> values = new ArrayList<String>();
					values.add(mapLayerInfo.layerId);
					values.add(mapLayerInfo.layerName);

					listDto.columnValues.add(values);
				}
			}

			// 履歴レイヤでないものがあるので、エラーメッセージを表示
			if(listDto.containsNONETimeSeriesType) {
				msgs.add(lang.__("Not yet transformed history layer exists. Run history transformation."));
			}
		}
	}
	
	/**
	 * 訓練用マスタマップを作成する
	 * @return 結果ページ
	 */
	@org.springframework.web.bind.annotation.RequestMapping("/admin/setupper/trainingmapSetting/create")
	public ResponseEntity<String> create(Map<String,Object>model,
			@Valid @ModelAttribute TrainingmapSettingForm trainingmapSettingForm, BindingResult bindingResult) {
		this.trainingmapSettingForm = trainingmapSettingForm;
		
		// 訓練マップを作成
		boolean success = createMap(trainingmapSettingForm.copy);
		
		JSONObject json = new JSONObject();
		json.put("success", success);
		
		setupModel(model);
		
		final HttpHeaders httpHeaders = new HttpHeaders();
		httpHeaders.setContentType(MediaType.APPLICATION_JSON_UTF8);
		return new ResponseEntity<String>(json.toString(), httpHeaders, HttpStatus.OK);
	}
	
	
	protected boolean createMap(int copy) {
		boolean success = false;
		try {
	        userTransaction.begin();
	        
	        MapDB mapDB = MapDB.getMapDB();
	        // 訓練マスタマップID
	        long mapid;
	    	try {
	    		MapmasterInfo pmasterInfo = mapmasterInfoService.findByLocalgovInfoId(loginDataDto.getLocalgovinfoid());
	        	if(pmasterInfo==null) throw new ServiceException(lang.__("Disaster map not created because no map master info specified."));
	        	
	        	String mapname = lang.__("[Training]")+localgovInfoService.findByLocalgovinfoid(loginDataDto.getLocalgovinfoid()).get(0).pref;
	        	mapid = mapService.createMap(pmasterInfo.mapid, pmasterInfo.mapgroupid, mapname, pmasterInfo.communityid, loginDataDto.getEcomUser(), "");
	        	
	        	// 過去の訓練災害のmapidを更新
	        	List<TrackData> trainingDatas = trackDataService.findByLocalgovinfoid(loginDataDto.getLocalgovinfoid(), true);
	        	for (TrackData trainingData : trainingDatas) {
	        		if (trainingData.isTraining()) {
		        		long tmapid = trainingData.trackmapinfoid;
		        		TrackmapInfo trackmapInfo = trackmapInfoService.findById(tmapid);
		        		if (trackmapInfo != null) {
		        			trackmapInfo.mapid = mapid;
		        			trackmapInfoService.update(trackmapInfo);
		        		}
	        		}
	        	}
	        	
	        	// eコミユーザID
	        	UserInfo userInfo = mapDB.getAuthIdUserInfo(loginDataDto.getEcomUser());
	        	
	        	// 地図情報
	        	MapInfo mapInfo = mapDB.getMapInfo(mapid);
	        	// 地図情報（マスタマップ）
				MapInfo pmapInfo = mapDB.getMapInfo(pmasterInfo.mapid);

				List<TablemasterInfo> tablelist = tablemasterInfoService.findByMapmasterInfoId(pmasterInfo.id);
				// マスタ用レイヤID(key)と災害用レイヤID(value)のマップ
				Map<String, String> layerIdMap = new HashMap<String, String>();

				List<MapLayerInfo> mapLayerInfos = null;

				//基本地図項目を共有
				mapLayerInfos = layerService.shareMapLayer(pmasterInfo.mapid, mapid, LayerInfo.GROUPTYPE_BASE);
				for(MapLayerInfo mapLayerInfo : mapLayerInfos) {
					// レイヤIDは変わらない
					layerIdMap.put(mapLayerInfo.layerId, mapLayerInfo.layerId);
				}

				logger.info("layerService.shareMapLayer GROUPTYPE_BASE");

				//主題図（画像）項目を共有
				mapLayerInfos = layerService.shareMapLayer(pmasterInfo.mapid, mapid, LayerInfo.GROUPTYPE_OVERLAY);
				for(MapLayerInfo mapLayerInfo : mapLayerInfos) {
					// レイヤIDは変わらない
					layerIdMap.put(mapLayerInfo.layerId, mapLayerInfo.layerId);
				}

				logger.info("layerService.shareMapLayer GROUPTYPE_OVERLAY");

				//主題図項目を共有
				mapLayerInfos = layerService.shareMapLayer(pmasterInfo.mapid, mapid, LayerInfo.GROUPTYPE_REFERENCE);
				for(MapLayerInfo mapLayerInfo : mapLayerInfos) {
					// レイヤIDは変わらない
					layerIdMap.put(mapLayerInfo.layerId, mapLayerInfo.layerId);
				}

				logger.info("layerService.shareMapLayer GROUPTYPE_REFERENCE");

				// KML項目をコピー
				mapLayerInfos = layerService.shareMapLayer(pmasterInfo.mapid, mapid, LayerInfo.TYPE_KML);
				for(MapLayerInfo mapLayerInfo : mapLayerInfos) {
					// レイヤIDは変わらない
					layerIdMap.put(mapLayerInfo.layerId, mapLayerInfo.layerId);
				}
				
				// 震度レイヤ情報
				List<String> earthquakeLayerList = meteoricEarthQuakeService.earthquakeLayerDataList();

				// マスタマップレイヤー一覧
				historyLayerListDto = new EcommapHistoryContentsLayerListDto(lang, pmasterInfo.mapid, earthquakeLayerList);
				
				// tablelistの順番をマスタマップに合わせる
				Map<String, Integer> order = new HashMap<>();
				for (int i = 0; i < historyLayerListDto.getColumnValues().size(); i++) {
					order.put(historyLayerListDto.columnValues.get(i).get(0), i);
				}
				
				tablelist.sort(Comparator.comparingInt(t -> order.getOrDefault(t.layerid, Integer.MAX_VALUE)));

				//登録情報を共有
				for (TablemasterInfo table : tablelist) {
					// どちらのコピー方法を選んでも引用は引用のまま
					if (TablemasterInfo.COPY_SHARE.equals(table.copy) && !StringUtil.isEmpty(table.layerid)) {
						// レイヤがあるかどうか
						LayerInfo layerInfo = MapDB.getMapDB().getLayerInfo(table.layerid);
						if(layerInfo==null) {
							logger.warn(table.layerid+" not found. fail shareMapLayer");
						}
						// 属性ID trackdataid が未追加なら追加する
						trackdataidAttrService.alterTableAddTrackdataidColumnIfNotExists(table.layerid);
						// 属性ID st_edituser が未追加なら追加する
						edituserAttrService.alterTableAddEdituserColumnIfNotExists(table.layerid);
						// 属性ID st_sitecode が未追加なら追加する
						sitecodeAttrService.alterTableAddSitecodeColumnIfNotExists(table.layerid);
						// 属性ID 親ID（st_parentfid） が未追加なら追加する
						parentfidAttrService.alterTableAddParendfidColumnIfNotExists(table.layerid);
						layerService.shareMapLayer(pmasterInfo.mapid, mapid, table.layerid);
						// レイヤIDは変わらない
						layerIdMap.put(table.layerid, table.layerid);

						//テーブルマスター情報の訓練用のレイヤIDとテーブルIDを更新
						table.traininglayerid = table.layerid;
						table.trainingtablename = table.tablename;
						tablemasterInfoService.update(table);
					}
				}

				logger.info("layerService.shareMapLayer");

				// 登録情報をコピー
				for (TablemasterInfo table : tablelist) {
					if (!StringUtil.isEmpty(table.layerid)) {
						// レイヤがあるかどうか
						LayerInfo layerInfo = MapDB.getMapDB().getLayerInfo(table.layerid);
						if(layerInfo==null) {
							logger.warn(table.layerid+" not found. fail cloneMapLayer");
							continue;
						}

						// ビューレイヤがテーブルマスタに指定されている場合
						if(layerInfo.isViewLayer() 
								// まだコピーしていない場合
								&& !layerIdMap.containsKey(layerInfo.layerId)) {
							logger.warn(lang.__("A view layer is specified in the table master info. The view cannot be copied because not expected.")
									+" tablemasterinfoid="+table.id+" layerid="+table.layerid);
							continue;
						}

						// 軌跡レイヤ
						if (layerInfo.layerId.endsWith("_trail")) {
							continue;
						}

						// 属性ID trackdataid が未追加なら追加する
						trackdataidAttrService.alterTableAddTrackdataidColumnIfNotExists(table.layerid);
						// 属性ID st_edituser が未追加なら追加する
						edituserAttrService.alterTableAddEdituserColumnIfNotExists(table.layerid);
						// 属性ID st_sitecode が未追加なら追加する
						sitecodeAttrService.alterTableAddSitecodeColumnIfNotExists(table.layerid);
						// 属性ID 親ID（st_parentfid） が未追加なら追加する
						parentfidAttrService.alterTableAddParendfidColumnIfNotExists(table.layerid);

						String layerId = null;
						try {
							// FIXME: テーブルマスタ情報のコピーフラグに応じたレイヤ複製
							if(TablemasterInfo.COPY_NOFEATURE.equals(table.copy)
									|| TablemasterInfo.COPY_ALL.equals(table.copy)
									|| TablemasterInfo.COPY_LATEST.equals(table.copy))
							{
								// レイヤのコピー
								layerId = layerService.cloneMapLayer(pmasterInfo.mapid, mapid, table.layerid, loginDataDto.getEcomUser(), trainingmapSettingForm.copy);
							}
						} catch (Exception e) {
							logger.error("fail clone layer "+table.name+"("+table.layerid+")", e);
						}

						if (layerId == null) continue;// レイヤがない

						// 複製したレイヤ情報
						LayerInfo cloneLayerInfo = mapDB.getLayerInfo(layerId);

						// 共通SLD、地図固有SLD、マルチSLD、マルチSLD JSONファイルをコピー
						layerService.copySLD(pmapInfo, table.layerid, mapid, layerId);

						try {
							// LEGENDのコピー
							LegendFile.copyLegendFile(0, pmasterInfo.mapid, table.layerid, mapid, layerId);
						} catch (Exception e) { logger.error(e.getMessage(), e); }

						// レイヤIDは変わる
						layerIdMap.put(table.layerid, layerId);

						//テーブルマスター情報の訓練用のレイヤIDとテーブルIDを更新
						table.traininglayerid = layerId;
						table.trainingtablename = layerId;
						tablemasterInfoService.update(table);

						// 公開ビューレイヤを持っていたならば、コピーレイヤも公開ビューをcloneする。
						// cloneMapPubView
						if(layerInfo!=null && StringUtil.isNotEmpty(layerInfo.getPubView())
								// まだコピーしていない場合
								&& !layerIdMap.containsKey(layerInfo.getPubView())) {

							String clonePubView = layerService.clonePubView(layerInfo, pmapInfo, cloneLayerInfo, mapInfo, userInfo);
							// 必要なら以下でレイヤ情報をリロードする。※getPubView()が未セットのため。
							//cloneLayerInfo = mapDB.getLayerInfo(cloneLayerInfo.layerId);

							// 親グループ変換で必要になるので変換レイヤIDをセット
							layerIdMap.put(layerInfo.getPubView(), clonePubView);
						}
						
						// uuidの追加
						if (cloneLayerInfo!=null && cloneLayerInfo.uuidEnabled) {
							cloneLayerInfo.setUUIDEnabled(true, /*concurrently*/true);
						}

						// マスタマップに軌跡レイヤが存在すれば訓練マスタマップにも作成
						if (trailViewService.exists(loginDataDto.getLocalgovinfoid(), table.layerid)) {
							trailViewService.create(loginDataDto.getLocalgovinfoid(), mapid, table.traininglayerid, true);
							// 軌跡レイヤがテーブルマスタ情報に登録されていればそちらも更新
							TablemasterInfo master = tablemasterInfoService.findByLayerId(table.layerid + "_trail");
							if (master != null) {
								master.trainingtablename = master.traininglayerid = layerId + "_trail";
								tablemasterInfoService.update(master);
							}
							// SLD ファイルをコピーする
							layerService.copySLD(pmapInfo, table.layerid + "_trail", mapid, layerId + "_trail");
						}
						
						// 過去の訓練災害のlayeridを更新
						for (TrackData trainingData : trainingDatas) {
							if (trainingData.isTraining()) {
								TracktableInfo tracktableInfo = tracktableInfoService.findByTablemasterInfoIdAndTrackDataId(table.id, trainingData.id);
								if (tracktableInfo != null) {
									tracktableInfo.layerid = layerId;
									tracktableInfo.tablename = layerId;
									tracktableInfoService.update(tracktableInfo);
								}
							}
			        	}
					}
				}

				logger.info("layerService.cloneMapLayer");

				// マスタ地図情報
				MapInfo mastermapInfo = mapDB.getMapInfo(pmasterInfo.mapid);
				if (mastermapInfo == null) mastermapInfo = mapDB.getMapInfo(pmasterInfo.mapid);
				if (mastermapInfo == null) throw new ServiceException(lang.__("Map info not found. (mid = {0})", pmasterInfo.mapid));

				// 災害用地図情報
				MapInfo disastermapInfo = mapDB.getMapInfo(mapid);
				if (disastermapInfo == null) disastermapInfo = mapDB.getMapInfo(mapid);
				if (disastermapInfo == null) throw new ServiceException(lang.__("Map info not found. (mid = {0})", mapid));

				// == ここから地図設定のコピー ==
				for (MapLayerInfo mastermapLayerInfo : mastermapInfo.getMapLayerIterable()) {
					LayerInfo masterlayerInfo = mapDB.getLayerInfo(mastermapLayerInfo.layerId);
					// レイヤが削除されていたら出力しない
					if (masterlayerInfo == null || masterlayerInfo.status == LayerInfo.STATUS_DELETED) continue;

					// 項目グループレイヤをコピー
					if (masterlayerInfo.type==LayerInfo.TYPE_LOCAL_GROUP) {
						String newLayerId = layerService.cloneMapLayer(pmasterInfo.mapid, mapid, masterlayerInfo.layerId, loginDataDto.getEcomUser(), TablemasterInfo.COPY_NOFEATURE);
						layerIdMap.put(masterlayerInfo.layerId, newLayerId);
					}
				}

				logger.debug("layerIdMap(mastermap to trackmap): "+layerIdMap);

				for (MapLayerInfo mastermapLayerInfo : mastermapInfo.getMapLayerIterable()) {
					LayerInfo masterlayerInfo = mapDB.getLayerInfo(mastermapLayerInfo.layerId);
					// レイヤが削除されていたら出力しない
					if (masterlayerInfo == null || masterlayerInfo.status == LayerInfo.STATUS_DELETED) continue;

					// 親グループがあれば災害用レイヤにも反映
					if(StringUtil.isNotEmpty(mastermapLayerInfo.parent)) {
						String disasterParent = layerIdMap.get(mastermapLayerInfo.parent);
						if(StringUtil.isNotEmpty(disasterParent)) {
							// 災害用レイヤを取得
							String disasterLayerId = layerIdMap.get(masterlayerInfo.layerId);
							if (StringUtil.isNotEmpty(disasterLayerId)) {
								MapLayerInfo mapLayerInfo = mapDB.getMapLayerInfo(mapid, disasterLayerId);
								if (mapLayerInfo != null) {
									mapLayerInfo.parent = disasterParent;
									mapDB.updateMapLayerInfo(disastermapInfo, mapLayerInfo);
								}
							}
						}
					}
				}
				// 訓練地図IDを更新
				pmasterInfo.trainingmapid = mapid;
				mapmasterInfoService.update(pmasterInfo);
					
				//4号様式など、固定テーブル情報のコピー
				tablelist = tablemasterInfoService.findByMapmasterInfoId(0L);
				
				logger.info("trainingmap="+mapid);
				
				success = true;

	    	} catch (Exception e) {
	    		//e.printStackTrace();
				logger.error(e.getMessage(), e);
				// ServiceException ならそのままなげる
				if(e instanceof ServiceException) throw (ServiceException) e;
			}

		} catch (Exception e) {
			logger.error(loginDataDto.logInfo(), e);
			try {
				userTransaction.setRollbackOnly();
			} catch (Exception e1) {logger.error(loginDataDto.logInfo(), e1);}
			// ServiceException ならそのままなげる
			if(e instanceof ServiceException) throw (ServiceException) e;
		} finally {
			try {
				if (userTransaction.getStatus() == Status.STATUS_ACTIVE) {
					userTransaction.commit();
				} else {
					userTransaction.rollback();
				}
			} catch (Exception e) {logger.error(loginDataDto.logInfo(), e);}
		}
		return success;

	}
	
	/**
	 * マスタマップレイヤから訓練地図マスタにコピーする
	 * @return 結果ページ
	 */
	@org.springframework.web.bind.annotation.RequestMapping(value="/admin/setupper/trainingmapSetting/layerCopy", produces="application/json")
	public ResponseEntity layerCopy(Map<String,Object>model,
			@Valid @ModelAttribute TrainingmapSettingForm trainingmapSettingForm, BindingResult bindingResult) {
		this.trainingmapSettingForm = trainingmapSettingForm;
		final HttpHeaders httpHeaders= new HttpHeaders();
		httpHeaders.setContentType(MediaType.APPLICATION_JSON_UTF8);
		
		boolean pub = false;
		boolean trail = false;
		if (trainingmapSettingForm.layerid.contains("_trail")) {
			trail = true;
			trainingmapSettingForm.layerid = trainingmapSettingForm.layerid.replace("_trail", "");
		}
		TablemasterInfo tablemasterInfo = tablemasterInfoService.findByLayerId(trainingmapSettingForm.layerid);
		if (tablemasterInfo == null) {
			if (trainingmapSettingForm.layerid.contains("_pub")) {
				pub = true;
				trainingmapSettingForm.layerid = trainingmapSettingForm.layerid.replace("_pub", "");
				tablemasterInfo = tablemasterInfoService.findByLayerId(trainingmapSettingForm.layerid);
			}
		}
		JSONObject json = new JSONObject();
		// 地図マスター情報が登録されていなければエラー
		if (tablemasterInfo == null || tablemasterInfo.mapmasterinfoid == null) {
			json.put("msg", lang.__("Failed to copy layer."));
			return new ResponseEntity<String>(json.toString(), httpHeaders, HttpStatus.OK);
		}
		MapmasterInfo mapmasterInfo = mapmasterInfoService.findById(tablemasterInfo.mapmasterinfoid);
		MapDB mapDB = MapDB.getMapDB();
		String traininglayerid = tablemasterInfo.traininglayerid;
		// 訓練マップが作成されていなければレイヤのコピー不可
		if (mapmasterInfo.trainingmapid == null) {
			json.put("msg", lang.__("Create drill map."));
			return new ResponseEntity<String>(json.toString(), httpHeaders, HttpStatus.OK);
		}
		LayerInfo trainingLayerInfo = layerService.getLayerInfo(traininglayerid);
		
		// layeridとtraininglayeridが一致(複製せずに引用)の場合は何もしない
		if (StringUtils.isNotEmpty(tablemasterInfo.layerid) && tablemasterInfo.layerid.equals(tablemasterInfo.traininglayerid)) {
			json.put("msg", lang.__("This layer cannot be duplicated."));
			return new ResponseEntity<String>(json.toString(), httpHeaders, HttpStatus.OK);
		}
		
		try {
			// 訓練用レイヤが作成されていなければ作成
			if (trainingLayerInfo == null) {
				traininglayerid = layerService.cloneMapLayer(mapmasterInfo.mapid, mapmasterInfo.trainingmapid, trainingmapSettingForm.layerid, loginDataDto.getEcomUser(), trainingmapSettingForm.copy);
				
				// 複製したレイヤ情報
				LayerInfo cloneLayerInfo = mapDB.getLayerInfo(traininglayerid);

				Map<String, String> layerIdMap = new HashMap<String, String>();
				// レイヤIDは変わる
				layerIdMap.put(trainingmapSettingForm.layerid, traininglayerid);

				//テーブルマスター情報の訓練用のレイヤIDとテーブルIDを更新
				tablemasterInfo.traininglayerid = traininglayerid;
				tablemasterInfo.trainingtablename = traininglayerid;
				tablemasterInfoService.update(tablemasterInfo);

				// 公開ビューレイヤを持っていたならば、コピーレイヤも公開ビューをcloneする。
				// cloneMapPubView
				
				// eコミユーザID
	        	UserInfo userInfo = mapDB.getAuthIdUserInfo(loginDataDto.getEcomUser());
				// 地図情報
	        	MapInfo mapInfo = mapDB.getMapInfo(mapmasterInfo.trainingmapid);
	        	// 地図情報（マスタマップ）
				MapInfo pmapInfo = mapDB.getMapInfo(mapmasterInfo.mapid);
				LayerInfo layerInfo = mapDB.getLayerInfo(trainingmapSettingForm.layerid);
				if(layerInfo!=null && StringUtil.isNotEmpty(layerInfo.getPubView())
						// まだコピーしていない場合
						&& !layerIdMap.containsKey(layerInfo.getPubView())) {

					String clonePubView = layerService.clonePubView(layerInfo, pmapInfo, cloneLayerInfo, mapInfo, userInfo);
					// 必要なら以下でレイヤ情報をリロードする。※getPubView()が未セットのため。
					//cloneLayerInfo = mapDB.getLayerInfo(cloneLayerInfo.layerId);

					// 親グループ変換で必要になるので変換レイヤIDをセット
					layerIdMap.put(layerInfo.getPubView(), clonePubView);
				}
				
				// uuidの追加
				if (cloneLayerInfo!=null && cloneLayerInfo.uuidEnabled) {
					cloneLayerInfo.setUUIDEnabled(true, /*concurrently*/true);
				}
				
			} else {
				// マスタマップの属性設定をコピー
				LayerInfo layerInfo = layerService.getLayerInfo(trainingmapSettingForm.layerid);
				Iterator<AttrInfo> iterator = layerInfo.getAttrIterable().iterator();
				while (iterator.hasNext()) {
					AttrInfo attrInfo = iterator.next();
					if (attrInfo.attrId.equals("trackdataid") || attrInfo.attrId.equals("st_edituser"))
						continue;
	
					// 属性を追加
					if (trainingLayerInfo.getAttrInfo(attrInfo.attrId) == null) {
						mapDB.insertAttrInfo(trainingLayerInfo, attrInfo);
						trainingLayerInfo.addAttrInfo(attrInfo);
						mapDB.insertAttrColumn(traininglayerid, attrInfo.attrId, "text");
					// 属性の更新
					} else {
						mapDB.deleteAttrInfo(trainingLayerInfo, attrInfo.attrId);
						mapDB.insertAttrInfo(trainingLayerInfo, attrInfo);
					}
					mapDB.updateGeoServerFeature(trainingLayerInfo);
				}
	
				UserInfo userInfo = mapDB.getAuthIdUserInfo(loginDataDto.getEcomUser());
				
				// 最新データのみ複製
				if (trainingmapSettingForm.copy == 1) {
					// 訓練用レイヤに登録されているfeatureを全削除しておく
					if (tableService.getCount(traininglayerid) > 0 ) {
						FeatureDB.deleteFeatures(userInfo, trainingLayerInfo, null, false, null);
					}
					
					// マスタマップレイヤのfeatureを訓練用レイヤにコピー
					List<BeanMap> result = tableService.selectAll(trainingmapSettingForm.layerid);
	
					for (BeanMap map : result) {
						HashMap<String, String> attribute = new HashMap<String, String>();
						iterator = layerInfo.getAttrIterable().iterator();
						while (iterator.hasNext()) {
							AttrInfo attrInfo = iterator.next();
							if (attrInfo.attrId.equals("trackdataid") || attrInfo.attrId.equals("st_edituser"))
								continue;
							if (map.containsKey(attrInfo.attrId)) {
								String key = attrInfo.attrId;
								String value = null;
								if (map.get(key) != null) {
									value = map.get(key).toString();
								}
								attribute.put(key, value);
							}
						}
						String wkt = "";
						if (map.get("theGeom") != null) {
							wkt = map.get("theGeom").toString();
						}
						FeatureDB.insertFeature(userInfo, traininglayerid, wkt, attribute);
					}
					// データを空の状態で複製
				} else if (trainingmapSettingForm.copy == 3) {
					// 訓練用レイヤに登録されているfeatureを全削除しておく
					if (tableService.getCount(traininglayerid) > 0 ) {
						FeatureDB.deleteFeatures(userInfo, trainingLayerInfo, null, false, null);
					}
					if (pub) {
						// マスタマップレイヤのfeatureを訓練用レイヤにコピー
						List<BeanMap> result = tableService.selectAll(trainingmapSettingForm.layerid);
						
						for (BeanMap map : result) {
							HashMap<String, String> attribute = new HashMap<String, String>();
							iterator = layerInfo.getAttrIterable().iterator();
							while (iterator.hasNext()) {
								AttrInfo attrInfo = iterator.next();
								if (attrInfo.attrId.equals("trackdataid") || attrInfo.attrId.equals("st_edituser"))
									continue;
								if (map.containsKey(attrInfo.attrId)) {
									String key = attrInfo.attrId;
									String value = null;
									if (map.get(key) != null) {
										value = map.get(key).toString();
									}
									attribute.put(key, value);
								}
							}
							String wkt = "";
							if (map.get("theGeom") != null) {
								wkt = map.get("theGeom").toString();
							}
							attribute.put("_pub","false");
							FeatureDB.insertFeature(userInfo, traininglayerid, wkt, attribute);
						}
						
					}
				}
				// 軌跡レイヤの再作成
				if (trailViewService.exists(loginDataDto.getLocalgovinfoid(), traininglayerid)) {
					// 軌跡レイヤが存在していたら削除
					try {
						trailViewService.drop(mapmasterInfo.trainingmapid, traininglayerid);
					} catch (Exception e) { logger.error(e.getMessage(), e); }
					// 軌跡レイヤの作成
					trailViewService.create(loginDataDto.getLocalgovinfoid(), mapmasterInfo.trainingmapid, traininglayerid, true);
					// 軌跡レイヤがテーブルマスタ情報に登録されていればそちらも更新
					TablemasterInfo master = tablemasterInfoService.findByLayerId(trainingmapSettingForm.layerid + "_trail");
					if (master != null) {
						master.trainingtablename = master.traininglayerid = traininglayerid + "_trail";
						tablemasterInfoService.update(master);
					}
					// SLD ファイルをコピーする
					MapInfo pmapInfo = mapDB.getMapInfo(mapmasterInfo.mapid);
					layerService.copySLD(pmapInfo, trainingmapSettingForm.layerid + "_trail", mapmasterInfo.trainingmapid, traininglayerid + "_trail");
				}
			}
			MapInfo pmapInfo = mapDB.getMapInfo(mapmasterInfo.mapid);
			// 共通SLD、地図固有SLD、マルチSLD、マルチSLD JSONファイルをコピー
			layerService.copySLD(pmapInfo, trainingmapSettingForm.layerid, mapmasterInfo.trainingmapid, traininglayerid);

			try {
				// LEGENDのコピー
				LegendFile.copyLegendFile(0, mapmasterInfo.mapid, trainingmapSettingForm.layerid, mapmasterInfo.trainingmapid, traininglayerid);
			} catch (Exception e) { logger.error(e.getMessage(), e); }
			
			json.put("msg", lang.__("Duplication completed."));

		} catch (Exception e) {
			logger.error(e.getMessage(), e);
		}

		setupModel(model);
		return new ResponseEntity<String>(json.toString(), httpHeaders, HttpStatus.OK);
	}
}
