package jp.ecom_plat.saigaitask.timer;

import jakarta.annotation.Resource;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import jp.ecom_plat.saigaitask.service.xics.AlertMessageXicsService;

/**
 * alertMessageXicsServiceのスケジュールタスク
 */
@Component
public class AlertMessageXicsServiceTask {

	Logger logger = LogManager.getLogger(AlertMessageXicsServiceTask.class);
	
	@Resource protected AlertMessageXicsService alertMessageXicsService;
	
	@Value("${saigaitask.timer.alertMessageXicsService.enable}") 
	private boolean enable;

	/**
	 * アラートメッセージ X-ICS ポーリング
	 */
	@Scheduled(cron = "${saigaitask.timer.alertMessageXicsService.cron}")
	public void exec() {
		if (!enable)
			return;

		//logger.info("alert message X-ICS polling start");
		try {
			alertMessageXicsService.exec();
		} catch (Exception e) {
			logger.error("alert message X-ICS polling fail", e);
		}
		//logger.info("alert message X-ICS polling end");
	}
}
