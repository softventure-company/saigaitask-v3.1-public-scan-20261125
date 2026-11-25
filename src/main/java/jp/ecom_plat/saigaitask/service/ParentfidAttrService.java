/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
package jp.ecom_plat.saigaitask.service;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;

import jakarta.annotation.Resource;

import org.apache.log4j.Logger;
import org.seasar.framework.util.StringUtil;

import jp.ecom_plat.map.db.AttrInfo;
import jp.ecom_plat.map.db.FeatureResult;
import jp.ecom_plat.map.db.FeatureResultList;
import jp.ecom_plat.map.db.LayerInfo;
import jp.ecom_plat.map.db.MapDB;
import jp.ecom_plat.saigaitask.action.ServiceException;
import jp.ecom_plat.saigaitask.service.ecommap.MapService;
import jp.ecom_plat.saigaitask.util.Config;

/**
 * 同じレイヤの地物間で1対多の親子関係に対応するための 親ID（st_parentfid）属性を
 * 登録情報レイヤに追加するサービスクラスです.
 * 
 * 親IDには、_uuidのUUIDを設定します。（_orgidではありません）
 * 
 * @since 3.0
 */
@org.springframework.stereotype.Service
public class ParentfidAttrService extends BaseService {

	Logger logger = Logger.getLogger(ParentfidAttrService.class);

	public @Resource TableService tableService; 
	public @Resource MapService mapService; 
	
	/** st_parentfid 属性ID */
	public static final String PARENTFID_ATTR_ID = "st_parentfid";
	public static final String PARENTFID_ATTR_ID_CAMEL =
			jp.ecom_plat.saigaitask.util.StringUtil.snakeToCamel(PARENTFID_ATTR_ID);

	/** st_parentfid 属性名称 */
	public String PARENTFID_ATTR_NAME() {
		return Config.getString("PARENTFID_ATTR_NAME", lang.__("Parent ID"));
	};
	/** st_parentfid 属性、本システムの表示名 */
	public String PARENTFID_ATTR_DISPLAY() {
		return Config.getString("PARENTFID_ATTR_DISPLAY", lang.__("Parent ID"));
	};

	/**
	 * 登録情報レイヤに st_parentfid 属性を追加する。
	 * @param layerId
	 * @return 成功/失敗
	 */
	public boolean alterTableAddParendfidColumnIfNotExists(String layerId) {
		MapDB mapDB = MapDB.getMapDB();

		LayerInfo layerInfo = mapDB.getLayerInfo(layerId);
		if(layerInfo==null) return false;
		if(layerInfo.type!=LayerInfo.TYPE_LOCAL) return false;
		if(layerInfo.getAttrInfo(PARENTFID_ATTR_ID)!=null) return false;

		try {
			String attrId = PARENTFID_ATTR_ID;
			String name = PARENTFID_ATTR_NAME();
			AttrInfo attrInfo = new AttrInfo(attrId, name, AttrInfo.STATUS_DEFAULT, 20, 0, AttrInfo.DATATYPE_TEXT, "", true);
			// _sitecode同様に、軌跡ビューレイヤのカラム追加失敗対応を行う
			layerInfo.addAttrInfo( attrInfo );

			try {
				if (!mapDB.insertAttrColumn(layerInfo.layerId, attrId, "text"))
					return false;
				mapDB.updateGeoServerFeature(layerInfo);
				//session.setAttribute("reload_geoserver", "true");
			} catch ( Exception ex ) {
				throw new RuntimeException( ex );
			}

			try {
				mapDB.insertAttrInfo(layerInfo, attrInfo);
			} catch ( Exception ex ) {
				throw new RuntimeException( ex );
			}
			return true;

		} catch (SQLException ex) {
			logger.error(ex);
			return false;
		}
	}

	/**
	 * 親IDで必要なID（_orgid）を表示させるために、仮の属性情報を追加（DBには保存しない）
	 * @param layerInfo
	 * @throws SQLException 
	 */
	public void addOrgidAttrInfoIfNotExists(LayerInfo layerInfo, String name) {
		if(layerInfo.hasAttrInfo("_orgid"))
			return;
		AttrInfo attr = null;
		try {
			attr = new AttrInfo("_orgid", name, AttrInfo.STATUS_READONLY, 20, 0, AttrInfo.DATATYPE_INTEGER, null, true);
			layerInfo.addAttrInfo(attr);
		} catch (SQLException e) {
			//logger.error(loginDataDto.logInfo(), e);
			logger.error("error layerInfo="+layerInfo.layerId+", name="+name, e);
			throw new ServiceException(e);
		}
	}

	/**
	 * 指定UUIDの地物を検索
	 * @param layerid レイヤID
	 * @param parentid 親ID（UUID）
	 * @return
	 */
	public FeatureResultList searchFeature(String layerid, String uuid) {
		throw new ServiceException("not support"); // eコミマップで対応予定
//		// このUUIDの子地物を検索する
//		HashMap<String, String> searchattr = new HashMap<String, String>();
//		searchattr.put("_uuid", uuid);
//		FeatureResultList featureResultList = mapService.searchFeatureList(0L, "admin", layerid, searchattr);
//		return featureResultList;
	}
	
	/**
	 * 指定親IDの子地物を検索
	 * @param layerid レイヤID
	 * @param parentid 親ID（UUID）
	 * @return
	 */
	public FeatureResultList searchChildFeatureResultList(String layerid, String parentid) {
		// このUUIDの子地物を検索する
		HashMap<String, String> searchattr = new HashMap<String, String>();
		searchattr.put(ParentfidAttrService.PARENTFID_ATTR_ID, parentid);
		FeatureResultList featureResultList = mapService.searchFeatureList(0L, "admin", layerid, searchattr);
		return featureResultList;
	}
//
//	/**
//	 * 親子の循環チェック（子地物検索） 地物ID方式
//	 * @param layerid レイヤID
//	 * @param parentid 親ID（UUID）
//	 * @param fids 循環チェック用の地物IDリスト
//	 * @return
//	 */
//	public boolean isCirculated(String layerid, String parentid, List<Long> fids) {
//		
//		// 子地物を検索 
//		FeatureResultList featureResultList = searchChildFeatureResultList(layerid, parentid);
//		if (featureResultList != null && featureResultList.countResult() >= 1) {
//			for(int featureResultListIdx=0; featureResultListIdx<featureResultList.countResult(); featureResultListIdx++) {
//				FeatureResult childFeature = featureResultList.getResult(featureResultListIdx);
//				
//				// すでに登録済みであれば循環している
//				if(fids.contains(childFeature.featureId)) {
//					return true;
//				}
//
//				// 循環チェック用のIDリストに登録
//				fids.add(childFeature.featureId);
//
//				// この子地物を親として、さらに子地物をチェックする
//				if(isCirculated(layerid, childFeature.metaInfo.uuid.toString(), fids)) {
//					return true;
//				}
//			}
//		}
//		
//		return false;
//	}

	/**
	 * 親子の循環チェック（子地物検索） UUID方式
	 * @param layerid レイヤID
	 * @param parentid 親ID（UUID）
	 * @param uuids 循環チェック用のUUIDリスト
	 * @return
	 */
	public boolean isCirculatedByUUID(String layerid, String parentid, List<String> uuids) {
		
		// 子地物を検索 
		FeatureResultList featureResultList = searchChildFeatureResultList(layerid, parentid);
		if (featureResultList != null && featureResultList.countResult() >= 1) {
			for(int featureResultListIdx=0; featureResultListIdx<featureResultList.countResult(); featureResultListIdx++) {
				FeatureResult childFeature = featureResultList.getResult(featureResultListIdx);
				String childuuid = childFeature.metaInfo.uuid.toString();
				
				// すでに登録済みであれば循環している
				if(uuids.contains(childuuid)) {
					return true;
				}

				// 循環チェック用のIDリストに登録
				uuids.add(childuuid);

				// この子地物を親として、さらに子地物をチェックする
				if(isCirculatedByUUID(layerid, childuuid, uuids)) {
					return true; // 循環していた場合は中断
				}
			}
		}
		
		return false;
	}

	/**
	 * @param layerInfo レイヤ情報
	 * @return 親ID属性情報
	 */
	public AttrInfo getAttrInfo(LayerInfo layerInfo) {
		if(layerInfo!=null) {
			return layerInfo.getAttrInfo(ParentfidAttrService.PARENTFID_ATTR_ID);
		}
		return null;
	}

	/**
	 * @param layerInfo レイヤ情報
	 * @return 親ID属性情報
	 */
	public boolean hasParentfidAttr(LayerInfo layerInfo) {
		return getAttrInfo(layerInfo)!=null;
	}

	/**
	 * 指定レイヤで親ID属性が有効かチェックする
	 * @param layerId レイヤID
	 * @return 親ID属性が有効か
	 */
	public boolean isParentfidEnabled(String layerId) {
		boolean parentfidEnabled = false;
		LayerInfo layerInfo = MapDB.getMapDB().getLayerInfo(layerId);
		// 親IDにはUUIDを設定するため、UUID属性の有効であれば、親ID属性の対応が必要
		if(layerInfo!=null && layerInfo.uuidEnabled && hasParentfidAttr(layerInfo)) {
			parentfidEnabled = true;
		}
		return parentfidEnabled;
	}

	/**
	 * 地物の親IDを取得する
	 * @param featureResult
	 * @return
	 */
	public String getParentId(FeatureResult featureResult) {
		return featureResult.getAttrResult(ParentfidAttrService.PARENTFID_ATTR_ID).getAttrValue();
	}

	/**
	 * 親IDを持つ地物かチェックする
	 * @param featureResult
	 * @return
	 */
	public boolean hasParent(FeatureResult featureResult) {
		return StringUtil.isNotEmpty(getParentId(featureResult));
	}

	/**
	 * 親IDのみ変更かチェックする
	 * @param attributes
	 * @return
	 */
	public boolean isUpdateOnlyParentfid(HashMap<String, String> attributes) {
		// 親IDのみ変更かチェックする
		boolean updateOnlyParentfid = true;
		for(String attr : attributes.keySet()) {
			switch(attr) {
			case EdituserAttrService.EDITUSER_ATTR_ID:
			case ParentfidAttrService.PARENTFID_ATTR_ID:
				// do nothing
				break;
			default:
				updateOnlyParentfid=false;
				break;
			}
			if(updateOnlyParentfid) break;
		}
		return updateOnlyParentfid;
	}
}
