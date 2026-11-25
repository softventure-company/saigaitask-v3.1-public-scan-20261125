package jp.ecom_plat.saigaitask.service.db;

import static org.junit.jupiter.api.Assertions.*;

import jp.ecom_plat.saigaitask.entity.db.MapmasterInfo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.runner.RunWith;
import org.seasar.framework.unit.PreparationType;
import org.seasar.framework.unit.Seasar2;

@RunWith(Seasar2.class)
public class MapmasterInfoServiceTest {

	private MapmasterInfoService mapmasterInfoService;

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
	    //ctx.setPreparationType(PreparationType.ALL_REPLACE);
	}

	/**
	 * 各テストメソッドが呼び出さた後に実行されるメソッド
	 * @throws java.lang.Exception
	 */
	protected void tearDown() throws Exception {
	}

	/**
	 * ID=0は見つかるはず
	 */
	public void testFindById() {
		// ID 0 は必ずある
		MapmasterInfo result = mapmasterInfoService.findById(0L);
		assertNotNull(result);
	}

	/**
	 * ID=0の削除フラグを使って更新チェック.
	 * ロールバックされるので更新自体は問題なし
	 */
	public void testUpdate() {
		// ID 0 は必ずある
		MapmasterInfo result = mapmasterInfoService.findById(0L);
		assertNotNull(result);
		assertNotSame(true, result.deleted);

		// 削除フラグを立てて更新
		result.deleted  = true;
		mapmasterInfoService.update(result);

		// 再度、DBから取得
		result = mapmasterInfoService.findById(0L);
		assertNotNull(result);

		// 更新されているはず
		assertTrue(result.deleted);
	}

	/**
	 * ID=0はみつかるはず
	 */
	public void testFindByNotDeletedId() {
		// ID 0 は必ずある
		MapmasterInfo result = mapmasterInfoService.findByNotDeletedId(0L);
		assertNotNull(result);
		assertNotSame(true, result.deleted);
	}

	/**
	 * ID=0の削除フラグを使って、削除済みが取得されていないかチェック
	 */
	public void testFindByNotDeletedId2() {
		// ID 0 は必ずある
		MapmasterInfo result = mapmasterInfoService.findByNotDeletedId(0L);
		assertNotNull(result);
		assertNotSame(true, result.deleted);

		// 削除フラグを立てて更新
		result.deleted  = true;
		mapmasterInfoService.update(result);

		// 再度、DBから取得
		result = mapmasterInfoService.findByNotDeletedId(0L);

		// 取得できないはず
		assertNull(result);
	}
}
