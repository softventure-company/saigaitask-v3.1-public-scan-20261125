package jp.ecom_plat.saigaitask.service.ecommap;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Vector;

import jp.ecom_plat.map.db.FeatureSearchCondition;
import jp.ecom_plat.saigaitask.util.WMSUtil;
import net.sf.json.JSONObject;

import org.json.JSONArray;
import org.json.JSONException;
import org.junit.jupiter.api.Test;

/**
 * テレメータ受信サービスのテストクラス
 */
public class MapServiceTest {

/*
	{"condition":[{"comp":"~*","attrId":"attr1","value":"高台"}],"layerId":"c48","name":"属性検索：含む(施設名称~*高台 )（フィルタ条件にヒットしない方をグレーアウトにする）","filterinfoid":27,"buffer":0,"spatial":0}
	attr1 ilike '%高台%'

	{"condition":[{"comp":"!~*","attrId":"attr1","value":"高台"}],"layerId":"c48","name":"属性検索：含まない(施設名称!~*高台 )（フィルタ条件にヒットしない方をグレーアウトにする）","filterinfoid":28,"buffer":0,"spatial":0}
	attr1 not ilike '%高台%'

	{"condition":[{"comp":"=","attrId":"attr1","value":"桑の浜トンネル高台"}],"layerId":"c48","name":"属性検索：＝等しい(施設名称=桑の浜トンネル高台 )（フィルタ条件にヒットしない方をグレーアウトにする）","filterinfoid":29,"buffer":0,"spatial":0}
	attr1 = '桑の浜トンネル高台'

	{"condition":[{"comp":"<>","attrId":"attr1","value":"桑の浜トンネル高台"}],"layerId":"c48","name":"属性検索：<>異なる(施設名称<>桑の浜トンネル高台 )（フィルタ条件にヒットしない方をグレーアウトにする）","filterinfoid":30,"buffer":0,"spatial":0}
	attr1 <> '桑の浜トンネル高台'

	{"condition":[{"comp":"<=","attrId":"attr16","value":"50"}],"layerId":"c48","name":"属性検索：<=以下(要救助者人数<=50 )（フィルタ条件にヒットしない方をグレーアウトにする）","filterinfoid":31,"buffer":0,"spatial":0}
	parseLong(attr16) <= 50

	{"condition":[{"comp":">=","attrId":"attr16","value":"50"}],"layerId":"c48","name":"属性検索：>=以上(要救助者人数>=50 )（フィルタ条件にヒットしない方をグレーアウトにする）","filterinfoid":32,"buffer":0,"spatial":0}
	parseLong(attr16) >= 50

	{"condition":[{"comp":"<","attrId":"attr16","value":"50"}],"layerId":"c48","name":"属性検索：<より小さい(要救助者人数<50 )（フィルタ条件にヒットしない方をグレーアウトにする）","filterinfoid":33,"buffer":0,"spatial":0}
	parseLong(attr16) < 50

	{"condition":[{"comp":">","attrId":"attr16","value":"50"}],"layerId":"c48","name":"属性検索：>より大きい(要救助者人数>50 )（フィルタ条件にヒットしない方をグレーアウトにする）","filterinfoid":34,"buffer":0,"spatial":0}
	parseLong(attr16) > 50
*/
	// 東京駅 座標(WGS84) 緯度: 35.681236 経度: 139.767125
	double bufferX = 139.767125;
	double bufferY = 35.681236;

	@Test
	public void testCQLFilterAttrFukumu() throws JSONException {
		String filter = "施設名称：高台：含む";
		String layerId = "c48"; // 緊急避難場所
		String keywords = "attr1~*高台";
		JSONArray condition = new JSONArray();
		Vector<FeatureSearchCondition> vec = FeatureSearchCondition.parseKeywordString(keywords);
		for(FeatureSearchCondition c : vec) condition.put(c.toJSON());
		JSONObject json = new JSONObject();
		json.put("condition", condition.toString());
		String condvalue = json.toString();
		String cqlFilter = MapService.createCQLFilter(layerId, condvalue, bufferX, bufferY);
		System.out.println("[TEST] "+filter);
		System.out.println("keywords="+keywords);
		System.out.println("cqlFilter="+cqlFilter);
		System.out.println(getMapURL(cqlFilter));
		assertEquals("attr1 ilike '%高台%'", cqlFilter, filter);
	}

	@Test
	public void testCQLFilterAttrFukumanai() throws JSONException {
		String filter = "施設名称：高台：含まない";
		String layerId = "c48"; // 緊急避難場所
		String keywords = "attr1!~*高台";
		JSONArray condition = new JSONArray();
		Vector<FeatureSearchCondition> vec = FeatureSearchCondition.parseKeywordString(keywords);
		for(FeatureSearchCondition c : vec) condition.put(c.toJSON());
		JSONObject json = new JSONObject();
		json.put("condition", condition.toString());
		String condvalue = json.toString();
		String cqlFilter = MapService.createCQLFilter(layerId, condvalue, bufferX, bufferY);
		System.out.println("[TEST] "+filter);
		System.out.println("keywords="+keywords);
		System.out.println("cqlFilter="+cqlFilter);
		System.out.println(getMapURL(cqlFilter));
		assertEquals("attr1 not ilike '%高台%'", cqlFilter, filter);
	}

	@Test
	public void testCQLFilterAttrHitoshii() throws JSONException {
		String filter = "施設名称：桑の浜トンネル高台：＝等しい";
		String layerId = "c48"; // 緊急避難場所
		String keywords = "attr1=桑の浜トンネル高台";
		JSONArray condition = new JSONArray();
		Vector<FeatureSearchCondition> vec = FeatureSearchCondition.parseKeywordString(keywords);
		for(FeatureSearchCondition c : vec) condition.put(c.toJSON());
		JSONObject json = new JSONObject();
		json.put("condition", condition.toString());
		String condvalue = json.toString();
		String cqlFilter = MapService.createCQLFilter(layerId, condvalue, bufferX, bufferY);
		System.out.println("[TEST] "+filter);
		System.out.println("keywords="+keywords);
		System.out.println("cqlFilter="+cqlFilter);
		System.out.println(getMapURL(cqlFilter));
		assertEquals("attr1 <> '桑の浜トンネル高台'", cqlFilter, filter);
	}
	
	@Test
	public void testCQLFilterAttrKotonaru() throws JSONException {
		String filter = "施設名称：桑の浜トンネル高台：<>異なる";
		String layerId = "c48"; // 緊急避難場所
		String keywords = "attr1<>桑の浜トンネル高台";
		JSONArray condition = new JSONArray();
		Vector<FeatureSearchCondition> vec = FeatureSearchCondition.parseKeywordString(keywords);
		for(FeatureSearchCondition c : vec) condition.put(c.toJSON());
		JSONObject json = new JSONObject();
		json.put("condition", condition.toString());
		String condvalue = json.toString();
		String cqlFilter = MapService.createCQLFilter(layerId, condvalue, bufferX, bufferY);
		System.out.println("[TEST] "+filter);
		System.out.println("keywords="+keywords);
		System.out.println("cqlFilter="+cqlFilter);
		System.out.println(getMapURL(cqlFilter));
		assertEquals("attr1 <> '桑の浜トンネル高台'", cqlFilter, filter);
	}
	
/*
	{"condition":[],"layerId":"c33","isnot":true,"name":"空間検索(  実浸水（津波）状況（マルチ）に範囲と重なる 距離0m)（フィルタ条件にヒットした方をグレーアウトにする）","spatiallayer":[{"buffer":"0","type":1,"layer":"c10","logical":""}],"filterinfoid":19,"buffer":0,"spatial":0}
*/
	
	@Test
	public void testCQLFilterSpatialKasanaru() throws JSONException {
		String filter = "空間検索(  実浸水（津波）状況（マルチ）に範囲と重なる 距離0m)";
		String layerId = "c33"; // 避難勧告・避難指示の発令単位
		String condvalue = "{\"condition\":[],\"layerId\":\"c33\",\"isnot\":true,\"name\":\"空間検索(  実浸水（津波）状況（マルチ）に範囲と重なる 距離0m)（フィルタ条件にヒットした方をグレーアウトにする）\",\"spatiallayer\":[{\"buffer\":\"0\",\"type\":1,\"layer\":\"c10\",\"logical\":\"\"}],\"filterinfoid\":19,\"buffer\":0,\"spatial\":0}";
		String cqlFilter = MapService.createCQLFilter(layerId, condvalue, bufferX, bufferY);
		System.out.println("[TEST] "+filter);
		System.out.println("cqlFilter="+cqlFilter);
		System.out.println(getMapURL(cqlFilter));
		assertEquals("DWITHIN(the_geom,collectGeometries(queryCollection('c10','the_geom','INCLUDE')),0,meters)", cqlFilter, filter);
	}
	
	public String getMapURL(String cqlFilter) {
		return "http://2.3.saigaitask.fal/geoserver/wms?LAYERS=c48,c10&SERVICE=WMS&VERSION=1.3.0&REQUEST=GetMap&FORMAT=image/png&WIDTH=256&HEIGHT=256&CRS=EPSG%3A3857&BBOX=15795084.844473708,4765281.841278855,15809283.022477679,4771425.467427276&CQL_FILTER="+URLEncoder.encode(cqlFilter, StandardCharsets.UTF_8)+"%3BEXCLUDE&sld=http%3a%2f%2flocalhost%3a18080%2fmap%2fsld%3fcid%3d2%26mid%3d10";
	}
	
	@Test
	public void testConvertBufferMeterToDegree() {
		double bufferMeter = 100;
		double x = 140.77181850000002;
		double y = 40.95069982272548;
		double bufferDegree = WMSUtil.convertBufferMeterToDegree(bufferMeter, x, y);
		System.out.println(bufferDegree);
	}
}
