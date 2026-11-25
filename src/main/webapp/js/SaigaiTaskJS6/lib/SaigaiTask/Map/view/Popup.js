/**
 * ol5のポップアップをExtJSを使って表示するクラスです.
 * @class SaigaiTask.Map.view.Popup
 * @requires SaigaiTask/Map/view.js
 */
SaigaiTask.Map.view.Popup = new SaigaiTask.Class({

	/**
	 * ポップアップ
	 * @type {ol.Overlay}
	 */
	popup: null,

	/**
	 * ポップアップのコンテンツ表示用パネル
	 * @type {Ext.panel.Panel}
	 */
	panel: null,

	initialize: function() {
	},

	/**
	 * ユニークなIDを生成する.
	 * PopupManager が使用する.
	 */
	createPopupId: function() {
		return 'extpopup-'+Ext.id();
	},

	/**
	 * ExtJS のパネル付きでポップアップを表示する
	 * @param {Object<String, *>} options オプション
	 * @param {Object<String, *>} options.searchButtonInfo 検索ボタンのオプション
	 * @param {String} options.searchButtonInfo.url 検索をリクエストするURL
	 * @param {Number} options.searchButtonInfo.mid 検索対象の地図ID
	 * @param {Array<Object.<String, *>>} options.searchButtonInfo.contentsLayers 検索対象の登録情報レイヤ情報の配列
	 * @return {OpenLayer.Popup}
	 */
	showExtPopup: function(options){
		var me = this;
		// オプション
		var map = options.map;
		var stmap = map;
		var olmap = options.olmap;
		var center = options.center;
		var items = options.items;
		var toolbarData = options.toolbarData;
		//var panelWidth = options.panelWidth;
		var title = options.title;
		var pinned = (options.pinned==true);
		console.log('options');
		console.log(options);

		// ポップアップ表示
		var popupLonLat = center;
		var size = options.size;
		var popupId = this.createPopupId();
		popupLonLat = ol.proj.transform(popupLonLat, ol.proj.get("EPSG:4326"), olmap.getView().getProjection());
		var popup = me.popup = new ol.Overlay({
			element: $("<div id='"+popupId+"' class='ol-popup'></div>").get(0),
			autoPan: false, // 標準のpanIntoViewだと位置がずれるので使用しない
			//autoPanAnimation: {duration: 250}
		});
		olmap.addOverlay(popup);
		popup.setPosition(popupLonLat);
		$(popup.getElement()).hide();

		// ポップアップマネージャーに追加
		var popupManager = map.popupManager;
		if(popupManager==null) { // 未定義なら作成
			popupManager = new SaigaiTask.Map.control.PopupManager(map);
		}
		popupManager.add(popup);
		if(pinned) {
			popupManager.pin(popup);
		}

		/**
		 * リンクを開く.
		 * ThickBoxも対応
		 */
		var openLink = function(url, TB_iframe) {
			if(url){
				var urlObj = SaigaiTask.parseURL(url);
				if(typeof urlObj.searchObject.time!="undefined") {
					var time = urlObj.searchObject.time;
					if(time=="") {
						// 時間パラメータの付与
						var time = SaigaiTask.PageURL.getTime();
						if(!!time) {
							var iso8601Time = time.toISOString();
							// eコミマップ対応で、タイムゾーン分プラスする（getTimezonOffset が 負数-540 となるので実際には除算で足す）
							if(SaigaiTask.PageURL.CONFIG_SHIFT_TIMEZONE_OFFSET) {
								iso8601Time = new Date(time - time.getTimezoneOffset()*60*1000).toISOString();
							}
							// url に timeパラメータ付与
							time = iso8601Time;
							urlObj.searchObject.time = iso8601Time;
							url =  urlObj.toURL();
						}
					}
				}

				if(typeof TB_iframe!="undefined"){
					if(TB_iframe){
						if (url.indexOf('?') > 0)
							url = url + "&TB_iframe=false&width=950&height=700";
						else
							url = url + "?TB_iframe=true&width=950&height=700";
					}
					tb_show(/*caption*/"", url);
				}
				else {
					window.open(url);
				}
			}
		};

		// ツールバーの準備
		var toolbar = null;
		if(toolbarData){
			toolbar = new Array();

			// データの準備
			var buttonDataArray = new Array();
			if(jQuery.isArray(toolbarData.buttons)){
				buttonDataArray = buttonDataArray.concat(toolbarData.buttons);
			};

			for(var buttonDataArrayKey in buttonDataArray){
				var buttonData = buttonDataArray[buttonDataArrayKey];
				var opened = false;
				var button = (function(buttonData){
					var button = null;
					switch(buttonData.type){
					case "link":
						var handler = function(){
							openLink(buttonData.url, buttonData.TB_iframe);
						};
						button = Ext.create("Ext.Button", {
							text: buttonData.text,
							iconCls:'file-icon',
							enableToggle: false,
							handler: handler
						});
						// リンクを開くならポップアップを表示しないで処理を抜ける
						if(buttonData.open) {
							handler();
							opened = true;
						}
						break;
					case "search":
						break;
					default:
						button = Ext.create("Ext.Button", buttonData);
						break;
					}
					return button;
				})(buttonData);
				if(opened) return;
				toolbar.push(button);
			}
			// 検索ボタンの作成
			if(SaigaiTask.Map.view.Popup.searchButton) {
				var button = Ext.create("Ext.Button", {
					//text: buttonData.text,
					text: lang.__("Search"),
					iconCls:'search-icon',
					enableToggle: false,

					// 検索ダイアログを表示する
					handler: function() {
						if(stmap.popupManager!=null) {
							stmap.popupManager.closeAll();
						}
						var contentsSearchView = new SaigaiTask.Map.view.ContentsSearch(map);
						contentsSearchView.show({
							searchForm: options
						});
					}
				});
				toolbar.push(button);
			}
		}

		Ext.onReady(function(){
			$(popup.getElement()).show();

			popup.marginLeft=10;
			popup.marginRight=10;
			popup.marginTop=10;
			popup.marginBottom=50;
			padding=8;
			//var margin = 40+16; // バルーンマージン（バルーン余白分）
			var mapMaxWidth = olmap.getSize()[0] - padding*2 - (popup.marginLeft+popup.marginRight);
			var mapMaxHeight = olmap.getSize()[1] - padding*2 - (popup.marginTop+popup.marginBottom) - 11; // -11 はバルーンが地物を指している部分の高さ
			var maxWidth = mapMaxWidth;
			var maxHeight = mapMaxHeight;

			// セッションからパネルのサイズを取得する
			var panelWidth = Number(sessionStorage.getItem('panelWidth'));
			var panelHeight = Number(sessionStorage.getItem('panelHeight'));
			// セッションに保存されていない場合は、初期値を代入する
			if (panelWidth == 0) panelWidth = 250;
			if (panelHeight == 0) panelHeight = 250;

			// パネルを追加
			me.panel = Ext.create("Ext.panel.Panel", {
				// 右上からのリサイズを可能にする
				resizable: true,
				resizeHandles: 'n e ne',
				renderTo: popupId,
				// widthの指定が無ければ最大とする
				width: typeof panelWidth=="undefined" ? maxWidth : panelWidth,
				// heightの指定
				height: panelHeight,
				autoScroll: true,
				maxWidth: maxWidth,
				maxHeight: maxHeight<600 ? maxHeight : 600, // バルーンの画像が 600px までしか対応していない
				collapsible: true,
				// headers
				title: (typeof title!="undefined"&&title!=null) ? title : "",//'ポップアップ',
				header: true,
				tools: [{
					type: 'pin',
					hidden: pinned,
					handler: function(event, toolEl, owner, tool) {
						// pin
						popupManager.pin(popup);
						// unpin に切替
						tool.hide();
						owner.child('tool[type=unpin]').show();
					}
				}, {
					type: 'unpin',
					hidden: !pinned,
					handler: function(event, toolEl, owner, tool) {
						// unpin
						popupManager.unpin(popup);
						// pin に切替
						tool.hide();
						owner.child('tool[type=pin]').show();
					}
				}, {
					type: 'close',
					handler: function(event, toolEl, owner, tool) {
						popupManager.close(popup);
					}
				}],
				tbar: toolbar,
				// body
				layout: {
					type: 'vbox',
					align: 'stretch' //,padding: 5
				},
				items: items,
				// listeners
				listeners: {
					// サイズが変わったらポップアップのサイズも変えて表示する
					resize: function(self, width, height, oldWidth, oldHeight, eOpts){
						// ポップアップのサイズを変更する
						var margin = 25;
						SaigaiTask.Map.util.jQueryUtil.visibility('#'+popup.id, true);
						// ExtJSのPopup用に調整した panIntoView を利用する
						me.panIntoView(olmap, popup);

						// ポップアップの横幅と縦幅をセッションに保存する
						sessionStorage.setItem('panelWidth', width);
						sessionStorage.setItem('panelHeight', height);
					},
					// ポップアップの折り畳み時は、セッションの保存されているサイズを消去する
					// 折り畳み時は、resize ⇒ collapse の順でリスナーが呼ばれるので、消去しておく
					collapse: function(panel, eopts){
						sessionStorage.removeItem('panelWidth');
						sessionStorage.removeItem('panelHeight');
					}
				}
			});

			// div の指定があれば追加する
			if(!options.div==false) {
				me.panel.update($("<div>").append(options.div).html());

				// 高さ0の場合、コンテンツ部分のサイズが取得できないので一旦最大にする
				if(me.panel.body.getViewSize().height==0) {
					me.panel.setHeight(maxHeight);
				}

				// コンテンツ部分のサイズを取得する
				var panel = me.panel;
				var panelBody = panel.body.dom;
				var panelBodyBoxInner = panelBody.firstChild;
				var panelBodyBoxTarget = panelBodyBoxInner.firstChild;
				var panelBodyContent = panelBodyBoxTarget.firstChild;

				var contentHeight = panelBodyContent.clientHeight;
				var contentWidth = panelBodyContent.clientWidth;

				// コンテンツ部分のサイズに合わせてパネルサイズを調整する
				if(0<contentHeight) {
					// 高さはヘッダー分を加味する
					var headerHeight = panel.header.getHeight();
					var height = headerHeight+contentHeight+10;
					me.panel.setHeight(height);
				}
				if(0<contentWidth) {
					me.panel.setWidth(contentWidth);
				}
			}
		});
		return popup;
	},

	panIntoView: function(olmap, popup) {
		console.log("panIntoView");
		function containsExtent(extent1, extent2) {
			return extent1[0] <= extent2[0] && extent2[2] <= extent1[2] &&
			extent1[1] <= extent2[1] && extent2[3] <= extent1[3];
		}

		function outerWidth(element) {
			let width = element.offsetWidth;
			const style = getComputedStyle(element);
			width += parseInt(style.marginLeft, 10) + parseInt(style.marginRight, 10);

			return width;
		}


		/**
		 * Get the current computed height for the given element including margin,
		 * padding and border.
		 * Equivalent to jQuery's `$(el).outerHeight(true)`.
		 * @param {!HTMLElement} element Element.
		 * @return {number} The height.
		 */
		function outerHeight(element) {
			let height = element.offsetHeight;
			var style = getComputedStyle(element);
			height += parseInt(style.marginTop, 10) + parseInt(style.marginBottom, 10);

			return height;
		}

		var mapRect = popup.getRect(olmap.getTargetElement(), olmap.getSize());
		var element = popup.getElement();
		var overlayRect = popup.getRect(element, [outerWidth(element), outerHeight(element)]);
		//console.log("mapRect: "+mapRect);
		//console.log("overlayRect: "+overlayRect);

		//console.log(containsExtent(mapRect, overlayRect));
		if (!containsExtent(mapRect, overlayRect)) {

			// the overlay is not completely inside the viewport, so pan the map
			var offsetLeft = overlayRect[0] - mapRect[0];
			var offsetRight = mapRect[2] - overlayRect[2];
			var offsetTop = overlayRect[1] - mapRect[1];
			var offsetBottom = mapRect[3] - overlayRect[3];
			//console.log([offsetLeft, offsetRight, offsetTop, offsetBottom]);

			var delta = [0, 0];
			if (offsetLeft < 0) {
				// move map to the left
				delta[0] = offsetLeft - popup.marginLeft;
			} else if (offsetRight < 0) {
				// move map to the right
				delta[0] = Math.abs(offsetRight) + popup.marginRight;
			}
			if (offsetTop < 0) {
				// move map up
				delta[1] = offsetTop - popup.marginTop;
			} else if (offsetBottom < 0) {
				// move map down
				delta[1] = Math.abs(offsetBottom) + popup.marginBottom;
			}
			//console.log("delta: "+delta);

			var center = /** @type {import("./coordinate.js").Coordinate} */ (olmap.getView().getCenter());
			var centerPx = olmap.getPixelFromCoordinate(center);
			var newCenterPx = [
				centerPx[0] + delta[0],
				centerPx[1] + delta[1]
				];
			/*
			        console.log("center: "+center);
			        console.log("centerPx: "+centerPx);
			        console.log("newCenterPx: "+newCenterPx);
			        console.log("newCenter: "+olmap.getCoordinateFromPixel(newCenterPx));
			 */
			//olmap.getView().setCenter(olmap.getCoordinateFromPixel(newCenterPx));
			olmap.getView().animate({
				center: olmap.getCoordinateFromPixel(newCenterPx),
				duration: 250,	// autoPanAnimation: {duration: 250}に合わせておいた。
				//easing: popup.autoPanAnimation.easing
			});
		}
	}
});

SaigaiTask.Map.view.Popup.searchButton = true;