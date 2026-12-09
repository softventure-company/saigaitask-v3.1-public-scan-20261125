/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
package jp.ecom_plat.saigaitask.action.page.map;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;

import jakarta.annotation.Resource;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.seasar.framework.util.Base64Util;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;

import jp.ecom_plat.saigaitask.action.AbstractAction;
import jp.ecom_plat.saigaitask.entity.db.ExternalmapdataInfo;
import jp.ecom_plat.saigaitask.form.page.map.WmsAuthForm;
import jp.ecom_plat.saigaitask.service.db.AuthorizationInfoService;
import jp.ecom_plat.saigaitask.service.db.ExternalmapdataInfoService;
import jp.ecom_plat.saigaitask.util.UrlSchemeValidator;

/**
 * eコミのWMSAuthに相当するアクションクラスです.
 * このActionは、認証付き外部サイト用です
 *
 */
@jp.ecom_plat.saigaitask.action.RequestScopeController
public class ExternalWmsAuthAction extends AbstractAction {

	protected WmsAuthForm wmsAuthForm;

	//
	@Resource protected ExternalmapdataInfoService externalmapdataInfoService;
	// 認証情報サービス
	@Resource protected AuthorizationInfoService authorizationInfoService;

	protected Logger getLogger() {
		return LogManager.getLogger(ExternalWmsAuthAction.class);
	}

	/**
	 * WMSAuthアクションの実行メソッド
	 * TODO: レイヤアクセス権限の認証
	 * @return null(フォワードしない)
	 */
	@org.springframework.web.bind.annotation.RequestMapping(value={"/page/map/externalWmsAuth","/page/map/externalWmsAuth/index"})
	public ResponseEntity<byte[]> index(Map<String,Object>model,
			@ModelAttribute WmsAuthForm wmsAuthForm, BindingResult bindingResult) {

		Logger logger = getLogger();

		// ?url=以降にリクエスト情報が入っている
		String req_url = request.getParameter("url");
		if(req_url == null){
			return null;
		}
		// メタデータID
		String metadataId = request.getParameter("metadataid");
		// 外部地図情報ID
		String externalmapdatainfoid = request.getParameter("externalmapdatainfoid");
		// JS側でパラメータチェックしているので無い事は有り得ない
		if(externalmapdatainfoid == null || metadataId == null) return null;

		// 特定パラメータ以外のパラメータを格納
		StringBuilder exProperty = new StringBuilder();
		Enumeration<String> reqNames = request.getParameterNames();
		while (reqNames.hasMoreElements()){
			String name = (String)reqNames.nextElement();
			// エンコードされたURLとmetadataid, wmsproxyは何もしない
			if(name.equals("url")) continue;
			if(name.equals("metadataid")) continue;
			if(name.equals("wmsproxy")) continue;
			if(name.equals("externalmapdatainfoid")) continue;
			// 配列対応はしない
			String val = request.getParameter(name);
			exProperty.append("&");
			exProperty.append(name);
			exProperty.append("=");
			exProperty.append(val);
		}

		// Proxy
		URL url = null;
		try {
			// メタデータに紐付く認証情報を取得する
			String authorizationHeader = "";
			if(session.getAttribute("Externalmapdatainfoid_" + loginDataDto.getLocalgovinfoid() + "_" + metadataId) != null){
				authorizationHeader = (String)session.getAttribute("Externalmapdatainfoid_" + loginDataDto.getLocalgovinfoid() + "_" + metadataId);
			}else{
				// 認証情報のセッションを登録
				ExternalmapdataInfo externalmapdataInfo = externalmapdataInfoService.findMapAuthById(Long.valueOf(externalmapdatainfoid));
				if(externalmapdataInfo.authorizationInfo != null){
					String authData = externalmapdataInfo.authorizationInfo.username + ":" + externalmapdataInfo.authorizationInfo.userpass;
					session.setAttribute("Externalmapdatainfoid_" + loginDataDto.getLocalgovinfoid() + "_" + externalmapdataInfo.metadataid, "Basic " + Base64Util.encode(authData.getBytes()));
				}else{
					session.setAttribute("Externalmapdatainfoid_" + loginDataDto.getLocalgovinfoid() + "_" + externalmapdataInfo.metadataid, "");
				}
			}
			// PDFの時は、GetMap用のパラメータが付与される前にProxyのURLが作成されているので、GetMap用パラメータをつけてあげる
			// 転送先
			url = new URL(req_url);
			// 一旦URLを解体
			String reqURL = url.toString() + exProperty;
			url = new URL(reqURL);
			// http 接続
			return proxy(url, authorizationHeader);

		} catch (NumberFormatException e) {
			logger.warn("WMS proxy Warn.", e);
		} catch (MalformedURLException e) {
			// TODO 自動生成された catch ブロック
			e.printStackTrace();
		}
		return null;
	}

	/**
	 * 指定URLに接続し、HTTP Responseにそのまま返却します.
	 * @param url
	 * @return 成功/失敗
	 */
	public ResponseEntity<byte[]> proxy(URL url, String authorizationHeader) {

		Logger logger = getLogger();
		logger.debug("ExternalWMSAuth: "+url.toString());
		//long starttime = System.currentTimeMillis();

		ByteArrayOutputStream out = null;
		BufferedInputStream in = null;
		HttpURLConnection httpConnection = null;
		try {
			//<div lang="ja">コネクション取得</div>
			//<div lang="en">Get connection</div>
			// SSRF対策: 接続前にURIスキーム(http/https)を検証する
			UrlSchemeValidator.checkHttpUrl(url);
			httpConnection = (HttpURLConnection) url.openConnection();
			httpConnection.setAllowUserInteraction(false);
			httpConnection.setDoOutput(false);
			httpConnection.setDoInput(true);
			httpConnection.setUseCaches(false);
			int timeout = 5 * 1000;
			httpConnection.setConnectTimeout(timeout);
			httpConnection.setReadTimeout(timeout);
			if(!authorizationHeader.equals("")){
				httpConnection.setRequestProperty("Authorization", authorizationHeader);
			}

			// Content-Type, Content-Disposition などのヘッダーを設定
			for(Map.Entry<String, List<String>> entry : httpConnection.getHeaderFields().entrySet()) {
				String headerName = entry.getKey();
				if("Transfer-Encoding".equals(headerName)) continue; // 2重付加されるので除外
				response.setHeader(headerName, httpConnection.getHeaderField(headerName));
			}

			//<div lang="ja">そのまま返却</div>
			//<div lang="en">Return without changing</div>
			//out = new BufferedOutputStream(response.getOutputStream(), 65536);
			out = new ByteArrayOutputStream();
			in = new BufferedInputStream(httpConnection.getInputStream(), 65536);
			byte[] b = new byte[4096];
			int length;
			while ((length = in.read(b)) != -1) {
				out.write(b, 0, length);
			}
			in.close();
			//out.flush();
			//out.close();
			
	    	final HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.parseMediaType(httpConnection.getContentType()));
			return new ResponseEntity<byte[]>(out.toByteArray(), headers, HttpStatus.OK);	
		} catch(FileNotFoundException e) {
			// 404 の場合に FileNotFoundException が発生している.
			String msg = "";
			if(httpConnection!=null) {
				try {
					msg += "http " + httpConnection.getResponseCode() + " " +httpConnection.getResponseMessage();
				} catch (IOException e1) {
					logger.error(e1);
				}
			}
			logger.error(msg, e);
			return null;
		} catch(Exception e) {
			logger.error("WMSAuth.proxy "+url.toString(), e);
			return null;

		} finally {
			if(out!=null) {
				try {
					out.close();
				} catch (IOException e) {
					logger.error(e.getMessage(), e);
				}
			}
			if(in!=null) {
				try {
					in.close();
				} catch (IOException e) {
					logger.error(e.getMessage(), e);
				}
			}
		}
	}
}
