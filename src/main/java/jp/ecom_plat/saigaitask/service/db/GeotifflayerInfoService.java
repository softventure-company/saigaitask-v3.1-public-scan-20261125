package jp.ecom_plat.saigaitask.service.db;

import static jp.ecom_plat.saigaitask.entity.Names.*;
import static jp.ecom_plat.saigaitask.entity.names.GeotifflayerInfoNames.*;
import static jp.ecom_plat.saigaitask.util.Constants.*;
//import static org.seasar.extension.jdbc.operation.Operations.in;
import static org.seasar.extension.jdbc.operation.Operations.*;

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import jakarta.annotation.Generated;

import org.apache.commons.lang3.StringUtils;
import org.seasar.extension.jdbc.OrderByItem;
import org.seasar.extension.jdbc.OrderByItem.OrderingSpec;
import org.seasar.extension.jdbc.name.PropertyName;
import org.seasar.framework.util.StringUtil;

import jp.ecom_plat.saigaitask.entity.db.GeotifflayerInfo;
import jp.ecom_plat.saigaitask.entity.names.GeotifflayerInfoNames;
import jp.ecom_plat.saigaitask.service.AbstractService;
import jp.ecom_plat.saigaitask.service.DeleteCascadeResult;
import jp.ecom_plat.saigaitask.service.FileService;
import jp.ecom_plat.saigaitask.service.GeotiffService;
import jp.ecom_plat.saigaitask.util.SpringContext;

/**
 * {@link GeotifflayerInfo}のサービスクラスです。
 * 
 */
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.ServiceModelFactoryImpl"}, date = "2021/12/03 11:57:55")
@org.springframework.stereotype.Repository
public class GeotifflayerInfoService extends AbstractService<GeotifflayerInfo> {

    /**
     * 識別子でエンティティを検索します。
     * 
     * @param id
     *            識別子
     * @return エンティティ
     */
    public GeotifflayerInfo findById(Long id) {
        return select().id(id).leftOuterJoin(GeotifflayerInfoNames.trackData()).getSingleResult();
    }

    /**
     * UPDATEするためにロックをかける
     * @param id
     * @return
     * /
    public GeotifflayerInfo findByIdForUpdate(Long id) {
        return select().id(id).forUpdate(GeotifflayerInfoNames.id()).getSingleResult();
    }*/

    /**
     * 識別子の昇順ですべてのエンティティを検索します。
     * 
     * @return エンティティのリスト
     */
    public List<GeotifflayerInfo> findAllOrderById() {
        return select().orderBy(asc(id())).getResultList();
    }

    /**
     * 自治体ID指定してリスト取得
     * @param localgovinfoid
     * @param asc
     * @return
     */
    public List<GeotifflayerInfo> findByLocalgovinfoidOrderById(Long localgovinfoid, boolean asc) {
		return select().where(
				and(
						eq(geotifflayerInfo().localgovinfoid(), localgovinfoid),
						eq(geotifflayerInfo().valid(), true),
						ne(geotifflayerInfo().deleted(), true)
				))
				.orderBy(asc ? asc(geotifflayerInfo().id()) : desc(geotifflayerInfo().id()))
				.getResultList();
    }

    /**
     * tilestatus と tilecreated のみ更新する
     * @param entity
     * @return
     */
    public int updateOnlyTilestatus(GeotifflayerInfo entity) {
        return jdbcManager.update(entity)
        		.includes(GeotifflayerInfoNames.tilestatus(), GeotifflayerInfoNames.tilecreated())
        		.execute();
    }

    /**
     * tilestatus と tilecreated 以外を更新する
     * @param entity
     * @return
     */
    public int updateWithoutTilestatus(GeotifflayerInfo entity) {
        return jdbcManager.update(entity)
        		.excludes(GeotifflayerInfoNames.tilestatus(), GeotifflayerInfoNames.tilecreated())
        		.execute();
    }

    public Map<Integer, String> getTilestatusMap() {
    	Map<Integer, String> map = new LinkedHashMap<>();
    	map.put(GeotifflayerInfo.TILESTATUS_NONE, lang.__("Not created"));
    	map.put(GeotifflayerInfo.TILESTATUS_WIP, lang.__("creating"));
    	map.put(GeotifflayerInfo.TILESTATUS_DONE, lang.__("Created"));
    	map.put(GeotifflayerInfo.TILESTATUS_ERROR, lang.__("Creation error"));
    	return map;
    }

    public Map<Integer, String> getSip4dstatusMap() {
    	Map<Integer, String> map = new LinkedHashMap<>();
    	map.put(GeotifflayerInfo.SIP4DSTATUS_NONE, lang.__("Unregistered"));
    	map.put(GeotifflayerInfo.SIP4DSTATUS_WIP, lang.__("Uploading"));
    	map.put(GeotifflayerInfo.SIP4DSTATUS_DONE, lang.__("Uploaded"));
    	map.put(GeotifflayerInfo.SIP4DSTATUS_ERROR, lang.__("Upload error"));
       	map.put(null, lang.__("Unregistered"));
           	return map;
    }

	/**
	 * 検索条件に従い検索し、検索結果件数を取得する。
	 * @param conditions 検索条件マップ
	 * @return 検索結果件数
	 */
	public int getCount(Map<String, Object> conditions) {
		return (int)selectNotDeleted()
			.leftOuterJoin(geotifflayerInfo().localgovInfo())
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
	public List<GeotifflayerInfo> findByCondition(Map<String, Object> conditions, String sortName, String sortOrder, Integer limit, Integer offset) {
		//ページャー条件
		if(limit == null) {limit = NON_LIMIT;}
		if(offset == null) {offset = NON_SELECT_OFFSET;}

		//ソート条件
		//第１ソートキー：画面での指定。指定のない場合、表示順カラムがあれば表示順、なければid。
		//第２ソートキー：第１ソートキーがidならばなし、idでなければid。
		if(StringUtils.isEmpty(sortName)) {
			sortName = groupInfo().disporder().toString();
		}
		if(StringUtils.isEmpty(sortOrder)) {
			sortOrder = ASC;
		}
		List<OrderByItem> orderByItemList = new ArrayList<OrderByItem>();
		orderByItemList.add(new OrderByItem(sortName, DESC.equals(sortOrder.toUpperCase())?OrderingSpec.DESC:OrderingSpec.ASC));
		if(!groupInfo().id().toString().equals(sortName)){
			orderByItemList.add(new OrderByItem(groupInfo().id(), OrderingSpec.ASC));
		}
		OrderByItem[] orderByItems = orderByItemList.toArray(new OrderByItem[0]);

		return selectNotDeleted()
			.leftOuterJoin(geotifflayerInfo().localgovInfo())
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
		conditions.put(groupInfo().disporder().toString()+"_IS_NOT_NULL", Boolean.TRUE);
		List<GeotifflayerInfo> list = findByCondition(conditions, geotifflayerInfo().disporder().toString(), DESC, NON_LIMIT, NON_SELECT_OFFSET);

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
	public int update(GeotifflayerInfo entity, PropertyName<?>[] excludes) {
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

	@Override
	public DeleteCascadeResult deleteCascade(GeotifflayerInfo entity, DeleteCascadeResult result) {

		// GeoTIFF File 削除
		if(StringUtil.isNotEmpty(entity.filepath)) {
			FileService fileService = SpringContext.getApplicationContext().getBean(FileService.class);
			File tiffFile = fileService.getFileBy(entity.filepath);
			result.cascadeFile(tiffFile, entity, String.valueOf(entity.id), entity.filepath);
		}

		// XYZタイル削除
		GeotiffService geotiffService = SpringContext.getApplicationContext().getBean(GeotiffService.class);
		File xyzDir = new File(geotiffService.getXYZDirPath(entity.id));
		result.cascadeFile(xyzDir, entity, String.valueOf(entity.id), xyzDir.getPath());

		// 子テーブルのレコード削除が正常に完了後、自テーブルの対象レコードを削除
		return super.deleteCascade(entity, result);
	}
}