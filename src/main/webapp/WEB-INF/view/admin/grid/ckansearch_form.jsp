<%/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
%>
<%@page pageEncoding="UTF-8"%>
<%@include file="../../common/jsp_lang.jsp" %>
<%-- 地図画面からも利用します. --%>

ClearingHouseLayerNameElm 	= '';
ClearingHouseLayerIdElm 	= '';
ClearingHouseWmsCapsUrlElm 	= '';
ClearingHouseWmsUrlElm 		= '';
ClearingHouseWmsLegendUrlElm = '';
ClearingHouseWmsFeatureUrlElm= '';
ClearingHouseMapTypeElm		= '';
ClearingHouseAttributionElm	= '';
ClearingHouseLayerOpacElm	= '';
ClearingHouseWmsFormatElm	= '';
ClearingHouseLayerDescElm	= '';
ClearingHouseLegendHeightElm= '';
ClearingHouseSelectedLayerIdsElm= '';
ClearingHouseSelectedLayerNamesElm= '';
ClearingHouseCkanresourceidElm= '';
ClearingHouseApikeyElm		= '';
ClearingHouseMenuInfoIdElm	= '';

CkanGeneralError	= "<%=lang.__("An error occurred.")%>";
CkanItemPerPage = 15;

// ボタンデフォルト
Ckan_insertMap = true;
Ckan_addMapPage = false;
Ckan_addAllMapPage = false;
Ckan_layerId = '';
Ckan_training = false;
var searchStart = [];
var searchNext;
var start = 1;
var next;
var restrictDownloadable;
var restrictSpatial;

var geojsonUserPasswd = null;

// 管理画面の設定
// GeoTIFFタブ（地図画面からのみ利用。管理画面はfalse）
Ckan_geotiff_tab = false;
// クリアリングハウスタブ(地図画面でGeoTIFFタブだけ表示したい場合はfalseにする)
Ckan_ckan_tab = true;
// SOBOタブ
Ckan_sobo_tab = true;


// 詳細表示
function showMapDetail(data, ckandataseturl, geojsonresources) {
	//検索条件をサーバへ送信して検索結果を取得し、表示する。
/*
	$.ajax({
		type: "POST",
		url: SaigaiTask.contextPath + '/admin/clearinghouse/getMapDetail',
		headers: {"X-CSRF-Token":'${cookie.JSESSIONID.value}'},
		data: {"metaDataId": metaDataId, "training": !!SaigaiTask.Page && !!SaigaiTask.Page.training},
		//dataType: "text",
		success: function(data) {
*/
	var html = "";
	var abstract = "";
	abstract = marked(data.notes || '');

	// 地図名称
	// html += "<a id='linkReturn' href='#' style='float:right;'><%=lang.__("Return to list")%></a><br/>";
	// html += "<%=lang.__("Map info")%> <br/>";
	html += "<table class='wmsCapsFormTable' width='100%' cellspacing=1 cellpadding=1>";
	html += "<tr width='120px'>";
	html += "<th><%=lang.__("Map name")%></th>";
	html += "<td>" + data.title + "</td>";
	html += "</tr>";

	// 地図の説明
	html += "<tr>";
	html += "<th><%=lang.__("Explanation of map")%> </th>";
	html += "<td><div class='markdowntext' style='width:100%;'>" + abstract + "</div></td>";
	html += "</tr>";

	// サムネイル
	if (data.thumbnail_url) {
		html += "<tr>";
		html += "<th><%=lang.__("Thumbnail")%> </th>";
		html += "<td>";
		html += "<img src='" + data.thumbnail_url + "' width='300' class='detail_preview'>";
		html += "</td>";
		html += "</tr>";
	}

	// 組織
	html += "<tr>";
	html += "<th><%=lang.__("Organization")%> </th>";
	html += "<td>" + (!!data["organization"] ? data.organization.title : "") + "</td>";
	html += "</tr>";

	// 更新日時
	html += "<tr>";
	html += "<th><%=lang.__("Update date and time")%> </th>";
	var modified = data.metadata_modified;
	// タイムゾーンが付いてなければ、UTCタイムゾーンの +00:00 を付与する
	if(!!modified && modified.indexOf("+")==-1) modified += "+00:00";
	html += "<td>" + new Date(modified).toLocaleString() + "</td>";
	html += "</tr>";

	// リソース
	if (data.resources.length > 0) {
		html += "<tr>";
		html += "<th><%=lang.__("Resource")%> </th>";
		html += "<td><table style='width:100%; border-spacing:4px 0px; border-collapse: separate;'><tr>";
		var checked = ' checked="checked"';
		for (var j = 0; j < data.resources.length; j++) {
			if (data.wmsCount > 0) {
				html += '<td style="width:2em;'
				if (data.wmsCount <= 0) {
					html += ' display:none;'
				}
				html += '">'
				var downloadables = 'OGC *WMS|WMS|XYZ|XYZTILE|SIP4D|SIP4D *ZIP|SIP4D_ZIP|SIP4D-ZIP|SIP4D-ZIP-MAP';
				if (Ckan_geotiff_tab)
					downloadables += '|SIP4D-IMAGE';
				if (Ckan_layerId)
					downloadables = 'SIP4D-ZIP';
				if (new RegExp('^ *(' + downloadables + ') *$').test(data.resources[j].format.toUpperCase()) ||
					/^ *GEOJSON *$/.test(data.resources[j].format.toUpperCase()) && geojsonresources[data.resources[j].id]) {
					html += '<input type="radio" class="radioResource" name="radio_resource" value="'
					html += data.resources[j].id;
					html += '"';
//					html += ' data-ckanresourceid="' + data.resources[j].id + '"'
					html += checked;
					html += '>';
					checked = '';
				}
				html += '</td>'
			}
			html += "<td><a id='showResource-" + j + "' href='javascript:void(0)'>";
			if (data.resources[j].name) {
				html += data.resources[j].name;
			}
			else {
				html += data.resources[j].url;
			}
			html += "</td><td>";
			if (data.resources[j].description) {
				html += data.resources[j].description;
			}
			html += "</td></tr>";
		}
		html += "</table></td>";
		html += "</tr>";
	}

	// 作成者
	if (data.author) {
		html += "<tr>";
		html += "<th><%=lang.__("Author")%> </th>";
		html += "<td>" + data.author + "</td>";
		html += "</tr>";
	}

	// メンテナー
	if (data.maintainer) {
		html += "<tr>";
		html += "<th><%=lang.__("Maintainer")%> </th>";
		html += "<td>" + data.author + "</td>";
		html += "</tr>";
	}

	// メンテナーｅメール
	if (data.maintainer_email) {
		html += "<tr>";
		html += "<th><%=lang.__("Maintainer's mail address")%> </th>"; //'
		html += "<td class='emailaddress' style=>" + '<a href="mailto:' + data.maintainer_email + '" style="">' + data.maintainer_email + '</a>' + "</td>";
		html += "</tr>";
	}

	html += '<tr style="height:2em;"></tr>';

	// 透過度
	html += "<tr>";
	if(Ckan_addMapPage) {
		html += "<th><%=lang.__("Transmittance")%> </th>";
		html += "<td><select id='layeropacity'>";
		html += "<option value='1.0'><%=lang.__("0%(nontransparent)")%></option>";
		html += "<option value='0.9'>10%</option>";
		html += "<option value='0.8'>20%</option>";
		html += "<option value='0.7'>30%</option>";
		html += "<option value='0.6'>40%</option>";
		html += "<option value='0.5' selected>50%</option>";
		html += "<option value='0.4'>60%</option>";
		html += "<option value='0.3'>70%</option>";
		html += "<option value='0.2'>80%</option>";
		html += "<option value='0.1'>90%</option>";
		html += "</select>&nbsp;&nbsp;&nbsp;";
	}
	else {
		html += "<td>";
	}

	if (data.wmsCount > 0) {
		if(Ckan_insertMap) {
			html += 	"<a id='insertMap' class='fm-button ui-state-default ui-corner-all fm-button-icon-left' onmouseover='jqGridButton_hover(this)' onmouseout='jqGridButton_out(this)' href='javascript:void(0)'><%=lang.__("Add map")%>";
			html += 	"<span class='ui-icon ui-icon-disk'></span></a>";
		}
		if(Ckan_addMapPage) {
			html += 	"<a id='addMapPage' class='fm-button ui-state-default ui-corner-all fm-button-icon-left' onmouseover='jqGridButton_hover(this)' onmouseout='jqGridButton_out(this)' href='javascript:void(0)'><%=lang.__("Add this map")%>";
			html += 	"<span class='ui-icon ui-icon-disk'></span></a>";
		}
		if(Ckan_addAllMapPage) {
			html += 	"<a id='addAllMapPage' class='fm-button ui-state-default ui-corner-all fm-button-icon-left' onmouseover='jqGridButton_hover(this)' onmouseout='jqGridButton_out(this)' href='javascript:void(0)'><%=lang.__("Add to all map")%>";
			html += 	"<span class='ui-icon ui-icon-disk'></span></a>";
		}
	}
	html += 	"<a id='detailInfo' class='fm-button ui-state-default ui-corner-all fm-button-icon-left' onmouseover='jqGridButton_hover(this)' onmouseout='jqGridButton_out(this)' href='javascript:void(0)'><%=lang.__("Detail information")%>";
	html += 	"<span class='ui-icon ui-icon-info'></span></a>";
	html += "</td></tr></table>";

	document.getElementById("ckanDetail").innerHTML = html;

	// markdown のスタイル調整
	$(".markdowntext").css({ 'padding': '0 4px 0 8px' });
	$(".markdowntext ul").css({ 'padding-inline-start': '40px' });
	$(".markdowntext li").css({ 'list-style': 'disc' });
	$(".markdowntext blockquote").css({ 'padding': '0 0 0 15px', 'margin': '0 0 20px', 'border-left': '5px solid #eeeeee' });
	$(".markdowntext strong").css({ 'font-weight': 'bold' });
	// $(".markdowntext a,.emailaddress a").css({ 'color': '#187794', 'text-decoration': 'none' });
	// $(".markdowntext a,.emailaddress a").hover(
	$("#ckanForm a:not(.fm-button)").css({ 'color': '#187794', 'text-decoration': 'none' });
	$("#ckanForm a:not(.fm-button)").hover(
		function(){
			$(this).css({ 'color': '#0d4252', 'text-decoration': 'underline' });
		},
		function(){
			$(this).css({ 'color': '#187794', 'text-decoration': 'none' });
		}
	);

	showCkanDetailPane();

	$("#linkReturn").click(function() {
		showCkanListPane();
	});
	$("#insertMap").click(function() {
		insertMap(data);
	});
	$("#addMapPage").click(function() {
		addMapPage(data, "add");
	});
	$("#addAllMapPage").click(function() {
		addMapPage(data, "add-all");
	});
	$("#detailInfo").click(function() {
		window.open(ckandataseturl + '/' + data.id);
	});
	for (var j = 0; j < data.resources.length; j++) {
		(function(data) {
			$("#showResource-" + j).click(function() { showResource(data); });
		})(data.resources[j]);
	}
//			$(".radioResource").change(function() { data.wmsUrl = $(this).val(); });
/*
		},
		error: function(request, text, error) {
			alert(ClearingHouseGeneralError+":"+text);
		}
	});
*/
}

function insertMap(data) {
	var fileIdentifier = data.name;

	// リソースを検索
	var resourceId = $(".radioResource:checked").val();
	var resource = null;
	for (var i in data.resources) {
		if (data.resources[i].id == resourceId) {
			resource = data.resources[i];
			break;
		}
	}

	// WMS APIキー入力
	var apikey = null;
	if (ClearingHouseApikeyElm)
		apikey = $("#" + ClearingHouseApikeyElm).val();
	showWmsApiKeyDialog(data, apikey, function(apikey) {
		var format = resource.format.toUpperCase();
		if ('SIP4D-ZIP-MAP' == format || !format.startsWith('SIP4D')) {
			if (ClearingHouseLayerNameElm)
				$("#" + ClearingHouseLayerNameElm).val(data.title);
			if (ClearingHouseLayerIdElm)
				$("#" + ClearingHouseLayerIdElm).val(fileIdentifier);
			if (ClearingHouseWmsCapsUrlElm)
				$("#" + ClearingHouseWmsCapsUrlElm).val(data.wmsUrl);
			if (ClearingHouseCkanresourceidElm)
				$("#" + ClearingHouseCkanresourceidElm).val($(".radioResource:checked").val());
			if (ClearingHouseMapTypeElm) {
				var radios = document.getElementsByName(ClearingHouseMapTypeElm);
				if (radios)
					radios[0].checked = true;
			}
			if (ClearingHouseApikeyElm)
				$("#" + ClearingHouseApikeyElm).val(apikey)
		}

		// FTPユーザID・パスワード入力
		var resourceId = $(".radioResource:checked").val();
		var inputUserPassewd = function(retry) {
			showUserPassewdDialog(data, resourceId, function(user, password) {

				// SIP4D_ZIP 初回取得とバックグラウンド処理の開始
				startImport(data, resourceId, user, password, function(data) {

					// 認証エラーの場合は再度ダイアログを表示
					if (data && !data.success) {
						if (data.loginError) {
							geojsonUserPasswd[resourceId] = false
							inputUserPassewd(true);
						}
						return;
					}
					closeCkanDialog();
				});
			}, retry);
		};
		inputUserPassewd();
	}, 0);

}

/**
 * 地図画面に地図を追加する.
 */
function addMapPage(data, state) {
	var fileIdentifier = data.fileIdentifier;
	var layeropacity = document.getElementById("layeropacity").value;
	var params = [];
	var hasAdd = true;
	var metadataid = data.name;
	var updtm = data.metadata_modified;
	params.push({
		/** メニューID */
		menuinfoid: SaigaiTask.Page.menuInfo.id,
		/** メタデータID */
		metadataid: metadataid,
		/** データに付けられた名前 */
		name: data.title,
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
		layeropacity: layeropacity,
		/** 表示順 */
		// サーバ側で自動付与
		//disporder: 0
		/** リソースID */
		ckanresourceid: $(".radioResource:checked").val()
	});

	// リソースを検索
	var resourceId = params[0].ckanresourceid;
	var resource = null;
	for (var i in data.resources) {
		if (data.resources[i].id == resourceId) {
			resource = data.resources[i];
			break;
		}
	}

	try {
		// 災害モードで災害が立っているかチェック
		// SIP4D-ZIPは災害立っているときのみ許可する
		if(SaigaiTask.Page.trackData.id=="") {

			// SIP4D_ZIP の場合
			if (resource &&  /^ *(SIP4D|SIP4D *ZIP|SIP4D_ZIP|SIP4D-ZIP|SIP4D-IMAGE|SIP4D-ZIP-MAP) *$/.test(resource.format.toUpperCase())) {
				alert(lang.__("SIP4D-ZIP can be added to a map only in disaster mode."));
				return;
			}
		}
	}catch(e) {
	}

	// ラスタ版 SIP4D
	if (resource && 'SIP4D-IMAGE' == resource.format.toUpperCase()) {

		// FTPユーザID・パスワード入力
		var resourceId = $(".radioResource:checked").val();
		var inputUserPassewd = function(retry) {
			showUserPassewdDialog(data, resourceId, function(user, password) {
				startImport(data, resourceId, user, password, function(data) {

					// 認証エラーの場合は再度ダイアログを表示
					if (data && !data.success) {
						if (data.loginError)
							inputUserPassewd(true);
						return;
					}

					closeCkanDialog()
					SaigaiTask.PageURL.move();
				});
			}, retry);
		};
		inputUserPassewd();
		return;
	}

	// WMS APIキー入力
	showWmsApiKeyDialog(data, '', function(apikey) {

		// FTPユーザID・パスワード入力
		var resourceId = $(".radioResource:checked").val();
		var inputUserPassewd = function(retry) {
			showUserPassewdDialog(data, resourceId, function(user, password) {
				startImport(data, resourceId, user, password, function(data) {

					// 認証エラーの場合は再度ダイアログを表示
					if (data && !data.success) {
						if (data.loginError)
							inputUserPassewd(true);
						return;
					}
					var dialog = $("body"); // dialog全体の要素

					// SIP4D-ZIP-MAP の場合は、地図に追加しないでメタデータ一覧から除外する
					if ('SIP4D-ZIP-MAP' == resource.format.toUpperCase()) {
						params[0].state = "add-map";
					}

					// 「登録情報」に追加する場合
					else if (resource.format.toUpperCase().startsWith('SIP4D')) {
						dialog.unmask();
						// ページ再読み込み
						SaigaiTask.PageURL.move();
						return;
					}

					if (apikey)
						params[0].apikey = apikey;

					// サーバのセッションに保存
					dialog.mask("<%=lang.__("Now saving..")%>");
					jQuery.ajax(SaigaiTask.contextPath+"/page/map/sessionMetadata", {
						headers: {"X-CSRF-Token":'${cookie.JSESSIONID.value}'},
						async: false,
						type: "post",
						//dataType: "json",
						data: {
							records: JSON.stringify(params), "training": !!SaigaiTask.Page && !!SaigaiTask.Page.training
						},
						success: function(data2, textStatus, jqXHR) {
							dialog.unmask();
							// ページ再読み込み
							SaigaiTask.PageURL.move();
						},
						error: function(jqXHR, status, errorThrown) {
							alert('<%=lang.__("An error occurred. (")%>'+status+")"+":"+text+"\n"+errorThrown);
							// 閉じる
							dialog.unmask();
						},
						complete: function(jqXHR, status) {
						}
					});
				});
			}, retry);
		};
		inputUserPassewd();
	});
}

function fillZero(str, length) {
	while (str.toString().length < length)
		str = "0".concat(str);
	return str;
}


/**
 * 地図画面に地図を追加する.
 */
function insertWms(data, form) {
	var dialog = $("body"); // dialog全体の要素
	dialog.mask("<%=lang.__("Now saving..")%>");

	//処理
	var i;

	//秒までの日時を生成
	var d = new Date();
	var time = d.getFullYear().toString() + fillZero(d.getMonth() + 1, 2) + fillZero(d.getDate(), 2) + fillZero(d.getHours(), 2) + fillZero(d.getMinutes(), 2) + fillZero(d.getSeconds(), 2);

	var fileIdentifier = "WMSCapabilities_" + time;
	var wmsCapsUrl = data.wmsCapsUrl;
	var wmsUrl = data.wmsUrl;
	var wmsLegendUrl = data.wmsLegendUrl;
	var wmsFeatureUrl = data.wmsFeatureUrl;
	var mapTitle = form.mapTitle.value;
	var attribution = form.ckan_attr.value;
	var opacity = parseFloat(form.opacity.value);
	var wmsFormat = form.format.value;
	var wmsLayerDescUrl = '';
	var legendHeight = 0;
	if (form.legheight.checked) {
		legendHeight = form.legheight.value;
	}

	var selectedLayerIds = "";
	var selectedLayerNames = "";
	for (i = 0; i < data.layers.length; i++) {
		data.layers[i].isGroup = parseInt(data.layers[i].isGroup);
		data.layers[i].level = parseInt(data.layers[i].level);

		if (!data.layers[i].isGroup && data.layers[i].level > 0) {
			var chkid = 'chk_' + data.layers[i].layerId;
			var textid = 'layername_' + data.layers[i].layerId;
			//alert("chkid:" + chkid + ", textid:" + textid);
			if (document.getElementById(chkid).checked) {
				if (selectedLayerIds != "")
					selectedLayerIds += "$,$";
				if (selectedLayerNames != "")
					selectedLayerNames += "$,$";
				selectedLayerIds += data.layers[i].name;
				selectedLayerNames += document.getElementById(textid).value;
			}
		}
	}

	if (ClearingHouseLayerNameElm)
		$("#" + ClearingHouseLayerNameElm).val(mapTitle);
	if (ClearingHouseLayerIdElm)
		$("#" + ClearingHouseLayerIdElm).val(fileIdentifier);
	if (ClearingHouseWmsCapsUrlElm)
		$("#" + ClearingHouseWmsCapsUrlElm).val(wmsCapsUrl);
	if (ClearingHouseWmsUrlElm)
		$("#" + ClearingHouseWmsUrlElm).val(wmsUrl);
	if (ClearingHouseWmsLegendUrlElm)
		$("#" + ClearingHouseWmsLegendUrlElm).val(wmsLegendUrl);
	if (ClearingHouseWmsFeatureUrlElm)
		$("#" + ClearingHouseWmsFeatureUrlElm).val(wmsFeatureUrl);
	if (ClearingHouseMapTypeElm) {
		var radios = document.getElementsByName(ClearingHouseMapTypeElm);
		if (radios)
			radios[1].checked = true;
	}


	if (ClearingHouseAttributionElm)
		$("#" + ClearingHouseAttributionElm).val(attribution);
	if (ClearingHouseLayerOpacElm)
		$("#" + ClearingHouseLayerOpacElm).val(opacity);
	//alert("wmsFormat:" + wmsFormat);
	if (ClearingHouseWmsFormatElm)
		$("#" + ClearingHouseWmsFormatElm).val(wmsFormat);
	if (ClearingHouseLayerDescElm)
		$("#" + ClearingHouseLayerDescElm).val(wmsLayerDescUrl);
	if (ClearingHouseLegendHeightElm)
		$("#" + ClearingHouseLegendHeightElm).val(legendHeight);
	if (ClearingHouseSelectedLayerIdsElm)
		$("#" + ClearingHouseSelectedLayerIdsElm).val(selectedLayerIds);
	if (ClearingHouseSelectedLayerNamesElm)
		$("#" + ClearingHouseSelectedLayerNamesElm).val(selectedLayerNames);

	closeCkanDialog()
	dialog.unmask();
	return 1;
}

// CKAN検索
function searchCkan(startPosition) {
	if (!startPosition)
		startPosition = 1;
	if (startPosition == 1) {
		start = 1;
		restrictDownloadable = $("#restrict_downloadable:checked").val();
		restrictSpatial = $("#restrict_spatial:checked").val();
	}
	else {
		$("#restrict_downloadable").prop('checked', !!restrictDownloadable);
		$("#restrict_spatial").prop('checked', !!restrictSpatial);
	}

	var keyword = document.getElementById("keyword").value;
	var orderby = document.getElementById("orderby").value;
	var maxRecords = CkanItemPerPage;

	// 利用者画面からの呼び出し時はWMSの直接検索はしない。
	var isMapPage = false;
	try{ isMapPage = SaigaiTask.PageURL.params.pagetype=="map" } catch(e){};
	var isWmsSearch = !isMapPage && !Ckan_layerId;

	if (keyword.match(/^http.?:/) && isWmsSearch) {
		document.getElementById("ckanList").innerHTML = keyword;

		//検索条件をサーバへ送信して検索結果を取得し、表示する。
		$(ckanSearchModalDialog).mask("<%=lang.__("Loading...")%>");
		$.ajax({
			type: "POST",
			url: SaigaiTask.contextPath + '/admin/clearinghouse/getMapDetailByWMSCapabilities',
			headers: {"X-CSRF-Token":'${cookie.JSESSIONID.value}'},
			data: {"wmsCapsUrl": keyword, "training": !!SaigaiTask.Page && !!SaigaiTask.Page.training},
			success: function(data) {
				$(ckanSearchModalDialog).unmask();
				var i;
				var html = "";
				var abstract = "";
				if (data.wmsAbstract) {
					abstract = data.wmsAbstract;
				}

				// html += "<a id='linkDetailReturn' href='#' style='float:right;'><%=lang.__("Return to list")%></a><br/>";
				html += "<%=lang.__("Map info")%> <br/>";
				html += "<table class='wmsCapsFormTable' width='100%' cellspacing=1 cellpadding=1>";
				html += "<tr>";
				html += "<th><%=lang.__("Map name")%></th>";
				html += "<td><input type='input' class='mapinputbox' id='mapTitle' value='" + data.wmsTitle + "' style='width:450px;'></td>";
				html += "</tr>";

				html += "<tr>";
				html += "<th><%=lang.__("Explanation of map")%> </th>";
				html += "<td>" + abstract + "</td>";
				html += "</tr>";

				html += "<tr>";
				html += "<th><%=lang.__("Author info")%></th>";
				html += "<td><input type='text' id='ckan_attr' name='attr' style='width:450px;' value='" + data.attribution + "'></td>";
				html += "</tr>";

				html += "<tr>";
				html += "<th><%=lang.__("Transparency")%></th>";
				html += "<td>";
				html += 	"<input type='radio' name='opacity' value='1.0' style='position:relative;top:2px;' checked='checked'/><%=lang.__("Opacity")%>";
				html += 	"<input type='radio' name='opacity' value='0.75' style='position:relative;top:2px;'/><%=lang.__("Dense")%>";
				html += 	"<input type='radio' name='opacity' value='0.5' style='position:relative;top:2px;'/><%=lang.__("Translucent")%>";
				html += 	"<input type='radio' name='opacity' value='0.25' style='position:relative;top:2px;'/><%=lang.__("Light")%>";
				html += "</td>";
				html += "</tr>";

				html += "<tr>";
				html += "<th><%=lang.__("Map image format")%></th>";
				html += "<td>";
				html += "<select name='format' id='format'>";
				for (i = 0; i < data.formats.length; i++)
					html += "<option value='" + data.formats[i] + "'>" + data.formats[i] + "</option>";
				html += "</select>";
				html += "</td>";
				html += "</tr>";

				html += "<tr>";
				html += "<th><%=lang.__("Legend image")%></th>";
				html += "<td>";
				html += "<input type='checkbox' id='ckan_legheight' name='legheight' value='18' style='position:relative;top:2px;'/><%=lang.__("Display narrow (separate coloring display, etc.)")%>";
				html += "</td>";
				html += "</tr>";

				html += "</table>";


				html += "<%=lang.__("Display item")%> <br/>";
				html += "<table class='wmsCapsFormTable' width='100%' cellspacing=1 cellpadding=1>";
				html += "<tr>";
				html += "<td>";
				html += "<input type='checkbox' id='ckanCheckAll' checked='checked'/>";
				html += "</td>";
				html += "<td colspan='2'><%=lang.__("Select all")%>";
				html += "</td>";
				html += "</tr>";

				for (i = 0; i < data.layers.length; i++) {
					data.layers[i].isGroup = parseInt(data.layers[i].isGroup);
					data.layers[i].level = parseInt(data.layers[i].level);
					if (!data.layers[i].isGroup && data.layers[i].level > 0) {
						html += "<tr>";
						html += "<td width='20px'>";
						html += "<input type='checkbox' id='chk_" + data.layers[i].layerId + "' name='layers[]' checked='checked' value='" + data.layers[i].layerName + "," + data.layers[i].level + (data.layers[i].isGroup ? ",1" : "") + "'/>";
						html += "</td>";
						html += "<td width='300px'>";
						html += "<input type='text' name='layername_" + data.layers[i].layerId + "' id='layername_" + data.layers[i].layerId + "' value='" + data.layers[i].title + "' style='width:300px;' onclick='this.focus();this.select();'/>";
						if (data.layers[i].minScale)
							html += "<input type='hidden' name='minscale_" + data.layers[i].layerId + "' value='" + data.layers[i].minScale + "'>";
						if (data.layers[i].maxScale)
							html += "<input type='hidden' name='maxscale_" + data.layers[i].layerId + "' value='" + data.layers[i].maxScale + "'>";
						html += "</td>";
						html += "<td align='left'>";
						html += data.layers[i].name;
						html += "</td>";
						html += "</tr>";
					}
				}

				html += "</table>";

				html += 	"<a id='wmsInsertMap' class='fm-button ui-state-default ui-corner-all fm-button-icon-left' onmouseover='jqGridButton_hover(this)' onmouseout='jqGridButton_out(this)' href='javascript:void(0)'><%=lang.__("Add map")%>";
				html += 	"<span class='ui-icon ui-icon-disk'></span></a>";

				document.getElementById("ckanDetail").innerHTML = html;

				// リンクのスタイル調整
				$("#ckanForm a:not(.fm-button)").hover(
					function(){
						$(this).css({ 'color': '#0d4252', 'text-decoration': 'underline' });
					},
					function(){
						$(this).css({ 'color': '#187794', 'text-decoration': 'none' });
					}
				);
				showCkanDetailPane();

				$("#linkReturn").click(function() {
					document.getElementById("keyword").value = "";
					searchCkan();
				});

				$("#ckanCheckAll").click(function() {
					var checkboxes = document.getElementsByName('layers[]');
					var bOn = this.checked;
					if (!checkboxes) return;
					var size = checkboxes.length;
					for (var i=0; i<size; i++) {
						checkboxes[i].checked = bOn;
					}
				});

				$("#wmsInsertMap").click(function() {insertWms(data, document.ckanForm);});
			},
			error: function(request, text, error) {
				$(ckanSearchModalDialog).unmask();
				alert(ClearingHouseGeneralError+":"+text);
			}
		});

	}
	else {
		//検索条件をサーバへ送信して検索結果を取得し、表示する。
		$(ckanSearchModalDialog).mask("<%=lang.__("Loading...")%>");

		// 地図の表示範囲（Polygon/WKT）
		var mapExtent = undefined;
		if (Ckan_addMapPage) {
		   var extentPolygon = ol.geom.Polygon.fromExtent(map.map.getView().calculateExtent());
		   extentPolygon.transform(map.map.getView().getProjection(), 'EPSG:4326');
		   mapExtent = new ol.format.WKT().writeGeometry(extentPolygon);
		}

		$.ajax({
			type: "POST",
			url: SaigaiTask.contextPath + '/admin/ckan/search',
			headers: {"X-CSRF-Token":'${cookie.JSESSIONID.value}'},
			data: {
				"keyword": keyword,
				"orderby": orderby,
				"restrictDownloadable": restrictDownloadable,
				"restrictSpatial": restrictSpatial,
				"startPosition": startPosition,
				"maxRecords": maxRecords,
				"training": !!SaigaiTask.Page && !!SaigaiTask.Page.training || Ckan_training,
				"mapExtent": mapExtent,
				"sip4donly": !!Ckan_layerId
			},
			success: function(data) {
				$(ckanSearchModalDialog).unmask();
				if (!data.success) {
					alert(CkanGeneralError + ":" + JSON.stringify(data.error));
					return;
				}
				geojsonUserPasswd = data.geojsonuserpasswd;

				var i;
				var end, total, prev;
				var linkNames = [];
				var dataFromId = {};

				total 	= data.result.count;
				//start 	= startPosition;
				end 	= start + data.result.results.length - 1;
				searchStart.push(data.result.searchstart);
				searchNext = data.result.searchnext;

				var html = "";
				$('#ckanpaging').html("");

				if (data.result.results.length > 0) {
					var addPaging = function() {
						var html = "";
						var count;
						if (restrictDownloadable || restrictSpatial)
							count = Math.round(data.result.searchnext * 100 / data.result.count) + '%';
						else
							count = data.result.count;
						html += MessageFormat.format("<%=lang.__("Search result: {0} / {1}")%>", start + " - " + end, count + "\n");

						html += "&nbsp;&nbsp;&nbsp;&nbsp;";
						if (start > 1) {
							//prev = start - CkanItemPerPage;
							prev = 1;
							if (searchStart.length > 1)
							   prev = searchStart[searchStart.length - 2];
							//if (prev < 1) prev = 1;
							html += "<a class='linkPrev' href='#'><%=lang.__("Forward")%></a>";
							linkNames.push("linkPrev");
						}
						else
							html += "<span style='color:#888888;'><%=lang.__("Forward")%></span>";

						html += "&nbsp;&nbsp;&nbsp;&nbsp;";

						//if (end < total) {
						//	next = end + 1;
						//}
						if (searchNext && searchNext < total) {
							next = searchNext;
							html += "<a class='linkNext' href='#'><%=lang.__("Next")%></a>";
							linkNames.push("linkNext");
						}
						else {
							html += "<span style='color:#888888;'><%=lang.__("Next")%></span>";
						}
						html += "<a id='linkReturn' href='#' style='float:right; display:none;'><%=lang.__("Return to list")%></a>";
						html += "<a id='linkReturnToDetail' href='#' style='float:right; display:none;'><%=lang.__("return to map info")%></a>";
						$('#ckanpaging').html(html);
					}

					addPaging();

					html += "<table class='csw_get_records' width='100%' cellspacing='0' cellpadding='0'>";
					var downloadableRegexp = new RegExp(data.downloadableregexp);
					for (i = 0; i < data.result.results.length; i++) {
						dataFromId[data.result.results[i].id] = data.result.results[i];
						linkNames.push("linkDetailImage_" + data.result.results[i].id);
						linkNames.push("linkDetail_" + data.result.results[i].id);
						linkNames.push("linkMeta_" + data.result.results[i].id);

						// サムネイル URL, WMS URL 取得
						var wmsCount = 0;
						for (var j = 0; j < data.result.results[i].resources.length; j++) {
							var resource = data.result.results[i].resources[j];
							if (resource.name == "thumbnail.png")
								data.result.results[i].thumbnail_url = resource.url;
							else if (downloadableRegexp.test(resource.format.toUpperCase())) {
								// if (wmsCount == 0)
								//    data.result.results[i].wmsUrl = resource.url;
								wmsCount++;
							}
							else if (/^ *GEOJSON *$/.test(resource.format.toUpperCase()) && data.geojsonresources[resource.id]) {
								wmsCount++;
							}
						}
						data.result.results[i].wmsCount = wmsCount;

						// 一覧の項目の html を生成する（CKAN更新通知ポップアップと共通）
						html += SaigaiTask.CkanSearch.generateListItemHtml(data.result.results[i]);
					}

					html += "</table>";

					//addPaging();
				}
				else {
					html = "<%=lang.__("Corresponding map is not found.")%>";
				}

				document.getElementById("ckanList").innerHTML = html;

				$("#ckanForm a:not(.fm-button)").css({ 'color': '#187794', 'text-decoration': 'none' });
				$("#ckanForm a:not(.fm-button)").hover(
					function(){
						$(this).css({ 'color': '#0d4252', 'text-decoration': 'underline' });
					},
					function(){
						$(this).css({ 'color': '#187794', 'text-decoration': 'none' });
					}
				);
				showCkanListPane();

				for (i = 0; i < linkNames.length; i++) {
					var linkName = linkNames[i];
					if (linkName == "linkPrev")
						$(".linkPrev").click(function() {
							searchStart.pop();
							searchStart.pop();
							start -= maxRecords;
							searchCkan(prev);
						});
					else if (linkName == "linkNext")
						$(".linkNext").click(function() {
							start += maxRecords;
							searchCkan(next);
						});
					else if (linkName.indexOf("linkDetail_") >= 0 || linkName.indexOf("linkDetailImage_") >= 0) {
						// クリアリングハウスでカスケード検索時は dc:identifierの値が 1:176322 のように「サーバID:identifier」の形式になるが、
						// jQueryのセレクタでコロンはfilterで扱われてしまうので、コロンをエスケープする
						$("#" + linkName.replace(/:/g,'\\:')).click(function() { var tokens = this.id.split("_"); showMapDetail(dataFromId[tokens[1]], data.ckandataseturl, data.geojsonresources); });
					}
					else if (linkName.indexOf("linkMeta_") >= 0) {
						$("#" + linkName).click(function() {var tokens = this.id.split("_"); showMetadata(tokens[1]);});
					}

				}
			},
			error: function(request, text, error) {
				$(ckanSearchModalDialog).unmask();
				alert(CkanGeneralError + ":" + text);
			}
		});
	}
}

//画面を切り換える
function showCkanListPane() {
	document.getElementById("ckanList").style.display 	= "block";
	document.getElementById("ckanDetail").style.display = "none";
	document.getElementById("ckanResource").style.display = "none";
	document.getElementById("linkReturn").style.display = "none";
	document.getElementById("linkReturnToDetail").style.display = "none";
}

function showCkanDetailPane() {
	document.getElementById("ckanDetail").style.display = "block";
	document.getElementById("ckanList").style.display 	= "none";
	document.getElementById("ckanResource").style.display = "none";
	document.getElementById("linkReturn").style.display = "block";
	document.getElementById("linkReturnToDetail").style.display = "none";
}

function showCkanResourcePane() {
	document.getElementById("ckanResource").style.display = "block";
	document.getElementById("ckanDetail").style.display = "none";
	document.getElementById("linkReturn").style.display = "none";
	document.getElementById("linkReturnToDetail").style.display = "block";
}


//クリアリングハウス検索ダイアログで地図を選択
//function outermap_select(layerNameElm, layerIdElm, layerWmsCapsUrlElm, layerWmsUrlElm, layerWmsLegendUrlElm, layerWmsFeatureUrlElm, radioMapTypeElm, attributionElm, layerOpacityElm, wmsFormatElm, layerDescriptionElm, legendHeightElm, selectedLayerIdsElm, selectedLayerNamesElm, ckanresourceidElm, apikeyElm) {
function outermap_select2(layerNameElm, layerIdElm, layerWmsCapsUrlElm, layerWmsUrlElm, layerWmsLegendUrlElm, layerWmsFeatureUrlElm, radioMapTypeElm, attributionElm, layerOpacityElm, wmsFormatElm, layerDescriptionElm, legendHeightElm, selectedLayerIdsElm, selectedLayerNamesElm, ckanresourceidElm, apikeyElm, menuInfoIdElm, targetTab) {

	$.jgrid.hideModal('#selectTabDialog',{jqm:true});	// タブ選択のダイアログを閉じる

	ClearingHouseLayerNameElm 	= layerNameElm;
	ClearingHouseLayerIdElm 	= layerIdElm;
	ClearingHouseWmsCapsUrlElm	= layerWmsCapsUrlElm;
	ClearingHouseWmsUrlElm		= layerWmsUrlElm;
	ClearingHouseWmsLegendUrlElm= layerWmsLegendUrlElm;
	ClearingHouseWmsFeatureUrlElm= layerWmsFeatureUrlElm;
	ClearingHouseMapTypeElm		= radioMapTypeElm;
	ClearingHouseAttributionElm	= attributionElm;
	ClearingHouseLayerOpacElm	= layerOpacityElm;
	ClearingHouseWmsFormatElm	= wmsFormatElm;
	ClearingHouseLayerDescElm	= layerDescriptionElm;
	ClearingHouseLegendHeightElm= legendHeightElm;
	ClearingHouseSelectedLayerIdsElm = selectedLayerIdsElm;
	ClearingHouseSelectedLayerNamesElm = selectedLayerNamesElm;
	ClearingHouseCkanresourceidElm= ckanresourceidElm;
	ClearingHouseApikeyElm		= apikeyElm;
	ClearingHouseMenuInfoIdElm	= menuInfoIdElm;


	// 利用者画面からの呼び出し時はWMSの直接検索はしないのでメッセージを変更
	var isMapPage = false;
	try{ isMapPage = SaigaiTask.PageURL.params.pagetype=="map" } catch(e){};
	if(isMapPage){
			noticeMessage ='<%=lang.__("Enter keyword.")%>';
	}else{
		noticeMessage ='<%=lang.__("Enter WMSCapabilities url beginning with keyword or http:// (However, this function is valid only on admin window).")%>';
	}

	if (!document.getElementById("ckanSearchModalDialog")) {	//ダイヤログが2回作成されることを避ける。
		var dialogHtml = '';
		dialogHtml += "<form id='ckanForm' name='ckanForm' style='width:100%;' onsubmit='return false;'>";
		dialogHtml += "<div style='padding:3px;margin-bottom:2px;border:1px solid #DDDDDD;'>";
		dialogHtml += "<%=lang.__("Search map")%>";
		if (Ckan_addMapPage) {
			dialogHtml += "<input type='checkbox' id='restrict_spatial' name='restrict_spatial' value='1' style='margin-left:2em;' /><%=lang.__("Set the display range to the search range")%>";
		}
		dialogHtml += "<input type='checkbox' id='restrict_downloadable' name='restrict_downloadable' value='1' style='margin-left:2em;' checked='checked'/><%=lang.__("restrict to be importable")%>";

		dialogHtml += 	"<table border='0' cellpadding='0' cellspacing='0' width='100%'>";
		dialogHtml += 		"<tr><td colspan='2' style='padding:4px;' nowrap='nowrap'>" + noticeMessage + "</td></tr>";
		dialogHtml += 		"<tr><td width='70%'><input type='text' id='keyword' name='keyword' style='width:95%' value=''/></td>";
		dialogHtml += 			"<td>";
		dialogHtml += 					"<a id='addCondition' class='fm-button ui-state-default ui-corner-all fm-button-icon-left' onmouseover='jqGridButton_hover(this)' onmouseout='jqGridButton_out(this)' href='javascript:void(0)'><%=lang.__("Detailed Conditions")%>";
	    dialogHtml += 					"<span class='ui-icon ui-icon-plus'></span></a>";
		dialogHtml += 					"<a id='ckanSubmit' class='fm-button ui-state-default ui-corner-all fm-button-icon-left' onmouseover='jqGridButton_hover(this)' onmouseout='jqGridButton_out(this)' href='javascript:void(0)'><%=lang.__("Search")%>";
	    dialogHtml += 					"<span class='ui-icon ui-icon-search'></span></a>";
		dialogHtml += 			"</td></tr>";
		dialogHtml += 		"<tr><td colspan='2' style='padding:4px;text-align:left;width:60px;' nowrap='nowrap'><%=lang.__("Sort")%>:";
		dialogHtml += 				"<select id='orderby' name='orderby'><option value='5'><%=lang.__("Automatic")%></option><option value='11'><%=lang.__("Newer registration")%></option><option value='10'><%=lang.__("Older registration")%></option></select>";
		dialogHtml += 				"&nbsp;<span id='ckanpaging'></span>";
		dialogHtml += 			"</td></tr>";

		//dialogHtml += 		"<tr><td colspan='2'>";
		//dialogHtml += 			"<table width='100%'>";
		//dialogHtml += 				"<tr><td>";
		//dialogHtml += 					"<a id='ckanSubmit' class='fm-button ui-state-default ui-corner-all fm-button-icon-left' onmouseover='jqGridButton_hover(this)' onmouseout='jqGridButton_out(this)' href='javascript:void(0)'><%=lang.__("Search")%>";
	    //dialogHtml += 					"<span class='ui-icon ui-icon-search'></span></a>";
		//dialogHtml += 				"</td><td align='right'>";
		// 2018.07.18 閉じるボタンは不要とのこと
		//dialogHtml += 					"<a id='ckanCancel' class='fm-button ui-state-default ui-corner-all fm-button-icon-left' onmouseover='jqGridButton_hover(this)' onmouseout='jqGridButton_out(this)' href='javascript:void(0)'><%=lang.__("Close")%>";
	    //dialogHtml += 					"<span class='ui-icon ui-icon-close'></span></a>";
		//dialogHtml += 				"</td></tr>";
		//dialogHtml += 			"</table>";
		//dialogHtml += 		"</td></tr>";

		dialogHtml += 	"</table>";

		dialogHtml += 	"<div id='ckanList' style='overflow:auto;height:480px; border:1px solid black;padding:4px;margin-top:3px;'></div>";
		dialogHtml += 	"<div id='ckanDetail' style='overflow:auto;height:480px; border:1px solid black;padding:4px;display:none;'></div>";
		dialogHtml += 	"<div id='ckanResource' style='overflow:auto;height:480px; border:1px solid black;padding:4px;display:none;'></div>";

		dialogHtml += "</div>";
		dialogHtml += "</form>";

		var height = 650;


		// GeoTIFF機能が有効の場合はタブ化
		if(Ckan_geotiff_tab || Ckan_sobo_tab) {
			dialogHtml = '<div id="addmap-tabs">'
				+'  <ul>'
				+'    <li class="ckan-tab"><a href="#addmap-tabs-1"><%= lang.__("SIP4D-CKAN") %></a></li>'
				+ (Ckan_geotiff_tab ? '    <li class="geotiff-tab"><a href="#addmap-tabs-2"><%= lang.__("Open-Xedge") %></a></li>' : '')
				+ (Ckan_sobo_tab ? '    <li class="sobo-tab"><a href="#addmap-tabs-3"><%= lang.__("SOBO") %></a></li>' : '')
				+'  </ul>'
				+'  <div id="addmap-tabs-1" style="padding:0">'
				+     dialogHtml
				+'  </div>'
				+ (Ckan_geotiff_tab ?
				   '  <iframe id="addmap-tabs-2" style="padding:0; width:100%;" src="${f:url('/page/map/geotiff')}"></iframe>' : '')
				+ (Ckan_sobo_tab ?
				   '<dev id="addmap-tabs-3" style="padding:0"></dev>' : '')
				+'</div>';
			height += 20;
		}

		//ダイアログ作成
		$.jgrid.createModal(
			IDs = {
				themodal:'ckanSearchModalDialog',
				modalhead:'ckanSearchModalDialogHd',
				modalcontent:'ckanSearchModalDialogCnt',
				scrollelm : ''
			},
			dialogHtml,
			{
				gbox:"#gbox_clearinghousesearch",
				jqModal:true,
				drag:true,
				resize:false,
				caption:'<%=lang.__("Search for and add map.")%>',
				top:100,
				left:100,
				width:610,
				//height: 'auto',
				height: height,
				closeOnEscape:true,
				zIndex:1000
			},
			'',
			'',
			true
		);


		//----------- ボタン設定 ----------
		//検索実行
		$("#ckanSubmit").click(function() {searchCkan(1);});
		$("#addCondition").click(function() {addCondition();});
		// 並び替えを変更したら検索実行
		$("#orderby").change(function() {searchCkan(1);});
		//ダイアログを閉じる
		$("#ckanCancel").click(closeCkanDialog);

		$('#keyword').keypress(function (e) {
			if (e.which == 13) {
				searchCkan(1);
			}
		});

		//----------- タブ設定 ----------
		if(Ckan_geotiff_tab || Ckan_sobo_tab) {
			var active = targetTab;	// 0のときSIP4D-CKANタブ, 1のときSIP4D利活用SYSサーバタブを表示

			// クリアリングハウスタブを非表示にする場合
			if(Ckan_ckan_tab==false) {
				$( "#addmap-tabs li.ckan-tab" ).hide();
				// 初期表示タブをGeoTIFFタブに変更
				active = 1;
				// CKAN検索関数を無効化
				searchCkan = function(){};
			}

			$( "#addmap-tabs" ).tabs({active:active});
			var tabContentHeight = $("#ckanForm").height();
			$("#addmap-tabs-2").height(height-80);
		}
	}
	else {
		$( "#addmap-tabs" ).tabs({active:targetTab});
		document.getElementById("keyword").value = "";
		searchCkan(1);
	}

	//初期の検索
	searchCkan(1);

	//ダイアログの表示
	$.jgrid.viewModal("#ckanSearchModalDialog",
		{modal:true}
	);
	$("#ckanSearchModalDialog").focus();

	// SOBOタブを読込み
	if (Ckan_sobo_tab) {
		window.closeCkanDialog = closeCkanDialog;
		$('#addmap-tabs-3').load(SaigaiTask.contextPath + "/admin/sobo/index");
	}
}

//ダイヤログを閉じる
function closeCkanDialog() {
	$.jgrid.hideModal('#ckanSearchModalDialog',{jqm:true});
}

// 地図検索ダイアログ表示前に、タブ選択ダイアログを表示する
function outermap_select(layerNameElm, layerIdElm, layerWmsCapsUrlElm, layerWmsUrlElm, layerWmsLegendUrlElm, layerWmsFeatureUrlElm, radioMapTypeElm, attributionElm, layerOpacityElm, wmsFormatElm, layerDescriptionElm, legendHeightElm, selectedLayerIdsElm, selectedLayerNamesElm, ckanresourceidElm, apikeyElm, menuInfoIdElm) {

	// TODO 要確認
	if (!Ckan_ckan_tab) {
		outermap_select2(layerNameElm, layerIdElm, layerWmsCapsUrlElm, layerWmsUrlElm, layerWmsLegendUrlElm, layerWmsFeatureUrlElm, radioMapTypeElm, attributionElm, layerOpacityElm, wmsFormatElm, layerDescriptionElm, legendHeightElm, selectedLayerIdsElm, selectedLayerNamesElm, ckanresourceidElm, apikeyElm, menuInfoIdElm, 1);
		return;
	}

	if (!Ckan_geotiff_tab) {
		outermap_select2(layerNameElm, layerIdElm, layerWmsCapsUrlElm, layerWmsUrlElm, layerWmsLegendUrlElm, layerWmsFeatureUrlElm, radioMapTypeElm, attributionElm, layerOpacityElm, wmsFormatElm, layerDescriptionElm, legendHeightElm, selectedLayerIdsElm, selectedLayerNamesElm, ckanresourceidElm, apikeyElm, menuInfoIdElm, 0);
		return;
	}

	var contentStyle="padding: 10px; min-width:200px; border:1px solid lightgray;";
	var buttonWrapperStyle="text-align:center;;";
	var	html = "<div id='selectTabDialog'>";
		html += "<div class='wrapper' style='display:flex;'>"; // div.wrapper
		html +=   "<div class='content' id='download-content' style='"+contentStyle+"'>"; // div.content #download-content
		html +=     "<div class='button-wrapper' style='"+buttonWrapperStyle+"'>"; // div.button-wrapper
		html +=       "<a class='fm-button ui-state-default ui-corner-all fm-button-icon-left' style='background:#caddf0; margin-bottom:10px;' onClick='outermap_select2("+layerNameElm+","+layerIdElm+","+layerWmsCapsUrlElm+","+layerWmsUrlElm+","+layerWmsLegendUrlElm+","+layerWmsFeatureUrlElm+","+radioMapTypeElm+","+attributionElm+","+layerOpacityElm+","+wmsFormatElm+","+layerDescriptionElm+","+legendHeightElm+","+selectedLayerIdsElm+","+selectedLayerNamesElm+","+ckanresourceidElm+","+apikeyElm+","+menuInfoIdElm+",0);'><%=lang.__("Download")%>";
		html +=       "<span class='ui-icon ui-icon-arrowthickstop-1-s'></a>";
		html +=     "</div>"; // div.button-wrapper
		html +=     "<div style='text-align:left;'><span><%= lang.__("Getting registered SIP4D layer and add it")%></span></div>";
		html +=   "</div>"; // div.content #download-content
		html +=   "<div class='content' id='upload-content' style='"+contentStyle+"'>"; // div.content #upload-content
		html +=     "<div class='button-wrapper' style='"+buttonWrapperStyle+"'>"; // div.button-wrapper
		html +=       "<a class='fm-button ui-state-default ui-corner-all fm-button-icon-left' style='background:#caddf0; margin-bottom:10px;' onClick='outermap_select2("+layerNameElm+","+layerIdElm+","+layerWmsCapsUrlElm+","+layerWmsUrlElm+","+layerWmsLegendUrlElm+","+layerWmsFeatureUrlElm+","+radioMapTypeElm+","+attributionElm+","+layerOpacityElm+","+wmsFormatElm+","+layerDescriptionElm+","+legendHeightElm+","+selectedLayerIdsElm+","+selectedLayerNamesElm+","+ckanresourceidElm+","+apikeyElm+","+menuInfoIdElm+",1);'><%=lang.__("Register(Upload)")%>";
		html +=       "<span class='ui-icon ui-icon-arrowstop-1-n'></a>";
		html +=     "</div>"; // div.button-wrapper
		html +=     "<div style='text-align:left;'><span><%= lang.__("Share local layers (e.g. orthoimages) to SIP4D<br>※Add to the map")%></span></div>";
		html +=   "</div>"; // div.content #upload-content
		html += "</div>"; // div.wrapper
		html += "</div>";

	$.jgrid.createModal(
		{
			themodal:'selectTabDialog',
			modalhead:'selectTabDialogHd',
			modalcontent:'selectTabDialogCnt',
			scrollelm : ''
		},
		html,
		{
			gbox:"#gbox_clearinghousesearch",
			jqModal:true,
			drag: true,
			resize: false,
			//caption:'<%=lang.__("select map addition")%>',
			caption:'<%=lang.__("Select map addition method")%>',
			top: 200,
			left: 200,
			width: 410,
			height: 150,
			closeOnEscape: true,
			zIndex: 1100,
			onClose: function() {
//				if (callback)
//					callback();
			}
		},
		'',
		'',
		true
	);

	//ダイアログの表示
	$.jgrid.viewModal($('#selectTabDialog'), {
		modal: true
	});
	$('#selectTabDialog').focus()
}

// 高度な条件を検索ウィンドウに追加するダイアログ表示
var addCondition = function() {
	// 初期化
	$('.addKeyword').val('');
	$('.selectKeyword').prop('selectedIndex', 0);

	var	html = "<div id='selectConditionDialog'>";
		html += "<table style='width:100%;'>";
		html += "<tr><td style='width:35%;padding:5px;text-align:center;'><%=lang.__("Retrieval object")%></td>";
		html += "<td><select class='selectKeyword'>";
		html += "<option value='title:'>タイトル</option>";
		html += "<option value='notes:'>説明</option>";
		html += "<option value='author:'>著作者</option>";
		html += "<option value='tags:'>タグ</option>";
		html += "<option value='disaster_name:'>災害名</option>";
		html += "<option value='res_format:'>データ形式</option>";
		html += "<option value='code:'>情報種別コード</option>";
		html += "</select></td></tr>";
		html += "<tr><td style='width:35%;padding:5px;text-align:center;'><%=lang.__("Keyword")%></td>";
		html += "<td><input type='text' class='addKeyword'></td></tr>";
		html += "<tr><td colspan='2' style='text-align: right;'>"
		html += "<a id='addKeyword' class='fm-button ui-state-default ui-corner-all fm-button-icon-left' onmouseover='jqGridButton_hover(this)' onmouseout='jqGridButton_out(this)' href='javascript:void(0)'><%=lang.__("Add")%>";
	    html += "<span class='ui-icon ui-icon-plus'></span></a>";
		html += "<tr>"
		html += "</table>";
		html += "</div>";

	$.jgrid.createModal(
		{
			themodal:'selectConditionDialog',
			modalhead:'selectConditionDialogHd',
			modalcontent:'selectConditionDialogCnt',
			scrollelm : ''
		},
		html,
		{
			gbox:"#gbox_clearinghousesearch",
			jqModal:true,
			drag: true,
			resize: false,
			caption:'<%=lang.__("Advance Search")%>',
			top: 200,
			left: 200,
			width: 340,
			height: 130,
			closeOnEscape: true,
			zIndex: 1100,
			onClose: function() {
//				if (callback)
//					callback();
			}
		},
		'',
		'',
		true
	);

	//ダイアログの表示
	$.jgrid.viewModal($('#selectConditionDialog'), {
		modal: true
	});
	$('#selectConditionDialog').focus()
};

// 検索ウィンドウの値に追加
$(document).on('click', '#addKeyword', function() {
  	var tmpVal = $('#keyword').val();
	if (tmpVal != '') {
		tmpVal += ' ';
	}
	$('#keyword').val(tmpVal + $('.selectKeyword').val() + $('.addKeyword').val());
	$.jgrid.hideModal($('#selectConditionDialog'),{jqm:true});	// ダイアログを閉じる
});

// リソース表示
function showResource(data) {
	var html = "";
	// html += "<a id='linkReturnToDetail' href='#' style='float:right;'><%=lang.__("return to map info")%></a><br/>";
	html += "<%=lang.__("Resource info")%><br/>";
	html += "<table class='wmsCapsFormTable' width='100%' cellspacing=1 cellpadding=1>";
	for (var key in data) {
		var value = data[key];
		if (value) {
			html += "<tr>";
			html += "<th>" + key + "</th><td>";
			if (key == "url") {
				html += "<a href='" + value + "' target='_blank'";
				var mimetype = data["mimetype"];
				if (mimetype) {
					html += " type='" + mimetype + "'";
				}
				html += ">" + value + "</a>";
				if (mimetype && mimetype.lastIndexOf('image/', 0) === 0) {
					html += "<br><img src='" + value + "' width='300' class='detail_preview'>";
				}
			}
			else {
				html += value;
			}
			html += "</td></tr>";
		}
	}
	html += "</table></td>";
	html += "</tr>";

	html += "</table>";

	document.getElementById("ckanResource").innerHTML = html;
	showCkanResourcePane();

	$("#linkReturnToDetail").click(function() {showCkanDetailPane();});
}

// SIP4D_ZIP の初回取得とバックグラウンド処理の登録
function startImport(data, resourceId, ftpuser, ftppassword, callback) {

	// リソースを検索
	var resource = null;
	for (var i in data.resources) {
		if (data.resources[i].id == resourceId) {
			resource = data.resources[i];
			break;
		}
	}

	// SIP4D_ZIP の場合
	var dialog = $('body');
	if (resource &&  /^ *(SIP4D|SIP4D *ZIP|SIP4D_ZIP|SIP4D-ZIP|SIP4D-IMAGE|SIP4D-ZIP-MAP) *$/.test(resource.format.toUpperCase())) {
		dialog.mask("<%=lang.__("Now saving..")%>");
		jQuery.ajax(SaigaiTask.contextPath+"/admin/geojsonimportInfo/startImport", {
			headers: {"X-CSRF-Token":'${cookie.JSESSIONID.value}'},
			type: "post",
			dataType: "json",
			data: {
				resourceid: resourceId,
				ftpuser: ftpuser,
				ftppassword: ftppassword,
				menuinfoid: SaigaiTask.Page ? SaigaiTask.Page.menuInfo.id : $('#' + ClearingHouseMenuInfoIdElm).val(),
				format: resource.format,
				layerid: Ckan_layerId,
				layeropacity: $('#layeropacity').val()
			},
			success: function(data, textStatus, jqXHR) {
				dialog.unmask();
				setTimeout(function(){ // マスク表示解除がラグがあるため500ms遅延させる
					if (data.success) {
						alert('<%=lang.__("Saved")%>');
						if (callback)
							callback(data);
					}
					else {
						alert(data.error);
						if (callback)
							callback(data);
					}
				}, 500);
			},
			error: function(jqXHR, status, errorThrown) {
				dialog.unmask();
				setTimeout(function(){ // マスク表示解除がラグがあるため500ms遅延させる
					alert('<%=lang.__("not saved")%>');
					if (callback)
						callback();
				}, 500);
			}
		});
	}

	// SIP4D_ZIP 以外
	else if (ftpuser && ftppassword) {
		dialog.mask("<%=lang.__("Now saving..")%>");
		jQuery.ajax(SaigaiTask.contextPath+"/admin/geojsonimportInfo/setFtpUserPassword", {
			headers: {"X-CSRF-Token":'${cookie.JSESSIONID.value}'},
			type: "post",
			data: {
				resourceid: resourceId,
				ftpuser: ftpuser,
				ftppassword: ftppassword
			},
			success: function(data, textStatus, jqXHR) {
				dialog.unmask();
				setTimeout(function(){ // マスク表示解除がラグがあるため500ms遅延させる
					alert('<%=lang.__("Saved")%>');
					geojsonUserPasswd[resourceId] = true;
					if (callback)
						callback();
				}, 500);
			},
			error: function(jqXHR, status, errorThrown) {
				dialog.unmask();
				setTimeout(function(){ // マスク表示解除がラグがあるため500ms遅延させる
					alert('<%=lang.__("not saved")%>');
					if (callback)
						callback();
				}, 500);
			}
		});
		if (callback)
			callback();
	}

	else {
		if (callback)
			callback();
	}

}

// FTPユーザ・パスワード入力のダイアログ表示
function showUserPassewdDialog(data, resourceId, callback, retry) {

	// ユーザ・パスワードは入力済み？
	if (resourceId && !geojsonUserPasswd[resourceId]) {

		// リソースを検索
		var resource = null;
		for (var i in data.resources) {
			if (data.resources[i].id == resourceId) {
				resource = data.resources[i];
				break;
			}
		}

		// FTP？
		if (resource && resource.url.startsWith('ftp')) {

			// ダイアログによるユーザ・パスワード入力
			var showDialog = function() {

				//ダイアログ作成
				if ($('#ftpUserPasswdModalDialog').length == 0) {
					var html =
						　'<div>'
						+ '<table border="0" cellspacing="2" cellpadding="0" style="width:100%;"><tbody>'
						+ '<tr><td>&nbsp;&nbsp;<%=lang.__("FTP user")%></td>'
						+ '<td class="DataTD"><input type="text" id="geojsonFtpUser" class="FormElement ui-widget-content ui-corner-all"><td></tr>'
						+ '<tr><td>&nbsp;&nbsp;<%=lang.__("FTP pw")%></td>'
						+ '<td class="DataTD"><input type="password" id="geojsonFtpPassword" class="FormElement ui-widget-content ui-corner-all" autocomplete="new-password"></td></tr>'
						+ '</tbody></table>'
						+ '<form><table border="0" cellspacing="0" cellpadding="0" style="width:100%;"><tbody>'
						+ '<tr><td colspan="2"><hr class="ui-widget-content" style="margin:1px"></td></tr>'
						+ '<tr calss="Act_Buttons"><td class="EditButton">'
						+ '<a href="javascript:void(0)" id="ftpuserpasswdSave" class="fm-button ui-state-default ui-corner-all fm-button-icon-left"><%=lang.__("Save")%><span class="ui-icon ui-icon-disk"></span></a>'
						+ '<a href="javascript:void(0)" id="ftpuserpasswdCancel" class="fm-button ui-state-default ui-corner-all fm-button-icon-left"><%=lang.__("Cancel")%><span class="ui-icon ui-icon-close"></span></a>'
						+ '</td></tr></tbody></table></form>'
						+ '</div>';

					$.jgrid.createModal(
						{
							themodal:'ftpUserPasswdModalDialog',
							modalhead:'ftpUserPasswdModalDialogHd',
							modalcontent:'ftpUserPasswdModalDialogCnt',
							scrollelm : ''
						},
						html,
						{
							gbox:"#gbox_clearinghousesearch",
							jqModal:true,
							drag: true,
							resize: false,
							caption:'<%=lang.__("FTP user/pw")%>',
							top: 200,
							left: 200,
							width: 340,
							height: 130,
							closeOnEscape: true,
							zIndex: 1100,
							onClose: function() {
//								if (callback)
//									callback();
							}
						},
						'',
						'',
						true
					);

					$('#ftpuserpasswdCancel').click(function(evt) {
						$.jgrid.hideModal($('#ftpUserPasswdModalDialog'));
//						if (callback)
//							callback();
					});

					$('#ftpuserpasswdSave').click(function(evt) {
						var user = $('#geojsonFtpUser').val();
						var password = $('#geojsonFtpPassword').val();
						if (!user || !password) {
							alert('<%=lang._E("There is no value in the required fields!\n Please enter a value.")%>');
							return;
						}
						// jQuery.ajax(SaigaiTask.contextPath+"/admin/geojsonimportInfo/setFtpUserPassword", {
						// 	headers: {"X-CSRF-Token":'${cookie.JSESSIONID.value}'},
						// 	type: "post",
						// 	data: {
						// 		resourceid: resourceId,
						// 		ftpuser: user,
						// 		ftppassword: password
						// 	},
						// 	success: function(data, textStatus, jqXHR) {
						// 		alert('<%=lang.__("Saved")%>');
						// 		geojsonUserPasswd[resourceId] = true;
						// 		$.jgrid.hideModal($('#ftpUserPasswdModalDialog'));
						// 		if (callback)
						// 			callback();
						// 	},
						// 	error: function(jqXHR, status, errorThrown) {
						// 		alert('<%=lang.__("not saved")%>');
						// 		$.jgrid.hideModal($('#ftpUserPasswdModalDialog'));
						// 		if (callback)
						// 			callback();
						// 	}
						// });
						callback(user, password);
						$.jgrid.hideModal($('#ftpUserPasswdModalDialog'));
					});
				}

				//ダイアログの表示
				$.jgrid.viewModal($('#ftpUserPasswdModalDialog'),　{
					modal:　true
				});
				$('#ftpUserPasswdModalDialog').focus();
			};

			// 認証エラーの場合
			if (retry) {
				showDialog();
				return;
			}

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
						callback(data.user, data.password);
					else
						showDialog();
				},
				error: function(jqXHR, status, errorThrown) {
					showDialog();
				}
			});
			return;
		}
	}
	if (callback)
		callback();
}

// WMS 認証チェック
function wmsAuthorize(data, apikey, callback) {
	var resourceId = $(".radioResource:checked").val();
	var url = null;
	for (var i = 0; i < data.resources.length; i++) {
		if (data.resources[i].id == resourceId) {
			if (/^ *(OGC *WMS|WMS) *$/.test(data.resources[i].format.toUpperCase())) {
				url = data.resources[i].url
				break;
			}
			// WMS 以外は認証不要
			else {
				callback(0);
				return;
			}
		}
	}

	$.ajax({
		type: "POST",
		url: SaigaiTask.contextPath + '/admin/outermapInfo/wmsauthcheck',
		headers: {"X-CSRF-Token":'${cookie.JSESSIONID.value}'},
		dataType: "json",
		data: {
			"wmsCapsUrl": url,
			"apiKey": apikey
		},
		success: function(data) {
			callback(data.code);
		},
		error: function(jqXHR, status, errorThrown) {
			callback(-1);
		}
	});
}

// WMS APIキー入力のダイアログ表示
function showWmsApiKeyDialog(data, apikey, callback, recurse) {

	// WMS サーバの認証チェック
	wmsAuthorize(data, apikey, function (code) {

		// 認証不要
		if (code == 0) {
			callback('');
		}

		// 認証成功
		else if (code == 200) {
			callback(apikey);
		}

		// 認証失敗またはAPIキー未入力
		else if (code == 401 || code == 403) {

			//ダイアログ作成
			if ($('#wmsAuthDialog').length == 0) {
				var html =
					　'<div>'
					+ '<table border="0" cellspacing="2" cellpadding="0" style="width:100%;"><tbody>'
					+ '<tr><td colspan="2">&nbsp;&nbsp;'
					+ (code == 403 ? '<%=lang.__("Authentication needed. Input API key.")%>' : '<%=lang.__("Invalid API key.")%>')
					+ '</td></tr>'
					+ '<tr><td>&nbsp;&nbsp;<%=lang.__("API key")%></td>'
					+ '<td class="DataTD"><input type="text" id="wmsApiKey" class="FormElement ui-widget-content ui-corner-all" style="width:24em;"><td></tr>'
					+ '</tbody></table>'
					+ '<form><table border="0" cellspacing="0" cellpadding="0" style="width:100%;"><tbody>'
					+ '<tr><td colspan="2"><hr class="ui-widget-content" style="margin:1px"></td></tr>'
					+ '<tr calss="Act_Buttons"><td class="EditButton">'
					+ '<a href="javascript:void(0)" id="wmsApikeySave" class="fm-button ui-state-default ui-corner-all fm-button-icon-left"><%=lang.__("authentication")%><span class="ui-icon ui-icon-disk"></span></a>'
					+ '<a href="javascript:void(0)" id="wmsApikeyCancel" class="fm-button ui-state-default ui-corner-all fm-button-icon-left"><%=lang.__("Cancel")%><span class="ui-icon ui-icon-close"></span></a>'
					+ '</td></tr></tbody></table></form>'
					+ '</div>';

				$.jgrid.createModal(
					{
						themodal:'wmsApiKeyModalDialog',
						modalhead:'wmsApiKeyModalDialogHd',
						modalcontent:'wmsApiKeyModalDialogCnt',
						scrollelm : ''
					},
					html,
					{
						gbox:"#gbox_clearinghousesearch",
						jqModal:true,
						drag: true,
						resize: false,
						caption:'<%=lang.__("Add external map")%>',
						top: 200,
						left: 200,
						width: 340,
						height: 130,
						closeOnEscape: true,
						zIndex: 1100,
						onClose: function() {
						}
					},
					'',
					'',
					true
				);

				// 「キャンセル」ボタン
				$('#wmsApikeyCancel').click(function(evt) {
					$.jgrid.hideModal($('#wmsApiKeyModalDialog'));
				});

				// 「認証」ボタン
				$('#wmsApikeySave').click(function(evt) {
					apikey = $('#wmsApiKey').val();
					if (!apikey) {
						alert('<%=lang._E("There is no value in the required fields!\n Please enter a value.")%>');
						return;
					}
					$.jgrid.hideModal($('#wmsApiKeyModalDialog'));

					// 再度認証チェック
//					if (recurse < 3) {
						showWmsApiKeyDialog(data, apikey, callback, recurse + 1)
//					}
				});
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
			alert('<%=lang.__("Failed to add. No data.")%>');
		}

		// その他のエラー
		else {
			alert('<%=lang.__("Failed to add.")%>');
		}
	});
}
