package jp.ecom_plat.saigaitask.interceptor;

import java.net.URLDecoder;

import jakarta.annotation.Resource;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import jp.ecom_plat.saigaitask.dto.LoginDataDto;
import jp.ecom_plat.saigaitask.util.SpringContext;
import net.sf.json.JSONObject;

/**
 * 地図画面の表示状態を保持するインターセプタ
 */
public class RememberLocationInterceptor implements  HandlerInterceptor  {

	/** Logger */
	protected Logger logger = LogManager.getLogger(RememberLocationInterceptor.class);

    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler,
			ModelAndView modelAndView) throws Exception {

		// 地図画面にて最後に表示していた位置情報を取得
		Boolean centerCookie = (Boolean) request.getAttribute("rememberLocation");
		if(centerCookie==null || !centerCookie) { // すでに処理済みかチェック
			try {
				// parse cookie
				String location = null;
				Cookie[] cookies = request.getCookies();
				if(cookies!=null) {
					for(Cookie cookie : cookies) {
						// HTTPの場合には location、HTTPSの場合には location_secure が送られてくる
						if("location".equals(cookie.getName()) || "location_secure".equals(cookie.getName())) {
							location = URLDecoder.decode(cookie.getValue(), "UTF-8");
							if(location!=null) {
								logger.trace("location: "+location);
								// 次回の地図表示に利用するため、セッションに保存
								LoginDataDto loginDataDto = SpringContext.getApplicationContext().getBean(LoginDataDto.class);
								if(loginDataDto!=null) {
									loginDataDto.setLocation(JSONObject.fromObject(location));
								}
								// remove cookie
								cookie.setMaxAge(0);
								cookie.setPath("/");
								response.addCookie(cookie);
							}
						}
					}
				}
			} catch(Exception e) {
				logger.error("failed to parse cookie.", e);
			}
			// 処理済フラグ
			request.setAttribute("rememberLocation", true);
		}

	}
}
