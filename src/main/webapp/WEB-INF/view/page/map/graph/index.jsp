<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
<jsp:include page="/WEB-INF/view/common/head.jsp"></jsp:include>
<script type="text/javascript" src="${f:url('/js/plotly-v1.49.0.min.js')}"></script>
<script type="text/javascript" src="${f:url('/js/plotly-locale-ja.js')}"></script>
<link rel="stylesheet" type="text/css" href="${f:url('/js/jquery-ui-1.10.3/themes/base/minified/jquery-ui.min.css')}" />
<link class="theme blue" rel="stylesheet" href="${f:url('/js/tablesorter-2.29.6/css/theme.blue.css')}">
<script type="text/javascript" src="${f:url('/js/tablesorter-2.29.6/js/jquery.tablesorter.min.js')}"></script>
<script type="text/javascript" src="${f:url('/js/tablesorter-2.29.6/js/jquery.tablesorter.widgets.min.js')}"></script>

<link rel="stylesheet" type="text/css" href="${f:url('/css/jquery.datetimepicker-2.3.7.css')}" />
<script type="text/javascript" src="${f:url('/js/jquery.datetimepicker.full.min-2.3.7.js')}"></script>

<link rel="stylesheet" href="${f:url('/css/style_w.css')}" type="text/css" />
<style type="text/css">
html body #content .link {
	color: blue;
	cursor: pointer;
}
th,td {
	padding: 3px;
	border: 1px solid #c5dbec;
}

@media print{
	.btn {display:none;}
}
</style>

<script type="text/javascript">
//印刷時、print.cssがあるとコンテンツ部分だけになるので、
//ページ全体を印刷するために print.css を外す
$("head link[href*='print.css']").remove();

Ext.onReady(function(){
	// 表示
	document.body.style.visibility="visible";
});
</script>
</head>
<body class="x-body" style="visibility: hidden;">
	<div class="ui-layout-north">
		<form:form id="graphForm" method="POST" action="${f:url('/page/map/ecommap/contents/graph')}" cssStyle="display:none;">
			mapId:<input type="text" name="mapId" value="${mapApiForm.mapId}" style="width:30px;"/>&nbsp;
			layer:<input type="text" name="layer" value="${mapApiForm.layer}" style="width:50px;"/>&nbsp;
			attrIds[0]:<input type="text" name="attrIds" value="${mapApiForm.attrIds[0]}" style="width:50px;"/>&nbsp;
			wkt[0]:<input type="text" name="wkt" value="${mapApiForm.wkt[0]}" style="width:100px;"/>&nbsp;
			<input type="submit" />
		</form:form>
	</div>
	<div id="content" class="ui-layout-center">
        <spring:hasBindErrors name="mapApiForm">
		<font color="red">
           <c:forEach var="error" items="${errors.allErrors}">
			<span><spring:message message="${error}" /></span><br/>
           </c:forEach>
		</font>
        </spring:hasBindErrors>
		<div id="graph" style=""></div>
	</div>
	<div class="ui-layout-south" style="overflow: hidden;/*hide scrollbar*/">
	</div>
<script type="text/javascript">//# sourceURL=/page/map/graph/index.jsp.js
/*
// jQuery Layout
var body = $(document.body);
body.layout({
	north: {
		closable: false,
		resizable: false
	},
	south: {
		closable: false,
		resizable: false
	},
	onresize: function() {
		// グラフリサイズ
		graph.resize();
	}
});
$(".ui-layout-pane", body).css("border", "none");
*/
$(window).on("resize", function() {
	graph.resize();
});

SaigaiTask.Graph = function(options) {
	this.initialize(options);
};
SaigaiTask.Graph.prototype = {

	options: null,

	initialize: function(options) {
		var me = this;
		me.options = options;
		me.div = options.div;
		var graphJSON = options.graphJSON;
		var traceNames = options.traceNames;
		var time = options.time;
		var type = options.type;
		var orientation = options.orientation;
		me.isHorizontal = !!orientation&&orientation=='h';
		var barmode = options.barmode;
		var stackgroup= options.stackgroup;

		// trace初期化
		var data = me.data = [];
		var traces = me.traces = {};
		for(var idx in traceNames) {
			var traceName = traceNames[idx];
			if(traceName==null) continue;
			me.createTrace(traceName);
		}
		// グラフ表示
		var layout = me.getLayout();

		var nameAttrId = options.nameAttrId;
		var valueAttrId = options.valueAttrId;
		var nameAttrIdx = null;
		var valueAttrIdx = null;

		var featureResultList = graphJSON;
		var total = featureResultList[0][0];
		var limit = featureResultList[0][1];
		var offset = featureResultList[0][2];
		if(0<total) {
			var init = false;
			for(var idx in featureResultList[1]) {
				var featureResult = featureResultList[1][idx];
				var layerId = featureResult[0];
				var featureId = featureResult[1];
				var geomArray = featureResult[2];
				var attrArray = featureResult[3];
				//var fileArray = featureResult[4];
				//var metaArray = featureResult[5];

				// 名称属性とグラフデータ表示属性のインデックスを初期化する
				if(init==false) {
					for(var attrArrayIdx in attrArray) {
						var attr = attrArray[attrArrayIdx];
						var attrId = attr[0];
						var attrName = attr[1];
						var attrValue = attr[2];
						var dataType = attr[3];
						if(attrId==nameAttrId) {
							nameAttrIdx = attrArrayIdx;
						}
						if(attrId==valueAttrId) {
							valueAttrIdx = attrArrayIdx;
							//layout.title = attrName;
						}
						if(nameAttrIdx!=null && valueAttrIdx!=null) break;
					}
				}

				var name = attrArray[nameAttrIdx][2];
				var value = attrArray[valueAttrIdx][2];
				
				var trace = data[0];
				trace.x.push(name);
				trace.y.push(value);
			}
		}

		var config = {
			locale: 'ja',
			displaylogo: false,
			displayModeBar: true,
			showSendToCloud: false,
			modeBarButtonsToRemove: ['sendDataToCloud', 'autoScale2d', 'hoverClosestCartesian', 'hoverCompareCartesian', 'lasso2d', 'select2d']
			// ウィンドウリサイズでレイアウト自動調整　※うまく動かない
			//responsive: true
		};
		
		//me.resize();
		Plotly.newPlot('graph', data, layout, config); //autosizable:true, showSendToCloud:false});
	},

	createTrace: function(traceName) {
		var me = this;
		var options = me.options;
		var type = options.type;
		var orientation = options.orientation;
		var stackgroup = options.stackgroup;
		var traces = me.traces;
		var data = me.data;
		var trace = traces[traceName] = {
			//x: me.times,
			x: [],
			y: [],
			name: traceName,
			type: type,
			// v:縦、h:横
			orientation: orientation,
			// ホバー時の表示テキスト
			hoverinfo: 'x+y+name',
			// 棒グラフのテキストが見切れる問題対応
			cliponaxis: false,
			// 積み上げ面グラフのスタックグループ
			stackgroup: stackgroup
		};
		// デフォルトは縦棒の想定
		// 横棒にする場合はx/yを入れ替え
		if(me.isHorizontal) {
			var values = trace.y;
			trace.y = trace.x;
			trace.x = values;
		}
		data.push(trace);
		return trace;
	},
	
	getLayout: function() {
		var layout = {
			//barmode:barmode,
			//autosize:true,
			width: document.body.clientWidth,
			height: document.body.clientHeight,
			margin: {
				l: 30,
				r: 30,
				b: 50,
				t: 30,
				pad: 0
			},
			xaxis: {
				tickangle: -45
			    //hoverformat: '.4f'
			    //range: [0, 10],
			    //fixedrange: true
			}
		};
		
		// margin.b でX軸ラベルの高さが決まる
		// 画面サイズの1/3(上限200px)までとする 
		var maxBottom = (layout.height-layout.margin.t)/3;
		maxBottom = Math.min(maxBottom, 200);
		if(layout.margin.b<maxBottom) {
			layout.margin.b = maxBottom;
		}
		
		return layout;
	},
	
	resize: function() {
		var me = this;
		var div = me.div;
	   	var parent = div.parent();
	   	
	   	// 一旦非表示にする
		div.css("visibility", "hidden");

		//var height = parent.height()-2;
	   	//div.css("height", height);
		//Plotly.Plots.resize(div.get(0));
		
		Plotly.relayout(me.div.get(0).id, me.getLayout());

		div.css("visibility", "visible");
	}
};			
//グラフ初期化
//SaigaiTask.PageURL.setInitParams(${pageDto.formJSON});
var graph = new SaigaiTask.Graph({
	div: $("#graph"),
	graphJSON: ${graphJSON},
	times: null, // ${times},
	traceNames: ${traceNames},
	type: 'bar',
	//barmode: SaigaiTask.PageURL.params.barmode,
	//orientation: SaigaiTask.PageURL.params.orientation,
	//stackgroup: SaigaiTask.PageURL.params.stackgroup,
	//time: SaigaiTask.PageURL.params.time
	nameAttrId: '${nameAttrId}',
	valueAttrId: '${mapApiForm.attrIds[0]}'
});

//$(".button", body).button();
$('.datetimepicker').datetimepicker({
	controlType: 'select'
});
</script>

</body>
</html>
