package jp.ecom_plat.saigaitask.action.admin;

import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Date;
import java.util.List;

import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import jp.ecom_plat.map.db.LayerInfo;
import jp.ecom_plat.map.db.MapDB;
import jp.ecom_plat.map.db.MapInfo;
import jp.ecom_plat.map.db.MapLayerInfo;
import jp.ecom_plat.saigaitask.action.AbstractAction;
import jp.ecom_plat.saigaitask.entity.db.GeojsonimportInfo;
import jp.ecom_plat.saigaitask.service.GeojsonImportService;
import jp.ecom_plat.saigaitask.service.db.TrackDataService;

@jp.ecom_plat.saigaitask.action.RequestScopeController
public class Sip4dZipImportAction extends AbstractAction {
	private @Resource GeojsonImportService geojsonImportService;
	private @Resource TrackDataService trackDataService;

	@RequestMapping(value={"/sip4dimport"}, produces="text/plain;charset=UTF-8")
	@ResponseBody
	public String index(
			@RequestParam(required = false) String file,
			@RequestParam(required = false) String mid,
			@RequestParam(required = false) String layerid) {
		
		try (InputStream is = new BufferedInputStream(new FileInputStream(file))) {
			MapDB mapDB = MapDB.getMapDB();
			boolean useUUID = true;

			// マップID
			long mapId;
			MapInfo mapInfo;
			try {
				mapId = Long.parseLong(mid);
				mapInfo = mapDB.getMapInfo(mapId);
			} catch(Exception e) {
				throw new GeojsonImportService.GeojsonImportException("マップIDが正しくありません。");
			}
			if (mapInfo == null) {
				throw new GeojsonImportService.GeojsonImportException("マップが存在しません。");
			}

			// レイヤID
			MapLayerInfo mapLayerInfo = mapDB.getMapLayerInfo(mapId, layerid);
			if (mapLayerInfo == null) {
				throw new GeojsonImportService.GeojsonImportException("レイヤが存在しません。");
			}
			LayerInfo layerInfo = mapDB.getLayerInfo(layerid);
			if (!layerInfo.uuidEnabled) {
				//throw new GeojsonImportService.GeojsonImportException("レイヤのUUIDの利用が有効になっていません。");
				useUUID = false;
			}
			if (layerInfo.attrUpdatedType != LayerInfo.ATTRUPDATED_ENABLED) {
				//throw new GeojsonImportService.GeojsonImportException("レイヤの「属性更新日時を記録する」が有効になっていません。");
				useUUID = false;
			}

			GeojsonimportInfo geojsonimportInfo = new GeojsonimportInfo();
			geojsonimportInfo.setLayerId(layerInfo.getGeometryType(), layerid);
			geojsonimportInfo.setLocalgovinfoid(loginDataDto.getLocalgovinfoid());
			geojsonimportInfo.setFormat(GeojsonImportService.FORMAT_SIP4DZIP);
			geojsonimportInfo.setFlag(1);
			geojsonimportInfo.setValid(true);

			geojsonImportService.processSip4dZip(loginDataDto, mapId, geojsonimportInfo, is, useUUID, false, loginDataDto.getLocalgovInfo().sitecode);

			return "SUCCESS!";

		} catch (Exception e) {
			e.printStackTrace();
			if (e instanceof GeojsonImportService.GeojsonImportException)
				return "ERROR: " + e.getMessage();
			else
				return "ERROR: " + e.toString();
		} finally {
		}
	}
}
