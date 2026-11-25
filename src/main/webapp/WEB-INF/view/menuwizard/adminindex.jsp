<%/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
%>
<%@ page import="jp.ecom_plat.map.util.FormUtils" %>
<%@include file="../common/lang_resource.jsp" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8" />
<meta name="_csrf" content="${_csrf.token}" />
<meta name="_csrf_header" content="${_csrf.headerName}" />
<link rel="stylesheet" href="${f:url('/css/jquery.tablesorter/style.css')}" />
<link rel="stylesheet" href="${f:url('/css/jquery-ui-timepicker-addon.css')}" />
<link rel="stylesheet" href="${f:url('/css/screen.css')}"  type="text/css" media="screen" title="default" />
<script src="${f:url('/js/jquery-1.12.5-sec.min.js')}" type="text/javascript"></script>
<script src="${f:url('/js/tablesorter-2.28.5/js/jquery.tablesorter.js')}" type="text/javascript"></script>
<script type="text/javascript">
$(document).ready(function() {
	var token = $("meta[name='_csrf']").attr("content");
	var header = $("meta[name='_csrf_header']").attr("content");
	$(document).ajaxSend(function(e, xhr, options) {
	    xhr.setRequestHeader(header, token);
	});
});
</script>
</head>
<body>
<div style="font-size: 0.8em;">
<%=lang.__("Please select a disaster to add a menu.")%>
</div>
<div style="width:80%;">
	<select id="trackdata-select" >
		<c:forEach var="trackDataSelectOption" items="${trackDataSelectOptions}">
		<c:set var="selected" value="${trackDataSelectOption.key==loginDataDto.trackdataid}"/>
		<option value="${trackDataSelectOption.key}" ${selected?"selected":""}>${f:h(trackDataSelectOption.key)}: ${f:h(trackDataSelectOption.value)}</option>
		</c:forEach>
	</select>
</div>
<BR>
<div style="font-size: 0.8em;">
<%=lang.__("Please set the name of the menu to be added to the additional information tab.")%>
</div>
<div style="width:80%;">
	<%=lang.__("Name")%>:<input type=text id="addmenuname" style="width:80%;"/>
</div>
</body>
</html>
