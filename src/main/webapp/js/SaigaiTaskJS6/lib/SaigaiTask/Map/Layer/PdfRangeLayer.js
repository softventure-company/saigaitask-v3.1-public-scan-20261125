/**
 * PDF Range Layer
 * @requires SaigaiTask/Map/Layer.js
 */
SaigaiTask.Map.Layer.PdfRangeLayer = new SaigaiTask.Class(ol.layer.Vector, {

	/**
	 * @type {SaigaiTask.Map.view.PrintPreviewWindow}
	 */
	printPreviewWindow: null,

	/** <span class="ja">印刷範囲表示レイヤ</span><span class="ja">Layer to display print area</span> */
	pdfRangeLayer : null,

	/** <span class="ja">印刷範囲形状</span><span class="en">Print range shape</span> */
	printFeature : null,

	/** <span class="ja">用紙縦横比</span><span class="en"></span> */
	paperRate : {'a':0.7073171, 'b':0.7074176},

	/** 用紙サイズmm a,bの[長辺,短辺] */
	paperSize : {
		'a0':[1189,841],'a1':[841,594],'a2':[594,420],'a3':[420,297],'a4':[297,210],'a5':[210,148],'a6':[148,105],'a7':[105,74],
		'b0':[1456,1030],'b1':[1030,728],'b2':[728,515],'b3':[515,364],'b4':[364,257],'b5':[257,182],'b6':[182,128],'b7':[128,91]
	},
	/** PdfServletで設定されているデフォルトのマージン Left,Right,Top,Bottom */
	defaultMargin : [5,5,5,5],
	/** ヘッダ出力時の余白 pt→mmのため/2.85 */
	headerHeight : 16/2.85,
	/** フッタ出力時の余白 pt→mmのため/2.85 */
	footerHeight : 18/2.85,
	/** インデックス表示時の下と右のマージン */
	indexMargin : 5,

	/** 印刷範囲用ノードレイヤ **/
	printRangeNodeLayer : null,
	/** 印刷範囲用ノード **/
	printRangeNode : null,
	/** 印刷範囲用ノードマーカー **/
	printRangeNodeMaker : [],
	/** 印刷範囲用ノードドラッグイベント **/
	dragNodeMarker : null,
	/** 画像範囲用ノードドラッグイベント **/
	dragImageNodeMarker : null,
	/** **/
	dragEvent : "",
	/**  **/
	resizeOrigin : null,

	/** 印刷設定一覧ダイアログ */
	rangeListDialog: null,
	/** 印刷設定保存ダイアログ */
	rangeSaveDialog: null,

	initialize: function(printPreviewWindow) {
		var me = this, self = this, layer=this;
		me.printPreviewWindow = printPreviewWindow;
	},

	initLayer: function() {
		var me = this, self = this, layer=this;
		var printPreviewWindow = me.printPreviewWindow;
		var stmap = printPreviewWindow.stmap;
		var map = stmap.map;

		if (!self.pdfRangeLayer) {
			me.pdfRangeLayer = this;

			var name = "PdfRangeLayer";
			this._super({ source:new ol.source.Vector() });

			map.addLayer(layer);

			// スタイルを赤枠にする
			layer.setStyle(
				new ol.style.Style({
					fill: new ol.style.Fill({ color: "#FFFFFF", opacity: 0.25 }),
					stroke: new ol.style.Stroke({ color: "#FF0000", opacity: 1, width: 2 })
				})
			);
		}

		if (!this.printRangeNodeLayer){
			this.printRangeNodeLayer = new ol.layer.Vector({ source:new ol.source.Vector() });
			this.printRangeNode = new ol.style.Icon({ src:stmap.icon.getURL("pointnodeIconURL"), size:[9,9]});
			this.printRangeNodeLayer.setStyle(
				new ol.style.Style({ image: this.printRangeNode })
			);
			map.addLayer(self.printRangeNodeLayer);
		}

	},

	onHideDialog : function()
	{
		//範囲レイヤ非表示
		this.pdfRangeLayer.setVisible(false);
		this.printRangeNodeLayer.setVisible(false);

		//<span class="ja">範囲クリア</span>
		//<span class="en">Clear the range</span>
		if (this.printFeature) this.pdfRangeLayer.getSource().removeFeature(this.printFeature);
		if (this.printFeatureInner != null){
			for (var i = 0; i < this.printFeatureInner.length; i++){
				this.pdfRangeLayer.getSource().removeFeature(this.printFeatureInner[i]);
			}
		}
		this.printFeature = null;

		// ノードマーカーの削除
		this.printPreviewWindow.stmap.map.removeInteraction(this.dragNodeMarker);
		this.printPreviewWindow.stmap.map.removeInteraction(this.dragImageNodeMarker);
		if (this.printRangeNodeMaker.length){
			this.printRangeNodeLayer.getSource().refresh(); //ol6 ol5(clear)
		}
		this.printRangeNodeMarker = [];
	},


	/** 縮尺と用紙サイズから範囲を自動変更する */
	setScaleRange : function(inputScale)
	{
		var me = this, self = this, layer=this;
		var printPreviewWindow = me.printPreviewWindow;
		var stmap = printPreviewWindow.stmap;
		var map = stmap.map;

		var bounds = this.printFeature.getGeometry().getExtent();
		if(!bounds) {
			this.showPrintRange();
			bounds = this.printFeature.getGeometry().getExtent();
		}
		var scale = this.getRangeScale(bounds);

		if (inputScale >= 100) {
			//指定スケールに合せて範囲を拡大縮小する
			bounds = me.scaleBounds(bounds, inputScale/scale);
			//誤差修正のため再度scaleを取得して範囲修正
			scale = this.getRangeScale(bounds);
			if (inputScale != scale) bounds = me.scaleBounds(bounds, inputScale/scale);
			//地図拡大
			map.getView().fit(bounds);
			//範囲表示
			me.moveFeatureStart(); // ノード削除
			this.showPrintRange(bounds);
			me.moveFeatureEnd(); // ノード表示
		}
	},
	/** 範囲と用紙サイズから縮尺を取得 */
	getRangeScale : function(bounds)
	{
		var me = this, self = this, layer=this;
		var printPreviewWindow = me.printPreviewWindow;
		var stmap = printPreviewWindow.stmap;
		var map = stmap.map;
		var mapProj = map.getView().getProjection();
		var values = me.printPreviewWindow.getValues();

		var pageSize = values.pagesize;
		var cols = values.cols;
		var rows = values.rows;
		var yoko = values.rotate=="1";
		var margin = this.defaultMargin[0]+this.defaultMargin[1]; //左右のマージン PdfServlertのデフォルト値
		var noframe = values.noframe=="1";
		if (noframe) {
			margin = 0;
        } else if("mapml" in values) {
            margin = 0;
            margin += parseFloat(values.mapml);
            margin += parseFloat(values.mapmr);
        }			

		//インデックス
		var index_enabled = values.index_enabled=="1";
		if (index_enabled) {
			margin += this.indexMargin; //右
		}

		//印刷幅mm
		var printW = (this.paperSize[pageSize][yoko?0:1]-margin) * cols;

		//範囲の幅(m)を取得
		var lonLatPt = this.transformToLonLat(new ol.geom.Point([(bounds[2]+bounds[0])/2, (bounds[1]+bounds[3])/2]));
		var utmProj = ol.proj.get('EPSG:'+this.getUTMEpsg(lonLatPt.getFirstCoordinate()[0], lonLatPt.getFirstCoordinate()[1]));
		var left = new ol.geom.Point([bounds[0], (bounds[1]+bounds[3])/2]).transform(mapProj, utmProj);
		var right = new ol.geom.Point([bounds[2], (bounds[1]+bounds[3])/2]).transform(mapProj, utmProj);
		var rangeW = Math.sqrt((right.getFirstCoordinate()[0]-left.getFirstCoordinate()[0])*(right.getFirstCoordinate()[0]-left.getFirstCoordinate()[0])+(right.getFirstCoordinate()[1]-left.getFirstCoordinate()[1])*(right.getFirstCoordinate()[1]-left.getFirstCoordinate()[1]));
		return (rangeW*1000.0)/printW;
	},
	scaleBounds: function(bounds, scale) {
		var geom = ol.geom.Polygon.fromExtent(bounds);
		geom.scale(scale);
		return geom.getExtent();
	},
	showPrintRange: function(bbox) {
		var me = this;
		me.initLayer();

		var map = this.printPreviewWindow.stmap.map;
		try {
			//<span class="ja">範囲指定がなければ表示範囲</span>
			//<span class="en">If the range is not specified, display range</span>
			if (!bbox) bbox = map.getView().calculateExtent();
			if (this.printFeature) this.pdfRangeLayer.getSource().removeFeature(this.printFeature);
			var points = (function(bbox){return [[bbox[0],bbox[1]],[bbox[0],bbox[3]],[bbox[2],bbox[3]],[bbox[2],bbox[1]],[bbox[0],bbox[1]]];})(this.getPageRange(bbox));
			this.printFeature = new ol.Feature({geometry: new ol.geom.LineString(points),
				style: new ol.style.Style({ cursor:'pointer', stroke:new ol.style.Stroke({color:"#FF0000", opacity:0.7, width:4}) }) });
			this.getSource().addFeature(this.printFeature);

			//一番上のレイヤにする
			this.moveToFrontLayer(this.pdfRangeLayer);
			this.pdfRangeLayer.setVisible(true);

		} catch (e) { console.error(e); }
	},

	/**　選択ノード設定
	 * @param feature
	 */
	setPrintRangeNode : function(feature)
	{
		var bounds = feature.getGeometry().getExtent();
		this.printRangeNodeLayer.getSource().refresh(); //ol6 ol5(clear)
		var lonLat = [];
		var tag = {}

		// 上
		lonLat[0] = bounds[0] + ((bounds[2] - bounds[0])/2);
		lonLat[1] = bounds[3];
		tag = {math : 'y', pos : 't'};
		this.addPrintRangeNode(feature, lonLat, this.printRangeNode.clone(), 'n-resize' ,tag);
		// 下
		lonLat[0] = bounds[0] + ((bounds[2] - bounds[0])/2);
		lonLat[1] = bounds[1];
		tag = {math : 'y', pos : 'b'};
		this.addPrintRangeNode(feature, lonLat, this.printRangeNode.clone(), 's-resize' ,tag);
		// 左
		lonLat[0] = bounds[0];
		lonLat[1] = bounds[3] + ((bounds[1] - bounds[3])/2);
		tag = {math : 'x', pos : 'l'};
		this.addPrintRangeNode(feature, lonLat, this.printRangeNode.clone(), 'w-resize' ,tag);
		// 右
		lonLat[0] = bounds[2];
		lonLat[1] = bounds[3] + ((bounds[1] - bounds[3])/2);
		tag = {math : 'x', pos : 'r'};
		this.addPrintRangeNode(feature, lonLat, this.printRangeNode.clone(), 'e-resize' ,tag);
		// 左上
		lonLat[0] = bounds[0];
		lonLat[1] = bounds[3];
		tag = {math : 'xy', pos : 'tl'};
		this.addPrintRangeNode(feature, lonLat, this.printRangeNode.clone(), 'nw-resize' ,tag);
		// 右上
		lonLat[0] = bounds[2];
		lonLat[1] = bounds[3];
		tag = {math : 'xy', pos : 'tr'};
		this.addPrintRangeNode(feature, lonLat, this.printRangeNode.clone(), 'ne-resize' ,tag);
		// 左下
		lonLat[0] = bounds[0];
		lonLat[1] = bounds[1];
		tag = {math : 'xy', pos : 'bl'};
		this.addPrintRangeNode(feature, lonLat, this.printRangeNode.clone(), 'sw-resize' ,tag);
		// 右下
		lonLat[0] = bounds[2];
		lonLat[1] = bounds[1];
		tag = {math : 'xy', pos : 'br'};
		this.addPrintRangeNode(feature, lonLat, this.printRangeNode.clone(), 'se-resize' ,tag);
		this.moveToFrontLayer(this.printRangeNodeLayer);
	},

	/** 選択ノード追加
	 * @parama control 選択マーカーレイヤ
	 * @parama feature 対象フィーチャー
	 * @parama lonlat lonlat
	 * @parama icon 表示画像
	 * @parama cursor カーソル
	 * @parama tag その他情報
	 */
	addPrintRangeNode : function(feature, lonlat, icon, cursor ,tag)
	{
		var feature = new ol.Feature({ geometry: new ol.geom.Point(lonlat), image:icon });
		feature.linkid = feature.id;
		feature.tag = tag;
		this.printRangeNodeLayer.getSource().addFeature(feature);
		this.printRangeNodeMaker[this.printRangeNodeMaker.length] = feature;
		var self = this;

	},

	/** 選択ノードドラッグ開始
	 * @parama feature ドラッグ開始されたマーカー
	 * @parama layer 対象レイヤ
	 */
	nodeDragStart : function(feature, rangeFeature)
	{
		if (!feature) return;
		try {
			this.resizeOrigin = null;
			//外枠取得
			var bounds = rangeFeature.getGeometry().getExtent();
			//始点取得
			var x = 0;
			var y = 0;
			// 上下位置設定
			//if (this.dragEvent == "pdf"){
				// 上辺
				if (feature.tag.pos.indexOf("t") != -1){
					y = bounds[1];
				}
				// 下辺
				else if (feature.tag.pos.indexOf("b") != -1){
					y = bounds[3];
				}
				// その他
				else {
					y = ((bounds[3] - bounds[1]) / 2) + bounds[1];
				}
				// 左右位置設定
				// 右辺
				if (feature.tag.pos.indexOf("r") != -1){
					x = bounds[0];
				}
				// 左辺
				else if (feature.tag.pos.indexOf("l") != -1){
					x = bounds[2];
				}
				// その他
				else {
					x = ((bounds[2] - bounds[0]) / 2) + bounds[0];
				}
			//}
			//else{
			//	var isLeft = (feature.tag.pos.indexOf("l") != -1) ? true : false;
			//	var isTop = (feature.tag.pos.indexOf("t") != -1) ? true : false;
			//	x = (isLeft) ? bounds[2] : bounds[0];
			//	y = (isTop) ? bounds[1] : bounds[3];
			//}
			this.resizeOrigin = [x,y];
			//Point内の変数に移動前のlonlat格納
			var lonlat = ol.extent.getCenter(feature.getGeometry().getExtent());
			this.resizePrev = lonlat;

			// 印刷縮尺Selectを指定しないに変更する
			var printscaleSelect = $("#printscale", this.pdfRangeDialog.getEl().dom);
			printscaleSelect.val(0);
		}
		catch (e) {
			console.error(e);
		}
	},
	/** 選択ノードドラッグ
	 * @parama feature ドラッグ中のマーカー
	 * @parama layer 対象レイヤ
	 */
	nodeDrag : function(feature, rangeFeature)
	{
		if (this.resizeOrigin) {
			this.resizeFeature(feature, rangeFeature, feature.tag);
		}
	},
	/** 選択ノードドラッグ完了
	 * @parama feature ドラッグ完了したマーカー
	 * @parama layer 対象レイヤ
	 */
	nodeDragComplete : function(rangeFeature)
	{
		try {
			if (this.resizeOrigin) {
				this.resizeOrigin = null;
				this.setPrintRangeNode(rangeFeature);
			}
		}
		catch (e) {
			console.error(e);
		}
	},
	/** 開始点と終了店の外接矩形内にfeatureをリサイズ
	 * @param feature リサイズするFeature
	 * @param lonlat マウス位置の地図座標
	 * @param layer 対象レイヤ
	 * @param tag タグ {math:計算方式}
	 */
	resizeFeature : function(feature, rangeFeature, tag)
	{
		try {
			var geometry = feature.getGeometry();
			var lonlat = geometry.getFirstCoordinate();

			var scale = 0;
			// 縦ベース
			if (tag.math != "x") {
				var dy0 = this.resizePrev[1] - this.resizeOrigin[1];
				if (dy0 != 0) {
					var dy1 = lonlat[1] - this.resizeOrigin[1];
					scale = dy1 / dy0;
				}
			}
			// 横ベース
			if (tag.math != "y") {
				var dx0 = this.resizePrev[0] - this.resizeOrigin[0];
				if (dx0 != 0) {
					var dx1 = lonlat[0] - this.resizeOrigin[0];
					if (scale == 0) scale = dx1 / dx0;
					//else scale = Math.max(scale, dx1 / dx0);
				}
			}
			
			if (scale <= 0 || scale == 1) return;
			
			this.resizePrev = lonlat;
			rangeFeature.getGeometry().scale(scale, scale, this.resizeOrigin);
		}
		catch (e) {
			console.error(e);
		}
	},

	getPageRange : function(bbox)
	{
		var me = this;
		var values = me.printPreviewWindow.getValues();

		//<span class="ja">bboxに内接する設定ページ設定の範囲を返却</span>
		//<span class="en">Return the range of page setting inside bbox</span>
		var pageSize = values.pagesize;
		var cols = values.cols;
		var rows = values.rows;
		var yoko = values.rotate=="1";
		
		//余白取得
		var margin = this.defaultMargin.concat();//デフォルト複製  Left,Right,Top,Bottom
		var noframe = values.noframe=="1";
		if (noframe) {
			margin = [0,0,0,0];
		} else if ("mapml" in values) {
			margin[0] = parseFloat(values.mapml);
			margin[1] = parseFloat(values.mapmr);
			margin[2] = parseFloat(values.mapmt);
			margin[3] = parseFloat(values.mapmb);
		}
		//ヘッダ
		if ("header_l" in values) {
			if (values.header_l != "null" || values.header_c != "null" || values.header_r != "null") {
				margin[2] += this.headerHeight;
			}
		} else {
			margin[2] += this.headerHeight;
		}
		//フッタ
		if ("fpage" in values) {
			if (values.fpage=="1" || values.fmappage=="1") {
				margin[3] += this.footerHeight;
			}
		} else {
				margin[3] += this.footerHeight;
		}
		//インデックス
		var index_enabled = values.index_enabled=="1";
		if (index_enabled) {
			margin[1] += this.indexMargin; //右
			margin[3] += this.indexMargin; //下
		}
		
		//<span class="ja">仮想ページ高さを1としたときの幅を取得</span>
		//<span class="en">Get the width when considering virtual page's height as 1</span>
		var w = this.paperSize[pageSize][yoko?0:1]-margin[0]-margin[1];
		var h = this.paperSize[pageSize][yoko?1:0]-margin[2]-margin[3];
		var pageWidth = w/h;
		pageWidth = pageWidth*cols / rows;

		var w = ol.extent.getWidth(bbox);
		var h = ol.extent.getHeight(bbox);
		if (w/h < pageWidth) {
			//<span class="ja">高さを変える</span>
			//<span class="en">Change the height</span>
			h = w/pageWidth;
			var ch = (bbox[3]+bbox[1])/2;
			return [bbox[0], ch-h/2, bbox[2],ch+h/2];
		} else {
			//<span class="ja">幅を変える</span>
			//<span class="en">Change the width</span>
			w = h*pageWidth;
			var cw = (bbox[2]+bbox[0])/2;
			return [cw-w/2, bbox[1], cw+w/2, bbox[3]];
		}
	},

	/** <span class="ja">範囲設定ダイアログ表示</span><span class="en">Display dialog to set the range</span> */
	showPdfRangeDialog : function()
	{
		var self = this;
		var me = this;
		var printPreviewWindow = this.printPreviewWindow;
		var map = printPreviewWindow.stmap.map;
		if (!this.pdfRangeDialog) {
			var printscaleSelect = '<select id="printscale">';
			{
				printscaleSelect += "<option value='0'>"+lang.__("no specification")+"</option>";
				var list = [1000, 2500, 5000];
				for(var n=0; n<4; n++) {
					for(var i in list) {
						var s = list[i] * Math.pow(10, n);
						printscaleSelect += "<option value='"+s+"'>"+"1/"+s+"</option>";
					}
				}
			}
			printscaleSelect += '</select>';

			var dialog = Ext.create('Ext.window.Window', {
				id: "pdfRangeDialog",
				title:lang.__('print range setting'),
				bodyStyle: {
					"padding": "5px",
					"text-align": "center",
					"background-Color": "white"
				},
				html: Ext.DomHelper.createHtml({
					tag: "div",
					children: [{
						tag: "div",
						html: '<span style="font-size:0.8em;white-space:nowrap;">'+
							lang.__('Drag red outline, then output range can be moved.<br>Drag a node, then output range can be changed.')+
							'</span><br/>'+
							'<span>'+lang.__('print scale')+':&nbsp;'+printscaleSelect+'</span>'
					}]
				}),
				closeAction: "hide",
				buttonAlign: "center",
				buttons: [{
					text: lang.__('range setting finish'),
					handler: function() {
						dialog.hide();
					}
				}],
				listeners: {
					afterlayout: function(win, eOpts) {
						var printscaleSelect = $("#printscale", win.getEl().dom);
						printscaleSelect.off("change");
						printscaleSelect.on("change", function() {
							var inputScale = printscaleSelect.val();
							me.setScaleRange(inputScale);
						});
					}
				}
			});
			dialog.on("hide",  function(){ self._hidedPdfRangeDialog(); });
			this.pdfRangeDialog = dialog;
		}

		// 地図画面の中央に表示
		this.pdfRangeDialog.show();
		var x = -this.pdfRangeDialog.getWidth()/2;
		var y = -this.pdfRangeDialog.getHeight()/2;
		this.pdfRangeDialog.alignTo("map", "c", [x, y]);

		this.dragEvent = "pdf";
		this.moveControl = new ol.interaction.Translate({
			layers: [this.pdfRangeLayer, this.printRangeNodeLayer],
			handleMoveEvent: function(evt){
				//var self = this;
				var feature = evt.map.forEachFeatureAtPixel(evt.pixel, function(feature, layer) {
					// ol5 if (self.layerFilter_(layer)) return feature;
					return feature;	// ol6
				});	
				var element = evt.map.getTargetElement();
				if (feature) {
					var cursor = "pointer";
					if (feature.cursor) cursor = feature.cursor; //feature.cursorにスタイルがセットされていた場合
					if (element.style.cursor != cursor) {
						if (this.defaultCursor_ === undefined) this.defaultCursor_ = element.style.cursor;
						element.style.cursor = cursor;
					}
				} else {
					element.style.cursor = this.defaultCursor_;
				}
			}
		});
		this.moveControl.on("translatestart", function(e){
			if (!e.features) return;
			var feature = e.features.getArray()[0];
			if (feature == self.printFeature) self.moveFeatureStart(e, feature);
			else self.nodeDragStart(feature, self.printFeature);
		});
		this.moveControl.on("translating", function(e){
			if (!e.features) return;
			var feature = e.features.getArray()[0];
			if (feature == self.printFeature) return;
			else self.nodeDrag(feature, self.printFeature);
		});
		this.moveControl.on("translateend", function(e){
			if (!e.features) return;
			var feature = e.features.getArray()[0];
			if (feature == self.printFeature) self.moveFeatureEnd(e, feature);
			else self.nodeDragComplete(self.printFeature);
		});
		this.printPreviewWindow.stmap.map.addControl(this.moveControl);
		this.printPreviewWindow.stmap.map.addInteraction(this.moveControl);
		this.setPrintRangeNode(this.printFeature);
		this.pdfRangeLayer.setVisible(true);
		this.moveToFrontLayer(this.pdfRangeLayer);
		this.moveToFrontLayer(this.printRangeNodeLayer);
		this.pdfRangeLayer.setVisible(true);
		this.printRangeNodeLayer.setVisible(true);
	},
	moveFeatureStart : function(e){
		if (this.printRangeNodeMaker.length){
			this.printRangeNodeLayer.getSource().refresh(); //ol6 ol5(clear)
		}
	},
	moveFeatureEnd : function(e){
		this.setPrintRangeNode(this.printFeature);
	},
	moveImageFeatureStart : function(e){
		if (this.printRangeNodeMaker.length){
			this.printRangeNodeLayer.getSource().refresh(); //ol6 ol5(clear)
		}
	},
	moveImageFeatureEnd : function(e){
		this.setPrintRangeNode(this.imageRangeFeature);
	},
	/** <span class="ja">範囲設定ダイアログ非表示</span><span class="en">Hide the range setting dialog</span> */
	_hidedPdfRangeDialog : function()
	{
		var self = this;
		var printPreviewWindow = this.printPreviewWindow;
		var map = printPreviewWindow.stmap.map;
		printPreviewWindow.win.show();
		if (this.printRangeNodeMaker.length){
			this.printRangeNodeLayer.getSource().refresh(); //ol6 ol5(clear)
		}
		//<span class="ja">範囲ポリゴンの編集終了</span>
		//<span class="en">Finish editing range polygon</span>
		this.printPreviewWindow.stmap.map.removeInteraction(this.moveControl);

		// BBOXを保存
		printPreviewWindow.values.bbox = this.getBBOX();

		// プレビュー画像を更新
		printPreviewWindow.showPreview();
	},

	getBBOX: function() {
		var bbox = null;
		if(!!this.printFeature) {
			var bounds = this.printFeature.getGeometry().getExtent();
			//if(!bounds) bounds = this.eMap.getExtent();
			//if (bounds) bounds = this.eMap.transformToLonLat(bounds, true);
			//else bounds = this.eMap.getExtent();
			var bbox =
				Math.min(bounds[0], bounds[2])+","+
				Math.min(bounds[1], bounds[3])+","+
				Math.max(bounds[0], bounds[2])+","+
				Math.max(bounds[1], bounds[3]);
		}
		return bbox;
	},

	moveToFrontLayer : function(layer)
	{
		var me = this, self = this;
		var printPreviewWindow = this.printPreviewWindow;
		var map = printPreviewWindow.stmap.map;

		map.removeLayer(layer);
		map.addLayer(layer);
	},

	////////////////////////////////////////////////////////////////
	// 印刷範囲保存
	////////////////////////////////////////////////////////////////

	/** <span class="ja">印刷範囲一覧ダイアログを表示する</span><span class="en">Display Search history list dialog</span> */
	showRangeListDialog : function()
	{
		var me = this, self = this, layer=this;
		var printPreviewWindow = me.printPreviewWindow;
		var stmap = printPreviewWindow.stmap;
		var map = stmap.map;

		if (!this.rangeListDialog) {
			var types = Ext.data.Types;
			Ext.define('SaigaiTask.model.PdfRange', {
				extend: 'Ext.data.Model',
				fields: [{
					name: 'id',
					type: types.NUMBER
				}, {
					name: 'name',
					type: types.STRING
				}, {
					name: 'created',
					type: types.STRING
				}, {
					name: 'options',
					type: types.STRING
				}, {
					name: 'range',
					type: types.STRING
				}, {
					name: 'status',
					type: types.INT
				}, {
					name: 'user_id',
					type: types.NUMBER
				}, {
					name: 'user_name',
					type: types.STRING
				}]
			});

			var dialog = Ext.create('Ext.window.Window', {
				id: "rangeListDialog",
				title:lang.__("Read print setting"),
				width: 420,
				height: 300,
				layout: "fit",
				items: [{
					xtype: "grid",
					loadMask: true,
					emptyText: lang.__("no saved print settings."),
					store: {
						model: "SaigaiTask.model.PdfRange",
						autoLoad: true,
						proxy: {
							type: "ajax",
							url: SaigaiTask.contextPath+"/page/map/pdfRange/list",
							reader: {
								type: "json",
								root: "items"
							}
						}
					},
					overflowY: "auto", // scrollbar
					layout: "column",
					columns: [{
						text: lang.__("Print setting name"),
						dataIndex: "name",
						width: 255
					}, {
						text: lang.__("Save date and time"),
						dataIndex: "created",
						width: 150
					}]
				}],
				closeAction: "hide",
				buttonAlign: "left",
				buttons: [{
					icon: stmap.icon.getURL("folderOpenIconURL"),
					text: lang.__('Read print setting'),
					handler: function() {
						var loadData = me.getRangeListSelectedItem().raw;
						dialog.fireEvent("loadPdfRange", loadData);

						// ダイアログを閉じる
						dialog.hide();
					}
				}, {
					xtype: "checkbox",
					name: "loadRangeOnly",
					boxLabel: lang.__('print range')
				}, {
					xtype: "tbfill"
				}, {
					icon: stmap.icon.getURL("deleteIconURL"),
					text: lang.__('Delete'),
					handler: function() {
						var loadData = me.getRangeListSelectedItem().raw;
						dialog.fireEvent("deletePdfRange", loadData);
					}
				}, {
					xtype: "tbfill"
				}, {
					icon: stmap.icon.getURL("closeIconURL"),
					text: lang.__('Close'),
					handler: function() {
						dialog.hide();
					}
				}],
				listeners: {
					hide: function() {
						// 印刷ダイアログを表示
						printPreviewWindow.win.show();
					},
					loadPdfRange: function(loadData) {
						var loadRangeOnly = this.getDockedItems("toolbar checkbox[name='loadRangeOnly']")[0].checked;

						// 設定を反映
						if(!loadRangeOnly) {
							var options = loadData.options;
							Ext.apply(printPreviewWindow.values, options);
							printPreviewWindow.formPanel.form.setValues(options);
						}

						// loadRange
						var range = loadData.range;
						if (range.bbox && range.bbox.length == 4) {
							//用紙の向き
							//utils.setRadioValue(this.pdfForm.rotate, range.rotate ? range.rotate : 0);
							//範囲
							var bounds = [range.bbox[0], range.bbox[1], range.bbox[2], range.bbox[3]];
							stmap.map.getView().fit([bounds[0]+(bounds[2]-bounds[0])*0.05, bounds[1]+(bounds[3]-bounds[1])*0.05, bounds[2]-(bounds[2]-bounds[0])*0.05, bounds[3]-(bounds[3]-bounds[1])*0.05]);
							me.showPrintRange(bounds);
							printPreviewWindow.showPreview();
						}
					},
					deletePdfRange: function(deleteData) {
						me.deleteRange(deleteData.id);
					}
				}
			});
			this.rangeListDialog = dialog;
			this.rangeListDialog.show();
			var x = -dialog.getWidth()/2;
			var y = -dialog.getHeight()/2;
			this.rangeListDialog.alignTo("map", "c", [x, y]);
		} else {
			this.reloadRangeList();
			this.rangeListDialog.show();
			//<span class="ja">リスト更新</span><span class="en">Update list</span>
		}
		//this.pdfDialog.domNode.style.display='none';
	},
	/** <span class="ja">検索履歴読み込み一覧ダイアログを閉じる</span><span class="en">Read the search history and close list dialog</span> */
	closeRangeListDialog : function()
	{
		if (this.rangeListDialog) this.rangeListDialog.hide();
		this.pdfDialog.domNode.style.display='';
	},

	getRangeListGrid: function() {
		var me = this;
		var dialog = me.rangeListDialog;
		var grid = dialog.child("grid");
		return grid;
	},
	reloadRangeList: function() {
		this.getRangeListGrid().store.load();
	},
	getRangeListSelectedItem: function() {
		var grid = this.getRangeListGrid();
		var selected = grid.getSelectionModel().selected;
		if(selected.length==0) {
			alert(lang.__("no selected<!--2-->"));
			return;
		}
		var selectedItem = selected.items[0];
		return selectedItem;
	},

	/** <span class="ja">検索条件保存ダイアログを表示</span><span class="en">Display the save search condition dialog</span> */
	showRangeSaveDialog : function()
	{
		var me = this, self = this, layer=this;
		var printPreviewWindow = me.printPreviewWindow;
		var stmap = printPreviewWindow.stmap;
		var map = stmap.map;

		if (!this.rangeSaveDialog) {
			var dialog = Ext.create('Ext.window.Window', {
				id: "rangeSaveDialog",
				title:lang.__("Print setting save"),
				//width: 420,
				//height: 300,
				layout: "fit",
				items: [{
					xtype: "textfield",
					name: "name",
					fieldLabel: lang.__("Print setting name")
				}],
				closeAction: "hide",
				buttonAlign: "left",
				buttons: [{
					icon: stmap.icon.getURL("folderOpenIconURL"),
					text: lang.__('Print setting save'),
					handler: function() {
						var name = dialog.child("textfield").getValue();
						dialog.fireEvent("savePdfRange", name);

						// ダイアログを閉じる
						dialog.hide();
					}
				}, {
					xtype: "tbfill"
				}, {
					icon: stmap.icon.getURL("closeIconURL"),
					text: lang.__('Close'),
					handler: function() {
						dialog.hide();
					}
				}],
				listeners: {
					hide: function() {
						// 印刷ダイアログを表示
						printPreviewWindow.win.show();
					},
					savePdfRange: function(name) {
						me.insertRange(name);
					}
				}
			});
			this.rangeSaveDialog = dialog;
			this.rangeSaveDialog.show();
			var x = -dialog.getWidth()/2;
			var y = -dialog.getHeight()/2;
			this.rangeSaveDialog.alignTo("map", "c", [x, y]);
		}
		else {
			this.rangeSaveDialog.show();
		}
	},

	insertRange : function(name)
	{
		var me = this, self = this, layer=this;
		var printPreviewWindow = me.printPreviewWindow;
		var stmap = printPreviewWindow.stmap;
		var map = stmap.map;

		// 全設定
		var options = printPreviewWindow.getValues();

		//不要なパラメータの除去
		delete options["bbox"];
		//delete options["rotate"];

		var url = SaigaiTask.contextPath+"/page/map/pdfRange/insert";
		var data= {
			name:name,
			range:this.printFeature.getGeometry().getExtent().toString(),
			//rotate:utils.getRadioValue(this.pdfForm.rotate),
			options: JSON.stringify(options)
		};

		stmap.api.insertPdfRange(data, function(data){
			if (data.error) { alert(data.error); return; }
			if (data.id) {
				alert(lang.__("Print settings saved."));
				return;
			}
			alert(lang.__("Print settings failed to save."));
		});
	},

	deleteRange : function(id)
	{
		var me = this, self = this, layer=this;
		var printPreviewWindow = me.printPreviewWindow;
		var stmap = printPreviewWindow.stmap;
		var map = stmap.map;

		var url = SaigaiTask.contextPath+"/page/map/pdfRange/delete";
		var data= {
			"delete": 1,
			id:id
		};

		stmap.api.deletePdfRange(data, function(data){
			if (data.error) { alert(data.error); return; }
			if (!!data.success) {
				alert(data.success);
				me.reloadRangeList();
				return;
			}
		});
	},

	/** <span class="ja">Geometry, Lonlat, Bounds を緯度経度座標に変換する<br/> geometryの座標を書き換えるので、書き換えたくない場合は clone() しておく<br/> 地図が4326なら何もしない</span>
	 * <span class="en">Convert Geometry, Lonlat, Bounds to longtitude-latitude system <br/>Because we need to rewrite geometry coordinate, if you do not want to rewrite, use clone()<br/>
	 * If map coordinate if 4326, do nothing</span> */
	transformToLonLat : function(geometry, clone)
	{
		var me = this, self = this, layer=this;
		var printPreviewWindow = me.printPreviewWindow;
		var stmap = printPreviewWindow.stmap;
		var map = stmap.map;
		var mapProj = map.getView().getProjection();
		var degProj = ol.proj.get('EPSG:4326');

		var epsg = stmap.epsg;
		if (epsg!=4326 && geometry) {
			if (clone) geometry = geometry.clone();
			geometry.transform(mapProj, degProj);
		}
		return geometry;
	},

	/** 緯度経度に対応するUTMのEPSGコードを取得
	 * (6度単位の南北のみで厳密ではない) */
	getUTMEpsg : function(lon, lat)
	{
		return (lat>0?32600:32700)+Math.floor(lon/6.0)+31;
	},
	CLASS_NAME: "SaigaiTask.Map.Layer.PdfRangeLayer"
});
