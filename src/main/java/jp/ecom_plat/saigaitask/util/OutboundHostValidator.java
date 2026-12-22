/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
package jp.ecom_plat.saigaitask.util;

import java.io.IOException;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * サーバから外部へ接続する際の接続先ホストを検証するユーティリティ.
 *
 * <p>SSRF(Server-side request forgery)対策として、接続先ホストを DNS 解決した全ての
 * IP アドレスを検査し、1つでも内部向けアドレス(ループバック・プライベート・リンクローカル等)で
 * あれば {@link MalformedURLException} をスローする。URI スキームの検証は
 * {@link UrlSchemeValidator} で行うこと。</p>
 *
 * <p>次の場合は内部向けアドレスでも接続を許可する。</p>
 * <ul>
 *   <li>PathInfo.properties / SaigaiTask.properties に設定された自システムの GeoServer・eコミマップの
 *       公開用パス(WMS / WFS / {@code /map/} 配下)への接続</li>
 *   <li>SaigaiTask.properties に {@code outbound.block-internal=false} を設定した場合(全て許可)</li>
 * </ul>
 *
 * <p>検証時と接続時で DNS の応答が変わる攻撃(DNS リバインディング)は防げない。</p>
 */
public final class OutboundHostValidator {

	private static final Logger logger = LogManager.getLogger(OutboundHostValidator.class);

	/** 内部向けアドレスへの接続を拒否するかどうかの設定キー(SaigaiTask.properties) */
	public static final String KEY_BLOCK_INTERNAL = "outbound.block-internal";

	/** eコミマップのパス */
	private static final String ECOMMAP_PATH = "/map/";

	/** 自システムのパスとして認めない表記("..", ";", "\\" と、それらや "/" のエンコード表記) */
	private static final Pattern UNSAFE_PATH = Pattern.compile("(?i)\\.\\.|;|\\\\|%(?:2e|2f|5c|3b|25)");

	private OutboundHostValidator() {
	}

	/**
	 * URL の接続先ホストを検証する.
	 * @param url URL
	 * @throws MalformedURLException URL にホストが無い、または接続先が内部向けアドレスの場合
	 * @throws IOException ホスト名を解決できない場合
	 */
	public static void checkHost(URL url) throws IOException {
		if (url == null) {
			throw new MalformedURLException("URL is null");
		}
		if (isOwnService(url)) {
			return;
		}
		checkHost(url.getHost());
	}

	/**
	 * 接続先ホストを検証する(FTP / SFTP 等、URL を使わない接続用).
	 * @param host ホスト名または IP アドレス
	 * @throws MalformedURLException ホストが空、または接続先が内部向けアドレスの場合
	 * @throws IOException ホスト名を解決できない場合
	 */
	public static void checkHost(String host) throws IOException {
		if (host == null || host.isEmpty()) {
			throw new MalformedURLException("URL host is empty");
		}
		if (!isBlockInternal()) {
			return;
		}
		// 全ての A/AAAA レコードを検査する(1つでも内部向けなら拒否)
		for (InetAddress address : InetAddress.getAllByName(host)) {
			if (isInternal(address)) {
				// 解決した IP アドレスは利用者に見せず、サーバログにのみ記録する
				logger.warn("SSRF: blocked outbound connection to internal address. address="
						+ address.getHostAddress());
				throw new MalformedURLException("Destination address not allowed: " + host);
			}
		}
	}

	/**
	 * 内部向けアドレスへの接続を拒否する設定かどうか.
	 * @return 明示的に false が設定されている場合のみ false
	 */
	static boolean isBlockInternal() {
		return !"false".equalsIgnoreCase(Config.getString(KEY_BLOCK_INTERNAL, "true").trim());
	}

	/**
	 * 内部向けアドレスかどうかを判定する.
	 * @param a IP アドレス
	 * @return 内部向け・予約済みのアドレスなら true
	 */
	static boolean isInternal(InetAddress a) {
		if (a.isAnyLocalAddress()			// 0.0.0.0, ::
				|| a.isLoopbackAddress()	// 127.0.0.0/8, ::1
				|| a.isLinkLocalAddress()	// 169.254.0.0/16(メタデータ), fe80::/10
				|| a.isSiteLocalAddress()	// 10/8, 172.16/12, 192.168/16, fec0::/10
				|| a.isMulticastAddress()) {
			return true;
		}
		byte[] b = a.getAddress();
		if (a instanceof Inet4Address) {
			return isReservedIPv4(b);
		}
		if ((b[0] & 0xfe) == 0xfc) {		// fc00::/7(ULA)
			return true;
		}
		// IPv4 を埋め込んだ IPv6 は、埋め込まれた IPv4 アドレスで判定する
		// (IPv4 射影 ::ffff:a.b.c.d は Java が Inet4Address に変換する)
		int offset = embeddedIPv4Offset(b);
		if (offset >= 0) {
			byte[] v4 = { b[offset], b[offset + 1], b[offset + 2], b[offset + 3] };
			try {
				return isInternal(InetAddress.getByAddress(v4));
			} catch (IOException e) {
				return true;
			}
		}
		return false;
	}

	private static boolean isReservedIPv4(byte[] b) {
		int b0 = b[0] & 0xff;
		int b1 = b[1] & 0xff;
		int b2 = b[2] & 0xff;
		return b0 == 0										// 0.0.0.0/8
				|| (b0 == 100 && (b1 & 0xc0) == 64)			// 100.64.0.0/10(CGNAT)
				|| (b0 == 192 && b1 == 0 && b2 == 0)		// 192.0.0.0/24
				|| (b0 == 198 && (b1 == 18 || b1 == 19))	// 198.18.0.0/15
				|| b0 >= 240;								// 予約済み・ブロードキャスト
	}

	/**
	 * @return IPv6 アドレスに埋め込まれた IPv4 アドレスの開始位置。埋め込みが無ければ -1
	 */
	private static int embeddedIPv4Offset(byte[] b) {
		if ((b[0] & 0xff) == 0x20 && b[1] == 0x02) {		// 2002::/16(6to4)
			return 2;
		}
		boolean nat64 = b[0] == 0 && b[1] == 0x64 && (b[2] & 0xff) == 0xff && (b[3] & 0xff) == 0x9b;	// 64:ff9b::/96
		boolean compatible = b[0] == 0 && b[1] == 0 && b[2] == 0 && b[3] == 0;							// ::/96
		if (!nat64 && !compatible) {
			return -1;
		}
		for (int i = 4; i < 12; i++) {
			if (b[i] != 0) {
				return -1;
			}
		}
		return 12;
	}

	/**
	 * サーバの設定ファイルに定義された、自システムの GeoServer・eコミマップの公開用パスかどうか.
	 * GeoServer の管理用 REST API 等、公開用以外のパスは対象にしない.
	 */
	private static boolean isOwnService(URL url) {
		// 設定値の末尾の "/" により先頭が "//" になる場合があるため、1つにまとめる
		String path = url.getPath().replaceFirst("^/+", "/");
		// パスの正規化の違いを利用した迂回を防ぐ
		if (UNSAFE_PATH.matcher(path).find()) {
			return false;
		}
		Set<String> origins = new LinkedHashSet<>();
		Set<String> paths = new LinkedHashSet<>();
		addOrigin(origins, Config.getLocalRootURL());
		addOrigin(origins, Config.getGeoServerURL());
		addOrigin(origins, Config.getString("ECOMIMAPURL"));
		for (String key : new String[] { "GEOSERVER_WMS", "GEOSERVER_WFS" }) {
			String value = Config.getPathInfoProperty(key);
			if (value == null || value.isEmpty()) {
				continue;
			}
			if (value.startsWith("/")) {
				int query = value.indexOf('?');
				paths.add(query < 0 ? value : value.substring(0, query));
			} else {
				URL configured = addOrigin(origins, value);
				if (configured != null) {
					paths.add(configured.getPath());
				}
			}
		}
		return origins.contains(origin(url)) && (path.startsWith(ECOMMAP_PATH) || paths.contains(path));
	}

	private static URL addOrigin(Set<String> origins, String configuredUrl) {
		if (configuredUrl == null || configuredUrl.isEmpty()) {
			return null;
		}
		try {
			URL url = new URL(configuredUrl.trim());
			origins.add(origin(url));
			return url;
		} catch (MalformedURLException e) {
			logger.warn("invalid URL in configuration: " + e.getMessage());
			return null;
		}
	}

	/**
	 * スキーム・ホスト・ポートを比較用の文字列にする.
	 */
	static String origin(URL url) {
		int port = url.getPort() < 0 ? url.getDefaultPort() : url.getPort();
		return url.getProtocol().toLowerCase(Locale.ROOT) + "://" + url.getHost().toLowerCase(Locale.ROOT) + ":" + port;
	}
}
