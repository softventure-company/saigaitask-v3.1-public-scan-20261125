/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
package jp.ecom_plat.saigaitask.action.api.v2;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

import jakarta.servlet.http.HttpServletResponse;

import org.seasar.framework.util.StringUtil;
import org.springframework.context.ApplicationContext;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import jp.ecom_plat.map.db.ApiKeyInfo;
import jp.ecom_plat.map.db.MapDB;
import jp.ecom_plat.map.db.UserInfo;
import jp.ecom_plat.map.oauth2.OAuth2Provider;
import jp.ecom_plat.saigaitask.action.ServiceException;
import jp.ecom_plat.saigaitask.action.api.AbstractApiAction;
import jp.ecom_plat.saigaitask.entity.db.GroupInfo;
import jp.ecom_plat.saigaitask.entity.db.UnitInfo;
import jp.ecom_plat.saigaitask.service.db.GroupInfoService;
import jp.ecom_plat.saigaitask.service.db.UnitInfoService;
import jp.ecom_plat.saigaitask.util.Config;
import jp.ecom_plat.saigaitask.util.SpringContext;
import net.sf.json.JSONObject;

/**
 * eコミマップ情報のAPIアクション
 */
@jp.ecom_plat.saigaitask.action.RequestScopeController("/api/v2/ecommapInfo")
public class EcommapInfoAction extends AbstractApiAction {

	/**
	 * エンドポイント
	 * @return null
	 */
	@RequestMapping(value={"/api/v2/ecommapInfo"})
	@ResponseBody
	public String index() {

		// このAPIは認証なしでも使える
		boolean authorized = apiDto.authorize();
//		// 認証
//		if(apiDto.authorize()==false) {
//			return apiDto.error401NotAuthorized(response);
//		}

		// Get Access Token
		if(isGetMethod()) {
			String accessToken = null;
			String authId = null;
			String errorMsg = null;
			if(apiDto.getGroupInfo()!=null) {
				GroupInfo groupInfo = apiDto.getGroupInfo();
				long groupId = groupInfo.id;
				errorMsg = "groupId:"+groupId;
				authId = groupInfo.ecomuser;
			}
			if(apiDto.getUnitInfo()!=null) {
				UnitInfo unitInfo = apiDto.getUnitInfo();
				long unitId = unitInfo.id;
				errorMsg = "unitId:"+unitId;
				authId = unitInfo.ecomuser;
			}

			if(authId==null) {
				throw new ServiceException(errorMsg+" ecomuser not set.");
			}

			//
			// API KEY
			//
			String apikey = apiDto.getAPIKey(request);
			ApiKeyInfo apiKeyInfo = null;
			if(StringUtil.isNotEmpty(apikey) && authorized) {

				ApplicationContext context = SpringContext.getApplicationContext();
				GroupInfoService groupInfoService = context.getBean(GroupInfoService.class);
				UnitInfoService unitInfoService = context.getBean(UnitInfoService.class);

				// 班か課かどちらのKeyか分からないのでどっちもチェック
				GroupInfo groupInfo = groupInfoService.findByAPIKey(apikey);
				UnitInfo unitInfo = unitInfoService.findByAPIKey(apikey);
				// _user -> _apikey
				MapDB mapDB = MapDB.getMapDB();
				UserInfo ecomUserInfo = null;

				// 認証チェックがOKならeコミの該当ユーザのAPIキーを返却
				if(groupInfo!=null) {
					ecomUserInfo = mapDB.getAuthIdUserInfo(groupInfo.ecomuser);
				}
				else if(unitInfo!=null) {
					ecomUserInfo = mapDB.getAuthIdUserInfo(unitInfo.ecomuser);
				}
				// eコミユーザがあればAPIキーを取得
				if(ecomUserInfo!=null) {
					try {
						apiKeyInfo = ApiKeyInfo.getApiKey(ecomUserInfo.userId);
						// APIキーがなければAPIキーを発行する
						boolean recreate = apiKeyInfo==null;
						// APIキーの期限がきれていたらAPIキーを発行する
						SimpleDateFormat expirationFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
						if(apiKeyInfo!=null) {
							Date expires = expirationFormat.parse(apiKeyInfo.getExpirationString());
							if(expires.getTime()<=System.currentTimeMillis()) {
								recreate = true;
							}
						}
						// APIキーの再発行を実行する
						if(recreate) {
							String apiKey = ApiKeyInfo.createApiKey(ecomUserInfo.userId);
							Calendar cal = new GregorianCalendar();
							cal.add(Calendar.MONTH, +1);
							String expirationString = expirationFormat.format(cal.getTime());
							ApiKeyInfo.updateApiKey(ecomUserInfo.userId, apiKey, expirationString);
							apiKeyInfo = ApiKeyInfo.getApiKey(ecomUserInfo.userId);
						}
					} catch(Exception e) {
						logger.error("ecommap api key error", e);
					}
				}
			}
			// APIキーでのアクセスで無ければOAuthトークンを発行する
			else {
				//
				// OAuth2 Issue Token
				//
				try {
					OAuth2Provider oauth2Provider = new OAuth2Provider();

					// issue ecommap access_token
					MapDB mapDB = MapDB.getMapDB();
					UserInfo userInfo = mapDB.getAuthIdUserInfo(authId);
					if(userInfo==null) throw new ServiceException(errorMsg+" ecomuser not found.");

					// issue access_token if user authenticate
					accessToken = oauth2Provider.issueAccessToken(apiDto.getOauthtokenData().consumerKey, userInfo);
				} catch(Exception e) {
					logger.error(e.getMessage(), e);
				}
			}

			// Get Ecommap URL
			String ecommapURL = Config.getEcommapURL();

			// Response JSONObject
			JSONObject json = new JSONObject();
			json.put("url", ecommapURL+"map/");
			json.put("token", accessToken);
			if(apiKeyInfo!=null) {
				json.put("apikey", apiKeyInfo.getKey());
				json.put("apikey_userId", apiKeyInfo.getUserId());
				json.put("apikey_expiration", apiKeyInfo.getExpirationString());
			}
			responseJSONObject(json);
		}
		else {
			response.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
		}

		return null;
	}
}
