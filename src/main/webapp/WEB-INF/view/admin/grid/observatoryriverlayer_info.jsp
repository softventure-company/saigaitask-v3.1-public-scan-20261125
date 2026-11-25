<%/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
%>
<%@page pageEncoding="UTF-8"%>
<%@include file="../../common/jsp_lang.jsp" %>
<%@page import="jp.ecom_plat.saigaitask.util.Constants"%>
function observatoryriverlayer_info(subgrid_id, row_id){
	var tabName = 'observatoryriverlayer_info';
	var observatoryriverlayer_info_gridId = 'main';
	if(subgrid_id != null){
		observatoryriverlayer_info_gridId = subgrid_id;
	}
	var observatoryriverlayer_info_tabId = tabName;
	if(row_id != null){
		observatoryriverlayer_info_tabId += row_id;
	}else{
		row_id = '';
	}

	var observatoryriverlayer_info_pagerId = observatoryriverlayer_info_tabId+'Nav';
	$('#'+observatoryriverlayer_info_gridId).append('<table id="'+observatoryriverlayer_info_tabId+'" class="scroll"></table><div id="'+observatoryriverlayer_info_pagerId+'" class="scroll"></div>');

	var thisGridLevel = getBreadcrumb(subgrid_id!=''?getParentTableName(subgrid_id):'', tabName);

	//グリッド
	$('#'+observatoryriverlayer_info_tabId).jqGrid({
		caption: '<%=lang.__("River water level observation point layer info")%>',
		mtype: 'POST',
		url:convertTabNameToMethodMame(tabName)+'/jqgridindex/',
		datatype: 'json',
		colNames: [
			'ID',
			'<%=lang.__("Local gov. ID")%>',
			'<%=lang.__("Table ID")%>',
			'<%=lang.__("Value attribute ID")%>',
			'<%=lang.__("Attribute ID of time")%>',
			'<%=lang.__("Attribute ID of level")%>',
			'<%=lang.__("Notes")%>',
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
			{name:'localgovinfoid',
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
					dataUrl:convertTabNameToMethodMame(tabName)+'/createSelectTag/localgovinfoid/localgov_info/id/id',
					//フォームのプルダウン作成
					buildSelect: function (data) {
						var selectTag = $.parseJSON(data).selectTag;
						var rowid = $('#'+observatoryriverlayer_info_tabId).jqGrid('getGridParam', 'selrow');
						var selectedId = null;
						if(rowid != null){
							//編集の場合
							var rowdata = $('#'+observatoryriverlayer_info_tabId).jqGrid('getRowData', rowid);
							selectedId = rowdata.localgovinfoid;
						}else{
						}
						return createSelectTag(rowid, selectTag, selectedId, 'observatoryriverlayer_info', 'localgov_info', false);
					}
				},
				editrules:{required:true, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("Local gov. ID(*)")%>'},
				hidden:false},
			{name:'tablemasterinfoid',
				width:'150',
				align:'left',
				formatter: 'customSelect',
				edittype:'select',
				editable:true,
				editoptions:{value:'',
					defaultValue:'',
					delimiter:'|d|',
					readonly:false,
					dataUrl:convertTabNameToMethodMame(tabName)+'/createSelectTag/tablemasterinfoid/tablemaster_info/id/name',
					//フォームのプルダウン作成
					buildSelect: function (data) {
						var selectTag = $.parseJSON(data).selectTag;
						var rowid = $('#'+observatoryriverlayer_info_tabId).jqGrid('getGridParam', 'selrow');
						var selectedId = null;
						if(rowid != null){
							//編集の場合
							var rowdata = $('#'+observatoryriverlayer_info_tabId).jqGrid('getRowData', rowid);
							selectedId = rowdata.tablemasterinfoid;
						}else{
						}
						return createSelectTag(rowid, selectTag, selectedId, 'observatoryriverlayer_info', 'tablemaster_info', false);
					},
					// 変更があった場合は属性のプルダウンを更新する
					dataEvents: [
						{ type: 'change', fn: function(e) {initAttrSelect(); } },
					]
				},
				editrules:{required:true, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("Table ID(*)")%>'},
				hidden:false},
			{name:'attrvalue',
				width:'150',
				align:'left',
				formatter: 'nullstrToEmptyStrFmatter',
				edittype:'select',
				editable:true,
				editoptions:{
					value:':',
					defaultValue:'',
					readonly:false,
					//フォームのプルダウン作成
					delimiter:'|d|',
					dataUrl: convertTabNameToMethodMame(tabName)+'/createSelectTag/tablemasterinfoid/_attr/attrId/name?tablemasterId=<%=Constants.DUMMYTABLEMASTERINFOID_FOR_ADMINPULLDOWN%>',
					buildSelect: function (data) {
						// tablemasterinfoidの選択値でプルダウンを生成する
						var selectTag = null;
						var rowid = $('#'+observatoryriverlayer_info_tabId).jqGrid('getGridParam', 'selrow');
						var selectedId = null;
						var rowdata = $('#'+observatoryriverlayer_info_tabId).jqGrid('getRowData', rowid);
						var tablemasterid = rowdata.tablemasterinfoid;
						if(!tablemasterid){
							tablemasterid = '<%=Constants.DUMMYTABLEMASTERINFOID_FOR_ADMINPULLDOWN%>';
						}
						$.ajax({
							dataType: "json",
							type: "GET",
							cache: false,
							url: convertTabNameToMethodMame(tabName)+'/createSelectTag/tablemasterinfoid/_attr/attrId/name?tablemasterId=' + tablemasterid,
				 			async: false,
							success: function(data) {
								selectTag = data.selectTag;
							},
							error: function(XMLHttpRequest, textStatus, errorThrown) {
								alert("error : " + errorThrown);
							}
						});
						var retVal = createSelectTag(rowid, selectTag, selectedId, 'observatoryriverlayer_info', 'tablemaster_info');
						return retVal;
					}
				},
				editrules:{required:true, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("Value attribute ID(*)")%>'},
				hidden:false},
			{name:'attrtime',
				width:'150',
				align:'left',
				formatter: 'nullstrToEmptyStrFmatter',
				edittype:'select',
				editable:true,
				editoptions:{
					value:':',
					defaultValue:'',
					readonly:false,
					//フォームのプルダウン作成
					delimiter:'|d|',
					dataUrl: convertTabNameToMethodMame(tabName)+'/createSelectTag/tablemasterinfoid/_attr/attrId/name?tablemasterId=<%=Constants.DUMMYTABLEMASTERINFOID_FOR_ADMINPULLDOWN%>',
					buildSelect: function (data) {
						// tablemasterinfoidの選択値でプルダウンを生成する
						var selectTag = null;
						var rowid = $('#'+observatoryriverlayer_info_tabId).jqGrid('getGridParam', 'selrow');
						var selectedId = null;
						var rowdata = $('#'+observatoryriverlayer_info_tabId).jqGrid('getRowData', rowid);
						var tablemasterid = rowdata.tablemasterinfoid;
						if(!tablemasterid){
							tablemasterid = '<%=Constants.DUMMYTABLEMASTERINFOID_FOR_ADMINPULLDOWN%>';
						}
						$.ajax({
							dataType: "json",
							type: "GET",
							cache: false,
							url: convertTabNameToMethodMame(tabName)+'/createSelectTag/tablemasterinfoid/_attr/attrId/name?tablemasterId=' + tablemasterid,
				 			async: false,
							success: function(data) {
								selectTag = data.selectTag;
								// 必須カラムではないので空値を追加
								var emptyTag = {value: "", key: ""};
								selectTag.push(emptyTag);
							},
							error: function(XMLHttpRequest, textStatus, errorThrown) {
								alert("error : " + errorThrown);
							}
						});
						var retVal = createSelectTag(rowid, selectTag, selectedId, 'observatoryriverlayer_info', 'tablemaster_info');
						return retVal;
					}
				},
				editrules:{required:false, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("Attribute ID of time")%>'},
				hidden:false},
			{name:'attrlevel',
				width:'150',
				align:'left',
				formatter: 'nullstrToEmptyStrFmatter',
				edittype:'select',
				editable:true,
				editoptions:{
					value:':',
					defaultValue:'',
					readonly:false,
					//フォームのプルダウン作成
					delimiter:'|d|',
					dataUrl: convertTabNameToMethodMame(tabName)+'/createSelectTag/tablemasterinfoid/_attr/attrId/name?tablemasterId=<%=Constants.DUMMYTABLEMASTERINFOID_FOR_ADMINPULLDOWN%>',
					buildSelect: function (data) {
						// tablemasterinfoidの選択値でプルダウンを生成する
						var selectTag = null;
						var rowid = $('#'+observatoryriverlayer_info_tabId).jqGrid('getGridParam', 'selrow');
						var selectedId = null;
						var rowdata = $('#'+observatoryriverlayer_info_tabId).jqGrid('getRowData', rowid);
						var tablemasterid = rowdata.tablemasterinfoid;
						if(!tablemasterid){
							tablemasterid = '<%=Constants.DUMMYTABLEMASTERINFOID_FOR_ADMINPULLDOWN%>';
						}
						$.ajax({
							dataType: "json",
							type: "GET",
							cache: false,
							url: convertTabNameToMethodMame(tabName)+'/createSelectTag/tablemasterinfoid/_attr/attrId/name?tablemasterId=' + tablemasterid,
				 			async: false,
							success: function(data) {
								selectTag = data.selectTag;
							},
							error: function(XMLHttpRequest, textStatus, errorThrown) {
								alert("error : " + errorThrown);
							}
						});
						var retVal = createSelectTag(rowid, selectTag, selectedId, 'observatoryriverlayer_info', 'tablemaster_info');
						return retVal;
					}
				},
				editrules:{required:true, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("Attribute ID of level(*)")%>'},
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
		pager: observatoryriverlayer_info_pagerId,
		autowidth: true,
		autoencode: false,
		beforeProcessing:function(data){
			//selectタグ項目のグリッド表示を「コード値：デコード値」のラベル表示とする。
			var str = '';
			for(i=0; i < data.rows.length; i++){
				if(str != ''){
					str += '|d|'
				}
				var ref = data.rows[i].localgovInfo;
				if(ref != null){
					var refkey = ref.id;
					var refval = ref.pref + ref.city;
					str += refkey + ':' + refkey + '：' + refval;
				}

			}
			$('#'+observatoryriverlayer_info_tabId).jqGrid('setColProp', 'localgovinfoid', {editoptions:{value:str}});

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
			$('#'+observatoryriverlayer_info_tabId).jqGrid('setColProp', 'tablemasterinfoid', {editoptions:{value:str}});

		},
		loadComplete : function (data) {
			//ページボタンセンター配置対策
			$("#observatoryriverlayer_infoNav_left").css("width","");
			//console.log(data); //Ajaxで取得したデータがdataに入ってくる。
			//1行おきに背景色をかえる
			var rowIDs = $('#'+observatoryriverlayer_info_tabId).getDataIDs();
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
	$('#'+observatoryriverlayer_info_tabId).jqGrid('navGrid',
			'#'+observatoryriverlayer_info_pagerId,
			//ナビゲーションオプション設定
			{edit:true,add:true,del:true,refresh:true,
				beforeRefresh: function(){	//リフレッシュボタン押下時
					//リフレッシュ処理直前にdatatypeを再設定することで再度Ajaxでデータ取得する。
					$('#'+observatoryriverlayer_info_tabId).jqGrid('setGridParam',{datatype:'json'});
					//リフレッシュで検索関連のパラメータが消されないため、絞りこまれた状態で再表示となってしまう。
					//そこで検索関連のパラメータを削除する。_searchは消せないようだ。
					$('#'+observatoryriverlayer_info_tabId).jqGrid('setGridParam',{postData:{searchField:'',searchString:'',searchOper:''}}).trigger('reloadGrid');
					return [true,''];
				}
			},
			//編集フォームオプション設定
			{recreateForm: true,
				editCaption:'<%=lang.__("Edit - River water level observation point layer info")%>',
				width:'auto',
				bSubmit:'<%=lang.__("Save")%>',
				bCancel:'<%=lang.__("Cancel")%>',
				modal:true,
				closeOnEscape:true,
				zIndex: 100,
				beforeShowForm:function(formid){
				//編集前データをシリアライズ化してpostDataに一時保存
					var rowid = $('#'+observatoryriverlayer_info_tabId).jqGrid('getGridParam', 'selrow');
					var s = "";
					var rowdata = $('#'+observatoryriverlayer_info_tabId).jqGrid('getRowData', rowid);
					s += '&localgovinfoid='+rowdata.localgovinfoid;
					var rowdata = $('#'+observatoryriverlayer_info_tabId).jqGrid('getRowData', rowid);
					s += '&tablemasterinfoid='+rowdata.tablemasterinfoid;
					$('#'+observatoryriverlayer_info_tabId).jqGrid('setGridParam',{postData:{'serializedPreEditData': formid.serialize()+s}});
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
					//「属性ID」のプルダウン作成
					initAttrSelect();
					$.ajaxSetup({ async: true });
				},
				onclickSubmit:function(opt, data){
					//シリアライズ化しpostDataに一時保存した編集前データは何故か送信されないためこのイベントトリガーで送信する。
					return {'serializedPreEditData':$('#'+observatoryriverlayer_info_tabId).jqGrid('getGridParam','postData').serializedPreEditData};
				},
				afterSubmit:function(){
					// 2017.08.09 SV 同期処理を有効化
					$.extend($.jgrid.ajaxOptions, { async: false });

					//サブミット後、グリッド再取得
	  				var pagenum = $('#'+observatoryriverlayer_info_tabId).jqGrid('getGridParam', 'page');
					$('#'+observatoryriverlayer_info_tabId).jqGrid('setGridParam',{datatype:'json',page:pagenum,postData:{editing:true}});

					return [true,''];
				},
				afterComplete:function(response, postdata, formid){
					//サブミット後、直前の編集データをシリアライズ化してpostDataに一時保存
					$('#'+observatoryriverlayer_info_tabId).jqGrid('setGridParam',{postData:{'serializedPreEditData': formid.serialize()}});
					//サブミット後、更新処理でエラーがあった場合、アラートを表示する。
					if(response.responseText){
						var res = $.parseJSON(response.responseText);
						if(res){
							if(res.message){
								showMessage($.jgrid.jqID(this.p.id), res.message, $.jgrid.nav.alertcap);
							}
						}
					}
					var pagenum = $('#'+observatoryriverlayer_info_tabId).jqGrid('getGridParam', 'page');
					$('#'+observatoryriverlayer_info_tabId).trigger("reloadGrid",[{page:pagenum}]);

					// 2017.08.09 SV 同期処理を解除
					$.extend($.jgrid.ajaxOptions, { async: true });

					return [true,''];
				},
				afterclickPgButtons:function(whichbutton, formid, rowid){
					//編集前データをシリアライズ化してpostDataに一時保存。
					$('#'+observatoryriverlayer_info_tabId).jqGrid('setGridParam',{postData:{'serializedPreEditData': formid.serialize()}});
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
				addCaption:'<%=lang.__("Add - River water level observation point layer info")%>',
				bSubmit:'<%=lang.__("Save")%>',
				bCancel:'<%=lang.__("Cancel")%>',
				modal:true,
				closeOnEscape:true,
				zIndex: 100,
				beforeShowForm:function(formid){
					//フォームモードに登録モードを設定
					$(formid).after('<span id="myEditMode" style="display:none">add</span>');
					//行選択をはずす。
					$('#'+observatoryriverlayer_info_tabId).jqGrid('resetSelection');
					//idは非表示。
					$('#tr_id', formid).hide();
				},
				beforeInitData:function(formid){
					//「テーブルID」のプルダウンが作成さた後で afterShowForm が呼ばれるように、一時的に非同期動作を禁止する
					$.ajaxSetup({ async: false });
				},
				afterShowForm:function(formid){
					//「属性ID」のプルダウン作成
					initAttrSelect();
					$.ajaxSetup({ async: true });
				},
				beforeSubmit:function(postdata, formid){
					return [true,"",""];
				},
				afterSubmit:function(){
					//サブミット後、グリッド再取得
					$('#'+observatoryriverlayer_info_tabId).jqGrid('setGridParam',{datatype:'json'});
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
				caption:'<%=lang.__("Delete - River water level observation point layer info")%>',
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
								$('#'+observatoryriverlayer_info_tabId).jqGrid('setGridParam',{datatype:'json'}).trigger('reloadGrid');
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
			'#'+observatoryriverlayer_info_pagerId,
			{
				id:'copy_observatoryriverlayer_info',
				caption:'',
				buttonicon:'ui-icon-newwin',
				position:'last',
				title:'<%=lang.__("Copy")%>',
				onClickButton:function(e){
					var rowid = $('#'+observatoryriverlayer_info_tabId).jqGrid('getGridParam', 'selrow');
					if(rowid){
						//「テーブルID」のプルダウンが作成さた後で initAttrSelect() が呼ばれるように、一時的に非同期動作を禁止する
						$.ajaxSetup({ async: false });

						//コピー対象のグリッド列を選択済みの場合、コピーフォームを表示する。
						$('#'+observatoryriverlayer_info_tabId).jqGrid(
								'editGridRow',
								'new',
								{recreateForm: true,
									addCaption:'<%=lang.__("Record copy - River water level observation point layer info")%>',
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
										//$('#'+observatoryriverlayer_info_tabId).jqGrid('setGridParam',{datatype:'json'}).trigger('reloadGrid');
										$('#'+observatoryriverlayer_info_tabId).jqGrid('setGridParam',{datatype:'json'});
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
						$('#'+observatoryriverlayer_info_tabId).jqGrid('GridToForm', rowid, $('#FrmGrid_'+ observatoryriverlayer_info_tabId).id);
						//idはコピーしない。
						$('#FrmGrid_observatoryriverlayer_info #id').val('');
						//「属性ID」のプルダウン作成
						initAttrSelect();
						$.ajaxSetup({ async: true });
					}else{
						showMessage($.jgrid.jqID(this.p.id), $.jgrid.nav.alerttext, $.jgrid.nav.alertcap);
					}
				}
			}
	);	//グリッドナビゲーションend

	//リサイズ可能　リサイズできるようにすると横スクロールバーがでるため、一時コメントアウト
//	$('#'+observatoryriverlayer_info_tabId).jqGrid('gridResize');

	// 動的リサイズ。グリッド全体はmainFrameの画面幅の98%-開閉ハンドルで表示
	 $(window).bind('resize', function () {
	      $('#'+observatoryriverlayer_info_tabId).setGridWidth(getGridWidth(thisGridLevel));
	  }).trigger('resize');

	//「属性ID」のプルダウン初期化
	function initAttrSelect() {
		var objid = '#tablemasterinfoid';
		var attrcols = [
			{ name: 'attrvalue', required:true },
			{ name: 'attrtime',  required:false },
			{ name: 'attrlevel', required:true },
		];
		makeAttrSelect(observatoryriverlayer_info_tabId, tabName, attrcols, objid);
	}

}
