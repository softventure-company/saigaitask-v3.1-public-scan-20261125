package jp.ecom_plat.saigaitask.service;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.seasar.framework.beans.util.BeanUtil;
import org.seasar.framework.util.StringUtil;

import jp.ecom_plat.saigaitask.entity.db.MobileqrcodeInfo;
import jp.ecom_plat.saigaitask.entity.names.MobileqrcodeInfoNames;

//@RunWith(SpringRunner.class)
//@SpringBootTest
public class ExcelImportInfoServiceTest {

	@Test
	public void testParseMobileqrcodeInfoAuthenticationdate() {
		Map<String, Object> record = new HashMap<>();
		Object entity = new MobileqrcodeInfo();
		record.put(MobileqrcodeInfoNames.authenticationdate().toString(), "2018-05-30 00:00:00.0");
		// パースする日付を調整
		// NG:"2018-05-30 00:00:00.0"
		// OK:"2018/05/30 00:00:00.0"
		String dateStr = (String) record.get(MobileqrcodeInfoNames.authenticationdate().toString());
		if(StringUtil.isNotEmpty(dateStr)) {
			record.put(MobileqrcodeInfoNames.authenticationdate().toString(), dateStr.replaceAll("-", "/"));
		}
		BeanUtil.copyProperties(record, entity);
	}
}
