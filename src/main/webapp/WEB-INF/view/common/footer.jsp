<%/* Copyright (c) 2013 National Research Institute for Earth Science and * Disaster Prevention (NIED). * This code is licensed under the GPL version 3 license, available at the root * application directory. */%>
<%@include file="/WEB-INF/view/common/jsp_lang.jsp" %>
<div>
	<script type="text/javascript">
	$(function() {

    const params = new URLSearchParams(window.location.search);

	if ("${param.copilot eq 'true'}" === "true") {

        $("#buttonsArea").html(
            '<li><a href="#" class="btn blue btn-done" id="closeButton">' +
            '    <span><%=lang.__( "閉じる" )%></span>' +
            '  </a>' +
            '</li>' +
            '<li><a href="#" class="btn blue btn-done" id="questionButton">' +
            '    <span><%=lang.__( "相談内容" )%></span>' +
            '  </a>' +
            '</li>'
        );

		function closeButtonHandler() {
			window.close();
		}
		function questionButtonHandler() {
			const params = new URLSearchParams(window.location.search);
			const questionId = params.get("questionId");
			$.ajax({
				url: "${f:url('/copilot/questionText')}",
				data: {
					questionId: questionId
				},
				success: function(result) {
					console.log(result);
				$("#questionDialog").html(result).css({
					"display": "flex",
					"justify-content": "center",
					"align-items": "center",
					"font-size": "16px",
					"padding": "10%"
					});
                $("#questionDialog").dialog({
                    title:"<%=lang.__( "相談内容" )%>",
					modal: true,
                    width: "400px",
                    height: "200px"
                });
				}
			});
			
		}
		$("#questionDialog").css("overflow", "hidden");
		$("#closeButton").on("click", closeButtonHandler);
		$("#questionButton").on("click", questionButtonHandler);
    }

});
</script>
<div id="questionDialog" style="display:none;"></div>
<ul class="buttons" id ="buttonsArea">
<c:set var="space" value="false"/>
<c:if test="${pageDto.enableFullscreen}"><c:set var="space" value="true"/>
	<c:if test="${pageDto.fullscreen==false}">
		<li><a href="#" class="btn blue" onclick="window.open(SaigaiTask.PageURL.getUrl({fullscreen: true}), 'SaigaiTaskFullscreen');"><%=lang.__("Maximize")%></a></li>
	</c:if>
</c:if>
<c:if test="${pageDto.fullscreen}">
	<li><a href="#" class="btn blue" onclick="window.close();" id="fullscreen-close-button"><%=lang.__("Close")%></a></li>
</c:if>
<c:if test="${pageDto.pagetoggleButton!=null}"><c:set var="space" value="true"/>
	<li><a href="#" class="btn blue" onclick="SaigaiTask.PageURL.beforeMove('${pageDto.pagetoggleButton.first}');SaigaiTask.PageURL.override({pagetype: '${f:h(pageDto.pagetoggleButton.first)}'}).move();">${f:h(lang.__(pageDto.pagetoggleButton.second))}</a></li>
</c:if>
<c:if test="${space}">
	<li style="width:60px;">&nbsp;</li>
</c:if>
<c:set var="bbtncount" value="0"/>
<c:forEach var="e" varStatus="s" items="${bbuttonItems}">
	<c:if test="${buttonMap[e.pagebuttonid]!=null}"><%-- check valid setting --%>
	<c:set var="bbtncount" value="${bbtncount+1}"/>
	<li>
	<c:set var="enable" value="${e.enable}"/>
	<c:if test="${pagetype=='map' && e.pagebuttonid==11}"><c:set var="enable" value="${false}"/></c:if>
	<c:if test="${pagetype=='map' && e.pagebuttonid==17}"><c:set var="enable" value="${false}"/></c:if>
	<c:if test="${pagetype=='map' && e.pagebuttonid==19}"><c:set var="enable" value="${false}"/></c:if>
	<c:if test="${pagetype!='map' && e.pagebuttonid==20}"><c:set var="enable" value="${false}"/></c:if>
	<c:choose>
		<c:when test="${e.pagebuttonid==21}">
			<li style="width:60px;">&nbsp;</li>
		</c:when>
		<c:otherwise>
			<c:if test="${enable}">
				<c:set var="href" value="#"/>
				<c:if test="${not empty buttonMap[e.pagebuttonid].href}"><c:set var="href" value="${buttonMap[e.pagebuttonid].href}"/></c:if>
				<c:if test="${not empty e.href}"><c:set var="href" value="${e.href}"/></c:if>
				<c:if test="${not empty e.target}"><c:set var="target" value="target=\"${f:h(e.target)}\""/></c:if>
				<a href="${f:h(href)}" class="btn blue" ${target}>${buttonMap[e.pagebuttonid].name}</a>
			</c:if>
			<c:if test="${!enable}">
				<a href="#" class="btn lgray">${buttonMap[e.pagebuttonid].name}</a>
			</c:if>
		</c:otherwise>
	</c:choose>
	</li>
	</c:if>
</c:forEach>
</ul>
</div>