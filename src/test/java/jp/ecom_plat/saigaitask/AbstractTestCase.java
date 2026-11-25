/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
package jp.ecom_plat.saigaitask;

import java.net.URI;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpSession;

import jp.ecom_plat.map.db.MapDB;

import org.seasar.extension.unit.S2TestCase;
import org.seasar.framework.container.ComponentDef;
import org.seasar.framework.util.StringUtil;

/**
 * テストクラスの抽象クラスです.
 */
abstract public class AbstractTestCase extends S2TestCase {

	@Resource protected HttpSession session;


	/**
	 * すべてのテストメソッドの前に呼び出されます.
	 */
	@Override
	protected void setUp() throws Exception {
		super.setUp();

		include("convention.dicon");
		include("aop.dicon");
		include("j2ee.dicon");
		include("s2jdbc.dicon");

		// DBの接続
		setupDataSource();

		// eコミのDB接続を初期化
		String dbServer = "localhost";
		int port = 45432;
		String dbName = "ecommap_saigaitask";
		String dbUser = "postgres";
		String dbPass = "";

		// jdbc.dicon に接続情報が設定されていれば取得
		ComponentDef dbComponentDef = getComponentDef("xaDataSource");
		if(dbComponentDef!=null) {
			String url = (String) dbComponentDef.getPropertyDef("URL").getValue();
			if(StringUtil.isNotEmpty(url)) {
				// JDBC URL から サーバ名/ポート番号/DB名 を取得
				if(url.startsWith("jdbc:")) url = url.substring("jdbc:".length());
				URI uri = new URI(url);
				dbServer = uri.getHost();
				if(-1<uri.getPort()) port = uri.getPort();
				dbName = uri.getPath().replace("/", "");
			}
			dbUser = (String) dbComponentDef.getPropertyDef("user").getValue();
			dbPass = (String) dbComponentDef.getPropertyDef("password").getValue();
		}

		System.out.println("DB: "+dbServer+":"+port+"/"+dbName);
		//System.out.println("DB: user=\""+dbUser+"\", pass=\""+dbPass+"\"");
		new MapDB(dbServer, port, dbName, dbUser, dbPass);
	}

	/**
	 * すべてのテストメソッドの後に呼び出されます.
	 */
	@Override
	protected void tearDown() throws Exception {
		super.tearDown();
	}
}
