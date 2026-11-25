/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
package jp.ecom_plat.saigaitask.action;


import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import jakarta.annotation.Resource;

import org.seasar.framework.beans.util.BeanMap;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;

import jp.ecom_plat.map.db.AttrInfo;
import jp.ecom_plat.saigaitask.dto.ListDto;
import jp.ecom_plat.saigaitask.dto.SummaryListDto;
import jp.ecom_plat.saigaitask.entity.Names;
import jp.ecom_plat.saigaitask.entity.db.StatusmonitorInfo;
import jp.ecom_plat.saigaitask.entity.db.StatusmonitoritemInfo;
import jp.ecom_plat.saigaitask.service.ResponseService;
import jp.ecom_plat.saigaitask.service.StatusmonitorService;
import jp.ecom_plat.saigaitask.service.db.StatusmonitorInfoService;
import jp.ecom_plat.saigaitask.service.db.StatusmonitoritemInfoService;
import jp.ecom_plat.saigaitask.service.ecommap.MapService;
import jp.ecom_plat.saigaitask.util.Constants;
import jp.ecom_plat.saigaitask.util.TimeUtil;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;

/**
 * 状況モニター情報のアクションクラス
 */
@jp.ecom_plat.saigaitask.action.RequestScopeController
@RequestMapping("/statusmonitor")
public class StatusmonitorAction extends  AbstractAction{
	 
	/** サービスクラス */
	@Resource
	protected StatusmonitorInfoService statusmonitorInfoService;

	/** サービスクラス */
	@Resource
	protected StatusmonitoritemInfoService statusmonitoritemInfoService;

	/** サービスクラス */
	@Resource
	protected ResponseService responseService;
	
	/** サービスクラス */
	@Resource
	protected MapService mapService;
	
	/** サービスクラス */
	@Resource
	protected StatusmonitorService statusmonitorService;

	/**
	 * 一覧ページ表示
	 * @return 遷移ページ
	 */
	@RequestMapping(value={"","/index"})
	public String index(Map<String,Object>model) {
		return "/statusmonitor/index";
	}

	/**
	 * 一覧ページの内容をJsonで返却
	 * @return 遷移ページ
	 */
	@RequestMapping(value="/contentjson")
	public ResponseEntity<String> contentjson() {
		
		JSONObject json = new JSONObject();
		JSONObject content = new JSONObject();
		JSONArray monitorJsons = new JSONArray();

		Timestamp time = new Timestamp(TimeUtil.newDate().getTime());
		Timestamp viewTime = new Timestamp(TimeUtil.newDateWithOffset(time.getTime()).getTime());
		Date[] timeParam = new Date[]{new Date(time.getTime())};


		//検索条件マップ
		BeanMap conditions = new BeanMap();
		conditions.put(Names.statusmonitorInfo().localgovinfoid().toString(), loginDataDto.getLocalgovinfoid());
		List<StatusmonitorInfo> statusmonotorInfoList = 
				statusmonitorInfoService.findByCondition(conditions, 
						Names.statusmonitorInfo().disporder().toString(), 
						Constants.ASC, null, null);

		List<StatusmonitoritemInfo> statusmonotoritemInfoList = null;
		if(statusmonotorInfoList != null && !statusmonotorInfoList.isEmpty()) {
			StatusmonitorInfo parent = statusmonotorInfoList.get(0);

			// 更新間隔
			content.put("interval", parent.reloadintervalminute);
			
			BeanMap subConditions = new BeanMap();
			subConditions.put(Names.statusmonitoritemInfo().statusmonitorinfoid().toString(), parent.id);
			subConditions.put(Names.statusmonitoritemInfo().valid().toString(), true);
			statusmonotoritemInfoList = 
					statusmonitoritemInfoService.findByCondition(subConditions, 
							Names.statusmonitorInfo().disporder().toString(), 
							Constants.ASC, null, null);
		}else {
			json.put("message", lang.__("No status info settings."));
		}
		
		if(statusmonotoritemInfoList != null && !statusmonotoritemInfoList.isEmpty()) {
			Pattern pattern = Pattern.compile("\\((.+)\\)");
			for(StatusmonitoritemInfo row : statusmonotoritemInfoList) {
				SummaryListDto summaryListDto = new SummaryListDto();
				summaryListDto.columnNames = new ArrayList<String>();
				summaryListDto.columnValues = new ArrayList<List<String>>();

				String attrId = "" ;
				String attrName = "" ;
				String func = "";
				int idx = row.getCalculation().indexOf("(");
				func = row.getCalculation().substring(0, idx);
				Matcher matcher = pattern.matcher(row.getCalculation());
				if (matcher.find()) {
					attrId =  matcher.group(1);
				}
				
				try {
					List<AttrInfo> attrInfos = mapService.getAttrInfoFromTablamasterId(row.getTablemasterInfo().getId().toString());
					for (AttrInfo attrInfo : attrInfos) {
						if(attrInfo.attrId.equals(attrId)) {
							attrName = attrInfo.name;
							break;
						}
					}
				}catch(Exception e) {
					e.printStackTrace();
					logger.error("localgovermentid : "+loginDataDto.getLocalgovinfoid()+", groupid : "+loginDataDto.getGroupid(),e);
					
				}
				
				Map<String,String> attrNameMap = new HashMap<String,String>();
				attrNameMap.put(attrId, attrName);
				SummaryListDto.Calc calc = SummaryListDto.Calc.parse(row.getCalculation(), attrNameMap);
				if(calc!=null) {
					summaryListDto.calcs.add(calc);
				}
				ListDto listDto = statusmonitorService.createListDto(row.getTablemasterInfo().getId(), attrId, attrName, false, timeParam);
				String localgovName = loginDataDto.getLocalgovInfo().prefcode + loginDataDto.getLocalgovInfo().citycode;
				summaryListDto.addList("", localgovName, listDto);
				// 集計を実行
				summaryListDto.summary();

				JSONObject monitorItem = new JSONObject();
				monitorItem.put("func", attrName + "(" + SummaryListDto.Calc.getFunctionName(func, lang) +")");
				try {
					monitorItem.put("calc", summaryListDto.columnValues.get(0).get(1));
				}catch(Exception e) {
					monitorItem.put("calc", SummaryListDto.VALUE_UNDEFINED);
				}
				monitorJsons.add(monitorItem);
			}
			content.put("monitorrowitems", monitorJsons);
		}else {
			json.put("message", lang.__("No status item info settings."));
		}
		
		// 集計完了時刻を更新
		String execTimeStr = new SimpleDateFormat(lang.__("MMM.d,yyyy 'at' HH:MM"), lang.getLocale()).format(viewTime);
		content.put("lastupdate", execTimeStr);

		json.put("content", content);
		//レスポンスへ出力
		try {
			final HttpHeaders httpHeaders = new HttpHeaders();
			httpHeaders.setContentType(MediaType.APPLICATION_JSON_UTF8);
			return new ResponseEntity<String>(json.toString(), httpHeaders, HttpStatus.OK);
		}catch(Exception e) {
			e.printStackTrace();
			logger.error("localgovermentid : "+loginDataDto.getLocalgovinfoid()+", groupid : "+loginDataDto.getGroupid(),e);
		}

		return null;
	}
}
