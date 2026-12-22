/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
package jp.ecom_plat.saigaitask.util;

import java.io.DataInputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

import jakarta.servlet.http.HttpServletResponse;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.seasar.framework.exception.IORuntimeException;
import org.springframework.http.HttpStatus;
import org.springframework.util.FileCopyUtils;
import org.springframework.web.bind.annotation.ResponseStatus;

public class HttpUtil {

	private static Logger logger = LogManager.getLogger(HttpUtil.class);

	/** 接続タイムアウトの既定値(ミリ秒) */
	public static final int DEFAULT_CONNECT_TIMEOUT = 10_000;
	/** 読込タイムアウトの既定値(ミリ秒) */
	public static final int DEFAULT_READ_TIMEOUT = 30_000;
	/** リダイレクトを追従する最大回数 */
	private static final int MAX_REDIRECTS = 10;

	/** URL 中のユーザ情報(user:password@) */
	private static final Pattern URL_USERINFO = Pattern.compile("//[^/?#]*@");
	/** URL 中の認証情報とみなすパラメータ */
	private static final Pattern URL_SECRET_PARAM = Pattern.compile(
			"(?i)([?&](?:api[-_]?key|auth[-_]?key|key|token|access[-_]?token|session[-_]?token|password|passwd|pass|secret)=)[^&#]*");

	/**
	 * HTTPリクエストをプロキシする。(認証情報無し)
	 * @param url
	 * @param method
	 * @param contentType
	 * @param postData
	 * @param useCaches
	 * @return
	 * @throws Exception
	 */
	public static HttpURLConnection httpProxy(
			String url,
			String method,
			String contentType,
			String postData,
			boolean useCaches ) throws Exception {
		return httpProxy(url, method, contentType, postData, useCaches, "");
	}

	/**
	 * HTTPリクエストをプロキシする。(認証情報有)
	 * @param url
	 * @param method
	 * @param contentType
	 * @param postData
	 * @param useCaches
	 * @param authorization : "Basic " + Base64したusername+":"+userpass
	 * @return
	 * @throws Exception
	 */
	public static HttpURLConnection httpProxy(
			String url,
			String method,
			String contentType,
			String postData,
			boolean useCaches,
			String authorization) throws Exception {
		logger.info("httpProxy: "+maskUrl(url));

		URL checkedUrl = UrlSchemeValidator.toHttpUrl(url);

		// HTTPリクエスト 接続準備
		Map<String, String> headers = new HashMap<String, String>();
		if(contentType!=null) headers.put("content-type", contentType);
		// 認証情報があれば付与する
		if(!authorization.equals("")){
			headers.put("Authorization", authorization);
		}
		// POST
		byte[] body = null;
		if(postData!=null&&0<postData.length()){
			debug("post data: "+postData);
			body = postData.getBytes(StandardCharsets.UTF_8);
		}

		// HTTP 接続(接続先の検証とリダイレクトの追従を含む)
		HttpURLConnection http = openFollowing(checkedUrl, method, headers, body, useCaches,
				DEFAULT_CONNECT_TIMEOUT, DEFAULT_READ_TIMEOUT);

		logger.info("response code: "+http.getResponseCode());
		return http;
	}

	/**
	 * 接続先を検証しながら HTTP リクエストを送信する.
	 *
	 * <p>SSRF対策として自動リダイレクトを禁止し、最初の URL とリダイレクト先の URL の全てについて、
	 * 接続前に URI スキーム({@link UrlSchemeValidator})と接続先ホスト({@link OutboundHostValidator})を検証する。
	 * リダイレクトで接続先(スキーム・ホスト・ポート)が変わる場合、Authorization ヘッダーは引き継がない。
	 * https から http へのリダイレクトは追従せず、その応答をそのまま返す。</p>
	 * @param start 接続先の URL
	 * @param method HTTP メソッド
	 * @param headers リクエストヘッダー(無ければ null)
	 * @param body リクエストボディ(無ければ null)
	 * @param useCaches キャッシュを使用するかどうか
	 * @param connectTimeout 接続タイムアウト(ミリ秒)
	 * @param readTimeout 読込タイムアウト(ミリ秒)
	 * @return 応答を受信済みの接続
	 * @throws IOException 接続先が許可されていない、または通信に失敗した場合
	 */
	public static HttpURLConnection openFollowing(URL start, String method, Map<String, String> headers, byte[] body,
			boolean useCaches, int connectTimeout, int readTimeout) throws IOException {
		Map<String, String> requestHeaders = headers==null ? new HashMap<String, String>() : new HashMap<String, String>(headers);
		URL current = start;
		for(int i=0; i<=MAX_REDIRECTS; i++) {
			// SSRF対策: 接続前にURIスキーム(http/https)と接続先ホストを検証する
			UrlSchemeValidator.checkHttpUrl(current);
			OutboundHostValidator.checkHost(current);

			HttpURLConnection http = (HttpURLConnection) current.openConnection();
			http.setInstanceFollowRedirects(false);
			http.setConnectTimeout(connectTimeout);
			http.setReadTimeout(readTimeout);
			http.setRequestMethod(method);
			http.setUseCaches(useCaches);
			for(Map.Entry<String, String> header : requestHeaders.entrySet()) {
				http.setRequestProperty(header.getKey(), header.getValue());
			}

			debug("----------------------------------------------------------");
			debug("Request Properties: ");
			debug(http.getRequestProperties());
			debug("Cookie: "+http.getRequestProperty("Cookie"));
			debug("----------------------------------------------------------");

			if(body!=null) {
				http.setDoOutput(true);
				IOUtils.write(body, http.getOutputStream());
			}

			int code = http.getResponseCode();
			if(code!=301 && code!=302 && code!=303 && code!=307 && code!=308) {
				return http;
			}

			// リダイレクト先を求める(相対URLも解決する)。検証は次のループで行う
			String location = http.getHeaderField("Location");
			if(location==null) {
				http.disconnect();
				throw new IOException("redirect without Location");
			}
			URL next = new URL(current, location);
			if("https".equalsIgnoreCase(current.getProtocol()) && "http".equalsIgnoreCase(next.getProtocol())) {
				return http;
			}
			http.disconnect();

			if(!OutboundHostValidator.origin(current).equals(OutboundHostValidator.origin(next))) {
				requestHeaders.keySet().removeIf(name -> "Authorization".equalsIgnoreCase(name));
			}
			// 307/308 以外は GET で追従する(HttpURLConnection の自動リダイレクトと同じ)
			if(code!=307 && code!=308 && body!=null) {
				method = "GET";
				body = null;
				requestHeaders.keySet().removeIf(name -> "Content-Type".equalsIgnoreCase(name));
			}
			current = next;
		}
		throw new IOException("too many redirects");
	}

	/**
	 * ログ出力用に、URL に含まれる認証情報を伏せ字にする.
	 * @param url URL 文字列
	 * @return 認証情報を *** に置き換え、改行を除いた URL
	 */
	static String maskUrl(String url) {
		if(url==null) return null;
		String masked = URL_USERINFO.matcher(url).replaceAll("//***@");
		masked = URL_SECRET_PARAM.matcher(masked).replaceAll("$1***");
		return masked.replaceAll("[\\r\\n]", "");
	}

	/**
	 * デバッグ出力用関数
	 * @param obj
	 */
	@SuppressWarnings("unchecked")
	public static void debug(Object obj){
		Level priority = Level.DEBUG;
		if( obj instanceof Map){
			for( Map.Entry<Object,Object> e : ((Map<Object,Object>)obj).entrySet() ) {
				Object key = e.getKey();
				Object value = e.getValue();
				String k = key!=null?key.toString():null;
				String v = value!=null?value.toString():null;
				logger.log(priority, k+"="+v);
			}
		}
		else if( obj instanceof InputStream ) {
			InputStream is = (InputStream) obj;
			java.io.BufferedReader reader=null;
			try {
				reader = new java.io.BufferedReader(new java.io.InputStreamReader(is,"UTF-8"));
				String line;
				while( (line=reader.readLine())!=null ){
					logger.log(priority, line);
				}
			} catch (UnsupportedEncodingException e1) {
				e1.printStackTrace();
			} catch (IOException e) {
				e.printStackTrace();
			} finally {
				if(reader!=null) {
					try { reader.close(); } catch (IOException e) { e.printStackTrace(); }
				}
			}
		}
		else if( obj instanceof String) {
			logger.log(priority, obj);
		}
		else {
			logger.log(priority, "[unknown type] "+obj);
		}
	}

	/**
	 * 指定されたURLからファイルを取得する
	 * @param downloadUrl
	 * @param saveFile
	 * @return
	 */
	public static boolean getFile(URL downloadUrl, File saveFile) throws FileNotFoundException,IOException{
		boolean returnValue = true;

		HttpURLConnection urlConnection = null;
		DataInputStream dis = null;
		try{
			FileOutputStream fos = new FileOutputStream(saveFile);
			urlConnection = (HttpURLConnection)downloadUrl.openConnection();
			urlConnection.connect();

			int num;
			byte buf[] = new byte[4096];

			dis = new DataInputStream(urlConnection.getInputStream());
			while((num=dis.read(buf))!=-1) {
				fos.write(buf,0,num);
			}
			fos.close();
		}finally{
			if(urlConnection != null){
				urlConnection.disconnect();
			}
			if(dis != null){
				dis.close();
			}
		}

		return returnValue;
	}

	// Springでは使えなくなったのでコメントアウト
    /* *
     * 指定されたストリームから読み込んで、ダウンロードレスポンスを出力します。
     * 成否にかかわらずストリームは閉じます。
     *
     * ストリームから読み込めないか、ユーザが途中でダウンロードを中断した場合に、IORuntimeExceptionが発生します。
     *
     * {@link ResponseUtil#download(String, InputStream)} にcontentTypeを指定できるようにした。
     *
     * @param fileName レスポンスとして返されるファイル名
     * @param in ダウンロードさせたいデータ
     * @param contentType contentType
     * /
    public static void download(String fileName, InputStream in, String contentType) {
        try {
            if(StringUtils.isEmpty(contentType)) contentType = "application/octet-stream";
            HttpServletResponse response = ResponseUtil.getResponse();
            response.setContentType(contentType);
            response.setHeader("Content-disposition", "attachment; filename=\""
                    + fileName + "\"");
            OutputStream out = response.getOutputStream();
            try {
                InputStreamUtil.copy(in, out);
                OutputStreamUtil.flush(out);
            } finally {
                    OutputStreamUtil.close(out);
            }
        } catch (IOException e) {
            throw new IORuntimeException(e);
        } finally {
            InputStreamUtil.close(in);
        }
    }*/

    public static void download(HttpServletResponse response, File file) {
        try {
            byte[] byteArray = FileUtils.readFileToByteArray(file);
            response.setContentType("application/octet-stream");
            response.setContentLength(byteArray.length);
            response.setHeader("Content-disposition", "attachment; filename=\""
                    + file.getName() + "\"");
            FileCopyUtils.copy(byteArray, response.getOutputStream());
        } catch (IOException cause) {
            throw new IORuntimeException(cause);
        }
    }


    public static void throwUnauthorizedException() {
		throw new UnauthorizedException();
    }

    /**
     * 401 Unauthorized
     */
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    static class UnauthorizedException extends RuntimeException {
		private static final long serialVersionUID = 1L;
    }


    public static void throwBadRequestExceptionIfIsNull(Object... args) {
    	for(Object arg : args) {
    		if(arg==null) {
    			throw new BadRequestException();
    		}
    	}
    }

    /**
     * 403 BadRequest
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    static class BadRequestException extends RuntimeException {
		private static final long serialVersionUID = 1L;
    }

    public static void throwMethodNotAllowdException() {
		throw new MethodNotAllowdException();
    }


    /**
     * 405 MethodNotAllowd
     */
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    static class MethodNotAllowdException extends RuntimeException {
		private static final long serialVersionUID = 1L;
    }

}
