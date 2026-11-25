package jp.ecom_plat.saigaitask.service.db;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import jakarta.annotation.Generated;

import org.apache.commons.lang3.StringUtils;
import org.seasar.extension.jdbc.OrderByItem;
import org.seasar.extension.jdbc.OrderByItem.OrderingSpec;
import org.seasar.extension.jdbc.name.PropertyName;

import jp.ecom_plat.saigaitask.entity.db.CkanpresetdataInfo;
import jp.ecom_plat.saigaitask.service.AbstractService;

import static jp.ecom_plat.saigaitask.entity.Names.ckanpresetdataInfo;
import static jp.ecom_plat.saigaitask.util.Constants.ASC;
import static jp.ecom_plat.saigaitask.util.Constants.DESC;
import static jp.ecom_plat.saigaitask.util.Constants.NON_LIMIT;
import static jp.ecom_plat.saigaitask.util.Constants.NON_SELECT_OFFSET;
import static org.seasar.extension.jdbc.operation.Operations.*;

/**
 * {@link CkanpresetdataInfo}のサービスクラスです。
 * 
 */
@org.springframework.stereotype.Repository
public class CkanpresetdataInfoService extends AbstractService<CkanpresetdataInfo> {
	/**
	 * IDで検索
	 * @param ID
	 * @return IDに対応唯一のレコード
	 */
	public CkanpresetdataInfo findById(Long id) {
		return select().id(id).getSingleResult();
	}

	/**
	 * ckanmetadatadefaultinfoidをキーに、CKANプリセットデータ情報を取得
	 * @param ckanmetadatadefaultinfoid:
	 * @return : CKANプリセットデータ情報リスト
	 */
	public List<CkanpresetdataInfo> findByCkanmetadatadefaultinfoid(Long ckanmetadatadefaultinfoid) {
		return select()
				.innerJoin(ckanpresetdataInfo().ckanmetadatadefaultinfoid())
				.where(
					eq(ckanpresetdataInfo().ckanmetadatadefaultinfoid(), ckanmetadatadefaultinfoid)
				).getResultList();
	}

	/**
	 * 検索条件に従い検索し、検索結果件数を取得する。
	 * @param conditions 検索条件マップ
	 * @return 検索結果件数
	 */
	public int getCount(Map<String, Object> conditions) {
		return (int)select()
			.innerJoin(ckanpresetdataInfo().ckanmetadatadefaultInfo())
			.where(conditions)
			.getCount();
	}

	/**
	 * 検索条件に従い検索し、結果一覧を取得する。ソート、ページング対応版。
	 * @param conditions 検索条件マップ
	 * @param sortName ソート項目名
	 * @param sortOrder ソート順（昇順 or 降順）
	 * @param limit 取得件数
	 * @param offset 取得開始位置
	 * @return 検索結果
	 */
	public List<CkanpresetdataInfo> findByCondition(Map<String, Object> conditions, String sortName, String sortOrder, Integer limit, Integer offset) {
		//ページャー条件
		if(limit == null) {limit = NON_LIMIT;}
		if(offset == null) {offset = NON_SELECT_OFFSET;}

		//ソート条件
		//第１ソートキー：画面での指定。指定のない場合、表示順カラムがあれば表示順、なければid。
		//第２ソートキー：第１ソートキーがidならばなし、idでなければid。
		if(StringUtils.isEmpty(sortName)) {
			sortName = ckanpresetdataInfo().id().toString();
		}
		if(StringUtils.isEmpty(sortOrder)) {
			sortOrder = ASC;
		}
		List<OrderByItem> orderByItemList = new ArrayList<OrderByItem>();
		orderByItemList.add(new OrderByItem(sortName, DESC.equals(sortOrder.toUpperCase())?OrderingSpec.DESC:OrderingSpec.ASC));
		if(!ckanpresetdataInfo().id().toString().equals(sortName)){
			orderByItemList.add(new OrderByItem(ckanpresetdataInfo().id(), OrderingSpec.ASC));
		}
		OrderByItem[] orderByItems = orderByItemList.toArray(new OrderByItem[0]);

		return select()
			.innerJoin(ckanpresetdataInfo().ckanmetadatadefaultInfo())
			.leftOuterJoin(ckanpresetdataInfo().tablemasterInfo())
			.where(conditions)
			.orderBy(orderByItems)
			.limit(limit)
			.offset(offset)
			.getResultList();
	}


	/**
	 * 更新対象外の項目を指定して更新する。
	 * @param entity 更新対象データ
	 * @param excludes 更新対象外プロパティ配列
	 * @return
	*/
	public int update(CkanpresetdataInfo entity, PropertyName<?>[] excludes) {
		if(excludes != null){
			return jdbcManager
				.update(entity)
				.excludes(excludes)
				.execute();
		}else{
			return jdbcManager
				.update(entity)
				.execute();
		}
	}
}