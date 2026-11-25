<%@include file="/WEB-INF/view/common/jsp_lang.jsp" %>
<div>
	<span class="num">${fn:length(geotifflayerInfos)} <%= lang.__(" results") %></span>
</div>
<table id="editTable" class="tablesorter shortline" style="margin:0px;">
<thead>
	<tr>
		<th><%= lang.__("Registered date and time") %></th>
		<%--<th><%= lang.__("ID") %></th> --%>
		<th><%= lang.__("Layer name") %></th>
		<th><%= lang.__("XYZ tile") %></th>
		<th><%= lang.__("SIP4D") %></th>
		<th class="sorter-false">詳細</th>
	</tr>
</thead>
<tbody>
	<c:forEach var="info" items="${geotifflayerInfos}">
	<tr>
		<%--<td>${f:h(info.id)}</td> --%>
		<td><fmt:formatDate value="${info.registtime}" pattern="yyyy/MM/dd HH:mm" /></td>
		<td>${f:h(info.name)}</td>
		<td>${f:h(tilestatusMap[info.tilestatus])}</td>
		<td>${f:h(sip4dstatusMap[info.sip4dstatus])}</td>
		<td><input type="button" value="詳細" onclick="location.href='${f:url("/page/map/geotiff/")}${info.id}'"/></td>
	</tr>
	</c:forEach>
</tbody>
</table>

<script>//# sourceURL=/page/map/geotiff/inc_list.jsp.js
	$("#editTable").tablesorter({
		//theme : 'jui',
		widthFixed : true,
		widgets: ['uitheme','zebra', 'stickyHeaders']
	});
</script>
