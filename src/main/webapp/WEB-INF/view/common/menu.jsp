<%/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
%>
<%@include file="/WEB-INF/view/common/jsp_lang.jsp" %>
<div id="tasklist-container">
	<div style="text-align: center;">
		<%--  2018.12.01 高度化 <input type="button" value="<%=lang.__("Task list")%>" id="tasklist-button" style="width: 90%; margin: 3px 0px;" class="ui-orange-button"/> --%>
	</div>
	<div id="tasklist-dialog" style="display:none;">
	<c:forEach var="menuprocessInfo" items="${pageDto.menuprocessInfos}">
		<c:if test="${menuprocessInfo.visible}">
		<h3><c:if test="${menuprocessInfo.important }"><font color='orange'>★</font></c:if>${f:h(menuprocessInfo.name)}</h3>
		<div>
			<ul class="menu" style="border:0px;">
			<c:forEach var="menutaskInfo" items="${menuprocessInfo.menutaskInfos}">
				<c:if test="${menutaskInfo.visible}">
				<li style="<c:if test="${menutaskInfo.id==menutaskid}">background-color:yellow;</c:if>border: 1px solid gray;margin: 3px; border-radius: 5px;">
					<a href="${f:url('/')}page/?menutaskid=${f:h(menutaskInfo.id)}&fullscreen=${f:h(pageDto.fullscreen)}">
						<%-- 現在のタスクがわかるようにする？ --%>
						<c:if test="${menutaskInfo.important }"><font color='orange'>★</font></c:if>${f:h(menutaskInfo.name)}
					</a>
				</li>
				<c:forEach var="taskMenuInfo" items="${menutaskInfo.menutaskmenuInfos}">
					<li style="border: 1px solid gray;margin: 3px; border-radius: 5px; margin: 3px 0 3px 1em; width: auto;">
						<a href="${f:url('/')}page/?menutaskid=${f:h(menutaskInfo.id)}&menuid=${f:h(taskMenuInfo.menuInfo.id)}&fullscreen=${f:h(pageDto.fullscreen)}">
							${taskMenuInfo.menuInfo.name}
						</a>
					</li>
				</c:forEach>
				</c:if>
			</c:forEach>
			</ul>
		</div>
		</c:if>
	</c:forEach>
	</div>
</div>
<div>
	<c:if test="${!empty pageDto.updateTime}">
	<div>
		<span><%=lang.__("■Information date and time")%></span>
			<c:if test="${pageDto.isDecisionSupport()}">
				<div id="updateTime" style="float:left; padding-left: 8px;${pageDto.updateTime==null?' display: none;':''}">
					<%-- 2018.12.01 高度化：ボタン追加、テキストエリアはコントロール用で非表示、190930最終更新日一括更新ボタンを非表示にした --%>
					<span style="border: solid 0px gray; padding: 1px;">${f:h(pageDto.updateTime)}</span><input type="text" id="datepicker" onclick="$('#datepicker').datepicker();$('#datepicker').datepicker('show');" style="display:none"><c:if test="${(pagetype=='list')&&false}"><button class="gj-button-md" onclick="dispCalendar()" style="width: 40px; height: 23px; margin: 1px 0px;"><%=lang.__("Update<!--2-->")%></button></c:if> &nbsp;
				</div>
				<div style="float:left; padding-left: 8px;${decisionUpdateTime==null?' display: none;':''}">
					<span style="border: solid 0px gray; padding: 1px;">${f:h(decisionUpdateTime)}</span> &nbsp;
				</div>
			</c:if>
			<c:if test="${!pageDto.isDecisionSupport()}">
				<div id="updateTime" style="padding-left: 8px;${pageDto.updateTime==null?' display: none;':''}">
					<%-- 2018.12.01 高度化：ボタン追加、テキストエリアはコントロール用で非表示 --%>
					<span style="border: solid 0px gray; padding: 1px;">${f:h(pageDto.updateTime)}</span><input type="text" id="datepicker" onclick="$('#datepicker').datepicker();$('#datepicker').datepicker('show');" style="display:none"><c:if test="${pagetype=='list'&&false}"><button class="gj-button-md" onclick="dispCalendar()" style="width: 40px; height: 23px; margin: 1px 0px;"><%=lang.__("Update<!--2-->")%></button></c:if> &nbsp;
				</div>
			</c:if>
		<br/>
	</div>
	</c:if>
	<div>
		<span><%=lang.__("･Menu")%></span>
	</div>
	<ul id="menulist" style="border:0px;">
	<c:forEach var="tmenuInfo" items="${pageDto.menutaskInfo.menutaskmenuInfos}">
		<c:if test="${tmenuInfo.menuInfo.visible}">
		<li style="<c:if test="${tmenuInfo.menuInfo.id==pageDto.menuInfo.id}">background-color:yellow;</c:if>border: 1px solid gray;margin: 3px; border-radius: 5px;">
			<a id="menubox" onclick="menuClick(${f:h(pageDto.menutaskInfo.id)}, ${f:h(tmenuInfo.menuInfo.id)},${f:h(pageDto.fullscreen)})" >
				<%-- 現在のメニューがわかるようにする？ --%>
				<c:if test="${tmenuInfo.important }"><font color='orange'>★</font></c:if>${f:h(tmenuInfo.menuInfo.name)}
			</a>
		</li>
		</c:if>
	</c:forEach>
	</ul>
	<div id='tips'>

	</div>
</div>

<c:if test="${empty pageDto.localgovInfo.logoimagefile}">
	<c:set var="logoimagefileurl" value="/images/common/ban_nied.png" />
</c:if>
<c:if test="${! empty pageDto.localgovInfo.logoimagefile}">
	<c:set var="logoimagefileurl" value="${pageDto.localgovInfo.logoimagefile}" />

</c:if>
<c:if test="${! empty pageDto.groupInfo.logoimagefile}">
	<c:set var="logoimagefileurl" value="${pageDto.groupInfo.logoimagefile}" />

</c:if>
<c:if test="${! empty pageDto.unitInfo.logoimagefile}">
	<c:set var="logoimagefileurl" value="${pageDto.unitInfo.logoimagefile}" />

</c:if>
<img src="${f:url(logoimagefileurl)}" style="position: fixed; bottom: 3px; width: 150px;"/>

<script type="text/javascript">
//$(function() {
	// タスクリストの初期化
	var tasklistDialog = $("#tasklist-dialog");
	tasklistDialog.hide();
	$(".menu", tasklistDialog).menu();

	// タスクリストボタンの初期化
	$("#tasklist-button").button()
	.click(function(){
		tasklistDialog.dialog({
			title: "<%=lang.__("Task list")%>",
			maxHeight: 500
		});
	});

	// メニューの初期化
	$("#menulist").menu();

	// 「"」が混じるとエラーとなるためエスケープして取り出す
	var tips = "${f:br(f:h(pageDto.menutasktypeInfo.tips))}";
	console.log(tips)
	// アンエスケープ
	var converted = unescapeHtml(tips);
	// scriptのみ
	converted = converted.replace(/<script>/gi,'');
	converted = converted.replace(/<\/.*script>/gi,'');
	console.log(converted)
	$("#tips").html(converted);
//});

function menuClick(menutaskinfoid, menuinfoid, fullscreen) {
	location.href="${f:url('/page')}?menutaskid="+menutaskinfoid+"&menuid="+menuinfoid+"&fullscreen="+fullscreen;
}

function unescapeHtml(target) {
    if (typeof target !== 'string') return target;

    var patterns = {
        '&lt;'   : '<',
        '&gt;'   : '>',
        '&amp;'  : '&',
        '&quot;' : '"',
        '&#x27;' : '\'',
        '&#x60;' : '`',
        '&#039;' : '\''
    };

    return target.replace(/&(lt|gt|amp|quot|#x27|#x60|#039);/g, function(match) {
        return patterns[match];
    });
};

</script>
