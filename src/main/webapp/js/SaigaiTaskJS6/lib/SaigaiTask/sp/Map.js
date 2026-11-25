
/**
 * PC 版の Map クラスを継承
 * @requires SaigaiTask/Class.js
 * @requires SaigaiTask/Map.js
 */
SaigaiTask.sp = {};
SaigaiTask.sp.Map = new SaigaiTask.Class(SaigaiTask.Map, {
	view: {},

	options: null,

	/**
	 * 地図投影法のEPSGコード
	 */
	epsg: 4326,

	/**
	 * パネルなどのコンポネーント保存用オブジェクト
	 * @type {Object<String, *>}
	 */
	components: {
		/**
		 * 各パネルを配置するためのメインパネルのコンテナ
		 * @type {SaigaiTask.Map.view.MainPanel}
		 */
		mainpanel: {
			legend: {}
		},

		/**
		 * 登録情報ウィンドウ
		 * @type {SaigaiTask.Map.view.ContentsFormWindow}
		 */
		contentsFormWindow: null
	},

	// click
	clickBuffer: 30,

	/**
	 * 地図アイコン
	 * @type {SaigaiTask.Map.Icon}
	 */
	icon: null,

	// 複数地物クリック時のレイヤ優先順序
	layerPriority: {},

	//=====================================================================
	// コンストラクタ
	//=====================================================================
	/**
	 * 初期化
	 * @param {String} div 地図表示する divのID
	 * @param {SaigaiTask.Map.model.InitOptions} initOptions 初期化オプション
	 */
	initialize: function(div, initOptions) {
		var me = this;

		// オプション設定
		var options = {
			epsg: 4326
		};
		SaigaiTask.Map.copy(options, initOptions);
		me.options = options;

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
			// 投影法
			me.epsg = options.epsg;
			// ジオコーダ
			if(options.geocoder!=null) {
				me.geocoder = options.geocoder;
			}
		}

		me.baseLayer = new Object();

		// ol.Map option
		var mapOptions = {
			tileManager: null,
			// controls: [],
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
		this.map=new ol.Map({
			interactions:
				ol.interaction.defaults({
					altShiftDragRotate: false,
					pinchRotate: false
			}),
			target: div,
			layers: [],
			view:new ol.View({
				center: [0, 0],
				zoom: 0,
				constrainResolution: true
			})
		});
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
					' style="width:1.375em; height:1.375em;">';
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
					' style="width:1.375em; height:1.375em;">';
				button.onclick = function() {
					me.map.zoomMyplace();
				};
				// ZoomIn(+)とZoomOut(-)の間に追加する
				var zoomOutButton = control.element.getElementsByClassName("ol-zoom-out")[0];
				control.element.insertBefore(button, zoomOutButton);
			}
		});

		// スケール
		var scaleLineControl = new ol.control.ScaleLine();
		me.addControl(scaleLineControl);
		// 中心にカーソルを表示
		var centerCursorControl = new ol.control.CenterCursor();
		me.addControl(centerCursorControl);

		// イベントハンドラ
		me.clickHandler = me.addSingleClickHandler(function(evt) {
			me.onMapClick(evt);
		});

		// 地図を表示
		me.reloadMap(initOptions);
	},

	// 地図を表示
	reloadMap: function(option) {
		var me = this;

		// 既存のレイヤを全部削除する
		me.map.setLayers([]);

		// 全レイヤを追加する
		me.ecommaps = [];
		option.ecommapInfo.stmap = me;
		me.mapId = option.ecommapInfo.mapInfo.mapId;
		var ecommap = new SaigaiTask.Map.EcommapInfo(option.ecommapInfo);
		me.registEcommapInfo(ecommap, null, null, option.initHome);
	},

	/**
	 * eコミ情報を地図へ登録
	 * @param {SaigaiTask.Map.EcommapInfo} ecommap eコミ情報
	 */
	registEcommapInfo: function(ecommap, lids, olids, initHome) {
		var me = this;

		// eコミマップ情報を取得
		me.ecommaps.push(ecommap);
		var ecommapIdx = me.ecommaps.length-1;
		ecommap.ecommapIdx = ecommapIdx;

		// epsg 再設定
		me.setEpsg(ecommap.epsg, ecommap.scales);

		// ベースレイヤ 初期化
		var baseLayers = ecommap.getBaseLayerInfos();
		me.addBaseLayers(baseLayers);
		// 主題図（画像）項目レイヤ初期化
		var overlayLayerInfos = ecommap.getOverlayLayerInfos();
		me.addOverlayLayer(overlayLayerInfos);
		// 外部地図レイヤ初期化
		var externalMapLayerInfos = ecommap.getExternalMapLayerInfos();
		me.addExternalMapLayer(externalMapLayerInfos, /*split*/true);
		// 主題図項目レイヤ初期化
		var referenceLayerInfos = ecommap.getReferenceLayerInfos();
		me.addReferenceLayer(referenceLayerInfos, /*split*/true);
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
		if (initHome)
			me.initHome();

		// ベースレイヤをセットする
		var baseLayer = baseLayers[0];
		for (var idx in baseLayers) {
			if(baseLayers[idx].visibility) {
				baseLayer = baseLayers[idx];
				break;
			}
		}
		me.setBaseLayerById(baseLayer.layerId);

		// 複数地物クリック時の優先順序
		ecommap.contentsLayers.forEach(function(layer) {
			me.layerPriority[layer.layerId] =
				layer.layerId == ecommap.menuTableLayer ? 4 :
				layer.geomType.endsWith('POINT') ? 3 :
				layer.geomType.endsWith('LINESTRING') ? 2 : 1;
		});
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
		if(popup==null) {
			// パラメータに指定があれば中心位置を移動する
			var initCenter = /*SaigaiTask.PageURL.getInitCenter()*/null;
			if(initCenter!=null) {
				map.setCenter(initCenter);
			}
			// パラメータに指定があればズームする
			var initZoom = /*SaigaiTask.PageURL.getInitZoom()*/null;
			if(isFinite(initZoom) && 0<initZoom) {
				map.map.getView().setZoom(initZoom);
			}
		}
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
		/*
		if(layerIds.length==0){
			// 外部参照レイヤを検索
			var refcontentsPopup = new SaigaiTask.Map.view.RefContentsPopup(me);
			refcontentsPopup.getReferenceFeatureInfo(center, bbox);
			return;
		}
		*/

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
							isFilter = jQuery.inArray(featureId, filterFeatureIds) == -1;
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
				args.type=me.EventType.clicksearch;
				me.dispatchEvent(args);

				// ポップアップはイベントからも制御できる
				if(args.executePopup) {
					// 結果をポップアップする
					if (result[1].length == 1) {
						//一つの場合は、コンテンツを再取得してポップアップ
						me.getContent(result[1][0][0], result[1][0][1], center, bbox, {
							pinned: pinned
						});
					} else if (result[1].length > 1) {
						/*
						//一覧をポップアップ
						var listPopup = new SaigaiTask.Map.view.ListPopup(me);
						listPopup.show(center, bbox, result, pinned);
						*/
						// 優先順位の高いものを選択する
						var inx = 0;
						var maxPrio = 0;
						for (var i = 0; i < result[1].length; i++) {
							if (me.layerPriority[result[1][i][0]] > maxPrio) {
								inx = i;
								maxPrio = me.layerPriority[result[1][i][0]];
							}
						}
						me.getContent(result[1][inx][0], result[1][inx][1], center, bbox, {
							pinned: pinned
						});
					}/* else {
						// 外部参照レイヤを検索
						var refcontentsPopup = new SaigaiTask.Map.view.RefContentsPopup(me);
						refcontentsPopup.getReferenceFeatureInfo(center, bbox);
					}*/
				};

				mapDiv.css("cursor", "default");

			},
			error: function() {
				mapDiv.css("cursor", "default");
			}
		});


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
		var me = this;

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
				var layerInfo = me.layerInfo = me.getLayerInfo(layer);
				var wkt = data.geom[0];
				var wktFormat = new ol.format.WKT();
				var feature = wktFormat.readFeature(wkt);
				new SaigaiTask.sp.Map.view.SpContentsFormWindow({
					stmap: me,
					layerInfo: layerInfo,
					fid: fid,
					lonlat: center,
					feature: feature,
					content: data
				});
//				if (layerInfo.editable)
//					$('#sp-button-move > span').trigger('click');
			}
		});
	},

});
