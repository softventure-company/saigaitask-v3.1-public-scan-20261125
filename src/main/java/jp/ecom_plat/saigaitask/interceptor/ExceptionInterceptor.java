package jp.ecom_plat.saigaitask.interceptor;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.apache.commons.text.StringEscapeUtils;

@ControllerAdvice
public class ExceptionInterceptor extends ResponseEntityExceptionHandler {

	/**
	 * NumberFormatException の Reflected XSS 対応.
	 * 「For input string: ＜パース文字列＞」というエラーメッセージが入っているため、
	 * ユーザが入力した文字列の場合だと、Reflected XSS となってしまうため、
	 * ここでHTMLエスケープ処理を行う。
	 * @param ex
	 * @return
	 */
	@ExceptionHandler(NumberFormatException.class)
	public final ResponseEntity<Object> handleAllExceptions(NumberFormatException ex) {
		HttpStatus status = HttpStatus.BAD_REQUEST;
		String escaped = StringEscapeUtils.unescapeHtml4(ex.getMessage());

		Map<String, Object> map = new LinkedHashMap<>();
		map.put("status", status.value());
		map.put("message", escaped);
		return new ResponseEntity<Object>(map, status);
	}

}
