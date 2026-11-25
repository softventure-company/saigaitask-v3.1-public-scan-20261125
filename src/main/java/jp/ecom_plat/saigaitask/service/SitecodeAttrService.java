package jp.ecom_plat.saigaitask.service;

import java.sql.SQLException;

import org.apache.log4j.Logger;

import jp.ecom_plat.map.db.AttrInfo;
import jp.ecom_plat.map.db.LayerInfo;
import jp.ecom_plat.map.db.MapDB;
import jp.ecom_plat.saigaitask.util.Config;

/**
 * サイトコード記録用の st_sitecode 属性を
 * 登録情報レイヤに追加するサービスクラスです.
 */
@org.springframework.stereotype.Service
public class SitecodeAttrService extends BaseService {

	Logger logger = Logger.getLogger(SitecodeAttrService.class);
	
	/** sitecode 属性ID */
	public static final String SITECODE_ATTR_ID = "st_sitecode";

	/**
	 * 登録情報レイヤに st_sitecode 属性を追加する。
	 * @param layerId
	 * @return 成功/失敗
	 */
	public boolean alterTableAddSitecodeColumnIfNotExists(String layerId) {
		MapDB mapDB = MapDB.getMapDB();

		LayerInfo layerInfo = mapDB.getLayerInfo(layerId);
		if(layerInfo==null) return false;
		if(layerInfo.type!=LayerInfo.TYPE_LOCAL) return false;
		if(layerInfo.getAttrInfo(SITECODE_ATTR_ID)!=null) return false;

		try {
			String attrId = SITECODE_ATTR_ID;
			String name = Config.getString("SITECODEATTR_NAME", lang.__("site code"));
			AttrInfo attrInfo = new AttrInfo(attrId, name, AttrInfo.STATUS_DEFAULT, 20, 0, AttrInfo.DATATYPE_TEXT, "", true);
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
	 * @param layerInfo レイヤ情報
	 * @return サイトコード属性情報
	 */
	public static AttrInfo getAttrInfo(LayerInfo layerInfo) {
		if(layerInfo!=null) {
			return layerInfo.getAttrInfo(SitecodeAttrService.SITECODE_ATTR_ID);
		}
		return null;
	}

	/**
	 * @param layerInfo レイヤ情報
	 * @return サイトコード属性情報
	 */
	public static boolean hasSitecodeAttr(LayerInfo layerInfo) {
		return getAttrInfo(layerInfo)!=null;
	}
}
