<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
<%@include file="/WEB-INF/view/common/lang_resource.jsp" %>
<script type="text/javascript">
window.SaigaiTask = {
	contextPath: "<%=request.getContextPath()%>",
	csrfToken: "<%= session.getId() %>"
};
</script>
<link rel="stylesheet" type="text/css" href="${f:url('/js/jquery-ui-1.10.3/themes/base/minified/jquery-ui.min.css')}" />
<link rel="stylesheet" type="text/css" href="${f:url('/css/jquery.tablesorter/style.css')}" />
<link rel="stylesheet" href="${f:url('/css/style_w.css')}" type="text/css" />
<link rel="stylesheet" type="text/css" href="${f:url('/css/btn.css')}" />
<link rel="stylesheet" type="text/css" href="${f:url('/js/jquery-loadmask-0.4')}/jquery.loadmask.css" />
<script type="text/javascript" src="${f:url('/js/jquery-1.12.5-sec.min.js')}"></script>
<script type="text/javascript" src="${f:url('/js/jquery-ui-1.10.3/ui/minified/jquery-ui.min.js')}"></script>
<script type="text/javascript" src="${f:url('/js/jquery-ui-1.10.3/ui/i18n/jquery.ui.datepicker-'.concat(lang.getLangCode()).concat('.js'))}"></script>
<script type="text/javascript" src="${f:url('/js/tablesorter-2.28.5/js/jquery.tablesorter.js')}"></script>
<script src="${f:url('/js/tablesorter-2.28.5/js/jquery.tablesorter.widgets.js')}"></script>
<script src="${f:url('/js/tablesorter-2.28.5/js/parsers/parser-input-select.js')}"></script>
<script src="${f:url('/js/tablesorter-2.28.5/js/widgets/widget-grouping.js')}"></script>
<script type="text/javascript" src="${f:url('/js/btn.js')}"></script>
<script type="text/javascript" src="${f:url('/js/jquery-loadmask-0.4')}/jquery.loadmask.min.js"></script>
<style type="text/css">
#editTable.td-left tbody td{
	text-align: left;
}

<%-- detailタブでmaskが途中で切れるため調整 --%>
.loadmask {
    z-index: 100;
    position: absolute;
    top:0;
    left:0;
    -moz-opacity: 0.5;
    opacity: .50;
    filter: alpha(opacity=50);
    background-color: #CCC;
    width: 100%;
    height: 200%;
    zoom: 1;
}

<%-- v2.5: 時分秒を横並びにする --%>
.ui-datepicker {
    width: 28em;
    padding: 0.2em 0.2em 0;
    display: none;
}
.ui-timepicker-div dl { display: flex; }
.ui-timepicker-div dl dt  { height: 25px; margin-left: 5px; margin-bottom: -50px; }
.ui-timepicker-div dl dd { margin: 0; }
</style>
</head>
<body>
	<div id="header" class="ui-layout-north" style="padding:5px; overflow: visible;">
		<h1>${f:h(title)}
			<span class="updatetime" style="float:right; font-size:80%; font-weight:normal;">
				<jsp:useBean id="utilDate" class="java.util.Date" scope="page" />
				<fmt:formatDate value="${utilDate}" pattern="yyyy/MM/dd HH:mm:ss" />
				<button class="reload-button ui-button ui-widget ui-state-default ui-corner-all ui-button-text-icon-primary"
						 onclick="javascript:location.reload();" role="button" aria-disabled="false" style="width: 20px;">
						<span class="ui-button-icon-primary ui-icon ui-icon-arrowrefresh-1-e" style="left: 0;" title="<%= lang.__("Reload")%>"></span>
						<span class="ui-button-text" style="padding:5px;"></span>
				</button>
			</span>
		</h1>
		<div id="nav" style="text-align:right;">
			<c:choose>
			<c:when test="${mode=='list'}">
				<a href="${f:url('/page/map/geotiff/regist')}">${f:h(lang.__('Register'))}</a>
			</c:when>
			<c:when test="${mode=='regist' || mode=='detail'}">
				<a href="${f:url('/page/map/geotiff')}">${f:h(lang.__('Return to list'))}</a>
			</c:when>
			</c:choose>
		</div>
	</div>

	<div id="content" class="ui-layout-center" style="padding:5px; overflow:hidden;">
		<jsp:include page="/WEB-INF/view/page/map/geotiff/inc_${mode}.jsp"></jsp:include>
	</div>
</body>