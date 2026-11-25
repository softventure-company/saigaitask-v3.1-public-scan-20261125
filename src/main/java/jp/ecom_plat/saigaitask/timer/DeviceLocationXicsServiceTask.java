package jp.ecom_plat.saigaitask.timer;

import jakarta.annotation.Resource;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import jp.ecom_plat.saigaitask.service.xics.DeviceLocationXicsService;

/**
 * deviceLocationXicsServiceのスケジュールタスク
 */
@Component
public class DeviceLocationXicsServiceTask {

	Logger logger = LogManager.getLogger(DeviceLocationXicsServiceTask.class);
	
	@Resource protected DeviceLocationXicsService deviceLocationXicsService;
	
	@Value("${saigaitask.timer.deviceLocationXicsService.enable}") 
	private boolean enable;

	/**
	 * 端末位置 X-ICS ポーリング
	 */
	@Scheduled(cron = "${saigaitask.timer.deviceLocationXicsService.cron}")
	public void exec() {
		if (!enable)
			return;

		logger.info("device location X-ICS polling start");
		try {
			deviceLocationXicsService.exec();
		} catch (Exception e) {
			logger.error("device location X-ICS polling fail", e);
		}
		logger.info("device location X-ICS polling end");
	}
}
