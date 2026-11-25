package jp.ecom_plat.map.servlet;

import java.io.File;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.context.ApplicationContext;

import jp.ecom_plat.map.db.AttrInfo;
import jp.ecom_plat.map.db.ExMapDB;
import jp.ecom_plat.map.db.FeatureResultList;
import jp.ecom_plat.map.db.LayerInfo;
import jp.ecom_plat.map.util.DBLang;
import jp.ecom_plat.saigaitask.dto.LoginDataDto;
import jp.ecom_plat.saigaitask.entity.db.MapmasterInfo;
import jp.ecom_plat.saigaitask.entity.db.TablecsvcolumnInfo;
import jp.ecom_plat.saigaitask.entity.db.TablemasterInfo;
import jp.ecom_plat.saigaitask.entity.db.TracktableInfo;
import jp.ecom_plat.saigaitask.service.db.MapmasterInfoService;
import jp.ecom_plat.saigaitask.service.db.TablecsvcolumnInfoService;
import jp.ecom_plat.saigaitask.service.db.TablemasterInfoService;
import jp.ecom_plat.saigaitask.service.db.TracktableInfoService;
import jp.ecom_plat.saigaitask.util.SaigaiTaskDBLang;
import jp.ecom_plat.saigaitask.util.SpringContext;

/**
 * Open-Xedgeカスタマイズ
 * - CSVヘッダーの２行目以降に情報項目の説明を追加する
 */
public class SaigaiTaskReportServlet extends ReportServlet {
	
	/**
	 * 情報項目の説明を追加する。
	 * ReportServlet#createReportAsCSV 関数でタイトル行出力の後で呼び出す。
	 */
	public void writeDescriptionRow(HttpServletRequest request, File outfile, FeatureResultList featureResultList, String delimiter, String quotation, String chcode, String linefeed, String epsg, boolean lonlat,
			DBLang ecomlang, String lineFeed, String DQ, String DQDQ, String DELIM,
			LayerInfo layerInfo, boolean hasGeomType, OutputStreamWriter writer) throws IOException {

		// 出力不要なら何もしない
		if(!"true".equals(request.getParameter("coldescription"))) {
			return;
		}
		
		// Servletなので@ResourceによるDIが使えないためここでサービスなど準備する
		ApplicationContext ac = SpringContext.getApplicationContext();
		SaigaiTaskDBLang lang = ac.getBean(SaigaiTaskDBLang.class);
		LoginDataDto loginDataDto = ac.getBean(LoginDataDto.class);
		TablecsvcolumnInfoService tablecsvcolumnInfoService = ac.getBean(TablecsvcolumnInfoService.class);
		TracktableInfoService tracktableInfoService = ac.getBean(TracktableInfoService.class);
		TablemasterInfoService tablemasterInfoService = ac.getBean(TablemasterInfoService.class);
		MapmasterInfoService mapmasterInfoService = ac.getBean(MapmasterInfoService.class);

		Map<String, String> descriptionMap = new HashMap<>();

		// レイヤIDからテーブルマスタ情報IDを取得する
		TracktableInfo ttbl = tracktableInfoService.findByTrackDataIdAndTablename(loginDataDto.getTrackdataid(), layerInfo.layerId);
		TablemasterInfo master = null;
		if (ttbl == null) {
			MapmasterInfo mastermap = mapmasterInfoService.findByLocalgovInfoId(loginDataDto.getLocalgovinfoid());
			master = tablemasterInfoService.findByMapmasterInfoIdAndLayerId(mastermap.id, layerInfo.layerId);
		}
		else {
			master = tablemasterInfoService.findById(ttbl.tablemasterinfoid);
		}

		// ユーザ定義の項目説明をロード
		if(master!=null) {
			List<TablecsvcolumnInfo> csvcolInfos = tablecsvcolumnInfoService.findByTablemasterinfoId(master.id);
			for(TablecsvcolumnInfo csvcolInfo : csvcolInfos) {
				String description = csvcolInfo.getAttrexplain();
				//区切り文字が含まれていれば変換（" ===> ""）or (' ===> '')
				description = description.replaceAll(DQ,DQDQ);
				descriptionMap.put(csvcolInfo.getAttrid(), description);
			}
		}

		// 項目説明行を生成
		StringBuffer line = new StringBuffer();
		
		String defaultDescription = lang.__("System reservation");
		
		//主キー
		line.append(DQ).append(descriptionMap.getOrDefault("gid", defaultDescription)).append(DQ);
		//位置情報(WKT)
		if(hasGeomType){
			line.append(DELIM).append(DQ).append(descriptionMap.getOrDefault("wkt", defaultDescription)).append(DQ);
			//経度緯度
			if (lonlat) {
				line.append(DELIM).append(DQ).append(descriptionMap.getOrDefault("lon", lang.__("Longitude"))).append(DQ);
				line.append(DELIM).append(DQ).append(descriptionMap.getOrDefault("lat", lang.__("Latitude"))).append(DQ);
			}
		}
		//属性
		for(AttrInfo attrInfo : layerInfo.getAttrIterable()){
			if (attrInfo.isGroup()){
				continue;
			}
			// 説明がなければデフォルトの項目説明をセットする
			if(descriptionMap.containsKey(attrInfo.attrId)==false) {
				String description = null;
				/*
				文字列(長さ20以下)　⇒　自由記述（改行不可）
				文字列(長さ21以上)　⇒　自由記述（改行可）
				選択⇒　次の中から選択 [未対応, 対応中, 対応済み]
				数値(整数)　⇒　数値（整数のみ）
				数値　⇒　数値（小数可）
				日付 ⇒　日付（書式： YYYY/MM/DD）
				日付と時間　⇒　日付と時間（書式： YYYY/MM/DD hh:mm:ss）
				チェックボックス　⇒　該当する場合[〇]を記述
				URL　⇒　 URL（書式： <a href="URL">リンク名</a> ）
				HTML　⇒　HTML　　※ただし、HTML型はOpen-Xedge未対応
				*/
				switch(attrInfo.dataType) {
				case AttrInfo.DATATYPE_TEXT:
					if (attrInfo.length <= 20) {
						description = lang.__("Free description (no line breaks)");
					}
					else {
						description = lang.__("Free description (line breaks allowed)");
					}
					break;
				case AttrInfo.DATATYPE_SELECT:
				case AttrInfo.DATATYPE_SELECT_INTEGER:
					description = lang.__("Select from the following [{0}]", attrInfo.dataExp);
					break;
				case AttrInfo.DATATYPE_INTEGER:
					description = lang.__("Numerical value (integer only)");
					break;
				case AttrInfo.DATATYPE_FLOAT:
					description = lang.__("Numerical value (decimal)");
					break;
				case AttrInfo.DATATYPE_DATE:
					description = lang.__("Date (Format: YYYY / MM / DD)");
					break;
				case AttrInfo.DATATYPE_DATETIME:
					description = lang.__("Date and time (format: YYYY / MM / DD hh: mm: ss)");
					break;
				case AttrInfo.DATATYPE_CHECKBOX:
					description = lang.__("Describe [{0}] if applicable", attrInfo.dataExp);
					break;
				case AttrInfo.DATATYPE_URL:
					description = lang.__("URL (Format: <a href=\"URL\"> link name </a>)", attrInfo.dataExp);
					break;
				case AttrInfo.DATATYPE_HTML:
					description = "HTML";
					break;
				}
				if(description!=null) {
					// 必須入力の場合
					if(!attrInfo.nullable) {
						description += lang.__("* Required");
					}
					//区切り文字が含まれていれば変換（" ===> ""）or (' ===> '')
					description = description.replaceAll(DQ,DQDQ);
					descriptionMap.put(attrInfo.attrId, description);
				}
			}
			line.append(DELIM).append(DQ).append(descriptionMap.getOrDefault(attrInfo.attrId, "")).append(DQ);
		}
		//公開状態
		if (layerInfo.getPubView() != null) {
			// ※多言語化はeコミマップと合わせる必要あり（Public->公開、Private->非公開）
			String publicDataExp = ExMapDB.getPublicText()+","+ExMapDB.getPrivateText();
			String publicDescription = lang.__("Select from the following [{0}]", publicDataExp);
			line.append(DELIM).append(DQ).append(descriptionMap.getOrDefault("_pub", publicDescription)).append(DQ);
		}
		//メタ情報
		line.append(DELIM).append(DQ).append(descriptionMap.getOrDefault("time_from", defaultDescription)).append(DQ);
		line.append(DELIM).append(DQ).append(descriptionMap.getOrDefault("time_to", defaultDescription)).append(DQ);
		line.append(DELIM).append(DQ).append(descriptionMap.getOrDefault("userid", defaultDescription)).append(DQ);
		line.append(DELIM).append(DQ).append(descriptionMap.getOrDefault("created", defaultDescription)).append(DQ);
		line.append(DELIM).append(DQ).append(descriptionMap.getOrDefault("moduserid", defaultDescription)).append(DQ);
		line.append(DELIM).append(DQ).append(descriptionMap.getOrDefault("modified", defaultDescription)).append(DQ);
		
		line.append(lineFeed);
		writer.write(line.toString());
		writer.flush();
	}
}
