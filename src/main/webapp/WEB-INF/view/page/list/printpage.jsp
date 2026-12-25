<%/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
%>
<%@ page import="jp.ecom_plat.map.util.FormUtils" %>
<%@include file="../../common/lang_resource.jsp" %>
<link rel="stylesheet" href="${f:url('/css/detail2.css')}"  type="text/css" media="screen" title="default" />
<link rel="stylesheet" href="${f:url('/css/mapprint.css')}" type="text/css" media="print">
<script type="text/javascript" src="${f:url('/js/ol6/ol.js')}"></script>
<jsp:include page="/WEB-INF/view/common/head.jsp"></jsp:include>
<jsp:include page="../map/content.jsp" />
<style type="text/css">
<!--
#label_green{
  background-image: none;
  background-color: lime;
  color: black;
}
#printmap {
	width:100%;
	height:80%;
	padding:0;
	margin:0;
}
#detailTable {
	margin:0px;
	width:100%;
	page-break-after: always;
	float:none;
}
#mapdiv {
	margin:0px;
	width:100%;
	height:auto;
	float:none;
}
@media print {
body {
  overflow-y: visible;
  overflow-x: visible;

}
.div{
  overflow-y: visible;
}

#ditailTable ,	
#mapdiv{
	display:table-cell:
	float:none;
	width:100%;
	height:100%;
}

#printmap {
	width:100%;
	height:80%;
}

}
//-->
</style>
<link rel="stylesheet" type="text/css" href="/SaigaiTask/css/jquery.tablesorter/style.css">
<script type="text/javascript" src="${f:url('/js/saigaitask.detail.js')}"></script>
<script type="text/javascript">
<c:set var="gid" value=""/>
<c:set var="e" value="${result[0]}"/>
<c:if test="${e == null}"><c:set var="gid" value="0"/></c:if>
<c:if test="${e != null}"><c:set var="gid" value="${e[key]}"/></c:if>

$(document).ready(function(){
	var insertFeature = '';
	// 住所
	var address = '';
	// 中心位置
	var center = '';
	// ポップアップ
	var popup =  '';
	// wkt
	var wkt = '';
	var layerId = '&layerId=${table}';
	<c:if test="${e.theGeom != null}">
	var theGeom = "${e.theGeom}";
	wkt = "&drawGeometrywkt=${e.wkt}";
	var lon = theGeom.slice(theGeom.indexOf("(")+1,theGeom.lastIndexOf(" "));
	var lat = theGeom.slice(theGeom.lastIndexOf(" ")+1, theGeom.indexOf(")"))
	center = '&center='+lon+","+lat;
	</c:if>
	var url = '${f:url('/page/map/content/')}?menuid=${listForm.menuid}&menutaskid=${listForm.menutaskid}&legendCollapsed=true&drawGeometry=true&drawGeometryfid=${gid}'+insertFeature+center+wkt+popup+address+layerId;
	$("#printmap").attr("src", url);

	window.onbeforeprint = function(event) {
		var stmap = $("#printmap")[0].contentWindow.map;
		if(!!stmap.olGM) {
			alert(lang.__('Google maps cannot be printed.'));
			$("#mapdiv").css("display", "none");
		}
	}

	$(window).on("load afterprint resize", function() {
		$(function(){
			$("#mapdiv").css("display", "");
			$("#printmap").contents().find('div[id*=toolbar]').css("display","none");
			//$("#printmap").contents().find('div[id*=treepanel]').css("display","none");
			$("#printmap").contents().find('div[id^=panel]').css("margin","0");
			$("#printmap").contents().find('div[id^=panel]').css("left","0");
			$("#printmap").contents().find('div[id^=panel]').css("top","0");
			$("#printmap").contents().find("[id^=panel]").each(function(){
				if($(this).height() > 0) {
					$(this).css("width", "100%");
					$(this).css("height", "100%");
				}
			});
			$("#printmap").contents().find('button').css("margin-left","20px");
			var stmap = $("#printmap")[0].contentWindow.map;

			var markerStyle = new ol.style.Style({
		    	image: new ol.style.Icon({
		    	    anchor: [0.5, 1],
		            anchorXUnits: 'fraction',
		            anchorYUnits: 'fraction',
		    	    //src: "/SaigaiTask/js/OpenLayers/img/marker.png"
		    	    src: "/SaigaiTask/js/SaigaiTaskJS6/css/icons/editing.png"
		    	})
		    });
			var center = [parseFloat(lon), parseFloat(lat)];
			// centerが効いていない？
			stmap.setCenter(center);

		    var marker = new ol.Feature({
		    	geometry: new ol.geom.Point(ol.proj.fromLonLat(center))
		    });
		    marker.setStyle(markerStyle);

			stmap.map.addLayer(new ol.layer.Vector({
		    	source: new ol.source.Vector({ features: [marker]})
		    }));
		});
	});

	$("#printmap").contents().find('div[id*=tool]').on('click', function() {
		$("#printmap").contents().find('div[id*=toolbar]').css("display","none");
		//$("#printmap").contents().find('div[id*=treepanel]').css("display","none");
		$("#printmap").contents().find('div[id^=panel]').css("margin","0");
		$("#printmap").contents().find('div[id^=panel]').css("left","0");
		$("#printmap").contents().find('div[id^=panel]').css("top","0");
		$("#printmap").contents().find("[id^=panel]").each(function(){
 			if($(this).height() > 0) {
				$(this).css("width", "100%");
				$(this).css("height", "100%");
			}
		});
		$("#printmap").contents().find('button').css("margin-left","20px");
	});

});

function setDefaultData(bid) {
	<c:set var="r" value="${result[0]}"/>
	<c:forEach var="e" varStatus="s" items="${menueditbuttonInfoItems}">
	if (bid == ${e.id}) {
		<c:forEach var="f" varStatus="t" items="${e.menueditbuttoncolumnInfoList}">
	        <c:set var="attrid" value="${f.attrid}"/>
			<c:choose>
			<c:when test="${f.defaultvalue=='now'}">
				<jsp:useBean id="now" class="java.util.Date" />
				$('#${table}_${attrid}_${key}_${r[key]}').val('<fmt:formatDate value="${now}" pattern="yyyy/MM/dd HH:mm"/>');
			</c:when>
			<c:otherwise>
				$('#${table}_${attrid}_${key}_${r[key]}').val('${f:h(f.defaultvalue)}');
			</c:otherwise>
			</c:choose>
		</c:forEach>
	}
	</c:forEach>
}

</script>

<div>

<form name="${gid == 0 ? 'addlineform' : 'detailform' }">

	<div data-role="content" class="print_pages">

<c:forEach var="e" varStatus="s" items="${menueditbuttonInfoItems}">
	<input type="button" name="save" id="label_green" class="label_green" value="${f:h(e.name)}" onClick="setDefaultData(${e.id})" />
</c:forEach>

<table border="0" cellpadding="3" cellspacing="2" id="detailTable" class="tablesorter">
	<thead>
		<tr>
			<th><%=lang.__("Item name")%></th>
			<th><%=lang.__("Value")%></th>
		</tr>
	</thead>

	<tbody>
<c:set var="gid" value=""/>
	<c:set var="e" value="${result[0]}"/>
	<c:if test="${e == null}"><c:set var="gid" value="0"/></c:if>
	<c:if test="${e != null}"><c:set var="gid" value="${e[key]}"/></c:if>

	<%-- 後で詳細と新規登録の処理をまとめる。--%>
	<%-- 詳細 --%>
	<c:forEach var="f" varStatus="t" items="${kartecolinfoItems}">
        <c:set var="attrid" value="${f.attrid}"/>
		<c:set var="high" value="" />
		<c:if test="${f.highlight}"><c:set var="high" value="class='highlight'" /></c:if>
		<c:if test="${attrid == 'group'}">
			<c:set var="group" value="group-${t.index}" />
			<tr id="${group}" class="group-header">
				<td colspan="2" ${high} >${f:h(f.name)}</td>
			</tr>
		</c:if>

		<c:if test="${attrid != 'group'}">
			<tr id=tr_${attrid}>
			<%-- データ変換 --%>
			<c:set var="colVal" value=""/>
			<c:catch var="exception">
				<c:set var="colVal" value="${e[ fal:fromColumnNameToPropertyName(f.attrid) ]}"/>
			</c:catch>
			<c:if test="${exception!=null}">${fal:loggerError("printpage.jsp c:set colVal error", exception)}</c:if>
			<c:set var="req" value="" />
			<c:if test="${colMap[attrid]}"><c:set var="req" value="Required" /></c:if>

			<%-- デフォルト値 --%>
			<c:if test="${gid == 0}">
				<c:set var="defval" />
				<c:if test="${tableattrInfoMap[attrid] != null}">
					<c:set var="defval" value="${tableattrInfoMap[attrid].defaultvalue}"/>
				</c:if>
				<c:choose>
				<c:when test="${defval == null || defval == ''}">
					<c:set var="colVal" value=""/>
				</c:when>
				<c:when test="${defval=='serial' || defval=='address' || defval=='reporter' || defval=='reportaddress' || defval=='reporttel'}">
					<c:set var="colVal" value=""/>
				</c:when>
				<c:when test="${defval == 'now'}">
					<jsp:useBean id="today2" class="java.util.Date" />
					<fmt:formatDate var="colVal" value="${today}" pattern="yyyy/MM/dd HH:mm" />
				</c:when>
				<c:otherwise>
					<c:set var="colVal" value="${defval}" />
				</c:otherwise>
			</c:choose>
			</c:if>


				<!-- _pubがtrueなら公開,falseなら非公開 -->
				<c:if test="${f.attrid == '_pub'}">
					<c:set var="pub" value='<%=lang.__("Private")%>' />
					<c:if test="${colVal}">
						<c:set var="pub" value='<%=lang.__("Public")%>' />
					</c:if>
					<c:set var="colVal" value="${pub}" />
				</c:if>

				<td style="width:20%">${f:h(f.name)}:</td>
			    <td id="td_${attrid}" style="text-align:left">
			    	<c:choose>
			    	<c:when test="${editClass[t.index] == 'Link'}">
						<c:if test="${fn:length(colVal) > 0}">
							<a href="${f:url(colVal)}" target="_blank" style="color:blue;">${f:h(colVal)}</a>
						</c:if>
			    	</c:when>
			    	<c:otherwise>${f:h(colVal)}</c:otherwise>
			    	</c:choose>
					<c:if test="${f.tips !=null}">
				    	</br><p style="text-align:left"><font size="1">${f:h(f.tips)}</font></p>
				    </c:if>
				</td>
			</tr>
		</c:if>
	</c:forEach>


			<tr>
				<td colspan="2" style="background-color:rgb(238, 236, 225)" id='photolist'><%=lang.__("photo list")%></td>
			</tr>
			<tr>
				<td colspan="2" style="max-height:100px; max-width:400px">
					<div id="photoarea"></div>
				</td>
			</tr>
	</tbody>
</table>
	<div id="mapdiv">
		<iframe id="printmap" src=""></iframe>
	</div>
	</div><!-- /content -->

	<input type="hidden" id="menuid" name="menuid" value="${listForm.menuid}">
	<input type="hidden" id="menutaskid" name="menutaskid" value="${listForm.menutaskid}">
	<input type="hidden" id="gid" name="gid" value="${gid}">
	<%-- <input type="hidden" id="the_geom" name="${table}:theGeom:${key}:${gid}" value="" /> --%>
	<input type="hidden" name="dataList" value="">
	<input type="hidden" id="wkt" name="wkt" value="${result[0].theGeom}">

<script type="text/javascript">
$(function() {
	//if(${gid} != 0) SaigaiTask.Detail.loadPhoto('${table}', ${gid}, ${editable});
	var layerid = '${table}';
	var fid = ${gid};
	var url = "/SaigaiTask/page/filelist/"+layerid+"/"+fid+"?";

 	// タイムスライダー対応
	//var time = SaigaiTask.PageURL.getTime();
 	//SaigaiTask.PageURL.paramsがnullだったため自前で
 	var query = document.location.search.substring(1);
	var element = query.split('=');
	var timeStr = decodeURIComponent(element[1]);
	var time = !!timeStr ? new Date(timeStr) : null

	if(!!time) {
		var iso8601Time = time.toISOString();
		// eコミマップ対応で、タイムゾーン分プラスする（getTimezonOffset が 負数-540 となるので実際には除算で足す）
		if(SaigaiTask.PageURL.CONFIG_SHIFT_TIMEZONE_OFFSET) {
			iso8601Time = new Date(time - time.getTimezoneOffset()*60*1000).toISOString();
		}
		url+="&time="+iso8601Time;
 	}

	$.ajax({
		dataType: "json",
		type: "POST",
		cache: false,
		url: url,
		success: function(msg) {
			var data = msg.data;
			if($('[id="photoarea:'+fid+'"').length > 0){
				$('[id="photoarea:'+fid+'"').empty();
			}
			else{
				$('#photoarea').empty();
			}

			for(var i in data[0]) {
				var url = data[0][i];
				var lightbox = "data-lightbox=\"photo\"";
				if (url[3]==false)
					lightbox = "";
				if($('[id="photoarea:'+fid+'"').length > 0){
					$('[id="photoarea:'+fid+'"').append('<div style="float:left; margin: 5px; width:300px; height:400px" id=photo:'+fid+':'+i+'><p>'+url[1]+'</p><a href="'+url[0]+'" '+lightbox+'><img src="'+url[2]+'" alt="'+url[1]+'" data-title="'+url[1]+'" style="max-width:300px;max-height:400px" /></a>')
				}else{
					$('#photoarea').append('<div style="float:left; margin: 5px; width:300px; height:400px" id=photo'+i+'><p>'+url[1]+'</p><a href="'+url[0]+'" '+lightbox+'><img src="'+url[2]+'" alt="'+url[1]+'" data-title="'+url[1]+'" style="max-width:300px;max-height:350px" /></a>')

				}
			}
		},
		error: function(XMLHttpRequest, textStatus, errorThrown) {
			//ファイルなし
		}
	});
	$('#photolist').click(function(){
		$('#photoarea').slideToggle("normal");
	});
});

$(function(){
	<c:set var="group"  value=""/>
	<c:forEach var="f" varStatus="status" items="${kartecolinfoItems}">
	    <c:set var="attrid" value="${f.attrid}"/>
        <c:if test="${attrid == 'group'}">
			<c:set var="group" value="group-${status.index}" />
			<c:set var="closed" value="${f.closed}" />
		</c:if>
			<c:if test="${attrid != 'group'}">
				<c:if test="${not empty group}">
					$('#${group}').click(function(){
						$('#tr_${attrid}').slideToggle("normal");
					});
				</c:if>
				<c:if test="${closed == true}">
					$("#tr_${attrid}").css("display","none");
				</c:if>
			</c:if>
	</c:forEach>
});

</script>
</form>

</div><!-- /page -->


