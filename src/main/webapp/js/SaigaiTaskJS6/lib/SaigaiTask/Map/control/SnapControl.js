/**
 * スナップレイヤを制御するクラスです.
 * @requires SaigaiTask/Map/control.js
 */
SaigaiTask.Map.control.SnapControl = new SaigaiTask.Class(ol.control.Control, {

	/**
	 * @type {SaigaiTask.Map}
	 */
	stmap: null,

	/**
	 * @type {Array<ol.interaction.Snap>}
	 */
	snaps: null,

	wfsLayers: null,

	initialize: function(stmap) {

		this._super({element:document.createElement("div")});

		var me = this;
		me.stmap = stmap;

		// eコミ情報がなければ初期化終了する
		if(stmap.ecommaps.length==0) return;
		var ecommap = stmap.ecommaps[0];
		var contentsLayerInfos = ecommap.contentsLayerInfos;
		var wfsLayers = [];
		var wfsLayer = null;

		// スナップ用スタイル
		// 塗りつぶしなしで線の色もなし
		var style = new ol.style.Style({
			fill: new ol.style.Fill({color: "rgba(255, 255, 255, 0)"}),
			stroke: new ol.style.Stroke({color: "rgba(255, 255, 255, 0)"})
		});

		// スナップ対象レイヤがあればWFSレイヤとして追加する.
		for(var idx in contentsLayerInfos) {
			var layerInfo = contentsLayerInfos[idx];
			var mapInfo = ecommap.mapInfo;
			var isSnappableLayer = layerInfo.snappable;
			if(isSnappableLayer) {
				// WFSレイヤを作成
				wfsLayer = stmap.addContentsWFSLayer(mapInfo.communityId, mapInfo.mapId, layerInfo.layerId, {
					style: style
				});
				wfsLayers.push(wfsLayer);
			}
		}
		me.wfsLayers = wfsLayers;

		// configure the snapping agent
		var snaps = me.snaps = [];
		for(var wfsLayersIdx in wfsLayers) {
			// スナップ対象レイヤに追加
			wfsLayer = wfsLayers[wfsLayersIdx];
			snaps.push(new ol.interaction.Snap({source:wfsLayer.getSource()}));
		}
	},

	/**
	 */

	/**
	 * ol.interaction.Snap は他の描画インタラクションより後に追加する必要があるため、
	 * 他の描画インタラクションを追加した後に、このメソッドでSnapを追加し直す。
	 */
	setActive: function(activation) {
		var me = this;
		var stmap = me.stmap;
		var olmap = stmap.map;

		// @see https://openlayers.org/en/latest/examples/snap.html
		// The snap interaction must be added after the Modify and Draw interactions
		// in order for its map browser event handlers to be fired first. Its handlers
		// are responsible of doing the snapping.

		// ol.interaction.Snap は他のより後にaddInteractionしないといけないようなので、
		// 有効化する際に、一旦removeInteractionして再度追加する。

		for(var idx in me.snaps) {
			var snap = me.snaps[idx];
			olmap.removeInteraction(snap);
			if(activation) {
				olmap.addInteraction(snap);
			}
		}
	},

	/**
	 * 終了処理
	 */
	destroy: function() {
		var me = this;
		var stmap = me.stmap;
		var olmap = stmap.map;
		me.setActive(false);
		// スナップWFSレイヤをすべて取り除く
		var wfsLayers = me.wfsLayers;
		for(var idx in wfsLayers) {
			var wfsLayer = wfsLayers[idx];
			olmap.removeLayer(wfsLayer);
			wfsLayer.dispose();
		}
	}
});
