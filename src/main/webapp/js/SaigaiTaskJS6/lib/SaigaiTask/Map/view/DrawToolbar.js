/**
 *
 * @requires SaigaiTask/Map/view.js
 */
SaigaiTask.Map.view.DrawToolbar = function() {
	this.initialize.apply(this, arguments);
};
SaigaiTask.Map.view.DrawToolbar.prototype = {

	/**
	 * @type {SaigaiTask.Map}
	 */
	map: null,
	tbar: null,
	tbarItems: null,

	/**
	 * @type {SaigaiTask.Map.Layer.DrawLayer}
	 */
	drawLayer: null,

	options: null,

	initialize: function(map, toolbarOptions) {
		var me = this;
		me.map = map;
		me.drawLayer = new SaigaiTask.Map.Layer.DrawLayer(map);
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
				renderTo: me.options.renderTo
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
			drawPoint: false,
			drawLine: false,
			drawPolygon: false,
			drawCircle: false,
			strokeColor: false,
			modifyFeature: true,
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

		// ポリゴン描画ボタン
		if(options.drawPolygon) {
			// UI作成
			var drawPolygonButton = buttons.drawPolygonButton =
			Ext.create("Ext.button.Button", {
				text: lang.__("Surface"),
				iconCls: "draw-polygon-icon",
				tooltip: lang.__("Draw surface."),
				toggleGroup: "draw-button",
				enableToggle: true,
				drawToolbarType: "drawPolygon"
			});
			items.push(drawPolygonButton);

			// ポリゴン描画イベント
			drawPolygonButton.on("click", function(button, e, eOpts){
				var drawKey = "polygon";

				// 描画コントローラを取得
				var drawLayer = me.drawLayer;
				drawLayer.deactivateCurrentDrawControl();
				var drawControl = drawLayer.getDrawControl(drawKey);
				var layer = drawLayer.layer;
				var currentDrawNum = layer.getSource().getFeatures().length;
				// 描画最大数を超えた場合は有効をキャンセルする
				if(maxDrawNum<=currentDrawNum) {
					button.toggle(false);
					alert(lang.__("This feature can register {0} {1} or less.", drawPolygonButton.text, maxDrawNum));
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

				// コントローラの有効/無効にボタンを連動させる
				me.bindButtonControlActivation(drawPolygonButton, "polygon");
			});
		}

		// 円描画ボタン
		if(options.drawCircle) {
			// UI作成
			var drawCircleButton = buttons.drawCircleButton =
			Ext.create("Ext.button.Button", {
				text: lang.__("Circle"),
				iconCls: "draw-circle-icon",
				tooltip: lang.__("Draw a circle."),
				toggleGroup: "draw-button",
				enableToggle: true,
				drawToolbarType: "drawCircle"
			});
			items.push(drawCircleButton);

			// ポリゴン描画イベント
			drawCircleButton.on("click", function(button, e, eOpts){
				var drawKey = "circle";

				// 描画コントローラを取得
				var drawLayer = me.drawLayer;
				drawLayer.deactivateCurrentDrawControl();
				var drawControl = drawLayer.getDrawControl(drawKey);
				var layer = drawLayer.layer;
				var currentDrawNum = layer.getSource().getFeatures().length;
				// 描画最大数を超えた場合は有効をキャンセルする
				if(maxDrawNum<=currentDrawNum) {
					button.toggle(false);
					alert(lang.__("This feature can register {0} {1} or less.", drawCircleButton.text, maxDrawNum));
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

				// コントローラの有効/無効にボタンを連動させる
				me.bindButtonControlActivation(drawCircleButton, "circle");
			});
		}

		// ライン描画ボタン
		if(options.drawLine) {
			// UI作成
			var drawLineButton = buttons.drawLineButton =
			Ext.create("Ext.button.Button", {
				text: lang.__("Line"),
				iconCls: "draw-line-icon",
				tooltip: lang.__("Draw line."),
				toggleGroup: "draw-button",
				enableToggle: true,
				drawToolbarType: "drawLine"
			});
			items.push(drawLineButton);

			// ライン描画イベント
			drawLineButton.on("click", function(button, e, eOpts){
				var drawKey = "line";
				// 描画コントローラを取得
				var drawLayer = me.drawLayer;
				drawLayer.deactivateCurrentDrawControl();
				var drawControl = drawLayer.getDrawControl(drawKey);
				var layer = drawLayer.layer;
				var currentDrawNum = layer.getSource().getFeatures().length;
				// 描画最大数を超えた場合は有効をキャンセルする
				if(maxDrawNum<=currentDrawNum) {
					// ボタン押下状態にしない
					button.toggle(false);
					alert(lang.__("This feature can register {0} {1} or less.", drawLineButton.text, maxDrawNum));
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
			me.bindButtonControlActivation(drawLineButton, "line");
		}

		// 手書きライン描画ボタン
		if(options.drawFreeLine) {
			// UI作成
			var drawFreeLineButton = buttons.drawFreeLineButton =
			Ext.create("Ext.button.Button", {
				text: lang.__("Line by hand"),
				iconCls: "draw-freeline-icon",
				tooltip: lang.__("Draw line by hand"),
				toggleGroup: "draw-button",
				enableToggle: true,
				drawToolbarType: "drawFreeLine"
			});
			items.push(drawFreeLineButton);

			// ライン描画イベント
			drawFreeLineButton.on("click", function(button, e, eOpts){
				var drawKey = "freeline";
				// 描画コントローラを取得
				var drawLayer = me.drawLayer;
				drawLayer.deactivateCurrentDrawControl();
				var drawControl = drawLayer.getDrawControl(drawKey);
				var layer = drawLayer.layer;
				var currentDrawNum = layer.getSource().getFeatures().length;
				// 描画最大数を超えた場合は有効をキャンセルする
				if(maxDrawNum<=currentDrawNum) {
					// ボタン押下状態にしない
					button.toggle(false);
					alert(lang.__("This feature can register {0} {1} or less.", drawFreeLineButton.text, maxDrawNum));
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
			me.bindButtonControlActivation(drawFreeLineButton, "freeline");
		}

		// テキスト描画ボタン ※メモ機能専用、登録情報では利用不可
		if(options.drawText) {
			// UI作成
			var drawTextButton = buttons.drawTextButton =
			Ext.create("Ext.button.Button", {
				text: lang.__("Text<!--1-->"),
				iconCls: "draw-text-icon",
				tooltip: lang.__("Draw text"),
				toggleGroup: "draw-button",
				enableToggle: true,
				drawToolbarType: "drawText"
			});
			items.push(drawTextButton);

			// テキスト描画イベント
			drawTextButton.on("click", function(button, e, eOpts){
				var drawKey = "text";
				// 描画コントローラを取得
				var drawLayer = me.drawLayer;
				drawLayer.deactivateCurrentDrawControl();
				var drawControl = drawLayer.getDrawControl(drawKey);
				var layer = drawLayer.layer;
				var currentDrawNum = layer.getSource().getFeatures().length;
				if(button.pressed) {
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
			me.bindButtonControlActivation(drawTextButton, "text");
		}

		items.push("-");

		//
		// スタイルの変更ボタン
		//

		// 線の色
		if(options.strokeColor) {
			var colorMenu = Ext.create("Ext.menu.ColorPicker", {
				handler: function(cm, color) {
					//Ext.Msg.alert('Color Selected', '<span style="color:#' + color + ';">You choose '+color+'.</span>');
					// フィーチャ用の線の色を変更
					me.drawLayer.defaultStyle.getStroke().setColor("#"+color);
					me.drawLayer.userStyle.strokeColor = "#"+color;
					me.drawLayer.applyUserStyle(me.drawLayer.layer.getStyle());
					// 描画時のスタイルを変更
					//drawLayer.layer.styleMap.styles['temporary'].defaultStyle.strokeColor = "#"+color;
					// ボタンの色も変更
					buttonEl = buttons.strokeColorButton.getEl();
					buttonIconEl = buttonEl.select(".x-btn-icon");
					buttonIconEl.setStyle("background-color", "#"+color);

					// 選択した地物があれば、線の色を変更する
					//<span class="ja">選択済みのFeatureの色を設定</span><span class="en">Set color for the Features which are already selected</span>
					me.drawLayer.setSelectedFeatureStyle(function(f) {
						me.drawLayer.applyFeatureStyle(f, {strokeColor: "#"+color});
					});
				}
			});

			var menu = Ext.create("Ext.menu.Menu", {
				style: {
					//overflow: 'visible'
				},
				items: [{
					menu: colorMenu
				}]
			});

			var strokeColorButton = buttons.strokeColorButton =
			Ext.create("Ext.button.Button", {
				text: lang.__("Line color"),
				iconCls: "draw-freeline-icon",
				tooltip: lang.__("Change line color."),
				menu: colorMenu,
				drawToolbarType: "strokeColor"
			});
			items.push(strokeColorButton);
		}

		// 線の太さ
		if(!!options.strokeWidth) {
			var defaultStrokeWidth = me.drawLayer.layer.getStyle().getStroke().getWidth();
			var data = [];
			var strokeWidthMenuItems = [];
			for(var strokeWidth=0; strokeWidth<=10; strokeWidth++) {
				data.push({
					display: strokeWidth+"px",
					value: strokeWidth
				});
				var getStrokeWidthIconUrl = function(strokeWidth) {
					return map.icon.baseURL+"/icons/stroke_width/line_width_"+strokeWidth+".png";
				}
				var iconUrl = getStrokeWidthIconUrl(strokeWidth);
				var handler = (function(strokeWidth) {
					return function(item, e) {
						// メニューの選択状態を変更する
						var menuItem = $(item.getEl().dom);
						menuItem.siblings().removeClass("selected-menu");
						menuItem.addClass("selected-menu");

						// 線の太さを変更
						me.drawLayer.defaultStyle.getStroke().setWidth(strokeWidth);
						me.drawLayer.userStyle.strokeWidth = strokeWidth;
						me.drawLayer.applyUserStyle(me.drawLayer.layer.getStyle());
						// 描画時のスタイルを変更
						//drawLayer.layer.styleMap.styles['temporary'].defaultStyle.strokeWidth = strokeWidth;
						var iconUrl = getStrokeWidthIconUrl(strokeWidth);
						// ボタンのアイコンも変更
						buttonEl = buttons.strokeWidthButton.getEl();
						buttonIconEl = buttonEl.select(".x-btn-icon");
						buttonIconEl.setStyle("background-image", "url('"+iconUrl+"')");

						// 選択した地物があれば、線の太さを変更する
						me.drawLayer.setSelectedFeatureStyle(function(f) {
							me.drawLayer.applyFeatureStyle(f, {strokeWidth: strokeWidth});
						});
					}
				})(strokeWidth);
				strokeWidthMenuItems.push({
					text: strokeWidth+"px",
					icon: iconUrl,
					handler: handler,
					cls: strokeWidth==defaultStrokeWidth ? "selected-menu" : ""
				});
			}
			var icon = getStrokeWidthIconUrl(defaultStrokeWidth);
			var strokeWidthButton = buttons.strokeWidthButton =
			Ext.create("Ext.button.Button", {
				text: lang.__("Thickness of the line"),
				icon: icon,
				tooltip: lang.__("Change thickness of the line."),
				menu: strokeWidthMenuItems,
				drawToolbarType: "strokeWidth"
			});
			items.push(strokeWidthButton);
		}

		// 塗りつぶしの色
		if(options.fillColor) {
			var colorMenu = Ext.create("Ext.menu.ColorPicker", {
				handler: function(cm, color) {
					//Ext.Msg.alert('Color Selected', '<span style="color:#' + color + ';">You choose '+color+'.</span>');
					// フィーチャ用の塗りつぶしの色を変更
					me.drawLayer.userStyle.fillColor = "#"+color;
					// 描画時のスタイルを変更
					//drawLayer.layer.styleMap.styles['temporary'].defaultStyle.fillColor = "#"+color;
					// ボタンの色も変更
					buttonEl = buttons.fillColorButton.getEl();
					buttonIconEl = buttonEl.select(".x-btn-icon");
					buttonIconEl.setStyle("background-color", "#"+color);

					// 選択した地物があれば、塗りつぶしの色を変更する
					me.drawLayer.setSelectedFeatureStyle(function(f) {
						me.drawLayer.setFillColor("#"+color);
					});
				}
			});

			// 透明度スライダーHBoxコンテナ
			var fieldContainer = Ext.create('Ext.form.FieldContainer', {
		        hideLabel: true,
				layout: {
					type: "hbox",
					align: "stretch"
				},
				defaults: {
					flex: 1
				},
				items: [{
			        xtype: 'displayfield',
			        style: {
			            "text-align": 'left',
			        },
			        value: lang.__("0%(nontransparent)")
/*			    }, {
			        xtype: 'displayfield',
			        style: {
			            "text-align": 'center',
			        },
			        value: lang.__("Transparency")*/
			    }, {
			        xtype: 'displayfield',
			        style: {
			            "text-align": 'right',
			        },
			        value: '100%'
			    }]
			});
			colorMenu.add(fieldContainer);

			// 透明度スライダー
			var opacitySlider = Ext.create('Ext.slider.Single', {
		        hideLabel: true,
		        increment: 10,
		        minValue: 0,
		        maxValue: 100,
		        value: me.drawLayer.layer.getStyle().getFill().getColor()[3]*100, // @see DrawLayerSelectDrag.js modifyStyleMap.fillOpacity
		        tipText: function(sliderThumb) {
		        	if(sliderThumb.value==0) return lang.__("Transparency")+lang.__("0%(nontransparent)");
		        	return lang.__("Transparency")+sliderThumb.value+"%";
		        },
		        listeners: {
		        	changecomplete: function(slider, newValue, thumb, eOpts) {
		        		var opacity = Math.abs(100 - thumb.value)/100;
						// フィーチャ用の塗りつぶしの透明度を変更
						me.drawLayer.userStyle.fillOpacity = opacity;
						// 描画時のスタイルを変更
						//drawLayer.layer.styleMap.styles['temporary'].defaultStyle.fillOpacity = opacity;
						/*
						// ボタンの色も変更
						buttonEl = buttons.fillColorButton.getEl();
						buttonIconEl = buttonEl.select(".x-btn-icon");
						buttonIconEl.setStyle("opacity", opacity);
						*/

						// 選択した地物があれば、塗りつぶしの透明度を変更する
						me.drawLayer.setSelectedFeatureStyle(function(f) {
							me.drawLayer.setFillOpacity(opacity);
						});
		        	}
		        }
		    });
			colorMenu.add(opacitySlider);

			var menu = Ext.create("Ext.menu.Menu", {
				style: {
					//overflow: 'visible'
				},
				items: [{
					menu: colorMenu
				}]
			});

			var fillColorButton = buttons.fillColorButton =
			Ext.create("Ext.button.Button", {
				text: lang.__("Fill color"),
				iconCls: "paintcan-icon",
				tooltip: lang.__("Change fill color."),
				menu: colorMenu,
				drawToolbarType: "fillColor"
			});
			items.push(fillColorButton);
		}

		// 文字の色
		if(options.fontColor) {
			var colorMenu = Ext.create("Ext.menu.ColorPicker", {
				handler: function(cm, color) {
					//Ext.Msg.alert('Color Selected', '<span style="color:#' + color + ';">You choose '+color+'.</span>');
					// フィーチャ用の文字の色を変更
					me.drawLayer.userStyle.fontColor = "#"+color;
					// 描画時のスタイルを変更
					//drawLayer.layer.styleMap.styles['temporary'].defaultStyle.fontColor = "#"+color;
					// ボタンの色も変更
					buttonEl = buttons.fontColorButton.getEl();
					buttonIconEl = buttonEl.select(".x-btn-icon");
					buttonIconEl.setStyle("background-color", "#"+color);

					// 選択した地物があれば、文字の色を変更する
					me.drawLayer.setSelectedFeatureStyle(function(f) {
						me.drawLayer.setFontColor("#"+color);
					});
				}
			});

			var menu = Ext.create("Ext.menu.Menu", {
				style: {
					//overflow: 'visible'
				},
				items: [{
					menu: colorMenu
				}]
			});

			var fontColorButton = buttons.fontColorButton =
			Ext.create("Ext.button.Button", {
				text: lang.__("Font color"),
				iconCls: "draw-text-icon",
				tooltip: lang.__("Change font color."),
				menu: colorMenu,
				drawToolbarType: "fontColor"
			});
			items.push(fontColorButton);
		}

		// 文字のサイズ
		if(!!options.fontSize) {
			var defaultFontSize = (function(){div=$("<div>");div.css("font",me.drawLayer.layer.getStyle().getText().getFont());return parseInt(div.css("font-size"))})();
			var data = [];
			var fontSizeMenuItems = [];
			var fontSizes = [10, 12, 14, 18, 22, 28];
			for(var idx in fontSizes) {
				fontSize=fontSizes[idx];
				data.push({
					display: fontSize+"px",
					value: fontSize
				});
				var getFontSizeIconUrl = function(fontSize) {
					var pt = fontSize;
					switch(fontSize) {
					case 10: pt=8; break;
					case 12: pt=10; break;
					case 14: pt=12; break;
					case 18: pt=14; break;
					case 22: pt=18; break;
					case 28: pt=21; break;
					}
					return map.icon.baseURL+"/icons/font_size/font_size_"+pt+"pt.png";
				}
				var iconUrl = getFontSizeIconUrl(fontSize);
				var handler = (function(fontSize) {
					return function(item, e) {
						// メニューの選択状態を変更する
						var menuItem = $(item.getEl().dom);
						menuItem.siblings().removeClass("selected-menu");
						menuItem.addClass("selected-menu");

						// 文字のサイズを変更
						me.drawLayer.userStyle.fontSize = fontSize;
						// 描画時のスタイルを変更
						//drawLayer.layer.styleMap.styles['temporary'].defaultStyle.fontSize = fontSize;
						var iconUrl = getFontSizeIconUrl(fontSize);
						// ボタンのアイコンも変更
						buttonEl = buttons.fontSizeButton.getEl();
						buttonIconEl = buttonEl.select(".x-btn-icon");
						buttonIconEl.setStyle("background-image", "url('"+iconUrl+"')");

						// 選択した地物があれば、文字のサイズを変更する
						me.drawLayer.setSelectedFeatureStyle(function(f) {
							me.drawLayer.setFontSize(fontSize);
						});
					}
				})(fontSize);
				fontSizeMenuItems.push({
					text: fontSize+"px",
					icon: iconUrl,
					handler: handler,
					cls: fontSize==defaultFontSize? "selected-menu" : ""
				});
			}
			var icon = getFontSizeIconUrl(defaultFontSize);
			var fontSizeButton = buttons.fontSizeButton =
			Ext.create("Ext.button.Button", {
				text: lang.__("Font Size"),
				icon: icon,
				tooltip: lang.__("Change size of the font."),
				menu: fontSizeMenuItems,
				drawToolbarType: "fontSize"
			});
			items.push(fontSizeButton);
		}

		items.push("-");

		// フィーチャ編集
		if(options.modifyFeature) {
			// UI作成
			var modifyFeatureButton = buttons.modifyFeatureButton =
			Ext.create("Ext.button.Button", {
				text: lang.__("Edit"),
				iconCls: "modify-feature-icon",
				tooltip: lang.__("Edit vertex of the line and face.")+'<br>'+lang.__("Click with SHIFT holding to delete vertex."),
				toggleGroup: "draw-button",
				enableToggle: true,
				drawToolbarType: "modifyFeature"
			});
			items.push(modifyFeatureButton);

			// フィーチャ編集イベント
			modifyFeatureButton.on("click", function(button, e, eOpts) {
				// 描画コントローラを取得
				var drawLayer = me.drawLayer;
				drawLayer.deactivateCurrentDrawControl();
				var layer = drawLayer.layer;
				var currentDrawNum = layer.getSource().getFeatures().length;
				if(button.pressed&&0<currentDrawNum) {
					drawLayer.setModifyFeatureControlActivation(true);
					map.toFront(layer);
				}
				else {
					button.toggle(false);
					map.setNavigationControlActivation(true);
				}
			});

			// コントローラの有効/無効にボタンを連動させる
			me.bindButtonControlActivation(modifyFeatureButton, "modifyFeature");
		}

		// フィーチャ移動
		if(options.dragFeature) {
			var drawLayer = me.drawLayer;
			// UI作成
			var dragFeatureButton = buttons.dragFeatureButton =
			Ext.create("Ext.button.Button", {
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

		// フィーチャ選択
		if(options.selectDragFeature) {
			var drawLayer = me.drawLayer;
			// UI作成
			var selectDragFeatureButton = buttons.selectDragFeatureButton =
			Ext.create("Ext.button.Button", {
				text: lang.__("Select"),
				iconCls: "cursor-icon",
				tooltip: lang.__("Select feature by clicking.")+"<br/>"
				        +lang.__("*Press Shift key to do multiple selection.")+"<br/>"
				        +lang.__("Move feature by dragging.")+"<br/>"
				        +lang.__("Edit text by double-click."),
				toggleGroup: "draw-button",
				pressed: drawLayer.getSelectDragFeatureControlActivation(),
				enableToggle: true,
				drawToolbarType: "selectDragFeature"
			});
			items.push(selectDragFeatureButton);

			// フィーチャ選択イベント
			selectDragFeatureButton.on("click", function(button, e, eOpts){
				drawLayer.deactivateCurrentDrawControl();
				// 描画コントローラを取得
				var layer = drawLayer.layer;
				var currentDrawNum = layer.getSource().getFeatures().length;
				if(button.pressed&&0<currentDrawNum) {
					drawLayer.setSelectDragFeatureControlActivation(true);
				}
				else {
					drawLayer.setSelectDragFeatureControlActivation(false);
					map.setNavigationControlActivation(true);
				}
			});
			// コントローラの有効/無効にボタンを連動させる
			me.bindButtonControlActivation(selectDragFeatureButton, "selectDragFeature");
		}

		// フィーチャ範囲選択
		if(options.selectRangeFeature) {
			var drawLayer = me.drawLayer;
			// UI作成
			var selectRangeFeatureButton = buttons.selectRangeFeatureButton =
			Ext.create("Ext.button.Button", {
				text: lang.__("Range Select"),
				iconCls: "range-icon",
				tooltip: lang.__("Select feature by box."),
				toggleGroup: "draw-button",
				pressed: drawLayer.getBoxSelectDragFeatureControlActivation(),
				enableToggle: true,
				drawToolbarType: "selectRangeFeature"
			});
			items.push(selectRangeFeatureButton);

			// フィーチャ選択イベント
			selectRangeFeatureButton.on("click", function(button, e, eOpts){
				drawLayer.deactivateCurrentDrawControl();
				// 描画コントローラを取得
				var layer = drawLayer.layer;
				var currentDrawNum = layer.getSource().getFeatures().length;
				if(button.pressed&&0<currentDrawNum) {
					drawLayer.setBoxSelectDragFeatureControlActivation(true);
				}
				else {
					drawLayer.setBoxSelectDragFeatureControlActivation(false);
					map.setNavigationControlActivation(true);
				}
			});
			// コントローラの有効/無効にボタンを連動させる
			me.bindButtonControlActivation(selectRangeFeatureButton, "selectDragFeatureBox");
		}

		// イベント定義
		if(options.removeSelectedFeature) {
			// UI作成
			var removeSelectedFeatureButton = Ext.create("Ext.button.Button", {
				text: lang.__("Delete"),
				iconCls: "removeselected-feature-icon",
				tooltip: lang.__("Delete selected note."),
				drawToolbarType: "removeSelectedFeature"
				//toggleGroup: "draw-button",
				//enableToggle: true
			});
			items.push(removeSelectedFeatureButton);

			// フィーチャ削除イベント
			removeSelectedFeatureButton.on("click", function(button, e, eOpts){

				// フィーチャが複数ある場合は確認する
				if(0<me.drawLayer.controls.SELECT.getFeatures().getArray().length) {
					Ext.MessageBox.confirm("", lang.__("Delete selected note?"),
						function(btn) {
							if(btn=="yes") {
								me.drawLayer.removeSelectedFeature(true);
							}
						}
					);
				}
			});
		}
		if(options.removeFeature) {
			// UI作成
			var removeAllFeatureButton = Ext.create("Ext.button.Button", {
				text: lang.__("Delete all<!--2-->"),
				iconCls: "removeall-feature-icon",
				tooltip: lang.__("Delete all drawn objects."),
				drawToolbarType: "removeFeature"
				//toggleGroup: "draw-button",
				//enableToggle: true
			});
			items.push(removeAllFeatureButton);

			// フィーチャ削除イベント
			removeAllFeatureButton.on("click", function(button, e, eOpts){

				// フィーチャが複数ある場合は確認する
				if(1<me.drawLayer.layer.getSource().getFeatures().length) {
					Ext.MessageBox.confirm(lang.__("Confirmation of all Delete"), lang.__("Are you sure to delete all drawn objects?"),
						function(btn) {
							if(btn=="yes") {
								// 地物をすべて削除
								var drawLayer = me.drawLayer;
								//drawLayer.layer.getSource().refresh(); //ol6 ol5(clear)
								// refreshだと、削除が操作履歴に残らないため１件ずつ削除する
								var features = drawLayer.layer.getSource().getFeatures();
								if (features.length == 0) return true;
								for (var i=0; i<features.length; i++) {
									drawLayer.layer.getSource().removeFeature(features[i]);
								}
								drawLayer.clearFeatureSelection();
								for(var key in drawLayer.drawFeatures) { drawLayer.drawFeatures[key]=[]; }
							}
						}
					);
				}
				else {
					// 地物をすべて削除
					var drawLayer = me.drawLayer;
					//drawLayer.layer.getSource().refresh(); //ol6 ol5(clear)
					// refreshだと、削除が操作履歴に残らないため１件ずつ削除する
					var features = drawLayer.layer.getSource().getFeatures();
					if (features.length == 0) return true;
					for (var i=0; i<features.length; i++) {
						drawLayer.layer.getSource().removeFeature(features[i]);
					}
					drawLayer.clearFeatureSelection();
					for(var key in drawLayer.drawFeatures) { drawLayer.drawFeatures[key]=[]; }
				}
			});
		}

		// 切り出しボタン
		if(options.intersectLayerId!=null) {
			var intersectLayerId = options.intersectLayerId;
			var intersectButton = Ext.create("Ext.button.Button", {
				text: lang.__("Crop"),
				iconCls: "intersection-feature-icon",
				tooltip: lang.__("Crop and shape drawing."),
				drawToolbarType: "intersect"
			});
			items.push(intersectButton);

			intersectButton.on("click", function(button, e, eOpts) {
				var feature = null;
				try{
					// ポリゴンレイヤに円描画の場合などがあるため pseudo:true でポリゴン変換する
					feature = me.getDrawFeature(geomType, {pseudo:true});
				} catch (e) {
					alert(lang.__("Invalid graphic. Please correct that graphics do not cross."));
				}
				if(feature==null) {
					alert(lang.__("No shape drawn."));
				}
				else {
					Ext.MessageBox.confirm(
						lang.__("Confirmation of cropping"),
						lang.__("Cropping by {0}.<br/>Are you sure ?", options.intersectLayerName),
						function(btn) {
							if(btn=="yes") {
								try{
									feature = feature.clone();
									var geometry = feature.getGeometry();
									var wkt = me.map.getWKT(feature);
									feature.getGeometry().transform(olmap.getView().getProjection(), ol.proj.get("EPSG:4326"));
									var wktFormat = new ol.format.WKT();
									console.log("wkt");
									console.log(wkt);
									var result = map.api.intersection(wkt, intersectLayerId);
									console.log("result");
									console.log(result);
									// 結果が返ってきたら描画しなおす
									if(result!=null && typeof result.wkt=="string") {
										var drawLayer = me.drawLayer;
										var layer = drawLayer.layer;
										// 全削除
										layer.getSource().refresh(); //ol6 ol5(clear)

										var features = wktFormat.readFeature(result.wkt);
										if(typeof features=="undefined") {
											alert(lang.__("Shape empty."));
										}
										else {
											var geometry = features.getGeometry();
											var resultGeomType = geometry.getType().toUpperCase();
											if(geomType.indexOf(resultGeomType)==-1) {
												var getGeomName = function(geomType) {
													var type = geomType.toUpperCase();
													var name =
														type.indexOf("POINT")!= -1 ? lang.__("Point"):
														type.indexOf("LINESTRING")!=-1 ? lang.__("Line"):
														type.indexOf("POLYGON")!=-1 ? lang.__("Surface"):
														lang.__("Unknown");
													if(type.indexOf("MULTI")==0) name+=lang.__("(Multiple)");
													return name;
												};
												var message = lang.__("Shape type not the same.");
												message += "\n";
												message += lang.__("Unable to draw {0} in {1}.", getGeomName(resultGeomType), getGeomName(geomType));
												alert(message);
											}
											else {
												drawLayer.drawFeatureByGeometry(geometry);
											}
										}
									}
								} catch (e) {
									Ext.MessageBox.alert(lang.__("Failed to crop"), e);
								}
							}
						}
					);
				}
			});
		}

		items.push("-");

		// 元に戻す
		if(!!options.undo) {
			// UI作成
			var undoButton = buttons.undoButton =
			Ext.create("Ext.button.Button", {
				text: lang.__("Restore"),
				icon: map.icon.getURL("undoIconURL"),
				tooltip: lang.__("Restore drawing."),
				drawToolbarType: "undo"
				//toggleGroup: "draw-button",
				//enableToggle: true
			});
			// undo イベント
			undoButton.on("click", function(button, e, eOpts) {
				me.drawLayer.historyControl.undo();
			});
			items.push(undoButton);
			me.drawLayer.layer.on({
				"historychange": function(args) {
					var historyControl = args.historyControl;
					enable = 0<=historyControl.stackIndex;
					undoButton.setDisabled(!enable);
					console.log("undoButton: "+(enable?"enabled":"disabled")+" stackIndex:"+historyControl.stackIndex);
				}
			});
		}
		// やり直す
		if(!!options.redo) {
			// UI作成
			var redoButton = buttons.redoButton =
			Ext.create("Ext.button.Button", {
				text: lang.__("Redo"),
				icon: map.icon.getURL("redoIconURL"),
				tooltip: lang.__("Redo drawing."),
				drawToolbarType: "redo"
				//toggleGroup: "draw-button",
				//enableToggle: true
			});
			// redo イベント
			redoButton.on("click", function(button, e, eOpts) {
				me.drawLayer.historyControl.redo();
			});
			items.push(redoButton);
			me.drawLayer.layer.on({
				"historychange": function(args) {
					var historyControl = args.historyControl;
					enable = historyControl.stackIndex+1 < historyControl.stack.length;
					redoButton.setDisabled(!enable);
					console.log("undoButton: "+(enable?"enabled":"disabled")+" stackIndex:"+historyControl.stackIndex);
				}
			});
		}

		var splitItem = function(items) {
			var maxRowNum = 6;
			// itemの総数が1行あたりの最大個数をこえているか
			if(maxRowNum<=items.length) {
				// "-" があればそこで分割
				if(-1<items.indexOf("-")) {

				}
			}
		}

		return items;
	},

	/**
	 * 描画したフィーチャを１つのフィーチャとして取得します.
	 * @return {ol.Feature}
	 */
	getDrawFeature: function(geomType, option) {
		var me = this;
		var drawLayer = me.drawLayer;
		var layer = drawLayer.layer;
		var features = layer.getSource().getFeatures();
		if(features.length==0) return null;
		// フィーチャをコピーする
		// コピーせずにオリジナルを変換してしまうと、
		// Invalid Geometryが発生すると、変換が２回はいってしまうため
		copy = [];
		for(var featuresIdx in features) {
			copy.push(features[featuresIdx].clone());
		}
		features = copy;
		// 擬似ジオメトリOKなら変換する
		var proj = me.map.map.getView().getProjection();
		if(option && option.pseudo) {
			for(var featuresIdx in features) {
				var feature = features[featuresIdx];
				var pseudoGeom = me.convertPseudoGeometry(geomType, feature.getGeometry(), proj);
				if(pseudoGeom!=null) feature.setGeometry(pseudoGeom);
			}
		}
		return me.mergeFeatures(features, geomType);
	},

	/**
	 * features を指定したジオメトリに擬似的に変換する。
	 * @params {String} geomType 擬似ジオメトリタイプ
	 *  (MULTI)POLYGON: "POINT"は y座標を上下0.5cmずつずらす
	 * @params {ol.geom.Geometry} geometry 変換対象ジオメトリ
	 * @params {ol.proj.Projection} proj geometryの座標系（オプション指定）
	 */
	convertPseudoGeometry: function(geomType, geometry, proj) {
		var me = this;
		var drawLayer = me.drawLayer;
		var layer = drawLayer.layer;
		// MULTI を外して、擬似ジオメトリタイプを取得
		var pseudoGeomType = (-1<geomType.indexOf("MULTI") ? geomType.substring(geomType.indexOf("MULTI")+5) : geomType);

		// 擬似ジオメトリに変換する
		switch(pseudoGeomType) {
		case "POINT" :
			// todo: pseudo Point
			break;
		case "LINESTRING" :
			// todo: pseudo LineString
			break;
		// 擬似ポリゴン
		case "POLYGON" :
			// ポリゴンレイヤでの擬似ポイントに変換
			var pseudoPointDiffMeter = 0.01; // 擬似ポイントのポリゴンは, 1cm ずらしたポリゴンとする
			var meterProj = ol.proj.get("EPSG:900913");
			if(geometry.getType()=="Point") {
				/*
				// x座標は変えずに、y座標だけ上下に 1cm ずつずらした 擬似ポイントのポリゴンにする
				var northPoint = null;
				var southPoint = null;
				{
					var p = geometry.clone();
					// メートル座標系に変換する
					p.transform(map.map.getView().getProjection(), meterProj);
					// x座標は変えない
					// y座標のみずらす
					var northPoint = p.clone();
					northPoint.setCoordinates($.extend(northPoint.getCoordinates(), {1:p.getCoordinates()[1]+(pseudoPointDiffMeter/2)}))
					var southPoint = p.clone();
					southPoint.setCoordinates($.extend(southPoint.getCoordinates(), {1:p.getCoordinates()[1]-(pseudoPointDiffMeter/2)}))
					// もとの座標系に戻す
					northPoint.transform(meterProj, map.map.getView().getProjection());
					southPoint.transform(meterProj, map.map.getView().getProjection());
				}
				var ring = new ol.geom.LinearRing([southPoint.getCoordinates(), northPoint.getCoordinates(), northPoint.getCoordinates(), southPoint.getCoordinates()]);
				*/

				// 2020/11/13  x座標もy座標もずらす
				/*
				var ringPoints = [];
				{
					var p = geometry.clone();
					// メートル座標系に変換する
					p.transform(map.map.getView().getProjection(), meterProj);
					var w = p.getCoordinates()[0]-(pseudoPointDiffMeter/2);
					var e = p.getCoordinates()[0]+(pseudoPointDiffMeter/2);
					var s = p.getCoordinates()[1]-(pseudoPointDiffMeter/2);
					var n = p.getCoordinates()[1]+(pseudoPointDiffMeter/2);

					var ws = geometry.clone();ws.setCoordinates([w, s]);ws.transform(meterProj, map.map.getView().getProjection());
					var wn = geometry.clone();wn.setCoordinates([w, n]);wn.transform(meterProj, map.map.getView().getProjection());
					var en = geometry.clone();en.setCoordinates([e, n]);en.transform(meterProj, map.map.getView().getProjection());
					var es = geometry.clone();es.setCoordinates([e, s]);es.transform(meterProj, map.map.getView().getProjection());

					ringPoints.push(ws.getCoordinates());
					ringPoints.push(wn.getCoordinates());
					ringPoints.push(en.getCoordinates());
					ringPoints.push(es.getCoordinates());
					ringPoints.push(ws.getCoordinates());
				}
				var ring = new ol.geom.LinearRing(ringPoints);

				var polygon = new ol.geom.Polygon([ring.getCoordinates()]);
				*/

				// 2021/08/31 直径 10m くらいの円に変換する
				var p = geometry.clone();
				// メートル座標系に変換する
				p.transform(map.map.getView().getProjection(), meterProj);
				var RADIUS = 5.02; // 半径（m）、5.00 だと編集の時に 4m になる
				var center = p.getCoordinates();
				var resolution = ol.proj.getPointResolution(meterProj, 1.0, center, ol.proj.Units.METERS);
				var circle = new ol.geom.Circle(center, RADIUS / resolution, 'XY');
				var polygon = ol.geom.Polygon.fromCircle(circle);

				return polygon;
			}
			// ポリゴンレイヤでの擬似ラインに変換
			/*
			else if(geometry.getType()=="LineString") {
				var points = [].concat(geometry.getCoordinates()).concat([].concat(geometry.getCoordinates()).reverse());
				var ring = new ol.geom.LinearRing(points);
				var polygon = new ol.geom.Polygon([ring.getCoordinates()]);
				return polygon;
			}*/
			// ポリゴンレイヤでの擬似ラインに変換（バッファ有りのため編集時はポリゴンとなる）
			else if(geometry.getType()=="LineString") {
				
				var stmap = me.map;
				var olmap = stmap.map;
				var wktFormat = new ol.format.WKT();

				var p = geometry.clone();
				// メルカトルのままbufferをかける
				p.transform(olmap.getView().getProjection(), ol.proj.get("EPSG:4326"));
				var wkt = wktFormat.writeGeometry(p);
				console.log(wkt);
				var result = map.api.wktBuffer(wkt);
				console.log("result");
				console.log(result);
				// 結果が返ってきたら描画しなおす
				if(result!=null && typeof result.wkt=="string") {
					//me.reloadFeature(geomType, result);
					var features = wktFormat.readFeature(result.wkt);
					if(typeof features=="undefined") {
						console.log("図形は空になりました。");
					}
					else {
						//return features.geometry;
						return features.getGeometry().transform(ol.proj.get("EPSG:4326"), olmap.getView().getProjection());
					}
				}
				// bufferの失敗は従来の処理を流しておく
				var points = [].concat(geometry.getCoordinates()).concat([].concat(geometry.getCoordinates()).reverse());
				var ring = new ol.geom.LinearRing(points);
				var polygon = new ol.geom.Polygon([ring.getCoordinates()]);
				return polygon;
			}
			// ポリゴンレイヤでの擬似サークルに変換
			else if(geometry.getType()=="Circle") {
				var polygon = ol.geom.Polygon.fromCircle(geometry);
				return polygon;
				/*
				var stmap = me.map;
				var olmap = stmap.map;
				var mapProj = olmap.getView().getProjection();
				var degProj = ol.proj.get("EPSG:4326");

				var circle = geometry;
				var mapLonlat = circle.getCenter();
				var radius = circle.getRadius();

				//UTM上で円を描画
				var utmProj = ol.proj.get('EPSG:'+me.getUTMEpsg(ol.proj.transform(mapLonlat, mapProj, degProj)));
				var center = ol.proj.transform(mapLonlat, mapProj, utmProj);
				var polygon = ol.geom.Polygon.fromCircle(new ol.geom.Circle(center, radius, 'XY'));
				//地図座標に変換
				return polygon.transform(utmProj, mapProj);
				*/
			}
			// Polygon が擬似ポイントなら元に戻す
			else if(geometry.getType()=="Polygon") {
				// 擬似ポイント
				// xは変えずにyだけずらす。（４点 [south, north, north, south]）
				var isPseudoPoint = function(polygon) {
					if(polygon.getLinearRings().length!=1) return false;
					var line = polygon.getLinearRings()[0];
					var southPoint = line.getCoordinates()[0];
					var northPoint = line.getCoordinates()[1];
					if(line.getCoordinates().length!=4) return false;
					if(JSON.stringify(southPoint)==JSON.stringify(line.getCoordinates()[3])==false) return false; // assert 最初と最後の点が同じ
					if(JSON.stringify(northPoint)==JSON.stringify(line.getCoordinates()[2])==false) return false; // assert 間の点も同じ
					if(southPoint[0]!=northPoint[0]) return false; // assert x座標が同じ
					ol.proj.transform(northPoint, map.map.getView().getProjection(), meterProj);
					ol.proj.transform(southPoint, map.map.getView().getProjection(), meterProj);
					if(pseudoPointDiffMeter*2<(northPoint[1]-southPoint[1])) return false; // assert y座標の距離が 2cm 以下(誤差を考慮して2倍する)
					return true;
				}
				// xもyも1メートルずらして四角にしたもの（５点 [ws, wn, en, es, ws]）
				var isPseudoPoint2 = function(polygon) {
					if(polygon.getLinearRings().length!=1) return false;
					var line = polygon.getLinearRings()[0];
					if(line.getCoordinates().length!=5) return false;
					var ws = line.getCoordinates()[0];
					var wn = line.getCoordinates()[1];
					var en = line.getCoordinates()[2];
					var es = line.getCoordinates()[3];
					var ws_last = line.getCoordinates()[4];
					if(JSON.stringify(ws)==JSON.stringify(line.getCoordinates()[4])==false) return false; // assert 最初と最後の点が同じ
					ol.proj.transform(ws, map.map.getView().getProjection(), meterProj);
					ol.proj.transform(wn, map.map.getView().getProjection(), meterProj);
					ol.proj.transform(en, map.map.getView().getProjection(), meterProj);
					ol.proj.transform(es, map.map.getView().getProjection(), meterProj);
					// ws-wn
					if(ws[0]!=wn[0]) return false; // assert x座標が同じ
					if(pseudoPointDiffMeter*2<(ws[1]-wn[1])) return false; // assert y座標の距離が 2cm 以下(誤差を考慮して2倍する)
					// wn-en
					if(wn[1]!=en[1]) return false; // assert y座標が同じ
					if(pseudoPointDiffMeter*2<(wn[0]-en[0])) return false; // assert x座標の距離が 2cm 以下(誤差を考慮して2倍する)
					// en-es
					if(en[0]!=es[0]) return false; // assert x座標が同じ
					if(pseudoPointDiffMeter*2<(en[1]-es[1])) return false; // assert y座標の距離が 2cm 以下(誤差を考慮して2倍する)
					// es-ws_last
					if(es[1]!=ws_last[1]) return false; // assert y座標が同じ
					if(pseudoPointDiffMeter*2<(es[0]-ws_last[0])) return false; // assert x座標の距離が 2cm 以下(誤差を考慮して2倍する)
					return true;
				}
				// 擬似ライン
				var isPseudoLineString = function(polygon) {
					if(polygon.getLinearRings().length!=1) return false;
					var line = polygon.getLinearRings()[0];
					// ラインの点を逆にするため、偶数であるはず
					if(line.getCoordinates().length%2!=0) return false;

					// 2つの線を取り出して、ラインの点を逆にして各点の位置が同じかチェックする
					var pointsNum = line.getCoordinates().length/2;
					var line1 = new ol.geom.LineString(line.getCoordinates().slice(0, pointsNum));
					var line2 = new ol.geom.LineString(line.getCoordinates().slice(pointsNum).reverse());
					return JSON.stringify(line1.getCoordinates())==JSON.stringify(line2.getCoordinates());
				}
				if(isPseudoPoint(geometry)) {
					var line = geometry.getLinearRings()[0];
					var southPoint = line.getCoordinates()[0];
					var northPoint = line.getCoordinates()[1];
					point = new ol.geom.Point(southPoint);
					point.getCoordinates()[1] = (southPoint[1] + northPoint[1])/2;
					return point;
				}
				else if(isPseudoPoint2(geometry)) {
					var line = geometry.getLinearRings()[0];
					var ws = line.getCoordinates()[0];
					//var wn = line.getCoordinates()[1];
					var en = line.getCoordinates()[2];
					//var es = line.getCoordinates()[3];
					//var ws_last = line.getCoordinates()[4];
					var x = (ws[0]+en[0])/2;
					var y = (ws[1]+en[1])/2;
					point = new ol.geom.Point([x, y]);
					return point;
				}
				else if(isPseudoLineString(geometry)) {
					var line = geometry.getLinearRings()[0];
					var pointsNum = line.getCoordinates().length/2;
					var line1 = new ol.geom.LineString(line.getCoordinates().slice(0, pointsNum));
					return line1;
				}
				// 疑似サークル
				var line = geometry.getLinearRings()[0];
				if(!!proj && proj.getCode()!="EPSG:4326") {
					line = line.transform(proj, ol.proj.get('EPSG:4326'));
				}
				var circleInfo = me.getCircleInfo(line);
				if (circleInfo) {
					var circle = circleInfo.circle;

					var mapUnit = map.map.getView().getProjection().getUnits();
					if(mapUnit=="m") {
						var measure = map.components.measure;
						var degProj = ol.proj.get("EPSG:4326");
						var mapProj = map.map.getView().getProjection();
						var center = ol.proj.transform(circleInfo.center, degProj, mapProj);
						var radiusMeter =  circleInfo.radius;

						// setRadius だと誤差がでる（例：100m なのに 102m になったり）
						//circle.setRadius(radiusMeter);
						// Circleを新規で作れば誤差が出ない
						circle = new ol.geom.Circle(center, radiusMeter, 'XY');

						// 上記でも指定した半径ぴったりの円ができないので、
						// 誤差のradioを計算して、円を再度描画する
						var radius = measure.calcRadius(circle);
						var radio = radiusMeter / radius;
						circle = new ol.geom.Circle(center, radiusMeter*radio, 'XY');

						circle = circle.transform(mapProj, degProj);
					}

					return circle;
				}
			}
			break;
		}

		return null;
	},

	/**
	 * 緯度経度に対応するUTMのEPSGコードを取得
	 * (6度単位の南北のみで厳密ではない)
	 * @see {eMapBase.js}
	 */
	getUTMEpsg : function(lonlat)
	{
		return (lonlat[1]>0?32600:32700)+Math.floor(lonlat[0]/6.0)+31;
	},

	/**
	 * 円の中心と半径を取得 {"center":[lon,lat], "radius":メートル} 円でなければnull
	 * @see {eMapEdit.js}
	 */
	getCircleInfo : function(ring)
	{
		var me = this;

		var stmap = me.map;
		var olmap = stmap.map;
		//var mapProj = olmap.getView().getProjection();
		var mapProj = ol.proj.get("EPSG:4326");
		var degProj = ol.proj.get("EPSG:4326");

		//点数をチェック
		var coords = ring.getCoordinates();
		//if (coords.length < 16 || coords.length > 64) return null;
		if(coords.length %2 == 0) return null; // 32角形なら33のはず
		if(coords.length < 32) return null; // 32角形以下は円でない

		//地図座標の中心からUTM座標系取得
		var bounds = ring.getExtent();
		//var utmProj = ol.proj.get('EPSG:'+me.getUTMEpsg(ol.proj.transform([(bounds[0]+bounds[2])/2, (bounds[1]+bounds[3])/2], mapProj, degProj)));
		// ring は EPSG:4326 なので変換は不要
		var utmProj = ol.proj.get('EPSG:'+me.getUTMEpsg([(bounds[0]+bounds[2])/2, (bounds[1]+bounds[3])/2]));

		//誤差が出ないようにringをUTMにしてから中心を取得
		ring = ring.clone();
		ring.transform(mapProj, utmProj);
		bounds = ring.getExtent();
		var center = [(bounds[0]+bounds[2])/2, (bounds[1]+bounds[3])/2];
		//座標変換済みを再取得
		coords = ring.getCoordinates();

		//中心からの距離をチェック min/maxから10%以上乖離があればfalse
		//pt = ol.proj.transform(coords[0], this.eMap.mapProj, utmProj);
		pt = coords[0];
		var r = Math.sqrt((center[0]-pt[0])*(center[0]-pt[0])+(center[1]-pt[1])*(center[1]-pt[1]));
		var rmin = r*0.9;
		var rmax = r*1.1;
		//2点目以降
		var rtotal = r;
		for (var i=1; i<coords.length; i++) {
			//pt = ol.proj.transform(coords[i], this.eMap.mapProj, utmProj);
			pt = coords[i];
			r = Math.sqrt((center[0]-pt[0])*(center[0]-pt[0])+(center[1]-pt[1])*(center[1]-pt[1]));
			//console.log(i+" : "+r);
			if (r < rmin) return null;
			if (r > rmax) return null;
			rtotal += r;
		}
		var radius = rtotal/coords.length;
		// 小数点以下は不要
		if(radius>1) radius = Math.floor(radius);

		//UTM上で円を描画
		var circle = new ol.geom.Circle(center, radius, 'XY');
		circle = circle.transform(utmProj, degProj)
		//中心はutmから緯度経度に変換
		var lonlat = ol.proj.transform(center, utmProj, degProj);
		return {"center":lonlat, "radius":radius, "circle": circle};
	},

	/**
	 * 複数のFeatureをマルチやコレクションのFeatureにまとめる
	 * @param {Array<ol.Feature>} features
	 * @param {String} geomType
	 * @return {ol.Feature}
	 */
	mergeFeatures : function(features, geomType) {
		var feature;
		if (geomType.match(/^MULTI/)) {
			switch(geomType) {
			case "MULTIPOINT" :
				feature = new ol.Feature(new ol.geom.MultiPoint([]));
				for (var i=0; i<features.length; i++) {
					feature.getGeometry().appendPoint(features[i].getGeometry());
				}
				break;
			case "MULTILINESTRING" :
				feature = new ol.Feature(new ol.geom.MultiLineString([]));
				for (var i=0; i<features.length; i++) {
					feature.getGeometry().appendLineString(features[i].getGeometry());
				}
				break;
			case "MULTIPOLYGON" :
				feature = new ol.Feature(new ol.geom.MultiPolygon([]));
				for (var i=0; i<features.length; i++) {
					feature.getGeometry().appendPolygon(features[i].getGeometry());
				}
				break;
			}

			feature.fid = features[0].fid;
			feature.layer = features[0].layer;
		} else {
			feature = features[0];
		}
		return feature;
	},

	/**
	 * 0番目のジオメトリの値を読み込む
	 */
	loadFeatureGeometry: function() {
		console.log("loadFeatureGeometry");
		var me = this;
		var stmap = me.map;
		var drawLayer = me.drawLayer;
		var selector = "."+drawLayer.getFeatureIDPrefix()+"0";
		var features = stmap.readFeatureGeometryValue(selector);
		if(features!=null){
			var geometry = features.getGeometry();
			geometry.transform(ol.proj.get("EPSG:4326"), ol.proj.get("EPSG:"+stmap.epsg));
			var gClass = geometry.CLASS_NAME;
			switch(gClass){
			case "ol.geom.Point":
				var lonlat = [geometry.x, geometry.y];
				drawLayer.moveSinglePoint(lonlat);
				break;
			case "ol.geom.LineString":
			case "ol.geom.MultiLineString":
				drawLayer.drawFeature("line", geometry);
				break;
			case "ol.geom.Polygon":
			case "ol.geom.MultiPolygon":
				drawLayer.drawFeature("polygon", geometry);
				break;
			default:
				console.warn(lang.__("Not support.({0})", gClass));
				break;
			}
		}
	},

	/**
	 * コントローラの有効/無効にボタンを連動させる
	 */
	bindButtonControlActivation: function(button, drawKey) {
		var me = this;
		var control = me.drawLayer.getDrawControl(drawKey);
		control.on("change:active", function() {
			button.toggle(control.getActive());
		});
	}
};
