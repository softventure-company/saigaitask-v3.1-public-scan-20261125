<%@ page import="jp.ecom_plat.map.util.FormUtils" %>
<%@include file="../common/lang_resource.jsp" %>
<!DOCTYPE html>
<html class="sp2-html">
  <head>
    <meta charset="utf-8" />
    <meta name="viewport" content="width=device-width,initial-scale=1" />
    <title>${f:h(loginForm.systemname)}</title>

    <script src="${f:url('/js/jquery-1.12.5-sec.min.js')}" type="text/javascript"></script>
    <script type="text/javascript" src="${f:url('/js/jquery-ui-1.10.3/ui/minified/jquery-ui.min.js')}"></script>
    <link rel="stylesheet" type="text/css" href="${f:url('/css/sp2.css')}"  type="text/css" />

    <script type="text/javascript">
    $(function() {

        // フォントサイズを設定
        var setFontSize = function() {
            var fontSize = $(window).height() * 0.018 + $(window).width() * 0.004;
            $('html').css('font-size', fontSize + 'px');
        };
        window.addEventListener("resize", function(e) {
            setFontSize();
        });
        setFontSize();

        // 「はじめる」
        $('#sp2-hajimeru').on('click', function() {
            $('#loginForm').submit();
        });
    });
    </script>
  </head>

  <c:if test="${empty errors}">
    <body class="sp2-body">

      <%-- トップ画面 --%>
  	  <div id="sp2-page-top" class="sp2-page-div">
	    <div class="sp2-title">Xedge 簡易入力サイト</div>
        <input type="button" id="sp2-hajimeru" class="sp2-button" value="はじめる">
        <div>
          <div class="sp2-small-title">情報提供先</div>
          <p class="sp2-text1">久留米 市民の会</p>
        </div>
      </div>

      <form:form modelAttribute="loginForm">
	    <form:hidden path="currenttab" value="0" id="currenttab" />
	    <form:hidden path="localgovinfoid"/>
	    <form:hidden path="returnpath"/>
	    <form:hidden path="type"/>
	    <form:hidden path="registername" value="" />
	    <form:hidden path="unitid" value="${sp2LoginName}" />
	    <form:hidden path="mode" value="2" />
	    <form:hidden path="password2" value="${sp2LoginPassword}" />
	    <form:hidden path="langCode" value="ja" />
	    <input type="hidden" name="loginusual" value="LOGIN">
      </form:form>
	  <div style="color:red;">${f:h(errors)}</div>
    </body>
  </c:if>

  <c:if test="${not empty errors}">
    <body>
	  <div style="color:red;">${f:h(errors)}</div>
    </body>
  </c:if>
</html>
