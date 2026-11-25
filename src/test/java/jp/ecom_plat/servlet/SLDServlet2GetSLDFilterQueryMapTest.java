package jp.ecom_plat.servlet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.File;
import java.net.URL;
import java.util.Map;

import jp.ecom_plat.map.servlet.SLDServlet2;

import org.geotools.styling.SLDParser;
import org.geotools.styling.StyleFactoryImpl;
import org.geotools.styling.StyledLayerDescriptor;
import org.junit.jupiter.api.Test;

public class SLDServlet2GetSLDFilterQueryMapTest {

	/**
	 * 実際のSLDを使ってテスト
	 */
	@Test
	public void testToSLDFilterQuery() {
		try {
			//final String SLD_FILE = "jp/ecom_plat/map/servlet/testToFilterKeywords.xml";
			final String SLD_FILE = "/Users/oku/application/pleiades-4.4/workspace/SaigaiTask2-1504rc/src/test/java/jp/ecom_plat/servlet/testToFilterKeywords.xml";
			// テスト用SLDでURLのクエリにある & は要注意
			// &amp; にしないと
			// Caused by: org.xml.sax.SAXParseException; lineNumber: 372; columnNumber: 166; エンティティ"fg"への参照は';'デリミタで終了する必要があります。
			// といったエラーが発生する

			//ClassLoader loader = SLDServlet2Test.class.getClassLoader();
			//URL sldFileURL = loader.getResource(SLD_FILE);
			File sldFile = new File(SLD_FILE);
			if(sldFile.exists()==false) {
				String msg = "file not exists: "+sldFile.getAbsolutePath();
				System.out.println(msg);
				fail(msg);
				return;
			}
			//URL url = new URL("http://localhost:18080/map/sld?cid=2&mid=10&layer=c50&rule=c50:2:3:4:5");

			// 春日井の被災状況はフィルタの論理条件が多い
			//URL url = new URL("http://kasugai-demo.mapservice.jp/map/sld?WIDTH=44&HEIGHT=32&cid=2&mid=14&layer=c104&SCALE=1000&1489149936797");

			
			//URL url = new URL("http://localhost:18080/map/sld?cid=2&mid=10&layer=c50&rule=c50:2:3:4:5");
			//URL url = new URL("http://localhost:18080/map/sld?cid=2&mid=10&layer=c42&rule=c42:2:3:4:5");

			// レイヤIDの複数指定
			URL url = new URL("http://localhost:18080/map/sld?cid=2&mid=10&layer=c42,c50,c51&rule=c50:2:3:4:5,c42:2:3:4:5");

			// フィルタなし描画ルールのSLDの場合
			//URL url = new URL("http://localhost:18080/map/sld?cid=2&mid=10&layer=c51");

			// 描画ルール無しの場合
			//URL url = new URL("http://localhost:18080/map/sld?cid=2&mid=10&layer=c42&rule=c42:");

			//URL url = new URL("http://localhost:18080/map/sld?cid=2&mid=10&layer=c50&rule=c50:2:3:4:5");
			StyledLayerDescriptor sld = new SLDParser(new StyleFactoryImpl(), url).parseSLD();
			System.out.println(SLDServlet2.getSLDFilterQueryMap(sld));
		} catch(Throwable e) {
			e.printStackTrace();
			fail(e.getMessage());
		}
	}

	/**
	 * 属性による描画切替しない場合のスタイルは TRUE 固定
	 */
	@Test
	public void testGetSLDFilterQueryMap_DefaultRule() {
		try {
		    URL url = this.getClass().getResource("c51_DefaultStyle.xml");

		    Map<String, String> map = SLDServlet2.getSLDFilterQueryMap(url);
			System.out.println(map);

			String expectedName = "c51";
			String expected = "TRUE";
			assertEquals(expected, map.get(expectedName).toString());
		} catch(Throwable e) {
			e.printStackTrace();
			fail(e.getMessage());
		}
	}

	/**
	 * 属性による描画切替をする場合は ORで連結されている
	 */
	@Test
	public void testGetSLDFilterQueryMap_FilterRule() {
		try {
		    URL url = this.getClass().getResource("c42_FilterRule.xml");

		    Map<String, String> map = SLDServlet2.getSLDFilterQueryMap(url);
			System.out.println(map);

			String expectedName = "c42";
			String expected = "(attr21 = '未開設') OR (attr21 = '開設不能') OR (attr21 = '開設指示済') OR (attr21 = '開設済') OR (attr21 = '閉鎖') OR (attr21 = '常設')";

			String actual = map.get(expectedName).toString();
			assertEquals(expected, actual);
		} catch(Throwable e) {
			e.printStackTrace();
			fail(e.getMessage());
		}
	}

	/**
	 * 属性による描画切替でruleパラメータがない場合は描画ルールが無しとなる。
	 * この場合は FALSE 固定
	 */
	@Test
	public void testGetSLDFilterQueryMap_EmptyRule() {
		try {
		    URL url = this.getClass().getResource("c42_EmptyRule.xml");

		    Map<String, String> map = SLDServlet2.getSLDFilterQueryMap(url);
			System.out.println(map);

			String expectedName = "c42";
			String expected = "FALSE";
			String actual = map.get(expectedName).toString();
			assertEquals(expected, actual);
		} catch(Throwable e) {
			e.printStackTrace();
			fail(e.getMessage());
		}
	}

	/**
	 * 春日井の被災状況はフィルタの論理条件が多いのでテスト
	 */
	@Test
	public void testGetSLDFilterQueryMap_Kasugai() {
		try {
			URL url = new URL("http://kasugai-demo.mapservice.jp/map/sld?WIDTH=44&HEIGHT=32&cid=2&mid=14&layer=c104&SCALE=1000&1489149936797");

			Map<String, String> map = SLDServlet2.getSLDFilterQueryMap(url);
			System.out.println(map);

			String expectedName = "c104";
			String expected = "((attr6 = '土のう' AND (attr29 IS NULL  OR (attr29 != '対応中' AND attr29 != '対応済')))) OR ((attr6 = '土のう' AND attr29 = '対応中')) OR ((attr6 = '土のう' AND attr29 = '対応済')) OR ((attr6 = '冠水（道路）' AND (attr29 IS NULL  OR (attr29 != '対応中' AND attr29 != '対応済')))) OR ((attr6 = '冠水（道路）' AND attr29 = '対応中')) OR ((attr6 = '冠水（道路）' AND attr29 = '対応済')) OR ((attr6 = '床下' AND (attr29 IS NULL  OR (attr29 != '対応中' AND attr29 != '対応済')))) OR ((attr6 = '床下' AND attr29 = '対応中')) OR ((attr6 = '床下' AND attr29 = '対応済')) OR ((attr6 = '床上' AND (attr29 IS NULL  OR (attr29 != '対応中' AND attr29 != '対応済')))) OR ((attr6 = '床上' AND attr29 = '対応中')) OR ((attr6 = '床上' AND attr29 = '対応済')) OR ((attr6 = '土砂' AND (attr29 IS NULL  OR (attr29 != '対応中' AND attr29 != '対応済')))) OR ((attr6 = '土砂' AND attr29 = '対応中')) OR ((attr6 = '土砂' AND attr29 = '対応済')) OR ((attr6 = '倒木' AND (attr29 IS NULL  OR (attr29 != '対応中' AND attr29 != '対応済')))) OR ((attr6 = '倒木' AND attr29 = '対応中')) OR ((attr6 = '倒木' AND attr29 = '対応済')) OR ((attr6 = '河川越水' AND (attr29 IS NULL  OR (attr29 != '対応中' AND attr29 != '対応済')))) OR ((attr6 = '河川越水' AND attr29 = '対応中')) OR ((attr6 = '河川越水' AND attr29 = '対応済')) OR ((attr6 = '消毒剤' AND (attr29 IS NULL  OR (attr29 != '対応中' AND attr29 != '対応済')))) OR ((attr6 = '消毒剤' AND attr29 = '対応中')) OR ((attr6 = '消毒剤' AND attr29 = '対応済')) OR ((attr6 = '問い合わせ' AND (attr29 IS NULL  OR (attr29 != '対応中' AND attr29 != '対応済')))) OR ((attr6 = '問い合わせ' AND attr29 = '対応中')) OR ((attr6 = '問い合わせ' AND attr29 = '対応済')) OR ((attr6 = 'その他' AND (attr29 IS NULL  OR (attr29 != '対応中' AND attr29 != '対応済')))) OR ((attr6 = 'その他' AND attr29 = '対応中')) OR ((attr6 = 'その他' AND attr29 = '対応済')) OR ((attr6 != '土のう' AND attr6 != '冠水（道路）' AND attr6 != '床下' AND attr6 != '床上' AND attr6 != '土砂' AND attr6 != '倒木' AND attr6 != '河川越水' AND attr6 != '消毒剤' AND attr6 != '問い合わせ' AND attr6 != 'その他' AND (attr29 IS NULL  OR (attr29 != '対応中' AND attr29 != '対応済')))) OR ((attr6 != '土のう' AND attr6 != '冠水（道路）' AND attr6 != '床下' AND attr6 != '床上' AND attr6 != '土砂' AND attr6 != '倒木' AND attr6 != '河川越水' AND attr6 != '消毒剤' AND attr6 != '問い合わせ' AND attr6 != 'その他' AND attr29 = '対応中')) OR ((attr6 != '土のう' AND attr6 != '冠水（道路）' AND attr6 != '床下' AND attr6 != '床上' AND attr6 != '土砂' AND attr6 != '倒木' AND attr6 != '河川越水' AND attr6 != '消毒剤' AND attr6 != '問い合わせ' AND attr6 != 'その他' AND attr29 = '対応済'))";
			assertEquals(expected, map.get(expectedName).toString());
		} catch(Throwable e) {
			e.printStackTrace();
			fail(e.getMessage());
		}
	}

	/**
	 * 下記の様に複数レイヤのスタイルをまとめて取得する場合
	 * http://localhost:18080/map/sld?cid=2&mid=10&layer=c42,c50,c51&rule=c50:4:5,c42:2:3
	 */
	@Test
	public void testGetSLDFilterQueryMap_Complex() {
		try {
		    URL url = this.getClass().getResource("c42c50c51_ComplexRule.xml");

			Map<String, String> map = SLDServlet2.getSLDFilterQueryMap(url);
			System.out.println(map);

			{
				String expectedName = "c42";
				String expected = "(attr21 = '開設指示済') OR (attr21 = '開設済')";

				String actual = map.get(expectedName).toString();
				assertEquals(expected, actual);
			}

			{
				String expectedName = "c50";
				String expected = "(attr13 = '復旧済み') OR (attr13 = '迂回ルート')";

				String actual = map.get(expectedName).toString();
				assertEquals(expected, actual);
			}

			{
				String expectedName = "c51";
				String expected = "TRUE";

				String actual = map.get(expectedName).toString();
				assertEquals(expected, actual);
			}

		} catch(Throwable e) {
			e.printStackTrace();
			fail(e.getMessage());
		}
	}


	/**
	 * 大分県の避難所で parseInt を使ったSQLになったためテスト
	 * @see src/test/java/jp/ecom_plat/servlet/ooita_c14529.xml
	 */
	@Test
	public void testGetSLDFilterQueryMap_Ooita() {
		try {
			URL url = new URL("http://task3.bosai-cloud.jp/map/sld?WIDTH=44&HEIGHT=32&cid=34&mid=335&layer=c14529&SCALE=1000&1489149936797");

			Map<String, String> map = SLDServlet2.getSLDFilterQueryMap(url);
			System.out.println(map);
			
			// 
			//parseIntそのままの場合      : {c14529=((attr21 = '開設済' AND parseInt(attr28) >= 101)) OR ((attr21 = '開設済' AND (parseInt(attr28) >= 51 AND parseInt(attr28) <= 100))) OR ((attr21 = '開設済' AND (parseInt(attr28) >= 1 AND parseInt(attr28) <= 50))) OR ((attr21 = '未開設' OR attr21 = '閉鎖'))}
			//parseIntをCASTに置換する場合: {c14529=((attr21 = '開設済' AND (attr28)::integer >= 101)) OR ((attr21 = '開設済' AND ((attr28)::integer >= 51 AND (attr28)::integer <= 100))) OR ((attr21 = '開設済' AND ((attr28)::integer >= 1 AND (attr28)::integer <= 50))) OR ((attr21 = '未開設' OR attr21 = '閉鎖'))}

			String expectedName = "c14529";
			String expected = "((attr21 = '開設済' AND (attr28)::integer >= 101)) OR ((attr21 = '開設済' AND ((attr28)::integer >= 51 AND (attr28)::integer <= 100))) OR ((attr21 = '開設済' AND ((attr28)::integer >= 1 AND (attr28)::integer <= 50))) OR ((attr21 = '未開設' OR attr21 = '閉鎖'))";
			String actual = map.get(expectedName).toString();
			assertEquals(expected, actual);
		} catch(Throwable e) {
			e.printStackTrace();
			fail(e.getMessage());
		}
	}
}
