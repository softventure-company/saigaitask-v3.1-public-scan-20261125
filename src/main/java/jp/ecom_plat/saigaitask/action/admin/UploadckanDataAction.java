package jp.ecom_plat.saigaitask.action.admin;

import static jp.ecom_plat.saigaitask.entity.Names.ckanmetadatadefaultInfo;
import static jp.ecom_plat.saigaitask.entity.Names.ckanpresetdataInfo;
import static jp.ecom_plat.saigaitask.entity.Names.tablemasterInfo;
import static jp.ecom_plat.saigaitask.util.Constants.ADMIN_LOCALGOVINFOID;
import static jp.ecom_plat.saigaitask.util.Constants.ASC;

import java.io.IOException;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.UUID;

import jakarta.annotation.Resource;
import jakarta.xml.bind.DatatypeConverter;

import org.apache.commons.lang3.StringUtils;
import org.apache.struts.action.ActionMessage;
import org.apache.struts.action.ActionMessages;
import org.geotools.geojson.geom.GeometryJSON;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.seasar.framework.beans.util.BeanMap;
import org.seasar.framework.util.StringUtil;
import org.seasar.struts.util.ActionMessagesUtil;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import org.locationtech.jts.geom.Envelope;
import jp.ecom_plat.map.db.ExMapDB;
import jp.ecom_plat.map.db.LayerGroupInfo;
import jp.ecom_plat.map.db.LayerInfo;
import jp.ecom_plat.map.db.MapDB;
import jp.ecom_plat.map.db.MapGroupInfo;
import jp.ecom_plat.map.db.MapInfo;
import jp.ecom_plat.saigaitask.action.ServiceException;
import jp.ecom_plat.saigaitask.entity.Names;
import jp.ecom_plat.saigaitask.entity.db.CkanmetadatadefaultInfo;
import jp.ecom_plat.saigaitask.entity.db.CkanpresetdataInfo;
import jp.ecom_plat.saigaitask.entity.db.GeotifflayerInfo;
import jp.ecom_plat.saigaitask.entity.db.CkanmetadataInfo;
import jp.ecom_plat.saigaitask.entity.db.LocalgovInfo;
import jp.ecom_plat.saigaitask.entity.db.MapmasterInfo;
import jp.ecom_plat.saigaitask.entity.db.TablemasterInfo;
import jp.ecom_plat.saigaitask.form.admin.UploadckanDataForm;
import jp.ecom_plat.saigaitask.service.CkanService;
import jp.ecom_plat.saigaitask.service.GeotiffService;
import jp.ecom_plat.saigaitask.service.MetadataUpdateService;
import jp.ecom_plat.saigaitask.service.TableService;
import jp.ecom_plat.saigaitask.service.db.CkanmetadatadefaultInfoService;
import jp.ecom_plat.saigaitask.service.db.CkanpresetdataInfoService;
import jp.ecom_plat.saigaitask.service.db.GeotifflayerInfoService;
import jp.ecom_plat.saigaitask.service.db.CkanmetadataInfoService;
import jp.ecom_plat.saigaitask.service.db.MapmasterInfoService;
import jp.ecom_plat.saigaitask.service.db.TablemasterInfoService;
import jp.ecom_plat.saigaitask.service.db.TrackDataService;
import jp.ecom_plat.saigaitask.service.db.TracktableInfoService;
import jp.ecom_plat.saigaitask.util.CKANUtil;
import jp.ecom_plat.saigaitask.util.Config;
import jp.ecom_plat.saigaitask.util.SpringContext;
import jp.ecom_plat.saigaitask.util.RequestParamUtil;

/**
 * クリアリングハウスにメタデータを登録するアクション
 */
@jp.ecom_plat.saigaitask.action.RequestScopeController
@RequestMapping("/admin/uploadckanData")
public class UploadckanDataAction extends AbstractAdminAction<LocalgovInfo> {
	private static final SimpleDateFormat datetimeFormatUTC = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
	static {
		datetimeFormatUTC.setTimeZone(TimeZone.getTimeZone("UTC"));
	}

	public UploadckanDataForm uploadckanDataForm;

	/** 地方自治体情報リスト */
	public List<LocalgovInfo> localgovInfos;

	/** テーブルマスター情報リスト */
	public List<TablemasterInfo> tablemasterInfos;

	/** 組織の一覧 */
	public List<JSONObject> organizationList;

	/** ライセンス情報の一覧 */
	public List<JSONObject> licenseList;

	/** GeoTIFFレイヤ情報リスト */
	public List<GeotifflayerInfo> geotifflayerInfos;

	/** メタデータデフォルト設定情報サービス */
	@Resource
	protected CkanmetadatadefaultInfoService ckanmetadatadefaultInfoService;

	/** クリアリングハウス事前データ情報サービス */
	@Resource
	protected CkanmetadataInfoService ckanmetadataInfoService;

	/** テーブルマスタ情報サービス */
	@Resource
	protected TablemasterInfoService tablemasterInfoService;

	/** 地図マスタ情報サービス */
	@Resource
	protected MapmasterInfoService mapmasterInfoService;

	/** 地図情報サービス */
	@Resource
	protected TracktableInfoService tracktableInfoService;

	/** クリアリングハウスサービス */
	@Resource
	protected CkanService ckanService;
	@Resource
	protected TrackDataService trackDataService;
	@Resource
	protected TableService tableService;
	@Resource
	protected CkanpresetdataInfoService ckanpresetdataInfoService;
	@Resource
	protected GeotifflayerInfoService geotifflayerInfoService;
	@Resource
	protected GeotiffService geotiffService;
	@Resource
	protected MetadataUpdateService metadataUpdateService;

	public void setupModel(Map<String,Object>model) {
		super.setupModel(model);

		model.put("localgovInfos", localgovInfos);
		model.put("tablemasterInfos", tablemasterInfos);
		model.put("organizationList", organizationList);
		model.put("licenseList", licenseList);
		model.put("geotifflayerInfos", geotifflayerInfos);
	}

	/**
	 * 初期セットアップ
	 *
	 * @return 表示ページ
	 */
	@RequestMapping(value={"","/index"})
	public String index(Map<String,Object>model,
			@ModelAttribute UploadckanDataForm uploadckanDataForm) {
		Long localgovinfoid = loginDataDto.getLocalgovinfoid();
		//boolean isTraining = !trackDataService.findByCurrentTrackDatas(localgovinfoid, true).isEmpty();
		boolean isTraining = trackDataService.findByCurrentTrackDatas(localgovinfoid, false).isEmpty() &&
				!trackDataService.findByCurrentTrackDatas(localgovinfoid, true).isEmpty();

		// 本番・訓練
		uploadckanDataForm.isTraining = isTraining ? "1" : "0";

		// レイヤ情報を取得する
		//検索条件マップ
		BeanMap conditions = new BeanMap();
		if(localgovinfoid != ADMIN_LOCALGOVINFOID){
			//システム管理者でなければ参照できるデータをログインした自治体(ID)で絞り込む
			conditions.put(tablemasterInfo().mapmasterInfo().localgovinfoid().toString(), localgovinfoid);
		}
		tablemasterInfos = tablemasterInfoService.findByCondition(conditions, tablemasterInfo().id().toString(), ASC, null, null);
		organizationList = CKANUtil.getOrganizetionList(ckanService.getApiKey(isTraining), isTraining, false);
		licenseList = CKANUtil.getLicenseList(isTraining);
		geotifflayerInfos = geotifflayerInfoService.findByLocalgovinfoid(localgovinfoid, false);

		//自治体IDでメタデータデフォルト設定情報を取得する
		CkanmetadatadefaultInfo defaultInfo = getDefault(localgovinfoid);

		// メタデータに関する情報
		{

			// システム名
//			uploadckanDataForm.systemName = lang.__("Open-Xedge");
//			if (loginDataDto.getLocalgovInfo() != null && StringUtil.isNotEmpty(loginDataDto.getLocalgovInfo().systemname))
//				uploadckanDataForm.systemName = loginDataDto.getLocalgovInfo().systemname;

			// システムURL
			uploadckanDataForm.systemUrl = request.getRequestURL().toString().replaceAll("admin/uploadckanData.*", "");

			// 言語
			uploadckanDataForm.language = lang.getLangCode();
		}

		// メタデータ/地図データに関する問い合わせ先情報
		{
			if (defaultInfo != null) {

				// 作成者
				if (StringUtil.isEmpty(uploadckanDataForm.author)) {
					uploadckanDataForm.author = defaultInfo.author;
				}

				// 作成者のメールアドレス
				if (StringUtil.isEmpty(uploadckanDataForm.authorEmail)) {
					uploadckanDataForm.authorEmail = defaultInfo.authoremail;
				}

				// メンテナー
				if (StringUtil.isEmpty(uploadckanDataForm.maintainer)) {
					uploadckanDataForm.maintainer = defaultInfo.maintainer;
				}

				// メンテナーのメールアドレス
				if (StringUtil.isEmpty(uploadckanDataForm.maintainerEmail)) {
					uploadckanDataForm.maintainerEmail = defaultInfo.maintaineremail;
				}
			}
		}

		uploadckanDataForm.setAuthorized(ckanService.getApiKey(isTraining) != null && organizationList != null && !organizationList.isEmpty());

		setupModel(model);
		return "/admin/uploadckanData/index";
	}

	/**
	 * 登録実行
	 *
	 * @return 遷移ページ
	 */
	@RequestMapping(value={"","/index"}, params="insert")
	public String insert(Map<String,Object>model,
			@ModelAttribute UploadckanDataForm uploadckanDataForm, BindingResult bindingResult) {
		try {
			MapDB mapDB = MapDB.getMapDB();

			Long localgovinfoid = loginDataDto.getLocalgovinfoid();
			//List<TrackData> trainingTrackDatas = trackDataService.findByCurrentTrackDatas(localgovinfoid, true);
			//boolean isTraining = !trainingTrackDatas.isEmpty();
			boolean isTraining = "1".equals(request.getParameter("isTraining"));
			String ckanurl = isTraining ? Config.getString("CKAN_URL_TRAINING") : Config.getString("CKAN_URL");

	        String[] ids = (uploadckanDataForm.layerid).split(":");
	        String layerId = null;
			LayerInfo layerInfo = null;
	        Long tablemasterInfoId = null;
	        TablemasterInfo tablemasterInfo = null;
	        Long geotifflayerInfoId = null;

	        if ("GEOTIFF".equals(ids[0])) {
	        		geotifflayerInfoId = Long.valueOf(ids[2]);
	        }
	        else {
		        layerId = ids[1];
		        tablemasterInfoId = Long.valueOf(ids[2]);
				tablemasterInfo = tablemasterInfoService.findByLayerId(ids[1]);
				layerInfo = mapDB.getLayerInfo(layerId);
	        }


			// デフォルト情報の更新の場合
			if(uploadckanDataForm.updateDefault) {

				// CKANメタデータデフォルト設定情報更新
				CkanmetadatadefaultInfo defaultInfo = getDefault(localgovinfoid);
				boolean insert = defaultInfo == null;
				if (insert) {
					defaultInfo = new CkanmetadatadefaultInfo();
					defaultInfo.localgovinfoid = localgovinfoid;
				}

				// 入力値をセット
				{
					// 作成者
					defaultInfo.author = uploadckanDataForm.author;
					// 作成者のメールアドレス
					defaultInfo.authoremail = uploadckanDataForm.authorEmail;
					// メンテナー
					defaultInfo.maintainer =uploadckanDataForm.maintainer;
					// メンテナーのメールアドレス
					defaultInfo.maintaineremail = uploadckanDataForm.maintainerEmail;
				}

				if (insert) {
					ckanmetadatadefaultInfoService.insert(defaultInfo);
				}
				else {
					ckanmetadatadefaultInfoService.update(defaultInfo);
				}

				// CKANプリセットデータ情報更新
				if (tablemasterInfo != null) {
					CkanpresetdataInfo presetData = getPresetData(defaultInfo, tablemasterInfo);
					insert = presetData == null;
					if (insert) {
						presetData = new CkanpresetdataInfo();
						presetData.ckanmetadatadefaultinfoid = defaultInfo.getId();
					}

					// 入力値をセット
					{
						// タイトル
						presetData.title = uploadckanDataForm.title;
						// 内容の要約
						presetData.note = uploadckanDataForm.abstr;
						// 検索タグ
						presetData.tags = uploadckanDataForm.tags;
					}

					if (insert) {
						ckanpresetdataInfoService.insert(presetData);
					}
					else {
						ckanpresetdataInfoService.update(presetData);
					}
				}
			}

			// レイヤ未選択かつ、デフォルト更新もしなかった場合.
			if (StringUtil.isEmpty(uploadckanDataForm.layerid)) {
				if (uploadckanDataForm.updateDefault == false) {
					uploadckanDataForm.error = lang.__("Target layer is required.");
					return "/admin/uploadckanData/finish";
					//throw new ServiceException(lang.__("Target layer is required."));
				}
				else {
					ActionMessages messages = new ActionMessages();
					messages.add(ActionMessages.GLOBAL_MESSAGE, new ActionMessage(lang.__("Meta data default info updated."), false));
					ActionMessagesUtil.addMessages(SpringContext.getRequest(), messages);
					return "/admin/uploadckanData/finish";
				}
			}

	        //テーブルマスト情報検索 --> 名称を特定
	        //optionのvalueは、「地図マスター情報．地図ID:テーブルマスター情報．レイヤID:テーブルマスター情報．ID」のレイアウト。

			int cid = -1;
			Long mapId = null;
			if (tablemasterInfoId != null) {
				MapmasterInfo mapmasterInfo = mapmasterInfoService.findById(tablemasterInfo.mapmasterinfoid);
				if(mapmasterInfo==null) { throw new ServiceException(lang.__("Metadata registration error: map master info of table master info ID {0} not found.", tablemasterInfoId)); }
				cid = mapmasterInfo.communityid;
				mapId = mapmasterInfo.mapid;
	
				// 訓練モード
				if (isTraining) {
					mapId = mapmasterInfo.trainingmapid;
					layerId = tablemasterInfo.traininglayerid;
					layerInfo = mapDB.getLayerInfo(layerId);
				}
	
				try {
					// レイヤの公開／非公開
					if ("1".equals(uploadckanDataForm.isLayerOpen)) {
						// 地図をインターネットに公開する
						MapGroupInfo.insert(cid, MapGroupInfo.TARGET_INTERNET, mapId, MapGroupInfo.TYPE_OPEN);
						// 元レイヤ非公開
						LayerGroupInfo.delete(cid, LayerGroupInfo.TARGET_INTERNET, layerId);
						// 公開ビューレイヤをインターネットに公開する
						LayerGroupInfo.insert(cid, LayerGroupInfo.TARGET_INTERNET, layerInfo.getPubView(), LayerGroupInfo.SHARE_READ);
					}
					else {
						// 元レイヤ非公開
						LayerGroupInfo.delete(cid, LayerGroupInfo.TARGET_INTERNET, layerId);
						// 公開ビューレイヤ非公開
						LayerGroupInfo.delete(cid, LayerGroupInfo.TARGET_INTERNET, layerInfo.getPubView());
					}
				}
				catch(Exception e) {
					throw new ServiceException(lang.__("Unable to set publishing settings of map or layer."), e);
				}
			}
	
	      	//ファイル識別子生成
	        String mdFileID = (layerId != null ? layerId : "geotiff-" + geotifflayerInfoId) + "_" + uploadckanDataForm.infoType;

			// DBに保存されたメタデータIDがあるか確認
	        boolean update = false;
			List<CkanmetadataInfo> infos = ckanmetadataInfoService.findByLocalgovinfoid(localgovinfoid);
			if (0 < infos.size()) {
				if (tablemasterInfo != null) {
					long tablemasterinfoid = tablemasterInfo.id;
					for(CkanmetadataInfo info : infos) {
						if (info.tablemasterinfoid == null)
							continue;
						if (info.layerid == null)
							info.layerid = tablemasterInfo.layerid;
						if (info.tablemasterinfoid.equals(tablemasterinfoid) && info.layerid.equals(layerId)) {
							mdFileID = info.name;
							update = true;
							break;
						}
					}
				}

				// GeoTIFFレイヤ
				else if (geotifflayerInfoId != null) {
					for (CkanmetadataInfo info : infos) {
						if (info.layerid.equals("geotiff-" + geotifflayerInfoId)) {
							update = true;
							mdFileID = info.name;
							break;
						}
					}
				}
			}

			if (!update) {
				//既にクリアリングハウスに登録済かどうか確認する
				String resourceUrl = geotifflayerInfoId == null ? uploadckanDataForm.wms : uploadckanDataForm.xyz;
				//最大の（最新の）ファイル識別子を求める
				String maxId = "";
				for (int start = 1; start < 10000; start += 10) {
					String json = CKANUtil.getRecords(ckanurl, ckanService.getApiKey(isTraining), null, resourceUrl, null, start, 10, 1, /*myOrganization*/true);
					JSONObject jsonObj = new JSONObject(json.replaceAll("\n", "\\n"));
					JSONObject result = jsonObj.getJSONObject("result");
					int recCnt = result.getJSONArray("results").length();
					if (recCnt == 0)
						break;
					for (int rec = 0; rec < recCnt; rec++) {
						String id = result.getJSONArray("results").getJSONObject(rec).optString("name");
						if (id.compareTo(maxId) > 0)
							maxId = id;
						update = true;
					}
				}
				//既存のメタデータを更新する
				if (update)
					mdFileID = maxId;
			}

	  		// サムネイル URL
	  		String thumbnailUrl = null;
	  		if (geotifflayerInfoId == null) {
		  		if (uploadckanDataForm.wms != null) {
		  			String spatial = uploadckanDataForm.spatial;
		  			if (StringUtils.isEmpty(spatial))
		  				spatial = uploadckanDataForm.spatialForThum;
		  			if (StringUtils.isNotEmpty(spatial)) {
			  			try {
			  				Envelope e = (new GeometryJSON()).read(spatial).getEnvelopeInternal();
			  				double[] bbox = new double[] { e.getMinX(), e.getMinY(), e.getMaxX(), e.getMaxY() };
			  				thumbnailUrl = CKANUtil.thumbnailUrl(mdFileID, cid, mapId, layerId, bbox, 900913);
			  			} catch (Exception e) {
			  			}
		  			}
		  		}
	  		}
	  		else {
				thumbnailUrl = CKANUtil.thumbnailUrlFromDataUrl(mdFileID, uploadckanDataForm.thumbnail);
	  		}

			// 災害ID、災害名
//			List<TrackData> trackDatas = trackDataService.findByCurrentTrackDatas(localgovinfoid);
//			String disasterId = null;
//			String disasterName = null;
//			if (trackDatas.size() > 0) {
//				disasterId = trackDatas.get(0).id + "";
//				disasterName = trackDatas.get(0).name;
//			}

			HashMap<String,Object> items = new HashMap<String, Object>();
	        items.put("name",			mdFileID);
	        items.put("title",			uploadckanDataForm.title);
	        items.put("isOpen",			uploadckanDataForm.isOpen);
//	        items.put("infoType",		uploadckanDataForm.infoType);
//	        items.put("depInfoType",	uploadckanDataForm.depInfoType);
//	        items.put("systemName",		uploadckanDataForm.systemName);
	        items.put("systemUrl",		uploadckanDataForm.systemUrl);
	        items.put("language",		uploadckanDataForm.language);
//	        items.put("maxx",			uploadckanDataForm.maxx);
//	        items.put("maxy",			uploadckanDataForm.maxy);
//	        items.put("minx",			uploadckanDataForm.minx);
//	        items.put("miny",			uploadckanDataForm.miny);
	        items.put("spatial",		uploadckanDataForm.spatial);
	        items.put("abstr",			uploadckanDataForm.abstr);
	        items.put("tags",			uploadckanDataForm.tags);
	        items.put("licenseInfo",	uploadckanDataForm.licenseInfo);
	        items.put("organization",	uploadckanDataForm.organization);
	        items.put("author",			uploadckanDataForm.author);
	        items.put("authorEmail",	uploadckanDataForm.authorEmail);
	        items.put("metadataCreated",uploadckanDataForm.metadataCreated);
	        items.put("maintainer",		uploadckanDataForm.maintainer);
	        items.put("maintainerEmail",uploadckanDataForm.maintainerEmail);
	        items.put("version",		uploadckanDataForm.version);
	        items.put("exTemp",			uploadckanDataForm.exTemp);
	        items.put("wms",			uploadckanDataForm.wms);
	        items.put("wmsId",			uploadckanDataForm.wmsId);
	        items.put("wfs",			uploadckanDataForm.wfs);
	        items.put("wfsId",			uploadckanDataForm.wfsId);
	        items.put("geojson",		uploadckanDataForm.geojson);
	        items.put("geojsonId",		uploadckanDataForm.geojsonId);
	        items.put("xyz",			uploadckanDataForm.xyz);
	        items.put("xyzId",			uploadckanDataForm.xyzId);
	       	items.put("thumnailUrl",	thumbnailUrl);
//	       	items.put("disasterId",		disasterId);
//	       	items.put("disasterName",	disasterName);
	        items.put("isLayerOpen",	uploadckanDataForm.isLayerOpen);
	        items.put("informationDate",uploadckanDataForm.informationDate);

			//完了画面に表示するためのデータ
	       	uploadckanDataForm.mdFileID 	= mdFileID;
			uploadckanDataForm.update		= update;

			boolean ret = false;
			try {
				ret = CKANUtil.uploadMetadata(ckanurl, ckanService.getApiKey(isTraining), items, update, isTraining);
				if (ret == false) {
					if (items.get("error") != null) {
						uploadckanDataForm.error = (String)items.get("error");
						return "/admin/uploadckanData/finish";
					}
					throw new ServiceException("Upload metadata failed.");
				}
			} catch(Exception e) {
				throw new ServiceException(lang.__("Failed to register meta data into clearing house for production."+"\n"+e.getMessage()), e);
			}

			//外部クリアリングハウスへ正常に登録できた場合、クリアリングハウス事前データ情報（clearinghousemetadata_info）へレコード挿入する。
			if (ret) {
				CkanmetadataInfo entity = new CkanmetadataInfo();
				if (update) {
					BeanMap conds = new BeanMap();
					conds.put(Names.ckanmetadataInfo().name().toString(), mdFileID);
					List<CkanmetadataInfo> results = ckanmetadataInfoService.findByCondition(conds);
					if (results.size() > 0)
						entity = results.get(0);
					else
						update = false;
				}
				entity.name					= mdFileID;
				entity.localgovinfoid 		= localgovinfoid;
				entity.tablemasterinfoid 	= tablemasterInfoId;
				entity.infotype 			= (String)items.get("infoType");
				entity.title				= (String)items.get("title");
				entity.note					= (String)items.get("abstr");
				entity.ownerorg				= (String)items.get("organization");
				entity.ownerorgtitle		= uploadckanDataForm.organizationTitle;
				entity.tags					= (String)items.get("tags");
				entity.layerid				= layerId != null ? layerId : "geotiff-" + geotifflayerInfoId;
				entity.layerpublic			= "1".equals((String)items.get("isLayerOpen"));

				if (update)
					ckanmetadataInfoService.update(entity);
				else
					ckanmetadataInfoService.insert(entity);

				if (layerId != null) {
					// ｅコミマップのレイヤ情報を更新する
					// 要約
					layerInfo.description = uploadckanDataForm.abstr;
					// 作成者
					/*
					String author = uploadckanDataForm.author;
					if (author != null && !author.isEmpty()) {
						List<BeanMap> users = tableService.selectAll("_user");
						Integer userId = null;
						// nser_name が一致するユーザを探す
						for (BeanMap user : users) {
							if (author.equals(user.get("userName"))) {
								// ２件以上一致した場合は無効とする
								if (userId != null) {
									userId = null;
									break;
								}
								userId = (Integer)user.get("userId");
							}
						}
						if (userId != null) {
							layerInfo.ownerId = userId.intValue();
						}
					}
					*/
					layerInfo.attribution = uploadckanDataForm.author;
					mapDB.updateLayerInfo(layerInfo);
				}

				// メタデータ登録時にすでに災害が起動している場合はもう一度メタデータ更新する ???
			}

		}
		catch(Exception e) {
			logger.error(loginDataDto.logInfo()+ "\n" + e.getMessage(), e);
			ActionMessages errors = new ActionMessages();
			errors.add(ActionMessages.GLOBAL_MESSAGE, new ActionMessage(e.getMessage(), false));
			ActionMessagesUtil.addErrors(bindingResult, errors);
			logger.error("UploadCkan failed: "+e.getMessage(), e);
			setupModel(model);
			return "/admin/uploadckanData/index";
		}
		return "/admin/uploadckanData/finish";
	}

	protected CkanmetadatadefaultInfo getDefault(Long localgovinfoid) {
		BeanMap conditions = new BeanMap();
		if(localgovinfoid != ADMIN_LOCALGOVINFOID){
			//システム管理者でなければ参照できるデータをログインした自治体(ID)で絞り込む
			conditions.put(ckanmetadatadefaultInfo().localgovinfoid().toString(), localgovinfoid);
		}
		List<CkanmetadatadefaultInfo> defaults = ckanmetadatadefaultInfoService.findByCondition(conditions, ckanmetadatadefaultInfo().id().toString(), ASC, null, null);

		return 0 < defaults.size() ? defaults.get(0) : null;
	}

	protected CkanpresetdataInfo getPresetData(CkanmetadatadefaultInfo defaultInfo, TablemasterInfo tablemsterInfo)  {
		if (tablemsterInfo != null && defaultInfo!=null) {
			BeanMap conditions = new BeanMap();
			conditions.put(ckanpresetdataInfo().ckanmetadatadefaultinfoid().toString(), defaultInfo.getId());
			conditions.put(ckanpresetdataInfo().tablemasterinfoid().toString(), tablemsterInfo.getId());
			List<CkanpresetdataInfo> presets = ckanpresetdataInfoService.findByCondition(conditions, ckanpresetdataInfo().id().toString(), ASC, null, null);
			return 0 < presets.size() ? presets.get(0) : null;
		}
		else {
			return null;
		}
	}

	/**
	 * 対象レイヤプルダウンの値変更
	 *
	 * @return 表示ページ
	 * @throws IOException
	 */
	@RequestMapping(value="/changevalue")
	@ResponseBody
	public ResponseEntity<String> changevalue() throws IOException {

		final HttpHeaders httpHeaders= new HttpHeaders();
		httpHeaders.setContentType(MediaType.APPLICATION_JSON);

		MapDB mapDB = MapDB.getMapDB();

		Long localgovinfoid = loginDataDto.getLocalgovinfoid();
		LocalgovInfo localgovInfo = localgovInfoService.findById(localgovinfoid);

		// 訓練モード
		//List<TrackData> trainingTrackDatas = trackDataService.findByCurrentTrackDatas(loginDataDto.getLocalgovinfoid(), true);
		//boolean isTraining = 0 < trainingTrackDatas.size();
		boolean isTraining = "1".equals(request.getParameter("isTraining"));

		String ckanurl = isTraining ? Config.getString("CKAN_URL_TRAINING") : Config.getString("CKAN_URL");
		String wms = null;
		String wfs = null;
		String geojson = null;
		String xyz = null;

		int cid = -1;
		Long mapId = null;
		String layerId = null;
		LayerInfo layerInfo = null;
		TablemasterInfo tablemasterInfo = null;
		Long geotifflayerInfoId = null;
		GeotifflayerInfo geotifflayerInfo = null;
		String[] exTemp = null;

		if ("GEOTIFF".equals(request.getParameter("mapId"))) {
			geotifflayerInfoId = RequestParamUtil.getId(request, "id");
			geotifflayerInfo = geotifflayerInfoService.findById(geotifflayerInfoId);
			xyz = geotiffService.getXYZUrl(geotifflayerInfoId);
			exTemp = new String[] { null, null };
		}

		else {
			// マップIDをパラメータから取得
			mapId = RequestParamUtil.getId(request, "mapId");
			MapInfo mapInfo = mapDB.getMapInfo(mapId);
	
			cid = mapInfo.communityId;
	
			// レイヤIDをパラメータから取得
			layerId = (String) request.getParameter("layerId");
			tablemasterInfo = tablemasterInfoService.findByLayerId(layerId);
			layerInfo = mapDB.getLayerInfo(layerId);
			// UserInfo userInfo = mapDB.getUserInfo(layerInfo.ownerId);

			// 訓練モード
			if (isTraining) {
				long tablemasterInfoId = RequestParamUtil.getId(request, "id");
				tablemasterInfo = tablemasterInfoService.findById(tablemasterInfoId);
				MapmasterInfo mapmasterInfo = mapmasterInfoService.findById(tablemasterInfo.mapmasterinfoid);
				mapId = mapmasterInfo.trainingmapid;
				layerId = tablemasterInfo.traininglayerid;
				layerInfo = mapDB.getLayerInfo(layerId);
			}

			String pubView = layerInfo.getPubView();
			if (StringUtil.isEmpty(pubView))
				pubView = layerId;
			wms = ckanService.getWMSURL(request, localgovInfo, mapId, pubView);
			wfs = ckanService.getWFSURL(request, localgovInfo, cid, mapId, pubView);
			geojson = ckanService.getGeoJSONURL(request, localgovInfo, cid, mapId, pubView);

			// ユーザには infinity 形式で表示
			exTemp = ckanService.getExTemp(layerId);
			if(ExMapDB.isNegativeInfinity(exTemp[0])) exTemp[0] = "-infinity";
			if(ExMapDB.isPositiveInfinity(exTemp[0])) exTemp[0] = "infinity";
			if(ExMapDB.isNegativeInfinity(exTemp[1])) exTemp[1] = "-infinity";
			if(ExMapDB.isPositiveInfinity(exTemp[1])) exTemp[1] = "infinity";
		}

		if(exTemp[0]==null && exTemp[1]!=null) exTemp[0] = "-infinity";
		if(exTemp[1]==null && exTemp[0]!=null) exTemp[1] = "infinity";

		// 既にクリアリングハウスに登録済かどうか確認する
		boolean isRegistered = false;
		String metadataid = null;

		// DBに保存されたメタデータIDがあるか確認
		List<CkanmetadataInfo> infos = ckanmetadataInfoService.findByLocalgovinfoid(localgovinfoid);
		if (0 < infos.size()) {
			if (tablemasterInfo != null) {
				long tablemasterinfoid = tablemasterInfo.id;
				for (CkanmetadataInfo info : infos) {
					if (info.tablemasterinfoid == null)
						continue;
					if (info.layerid == null)
						info.layerid = tablemasterInfo.layerid;
					if (info.tablemasterinfoid.equals(tablemasterinfoid) && info.layerid.equals(layerId)) {
						isRegistered = true;
						metadataid = info.name;
						break;
					}
				}
			}

			// GeoTIFFレイヤ
			else if (geotifflayerInfoId != null) {
				for (CkanmetadataInfo info : infos) {
					if (info.layerid.equals("geotiff-" + geotifflayerInfoId)) {
						isRegistered = true;
						metadataid = info.name;
						break;
					}
				}
			}
		}

		// DBに保存されたメタデータIDがなければ、クリアリングハウスから同じWMSURLがあるか確認
		if (isRegistered == false) {
			try {
				String resourceUrl = wms != null ? wms : xyz;
				String json = CKANUtil.getRecords(ckanurl, ckanService.getApiKey(isTraining), null, resourceUrl, null, 1, 1, 1, /*myOrganization*/true);
				JSONObject jsonObj;
				jsonObj = new JSONObject(json.replaceAll("\n", "\\n"));
				JSONObject result = jsonObj.getJSONObject("result");
				isRegistered = result.getInt("count") > 0;
				if (isRegistered) {
					JSONArray record = result.getJSONArray("results");
					if (0 < record.length()) {
						metadataid = record.getJSONObject(0).optString("name");
					}
				}
			} catch (JSONException e) {
				logger.error(e.getMessage(), e);
			}
		}

		JSONObject obj = new JSONObject();
		try {
			if (isRegistered && StringUtil.isNotEmpty(metadataid)) {
				obj = ckanService.getRecordById(metadataid, isTraining, null);

				// 作成日／修正日を整形する
				SimpleDateFormat df = new SimpleDateFormat(lang.__("yyyy/M/d H:m（zzz）"));
				String created = obj.optString("metadataCreated");
				if (StringUtil.isNotEmpty(created)) {
					obj.put("createdFormatted", df.format(DatatypeConverter.parseDateTime(created + "Z").getTime()));
				}
				String modified = obj.optString("metadataModified");
				if (StringUtil.isNotEmpty(modified)) {
					obj.put("modifiedFormatted", df.format(DatatypeConverter.parseDateTime(modified + "Z").getTime()));
				}
			}
			else {
				isRegistered = false;
				CkanmetadatadefaultInfo defaultInfo = getDefault(localgovinfoid);
				CkanpresetdataInfo presetData = getPresetData(defaultInfo, tablemasterInfo);

				// メタデータに関する情報
				{
					// 公開・非公開
					obj.put("isOpen", "1");

					// 情報種別（UUID）
					obj.put("infoType", UUID.randomUUID().toString());

					// システム名
					obj.put("systemName", lang.__("Open-Xedge"));
					if (loginDataDto.getLocalgovInfo() != null && StringUtil.isNotEmpty(loginDataDto.getLocalgovInfo().systemname))
						obj.put("systemName", loginDataDto.getLocalgovInfo().systemname);

					// システムURL
					obj.put("systemUrl", request.getRequestURL().toString().replaceAll("admin/uploadckanData.*", ""));

					// 言語
					obj.put("language", lang.getLangCode());

					// 地図情報
					// GeTIFFレイヤ
					if (geotifflayerInfo != null) {
						double[] bbox = new double[4];
						int i = 0;
						for (String val : geotifflayerInfo.bbox.split(","))
							bbox[i++] = Double.parseDouble(val);							
						CKANUtil.getSpatial("spatial", bbox, obj);
					}
					else
						CKANUtil.getSpatial(mapId, layerId, obj);
				}

				// 地図データに関する情報
				{
					// タイトル
					obj.put("title", (isTraining ? lang.__("[Training]") : "")
							+ (tablemasterInfo != null ? tablemasterInfo.name : geotifflayerInfo.name));

					if (presetData != null) {
						// タイトル
						obj.put("title", presetData.title);
						// 内容の要約
						if (presetData.note != null && !presetData.note.isEmpty())
							obj.put("abstr", presetData.note);
						// 検索タグ
						obj.put("tags", presetData.tags);
					}
				}

				// メタデータ/地図データに関する問い合わせ先情報
				{
					// obj.put("author", userInfo.name);
					if (layerInfo != null) {
						obj.put("author", layerInfo.attribution);
						obj.put("abstr", layerInfo.description);
					}
					obj.put("wms", wms);
					obj.put("wfs", wfs);
					obj.put("geojson", geojson);
					obj.put("xyz", xyz);

					if (defaultInfo != null) {
						// 作成者
						if (defaultInfo.author != null && !defaultInfo.author.isEmpty())
							obj.put("author", defaultInfo.author);
						// 作成者のメールアドレス
						obj.put("authorEmail", defaultInfo.authoremail);
						// メンテナー
						obj.put("maintainer", defaultInfo.maintainer);
						// メンテナーのメールアドレス
						obj.put("maintainerEmail", defaultInfo.maintaineremail);
					}
				
					// 情報日時
					Timestamp infoemationdate = metadataUpdateService.getLayerFeaturesModified(layerId);
					obj.put("informationDate", datetimeFormatUTC.format(infoemationdate));
				}
			}

			// 地図の表示範囲を取得する
			if (mapId != null)
				CKANUtil.getSpatialForThum(mapId, obj);


			// 組織・ライセンス情報
			organizationList = CKANUtil.getOrganizetionList(ckanService.getApiKey(isTraining), isTraining, false);
			licenseList = CKANUtil.getLicenseList(isTraining);
			obj.put("organizationList", new JSONArray(organizationList));
			obj.put("licenseList", new JSONArray(licenseList));

		} catch(Exception e) {
			logger.error(e.getMessage(), e);
		}

		// プロパティを登録
		try {
			obj.put("mapId", mapId);
			obj.put("layerId", layerId);
//			obj.put("wms", wms);
//			obj.put("wfs", wfs);
			obj.put("exTemp", exTemp);
			obj.put("registered", isRegistered);
			obj.put("hasPubView", layerInfo == null || StringUtil.isNotEmpty(layerInfo.getPubView()));

			// レイヤの公開／非公開
			String isLayerOpen = "1";
			if (cid >= 0) {
				MapGroupInfo mapGroupInfo = MapGroupInfo.getMapGroupInfo(cid, LayerGroupInfo.TARGET_INTERNET, mapId);
				LayerGroupInfo layerGropInfo = LayerGroupInfo.getLayerGroupInfo(cid, LayerGroupInfo.TARGET_INTERNET, layerId);
				isLayerOpen = mapGroupInfo != null && layerGropInfo != null ? "1" : "2";
			}
			obj.put("isLayerOpen", isLayerOpen);

		} catch (Exception e) {
			e.printStackTrace();
		}

		// 出力の準備
		return new ResponseEntity<String>(obj.toString(), httpHeaders, HttpStatus.OK);
	}

	/**
	 * 日付の入力値をチェックする
	 *
	 * @return 表示ページ
	 * @throws IOException
	 */
	@RequestMapping(value="/checkdate")
	@ResponseBody
	public String checkdate() throws IOException {
		String dateIn = request.getParameter("date");
		String dateOut = "";
		SimpleDateFormat df = new SimpleDateFormat(lang.__("yyyy/M/d H:m（zzz）"));
		if (dateIn != null && !dateIn.isEmpty()) {
			Date date;
			try {
				date = df.parse(dateIn);
			} catch (ParseException e) {
				return "{ \"error\":true }";
			}

			Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
			calendar.setTime(date);
			dateOut = DatatypeConverter.printDateTime(calendar).replaceAll("Z$", "");
		}
		return "{ \"result\":\"" + dateOut + "\"}";
	}

}
