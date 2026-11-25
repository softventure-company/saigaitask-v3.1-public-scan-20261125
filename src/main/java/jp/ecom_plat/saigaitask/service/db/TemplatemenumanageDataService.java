package jp.ecom_plat.saigaitask.service.db;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import jakarta.annotation.Generated;
import jakarta.annotation.Resource;

import org.apache.commons.lang3.StringUtils;
import org.seasar.extension.jdbc.OrderByItem;
import org.seasar.extension.jdbc.OrderByItem.OrderingSpec;
import org.seasar.extension.jdbc.where.SimpleWhere;

import jp.ecom_plat.saigaitask.entity.db.NoticeTemplate;
import jp.ecom_plat.saigaitask.entity.db.TemplatemenumanageData;
import jp.ecom_plat.saigaitask.entity.db.TrackData;
import jp.ecom_plat.saigaitask.entity.db.UserInfo;
import jp.ecom_plat.saigaitask.service.AbstractService;

import static jp.ecom_plat.saigaitask.entity.Names.menuInfo;
import static jp.ecom_plat.saigaitask.entity.Names.menuprocessInfo;
import static jp.ecom_plat.saigaitask.entity.Names.menutasktypeInfo;
import static jp.ecom_plat.saigaitask.entity.Names.noticeTemplate;
import static jp.ecom_plat.saigaitask.entity.Names.templatemenumanageData;
import static jp.ecom_plat.saigaitask.entity.Names.userInfo;
import static jp.ecom_plat.saigaitask.entity.names.TemplatemenumanageDataNames.*;
import static jp.ecom_plat.saigaitask.util.Constants.ASC;
import static jp.ecom_plat.saigaitask.util.Constants.DESC;
import static jp.ecom_plat.saigaitask.util.Constants.NON_LIMIT;
import static jp.ecom_plat.saigaitask.util.Constants.NON_SELECT_OFFSET;
import static org.seasar.extension.jdbc.operation.Operations.*;

/**
 * {@link TemplatemenumanageData}のサービスクラスです。
 * 
 */
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.ServiceModelFactoryImpl"}, date = "2018/10/12 15:38:25")
@org.springframework.stereotype.Repository
public class TemplatemenumanageDataService extends AbstractService<TemplatemenumanageData> {

	@Resource
	protected TrackDataService trackDataService;

	/**
     * 識別子でエンティティを検索します。
     * 
     * @param id
     *            識別子
     * @return エンティティ
     */
    public TemplatemenumanageData findById(Long id) {
        return select().id(id).getSingleResult();
    }

    /**
     * 識別子の昇順ですべてのエンティティを検索します。
     * 
     * @return エンティティのリスト
     */
    public List<TemplatemenumanageData> findAllOrderById() {
        return select().orderBy(asc(id())).getResultList();
    }
    
    /**
     * menutasktypeInfoIdでエンティティを検索します。
     * @param menutasktypeInfoId
     * @return エンティティ
     */
    public TemplatemenumanageData findByMenutasktypeInfoId(Long menutasktypeInfoId) {
        return select().where(
				new SimpleWhere().eq(templatemenumanageData().menutasktypeinfoid().toString(), menutasktypeInfoId)
			).getSingleResult();

    }

    /**
     * trackDataIdとmenutasktypeInfoIdでエンティティを検索します。
     * @param trackDataId
     * @param menutasktypeInfoId
     * @return エンティティ
     */
    public TemplatemenumanageData findByTrackDataIdAndMenutasktypeInfoId(Long trackDataId, Long menutasktypeInfoId) {
		return select().where(
				and(
					eq(templatemenumanageData().trackdataid(), trackDataId),
					eq(templatemenumanageData().menutasktypeinfoid(), menutasktypeInfoId)
				)).getSingleResult();
    }

    /**
     * trackDataIdでエンティティを検索します。
     * @param trackDataId
     * @return エンティティのList
     */
    public List<TemplatemenumanageData> findByTrackDataId(Long trackDataId) {
		return select().where(
				and(
					eq(templatemenumanageData().trackdataid(), trackDataId)
				)).getResultList();
    }

    
    /**
	 * 検索条件に従い検索し、検索結果件数を取得する。
	 * @param conditions 検索条件マップ
	 * @return 検索結果件数
	 */
	public int getCount(Map<String, Object> conditions) {
		return (int)select()
			.innerJoin(templatemenumanageData().localgovInfo())
			.innerJoin(templatemenumanageData().trackData())
			.innerJoin(templatemenumanageData().menutasktypeInfo())
			.where(conditions)
			.where(
					new SimpleWhere().eq(templatemenumanageData().menutasktypeInfo().deleted().toString(), false))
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
	public List<TemplatemenumanageData> findByCondition(Map<String, Object> conditions, String sortName, String sortOrder, Integer limit, Integer offset) {
		//ページャー条件
		if(limit == null) {limit = NON_LIMIT;}
		if(offset == null) {offset = NON_SELECT_OFFSET;}

		//ソート条件
		//第１ソートキー：画面での指定。指定のない場合、表示順カラムがあれば表示順、なければid。
		//第２ソートキー：第１ソートキーがidならばなし、idでなければid。
		if(StringUtils.isEmpty(sortName)) {
//			sortName = templatemenumanageData().disporder().toString();
			sortName = templatemenumanageData().id().toString();
		}
		if(StringUtils.isEmpty(sortOrder)) {
//			sortOrder = ASC;
			sortOrder = DESC;
		}
		
		// order by句のカラム名に、タスク種別情報のエイリアスを付与する
		// SQL組み立て時にmenutasktype_infoは3番目にinnerJoinしているのでエイリアスはT4_となる。
		sortName = "T4_." + sortName;
		
		List<OrderByItem> orderByItemList = new ArrayList<OrderByItem>();
		orderByItemList.add(new OrderByItem(sortName, DESC.equals(sortOrder.toUpperCase())?OrderingSpec.DESC:OrderingSpec.ASC));
		if(!templatemenumanageData().id().toString().equals(sortName)){
			orderByItemList.add(new OrderByItem(templatemenumanageData().id(), OrderingSpec.ASC));
		}
		OrderByItem[] orderByItems = orderByItemList.toArray(new OrderByItem[orderByItemList.size()]);

		return select()
			.innerJoin(templatemenumanageData().localgovInfo())
			.innerJoin(templatemenumanageData().trackData())
			.innerJoin(templatemenumanageData().menutasktypeInfo())
			.where(conditions)
			.where(
					new SimpleWhere().eq(templatemenumanageData().menutasktypeInfo().deleted().toString(), false))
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
		conditions.put(templatemenumanageData().id().toString()+"_IS_NOT_NULL", Boolean.TRUE);
		List<TemplatemenumanageData> list = findByCondition(conditions, templatemenumanageData().id().toString(), DESC, NON_LIMIT, NON_SELECT_OFFSET);

		if (list.size() == 0){
			return 0;
		}else{
			return new Integer(list.get(0).id.toString());
		}
	}
}