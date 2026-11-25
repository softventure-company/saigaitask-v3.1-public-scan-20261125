<%/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
%>
<%@page pageEncoding="UTF-8"%>
<%@include file="../../common/jsp_lang.jsp" %>
<%@page import="jp.ecom_plat.saigaitask.util.Constants"%>
function summarylist_info(subgrid_id, row_id){
	var tabName = 'summarylist_info';
	var summarylist_info_gridId = 'main';
	if(subgrid_id != null){
		summarylist_info_gridId = subgrid_id;
	}
	var summarylist_info_tabId = tabName;
	if(row_id != null){
		summarylist_info_tabId += row_id;
	}else{
		row_id = '';
	}

	var summarylist_info_pagerId = summarylist_info_tabId+'Nav';
	$('#'+summarylist_info_gridId).append('<table id="'+summarylist_info_tabId+'" class="scroll"></table><div id="'+summarylist_info_pagerId+'" class="scroll"></div>');

	var thisGridLevel = getBreadcrumb(subgrid_id!=''?getParentTableName(subgrid_id):'', tabName);

	//グリッド
	$('#'+summarylist_info_tabId).jqGrid({
		caption: '<%=lang.__("Summary list info")%>',
		mtype: 'POST',
		url:convertTabNameToMethodMame(tabName)+'/jqgridindex/',
		datatype: 'json',
		colNames: [
			'ID',
			'<%=lang.__("Local gov. ID")%>',
			'<%=lang.__("Summary target table ID")%>',
			'<%=lang.__("Table ID")%>',
			'<%=lang.__("Local gov. code<!--2-->")%>',
			'<%=lang.__("graphic aggregation")%>',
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
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("ID")%>'},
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
						var rowid = $('#'+summarylist_info_tabId).jqGrid('getGridParam', 'selrow');
						var selectedId = null;
						if(rowid != null){
							//編集の場合
							var rowdata = $('#'+summarylist_info_tabId).jqGrid('getRowData', rowid);
							selectedId = rowdata.localgovinfoid;
						}else{
						}
						return createSelectTag(rowid, selectTag, selectedId, 'summarylist_info', 'localgov_info', false);
					}
				},
				editrules:{required:true, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'int',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("Local gov. ID(*)")%>'},
				hidden:false},
			{name:'targettablemasterinfoid',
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
					dataUrl:convertTabNameToMethodMame(tabName)+'/createSelectTag/targettablemasterinfoid/tablemaster_info/id/name',
					//フォームのプルダウン作成
					buildSelect: function (data) {
						var selectTag = $.parseJSON(data).selectTag;
						var rowid = $('#'+summarylist_info_tabId).jqGrid('getGridParam', 'selrow');
						var selectedId = null;
						if(rowid != null){
							//編集の場合
							var rowdata = $('#'+summarylist_info_tabId).jqGrid('getRowData', rowid);
							selectedId = rowdata.targettablemasterinfoid;
						}else{
						}
						return createSelectTag(rowid, selectTag, selectedId, 'summarylist_info', 'tablemaster_info', false);
					}
				},
				editrules:{required:true, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'int',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("Summary target table ID(*)")%>'},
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
						var rowid = $('#'+summarylist_info_tabId).jqGrid('getGridParam', 'selrow');
						var selectedId = null;
						if(rowid != null){
							//編集の場合
							var rowdata = $('#'+summarylist_info_tabId).jqGrid('getRowData', rowid);
							selectedId = rowdata.tablemasterinfoid;
						}else{
						}
						return createSelectTag(rowid, selectTag, selectedId, 'summarylist_info', 'tablemaster_info', false);
					},
					// 変更があった場合は属性のプルダウンを更新する
					dataEvents: [
						{ type: 'change', fn: function(e) {initAttrSelect(); } },
					]
				},
				editrules:{required:true, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'int',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("Table ID(*)")%>'},
				hidden:false},
			{name:'localgovcode',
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
						var rowid = $('#'+summarylist_info_tabId).jqGrid('getGridParam', 'selrow');
						var selectedId = null;
						var rowdata = $('#'+summarylist_info_tabId).jqGrid('getRowData', rowid);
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
						var retVal = createSelectTag(rowid, selectTag, selectedId, 'summarylist_info', 'tablemaster_info', true);
						return retVal;
					}
				},
				editrules:{required:false, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("Local gov. code<!--2-->")%>'},
				hidden:false},
			{name:'geomsummary',
				width:'150',
				align:'left',
				formatter: 'customSelect',
				edittype:'select',
				editable:true,
				editoptions:{value:'',
					defaultValue:'',
					delimiter:'|d|',
					readonly:false
						,dataUrl:convertTabNameToMethodMame(tabName)+'/createSelectTag/geomsummary/0/0/0',
						//フォームのプルダウン作成
						buildSelect: function (data) {
							var selectTag = $.parseJSON(data).selectTag;

							// プルダウンを構成するデータがなかった場合
							if(selectTag.length <= 0 || selectTag.length === null){
								var alerttext = "<%=lang.__("Check the setting of summary target table id of summary list info.")%>";
								showMessage($.jgrid.jqID(this.p.id), alerttext, $.jgrid.nav.alertcap, 'undefined','undefined',350);
							}

							var rowid = $('#'+summarylist_info_tabId).jqGrid('getGridParam', 'selrow');
							var selectedId = null;
							if(rowid != null){
								//編集の場合
								var rowdata = $('#'+summarylist_info_tabId).jqGrid('getRowData', rowid);
								selectedId = rowdata.function;
							}else{
							}
							var addBlank = true;
							var retVal = createSelectTag(rowid, selectTag, selectedId, null, null, addBlank);
							return retVal;
					}
				},
				editrules:{required:false, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("graphic aggregation")%>'},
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
		subGrid: true,
		viewrecords: true,
		postData:{'loadonce':false},
		pager: summarylist_info_pagerId,
		autowidth: true,
		autoencode: false, // 22/02/10 HTMLエスケープしないに変更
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
			$('#'+summarylist_info_tabId).jqGrid('setColProp', 'localgovinfoid', {editoptions:{value:str}});

			//selectタグ項目のグリッド表示を「コード値：デコード値」のラベル表示とする。
			var str = '';
			for(i=0; i < data.rows.length; i++){
				if(str != ''){
					str += '|d|'
				}
				var ref = data.rows[i].targettablemasterInfo;
				if(ref != null){
					var refkey = ref.id;
					var refval = ref.name;
					str += refkey + ':' + refkey + '：' + refval;
				}

			}
			$('#'+summarylist_info_tabId).jqGrid('setColProp', 'targettablemasterinfoid', {editoptions:{value:str}});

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
			$('#'+summarylist_info_tabId).jqGrid('setColProp', 'tablemasterinfoid', {editoptions:{value:str}});

			//selectタグ項目のグリッド表示を「デコード値」のラベル表示とする。（図形集計）
			var selectTagMap = {};
			var selectTagList = data.geomsummarySelectTag;
			for(var key in selectTagList) {
				var selectTag = selectTagList[key];
				selectTagMap[selectTag.key] = selectTag.value;
			}
			var str = '';
			for(i=0; i < data.rows.length; i++){
				if(str != ''){
					str += '|d|'
				}
				var refkey = data.rows[i].geomsummary;
				var refval = selectTagMap[refkey];
				if(refval != null){
					str += refkey + ':' + refval.replace(":","：");
				}

			}
			$('#'+summarylist_info_tabId).jqGrid('setColProp', 'geomsummary', {editoptions:{value:str}});
		},
		loadComplete : function (data) {
			//ページボタンセンター配置対策
			$("#summarylist_infoNav_left").css("width","");
			//console.log(data); //Ajaxで取得したデータがdataに入ってくる。
			//1行おきに背景色をかえる
			var rowIDs = $('#'+summarylist_info_tabId).getDataIDs();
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

	//

	var summarylistInfoValidator = function(postdata) {
		// 自治体コード項目名と図形集計のどちらかが設定されているかチェック
		if((postdata.localgovcode=="" && postdata.geomsummary=="")
			|| (postdata.localgovcode!="" && postdata.geomsummary!="")) {
			 return [false, lang.__("Be sure to set either the municipality code name or the graphic aggregation. <br/>(Both cannot be set)."),""];
		}
		return [true,"",""];
	}

	//ナビゲーション
	$('#'+summarylist_info_tabId).jqGrid('navGrid',
			'#'+summarylist_info_pagerId,
			//ナビゲーションオプション設定
			{edit:true,add:true,del:true,refresh:true,
				beforeRefresh: function(){	//リフレッシュボタン押下時
					//リフレッシュ処理直前にdatatypeを再設定することで再度Ajaxでデータ取得する。
					$('#'+summarylist_info_tabId).jqGrid('setGridParam',{datatype:'json'});
					//リフレッシュで検索関連のパラメータが消されないため、絞りこまれた状態で再表示となってしまう。
					//そこで検索関連のパラメータを削除する。_searchは消せないようだ。
					$('#'+summarylist_info_tabId).jqGrid('setGridParam',{postData:{searchField:'',searchString:'',searchOper:''}}).trigger('reloadGrid');
					return [true,''];
				}
			},
			//編集フォームオプション設定
			{recreateForm: true,
				editCaption:'<%=lang.__("Edit - Summary list info")%>',
				width:'auto',
				bSubmit:'<%=lang.__("Save")%>',
				bCancel:'<%=lang.__("Cancel")%>',
				modal:true,
				closeOnEscape:true,
				zIndex: 100,
				beforeShowForm:function(formid){
				//編集前データをシリアライズ化してpostDataに一時保存
					var rowid = $('#'+summarylist_info_tabId).jqGrid('getGridParam', 'selrow');
					var s = "";
					var rowdata = $('#'+summarylist_info_tabId).jqGrid('getRowData', rowid);
					s += '&localgovinfoid='+rowdata.localgovinfoid;
					var rowdata = $('#'+summarylist_info_tabId).jqGrid('getRowData', rowid);
					s += '&targettablemasterinfoid='+rowdata.targettablemasterinfoid;
					var rowdata = $('#'+summarylist_info_tabId).jqGrid('getRowData', rowid);
					s += '&tablemasterinfoid='+rowdata.tablemasterinfoid;
					$('#'+summarylist_info_tabId).jqGrid('setGridParam',{postData:{'serializedPreEditData': formid.serialize()+s}});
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
				beforeSubmit:function(postdata, formid){
					return summarylistInfoValidator(postdata);
				},
				onclickSubmit:function(opt, data){
					//シリアライズ化しpostDataに一時保存した編集前データは何故か送信されないためこのイベントトリガーで送信する。
					return {'serializedPreEditData':$('#'+summarylist_info_tabId).jqGrid('getGridParam','postData').serializedPreEditData};
				},
				afterSubmit:function(){
					// 2017.08.09 SV 同期処理を有効化
					$.extend($.jgrid.ajaxOptions, { async: false });

					//サブミット後、グリッド再取得
					var pagenum = $('#'+summarylist_info_tabId).jqGrid('getGridParam', 'page');
					$('#'+summarylist_info_tabId).jqGrid('setGridParam',{datatype:'json',page:pagenum,postData:{editing:true}});
					return [true,''];
				},
				afterComplete:function(response, postdata, formid){
					//サブミット後、直前の編集データをシリアライズ化してpostDataに一時保存
					$('#'+summarylist_info_tabId).jqGrid('setGridParam',{postData:{'serializedPreEditData': formid.serialize()}});
					//サブミット後、更新処理でエラーがあった場合、アラートを表示する。
					if(response.responseText){
						var res = $.parseJSON(response.responseText);
						if(res){
							if(res.message){
								showMessage($.jgrid.jqID(this.p.id), res.message, $.jgrid.nav.alertcap);
							}
						}
					}
					var pagenum = $('#'+summarylist_info_tabId).jqGrid('getGridParam', 'page');
					$('#'+summarylist_info_tabId).trigger("reloadGrid",[{page:pagenum}]);

					// 2017.08.09 SV 同期処理を解除
					$.extend($.jgrid.ajaxOptions, { async: true });

					return [true,''];
				},
				afterclickPgButtons:function(whichbutton, formid, rowid){
					//編集前データをシリアライズ化してpostDataに一時保存。
					$('#'+summarylist_info_tabId).jqGrid('setGridParam',{postData:{'serializedPreEditData': formid.serialize()}});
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
				addCaption:' ' + '<%=lang.__("Add - Summary list info")%>',
				bSubmit:'<%=lang.__("Save")%>',
				bCancel:'<%=lang.__("Cancel")%>',
				modal:true,
				closeOnEscape:true,
				zIndex: 100,
				beforeShowForm:function(formid){
					//フォームモードに登録モードを設定
					$(formid).after('<span id="myEditMode" style="display:none">add</span>');
					//行選択をはずす。
					$('#'+summarylist_info_tabId).jqGrid('resetSelection');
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
					return summarylistInfoValidator(postdata);
				},
				afterSubmit:function(){
					//サブミット後、グリッド再取得
					$('#'+summarylist_info_tabId).jqGrid('setGridParam',{datatype:'json'});
					return [true,''];
				},
				//pagenum を設定しないと、追加実施後、ページャーに不具合発生する
				afterComplete:function(response, postdata, formid){
					var pagenum = $('#'+summarylist_info_tabId).jqGrid('getGridParam', 'page');
					$('#'+summarylist_info_tabId).trigger("reloadGrid",[{page:pagenum}]);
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
				caption:'<%=lang.__("Delete - Summary list info")%>',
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
			'#'+summarylist_info_pagerId,
			{
				id:'copy_summarylist_info',
				caption:'',
				buttonicon:'ui-icon-newwin',
				position:'last',
				title:'<%=lang.__("Copy")%>',
				onClickButton:function(e){
					var rowid = $('#'+summarylist_info_tabId).jqGrid('getGridParam', 'selrow');
					if(rowid){
						//「テーブルID」のプルダウンが作成さた後で initAttrSelect() が呼ばれるように、一時的に非同期動作を禁止する
						$.ajaxSetup({ async: false });

						//コピー対象のグリッド列を選択済みの場合、コピーフォームを表示する。
						$('#'+summarylist_info_tabId).jqGrid(
								'editGridRow',
								'new',
								{recreateForm: true,
									addCaption:'<%=lang.__("Copy - Summary list info")%>',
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
										return summarylistInfoValidator(postdata);
									},
									afterSubmit: function(){	//フォームサブミット後、グリッドデータをサーバから再取得する設定。
										// 2017.08.09 SV triggerがあると2重リロードするので廃止
										//$('#'+summarylist_info_tabId).jqGrid('setGridParam',{datatype:'json'}).trigger('reloadGrid');
										$('#'+summarylist_info_tabId).jqGrid('setGridParam',{datatype:'json'});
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
						$('#'+summarylist_info_tabId).jqGrid('GridToForm', rowid, $('#FrmGrid_'+ summarylist_info_tabId).id);
						//idはコピーしない。
						$('#FrmGrid_summarylist_info #id').val('');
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
//	$('#'+summarylist_info_tabId).jqGrid('gridResize');

	// 動的リサイズ。グリッド全体はmainFrameの画面幅の98%-開閉ハンドルで表示
	 $(window).bind('resize', function () {
	      $('#'+summarylist_info_tabId).setGridWidth(getGridWidth(thisGridLevel));
	  }).trigger('resize');

	//「属性ID」のプルダウン初期化
	function initAttrSelect() {
		var objid = '#tablemasterinfoid';
		var attrcols = [
			{ name: 'localgovcode', required:false }, // 自治体コード項目名	で空欄を選択可
		];
		makeAttrSelect(summarylist_info_tabId, tabName, attrcols, objid);
	}

	//サブグリッド設定
	$('#'+summarylist_info_tabId).jqGrid('setGridParam',
			{subGridRowExpanded: function(subgrid_id, row_id) {
				summarylistcolumn_info(subgrid_id, row_id);
			}}
	);	//サブグリッドend

}
