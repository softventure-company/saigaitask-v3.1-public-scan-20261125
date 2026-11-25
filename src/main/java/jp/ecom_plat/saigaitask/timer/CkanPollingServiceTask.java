package jp.ecom_plat.saigaitask.timer;

import jakarta.annotation.Resource;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import jp.ecom_plat.saigaitask.service.CkanPollingService;

/**
 * CkanPollingServiceのスケジュールタスク
 */
@Component
public class CkanPollingServiceTask {

	Logger logger = LogManager.getLogger(CkanPollingServiceTask.class);
	
	@Resource protected CkanPollingService ckanPollingService;
	
	@Value("${saigaitask.timer.ckanPollingService.enable}") 
	private boolean enable;

	/**
	 * CKAN ポーリング
	 */
	@Scheduled(cron = "${saigaitask.timer.ckanPollingService.cron}")
	public void exec() {
		if (!enable)
			return;

		logger.info("CKAN polling start");
		try {
			ckanPollingService.exec();
		} catch (Exception e) {
			logger.error("CKAN polling  fail", e);
		}
		logger.info("CKAN polling end");
	}
}
