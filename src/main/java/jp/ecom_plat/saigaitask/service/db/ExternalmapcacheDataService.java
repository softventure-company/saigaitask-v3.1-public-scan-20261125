package jp.ecom_plat.saigaitask.service.db;

import java.util.List;
import jp.ecom_plat.saigaitask.entity.db.ExternalmapcacheData;
import jp.ecom_plat.saigaitask.service.AbstractService;

import static jp.ecom_plat.saigaitask.entity.names.ExternalmapcacheDataNames.*;
import static org.seasar.extension.jdbc.operation.Operations.*;

/**
 * {@link ExternalmapcacheData}のサービスクラスです。
 * 
 */
@org.springframework.stereotype.Repository
public class ExternalmapcacheDataService extends AbstractService<ExternalmapcacheData> {

    /**
     * 識別子でエンティティを検索します。
     * 
     * @param id
     *            識別子
     * @return エンティティ
     */
    public ExternalmapcacheData findById(Long id) {
        return select().id(id).getSingleResult();
    }

    /**
     * 識別子の昇順ですべてのエンティティを検索します。
     * 
     * @return エンティティのリスト
     */
    public List<ExternalmapcacheData> findAllOrderById() {
        return select().orderBy(asc(id())).getResultList();
    }
}