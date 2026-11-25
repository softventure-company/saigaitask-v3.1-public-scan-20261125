/**
 * 描画レイヤ
 * @requires SaigaiTask/Map/Layer.js
 * @requires SaigaiTask/Map/Layer/Memo.js
 */
SaigaiTask.Map.Layer.DrawLayer = new SaigaiTask.Class(SaigaiTask.Map.Layer.Memo, {

	stmap: null,

	/** 地図click時のハンドラ */
	singlePointMoveClickHandler: null,

	/** 描画用のレイヤ */
	layer: null,
	drawFeatures: null,
	activeDrawKey: null,
	featureIdSerial: 0,

	/**
	 * コントロールの連想配列
	 * @type {Object.<String, ol.control.Control>}
	 */
	controls: null,

	/**
	 * @type {SaigaiTask.Map.Control.SnapControl}
	 */
	snapControl: null,

	/**
	 * ユーザが設定したスタイル
	 * @type {Object}
	 */
	userStyle: null,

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

		this._super(me.layer);


		// 点を描画して位置を選ぶ
		me.singlePointMoveClickHandler = stmap.addSingleClickHandler(function(evt) {
			var lonlat = evt.coordinate;
			var ret = me.moveSinglePoint(lonlat);
			var feature = ret.feature;
			$("."+feature.fid).change();
			return ret;
		});
		me.singlePointMoveClickHandler.setActive(false);

		// 描画の履歴
		me.historyControl = new SaigaiTask.Map.control.DrawLayerHistoryControl(me);

	},

	getFeatureIDPrefix: function(){
		return this.stmap.div+"Feature";
	},

	createFeatureID: function(drawKey){
		// TODO: DrawLayerを識別できるようにする？
		var num = this.layer.getSource().getFeatures().length-1;
		return this.getFeatureIDPrefix()+num;
	},

	getFeatureIndexFromID: function(featureId){
		var prefix = this.getFeatureIDPrefix();
		var id = featureId.substring(prefix.length);
		return id;
	},

	/* ol.source.Source.on でもObjectで設定可能にする */
	layer_source_on: function(type, listener) {
		// Objectでも設定可能にする
		if(arguments.length==1) {
			var arg = arguments[0];
			if(typeof arg=="object") {
				for(var type in arg) {
					var listener = arg[type];
					this.layer.getSource().on(type, listener);
				}
			}
		}
		else {
			this.layer.getSource().on(type, listener);
		}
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
				if(!f.getStyle()) {
					me.historyControl.ignoreSave = true; f.setStyle(me.layer.getStyle().clone()); me.historyControl.ignoreSave = false;
				}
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

		// 描画スタイルを設定
		layer.styleMap = new ol.style.Style();
		// スタイル複製しておく
		for(var key in layer.styleMap.styles) {
			var obj = layer.styleMap.styles[key];
			if(obj instanceof ol.style.Style) {
				layer.styleMap.styles[key] = obj.clone();
			}
		}
		layer.setStyle(me.getDrawControlStyle());

		// 描画コントローラを作成
		var dragFeatureStatus = null;
		var drawControls = {
			text: new ol.interaction.Draw({source:layer.getSource(), type:"Point", stopClick:true})
				.on("drawend", function(e){ me._startTextEdit(e.feature); }).target,
			point: new ol.interaction.Draw({source:layer.getSource(), type:"Point", stopClick:true}),
			line: new ol.interaction.Draw({source:layer.getSource(), type:"LineString", stopClick:true}),
			freeline: new ol.interaction.Draw({source:layer.getSource(), type:"LineString", freehand:true, stopClick:true
			}),
			polygon: new ol.interaction.Draw({source:layer.getSource(), type:"Polygon", stopClick:true}),
			circle: new ol.interaction.Draw({source:layer.getSource(), type:"Circle", stopClick:true
			}),
			box: new ol.interaction.Draw({source:layer.getSource(), type:"Circle", geometryFunction:ol.interaction.Draw.createBox, stopClick:true,
			}),
			dragFeature: new ol.interaction.Transform({layers:[layer], translateFeature:true, addCondition:function(e){ return e.originalEvent.shiftKey; } /* ol-ext */
			}),
			modifyFeature: new ol.interaction.Modify({source:layer.getSource(), deleteCondition: function(event) {
                // SHIFTキー押しながらクリックすると頂点削除
                return ol.events.condition.shiftKeyOnly(event) &&
                ol.events.condition.singleClick(event);
            }}),
			selectFeature: new ol.interaction.Transform({layers:[layer], translateFeature:true, addCondition:function(e){ return e.originalEvent.shiftKey; } }), /* ol-ext */
			selectDragFeature: new ol.interaction.Transform({layers:[layer], translateFeature:true, addCondition:function(e){ return e.originalEvent.shiftKey; }})  /* ol-ext */
				.on("dblclick", function(e){ me.checkTextEdit(e.feature, e); }).target
				.on("translatestart", function(e){ me.handleTransform(e); }).target
				.on("translateend", function(e){ me.handleTransform(e); }).target
				.on("rotatestart", function(e){ me.handleTransform(e); }).target
				.on("rotateend", function(e){ me.handleTransform(e); }).target
				.on("scalestart", function(e){ me.handleTransform(e); }).target
				.on("scaleend", function(e){ me.handleTransform(e); }).target,
			selectDragFeatureBox: new ol.interaction.DragBox({layers:[layer]}) //SELECTは有効にしたまま
				.on("boxend", function(e){ me.selectBoxFeature(e, this.getGeometry().getExtent()); me.changeEditControl('SELECT'); }).target //選択後SELECTに戻す
			
		};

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

	// 描画スタイル
	/**
	 * 描画コントロールのデフォルトスタイルを取得する
	 * KMLStyle のために、色名を使用せず、カラーコードを用いる.
	 * @param {String} 描画コントローラキー
	 */
	getDrawControlDefaultStyle: function(key){
		var me = this;
		var stmap  = me.stmap;
		console.log("getDrawControlDefaultStyle");
		var style = {
			// 塗りつぶしの設定
			fill: new ol.style.Fill({color:[255,255,255,0.4]}),
			// ラインの設定
			stroke: new ol.style.Stroke({color:"#0000FF", width:2}),
			// フォント設定
			text: new ol.style.Text({font:"bold 16px Helvetica", offsetX:0, offsetY:0, padding:[2,2,2,2], textAlign:"left", textBaseline:"top"}),
			// 図の設定
			image: new ol.style.Icon({src: stmap.icon.getURL("editingIconURL"), size:[19,32], anchor:[0.5,1]}),
			zIndex_:null
		};
		switch(key){
		case "point":
		case "line":
		case "polygon":
		case "box":
			break;
		case "modifyFeature":
			style.externalGraphic = stmap.icon.getURL("pointnodeIconURL");
			style.graphicWidth = 9;
			style.graphicHeight = 9;
			style.graphicXOffset = -5;
			style.graphicYOffset = -5;
			style.graphicOpacity = 1;
			break;
		case "selectDragFeature":
		case "text":
			style = me.layer.getStyle(); style.setImage(null);
			break;
		}
		return style instanceof ol.style.Style ? style : new ol.style.Style(style);
	},
	/**
	 * 描画コントロールに対応したトスタイルを取得する
	 * @param {String} 描画コントローラキー
	 */
	getDrawControlStyle: function(key){
		var me = this;
		var stmap  = me.stmap;
		var style = me.getDrawControlDefaultStyle(key);
		// ユーザが設定したスタイルがあれば上書き
		me.applyUserStyle(style);
		return style instanceof ol.style.Style ? style : new ol.style.Style(style);
	},

	/**
	 * フィーチャの値を指定クラスに書き込む
	 * @param {ol.Overlay} feature
	 */
	writeFeatureGeometoryValue: function(feature){
		if(!feature) return;
		var me = this;
		var stmap = me.stmap;
		var wkt = stmap.getWKT(feature);
		var featureId = feature.fid;
		switch(feature.getGeometry().getType()){
		case "Point":
		case "LineString":
		case "Polygon": // 四角形も含む
		default:
			// 値を書き込む
			var c = "."+featureId;
			var jqueryObj = jQuery(c);
			jqueryObj.val(wkt);
			break;
		}
	},

	/**
	 * 指定の座標に座標選択用の点を移動する.
	 * 点がない場合は描画する.
	 * @param {[lon, lat]} lonlat
	 * @returns {Object} ret
	 */
	moveSinglePoint: function(lonlat){
		var me = this;
		// point draw control
		var drawKey = 'point';
		var idx = 0;
		var feature = me.drawFeatures[drawKey][idx];

		me.layer.setVisible(true);

		if(lonlat!=null) {
			if(feature){
				feature.getGeometry().setCoordinates([lonlat[0], lonlat[1]]);
			}
			else {
				var lon = lonlat[0];
				var lat = lonlat[1];
				me.drawPointFeature(lon,lat);
				feature = me.drawFeatures[drawKey][idx];
			}
		}

		if(feature!=null) {
			me.writeFeatureGeometoryValue(feature);
		}

		var ret = {
			feature: feature
		};

		return ret;
	},

	/**
	 * 座標選択用の点を削除する.
	 */
	removeSinglePoint: function() {
		return me.removePointFeature(0);
	},


	/**
	 * 地図の中心にポイントを描画する
	 */
	drawCenterPoint: function(){
		var center = this.map.getView().getCenter();
		return this.drawPointFeature(center[0], center[1]);
	},

	/**
	 * ポイントを描画する
	 * @param {Number} lon
	 * @param {Number} lat
	 */
	drawPointFeature: function(lon,lat){
		var geometry = new ol.geom.Point([lon,lat]);
		return this.drawFeature("point",geometry);
	},

	/**
	 * ジオメトリを描画する
	 * @param {String} controlKey 描画コントローラキー
	 * @param {ol.geom.Geometry} geometry ジオメトリ
	 */
	drawFeature: function(controlKey, geometry){
		if(!geometry||!controlKey) return;

		var drawControl = this.getDrawControl(controlKey);
		var savedActiveDrawKey = this.activeDrawKey;
		this.activeDrawKey = controlKey;
		var ret = this.layer.getSource().addFeature(new ol.Feature({geometry:geometry}));;
		this.activeDrawKey = savedActiveDrawKey;
		return ret;
	},

	/**
	 * ジオメトリを描画する
	 * @param {ol.geom.Geometry} geometry (EPSG:4326)
	 */
	drawFeatureByGeometry: function(geometry) {
		var me = this;
		var isMulti = geometry.getType().indexOf("Multi")==0;
		if(isMulti) {
			var geoms = geometry["get"+geometry.getType().replace("Multi","")+"s"]();
			for(var idx in geoms) {
				me.drawFeatureByGeometry(geoms[idx]);
			}
		}
		else {
			var controlKey = null;
			switch(geometry.getType()) {
			case "Point":
				controlKey = "point";
				break;
			case "LineString":
				controlKey = "line";
				break;
			case "Polygon":
				controlKey = "polygon";
				break;
			case "Circle":
				controlKey = "circle";
				break;
			}
			geometry.transform(ol.proj.get("EPSG:4326"), me.stmap.map.getView().getProjection());
			me.drawFeature(controlKey, geometry);
		}
	},


	applyUserStyle: function(style) {
		return this.applyStyle(style, this.userStyle);
	},
	applyFeatureStyle: function(feature, applyStyle) {
		var me = this;
		var style = feature.getStyle();
		if(typeof style=="function") style = me.getFeatureStyle(feature);
		return me.applyStyle(style, applyStyle);
	},
	applyStyle: function(style, applyStyle) {
		var me = this;
		if(!applyStyle) return;
		if("strokeColor" in applyStyle) {
			style.getStroke().setColor(applyStyle.strokeColor);
		}
		if("strokeWidth" in applyStyle) {
			if(applyStyle.strokeWidth==0) {
				style.getStroke().setWidth(0.0001);
			}
			else style.getStroke().setWidth(applyStyle.strokeWidth);
		}
		if("fillColor" in applyStyle) {
			var pre = style.getFill().getColor();
			var rgba = me.toRGBA(applyStyle.fillColor, pre.length>3?pre[3]:null);
			style.getFill().setColor(rgba);
		}
		if("fillOpacity" in applyStyle) {
			var color = style.getFill().getColor();
			color[3] = applyStyle.fillOpacity;
			style.getFill().setColor(rgba);
		}
		if("fontColor" in applyStyle) {
			style.getText().getFill().setColor(applyStyle.fontColor);
		}
		if("fontSize" in applyStyle) {
			var font = this.FONTTYPE+" "+applyStyle.fontSize+"px "+this.FONTFAMILY;
			style.getText().setFont(font);
		}
		return style instanceof ol.style.Style ? style : new ol.style.Style(style);
	},


	setSelectedFeatureStyle: function(changeStyleFunc) {
		var me = this;
		var memoLayer = me.memoLayer;
		var features = me.controls.SELECT.getFeatures().getArray();
		for (var i=0; i<features.length; i++) {
			var f = features[i];
			var beforeFeature = me.cloneTextFeature(f);
			changeStyleFunc(f);
			me.layer.getSource().changed();  //ol6 ol5(refresh)
	        me.layer.getSource().dispatchEvent({
				type: "changefeature",
	        	feature: f,
	        	afterFeature: me.cloneTextFeature(f),
	        	beforeFeature: beforeFeature
	        });
		}
	},

	getDrawLayerFeatureByIndex: function(idx) {
		return this.layer.getSource().getFeatures()[idx];
	},

	removePointFeature: function(idx){
		return this.removeFeature("point",idx);
	},

	removeFeature: function(drawKey,idx){
		var feature = this.drawFeatures[drawKey][idx];
		this.layer.removeFeatures([feature]);
		this.drawFeatures[drawKey][idx] = null;
	},

	// コントローラ
	/**
	 * コントローラをol.Mapに追加する
	 * キーがあれば連想配列に保存する
	 * @param {ol.control.Control} control コントローラ
	 * @param {String} key 連想配列のキー
	 */
	addControl: function(control, key) {
		if(typeof key!='undefined'){
			this.controls[key]=control;
		}
		return this.stmap.map.addControl(control);
	},

	setControlActivation: function(control,activation) {
		var me = this;
		control.set("active", activation); // control.setActive(activation) だと、選択Boxの選択状態がクリアされてしまう
		if(activation) { var ret=me.stmap.map.addInteraction(control); me.snapControl.setActive(true); return ret;}
		else {
			if(control==me.getDrawControl(me.activeDrawKey)) {
				me.activeDrawKey = null;
			}
			// 選択コントロール解除の場合に選択状態をクリア
			if(control==me.controls.selectFeature
			   || control==me.controls.selectDragFeature
			   //|| control==me.controls.selectDragFeatureBox
			  ) {
				me.clearFeatureSelection();
			}
			return me.stmap.map.removeInteraction(control);
		}
	},

	// 描画コントローラ
	/**
	 * 描画コントローラを取得する
	 * @param {String} key 描画コントローラキー
	 */
	getDrawControl: function(key){
		return this.controls[key];
	},

	/**
	 * 描画コントローラの有効フラグを取得する
	 * @param {String} key 描画コントローラキー
	 */
	getDrawActivation: function(key){
		var control=this.getDrawControl(key);
		return $.inArray(control, this.stmap.map.getControls())!=-1 && control.getActive();
	},

	/**
	 * 描画コントローラの有効フラグを設定する
	 * @param {String} key 描画コントローラキー
	 * @param {Boolean} activate 有効フラグ
	 */
	setDrawActivation: function(key,activate){
		var control=this.getDrawControl(key);
		return this.setControlActivation(control,activate);
	},

	/**
	 * 描画コントローラを無効にする
	 * @param {String} 描画コントローラキー
	 */
	deactivateDrawControl: function(key){
		return this.setDrawActivation(key,false);
	},

	/**
	 * 現在有効になっているモードがあるならOFFにする
	 */
	deactivateCurrentDrawControl: function(){
		var activeDrawKey = this.activeDrawKey;
		if(activeDrawKey) {
			return this.deactivateDrawControl(activeDrawKey);
		}
	},

	/**
	 * 描画コントローラを有効にする
	 * 一度に有効にできるコントローラは１つだけ。
	 * @param {String} 描画コントローラキー
	 */
	activateDrawControl: function(key){
		// マウスコントロールをすべて解除する
		//this.deactivateMouseControl();
		// 有効にする
		if(key){
			console.log("activate "+key);
			this.setDrawActivation(key,true);
			this.activeDrawKey=key;
			var style = this.getDrawControlStyle(key);
			this.layer.setStyle(style);
			return true;
		}
		return false;
	},

	/**
	 * フィーチャ移動コントローラのactivationを取得します.
	 */
	getDragFeatureControl: function() {
		var me = this;
		var key = "dragFeature";
		var control = me.controls[key];
		if(!control) return null;
		return control;
	},

	/**
	 * フィーチャ移動コントローラのactivationを取得します.
	 */
	getDragFeatureControlActivation: function() {
		var me = this;
		var control = me.getDragFeatureControl();
		if(!control) return false;
		return $.inArray(control, this.stmap.map.getControls())!=-1 && control.getActive();
	},

	/**
	 * フィーチャ移動コントローラの有効無効を指定します.
	 * @type {Boolean} activation 指定がなければ反転
	 */
	setDragFeatureControlActivation: function(activation) {
		var me = this;
		var stmap = me.stmap;
		var key = "dragFeature";
		var control = me.getDragFeatureControl()
		if(!control) return;
		if(typeof activation=="undefined"){
			// 指定がなければ反転する
			activation = !control.getActive();
		}

		if(activation){
			stmap.deactivateMouseControl();
			me.deactivateCurrentDrawControl(); // 描画
			me.setDragFeatureControlActivation(false); // フィーチャ移動
			me.setModifyFeatureControlActivation(false); // フィーチャ編集
			stmap.setNavigationControlActivation(true);
			return me.activateDrawControl(key);
		}
		return me.setControlActivation(control, activation);
	},


	/**
	 * フィーチャ選択コントローラのactivationを取得します.
	 */
	getSelectDragFeatureControl: function() {
		var me = this;
		var key = "selectDragFeature";
		var control = me.controls[key];
		if(!control) return null;
		return control;
	},
	/**
	 * フィーチャ選択コントローラのactivationを取得します.
	 */
	getBoxSelectDragFeatureControl: function() {
		var me = this;
		var key = "selectDragFeatureBox";
		var control = me.controls[key];
		if(!control) return null;
		return control;
	},

	/**
	 * フィーチャ選択コントローラのactivationを取得します.
	 */
	getSelectDragFeatureControlActivation: function() {
		var me = this;
		var control = me.getSelectDragFeatureControl();
		if(!control) return false;
		return $.inArray(control, this.stmap.map.getControls())!=-1 && control.getActive();
	},
	/**
	 * フィーチャ選択コントローラのactivationを取得します.
	 */
	getBoxSelectDragFeatureControlActivation: function() {
		var me = this;
		var control = me.getBoxSelectDragFeatureControl();
		if(!control) return false;
		return $.inArray(control, this.stmap.map.getControls())!=-1 && control.getActive();
	},

	/**
	 * フィーチャ選択コントローラの有効無効を指定します.
	 * @type {Boolean} activation 指定がなければ反転
	 */
	setSelectDragFeatureControlActivation: function(activation) {
		var me = this;
		var stmap = me.stmap;
		var key = "selectDragFeature";
		var control = me.getSelectDragFeatureControl()
		if(!control) return;
		if(typeof activation=="undefined"){
			// 指定がなければ反転する
			activation = !control.getActive();
		}

		if(activation){
			stmap.deactivateMouseControl();
			me.deactivateCurrentDrawControl(); // 描画
			me.setDragFeatureControlActivation(false); // フィーチャ移動
			me.setModifyFeatureControlActivation(false); // フィーチャ編集
			stmap.setNavigationControlActivation(true);
			stmap.toFront(me.layer);
			return me.activateDrawControl(key);
		}
		return me.setControlActivation(control, activation);
	},
	/**
	 * フィーチャ選択コントローラの有効無効を指定します.
	 * @type {Boolean} activation 指定がなければ反転
	 */
	setBoxSelectDragFeatureControlActivation: function(activation) {
		var me = this;
		var stmap = me.stmap;
		var key = "selectDragFeatureBox";
		var control = me.getBoxSelectDragFeatureControl()
		if(!control) return;
		if(typeof activation=="undefined"){
			// 指定がなければ反転する
			activation = !control.getActive();
		}

		if(activation){
			stmap.deactivateMouseControl();
			me.deactivateCurrentDrawControl(); // 描画
			me.setDragFeatureControlActivation(false); // フィーチャ移動
			me.setModifyFeatureControlActivation(false); // フィーチャ編集
			stmap.setNavigationControlActivation(true);
			stmap.toFront(me.layer);
			return me.activateDrawControl(key);
		}
		return me.setControlActivation(control, activation);
	},

	/**
	 * フィーチャ編集
	 */
	setModifyFeatureControlActivation: function(activation) {
		var me = this;
		var stmap = me.stmap;
		var key = "modifyFeature";
		var control = this.controls[key];
		if(!control)return;
		if(typeof activation=="undefined"){
			// 指定がなければ反転する
			activation = !control.getActive();
		}

		if(activation){
			stmap.deactivateMouseControl();
			me.deactivateCurrentDrawControl(); // 描画
			me.setDragFeatureControlActivation(false); // フィーチャ移動
			me.setModifyFeatureControlActivation(false); // フィーチャ編集
			stmap.setNavigationControlActivation(true);


			// 編集コントローラを有効にする
			var ret = me.activateDrawControl(key);


			return ret;
		}

		return me.setControlActivation(control, activation);
	},

	/**
	 * 終了処理
	 */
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

});
