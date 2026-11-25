package jp.ecom_plat.saigaitask.service;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.net.URLConnection;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import jp.ecom_plat.map.db.MapDB;
import jp.ecom_plat.map.util.ISO8601Formatter;
import jp.ecom_plat.saigaitask.AbstractTestCase;
import jp.ecom_plat.saigaitask.action.ServiceException;
import jp.ecom_plat.saigaitask.entity.db.TelemeterofficeInfo;
import jp.ecom_plat.saigaitask.entity.db.TelemeterpointInfo;
import jp.ecom_plat.saigaitask.entity.db.TelemeterserverInfo;
import jp.ecom_plat.saigaitask.service.db.TelemeterofficeInfoService;
import jp.ecom_plat.saigaitask.service.db.TelemeterpointInfoService;
import jp.ecom_plat.saigaitask.service.db.TelemeterserverInfoService;
import jp.ecom_plat.saigaitask.util.FileUtil;

import org.junit.jupiter.api.Test;
import org.seasar.extension.jdbc.JdbcManager;
import org.seasar.framework.beans.util.BeanMap;

/**
 * テレメータ受信サービスのテストクラス
 */
public class TelemeterServiceTest extends AbstractTestCase {

	/**
	 * テスト対象のサービスクラス
	 */
	private TelemeterService telemeterService;
	private TelemeterofficeInfoService telemeterofficeInfoService;
	private TelemeterserverInfoService telemeterserverInfoService;
	private TelemeterpointInfoService telemeterpointInfoService;
	private JdbcManager jdbcManager;

	MapDB mapDB = MapDB.getMapDB();
	ISO8601Formatter iso8601formatter = new ISO8601Formatter();

	/**
	 * 
	 */
	@Test
	public void test() {

		// データ投入先自治体ID
		long localgovinfoid = 1L;

		// 最大時刻を取得
		String sql = "select max(observtime) from telemeter_data";;
		BeanMap result = jdbcManager.selectBySql(BeanMap.class, sql).getSingleResult();
		Timestamp maxtime = (Timestamp) result.get("max");

		// 観測時刻間隔と、観測数の設定
		Long inputNum = 25*6L; // 累加計算によりデータが１つ余分に必要なため、毎正時表示だと25件必要、さらに１０分表示のために１時間当たり６件必要
		Long intervalMillis = /*10分間隔*/ 10*60*1000L; // /*1分間隔*/60*1000L;
		Long ms = maxtime!=null ? maxtime.getTime()+intervalMillis : System.currentTimeMillis();
		// 時間雨量は 00分である必要があるため、
		// サンプルデータ生成時点を 0,10,20... といった 10分単位になるように調整
		{
			Calendar c = Calendar.getInstance();
			c.setTimeInMillis(ms);
			StringBuffer minutesStr = new StringBuffer(String.valueOf(c.get(Calendar.MINUTE)));
			int firstDigitsIdx = minutesStr.length()-1;
			// 一の位が０でなければ調整する
			if('0'!=minutesStr.charAt(firstDigitsIdx)) {
				minutesStr.setCharAt(firstDigitsIdx, '0');
				c.set(Calendar.MINUTE, Integer.parseInt(minutesStr.toString()));
			}
			ms = c.getTimeInMillis();
		}
		System.out.println("基点日時: "+iso8601formatter.format(new Date(ms)));
		List<Long> msList = new ArrayList<Long>();
		for(int i=0; i<inputNum; i++) {
			msList.add(ms+intervalMillis*i);
		}

		// 全ての テレメータ観測所情報にデータ投入
		List<TelemeterpointInfo> points =  telemeterpointInfoService.findByLocalgovinfoid(localgovinfoid);
		for(TelemeterpointInfo point : points) {
			String type = null;
			if(Integer.valueOf(1).equals(point.itemkindcode)) {
				type = TelemeterService.RAIN_DATATYPE;
			}
			else if (Integer.valueOf(4).equals(point.itemkindcode)) {
				type = TelemeterService.RIVER_DATATYPE; 
			}
			else if (Integer.valueOf(7).equals(point.itemkindcode)) {
				type = TelemeterService.DAM_DATATYPE;
			}
			else continue;
			inputDemoData(point.id, type, msList.toArray(new Long[msList.size()]));
		}
	}

	protected void inputDemoData(Long pointId, String type, Long... msArray) {
		TelemeterpointInfo point = telemeterpointInfoService.findById(pointId); // 笠堀など
		if(point==null) fail("テレメータ観測所情報:"+pointId+"が見つかりません");
		TelemeterofficeInfo office = telemeterofficeInfoService.findById(point.telemeterofficeinfoid);
		point.telemeterofficeInfo = office;

		//File xml = new File("c:/Users/oku/Downloads/tm-21531-0000-201402211720-001-00000000000000.xml");
		for(Long ms : msArray) {
			File xml = createSampleXml(point, ms, type);

			// execute
			try {
				TelemeterserverInfo server = telemeterserverInfoService.findById(office.telemeterserverinfoid);
				String fname = xml.getName();
				URLConnection urlconn = xml.toURI().toURL().openConnection();
				telemeterService.receiveData(server, office, type, fname, urlconn);
				System.out.println("inputDemoData: pointId="+pointId
						+" type: "+type+"("+(TelemeterService .RAIN_DATATYPE.equals(type)?"RAIN":
							TelemeterService .RIVER_DATATYPE.equals(type)?"RIVER":
							TelemeterService .DAM_DATATYPE.equals(type)?"DAM": "unknown")+")"
						+ " time:"+iso8601formatter.format(new Date(ms)));
			} catch (Exception e) {
				throw new ServiceException(e);
			}
		}
	}


	/**
	 * 
	 * see https://www5.river.go.jp/guideline/RiverXMLschema/XMLschema_D.pdf
	 * @param point
	 * @param ms
	 * @param type
	 * @return
	 */
	protected File createSampleXml(TelemeterpointInfo point, Long ms, String type) {
		TelemeterofficeInfo office = point.telemeterofficeInfo;

		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmm");
		Date obsrvtnDate = new Date(ms);
		Calendar obsrvtnCalendar = Calendar.getInstance();
		obsrvtnCalendar.setTimeInMillis(ms);
		String stime = sdf.format(obsrvtnDate);
		
		SimpleDateFormat obsrvtnTimeFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
		String obsrvtnTime = obsrvtnTimeFormat.format(obsrvtnDate);

		try {
			File xml = File.createTempFile("telemeter-", ".xml");
			//xml.renameTo(new File(xml.getParentFile(), "sample-tm-"+office.officecode+"-0000-"+stime+"-"+type+"-00000000000000.xml"));
			xml = new File(FileUtil.getTmpDir(), "sample-tm-"+office.officecode+"-0000-"+stime+"-"+type+"-00000000000000.xml");
			System.out.println("sample xml: "+xml.getPath());
			
			PrintWriter pw = new PrintWriter(new BufferedWriter(new FileWriter(xml)));
			pw.println("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
			pw.println("<TMObsrvtnData xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xsi:noNamespaceSchemaLocation=\"TMObsrvtnData.xsd\">");
			{
				pw.println("<Header>");
				{
					pw.println("<Office officeCode=\""+office.officecode+"\">"+office.officename+"</Office>");
					pw.println("<ObsrvtnTime>"+obsrvtnTime+"</ObsrvtnTime>");
				}
				pw.println("</Header>");

				pw.println("<Body>");
				{
					if(TelemeterService.RAIN_DATATYPE.equals(type)) {
						pw.println("<ItemKind itemKindCode=\"1\" itemKindName=\"雨量\">");
						{
							pw.println("<ObsrvtnPointContainer obsrvtnPointFullCode=\""+point.pointcode+"\" obsrvtnPointName=\""+point.note+"\">");
							{
								int v = (int)(ThreadLocalRandom.current().nextDouble()*10); if(v==9) v=8;
								pw.println("<ItemData itemCode=\"10\" itemName=\"１０分雨量\" itemType=\"NumData\" unitName=\"mm/10M\">"+v+"</ItemData>");
								// 60分雨量はサンプルXMLがないため、想像で
								// 毎正時のみ、時間雨量を出力
								if(obsrvtnCalendar.get(Calendar.MINUTE)==0) {
									v = (int)(ThreadLocalRandom.current().nextDouble()*10); if(v==9) v=8;
									pw.println("<ItemData itemCode=\"30\" itemName=\"時間雨量\" itemType=\"NumData\" unitName=\"mm/60M\">"+v+"</ItemData>");
								}
								pw.println("<ItemData itemCode=\"70\" itemName=\"累加雨量\" itemType=\"NumData\" unitName=\"mm\">"+"%.2f".formatted(ThreadLocalRandom.current().nextDouble())+"</ItemData>");
								pw.println("<ItemData itemCode=\"80\" itemName=\"降雨検出時刻\" itemType=\"TimeData\" contentsCode=\"160\" contentsName=\"未収集\"></ItemData>");
							}
							pw.println("</ObsrvtnPointContainer>");
						}
						pw.println("</ItemKind>");
					}
					else if(TelemeterService.RIVER_DATATYPE.equals(type)) {
						pw.println("<ItemKind itemKindCode=\"4\" itemKindName=\"水位\">");
						{
							pw.println("<ObsrvtnPointContainer obsrvtnPointFullCode=\""+point.pointcode+"\" obsrvtnPointName=\""+point.note+"\">");
							{
								/*
							      <ObsrvtnPointContainer obsrvtnPointFullCode="2153100400003" obsrvtnPointName="保明新田">
							        <ItemData itemCode="10" itemName="河川水位" itemType="NumData" unitName="m">2.51</ItemData>
							        <ItemData itemCode="20" itemName="河川流量" itemType="NumData" unitName="m3/s">224.08</ItemData>
							        <ItemData itemCode="50" itemName="１０分水位変化量" itemType="NumData" unitName="m">0.00</ItemData>
							        <ItemData itemCode="80" itemName="１０分流量変化量" itemType="NumData" unitName="m3/s">0.00</ItemData>
							        <gnl_warn_stage name="水防団待機水位">5.2</gnl_warn_stage>
							        <warn_stage name="はん濫注意水位">5.6</warn_stage>
							        <spcl_warn_stage name="避難判断水位">7.16</spcl_warn_stage>
							        <dng_stage name="はん濫危険水位">8.42</dng_stage>
							        <dsgn_high_stage name="計画高水位">9.6</dsgn_high_stage>
							      </ObsrvtnPointContainer>
								 */
								pw.println("<ItemData itemCode=\"10\" itemName=\"河川水位\" itemType=\"NumData\" unitName=\"m\">"+(int)(ThreadLocalRandom.current().nextDouble()*10+ThreadLocalRandom.current().nextDouble()*10)/*(0～9)+(0～9)*/+"</ItemData>");
								pw.println("<ItemData itemCode=\"20\" itemName=\"河川流量\" itemType=\"NumData\" unitName=\"m3/s\">"+"%.2f".formatted(ThreadLocalRandom.current().nextDouble())+"</ItemData>");
								pw.println("<ItemData itemCode=\"50\" itemName=\"１０分水位変化量\" itemType=\"NumData\" unitName=\"m\">"+"%.2f".formatted(ThreadLocalRandom.current().nextDouble())+"</ItemData>");
								pw.println("<ItemData itemCode=\"80\" itemName=\"１０分流量変化量\" itemType=\"NumData\" unitName=\"m3/s\">"+"%.2f".formatted(ThreadLocalRandom.current().nextDouble())+"</ItemData>");
								pw.println("<gnl_warn_stage name=\"水防団待機水位\">8.2</gnl_warn_stage>");
								pw.println("<warn_stage name=\"はん濫注意水位\">8.7</warn_stage>");
								pw.println("<spcl_warn_stage name=\"避難判断水位\">9.5</spcl_warn_stage>");
								pw.println("<dng_stage name=\"はん濫危険水位\">11.08</dng_stage>");
								pw.println("<dsgn_high_stage name=\"計画高水位\">13.2</dsgn_high_stage>");
							}
							pw.println("</ObsrvtnPointContainer>");
						}
						pw.println("</ItemKind>");
					}
					else if(TelemeterService.DAM_DATATYPE.equals(type)) {
						pw.println("<ItemKind itemKindCode=\"7\" itemKindName=\"ダム諸量\">");
						{
							pw.println("<ObsrvtnPointContainer obsrvtnPointFullCode=\""+point.pointcode+"\" obsrvtnPointName=\""+point.note+"\">");
							{
								/*
								      <ObsrvtnPointContainer obsrvtnPointFullCode="2152800700001" obsrvtnPointName="大石ダム">
								        <ItemData itemCode="10" itemName="貯水位" itemType="NumData" unitName="m">156.00</ItemData>
								        <ItemData itemCode="20" itemName="貯水容量" itemType="NumData" unitName="1000m3">455</ItemData>
								        <ItemData itemCode="30" itemName="空容量" itemType="NumData" unitName="1000m3">14997</ItemData>
								        <ItemData itemCode="40" itemName="貯水率（利水容量）" itemType="NumData" unitName="%">3.0</ItemData>
								        <ItemData itemCode="50" itemName="全流入量" itemType="NumData" unitName="m3/s">4.54</ItemData>
								        <ItemData itemCode="70" itemName="全放流量" itemType="NumData" unitName="ｍ3/ｓ">4.54</ItemData>
								        <ItemData itemCode="80" itemName="ダム放流量" itemType="NumData" unitName="ｍ3/ｓ">0.00</ItemData>
								        <ItemData itemCode="120" itemName="発電使用水量" itemType="NumData" unitName="ｍ3/ｓ">4.54</ItemData>
								        <ItemData itemCode="150" itemName="貯水率（有効容量）" itemType="NumData" unitName="%">2.9</ItemData>
								      </ObsrvtnPointContainer>
								 */
								pw.println("<ItemData itemCode=\"10\" itemName=\"貯水位\" itemType=\"NumData\" unitName=\"m\">"+"%.2f".formatted(ThreadLocalRandom.current().nextDouble())+"</ItemData>");
								pw.println("<ItemData itemCode=\"20\" itemName=\"貯水容量\" itemType=\"NumData\" unitName=\"1000m3\">"+"%.2f".formatted(ThreadLocalRandom.current().nextDouble())+"</ItemData>");
								pw.println("<ItemData itemCode=\"30\" itemName=\"空容量\" itemType=\"NumData\" unitName=\"1000m3\">"+"%.2f".formatted(ThreadLocalRandom.current().nextDouble())+"</ItemData>");
								pw.println("<ItemData itemCode=\"40\" itemName=\"貯水率（利水容量）\" itemType=\"NumData\" unitName=\"%\">"+"%.2f".formatted(ThreadLocalRandom.current().nextDouble())+"</ItemData>");
								pw.println("<ItemData itemCode=\"50\" itemName=\"全流入量\" itemType=\"NumData\" unitName=\"m3/s\">"+"%.2f".formatted(ThreadLocalRandom.current().nextDouble())+"</ItemData>");
								pw.println("<ItemData itemCode=\"70\" itemName=\"全放流量\" itemType=\"NumData\" unitName=\"ｍ3/ｓ\">"+"%.2f".formatted(ThreadLocalRandom.current().nextDouble())+"</ItemData>");
								pw.println("<ItemData itemCode=\"80\" itemName=\"ダム放流量\" itemType=\"NumData\" unitName=\"ｍ3/ｓ\">"+"%.2f".formatted(ThreadLocalRandom.current().nextDouble())+"</ItemData>");
								pw.println("<ItemData itemCode=\"120\" itemName=\"発電使用水量\" itemType=\"NumData\" unitName=\"ｍ3/ｓ\">"+"%.2f".formatted(ThreadLocalRandom.current().nextDouble())+"</ItemData>");
								pw.println("<ItemData itemCode=\"150\" itemName=\"貯水率（有効容量）\" itemType=\"NumData\" unitName=\"%\">"+"%.2f".formatted(ThreadLocalRandom.current().nextDouble())+"</ItemData>");
							}
							pw.println("</ObsrvtnPointContainer>");
						}
						pw.println("</ItemKind>");
					}
					pw.println("</Body>");
				}
				pw.println("</TMObsrvtnData>");
			}
			pw.close();

			return xml;
		} catch (Exception e) {
			throw new ServiceException(e);
		}
	}
}
