<!DOCTYPE html>
<%@include file="../common/lang_resource.jsp" %>
<html class="sp-html">
  <head>
    <meta http-equiv="content-type" charset="utf-8" />
    <meta name="viewport" content="width=device-width,initial-scale=1,user-scalable=no" />
    <meta name="_csrf" content="${_csrf.token}" />
    <meta name="_csrf_header" content="${_csrf.headerName}" />
    <script src="${f:url('/js/jquery-1.12.5-sec.min.js')}"></script>
    <script src="${f:url('/js/jquery-ui-1.10.3/ui/minified/jquery-ui.min.js')}"></script>
    <script type="text/javascript">
    var SaigaiTask = {
        contextPath: "<%=request.getContextPath()%>",
    };
    $(document).ready(function(){
        var token = $("meta[name='_csrf']").attr("content");
        var header = $("meta[name='_csrf_header']").attr("content");
        $(document).ajaxSend(function(e, xhr, options) {
            xhr.setRequestHeader(header, token);
        });
        SaigaiTask.ajaxcsrfToken = token;
    });
    </script>

    <!-- Google Maps API -->
	<c:if test="${loginDataDto.geocoder=='GOOGLE'}">
      <script type="text/javascript">
      var jsHost = (("https:" == document.location.protocol) ? "https://" : "http://");
      // 無償プランのAPIキー
      var googleApiKey = '<%=jp.ecom_plat.map.db.MapDB.getMapDB().getOption("GOOGLE_API_KEY")%>';
      googleApiKey = googleApiKey=='null' ? '' : googleApiKey.trim();
      // 有償プランのクライアントID
      var googleClientId = '<%=jp.ecom_plat.map.db.MapDB.getMapDB().getOption("GOOGLE_CLIENT_ID")%>';
      googleClientId = googleClientId=='null' ? '' : googleClientId.trim();
      var auth = 0<googleClientId.length ? '&client='+googleClientId : '&key='+googleApiKey;
      document.write(unescape("%3Cscript src='" + jsHost + "maps.google.com/maps/api/js?v=3.23&sensor=false&region=JP"+auth+"' type='text/javascript'%3E%3C/script%3E"));
      </script>
	  <script type="text/javascript">
	  if(google.maps.version.match("^3.36")==null) {
		  console.error("Google Maps API version: "+google.maps.version+" not support!"
				       +"\nSupport version: 3.36");
	  }
      </script>
	</c:if>

    <script src="${f:url('/js/ext-4.2.1.883/ext-all.js')}"></script>
    <script src="${f:url('/js/ext-4.2.1.883/ux/DataView/LabelEditor.js')}"></script>
    <script src="${f:url('/js/ext-4.2.1.883/ux/DataView/DragSelector.js')}"></script>
    <script src="${f:url('/js/ext-4.2.1.883/locale/ext-lang-ja.js')}"></script>
    <script src="${f:url('/js/ol6/ol.js')}"></script>
    <script src="${f:url('/js/ol6/ol6_wrapper.js')}"></script>
    <script src="${f:url('/js/ol6/olgm.js')}"></script>
    <script src="${f:url('/js/ol6/proj/proj4.js')}"></script>
    <script src="${f:url('/js/ol6/proj/defs.js')}"></script>
    <script src="${f:url('/js/ol6/format/Memo.js')}"></script>
    <script src="${f:url('/js/noty/jquery.noty.js')}"></script>
    <script src="${f:url('/js/noty/layouts/top.js')}"></script>
    <script src="${f:url('/js/noty/themes/default.js')}"></script>
    <script src="${f:url('/js/saigaitask.pageurl.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/ol/control/CenterCursor.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/ol/source/GSI.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/ol/source/GeoSpaceCDS.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/ol/interaction/Transform.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/ol/sp/interaction/Transform.js')}"></script>
	<script src="${f:url('/js/SaigaiTaskJS6/lib/falutil.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Class.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/sp/Map.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/EcommapInfo.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/Icon.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/Layer.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/Layer/Type.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/Layer/LayerInfo.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/Layer/AttrInfo.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/Layer/WMSLayer.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/Layer/GoogleLayer.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/Layer/WebtisLayer.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/Layer/XYZLayer.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/Layer/OSMLayer.js')}"></script>
	<script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/Layer/CDSLayer.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/Layer/Memo.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/Layer/DrawLayer.js')}"></script>
	<script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/Layer/TimeSeriesType.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/sp/Map/Layer/SpDrawLayer.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/control.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/control/SnapControl.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/util.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/util/CommonUtil.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/API.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/view.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/view/ContentsFormPanel.js')}" id="ContentsFormPanel"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/sp/Map/view/SpContentsFormPanel.js')}" id="ContentsFormPanel"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/sp/Map/view/SpContentsFormWindow.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/view/ContentsFileFormPanel.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/view/DrawToolbar.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/sp/Map/view/SpDrawToolbar.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/sp/Map/view/SpMeasure.js')}"></script>
    <script src="${f:url('/js/saigaitask.sp.js')}"></script>
    <script src="${f:url('/js/saigaitask.locationinfo.js')}"></script>

    <script type="text/javascript">
    // 地図画面の登録フォーム（SpContentsFormPanel）で公開フラグで本部権限チェックがあるため追加
    Ext.apply(SaigaiTask.Page, {
    	/**
	 	 * 本部権限フラグ
	 	 * @type {Boolean}
	 	 */
		headoffice: ${f:h(loginDataDto.headoffice)}
	});

    $(function() {
        <c:if test="${!empty mapDto}">
		SaigaiTask.sp.initialize('sp-map', ${mapDto.ecommapInfoJSON}, ${pageDto.formJSON});
        <c:if test="${!empty loginDataDto.registername and pageDto.locationInfoConfig != null}">
        SaigaiTask.locationInfo.start(${pageDto.locationInfoConfig}, ${mapForm.mapid}, ${loginDataDto.moving});
        </c:if>
        </c:if>
        <c:if test="${empty mapDto}">
		SaigaiTask.sp.initialize('sp-map');
        </c:if>
    });
    </script>

    <link rel="stylesheet" type="text/css" href="${f:url('/js/jquery-ui-1.10.3/themes/base/minified/jquery-ui.min.css')}" />
    <link rel="stylesheet" type="text/css" href="${f:url('/css/btn.css')}">
    <link rel="stylesheet" type="text/css" href="${f:url('/js/ol6/ol.css')}">
    <link rel="stylesheet" type="text/css" href="${f:url('/js/ext-4.2.1.883/resources/css/ext-all.css')}">
    <link rel="stylesheet" type="text/css" href="${f:url('/js/ext-4.2.1.883/resources/css/data-view.css')}">
    <link rel="stylesheet" type="text/css" href="${f:url('/css/sp.css')}">

  </head>

  <body class="sp-body">
    <div class="sp-div-top">

      <%-- ヘッダ部 --%>
      <div class="sp-div-header">
        <%-- タイトル --%>
        <div class="sp-title">
		  ${pageDto.menuprocessInfos[0].menutaskInfos[0].menutaskmenuInfos[0].menuInfo.name}
		</div>
        <%-- ハンバーガーメニュー --%>
        <div class="sp-hamburger">
          <div></div>
          <div></div>
          <div></div>
        </div>
      </div>

      <%-- メニューと地図 --%>
      <div class="sp-div-main">
        <ul class="sp-ul-menu sp-div-slide">
          <%-- 第１階層メニュー --%>
          <c:forEach var="process" varStatus="s" items="${pageDto.menuprocessInfos}">
            <%-- メニュー項目が１個の場合は非表示 --%>
		    <c:if test="${pageDto.menuprocessInfos.size() > 1}">
              <c:set var="menu" value="${process.menutaskInfos[0].menutaskmenuInfos[0].menuInfo}" />
              <li class="sp-li" data-id="${f:h(menu.id)}" data-name="${f:h(menu.name)}">
                <span>${f:h(process.name)}</span>
                <ul class="sp-ul-submenu">
		    </c:if>
            <%-- 第２階層メニュー --%>
            <c:forEach var="task" varStatus="s2" items="${process.menutaskInfos}">
              <%-- メニュー項目が１個の場合は非表示 --%>
		      <c:if test="${process.menutaskInfos.size() > 1}">
                <c:set var="menu" value="${task.menutaskmenuInfos[0].menuInfo}" />
                <li class="sp-li" data-id="${f:h(menu.id)}" data-name="${f:h(menu.name)}">
                  <span>${f:h(task.name)}</span>
                  <ul class="sp-ul-submenu">
              </c:if>
              <%-- 第３階層メニュー --%>
              <c:forEach var="taskmenu" varStatus="s3" items="${task.menutaskmenuInfos}">
                <%-- メニュー項目が１個の場合は非表示 --%>
		        <c:if test="${task.menutaskmenuInfos.size() > 1}">
                  <c:set var="menu" value="${taskmenu.menuInfo}" />
                  <li class="sp-li" data-id="${f:h(menu.id)}" data-name="${f:h(menu.name)}">
                    <span>${f:h(menu.name)}</span>
                  </li>
				</c:if>
              </c:forEach>
		      <c:if test="${process.menutaskInfos.size() > 1}">
                  </ul>
                </li>
              </c:if>
            </c:forEach>
		    <c:if test="${pageDto.menuprocessInfos.size() > 1}">
                </ul>
              </li>
            </c:if>
          </c:forEach>
          <li class="sp-li-buttons">
            <div id="sp-registername">${loginDataDto.registername}</div>
			<c:if test="${not empty pageDto.movebyOptions}">
              <div id="sp-moveby-div">
                <img id="sp-moveby-img" src="${pageDto.ecommapURL}map/map/images/directions_car_filled_blue900_24dp.png">
			    <select id="sp-moveby-select" class="x-form-text">
			      <c:forEach var="e" varStatus="s" items="${pageDto.movebyOptions}">
				    <option value="${e}"<c:if test="${e==loginDataDto.moveby}"> selected</c:if>> ${f:h(e)} </option>
			      </c:forEach>
			    </select>
              </div>
			</c:if>
          </li>
        </ul>
        <%-- 地図 --%>
        <div id="sp-map">
          <c:if test="${!empty mapDto}">
            <%-- tips 「＋に追加」 --%>
            <div id="sp-plus-tips">
              <div class="sp-center-icon">
                <div class="sp-ci-1"></div>
                <div class="sp-ci-2"></div>
                <div class="sp-ci-3"></div>
                <div class="sp-ci-4"></div>
              </div>
              <div class="sp-tips-text" >
                に追加
              </div>
            </div>
            <%-- ＋ボタン --%>
	        <div id="sp-plus-button">
              <div id="sp-plus-button-inner">
                <div id="sp-plus-button-plus">
                  <div id="sp-plus-button-hor"></div>
                  <div id="sp-plus-button-ver"></div>
                </div>
              </div>
            </div>
            <%-- アニメーション用の矢印 --%>
            <img id="sp-animation-arrow" class="standby" src="${f:url('/js/SaigaiTaskJS6/css/icons/editing.png')}">
          </c:if>
		</div>
      </div>
    </div>
  </body>
</html>
