<%/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
%>
<%@include file="/WEB-INF/view/common/jsp_lang.jsp" %>

	<!-- 地図機能のcss -->
	<link rel='stylesheet' type='text/css' href="${f:url('/js/SaigaiTaskJS6/css/map.css')}"/>


	<c:if test="${loginDataDto.geocoder=='GOOGLE'}">
	<!-- Google Maps API -->
	<!-- version 指定なしなら最新versionとなる. 指定したものがない場合も最新バージョンとなる.メジャーバージョンだけの場合は一番古いバージョンになる. -->
	<!-- 19/06/27 support version: 3.36 -->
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

	<!-- OL6 -->
	<script src="${f:url('/js/ol6/ol.js')}"></script>
	<script src="${f:url('/js/ol6/ol6_wrapper.js')}"></script>
	<script src="${f:url('/js/ol6/olgm.js')}"></script>
	<script src="${f:url('/js/ol6/proj/proj4.js')}"></script>
	<script src="${f:url('/js/ol6/proj/defs.js')}"></script>

	<style type="text/css" media="all">
	@import "${f:url('/js/ol6/ol.css')}";
	@import "${f:url('/js/ol6/olgm.css')}";
	@import "${f:url('/js/ol6/css/HomeButton.css')}";
	@import "${f:url('/js/ol6/css/popup.css')}";
	</style>

	<!-- 地図機能のJavascript -->
	<script type="text/javascript" src="${f:url('/js/SaigaiTaskJS6/lib/falutil.js')}"></script>
	<script type="text/javascript" src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask.js')}"></script>
	<!-- <script type="text/javascript" src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask-debug-all.js')}"></script> -->
	<!-- <script type="text/javascript" src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask-min.js')}"></script> -->

	<script type="text/javascript" src="${f:url('/js/saigaitask.page.js')}"></script>
	<script type="text/javascript" src="${f:url('/js/saigaitask.page.map.js')}"></script>
	<script type="text/javascript" src="${f:url('/js/saigaitask.page.filter.js')}"></script>
	<script type="text/javascript" src="${f:url('/js/saigaitask.page.parentfid.js')}"></script>
	<!-- 意志決定支援のJavascript -->
	<script type="text/javascript" src="${f:url('/js/saigaitask.page.decisionSupport.js')}"></script>
	<script type="text/javascript">SaigaiTask.timesliderConf = ${!empty pageDto.timesliderConf ? pageDto.timesliderConf : 'null'}</script>
	<script type="text/javascript" src="${f:url('/js/saigaitask.page.timeslider.js')}"></script>

	<!-- TableSorter -->
	<link rel="stylesheet" type="text/css" href="${f:url('/css/jquery.tablesorter/style.css')}" />
	<script type="text/javascript" src="${f:url('/js/tablesorter-2.28.5/js/jquery.tablesorter.js')}"></script>

	<!-- Clearinghouse Search Dialog -->
	<link rel="stylesheet" type="text/css" href="${f:url('/css/getRecordsResponseMap.css')}" />
	<script type="text/javascript">//# sourceURL=/page/map/head.jsp-Ckan.js
<c:if test="${!loginDataDto.useCkan && !geotiff_addmap}">
	<jsp:include page="/WEB-INF/view/admin/grid/clearinghousesearch_form.jsp"></jsp:include>
	// ボタンの設定
	ClearingHouse_cswInsertMap = false;
	ClearingHouse_addMapPage = true;
	<%-- 2021/12/24 全ての地図に追加を無効化 
	ClearingHouse_addAllMapPage = true;
	--%>
</c:if>
<c:if test="${loginDataDto.useCkan || geotiff_addmap}">
	<jsp:include page="/WEB-INF/view/admin/grid/ckansearch_form.jsp"></jsp:include>
	// ボタンの設定
	Ckan_insertMap = false;
	Ckan_addMapPage = true;
	<%-- 2021/12/24 全ての地図に追加を無効化 
	Ckan_addAllMapPage = true;
	--%>
	Ckan_geotiff_tab = ${geotiff_addmap};
	Ckan_ckan_tab = ${loginDataDto.useCkan}; // CKANが使えないならクリアリングハウスタブは非表示
</c:if>
	</script>

	<!-- グラフ表示 -->
	<script type="text/javascript" src="${f:url('/js/plotly-v1.49.0.min.js')}"></script>
	<script type="text/javascript" src="${f:url('/js/plotly-locale-ja.js')}"></script>

	<%-- 範囲設定地図 --%>
	<jsp:include page="/WEB-INF/view/common/rangemap.jsp" />
