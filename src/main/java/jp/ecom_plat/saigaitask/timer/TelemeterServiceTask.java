package jp.ecom_plat.saigaitask.timer;

import java.io.IOException;

import jakarta.annotation.Resource;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import jp.ecom_plat.saigaitask.service.TelemeterService;

/**
 * TelemeterServiceのスケジュールタスク
 */
@Component
public class TelemeterServiceTask {

	Logger logger = LogManager.getLogger(TelemeterServiceTask.class);
	
	@Resource TelemeterService telemeterService;
	
	@Value("${saigaitask.timer.telemeterService.enable}") 
	private boolean enable;

    boolean init = false;
    
    @Scheduled(cron = "${saigaitask.timer.telemeterService.cron}")
    public void exec() {
    	if(enable==false) return;

    	if(init==false) {
        	// サービスを初期化
        	boolean start = false;
        	telemeterService.init(start);
    		init = true;
    	}

		logger.info("telemeter check start");
    	try {
			telemeterService.checkData();
		} catch (IOException e) {
			logger.error("telemeter check fail", e);
		}
		logger.info("telemeter check end");
    }
}
