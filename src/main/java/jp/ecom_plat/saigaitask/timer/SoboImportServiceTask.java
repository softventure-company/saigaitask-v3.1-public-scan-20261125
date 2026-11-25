package jp.ecom_plat.saigaitask.timer;

import jakarta.annotation.Resource;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import jp.ecom_plat.saigaitask.service.SoboImportService;

/**
 * SOBOImportServiceのスケジュールタスク
 */
@Component
public class SoboImportServiceTask {

	Logger logger = Logger.getLogger(Sip4dExportServiceTask.class);
	
	@Resource protected SoboImportService soboImportService;
	
	@Value("${saigaitask.timer.soboImportService.enable}") 
	private boolean enable;

	/**
	 * SOBO 取込み
	 */
	@Scheduled(cron = "${saigaitask.timer.soboImportService.cron}")
	public void exec() {
		if (!enable)
			return;

		logger.info("SOBO import start");
		try {
			soboImportService.exec();
		} catch (Exception e) {
			logger.error("SOBO import  fail", e);
		}
		logger.info("SOBO import  end");
	}
}
