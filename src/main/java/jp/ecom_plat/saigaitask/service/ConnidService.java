package jp.ecom_plat.saigaitask.service;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

import jakarta.annotation.Resource;
import jakarta.servlet.ServletContext;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import jp.ecom_plat.saigaitask.util.Config;

/**
 * SIP4D-ZIP の connid（Connection ID）の処理を行うクラス
 */
@org.springframework.stereotype.Service
public class ConnidService {
	protected static final String TEMPLATE_DIRECTORY = Config.getString("SIP4D_ZIP_CONNID_TEMPLATE_DIRECTORY");
	protected static final long TEMPLATE_DATA_EXPIRATION_TIME = Long.parseLong(Config.getString("SIP4D_ZIP_CONNID_TEMPLATE_EXPIRATION_TIME"));
	private Logger logger = LogManager.getLogger(ConnidService.class);
	private Map<String, Map<String, Map<String, String>>> codeConnidValuePropertyMap = new HashMap<>();
	private Map<String, Map<String, JSONArray>> codeConnidValueListMap = new HashMap<>();
	private long lastLoadTime = 0;

	@Resource
	protected ServletContext application;

	/**
	 * テンプレートファイルをメモリ上に読込む
	 */
	private void loadTemplate() {
		try {
	
			// テンプレートデータの有効期限を過ぎていなければ、再読込しない
			long currentTime = System.currentTimeMillis();
			if (currentTime - lastLoadTime < TEMPLATE_DATA_EXPIRATION_TIME * 1000)
				return;
			lastLoadTime = currentTime;
			codeConnidValuePropertyMap.clear();
			codeConnidValueListMap.clear();

			File dir = new File(TEMPLATE_DIRECTORY);
			// WEB-INFO からの相対パスを絶対パスに変換する
			if (!dir.isAbsolute()) {
				dir = new File(application.getRealPath("/WEB-INF"+"/" + TEMPLATE_DIRECTORY.replaceAll("\\\\", "/")));
			}

			// テンプレートディレクトリの全 json ファイルを読込む
			File[] files = dir.listFiles();
			for (File file : files) {
				// json ファイル以外はスキップする
				if (!file.isFile() || !file.getName().toLowerCase().endsWith(".json"))
					continue;
				String jsonStr;
				try {
					jsonStr = Files.readString(Paths.get(file.getAbsolutePath()), StandardCharsets.UTF_8);
				}
				catch (IOException e) {
					logger.error("Failed to read JSON file: " + file.getAbsolutePath(), e);
					return;
				}
				JSONObject json = null;
				try {
					json = new JSONObject(jsonStr);
				} catch (Exception e) {
				}
				if (json == null || !json.has("members") || !json.has("properties_value"))
					continue;

				// connid から valus（JSON配列）を取得する Map を作成する
				Map<String, JSONArray> connidValuestMap = new HashMap<>(); 
				JSONArray members = json.getJSONArray("members");
				for (int i = 0; i < members.length(); i++) {
					JSONObject member = members.getJSONObject(i);
					if (member.has("key") && member.getString("key").equals("columns")) {
						JSONArray existMembers = member.getJSONArray("exist_members");
						for (int j = 0; j < existMembers.length(); j++) {
							JSONObject existMember = existMembers.getJSONObject(j);
							if (existMember.has("keys") && existMember.getJSONArray("keys").toList().contains("conn_attr_list")
									&& existMember.has("ifkeys") && existMember.getJSONArray("ifkeys").toList().contains("connid")) {
								String connid = existMember.getString("ifvalue");
								JSONArray values = existMember.getJSONArray("values");
								connidValuestMap.put(connid, values);
							}
						}
					}
				}

				// values の値から properties_value の値を求める Map を作成する
				Map<String, Map<String, String>> conidValuePropertyMap = new HashMap<>();
				Map<String, JSONArray> conidValueListMap = new HashMap<>();
				JSONArray propertyValue = json.getJSONArray("properties_value");
				for (int i = 0; i < propertyValue.length(); i++) {
					JSONObject property = propertyValue.getJSONObject(i);
					if (property.has("connid")) {
						String connid = property.getString("connid");
						JSONArray connattrValues = connidValuestMap.get(connid);
						if (connattrValues != null) {
							Map<String, String> valuePropertyMap = new HashMap<>();
							JSONArray propertyValues = property.getJSONArray("values");
							for (int j = 0; j < propertyValues.length(); j++) {
								if (j >= connattrValues.length())
									break;
								valuePropertyMap.put(connattrValues.getString(j), propertyValues.getString(j));
							}
							conidValuePropertyMap.put(connid, valuePropertyMap);
							conidValueListMap.put(connid, propertyValues);
						}
					}
				}

				String name = file.getName();
				String code = name.substring(0, name.indexOf('.'));
				codeConnidValuePropertyMap.put(code, conidValuePropertyMap);
				codeConnidValueListMap.put(code, conidValueListMap);
			}

		} catch (JSONException e) {
			logger.error("ConnidService#loadTemplate: ", e);
		}
	}

	/**
	 * Converter のインスタンスを返す
	 * @param code
	 * @return
	 */
	public Converter getConverter(String code, JSONObject columnsJson) {
		return new Converter(code, columnsJson);
	}

	/**
	 * List型の値を、テンプレートに従って変換するクラス
	 */
	public class Converter {
		private Map<String, JSONObject> nameToColumn = new HashMap<>();
		private Map<String, JSONObject> connidToColumn = new HashMap<>();
		private Map<String, Map<String, String>> connidValuePropertyMap = null;
		private Map<String, JSONArray> codeConnidValueListMap = null;

		/**
		 * コンストラクタ
		 * @param code
		 * @param columnsJson
		 */
		private Converter(String code, JSONObject columnsJson) {
			synchronized (ConnidService.this.codeConnidValuePropertyMap) {
				// テンプレートを読込む
				loadTemplate();
				this.connidValuePropertyMap = ConnidService.this.codeConnidValuePropertyMap.get(code);
				this.codeConnidValueListMap = ConnidService.this.codeConnidValueListMap.get(code);
			}

			// name または connid から columns.json の項目を取得する Map を作成する
			JSONArray columnArray = columnsJson.getJSONArray("columns");
			for (int i = 0; i < columnArray.length(); i++) {
				JSONObject column = columnArray.getJSONObject(i);
				if (column.has("connid")) {
					nameToColumn.put(column.getString("name"), column);
					connidToColumn.put(column.getString("connid"), column);
				}
			}
		}

		/**
		 * List型の値の一覧を返す
		 * @param column
		 * @return
		 */
		public JSONArray getValueList(JSONObject column) {
			if (column.has("connid")) {
				String connid = column.getString("connid");
				JSONArray propertyValue = codeConnidValueListMap.get(connid);
				if (propertyValue != null)
					return codeConnidValueListMap.get(connid);
			}
			if (column.has("value_list")) {
				return column.getJSONArray("value_list");
			}
			return null;			
		}

		/**
		 * 選択型の値を変換する
		 * @param column
		 * @param value
		 * @return
		 */
		public String getListValueByName(String name, String value) {
			return getListValue(nameToColumn.get(name), value);
		}
		public String getListValueByConnid(String connid, String value) {
			return getListValue(connidToColumn.get(connid), value);
		}
		private String getListValue(JSONObject column, String value) {	
			try {
				if (column == null)
					return value;
				if (connidValuePropertyMap == null)
					return value;
				String connid = column.getString("connid");
				Map<String, String> valuePropertyMap = connidValuePropertyMap.get(connid);
				if (valuePropertyMap == null)
					return value;

				// value_list をサーチ
				if (!column.has("value_list"))
					return value;
				JSONArray valueList = column.getJSONArray("value_list");
				for (int i = 0; i < valueList.length(); i++) {
					String listValue = valueList.getString(i);
					if (listValue.equals(value)) {
						// conn_attr_list の値を取得
						String connAttr = column.getJSONArray("conn_attr_list").getString(i);
						// テンプレートに従って値を変換する
						String popertyValue = valuePropertyMap.get(connAttr);
						if (popertyValue == null)
							return value;
						return popertyValue;
					}
				}
				return value;

			} catch (JSONException e) {
				logger.error("ConnidService#getListValue: ", e);
				return value;
			}
		}
	}

}