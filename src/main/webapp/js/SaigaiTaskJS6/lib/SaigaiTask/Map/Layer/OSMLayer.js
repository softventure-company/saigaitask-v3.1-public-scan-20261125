/**
 * OpenStreetMapベースレイヤ
 * @requires SaigaiTask/Map/Layer.js
 * @requires SaigaiTask/Map/Layer/Type.js
 */
SaigaiTask.Map.Layer.OSMLayer = new SaigaiTask.Class(ol.layer.Tile, {
	/**
	 * OSMレイヤ情報
	 */
	layerInfo: null,

	/**
	 *
	 * @param layerInfo referenceLayerInfo
	 */
	initialize: function(layerInfo) {
		// 引数を処理
		var me = this;
		me.layerInfo = layerInfo;

		var url = layerInfo.wmsURL;
		if(!url.match(".*\\$\{z\}\/\\$\{x\}\/\\$\{y\}\.png$")){
			if(!url.match(".*/$")) url += "/";
			url += "${z}/${x}/${y}.png";
		}
		var options = {
			visibility: layerInfo.visibility,
			buffer: 0,
			alpha: true,
			opacity: 1.0,
			isBaseLayer: true
		};

		// WMSレイヤの初期化
		this._super({source: new ol.source.OSM()});
		
		layerInfo.layer = this;
	}
});

SaigaiTask.Map.Layer.OSMLayer.type = SaigaiTask.Map.Layer.Type.OSM;
