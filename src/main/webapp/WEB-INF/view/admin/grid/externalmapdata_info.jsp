<%/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
%>
<%@page pageEncoding="UTF-8"%>
<%@include file="../../common/jsp_lang.jsp" %>
function externalmapdata_info(subgrid_id, row_id){
	var tabName = 'externalmapdata_info';
	var externalmapdata_info_gridId = 'main';
	if(subgrid_id != null){
		externalmapdata_info_gridId = subgrid_id;
	}
	var externalmapdata_info_tabId = tabName;
	if(row_id != null){
		externalmapdata_info_tabId += row_id;
	}else{
		row_id = '';
	}
	var parentgrid_refkey = getParentgridRefkey(subgrid_id, 'menu_info', 'menuinfoid');

	var externalmapdata_info_pagerId = externalmapdata_info_tabId+'Nav';
	$('#'+externalmapdata_info_gridId).append('<table id="'+externalmapdata_info_tabId+'" class="scroll"></table><div id="'+externalmapdata_info_pagerId+'" class="scroll"></div>');

	var thisGridLevel = getBreadcrumb(subgrid_id!=''?getParentTableName(subgrid_id):'', tabName);

	//グリッド
	$('#'+externalmapdata_info_tabId).jqGrid({
		caption: '<%=lang.__("External map data info")%>',
		mtype: 'POST',
		url:convertTabNameToMethodMame(tabName)+'/jqgridindex/'+parentgrid_refkey+'/'+row_id+'',
		datatype: 'json',
		colNames: [
			'ID',
			'<%=lang.__("Menu ID")%>',
			'<%=lang.__("Identifier of metadata")%>',
			'<%=lang.__("Data name")%>',
			'<%=lang.__("Filter<!--2-->")%>',
			'<%=lang.__("Authorization info ID")%>',
			'<%=lang.__("Initially displayed flag")%>',
			'<%=lang.__("Legend folding")%>',
			'<%=lang.__("Search flag")%>',
			'<%=lang.__("Display order")%>',
			'<%=lang.__("Transmittance")%>',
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
				formoptions:{elmprefix:'', elmsuffix:'', label:'ID'},
				hidden:false},
			{name:'menuinfoid',
				width:'150',
				align:'left',
				formatter: 'customSelect',
				edittype:'text',
				editable:true,
				editoptions:{value:'',
					defaultValue:row_id,
					delimiter:'|d|',
					readonly:true
				},
				editrules:{required:true, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("Menu ID(*)")%>'},
				hidden:false},
			{name:'metadataid',
				width:'150',
				align:'left',
				formatter: 'nullstrToEmptyStrFmatter',
				edittype:'text',
				editable:true,
				editoptions:{value:'',
					defaultValue:'',
					readonly:false
					,style:'ime-mode:inactive'
				},
				editrules:{required:true, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("Identifier of metadata(*)")%>'},
				hidden:false},
			{name:'name',
				width:'150',
				align:'left',
				formatter: 'nullstrToEmptyStrFmatter',
				edittype:'text',
				editable:true,
				editoptions:{value:'',
					defaultValue:'',
					readonly:false
				},
				editrules:{required:true, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("Data name(*)")%>'},
				hidden:false},
			{name:'filterid',
				width:'150',
				align:'right',
				formatter: 'nullstrToEmptyStrFmatter',
				edittype:'text',
				editable:true,
				editoptions:{value:'',
					defaultValue:'',
					readonly:false
					,style:'ime-mode:inactive'
				},
				editrules:{required:false, number:false, integer:true, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("Filter<!--2-->")%>'},
				hidden:false},
			{name:'authorizationinfoid',
				width:'150',
				align:'left',
				formatter: 'customSelect',
				edittype:'select',
				editable:true,
				editoptions:{value:'',
					defaultValue:'',
					delimiter:'|d|',
					readonly:false
						,dataUrl:convertTabNameToMethodMame(tabName)+'/createSelectTag/authorizationinfoid/authorization_info/id/name',
						//フォームのプルダウン作成
						buildSelect: function (data) {
							var selectTag = $.parseJSON(data).selectTag;
							// 先頭に空行を追加しておく
							var blankRow = new Object();
							blankRow.key = '';
							blankRow.value = '';
							selectTag.unshift(blankRow);

							var rowid = $('#'+externalmapdata_info_tabId).jqGrid('getGridParam', 'selrow');
							var selectedId = null;
							if(rowid != null){
								//編集の場合
								var rowdata = $('#'+externalmapdata_info_tabId).jqGrid('getRowData', rowid);
								selectedId = rowdata.authorizationinfoid;
							}else{
							}
							return createSelectTag(rowid, selectTag, selectedId, 'externalmapdata_info', 'authorization_info');
						}
				},
				editrules:{required:false, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'int',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("Authorization info ID")%>'},
				hidden:false},
			{name:'visible',
				width:'150',
				align:'left',
				formatter: 'select',
				edittype:'select',
				editable:true,
				editoptions:{value:'true:true;false:false',
					defaultValue:'true',
					readonly:false
				},
				editrules:{required:true, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("Initially displayed flag(*)")%>'},
				hidden:false},
			{name:'closed',
				width:'150',
				align:'left',
				formatter: 'select',
				edittype:'select',
				editable:true,
				editoptions:{value:'true:true;false:false',
					defaultValue:'true',
					readonly:false
				},
				editrules:{required:true, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("Legend folding(*)")%>'},
				hidden:false},
			{name:'searchable',
				width:'150',
				align:'left',
				formatter: 'select',
				edittype:'select',
				editable:true,
				editoptions:{value:'true:true;false:false',
					defaultValue:'true',
					readonly:false
				},
				editrules:{required:true, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("Search flag(*)")%>'},
				hidden:false},
			{name:'disporder',
				width:'100',
				align:'right',
				formatter: 'nullstrToEmptyStrFmatter',
				edittype:'text',
				editable:true,
				editoptions:{value:'',
					defaultValue:'',
					readonly:false
					,style:'ime-mode:inactive'
				},
				editrules:{required:true, number:false, integer:true, email:false, edithidden:false},
				sortable:true,
				sorttype:'int',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("Display order(*)")%>'},
				hidden:false},
			{name:'layeropacity',
				width:'150',
				align:'left',
				formatter: 'select',
				edittype:'select',
				editable:true,
				editoptions:{value:': ;1:<%=lang.__("0%(nontransparent)")%>;0.9:10%;0.8:20%;0.7:30%;0.6:40%;0.5:50%;0.4:60%;0.3:70%;0.2:80%;0.1:90%',
					defaultValue:' ',
					readonly:false
				},
				editrules:{required:false, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("Transmittance")%>'},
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
		sortname: 'disporder',
		sortorder: 'ASC',
		subGrid: false,
		viewrecords: true,
		postData:{'loadonce':false},
		pager: externalmapdata_info_pagerId,
		autowidth: true,
		autoencode: false,
		beforeProcessing:function(data){
			//selectタグ項目のグリッド表示を「コード値：デコード値」のラベル表示とする。
			var str = '';
			for(i=0; i < data.rows.length; i++){
				if(str != ''){
					str += '|d|'
				}
				var ref = data.rows[i].menuInfo;
				if(ref != null){
					var refkey = ref.id;
					var refval = ref.name;
					str += refkey + ':' + refkey + '：' + refval;
				}

			}
			$('#'+externalmapdata_info_tabId).jqGrid('setColProp', 'menuinfoid', {editoptions:{value:str}});

			//selectタグ項目のグリッド表示を「コード値：デコード値」のラベル表示とする。
			var str = '';
			for(i=0; i < data.rows.length; i++){
				if(str != ''){
					str += '|d|'
				}
				var ref = data.rows[i].authorizationInfo;
				if(ref != null){
					var refkey = ref.id;
					var refval = ref.name;
					str += refkey + ':' + refkey + '：' + refval;
				}

			}
			$('#'+externalmapdata_info_tabId).jqGrid('setColProp', 'authorizationinfoid', {editoptions:{value:str}});
		},
		loadComplete : function (data) {
			//console.log(data); //Ajaxで取得したデータがdataに入ってくる。
			//1行おきに背景色をかえる
			var rowIDs = $('#'+externalmapdata_info_tabId).getDataIDs();
			$.each(rowIDs, function (i, item) {
				if (i % 2 == 0) {
					$('#'+item).removeClass('ui-widget-content');
					$('#'+item).addClass('myodd');
				}
			});
			//表示順のデフォルト値（現在の最大値+10）をセットする。
			var maxDisporder = $('#'+externalmapdata_info_tabId).jqGrid('getGridParam','userData').maxDisporder;
			$('#'+externalmapdata_info_tabId).jqGrid('setColProp', 'disporder', {editoptions:{defaultValue:maxDisporder+10}});
			if(getEditMode() == 'add'){
				//登録モードの場合、表示順のデフォルト値（現在の最大値+10）をフォームの表示順欄にセットする。
				$('#tr_disporder #disporder').val(maxDisporder+10);
			}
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
	$('#'+externalmapdata_info_tabId).jqGrid('navGrid',
		'#'+externalmapdata_info_pagerId,
		//ナビゲーションオプション設定
		{edit:true,add:true,del:true,refresh:true,
			beforeRefresh: function(){	//リフレッシュボタン押下時
				//リフレッシュ処理直前にdatatypeを再設定することで再度Ajaxでデータ取得する。
				$('#'+externalmapdata_info_tabId).jqGrid('setGridParam',{datatype:'json'});
				//リフレッシュで検索関連のパラメータが消されないため、絞りこまれた状態で再表示となってしまう。
				//そこで検索関連のパラメータを削除する。_searchは消せないようだ。
				$('#'+externalmapdata_info_tabId).jqGrid('setGridParam',{postData:{searchField:'',searchString:'',searchOper:''}}).trigger('reloadGrid');
				return [true,''];
			}
		},
		//編集フォームオプション設定
		{recreateForm: true,
			editCaption:'<%=lang.__("Edit - External map data info")%>',
			width:'auto',
			bSubmit:'<%=lang.__("Save")%>',
			bCancel:'<%=lang.__("Cancel")%>',
			modal:true,
			closeOnEscape:true,
			zIndex: 100,
			beforeShowForm:function(formid){
			//編集前データをシリアライズ化してpostDataに一時保存
				var rowid = $('#'+externalmapdata_info_tabId).jqGrid('getGridParam', 'selrow');
				var s = "";
				var rowdata = $('#'+externalmapdata_info_tabId).jqGrid('getRowData', rowid);
				s += '&menuinfoid='+rowdata.menuinfoid;
				var rowdata = $('#'+externalmapdata_info_tabId).jqGrid('getRowData', rowid);
				s += '&authorizationinfoid='+rowdata.authorizationinfoid;
				$('#'+externalmapdata_info_tabId).jqGrid('setGridParam',{postData:{'serializedPreEditData': formid.serialize()+s}});
				//idをラベル表示にする。
				$('#tr_id .CaptionTD', formid).after('<td id="dispid">'+rowid+'</td>');
				$('#tr_id .DataTD', formid).hide();
				$('#tr_menuinfoid .CaptionTD', formid).after('<td id="dispmenuinfoid">'+row_id+'</td>');
				$('#tr_menuinfoid .DataTD', formid).hide();
				//フォームモードに編集モードを設定
				$(formid).after('<span id="myEditMode" style="display:none">edit</span>');
			},
			afterShowForm:function(formid){
			},
			onclickSubmit:function(opt, data){
				//シリアライズ化しpostDataに一時保存した編集前データは何故か送信されないためこのイベントトリガーで送信する。
				return {'serializedPreEditData':$('#'+externalmapdata_info_tabId).jqGrid('getGridParam','postData').serializedPreEditData};
			},
			afterSubmit:function(){
				// 2017.08.09 SV 同期処理を有効化
				$.extend($.jgrid.ajaxOptions, { async: false });

				//サブミット後、グリッド再取得
				var pagenum = $('#'+externalmapdata_info_tabId).jqGrid('getGridParam', 'page');
				$('#'+externalmapdata_info_tabId).jqGrid('setGridParam',{datatype:'json',page:pagenum,postData:{editing:true}});

				return [true,''];
			},
			afterComplete:function(response, postdata, formid){
				//サブミット後、直前の編集データをシリアライズ化してpostDataに一時保存
				$('#'+externalmapdata_info_tabId).jqGrid('setGridParam',{postData:{'serializedPreEditData': formid.serialize()}});
				//サブミット後、更新処理でエラーがあった場合、アラートを表示する。
				if(response.responseText){
					var res = $.parseJSON(response.responseText);
					if(res){
						if(res.message){
							showMessage($.jgrid.jqID(this.p.id), res.message, $.jgrid.nav.alertcap);
						}
					}
				}
				var pagenum = $('#'+externalmapdata_info_tabId).jqGrid('getGridParam', 'page');
				$('#'+externalmapdata_info_tabId).trigger("reloadGrid",[{page:pagenum}]);

				// 2017.08.09 SV 同期処理を解除
				$.extend($.jgrid.ajaxOptions, { async: true });

				return [true,''];
			},
			afterclickPgButtons:function(whichbutton, formid, rowid){
				//編集前データをシリアライズ化してpostDataに一時保存。
				$('#'+externalmapdata_info_tabId).jqGrid('setGridParam',{postData:{'serializedPreEditData': formid.serialize()}});
				//idをラベル表示にする。
				$('#tr_id #dispid', formid).remove();
				$('#tr_id .CaptionTD', formid).after('<td id="dispid">'+rowid+'</td>');
				$('#tr_id .DataTD', formid).hide();
				$('#tr_menuinfoid #dispmenuinfoid', formid).remove();
				$('#tr_menuinfoid .CaptionTD', formid).after('<td id="dispmenuinfoid">'+row_id+'</td>');
				$('#tr_menuinfoid .DataTD', formid).hide();
				return [true,''];
			},
			ajaxEditOptions :{
				beforeSend: function(jqXHR) {
//						var csrf_token = '${cookie.JSESSIONID.value}';
					var csrf_token = '${_csrf.token}';
					jqXHR.setRequestHeader('X-CSRF-Token', csrf_token);
				},
				error:function (response, status, error){
						//Ajaxエラー時、error.jspを出力。
						var errorpage = response.responseText;
						window.top.document.body.innerHTML = errorpage;
					}
			},
			reloadAfterSubmit:true
		},
		//追加フォームオプション設定
		{recreateForm: true,
			width:'auto',
			addCaption:'<%=lang.__("Add - External map data info")%>',
			bSubmit:'<%=lang.__("Save")%>',
			bCancel:'<%=lang.__("Cancel")%>',
			modal:true,
			closeOnEscape:true,
			zIndex: 100,
			beforeShowForm:function(formid){
				//フォームモードに登録モードを設定
				$(formid).after('<span id="myEditMode" style="display:none">add</span>');
				//行選択をはずす。
				$('#'+externalmapdata_info_tabId).jqGrid('resetSelection');
				//idは非表示。
				$('#tr_id', formid).hide();
				$('#tr_menuinfoid .CaptionTD', formid).after('<td id="dispmenuinfoid">'+row_id+'</td>');
				$('#tr_menuinfoid .DataTD', formid).hide();
			},
			beforeSubmit:function(postdata, formid){
				return [true,"",""];
			},
			afterSubmit:function(){
				//サブミット後、グリッド再取得
				$('#'+externalmapdata_info_tabId).jqGrid('setGridParam',{datatype:'json'});
				return [true,''];
			},
			afterComplete:function(response, postdata, formid){
			},
			ajaxEditOptions :{
				beforeSend: function(jqXHR) {
//						var csrf_token = '${cookie.JSESSIONID.value}';
					var csrf_token = '${_csrf.token}';
					jqXHR.setRequestHeader('X-CSRF-Token', csrf_token);
				},
				error:function (response, status, error){
						//Ajaxエラー時、error.jspを出力。
						var errorpage = response.responseText;
						window.top.document.body.innerHTML = errorpage;
					}
			},
			reloadAfterSubmit:true
		},
		//削除フォームオプション設定
		{
			caption:'<%=lang.__("Delete - External map data info")%>',
			bSubmit:'<%=lang.__("Delete")%>',
			bCancel:'<%=lang.__("Cancel")%>',
			modal:true,
			closeOnEscape:true,
			afterComplete:function(response, postdata, formid){
				//サブミット後、削除処理でエラーがあった場合、アラートを表示する。
				if(response.responseText){
					var res = $.parseJSON(response.responseText);
					if(res){
						if(res.message){
							showMessage($.jgrid.jqID(this.p.id), res.message, $.jgrid.nav.alertcap);
							$('#'+externalmapdata_info_tabId).jqGrid('setGridParam',{datatype:'json'}).trigger('reloadGrid');
						}
					}
				}
				return [true,''];
			},
			ajaxDelOptions  :{
				beforeSend: function(jqXHR) {
//						var csrf_token = '${cookie.JSESSIONID.value}';
					var csrf_token = '${_csrf.token}';
					jqXHR.setRequestHeader('X-CSRF-Token', csrf_token);
				},
				error:function (response, status, error){
						//Ajaxエラー時、error.jspを出力。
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
		'#'+externalmapdata_info_pagerId,
		{
			id:'copy_externalmapdata_info',
			caption:'',
			buttonicon:'ui-icon-newwin',
			position:'last',
			title:'<%=lang.__("Copy")%>',
			onClickButton:function(e){
				var rowid = $('#'+externalmapdata_info_tabId).jqGrid('getGridParam', 'selrow');
				if(rowid){
					//コピー対象のグリッド列を選択済みの場合、コピーフォームを表示する。
					$('#'+externalmapdata_info_tabId).jqGrid(
							'editGridRow',
							'new',
							{recreateForm: true,
								addCaption:'<%=lang.__("Record copy - External map data info")%>',
								bSubmit:'<%=lang.__("Save")%>',
								width:'auto',
								modal:true,
								closeAfterAdd:true,
								closeOnEscape:true,
								zIndex: 100,
								beforeShowForm:function(formid){
									//フォームモードにコピーモードを設定
									$(formid).after('<span id="myEditMode" style="display:none">copy</span>');
									//idは非表示。
									$('#tr_id', formid).hide();
									$('#tr_menuinfoid .CaptionTD', formid).after('<td id="dispmenuinfoid">'+row_id+'</td>');
									$('#tr_menuinfoid .DataTD', formid).hide();
								},
								beforeSubmit:function(postdata, formid){
									return [true,"",""];
								},
								afterSubmit: function(){	//フォームサブミット後、グリッドデータをサーバから再取得する設定。
									// 2017.08.09 SV triggerがあると2重リロードするので廃止
									//$('#'+externalmapdata_info_tabId).jqGrid('setGridParam',{datatype:'json'}).trigger('reloadGrid');
									$('#'+externalmapdata_info_tabId).jqGrid('setGridParam',{datatype:'json'});
									return [true,''];
								},
								ajaxEditOptions :{
									beforeSend: function(jqXHR) {
//											var csrf_token = '${cookie.JSESSIONID.value}';
										var csrf_token = '${_csrf.token}';
										jqXHR.setRequestHeader('X-CSRF-Token', csrf_token);
									}
								}
							}
						);
					//グリッドの選択列データをコピーフォームへデフォルト値としてセットする。
					$('#'+externalmapdata_info_tabId).jqGrid('GridToForm', rowid, $('#FrmGrid_'+ externalmapdata_info_tabId).id);
					//idはコピーしない。
					$('#FrmGrid_externalmapdata_info #id').val('');
				}else{
					showMessage($.jgrid.jqID(this.p.id), $.jgrid.nav.alerttext, $.jgrid.nav.alertcap);
				}
			}
		}
	//表示順再附番
	).jqGrid(
		'navButtonAdd',
		'#'+externalmapdata_info_pagerId,
		{
			id:'renum_externalmapdata_info',
			caption:'',
			buttonicon:'ui-icon-arrowrefresh-1-n',
			position:'last',
			title:'<%=lang.__("display order number renumber")%>',
			onClickButton:function(e) {
				// ダイアログが作成されていない場合は作成する
				if ($('#renum_dialog').length <= 0) {
					$('body').append('<div id="renum_dialog"><\div>');
					$('#renum_dialog').dialog({
						title: "<%=lang.__("display order number renumber")%>",
						modal: true
					});
				}
				// ダイアログを表示する
				$('#renum_dialog').html('<%=lang.__("Proceed to renumber display order number?")%>');
				$('#renum_dialog').dialog({
					buttons: {
						OK: function() {
							// 表示順再附番を実行
							var url = convertTabNameToMethodMame(tabName)+'/jqgridedit/';
							var data = {
								oper: 'resetdisporder',
								parentgrid_refkey: 'menuinfoid',
								parentId: row_id
							};
//								var csrf_token = '${cookie.JSESSIONID.value}';
							var csrf_token = '${_csrf.token}';
							$('#renum_dialog').mask("<%=lang.__("Running")%>");
							$.ajax({
								dataType: "json",
								type: "POST",
								cache: false,
								url: url,
								data: data,
								headers: {
									'X-CSRF-Token': csrf_token
							 	},
								success: function(data) {
									// 更新件数を表示する
									$('#renum_dialog').unmask();
									$('#renum_dialog').text(data.count + '<%=lang.__("updated.")%>');
									$('#renum_dialog').dialog({
										buttons: {
											OK: function() {
												$('#'+externalmapdata_info_tabId).jqGrid('setGridParam',{datatype:'json'});
												$('#'+externalmapdata_info_tabId).trigger('reloadGrid');
												$('#renum_dialog').dialog('close');
											}
										}
									});
								},
								error: function(request, text, error) {
									$('#renum_dialog').unmask();
							 		alert("<%=lang.__("An error occurred.")%>");
									$('#renum_dialog').dialog('close');
								}
							});
						},
						'<%=lang.__("Cancel")%>': function() {
							$('#renum_dialog').dialog('close');
						}
					}
				});
				$('#renum_dialog').dialog('open');
			}
		}
	);	//グリッドナビゲーションend

	//リサイズ可能　リサイズできるようにすると横スクロールバーがでるため、一時コメントアウト
//	$('#'+externalmapdata_info_tabId).jqGrid('gridResize');

	// 動的リサイズ。グリッド全体はmainFrameの画面幅の98%-開閉ハンドルで表示
	 $(window).bind('resize', function () {
	      $('#'+externalmapdata_info_tabId).setGridWidth(getGridWidth(thisGridLevel));
	  }).trigger('resize');

}
