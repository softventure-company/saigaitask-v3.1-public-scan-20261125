package jp.ecom_plat.saigaitask.service.menuwizard;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.annotation.Resource;

import org.apache.commons.lang3.StringUtils;
import org.seasar.framework.beans.util.BeanMap;

import jp.ecom_plat.map.db.ExMapDB;
import jp.ecom_plat.saigaitask.entity.Names;
import jp.ecom_plat.saigaitask.entity.db.AlarmdefaultgroupInfo;
import jp.ecom_plat.saigaitask.entity.db.FilterInfo;
import jp.ecom_plat.saigaitask.entity.db.MapbaselayerInfo;
import jp.ecom_plat.saigaitask.entity.db.MapkmllayerInfo;
import jp.ecom_plat.saigaitask.entity.db.MaplayerInfo;
import jp.ecom_plat.saigaitask.entity.db.MaplayerattrInfo;
import jp.ecom_plat.saigaitask.entity.db.MapreferencelayerInfo;
import jp.ecom_plat.saigaitask.entity.db.MenuInfo;
import jp.ecom_plat.saigaitask.entity.db.MenuloginInfo;
import jp.ecom_plat.saigaitask.entity.db.MenumapInfo;
import jp.ecom_plat.saigaitask.entity.db.MenuprocessInfo;
import jp.ecom_plat.saigaitask.entity.db.MenutableInfo;
import jp.ecom_plat.saigaitask.entity.db.MenutaskInfo;
import jp.ecom_plat.saigaitask.entity.db.MenutaskmenuInfo;
import jp.ecom_plat.saigaitask.entity.db.MenutasktypeInfo;
import jp.ecom_plat.saigaitask.entity.db.NoticedefaultInfo;
import jp.ecom_plat.saigaitask.entity.db.NoticedefaultgroupInfo;
import jp.ecom_plat.saigaitask.entity.db.PagemenubuttonInfo;
import jp.ecom_plat.saigaitask.entity.db.TablelistcolumnInfo;
import jp.ecom_plat.saigaitask.entity.db.TablelistkarteInfo;
import jp.ecom_plat.saigaitask.entity.db.TablemasterInfo;
import jp.ecom_plat.saigaitask.entity.db.TablerowstyleInfo;
import jp.ecom_plat.saigaitask.entity.db.TemplatemenumanageData;
import jp.ecom_plat.saigaitask.entity.db.TrackmapInfo;
import jp.ecom_plat.saigaitask.entity.db.TracktableInfo;
import jp.ecom_plat.saigaitask.entity.names.MenutasktypeInfoNames;
import jp.ecom_plat.saigaitask.service.AbstractService;
import jp.ecom_plat.saigaitask.service.DeleteCascadeResult;
import jp.ecom_plat.saigaitask.service.db.AlarmdefaultgroupInfoService;
import jp.ecom_plat.saigaitask.service.db.FilterInfoService;
import jp.ecom_plat.saigaitask.service.db.MapbaselayerInfoService;
import jp.ecom_plat.saigaitask.service.db.MapkmllayerInfoService;
import jp.ecom_plat.saigaitask.service.db.MaplayerInfoService;
import jp.ecom_plat.saigaitask.service.db.MaplayerattrInfoService;
import jp.ecom_plat.saigaitask.service.db.MapreferencelayerInfoService;
import jp.ecom_plat.saigaitask.service.db.MenuInfoService;
import jp.ecom_plat.saigaitask.service.db.MenuloginInfoService;
import jp.ecom_plat.saigaitask.service.db.MenumapInfoService;
import jp.ecom_plat.saigaitask.service.db.MenuprocessInfoService;
import jp.ecom_plat.saigaitask.service.db.MenutableInfoService;
import jp.ecom_plat.saigaitask.service.db.MenutaskInfoService;
import jp.ecom_plat.saigaitask.service.db.MenutaskmenuInfoService;
import jp.ecom_plat.saigaitask.service.db.MenutasktypeInfoService;
import jp.ecom_plat.saigaitask.service.db.NoticedefaultInfoService;
import jp.ecom_plat.saigaitask.service.db.NoticedefaultgroupInfoService;
import jp.ecom_plat.saigaitask.service.db.PagemenubuttonInfoService;
import jp.ecom_plat.saigaitask.service.db.TablelistcolumnInfoService;
import jp.ecom_plat.saigaitask.service.db.TablelistkarteInfoService;
import jp.ecom_plat.saigaitask.service.db.TablemasterInfoService;
import jp.ecom_plat.saigaitask.service.db.TablerowstyleInfoService;
import jp.ecom_plat.saigaitask.service.db.TemplatemenumanageDataService;
import jp.ecom_plat.saigaitask.service.db.TrackmapInfoService;
import jp.ecom_plat.saigaitask.service.db.TracktableInfoService;
import jp.ecom_plat.saigaitask.service.ecommap.LayerService;
import jp.ecom_plat.saigaitask.util.Constants;
import org.json.JSONObject;

import org.springframework.beans.BeanUtils;

@org.springframework.stereotype.Service
public class MenuwizardService extends AbstractService<MenuwizardService>{

	@Resource
	private FilterInfoService filterInfoService;

	@Resource
	private TablemasterInfoService tablemasterInfoService;

	@Resource
	private MenuloginInfoService menuloginInfoService;

	@Resource
	private LayerService layerService;

	@Resource
	private TrackmapInfoService trackmapInfoService;

	@Resource
	private MenutasktypeInfoService menutasktypeInfoService;

	@Resource
	private MenumapInfoService menumapInfoService;

	@Resource
	private MenuInfoService menuInfoService;

	@Resource
	private MenuprocessInfoService menuprocessInfoService;

	@Resource
	private MenutaskInfoService menutaskInfoService;

	@Resource
	private MenutaskmenuInfoService menutaskmenuInfoService;

	@Resource
	private MenutableInfoService menutableInfoService;

	@Resource
	private TablelistcolumnInfoService tablelistcolumnInfoService;

	@Resource
	private TablelistkarteInfoService tablelistkarteInfoService;

	@Resource
	private TablerowstyleInfoService tablerowstyleInfoService;

	@Resource
	private MapbaselayerInfoService mapbaselayerInfoService;

	@Resource
	private MaplayerInfoService maplayerInfoService;

	@Resource
	private MaplayerattrInfoService maplayerattrInfoService;

	@Resource
	private MapkmllayerInfoService mapkmllayerInfoService;

	@Resource
	private PagemenubuttonInfoService pagemenubuttonInfoService;

	@Resource
	private MapreferencelayerInfoService mapreferencelayerInfoService;

	@Resource
	private NoticedefaultInfoService noticedefaultInfoService;

	@Resource
	private NoticedefaultgroupInfoService noticedefaultgroupInfoService;

	@Resource
	private AlarmdefaultgroupInfoService alarmdefaultgroupInfoService;

	@Resource
	private TemplatemenumanageDataService templatemenumanageDataService;

	@Resource
	protected TracktableInfoService tracktableInfoService;

	/**
	 * テンプレートからメニューをコピーして追加し、対応するレイヤを作成する
	 * @param localgovinfoId
	 * @param groupinfoid
	 * @param mastermapInfoId
	 * @param masterMapId
	 * @param trackmapInfoId
	 * @param trackDataId
	 * @param ecomUser
	 * @param name
	 * @return JSONObject
	 * @throws Exception
	 */
	public JSONObject createTemplateMenu(Long localgovinfoId, Long groupinfoid, Long mastermapInfoId, Long masterMapId, Long trackmapInfoId, Long trackDataId, String ecomUser, String name) throws Exception{

		String baseLayerId = "";
		String newLayerId = "";
		JSONObject retJson = new JSONObject();

		// テンプレートベースレイヤ取得
		BeanMap tablemasterInfoConditions = new BeanMap();
		tablemasterInfoConditions.put(Names.tablemasterInfo().mapmasterinfoid().toString(), mastermapInfoId);
		tablemasterInfoConditions.put(Names.tablemasterInfo().deleted().toString(), false);
		tablemasterInfoConditions.put(Names.tablemasterInfo().name().toString(), Constants.TABLEMASTERINFO_TEMPLATEBASELAYER_NAME());
		List<TablemasterInfo> tablemasterInfoList = tablemasterInfoService.findByCondition(tablemasterInfoConditions);
		if(tablemasterInfoList == null || tablemasterInfoList.isEmpty()) {
			retJson.put("errormessage", Constants.MENUWIZARDSERVICE_EM_NO_TEMPLATEBASELAYER);
			return retJson;
		}else {
			baseLayerId = tablemasterInfoList.get(0).layerid;
		}

		// タスク種別にテンプレートの親があるか確認
		MenutasktypeInfo baseMenutasktypeInfo = null;
		BeanMap menutasktypeInfoConditions = new BeanMap();
		BeanMap subConditions = new BeanMap();
		menutasktypeInfoConditions.put(Names.menutasktypeInfo().localgovinfoid().toString(), localgovinfoId);
		menutasktypeInfoConditions.put(Names.menutasktypeInfo().deleted().toString(), false);
		List<MenutasktypeInfo> tempMenutasktypeInfoList = menutasktypeInfoService.findByCondition(
				menutasktypeInfoConditions,
				MenutasktypeInfoNames.disporder().toString(),
				Constants.ASC,
				null,
				null,
				Constants.MENUTASKTYPE_TEMPLATE_PARENT);

		if (tempMenutasktypeInfoList == null ||  tempMenutasktypeInfoList.isEmpty()) {
			retJson.put("errormessage", Constants.MENUWIZARDSERVICE_EM_NO_TEMPLATEPARENT);
			return retJson;
		}else {
			baseMenutasktypeInfo = tempMenutasktypeInfoList.get(0);
		}

		try {
			// レイヤを別名で複製する
			TrackmapInfo trackmapInfo = trackmapInfoService.findById(trackmapInfoId);
			newLayerId = layerService.cloneMapLayer(masterMapId, trackmapInfo.mapid, baseLayerId, ecomUser, TablemasterInfo.COPY_NOFEATURE, name);

		}catch(Exception e) {
			logger.error(loginDataDto.logInfo(), e);
			if(! StringUtils.isEmpty(newLayerId)) {
				try {
					ExMapDB.deleteLayerInfo(layerService.getLayerInfo(newLayerId));
				} catch(Exception e2) {
					logger.error(loginDataDto.logInfo(), e);
				}
			}
			retJson.put("errormessage", e.getMessage());
			return retJson;
		}

		try {
			// テーブルマスター情報を複製する
			TablemasterInfo baseTableMasterInfo = tablemasterInfoService.findByLayerId(baseLayerId);
			TablemasterInfo newTableMasterInfo = new TablemasterInfo();
			BeanUtils.copyProperties(baseTableMasterInfo, newTableMasterInfo);
			newTableMasterInfo.id = null;
			newTableMasterInfo.layerid = newLayerId;
			newTableMasterInfo.tablename = newLayerId;
			newTableMasterInfo.name = name;
			tablemasterInfoService.insert(newTableMasterInfo);

			// 記録テーブル情報を複製する
			TracktableInfo baseTracktableInfo = tracktableInfoService.findByTablemasterInfoIdAndTrackDataId(baseTableMasterInfo.id, trackDataId);
			// 存在しない場合はテーブルマスター情報から複製
			if(baseTracktableInfo == null) {
				baseTracktableInfo = new TracktableInfo();
				baseTracktableInfo.layerid = baseTableMasterInfo.layerid;
				baseTracktableInfo.tablemasterinfoid = baseTableMasterInfo.id;
				baseTracktableInfo.tablename = baseTableMasterInfo.tablename;
				baseTracktableInfo.trackmapinfoid = trackmapInfoId;
				tracktableInfoService.insert(baseTracktableInfo);
			}
			TracktableInfo newTracktableInfo = new TracktableInfo();
			BeanUtils.copyProperties(baseTracktableInfo, newTracktableInfo);
			newTracktableInfo.id = null;
			newTracktableInfo.tablemasterinfoid = newTableMasterInfo.id;
			newTracktableInfo.layerid = newLayerId;
			newTracktableInfo.tablename = newLayerId;
			tracktableInfoService.insert(newTracktableInfo);

			// タスク種別以下をテンプレートから複製
			List<Long> createdMenuInfoIds = new ArrayList<Long>();
			MenutasktypeInfo newMenutasktypeInfo = null;
			newMenutasktypeInfo = new MenutasktypeInfo();
			BeanUtils.copyProperties(baseMenutasktypeInfo, newMenutasktypeInfo);
			newMenutasktypeInfo.id = null;
			newMenutasktypeInfo.template = Constants.MENUTASKTYPE_TEMPLATE_CHILD;
			newMenutasktypeInfo.name = name;
			BeanMap maxDisporderConditions = new BeanMap();
			newMenutasktypeInfo.disporder = menutasktypeInfoService.getLargestDisporder(maxDisporderConditions, Constants.MENUTASKTYPE_TEMPLATE_ALL) + 1;
			menutasktypeInfoService.insert(newMenutasktypeInfo);

			// メニュー情報
			List<MenuInfo> menuInfoList = menuInfoService.findByMenutasktypeinfoid(baseMenutasktypeInfo.id);
			for(MenuInfo baseMenuInfo : menuInfoList) {
				MenuInfo newMenuInfo = new MenuInfo();
				BeanUtils.copyProperties(baseMenuInfo, newMenuInfo);
				newMenuInfo.id = null;
				newMenuInfo.menutasktypeinfoid = newMenutasktypeInfo.id;
				menuInfoService.insert(newMenuInfo);
				createdMenuInfoIds.add(newMenuInfo.id);

				// メニューテーブル情報
				List<MenutableInfo> menuInfomenutableInfoListList = menutableInfoService.findByMenuInfoId(baseMenuInfo.id);
				for(MenutableInfo baseMenutableInfo : menuInfomenutableInfoListList) {
					MenutableInfo newMenuTableInfo = new MenutableInfo();
					BeanUtils.copyProperties(baseMenutableInfo, newMenuTableInfo);
					newMenuTableInfo.id = null;
					newMenuTableInfo.menuinfoid = newMenuInfo.id;
					newMenuTableInfo.tablemasterinfoid = newTableMasterInfo.id;
					menutableInfoService.insert(newMenuTableInfo);

					// テーブルリスト項目情報
					List<TablelistcolumnInfo> tablelistcolumnInfoList = tablelistcolumnInfoService.findByMenutableInfoId(baseMenutableInfo.id);
					for(TablelistcolumnInfo baseTablelistcolumnInfo : tablelistcolumnInfoList) {
						TablelistcolumnInfo newTablelistcolumnInfo = new TablelistcolumnInfo();
						BeanUtils.copyProperties(baseTablelistcolumnInfo, newTablelistcolumnInfo);
						newTablelistcolumnInfo.id = null;
						newTablelistcolumnInfo.menutableinfoid = newMenuTableInfo.id;
						tablelistcolumnInfoService.insert(newTablelistcolumnInfo);

						// 属性行スタイル情報
						List<TablerowstyleInfo> tablerowstyleInfoList = tablerowstyleInfoService.findByTablelistcolumnInfoId(baseTablelistcolumnInfo.id);
						for(TablerowstyleInfo baseTablerowstyleInfo : tablerowstyleInfoList) {
							TablerowstyleInfo newTablerowstyleInfo = new TablerowstyleInfo();
							BeanUtils.copyProperties(baseTablerowstyleInfo, newTablerowstyleInfo);
							newTablerowstyleInfo.id = null;
							newTablerowstyleInfo.tablelistcolumninfoid = newTablelistcolumnInfo.id;
							tablerowstyleInfoService.insert(newTablerowstyleInfo);
						}
					}

					// テーブルリストカルテ情報
					List<TablelistkarteInfo> tablelistkarteInfoList = tablelistkarteInfoService.findByMenutableInfoId(baseMenutableInfo.id);
					for(TablelistkarteInfo baseTablelistkarteInfo : tablelistkarteInfoList) {
						TablelistkarteInfo newTablelistkarteInfo = new TablelistkarteInfo();
						BeanUtils.copyProperties(baseTablelistkarteInfo, newTablelistkarteInfo);
						newTablelistkarteInfo.id = null;
						newTablelistkarteInfo.menutableinfoid = newMenuTableInfo.id;
						tablelistkarteInfoService.insert(newTablelistkarteInfo);
					}
				}


				// フィルター情報
				List<FilterInfo> filterInfoList = filterInfoService.findByMenuid(baseMenuInfo.id);
				for(FilterInfo baseFilterInfo :  filterInfoList ) {
					FilterInfo newFilterInfo = new FilterInfo();
					BeanUtils.copyProperties(baseFilterInfo, newFilterInfo);
					newFilterInfo.id = null;
					newFilterInfo.menuinfoid = newMenuInfo.id;
					filterInfoService.insert(newFilterInfo);

				}

				// ページボタン表示情報
				List<PagemenubuttonInfo> pagemenubuttonInfoList = pagemenubuttonInfoService.findByMenuInfoId(baseMenuInfo.id);
				for(PagemenubuttonInfo basePagemenubuttonInfo :  pagemenubuttonInfoList ) {
					PagemenubuttonInfo newPagemenubuttonInfo = new PagemenubuttonInfo();
					BeanUtils.copyProperties(basePagemenubuttonInfo, newPagemenubuttonInfo);
					newPagemenubuttonInfo.id = null;
					newPagemenubuttonInfo.menuinfoid = newMenuInfo.id;
					pagemenubuttonInfoService.insert(newPagemenubuttonInfo);

				}

				// 地図レイヤ情報
				List<MaplayerInfo> maplayerInfoList = maplayerInfoService.findByMenuid(baseMenuInfo.id, trackDataId);
				for(MaplayerInfo baseMaplayerInfo : maplayerInfoList ) {
					MaplayerInfo newMaplayerInfo = new MaplayerInfo();
					BeanUtils.copyProperties(baseMaplayerInfo, newMaplayerInfo);
					newMaplayerInfo.id = null;
					newMaplayerInfo.menuinfoid = newMenuInfo.id;
					// 編集・追加が可能で無ければテンプレートベースレイヤ以外のレイヤを追加する
					if(baseMaplayerInfo.addable || baseMaplayerInfo.editable || (baseMaplayerInfo.tablemasterinfoid.equals(baseTableMasterInfo.getId()))) {
						newMaplayerInfo.tablemasterinfoid = newTableMasterInfo.id;
					}
					maplayerInfoService.insert(newMaplayerInfo);

					// 地図レイヤ属性情報
					for(MaplayerattrInfo baseMaplayerattrInfo : baseMaplayerInfo.maplayerattrInfos ) {
						MaplayerattrInfo newMaplayerattrInfo = new MaplayerattrInfo();
						BeanUtils.copyProperties(baseMaplayerattrInfo, newMaplayerattrInfo);
						newMaplayerattrInfo.id = null;
						newMaplayerattrInfo.maplayerinfoid = newMaplayerInfo.id;
						maplayerattrInfoService.insert(newMaplayerattrInfo);
					}
				}

				// 地図KMLレイヤ情報
				List<MapkmllayerInfo> mapkmllayerInfoList = mapkmllayerInfoService.findByMenuid(baseMenuInfo.id);
				for(MapkmllayerInfo baseMapkmllayerInfo : mapkmllayerInfoList ) {
					MapkmllayerInfo newMapkmllayerInfo = new MapkmllayerInfo();
					BeanUtils.copyProperties(baseMapkmllayerInfo, newMapkmllayerInfo);
					newMapkmllayerInfo.id = null;
					newMapkmllayerInfo.menuinfoid = newMenuInfo.id;
					mapkmllayerInfoService.insert(newMapkmllayerInfo);

				}

				// 地図参照レイヤ情報
				List<MapreferencelayerInfo> mapreferencelayerInfoList = mapreferencelayerInfoService.findByMenuid(baseMenuInfo.id);
				for(MapreferencelayerInfo baseMapreferencelayerInfo : mapreferencelayerInfoList ) {
					MapreferencelayerInfo newMapreferencelayerInfo = new MapreferencelayerInfo();
					BeanUtils.copyProperties(baseMapreferencelayerInfo, newMapreferencelayerInfo);
					newMapreferencelayerInfo.id = null;
					newMapreferencelayerInfo.menuinfoid = newMenuInfo.id;
					mapreferencelayerInfoService.insert(newMapreferencelayerInfo);

				}

				// 地図ベースレイヤ情報
				List<MapbaselayerInfo> mapbaselayerInfoList = mapbaselayerInfoService.findByMenuid(baseMenuInfo.id);
				for(MapbaselayerInfo baseMapbaselayerInfo : mapbaselayerInfoList ) {
					MapbaselayerInfo newMapbaselayerInfo = new MapbaselayerInfo();
					BeanUtils.copyProperties(baseMapbaselayerInfo, newMapbaselayerInfo);
					newMapbaselayerInfo.id = null;
					newMapbaselayerInfo.menuinfoid = newMenuInfo.id;
					mapbaselayerInfoService.insert(newMapbaselayerInfo);
				}

				// メニュー地図情報
				subConditions.clear();
				subConditions.put(Names.menumapInfo().menuinfoid().toString(), baseMenuInfo.id);
				List<MenumapInfo> menumapInfoList = menumapInfoService.findByCondition(subConditions);
				for(MenumapInfo baseMenumapInfo : menumapInfoList ) {
					MenumapInfo newMenumapInfo = new MenumapInfo();
					BeanUtils.copyProperties(baseMenumapInfo, newMenumapInfo);
					newMenumapInfo.id = null;
					newMenumapInfo.menuinfoid = newMenuInfo.id;
					menumapInfoService.insert(newMenumapInfo);
				}

				// 通知デフォルト情報
				subConditions.clear();
				subConditions.put(Names.noticedefaultInfo().menuinfoid().toString(), baseMenuInfo.id);
				List<NoticedefaultInfo> noticedefaultInfoList = noticedefaultInfoService.findByCondition(subConditions);
				for(NoticedefaultInfo baseNoticedefaultInfo : noticedefaultInfoList ) {
					NoticedefaultInfo newNoticedefaultInfo = new NoticedefaultInfo();
					BeanUtils.copyProperties(baseNoticedefaultInfo, newNoticedefaultInfo);
					newNoticedefaultInfo.id = null;
					newNoticedefaultInfo.menuinfoid = newMenuInfo.id;
					noticedefaultInfoService.insert(newNoticedefaultInfo);

					// 通知デフォルトグループ情報
					subConditions.clear();
					subConditions.put(Names.noticedefaultgroupInfo().noticedefaultinfoid().toString(), baseNoticedefaultInfo.id);
					List<NoticedefaultgroupInfo> noticedefaultgroupInfoList = noticedefaultgroupInfoService.findByCondition(subConditions);
					for(NoticedefaultgroupInfo baseNoticedefaultgroupInfo : noticedefaultgroupInfoList ) {
						NoticedefaultgroupInfo newNoticedefaultgroupInfo = new NoticedefaultgroupInfo();
						BeanUtils.copyProperties(baseNoticedefaultgroupInfo, newNoticedefaultgroupInfo);
						newNoticedefaultgroupInfo.id = null;
						newNoticedefaultgroupInfo.noticedefaultinfoid = newNoticedefaultInfo.id;
						noticedefaultgroupInfoService.insert(newNoticedefaultgroupInfo);
					}

					// アラームデフォルトグループ情報
					subConditions.clear();
					subConditions.put(Names.alarmdefaultgroupInfo().noticedefaultinfoid().toString(), baseNoticedefaultInfo.id);
					List<AlarmdefaultgroupInfo> alarmdefaultgroupInfoList = alarmdefaultgroupInfoService.findByCondition(subConditions);
					for(AlarmdefaultgroupInfo baseAlarmdefaultgroupInfo : alarmdefaultgroupInfoList ) {
						AlarmdefaultgroupInfo newAlarmdefaultgroupInfo = new AlarmdefaultgroupInfo();
						BeanUtils.copyProperties(baseAlarmdefaultgroupInfo, newAlarmdefaultgroupInfo);
						newAlarmdefaultgroupInfo.id = null;
						newAlarmdefaultgroupInfo.noticedefaultinfoid = newNoticedefaultInfo.id;
						alarmdefaultgroupInfoService.insert(newAlarmdefaultgroupInfo);
					}
				}
			}

			// 全ての班のメニュー設定情報を取得
			List<MenuloginInfo> menuloginInfoList = menuloginInfoService.findByLocalgovinfoAndNotDeleted(localgovinfoId);
			for(MenuloginInfo menuloginInfo : menuloginInfoList) {

				// メニュープロセス情報
				// 名称が「追加情報」のもののみ取得
				// TODO 条件はこれでよいか？
				BeanMap menuprocessInfoConditions = new BeanMap();
				menuprocessInfoConditions.put(Names.menuprocessInfo().menulogininfoid().toString(), menuloginInfo.id);
				menuprocessInfoConditions.put(Names.menuprocessInfo().deleted().toString(), false);
				menuprocessInfoConditions.put(Names.menuprocessInfo().name().toString(), Constants.MENUPROCESSINFO_TEMPLATE_NAME());

				List<MenuprocessInfo> menuprocessInfoList = menuprocessInfoService.findByCondition(menuprocessInfoConditions);
				MenuprocessInfo menuprocessInfo;
				// 「追加情報」が存在しない場合は作成
				if(menuprocessInfoList == null || menuprocessInfoList.isEmpty()) {
					menuprocessInfo = new MenuprocessInfo();
					menuprocessInfo.deleted = false;
					maxDisporderConditions.clear();
					maxDisporderConditions.put(Names.menuprocessInfo().menulogininfoid().toString(), menuloginInfo.id);
					menuprocessInfo.disporder = menuprocessInfoService.getLargestDisporder(maxDisporderConditions) + 1;
					menuprocessInfo.important = false;
					menuprocessInfo.menulogininfoid = menuloginInfo.id;
					menuprocessInfo.name = Constants.MENUPROCESSINFO_TEMPLATE_NAME();
					menuprocessInfo.valid = true;
					menuprocessInfo.visible = true;
					menuprocessInfoService.insert(menuprocessInfo);
				}else{
					menuprocessInfo = menuprocessInfoList.get(0);
				}
				// メニュータスク情報複製
				// TODO ここもテンプレートが必要か？
				MenutaskInfo newMenuTaskInfo = new MenutaskInfo();
				newMenuTaskInfo.id = null;
				newMenuTaskInfo.menutasktypeinfoid = newMenutasktypeInfo.id;
				newMenuTaskInfo.menuprocessinfoid = menuprocessInfo.id;
				newMenuTaskInfo.name = name;
				newMenuTaskInfo.deleted = false;
				newMenuTaskInfo.important = false;
				newMenuTaskInfo.visible = true;
				newMenuTaskInfo.note = null;
				newMenuTaskInfo.valid = true;
				maxDisporderConditions.clear();
				maxDisporderConditions.put(Names.menutaskInfo().menuprocessinfoid().toString(), menuprocessInfo.id);
				newMenuTaskInfo.disporder = menutaskInfoService.getLargestDisporder(maxDisporderConditions) + 1;
				menutaskInfoService.insert(newMenuTaskInfo);
				if(menuloginInfo.groupid.equals(groupinfoid)) {
					retJson.put("menutaskinfoid", newMenuTaskInfo.id);
				}

				// タスクメニュー情報複製
				int newMenutaskmenuInfoDisporder = 1;
				for(Long newMenuInfoId : createdMenuInfoIds) {
					MenutaskmenuInfo newMenutaskmenuInfo = new MenutaskmenuInfo();
					newMenutaskmenuInfo.id = null;
					newMenutaskmenuInfo.menuinfoid = newMenuInfoId;
					newMenutaskmenuInfo.menutaskinfoid = newMenuTaskInfo.id;
					newMenutaskmenuInfo.important = false;
					newMenutaskmenuInfo.disporder = newMenutaskmenuInfoDisporder;
					menutaskmenuInfoService.insert(newMenutaskmenuInfo);
					newMenutaskmenuInfoDisporder++;
				}
			}

			// テンプレート管理テーブルに追加
			TemplatemenumanageData templatemenumanageData = new TemplatemenumanageData();
			templatemenumanageData.localgovinfoid = localgovinfoId;
			templatemenumanageData.menutasktypeinfoid = newMenutasktypeInfo.id;
			templatemenumanageData.trackdataid = trackDataId;
			templatemenumanageDataService.insert(templatemenumanageData);

		}catch(Exception e) {
			logger.error(loginDataDto.logInfo(), e);
			retJson.put("errormessage", e.getMessage());

			if(! StringUtils.isEmpty(newLayerId)) {
				try {
					ExMapDB.deleteLayerInfo(layerService.getLayerInfo(newLayerId));
				}catch(Exception e2){
					logger.error(loginDataDto.logInfo(), e2);
				}
			}
//			throw e;
		}

		return retJson;
	}

	/**
	 * テンプレートから追加したメニューとレイヤを削除する
	 * @param localgovinfoId
	 * @param mastermapInfoId
	 * @param masterMapId
	 * @param trackmapInfoId
	 * @param trackDataId
	 * @param ecomUser
	 * @param name
	 * @param menutaskInfoId
	 * @return
	 * @throws Exception
	 */
	public String deleteTemplateMenu(Long localgovinfoId, Long mastermapInfoId, Long masterMapId, Long trackmapInfoId, Long trackDataId, String ecomUser, String name, Long menutaskInfoId) throws Exception{
		String errorMessage = "";

		MenutaskInfo baseMenutaskInfo = menutaskInfoService.findById(menutaskInfoId);
		MenutasktypeInfo menutasktypeInfo = menutasktypeInfoService.findById(baseMenutaskInfo.menutasktypeinfoid);
		if(!menutasktypeInfo.template.equals(Constants.MENUTASKTYPE_TEMPLATE_CHILD) ) {
			return Constants.MENUWIZARDSERVICE_EM_NO_TEMPLATECHILD;
		}else {
			try {
		        BeanMap menutaskInfoConditions = new BeanMap();
				menutaskInfoConditions.put(Names.menutaskInfo().menutasktypeinfoid().toString(), menutasktypeInfo.id);
				menutaskInfoConditions.put(Names.menutaskInfo().deleted().toString(), false);
				List<MenutaskInfo> menutaskInfoList = menutaskInfoService.findByCondition(menutaskInfoConditions);
				for(MenutaskInfo menutaskInfo : menutaskInfoList) {
					// タスクメニュー情報削除
					List<MenutaskmenuInfo> menutaskmenuInfoList = menutaskmenuInfoService.findByMenutaskInfoId(menutaskInfo.id);
					for(MenutaskmenuInfo menutaskmenuInfo : menutaskmenuInfoList) {
						menutaskmenuInfoService.delete(menutaskmenuInfo);
					}
					// メニュータスク情報削除
					menutaskInfoService.delete(menutaskInfo);
				}

				List<MenuInfo> menuInfoList = menuInfoService.findByMenutasktypeinfoid(menutasktypeInfo.id);
//				Set<Long> tablemasterInfoIdSet = new HashSet<Long>();
				for(MenuInfo menuInfo : menuInfoList) {
//					// メニューテーブル情報からテーブルマスタ情報IDを取得
//					List<MenutableInfo> menuInfomenutableInfoListList = menutableInfoService.findByMenuInfoId(menuInfo.id);
//					for(MenutableInfo menutableInfo : menuInfomenutableInfoListList) {
//						tablemasterInfoIdSet.add(menutableInfo.tablemasterinfoid);
//					}
//					// 地図レイヤ情報からテーブルマスタ情報IDを取得
//					List<MaplayerInfo> maplayerInfoList = maplayerInfoService.findByMenuid(menuInfo.id, trackDataId);
//					for(MaplayerInfo maplayerInfo : maplayerInfoList ) {
//						// 追加・編集可能な地図レイヤ情報のレイヤのみ削除対象にする
//						if(maplayerInfo.addable || maplayerInfo.editable) {
//							tablemasterInfoIdSet.add(maplayerInfo.tablemasterinfoid);
//						}
//					}

					// メニュー情報以下の削除
					DeleteCascadeResult result = new DeleteCascadeResult(MenuInfo.class);
					menuInfoService.deleteCascade(menuInfo, result);
				}

//				Set<String> layerIdSet = new HashSet<String>();
//				// 記録テーブル情報削除
//				for(Long tablemasterInfoId : tablemasterInfoIdSet) {
//					TracktableInfo tracktableInfo = tracktableInfoService.findByTablemasterInfoIdAndTrackDataId(tablemasterInfoId, trackDataId);
//					layerIdSet.add(tracktableInfo.layerid);
//					tracktableInfoService.delete(tracktableInfo);
//				}
//
//				// テーブルマスター情報削除
//				for(Long tablemasterInfoId : tablemasterInfoIdSet) {
//					TablemasterInfo tableMasterInfo = tablemasterInfoService.findById(tablemasterInfoId);
//					layerIdSet.add(tableMasterInfo.layerid);
//
//					DeleteCascadeResult result = new DeleteCascadeResult(TablemasterInfo.class);
//					tablemasterInfoService.deleteCascade(tableMasterInfo, result);
//				}
//
//				// レイヤを削除する
//				TrackmapInfo trackmapInfo = trackmapInfoService.findById(trackmapInfoId);
//				if(trackmapInfo != null) {
//					for(String layerId : layerIdSet) {
//						layerService.deleteLayer(masterMapId, trackmapInfo.mapid, layerId);
//					}
//				}

				// テンプレート管理テーブルを削除する
				TemplatemenumanageData templatemenumanageData = templatemenumanageDataService.findByMenutasktypeInfoId(menutasktypeInfo.id);
				templatemenumanageDataService.delete(templatemenumanageData);

				// タスク種別を削除
				menutasktypeInfoService.delete(menutasktypeInfo);
			}catch(Exception e) {
				logger.error(loginDataDto.logInfo(), e);
				errorMessage = e.getMessage();
			}		}

		return errorMessage;
	}
}
