package jp.ecom_plat.saigaitask.service;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import jakarta.annotation.Resource;
import jakarta.transaction.UserTransaction;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.json.JSONException;
import org.json.JSONObject;
import org.seasar.framework.beans.util.BeanMap;
import org.springframework.context.annotation.Lazy;

import jp.ecom_plat.map.db.LayerInfo;
import jp.ecom_plat.map.db.MapDB;
import jp.ecom_plat.map.db.MapInfo;
import jp.ecom_plat.map.db.MapLayerInfo;
import jp.ecom_plat.map.db.FeatureResult.FileResult;
import jp.ecom_plat.saigaitask.dto.LoginDataDto;
import jp.ecom_plat.saigaitask.entity.db.GeojsonimportInfo;
import jp.ecom_plat.saigaitask.entity.db.LocalgovInfo;
import jp.ecom_plat.saigaitask.entity.db.MapmasterInfo;
import jp.ecom_plat.saigaitask.entity.db.Sip4dinfotypemicroInfo;
import jp.ecom_plat.saigaitask.entity.db.Sip4duploadInfo;
import jp.ecom_plat.saigaitask.entity.db.TablemasterInfo;
import jp.ecom_plat.saigaitask.entity.db.TrackData;
import jp.ecom_plat.saigaitask.entity.db.TracktableInfo;
import jp.ecom_plat.saigaitask.entity.names.Sip4dinfotypeInfoNames;
import jp.ecom_plat.saigaitask.entity.names.Sip4dinfotypemicroInfoNames;
import jp.ecom_plat.saigaitask.form.xics.XicsGeospatialForm;
import jp.ecom_plat.saigaitask.service.db.Sip4dinfotypemicroInfoService;
import jp.ecom_plat.saigaitask.service.db.LocalgovInfoService;
import jp.ecom_plat.saigaitask.service.db.MapmasterInfoService;
import jp.ecom_plat.saigaitask.service.db.Sip4duploadInfoService;
import jp.ecom_plat.saigaitask.service.db.TablemasterInfoService;
import jp.ecom_plat.saigaitask.service.db.TrackDataService;
import jp.ecom_plat.saigaitask.service.db.TracktableInfoService;
import jp.ecom_plat.saigaitask.service.ecommap.FileUploadService;
import jp.ecom_plat.saigaitask.service.ecommap.MapService;
import jp.ecom_plat.saigaitask.service.xics.XicsService;
import jp.ecom_plat.saigaitask.util.Config;
import jp.ecom_plat.saigaitask.util.SaigaiTaskDBLang;
import jp.ecom_plat.saigaitask.util.XicsUtil;

@org.springframework.stereotype.Service
public class Sip4dZipMicroService {
	private static final SimpleDateFormat filenameFormat = new SimpleDateFormat("yyyyMMdd");
	private static final Logger logger = LogManager.getLogger(Sip4dZipMicroService.class);

	@Resource
	protected Sip4dMicroExportService sip4dMicroExportService;
	@Resource
	protected Sip4dinfotypemicroInfoService sip4dinfotypeMicroInfoService;
	@Resource
	protected TracktableInfoService tracktableInfoService;
	@Resource
	protected Sip4dExportService sip4dExportService;
	@Resource
	protected Sip4duploadInfoService sip4duploadInfoService;
	@Resource
	protected UserTransaction userTransaction;
	@Lazy
	@Resource
	protected TrackDataService trackDataService;
	@Lazy
	@Resource
	protected GeojsonImportService geojsonImportService;
	@Resource
	protected MapService mapService;
	@Resource
	protected TableService tableService;
	@Resource
	protected EdituserAttrService edituserAttrService;
	@Resource
	protected FileUploadService fileUploadService;
	@Resource
	protected XicsService xicsService;
	@Resource
	protected TablemasterInfoService tablemasterInfoService;
	@Resource
	protected MapmasterInfoService mapmasterInfoService;
	@Resource
	protected LocalgovInfoService localgovInfoService;
	@Resource
	protected SaigaiTaskDBLang lang;

	/**
	 * μSIP4D ZIP エクスポート
	 * μSIP4D-ZIPを生成し、対象のディレクトリに出力する。
	 * @param tmid テーブルマスタ情報id
	 * @param orgid _orgid
	 * @param oldFileList 前回のファイルリスト
	 * @param latestFileList 更新後のファイルリスト
	 * @param gid 更新後のgid
	 */
	public JSONObject export(
			LoginDataDto loginDataDto,
			Long tmid,
			long orgid,
			Vector<FileResult> oldFileList,
			Vector<FileResult> latestFileList
			) {

		JSONObject result = new JSONObject();

		// X-ICS同期
		if(!XicsUtil.isEnable()) {
			logger.debug("XICS_UNIXDOMAINSOCKET_PATH not set");
			return result;
		}

		String exportPath = Config.getString("MICRO_SIP4D_TEMP_EXPORT_PATH");
		Boolean tempFileDel = Boolean.valueOf(Config.getString("MICRO_SIP4D_TEMP_DELETE"));
		String filenamedate = filenameFormat.format(new Date());
		try {
			// X-ICS同期用μSIP4D-ZIP情報取得
			Map<String, Object> microzipInfoConditions = new HashMap<>();
			microzipInfoConditions.put("tablemasterinfoid", tmid);
			microzipInfoConditions.put(Sip4dinfotypemicroInfoNames.valid().toString(), true);
			List<Sip4dinfotypemicroInfo> sip4dinfotypemicroInfoList = sip4dinfotypeMicroInfoService.findByCondition(microzipInfoConditions, "id", "asc", null, null);

			for (Sip4dinfotypemicroInfo sip4dinfotypemicroInfo:sip4dinfotypemicroInfoList) {

				// SIP4D-ZIPバージョンを取得
				Long sip4duploadInfoId = sip4dinfotypemicroInfo.getSip4duploadinfoid();
				Sip4duploadInfo sip4duploadInfo = sip4duploadInfoService.findById(sip4duploadInfoId);
				if (!sip4duploadInfo.getValid())
					continue;
				LocalgovInfo localgovInfo = localgovInfoService.findById(sip4duploadInfo.getLocalgovinfoid());

				// 災害ID取得
				TrackData trackData = sip4dMicroExportService.trackData(sip4duploadInfo);
				TracktableInfo tracktableInfo = tracktableInfoService.findByTablemasterInfoIdAndTrackDataId(sip4dinfotypemicroInfo.getTablemasterinfoid(), loginDataDto.getTrackdataid());

				// X-ICS 登録用 form
				XicsGeospatialForm xicsGeospatialForm = new XicsGeospatialForm();
				xicsGeospatialForm.setDisasterName(trackData.getName());
				String table = trackData.isTraining() || (localgovInfo.testflgmode != null && localgovInfo.testflgmode != 0) ? "xedge_training_feature": "xedge_feature";
				// String table = trackData.isTraining() ? "xedge_training_feature": "xedge_feature";
				xicsGeospatialForm.setCode(sip4dinfotypemicroInfo.getInfotypecode());
				xicsGeospatialForm.setSitecode(localgovInfo.getSitecode());
				xicsGeospatialForm.setOrganization(localgovInfo.getOrganization());

				// ファイル名のカウントを更新する
				// sip4dinfotype_info 検索
				BeanMap conditions = new BeanMap();
				conditions.put(Sip4dinfotypemicroInfoNames.sip4duploadinfoid().toString(), sip4duploadInfo.getId());
				conditions.put(Sip4dinfotypemicroInfoNames.valid().toString(), true);
				List<Sip4dinfotypemicroInfo> infoList = sip4dinfotypeMicroInfoService.findByCondition(conditions, null, null, null, null);
				logger.debug("sip4d upload: sip4dinfotypeInfo.size()=" + infoList.size());

				// ファイル名のカウントを更新する
				logger.debug("sip4d upload: update file name counter done.");
				sip4dMicroExportService.countUpdate(sip4duploadInfo, filenamedate);
				logger.debug("sip4d upload: sip4duploadInfo(2).id=" + sip4duploadInfo.id + " name=" + sip4duploadInfo.name);

				// ファイル名生成
				String count = String.format("%07d", sip4duploadInfo.filenamecount++);
				String zipFileName = sip4duploadInfo.providercode + "_" + filenamedate + "_" + count + ".zip";
				OutputStream os = new FileOutputStream(exportPath + zipFileName);

				// SIP4D-ZIP エクスポート
				logger.debug("sip4d upload: upload... filename=" + zipFileName);
				sip4dMicroExportService.uploadZip(sip4dinfotypemicroInfo, os, tracktableInfo, localgovInfo, sip4duploadInfo, orgid, xicsGeospatialForm, oldFileList, latestFileList);
				logger.info("sip4d uploaded: " + zipFileName);

				// X-ICSの地理空間情報に登録
				logger.info("x-ics insert: start..." + zipFileName);
				try {
					JSONObject json = createXicsJson(xicsGeospatialForm);
					JSONObject ret = xicsService.insert(table, json); // レコード登録
					String xicsId = xicsService.getIdRecord(ret);
					xicsService.fileWrite(table, xicsId, "sip4d_zip", exportPath + zipFileName); // ファイル追加

					// 登録後、一時出力したファイルの削除
					if(tempFileDel){
						File file = new File(exportPath + zipFileName);
						if(!file.delete())
							logger.info("μSIP4D-ZIP temp file delete: fault" + zipFileName);
					}

				}catch(Exception e) {
					logger.error(String.format("%d ERROR", zipFileName));
					e.printStackTrace();
				}
				logger.info("x-ics insert: end" + zipFileName);
			}

		} catch (Exception e) {
			logger.error("Sip4dZipMicroService export", e);
			try {
				result.put("error", e.toString() );
			} catch (JSONException e1) {
			}
		}
		return result;
	}

	/**
	 * μSIP4D ZIP インポート
	 * @param loginDataDto
	 * @param xicsGeospatialForm
	 * @param sip4duploadInfo
	 */
	public JSONObject importMicroSIP4DZip(LoginDataDto loginDataDto, XicsGeospatialForm xicsGeospatialForm, Sip4duploadInfo sip4duploadInfo) {
		logger.debug("Sip4dZipMicroService#importMicroSIP4DZip start: code=" + xicsGeospatialForm.getCode() + " sitecode=" + xicsGeospatialForm.getSitecode() + " sip4dZip=" + xicsGeospatialForm.getSip4dZip());

		JSONObject result = new JSONObject();

		// 災害取得
		List<TrackData> trackDataList = trackDataService.findByCurrentTrackDatas(loginDataDto.getLocalgovinfoid(), false);
		List<TrackData> trainingTrackDataList = trackDataService.findByCurrentTrackDatas(loginDataDto.getLocalgovinfoid(), true);
		boolean isTraining = trackDataList.size() == 0 && trainingTrackDataList.size() > 0;

		// mapid 取得
		MapmasterInfo mapmasterInfo = mapmasterInfoService.findByLocalgovInfoId(loginDataDto.getLocalgovinfoid());
		String mid = String.valueOf(isTraining ? mapmasterInfo.getTrainingmapid() : mapmasterInfo.getMapid());

		// 自治体idと情報種別コードに一致するX-ICS同期用μSIP4D-ZIP情報を検索
		Map<String, Object> microzipInfoConditions = new HashMap<>();
		microzipInfoConditions.put("sip4duploadinfoid", sip4duploadInfo.id);
		microzipInfoConditions.put("infotypecode", xicsGeospatialForm.getCode());
		microzipInfoConditions.put(Sip4dinfotypemicroInfoNames.valid().toString(), true);
		List<Sip4dinfotypemicroInfo> sip4dinfotypemicroInfoList = sip4dinfotypeMicroInfoService.findByCondition(microzipInfoConditions, "id", "asc", null, null);
		if (sip4dinfotypemicroInfoList == null || sip4dinfotypemicroInfoList.size() == 0)
			return result;

		// 情報種別コード1種類に対して、1つのX-ICS同期用μSIP4D-ZIP情報idの想定
		Sip4dinfotypemicroInfo sip4dinfotypemicroInfo = sip4dinfotypemicroInfoList.get(0);
		TablemasterInfo tablemasterInfo = sip4dinfotypemicroInfo.getTablemasterInfo();
		String layerid = isTraining ? tablemasterInfo.getTraininglayerid() : tablemasterInfo.getLayerid();
		Boolean askGemini = tablemasterInfo.aiflagtype == 1;

		// GeoJSONインポート
		String file = xicsGeospatialForm.getSip4dZip();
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
				throw new GeojsonImportService.GeojsonImportException(lang.__("map ID not correct"));
			}
			if (mapInfo == null) {
				throw new GeojsonImportService.GeojsonImportException(lang.__("map not exists"));
			}

			// レイヤID
			MapLayerInfo mapLayerInfo = mapDB.getMapLayerInfo(mapId, layerid);
			if (mapLayerInfo == null) {
				throw new GeojsonImportService.GeojsonImportException(lang.__("the layer not exists"));
			}
			LayerInfo layerInfo = mapDB.getLayerInfo(layerid);
			if (!layerInfo.uuidEnabled) {
				throw new GeojsonImportService.GeojsonImportException(lang.__("UUID invalid<!--2-->"));
			}
			if (layerInfo.attrUpdatedType != LayerInfo.ATTRUPDATED_ENABLED) {
				throw new GeojsonImportService.GeojsonImportException(lang.__("Attr update invalid"));
			}

			GeojsonimportInfo geojsonimportInfo = new GeojsonimportInfo();
			geojsonimportInfo.setLayerId(layerInfo.getGeometryType(), layerid);
			geojsonimportInfo.setLocalgovinfoid(loginDataDto.getLocalgovinfoid());
			geojsonimportInfo.setFormat(GeojsonImportService.FORMAT_SIP4DZIP);
			geojsonimportInfo.setFlag(1);
			geojsonimportInfo.setValid(true);

			logger.debug("Sip4dZipMicroService#importMicroSIP4DZip call geojsonImportService: layerid=" + layerid + " geometryTypee=" + layerInfo.getGeometryType());
			geojsonImportService.processSip4dZip(loginDataDto, mapId, geojsonimportInfo, is, useUUID, true, xicsGeospatialForm.getSitecode(),askGemini);

		} catch (Exception e) {
			logger.error("Sip4dZipMicroService import", e);
			try {
				result.put("error", e.toString() );
			} catch (JSONException e1) {
			}
		}

		return result;
	}

	protected JSONObject createXicsJson(XicsGeospatialForm form) throws JSONException{
    	// 現在のミリ秒を取得
    	long currentTimeMillis = System.currentTimeMillis();
    	// ミリ秒からInstantを作成
    	Instant instant = Instant.ofEpochMilli(currentTimeMillis);
    	// InstantをLocalDateTimeに変換 (システムのタイムゾーンを使用)
    	LocalDateTime dateTime = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
    	// フォーマットを指定して日付文字列に変換
    	DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
    	String formattedDate = dateTime.format(formatter);

    	JSONObject json = new JSONObject();
    	json.put("ttid", form.getTtid());
    	json.put("uploaded", formattedDate);
    	json.put("information_date", form.getInformationDate());
    	json.put("disaster_name", form.getDisasterName());
    	json.put("code", form.getCode());
    	json.put("sitecode", form.getSitecode());
    	json.put("organization", form.getOrganization());
    	json.put("h3_index", form.getH3index());
    	return json;
	}

	/**
	 * 現在の災害を取得する
	 * @param loginDataDto
	 * @return
	 */
	public TrackData getTrackData(long localgovInfoId) {

        // 災害取得
		List<TrackData> trackDataList = trackDataService.findByCurrentTrackDatas(localgovInfoId, false);
		List<TrackData> trainingTrackDataList = trackDataService.findByCurrentTrackDatas(localgovInfoId, true);
		if (trackDataList.size() > 0) {
			return trackDataList.get(0);
		}
		else if (trainingTrackDataList.size() > 0) {
			return trainingTrackDataList.get(0);
		}
		else
			return null;
	}
}
