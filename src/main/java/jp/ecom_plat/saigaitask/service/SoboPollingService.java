package jp.ecom_plat.saigaitask.service;

import java.util.List;

import jakarta.annotation.Resource;

import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;

import jp.ecom_plat.saigaitask.entity.db.GeojsonimportInfo;
import jp.ecom_plat.saigaitask.service.db.GeojsonimportInfoService;
import jp.ecom_plat.saigaitask.util.SaigaiTaskDBLang;
import jp.ecom_plat.saigaitask.util.SoboUtil;
import jp.ecom_plat.saigaitask.util.SoboUtil.AtomEntry;
import jp.ecom_plat.saigaitask.util.SoboUtil.AtomFeed;

@org.springframework.stereotype.Service
public class SoboPollingService {
	private Logger logger = Logger.getLogger(SoboPollingService.class);
	
	@Resource
	protected SaigaiTaskDBLang lang;
	@Resource
	GeojsonimportInfoService geojsonimportInfoService;
	@Resource
	SoboImportService soboImportService;

	public void run(GeojsonimportInfo geojsonimportInfo) {
		logger.info("Atom feed polling start" + geojsonimportInfo.id);
		try {
			AtomFeed feed = soboImportService.downloadAtomFeed(SoboUtil.getAtomfeedInfoId(geojsonimportInfo.resourceid));
	 		String folderName = feed.title.replaceAll(" .*$", "");
		 	for (AtomEntry entry : feed.entry) {
		 		if (entry.resourceid.equals(geojsonimportInfo.resourceid)) {

		 			// SFTP と HTTP の　URL をカンマで区切って接続
		 			StringBuilder sb = new StringBuilder();
					for (String url : new String[] { entry.sftpPath, entry.httpsUrl }) {
						if (StringUtils.isNotEmpty(url)) {
							String suffix = url.substring(url.lastIndexOf(".") + 1).toUpperCase();
							if ("ZIP".equals(suffix))
								sb.append(",").append(url);
						}
					}

		 			if (sb.length() == 0) {
		 				logger.warn("Atom feed polling id=" + geojsonimportInfo.id + " https/sftp url not specified.");
		 				break;
		 			}
			 		String url = sb.substring(1);
			 		String name = entry.getName();

			 		// DB 更新
					geojsonimportInfoService.updateUrlInformationdate(geojsonimportInfo.getId(), url, entry.sharedAt, GeojsonImportService.FORMAT_ATOMFEED, name, folderName);
					logger.info("Atom feed polling id=" + geojsonimportInfo.id + " complete");
		 		}
		 	}

		} catch (Exception e) {
			logger.error("", e);
		} finally {
			logger.info("Atom feed polling end" + geojsonimportInfo.id);
		}
		
	}

	/**
	 * タイマーにより実行される処理
	 */
	public void exec() {
		try {
			List<GeojsonimportInfo> infoList = geojsonimportInfoService.findAll();
			for (GeojsonimportInfo geojsonimportInfo : infoList) {
				if (geojsonimportInfo.format == GeojsonImportService.FORMAT_ATOMFEED &&
						geojsonimportInfo.getValid() && StringUtils.isNotEmpty(geojsonimportInfo.resourceid)) {
					run(geojsonimportInfo);
				}
			}
		} catch (Exception e) {
			logger.error(lang.__("SoboPolling:background process failed."), e);
		}
	}
}
