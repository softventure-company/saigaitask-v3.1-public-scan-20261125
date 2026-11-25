/**
 * 描画レイヤ（地物選択関係）
 * @see ecommap : webapps/map/map/widgets/memo/memo.js
 * @requires SaigaiTask/Map/Layer.js
 */
SaigaiTask.Map.Layer.Memo = new SaigaiTask.Class({

	/** 追加時の形状ID 点 */
	POINT : 10,
	/** 追加時の形状ID 線 */
	LINESTRING : 20,
	/** 追加時の形状ID 面 */
	POLYGON : 30,
	/** 追加時の形状ID 文字 */
	TEXT : 40,
	/** 追加時の形状ID 画像 */
	PHOTO : 60,
	/** 追加時の形状ID フォルダ（未使用） */
	GROUP : 100,

	initialize: function(memoLayer) {
		var me = this;
		var stmap = me.stmap;
		var eMap = this.eMap = {
			map: this.stmap.map,
			//getLabelSize: Open Layers.Format.KMLStyleUtil.getLabelSize,
			isFocus: this.stmap.isFocus,
			memoFormat: new ol.format.Memo({ extractStyles: true, view: this.stmap.map.getView() }),
			memoLayer: memoLayer
		};
		this.controls.SELECT = this.controls.selectDragFeature;

		//<span class="ja">初期化</span><span class="en">Initialization</span>
		this.memoFormat = eMap.memoFormat;
		this.FONTTYPE = "bold";
		this.FONTSIZE = 14;
		this.FONTFAMILY = "Helvetica";

		var self = this;

		//<span class="ja">メモレイヤを格納 地図にはonload.jsで追加済み</span><span class="en">Save memo layer    Already inserted onload.js to map</span>
		this.memoLayer = this.eMap.memoLayer;

		//<span class="ja">選択用レイヤ</span><span class="en">Layer for selection</span>
		//this.memoSelectLayer = new Open Layers.Layer.Markers('memoSelect');
		//this.stmap.map.addLayer(this.memoSelectLayer);
		//this.selectIcon = new Open Layers.Icon(stmap.icon.getURL("pointnodeIconURL"), new Open Layers.Size(9,9), new Open Layers.Pixel(-5,-5));

		var source = this.memoLayer.getSource();
		//ジオメトリがないFeatureは削除する
		source.on("addfeature", function(e){ if (!e.feature.getGeometry()) source.removeFeature(feature); });

		this.defaultStyle = new ol.style.Style({
			fill: new ol.style.Fill({color:[255,255,255,0.4]}),
			stroke: new ol.style.Stroke({color:"#0000FF", width:2}),
			image: new ol.style.Icon({src:stmap.icon.getURL("editingIconURL"), size:[19,32], anchor:[0.5,1]}),
			text: new ol.style.Text({font:this.FONTTYPE+" "+this.FONTSIZE+"px "+this.FONTFAMILY, offsetX:0, offsetY:0, padding:[2,2,2,2], textAlign:"left", textBaseline:"top"})
		});
		this.memoLayer.setStyle(this.defaultStyle);

		//<span class="ja">初期状態の色設定 ボタンの色も変更される</span><span class="en">Set color for initialization    Also change the buttons' color</span>
		//this.setFontColor("#0000FF");
		//this.setDrawColor("#0000FF");
		//this.setFillColor("#FFFFFF");
		//this.setIcon('widgets/memo/icons/pin01.png',31,48,-15,-48);
		//this.setFontSize(14);

		var selectDragFeature = me.controls.selectDragFeature;
		selectDragFeature.on(
			"deactivate", function() {
				// 選択を無効にしたら、選択マーカをクリアする
				me.clearFeatureSelection();
			}
		);
		// 地図を移動・拡縮したら、テキスト編集を終了する
		stmap.map.on(
			"moveend", function() {
				if(selectDragFeature.active) {
					$(".memo_text_div textarea").blur();
				}
			}
		);


		me.layer.on({
			"historychange": function(option) {
				if(option.operation=="undo"
					|| option.operation=="redo" ) {
					// undo/redo時に選択マーカをクリアする
					me.clearFeatureSelection();

					// 選択コントロールが有効な場合、選択中にする
					if(me.activeDrawKey=="selectDragFeature") {
						me.getSelectDragFeatureControl().select(option.feature);

						// undo/redo時に選択マーカをリセットする
						me.resetFeatureSelection(me.memoLayer);
					}

				}
			}
		});
	},

	////////////////////////////////////////////////////////////////
	//	<span class="ja">選択</span><span class="en">Selection</span>
	////////////////////////////////////////////////////////////////
	/** 範囲選択 */
	selectBoxFeature : function(e, extent)
	{
		//Shiftキーが押されていなければ選択クリア
		if (!e.mapBrowserEvent.originalEvent.shiftKey) this.controls.SELECT.select();
		// OL6対応：SELECTが無効の場合だとSELECT.selectFeaturesがエラーになるため、mapをセットする
		// SELECTが無効だと、ol.interaction.Transform.prototype.drawSketch_内の getMap() が null となるため。
		this.controls.SELECT.setMap(this.stmap.map); //ol6 呼び出し前にmapをセット
		this.controls.SELECT.selectFeatures(this.memoLayer.getSource().getFeaturesInExtent(extent));
	},

	/*isSelected : function(feature)
	{
		var sf = this.memoLayer.selectedFeatures;
		for (var i=sf.length-1; i>=0; i--) {
			if (sf[i] == feature) return true;
		}
		return false;
	},*/
	/** <span class="ja">SelectFeatureを使わずに選択状態にする</span><span class="en">Set Selection state without using SelectFeature </span> */
	selectFeature : function(feature)
	{
		this.memoLayer.selectedFeatures.push(feature);
		this._featureSelected(feature);
	},

	/** <span class="ja">Featureが選択されたときのスタイルを変更 <br/> 複数選択時は一つづつ呼ばれる</span><span class="en">Change the styles used when Features are selected</span> */
	clearFeatureSelection : function()
	{
		//this.controls.SELECT.select();
		// clear selection on removefeature
		var me = this;
		var control = me.getDrawControl(me.activeDrawKey);
		if(control instanceof ol.interaction.Transform) control.select();
	},

	/** 選択マーカーをリセット
	 * @param layer {ol.layer.Layer} 選択している図形のあるレイヤ */
	/*resetFeatureSelection : function(layer)
	{
		var selected = layer.selectedFeatures;
		if (selected) {
			for (var i=selected.length-1; i>=0; i--) {
				this._featureUnselected(selected[i]);
				this._featureSelected(selected[i]);
			}
		}
	},*/

	/** SelectFeatureControlから呼ばれる
	 * Featureが選択されたときに選択ノードのマーカー表示
	 * 図形の場合も外説矩形にマーカー表示
	 * 複数選択時はfeatureごとに呼ばれる
	 * @param feature 選択されたFeature
	 * @deprecated */
	/*_featureSelected : function(feature, noControl)
	{
	},*/
	/** Featureの選択が解除されたときのスタイルを変更
	 * 複数選択時はfeatureごとに呼ばれる
	 * @param feature 選択解除されたFeature */
	/*_featureUnselected : function(feature, noControl)
	{
		if (this.dragMarker) this.dragMarker.deactivate();
		var markers = this.memoSelectLayer.markers;
		for (var i=markers.length-1; i>=0; i--) {
			if (markers[i].linkid == feature.id) {
				this.memoSelectLayer.removeMarker(markers[i]);
			}
		}
	},*/
	/** 選択マーカーを追加.
	 * マーカーのドラッグイベントもここで定義
	 * @param feature 選択されているFeature マーカーの linkidにfeature.idを格納
	 * @param lonlat マーカーの座標（メルカトルならメートル）
	 * @param icon マーカーに表示するアイコン cloneして別のimgDivにしておく
	 * @param cursor マーカー上のカーソル形状
	 * @deprecated */
	/*_addSelectMarker : function(control, feature, lonlat, icon, cursor)
	{
	},*/

	/** 選択ノードドラッグ開始
	 * @parama marker ドラッグ開始されたマーカー
	 * @deprecated */
	/*_nodeDragStart : function(marker, layer)
	{
	},*/
	/** 選択ノードドラッグ
	 * @parama marker ドラッグ中のマーカー
	 * @deprecated */
	/*_nodeDrag : function(marker, layer)
	{
	},*/
	/** 選択ノードドラッグ完了
	 * @parama marker ドラッグ完了したマーカー
	 * @deprecated */
	/*_nodeDragComplete : function(marker, layer)
	{
	},*/
	/** 開始点と終了店の外接矩形内にfeatureをリサイズ
	 * @param feature リサイズするFeature
	 * @param originGeometry ドラッグ開始時の地図座標範囲 前回のリサイズ時のマウス位置も記録する
	 * @param lonlat マウス位置の地図座標 */
	/*resizeFeature : function(feature, originGeometry, lonlat, layer)
	{
		try {
			var geometry = feature.getGeometry();
			var dx0 = originGeometry.prevLon - originGeometry.x;
			var dy0 = originGeometry.prevLat - originGeometry.y;
			var dx1 = lonlat.lon - originGeometry.x;
			var dy1 = lonlat.lat - originGeometry.y;
			if (dx0 == 0 || dy0 == 0 || dx1 == 0 || dy1 == 0) return;
			originGeometry.prevLon = lonlat.lon;
			originGeometry.prevLat = lonlat.lat;
			var scale = dy1 / dy0;
			var ratio = (dx1 / dx0) / scale;
			//console.log(dx1+" , "+dy1+" , "+dx0+" , "+dy0+" , "+scale+" , "+ratio);
			geometry.resize(scale, originGeometry, ratio);
			layer.drawFeature(feature);
			//Point内の変数に移動前のlonlat格納
		} catch (e) { console.error(e); }
	},*/

	/** 地図画面上でキーが押された時の処理
	 * 選択Featureの移動と削除 */
	_onKeyDown : function(evt)
	{
		var offset = 4 * this.memoLayer.getResolution();
		switch (evt.keyCode) {
		case dojo.keys.LEFT_ARROW:
			this.moveSelectedFeature(-offset, 0); break;
		case dojo.keys.DOWN_ARROW:
			this.moveSelectedFeature(0, -offset); break;
		case dojo.keys.RIGHT_ARROW:
			this.moveSelectedFeature(offset, 0); break;
		case dojo.keys.UP_ARROW:
			this.moveSelectedFeature(0, offset); break;
		case dojo.keys.DELETE:
			//削除 コントロールでマウス下のFeatureもクリア
			this.removeSelectedFeature();
			break;
		}
		//var control = this.controls[this.editMode];
		//if (control.outFeatureByKey) control.outFeatureByKey();
	},

	/** 選択されているFeatureを移動
	 * @param xOffset 横移動量 マイナスが左
	 * @param yOffset 縦移動量 マイナスが上 */
	moveSelectedFeature : function(xOffset, yOffset)
	{
		var me = this;
		var selected = this.memoLayer.selectedFeatures;
		for (var i=selected.length-1; i>=0; i--) {
			var feature = selected[i];
			var geometry = feature.getGeometry();
			if (geometry) {
				var beforeFeature = me.cloneTextFeature(feature);

				geometry.move(xOffset, yOffset);
				this.memoLayer.drawFeature(feature);
				this._featureUnselected(feature);
				this._featureSelected(feature);


				// 地物の移動イベントをトリガーする
				var event = {
					type: "featuremoved",
					feature: feature,
					afterFeature: me.cloneTextFeature(feature),
					beforeFeature: beforeFeature
				};
				me.layer.events.triggerEvent(event.type, event);
			}
		}
	},

	/** <span class="ja">凡例と地図からFeature削除</span><span class="en">Delete Feature from legend and map</span>
	 * @return 選択済が無い場合はtrue */
	removeSelectedFeature : function(force)
	{
		try {
		var features = this.controls.SELECT.getFeatures().getArray();
		//console.log(features);
		if (features.length == 0) return true;

		/*
		if (!confirm(lang.__('Delete selected note?'))) {
			return;
		}
		*/
		for (var i=0; i<features.length; i++) {
			this.memoLayer.getSource().removeFeature(features[i]);
		}
		this.clearFeatureSelection();

		//<span class="ja">リスト更新</span><span class="en">Update list</span>
		if (this.dataGrid) this.showList();

		} catch (e) { console.error(e); }
	},

	////////////////////////////////////////////////////////////////
	//	<span class="ja">メモ編集モード</span><span class="en">Memo editing mode</span>
	preExButton : null,

	/**
	 * @param mode {String} <span class="ja">mode文字列 nullならすべて無効</span><span class="en">"mode" string  If null, disable all</span>
	 * @param mode style 追加指定ボタンでのスタイル指定
	 * @param mode exButton 追加指定ボタン トグル制御用
	 * */
	changeEditControl : function(mode, style, exButton)
	{
		var me = this;
		if(mode=="SELECT") {
			me.setSelectDragFeatureControlActivation(true);
			// テキスト入力モードでは、地図クリック時にポップアップを出さないようにする
			me.stmap.clickHandler.setActive(false);
			// 遅延させて地図クリックを有効に戻す
			// ※遅延させないと、このクリックイベントも拾われてしまうため
			setTimeout(function() {
				me.stmap.clickHandler.active=true;
			}, 500);
		}
		/*
		//<span class="ja">同じなら何もしない</span><span class="en">Do nothing if modes are the same</span>
		if ((this.editMode == mode || !exButton) && exButton && this.preExButton == exButton) {
			//this.editMode = null;
			return;
		}

		try {
		//スタイル指定
		if (style) {
			if (style.icon) this.setIcon(style.icon, style.size[0], style.size[1], style.size[2], style.size[3]);
			if (style.width) this.setLineWidth(style.width);
			if (style.color) this.setDrawColor(style.color);
			if (style.fill) this.setFillColor(style.fill);
			if (style.opacity) this.setFillOpacity(style.opacity);
			if (style.fontcolor) this.setFontColor(style.fontcolor);
			if (style.fontsize) this.setFontSize(style.fontsize);
		}

		//<span class="ja">選択削除</span><span class="en">Clear the selection</span>
		if ((this.editMode=='SELECT' || this.editMode=='SELECTBOX') && (mode == 'SELECT' || mode == 'SELECTBOX')) {
		} else {
			this.clearFeatureSelection();
		}

		for(key in this.controls) {
			this.controls[key].deactivate();

			var button = this.modeButtons[key];
			if (button) button.domNode.className = "toggle_button";
		}
		if (this.preExButton) {
			this.preExButton.domNode.className = "toggle_button";
			this.preExButton = null;
		}

		this.editMode = mode;

		if (mode && this.controls[mode]) {
			this.controls[mode].activate();

			if (exButton) {
				exButton.domNode.className = "toggle_button toggled";
				this.preExButton = exButton;
			}
			else this.modeButtons[mode].domNode.className = "toggle_button toggled";

			//<span class="ja">モードに応じたスタイルに変更</span><span class="en">Change the styles which are suitable to the mode</span>

			var defaultStyle = this.memoLayer.styleMap.styles['default'].defaultStyle;

			switch (mode) {
			case 'SELECT':
			case 'REMOVE':
				//this.setStyleGraphic(defaultStyle, "icons/pointnode.png", 9, 9, -5, -5);
				break;
			case 'LINE':
			case 'POLYGON':
			case 'MODIFY':
			case 'PHOTO':
				this.setStyleGraphic(defaultStyle, "icons/pointnode.png", 9, 9, -5, -5, 1);
				break;
			case 'RESIZE':
				this.setStyleGraphic(defaultStyle, "icons/resize.png", 24, 24, -12, -12, 1);
				break;
			case 'ROTATE':
				this.setStyleGraphic(defaultStyle, "icons/rotate.png", 24, 24, -12, -12, 1);
				break;
			}

			//<span class="ja">メモレイヤが非表示なら表示する</span><span class="en">If the memo layer is invisible, display it</span>
			document.getElementById("memoVisible").set('checked',true);

		}
		} catch (e) { console.error(e); }
		*/
	},

	/** featureの先頭のスタイルを取得 無ければnull */
	getFeatureStyle : function(feature)
	{
		var styleFunction = feature.getStyleFunction();
		if (styleFunction) {
			var styles = styleFunction(feature, 0);
			if (styles && styles.length > 0 && styles[0]) {
				return styles[0];
			}
		}
		return null;
	},
	createPointStyle : function()
	{
		var style = this.defaultStyle.clone();
		style.setStroke(null);
		style.setFill(null);
		style.setText(null);
		style.setImage(new ol.style.Icon({
			src : this.iconInfo.src,
			size : this.iconInfo.size,
			anchor : this.iconInfo.anchor,
			scale: this.iconSize/Math.max(this.iconInfo.size[0],this.iconInfo.size[1])
		}));
		return style;
	},
	createPolygonStyle : function()
	{
		var style = this.defaultStyle.clone();
		style.setImage(null);
		style.setText(null);
		return style;
	},
	createTextStyle : function(text)
	{
		var style = this.defaultStyle.clone();
		style.setImage(null);
		var textStyle = style.getText();
		textStyle.setText(text);
		textStyle.setBackgroundStroke(style.getStroke());
		textStyle.setBackgroundFill(style.getFill());
		textStyle.setPadding([2,2,2,2]);
		return style;
	},

	/** <span class="ja">メモの形状名称を返却</span><span class="en">Return geometry name of the memo</span> */
	getGeomName : function(feature)
	{
		var geom = feature.getGeometry();
		if (!geom) return lang.__('Nothing');
		if (geom.CLASS_NAME.match(/Point$/)) {
			if (this.isText(feature)) return lang.__('Font');
			return lang.__('Point<!--2-->');
		}
		if (geom.CLASS_NAME.match(/LineString$/)) return lang.__('Line');
		if (geom.CLASS_NAME.match(/Polygon$/)) return lang.__('Polygon');
	},

	////////////////////////////////////////////////////////////////
	//	<span class="ja">テキスト編集</span><span class="en">Edit text</span>
	////////////////////////////////////////////////////////////////
	isText : function(feature)
	{
		var styleFunction = feature.getStyleFunction();
		if (styleFunction) {
			var styles = styleFunction(feature, 0);
			if (styles.length == 0) return false;
			if (!styles[0].getText()) return false;
			if (styles[0].getText().getText()) return true;
		}
		return false;
	},
	checkTextEdit : function(feature, e)
	{
		if (!feature) return;
		if (this.isText(feature)) {
			this._startTextEdit(feature, true);
			// dblclickでズームしないようにする
			if(!!e && typeof e.evt.stopPropagation=="function") e.evt.stopPropagation();
			e.propagationStopped = true;
			var doubleClickZoomInteraction = this.stmap.getDoubleClickZoomInteraction();
			doubleClickZoomInteraction.setActive(false);
			setTimeout(function(){doubleClickZoomInteraction.setActive(true);}, 100);
		}
	},
	/** テキスト編集を終了しないフラグ */
	_textNoClose : false,
	_startTextEdit : function(feature, modified)
	{
		var me = this;
		try {
		//<span class="ja">追加時はモード変更</span><span class="en">Change mode when inserting</span>
		if (!modified) this.changeEditControl('SELECT');

		var self = this;

		// テキストエリアで編集時にクリックイベントが地図に行かないようにviewportの外に定義
		var parentDiv = this.eMap.map.getViewport().parentElement;
		var px = this.eMap.map.getPixelFromCoordinate(feature.getGeometry().getCoordinates());

		var div = dojo.create("div", {className:"memo_text_div"});
		div.style.left = px[0]+"px";
		div.style.top = px[1]+"px";

		//文字サイズ連動設定を取得
		var textFixed = false;
		var description = feature.get("description");
		if (description) {
			try {
				var option = dojo.fromJson(description);
				if (option.reso) textFixed = true;
			} catch (e) {}
		}

		//<span class="ja">テキストエリア追加</span><span class="en">Insert textarea element</span>
		var textarea = this.textarea = me.createExtTextArea({
			rows: 1,
			cols: 10,
			trim: true,
			value: modified ? feature.get("name").replace(/\\n/g, "\n") : null,
			div: div
		});
		var textChk = document.createElement("input"); textChk.type="checkbox"; textChk.checked=textFixed;// new dijit.form.CheckBox({checked:textFixed});
		var label = dojo.create("label", {style:"background-color:white; cursor:pointer;"});
		var labelDiv = dojo.create("div");
		var span = dojo.create("span",{innerHTML:lang.__("Resize with map scale"), style:"padding:0 2px;"});
		label.appendChild(textChk);
		label.appendChild(span);
		labelDiv.appendChild(label);
		div.appendChild(labelDiv);
		//クリックで閉じないようにフラグを立てる
		span.onmouseover = function(){ self._textNoClose = true; };
		textChk.onmouseover = span.onmouseover;
		span.onmouseout = function(){ self._textNoClose = false; textarea.focus(); };
		textChk.onmouseout = span.onmouseout;
		// 縮尺更新のチェックボックスを追加
		if(modified && textFixed) {
			var updateChk = document.createElement("input"); updateChk.type="checkbox"; updateChk.checked=false;
			var updateLabel = dojo.create("label", {style:"background-color:white; cursor:pointer;"});
			var updateLabelDiv = dojo.create("div");
			var updateSpan = dojo.create("span",{innerHTML:lang.__("Update scale"), style:"padding:0 2px;"});
			var s=document.createElement("span"); s.innerHTML="("; updateLabel.appendChild(s);
			updateLabel.appendChild(updateSpan);
			updateLabel.appendChild(updateChk);
			var s=document.createElement("span"); s.innerHTML=")"; updateLabel.appendChild(s);
			labelDiv.appendChild(updateLabel);
			div.appendChild(updateLabelDiv);
			updateChk.onmouseover = span.onmouseover;
			updateChk.onmouseout = span.onmouseout;
			updateSpan.onmouseover = span.onmouseover;
			updateSpan.onmouseout = span.onmouseout;
		}

		//テキストからフォーカスが外れたら編集終了
		textarea.onblur = function(){ if (self._textNoClose) return; self._endTextEdit(div, textarea, textChk, feature, modified, updateChk); };
		me.stmap.map.once('singleclick', function(){ textarea.blur(); });

		parentDiv.appendChild(div);
		textarea.focus();

		} catch (e) { console.error(e); }
	},
	_endTextEdit : function(div, textarea, textChk, feature, modified, updateChk)
	{
		var me = this;
		me.historyControl.ignoreSave = true;
		var beforeFeature = me.cloneTextFeature(feature);

		try {
		var parentDiv = this.eMap.map.getViewport().parentElement;
		var label = textarea.value;
		var textFixed = textChk.checked;
		var textFixedUpdate = !!updateChk ? (updateChk.checked||!textFixed) : true;
		//textarea.destroy();
		//textChk.destroy();
		parentDiv.removeChild(div);

		//<span class="ja">空文字なら削除して終了</span><span class="en">Delete the spaces and finish</span>
		if (!label || dojo.trim(label) == "") {
			this.clearFeatureSelection();
			this.memoLayer.getSource().removeFeature(feature);
			return;
		}

		feature.set("name", label);

		if (modified) {
			var style = this.getFeatureStyle(feature);
			style.getText().setText(label);
			//this.memoLayer.eraseFeatures([feature]);
			this._featureModified(feature);
		}
		else {
			var style = this.createTextStyle(label);
			feature.setStyle(this.eMap.memoFormat.createTextStyleFunction(style));
			//<span class="ja">追加前に選択削除</span><span class="en">Remove the selection before inserting</span>
			this._featureAdded(this.TEXT, feature);
		}

		//連動設定
		if(textFixedUpdate) {
			this.setTextZoomOption(feature, false, !textFixed);
		}

		} catch (e) { console.error(e); }

		var afterFeature = me.cloneTextFeature(feature);

		me.historyControl.ignoreSave = false;

		if(me.isTextChanged(beforeFeature, afterFeature)) {
			// 地物の移動イベントをトリガーする
			var event = {
				type: "featuremoved",
				feature: feature,
				afterFeature: afterFeature,
				beforeFeature: beforeFeature
			};
			me.layer.getSource().dispatchEvent(event);
		}
	},

	isTextChanged: function(feature1, feature2) {
		var getTextFixed = function(feature) {
			//文字サイズ連動設定を取得
			var textFixed = false;
			if (feature.get("description")) {
				try {
					var option = dojo.fromJson(feature.get("description"));
					if (option.reso) textFixed = option.reso;
				} catch (e) {}
			}
			return textFixed;
		};
		var getTextLabel = function(feature) {
			var label = null;
			if (feature.get("name")) {
				label = feature.get("name");
			}
			return label;
		};
		if(getTextLabel(feature1)!=getTextLabel(feature2)) return true;
		if(getTextFixed(feature1)!=getTextFixed(feature2)) return true;
		return false;
	},

	cloneTextFeature: function(feature) {
		var clone = null;
		if(!!feature) {
			clone = feature.clone();
			// copy data
			var key = "name"; clone.set(key, feature.get(key));
			var key = "description"; clone.set(key, feature.get(key));
			// copy style
			if(feature.getStyle() instanceof ol.style.Style) {
				clone.setStyle(feature.getStyle().clone());
			}
			else clone.setStyle(feature.getStyle());
			if(typeof feature.getStyle()=="function") {
				clone.baseStyle = (feature.getStyle())(feature)[0].clone();
			}
		}
		return clone;
	},
	copyFeatureStyle: function(from, to) {
		var style = from.getStyle();
		if(style instanceof ol.style.Style) style = style.clone();
		to.setStyle(style);

		if(typeof style=="function") {
			var fromBaseStyle = from.baseStyle;
			if(!fromBaseStyle) return;
			var toBaseStyle = to.getStyle()(to)[0];
			if(!!fromBaseStyle.getGeometry()) toBaseStyle.setGeometry(fromBaseStyle.getGeometry().clone());
			if(!!fromBaseStyle.getFill()) toBaseStyle.setFill(fromBaseStyle.getFill().clone());
			if(!!fromBaseStyle.getImage()) toBaseStyle.setImage(fromBaseStyle.getImage().clone());
			if(!!fromBaseStyle.getStroke()) toBaseStyle.setStroke(fromBaseStyle.getStroke().clone());
			if(!!fromBaseStyle.getText()) toBaseStyle.setText(fromBaseStyle.getText().clone());
			if(!!fromBaseStyle.getZIndex()) toBaseStyle.setZIndex(fromBaseStyle.getZIndex());
		}
	},
	copyFeatureAttribute: function(from, to) {
		var keys = ["name", "description"]
		for(var idx in keys) {
			var key = keys[idx];
			to.set(key, from.get(key));
		}
	},

	createExtTextArea: function(option) {
		/*
		var textarea = document.createElement("textarea");
		if(option.value!=null) textarea.value = option.value;
		option.div.append(textarea);
		*/
		var exTextarea = Ext.create("Ext.form.field.TextArea", {
			//grow: true, // automatically grow and shrink to its content
			//rows: option.rows,
			//cols: option.cols,
			//resizable: true,
			renderTo: option.div,
			value: option.value
		});
		var textarea = exTextarea.inputEl.dom;
		var basic = Ext.create('Ext.create', 'Ext.resizer.Resizer', {
	        target: exTextarea.inputEl,
	        width: 200,
	        height: 100,
	        minWidth:50,
	        minHeight:20
		});

		return textarea;
	},

	/*setLabelBackground : function(feature)
	{
		var fontSize = parseInt(feature.style.fontSize);
		if (!fontSize) try { feature.style.fontSize.replace(/px$/,""); } catch (e) {};
		if (!fontSize) this.kmlFormat.FONTSIZE;
		var size = this.eMap.getLabelSize(feature.attributes.name.replace(/\\n/g, "<br/>"), fontSize, feature.style.fontWeight);
		this.setStyleGraphic(feature.style, null, size.w, size.h, 0, 0);
	},*/

	////////////////////////////////////////////////////////////////
	//	<span class="ja">追加 削除 変更</span><span class="en">Insert  Delete  Change</span>
	////////////////////////////////////////////////////////////////
	/** <span class="ja">凡例と地図のFeatureが追加された時の処理 <br/> (作図コントロールでmemoLayerには追加されている)</span><span class="en">Processing when legend and map's features are inserted</span>
	 * @param type <span class="ja">ジオメトリ形状のタイプ</span><span class="en">Type of geometry shapes</span>
	 * @param feature <span class="ja">追加されたol.Feature</span><span class="en">The inserted ol.Feature</span> */
	_featureAdded : function(type, feature)
	{
		console.log(feature);

		//<span class="ja">地図のメモレイヤにフィーチャ追加</span><span class="en">Insert feature into map's memo layer</span>
		//feature.fid = fid;
		feature.set("description", "{created:"+new Date().getTime()+"}");

		//<span class="ja">デフォルトスタイルをFeatureのスタイルにコピー</span><span class="en">Copy default styles to Feature's styles</span>
		//デフォルトスタイルをFeatureのスタイルにコピー
		/*if (type != this.PHOTO) {
			var defaultStyle = this.memoLayer.styleMap.styles['default'].defaultStyle;
			feature.style = dojo.clone(defaultStyle);
		}*/
		//feature.style.memo = true; //メモFeatureフラグ設定

		//<span class="ja">個別スタイルを調整</span><span class="en">Adjust the styles individually</span>
		switch (type) {
		case this.POINT:
			var size = this.iconInfo.size;
			var anchor = this.iconInfo.anchor;
			//選択済のアイコンサイズで追加
			if (this.iconSize > 0) {
				var scale = this.iconSize/Math.max(size[0], size[1]);
			}
			feature.setStyle(this.createPointStyle());
			//KML出力用のscaleをstyle.graphicScaleに設定
			//this._adjustIconScale(this.iconStyle);
			//this.memoLayer.drawFeature(feature);
			break;
		case this.PHOTO:
			//this.memoLayer.drawFeature(feature);
			break;
		case this.TEXT:
			//<span class="ja">改行がXMLでは消えるので "\\n" に変更</span><span class="en">Because the breakline characters in XML are ignored, convert them to "\\n"</span>
			//feature.getProperties().properties.name = feature.getProperties().properties.name.replace(/\n/g, "\\n");
			//<span class="ja">選択用の背景</span><span class="en">Background of the selection</span>
			//this.setLabelBackground(feature);
			//feature.style.label = feature.getProperties().properties.name;
			//feature.style.strokeWidth = 1;//<span class="ja">線幅は最初は１</span><span class="en">Set initialized stroke width to 1</span>
			//this.memoLayer.drawFeature(feature);
			break;
		case this.LINESTRING:
		case this.FREELINE:
		case this.POLYGON:
			feature.setStyle(this.createPolygonStyle());
			break;
		}

		//最前面に表示
		this.setMaxZIndex(feature);

		//再描画
		this.memoLayer.getSource().changed(); //ol6 ol5(refresh)

		//<span class="ja">追加中のFeatureに設定</span><span class="en">Set to adding Feature</span>
		this.addingFeature = feature;

		//<span class="ja">モード変更</span><span class="en">Change mode</span>
		//this.changeEditControl('SELECT');

		//this.clearFeatureSelection();
		//this.selectFeature(feature);

		//<span class="ja">リスト更新</span><span class="en">Update the list</span>
		if (this.dataGrid) this.showList();
	},

	/** <span class="ja">フィーチャ変更時に呼び出し</span><span class="en">Call this function when modifying feature</span>
	 * @param <span class="ja">変更されたol.Feature </span><span class="en">The modified ol.Feature</span>*/
	_featureModified : function(feature)
	{
		var json = {};
		try { json = dojo.fromJson(feature.get("description")); } catch (e) {}
		json.modified = new Date().getTime();
		feature.set("description",  dojo.toJson(json));
		//<span class="ja">リスト更新</span><span class="en">Update list</span>
		if (this.dataGrid) this.showList();
	},

	/** 選択中のフィーチャの更新情報を設定し図形一覧も更新
	 *  フィーチャ変更時に呼び出し
	 * @param 変更されたol.Feature */
	_selectedFeaturesModified : function()
	{
		var selected = this.selectedFeatures.getArray();
		for (var i=selected.length-1; i>=0; i--) {
			this._featureModified(selected[i], true);
		}
		//リスト更新
		if (this.dataGrid) this.showList();
	},


	////////////////////////////////////////////////////////////////
	//	<span class="ja">スタイル</span><span class="en">Style</span>
	////////////////////////////////////////////////////////////////
	/** <span class="ja">最前面または最背面に移動</span><span class="en">Move to top or bottom</span> */
	changeOrderToEnds :function(toTop)
	{
		try {
			var features = this.memoLayer.getSource().getFeatures();
			var styles = [];
			for (var i=0; i<features.length; i++) {
				styles.push(this.getFeatureStyle(features[i]));
			}
			var selectedFeatures = this.controls.SELECT.getFeatures().getArray();
			var selectedStyles = [];
			for (var i=0; i<selectedFeatures.length; i++) {
				selectedStyles.push(this.getFeatureStyle(selectedFeatures[i]));
			}
			//小さい順に並び替え
			styles.sort(function(a,b){
				var z1 = a.getZIndex();
				var z2 = b.getZIndex();
				return (z1||0) - (z2||0);
			});
			selectedStyles.sort(function(a,b){
				var z1 = a.getZIndex();
				var z2 = b.getZIndex();
				return (z1||0) - (z2||0);
			});
			if (toTop) {
				//zIndex変更 0～
				for (var i=0; i<styles.length; i++) {
					styles[i].setZIndex(i);
				}
				//zIndex変更 feature数より大きい値を再設定
				for (var i=0; i<selectedStyles.length; i++) {
					selectedStyles[i].setZIndex(i+styles.length+1);
				}
			} else {
				//zIndex変更 選択数より大きい数字
				for (var i=0; i<styles.length; i++) {
					styles[i].setZIndex(i+selectedStyles.length);
				}
				//zIndex変更 0～
				for (var i=0; i<selectedStyles.length; i++) {
					selectedStyles[i].setZIndex(i);
				}
			}

			//<span class="ja">再描画</span><span class="en">Redraw</span>
			this.memoLayer.getSource().changed(); //ol6 ol5(refresh)
		} catch (e) { console.error(e); }
	},
	/** 追加したFeatureを最前面に設定する */
	setMaxZIndex : function(feature)
	{
		var zmax = 0;
		var features = this.memoLayer.getSource().getFeatures();
		for (var i=0; i<features.length; i++) {
			var style = this.getFeatureStyle(features[i]);
			if (style && style.getZIndex() > zmax) zmax = style.getZIndex();
		}
		var style = this.getFeatureStyle(feature);
		if (!style) {
			style = new ol.style.Style();
			feature.setStyle(style);
		}
		style.setZIndex(zmax+1);
	},

	/** <span class="ja">図形種別変更 </span><span class="en">Set shape type</span>*/
	setShapeType : function(mode, iconClass)
	{
		this.shapeType = mode;
		document.getElementById('memoSHAPE').iconNode.className = "dijitReset dijitInline "+iconClass;
		this.changeEditControl(mode);
	},

	toRGBA : function(color, opacity)
	{
		if (opacity === undefined || opacity === null) opacity = 1;
		var rgba;
		if (!color || color.length < 4) {
			value = alpha + '000000';
		} else if (color.length < 7) {
			//#FFF
			var r = color.slice(1, 2);
			var g = color.slice(2, 3);
			var b = color.slice(3, 4);
			rgba = [parseInt(r+r,16), parseInt(g+g,16), parseInt(b+b,16), opacity];
		} else {
			//#FFFFFF
			var r = color.slice(1, 3);
			var g = color.slice(3, 5);
			var b = color.slice(5, 7);
			rgba = [parseInt(r,16), parseInt(g,16), parseInt(b,16), opacity];
		}
		return rgba;
	},

	/** <span class="ja">アイコン変更</span><span class="en">Set icon</span> */
	setIcon : function(iconURL, w, h, x, y)
	{
		//<span class="ja">アイコンスタイル設定</span><span class="en">Set icon styles</span>
		this.iconStyle = {externalGraphic:iconURL, graphicWidth:w, graphicHeight:h, graphicXOffset:x, graphicYOffset: y};

		//<span class="ja">選択済みのFeatureの色を設定</span><span class="en">Set color for the Features which are already selected</span>
		var features = this.memoLayer.selectedFeatures;
		for (var i in features) {
			var feature = features[i];
			var style = feature.style;
			//点のみ
			if (feature.getGeometry().CLASS_NAME.match(/Point$/)) {
				if (!this.isText(feature) && !this.isPhoto(feature)) {
					var scale = 1;
					if (style.externalGraphic) {
						//変更前のサイズ
						var size = Math.max(style.graphicWidth, style.graphicHeight);
						//アイコン変更＋サイズ変更
						var scale = size/Math.max(w, h);
					}
					style.externalGraphic = iconURL;
					style.graphicWidth = w*scale;
					style.graphicHeight = h*scale;
					style.graphicXOffset = x*scale;
					style.graphicYOffset = y*scale;
					this.memoLayer.drawFeature(features[i]);
					this._adjustIconScale(style);
				}
			}
		}

		/*
		//var iconUrl = "url("+iconFile.replace(/\.png$/, "_s.png")+")";
		var url = "url("+iconURL+")";
		document.getElementById('memoIcon').iconNode.style.backgroundImage = url;
		document.getElementById('memoPOINT').iconNode.style.backgroundImage = url;
		document.getElementById('memoIconList').onCancel();
		*/
	},

	/** アイコンサイズ変更
	 * @param size アイコンサイズ */
	setIconSize : function(size)
	{
		if (size > 0) {
		//追加時のアイコンサイズ
		this.iconSize = size;

		//選択済みのFeatureの文字サイズを設定
		var features = this.memoLayer.selectedFeatures;
		for (var i=0; i<features.length; i++) {
			//点のみアイコンサイズ変更
			if (features[i].getGeometry().CLASS_NAME.match(/Point$/)) {
				var style = features[i].style;
				if (style.externalGraphic) {
					//変更前アイコンサイズ
					var scale = size/Math.max(style.graphicWidth, style.graphicHeight);
					console.log(scale);
					style.graphicWidth *= scale;
					style.graphicHeight *= scale;
					style.graphicXOffset *= scale;
					style.graphicYOffset *= scale;
					style.graphicScale *= scale;
				} else {
					style.pointRadius = size;
				}
				this.memoLayer.drawFeature(features[i]);
			}
		}
		//var icon = dojo.byId('memoIconSize').firstChild;
		//icon.className = icon.className.replace(/iconSize\d+/, "iconSize"+size);
		}
	},

	/** KML出力用のアイコンのscaleをstyle.graphicScaleに設定 */
	_adjustIconScale : function(style)
	{
		var img = new Image();
		img.onload = function() {
			style.graphicScale = Math.max(style.graphicWidth)/this.width;
		};
		img.src = style.externalGraphic;
		if (img.width) {
			style.graphicScale = Math.max(style.graphicWidth)/img.width;
		}
	},

	/**
	 * @since SaigaiTask-2.2
	 */
/*
	setSelectedFeatureStyle: function(changeStyleFunc) {
		var me = this;
		var memoLayer = me.memoLayer;
		var features = memoLayer.selectedFeatures;
		for (var i=0; i<features.length; i++) {
			var f = features[i];
			var beforeFeature = me.cloneTextFeature(f);
			changeStyleFunc(f);
			memoLayer.drawFeature(f);
	        me.layer.getSource().dispatchEvent("changefeature", {
	        	type: "changefeature",
	        	feature: f,
	        	afterFeature: me.cloneTextFeature(f),
	        	beforeFeature: beforeFeature
	        });
		}
	},
*/

	/** <span class="ja">文字色変更</span><span class="en">Change text color</span>
	 * @param color <span class="ja">#RRGGBB 形式の文字列</span><span class="en">String in #RRGGBB format</span> */
	setFontColor : function(color)
	{
		//<span class="ja">デフォルトに設定</span><span class="en">Set default value</span>
		var rgba = this.toRGBA(color);
		this.defaultStyle.getText().getFill().setColor(rgba);

		//<span class="ja">選択済みのFeatureの色を設定</span><span class="en">Set color for the Features which are already selected</span>
		var features = this.controls.SELECT.getFeatures().getArray();
		for (var i=0; i<features.length; i++) {
			var style = this.getFeatureStyle(features[i]);
			style.getText().getFill().setColor(rgba);
		}
		this.memoLayer.getSource().changed(); //ol6 ol5(refresh)
		//document.getElementById('memoFontColor').iconNode.style.backgroundColor = color;
	},
	/** <span class="ja">線色変更</span><span class="en">Change stroke color</span>
	 * @param color <span class="ja">#RRGGBB 形式の文字列</span><span class="en">String in #RRGGBB format</span> */
	/** <span class="ja">線色変更</span><span class="en">Change stroke color</span>
	 * @param color <span class="ja">#RRGGBB 形式の文字列</span><span class="en">String in #RRGGBB format</span> */
	setDrawColor : function(color)
	{
		//<span class="ja">デフォルトに設定</span><span class="en">Set default value</span>
		var pre = this.defaultStyle.getStroke().getColor();
		var rgba = this.toRGBA(color, pre.length>3?pre[3]:null);
		this.defaultStyle.getStroke().setColor(rgba);

		//<span class="ja">選択済みのFeatureの色を設定</span><span class="en">Set color for the Features which are already selected</span>
		var features = this.controls.SELECT.getFeatures().getArray();
		for (var i=0; i<features.length; i++) {
			var style = this.getFeatureStyle(features[i]);
			style.getStroke().setColor([rgba[0],rgba[1],rgba[2],rgba[3]]); //clone
		}
		this.memoLayer.getSource().changed(); //ol6 ol5(refresh)
		//document.getElementById('memoDrawColor').iconNode.style.backgroundColor = color;
	},
	/** <span class="ja">線幅変更</span><span class="en">Change stroke width</span>
	 * @param width <span class="ja">0～10の整数</span><span class="en">Integer in 0～10</span> */
	setLineWidth : function(width)
	{
		//<span class="ja">デフォルトに設定</span><span class="en">Set default value</span>
		this.defaultStyle.getStroke().setWidth(width);

		//<span class="ja">選択済みのFeatureの色を設定</span><span class="en">Set color for the Features which are already selected</span>
		var features = this.controls.SELECT.getFeatures().getArray();
		for (var i=0; i<features.length; i++) {
			var style = this.getFeatureStyle(features[i]);
			style.getStroke().setWidth(width); //clone
		}
		this.memoLayer.getSource().changed(); //ol6 ol5(refresh)
		//var icon = dojo.byId('memoLineWidth').firstChild;
		//icon.className = icon.className.replace(/lineWidth\d+/, "lineWidth"+Math.min(10, width));
	},
	/** <span class="ja">面の色変更</span><span class="en">Change area color</span>
	 * @param color <span class="ja">#RRGGBB 形式の文字列</span><span class="en">String in #RRGGBB format</span> */
	setFillColor : function(color)
	{
		//<span class="ja">デフォルトに設定</span><span class="en">Set default value</span>
		var pre = this.defaultStyle.getFill().getColor();
		var rgba = this.toRGBA(color, pre.length>3?pre[3]:null);
		this.defaultStyle.getFill().setColor(rgba);

		//<span class="ja">選択済みのFeatureの色を設定</span><span class="en">Set color for the Features which are already selected</span>
		var features = this.controls.SELECT.getFeatures().getArray();
		for (var i=0; i<features.length; i++) {
			var style = this.getFeatureStyle(features[i]);
			style.getFill().setColor([rgba[0],rgba[1],rgba[2],rgba[3]]); //clone
		}
		this.memoLayer.getSource().changed(); //ol6 ol5(refresh)
		//dojo.byId('memoFillColor').firstChild.style.backgroundColor = color;
	},
	/** <span class="ja">塗潰し不透明度</span><span class="en">Set fill opacity</span>
	 * @param opacity 0.0～1.0 */
	setFillOpacity : function(opacity)
	{
		//<span class="ja">デフォルトに設定</span><span class="en">Set default value</span>
		var color = this.defaultStyle.getFill().getColor();
		color[3] = opacity;
		this.defaultStyle.getFill().setColor(color);

		//<span class="ja">選択済みのFeatureの色を設定</span><span class="en">Set color for the Features which are already selected</span>
		var features = this.controls.SELECT.getFeatures().getArray();
		for (var i=0; i<features.length; i++) {
			var style = this.getFeatureStyle(features[i]);
			var color = style.getFill().getColor();
			color[3] = opacity;
			style.getFill().setColor(color);
		}
		this.memoLayer.getSource().changed(); //ol6 ol5(refresh)
	},
	/** <span class="ja">線幅変更</span><span class="en">Change stroke width</span>
	 * @param width <span class="ja">0～10の整数</span><span class="en">Integer in 0～10</span> */
	setFontSize : function(size)
	{
		var font = this.FONTTYPE+" "+size+"px "+this.FONTFAMILY;
		//<span class="ja">デフォルトに設定</span><span class="en">Set default value</span>
		this.defaultStyle.getText().setFont(font);

		//<span class="ja">選択済みのFeatureの文字サイズを設定</span><span class="en">Set font size for the Features which are already selected</span>
		var features = this.controls.SELECT.getFeatures().getArray();
		for (var i=0; i<features.length; i++) {
			var f = features[i];
			if (f.get("name")) {
				var style = this.getFeatureStyle(f);
				style.getText().setFont(font);
				/*if (f.get("description")) {
					this.setTextZoomOption(f, true);
				}*/
			}
		}
		this.memoLayer.getSource().changed(); //ol6 ol5(refresh)
		//var icon = dojo.byId('memoFontSize').firstChild;
		//icon.className = icon.className.replace(/fontSize\d+/, "fontSize"+size);
	},
	/** テキストサイズ連動のオプションをdescriptionに設定 */
	setTextZoomOption : function(feature, update, remove)
	{
		try {
		var option = {};
		try { option = dojo.fromJson(feature.get("description")); } catch (e) {}
		//基準解像度設定
		if (update) {
			//設定されている場合は解像度更新
			if (option.reso) option.reso = this.memoLayer.getResolution();
		} else {
			//有効と無効を切り替える
			if (remove) {
				if (option.reso) delete option.reso;
			} else {
				option.reso = this.eMap.map.getView().getResolution();
			}
		}
		feature.set("description", dojo.toJson(option));
		feature.option = option; //getStyle内で利用する
		} catch (e) { console.error(e); }
	},

	/** <span class="ja">凡例名称と地図のFeatureスタイルを更新</span><span class="en">Update styles of legend name and map's Feature</span> */
	updateStyle : function(type, feature, form)
	{
		//<span class="ja">地図のメモレイヤのフィーチャ更新</span><span class="en">Change feature of map's memo layer</span>


		this.changeEditControl(null);

		//<span class="ja">KMLに保存</span><span class="en">Save to KML</span>

	},

	handleTransform: function(e) {
		var me = this;

		//type: select | rotatestart | rotating | rotateend | translatestart | translating | translateend | scalestart | scaling | scaleend
		var type = e.type;

		switch(type) {
		case "rotatestart":
		case "translatestart":
		case "scalestart":
			me.historyControl.ignoreSave = true;
			break;
		case "rotateend":
		case "translateend":
		case "scaleend":
			me.historyControl.ignoreSave = false;

			//feature:
			var features = e.features.getArray(); //ol6
			//oldgeom:
			var oldgeoms = e.oldgeoms;
			for(var idx in features) {
				var feature = features[idx];
				var oldgeom = oldgeoms[idx];
				var beforeFeature = feature.clone();
				beforeFeature.setGeometry(oldgeom);

				// 地物の移動イベントをトリガーする
				var event = {
					type: "featuremoved",
					feature: feature,
					afterFeature: me.cloneTextFeature(feature),
					beforeFeature: beforeFeature
				};
				me.layer.getSource().dispatchEvent(event);
			}
			break;
		}

	},

	CLASS_NAME: "SaigaiTask.Map.Layer.Memo"
});
