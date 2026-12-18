package jp.ecom_plat.saigaitask.service.db;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.seasar.extension.jdbc.OrderByItem;
import org.seasar.extension.jdbc.OrderByItem.OrderingSpec;
import org.seasar.extension.jdbc.name.PropertyName;
import static org.seasar.extension.jdbc.operation.Operations.asc;
import static org.seasar.extension.jdbc.operation.Operations.eq;

import jp.ecom_plat.saigaitask.entity.db.AipromptmngInfo;
import jp.ecom_plat.saigaitask.service.AbstractService;

import static jp.ecom_plat.saigaitask.entity.Names.*;
import static jp.ecom_plat.saigaitask.util.Constants.*;

@org.springframework.stereotype.Repository
public class AipromptmngInfoService extends AbstractService<AipromptmngInfo> {

	public AipromptmngInfo findById(Long id) {
		return select().id(id).getSingleResult();
	}

	/**
	 * 検索条件に従い検索し、検索結果件数を取得する。
	 * @param conditions 検索条件マップ
	 * @return 検索結果件数
	 */
	public int getCount(Map<String, Object> conditions) {
		return (int)select()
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
	public List<AipromptmngInfo> findByCondition(Map<String, Object> conditions, String sortName, String sortOrder, Integer limit, Integer offset) {
		//ページャー条件
		if(limit == null) {limit = NON_LIMIT;}
		if(offset == null) {offset = NON_SELECT_OFFSET;}

		//ソート条件
		//第１ソートキー：画面での指定。指定のない場合、表示順カラムがあれば表示順、なければid。
		//第２ソートキー：第１ソートキーがidならばなし、idでなければid。
		if(StringUtils.isEmpty(sortName)) {
			sortName = toolboxtypeMaster().disporder().toString();
		}
		if(StringUtils.isEmpty(sortOrder)) {
			sortOrder = ASC;
		}
		List<OrderByItem> orderByItemList = new ArrayList<OrderByItem>();
		orderByItemList.add(new OrderByItem(sortName, DESC.equals(sortOrder.toUpperCase())?OrderingSpec.DESC:OrderingSpec.ASC));
		if(!toolboxtypeMaster().id().toString().equals(sortName)){
			orderByItemList.add(new OrderByItem(toolboxtypeMaster().id(), OrderingSpec.ASC));
		}
		OrderByItem[] orderByItems = orderByItemList.toArray(new OrderByItem[0]);

		return select()
				.where(conditions)
				.orderBy(orderByItems)
				.limit(limit)
				.offset(offset)
				.getResultList();
	}

	/**
	 * 表示順最大値を取得
	 * @param conditions 検索条件マップ
	 * @return 表示順の最大値
	 */
	public int getLargestDisporder(Map<String, Object> conditions) {
		conditions.put(toolboxtypeMaster().disporder().toString()+"_IS_NOT_NULL", Boolean.TRUE);
		List<AipromptmngInfo> list = findByCondition(conditions, toolboxtypeMaster().disporder().toString(), DESC, NON_LIMIT, NON_SELECT_OFFSET);

		if (list.size() == 0){
			return 0;
		}else{
			return list.get(0).disporder;
		}
	}

	/**
	 * 更新対象外の項目を指定して更新する。
	 * @param entity 更新対象データ
	 * @param excludes 更新対象外プロパティ配列
	 * @return
	 */
	public int update(AipromptmngInfo entity, PropertyName<?>[] excludes) {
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

	/**
	 * 種別で検索
	 * 
	 * @param type 種別
	 * @param localgovinfoid 地方自治体ID
	 * @return AIプロンプト管理情報リスト
	 */
	public AipromptmngInfo findByType(Integer type, long localgovinfoid) {
		return selectNotDeleted()
				.where(eq(aipromptmngInfo().type(), type), eq(aipromptmngInfo().localgovinfoid(), localgovinfoid) ,eq(aipromptmngInfo().valid(), true))
				.orderBy(asc(aipromptmngInfo().disporder()))
				.limit(1)
				.getSingleResult();
	}
}
