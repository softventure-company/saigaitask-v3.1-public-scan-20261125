/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
package jp.ecom_plat.saigaitask.action;

import java.text.ParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import jakarta.annotation.Resource;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.UserTransaction;
import jakarta.transaction.Status;

import org.apache.commons.lang3.math.NumberUtils;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import jp.ecom_plat.saigaitask.entity.db.MapmasterInfo;
import jp.ecom_plat.saigaitask.entity.db.TrackData;
import jp.ecom_plat.saigaitask.entity.db.TrackmapInfo;
import jp.ecom_plat.saigaitask.service.db.MapmasterInfoService;
import jp.ecom_plat.saigaitask.service.db.MenutaskInfoService;
import jp.ecom_plat.saigaitask.service.db.TrackDataService;
import jp.ecom_plat.saigaitask.service.db.TrackmapInfoService;
import jp.ecom_plat.saigaitask.service.menuwizard.MenuwizardService;
import jp.ecom_plat.saigaitask.util.Config;
import jp.ecom_plat.saigaitask.util.Constants;

/**
 * メニューウイザードを表示するアクションクラスです.
 */
@jp.ecom_plat.saigaitask.action.RequestScopeController
public class MenuwizardAction extends AbstractAction {

	@Resource
	protected MenuwizardService menuwizardService;

	@Resource
	protected MapmasterInfoService mapmasterInfoService;

	@Resource
	protected MenutaskInfoService menutaskInfoService;

    @Resource protected TrackDataService trackDataService;

    @Resource protected TrackmapInfoService trackmapInfoService;

    @Resource
	protected UserTransaction userTransaction;

	/** 追加メニュー名称 */
	public String addmenuname;
	/** メッセージ */
	public String message;

	/** 記録データ切り替えSELECTオプション */
	public Map<Long, String> trackDataSelectOptions;

	public void setupModel(Map<String,Object>model) {
		super.setupModel(model);
		model.put("addmenuname", addmenuname);
		model.put("message", message);
		model.put("trackDataSelectOptions", trackDataSelectOptions);
	}

	/**
	 * メニューウイザード画面を表示する.
	 * @return フォワード先
	 * @throws ParseException
	 */
	@org.springframework.web.bind.annotation.RequestMapping(value={"/menuwizard", "/menuwizard/index"})
	public String index(Map<String,Object>model) throws ParseException {
		setupModel(model);
		return "/menuwizard/index";
	}

	/**
	 * メニューウイザード画面を表示する。管理画面＞自治体セットアッパーからの遷移
	 * @return フォワード先
	 * @throws ParseException
	 */
	@org.springframework.web.bind.annotation.RequestMapping(value={"/menuwizard/adminindex"})
	public String adminIndex(Map<String,Object>model) throws ParseException {
		// 起動中の災害を取得
    	List<TrackData> trackDatas = trackDataService.findByCurrentTrackDatas(loginDataDto.getLocalgovinfoid());
    	if(trackDatas == null || trackDatas.size() == 0){
    		// 訓練中の記録データが存在するか確認する
    		trackDatas = trackDataService.findByCurrentTrackDatas(loginDataDto.getLocalgovinfoid(), true);
    	}
		// 自治体切り替えSELECTオプション
    	trackDataSelectOptions = new LinkedHashMap<Long, String>();
    	if(trackDatas != null) {
    		for(TrackData trackData : trackDatas) {
    			trackDataSelectOptions.put(trackData.id, trackData.name);
    		}
    	}

		setupModel(model);
		return "/menuwizard/adminindex";
	}

	/**
	 * テンプレートからメニューをコピーし追加する
	 * @return null(フォワードしない)
	 * @throws ParseException
	 */
	@org.springframework.web.bind.annotation.RequestMapping(value={"/menuwizard/createmenu"})
	@TransactionAttribute(TransactionAttributeType.NEVER)
	public ResponseEntity<String> createmenu(Map<String,Object>model, HttpServletResponse res) throws ParseException {

		long targetTrackDataId = 0L;
		long trackmapInfoId = 0L;

		String message;
    	JSONObject json = new JSONObject();
		response.setContentType("application/json");
		response.setCharacterEncoding("UTF-8");
    	MapmasterInfo pmasterInfo = mapmasterInfoService.findByLocalgovInfoId(loginDataDto.getLocalgovinfoid());

		String addmenuname = (String)request.getParameter("addmenuname");
		String trackdataid = (String)request.getParameter("trackdataid");
		if(!StringUtils.isEmpty(trackdataid)) {
			targetTrackDataId = Long.parseLong(trackdataid);
		}else {
			targetTrackDataId = loginDataDto.getTrackdataid();
		}
		TrackData track = trackDataService.findById(targetTrackDataId);

		JSONObject resultJson = null;
		String errorMessage = "";
		String nextPage = "";
		if(StringUtils.isEmpty(addmenuname)) {
			message = lang.__("Name is required.");
		}else {
			if(StringUtils.isEmpty(addmenuname.trim())) {
				message = lang.__("Name is required.");
			}else if(track == null || targetTrackDataId <= 0 || track.endtime != null || loginDataDto.isUsual()){
				message = lang.__("You can not add a menu because you are logged in in normal time mode or not during disaster response.");
			}else {
				try {
					// 複合災害対応
					if(track != null && track.trackmapinfoid != null) {
						trackmapInfoId = track.trackmapinfoid;
					}
					// 複合災害対応前の処理
					else {
						// 記録IDから地図IDを取得する
						TrackmapInfo trackmapInfo = trackmapInfoService.findByTrackDataId(track.trackmapinfoid);
						if(trackmapInfo!=null) {
							trackmapInfoId = track.trackmapinfoid;
						}
					}

					userTransaction.begin();
					resultJson = menuwizardService.createTemplateMenu(
							loginDataDto.getLocalgovinfoid(),
							loginDataDto.getGroupid(),
							pmasterInfo.id,
							pmasterInfo.mapid,
							trackmapInfoId,
							targetTrackDataId,
							loginDataDto.getGroupInfo().ecomuser,
							addmenuname);
					if(resultJson.has("errormessage")) {
						String returnMessage = resultJson.optString("errormessage");
						if(! StringUtils.isEmpty(returnMessage)) {
							switch (returnMessage) {
							case Constants.MENUWIZARDSERVICE_EM_NO_TEMPLATEBASELAYER:
								errorMessage = lang.__("A layer whose layer name is template base layer is not registered in the Table master info.");
								break;
							case Constants.MENUWIZARDSERVICE_EM_NO_TEMPLATEPARENT:
								errorMessage = lang.__("Data whose template flag is 1 is not registered in the Task type info(Templete).");
								break;
							default:
								errorMessage = returnMessage;
								break;
							}
						}
					}

				}catch(Exception e) {
					try {
						userTransaction.setRollbackOnly();
					}catch (Exception e1){
						logger.error(loginDataDto.logInfo(), e1);
					}
					errorMessage = e.getMessage();
				}finally {
					try {
						if(userTransaction.getStatus() == Status.STATUS_ACTIVE) {
							userTransaction.commit();
						}else {
							userTransaction.rollback();
						}
					}catch(Exception e){
						logger.error(loginDataDto.logInfo(), e);
					}
				}

				if(StringUtils.isEmpty(errorMessage)) {
					message = lang.__("Menu added to additional information tag.");
					if(resultJson != null && resultJson.has("menutaskinfoid")) {
						try {
							nextPage = "?menutaskid=" + Long.toString(resultJson.getLong("menutaskinfoid"));
						}catch(JSONException e) {
							logger.error(loginDataDto.logInfo(), e);
						}
					}
				}else {
					message = lang.__("Failed to add menu.") + "：" + errorMessage;
				}
			}
		}

		try {
			setupModel(model);
			json.put("message", message);
			json.put("nextpage", nextPage);

			final HttpHeaders httpHeaders = new HttpHeaders();
			httpHeaders.setContentType(MediaType.APPLICATION_JSON_UTF8);
			return new ResponseEntity<String>(json.toString(), httpHeaders, HttpStatus.OK);
		} catch (Exception e) {
			logger.error(loginDataDto.logInfo(), e);

			return null;
		}
	}

	/**
	 * テンプレートから追加したメニューを削除する
	 * @return null(フォワードしない)
	 * @throws ParseException
	 */
	@org.springframework.web.bind.annotation.RequestMapping(value={"/menuwizard/deletemenu"})
	@TransactionAttribute(TransactionAttributeType.NEVER)
	public ResponseEntity<String>  deletemenu(Map<String,Object>model, HttpServletResponse res) throws ParseException {

		String message;
    	JSONObject json = new JSONObject();
		response.setContentType("application/json");
		response.setCharacterEncoding("UTF-8");
    	MapmasterInfo pmasterInfo = mapmasterInfoService.findByLocalgovInfoId(loginDataDto.getLocalgovinfoid());

		String targetMenutaskInfoId = (String)request.getParameter("targetmenutaskinfoid");
		String returnMessage = "";
		String errorMessage = "";

		if(StringUtils.isEmpty(targetMenutaskInfoId) || ! NumberUtils.isNumber(targetMenutaskInfoId)) {
			message = lang.__("Specified menu task info is invalid.");
		}else {
			try {
		        userTransaction.begin();
				Long menutaskInfoId = Long.parseLong(targetMenutaskInfoId);
				returnMessage = menuwizardService.deleteTemplateMenu(
						loginDataDto.getLocalgovinfoid(),
						pmasterInfo.id,
						pmasterInfo.mapid,
						loginDataDto.getTrackmapinfoid(),
						loginDataDto.getTrackdataid(),
						loginDataDto.getGroupInfo().ecomuser,
						addmenuname,
						menutaskInfoId);
				if(! StringUtils.isEmpty(returnMessage)) {
					switch (returnMessage) {
					case Constants.MENUWIZARDSERVICE_EM_NO_TEMPLATECHILD:
						errorMessage = lang.__("Specified menu task info can not delete by this operation.");
						break;
					default:
						errorMessage = returnMessage;
						break;
					}
				}
			}catch(Exception e) {
				try {
					userTransaction.setRollbackOnly();
				}catch (Exception e1){
					logger.error(loginDataDto.logInfo(), e1);
				}
				errorMessage = e.getMessage();
			}finally {
				try {
					if(userTransaction.getStatus() == Status.STATUS_ACTIVE) {
						userTransaction.commit();
					}else {
						userTransaction.rollback();
					}
				}catch(Exception e){
					logger.error(loginDataDto.logInfo(), e);
				}
			}

			if(StringUtils.isEmpty(errorMessage)) {
				message = lang.__("Menu deleted from additional information tag.");
			}else {
				message = lang.__("Failed to delete menu.") + "：" + errorMessage;
			}
		}

		try {
			setupModel(model);
			json.put("message", message);

			final HttpHeaders httpHeaders = new HttpHeaders();
			httpHeaders.setContentType(MediaType.APPLICATION_JSON_UTF8);
			return new ResponseEntity<String>(json.toString(), httpHeaders, HttpStatus.OK);
		} catch (Exception e) {
			logger.error(loginDataDto.logInfo(), e);

			return null;
		}
	}
}
