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
import jp.ecom_plat.saigaitask.entity.Names;
import jp.ecom_plat.saigaitask.entity.db.CkanautoimportInfo;
import jp.ecom_plat.saigaitask.form.db.CkanautoimportInfoForm;
import jp.ecom_plat.saigaitask.service.TableService;
import jp.ecom_plat.saigaitask.service.db.CkanautoimportInfoService;
import jp.ecom_plat.saigaitask.util.EnvUtil;
import jp.ecom_plat.saigaitask.util.JqGridUtil;
import jp.ecom_plat.saigaitask.util.StringUtil;
import org.json.JSONObject;

/**
 * CKAN自動インポート検索情報のアクションクラス
 */
@jp.ecom_plat.saigaitask.action.RequestScopeController
@RequestMapping("/admin/ckanautoimportInfo")
public class CkanautoimportInfoAction extends AbstractAdminAction<CkanautoimportInfo> {
    protected CkanautoimportInfoForm ckanautoimportInfoForm;

    /** サービスクラス */
    @Resource
    protected CkanautoimportInfoService ckanautoimportInfoService;

    /**
     * 一覧ページ表示
     * @return 遷移ページ
     */
    @RequestMapping(value={"","/index"})
    public String index() {
        return "/admin/ckanautoimportInfo/index";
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
            BeanMap conditions = new BeanMap();

            Long localgovinfoid = loginDataDto.getLocalgovinfoid();
            if(localgovinfoid != ADMIN_LOCALGOVINFOID){
                conditions.put(Names.ckanautoimportInfo().localgovinfoid().toString(), localgovinfoid);
            }

            boolean isSearch = Boolean.valueOf((String) request.getParameter(JQG_DO_SEARCH));
            String searchField = (String) request.getParameter(JQG_SEARCH_FIELD);
            String searchOper = (String) request.getParameter(JQG_SEARCH_OPER);
            String searchString =  (String) request.getParameter(JQG_SEARCH_STRING);
            if(isSearch && StringUtils.isNotEmpty(searchField) && StringUtils.isNotEmpty(searchOper) && StringUtils.isNotEmpty(searchString)){
                conditions.put(JqGridUtil.getCoditionStr(searchField, searchOper), searchString);
            }

            int page = Integer.parseInt((String)request.getParameter(JQG_PAGER_PAGE));
            int rows =  Integer.parseInt((String)request.getParameter(JQG_PAGER_ROWS));
            String sidx = (String) request.getParameter(JQG_PAGER_SIDX);
            String sord = (String) request.getParameter(JQG_PAGER_SORD);

            boolean loadonce = Boolean.valueOf((String)request.getParameter(JQG_LOADONCE));
            boolean editing = Boolean.valueOf((String)request.getParameter("editing"));

            int limit = rows;
            if(loadonce){
                limit = NON_LIMIT;
                if (!editing) {
                    page = JQG_FIRST_PAGE;
                }
            }

            int count = ckanautoimportInfoService.getCount(conditions);

            List<CkanautoimportInfo> list = new ArrayList<CkanautoimportInfo>();
            if(count > 0){
                list = ckanautoimportInfoService.findByCondition(conditions, sidx, sord, limit, (page-1)*limit);
            }

            Map<String, Object> userdata = new HashMap<String, Object>();

            int totalPages = 0;
            if( count >0 ) {
                totalPages = (int)Math.ceil((double)count/rows);
            }
            if (page > totalPages){
                page = totalPages;
            }

            JSONObject json = new JSONObject();
            json.put(JQG_PAGER_PAGE, page);
            json.put(JQG_PAGER_RECORDS, count);
            json.put(JQG_PAGER_TOTAL, totalPages);
            json.put(JQG_USERDATA, userdata);
            json.put(JQG_PAGER_ROWS, StringUtil.jsonArrayForCyclicalReferences(list));

            responseService.responseJson(json);

        }catch(Exception e){
            e.printStackTrace();
            logger.error("localgovermentid : "+loginDataDto.getLocalgovinfoid()+", groupid : "+loginDataDto.getGroupid());
            logger.error("", e);
            if(EnvUtil.isProductEnv()){
                throw new ServiceException(lang.__("Failed initial display processing. Contact to system administrator."), e);
            }else{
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
    public String jqgridedit(@ModelAttribute CkanautoimportInfoForm ckanautoimportInfoForm) throws ServiceException {

        try{
            String oper = (String)request.getParameter(JQG_OPER);
            if(StringUtils.isEmpty(oper)){
                throw new IllegalStateException(lang.__("There is no operation type."));
            }

            CkanautoimportInfo entity;
            if(JQG_OPER_ADD.equals(oper)) {
                entity = Beans.createAndCopy(CkanautoimportInfo.class, ckanautoimportInfoForm).dateConverter(DATE_FORMAT_PATTERN).execute();
                ckanautoimportInfoService.insert(entity);
                JSONObject json = new JSONObject();
                json.put(JQG_NEW_ENTITY, StringUtil.jsonObjectForCyclicalReferences(entity));
                responseService.responseJson(json);
            }else if(JQG_OPER_EDIT.equals(oper)) {
                String serializedPreEditData = (String)request.getParameter(JQG_SERIALIZED_PRE_EDIT_DATA);
                if(StringUtils.isEmpty(serializedPreEditData)){
                    throw new IllegalStateException(lang.__("There is no serialization string of pre-edit data."));
                }else{
                    CkanautoimportInfo ckanautoimportInfo = ckanautoimportInfoService.findById(Long.decode(ckanautoimportInfoForm.id));

                    JSONObject json = new JSONObject();
                    if(ckanautoimportInfo != null){
                        if(JqGridUtil.existsNoChangeByOther(serializedPreEditData, CkanautoimportInfo.class, ckanautoimportInfo)){
                            entity = Beans.createAndCopy(CkanautoimportInfo.class, ckanautoimportInfoForm).dateConverter(DATE_FORMAT_PATTERN).execute();
                            PropertyName<?>[] updateExcludesAry =  {
                                Names.ckanautoimportInfo().lastpolling()
                            };
                            ckanautoimportInfoService.update(entity, updateExcludesAry);
                            json.put(JQG_EDIT_ENTITY, StringUtil.jsonObjectForCyclicalReferences(entity));
                            responseService.responseJson(json);
                        }else{
                            json.put(JQG_MESSAGE, lang.__("It may have been changed by another user.\n You need modify the data on edit form."));
                            responseService.responseJson(json);
                        }
                    }else{
                        json.put(JQG_MESSAGE, lang.__("It may have been deleted by another user."));
                        responseService.responseJson(json);
                    }
                }
            }else if(JQG_OPER_DEL.equals(oper)) {
                BeanMap conditions = new BeanMap();
                conditions.put("id", Integer.parseInt(ckanautoimportInfoForm.id));
                int count = ckanautoimportInfoService.getCount(conditions);
                if(count==1){
                    entity = ckanautoimportInfoService.findById(Long.decode(ckanautoimportInfoForm.id));
                    try{
                        ckanautoimportInfoService.delete(entity);
                    }catch(SQLRuntimeException se){
                        if(TableService.isForeignKeyViolation(se)){
                            JSONObject json = new JSONObject();
                            json.put(JQG_MESSAGE, lang.__("You can't delete the data because of its child data."));
                            responseService.responseJson(json);
                            throw se;
                        }else{
                            throw se;
                        }
                    }
                }else{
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
            JSONObject json = new JSONObject();

            if(StringUtils.isEmpty(selectTagColumn)
                    || StringUtils.isEmpty(tableName)
                    || StringUtils.isEmpty(codeColumn)
                    || StringUtils.isEmpty(decodeColumn)){
                throw new IllegalStateException(lang.__("Pull-down creation parameters is invalid."));
            }else{
                String dbServiceName = DB_SERVICE_PKG+"."+StringUtil.snakeToCamelCapitalize(tableName)+DB_SERVICE_SUFFIX;
                String dbServiceMethodName = "findByCondition";
                Class<?>[] methodArgType = {Map.class, String.class, String.class, Integer.class, Integer.class};
                BeanMap conditions = new BeanMap();
                long localgovinfoid = loginDataDto.getLocalgovinfoid();
                if("localgov_info".equals(tableName)){
                    if(localgovinfoid != ADMIN_LOCALGOVINFOID){
                        conditions.put(Names.localgovInfo().id().toString(), localgovinfoid);
                    }
                }else{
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

                if("localgov_info".equals(tableName)){
                    json.put(JQG_SELECT_TAG, StringUtil.jsonArray(JqGridUtil.createSelectTagList(parentList, codeColumn, Names.localgovInfo().pref().toString(), Names.localgovInfo().city().toString())));
                }else{
                    json.put(JQG_SELECT_TAG, StringUtil.jsonArray(JqGridUtil.createSelectTagList(parentList, codeColumn, decodeColumn)));
                }
            }

            responseService.responseJson(json);

        }catch(Exception e){
            e.printStackTrace();
            logger.error("localgovermentid : "+loginDataDto.getLocalgovinfoid()+", groupid : "+loginDataDto.getGroupid());
            logger.error("", e);
            if(EnvUtil.isProductEnv()){
                throw new ServiceException(lang.__("Failed to create pull down. Contact to system administrator."), e);
            }else{
                throw new ServiceException(e);
            }
        }

        return null;
    }
}
