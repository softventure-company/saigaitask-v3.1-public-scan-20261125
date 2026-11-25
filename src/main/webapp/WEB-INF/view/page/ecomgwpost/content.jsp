<%/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
%>
<%@ page import="jp.ecom_plat.map.util.FormUtils" %>
<%@include file="../../common/lang_resource.jsp" %>

<script type="text/javascript" src="${f:url('/js/msg.js')}"></script>

<!-- CKEditor BEGIN  -->
<script type="text/javascript" src="${f:url('/js/ckeditor-4.6.2/ckeditor.js')}"></script>
<script type="text/javascript" src="${f:url('/js/ckeditor-4.6.2/adapters/jquery.js')}"></script>
<!-- CKEditor END  -->

<link href="${f:url('/css/popup.css')}"  rel="stylesheet" type="text/css" />
<link href="${f:url('/css/jquery.tablesorter/style.css')}"  rel="stylesheet" type="text/css" />
<style type="text/css">
<!--
	.listgrp { border:2px solid #ccc; width:300px; height: 150px; overflow-y: scroll; }
-->
</style>
<script type="text/javascript">
window.onload = function(){
	<%-- 訓練モードによる本文追加 --%>
	<c:if test="${ pageDto.trackData.trainingplandataid > 0 }">
		<c:if test="${ pageDto.trackData.trainingplanData.ecommapgwflag }">
	var ecomgwpostTitle = $("#ecomgwpostTitle").val();
	$("#ecomgwpostTitle").val("<%=lang.__("[Training]")%>" + ecomgwpostTitle);
		</c:if>
	</c:if>

	viewLength();
}

// CKEditor
$(function() {
	//$("#ecomgwpostContent").ckeditor();
	CKEDITOR.replace( 'ecomgwpostContent', {
		customConfig: SaigaiTask.contextPath+'/js/saigaitask.page.ecomgwpost.ckeditor.config.js'
	});
})

function viewLength() {
/*
	var title = document.getElementsByName("ecomgwpostTitle")[0].value.length;
	document.getElementById("lengthnow").innerHTML = title + "文字";
	if (title > 139) {
		document.getElementById("lengthnow").style.color = "red";
	} else {
		document.getElementById("lengthnow").style.color = "black";
	}
*/

}



function setTemplateId(id) {
	$('#templatemsg').load(SaigaiTask.contextPath+"/template/content/"+id, null,
		function(responseText, status, XMLHttpRequest) {
			// 全置換関数を用意
			var replaceAll = function (expression, org, dest){
			    return expression.split(org).join(dest);
			}

			var text = responseText;

			// 改行コードを\nに統一
			text = replaceAll(text, "\r\n", "\n");

			// \nを<br />にする。また、\r\nも改めて入れておく。
			text = replaceAll(text, "\n", "<br />\r\n");

			// insertHtmlは独自タグがフィルタリングされてしまうためsetDataで値を挿入する。
			var ckData = CKEDITOR.instances.ecomgwpostContent.getData();
			var r = null;
			do {
				r = Math.random() + "";
			} while (ckData.indexOf(r) != -1);

			CKEDITOR.instances.ecomgwpostContent.insertHtml(r);

			ckData = CKEDITOR.instances.ecomgwpostContent.getData();

			ckData = ckData.replace(r, text);
			CKEDITOR.instances.ecomgwpostContent.setData(ckData);

			viewLength();
		});
	$('#templatemsg').load(SaigaiTask.contextPath+"/template/title/"+id, null,
		function(responseText, status, XMLHttpRequest) {
			//var pos = getCaretPosition($('#mailcontent').get(0));
			//insertTextAtPosision($('#mailcontent').get(0), pos, responseText);
			$('#ecomgwpostTitle').val(responseText);
			$('#emailTitle').val(responseText);
			viewLength();
		});
}

function sendMessage() {
	<%-- 訓練モードによる制御チェック --%>
	<c:if test="${ pageDto.trackData.trainingplandataid > 0 }">
		<c:if test="${ !pageDto.trackData.trainingplanData.ecommapgwflag }">
		alert("<%=lang.__("For undergoing training, we limit e-Com GW send function ")%>");
		return;
		</c:if>
	</c:if>

	if (!confirm('<%=lang._E("Send displayed contents.\n Are you sure?")%>')) {
		return;
	}
	// old
	document.forms[0].action = "${f:url('/page/ecomgwpost/send')}";

	document.forms[0].ecomgwpostContent.value = CKEDITOR.instances.ecomgwpostContent.getData();

	document.forms[0].submit();
// 	do {

// 		// new
// 		var $form = $('#the_form');
// 		$form.attr('action', '${f:url('send')}');

//         // 送信
//         $.ajax({
//             url: $form.attr('action'),
//             type: $form.attr('method'),
//             data: $form.serialize(),
//             timeout: 30000,

//             // 通信成功時の処理
//             success: function(result, textStatus, xhr) {
//             	if (result.result == "OK")
// 	            	alert("送信しました。");
//             	else
//                 	alert("送信時にエラーが発生しました。");
//             },

//             // 通信失敗時の処理
//             error: function(xhr, textStatus, error) {
//             	alert("送信できませんでした。");
//             }
//         });
// 	} while(0);
}
</script>

<font color="red"><ul><form:errors path="*" element="li"/></ul></font>

<form:form id="the_form" modelAttribute="ecomgwpostForm">
	<% FormUtils.printToken(out, request); %>

	<%=lang.__("Send status to e-Com GW and send confirmation e-mail with the following contents.")%><br /><br />

	<span class="page_title"><%=lang.__("･Degree of urgency")%></span>
	<table class="table_email">
		<tr>
			<td width="70px"><%=lang.__("Degree of emergency")%>：</td>
			<td width="350px">
				<%=lang.__("Low")%> ← <c:forEach var="n" begin="1" end="5"><label cssStyle="margin-left:10px; margin-right:10px;"><form:radiobutton path="ecomgwpostUrgent" value="${f:h(n)}" />${f:h(n)}</label></c:forEach> → <%=lang.__("High")%>
			</td>
		</tr>

	</table>
	<br />

	<span class="page_title"><%=lang.__("･Posted destination")%></span>
	<table class="table_email">
		<tr>
			<td width="70px" valign="top"></td>
			<td width="200px">
			<div class="listgrp">
				<c:forEach var="e" varStatus="s" items="${ecomgwpostInfoItems}">
					<input type="checkbox" name="ecomgwpostinfoid" value="${f:h(e.id)}"
						${facebookForm.facebookHomeid==facebookForm.facebookHomeinfo?'checked':''}/>${f:h(e.name)}<br />
				</c:forEach>
			</div>
			</td>
		</tr>
	</table>
	<br />

	<span class="page_title"><%=lang.__("･Text for e-Com GW")%></span>
	<table style="width:100%" class="table_email">
		<tr>
			<td width="70px"><%=lang.__("Title<!--2-->")%>：</td>
			<td width="200px"><form:input path="ecomgwpostTitle" id="ecomgwpostTitle" readonly="false" cssStyle="resize: none; width:100%" onblur="viewLength();" onkeyup="viewLength();" /></td>
			<td width="200px"><a class="thickbox " href="${f:url('/template/')}${f:h(pageDto.menuInfo.id)}/${NoticeType.ECOMGW}/?<%=FormUtils.getTokenParam(request)%>&TB_iframe=true&width=920&height=450"><input type="button" value="<%=lang.__("Reference to template")%>" class="ui-button ui-widget ui-state-default ui-corner-all" /></a></td>
			<td></td>
		</tr>
		<tr>
			<td valign="top"><%=lang.__("Text")%>：</td>
			<td colspan="3">
				<form:textarea path="ecomgwpostContent" id="ecomgwpostContent" readonly="false" rows="8" cols="60" cssStyle="resize: none; "></form:textarea>
			</td>
		</tr>
	</table>
	<br />

	<span class="page_title"><%=lang.__("･Confirmation e-mail")%></span>
	<table class="table_email">
		<tr>
			<td width="70px" rowspan="2" valign="top"><%=lang.__("Title<!--2-->")%>：</td>
			<td width="200px" colspan="2"><form:input path="emailTitle" id="emailTitle" readonly="false" cssStyle="resize: none; width:100%" /></td>
		</tr>
		<tr>
			<td width="200px">
			<div class="listgrp">
				<c:forEach var="e" varStatus="s" items="${noticegroupInfoItems}">
					<input type="checkbox" name="noticegroupinfoid" value="${f:h(e.id)}"/>${f:h(e.name)}<br />
				</c:forEach>
			</div>
			</td>
			<td valign="bottom">
				<%=lang.__("* E-mail body (text) equals to the above.")%><br /><br />
				<%=lang.__("Add delivery target")%>：<form:input path="additionalReceiver" readonly="false" cssStyle="resize: none; width:100%" />
			</td>
		</tr>
	</table>
	<form:hidden path="menuid" />
	<form:hidden path="menutaskid" />
</form:form>
<div id="templatemsg" style="display:none"></div>

