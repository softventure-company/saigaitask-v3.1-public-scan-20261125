package jp.ecom_plat.saigaitask.timer;

import jakarta.annotation.Resource;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import jp.ecom_plat.saigaitask.service.ExternalMapCacheService;

/**
 * 外部地図の情報を取得するスケジュールタスク
 */
@Component
public class ExternalMapCacheServiceTask {
	Logger logger = LogManager.getLogger(ExternalMapCacheServiceTask.class);

	@Resource
	ExternalMapCacheService externalMapCacheService;
	
	@Value("${saigaitask.timer.externalMapCacheService.enable}") 
	private boolean enable;

    @Scheduled(cron = "${saigaitask.timer.externalMapCacheService.cron}")
    public void exec() {
    	if (!enable)
    		return;

    	logger.info("External map cache start.");
    	externalMapCacheService.exec();
    	logger.info("External map cache end.");
    }

}
