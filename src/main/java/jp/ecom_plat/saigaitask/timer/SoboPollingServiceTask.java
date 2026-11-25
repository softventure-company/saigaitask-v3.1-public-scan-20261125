package jp.ecom_plat.saigaitask.timer;

import jakarta.annotation.Resource;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import jp.ecom_plat.saigaitask.service.SoboPollingService;

/**
 * SoboPollingServiceのスケジュールタスク
 */
@Component
public class SoboPollingServiceTask {

	Logger logger = Logger.getLogger(SoboPollingServiceTask.class);
	
	@Resource protected SoboPollingService soboPollingService;
	
	@Value("${saigaitask.timer.soboPollingService.enable}") 
	private boolean enable;

	/**
	 * SOBO ポーリング
	 */
	@Scheduled(cron = "${saigaitask.timer.soboPollingService.cron}")
	public void exec() {
		if (!enable)
			return;

		logger.info("SOBO polling start");
		try {
			soboPollingService.exec();
		} catch (Exception e) {
			logger.error("SOBO polling  fail", e);
		}
		logger.info("SOBO polling end");
	}
}
