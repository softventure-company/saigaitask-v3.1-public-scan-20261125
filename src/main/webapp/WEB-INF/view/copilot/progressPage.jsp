<!DOCTYPE html>
<html>

<head>
    <title>Progress Page</title>
    <meta charset="utf-8" />
    <link rel="stylesheet" href="${f:url('/css/copilot.css')}" />
</head>
<script type="text/javascript" src="${f:url('/js/jquery-1.12.5-sec.min.js')}"></script>
<script type="text/javascript" src="${f:url('/js/ui.common.js')}"></script>
<script type="text/javascript" src="${f:url('/js/tablesorter-2.28.5/js/jquery.tablesorter.js')}"></script>
<script type="text/javascript">
    $(function () {
        const questionId = $("#questionId").val();
        console.log("questionId: " + questionId);
        console.log("url=", "${f:url('/copilot/progress')}");
        startProgressTimer(questionId);
    });
    function startProgressTimer(questionId) {
        var interval = setInterval(function () {
            $.ajax({
                url: "${f:url('/copilot/progress')}",
                type: "GET",
                data: { questionId: questionId },
                success: function (data) {
                    $("#progressDialog").show();
                    $("#progressText").text(
                        data.progress + "%"
                    );
                    $("#questionLater").text(
                        data.questionText
                    );
                    if (data.status === "Completed") {
                        console.log("Progress completed with status: " + data.status);
                        clearInterval(interval);
                        var query = new URLSearchParams({
                            questionId: questionId
                        });
                        window.location.href =
                            "${f:url('/copilot/map')}?" + query.toString();
                        //$("#progressDialog").hide();
                    } else if (data.status === "Error" || data.status === "undefined") {
                        console.log("Progress failed with status: " + data.status);
                        clearInterval(interval);
                        $("#progressHeader").html("進捗取得中に<br>エラーが発生しました。");
                        $("#progressText").hide();
                        $("#error").show();
                    }
                },
                error: function (xhr, status, error) {
                    console.error("Error occurred while fetching progress: " + error);
                    clearInterval(interval);
                    $("#progressHeader").html("進捗取得中に<br>エラーが発生しました。");
                }
            });
        }, 3000);
    }

</script>


<body>
    <div class="container">
        <img src="${f:url('/images/copilot/yoko_standerd_b.svg')}" alt="コパイロット" class="copilot-image" />
        <p>自然言語で質問すると、必要な状況マップを表示します。</p>
        <div class="copilot-question-container">
            <div class="copilot-question-label">質問を入力</div>
            <form id="copilotForm" method="post" action="${f:url('/copilot/askLater')}">
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
                <input type="hidden" id="returnUrl" name="returnUrl" value="${param.returnUrl}" />
                <textarea id="questionLater" name="question" rows="4" cols="50"
                    placeholder="＜後段処理用＞質問内容を入力してください"></textarea>
                <button type="button" disabled>🔍実行</button>
            </form>
        </div>
        <div id="progressDialog" style="display:none;">
            <div class="progress-content">
                <h3 id="progressHeader">相談内容解析中...</h3>
                <div id="progressText">0%</div>
                <button id="error" hidden onclick="window.close();">前の画面に戻る</button>
            </div>
        </div>
        <input type="hidden" id="questionId" value="${questionId}">
        <input type="hidden" id="returnUrl" value="${param.returnUrl}">
    </div>

</body>


</html>