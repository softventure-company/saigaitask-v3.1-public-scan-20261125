package jp.ecom_plat.saigaitask.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import jp.ecom_plat.map.db.AttrInfo;
import jp.ecom_plat.map.db.FeatureDB;
import jp.ecom_plat.map.db.LayerInfo;
import jp.ecom_plat.map.db.LayerInfo.TimeSeriesType;
import jp.ecom_plat.map.db.MapDB;
import jp.ecom_plat.map.db.UserInfo;
import jp.ecom_plat.saigaitask.AbstractTestCase;

import org.junit.jupiter.api.Test;
import org.seasar.framework.beans.util.BeanMap;

/**
 * TableServiceのテストクラス
 */
public class TableServiceTest extends AbstractTestCase {

	/**
	 * テスト対象のサービスクラス
	 */
	private TableService tableService;

	MapDB mapDB = MapDB.getMapDB();

	/**
	 * {@link TableService#selectAll(String)} で履歴データが取得されないことをテストする
	 */
	@Test
	public void testSelectALl() {
		LayerInfo layerInfo = createSampleHistoryLayerInfo();
		List<BeanMap> results = tableService.selectAll(layerInfo.layerId);

		System.out.format("%4s%4s%32s%32s\n", "gid", "_orgid", "timeFrom", "timeTo");
		for(BeanMap result : results) {
			System.out.format("%4s%4s%32s%32s\n", result.get("gid"), result.get("_orgid"), result.get("timeFrom"), result.get("timeTo"));
			//System.out.println(result.toString());
		}

		int expected = 3;
		assertEquals(expected, results.size());
	}

	/**
	 * サンプル履歴レイヤを作成して登録する.
	 * 地物を３件登録して１件更新する.
	 * @return サンプル履歴レイヤのレイヤ情報
	 */
	public LayerInfo createSampleHistoryLayerInfo() {
		LayerInfo layerInfo;
		try {
			layerInfo = new LayerInfo();
			layerInfo.layerId = mapDB.createFeatureTableName(LayerInfo.getLayerPrefix(0, LayerInfo.GROUPTYPE_LOCAL));
			layerInfo.name = "test";
			layerInfo.type = LayerInfo.TYPE_LOCAL;
			//属性項目追加
			String[] names = new String[]{"name", "value"};
			for (int i=0; i<names.length; i++) {
				AttrInfo attrInfo = new AttrInfo("attr"+i,
						names[i],
						AttrInfo.STATUS_DEFAULT,
						20,//size
						0,
						AttrInfo.DATATYPE_TEXT,
						"", //select
						true);
					layerInfo.addAttrInfo( attrInfo );
			}
			//_layerにLayerInfoの情報追加
			mapDB.insertLayerInfo(layerInfo);
			mapDB.createGeometryTable(layerInfo, "POINT");
			System.out.println(layerInfo.layerId);

			layerInfo = mapDB.getLayerInfo(layerInfo.layerId);

			// デモデータの投入
			List<Long> fids = new ArrayList<Long>();
			UserInfo userInfo = UserInfo.createGuestUser();
			HashMap<String, String> attributes = new HashMap<String, String>();
			attributes.put("attr0", "aaa"); fids.add(FeatureDB.insertFeature(userInfo, layerInfo.layerId, "POINT (130 35)", attributes));
			attributes.put("attr0", "bbb"); fids.add(FeatureDB.insertFeature(userInfo, layerInfo.layerId, "POINT (130 35)", attributes));
			attributes.put("attr0", "ccc"); fids.add(FeatureDB.insertFeature(userInfo, layerInfo.layerId, "POINT (130 35)", attributes));


			// 登録情報レイヤを履歴レイヤに全て変換する
			try {
				layerInfo.timeSeriesType = TimeSeriesType.HISTORY;
				mapDB.setTimeSeriesType(layerInfo);
				//DBの_layerを更新 属性情報は更新しない
				mapDB.updateLayerInfo( layerInfo );
			} catch(Exception e) {
				e.printStackTrace();
			}

			// 1件更新
			attributes.put("attr0", "aaa2");
			FeatureDB.updateFeatureAttribute(userInfo, layerInfo.layerId, fids.get(0), attributes, null);

			return layerInfo;
		} catch (Exception e) {
			return null;
		}
	}
}
