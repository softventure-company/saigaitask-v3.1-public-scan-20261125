/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
package jp.ecom_plat.saigaitask.util;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * リクエストパラメータを数値に変換し、値の範囲を検証するユーティリティ.
 *
 * <p>Code Scanning「User-controlled data in numeric cast」の横展開対応。
 * 外部入力を検証せずに数値へ変換していた箇所で使う。</p>
 *
 * <ul>
 * <li>数値でない値、値がない(null・空文字)、範囲外、NaN・Infinity は {@link InvalidParameterException} を投げる。</li>
 * <li>{@link InvalidParameterException} は呼出元で catch されなければ 400(Bad Request)になる。</li>
 * <li>例外メッセージにはパラメータ名だけを入れ、入力値は入れない(応答やログへの反射を防ぐ)。</li>
 * </ul>
 */
public class RequestParamUtil {

	/** ID として受け付ける最小値(0 は未選択として送られることがあるため許可する) */
	public static final long ID_MIN = 0L;

	private RequestParamUtil() {
	}

	/**
	 * 不正なリクエストパラメータ.
	 * 呼出元で catch されなければ 400 を返す。
	 */
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public static class InvalidParameterException extends IllegalArgumentException {
		private static final long serialVersionUID = 1L;

		/** パラメータ名 */
		private final String name;

		public InvalidParameterException(String name) {
			super("invalid parameter: " + name);
			this.name = name;
		}

		public String getName() {
			return name;
		}
	}

	// ---------------------------------------------------------------
	// 文字列 → 数値(単体テストから直接呼べるように公開する)
	// ---------------------------------------------------------------

	/**
	 * ID(0 以上の long)に変換する.
	 * @param value 入力値
	 * @param name パラメータ名(例外メッセージ用)
	 * @return ID
	 */
	public static long parseId(String value, String name) {
		return parseLongInRange(value, name, ID_MIN, Long.MAX_VALUE);
	}

	/**
	 * 範囲内の long に変換する.
	 */
	public static long parseLongInRange(String value, String name, long min, long max) {
		if (value == null || value.isEmpty()) throw new InvalidParameterException(name);
		long v;
		try {
			v = Long.parseLong(value);
		} catch (NumberFormatException e) {
			throw new InvalidParameterException(name);
		}
		if (v < min || v > max) throw new InvalidParameterException(name);
		return v;
	}

	/**
	 * 範囲内の int に変換する.
	 */
	public static int parseIntInRange(String value, String name, int min, int max) {
		if (value == null || value.isEmpty()) throw new InvalidParameterException(name);
		int v;
		try {
			v = Integer.parseInt(value);
		} catch (NumberFormatException e) {
			throw new InvalidParameterException(name);
		}
		if (v < min || v > max) throw new InvalidParameterException(name);
		return v;
	}

	/**
	 * 範囲内の有限な double に変換する. NaN・Infinity は不正とする.
	 */
	public static double parseDoubleInRange(String value, String name, double min, double max) {
		if (value == null || value.isEmpty()) throw new InvalidParameterException(name);
		double v;
		try {
			v = Double.parseDouble(value);
		} catch (NumberFormatException e) {
			throw new InvalidParameterException(name);
		}
		if (Double.isNaN(v) || Double.isInfinite(v) || v < min || v > max) {
			throw new InvalidParameterException(name);
		}
		return v;
	}

	/**
	 * 範囲内の有限な float に変換する. NaN・Infinity は不正とする.
	 */
	public static float parseFloatInRange(String value, String name, float min, float max) {
		if (value == null || value.isEmpty()) throw new InvalidParameterException(name);
		float v;
		try {
			v = Float.parseFloat(value);
		} catch (NumberFormatException e) {
			throw new InvalidParameterException(name);
		}
		if (Float.isNaN(v) || Float.isInfinite(v) || v < min || v > max) {
			throw new InvalidParameterException(name);
		}
		return v;
	}

	// ---------------------------------------------------------------
	// リクエストから取得して変換
	// ---------------------------------------------------------------

	/** リクエストパラメータを ID(0 以上の long)として取得する. */
	public static long getId(HttpServletRequest request, String name) {
		return parseId(request.getParameter(name), name);
	}

	/** リクエストパラメータを範囲内の int として取得する. */
	public static int getInt(HttpServletRequest request, String name, int min, int max) {
		return parseIntInRange(request.getParameter(name), name, min, max);
	}

	/** リクエストパラメータを範囲内の int として取得する. 値がない(null・空文字)ときは既定値を返す. */
	public static int getInt(HttpServletRequest request, String name, int min, int max, int defaultValue) {
		String value = request.getParameter(name);
		if (value == null || value.isEmpty()) return defaultValue;
		return parseIntInRange(value, name, min, max);
	}

	/** リクエストパラメータを範囲内の有限な double として取得する. */
	public static double getDouble(HttpServletRequest request, String name, double min, double max) {
		return parseDoubleInRange(request.getParameter(name), name, min, max);
	}

	/** リクエストパラメータを範囲内の有限な float として取得する. */
	public static float getFloat(HttpServletRequest request, String name, float min, float max) {
		return parseFloatInRange(request.getParameter(name), name, min, max);
	}
}
