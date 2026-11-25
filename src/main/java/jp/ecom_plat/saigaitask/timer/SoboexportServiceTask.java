package jp.ecom_plat.saigaitask.timer;

import jakarta.annotation.Resource;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import jp.ecom_plat.saigaitask.service.SoboExportService;


/**
 * SoboExportgServiceのスケジュールタスク
 */
@Component
public class SoboexportServiceTask {

	Logger logger = LogManager.getLogger(SoboexportServiceTask.class);
	
	@Resource protected SoboExportService soboExportService;
	
	@Value("${saigaitask.timer.soboExportService.enable}") 
	private boolean enable;

	/**
	 * SOBO 出力
	 */
	@Scheduled(cron = "${saigaitask.timer.soboExportService.cron}")
	public void exec() {
		if (!enable)
			return;

		logger.info("SOBO export start");
		try {
			soboExportService.exec();
		} catch (Exception e) {
			logger.error("SOBO export fail", e);
		}
		logger.info("SOBO export end");
	}
}
