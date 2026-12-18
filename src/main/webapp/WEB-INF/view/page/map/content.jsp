<%/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
%>
<%@include file="/WEB-INF/view/common/jsp_lang.jsp" %>
<c:choose>
<c:when test="${requestScope.copilotStandalone eq true}">
<!DOCTYPE html>
<html>
<head>
	<meta charset="UTF-8" />
	<meta name="viewport" content="width=device-width, initial-scale=1" />
	<jsp:include page="/WEB-INF/view/common/head.jsp" />
	<c:if test="${not empty googleMapsApiUrl}">
		<script src="${f:h(googleMapsApiUrl)}"></script>
	</c:if>
	<script type="text/javascript">
		window.copilotGoogleOverlayReady = !!(window.google && window.google.maps
			&& typeof window.google.maps.Map === "function"
			&& typeof window.google.maps.OverlayView === "function");
	</script>
	<link rel="stylesheet" href="${f:url('/js/SaigaiTaskJS6/css/map.css')}" />
	<link rel="stylesheet" href="${f:url('/js/ol6/ol.css')}" />
	<link rel="stylesheet" href="${f:url('/js/ol6/olgm.css')}" />
	<link rel="stylesheet" href="${f:url('/js/ol6/css/HomeButton.css')}" />
	<link rel="stylesheet" href="${f:url('/js/ol6/css/popup.css')}" />
	<script src="${f:url('/js/ol6/ol.js')}"></script>
	<script src="${f:url('/js/ol6/ol6_wrapper.js')}"></script>
	<script src="${f:url('/js/ol6/olgm.js')}"></script>
	<script src="${f:url('/js/ol6/proj/proj4.js')}"></script>
	<script src="${f:url('/js/ol6/proj/defs.js')}"></script>
	<script src="${f:url('/js/SaigaiTaskJS6/lib/falutil.js')}"></script>
	<script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask.js')}"></script>
	<script src="${f:url('/js/saigaitask.page.js')}"></script>
	<script src="${f:url('/js/saigaitask.page.map.js')}"></script>
	<style>
		html, body { width: 100%; height: 100%; margin: 0; overflow: hidden; }
		body { display: flex; flex-direction: column; }
		#content_head { flex: 0 0 auto; display: flow-root; max-height: 25%; overflow: auto; }
		#map-status { flex: 0 0 auto; max-height: 20%; overflow: auto; color: #9c2c2c; overflow-wrap: anywhere; }
		#content { flex: 1 1 0; min-height: 0; position: relative; display: flex; flex-direction: column; }
		#content > #inputform { flex: 1 1 0; min-height: 0; position: relative; }
		#map { width: 100%; height: 100%; }
		#content_footer { flex: 0 0 auto; display: flow-root; max-height: 30%; overflow: auto; padding: 5px; border-top: 1px solid #ccc; background: #fff; }
	</style>
</head>
<body>
<script type="text/javascript">btn.init();</script>
<div id="content">
<div id="map-status" role="status" hidden></div>
<div id="inputform"><div id="map"></div></div>
</div>
<footer id="content_footer">
	<jsp:include page="/WEB-INF/view/common/footer.jsp">
		<jsp:param name="copilot" value="true" />
	</jsp:include>
</footer>
<script type="text/javascript">
$(function() {
	$("#url-button").on("click", function(event) {
		event.preventDefault();
		var url = window.location.href;
		var dialog = $("<div>").css("text-align", "center");
		$("<input>", { type: "text", readonly: true }).val(url).css("width", "100%").appendTo(dialog);
		$("<input>", { type: "button", value: lang.__("Copy to clipboard") }).appendTo(dialog).on("click", function() {
			var button = $(this);
			if (navigator.clipboard) {
				navigator.clipboard.writeText(url).then(function() {
					button.val(lang.__("Copy to clipboard<!--2-->"));
				}, function() {
					alert(lang.__("Could not copy to clipboard due to browser restrictions."));
				});
			} else {
				alert(lang.__("Could not copy to clipboard due to browser restrictions."));
			}
		});
		dialog.dialog({
			title: lang.__("URL display"), modal: true,
			width: Math.min(560, window.innerWidth - 24),
			close: function() { $(this).dialog("destroy").remove(); }
		});
	});
});
</script>
<script type="text/javascript">
Ext.onReady(function() {
	var status = $("#map-status");
	var initialized = false;
	status.text(lang.__("Loading...")).prop("hidden", false);
	$.ajax({
		url: "${f:url('/page/map/copilotInfo')}",
		type: "GET",
		dataType: "json",
		data: { questionId: "${questionId}" }
	}).done(function(options) {
		if (!options || !options.mapInfo || !Array.isArray(options.copilotGeoJsonLayers)) {
			status.text(lang.__("Failed to load map.")).prop("hidden", false);
			return;
		}
		SaigaiTask.Map.prepareGoogleMaps(options).done(function() {
			if (initialized) return;
			initialized = true;
			try {
				$("#copilot-question").text(options.questionText || "");
				var initParams = { questionId: "${questionId}", copilot: true, fullscreen: true };
				if (options.time) initParams.time = options.time;
				SaigaiTask.PageURL.setInitParams(initParams);
				SaigaiTask.Page.fullscreen = true;
				SaigaiTask.Page.othermenu = true;
				SaigaiTask.Page.training = options.training;
				SaigaiTask.Page.headoffice = false;
				SaigaiTask.Edit.slimers = [];
				SaigaiTask.Page.Map({
					standalone: true,
					ecommapInfoOption: options,
					copilotGeoJsonLayers: options.copilotGeoJsonLayers,
					coordinateDecimal: options.coordinateDecimal == null ? 6 : options.coordinateDecimal,
					geocoder: options.geocoder,
					collapsed: window.innerWidth < 600
				});
				status.prop("hidden", true);
				if (options.missingLayers && options.missingLayers.length > 0) {
					status.text("Layers unavailable in this map: " + options.missingLayers.join(", ")).prop("hidden", false);
				} else if (options.copilotGeoJsonLayers.length === 0) {
					status.text("No matching results.").prop("hidden", false);
				}
				if (options.googleMapsUnavailable) {
					var warning = status.prop("hidden") ? "" : status.text() + " ";
					status.text(warning + "Google Maps is unavailable. Other layers are still displayed.").prop("hidden", false);
				}
				var copilotMap = window.map;
				var mainpanel = copilotMap.components.mainpanel;
				if (mainpanel) {
					mainpanel.getExpandSize = function() {
						return { width: $("#inputform").width(), height: $("#inputform").height() };
					};
				}
				var resizeMap = function() {
					if (copilotMap.resize) copilotMap.resize();
					copilotMap.map.updateSize();
				};
				resizeMap();
				if (window.ResizeObserver) {
					var contentResize = new ResizeObserver(resizeMap);
					contentResize.observe(document.getElementById("inputform"));
				}
			} catch (error) {
				status.text(lang.__("Failed to load map.")).prop("hidden", false);
				console.error("Failed to initialize Copilot map", error);
			}
		});
	}).fail(function(xhr) {
		if (xhr.status === 403) {
			status.text("この相談は別の災害で行われたものです。該当の災害に切り替えてから開いてください。").prop("hidden", false);
			return;
		}
		status.text(lang.__("Failed to load map.")).prop("hidden", false);
	});
});
</script>
</body>
</html>
</c:when>
<c:otherwise>
	<link type="text/css" media="screen" href="${f:url('/admin-js/css/ui.jqgrid.css')}" rel="stylesheet" />
	<link type="text/css" media="screen" href="${f:url('/css/style_adminjqgrid.css')}" rel="stylesheet" />
	<script type="text/javascript" src="${f:url('/admin-js/js/jquery.jqGrid.min.js')}" ></script>
	<script type="text/javascript" src="${f:url('/admin-js/js/i18n/grid.locale-ja.js')}" ></script>
	<script type="text/javascript" src="${f:url('/admin-js/js/utils.js')}" ></script>
	<script type="text/javascript" src="${f:url('/js/saigaitask.filtering.js')}" ></script>

	<font color="red"><ul><c:forEach var="msg" items="${sessionScope['action_errors']}"><li><c:out value="${msg}" escapeXml="false"/></li></c:forEach><c:remove var="action_errors" scope="session" /></ul></font>

<script type="application/json" id="slimerDto">${f:h(fal:json(slimerDto))}</script>
<script type="application/json" id="copilotGeoJsonLayers">${f:h(fal:json(copilotGeoJsonLayers))}</script>
<div id="inputform">
	<div id="map"></div>
	<c:if test="${pageDto.menuInfo.menutypeid == 27}">
	<jsp:include page="../postingphotomap/posting.jsp"></jsp:include>
	</c:if>
</div>

<c:if test="${pageDto.mapVisible == '1'}">
	<link rel="stylesheet" type="text/css" href="${f:url('/css/jquery.tablesorter/style.css')}" />
	<script type="text/javascript" src="${f:url('/js/jquery-ui-timepicker-addon.js')}"></script>
	<c:if test='${lang.getLangCode().equals("ja")}'>
	<script type="text/javascript" src="${f:url('/js/jquery-ui-timepicker-ja.js')}"></script>
	</c:if>
	<script type="text/javascript">//# sourceURL=/page/map/content.jsp.js
		const params = new URLSearchParams(window.location.search);
		var initMapPage = false;
		SaigaiTask.Layout.body.on("oninitcontentlayout", function() {
			if(!initMapPage) {
				// 地図ページのJavaScriptを初期化
				initMapPage = true;
				// 地図の高さを jQuery Layout の高さに合わせる
				$("#map").height($("#content_main").height());
				SaigaiTask.Page.Map({
					ecommapInfoOption: ${empty mapDto.ecommapInfoJSON ? "null" : mapDto.ecommapInfoJSON},
					copilotGeoJsonLayers: JSON.parse(SaigaiTask.decode_h($("#copilotGeoJsonLayers").text())),
					updateTimeFormat: "${pageDto.updateTimeFormat}",
					filterlayer: "${f:h(mapDto.filterlayer)}",
					coordinateDecimal: ${f:h(mapDto.coordinateDecimal)},
					geocoder: "${loginDataDto.geocoder}"
				});
				//map.ecommaps[0].moveToMyLocation();
			}

		});


		$(function() {
			const params = new URLSearchParams(window.location.search);
			if (params.get("copilot") === "true" && params.get("fullscreen") !== "true") {
				window.location.replace(SaigaiTask.PageURL.getUrl({fullscreen: true}));
			}
			//for 一括変更
			slimerDto = JSON.parse(SaigaiTask.decode_h($("#slimerDto").text()));
			// 一括変更の初期化
			SaigaiTask.Edit.slimers = [];
			if(!!slimerDto.slimerInfos) {
				var first = true;
				// TODO: 編集レイヤが複数ある場合の一括変更対応
				window.editableLayer = slimerDto.slimerInfos.length;
				for(var idx in slimerDto.slimerInfos) {
					var slimerInfo = slimerDto.slimerInfos[idx];
					slimer = new SaigaiTask.Edit.Slimer(slimerInfo);
					slimer.dialog.bind("slimersuccess", function(evt) {
						// 地図のリロード
						map.reload();
					});
					if(first) {
						first = false;
						SaigaiTask.Edit.slimer = slimer;
						SaigaiTask.Edit.slimer.dialog.attr("id", "slimer-dialog");
					}
					SaigaiTask.Edit.slimers.push(slimer);
				}
			}
			// 一括変更ボタンのハンドラを上書き
			var defaultSlimerDialog = window.slimerDialog;
			window.slimerDialog = function() {
				var selectFeatureControl = map.controls.selectFeatureControl;
				if(selectFeatureControl.window!=null && !selectFeatureControl.window.window.isHidden()) {
					selectFeatureControl.onClickSlimerButton();
				}
				else {
					if(1<SaigaiTask.Edit.slimers.length) {
						// TODO: 編集可能なレイヤが複数ある場合
						$("<div><%=lang.__("Since two or more editable layers are set,<br>bulk change function not in service.")%><br></div>").dialog({
							title: "<%=lang.__("Bulk change")%>",
							minWidth: 400,
							maxHeight: 500,
							modal: true
						});
					}
					else {
						defaultSlimerDialog();
					}
				}
			};

			// フィルタリング初期化
			SaigaiTask.Page.Filter.size = ${fn:length(pageDto.menuInfo.filterInfoList)};
			SaigaiTask.Page.Filter.nofilter  = ${filterDto==null && 0<fn:length(pageDto.menuInfo.filterInfoList)};
			SaigaiTask.Page.Filter.nofilter |= ${filterDto!=null && filterDto.filterInfoId==0};
			SaigaiTask.Page.Filter.nofilter |= ${filterDto!=null && filterDto.conditionValue.has("nofilter") && filterDto.conditionValue.get("nofilter")};
			SaigaiTask.Page.filter = new SaigaiTask.Page.Filter();
			// 検索イベントハンドラを定義
			SaigaiTask.Page.filter.events.on("search", function(event, filterInfo, searchResult){
				try {
					var conditionValueActual = searchResult.conditionValueActual;
					var ecommap = map.ecommaps[0];
					var layerInfo = ecommap.layerInfoStore[conditionValueActual.layerId];
					layerInfo.spatialLayers = !!conditionValueActual.spatiallayer ? conditionValueActual.spatiallayer : null;
					//layerInfo.params.spatiallayers = !!layerInfo.spatialLayers ? JSON.stringify(layerInfo.spatialLayers) : "[]";
					if(layerInfo.spatialLayer!=null) {
						layerInfo.spatialLayer.layerInfo.spatialLayers = layerInfo.spatialLayers;
						layerInfo.spatialLayer.params.spatiallayers = !!layerInfo.spatialLayers ? JSON.stringify(layerInfo.spatialLayers) : "[]";
					}
					// 空間検索条件があれば範囲表示チェックボックスを表示させる
					if(0<filterInfo.id) {
						$("#filter-gray-ck,label[for=filter-gray-ck]").show();
						if(!!layerInfo.spatialLayers) {
							$("#filter-spatial-ck,label[for=filter-spatial-ck]").show();
						}
					}

					// フィルター解除の場合
					var nofilter = !!conditionValueActual.nofilter ? conditionValueActual.nofilter : false;
					if(nofilter) {
						$("#filter-gray-ck,label[for=filter-gray-ck]").hide();
						$("#filter-spatial-ck,label[for=filter-spatial-ck]").hide();
					}

					// 一括変更対応
					if(!!SaigaiTask.Edit.slimers) {
						// リロード時に前回の一括変更ダイアログがあった場合はtargetIdsを更新する
						for(var idx in SaigaiTask.Edit.slimers) {
							var slimer = SaigaiTask.Edit.slimers[idx];
							slimer.targetIds = searchResult.filteredFeatureIds;
						}
					}

					// 地図のリロード
					map.redrawContentsLayer(0);
				} catch(e) {
					alert("<%=lang.__("Failed to reload filter conditions.")%>")
					console.error(e);
				}
			});
			// フィルタ件数の更新
			var total = "${filterDto.total}";
			var filteredNum = "${fn:length(filterDto.filteredFeatureIds)}";
			if(SaigaiTask.Page.Filter.nofilter) {
				SaigaiTask.Page.filter.getFilterNameEl().text("<%=lang.__("Cancel<!--4-->")%>");
				SaigaiTask.Page.filter.getFilterNumEl().text(" [ "+addFigure(total)+"<%=lang.__("Items")%> ]");
				$("#filter-gray-ck,label[for=filter-gray-ck]").hide();
			}
			else {
				$("#filter-gray-ck,label[for=filter-gray-ck]").show();
				if($.isNumeric(total) && $.isNumeric(filteredNum)) {
					var sum = parseInt(total);
					//var filterNum = sum - parseInt(filteredNum);
					var filterNum = parseInt(filteredNum);
					SaigaiTask.Page.filter.getFilterNumEl().text(MessageFormat.format(" <%=lang.__("({0} items / {1} items)")%>", filterNum, sum));
				}
			}

			//グレー表示On/Offチェックボックスの表示/非表示
			//alert($("#filter-gray-ck-div").css("display"));
			var filterIds = "${f:h(mapDto.filterlayer)}";
			//alert(filterIds);
			// フィルター解除の場合でもフィルターを表示させる
			//var showFilterDiv = $("#filter-gray-ck") && filterIds.length>0;
			var showFilterDiv = $("#filter-gray-ck") && 0<SaigaiTask.Page.Filter.size;
			if(showFilterDiv){
				$("#filter-gray-ck-div").css("display","block");
			}else{
				$("#filter-gray-ck-div").css("display","none");
			}

			//情報の登録ボタン表示のOn/Off
			var addable = "${addable}" == "true";
			if(!addable){
				disableButton("#add-button",BUTTON_MODE_ONCLICK);
			}

			//一括変更ボタン表示のOn/Off
			var slimer = "${slimer}" == "true";
			if(!slimer){
				disableButton("#slimer-button",BUTTON_MODE_CLICK);
			}

			// 意思決定支援モードなら推定避難者数に応じて矢印表示を行う
			if(SaigaiTask.PageURL.initParams.decisionsupport){
				SaigaiTask.Page.decisionSupport = new SaigaiTask.DecisionSupport("map");
			}
		});

		<%-- メタデータ更新通知がONの場合にクリアリングハウス更新通知する --%>
		<c:if test="${loginDataDto.groupInfo.metadatapopup}">
		<%-- 17/05/17の依頼により、災害未起動時はクリアリングハウス更新通知をOFFにする --%>
		<c:if test="${0<loginDataDto.trackdataid}">
		// <%-- 最近追加・更新されたメタデータを定期的に検索 --%>
		SaigaiTask.Map.initCheckNewMetadata(${pageDto.metadataInterval},
			${fal:json(excludeMetadataIds)} // <%-- 除外するメタデータIDリスト --%>
		);
		</c:if>
		</c:if>

		//一覧の関数だが、マップ側で呼ばれたら地図コンテンツを更新する。
		function reloadlist(data) {
			map.redrawContentsLayer(0);
			$('#content').unmask();
		}
		function reload(){
			$('#content').mask("Loading...");
			SaigaiTask.PageURL.updateSummaryMap();
			// 地図のリロード
			map.redrawContentsLayer(0);
		}

	</script>

	<div id="newmetadatalist" style="display: none;"></div><%-- あたらしいメタデータを表示するダイアログ --%>

	<%-- CSVファイル出力、地図ページからは実行しないが、ボタンは表示されてしまうのでとりあえず対応 --%>
	<div id="csv-dialog" title="<%=lang.__("CSV file output")%>" style="display:none;">
		<div>
			<%=lang.__("Execute to output CSV file on list page.")%>
		</div>
	</div>
</c:if>
<c:if test="${pageDto.mapVisible == '0'}">
	<span><%=lang.__("Map not displayed due to no map-display mode. Click \"map display\" on the menu to show map.")%></span>
</c:if>
</c:otherwise>
</c:choose>

