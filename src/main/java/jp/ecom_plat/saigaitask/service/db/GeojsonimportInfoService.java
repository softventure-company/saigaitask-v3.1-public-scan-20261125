package jp.ecom_plat.saigaitask.service.db;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.seasar.extension.jdbc.OrderByItem;
import org.seasar.extension.jdbc.OrderByItem.OrderingSpec;
import org.seasar.extension.jdbc.name.PropertyName;

import jp.ecom_plat.saigaitask.entity.db.GeojsonimportInfo;
import jp.ecom_plat.saigaitask.service.AbstractService;
import static jp.ecom_plat.saigaitask.entity.Names.geojsonimportInfo;
import static jp.ecom_plat.saigaitask.util.Constants.ASC;
import static jp.ecom_plat.saigaitask.util.Constants.DESC;
import static jp.ecom_plat.saigaitask.util.Constants.NON_LIMIT;
import static jp.ecom_plat.saigaitask.util.Constants.NON_SELECT_OFFSET;
import static org.seasar.extension.jdbc.operation.Operations.eq;
import static org.seasar.extension.jdbc.operation.Operations.ne;
import static org.seasar.extension.jdbc.operation.Operations.isNull;
import static org.seasar.extension.jdbc.operation.Operations.isNotNull;
import static org.seasar.extension.jdbc.operation.Operations.and;
import static org.seasar.extension.jdbc.operation.Operations.or;
import static org.seasar.extension.jdbc.operation.Operations.in;

/**
 * {@link GeojsonimportInfo}のサービスクラスです。
 * 
 */
@org.springframework.stereotype.Repository
public class GeojsonimportInfoService extends AbstractService<GeojsonimportInfo> {

    public GeojsonimportInfo findById(Long id) {
        return select().leftOuterJoin(geojsonimportInfo().localgovInfo()).id(id).getSingleResult();
    }

	/**
	 * 検索条件に従い検索し、検索結果件数を取得する。
	 * @param conditions 検索条件マップ
	 * @return 検索結果件数
	 */
	public int getCount(Map<String, Object> conditions) {
		return (int)select()
			.leftOuterJoin(geojsonimportInfo().localgovInfo())
			.leftOuterJoin(geojsonimportInfo().tablemasterInfo())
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
	public List<GeojsonimportInfo> findByCondition(Map<String, Object> conditions, String sortName, String sortOrder, Integer limit, Integer offset) {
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
			.leftOuterJoin(geojsonimportInfo().tablemasterInfo())
			.leftOuterJoin(geojsonimportInfo().linestringtableInfo())
			.leftOuterJoin(geojsonimportInfo().polygontableInfo())
			.leftOuterJoin(geojsonimportInfo().multipointtableInfo())
			.leftOuterJoin(geojsonimportInfo().multilinestringtableInfo())
			.leftOuterJoin(geojsonimportInfo().multipolygontableInfo())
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
	public int update(GeojsonimportInfo entity, PropertyName<?>[] excludes) {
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
	 * lastmodified を更新する 
	 * @param govid
	 * @param lastModified
	 */
	public void updateLastmodified(Long id, String lastmodified) {
		GeojsonimportInfo entity = select().where(
    			eq(geojsonimportInfo().id(), id)
    		)
				.forUpdate()
				.getSingleResult();
		if (entity != null) {
			entity.setLastmodified(lastmodified);
			jdbcManager.update(entity).execute();
		}
	}

	/**
	 * lastmodified と trackdataid を更新する 
	 * @param govid
	 * @param lastModified
	 */
	public void updateLastmodified(Long id, String lastmodified, Long trackdataid) {
		GeojsonimportInfo entity = select().where(
    			eq(geojsonimportInfo().id(), id)
    		)
				.forUpdate()
				.getSingleResult();
		if (entity != null) {
			entity.setLastmodified(lastmodified);
			entity.setTrackdataid(trackdataid);
			jdbcManager.update(entity).execute();
		}
	}

	/**
	 * url と informationdate を更新する
	 * @param id
	 * @param url
	 * @param informationdate
	 */
	public void updateUrlInformationdate(Long id, String url, String informationdate, Integer format, String resourcename) {
		updateUrlInformationdate(id, url, informationdate, format, resourcename, null);
	}
	public void updateUrlInformationdate(Long id, String url, String informationdate, Integer format, String resourcename, String foldername) {
		GeojsonimportInfo entity = select().where(
    			eq(geojsonimportInfo().id(), id)
    		)
				.forUpdate()
				.getSingleResult();
		if (entity != null) {
			entity.setUrl(url);
			entity.setInformationdate(informationdate);
			entity.setFormat(format);
			entity.setResourcename(resourcename);
			if (foldername != null)
				entity.setFoldername(foldername);
			jdbcManager.update(entity).execute();
		}
	}

	/**
	 * fptuser と ftpoassword を更新する
	 * @param resourceid
	 * @param ftpuser
	 * @param ftppassword
	 */
	public void updateUrlInformationdate(String resourceid, String ftpuser, String ftppassword) {
		GeojsonimportInfo entity = select().where(
    			eq(geojsonimportInfo().resourceid(), resourceid),
    			ne(geojsonimportInfo().valid(), false)
    		)
				.forUpdate()
				.getSingleResult();
		if (entity != null) {
			entity.setFtpuser(ftpuser);
			entity.setFtppassword(ftppassword);
			jdbcManager.update(entity).execute();
		}
	}

	/**
	 * 現在起動中でない災害の GelJSON取込情報を削除する
	 * @param format 
	 */
	public void deleteNotCurrentDisaster(Integer[] format) {
		List<GeojsonimportInfo> list = select()
				.leftOuterJoin(geojsonimportInfo().trackData())
				.where(
					and(
						in(geojsonimportInfo().format(), Arrays.asList(format)),
						or(
							isNull(geojsonimportInfo().trackData().id()),
							isNotNull(geojsonimportInfo().trackData().endtime())
						)
					)
				)
				.getResultList();
		for (GeojsonimportInfo geojsonimportInfo : list) {
			jdbcManager.delete(geojsonimportInfo).execute();
		}
	}

}
