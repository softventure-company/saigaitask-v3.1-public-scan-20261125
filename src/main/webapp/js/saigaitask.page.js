/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */

SaigaiTask.Page = {

	/**
	 * CSVダイアログ
	 * @type {jQuery.Dialog}
	 */
	csvDialog: null,

	/**
	 * PDFダイアログ
	 * @type {jQuery.Dialog}
	 */
	pdfDialog: null,

	/**
	 * マウスカーソル位置
	 */
	mouse: {
		x: null,
		y: null
	},

	initGetMousePosition: function() {
		document.addEventListener('mousemove', function(e){
			SaigaiTask.Page.mouse.x = e.clientX || e.pageX;
			SaigaiTask.Page.mouse.y = e.clientY || e.pageY;
		}, false);
	},

	/**
	 * マウスカーソルの現在位置を取得します.
	 */
	getMousePosition: function() {
		return SaigaiTask.Page.mouse;
	},

	/**
	 * ダイアログやウィンドウが１つでも開いているかどうかチェックします.
	 */
	anyDialogIsOpen: function() {
		// ダイアログが表示されているかチェック
		var anyDialogIsOpen=false;
		// check jQuery UI Dialog
		$(".ui-dialog-content").each(function() {
			if($(this).dialog("isOpen")==true)
				anyDialogIsOpen=true;
		});
		// check jqgrid Dialog
		$(".ui-jqdialog").each(function() {
			if($(this).css("display")=="block") {
				anyDialogIsOpen=true;
			}
		});
		// check Ext.window.Window
		Ext.WindowMgr.each(
			function(win) {
				if(win.isVisible()) {
					anyDialogIsOpen = true;
				}
			}
		);
		return anyDialogIsOpen;
	},
	
	/**
	 * レイヤ単位のデータ出力機能（eコミマップ機能利用）
	 */
	openLayerReportDialog: function(layerId) {
		var dialog = $('#layerreport-dialog');
		
		// CSVダイアログの生成
		if (dialog.length == 0) {
			dialog = $("<div id='layerreport-dialog'></div>");
			
			// jQueryUIタブの設定
			var csvTabDiv = $("<div id='csvTabs'>");
			csvTabDiv
			.css("width", "100%");
			var tabUl = $("<ul>");
			
			// タブの中身の指定とタブ名の定義
			var csvTab1 = $("<li><a href='#layerreport-tab'>"+lang.__("CSV output")+"</a></li>");
			var csvTab2 = $("<li><a href='#layerimport-tab''>"+lang.__("Input CSV")+"</a></li>");
			
			// CSV出力タブ側の中身の定義
			var csvReportTabContent = $("<div id='layerreport-tab'>");
			csvReportTabContent.append($("<span>"+lang.__("Download all data by CSV.")+"</span>"));
			// テーブルの設定
			var csvReportTabContentFormTable = $("<table>").append(
					 "<tbody>"
					+"<tr><th>"+lang.__("character to separate data")+"</th><td><select name='delimiter'><option value='comma'>"+lang.__("comma")+"</option><option value='tab'>"+lang.__("tab")+"</option></select></td></tr>"
					+"<tr><th>"+lang.__("quotation marks")+"</th><td><select name='quotation'><option value='double'>\"</option><option value='single'>'</option><option value='none'>"+lang.__("None")+"</option></select></td></tr>"
					+"<tr><th>"+lang.__("character code")+"</th><td><select name='chcode'><option value='utf'>UTF-8</option><option value='sjis'>Shift-JIS</option></select></td></tr>"
					+"<tr><th>"+lang.__("line feed code")+"</th><td><select name='linefeed'><option value='crlf'>CRLF</option><option value='cr'>CR</option><option value='lf'>LF</option></select></td></tr>"
					+"<tr><th>"+lang.__("coordinate system")+"</th><td>"+lang.__("lonlat(WGS84)")+"</td></tr>"
					+"<tr><th>"+lang.__("Annotation on the second line")+"</th><td><select name='coldescription'><option value='true'>"+lang.__("Output")+"</option><option value='false'>"+lang.__("No output")+"</option></select></td></tr>"
					+"</tbody>");
			csvReportTabContentFormTable
			.css("width", "100%")
			.css("margin-top", "6px")
			.css("border-spacing", "2px");
			$("tr", csvReportTabContentFormTable).css("background-color", "#EEE");
			$("th,td", csvReportTabContentFormTable)
			.css("padding", "2px")
			.css("border-bottom-width", "2px")
			.css("border-bottom-style", "solid")
			.css("border-bottom-color", "#fff");
			csvReportTabContent.append(csvReportTabContentFormTable);
			// フッターの定義
			var csvReportTabContentFooter = $("<div style='text-align:center;'>");
			// ボタンの設定
			var csvDownloadButton = $('<button id="csvDownloadBtn">'+lang.__("CSV output")+'</button>');
			csvDownloadButton.click(function(){
				var delimiter = $("[name=delimiter]", csvReportTabContent).val();
				var quotation = $("[name=quotation]", csvReportTabContent).val();
				var chcode = $("[name=chcode]", csvReportTabContent).val();
				var linefeed = $("[name=linefeed]", csvReportTabContent).val();
				var coldescription = $("[name=coldescription]", csvReportTabContent).val();
				var url = SaigaiTask.contextPath+"/page/map/ecommap/contents/report?menuid="+SaigaiTask.Page.menuInfo.id
						+"&doctype=csv&layerId="+layerId+"&quotation="+quotation+"&chcode="+chcode+"&delimiter="+delimiter
						+"&linefeed="+linefeed+"&coldescription="+coldescription+"&epsg=4326&cid="+SaigaiTask.Page.mapmasterInfo.communityid;
				// 時間パラメータの付与
				var time = SaigaiTask.PageURL.getTime();
				if(!!time) {
					var iso8601Time = time.toISOString();
					// eコミマップ対応で、タイムゾーン分プラスする（getTimezonOffset が 負数-540 となるので実際には除算で足す）
					if(SaigaiTask.PageURL.CONFIG_SHIFT_TIMEZONE_OFFSET) {
						iso8601Time = new Date(time - time.getTimezoneOffset()*60*1000).toISOString();
					}
					url += "&time="+iso8601Time;
				}
				window.open(url);
			});
			csvDownloadButton.css("margin-top", "10px");
			csvReportTabContentFooter.append(csvDownloadButton);
			csvReportTabContent.append(csvReportTabContentFooter);
			
			
			// CSV入力タブ側の中身の定義
			var csvImportTabContent = $("<div id='layerimport-tab'>");
			csvImportTabContent.append($("<span>"+lang.__("Register / update with CSV.")+"</span>"));
			// テーブルの設定
			var csvImportTabContentFormTable = $("<table>").append(
					 "<tbody>"
					+"<tr><th>"+lang.__("CSV file")+"</th><td><label for='upcsvfile' class='formFile-label'><input type='file' name='formFile' id='upcsvfile'>"+lang.__("Choose file")+"</label><span class='selected-file'>"+lang.__("no selected")+"</span></td></tr>"
					+"<tr><th>"+lang.__("character code")+"</th><td><select name='chcode'><option value='utf'>UTF-8</option><option value='sjis'>Shift-JIS</option></select></td></tr>"
					+"</tbody>");
			csvImportTabContentFormTable
			.css("width", "100%")
			.css("margin-top", "6px")
			.css("border-spacing", "2px");
			$("tr", csvImportTabContentFormTable).css("background-color", "#EEE");
			$("th,td", csvImportTabContentFormTable)
			.css("padding", "2px")
			.css("border-bottom-width", "2px")
			.css("border-bottom-style", "solid")
			.css("border-bottom-color", "#fff");
			// テーブルの中のファイルアップロードボタンのスタイル変更
			$("input[type='file']", csvImportTabContentFormTable)
			.css("display", "none");
			$("input[type='file']", csvImportTabContentFormTable).on('change', function(){
				var file = $(this).prop('files')[0];
				if (file === undefined){	// ファイルが選択されていない場合
					$(".selected-file", csvImportTabContentFormTable).text(lang.__("no selected"));
				}else {						// ファイルが選択されている場合
					$(".selected-file", csvImportTabContentFormTable).text(file.name);
				}
			});
			$(".formFile-label", csvImportTabContentFormTable)
			.css("color", "black")
			.css("background-color", "white")
			.css("font-size", "0.8em")
			.css("padding", "2.5px")
			.css("border", "1px solid")
			.css("border-color", "gray")
			.css("border-radius", "2px")
			.css("margin-right", "5px");
			$(".formFile-label",csvImportTabContentFormTable).hover(
				function(){
					$(this).css("opacity", "0.75");
				},
				function(){
					$(this).css("opacity", "1");
				}
			);
			csvImportTabContent.append(csvImportTabContentFormTable);
			// チェックボックスの設定
			var csvImportTabContentFormCheckbox = $("<div>").append(
				 "<input type='checkbox' id='ignore' name='ignore' value='ignore' checked>"
				+"<label for='ignore' class='ignore-label'>"+lang.__("Ignore the second line for annotation")+"</label>"
			);
			csvImportTabContentFormCheckbox
			.css("margin-top", "3px");
			$("input[type='checkbox']", csvImportTabContentFormCheckbox)
			.css("transform", "scale(1.2)")
			.css("margin", "5px 5px 0 0");
			$(".ignore-label", csvImportTabContentFormCheckbox)
			.css("font-size", "1.2em");
			csvImportTabContent.append(csvImportTabContentFormCheckbox);
			// フッターの定義
			var csvImportTabContentFooter = $("<div style='text-align:center;''>");
			
			// ボタンの設定
			var csvUploadButton = $("<button id='csvUploadBtn'>"+lang.__("Input CSV")+"</button>");
			csvUploadButton.click(function(){
				var url = SaigaiTask.contextPath + "/page/list/upcsv/" + SaigaiTask.Page.menuInfo.id;
				var token = $("meta[name='_csrf']").attr("content");
				url += "?_csrf="+token;
				// CSV出力リクエスト同様にサイトIDを送信（言語コード判定用）
				url += "&cid="+SaigaiTask.Page.mapmasterInfo.communityid;
				var dataType = 'json';
				var csvCallback = function(res) {
					if ((typeof res != "undefined") && (res.result == 'ok')) {
						var upcsvTimer = {
							timeId: null,
							checkProgress: function() {
								var me = this;
								$.ajax({
									url: url+"&checkProgress=1",
									type: "post",
									cache: false,
									dataType: dataType,
									success: function(res) {
										var info = res.info;
										$("#content").mask(info);
										// 処理が完了していれば、定期取得をやめる
										var complete = "complete" in res ? res.complete : true;
										if (complete) {
											clearInterval(me.timeId);
											dialog.dialog("close");
											dialog.unmask();
											$("#content").unmask();
											if ((typeof res != "undefined") && res.result == 'ok'){
												if (complete){
													reloadlist();
												}
											} else {	// res.result == 'error'の場合
												alert(info);
												reloadlist();
											}
										}
									}
								});
							},
							start: function() {
								var me = this;
								me.timeId = setInterval(function(){
									me.checkProgress();
								}, 1000);
							}
						};
						// 定期的に進捗状況を取得
						upcsvTimer.start();
					} else {
						var msg = lang.__("Failed to upload file.");
						dialog.dialog("close");
						dialog.unmask();
						$("#content").unmask();
						if (typeof res.info != "undefined") {
							msg += "</br>" + res.info;
						}
						Ext.Msg.show({
							title: lang.__("Error"),
							msg: msg,
							icon: Ext.MessageBox.ERROR
						});
					}
					return this;
				};
				var param = "";	// 追加パラメータ用の変数
				var chcode = $("[name=chcode]", csvImportTabContent).val();	// 文字コードを追加
				var ignore = $("#ignore").prop("checked");					// チェックボックス(「2行目は注釈のため無視する」)の状態を追加
				param += "&chcode="+chcode+"&ignoreTworow="+ignore;
				var result = window.confirm(lang.__("Are you sure to try sending file?"));
				if (result) {	// OKの場合
					$("#upcsvfile").upload(url+param, csvCallback, dataType);
					dialog.dialog("close");
					$("#content").mask(lang.__("Uploading CSV..."));
				} else {		// キャンセルの場合
					dialog.dialog("close");
				}
			});
			csvUploadButton.css("margin-top", "10px");
			csvImportTabContentFooter.append(csvUploadButton);
			csvImportTabContent.append(csvImportTabContentFooter);
			
			// 最後にappendする
			tabUl.append(csvTab1);
			tabUl.append(csvTab2);
			csvTabDiv.append(tabUl);
			csvTabDiv.append(csvReportTabContent);
			csvTabDiv.append(csvImportTabContent);
			dialog.append(csvTabDiv);
			
			// 閉じるボタンの定義
			var buttons = {};
			buttons[lang.__("Close")] = function() {
				$(this).dialog("close");
				return false;
			};
			
			// CSVダイアログの定義
			dialog.dialog({
				title: lang.__("CSV"),
				draggable: false,
				resizable: false,
				modal: true,
				height: 400,
				width: 480,
				open: function() {
					$('#csvTabs').tabs({
						selected: 0
					});
				},
				buttons: buttons
			});
		}
		// CSVダイアログの表示
		dialog.dialog("open");
	}
};

(function() {
	SaigaiTask.Page.initGetMousePosition();
})();
