/**
 * WEBTIS Layer (電子国土)
 * 標準的なXYZ座標系の地理院タイルと呼ばれる仕様ができた.
 * @ requires ol.layer.Tile
 * @requires SaigaiTask/Map/Layer.js
 * @requires SaigaiTask/Map/Layer/Type.js
 */
SaigaiTask.Map.Layer.WebtisLayer = new SaigaiTask.Class(ol.layer.Tile, {
	layerInfo:null,
	initialize: function(layerInfo) {
		layerInfo.layer = this;
		this.layerInfo = layerInfo;
		this._super({source: new ol.source.GSI({type:layerInfo.featuretypeId})});
	}
});

SaigaiTask.Map.Layer.WebtisLayer.type = SaigaiTask.Map.Layer.Type.WEBTIS;
