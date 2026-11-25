<%/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
%>
<%
	/* Copyright (c) 2013 National Research Institute for Earth Science and * Disaster Prevention (NIED). * This code is licensed under the GPL version 3 license, available at the root * application directory. */
%>
<%@page import="jp.ecom_plat.saigaitask.dto.LoginDataDto" %>
<%@ page import="jp.ecom_plat.map.util.FormUtils" %>
<%@include file="/WEB-INF/view/common/jsp_lang.jsp" %>
<script type="text/javascript">
$(function() {
	$("#header").css("z-index", "100");
	// メニューウィザードから追加したメニュータスクの右クリックによる削除処理
	// 災害起動時でなければ何もしない
	<c:if test="${loginDataDto.trackdataid > 0 && loginDataDto.ediable==true && loginDataDto.usual==false}">
    $.contextMenu({
        selector: '.from-templatemenu',
        callback: function(key, options, e) {
            var basetext = $(this).attr("onclick");
            var menutaskinfoid = basetext.match(/(\(\d+\))/)[0].match(/(\d+)/)[0];
			var afterDeleteMoveToTop = $(this).hasClass("select");

			if(confirm("<%=lang.__("Do you want to delete a menu?")%>")){
				var data = {
					"targetmenutaskinfoid" : menutaskinfoid
				};
				//メッセージの送信
				var bodyDialog = $("body"); // dialog全体の要素
				bodyDialog.mask("<%=lang.__("Now deleting..")%>");
				$.ajax({
					url : "${f:url('/menuwizard/deletemenu/')}",
					type : "POST",
					dataType : "json",
					data : data,
					contentType: "application/x-www-form-urlencoded; charset=UTF-8",
					success : function(data, dataType){
						bodyDialog.unmask();
						alert(data.message);
						if(data.message === '<%=lang.__("Menu deleted from additional information tag.")%>'){
							if(afterDeleteMoveToTop){
								location.href = "${f:url('/page')}"
							}else{
								location.reload();
							}
						}
					},
					error: function(XMLHttpRequest, textStatus, errorThrown) {
						bodyDialog.unmask();
						//TODO:エラー処理
						alert("error : "+textStatus);
					}
				});
			}
        },
        items: {
            "delete": {name: "<%=lang.__("Delete")%>", icon: "delete", accesskey: "d"}
        }
    });
	</c:if>
});
function openMobileQR() {
	var url = "${f:url('/admin/mobileqrcodeInfo/qrcodelist')}";
	var mobileqrWindow = window.open(url, 'mobileqr', 'width=350, height=600, menubar=no, toolbar=no, scrollbars=yes');
    // すでに開いていた場合に最前面に持ってくる
    mobileqrWindow.focus();
}
function openEcommap() {
	var cid = "${pageDto.trackData.id}" == 0 ? "${pageDto.mapmasterInfo.communityid}" : "${pageDto.trackData.trackmapInfo.communityid}";
	var gid = "${pageDto.trackData.id}" == 0 ? "${pageDto.mapmasterInfo.mapgroupid}" : "${pageDto.trackData.trackmapInfo.mapgroupid}";
	var mapid = "${pageDto.trackData.id}" == 0 ? "${pageDto.mapmasterInfo.mapid}" : "${pageDto.trackData.trackmapInfo.mapid}";
	var url = "${pageDto.ecommapURL}map/map/?cid="+cid+"&gid="+gid+"&mid="+mapid;
	var childWin = window.open(url, 'ecommap');
	childWin.focus();
}
</script>

<div id="header_jsp">
<div id="${(pageDto.usual || pageDto.trackData==null?'global_header_hei':(pageDto.trackData.trainingplandataid==null)?'global_header':'global_header_tr') }">
	<div id="global_header_title" class="shadow global_header_title" style="float: left;">
		${f:h(siteName)}
	</div>
	<c:if test="${! empty version}">
	<div style="float: left;">
		<span style="display:block; text-align:center; height:23px; line-height:23px; color:#FFF; foNt-size:16px; font-weight:bold; text-indent:0; padding: 4px 3px 3px 3px;">Ver ${f:h(version)}</span>
	</div>
	</c:if>
	<div id="globalnav" style="float: right;">
		<ul>
		<li id="user_header" class="hasmenu">
			<a href="#"><span class="arrow menu_arrow">${f:h(pageDto.loginName)}</span></a>
			<ul class="log_menu" style="display: none; right: 0;">
<%--
				<li><a href="${f:url('/menu/show')}">メニュー</a></li>
--%>

				<li class="hasmenu" ><a href="#"><%=lang.__("Settings")%></a>
					<ul class="sub_menu"  >
						<c:if test="${loginDataDto.admin }">
							<li><a href="${f:url('/admin/mainFrame')}" target="admin"><%=lang.__("Update")%></a></li>
						</c:if>
						<c:if test="${loginDataDto.trackdataid > 0 && loginDataDto.ediable==true && loginDataDto.usual==false}">
							<c:if test="${loginDataDto.groupInfo.headoffice == true }">
								<li><a href="javascript:showMenuwizard();"><%=lang.__("Wizard")%></a></li>
							</c:if>
						</c:if>
						<li><a href="javascript:openMobileQR();"><%=lang.__("application authorized QR")%></a></li>
					</ul>
				</li>
				<li><a href="javascript:showStatusmonitor();"><%=lang.__("Status monitor")%></a></li>


<c:if test="${pageDto.mapVisible == '1'}">
				<li><a href="#"  onclick="switchMapVisible();"><%=lang.__("Hide map")%></a></li>
</c:if>
<c:if test="${pageDto.mapVisible == '0'}">
		   		<li><a href="#" onclick="switchMapVisible();"><%=lang.__("Map display")%></a></li>
</c:if>
				<li><a href="#" onclick="openEcommap();"><%=lang.__("e-Com map")%></a></li>
<c:if test="${!pageDto.pubviewVisible}">
				<li><a href="#" onclick="switchPubview();"><%=lang.__("Feature display (public only)")%></a></li>
</c:if>
<c:if test="${pageDto.pubviewVisible}">
				<li><a href="#" onclick="switchPubview();"><%=lang.__("Feature display (all)")%></a></li>
</c:if>
		   		<li><a href="${f:url('/logout')}"><%=lang.__("Logout")%></a></li>
			</ul>
		</li>
		</ul>
	</div>
<c:if test="${not empty pageDto.movebyOptions}">
	<div id="mvebyedit-div" style="float: right;padding:2px;">
		<button id="movebyedit"style="width:23px; height:23px; background-image:url(${f:url('/images/header/moveby.svg')})" class="ui-icon"></button>
	</div>
	<div id="movebycancel-div" style="float: right;padding:2px;">
		<button id="movebycancel"style="width:23px; height:23px; display:none;" class="ui-icon ui-icon-close"></button>
	</div>
	<div style="float: right;padding:2px;">
		<button id="movebysave"style="width:23px; height:23px; display:none;" class="ui-icon ui-icon-disk"></button>
	</div>
	<div id="moveby" style="float: right; font-size:16px;color:#FFF; padding: 4px 3px 3px 3px; line-height:23px;">
		<span style="height: 23px">${f:h(loginDataDto.moveby)}</span>
	</div>
	<div style="float: right;padding:2px;">
		<select id="movebyname" style="display:none;">
			<c:forEach var="e" varStatus="s" items="${pageDto.movebyOptions}">
				<option value="${e}"<c:if test="${e==loginDataDto.moveby}"> selected</c:if>> ${f:h(e)} </option>
			</c:forEach>
		</select>
	</div>
</c:if>
	<div id="edit" style="float: right;padding:2px;">
		<button id="registeredit"style="width:23px; height:23px;" class="ui-icon ui-icon-pencil"></button>
	</div>
	<div id="cancel" style="float: right;padding:2px;">
		<button id="registercancel"style="width:23px; height:23px; display:none;" class="ui-icon ui-icon-close"></button>
	</div>
	<div id="save" style="float: right;padding:2px;">
		<button id="registersave"style="width:23px; height:23px; display:none;" class="ui-icon ui-icon-disk"></button>
	</div>
	<div id="register" style="float: right; font-size:16px;color:#FFF; padding: 4px 3px 3px 3px; line-height:23px;">
		<span style="height: 23px">${f:h(loginDataDto.registername)}</span>
	</div>
	<div id="save" style="float: right;padding:2px;">
		<input type="text" id="registername" style="display:none;" value = "${f:h(loginDataDto.registername)}"/>
	</div>
	<div style="clear: both;"></div>
</div>
<link rel="stylesheet" type="text/css" href="${f:url('/js/jquery.marquee/css/jquery.marquee.min.css')}">
<link rel="stylesheet" type="text/css" href="${f:url('/css/bbs/badger.css')}" />
<script type="text/javascript" src="${f:url('/js/ui.common.js')}"></script>
<script type="text/javascript" src="${f:url('/js/noty/jquery.noty.js')}"></script>
<script type="text/javascript" src="${f:url('/js/noty/layouts/top.js')}"></script>
<script type="text/javascript" src="${f:url('/js/noty/themes/default.js')}"></script>
<script type="text/javascript" src="${f:url('/js/autoresize.js')}"></script>
<script type="text/javascript" src="${f:url('/js/jquery.marquee/lib/jquery.marquee.min.js')}"></script>
<script type="text/javascript" src="${f:url('/js/jquery-loadmask-0.4/jquery.loadmask.min.js')}"></script>
<script type="text/javascript" src="${f:url('/js/bbs/thread_method.js')}"></script>

<script type="text/javascript">
//テロップ読み込み
var loadtelop = function(){
	$('#telop_msg').load('${f:url('/page/telopdata?')}'+(new Date()).getTime(), null,
		function(responseText, status, XMLHttpRequest) {
			//alert($('#telop_msg').text().length);
			//alert(responseText.length);
			$('#telop_msg').width(responseText.length*20);
			$('#marquee').marquee("resume");
		});
};

//アラーム読み込み
var loadalert = function(){
	jQuery.ajax({
		url: SaigaiTask.contextPath+"/page/newalert",
		cache: false,
		dataType: "json",
		success: function(data) {
			console.log(data);
			var items = data.item;
			for(var idx in items) {
				var item = items[idx];
				//alert("alert.item : "+item.message);

				// URLが含まれていれば自動的にリンクを張る
				item.message = item.message.replace(/(https?:\/\/[\x21-\x7e]+)/gi, "<a href='$1' target='_blank'>$1</a>");

				noty({
					// "\n"文字列をbrタグに変換
					text: item.message.replace(/[\n\r]/g, "<br />"),
					layout: 'top',
					theme: 'defaultTheme',
					type: item.type,
					//modal: true,//アラーム表示時に他の操作をできないようにする
					maxVisible: 5,//最大いくつまで同時に表示させるか
					timeout: item.duration
				});
				//alert(item.message);
				// すでに存在するかどうか
				var notExists = $("#info_alarm_msg #showAlarmDetail_"+item.id).length==0;
				// アラームメッセージ情報を更新する
				if(item.message && notExists==true) {
					var ul = $('#info_alarm_msg').children('ul');
					//ul.prepend('<li>'+item.message+'</li>');
					ul.prepend("<li><a href=\"#\" id=\"showAlarmDetail_"+item.id+"\" >" + item.message + "</a></li>");
				}
			}
		}
	});
	//アラームが追加された後にイベント再設定
	//TODO 読み込みの順番をちゃんと考える必要あり
	setTimeout("showAlarmDetail()",2000);
};

//アラーム詳細表示
var showAlarmDetail = function(){
	$("*[id^=showAlarmDetail]").on("click", function(){
		var idStr = new String($(this).attr("id"));//Stringとして取得する必要あり！
		var id = idStr.substr(idStr.indexOf("_")+1);
		var alarmDetail = $("#alarm_detail");
		//指定したIDのアラーム詳細データ取得
		alarmDetail.load('${f:url('/page/alarmdetail?')}'+"id="+id);
		//ダイアログ表示
		alarmDetail.dialog({
			title: "<%=lang.__("Alarm data detailed display")%>",
			modal: true,
			maxHeight: 500,
			minWidth: 700
		});
	});
};

// メニューウイザード
function showMenuwizard(){
	$('#menuwizard-dialog').html('<iframe style="height: 100%; width: 100%; border: none;"></iframe>');
	$('#menuwizard-dialog iframe').attr("src","${f:url('/menuwizard')}");
	$('#menuwizard-dialog').dialog({
		title: "<%=lang.__("Menu wizard")%>",
		height:$(window).height()*0.3,
		width:$(window).width()*0.4,
		modal:true,
		buttons:[
			{
				text:"<%=lang.__("Add")%>",
				id:"addmenubutton",
				click: function() {
					if(confirm("<%=lang.__("Do you want to add a menu?")%>")){
						var addmenuname = $('#menuwizard-dialog iframe').contents().find('#addmenuname').val();
						var data = {
							"addmenuname" : addmenuname
						};
						//メッセージの送信
						var bodyDialog = $("body"); // dialog全体の要素
						bodyDialog.mask("<%=lang.__("Now saving..")%>");
						$.ajax({
							url : "${f:url('/menuwizard/createmenu')}",
							type : "POST",
							dataType : "json",
							data : data,
							contentType: "application/x-www-form-urlencoded; charset=UTF-8",
							success : function(data, dataType){
								bodyDialog.unmask();
								$('#menuwizard-dialog').dialog("close");
								alert(data.message);
								if(data.message === '<%=lang.__("Menu added to additional information tag.")%>'){
									if(data.nextpage){
										// location.href = "${f:url('/page')}"	+ data.nextpage;
										location.reload();
									}else{
										location.reload();
									}
								}
							},
							error: function(XMLHttpRequest, textStatus, errorThrown) {
								bodyDialog.unmask();
								//TODO:エラー処理
								alert("error : "+textStatus);
								$('#menuwizard-dialog').dialog("close");
							}
						});
					}
				}
			},
			{
				text:"<%=lang.__("Cancel<!--2-->")%>",
				click: function() {
					$(this).dialog("close");
				}
			}
		]
	});
}

function showCopilot(){	
	var dialog = $('#copilot-dialog').dialog();

	if($("#map").length > 0){
		$('#copilot-dialog').html('<iframe style="height: 100%; width: 100%; border: none;"></iframe>');
		$('#copilot-dialog iframe').attr("src","${f:url('/copilot')}?menuid=${pageDto.menuInfo.id}&menutaskid=${pageDto.menutaskInfo.id}");
			dialog.data( "uiDialog" )._title = function(title) {
			title.html( this.options.title );
		};
		$('#copilot-dialog iframe').load(function() {
			dialog.dialog({
				title: "<%=lang.__("コパイロット")%>",
				height:$(window).height()*0.85,
				width:$(window).width()*0.8,
				modal:true,
				buttons: {
					"<%=lang.__("Close")%>": function(){
						$(this).dialog("close");
					}
				}
			});
		});
	} else {
		$('#copilot-dialog').html('<iframe style="height: 100%; width: 100%; border: none;"></iframe>');
		$('#copilot-dialog iframe').attr("src","${f:url('/copilot')}?menuid=${pageDto.menuInfo.id}&menutaskid=${pageDto.menutaskInfo.id}");
		$('#copilot-dialog iframe').load(function() {
			$('#copilot-dialog').html(
				'<p style="font-size:14px;">コパイロット相談機能は<br>地図画面から利用してください</p>'
			);
			dialog.dialog({
				title: "<%=lang.__("ご案内")%>",
				height:$(window).height()*0.2,
				width:$(window).width()*0.3,
				modal:true,
				buttons: {
					"<%=lang.__("OK")%>": function(){
						$(this).dialog("close");
					}
				}
			});
		});
	}
}	

function showTimeline(){
//body.attend loading event

	var resizeflg = 0;
	var beforheight;
	var beforewidth;

	var dbody = $('body');
	$('body').append("<div id='timeline-loader'></div>");

	$('#timeline-loader').addClass('loadmask');
	$('body').append("<div id='timeline-loader-msg'></div>");
	$('#timeline-loader-msg').addClass('loadmask-msg');
	$('#timeline-loader-msg').append('<div>Loading...</div>')

	$('#timeline-dialog').html('<iframe style="height: 100%; width: 100%; border: none;"></iframe>');
	$('#timeline-dialog iframe').attr("src","${f:url('/timeline')}");

	$('#timeline-dialog iframe').load(function() {


		var dialog = $('#timeline-dialog').dialog();

		dialog.data( "uiDialog" )._title = function(title) {
			title.html( this.options.title );
		};

		dialog.dialog({
			title: '<%=lang.__("Timeline")%> ',
			height:$(window).height()*0.85,
			width:$(window).width()*0.8,
			modal:true
		});

		if($('#resizebtn').length){
			$('#resizebtn').remove();
		}
		var resizebtn = $('<button type="button" role="button"id="resizebtn" class="ui-button ui-widget ui-state-default ui-corner-all">□</button>')
		$(".ui-dialog-titlebar-close").before(resizebtn);

		if(resizeflg == 1){
			resizeflg = 0
		}

		resizebtn
			.addClass('resizebtn')
			.css({
				'font-size' : '11pt',
				'font-weight' : 'bold',
				'height' : '20px',
				'margin' : '-10px 24px 0px 0',
				'padding' : '1px',
				'position' : 'absolute' ,
				'right': '.3em',
				'top' : '50%',
				'width' : '21px',
				'z-index' : 2001
			})
			.hover(
				function(){
					$(this).addClass('ui-state-hover');
				},function(){
					$(this).removeClass('ui-state-hover');
				}
			)
			.on('click', function(){
				if(resizeflg == 0){
					resizeflg = 1;
					beforheight = $('#timeline-dialog').parent().height();
					beforewidth = $('#timeline-dialog').parent().width();
					$('#timeline-dialog').dialog({
						height:$(window).height(),
						width:$(window).width()
					});
				}else{
					resizeflg = 0;
					$('#timeline-dialog').dialog({
						height:beforheight,
						width:beforewidth
					});

				}
			});

		$('#timeline-loader-msg').remove();
		$("#timeline-loader").remove();
	});

}

function showHeadoffice(){
	$('#headoffice-dialog').html('<iframe id="headoffice-dialog-iframe" style="height: 100%; width: 100%; border: none;"></iframe>');
	$('#headoffice-dialog iframe').load(function() {
		var iframeWin = document.getElementById("headoffice-dialog-iframe").contentWindow;
		var iframeDoc = iframeWin.document;
		// 閉じるボタンのクリックイベントをダイアログ閉じるに上書き
		var closeBtn = $("#fullscreen-close-button", iframeDoc);
		closeBtn.click(function() {
			$('#headoffice-dialog').dialog("close");
		});
		// 会議録以外のタスクに移動させないため、タスクリストは非表示
		$("#tasklist-container", iframeDoc).css("display", "none");
		// サイドメニューを表示
		if (iframeWin.SaigaiTask)
			iframeWin.SaigaiTask.Layout.bodyLayout.open("west");

	});

	<c:if test="${pageDto.localgovInfo.archivetype == null || pageDto.localgovInfo.archivetype == 1}">
	$('#headoffice-dialog iframe').attr("src","${f:url('/page')}?menutaskid=${pageDto.headofficeTaskId}&fullscreen=true");
	$('#headoffice-dialog').dialog({
		title: "<%=lang.__("Minutes")%>",
		height:$(window).height()*0.85,
		width:$(window).width()*0.8,
		modal:true
	});
	</c:if>
	<c:if test="${pageDto.localgovInfo.archivetype == 2}">
	$('#headoffice-dialog iframe').attr("src","${f:url('/../elFinder/elfinder.basicauth.html?key=')}${pageDto.localgovInfo.id}");
	$('#headoffice-dialog').dialog({
		title: "会議録",
		//height:$(window).height()*0.95,
		height: 570,
		width:$(window).width()*0.95,
		modal:true,
		buttons: {
			"閉じる": function(){
				$(this).dialog("close");
			}
		}
	});
	</c:if>
}

// 掲示板ダイアログ表示
function showBBS(){
	$('#bbs-dialog').html('<iframe style="height: 100%; width: 100%; border: none;"></iframe>');
	$('#bbs-dialog iframe').attr("src","${f:url('/bbs')}");
	$('#bbs-dialog').dialog({
		title: "<%=lang.__("Board")%>",
		height:$(window).height()*0.85,
		width:$(window).width()*0.8,
		modal:true,
		buttons: {
			"<%=lang.__("Close")%>": function(){
				$(this).dialog("close");
			}
		}
	});
}
// 掲示板の未読スレッド数表示
function unReadThreadBBS(){
	$.ajax({
		url : "${f:url('/bbs/haveUnReadMessage')}",
		type : "POST",
		dataType : "json",
		data : "",
		contentType: "application/x-www-form-urlencoded; charset=UTF-8",
		success : function(response, ioArgs){
			datas = eval(response);
			var unReadInt = parseInt(datas.unReadThread, 10);
			// 未読メッセージがあれば通知音を鳴らす
			if(unReadInt !=0){
				document.getElementById("alarmsounds").play();
			}
			if(unReadInt >= 10){
				// 10件以上になったら+表記にする
				$('#Badger_bbs-button').remove();
				badger_copy_header($('#bbs-button'), 'bbs-button', "10+");
			}else if(unReadInt == 0){
				// 何もしない
				$('#Badger_bbs-button').remove();
			}else{
				// 数字をそのまま渡す
				$('#Badger_bbs-button').remove();
				badger_copy_header($('#bbs-button'), 'bbs-button', unReadInt);
			}
		},
		error : function(data){
			//alert("Error");
		},
		always : function(){
			setTimeout(unReadThreadBBS(), 20000);
		}
	});
}

// 掲示板に現在のページURLを渡す関数
function pageURLBBS(){
	return "{keywordurlbbs}" + encodeURIComponent(SaigaiTask.PageURL.getUrl());
}

// ホワイトボードダイアログ表示
function showWhiteboard(){
	$('#whiteboard-dialog').html('<iframe style="height: 100%; width: 100%; border: none;"></iframe>');
	$('#whiteboard-dialog iframe').attr("src","${f:url('/whiteboard')}?groupid=${loginDataDto.groupid}");
	$('#whiteboard-dialog').dialog({
		title: "<%=lang.__("Whiteboard")%>",
		height:$(window).height()*0.95,
		width:$(window).width()*0.95,
		modal:true,
		buttons: {
			"<%=lang.__("Close")%>": function(){
				$(this).dialog("close");
			}
		}
	});
}

//アラート履歴ダイアログ表示
function showAlert(){
	$('#alert-dialog').html('<iframe style="height: 100%; width: 100%; border: none;"></iframe>');
	$('#alert-dialog iframe').attr("src","${f:url('/alertContent')}");
	$('#alert-dialog').dialog({
		title: "<%=lang.__("Receive history")%>",
		height:500,
		width:800,
		modal:true,
		buttons: {
			"<%=lang.__("Close")%>": function(){
				$(this).dialog("close");
			}
		}
	});
}

//状況モニター子ウインドウ表示
function showStatusmonitor() {
	var url = "${f:url('/statusmonitor/index')}";
	var statusmonitorWindow =  window.open(url, 'statusmonitor', 'width=550, height=400, menubar=no, toolbar=no, scrollbars=yes');
    // すでに開いていた場合に最前面に持ってくる
    statusmonitorWindow.focus();
    $(statusmonitorWindow).on('load', function () {
        $(statusmonitorWindow).on('unload', function () {
            statusmonitorWindow.stopReload();
        });
    });
}


function initMenuwizardDialog(){
	$('#menuwizard-dialog').hide();
}

function initCopilotDialog(){
	$('#copilot-dialog').hide();
}

function initTimelineDialog(){
	$('#timeline-dialog').hide();
}

function initBBSDialog(){
	$('#bbs-dialog').hide();
}

function initWhiteboardDialog(){
	$('#whiteboard-dialog').hide();
}

function initAlertDialog(){
	$('#alert-dialog').hide();
}

// 地図の表示／非表示切り替え
var switchMapVisible = function(){
	$.ajax({
		url : "${f:url('/page/switchMapVisible')}",
		type : "POST",
		dataType : "json",
		data : "",
		contentType: "application/x-www-form-urlencoded; charset=UTF-8",
		success : function(response){
			//console.log(response);
		},
		error : function(data){
			//alert("Error");
		}
	});
	window.location.reload(true);
};

//地図の表示／非表示切り替え
var switchPubview = function(){
	$.ajax({
		url : "${f:url('/page/switchPubview')}",
		type : "POST",
		dataType : "json",
		data : "",
		contentType: "application/x-www-form-urlencoded; charset=UTF-8",
		success : function(response){
			//console.log(response);
		},
		error : function(data){
			//alert("Error");
		}
	});
	window.location.reload(true);
};

$(document).ready(function() {
	loadtelop();
	setInterval(loadtelop, ${pageDto.alarmInterval});

	//アラーム
	loadalert();
	setInterval(loadalert, ${pageDto.alarmInterval});

	//アラームのアコーディオン開閉
	var accordionHead = $('.accordion_head');
	accordionHead.click(function() {
		$('#alarm_dummy').load('${f:url('/page/alarmopen?')}'+(new Date()).getTime());
		//accordionHead.next().slideToggle("normal", function(){
		$('#info_alarm').slideToggle("normal", function(){
			autoResize();
		});
	}).next();

	var autobtn = $('#autobutton');
	autobtn.click(function() {
		$.ajaxSetup({ cache: false });
		//alert($(this).children().text());
		//$(this).children().text('自動発報無効');
		$(this).children().load('${f:url('/page/autostart?')}');
	});

	<c:if test="${pageDto.isAlarmOpen() == false}">
	$('.accordion_head:first').next().hide();
	if(ua.indexOf("msie") != -1){
		setTimeout("autoResize()",2000);
	}else{
		autoResize();
	}
	</c:if>

	initTimelineDialog();
	initBBSDialog();
	initWhiteboardDialog();
	initAlertDialog();
	initMenuwizardDialog();
	$('#headoffice-button').click(function(){showHeadoffice()});
	$('#copilot-button').click(function(){showCopilot()});
	$('#timeline-button').click(function(){showTimeline()});
	$('#bbs-button').click(function(){showBBS()});
	$('#whiteboard-button').click(function(){showWhiteboard()});
	$('#alert-button').click(function(){showAlert()});

	// bbs作成
	var iframe_bbs = document.createElement('iframe');
	iframe_bbs.frameBorder=0;
	document.getElementById('bbs-dialog').appendChild(iframe_bbs);
	// bbs未読スレッド表示
	unReadThreadBBS();
	// タイマーで定期的にチェックする
	//setInterval(function(){ unReadThreadBBS();}, 60000);

	var iframe_whiteboard = document.createElement('iframe');
	iframe_whiteboard.frameBorder=0;
	document.getElementById('whiteboard-dialog').appendChild(iframe_whiteboard);

	// JSON連携、GeoJSON取込、GeoJSON出力、各機能のエラーを定期的にチェックする
	initImportExportStatus();

});

/**
 * 地物のデータリセット確認
 */
function resetLayer(msg){

	$.ajax({
		url : "${f:url('/track/')}checkResetLayers",
		headers: {"X-CSRF-Token":"${cookie.JSESSIONID.value}"},
		dataType : "json",
		data : this.param,
		contentType: "application/x-www-form-urlencoded; charset=UTF-8"
	}).success(function(data, statusText, jqXHR){
		// リセットするかどうかのフラグを確認
		var _reset = false;
		if(data != null && 'resetbool' in data){
			if(data.resetbool == "true"){
				_reset = true
				// 災害管理ダイアログを閉じる
				tb_remove();
				// リセットダイアログの表示
				createResetDialog();
			}
		}
		if(!_reset){
			// 災害終了しないならキャンセル
			if (!confirm(msg))
				return false;
			// 災害終了
			document.getElementById("TB_iframeContent").contentWindow.trackComplete();
		}
	}).fail(function(){
		if (!confirm("<%=lang.__("Failed to get disaster data reset info. Proceed to finish disaster treatment?")%>"))
			return false;
		document.getElementById("TB_iframeContent").contentWindow.trackComplete();
	});
}

function createResetDialog(){
	$('#reset-dialog').html('<iframe id="resetframe" style="height: 100%; width: 100%; border: none;"></iframe>');
	$('#reset-dialog iframe').attr("src", "${f:url('/track/')}tablereset");
	$('#reset-dialog').dialog({
		title: "<%=lang.__("Reset exe confirmation")%>",
		height:$(window).height()*0.85,
		width:$(window).width()*0.8,
		modal:true,
		buttons: [
			{
				text: "<%=lang.__("Run completion process")%>",
				click: function() {
					var flags = document.getElementById('resetframe').contentWindow.updateResetLayer();
					if(flags){
						$('#content').mask("loading");
						$(this).dialog("close");
					}
					//$('#resetframe').contentWindow.updateResetLayer();
					//$(this).dialog("close");
				}
			},{
				text: "<%=lang.__("Close")%>",
				click: function() {
					$(this).dialog("close");
				}
			}
		]
	});

	$.each($(".ui-dialog-title"), function(){
		if($(this).html() == "<%=lang.__("Reset exe confirmation")%>"){
			$.each($(this).parent("div"), function(){
				$(this).css({"background-color":"rgba(79,129,189,0.5)", "background-image":"none", "font-size":"18px"});
			});
			return;
		}
	});
	$.each($(".ui-button-text"), function(){
		if($(this).html() == "<%=lang.__("Run completion process")%>" || $(this).html() == "<%=lang.__("Close")%>"){
			$.each($(this).parent("button"), function(){
				$(this).css({"background-color":"rgba(79,129,189,0.5)","font-size":"16px",
					"background-image":"none,linear-gradient(rgba(255, 255, 255, 0.6) 0%, rgba(255, 255, 255, 0.4) 50%, rgba(255, 255, 255, 0.2) 50%, rgba(255, 255, 255,0) 100%)"
				});
			});
			return;
		}
	});

}

/**
 * JSON連携、GeoJSON取込、GeoJSON出力のエラー表示を初期化
 */
function initImportExportStatus () {
	var interval = ${pageDto.jsonimportCheckInterval};
	if (0 >= interval)
		return;
	var titles = {
	   	'jsonimport':    '<%=lang.__("JSON import error")%>',
		'geojsonimport': '<%=lang.__("GeoJSON import error")%>',
		'geojsonexport': '<%=lang.__("GeoJSON export error")%>'
	};

	// タイマーを起動
	var timer = setInterval(function() {
		jQuery.ajax(SaigaiTask.contextPath + '/page/jsongetstatus', {
			async: true,
			type : "GET",
			dataType: "json",
			data: {},
			success: function(data) {
				data.errors.forEach(function(info) {
					var name = info.name;
					var error = info.error;
					// ダイアログ表示
					$('#' + name + 'status-text').html(error);
					$('#' + name + 'status').dialog({
						title: titles[name],
						modal: true,
						maxHeight: 300,
						minWidth: 500,
						buttons: [
							{
								text: lang.__("Close"),
								click: function(event) {
									$(this).dialog("close");
									jQuery.ajax(SaigaiTask.contextPath + '/page/jsonacceptstatus', {
										async: true,
										type : "POST",
										dataType: "json",
										data: info,
									});
								}
							}
						],
					});
				});
			},
			error: function() {
			}
		});
	}, interval);
}

$("#registeredit").on('click', function() {
	$("#registeredit").css("display", "none");
	$("#register").css("display", "none");
	$("#registersave").css("display", "");
	$("#registercancel").css("display", "");
	$("#registername").css("display", "");
});

$("#registersave").on('click', function() {
	$("#registeredit").css("display", "");
	$("#register").css("display", "");
	$("#registersave").css("display", "none");
	$("#registercancel").css("display", "none");
	$("#registername").css("display", "none");

	var registername = $("#registername").val();

	var data = {
			"registername" : registername
	};
	$.ajax({
		url : "${f:url('/page/updateResitername')}",
		type : "POST",
		dataType : "json",
		data : data,
		contentType: "application/x-www-form-urlencoded; charset=UTF-8",
		success : function(data){
			$("#register span").html(data.registername);
		},
		error : function(data){
			alert("Error");
		},
		always : function(){
			setTimeout(unReadThreadBBS(), 20000);
		}
	});

});

$("#registercancel").on('click', function() {
	$("#registeredit").css("display", "");
	$("#register").css("display", "");
	$("#registersave").css("display", "none");
	$("#registercancel").css("display", "none");
	$("#registername").css("display", "none");
});

$("#movebyedit").on('click', function() {
	$("#movebyedit").css("display", "none");
	$("#moveby").css("display", "none");
	$("#movebysave").css("display", "");
	$("#movebycancel").css("display", "");
	$("#movebyname").css("display", "");
});

$("#movebysave").on('click', function() {
	$("#movebyedit").css("display", "");
	$("#moveby").css("display", "");
	$("#movebysave").css("display", "none");
	$("#movebycancel").css("display", "none");
	$("#movebyname").css("display", "none");

	var moveby = $("#movebyname").val();

	var data = {
			"moveby" : moveby
	};
	$.ajax({
		url : "${f:url('/page/updateMoveby')}",
		type : "POST",
		dataType : "json",
		data : data,
		contentType: "application/x-www-form-urlencoded; charset=UTF-8",
		success : function(data){
			$("#moveby span").html(data.moveby);
		},
		error : function(data){
			alert("Error");
		},
		always : function(){
			setTimeout(unReadThreadBBS(), 20000);
		}
	});

	SaigaiTask.locationInfo.moving = $("#movebyname").prop("selectedIndex") > 0;
});

$("#movebycancel").on('click', function() {
	$("#movebyedit").css("display", "");
	$("#moveby").css("display", "");
	$("#movebysave").css("display", "none");
	$("#movebycancel").css("display", "none");
	$("#movebyname").css("display", "none");
});

</script>
<span id="newalert" style="display:none"></span>

<div>
	<div id="msg_header">
	<!-- ヘッダー情報 -->
	<div style="float: left;">
	<table id="header-table">
		<thead>
			<tr>
				<td style="width: 300px;padding: 1px;"><%=lang.__("Info from the Meteorological Agency")%></td>
				<td></td>
				<c:if test="${!empty pageDto.issueName}">
				<td style="width:3px;border-top:none;border-bottom:none;background-color:#ccc;padding:0px;"></td>
				<td style="width:65px;"><%=lang.__("Announcement status")%></td>
				</c:if>
				<td style="width:3px;border-top:none;border-bottom:none;background-color:#ccc;padding:0px;"></td>
				<td><%=lang.__("Evacuation instructions")%></td>
				<td style="width:3px;border-top:none;border-bottom:none;background-color:#ccc;padding:0px;"></td>
				<td><%=lang.__("Disaster name<!--2-->")%></td>
				<c:if test="${!empty pageDto.stationName}">
				<td></td>
				<td><%=lang.__("Current system")%></td>
				</c:if>
			</tr>
		</thead>
		<tbody>
			<tr>
				<td style="padding: 1px;">
					<div>
					<ul id="marquee" class="marquee">
						<li>
							<span id="telop_msg" style="color: orange; font-size: 20px; font-weight: bold; white-space: nowrap;"></span>
						</li>
					</ul>
					</div>
					<script type="text/javascript">
						//テロップ
						$("#marquee").marquee({pauseSpeed: 1000});
					</script>
				</td>
				<td>
					<a href="#" class="header-button" id="alert-button" style="font-size:12px;"><%=lang.__("History")%></a>
				</td>
				<%-- issueName が空なら表示しない --%>
				<c:if test="${!empty pageDto.issueName}">
				<td style="width:3px;border-top:none;border-bottom:none;background-color:#ccc;padding:0px;"></td>
				<td style="padding: 1px;">
					<div style="background-Color: black;">
						<p style="color: orange; font-size: 20px; font-weight: bold; white-space: nowrap;">${f:h(pageDto.issueName)}</p>
					</div>
				</td>
				</c:if>
				<td style="width:3px;border-top:none;border-bottom:none;background-color:#ccc;padding:0px;"></td>
				<td style="text-align: center;">
<c:if test="${pageDto.groupInfo.headoffice }">
					<a href="#" id="autobutton" style="font-size:12px;" class="header-button">${f:h(pageDto.autoName)}</a>
</c:if>
<c:if test="${!pageDto.groupInfo.headoffice }">
					<span style="font-size:12px;">${f:h(pageDto.autoName)}</span>
</c:if>
				</td>
				<td style="width:3px;border-top:none;border-bottom:none;background-color:#ccc;padding:0px;"></td>
				<td>
					<c:set var="fontcolor" value="${pageDto.trackData==null ? 'black' : pageDto.trackData.endtime!=null ? 'gray' : 'red'}"/>
					<span style="color: ${fontcolor}; font-weight: bold;font-size:12px;">${f:h(pageDto.saigaiName)}</span>
					<c:if test="${!pageDto.usual }">
					<a href="${f:url('/track')}?TB_iframe=true&width=600&height=450" class="thickbox header-button" style="font-size:12px;">
					<c:if test="${!pageDto.isSaigai()}"><%=lang.__("Registration")%></c:if>
					<c:if test="${pageDto.isSaigai()}"><%=lang.__("Update")%></c:if>
					</a>
					</c:if>
				</td>
				<%-- stationName が null であれば、表示しない --%>
				<c:if test="${! empty pageDto.stationName}">
				<td style="width:3px;border-top:none;border-bottom:none;background-color:#ccc;padding:0px;"></td>
				<td>
					<span style="color: red; font-weight: bold;font-size:12px;">${f:h(pageDto.stationName)}</span>
				</td>
				</c:if>
			</tr>
		</tbody>
	</table>
	</div>

	<!-- ヘッダーボタン -->
	<div style="float: right;">
		<ul id="header-button-list">
			<li><a href="#" class="header-button" id="bbs-button" style="font-size:12px;"><%=lang.__("Board")%></a></li>
			<c:if test="${!pageDto.usual }">
			<li><a href="#" class="header-button" id="copilot-button" style="font-size:12px;"><%=lang.__("コパイロット")%></a></li>
			<!-- <li><a href="#" class="header-button" id="timeline-button" style="font-size:12px;"><%=lang.__("Timeline")%></a></li> -->
			<li><a href="#" class="header-button" id="headoffice-button" style="font-size:12px;"><%=lang.__("Minutes")%></a></li>
			</c:if>
			<li><a href="#" class="header-button" id="whiteboard-button" style="font-size:12px;"><%=lang.__("Whiteboard")%></a></li>
			<!-- <li><a href="#" class="header-button" style="font-size:12px;">問合せ</a></li>-->
		</ul>
		<script type="text/javascript">
			if(${!empty pageDto.headerbutton}){
				var buttons = JSON.parse(${pageDto.headerbutton});
				for(var idx in buttons){
					var buttonList = $('<li><a href='+buttons[idx].url+' class="header-button" target="_blank" id="button'+[idx]+'" style="font-size:12px;">'+buttons[idx].name+'</a></li>');
					$("#header-button-list").prepend(buttonList);
					var button = $(".header-button", buttonList);
					button.button();
					buttonList.css("margin", "5px").css("float", "left").css("list-style", "none").css("font-size", "12px");
				}
			}
			$(".header-button").button().css("visibility", "visible");
			$("#header-button-list li").css("margin", "5px").css("float", "left").css("list-style", "none").css("font-size", "12px");
		</script>
	</div>

	<div style="clear: both;"></div>

	<div id="accrdhead" class="accordion_head"><a><%=lang.__("Collapse or expand by click")%></a></div>
	</div>
	<div id="info_alarm" class="info_list_container" style="display:none;height:104px;">
		<div class="info_list">
			<div id="info_alarm_msg"></div>
		</div>
	</div>
	<div id="alarm_dummy"></div>
	<div id="alarm_detail" style="word-break:break-all;"></div>
</div>
<div id="headoffice-dialog" style="display:none; height:80%; width:85%;"><iframe style="height: 100%; width: 100%; border: none;"></iframe></div>
<div id="copilot-dialog" style="display:none; height:80%; width:85%;"><iframe style="height: 100%; width: 100%; border: none;"></iframe></div>
<div id="timeline-dialog" style="display:none;"> <iframe style="height: 100%; width: 100%; border: none;"></iframe></div>
<div id="bbs-dialog" style="display:none; height:80%; width:85%;"></div>
<div id="alert-dialog" style="display:none; height:80%; width:85%;"></div>
<div id="reset-dialog" style="display:none; height:80%; width:85%;"></div>
<div id="whiteboard-dialog" style="display:none; height:95%; width:95%;"></div>
<div id="menuwizard-dialog" style="display:none; height:80%; width:85%;"><iframe style="height: 100%; width: 100%; border: none;"></iframe></div>
</div>
<script type="text/javascript">$('#info_alarm_msg').load('${f:url('/page/alarm?')}'+(new Date()).getTime());</script>
<audio id="alarmsounds" preload="auto">
   <source src="${f:url('/images/bbs/am12.mp3')}" type="audio/mp3">
   <p>※<%=lang.__("Sound not available for this browser.")%></p>
</audio>

<%-- JSON連携機能のエラーを表示するダイアログ  --%>
<div id="jsonimportstatus" style="display: none;">
	<div style="padding:2m;">
		<%=lang.__("JSON import error occurred")%><br>
		<span id="jsonimportstatus-text"></span>
	</div>
</div>

<%-- GeoJSON取込機能のエラーを表示するダイアログ  --%>
<div id="geojsonimportstatus" style="display: none;">
	<div style="padding:2m;">
		<%=lang.__("GeoJSON import error occurred")%><br>
		<span id="geojsonimportstatus-text"></span>
	</div>
</div>

<%-- GeoJSON出力機能のエラーを表示するダイアログ  --%>
<div id="geojsonexportstatus" style="display: none;">
	<div style="padding:2m;">
		<%=lang.__("GeoJSON export error occurred")%><br>
		<span id="geojsonexportstatus-text"></span>
	</div>
</div>
