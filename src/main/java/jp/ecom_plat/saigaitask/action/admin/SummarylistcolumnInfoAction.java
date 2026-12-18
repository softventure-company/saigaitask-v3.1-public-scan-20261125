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
import org.seasar.extension.jdbc.name.PropertyName;
import org.seasar.framework.beans.util.BeanMap;
import org.seasar.framework.beans.util.Beans;
import org.seasar.framework.exception.SQLRuntimeException;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import jp.ecom_plat.saigaitask.action.ServiceException;
import jp.ecom_plat.saigaitask.dto.SummaryListDto;
import jp.ecom_plat.saigaitask.entity.Names;
import jp.ecom_plat.saigaitask.entity.db.MenutableInfo;
import jp.ecom_plat.saigaitask.entity.db.SummarylistInfo;
import jp.ecom_plat.saigaitask.entity.db.SummarylistcolumnInfo;
import jp.ecom_plat.saigaitask.entity.db.TablelistcolumnInfo;
import jp.ecom_plat.saigaitask.form.db.SummarylistcolumnInfoForm;
import jp.ecom_plat.saigaitask.service.TableService;
import jp.ecom_plat.saigaitask.service.db.MenutableInfoService;
import jp.ecom_plat.saigaitask.service.db.SummarylistInfoService;
import jp.ecom_plat.saigaitask.service.db.SummarylistcolumnInfoService;
import jp.ecom_plat.saigaitask.service.db.TablelistcolumnInfoService;
import jp.ecom_plat.saigaitask.service.ecommap.MapService;
import jp.ecom_plat.saigaitask.util.EnvUtil;
import jp.ecom_plat.saigaitask.util.JqGridUtil;
import jp.ecom_plat.saigaitask.util.StringUtil;
import org.json.JSONObject;

/**
 * 集計リスト項目情報のアクションクラス
 */
@jp.ecom_plat.saigaitask.action.RequestScopeController
@RequestMapping("/admin/summarylistcolumnInfo")
public class SummarylistcolumnInfoAction extends AbstractAdminAction<SummarylistcolumnInfo> {
	protected SummarylistcolumnInfoForm summarylistcolumnInfoForm;

	/** サービスクラス */
	@Resource
	protected SummarylistcolumnInfoService summarylistcolumnInfoService;

	/** サービスクラス */
	@Resource
	protected MenutableInfoService menutableInfoService;

	/** サービスクラス */
	@Resource
	protected TablelistcolumnInfoService tablelistcolumnInfoService;

	/** サービスクラス */
	@Resource
	protected SummarylistInfoService summarylistInfoService;

	/** サービスクラス */
	@Resource
	protected MapService mapService;

	/**
	 * 一覧ページ表示
	 * @return 遷移ページ
	 */
	@RequestMapping(value={"","/index"})
	public String index() {
		return "/admin/summarylistcolumnInfo/index";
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
			int count = summarylistcolumnInfoService.getCount(conditions);

			// 一覧内容取得
			List<SummarylistcolumnInfo> list = new ArrayList<SummarylistcolumnInfo>();
			if(count > 0){
				list = summarylistcolumnInfoService.findByCondition(conditions, sidx, sord, limit, (page-1)*limit);
			}

			//ユーザーデータ取得
			Map<String, Object> userdata = new HashMap<String, Object>();

			//表示順取得
			/*int maxDisporder = 0;
			BeanMap maxDisporderConditions = new BeanMap();
			//親IDが存在する場合、親IDに紐付くデータの内、最大の表示順を取得する。
			maxDisporderConditions.put(parentgridRefkey, Integer.parseInt(parentId));
			//maxDisporder = summarylistcolumnInfoService.getLargestDisporder(maxDisporderConditions);
			userdata.put("maxDisporder", maxDisporder);*/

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
	public String jqgridedit(@ModelAttribute SummarylistcolumnInfoForm summarylistcolumnInfoForm) throws ServiceException {

		try{
			//操作種別取得
			String oper = (String)request.getParameter(JQG_OPER);
			if(StringUtils.isEmpty(oper)){
				throw new IllegalStateException(lang.__("There is no operation type."));
			}

			//操作種別に応じたアクションを実行
			SummarylistcolumnInfo entity;
			//登録
			if(JQG_OPER_ADD.equals(oper)) {
				entity = Beans.createAndCopy(SummarylistcolumnInfo.class, summarylistcolumnInfoForm).dateConverter(DATE_FORMAT_PATTERN).execute();
				//登録実行
				summarylistcolumnInfoService.insert(entity);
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
					SummarylistcolumnInfo summarylistcolumnInfo = summarylistcolumnInfoService.findById(Long.decode(summarylistcolumnInfoForm.id));

					//結果返却用JSON
					JSONObject json = new JSONObject();
					if(summarylistcolumnInfo != null){
						//編集対象が存在する場合、実行。
						//現時点の編集対象データが他者により変更されているかを判定
						if(JqGridUtil.existsNoChangeByOther(serializedPreEditData, SummarylistcolumnInfo.class, summarylistcolumnInfo)){
							//変更されていない場合、更新
							entity = Beans.createAndCopy(SummarylistcolumnInfo.class, summarylistcolumnInfoForm).dateConverter(DATE_FORMAT_PATTERN).execute();
							PropertyName<?>[] updateExcludesAry = null;
							List<PropertyName<?>> updateExcludesList = new ArrayList<PropertyName<?>>();
							//更新実行
							summarylistcolumnInfoService.update(entity, updateExcludesAry);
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
				conditions.put("id", Integer.parseInt(summarylistcolumnInfoForm.id));
				int count = summarylistcolumnInfoService.getCount(conditions);
				if(count==1){
					//削除対象が存在する場合、削除実行。
					entity = summarylistcolumnInfoService.findById(Long.decode(summarylistcolumnInfoForm.id));
					//削除実行
					try{
						summarylistcolumnInfoService.delete(entity);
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
	 * Jqgrid 演算selectボックスタグの構成要素を生成（Ajax）
	 * @return null
	 * @throws ServiceException
	 */
	@RequestMapping(value="/createFunction2SelectTag/{menuinfoid}")
	@ResponseBody
	public String createFunction2SelectTag(
				@PathVariable("menuinfoid") String menuInfoId) throws ServiceException {
		try{
			//パラメータ取得
//			String menuInfoId = (String) request.getParameter("menuinfoid");

			//返却値
			JSONObject json = new JSONObject();

			if(StringUtils.isEmpty(menuInfoId)){
				throw new IllegalStateException(lang.__("Pull-down creation parameters is invalid."));
			}else{
				List <TablelistcolumnInfo> tablelistcolumnInfoList = new ArrayList<TablelistcolumnInfo>();
				// メニューテーブルIDを取得し、その値をキーにテーブルカラム情報を取得
				List<MenutableInfo> menutableInfoList = menutableInfoService.findByMenuInfoId(Long.parseLong(menuInfoId));
				for(MenutableInfo menutableInfo : menutableInfoList){
					Long menutableInfoId  = menutableInfo.id;
					tablelistcolumnInfoList = tablelistcolumnInfoService.findByMenutableInfoId(menutableInfoId);
				}

		        // 返却オブジェクトの作成
		        List<Map<String, String>> selectTagList = new ArrayList<Map<String, String>>();
		        for(TablelistcolumnInfo tablelistcolumnInfo : tablelistcolumnInfoList){
		            for(String func : SummaryListDto.Calc.functions) {
			            Map<String, String> map = new HashMap<String, String>();
			            map.put("key", func+"("+tablelistcolumnInfo.attrid+")");
			            map.put("value", tablelistcolumnInfo.name+"（"+SummaryListDto.Calc.getFunctionName(func, lang)+"）");
			            selectTagList.add(map);
		            }
		        }
		        json.put(JQG_SELECT_TAG, selectTagList);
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
	 * Jqgrid 集計結果保存属性selectボックスタグの構成要素を生成（Ajax）
	 * @return null
	 * @throws ServiceException
	 */
	@RequestMapping(value="/createFunctionSelectTag/{summarylistinfoid}")
	@ResponseBody
	public String createFunctionSelectTag(
				@PathVariable("summarylistinfoid") String summarylistInfoId) throws ServiceException {
		try{
			//パラメータ取得
//			String summarylistInfoId = (String) request.getParameter("summarylistinfoid");

			//返却値
			JSONObject json = new JSONObject();

			if(StringUtils.isEmpty(summarylistInfoId)){
				throw new IllegalStateException(lang.__("Pull-down creation parameters is invalid."));
			}else{
				SummarylistInfo summarylistInfo = new SummarylistInfo();
				// 集計リスト情報IDからデータを取得
				summarylistInfo = summarylistInfoService.findById(Long.parseLong(summarylistInfoId));
				// テーブルマスタ情報IDから属性IDを取得
				List<?> parentList;
				parentList = summarylistInfo.tablemasterinfoid!=null ? mapService.getAttrInfoFromTablamasterId(String.valueOf(summarylistInfo.targettablemasterinfoid)) : new ArrayList<>();
				List<String> attrIdlist = new ArrayList<>();
				List<String> namelist = new ArrayList<>();

				for(Object entity : parentList){
					//Object codevalue = parentList.getClass().getField("name").get(entity);
					//System.out.println(codevalue.toString());
		            Class<?> clazz = entity.getClass();
		            Object attrIdValue = clazz.getField("attrId").get(entity);
		            Object nameValue = clazz.getField("name").get(entity);
		            attrIdlist.add(attrIdValue.toString());
		            namelist.add(nameValue.toString());
					//System.out.println(nameValue.toString());
				}
				//for(int i=0; i< namelist.size(); i++){
				//	System.out.println(namelist.get(i));
				//}

		        // 返却オブジェクトの作成
		        List<Map<String, String>> selectTagList = new ArrayList<Map<String, String>>();
				for(int i=0; i< namelist.size(); i++){
		            for(String func : SummaryListDto.Calc.functions) {
			            Map<String, String> map = new HashMap<String, String>();
			            map.put("key", func+"("+attrIdlist.get(i)+")");
			            map.put("value", namelist.get(i)+"（"+SummaryListDto.Calc.getFunctionName(func, lang)+"）");
			            selectTagList.add(map);
		            }
		        }
		        json.put(JQG_SELECT_TAG, selectTagList);			}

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
	 * Jqgrid 集計結果保存属性selectボックスタグの構成要素を生成（Ajax）
	 * @return null
	 * @throws ServiceException
	 */
	@RequestMapping(value="/createAttrSelectTag/{summarylistinfoid}")
	@ResponseBody
	public String createAttrSelectTag(
				@PathVariable("summarylistinfoid") String summarylistInfoId) throws ServiceException {
		try{
			//パラメータ取得
//			String summarylistInfoId = (String) request.getParameter("summarylistinfoid");

			//返却値
			JSONObject json = new JSONObject();

			if(StringUtils.isEmpty(summarylistInfoId)){
				throw new IllegalStateException(lang.__("Pull-down creation parameters is invalid."));
			}else{
				SummarylistInfo summarylistInfo = new SummarylistInfo();
				// 集計リスト情報IDからデータを取得
				summarylistInfo = summarylistInfoService.findById(Long.parseLong(summarylistInfoId));
				// テーブルマスタ情報IDから属性IDを取得
				List<?> parentList;
				parentList = summarylistInfo.tablemasterinfoid!=null ? mapService.getAttrInfoFromTablamasterId(String.valueOf(summarylistInfo.tablemasterinfoid)) : new ArrayList<>();
				List<String> attrIdlist = new ArrayList<>();
				List<String> namelist = new ArrayList<>();

				for(Object entity : parentList){
					//Object codevalue = parentList.getClass().getField("name").get(entity);
					//System.out.println(codevalue.toString());
		            Class<?> clazz = entity.getClass();
		            Object attrIdValue = clazz.getField("attrId").get(entity);
		            Object nameValue = clazz.getField("name").get(entity);
		            attrIdlist.add(attrIdValue.toString());
		            namelist.add(nameValue.toString());
					//System.out.println(nameValue.toString());
				}
				for(int i=0; i< namelist.size(); i++){

					System.out.println(namelist.get(i));
				}
		        // 返却オブジェクトの作成
				json.put(JQG_SELECT_TAG, StringUtil.jsonArray(JqGridUtil.createSelectTagList(parentList, "attrId", "name")));   //結果一覧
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
     * selectボックスに表示する文字列のリストを生成する。<br>
     * 表示する文字列は基本的に、「コード値：デコード値」。
     * @param entityList selectボックスを生成する対象のテーブルデータ
     * @param code コードプロパティ名
     * @param decode デコードプロパティ名
     * @return selectTagList selectボックスに表示する文字列のリスト
     * @throws Exception
     */
    public static List<Map<String, Object>> createSelectTagList(List<?> entityList, String code, String... decode) throws Exception{
        List<Map<String, Object>> selectTagList = new ArrayList<Map<String, Object>>();
        for(Object entity : entityList){
            Map<String, Object> map = new HashMap<String, Object>();
            Class<?> clazz = entity.getClass();
            Object codeValue = clazz.getField(code).get(entity);
            StringBuffer decodeValue = new StringBuffer();
            for(int i=0; i<decode.length; i++){
                decodeValue.append(clazz.getField(decode[i]).get(entity));
                decodeValue.append("  ");
            }
            map.put("key", codeValue);
            if(decode.length == 1 && "id".equals(decode[0])){
                //デコードカラムが"id"のみならばコード値のみとする。
                map.put("value", codeValue);
            }else{
                map.put("value", codeValue + "：" + decodeValue);
            }
            selectTagList.add(map);
        }

        return selectTagList;
    }

}
