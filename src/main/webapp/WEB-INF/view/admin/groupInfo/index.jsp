<%/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
%>
<!DOCTYPE html PUBLIC "-//W3C//DTD XHTML 1.0 Transitional//EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
<html>
<head>
	<%@include file="../common/adminjs-header.jsp" %>

	<link type="text/css" media="screen" href="${f:url('/css/gldp.css')}" rel="stylesheet" />
	<script type="text/javascript" src="${f:url('/js/gldp.js')}"></script>

	<script src="${f:url('/js/ol6/ol.js')}"></script>
	<script src="${f:url('/js/ol6/ol6_wrapper.js')}"></script>
	<link type="text/css" href="${f:url('/js/ol6/ol.css')}" rel="stylesheet" />
	<script type="text/javascript" src="${f:url('/admin-js/js/map3.js')}"></script>
	<link type="text/css" media="screen" href="${f:url('/css/getRecordsResponseMap.css')}" rel="stylesheet" />
</head>
<body>
<div id="wrapper">
	<header>
		<div id="h_main">
			<h2><%=lang.__("Group")%></h2>
			<hr>
		</div>
	</header>

	<!-- データ一覧 -->
	<script type="text/javascript">
		$(document).ready(function(){
			//使用するグリッドJSPをインクルードする。
			<jsp:include page="../grid/user_info.jsp" flush="true" />
			<jsp:include page="../grid/unit_info.jsp" flush="true" />
			<jsp:include page="../grid/group_info.jsp" flush="true" />

			//自グリッド設定
			group_info();
		});
	</script>
	<div id="main">
	</div>
<!-- /#wrapper --></div>
</body>
</html>
