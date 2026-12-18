package jp.ecom_plat.saigaitask.action.admin;

import static jp.ecom_plat.saigaitask.util.Constants.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.annotation.Resource;

import org.apache.commons.lang3.StringUtils;
import org.seasar.extension.jdbc.name.PropertyName;
import org.seasar.framework.beans.util.BeanMap;
import org.seasar.framework.beans.util.Beans;
import org.seasar.framework.exception.SQLRuntimeException;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import jp.ecom_plat.map.db.LayerInfo;
import jp.ecom_plat.map.db.MapDB;
import jp.ecom_plat.saigaitask.action.ServiceException;
import jp.ecom_plat.saigaitask.entity.Names;
import jp.ecom_plat.saigaitask.entity.db.GeojsonimportInfo;
import jp.ecom_plat.saigaitask.form.db.GeojsonimportInfoForm;
import jp.ecom_plat.saigaitask.service.CkanPollingService;
import jp.ecom_plat.saigaitask.service.GeojsonImportService;
import jp.ecom_plat.saigaitask.service.GeojsonImportService.GeojsonImportException;
import jp.ecom_plat.saigaitask.service.SoboImportService;
import jp.ecom_plat.saigaitask.service.SoboPollingService;
import jp.ecom_plat.saigaitask.service.TableService;
import jp.ecom_plat.saigaitask.service.db.GeojsonimportInfoService;
import jp.ecom_plat.saigaitask.service.db.MapmasterInfoService;
import jp.ecom_plat.saigaitask.util.Config;
import jp.ecom_plat.saigaitask.util.EnvUtil;
import jp.ecom_plat.saigaitask.util.JqGridUtil;
import jp.ecom_plat.saigaitask.util.StringUtil;
import jp.ecom_plat.saigaitask.util.RequestParamUtil;
import org.json.JSONObject;

@jp.ecom_plat.saigaitask.action.RequestScopeController
@RequestMapping("/admin/geojsonimportInfo")
public class GeojsonimportInfoAction extends AbstractAdminAction<GeojsonimportInfo> {

	/** サービスクラス */
	@Resource
	protected GeojsonimportInfoService geojsonimportInfoService;
	@Resource
	protected GeojsonImportService geojsonImortService;
	@Resource
	protected CkanPollingService ckanPollingServece;
	@Resource
	protected MapmasterInfoService mapmasterInfoService;
	@Resource
	protected SoboImportService soboImportService;
	@Resource
	protected SoboPollingService soboPollingService;

	/**
	 * 一覧ページ表示
	 * @return 遷移ページ
	 */
	@RequestMapping(value={"","/index"})
	public String index() {
		return "/admin/geojsonimportInfo/index";
	}

	/**
	 * 一覧情報を取得してJSON形式で返却（Ajax）
	 * @return null
	 * @throws ServiceException
	 */
	@RequestMapping(value="/jqgridindex")
	@ResponseBody
	public String jqgridindex() throws ServiceException {
		try{
			//検索条件マップ
			BeanMap conditions = new BeanMap();

			//参照できるデータをログインした自治体(ID)で絞り込む
			Long localgovinfoid = loginDataDto.getLocalgovinfoid();
			if(localgovinfoid != ADMIN_LOCALGOVINFOID){
				//管理者(localgovinfoid == 0)は全件参照可能
				conditions.put(Names.geojsonimportInfo().localgovinfoid().toString(), localgovinfoid);
			}

			//検索フォーム関連パラメータ取得
			boolean isSearch = Boolean.valueOf((String) request.getParameter(JQG_DO_SEARCH)); //検索実行時か否か
			String searchField = (String) request.getParameter(JQG_SEARCH_FIELD); //検索対象
			String searchOper = (String) request.getParameter(JQG_SEARCH_OPER);   //比較演算子
			String searchString =  (String) request.getParameter(JQG_SEARCH_STRING);   //検索文字列
			if(isSearch && StringUtils.isNotEmpty(searchField) && StringUtils.isNotEmpty(searchOper) && StringUtils.isNotEmpty(searchString)){
				//検索条件をセット
				conditions.put(JqGridUtil.getCoditionStr(searchField, searchOper), searchString);
			}

			//ページャー関連パラメータ取得
			int page = Integer.parseInt((String)request.getParameter(JQG_PAGER_PAGE));  //現在ページ番号
			int rows =  Integer.parseInt((String)request.getParameter(JQG_PAGER_ROWS)); //1ページの件数
			String sidx = (String) request.getParameter(JQG_PAGER_SIDX);    //ソート項目名
			String sord = (String) request.getParameter(JQG_PAGER_SORD);    //ソート順（昇順 or 降順）

			//postDataパラメータ取得
			//loadonce
			boolean loadonce = Boolean.valueOf((String)request.getParameter(JQG_LOADONCE));
			boolean editing = Boolean.valueOf((String)request.getParameter("editing"));

			//取得件数の判定
			//loadonce=true：グリッドデータを1回ロードし、その後はある程度クライアント側だけで済ませるため、データは全件取得。
			//loadonce=false：グリッドデータは必要な時に必要（1ページ）な分だけ取得するため、データは1ページ分取得。
			int limit = rows;
			if(loadonce){
				limit = NON_LIMIT;
				if (!editing) {
					page = JQG_FIRST_PAGE;
				}
			}

			// 一覧件数取得
			int count = geojsonimportInfoService.getCount(conditions);

			// 一覧内容取得
			List<GeojsonimportInfo> list = new ArrayList<GeojsonimportInfo>();
			if(count > 0){
				list = geojsonimportInfoService.findByCondition(conditions, sidx, sord, limit, (page-1)*limit);
			}

			//ユーザーデータ取得
			Map<String, Object> userdata = new HashMap<String, Object>();


			//ページャー関連パラメータ再計算
			int totalPages = 0;
			if( count >0 ) {
				totalPages = (int)Math.ceil((double)count/rows);
			}
			if (page > totalPages){
				page = totalPages;
			}

			//返却値セット
			JSONObject json = new JSONObject();
			json.put(JQG_PAGER_PAGE, page); //現在ページ番号
			json.put(JQG_PAGER_RECORDS, count); //総結果件数
			json.put(JQG_PAGER_TOTAL, totalPages);  //総ページ数
			json.put(JQG_USERDATA, userdata); //ユーザーデータ
			json.put(JQG_PAGER_ROWS, StringUtil.jsonArrayForCyclicalReferences(list));   //結果一覧

			//レスポンスへ出力
			responseService.responseJson(json);

		}catch(Exception e){
			e.printStackTrace();
			logger.error("localgovermentid : "+loginDataDto.getLocalgovinfoid()+", groupid : "+loginDataDto.getGroupid());
			logger.error("", e);
			if(EnvUtil.isProductEnv()){
				throw new ServiceException(lang.__("Failed initial display processing. Contact to system administrator."), e);
			}else{
				//本番環境でなければエラー詳細内容も合わせて返却。
				throw new ServiceException(e);
			}
		}

		return null;
	}

	/**
	 * Jqgrid新規登録、編集、削除実行（Ajax）
	 * @return null
	 * @throws ServiceException
	 */
	@RequestMapping(value="/jqgridedit", method=org.springframework.web.bind.annotation.RequestMethod.POST)
	@ResponseBody
	public String jqgridedit(@ModelAttribute GeojsonimportInfoForm geojsonimportInfoForm) throws ServiceException {

		try{
			//操作種別取得
			String oper = (String)request.getParameter(JQG_OPER);
			if(StringUtils.isEmpty(oper)){
				throw new IllegalStateException(lang.__("There is no operation type."));
			}

			//操作種別に応じたアクションを実行
			GeojsonimportInfo entity;
			//登録
			if(JQG_OPER_ADD.equals(oper)) {
				entity = Beans.createAndCopy(GeojsonimportInfo.class, geojsonimportInfoForm).dateConverter(DATE_FORMAT_PATTERN).execute();
				//登録実行
				geojsonimportInfoService.insert(entity);
				//バックグラウンド処理に反映
				geojsonImortService.reschedule(entity);
				ckanPollingServece.reschedule(entity);
				//採番したキー値を返却
				JSONObject json = new JSONObject();
				json.put(JQG_NEW_ENTITY, StringUtil.jsonObjectForCyclicalReferences(entity));
				responseService.responseJson(json);
			//編集
			}else if(JQG_OPER_EDIT.equals(oper)) {
				//編集前データのシリアライズ文字列を取得
				String serializedPreEditData = (String)request.getParameter(JQG_SERIALIZED_PRE_EDIT_DATA);
				if(StringUtils.isEmpty(serializedPreEditData)){
					throw new IllegalStateException(lang.__("There is no serialization string of pre-edit data."));
				}else{
					//現時点の編集対象データを取得
					GeojsonimportInfo geojsonimportInfo = geojsonimportInfoService.findById(Long.decode(geojsonimportInfoForm.id));

					//結果返却用JSON
					JSONObject json = new JSONObject();
					if(geojsonimportInfo != null){
						//編集対象が存在する場合、実行。
						//現時点の編集対象データが他者により変更されているかを判定
						if(JqGridUtil.existsNoChangeByOther(serializedPreEditData, GeojsonimportInfo.class, geojsonimportInfo)){
							//変更されていない場合、更新
							entity = Beans.createAndCopy(GeojsonimportInfo.class, geojsonimportInfoForm).dateConverter(DATE_FORMAT_PATTERN).execute();
							// PropertyName<?>[] updateExcludesAry = { new PropertyName<String>("lastmodified"), new PropertyName<String>("informationdate"), new PropertyName<String>("trackdataid") };
							PropertyName<?>[] updateExcludesAry = {
									Names.geojsonimportInfo().lastmodified(),
									Names.geojsonimportInfo().informationdate(),
									Names.geojsonimportInfo().trackdataid(),
									Names.geojsonimportInfo().format(),
									Names.geojsonimportInfo().resourcename(),
									Names.geojsonimportInfo().pointlayerid(),
									Names.geojsonimportInfo().linestringlayerid(),
									Names.geojsonimportInfo().polygonlayerid(),
									Names.geojsonimportInfo().multipointlayerid(),
									Names.geojsonimportInfo().multilinestringlayerid(),
									Names.geojsonimportInfo().multipolygonlayerid(),
									Names.geojsonimportInfo().grouplayerid(),
									Names.geojsonimportInfo().foldername(),
									Names.geojsonimportInfo().mapid(),
									Names.geojsonimportInfo().geojsonimportinfoid(),
									Names.geojsonimportInfo().ttid(),
									Names.geojsonimportInfo().menuinfoid(),
									Names.geojsonimportInfo().trackdataid()
							};
							List<PropertyName<?>> updateExcludesList = new ArrayList<PropertyName<?>>();
							//更新実行
							geojsonimportInfoService.update(entity, updateExcludesAry);
							//バックグラウンド処理に反映
							geojsonImortService.reschedule(entity);
							ckanPollingServece.reschedule(entity);
							json.put(JQG_EDIT_ENTITY, StringUtil.jsonObjectForCyclicalReferences(entity));
							responseService.responseJson(json);
						}else{
							//変更されている場合、更新せずにリフレッシュをユーザーに促すメッセージを返却。
							json.put(JQG_MESSAGE, lang.__("It may have been changed by another user.\n You need modify the data on edit form."));
							responseService.responseJson(json);
						}
					}else{
						//編集対象が存在しない場合、他者により削除された可能性があるため更新は実行実行せず、
						//リフレッシュをユーザーに促すメッセージを返却。
						json.put(JQG_MESSAGE, lang.__("It may have been deleted by another user."));
						responseService.responseJson(json);
					}
				}
			//削除
			}else if(JQG_OPER_DEL.equals(oper)) {
				//削除対象データの有無を取得
				//検索条件マップ
				BeanMap conditions = new BeanMap();
				conditions.put("id", Integer.parseInt(geojsonimportInfoForm.id));
				int count = geojsonimportInfoService.getCount(conditions);
				if(count==1){
					//削除対象が存在する場合、削除実行。
					entity = geojsonimportInfoService.findById(Long.decode(geojsonimportInfoForm.id));
					//削除実行
					try{
						geojsonimportInfoService.delete(entity);
						//バックグラウンド処理に反映
						entity.setValid(false);
						geojsonImortService.delete(entity);
						ckanPollingServece.delete(entity);
					}catch(SQLRuntimeException se){
						//子レコードが存在する場合、外部キーエラーを検知し、メッセージを返却。
						if(TableService.isForeignKeyViolation(se)){
							JSONObject json = new JSONObject();
							json.put(JQG_MESSAGE, lang.__("You can't delete the data because of its child data."));
							responseService.responseJson(json);
							// Spring では、SQLRuntimeException をそのまま投げることでロールバックさせる必要がある。
							throw se;
						}else{
							throw se;
						}
					}
				}else{
					//削除対象が存在しない場合、他者により削除された可能性があるため削除は実行実行せず、
					//リフレッシュをユーザーに促すメッセージを返却。
					JSONObject json = new JSONObject();
					json.put(JQG_MESSAGE, lang.__("It may have been deleted by another user."));
					responseService.responseJson(json);
				}
			}else{
				throw new IllegalStateException(lang.__("Not proper operation type."));
			}
		}catch(Exception e){
			e.printStackTrace();
			logger.error("localgovermentid : "+loginDataDto.getLocalgovinfoid()+", groupid : "+loginDataDto.getGroupid());
			logger.error("", e);
			if(EnvUtil.isProductEnv()){
				throw new ServiceException(lang.__("Failed to update. Contact to system administrator."), e);
			}else{
				//本番環境でなければエラー詳細内容も合わせて返却。
				throw new ServiceException(e);
			}
		}

		return null;
	}

	/**
	 * Jqgrid selectボックスタグの構成要素を生成（Ajax）
	 * @return null
	 * @throws ServiceException
	 */
	@RequestMapping(value="/createSelectTag/{selectTagColumn}/{tableName}/{codeColumn}/{decodeColumn}")
	@ResponseBody
	public String createSelectTag(
				@PathVariable String selectTagColumn,
				@PathVariable String tableName,
				@PathVariable String codeColumn,
				@PathVariable String decodeColumn) throws ServiceException {
		try{
			//パラメータ取得
//			String selectTagColumn = (String) request.getParameter(JQG_SELECT_TAG_COLUMN); //selectタグとするグリッドカラム名
//			String tableName = (String) request.getParameter(JQG_TABLE_NAME); //デコード値を保持しているテーブル名
//			String codeColumn = (String) request.getParameter(JQG_CODE_COLUMN); //デコード値を保持しているテーブルのコードカラム
//			String decodeColumn = (String) request.getParameter(JQG_DECODE_COLUMN); //デコード値を保持しているテーブルのデコードカラム

			//返却値
			JSONObject json = new JSONObject();

			if(StringUtils.isEmpty(selectTagColumn)
					|| StringUtils.isEmpty(tableName)
					|| StringUtils.isEmpty(codeColumn)
					|| StringUtils.isEmpty(decodeColumn)){
				throw new IllegalStateException(lang.__("Pull-down creation parameters is invalid."));
			}else{
				//デコード値を保持しているテーブルのデータを取得し、コードをデコードしたselectボックスタグの構成要素を生成。
				String dbServiceName = DB_SERVICE_PKG+"."+StringUtil.snakeToCamelCapitalize(tableName)+DB_SERVICE_SUFFIX;
				String dbServiceMethodName = "findByCondition";
				Class<?>[] methodArgType = {Map.class, String.class, String.class, Integer.class, Integer.class};
				//検索条件追加。
				BeanMap conditions = new BeanMap();
				long localgovinfoid = loginDataDto.getLocalgovinfoid();
				if("localgov_info".equals(tableName)){
					//作成するテーブルが地方自治体情報の場合、管理者以外であればログインした自治体で絞り込む。
					if(localgovinfoid != ADMIN_LOCALGOVINFOID){
						//管理者(localgovinfoid == 0)は全件参照可能
						conditions.put(Names.localgovInfo().id().toString(), localgovinfoid);
					}
				}else{
					//作成する対象テーブルに自治体idカラムが存在する場合、管理者以外はログイン時の自治体idで絞り込む。
					if(localgovinfoid != ADMIN_LOCALGOVINFOID){
						String entityName = ENTITY_PKG+"."+StringUtil.snakeToCamelCapitalize(tableName);
						if(JqGridUtil.hasEntityProperty(entityName, "localgovinfoid")){
							conditions.put("localgovinfoid", localgovinfoid);
						}
					}
				}
				Object[] methodArg = {conditions, codeColumn, ASC, NON_LIMIT, NON_SELECT_OFFSET};
				Object result;
				if("tablemaster_info".equals(tableName)){
					Class<?>[] methodArgTypet = {Long.class};
					Object[] methodArgt = {localgovinfoid};
					result = executeDbServiceMethod(dbServiceName, "findByLocalgovinfoid", methodArgTypet, methodArgt);
				}else{
					result = executeDbServiceMethod(dbServiceName, dbServiceMethodName, methodArgType, methodArg);
				}
				List<?> parentList = (ArrayList<?>)result;

				//返却値セット
				if("localgov_info".equals(tableName)){
					json.put(JQG_SELECT_TAG, StringUtil.jsonArray(JqGridUtil.createSelectTagList(parentList, codeColumn, Names.localgovInfo().pref().toString(), Names.localgovInfo().city().toString())));   //結果一覧
				}else{
					json.put(JQG_SELECT_TAG, StringUtil.jsonArray(JqGridUtil.createSelectTagList(parentList, codeColumn, decodeColumn)));   //結果一覧
				}
			}

			//レスポンスへ出力
			responseService.responseJson(json);

		}catch(Exception e){
			e.printStackTrace();
			logger.error("localgovermentid : "+loginDataDto.getLocalgovinfoid()+", groupid : "+loginDataDto.getGroupid());
			logger.error("", e);
			if(EnvUtil.isProductEnv()){
				throw new ServiceException(lang.__("Failed to create pull down. Contact to system administrator."), e);
			}else{
				//本番環境でなければエラー詳細内容も合わせて返却。
				throw new ServiceException(e);
			}
		}

		return null;
	}

	/**
	 * ftpuser と ftppassword を設定する
	 * @return null
	 * @throws ServiceException
	 */
	@RequestMapping(value="/setFtpUserPassword", method=org.springframework.web.bind.annotation.RequestMethod.POST)
	@ResponseBody
	public String setFtpUserPassword() {
		String resourceid = (String)request.getParameter("resourceid");
		String ftpuser = (String)request.getParameter("ftpuser");
		String ftppassword = (String)request.getParameter("ftppassword");
		try{
			geojsonimportInfoService.updateUrlInformationdate(resourceid, ftpuser, ftppassword);
		} catch(Exception e) {
			e.printStackTrace();
			logger.error("localgovermentid : "+loginDataDto.getLocalgovinfoid()+", groupid : "+loginDataDto.getGroupid());
			logger.error("", e);
			if (EnvUtil.isProductEnv()) {
				throw new ServiceException(lang.__("Failed to update. Contact to system administrator."), e);
			} else {
				throw new ServiceException(e);
			}
		}

		return null;
	}
	
	/**
	 * CKAN 検索画面より呼ばれ、初回の取込みとスケジューラの登録を行う（SIP4D_ZIP の場合）
	 * 
	 * @return
	 */
	@RequestMapping(value="/startImport", method=org.springframework.web.bind.annotation.RequestMethod.POST)
	@ResponseBody
	public String startImport() {
		String resourceid = (String)request.getParameter("resourceid");
		String ftpuser = (String)request.getParameter("ftpuser");
		String ftppassword = (String)request.getParameter("ftppassword");
		String menuinfoid = (String)request.getParameter("menuinfoid");
		String format = (String)request.getParameter("format");
		String layerid = (String)request.getParameter("layerid");
		Float opacity = RequestParamUtil.getFloat(request, "layeropacity", 0f, 1f);
		//String soboatomfeedinfoidStr = request.getParameter("soboatomfeedinfoid");
		//Long soboatomfeedinfoid = soboatomfeedinfoidStr == null ? null : Long.valueOf(soboatomfeedinfoidStr);
		boolean raster = "SIP4D-IMAGE".equals(format.toUpperCase());
		boolean sip4dmap = "SIP4D-ZIP-MAP".equals(format.toUpperCase());
		boolean atom = "ATOM".equals(format.toUpperCase());
		int formatCode = atom ? GeojsonImportService.FORMAT_ATOMFEED : GeojsonImportService.FORMAT_SIP4DZIP;

		// geojsonimport_info テーブルにレコード追加
		BeanMap conditions = new BeanMap();
		Long localgovinfoid = loginDataDto.getLocalgovinfoid();
		conditions.put(Names.geojsonimportInfo().localgovinfoid().toString(), localgovinfoid);
		conditions.put(Names.geojsonimportInfo().resourceid().toString(),  resourceid);
		conditions.put(Names.geojsonimportInfo().format().toString(), String.valueOf(formatCode));
		List<GeojsonimportInfo> geojsonimportInfoList = geojsonimportInfoService.findByCondition(conditions);
		GeojsonimportInfo geojsonimportInfo;

		// 対象のリソースに対して、すでにバックグラウンド処理が登録されている場合
		if (geojsonimportInfoList.size() > 0) {
			try {
				geojsonimportInfo = geojsonimportInfoList.get(0);
	
				if (raster) {
					ckanPollingServece.execOnce(geojsonimportInfo);
					geojsonImortService.execOnce(geojsonimportInfo, Integer.valueOf(menuinfoid));
				}

				else if (atom) {
					 soboImportService.reschedule(geojsonimportInfo, Long.valueOf(menuinfoid), opacity);
				}

				else {
					geojsonImortService.addLayerToMenu(geojsonimportInfo.id, Long.valueOf(menuinfoid), opacity, false);
				}

			} catch (Exception e) {
			}
		}

		// 初回取得とバックグラウンド処理の開始
		else {
			geojsonimportInfo = new GeojsonimportInfo();
			geojsonimportInfo.setLocalgovinfoid(localgovinfoid);
			geojsonimportInfo.setResourceid(resourceid);
			geojsonimportInfo.setFormat(formatCode);
			geojsonimportInfo.setFlag(1);
			geojsonimportInfo.setValid(true);
			geojsonimportInfo.setInterval(Integer.parseInt(Config.getString("SIP4D_ZIP_IMPORT_INTERVAL")));
			geojsonimportInfo.setPollinginterval(Integer.parseInt(Config.getString("SIP4D_ZIP_POLLING_INTERVAL")));
			geojsonimportInfo.setFtpuser(ftpuser);
			geojsonimportInfo.setFtppassword(ftppassword);
			//geojsonimportInfo.setSoboatomfeedinfoid(soboatomfeedinfoid);

			try {
				// 既存のレイヤへのインポート
				if (StringUtils.isNotEmpty(layerid)) {
					LayerInfo layerInfo = MapDB.getMapDB().getLayerInfo(layerid);
					if (layerInfo == null) {
						throw new GeojsonImportService.GeojsonImportException(lang.__("the layer not exists"));
					}
					Long mapid = mapmasterInfoService.findByLocalgovinfoid(localgovinfoid, false).get(0).getMapid();
					geojsonimportInfo.setLayerId(layerInfo.getGeometryType(), layerid);
					geojsonimportInfo.setMapid(mapid);
				}
				geojsonimportInfoService.insert(geojsonimportInfo);

				// ラスター版 SIP4D の場合、CKAN 検索とインポート処理を１回だけ行う
				if (raster) {
					//try {
						ckanPollingServece.execOnce(geojsonimportInfo);
						geojsonImortService.execOnce(geojsonimportInfo, Integer.valueOf(menuinfoid));
					//} finally {
					//	geojsonimportInfoService.delete(geojsonimportInfo);
					//}
				}

				// Atomフィードポーリング処理／SOBO インポート初回実行＋バックグラウンド処理開始
				 else if (atom) {
					 soboPollingService.run(geojsonimportInfo);
					 soboImportService.reschedule(geojsonimportInfo, Long.valueOf(menuinfoid), opacity);
				 }

				// CKAN ポーリング処理／GoJSON インポート初回実行＋バックグラウンド処理開始
				else {
					ckanPollingServece.reschedule(geojsonimportInfo, true);
					geojsonImortService.reschedule(geojsonimportInfo, true, sip4dmap, false);
					geojsonImortService.addLayerToMenu(geojsonimportInfo.id, Long.valueOf(menuinfoid), opacity, false);
				}
	
				JSONObject result = new JSONObject();
				result.put("success", true);
				result.put("geojsonimportinfoid", geojsonimportInfo.id);
				return result.toString();

			} catch (Exception e) {
				geojsonimportInfoService.delete(geojsonimportInfo);
				JSONObject result = new JSONObject();
				result.put("success", false);
				if (e instanceof GeojsonImportException) {
					result.put("error", e.getMessage());
					result.put("loginError", ((GeojsonImportException)e).isLoginError());
				}
				else {
					result.put("error", e.toString());
				}
				return result.toString();
			}
		}
		
		return "{\"success\":true}";
	}

	/**
	 * FTP のユーザ・パスワードを設定ファイルより取得する
	 * @return null
	 * @throws ServiceException
	 */
	@RequestMapping(value="/getFtpUserPassword", method=org.springframework.web.bind.annotation.RequestMethod.POST)
	@ResponseBody
	public String getFtpUserPassword() {
		String url = (String)request.getParameter("url");
		String[] userPass = geojsonImortService.getFtpUserPassword(loginDataDto.getLocalgovinfoid(), url, "GEOJSON_IMPORT_FTPUSERPASSWORD");
		JSONObject result = new JSONObject();
        if (userPass != null) {
			result.put("user", userPass[0]);
			result.put("password", userPass[1]);
        }
		return result.toString();
	}

	/**
	 * レイヤが geojsonimport_info に登録されているか調べる
	 * @return
	 */
	@RequestMapping(value="/layerRegistered")
	@ResponseBody
	public String layerRegistered() {
		String layerId = request.getParameter("layerid");
		return geojsonImortService.layerRegistered(layerId, loginDataDto.getLocalgovinfoid());
	}
}
