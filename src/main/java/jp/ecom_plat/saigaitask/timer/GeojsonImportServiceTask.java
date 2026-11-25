package jp.ecom_plat.saigaitask.timer;

import jakarta.annotation.Resource;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import jp.ecom_plat.saigaitask.service.GeojsonImportService;

/**
 * GeojsonImportServiceのスケジュールタスク
 */
@Component
public class GeojsonImportServiceTask {

	Logger logger = LogManager.getLogger(Sip4dExportServiceTask.class);
	
	@Resource protected GeojsonImportService geojsonImportService;
	
	@Value("${saigaitask.timer.geojsonImportService.enable}") 
	private boolean enable;

	/**
	 * GeoJSON 取込み
	 */
	@Scheduled(cron = "${saigaitask.timer.geojsonImportService.cron}")
	public void exec() {
		if (!enable)
			return;

		logger.info("GeoJSON import start");
		try {
			geojsonImportService.exec();
		} catch (Exception e) {
			logger.error("GeoJSON import  fail", e);
		}
		logger.info("GeoJSON import  end");
	}
}
