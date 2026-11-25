<%@include file="/WEB-INF/view/common/jsp_lang.jsp"%>
<script type="text/javascript" src="${f:url('/js/jquery-ui-timepicker-addon.js')}"></script>
<c:if test='${lang.getLangCode().equals("ja")}'>
<script type="text/javascript" src="${f:url('/js/jquery-ui-timepicker-ja.js')}"></script>
</c:if>
<form:form id="geotiff_regist_form" method="post"
	enctype="multipart/form-data">
	<table id="editTable" class="tablesorter shortline td-left"
		style="margin: 0px; width: auto;">
		<thead>
			<tr>
				<th style="min-width: 80px;"><%=lang.__("Item name")%></th>
				<th style="min-width: 400px;"><%=lang.__("Value")%></th>
			</tr>
		</thead>
		<tbody style="text-align: left;">
			<tr>
				<td><%=lang.__("Info date and time")%></td>
				<td>
					<input type="text" class="datetimepicker" style="width:95%;">
					<br>
					<span><%=lang.__("*shooting date and time")%></span>
				</td>
			</tr>
			<tr>
				<td><%=lang.__("Title<!--2-->")%></td>
				<td><input type="text" name="name" style="width:95%;"></td> <!-- レイヤ名 -->
				<!-- エントリタイトル -->
				<input type="hidden" name="geotiffSip4dForm.entryname">
				<!-- タイトル -->
				<input type="hidden" name="geotiffSip4dForm.title">
			</tr>
			<tr>
				<td><%=lang.__("License")%></td>
				<td>
					<select name="geotiffSip4dForm.licenseid" style="width:95%;">
						<option value="cc-zero"><%=lang.__("No Rights Reserved(CC-0)")%></option>
						<option value="cc-by"><%=lang.__("May be used as long as credit is shown.(CC-BY)")%></option>
						<option value="cc-by-sa"><%=lang.__("May be used as long as credit is shown. In addition, must inherit the same license for your use. (CC-BY-SA)")%></option>
						<option value="cc-nc"><%=lang.__("May be used as long as credit is shown. In addition, must be non-commercial.(CC-BY-NC)")%></option>
						<option value="other-nc"><%=lang.__("May be used as long as the specified conditions are met. Use must be non-commercial.(other-nc)")%></option>
						<option value="other-closed"><%=lang.__("Cannot be used without permission.")%></option>
						</option>
					</select>
					<br>
					<span><%=lang.__("*Use = duplication, distribution, exhibition and performance of the work")%></span>
				</td>
			</tr>
			<tr>
				<td><%=lang.__("credit title")%></td>
				<td><input type="text" name="geotiffSip4dForm.credit" style="width:95%;"></td>
			</tr>
			<tr>
				<td><%=lang.__("Other explanations")%></td>
				<td><textarea name="geotiffSip4dForm.note" rows="3" style="width:95%;"></textarea></td>
			</tr>
			<tr>
				<td><%=lang.__("Disclosure range")%></td>
				<td>
					<select name="geotiffSip4dForm.openflg" style="width:95%;">
						<option value="ＩＳＵＴ－ＳＩＴＥのみ公開可能">ＩＳＵＴ－ＳＩＴＥのみ公開可能</option>
						<option value="災害対応機関のみ公開可能">災害対応機関のみ公開可能</option>
						<option value="一般公開可能">一般公開可能</option>
					</select>
				</td>
			</tr>
			<tr>
				<td><%=lang.__("Tag")%></td>
				<td><input type="text" name="geotiffSip4dForm.tags" style="width:95%;"></td>
			</tr>
			<tr>
				<td style="text-align:left;"><%=lang.__("GeoTIFF file")%></td>
				<td style="text-align:left;"><input type="file" name="file" accept=".tif" /></td>
			</tr>
			<tr style="display:none;">
				<td><%=lang.__("Add map")%></td>
				<td><label><input type="radio" name="addlayer"
						value="remove" /><%=lang.__("No add")%></label><br /> <label><input
						type="radio" name="addlayer" value="add" checked/><%=lang.__("Add this map")%></label><br />
					<label><input type="radio" name="addlayer" value="add-all" /><%=lang.__("Add to all map")%></label>
					<input type="hidden" name="menuinfoid" />
			 <script>// 親ウィンドウからメニューIDを取得する
				var menuinfoid = window.parent.SaigaiTask.Page.menuInfo.id;
				$("form#geotiff_regist_form input[name='menuinfoid']").val(menuinfoid);
			</script></td>
			</tr>
			<tr>
				<td><%=lang.__("Transmittance")%></td>
				<td><select name='layeropacity'>
						<option value='1.0' selected><%=lang.__("0%(nontransparent)")%></option>
						<option value='0.9'>10%</option>
						<option value='0.8'>20%</option>
						<option value='0.7'>30%</option>
						<option value='0.6'>40%</option>
						<option value='0.5'>50%</option>
						<option value='0.4'>60%</option>
						<option value='0.3'>70%</option>
						<option value='0.2'>80%</option>
						<option value='0.1'>90%</option>
					</select>
				</td>
			</tr>
		</tbody>
	</table>
	<table class="tablesorter shortline td-left" style="margin-top:10px; width:100%;">
		<tbody>
			<tr>
				<td colspan="2" style="text-align:left;">
					<input type="checkbox" id="registSip4d" name="registSip4d" value='true' checked>
      				<label for="registSip4d"><%=lang.__("Register to SIP4D-CKAN")%></label>
      				<br>
      				<p style="padding:5px">
      					<%=lang.__("Selection of transmission method")%>&nbsp;
      					<select id="geotiffsip4did" name="geotiffSip4dForm.geotiffsip4did" style="width:70%;">
      						<option value=""></option>
							<c:forEach var="e" varStatus="s" items="${sip4dList}">
								<option value="${e.id}">${e.name}</option>
							</c:forEach>
						</select>
					</p>
				</td>
			</tr>
		</tbody>
	</table>
	<input type="hidden" name="geotiffSip4dForm.id">
	<input type="hidden" name="geotiffSip4dForm.sip4duploadinfoid">
	<input type="hidden" name="geotiffSip4dForm.geotifflayerinfoid">
	<input type="hidden" name="geotiffSip4dForm.informationdate">
	<div style="padding: 5px 0; align: center;">
		<a href="javascript:GeoTIFF.submit();" class="btn blue" style="width:150px"><%=lang.__("Register(Upload)")%></a>
	</div>
</form:form>


<script>//# sourceURL=/page/map/geotiff/inc_regist.jsp.js
$('.datetimepicker').datetimepicker({
	controlType: 'select',
	timeFormat : 'HH:mm:ss'
});

// 送信方法選択変更による関連値取得
$('#geotiffsip4did').on('change', function(evt) {
	if ($(this).val() == '') {
		$('#geotiff_regist_form .datetimepicker').val('');
		$('#geotiff_regist_form [name="geotiffSip4dForm.licenseid"]').prop("selectedIndex", 0);
		$('#geotiff_regist_form [name="geotiffSip4dForm.note"]').val('');
		$('#geotiff_regist_form [name="geotiffSip4dForm.openflg"]').prop("selectedIndex", 0);
		$('#geotiff_regist_form [name="geotiffSip4dForm.tags"]').val('');
		return;
	}

	$.ajax({
		url: '${f:url("/page/map/geotiffsip4d/getdata/registtab")}?id=' + $(this).val(),
		method: 'GET',
		dataType: 'json'
	}).success(function(result) {
		for (var name in result.data) {
			$('#geotiff_regist_form [name="geotiffSip4dForm.' + name + '"]').val(result.data[name]);
		}
		// 情報日時設定
		if (fileLastModified)
			$('.datetimepicker').datetimepicker("setDate", fileLastModified);
	});
});

var GeoTIFF  = {
	submit: function() {
		var me = this;
		var $form = $("#geotiff_regist_form");
		// v2.8: タイトル, エントリタイトル, レイヤ名は、同じ値を設定する。
		$("input[name='geotiffSip4dForm.title']").val($("input[name='name']").val());
		$("input[name='geotiffSip4dForm.entryname']").val($("input[name='name']").val());

		// 情報日時設定
		var informationdate = $('.datetimepicker').datetimepicker("getDate");
		$('input[name="geotiffSip4dForm.informationdate"]').val(informationdate && informationdate.getTime());

		// 必須入力チェック
		//---------------------------------------------------
		var filepath = $("input[name='file']", $form).val();
		if(filepath=="") {
			alert('<%=lang.__("Select the raster data file.")%>');
			return;
		}
		// 「SIP4D-CKANに登録する」がチェックされている場合「送信方法選択」は必須
		if ($("#registSip4d").prop("checked") && !$('#geotiffsip4did').val()) {
			alert('<%=lang.__("Please select transmission method")%>');
			return;
		}

		// AJAXでPOST
		//---------------------------------------------------
		var formData = new FormData($form.get(0));
		// 送信
		$.ajax({
			url: $form.attr('action'),
			type: $form.attr('method'),
			dataType: "json",
			data: formData,
			contentType: false,
			processData: false,
			xhr: function(){
				XHR = $.ajaxSettings.xhr();
				if(XHR.upload){
					XHR.upload.addEventListener('progress',function(e){
						var progVal = parseInt(e.loaded/e.total*10000)/100;
						if(progVal==100) {
							$("body").mask("Loading...");
						}
						else {
							$("body").mask('<%=lang.__("Uploading<!--2-->")%>'+progVal+"% ("+me.SizeToText(e.total)+")");
						}
					}, false);
				}
				return XHR;
            },

			// 送信前
			beforeSend: function(xhr, settings) {
				$("body").mask('<%=lang.__("Uploading<!--2-->")%>'+"0%");
			},
			// 応答後
			complete: function(xhr, textStatus) {
				$("body").unmask();
			},

			// 通信成功時の処理
			success: function(json, textStatus, xhr) {
				// エラー時
				if(json.success==false) {
					alert(json.msg);
					return;
				}

				var addlayer = $("input[name='addlayer']:checked", $form).val();
				// 追加しない場合
				if(addlayer=="remove") {
					// 詳細画面に移動
					location.href = SaigaiTask.contextPath+"/page/map/geotiff/"+json.geotifflayerinfoid;
				}
				// 追加する場合
				else {
					// 地図画面を再読み込み
					window.parent.location.reload();
				}
			},

			// 通信失敗時の処理
			error: function(xhr, textStatus, error) {
				alert('<%=lang.__("Failed to upload file.")%>' + ' ' + xhr.status + ' ' + textStatus + ' ' + error.message);
			}
		});
	},
	SizeToText: function(size){
		var sizeContext = ["B", "KB", "MB", "GB", "TB"],
			atCont = 0;
		while(size / 1024 > 1){
			size /= 1024;
			++atCont;
		}
		return Math.round(size*100)/100 + sizeContext[atCont];
	}
};

// GeoTIFFファイルの更新時刻を取得する
var fileLastModified;
$('input[name="file"]').on('change', function(evt) {
	fileLastModified = this.files[0].lastModifiedDate;
	if ($('#geotiffsip4did').val())
		$('.datetimepicker').datetimepicker("setDate", fileLastModified);
});

// v2,8: CKAN送信方法が1つのみの場合、初期表示時にSIP4D CKAN送信方法を選択状態にして表示する。
$(function() {
	if ($('#geotiffsip4did').children('option').length === 2) {
		$('#geotiffsip4did').val($('#geotiffsip4did').children('option').eq('1').val()).trigger('change');
	}
	// 「送信方法選択」が１つもない場合は「SIP4D-CKANに登録する」をチェックできないようにする
	if ($('#geotiffsip4did > option').length == 1) {
		$('#registSip4d').prop({ 'checked': false, 'disabled': true });
	}
});
</script>
