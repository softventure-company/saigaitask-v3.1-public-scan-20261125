package jp.ecom_plat.saigaitask.util;

import java.io.File;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

public class XicsUtil {
	static Logger logger = LogManager.getLogger(XicsUtil.class);

	/**
	 * @return SaigaiTask.propertiesにキーXICS_UNIXDOMAINSOCKET_PATHが存在し、
	 * 値に指定されたファイルが存在する場合はtrue。それ以外はfalse。
	 */
	public static boolean isEnable() {
		String str = "";
		try {
			str = Config.getString("XICS_UNIXDOMAINSOCKET_PATH");
		}catch(Exception e) {
		    logger.error(e);
		}
		if(StringUtils.isNotBlank(str)) {
			File file = new File(str);
			if(file.exists()) {
				return true;
			}
		}
		return false;
	}
}
