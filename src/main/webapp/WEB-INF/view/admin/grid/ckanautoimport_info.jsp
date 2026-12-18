<%/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
%>
<%@page pageEncoding="UTF-8"%>
<%@include file="../../common/jsp_lang.jsp" %>
function ckanautoimport_info(subgrid_id, row_id){
	var tabName = 'ckanautoimport_info';
	var ckanautoimport_info_gridId = 'main';
	if(subgrid_id != null){
		ckanautoimport_info_gridId = subgrid_id;
	}
	var ckanautoimport_info_tabId = tabName;
	if(row_id != null){
		ckanautoimport_info_tabId += row_id;
	}else{
		row_id = '';
	}

	var ckanautoimport_info_pagerId = ckanautoimport_info_tabId+'Nav';
	$('#'+ckanautoimport_info_gridId).append('<table id="'+ckanautoimport_info_tabId+'" class="scroll"></table><div id="'+ckanautoimport_info_pagerId+'" class="scroll"></div>');

	var thisGridLevel = getBreadcrumb(subgrid_id!=''?getParentTableName(subgrid_id):'', tabName);

	//グリッド
	$('#'+ckanautoimport_info_tabId).jqGrid({
		caption: '<%=lang.__("CKAN自動取込情報")%>',
		mtype: 'POST',
		url:convertTabNameToMethodMame(tabName)+'/jqgridindex/',
		datatype: 'json',
		colNames: [
			'ID',
			'<%=lang.__("自治体ID")%>',
			'<%=lang.__("検索条件")%>',
			'<%=lang.__("メニューID")%>',
			'<%=lang.__("アラートレイヤ")%>',
			'<%=lang.__("有効・無効")%>',
		],
		colModel:[
			{name:'id',
				width:'60',
				align:'left',
				formatter: 'nullstrToEmptyStrFmatter',
				edittype:'text',
				editable:true,
				editoptions:{value:'',
					defaultValue:'',
					readonly:true
					,style:'ime-mode:inactive'
				},
				editrules:{required:false, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'int',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("ID")%>'},
				hidden:false},
			{name:'localgovinfoid',
				width:'150',
				align:'left',
				formatter: 'customSelect',
				edittype:'select',
				editable:true,
				editoptions:{value:'',
					defaultValue:'',
					delimiter:'|d|',
					readonly:false
					,dataUrl:convertTabNameToMethodMame(tabName)+'/createSelectTag/localgovinfoid/localgov_info/id/id',
					//フォームのプルダウン作成
					buildSelect: function (data) {
						var selectTag = $.parseJSON(data).selectTag;
						var rowid = $('#'+ckanautoimport_info_tabId).jqGrid('getGridParam', 'selrow');
						var selectedId = null;
						if(rowid != null){
							//編集の場合
							var rowdata = $('#'+ckanautoimport_info_tabId).jqGrid('getRowData', rowid);
							selectedId = rowdata.localgovinfoid;
						}
						return createSelectTag(rowid, selectTag, selectedId, 'ckanautoimport_info', 'localgov_info');
					}
				},
				editrules:{required:true, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'int',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("自治体ID(*)")%>'},
				hidden:false},
			{name:'query',
				width:'180',
				align:'left',
				formatter: 'nullstrToEmptyStrFmatter',
				edittype:'textarea',
				editable:true,
				editoptions:{value:'',
					defaultValue:'',
					readonly:false
				},
				editrules:{required:false, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("検索条件")%>'},
				hidden:false},
			{name:'menuinfoid',
				width:'130',
				align:'left',
				formatter: 'nullstrToEmptyStrFmatter',
				edittype:'text',
				editable:true,
				editoptions:{value:'',
					defaultValue:'',
					readonly:false
				},
				editrules:{required:false, number:true, integer:true, email:false, edithidden:false},
				sortable:true,
				sorttype:'int',
				search:true,
				searchrules:{required:false, integer:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("メニューID")%>'},
				hidden:false},
			{name:'alertlayer',
				width:'130',
				align:'left',
				formatter: 'select',
				edittype:'select',
				editable:true,
				editoptions:{value:'false:<%=lang.__("通常レイヤ")%>;true:<%=lang.__("アラートレイヤ")%>',
					defaultValue:'false',
					readonly:false
				},
				editrules:{required:true, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("アラートレイヤ(*)")%>'},
				hidden:false},
			{name:'valid',
				width:'130',
				align:'left',
				formatter: 'select',
				edittype:'select',
				editable:true,
				editoptions:{value:'<%=lang.__("true: 有効;false: 無効")%>',
					defaultValue:'true',
					readonly:false
				},
				editrules:{required:true, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("有効・無効(*)")%>'},
				hidden:false},
		],
		ajaxGridOptions :{
			beforeSend: function(jqXHR) {
				var csrf_token = '${_csrf.token}';
				jqXHR.setRequestHeader('X-CSRF-Token', csrf_token);
			}
		},
		loadtext:'',
		loadui:'enable',
		loadonce:false,
		rowNum:30,
		rowList:[5,10,30,50,100],
		height: 'auto',
		multiselect: false,
		editurl:convertTabNameToMethodMame(tabName)+'/jqgridedit/',
		cellEdit: false,
		cellsubmit: 'clientArray',
		sortname: 'id',
		sortorder: 'ASC',
		subGrid: false,
		viewrecords: true,
		postData:{'loadonce':false},
		pager: ckanautoimport_info_pagerId,
		autowidth: true,
		autoencode: false,
		beforeProcessing:function(data){
			//selectタグ項目のグリッド表示を「コード値：デコード値」のラベル表示とする。
			var str = '';
			for(i=0; i < data.rows.length; i++){
				if(str != ''){
					str += '|d|';
				}
				var ref = data.rows[i].localgovInfo;
				if(ref != null){
					var refkey = ref.id;
					var refval = ref.pref + ref.city;
					str += refkey + ':' + refkey + '：' + refval;
				}else{
					str += '0:';
				}
			}
			$('#'+ckanautoimport_info_tabId).jqGrid('setColProp', 'localgovinfoid', {editoptions:{value:str}});
		},
		loadComplete : function () {
			//ページボタンセンター配置対策
			$('#'+ckanautoimport_info_pagerId+'_left').css('width','');
			//1行おきに背景色をかえる
			var rowIDs = $('#'+ckanautoimport_info_tabId).getDataIDs();
			$.each(rowIDs, function (i, item) {
				if (i % 2 == 0) {
					$('#'+item).removeClass('ui-widget-content');
					$('#'+item).addClass('myodd');
				}
			});
		},
		'loadError' : function (response, status, error){
			//Ajaxエラー時、error.jspを出力。
			var errorpage = response.responseText;
			window.top.document.body.innerHTML = errorpage;
		},
		ajaxSelectOptions :{
			error:function (response, status, error){
				//Ajaxエラー時、error.jspを出力。
				var errorpage = response.responseText;
				window.top.document.body.innerHTML = errorpage;
			}
		},
	});	//グリッドend

	//ナビゲーション
	$('#'+ckanautoimport_info_tabId).jqGrid('navGrid',
			'#'+ckanautoimport_info_pagerId,
			//ナビゲーションオプション設定
			{edit:true,add:true,del:true,refresh:true,
				beforeRefresh: function(){	//リフレッシュボタン押下時
					$('#'+ckanautoimport_info_tabId).jqGrid('setGridParam',{datatype:'json'});
					$('#'+ckanautoimport_info_tabId).jqGrid('setGridParam',{postData:{searchField:'',searchString:'',searchOper:''}}).trigger('reloadGrid');
					return [true,''];
				}
			},
			//編集フォームオプション設定
			{recreateForm: true,
				editCaption:'<%=lang.__("編集 - CKAN自動取込情報")%>',
				width:'auto',
				bSubmit:'<%=lang.__("保存")%>',
				bCancel:'<%=lang.__("キャンセル")%>',
				modal:true,
				closeOnEscape:true,
				zIndex: 100,
				beforeShowForm:function(formid){
					//編集前データをシリアライズ化してpostDataに一時保存
					var rowid = $('#'+ckanautoimport_info_tabId).jqGrid('getGridParam', 'selrow');
					var s = '';
					var rowdata = $('#'+ckanautoimport_info_tabId).jqGrid('getRowData', rowid);
					s += '&localgovinfoid='+rowdata.localgovinfoid;
					$('#'+ckanautoimport_info_tabId).jqGrid('setGridParam',{postData:{'serializedPreEditData': formid.serialize()+s}});
					//idをラベル表示にする。
					$('#tr_id .CaptionTD', formid).after('<td id="dispid">'+rowid+'</td>');
					$('#tr_id .DataTD', formid).hide();
					//フォームモードに編集モードを設定
					$(formid).after('<span id="myEditMode" style="display:none">edit</span>');
				},
				onclickSubmit:function(opt, data){
					return {'serializedPreEditData':$('#'+ckanautoimport_info_tabId).jqGrid('getGridParam','postData').serializedPreEditData};
				},
				afterSubmit:function(){
					$.extend($.jgrid.ajaxOptions, { async: false });
					var pagenum = $('#'+ckanautoimport_info_tabId).jqGrid('getGridParam', 'page');
					$('#'+ckanautoimport_info_tabId).jqGrid('setGridParam',{datatype:'json',page:pagenum,postData:{editing:true}});
					return [true,''];
				},
				afterComplete:function(response, postdata, formid){
					$('#'+ckanautoimport_info_tabId).jqGrid('setGridParam',{postData:{'serializedPreEditData': formid.serialize()}});
					if(response.responseText){
						var res = $.parseJSON(response.responseText);
						if(res){
							if(res.message){
								showMessage($.jgrid.jqID(this.p.id), res.message, $.jgrid.nav.alertcap);
							}
						}
					}
					var pagenum = $('#'+ckanautoimport_info_tabId).jqGrid('getGridParam', 'page');
					$('#'+ckanautoimport_info_tabId).trigger('reloadGrid',[{page:pagenum}]);
					$.extend($.jgrid.ajaxOptions, { async: true });
					return [true,''];
				},
				afterclickPgButtons:function(whichbutton, formid, rowid){
					$('#'+ckanautoimport_info_tabId).jqGrid('setGridParam',{postData:{'serializedPreEditData': formid.serialize()}});
					$('#tr_id #dispid', formid).remove();
					$('#tr_id .CaptionTD', formid).after('<td id="dispid">'+rowid+'</td>');
					$('#tr_id .DataTD', formid).hide();
					return [true,''];
				},
				ajaxEditOptions :{
					beforeSend: function(jqXHR) {
						var csrf_token = '${_csrf.token}';
						jqXHR.setRequestHeader('X-CSRF-Token', csrf_token);
					},
					error:function (response, status, error){
						var errorpage = response.responseText;
						window.top.document.body.innerHTML = errorpage;
					}
				},
				reloadAfterSubmit:true,
				afterShowForm: function(form) {
					showSample(form);
				},
			},
			//追加フォームオプション設定
			{recreateForm: true,
				width:'auto',
				addCaption:'<%=lang.__("追加 - CKAN自動取込情報")%>',
				bSubmit:'<%=lang.__("保存")%>',
				bCancel:'<%=lang.__("キャンセル")%>',
				modal:true,
				closeOnEscape:true,
				zIndex: 100,
				beforeShowForm:function(formid){
					$(formid).after('<span id="myEditMode" style="display:none">add</span>');
					$('#'+ckanautoimport_info_tabId).jqGrid('resetSelection');
					$('#tr_id', formid).hide();
				},
				beforeSubmit:function(postdata, formid){
					return [true,'',''];
				},
				afterSubmit:function(){
					$('#'+ckanautoimport_info_tabId).jqGrid('setGridParam',{datatype:'json'});
					return [true,''];
				},
				afterComplete:function(response, postdata, formid){
					var pagenum = $('#'+ckanautoimport_info_tabId).jqGrid('getGridParam', 'page');
					$('#'+ckanautoimport_info_tabId).trigger('reloadGrid',[{page:pagenum}]);
					return [true,''];
				},
				ajaxEditOptions :{
					beforeSend: function(jqXHR) {
						var csrf_token = '${_csrf.token}';
						jqXHR.setRequestHeader('X-CSRF-Token', csrf_token);
					},
					error:function (response, status, error){
						var errorpage = response.responseText;
						window.top.document.body.innerHTML = errorpage;
					}
				},
				reloadAfterSubmit:true,
				afterShowForm: function(form) {
					showSample(form);
				},
			},
			//削除フォームオプション設定
			{
				caption:'<%=lang.__("削除 - CKAN自動取込情報")%>',
				bSubmit:'<%=lang.__("削除")%>',
				bCancel:'<%=lang.__("キャンセル")%>',
				modal:true,
				closeOnEscape:true,
				afterComplete:function(response, postdata, formid){
					if(response.responseText){
						var res = $.parseJSON(response.responseText);
						if(res){
							if(res.message){
								showMessage($.jgrid.jqID(this.p.id), res.message, $.jgrid.nav.alertcap);
							}
						}
					}
					return [true,''];
				},
				ajaxDelOptions  :{
					beforeSend: function(jqXHR) {
						var csrf_token = '${_csrf.token}';
						jqXHR.setRequestHeader('X-CSRF-Token', csrf_token);
					},
					error:function (response, status, error){
						var errorpage = response.responseText;
						window.top.document.body.innerHTML = errorpage;
					}
				},
			},
			//検索時フォームオプション設定
			{recreateForm: true,
				sopt:['eq','ne','lt','le','gt','ge','bw','bn','ew','en','cn','nc'],
				modal:true,
				closeOnEscape:true
			}
		//コピーボタン
		).jqGrid(
			'navButtonAdd',
			'#'+ckanautoimport_info_pagerId,
			{
				id:'copy_ckanautoimport_info',
				caption:'',
				buttonicon:'ui-icon-newwin',
				position:'last',
				title:'<%=lang.__("コピー")%>',
				onClickButton:function(e){
					var rowid = $('#'+ckanautoimport_info_tabId).jqGrid('getGridParam', 'selrow');
					if(rowid){
						$('#'+ckanautoimport_info_tabId).jqGrid(
								'editGridRow',
								'new',
								{recreateForm: true,
									addCaption:'<%=lang.__("レコードコピー - CKAN自動取込情報")%>',
									bSubmit:'<%=lang.__("保存")%>',
									width:'auto',
									modal:true,
									closeAfterAdd:true,
									closeOnEscape:true,
									zIndex: 100,
									beforeShowForm:function(formid){
										$(formid).after('<span id="myEditMode" style="display:none">copy</span>');
										$('#tr_id', formid).hide();
									},
									beforeSubmit:function(postdata, formid){
										return [true,'',''];
									},
									afterSubmit: function(){
										$('#'+ckanautoimport_info_tabId).jqGrid('setGridParam',{datatype:'json'});
										return [true,''];
									},
									ajaxEditOptions :{
										beforeSend: function(jqXHR) {
											var csrf_token = '${_csrf.token}';
											jqXHR.setRequestHeader('X-CSRF-Token', csrf_token);
										}
									},
									afterShowForm: function(form) {
										showSample(form);
									},
								}
							);
						$('#'+ckanautoimport_info_tabId).jqGrid('GridToForm', rowid, $('#FrmGrid_'+ ckanautoimport_info_tabId).id);
						$('#FrmGrid_ckanautoimport_info #id').val('');
					}else{
						showMessage($.jgrid.jqID(this.p.id), $.jgrid.nav.alerttext, $.jgrid.nav.alertcap);
					}
				}
			}
	);	//グリッドナビゲーションend

	// 動的リサイズ。グリッド全体はmainFrameの画面幅の98%-開閉ハンドルで表示
	 $(window).bind('resize', function () {
	      $('#'+ckanautoimport_info_tabId).setGridWidth(getGridWidth(thisGridLevel));
	  }).trigger('resize');

	// 検索条件サンプル
	var showSample = function(form) {
		form.append('<div class="ui-widget-content ui-corner-all" style="padding:4px; margin:2px;">条件文例（Solr構文準拠）：<br>author:TEST AND tags:test-tag AND tags:ALERT-INFORMATION<br><br>日付（UTC）範囲指定：<br>information_date:[2026-01-01T00:00:00Z TO 2026-12-31T00:00:00Z]<br>以上：<br>information_date:[2026-01-01T00:00:00Z TO *]<br>以下：<br>information_date:[* TO 2026-12-31T00:00:00Z]<br></div>');
	};

}
