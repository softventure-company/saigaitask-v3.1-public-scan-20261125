package jp.ecom_plat.saigaitask.service.xics;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.net.SocketTimeoutException;
import java.net.StandardProtocolFamily;
import java.net.UnixDomainSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONException;
import org.json.JSONObject;

import jp.ecom_plat.saigaitask.util.Config;
import jp.ecom_plat.saigaitask.util.XicsUtil;

@org.springframework.stereotype.Service
public class XicsService {
    private static String SOCKETFILE;
    private static String URL_BASE;
    private static int READ_TIMEOUT_MS;
    public static final int INTVAL_NOT_SPECIFIED = -1;
    private static final String XICS_CONF_PATH = Config.getString("XICS_CONF_PATH");
    private static int ID_MINE;
    private static final String CONNECT_TIMEOUT_LOG = "connect timeout";
    private static final String READ_TIMEOUT_LOG = "read timeout";
    private static final String WRITE_TIMEOUT_LOG = "write timeout";

    private Logger logger = LogManager.getLogger(XicsService.class);

    public XicsService(){
        SOCKETFILE = Config.getString("XICS_UNIXDOMAINSOCKET_PATH");
        URL_BASE = Config.getString("XICS_URL_BASE");
        READ_TIMEOUT_MS = Integer.valueOf(Config.getString("XICS_READ_TIMEOUT_MS","5000"));
        if(XicsUtil.isEnable()) {
            try (BufferedReader br = new BufferedReader(new FileReader(XICS_CONF_PATH))) {
                String line;
                while ((line = br.readLine()) != null) {
                    // ID_MINE の行を探す
                    if (line.startsWith("ID_MINE=")) {
                        // "ID_MINE=" の後の値を取得
                        ID_MINE = Integer.parseInt(line.split("=")[1]);
                        break;
                    }
                }
            } catch (IOException e) {
            	logger.error(String.format("%s not found or read error.", XICS_CONF_PATH));
            	ID_MINE = INTVAL_NOT_SPECIFIED;
            }
        }else {
        	ID_MINE = INTVAL_NOT_SPECIFIED;
        }
    }

    /**
     * レコードID取得 全レコード用(GET /ids)HTTPヘッダーを作成する。
     * @param table
     * @return
     */
    private String createHttpHeaderIds(String table) {
        return createHttpHeader("GET", "ids", table);
    }

    /**
     * レコード読み取り(GET /recs)用HTTPヘッダーを作成する
     * @param table
     * @param ids
     * @param withfile
     * @return
     */
    private String createHttpHeaderRecsRead(String table, List<String> ids, boolean withfile) {
        Map<String,String > queryParams = new HashMap<String, String>();
        String idStr = String.join(",", ids);
        queryParams.put("ids", idStr);
        if(withfile) {
            queryParams.put("withfile", "");
        }
        return createHttpHeader("GET", "recs", table, queryParams);
    }

    /**
     * レコード検索(GET /search)用HTTPヘッダーを作成する。
     * @param table
     * @param contentLength
     * @param withfile
     * @return
     */
    private String createHttpHeaderSearch(String table, int contentLength, boolean withfile) {
        Map<String,String > queryParams = null;
        if(withfile) {
            queryParams = new HashMap<String,String>();
            queryParams.put("withfile", "");
        }
        return createHttpHeader("GET", "search", table, contentLength, queryParams);
    }

    /**
     * レコード削除(DELETE /recs)用HTTPヘッダーを作成する
     * @param table
     * @param ids
     * @param limit
     * @return
     */
    private String createHttpHeaderRecsDelete(String table, List<String> ids, int life) {
        Map<String,String > queryParams = new HashMap<String, String>();
        String idStr = String.join(",", ids);
        queryParams.put("ids", idStr);

        if(life > INTVAL_NOT_SPECIFIED) {
            queryParams.put("life", String.valueOf(life));
        }
        return createHttpHeader("DELETE", "recs", table, queryParams);
    }

    /**
     * レコード追加(POST /recs)用HTTPヘッダーを作成する
     * @param table
     * @param contentLength
     * @return
     */
    private String createHttpHeaderRecsInsert(String table, int contentLength) {
        return createHttpHeader("POST", "recs", table, contentLength, null);
    }

    /**
     * レコード書き込み(PUT /recs)用HTTPヘッダーを作成する
     * @param table
     * @param id
     * @param contentLength
     * @return
     */
    private String createHttpHeaderRecsUpdate(String table, String id, int contentLength) {
        Map<String,String > queryParams = new HashMap<String, String>();
        queryParams.put("ids", id);
        return createHttpHeader("PUT", "recs", table, contentLength, queryParams);
    }

    /**
     * ファイル読み取り(GET /files)用HTTPヘッダーを作成する
     * @param table
     * @param contentLength
     * @param id
     * @param field
     * @return
     */
    private String createHttpHeaderFilesGet(String table, String id, String field) {
        Map<String,String > queryParams = new HashMap<String,String>();
        queryParams.put("ids", id);
        queryParams.put("field", field);
        return createHttpHeader("GET", "files", table, INTVAL_NOT_SPECIFIED, queryParams);
    }

    /**
     * ファイル削除(DELETE /files)用HTTPヘッダーを作成する
     * @param table
     * @param contentLength
     * @param id
     * @param field
     * @return
     */
    private String createHttpHeaderFilesDelete(String table, String id, String field) {
        Map<String,String > queryParams = new HashMap<String,String>();
        queryParams.put("ids", id);
        queryParams.put("field", field);
        return createHttpHeader("DELETE", "files", table, INTVAL_NOT_SPECIFIED, queryParams);
    }

    /**
     * ファイル書き込み(PUT /files)用HTTPヘッダーを作成する
     * @param table
     * @param contentLength
     * @param id
     * @param field
     * @param life
     * @return
     */
    private String createHttpHeaderFilesPut(String table, int contentLength, String id, String field, int life) {
        Map<String,String > queryParams = new HashMap<String,String>();
        queryParams.put("ids", id);
        queryParams.put("field", field);
        if(life >= 0) {
            queryParams.put("life", String.valueOf(life));
        }
        return createHttpHeader("PUT", "files", table, contentLength, queryParams);
    }

    /**
     * レコード能動配布(PUT /push)用HTTPヘッダーを作成する
     * @param table
     * @param id
     * @param transport
     * @return
     */
    private String createHttpHeaderPush(String table, String id, String transport) {
        Map<String,String > queryParams = new HashMap<String,String>();
        queryParams.put("ids", id);
        queryParams.put("transport", transport);
        return createHttpHeader("PUT", "push", table, queryParams);
    }

    /**
     * HTTPヘッダーを作成する
     * @param method
     * @param path
     * @param table
     * @param queryParams
     * @return
     */
    private String createHttpHeader(String method, String path, String table,  Map<String,String> queryParams) {
        return createHttpHeader(method, path, table, INTVAL_NOT_SPECIFIED, queryParams);
    }

    /**
     * HTTPヘッダーを作成する
     * @param method
     * @param path
     * @param table
     * @return
     */
    private String createHttpHeader(String method, String path, String table) {
        return createHttpHeader(method, path, table, INTVAL_NOT_SPECIFIED, null);
    }

    /**
     * HTTPヘッダーを作成する
     * @param method
     * @param path
     * @param table
     * @param contentLength
     * @param queryParams
     * @return
     */
    private String createHttpHeader(String method, String path, String table, int contentLength, Map<String,String> queryParams) {

        StringBuffer sbuf = new StringBuffer();
        sbuf.append(method);
        sbuf.append(" ");
        sbuf.append(URL_BASE);
        sbuf.append(table);
        sbuf.append("/");
        sbuf.append(path);
        if(queryParams != null) {
            int index = 0;
            for(Map.Entry<String,String> e : queryParams.entrySet()) {
                if(index == 0) {
                    sbuf.append("?");
                }else {
                    sbuf.append("&");
                }
                sbuf.append(e.getKey());
                if(StringUtils.isNotBlank(e.getValue())) {
                    sbuf.append("=");
                    sbuf.append(e.getValue());
                }
                index++;
            }
        }
        sbuf.append(" HTTP/1.1\r\n");

        sbuf.append("Host: localhost\r\n");
        sbuf.append("Connection: close\r\n");
        sbuf.append("Authorization: ApiKey ");
        sbuf.append(Config.getString("XICS_APIKEY"));
        sbuf.append("\r\n");
        if(contentLength > INTVAL_NOT_SPECIFIED) {
            if(path.equals("search") || path.equals("recs")) {
                sbuf.append("Content-Type: application/json\r\n");
                sbuf.append("Content-Length: ");
                sbuf.append(contentLength);
                sbuf.append("\r\n");
            }else if(path.equals("files")) {
                sbuf.append("Content-Type: application/octed-stream\r\n");
                sbuf.append("Content-Length: ");
                sbuf.append(contentLength);
                sbuf.append("\r\n");
            }
        }
        sbuf.append("\r\n");

        return sbuf.toString();
    }


    /**
     * レコードID取得 全レコード
     * @param table 取得対象テーブル名
     * @return JSONObject
     * @throws IOException
     * @throws JSONException
     */
    public JSONObject getIds(String table) throws IOException, JSONException{
        String httpHeader = createHttpHeaderIds(table);
        return request(table, httpHeader, null);
    }

    /**
     * レコード読み取り
     * @param table 読み取り対象テーブル名
     * @param ids 読み取るid_recordのリスト
     * @param withfile trueの場合type=fileカラムのフィールドにファイルの内容を16進文字列で格納して返す
     * @return JSONObject
     * @throws IOException
     * @throws JSONException
     */
    public JSONObject readRecoed(String table, List<String> ids, boolean withfile) throws IOException, JSONException{
        String httpHeader = createHttpHeaderRecsRead(table, ids, withfile);
        return request(table, httpHeader, null);
    }

    /**
     * レコード読み取り。id_record単一指定
     * @param table 読み取り対象テーブル名
     * @param ids 読み取るid_record
     * @param withfile trueの場合type=fileカラムのフィールドにファイルの内容を16進文字列で格納して返す
     * @return JSONObject
     * @throws IOException
     * @throws JSONException
     */
    public JSONObject readRecoed(String table, String id, boolean withfile) throws IOException, JSONException{
        List<String> ids = new ArrayList<String>();
        ids.add(id);
        String httpHeader = createHttpHeaderRecsRead(table, ids, withfile);
        return request(table, httpHeader, null);
    }

    /**
     * レコード読み取り。type=fileカラムのフィールドのファイルの内容は取得しない。
     * @param table 読み取り対象テーブル名
     * @param ids 読み取るid_recordのリスト
     * @return JSONObject
     * @throws IOException
     * @throws JSONException
     */
    public JSONObject readRecoed(String table, List<String> ids) throws IOException, JSONException{
        String httpHeader = createHttpHeaderRecsRead(table, ids, false);
        return request(table, httpHeader, null);
    }

    /**
     * レコード読み取り。id_record単一指定。。type=fileカラムのフィールドのファイルの内容は取得しない。
     * @param table 読み取り対象テーブル名
     * @param id 読み取るid_record
     * @return JSONObject
     * @throws IOException
     * @throws JSONException
     */
    public JSONObject readRecoed(String table, String id) throws IOException, JSONException{
        List<String> ids = new ArrayList<String>();
        ids.add(id);
        String httpHeader = createHttpHeaderRecsRead(table, ids, false);
        return request(table, httpHeader, null);
    }

    /**
     * レコード検索
     * @param table 検索対象テーブル名
     * @param condition 検索条件を格納するJSONObject。<br>
     * {"where":"[検索クエリ]", "order by [カラム名] DESC|ASC"}で指定<br>
     * キーwhere, order_byと検索クエリは小文字で記載すること<br>
     * 例:<br>
     * JSONObject condition = new JSONObject();<br>
     * condition.put("where","ttid = '1' and disaster_name = '災害1'");<br>
     * condition.put("order_by","time_update DESC");<br>
     * @param withfile trueの場合type=fileカラムのフィールドにファイルの内容を16進文字列で格納して返す
     * @return JSONObject
     * @throws IOException
     * @throws JSONException
     */
    public JSONObject search(String table, JSONObject condition, boolean withfile) throws IOException, JSONException{
        String httpHeader = createHttpHeaderSearch(table, condition.toString().getBytes(StandardCharsets.UTF_8).length, withfile);
        return request(table, httpHeader, condition);
    }

    /**
     * レコード検索。type=fileカラムのフィールドのファイルの内容は取得しない。
     * @param table 検索対象テーブル名
     * @param condition 検索条件を格納するJSONObject。<br>
     * {"where":"[検索クエリ]", "order by [カラム名] DESC|ASC"}で指定<br>
     * キーwhere, order_byと検索クエリは小文字で記載すること<br>
     * 例:<br>
     * JSONObject condition = new JSONObject();<br>
     * condition.put("where","ttid = '1' and disaster_name = '災害1'");<br>
     * condition.put("order_by","time_update DESC");<br>
     * @return JSONObject
     * @throws IOException
     * @throws JSONException
     */
    public JSONObject search(String table, JSONObject condition) throws IOException, JSONException{
        String httpHeader = createHttpHeaderSearch(table, condition.toString().getBytes(StandardCharsets.UTF_8).length, false);
        return request(table, httpHeader, condition);
    }

    /**
     * レコード削除
     * @param table 削除対象テーブル名
     * @param ids 削除するid_recordのリスト
     * @param life 削除するレコードの寿命を秒数で指定
     * @return JSONObject
     * @throws IOException
     * @throws JSONException
     */
    public JSONObject delete(String table, List<String> ids, int life) throws IOException, JSONException{
        String httpHeader = createHttpHeaderRecsDelete(table, ids, life);
        return request(table, httpHeader, null);
    }

    /**
     * レコード削除。id_record単一指定
     * @param table 削除対象テーブル名
     * @param ids 削除するid_record
     * @param life 削除するレコードの寿命を秒数で指定
     * @return JSONObject
     * @throws IOException
     * @throws JSONException
     */
    public JSONObject delete(String table, String id, int life) throws IOException, JSONException{
        List<String> ids = new ArrayList<String>();
        ids.add(id);
        String httpHeader = createHttpHeaderRecsDelete(table, ids, life);
        return request(table, httpHeader, null);
    }

    /**
     * レコード削除。レコード寿命指定なし。
     * @param table 削除対象テーブル名
     * @param ids 削除するid_recordのリスト
     * @param life 削除するレコードの寿命を秒数で指定
     * @return JSONObject
     * @throws IOException
     * @throws JSONException
     */
    public JSONObject delete(String table, List<String> ids) throws IOException, JSONException{
        String httpHeader = createHttpHeaderRecsDelete(table, ids, INTVAL_NOT_SPECIFIED);
        return request(table, httpHeader, null);
    }

    /**
     * レコード削除。id_record単一指定。レコード寿命指定なし。
     * @param table 削除対象テーブル名
     * @param id 削除するid_record
     * @param life 削除するレコードの寿命を秒数で指定
     * @return JSONObject
     * @throws IOException
     * @throws JSONException
     */
    public JSONObject delete(String table, String id) throws IOException, JSONException{
        List<String> ids = new ArrayList<String>();
        ids.add(id);
        String httpHeader = createHttpHeaderRecsDelete(table, ids, INTVAL_NOT_SPECIFIED);
        return request(table, httpHeader, null);
    }

    /**
     * レコード追加
     * @param table 追加対象テーブル名
     * @param json 追加するレコードの内容のJSONObjct。
     * id_record, time_update, id_node_update, time_discard, flag_invalid, timestamp_sync以外の
     * カラム名をキーとする。
     * @return JSONObject
     * @throws IOException
     * @throws JSONException
     */
    public JSONObject insert(String table, JSONObject json) throws IOException, JSONException{
        String httpHeader = createHttpHeaderRecsInsert(table, json.toString().getBytes(StandardCharsets.UTF_8).length);
        return request(table, httpHeader, json);

    }

    /**
     * レコード更新
     * @param table 更新対象テーブル名
     * @param id 更新対象id_record
     * @param json 更新するレコードの内容のJSONObjct。
     * id_record, time_update, id_node_update, time_discard, flag_invalid, timestamp_sync以外の
     * カラム名をキーとする。
     * @return JSONObject
     * @throws IOException
     * @throws JSONException
     */
    public JSONObject update(String table, String id, JSONObject json) throws IOException, JSONException{
        String httpHeader = createHttpHeaderRecsUpdate(table, id, json.toString().getBytes(StandardCharsets.UTF_8).length);
        return request(table, httpHeader, json);
    }

    /**
     * ファイル読み取り
     * @param table 読み取り対象テーブル名
     * @param id 読み取り対象のid_record
     * @param field type=fileのカラム名
     * @return ファイルの内容のバイト配列
     * @throws IOException
     * @throws JSONException
     */
    public byte [] fileRead(String table, String id, String field) throws IOException, JSONException{
        String httpHeader = createHttpHeaderFilesGet(table, id, field);
        return requestResponseBinry(table, httpHeader);
    }

    /**
     * ファイル削除
     * @param table 削除対象テーブル名
     * @param id 削除対象のid_record
     * @param field type=fileのカラム名
     * @return JSONObject
     * @throws IOException
     * @throws JSONException
     */
    public JSONObject fileDelete(String table, String id, String field)throws IOException, JSONException{
        String httpHeader = createHttpHeaderFilesDelete(table, id, field);
        return request(table, httpHeader, null);
    }

    /**
     * ファイル書き込み
     * @param table 書き込み対象テーブル名
     * @param id 書き込み対象のid_record
     * @param field type=fileのカラム名
     * @param filePath 書き込むファイルのパス
     * @param life レコードの寿命を秒数デイ指定
     * @return JSONObject
     * @throws IOException
     * @throws JSONException
     */
    public JSONObject fileWrite(String table, String id, String field, String filePath, int life) throws IOException, JSONException{
        File attahceFile = new File(filePath);
        byte [] data =  FileUtils.readFileToByteArray(attahceFile);
        String httpHeader = createHttpHeaderFilesPut(table,data.length,id,field, life);
        return requestBinary(table, httpHeader, data);
    }

    /**
     * ファイル書き込み。レコード寿命指定なし。
     * @param table 書き込み対象テーブル名
     * @param id 書き込み対象のid_record
     * @param field type=fileのカラム名
     * @param filePath 書き込むファイルのパス
     * @return JSONObject
     * @throws IOException
     * @throws JSONException
     */
    public JSONObject fileWrite(String table, String id, String field, String filePath) throws IOException, JSONException{
        File attahceFile = new File(filePath);
        byte [] data =  FileUtils.readFileToByteArray(attahceFile);
        String httpHeader = createHttpHeaderFilesPut(table,data.length,id,field, INTVAL_NOT_SPECIFIED);
        return requestBinary(table, httpHeader, data);
    }

    /**
     * レコード能動配布
     * @param table 対象テーブル名
     * @param id 対象のid_record
     * @param transport 伝送路指定。udpまたはtcp
     * @return JSONObject
     * @throws IOException
     * @throws JSONException
     */
    public JSONObject push(String table , String id, String transport) throws IOException, JSONException{
        String httpHeader = createHttpHeaderPush(table, id, transport);
        return request(table, httpHeader, null);
    }

    /**
     * レコード能動配布。伝送路はudp。
     * @param table 対象テーブル名
     * @param id 対象のid_record
     * @return JSONObject
     * @throws IOException
     * @throws JSONException
     */
    public JSONObject push(String table , String id) throws IOException, JSONException{
        String httpHeader = createHttpHeaderPush(table, id, "udp");
        return request(table, httpHeader, null);
    }

    /**
     * レスポンスボディからid_recordを取得する
     * @param responseJson requestメソッドが返すJSONObject
     * @return id_record
     * @throws JSONException
     */
    public String getIdRecord(JSONObject responseJson) throws JSONException{
        return responseJson.getJSONObject("body").optString("id_record");

    }

    /**
     * Unix Domain Socketへ接続する。
     * @param socketFile ソケットファイル
     * @return 接続済みのSocketChannel
     * @throws IOException 接続失敗時
     */
    private SocketChannel connectUnixSocket(File socketFile) throws IOException {
        UnixDomainSocketAddress address = UnixDomainSocketAddress.of(socketFile.toPath());
        SocketChannel channel = SocketChannel.open(StandardProtocolFamily.UNIX);
        channel.configureBlocking(false);
        channel.connect(address);
        while (!channel.finishConnect()) {
            waitUntilReady(channel, SelectionKey.OP_CONNECT, CONNECT_TIMEOUT_LOG);
        }
        return channel;
    }

    /**
     * 指定したI/O操作が可能になるまで待機する。
     * @param channel 通信チャネル
     * @param operation SelectionKeyの操作種別(OP_CONNECT/OP_READ/OP_WRITE)
     * @param timeoutLabel タイムアウト時に出力する識別ラベル
     * @throws IOException 待機失敗またはタイムアウト時
     */
    private void waitUntilReady(SocketChannel channel, int operation, String timeoutLabel) throws IOException {
        try (Selector selector = Selector.open()) {
            channel.register(selector, operation);
            int ready = selector.select(READ_TIMEOUT_MS);
            if (ready == 0) {
                throw new SocketTimeoutException(timeoutLabel);
            }
        }
    }

    /**
     * バイト列を全量書き込む。
     * @param channel 通信チャネル
     * @param data 送信データ
     * @throws IOException 書き込み失敗またはタイムアウト時
     */
    private void writeFully(SocketChannel channel, byte[] data) throws IOException {
        ByteBuffer buffer = ByteBuffer.wrap(data);
        while (buffer.hasRemaining()) {
            int len = channel.write(buffer);
            if (len == 0) {
                waitUntilReady(channel, SelectionKey.OP_WRITE, WRITE_TIMEOUT_LOG);
            }
        }
    }

    /**
     * タイムアウト付きでチャネルから読み込む。
     * @param channel 通信チャネル
     * @param buffer 読み込み先バッファ
     * @return 読み込んだバイト数(EOF時は-1)
     * @throws IOException 読み込み失敗またはタイムアウト時
     */
    private int readWithTimeout(SocketChannel channel, ByteBuffer buffer) throws IOException {
        while (true) {
            int len = channel.read(buffer);
            if (len != 0) {
                return len;
            }
            waitUntilReady(channel, SelectionKey.OP_READ, READ_TIMEOUT_LOG);
        }
    }

    /**
     * 指定バイト数だけ読み込む。
     * @param channel 通信チャネル
     * @param contentLength 読み取りバイト数
     * @return 読み取り結果
     * @throws IOException 読み込み失敗、EOF、またはタイムアウト時
     */
    private byte[] readFixedLength(SocketChannel channel, int contentLength) throws IOException {
        byte[] data = new byte[contentLength];
        ByteBuffer buffer = ByteBuffer.wrap(data);
        while (buffer.hasRemaining()) {
            int len = readWithTimeout(channel, buffer);
            if (len < 0) {
                throw new IOException("Unexpected EOF while reading response body.");
            }
        }
        return data;
    }

    /**
     * HTTPリクエストを送信する
     * @param table
     * @param httpHeader
     * @param requestBody
     * @return
     * @throws IOException
     * @throws JSONException
     */
    private JSONObject request(String table, String httpHeader, JSONObject requestBody) throws IOException, JSONException{
        logger.debug("REQUEST START.");
        logger.debug(httpHeader);

        JSONObject responseJson= new JSONObject();

        final File socketFile = new File(SOCKETFILE);
        boolean connected = false;

        SocketChannel sock = null;
        try{
            sock = connectUnixSocket(socketFile);

            connected = true;
            logger.debug("CONNECTED.");

            // HTTPリクエスト送信
            writeFully(sock, httpHeader.getBytes(StandardCharsets.UTF_8));
            if(requestBody != null) {
                writeFully(sock, requestBody.toString().getBytes(StandardCharsets.UTF_8));
            }
            logger.debug("REQUEST SEND.");

            // レスポンス取得
            StringBuilder responseBuilder = new StringBuilder();
            responseJson = getResponseHeader(sock);

            int contentLength = responseJson.getInt("contentLength");
            int status = responseJson.getInt("status");
            // ボディの読み取り
            if ( contentLength > 0) {
                byte[] data = readFixedLength(sock, contentLength);
                responseBuilder.append(new String(data, StandardCharsets.UTF_8));
            }
            logger.debug("RESPONSE HEADER RECIEVED.");
            if(status != 200) {
                logger.error(String.format("%d - Request failed.", status));
            }

            String responseStr = responseBuilder.toString();
            logger.debug(responseStr);

            responseJson.put("body", new JSONObject(responseStr));
        }catch (IOException e) {
            if (e instanceof SocketTimeoutException) {
                logger.error(e.getMessage());
            }
            if(! connected) {
                logger.info(String.format("can not connect %s.", SOCKETFILE));
            }
            throw e;
        }finally {
            if(sock != null) {
                sock.close();
            }
        }

        return responseJson;
    }

    /**
     * バイナリデータをボディに持つHTTPリクエストを送信する
     * @param table
     * @param httpHeader
     * @param data
     * @return
     * @throws IOException
     * @throws JSONException
     */
    private JSONObject requestBinary(String table, String httpHeader, byte [] data) throws IOException, JSONException{
        logger.debug("REQUEST_BINARY START.");
        logger.debug(httpHeader);

        JSONObject responseJson= new JSONObject();

        final File socketFile = new File(SOCKETFILE);
        boolean connected = false;
        SocketChannel sock = null;
        try {
            sock = connectUnixSocket(socketFile);

            connected = true;
            logger.debug("CONNECTED.");

            // HTTPリクエスト送信
            writeFully(sock, httpHeader.getBytes(StandardCharsets.UTF_8));
            writeFully(sock, data);
            logger.debug("REQUEST SEND.");

            // レスポンス取得
            StringBuilder responseBuilder = new StringBuilder();
            responseJson = getResponseHeader(sock);

            int contentLength = responseJson.getInt("contentLength");
            int status = responseJson.getInt("status");
            // ボディの読み取り
            if ( contentLength > 0) {
                data = readFixedLength(sock, contentLength);
                responseBuilder.append(new String(data, StandardCharsets.UTF_8));
            }
            logger.debug("RESPONSE HEADER RECIEVED.");
            if(status != 200) {
                logger.error(String.format("%d - Request failed.", status));
            }

            String responseStr = responseBuilder.toString();
            logger.debug(responseStr);

            responseJson.put("body", new JSONObject(responseStr));
        }catch (IOException e) {
            if (e instanceof SocketTimeoutException) {
                logger.error(e.getMessage());
            }
            if(! connected) {
                logger.info(String.format("can not connect %s.", SOCKETFILE));
            }
            throw e;
        }finally {
            if(sock != null) {
                sock.close();
            }
        }

        return responseJson;
    }

    /**
     * HTTPリクエストを送信しバイナリデータを受信する
     * @param table
     * @param httpHeader
     * @return
     * @throws IOException
     * @throws JSONException
     */
    private byte []  requestResponseBinry(String table, String httpHeader) throws IOException, JSONException{
        logger.debug("REQUEST_RESPONSE_BINARY START.");
        logger.debug(httpHeader);
        byte []  data = null;
        final File socketFile = new File(SOCKETFILE);
        boolean connected = false;

        SocketChannel sock = null;
        try {
            sock = connectUnixSocket(socketFile);

            connected = true;
            logger.debug("CONNECTED.");

            // HTTPリクエスト送信
            writeFully(sock, httpHeader.getBytes(StandardCharsets.UTF_8));
            logger.debug("REQUEST SEND.");

            // レスポンスヘッダー取得
            JSONObject responseHeader = getResponseHeader(sock);
            int contentLength = responseHeader.getInt("contentLength");
            int status = responseHeader.getInt("status");
            if(status == 200) {
                data = readFixedLength(sock, contentLength);
            }

        }catch (IOException e) {
            if (e instanceof SocketTimeoutException) {
                logger.error(e.getMessage());
            }
            if(! connected) {
                logger.info(String.format("can not connect %s.", SOCKETFILE));
            }
            throw e;
        }finally {
            if(sock != null) {
                sock.close();
            }
        }

        return data;
    }

    /**
     * レスポンスヘッダーを読み取り、HttpStatusとContent-Lengthを返却
     * @param reader
     * @return
     * @throws IOException
     * @throws JSONException
     */
    private JSONObject getResponseHeader(SocketChannel channel) throws IOException, JSONException {
        StringBuilder responseHeaderBuilder = new StringBuilder();
        ByteBuffer oneByte = ByteBuffer.allocate(1);
        while (true) {
            oneByte.clear();
            int len = readWithTimeout(channel, oneByte);
            if (len < 0) {
                break;
            }
            oneByte.flip();
            responseHeaderBuilder.append((char)(oneByte.get() & 0xff));
            // HTTPヘッダーの終端（\r\n\r\n）を検出
            if (responseHeaderBuilder.toString().endsWith("\r\n\r\n")) {
                break;
            }
        }
        String responseHeaders = responseHeaderBuilder.toString();
        logger.debug(responseHeaders);

        String [] responseHeadersArray = responseHeaders.split("\n");
        int contentLength = INTVAL_NOT_SPECIFIED;
        int httpStatus = INTVAL_NOT_SPECIFIED;
        for(int i = 0; i < responseHeadersArray.length; i++) {

            if (responseHeadersArray[i].startsWith("Content-Length:")) {
                contentLength = Integer.parseInt(responseHeadersArray[i].split(":")[1].trim());
            }
            if (responseHeadersArray[i].startsWith("HTTP/1.1")) {
            	httpStatus = Integer.parseInt(responseHeadersArray[i].split(" ")[1].trim());
            }
        }

    	JSONObject result = new JSONObject();
        result.put("contentLength", contentLength);
        result.put("status", httpStatus);
        return result;
    }

    /**
     * 読み取ったレコードが自ノードのものか判定する
     * @param reader
     * @return
     * @throws JSONException
     */
    public boolean retMine(JSONObject rec) throws JSONException {
        boolean result = false;
        String t = rec.optString("id_node_update");
        String mineHex = "0333" + String.format("%04x", ID_MINE );
        if (t.equals(mineHex))
            result = true;
        return result;
    }
}
