package jp.ecom_plat.saigaitask.action.page.map;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.Map.Entry;

import jakarta.annotation.Resource;
import jakarta.transaction.UserTransaction;
import jakarta.validation.Valid;

import org.apache.commons.lang3.StringUtils;
import org.json.JSONException;
import org.json.JSONObject;
import org.seasar.framework.beans.util.BeanMap;
import org.seasar.framework.beans.util.BeanUtil;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import jp.ecom_plat.saigaitask.action.page.AbstractPageAction;
import jp.ecom_plat.saigaitask.entity.db.GeotifflayerInfo;
import jp.ecom_plat.saigaitask.entity.db.Sip4dinfotypeInfo;
import jp.ecom_plat.saigaitask.entity.db.Sip4duploadInfo;
import jp.ecom_plat.saigaitask.entity.names.Sip4dinfotypeInfoNames;
import jp.ecom_plat.saigaitask.entity.names.Sip4duploadInfoNames;
import jp.ecom_plat.saigaitask.form.page.map.GeotiffSip4dForm;
import jp.ecom_plat.saigaitask.service.FileService;
import jp.ecom_plat.saigaitask.service.Sip4dExportService;
import jp.ecom_plat.saigaitask.service.db.GeotifflayerInfoService;
import jp.ecom_plat.saigaitask.service.db.Sip4dinfotypeInfoService;
import jp.ecom_plat.saigaitask.service.db.Sip4duploadInfoService;

@jp.ecom_plat.saigaitask.action.RequestScopeController
public class GeotiffSip4dAction extends AbstractPageAction {
	private static final SimpleDateFormat informationdateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
	static {
		informationdateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
	}

	public GeotiffSip4dForm geotiffSip4dForm;

	@Resource
	protected Sip4duploadInfoService sip4duploadInfoService;
	@Resource
	protected Sip4dinfotypeInfoService sip4dinfotypeInfoService;
	@Resource
	protected Sip4dExportService sip4dExportService;
	@Resource
	protected GeotifflayerInfoService geotifflayerInfoService;
	@Resource
	protected FileService fileService;
	@Resource
	protected UserTransaction userTransaction;

	/**
	 * 「SIP4D CKANへの登録」画面を表示する
	 * @return
	 */
	@org.springframework.web.bind.annotation.RequestMapping(value="/page/map/geotiffsip4d")
	public String index(Map<String,Object>model) {
		try {
			BeanMap conditions = new BeanMap();
			conditions.put(Sip4duploadInfoNames.localgovinfoid().toString(), loginDataDto.getLocalgovinfoid());
			conditions.put(Sip4duploadInfoNames.raster().toString(), true);
			conditions.put(Sip4duploadInfoNames.valid().toString(), true);
			List<Sip4duploadInfo> sip4duploadInfoList = sip4duploadInfoService.findByCondition(conditions);
			/*
			List<Sip4dinfotypeInfo>sip4dList = new ArrayList<Sip4dinfotypeInfo>();
			sip4dList.add(null);
			for (Sip4duploadInfo sip4duploadInfo : sip4duploadInfoList) {
				conditions = new BeanMap();
				conditions.put(Sip4dinfotypeInfoNames.sip4duploadinfoid().toString(), sip4duploadInfo.id);
				conditions.put(Sip4dinfotypeInfoNames.valid().toString(), true);
				sip4dList.addAll(sip4dinfotypeInfoService.findByCondition(conditions));
			}
			model.put("sip4dList", sip4dList);
			*/
			model.put("sip4dList", sip4duploadInfoList);
		}
		catch (Exception e) {
			logger.error("", e);
		}
		return "/page/map/geotiff/sip4d";
	}

	/**
	 * SIP4D情報種別情報を取得する
	 * @return
	 */
	// 詳細タブからのリクエスト
	@org.springframework.web.bind.annotation.RequestMapping(value="/page/map/geotiffsip4d/getdata")
	@ResponseBody
	public String getData(
			@RequestParam("id") Long sip4duploadinfoid,
			@RequestParam("geotifflayerid") Long geotifflayerid) {
		try {

			// 登録済みの　GeoTIFFレイヤを探す
			Sip4duploadInfo sip4duploadInfo = sip4duploadInfoService.findById(sip4duploadinfoid);
			BeanMap conditions = new BeanMap();
			conditions.put(Sip4dinfotypeInfoNames.sip4duploadinfoid().toString(), sip4duploadInfo.id);
			conditions.put(Sip4dinfotypeInfoNames.valid().toString(), true);
			List<Sip4dinfotypeInfo> sip4dinfotypeInfoList = sip4dinfotypeInfoService.findByCondition(conditions);
			Sip4dinfotypeInfo sip4dinfotypeInfo = null;
			for (Sip4dinfotypeInfo info : sip4dinfotypeInfoList) {
				if (geotifflayerid.equals(info.geotifflayerinfoid)) {
					sip4dinfotypeInfo = info;
					break;
				}
			}

			// 登録されていない場合は新規作成
			if (sip4dinfotypeInfo == null) {
				sip4dinfotypeInfo = new Sip4dinfotypeInfo();
				copyDefaultValues(sip4duploadInfo, sip4dinfotypeInfo);
				sip4dinfotypeInfo.sip4duploadinfoid = sip4duploadinfoid;
				sip4dinfotypeInfo.geotifflayerinfoid = geotifflayerid;
			}

			// 情報日時
			Long informationdate = null;
			if (StringUtils.isNotEmpty(sip4dinfotypeInfo.informationdate)) {
				Date date = informationdateFormat.parse(sip4dinfotypeInfo.informationdate);
				informationdate = date.getTime();
			}
			// 情報日時が空の場合は GeoTIFF ファイルの更新日時を設定する
			else {
				GeotifflayerInfo geotifflayerInfo = geotifflayerInfoService.findById(sip4dinfotypeInfo.geotifflayerinfoid);
				if (geotifflayerInfo != null) {
					File file = fileService.getFileBy(geotifflayerInfo.getFilepath());
					if (file.exists()) {
						informationdate = file.lastModified();
					}
				}
			}

			JSONObject result = new JSONObject("{\"data\":{}}");
			JSONObject record = result.getJSONObject("data");
			Map<String, Object> nameValueMap = new HashMap<String, Object>();
			BeanUtil.copyProperties(sip4dinfotypeInfo, nameValueMap);
			for (Entry<String, Object>ent : nameValueMap.entrySet())
				record.put(ent.getKey(), ent.getValue());
			record.put("informationdate", informationdate);

			return result.toString();
		}
		catch (Exception e) {
			logger.error("", e);
		}
		return "{}";
	}

	// 新規登録タブからのリクエスト
	@org.springframework.web.bind.annotation.RequestMapping(value="/page/map/geotiffsip4d/getdata/registtab")
	@ResponseBody
	public String getData(
			@RequestParam("id") Long sip4duploadinfoid
	){
		// 登録済みの　GeoTIFFレイヤを探す
		Sip4duploadInfo sip4duploadInfo = sip4duploadInfoService.findById(sip4duploadinfoid);
		Sip4dinfotypeInfo sip4dinfotypeInfo = new Sip4dinfotypeInfo();
		try {
			// 登録されていない場合は新規作成
			copyDefaultValues(sip4duploadInfo, sip4dinfotypeInfo);
			sip4dinfotypeInfo.sip4duploadinfoid = sip4duploadinfoid;
			//sip4dinfotypeInfo.geotifflayerinfoid = null;

			JSONObject result = new JSONObject("{\"data\":{}}");
			JSONObject record = result.getJSONObject("data");
			Map<String, Object> nameValueMap = new HashMap<String, Object>();
			BeanUtil.copyProperties(sip4dinfotypeInfo, nameValueMap);
			for (Entry<String, Object>ent : nameValueMap.entrySet())
				record.put(ent.getKey(), ent.getValue());

			return result.toString();
		}
		catch (Exception e) {
			logger.error("", e);
		}
		return "{}";
	}

	/**
	 * SIP4Dアップロード
	 * @return
	 */
//	@org.springframework.web.bind.annotation.RequestMapping(value="/page/map/geotiffsip4d/save")
//	@ResponseBody
	public String save(@Valid @ModelAttribute GeotiffSip4dForm geotiffSip4dForm) {
		try {
			Sip4duploadInfo sip4duploadInfo = sip4duploadInfoService.findById(geotiffSip4dForm.sip4duploadinfoid);

			// 情報日時を変換
			if (StringUtils.isNotEmpty(geotiffSip4dForm.informationdate)) {
				Date date = new Date(Long.parseLong(geotiffSip4dForm.informationdate));
				geotiffSip4dForm.informationdate = informationdateFormat.format(date);
			}

			// 新規追加
			Sip4dinfotypeInfo sip4dinfotypeInfo;
			if (geotiffSip4dForm.id == null) {
				sip4dinfotypeInfo = new Sip4dinfotypeInfo();
				copyDefaultValues(sip4duploadInfo, sip4dinfotypeInfo);
				BeanUtil.copyProperties(geotiffSip4dForm, sip4dinfotypeInfo);
				sip4dinfotypeInfo.valid = true;
				sip4dinfotypeInfoService.insert(sip4dinfotypeInfo);
			}

			// 更新
			else {
				sip4dinfotypeInfo = sip4dinfotypeInfoService.findById(geotiffSip4dForm.id);
				BeanUtil.copyProperties(geotiffSip4dForm, sip4dinfotypeInfo);
				sip4dinfotypeInfoService.update(sip4dinfotypeInfo);
			}

			// バックグラウンド処理で DBのデータを使用するため、一旦コミットする
			userTransaction.commit();
			userTransaction.begin();

			// SIP4D アップロード
			sip4dExportService.reschedule(sip4duploadInfo, sip4dinfotypeInfo.id);
			return "{\"success\":true}";
		}
		catch (Exception e) {
			logger.error("", e);
			JSONObject result = new JSONObject();
			try {
				result.put("success", false);
				result.put("message", e.toString());
			} catch (JSONException e1) {
			}
			return result.toString();
		}
	}

	/**
	 * 新規追加のレコードにデフォルト値を設定する
	 * @param sip4duploadInfo
	 * @param sip4dinfotypeInfo
	 */
	private void copyDefaultValues(Sip4duploadInfo sip4duploadInfo, Sip4dinfotypeInfo sip4dinfotypeInfo) {
		sip4dinfotypeInfo.authorname = sip4duploadInfo.authorname;
		sip4dinfotypeInfo.authoremail = sip4duploadInfo.authoremail;
		sip4dinfotypeInfo.maintainername = sip4duploadInfo.maintainername;
		sip4dinfotypeInfo.maintaineremail = sip4duploadInfo.maintaineremail;
		sip4dinfotypeInfo.tags = sip4duploadInfo.tags;
		sip4dinfotypeInfo.openflg = sip4duploadInfo.openflg;
		sip4dinfotypeInfo.licenseid = sip4duploadInfo.licenseid;
		sip4dinfotypeInfo.licensenote = sip4duploadInfo.licensenote;
		sip4dinfotypeInfo.remark = sip4duploadInfo.remark;
		sip4dinfotypeInfo.note = sip4duploadInfo.note;
	}

}

