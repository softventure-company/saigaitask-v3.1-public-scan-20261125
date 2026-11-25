package jp.ecom_plat.servlet;

import static org.junit.jupiter.api.Assertions.*;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import jp.ecom_plat.map.db.FeatureSearchCondition;
import jp.ecom_plat.map.servlet.SLDServlet2;

import org.geotools.factory.CommonFactoryFinder;
import org.geotools.styling.FeatureTypeStyle;
import org.geotools.styling.NamedLayer;
import org.geotools.styling.Rule;
import org.geotools.styling.SLDParser;
import org.geotools.styling.Style;
import org.geotools.styling.StyleFactory;
import org.geotools.styling.StyleFactoryImpl;
import org.geotools.styling.StyledLayerDescriptor;
import org.junit.jupiter.api.Test;
import org.opengis.filter.FilterFactory2;

public class SLDServlet2Test {

	// @see http://docs.geotools.org/latest/userguide/tutorial/map/style.html
	static StyleFactory sf = CommonFactoryFinder.getStyleFactory(null);
	static FilterFactory2 ff = CommonFactoryFinder.getFilterFactory2(null);

	@Test
	public void testToFilterKeywordsIsEqualsTo123() {
		String expected = "attr0=123";

		// check if valid keyword
		Vector<FeatureSearchCondition> conditions = FeatureSearchCondition.parseKeywordString(expected);
		assertNotNull(conditions);
		assertEquals(1, conditions.size());

		//<ogc:Filter>
		//  <ogc:PropertyIsEqualTo>
		//    <ogc:PropertyName>attr0</ogc:PropertyName>
		//    <ogc:Literal>123</ogc:Literal>
		//  </ogc:PropertyIsEqualTo>
		//</ogc:Filter>
		Rule rule = sf.createRule();
		rule.setFilter(ff.equal(ff.property("attr0"), ff.property("123")));

		String actual = SLDServlet2.toFilterKeywords(rule);
		assertEquals(expected, actual);
	}

	@Test
	public void testToFilterKeywordsIsEqualsToEmpty() {
		String expected = "attr0=";

		// check if valid keyword
		Vector<FeatureSearchCondition> conditions = FeatureSearchCondition.parseKeywordString(expected);
		assertNotNull(conditions);
		assertEquals(1, conditions.size());

		//<ogc:Filter>
		//  <ogc:PropertyIsEqualTo>
		//    <ogc:PropertyName>attr0</ogc:PropertyName>
		//    <ogc:Literal/>
		//  </ogc:PropertyIsEqualTo>
		//</ogc:Filter>

		Rule rule = sf.createRule();
		rule.setFilter(ff.equal(ff.property("attr0"), ff.property("")));

		String actual = SLDServlet2.toFilterKeywords(rule);
		assertEquals(expected, actual);
	}

	@Test
	public void testToFilterKeywordsIsNotEqualTo() {
		String expected = "attr0<>123";

		// check if valid keyword
		Vector<FeatureSearchCondition> conditions = FeatureSearchCondition.parseKeywordString(expected);
		assertNotNull(conditions);
		assertEquals(1, conditions.size());

		//<ogc:Filter>
		//  <ogc:PropertyIsNotEqualTo>
		//    <ogc:PropertyName>attr0</ogc:PropertyName>
		//    <ogc:Literal>123</ogc:Literal>
		//  </ogc:PropertyIsNotEqualTo>
		//</ogc:Filter>
		Rule rule = sf.createRule();
		rule.setFilter(ff.notEqual(ff.property("attr0"), ff.property("123")));

		String actual = SLDServlet2.toFilterKeywords(rule);
		assertEquals(expected, actual);
	}

	@Test
	public void testToFilterKeywordsIsLessThen() {
		String expected = "attr0<123";

		// check if valid keyword
		Vector<FeatureSearchCondition> conditions = FeatureSearchCondition.parseKeywordString(expected);
		assertNotNull(conditions);
		assertEquals(1, conditions.size());

		//<ogc:Filter>
		//  <ogc:PropertyIsLessThan>
		//    <ogc:PropertyName>attr0</ogc:PropertyName>
		//    <ogc:Literal>123</ogc:Literal>
		//  </ogc:PropertyIsLessThan>
		//</ogc:Filter>
		Rule rule = sf.createRule();
		rule.setFilter(ff.less(ff.property("attr0"), ff.property("123")));

		String actual = SLDServlet2.toFilterKeywords(rule);
		assertEquals(expected, actual);
	}

	@Test
	public void testToFilterKeywordsIsLessThenOrEqualTo() {
		String expected = "attr0<=123";

		// check if valid keyword
		Vector<FeatureSearchCondition> conditions = FeatureSearchCondition.parseKeywordString(expected);
		assertNotNull(conditions);
		assertEquals(1, conditions.size());

		//<ogc:Filter>
		//  <ogc:PropertyIsLessThanOrEqualTo>
		//    <ogc:PropertyName>attr0</ogc:PropertyName>
		//    <ogc:Literal>123</ogc:Literal>
		//  </ogc:PropertyIsLessThanOrEqualTo>
		//</ogc:Filter>
		Rule rule = sf.createRule();
		rule.setFilter(ff.lessOrEqual(ff.property("attr0"), ff.property("123")));

		String actual = SLDServlet2.toFilterKeywords(rule);
		assertEquals(expected, actual);
	}

	@Test
	public void testToFilterKeywordsIsGreaterThen() {
		String expected = "attr0>123";

		// check if valid keyword
		Vector<FeatureSearchCondition> conditions = FeatureSearchCondition.parseKeywordString(expected);
		assertNotNull(conditions);
		assertEquals(1, conditions.size());

		//<ogc:Filter>
		//  <ogc:PropertyIsGreaterThan>
		//    <ogc:PropertyName>attr0</ogc:PropertyName>
		//    <ogc:Literal>123</ogc:Literal>
		//  </ogc:PropertyIsGreaterThan>
		//</ogc:Filter>
		Rule rule = sf.createRule();
		rule.setFilter(ff.greater(ff.property("attr0"), ff.property("123")));

		String actual = SLDServlet2.toFilterKeywords(rule);
		assertEquals(expected, actual);
	}

	@Test
	public void testToFilterKeywordsIsGreaterThenOrEqualTo() {
		String expected = "attr0>=123";

		// check if valid keyword
		Vector<FeatureSearchCondition> conditions = FeatureSearchCondition.parseKeywordString(expected);
		assertNotNull(conditions);
		assertEquals(1, conditions.size());

		//<ogc:Filter>
		//  <ogc:PropertyIsGreaterThanOrEqualTo>
		//    <ogc:PropertyName>attr0</ogc:PropertyName>
		//    <ogc:Literal>123</ogc:Literal>
		//  </ogc:PropertyIsGreaterThanOrEqualTo>
		//</ogc:Filter>
		Rule rule = sf.createRule();
		rule.setFilter(ff.greaterOrEqual(ff.property("attr0"), ff.property("123")));

		String actual = SLDServlet2.toFilterKeywords(rule);
		assertEquals(expected, actual);
	}

	@Test
	public void testToFilterKeywordsIsNull() {
		String expected = "attr0 is null";

		// check if valid keyword
		Vector<FeatureSearchCondition> conditions = FeatureSearchCondition.parseKeywordString(expected);
		assertNotNull(conditions);
		assertEquals(1, conditions.size());
		for(FeatureSearchCondition condition : conditions) {
			try {
				System.out.println(condition.toJSON().toString());
			} catch(Exception e) {
				fail("Exception occured: "+e.getMessage());
				e.printStackTrace();
			}
		}

		//<ogc:Filter>
		//  <ogc:PropertyIsNull>
		//    <ogc:PropertyName>attr0</ogc:PropertyName>
		//  </ogc:PropertyIsNull>
		//</ogc:Filter>
		Rule rule = sf.createRule();
		rule.setFilter(ff.isNull(ff.property("attr0")));

		String actual = SLDServlet2.toFilterKeywords(rule);
		assertEquals(expected, actual);
	}

	@Test
	public void testToFilterKeywordsIsBetween() {
		// TODO: BETWEEN は 以上・以下 なのか、 未満・より大きい なのか？
		String expected = "attr1>123 and attr1<456";

		// check if valid keyword
		Vector<FeatureSearchCondition> conditions = FeatureSearchCondition.parseKeywordString(expected);
		assertNotNull(conditions);
		assertEquals(1, conditions.size());

		//<ogc:Filter>
		//  <ogc:PropertyIsNull>
		//    <ogc:PropertyName>attr0</ogc:PropertyName>
		//  </ogc:PropertyIsNull>
		//</ogc:Filter>
		Rule rule = sf.createRule();
		rule.setFilter(ff.between(ff.property("attr1"), ff.literal("123"), ff.literal("456")));

		String actual = SLDServlet2.toFilterKeywords(rule);
		assertEquals(expected, actual);
	}

	@Test
	public void testToFilterKeywordsBySLDFile() {
		try {
		    URL url = this.getClass().getResource("testToFilterKeywords.xml");

			//ClassLoader classLoader = getClass().getClassLoader();
			//File file = new File(classLoader.getResource(SLD_FILE).getFile());
			// テスト用SLDでURLのクエリにある & は要注意
			// &amp; にしないと
			// Caused by: org.xml.sax.SAXParseException; lineNumber: 372; columnNumber: 166; エンティティ"fg"への参照は';'デリミタで終了する必要があります。
			// といったエラーが発生する

			StyledLayerDescriptor sld = new SLDParser(new StyleFactoryImpl(), url).parseSLD();
			NamedLayer namedLayer = (NamedLayer)sld.getStyledLayers()[0];
			Style style = namedLayer.getStyles()[0];
			List<FeatureTypeStyle> fStyles = style.featureTypeStyles();
			List<Rule> rules = fStyles.get(0).rules();

			List<String> expecteds = new ArrayList<>();
			expecteds.add("attr0=123");

			for(int idx=0; idx<rules.size(); idx++) {
				Rule rule = rules.get(idx);
				String expected = expecteds.get(idx);
				String actual = SLDServlet2.toFilterKeywords(rule);
				System.out.println(actual);
				assertEquals(expected, actual);
			}
		} catch(Throwable e) {
			e.printStackTrace();
			fail(e.getMessage());
		}
	}
}
