<%/* Copyright (c) 2015 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
%>
<%@page pageEncoding="UTF-8"%>
<%@include file="../../common/jsp_lang.jsp" %>
<%@page import="jp.ecom_plat.saigaitask.util.Constants"%>
function statusmonitoritem_info(subgrid_id, row_id){
	var tabName = 'statusmonitoritem_info';
	var statusmonitoritem_info_gridId = 'main';
	if(subgrid_id != null){
		statusmonitoritem_info_gridId = subgrid_id;
	}
	var statusmonitoritem_info_tabId = tabName;
	if(row_id != null){
		statusmonitoritem_info_tabId += row_id;
	}else{
		row_id = '';
	}
	var parentgrid_refkey = getParentgridRefkey(subgrid_id, 'statusmonitor_info', 'statusmonitorinfoid');

	var statusmonitoritem_info_pagerId = statusmonitoritem_info_tabId+'Nav';
	$('#'+statusmonitoritem_info_gridId).append('<table id="'+statusmonitoritem_info_tabId+'" class="scroll"></table><div id="'+statusmonitoritem_info_pagerId+'" class="scroll"></div>');

	var thisGridLevel = getBreadcrumb(subgrid_id!=''?getParentTableName(subgrid_id):'', tabName);

	//グリッド
	$('#'+statusmonitoritem_info_tabId).jqGrid({
		caption: '<%=lang.__("Status monitor item info")%>',
		mtype: 'POST',
		url:convertTabNameToMethodMame(tabName)+'/jqgridindex/'+parentgrid_refkey+'/'+row_id+'',
		datatype: 'json',
		colNames: [
			'ID',
			'<%=lang.__("Status monitor info ID")%>',
			'<%=lang.__("Table ID")%>',
			'<%=lang.__("Calculation")%>',
			'<%=lang.__("Valid / invalid")%>',
			'<%=lang.__("Notes")%>',
			'<%=lang.__("Display order")%>',
		],
		colModel:[
			{name:'id',
				width:'60',
				align:'left',
				formatter: 'nullstrToEmptyStrFmatter',
				edittype:'text',
				editable:true,
				editoptions:{
					value:'',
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
			{name:'statusmonitorinfoid',
				width:'150',
				align:'left',
				formatter: 'customSelect',
				edittype:'select',
				editable:true,
				editoptions:{
					value:'',
					defaultValue:'',
					delimiter:'|d|',
					readonly:false,
					dataUrl:convertTabNameToMethodMame(tabName)+'/createSelectTag/statusmonitorinfoid/statusmonitor_info/id/id',
					//フォームのプルダウン作成
					buildSelect: function (data) {
						var selectTag = $.parseJSON(data).selectTag;
						var rowid = $('#'+statusmonitoritem_info_tabId).jqGrid('getGridParam', 'selrow');
						var selectedId = null;
						if(rowid != null){
							//編集の場合
							var rowdata = $('#'+statusmonitoritem_info_tabId).jqGrid('getRowData', rowid);
							selectedId = rowdata.statusmonitorinfoid;
						}else{
						}
						return createSelectTag(rowid, selectTag, selectedId, 'statusmonitoritem_info', 'statusmonitor_info', false);
					}
				},
				editrules:{required:true, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("Status monitor info ID")%>'},
				hidden:false},
			{name:'tablemasterinfoid',
				width:'150',
				align:'left',
				formatter: 'customSelect',
				edittype:'select',
				editable:true,
				editoptions:{
					value:'',
					defaultValue:'',
					delimiter:'|d|',
					readonly:false,
					dataUrl:convertTabNameToMethodMame(tabName)+'/createSelectTag/tablemasterinfoid/tablemaster_info/id/name',
					//フォームのプルダウン作成
					buildSelect: function (data) {
						var selectTag = $.parseJSON(data).selectTag;
						var rowid = $('#'+statusmonitoritem_info_tabId).jqGrid('getGridParam', 'selrow');
						var selectedId = null;
						if(rowid != null){
							//編集の場合
							var rowdata = $('#'+statusmonitoritem_info_tabId).jqGrid('getRowData', rowid);
							selectedId = rowdata.tablemasterinfoid;
						}else{
						}
						return createSelectTag(rowid, selectTag, selectedId, 'statusmonitoritem_info', 'tablemaster_info');
					},
					// 変更があった場合はcalculationのプルダウンを更新する
					dataEvents: [
						{ type: 'change', fn: function(e) {initFuctionSelect(); } },
					]
				},
				editrules:{required:true, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("Table ID(*)")%>'},
				hidden:false},
			{name:'calculation',
				width:'150',
				align:'left',
				formatter: 'customSelect',
				edittype:'select',
				editable:true,
				editoptions:{
					value:'',
					defaultValue:'',
					delimiter:'|d|',
					readonly:false,
					dataUrl:convertTabNameToMethodMame(tabName)+'/createFunctionSelectTag/<%=Constants.DUMMYTABLEMASTERINFOID_FOR_ADMINPULLDOWN%>',
					//フォームのプルダウン作成
					buildSelect: function (data) {
						// tablemasterinfoidの選択値でプルダウンを生成する
						var selectTag = null;
						var rowid = $('#'+statusmonitoritem_info_tabId).jqGrid('getGridParam', 'selrow');
						var selectedId = null;
						var rowdata = $('#'+statusmonitoritem_info_tabId).jqGrid('getRowData', rowid);
						var tablemasterid = rowdata.tablemasterinfoid;
						if(!tablemasterid){
							tablemasterid = '<%=Constants.DUMMYTABLEMASTERINFOID_FOR_ADMINPULLDOWN%>';
						}
						$.ajax({
							dataType: "json",
							type: "GET",
							cache: false,
							url: convertTabNameToMethodMame(tabName)+'/createFunctionSelectTag/' + tablemasterid + '',
				 			async: false,
							success: function(data) {
								selectTag = data.selectTag;
							},
							error: function(XMLHttpRequest, textStatus, errorThrown) {
								alert("error : " + errorThrown);
							}
						});
						var retVal = createSelectTag(rowid, selectTag, selectedId, 'statusmonitoritem_info', 'tablemaster_info');
						return retVal;
					},
				},
				editrules:{required:true, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("Calculation(*)")%>'},
				hidden:false},
			{name:'valid',
				width:'130',
				align:'left',
				formatter: 'select',
				edittype:'select',
				editable:true,
				editoptions:{
					value:'<%=lang.__("true: enable;false: disable")%>',
					defaultValue:'true',
					readonly:false
				},
				editrules:{required:true, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("Valid / invalid(*)")%>'},
				hidden:false},
			{name:'note',
				width:'150',
				align:'left',
				formatter: 'nullstrToEmptyStrFmatter',
				edittype:'textarea',
				editable:true,
				editoptions:{
					value:'',
					defaultValue:'',
					readonly:false
					,style:'ime-mode:active'
				},
				editrules:{required:false, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("Notes")%>'},
				hidden:false},
			{name:'disporder',
				width:'100',
				align:'right',
				formatter: 'nullstrToEmptyStrFmatter',
				edittype:'text',
				editable:true,
				editoptions:{
					value:'',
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
		pager: statusmonitoritem_info_pagerId,
		autowidth: true,
		autoencode: false,
		beforeProcessing:function(data){
			//selectタグ項目のグリッド表示を「コード値：デコード値」のラベル表示とする。
			var str = '';
			for(i=0; i < data.rows.length; i++){
				if(str != ''){
					str += '|d|'
				}
				var ref = data.rows[i].statusmonitorInfo;
				if(ref != null){
					var refkey = ref.id;
					var refval = ref.id;
					// str += refkey + ':' + refkey + '：' + refval;
					str += refkey  + ':' + refkey;
				}

			}
			$('#'+statusmonitoritem_info_tabId).jqGrid('setColProp', 'statusmonitorinfoid', {editoptions:{value:str}});

			//selectタグ項目のグリッド表示を「コード値：デコード値」のラベル表示とする。
			var str = '';
			for(i=0; i < data.rows.length; i++){
				if(str != ''){
					str += '|d|'
				}
				var ref = data.rows[i].tablemasterInfo;
				if(ref != null){
					var refkey = ref.id;
					var refval = ref.name;
					str += refkey + ':' + refkey + '：' + refval;
				}
			}
			$('#'+statusmonitoritem_info_tabId).jqGrid('setColProp', 'tablemasterinfoid', {editoptions:{value:str}});


			//selectタグ項目のグリッド表示を「デコード値」のラベル表示とする。（演算）
			var functionSelectItems;
			var str = '';
			for(i=0; i < data.rows.length; i++){
				if(str != ''){
					str += '|d|'
				}

				// コード値とデコード値のセットリストをサーバから取得
				var tablemasterid = data.rows[i].tablemasterInfo.id;
				$.ajax({
					type: 'POST',
					url: convertTabNameToMethodMame(tabName)+'/createFunctionSelectTag/' + tablemasterid + '',
	 				dataType: 'json',
	 				async: false,
	 			}).done(function( selectItemData ) {
	 				functionSelectItems = selectItemData.selectTag;
				});
				
				// グリッドの値がコード値が一致した場合、そのデコード値をラベルにセットする
				var ref = data.rows[i].calculation;
				if(ref != null){
					var refkey = ref;
					var refval = '';
					for(j=0; j < functionSelectItems.length;j++){
						if(functionSelectItems[j].key === refkey ){
							refval = functionSelectItems[j].value;
							break;
						}
					}
					str += refkey+':'+ refval;
				}
			}
			$('#'+statusmonitoritem_info_tabId).jqGrid('setColProp', 'calculation', {editoptions:{value:str}});
		},
		loadComplete : function (data) {
			//ページボタンセンター配置対策
			$("#statusmonitoritem_infoNav_left").css("width","");
			//console.log(data); //Ajaxで取得したデータがdataに入ってくる。
			//1行おきに背景色をかえる
			var rowIDs = $('#'+statusmonitoritem_info_tabId).getDataIDs();
			$.each(rowIDs, function (i, item) {
				if (i % 2 == 0) {
					$('#'+item).removeClass('ui-widget-content');
					$('#'+item).addClass('myodd');
				}
			});
			//表示順のデフォルト値（現在の最大値+10）をセットする。
			var maxDisporder = $('#'+statusmonitoritem_info_tabId).jqGrid('getGridParam','userData').maxDisporder;
			$('#'+statusmonitoritem_info_tabId).jqGrid('setColProp', 'disporder', {editoptions:{defaultValue:maxDisporder+10}});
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
	$('#'+statusmonitoritem_info_tabId).jqGrid('navGrid',
			'#'+statusmonitoritem_info_pagerId,
			//ナビゲーションオプション設定
			{edit:true,add:true,del:true,refresh:true,
				beforeRefresh: function(){	//リフレッシュボタン押下時
					//リフレッシュ処理直前にdatatypeを再設定することで再度Ajaxでデータ取得する。
					$('#'+statusmonitoritem_info_tabId).jqGrid('setGridParam',{datatype:'json'});
					//リフレッシュで検索関連のパラメータが消されないため、絞りこまれた状態で再表示となってしまう。
					//そこで検索関連のパラメータを削除する。_searchは消せないようだ。
					$('#'+statusmonitoritem_info_tabId).jqGrid('setGridParam',{postData:{searchField:'',searchString:'',searchOper:''}}).trigger('reloadGrid');
					return [true,''];
				}
			},
			//編集フォームオプション設定
			{recreateForm: true,
				editCaption:'<%=lang.__("edit - status monitor info")%>',
				width:'auto',
				bSubmit:'<%=lang.__("Save")%>',
				bCancel:'<%=lang.__("Cancel")%>',
				modal:true,
				closeOnEscape:true,
				zIndex: 100,
				beforeShowForm:function(formid){
				//編集前データをシリアライズ化してpostDataに一時保存
					var rowid = $('#'+statusmonitoritem_info_tabId).jqGrid('getGridParam', 'selrow');
					var s = "";
					var rowdata = $('#'+statusmonitoritem_info_tabId).jqGrid('getRowData', rowid);
					s += '&statusmonitorinfoid='+rowdata.statusmonitorinfoid;
					var rowdata = $('#'+statusmonitoritem_info_tabId).jqGrid('getRowData', rowid);
					s += '&tablemasterinfoid='+rowdata.tablemasterinfoid;

					$('#'+statusmonitoritem_info_tabId).jqGrid('setGridParam',{postData:{'serializedPreEditData': formid.serialize()+s}});
					//idをラベル表示にする。
					$('#tr_id .CaptionTD', formid).after('<td id="dispid">'+rowid+'</td>');
					$('#tr_id .DataTD', formid).hide();
					//フォームモードに編集モードを設定
					$(formid).after('<span id="myEditMode" style="display:none">edit</span>');
				},
				beforeInitData:function(formid){
					//「テーブルID」のプルダウンが作成さた後で afterShowForm が呼ばれるように、一時的に非同期動作を禁止する
					$.ajaxSetup({ async: false });
				},
				afterShowForm:function(formid){
					//「ファンクションID」のプルダウン作成
					initFuctionSelect();
					$.ajaxSetup({ async: true });
					var rowid = $('#'+statusmonitoritem_info_tabId).jqGrid('getGridParam', 'selrow');
					var rowdata = $('#'+statusmonitoritem_info_tabId).jqGrid('getRowData', rowid);
				},
				onclickSubmit:function(opt, data){
					//シリアライズ化しpostDataに一時保存した編集前データは何故か送信されないためこのイベントトリガーで送信する。
					return {'serializedPreEditData':$('#'+statusmonitoritem_info_tabId).jqGrid('getGridParam','postData').serializedPreEditData};
				},
				afterSubmit:function(){
					// 2017.08.09 SV 同期処理を有効化
					$.extend($.jgrid.ajaxOptions, { async: false });

					//サブミット後、グリッド再取得
					var pagenum = $('#'+statusmonitoritem_info_tabId).jqGrid('getGridParam', 'page');
					$('#'+statusmonitoritem_info_tabId).jqGrid('setGridParam',{datatype:'json',page:pagenum,postData:{editing:true}});

					return [true,''];
				},
				afterComplete:function(response, postdata, formid){
					//サブミット後、直前の編集データをシリアライズ化してpostDataに一時保存
					$('#'+statusmonitoritem_info_tabId).jqGrid('setGridParam',{postData:{'serializedPreEditData': formid.serialize()}});
					//サブミット後、更新処理でエラーがあった場合、アラートを表示する。
					if(response.responseText){
						var res = $.parseJSON(response.responseText);
						if(res){
							if(res.message){
								showMessage($.jgrid.jqID(this.p.id), res.message, $.jgrid.nav.alertcap);
							}
						}
					}
					var pagenum = $('#'+statusmonitoritem_info_tabId).jqGrid('getGridParam', 'page');
					$('#'+statusmonitoritem_info_tabId).trigger("reloadGrid",[{page:pagenum}]);

					// 同期処理を解除
					$.extend($.jgrid.ajaxOptions, { async: true });

					return [true,''];
				},
				afterclickPgButtons:function(whichbutton, formid, rowid){
					//編集前データをシリアライズ化してpostDataに一時保存。
					$('#'+statusmonitoritem_info_tabId).jqGrid('setGridParam',{postData:{'serializedPreEditData': formid.serialize()}});
					//idをラベル表示にする。
					$('#tr_id #dispid', formid).remove();
					$('#tr_id .CaptionTD', formid).after('<td id="dispid">'+rowid+'</td>');
					$('#tr_id .DataTD', formid).hide();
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
				addCaption:' ' + '<%=lang.__("add - status monitor info")%>',
				bSubmit:'<%=lang.__("Save")%>',
				bCancel:'<%=lang.__("Cancel")%>',
				modal:true,
				closeOnEscape:true,
				zIndex: 100,
				beforeShowForm:function(formid){
					//フォームモードに登録モードを設定
					$(formid).after('<span id="myEditMode" style="display:none">add</span>');
					//行選択をはずす。
					$('#'+statusmonitoritem_info_tabId).jqGrid('resetSelection');
					//idは非表示。
					$('#tr_id', formid).hide();
				},
				beforeInitData:function(formid){
					//「テーブルID」のプルダウンが作成さた後で afterShowForm が呼ばれるように、一時的に非同期動作を禁止する
					$.ajaxSetup({ async: false });
				},
				afterShowForm:function(formid){
					//「ファンクションID」のプルダウン作成
					initFuctionSelect();
					$.ajaxSetup({ async: true });
				},
				beforeSubmit:function(postdata, formid){
					return [true,"",""];
				},
				afterSubmit:function(){
					//サブミット後、グリッド再取得
					$('#'+statusmonitoritem_info_tabId).jqGrid('setGridParam',{datatype:'json'});
					return [true,''];
				},
				//pagenum を設定しないと、追加実施後、ページャーに不具合発生する
				afterComplete:function(response, postdata, formid){
					var pagenum = $('#'+statusmonitoritem_info_tabId).jqGrid('getGridParam', 'page');
					$('#'+statusmonitoritem_info_tabId).trigger("reloadGrid",[{page:pagenum}]);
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
			//削除フォームオプション設定
			{
				caption:'<%=lang.__("Delete - Menu task info")%>',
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
								$('#'+statusmonitoritem_info_tabId).jqGrid('setGridParam',{datatype:'json'}).trigger('reloadGrid');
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
			'#'+statusmonitoritem_info_pagerId,
			{
				id:'copy_statusmonitoritem_info',
				caption:'',
				buttonicon:'ui-icon-newwin',
				position:'last',
				title:'<%=lang.__("Copy")%>',
				onClickButton:function(e){
					var rowid = $('#'+statusmonitoritem_info_tabId).jqGrid('getGridParam', 'selrow');
					if(rowid){
						//「テーブルID」のプルダウンが作成された後で initFuctionSelect() が呼ばれるように、一時的に非同期動作を禁止する
						$.ajaxSetup({ async: false });
						//コピー対象のグリッド列を選択済みの場合、コピーフォームを表示する。
						$('#'+statusmonitoritem_info_tabId).jqGrid(
								'editGridRow',
								'new',
								{recreateForm: true,
									addCaption:'<%=lang.__("Record copy - Menu task info")%>',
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
									},
									beforeSubmit:function(postdata, formid){
										return [true,"",""];
									},
									afterSubmit: function(){	//フォームサブミット後、グリッドデータをサーバから再取得する設定。
										// 2017.08.09 SV triggerがあると2重リロードするので廃止
										//$('#'+statusmonitoritem_info_tabId).jqGrid('setGridParam',{datatype:'json'}).trigger('reloadGrid');
										$('#'+statusmonitoritem_info_tabId).jqGrid('setGridParam',{datatype:'json'});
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
						$('#'+statusmonitoritem_info_tabId).jqGrid('GridToForm', rowid, $('#FrmGrid_'+ statusmonitoritem_info_tabId).id);
						//idはコピーしない。
						$('#FrmGrid_statusmonitoritem_info #id').val('');
						//「ファンクションID」のプルダウン作成
						initFuctionSelect();
						$.ajaxSetup({ async: true });
					}else{
						showMessage($.jgrid.jqID(this.p.id), $.jgrid.nav.alerttext, $.jgrid.nav.alertcap);
					}
				}
			}
		//表示順再附番
		).jqGrid(
			'navButtonAdd',
			'#'+statusmonitoritem_info_pagerId,
			{
				id:'renum_statusmonitoritem_info',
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
									parentgrid_refkey: 'statusmonitorinfoid',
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
													$('#'+statusmonitoritem_info_tabId).jqGrid('setGridParam',{datatype:'json'});
													$('#'+statusmonitoritem_info_tabId).trigger('reloadGrid');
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
//	$('#'+statusmonitoritem_info_tabId).jqGrid('gridResize');

	// 動的リサイズ。グリッド全体はmainFrameの画面幅の98%-開閉ハンドルで表示
	 $(window).bind('resize', function () {
	      $('#'+statusmonitoritem_info_tabId).setGridWidth(getGridWidth(thisGridLevel));
	  }).trigger('resize');


	//「ファンクションID」のプルダウン初期化
	function initFuctionSelect() {
		var objid = '#tablemasterinfoid';
		var attrcols = [
			{ name: 'calculation', required:true },
		];
		// colModelのdataEventsでonChangeを指定するようにしたので不要になった
		// 似たような実装を持ている箇所は同様に直すこと
		//$('#tablemasterinfoid').on('change', function() {
		//	makeFunctionSelect(statusmonitoritem_info_tabId, tabName, attrcols, objid);
		//});
		makeFunctionSelect(statusmonitoritem_info_tabId, tabName, attrcols, objid);
	}

	/**
	 * ファンクションIDのプルダウンを作成する関数。
	 */
	function makeFunctionSelect(tabId, tabName, attrcols, objid) {
		var tablemasterid = $(objid).val();
		//console.log(tablemasterid);
		if (!tablemasterid) tablemasterid = '<%=Constants.DUMMYTABLEMASTERINFOID_FOR_ADMINPULLDOWN%>';
		$.ajax({
			dataType: "json",
			type: "GET",
			cache: false,
			url: convertTabNameToMethodMame(tabName)+'/createFunctionSelectTag/' + tablemasterid + '',
 			async: false,
			//フォームのプルダウン作成
			success: function(data) {
				var selectTag = data.selectTag;
				var rowid = $('#'+tabId).jqGrid('getGridParam', 'selrow');
				var rowdata = $('#'+tabId).jqGrid('getRowData', rowid);
				$.each(attrcols, function(j, attrcol) {
					//全項目削除
					$("#"+attrcol.name).children().remove();
					selectedId = rowdata[attrcol.name] || '';
					//項目追加
					for (var i = 0; i < selectTag.length; i++) {
						var selected = (selectTag[i].key == selectedId) ? 'selected=" selected"' : '';
						$('#'+attrcol.name).append('<option value="'+ selectTag[i].key + '"' + selected + '>' + selectTag[i].value + '</option>');
					}
					//空の項目を１個追加
					if (selectTag.length <= 0 || !attrcol.required)
						$('#'+attrcol.name).append('<option value=""></option>');
				});
			},
			error: function(XMLHttpRequest, textStatus, errorThrown) {
				alert("error : " + errorThrown);
			}
		});
	}
}
