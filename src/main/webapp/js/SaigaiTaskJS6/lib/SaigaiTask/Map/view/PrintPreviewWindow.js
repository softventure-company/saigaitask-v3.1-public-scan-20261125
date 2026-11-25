/**
 * @class SaigaiTask.Map.view.PrintPreviewWindow
 * eコミマップベースの印刷プレビュー付き印刷ダイアログです.
 * @requires SaigaiTask/Map/view.js
 * @see /map/map/PdfWriter.js (ecommap)
 */
SaigaiTask.Map.view.PrintPreviewWindow = function() {
	this.initialize.apply(this, arguments);
};
SaigaiTask.Map.view.PrintPreviewWindow.prototype = {

	/**
	 * @type {SaigaiTask.Map}
	 */
	stmap: null,

	pdfControl: null,

	contentsContainer: null,

	formPanel: null,

	/**
	 * 詳細設定から簡単設定に切り替えた際に、
	 * 簡単設定にない設定項目が消えてしまうので、
	 * ここですべての設定値を保持する。
	 */
	values: null,

	previewMapImageContainer: null,

	/**
	 * PDF範囲レイヤ
	 * @type {SaigaiTask.Map.Layer.PdfRangeLayer}
	 */
	pdfRangeLayer: null,

	progressbar: null,
	progressbarInitText: lang.__('Creating PDF file..'),

	exportButton: null,
	exportImageButton: null,
	downloadButton: null,

	win: null,
	topToolbar: null,

	ignoreColsRowsChange: false,

	initialize: function(pdfControl) {
		var me = this;
		me.pdfControl = pdfControl;
		var stmap = me.stmap = pdfControl.stmap;

		// デフォルト設定値
		me.values = {
			// 印刷タブ
			cols: 1,
			rows: 1,
			printmap: 1,
			printlegend: 1,
			// マップタブ
			titlefontauto: "1",
			descfontauto: "1",
			// 凡例タブ
			legendcolauto: "1",
			legendrate: "1.0",
			// ヘッダフッタタブ
			//ヘッダー右：印刷日時・データ日時
			header_r: "time",
			//フッタ：ページ番号
			fpage: "1",
			//フッタ：マップ分割番号
			fmappage: "1",

			// その他
			// 背景地図出力
			printBaselayer: "1"
		};

		// 印刷ダイアログ初期化
		me.createWindow({
			easy: true
		});

		// 印刷範囲レイヤを初期化
		me.pdfRangeLayer = new SaigaiTask.Map.Layer.PdfRangeLayer(me);
	},

	// BEGIN createWindow:
	createWindow: function(opt) {
		var me = this;
		var stmap = me.stmap;
		var easy = opt.easy;

		// コンテンツHBox
		var winWidth = 0;
		var hbox = {
			xtype: 'container',
			layout: "hbox",
			style: {
				background: "white"
			},
			items: []
		};
		var hboxContainerObj = Ext.create('Ext.container.Container', hbox);
		me.contentsContainer = hboxContainerObj;

		// 印刷プレビュー
		var previewContainer = null;
		{
			// プレビューコンテナ生成
			previewContainer = {
				xtype: 'container', cls: 'first-container', border: 1,
				margin: 5,
				layout: 'vbox', // テキストエリア最大化
				items: [{
					xtype: "label",
					html: lang.__("Print preview")+'<span style="font-size:.8em">'+lang.__("(only registered info)")+'</span>'
				}, {
					xtype: "label",
					html: '<span style="font-size:.8em">'
						+lang.__("display page")+'&nbsp;'
						+lang.__("Vertical")+'<select name="prev_row" style="font-size:.85em;"></select>'+'&nbsp;'
						+lang.__("Horizontal")+'<select name="prev_col" style="font-size:.85em;""></select>'
						+'</span>'
				}]
			};

			// プレビュー画像
			{
				// 画像のコンテナを生成
				var extImgContainer = {
					xtype: 'container',
					width: 230,
					height: 260,
					style: {
						'text-align': 'center',
						cursor: 'pointer',
						padding: "5px",
						"background-color": "lightgray"
					}
				};
				var extImgContainerObj = Ext.create('Ext.container.Container', extImgContainer);
				me.previewMapImageContainer = extImgContainerObj;

				winWidth += extImgContainer.width;
			}
			previewContainer.items.push(extImgContainerObj);

			// HBoxに配置する
			hboxContainerObj.add(previewContainer);
		}

		// 印刷設定フォーム
		//formPanel.render('form-ct'); // for debug
		var formPanel = easy ? me.createEasyFormPanel() : me.createDetailFormPanel();
		me.formPanel = formPanel;
		// HBoxに配置する
		hboxContainerObj.add(formPanel);
		winWidth += formPanel.width;
		winWidth += 30; // マージン調整用

		// プログレスバー
		var progressbar =  Ext.create('Ext.ProgressBar', {
			hidden: true,
			text : me.progressbarInitText
		});
		me.progressbar = progressbar;

		// WMTSレイヤの印刷不可アラート表示
		var alertWMTSLayerEnable = true;
		var alertWMTSLayer = function() {
			if(!alertWMTSLayerEnable) return;
			// WMTSレイヤが印刷対象かチェックする
			var hasWMTS = false;
			var layerInfos = map.ecommaps[0].getLayerInfosByTypes(SaigaiTask.Map.Layer.WMTSLayer.type);
			if(layerInfos.length) {
				for(var idx in layerInfos) {
					var layerInfo = layerInfos[idx];
					if(layerInfo.visibility) {
						hasWMTS = true;
						break;
					}
				}
			}
			if(hasWMTS) {
				Ext.MessageBox.show({
					//title : lang.__('PDF output error'),
					msg : lang.__('WMTS Layer cannot be printed.'),
					buttons : Ext.MessageBox.OK,
					animateTarget : exportButton.getEl(),
					icon : Ext.MessageBox.ERROR
				});
				// アラートは一度表示したら再表示しない
				alertWMTSLayerEnable = false;
			}
		};

		// PDF出力ボタン
		var exportButton = Ext.create("Ext.Button", {
			text: lang.__("Output map PDF"),
			icon: stmap.icon.getURL("printIconURL"),
			disabled: !me.isExportable(),
			tooltip: !me.isExportable() ? lang.__("Select at least one export content.") : "",
			handler: function() {
				// 電子国土の場合、用紙サイズをA4までに制限する
				if(formPanel.form.isValid()) {
					alertWMTSLayer();
					me.onexport();
				}
				else {
					Ext.MessageBox.show({
						title : lang.__('PDF output error'),
						msg : lang.__('Setting is incorrect.\n Check input content.'),
						buttons : Ext.MessageBox.OK,
						animateTarget : exportButton.getEl(),
						icon : Ext.MessageBox.ERROR
					});
				}
			}
		});
		me.exportButton = exportButton;

		// 画像出力ボタン
		var exportImageButton = Ext.create("Ext.Button", {
			text: lang.__("Output map image"),
			icon: stmap.icon.getURL("downloadMapIconURL"),
			handler: function() {
				// 電子国土の場合、用紙サイズをA4までに制限する
				if(formPanel.form.isValid()) {
					var pdfControl = me.pdfControl;

					// PDF 生成処理のリクエストパラメータを取得
					var params = pdfControl.createPdfParams();

					// 画像ダウンロードフラグを追加
					params.download = "1";

					// 画像出力範囲を取得
					var bounds = params.bbox.split(",").map(function(elem){ return parseFloat(elem); });;

					//ズームレベルからピクセルサイズを取得
					var reso = stmap.map.getView().getResolution();
					var iw = parseInt(ol.extent.getWidth(bounds)/reso);
					var ih = parseInt(ol.extent.getHeight(bounds)/reso);
					if (iw*ih > 2048*2048) {
						alert(lang.__("Map size too big."));
						return;
					}

					params.width = iw;
					params.height = ih;

					//範囲を緯度経度に変換
					var mapProj = stmap.map.getView().getProjection();
					var wgs84Proj = ol.proj.get("EPSG:4326");
					var wgs84ProjBounds = ol.proj.transformExtent(bounds, mapProj, wgs84Proj);
					params.bbox = wgs84ProjBounds.toString();

					var url = SaigaiTask.contextPath+"/PrintImageServlet?";
					url += SaigaiTask.toSAStrutsParam(params);

					var win = window.open(url, "_blank");

					alertWMTSLayer();
				}
				else {
					Ext.MessageBox.show({
						title : lang.__('PDF output error'),
						msg : lang.__('Setting is incorrect.\n Check input content.'),
						buttons : Ext.MessageBox.OK,
						animateTarget : exportButton.getEl(),
						icon : Ext.MessageBox.ERROR
					});
				}
			}
		});
		me.exportImageButton = exportImageButton;

		// ダウンロードボタン
		var downloadButton = Ext.create("Ext.Button", {
			text: lang.__("Download"),
			icon: stmap.icon.getURL("downloadIconURL"),
			href: SaigaiTask.contextPath+"/PdfServlet?download",
			hidden: true
		});
		me.downloadButton = downloadButton;

		// 印刷ダイアログ
		var win = Ext.create("Ext.Window", {
			cls: "printPreviewWindow",
			closeAction: "hide",
			title: lang.__("Print dialog"),
			width: winWidth,
			dockedItems: [{
				xtype: 'toolbar',
				dock: 'top',
				padding: "10 0 3 0",
			    style: {
			    	background: "white",
			    },
			    items: [{
					xtype: "tbtext",
					text: lang.__("Output printable PDF as map"),
					style: {
				    	fontSize: "12px"
					}
				}, {
					xtype: 'tbfill'
				}, {
					xtype: 'button',
					icon: stmap.icon.getURL("rangeIconURL"),
					text: lang.__("range setting"),
					padding: 0,
					style: {
				    	fontSize: "12px"
					},
					handler: function() {
						// 印刷ダイアログを一旦非表示にする
						me.hideWithoutReset();
						// 印刷範囲変更ダイアログを表示
						me.pdfRangeLayer.showPdfRangeDialog();
					}
				}, {
					xtype: 'button',
					text: lang.__("Save"),
					padding: 0,
					style: {
				    	fontSize: "12px"
					},
					handler: function() {
						// 印刷ダイアログを一旦非表示にする
						me.hideWithoutReset();
						// 印刷範囲一覧ダイアログを表示
						me.pdfRangeLayer.showRangeSaveDialog();
					}
				}, {
					xtype: 'button',
					text: lang.__("Load"),
					padding: 0,
					style: {
				    	fontSize: "12px"
					},
					handler: function() {
						// 印刷ダイアログを一旦非表示にする
						me.hideWithoutReset();
						// 印刷範囲一覧ダイアログを表示
						me.pdfRangeLayer.showRangeListDialog();
					}
				}, {
					xtype: 'button',
					icon: stmap.icon.getURL("reloadIconURL"),
					text: easy ? lang.__("detail settings") : lang.__("simple setting"),
					padding: 0,
					style: {
				    	fontSize: "12px"
					},
					handler: function() {
						// 現在の設定値を取得し、保存する
						var values = me.getValues();
						// ウィンドウを削除し、再作成
						me.win.destroy();
						me.createWindow({
							easy: !easy
						});

						// 0:チェック、 1:未チェックなので反転
						values.legenddisplay = values.legenddisplay=="0";

						// 設定を反映して、表示
						me.formPanel.form.setValues(values);
						me.win.show();
					}
			    }]
			}],
			//items: [formPanel, progressbar],
			items: [hboxContainerObj, progressbar],
			fbar: [downloadButton, exportButton, exportImageButton],
			listeners: {
				show: function(window, eOpts) {
					// 地図画面の中央に表示
					var x = -win.getWidth()/2;
					var y = -win.getHeight()/2;
					win.alignTo("map", "c", [x, y]);

					// プレビュー画像を表示
					me.showPreview();

					// 印刷範囲レイヤを表示
					me.showPrintRange();

					// MGRSグリッド表示の設定を初期化
					var mgrsField = formPanel.form.findField("mgrs");
					if(mgrsField.getValue()==null) {
						var value = ""+(stmap.controls.mgrsControl.layer.getVisible() ? stmap.controls.mgrsControl.layerInfo.params.precision : "-1");
						mgrsField.setValue(value);
					}

					// プログレスバーの幅を調整
					progressbar.setWidth(win.getWidth()-10);
				},

				hide: function(window, eOpts) {
					// ユーザが印刷ダイアログを閉じた場合は終了処理を行う
					me.onHideDialog();
				}
			}
		});
		me.win = win;
		me.topToolbar = win.getDockedItems("toolbar[dock='top']")[0];
	},
	// END createWindow:

	resetOnHide: true,

	hideWithoutReset: function() {
		var me = this;
		me.resetOnHide = false;
		me.win.hide();
		me.resetOnHide = true;
	},

	createEasyFormPanel: function() {
		var me = this;
		var stmap = me.stmap;
		var adjustMapsize = function() {
			var formPanel = me.formPanel;
			// 分割印刷を取得
			var splitprintField = formPanel.form.findField("splitprint");
			var value = splitprintField.getValue();
			var cr = value.split(' x ');
			me.values.rows = parseInt(cr[0]);
			me.values.cols = parseInt(cr[1]);

			// 1 x 1 ならマップ出力サイズを用紙サイズに合わせる
			// 1 x 1 以外ならマップ出力サイズをユーザ指定にする
			var is1x1 = me.values.rows==1 && me.values.cols==1;
			var mapsize = is1x1 ? me.values.pagesize.substr(1,1) : "-1";
			me.values.mapsize_a = mapsize;
			me.values.mapsize_b = mapsize;
		}

		var formPanel = Ext.create('Ext.form.Panel', {
			frame : false,
			border: false,
			width : 440,
			bodyPadding : 5,

			fieldDefaults : {
				labelAlign : 'left',
				anchor : '100%'
			},

			items : [{
				xtype: 'container', cls: 'first-container', border: 1,
				layout: 'fit', // テキストエリア最大化
		        items: [{
					xtype : 'textareafield',
					name : 'maptitle',
					fieldLabel : lang.__('Map title'),
					labelAlign: "top",
					rows: 2,
					value : me.values.maptitle,
					//allowBlank: false // 未入力だと地図タイトルが自動で挿入される（非表示にできない）
					allowBlank: true, // 現在は未入力だと非表示にできるのでオプション入力に変更
					listeners: {
						"change": function(field, newValue, oldValue, eOpts) {
							if(newValue!=oldValue) me.showPreview();
						}
					}
		        }, { // saigaitask.page.map で初期値セットするので必要
					xtype : 'hiddenfield',
					name : 'description',
					value : me.values.description
		        }]
			}, {
				xtype: 'container', cls: 'first-container', border: 1,
		        layout: 'hbox',
		        items: [{
					xtype:  'combo',
					fieldLabel: lang.__("Paper size"),
					labelWidth: '80px',
					width: 130,
					store: new Ext.data.SimpleStore({
						fields: ['value', 'display'],
						data: [
							["a0", "A0"],
							["a1", "A1"],
							["a2", "A2"],
							["a3", "A3"],
							["a4", "A4"],
							["a5", "A5"],
							["b0", "B0"],
							["b1", "B1"],
							["b2", "B2"],
							["b3", "B3"],
							["b4", "B4"],
							["b5", "B5"]
						],
						autoLoad: false
					}),
					displayField: 'display',
					valueField: 'value',
					name: "pagesize",
					value: "pagesize" in me.values ? me.values.pagesize : "a4",
					editable: false, // 自由入力不可
					//selectOnFocus: true, // editable:false の combo は selectOnFocus:false であるべき
					validator: function(value) {
						value = this.getRawValue();
						var baseLayerInfo = stmap.map.baseLayer.layerInfo;
						/*
						if(typeof baseLayerInfo!="undefined" && baseLayerInfo.type==SaigaiTask.Map.Layer.Type.WEBTIS) {
							// 地理院タイルの場合はA3サイズまで
							var a3 = pdfControl.getPrintSize("a3");
							var selected = pdfControl.getPrintSize(value);
							if(selected.width <= a3.width && selected.height <= a3.height) {
								return true;
							}
							else return lang.__("Paper size of the Geographical Survey Institute tile is up to A3.");
						}
						*/
						if(typeof baseLayerInfo!="undefined" && baseLayerInfo.type==SaigaiTask.Map.Layer.Type.GOOGLE) {
							return lang.__('Google maps cannot be printed.');
						}
						return true;
					},
					listeners: {
						change: function(field, newValue, oldValue, eOpts) {
							// 詳細設定に切り替えた際に、マップサイズがおかしくならないように調整
							me.values.pagesize = newValue;
							adjustMapsize();

							me.onchangePaperField(field);
						}
					}
				}, {
		            xtype: 'splitter',
		            width: 10+5
		        }, {
					xtype : 'radiogroup',
					name : 'rotate',
					fieldLabel : lang.__('Paper orientation'),
					labelWidth: '60px',
					columns: 2,
					items : [{
						name : 'rotate',
						inputValue : '1',
						boxLabel : lang.__('Horizontal'),
						width: 30,
						margin: "0 5 0 0", // margin-right: 5px
						checked: true
					}, {
						name : 'rotate',
						inputValue : '0',
						boxLabel : lang.__('Vertical'),
						width: 30,
						margin: "0 5 0 0" // margin-right: 5px
					}],
					listeners: {
						change: function(field, newValue, oldValue, eOpts) {
							me.onchangePaperField(field);
						}
					}
		        }]
			}, {
				xtype: 'container', cls: 'first-container', border: 1,
				layout: 'hbox',
				defaultMargins: { top:5,bottom:5,left:5,right:5 },
				items: [{
					//flex: 1,
					xtype:  'combo',
					fieldLabel : lang.__('partition print(length*breadth)'),
					labelAlign: "top",
					width: 130,
					store: new Ext.data.SimpleStore({
						fields: ['value', 'display'],
						data: [
							["1 x 1", "1 x 1"],
							["2 x 1", "2 x 1"],
							["1 x 2", "1 x 2"],
							["2 x 2", "2 x 2"],
							["3 x 3", "3 x 3"],
							["4 x 4", "4 x 4"]
						],
						autoLoad: false
					}),
					displayField: 'display',
					valueField: 'value',
					name: "splitprint",
					value: "splitprint" in me.values ? me.values.splitprint : "1 x 1",
					editable: false, // 自由入力不可
					//selectOnFocus: true // editable:false の combo は selectOnFocus:false であるべき
					listeners: {
						"change": function(field, newValue, oldValue, eOpts) {
							adjustMapsize();
							me.onchangePaperField(field);
						}
					}
				}, {
		            xtype: 'splitter',
		            width: 10
				}, {
					//flex: 2,
					xtype: "displayfield",
					margin: 5,
					value: lang.__("Divide map to multi pages and print.<br/>scale-up map can be printed.")
				}]
			}, {
				xtype: 'container', cls: 'first-container', border: 1,
				layout: 'hbox',
				items: [{
					//flex: 1,
					xtype:  'combo',
					fieldLabel : lang.__('legend size'),
					labelAlign: "top",
					//labelWidth: "80px",
					width: 130,
					store: new Ext.data.SimpleStore({
						fields: ['value', 'display'],
						data: [
							["1.8",  lang.__("extra large")],
							["1.35", lang.__("big")],
							["1.0",  lang.__("normal")],
							["0.8",  lang.__("small")],
							["0.5",  lang.__("extra small")]
						],
						autoLoad: false
					}),
					displayField: 'display',
					valueField: 'value',
					name: "legendrate",
					value: me.values.legendrate,
					editable: false, // 自由入力不可
					//selectOnFocus: true // editable:false の combo は selectOnFocus:false であるべき
					listeners: {
						"change": function(field, newValue, oldValue, eOpts) {
							if(newValue!=oldValue) me.showPreview();
						}
					}
				}, {
		            xtype: 'splitter',
		            width: 10
				}, {
					//flex: 2,
					xtype: 'container',
					layout: 'vbox',
					margin: "5 5 0 5", // bottom:0
					items: [{
						xtype:  'checkbox',
						name: "legendpos",
						boxLabel : lang.__("legend displays in another page"),
						margin: 0,
						inputValue : "0",
						checked: me.values.legendpos=="0",
						listeners: {
							"change": function(field, newValue, oldValue, eOpts) {
								if(newValue!=oldValue) me.showPreview();
							}
						}
					}, {
						xtype:  'checkbox',
						name: "legenddisplay",
						boxLabel : lang.__("Display registered info with no feature within the range"),
						margin: 0,
						inputValue : "0",
						checked: me.values.legenddisplay=="0",
						listeners: {
							"change": function(field, newValue, oldValue, eOpts) {
								if(newValue!=oldValue) me.showPreview();
							}
						}
					}]
				}]
			}, {
				xtype: 'container', cls: 'first-container', border: 1,
				layout: 'hbox',
				items: [{
					xtype:  'checkbox',
					name: "index_enabled",
					fieldLabel : lang.__('outline index'),
					boxLabel: lang.__("display"),
					inputValue: "1",
					checked: me.values.index_enabled=="1",
					listeners: {
						"change": function(field, newValue, oldValue, eOpts) {
							if(newValue!=oldValue) me.showPreview();
						}
					}
				}, {
					xtype:  'checkbox',
					name: "printindex",
					boxLabel: lang.__("index map export"),
					margin: "0 0 0 10",
					inputValue: "1"
				}]
			}, {
				xtype: 'container', cls: 'first-container', border: 1,
		        layout: 'hbox',
		        items: [{
					xtype:  'combo',
					fieldLabel: lang.__("UTM grid"),
					width: 200,
					store: new Ext.data.SimpleStore({
						fields: ['value', 'display'],
						data: [
							["-1", lang.__("Hide")],
							["0", lang.__("0 digit: 100km")],
							["1", lang.__("Single digit: 10km")],
							["2", lang.__("The second digit: 1km")],
							["3", lang.__("The third digit: 100m")],
							["4", lang.__("The forth digit: 10m")]
							//"1m(5桁)"
						],
						autoLoad: false
					}),
					displayField: 'display',
					valueField: 'value',
					name: "mgrs",
					editable: false // 自由入力不可
					//selectOnFocus: true // editable:false の combo は selectOnFocus:false であるべき
				}, {
		            xtype: 'splitter',
		            width: 10+5
				}, {
					xtype:  'checkbox',
					fieldLabel: lang.__("Registration info"),
					name: "onlyPubView",
					boxLabel : lang.__("Print public only"),
					margin: 0,
					inputValue : "1",
					// 公開のみ表示の場合はチェックONで設定変更不可
					checked: SaigaiTask.Page.pubviewVisible,
					disabled: SaigaiTask.Page.pubviewVisible,
					listeners: {
						"change": function(field, newValue, oldValue, eOpts) {
							if(newValue!=oldValue) me.showPreview();
						}
					}
		        }]
			}]
		});
		return formPanel;
	},

	createDetailFormPanel: function() {
		var me = this;
		var stmap = me.stmap;
		var formPanel = Ext.create('Ext.form.Panel', {
			frame : false,
			border: false,
			width : 460,
			bodyPadding : 5,

			fieldDefaults : {
				labelAlign : 'left',
				anchor : '100%'
			},

			items : [{
				xtype: 'tabpanel',
				defaults: {
					padding: 5
				},
				items : [{
					// BEGIN 詳細設定:印刷タブ
					id: "print-tab",
					title: lang.__("Print"),
					items: [{
						xtype: 'container', cls: 'first-container', border: 1,
						layout: 'hbox',
						items: [{
							xtype:  'checkbox',
							name: "printmap",
							fieldLabel : lang.__('Export content'),
							labelWidth: "60px",
							boxLabel: lang.__("map"),
							inputValue: "1",
							checked: me.values.printmap=="1",
							listeners: {
								change: function ( field, newValue, oldValue, eOpts ) {
									// チェック状態に応じてタブを表示・非表示する
									var printPreviewWindow = me;
									var tabpanel = printPreviewWindow.formPanel.child("tabpanel");
									var maptabpanel = tabpanel.child("#map-tab");
									if(field.checked) maptabpanel.tab.show();
									else maptabpanel.tab.hide();

									// PDF出力ボタンの有効化状態を更新
									me.updateExportButtonEnabled();

									if(newValue!=oldValue) me.showPreview();
								}
							}
						}, {
							xtype:  'checkbox',
							name: "printlegend",
							boxLabel: lang.__("Legend"),
							margin: "0 0 0 10",
							inputValue: "1",
							checked: me.values.printlegend=="1",
							listeners: {
								change: function ( field, newValue, oldValue, eOpts ) {
									// チェック状態に応じてタブを表示・非表示する
									var printPreviewWindow = me;
									var tabpanel = printPreviewWindow.formPanel.child("tabpanel");
									var legendtabpanel = tabpanel.child("#legend-tab");
									if(field.checked) legendtabpanel.tab.show();
									else legendtabpanel.tab.hide();

									// PDF出力ボタンの有効化状態を更新
									me.updateExportButtonEnabled();

									if(newValue!=oldValue) me.showPreview();
								}
							}
						}]
					}, {
						xtype: 'container', cls: 'first-container', border: 1,
						layout: 'fit', // テキストエリア最大化コンテナ
						items: [{
							xtype: 'container', layout: 'fit', // テキストエリア最大化コンテナ
							items: [{
								xtype : 'textareafield',
								name : 'maptitle',
								fieldLabel : lang.__('Map title'),
								labelAlign: "top",
								rows: 2,
								value : me.values.maptitle,
								//allowBlank: false // 未入力だと地図タイトルが自動で挿入される（非表示にできない）
								allowBlank: true, // 現在は未入力だと非表示にできるのでオプション入力に変更
								listeners: {
									"change": function(field, newValue, oldValue, eOpts) {
										if(newValue!=oldValue) me.showPreview();
									}
								}
							}]
						}, {
							xtype: 'container', layout: 'fit', // テキストエリア最大化コンテナ
							items: [{
								xtype : 'textareafield',
								name : 'description',
								fieldLabel : lang.__('Explanation, annotations'),
								labelAlign: "top",
								rows: 3,
								value : me.values.description,
								listeners: {
									"change": function(field, newValue, oldValue, eOpts) {
										if(newValue!=oldValue) me.showPreview();
									}
								}
							}]
						}]
					}, {
						xtype: 'container', cls: 'first-container', border: 1,
						items: [{
							xtype: 'container',
							layout: 'hbox',
							items: [{
								//flex: 1,
								xtype:  'combo',
								fieldLabel: lang.__("Paper size"),
								labelWidth: "110px",
								width: 210,
								store: new Ext.data.SimpleStore({
									fields: ['value', 'display'],
									data: [
										["a0", "A0"],
										["a1", "A1"],
										["a2", "A2"],
										["a3", "A3"],
										["a4", "A4"],
										["a5", "A5"],
										["b0", "B0"],
										["b1", "B1"],
										["b2", "B2"],
										["b3", "B3"],
										["b4", "B4"],
										["b5", "B5"]
									],
									autoLoad: false
								}),
								displayField: 'display',
								valueField: 'value',
								name: "pagesize",
								value: "pagesize" in me.values ? me.values.pagesize : "a4",
								editable: false, // 自由入力不可
								//selectOnFocus: true, // editable:false の combo は selectOnFocus:false であるべき
								validator: function(value) {
									value = this.getRawValue();
									var baseLayerInfo = stmap.map.baseLayer.layerInfo;
									/*
									if(typeof baseLayerInfo!="undefined" && baseLayerInfo.type==SaigaiTask.Map.Layer.Type.WEBTIS) {
										// 地理院タイルの場合はA3サイズまで
										var a3 = pdfControl.getPrintSize("a3");
										var selected = pdfControl.getPrintSize(value);
										if(selected.width <= a3.width && selected.height <= a3.height) {
											return true;
										}
										else return lang.__("Paper size of the Geographical Survey Institute tile is up to A3.");
									}
									*/
									return true;
								},
								listeners: {
									change: function(field, newValue, oldValue, eOpts) {
										me.onchangePaperField(field);
									}
								}
							}, {
					            xtype: 'splitter',
					            width: 10+5
							}, {
								//flex: 1,
								xtype : 'radiogroup',
								name : 'rotate',
								fieldLabel : lang.__('Paper orientation'),
								labelWidth: '60px',
								columns: 2,
								items : [{
									name : 'rotate',
									inputValue : '1',
									boxLabel : lang.__('Horizontal'),
									width: 30,
									margin: "0 5 0 0", // margin-right: 5px
									checked: true
								}, {
									name : 'rotate',
									inputValue : '0',
									boxLabel : lang.__('Vertical'),
									width: 30,
									margin: "0 5 0 0", // margin-right: 5px
								}],
								listeners: {
									change: function(field, newValue, oldValue, eOpts) {
										me.onchangePaperField(field);
									}
								}
							}]
						}, {
							xtype: "container",
							layout: "hbox",
							items: [{
								xtype: 'displayfield',
								fieldLabel : lang.__('Map Output Size'),
								labelWidth: "110px"
							}, {
								xtype:  'combo',
								hidden: me.values.pagesize.indexOf("a")!=0,
								store: new Ext.data.SimpleStore({
									fields: ['value', 'display'],
									data: [
										["-1", lang.__("user specified")],
										["0", "A0"],
										["1", "A1"],
										["2", "A2"],
										["3", "A3"],
										["4", "A4"],
										["5", "A5"]
									],
									autoLoad: false
								}),
								displayField: 'display',
								valueField: 'value',
								name: "mapsize_a",
								value: !!me.values.mapsize_a ? me.values.mapsize_a : "4",
								width: 100,
								editable: false, // 自由入力不可
								//selectOnFocus: true // editable:false の combo は selectOnFocus:false であるべき
								listeners: {
									change: function(field, newValue, oldValue, eOpts) {
										me.onchangePaperField(field);
									}
								}
							}, {
								xtype:  'combo',
								hidden: me.values.pagesize.indexOf("b")!=0,
								store: new Ext.data.SimpleStore({
									fields: ['value', 'display'],
									data: [
										["-1", lang.__("user specified")],
										["0", "B0"],
										["1", "B1"],
										["2", "B2"],
										["3", "B3"],
										["4", "B4"],
										["5", "B5"]
									],
									autoLoad: false
								}),
								displayField: 'display',
								valueField: 'value',
								name: "mapsize_b",
								value: !!me.values.mapsize_b ? me.values.mapsize_b : "4",
								width: 100,
								editable: false, // 自由入力不可
								//selectOnFocus: true // editable:false の combo は selectOnFocus:false であるべき
								listeners: {
									change: function(field, newValue, oldValue, eOpts) {
										me.onchangePaperField(field);
									}
								}
							}, {
					            xtype: 'splitter',
					            width: 10+5
							}, {
								xtype: 'displayfield',
								value: lang.__("（")+lang.__("Vertical")
							}, {
								xtype:  'combo',
								store: new Ext.data.SimpleStore({
									fields: ['value', 'display'],
									data: [
										[1, "1"],
										[2, "2"],
										[3, "3"],
										[4, "4"],
										[5, "5"],
										[6, "6"],
										[7, "7"],
										[8, "8"],
										[10, "10"],
										[12, "12"],
										[14, "14"],
										[16, "16"]
									],
									autoLoad: false
								}),
								displayField: 'display',
								valueField: 'value',
								name: "rows",
								value: me.values.rows,
								width: 40,
								editable: false, // 自由入力不可
								//selectOnFocus: true // editable:false の combo は selectOnFocus:false であるべき
								listeners: {
									change: function(field, newValue, oldValue, eOpts) {
										me.onchangePaperField(field);
									}
								}
							}, {
								xtype: 'displayfield',
								value: 'x'+lang.__("Horizontal")
							}, {
								xtype:  'combo',
								store: new Ext.data.SimpleStore({
									fields: ['value', 'display'],
									data: [
										[1, "1"],
										[2, "2"],
										[3, "3"],
										[4, "4"],
										[5, "5"],
										[6, "6"],
										[7, "7"],
										[8, "8"],
										[10, "10"],
										[12, "12"],
										[14, "14"],
										[16, "16"]
									],
									autoLoad: false
								}),
								displayField: 'display',
								valueField: 'value',
								name: "cols",
								value: me.values.cols,
								width: 40,
								editable: false ,// 自由入力不可
								//selectOnFocus: true // editable:false の combo は selectOnFocus:false であるべき
								listeners: {
									change: function(field, newValue, oldValue, eOpts) {
										me.onchangePaperField(field);
									}
								}
							}, {
								xtype: 'displayfield',
								value: lang.__("Page")+lang.__("）")
							}]
						}]
					}]
				// END   詳細設定:印刷タブ
				// BEGIN 詳細設定:マップタブ
				}, {
					id: "map-tab",
					title: lang.__("map"),
					hidden: me.values.printmap=="0",
					items: [{
						xtype: 'container', cls: 'first-container', border: 1,
						layout: "hbox",
						items: [{
							xtype: 'displayfield',
							fieldLabel: lang.__("margin(mm)")
						}, {
							xtype: 'textfield',
							fieldLabel: lang.__("upper"),
							labelWidth: "20px",
							width: 60,
							name: "mapmt",
							value: "5",
							disabled: me.values.noframe=="1",
							listeners: {
								"change": function(field, newValue, oldValue, eOpts) {
									if(newValue!=oldValue) me.showPreview();
								}
							}
						}, {
							xtype: 'textfield',
							fieldLabel: lang.__("lower"),
							labelWidth: "20px",
							width: 60,
							name: "mapmb",
							value: "5",
							disabled: me.values.noframe=="1",
							listeners: {
								"change": function(field, newValue, oldValue, eOpts) {
									if(newValue!=oldValue) me.showPreview();
								}
							}
						}, {
							xtype: 'textfield',
							fieldLabel: lang.__("left"),
							labelWidth: "20px",
							width: 60,
							name: "mapml",
							value: "5",
							disabled: me.values.noframe=="1",
							listeners: {
								"change": function(field, newValue, oldValue, eOpts) {
									if(newValue!=oldValue) me.showPreview();
								}
							}
						}, {
							xtype: 'textfield',
							fieldLabel: lang.__("right"),
							labelWidth: "20px",
							width: 60,
							name: "mapmr",
							value: "5",
							disabled: me.values.noframe=="1",
							listeners: {
								"change": function(field, newValue, oldValue, eOpts) {
									if(newValue!=oldValue) me.showPreview();
								}
							}
						}, {
							xtype: 'splitter'
						}, {
							xtype: 'checkbox',
							boxLabel : lang.__("no margin"),
							width: 80,
							name: "noframe",
							inputValue: "1",
							checked: me.values.noframe=="1",
							listeners: {
								change: function(field, newValue, oldValue, eOpts) {
									// 余白なしにチェックしていたら個別設定を無効化
									me.findFields(["mapmt", "mapmb", "mapml", "mapmr"])
									.each(function(item, index, len) {
										item.setDisabled(field.checked);
									});

									if(newValue!=oldValue) me.showPreview();
								}
							}
						}]
					}, {
						xtype: 'container', cls: 'first-container', border: 1,
						items: [{
							xtype: 'container',
							layout: "hbox",
							items: [{
								xtype:  'combo',
								fieldLabel: lang.__("title position"),
								labelWidth: "95px",
								width: 180,
								store: new Ext.data.SimpleStore({
									fields: ['value', 'display'],
									data: [
										["-1", lang.__("no display")],
										["0", lang.__("left adjust")],
										["1", lang.__("center")],
										["2", lang.__("right adjust")]
									],
									autoLoad: false
								}),
								displayField: 'display',
								valueField: 'value',
								name: "titlealign",
								value: "0",
								editable: false, // 自由入力不可
								//selectOnFocus: true // editable:false の combo は selectOnFocus:false であるべき
								listeners: {
									"change": function(field, newValue, oldValue, eOpts) {
										if(newValue!=oldValue) me.showPreview();
									}
								}
							}, {
								xtype: 'splitter'
							}, {
								xtype: 'displayfield',
								fieldLabel: lang.__("Font Size"),
								labelWidth: "75px"
							}, {
								xtype: 'textfield',
								width: 25,
								name: "titlefontsize",
								value: "32",
								disabled: me.values.titlefontauto=="1",
								listeners: {
									"change": function(field, newValue, oldValue, eOpts) {
										if(newValue!=oldValue) me.showPreview();
									}
								}
							}, {
								xtype: 'displayfield',
								value: "pt"
							}, {
								xtype: 'splitter'
							}, {
								xtype: 'checkbox',
								boxLabel : lang.__("Automatic"),
								width: 80,
								name: "titlefontauto",
								inputValue: "1",
								checked: me.values.titlefontauto=="1",
								listeners: {
									change: function(field, newValue, oldValue, eOpts) {
										// 自動にチェックしていたら個別設定を無効化
										me.findFields(["titlefontsize"])
										.each(function(item, index, len) {
											item.setDisabled(field.checked);
										});

										if(newValue!=oldValue) me.showPreview();
									}
								}
							}]
						}, {
							xtype: 'container',
							layout: "hbox",
							items: [{
								xtype:  'combo',
								fieldLabel: lang.__("description position"),
								labelWidth: "95px",
								width: 180,
								store: new Ext.data.SimpleStore({
									fields: ['value', 'display'],
									data: [
										["-1", lang.__("no display")],
										["1", lang.__("upper left")],
										["3", lang.__("lower left")],
										["2", lang.__("upper right")],
										["4", lang.__("lower right")]
									],
									autoLoad: false
								}),
								displayField: 'display',
								valueField: 'value',
								name: "descalign",
								value: "2",
								editable: false, // 自由入力不可
								//selectOnFocus: true // editable:false の combo は selectOnFocus:false であるべき
								listeners: {
									"change": function(field, newValue, oldValue, eOpts) {
										if(newValue!=oldValue) me.showPreview();
									}
								}
							}, {
								xtype: 'splitter'
							}, {
								xtype: 'displayfield',
								fieldLabel: lang.__("Font Size"),
								labelWidth: "75px"
							}, {
								xtype: 'textfield',
								width: 25,
								name: "descfontsize",
								value: "16",
								disabled: me.values.descfontauto=="1",
								listeners: {
									"change": function(field, newValue, oldValue, eOpts) {
										if(newValue!=oldValue) me.showPreview();
									}
								}
							}, {
								xtype: 'displayfield',
								value: "pt"
							}, {
								xtype: 'splitter'
							}, {
								xtype: 'checkbox',
								boxLabel : lang.__("Automatic"),
								width: 80,
								name: "descfontauto",
								inputValue: "1",
								checked: me.values.descfontauto=="1",
								listeners: {
									change: function(field, newValue, oldValue, eOpts) {
										// 自動にチェックしていたら個別設定を無効化
										me.findFields(["descfontsize"])
										.each(function(item, index, len) {
											item.setDisabled(field.checked);
										});

										if(newValue!=oldValue) me.showPreview();
									}
								}
							}]
						}]
					}, {
						xtype: 'container', cls: 'first-container', border: 1,
						items: [{
							xtype: 'container',
							layout: "hbox",
							items: [{
								xtype: 'displayfield',
								fieldLabel: lang.__("registered info\n map size"),
								labelWidth: "80px"
							}, {
								xtype: 'splitter',
							}, {
								xtype: 'container',
								defaults: { // 子要素のデフォルト
									labelWidth: "95px",
									width: 160
								},
								items: [{
									xtype:  'combo',
									fieldLabel: lang.__("icon, character"),
									store: new Ext.data.SimpleStore({
										fields: ['value', 'display'],
										data: [
											["0.3", lang.__("extra small")],
											["0.66", lang.__("small")],
											["1.0", lang.__("normal")],
											["1.5", lang.__("1.5 times")],
											["2.0", lang.__("2 times")],
											["3.0", lang.__("3 times")],
											["4.0", lang.__("4 times")],
											["6.0", lang.__("6 times")],
											["8.0", lang.__("8 times")],
											["10.0", lang.__("10 times")]
										],
										autoLoad: false
									}),
									displayField: 'display',
									valueField: 'value',
									name: "iconrate",
									value: "1.0",
									editable: false, // 自由入力不可
									//selectOnFocus: true // editable:false の combo は selectOnFocus:false であるべき
									listeners: {
										"change": function(field, newValue, oldValue, eOpts) {
											if(newValue!=oldValue) me.showPreview();
										}
									}
								}, {
									xtype:  'combo',
									fieldLabel: lang.__("Thickness of the line"),
									store: new Ext.data.SimpleStore({
										fields: ['value', 'display'],
										data: [
											["0.66", lang.__("thin")],
											["1.0", lang.__("normal")],
											["1.5", lang.__("1.5 times")],
											["2.0", lang.__("2 times")],
											["3.0", lang.__("3 times")],
											["4.0", lang.__("4 times")],
											["6.0", lang.__("6 times")],
											["8.0", lang.__("8 times")],
											["10.0", lang.__("10 times")]
										],
										autoLoad: false
									}),
									displayField: 'display',
									valueField: 'value',
									name: "linerate",
									value: "1.0",
									editable: false, // 自由入力不可
									//selectOnFocus: true // editable:false の combo は selectOnFocus:false であるべき
									listeners: {
										"change": function(field, newValue, oldValue, eOpts) {
											if(newValue!=oldValue) me.showPreview();
										}
									}
								}]
							}]
						}]
					}, {
						xtype: 'container', cls: 'first-container', border: 1,
						items: [{
							xtype: 'container',
							layout: "hbox",
							items: [{
								xtype:  'combo',
								fieldLabel: lang.__("scale position"),
								labelWidth: "60px",
								width: 145,
								store: new Ext.data.SimpleStore({
									fields: ['value', 'display'],
									data: [
										["-1", lang.__("no display")],
										["3", lang.__("lower left")],
										["4", lang.__("lower right")]
									],
									autoLoad: false
								}),
								displayField: 'display',
								valueField: 'value',
								name: "scalealign",
								value: "4",
								editable: false, // 自由入力不可
								//selectOnFocus: true // editable:false の combo は selectOnFocus:false であるべき
								listeners: {
									"change": function(field, newValue, oldValue, eOpts) {
										if(newValue!=oldValue) me.showPreview();
									}
								}
							}, {
								xtype: "splitter"
							}, {
								xtype: 'checkbox',
								fieldLabel : lang.__("multi pages"),
								labelWidth: "80px",
								boxLabel : lang.__("display in all pages"),
								name: "scalepages",
								inputValue: "1",
								listeners: {
									"change": function(field, newValue, oldValue, eOpts) {
										if(newValue!=oldValue) me.showPreview();
									}
								}
							}]
						}]
					}, {
						xtype: 'container', cls: 'first-container', border: 1,
				        layout: 'hbox',
				        items: [{
							xtype:  'combo',
							fieldLabel: lang.__("UTM grid"),
							width: 200,
							store: new Ext.data.SimpleStore({
								fields: ['value', 'display'],
								data: [
									["-1", lang.__("Hide")],
									["0", lang.__("0 digit: 100km")],
									["1", lang.__("Single digit: 10km")],
									["2", lang.__("The second digit: 1km")],
									["3", lang.__("The third digit: 100m")],
									["4", lang.__("The forth digit: 10m")]
									//"1m(5桁)"
								],
								autoLoad: false
							}),
							displayField: 'display',
							valueField: 'value',
							name: "mgrs",
							editable: false // 自由入力不可
							//selectOnFocus: true // editable:false の combo は selectOnFocus:false であるべき
						}, {
				            xtype: 'splitter',
				            width: 10+5
						}, {
							xtype:  'checkbox',
							fieldLabel: lang.__("Registration info"),
							name: "onlyPubView",
							boxLabel : lang.__("Print public only"),
							margin: 0,
							inputValue : "1",
							// 公開のみ表示の場合はチェックONで設定変更不可
							checked: SaigaiTask.Page.pubviewVisible,
							disabled: SaigaiTask.Page.pubviewVisible,
							listeners: {
								"change": function(field, newValue, oldValue, eOpts) {
									if(newValue!=oldValue) me.showPreview();
								}
							}
				        }]
					}]
				// END   詳細設定:マップタブ
				// BEGIN 詳細設定:凡例タブ
				}, {
					id: "legend-tab",
					title: lang.__("Legend"),
					hidden: me.values.printlegend=="0",
					items: [{
						xtype: 'container', cls: 'first-container', border: 1,
						items: [{
							xtype: 'container',
							layout: "hbox",
							items: [{
								xtype: 'checkbox',
								fieldLabel : lang.__("column width"),
								labelWidth: "90px",
								boxLabel : lang.__("Automatic"),
								name: "legendcolauto",
								inputValue: "1",
								checked: me.values.legendcolauto=="1",
								listeners: {
									change: function(field, newValue, oldValue, eOpts) {
										// 自動にチェックしていたら個別設定を無効化
										me.findFields(["legendcols"])
										.each(function(item, index, len) {
											item.setDisabled(field.checked);
										});

										if(newValue!=oldValue) me.showPreview();
									}
								}
							}, {
								xtype: "splitter"
							}, {
								xtype: "displayfield",
								value: "1/"
							}, {
								xtype:  'combo',
								width: 40,
								store: new Ext.data.SimpleStore({
									fields: ['value', 'display'],
									data: [
										["2", "2"],
										["3", "3"],
										["4", "4"],
										["5", "5"],
										["6", "6"],
										["7", "7"],
										["8", "8"],
										["9", "9"],
										["10", "10"]
									],
									autoLoad: false
								}),
								displayField: 'display',
								valueField: 'value',
								name: "legendcols",
								value: "2",
								editable: false, // 自由入力不可
								//selectOnFocus: true // editable:false の combo は selectOnFocus:false であるべき
								disabled: me.values.legendcolauto=="1",
								listeners: {
									"change": function(field, newValue, oldValue, eOpts) {
										if(newValue!=oldValue) me.showPreview();
									}
								}
							}]
						}]
					}, {
						xtype: 'container', cls: 'first-container', border: 1,
						layout: 'hbox',
						items: [{
							xtype: 'displayfield',
							fieldLabel : lang.__('legend size'),
							labelWidth: "90px"
						}, {
							xtype: 'container',
							items: [{
								xtype:  'combo',
								width: 80,
								store: new Ext.data.SimpleStore({
									fields: ['value', 'display'],
									data: [
										["1.8",  lang.__("extra large")],
										["1.35", lang.__("big")],
										["1.0",  lang.__("normal")],
										["0.8",  lang.__("small")],
										["0.5",  lang.__("extra small")]
									],
									autoLoad: false
								}),
								displayField: 'display',
								valueField: 'value',
								name: "legendrate",
								value: me.values.legendrate,
								editable: false, // 自由入力不可
								//selectOnFocus: true // editable:false の combo は selectOnFocus:false であるべき
								listeners: {
									"change": function(field, newValue, oldValue, eOpts) {
										if(newValue!=oldValue) me.showPreview();
									}
								}
							}, {
								xtype:  'checkbox',
								name: "legenddisplay",
								boxLabel : lang.__("Display registered info with no feature within the range"),
								margin: 0,
								inputValue : "0",
								checked: me.values.legenddisplay=="0",
								listeners: {
									"change": function(field, newValue, oldValue, eOpts) {
										if(newValue!=oldValue) me.showPreview();
									}
								}
							}]
						}]
					}, {
						xtype: 'container', cls: 'first-container', border: 1,
						items: [{
							xtype: 'container',
							layout: 'hbox',
							items: [{
								xtype: 'displayfield',
								fieldLabel : lang.__('legend location'),
								labelWidth: "90px"
							}, {
								xtype: 'container',
								items: [{
									xtype: 'container',
									layout: 'hbox',
									items: [{
										xtype:  'combo',
										width: 120,
										store: new Ext.data.SimpleStore({
											fields: ['value', 'display'],
											data: [
												["1",  lang.__("upper left in map")],
												["3",  lang.__("lower left in map")],
												["2",  lang.__("upper right in map")],
												["4",  lang.__("lower right in map")],
												["0",  lang.__("other page")]
											],
											autoLoad: false
										}),
										displayField: 'display',
										valueField: 'value',
										name: "legendpos",
										value: "legendpos" in me.values ? me.values.legendpos : "3",
										editable: false, // 自由入力不可
										//selectOnFocus: true // editable:false の combo は selectOnFocus:false であるべき
										listeners: {
											"change": function(field, newValue, oldValue, eOpts) {
												if(newValue!=oldValue) me.showPreview();
											}
										}
									}, {
										xtype:  'splitter',
									}, {
										xtype:  'checkbox',
										name: "legendposchk",
										boxLabel : lang.__("specify separately"),
										margin: 0,
										inputValue : 1,
										checked: me.values.legendposchk==1,
										listeners: {
											change: function(field, newValue, oldValue, eOpts) {
												// 自動にチェックしていたら個別設定を無効化
												me.findFields(["legendcontents", "legendref", "legendbase"])
												.each(function(item, index, len) {
													item.setDisabled(!field.checked);
												});

												if(newValue!=oldValue) me.showPreview();
											}
										}
									}]
								}, {
									xtype: 'container',
									layout: 'hbox',
									items: [{
										xtype:  'combo',
										fieldLabel : lang.__('Registration info'),
										labelWidth: "60px",
										width: 140,
										store: new Ext.data.SimpleStore({
											fields: ['value', 'display'],
											data: [
												["10",  lang.__("in map")],
												["0",  lang.__("other page")],
												["-1",  lang.__("hidden")]
											],
											autoLoad: false
										}),
										displayField: 'display',
										valueField: 'value',
										name: "legendcontents",
										value: "10",
										editable: false, // 自由入力不可
										//selectOnFocus: true // editable:false の combo は selectOnFocus:false であるべき
										disabled: me.values.legendposchk!=1,
										listeners: {
											"change": function(field, newValue, oldValue, eOpts) {
												if(newValue!=oldValue) me.showPreview();
											}
										}
									}, {
										xtype:  'splitter'
									}, {
										xtype:  'combo',
										fieldLabel : lang.__('theme map'),
										labelWidth: "60px",
										width: 140,
										store: new Ext.data.SimpleStore({
											fields: ['value', 'display'],
											data: [
												["10",  lang.__("in map")],
												["0",  lang.__("other page")],
												["-1",  lang.__("hidden")]
											],
											autoLoad: false
										}),
										displayField: 'display',
										valueField: 'value',
										name: "legendref",
										value: "10",
										editable: false, // 自由入力不可
										//selectOnFocus: true // editable:false の combo は selectOnFocus:false であるべき
										disabled: me.values.legendposchk!=1,
										listeners: {
											"change": function(field, newValue, oldValue, eOpts) {
												if(newValue!=oldValue) me.showPreview();
											}
										}
									}]
								}, {
									xtype: 'container',
									layout: 'hbox',
									items: [{
										xtype:  'combo',
										fieldLabel : lang.__('base map'),
										labelWidth: "60px",
										width: 140,
										store: new Ext.data.SimpleStore({
											fields: ['value', 'display'],
											data: [
												["10",  lang.__("in map")],
												["0",  lang.__("other page")],
												["-1",  lang.__("hidden")]
											],
											autoLoad: false
										}),
										displayField: 'display',
										valueField: 'value',
										name: "legendbase",
										value: "10",
										editable: false, // 自由入力不可
										//selectOnFocus: true // editable:false の combo は selectOnFocus:false であるべき
										disabled: me.values.legendposchk!=1,
										listeners: {
											"change": function(field, newValue, oldValue, eOpts) {
												if(newValue!=oldValue) me.showPreview();
											}
										}
									}]
								}]
							}]
						}, {
							xtype: 'container',
							layout: "hbox",
							margin: "5 0 5 0",
							items: [{
								xtype: 'displayfield',
								fieldLabel: lang.__("margin in map(mm)"),
								labelWidth: "120px"
							}, {
								xtype: 'textfield',
								fieldLabel: lang.__("upper"),
								labelWidth: "20px",
								width: 60,
								name: "legendmapmt",
								value: "3",
								listeners: {
									"change": function(field, newValue, oldValue, eOpts) {
										if(newValue!=oldValue) me.showPreview();
									}
								}
							}, {
								xtype: 'textfield',
								fieldLabel: lang.__("lower"),
								labelWidth: "20px",
								width: 60,
								name: "legendmapmb",
								value: "3",
								listeners: {
									"change": function(field, newValue, oldValue, eOpts) {
										if(newValue!=oldValue) me.showPreview();
									}
								}
							}, {
								xtype: 'textfield',
								fieldLabel: lang.__("left"),
								labelWidth: "20px",
								width: 60,
								name: "legendmapml",
								value: "3",
								listeners: {
									"change": function(field, newValue, oldValue, eOpts) {
										if(newValue!=oldValue) me.showPreview();
									}
								}
							}, {
								xtype: 'textfield',
								fieldLabel: lang.__("right"),
								labelWidth: "20px",
								width: 60,
								name: "legendmapmr",
								value: "3",
								listeners: {
									"change": function(field, newValue, oldValue, eOpts) {
										if(newValue!=oldValue) me.showPreview();
									}
								}
							}]
						}, {
							xtype: 'container',
							layout: "hbox",
							margin: "5 0 5 0",
							items: [{
								xtype: 'displayfield',
								fieldLabel: lang.__("other page margin(mm)"),
								labelWidth: "120px"
							}, {
								xtype: 'textfield',
								fieldLabel: lang.__("upper"),
								labelWidth: "20px",
								width: 60,
								name: "legendmt",
								value: "10",
								disabled: me.values.legendnoframe=="1"
							}, {
								xtype: 'textfield',
								fieldLabel: lang.__("lower"),
								labelWidth: "20px",
								width: 60,
								name: "legendmb",
								value: "10",
								disabled: me.values.legendnoframe=="1"
							}, {
								xtype: 'textfield',
								fieldLabel: lang.__("left"),
								labelWidth: "20px",
								width: 60,
								name: "legendml",
								value: "10",
								disabled: me.values.legendnoframe=="1"
							}, {
								xtype: 'textfield',
								fieldLabel: lang.__("right"),
								labelWidth: "20px",
								width: 60,
								name: "legendmr",
								value: "10",
								disabled: me.values.legendnoframe=="1"
							}, {
								xtype: 'splitter'
							}, {
								xtype: 'checkbox',
								boxLabel : lang.__("no margin"),
								width: 80,
								name: "legendnoframe",
								inputValue: "1",
								checked: me.values.legendnoframe=="1",
								listeners: {
									change: function(field, newValue, oldValue, eOpts) {
										// 自動にチェックしていたら個別設定を無効化
										me.findFields(["legendmt", "legendmb", "legendml", "legendmr"])
										.each(function(item, index, len) {
											item.setDisabled(field.checked);
										});
									}
								}
							}]
						}]
					}]
				}, {
					id: "headerfooter-tab",
					title: lang.__("header footer"),
					items: [{
						xtype: 'container', cls: 'first-container', border: 1,
						layout: 'hbox',
						items: [{
							xtype : 'radiogroup',
							fieldLabel : lang.__('header<br>left'),
							labelWidth: '50px',
							columns: 2,
							items : [{
								xtype: 'container',
								layout: 'hbox',
								items: [{
									xtype: 'radio',
									name : 'header_l',
									inputValue : null,
									fieldStyle: {
										"margin-top": "15px"
									},
									boxLabel : lang.__('None'),
									checked: true
								}, {
									xtype: 'container',
									margin: "0 0 0 10",
									items: [{
										xtype: 'radio',
										margin: 0,
										name : 'header_l',
										inputValue : "title",
										boxLabel : lang.__('Title<!--2-->')
									}, {
										xtype: 'container',
										layout: "hbox",
										padding: "0 0 3 0",
										items: [{
											xtype: 'radio',
											margin: 0,
											name : 'header_l',
											inputValue : "text",
											boxLabel : lang.__('string')+"&nbsp;"
										}, {
											xtype: 'textfield',
											name: "header_l_text"
										}]
									}]
								}]
							}]
						}]
					}, {
						xtype: 'container', cls: 'first-container', border: 1,
						layout: 'hbox',
						items: [{
							xtype : 'radiogroup',
							fieldLabel : lang.__('header<br>&nbsp;&nbsp;center'),
							labelWidth: '50px',
							columns: 2,
							items : [{
								xtype: 'container',
								layout: 'hbox',
								items: [{
									xtype: 'radio',
									name : 'header_c',
									inputValue : null,
									fieldStyle: {
										"margin-top": "15px"
									},
									boxLabel : lang.__('None'),
									checked: true
								}, {
									xtype: 'container',
									margin: "0 0 0 10",
									items: [{
										xtype: 'radio',
										margin: 0,
										name : 'header_c',
										inputValue : "title",
										boxLabel : lang.__('Title<!--2-->')
									}, {
										xtype: 'container',
										layout: "hbox",
										padding: "0 0 3 0",
										items: [{
											xtype: 'radio',
											margin: 0,
											name : 'header_c',
											inputValue : "text",
											boxLabel : lang.__('string')+"&nbsp;"
										}, {
											xtype: 'textfield',
											name: "header_c_text"
										}]
									}]
								}]
							}]
						}]
					}, {
						xtype: 'container', cls: 'first-container', border: 1,
						layout: 'hbox',
						items: [{
							xtype : 'radiogroup',
							fieldLabel : lang.__('header<br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;right'),
							labelWidth: '50px',
							columns: 2,
							items : [{
								xtype: 'container',
								layout: 'hbox',
								items: [{
									xtype: 'radio',
									name : 'header_r',
									inputValue : null,
									fieldStyle: {
										"margin-top": "15px"
									},
									boxLabel : lang.__('None'),
									checked: true
								}, {
									xtype: 'container',
									margin: "0 0 0 10",
									items: [{
										xtype: 'container',
										layout: "hbox",
										items: [{
											xtype: 'radio',
											margin: 0,
											name : 'header_r',
											inputValue : "date",
											boxLabel : lang.__('print day')
										}, {
											xtype: 'displayfield',
											value: "&nbsp;&nbsp;&nbsp;"
										}, {
											xtype: 'radio',
											margin: 0,
											name : 'header_r',
											inputValue : "time",
											boxLabel : lang.__('print date time')
										}]
									}, {
										xtype: 'container',
										layout: "hbox",
										padding: "0 0 3 0",
										items: [{
											xtype: 'radio',
											margin: 0,
											name : 'header_r',
											inputValue : "text",
											boxLabel : lang.__('string')+"&nbsp;"
										}, {
											xtype: 'textfield',
											name: "header_r_text"
										}]
									}]
								}]
							}]
						}]
					}, {
						xtype: 'container', cls: 'first-container', border: 1,
						layout: 'hbox',
						items: [{
							xtype:  'checkbox',
							name: "fpage",
							fieldLabel : lang.__('footer'),
							labelWidth: "60px",
							boxLabel: lang.__("page number"),
							inputValue: "1"
						}, {
							xtype:  'checkbox',
							name: "fmappage",
							boxLabel: lang.__("map partition no"),
							margin: "0 0 0 10",
							inputValue: "1"
						}]
					}]
				}, {
					id: "index-tab",
					title: lang.__("outline index"),
					items: [{
						xtype: 'container', cls: 'first-container', border: 1,
						items: [{
							xtype: "fieldcontainer",
							fieldLabel : lang.__('outline index'),
							labelWidth: 60,
							items: [{
								xtype:  'checkbox',
								name: "index_enabled",
								boxLabel: lang.__("display"),
								inputValue: "1",
								checked: me.values.index_enabled=="1",
								listeners: {
									change: function(field, newValue, oldValue, eOpts) {
										// 余白なしにチェックしていたら個別設定を無効化
										me.findFields(["index_h", "index_cols", "index_v", "index_rows", "index_size"])
										.each(function(item, index, len) {
											item.setDisabled(!field.checked);
										});

										if(newValue!=oldValue) me.showPreview();
									}
								}
							}, {
								xtype: "container",
								layout: "hbox",
								width: 300,
								items: [{
									xtype:  'combo',
									fieldLabel : lang.__('Horizontal'),
									labelWidth: 20,
									width: 150,
									store: new Ext.data.SimpleStore({
										fields: ['value', 'display'],
										data: [
											["1",  lang.__("number (1、2、3..)")],
											["2",  lang.__("alphabet (A、B、C..)")]
										],
										autoLoad: false
									}),
									displayField: 'display',
									valueField: 'value',
									name: "index_h",
									value: "2",
									editable: false, // 自由入力不可
									//selectOnFocus: true // editable:false の combo は selectOnFocus:false であるべき
									disabled: me.values.index_enabled!="1",
									listeners: {
										"change": function(field, newValue, oldValue, eOpts) {
											if(newValue!=oldValue) me.showPreview();
										}
									}
								}, {
									xtype: "displayfield",
									value: "&nbsp;&nbsp;"
								}, {
									xtype:  'combo',
									width: 40,
									store: new Ext.data.SimpleStore({
										fields: ['value', 'display'],
										data: [
											["1",  "1"],
											["2",  "2"],
											["3",  "3"],
											["4",  "4"],
											["5",  "5"],
											["6",  "6"],
											["7",  "7"],
											["8",  "8"],
											["9",  "9"],
											["10",  "10"]
										],
										autoLoad: false
									}),
									displayField: 'display',
									valueField: 'value',
									name: "index_cols",
									value: "6",
									editable: false, // 自由入力不可
									//selectOnFocus: true // editable:false の combo は selectOnFocus:false であるべき
									disabled: me.values.index_enabled!="1",
									listeners: {
										"change": function(field, newValue, oldValue, eOpts) {
											if(newValue!=oldValue) me.showPreview();
										}
									}
								}, {
									xtype: "displayfield",
									value: lang.__("partition")
								}]
							}, {
								xtype: "container",
								layout: "hbox",
								width: 300,
								items: [{
									xtype:  'combo',
									fieldLabel : lang.__('Vertical'),
									labelWidth: 20,
									width: 150,
									store: new Ext.data.SimpleStore({
										fields: ['value', 'display'],
										data: [
											["1",  lang.__("number (1、2、3..)")],
											["2",  lang.__("alphabet (A、B、C..)")]
										],
										autoLoad: false
									}),
									displayField: 'display',
									valueField: 'value',
									name: "index_v",
									value: "1",
									editable: false, // 自由入力不可
									//selectOnFocus: true // editable:false の combo は selectOnFocus:false であるべき
									disabled: me.values.index_enabled!="1",
								}, {
									xtype: "displayfield",
									value: "&nbsp;&nbsp;"
								}, {
									xtype:  'combo',
									width: 40,
									store: new Ext.data.SimpleStore({
										fields: ['value', 'display'],
										data: [
											["1",  "1"],
											["2",  "2"],
											["3",  "3"],
											["4",  "4"],
											["5",  "5"],
											["6",  "6"],
											["7",  "7"],
											["8",  "8"],
											["9",  "9"],
											["10",  "10"]
										],
										autoLoad: false
									}),
									displayField: 'display',
									valueField: 'value',
									name: "index_rows",
									value: "6",
									editable: false, // 自由入力不可
									//selectOnFocus: true // editable:false の combo は selectOnFocus:false であるべき
									disabled: me.values.index_enabled!="1",
								}, {
									xtype: "displayfield",
									value: lang.__("partition")
								}]
							}, {
								xtype:  'textfield',
								name: "index_size",
								fieldLabel : lang.__('width(mm)'),
								labelWidth: 50,
								width: 95,
								value: "5",
								disabled: me.values.index_enabled!="1",
								listeners: {
									"change": function(field, newValue, oldValue, eOpts) {
										if(newValue!=oldValue) me.showPreview();
									}
								}
							}]
						}]
					}, {
						xtype: 'container', cls: 'first-container', border: 1,
						items: [{
							xtype:  'checkbox',
							name: "printindex",
							fieldLabel : lang.__("index map"),
							labelWidth: 110,
							boxLabel: lang.__("Export(only map)"),
							inputValue: "1"
						}]
					}]
				}]
			}]
		});
		return formPanel;
	},

	onHideDialog : function()
	{
		var me = this;
		if(me.resetOnHide) {
			//範囲レイヤ非表示
			this.pdfRangeLayer.onHideDialog();
		}
	},

	/**
	 * @param {Array<String>} names フィールド名リスト
	 * @return {Ext.util.MixedCollection<String, Field>}
	 */
	findFields: function(names) {
		var me = this;
		var coll = new Ext.util.MixedCollection();
		for(var idx in names) {
			var name = names[idx];
			var field = me.formPanel.form.findField(name);
			coll.add(name, field);
		}
		return coll;
	},

	setComboboxByValue: function(combo, value) {
		combo.select(combo.findRecordByValue(value));
	},

	setColsRows: function(cols, rows) {
		var me = this;
		me.ignoreColsRowsChange = true;
		me.values.splitprint = rows+" x "+cols;
		me.formPanel.form.setValues({
			"cols": cols,
			"rows": rows
		});
		me.ignoreColsRowsChange = false;
	},

	onchangePaperField: function(field) {
		var me = this;

		// 変更したフィールド名
		var inputName = field.getName();
		// 「用紙サイズ」、「用紙向き」の変更フラグ
		var paperChanged = (inputName=="rotate" || inputName=="pagesize");
		// 「マップ出力サイズ」の変更フラグ
		var mapSizeChanged = (inputName.indexOf("mapsize_")==0);
		// 地図出力サイズ（A判用）
		var mapSizeA = me.formPanel.form.findField("mapsize_a");
		// 地図出力サイズ（B判用）
		var mapSizeB = me.formPanel.form.findField("mapsize_b");

		// 分割印刷の縦横を変更した場合は、地図出力サイズをユーザ指定に変更する
		if(! me.ignoreColsRowsChange) {
			if(inputName=="rows" || inputName=="cols") {
				me.setComboboxByValue(mapSizeA, "-1");
				me.setComboboxByValue(mapSizeB, "-1");
			}
		}

		// 現在の設定値を取得
		var values = me.getValues();

		// 「用紙向き」
		var yoko = values.rotate=="1";

		// 「用紙サイズ」と「マップ出力サイズ」の連動
		// ※詳細設定時のみ。かんたん設定の場合は無いので不要。
		if(mapSizeA!=null || mapSizeB!=null) {
			// 設定状態を取得
			var pageSize = values.pagesize;
			var type = pageSize.substr(0,1);
			var size = pageSize.substr(1,1);

			// 「マップ出力サイズ」の選択中のサイズをA判とB判で連動
			var /*String*/ mapSize = (type=="a" ? mapSizeA : mapSizeB).getValue();
			if(paperChanged) {
				me.setComboboxByValue(mapSizeA, mapSize);
				me.setComboboxByValue(mapSizeB, mapSize);
			}

			// 「用紙サイズ」のA判B判に応じて
			// 「マップ出力サイズ」で表示する選択ボックスを変更
			if(type=="a") { mapSizeA.show(); mapSizeB.hide(); }
			else         { mapSizeA.hide(); mapSizeB.show(); }

			// 地図出力サイズがユーザ指定の場合
			if (mapSizeA.value == -1) {
				var cols = values.cols;
				var rows = values.rows;
				//<span class="ja">用紙サイズ変更で指定サイズなら最大サイズ調整</span>
				//<span class="en">Adjust the largest size by change paper size if size is specified </span>
				//if (paperChanged) this.checkMapDivSize();
				if (paperChanged) {
					//<span class="ja">A0,B0x2を最大とする</span>
					//<span class="en">Consider A0,B0x2 as the largest ones</span>
					var maxSize = Math.pow(2, size+1) * 2;
					cols = Math.min(maxSize, cols);
					rows = Math.min(maxSize/cols, rows);
				}
				me.setColsRows(Math.floor(cols), Math.floor(rows));
			}
			// 地図出力サイズがユーザ指定でない場合は
			// 用紙サイズ・地図出力サイズ、分割印刷の縦横を自動調整する
			else {
				// 分割印刷する縦横の数
				var cols = 1;
				var rows = 1;
				var rate = size-mapSize; // String-String=Integer

				// 「用紙サイズ」＝「マップ出力サイズ」の場合は何もしない
				if(rate==0) {
					// do nothing
				}
				// 「用紙サイズ」＞「マップ出力サイズ」の場合、
				// 「用紙サイズ」＝「マップ出力サイズ」となるように調整する
				else if(rate < 0) {

					// 「用紙サイズ」、「用紙向き」を変更時は
					// 「マップ出力サイズ」を調整する
					if(paperChanged) {
						me.setComboboxByValue(mapSizeA, size);
						me.setComboboxByValue(mapSizeB, size);
						alert(lang.__("adjust map output size to paper size"));
					}
					// 「マップ出力サイズ」を変更時は
					// 「用紙サイズ」を調整する
					else if(mapSizeChanged) {
						var pageSizeCombo = me.formPanel.form.findField("pagesize");
						var newPageSize = type+mapSize;
						me.setComboboxByValue(pageSizeCombo, newPageSize);
						alert(lang.__("Paper size adjust to map output size."));
					}
				}
				// 「用紙サイズ」＜「マップ出力サイズ」の場合、
				// 分割印刷する縦横の数を調整する
				else if(rate > 0) {
					switch (rate) {
						case 1: case 2: cols=2; rows=2; break;
						case 3: case 4: cols=4; rows=4; break;
						case 5: case 6: cols=8; rows=8; break;
					}
					if (rate % 2 == 1) if (yoko) cols/=2; else rows/=2;
				}

				me.setColsRows(cols, rows);
			}
		}

		// 範囲は一旦リセットして、再表示
		me.values.bbox = null;
		me.showPrintRange();

		// プレビュー画像を表示
		me.showPreview();
	},

	showPrintRange: function() {
		var me = this;
		var bounds = null;
		var bbox = me.values.bbox;
		if(!!bbox && (bbox=bbox.split(",")).length==4) {
			bounds = [parseFloat(bbox[0]), parseFloat(bbox[1]),parseFloat(bbox[2]), parseFloat(bbox[3])];
		}
		me.pdfRangeLayer.showPrintRange(bounds);
	},

	showPreview: function() {
		var me = this;
		var stmap = me.stmap;
		var pdfControl = me.pdfControl;

		// プレビュー表示ページ数を更新
		me.updatePreviewPageNum();

		// PDF 生成処理をリクエスト
		var params = pdfControl.createPdfParams();
		params.preview = "1"; // プレビューフラグをたてる
		params.prev_col =  $("select[name='prev_col']").val();
		params.prev_row =  $("select[name='prev_row']").val();
		stmap.api.createPdf(params, function(data) {
			var info = data;
			info.time = params.time;
			info.layertimes = params.layertimes;
			info.onlyPubView = params.onlyPubView;
			me._showPreview(info);
		});
	},

	// eコミマップのPdfWriterから移植
	/** <span class="ja">プレビュー表示</span><span class="en">Display preview</span> */
	_showPreview : function(info, params)
	{
		var me = this;
		var stmap = me.stmap;
		try {
			var previewMapImageContainer = me.previewMapImageContainer;
			var preview = $(previewMapImageContainer.el.dom);

			var w = preview.width();
			var h = preview.height();
			var div = document.createElement('div');
			div.style.position = "relative";
			div.className = "pdf_preview_div";

			var pdfW = info.pageWidth;
			var pdfH = info.pageHeight;

			if (pdfW && pdfH) {
				var pageDiv = document.createElement('div');
				pageDiv.className = "preview_page";
				var pageX = 0;
				var pageY = 0;
				var pageW = w-4;
				var pageH = h-4;
				if (pdfW/pdfH > w/h) {
					pageH = pageW/pdfW * pdfH;
					pageY = (h-pageH)/2;
				} else {
					pageW = pageH/pdfH * pdfW;
					pageX = (w-pageW)/2;
				}
				this._setStyleRect(pageDiv.style, pageX, pageY, pageW, pageH);
				div.appendChild(pageDiv);
				//<span class="ja">地図画像</span>
				//<span class="en">Map image</span>
				if (info.map) {
					var mapDiv = this._createPreviewDiv(lang.__('map'), "preview_map", info.map, pdfW, pdfH, pageX, pageY, pageW, pageH);
					div.appendChild(mapDiv);


					//<span class="ja">地図画像URLを設定</span>
					//<span class="en">Setting for map image URL</span>
					//var wmsUrl = this.eMap.getContentsWmsURL();

					var wmsUrl = null;
					var layerIds = stmap.getVisibleLayerIds();
					if(layerIds.length) {
						wmsUrl  = SaigaiTask.contextPath+"/page/map/wmsAuth/?SERVICE=WMS";
						var mapInfo = map.ecommaps[0].mapInfo;
						wmsUrl += "&mid="+mapInfo.mapId+"&cid="+mapInfo.communityId;
						//wmsUrl += "&LAYERS="+stmap.getVisibleLayerIds().reverse().join(",") + "&STYLES="+styleParams.reverse().join(",");
						var layersParam = [];
						var styleParams = [];
						for(var idx in layerIds) {
							var layerId = layerIds[idx];
							var layerInfo = map.getLayerInfo(layerId);
							var styleId = layerInfo.params.STYLES;
							// 登録情報：公開のみ表示
							if(info.onlyPubView=="1") {
								// 公開ビューレイヤがあればレイヤID入れ替え
								if(!!layerInfo.pubView) layerId = layerInfo.pubView;
								// _pubが付かないレイヤIDは非公開レイヤのため印刷不可
								else if(layerId.indexOf("_pub")==-1) continue;
								// _pubが付くレイヤIDなら、印刷可能
							}
							// レイヤID追加、スタイルID追加、フィルタ追加
							layersParam.push(layerId);
							styleParams.push(styleId);
							var filterkey=layerInfo.filterkey;
							var grayout = layerInfo.getGrayout();
							if(!!filterkey) {
								wmsUrl += "&filterkey="+filterkey+"&filterlayer="+layerId+"&grayout="+grayout;
								break;
							}
						}
						wmsUrl += "&LAYERS="+layersParam.reverse().join(",") + "&STYLES="+styleParams.reverse().join(",");
					}
					if (wmsUrl) {
						var previewURL = wmsUrl+"&REQUEST=GetMap&FORMAT=image/png";
						previewURL += "&BBOX="+info.bbox.join(',');
						previewURL += "&WIDTH="+Math.floor(info.map[2]/pdfW*pageW)+"&HEIGHT="+Math.floor(info.map[3]/pdfH*pageH);
						previewURL += "&rate="+(pdfW/pageW)+"&iconrate="+(pageW/pdfW*info.iconRate)+"&linerate="+(pageW/pdfW*info.lineRate);
						previewURL += "&SRS=EPSG:"+stmap.epsg + "&epsg="+stmap.epsg;
						previewURL += "&TRANSPARENT=true";
						if("time" in info) previewURL += "&time="+info.time;
						if("layertimes" in info) previewURL += "&layertimes="+info.layertimes;
						previewURL += "&"+new Date().getTime();

/*
						// 最大幅は画像コンテナの幅
						var maxw = previewMapImageContainer.width;
						// 最大高さはhboxコンテナの高さ
						var maxh = maxw;

						var extImgObj = stmap.createImg(previewURL, lang.__("Print preview(only registered info)"), maxw, maxh);
						previewMapImageContainer.removeAll();
						previewMapImageContainer.add(extImgObj);

						// プレビュー画像の枠をセット
						if(!!extImgObj) extImgObj.getEl().setStyle("border", "1px solid lightgray");
*/
						mapDiv.style.background = "url('"+previewURL+"')";
					}
				}

				//index
				if (info.index_h) div.appendChild(this._createPreviewDiv(lang.__('index'), "preview_index_h", info.index_h, pdfW, pdfH, pageX, pageY, pageW, pageH));
				if (info.index_v) div.appendChild(this._createPreviewDiv(lang.__('index'), "preview_index_v", info.index_v, pdfW, pdfH, pageX, pageY, pageW, pageH));

				//<span class="ja">枠</span>
				//<span class="en">Frame</span>
				div.appendChild(this._createPreviewDiv(lang.__('Map Flame'), "preview_frame", info.frame, pdfW, pdfH, pageX, pageY, pageW, pageH));

				//TODO marker

				//title
				if (info.title) div.appendChild(this._createPreviewDiv(lang.__('Map title'), "preview_title", info.title, pdfW, pdfH, pageX, pageY, pageW, pageH));
				//legend
				if (info.legend) div.appendChild(this._createPreviewDiv(lang.__('Legend'), "preview_legend", info.legend, pdfW, pdfH, pageX, pageY, pageW, pageH));
				//scale
				if (info.scale) div.appendChild(this._createPreviewDiv(lang.__('scale'), "preview_scale", info.scale, pdfW, pdfH, pageX, pageY, pageW, pageH));
				//description
				if (info.description) div.appendChild(this._createPreviewDiv(lang.__('Explanation, annotations'), "preview_description", info.description, pdfW, pdfH, pageX, pageY, pageW, pageH));
				//attribution
				if (info.attribution) div.appendChild(this._createPreviewDiv(lang.__('Author info'), "preview_attribution", info.attribution, pdfW, pdfH, pageX, pageY, pageW, pageH));
				//feature
				if (info.feature) div.appendChild(this._createPreviewDiv(lang.__('location description'), "preview_feature", info.feature, pdfW, pdfH, pageX, pageY, pageW, pageH));

				//TODO header
				//TODO footer
			}
			preview.html("");
			preview.append(div);

		} catch (e) { console.error(e); }
	},

	/**
	 * プレビュー表示ページ数を更新
	 */
	updatePreviewPageNum: function() {
		var me = this;
		var values = me.getValues();
		var cols = values.cols;
		var rows = values.rows;
		var onchange = function() { me.showPreview(); };

		var prevCol = $("select[name='prev_col']");
		if(0<prevCol.length) {
			if(cols!=$("option", prevCol).length) {
				prevCol.html("");
				var select = prevCol.get(0);
				for (var i=0; i<cols; i++) {
					var option = document.createElement("option");
					option.value = i;
					option.innerHTML = i+1;
					select.appendChild(option);
				}
			}
			prevCol.off("change").on("change", onchange);
		}

		var prevRow = $("select[name='prev_row']");
		if(0<prevRow.length) {
			if(rows!=$("option", prevRow).length) {
				prevRow.html("");
				var select = prevRow.get(0);
				for (var i=0; i<rows; i++) {
					var option = document.createElement("option");
					option.value = i;
					option.innerHTML = i+1;
					select.appendChild(option);
				}
			}
			prevRow.off("change").on("change", onchange);
		}
	},


	/** @param rect <span class="ja">PDF座標の左下幅高さ</span><span class="en">Width & height of PDF coordinate's left-bottom corner.</span> */
	_createPreviewDiv : function(name, className, rect, pdfW, pdfH, pageX, pageY, pageW, pageH)
	{
		var div = document.createElement('label');
		if (!rect) return div;
		div.title = name;
		div.className = className;
		this._setStyleRect(div.style, rect[0]/pdfW*pageW+pageX, (pdfH-rect[1]-rect[3])/pdfH*pageH+pageY, rect[2]/pdfW*pageW, rect[3]/pdfH*pageH);
		return div;
	},
	_setStyleRect : function(style, x, y, w, h)
	{
		style.left = x+"px";
		style.top = y+"px";
		style.width = w+"px";
		style.height = h+"px";
	},

	getValues: function() {
		var me = this;

		// 簡単設定のformPanelには一部の設定値しかないので、
		// me.values にすべての設定値を保持するようにする
		var values = me.formPanel.getValues();
		{
			var fields = me.formPanel.form.getFields().items;
			for(var idx in fields) {
				var field = fields[idx];
				if(field.xtype.indexOf("radio")==0) {
					// radioの場合、チェック中の値だけ取得する
					if(field.checked) {
						var name = field.name;
						var val = field.inputValue;
						values[name] = val;
					}
				}
				else if(field.xtype.indexOf("checkbox")==0) {
					// checkboxの場合、チェック中の値だけ取得する
					var name = field.name;
					var val = field.inputValue;
					if(field.checked) {
						values[name] = val;
					}
					else {
						if(name=="legendpos") {
							delete me.values[name];
						}
						// legenddisplay:範囲内に地物のない登録情報の凡例も表示する
						// これだけは チェック時:0、未チェック:1 になるので注意
						else if(name=="legenddisplay") {
							me.values[name] = "1";
						}
						else {
							values[name] = "0";
						}
					}
				}
			}

		}
		Ext.apply(me.values, values);

		//<span class="ja">範囲設定</span>
		//<span class="en">Setting the range</span>
		if(me.pdfRangeLayer!=null) {
			me.values.bbox = me.pdfRangeLayer.getBBOX();
		}

		// コピーを返却
		return Ext.apply({}, me.values);
	},

	isExportable: function() {
		var me = this;
		var values = me.getValues();
		return ! (values.printmap==0 && values.printlegend==0);
	},

	updateExportButtonEnabled : function() {
		var me = this;
		// 出力内容でマップと凡例のどちらも出力しない場合はエクスポート不可
		if(me.isExportable()) {
			me.exportButton.setTooltip("");
			me.exportButton.enable();
		}
		else {
			me.exportButton.setTooltip(lang.__("Select at least one export content."));
			me.exportButton.disable();
		}
	},

	/**
	 * 印刷実行時の処理
	 */
	onexport: function() {
		var me = this;
		me.progressbar.show();
		me.downloadButton.hide();
		//me.formPanel.hide(); // 再表示するとレイアウトが崩れる？
		me.exportButton.hide();
		me.exportImageButton.hide();

		me.pdfControl.print();

		// パラメータを取得してからformを無効にする
		//me.formPanel.disable();
		me.topToolbar.disable();
		me.contentsContainer.disable();
	},

	/**
	 * 印刷成功時の処理
	 */
	onsuccess: function() {
		var me = this;
		me.progressbar.reset(true);
		me.progressbar.text = me.progressbarInitText;
		me.progressbar.hide();
		me.downloadButton.show();
		//me.formPanel.enable();
		//me.formPanel.show();
		me.topToolbar.enable();
		me.contentsContainer.enable();
		me.exportButton.show();
		me.exportImageButton.show();
	},
	CLASS_NAME: "SaigaiTask.Map.view.PrintPreviewWindow"
};