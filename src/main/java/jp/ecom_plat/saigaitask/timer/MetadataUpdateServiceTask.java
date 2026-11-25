package jp.ecom_plat.saigaitask.timer;

import jakarta.annotation.Resource;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import jp.ecom_plat.saigaitask.service.MetadataUpdateService;

/**
 * CKANメタデータを更新するするスケジュールタスク
 */
@Component
public class MetadataUpdateServiceTask {
	Logger logger = LogManager.getLogger(MetadataUpdateServiceTask.class);

	@Resource
	MetadataUpdateService mtadataUpdateService;
	
	@Value("${saigaitask.timer.metadataUpdateService.enable}") 
	private boolean enable;

    @Scheduled(cron = "${saigaitask.timer.metadataUpdateService.cron}")
    public void exec() {
    	if (!enable)
    		return;

    	logger.info("Metadata update start.");
    	mtadataUpdateService.exec();
    	logger.info("Metadata update cache end.");
    }

}
