package jp.ecom_plat.saigaitask.timer;

import jakarta.annotation.Resource;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import jp.ecom_plat.saigaitask.service.xics.GeospatialXicsService;

/**
 * GeospatialXicsServiceのスケジュールタスク
 */
@Component
public class GeospatialXicsServiceTask {

	Logger logger = LogManager.getLogger(GeospatialXicsServiceTask.class);

	@Resource protected GeospatialXicsService geospatialXicsService;

	@Value("${saigaitask.timer.geospatialXicsService.enable}")
	private boolean enable;

	/**
	 * 地理空間テーブル X-ICS ポーリング
	 */
	@Scheduled(cron = "${saigaitask.timer.geospatialXicsService.cron}")
	public void exec() {
		if (!enable)
			return;

		logger.info("geospatial X-ICS polling start");
		try {
			geospatialXicsService.exec();
		} catch (Exception e) {
			logger.error("geospatial X-ICS polling fail", e);
		}
		logger.info("geospatial X-ICS polling end");
	}
}
