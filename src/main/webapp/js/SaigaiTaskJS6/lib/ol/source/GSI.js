/* Copyright (c) 2009 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, availible at the root
 * application directory.
 */
ol.source.GSI = function GSI(opt_options)
{
	var options = opt_options || {};
	
	var gsiInfos = {
		STD:{url:"https://cyberjapandata.gsi.go.jp/xyz/std/{z}/{x}/{y}.png",maxZoom:18}, //2～18
		ORT:{url:"https://cyberjapandata.gsi.go.jp/xyz/ort/{z}/{x}/{y}.jpg",maxZoom:18}, //2～18
		GAZO1:{url:"https://cyberjapandata.gsi.go.jp/xyz/gazo1/{z}/{x}/{y}.jpg",maxZoom:17}, //10～17
		GAZO2:{url:"https://cyberjapandata.gsi.go.jp/xyz/gazo2/{z}/{x}/{y}.jpg",maxZoom:17}, //15～17
		GAZO3:{url:"https://cyberjapandata.gsi.go.jp/xyz/gazo3/{z}/{x}/{y}.jpg",maxZoom:17}, //15～17
		GAZO4:{url:"https://cyberjapandata.gsi.go.jp/xyz/gazo4/{z}/{x}/{y}.jpg",maxZoom:17}, //15～17
		TOHO1:{url:"https://cyberjapandata.gsi.go.jp/xyz/toho1/{z}/{x}/{y}.jpg",maxZoom:17}, //15～17
		TOHO2:{url:"https://cyberjapandata.gsi.go.jp/xyz/toho2/{z}/{x}/{y}.jpg",maxZoom:18}, //15～18
		TOHO3:{url:"https://cyberjapandata.gsi.go.jp/xyz/toho3/{z}/{x}/{y}.jpg",maxZoom:18}, //15～18
		TOHO4:{url:"https://cyberjapandata.gsi.go.jp/xyz/toho4/{z}/{x}/{y}.jpg",maxZoom:18}, //15～18
		PALE:{url:"https://cyberjapandata.gsi.go.jp/xyz/pale/{z}/{x}/{y}.png",maxZoom:18}, //12～18
		//RELIEF:{url:"https://cyberjapandata.gsi.go.jp/xyz/relief/{z}/{x}/{y}.png",maxZoom:15}, //5～15
		BLANK:{url:"https://cyberjapandata.gsi.go.jp/xyz/blank/{z}/{x}/{y}.png",maxZoom:14} //5～14
	};
	//5-14 航空写真広域用
	var BLANK_MAP_URL = "https://cyberjapandata.gsi.go.jp/xyz/blank/{z}/{x}/{y}.png";
	/** 標準のクレジット表記 */
	var GSI_ATTRIBUTION = "<a href=\"https://maps.gsi.go.jp/development/ichiran.html\" target=\"_blank\">国土地理院</a>";
	
	options.attributions = [GSI_ATTRIBUTION];
	//type取得
	var type = "STD";
	if (options.type) type = options.type;
	//urlを設定
	options.url = gsiInfos[type].url;
	
	//デジタルズームは標準対応
	options.maxZoom = gsiInfos[type].maxZoom;
	
	//ズームレベル変更時に setAttributionを呼び出す
	if (options.map) {
		var self = this;
		var view = options.map.getView();
		options.map.on('moveend', function(evt){
			var z = view.getZoom();
			//attribution入れ替え
			var attr;
			var preAttribution = self.getAttributions()[0]; 
			if (type == "STD" && 5 <= z && z <= 8) {
				attr = 
					"<br/>The bathymetric contours are derived from those contained within the GEBCO Digital Atlas,<br/>"
					+"published by the BODC on behalf of IOC and IHO (2003) (http://www.gebco.net)<br/>"
					+"海上保安庁許可第222510号(水路業務法第25条に基づく類似刊行物)<br/>"
					+GSI_ATTRIBUTION;
			} else if (type == "ORT" && 9 <= z && z <= 13) {
				attr = 
					"<br/>Landsat8画像(GSI,TSIC,GEO Grid/AIST), Landsat8画像(courtesy of the U.S. Geological Survey), 海底地形(GEBCO)<br/>"
					+GSI_ATTRIBUTION;
			} else if (type == "ORT" && 2 <= z && z <= 8) {
				attr = 
					"<br/>Images on 世界衛星モザイク画像 obtained from site <a href=\"https://lpdaac.usgs.gov/data_access\" target=\"_blank\">https://lpdaac.usgs.gov/data_access</a><br/> maintained by the NASA Land Processes Distributed Active Archive Center (LP DAAC),<br/>"
					+"USGS/Earth Resources Observation and Science (EROS) Center,<br/>Sioux Falls, South Dakota, (Year). Source of image data product.<br/>"
					+GSI_ATTRIBUTION;
			} else {
				attr = GSI_ATTRIBUTION;
			}
			//attributions更新
			if (preAttribution != attr) {
				self.setAttributions([attr]);
			}
		});
	}
	
	ol.source.XYZ.call(this, options);
}
ol.inherits(ol.source.GSI, ol.source.XYZ);