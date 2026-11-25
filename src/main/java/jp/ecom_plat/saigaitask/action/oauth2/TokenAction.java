/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
package jp.ecom_plat.saigaitask.action.oauth2;

import java.net.URLEncoder;
import java.util.Enumeration;
import java.net.URI;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.Logger;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.nimbusds.oauth2.sdk.ErrorObject;
import com.nimbusds.oauth2.sdk.GrantType;
import com.nimbusds.oauth2.sdk.TokenErrorResponse;
import com.nimbusds.oauth2.sdk.TokenRequest;
import com.nimbusds.oauth2.sdk.TokenResponse;
import com.nimbusds.oauth2.sdk.auth.ClientAuthentication;
import com.nimbusds.oauth2.sdk.auth.PlainClientSecret;
import com.nimbusds.oauth2.sdk.AuthorizationGrant;
import com.nimbusds.oauth2.sdk.AccessTokenResponse;
import com.nimbusds.oauth2.sdk.AuthorizationCodeGrant;
import com.nimbusds.oauth2.sdk.ResourceOwnerPasswordCredentialsGrant;
import com.nimbusds.oauth2.sdk.http.HTTPRequest;
import com.nimbusds.oauth2.sdk.http.HTTPResponse;
import com.nimbusds.oauth2.sdk.id.ClientID;
import com.nimbusds.oauth2.sdk.token.BearerAccessToken;
import com.nimbusds.oauth2.sdk.token.Tokens;
import com.nimbusds.oauth2.sdk.token.AccessToken;

import org.apache.logging.log4j.LogManager;

import jp.ecom_plat.map.db.StoredConsumer;
import jp.ecom_plat.map.oauth2.OAuth2Provider;
import jp.ecom_plat.saigaitask.action.AbstractAction;
import jp.ecom_plat.saigaitask.action.ServiceException;
import jp.ecom_plat.saigaitask.action.api.AbstractApiAction.Response;
import jp.ecom_plat.saigaitask.entity.db.GroupInfo;
import jp.ecom_plat.saigaitask.entity.db.OauthtokenData;
import jp.ecom_plat.saigaitask.entity.db.UnitInfo;
import jp.ecom_plat.saigaitask.service.db.GroupInfoService;
import jp.ecom_plat.saigaitask.service.db.OauthtokenDataService;
import jp.ecom_plat.saigaitask.service.db.UnitInfoService;

/**
 * OAuthトークン発行アクション
 */
@jp.ecom_plat.saigaitask.action.RequestScopeController
public class TokenAction extends AbstractAction {

	/** Logger log4j */
	private static Logger logger = LogManager.getLogger(TokenAction.class.getName());

	// Service DI
	/** 班情報サービス */
	@Resource protected GroupInfoService groupInfoService;
	@Resource protected OauthtokenDataService oauthtokenDataService;
	/** 課情報サービス */
	@Resource protected UnitInfoService unitInfoService;

	/**
	 * OAuthトークン発行エンドポイント
	 * @return フォワード先、リダイレクト先 URL
	 */
	@RequestMapping(value={"/oauth2/token/","/oauth2/authorize/token"})
	@ResponseBody
	public String index() {
		try {
			Response res = token();
			return res.execute(response);
		} catch(Exception e) {
			logger.error(e.getMessage(), e);
			return null;
		}
	}

	/**
	 * OAuthトークン発行処理
	 * @return Response
	 * @throws OAuthSystemException when invalid method(GET), parameter, oauth client
	 */
	public Response token()  {

		TokenRequest oauthRequest = null;

		logger.debug("OAuth token request: remoteAddr="+request.getRemoteAddr()+", isSecure="+request.isSecure());

		try {
			HTTPRequest httpRequest = new HTTPRequest(HTTPRequest.Method.POST, new URI(request.getRequestURL().toString()));

			httpRequest.setHeader("Content-Type", request.getContentType());
			StringBuilder queryString = new StringBuilder();

			Enumeration<String> parameterNames = request.getParameterNames();
			while (parameterNames.hasMoreElements()) {
				String name = parameterNames.nextElement();
				String value = request.getParameter(name);

				if (queryString.length() > 0) {
					queryString.append("&");
				}

				queryString.append(URLEncoder.encode(name, "UTF-8"))
				.append("=")
				.append(URLEncoder.encode(value, "UTF-8"));
			}

			httpRequest.setQuery(queryString.toString());
			oauthRequest = TokenRequest.parse(httpRequest);

			//
			// validate client
			//
			StoredConsumer storedConsumer = OAuth2Provider.getStoredConsumer(oauthRequest.getClientAuthentication().getClientID().getValue());
			if(storedConsumer==null) {
				TokenResponse errorResponse = new TokenErrorResponse(new ErrorObject("invalid_client"));
				HTTPResponse httpResponse = errorResponse.toHTTPResponse();

				return Response.status(httpResponse.getStatusCode()).entity(httpResponse.getBody()).build();
			}
			// サイトが存在するかどうかのチェックは不要とする
			/*
			CommunityInfo community = OAuth2Provider.getCommunityInfo(oauthRequest.getClientId());
			if(community==null) {
				OAuthResponse clientErrorResponse = OAuth2Provider.getInvalidClientResponse()
						.setErrorDescription("community not exist.")
						.buildJSONMessage();
				return Response.status(clientErrorResponse.getResponseStatus()).entity(clientErrorResponse.getBody()).build();
			}
			 */

			//
			// client authenticate
			//
			ClientAuthentication clientAuthentication = oauthRequest.getClientAuthentication();
			if(clientAuthentication instanceof PlainClientSecret) {
				PlainClientSecret plainClientSecret = (PlainClientSecret) clientAuthentication;

				if (!storedConsumer.getConsumerKeySecret().equals(
						plainClientSecret.getClientSecret().getValue())) {

					TokenResponse errorResponse = new TokenErrorResponse(new ErrorObject("unauthorized_client"));
					HTTPResponse httpResponse = errorResponse.toHTTPResponse();

					return Response.status(httpResponse.getStatusCode()).entity(httpResponse.getBody()).build();
				}
			}


			//
			// OAuth2 Issue Token
			//
			String accessToken = null;

			// do checking for different grant types
			GrantType grantType = oauthRequest.getAuthorizationGrant().getType();
			// GrantType: Authorization Code Grant
			// 認可コードと引き換えにアクセストークンを発行する
			// 認可コードは /oauth2/authorize で取得したものを利用する
			ClientID clientID = oauthRequest.getClientAuthentication().getClientID();
			if (GrantType.AUTHORIZATION_CODE == grantType) {
				// issue access_token if valid authorization_code
				AuthorizationCodeGrant codeGrant = (AuthorizationCodeGrant)oauthRequest.getAuthorizationGrant();
				String authorizationCode = codeGrant.getAuthorizationCode().getValue();
				OauthtokenData oauthtokenData = oauthtokenDataService.issueAccessToken(authorizationCode);
				accessToken = oauthtokenData.accessToken;
				if (accessToken==null) {
					String msg = "invalid authorization code.";
					logger.error("OAuth2 [Authorization Code Grant]"+msg
							+" clientId="+storedConsumer.getConsumerKey()
							+", authorization_coe="+authorizationCode);
					return getInvalidGrantErrorResponse(msg);
				}
			}
			// GrantType: Resource Owner Password Credentials Grant
			else if (GrantType.PASSWORD == grantType) {
				// check username, password
				Long groupId = null;
				Long unitId = null;
				OauthtokenData oauthtokenData = null;
				try {
					ResourceOwnerPasswordCredentialsGrant passwordGrant = (ResourceOwnerPasswordCredentialsGrant)oauthRequest.getAuthorizationGrant();
					// check GroupInfo login
					String username = passwordGrant.getUsername();
					String password = passwordGrant.getPassword().getValue();
					if(StringUtils.isEmpty(username)){
						throw new ServiceException("invalid groupid");
					}
					//groupId = Long.valueOf(oauthRequest.getUsername());
					// 課IDを利用
					if(username.substring(0,1).equals("u")){
						unitId = Long.valueOf(username.substring(1, username.length()));
						UnitInfo unitInfo = unitInfoService.findByLoginIdAndPasswordAndValid(unitId, password);
						if(unitInfo==null) throw new ServiceException("invalid unitid or password");
						// issue access_token
						oauthtokenData = oauthtokenDataService.issueAccessTokenByUnitId(clientID.getValue(), unitId);
					}
					// 班IDを利用
					else{
						groupId = Long.valueOf(username.substring(0, username.length()));
						GroupInfo groupInfo = groupInfoService.findByLoginIdAndPasswordAndValid(groupId, password);
						if(groupInfo==null) throw new ServiceException("invalid groupid or password");
						// issue access_token
						oauthtokenData = oauthtokenDataService.issueAccessTokenByGroupId(clientID.getValue(), groupId);
					}
					accessToken = oauthtokenData.accessToken;
				} catch(Exception e) {
					String msg = "invalid username or password.";
					logger.error("OAuth2 [Resource Owner Password Credentials Grant] "+msg
							+" "+e.getMessage()+"\n"
							+" clientId="+storedConsumer.getConsumerKey()
							+", groupId="+groupId
							+", unitid="+unitId, e);
					return getInvalidGrantErrorResponse(msg);
				}
			}
			// GrantType: Refresh Token
			else if (GrantType.REFRESH_TOKEN == grantType) {
				// refresh token is not supported in this implementation
				String msg = "refresh token is not supported yet.";
				logger.error("OAuth2 [Refresh Token] "+msg
						+" clientId="+storedConsumer.getConsumerKey());
				return getInvalidGrantErrorResponse(msg);
			}
			// GrantType: Client Credentials Grant
			else if (GrantType.CLIENT_CREDENTIALS == grantType) {
				// client_credentials is not supported in this implementation
				String msg = "Client Credentials Grant is not supported.";
				logger.error("OAuth2 [Client Credentials Grant] "+msg
						+" clientId="+storedConsumer.getConsumerKey());
				return getInvalidGrantErrorResponse(msg);
			}
			else {
				return getInvalidGrantErrorResponse("Invalid grant_type parameter value");
			}

			// check accessToken
			if(accessToken==null) {
				throw new ServiceException("cannot issue access_token.");
			}

			AccessToken accessTokenObj = new BearerAccessToken(accessToken);
			AccessTokenResponse successResponse = new AccessTokenResponse(new Tokens(accessTokenObj, null));
			HTTPResponse httpResponse = successResponse.toHTTPResponse();

			return Response.status(httpResponse.getStatusCode()).entity(httpResponse.getBody()).build();

		} catch (Exception  e) {
			logger.error(e.getMessage(), e);
			ErrorObject error = new ErrorObject("invalid_request",e.getMessage());
			TokenResponse errorResponse = new TokenErrorResponse(error);
			HTTPResponse httpResponse = errorResponse.toHTTPResponse();
			return Response.status(httpResponse.getStatusCode()).entity(httpResponse.getBody()).build();
		}
	}

	private Response getInvalidGrantErrorResponse(String description)  {
		ErrorObject error = new ErrorObject("invalid_grant",description);
		TokenResponse errorResponse = new TokenErrorResponse(error);
		HTTPResponse httpResponse = errorResponse.toHTTPResponse();
		return Response.status(httpResponse.getStatusCode()).entity(httpResponse.getBody()).build();
	}
}
