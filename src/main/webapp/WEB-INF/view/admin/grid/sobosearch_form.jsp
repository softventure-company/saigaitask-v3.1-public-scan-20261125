<%@include file="../../common/jsp_lang.jsp" %>

<%-- エラー表示  --%>
<c:if test="${not empty error}">
  <script>
  alert('${error}');
  </script>
</c:if>

<%-- 初期表示  --%>
<c:if test="${initial}">
  <script type="text/javascript">
  var soboPosStack;
  $(function() {
      var initialized = false;
      var dialog = $('#ckanSearchModalDialog');

      // 一覧画面表示
      $('li.sobo-tab').on('click', function(evt) {
          if (!initialized) {
              initialized = true;
              soboPosStack = [{ atom: 0, entry: 0 }];
		      dialog.mask("<%=lang.__("Loading...")%>");
	          $('#addmap-tabs-3').load('${f:url("/admin/sobo/search")}', function() {
                  dialog.unmask();
              });
          }
      });
  });
  </script>
</c:if>

<%-- 一覧画面  --%>
<c:if test="${list}">
  <script type="text/javascript">
  $(function() {
      var dialog = $('#ckanSearchModalDialog');

      var soboSearch = function(startPosition, atomStart, entryStart) {
	      dialog.mask("<%=lang.__("Loading...")%>");
	      $.ajax({
	          type: "POST",
	          dataType: "html",
	          url: '${f:url("/admin/sobo/search")}',
	          data: {
			      startPosition: startPosition,
			      atomStart: atomStart,
			      entryStart: entryStart,
			      keyword: $('#soboKeyword').val()
              },
	          success: function(data) {
			      $('#addmap-tabs-3').html(data);
              },
	          complete: function(jqXHR, status) {
                  dialog.unmask();
		      }
          });
      };

      // 「前へ」
      $('#soboForm .linkPrev').on('click', function(evt) {
	      // キーワードが変更されてている場合は先頭から検索しなおす
	      if ($('#soboKeyword').val() != '${keyword}') {
		      soboPosStack = [{ atom: 0, entry: 0 }];
		      soboSearch(0, 0, 0);
	      }
	      else {
		      soboPosStack.pop();
		      var pos = soboPosStack[soboPosStack.length - 1];
		      soboSearch(${start - maxRecords}, pos.atom, pos.entry);
	      }
      });

      // 「次へ」
      $('#soboForm .linkNext').on('click', function(evt) {
	      // キーワードが変更されてている場合は先頭から検索しなおす
	      if ($('#soboKeyword').val() != '${keyword}') {
		      soboPosStack = [{ atom: 0, entry: 0 }];
		      soboSearch(0, 0, 0);
	      }
	      else {
      	      soboPosStack.push({ atom: ${atomStart}, entry: ${entryStart} });
		      soboSearch(${start + maxRecords}, ${atomStart}, ${entryStart});
	      }
      });

      // 「検索」
      $('#soboSubmit').on('click', function(evt) {
          soboPosStack = [{ atom: 0, entry: 0 }];
	      soboSearch(0, 0, 0);
      });

      // 「一覧に戻る」
      $('#soboForm .linkReturn').on('click', function(evt) {
	      showSoboListPane();
      });
      // 「地図情報に戻る」
      $('#soboForm .linkReturnToDetail').on('click', function(evt) {
          showSoboDetailPane();
      });

      // 詳細画面表示
      $('#soboList .atom-title').on('click', function(evt) {
	      $.ajax({
	          type: "POST",
	          dataType: "html",
	          url: SaigaiTask.contextPath + '/admin/sobo/detail',
	          data: {
                  soboatomfeedinfoid: $(this).data('soboatomfeedinfoid'),
                  resourceid: $(this).data('resourceid'),
                  title: $(this).text(),
                  mapPage: Ckan_addMapPage
              },
	          success: function(data) {
                  $('#soboDetail').html(data);
                  showSoboDetailPane();
              }
          });
      });

      // 画面を切り換える
      var showSoboListPane = function() {
	      $('#soboList').show();
	      $('#soboDetail').hide();
	      $('#soboForm .linkReturn').hide();
	      $('#soboForm .linkReturnToDetail').hide();
      }
      var showSoboDetailPane = function() {
	      $('#soboList').hide();
	      $('#soboDetail').show();
	      $('#soboForm .linkReturn').show();
	      $('#soboForm .linkReturnToDetail').hide();
      }

      // 「高度な条件」ダイアログ表示
      $("#soboAddCondition").on('click', function() {
	      // 初期化
	      $('.soboAddKeyword').val('');
	      $('.soboSelectKeyword').prop('selectedIndex', 0);

	      var html = '<div id="soboSelectConditionDialog">'
	               + '<table style="width:100%;">'
	               + '<tr><td style="width:35%;padding:5px;text-align:center;"><%=lang.__("Retrieval object")%></td>'
	               + '<td><select class="soboSelectKeyword">'
	               + '<option value="title:">タイトル</option>'
                   + '<option value="category_term:">category term</option>'
                   + '<option value="authorName:">発信者</option>'
                   + '<option value="operationType:">運用種別</option>'
	               + '</select></td></tr>'
	               + '<tr><td style="width:35%;padding:5px;text-align:center;"><%=lang.__("Keyword")%></td>'
	               + '<td><input type="text" class="soboAddKeyword"></td></tr>'
	               + '<tr><td colspan="2" style="text-align: right;">'
	               + '<a id="soboAddKeyword" class="fm-button ui-state-default ui-corner-all fm-button-icon-left" onmouseover="jqGridButton_hover(this)" onmouseout="jqGridButton_out(this)" href="javascript:void(0)"><%=lang.__("Add")%>'
	               + '<span class="ui-icon ui-icon-plus"></span></a>'
	               + '</td></tr>'
	               + '</table>'
	               + '</div>';

	      $.jgrid.createModal(
		      {
			      themodal:'soboSelectConditionDialog',
			      modalhead:'soboSelectConditionDialogHd',
			      modalcontent:'soboSelectConditionDialogCnt',
			      scrollelm : ''
		      },
		      html,
		      {
			      //gbox:"#gbox_clearinghousesearch",
			      jqModal:true,
			      drag: true,
			      resize: false,
			      caption:'<%=lang.__("Advance Search")%>',
			      top: 200,
			      left: 200,
			      width: 340,
			      height: 130,
			      closeOnEscape: true,
			      zIndex: 1100,
			      onClose: function() {
			      }
		      },
		      '',
		      '',
		      true
	      );

	      //ダイアログの表示
	      $.jgrid.viewModal($('#soboSelectConditionDialog'), {
		      modal: true
	      });
	      $('#soboSelectConditionDialog').focus()
      });

      // 検索ウィンドウの値に追加
      $(document).off('click', '#soboAddKeyword');
      $(document).on('click', '#soboAddKeyword', function() {
  	      var tmpVal = $('#soboKeyword').val();
	      if (tmpVal != '') {
		      tmpVal += ' ';
	      }
	      $('#soboKeyword').val(tmpVal + $('.soboSelectKeyword').val() + $('.soboAddKeyword').val());
	          $.jgrid.hideModal($('#soboSelectConditionDialog'),{jqm:true});	// ダイアログを閉じる
          });
      });
  </script>

  <form id="soboForm" style="width:100%;" onsubmit="return false;">
    <table border="0" cellpadding="0" cellspacing="0" width="100%">
	  <tr><td colspan='2' style='padding:4px;' nowrap='nowrap'><%=lang.__("Enter keyword.")%></td></tr>
	  <tr>
		<td width="70%"><input type="text" id="soboKeyword" name="keyword" style="width:95%" value="${keyword}"/></td>
		<td>
		  <a id='soboAddCondition' class='fm-button ui-state-default ui-corner-all fm-button-icon-left' onmouseover='jqGridButton_hover(this)' onmouseout='jqGridButton_out(this)' href='javascript:void(0)'><%=lang.__("Detailed Conditions")%>
			<span class='ui-icon ui-icon-plus'></span></a>
		  <a id="soboSubmit" class="fm-button ui-state-default ui-corner-all fm-button-icon-left" onmouseover="jqGridButton_hover(this)" onmouseout="jqGridButton_out(this)" href="javascript:void(0)"><%=lang.__("Search")%><span class="ui-icon ui-icon-search"></span></a>
		</td>
	  </tr>
	  <tr><td colspan="2" style="padding:4px;text-align:left;width:60px;" nowrap="nowrap">
        <%-- 「検索結果」 --%>
        <span id="sobopaging">
          ${paging}
        </span>
        <%-- 「前へ」 --%>
        &nbsp;&nbsp;&nbsp;&nbsp;
        <c:if test="${start > 0}">
	      <a class="linkPrev" href="#"><%=lang.__("Forward")%></a>
        </c:if>
        <c:if test="${start <= 0}">
	      <span style="color:#888888;"><%=lang.__("Forward")%></span>
        </c:if>
        <%-- 「次へ」 --%>
        &nbsp;&nbsp;&nbsp;&nbsp;
        <c:if test="${not lastPage}">
          <a class="linkNext" href="#"><%=lang.__("Next")%></a>
        </c:if>
        <c:if test="${lastPage}">
          <span style="color:#888888;"><%=lang.__("Next")%></span>
        </c:if>
        <%-- 「一覧に戻る」 --%>
		<a class="linkReturn" href="#" style="float:right; display:none;"><%=lang.__("Return to list")%></a>
        <%-- 「地図情報に戻る」 --%>
		<a class="linkReturnToDetail" href="#" style="float:right; display:none;"><%=lang.__("return to map info")%></a>
      </td></tr>
	</table>

    <div id="soboList" style="overflow:auto;height:512px; border:1px solid black;padding:4px; margin-top:3px;">
      <table class="csw_get_records" style="width:100%;">
        <tbody>
          <c:forEach var="e" varStatus="s" items="${allEntry}">
            <tr><td>
			  <table class="csw_records" style="width:100%;">
                <tbody>
				  <tr>
                    <td class="title">
					  <a class="atom-title"  href="#" data-soboatomfeedinfoid="${allAtomfeedInfo[s.index].id}" data-resourceid="${e.resourceid}" style="font-size:1.5em; text-decoration:none;">${e.name}</a>
                      <div>${e.categoryLabel}</div>
					</td>
				  </tr>
				  <tr>
                    <td>${e.datetime}</td>
				  </tr>
				</tbody>
			  </table>
			</td></tr>
		  </c:forEach>
		</tbody>
	  </table>
	</div>
    <div id="soboDetail" style="overflow:auto; height:512px; border:1px solid black; padding:4px; display:none;"></div>
  </form>
</c:if>

<%-- 詳細画面 --%>
<c:if test="${detail}">
  <script type="text/javascript">
  $(function() {

      // 「地図追加」
	  $("#soboInsertMap").on('click', function() {
		  if (ClearingHouseLayerNameElm)
			  $("#" + ClearingHouseLayerNameElm).val('${title}');
		  if (ClearingHouseLayerIdElm)
			  $("#" + ClearingHouseLayerIdElm).val('## SOBO');
		  if (ClearingHouseCkanresourceidElm)
			  $("#" + ClearingHouseCkanresourceidElm).val('${resourceid}');
		  var radios = document.getElementsByName(ClearingHouseMapTypeElm);
		  radios[0].checked = true;

          // データの初回取得とバックグラウンド処理の登録
	      var resourceId = '${resourceid}';
	      startImport(null, null, function(data) {
              if (data && !data.success)
                  return;
              closeCkanDialog();
          });
      });

      // 「この地図に追加」
      $('#soboAddMapPage').on('click', function(evt) {
	      var params = [{
	          menuinfoid: SaigaiTask.Page.menuInfo.id,
	          metadataid: '## SOBO',
	          name: '${title}',
	          updateTime: '${atomFeed.updated}',
	          visible: true,
	          closed: false,
	          state: 'add',
	          layeropacity: $('#soboForm .layeropacity').val(),
	          ckanresourceid: '${resourceid}'
	      }];

	      // 災害立っているときのみ許可する
	      if(SaigaiTask.Page.trackData.id=="") {
	          alert(lang.__("SIP4D-ZIP can be added to a map only in disaster mode."));
	          return;
	      }

	      // FTPユーザID・パスワード入力
	      startImport(null, null, function(data) {

	          // 認証エラーの場合は再度ダイアログを表示
	          if (data && !data.success)
		          return;

			  if (true) {
	              // ページ再読み込み
	              SaigaiTask.PageURL.move();
				  return;
			  }

	          // サーバのセッション（現在はDB）に保存
	          var dialog = $("body");
	          dialog.mask("<%=lang.__("Now saving..")%>");
	          jQuery.ajax(SaigaiTask.contextPath+"/page/map/sessionMetadata", {
	              type: "POST",
	              data: {
	                  records: JSON.stringify(params),
					  "training": !!SaigaiTask.Page && !!SaigaiTask.Page.training
	              },
	              success: function(data2, textStatus, jqXHR) {
	                  // ページ再読み込み
	                  SaigaiTask.PageURL.move();
	              },
	              error: function(jqXHR, status, errorThrown) {
	                  alert('<%=lang.__("An error occurred. (")%>'+status+")"+":"+text+"\n"+errorThrown);
                  },
	              complete: function(jqXHR, status) {
	                  dialog.unmask();
	              }
              });
          });
      });

      // データの初回取得とバックグラウンド処理の登録
      var startImport = function(ftpuser, ftppassword, callback) {
          var dialog = $("body");
	      dialog.mask("<%=lang.__("Now saving..")%>");
	      jQuery.ajax(SaigaiTask.contextPath+"/admin/geojsonimportInfo/startImport", {
		      type: "post",
		      dataType: "json",
		      data: {
			      resourceid: '${resourceid}',
			      ftpuser: ftpuser,
			      ftppassword: ftppassword,
			      menuinfoid: SaigaiTask.Page ? SaigaiTask.Page.menuInfo.id : null,
			      format: 'atom',
			      layerid: Ckan_layerId,
				  //atomfeedurl: '${url}',
				  soboatomfeedinfoid: '${soboatomfeedinfoid}',
				  layeropacity: $('#soboForm .layeropacity').val(),
		      },
		      success: function(data, textStatus, jqXHR) {
			      if (data.success) {
				      alert('<%=lang.__("Saved")%>');
				      if (callback)
					      callback(data);
			      }
			      else {
				      alert(data.error);
				      if (callback)
					      callback(data);
			      }
		      },
		      error: function(jqXHR, status, errorThrown) {
			      alert('<%=lang.__("not saved")%>');
			      if (callback)
				      callback();
		      },
	          complete: function(jqXHR, status) {
                  dialog.unmask();
			  }
	      });
      };
  });
  </script>

  <table class='wmsCapsFormTable' style="width:100%;" cellspacing="1" cellpadding="1">
    <tr>
      <th><%=lang.__("Title<!--2-->")%></th>
      <td>${atomFeed.title}</td>
    </tr>
    <tr>
      <th><%=lang.__("Creation date<!--2-->")%></th>
      <td>${atomFeed.updated}</td>
    </tr>

    <%-- 「エントリ」 --%>
    <tr>
	  <td colspan="2">
        <table class=wmsCapsFormTable style="width:100%;" cellspacing="1" cellpadding="1">
          <tr><th>title</th><td>${atomEntry.title}</td></tr>
          <tr><th>categoryTerm</th><td>${atomEntry.categoryTerm}</td></tr>
          <tr><th>categoryLabel</th><td>${atomEntry.categoryLabel}</td></tr>
          <tr><th>sharedAt</th><td>${atomEntry.sharedAt}</td></tr>
          <tr><th>sftpPath</th><td>${atomEntry.sftpPath}</td></tr>
          <tr><th>httpsUrl</th><td>${atomEntry.httpsUrl}</td></tr>
          <tr><th>authorName</th><td>${atomEntry.authorName}</td></tr>
          <tr><th>soboID</th><td>${atomEntry.soboId}</td></tr>
          <tr><th>dataID</th><td>${atomEntry.dataId}</td></tr>
          <tr><th>operationType</th><td>${atomEntry.operationType}</td></tr>
        </table>
      </td>
    </tr>

    <%-- 地図の説明 --%>
	<tr style="height:2em;"></tr>

	<%-- 透過度 --%>
	<tr>
	  <c:if test="${mapPage}">
	    <th><%=lang.__("Transmittance")%> </th>
      </c:if>
	  <td>
	    <c:if test="${mapPage}">
          <select class="layeropacity">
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
	      </select>&nbsp;&nbsp;&nbsp;
        </c:if>

	    <c:if test="${not empty atomFeed.entry}">
          <%-- 「地図追加」 --%>
	      <c:if test="${not mapPage}">
            <a id="soboInsertMap" class="fm-button ui-state-default ui-corner-all fm-button-icon-left" onmouseover="jqGridButton_hover(this)" onmouseout="jqGridButton_out(this)" href="javascript:void(0)"><%=lang.__("Add map")%>
	          <span class="ui-icon ui-icon-disk"></span></a>
	      </c:if>
          <%-- 「この地図に追加」 --%>
	      <c:if test="${mapPage}">
            <a id="soboAddMapPage" class="fm-button ui-state-default ui-corner-all fm-button-icon-left" onmouseover="jqGridButton_hover(this)" onmouseout="jqGridButton_out(this)" href="javascript:void(0)"><%=lang.__("Add this map")%>
	          <span class="ui-icon ui-icon-disk"></span></a>
	      </c:if>
        </c:if>
      </td>
    </tr>
  </table>
</c:if>

<%-- 一覧画面/詳細画面共通  --%>
<script type="text/javascript">
$(function( ) {

    // hover
    $("#soboForm a:not(.fm-button)").hover(
	    function(){
		    $(this).css({ 'color': '#0d4252', 'text-decoration': 'underline' });
	    },
	    function(){
		    $(this).css({ 'color': '#187794', 'text-decoration': 'none' });
        }
    );

    $("#soboForm a:not(.fm-button)").css({ 'color': '#187794', 'text-decoration': 'none' });
});
</script>
