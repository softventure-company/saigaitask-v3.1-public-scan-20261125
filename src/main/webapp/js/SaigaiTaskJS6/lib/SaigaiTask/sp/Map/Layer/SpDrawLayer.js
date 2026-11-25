/**
 * PC 版の DrawLayer クラスを継承
 * @requires SaigaiTask/Class.js
 * @requires SaigaiTask/Map/Layer/DrawLayer.js
 * @requires SaigaiTask/sp/Map.js
 */
SaigaiTask.sp.Map.Layer.SpDrawLayer = new SaigaiTask.Class(SaigaiTask.Map.Layer.DrawLayer, {

	/**
	 *
	 */
	initialize: function(stmap) {
		var me = this;
		me.stmap = stmap;

		// スナップレイヤを初期化
		me.snapControl = new SaigaiTask.Map.control.SnapControl(stmap);

		// 描画レイヤを初期化
		me.initDraw();
		me.userStyle = {};

		// 点を描画して位置を選ぶ
		me.singlePointMoveClickHandler = stmap.addSingleClickHandler(function(evt) {
			var lonlat = evt.coordinate;
			var ret = me.moveSinglePoint(lonlat);
			var feature = ret.feature;
			$("."+feature.fid).change();
			return ret;
		});
		me.singlePointMoveClickHandler.setActive(false);
	},

	initDraw: function(){
		var me = this;
		var stmap = me.stmap;
		// 描画レイヤを作成
		var layer = me.layer = new ol.layer.Vector({source: new ol.source.Vector()});
		me.layer_source_on({
			"addfeature": function(evt){
				var feature = evt.feature;
				// 追加したフィーチャを取得する
				var f = feature;
				// フィーチャIDを設定する
				f.fid = me.createFeatureID(me.activeDrawKey);
				// 追加したフィーチャにスタイル設定がなければデフォルトスタイルを保存する
				// if(!f.getStyle()) {
				// 	me.historyControl.ignoreSave = true; f.setStyle(me.layer.getStyle().clone()); me.historyControl.ignoreSave = false;
				// }
				// フィーチャを保存する
				if(!me.drawFeatures[me.activeDrawKey]){
					me.drawFeatures[me.activeDrawKey] = new Array();
				}
				me.drawFeatures[me.activeDrawKey].push(f);
				me.writeFeatureGeometoryValue(feature);
			},
			"removefeature": function(evt){
				var feature = evt.feature;
				$("."+feature.fid).val("");
			},
			"changefeature": function(evt){
				var feature = evt.feature;
				me.writeFeatureGeometoryValue(feature);
			}

		});
		stmap.addLayer(layer);

		// 描画コントローラを作成
		var dragFeatureStatus = null;
		var drawControls = {
			point: new ol.interaction.Draw({source:layer.getSource(), type:"Point", stopClick:true}),
			dragFeature: new ol.sp.interaction.Transform({
				layers: [layer],
				translateFeature: true,
				scale: 2.0,
				addCondition: function(e) {
					return e.originalEvent.shiftKey;
				} /* ol-ext */
			}),
		}

		// 描画コントローラを追加
		me.controls = drawControls;
		for(var key in drawControls){
			var control = drawControls[key];
		}

		// 描画フィーチャを保存するオブジェクトを生成
		me.drawFeatures = new Object();
		for(var key in drawControls){
			me.drawFeatures[key] = new Array();
		}
	},

	/**
	 * 終了処理
	 */
	/*
	destroy: function() {
		var me = this;
		var stmap = me.stmap;
		var olmap = stmap.map;
		var drawLayer = me;
		drawLayer.deactivateCurrentDrawControl();
		drawLayer.setDragFeatureControlActivation(false);
		// SelectFeature を無効、取り除く
		me.stmap.map.removeInteraction(drawLayer.controls.selectFeature);
		olmap.removeControl(drawLayer.controls.selectFeature);
		drawLayer.layer.setVisible(false);
		drawLayer.layer.getSource().refresh();  //ol6 ol5(clear)
		drawLayer.singlePointMoveClickHandler.setActive(false);
		olmap.removeLayer(drawLayer.layer);
		drawLayer.layer.dispose();
		// スナップ終了処理
		me.snapControl.destroy();
	}
	*/

});
