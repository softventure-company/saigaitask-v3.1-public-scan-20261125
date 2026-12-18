/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
package jp.ecom_plat.saigaitask.action.admin;

import static jp.ecom_plat.saigaitask.util.Constants.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.annotation.Resource;

import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.seasar.extension.jdbc.JdbcManager;
import org.seasar.extension.jdbc.name.PropertyName;
import org.seasar.framework.beans.util.BeanMap;
import org.seasar.framework.beans.util.Beans;
import org.seasar.framework.exception.SQLRuntimeException;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import jp.ecom_plat.saigaitask.action.ServiceException;
import jp.ecom_plat.saigaitask.entity.Names;
import jp.ecom_plat.saigaitask.entity.db.MenutableInfo;
import jp.ecom_plat.saigaitask.entity.db.TablelistcolumnInfo;
import jp.ecom_plat.saigaitask.form.db.TablelistcolumnInfoForm;
import jp.ecom_plat.saigaitask.service.TableService;
import jp.ecom_plat.saigaitask.service.db.MenutableInfoService;
import jp.ecom_plat.saigaitask.service.db.TablelistcolumnInfoService;
import jp.ecom_plat.saigaitask.service.ecommap.EcommapDataGetService;
import jp.ecom_plat.saigaitask.util.DatabaseUtil;
import jp.ecom_plat.saigaitask.util.EnvUtil;
import jp.ecom_plat.saigaitask.util.JqGridUtil;
import jp.ecom_plat.saigaitask.util.JsonLibUtil;
import jp.ecom_plat.saigaitask.util.StringUtil;

import org.json.JSONObject;
import static jp.ecom_plat.saigaitask.entity.Names.tablelistcolumnInfo;
import static jp.ecom_plat.saigaitask.entity.Names.tablerowstyleInfo;
import jp.ecom_plat.saigaitask.service.db.TablerowstyleInfoService;
import jp.ecom_plat.saigaitask.entity.db.TablerowstyleInfo;
/**
 * テーブルリスト項目情報のアクションクラス
 */
@jp.ecom_plat.saigaitask.action.RequestScopeController
@RequestMapping("/admin/tablelistcolumnInfo")
public class TablelistcolumnInfoAction extends AbstractAdminAction<TablelistcolumnInfo> {
	protected TablelistcolumnInfoForm tablelistcolumnInfoForm;

	/** サービスクラス */
	@Resource
	protected TablelistcolumnInfoService tablelistcolumnInfoService;
	@Resource
	protected MenutableInfoService menutableInfoService;
	@Resource
	protected EcommapDataGetService ecommapDataGetService;
	@Resource
	protected TableService tableService;
	@Resource
	protected JdbcManager jdbcManager;
	@Resource
	protected TablerowstyleInfoService tablerowstyleInfoService;

	/**
	 * 一覧ページ表示
	 * @return 遷移ページ
	 */
	@RequestMapping(value={"","/index"})
	public String index() {
		return "/admin/tablelistcolumnInfo/index";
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
//			String parentgridRefkey = (String)request.getParameter("parentgrid_refkey");
//			String parentId = (String)request.getParameter("parentId");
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
			int count = tablelistcolumnInfoService.getCount(conditions);

			// 一覧内容取得
			List<TablelistcolumnInfo> list = new ArrayList<TablelistcolumnInfo>();
			if(count > 0){
				list = tablelistcolumnInfoService.findByCondition(conditions, sidx, sord, limit, (page-1)*limit);
			}

			//ユーザーデータ取得
			Map<String, Object> userdata = new HashMap<String, Object>();

			//表示順取得
			int maxDisporder = 0;
			BeanMap maxDisporderConditions = new BeanMap();
			//親IDが存在する場合、親IDに紐付くデータの内、最大の表示順を取得する。
			maxDisporderConditions.put(parentgridRefkey, Integer.parseInt(parentId));
			maxDisporder = tablelistcolumnInfoService.getLargestDisporder(maxDisporderConditions);
			userdata.put("maxDisporder", maxDisporder);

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
	public String jqgridedit(@ModelAttribute TablelistcolumnInfoForm tablelistcolumnInfoForm) throws ServiceException {

		try{
			//操作種別取得
			String oper = (String)request.getParameter(JQG_OPER);
			if(StringUtils.isEmpty(oper)){
				throw new IllegalStateException(lang.__("There is no operation type."));
			}

			//操作種別に応じたアクションを実行
			TablelistcolumnInfo entity;
			//登録
			if(JQG_OPER_ADD.equals(oper)) {
				entity = Beans.createAndCopy(TablelistcolumnInfo.class, tablelistcolumnInfoForm).dateConverter(DATE_FORMAT_PATTERN).execute();
				//登録実行
				tablelistcolumnInfoService.insert(entity);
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
					TablelistcolumnInfo tablelistcolumnInfo = tablelistcolumnInfoService.findById(Long.decode(tablelistcolumnInfoForm.id));

					//結果返却用JSON
					JSONObject json = new JSONObject();
					if(tablelistcolumnInfo != null){
						//編集対象が存在する場合、実行。
						//現時点の編集対象データが他者により変更されているかを判定
						if(JqGridUtil.existsNoChangeByOther(serializedPreEditData, TablelistcolumnInfo.class, tablelistcolumnInfo)){
							//変更されていない場合、更新
							entity = Beans.createAndCopy(TablelistcolumnInfo.class, tablelistcolumnInfoForm).dateConverter(DATE_FORMAT_PATTERN).execute();
							PropertyName<?>[] updateExcludesAry = null;
							List<PropertyName<?>> updateExcludesList = new ArrayList<PropertyName<?>>();
							//更新実行
							tablelistcolumnInfoService.update(entity, updateExcludesAry);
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
				conditions.put("id", Integer.parseInt(tablelistcolumnInfoForm.id));
				int count = tablelistcolumnInfoService.getCount(conditions);
				if(count==1){
					//削除対象が存在する場合、削除実行。
					entity = tablelistcolumnInfoService.findById(Long.decode(tablelistcolumnInfoForm.id));
					//削除実行
					try{
						tablelistcolumnInfoService.delete(entity);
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
			//表示順再附番
			}else if(JQG_OPER_RESETDISPORDER.equals(oper)) {

				//検索条件マップ
				BeanMap conditions = new BeanMap();

				//親のIDの取得
				String parentgridRefkey = (String)request.getParameter("parentgrid_refkey");
				String parentId = (String)request.getParameter("parentId");

				if(StringUtils.isNotEmpty(parentId)){
					//検索条件をセット
					conditions.put(parentgridRefkey, parentId);
				}

				//ページャー関連パラメータ取得
				String sidx = tablelistcolumnInfo().disporder().toString();  //ソート項目名 （表示順）
				String sord = ASC;    		//ソート順（昇順）

				//取得件数の判定
				int limit = NON_LIMIT;
				// 一覧件数取得
				int count = tablelistcolumnInfoService.getCount(conditions);

				// 一覧内容取得
				List<TablelistcolumnInfo> list = new ArrayList<TablelistcolumnInfo>();
				if(count > 0){
					list = tablelistcolumnInfoService.findByCondition(conditions, sidx, sord, limit, limit);
				}
				
				int i;
				for ( i = 1; i <= count; i++ ) {
					TablelistcolumnInfo modentity = list.get(i-1);
					modentity.disporder = i * 10;
					//更新実行
					tablelistcolumnInfoService.update(modentity);
				}

				//結果返却用JSON
				JSONObject json = new JSONObject();
				//json.put(JQG_MESSAGE, lang.__("display order number renumbered."));
				json.put("count", count);
				responseService.responseJson(json);

			//属性一括登録
			}else if(JQG_ATTRIBUTE_COLLECTIVE_REGST.equals(oper)) {

				int i, ii, limit, count;

				//検索条件マップ
				BeanMap conditions = new BeanMap();

				//一括削除処理
				//親のIDの取得
				String parentgridRefkey = (String)request.getParameter("parentgrid_refkey");
				String parentId = (String)request.getParameter("parentId");

				if(StringUtils.isNotEmpty(parentId)){
					//検索条件をセット
					conditions.put(parentgridRefkey, parentId);
				}

				//ページャー関連パラメータ取得
				String sidx = tablelistcolumnInfo().disporder().toString();  //ソート項目名 （表示順）
				String sord = ASC;    		//ソート順（昇順）

				//取得件数の判定
				limit = NON_LIMIT;

				// 一覧件数取得
				count = tablelistcolumnInfoService.getCount(conditions);

				// 一覧内容取得
				List<TablelistcolumnInfo> list = new ArrayList<TablelistcolumnInfo>();
				if(count > 0){
					list = tablelistcolumnInfoService.findByCondition(conditions, sidx, sord, limit, limit);
				}

				TablerowstyleInfo entity_child;

				for ( i = 0; i < count; i++ ) {
					TablelistcolumnInfo modentity = list.get(i);
					//子が居るか調べる
					//検索条件マップ(子)
					BeanMap conditions_child = new BeanMap();
					//検索条件をセット(子)
					conditions_child.put(tablerowstyleInfo().tablelistcolumninfoid().toString(), modentity.id);
					//一覧件数取得(子)
					int count_child = tablerowstyleInfoService.getCount(conditions_child);
					//一覧内容取得(子)
					List<TablerowstyleInfo> list_child = new ArrayList<TablerowstyleInfo>();
					if(count_child > 0){
						list_child = tablerowstyleInfoService.findByCondition(conditions_child, tablerowstyleInfo().tablelistcolumninfoid().toString(), sord, limit, limit);
					}

					for ( ii = 0; ii < count_child ; ii++){
						TablerowstyleInfo modentity_child = list_child.get(ii);
						
						entity_child = tablerowstyleInfoService.findById(modentity_child.id);
						//削除実行(子)
						tablerowstyleInfoService.delete(entity_child);
					}
					
					entity = tablelistcolumnInfoService.findById(modentity.id);
					//削除実行
					tablelistcolumnInfoService.delete(entity);
				}

				//一括登録処理

				//検索条件マップ
				conditions = new BeanMap();

				//メニューテーブル情報のテーブルIDに紐付くテーブルマスタ情報のレイヤIDを取得
				conditions.put(Names.menutableInfo().id().toString(), parentId);
				List<MenutableInfo> menutableInfoList = menutableInfoService.findByCondition(conditions, null, null, null, null);
				String layerId = menutableInfoList.get(0).tablemasterInfo.layerid;

				String j = "";

				j = ecommapDataGetService.getAttributeList(loginDataDto.getEcomUser(), layerId);
				JSONObject json = new JSONObject(j);
				JSONArray jsonArray = json.getJSONArray("items");

		  	    // 一覧件数取得
		  	    count = jsonArray.length();
	  	    	//jsonArray = net.sf.json.JSONArray.fromObject(jsonArray.subList(0, count));
	  	    	jsonArray = JsonLibUtil.subList(jsonArray, 0, count);
	  	    	
				String strJson = "";
				for ( i = 0; i < count; i++ ) {
					//初期化
					entity = new TablelistcolumnInfo();

					entity.menutableinfoid = Long.valueOf(parentId);
					
					strJson = jsonArray.get(i).toString();
					JSONObject jsonObject = new JSONObject(strJson);
					
					entity.attrid = jsonObject.get("attrId").toString();
					entity.name = jsonObject.get("name").toString();
					
					if (tablelistcolumnInfoForm.editable.equals("true"))
						entity.editable = true;
					else
						entity.editable = false;
					
					if (tablelistcolumnInfoForm.highlight.equals("true"))
						entity.highlight = true;
					else
						entity.highlight = false;
					
					if (tablelistcolumnInfoForm.grouping.equals("true"))
						entity.grouping = true;
					else
						entity.grouping = false;
					
					if (tablelistcolumnInfoForm.sortable.equals("true"))
						entity.sortable = true;
					else
						entity.sortable = false;
					
					if (tablelistcolumnInfoForm.defaultsort.equals("true"))
						entity.defaultsort = 0;
					else
						entity.defaultsort = -1;
					
					if (tablelistcolumnInfoForm.uploadable.equals("true"))
						entity.uploadable = true;
					else
						entity.uploadable = false;
					
					if (tablelistcolumnInfoForm.loggable.equals("true"))
						entity.loggable = true;
					else
						entity.loggable = false;
					
					entity.disporder = (i+1) * 10;
					
					if (tablelistcolumnInfoForm.defaultcheck.equals("true"))
						entity.defaultcheck = true;
					else
						entity.defaultcheck = false;
					
					if (tablelistcolumnInfoForm.groupdefaultcheck.equals("true"))
						entity.groupdefaultcheck = true;
					else
						entity.groupdefaultcheck = false;
					
					if (tablelistcolumnInfoForm.addable.equals("true"))
						entity.addable = true;
					else
						entity.addable = false;
					
					//登録実行
					tablelistcolumnInfoService.insert(entity);
				}
				//結果返却用JSON
				json = new JSONObject();
				//json.put(JQG_MESSAGE, lang.__("All attr registered"));
				json.put("count", count);
				responseService.responseJson(json);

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
				Object result = executeDbServiceMethod(dbServiceName, dbServiceMethodName, methodArgType, methodArg);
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
	 * eコミマップからのデータ取得
	 * @return null
	 * @throws Exception
	 */
	@RequestMapping(value="/jqgridecommap/{parentId}")
	@ResponseBody
	public String jqgridecommap(
				@PathVariable String parentId) throws ServiceException {
		try{
			//検索条件マップ
			BeanMap conditions = new BeanMap();

			//メニューテーブル情報のテーブルIDに紐付くテーブルマスタ情報のレイヤIDを取得
//			String parentId = (String)request.getParameter("parentId");
			conditions.put(Names.menutableInfo().id().toString(), parentId);
			List<MenutableInfo> menutableInfoList = menutableInfoService.findByCondition(conditions, null, null, null, null);
			Long mapMasterInfoId = menutableInfoList.get(0).tablemasterInfo.mapmasterinfoid;
			String layerId = menutableInfoList.get(0).tablemasterInfo.layerid;
			String layerName = menutableInfoList.get(0).tablemasterInfo.name;
			String tableName = menutableInfoList.get(0).tablemasterInfo.tablename;

	        //ページャー関連パラメータ取得
			int page;
			int rows;
	        if(request.getParameter(JQG_PAGER_PAGE) == null){
	        	page = 1;
	        }else{
	    		page = Integer.parseInt((String)request.getParameter(JQG_PAGER_PAGE));  //現在ページ番号
	        }
	        if(request.getParameter(JQG_PAGER_ROWS) == null){
	        	rows = 5;
	        }else{
	    		rows =  Integer.parseInt((String)request.getParameter(JQG_PAGER_ROWS)); //1ページの件数
	        }

			//postDataパラメータ取得
			//loadonce
			boolean loadonce = Boolean.valueOf((String)request.getParameter(JQG_LOADONCE));
	        if(request.getParameter(JQG_LOADONCE) == null){
	        	loadonce = true;
	        }else{
	    		loadonce = Boolean.valueOf((String)request.getParameter(JQG_LOADONCE));
	        }

			//取得件数の判定
			//loadonce=true：グリッドデータを1回ロードし、その後はある程度クライアント側だけで済ませるため、データは全件取得。
			//loadonce=false：グリッドデータは必要な時に必要（1ページ）な分だけ取得するため、データは1ページ分取得。
			int limit = rows;
			if(loadonce){
				limit = NON_LIMIT;
				page = JQG_FIRST_PAGE;
			}
			int count = 0;
	  	    int totalPages = 0;

			String j = "";

			// テーブルのカラム名のコメントマップを取得
			if (mapMasterInfoId.longValue() == 0 && tableName != null && !tableName.equals("")) {
				j = getSystemTableAttributeList(tableName);
			}

			//eコミマップからレイヤの属性情報取得し、レスポンスへ出力。
			if (mapMasterInfoId.longValue() != 0) {
				j = ecommapDataGetService.getAttributeList(loginDataDto.getEcomUser(), layerId);
			}

			//レイヤ名追加
			j = j.replaceAll("\"attrId\":", "\"layerName\":\""+layerName+"\",\"attrId\":");
			JSONObject json = new JSONObject(j);
			JSONArray jsonArray = json.getJSONArray("items");

	  	    // 一覧件数取得
	  	    count = jsonArray.length();

	  	    //ページャー関連パラメータ再計算
	  	    if( count >0 ) {
	  	        totalPages = (int)Math.ceil((double)count/rows);
	  	    }
	  	    if (page > totalPages){
	  	        page = totalPages;
	  	    }
	  	    if (limit != NON_LIMIT)
	  	    	//jsonArray = net.sf.json.JSONArray.fromObject(jsonArray.subList((page - 1) * limit, Math.min(page * limit, count)));
	  	    	jsonArray = JsonLibUtil.subList(jsonArray, (page - 1) * limit, Math.min(page * limit, count));

  	    	//返却値セット
  	    	json = new JSONObject();
  	    	json.put(JQG_PAGER_PAGE, page); //現在ページ番号
  	    	json.put(JQG_PAGER_RECORDS, count); //総結果件数
  	    	json.put(JQG_PAGER_TOTAL, totalPages);  //総ページ数
  	    	 json.put("rows", jsonArray);   //結果一覧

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
	 * システムテーブルからのデータ取得
	 * @return 属性情報一覧のJSON形式の文字列
	 * @throws Exception
	 */
    protected String getSystemTableAttributeList(String tableName) {

    	try {
    		// 指定テーブルのカラム属性を取得
    		Map<String, String> alterMap = DatabaseUtil.getAlterFieldNameMap(jdbcManager, tableName);
	    	JSONArray items = new JSONArray();
			for (Map.Entry<String, String> e : alterMap.entrySet()) {
	    		JSONObject item = new JSONObject();
	    		// カラムの物理名、日本語名称を取得
	    		item.put("dataType", "0");
	    		item.put("name", e.getValue());
	    		item.put("attrId", e.getKey());
	    		item.put("dataExp", "");
	    		items.put(item);
	    	}
			// 属性情報の配列をJSON形式として作成
    		JSONObject jsonAt = new JSONObject();
    		jsonAt.put("items", items.toString());
    		// タイトルとしてシステムテーブルを設定する。（システムテーブル取得のみ"title"を設定されるものとする）
    		jsonAt.put("title", lang.__("System table"));

			return jsonAt.toString();

    	} catch (Exception e) {

    	}

    	return null;
    }

}
