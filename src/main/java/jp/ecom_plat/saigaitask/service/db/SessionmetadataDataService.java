package jp.ecom_plat.saigaitask.service.db;

import static jp.ecom_plat.saigaitask.entity.Names.sessionmetadataData;

import java.util.List;
import jakarta.annotation.Generated;
import jakarta.annotation.Resource;

import jp.ecom_plat.saigaitask.dto.LoginDataDto;
import jp.ecom_plat.saigaitask.entity.db.SessionmetadataData;
import jp.ecom_plat.saigaitask.service.AbstractService;
import net.sf.json.JSONObject;

import static jp.ecom_plat.saigaitask.entity.names.SessionmetadataDataNames.*;
import static org.seasar.extension.jdbc.operation.Operations.*;

/**
 * {@link SessionmetadataData}のサービスクラスです。
 * 
 */
@org.springframework.stereotype.Repository
public class SessionmetadataDataService extends AbstractService<SessionmetadataData> {
	
	@Resource private LoginDataDto loginDataDto;

    /**
     * 識別子でエンティティを検索します。
     * 
     * @param id
     *            識別子
     * @return エンティティ
     */
    public SessionmetadataData findById(Long id) {
        return select().id(id).getSingleResult();
    }

    /**
     * 識別子の昇順ですべてのエンティティを検索します。
     * 
     * @return エンティティのリスト
     */
    public List<SessionmetadataData> findAllOrderById() {
        return select().orderBy(asc(id())).getResultList();
    }
    
    private SessionmetadataData getRecord(boolean create) {
    	List<SessionmetadataData> list = select().where(
    		and(
    			eq(sessionmetadataData().localgovinfoid(), loginDataDto.getLocalgovinfoid()),
    			eq(sessionmetadataData().loginname(), loginDataDto.getLoginName()),
    			eq(sessionmetadataData().trackdataid(), loginDataDto.getTrackdataid())
    		)
    	).forUpdate().getResultList();
    	
    	if (list.size() > 0) {
    		return list.get(0);
    	}
    	else if (create) {
        	SessionmetadataData entity = new SessionmetadataData();
        	entity.setLocalgovinfoid(loginDataDto.getLocalgovinfoid());
 			entity.setLoginname(loginDataDto.getLoginName());
 			entity.setTrackdataid(loginDataDto.getTrackdataid());
        	insert(entity);
        	return entity;
    	}
    	else {
    		return new SessionmetadataData();
    	}
    }
   
    public JSONObject getSessionMetadatas() {
    	SessionmetadataData entity = getRecord(false);
 		return JSONObject.fromObject(entity.getMetadata());
    }
    
    public JSONObject getTrainingsessionMetadatas() {
    	SessionmetadataData entity = getRecord(false);
 		return JSONObject.fromObject(entity.getTrainingmetadata());
    }
    
    public void setSessionMetadatas(JSONObject json) {
    	SessionmetadataData entity = getRecord(true);
    	entity.setMetadata(json.toString());
		jdbcManager
			.update(entity)
			.execute();
	}

    public void setTrainingsessionMetadatas(JSONObject json) {
    	SessionmetadataData entity = getRecord(true);
    	entity.setTrainingmetadata(json.toString());
		jdbcManager
			.update(entity)
			.execute();
     }
}