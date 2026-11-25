<!DOCTYPE html>
<html class="sp2-html">
  <head>
    <meta charset="utf-8" />
    <meta name="viewport" content="width=device-width,initial-scale=1" />
    <meta name="_csrf" content="${_csrf.token}" />
    <meta name="_csrf_header" content="${_csrf.headerName}" />
    <script src="${f:url('/js/jquery-1.12.5-sec.min.js')}" type="text/javascript"></script>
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

        <%-- 20261007 SV UPDATE START --%>
        <%--
        // 下位メニューを表示する
        <c:if test="${menuid==MENUID_KYUUJO}">
	    $('#sp2-menu').hide();
	    $('#kyuujo-menu').show();
	    </c:if>
        <c:if test="${menuid==MENUID_BUSSI}">
	    $('#sp2-menu').hide();
	    $('#bussi-menu').show();
	    </c:if>
        --%>
        // 画面（div）の切り替え
        var pages = ['#sp2-menu', '#kyuujo-menu', '#kyuujo-sub', '#bussi-menu', '#sonota-menu'];
        var showPage = function(id) {
            $(pages.join(',')).hide();
            $(id).show();
        };

        // 救助の種別（hinan=避難の手助け、bussi=物資を依頼）
        var kind = '${f:h(param.kind)}';
        var setKind = function(k) {
            kind = k;
            $('#kyuujo-sub-title').text(k == 'bussi' ? '物資を依頼する' : '避難の手助けを求める');
        };

        // 戻ってきたときは下位メニューを表示する
        <c:if test="${menuid==MENUID_KYUUJO}">
        if (kind) { setKind(kind); showPage('#kyuujo-sub'); } else { showPage('#kyuujo-menu'); }
	    </c:if>
        <c:if test="${menuid==MENUID_BUSSI}">
        showPage('#bussi-menu');
	    </c:if>
        <c:if test="${menuid==MENUID_SONOTA}">
        showPage('#sonota-menu');
	    </c:if>
        <%-- 20261007 UPDATE END --%>

        // 画面遷移
        var goto = function(url) {
            $('.sp2-loading').show();
            location.href = url;
        };

        <%-- 20261007 SV UPDATE START --%>
        <%--
        // 「救助を求める」
        $('#kyuujo').on('click', function() {
            $('#sp2-menu').hide();
            $('#kyuujo-menu').show();
        });

        // 救助：「今の場所に救助要請」
        $('#kyuujo-ima').on('click', function() {
            goto("${f:url('/sp2/map/ima')}?menuid=${MENUID_KYUUJO}");
        });

        // 救助：「地図から場所を指定」
        $('#kyuujo-tizu').on('click', function() {
            goto("${f:url('/sp2/map/tizu')}?menuid=${MENUID_KYUUJO}");
        });

        // 救助：「状況地図（救助）」
        $('#kyuujo-joukyou').on('click', function() {
            goto("${f:url('/sp2/map/joukyou')}?menuid=${MENUID_KYUUJO}");
        });

        // 「物資情報」
        $('#bussi').on('click', function() {
            $('#sp2-menu').hide();
            $('#bussi-menu').show();
        });

        // 物資：「物資情報を提供」
        $('#bussi-teikyou').on('click', function() {
            goto("${f:url('/sp2/map/teikyou')}?menuid=${MENUID_BUSSI}");
        });

        // 物資：「状況地図（物資）」
        $('#bussi-joukyou').on('click', function() {
            goto("${f:url('/sp2/map/joukyou')}?menuid=${MENUID_BUSSI}");
        });

        // 「その他」
        $('#sonota').on('click', function() {
            goto("${f:url('/sp2/map/teikyou')}?menuid=${MENUID_SONOTA}");
        });

        // 「状況地図」
        $('#joukyou').on('click', function() {
            goto("${f:url('/sp2/map/joukyou')}?menuid=${MENUID_ALL}");
        });

        // 「メニューに戻る」
        $('div.return-menu').on('click', function(evt) {
		    $('#kyuujo-menu,#bussi-menu').hide();
		    $('#sp2-menu').show();
            evt.preventDefault();
        });
        --%>
        var mapUrl = function(page, menuid, kind) {
            return "${f:url('/sp2/map/')}" + page + "?menuid=" + menuid + (kind ? "&kind=" + kind : "");
        };

        // メニュー
        $('#kyuujo').on('click', function() { showPage('#kyuujo-menu'); });
        $('#bussi').on('click', function() { showPage('#bussi-menu'); });
        $('#sonota').on('click', function() { showPage('#sonota-menu'); });
        $('#joukyou').on('click', function() { goto(mapUrl('joukyou', ${MENUID_ALL})); });
        $('#mylist').on('click', function() { goto("${f:url('/sp2/mylist')}"); });

        // 助けを求める
        $('#kyuujo-hinan').on('click', function() { setKind('hinan'); showPage('#kyuujo-sub'); });
        $('#kyuujo-bussi').on('click', function() { setKind('bussi'); showPage('#kyuujo-sub'); });
        $('#kyuujo-ima').on('click', function() { goto(mapUrl('ima', ${MENUID_KYUUJO}, kind)); });
        $('#kyuujo-tizu').on('click', function() { goto(mapUrl('tizu', ${MENUID_KYUUJO}, kind)); });
        $('#kyuujo-nyuuryoku').on('click', function() { goto(mapUrl('nyuuryoku', ${MENUID_KYUUJO}, kind)); });
        $('#kyuujo-joukyou').on('click', function() { goto(mapUrl('joukyou', ${MENUID_KYUUJO}, kind)); });
        $('#kyuujo-sub-back').on('click', function() { showPage('#kyuujo-menu'); });

        // 物資を提供する
        $('#bussi-ima').on('click', function() { goto(mapUrl('ima', ${MENUID_BUSSI})); });
        $('#bussi-tizu').on('click', function() { goto(mapUrl('tizu', ${MENUID_BUSSI})); });
        $('#bussi-nyuuryoku').on('click', function() { goto(mapUrl('nyuuryoku', ${MENUID_BUSSI})); });
        $('#bussi-joukyou').on('click', function() { goto(mapUrl('joukyou', ${MENUID_BUSSI})); });

        // その他 伝えたいこと
        $('#sonota-ima').on('click', function() { goto(mapUrl('ima', ${MENUID_SONOTA})); });
        $('#sonota-tizu').on('click', function() { goto(mapUrl('tizu', ${MENUID_SONOTA})); });
        $('#sonota-nyuuryoku').on('click', function() { goto(mapUrl('nyuuryoku', ${MENUID_SONOTA})); });
        $('#sonota-joukyou').on('click', function() { goto(mapUrl('joukyou', ${MENUID_SONOTA})); });

        // 「メニューに戻る」
        $('div.return-menu').on('click', function(evt) {
            showPage('#sp2-menu');
            evt.preventDefault();
        });
        <%-- 20261007 UPDATE END --%>
    });
    </script>

    <body class="sp2-body">

      <%-- 20261007 SV UPDATE START --%>
      <%-- （元のメニュー。JSPコメントは入れ子にできないため、元の見出しコメントは「--」を外して残している）
      [メニュー]
      <div id="sp2-menu" class="sp2-page-div">
        <div class="sp2-title">メニュー</div>
        <input type="button" id="kyuujo" class="sp2-button" value="救助を求める">
        <input type="button" id="bussi" class="sp2-button" value="物資情報">
        <input type="button" id="sonota" class="sp2-button" value="その他 伝えたいこと">
        <input type="button" id="joukyou" class="sp2-button" value="状況地図">
      </div>

      [救助]
      <div id="kyuujo-menu" class="sp2-page-div" style="display:none;">
        <div class="sp2-title">救助を求める</div>
        <input type="button" id="kyuujo-ima" class="sp2-button" value="今の場所に救助要請">
        <input type="button" id="kyuujo-tizu" class="sp2-button" value="地図から場所を指定">
        <input type="button" id="kyuujo-joukyou" class="sp2-button" value="状況地図（救助）">
        <div class="sp2-title return-menu">メニューに戻る</div>
      </div>

      [物資]
      <div id="bussi-menu" class="sp2-page-div" style="display:none;">
        <div class="sp2-title">物資情報</div>
        <input type="button" id="bussi-teikyou" class="sp2-button" value="物資情報を提供">
        <input type="button" id="bussi-joukyou" class="sp2-button" value="状況地図（物資）">
        <div class="sp2-title return-menu">メニューに戻る</div>
      </div>
      --%>

      <%-- メニュー --%>
      <div id="sp2-menu" class="sp2-page-div">
        <div class="sp2-title">メニュー</div>
        <input type="button" id="kyuujo" class="sp2-button" value="助けを求める">
        <input type="button" id="bussi" class="sp2-button" value="物資を提供する">
        <input type="button" id="sonota" class="sp2-button" value="その他 伝えたいこと">
        <input type="button" id="joukyou" class="sp2-button" value="状況地図">
        <input type="button" id="mylist" class="sp2-button" value="過去の自分の投稿一覧">
        <div class="sp2-links">
          <c:if test="${not empty INFO_URL}">
            <a class="sp2-link" href="${f:h(INFO_URL)}" target="_blank" rel="noopener">情報提供先一覧</a>
          </c:if>
        </div>
      </div>

      <%-- 助けを求める --%>
      <div id="kyuujo-menu" class="sp2-page-div" style="display:none;">
        <div class="sp2-title">助けを求める</div>
        <input type="button" id="kyuujo-hinan" class="sp2-button" value="避難の手助けを求める">
        <input type="button" id="kyuujo-bussi" class="sp2-button" value="物資を依頼する">
        <div class="sp2-title return-menu">メニューに戻る</div>
      </div>

      <%-- 助けを求める：場所の指定方法 --%>
      <div id="kyuujo-sub" class="sp2-page-div" style="display:none;">
        <div id="kyuujo-sub-title" class="sp2-title">避難の手助けを求める</div>
        <input type="button" id="kyuujo-ima" class="sp2-button" value="今の場所で要請">
        <input type="button" id="kyuujo-tizu" class="sp2-button" value="地図から場所を指定">
        <input type="button" id="kyuujo-nyuuryoku" class="sp2-button" value="入力して場所を指定">
        <input type="button" id="kyuujo-joukyou" class="sp2-button" value="状況地図">
        <div id="kyuujo-sub-back" class="sp2-title">戻る</div>
      </div>

      <%-- 物資を提供する --%>
      <div id="bussi-menu" class="sp2-page-div" style="display:none;">
        <div class="sp2-title">物資情報</div>
        <input type="button" id="bussi-ima" class="sp2-button" value="今の場所で提供">
        <input type="button" id="bussi-tizu" class="sp2-button" value="地図から場所を指定">
        <input type="button" id="bussi-nyuuryoku" class="sp2-button" value="入力して場所を指定">
        <input type="button" id="bussi-joukyou" class="sp2-button" value="状況地図">
        <div class="sp2-links">
          <c:if test="${not empty INFO_URL}">
            <a class="sp2-link" href="${f:h(INFO_URL)}" target="_blank" rel="noopener">情報提供先一覧</a>
          </c:if>
        </div>
        <div class="sp2-title return-menu">メニューに戻る</div>
      </div>

      <%-- その他 伝えたいこと --%>
      <div id="sonota-menu" class="sp2-page-div" style="display:none;">
        <div class="sp2-title">その他の情報</div>
        <input type="button" id="sonota-ima" class="sp2-button" value="今の場所で共有">
        <input type="button" id="sonota-tizu" class="sp2-button" value="地図から場所を指定">
        <input type="button" id="sonota-nyuuryoku" class="sp2-button" value="入力して場所を指定">
        <input type="button" id="sonota-joukyou" class="sp2-button" value="状況地図">
        <div class="sp2-links">
          <c:if test="${not empty INFO_URL}">
            <a class="sp2-link" href="${f:h(INFO_URL)}" target="_blank" rel="noopener">情報提供先一覧</a>
          </c:if>
        </div>
        <div class="sp2-title return-menu">メニューに戻る</div>
      </div>
      <%-- 20261007 UPDATE END --%>

      <%-- ローディング表示 --%>
      <div class="sp2-loading" style="display:none;"></div>
    </body>
</html>
