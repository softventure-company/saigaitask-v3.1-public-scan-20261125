<%/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
%>
<%@ page import="jp.ecom_plat.map.util.FormUtils" %>
<%@include file="../../common/lang_resource.jsp" %>

<%-- 2019.07.24 kawada 幅変更 ４１０→ --%>
<div id="neighborboard" style="display: inline-block;float:right; overflow:scroll; overflow-x:visible; overflow-y:hidden; clear:right; width:440px; min-width:400px; height:140px; white-space: nowrap;">
近隣写真<br>
<c:forEach var="e" varStatus="s" items="${result_neighbor}">
			<c:if test="${e.get('_feature_files')!=null}">
				<c:if test="${selectedGID == e.get('_orgid')}">
					<img src="${e.get('_feature_files')}" style="cursor:pointer; border: solid 3px #ff0000; max-width:100px; max-height:100px;" onclick="onImageClick('${e.get('_layer_id')}','${e.get('_orgid')}')">
				</c:if>
				<c:if test="${selectedGID != e.get('_orgid')}">
					<img src="${e.get('_feature_files')}" style="cursor:pointer; border: solid 3px #aaaaff; max-width:100px; max-height:100px;" onclick="onImageClick('${e.get('_layer_id')}','${e.get('_orgid')}')">
				</c:if>
			</c:if>
			<c:if test="${e.get('_feature_files')==null}">
				<c:if test="${selectedGID == e.get('_orgid')}">
					<img src="" alt="<%=lang.__("　　no image　")%>" style="cursor:pointer; border: solid 3px #ff0000; width:100px; height:30px;" onclick="onImageClick( '${e.get('_layer_id')}' , '${e.get('_orgid')}' )">
				</c:if>
				<c:if test="${selectedGID != e.get('_orgid')}">
					<img src="" alt="<%=lang.__("　　no image　")%>" style="cursor:pointer; border: solid 3px #aaaaff; width:100px; height:30px;" onclick="onImageClick( '${e.get('_layer_id')}' , '${e.get('_orgid')}' )">
				</c:if>
			</c:if>
</c:forEach>
</div>
