/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
if(typeof SaigaiTask.Page=="undefined") {
	SaigaiTask.Page = {};
}

//グローバル設定
SaigaiTask.Map.view.Popup.searchButton = false;

/** レイアウト初期化 */
SaigaiTask.Map.initLayout = function(map) {
	$('.accordion_head').bind("click", function() {
		setTimeout(function() {
			//alert("resize");
			map.resize();
		}, 1000);
	});
	$("body").bind("onvisible", function(){map.resize();});
	$("body").bind("onopen", function(){map.resize();});
	$("body").bind("onclose", function(){map.resize();});
	$("body").bind("onresize", function(){
		// リサイズ直後だとうまくいかないので遅延させる
		setTimeout(function() {
			map.resize();
		}, 100);
	});
	$("#content .ui-layout-center").css("overflow", "hidden");

	/**
	 * Override.
	 */
	SaigaiTask.Map.view.MainPanel.prototype.getExpandSize = function(target) {
		target = $("#content .ui-layout-center").get(0);
		var padding = 0;
		var width = $(target).width()-padding;
		var height = $(target).height()-padding;
		var size = {width: width, height: height};
		return size;
	};
};

SaigaiTask.Map.showWindow = function(map) {
	content.attrs = []
	if(SaigaiTask.PageURL.params.insertFeature){
		if(SaigaiTask.PageURL.params.drawGeometryfid > 0){
			var fid = SaigaiTask.PageURL.params.drawGeometryfid;
			var layerId = SaigaiTask.PageURL.params.layerId;
			var layerInfo = map.ecommaps[0].layerInfoStore[layerId];
			SaigaiTask.Map.showContentsFormWindow(map, layerInfo, fid);
		}else{
			addLine();
		}
	}
}

/** フッターのページボタンの初期化 */
SaigaiTask.Map.initPageButton = function(map) {
	/** 「データの追加」ボタンハンドラの上書き */
	window.addLine = function() {
		// 時間指定中なら登録禁止とする
		if(!!SaigaiTask.PageURL.getTime()) {
			alert(lang.__("Can't register during time set."));
			return;
		}

		// 編集可能な登録情報レイヤ情報を取得する
		var ecommap = map.ecommaps[0];
		var layerInfos = ecommap.getLayerInfosByTypes([SaigaiTask.Map.Layer.Type.LOCAL]);
		// 地物登録フォームのプリセットデータの取得
		if(SaigaiTask.PageURL.params.insertFeatureData!=undefined){
			var count = 0;
			for(var idx in layerInfos[0].attrInfos){
				var attrId = layerInfos[0].attrInfos[idx].attrId;
				var data = SaigaiTask.PageURL.params.insertFeatureData[attrId];
				if(data != undefined){
					content.attrs[count] = {attrId: attrId, attrValue: data};
					count++;
				}
			}
		}
		var addableLayerInfos = [];
		for(var idx in layerInfos) {
			var layerInfo = layerInfos[idx];
			if(layerInfo.addable==true) addableLayerInfos.push(layerInfo);
		}
		// ない場合
		if(addableLayerInfos.length==0) {
			alert(lang.__("There is no registration info to which data add"));
		}
		// 1つの場合は登録情報登録ウィンドウを表示
		else if(addableLayerInfos.length==1) {
			var layerInfo = addableLayerInfos[0];
			SaigaiTask.Map.showContentsFormWindow(map, layerInfo, /*fid*/null);
		}
		// 複数ある場合は新規登録メニューを表示する
		else {
			var contextmenu = map.components.contextmenu;
			contextmenu.lonlat = null;
			var position = SaigaiTask.Page.getMousePosition();
			contextmenu.showMenu(position.x, position.y, {
				addContentsMenu: true,
				addContentsMenuLayerInfos: addableLayerInfos
			});
		}
	};
	/** 「変更登録」ボタンハンドラの上書き */
	window.saveData = function() {
		// do nothing.
	};
	/** 「印刷」ボタンハンドラの上書き */
	var initPrintContent = true;
	window.pdfDialog = function() {
		var pdfControl = map.controls.pdfControl;
		// 印刷設定の初期化
		if(initPrintContent) {
			var form = pdfControl.printWindow.formPanel.form;
			form.setValues({
				maptitle: SaigaiTask.Page.saigaiName,
				description: SaigaiTask.Page.menuprocessInfo.name + "\n" + SaigaiTask.Page.menutaskInfo.name + "\n" + SaigaiTask.Page.menuInfo.name
			});
			initPrintContent = false;
		}
		pdfControl.show();
	}
	/** 「検索」ボタンハンドラの上書き */
	window.filterDialog = function() {
		var filtering = new SaigaiTask.Filtering();
		// 検索時のイベントハンドラ
		filtering.events.on("filter", function(event, data) {
			filtering.dialog.mask(lang.__("Searching..."));

			// 検索条件をGETパラメータに保存
			if(typeof data=="object" && data!=null) {
				var conditionValue = null;
				if(typeof data.conditionValue!="undefined") {
					conditionValue = data.conditionValue;
				}
				SaigaiTask.PageURL.params.conditionValue = JSON.stringify(conditionValue);
			}

			// 登録情報レイヤをリロード
			for(var idx in map.ecommaps) {
				var ecommap = map.ecommaps[idx];
				for(var contentslayerIdx in ecommap.contentsLayers) {
					var layer = ecommap.contentsLayers[contentslayerIdx].getLayer();
					if(typeof layer.refreshParams=="function") {
						layer.refreshParams({
							nocache: true
						});
					}
				}
			}

			// 空間検索範囲の条件を更新
			// 空間検索の場合は、設定用の条件ではなく、実際に使用するレイヤIDを指定する
			map.ecommaps[0].updateSpatialLayerCondition(data.conditionValueActual);

			// マスクは1秒後に外す
			setTimeout(function(){
				filtering.dialog.unmask();
			}, 1000);
			console.log(data);
			console.log("===============");
		});
		var conditionValue = SaigaiTask.PageURL.params.conditionValue;
		if(typeof conditionValue=="string") conditionValue = JSON.parse(conditionValue);
		// ダイアログを表示
		filtering.show({
			taskId: SaigaiTask.Page.menutaskInfo.id,
			conditionValue: conditionValue,
			modal: false,
			loadButton: false,
			searchButton: true
		});
		console.log("filtering");
		console.log( filtering );

		// オーバーレイを非表示にする
		filtering.dialog.prev(".ui-widget-overlay").hide();
	}
	$("#filter-button").click(function() {
		filterDialog();
	});
	/** 「地図追加」ボタンハンドラの上書き */
	window.addMapDialog = function() {
		outermap_select();
	};

	/** ツールボックス「検索キーワード欄」 */
	var searchtextInput = $(".toolbox_box input[name=searchtext");
	searchtextInput.keypress(function(e) {
		if (e.keyCode == 13) {
			window.openSearchDialog();
		}
	});
	/** ツールボックス「検索」ボタンハンドラの上書き */
	window.openSearchDialog = function() {
		var searchtext = searchtextInput.val();
		map.move({address: searchtext});
	};

};

SaigaiTask.Map.showContentsFormWindow = function(map, layerInfo, fid) {
	var lonlat = map.map.getView().getCenter(); // 地図の投影法で取得
	var feature = null;
	var drawGeometryOnly = !!SaigaiTask.PageURL.params.drawGeometry;

	try{
		if(SaigaiTask.PageURL.params.drawGeometrywkt != ""){
			var wkt = SaigaiTask.PageURL.params.drawGeometrywkt;
			var wktFormat = new ol.format.WKT();
			feature = wktFormat.readFeature(wkt);
			var centroid = ol.extent.getCenter(feature.getGeometry().getExtent());
			center = [centroid[0], centroid[1]];
			// センターに設定
			map.setCenter(center);
		}
	}catch(e) {
		alert(lang.__("Unable to get position info."));
		console.error(lang.__("Failed to get position info :")+layerId+"."+fid);
		console.error(e);
		return;
	}
	new SaigaiTask.Map.view.ContentsFormWindow({
		stmap: map,
		layerInfo: layerInfo,
		fid: fid,
		feature: feature,
		lonlat: lonlat,
		content: content,
		drawGeometryOnly: drawGeometryOnly
	});
}

/**
 * PageURLを地図ページ用に拡張します.
 */
SaigaiTask.Map.initPageURL = function() {
	/**
	 * URLのcenterパラメータを設定します.
	 * @param {[lon, lat]} center(WGS84)
	 */
	SaigaiTask.PageURL.setCenter = function(center) {
		SaigaiTask.PageURL.override({"center": center[0]+","+center[1]});
	};
	/**
	 * URLのcenterパラメータを取得します.
	 * @return {[lon, lat]} WGS84の経緯度
	 */
	SaigaiTask.PageURL.getCenter = function() {
		var text = SaigaiTask.PageURL.params["center"];
		return SaigaiTask.PageURL._getCenter(text);
	};

	SaigaiTask.PageURL.getInitCenter = function() {
		var text = SaigaiTask.PageURL.initParams["center"];
		return SaigaiTask.PageURL._getCenter(text);
	};
	SaigaiTask.PageURL._getCenter = function(text) {
		if(typeof text=="string") {
			var elems = text.split(",");
			if(elems.length==2) {
				var lon = elems[0];
				var lat = elems[1];
				if(isFinite(lon) && isFinite(lat)) {
					return [Number(lon), Number(lat)];
				}
			}
		}
		return null;
	};

	SaigaiTask.PageURL.setZoom = function(zoom) {
		SaigaiTask.PageURL.override({"zoom": zoom});
	};
	SaigaiTask.PageURL.getZoom = function(zoom) {
		return SaigaiTask.PageURL.params["zoom"];
	};
	SaigaiTask.PageURL.getInitZoom = function(zoom) {
		return SaigaiTask.PageURL.initParams["zoom"];
	};

	SaigaiTask.PageURL.setHidden = function(hidden) {
		SaigaiTask.PageURL.override({"hidden": hidden});
	};

	SaigaiTask.PageURL.setPrevScale = function(prevScale) {
		SaigaiTask.PageURL.override({"prevScale": prevScale});
	};
	SaigaiTask.PageURL.getPrevScale = function() {
		return SaigaiTask.PageURL.params["prevScale"];
	};

	// オーバーライド
	SaigaiTask.PageURL._getUrl = SaigaiTask.PageURL.getUrl;
	SaigaiTask.PageURL.getUrl = function() {
		var stmap = window.map;

		// ポップアップの再現パラメータ
		if(!!stmap) {
			var popupManager = stmap.popupManager;
			var popupParams = [];
			if(!!popupManager) {
				for(var idx in popupManager.popups) {
					var popup = popupManager.popups[idx];
					if(!!popup.popupParam) {
						popupParams.push(popup.popupParam);
					}
				}
			}
			SaigaiTask.PageURL.override({"popup": popupParams.join(",")});
		}

		return this._getUrl.apply(this, arguments);
	}

};
SaigaiTask.Map.initPageURL();

SaigaiTask.Map.initCheckNewMetadata = function(intval, excludeMetadataIds){
	var j;
	var checknewmetadata = function(){
		// <%-- クリアリングハウスから取得 --%>
		jQuery.ajax(SaigaiTask.contextPath+'/page/newmetadata?'+(new Date()).getTime(),{
			async: true,
			dataType: "json",
			success: function(data, textStatus, jqXHR) {
				// レコードのフィルタ
				var records = [];
				if(parseInt(data.numMatch) > 0){
					for(var i = 0;i < data.record.length;i++){
						var record = data.record[i];
						// record.status は、メタデータがあ
						var updateStatus = !!!record.status;
						if(updateStatus) record.status = lang.__("New");
						var metadataid = record.fileIdentifier;
						var updateTime = excludeMetadataIds[metadataid];
						if(typeof updateTime!="undefined") {
							// 期限なしの削除（すでに追加済みの場合とか）
							if(updateTime==true) continue;
							// Chrome は "2014-03-19 19:41:55" でもOKだが、他のブラウザでは invalid date となる.
							// 正しくは  "2014-03-19T19:41:55" とする.
							// 削除レコードによるフィルタ、削除されていても更新日時が新しければ通知する
							var recordUpdateTime = new Date(record["updateTime"].replace(" ", "T"));
							if(isNaN(recordUpdateTime.getTime())) {
								// IE8はこの形式では扱えないので修正する(ブラウザ判定はしない)
								var recordUpdateTimeIE = record["updateTime"].replace(/[-]/g, "/");
								// yyyy/mm/ddTHH:mm:ddの形に整形
								recordUpdateTimeIE = recordUpdateTimeIE.substring(0, recordUpdateTimeIE.lastindexOf("."));
								recordUpdateTime = new Date(recordUpdateTimeIE.replace(" ", "T"));
								if(isNaN(recordUpdateTime.getTime())){
									console.error(lang.__("Update date and time of the deleted record is invalid date.")+record["updateTime"]);
								}
							}
							var updateTimeDate = new Date(updateTime.replace(" ", "T"));
							if(isNaN(updateTimeDate)) {
								// IE8はこの形式では扱えないので修正する
								var updateTimeIE = updateTime.replace(/[-]/g, "/");
								updateTimeIE = updateTimeIE.substring(0, updateTimeIE.lastIndexOf("."));
								updateTimeDate = new Date(updateTimeIE.replace(" ", "T"));
								if(isNaN(updateTimeDate)) {
									console.error(lang.__("Update date and time of metadata is invalid date.")+updateTime);
								}
							}
							if(recordUpdateTime <= updateTimeDate) continue;
							else if(updateStatus) data.record[i].status=lang.__("Update<!--2-->");

							// リソースごとに標示／非表示を管理する
							for (j = 0; j < record.wmsurls.length; j++) {
								var ckanresourceid = record.wmsurls[j].ckanresourceid;
								if (ckanresourceid) {
									if (excludeMetadataIds[metadataid + ' ' + ckanresourceid]) {
										record.wmsurls.splice(j, 1);
										j--;
									}
								}
							}
							// 全部のリソースが削除された場合はメタデータを削除
							if (record.wmsurls.length == 0)
								continue;
						}
						records.push(data.record[i]);
					}
				}

				if(0<records.length) {
					// <%-- メタデータ一覧をテーブルにしてダイアログ表示 --%>
					var mdlist = $("#newmetadatalist");
					var html = lang.__("<p>Newly registered/updated metadata found.<br>Select methods to be added and press [Proceed] button.</p>");
					html += "<table id='metadatalisttable' class='tablesorter' style='table-layout: fixed; word-wrap: break-word; overflow-wrap:break-word;'>";
					var thead = null;
					if (!data.wmsMoreThanOne) {
						thead = "<thead><tr>"
							//+"<th><input type='checkbox' class='all-cb'/></th>"
						+lang.__("<th><!--status--></th><th>Title</th><th>Creator</th><th>Registration, updated date and time</th><th width='120px;'>Method</th></tr></thead>");
						// width を調整する
						thead = $(thead);
						var th = $("th", thead);
						th.eq(0).width(30); // status
						// 1:title
						// 2:creator
						th.eq(3).width(80); // regist/update
						th.eq(4).width(120); //addition
						thead = "<thead>"+thead.html()+"</thead>";
					}
					else {
						thead = "<thead><tr>"
						+lang.__("<th><!--status--></th><th>title</th><th>creator</th><th>regist/update</th><th>name</th><th width='290px;'>addition</th></tr></thead>");
						// width を調整する
						thead = $(thead);
						var th = $("th", thead);
						th.eq(0).width(30); // status
						// 1:title
						// 2:creator
						th.eq(3).width(80); // regist/update
						// 4:name
						th.eq(5).width(120); //addition
                        thead = "<thead>"+thead.html()+"</thead>";
					}
					html += thead;
					html += "<tbody>";
					for(var i = 0;i < records.length; i++) {
						var record = records[i];
						for (j = 0; j < record.wmsurls.length; j++) {
							var metadataid = record.fileIdentifier;
							var wmsurl = record.wmsurls[j].url;
							var title = record.title;
							var cntname = (record.contactname!=null?record.contactname:"");
							var updtm = record.updateTime;
							var idx = updtm.indexOf("T");
							if(idx != -1)
								updtm = updtm.substring(0,idx)+" "+updtm.substring(idx+1);
							html += "<tr"+(i%2==1?" class='odd'":"")+">";
							//html += "<td style='text-align: center !important;'><input type='checkbox' value='"+i+"' class='record-cb'></td>"
							html += "<td style='text-align: left !important;'>"+record.status+"</td>";
							html += "<td style='text-align: left !important;'>";
							if (record.private) {
								html +=	"<img width='13' height='13' src='data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAABIAAAASCAYAAABWzo5XAAAABHNCSVQICAgIfAhkiAAAAAlwSFlzAAAOxAAADsQBlSsOGwAAABl0RVh0U29mdHdhcmUAd3d3Lmlua3NjYXBlLm9yZ5vuPBoAAACkSURBVDiN7dE9DkFBFAXgL2IBzwqEDaixC9HJ24Vl2ICVKBRaEgqLoBShewoKI5HJeEEUJE5yc2fOOfdkfniMDiY44hDW7RJ/En2csME41DZwvWdDathjjuyOz7DALuIfIsdZ+hqdoA1ioZIw10NfJbRl6I1ngqqhFwmtiDylQW/hY0H3RxyhhWbYT0vmcnSxxjAWZ64/8krNbsPf90b/oF8MugCr0iUR8Wt4LAAAAABJRU5ErkJggg==' style='margin: 0 2px;' />";
							}
							html += title+"</td>";
							html += "<td style='text-align: left !important;'>"+cntname+"</td>";
							html += "<td style='text-align: left !important;'>"+new Date(updtm+"Z").toLocaleString()+"</td>";
							if (data.wmsMoreThanOne) {
								name = record.wmsurls[j].name;
								html += "<td style='text-align: left !important;'>"+name+"</td>";
							}
							// 追加方法
							{
								html += "<td style='text-align: left !important;'> ";
								var name = "state-"+i+"-"+j;
								var states = [{
									name: name,
									value: "add",
									label: lang.__("Add this map"),
									// メタデータ更新通知から追加可能なものは WMS/XYZ/GEOJSON
									// それ以外の SIP4D-ZIP/SIP4D-IMAGE 等は通知のみとし、「この地図に追加」を選択できないようにする。
									// ※地図追加ボタンから追加する。
									disabled: "ckanresourceformat" in record.wmsurls[j] ?
										//!/^ *(OGC *WMS|WMS|XYZ|XYZTILE|GEOJSON) *$/i.test(record.wmsurls[j].ckanresourceformat) : false
										!/^ *(SIP4D-ZIP-MAP) *$/i.test(record.wmsurls[j].ckanresourceformat) : false
									/* 2021/12/24 全ての地図に追加オプションを非表示に変更
								}, {
									name: name,
									value: "add-all",
									label: lang.__("Add to all map")
									*/
								}, {
									name: name,
									value: "remove",
									label: lang.__("No add"),
									checked: true
								}];
								for(var statesIdx=0; statesIdx<states.length; statesIdx++) {
									// スペースで区切る(290px)
									//if(0<statesIdx) html += "&nbsp;&nbsp;";
									// 改行する(120px)
									if(0<statesIdx) html += "<br/>";
									// 変数の準備
									var state = states[statesIdx];
									var id = state.name+"-"+statesIdx;
									var checked = typeof state.checked=="boolean" ? state.checked : false;
									// HTML要素をjQueryで組み立てる.
									var wrapper = $("<div>"); // HTML文字列を取得するためのDIV
									var radio = $("<input type='radio'>").attr("name", state.name).attr("value", state.value).attr("id", id).attr("checked", checked);
									if(!!state.disabled) radio.prop("disabled", true);
									var label = $("<label>").attr("for", id).html(state.label);
									// wrpperを使ってHTML文字列を取得
									wrapper.append(radio).append(label);
									html += wrapper.html();
								}
								html += "</td>";
							}
							html += "</tr>";
						}
					}
					html += "</tbody>";
					html += "</table>";
					mdlist.html(html);

					// すでに何かのダイアログが表示されていれば、メタデータ更新通知ダイアログは表示しない
					if(SaigaiTask.Page.anyDialogIsOpen()) {
						setTimeout(checknewmetadata,intval);
					}
					else {
						// ダイアログ表示
						mdlist.dialog({
							title: lang.__("Registered / update metadata found."),
							modal: true,
							maxHeight: 500,
							minWidth: 700,
							buttons: [
								{
									text: lang.__("Proceed"),
									click: function(event){
										var params = [];
										var index = [];
										var hasAdd = false;
										var resources = [];
										for(var i = 0;i < records.length; i++) {
											var record = records[i];
											var title = record.title;
											var metadataid = record.fileIdentifier;
											var updtm = record.updateTime;
											for (j = 0; j < (!record.wmsurls ? 1 : record.wmsurls.length); j++) {
												// 現在すべて SIP4D-ZIP-MAP
												var sip4dZipMap = true;
												var name = "state-"+i+"-"+j;
												var state = $("#metadatalisttable [name='"+name+"']:checked").val();
												var opacity = record.opacity;
												if(state.indexOf("add")==0) {
													if (sip4dZipMap) {
														// SIP4D-ZIP の登録対象（）
														resources.push(record.wmsurls[j]);
														// 地図に追加しないで一覧から除外
														state = "add-map";
														// 除外メタデータIDに指定する
														excludeMetadataIds[metadataid] = updtm.replace("T", " ");
													}
													hasAdd = true;
												}
												else if(state.indexOf("remove")==0) {
													if (sip4dZipMap) {
														// 全部の地図から除外
														state = "remove-map";
													}
													// 除外メタデータIDに指定する
													excludeMetadataIds[metadataid] = updtm.replace("T", " ");
												}

												var ckanresourceid = record.wmsurls ? record.wmsurls[j].ckanresourceid : null;
												params.push({
													/** メニューID */
													menuinfoid: SaigaiTask.Page.menuInfo.id,
													/** メタデータID */
													metadataid: metadataid,
													/** データに付けられた名前 */
													name: title,
													/** フィルタID(外部地図のフィルタは未実装なので使用しない) */
													//filterid: null,
													/** メタデータ更新日時 */
													updateTime: updtm,
													/** 初期表示フラグ */
													visible: true,
													/** 凡例折りたたみ */
													closed: false,
													/** 追加状態 */
													state: state,
													/** 透明度 */
													layeropacity: opacity,
													/** 表示順 */
													// サーバ側で自動付与
													//disporder: 0
													/** CKANリソースID */
													ckanresourceid: ckanresourceid
												});
												index.push({ i: i, j: j });
											}
										}

										// SIP4D 登録処理
										var dialog = mdlist.parent(".ui-dialog"); // dialog全体の要素
										dialog.mask(lang.__("Now saving.."));
										sip4dZip(resources, function(msg) {
											dialog.unmask();
											setTimeout(function() {
												alert(msg);
												mdlist.dialog("close");
											}, 500);
										});

										// WMS 認証チェック
										SaigaiTask.Map.wmsAuthCheck(records, index, params, 0, function() {

											// サーバのセッションに保存
											var dialog = mdlist.parent(".ui-dialog"); // dialog全体の要素
											if (!sip4dZipMap)
												dialog.mask(lang.__("Now saving.."));

											jQuery.ajax(SaigaiTask.contextPath+"/page/map/sessionMetadata", {
												async: false,
												type: "POST",
												//dataType: "json",
												data: {
													records: JSON.stringify(params)
												},
												success: function(data, textStatus, jqXHR) {
													if (sip4dZipMap)
														return;
													// 追加処理の場合はページ再読み込み
													if(hasAdd) {
														dialog.unmask();
														dialog.mask(lang.__("Now reloading.."));
														SaigaiTask.PageURL.move();
													}
													else {
														// 閉じる
														dialog.unmask();
														mdlist.dialog("close");
													}
												},
												error: function(jqXHR, status, errorThrown) {
													alert(lang.__("An error occurred. ({0})", status) + "\n"+errorThrown);
													if (sip4dZipMap)
														return;
													// 閉じる
													dialog.unmask();
													mdlist.dialog("close");
												},
												complete: function(jqXHR, status) {
												}
											});
										});
									}
								}/*, 閉じるボタンがあると誤操作になるので非表示に変更
								{
									text: lang.__("Close"),
									click: function(event){
										mdlist.dialog("close");
									}
								}*/
							],
								beforeClose : function(event){
									setTimeout(checknewmetadata,intval);
								return true;
							}
						});

						// テーブル初期化
						$("#metadatalisttable").tablesorter({
							widgets: ['zebra'],
							headers: {
								4: {sorter: false}
							},
							sortList: [
								[0, 0] // ステータスを「新規」「更新」の順で並び替え
							]
						});
					}
				}else{
					// <%-- メタデータが検索されなかった場合は次のタイマを起動 --%>
					setTimeout(checknewmetadata,intval);
				}
			},
			error: function(jqXHR, status, errorThrown) {
				// <%-- エラーの場合も次のタイマ起動--%>
				setTimeout(checknewmetadata,intval);
			}
		});
	};
	// <%-- 初回のタイマ起動 --%>
	if(0<intval) {
		setTimeout(checknewmetadata,intval);
	}
	SaigaiTask.Page.Map.checknewmetadata = checknewmetadata;
	SaigaiTask.Page.Map.excludeMetadataIds = excludeMetadataIds;

	// SIP4D-ZIP-MAP の登録処理
	var sip4dZip = function(resources, callback) {
		if (resources.length == 0) {
			callback(lang.__("Saved"));
			return;
		}
		var resource = resources[0];

		// FTP の場合
		if (resource.url.startsWith('ftp')) {
			// 設定ファイルよりユーザ・パスワードを取得
			$.ajax({
				type: "POST",
				url: SaigaiTask.contextPath + '/admin/geojsonimportInfo/getFtpUserPassword',
				headers: {"X-CSRF-Token":'${cookie.JSESSIONID.value}'},
				dataType: "json",
				data: {
					"url": resource.url
				},
				success: function(data) {
					if (data.user && data.password)
						startImport(resources, callback, data.user, data.password);
					else {
						callback(lang.__('No FTP user or password.'));
					}
				},
				error: function(jqXHR, status, errorThrown) {
					callback(lang.__("An error occurred. ({0})", status) + "\n"+errorThrown);
				}
			});
		}
		else
			startImport(resources, callback, null, null);
	};

	// SIP4D-ZIP の初回取得とバックグラウンド処理の登録
	var startImport = function(resources, callback, ftpuser, ftppassword) {
		var resource = resources.shift();
		jQuery.ajax(SaigaiTask.contextPath+"/admin/geojsonimportInfo/startImport", {
			headers: {"X-CSRF-Token":'${cookie.JSESSIONID.value}'},
			type: "post",
			dataType: "json",
			data: {
				resourceid: resource.ckanresourceid,
				ftpuser: ftpuser,
				ftppassword: ftppassword,
				menuinfoid: SaigaiTask.Page ? SaigaiTask.Page.menuInfo.id : null,
				format: resource.ckanresourceformat
			},
			success: function(data, textStatus, jqXHR) {
				if (data.success) {
				}
				else {
					callback(data.error);
				}
				sip4dZip(resources, callback);
			},
			error: function(jqXHR, status, errorThrown) {
				callback(lang.__("not saved"));
				sip4dZip(resources, callback);
			}
		});
	};
};

/**
 * WMS認証チェックとAPIキーの入力
 */
SaigaiTask.Map.wmsAuthCheck = function(records, index, params, k, callback) {
	for (; k < index.length; k++) {
		var record = records[index[k].i];
		if (record.wmsurls) {
			var resource = record.wmsurls[index[k].j];
			if (params[k].state.indexOf("add") == 0 &&
				resource.ckanresourceformat && /^ *(OGC *WMS|WMS) *$/.test(resource.ckanresourceformat.toUpperCase())) {
				SaigaiTask.Map.showWmsApiKeyDialog(record, resource, null, function(success, apikey) {
					if (success) {
						params[k].apikey = apikey;
					}
					else {
						params[k].state = 'remove';
					}
					SaigaiTask.Map.wmsAuthCheck(records, index, params, k + 1, callback);
				});
				return;
			}
		}
	}
	callback();
}

/**
 * WMS APIキー入力のダイアログ表示
 */
SaigaiTask.Map.showWmsApiKeyDialog = function(record, resource, apikey, callback) {
	// WMS サーバの認証チェック
	$.ajax({
		type: "POST",
		url: SaigaiTask.contextPath + '/admin/outermapInfo/wmsauthcheck',
		headers: {"X-CSRF-Token":'${cookie.JSESSIONID.value}'},
		dataType: "json",
		data: {
			"wmsCapsUrl": resource.url,
			"apiKey": apikey
		},
		success: function(data) {
			var code = data.code;

			// 認証不要
			if (code == 0) {
				callback(true, '');
			}

			// 認証成功
			else if (code == 200) {
				callback(true, apikey);
			}

			// 認証失敗またはAPIキー未入力
			else if (code == 401 || code == 403) {

				//ダイアログ作成
				if ($('#wmsAuthDialog').length == 0) {
					var dialog = $('#metadataapikeydialog');
					if (dialog.length == 0) {
						var html =
							'<div id ="metadataapikeydialog">'
							+ '<table class="csw_get_records" width="100%" cellspacing="0" cellpadding="0">'
							// CKAN検索画面と共通
							+ SaigaiTask.CkanSearch.generateListItemHtml({
								notes: record.abstract,
								thumbnail_url: record.thumbnail,
								'private': record.private,
								wmsCount: 1,
								id: 0,
								title: record.title,
								resources: [{ format: resource.ckanresourceformat }]
							})
							+ '</table>'
							+ '<table border="0" cellspacing="2" cellpadding="0" style="width:100%;"><tbody>'
							+ '<tr><td colspan="2" style="padding: 6px;">&nbsp;&nbsp;'
							+ (code == 403 ? lang.__("Authentication needed. Input API key.") : lang.__("Invalid API key."))
							+ '</td></tr>'
							+ '<tr><td>&nbsp;&nbsp;' + lang.__("API key") + '</td>'
							+ '<td class="DataTD"><input type="text" id="wmsApiKey" class="FormElement ui-widget-content ui-corner-all" style="width:24em;"><td></tr></div>'
							+ '</tbody></div>';
						dialog = $(html).appendTo($('body'));
						dialog.dialog({
							title: lang.__("Add external map"),
							modal: true,
							autoOpen: false,
							maxHeight: 500,
							minWidth: 500,
							buttons: [
								{
									text: lang.__("authentication"),
									click: function(event){
										apikey = $(wmsApiKey).val();
										if (!apikey) {
											alert(lang.__("There is no value in the required fields!\n Please enter a value."));
											return;
										}
										dialog.dialog('close');
										SaigaiTask.Map.showWmsApiKeyDialog(record, resource, apikey, callback);
									}
								},
								{
									text: lang.__("Cancel"),
									click: function(event){
										dialog.dialog('close');
									}
								}
							]
						});
					}
					dialog.dialog('open');
				}

				//ダイアログの表示
				$('#wmsApiKey').val('');
				$.jgrid.viewModal($('#wmsApiKeyModalDialog'),　{
					modal:　true
				});
				$('#wmsApiKeyModalDialog').focus();
				return;
			}

			// 404 エラー
			else if (code == 404) {
				alert(lang.__("Failed to add. No data."));
				callback(false);
			}

			// その他のエラー
			else {
				alert(lang.__("Failed to add."));
				callback(false);
			}
		},
		error: function(jqXHR, status, errorThrown) {
			alert(lang.__("Failed to add."));
			callback(false);
		}
	});
}

SaigaiTask.Map.sendSessionSLDRule_timerId = null;
SaigaiTask.Map.sendSessionSLDRule = function() {
	// 地図移動で連続リクエストを防ぐために1秒待ってから送信
	var myTimerId = setTimeout(function() {
		var sendable = SaigaiTask.Map.sendSessionSLDRule_timerId==myTimerId;
		//console.log("myTimerId="+myTimerId+" sendable="+sendable+" SaigaiTask.Map.sendSessionSLDRule_timerId="+SaigaiTask.Map.sendSessionSLDRule_timerId);
		if(sendable) {
			SaigaiTask.Map.sendSessionSLDRule_();
		}
	}, 1000);
	SaigaiTask.Map.sendSessionSLDRule_timerId = myTimerId;
};
SaigaiTask.Map.sendSessionSLDRule_ = function() {

	// 凡例の表示状態をサブタスク単位で維持するようにする
	var nondisp = {};
	var expanded = {};

	// SLDルールのパラメータを初期化
	SaigaiTask.PageURL.params.rule = null;

	// SLDルールのチェック状態をパラメータに設定
	// 未チェックの場合は レイヤID だけ指定するものとする
	var ecommap = map.ecommaps[0];
	//var layerInfos = ecommap.getLayerInfosByTypes([SaigaiTask.Map.Layer.Type.LOCAL]);
	var types = SaigaiTask.Map.Layer.Type.getBaseLayerTypes();
	types.push(SaigaiTask.Map.Layer.Type.LOCAL);
	var layerInfos = ecommap.getLayerInfosByTypes(types);
	var clearrule = "";
	for(var idx in layerInfos) {
		var layerInfo = layerInfos[idx];
		// 無効なレイヤは記憶不要
		if("disabled" in layerInfo && layerInfo.disabled) continue;
		var legendrules = layerInfo.legendrules;
		if(legendrules!=null) {
			var layerRule = layerInfo.layerId
			var allON = true;
			var allOFF = true;
			for(var legendrulesIdx in legendrules) {
				var legendrule = legendrules[legendrulesIdx];
				if(legendrule.visibility) {
					 layerRule += ":"+legendrule.ruleId;
					allOFF = false;
				}
				else allON = false;
			}

			// 全ONまたはレイヤ非表示全OFFならパラメータで指定する必要なし
			if(allON || (allOFF&&layerInfo.visibility==false)) {
				clearrule += (clearrule!=""?",":"")+layerInfo.layerId;
			}
			else {
				// パラメータに追加
				if(SaigaiTask.PageURL.params.rule==null) {
					SaigaiTask.PageURL.params.rule = layerRule;
				}
				else {
					SaigaiTask.PageURL.params.rule += ","+layerRule;
				}
			}
		}

		// 凡例の表示状態をサブタスク単位で維持するようにする
		nondisp[layerInfo.layerId] = !layerInfo.visibility;
		expanded[layerInfo.layerId] = layerInfo.expanded;
	}

	// SLDルールのチェック状態をセッションに保存
	if(!!SaigaiTask.Page.Map.sessionSLDRuleXHR) {
		var xhr = SaigaiTask.Page.Map.sessionSLDRuleXHR;
		if(xhr && xhr.readyState != 4){
			xhr.abort();
		}
	}
	SaigaiTask.Page.Map.sessionSLDRuleXHR = jQuery.ajax(SaigaiTask.contextPath+"/page/map/sessionSLDRule", {
		async: true,
		type: "post",
		dataType: "json",
		//headers: {"X-CSRF-Token":SaigaiTask.csrfToken},
		data: {
			rule: SaigaiTask.PageURL.params.rule,
			clearrule: clearrule,
			// 凡例の表示状態をサブタスク単位で維持するようにする
			menutaskinfoid: SaigaiTask.Page.menutaskInfo.id,
			nondispJSON: JSON.stringify(nondisp),
			expandedJSON: JSON.stringify(expanded)
		}
	});
};

/**
 * ズーム変更時の処理
 */
SaigaiTask.Map.onZoomEnd = function() {

	var prevScale = SaigaiTask.PageURL.getPrevScale();
	if (prevScale) {
		var scale = SaigaiTask.Map.getScale();
		if (prevScale == scale) return;
		SaigaiTask.PageURL.setPrevScale(scale);

		// 縮尺変更を凡例に通知
		var legendpanel = map.components.mainpanel.legend;
		legendpanel.tree.fireEvent("onScaleChanged", scale);
	}
};

/**
 * 縮尺取得
 */
SaigaiTask.Map.getScale = function() {
	return this.resolutionToScale(map.map.getView().getResolution());
};
SaigaiTask.Map.resolutionToScale = function(reso) {
	return reso * (ol.proj.Units.METERS_PER_UNIT[map.map.getView().getProjection().getUnits()] * 39.37/*INCHES_PER_METER*/ * 72/*DPI*/);
};

/**
 * 地図ページのJavaScriptを初期化
 */
SaigaiTask.Map.prepareGoogleMaps = function(options) {
	var deferred = $.Deferred();
	var googleType = SaigaiTask.Map.Layer.Type.GOOGLE;
	var backgrounds = options && options.baseLayers || [];
	var required = backgrounds.some(function(layer) { return layer.type == googleType; })
		|| options && options.geocoder === "GOOGLE";
	var available = function() {
		return window.copilotGoogleOverlayReady !== false
			&& !!(window.google && window.google.maps
				&& typeof window.google.maps.Map === "function"
				&& typeof window.google.maps.OverlayView === "function");
	};
	if (!required || available()) return deferred.resolve(true).promise();

	var completed = false;
	var timer;
	var finish = function() {
		if (completed) return;
		completed = true;
		clearTimeout(timer);
		var ready = available();
		if (!ready) {
			var excludedIds = backgrounds.filter(function(layer) { return layer.type == googleType; })
				.map(function(layer) { return layer.layerId; });
			options.baseLayers = backgrounds.filter(function(layer) { return layer.type != googleType; });
			if (options.mapInfo && Array.isArray(options.mapInfo.MapLayerInfo)) {
				options.mapInfo.MapLayerInfo = options.mapInfo.MapLayerInfo.filter(function(layer) {
					return excludedIds.indexOf(layer.layerId) === -1;
				});
			}
			if (options.baseLayers.length > 0 && !options.baseLayers.some(function(layer) { return layer.visibility; })) {
				options.baseLayers[0].visibility = true;
			}
			if (options.geocoder === "GOOGLE") options.geocoder = null;
			options.googleMapsUnavailable = true;
		}
		deferred.resolve(ready);
	};
	if (!options.googleMapsApiUrl || window.copilotGoogleOverlayReady === false) {
		finish();
		return deferred.promise();
	}
	window.copilotGoogleMapsReady = finish;
	var script = document.createElement("script");
	script.async = true;
	var scriptUrl = new URL(options.googleMapsApiUrl);
	scriptUrl.searchParams.set("callback", "copilotGoogleMapsReady");
	script.src = scriptUrl.toString();
	script.onerror = finish;
	timer = setTimeout(finish, 15000);
	document.head.appendChild(script);
	return deferred.promise();
};

SaigaiTask.Page.Map = function(option) {

	var ecommapInfoOption = option.ecommapInfoOption;
	var updateTimeFormat = option.updateTimeFormat;
	var filterlayer = option.filterlayer;

	if(ecommapInfoOption==null) {
		alert(lang.__("Map not set."));
		return;
	}

	// 地図オブジェクトを生成
	var contextPath = SaigaiTask.contextPath;
	var map = window.map = new SaigaiTask.Map("map", {
		contextPath: contextPath,
		api: new SaigaiTask.Map.SaigaiTask2API(contextPath),
		icon: new SaigaiTask.Map.Icon(contextPath+"/js/SaigaiTaskJS6/css"),
		showLegend: true,
		geocoder: option.geocoder,
		coordinateDecimal: option.coordinateDecimal,
		collapsed: option.collapsed
	});

	// eコミマップ情報を初期化
	ecommapInfoOption.stmap = map;
	var ecommapInfo = new SaigaiTask.Map.EcommapInfo(ecommapInfoOption);
	var time = SaigaiTask.PageURL.getTime();
	if(!!time && time!=null) {
		// 登録情報レイヤの時系列対応
		if(!!ecommapInfo.contentsLayerInfo) {
			try {
				var iso8601 = new Date(time).toISOString();
				ecommapInfo.contentsLayerInfo.params.time = iso8601;
			} catch(e) {
				alert(lang.__("Time parameter invalid.")+" "+time);
			}
		}
	}
	//$("body").bind("onvisible", function(){
	map.registEcommapInfo(ecommapInfo);
	map.mapId = ecommapInfo.mapInfo.mapId;
	if (Array.isArray(option.copilotGeoJsonLayers) && 0 < option.copilotGeoJsonLayers.length) {
		var ecommap = map.ecommaps[0];
		var geoJsonFormat = new ol.format.GeoJSON();
		var geoJsonProjection = map.map.getView().getProjection();
		var copilotExtent = ol.extent.createEmpty();
		var addedLegendItems = false;
		option.copilotGeoJsonLayers.forEach(function (layerData) {
			var sourceLayerInfo = ecommap.layerInfoStore[layerData.layerId];
			if (!sourceLayerInfo) {
				console.warn("Copilot GeoJSON layer is not in the map legend:", layerData.layerId);
				return;
			}
			//GeoJson読み込み
			var features = geoJsonFormat.readFeatures(layerData.geojson, {
				dataProjection: "EPSG:4326",
				featureProjection: geoJsonProjection
			});
			console.log("features", features);
			if (features.length == 0) return;
			var source = new ol.source.Vector({ features: features });
			var initialVisibility = option.standalone ? true : sourceLayerInfo.visibility;
			var featureIds = [];
			var copilotAttrNamesByFeatureId = {};
			var copilotPropsByFeatureId = {};
			features.forEach(function (feature) {
				var featureId = Number(feature.get("featureid"));
				if (Number.isSafeInteger(featureId) && featureIds.indexOf(featureId) == -1) {
					featureIds.push(featureId);
					var geometryName = feature.getGeometryName();
					var properties = feature.getProperties();
					copilotAttrNamesByFeatureId[featureId] = Object.keys(properties)
						.filter(function (name) { return name != geometryName; });
					var copilotProps = {};
					Object.keys(properties).forEach(function (name) {
						if (name == geometryName || name == "featureid" || name == "layerId") return;
						copilotProps[name] = properties[name];
					});
					copilotPropsByFeatureId[featureId] = copilotProps;
				}
			});
			if (featureIds.length == 0) {
				console.warn("Copilot GeoJSON has no numeric featureid:", layerData.layerId);
				return;
			}
			sourceLayerInfo.searchable = true;
			map.searchFilter = map.searchFilter || {};
			map.searchFilter[layerData.layerId] = featureIds;
			map.copilotAttrNamesByFeatureId = map.copilotAttrNamesByFeatureId || {};
			map.copilotAttrNamesByFeatureId[layerData.layerId] = copilotAttrNamesByFeatureId;
			map.copilotPropsByFeatureId = map.copilotPropsByFeatureId || {};
			map.copilotPropsByFeatureId[layerData.layerId] = copilotPropsByFeatureId;

			// Reuse the original WMS endpoint and style, but request only the selected features.
			var originalWmsLayer = sourceLayerInfo.getLayer();
			var originalWmsSource = originalWmsLayer && originalWmsLayer.getSource();
			if (!originalWmsSource || typeof originalWmsSource.getParams != "function") {
				console.warn("Original WMS source is unavailable:", layerData.layerId);
				return;
			}
			var wmsUrl = typeof originalWmsSource.getUrl == "function"
				? originalWmsSource.getUrl()
				: originalWmsSource.getUrls()[0];
			var wmsParams = $.extend(true, {}, originalWmsSource.getParams());
			wmsParams.LAYERS = layerData.layerId;
			if (!!time) wmsParams.time = time.toISOString();
			wmsParams.keys = sourceLayerInfo.authkey;
			wmsParams.STYLES = sourceLayerInfo.styleId || "";
			var featureIdColumn = sourceLayerInfo.timeSeriesType == SaigaiTask.Map.Layer.TimeSeriesType.HISTORY
				? "_orgid"
				: "gid";
			wmsParams.CQL_FILTER = featureIdColumn + " IN (" + featureIds.join(",") + ")";
			var styledLayer = new ol.layer.Tile({
				source: new ol.source.TileWMS({
					url: wmsUrl,
					params: wmsParams,
					ratio: 1,
					serverType: "geoserver",
					transition: 0,
					attributions: sourceLayerInfo.getAttribution()
				}),
				visible: initialVisibility
			});
			map.map.addLayer(styledLayer);

			// 元のWMSレイヤの表示を隠す
			sourceLayerInfo.visibility = false;
			if (typeof originalWmsLayer.refreshParams == "function") originalWmsLayer.refreshParams();
			if (map.excludesLayerIdsFromLegendWindow.indexOf(layerData.layerId) == -1) {
				// 元レイヤを凡例から消す
				map.excludesLayerIdsFromLegendWindow.push(layerData.layerId);
			}
			var legendLayerId = "copilot-geojson-" + layerData.layerId;
			//GeoJsonレイヤ用の凡例を作成
			var legendLayerInfo = new SaigaiTask.Map.Layer.LayerInfo({
				layerId: legendLayerId,
				name: sourceLayerInfo.name,
				type: sourceLayerInfo.type,
				visibility: initialVisibility,
				searchable: false,
				children: [],
				attrInfos: [],
				params: {}
			});
			legendLayerInfo.ecommap = ecommap;
			legendLayerInfo.legendLayerId = sourceLayerInfo.layerId;
			legendLayerInfo.styleId = sourceLayerInfo.styleId;
			legendLayerInfo.layer = styledLayer;
			ecommap.layerInfoStore[legendLayerId] = legendLayerInfo;
			if (ecommap.contentsLayerInfo) {
				ecommap.contentsLayerInfo.appendChildLayerInfo(legendLayerInfo);
			} else {
				ecommap.layerInfoTree.push(legendLayerInfo);
			}
			map._on("legendcheckchange", function() {
				styledLayer.setVisible(legendLayerInfo.visibility);
			});
			addedLegendItems = true;

			var layerExtent = source.getExtent();
			if (!ol.extent.isEmpty(layerExtent) && layerExtent.every(Number.isFinite)) {
				ol.extent.extend(copilotExtent, layerExtent);
			} else {
				console.warn("Copilot GeoJSON has no valid extent:", layerData.layerId);
			}
		});
		if (!ol.extent.isEmpty(copilotExtent)) {
			map.map.getView().fit(copilotExtent, { maxZoom: 16 });
		}
		if (addedLegendItems && map.components.mainpanel) {
			//凡例を再描画
			map.components.mainpanel.redrawLegendPanel();
		}
	}
	if (option.standalone) {
		var mainpanel = map.components.mainpanel;
		if (mainpanel) {
			mainpanel.redrawLegendPanel();
			if (!option.collapsed) mainpanel.legend.tree.expand(false);
		}
		$(window).on("resize.copilotMap", function() {
			if (map.resize) map.resize();
			map.map.updateSize();
		});
		if (map.resize) map.resize();
		map.map.updateSize();
		return;
	}
	//});

	// loadendecommap
	{
		// 意思決定支援機能の実行
		if(SaigaiTask.PageURL.initParams.decisionsupport){
			SaigaiTask.Page.decisionSupport.displayDecisionLayer(SaigaiTask.contextPath+"/page/decisionsupport", SaigaiTask.csrfToken);
		}

	}

	// loadmask
	//$('#content').mask("Loading...");
	SaigaiTask.maskWithCloseBtn($('#content'), "Loading...");

	// 各種イベントを設定
	map._on({
		"loadendecommap": function(ecommap) {
		},
		"beforeaddlegend": function(evt) {
		},
		"afterredrawlegendpanel": function(evt) {
		},
		"successcontentssubmit": function(eOpts) {
			// 最終更新日時を更新
			SaigaiTask.Page.Map.reloadUpdateTime();
			var contentsFormPanel = eOpts.contentsFormPanel;
			// クリアリングハウスのメタデータを更新する
			var layerId = contentsFormPanel.layerInfo.layerId;
			map.api.updateMetadata(layerId);
			// フィルターがあるなら再検索する。
			SaigaiTask.Page.filter.search();
		},
		"successcontentsdelete": function(eOpts) {
			// TODO: 削除後に最終更新日カラムの表示を更新する
			// クリアリングハウスのメタデータを更新する
			//var layerId = contentsFormPanel.layerInfo.layerId;
			var layerId = eOpts.layerInfo.layerId;
			map.api.updateMetadata(layerId);
			// フィルターがあるなら再検索する。
			SaigaiTask.Page.filter.search();
		},
		"legenditemexpanded": function() {
			// expandedを保存する
			SaigaiTask.Map.sendSessionSLDRule();
		}
	});
	for(var idx in SaigaiTask.Edit.slimers) {
		var slimer = SaigaiTask.Edit.slimers[idx];
		// 一括変更時のイベントハンドラ
		slimer.dialog.on("slimersuccess", function() {
			// フィルターがあるなら再検索する。
			SaigaiTask.Page.filter.search();
		});
	}
	// ol.Mapのイベントハンドラ
	map.map.once("rendercomplete", function() {
		$('#content').unmask();
	});
	map.map_on({
		"moveend": function() {
			// 地図移動時に中心位置をパラメータに保存する
			var center = map.map.getView().getCenter();
			center = ol.proj.transform(center, map.map.getView().getProjection(), ol.proj.get("EPSG:4326"));
			SaigaiTask.PageURL.setCenter(center);
			// ズーム時にパラメータに保存する
			var zoom = map.map.getView().getZoom();
			SaigaiTask.PageURL.setZoom(zoom);

			// レイヤのズームレベル表示・非表示処理
			SaigaiTask.Map.onZoomEnd();
			var scale = SaigaiTask.Map.getScale();
			SaigaiTask.PageURL.setPrevScale(scale);
		},
		"rendercomplete": function() {
			// レイヤ表示/非表示でパラメータを更新
			var hidden = "none"; // ダミーのレイヤID
			var hiddenLayerIds = map.ecommaps[0].getHiddenLayerIds();
			if(0<hiddenLayerIds.length) hidden = hiddenLayerIds.join(",");
			SaigaiTask.PageURL.setHidden(hidden);

			// SLDRuleとnodispを保存する
			SaigaiTask.Map.sendSessionSLDRule();
		}
	});
	var secure = location.protocol=="https:";
	// iOSが beforeunload イベントをサポートしていない
	//$(window).on("beforeunload", function() {
	//	//ページ遷移前に Cookie に最後の表示位置を記録する
	// 地図を移動するたびに、Cookieに最後の表示位置を記録する
	map.map_on({
		"moveend": function() {
			// Home位置なら記憶している位置情報をリセットする
			var location = {
				center: null,
				zoom: 0
			}
			// Home位置でなければ位置情報をセットする
			if(!map.isHome()) {
				// 地図移動時に中心位置をCookieに保存する
				var center = map.getCenter();
				location.center = center[0]+","+center[1];
				// ズーム時にCookie に保存する
				location.zoom = map.map.getView().getZoom();
			}
			// HTTPSの場合に location_secure と location の両方が送られてしまうのでHTTP用のCookieを削除
			// HTTP の場合に Secure属性の location_secure は使えなく、locationだけ送信される
			//Ext.util.Cookies.set("location", null);
			Ext.util.Cookies.clear("location");
			// HTTPS の場合は location_secure に保存し、HTTPの場合は location に保存する
			// httponly属性はJavaScriptからアクセスできなくなる（サーバのみで利用するCookie）なので httponly は付与できない
			var expires = null;
			var path = SaigaiTask.contextPath;
			var domain = null;
	        if(secure) Ext.util.Cookies.set("location_secure", JSON.stringify(location), expires, path, domain, secure);
			else Ext.util.Cookies.set("location", JSON.stringify(location));
		}
	});

	// レイアウト初期化
	SaigaiTask.Map.initLayout(map);
	SaigaiTask.Map.initPageButton(map);
	SaigaiTask.Map.showWindow(map);

	// フィルタ対象レイヤがあれば
	var filterLayerInfo = ecommapInfo.layerInfoStore[filterlayer];
	if(typeof filterLayerInfo!="undefined" && filterLayerInfo!=null) {
		// グレー表示チェックボックスのイベント定義
		var graycb = $("#filter-gray-ck");
		graycb.change(function() {
			var checked = graycb.is(":checked");
			filterLayerInfo.setGrayout(checked ? filterLayerInfo.grayout : 0);
			SaigaiTask.PageURL.override({filtergray: new String(checked)}); // Boolean to String (for false)
		});
		var filtergray = SaigaiTask.PageURL.params.filtergray;
		SaigaiTask.PageURL.override({filtergray: new String(filtergray)}); // Boolean to String (for false)
		graycb.attr("checked", filtergray);
		graycb.change();
		// 空間検索範囲レイヤの表示チェックボックスを追加する
		if(filterLayerInfo.hasSpatialLayer()) {
			var filterspatial = SaigaiTask.PageURL.params.filterspatial;
			SaigaiTask.PageURL.override({filterspatial: new String(filterspatial)}); // Boolean to String (for false)
			var cb = $('<input type="checkbox" id="filter-spatial-ck" '+(filterspatial?'checked':'')+'/>');
			var label = $(lang.__('<label for="filter-spatial-ck">Display search range</label>'));
			graycb.parent().append(cb).append(label);
			cb.change(function() {
				var checked = cb.is(":checked");
				filterLayerInfo.spatialLayer.setVisible(checked);
				SaigaiTask.PageURL.override({filterspatial: new String(checked)});
			});
			if(filterspatial) {
				// 地図表示前にSingleTileのレイヤを表示するとエラーになるため、
				// 遅延させて表示する.(ほかに良い方法ある？)
				setTimeout(function() {
					filterLayerInfo.spatialLayer.setVisible(true);
				}, 500);
			}

			// フィルター解除の場合
			if(SaigaiTask.Page.Filter.nofilter) {
				$("#filter-spatial-ck,label[for=filter-spatial-ck]").hide();
			}
		}
	}

	// 時間パラメータ変更時のイベントハンドラを初期化
	SaigaiTask.Page.timeslider.onchangetime = function() {
		// フィルターがあるなら再検索する。
		SaigaiTask.Page.filter.search();

		// 再描画すると、TIMEパラメータが自動更新されるため、
		// 登録情報レイヤなど、すべてのWMSレイヤを再描画する
		//map.redrawContentsLayer(0);
		var layers=map.map.getLayers().getArray();
		for(var idx in layers) {
			var layer = layers[idx];
			map.redrawLayer(layer);
		}
		// ２画面表示中の場合は再描画
		if(typeof submap!="undefined") {
			//submap.redrawContentsLayer(0);
			var layers=submap.map.getLayers().getArray();
			for(var idx in layers) {
				var layer = layers[idx];
				submap.redrawLayer(layer);
			}
		}
		// 最終更新日時を更新
		SaigaiTask.Page.Map.reloadUpdateTime();
	};

	// 計測機能の実装
	var measure = new SaigaiTask.Map.view.Measure(map);
	$("#measure-button").on('click' ,function(){
		measure.showMenu();
	});
};

/**
 * 最終更新日時を更新
 */
SaigaiTask.Page.Map.reloadUpdateTime = function() {
	// 最終更新日時属性IDを持つレイヤ情報を検索
	var layerInfo = null;
	var ecommap = map.ecommaps[0];
	var layerInfos = ecommap.getLayerInfosByTypes([SaigaiTask.Map.Layer.Type.LOCAL]);
	for(var idx in layerInfos) {
		var layerInfo = layerInfos[idx];
		// 登録/更新が可能なレイヤはメニューに１つしか存在しないという前提.
		if(layerInfo.addable || layerInfo.editable) {
			// 時系列レイヤの場合は time_from から最終更新日時を取得
			if(layerInfo.timeSeriesType==SaigaiTask.Map.Layer.TimeSeriesType.HISTORY
				// 非時系列レイヤの場合は、attrname 更新日時項目名 から最終更新日を取得する
				|| layerInfo.updatecolumn!=null) {
				var json = map.api.getLayerLastUpdateTime(layerInfo);
				var updateTime = json.updateTime;
				SaigaiTask.setUpdateTime(updateTime);
				break;
			}
		}
	}
};

/**
 * 端末位置アラートダイアログ
 */
SaigaiTask.Map.locationalert = function(data, config) {
	var dialog = $('#locationalertdialog');
	// ダイアログを新規作成
	if (dialog.length == 0) {
		dialog = $(' <div id="locationalertdialog" style="display: none;"></div>');
		dialog.appendTo('body');
		dialog.dialog({
			title: data.title,
			modal: true,
			width: 'auto',
			buttons: [{
				text: "OK",
				click: function(evt) {
					dialog.dialog("close");
				}
			}]
		});
	}
	// 前回のダイアログが表示されている場合は何もしない
	else if (dialog.dialog('isOpen'))
		return;

	// スタイルの設定
	dialog.css({
		'background-color': (
			data.alertLevel == 'RED' ? config.DEVICELOCATION_DIALOG_RED :
				data.alertLevel == 'YELLOW' ? config.DEVICELOCATION_DIALOG_YELLOW :
					data.alertLevel == 'INFO' ? color = config.DEVICELOCATION_DIALOG_BLUE : ''
		),
		'font-size': (
			data.size == '大' ? config.DEVICELOCATION_FONTSIZE_L :
				data.size == '中' ? config.DEVICELOCATION_FONTSIZE_M :
					data.size == '小' ? config.DEVICELOCATION_FONTSIZE_S : ''
		) + 'px'
	});

	// ダイアログを表示する
	dialog.html('<div style="padding:3rem;">' + data.message + '</div>');
	dialog.dialog('open');

	// 音を鳴らす
	if (data.bell == 'あり' && SaigaiTask.Map.locationalertSound) {
		SaigaiTask.Map.locationalertSound.play();
	}
};
