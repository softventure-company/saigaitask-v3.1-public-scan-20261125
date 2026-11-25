/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
package jp.ecom_plat.saigaitask.action.oauth2;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Map;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;

import com.nimbusds.oauth2.sdk.AuthorizationCode;
import com.nimbusds.oauth2.sdk.AuthorizationErrorResponse;
import com.nimbusds.oauth2.sdk.AuthorizationResponse;
import com.nimbusds.oauth2.sdk.OAuth2Error;
import org.seasar.framework.util.StringUtil;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;

import com.nimbusds.oauth2.sdk.AuthorizationRequest;
import com.nimbusds.oauth2.sdk.ParseException;
import com.nimbusds.oauth2.sdk.ResponseMode;
import com.nimbusds.oauth2.sdk.ResponseType;
import com.nimbusds.oauth2.sdk.http.HTTPResponse;
import com.nimbusds.oauth2.sdk.token.AccessToken;
import com.nimbusds.oauth2.sdk.token.BearerAccessToken;
import com.nimbusds.openid.connect.sdk.AuthenticationSuccessResponse;

import jp.ecom_plat.map.db.StoredConsumer;
import jp.ecom_plat.map.oauth2.OAuth2Provider;
import jp.ecom_plat.map.util.FormUtils;
import jp.ecom_plat.saigaitask.action.InvalidAccessException;
import jp.ecom_plat.saigaitask.action.ServiceException;
import jp.ecom_plat.saigaitask.action.api.AbstractApiAction;
import jp.ecom_plat.saigaitask.entity.db.OauthtokenData;
import jp.ecom_plat.saigaitask.form.api.AuthorizeForm;
import jp.ecom_plat.saigaitask.service.db.GroupInfoService;
import jp.ecom_plat.saigaitask.service.db.OauthtokenDataService;

import net.sf.json.JSONArray;

/**
 * OAuthクライアント認証アクション
 */
@jp.ecom_plat.saigaitask.action.RequestScopeController
public class AuthorizeAction extends AbstractApiAction {

	/** Logger log4j */
	private static Logger logger = LogManager.getLogger(TokenAction.class.getName());

	/** Consumer Description */
	public String consumerDescription;
	// Service DI
	/** 班情報サービス */
	@Resource protected GroupInfoService groupInfoService;
	@Resource protected OauthtokenDataService oauthtokenDataService;

	@Override
	public void setupModel(Map<String, Object> model) {
		super.setupModel(model);
		model.put("consumerDescription", consumerDescription);
	}
	
	/**
	 * OAuthクライアント認証エンドポイント
	 * @return フォワード先、リダイレクト先 URL
	 */
	@RequestMapping(value={"/oauth2/authorize/","/oauth2/authorize/index"})
	public String index(Map<String,Object>model,
			@ModelAttribute AuthorizeForm authorizeForm, BindingResult bindingResult) {
		try {
			return authorize(model, authorizeForm, bindingResult).execute(response);
		} catch(Exception e) {
			logger.error(e.getMessage(), e);
			return null;
		}
	}

	/**
	 * OAuthクライアント認証処理
	 * @return Response
	 * @throws OAuthSystemException when invalid method(GET), parameter, oauth client
	 * @throws URISyntaxException 
	 */
	public Response authorize(Map<String,Object>model,
			@ModelAttribute AuthorizeForm authorizeForm, BindingResult bindingResult) throws URISyntaxException {

		logger.debug("OAuth authorize request: remoteAddr="+request.getRemoteAddr()+", isSecure="+request.isSecure());

		URI redirectUri = null;
		try {
			// dynamically recognize an OAuth profile based on request characteristic (params,
			// method, content type etc.), perform validation
			String query = request.getQueryString();

			AuthorizationRequest oauthRequest;
			try {
			    oauthRequest = AuthorizationRequest.parse(query);
			} catch (ParseException e) {
			    logger.error("Request parse error", e);
			    throw new ServiceException(e);
			}

			redirectUri = oauthRequest.getRedirectionURI();
			//
			// validate client
			//
			authorizeForm.consumerKey = oauthRequest.getClientID().getValue();
			StoredConsumer storedConsumer = OAuth2Provider.getStoredConsumer(oauthRequest.getClientID().getValue());
			if(storedConsumer==null) {
				AuthorizationResponse errorResponse = new AuthorizationErrorResponse(redirectUri, OAuth2Error.INVALID_CLIENT, oauthRequest.getState(), ResponseMode.QUERY);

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
			// check login user
			// 班でも課でもログインしていなければログイン画面表示
			if( loginDataDto.getGroupInfo()==null && loginDataDto.getUnitInfo()==null ) {
				// redirect login page with return_url
				String requestUrl = request.getRequestURL().toString() + "?" + request.getQueryString();
				String loginPageUrl = "/admin/";
				// set return_url (return from /admin login page)
				session.setAttribute("return_admin_uri", requestUrl);
				return Response.temporaryRedirect(URI.create(loginPageUrl), request).build();
			}

			//
			// check user authorize
			// ユーザがOAuthクライアントに認可しているかどうか
			//
			boolean userAuthorized = false;
			JSONArray authorizedClients = getAuthorizedClients();
			for(int idx=0; idx<authorizedClients.size(); idx++) {
				String authorizedClient = authorizedClients.getString(idx);
				if(oauthRequest.getClientID().equals(authorizedClient)) {
					userAuthorized = true;
					clearAuthorizedClients();
					break;
				}
			}

			// not authorized
			if(!userAuthorized) {
				try {
					consumerDescription = (String) storedConsumer.getSetting("description");
					String requestUrl = request.getRequestURL().toString() + "?" + request.getQueryString();
					authorizeForm.oauthCallback = requestUrl;
					return Response.status(0).location(new URI(confirm(model, authorizeForm, bindingResult)), request).build();
				} catch(Exception e) {
					throw new ServiceException(e);
				}
			}

			//
			// OAuth2 Issue Code or Token
			//
			//build response according to response_type
//			OAuthASResponse.OAuthAuthorizationResponseBuilder builder = OAuthASResponse
//					.authorizationResponse(request, HttpServletResponse.SC_FOUND);
//			builder.location(redirectUri);

			AuthorizationCode authorizationCode = null;
			AccessToken accessToken = null;
			
			// ======================================================================================
			// GrantType: Authorization Code Grant
			// ここで発行した認可コードは /oauth2/token?grant_type=authorization_code にてアクセストークンに交換する
			if (oauthRequest.getResponseType().equals(new ResponseType(ResponseType.Value.CODE))) {
				// issue authorization_code(認可コード)
				String code = null;
				if(loginDataDto.getGroupInfo()!=null) {
					code = oauthtokenDataService.issueAuthorizationCodeByGroupId(oauthRequest.getClientID().getValue(), loginDataDto.getGroupid());
				}
				if(loginDataDto.getUnitInfo()!=null) {
					code = oauthtokenDataService.issueAuthorizationCodeByUnitId(oauthRequest.getClientID().getValue(), loginDataDto.getUnitid());
				}
				if(code==null) throw new ServiceException("Cannot issue authorization_code");

				authorizationCode = new AuthorizationCode(code);
				
			}
			// ======================================================================================
			// GrantType: Implicit Grant
			// Implicit Grant は、client_secretを隠すことが出来ないJavaScriptなどのために
			// 認可コードを /oauth2/token にてアクセストークンに交換する処理を省略して、
			// この場でアクセストークンを発行する.
			else if(oauthRequest.getResponseType().equals(new ResponseType(ResponseType.Value.TOKEN))) {
				// issue access_token
				String token = null;
				if(loginDataDto.getGroupInfo()!=null) {
					OauthtokenData oauthtokenData = oauthtokenDataService.issueAccessTokenByGroupId(oauthRequest.getClientID().getValue(), loginDataDto.getGroupid());
					token = oauthtokenData.accessToken;
				}
				if(loginDataDto.getUnitInfo()!=null) {
					OauthtokenData oauthtokenData = oauthtokenDataService.issueAccessTokenByUnitId(oauthRequest.getClientID().getValue(), loginDataDto.getUnitid());
					token = oauthtokenData.accessToken;
				}
				if(token==null) throw new ServiceException("Cannot issue access_token");

				accessToken = new BearerAccessToken(token);
				//builder.setExpiresIn(3600l); // optional
			}
			else {
				throw new ServiceException("Invalid response_type parameter value");
			}

			//build OAuth response
			// OAuthクライアントの指定したURLにリダイレクトする。
			AuthorizationResponse successResponse = new AuthenticationSuccessResponse(
			                redirectUri,
			                authorizationCode,
			                null,
			                accessToken,
			                oauthRequest.getState(),
			                null,
			                ResponseMode.QUERY);

			HTTPResponse httpResponse = successResponse.toHTTPResponse();
			logger.debug("/oauth2/authorize redirect_url:" + httpResponse.getLocation());
			return Response.status(httpResponse.getStatusCode()).location(httpResponse.getLocation(), request).build();

			//if something goes wrong
		} catch(Exception  e) {
			logger.error("/oauth2/authorize error", e);

			// For missing parameter "redirect_uri" on OAuth authorize request
			if(redirectUri==null) redirectUri = URI.create("/oauth2/authorize/error");
		    AuthorizationResponse errorResponse =
		            new AuthorizationErrorResponse(
		                    redirectUri,
		                    OAuth2Error.INVALID_REQUEST,
		                    null,
		                    ResponseMode.QUERY);

		    HTTPResponse httpResponse = errorResponse.toHTTPResponse();

		    return Response.status(httpResponse.getStatusCode()).location(httpResponse.getLocation(), request).build();
		}
	}

	/**
	 * @return confirm page
	 * @throws OAuthSystemException
	 */
	@RequestMapping("/oauth2/authorize/confirm")
	public String confirm(Map<String,Object>model,
			@ModelAttribute AuthorizeForm authorizeForm, BindingResult bindingResult) {
		initAction();
		setupModel(model);
		return "/oauth2/authorize/confirm/index";
	}

	/**
	 * @return oauthCallback URL
	 * @throws OAuthSystemException
	 */
	@RequestMapping("/oauth2/authorize/allow")
	public String allow(Map<String,Object>model,
			@ModelAttribute AuthorizeForm authorizeForm, BindingResult bindingResult) {
		// CSRF対策
		if (!FormUtils.checkToken(request)) {
			throw new InvalidAccessException(lang.__("Invalid session."));
		}

    	// add authorized client
		 String consumerKey = authorizeForm.consumerKey;		
		if(StringUtil.isNotEmpty(consumerKey)) {
			addAuthorizedClients(consumerKey);
		}

		return "redirect:"+authorizeForm.oauthCallback;
	}

	/**
	 * @return ログインユーザが許可したOAuthクライアントリスト
	 */
	public JSONArray getAuthorizedClients() {
		JSONArray authorizedClients = new JSONArray();
		Object obj = session.getAttribute("authorizedClient");
		if(obj!=null) authorizedClients = (JSONArray) obj;
		return authorizedClients;
	}

	/**
	 * @param consumerKey ログインユーザが許可するOAuthクライアント
	 * @return ログインユーザが許可したOAuthクライアントリスト
	 */
	public JSONArray addAuthorizedClients(String consumerKey) {
		JSONArray authorizedClients = getAuthorizedClients();
		authorizedClients.add(consumerKey);
		session.setAttribute("authorizedClient", authorizedClients);
		return authorizedClients;
	}

	/**
	 * ログインユーザが許可したOAuthクライアントリストをクリアする
	 */
	public void clearAuthorizedClients() {
		session.setAttribute("authorizedClient", null);
	}
}
