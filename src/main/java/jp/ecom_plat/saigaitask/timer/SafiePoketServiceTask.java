package jp.ecom_plat.saigaitask.timer;

import jakarta.annotation.Resource;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import jp.ecom_plat.saigaitask.service.SafiePocketService;

/**
 * SafiePoketServiceのスケジュールタスク
 */
@Component
public class SafiePoketServiceTask {

	Logger logger = LogManager.getLogger(CkanPollingServiceTask.class);
	
	@Resource protected SafiePocketService safiePocketService;
	
	@Value("${saigaitask.timer.safiePocketService.enable}") 
	private boolean enable;

	/**
	 * Safie Pocket　位置情報取得
	 */
	@Scheduled(cron = "${saigaitask.timer.safiePocketService.cron}")
	public void exec() {
		if (!enable)
			return;

		logger.info("Safie Pocket service start");
		try {
			safiePocketService.exec();
		} catch (Exception e) {
			logger.error("Safie Pocket service fail", e);
		}
		logger.info("Safie Pocket service end");
	}

}
