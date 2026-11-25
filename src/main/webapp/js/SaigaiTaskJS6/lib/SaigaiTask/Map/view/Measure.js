/**
 *
 *  @requires SaigaiTask/Map/view.js
 *  距離面積計測機能
 */

SaigaiTask.Map.view.Measure = function() {
	this.initialize.apply(this, arguments);
};
SaigaiTask.Map.view.Measure.prototype = {

	/**
	 * @type {SaigaiTask.Map}
	 */
	map: null,

	/** 計測結果表示用 */
	measureLayer : null,

	/** 描画予定の図形種別 */
	/** 計測interaction */
	draw : null,

	/** Overlays on map */
	measureTooltips : null,

	/**
	 * SIP4D 計測ツールダイアログ
	 * @type {jQuery.Dialog}
	 */
	dialog: null,
	dialogMode: null,

	/**
	 * 外周表示フラグ
	 * @type {Boolean}
	 */
	perimeter: false,

	listeners: null,

	closeOnContentsFormWindowDestroy: true,

	/**
	 * コンストラクタ
	 */
	initialize: function(map) {
		var me = this;
		me.map = map;
		me.map.components.measure = me;
		me.measureTooltips = [];
		me.listeners = {};
		// イベントの設定
		me.onEvent();
		me.closeDialog();
		/*
		  me.measure = Ext.create("Ext.button.Button", {
		  //text : '距離面積計測',
		  icon: map.icon.getURL("rulerIconURL"),
		  //margin : "0 5 0 5",
		  tooltip: '距離面積計測',
		  listeners: {
		  click: function() {
		  me.showMenu();
		  //me.onEvent();
		  }
		  }
		  });
		*/
	},

	isShowContentsFormWindow: function() {
		var me = this;
		var map = me.map;

		// check contentsFormWindow
		var contentsFormWindow = map.components.contentsFormWindow;
		if(typeof contentsFormWindow== "undefined") return false;
		if(contentsFormWindow == null) return false;
		//!!contentsFormWindow

		// check drawLayer
		var drawLayer = contentsFormWindow.drawToolbar.drawLayer;
		return drawLayer.layer.getVisible();
	},

	/** 各種イベントの設定**/
	onEvent : function(){
		var me = this;
		/* 計測モードで描画したものを計測 */
		if(!me.isShowContentsFormWindow()){
			// 距離を計測
			$(document).on('click','#measure_type_dist',function(){
				me.startMeasureDist();
			});
			// 面積を計測
			$(document).on('click','#measure_type_area',function(){
				me.startMeasureArea();
			});
			// 人口と世帯数表示
			$(document).on('click','#measure_type_people',function(){
				me.startMeasurePeople();
			});
		}
		/* 新規登録で描画したものを計測 */
		else{
			me.onEventContentsFormWindow();
		}
	},

	offEvent : function(){
		var me = this;
		$(document).off('click','#measure_type_dist');
		$(document).off('click','#measure_type_area');
		$(document).off('click','#measure_type_people');
	},

	/** 距離計測開始 */
	startMeasureDist : function()
	{
		var me = this;
		me.featureMode = "DIST";
		me.initMeasureLayer();
		me.setPanelVisible('DIST');
		$("#measure_dist").attr('value', "0");
		$("#measure_dist_units").attr('value', "");
		me._startMeasure(false);
	},
	/** 面積計測開始 */
	startMeasureArea : function()
	{
		var me = this;
		// 面積と人口を切り替える時は初期化しないようにする
		if(me.featureMode != "PEOPLE"){
			me.initMeasureLayer();
			me._startMeasure(true);
			$("#measure_area").attr('value', "0");
			$("#measure_area_units").attr('value', "");
		}
		me.featureMode = "AREA";
		me.setPanelVisible('AREA');
		//this.setPanelVisible('OUTER');
	},
	/** 人口数計測開始 */
	startMeasurePeople : function()
	{
		var me = this;
		// 面積と人口を切り替える時は初期化しないようにする
		if(me.featureMode != "AREA"){
			me.initMeasureLayer();
			me._startMeasure(true);
			$("#measure_people").attr('value', "0");
			$("#measure_house").attr('value', "0");
		}
		me.featureMode = "PEOPLE";
		me.setPanelVisible('PEOPLE');

	},
	startMeasureContentsForm: function() {
		var me = this;
		// ツールボックスの計測ダイアログを表示中の場合
		if(me.dialogMode=="TOOLBOX") {
			me.stopMeasure();
			me.closeOnContentsFormWindowDestroy = false;
		}
		// 計測ダイアログを新規で開いた場合
		else {
			me.closeOnContentsFormWindowDestroy = true;
		}
		// イベントを初期化
		me.onEvent();
	},
	/** SIP4D登録レイヤの計測イベント設定 */
	onEventContentsFormWindow : function()
	{
		var me = this;
		var map = me.map;
		var contentsFormWindow = map.components.contentsFormWindow;
		var drawToolbar = contentsFormWindow.drawToolbar;
		var drawLayer = drawToolbar.drawLayer;
		var features = drawLayer.drawFeatures;
		var linebtn, polygonbtn, circlebtn, modifybtn;

		for(i = 0;i < drawToolbar.tbarItems.length; i++){
			if(drawToolbar.tbarItems[i].iconCls == "draw-line-icon")
				linebtn = drawToolbar.tbarItems[i];
			if(drawToolbar.tbarItems[i].iconCls == "draw-polygon-icon")
				polygonbtn = drawToolbar.tbarItems[i];
			if(drawToolbar.tbarItems[i].iconCls == "draw-circle-icon")
				circlebtn = drawToolbar.tbarItems[i];
		}

		// ダイアログ表示済みの場合、表示内容を変更
		if(me.getActive() && me.dialogMode=="TOOLBOX") {
			me.showMenu("CONTENTSFORM");
		}

		// 登録情報ウィンドウを閉じた際のイベント
		contentsFormWindow.window.on("destroy", function() {
			if(!contentsFormWindow.destroyMeasure) {
				if(me.closeOnContentsFormWindowDestroy) {
					me.closeDialog();
				}
				else {
					// 表示内容をTOOLBOXに戻す
					me.showMenu("TOOLBOX");
				}
				// destroy済みフラグ
				contentsFormWindow.destroyMeasure = true;
			}
		});

		// DrawlayerのインタラクションにMeasureイベント追加
		if(!drawLayer.initMeasure){
			// 面・円・線の描画
			// ol.interaction.Draw
			var drawControlKeys = ["line", "freeline", "polygon", "circle"];
			for(var idx in drawControlKeys) {
				var drawControlKey = drawControlKeys[idx];
				var drawControl = drawLayer.getDrawControl(drawControlKey);
				drawControl.on('drawstart', function(evt){me.onMeasureStart(evt);}, this);
				drawControl.on('drawend', function(evt){me.onMeasureEnd(evt);}, this);
			}
			// 移動、回転、変形
			// ol.interaction.Transform
			var drawControlKeys = ["dragFeature", "selectFeature", "selectDragFeature"];
			for(var idx in drawControlKeys) {
				var drawControlKey = drawControlKeys[idx];
				var drawControl = drawLayer.getDrawControl(drawControlKey);
				drawControl.on('translatestart', function(evt){me.onMeasureStart(evt);}, this);
				drawControl.on('translateend', function(evt){me.onMeasureEnd(evt);}, this);
				drawControl.on('rotatestart', function(evt){me.onMeasureStart(evt);}, this);
				drawControl.on('rotateend', function(evt){me.onMeasureEnd(evt);}, this);
				drawControl.on('scalestart', function(evt){me.onMeasureStart(evt);}, this);
				drawControl.on('scaleend', function(evt){me.onMeasureEnd(evt);}, this);
			}
			// 編集
			// ol.interaction.Modify
			var drawControlKeys = ["modifyFeature"];
			for(var idx in drawControlKeys) {
				var drawControlKey = drawControlKeys[idx];
				var drawControl = drawLayer.getDrawControl(drawControlKey);
				drawControl.on('modifystart', function(evt){me.onMeasureStart(evt);}, this);
				drawControl.on('modifyend', function(evt){me.onMeasureEnd(evt);}, this);
				drawControl.on('change:active', function(evt){
					// 距離面積計測ダイアログが開いているか
					var isOpen = me.getActive();

					// 編集コントロールが有効かどうか
					var modifyControlIsActive = this.getActive();

					// 編集コントロールが有効の場合
					if(modifyControlIsActive) {
						// 距離面積計測ダイアログが開いていない場合に
						// 円の地物があれば半径ポップアップを表示
						if(isOpen==false && 0<drawLayer.drawFeatures.circle.length) {
							// 描画済みのフィーチャがあれば計測
							var features = drawLayer.drawFeatures.circle;
							for(var idx in features) {
								var feature = features[idx];
								//var evt = {type: "showRadius"};
								me.onMeasureProgress({type: "modifystart"}, feature);
								feature.measureTooltipElement.className = 'tooltip tooltip-static';
								feature.measureTooltip.setOffset([0, -7]);
							}
						}
					}
					// 編集コントロールが無効の場合
					else {
						// 距離面積計測ダイアログを開いていなければ
						if(isOpen==false) {
							// 半径ポップアップがあれば閉じておく
							me.clearResult();
						}
					}
				}, this);
			}


			drawLayer.layer_source_on({
				"removefeature" : function(evt) {
					// ツールチップがあれば削除
					me.removeMeasureTooltip(evt.feature);
					// ダイアログの結果表示を更新する
					var feature = evt.feature;
					if(!!feature.measure) {
						var keys = [];
						if("dist" in feature.measure) keys.push("dist");
						if("area" in feature.measure) keys.push("area");
						if("people" in feature.measure) keys.push("people");
						if("house" in feature.measure) keys.push("house");
						me.updateDialogResult(keys);
					}
				}
			});
			drawLayer.initMeasure = true;
		}
	},
	initMeasureLayer : function()
	{
		if (!this.measureLayer) {
			this.measureLayer = new ol.layer.Vector({
				source: new ol.source.Vector(),
				style: new ol.style.Style({
					fill: new ol.style.Fill({
						color: 'rgba(255, 255, 255, 0.2)'
					}),
					stroke: new ol.style.Stroke({
						color: '#ffcc33',
						width: 2
					}),
					image: new ol.style.Circle({
						radius: 7,
						fill: new ol.style.Fill({
							color: '#ffcc33'
						})
					})
				})
			});
			this.map.map.addLayer(this.measureLayer);
		}
		else this.clearResult();
		this.measureLayer.setVisible(true);
	},

	stopMeasure : function()
	{
		this.map.clickHandler.setActive(true);
		//ラジオを未選択に
		//$("#measure_type_dist").attr("checked", false);
		//$("#measure_type_area").attr("checked", false);
		//this.setPanelVisible();
		//$("#measure_widget").toggle();
		this._deactivateMeasure();
		if(!!this.measureLayer) this.measureLayer.setVisible(false);
		this.clearResult();
		//$('#measure').dialog('close');
	},

	clearResult: function()
	{
		// ツールチップ削除
		var measureTooltip = null;
		while((measureTooltip=this.measureTooltips.pop())!=null) {
			var feature = measureTooltip.feature;
			this.removeMeasureTooltip(feature);
		}
		// 計測レイヤのフィーチャ削除
		if(!!this.measureLayer) this.measureLayer.getSource().refresh(); //ol6 ol5(clear)
		//this.measureTooltips = [];
	},


	setPanelVisible : function(type)
	{
		var distDisplay = type=="DIST" ? "block" : "none";
		var areaDisplay = type=="AREA" ? "block" : "none";
		//var outerDisplay = type=="OUTER" ? "" : "none";
		var peopleDisplay = type=="PEOPLE" ? "block" : "none";
		var controlDisplay = type ? "block" : "none";
		$("#measure_dist_span").css('display',distDisplay);
		$("#measure_area_span").css('display',areaDisplay);
		//$("#measure_outer_span").css('display',outerDisplay);
		$("#measure_people_span").css('display',peopleDisplay);
		$("#measure_control_span").css('display',controlDisplay);
	},

	addCenterMeasure : function()
	{
		var lonlat = this.map.map.getView().getCenter();
		this._addMeasurePoint(lonlat[0], lonlat[1]);
	},
	undoMeasurePoint : function()
	{
		this._undoMeasurePoint();
	},

	////////////////////////////////
	//	計測
	/** 計測開始 */
	_startMeasure : function(area)
	{
		var me = this;

		this.map.clickHandler.setActive(false);

		this.map.map.removeInteraction(this.draw);
		this.addInteraction(area);
	},

	calcLength: function(line) {
		var length = ol.sphere.getLength(line);
		return length;
	},
	/**
	 * Format length output.
	 * @param {module:ol/geom/LineString~LineString} line The line.
	 * @return {string} The formatted length.
	 */
	formatLength : function(length) {
		// ジオメトリが渡された場合
		if (length instanceof ol.geom.LineString) {
			var line = length;
			length = this.calcLength(line);
		}
		// 2桁で丸める: (Math.round(radius * 100) / 100)
		var output;
		if (length > 100) {
			output = (Math.round(length / 1000 * 100) / 100) +
				' ' + 'km';
		} else {
			output = (Math.round(length * 100) / 100) +
				' ' + 'm';
		}
		return output;
	},

	calcArea: function(polygon) {
		var area = ol.sphere.getArea(polygon);
		return area;
	},
	/**
	 * Format area output.
	 * @param {module:ol/geom/Polygon~Polygon} polygon The polygon.
	 * @return {string} Formatted area.
	 */
	formatArea : function(area) {
		// ジオメトリが渡された場合
		if (area instanceof ol.geom.Polygon) {
			var polygon = area;
			area = this.calcArea(polygon);
		}
		// 2桁で丸める: (Math.round(radius * 100) / 100)
		var output;
		if (area > 10000) {
			output = (Math.round(area / 1000000 * 100) / 100) +
				' ' + 'km<sup>2</sup>';
		} else {
			output = (Math.round(area * 100) / 100) +
				' ' + 'm<sup>2</sup>';
		}
		return output;
	},

	calcRadius: function(circle) {
		var radius = circle.getRadius(); // これは概算
		// メートル単位の座標系であれば、中心位置から最初の点までの距離を測る（正確）
		var me = this;
		if(me.map.map.getView().getProjection().getUnits()=='m') {
			var geom = ol.geom.Polygon.fromCircle(circle);
			var line = new ol.geom.LineString([circle.getCenter(), geom.getFirstCoordinate()]);
			radius = me.calcLength(line);
		}
		return radius;
	},
	formatRadius : function(radius) {
		// ジオメトリが渡された場合
		if (radius instanceof ol.geom.Circle) {
			var circle = radius;
			radius = this.calcRadius(circle);
		}
		// 2桁で丸める: (Math.round(radius * 100) / 100)
		var precision = Math.pow(10, 2);
		var output;
		if (radius > 10000) {
			output = (Math.round(radius / 1000 * precision) / precision) +
				' ' + 'km';
		} else {
			output = (Math.round(radius * precision) / precision) +
				' ' + 'm';
		}
		return output;
	},

	/** 距離面積計測インタラクション追加 */
	addInteraction : function(area)
	{
		var self = this;
		this.draw = new ol.interaction.Draw({
			source: this.measureLayer.getSource(),
			type: (area ? 'Polygon' : 'LineString'),
			style: new ol.style.Style({
				fill: new ol.style.Fill({
					color: 'rgba(255, 255, 255, 0.2)'
				}),
				stroke: new ol.style.Stroke({
					color: 'rgba(0, 0, 0, 0.5)',
					lineDash: [10, 10],
					width: 2
				}),
				image: new ol.style.Circle({
					radius: 5,
					stroke: new ol.style.Stroke({
						color: 'rgba(0, 0, 0, 0.7)'
					}),
					fill: new ol.style.Fill({
						color: 'rgba(255, 255, 255, 0.2)'
					})
				})
			})
		});
		this.map.map.addInteraction(this.draw);

		this.draw.on('drawstart', function(evt){self.onMeasureStart(evt);}, this);
		this.draw.on('drawend', function(evt){self.onMeasureEnd(evt);}, this);
	},

	/**
	 * @param feature
	 */
	createMeasureTooltip : function(feature, elOpts, overlayOpts) {
		var self = this;
		/**
		 * The measure tooltip element.
		 * @type {Element}
		 * measureTooltipElement
		 *
		 * Overlay to show the measurement.
		 * @type {module:ol/Overlay}
		 * feature.measureTooltip
		 */

		var insert = !feature.measureTooltipElement;
		var update = !insert;
		//if (update) {
		//feature.measureTooltipElement.parentNode.removeChild(feature.measureTooltipElement);
		//}
		if (insert) {
			feature.measureTooltipElement = document.createElement('div');
			//feature.measureTooltipElement.className = 'tooltip tooltip-measure';
			//feature.measureTooltipElement.innerHTML = html;
			if(!!elOpts) $.extend(feature.measureTooltipElement, elOpts);
			feature.measureTooltip = new ol.Overlay($.extend({
				element: feature.measureTooltipElement,
				offset: [0, -15],
				positioning: 'bottom-center'
			}, overlayOpts));
			feature.measureTooltip.feature = feature;
			self.map.map.addOverlay(feature.measureTooltip);
			self.measureTooltips.push(feature.measureTooltip);
		}
		if (update) {
			//if(!!html) feature.measureTooltipElement.innerHTML = html
			//if(!!coord) feature.measureTooltip.setPosition(coord);
			if(!!elOpts) $.extend(feature.measureTooltipElement, elOpts);
			if(!!overlayOpts) {
				for(var key in overlayOpts) {
					feature.measureTooltip.set(key, overlayOpts[key]);
				}
			}
		}
	},

	removeMeasureTooltip : function(feature) {
		var me = this;
		// ツールチップがあれば削除
		if(!!feature.measureTooltip) {
			me.measureTooltips = $.grep(me.measureTooltips, function(value) {
				return value != feature.measureTooltip;
			});
			me.map.map.removeOverlay(feature.measureTooltip);
			feature.measureTooltip = null;
			feature.measureTooltipElement = null;
		}
	},

	showMeasureTooltip : function(feature) {
		var me = this;
		var map = me.map;

		var output = [];
		var measure = feature.measure;
		if("radius" in measure) {
			var formatRadius = me.formatRadius(measure.radius);
			var isKiloMeters = formatRadius.indexOf(" km")!=-1;
			var unit = isKiloMeters ? "km" : "m";
			var formatRadiusWithoutUnit = formatRadius.replace(" km", "").replace(" m", "");
			output.push(lang.__("Radius:")//+formatRadius
					+'<input type="text" value="'+formatRadiusWithoutUnit+'" name="radius" style="width: 60px;"/>'
					+'<select name="radius-unit">'
					+'<option value="km" '+(isKiloMeters?'selected':'')+'>km</option>'
					+'<option value="m" '+(isKiloMeters?'':'selected')+'>m</option>'
					+'</select>'
					+'<input type="button" value="変更" name="update-radius"/>');
		}
		if("area" in measure) output.push(lang.__("Area:")+me.formatArea(measure.area));
		if("perimeter" in measure) output.push(lang.__("Perimeter:")+me.formatLength(measure.perimeter));
		if("dist" in measure) output.push(lang.__("Distance:")+me.formatLength(measure.dist));

		// ツールチップがなければ生成
		if(feature.meastureTooltipElement==null) {
			me.createMeasureTooltip(feature, {className:'tooltip tooltip-measure', innerHTML:output.join("<br>")}, {position:measure.tooltipCoord});
			(function(feature){
				$("input[name=update-radius]", feature.measureTooltipElement).click(function() {
					var contentsFormWindow = map.components.contentsFormWindow;
					var drawToolbar = contentsFormWindow.drawToolbar;
					var inputRadius = parseFloat($("input[name=radius]", feature.measureTooltipElement).val());
					if(isNaN(inputRadius)) {
						alert(lang.__("Input numerical value radius."));
						return;
					}
					isKiloMeters = $("select[name=radius-unit]", feature.measureTooltipElement).val()=='km';
					var radiusMeter = isKiloMeters ? inputRadius*1000 : inputRadius;
					var circle = feature.getGeometry();
					var mapUnit = map.map.getView().getProjection().getUnits();
					if(mapUnit=="m") {
						// setRadius だと誤差がでる（例：100m なのに 102m になったり）
						//circle.setRadius(radiusMeter);
						// Circleを新規で作れば誤差が出ない
						circle = new ol.geom.Circle(circle.getCenter(), radiusMeter, 'XY')

						// 上記でも指定した半径ぴったりの円ができないので、
						// 誤差のradioを計算して、円を再度描画する
						var radius = me.calcRadius(circle);
						var radio = radiusMeter / radius;
						circle = new ol.geom.Circle(circle.getCenter(), radiusMeter*radio, 'XY');

						feature.setGeometry(circle);
					}
				});
			})(feature);
		}
	},

	getActive: function() {
		// Measureの有効状態をdialog表示状態で判定
		var dialog = this.dialog;
		return !!dialog && dialog.css('display')!='none';
	},

	onMeasureStart : function(evt)
	{
		//console.log("Measure.onMeasureStart "+evt.type);
		var self = this;
		var listeners = self.listeners.onMeaureProgress = [];
		var interaction = evt.target;
		// 面・円・線の描画
		if(interaction instanceof ol.interaction.Draw) {
			var feature = evt.feature;
			var listener = feature.getGeometry().on('change', function(evt) { self.onMeasureProgress(evt, feature); });
			listeners.push(listener);
		}
		// 移動、回転、変形
		else if(interaction instanceof ol.interaction.Transform) {

			var listenerType = null;
			if(evt.type=="translatestart") listenerType = "translating";
			if(evt.type=="rotatestart") listenerType = "rotating";
			if(evt.type=="scalestart") listenerType = "scaling";

			// clear old listener
			if(!!interaction.onMeasureProgressListeners) {
				var clearListeners = interaction.onMeasureProgressListeners;
				for(var idx in clearListeners) {
					var clearListener = clearListeners[idx];
					interaction.un(listenerType, clearListener);
				}
				interaction.onMeasureProgressListeners = [];
			}

			// for-loopのためlistener初期化関数を定義
			var makeListener = function(feature) {
				var listener = function(evt) { self.onMeasureProgress(evt, feature); };
				if(!interaction.onMeasureProgressListeners) interaction.onMeasureProgressListeners=[];
				interaction.onMeasureProgressListeners.push(listener);
				return interaction.on(listenerType, listener);
			}

			//var features = evt.features;
			var features = [evt.feature];
			for(var idx in features) {
				var feature = features[idx];
				// 移動・編集の場合、ツールチップがあるので削除する
				self.removeMeasureTooltip(feature);
				var listener = makeListener(feature);
				listeners.push(listener);
			}
		}
		// 編集
		else if(interaction instanceof ol.interaction.Modify) {
			// for-loopのためlistener初期化関数を定義
			var makeListener = function(feature) {
				return feature.getGeometry().on('change', function(evt) { self.onMeasureProgress(evt, feature); });
			}

			features = evt.features.getArray();	// OL6対応
			// (OL5)features = self.getModifyFeatures(interaction);
			for(var idx in features) {
				var feature = features[idx];
				// 移動・編集の場合、ツールチップがあるので削除する
				self.removeMeasureTooltip(feature);
				var listener = makeListener(feature);
				listeners.push(listener);
			}
		}
	},

	/**
	 * 編集中のフィーチャのみを取得する.
	 * @param interaction {ol.interaction.Modify}
	 */
	getModifyFeatures: function(interaction) {
		var features = [];
		// evt.features.getArray() だとすべてのフィーチャのため、
		// 編集していないフィーチャも入っている。
		// 内部データのdragSegments_から編集しているフィーチャのみ取得する
		// @see handleDragEvent https://github.com/openlayers/openlayers/blob/v5.3.0/src/ol/interaction/Modify.js#L697
		var dragSegments = interaction.dragSegments_;
		for(var i=0, ii=dragSegments.length; i<ii; ++i) {
			var dragSegment = dragSegments[i];
			var segmentData = dragSegment[0];
			var feature = segmentData.feature;
			features.push(feature);
		}
		return features;
	},

	onMeasureProgress : function(evt, feature) {
		//console.log("Measure.onMeasureProgress "+evt.type);
		var self = this;
		var geom = feature.getGeometry();
		// 計測結果はフィーチャに保存する
		var measure = feature.measure = {};
		// 円の半径は常に計測
		if (geom instanceof ol.geom.Circle) {
			// 半径
			measure.radius  = self.calcRadius(geom);
			// 面積計測のため、Circle は Polygon に変換
			geom = ol.geom.Polygon.fromCircle(geom);
			measure.tooltipCoord = geom.getInteriorPoint().getCoordinates();
		}
		// 面積・距離は有効の場合に計測する
		if(self.getActive()) {
			// 面・円の面積
			if (geom instanceof ol.geom.Polygon) {
				// 面積
				measure.area = self.calcArea(geom);
				measure.tooltipCoord = geom.getInteriorPoint().getCoordinates();
				// 外周
				if(self.perimeter) {
					measure.perimeter = self.calcLength(new ol.geom.LineString(geom.getLinearRing(0).getCoordinates()));
				}
			}
			// 線の距離
			if (geom instanceof ol.geom.LineString) {
				measure.dist = self.calcLength(geom);
				measure.tooltipCoord = geom.getLastCoordinate();
			}
		}
		self.showMeasureTooltip(feature);
		//evt.stopPropagation();
		//evt.preventDefault();
	},

	onMeasureEnd : function(evt)
	{
		//console.log("Measure.onMeasureEnd "+evt.type);
		var self = this;
		var features = [];

		var interaction = evt.target;
		// 面・円・線の描画
		if(interaction instanceof ol.interaction.Draw) {
			var feature = evt.feature;
			features.push(feature);
		}
		// 移動、回転、変形
		else if(interaction instanceof ol.interaction.Transform) {
			// (OL5)features = evt.features;
			// OL6対応
			var feature = evt.feature;
			features.push(feature);
		}
		// 編集
		else if(interaction instanceof ol.interaction.Modify) {
			features = evt.features.getArray();	// OL6対応
			// (OL5)features = self.getModifyFeatures(interaction);
		}

		for(var idx in features) {
			var feature = features[idx];
			// 移動の場合にツールチップ無い場合があるので無視する
			if(!feature.measureTooltipElement) continue;
			if(feature.measureTooltipElement.className.indexOf('tooltip-static')!=-1) continue;
			feature.measureTooltipElement.className = 'tooltip tooltip-static';
			feature.measureTooltip.setOffset([0, -7]);
			if(self.getActive()) {
				self.measureComplete(evt, feature);
			}
			// unset tooltip so that a new one can be created
			//feature.measureTooltipElement = null;
			//self.createMeasureTooltip(feature);
		}

		// onMeasureProgressリスナを解除
		var listeners = self.listeners.onMeasureProgress;
		for(var idx in listeners) {
			var listener = listeners[idx];
			ol.Observable.unByKey(listener);
		}
	},

	/** <span class="ja">計測点追加時のCallback</span><span class="en">Callback function when inserting measure point</span> */
	measureCallback : function(event)
	{
		//console.log(event);
		dijit.byId("measure_dist").set('value', Math.floor(event.measure*1000)/1000.0);
		dojo.byId("measure_dist_units").innerHTML = event.units;
		dijit.byId("measure_area").set('value', Math.floor(event.measure*1000)/1000.0);
		dojo.byId("measure_area_units").innerHTML = event.units;
	},
	/** ダブルクリックで計測完了時のCallback */
	measureComplete : function(event, feature)
	{

		var me = this;
		var self = this;
		setTimeout(function(){me._deactivateMeasure();}, 100);

		// ツールボックスで計測中の場合は、
		// 結果はダイアログに表示するので
		// ツールチップは無しにする
		//if(!me.isShowContentsFormWindow()){
		//	me.removeMeasureTooltip(feature);
		//}

		// ダイアログの結果表示を更新する
		var keys = [];
		// 距離が更新された場合
		if("dist" in feature.measure) keys.push("dist");
		// 面積が更新された場合
		if("area" in feature.measure) keys.push("area");
		me.updateDialogResult(keys);

		// Open-Xedge、人口計測
		var geom = feature.getGeometry();
		if (geom instanceof ol.geom.Circle) {
			// 面積計測のため、Circle は Polygon に変換
			geom = ol.geom.Polygon.fromCircle(geom);
		}
		if (geom instanceof ol.geom.Polygon) {
			// 描画完了時に演算する
			var polygons = me.map.getWKT(feature);
			var ajaxData = new GetDatas(SaigaiTask.contextPath+"/page/decisionsupport/JSON_WKTAreaPeople", "wkts="+polygons, SaigaiTask.csrfToken);
			ajaxData.doAjax()
				.done(function(data, statusText, jqXHR){
					// 人口
					feature.measure.people = 'people' in data ? data.people : 0;
					// 世帯数
					feature.measure.house = 'house' in data ? data.house : 0;

					// ツールチップに人口計測結果を追加
					if(me.featureMode == "PEOPLE" || me.isShowContentsFormWindow()){
						// 人口計測結果はspan要素をテキスト化する
						//var span = $("#measure_people_span").clone();
						// input要素を値に変換
						//$("input", span).replaceWith(function(){return $(this).val();});
						//var peopleText = span.text().trim().replace(/\n/g,'<br>');
						var peopleText = lang.__("Population(estimat):")+separateComma(feature.measure.people)+lang.__("People");
						peopleText += "<br>"+lang.__("Number of households(estimate):")+separateComma(feature.measure.house);
						var measureTooltipElement = feature.measureTooltipElement;
						//measureTooltipElement.innerHTML += '<br>'+peopleText;
						$(measureTooltipElement).append('<br>'+peopleText);
					}

					// ダイアログの結果表示を更新する
					var keys = ["people", "house"];
					me.updateDialogResult(keys);
				}).fail(function(jqXHR, statusText, errorThrown){
					console.log("JSON_BBOXAreaPeople is error! StatusCode=" + jqXHR.status);
				});
		}
	},

	updateDialogResult: function(keys) {
		var me = this;
		var self = this;

		// 合計値を0で初期化
		var totals = {};
		keys.forEach(function(key) {
			totals[key] = 0;
		});

		// 合計値を計算
		for(var idx in me.measureTooltips) {
			var measureTooltip = me.measureTooltips[idx];
			var feature = measureTooltip.feature;
			var measure = feature.measure;
			for(var key in totals) {
				if(key in measure) {
					totals[key] += measure[key];
				}
			}
		}

		// ダイアログの結果表示に合計値をセット
		for(var key in totals) {
			var total = totals[key];
			var result = 0;
			var unit = "";
			if(key=="dist") {
				var output = self.formatLength(total);
				// 数値と単位に分割
				result = output.split(" ")[0];
				unit = output.split(" ")[1];
			}
			else if(key=="area") {
				var aoutput = self.formatArea(total);
				// 数値と単位に分割
				result = aoutput.split(" ")[0];
				unit = aoutput.split(" ")[1].replace("<sup>2</sup>","");
			}
			else if(key=="people" || key=="house") {
				result = separateComma(total);
			}
			$("#measure_"+key).attr('value', result);
			$("#measure_"+key+"_units").html(unit);
		}

	},

	/** 計測を終了 */
	_deactivateMeasure : function()
	{
		this.map.map.removeInteraction(this.draw);
	},

	/**
	 * 距離・面積計測を行うためのメニューを表示します
	 */
	showMenu: function(type) {
		var me = this;
		var self = this;

		// ダイアログ初期化処理
		if($('#measure').length==0) {
			$('#content_main').append('<div id="measure" style="display:none;">');
			$('#measure').dialog({
				title: lang.__("Measure distance and area"),
				autoOpen: true,
				position: {
					my: "top",
					at: "top",
					of: window
				},
				buttons: [
				{
					text: lang.__("Reset"),
					click: function() {
						if ($('input[name="measure_type"]:checked')[0] != undefined) {
							var type = $('input[name="measure_type"]:checked')[0].id;
							if (type == 'measure_type_dist')
								self.startMeasureDist();
							else if (type == 'measure_type_area')
								self.startMeasureArea();
							else if (type == 'measure_type_people')
								self.startMeasurePeople();
						}
					}
				},
				{
					text: lang.__("Close"),
					click: function() {
						self.closeDialog();
					}
				}
				],
				close: function(){
					self.closeDialog();
				}
			});
		}

		me.dialog = $('#measure');
		var isOpen = me.getActive();
		if(!isOpen) me.dialog.dialog("open");

		// type未指定の場合、ユーザがダイアログ表示
		if(!type) {
			// 登録フォームが表示されていれば登録するジオメトリの計測
			if(me.isShowContentsFormWindow()) {
				type="CONTENTSFORM";
			}
			// 登録フォームが表示されていなければ、計測用のジオメトリを描画し計測
			else type="TOOLBOX";
		}

		// ダイアログの表示内容を変更
		me.dialogMode = type;
		if(type=="TOOLBOX"){
			$('#measure').load(SaigaiTask.PageURL.baseurl + 'measure/measure/', function(responseText, textStatus, jqXHR){
				if(!me.isShowContentsFormWindow()){
					self.onEvent();
				}
			});
		}
		else if(type=="CONTENTSFORM"){
			$('#measure').load(SaigaiTask.PageURL.baseurl + 'measure/measure/', function(responseText, textStatus, jqXHR) {
				self.onEvent();
				// ラジオを消す
				$("#buttons").attr("style","display:none")
				// 距離INPUT表示
				$("#measure_dist_span").css('display',"block");
				// 面積INPUT表示
				$("#measure_area_span").css('display',"block");
				// 人口INPUT表示
				$("#measure_people_span").css('display',"block");
				// 計測結果の初期化(距離は有効数字4桁、面積は有効数字6桁)
				dist = 0;
				dist = dist.toPrecision(4);
				area = 0;
				area = area.toPrecision(6);
				$("#measure_dist").attr('value', dist);
				$("#measure_area").attr('value', area);
				$("#measure_people").attr('value', "0");
				$("#measure_house").attr('value', "0");

				// 描画済みのフィーチャがあれば計測
				var contentsFormWindow = map.components.contentsFormWindow;
				var drawToolbar = contentsFormWindow.drawToolbar;
				var features = drawToolbar.drawLayer.layer.getSource().getFeatures();
				for(var idx in features) {
					var feature = features[idx];
					var evt = {type: "showMenu"};
					me.onMeasureProgress(evt, feature);
					feature.measureTooltipElement.className = 'tooltip tooltip-static';
					feature.measureTooltip.setOffset([0, -7]);
					self.measureComplete(evt, feature);
				}
			});
		}

		$('#buttons').css('display', 'none');
	},
	closeDialog: function() {
		var me = this;
		var self = this;
		self.stopMeasure();
		self.offEvent();
		$('#measure').dialog('destroy');
		$('#measure').remove();
		self.dialog = null;
		me.closeOnContentsFormWindowDestroy = true;
		me.dialogMode = null;
	}
}

// Ajax用クラス
function GetDatas(){
	this.initialize.apply(this, arguments);
}
GetDatas.prototype = {
	initialize : function(url, param, token){
		this.url = url;
		this.param = param;
		this.token = token;
	},
	doAjax : function(){
		var jqXHR = $.ajax({
			url : this.url,
			headers: {"X-CSRF-Token":this.token},
			dataType : "json",
			data : this.param,
			contentType: "application/x-www-form-urlencoded; charset=UTF-8"
		});
		return jqXHR.promise();
	}
}

/*
 * 数値のカンマ区切り(正規表現)
 */
function separateComma(num){
	return String(num).replace( /(\d)(?=(\d\d\d)+(?!\d))/g, '$1,');
}
