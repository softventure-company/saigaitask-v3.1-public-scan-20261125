/**
 * XYZ Layer
 * @requires SaigaiTask/Map/Layer.js
 * @requires SaigaiTask/Map/Layer/Type.js
 */
SaigaiTask.Map.Layer.XYZLayer = new SaigaiTask.Class(ol.layer.Tile, {
	layerInfo: null,
	initialize: function(layerInfo) {
		this.layerInfo = layerInfo;


		this._super({
			visible: layerInfo.visibility,
			source: new ol.source.XYZ({
				url: layerInfo.wmsURL.replace(/\${/g, "{"),
				attributions: layerInfo.getAttribution(),
				/* layerInfo.maxZoomLevelが0以上の値だった場合に指定する。*/
				maxZoom: !!layerInfo.maxZoomLevel ? layerInfo.maxZoomLevel : undefined
			}),
			opacity: layerInfo.opacity
		});

		layerInfo.layer = this;
	}
});

SaigaiTask.Map.Layer.XYZLayer.type = [SaigaiTask.Map.Layer.Type.BASE_XYZ, SaigaiTask.Map.Layer.Type.OVERLAY_XYZ, SaigaiTask.Map.Layer.Type.EXTERNAL_MAP_XYZ]
