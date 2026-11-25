<%/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
%>

<%@include file="../../common/lang_resource.jsp" %>
※<font color=red>赤文字</font>は変更された属性値です。
<script type="text/javascript">
$(function() {
	$("#historyTable").tablesorter({
		theme : 'jui',
		widgets: ['uitheme','zebra'],
		headers: {
			0:{sorter:false},
			1:{sorter:false},
		}
	});	
	if (${fn:length(result)} == 1) {
		$("table#historyTable tr").addClass("odd");
		$("table#historyTable tr").addClass("ui-state-default");
	}
	var myButtons = {
			"<%=lang.__("Close")%>": function () {
				$('#history-dialog').dialog("close");
			}
	};
	$('#history-dialog').dialog('option', 'buttons', myButtons);
});
</script>
<div>

	<div data-role="content">

<form name="historyform">


<font color="red"><ul><form:errors path="*" element="li"/></ul></font>


<c:if test="${fn:length(result)==0}"><span><%=lang.__("No history")%></span></c:if>

<table border="0" cellpadding="3" cellspacing="2" id="historyTable" class="tablesorter" style="margin-left:10px;width:auto;${fn:length(result)==0?'display:none;':''}">
	<thead>
		<tr>
			<th><%=lang.__("Update time")%></th>
			<th><%=lang.__("Editor")%></th>
		<%-- テーブルヘッダ --%>
		<c:forEach var="e" varStatus="s" items="${attridItems}">
			<th>${f:h(e.name)}</th>
		</c:forEach>
		</tr>
	</thead>
	
	<tbody>
	
<c:set var="nextresult" value="" />
<c:forEach var="e" varStatus="s" items="${result}">
	<c:if test="${s.index+1 < fn:length(result)}"><c:set var="nextresult" value="${result[s.index+1]}" /></c:if>
		<tr>
			<fmt:timeZone value="Etc/UTC">
			<fmt:formatDate value="${e['timeFrom']}" var="d" pattern="yyyy/MM/dd HH:mm"/></fmt:timeZone>
			<td>${d}</td>
			<td><c:catch>${f:h(e['stEdituser'])}</c:catch></td>
		<c:forEach var="f" varStatus="t" items="${attridItems}">
			<%-- データ変換 --%>
			<c:set var="colVal" value=""/>
			<c:catch var="exception">
				<c:set var="colVal" value="${e[ fal:fromColumnNameToPropertyName(f.attrid) ]}"/>
			</c:catch>
			<c:if test="${exception!=null}">${fal:loggerError("history.jsp c:set colVal error", exception)}</c:if>

			<c:set var="nextcolVal" value=""/>
			<c:set var="selMap" value="${selectValView[f.attrid]}"/>
			<c:set var="hi" value=""/>
			<c:if test="${s.index+1 < fn:length(result)}">
				<c:set var="nextcolVal" value=""/>
				<c:catch var="exception">
					<c:set var="nextcolVal" value="${nextresult[ fal:fromColumnNameToPropertyName(f.attrid) ]}"/>
				</c:catch>
				<c:if test="${exception!=null}">${fal:loggerError("history.jsp c:set nextcolVal error", exception)}</c:if>
				<c:if test="${colVal != nextcolVal && !(colVal == null && nextcolVal == ' ')}">	<!-- 「!(colVal == null && nextcolVal == ' ')」の条件は、種別の変更の誤判定を防ぐために追加した -->
					<c:set var="hi" value="class='history-highlight'"/>
				</c:if>
			</c:if>
			<c:choose>
			<c:when test="${!empty selMap[f:h(colVal)]}">
				<td ${hi}>${f:h(selMap[f:h(colVal)])}</td>
			</c:when>
			<c:otherwise><td ${hi}>${f:h(colVal)}</td>
			</c:otherwise>
			</c:choose>
		</c:forEach>
		</tr>
</c:forEach>
	</tbody>
</table>

</form>
	</div>
</div>
