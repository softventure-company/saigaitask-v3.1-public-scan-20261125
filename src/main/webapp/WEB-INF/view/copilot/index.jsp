
<%
	/* Copyright (c) 2013 National Research Institute for Earth Science and
	 * Disaster Prevention (NIED).
	 * This code is licensed under the GPL version 3 license, available at the root
	 * application directory.
	 */
%>
<%@ page import="jp.ecom_plat.map.util.FormUtils"%>
<%@include file="../common/lang_resource.jsp"%>
<!DOCTYPE html>
<html>

<head>
    <meta charset="utf-8" />
    <meta name="_csrf" content="${_csrf.token}" />
    <meta name="_csrf_header" content="${_csrf.headerName}" />
    <link rel="stylesheet" href="${f:url('/css/screen.css')}" type="text/css" media="screen"
        title="default" />
    <link rel="stylesheet" href="${f:url('/css/copilot.css')}" />
    <link rel="stylesheet" type="text/css"
        href="${f:url('/js/jquery-ui-1.10.3/themes/base/minified/jquery-ui.min.css')}" />
    <link rel="stylesheet" type="text/css" href="${f:url('/js/jquery.marquee/css/jquery.marquee.min.css')}">
</head>

            <body>
                <script type="text/javascript" src="${f:url('/js/jquery-1.12.5-sec.min.js')}"></script>
                <script type="text/javascript" src="${f:url('/js/ui.common.js')}"></script>
                <script type="text/javascript"
                    src="${f:url('/js/tablesorter-2.28.5/js/jquery.tablesorter.js')}"></script>
                <script>
                    function openNewTab() {
                        window.parent.$('#copilot-dialog').dialog('close');
                        var pageURL = window.parent.SaigaiTask && window.parent.SaigaiTask.PageURL;
                        var time = pageURL && pageURL.params ? pageURL.params.time : "";
                        $("#timeslider").val(time || "");
                        $.ajax({
                            url: "${f:url('/copilot/askLater')}",
                            type: "POST",
                            data: $("#copilotForm").serialize(),
                            success: function (data) {
                                $("#container").hide();
                                const questionId = data.questionId;
                                const progressUrl = "${f:url('/copilot/progressPage')}";
                                const query = new URLSearchParams({
                                    questionId: questionId
                                });
                                window.open(progressUrl + "?" + query.toString(), "_blank");
                                console.log("Starting progress timer for questionId: " + questionId);
                            },
                            error: function (xhr, status, error) {
                                console.error("Error occurred while starting progress timer: " + error);
                            }
                        });
                    }
                </script>
                <div class="container">
                    <img src="${f:url('/images/copilot/yoko_standerd_b.svg')}" alt="コパイロット" class="copilot-image" />
                    <p><%=lang.__( "自然言語で質問すると、必要な状況マップを表示します。" )%></p>
                    <div class="copilot-question-container">
                        <div class="copilot-question-label"><%=lang.__( "質問を入力" )%></div>
                        <form id="copilotForm" method="post" action="${f:url('/copilot/askLater')}">
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
                            <input type="hidden" id="returnUrl" name="returnUrl" value="${param.returnUrl}" />
                            <input type="hidden" id="timeslider" name="time" value="" />
                            <textarea id="questionLater" name="question" rows="4" cols="50"
                                placeholder="<%=lang.__( "質問内容を入力してください" )%>"></textarea>
                            <button type="button" onclick="openNewTab()">🔍実行</button>
                        </form>
                    </div>
                    <div id="progressDialog" style="display:none;">
                        <div class="progress-content">
                            <h3><%=lang.__( "相談内容解析中..." )%></h3>
                            <div id="progressText">0%</div>
                        </div>
                    </div>
                    <input type="hidden" id="questionId" value="${questionId}">
                </div>
            </body>

            </html>