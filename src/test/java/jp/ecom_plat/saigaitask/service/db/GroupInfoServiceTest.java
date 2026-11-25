/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
package jp.ecom_plat.saigaitask.service.db;

import static org.seasar.framework.unit.S2Assert.*;

import java.util.ArrayList;
import java.util.List;

import jp.ecom_plat.saigaitask.entity.Names;
import jp.ecom_plat.saigaitask.entity.db.GroupInfo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.runner.RunWith;
import org.seasar.extension.dataset.DataSet;
import org.seasar.extension.dataset.DataTable;
import org.seasar.extension.jdbc.name.PropertyName;
import org.seasar.framework.beans.util.Beans;
import org.seasar.framework.unit.DataAccessor;
import org.seasar.framework.unit.PreparationType;
import org.seasar.framework.unit.Seasar2;
import org.seasar.framework.unit.TestContext;

//import org.seasar.framework.unit.annotation.TxBehavior;
//import org.seasar.framework.unit.annotation.TxBehaviorType;

/**
 *
 */
@RunWith(Seasar2.class)
public class GroupInfoServiceTest {

	/**
	 * テスト環境へのアクセス API を提供してくれるコンポーネント
	 */
	private TestContext ctx;

	/**
	 * Excel ファイルや Table へのアクセス API を提供してくれるコンポーネント
	 */
	private DataAccessor accessor;

	/**
	 * テスト対象のサービスクラス
	 */
	private GroupInfoService groupInfoService;


	/**
	 * このテストクラスの最初のテストメソッドが呼び出される前に実行されるメソッド
	 * @throws java.lang.Exception
	 */
	protected static void setUpBeforeClass() throws Exception {
	}

	/**
	 * このテストクラスの最後のテストメソッドが呼び出された後に実行されるメソッド
	 * @throws java.lang.Exception
	 */
	protected static void tearDownAfterClass() throws Exception {
	}

	/**
	 * 各テストメソッドが呼び出される前に実行されるメソッド
	 * @throws java.lang.Exception
	 */
	protected void setUp() throws Exception {
	}

	/**
	 * 各テストメソッドが呼び出される前に実行されるメソッド
	 * @throws java.lang.Exception
	 */
	@BeforeEach
	public void before() throws Exception {
		// 下記宣言を行うと、テスト時にテーブルを空にしてからテストを行う
		// テスト終了時にロールバックされる
	    ctx.setPreparationType(PreparationType.ALL_REPLACE);
	}

	/**
	 * 各テストメソッドが呼び出さた後に実行されるメソッド
	 * @throws java.lang.Exception
	 */
	protected void tearDown() throws Exception {
	}

	/**
	 * {@link jp.ecom_plat.saigaitask.service.db.GroupInfoService#findById(java.lang.Long)} のためのテスト・メソッド。
	 */
// 下記アノテーションを付与すると、投入したテストデータはテスト終了後もDBに残る（ロールバックされない）
//	@TxBehavior(TxBehaviorType.NONE)
	public void testFindById() {
		DataSet expectedDataSet = ctx.getExpected();
		GroupInfo result = groupInfoService.findById(255L);
		assertEquals(expectedDataSet, result);
	}

	/**
	 * {@link jp.ecom_plat.saigaitask.service.db.GroupInfoService#findByNotDeletedId(java.lang.Long)} のためのテスト・メソッド。
	 */
	public void testFindByNotDeletedId() {
		DataSet expectedDataSet = ctx.getExpected();
		GroupInfo result = groupInfoService.findById(255L);
		assertEquals(expectedDataSet, result);

		GroupInfo result2 = groupInfoService.findById(256L);
		assertEquals(null, result2);


	}

	/**
	 * {@link jp.ecom_plat.saigaitask.service.db.GroupInfoService#getNameByID(long)} のためのテスト・メソッド。
	 */
	public void testGetNameByID() {
		DataSet expectedDataSet = ctx.getExpected();
		String result = groupInfoService.getNameByID(255L);
		assertEquals(expectedDataSet.getTable("group_info").getRow(0).getValue("name"), result);

		String resultZero = groupInfoService.getNameByID(0L);
		assertNotSame(expectedDataSet.getTable("group_info").getRow(0).getValue("name"), resultZero);
		assertEquals("共通", resultZero);
	}
//
//	/**
//	 * {@link jp.ecom_plat.saigaitask.service.db.GroupInfoService#findByLocalgovInfoIdAndValid(long)} のためのテスト・メソッド。
//	 */
//	public void testFindByLocalgovInfoIdAndValidLong() {
//		fail("まだ実装されていません");
//	}
//
//	/**
//	 * {@link jp.ecom_plat.saigaitask.service.db.GroupInfoService#findByLocalgovInfoIdAndValid(long, boolean)} のためのテスト・メソッド。
//	 */
//	public void testFindByLocalgovInfoIdAndValidLongBoolean() {
//		fail("まだ実装されていません");
//	}
//
//	/**
//	 * {@link jp.ecom_plat.saigaitask.service.db.GroupInfoService#findByLoginIdAndPasswordAndValid(long, java.lang.String)} のためのテスト・メソッド。
//	 */
//	public void testFindByLoginIdAndPasswordAndValid() {
//		fail("まだ実装されていません");
//	}
//
//	/**
//	 * {@link jp.ecom_plat.saigaitask.service.db.GroupInfoService#findByLocalgovInfoIdAll(long)} のためのテスト・メソッド。
//	 */
//	public void testFindByLocalgovInfoIdAll() {
//		fail("まだ実装されていません");
//	}
//
//	/**
//	 * {@link jp.ecom_plat.saigaitask.service.db.GroupInfoService#findByLocalgovInfoIdAndAdmin(java.lang.Long)} のためのテスト・メソッド。
//	 */
//	public void testFindByLocalgovInfoIdAndAdmin() {
//		fail("まだ実装されていません");
//	}
//
//	/**
//	 * {@link jp.ecom_plat.saigaitask.service.db.GroupInfoService#findByLocalgovinfoid(java.lang.Long)} のためのテスト・メソッド。
//	 */
//	public void testFindByLocalgovinfoid() {
//		fail("まだ実装されていません");
//	}
//
//	/**
//	 * {@link jp.ecom_plat.saigaitask.service.db.GroupInfoService#getNameMap(long)} のためのテスト・メソッド。
//	 */
//	public void testGetNameMap() {
//		fail("まだ実装されていません");
//	}
//
//	/**
//	 * {@link jp.ecom_plat.saigaitask.service.db.GroupInfoService#getIDWhichSmallestDisporderByLocalGovInfoID(long)} のためのテスト・メソッド。
//	 */
//	public void testGetIDWhichSmallestDisporderByLocalGovInfoID() {
//		fail("まだ実装されていません");
//	}
//
//	/**
//	 * {@link jp.ecom_plat.saigaitask.service.db.GroupInfoService#getLargestDisporderByLocalGovInfoID(long)} のためのテスト・メソッド。
//	 */
//	public void testGetLargestDisporderByLocalGovInfoID() {
//		fail("まだ実装されていません");
//	}
//
//	/**
//	 * {@link jp.ecom_plat.saigaitask.service.db.GroupInfoService#up(jp.ecom_plat.saigaitask.entity.db.GroupInfo)} のためのテスト・メソッド。
//	 */
//	public void testUp() {
//		fail("まだ実装されていません");
//	}
//
//	/**
//	 * {@link jp.ecom_plat.saigaitask.service.db.GroupInfoService#down(jp.ecom_plat.saigaitask.entity.db.GroupInfo)} のためのテスト・メソッド。
//	 */
//	public void testDown() {
//		fail("まだ実装されていません");
//	}
//
//	/**
//	 * {@link jp.ecom_plat.saigaitask.service.db.GroupInfoService#sortDisporderOnLocalGovInfo(long)} のためのテスト・メソッド。
//	 */
//	public void testSortDisporderOnLocalGovInfo() {
//		fail("まだ実装されていません");
//	}
//
//	/**
//	 * {@link jp.ecom_plat.saigaitask.service.db.GroupInfoService#getCount(java.util.Map)} のためのテスト・メソッド。
//	 */
//	public void testGetCountMapOfStringObject() {
//		fail("まだ実装されていません");
//	}
//
//	/**
//	 * {@link jp.ecom_plat.saigaitask.service.db.GroupInfoService#findByCondition(java.util.Map, java.lang.String, java.lang.String, java.lang.Integer, java.lang.Integer)} のためのテスト・メソッド。
//	 */
//	public void testFindByConditionMapOfStringObjectStringStringIntegerInteger() {
//		fail("まだ実装されていません");
//	}
//
//	/**
//	 * {@link jp.ecom_plat.saigaitask.service.db.GroupInfoService#getLargestDisporder(java.util.Map)} のためのテスト・メソッド。
//	 */
//	public void testGetLargestDisporder() {
//		fail("まだ実装されていません");
//	}
//
	/**
	 * {@link jp.ecom_plat.saigaitask.service.db.GroupInfoService#update(jp.ecom_plat.saigaitask.entity.db.GroupInfo, org.seasar.extension.jdbc.name.PropertyName<>[])} のためのテスト・メソッド。
	 */
	public void testUpdateGroupInfoPropertyNameOfQArray() {
		GroupInfo entity = new GroupInfo();
		PropertyName<?>[] updateExcludesAry = null;
		List<PropertyName<?>> updateExcludesList = new ArrayList<PropertyName<?>>();

		// 更新データ作成
		GroupInfo baseEntity = groupInfoService.findById(255L);
		Beans.copy(baseEntity, entity).execute();
		entity.name = "更新ユーザ";
		entity.ecomuser = "updateuser";
		entity.admin = false;
		entity.headoffice = true;
		entity.note = "更新";
		entity.disporder = 2;
		entity.valid = false;
		entity.deleted = false;
		entity.password = "hoge";
		entity.ecompass = "hoge";

		// 更新対象外
		updateExcludesList.add(Names.groupInfo().password());
		updateExcludesList.add(Names.groupInfo().ecompass());
		updateExcludesAry = updateExcludesList.toArray(new PropertyName[updateExcludesList.size()]);

		// 更新
		int updateCount = groupInfoService.update(entity, updateExcludesAry);

		// テスト
		DataSet expectedDataSet = ctx.getExpected();
		// 更新件数確認
		assertEquals(1, updateCount);

		// 更新内容確認
		GroupInfo updateEntury = groupInfoService.findById(255L);
		assertEquals(expectedDataSet, updateEntury);

	    // 副作用の検証
	    // テスト対象を実行後にデータベースがどうなっているべきかの検証
	    DataTable tbl = accessor.readDbByTable("group_info");
	    DataSet xls = accessor.readXls(ctx.getTestClassShortName() + "_"
	        + ctx.getTestMethodName() + "_SideEffect" + ".xls");
	    assertEquals(xls.getTable("group_info"), tbl);
	}
//
//	/**
//	 * {@link jp.ecom_plat.saigaitask.service.db.GroupInfoService#insertBySQL(jp.ecom_plat.saigaitask.entity.db.GroupInfo)} のためのテスト・メソッド。
//	 */
//	public void testInsertBySQL() {
//		fail("まだ実装されていません");
//	}
//
//	/**
//	 * {@link jp.ecom_plat.saigaitask.service.db.GroupInfoService#insertBatchSQL()} のためのテスト・メソッド。
//	 */
//	public void testInsertBatchSQL() {
//		fail("まだ実装されていません");
//	}
//
//	/**
//	 * {@link jp.ecom_plat.saigaitask.service.db.GroupInfoService#check()} のためのテスト・メソッド。
//	 */
//	public void testCheck() {
//		fail("まだ実装されていません");
//	}
//
//	/**
//	 * {@link jp.ecom_plat.saigaitask.service.db.GroupInfoService#deleteLogically(jp.ecom_plat.saigaitask.entity.db.GroupInfo)} のためのテスト・メソッド。
//	 */
//	public void testDeleteLogicallyGroupInfo() {
//		fail("まだ実装されていません");
//	}

}
