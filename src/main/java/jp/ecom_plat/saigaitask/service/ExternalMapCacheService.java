package jp.ecom_plat.saigaitask.service;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import jakarta.annotation.Resource;

import org.json.JSONObject;
import org.seasar.framework.beans.util.BeanMap;

import jp.ecom_plat.saigaitask.dto.LoginDataDto;
import jp.ecom_plat.saigaitask.entity.db.ExternalmapcacheData;
import jp.ecom_plat.saigaitask.entity.db.MenuInfo;
import jp.ecom_plat.saigaitask.entity.names.ExternalmapcacheDataNames;
import jp.ecom_plat.saigaitask.entity.names.MenuInfoNames;
import jp.ecom_plat.saigaitask.service.db.ExternalmapcacheDataService;
import jp.ecom_plat.saigaitask.service.db.ExternalmapdataInfoService;
import jp.ecom_plat.saigaitask.service.db.MenuInfoService;
import jp.ecom_plat.saigaitask.util.Config;

/**
 * 外部地図の情報を取得するサービスクラスです.
 */
@org.springframework.stereotype.Service
public class ExternalMapCacheService {
	
	@Resource
	ExternalmapcacheDataService externalmapcacheDataService;
	@Resource
	ExternalmapdataInfoService externalmapdataInfoService;
	@Resource
	MenuInfoService menuInfoService;
	@Resource
	NonWebAccessService nonWebAccessService;

	public void exec() {
		try {
			boolean useCkan = !Config.getString("CKAN_URL", "").isEmpty();

			// ClearinghouseService/CkanService が使用する loginDataDto を準備
			LoginDataDto loginDataDto = new LoginDataDto();
			loginDataDto.setUseCkan(useCkan);

			// loginDataDto を使用しているクラス
			Set<Class<?>> classSet = new HashSet<Class<?>>();
			classSet.add(CkanService.class);
			classSet.add(ClearinghouseService.class);

			// ClearinghouseService または CkanService のインスタンスを生成する
			ClearinghouseService clearinghouseService = (CkanService)nonWebAccessService.createService(
						useCkan ? CkanService.class : TableFeatureService.class, classSet, loginDataDto);
			
			// キャッシュされれている全データを削除対象に追加
			Map<Long, Set<String>> cachesDeleted = new HashMap<Long, Set<String>>();
			for (ExternalmapcacheData cache : externalmapcacheDataService.findAll()) {
				Set<String> metadataidSet = cachesDeleted.get(cache.getLocalgovinfoid());
				if (metadataidSet == null) {
					metadataidSet = new HashSet<String>();
					cachesDeleted.put(cache.getLocalgovinfoid(), metadataidSet);
				}
				metadataidSet.add(getDeleteKey(cache.getMetadataid(), cache.getCkanresourceid()));
			}

			// 組織の一覧
			Map<Boolean, Map<Long, Map<String, JSONObject>>> organizationMap = new HashMap<Boolean, Map<Long, Map<String, JSONObject>>>();
			organizationMap.put(false, new HashMap<Long, Map<String, JSONObject>>());
			organizationMap.put(true, new HashMap<Long, Map<String, JSONObject>>());

			// menu_info を検索
			BeanMap conditions = new BeanMap();
			conditions.put(MenuInfoNames.deleted().toString(), false);
			conditions.put(MenuInfoNames.valid().toString(), true);
			List<MenuInfo> menuInfoList = menuInfoService.findByConditionWithExtarnalmapdataInfo(new BeanMap());
			for (MenuInfo menuInfo : menuInfoList) {

				// 自治体ID を設定する
				Long localgovinfoid = menuInfo.getMenutasktypeInfo().getLocalgovinfoid();
		    	loginDataDto.setLocalgovinfoid(localgovinfoid);

		    	// 通常モードと訓練モードで実行
				for (boolean isTraining : new boolean[] { false, true }) {
					try {
						
						// 訓練モードと通常モードでキャッシュを共有する場合
						if (isTraining && clearinghouseService.shareTrainingMetadata())
							continue;

						// 組織の一覧を準備する
				    	if (!organizationMap.get(isTraining).containsKey(localgovinfoid)) {
//				    		organizationMap.get(isTraining).put(localgovinfoid, clearinghouseService.getOrganizationMap(isTraining));
				    		organizationMap.get(isTraining).put(localgovinfoid, new HashMap<String, JSONObject>());
				    	}
	
				    	// 外部地図レイヤを取得する
				    	clearinghouseService.getMapLayers(menuInfo.getId(), isTraining, true, cachesDeleted.get(localgovinfoid), organizationMap.get(isTraining).get(localgovinfoid));

					} catch (Exception e) {
						e.printStackTrace();
					}
				}
			}

			// 使用されていないメタデータのキャッシュを削除する
			conditions = new BeanMap();
			for (Entry<Long, Set<String>> entry : cachesDeleted.entrySet()) {
				conditions.put(ExternalmapcacheDataNames.localgovinfoid().toString(), entry.getKey());
				for (String deleteKey : entry.getValue()) {
					conditions.put(ExternalmapcacheDataNames.metadataid().toString(),  deleteKey.split(" ")[0]);
					for (ExternalmapcacheData cache : externalmapcacheDataService.findByCondition(conditions)) {
						if (getDeleteKey(cache.getMetadataid(), cache.getCkanresourceid()).equals(deleteKey)) {
							externalmapcacheDataService.delete(cache);
						}
					}
				}
			}

		} catch (Exception e) {
			// TODO 自動生成された catch ブロック
			e.printStackTrace();
		}
	}

	/**
	 * 削除対象検索用のキーを作成する
	 * @param metadataId
	 * @param ckanResourceId
	 * @return
	 */
	public String getDeleteKey(String metadataId, String ckanResourceId) {
		if (ckanResourceId == null || ckanResourceId.isEmpty()) {
			return metadataId;
		}
		else {
			return metadataId += " " + ckanResourceId;
		}
	}

}
