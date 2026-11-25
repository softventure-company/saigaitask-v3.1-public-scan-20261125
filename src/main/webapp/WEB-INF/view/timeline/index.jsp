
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
<meta charset="utf-8" /><meta name="_csrf" content="${_csrf.token}" />
<meta name="_csrf_header" content="${_csrf.headerName}" />
<link rel="stylesheet" href="${f:url('/css/jquery.tablesorter/style.css')}" />
<link rel="stylesheet" href="${f:url('/css/jquery-ui-timepicker-addon.css')}" />
<link rel="stylesheet" href="${f:url('/css/screen.css')}" type="text/css" media="screen" title="default" />
<link rel="stylesheet" href="${f:url('/css/timeline.css')}" />

<style type="text/css">
	body{
	}
	
	div.timeline-axis {
		background-color: #e3e3e3;
	}
	
	div.timeline-event-content {
		text-align: center;
	}
	div.timeline-groups-axis {
		background-color: #b0c4de;
	}
	
	div.groupchild {
		margin-left: 1em;
	}
		
	div.spacegroup {
		background-color: transparent;
		border-color: transparent;
	}
	
	div.togglebtn {
		background-color: #e3e3e3;
		border : 1px solid #888888;
		display: inline-block;
		height : 1.5em;
		margin-left: 1em;
		text-align: center;
		width : 1.5em;
		cursor: pointer;
	}
	
	div.errormessage{
		color : red;
	}
</style>

<script type="text/javascript" src="${f:url('/js/jquery-1.12.5-sec.min.js')}"></script>
<script type="text/javascript" src="${f:url('/js/tablesorter-2.28.5/js/jquery.tablesorter.js')}"></script>
<script type="text/javascript" src="${f:url('./js/timeline.js')}"></script>
<script type="text/javascript" src="${f:url('./js/timeline-custam.js')}"></script>
<script type="text/javascript" src="${f:url('./js/timeline-locales.js')}"></script>
<script type="text/javascript" src="${f:url('./js/timeline-locales-custam.js')}"></script>

<script type="text/javascript">

	var timeline;
	var tempdata;

	//表示期間の最小値
	var mindate = new Date("${startdisasterdate}");
	mindate.setHours(mindate.getHours()-1) ;
	

	// 表示機関の最大値
	var maxdate = new Date("${enddisasterdate}");
	maxdate.setHours(maxdate.getHours() + 1);

	//トグルボタンの開閉モード
	var togglemode = [];
	var settogle = [];

	// 表示用JSONデータ
	var stockdata = ${jarray};

	// タイムライン表示オプション
	var options = {
		animate : false,
		axisOnTop : true,
		editable : false,
		eventMargin :20,
		eventMarginAxis : 0,
		groupsOrder : false,
		groupMinHeight : 20,
		height : 'auto',
		locale : 'ja',
		max : maxdate,
		min : mindate,
		minHeight : 10,
		selectable : false,
		unselectable : true ,
		showCustomTime : true ,
		showMajorLabels : true,
		showMinorLabels : true,
// 		stackEvents : false,
		style : 'dot',
		width : '100%',
		zoomMax : 1000 * 60 * 60 * 24 * 31 * 6,
		zoomMin : 1000 * 60 * 60
	};

	// トグルボタンの開閉の初期化
	function initToggle(){
		for(var i =0; i < ${menucount}+1; i++){
			togglemode[i] = 0;
		};
		
	}

	// 表示用JSONデータを設定する	
	function setDisplayData(dispdata, stockdata) {
		$(stockdata).each(function(i, e) {
			if (1 == e.dispmode) {
				$(e.data).each(function(j, el) {

					var checkdate = new Date(el.start);

					if(el.end!= null){
						el.end = new Date(el.end)	
						
						if(checkdate < mindate){
							el.start = mindate;
						}else{
							el.start = checkdate;
						}
						
					}else{
						el.start = checkdate;
					}
				
					
					dispdata.push(el);
				})
			}
		})
	}

	// イベントの色をDBから取得した値で設定する
	function setTimelineColor() {

		var colorjsonlist = ${colorjsonlist};

		$(colorjsonlist).each(function(i, e) {
			var classname = e.classname;
			var colorcord = e.colorcord;
			
			$('.' + classname).each(function(i, e) {
				$(e).css({
					'background-color' : colorcord
				});
			})
		});

	}

	// イベントのグループ表示状態を設定する
	function setDispMode(tmode, dmode) {
		if (0 == tmode) {

			dmode = 1;
			tmode = 1;

		} else {

			dmode = 0;
			tmode = 0;
		}

		return [ tmode, dmode ]
	}

	function setStartLine(timeline) {
		
		timeline.setCustomTime("${startdisasterdate}");
		$('.timeline-customtime').css('cursor', 'default');
		
	}
	function onrengechanged() {
		
		for(var i =1; i < ${menucount}+1; i++){
			
			$('#togglebtn'+i).data({
				'tnum': i,
				'tmode' : togglemode[i]
				});

			if($('#togglebtn'+i).data['tmode'] == 1){
				$('#togglebtn'+i).text("－");
			}
		};
	}
	
	// タイムラインを生成する
	function createTimeline() {

		timeline = new links.Timeline(document.getElementById('mytimeline1'),options);

		var dispdata = [];
		
		setDisplayData(dispdata, stockdata);

		links.events.addListener(timeline, 'rangechanged', onrengechanged);

		timeline.draw(dispdata);
		setStartLine(timeline);
		setTimelineColor();
		initToggle();
	}

	var _resizeEvent;
	var _interval = Math.floor(1000 / 60 * 10);

	$(document).ready(
			function() {
				var token = $("meta[name='_csrf']").attr("content");
				var header = $("meta[name='_csrf_header']").attr("content");

				
				// ウィンドウリサイズ時にタイムラインも画面幅に合わせて表示を調整する
				$(window)
				.on('resize',function() {
					clearTimeout(_resizeEvent);
					_resizeEvent = setTimeout(function() {
						
						timeline.setVisibleChartRangeAuto();
						
						$('#timeline-dialog', parent.document)
							.css({
								'width' : '100%'
							})
							
						
					}, _interval);
					
				});
				
				$(document)
				.ajaxSend(function(e, xhr, options) {
					xhr.setRequestHeader(header, token);
				})
				.on('click','.togglebtn', function() {
					// トグルボタンが押されたら地物の表示を切り替える
					var dispdata = [];
					
					for(var i =1; i < ${menucount}+1; i++){
						
						$('#togglebtn'+i).data({
							'tnum': i,
							'tmode' : togglemode[i]
							});
						
					};
					
					var tnum = 0;
					tnum = $('#' + this.id).data('tnum');

					
					
					if('togglebtn9' == (this.id)){
						settogle = setDispMode(togglemode[tnum-1],stockdata[3*tnum-4].dispmode);
						stockdata[3*tnum-4].dispmode = settogle[1];

					}else{
						settogle = setDispMode(togglemode[tnum-1],stockdata[3*tnum-2].dispmode);
						stockdata[3*tnum-2].dispmode = settogle[1];
					}

					togglemode[tnum-1] = settogle[0];
					
					// 表示データ設定
					setDisplayData(dispdata, stockdata);
					
					timeline.setCustomTime("${startdisasterdate}");
					timeline.draw(dispdata);
					setTimelineColor();

					if(togglemode[tnum-1] == 1){
						$('#' + this.id).text("－");
						
						$('#' + this.id).data({
							'tmode' : togglemode[tnum-1]
						})
					}
					
				})
				
				createTimeline();
			});
</script>

<style>
</style>
</head>
<body>
	<div id="contents">
		<div id="errormessage" class="errormessage">
			<c:forEach var="v" varStatus="s" items="${errorMessages }">
				<c:if test="${not empty v}">
					エラー：<c:out value="${v}" /><br>
				</c:if>
			</c:forEach>
		</div>
		
		<div id="mytimeline1"></div>
	</div>
</body>
</html>
