/**
 * PC 版の DrawToolbar クラスを継承
 * @requires SaigaiTask/Class.js
 * @requires SaigaiTask/Map/view/DrawToolbar.js
 * @requires SaigaiTask/sp/Map.js
 */
SaigaiTask.sp.Map.view.SpDrawToolbar = new SaigaiTask.Class(SaigaiTask.Map.view.DrawToolbar, {

	initialize: function(map, toolbarOptions) {
		var me = this;
		me.map = map;
		me.drawLayer = new SaigaiTask.sp.Map.Layer.SpDrawLayer(map);
		me.tbarItems = me.initDrawToolbarItems(toolbarOptions);
		if(me.options.init) {
			me.tbar = me.getSimpleToolbar();
		}

		me.loadFeatureGeometry();
	},

	/**
	 * ツールバーの描画
	 */
	getSimpleToolbar: function() {
		var me = this;
		if(me.tbar==null) {
			me.tb = Ext.create("Ext.toolbar.Toolbar", {
				items: me.tbarItems,
				renderTo: me.options.renderTo,
				// ツールバーは非表示
				style: { display: 'none' }
			});
		}
		return me.tb;
	},

	/**
	 * 描画用ツールバーを表示します.
	 * @param {Object} toolbarOptions
	 * @return {Ext.toolbar.Toolbar} ツールバー
	 */
	initDrawToolbarItems: function(toolbarOptions) {
		var me = this;
		var map = me.map;
		var olmap = map.map;
		// オプションの読み込み
		var options = {};
		Ext.applyIf(options, toolbarOptions);

		// 未定義オプションはデフォルトを設定する
		var defaultOptions = {
			init: true,
			renderTo: document.body,
			label: null,
			drawPoint: true,
			drawLine: false,
			drawPolygon: false,
			drawCircle: false,
			strokeColor: false,
			modifyFeature: false,
			dragFeature: true,
			removeFeature: true,
			maxDrawNum: 1
		};
		Ext.applyIf(options, defaultOptions);
		me.options = options;

		var geomType = options.geomType;

		// ツールバーのアイテム配列
		var buttons = me.buttons = {
			drawPointButton: null,
			drawLineButton: null,
			drawPolygonButton: null,
			modifyFeatureButton: null,
			dragFeatureButton: null
		};
		var items = [];

		var maxDrawNum = options.maxDrawNum;

		/**
		 * @param drawFeatureOptions
		 */
		var drawFeature = function(drawFeatureOptions) {

			var options = {};
			Ext.applyIf(options, drawFeatureOptions);

			var defaultOptions = {
				button: null,
				map: null,
				drawKey: "point",
				maxDrawNum: 1
			};
			Ext.applyIf(options, defaultOptions);

			var button = options.button;
			var map = options.map;
			var drawKey = options.drawKey;
			var maxDrawNum = options.maxDrawNum;

			// 描画コントローラを取得
			var drawLayer = me.drawLayer;
			var drawControl = drawLayer.getDrawControl(drawKey);
			var layer = drawLayer.layer;
			var currentDrawNum = layer.getSource().getFeatures().length;

			if(currentDrawNum<maxDrawNum) {
				var onFeatureAdded = null;
				onFeatureAdded = function(){
					// 指定数描画したら
					if(maxDrawNum<=layer.getSource().getFeatures().length) {
						drawLayer.deactivateDrawControl(drawKey);
						me.drawLayer.layer.getSource().un("addfeature", onFeatureAdded);
						map.toFront(layer);
						map.setNavigationControlActivation(true);
						map.dispatchEvent(map.EventType.afterdraw, {
							drawKey: drawKey
						});
						// ボタン押下状態にしない
						if(button!=null) {
							button.toggle(false);
						}
					}
				};
				me.drawLayer.layer_source_on("addfeature", onFeatureAdded);

				// 描画を有効にする
				drawLayer.activateDrawControl(drawKey);
				map.toFront(layer);
			}
		};

		// ラベル追加
		if(options.label) {
			items.push(options.label);
		}

		// ポイント描画ボタン
		if(options.drawPoint) {
			// UI作成
			var drawPointButton = buttons.drawPointButton =
			Ext.create("Ext.button.Button", {
				id: 'sp-button-point',
				text: lang.__("Point"),
				iconCls: "draw-point-icon",
				tooltip: lang.__("Draw a point."),
				toggleGroup: "draw-button",
				enableToggle: true,
				drawToolbarType: "drawPoint"
			});
			items.push(drawPointButton);

			// 点描画イベント
			drawPointButton.on("click", function(button, e, eOpts){
				var drawKey = "point";

				// 描画コントローラを取得
				var drawLayer = me.drawLayer;
				drawLayer.deactivateCurrentDrawControl();
				var drawControl = drawLayer.getDrawControl(drawKey);
				var layer = drawLayer.layer;
				var currentDrawNum = layer.getSource().getFeatures().length;
				// 描画最大数を超えた場合は有効をキャンセルする
				if(maxDrawNum<=currentDrawNum) {
					button.toggle(false);
					alert(lang.__("This feature can register {0} {1} or less.", drawPointButton.text, maxDrawNum));
				}
				else if(button.pressed) {
					// 有効処理
					drawFeature({
						button: button,
						map: map,
						drawKey: drawKey,
						drawNum: 1,
						maxDrawNum: maxDrawNum
					});
				}
				else {
					map.setNavigationControlActivation(true);
				}
			});

			// コントローラの有効/無効にボタンを連動させる
			me.bindButtonControlActivation(drawPointButton, "point");
		}

		items.push("-");

		// フィーチャ移動
		if(options.dragFeature) {
			var drawLayer = me.drawLayer;
			// UI作成
			var dragFeatureButton = buttons.dragFeatureButton =
			Ext.create("Ext.button.Button", {
				id: 'sp-button-move',
				text: lang.__("Move"),
				iconCls: "drag-feature-icon",
				tooltip: lang.__("Move point, line, surface."),
				toggleGroup: "draw-button",
				pressed: drawLayer.getDragFeatureControlActivation(),
				enableToggle: true,
				drawToolbarType: "dragFeature"
			});
			items.push(dragFeatureButton);

			// フィーチャ移動イベント
			dragFeatureButton.on("click", function(button, e, eOpts){
				drawLayer.deactivateCurrentDrawControl();
				// 描画コントローラを取得
				var layer = drawLayer.layer;
				var currentDrawNum = layer.getSource().getFeatures().length;
				if(button.pressed&&0<currentDrawNum) {
					drawLayer.setDragFeatureControlActivation(true);
					map.toFront(layer);
				}
				else {
					drawLayer.setDragFeatureControlActivation(false);
					map.setNavigationControlActivation(true);
				}
			});
			// コントローラの有効/無効にボタンを連動させる
			me.bindButtonControlActivation(dragFeatureButton, "dragFeature");
		}

		return items;
	},

	/**
	 * features を指定したジオメトリに擬似的に変換する。
	 */
	convertPseudoGeometry: function(geomType, geometry, proj) {
		var me = this;
		var drawLayer = me.drawLayer;
		var layer = drawLayer.layer;
		// MULTI を外して、擬似ジオメトリタイプを取得
		var pseudoGeomType = (-1<geomType.indexOf("MULTI") ? geomType.substring(geomType.indexOf("MULTI")+5) : geomType);

		// 擬似ジオメトリに変換する
		switch(pseudoGeomType) {
		case "LINESTRING" :
			// 10m の水平線に変換する
			var meterProj = ol.proj.get("EPSG:900913");
			if(geometry.getType()=="Point") {
				var p = geometry.clone();
				// メートル座標系に変換する
				p.transform(map.map.getView().getProjection(), meterProj);
				var center = p.getCoordinates();
				// 緯度による縮尺の違いに対応
				var resolution = ol.proj.getPointResolution(meterProj, 1.0, center, ol.proj.Units.METERS);
				// LINESTRING 生成
				var linestring = new ol.geom.LineString([
					[center[0] - 5.0 / resolution, center[1]],
					[center[0] + 5.0 / resolution, center[1]]
				]);
				return linestring;
			}
			break;
		}

		// LINESTRING 以外はスーパークラスの同メソッドを呼出す
		return SaigaiTask.Map.view.DrawToolbar.prototype.convertPseudoGeometry.call(this, geomType, geometry, proj);
	}

});
