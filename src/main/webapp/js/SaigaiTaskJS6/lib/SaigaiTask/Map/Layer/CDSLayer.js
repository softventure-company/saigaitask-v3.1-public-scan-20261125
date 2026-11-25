/**
 * GeoSpaceCDSベースレイヤ
 * @requires SaigaiTask/Map/Layer.js
 * @requires SaigaiTask/Map/Layer/Type.js
 * requires ol/source/GeoSpaceCDS.js
 */
SaigaiTask.Map.Layer.CDSLayer = new SaigaiTask.Class(ol.layer.Tile, {

	/**
	 * CDSレイヤ情報
	 * @type {SaigaiTask.Map.Layer.LayerInfo}
	 */
	layerInfo: null,

	/**
	 *
	 * @param {SaigaiTask.Map.Layer.LayerInfo} layerInfo レイヤ情報
	 */
	initialize: function(layerInfo) {

		// 引数を処理
		var me = this;
		me.layerInfo = layerInfo;

		var options = {
			visibility: layerInfo.visibility,
			buffer: 0,
			alpha: true,
			opacity: 1.0,
			isBaseLayer: true
		};
		
		var matrixIds = [];
		//for (var i=0; i<=this.map.numZoomLevels; i++) { matrixIds.push({identifier:i}); }
		options.name = layerInfo.name;

		// @see https://github.com/NIED-DIR/ecommap/blob/2.7.0/webapps/map/map/eMap.js#L901
		var sourceOptions = {attributions:[layerInfo.attribution]};
		sourceOptions.url = layerInfo.wmsURL;
		sourceOptions.key = layerInfo.wmsFeatureURL;
		if (layerInfo.maxZoomLevel > 0) sourceOptions.maxZoom = layerInfo.maxZoomLevel;
		sourceOptions.layer = layerInfo.featuretypeId;
		sourceOptions.format = layerInfo.wmsFormat;
		options.source = new ol.source.GeoSpaceCDS(sourceOptions);
		ol.layer.Tile.prototype.constructor.apply(this, [options]);

		layerInfo.layer = this;
	}
});

SaigaiTask.Map.Layer.CDSLayer.type = SaigaiTask.Map.Layer.Type.CDS;
