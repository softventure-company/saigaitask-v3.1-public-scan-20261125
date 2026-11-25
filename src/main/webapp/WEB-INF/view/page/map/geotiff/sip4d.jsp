<%@include file="/WEB-INF/view/common/jsp_lang.jsp"%>
<script type="text/javascript" src="${f:url('/js/jquery-ui-timepicker-addon.js')}"></script>
<c:if test='${lang.getLangCode().equals("ja")}'>
<script type="text/javascript" src="${f:url('/js/jquery-ui-timepicker-ja.js')}"></script>
</c:if>
<br><br>
<div id="header" class="ui-layout-north" style="padding:5px; overflow: visible;">
	<h1><%=lang.__("Registration with SIP4D CKAN")%></h1>
</div>
<style>
#sip4dTable td {
	text-align: left;
}
</style>
<form:form id="sip4d_regist_form" method="post" modelAttribute="geotiffSip4dForm" action="${f:url('/page/map/geotiffsip4d/save')}">
	<table id="sip4dTable" class="tablesorter shortline td-left"
		style="margin: 0px; width: auto;">
		<thead>
			<tr>
				<th style="min-width: 80px;"><%=lang.__("Item name")%></th>
				<th style="min-width: 350px;"><%=lang.__("Value")%></th>
			</tr>
		</thead>
		<tbody style="text-align: left;">
			<tr>
				<td><%=lang.__("Selection of transmission method")%></td>
				<td>
					<select id="geotiffsip4did" name="geotiffsip4did" style="width:95%;">
						<option value=""></option>
						<c:forEach var="e" varStatus="s" items="${sip4dList}">
							<option value="${e.id}">${e.name}</option>
						</c:forEach>
					</select>
				</td>
			</tr>
			<tr>
				<td><%=lang.__("Title<!--2-->")%></td>
				<td><input type="text" name="title" style="width:95%;"></td>
			</tr>
			<tr>
				<td><%=lang.__("Entry title")%></td>
				<td><input type="text" name="entryname" style="width:95%;"></td>
			</tr>
			<tr>
				<td><%=lang.__("credit title")%></td>
				<td><input type="text" name="credit" style="width:95%;"></td>
			</tr>
			<tr>
				<td><%=lang.__("Attentions when data using")%></td>
				<td><textarea name="remark" rows="3" style="width:95%;"></textarea></td>
			</tr>
			<tr>
				<td><%=lang.__("License description")%></td>
				<td><textarea name="licensenote" rows="3" style="width:95%;"></textarea></td>
			</tr>
			<tr>
				<td><%=lang.__("Other explanations")%></td>
				<td><textarea name="note" rows="3" style="width:95%;"></textarea></td>
			</tr>
			<tr>
				<td><%=lang.__("Disclosure range")%></td>
				<td>
					<select name="openflg" style="width:95%;">
						<option value="ＩＳＵＴ－ＳＩＴＥのみ公開可能">ＩＳＵＴ－ＳＩＴＥのみ公開可能</option>
						<option value="災害対応機関のみ公開可能">災害対応機関のみ公開可能</option>
						<option value="一般公開可能">一般公開可能</option>
					</select>
				</td>
			</tr>
			<tr>
				<td><%=lang.__("License")%></td>
				<td>
					<select name="licenseid" style="width:95%;">
						<option value="cc-zero">cc-zero</option>
						<option value="cc-by">cc-by</option>
						<option value="cc-by-sa">cc-by-sa</option>
						<option value="cc-nc">cc-nc</option>
						<option value="other-nc">other-nc</option>
						<option value="other-closed">other-closed</option>
					</select>
				</td>
			</tr>
			<tr>
				<td><%=lang.__("Info date and time")%></td>
				<td><input type="text" class="datetimepicker" style="width:95%;"></td>
			</tr>
			<tr>
				<td><%=lang.__("Tag")%></td>
				<td><input type="text" name="tags" style="width:95%;"></td>
			</tr>
		</tbody>
	</table>
	<div style="padding:5px 0; align:center;">
		<a id="geotiffsip4d-save" class="btn blue"><%=lang.__("SIP4D registration")%></a>
	</div>
	<input type="hidden" name="id">
	<input type="hidden" name="sip4duploadinfoid">
	<input type="hidden" name="geotifflayerinfoid">
	<input type="hidden" name="informationdate">
</form:form>

<script>
$(function() {
	$('.datetimepicker').datetimepicker({
		controlType: 'select',
		timeFormat : 'HH:mm:ss'
	});

	$('#geotiffsip4did').on('change', function(evt) {
		$.ajax({
			url: '${f:url('/page/map/geotiffsip4d/getdata')}?id=' + $(this).val() + '&geotifflayerid=${geotifflayerInfo.id}',
			method: 'GET',
			dataType: 'json'
		}).success(function(result) {
			for (var name in result.data) {
				$('#sip4d_regist_form [name="' + name + '"]').val(result.data[name]);
			}
			// 情報日時設定
			$('.datetimepicker').datetimepicker("setDate", new Date(result.data.informationdate));
		});
	});

	$('#geotiffsip4d-save').on('click', function(evt) {
		if (!$('#geotiffsip4did').val()) {
			alert('<%=lang.__("Selection of transmission method<!--2-->")%>');
			return;
		}
		if (!confirm('<%=lang.__("Upload SIP4D.")%>'))
			return;
		// 情報日時設定
		$('input[name="informationdate"]').val($('.datetimepicker').datetimepicker("getDate").getTime());
		$.ajax({
			url: $('#sip4d_regist_form').attr('action'),
			method: 'POST',
			dataType: 'json',
			data: $('#sip4d_regist_form').serialize()
		}).done(function(result) {
			if (result.success)
				;
			else
				alert('<%=lang.__("Failed to SIP4D upload")%>' + '\n' + result.message);
		}).fail(function(jqXHR, textStatus, errorThrown) {
			alert('<%=lang.__("Failed to SIP4D upload")%>' + ' ' + jqXHR.status + ' ' + textStatus + ' ' + errorThrown.message);
		});
	});

});
</script>
