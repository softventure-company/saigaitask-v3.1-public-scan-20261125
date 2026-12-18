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
import jp.ecom_plat.saigaitask.entity.db.Sip4dinfotypeInfo;
import jp.ecom_plat.saigaitask.entity.db.Sip4dinfotypemicroInfo;
import jp.ecom_plat.saigaitask.entity.db.TablemasterInfo;
import jp.ecom_plat.saigaitask.form.db.Sip4dinfotypeInfoForm;
import jp.ecom_plat.saigaitask.service.Sip4dMicroExportService;
import jp.ecom_plat.saigaitask.service.TableService;
import jp.ecom_plat.saigaitask.service.db.Sip4dinfotypemicroInfoService;
import jp.ecom_plat.saigaitask.service.db.Sip4duploadInfoService;
import jp.ecom_plat.saigaitask.service.db.TablemasterInfoService;
import jp.ecom_plat.saigaitask.util.Config;
import jp.ecom_plat.saigaitask.util.EnvUtil;
import jp.ecom_plat.saigaitask.util.JqGridUtil;
import jp.ecom_plat.saigaitask.util.StringUtil;
import org.json.JSONObject;

@jp.ecom_plat.saigaitask.action.RequestScopeController
@RequestMapping("/admin/sip4dinfotypemicroInfo")
public class Sip4dinfotypemicroInfoAction extends AbstractAdminAction<Sip4dinfotypeInfo> {

	/** サービスクラス */
	@Resource
	protected Sip4dinfotypemicroInfoService sip4dinfotypemicroInfoService;
	@Resource
	protected Sip4duploadInfoService sip4duploadService;
	@Resource
	protected Sip4dMicroExportService sip4dMicroExportService;
	@Resource
	protected TablemasterInfoService tablemasterInfoService;

	/**
	 * 一覧ページ表示
	 * @return 遷移ページ
	 */
	@RequestMapping(value={"","/index"})
	public String index() {
		return "/admin/sip4dinfotypemicroInfo/index";
	}

	/**
	 * 一覧情報を取得してJSON形式で返却（Ajax）
	 * @return null
	 * @throws ServiceException
	 */
	@RequestMapping(value="/jqgridindex/{parentgrid_refkey}/{parentId}")
	@ResponseBody
	public String jqgridindex(
			@PathVariable("parentgrid_refkey") String parentgridRefkey,
			@PathVariable String parentId) throws ServiceException {
		try{
			//検索条件マップ
			BeanMap conditions = new BeanMap();

			//親のIDの取得
			if(StringUtils.isNotEmpty(parentId)){
				//検索条件をセット
				conditions.put(parentgridRefkey, parentId);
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
			int count = sip4dinfotypemicroInfoService.getCount(conditions);

			// 一覧内容取得
			List<Sip4dinfotypemicroInfo> list = new ArrayList<Sip4dinfotypemicroInfo>();
			if(count > 0){
				list = sip4dinfotypemicroInfoService.findByCondition(conditions, sidx, sord, limit, (page-1)*limit);
			}

			//ユーザーデータ取得
			Map<String, Object> userdata = new HashMap<String, Object>();
			userdata.put("authorname", Config.getString("SIP4D_UPLOAD_AUTHORNAME"));
			userdata.put("authoremail", Config.getString("SIP4D_UPLOAD_AUTHOREMAIL"));

			//ページャー関連パラメータ再計算
			int totalPages = 0;
			if( count >0 ) {
				totalPages = (int)Math.ceil((double)count/rows);
			}
			if (page > totalPages){
				page = totalPages;
			}

			//返却値セット
			// columnsjson で問題が発生のため  org.json.JSONObject に変更
			org.json.JSONObject json = new org.json.JSONObject();
			json.put(JQG_PAGER_PAGE, page); //現在ページ番号
			json.put(JQG_PAGER_RECORDS, count); //総結果件数
			json.put(JQG_PAGER_TOTAL, totalPages);  //総ページ数
			json.put(JQG_USERDATA, userdata); //ユーザーデータ
			//String rowsJson = jsonForCyclicalReferences(list);   //結果一覧
			json.put(JQG_PAGER_ROWS, StringUtil.jsonArrayForCyclicalReferences(list));

			//レスポンスへ出力
			response.setContentType("application/json");
			response.setCharacterEncoding("UTF-8");
			return json.toString();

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

	}

	/**
	 * Jqgrid新規登録、編集、削除実行（Ajax）
	 * @return null
	 * @throws ServiceException
	 */
	@RequestMapping(value="/jqgridedit", method=org.springframework.web.bind.annotation.RequestMethod.POST)
	@ResponseBody
	public String jqgridedit(@ModelAttribute Sip4dinfotypeInfoForm sip4dinfotypemicroInfoForm) throws ServiceException {
		MapDB mapDB = MapDB.getMapDB();

		try{
			//操作種別取得
			String oper = (String)request.getParameter(JQG_OPER);
			if(StringUtils.isEmpty(oper)){
				throw new IllegalStateException(lang.__("There is no operation type."));
			}

			//操作種別に応じたアクションを実行
			Sip4dinfotypemicroInfo entity;
			//登録
			if(JQG_OPER_ADD.equals(oper)) {
				entity = Beans.createAndCopy(Sip4dinfotypemicroInfo.class, sip4dinfotypemicroInfoForm).dateConverter(DATE_FORMAT_PATTERN).execute();
				if (!validate(entity))
					return null;
				//登録実行
				sip4dinfotypemicroInfoService.insert(entity);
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
					Sip4dinfotypemicroInfo sip4dinfotypemicroInfo = sip4dinfotypemicroInfoService.findById(Long.decode(sip4dinfotypemicroInfoForm.id));

					//結果返却用JSON
					JSONObject json = new JSONObject();
					if(sip4dinfotypemicroInfo != null){
						//編集対象が存在する場合、実行。
						//現時点の編集対象データが他者により変更されているかを判定
						if(JqGridUtil.existsNoChangeByOther(serializedPreEditData, Sip4dinfotypeInfo.class, sip4dinfotypemicroInfo)){
							//変更されていない場合、更新
							entity = Beans.createAndCopy(Sip4dinfotypemicroInfo.class, sip4dinfotypemicroInfoForm).dateConverter(DATE_FORMAT_PATTERN).execute();
							if (!validate(entity))
								return null;
							PropertyName<?>[] updateExcludesAry = {
									Names.sip4dinfotypemicroInfo().informationdate()
							};
							List<PropertyName<?>> updateExcludesList = new ArrayList<PropertyName<?>>();
							//更新実行
							sip4dinfotypemicroInfoService.update(entity, updateExcludesAry);
							json.put(JQG_EDIT_ENTITY, StringUtil.jsonObjectForCyclicalReferences(entity));
							responseService.responseJson(json);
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
				conditions.put("id", Integer.parseInt(sip4dinfotypemicroInfoForm.id));
				int count = sip4dinfotypemicroInfoService.getCount(conditions);
				if(count==1){
					//削除対象が存在する場合、削除実行。
					entity = sip4dinfotypemicroInfoService.findById(Long.decode(sip4dinfotypemicroInfoForm.id));
					//削除実行
					try{
						sip4dinfotypemicroInfoService.delete(entity);
					}catch(SQLRuntimeException se){
						//子レコードが存在する場合、外部キーエラーを検知し、メッセージを返却。
						if(TableService.isForeignKeyViolation(se)){
							JSONObject json = new JSONObject();
							json.put(JQG_MESSAGE, lang.__("You can't delete the data because of its child data."));
							responseService.responseJson(json);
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
	 * 登録/更新時のデータチェック
	 * @param entity
	 * @return
	 * @throws Exception 
	 */
	private boolean validate(Sip4dinfotypemicroInfo entity) throws Exception {
		MapDB mapDB = MapDB.getMapDB();
		TablemasterInfo tablemasterInfo = tablemasterInfoService.findById(entity.tablemasterinfoid);
		LayerInfo layerInfo = mapDB.getLayerInfo(tablemasterInfo.layerid);
		JSONObject json = new JSONObject();

		// レイヤ情報をチェック
		if (layerInfo == null)
			json.put(JQG_MESSAGE, lang.__("the layer not exists"));
		else if (layerInfo.timeSeriesType != LayerInfo.TimeSeriesType.HISTORY)
			json.put(JQG_MESSAGE, lang.__("Not a time-series layer."));
		else if (!layerInfo.uuidEnabled)
			json.put(JQG_MESSAGE, lang.__("Layer 'Use UUID' is not enabled."));
		else if (layerInfo.attrUpdatedType != LayerInfo.ATTRUPDATED_ENABLED)
			json.put(JQG_MESSAGE, lang.__("Layer 'Attribute update timestamp logging' is not enabled."));

		// 訓練レイヤ情報をチェック
		else if (StringUtils.isEmpty(tablemasterInfo.traininglayerid))
			;
		else if ((layerInfo = mapDB.getLayerInfo(tablemasterInfo.traininglayerid)) == null)
			json.put(JQG_MESSAGE, lang.__("the layer not exists"));
		else if (layerInfo.timeSeriesType != LayerInfo.TimeSeriesType.HISTORY)
			json.put(JQG_MESSAGE, lang.__("Drill layer is not a time-series layer."));
		else if (!layerInfo.uuidEnabled)
			json.put(JQG_MESSAGE, lang.__("Drill layer 'Use UUID' is not enabled."));
		else if (layerInfo.attrUpdatedType != LayerInfo.ATTRUPDATED_ENABLED)
			json.put(JQG_MESSAGE, lang.__("Drill layer 'Attribute update timestamp logging' is not enabled."));

		// エラーあり
		if (json.has(JQG_MESSAGE)) {
			responseService.responseJson(json);
			return false;
		}

		// 「地物属性更新時刻付加」を設定
		entity.addfeaturetimestamp = true;
		return true;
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
	 * 属性定義ファイルの自動生成
	 * @param tablemasterinfoid
	 * @return
	 */
	@RequestMapping(value="/generateColumns/{tablemasterinfoid}/{infotypecode}/{addUpdatedColumns}")
	@ResponseBody
	public String generateColumns(
			@PathVariable("tablemasterinfoid") String tablemasterinfoid,
			@PathVariable("infotypecode") String infotypecode,
			@PathVariable("addUpdatedColumns") Boolean addUpdatedColumns) {
		org.json.JSONObject result = new org.json.JSONObject();
		try {
			String columnsJson = null;
			String version = "1";	// 属性定義ファイルの version (SIP4D-ZIP versionではない。)
			if (addUpdatedColumns) {
				// 更新日時属性追加
				columnsJson = sip4dMicroExportService.generateColumnsAddUpdated(Long.valueOf(tablemasterinfoid), infotypecode, version);
			}
			else {
				columnsJson = sip4dMicroExportService.generateColumns(Long.valueOf(tablemasterinfoid), infotypecode, version);
			}

			if (columnsJson == null) {
				result.put("success", false);
				result.put("msg", lang.__("Cannot be created automatically"));
			}
			else {
				result.put("success", true);
				result.put("columnsJson", columnsJson);
			}
		} catch (Exception e) {
			e.printStackTrace();
			try {
				result.put("success", false);
				result.put("msg", e.toString());
			} catch (Exception e1) {
			}
		}
		response.setContentType("application/json");
		response.setCharacterEncoding("UTF-8");
		return result.toString();
	}

}
