package jp.ecom_plat.saigaitask.timer;

import jakarta.annotation.Resource;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import jp.ecom_plat.saigaitask.service.Sip4dExportService;
import jp.ecom_plat.saigaitask.util.SaigaiTaskDBLang;

/**
 * Sip4dExportServiceのスケジュールタスク
 */
@Component
public class Sip4dExportServiceTask {

	Logger logger = LogManager.getLogger(Sip4dExportServiceTask.class);
	
	@Resource protected SaigaiTaskDBLang lang;
	@Resource protected Sip4dExportService sip4dExportService;
	
	@Value("${saigaitask.timer.sip4dexportService.enable}") 
	private boolean enable;
	@Value("${saigaitask.timer.sip4dUploadService.enable}") 
	private boolean enableUpload;

	boolean init = false;

	/**
	 * 定期応答
	 */
	@Scheduled(cron = "${saigaitask.timer.sip4dexportService.cron}")
	public void exec() {
		if (!enable)
			return;

		logger.info(lang.__("SIP4D regular response start"));
		try {
			sip4dExportService.periodicSending();
		} catch (Exception e) {
			logger.error(lang.__("SIP4D regular response fail"), e);
		}
		logger.info(lang.__("SIP4D regular response end"));
	}

	/**
	 * SIP4D アップロード
	 */
	@Scheduled(cron = "${saigaitask.timer.sip4dUploadService.cron}")
	public void execUpload() {
		if (!enableUpload)
			return;

		logger.info("SIP4D upload start");
		try {
			sip4dExportService.exec();
		} catch (Exception e) {
			logger.error("SIP4D upload fail", e);
		}
		logger.info("SIP4D upload end");
	}
}
