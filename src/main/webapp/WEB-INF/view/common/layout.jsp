<%/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
%>
<%@include file="/WEB-INF/view/common/jsp_lang.jsp" %>

<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
<script type="text/javascript">if(!!console && !!console.time) console.time("loadHeadTime");</script>
<jsp:include page="/WEB-INF/view/common/head.jsp"></jsp:include>
<c:if test="${0<fn:length(pageDto.includeHeadJSP)}">
	<jsp:include page="${pageDto.includeHeadJSP}"></jsp:include>
</c:if>

<script type="text/javascript" src="${f:url('/js/saigaitask.page.filter.js')}"></script>
<script type="text/javascript">
console.time("layoutTime");
SaigaiTask.PageURL.setInitParams(${pageDto.formJSON});
if(typeof SaigaiTask.Page=="undefined") {
	SaigaiTask.Page = {};
}
Ext.apply(SaigaiTask.Page, {
	trackData: {
		id: "${f:h(pageDto.trackData.id)}",
		starttime: ${empty pageDto.trackData.starttime.time ? 0 : pageDto.trackData.starttime.time},
		endtime: ${empty pageDto.trackData.endtime.time ? 0 : pageDto.trackData.endtime.time}
	},
	menuprocessInfo: {
		id: "${f:h(pageDto.menuprocessInfo.id)}",
		name: "${f:h(pageDto.menuprocessInfo.name)}"
	},
	menutaskInfo: {
		id: "${f:h(pageDto.menutaskInfo.id)}",
		name: "${f:h(pageDto.menutaskInfo.name)}"
	},
	menuInfo: {
		id: "${f:h(pageDto.menuInfo.id)}",
		name: "${f:h(pageDto.menuInfo.name)}"
	},
	localgovInfo: {
		pref: "${f:h(pageDto.localgovInfo.pref)}",
		city: "${f:h(pageDto.localgovInfo.city)}"
	},
	mapmasterInfo: {
		communityid: "${pageDto.mapmasterInfo.communityid}"
	},
	saigaiName: "${f:h(pageDto.saigaiName)}",
	/**
	 * 自分以外のメニューフラグ
	 * @type {Boolean}
	 */
	othermenu: ${f:h(pageDto.othermenu)},
	/**
	 * 全画面表示フラグ
	 * @type {Boolean}
	 */
	fullscreen: ${f:h(pageDto.fullscreen)},
	/**
	 * 訓練モードフラグ
	 * @type {Boolean}
	 */
	training: ${pageDto.trackData!=null && pageDto.trackData.trainingplandataid!=null && pageDto.trackData.trainingplandataid > 0},
	/**
	 * 意思決定支援フラグ
	 * @type {Boolean}
	 */
	decisionsupport: ${f:h(pageDto.isDecisionSupport())},
	
	/**
	 * 公開レイヤの表示/非表示
	 * @type {Boolean} true:公開のみ表示、false:全部
	 */
	pubviewVisible: ${f:h(pageDto.pubviewVisible)},
	/**
	 * 本部権限フラグ
	 * @type {Boolean}
	 */
	headoffice: ${f:h(loginDataDto.headoffice)}

});
$(function(){

	//FIXME!
	//IE9でjQueryのdialogが正常に表示できず、クローズすらできない

	// URL表示の実装
	$("#url-button").on('click' ,function(){
		// URL表示用テキスト
		var text = $("<input type='text' style='width: 100%;' value='"+SaigaiTask.PageURL.getUrl()+"' readonly/>");
		// ダイアログ表示
		var div = $("<div style='text-align:center;'>");
		text.appendTo(div);
		// URLクリップボードコピー機能
		var copyBtn = $('<br/><br/><input type="button" name="copyurl" value="<%=lang.__("Copy to clipboard")%>"/>')
		var copytext = text.val();
		var onsuccess = function() {
			copyBtn.val("<%=lang.__("Copy to clipboard<!--2-->")%>");
		};
		var onerror = function() {
			alert(lang.__("Could not copy to clipboard due to browser restrictions."));
		};
		copyBtn.click(function() {
			// Clipboard API
			if(navigator.clipboard) {
				// Firefoxはパーミッション不要なため先にコピー実行
				// Chrome/Edgeもアクティブタブであれば書き込みは許可不要
				navigator.clipboard.writeText(copytext).then(() => {
					onsuccess();
				}, () => {
					onerror(); // 何らかエラー時
				});
			}
			else {
				// Clipboard API 非対応
				onerror();
			}
		});
		copyBtn.appendTo(div);
		div.dialog({
			title: "<%=lang.__("URL display")%>",
			modal: true
		});
	});

	$("a#menubox").click(function(event) {
		var url = SaigaiTask.PageURL.getUrl();
		//alert(url);
		url = encodeURIComponent(url);

	    $.ajax({
	        type: "GET",
	        async: false,
	        url: "seturl",
	        data: "url="+url,
	        success: function(){}
	    });

	});
});

/** ボタンの無効化
 * @param id		無効化するボタンのID
 * @param mode		無効化するアクションの種類（定数で定義）
 * */
var BUTTON_MODE_ONCLICK = 0;
var BUTTON_MODE_CLICK = 1;
function disableButton(id, mode){
	//ボタンの無効化
	$(id).addClass("lgray");
	$(id).removeClass("blue");

	//モードによって無効化するアクションを変更する
	switch(mode){
		case this.BUTTON_MODE_ONCLICK:
			$(id).removeAttr('onclick');
			break;
		case this.BUTTON_MODE_CLICK:
			$(id).off('click');
			break;
		default:
			break;
	}
}

//一括変更ダイアログ表示
function slimerDialog(){

	// 時間指定中なら一括変更禁止とする
	if(!!SaigaiTask.PageURL.getTime()) {
		alert("<%=lang.__("Can't change all during time set.")%>");
		return;
	}

	if(SaigaiTask.Edit.proceed) {
		alert("<%=lang._E("Bulk change in processing. \n Wait for completion.")%>");
		return;
	}
	var slimerDialog = $("#slimer-dialog");
	if (slimerDialog.length == 0)
		alert("<%=lang.__("In this page, you can not change in a batch.")%>");
	slimerDialog.dialog({
		title: "<%=lang.__("Bulk change")%>",
		minWidth: 400,
		maxHeight: 500,
		modal: true
	});
}

//CSVファイル出力
function csvDialog(){
	var csvDialog = $("#csv-dialog");
	if (csvDialog.length == 0)
		alert("<%=lang.__("In this page, you can not output CSV.")%>");
	csvDialog.dialog({
		title: "<%=lang.__("CSV output")%>",
		minWidth: 450,
		maxHeight: 500,
		modal: true
	});
	SaigaiTask.Page.csvDialog = csvDialog;
}
//PDFファイル出力
function pdfDialog(){
	var pdfDialog = $("#pdf-dialog");
	if (pdfDialog.length == 0)
		alert("<%=lang.__("In this page, you can not output PDF.")%>");
	pdfDialog.dialog({
		title: "<%=lang.__("PDF output")%>",
		minWidth: 450,
		maxHeight: 500,
		modal: true
	});
	SaigaiTask.Page.pdfDialog = pdfDialog;
}
//変更反映ボタン 2018.12.01 高度化
function saveData_slimerDialog() {
	// 一括変更ボタンはこのページでは使えない
	saveData();
}
//保存
function saveData(){
	var saveDialog = $("#save-dialog");
	if (saveDialog.length == 0)
		alert("<%=lang.__("In this page, you can not save.")%>");
	saveDialog.dialog({
		title: "<%=lang.__("Save")%>",
		minWidth: 450,
		maxHeight: 500,
		modal: true
	});
	SaigaiTask.Page.saveDialog = saveDialog;
}
//履歴表示
function showHistory(){
	var historyDialog = $("#history-dialog");
	if (historyDialog.length == 0)
		alert("<%=lang.__("In this page, you can not indicate history.")%>");
	historyDialog.dialog({
		title: "<%=lang.__("History display")%>",
		minWidth: 450,
		maxHeight: 500,
		modal: true
	});
	SaigaiTask.Page.historyDialog = historyDialog;
}

function openManualWindow(url) {
	if(url!=null) {
		var params = [];
		var dx = screen.width;
		var dy = screen.height;
		var width = Math.min(dx/2, 500); // 画面サイズの半分の幅（MAX500px）
		var height = dy; // 高さ100%
		// サイズ
		params.push("width="+width);
		params.push("height="+height);
		// 表示位置 右上寄せ
		// Chrome は left,topの位置指定ができないため、左上になる.
		params.push("left="+(dx-width));
		params.push("screenX="+(dx-width));
		params.push("top="+(dy-height));
		params.push("screenY="+(dy-height));
		// その他
		params.push("menubar=no");
		params.push("toolbar=no");
		params.push("scrollbars=yes");
		console.log(params.join(","));
		window.open(url, "manual", params.join(","));
	}
	return false;
}

//情報発信
function sendData() {
	// Thickbox のiframeにはパラメータは使えない
	var urlNoQuery = "${f:url('/sendInformation/')}${pageDto.menuInfo.id}/";
	if(SaigaiTask.PageURL.params.conditionValue!=null)
		urlNoQuery += encodeURIComponent(SaigaiTask.PageURL.params.conditionValue)+"/";
	var tbParam = "?TB_iframe&width=800&height=450";
	var ref = urlNoQuery+tbParam;
	tb_show('', ref, null);
}

/**
 * 被災者推計ボタン
 * 最大化機能をベースに別ウインドウで表示する
 */
function decisionSupport(){
	// 被災者推計ページでの演算実行処理
	if(SaigaiTask.PageURL.initParams.decisionsupport){
		var decisionURL = "${f:url('/page/decisionsupport')}";
		// 地震リストを取得する
		SaigaiTask.Page.decisionSupport.getEarthQuakeLayer(decisionURL, '${cookie.JSESSIONID.value}', '${pageDto.menuInfo.id}')
		.done(function(divs){
			var me = divs;
			divs.dialog({
				title: "<%=lang.__("Sum up victims.")%>",
				modal: true,
				width : 460,
				height : 330,
				buttons:
					[{
						 text:"<%=lang.__("Execution")%>",
						 click:function(){
							$(".ui-dialog-buttonpane button:contains('<%=lang.__("Execution")%>')").button("disable");
							var layerid = $("input[name=earthQuakeLayers]:checked").val();
							if(layerid == null){
								if(!window.confirm('<%=lang.__("Not to execute calculation of the number of persons difficult to go back home due to no configurations of quake layer.")%>')){
									$(".ui-dialog-buttonpane button:contains('<%=lang.__("Execution")%>')").button("enable");
									return;
								}else{
									layerid = "";
								}
							}
							var decisionText = $("<p>").attr({"id":"decisionText"}).html("<%=lang.__("Analyzing in process. Please wait.")%>").appendTo(divs);
							// ロック処理
							$.when(SaigaiTask.Page.decisionSupport.doLock(decisionURL, true))
							.then(function(){
								return SaigaiTask.Page.decisionSupport.calculation(decisionURL, '${cookie.JSESSIONID.value}', layerid)
							}).done(function(data){
								if(data != null){
									// エラー表示
									if('error' in data){
										var errArr = data.error;
										if(errArr.length == 0){
											$("#decisionText").html("<%=lang.__("Calculation completed!")%>");
											me.dialog("close");
										}
										for(var i = 0; i < errArr.length; i++){
											$("<p>").css({"color":"#FF0000"}).html(errArr[i].msg).appendTo(me);
										}
										decisionText.html("<%=lang.__("Calculation completed!<!--2-->")%>");
										$("#dialog_message").html("");
									}
								}
								if(SaigaiTask.Page.decisionSupport.mode == "map"){
									// 地図モード
									SaigaiTask.Page.decisionSupport.displayDecisionLayer("${f:url('/page/decisionsupport')}", '${cookie.JSESSIONID.value}');
								}else{
									// リストモード
									SaigaiTask.PageURL.reloadContent();
								}
								SaigaiTask.Page.decisionSupport.doLock(decisionURL, false);
							}).fail(function(){
								$("#decisionText").html("<%=lang.__("Failed to calculate!")%>");
							}).always(function(){
								//me.dialog("close");
							});
						 }
					 },
					 {
						 text:"<%=lang.__("Cancel<!--2-->")%>",
						 click:function(){
							 console.log("<%=lang.__("Canceled.")%>");
							 $(this).dialog("close");
						 }
					}]
			});
			divs.dialog("open");
		}).fail(function(){
		});
	}
	// 被災者推計ボタン処理
	else{
		window.open(SaigaiTask.PageURL.getUrl({fullscreen: true, decisionsupport: true}), 'SaigaiTaskFullscreen');
	}
}

/**
 * レイヤ単位のデータ出力機能（eコミマップ機能利用）
 */
function openLayerReportDialog() {
	alert("<%=lang.__("Output data on a list page.")%>");
}

/**
 * 最終更新日の表示を変更します.
 * @param {String} text 表示文字列
 */
SaigaiTask.setUpdateTime = function(text) {
	if (text != null && text != "") {
		$("#updateTime").show();
	}
	else {
		$("#updateTime").hide();
	}
	$("#updateTime span").text(text);
};

function addFigure(str) {
	var num = new String(str).replace(/,/g, "");
	while(num != (num = num.replace(/^(-?\d+)(\d{3})/, "$1,$2")));
	return num;
}

function maskBeforeUnload(event) {
	// ダウンロード中の場合はマスクしない
	if(SaigaiTask.PageURL.isDownload)
		return;

	$('#content').mask("Loading...");
	$('#content .loadmask').on("click", unmaskContent);
}

function unmaskContent() {
	if($('div').hasClass('loadmask')) {
		$('#content').unmask();
	}
}

// 2018.12.01 高度化
var isChange = 0; // カレンダーダイアログで変更があった場合１
function dispCalendar() {
	$('#datepicker').datepicker();
	$('#datepicker').datepicker('show');
}

$(function() {
	// ※iOSはbeforeunloadが使えないため、確認ダイアログは出せない
	$(window).on("beforeunload", maskBeforeUnload);
<c:if test="${pagetype=='list'}">
	// 2018.12.01 高度化
	// 日時入力
	input = $('#datepicker');
	//var time = "${pageDto.updateTime}";
	//var dateNow = new Date();
	//document.getElementById("datepicker").value = dateNow;
	//input.change(function() {
	//	var datetime = input.val();
	//	document.getElementById("datepicker").value = datetime;
	//});
	var init = false;
	var initDatetimepicker = function() {
		if(!init) {
			init = true;
			// @see http://trentrichardson.com/examples/timepicker/
			//var datetime = input.val();
			var datetime = new Date();
			var d = new Date(datetime);
			d.setMilliseconds(0); // ミリ秒は切り落とし
			input.datetimepicker({
				controlType: 'select',
				oneLine: true,
				timeFormat : 'HH:mm',
				dateFormat : 'yy/mm/dd',
				//defaultDate: datetime,
				parse: 'loose', // default strict
				showButtonPanel: true,
				onClose:  function (date) {
					if( isChange == 1 ) {
						if (!confirm("<%=lang.__("update?")%>") ) return;

						//for 一括変更
						//slimerDto = JSON.parse('${fal:json(slimerDto)}');
						// リロード時に前回の一括変更ダイアログがあった場合は破棄する
						if(!!window.slimers) {
							for(var idx in window.slimers) {
								var slimer = window.slimers[idx];
								slimer.destroy();
							}
						}
						//一括変更の初期化
						window.slimers = [];
						if(!!slimerDto.slimerInfos) {
							var first = true;
							for(var idx in slimerDto.slimerInfos) {
								var slimerInfo = slimerDto.slimerInfos[idx];
								//// 最終更新日時を取得
								//// 最終更新日時属性IDを持つレイヤ情報を検索
								//var layerInfo = null;
								//var ecommap = map.ecommaps[0];
								//var layerInfos = ecommap.getLayerInfosByTypes([SaigaiTask.Map.Layer.Type.LOCAL]);
								//alert(layerInfos);
								//for(var idx in layerInfos) {
								//	layerInfo = layerInfos[idx];
								//	alert(layerInfo.layerId);
								//	if( layerInfo.layerId == SaigaiTask.Edit.slimer.table )
								//		break;
								//}

								if( "${f:h(master.updatecolumn)}" == "" ) {
									alert("<%=lang.__("no update day and time.")%>");
									return;
								}

								var columns = [];
								columns.push({
									field: "${f:h(master.updatecolumn)}",
									dataType: 'DateTime',
									input: input,
									//value: '2018/12/18 17:30:34'
									value: input.val()
								});
								slimerInfo.columns = columns;
								slimer = new SaigaiTask.Edit.Slimer(slimerInfo);
								if(first) {
									first = false;
									SaigaiTask.Edit.slimer = slimer;
									SaigaiTask.Edit.slimer.dialog.attr("id", "slimer-dialog");
									SaigaiTask.Edit.slimer.isForce = true;
									SaigaiTask.Edit.slimer.dialog.bind("slimersuccess", function(ev) {
										//リストの更新
										var cs = currentSort;
										if (cs=='') cs = '-1';
										reloadContent("list/list/${listForm.menutaskid}/${listForm.menuid}/"+cs);
									});
								}
								window.slimers.push(slimer);
							}
						}

						isChange = 0; // ※フラグ消す
						slimer.slimerEdit();

						// 一括変更対象を設定
						//var targetIds = [];
						//targetIds.push( "attr8" );
						//slimer.targetIds = targetIds;
						// ダイアログを表示
						//slimer.dialog.dialog({
						//	title: lang.__("Bulk change"),
						//	minWidth: 400,
						//	maxHeight: 500,
						//	modal: true
						//});
					}
				},
				onSelect: function(d,i){
					if(d !== i.lastVal){
						//$(this).change();
						isChange = 1;
					}
				}
			});
		}
	};
	initDatetimepicker();
</c:if>
});

function searchData(form) {

	var url = "${f:url('/page/list/search')}/${listForm.menutaskid}/${listForm.menuid}/${listForm.pagetype}";
	// 送信データを生成
	var data = {
		saveDatas: []
	};
	
	// フォームがあれば、saveDatasに検索条件を追加
	// 　〃　がなければ、空の配列のままに（全件検索）
	if(!!form) {
		for (var i = 0; i < form.length; i++) {
        	var elem = form.elements[i];
        	if (typeof elem.name !== "undefined") {
        		if (!SaigaiTask.Detail.checkDetailData(elem.className, elem.value)) return false;

        		var ids = elem.name.split(":");
	        	if (elem.type=="checkbox" && !elem.checked) continue;
	        	if (elem.type=="radio" && !elem.checked) continue;
	        	if (ids.length == 4) {
	    			data.saveDatas.push({
	    				id: elem.name,
	    				value: elem.value
	    			});
	        	}
        	}
    	}
    }
   
	if($("#mainTableDiv").get(0))
		$('#mainTableContent').mask("Loading...");
	else
		$('#content').mask("Loading...");
	// 時間パラメータの付与
	var time = SaigaiTask.PageURL.getTime();
	if(!!time) {
		var iso8601Time = time.toISOString();
		// eコミマップ対応で、タイムゾーン分プラスする（getTimezonOffset が 負数-540 となるので実際には除算で足す）
		if(SaigaiTask.PageURL.CONFIG_SHIFT_TIMEZONE_OFFSET) {
			iso8601Time = new Date(time - time.getTimezoneOffset()*60*1000).toISOString();
		}
		url += "?time="+iso8601Time;
	}
	// 変更登録
	$.ajax({
		dataType: "json",
		type: "POST",
		cache: false,
		url: url,
		data: SaigaiTask.Edit.toSAStrutsParam(data),
		success: function(msg) {
			$('#search-dialog').dialog("close");
			$("#filter-gray-ck-div").css("display", "inline");

			reloadlist(msg);
		},
		error: function(XMLHttpRequest, textStatus, errorThrown) {
			//TODO:エラー処理
			alert("error : <%=lang.__("Search failed")%>");
			$('#content').unmask();
		}
	});
}

function searchAllData(form) {
	if ("${pagetype}" == 'list') {	// リスト画面の場合
		// 検索ダイアログを開いていれば、フォームをリセットして、再検索
		if (!!form) {
			form.reset();
			$('input:checkbox').removeAttr('checked');
			$('input:radio').removeAttr('checked');
		}
		searchData(form);
		// フィルターの選択を解除する
		delete SaigaiTask.PageURL.params.conditionValue;
	} else {						// 地図画面の場合
		// フィルタの条件変更のダイアログのチェックを「解除」に変更して、再検索
		$("#select-filter-0", SaigaiTask.Page.filter.filterDialog).prop('checked', true);
		SaigaiTask.Page.filter.search();
		// フィルターの選択を解除する
		delete SaigaiTask.PageURL.params.conditionValue;
	}
}

function undoFeature() {
	if (!confirm("操作を戻しますか？戻した情報は元に戻せません。"))
		return false;
	
	var url = "${f:url('/page/undo')}/${pagetype}/${pageDto.menuInfo.id}";
	$.ajax({
		dataType: "json",
		type: "POST",
		cache: false,
		url: url,
		//data: SaigaiTask.Edit.toSAStrutsParam(data),
		success: function(ret) {

			if (ret.result == 'success') {
				reloadlist();
			}
			else {
				alert(ret.message);
			}
		},
		error: function(XMLHttpRequest, textStatus, errorThrown) {
			alert("error");
		}
	});
}

</script>
<script type="text/javascript">console.timeEnd("loadHeadTime");console.time("loadBodyTime");</script>
</head>
<body style="overflow: hidden;">
	<c:if test="${pageDto.contentOnly == false }">
	<div id="header" class="ui-layout-north" style="padding:0px; border: 1px solid #BBB;overflow:visible; ${pageDto.fullscreen ? 'display:none;':''}">
		<%--
		 --%>
		<jsp:include page="/WEB-INF/view/common/header.jsp" />
		<jsp:include page="/WEB-INF/view/common/tab.jsp" />
	</div>
	<div id="menu" class="ui-layout-west" style="visibility: hidden;">
		<jsp:include page="/WEB-INF/view/common/menu.jsp" />
	</div>
	</c:if>

	<div id="content" class="ui-layout-center" style="visibility: hidden; overflow: hidden;">
		<script type="text/javascript">
		SaigaiTask.Layout.init({
			initAll: false
		});
		SaigaiTask.Layout.initBodyLayout();
		</script>
		<%-- リスト画面＞詳細画面＞地図で表示される地図には住所検索ツールボックスを表示する --%>
		<c:set var="showMapSearch" value="${pagetype=='map' && mapForm.drawGeometry}"/>
		<c:if test="${pageDto.contentOnly == false  || showMapSearch}">
		<div id="content_head" class="ui-layout-north" style="visibility: hidden;">
		</c:if>
		<c:if test="${pageDto.contentOnly == false}">
			<c:if test="${pageDto.menuInfo.helphref!=null && pageDto.menuInfo.helphref!=''}">
			<div class="toolbox_box">
				<a href="#" onclick="javascript:openManualWindow('${f:h(pageDto.menuInfo.helphref)}')" class="btn_icon blue" style="">&#x2753;</a>
				<br style="clear:both;">
				<span><%=lang.__("Tool_Help")%></span>
			</div>
			</c:if>
			<c:if test="${pageDto.menuInfo.helphref==null || pageDto.menuInfo.helphref==''}">
			<div class="toolbox_box">
				<a href="#" onclick="javascript:openManualWindow('${f:h(pageDto.menuInfo.helphref)}')" class="btn_icon gray" style="">&#x2753;</a>
				<br style="clear:both;">
				<span><%=lang.__("Tool_Help")%></span>
			</div>
			</c:if>
			<div class="toolbox_box"> <%-- 2018.12.01 高度化 --%>
				<a href="#" onclick="tasklistDialog.dialog({title: '<%=lang.__("Task list")%>',maxHeight: 500});" class="btn_icon gray" style="">&#x1F4CB;</a>
				<br style="clear:both;">
				<span><%=lang.__("task")%></span>
			</div>
			<c:if test="${(pagetype=='list'||pagetype=='map'||pagetype=='externallist'||pagetype=='postingphoto') && pageDto.othermenu==false}">
			<div class="toolbox_box" id="url-button">
				<a href="#" class="btn_icon blue">&#x1F517;</a>
				<br style="clear:both;">
				<span><%=lang.__("Tool_URL")%></span>
			</div>
			</c:if>
			<c:if test="${(pagetype=='map') && pageDto.othermenu==false}">
			<div class="toolbox_box" id="measure-button">
				<a href="#" class="btn_icon blue">&#x1F4D0;</a>
				<br style="clear:both;">
				<span><%=lang.__("Tool_Measure")%></span>
			</div>
			</c:if>
			<c:if test="${(pagetype=='list') && pageDto.othermenu==false}">
			<div class="toolbox_box">
				<a href="#" class="btn_icon blue">&#x1F4D0;</a>
				<br style="clear:both;">
				<span><%=lang.__("Tool_Measure")%></span>
			</div>
			</c:if>
			<c:if test="${(pagetype=='list'||pagetype=='map'||pagetype=='externallist')}">
			<div class="toolbox_box" id="timeslider-button" onclick="SaigaiTask.Page.timeslider.show();" style="cursor: pointer;">
				<a href="#" class="btn_icon blue">🕒</a>
				<br style="clear:both;">
				<span><%=lang.__("History")%></span>
			</div>
			</c:if>
			<c:if test="${(pagetype=='list'||pagetype=='map'||pagetype=='postingphotomap')}">
			<div class="toolbox_box" id="print-button" onclick="pdfDialog();" style="cursor: pointer;">
				<a href="#" class="btn_icon blue">🖨</a>
				<br style="clear:both;">
				<span><%=lang.__("Print")%></span>
			</div>
			</c:if>
			<c:if test="${(pagetype=='list')}">
			<div class="toolbox_box" id="csv-button" onclick="openLayerReportDialog();" style="cursor: pointer;">
				<a href="#" class="btn_icon blue">📄</a>
				<br style="clear:both;">
				<span><%=lang.__("CSV")%></span>
			</div>
			</c:if>
			<c:if test="${(pagetype=='list' || pagetype=='map')}">
			<div class="toolbox_box" id="undo-button" onclick="undoFeature();" style="cursor: pointer;">
				<a href="#" class="btn_icon blue">⬅️</a>
				<br style="clear:both;">
				<span><%=lang.__("Undo")%></span>
			</div>
			</c:if>
		</c:if>
		<c:if test="${pageDto.contentOnly == false  || showMapSearch}">
			<c:if test="${(pagetype=='map')}">
			<div class="toolbox_box" id="search-text">
				<input name="searchtext" placeholder="<%= lang.__("Search keyword, UTM")%>"/>
			</div>
			</c:if>
			<c:if test="${(pagetype=='list' || pagetype=='map')}">
			<div class="toolbox_box" id="search-button" onclick="openSearchDialog();" style="cursor: pointer;">
				<a href="#" class="btn_icon blue">🔍</a>
				<br style="clear:both;">
				<span><%=lang.__("Search")%></span>
			</div>
			</c:if>
		</c:if>
		<c:if test="${pageDto.contentOnly == false}">
			<div class="toolbox_box" style="width:20px;"></div><!-- margin -->
			<c:if test = "${!pageDto.menuInfo.multidisp}">
			<div style="float:left;"><!-- float left div -->
			<span style="color:black;display:none;" id="data-num">[${count} <%=lang.__("Items")%>]</span>
			<span id="externallistselect-container" style="color:black; margin-right:20px;"></span>
			</div>
			</c:if>
			<ul class="buttons">
			<c:if test="${pageDto.menuInfo.menutypeid==Menutype.OBSERVE}">
					<li><a href="#" class="btn blue" id="tele-button"><%=lang.__("On the hour every hour")%></a></li>
			</c:if>
			</ul>
			<c:if test="${pagetype=='list'||pagetype=='map'||pagetype=='history'||pagetype=='postingphoto'}">
			<div id="filter-gray-ck-div" style="display:none;/*初期非表示*/">
				<span><%=lang.__("Filter")%>: <span id="filter-name"></span><span id="filter-num"></span></span>&nbsp;<input type="button" value="<%=lang.__("Change conditions")%>" id="filter-switch-btn" onclick="SaigaiTask.Page.filter.showDialog();"/><span id="search-text" style="font-weight:bold;background:none;background-color:yellow;color:#222;">${f:h(searchText) }</span><input type=button value="×" onclick="searchAllData(this.form);" />
				&nbsp;
				<input type="checkbox" id="filter-gray-ck" checked><label for="filter-gray-ck"><%=lang.__("Filter results in gray color")%></label>
			</div>
			<%--
			途中まで作ったけど、保留となった。
			<!-- 管理画面の検索条件設定ダイアログを表示する -->
<!--			<a href="#" class="btn blue" id="filter-button">検索</a> -->
			 --%>
			</c:if>
			<c:if test = "${!pageDto.menuInfo.multidisp}">
			<div id="externallistselect-container"></div>
			</c:if>
		</c:if>
		</div>
		<script type="text/javascript">
		$("#content_head").css("visibility", "visible");
		btn.init(); // コンテンツヘッダのボタンを先に初期化する
		</script>
		<div id="content_main" class="ui-layout-center" style="visibility: hidden;">
			<tiles:insertAttribute name="content" />
		</div>
		<c:if test="${pageDto.contentOnly == false }">
			<c:if test="${0<fn:length(bbuttonItems) || pageDto.enableFullscreen}"><%-- ボタンがなければフッター非表示 --%>
			<div id="content_footer" class="ui-layout-south" style="visibility: hidden; padding:5px;"><jsp:include page="/WEB-INF/view/common/footer.jsp" /></div>
			</c:if>
		</c:if>
		<script type="text/javascript">
		SaigaiTask.Layout.body.on("oninitcontentlayout", function() {
			$("#content_footer").css("visibility", "visible");
		});
		SaigaiTask.Layout.initContentLayout();
		SaigaiTask.Layout.completeLayout();
		</script>
	</div>
	<script type="text/javascript">console.timeEnd("loadBodyTime");</script>
</body>
</html>
