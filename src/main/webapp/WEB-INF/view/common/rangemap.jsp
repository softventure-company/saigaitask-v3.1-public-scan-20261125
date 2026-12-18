
<%-- 範囲指定地図ダイアログ --%>
<c:set var="openlayers" value="6" />
<%@include file="/WEB-INF/view/common/jsp_lang.jsp" %>
<script type="text/javascript" src="/SaigaiTask/admin-js/js/jquery.jqGrid.min.js"></script>
	<c:if test="${openlayers == 2}"><%-- V2.10 でopenlayers2 削除
	<link rel="stylesheet" type="text/css" href="${f:url('/js/OpenLayers/theme/default/style.tidy.css')}" />
<script type="text/javascript" src="${f:url('/js/OpenLayers/OpenLayers.js')}"></script>
	<script type="text/javascript" src="${f:url('/admin-js/js/map2.js')}"></script>--%>
</c:if>
<c:if test="${openlayers != 2}">
	<c:if test="${pagetype == 'list'}">
		<script src="${f:url('/js/ol6/ol.js')}"></script>
		<script src="${f:url('/js/ol6/ol6_wrapper.js')}"></script>
		<link type="text/css" href="${f:url('/js/ol6/ol.css')}" rel="stylesheet" />
		<link type="text/css" href="${f:url('/admin-js/css/ui.jqgrid.css')}" rel="stylesheet" />
		<script type="text/javascript" src="${f:url('/admin-js/js/jquery.jqGrid.min.js')}" ></script>
	</c:if>
	<script type="text/javascript" src="${f:url('/admin-js/js/map3.js')}"></script>
</c:if>
<script type="text/javascript">
var rangeMapExtent = null;
var rangeMapOnSet = null;

$(document).on(
	'click',
	'#btnSetMapArea',
	function(){
		// 関数呼び出し
		setMapArea();
	}
);

function setMapArea(){
<c:if test="${openlayers == 2}">
    var vector = getVectorLayer(mapobj_header);
    if (!vector || vector.length == 0)
        return;

    var bounds = vector[0].features[0].geometry.bounds;
    bounds = bounds.transform(new OpenLayers.Projection("EPSG:900913"), new OpenLayers.Projection("EPSG:4326"));
</c:if>
<c:if test="${openlayers != 2}">
	var bounds = mapobj_header.getBounds();
	if (!bounds)
		return;
</c:if>

    // 選択された範囲を設定する
	var x1 = bounds.left.toFixed(6);
	var x2 = bounds.right.toFixed(6);
	var y1 = bounds.top.toFixed(6);
	var y2 = bounds.bottom.toFixed(6);

    var wkt = "POLYGON((" +  x1 + " " + y1 + "," + x2 + " " + y1 + "," + x2 + " " + y2 + "," + x1 + " " + y2 + "," + x1 + " " + y1 + "))";
	rangeMapExtent.val(wkt);

	if (typeof rangeMapOnSet === 'function')
		rangeMapOnSet(wkt);

    $.jgrid.hideModal('#rangeMapModalDialog',{jqm:true});
}

function toggleMapArea(extent, openDiv, snapToMesh, callback, atCenter) {
	rangeMapExtent = extent;
	rangeMapOnSet = callback;
    var mapctrl = $('#rangeMapModalDialog');
    if(mapctrl.css('display') == 'block'){
        // 表示中は閉じて終わり
        $.jgrid.hideModal('#rangeMapModalDialog',{jqm:true});
        return;
    }

	popupRangMapDialog(openDiv, atCenter);

    if (mapobj_header == null || document.getElementById("mapPanel_header").children.length == 0) {
        mapobj_header = initMyMap("mapPanel_header", function(bounds) {
            $.jgrid.hideModal('#rangeMapModalDialog',{jqm:true});
        });

		// ２次メッシュに合わせる
		if (snapToMesh) {
			prepareDragBoxForMesh()
		}
    }

    removePolygon(mapobj_header);
    document.getElementById("rdoScroll").checked = true;
    getSearchBoxControl(mapobj_header)[0].deactivate();

    // 設定された範囲と適切な縮尺で表示
	var wkt = extent.val();
	if (isWKTPolygon(wkt)) {
		var box = parseWKTPologon(wkt);

		if (box) {
			var l = box.left;
			var r = box.right;
		    var b = box.bottom;
			var t = box.top;

			if(l != NaN && r != NaN && b != NaN && t != NaN &&
		       l >= -180 && l <= 180 && r >= -180 && r <= 180 &&
		       b >= -90 && b <= 90 && t >= -90 && t <= 90){
		        if(r < l){
		            var tmp = l;
		            l = r;
		            r = tmp;
		        }
		        if(t < b){
		            var tmp = b;
		            b = t;
		            t = tmp;
		        }

<c:if test="${openlayers == 2}">
				var c = new OpenLayers.LonLat((l+r)/2.0,(b+t)/2.0).transform(new OpenLayers.Projection("EPSG:4326"), new OpenLayers.Projection("EPSG:900913"));
		        var zl = analizeZoomLevel(l,b,r,t,mapobj_header);
				mapobj_header.setCenter(c,zl);
</c:if>
<c:if test="${openlayers != 2}">
				var c = [(l+r)/2.0, (b+t)/2.0];
		        var zl = analizeZoomLevel(l,b,r,t,mapobj_header);
				mapobj_header.setCenterByLonlat(c,zl);
</c:if>
		        addPolygonFromRect(l,b,r,t,mapobj_header);				//設定範囲を表示
		    }
	    }
	}
}

function prepareDragBoxForMesh() {
	var _this = mapobj_header.searchBoxControl;

	// handleEvent メッソドをオーバーライド
	_this.handleEvent = function(event) {
		if (event.type == 'pointerdown' || event.type == 'pointerdrag' || event.type == 'pointerup') {

			// ドラッグの起点をまたいで移動した場合の処理
			if (_this.direction && event.dragging) {
				var dirX = _this.direction[0];
				var dirY = _this.direction[1];
				var newDirX = event.coordinate[0] > _this.start[0] ? 0 : 1;
				var newDirY = event.coordinate[1] > _this.start[1] ? 0 : 1;
				if (dirX != newDirX || dirY != newDirY) {
					// メッシュに合わせる方向（切捨て/切上げ）を変更する
					_this.direction = [newDirX, newDirY];
					// 起点の位置を変更する
					var startEvent = _this.startEvent;
					var points = _this.startPoints;
					startEvent.pixel[0] = points[newDirX].pixel[0];
					startEvent.pixel[1] = points[newDirY].pixel[1];
					startEvent.coordinate[0] = points[newDirX].coordinate[0];
					startEvent.coordinate[1] = points[newDirY].coordinate[1];
				}
			}

			// ポインタ位置を含む区画の左下/右上の座標を計算する
			var coords = _this.getMap().getCoordinateFromPixel(event.pixel);
			var lonlat = ol.proj.transform(coords, "EPSG:3857", "EPSG:4326");
			var points = [[
				Math.floor(lonlat[0] * 8) / 8,
				Math.floor(lonlat[1] * 12) / 12
			], [
				Math.ceil(lonlat[0] * 8) / 8,
				Math.ceil(lonlat[1] * 12) / 12
			]].map(function(lonlat) {
				var coord = ol.proj.transform(lonlat, "EPSG:4326", "EPSG:3857");
				var pixel = _this.getMap().getPixelFromCoordinate(coord);
				return { coordinate: coord, pixel: pixel };
			});

			// 赤点が表示されるのを防ぐために pointerdown イベントの実行を保留する
			if (event.type == 'pointerdown') {
				_this.startPoints = points;
				_this.startEvent = event;
				_this.startDelayed = true;
				return false;
			}

			// 保留されている pointerdown イベントを実行する
			if (_this.startDelayed) {
				_this.startDelayed = false;
				var startEvent = _this.startEvent;
				var dirX = 0;
				var dirY = 1;
				_this.direction = [dirX, dirY];
				var points = _this.startPoints;
				startEvent.pixel[0] = points[dirX].pixel[0];
				startEvent.pixel[1] = points[dirY].pixel[1];
				startEvent.coordinate[0] = points[dirX].coordinate[0];
				startEvent.coordinate[1] = points[dirY].coordinate[1];
				var ret = ol.interaction.DragBox.prototype.handleEvent.call(_this, startEvent);
			}

			// 座標値とピクセル値を２次メッシュ上の位置に変更する
			if (_this.direction) {
				var dirX = 1 - _this.direction[0];
				var dirY = 1 - _this.direction[1];
				event.pixel[0] = points[dirX].pixel[0];
				event.pixel[1] = points[dirY].pixel[1];
				event.coordinate[0] = points[dirX].coordinate[0];
				event.coordinate[1] = points[dirY].coordinate[1];
			}
			return ol.interaction.DragBox.prototype.handleEvent.call(_this, event);
		}
		else {
			return ol.interaction.DragBox.prototype.handleEvent.call(_this, event);
		}
	};
}

var popupRangMapDialog = function (openDiv, atCenter) {

	if (!document.getElementById("rangeMapModalDialog")) {	//ダイヤログが2回作成されることを避ける。
		var dialogHtml = '';

		dialogHtml += "<table width='100%' border='0' cellspacing='0' cellpadding='0'>" ;
		dialogHtml += "<tr>" ;

		dialogHtml += "<td style='border: 0 !important; background-color: #CBCFE9 !important;'>" ;
		dialogHtml += "<%=lang.__("Base map")%>:"
		dialogHtml += "<select id='baselayer' name='baselayer'>" ;
		dialogHtml += "<option value = '0' ><%=lang.__("Geographical Survey Institute Tile")%></option>"
		dialogHtml += "<option value = '1' >OpenStreetMap</option>"
		dialogHtml += "</select>"
		dialogHtml += "</td>" ;

		dialogHtml += "</tr>" ;
		dialogHtml += "</table>" ;
		dialogHtml += "<div id='mapctrl_header' style='display:none; position:absolute; background-color:white;z-index:1000;'>" ;
		dialogHtml += "<div id='mapctrlinner_header'>" ;
		dialogHtml += "<div id='mapimgsizer_header'>" ;
		dialogHtml += "<div id='mapPanel_header'></div>" ;
		dialogHtml += "</div>" ;
		dialogHtml += "<table width='100%' border='0' cellspacing='0' cellpadding='0'>" ;
		dialogHtml += "<tr>" ;

		dialogHtml += "<td style='border: 0 !important; background-color: #CBCFE9 !important;'>" ;
		dialogHtml += "<input type='radio' id='rdoScroll' name='mapmoderadio' value='none1' checked='checked' onchange='getSearchBoxControl(mapobj_header)[0].deactivate()'><%=lang.__("Scroll")%>" ;
		dialogHtml += "<input type='radio' id='rdoRange' name='mapmoderadio' value='none2' onchange='getSearchBoxControl(mapobj_header)[0].activate()'><%=lang.__("Range specification")%>" ;
		dialogHtml += "</td>" ;

		dialogHtml += "<td align='right' style='border: 0 !important; background-color: #CBCFE9 !important;'>" ;
		dialogHtml += "<input id='btnSetMapArea' type='button' value='<%=lang.__("Proceed")%>' >" ;
		dialogHtml += "<input type='button' value='<%=lang.__("Cancel")%>' onclick='$.jgrid.hideModal(\"#rangeMapModalDialog\",{jqm:true})'>" ;
		dialogHtml += "</td>" ;

		dialogHtml += "</tr>" ;
		dialogHtml += "</table>" ;
		dialogHtml += "</div>" ;
		dialogHtml += "</div>" ;

		// ダイアログの位置
		var position = openDiv.position();
		var left = position.left + 350;
		var top = position.top;
		if (atCenter) {
		   left = position.left + (openDiv.outerWidth() - 600) / 2;
		   top = position.top + (openDiv.outerHeight() - 670) / 2;
	   }

		//ダイアログ作成
		$.jgrid.createModal(
			IDs = {
				themodal:'rangeMapModalDialog',
				modalhead:'rangeMapModalDialogHd',
				modalcontent:'rangeMapModalDialogCnt',
				scrollelm : ''
			},
			dialogHtml,
			{
				gbox:"#gbox_rangeMapModalDialog",
				jqModal:true,
				drag:true,
				resize:true,
				caption:'<%=lang.__("Range specification")%>',
				top: top,
				left: left,
				width:600,
				height: 670,
				closeOnEscape:true,
				zIndex:2000
			},
			'',
			'',
			true
		);
	}

	//ダイアログの表示
	$.jgrid.viewModal("#rangeMapModalDialog",{modal:true});

	$('#mapctrl_header').show();

	$("#rangeMapModalDialog").focus();

	$("#mapctrl_header").css("width", $("#rangeMapModalDialog").width());
	$("#mapctrl_header").css("height", $("#rangeMapModalDialog").height()-80);
	$("#mapctrlinner_header").css("width", "100%");
	$("#mapctrlinner_header").css("height", "100%");
	$("#mapimgsizer_header").css("width", "100%");
	$("#mapimgsizer_header").css("height", "100%");
	$("#mapPanel_header").css("width", "100%");
	$("#mapPanel_header").css("height", "100%");

	$('#rangeMapModalDialog').on('mouseup', function(){
		$("#mapctrl_header").css("width", $("#rangeMapModalDialog").width());
		$("#mapctrl_header").css("height", $("#rangeMapModalDialog").height()-80);
		mapobj_header.updateSize();
	});

	// 地理院タイルとOpenStreetMapの切替
	$('#baselayer').change(function() {
		mapobj_header.setBaseLayer(mapobj_header.layers[this.value]);
	});
};
</script>
