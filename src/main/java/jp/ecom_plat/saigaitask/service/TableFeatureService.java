package jp.ecom_plat.saigaitask.service;

import java.lang.reflect.Field;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import jakarta.annotation.Resource;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.seasar.framework.util.ClassUtil;
import org.seasar.framework.util.FieldUtil;
import org.seasar.framework.util.StringUtil;

import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.Point;

import jp.ecom_plat.map.db.ExMapDB;
import jp.ecom_plat.map.db.FeatureDB;
import jp.ecom_plat.map.db.FeatureResult;
import jp.ecom_plat.map.db.FeatureResult.FileResult;
import jp.ecom_plat.map.db.FeatureResultList;
import jp.ecom_plat.map.db.LayerInfo;
import jp.ecom_plat.map.db.MapDB;
import jp.ecom_plat.map.db.UserInfo;
import jp.ecom_plat.map.exception.EcommapConflictException;
import jp.ecom_plat.map.util.GeometryUtils;
import jp.ecom_plat.saigaitask.action.ServiceException;
import jp.ecom_plat.saigaitask.dto.LoginDataDto;
import jp.ecom_plat.saigaitask.dto.UndoDto;
import jp.ecom_plat.saigaitask.entity.db.AutocompleteInfo;
import jp.ecom_plat.saigaitask.entity.db.HistorytableInfo;
import jp.ecom_plat.saigaitask.entity.db.LocalgovInfo;
import jp.ecom_plat.saigaitask.entity.db.TablecalculateInfo;
import jp.ecom_plat.saigaitask.entity.db.TablecalculatecolumnInfo;
import jp.ecom_plat.saigaitask.entity.db.TablemasterInfo;
import jp.ecom_plat.saigaitask.entity.db.TracktableInfo;
import jp.ecom_plat.saigaitask.service.db.AutocompleteDataService;
import jp.ecom_plat.saigaitask.service.db.AutocompleteInfoService;
import jp.ecom_plat.saigaitask.service.db.HistorytableInfoService;
import jp.ecom_plat.saigaitask.service.db.TablecalculateInfoService;
import jp.ecom_plat.saigaitask.service.db.TablecalculatecolumnInfoService;
import jp.ecom_plat.saigaitask.service.ecommap.MapService;
import jp.ecom_plat.saigaitask.util.SAStrutsUtil;
import jp.ecom_plat.saigaitask.util.TimeUtil;
import jp.ecom_plat.saigaitask.util.XicsUtil;

/**
 * システムテーブルのレコードや、レイヤの地物を登録/更新/削除するサービスです。
 * ListAction および SlimerAction を統合し、ここで定義しなおしました。
 */
@org.springframework.stereotype.Service
public class TableFeatureService extends BaseService {

	/** Logger */
	protected Logger logger = LogManager.getLogger(TableFeatureService.class);

	/** ログイン情報 */
	@Resource public LoginDataDto loginDataDto;

	@Resource protected MapService mapService;
	@Resource protected AutocompleteInfoService autocompleteInfoService;
	@Resource protected AutocompleteDataService autocompleteDataService;
	@Resource protected HistorytableInfoService historytableInfoService;
	@Resource protected HistoryTableService historyTableService;
	@Resource protected TrackdataidAttrService trackdataidAttrService;
	@Resource protected EdituserAttrService edituserAttrService;
	@Resource protected ParentfidAttrService parentfidAttrService;
	@Resource protected TablecalculateInfoService tablecalculateInfoService;
	@Resource protected TablecalculatecolumnInfoService tablecalculatecolumnInfoService;
	@Resource protected EvalService evalService;
	@Resource protected TableService tableService;
	@Resource protected TriggerAlertService triggerAlertService;
	@Resource protected Sip4dZipMicroService sip4dZipMicroService;

	/**
	 * 
	 * @param master テーブルマスタ
	 * @param ttbl 記録テーブル情報
	 * @param features 更新データ（登録の場合は fid=0 とする）
	 * @param isAddColumn 追記属性フラグ
	 * @param delfids 削除fid
	 * @throws EcommapConflictException
	 * @throws Exception
	 */
	public long execute(TablemasterInfo master, TracktableInfo ttbl,
			Map<Long, HashMap<String, String>> features, HashMap<String, Boolean> isAddColumn, List<Long> delfids) throws EcommapConflictException, Exception {
		return execute(master, ttbl, features, isAddColumn, delfids, /*updateUpdatecolumn*/true);
	}

	/**
	 *
	 * @param master テーブルマスタ
	 * @param ttbl 記録テーブル情報
	 * @param features 更新データ（登録の場合は fid=0 とする）
	 * @param isAddColumn 追記属性フラグ
	 * @param delfids 削除fid
	 * @param updateUpdatecolumn 更新日時項目の更新フラグ
	 *         trueで従来通り更新日時で自動入力する。
	 *         手動入力する場合はfalse
	 * @throws EcommapConflictException
	 * @throws Exception
	 */
	public long execute(TablemasterInfo master, TracktableInfo ttbl,
			Map<Long, HashMap<String, String>> features, HashMap<String, Boolean> isAddColumn, List<Long> delfids,
			boolean updateUpdatecolumn) throws EcommapConflictException, Exception {

		long fid = 0;

		// 親子連動フラグ
		boolean parent2childUpdate = true;

		Timestamp time = new Timestamp(TimeUtil.newDate().getTime());
		String now = TimeUtil.getEcomDatetimeFormatter().format(LocalDateTime.now());

		// システムテーブルの準備
		String table = ttbl!=null ? ttbl.tablename : master.tablename;
		String layerid = ttbl!=null ? ttbl.layerid : master.layerid;

		// 履歴テーブル
		HistorytableInfo htbl = null;

		// レイヤの準備
		MapDB mapDB = MapDB.getMapDB();
		UserInfo userInfo = null;
		LayerInfo layerInfo = null;
		if(StringUtil.isNotEmpty(layerid)) {
			layerInfo = mapDB.getLayerInfo(layerid);
			table = layerid;
			userInfo = mapDB.getAuthIdUserInfo(loginDataDto.getEcomUser());
			if(userInfo==null) {
				throw new ServiceException(lang.__("e-community map user not found."));
			}
			// 属性チェック
			trackdataidAttrService.checkIfExists(layerInfo);
			edituserAttrService.checkIfExists(layerInfo);
			// 履歴レイヤの取得
			if(ttbl != null){
				htbl = historyTableService.findOrCreateByTracktableInfo(ttbl, layerInfo);
			}
		}

		// 親ID属性の対応
		Parent2ChildUpdateOpts parent2ChildUpdateOpts = null;
		if(parent2childUpdate) {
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

		
		// 地物のループ
		for(Map.Entry<Long, HashMap<String, String>> entry : features.entrySet()) {
			fid = entry.getKey().longValue();
			HashMap<String, String> attribute = entry.getValue();

			// 新規登録、更新、削除などを行う
			fid = _execute(master, ttbl, isAddColumn, delfids, updateUpdatecolumn,
					time, now, table, layerid, htbl, mapDB, userInfo, layerInfo, fid, attribute,
					parent2childUpdate, parent2ChildUpdateOpts);
		}
		
		return fid;
	}

	/**
	 *
	 * @param master テーブルマスタ
	 * @param ttbl 記録テーブル情報
	 * @param features 更新データ（登録の場合は fid=0 とする）
	 * @param isAddColumn 追記属性フラグ
	 * @param delfids 削除fid
	 * @param updateUpdatecolumn 更新日時項目の更新フラグ
	 *         trueで従来通り更新日時で自動入力する。
	 *         手動入力する場合はfalse
	 * @throws EcommapConflictException
	 * @throws Exception
	 */
	public long _execute(TablemasterInfo master, TracktableInfo ttbl,
			HashMap<String, Boolean> isAddColumn, List<Long> delfids,
			boolean updateUpdatecolumn,
			// ローカル変数
			Timestamp time, String now,
			// システムテーブルの準備
			String table, String layerid,
			// 履歴テーブル
			HistorytableInfo htbl,
			// レイヤの準備
			MapDB mapDB, UserInfo userInfo, LayerInfo layerInfo,
			// 地物と属性
			long fid, HashMap<String, String> attribute,
			// 親ID属性の対応
			boolean parent2childUpdate, Parent2ChildUpdateOpts parent2ChildUpdateOpts) throws EcommapConflictException, Exception {

		Long orgid = null;

		{

			boolean isCreate = fid==0l;
			boolean isDelete = (delfids!=null && delfids.contains(fid));
			boolean isUpdate = !(isCreate|isDelete);

			boolean isUpdateTimeChange = false; // 2018.12.01 高度化


			//
			// システムテーブルとeコミレイヤの共通前処理
			//
			// 登録/更新の場合、オートコンプリートの保存とトリガーを実行する
			if(!isDelete) {
				for(Map.Entry<String, String> attrEntry : attribute.entrySet()) {
					String attrid = attrEntry.getKey();
					String value = attrEntry.getValue();

					/* 最終更新日の一括入力は使わなくなった。
					 * 最終更新日の列があるリストだと自動入力されない問題があるので、コメントアウト
					if( attrid.equals(master.updatecolumn) ) { // 2018.12.01 高度化
						isUpdateTimeChange = true;
					}
					*/

					//オートコンプリート
					if (StringUtil.isNotEmpty(value)) {
						AutocompleteInfo autoInfo = autocompleteInfoService.get(loginDataDto.getLocalgovinfoid(), loginDataDto.getGroupid(), master.id, attrid);
						autocompleteDataService.set(autoInfo.id, value);
					}

					// 更新する属性で、アラートをトリガーする
					triggerAlertService.trigger(master.id, attrid, value);

				}
			}

			//
			// システムテーブル、eコミレイヤの個別処理
			//
			// eコミマップのテーブル
			if(StringUtil.isNotEmpty(layerid)) {
				//UNDO用データを準備
				UndoDto undo = new UndoDto();
				undo.tablemasterinfoid = master.id;
				undo.layerid = layerid;
				undo.orgid = fid;

				// 削除処理
				if (isDelete) {
					// 履歴レイヤの場合は、更新すると gid が変化するので、更新時に指定した time_from から gid を取得する。
					long gid = 0;
					if(LayerInfo.TimeSeriesType.HISTORY==layerInfo.timeSeriesType) {
						gid = ExMapDB.getHistoryFeatureId(layerid, fid, new Date[]{time});
					}

					// 削除実行ユーザを編集者として記録
					mapService.deleteFeature(userInfo, layerInfo, fid);
					undo.gid = gid;
					undo.editmode = UndoDto.DELETE;
					loginDataDto.getUndoList().add(undo);

					// X-ICS同期
					sip4dZipMicroService.export(loginDataDto, master.id, fid, new Vector(), new Vector());
					return fid;
				}

				// 親IDのみ変更かチェックする
				boolean updateOnlyParentfid = parentfidAttrService.isUpdateOnlyParentfid(attribute);

				// trackdataid 属性の更新チェック
				// trackdataid 属性の指定がなければログイン中の trackdataid を自動付与
				if(attribute.containsKey(TrackdataidAttrService.TRACKDATA_ATTR_ID)==false) {
					attribute.put(TrackdataidAttrService.TRACKDATA_ATTR_ID, String.valueOf(loginDataDto.getTrackdataid()));
				}

				//属性更新日時をセット
				if ( isUpdateTimeChange == false ) // 2018.12.01 高度化：イフ文１行追加
				if (!StringUtil.isEmpty(master.updatecolumn)
						// 地図画面、リスト画面、およびカルテ画面から手動による時刻設定に対応
						&& updateUpdatecolumn)
					attribute.put(master.updatecolumn, now);

				// 履歴の場合は時間を指定する
				if(LayerInfo.TimeSeriesType.HISTORY==layerInfo.timeSeriesType) {
					attribute.put("time_from", time.toString());
				}

				// 編集者も更新項目として追加
				if(StringUtil.isEmpty(attribute.get(EdituserAttrService.EDITUSER_ATTR_ID))) {
					if(EdituserAttrService.hasEdituserAttr(layerInfo)) {
						attribute.put(EdituserAttrService.EDITUSER_ATTR_ID, loginDataDto.getLoginName());
					}
				}


				// WKT の取得
				boolean updateGeometry = attribute.containsKey("theGeom");
				String wkt = attribute.get("theGeom");
				if(updateGeometry) attribute.remove("theGeom");
				if (StringUtil.isEmpty(wkt)) updateGeometry = false;
				//住所から座標を取得 は一時的に無効
				//if (!StringUtil.isEmpty(master.addresscolumn) && master.addresscolumn.equals(ids[1]))
				//	wkt = getWktFromAddress(data.value);

				// リスト画面でも位置情報があれば座標、UTMコードを自動入力するよう修正
				if(wkt!=null) {
					try {
						//座標をカラムに登録
						if(!StringUtil.isEmpty(master.coordinatecolumn)){
							String xy = null;
							if(StringUtil.isNotEmpty(wkt)) {
								Geometry geom = GeometryUtils.getGeometryFromWKT(wkt);
								Point pt = geom.getCentroid();
								DecimalFormat df = new DecimalFormat("0.00000");
								xy = "("+df.format(pt.getX())+","+ df.format(pt.getY())+")";
							}
							attribute.put(master.coordinatecolumn, xy);
						}
						if (StringUtil.isNotEmpty(master.mgrscolumn)) {
							String mgrs = tableService.getCoordinateNoSpace(wkt, true, master.mgrsdigit);
							attribute.put(master.mgrscolumn, mgrs);
						}
					}catch(Exception e) {
						logger.error("", e);
					}
				}


				// 更新処理
				if (isUpdate) {

					// 更新用 Attribute はＤＢから取得したものを元にして、リクエストパラメータで上書きする
					boolean attrGrouped = true;
					int resultGeomType = FeatureDB.GEOM_TYPE_GEOM; // ジオメトリを取得する必要がないが、取得しない方法がないので WKT を取得する
					FeatureResult featureResult = FeatureDB.getFeatureContent(layerInfo, fid, attrGrouped, resultGeomType, /*bbox*/null, /*timeParam*/null);
					HashMap<String, String> updateAttribute = ExMapDB.getAttributes(featureResult);
					// 入力値で上書き
					for (Map.Entry<String, String> attrEntry : attribute.entrySet()) {
						String attrId = attrEntry.getKey();
						String attrVal = attrEntry.getValue();
						String oldval = updateAttribute.get(attrId);
						// 公開フラグがnullならfalseに
						if (attrId.equals("_pub") && attrVal.isEmpty()) {
							attrVal = "false";
						}
						// 追記処理
						if(isAddColumn!=null && SAStrutsUtil.defalutValue(isAddColumn.get(attrId), false)) {
							updateAttribute.put(attrId, (StringUtil.isNotEmpty(oldval) ? oldval : "")+attrVal);
						}
						else {
							updateAttribute.put(attrId, attrVal);
						}
					}

					// 親ID属性の対応
					if(parent2ChildUpdateOpts!=null) {
						// 親IDが未指定（＝ユーザがブラウザで入力）の場合は、子の直接編集はNG
						if(StringUtil.isEmpty(parent2ChildUpdateOpts.parentid)) {
							// 親ID属性が空で指定された場合
							if(attribute.containsKey(ParentfidAttrService.PARENTFID_ATTR_ID) &&
									StringUtil.isEmpty(attribute.get(ParentfidAttrService.PARENTFID_ATTR_ID))) {
								// 親IDの解除は可能とする。編集OK。
							}
							// 親IDを設定済みの場合
							else if(parentfidAttrService.hasParent(featureResult)) {
								// 親IDのみ変更の場合
								if(updateOnlyParentfid) {
									// 親IDが設定済みでも、親IDのみ変更は許可する
								}
								else {
									// 親が登録されている地物は、直接編集不可のため、ここで更新処理終了。
									logger.debug("[parent2ChildUpdate] skip update fid="+fid+" (hasParent)");

									return fid;
								}
							}
							else {
								// 親IDが未設定なら、直接編集してOKのためこのまま更新処理を続行する
							}

							// ただし、親IDを新規設定の場合は、循環していないかチェックする
							if(attribute.containsKey(ParentfidAttrService.PARENTFID_ATTR_ID) &&
									StringUtil.isNotEmpty(attribute.get(ParentfidAttrService.PARENTFID_ATTR_ID))) {

								// 編集地物のUUID
								String uuid = featureResult.metaInfo.uuid.toString();

								// 地物ID方式の循環チェック（数値で判定なので高速？）　ただし、_uuidで検索できないので保留。
//									// 親地物IDリスト
//									List<Long> parentfids = new ArrayList<Long>();
//									
//									// 今回保存しようとしている親ID(UUID)の地物を検索
//									// 親IDリストに追加
//									String parentid = attribute.get(ParentfidAttrService.PARENTFID_ATTR_ID);
//									FeatureResultList featureResultList = parentfidAttrService.searchFeature(layerid, parentid);
//									if(featureResultList!=null && 0<featureResultList.countResult()) {
//										// 親地物IDリストに登録
//										for(int featureResultListIdx=0; featureResultListIdx<featureResultList.countResult(); featureResultListIdx++) {
//											FeatureResult parentFeature = featureResultList.getResult(featureResultListIdx);
//											parentfids.add(parentFeature.featureId);
//										}
//									}
//
//									// 子地物を検索して循環チェック
//									if(parentfidAttrService.isCirculated(layerid, uuid, parentfids)) {
//										throw new ServiceException(lang.__("Cannot save due to circular parent ID."));
//									}

								// UUID方式で循環チェック（文字列で判定）
								// 親UUIDリスト
								List<String> parentuuids = new ArrayList<>();
								// 今回保存しようとしている親ID(UUID)をUUIDリストに登録
								String parentuuid = attribute.get(ParentfidAttrService.PARENTFID_ATTR_ID);
								parentuuids.add(parentuuid);

								// 自分自身のUUIDを設定した場合
								boolean isSelfUUID = parentuuid.equals(uuid);
								
								// 自分自身のUUIDまたは、子地物を検索して循環チェック
								if(isSelfUUID || parentfidAttrService.isCirculatedByUUID(layerid, uuid, parentuuids)) {
									throw new ServiceException(lang.__("Cannot save due to circular parent ID."));
								}

							}
						}
						// 親ID指定時は、親の更新属性情報を使って、子の連動処理を行う
						else {
							updateAttribute = parent2ChildUpdateOpts.updateAttribute;
						}
					}

					//座標値 ありの更新の場合
					if(updateGeometry) {
						FeatureDB.updateFeature(userInfo, layerid, fid, wkt, updateAttribute, /*timestamp*/null);
					}
					// 属性のみの更新の場合
					else {
						// 属性の更新
						// 履歴レイヤ対応のため、tableService.update から eコミマップの関数を使うように変更
						//tableService.update(ids[0], ids[1], ids[2], fid, value);
						FeatureDB.updateFeatureAttribute(userInfo, layerid, fid, updateAttribute, /*timestamp*/null);
					}

					logger.debug("datas : UPDATE ecommap");

					// 履歴レイヤの場合は、更新すると gid が変化するので、更新時に指定した time_from から gid を取得する。
					if(LayerInfo.TimeSeriesType.HISTORY==layerInfo.timeSeriesType) {
						orgid = fid;
						fid = ExMapDB.getHistoryFeatureId(layerid, fid, new Date[]{time});
					}

					// X-ICS 同期
					if(XicsUtil.isEnable()) {
						sip4dZipMicroService.export(loginDataDto, ttbl.getTablemasterinfoid(), orgid, new Vector<FileResult>(), new Vector<FileResult>());
					}

					/*
					 * リストの更新の時は座標の更新は行わない
					 *
					//住所から座標を取得
					String wkt = null;
					if (!StringUtil.isEmpty(master.addresscolumn) && master.addresscolumn.equals(ids[1]))
						wkt = getWktFromAddress(data.value);
					//座標取得
					if(!StringUtil.isEmpty(master.coordinatecolumn) && master.coordinatecolumn.equals(ids[1]) && wkt!=null){
						//update時に住所から座標を取得すると、本来の正しい位置からずれてしまう可能性があるので、
						//既存の値があった場合はupdateしない
						String curVal = tableService.getEcomColValue(ids[0], ids[1], ids[3]);
						if(curVal != null && curVal.length()>0 ){
							//リストからの位置取得は、リストからの位置指定ができるまでは、住所からの座標取得の場合のみ
							try{
								Geometry geom = GeometryUtils.getGeometryFromWKT(wkt);
								Point pt = geom.getCentroid();
								String xy = "("+String.valueOf(pt.getX())+","+ String.valueOf(pt.getY())+")";
								tableService.update(ids[0], ids[1], ids[2], Long.parseLong(ids[3]), xy);
							}catch (Exception e){
								logger.error("localgovermentid : "+loginDataDto.getLocalgovinfoid()+", groupid : "+loginDataDto.getGroupid());
								logger.error("", e);
								throw new ServiceException(e);
							}
						}
					}
					*/

					//UNDO情報の設定
					undo.gid = fid;
					undo.editmode = UndoDto.MODIFY;
					loginDataDto.getUndoList().add(undo);

					// 親ID属性の対応
					if(parent2ChildUpdateOpts!=null) {

						// 親地物ID　_orgid or gid
						Long parentfid = orgid!=null?orgid:fid;

						// 連動属性
						HashMap<String, String> childupdateAttribute = new HashMap<String, String>();
						for (Map.Entry<String, String> attrEntry : attribute.entrySet()) {
							String attrId = attrEntry.getKey();
							childupdateAttribute.put(attrId, updateAttribute.get(attrId));
						}
						// 更新属性から連動不要な属性を抜く（念のため）
						// 親ID属性は連動しない
						updateAttribute.remove(ParentfidAttrService.PARENTFID_ATTR_ID);
						childupdateAttribute.remove(ParentfidAttrService.PARENTFID_ATTR_ID);

						// 更新済みの地物IDとして追加
						parent2ChildUpdateOpts.fids.add(parentfid);
						logger.debug("[parent2ChildUpdate] #"+parent2ChildUpdateOpts.fids.size()
							+" UPDATE featureId="+parentfid
							+" LV"+parent2ChildUpdateOpts.level
							+" parentid="+parent2ChildUpdateOpts.parentid);

						// 親UUID
						String parentid = featureResult.metaInfo.uuid.toString();

						// このUUIDの子地物を検索する
						HashMap<String, String> searchattr = new HashMap<String, String>();
						searchattr.put(ParentfidAttrService.PARENTFID_ATTR_ID, parentid);
						FeatureResultList featureResultList = mapService.searchFeatureList(0L, "admin", layerid, searchattr);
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
									opts.updateAttribute = childupdateAttribute;
									opts.fids = parent2ChildUpdateOpts.fids;

									// 子地物の新規登録、更新、削除などを行う
									Long childfid = childFeature.featureId;
									fid = _execute(master, ttbl, isAddColumn, delfids, updateUpdatecolumn,
											time, now, table, layerid, htbl, mapDB, userInfo, layerInfo, childfid, updateAttribute,
											parent2childUpdate, opts);
								}
							}
						}
					}
				}
				else if(isCreate) {

					// サイトコードを追加
					if(SitecodeAttrService.hasSitecodeAttr(layerInfo)) {
						attribute.put(SitecodeAttrService.SITECODE_ATTR_ID, loginDataDto.getLocalgovInfo().sitecode);
					}
					fid = mapService.insertFeature(userInfo.authId, layerid, wkt, attribute);

					// X-ICS 同期
					if(XicsUtil.isEnable()) {
						sip4dZipMicroService.export(loginDataDto, ttbl.getTablemasterinfoid(), fid, new Vector<FileResult>(), new Vector<FileResult>());
					}

					//座標取得
					/*if(!StringUtil.isEmpty(master.coordinatecolumn) && wkt!=null){
						//リストからの位置取得は、リストからの位置指定ができるまでは、住所からの座標取得の場合のみ
						try{
							Geometry geom = GeometryUtils.getGeometryFromWKT(wkt);
							Point pt = geom.getCentroid();
							String xy = "("+String.valueOf(pt.getX())+","+ String.valueOf(pt.getY())+")";
							tableService.update(table, master.coordinatecolumn, ids[2], fid, xy);
						}catch (Exception e){
							logger.error("localgovermentid : "+loginDataDto.getLocalgovinfoid()+", groupid : "+loginDataDto.getGroupid());
							logger.error("", e);
							throw new ServiceException(e);
						}
					}*/
					//UNDO情報の設定
					undo.gid = fid;
					undo.orgid = fid;
					undo.editmode = UndoDto.CREATE;
					loginDataDto.getUndoList().add(undo);
				}

				//
				// eコミレイヤの後処理
				//

				//計算
				// 履歴レイヤの場合は _orgid を利用するのではなく、gid を指定して履歴編集という形で計算結果を保存する
				List<TablecalculateInfo> calcList = tablecalculateInfoService.findByTablemasterInfoId(master.id);
				for (TablecalculateInfo calc : calcList) {
					Object val = evalService.eval(calc, layerid, table, fid);
					TablecalculatecolumnInfo ccol = tablecalculatecolumnInfoService.findById(calc.tablecalculatecolumninfoid);
					tableService.update(table, ccol.columnname, "gid", fid, val!=null ? val.toString() : null);
				}

			}
			// その他のテーブル
			else {
				//テーブル名からEntityのクラスを取得
				Class<?> entityClass = tableService.getEntity(table);
				Object entityObj = ClassUtil.newInstance(entityClass);
				if(isUpdate|isDelete) entityObj = tableService.selectById(entityClass, table, fid);

				// 削除処理
				if (isDelete) {
					//if (ids[3].equals(value))
					tableService.deleteByEntity(entityObj);
					logger.debug("datas : DELETE NOT ecommap");
					return fid;
				}

				// 属性値をセット
				for (Map.Entry<String, String> attrEntry : attribute.entrySet()) {
					String attrId = attrEntry.getKey();
					String attrVal = attrEntry.getValue();
					tableService.setFieldValue(entityClass, entityObj, attrId, attrVal);
					boolean add = isAddColumn!=null && isAddColumn.get(attrId);
					if(add) {
						Field field = entityClass.getField(attrId);
						String oldval = (String) FieldUtil.get(field, entityObj);
						tableService.setFieldValue(entityClass, entityObj, attrId, (StringUtil.isNotEmpty(oldval) ? oldval : "")+attrVal);
					}
					else {
						tableService.setFieldValue(entityClass, entityObj, attrId, attrVal);
					}
				}

				//属性更新日時をセット
				if ( isUpdateTimeChange == false ) // 2018.12.01 高度化：イフ文１行追加
				if (!StringUtil.isEmpty(master.updatecolumn))
					tableService.setFieldValue(entityClass, entityObj, master.updatecolumn, now);

				//trackdataidをセット
				tableService.setFieldValue(entityClass, entityObj, "trackdataid", String.valueOf(loginDataDto.getTrackdataid()));

				// 更新処理
				if (isUpdate) {
					tableService.updateByEntity(entityObj);
					logger.debug("datas : UPDATE NOT ecommap");
				}
				// 登録処理
				else if(isCreate) {
					tableService.insertByEntity(entityObj);

					//ID取得
					Field f = ClassUtil.getField(entityClass, "id");
					if (f != null) {
						Object oid = FieldUtil.get(f, entityObj);
						if (oid != null){
							fid = ((Long)oid).longValue();
						}
					}
				}
			}

			//
			// システムテーブル、eコミレイヤの地物の共通後処理
			//
			if(isCreate | isUpdate) {
				//履歴テーブルに記録
				if(htbl != null)
					historyTableService.log(ttbl, htbl, fid, layerInfo);
			}
		}
		if (orgid != null)
			return orgid;
		return fid;
	}

	public static class Parent2ChildUpdateOpts {

		// 親ID
		public String parentid;
		
		// 親地物の更新属性
		public HashMap<String, String> updateAttribute;

		// 何世代目か 1:親、2:子、3:孫...
		public Long level = 1L;

		// 更新済み地物IDリスト（循環による無限ループ対策）
		public List<Long> fids = new ArrayList<>();
	}

}
