/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
/**
 * ol5を利用した地図クライアントのクラス.
 * eコミマップに接続してWMSなどを取得する
 * @requires SaigaiTask/Class.js
 * @class SaigaiTask.SaigaiTask.Map
 * @param {String} div ol.MapのdivのID
 * @param {Object} options オプション
 */
SaigaiTask.Map = new SaigaiTask.Class(ol.Object, {

	/**
	 * 初期化オプション
	 * @type {Object}
	 */
	options: null,

	/**
	 * SaigaiTask.Mapクラスのイベントタイプ
	 * @type {Object<String, String>}
	 */
	EventType: {
		/** eコミマップのロード前 */
		beforeloadecommap: "beforeloadecommap",

		/** eコミマップのロード後 */
		loadendecommap: "loadendecommap",

		/** 全レイヤのロード完了後 */
		alllayerloadend: "alllayerloadend",

		/** 登録情報検索ウィンドウ表示前 */
		beforeshowcontentsearchview: "beforeshowcontentsearchview",

		/** 登録情報ポップアップ表示前 */
		beforeshowcontentpopup: "beforeshowcontentpopup",

		/** 凡例パネルをパネルに追加する前 */
		beforeaddlegend: "beforeaddlegend",

		/** 凡例パネルの再描画後 */
		afterredrawlegendpanel: "afterredrawlegendpanel",

		/** 描画レイヤ描画後 */
		afterdraw: "afterdraw",

		/** 登録情報の登録/更新後 */
		successcontentssubmit: "successcontentssubmit",

		/** 登録情報の削除後 */
		successcontentsdelete: "successcontentsdelete",

		/** 地図上クリックのハンドラ実行前 */
		beforemapclick: "beforemapclick",

		/** 地図クリックによる検索 */
		clicksearch: "clicksearch"
	},

	/**
	 * jQueryを使っているかのフラグ
	 * @type {boolean}
	 */
	usejQuery: null,

	/**
	 * SaigaiTaskのコンテキストパス
	 * @type {String}
	 */
	contextPath: null,

	/**
	 * AJAX APIクラス
	 * @type {SaigaiTask.Map.API}
	 */
	api: null,

	/**
	 * SaigaiTaskのコンテキストパスに /map を加えたもの
	 * @type {String}
	 */
	saigaitaskServer: null,

	/**
	 * 地図投影法のEPSGコード
	 * @type {Number}
	 */
	epsg: 4326,

	/**
	 * 地図表示する divのID
	 * @type {String}
	 */
	div: null,

	/**
	 * ol.Mapオブジェクト
	 * @type {ol.Map}
	 */
	map: null,

	/**
	 * コントロールの連想配列
	 * @type {Object.<String, ol.control.Control>}
	 */
	controls: null,

	/**
	 * ポップアップ管理クラス
	 * @type {SaigaiTask.Map.control.PopupManager}
	 */
	popupManager: null,

	/**
	 * SaigaiTaskのeコミマップの地図ID
	 * @type {Number}
	 */
	mapId: null,

	/**
	 * 登録情報のWMSレイヤでフィルタするフィーチャIDリストをレイヤIDでマップ
	 * @type {Object<String, Array<Number>}
	 */
	filter: null,

	/**
	 * 登録情報の検索でフィルタするフィーチャIDリストをレイヤIDでマップ
	 * @type {Object<String, Array<Number>}
	 */
	searchFilter: null,

	/**
	 * パネルなどのコンポネーント保存用オブジェクト
	 * @type {Object<String, *>}
	 */
	components: {
		/**
		 * 各パネルを配置するためのメインパネルのコンテナ
		 * @type {SaigaiTask.Map.view.MainPanel}
		 */
		mainpanel: null,

		/**
		 * 登録情報ウィンドウ
		 * @type {SaigaiTask.Map.view.ContentsFormWindow}
		 */
		contentsFormWindow: null
	},

	/**
	 * 凡例ウィンドウ表示フラグ
	 * @type {Boolean}
	 */
	showLegend: false,
	/** 凡例ウィンドウに表示しないレイヤのレイヤID配列 */
	excludesLayerIdsFromLegendWindow: [],

	// click
	clickHandler : null,
	clickBuffer: 10,

	/**
	 * eコミマップ情報配列
	 * @type {Array<SaigaiTask.Map.EcommapInfo>}
	 */
	ecommaps: null,

	// 移動量(px)
	pandx: 100,
	pandy: 50,

	/**
	 * 地図アイコン
	 * @type {SaigaiTask.Map.Icon}
	 */
	icon: null,

	/**
	 * 利用するジオコーダ
	 * support: GOOGLE
	 * @type {String}
	 */
	geocoder: null,

	/**
	 * データ表示時間パラメータ
	 */
	time: null,

	/**
	 * ブラウザリサイズ時に呼ばれるハンドラ
	 * リサイズ後のブラウザサイズに合わせて地図もリサイズする。
	 */
	resize: function() {
		var me = this;
		me.map.updateSize();
	},

	//=====================================================================
	// コンストラクタ
	//=====================================================================
	/**
	 * 初期化
	 * @param {String} div 地図表示する divのID
	 * @param {SaigaiTask.Map.model.InitOptions} initOptions 初期化オプション
	 */
	initialize: function(div, initOptions){
		this._super();

		var me = this;

		// オプション設定
		var options = new SaigaiTask.Map.model.InitOptions();
		SaigaiTask.Map.copy(options, initOptions);
		me.options = options;
		// フィルタ(文字列を数字に変換して保存)
		me.filter = {};
		for(var filterLayerId in options.filterFeatureMap) {
			me.filter[filterLayerId] = [];
			var filterFeatureIds = options.filterFeatureMap[filterLayerId];
			for(var filterFeatureIdsKey in filterFeatureIds) {
				var filterFeatureId = parseInt(filterFeatureIds[filterFeatureIdsKey]);
				me.filter[filterLayerId].push(filterFeatureId);
			}
		}
		// 検索用フィルタも同じ
		SaigaiTask.Map.copy(me.searchFilter, me.filter);

		// ThickBox の iframe かチェックする
		(function(id){
			var iframe = parent.document.getElementById(id);
			if(iframe) {
				// 古いFirefoxだと "setting a property that has only a getter" のようなエラーが出るためtry-catchで回避
				try{
					console = parent.window.console;
					console.log(lang.__("Changed console to the parent of iframe"));
				} catch(e) {
					// do nothing
				}
			}
		})("TB_iframeContent");

		// イベント定義を追加
		for(var eventtypeIdx in me.EventType) {
			var type = me.EventType[eventtypeIdx];
		}

		// 変数初期化
		me.ecommaps = new Array();
		me.div = div;
		if(options) {
			// APIの設定
			if(options.api!=null) {
				this.api = options.api;
				this.api.stmap = this;
			}
			// アイコンの設定
			if(options.icon!=null) {
				this.icon = options.icon;
			}
			// コンテキストパスの設定
			var contextPath = options.contextPath;
			if(contextPath){
				me.contextPath = contextPath;
				me.saigaitaskServer = contextPath+"/map";
				if(this.api==null) {
					this.api = new SaigaiTask.Map.SaigaiTaskAPI(contextPath);
				}
				if(this.icon==null) {
					this.icon = new SaigaiTask.Map.Icon(contextPath+"/js/SaigaiTaskJS6/css");
				}
			}
			// 凡例表示の設定
			if(typeof options.showLegend!='undefined') {
				me.showLegend = options.showLegend;
			}
			// 投影法
			me.epsg = options.epsg;
			// ジオコーダ
			if(options.geocoder!=null) {
				me.geocoder = options.geocoder;
			}
		}
		me.baseLayer = new Object();
		me.usejQuery = (typeof jQuery!='undefined');
		if(!me.usejQuery) {
			console.warn('jQuery was not found.');
		}

		// ol.Map option
		var mapOptions = {
			tileManager: null,
			controls: [],
			// avoid animated zooming
			transitionEffect: null,
			zoomMethod: null
		};
		// epsg 900913, 3857
		if(me.epsg!=900913 || me.epsg == 3857) {
			if (options){
				if(options.scales) {
					mapOptions.scales = options.scales;
				} else {
					mapOptions.maxResolution = 0.703125;
					mapOptions.numZoomLevels = 22;
				}
			}
		}
		this.map=new ol.Map({target:div, layers: [], view:new ol.View({center: [0, 0],zoom: 0})});
		me.setEpsg(me.epsg);
		me.controls = new Object();
		// ズームコントロールにホームボタンを追加
		me.map.getControls().forEach(function(control) {
			if(control instanceof ol.control.Zoom) {
				// Home Button
				var button=document.createElement("button");
				button.className="ol-zoom-out";
				button.type="button";
				button.title="Zoom out";
				button.style["text-align"]="center";
				//button.innerText=String.fromCodePoint(0x1f3e0);
				button.innerHTML='<img'+
					' src="'+SaigaiTask.contextPath+'/js/SaigaiTaskJS6/css/images/zoom-world-mini.png"'+
					' title="'+lang.__("Move to the initial display position.")+'"'+
					' alt="'+me.stringFromCodePoint(0x1f3e0)+'"'+
					' style="width:25px; height:25px;">';
				button.onclick = function() {
					me.map.zoomWorld();
				};
				// ZoomIn(+)とZoomOut(-)の間に追加する
				var zoomOutButton = control.element.getElementsByClassName("ol-zoom-out")[0];
				control.element.insertBefore(button, zoomOutButton);

				// Now Location Button
				var button=document.createElement("button");
				button.className="ol-zoom-out";
				button.type="button";
				button.title="My location";
				button.style["text-align"]="center";
				//button.innerText=String.fromCodePoint(0x1f3e0);
				button.innerHTML='<img'+
					' src="'+SaigaiTask.contextPath+'/js/SaigaiTaskJS6/css/images/baseline_gps_fixed_black_24dp.png"'+
					' title="'+lang.__("Move to current position")+'"'+
					' alt="'+me.stringFromCodePoint(0x1f3e0)+'"'+
					' style="width:25px; height:25px;">';
				button.onclick = function() {
					me.map.zoomMyplace();
				};
				// ZoomIn(+)とZoomOut(-)の間に追加する
				var zoomOutButton = control.element.getElementsByClassName("ol-zoom-out")[0];
				control.element.insertBefore(button, zoomOutButton);
			}
		});
		// アイコンサイズの変更
		$(".ol-zoom-in").css({"width":"25px", "height":"25px", "margin":"5px"});
		$(".ol-zoom-out").css({"width":"25px", "height":"25px", "margin":"5px"});

		// マウス位置の座標を取得
		if (options && options.coordinateDecimal) {
			me.addControl(new ol.control.MousePosition({projection: 'EPSG:4326', coordinateFormat: ol.coordinate.createStringXY(5),
				displayProjection: ol.proj.get("EPSG:4326")
			}), 'mouseposition');
		}
		else {
			me.addControl(new ol.control.MousePosition({projection: 'EPSG:4326', coordinateFormat: ol.coordinate.toStringHDMS,
				displayProjection: ol.proj.get("EPSG:4326")
			}), 'mouseposition');
		}
		// スケール
		var scaleLineControl = new ol.control.ScaleLine();
		me.addControl(scaleLineControl);
		// 中心にカーソルを表示
		var centerCursorControl = new ol.control.CenterCursor();
		me.addControl(centerCursorControl);
		// 表示状態をセッションに保存
		//var sessionLayout = new SaigaiTask.Map.control.SessionLayout(this);
		//me.addControl(sessionLayout, "sessionLayout");
		// 地図印刷
		var pdfControl = new SaigaiTask.Map.control.PdfControl(this);
		me.addControl(pdfControl, "pdfControl");
		// 複数地図同期
		var syncControl = new SaigaiTask.Map.control.SyncControl(this);
		me.addControl(syncControl, "syncControl");
		// 登録情報の地物の複数選択
		var selectFeatureControl = new SaigaiTask.Map.control.SelectFeatureControl(this);
		me.addControl(selectFeatureControl, "selectFeatureControl");
		// UTMグリッド
		var mgrsControl = new SaigaiTask.Map.control.MgrsControl(this);
		me.addControl(mgrsControl, "mgrsControl");
		// メモ
		var rakugakiControl = new SaigaiTask.Map.control.RakugakiControl(this);
		me.addControl(rakugakiControl, "rakugakiControl");

		// 描画の初期化
		if(me.initDraw) me.initDraw();

		// イベントハンドラ
		me.clickHandler = me.addSingleClickHandler(function(evt) {
			me.onMapClick(evt);
		});

		// コンテキストメニューの設定
		me.components.contextmenu = new SaigaiTask.Map.view.ContextMenu(me, options.showMenuOptions);

		// 凡例を表示する
		if(me.showLegend) {
			new SaigaiTask.Map.view.MainPanel(me);
		}
		else {
			$("#"+me.div).width("100%").height("100%");
		}

	},

	stringFromCodePoint: function(codeNum) {
		if(typeof String.fromCodePoint == "function") {
			return String.fromCodePoint(codeNum);
		}
		// IE11 は上記の関数がないため下記で対応
	    var cp = codeNum - 0x10000;
	    var high = 0xD800 | (cp >> 10);
	    var low = 0xDC00 | (cp & 0x3FF);
	    return String.fromCharCode(high, low);
	},

	setEpsg: function(epsg, scales) {
		var me = this;
		var mapOptions;
		if (epsg == 900913) {
			mapOptions = {
				maxResolution : 156543.0339,
				numZoomLevels : 22,
				maxExtent : [-20037508.34,-20037508.34,20037508.34,20037508.34],
				units : 'm',
				projection : ol.proj.get("EPSG:900913"),
				displayProjection : ol.proj.get("EPSG:4326")
			};
		}
		else if (epsg == 3857) {
			mapOptions = {
				maxResolution : 156543.0339,
				numZoomLevels : 22,
				maxExtent : [-20037508.34,-20037508.34,20037508.34,20037508.34],
				units : 'm',
				projection : ol.proj.get("EPSG:3857"),
				displayProjection : ol.proj.get("EPSG:4326")
			};
		} else {
			mapOptions = {
				maxExtent: [-180,-90,180,90],
				projection: "EPSG:4326"
			};
			if (!!scales) {
				mapOptions.scales = scales;
			} else {
				mapOptions.maxResolution = 0.703125;
				mapOptions.numZoomLevels = 22;
			}
		}
		me.map.setProperties(mapOptions);
		me.epsg = epsg;

		// projectionを変更したViewで再設定（propertiesはコピー）
		var viewProperties = me.map.getView().getProperties();
		viewProperties.projection = "EPSG:"+epsg;
		var newView = new ol.View(viewProperties);
		me.map.setView(newView);

		me.dispatchEvent("epsgchanged");
	},

	/**
	 * マウスポジションの経緯度を取得する.
	 * @return {[lon, lat]}
	 */
	getMouseLonLat: function() {
		var me = this;
		var lonlat = me.map.getLonLatFromPixel(me.controls['mouseposition'].lastXy);
		return lonlat;
	},

	/**
	 * レイヤを再読み込みします.
	 */
	reload: function() {
		var me = this;
		var map = me.map;
		var layers = map.layers;
		for(var layersIdx in layers) {
			var layer = layers[layersIdx];
			// ベースレイヤは除く
			if(layer.isBaseLayer) continue;
		}
	},

	/**
	 * eコミマップの地図を地図IDを指定して読み込む
	 * @param {Long} mapId 地図ID
	 * @param {String} layerId 凡例ウィンドウに表示しないレイヤID（コンマ区切り文字)
	 * @param {String} onlyLayerId 指定したレイヤIDだけ表示（コンマ区切り文字）
	 */
	loadEcommap: function(mapId, layerIds, onlyLayerIds){
		var me = this;

		me.dispatchEvent(me.EventType.beforeloadecommap);

		var lids = null;
		var olids = null;
		if (layerIds != null) {
			lids = layerIds.split(",");
			for (var i=0; i<lids.length; i=i+1)
				me.excludesLayerIdsFromLegendWindow.push(lids[i]);
		}
		if (onlyLayerIds != null && onlyLayerIds != "null")
			olids = onlyLayerIds.split(",");

		this.mapId = mapId;
		me.api.getEcommapInfo(mapId, function(ecommap) {
			if(ecommap!=null) {
				ecommap.stmap = me;
				ecommap = new SaigaiTask.Map.EcommapInfo(ecommap);
				me.registEcommapInfo(ecommap, lids, olids);
			}
		});
	},

	/**
	 * eコミ情報を地図へ登録
	 * @param {SaigaiTask.Map.EcommapInfo} ecommap eコミ情報
	 * @param {Array<Integer>} lids 凡例ウィンドウに表示しないレイヤID
	 * @param {Array<Integer>} olids 指定レイヤのみ表示ONにする
	 */
	registEcommapInfo: function(ecommap, lids, olids) {
		var me = this;

		// eコミマップ情報を取得
		me.ecommaps.push(ecommap);
		var ecommapIdx = me.ecommaps.length-1;
		ecommap.ecommapIdx = ecommapIdx;

		// epsg 再設定
		me.setEpsg(ecommap.epsg, ecommap.scales);
		// 表示制限範囲設定
		try {
			if(!!ecommap.layoutInfo && !!ecommap.layoutInfo.restrictedExtent) {
				var restrictedExtentArr = ecommap.layoutInfo.restrictedExtent
				if(restrictedExtentArr.length==4) {
					var restrictedExtent = [restrictedExtentArr[0], restrictedExtentArr[1], restrictedExtentArr[2], restrictedExtentArr[3]];
					var degProj = ol.proj.get("EPSG:4326");
					var maxExtent = ol.proj.transformExtent([-20037508.34,-20037508.34,20037508.34,20037508.34], ol.proj.get("EPSG:900913"), degProj);
					if(restrictedExtent[3] > maxExtent[3]) restrictedExtent[3] = maxExtent[3];
					if(restrictedExtent[0] < maxExtent[0]) restrictedExtent[0] = maxExtent[0];
					if(restrictedExtent[2] > maxExtent[2]) restrictedExtent[2] = maxExtent[2];
					if(restrictedExtent[1] < maxExtent[1]) restrictedExtent[1] = maxExtent[1];

					// 表示制限範囲はビューを再生成する必要があるため、既存ビューの設定をベースにする
					var properties = me.map.getView().getProperties();
					properties['extent'] = ol.proj.transformExtent(restrictedExtent, degProj, ol.proj.get("EPSG:"+ecommap.epsg));

					// メモでViewを参照しているため、Viewの再設定はしない。
					// （テキストメモの縮尺連動でresolutionが取得できなくなるため）
					//me.map.getView().setProperties(properties);

					// 中心位置制限の関数をコピーする
					var newcenterConstraint = new ol.View(properties).getConstraints().center;
					me.map.getView().getConstraints().center = newcenterConstraint;
				}
			}
		} catch(e) {
			console.error(lang.__("Failed to set display limitation range."), e);
		}

		// ベースレイヤ 初期化
		var baseLayers = ecommap.getBaseLayerInfos();
		me.addBaseLayers(baseLayers);
		// ArcGIS外部地図レイヤ初期化
		var arcgisLayerInfos = ecommap.getArcGISLayerInfos();
		me.addArcGISLayer(arcgisLayerInfos);
		// 主題図（画像）項目レイヤ初期化
		var overlayLayerInfos = ecommap.getOverlayLayerInfos();
		me.addOverlayLayer(overlayLayerInfos);
		// 外部地図レイヤ初期化
		var externalMapLayerInfos = ecommap.getExternalMapLayerInfos();
		me.addExternalMapLayer(externalMapLayerInfos, /*split*/true);
		// 主題図項目レイヤ初期化
		var referenceLayerInfos = ecommap.getReferenceLayerInfos();
		me.addReferenceLayer(referenceLayerInfos, /*split*/true);
		// KMLレイヤ初期化
		var kmlLayerInfos = ecommap.getLayerInfosByTypes([SaigaiTask.Map.Layer.Type.KML]);
		me.addLayers(kmlLayerInfos);
		// コンテンツレイヤ 初期化
		ecommap.contentsLayers = ecommap.getLayerInfosByTypes([SaigaiTask.Map.Layer.Type.LOCAL]);
		var contentsLayers = ecommap.contentsLayers;
		for(var key in contentsLayers) {
			var contentsLayer = contentsLayers[key];
			// 指定レイヤを表示ONにする。（被災状況、対応状況）
			if (olids != null) {
				contentsLayer.visibility = false;
				for (var i=0; i<olids.length; i=i+1) {
					if (olids[i]==contentsLayer.layerId)
						contentsLayer.visibility = true;
				}
			}
			else {
				if (lids!=null) {
					for (var i=0; i<lids.length; i=i+1){
						if (lids[i]==contentsLayer.layerId)
							contentsLayer.visibility = true; // 初期表示
					}
				}
			}
			// 検索フラグを立てる
			contentsLayer.searchable = contentsLayer.visibility;
		}
		me.addContentsLayers(ecommap);

		// Homeボタンクリック時の処理
		me.map.zoomWorld = function() {
			ecommap.moveToHome();
		};

		// 現在位置ボタンクリック時の処理
		me.map.zoomMyplace = function() {
			ecommap.moveToMyLocation();
		};
		me.initHome();

		var callback = function(){
			// ポップアップの初期表示
			var popup = null;
			// HTTPリクエストパラメータから取得
			popup = SaigaiTask.Map.util.CommonUtil.getParameter("popup");
			// ポップアップの指定がなければオプションから取得
			if(popup==null) popup = me.options.popupid;
			// ポップアップを表示する
			if(popup!=null){
				// IE11の場合、地図表示よりも先にポップアップを出そうとする場合があるので遅延させる
				setTimeout(function(){
				var popups = popup.split(",");
				for(var idx in popups) {
					// ポップアップのフィーチャIDを取得する
					var layer = popups[idx].split(".")[0];
					var fid = popups[idx].split(".")[1];
					me.options.pinned = true; // ピン留め
					me.options.center = true; // 地図の中心に表示
					me.getContent(layer,fid, null, null, me.options);
					var layerInfo = me.getLayerInfo(layer);
					if(!!layerInfo) {
						layerInfo.visibility = true;
						layerInfo.searchable = true;
						var layer = layerInfo.getLayer();
						layer.refreshParams();
					}
				}
				}, 1000);
			}

			var legendcollapsed = null;
			legendcollapsed = SaigaiTask.Map.util.CommonUtil.getParameter("legendCollapsed");
			if(legendcollapsed == "true"){
				me.options.collapsed = true;
			}

			// イベント発火
			me.dispatchEvent(me.EventType.loadendecommap, {
				ecommap: ecommap
			});
		};

		// 表示状態を復元する
		var sessionLayout = me.controls["sessionLayout"];
		if(!!sessionLayout)sessionLayout.loadLayout(callback, (olids == null));
		else callback();

		// 凡例パネル再描画
		me.components.mainpanel.redrawLegendPanel();

		// 広域図表示
		if(!!ecommap.OVERVIEW_URL) {
			me.showOverview({
				url: ecommap.OVERVIEW_URL,
				type: ecommap.OVERVIEW_TYPE,
				open: true
			});
		}
	},

	showOverview: function(overview) {
		var eMap = this;
		var options = {overview: overview};
		// @see eMap.js#initMap
		var overviewURL = options.overview.url;
		var overviewType = options.overview.type;
		var mapOptions;
		var ovLayer;
		if (overviewType == "OSM") {
			mapOptions = { maxExtent: [-20037508.34,-20037508.34,20037508.34,20037508.34], maxResolution:156543.0339, projection:"EPSG:"+eMap.epsg };
			ovLayer = new ol.layer.Tile({ source: new ol.source.OSM() });
		} else {
			if (this.epsg == 900913 || this.epsg == 3857) {
				mapOptions = { maxExtent: [-20037508.34,-20037508.34,20037508.34,20037508.34], maxResolution:156543.0339, projection:"EPSG:"+eMap.epsg };
			} else {
				mapOptions = { maxExtent:[-180,-90,180,90], maxResolution:0.703125 };
			}
			if (overviewURL.match(/{[x|y]}.*{[x|y]}/i)) {
				ovLayer = new ol.layer.Tile({ source:new ol.source.XYZ({url:overviewURL.replace(/\${/g,"{")}) });
			} else {
				ovLayer = new ol.layer.Tile({ source:new ol.source.TileWMS({ url:overviewURL, params:{'TILED':true} }) });
			}
		}
		var ovOptions = {
			className: 'ol-overviewmap ol-custom-overviewmap', // @see map.css
			layers: [ovLayer],
			mapOptions:mapOptions,
			collapseLabel: '\u00BB', // <<
			label: '\u00AB', // >>
			tipLabel: lang.__("Wide area map")
  		};
		if (options.overview.open) ovOptions.collapsed = false;
		this.map.addControl(new ol.control.OverviewMap(ovOptions));
	},

	/**
	 * 表示状態をサーバに保存するイベントの初期化.
	 * @deprected
	 * me.stmap.map.addInteraction(sessionLayout); を直接使ってください.
	 */
	initSaveLayout: function(){
		var sessionLayout = this.controls["sessionLayout"];
		me.stmap.map.addInteraction(sessionLayout);
		sessionLayout.loadLayout();
	},

	initHome: function() {
		var me = this;
		var olmap = me.map;

		// ホーム位置に移動
		olmap.zoomWorld();

		// ホーム位置記憶
		me.map.renderSync();
		var center = me.getCenter();
		var zoom = me.map.getView().getZoom();
		var homeLocation = {
			center: center,
			zoom: zoom
		};
		me.isHome = function() {
			var center = me.getCenter();
			var zoom = me.map.getView().getZoom();
			if((JSON.stringify(homeLocation.center)==JSON.stringify(center))==false) return false;
			if(homeLocation.zoom!=zoom) return false;
			return true;
		};

		// 位置情報があれば移動
		var map = this;
		var popup = SaigaiTask.Map.util.CommonUtil.getParameter("popup");
		/*if(popup==null)*/ {
			// パラメータに指定があれば中心位置を移動する
			var initCenter = SaigaiTask.PageURL.getInitCenter();
			if(initCenter!=null) {
				//initCenter.transform(ol.proj.get("EPSG:4326"), map.map.getView().getProjection());
				//map.map.setCenter(initCenter);
				map.setCenter(initCenter);
			}
			// パラメータに指定があればズームする
			var initZoom = SaigaiTask.PageURL.getInitZoom();
			if(isFinite(initZoom) && 0<initZoom) {
				//  ズームが効かないので遅延させる
				//setTimeout(function() {
					map.map.getView().setZoom(initZoom);
				//}, 1000);
			}
		}
	},

	_on: function(type, listener) {
		// Objectでも設定可能にする
		if(arguments.length==1) {
			var arg = arguments[0];
			if(typeof arg=="object") {
				for(var type in arg) {
					var listener = arg[type];
					//ol.Observable.prototype.on.apply(this, [type, listener]);
					this.on(type, listener);
				}
			}
		}
		else {
			//ol.Observable.prototype.on.apply(this, [type, listener]);
			this.on(type, listener);
		}
	},

	/* ol.Map.on でもObjectで設定可能にする */
	map_on: function(type, listener) {
		// Objectでも設定可能にする
		if(arguments.length==1) {
			var arg = arguments[0];
			if(typeof arg=="object") {
				for(var type in arg) {
					var listener = arg[type];
					this.map.on(type, listener);
				}
			}
		}
		else {
			this.map.on(type, listener);
		}
	},

	addSingleClickHandler: function(listener) {
		var me = this;
		var handler = {};
		handler.listener = listener;
		handler.type = 'singleclick';
		handler.active = null;
		handler.getActive = function() { return handler.active; };
		handler.setActive = function(active) {
			handler.active = active;
			if(handler.active) me.map_on(handler.type, handler.listener);
			else me.map.un(handler.type, handler.listener);
		};
		handler.setActive(true);
		return handler;
	},

	onMapClick: function(evt){

		if(!this.clickHandler.getActive()) return;


		var me = this;

		// onmapclick before
		me.dispatchEvent(me.EventType.beforemapclick);

		// ポップアップを閉じる
		if(me.popupManager!=null) {
			me.popupManager.closeAll();
		}

		var lb = ([evt.coordinate[0]-(this.clickBuffer*me.map.getView().getResolution()), evt.coordinate[1]-(this.clickBuffer*me.map.getView().getResolution())]);
		var rt = ([evt.coordinate[0]+(this.clickBuffer*me.map.getView().getResolution()), evt.coordinate[1]+(this.clickBuffer*me.map.getView().getResolution())]);
		if (ol.proj.get("EPSG:4326")) {
			lb=ol.proj.transform(lb, this.map.getView().getProjection(), ol.proj.get("EPSG:4326"));
			rt=ol.proj.transform(rt, this.map.getView().getProjection(), ol.proj.get("EPSG:4326"));
		}
		var bbox = [lb[0],lb[1],rt[0],rt[1]];

		this.clickSearch([(lb[0]+rt[0])/2, (lb[1]+rt[1])/2], bbox, /*pinned*/false, {
			evt: evt
		});
	},

	/**
	 * @param {[lon, lat]} center
	 * @param {Array<Number>} bbox
	 * @param {Boolean} pinned ポップアップのピン留め
	 * @param {Object} option
	 * @param {Event} option.evt ハンドラが受け取ったイベント
	 */
	clickSearch: function(center, bbox, pinned, option){

		var me = this;

		// 他のポップアップを閉じる
		if(me.popupManager!=null) {
			me.popupManager.closeAll();
		}

		// KMLポップアップ
		var kmlLayerInfos = this.ecommaps[0].getLayerInfosByTypes([SaigaiTask.Map.Layer.Type.KML]);
		for(var idx in kmlLayerInfos) {
			var kmlLayerInfo = kmlLayerInfos[idx];
			if(!kmlLayerInfo.searchable) continue;
			var kmlLayer = kmlLayerInfo.getLayer();
			if(!kmlLayer.getVisible()) continue;
			var coord = ol.proj.transform(center, 'EPSG:4326', me.map.getView().getProjection());
			var kmlFeatures = kmlLayer.getSource().getFeaturesAtCoordinate(coord);
			if(0<kmlFeatures.length) {
				var kmlPopup = new SaigaiTask.Map.view.KMLPopup(me);
				kmlPopup.show(kmlFeatures[0], kmlLayerInfo);
				break;
			}
		}

		// 検索対象のレイヤIDを取得
		var layerIds = me.getSearchableLayerIds();
		if(layerIds.length==0){
			// 外部参照レイヤを検索
			var refcontentsPopup = new SaigaiTask.Map.view.RefContentsPopup(me);
			refcontentsPopup.getReferenceFeatureInfo(center, bbox);
			return;
		}

		// 検索対象のレイヤのスタイルIDを取得
		var styleIds = me.getSearchableStyleIds();

		// SLDのruleパラメータを取得する
		var rule = "";
		for(var idx in layerIds) {
			var layerId = layerIds[idx];
			// 登録情報レイヤのSLDルールの表示パラメータ付与
			var contentsLayerInfo = me.getLayerInfo(layerId);
			if(typeof contentsLayerInfo.params.rule=="string"
				&& 0<contentsLayerInfo.params.rule.length) {
				rule += (0<rule.length?",":"") + contentsLayerInfo.params.rule;
			}
		}

		// cidを取得する（SLDの取得で必要になるので）
		var cid = null;
		var ecommaps = me.ecommaps;
		for( var ecommapsKey in ecommaps ) {
			// レイヤが表示されているか調べる
			var ecommap = ecommaps[ecommapsKey];
			var mapInfo = ecommap.mapInfo;
			if(mapInfo.mapId==me.mapId) {
				cid = mapInfo.communityId;
				break;
			}
		}

		// フィルタするレイヤ数に応じて検索結果取得数を増やす
		var limit = 10;
		var filter = me.searchFilter;
		var filterLength = SaigaiTask.Map.util.CommonUtil.length(filter);
		limit += filterLength * 5;

		// カーソルをbusyに変更
		var mapDiv = $("#"+me.div);
		mapDiv.css("cursor", "wait");

		me.searchContentsByBbox(bbox, {
			cid: cid,
			layerIds: layerIds,
			styleIds: styleIds,
			limit: limit,
			async: true,
			rule: rule,
			success: function(result) {
				// フィルタが指定されているレイヤは指定フィーチャIDのみ検索結果に残す
				if(0<filterLength) {
					var featureInfos = result[1];
					var filteredResult = [];
					for(var featureInfosKey in featureInfos) {
						// 取得データのレイヤIDとフィーチャIDを得る
						var featureInfo = featureInfos[featureInfosKey];
						var layerId = featureInfo[0];
						var featureId = featureInfo[1];
						// フィルタに存在するかチェックする
						var isFilter = false;
						var filterFeatureIds = filter[layerId];
						if(typeof filterFeatureIds!="undefined") {
							isFilter = jQuery.inArray(Number(featureId), filterFeatureIds) == -1;
						}
						// フィルタしないものは残す
						if(isFilter==false) {
							filteredResult.push(featureInfo);
						}
					}
					result[1] = filteredResult;
				}

				// 結果数を減らす
				result[1] = result[1].slice(0, 10);

				// イベント発火
				if(!option) option = {}; // なければ作成
				option.executePopup = true;
				var args = {
					layerIds: layerIds,
					center: center,
					bbox: bbox,
					option: option,
					result: result,
					executePopup: true
				}
				args.type=me.EventType.clicksearch; me.dispatchEvent(args);

				// ポップアップはイベントからも制御できる
				if(args.executePopup) {
					// 結果をポップアップする
					if (result[1].length == 1) {
						//一つの場合は、コンテンツを再取得してポップアップ
						//me.getContent(result[1][0][0], result[1][0][1], center, bbox, {pinned: pinned});
						var layerId = result[1][0][0];
						var featureId = result[1][0][1];
						var contentOptions = {pinned: pinned};
						var layerAttrNames = me.copilotAttrNamesByFeatureId && me.copilotAttrNamesByFeatureId[layerId];
						if(layerAttrNames && Array.isArray(layerAttrNames[featureId])) {
							contentOptions.copilotAttrNames = layerAttrNames[featureId];
						}
						var layerProps = me.copilotPropsByFeatureId && me.copilotPropsByFeatureId[layerId];
						if(layerProps && layerProps[featureId]) {
							contentOptions.copilotProps = layerProps[featureId];
						}
						me.getContent(layerId, featureId, center, bbox, contentOptions);
					} else if (result[1].length > 1) {
						//一覧をポップアップ
						var listPopup = new SaigaiTask.Map.view.ListPopup(me);
						listPopup.show(center, bbox, result, pinned, {
							copilotAttrNamesByFeatureId: me.copilotAttrNamesByFeatureId,
							copilotPropsByFeatureId: me.copilotPropsByFeatureId
						});
					} else {
						// 外部参照レイヤを検索
						var refcontentsPopup = new SaigaiTask.Map.view.RefContentsPopup(me);
						refcontentsPopup.getReferenceFeatureInfo(center, bbox);
					}
				};

				mapDiv.css("cursor", "default");

			},
			error: function() {
				mapDiv.css("cursor", "default");
			}
		});


	},

	/**
	 * 矩形で登録情報を検索します.
	 * @param {Array<Number>} bbox WGS84の矩形配列 [SW.x, SW.y, NE.x, NE.y]
	 * @param {Object<String, Object>} options オプション
	 * @param {Array<String>} options.mapId 検索対象のマップID (default 表示中のマップID)
	 * @param {Array<String>} options.layerIds レイヤIDの配列 (default 表示中のレイヤID)
	 * @param {Number} options.limit 取得数の上限 (default 0)
	 * @param {Boolean} options.async AJAXの同期・非同期通信 (default false)
	 * @param {String} options.rule SLDの表示ルールパラメータ
	 * @return {Object} result(同期通信の場合のみ)
	 * {Number} result[0] 検索結果情報の配列
	 * {Number} result[0][0] total
	 * {Number} result[0][1] limit
	 * {Number} result[0][2] offset
	 * {Array.<Array>}} result[1] 検索されたフィーチャ情報の配列
	 * {Array.<Object>} result[1][#] フィーチャ情報配列
	 * {String} result[1][#][0] レイヤID
	 * {String} result[1][#][1] フィーチャID
	 * {Array.<Number>} result[1][#][2] ジオメトリ情報配列
	 * {Number} result[1][#][2][0] 中心位置のx座標
	 * {Number} result[1][#][2][1] 中心位置のy座標
	 * {Number} result[1][#][2][2] 矩形からの距離[m]
	 * {Array.<Object>} result[1][#][3] 属性情報配列
	 * {Array.<Object>} result[1][#][4] ファイル情報配列
	 * {Array.<Object>} result[1][#][5] メタ情報配列
	 */
	searchContentsByBbox: function(bbox, options) {

		var me = this;

		// デフォルトオプションの生成
		var defaultOptions = {
			cid: null,
			mapId: me.mapId,
			layerIds: me.getVisibleLayerIds(),
			styleIds: me.getVisibleStyleIds(),
			limit: 0,
			async: false,
			rule: ""
		};

		// 未指定のオプションをデフォルトで上書きする
		var op = {};
		Ext.applyIf(op, options);
		Ext.applyIf(op, defaultOptions);
		console.log("op");
		console.log(op);

		return me.api.searchContentsByBbox(bbox, op.cid, op.mapId, op.layerIds, op.styleIds, op.rule, op.limit, op.async, op.success);
	},

	/**
	 * 避難所情報をサーバから検索します.
	 * @param {SaigaiTask.Map.model.ShelterSearchOptions} options
	 */
	searchShelter: function(options) {
		var me = this;
		var result = null;
		var url = me.contextPath + me.url.searchShelterURL;
		options._csrf = SaigaiTask.ajaxcsrfToken;
		Ext.Ajax.request({
			url: url,
			method: "GET",
			params: options,
			async: false,
			success: function(response) {
				result = JSON.parse(response.responseText);
			}
		});
		return result;
	},

	move: function(option) {
		var me = this;
		var map = me;

		// MGRSコードによる移動
		if(!!map.moveMGRS(option)) return;

		//ランドマークデータを検索して、あればそれを使う
		if(!!map.moveLandmark(option)) return;

		// 緯度経度で入力した場合
		if(!!map.moveLonlat(option)) return;

		// 住所からジオコーディングして移動する
		var defer = map.moveAddress(option.address);
		if(!!option.onmoveAddress) {
			defer.done(option.onmoveAddress);
		}
	},

	moveMGRS: function(option) {
		var me = this;
		var map = me;
		var olmap = map.map;
		var address = option.address;

		// MGRSコードによる移動
		var isMGRSFormat = /^\d\d?[a-zA-Z][a-zA-Z][a-zA-Z](\d*)$/;
		var result = isMGRSFormat.exec(address.replace(/\s+/g, "")); // スペースを除去して判定

		if(result==null) {
			isMGRSFormat = /^(\d*)$/;
			result = isMGRSFormat.exec(address.replace(/\s+/g, ""));

			if(result != null) {
				var left = map.ecommaps[0].initExtent[0];
				var bottom = map.ecommaps[0].initExtent[1];
				var right = map.ecommaps[0].initExtent[2];
				var top = map.ecommaps[0].initExtent[3];
				var initExtent = [left,bottom,right,top];
				//var center = initExtent.getCenterLonLat();
				// 現在表示している地図の中心
				var center = map.getCenter();
				var wkt = "POINT(" + center[0] + " " + center[1] + ")";

				var url = SaigaiTask.contextPath + "/page/map/getGrid/";
				jQuery.ajax(url, {
					type: "get",
					dataType: "json",
					async: false,
					data: {
						wkt: wkt
					},
					success: function(data) {
						result[0] = new Array();
						result[0].push(data.wkt.slice(0, data.wkt.indexOf(" "))+result[0]+result[1]);

						//UTMグリッドで使われるアルファベット
						var UTMalphabets = new Array();
						for(var i = 'A'.charCodeAt(0); i <= 'Z'.charCodeAt(0); i++) {
							// IとOは1と0と間違えやすいため欠番
							if(String.fromCodePoint(i) != "I" && String.fromCodePoint(i) != "O")
								UTMalphabets.push(String.fromCodePoint(i));
						}
						var alphabet1 = result[0][0].substr(3, 1);
						var alphabet2 = result[0][0].substr(4, 1);
						// ホーム範囲の中心点とその隣接するブロックの合計9ブロックが候補
						for(var i = 0; i < UTMalphabets.length;i++) {
							if(alphabet1 == UTMalphabets[i]) {
								result[0].push(result[0][0].replace(alphabet1, UTMalphabets[i-1]));
								result[0].push(result[0][0].replace(alphabet1, UTMalphabets[i+1]));
							}
							if(alphabet2 == UTMalphabets[i]) {
								result[0].push(result[0][0].replace(alphabet2, UTMalphabets[i-1]));
								result[0].push(result[0][0].replace(alphabet2, UTMalphabets[i+1]));
							}

						}
						for(var i = 0; i < UTMalphabets.length;i++) {
							if(alphabet1 == UTMalphabets[i]) {
								result[0].push(result[0][3].replace(alphabet1, UTMalphabets[i-1]));
								result[0].push(result[0][3].replace(alphabet1, UTMalphabets[i+1]));
								result[0].push(result[0][4].replace(alphabet1, UTMalphabets[i-1]));
								result[0].push(result[0][4].replace(alphabet1, UTMalphabets[i+1]));
							}
						}
						var nearest = 0;
						var no;
						// ホーム範囲の中心点から各候補地の距離を計測する。その中から最も近い点を採用する。
						for(i = 0; i < result[0].length; i++) {
							// MGRSコードから経緯度へ変換
							var mgrs = result[0][i];
							var json = map.api.mgrs2lonlat(mgrs);
							if(!!json.lon && !!json.lat) {
								function radians(deg) {
									return deg * Math.PI / 180;
								}
								var lat1 = json.lat;
								var lng1 = json.lon;
								var lat2 = center[1];
								var lng2 = center[0];
								var distance = 6378.14 * Math.acos(Math.cos(radians(lat1))*
										Math.cos(radians(lat2))*
										Math.cos(radians(lng2)-radians(lng1))+
										Math.sin(radians(lat1))*
										Math.sin(radians(lat2)));

								if(distance - nearest < 0 || i == 0) {
									nearest = distance;
									no = i;
								}
								else {
									continue;
								}
							}
						}
						result[0] = result[0][no];
					},
					error: function(data) {
						throw lang.__("An error occurred during the conversion MGRS code into coordinates.");
					}
				});
			}
		}
		if(result!=null) {
			do {
				// 最大桁数を超えていないか
				var numericalLocation = result[1];
				var maxDigits = 5;
				if(maxDigits*2 < numericalLocation.length) {
					alert(lang.__("The number of digits is too large.\n maximum number of digits of MGRS code is {0}.", maxDigits));
					break;
				}
				// 桁がそろっているか
				if(numericalLocation.length%2!=0) {
					alert(lang.__("MGRS code is invalid. Please align the number of digits."));
					break;
				}

				// MGRSコードから経緯度へ変換
				var mgrs = result[0];
				var json = map.api.mgrs2lonlat(mgrs);
				if(!!json.lon && !!json.lat) {
					// 単位がメートルなら
					var digits = json["mgrs_digits"];
					var zoom = map.map.getView().getZoom();
					// 2022/06/06 ズームレベルそのままで移動だけに変更
					//var mgrsControl = map.controls.mgrsControl;
					//if(!!mgrsControl) zoom = mgrsControl.getZoomForPrecision(digits);
					// 移動
					//console.log("MGRS("+json.mgrs+") to Degrees("+json[0]+", "+json[1]+") zoom="+zoom);
					map.setCenter([json.lon, json.lat], zoom);
					// ラベル更新
					if(!!option && !!option.updateResultAddress) option.updateResultAddress(lang.__("MGRS code: ")+json.mgrs);
					return true;
				}
			} while(0);
		}
		return false;
	},

	moveLandmark: function(option) {
		var me = this;
		var map = me;
		var olmap = map.map;
		var address = option.address;
		var success = false;

		//ランドマークデータを検索して、あればそれを使う
		var defResult = map.api.landmarkSearch(address);
		var landmarkFlag = false;//defferdを使っているので、done関数の外で結果の有無をチェック
		defResult.done(function(landmarkArr){
			if(landmarkArr.length>0){
				for(var cnt in landmarkArr){
					var landmark = landmarkArr[cnt].landmark;
					var lon = landmarkArr[cnt].lon;
					var lat = landmarkArr[cnt].lat;
					// 移動
					//var zoom = map.map.getView().getZoom();
					map.setCenter([lon, lat], 16);//zoomはとりあえず16で固定
					// ラベル更新
					if(!!option && !!option.updateResultAddress) option.updateResultAddress(lang.__("MGRS code: ")+json.mgrs);
					success = true;
					//TODO とりあえず先頭の1件のみを返す。複数の検索結果をリスト表示したい場合は、ここの処理を変更する。
					break;
				}
			}
		});
		return success;
	},

	moveLonlat: function(option) {
		var me = this;
		var map = me;
		var olmap = map.map;
		var address = option.address;
		var success = false;

		// 緯度経度で入力した場合
		try {
			var lonlatRegExp = /^([1-9]\d*|0)(\.\d+)?( | *, *)([1-9]\d*|0)(\.\d+)?$/;
			var match = address.match(lonlatRegExp);
			if(match!=null) {
				var lon = parseFloat(match[1]+match[2]);
				var lat = parseFloat(match[4]+match[5]);
				var lonlat = [lon, lat];
				map.setCenter(lonlat);
				success = true;
			}
		} catch(e) { logger.error(e); }
		return success;
	},

	/**
	 * 指定住所をジオコードして取得できれば移動します.
	 * @param {String} address 住所文字列
	 */
	moveAddress: function(address) {
		var me = this;

		var defer = $.Deferred();

		me.geocode(address)
		.done(function(results, status) {
			var result = results[0];
            var point = result.geometry.location;
			//console.log("Google Results : ");
			//console.log(results[0]);
			//TODO : 取得した住所のtype種別に応じてzoomLevelを調整する？
			var lonlat = [point.lng(),point.lat()];
			// WGS84から地図の投影法に変換
			lonlat = ol.proj.transform(lonlat, ol.proj.get("EPSG:4326"), me.map.getView().getProjection());
			if(!!me.map.restrictedExtent) {
				if(me.map.restrictedExtent.containsLonLat(lonlat)==false) {
					alert(lang.__("Failed to move due to out of range."));
					defer.reject(result);
					return;
				}
			}
			me.map.getView().setCenter(lonlat); me.map.getView().setZoom(15);

			defer.resolve(result);
		});

		return defer.promise();
	},

	/**
	 * 引数に応じてジオコーディング・逆ジオコーディングします。
	 * 将来、ジオコーダを切り替えるためにこれを利用します.
	 * @param {ol.geom.Point} opt ジオコーディング
	 * @param {[lon, lat]} opt ジオコーディング
	 * @param {String} opt 逆ジオコーディング
	 * @return {jQuery.Deffered}
	 */
	geocode: function(opt) {
		var me = this;
		if(me.geocoder!=null) {
			if(me.geocoder.toUpperCase()=="GOOGLE") {
				return me.geocodeGoogle(opt);
			}
		}

		// otherwise
		alert(lang.__("No geocoder to be available."));
		var defer = $.Deferred();
		defer.reject();
		return defer.promise();
	},

	/**
	 * Googleジオコーダーを使ってジオコーディング・逆ジオコーディングします.
	 * @return {jQuery.Deffered}
	 */
	geocodeGoogle: function(opt) {
		// バージョンチェック
		var isV3 = false;
		try{ isV3 = google.maps.version.indexOf("3.")==0; } catch(e) {alert(lang.__("Google Map JavaScript API v3 has not been loaded."));}

		// Google Maps JavaScript API v3
		var defer = $.Deferred();
		geocoder = new google.maps.Geocoder();

		// parse opt, build option
		var option = {};
		switch(typeof opt) {
		// 文字列の場合は逆ジオコーディングとする
		case "string":
			option.address = opt;
			break;
		case "object":
			if(!!(opt.CLASS_NAME=(opt instanceof ol.geom.Geometry ? "ol.geom.Point" : opt instanceof Array ? "Array": null))) {
				switch(opt.CLASS_NAME) {
				case "ol.geom.Point":
					var point = opt;
					var lat = point.getCoordinates()[1];
					var lng = point.getCoordinates()[0];
					option.latLng = new google.maps.LatLng(lat, lng);
					break;
				case "Array":
					var coord = opt;
					var lat = coord[1];
					var lng = coord[0];
					option.latLng = new google.maps.LatLng(lat, lng);
					break;
				case "[lon, lat]":
					var lonlat = opt;
					var lat = lonlat[1];
					var lng = lonlat[0];
					option.latLng = new google.maps.LatLng(lat, lng);
					break;
				}
			}
			break;
		}
		// execute
		geocoder.geocode(option, function(results, status) {
			if(status==google.maps.GeocoderStatus.OK) {
				defer.resolve(results, status);
			}
			else {
				defer.reject(results, status);
			}
		});

		return defer.promise();
	},

	/**
	 * 逆ジオコーディング結果を整形した住所文字列に変換します.
	 * @param {Object} result 逆ジオコーディング結果
	 * @param {Object} formatOption 整形オプション
	 */
	getFormattedAddress: function(result, formatOption) {
		var addr = result.formatted_address;

		// 日本を削除
		addr = addr.replace(/^日本, /,'');
		addr = addr.replace(/^日本、/,'');

		// 郵便番号を削除
		addr = addr.replace(/^〒\d\d\d-\d\d\d\d /,'');

		// 2022/12/16 県名の削除は不要
		/*
		// 県名を取得
		var pref = null;
		var addressComponentsIdx = result.address_components.length-1;
		for(;0<=addressComponentsIdx; addressComponentsIdx--) {
			var component = result.address_components[addressComponentsIdx];
			if(component.types[0]=="administrative_area_level_1") {
				pref = component.long_name;
			}
		}
		// 県名以下の住所情報がある場合は県名を削除
		if(pref!=null) {
			var replacedAddr = addr.replace(pref, "");
			if(replacedAddr.length!=0) {
				addr = replacedAddr;
			}
		}
		*/
		return addr;
	},

	/**
	 * 登録情報をフィーチャIDを指定してポップアップ表示します.
	 * @param {String} layer レイヤID
	 * @param {Number} fid フィーチャID
	 * @param {[lon, lat]} center クリック位置(optional)
	 * @param {Array<Number>} bbox クリック位置の矩形範囲(optional)
	 * @param {Object} options そのほかオプション(optional)
	 */
	getContent: function(layer, fid, center, bbox, options) {
		// 引数チェック
		if(typeof layer=="undefined" || layer==null || layer=="") {
			console.warn(lang.__("Layer ID has not been specified."));
			return;
		}
		if(isNaN(parseFloat(fid)) || isFinite(fid)==false) {
			console.warn(lang.__("Feature ID is not specified in numeric."));
			return;
		}
		// 登録情報を取得
		var me = this;
		me.api.getContent(me.mapId, layer, fid, center, bbox, function(data) {
			if(data==null) {
				return;
			}
			else if(typeof data=="error"){
				console.warn("error!",args);
			}
			else{
				var contentsPopup = new SaigaiTask.Map.view.ContentsPopup(me);
				contentsPopup.show(layer, fid, data, center, bbox, options);
			}
		});
	},

	/**
	 * @param url URL
	 * @param title 画像タイトル
	 * @param maxw 最大幅
	 * @param maxh 最大高
	 */
	createImg: function(url, title, maxw, maxh) {
		var me = this;
		// ロード中の画像を生成
		var extImg = {
			xtype: 'image',
			src: me.saigaitaskServer+'/images/loading.gif',
			style: {
				width: '32px',
				height: '32px'
			}
		};
		var extImgObj = Ext.create('Ext.Img', extImg);

		// 画像を読み込み
		var img = new Image();
		//var imgResized = false;
		img.onload = function(){
			// DOMに要素ができるまで処理しない
			if (!extImgObj.getEl()) {
				setTimeout(img.onload, 100);
				return;
			}
			imgResized = true;
			// 画像をリサイズする
			var w = img.width;
			var h = img.height;
			if(typeof img.naturalWidth!='undefined') { // for Firefox, Safari, Chrome
				w = img.naturalWidth;
				h = img.naturalHeight;
			}
			// 最大サイズより大きい場合は縮小する
			var rate = Math.min(maxw/w, maxh/h);
			if(rate<1) {
				w = Math.round(w*rate);
				h = Math.round(h*rate);
			}
			// 変更がある場合のみ更新する(毎回更新するとafterlayoutイベントが発生して無限ループになる)
			if(w!=extImgObj.getWidth()) extImgObj.setWidth(w);
			if(h!=extImgObj.getHeight()) extImgObj.setHeight(h);
			if(extImgObj.src!=url) {
				extImgObj.setSrc(url);
			}
			// タイトルの設定
			if(typeof title!="undefined"&&title!=null) {
				extImgObj.getEl().set({title: title});
			}

			// 画像クリック時にライトボックス風に表示する
			extImgObj.getEl().dom.onclick = function() {
				var img = this;
				FalUtil.showImageWindow(img.src);
			};

			// TODO: ポップアップの画像を縦に中央揃えにする
		};
		img.src = url;

		window.extImgObj = extImgObj;

		return extImgObj;
	},

	/**
	 * 登録情報のWFSレイヤを追加する
	 * @param cid
	 * @param mid
	 * @param layerId
	 * @param options
	 * @param options.style
	 * @return {ol.layer.Vector} WFSレイヤ
	 */
	addContentsWFSLayer: function(cid,mid,layerId,options){
		// デフォルトオプションの生成
		var defaultOptions = {
			style: null
		};

		// 未指定のオプションをデフォルトで上書きする
		var op = {};
		Ext.applyIf(op, options);
		Ext.applyIf(op, defaultOptions);

		var me = this;
		var layerInfo = me.getLayerInfo(layerId);
		var ecommap = me.ecommaps[0];
		var url = ecommap.ecommapURL+"/wfs?";
		if(ecommap.wfsURL!=null) url = ecommap.wfsURL;
		url += "cid="+cid;
		var featureType = layerId;
		var featureNS = "";

		// filter を設定する
		var filter = null;
		if(layerInfo.timeSeriesType==SaigaiTask.Map.Layer.TimeSeriesType.HISTORY) {
			//filter
			var time = SaigaiTask.PageURL.getTime();
			if(!time) time = new Date();
			var iso8601Time = new Date(time).toISOString();
			// eコミマップ対応で、タイムゾーン分プラスする（getTimezonOffset が 負数-540 となるので実際には除算で足す）
			if(SaigaiTask.PageURL.CONFIG_SHIFT_TIMEZONE_OFFSET) {
				iso8601Time = new Date(time - time.getTimezoneOffset()*60*1000).toISOString();
			}
			filter = ol.format.filter.and(
				ol.format.filter.lessThanOrEqualTo("time_from", iso8601Time),
				ol.format.filter.greaterThanOrEqualTo("time_to", iso8601Time)
			);
		}

		// style
		var style = op.style;
		return this.addWFSLayer(url, featureType, featureNS, filter, style);
	},

	/**
	 * WFSレイヤを地図に追加する。
	 * @param url
	 * @param featureType
	 * @param featureNS
	 * @param filter
	 * @return {ol.layer.Vector} WFSレイヤ
	 */
	addWFSLayer: function(url, featureType, featureNS, filter, style){
		var me = this;

		var vectorSource = new ol.source.Vector({
			format: new ol.format.GeoJSON(),
			loader: function(extent, resolution, projection) {
				var proj = projection.getCode();
				var proxyURL = me.api.url.wfsProxyURL+encodeURIComponent(url);
				var featureRequest = new ol.format.WFS().writeGetFeature({
					srsName: 'EPSG:'+me.epsg,
					featureNS: featureNS,
					//featurePrefix: featureNS,
					featureTypes: [featureType],
					outputFormat: 'application/json',
					geometryName: 'the_geom',
					bbox: extent,
					filter: filter
				});
				var body = new XMLSerializer().serializeToString(featureRequest);
				var xhr = new XMLHttpRequest();
				xhr.open('POST', proxyURL);
				var onError = function() {
					//vectorSource.removeLoadedExtent(extent);
				}
				xhr.onerror = onError;
				xhr.onload = function() {
					if (xhr.status == 200) {
						vectorSource.addFeatures(
							vectorSource.getFormat().readFeatures(xhr.responseText));
					} else {
						onError();
					}
				}
				xhr.send(body);
			},
			strategy: ol.loadingstrategy.bbox
		});

		var wfs = new ol.layer.Vector({
			source: vectorSource,
			style: style
		});
		this.map.addLayer(wfs);
		return wfs;
	},

	/**
	 * 複数のコンテンツレイヤを登録する
	 * @param ecommap eコミマップ情報
	 */
	addContentsLayers: function(ecommap){
		return this.addContentsLayer(ecommap);
	},

	/**
	 * コンテンツレイヤを新しいレイヤで登録する。
	 * @param ecommap eコミマップ情報
	 */
	addContentsLayer: function(ecommap){
		var contentsLayerInfo = ecommap.contentsLayerInfo;
		if(contentsLayerInfo==null) {
			return null;
		}
		// フィルタ対象レイヤがあるかどうかチェック
		var hasFilterLayer = false;
		for(var idx=ecommap.contentsLayerInfos.length-1; 0<=idx; idx--) {
			var layerInfo = ecommap.contentsLayerInfos[idx];
			if(layerInfo.filterkey!=null || layerInfo.imported) {
				hasFilterLayer = true;
				break;
			}
		}
		// フィルタ対象レイヤがある場合はWMSレイヤを１つずつわける
		if(hasFilterLayer) {
			// 試しにレイヤ情報１つにつきレイヤを１つ作成する
			for(var idx=ecommap.contentsLayerInfos.length-1; 0<=idx; idx--) {
				var layerInfo = ecommap.contentsLayerInfos[idx];
				var contentsLayerInfo = ecommap.createContentsLayerInfo();
				contentsLayerInfo.appendChildLayerInfo(layerInfo);
				var isFilterLayer = layerInfo.filterkey!=null;
				// フィルタ対象レイヤの場合
				if(isFilterLayer) {
					// パラメータを設定
					contentsLayerInfo.params.filterlayer = layerInfo.layerId;
					contentsLayerInfo.params.filterkey = layerInfo.filterkey;
					contentsLayerInfo.params.grayout = layerInfo.grayout;
					// 空間検索範囲レイヤがあれば追加する
					if(layerInfo.hasSpatialLayer()) {
						layerInfo.createSpatialLayer();
					}
				}
				if (layerInfo.imported)
					contentsLayerInfo.opacity = layerInfo.opacity;
				var contentsLayer = new SaigaiTask.Map.Layer.WMSLayer(contentsLayerInfo);
				this.map.addLayer(contentsLayer);

				console.log("contensLayer.params");
				console.log(contentsLayer.params);

				// 自動リロード
				var reload = ecommap.mapInfo.reload;
				if(0<reload) {
					var timerId = setInterval(function(){
					}, reload*1000);
					ecommap.mapInfo.reloadkTimerId = timerId;
				}
			}
			return;
		}
		// 通常の場合は１つのWMSレイヤにすべてのレイヤを含める
		var contentsLayer = new SaigaiTask.Map.Layer.WMSLayer(contentsLayerInfo);
		this.map.addLayer(contentsLayer);

		console.log("contensLayer.params");
		console.log(contentsLayer.params);

		// 自動リロード
		var reload = ecommap.mapInfo.reload;
		if(0<reload) {
			var timerId = setInterval(function(){
			}, reload*1000);
			ecommap.mapInfo.reloadkTimerId = timerId;
		}

		return contentsLayer;
	},

	/**
	 * 登録情報レイヤのWMSのURLとレイヤの表示プロパティを取得する
	 * @deprecated もう使用しないがFeatureIdのフィルタは移設する必要がある？
	 * @param ecommapIdx eコミマップ情報インデックス
	 * @return オブジェクト ret
	 */
	getContentsWmsURLInfo: function(ecommapIdx){
		console.log("getContentsWmsURL");
		var ecommap = this.ecommaps[ecommapIdx];
		var mapInfo = ecommap.mapInfo;
		var contentsLayers = ecommap.contentsLayers;
		var layerAuthKeys = ecommap.layerAuthKeyMap;

		// 変数初期化
		var mapCid = mapInfo.communityId;
		var mapId = mapInfo.mapId;
		var layers="",keys="";
		var layerArray=[], keyArray=[];

		// 各レイヤの情報を取得する
		var visible = true;
		var layerId = null, layerAuthKey = null;
		for(var key in contentsLayers){
			console.log("contentsLayers["+key+"]");
			var contentsLayer = contentsLayers[key];
			layerId = contentsLayer.layerId;
			//var layerName = contentsLayer.name;
			//var contentsAttr = new Array(0);
			layerAuthKey = layerAuthKeys[layerId];
			console.log("visible: "+visible);
			console.log("layerId: "+layerId);
			console.log("layerAuthKey: "+layerAuthKey);
			if( layerId!=null && layerAuthKey!=null && contentsLayer.visibility==true ) {
				if(jQuery.inArray(layerId, layerArray)==-1) {
					layerArray.push(layerId);
					keyArray.push(layerAuthKey);
				}
			}
		}

		if(0<layerArray.length) {
			layers = layerArray.join(",");
			keys = keyArray.join(",");
		}

		if(layers.length==0){
			layers = layerId;
			keys = layerAuthKey;
			visible = false;
		}

		// wms URL
		var server = this.saigaitaskServer;
		var wmsBaseURL = server+this.url.wmsAuthURL;
		// フィーチャIDフィルタ
		var featureId = "";
		if(this.filter){
			var first = true;
			var filterLayerId = new Array();
			for(var layerId in this.filter){
				// レイヤIDが指定されていなければ次へ
				if(!layerId) continue;
				var featureIdList = this.filter[layerId];
				if(featureIdList){
					for(var idx in featureIdList){
						var fid = featureIdList[idx];
						if(first)first=false;
						else featureId += ",";
						featureId += layerId+"."+fid;
						filterLayerId.push(layerId);
					}
				}
			}
			// フィルタがあれば、レイヤは最低限のものだけにする
			if(0<filterLayerId.length){
				layers = filterLayerId.join(',');
				keys = new Array();
				for(var idx in filterLayerId){
					keys.push( layerAuthKeys[filterLayerId[idx]] );
				}
				keys = keys.join(',');
			}
		}
		//var wmsURL = wmsBaseURL+"?cid="+mapCid+"&mid="+mapId+"&keys="+keys+"&featureId="+featureId+"&";
		var wmsURL = wmsBaseURL+"?cid="+mapCid+"&mid="+mapId+"&featureId="+featureId+"&";

		var ret = {
				wmsURL: wmsURL,
				layers: layers,
				visibility: visible
		};
		console.log("ret");
		console.log(ret);
		return ret;
	},

	/**
	 * SLDファイルをhttpで取得します.
	 * @param mid
	 * @param layerId
	 * @return {String} SLD文字列
	 */
	getSLD: function(mid, layerId){
		return this.api.getSld(mid, layerId);
	},

	/**
	 * レイヤIDでレイヤ情報をマップ.
	 */
	getLayerMap: function(){
		var me = this;
		var layers = me.getAllLayers();
		var map = {};
		for(var idx in layers) {
			var layer = layers[idx];
			map[layer.layerId] = layer;
		}
		return map;
	},

	/**
	 * すべてのレイヤ情報を取得する.
	 * @returns {Array}
	 */
	getAllLayers: function(){
		var me = this;
		var ecommap = me.ecommaps[0];
		 return ecommap.baseLayers.concat(ecommap.contentsLayers).concat(ecommap.overlayLayers)
		 .concat(ecommap.referenceLayers);
	},

	redrawLayer: function(obj) {
		var me = this;
		if(typeof obj=="object") {
			if(!!obj.CLASS_NAME) {
				if(obj.CLASS_NAME=="SaigaiTask.Map.Layer.WMSLayer") {
					var layer = obj;
					if(layer!=null && typeof layer.refreshParams=="function") {
						// refreshParams でセットされる Visibility は、LayerInfo を見ているが、
						// 空間検索範囲の LayerInfo は元の方になっていて、
						// 場合によっては反転するためもとの状態を保持して再設定する
						var visibility = layer.getVisible();

						// 再読み込み
						success |= layer.refreshParams({
							nocache: true
						});

						layer.setVisible(visibility);
					}
					return success;
				}
				if(obj.CLASS_NAME=="SaigaiTask.Map.Layer.LayerInfo") {
					var success = false;
					var layerInfo = obj;
					var layers = []
					var layer = layerInfo.getLayer();
					if(layer!=null) {
						me.redrawContentsLayer(layer);
						layer = layerInfo.spatialLayer;
						if(layer!=null) {
							me.redrawContentsLayer(layer);
						}
					}
				}
			}
		}
		return false;
	},

	/**
	 * 登録情報レイヤを再描画する
	 * @deprecated
	 * @param ecommapIdx eコミマップ情報インデックス
	 * @return 再描画した場合は true
	 */
	redrawContentsLayer: function(obj){
		var me = this;

		if($.isNumeric(obj)) {
			var ecommapIdx = obj;
			var ecommap = me.ecommaps[ecommapIdx];
            var reloadedLayers = []; // 処理済み
            var layerInfos = ecommap.contentsLayers;
            for(var idx in layerInfos) {
                var contentsLayerInfo = layerInfos[idx];
                var layer = "getLayer" in contentsLayerInfo ? contentsLayerInfo.getLayer() : null;
                // 処理済みの場合
                if(layer!=null && reloadedLayers.indexOf(layer)!=-1) {
                    continue;
                }
                else reloadedLayers.push(layer);
                // リロード
                var reloaded = !!layer ? me.redrawLayer(layer) : false;
                // 空間検索範囲レイヤがあればリロード
                if(!!contentsLayerInfo.spatialLayer)
                	contentsLayerInfo.spatialLayer.getSource().changed(); //ol6 ol5(refresh)
                // リロードできなかった場合は、子レイヤのリロードを行う
                if(!reloaded) {
                    for(var idx in contentsLayerInfo.children) {
                        var child = contentsLayerInfo.children[idx];
                        var childLayer = "getLayer" in child ? child.getLayer() : null;
                        // 処理済みの場合
                        if(reloadedLayerInfos.indexOf(childLayer)!=-1) {
                            continue;
                        }
                        else reloadedLayerInfos.push(childLayer);
                        // リロード
                        reloaded = me.redrawLayer(childLayer);
                    }
                }
            }
		}
		else if(typeof obj=="object") {
			return me.redrawLayer(obj);
		}
		return false;
	},

	addBaseLayers: function(baseLayers){
		for( var key in baseLayers )
			this.addBaseLayer(baseLayers[key]);
	},

	/**
	 *
	 * @param layerInfo ベースレイヤ情報
	 */
	addBaseLayer: function(layerInfo){
		if( !layerInfo ) return;


		layer = SaigaiTask.Map.Layer.newLayerFromLayerInfo(layerInfo);
		if(layer instanceof SaigaiTask.Map.Layer.GoogleLayer) {
			if(typeof google == "undefined") {
				alert(lang.__("Set geocoder setting to Google's when to user Google Map."));
				return;
			}
		}


		// ベースレイヤを追加
		this.map.addLayer(layer);

		// レイヤの切り替え
		if(layerInfo.visibility) {
			this.setBaseLayer(layer);
		}

		this.baseLayer[layerInfo.layerId] = layer;

		// Googleレイヤがある場合、olgmを有効化
		if(layerInfo.type==SaigaiTask.Map.Layer.Type.GOOGLE && !this.olGM) {
			this.olGM = new olgm.OLGoogleMaps({map:this.map});
			this.olGM.activate();
		}
	},

	/**
	 * 登録情報レイヤで表示中のレイヤのIDを配列で取得します.
	 * @return {Array.<String>} 表示しているレイヤがない場合は空の配列
	 */
	getVisibleLayerIds: function() {
		var me = this;
		var layerIds = [];
		var ecommaps = me.ecommaps;
		for( var ecommapsKey in ecommaps ) {
			// レイヤが表示されているか調べる
			var ecommap = ecommaps[ecommapsKey];
			var contentsLayers = ecommap.contentsLayers;
			if(contentsLayers){
				for(var contentsLayersKey in contentsLayers){
					var contentsLayer = contentsLayers[contentsLayersKey];
					var layerId = contentsLayer.layerId;
					var visible = contentsLayer.visibility;
					if(visible){
						layerIds.push(layerId);
					}
				}
			}
		}
		return layerIds;
	},

	/**
	 * 登録情報レイヤで表示中のレイヤのスタイルIDを配列で取得します.
	 * @return {Array.<String>} 表示しているレイヤがない場合は空の配列
	 */
	getVisibleStyleIds: function() {
		var me = this;
		var styleIds = [];
		var ecommaps = me.ecommaps;
		for( var ecommapsKey in ecommaps ) {
			// レイヤが表示されているか調べる
			var ecommap = ecommaps[ecommapsKey];
			var contentsLayers = ecommap.contentsLayers;
			if(contentsLayers){
				for(var contentsLayersKey in contentsLayers){
					var contentsLayer = contentsLayers[contentsLayersKey];
					var styleId = contentsLayer.styleId;
					var visible = contentsLayer.visibility;
					if(visible){
						styleIds.push(styleId);
					}
				}
			}
		}
		return styleIds;
	},

	/**
		// KMLポップアップ
		var kmlLayerInfos = this.ecommaps[0].getLayerInfosByTypes([SaigaiTask.Map.Layer.Type.KML]);
		for(var idx in kmlLayerInfos) {
			var kmlLayerInfo = kmlLayerInfos[idx];
			if(!kmlLayerInfo.searchable) continue;
			var kmlLayer = kmlLayerInfo.getLayer();
			if(!kmlLayer.getVisible()) continue;
			var coord = ol.proj.transform(center, 'EPSG:4326', me.map.getView().getProjection());
			var kmlFeatures = kmlLayer.getSource().getFeaturesAtCoordinate(coord);
			if(0<kmlFeatures.length) {
				var kmlPopup = new SaigaiTask.Map.view.KMLPopup(me);
				kmlPopup.show(kmlFeatures[0], kmlLayerInfo);
				break;
			}
		}

	 * 検索対象のレイヤIDを取得します.
	 * @return {Array.<String>} 検索対象のレイヤがない場合は空の配列
	 */
	getSearchableLayerIds: function() {
		var me = this;
		var layerIds = [];
		var ecommaps = me.ecommaps;
		for( var ecommapsKey in ecommaps ) {
			// レイヤが表示されているか調べる
			var ecommap = ecommaps[ecommapsKey];
			var contentsLayers = ecommap.contentsLayers;
			if(contentsLayers){
				for(var contentsLayersKey in contentsLayers){
					var contentsLayer = contentsLayers[contentsLayersKey];
					var layerId = contentsLayer.layerId;
					if(contentsLayer.alwaysNotSearch==false && contentsLayer.searchable){
						layerIds.push(layerId);
					}
				}
			}
		}
		return layerIds;
	},

	/* 検索対象のレイヤのスタイルIDを取得します.
	 * @return {Array.<String>} 検索対象のレイヤがない場合は空の配列
	 */
	getSearchableStyleIds: function() {
		var me = this;
		var styleIds = [];
		var ecommaps = me.ecommaps;
		for( var ecommapsKey in ecommaps ) {
			// レイヤが表示されているか調べる
			var ecommap = ecommaps[ecommapsKey];
			var contentsLayers = ecommap.contentsLayers;
			if(contentsLayers){
				for(var contentsLayersKey in contentsLayers){
					var contentsLayer = contentsLayers[contentsLayersKey];
					var styleId = contentsLayer.styleId;
					if(contentsLayer.alwaysNotSearch==false && contentsLayer.searchable){
						styleIds.push(styleId);
					}
				}
			}
		}
		return styleIds;
	},

	/**
	 * レイヤIDからレイヤ情報を取得します.
	 * @param {String} layerId
	 * @return layerInfo
	 */
	getLayerInfo: function(layerId) {
		var layerInfo = null;
		var ecommaps = this.ecommaps;
		for( var ecommapsKey in ecommaps ) {
			var ecommap = ecommaps[ecommapsKey];
			var contentsLayers = ecommap.contentsLayers;
			for( var contentsLayersKey in contentsLayers ) {
				var contentsLayer = contentsLayers[contentsLayersKey];
				if( contentsLayer.layerId==layerId ) {
					layerInfo = contentsLayer;
					return layerInfo;
				}
			}
		}
		return null;
	},

	/**
	 *
	 * @param {Array<SaigaiTask.Map.Layer.LayerInfo>} レイヤ情報配列
	 */
	addLayers: function(layerInfos) {
		var me = this;
		for(var key in layerInfos) {
			var info = layerInfos[key];
			me.addLayer(info);
		}
	},
	/**
	 * レイヤを追加する
	 * @param {Object} obj ol.layer.Layer または SaigaiTask.Map.Layer.LayerInfo
	 */
	addLayer: function(obj) {
		var me = this;

		switch(obj.CLASS_NAME) {
		case "SaigaiTask.Map.Layer.LayerInfo":
			var layer = SaigaiTask.Map.Layer.newLayerFromLayerInfo(obj);
			// KMLLayer はKMLレイヤ内部で追加済みのため、addLayerの必要なし
			if(layer.CLASS_NAME!="SaigaiTask.Map.Layer.KMLLayer"
				/* 汎用レイヤグループは、addLayerの必要なし */
				&& layer.CLASS_NAME!="SaigaiTask.Map.Layer.Group") {
				me.map.addLayer(layer);
			}
			break;
		default:
			if(obj instanceof ol.layer.Base) {
				me.map.addLayer(obj);
			}
			break;
		}
	},

	/**
	 * 主題図項目レイヤ情報配列からレイヤを作成して追加します.
	 * @param referenceWMSLayerInfos 主題図項目レイヤ情報配列
	 * @param split false:１つのレイヤとして追加、true:子レイヤそれぞれで追加
	 */
	addReferenceLayer: function(referenceLayerInfos, split) {
		var me = this;
		if(!!!split) {
			this.addLayers(referenceLayerInfos);
		}
		else {
			var layerInfos = referenceLayerInfos;
			//for(var key in layerInfos) {
			for (var key = layerInfos.length - 1; key >= 0; key--) {
				var info = layerInfos[key];
				var childLayerInfos = info.children;

				//for(var key2 in childLayerInfos) {
				for (var key2 = childLayerInfos.length - 1; key2 >= 0; key2--) {
					var childLayerInfo = childLayerInfos[key2];
					childLayerInfo.wmsURL = info.wmsURL;
					me.addLayer(childLayerInfo);
				}
			}
		}
	},

	/**
	 * 主題図（画像）項目レイヤ情報配列からレイヤを作成して追加します.
	 * @param overlayLayerInfos 主題図（画像）項目レイヤ情報配列
	 */
	addOverlayLayer: function(_overlayLayerInfos) {
		var overlayLayerInfos = [].concat(_overlayLayerInfos).reverse();
		for(var key in overlayLayerInfos) {
			var info = overlayLayerInfos[key];

			// レイヤを追加
			var layer = null;
			if (info.type == SaigaiTask.Map.Layer.Type.OVERLAY_XYZ)
				layer = new SaigaiTask.Map.Layer.XYZLayer(info);
			else if (info.type == SaigaiTask.Map.Layer.Type.OVERLAY_WMTS)
				layer = new SaigaiTask.Map.Layer.WMTSLayer(info);
			else
				layer = new SaigaiTask.Map.Layer.WMSLayer(info);
			this.map.addLayer(layer);
		}
	},

	/**
	 * 外部地図(ArcGIS)レイヤ情報配列からレイヤを作成して追加します.
	 * @param externalMapWMSLayerInfos 外部地図レイヤ情報配列
	 */
	addArcGISLayer: function(arcgisLayerInfos) {
		var me = this;
		var layers = [];
		for(var key in arcgisLayerInfos) {
			var info = arcgisLayerInfos[key];
			var layer = SaigaiTask.Map.Layer.newLayerFromLayerInfo(info);
			layers.push(layer);
		}

		// 先に追加したものが下になるので、逆順にする
		layers.reverse();
		me.addLayers(layers);
	},

	/**
	 * 外部地図レイヤ情報配列からレイヤを作成して追加します.
	 * @param externalMapWMSLayerInfos 外部地図レイヤ情報配列
	 * @param split false:１つのレイヤとして追加、true:子レイヤそれぞれで追加
	 */
	addExternalMapLayer: function(externalMapLayerInfos, split) {
		var me = this;
		var layers = [];
		for(var key in externalMapLayerInfos) {
			var info = externalMapLayerInfos[key];
			if(!!!split/* || info.type==SaigaiTask.Map.Layer.Type.EXTERNAL_MAP_XYZ*/
					 || info.type==SaigaiTask.Map.Layer.Type.EXTERNAL_MAP_WMS_OVERLAY ) {
				var layer = SaigaiTask.Map.Layer.newLayerFromLayerInfo(info);
				layers.push(layer);
			}
			else {
				var childLayerInfos = info.children;
				for(var key2 in childLayerInfos) {
					var childLayerInfo = childLayerInfos[key2];
					if (childLayerInfo.type != SaigaiTask.Map.Layer.Type.EXTERNAL_MAP_XYZ)
						if(info.wmsURL!=null) childLayerInfo.wmsURL = info.wmsURL;
					if (childLayerInfo.type != SaigaiTask.Map.Layer.Type.EXTERNAL_MAP_WMS) {
						var layer = SaigaiTask.Map.Layer.newLayerFromLayerInfo(childLayerInfo);
						layers.push(layer);
					}
				}
			}
		}

		// 先に追加したものが下になるので、逆順にする
		layers.reverse();
		me.addLayers(layers);
	},

	replaceHref: function(str) {
		return str.replace(/(https?\:\/\/[^\s|<]+)/ig, '<a href="#" onclick="openWin(\'$1\'); return false;">$1</a>');
	},



	getFilterFeatureIdsByForm: function(formId){
		// フィルターを更新する
		var responseText = SaigaiTask.Map.util.jQueryUtil.submitForm('#'+formId);
		var json = eval("("+responseText+")");
		this.filter = json;
		console.log(json);

		// 登録情報をすべて再描画する
		for(var idx=0; idx<this.ecommaps.length; idx++){
			this.redrawContentsLayer(idx);
		}
	},

	/**
	 * 描画用ツールバーを表示します.
	 * @param {Object} toolbarOptions
	 * @return {Ext.toolbar.Toolbar} ツールバー
	 */
	initDrawToolbar: function(toolbarOptions) {
		var me = this;
		return new SaigaiTask.Map.view.DrawToolbar(me, toolbarOptions);
	},

	readFeatureGeometryValue: function(selector){
		var wkt = jQuery(selector).val();
		var features = null;
		if(typeof wkt!="undefined"){
			var wktFormat = new ol.format.WKT();
			features = wktFormat.readFeature(wkt);
		}
		return features;
	},

	/**
	 * jQueryを使います。
	 * フィーチャの値を指定クラスに書き込む
	 * @param feature
	 */
	writeFeatureGeometoryValue: function(feature){
		if(!feature) return;
		var me = this;
		var wkt = me.getWKT(feature);
		var featureId = feature.fid;
		switch(feature.getGeometry().CLASS_NAME){
		case "ol.geom.Point":
		case "ol.geom.LineString":
		case "ol.geom.Polygon": // 四角形も含む
		default:
			// 値を書き込む
			if(me.usejQuery){
				var c = "."+featureId;
				var jqueryObj = jQuery(c);
				jqueryObj.val(wkt);
			}
			break;
		}
	},

	/**
	 * フィーチャをWKTで取得します.
	 * @param feature フィーチャ
	 * @returns wkt なければ null
	 */
	getWKT: function(feature) {
		if(!feature) return;
		feature = feature.clone();
		var geometry = feature.getGeometry();
		var wkt = null;
		switch(geometry.CLASS_NAME){
		case "ol.geom.Point":
		case "ol.geom.LineString":
		case "ol.geom.Polygon": // 四角形も含む
		default:
			feature.getGeometry().transform(ol.proj.get("EPSG:"+this.epsg), ol.proj.get("EPSG:4326"));
			var wktFormat = new ol.format.WKT();
			wkt = wktFormat.writeFeature(feature.getGeometry() instanceof ol.geom.Circle ? (function(){feature.setGeometry(ol.geom.Polygon.fromCircle(feature.getGeometry())); return feature;})() : feature);
			break;
		}
		return wkt;
	},

	//=====================================================================
	//イベントの自動バインド
	//=====================================================================
	/**
	 * jQuery を使ってクリックイベントを指定のクラスに追加する
	 */
	bindMapEvent: function(){
		if(!this.usejQuery)return;
		// jQuery の初期化関数でイベントをバインドする
		var m = this;
		jQuery(document).ready(function(){
			var mClass = m.div;
			// zoom in
			var zoomInClass = "."+mClass+"ZoomIn";
			console.log("zoomInClass: "+zoomInClass);
			var zoomInElems = jQuery(zoomInClass);
			zoomInElems.each(function(){
				jQuery(this).click(function(){
					m.zoomIn();
				});
			});
			// zoom out
			var zoomOutClass = "."+mClass+"ZoomOut";
			console.log("zoomOutClass: "+zoomOutClass);
			var zoomOutElems = jQuery(zoomOutClass);
			zoomOutElems.each(function(){
				jQuery(this).click(function(){
					m.zoomOut();
				});
			});
			// 選択
			var navigationClass = "."+mClass+"Navigation";
			console.log("navigationClass: "+navigationClass);
			navigationElems = jQuery(navigationClass);
			navigationElems.each(function(){
				jQuery(this).click(function(){
					m.setNavigationControlActivation(true);
				});
			});
			// 移動
			var moveClass = "."+mClass+"Move";
			console.log("moveClass: "+moveClass);
			moveElems = jQuery(moveClass);
			moveElems.each(function(){
				jQuery(this).click(function(){
					m.setDragPanControlActivation(true);
				});
			});

		});
	},

	//=====================================================================
	//ol.Mapラッパーメソッド
	//=====================================================================

	/** control **/
	/**
	 * コントローラをMapに追加する
	 * キーがあれば連想配列に保存する
	 * @param control コントローラ
	 * @param key 連想配列のキー
	 */
	addControl: function(control, key) {
		if(typeof key!='undefined'){
			this.controls[key]=control;
		}
		return this.map.addControl(control);
	},

	setControlActivation: function(control,activation) {
		if(activation)return me.stmap.map.addInteraction(control);
		else return me.stmap.map.removeInteraction(control);
	},


	getControl: function(controlClass) {
		var me = this;
		var control = null;
		me.map.getControls().forEach(function(_control){
			if(_control instanceof controlClass) {
				control = _control;
			}
		});
		return control;
	},

	getInteraction: function(interactionClass) {
		var me = this;
		var interaction = null;
		me.map.getInteractions().forEach(function(_interaction){
			if(_interaction instanceof interactionClass) {
				interaction = _interaction;
			}
		});
		return interaction;
	},

	getDoubleClickZoomInteraction: function() {
		var me = this;
		if(!me.interactions) me.interactions = {};
		var key = "doubleClickZoom";
		var interactionClass = ol.interaction.DoubleClickZoom;
		if(!me.interactions[key]) {
			me.interactions[key] = me.getInteraction(interactionClass);
		}
		return me.interactions[key];
	},
	getNavigationControlKey: function() {
		return "navigation";
	},

	/**
	 * マウス操作コントロールをすべて解除して選択コントロールにする
	 * マウスカーソルの変更にjQueryを使います。
	 */
	deactivateMouseControl: function() {
		this.setNavigationControlActivation(false); // 選択
		this.setDragPanControlActivation(false); // 移動

		// マウスカーソル
		if(this.usejQuery){
			jQuery("#"+this.div).css("cursor","default");
		}
	},

	/**
	 * 選択
	 */
	setNavigationControlActivation: function(activation) {
		var key = this.getNavigationControlKey();
		var control = this.controls[key];
		if(!control)return;
		if(typeof activation=="undefined"){
			// 指定がなければ反転する
			activation = !control.getActive();
		}

		if(activation){
			this.deactivateMouseControl();
		}

		return this.setControlActivation(control, activation);
	},

	/**
	 * 移動
	 * マウスカーソルの変更にjQueryを使います。
	 */
	setDragPanControlActivation: function(activation) {
		var key = this.getNavigationControlKey();
		var control = this.controls[key];
		if(!control)return;
		if(typeof activation=="undefined"){
			// 指定がなければ反転する
			activation = !control.getActive();
		}

		if(activation){
			this.deactivateMouseControl();
			// マウスカーソル
			if(this.usejQuery){
				jQuery("#"+this.div).css("cursor","move");
			}
		}
		return this.setControlActivation(control, activation);
	},

	/**
	 * 中心位置をWGS84で取得します.
	 * @return {[lon, lat]} EPSG:4326のLonLat
	 */
	getCenter: function() {
		var center = this.map.getView().getCenter();
		if(center==null || isNaN(center[0]) || isNaN(center[1])) return null;
		return ol.proj.transform(center, this.map.getView().getProjection(), ol.proj.get("EPSG:4326"));
	},

	/**
	 * @param {[lon, lat]} EPSG:4326のLonLat
	 */
	setCenter: function(lonlat, zoomLevel) {
		if(typeof lonlat[0]=="string") lonlat[0] = parseFloat(lonlat[0]);
        if(typeof lonlat[1]=="string") lonlat[1] = parseFloat(lonlat[1]);
		lonlat = ol.proj.transform(lonlat, ol.proj.get("EPSG:4326"), this.map.getView().getProjection());

		//popup表示の場合にのみlevelを15で表示
		if(SaigaiTask.Map.util.CommonUtil.getParameter("popup")!=null || this.options.popupid!=null){
			zoomLevel = 15;//とりあえず15に固定
			this.map.getView().setCenter(lonlat); if(!!zoomLevel)this.map.getView().setZoom(zoomLevel); return;
		}else{
			this.map.getView().setCenter(lonlat); if(!!zoomLevel)this.map.getView().setZoom(zoomLevel); return;
		}
	},

	// zoom
	zoomTo: function(zoom) {
		return this.map.getView().setZoom(zoom);
	},
	/**
	 *
	 * @param {[l, b, r, t]} bounds EPSG:4326のbounds
	 * @param nearest
	 */
	zoomToExtent: function(bounds,nearest) {
		// 投影法の変換
		bounds = ol.proj.transformExtent(bounds, ol.proj.get("EPSG:4326"), this.map.getView().getProjection());
		// zoomToExtent
		if(this.map.getLayers().getLength()!=0) {
			return this.map.getView().fit(bounds, {nearest:nearest});
		}
		return null;
	},
	getLayer: function(idx) {
		var layers = this.map.layers;
		var layer = layers[idx];
		return layer;
	},

	// layer visibility
	setLayerVisibility: function(idx,visibility) {
		var layer = this.getLayer(idx);
		layer.setVisible(visibility);
	},
	getLayerVisibility: function(idx) {
		var layer = this.getLayer(idx);
		return layer.getVisible();
	},
	toggleLayerVisibility: function(idx) {
		var visibility = ! this.getLayerVisibility(idx);
		this.setLayerVisibility(idx,visibility);
	},
	/**
	 * 指定レイヤを最前面に表示する
	 * @param {ol.layer.Layer} layer
	 */
	toFront: function(layer) {
		var me = this;
		var map = me.map;
		map.removeLayer(layer);
		map.addLayer(layer);
	},
	/**
	 * ベースレイヤを切り替える
	 * @param 切り替えたいベースレイヤのID
	 */
	setBaseLayerById: function(layerId) {
		if(layerId){
			var layer = this.baseLayer[layerId];
			return this.setBaseLayer(layer);
		}
	},
	/**
	 * ベースレイヤを切り替える
	 * @param 切り替えたいベースレイヤ
	 */
	setBaseLayer: function(layer) {
		if(layer){
			// visibility を更新
			var ecommap = this.ecommaps[0];
			var baseLayerInfos = ecommap.getBaseLayerInfos();
			for(var idx in baseLayerInfos) {
				var baseLayerInfo = baseLayerInfos[idx];
				baseLayerInfo.setVisible(layer.layerInfo.layerId==baseLayerInfo.layerId);
			}
			//this.map.baseLayer.layerInfo.visibility = false;
			//layer.layerInfo.visibility = true;
			this.map.baseLayer = layer;
		}
	},
	/**
	 * コンテンツレイヤ情報を取得する
	 * @param ecommapIdx eコミマップ情報インデックス
	 * @param layerId 登録情報レイヤID
	 * @return 登録情報レイヤの情報
	 */
	findContentsLayerInfo: function(ecommapIdx, layerId) {
		var ecommap = this.ecommaps[ecommapIdx];
		var contentsLayers = ecommap.contentsLayers;
		for(var key in contentsLayers){
			var layer = contentsLayers[key];
			if(layer.layerId==layerId) return layer;
		}
		return null;
	},
	/**
	 * レイヤの検索対象フラグを設定します.
	 * @param {String} layerId
	 * @param {Boolean} searchable 検索に含めるかどうか
	 */
	setLayerSearchable: function(layerId, searchable) {
		var me = this;
		var layerInfo = me.getLayerInfo(layerId);
		if(layerInfo!=null) {
			layerInfo.searchable = searchable;
		}
	},

	/** <span class="ja">度単位の解像度を地図の解像度に変更 </span><span class="en">Convert map resolution to degree unit</span>*/
	toMapResolution: function(reso) {
		if (this.epsg == 4326) return reso;
		var mapProj = this.map.getView().getProjection();
		return reso * ol.proj.Units.METERS_PER_UNIT.degrees/ol.proj.Units.METERS_PER_UNIT[mapProj.getUnits()];
	},

	////////////////////////////////////////////////////////////////
	/** 地図のdivをfocusして地図外のfocusを解除 */
	focus : function()
	{
		this.map.div.tabIndex = 0;
		this.map.div.focus();
	},
	/** 地図がfocusされているか */
	isFocus : function()
	{
		return document.activeElement == this.map.div;
	}

});

/**
 * SVNリビジョン番号
 * @type {Number}
 */
SaigaiTask.Map.version = Number("$Revision: 6451 $".split(" ")[1]);

/**
 * srcからdestにプロパティをコピーします.
 * @param {Object} dest
 * @param {Object} src
 */
SaigaiTask.Map.copy = function(dest, src){
	if(src==null) return;
	if(dest==null) return;

	for(var property in src) {
		dest[property] = src[property];
	}
};

/**
 * destのundefinedまたはnullのプロパティをコピーします.
 * @param dest
 * @param src
 */
SaigaiTask.Map.extend = function(dest, src){
	if(src==null) return;
	if(dest==null) return;

	for(var property in src) {
		if(typeof dest[property]=="undefined"||dest[property]==null) {
			dest[property] = src[property];
		}
	}
};

/**
 */

/**
 * オブジェクトをSAStrutsのクエリ文字列に変換する.
 * @param {Object} obj
 * @return {String} クエリ文字列
 */
SaigaiTask.Map.param = function(obj) {
	var prefix =null;
	var params = [];
	var add = function(key, value) {
		value = value == null ? "" : value;
		params[params.length] = encodeURIComponent(key) + "=" + encodeURIComponent(value);
	};
	/**
	 * @param prefix HTTPリクエストパラメータ名
	 * @param obj HTTPリクエストパラメータ値
	 */
	var buildParams = function(prefix, obj) {
		if(jQuery.isArray(obj)) {
			jQuery.each(obj, function(idx, value) {
				buildParams(prefix+"["+idx+"]", value);
			});
		}
		else if(jQuery.type(obj)==="object") {
			var name = null;
			for(name in obj) {
				buildParams(prefix+"."+name, obj[name]);
			}
		}
		else {
			add(prefix, obj);
		}
	};

	for(prefix in obj) {
		buildParams(prefix, obj[prefix]);
	}

	return params.join("&").replace(/%20/g, "+");
};

