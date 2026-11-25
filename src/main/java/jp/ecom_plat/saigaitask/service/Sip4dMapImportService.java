package jp.ecom_plat.saigaitask.service;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Vector;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import jakarta.annotation.Resource;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.json.JSONArray;
import org.json.JSONObject;
import org.seasar.framework.beans.util.BeanMap;
import jp.ecom_plat.map.db.LayerInfo;
import jp.ecom_plat.map.db.LayoutInfo;
import jp.ecom_plat.map.db.MapDB;
import jp.ecom_plat.map.db.MapInfo;
import jp.ecom_plat.map.db.MapLayerInfo;
import jp.ecom_plat.map.db.UserInfo;
import jp.ecom_plat.saigaitask.constant.Menutype;
import jp.ecom_plat.saigaitask.dto.LoginDataDto;
import jp.ecom_plat.saigaitask.dto.PageDto;
import jp.ecom_plat.saigaitask.entity.Names;
import jp.ecom_plat.saigaitask.entity.db.GeojsonimportInfo;
import jp.ecom_plat.saigaitask.entity.db.MapbaselayerInfo;
import jp.ecom_plat.saigaitask.entity.db.MaplayerInfo;
import jp.ecom_plat.saigaitask.entity.db.MapmasterInfo;
import jp.ecom_plat.saigaitask.entity.db.MapreferencelayerInfo;
import jp.ecom_plat.saigaitask.entity.db.MenuInfo;
import jp.ecom_plat.saigaitask.entity.db.MenuprocessInfo;
import jp.ecom_plat.saigaitask.entity.db.MenutaskInfo;
import jp.ecom_plat.saigaitask.entity.db.MenutaskmenuInfo;
import jp.ecom_plat.saigaitask.entity.db.TablemasterInfo;
import jp.ecom_plat.saigaitask.entity.db.TrackData;
import jp.ecom_plat.saigaitask.entity.db.TracktableInfo;
import jp.ecom_plat.saigaitask.entity.names.MaplayerInfoNames;
import jp.ecom_plat.saigaitask.entity.names.MenutaskmenuInfoNames;
import jp.ecom_plat.saigaitask.form.page.PageForm;
import jp.ecom_plat.saigaitask.service.GeojsonImportService.GeojsonImportException;
import jp.ecom_plat.saigaitask.service.GeojsonImportService.TimerTask;
import jp.ecom_plat.saigaitask.service.db.GeojsonimportInfoService;
import jp.ecom_plat.saigaitask.service.db.MapbaselayerInfoService;
import jp.ecom_plat.saigaitask.service.db.MaplayerInfoService;
import jp.ecom_plat.saigaitask.service.db.MapmasterInfoService;
import jp.ecom_plat.saigaitask.service.db.MapreferencelayerInfoService;
import jp.ecom_plat.saigaitask.service.db.MenuInfoService;
import jp.ecom_plat.saigaitask.service.db.MenutaskInfoService;
import jp.ecom_plat.saigaitask.service.db.MenutaskmenuInfoService;
import jp.ecom_plat.saigaitask.service.db.TablemasterInfoService;
import jp.ecom_plat.saigaitask.service.db.TrackDataService;
import jp.ecom_plat.saigaitask.service.db.TracktableInfoService;
import jp.ecom_plat.saigaitask.util.Config;
import jp.ecom_plat.saigaitask.util.WMSUtil;

@org.springframework.stereotype.Service
public class Sip4dMapImportService {
	private MapDB mapDB = MapDB.getMapDB();
	private Logger logger = LogManager.getLogger(Sip4dMapImportService.class);

	@Resource
	protected GeojsonImportService geojsonImportService;
	@Resource
	protected GeojsonimportInfoService geojsonimportInfoService;
	@Resource
	protected TablemasterInfoService tablemasterInfoService;
	@Resource
	protected TrackDataService trackDataService;
	@Resource
	protected MapmasterInfoService mapmasterInfoService;
	@Resource
	protected MenuInfoService menuInfoService;
	@Resource
	protected TracktableInfoService tracktableInfoService;
	@Resource
	protected MenutaskmenuInfoService menutaskmenuInfoService;
	@Resource
	protected MaplayerInfoService maplayerInfoService;
	@Resource
	protected MapbaselayerInfoService mapbaselayerInfoService;
	@Resource
	protected MapreferencelayerInfoService mapreferencelayerInfoService;
	@Resource
	protected MenutaskInfoService menutaskInfoService;

	/**
	 * SIP4D-ZIP-MAP の処理
	 * @param loginDataDto
	 * @param is
	 * @param geojsonimportInfo
	 * @param url
	 * @throws GeojsonImportException
	 */
	protected void processSip4dMap(LoginDataDto loginDataDto, InputStream is, GeojsonimportInfo geojsonimportInfo,
			Date date, Long trackdataid, String url) throws GeojsonImportException {
    	try {
    		String zipFileName = url.replaceAll(".*/", "").replaceAll("\\..*$", "");
			Map<String, byte[]> sip4dzipMap = new HashMap<>();
			JSONObject mapJson = null;

			// ZIP を展開する
			ZipInputStream zis = new ZipInputStream(is);
			ZipEntry entry;
			while ((entry = zis.getNextEntry()) != null) {
				String fileName = entry.getName();

				// データをメモリ上に読み込む
				byte[] buf = IOUtils.toByteArray(zis);
				
				// 地図構成定義ファイル（SIP4D-MAP）
				if (fileName.equals("sip4d_map.json")) {
					mapJson = new JSONObject(new String(buf, "UTF-8"));
				}

				// SIP4D-ZIPファイル（SIP4D-MAP）
				else if (fileName.endsWith(".zip")) {
					sip4dzipMap.put(fileName, buf);
				}

				// メタデータ
				else if (fileName.equals("sip4d_zip_meta.json")) {
					JSONObject metaJson = new JSONObject(new String(buf, "UTF-8"));
					geojsonimportInfo.setFoldername(metaJson.getJSONObject("author").optString("name"));
				}
			}

			// マップ名
			String mapName = geojsonimportInfo.getResourcename();
			if (mapName == null || mapName.isEmpty())
				mapName = zipFileName;
			String description = "";

			// 地図中心の経度緯度
			double initialLon = mapJson.getDouble("initial_longitude");
			double initialLat = mapJson.getDouble("initial_latitude");
			double[] extent = new double[] { initialLon, initialLat, initialLon, initialLat };

			// ズームレベルより resolution を求める	
			int initialZoom = mapJson.getInt("initial_zoom");
			double resolution = 360.0 / 256.0 * Math.pow(0.5, initialZoom);

			List<MapmasterInfo> mapmasterInfoList = mapmasterInfoService.findByLocalgovinfoid(geojsonimportInfo.getLocalgovinfoid());
			MapmasterInfo mapmasterInfo = mapmasterInfoList.get(0);
			Long mapId = geojsonimportInfo.mapid;
			MapInfo mapInfo = mapId != null ? mapDB.getMapInfo(mapId) : null;
			LayerInfo baselayerInfo = new LayerInfo();
			int cid = mapDB.getMapInfo(mapmasterInfo.getMapid()).communityId;
			boolean newMap = false;

			// マップがない場合は作成する
			if (mapInfo == null) {
				newMap = true;
				UserInfo userInfo = mapDB.getAuthIdUserInfo(loginDataDto.getEcomUser());
				// マップ作成
				mapInfo = mapDB.createNewMapInfo(cid, userInfo.userId, mapName, description);
				mapId = mapInfo.mapId;
				// レイアウト追加
				LayoutInfo layoutInfo = new LayoutInfo(mapInfo.mapId, extent, resolution, "", "", null);
		    	mapDB.insertLayoutInfo(layoutInfo);

		    	// GeoJSONインポート情報を更新
		    	geojsonimportInfo.mapid = mapId;
				geojsonimportInfoService.update(geojsonimportInfo);
			}

			// マップがある場合は更新
			else {
				LayoutInfo layoutInfo = mapDB.getLayoutInfo(mapId);
				if (!mapName.equals(mapInfo.title)) {
					mapInfo.title = mapName;
					mapDB.updateMapInfo(mapInfo);
				}
				if (layoutInfo.mapResolution != resolution || !Arrays.equals(layoutInfo.mapExtent, extent)) {
					layoutInfo.mapResolution = resolution;
					layoutInfo.mapExtent = extent;
					mapDB.updateLayoutInfo(layoutInfo);
				}
			}

			// メニュー情報作成
			Long menuInfoId = geojsonimportInfo.menuinfoid;
			MenuInfo menuInfo = menuInfoId == null ? null : menuInfoService.findById(menuInfoId);
			if (menuInfo == null) {
				menuInfo = new MenuInfo();
				String menutasktypeinfoid = Config.getString(geojsonimportInfo.getLocalgovinfoid() + ".SIP4D_MAP_MENUTASKTYPEINFO_ID");
				if (menutasktypeinfoid == null)
					menutasktypeinfoid = Config.getString("SIP4D_MAP_MENUTASKTYPEINFO_ID");
				menuInfo.menutasktypeinfoid = Long.valueOf(menutasktypeinfoid);
				menuInfo.menutypeid = Menutype.MAP;
				menuInfo.name = geojsonimportInfo.foldername;
				menuInfo.visible = true;
				menuInfo.valid = true;
				menuInfo.deleted = false;
				menuInfoService.insert(menuInfo);

				// メニューID を記録
				menuInfoId = menuInfo.id;
				geojsonimportInfo.menuinfoid = menuInfoId;
				geojsonimportInfoService.update(geojsonimportInfo);

				// タスクメニュー情報追加
				MenutaskmenuInfo menutaskmenuInfo = new MenutaskmenuInfo();
				String menutaskinfoid = Config.getString(geojsonimportInfo.getLocalgovinfoid() + ".SIP4D_MAP_MENUTASKINFO_ID");
				if (menutaskinfoid == null)
					menutaskinfoid = Config.getString("SIP4D_MAP_MENUTASKINFO_ID");
				menutaskmenuInfo.menutaskinfoid = Long.valueOf(menutaskinfoid);
				menutaskmenuInfo.menuinfoid = menuInfoId;
				menutaskmenuInfo.important = false;
				BeanMap conditions = new BeanMap();
				conditions.put(MenutaskmenuInfoNames.menutaskinfoid().toString(), menutaskmenuInfo.menutaskinfoid);
				menutaskmenuInfo.disporder = menutaskmenuInfoService.getLargestDisporder(conditions) + 10;
				menutaskmenuInfoService.insert(menutaskmenuInfo);
			}

			// メニュー情報がある場合は更新
			else {
				if (!geojsonimportInfo.foldername.equals(menuInfo.name)) {
					menuInfo.name = geojsonimportInfo.foldername;
					menuInfoService.update(menuInfo);
				}
			}

			// 既存の背景地図を一旦削除
			List<MapLayerInfo> mapLayers = mapDB.getMapLayerInfo(mapId.intValue());
			for (MapLayerInfo mapLayerInfo : mapLayers) {
				LayerInfo layerInfo = mapDB.getLayerInfo(mapLayerInfo.layerId);
				if (layerInfo.type == LayerInfo.TYPE_BASE_XYZ) {
					mapDB.deleteMapLayerInfo(mapInfo, mapLayerInfo.layerId);
					mapDB.deleteLayerInfo(mapLayerInfo.layerId);
				}
			}
			List<MapbaselayerInfo> baseInfos = mapbaselayerInfoService.findByMenuid(menuInfoId);
			for (MapbaselayerInfo baseInfo : baseInfos) {
				mapbaselayerInfoService.delete(baseInfo);
			}

			// 背景地図を追加
			String baseLayerId = mapDB.createFeatureTableName(LayerInfo.getLayerPrefix(mapInfo.mapId, LayerInfo.GROUPTYPE_BASE));
	    	baselayerInfo = new LayerInfo();
			baselayerInfo.ownerMapId = mapId;
			baselayerInfo.layerId = baseLayerId;
			baselayerInfo.type = LayerInfo.TYPE_BASE_XYZ;
			baselayerInfo.name = "";
	    	if (mapJson.has("basemap")) {
	    		JSONObject basemapJson = mapJson.getJSONObject("basemap");
				if (basemapJson.has("title") && StringUtils.isNotEmpty(basemapJson.optString("title")))
					baselayerInfo.name = basemapJson.optString("title");
				if (basemapJson.has("xyz") && StringUtils.isNotEmpty(basemapJson.optString("xyz")))
					baselayerInfo.wmsURL = basemapJson.optString("xyz");
	    	}
			if (baselayerInfo.wmsURL == null) {
				baselayerInfo.wmsURL = Config.getString(geojsonimportInfo.getLocalgovinfoid() + ".SIP4D_MAP_DEFAULT_BASE_LAYER_URL");
				if (baselayerInfo.wmsURL == null)
					baselayerInfo.wmsURL = Config.getString("SIP4D_MAP_DEFAULT_BASE_LAYER_URL");
			}
			baselayerInfo.status = LayerInfo.STATUS_DEFAULT;
			mapDB.insertLayerInfo(baselayerInfo);

			// _maplayer 追加
			MapLayerInfo mapLayerInfo = new MapLayerInfo(baseLayerId, baselayerInfo.name, baselayerInfo.type, null, 0, 0, null);
			mapLayerInfo.visible = true;
			mapLayerInfo.opacity = 1.0f;
			mapLayerInfo.closed = true;
			mapDB.insertMapLayerInfo(mapInfo, mapLayerInfo);

			// 地図ベースレイヤ情報追加
			MapbaselayerInfo mapbaselayerInfo = new MapbaselayerInfo();
			mapbaselayerInfo.menuinfoid = menuInfoId;
			mapbaselayerInfo.layerid = baselayerInfo.layerId;
			mapbaselayerInfo.visible = true;
			mapbaselayerInfo.valid = true;
			mapbaselayerInfo.disporder = 10;
			mapbaselayerInfoService.insert(mapbaselayerInfo);

			// レイヤ（layers）
			Long localgovinfoid = loginDataDto.getLocalgovinfoid();
			JSONArray layersJson = mapJson.getJSONArray("layers");
			Set<Long> geojsonimportInfoIds = new HashSet<>();
			Set<String> layerIds = new HashSet<>();
			Integer disporder = 10;
			for (int i = 0; i < layersJson.length(); i++) {
				JSONObject layerJson = layersJson.getJSONObject(i);

				// 「GeoJSON取込設定」を検索
				BeanMap conditions = new BeanMap();
				conditions.put(Names.geojsonimportInfo().localgovinfoid().toString(), localgovinfoid);
				conditions.put(Names.geojsonimportInfo().geojsonimportinfoid().toString(),  geojsonimportInfo.id);
				conditions.put(Names.geojsonimportInfo().ttid().toString(), layerJson.optString("ttid"));
				conditions.put(Names.geojsonimportInfo().format().toString(), String.valueOf(GeojsonImportService.FORMAT_SIP4DZIP));
				List<GeojsonimportInfo> infoList = geojsonimportInfoService.findByCondition(conditions);

				// GEOJson取込設定 がない場合は作成する
				GeojsonimportInfo info;
				boolean newLayer;
				if (infoList.isEmpty()) {
					info = new GeojsonimportInfo();
					info.geojsonimportinfoid = geojsonimportInfo.id;
					info.localgovInfo = geojsonimportInfo.localgovInfo;
					info.format = GeojsonImportService.FORMAT_SIP4DZIP;
					info.localgovinfoid = localgovinfoid;
					info.ttid = layerJson.optString("ttid");
					info.mapid = mapId;
					info.trackdataid = trackdataid;
					info.valid = true;
					info.flag = 1;
					geojsonimportInfoService.insert(info);
					newLayer = true;
				}
				else {
					info = infoList.get(0);
					if (!layerJson.optString("ttid").equals(info.ttid)) {
						info.ttid = layerJson.optString("ttid");
						geojsonimportInfoService.update(info);
					}
					newLayer = false;
				}
				geojsonimportInfoIds.add(info.id);
				
				TimerTask timerTask  = geojsonImportService.newTimerTask(info);
				timerTask.setMapId(mapId);

				// SIP4D-ZIP ファイル
				boolean done = false;
				if (layerJson.has("file") && StringUtils.isNotEmpty(layerJson.optString("file"))) {
					String fileName = layerJson.optString("file");
					if (StringUtils.isNotEmpty(fileName)) {
						byte[] layerBytes = sip4dzipMap.get(fileName);
						if (layerBytes != null) {
							try (InputStream _is = new ByteArrayInputStream(layerBytes)) {
								timerTask.processSip4dZip(loginDataDto, _is, info, date, trackdataid, fileName);
							}
							done = true;
						}
					}
				}

				// HTTP でダウンロード
				if (!done && layerJson.has("https") && StringUtils.isNotEmpty(layerJson.optString("https"))) {
					String https = layerJson.optString("https");
					if (StringUtils.isNotEmpty(https)) {
						JSONObject result = timerTask.sendHttpRequest(loginDataDto, https, info, date, trackdataid);
						if (result.has("error")) {
							try { logger.warn("GeojsonImport failed geojsonimportinfoid="+info.id+" url="+url+" date="+date); } catch(Exception e) {/* do nothing*/}
							throw new GeojsonImportException(result);
						}
						done = true;
					}
				}

				// SFTP でダウンロード
				if (!done && layerJson.has("sftp") && StringUtils.isNotEmpty(layerJson.optString("sftp"))) {
					String sftp = layerJson.optString("sftp");
					if (StringUtils.isNotEmpty(sftp)) {
						JSONObject result = timerTask.sendSftpRequest(loginDataDto, sftp, info, date, trackdataid);
						if (result.has("error")) {
							try { logger.warn("GeojsonImport failed geojsonimportinfoid="+info.id+" url="+url+" date="+date); } catch(Exception e) {/* do nothing*/}
							throw new GeojsonImportException(result);
						}
						done = true;
					}
				}

				// FTP でダウンロード
				if (!done && layerJson.has("ftp") && StringUtils.isNotEmpty(layerJson.optString("ftp"))) {
					String ftp = layerJson.optString("ftp");
					if (StringUtils.isNotEmpty(ftp)) {
						info.ftpuser = geojsonimportInfo.ftpuser;
						info.ftppassword = geojsonimportInfo.ftppassword;
						
						JSONObject result = timerTask.sendFtpRequest(loginDataDto, ftp, info, date, trackdataid);
						if (result.has("error")) {
							try { logger.warn("GeojsonImport failed geojsonimportinfoid="+info.id+" url="+url+" date="+date); } catch(Exception e) {/* do nothing*/}
							throw new GeojsonImportException(result);
						}
						done = true;
					}
				}
				
				if (!done)
					continue;

				// ジオメトリ型ごとに テーブルマスタ情報を作成する
				info = geojsonimportInfoService.findById(info.id);
				for (String geomType : GeojsonImportService.GEOMETRY_TYPES) {
					String layerId = info.getLayerId(geomType);
					if (layerId != null) {
						// 新規にレイヤを作成
						if (newLayer) {
							TablemasterInfo master = new TablemasterInfo();
							master.mapmasterinfoid = mapmasterInfo.id;
							master.layerid = layerId;
							master.tablename = layerId;
							master.name = info.foldername;
							master.geometrytype = geomType;
							master.copy = TablemasterInfo.COPY_SHARE;
							master.deleted = false;
							master.paging = true;
							master.aiflagtype = 0;
							tablemasterInfoService.insert(master);

							// 以下のコードは TablemasterInfoAction よりコピー
							List<TablemasterInfo> tablelist = new ArrayList<TablemasterInfo>();
							tablelist.add(master);
							List<TrackData> trackDatas = trackDataService.findByLocalgovinfoid(localgovinfoid);
							for(TrackData trackData : trackDatas) {
								long trackmapinfoid = trackData.trackmapinfoid;
								// 登録済みかチェック
								conditions = new BeanMap();
								conditions.put("trackmapinfoid", trackmapinfoid);
								conditions.put("tablemasterinfoid", master.id);
								List<TracktableInfo> tracktableInfos = tracktableInfoService.findByCondition(conditions);
								if(tracktableInfos.size()==0) {
									// 未登録の場合は登録する
									trackDataService.insertTracktableInfo(trackmapinfoid, tablelist);
								}
							}

							// 地図レイヤ情報追加
							MaplayerInfo maplayerInfo = new MaplayerInfo();
							maplayerInfo.menuinfoid = menuInfoId;
							maplayerInfo.tablemasterinfoid = master.id;
							maplayerInfo.visible = true;
							maplayerInfo.closed = false;
							maplayerInfo.editable = false;
							maplayerInfo.addable = false;
							maplayerInfo.valid = true;
							conditions = new BeanMap();
							conditions.put(MaplayerInfoNames.menuinfoid().toString(), menuInfoId);
							maplayerInfo.disporder = disporder; //maplayerInfoService.getLargestDisporder(conditions) + 10;
							maplayerInfo.deleted = false;
							maplayerInfoService.insert(maplayerInfo);
						}
						// 既存のレイヤの disporder を変更する
						else {
							TablemasterInfo master = tablemasterInfoService.findByLayerId(layerId);
							conditions = new BeanMap();
							conditions.put(Names.maplayerInfo().menuinfoid().toString(), info.menuinfoid);
							conditions.put(Names.maplayerInfo().tablemasterinfoid().toString(), master.id);
							List<MaplayerInfo> maplayerInfoList = maplayerInfoService.findByCondition(conditions);
							for (MaplayerInfo maplayerInfo : maplayerInfoList) {
								if (!disporder.equals(maplayerInfo.disporder)) {
									maplayerInfo.disporder = disporder;
									maplayerInfoService.update(maplayerInfo);
								}
							}
						}

						layerIds.add(layerId);
						disporder += 10;
					}
				}
			}

			// 使用されていない「GeoJSON取込設定」を削除する
			BeanMap conditions = new BeanMap();
			conditions.put(Names.geojsonimportInfo().localgovinfoid().toString(), localgovinfoid);
			conditions.put(Names.geojsonimportInfo().geojsonimportinfoid().toString(),  geojsonimportInfo.id);
			List<GeojsonimportInfo> infoList = geojsonimportInfoService.findByCondition(conditions);
			for (GeojsonimportInfo info : infoList) {
				if (!geojsonimportInfoIds.contains(info.id)) {
					for (String geomType : GeojsonImportService.GEOMETRY_TYPES) {
						String layerId = info.getLayerId(geomType);
						if (layerId != null) {
							// 「テーブルマスタ情報」を削除する
							TablemasterInfo master = tablemasterInfoService.findByLayerId(layerId);
							tablemasterInfoService.deleteCascade(master);
						}
					}
					// 「GeoJSON取込設定」を削除する
					geojsonimportInfoService.delete(info);
				}
			}

			// 使用されていないレイヤを削除する
			mapLayers = mapDB.getMapLayerInfo(mapId.intValue());
			for (MapLayerInfo _mapLayerInfo : mapLayers) {
				LayerInfo layerInfo = mapDB.getLayerInfo(_mapLayerInfo.layerId);
				if (!layerIds.contains(layerInfo.layerId) &&
						(layerInfo.type == LayerInfo.TYPE_LOCAL || layerInfo.type == LayerInfo.TYPE_LOCAL_GROUP)) {
					mapDB.deleteMapLayerInfo(mapInfo, _mapLayerInfo.layerId);
					mapDB.deleteLayerRelation(cid, _mapLayerInfo.layerId, mapId);
				}
			}

			// 既存の参照レイヤを一旦全部削除
			List<MapLayerInfo> refMapLayers = mapDB.getMapLayerInfo(mapId.intValue());
			for (MapLayerInfo refMapLayerInfo : refMapLayers) {
				LayerInfo layerInfo = mapDB.getLayerInfo(refMapLayerInfo.layerId);
				if (layerInfo.type == LayerInfo.TYPE_OVERLAY_XYZ ||
						layerInfo.type == LayerInfo.TYPE_REFERENCE_WMS || layerInfo.type == LayerInfo.TYPE_REFERENCE) {
					mapDB.deleteMapLayerInfo(mapInfo, refMapLayerInfo.layerId);
					mapDB.deleteLayerInfo(refMapLayerInfo.layerId);
				}
			}
			List<MapreferencelayerInfo> refInfos = mapreferencelayerInfoService.findByMenuid(menuInfoId);
			for (MapreferencelayerInfo refInfo : refInfos) {
				mapreferencelayerInfoService.delete(refInfo);
			}

			// 参照レイヤ（extra_layers）
			if (mapJson.has("extra_layers")) {
				JSONArray extraLayersJson = mapJson.getJSONArray("extra_layers");
				int dispOrder = 10;
				for (int i = 0; i < extraLayersJson.length(); i++) {
					JSONObject extraLayerJson = extraLayersJson.getJSONObject(i);

					// xyz レイヤ
					if (extraLayerJson.has("xyz") && StringUtils.isNotEmpty(extraLayerJson.optString("xyz"))) {
						// レイヤID 生成
						String layerId = mapDB.createFeatureTableName(LayerInfo.getLayerPrefix(mapId, LayerInfo.GROUPTYPE_OVERLAY));
						// LayerInfo 作成
						LayerInfo layerInfo = new LayerInfo();
						layerInfo.layerId = layerId;
						layerInfo.type = LayerInfo.TYPE_OVERLAY_XYZ;
						layerInfo.ownerMapId = mapId;
						layerInfo.wmsURL = extraLayerJson.optString("xyz");
						if (extraLayerJson.has("legend_url") && StringUtils.isNotEmpty(extraLayerJson.optString("legend_url"))) {
							layerInfo.wmsLegendURL = extraLayerJson.optString("legend_url");
						}
						layerInfo.name = "";
						if (extraLayerJson.has("title") && StringUtils.isNotEmpty(extraLayerJson.optString("title"))) {
							layerInfo.name = extraLayerJson.optString("title");
						}
						layerInfo.status = LayerInfo.STATUS_DEFAULT;
						// _layer 追加
						mapDB.insertLayerInfo(layerInfo);

						// _maplayer 追加
						jp.ecom_plat.map.db.MapLayerInfo refMapLayerInfo = new MapLayerInfo(layerInfo.layerId, layerInfo.name, layerInfo.type, null, 0, 0, null);
						refMapLayerInfo.visible = true;
						refMapLayerInfo.opacity = 1.0f;
						refMapLayerInfo.closed = true;
						mapDB.insertMapLayerInfo(mapInfo, refMapLayerInfo);

						// 地図参照レイヤ情報追加
						MapreferencelayerInfo reflayerInfo = new MapreferencelayerInfo();
						reflayerInfo.menuinfoid = menuInfoId;
						reflayerInfo.layerid = layerId;
						reflayerInfo.layeropacity = 0.5;
						if (extraLayerJson.has("opacity") && StringUtils.isNotEmpty(extraLayerJson.optString("opacity"))) {
							reflayerInfo.layeropacity = extraLayerJson.getDouble("opacity");
						}
						reflayerInfo.visible = true;
						reflayerInfo.searchable = true;
						reflayerInfo.closed = true;
						reflayerInfo.valid = true;
						reflayerInfo.disporder = dispOrder;
						dispOrder += 10;
						mapreferencelayerInfoService.insert(reflayerInfo);
					}

					// wms レイヤ
					if (extraLayerJson.has("wms") && StringUtils.isNotEmpty(extraLayerJson.optString("wms"))) {
						// レイヤID 生成
						String layerId = mapDB.createFeatureTableName(LayerInfo.getLayerPrefix(mapId, LayerInfo.GROUPTYPE_REFERENCE));
						// ＧetＣapabilities 解析、LayerInfo 作成
						Vector<LayerInfo> vecLayerInfo = WMSUtil.getWMSCapsLayerInfo(extraLayerJson.optString("wms"), null, "", layerId, null, null);
						for (LayerInfo layerInfo : vecLayerInfo) {
							layerInfo.ownerMapId = mapId;
							String parent = null;

							// 親レイヤ
							if (layerInfo.type == ClearinghouseService.LAYER_TYPE_EXTERNALMAP_WMS) {
								layerInfo.type = LayerInfo.TYPE_REFERENCE_WMS;
								if (extraLayerJson.has("title") && StringUtils.isNotEmpty(extraLayerJson.optString("title"))) {
									layerInfo.name = extraLayerJson.optString("title");
								}
							}

							// 子レイヤ
							if (layerInfo.type == ClearinghouseService.LAYER_TYPE_EXTERNALMAP_WMS_LAYERS) {
								layerInfo.type = LayerInfo.TYPE_REFERENCE;
								parent = layerId;
							}

							// _layer 追加
							mapDB.insertLayerInfo(layerInfo);

							// _maplayer 追加
							jp.ecom_plat.map.db.MapLayerInfo refMapLayerInfo = new MapLayerInfo(layerInfo.layerId, layerInfo.name, layerInfo.type, parent, 0, 0, null);
							refMapLayerInfo.visible = true;
							refMapLayerInfo.opacity = 1.0f;
							refMapLayerInfo.closed = true;
							mapDB.insertMapLayerInfo(mapInfo, refMapLayerInfo);

							// 地図参照レイヤ情報追加
							MapreferencelayerInfo reflayerInfo = new MapreferencelayerInfo();
							reflayerInfo.menuinfoid = menuInfoId;
							reflayerInfo.layerid = layerInfo.layerId;
							reflayerInfo.layeropacity = 0.5;
							if (extraLayerJson.has("opacity") && StringUtils.isNotEmpty(extraLayerJson.optString("opacity"))) {
								reflayerInfo.layeropacity = extraLayerJson.getDouble("opacity");
							}
							refMapLayerInfo.closed = true;
							reflayerInfo.visible = true;
							reflayerInfo.searchable = true;
							reflayerInfo.closed = true;
							reflayerInfo.valid = true;
							reflayerInfo.disporder = dispOrder;
							dispOrder += 10;
							mapreferencelayerInfoService.insert(reflayerInfo);
						}
					}
				}
			}

    	} catch (Exception e) {
			if (e instanceof GeojsonImportException)
				// loginError フラグをリセットする
				throw new GeojsonImportException(((GeojsonImportException)e).getMessage());
			else {
				logger.error(e.getMessage(), e);
				throw new GeojsonImportException(e.toString());
			}
    	} finally {
		}
	}

	/**
	 * 選択されている災害に応じてメニューを非表示にする
	 * @param loginDataDto
	 * @param pageDto
	 */
	public void initMenu(LoginDataDto loginDataDto, PageDto pageDto) {
		Set<Long> hiddenMenuinfoIdSet = getHiddenMenuinfoIdSet(loginDataDto);
		Long menutaskinfoid = getMenutaskinfoid(loginDataDto);
		if (menutaskinfoid == null)
			return;
		List<MenuprocessInfo> menuprocessInfos = pageDto.getMenuprocessInfos();
		for (int procI = 0; procI < menuprocessInfos.size(); procI++) {
			MenuprocessInfo menuprocessInfo = menuprocessInfos.get(procI);
			List<MenutaskInfo> menutaskInfos = menuprocessInfo.getMenutaskInfos();
			for (int taskI = 0; taskI < menutaskInfos.size(); taskI++) {
				MenutaskInfo menutaskInfo = menutaskInfos.get(taskI);
				if (menutaskInfo.getId().equals(menutaskinfoid)) {
					List<MenutaskmenuInfo> menutaskmenuInfos = menutaskInfo.getMenutaskmenuInfos();
					for (int menuI = 0; menuI < menutaskInfo.getMenutaskmenuInfos().size(); menuI++) {
						MenutaskmenuInfo menutaskmenuInfo = menutaskmenuInfos.get(menuI);
						// 対象外のメニューを削除
						if (hiddenMenuinfoIdSet.contains(menutaskmenuInfo.menuinfoid)) {
							menutaskmenuInfos.remove(menuI);
							menuI--;
						}
					}
					// menutaskmenuInfo が空の場合は menutaskInfo を削除
					if (menutaskmenuInfos.isEmpty()) {
						menutaskInfos.remove(taskI);
						taskI--;
					}
				}
			}
			// menutaskInfo が空の場合は menuprocessInfo を削除
			if (menutaskInfos.isEmpty()) {
				menuprocessInfos.remove(procI);
				procI--;
			}
		}
	}

	/**
	 * 現在表示中のメニューが非表示になった場合の対策
	 * @param loginDataDto
	 * @param pageDto
	 * @param pageForm
	 */
	public void initPageForm(LoginDataDto loginDataDto, PageDto pageDto, PageForm pageForm) {
		if (getMenutaskinfoid(loginDataDto) == null)
			return;
		boolean foundTask = false;
		boolean foundMenu = false;
		for (MenuprocessInfo menuprocessInfo : pageDto.getMenuprocessInfos()) {
			for (MenutaskInfo menutaskInfo : menuprocessInfo.getMenutaskInfos()) {
				if (menutaskInfo.id.equals(pageForm.menutaskid))
					foundTask = true;
				for (MenutaskmenuInfo menutaskmenuInfo : menutaskInfo.getMenutaskmenuInfos()) {
					if (menutaskmenuInfo.menuinfoid.equals(pageForm.menuid))
						foundMenu = true;
				}
			}
		}

		if (!foundMenu && pageForm.menuid != null) {
			Set<Long> hiddenMenuinfoIdSet = getHiddenMenuinfoIdSet(loginDataDto);
			if (hiddenMenuinfoIdSet.contains(pageForm.menuid))
				pageForm.menuid = null;
		}

		if (!foundTask && pageForm.menutaskid != null) {
			Long menutaskinfoid = getMenutaskinfoid(loginDataDto);
			if (menutaskinfoid.equals(pageForm.menutaskid))
				pageForm.menutaskid = null;
		}
	}

	/**
	 * 選択されている災害に応じて画面を非表示にする
	 * @param loginDataDto
	 * @param menutaskid
	 * @param menuInfos
	 */
	public void selectMenu(LoginDataDto loginDataDto, Long menutaskid, List<MenuInfo> menuInfos) {
		Set<Long> hiddenMenuinfoIdSet = getHiddenMenuinfoIdSet(loginDataDto);
		Long menutaskinfoid = getMenutaskinfoid(loginDataDto);
		if (menutaskinfoid == null)
			return;
		if (menutaskid.equals(menutaskinfoid)) {
			for (int i = 0; i < menuInfos.size(); i++) {
				MenuInfo menuInfo = menuInfos.get(i);
				if (hiddenMenuinfoIdSet.contains(menuInfo.id)) {
					menuInfos.remove(i);
					i--;
				}
			}
		}
	}

	/**
	 * 現在選択されている災害で非表示のメニューID を求める
	 * @param loginDataDto
	 * @return
	 */
	private Set<Long> getHiddenMenuinfoIdSet(LoginDataDto loginDataDto) {
		BeanMap conditions = new BeanMap();
		conditions.put(Names.geojsonimportInfo().localgovinfoid().toString(), loginDataDto.getLocalgovinfoid());
		conditions.put(Names.geojsonimportInfo().valid().toString(), true);
		Set<Long> result = new HashSet<>();
		for (GeojsonimportInfo info : geojsonimportInfoService.findByCondition(conditions)) {
			if (info.menuinfoid != null && !info.trackdataid.equals(loginDataDto.getTrackdataid()))
				result.add(info.menuinfoid);
		}
		return result;
	}

	/**
	 * SIP4D-ZIP-MAP で使用する menutask_info の id を取得する
	 * @param loginDataDto
	 * @return
	 */
	private Long getMenutaskinfoid(LoginDataDto loginDataDto) {
		String menutaskinfoidStr = Config.getString(loginDataDto.getLocalgovinfoid() + ".SIP4D_MAP_MENUTASKINFO_ID");
		if (menutaskinfoidStr == null)
			menutaskinfoidStr = Config.getString("SIP4D_MAP_MENUTASKINFO_ID");
		if (StringUtils.isEmpty(menutaskinfoidStr))
			return null;
		return Long.valueOf(menutaskinfoidStr);
	}

}
