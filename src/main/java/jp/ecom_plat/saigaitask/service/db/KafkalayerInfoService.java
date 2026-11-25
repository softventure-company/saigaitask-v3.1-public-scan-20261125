/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
package jp.ecom_plat.saigaitask.service.db;

import static jp.ecom_plat.saigaitask.entity.Names.kafkalayerInfo;
import static jp.ecom_plat.saigaitask.util.Constants.ASC;
import static jp.ecom_plat.saigaitask.util.Constants.DESC;
import static jp.ecom_plat.saigaitask.util.Constants.NON_LIMIT;
import static jp.ecom_plat.saigaitask.util.Constants.NON_SELECT_OFFSET;
import static org.seasar.extension.jdbc.operation.Operations.eq;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.seasar.extension.jdbc.OrderByItem;
import org.seasar.extension.jdbc.OrderByItem.OrderingSpec;
import org.seasar.extension.jdbc.name.PropertyName;

import jp.ecom_plat.saigaitask.entity.db.KafkalayerInfo;
import jp.ecom_plat.saigaitask.service.AbstractService;

@org.springframework.stereotype.Repository
public class KafkalayerInfoService extends AbstractService<KafkalayerInfo> {

    public KafkalayerInfo findById(Long id) {
        return select().id(id).getSingleResult();
    }

    public List<KafkalayerInfo> findByValid() {
        return select().where(eq(kafkalayerInfo().valid(), true)).getResultList();
    }

    public int getCount(Map<String, Object> conditions) {
        return (int) select()
                .where(conditions)
                .getCount();
    }

    public List<KafkalayerInfo> findByCondition(Map<String, Object> conditions, String sortName, String sortOrder, Integer limit, Integer offset) {
        if (limit == null) {
            limit = NON_LIMIT;
        }
        if (offset == null) {
            offset = NON_SELECT_OFFSET;
        }

        if (StringUtils.isEmpty(sortName)) {
            sortName = kafkalayerInfo().id().toString();
        }
        if (StringUtils.isEmpty(sortOrder)) {
            sortOrder = ASC;
        }

        List<OrderByItem> orderByItemList = new ArrayList<OrderByItem>();
        orderByItemList.add(new OrderByItem(sortName, DESC.equals(sortOrder.toUpperCase()) ? OrderingSpec.DESC : OrderingSpec.ASC));
        if (!kafkalayerInfo().id().toString().equals(sortName)) {
            orderByItemList.add(new OrderByItem(kafkalayerInfo().id(), OrderingSpec.ASC));
        }
        OrderByItem[] orderByItems = orderByItemList.toArray(new OrderByItem[0]);

        return select()
                .where(conditions)
                .orderBy(orderByItems)
                .limit(limit)
                .offset(offset)
                .getResultList();
    }

    public int update(KafkalayerInfo entity, PropertyName<?>[] excludes) {
        if (excludes != null) {
            return jdbcManager
                    .update(entity)
                    .excludes(excludes)
                    .execute();
        } else {
            return jdbcManager
                    .update(entity)
                    .execute();
        }
    }
}
