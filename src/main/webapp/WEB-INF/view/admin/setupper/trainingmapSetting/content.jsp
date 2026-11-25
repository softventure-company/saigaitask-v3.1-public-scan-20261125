<%/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
%>
<%@ page import="jp.ecom_plat.map.util.FormUtils" %>
<%@include file="../../../common/lang_resource.jsp" %>
<div id="content_head" class="ui-layout-north">
	<h1><%=lang.__("drill map settings")%></h1>
</div>

<div id="content_main" class="ui-layout-center" style="text-align: left;">
	<div>

		<font color="red"><ul><form:errors path="*" element="li"/></ul></font>
	    <c:forEach var="msg" items="${messages}">
			<br/><span><c:out value="${f:h(msg)}" escapeXml="false"/></span>
		</c:forEach>
		<c:remove var="messages" scope="session"/>
	</div>

	<br/>

	<!-- マスターマップレイヤ一覧 -->
	<c:set var="listDto" value="${historyLayerListDto}"></c:set>
	<c:set var="trainingmapListDto" value="${trainingmapListDto}"></c:set>
	<%@ include file="inc_list_dto.jsp"%>

	<!-- 統合する災害マップを選択 -->
	<br />



</div>

<div id="dialog" style="display: none;">
	<%=lang.__("Select how to create drill map.")%></br>
	<c:if test="${!(mapmasterInfo.trainingmapid == null || mapmasterInfo.trainingmapid == '')}">
	<font color="red"><%=lang.__("*master map for drill already created")%></br>
	　<%=lang.__("Create a map that is different from an existing map.")%></font></br>
	</br>
	</c:if>
	<input type="radio" name="copy" value="1" checked /><label for="measure_type_dist"><%=lang.__("Duplicate only the latest data")%></label>　
	<input type="radio" name="copy" value="3"/><label for="measure_type_dist"><%=lang.__("Duplicate data in empty state")%></label></br>
</div>


<div id="content_footer" class="ui-layout-south">
	<a href="#" class="btn blue" onclick="return SaigaiTask.setupper.createTrainingMap();"><%=lang.__("drill map created")%></a>
</div>

