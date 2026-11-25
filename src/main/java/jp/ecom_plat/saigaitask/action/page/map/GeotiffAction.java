package jp.ecom_plat.saigaitask.action.page.map;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Status;
import jakarta.transaction.UserTransaction;
import jakarta.validation.Valid;

import org.json.JSONException;
import org.seasar.framework.beans.util.BeanMap;
import org.seasar.framework.util.StringUtil;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.ResponseBody;

import jp.ecom_plat.saigaitask.action.AbstractAction;
import jp.ecom_plat.saigaitask.action.ServiceException;
import jp.ecom_plat.saigaitask.beans.StringToListEditor;
import jp.ecom_plat.saigaitask.entity.db.GeotifflayerInfo;
import jp.ecom_plat.saigaitask.entity.db.Sip4duploadInfo;
import jp.ecom_plat.saigaitask.entity.db.TrackData;
import jp.ecom_plat.saigaitask.entity.names.Sip4duploadInfoNames;
import jp.ecom_plat.saigaitask.form.page.map.GeoTiffForm;
import jp.ecom_plat.saigaitask.service.FileService;
import jp.ecom_plat.saigaitask.service.GeotiffService;
import jp.ecom_plat.saigaitask.service.db.GeotifflayerInfoService;
import jp.ecom_plat.saigaitask.service.db.SessionmetadataDataService;
import jp.ecom_plat.saigaitask.service.db.Sip4dinfotypeInfoService;
import jp.ecom_plat.saigaitask.service.db.Sip4duploadInfoService;
import jp.ecom_plat.saigaitask.service.db.TrackDataService;
import jp.ecom_plat.saigaitask.service.ecommap.FileUploadService;
import net.sf.json.JSONObject;

/**
 * GeoTIFF登録機能
 */
@jp.ecom_plat.saigaitask.action.RequestScopeController
public class GeotiffAction extends AbstractAction {

	/** アクションフォーム */
	protected GeoTiffForm geoTiffForm;

	@Resource protected FileUploadService fileUploadService;
	@Resource protected FileService fileService;
	@Resource protected GeotifflayerInfoService geotifflayerInfoService;
	@Resource protected GeotiffService geotiffService;
	@Resource protected TrackDataService trackDataService;
	@Resource protected SessionmetadataDataService sessionmetadataDataService;
	@Resource protected Sip4duploadInfoService sip4duploadInfoService;
	@Resource protected GeotiffSip4dAction geotiffSip4dAction;
	@Resource private UserTransaction userTransaction;

	@InitBinder("mapApiForm")
    public void initBinder(WebDataBinder binder, HttpServletRequest request) {
        binder.registerCustomEditor(List.class, "wkt", new StringToListEditor());
    }

	@org.springframework.web.bind.annotation.RequestMapping("/page/map/geotiff")
	public String index(Map<String,Object>model, @Valid @ModelAttribute GeoTiffForm geoTiffForm, BindingResult bindingResult) {
		model.put("mode", "list");
		model.put("title", lang.__("GeoTIFF layer list"));

		// 新しく登録された順でリスト取得
		List<GeotifflayerInfo> geotifflayerInfos = geotifflayerInfoService.findByLocalgovinfoidOrderById(loginDataDto.getLocalgovinfoid(), /*asc*/false);
		model.put("geotifflayerInfos", geotifflayerInfos);

		model.put("tilestatusMap", geotifflayerInfoService.getTilestatusMap());
		model.put("sip4dstatusMap", geotifflayerInfoService.getSip4dstatusMap());

		return "/page/map/geotiff/index";
	}

	@org.springframework.web.bind.annotation.RequestMapping("/page/map/geotiff/regist")
	public String registGET(Map<String,Object>model, @Valid @ModelAttribute GeoTiffForm geoTiffForm, BindingResult bindingResult) {
		model.put("mode", "regist");
		model.put("title", lang.__("Register new GeoTIFF layer"));
		// SIP4D CKAN 送信方法
		BeanMap conditions = new BeanMap();
		conditions.put(Sip4duploadInfoNames.localgovinfoid().toString(), loginDataDto.getLocalgovinfoid());
		conditions.put(Sip4duploadInfoNames.raster().toString(), true);
		conditions.put(Sip4duploadInfoNames.valid().toString(), true);
		List<Sip4duploadInfo> sip4duploadInfoList = sip4duploadInfoService.findByCondition(conditions);
		model.put("sip4dList", sip4duploadInfoList);

		return "/page/map/geotiff/index";
	}

	@org.springframework.web.bind.annotation.RequestMapping(value="/page/map/geotiff/regist", method=org.springframework.web.bind.annotation.RequestMethod.POST)
	@ResponseBody
	public String registPOST(Map<String,Object>model, @Valid @ModelAttribute GeoTiffForm geoTiffForm, BindingResult bindingResult) {

		// 成功レスポンス
		boolean success = false;
		String msg = "";
		GeotifflayerInfo geotifflayerInfo = null;

		// 登録処理
		if(geoTiffForm.id==null) {
			try {
				// アップロードディレクトリは WEB-INF/data/自治体ID/raster/YYYY/MM/DD
				File uploadDir = geotiffService.getUploadDir(loginDataDto.getLocalgovinfoid());

				// .tif のみ許可してアップロードディレクトリにファイルを保存する。
				HashSet<String> allowedExtent = new HashSet<String>(Arrays.asList(new String[]{"tif"}));
				String savedFileName = fileUploadService.uploadFile(geoTiffForm.file, uploadDir.getPath(), allowedExtent);
				File tiffFile = new File(uploadDir, savedFileName);

				// GeoTIFFファイルからBBOX・解像度などを取得できればGeoTIFFレイヤ情報を作成してDBに登録する。
				String originalFilename = geoTiffForm.file.getOriginalFilename();
				String layerName = geoTiffForm.name;
				geotifflayerInfo = geotiffService.upsertGeotifflayerInfo(new GeotifflayerInfo(), loginDataDto, tiffFile, originalFilename, layerName);

				// XYZタイル変換処理をトリガーする
				geotiffService.startCreateXYZTileProcess(geotifflayerInfo);

				// 地図追加
				geotiffService.updateSessionMetadata(geotifflayerInfo, geoTiffForm.addlayer, geoTiffForm.layeropacity, Long.parseLong(geoTiffForm.menuinfoid));

				geoTiffForm.id = String.valueOf(geotifflayerInfo.id);
				geoTiffForm.geotiffSip4dForm.geotifflayerinfoid = Long.valueOf(geotifflayerInfo.id);

				success = true;
			} catch(Exception e) {
				success = false;
				if(e instanceof ServiceException) msg = e.getMessage();
				else msg = lang.__("Unable to register GeoTIFF layer info")+e.getMessage();
				logger.error(msg, e);
			}
		}
		// 更新処理/削除処理
		else if(StringUtil.isNotEmpty(geoTiffForm.id)) {
			try {
				long geotifflayerinfoid = Long.parseLong(geoTiffForm.id);

				// 更新はレイヤ名の変更くらい
				geotifflayerInfo = geotifflayerInfoService.findById(geotifflayerinfoid);
				geotifflayerInfo.name = geoTiffForm.name;
				geotifflayerInfoService.updateWithoutTilestatus(geotifflayerInfo);

				// 削除する場合
				// 管理画面の実装と合わせること。
				// @see jp/ecom_plat/saigaitask/action/admin/GeotifflayerInfoAction.java
				if(geoTiffForm.delete) {
					// XYZタイル変換が実行中なら実行キャンセルする（tilestatusが作成エラーになる）
					geotiffService.stopCreateXYZTileProcess(geotifflayerinfoid);

					// 削除フラグを立てる
					geotiffService.delete(geotifflayerinfoid);
				}
				// 更新の場合
				else {
					// 再アップロードの場合
					if(geoTiffForm.file!=null && !geoTiffForm.file.isEmpty()) {
						// TIFF画像やXYZタイルを削除するためにエンティティを取っておく
						GeotifflayerInfo oldGeotifflayerInfo = geotifflayerInfoService.findById(geotifflayerinfoid);

						// XYZタイル変換が実行中なら実行キャンセルする（tilestatusが作成エラーになる）
						geotiffService.stopCreateXYZTileProcess(geotifflayerinfoid);

						// アップロードディレクトリは WEB-INF/data/自治体ID/raster/YYYY/MM/DD
						File uploadDir = geotiffService.getUploadDir(loginDataDto.getLocalgovinfoid());

						// .tif のみ許可してアップロードディレクトリにファイルを保存する。
						HashSet<String> allowedExtent = new HashSet<String>(Arrays.asList(new String[]{"tif"}));
						String savedFileName = fileUploadService.uploadFile(geoTiffForm.file, uploadDir.getPath(), allowedExtent);
						File tiffFile = new File(uploadDir, savedFileName);

						// GeoTIFFファイルからBBOX・解像度などを取得できればGeoTIFFレイヤ情報を作成してDBに登録する。
						String originalFilename = geoTiffForm.file.getOriginalFilename();
						String layerName = geoTiffForm.name;
						geotifflayerInfo = geotiffService.upsertGeotifflayerInfo(geotifflayerInfo, loginDataDto, tiffFile, originalFilename, layerName);

						// 古いXYZタイルを削除する
						geotiffService.deleteXYZTile(oldGeotifflayerInfo);

						// XYZタイル変換処理をトリガーする
						geotiffService.startCreateXYZTileProcess(geotifflayerInfo);

						// 古いTIFF画像を削除する
						geotiffService.deleteTiffFile(oldGeotifflayerInfo);
					}
					// タイル再作成の場合
					else if(geoTiffForm.recreatetile) {
						// TIFF画像の変更はないので、作成されたタイルを削除する必要はない
						// XYZタイル変換処理をトリガーする
						geotiffService.startCreateXYZTileProcess(geotifflayerInfo);
					}

					// 地図追加
					geotiffService.updateSessionMetadata(geotifflayerInfo, geoTiffForm.addlayer, geoTiffForm.layeropacity, Long.parseLong(geoTiffForm.menuinfoid));
				}

				success = true;
			} catch(Exception e) {
				success = false;
				if(e instanceof ServiceException) msg = e.getMessage();
				else msg = lang.__("Unable to update GeoTIFF layer info")+e.getMessage();
				logger.error(msg, e);
			}
		}

		// v2.8: GeoTiffアップロードが成功したら、SIP4Dサーバへもアップロードする。
		if (success && geoTiffForm.registSip4d && !geoTiffForm.delete) {
			try {
				String sip4dResult = geotiffSip4dAction.save(geoTiffForm.geotiffSip4dForm);
				org.json.JSONObject json = new org.json.JSONObject(sip4dResult);
                success = Boolean.valueOf(json.optString("success"));
                if (!success)
                	msg =  json.optString("message");
            } catch(JSONException e) {
				e.printStackTrace();
			}
		}

		// 結果JSONを生成
		JSONObject result = new JSONObject();
		result.put("success", success);
		result.put("msg", msg);
		if(geotifflayerInfo!=null) {
			result.put("geotifflayerinfoid", geotifflayerInfo.id);
		}

		// 出力の準備
		response.setContentType("application/json");
		response.setCharacterEncoding("UTF-8");

		return result.toString();
	}


	@org.springframework.web.bind.annotation.RequestMapping("/page/map/geotiff/{id}")
	public String detail(Map<String,Object>model, @Valid @ModelAttribute GeoTiffForm geoTiffForm, BindingResult bindingResult) {
		model.put("mode", "detail");
		model.put("title", lang.__("GeoTIFF layer details"));

		// ID指定で検索
		GeotifflayerInfo geotifflayerInfo = geotifflayerInfoService.findById(Long.valueOf(geoTiffForm.id));
		model.put("geotifflayerInfo", geotifflayerInfo);

		// 地図追加の選択状況を取得
		TrackData trackData = trackDataService.findById(loginDataDto.getTrackdataid());
		boolean isTraining = trackData!=null && trackData.trainingplandataid!=null && trackData.trainingplandataid > 0;
		net.sf.json.JSONObject sessionMetadatas = isTraining ? sessionmetadataDataService.getTrainingsessionMetadatas() : sessionmetadataDataService.getSessionMetadatas();
		// メニューIDパラメータが指定されないので、全部渡す
		model.put("sessionMetadatas", sessionMetadatas);

		model.put("tilestatusMap", geotifflayerInfoService.getTilestatusMap());

		// v2.8: SIP4D CAKNへも任意でGeoTiffと併せて登録するため項目を統合
		BeanMap conditions = new BeanMap();
		conditions.put(Sip4duploadInfoNames.localgovinfoid().toString(), loginDataDto.getLocalgovinfoid());
		conditions.put(Sip4duploadInfoNames.raster().toString(), true);
		conditions.put(Sip4duploadInfoNames.valid().toString(), true);
		List<Sip4duploadInfo> sip4duploadInfoList = sip4duploadInfoService.findByCondition(conditions);
		model.put("sip4dList", sip4duploadInfoList);

		return "/page/map/geotiff/index";
	}
}
