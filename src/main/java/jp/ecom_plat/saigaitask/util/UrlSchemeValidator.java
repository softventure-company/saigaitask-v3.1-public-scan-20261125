/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
package jp.ecom_plat.saigaitask.util;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * サーバから外部へ接続する URL の URI スキームを検証するユーティリティ.
 *
 * <p>SSRF(Server-side request forgery)対策として、利用者が指定・登録した URL へ
 * サーバから接続する箇所では、接続前に必ず本クラスでスキームを検証すること。
 * 許可されていないスキーム({@code file:} {@code jar:} {@code netdoc:} 等)の場合は
 * {@link MalformedURLException} をスローし、接続を行わない。</p>
 *
 * <p>本クラスは URI スキームのみを検証する。接続先ホストの IP アドレス
 * (プライベートアドレス等)の検証は {@link OutboundHostValidator} で行う。</p>
 */
public final class UrlSchemeValidator {

	/** HTTP 系の接続で許可するスキーム */
	public static final Set<String> HTTP_SCHEMES = Set.of("http", "https");

	/** FTP 系の接続で許可するスキーム */
	public static final Set<String> FTP_SCHEMES = Set.of("ftp", "ftps");

	/** SFTP の接続で許可するスキーム */
	public static final Set<String> SFTP_SCHEMES = Set.of("sftp");

	/** RFC 3986 の scheme = ALPHA *( ALPHA / DIGIT / "+" / "-" / "." ) */
	private static final Pattern SCHEME_PATTERN = Pattern.compile("^([A-Za-z][A-Za-z0-9+.\\-]*):");

	private UrlSchemeValidator() {
	}

	/**
	 * 文字列から URL を生成し、スキームが http / https であることを検証する.
	 * @param url URL 文字列
	 * @return 検証済みの URL
	 * @throws MalformedURLException URL が不正、またはスキームが許可されていない場合
	 */
	public static URL toHttpUrl(String url) throws MalformedURLException {
		return toUrl(url, HTTP_SCHEMES);
	}

	/**
	 * URL のスキームが http / https であることを検証する.
	 * @param url URL
	 * @return 引数の URL
	 * @throws MalformedURLException URL が null、またはスキームが許可されていない場合
	 */
	public static URL checkHttpUrl(URL url) throws MalformedURLException {
		return check(url, HTTP_SCHEMES);
	}

	/**
	 * 文字列から URL を生成し、スキームが許可スキームに含まれることを検証する.
	 * @param url URL 文字列
	 * @param allowedSchemes 許可するスキーム(小文字)
	 * @return 検証済みの URL
	 * @throws MalformedURLException URL が不正、またはスキームが許可されていない場合
	 */
	public static URL toUrl(String url, Set<String> allowedSchemes) throws MalformedURLException {
		if (url == null) {
			throw new MalformedURLException("URL is null");
		}
		return check(new URL(url), allowedSchemes);
	}

	/**
	 * URL のスキーム(実際の接続に使われるプロトコル)が許可スキームに含まれることを検証する.
	 * @param url URL
	 * @param allowedSchemes 許可するスキーム(小文字)
	 * @return 引数の URL
	 * @throws MalformedURLException URL が null、またはスキームが許可されていない場合
	 */
	public static URL check(URL url, Set<String> allowedSchemes) throws MalformedURLException {
		if (url == null) {
			throw new MalformedURLException("URL is null");
		}
		String protocol = url.getProtocol();
		if (!isAllowed(protocol, allowedSchemes)) {
			throw new MalformedURLException("URL scheme not allowed: " + protocol);
		}
		return url;
	}

	/**
	 * URL 文字列の先頭のスキームが許可スキームに含まれることを検証する.
	 *
	 * <p>{@code sftp:} のように {@link URL} で直接扱えないスキームを、
	 * 文字列置換して解析する前に検証するために使用する。</p>
	 * @param url URL 文字列
	 * @param allowedSchemes 許可するスキーム(小文字)
	 * @return 検証済みのスキーム(小文字)
	 * @throws MalformedURLException URL が null、スキームが無い、またはスキームが許可されていない場合
	 */
	public static String checkScheme(String url, Set<String> allowedSchemes) throws MalformedURLException {
		if (url == null) {
			throw new MalformedURLException("URL is null");
		}
		Matcher m = SCHEME_PATTERN.matcher(url);
		if (!m.find()) {
			throw new MalformedURLException("URL scheme not found");
		}
		String scheme = m.group(1);
		if (!isAllowed(scheme, allowedSchemes)) {
			throw new MalformedURLException("URL scheme not allowed: " + scheme);
		}
		return scheme.toLowerCase(Locale.ROOT);
	}

	/**
	 * スキームが許可スキームに含まれるかを判定する(大文字小文字は区別しない).
	 * @param scheme スキーム
	 * @param allowedSchemes 許可するスキーム(小文字)
	 * @return 許可されていれば true
	 */
	public static boolean isAllowed(String scheme, Set<String> allowedSchemes) {
		if (scheme == null || allowedSchemes == null) {
			return false;
		}
		return allowedSchemes.contains(scheme.toLowerCase(Locale.ROOT));
	}
}
