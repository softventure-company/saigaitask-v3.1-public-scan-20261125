package jp.ecom_plat.saigaitask.service.db;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import jakarta.annotation.Generated;

import org.seasar.framework.beans.util.BeanMap;

import jp.ecom_plat.saigaitask.entity.db.XicstableData;
import jp.ecom_plat.saigaitask.entity.names.XicstableDataNames;
import jp.ecom_plat.saigaitask.service.AbstractService;
import jp.ecom_plat.saigaitask.util.Config;

import static jp.ecom_plat.saigaitask.entity.names.XicstableDataNames.*;
import static org.seasar.extension.jdbc.operation.Operations.*;

/**
 * {@link XicstableData}のサービスクラスです。
 * 
 */
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.ServiceModelFactoryImpl"}, date = "2025/07/17 14:27:45")
@org.springframework.stereotype.Repository
public class XicstableDataService extends AbstractService<XicstableData> {
	private static final long PRESERVATION_PERIOD = Integer.parseInt(Config.getString("XICS_PRESERVATION_PERIOD", "0")) * 24 * 60 * 60 * 1000l;

    /**
     * 識別子でエンティティを検索します。
     * 
     * @param id
     *            識別子
     * @return エンティティ
     */
    public XicstableData findById(Long id) {
        return select().id(id).getSingleResult();
    }

    /**
     * 識別子の昇順ですべてのエンティティを検索します。
     * 
     * @return エンティティのリスト
     */
    public List<XicstableData> findAllOrderById() {
        return select().orderBy(asc(id())).getResultList();
    }

    /**
     * 前回の更新時刻（time_update）をテーブルより読み込む
     * @param tables
     * @return
     */
    public Map<String, Long>[] getLastUpdates(String[] tables) {
		@SuppressWarnings("unchecked")
		Map<String, Long>[] lastUpdates = new HashMap[] { new HashMap<>(), new HashMap<>() };
		long now = System.currentTimeMillis();

		// 本番/訓練で実行
		for (int training = 0; training < 2; training++) {
			String table = tables[training];
			BeanMap conditions = new BeanMap();
			conditions.put(XicstableDataNames.tablename().toString(), table);
			for (XicstableData xicstableData: findByCondition(conditions)) {
				// 保存期間を越えているデータを削除する
				if (PRESERVATION_PERIOD > 0 && xicstableData.timeupdate < now - PRESERVATION_PERIOD) {
					delete(xicstableData);
					continue;
				}
				lastUpdates[training].put(xicstableData.nodeid, xicstableData.timeupdate);
			}
		}
		return lastUpdates;
    }

    /**
     * 今回の time_update の最大値をテーブルに保存する
     * @param tables
     * @param lastUpdates
     */
    public void saveLastUpdates(String[] tables, Map<String, Long>[] lastUpdates) {

		// 本番/訓練で実行
		for (int training = 0; training < 2; training++) {
			String table = tables[training];
			Set<String> nodeids = new HashSet<>();
			BeanMap conditions = new BeanMap();
			conditions.put(XicstableDataNames.tablename().toString(), table);
			for (XicstableData xicstableData: findByCondition(conditions)) {
				// 更新時刻が前回と異なる場合は更新する
				Long timeUpdate = lastUpdates[training].get(xicstableData.nodeid);
				if (timeUpdate != null) {
					if (!xicstableData.timeupdate.equals(timeUpdate)) {
						xicstableData.timeupdate = timeUpdate;
						update(xicstableData);
					}
					nodeids.add(xicstableData.nodeid);
				}
			}
			// nodeid が前回にない場合は追加する
			for (Entry<String, Long> ent : lastUpdates[training].entrySet()) {
				if (!nodeids.contains(ent.getKey())) {
					XicstableData xicstableData = new XicstableData();
					xicstableData.tablename = table;
					xicstableData.nodeid = ent.getKey();
					xicstableData.timeupdate = ent.getValue();
					insert(xicstableData);
				}
			}

		}
   }
    
}