package jp.ecom_plat.saigaitask.service.db;

import static jp.ecom_plat.saigaitask.entity.Names.*;
import static jp.ecom_plat.saigaitask.entity.names.Sip4duploadInfoNames.*;
import static jp.ecom_plat.saigaitask.util.Constants.*;
import static org.seasar.extension.jdbc.operation.Operations.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import jakarta.annotation.Generated;

import org.apache.commons.lang3.StringUtils;
import org.seasar.extension.jdbc.OrderByItem;
import org.seasar.extension.jdbc.OrderByItem.OrderingSpec;
import org.seasar.extension.jdbc.name.PropertyName;
import org.seasar.framework.beans.util.BeanMap;

import jp.ecom_plat.saigaitask.entity.Names;
import jp.ecom_plat.saigaitask.entity.db.Sip4dinfotypeInfo;
import jp.ecom_plat.saigaitask.entity.db.Sip4dinfotypemicroInfo;
import jp.ecom_plat.saigaitask.entity.db.Sip4duploadInfo;
import jp.ecom_plat.saigaitask.entity.names.Sip4duploadInfoNames;
import jp.ecom_plat.saigaitask.service.AbstractService;
import jp.ecom_plat.saigaitask.service.DeleteCascadeResult;

/**
 * {@link Sip4duploadInfo}のサービスクラスです。
 * 
 */
@Generated(value = {"S2JDBC-Gen 2.4.48", "org.seasar.extension.jdbc.gen.internal.model.ServiceModelFactoryImpl"}, date = "2020/12/17 14:18:52")
@org.springframework.stereotype.Repository
public class Sip4duploadInfoService extends AbstractService<Sip4duploadInfo> {

    /**
     * 識別子でエンティティを検索します。
     * 
     * @param id
     *            識別子
     * @return エンティティ
     */
    public Sip4duploadInfo findById(Long id) {
        return select().id(id).getSingleResult();
    }

    /**
     * 識別子の昇順ですべてのエンティティを検索します。
     * 
     * @return エンティティのリスト
     */
    public List<Sip4duploadInfo> findAllOrderById() {
        return select().orderBy(asc(id())).getResultList();
    }
	/**
	 * 検索条件に従い検索し、検索結果件数を取得する。
	 * @param conditions 検索条件マップ
	 * @return 検索結果件数
	 */
	public int getCount(Map<String, Object> conditions) {
		return (int)select()
			.leftOuterJoin(geojsonimportInfo().localgovInfo())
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
	public List<Sip4duploadInfo> findByCondition(Map<String, Object> conditions, String sortName, String sortOrder, Integer limit, Integer offset) {
		//ページャー条件
		if(limit == null) {limit = NON_LIMIT;}
		if(offset == null) {offset = NON_SELECT_OFFSET;}

		//ソート条件
		//第１ソートキー：画面での指定。指定のない場合、表示順カラムがあれば表示順、なければid。
		//第２ソートキー：第１ソートキーがidならばなし、idでなければid。
		if(StringUtils.isEmpty(sortName)) {
			sortName = geojsonimportInfo().id().toString();
		}
		if(StringUtils.isEmpty(sortOrder)) {
			sortOrder = ASC;
		}
		List<OrderByItem> orderByItemList = new ArrayList<OrderByItem>();
		orderByItemList.add(new OrderByItem(sortName, DESC.equals(sortOrder.toUpperCase())?OrderingSpec.DESC:OrderingSpec.ASC));
		if(!geojsonimportInfo().id().toString().equals(sortName)){
			orderByItemList.add(new OrderByItem(geojsonimportInfo().id(), OrderingSpec.ASC));
		}
		OrderByItem[] orderByItems = orderByItemList.toArray(new OrderByItem[orderByItemList.size()]);

		return select()
			.leftOuterJoin(geojsonimportInfo().localgovInfo())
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
	 * @return 更新数
	*/
	public int update(Sip4duploadInfo entity, PropertyName<?>[] excludes) {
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
	 * IDで出検索する、同時にファイル名の通番を更新する
	 * @param id
	 * @param filenamedate
	 * @param increment
	 * @return
	 */
	public Sip4duploadInfo findByIdAndUpdateCount(Long localgovinfoid, Long id, String filenamedate, int increment) {	
		
		BeanMap conditions = new BeanMap();
		//conditions.put(Sip4duploadInfoNames.valid().toString(), true);
		List<Sip4duploadInfo> list = select().forUpdate().where(conditions).getResultList();
		int count = 0;
		for (Sip4duploadInfo info : list) {
			if (info.filenamecount != null && filenamedate.equals(info.filenamedate)) {
				if (count < info.filenamecount)
					count = info.filenamecount;
			}
		}	
		count += increment;

		Sip4duploadInfo entity = null;
		for (Sip4duploadInfo info : list) {
			info.filenamedate = filenamedate;
			info.filenamecount = count;
			update(info);
			
			if (id.equals(info.id))
				entity = info;
		}

		entity.filenamecount -= increment;
		return entity;
	}

	@Override
	public DeleteCascadeResult deleteCascade(Sip4duploadInfo entity, DeleteCascadeResult result) {

		result.cascade(Sip4dinfotypeInfo.class, Names.sip4dinfotypeInfo().sip4duploadinfoid(), entity.id);
		result.cascade(Sip4dinfotypemicroInfo.class, Names.sip4dinfotypemicroInfo().sip4duploadinfoid(), entity.id);

		// 子テーブルのレコード削除が正常に完了後、自テーブルの対象レコードを削除
		return super.deleteCascade(entity, result);
	}

}