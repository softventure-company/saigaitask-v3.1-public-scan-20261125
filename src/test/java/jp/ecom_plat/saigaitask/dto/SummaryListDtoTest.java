package jp.ecom_plat.saigaitask.dto;

import static jp.ecom_plat.saigaitask.dto.SummaryListDto.VALUE_UNDEFINED;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import jp.ecom_plat.saigaitask.AbstractTestCase;

import org.junit.jupiter.api.Test;

public class SummaryListDtoTest extends AbstractTestCase {

	/**
	 * 合計をテスト
	 */
	@Test
	public void testListSummarySum() {
		// 集計対象リスト
		ListDto list = new ListDto();

		// データ列
		list.columnNames = new ArrayList<String>();
		list.columnNames.add("attr_sum_1"); // すべてのデータに問題がなく、昇順に並んでいる
		list.columnNames.add("attr_sum_2"); // すべてのデータに問題がなく、降順に並んでいる
		list.columnNames.add("attr_sum_3"); // 一部のデータが抜けている
		list.columnNames.add("attr_sum_4"); // 一部のデータに数字でない文字列が含まれている
		list.columnNames.add("attr_sum_5"); // データに数字が1つもない
		

		// データ行
		list.columnValues = new ArrayList<List<String>>();
		list.columnValues.add(Arrays.asList(new String[]{ "1", "10",  "1",  "L", ""}));
		list.columnValues.add(Arrays.asList(new String[]{ "2",  "9",  "2",  "2", ""}));
		list.columnValues.add(Arrays.asList(new String[]{ "3",  "8",  "3",  "3", ""}));
		list.columnValues.add(Arrays.asList(new String[]{ "4",  "7",   "", "3a", ""}));
		list.columnValues.add(Arrays.asList(new String[]{ "5",  "6",  "5",  "$", ""}));
		list.columnValues.add(Arrays.asList(new String[]{ "6",  "5",   "", "あ", ""}));
		list.columnValues.add(Arrays.asList(new String[]{ "7",  "4",  "7",   "", ""}));
		list.columnValues.add(Arrays.asList(new String[]{ "8",  "3",   "",   "", ""}));
		list.columnValues.add(Arrays.asList(new String[]{ "9",  "2",  "9",   "", ""}));
		list.columnValues.add(Arrays.asList(new String[]{"10",  "1", "10",   "", ""}));

		// 集計リスト
		SummaryListDto summaryList = new SummaryListDto();
		summaryList.addList("metadata_test", "テスト用リスト", list);

		// 集計の設定
		List<SummaryListDto.Calc> calcs = new ArrayList<SummaryListDto.Calc>();
		calcs.add(SummaryListDto.Calc.sum("attr_sum_1"));
		calcs.add(SummaryListDto.Calc.sum("attr_sum_2"));
		calcs.add(SummaryListDto.Calc.sum("attr_sum_3"));
		calcs.add(SummaryListDto.Calc.sum("attr_sum_4"));
		calcs.add(SummaryListDto.Calc.sum("attr_sum_5"));
		calcs.add(SummaryListDto.Calc.sum("attr_sum_notexists")); // 存在しない列の集計
		summaryList.calcs = calcs;

		// 集計を実行
		summaryList.summary();

		// 結果を評価
		List<String> values = summaryList.columnValues.get(0);
		int idx = 1; // 最初の列は、自治体名が入っている
		assertEquals("55", values.get(idx++));
		assertEquals("55", values.get(idx++));
		assertEquals("37", values.get(idx++));
		assertEquals("5", values.get(idx++));
		assertEquals("0", values.get(idx++));
		assertEquals(VALUE_UNDEFINED, values.get(idx++));
	}

	/**
	 * カウントをテスト
	 */
	@Test
	public void testListSummaryCount() {
		// 集計対象リスト
		ListDto list = new ListDto();

		// データ列
		list.columnNames = new ArrayList<String>();
		list.columnNames.add("attr_count_1"); // すべてのデータに問題がなく、昇順に並んでいる
		list.columnNames.add("attr_count_2"); // すべてのデータに問題がなく、降順に並んでいる
		list.columnNames.add("attr_count_3"); // 一部のデータが抜けている
		list.columnNames.add("attr_count_4"); // 一部のデータに数字でない文字列が含まれている
		list.columnNames.add("attr_count_5"); // データに数字が1つもない
		

		// データ行
		list.columnValues = new ArrayList<List<String>>();
		list.columnValues.add(Arrays.asList(new String[]{ "1", "10",  "1",  "L", ""}));
		list.columnValues.add(Arrays.asList(new String[]{ "2",  "9",  "2",  "2", ""}));
		list.columnValues.add(Arrays.asList(new String[]{ "3",  "8",  "3",  "3", ""}));
		list.columnValues.add(Arrays.asList(new String[]{ "4",  "7",   "", "3a", ""}));
		list.columnValues.add(Arrays.asList(new String[]{ "5",  "6",  "5",  "$", ""}));
		list.columnValues.add(Arrays.asList(new String[]{ "6",  "5",   "", "あ", ""}));
		list.columnValues.add(Arrays.asList(new String[]{ "7",  "4",  "7",   "", ""}));
		list.columnValues.add(Arrays.asList(new String[]{ "8",  "3",   "",   "", ""}));
		list.columnValues.add(Arrays.asList(new String[]{ "9",  "2",  "9",   "", ""}));
		list.columnValues.add(Arrays.asList(new String[]{"10",  "1", "10",   "", ""}));

		// 集計リスト
		SummaryListDto summaryList = new SummaryListDto();
		summaryList.addList("metadata_test", "テスト用リスト", list);

		// 集計の設定
		List<SummaryListDto.Calc> calcs = new ArrayList<SummaryListDto.Calc>();
		calcs.add(SummaryListDto.Calc.count("attr_count_1"));
		calcs.add(SummaryListDto.Calc.count("attr_count_2"));
		calcs.add(SummaryListDto.Calc.count("attr_count_3"));
		calcs.add(SummaryListDto.Calc.count("attr_count_4"));
		calcs.add(SummaryListDto.Calc.count("attr_count_5"));
		calcs.add(SummaryListDto.Calc.count("attr_count_notexists")); // 存在しない列の集計
		summaryList.calcs = calcs;

		// 集計を実行
		summaryList.summary();

		// 結果を評価
		List<String> values = summaryList.columnValues.get(0);
		int idx = 1; // 最初の列は、自治体名が入っている
		assertEquals("10", values.get(idx++));
		assertEquals("10", values.get(idx++));
		assertEquals( "7", values.get(idx++));
		assertEquals( "6", values.get(idx++));
		assertEquals( "0", values.get(idx++));
		assertEquals(VALUE_UNDEFINED, values.get(idx++));
	}

	/**
	 * 条件付きカウントをテスト
	 */
	@Test
	public void testListSummaryCountIF() {
		// 集計対象リスト
		ListDto list = new ListDto();

		// データ列
		list.columnNames = new ArrayList<String>();
		list.columnNames.add("attr_countif");

		// データ行
		list.columnValues = new ArrayList<List<String>>();
		list.columnValues.add(Arrays.asList(new String[]{""}));
		list.columnValues.add(Arrays.asList(new String[]{""}));
		list.columnValues.add(Arrays.asList(new String[]{"なし"}));
		list.columnValues.add(Arrays.asList(new String[]{"なし"}));
		list.columnValues.add(Arrays.asList(new String[]{"なし"}));
		list.columnValues.add(Arrays.asList(new String[]{"指示済み"}));
		list.columnValues.add(Arrays.asList(new String[]{"指示済み"}));
		list.columnValues.add(Arrays.asList(new String[]{"開設準備中"}));
		list.columnValues.add(Arrays.asList(new String[]{"開設準備中"}));
		list.columnValues.add(Arrays.asList(new String[]{"開設準備中"}));
		list.columnValues.add(Arrays.asList(new String[]{"開設準備中"}));
		list.columnValues.add(Arrays.asList(new String[]{"開設完了"}));
		list.columnValues.add(Arrays.asList(new String[]{"開設完了"}));
		list.columnValues.add(Arrays.asList(new String[]{"開設完了"}));
		list.columnValues.add(Arrays.asList(new String[]{"開設完了"}));
		list.columnValues.add(Arrays.asList(new String[]{"開設不能"}));
		list.columnValues.add(Arrays.asList(new String[]{"開設不能"}));
		list.columnValues.add(Arrays.asList(new String[]{"開設不能"}));
		list.columnValues.add(Arrays.asList(new String[]{"開設不能"}));
		list.columnValues.add(Arrays.asList(new String[]{"開設不能"}));
		list.columnValues.add(Arrays.asList(new String[]{"解消"}));
		list.columnValues.add(Arrays.asList(new String[]{"解消"}));
		list.columnValues.add(Arrays.asList(new String[]{"'"}));
		list.columnValues.add(Arrays.asList(new String[]{"8"}));
		list.columnValues.add(Arrays.asList(new String[]{"9"}));
		list.columnValues.add(Arrays.asList(new String[]{"10"}));

		// 集計リスト
		SummaryListDto summaryList = new SummaryListDto();
		summaryList.addList("metadata_test", "テスト用リスト", list);

		// 集計の設定
		List<SummaryListDto.Calc> calcs = new ArrayList<SummaryListDto.Calc>();
		calcs.add(SummaryListDto.Calc.count("attr_countif").condition(null)); // 空文字以外を全てカウント
		calcs.add(SummaryListDto.Calc.count("attr_countif").condition(""));    // 空文字以外を全てカウント
		calcs.add(SummaryListDto.Calc.count("attr_countif").condition("指示済み"));
		calcs.add(SummaryListDto.Calc.count("attr_countif").condition("開設準備中"));
		calcs.add(SummaryListDto.Calc.count("attr_countif").condition("開設完了"));
		calcs.add(SummaryListDto.Calc.count("attr_countif").condition("開設不能"));
		calcs.add(SummaryListDto.Calc.count("attr_countif").condition("解消"));
		calcs.add(SummaryListDto.Calc.count("attr_countif").condition("''")); // 引用符でくくったらその中を文字列として扱う
		calcs.add(SummaryListDto.Calc.count("attr_countif").condition("'")); // 引用符が１個の場合は、文字列として扱う
		calcs.add(SummaryListDto.Calc.count("attr_countif").condition("'\\''")); // 引用符の中で、引用符を使う場合は、\でエスケープする
		calcs.add(SummaryListDto.Calc.count("attr_countif").condition("開設準備中 OR 開設完了")); // 論理演算 OR
		calcs.add(SummaryListDto.Calc.count("attr_countif").condition("なし OR ''")); // 論理演算 OR
		calcs.add(SummaryListDto.Calc.count("attr_countif").condition("'なし' OR ''")); // 論理演算 OR
		summaryList.calcs = calcs;
		
		// 集計を実行
		summaryList.summary();

		// 結果を評価
		List<String> values = summaryList.columnValues.get(0);
		int idx = 1; // 最初の列は、自治体名が入っている
		assertEquals("24", values.get(idx++)); // 空文字以外を全てカウント
		assertEquals("24", values.get(idx++)); // 空文字以外を全てカウント
		assertEquals("2", values.get(idx++));  // 指示済み に等しい
		assertEquals("4", values.get(idx++));  // 開設準備中 に等しい
		assertEquals("4", values.get(idx++));  // 開設完了 に等しい
		assertEquals("5", values.get(idx++));  // 開設不能 に等しい
		assertEquals("2", values.get(idx++));  // 解消 に等しい
		assertEquals("2", values.get(idx++));  // 引用符でくくったらその中を文字列として扱う
		assertEquals("1", values.get(idx++));  // 引用符が１個の場合は、文字列として扱う
		assertEquals("1", values.get(idx++)); // 引用符の中で、引用符を使う場合は、\でエスケープする
		assertEquals("8", values.get(idx++)); // 論理演算 OR
		assertEquals("5", values.get(idx++)); // 論理演算 OR 後部は引用符付き
		assertEquals("5", values.get(idx++)); // 論理演算 OR 両方で引用符付き
	}
}
