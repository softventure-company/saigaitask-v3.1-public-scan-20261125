<%/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
%>
<%@include file="../common/lang_resource.jsp" %>
<!DOCTYPE html PUBLIC "-//W3C//DTD XHTML 1.0 Transitional//EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
<html>
<head>
<meta charset="utf-8" />
<meta name="_csrf" content="${_csrf.token}" />
<meta name="_csrf_header" content="${_csrf.headerName}" />
<link rel="stylesheet" type="text/css" href="${f:url('/js/jquery-loadmask-0.4')}/jquery.loadmask.css" />
<link rel="stylesheet" type="text/css" href="${f:url('/js/jquery.contextMenu')}/jquery.contextMenu.css"   />
<script src="${f:url('/js/jquery-1.12.5-sec.min.js')}" type="text/javascript"></script>
<script type="text/javascript" src="${f:url('/js/jquery-loadmask-0.4')}/jquery.loadmask.min.js"></script>

	<title>状況モニター</title>

<script type="text/javascript">
var reload = null;

function stopReload(){
	if(reload != null){
		clearInterval(reload);
	}
}
function setReload(interval){
	stopReload();
	reload = setInterval(function() {getContents()}, interval);
}

function getContents(){
	$('body').mask("Loading...");
	$.ajax({
		url : "${f:url('/statusmonitor/contentjson')}",
		type : "GET",
		dataType : "json",
		data : "",
		contentType: "application/x-www-form-urlencoded; charset=UTF-8",
		success : function(response){
			
			$('body').unmask();
			if(response.message){
			     $('#statusmonitor-dialog-message').append('<span>' +  response.message + '</span>');
			     $("#statusmonitor-dialog-message").css("display", "block");
			     $("#statusmonitor-dialog-div-header-table").css("display", "none");
			     $("#statusmonitor-dialog-div-contents-table").css("display", "none");
			}else{
			     $("#statusmonitor-dialog-message").css("display", "none");
			     $("#statusmonitor-dialog-div-header-table").css("display", "block");
			     $("#statusmonitor-dialog-div-contents-table").css("display", "block");

			     $('#statusmonitor-dialog-message span').remove();
				content = response.content;
				$('#statusmonitor-dialog-lastupdate').text(content.lastupdate);
				$('#statusmonitor-dialog-interval').text(content.interval);
				
				$('#statusmonitor-dialog-contents-table tr').remove();
				for (var i in content.monitorrowitems){
				     var func = content.monitorrowitems[i].func;
				     var calc = content.monitorrowitems[i].calc;
				     $('#statusmonitor-dialog-contents-table').append('<tr><td>' +  func+ '</td><td>' + calc + '</td></tr>');
				}
				var intalvalMinute = content.interval;
				if(Math.round(intalvalMinute) === intalvalMinute){
					if(intalvalMinute > 0){
						setReload(content.interval * 1000 * 60);
					}
				}
			}
		},
		error : function(data){
			$('body').unmask();
			//alert("Error");
		},
		always : function(){
			$('body').unmask();
			//setTimeout(unReadThreadBBS(), 20000);
		}
	});
		
}

$(document).ready(function() {
	getContents();
	});
</script>

<style>
	div.statusmonitor-dialog-div{
		margin-bottom:1em;
	}
	
	table.statusmonitor-dialog-header-table {
		width:50%;
		border: none;
		border-collapse : collapse;
		font-size: 12px;
	}
	
	table.statusmonitor-dialog-contents-table {
		width:90%;
		border: 1px solid #000;
		border-collapse : collapse;
		font-size: 12px;
	}
	table.statusmonitor-dialog-contents-table tr td{
		border: 1px solid #000;
		border-collapse : collapse;
		font-size: 12px;
	}
</style>

</head>
<body>
<div id="statusmonitor-dialog-body">
	<div id="statusmonitor-dialog-message">
		<span></span>
	</div>
	<div class="statusmonitor-dialog-div" id="statusmonitor-dialog-div-header-table">
		<table class="statusmonitor-dialog-header-table" >
			<tr>
				<td><%=lang.__("Update date and time")%></td>
				<td id="statusmonitor-dialog-lastupdate"></td>
			</tr>
			<tr>
				<td><%=lang.__("update interval(min)")%></td>
				<td id="statusmonitor-dialog-interval"></td>
			</tr>
		</table>
	</div>
	<div class="statusmonitor-dialog-div" id="statusmonitor-dialog-div-contents-table">
		<table class="statusmonitor-dialog-contents-table" id="statusmonitor-dialog-contents-table">
				<tr>
					<td></td>
					<td></td>
				</tr>
		</table>
	</div>
</div>
</body>
</html>
