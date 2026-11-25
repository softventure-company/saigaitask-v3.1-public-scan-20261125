<%/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
%>
<%@page pageEncoding="UTF-8"%>
<%@include file="../../common/jsp_lang.jsp" %>
function aipromptmng_info(subgrid_id, row_id){
	var tabName = 'aipromptmng_info';
	var aipromptmng_info_gridId = 'main';
	if(subgrid_id != null){
		aipromptmng_info_gridId = subgrid_id;
	}
	var aipromptmng_info_tabId = tabName;
	if(row_id != null){
		aipromptmng_info_tabId += row_id;
	}else{
		row_id = '';
	}

	var aipromptmng_info_pagerId = aipromptmng_info_tabId+'Nav';
	$('#'+aipromptmng_info_gridId).append('<table id="'+aipromptmng_info_tabId+'" class="scroll"></table><div id="'+aipromptmng_info_pagerId+'" class="scroll"></div>');

	var thisGridLevel = getBreadcrumb(subgrid_id!=''?getParentTableName(subgrid_id):'', tabName);

	//グリッド
	$('#'+aipromptmng_info_tabId).jqGrid({
		caption: '<%=lang.__("AIプロンプト管理")%>',
		mtype: 'POST',
		url:convertTabNameToMethodMame(tabName)+'/jqgridindex/',
		datatype: 'json',
		colNames: [
				'ID',
				'<%=lang.__("Local gov. ID")%>',
				'<%=lang.__("種別")%>',
				'<%=lang.__("本文")%>',
				'<%=lang.__("表示順")%>',
				'<%=lang.__("備考")%>',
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
				formoptions:{elmprefix:'', elmsuffix:'', label:'ID'},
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
							var rowid = $('#'+aipromptmng_info_tabId).jqGrid('getGridParam', 'selrow');
							var selectedId = null;
							if(rowid != null){
								//編集の場合
								var rowdata = $('#'+aipromptmng_info_tabId).jqGrid('getRowData', rowid);
								selectedId = rowdata.localgovinfoid;
							}else{
							}
							return createSelectTag(rowid, selectTag, selectedId, 'aipromptmng_info', 'localgov_info');
						}
				},
				editrules:{required:true, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("Local gov. ID(*)")%>'},
				hidden:false},
				{name:'type',
				width:'150',
				align:'left',
				formatter: 'nullstrToEmptyStrFmatter',
				edittype:'select',
				editable:true,
				editoptions:{value:'<%=lang.__("1:１：マスタレイヤ判定;2:２： 地物登録更新判定;3:３： 地物属性判定;4: ４：コパイロット相談")%>',
				defaultValue:'1',
				readonly:false
				},
				editrules:{required:true, number:false, integer:false, email:false},
				sortable:true,
				sorttype:'int',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("種別")%>'},
				hidden:false},
				{name:'text',
				width:'150',
				align:'left',
				formatter: 'nullstrToEmptyStrFmatter',
				edittype:'textarea',
				editable:true,
				editoptions:{value:'', defaultValue:'', readonly:false
				},
				editrules:{required:false, number:false, integer:false, email:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("本文")%>'},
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
				{name:'note',
				width:'150',
				align:'left',
				formatter: 'nullstrToEmptyStrFmatter',
				edittype:'textarea',
				editable:true,
				editoptions:{value:'', defaultValue:'', readonly:false
				},
				editrules:{required:false, number:false, integer:false, email:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("備考")%>'},
				hidden:false},
				{name:'valid',
				width:'150',
				align:'left',
				formatter: 'select',
				edittype:'select',
				editable:true,
				editoptions:{value:'true:true;false:false', defaultValue:'true', readonly:false
				},
				editrules:{required:false, number:false, integer:false, email:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("有効・無効")%>'},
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
		pager: aipromptmng_info_pagerId,
		autowidth: true,
		autoencode: false,
		beforeProcessing:function(data){
			//selectタグ項目のグリッド表示を「コード値：デコード値」のラベル表示とする。
			var str = '';
			var added = {};
			for(i=0; i < data.rows.length; i++){
				var ref = data.rows[i].localgovInfo;
				var refkey, entry;
				if(ref != null){
					refkey = ref.id;
					entry = refkey + ':' + refkey + '：' + ref.pref + ref.city;
				} else {
					// localgovInfoが無い場合はIDをそのまま表示
					refkey = data.rows[i].localgovinfoid;
					if(refkey == null) continue;
					entry = String(refkey) + ':' + String(refkey);
				}
				if(!added[refkey]) {
					if(str != '') str += '|d|';
					str += entry;
					added[refkey] = true;
				}
			}
			$('#'+aipromptmng_info_tabId).jqGrid('setColProp', 'localgovinfoid', {editoptions:{value:str}});
		},
		loadComplete : function (data) {
			//ページボタンセンター配置対策
			$("#aipromptmng_infoNav_left").css("width","");
			//console.log(data); //Ajaxで取得したデータがdataに入ってくる。
			//1行おきに背景色をかえる
			var rowIDs = $('#'+aipromptmng_info_tabId).getDataIDs();
			$.each(rowIDs, function (i, item) {
				if (i % 2 == 0) {
					$('#'+item).removeClass('ui-widget-content');
					$('#'+item).addClass('myodd');
				}
			});
			//表示順のデフォルト値（現在の最大値+10）をセットする。
			var maxDisporder = $('#'+aipromptmng_info_tabId).jqGrid('getGridParam','userData').maxDisporder;
			$('#'+aipromptmng_info_tabId).jqGrid('setColProp', 'disporder', {editoptions:{defaultValue:maxDisporder+10}});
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
	$('#'+aipromptmng_info_tabId).jqGrid('navGrid',
			'#'+aipromptmng_info_pagerId,
			//ナビゲーションオプション設定
			{edit:true,add:true,del:true,refresh:true,
				beforeRefresh: function(){	//リフレッシュボタン押下時
					//リフレッシュ処理直前にdatatypeを再設定することで再度Ajaxでデータ取得する。
					$('#'+aipromptmng_info_tabId).jqGrid('setGridParam',{datatype:'json'});
					//リフレッシュで検索関連のパラメータが消されないため、絞りこまれた状態で再表示となってしまう。
					//そこで検索関連のパラメータを削除する。_searchは消せないようだ。
					$('#'+aipromptmng_info_tabId).jqGrid('setGridParam',{postData:{searchField:'',searchString:'',searchOper:''}}).trigger('reloadGrid');
					return [true,''];
				}
			},
		//編集フォームオプション設定
		{recreateForm: true,
			editCaption:'<%=lang.__("編集 - AIプロンプト管理")%>',
			width:'auto',
			bSubmit:'<%=lang.__("Save")%>',
			bCancel:'<%=lang.__("Cancel")%>',
			modal:true,
			closeOnEscape:true,
			zIndex: 100,
			beforeShowForm:function(formid){
			//編集前データをシリアライズ化してpostDataに一時保存
				var rowid = $('#'+aipromptmng_info_tabId).jqGrid('getGridParam', 'selrow');
				var s = "";
				var rowdata = $('#'+aipromptmng_info_tabId).jqGrid('getRowData', rowid);
				s += '&localgovinfoid='+rowdata.localgovinfoid;
				$('#'+aipromptmng_info_tabId).jqGrid('setGridParam',{postData:{'serializedPreEditData': formid.serialize()+s}});
				var rowid = $('#'+aipromptmng_info_tabId).jqGrid('getGridParam', 'selrow');
				var data = $('#'+aipromptmng_info_tabId).jqGrid('getRowData', rowid);
				//idをラベル表示にする。
				$('#tr_id .CaptionTD', formid).after('<td id="dispid">'+rowid+'</td>');
				$('#tr_id .DataTD', formid).hide();
				//フォームモードに編集モードを設定
				$(formid).after('<span id="myEditMode" style="display:none">edit</span>');
			},
			afterShowForm:function(formid){
			},
			onclickSubmit:function(opt, data){
				//シリアライズ化しpostDataに一時保存した編集前データは何故か送信されないためこのイベントトリガーで送信する。
				return {'serializedPreEditData':$('#'+aipromptmng_info_tabId).jqGrid('getGridParam','postData').serializedPreEditData};
			},
			afterSubmit:function(){
				// 2017.08.09 SV 同期処理を有効化
				$.extend($.jgrid.ajaxOptions, { async: false });

				//サブミット後、グリッド再取得
				var pagenum = $('#'+aipromptmng_info_tabId).jqGrid('getGridParam', 'page');
				$('#'+aipromptmng_info_tabId).jqGrid('setGridParam',{datatype:'json',page:pagenum,postData:{editing:true}});

				return [true,''];
			},
			afterComplete:function(response, postdata, formid){
				//暗号化データがあればグリッドとフォームで保持
				var rowid = $('#'+aipromptmng_info_tabId).jqGrid('getGridParam', 'selrow');
				var res = $.parseJSON(response.responseText);
				//サブミット後、直前の編集データをシリアライズ化してpostDataに一時保存
				$('#'+aipromptmng_info_tabId).jqGrid('setGridParam',{postData:{'serializedPreEditData': formid.serialize()}});
				//サブミット後、更新処理でエラーがあった場合、アラートを表示する。
				if(response.responseText){
					var res = $.parseJSON(response.responseText);
					if(res){
						if(res.message){
							showMessage($.jgrid.jqID(this.p.id), res.message, $.jgrid.nav.alertcap);
						}
					}
				}
				var pagenum = $('#'+aipromptmng_info_tabId).jqGrid('getGridParam', 'page');
				$('#'+aipromptmng_info_tabId).trigger("reloadGrid",[{page:pagenum}]);

				// 2017.08.09 SV 同期処理を解除
				$.extend($.jgrid.ajaxOptions, { async: true });

				return [true,''];
			},
			afterclickPgButtons:function(whichbutton, formid, rowid){
				//編集前データをシリアライズ化してpostDataに一時保存。
				$('#'+aipromptmng_info_tabId).jqGrid('setGridParam',{postData:{'serializedPreEditData': formid.serialize()}});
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
			addCaption:'<%=lang.__("追加 - AIプロンプト管理")%>',
			bSubmit:'<%=lang.__("Save")%>',
			bCancel:'<%=lang.__("Cancel")%>',
			modal:true,
			closeOnEscape:true,
			zIndex: 100,
			beforeShowForm:function(formid){
				//フォームモードに登録モードを設定
				$(formid).after('<span id="myEditMode" style="display:none">add</span>');
				//行選択をはずす。
				$('#'+aipromptmng_info_tabId).jqGrid('resetSelection');
				//idは非表示。
				$('#tr_id', formid).hide();
			},
			beforeSubmit:function(postdata, formid){
				//カスタム入力チェック
				if(postdata.password == ""){
					return [false,"<%=lang.__("Login Password: This field is required.")%>",""];
				}
				return [true,"",""];
			},
			afterSubmit:function(){
				//サブミット後、グリッド再取得
				$('#'+aipromptmng_info_tabId).jqGrid('setGridParam',{datatype:'json'});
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
			caption:'<%=lang.__("削除 - AIプロンプト管理")%>',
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
							$('#'+aipromptmng_info_tabId).jqGrid('setGridParam',{datatype:'json'}).trigger('reloadGrid');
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
	)	//グリッドナビゲーションend

	<c:if test="${admin}" >
		//コピーボタン
		$('#'+aipromptmng_info_tabId).jqGrid(
			'navButtonAdd',
			'#'+aipromptmng_info_pagerId,
			{
				id:'copy_aipromptmng_info',
				caption:'',
				buttonicon:'ui-icon-newwin',
				position:'last',
				title:'<%=lang.__("Copy")%>',
				onClickButton:function(e){
					var rowid = $('#'+aipromptmng_info_tabId).jqGrid('getGridParam', 'selrow');
					if(rowid){
						//コピー対象のグリッド列を選択済みの場合、コピーフォームを表示する。
						$('#'+aipromptmng_info_tabId).jqGrid(
								'editGridRow',
								'new',
								{recreateForm: true,
									addCaption:'<%=lang.__("コピー - AIプロンプト管理")%>',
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
										if($('#isAllCopy').length == 0){
											$('<span><input type="checkbox" id="isAllCopy"><%=lang.__("Copy all")%></span>').insertBefore('#Act_Buttons #sData');
										}
									},
									beforeSubmit:function(postdata, formid){
										//カスタム入力チェック
										if(postdata.password == ""){
											return [false,"<%=lang.__("Login Password: This field is required.")%>",""];
										}
										//一括コピー用
										showProcessing('FrmGrid_'+ aipromptmng_info_tabId);
										postdata.isAllCopy = $('#isAllCopy').prop('checked');
										postdata.allCopyId = $('#'+aipromptmng_info_tabId).jqGrid('getRowData', rowid).id;
										return [true,"",""];
									},
									afterSubmit: function(){	//フォームサブミット後、グリッドデータをサーバから再取得する設定。
										// 2017.08.09 SV triggerがあると2重リロードするので廃止
										//$('#'+aipromptmng_info_tabId).jqGrid('setGridParam',{datatype:'json'}).trigger('reloadGrid');
										$('#'+aipromptmng_info_tabId).jqGrid('setGridParam',{datatype:'json'});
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
						$('#'+aipromptmng_info_tabId).jqGrid('GridToForm', rowid, $('#FrmGrid_'+ aipromptmng_info_tabId).id);
						//idはコピーしない。
						$('#FrmGrid_aipromptmng_info #id').val('');

						//暗号化データはコピーしない。
						$('#FrmGrid_aipromptmng_info #password').val('');

						//暗号化データはコピーしない。
						$('#FrmGrid_aipromptmng_info #ecompass').val('');

					}else{
						showMessage($.jgrid.jqID(this.p.id), $.jgrid.nav.alerttext, $.jgrid.nav.alertcap);
					}
				}
			}
		);	//コピーボタンend
	</c:if>
	
	//表示順再附番
	$('#'+aipromptmng_info_tabId).jqGrid(
		'navButtonAdd',
		'#'+aipromptmng_info_pagerId,
		{
			id:'renum_aipromptmng_info',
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
								parentgrid_refkey: '',
								parentId: ''
							};
//							var csrf_token = '${cookie.JSESSIONID.value}';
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
												$('#'+aipromptmng_info_tabId).jqGrid('setGridParam',{datatype:'json'});
												$('#'+aipromptmng_info_tabId).trigger('reloadGrid');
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
	);

	//リサイズ可能　リサイズできるようにすると横スクロールバーがでるため、一時コメントアウト
//	$('#'+aipromptmng_info_tabId).jqGrid('gridResize');

	// 動的リサイズ。グリッド全体はmainFrameの画面幅の98%-開閉ハンドルで表示
	 $(window).bind('resize', function () {
	      $('#'+aipromptmng_info_tabId).setGridWidth(getGridWidth(thisGridLevel));
	  }).trigger('resize');

}
