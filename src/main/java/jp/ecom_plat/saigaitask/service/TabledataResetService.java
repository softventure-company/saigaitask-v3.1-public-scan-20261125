/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
package jp.ecom_plat.saigaitask.service;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.annotation.Resource;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.seasar.extension.jdbc.JdbcManager;
import org.seasar.framework.util.StringUtil;

import jp.ecom_plat.map.db.AttrInfo;
import jp.ecom_plat.map.db.ExMapDB;
import jp.ecom_plat.map.db.LayerInfo;
import jp.ecom_plat.map.db.LayerInfo.TimeSeriesType;
import jp.ecom_plat.map.db.MapDB;
import jp.ecom_plat.map.db.UserInfo;
import jp.ecom_plat.saigaitask.action.AbstractAction;
import jp.ecom_plat.saigaitask.action.ServiceException;
import jp.ecom_plat.saigaitask.entity.db.StationclassInfo;
import jp.ecom_plat.saigaitask.entity.db.TableresetcolumnData;
import jp.ecom_plat.saigaitask.entity.db.TracktableInfo;
import jp.ecom_plat.saigaitask.service.db.TableresetcolumnDataService;
import jp.ecom_plat.saigaitask.service.db.TracktableInfoService;
import jp.ecom_plat.saigaitask.util.SaigaiTaskDBLang;

/**
 * 災害終了時に地物のデータリセットを行うサービスクラス
 */
@org.springframework.stereotype.Service
public class TabledataResetService extends BaseService{

	@jakarta.annotation.Resource protected SaigaiTaskDBLang lang;
	@Resource
	protected TableService tableService;
	@Resource
	protected TracktableInfoService tracktableInfoService;
	@Resource
	protected TableresetcolumnDataService tableresetcolumnDataService;
	@Resource
	protected StationService stationService;
	@Resource
	protected JdbcManager jdbcManager;

	/** 体制のデフォルト値 */
    String getNO_STATION_NAME() {
    	return lang.__("No system");
    }
	/** Logger */
	protected Logger logger = LogManager.getLogger(AbstractAction.class);

	/**
	 * 時系列レイヤに対し、特定の日時の過去データでリセットする
	 * 本機能は、全ての災害が終了した時に呼ばれる事を想定している
	 * @param userInfo : ecommapのUserInfo
	 * @param resetReq : リセット情報 JSON
	 * @param endtime  : 災害終了時間(UTCではなく通常のシステム時間)
	 * @throws Exception
	 */
	public void dataReset(String ecomuser, String resetReq, Timestamp endtime) throws Exception{

		MapDB mapDB = MapDB.getMapDB();
		UserInfo userInfo = mapDB.getAuthIdUserInfo(ecomuser);
		if(userInfo==null) {
			throw new ServiceException(lang.__("e-community map user not found."));
		}

		// 時系列データ(UTC対応は必要なくなった？)
		Timestamp time = endtime == null ? new Timestamp(System.currentTimeMillis()) : endtime;
		//Timestamp time = endtime == null ? new Timestamp(TimeUtil.newDate().getTime() ): new Timestamp(TimeUtil.newUTCDate(endtime.getTime()).getTime());
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
		SimpleDateFormat sdf_timefrom = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		//String now = sdf.format(time);

		JSONObject obj = new JSONObject(resetReq);
		if(obj.has("resetLayers") && obj.has("restoretime") ){
			// 復元ポイント yyyy/MM/dd HH:mm:ssの形式
			String restoreTime = obj.optString("restoretime");
			JSONArray resetArr = obj.getJSONArray("resetLayers");
			if(resetArr != null && StringUtils.isNotEmpty(restoreTime)){
				// レイヤ情報の取得
				for(int i = 0; i < resetArr.length(); i++){
					JSONObject resetObj = resetArr.getJSONObject(i);
					if(resetObj.has("layerid") && resetObj.has("attrs")){
						String layerid = resetObj.optString("layerid");
						// layeridが空なら何もしない
						if (StringUtils.isEmpty(layerid)) {
							continue;
						}
						// 属性情報の取得
						JSONArray resetAttrs = resetObj.getJSONArray("attrs");
						// レイヤ全体を復元ポイントに戻すかどうか（図形含む）
						boolean allreset = true;
						// リセット対象となる属性情報を格納する
						List<String> resetAttrList = new ArrayList<String>();
						// 部分リセット用にリセット対象以外のカラムを格納
						List<String> noResetAttrList = new ArrayList<String>();

						for(int j = 0; j < resetAttrs.length(); j++){
							JSONObject attrObj = resetAttrs.getJSONObject(j);
							if(attrObj.has("attrid") && attrObj.has("reset")){
								boolean resetBool = attrObj.getBoolean("reset");
								if(resetBool){
									resetAttrList.add(attrObj.optString("attrid"));
								}else{
									noResetAttrList.add(attrObj.optString("attrid"));
									allreset = false;
								}
							}
						}
						if(resetAttrList.size() == 0) continue;
						// レイヤInfo
						LayerInfo layerInfo = MapDB.getMapDB().getLayerInfo(layerid);
						// 履歴テーブルのみ対象とする
						if(TimeSeriesType.HISTORY!=layerInfo.timeSeriesType) continue;

						// 復元ポイントのDate配列(UTC対応)
						//Date restoreDateUTC = TimeUtil.newUTCDate( sdf.parse(restoreTime).getTime() );
						Date restoreDateUTC = new Date(sdf.parse(restoreTime).getTime());
						//Date[] restoreDateArr = new Date[]{restoreDateUTC};
						//Date[] nowDateArr = new Date[]{TimeUtil.newDate()};

						// 2019/07/11 ogawa 10万を超す大量データのリセットに対応
						try {
							// リセット対象データ全てにtime_to=現在時刻 - 1で更新する
							Date utcTimeFrom = new Date(time.getTime()-1000);
							int cnt = jdbcManager.updateBySql("update "+layerid+" set time_to=? where gid >= (select min(gid) from "+layerid+" where time_to='infinity') and time_to='infinity'", Timestamp.class).params(utcTimeFrom).execute();

							// オールリセットなら、リセット時間の属性情報でそのまま上書き
							if(allreset){
								// 復元時間のデータをSelectしてそのままInsertする(オールリセットの場合はthe_geomも実施)
								// select * from c147 where _orgid=26044 and (time_from <= '2019-07-11 12:32:04.706'::timestamp without time zone) AND (time_to >= '2019-07-11 12:32:04.706'::timestamp without time zone);
								jdbcManager.updateBySql("INSERT INTO "+layerid+" ( "+ String.join(",", resetAttrList)  +",mid,status,userid,created,_orgid,the_geom,st_edituser,time_from,time_to) "
										+"SELECT "+ String.join(",", resetAttrList) +",mid,status,userid,created,_orgid,the_geom,st_edituser,?,'infinity' FROM "+layerid+" WHERE time_from::timestamp without time zone <= ? and time_to::timestamp without time zone >= ?", Timestamp.class,Timestamp.class,Timestamp.class).params(utcTimeFrom,restoreDateUTC,restoreDateUTC).execute();
							}
							// 部分リセットなら、リセット対象の属性のみを更新(WKTはそのまま)するため、Insert文を生成してバルクインサート
							else{
								// リセット属性にresettableを付ける
								StringBuilder sb = new StringBuilder();
								for(String str : resetAttrList) {
									if(sb.length() > 0) sb.append(",");
									sb.append("resettable." + str);
								}
								for(String str : noResetAttrList) {
									sb.append(",orgtable." + str);
								}

								jdbcManager.updateBySql("WITH resettable as (SELECT * FROM "+layerid+" WHERE time_from::timestamp without time zone <= ? AND time_to::timestamp without time zone >= ?),"
										+"orgtable as (SELECT * FROM "+layerid+" WHERE time_from::timestamp without time zone <= ? AND time_to::timestamp without time zone >= ?) "
										+"INSERT INTO "+layerid+" ( "+ String.join(",", resetAttrList) + "," + String.join(",", noResetAttrList) +",mid,status,userid,created,_orgid,the_geom,st_edituser,time_from,time_to) "
										+"SELECT "+ sb.toString() +",resettable.mid,resettable.status,resettable.userid,resettable.created,resettable._orgid,resettable.the_geom,resettable.st_edituser,?,'infinity' FROM resettable INNER JOIN orgtable ON (resettable._orgid = orgtable._orgid)", Timestamp.class,Timestamp.class,Timestamp.class,Timestamp.class,Timestamp.class).params(restoreDateUTC,restoreDateUTC,utcTimeFrom,utcTimeFrom,utcTimeFrom).execute();

								//SqlLogRegistry registry = SqlLogRegistryLocator.getInstance();
								//SqlLog sqlLog = registry.getLast();
								//System.out.println(sqlLog.toString());
							}
						}catch(Exception e) {
							e.printStackTrace();
						}

						/*
						// 現在登録されているデータの一覧を取得する
						List<BeanMap> result = tableService.selectAll(layerid, "desc", "");
						for(BeanMap map : result){
							if(map.containsKey("gid")){
								// 履歴レイヤでは_orgidを利用する
								long fid = (long)map.get("_orgid");

								// 復元ポイントの属性情報を取得
								FeatureResult restoreResult = FeatureDB.getFeatureContent(layerInfo, fid, false, FeatureDB.GEOM_TYPE_GEOM, null, restoreDateArr);
								// リセット時間に属性が存在しなかった場合は削除する
								if(restoreResult == null || restoreResult.countAttrResult() == 0){
									// 時系列レイヤでは第四引数は利用していないようなのでNull
									FeatureDB.deleteFeature(userInfo, layerid, fid, null, nowDateArr[0]);
									continue;
								}

								// 復元ポイントの図形
								String restoreWKT = restoreResult.getWKT();
								// Hashmapに変換
								HashMap<String, String> restore_attributes = ExMapDB.getAttributes(restoreResult);
								// trackdataidは0で固定
								restore_attributes.put("trackdataid", "0");

								long newFid = 0;
								// オールリセットなら、リセット時間の属性情報でそのまま上書き
								if(allreset){
									restore_attributes.put("time_from", sdf_timefrom.format(time));
									newFid = FeatureDB.insertFeatureHistory(layerInfo, fid, restoreWKT, restore_attributes, userInfo);
								}
								// 部分リセットなら、リセット対象の属性のみを更新(WKTはそのまま)
								else{
									// 現在の属性値を取得
									FeatureResult nowResult = FeatureDB.getFeatureContent(layerInfo, fid, false, FeatureDB.GEOM_TYPE_GEOM, null, nowDateArr);
									String nowWKT = nowResult.getWKT();
									HashMap<String, String> now_attributes = ExMapDB.getAttributes(nowResult);
									// 属性更新
									for(String str : resetAttrList){
										now_attributes.put(str, restore_attributes.get(str));
									}
									now_attributes.put("time_from", sdf_timefrom.format(time));
									newFid = FeatureDB.insertFeatureHistory(layerInfo, fid, nowWKT, now_attributes, userInfo);
								}
								// 更新したfidが0なら警告を出す
								if(newFid == 0){
									logger.warn("LayerReset -> newFid = 0");
								}
							}
						}
						*/
					}
				}
			}
		}
	}

	/**
	 * ecommapの属性情報一覧を取得
	 * 属性情報取得の際、リセット対象となる属性があればreset=trueとする
	 * @param layerId : eコミ layerid
	 * @param resetcolumnDataList : テーブルリセット属性情報id
	 * @return 属性情報一覧のJSONArray
	 * @throws JSONException
	 */
	public JSONArray layerInfoAttrName(String layerId, Long tablemasterinfoid) throws JSONException{
		JSONArray arr = new JSONArray();
		MapDB mapDB = MapDB.getMapDB();
		LayerInfo layerInfo = mapDB.getLayerInfo(layerId);
		// リセット対象属性を取得
		List<TableresetcolumnData> resetcolumnDataList = resetColumnList(tablemasterinfoid);
		Map<String, TableresetcolumnData> resetcolumnMap = new HashMap<>();
		for(TableresetcolumnData data : resetcolumnDataList) {
			resetcolumnMap.put(data.attrid, data);
		}
		
		// 属性の取得
		for(AttrInfo attrInfo : layerInfo.getAttrIterable()) {
			// trackdataidとst_edituserは表示しない
			if(attrInfo.attrId.equals("trackdataid")) continue;
			if(attrInfo.attrId.equals("st_edituser")) continue;
			if(attrInfo.attrId.equals("st_sitecode")) continue;
			JSONObject obj = new JSONObject();
			obj.put("attrid", attrInfo.attrId);
			obj.put("attrname", attrInfo.name);
			obj.put("reset", resetcolumnMap.containsKey(attrInfo.attrId));
			arr.put(obj);
		}
		if(StringUtil.isNotEmpty(layerInfo.getPubView())) {
			JSONObject obj = new JSONObject();
			obj.put("attrid", "_pub");
			obj.put("attrname", ExMapDB.getPublicAttrName());
			obj.put("reset", resetcolumnMap.containsKey("_pub"));
			arr.put(obj);
		}
		return arr;
	}

	/**
	 * リセットフラグがtrueのtracktableInfoListを取得する
	 * @param trackmapinfoid : loginDataDto.getTrackmapinfoid()
	 * @return
	 */
	public List<TracktableInfo> resetTableList(long trackmapinfoid){
		return tracktableInfoService.findByTrackmapInfoAndResetLayerId(trackmapinfoid);
	}

	/**
	 * リセット対象属性情報を取得
	 * @return
	 */
	public List<TableresetcolumnData> resetColumnList(Long tablemasterinfoid){
		return tableresetcolumnDataService.findByTablemasterinfoId(tablemasterinfoid);
	}

	/**
	 * 体制名が体制なしならtrue, それ以外はfalse
	 */
	public String isStationOFF(){
		// 現在の体制名を取得
		String stationName = stationService.getLoginCurrentSationName();
		// 体制未設定？は体制発令はしていないのでtrueで返却
		if(stationName == null) return "true";
		// 体制なしならtrue
		if(stationName.equals(getNO_STATION_NAME())) return "true";
		StationclassInfo currentStationClassInfo = stationService.getLoginCurrentStationclassInfo();
		if(currentStationClassInfo==null) {
			throw new ServiceException(lang.__("Set system type of current system ({0}).", stationService.getLoginCurrentSationName()));
		}
		// 体制区分の体制IDが解除ならtrue
		if(currentStationClassInfo.stationid==0) return "true";
		// それ以外は、発令されていると判断してfalse
		return "false";
	}

}
