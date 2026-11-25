<%/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
%>
<%@ page import="jp.ecom_plat.map.util.FormUtils" %>
<%@include file="../../common/lang_resource.jsp" %>

<style type="text/css">
<!--

.tab_wrap{width:350px; margin:0px auto;}
input[type="radio"]{display:none;}
.tab_area{font-size:0; margin:0 0px;}
.tab_area label{width:70px; height: 20px; margin:0 3px; display:inline-block; padding:3px 0; color:#eeeeee; background:#999999; text-align:center; vertical-align: middle; font-size:13px; cursor:pointer; transition:ease 0.2s opacity;}
.tab_area label:hover{opacity:0.5;}

#tab1:checked ~ .tab_area .tab1_label{background:#eeeeee; color:#000;}
#tab2:checked ~ .tab_area .tab2_label{background:#eeeeee; color:#000;}
#tab3:checked ~ .tab_area .tab3_label{background:#eeeeee; color:#000;}
#tab4:checked ~ .tab_area .tab4_label{background:#eeeeee; color:#000;}

//-->
</style>
<script type="text/javascript">
function mapLoadInit() {
	var main = map.components.mainpanel;
	main.legend.tree.collapse();//凡例閉じる
	$(window).unbind('resize', map.resize);
	map.resize = function(){
		var size = main.getExpandSize($("#map"));
		var pheight = main.panel.getHeight();
		var mrgw = $("#photoboard").outerWidth()-25;
		//var mrgh = $("#collectlayerTab").outerHeight()+($("#mapTabContents").outerHeight()-$("#mapTabContents").height())*2+12;
		main.panel.setWidth(size.width-mrgw-30); // 投稿写真が０件の時レイアウトくずれるため４０
		//if (size.height != pheight-10)
		//	main.panel.setHeight(size.height-10);
		main.panel.setHeight(size.height);
		adjustElement($("#photoboard"), $("#content_main"));
	};
	$(window).resize(map.resize);
	var size = main.getExpandSize($("#map"));
	main.panel.setWidth(size.width-10);
	main.panel.setHeight(size.height-10);
	//map.zoomToExtent(map.initExtent);
	map.resize(); // ここで１回コールしておく 2019.07.24 kawada
}

function adjustElement(target, container) {
	//target.css("height", 0);
	var height = container.height() - 165; // ※リスト部分高さ調節
	/*container.children(":visible").each(function(j, child) {
		height -= $(child).outerHeight(true);
	});*/
	target.css({
		overflow: "scroll",
		display: "inline",
		float: "right",
		height: height + "px",
		width: "440px"
	});
	//map.resize();
}

//
// ４タブ切替
//
function tabeventnoncheck() {
	var tabno = getNowTabNo();
	$('#toplistcontents').load("${f:url('/page/postingphotomap/changetab')}/${mapForm.menuid}/0/-1", function() {
//		location.reload();
	});
	$('#neighborboard').load("${f:url('/page/postingphotomap/imageselect')}/${mapForm.menuid}/null/-1/" + tabno , function() {	});
}
function tabeventadopt() {
	var tabno = getNowTabNo();
	$('#toplistcontents').load("${f:url('/page/postingphotomap/changetab')}/${mapForm.menuid}/1/-1", function() {	});
	$('#neighborboard').load("${f:url('/page/postingphotomap/imageselect')}/${mapForm.menuid}/null/-1/" + tabno , function() {	});
}
function tabeventpicture() {
	var tabno = getNowTabNo();
	$('#toplistcontents').load("${f:url('/page/postingphotomap/changetab')}/${mapForm.menuid}/2/-1", function() {	});
	$('#neighborboard').load("${f:url('/page/postingphotomap/imageselect')}/${mapForm.menuid}/null/-1/" + tabno , function() {	});
}
function tabeventnonadopt() {
	var tabno = getNowTabNo();
	$('#toplistcontents').load("${f:url('/page/postingphotomap/changetab')}/${mapForm.menuid}/3/-1", function() {	});
	$('#neighborboard').load("${f:url('/page/postingphotomap/imageselect')}/${mapForm.menuid}/null/-1/" + tabno , function() {	});
}

function onAdopt(layerid, featureid) { // 採用ボタン
	var tabno = getNowTabNo();
	var str = "disastertype_" + featureid;
	var obj = document.getElementById(str);
	var idx = obj.selectedIndex;		// インデックス番号を取得
	var val = obj.options[idx].value;	// value値を取得
	var txt  = obj.options[idx].text;	// ラベルを取得
	if( val == -1 )
		txt = "null";
	$('#toplistcontents').load("${f:url('/page/postingphotomap/adoptphotodata')}/${mapForm.menuid}/" + layerid + "/" + featureid + "/" + txt + "/" + tabno , function() {
		map.redrawContentsLayer(0);
		map.relaod();
	});
	$('#neighborboard').load("${f:url('/page/postingphotomap/imageselect')}/${mapForm.menuid}/null/-1/" + tabno , function() {
//		map.redrawContentsLayer(0);
//		map.relaod();
	});
//	map.redrawContentsLayer(0);
//	map.relaod();
}
function onRegist(layerid, featureid) { // 登録ボタン
	var tabno = getNowTabNo();
	var str = "disastertype_" + featureid;
	var obj = document.getElementById(str);
	var idx = obj.selectedIndex;		// インデックス番号を取得
	var val = obj.options[idx].value;	// value値を取得
	var txt  = obj.options[idx].text;	// ラベルを取得
	if( val == -1 )
		txt = "null";
	$('#toplistcontents').load("${f:url('/page/postingphotomap/registphotodata')}/${mapForm.menuid}/" + layerid + "/" + featureid + "/" + txt + "/" + tabno , function() {
		// 更新必要なし
	});
}
function onDelete(layerid, featureid) { // 未チェックボタン
	var tabno = getNowTabNo();
	$('#toplistcontents').load("${f:url('/page/postingphotomap/deletephotodata')}/${mapForm.menuid}/" + layerid + "/" + featureid + "/" + tabno , function() {
		map.redrawContentsLayer(0);
		map.relaod();
	});
	$('#neighborboard').load("${f:url('/page/postingphotomap/imageselect')}/${mapForm.menuid}/null/-1/" + tabno , function() {
//		map.redrawContentsLayer(0);
//		map.relaod();
	});
//	map.redrawContentsLayer(0);
//	map.relaod();
}
function onNonadopt(layerid, featureid) { // 非採用ボタン
	var tabno = getNowTabNo();
	$('#toplistcontents').load("${f:url('/page/postingphotomap/nonadoptphotodata')}/${mapForm.menuid}/" + layerid + "/" + featureid + "/" + tabno , function() {
		map.redrawContentsLayer(0);
		map.relaod();
	});
	$('#neighborboard').load("${f:url('/page/postingphotomap/imageselect')}/${mapForm.menuid}/null/-1/" + tabno , function() {
//		map.redrawContentsLayer(0);
//		map.relaod();
	});
//	map.redrawContentsLayer(0);
//	map.relaod();
}
function onPicture(layerid, featureid) { // 写真登録ボタン
//	alert( map.contentsPopup );
	var tabno = getNowTabNo();
	var popupManager = map.popupManager;
	var popupParams = [];
	if(!!popupManager) {
		for(var idx in popupManager.popups) {
			var popup = popupManager.popups[idx];
			if( popup.popupParam != undefined ) {
				var elem = popup.popupParam.split(".");
				var targetlayerid = elem[ 0 ];
				var targetfid = elem[ 1 ]; // これは＿ＯＲＧＩＤ値
				$('#toplistcontents').load("${f:url('/page/postingphotomap/picturedata')}/${mapForm.menuid}/" + layerid + "/" + featureid + "/" + targetlayerid  + "/" + targetfid + "/" + tabno , function() {				});
				$('#neighborboard').load("${f:url('/page/postingphotomap/imageselect')}/${mapForm.menuid}/null/-1/" + tabno , function() {	});
				return;
			}
		}
	}
	alert( "<%=lang.__("Select feature of registering map.")%>" );
}

function onImageClick(layerid, featureid) { // 左側サムネイルクリック時
	var tabno = getNowTabNo();
	var targetref = "#photo_" + layerid + "_" + featureid;
	location.href = targetref;
	map.getContent(layerid, featureid);
	$('#toplistcontents').load("${f:url('/page/postingphotomap/changetab')}/${mapForm.menuid}/" + tabno + "/" + featureid , function() {
		map.resize(); // ＩＥ１１だと地図が下に行ってしまう。これを呼ぶと地図が戻ってくるが少し幅が狭くなっている。。。
	}); // ※赤枠選択のための再描画
	$('#neighborboard').load("${f:url('/page/postingphotomap/imageselect')}/${mapForm.menuid}/" + layerid + "/" + featureid + "/" + tabno , function() {	});
//	$( '#neighbor' ).empty();
//	var tmpHtml = "<img src='test.png'>";
//	$( '#neighbor' ).append( tmpHtml );
}

function getNowTabNo() {
	var tabno = 0;
	var element = document.getElementById( "tab2" ) ;
	if ( element.checked )
		tabno = 1;
	var element = document.getElementById( "tab3" ) ;
	if ( element.checked )
		tabno = 2;
	var element = document.getElementById( "tab4" ) ;
	if ( element.checked )
		tabno = 3;
	return tabno;
}
</script>

<form:form id="the_form" modelAttribute="mapForm">

<div class="tab_wrap" id="tab_wrap" style="display: inline-block;float:right; clear:right; width:440px; min-width:400px;">
	<input id="tab1" type="radio" name="tab_btn" onclick="tabeventnoncheck()" checked>
	<input id="tab2" type="radio" name="tab_btn" onclick="tabeventadopt()">
	<input id="tab3" type="radio" name="tab_btn" onclick="tabeventpicture()">
	<input id="tab4" type="radio" name="tab_btn" onclick="tabeventnonadopt()">

	<div class="tab_area">
		<label class="tab1_label" for="tab1"><%=lang.__("no check")%></label>
		<label class="tab2_label" for="tab2"><%=lang.__("adoption")%></label>
		<label class="tab3_label" for="tab3"><%=lang.__("map registered")%></label>
		<label class="tab4_label" for="tab4"><%=lang.__("no selection")%></label>
	</div>
	<hr color="#eeeeee"><hr>
</div>

<div id="photoboard" style="display: inline;float:right; overflow:scroll; clear:right; width:440px;">
<jsp:include page="toplist.jsp"></jsp:include>
</div>

<jsp:include page="neighbor.jsp"></jsp:include>

</form:form>

<script type="text/javascript">
//地図初期読み込み
var initPhotoPage = false;
$(function(){
	SaigaiTask.Layout.body.on("oninitcontentlayout", function() {
		if(!initPhotoPage) {
			// 地図ページのJavaScriptを初期化
			initPhotoPage = true;
			mapLoadInit();

			if( ${nowTabNo} == 0 ) {
				var element = document.getElementById( "tab1" );
				element.checked = true;
			}
			if( ${nowTabNo} == 1 ) {
				var element = document.getElementById( "tab2" );
				element.checked = true;
			}
			if( ${nowTabNo} == 2 ) {
				var element = document.getElementById( "tab3" );
				element.checked = true;
			}
			if( ${nowTabNo} == 3 ) {
				var element = document.getElementById( "tab4" );
				element.checked = true;
			}
		}
	});
});

</script>
