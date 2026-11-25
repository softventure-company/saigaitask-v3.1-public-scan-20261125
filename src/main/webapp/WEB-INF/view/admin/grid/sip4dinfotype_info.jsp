<%/* Copyright (c) 2013 National Research Institute for Earth Science and
   * Disaster Prevention (NIED).
   * This code is licensed under the GPL version 3 license, available at the root
   * application directory.
   */
%>
<%@page pageEncoding="UTF-8"%>
<%@include file="../../common/jsp_lang.jsp" %>
<c:set var="sip4dVersion" value="${param.sip4dVersion}" />
<c:set var="sip4dVersionText" value="${sip4dVersion=='1.1'?' v1.1':''}" />
function sip4dinfotype_info(subgrid_id, row_id){
	var tabName = 'sip4dinfotype_info';
	var sip4dinfotype_info_gridId = 'main';
	if(subgrid_id != null){
		sip4dinfotype_info_gridId = subgrid_id;
	}
	var sip4dinfotype_info_tabId = tabName;
	if(row_id != null){
		sip4dinfotype_info_tabId += row_id;
	}else{
		row_id = '';
	}
	var parentgrid_refkey = getParentgridRefkey(subgrid_id, 'sip4dupload_info', 'sip4duploadinfoid');

	var sip4dinfotype_info_pagerId = sip4dinfotype_info_tabId+'Nav';
	$('#'+sip4dinfotype_info_gridId).append('<table id="'+sip4dinfotype_info_tabId+'" class="scroll"></table><div id="'+sip4dinfotype_info_pagerId+'" class="scroll"></div>');

	var thisGridLevel = getBreadcrumb(subgrid_id!=''?getParentTableName(subgrid_id):'', tabName);

	//グリッド
	$('#'+sip4dinfotype_info_tabId).jqGrid({
		caption: '<%=lang.__("SIP4D type info")%>${sip4dVersionText}',
		mtype: 'POST',

		url:convertTabNameToMethodMame(tabName)+'/jqgridindex/'+parentgrid_refkey+'/'+row_id+'',
		datatype: 'json',
		colNames: [
			'ID',
			'<%=lang.__("SIP4D/X-ICS sync set")%>',
			'<%=lang.__("Table master ID")%>',
			'<%=lang.__("meta data title")%>',
			'<%=lang.__("Entry title")%>',
			'<%=lang.__("info type")%>',
			'<%=lang.__("disaster prevention info category")%>',
			<c:if test="${sip4dVersion=='1.1'}">
			'<%=lang.__("geospatial data format")%>',
			</c:if>
			'<%=lang.__("author name")%>',
			'<%=lang.__("e-mail of author")%>',
			'<%=lang.__("Maintainer name")%>',
			'<%=lang.__("Maintainer's e-mail address")%>',
			'<%=lang.__("public flag")%>',
			'<%=lang.__("license ID")%>',
			'<%=lang.__("Search tags")%>',
			<c:if test="${sip4dVersion=='1.1'}">
			'<%=lang.__("Attentions when data using")%>',
			'<%=lang.__("License description<!--2-->")%>',
			</c:if>
			'<%=lang.__("credit title")%>',
			'<%=lang.__("data description")%>',
			'<%=lang.__("Search condition")%>',
			'<%=lang.__("adding feature attribute update time")%>',
			'<%=lang.__("Source")%>',
			'<%=lang.__("Valid / invalid")%>',
			'<%=lang.__("attr definition file")%>',
			'',
			'',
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
			{name:'sip4duploadinfoid',
				width:'150',
				align:'left',
				formatter: 'nullstrToEmptyStrFmatter',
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
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("SIP4D/X-ICS sync set")%>(*)'},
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
					readonly:false
						,dataUrl:convertTabNameToMethodMame(tabName)+'/createSelectTag/tablemasterinfoid/tablemaster_info/id/name',
						//フォームのプルダウン作成
						buildSelect: function (data) {
							var selectTag = $.parseJSON(data).selectTag;
							var rowid = $('#'+sip4dinfotype_info_tabId).jqGrid('getGridParam', 'selrow');
							var selectedId = null;
							if(rowid != null){
								//編集の場合
								var rowdata = $('#'+sip4dinfotype_info_tabId).jqGrid('getRowData', rowid);
								selectedId = rowdata.tablemasterinfoid;
							}else{
							}
							return createSelectTag(rowid, selectTag, selectedId, 'sip4dinfotype_info', 'tablemaster_info');
						}
				},
				editrules:{required:true, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("Table ID(*)")%>'},
				hidden:false},
			{name:'title',
				width:'150',
				align:'left',
				formatter: 'nullstrToEmptyStrFmatter',
				edittype:'text',
				editable:true,
				editoptions:{value:':',
					defaultValue:'',
					readonly:false
				},
				editrules:{required:true, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("meta data title")%>(*)'},
				hidden:false},
			{name:'entryname',
				width:'150',
				align:'left',
				formatter: 'nullstrToEmptyStrFmatter',
				edittype:'text',
				editable:true,
				editoptions:{value:':',
					defaultValue:'',
					readonly:false
				},
				editrules:{required:true, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("Entry title")%>(*)'},
				hidden:false},
			{name:'infotypecode',
				width:'150',
				align:'left',
				formatter: 'select',
				edittype:'select',
				editable:true,
				editoptions:{value:'01-001-01:01-001-01：<%=lang.__("Shelter")%>;01-002-01:01-002-01：<%=lang.__("supplies base")%>;01-003-01:01-003-01：<%=lang.__("floored hospital")%>;01-004-01:01-004-01：<%=lang.__("temporary storage for disaster waste")%>;01-005-01:01-005-01：<%=lang.__("road regulation point")%>;01-005-02:01-005-02：<%=lang.__("road regulation line")%>;01-006-01:01-006-01：<%=lang.__("water supply base")%>;01-007-01:01-007-01：<%=lang.__("Number of water outages")%>;01-008-03:01-008-03：<%=lang.__("flooded area")%>;01-009-01:01-009-01：<%=lang.__("river break point point")%>;01-009-03:01-009-03：<%=lang.__("river break point polygon")%>;01-010-01:01-010-01：<%=lang.__("Sediment disaster location point")%>;01-010-03:01-010-03：<%=lang.__("Sediment disaster location polygon")%>;01-011-01:01-011-01：<%=lang.__("Number of reagional damages")%>;01-012-01:01-012-01：<%=lang.__("Number of reagional disaster certificate issued by local gov.")%>;99-999-99:99-999-99：<%=lang.__("Other")%>',
					defaultValue:'',
					readonly:false
				},
				editrules:{required:true, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("info type")%>(*)'},
				hidden:false},
			{name:'category',
				width:'150',
				align:'left',
				formatter: 'select',
				edittype:'select',
				editable:true,
				editoptions:{value:'気象:<%=lang.__("weather")%>;地震:<%=lang.__("earthquake")%>;津波:<%=lang.__("tsunami")%>;土砂災害:<%=lang.__("Sediment disaster")%>;洪水:<%=lang.__("flood")%>;火山:<%=lang.__("volcano")%>;人的被害:<%=lang.__("Human suffering")%>;建物被害:<%=lang.__("building damage")%>;公共施設:<%=lang.__("public facility")%>;交通:<%=lang.__("Traffic")%>;ライフライン:<%=lang.__("Utility")%>;通信:<%=lang.__("Communication")%>;燃料・エネルギー:<%=lang.__("fuel / energy")%>;SNS情報:<%=lang.__("SNS info")%>;画像・動画:<%=lang.__("Images / videos")%>;避難:<%=lang.__("evacuation")%>;物資:<%=lang.__("supplies")%>;医療:<%=lang.__("Medical care")%>;廃棄物:<%=lang.__("waste")%>;派遣:<%=lang.__("dispatch")%>;本部設置:<%=lang.__("Establish HQ")%>;法律適用:<%=lang.__("law application")%>;その他:<%=lang.__("Other")%>',
					defaultValue:'1',
					readonly:false
				},
				editrules:{required:true, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("disaster prevention info category")%>(*)'},
				hidden:false},
			<c:if test="${sip4dVersion=='1.1'}">
			{name:'payloadtype',
				align:'left',
				width:'200',
				formatter: 'select',
				edittype:'select',
				editable:true,
				editoptions:{value:'VECTOR:VECTOR',
					defaultValue:'0',
					readonly:false
				},
				editrules:{required:false, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("geospatial data format")%>(*)'},
				hidden:false},
			</c:if>
			{name:'authorname',
				width:'150',
				align:'left',
				formatter: 'nullstrToEmptyStrFmatter',
				edittype:'text',
				editable:true,
				editoptions:{value:':',
					defaultValue:'',
					readonly:false
				},
				editrules:{required:true, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("author name")%>(*)'},
				hidden:false},
			{name:'authoremail',
				width:'150',
				align:'left',
				formatter: 'nullstrToEmptyStrFmatter',
				edittype:'text',
				editable:true,
				editoptions:{value:':',
					defaultValue:'',
					readonly:false
				},
				editrules:{required:false, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("e-mail of author")%>'},
				hidden:false},
			{name:'maintainername',
				width:'150',
				align:'left',
				formatter: 'nullstrToEmptyStrFmatter',
				edittype:'text',
				editable:true,
				editoptions:{value:':',
					defaultValue:'',
					readonly:false
				},
				editrules:{required:true, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("Maintainer name")%>(*)'},
				hidden:false},
			{name:'maintaineremail',
				width:'150',
				align:'left',
				formatter: 'nullstrToEmptyStrFmatter',
				edittype:'text',
				editable:true,
				editoptions:{value:':',
					defaultValue:'',
					readonly:false
				},
				editrules:{required:true, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("Maintainer's e-mail address")%>(*)'},
				hidden:false},
			{name:'openflg',
				width:'150',
				align:'left',
				formatter: 'select',
				edittype:'select',
				editable:true,
				editoptions:{value:'ＩＳＵＴ－ＳＩＴＥのみ公開可能:<%=lang.__("public only to ISUT-SITE")%>;災害対応機関のみ公開可能:<%=lang.__("public only to disaster response organization")%>;一般公開可能:<%=lang.__("Open to the public")%>',
					defaultValue:'一般公開可能',
					readonly:false
				},
				editrules:{required:true, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("public flag")%>(*)'},
				hidden:false},
			{name:'licenseid',
				width:'150',
				align:'left',
				formatter: 'select',
				edittype:'select',
				editable:true,
				editoptions:{value:'cc-zero:cc-zero;cc-by:cc-by;cc-by-sa:cc-by-sa;cc-nc:cc-nc;other-nc:other-nc;other-closed:other-closed',
					defaultValue:'cc-zero',
					readonly:false
				},
				editrules:{required:true, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("license ID")%>(*)'},
				hidden:false},
			{name:'tags',
				width:'150',
				align:'left',
				formatter: 'nullstrToEmptyStrFmatter',
				edittype:'text',
				editable:true,
				editoptions:{value:':',
					defaultValue:'',
					readonly:false
				},
				editrules:{required:true, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("Search tags")%>(*)'},
				hidden:false},
			<c:if test="${sip4dVersion=='1.1'}">
			{name:'remark',
				width:'150',
				align:'left',
				formatter: 'nullstrToEmptyStrFmatter',
				edittype:'textarea',
				editable:true,
				editoptions:{value:':',
					defaultValue:'',
					readonly:false
				},
				editrules:{required:false, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("Attentions when data using")%>'},
				hidden:false},
			{name:'licensenote',
				width:'150',
				align:'left',
				formatter: 'nullstrToEmptyStrFmatter',
				edittype:'textarea',
				editable:true,
				editoptions:{value:':',
					defaultValue:'',
					readonly:false
				},
				editrules:{required:false, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("License description<!--2-->")%>'},
				hidden:false},
			</c:if>
			{name:'credit',
				width:'150',
				align:'left',
				formatter: 'nullstrToEmptyStrFmatter',
				edittype:'text',
				editable:true,
				editoptions:{value:':',
					defaultValue:'',
					readonly:false
				},
				editrules:{required:false, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("credit title")%>'},
				hidden:false},
			{name:'note',
				width:'150',
				align:'left',
				formatter: 'nullstrToEmptyStrFmatter',
				edittype:'textarea',
				editable:true,
				editoptions:{value:':',
					defaultValue:'',
					readonly:false
				},
				editrules:{required:true, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("data description")%>(*)'},
				hidden:false},
			{name:'searchcondition',
				width:'150',
				align:'left',
				formatter: 'nullstrToEmptyStrFmatter',
				edittype:'text',
				editable:true,
				editoptions:{value:':',
					defaultValue:'',
					readonly:false
				},
				editrules:{required:false, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("Search condition")%>'},
				hidden:false},
			/*{name:'training',
				width:'130',
				align:'left',
				formatter: 'select',
				edittype:'select',
				editable:true,
				editoptions:{value:'<%=lang.__("false:production; true:drill")%>',
					defaultValue:'false',
					readonly:false
				},
				editrules:{required:true, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("production/drill(*)")%>'},
				hidden:false},*/
			{name:'addfeaturetimestamp',
					width:'150',
					align:'center',
					formatter:"checkbox",
					edittype:"checkbox",
					editable:true,
					editoptions:{value:'true:false',
						defaultValue:'',
						readonly:false
					},
					editrules:{required:false, number:false, integer:false, email:false, edithidden:false},
					sortable:true,
					sorttype:'text',
					search:true,
					searchrules:{required:true},
					formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("adding feature attribute update time")%>', disabled : false},
					hidden:false,
					classes:"radio_class"},
			{name:'sourcelayer',
				width:'130',
				align:'left',
				formatter: 'select',
				edittype:'select',
				editable:true,
				editoptions:{value:'0:<%=lang.__("Public view")%>;1:<%=lang.__("Original layer")%>',
					defaultValue:'0',
					readonly:false
				},
				editrules:{required:true, number:false, integer:false, email:false, edithidden:false},
				sortable:true,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("Source")%>(*)'},
				hidden:false},
			{name:'valid',
				width:'130',
				align:'left',
				formatter: 'select',
				edittype:'select',
				editable:true,
				editoptions:{value:'<%=lang.__("true: enable;false: disable")%>',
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
			{name:'columnsjson',
				width:'150',
				align:'left',
				formatter: 'nullstrToEmptyStrFmatter',
				edittype:'textarea',
				editable:true,
				editoptions:{value:'',
					defaultValue:'',
					readonly:false
					,style:'ime-mode:inactive'
				},
				editrules:{required:false, number:false, integer:false, email:false, edithidden:true},
				sortable:false,
				sorttype:'text',
				search:true,
				searchrules:{required:true},
				formoptions:{elmprefix:'', elmsuffix:'', label:'<%=lang.__("attr definition file")%>'},
				hidden:true},
			{name:'columnsjsonfile',
				width:'210',
				align:'left',
				edittype:'file',
				editable:true,
				editoptions:{
				},
				editrules:{required:false, number:false, integer:false, email:false, edithidden:true},
				sortable:false,
				search:false,
				hidden:true},
			{name:'generatecolumns',
				width:'210',
				align:'left',
				edittype:'button',
				formatter: function() {
					return '<%=lang.__("Automatic creation")%>';
				},
				editable:true,
				editoptions:{
					style: 'padding:0.1em 0.3em; margin-left:0.3em;',
					defaultValue:'<%=lang.__("Automatic creation")%>',
				},
				editrules:{required:false, number:false, integer:false, email:false, edithidden:true},
				sortable:false,
				search:false,
				hidden:true},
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
		pager: sip4dinfotype_info_pagerId,
		autowidth: true,
		autoencode: false,
		beforeProcessing:function(data){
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
			$('#'+sip4dinfotype_info_tabId).jqGrid('setColProp', 'tablemasterinfoid', {editoptions:{value:str}});
		},
		loadComplete : function (data) {
			//ページボタンセンター配置対策
			$("#sip4dinfotype_infoNav_left").css("width","");
			//console.log(data); //Ajaxで取得したデータがdataに入ってくる。
			//1行おきに背景色をかえる
			var rowIDs = $('#'+sip4dinfotype_info_tabId).getDataIDs();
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
	$('#'+sip4dinfotype_info_tabId).jqGrid('navGrid',
			'#'+sip4dinfotype_info_pagerId,
			//ナビゲーションオプション設定
			{edit:true,add:true,del:true,refresh:true,
				beforeRefresh: function(){	//リフレッシュボタン押下時
					//リフレッシュ処理直前にdatatypeを再設定することで再度Ajaxでデータ取得する。
					$('#'+sip4dinfotype_info_tabId).jqGrid('setGridParam',{datatype:'json'});
					//リフレッシュで検索関連のパラメータが消されないため、絞りこまれた状態で再表示となってしまう。
					//そこで検索関連のパラメータを削除する。_searchは消せないようだ。
					$('#'+sip4dinfotype_info_tabId).jqGrid('setGridParam',{postData:{searchField:'',searchString:'',searchOper:''}}).trigger('reloadGrid');
					return [true,''];
				}
			},
			//編集フォームオプション設定
			{recreateForm: true,
				editCaption:'<%=lang.__("Edit - SIP4D info type")%>${sip4dVersionText}',
				width:'auto',
				bSubmit:'<%=lang.__("Save")%>',
				bCancel:'<%=lang.__("Cancel")%>',
				modal:true,
				closeOnEscape:true,
				zIndex: 100,
				beforeShowForm:function(formid){
				//編集前データをシリアライズ化してpostDataに一時保存
					var rowid = $('#'+sip4dinfotype_info_tabId).jqGrid('getGridParam', 'selrow');
					var s = "";
					var rowdata = $('#'+sip4dinfotype_info_tabId).jqGrid('getRowData', rowid);
					s += '&sip4duploadinfoid='+rowdata.sip4duploadinfoid;
					var rowdata = $('#'+sip4dinfotype_info_tabId).jqGrid('getRowData', rowid);
					s += '&tablemasterinfoid='+rowdata.tablemasterinfoid;
					$('#'+sip4dinfotype_info_tabId).jqGrid('setGridParam',{postData:{'serializedPreEditData': formid.serialize()+s}});
					//idをラベル表示にする。
					$('#tr_id .CaptionTD', formid).after('<td id="dispid">'+rowid+'</td>');
					$('#tr_id .DataTD', formid).hide();

					// sip4duploadinfoidをラベル表示にする。
					$('#tr_sip4duploadinfoid .CaptionTD', formid).after('<td id="sip4duploadinfoid">'+row_id+'</td>');
					$('#tr_sip4duploadinfoid .DataTD', formid).hide();

					readTemplateFile();

					//フォームモードに編集モードを設定
					$(formid).after('<span id="myEditMode" style="display:none">edit</span>');
				},
				beforeInitData:function(formid){
				},
				afterShowForm:function(formid){
				},
				onclickSubmit:function(opt, data){
					//シリアライズ化しpostDataに一時保存した編集前データは何故か送信されないためこのイベントトリガーで送信する。
					return {'serializedPreEditData':$('#'+sip4dinfotype_info_tabId).jqGrid('getGridParam','postData').serializedPreEditData};
				},
				<c:if test="${sip4dVersion=='1.1'}">
				beforeSubmit:function(postdata, formid){
					// license_id が other-nc, other-closed のとき、license_note は必須
					if($('#licenseid').val() === 'other-nc' || $('#licenseid').val() === 'other-closed'){
						if ($('#licensenote').val() == "") {
							return [false,"<%=lang.__("License description: this item is required.")%>",""];
						}
					}

					return [true,"",""];
				},
				</c:if>
				afterSubmit:function(){
					// 2017.08.09 SV 同期処理を有効化
					$.extend($.jgrid.ajaxOptions, { async: false });

					//サブミット後、グリッド再取得
					var pagenum = $('#'+sip4dinfotype_info_tabId).jqGrid('getGridParam', 'page');
					$('#'+sip4dinfotype_info_tabId).jqGrid('setGridParam',{datatype:'json',page:pagenum,postData:{editing:true}});
					return [true,''];
				},
				afterComplete:function(response, postdata, formid){
					//サブミット後、直前の編集データをシリアライズ化してpostDataに一時保存
					$('#'+sip4dinfotype_info_tabId).jqGrid('setGridParam',{postData:{'serializedPreEditData': formid.serialize()}});
					//サブミット後、更新処理でエラーがあった場合、アラートを表示する。
					if(response.responseText){
						var res = $.parseJSON(response.responseText);
						if(res){
							if(res.message){
								showMessage($.jgrid.jqID(this.p.id), res.message, $.jgrid.nav.alertcap);
							}
						}
					}
					var pagenum = $('#'+sip4dinfotype_info_tabId).jqGrid('getGridParam', 'page');
					$('#'+sip4dinfotype_info_tabId).trigger("reloadGrid",[{page:pagenum}]);

					// 2017.08.09 SV 同期処理を解除
					$.extend($.jgrid.ajaxOptions, { async: true });

					return [true,''];
				},
				afterclickPgButtons:function(whichbutton, formid, rowid){
					//編集前データをシリアライズ化してpostDataに一時保存。
					$('#'+sip4dinfotype_info_tabId).jqGrid('setGridParam',{postData:{'serializedPreEditData': formid.serialize()}});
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
				addCaption:' ' + '<%=lang.__("Add - SIP4D info type")%>${sip4dVersionText}',
				bSubmit:'<%=lang.__("Save")%>',
				bCancel:'<%=lang.__("Cancel")%>',
				modal:true,
				closeOnEscape:true,
				zIndex: 100,
				beforeShowForm:function(formid){
					//フォームモードに登録モードを設定
					$(formid).after('<span id="myEditMode" style="display:none">add</span>');
					//行選択をはずす。
					$('#'+sip4dinfotype_info_tabId).jqGrid('resetSelection');
					//idは非表示。
					$('#tr_id', formid).hide();

					// sip4duploadinfoidをラベル表示にする。
					$('#tr_sip4duploadinfoid .CaptionTD', formid).after('<td id="sip4duploadinfoid">'+row_id+'</td>');
					$('#tr_sip4duploadinfoid .DataTD', formid).hide();

					// デフォルト値設定
					var userData = $('#'+sip4dinfotype_info_tabId).jqGrid('getGridParam','userData');
					$('#tr_authorname .DataTD input').val(userData.authorname);
					$('#tr_authoremail .DataTD input').val(userData.authoremail);

					readTemplateFile();
				},
				beforeInitData:function(formid){
				},
				afterShowForm:function(formid){
				},
				<c:if test="${sip4dVersion=='1.1'}">
				beforeSubmit:function(postdata, formid){
					// license_id が other-nc, other-closed のとき、license_note は必須
					if($('#licenseid').val() === 'other-nc' || $('#licenseid').val() === 'other-closed'){
						if ($('#licensenote').val() == "") {
							return [false,"<%=lang.__("License description: this item is required.")%>",""];
						}
					}
					return [true,"",""];
				},
				</c:if>
				afterSubmit:function(){
					//サブミット後、グリッド再取得
					$('#'+sip4dinfotype_info_tabId).jqGrid('setGridParam',{datatype:'json'});
					return [true,''];
				},
				//pagenum を設定しないと、追加実施後、ページャーに不具合発生する
				afterComplete:function(response, postdata, formid){
					//サブミット後、更新処理でエラーがあった場合、アラートを表示する。
					if(response.responseText){
						var res = $.parseJSON(response.responseText);
						if(res){
							if(res.message){
								showMessage($.jgrid.jqID(this.p.id), res.message, $.jgrid.nav.alertcap);
							}
						}
					}
					var pagenum = $('#'+sip4dinfotype_info_tabId).jqGrid('getGridParam', 'page');
					$('#'+sip4dinfotype_info_tabId).trigger("reloadGrid",[{page:pagenum}]);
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
				caption:'<%=lang.__("Delete - JSON update layer")%>${sip4dVersionText}',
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
			'#'+sip4dinfotype_info_pagerId,
			{
				id:'copy_sip4dinfotype_info',
				caption:'',
				buttonicon:'ui-icon-newwin',
				position:'last',
				title:'<%=lang.__("Copy")%>',
				onClickButton:function(e){
					var rowid = $('#'+sip4dinfotype_info_tabId).jqGrid('getGridParam', 'selrow');
					if(rowid){
						//コピー対象のグリッド列を選択済みの場合、コピーフォームを表示する。
						$('#'+sip4dinfotype_info_tabId).jqGrid(
								'editGridRow',
								'new',
								{recreateForm: true,
									addCaption:'<%=lang.__("Record copy - SIP4D info type")%>${sip4dVersionText}',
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

										// sip4duploadinfoidをラベル表示にする。
										$('#tr_sip4duploadinfoid .CaptionTD', formid).after('<td id="sip4duploadinfoid">'+row_id+'</td>');
										$('#tr_sip4duploadinfoid .DataTD', formid).hide();

										readTemplateFile();
									},
									beforeSubmit:function(postdata, formid){
										return [true,"",""];
									},
									afterSubmit: function(){	//フォームサブミット後、グリッドデータをサーバから再取得する設定。
										// 2017.08.09 SV triggerがあると2重リロードするので廃止
										//$('#'+sip4dinfotype_info_tabId).jqGrid('setGridParam',{datatype:'json'}).trigger('reloadGrid');
										$('#'+sip4dinfotype_info_tabId).jqGrid('setGridParam',{datatype:'json'});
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
						$('#'+sip4dinfotype_info_tabId).jqGrid('GridToForm', rowid, $('#FrmGrid_'+ sip4dinfotype_info_tabId).id);
						//idはコピーしない。
						$('#FrmGrid_sip4dinfotype_info #id').val('');
					}else{
						showMessage($.jgrid.jqID(this.p.id), $.jgrid.nav.alerttext, $.jgrid.nav.alertcap);
					}
				}
			}
	);	//グリッドナビゲーションend

	//リサイズ可能　リサイズできるようにすると横スクロールバーがでるため、一時コメントアウト
//	$('#'+sip4dinfotype_info_tabId).jqGrid('gridResize');

	// 動的リサイズ。グリッド全体はmainFrameの画面幅の98%-開閉ハンドルで表示
	 $(window).bind('resize', function () {
	      $('#'+sip4dinfotype_info_tabId).setGridWidth(getGridWidth(thisGridLevel));
	  }).trigger('resize');

	var readTemplateFile = function() {

		// 属性定義ファイルの読込み
		$('#columnsjsonfile').change(function(evt) {
			var reader = new FileReader();
			reader.readAsText(this.files[0]);
			reader.onload = function() {
				$('#columnsjson').val(reader.result);
			};
		});

		// 属性定義ファイルの自動生成
		$('#generatecolumns').on('click', function(evt) {
			if (!confirm('<%=lang.__("Attribute definition file is automatically created")%>'))
				return;
			var tablemasterinfoid = $('#tablemasterinfoid').val();
			var infotypecode = $('#infotypecode').val();
			var addUpdateColumns = $('#addfeaturetimestamp:checked').val() === 'true' ? 'true' : 'false';
			$.ajax({
				dataType: "json",
				type: "GET",
				cache: false,
				url: SaigaiTask.contextPath + '/admin/sip4dinfotypeInfo/generateColumns/' + tablemasterinfoid + '/' + infotypecode + '/' + addUpdateColumns,
				async: false,
				success: function(data) {
					if (data.success)
						$('#columnsjson').val(data.columnsJson);
					else
						alert("error: " + data.msg);
				},
				error: function(XMLHttpRequest, textStatus, errorThrown) {
					alert("error: " + errorThrown);
				}
			});
		});

		// ダウンロードボタン
		$('<input type="button" value="<%=lang.__("Download")%>" style="padding:0.1em 0.3em;margin-left:0.5em;" id="downloadcolumns" name="downloadcolumns" role="button" class="FormElement">').appendTo($('#generatecolumns').parent());

		// 属性定義ファイルのダウンロード
		$('#downloadcolumns').on('click', function(evt) {
			var url = URL.createObjectURL(new Blob([$('#columnsjson').val()], {
				type: "application/octet-stream"
			}));
			$('#a-downloadcolumns').attr('href', url);
			$('#a-downloadcolumns')[0].click();
		});
	};

	$('<a id="a-downloadcolumns" download="columns.json" style="display:none;"></a>').appendTo($('body'));
}
