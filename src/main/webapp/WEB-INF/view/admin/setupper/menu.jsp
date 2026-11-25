<%/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
%>
<%@include file="../../common/lang_resource.jsp" %>

<script type="text/javascript">
function initMenuwizardDialog(){
	$('#menuwizard-dialog').hide();
}

$(function() {
	initMenuwizardDialog();

	// メニューの初期化
	$("#menulist").menu();
	$("#menulist li a").on("click", function(e){
		var anchor = $(this);
		$("#menulist li a").css("background-Color", "transparent");
		anchor.css("background-Color", "yellow");
		if( $(this).attr("id") != "menuWizardLink"){
			SaigaiTask.setupper.loadContent(anchor.get(0).href+"content");
		}
		// cancel anchor href
		return false;
	});
});


//メニューウイザード
function showMenuwizard(){
	$('#menuwizard-dialog').html('<iframe style="height: 100%; width: 100%; border: none;"></iframe>');
	$('#menuwizard-dialog iframe').attr("src","${f:url('/menuwizard/adminindex')}");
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
						var trackdataid = $('#menuwizard-dialog iframe').contents().find('#trackdata-select').val();
						var data = {
							"addmenuname" : addmenuname,
							"trackdataid" : trackdataid
						};
						//メッセージの送信
						var bodyDialog = $("body"); // dialog全体の要素
						bodyDialog.mask("<%=lang.__("Now saving..")%>");
						$.ajax({
							url : "${f:url('/menuwizard/createmenu/')}",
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
</script>
<div>
	<ul id="menulist" style="border:0px;">
	<c:if test="${loginDataDto.admin }">
		<li><a href="${f:url('/')}admin/setupper/initSetup/"><%=lang.__("Local gov. info")%></a></li>
		<li><a href="${f:url('/')}admin/setupper/localgovGroup/"><%=lang.__("local gov group")%></a></li>
		<li><a href="${f:url('/')}admin/setupper/groupMenu/"><%=lang.__("User/menu hierarchy")%></a></li>
		<li><a href="${f:url('/')}admin/setupper/timeDimension/"><%=lang.__("History Transformation")%></a></li>
		<li><a href="${f:url('/')}admin/setupper/disasterCombine/"><%=lang.__("Disaster type integration")%></a></li>
		<li><a id="menuWizardLink" onclick="javascript:showMenuwizard();"><%=lang.__("Wizard")%></a></li>
		<li><a href="${f:url('/')}admin/setupper/importPopulation/"><%=lang.__("Population import")%></a></li>
		<li><a href="${f:url('/')}admin/setupper/trainingmapSetting/"><%=lang.__("drill map settings")%></a></li>
	</c:if>
	<c:if test="${! loginDataDto.admin }">
		<li><a id="menuWizardLink" onclick="javascript:showMenuwizard();"><%=lang.__("Wizard")%></a></li>
	</c:if>
	</ul>
</div>
<div id="menuwizard-dialog" style="display:none; height:80%; width:85%;"><iframe style="height: 100%; width: 100%; border: none;"></iframe></div>
