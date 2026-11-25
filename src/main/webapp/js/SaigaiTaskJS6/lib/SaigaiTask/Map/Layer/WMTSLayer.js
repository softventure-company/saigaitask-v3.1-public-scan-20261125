/**
 * WMSレイヤ
 * @requires SaigaiTask/Map/Layer.js
 * @requires SaigaiTask/Map/Layer/Type.js
 */
SaigaiTask.Map.Layer.WMTSLayer = new SaigaiTask.Class(ol.layer.Tile, {

	/**
	 * レイヤ情報
	 * @type {SaigaiTask.Map.Layer.LayerInfo}
	 */
	layerInfo: null,

	params: null,

	/**
	 *
	 * @param {SaigaiTask.Map.Layer.LayerInfo} layerInfo レイヤ情報
	 */
	initialize: function(layerInfo) {

		// 引数を処理
		var me = this;
		me.layerInfo = layerInfo;

		var options = {
			visible: false, //Capsロードがあるためここでは必ず非表示
			alpha: true,
			opacity: layerInfo.opacity,
			isBaseLayer: SaigaiTask.Map.Layer.Type.isBaseLayerType(layerInfo.type),
			transitionEffect: layerInfo.transitionEffect
		};
		//ダミーを追加
		ol.layer.Tile.prototype.constructor.apply(this, [options]);
		var layer = this;

		//非同期でレイヤ設定
		fetch(layerInfo.wmsCapabilitiesURL)
		.then(function (response) { return response.text(); })
		.then(function (text) {
			var result = new ol.format.WMTSCapabilities().read(text);
			sourceOptions = ol.source.WMTS.optionsFromCapabilities(result, {
				layer: layerInfo.featuretypeId
			});
			if (!sourceOptions) {
				console.error("WMTS capabilities not found : "+options.id);
				return;
			}
			sourceOptions.attributions = layerInfo.attribution;
			//layerOptions.source = new ol.source.WMTS(sourceOptions);
			layer.setSource(new ol.source.WMTS(sourceOptions));
			layer.setVisible(layerInfo.visibility); // 初期表示はここで設定する
		});		
		layerInfo.layer = this;
	},

	CLASS_NAME: "SaigaiTask.Map.Layer.WMTSLayer"
});

SaigaiTask.Map.Layer.WMTSLayer.type = [SaigaiTask.Map.Layer.Type.BASE_WMTS, SaigaiTask.Map.Layer.Type.OVERLAY_WMTS];
