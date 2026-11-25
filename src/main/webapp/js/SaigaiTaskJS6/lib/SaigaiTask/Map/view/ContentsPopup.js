/**
 * 1件分の登録情報をポップアップ表示するクラスです.
 * @class SaigaiTask.Map.view.ContentsPopup
 * @requires SaigaiTask/Map/view/Popup.js
 */
SaigaiTask.Map.view.ContentsPopup = new SaigaiTask.Class(SaigaiTask.Map.view.Popup, {

	stmap: null,

	/**
	 * 登録情報のレイヤ情報
	 * @type {SaigaiTask.Map.Layer.LayerInfo}
	 */
	layerInfo: null,

	initialize: function(stmap) {
		this.stmap = stmap;
	},

	/**
	 * 1件分の登録情報をポップアップします.
	 * 属性はグリッド形式で表示します.
	 * @param {Object}  options
	 * @param {Boolean} options.fromList リストへ戻るフラグ
	 * @param {Boolean} options.pinned ピン留めフラグ
	 */
	show: function(layerId, fid, result, center, bbox, options) {
		var me = this;
		var stmap = me.stmap;
		var items = new Array(); // Ext widget

		//地図初期表示時かどうか
		var pinned = false;
		if(typeof options != 'undefined'){
			pinned = options.pinned;
		}

		// ポップアップの位置が決まっていない場合は、登録情報から取得する
		if((typeof center=='undefined' || center==null) && result.geom[0] != null){
			var wkt = result.geom[0];
			try{
				var wktFormat = new ol.format.WKT();
				var feature = wktFormat.readFeature(wkt);
				var centroid = ol.extent.getCenter(feature.getGeometry().getExtent());
				center = [centroid[0], centroid[1]];
				/* ポップアップ表示後にpanIntoViewで移動処理があるのでここで地図移動はやらなくてよい（やるとずれる）
				// センターに設定
				stmap.setCenter(center);
				*/
			}catch(e) {
				alert(lang.__("Unable to get position info."));
				console.error(lang.__("Failed to get position info :")+layerId+"."+fid);
				console.error(e);
				return;
			}
		}

		// タイトル
		var layerInfo = me.layerInfo = stmap.getLayerInfo(layerId);
		var layer = layerInfo.getLayer();
		var title = null;
		if(layerInfo!=null) title = layerInfo.name;

		// 添付ファイルのレイアウトを指定する
		// 縦型: vbox   横型: hbox
		var layout = "vbox";

		// 画像と属性を横並びにするHBox
		var hbox = {
			xtype: 'container',
			layout: layout,
			width: 0,
			items: []
		};
		var hboxContainerObj = Ext.create('Ext.container.Container', hbox);

		// ファイル
		var files = result.files;
		if(files && 0<files.length) {
			if(hboxContainerObj.layout.type=="hbox") {
				// 画像のコンテナを生成
				var imgContainerWidth = 256; // ポップアップウィンドウの画像の幅はいくつにする？
				var extImgContainer = {
					xtype: 'container',
					width: imgContainerWidth,
					style: {
						'text-align': 'center',
						cursor: 'pointer'
					}
				};
				var extImgContainerObj = Ext.create('Ext.container.Container', extImgContainer);

				// HBoxに配置する
				hboxContainerObj.add(extImgContainerObj);
				hbox.width += extImgContainer.width;

				// 最大幅は画像コンテナの幅
				var maxw = imgContainerWidth;
				// 最大高さはhboxコンテナの高さ
				var maxh = maxw;

				var filesIdx = 0;
				while(filesIdx<files.length) {
					// 画像URLのサーバ名を動的に取得する
					var server = stmap.ecommaps[0].ecommapURL+'/..';
					// 画像URL
					var fileURL = files[filesIdx];
					if(fileURL.indexOf('http')==-1) fileURL = server + fileURL;
					var fileTitle = files[filesIdx+1];

					var extImgObj = stmap.createImg(fileURL, fileTitle, maxw, maxh);
					extImgContainerObj.add(extImgObj);

					filesIdx += 2;
				}
			}
		}

		// 属性
		var attrs = result.attrs;
		// レイヤ情報から編集フラグを取得する
		var editable = false;
		if(typeof layerInfo.editable!="undefined") {
			editable = layerInfo.editable;
		}
		var editablePopup = false;
		if(editable && editablePopup) {
			// ポップアップ内編集モードを表示
			// 編集フォームを追加
			var contentsFormPanel = new SaigaiTask.Map.view.ContentsFormPanel(stmap, layerId, null, fid, content);
			var width = 250;
			contentsFormPanel.formPanel.setWidth(width);
			hboxContainerObj.add(contentsFormPanel.formPanel);
			hbox.width += width;
		}
		else {
			// 属性グリッドを表示
			var grid = me.createAttrGrid(attrs, layerInfo, options && options.copilotAttrNames, options && options.copilotProps);

			// HBoxに配置する
			hboxContainerObj.add(grid);
			hbox.width += grid.width;
		}

		// ファイル
		var files = result.files;
		if(files && 0<files.length) {
			if(hboxContainerObj.layout.type=="vbox") {
				// ファイルフォームパネル
				// 添付ファイルフォームを生成
				var contentsFileFormPanel = me.contentsFileFormPanel = new SaigaiTask.Map.view.ContentsFileFormPanel(stmap, result, {
					mid: stmap.mapId,
					layerId: layerId,
					fid: fid,
					editable: false
				});
				var imagesViewPanel = contentsFileFormPanel.formPanel;
				imagesViewPanel.setWidth(250);
				hboxContainerObj.add(imagesViewPanel);
			}
		}

		items.push(hboxContainerObj);


		// 一覧へ戻るボタン
		if(typeof options!='undefined' && options['fromList']){
			var button = Ext.create("Ext.Button", {
				text: lang.__("Return to list<!--2-->"),
				scale : 'small',
				handler: function() {
					if(stmap.popupManager!=null) {
						stmap.popupManager.close(me.popup);
					}
					stmap.clickSearch(center, bbox, me.popup.pinned);
					return false;
				}
			});
			items.push(button);
		}

		var map = stmap.map;
		if(stmap.popupManager!=null) {
			stmap.popupManager.closeAll();
		}

		var externalData = result.external;
		var toolbarData = {
			buttons: []
		};
		if(externalData){
			toolbarData = externalData.toolbar;
		}
		else {
			// 属性情報の設定からツールバーボタンを生成する
			for(var idx=0; idx<attrs.length; idx++) {
				var attr = attrs[idx];
				var attrId = attr.attrId;
				var value = attr.attrValue;
				var attrInfo = layerInfo.getAttrInfo(attrId);
				if(attrInfo==null || attrInfo.buttonData==null) continue;
				var buttonData = {
					url: value
				};
				SaigaiTask.Map.extend(buttonData, attrInfo.buttonData);
				toolbarData.buttons.push(buttonData);
			}
		}

		// 編集可のレイヤの場合
		if(editable) {
			if(typeof toolbarData.buttons=="undefined") {
				toolbarData.buttons = [];
			}
			var deleteButton = {
				text: lang.__("Delete"),
				icon: stmap.icon.getURL("deleteIconURL"),
				handler: function() {
					// 時間指定中なら削除禁止とする
					if(!!SaigaiTask.PageURL.getTime()) {
						alert(lang.__("Can't delete during time set."));
						return;
					}
					if(confirm(lang.__("Are you sure to delete?"))) {
						stmap.api.deleteContent(layerId, fid, function() {
							if(stmap.popupManager!=null) {
								stmap.popupManager.close(me.popup);
							}
							if(layer!=null) {
								layer.refreshParams({
									nocache: true
								});
							}
							stmap.dispatchEvent({type: stmap.EventType.successcontentsdelete,
								contentsPopup: me,
								layerInfo: layerInfo
							});
						});
					}
				}
			};
			if(editablePopup) {
				// 保存ボタンの追加
				toolbarData.buttons.push({
					text: lang.__("Save"),
					icon: stmap.icon.getURL("editIconURL"),
					handler: function() {
						contentsFormPanel.submit();
					}
				});
				// 削除ボタンの追加
				toolbarData.buttons.push(deleteButton);
			}
			else {
				// 編集ボタンの追加
				toolbarData.buttons.push({
					text: lang.__("Edit"),
					icon: stmap.icon.getURL("editIconURL"),
					handler: function() {
						if(stmap.popupManager!=null) {
							// 時間指定中なら編集禁止とする
							if(!!SaigaiTask.PageURL.getTime()) {
								alert(lang.__("Can't edit during time set."));
								return;
							}

							var wkt = result.geom[0];
							var wktFormat = new ol.format.WKT();
							var feature = wktFormat.readFeature(wkt);
							stmap.popupManager.close(me.popup);
							new SaigaiTask.Map.view.ContentsFormWindow({
								stmap: stmap,
								layerInfo: layerInfo,
								fid: fid,
								lonlat: center,
								feature: feature,
								content: result
							});
						}
					}
				});
				// 削除ボタンの追加
				toolbarData.buttons.push(deleteButton);
				
				// 親子地物
				var parentButton = {
					text: lang.__("Parent"),
					glyph: "x1FABF",
					handler: function() {
						// 親地物として設定
						var uuid = result.meta[9];
						SaigaiTask.Page.Parentfid.setParentInfo(layerId, fid, uuid);
					}
				};				
				toolbarData.buttons.push(parentButton);
				var childButton = {
					text: lang.__("Child"),
					glyph: "x1F95A",
					handler: function() {
						// 子地物として設定
						var uuid = result.meta[9];
						SaigaiTask.Page.Parentfid.setChildInfo(layerId, fid, uuid);
					}
				};				
				toolbarData.buttons.push(childButton);
			}
		}

		// ExtPopupのオプション
		var option = {
			map: stmap,
			olmap: map,
			center: center,
			items: items,
			toolbarData: toolbarData,
			panelWidth: hbox.width,
			layerId: layerId,
			featureId: fid,
			title: title,
			pinned: pinned,
			metadataId: layerInfo.metadataid,
			searchButtonInfo: {
				url: stmap.api.url.contentsSearchURL,
				mid: stmap.mapId,
				contentsLayers: stmap.ecommaps[0].contentsLayers,
				featureInfo: result
			}
		};

		// 登録情報ポップアップ表示前イベント
		stmap.dispatchEvent(stmap.EventType.beforeshowcontentpopup, {
			options: option
		});

		me.showExtPopup(option);

		// URL再現用のポップアップパラメータの付与
		me.popup.popupParam = layerId+"."+fid;
	},

	createDeleteButton: function() {

	},

	/**
	 * 登録情報の属性グリッドを生成します.
	 * @param attrs 属性情報配列
	 * @param layerInfo レイヤ情報
	 */
	createAttrGrid: function(attrs, layerInfo, allowedAttrNames, copilotProps) {
		var grid = null;
		if(attrs){
			var data = (function(attrs){
				var data = new Array();
				for(var idx=0; idx<attrs.length; idx++) {
					var attr = attrs[idx];
					var attrId = attr.attrId;
					var attrInfo = !!layerInfo ? layerInfo.getAttrInfo(attrId) : null;
					var name = attr.attrName || attrId;
					if(attrInfo!=null && !!attrInfo.name) name = attrInfo.name;
					if(Array.isArray(allowedAttrNames)
							&& allowedAttrNames.indexOf(attrId)==-1
							&& allowedAttrNames.indexOf(attr.attrName)==-1
							&& allowedAttrNames.indexOf(name)==-1) continue;
					var value = attr.attrValue;
					if(typeof value=="undefined" || value==null) value = "";
					// JSONArray 文字列かどうか
					var jsonDataExps = null;
					try {jsonDataExps=jQuery.parseJSON(attrInfo.dataExp)} catch(e){/* do nothing */}
					if(jsonDataExps!=null) {
						for(var jsonDataExpsIdx in jsonDataExps) {
							var jsonDataExp = jsonDataExps[jsonDataExpsIdx];
							if(typeof jsonDataExp[attr.attrValue]!="undefined") {
								value = jsonDataExp[attr.attrValue];
								break;
							}
						}
					}
					// UTM 項目の加工
					if (attrInfo!=null && attrInfo.utmcolumn) {
						var val = value.replace(/ /g, '');
						if (val.match(/^[0-9]{2}[A-Z]{3}[0-9]{6}$/)) {
							value = val.replace(/(.....)(...)(...)/, '$1 $2 $3');
						}
						else if (val.match(/^[0-9]{2}[A-Z]{3}[0-9]{8}$/)) {
							value = val.replace(/(.....)(....)(....)/, '$1 $2 $3');
						}
						else if (val.match(/^[0-9]{6}$/)) {
							value = val.replace(/(...)(...)/, '$1 $2');
						}
						else if (val.match(/^[0-9]{8}$/)) {
							value = val.replace(/(....)(....)/, '$1 $2');
						}
					}

					// 更新通知時間(分)以内に変更があったものに赤矢印を付ける
					var updateMark = "";
					if (attr.attrUp == true){
						updateMark = "<font class='update-mark'>⤴</font>";
					}

					// レイヤ情報で非表示属性になっていれば表示しない
					if(!!layerInfo && !layerInfo.isVisibleAttr(attrId)) continue;

					// HTMLエスケープ
					value = SaigaiTask.Map.util.CommonUtil.escapeXml(value);

					if (attrId=="_pub" || attrId=="trackdataid") {	// 「公開」「災害時」属性の場合、attrgroupを"_nogroup_last"にする
						data.push({
							attrId: attrId,
							name: name,
							value: value+updateMark,
							datatype: attrInfo && attrInfo.dataTypeId,
							attrgroup: "_nogroup_last"
						});
					}
					else {
						data.push({
							attrId: attrId,
							name: name,
							value: value+updateMark,
							datatype: attrInfo && attrInfo.dataTypeId,
							attrgroup: ""
						});
					}
				}
				return data;
			})(attrs);
			// もし、表示属性がない場合は追加する
			if(!!layerInfo) {
				for(var idx in layerInfo.attrInfos) {
					var attrInfo = layerInfo.attrInfos[idx];
					var attrId = attrInfo.attrId;
					if(Array.isArray(allowedAttrNames)
							&& allowedAttrNames.indexOf(attrId)==-1
							&& allowedAttrNames.indexOf(attrInfo.name)==-1) continue;
					if(layerInfo.isVisibleAttr(attrId)) {
						var exist = false;
						for(var idx2 in data) {
							var attr = data[idx2];
							if(attr.attrId==attrId) {
								exist = true;
								break;
							}
						}
						if(!exist) {
							// 無効な属性の場合（公開ビューレイヤの非公開属性）
							var value = null //"(属性がありません)"
							if(attrInfo.disabled) {
								value = "-";
							}
							data.push({
								attrId: attrId,
								name: attrInfo.name,
								value: value,
								datatype: attrInfo.dataTypeId,
								attrgroup: attrInfo.name,
								closed: attrInfo.closed,
								tips: attrInfo.tips
							});
						}
					}
				}
			}
			// disporder順でソート
			if(!!layerInfo) {
				data.sort(function(attr1, attr2) {
					return layerInfo.evalAttrSort(attr1.attrId, attr2.attrId);
				});
			}
			// Copilot GeoJSON に記述された属性で、DB属性と対応しないものを追加表示する
			if(copilotProps && typeof copilotProps=="object") {
				for(var propName in copilotProps) {
					if(!copilotProps.hasOwnProperty(propName)) continue;
					var matched = false;
					for(var dataIdx=0; dataIdx<data.length; dataIdx++) {
						if(data[dataIdx].attrId==propName || data[dataIdx].name==propName) {
							matched = true;
							break;
						}
					}
					if(matched) continue;
					var propValue = copilotProps[propName];
					if(typeof propValue=="undefined" || propValue==null) propValue = "";
					else if(typeof propValue=="object") propValue = JSON.stringify(propValue);
					data.push({
						attrId: "copilot:" + propName,
						name: SaigaiTask.Map.util.CommonUtil.escapeXml(String(propName)),
						value: SaigaiTask.Map.util.CommonUtil.escapeXml(String(propValue)),
						attrgroup: ""
					});
				}
			}

			// 属性グループ対応
			// MapAction.java の「// 属性グループを追加（DBには保存しない）」によって、
			// 地図レイヤ属性情報で設定したグループが、layerinfo に入っている
			var existingAttrgrpFlg = false;	// 属性グループが存在するかのフラグ
			var nogroupingData = [];		// グルーピングしない属性
			var groupingData = [];			// グルーピングする属性
			var groupingDataArr = [];		// グルーピングする属性の配列（2次元配列）
			var attrgroupName = "";			// 属性グループ名
			var attrgrpCnt = 0;				// 属性グループの数
			var attrgroupClosed = {};		// 属性グループのデフォルト折り畳みフラグを格納する連想配列
			var attrgroupTips = {};			// 属性グループのTipsを格納する連想配列

			for (var idx in data){

				// グルーピングする属性／しない属性で分ける
				if (data[idx].attrId=="_pub" || data[idx].attrId=="trackdataid") {	// 「公開」「災害時」属性の場合は、別扱い
					// 何もしない
				}
				else if (existingAttrgrpFlg) {
					groupingData.push(data[idx]);
					groupingData[groupingData.indexOf(data[idx])].attrgroup=attrgroupName;
					groupingDataArr[attrgrpCnt-1].push(data[idx]);
				}
				else
					nogroupingData.push(data[idx]);

				// 属性グループが存在していたら、フラグを立てる
				if (data[idx].datatype=="group") {
					existingAttrgrpFlg = true;

					// 属性グループは、属性リストから除去しておく
					if (attrgrpCnt == 0)
						nogroupingData.splice(idx,1);
					else {
						var indexOfAttrgrp = groupingDataArr[attrgrpCnt-1].indexOf(data[idx]);
						groupingDataArr[attrgrpCnt-1].splice(indexOfAttrgrp,1);
					}
					// 属性グループの数をインクリメント
					attrgrpCnt++;
					// グルーピングする属性の配列に空の配列を追加
					groupingDataArr.push([]);

					// 属性グループ名を取得
					attrgroupName = data[idx].name;

					// 属性グループのデフォルト折り畳みフラグを格納
					attrgroupClosed[attrgroupName] = data[idx].closed;

					// 属性グループのTipsを格納
					attrgroupTips[attrgroupName] = data[idx].tips;
				}
				else if (data[idx].attrId=="_pub" || data[idx].attrId=="trackdataid") {	// 「公開」「災害時」属性の場合は、強制的にグルーピングする
					existingAttrgrpFlg = true;

					if (groupingDataArr.length === 0) {
						// 属性グループの数をインクリメント
						attrgrpCnt++;
						// グルーピングする属性の配列に空の配列を追加
						groupingDataArr.push([]);
					}

						// 属性グループ名を"_nogroup_last"で固定
						attrgroupName = "_nogroup_last";
						groupingData.push(data[idx]);
						groupingData[groupingData.indexOf(data[idx])].attrgroup=attrgroupName;
						groupingDataArr[attrgrpCnt-1].push(data[idx]);
				}
			}

			// グルーピングしない属性とグルーピングする属性を結合する
			var joingroupingData = [];
			for (var idx in nogroupingData)
				joingroupingData.push(nogroupingData[idx]);
			for (var idx in groupingDataArr)
				for (var idy in groupingDataArr[idx])
					joingroupingData.push(groupingDataArr[idx][idy])

			var groupingFeature = Ext.create('Ext.grid.feature.Grouping', {
			    enableNoGroups: false,
			    enableGroupingMenu: false,
				hideGroupedHeader: true,
				groupHeaderTpl: Ext.create('Ext.XTemplate',
					'{name:this.formatName}',
				    {
				        formatName: function(name) {
				            if (!name || name=="_nogroup_last")
								return '<div class="attrnogrp">'+Ext.String.trim(name)+'</div>';
				            else
								return '<div class="attrgrp">'+Ext.String.trim(name)+'<br><span style="color:darkgray; font-size: 10px">'+attrgroupTips[name]+'</span></div>';
				        }
				    }
				)
			});

			// 属性グループが存在する場合は、グルーピングフィーチャを追加
			var features = [];
			if (existingAttrgrpFlg)
				features.push(groupingFeature)

			// セッションからグリッドの「属性」列の仕切り幅を取得する
			var gridNameColumnWidth = Number(sessionStorage.getItem('gridNameColumnWidth'));
			// セッションに保存されていない場合は、初期値を代入する
			if (gridNameColumnWidth == 0) gridNameColumnWidth = 80;

			Ext.define('ContentsAttrModel', {
				extend: 'Ext.data.Model',
				fields: [{
					name: 'attrId',
					type: 'text'
				}, {
					name: 'name',
					type: 'text'
				}, {
					name: 'value',
					type:'text'
				}, {
					name: 'attrgroup',
					type:'text'
				}
				]
			});
			var store = Ext.create("Ext.data.Store", {
				model: 'ContentsAttrModel',
				groupField: 'attrgroup',
				data: joingroupingData,
				sortOnLoad: false,	// 自動ソートを無効化
				groupers: [{
					property: 'attrgroup',
					sorterFn: function() {
						// カスタムソートロジックをここに追加
						return 0;	// dataの順番のまま表示
					}
				}]
			});
			grid = Ext.create("Ext.grid.Panel", {
				store: store,
				width: '100%',
				height: '100%',
				cls: "attrgridpanel",
				columns: [{
					text: lang.__('Attribute ID'),
					dataIndex: 'attrId',
					flex: 1,
					sortable: false,
					hidden: true
				}, {
					text: lang.__('Attribute'),
					dataIndex: 'name',
					width: gridNameColumnWidth,
					sortable: false,
					renderer: function(value, metaData, record, rowIdx, colIdx, store) {
						metaData.tdAttr = 'data-qtip="' + value.replace(/ /g, "&nbsp;") + '"';
						return value;
					}
				}, {
					text: lang.__('Value'),
					dataIndex: 'value',
					flex: 1,
					sortable: false,
					renderer: function(value, metaData, record, rowIdx, colIdx, store) {
						metaData.tdAttr = 'data-qtip="' + value.replace(/ /g, "&nbsp;") + '"';
						return value;
					}
				}],
			    features: features,
				viewConfig: {
					getRowClass: function(record, rowIndex, rowParams, store) {
						var classes = [];
						var attrId = record.data.attrId;
						var attrInfo = !!layerInfo ? layerInfo.getAttrInfo(attrId) : null;
						if(attrInfo!=null && attrInfo.disabled==true) {
							return "disabled";
						}
						if(attrInfo!=null && attrInfo.highlight==true) {
							return "highlight";
						}
						return null;
					}
				},
				listeners: {
					// グリッドの列の仕切り幅の変化を検知するイベント
					columnresize : function(ct, column, width, eOpts) {
						// 「属性」列の仕切り幅をセッションに保存する
						if (column.dataIndex === 'name') sessionStorage.setItem('gridNameColumnWidth', width);
					},
					// 属性グループのデフォルト折り畳み
					// 参考：https://stackoverflow.com/questions/14275576/extjs-4-grid-grouping-expand-collpase-only-certain-groups
					afterrender : function(grid, eOpts){
						var grpfeature = grid.getView().features[0];
						for (var attrgrp in attrgroupClosed) {
							if (attrgroupClosed[attrgrp])
								grpfeature.collapse(attrgrp, true);
							else
								grpfeature.expand(attrgrp, true);
						}
					}
				}
			});
		}
		return grid;
	}
});
