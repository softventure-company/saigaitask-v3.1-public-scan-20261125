package jp.ecom_plat.saigaitask.timer;

import jakarta.annotation.Resource;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import jp.ecom_plat.saigaitask.service.CkanautoimportService;

/**
 * CkanautoimportService のスケジュールタスク
 */
@Component
public class CkanautoimportServiceTask {

	Logger logger = LogManager.getLogger(CkanautoimportServiceTask.class);

	@Resource
	protected CkanautoimportService ckanautoimportService;

	@Value("${saigaitask.timer.ckanautoimportService.enable}")
	private boolean enable;

	/**
	 * CKAN 自動取込情報の定期実行
	 */
	@Scheduled(cron = "${saigaitask.timer.ckanautoimportService.cron}")
	public void exec() {
		if (!enable)
			return;

		logger.info("CKAN auto import start");
		try {
			ckanautoimportService.exec();
		} catch (Exception e) {
			logger.error("CKAN auto import fail", e);
		}
		logger.info("CKAN auto import end");
	}
}
