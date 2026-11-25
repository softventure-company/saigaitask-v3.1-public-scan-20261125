/**
 * @require SaigaiTask/Map/view.js
 * @returns {SaigaiTask.Map.view.CotnentsFormPanel}
 */
SaigaiTask.Map.view.ContentsFormPanel = function() {
	this.initialize.apply(this, arguments);
};

SaigaiTask.Map.view.ContentsFormPanel.prototype = {

	/**
	 * 地図
	 * @type {SaigaiTask.Map}
	 */
	stmap: null,

	/**
	 * サブミット時に付加するパラメータ
	 * @type {Object}
	 */
	params: null,

	/**
	 * 属性情報JSON
	 * @type {Object}
	 */
	json: null,

	/**
	 * レイヤ情報
	 */
	layerInfo: null,

	/**
	 * 描画フィーチャ
	 */
	feature: null,

	/**
	 * 属性フォームパネル
	 * @type {Ext.Form.Panel}
	 */
	formPanel: null,

	/** 更新フラグ(登録時はfalse) */
	update: false,

	/**
	 * 登録情報ファイルフォームパネル
	 * @type {SaigaiTask.Map.view.ContentsFileFormPanel}
	 */
	contentsFileFormPanel: null,

	/**
	 * 登録情報登録ウィンドウを表示します.
	 * @param layerId レイヤID
	 * @param feature 描画フィーチャ(ジオメトリ)
	 * @param fid 描画フィーチャ
	 * @param content 登録情報
	 */
	initialize: function(stmap, layerId, feature, fid, content) {

		var me = this;
		me.stmap = stmap;
		me.feature = feature;
		//me.content = content; // 編集前データ

		// 属性情報を取得します.
		var json = me.json = stmap.api.getAttrInfos(layerId);
		var attrInfos = json.attrInfos;

		// 登録情報から属性値リストを作成
		var attrValues = {};
		//me.initAttrValues = attrValues; // 編集前データ
		me.initAttrValues = {}; // 編集前データ attrValuesと同一オブジェクトだとregisterが保存されてしまう
		if(content!=null) {
			var attrs = content.attrs;
			for(var idx in attrs) {
				var attr = attrs[idx];
				attrValues[attr.attrId] = attr.attrValue;
				me.initAttrValues[attr.attrId] = attr.attrValue;
			}
		}

		// フォームのアイテム
		var items = [];

		// サブミット時に付けるパラメータ
		var params = me.params = {};

		// レイヤ情報
		var layerInfo = me.layerInfo = stmap.getLayerInfo(layerId);
		params.layer = layerInfo.layerId;

		// 地図情報
		var mid = layerInfo.ecommap.mapInfo.mapId;
		params.mid = mid;

		var update = false; // true: 更新, false: 登録
		// 更新時の場合はフィーチャIDを指定
		if(typeof fid!="undefined" && fid!=null) {
			params.fid = fid;
			update = true;
		}
		me.update = update;

		if (json.registernamecolumn != null && !update) {
			var register = $("#register span").html();
			attrValues[json.registernamecolumn] = register;
		}

		// 新規登録時の公開フラグは公開ビューのデフォルト値とする
		if(update==false && ("_pub" in attrValues) == false) {
			// デフォルト値が公開の場合
			if("pubDefault" in json && json.pubDefault==true) {
				for(var key in attrInfos) {
					var attrInfo = attrInfos[key];
					var attrId = attrInfo.attrId;
					if(attrId=="_pub") {
						attrValues["_pub"] = attrInfo.dataExp; // 初期値を 公開 とする
						break;
					}
				}
			}
		}

		// 親ID属性
		var parentfid = attrValues["st_parentfid"];
		
		if(SaigaiTask.PageURL.params.drawGeometry != true){
			// 属性フォームを生成
			if(attrInfos) {

				// 親IDを設定時は編集不可
				if( !(parentfid==null || parentfid=="") ) {
					
					var html = "";

					// 親IDが設定されているため編集できません
					html += '<font color="red"><span class="parentfidwarnmsg">'+lang.__("Cannot edit because parent ID is set.")+'</span></font>';

                    // 親解除ボタンを追加
					html += '&nbsp;<button class="clearparentbtn" onclick="';
					html += 'SaigaiTask.Page.Parentfid.clearParentfid(\''+layerId+'\', '+fid+');';
					html += 'map.components.contentsFormWindow.window.close();';
					html += 'return false;';
					html += '">'+lang.__("Unlink parent")+'</button>';

					items.push({
						xtype: 'label',
						html: html
					});
				}

				var attrItems = [];
				var attrIds = params.attrIds = [];
				var attrInfoMap = {};
				for(var key in attrInfos) {
					var attrInfo = attrInfos[key];
					var attrId = attrInfo.attrId;
					attrInfoMap[attrId] = attrInfo;

					// assert
					if(!attrId) continue;

					var layerAttrInfo = layerInfo.getAttrInfo(attrId);

					var visible = layerInfo.isVisibleAttr(attrId);
					var editable = layerInfo.isEditableAttr(attrId);
					// 親IDが未設定なら基本編集可能（親ID属性は詳細画面では編集可とする）
					var editableByParentfid = parentfid==null || parentfid=="" || attrId=="st_parentfid";

					var highlight = layerAttrInfo!=null ? layerAttrInfo.highlight : false;
					if(update==false) {
//						// 登録処理の場合は必須項目は閲覧・編集権限に関係なく入力させる
//						if(attrInfo.nullable==false) {
//						visible = editable = true;
//						}
						// 登録処理の場合はすべて入力可。
						editable = true;
						if (json.controlnumbercolumn != null && json.controlnumbercolumn == attrId) {
							attrValues[json.controlnumbercolumn] = attrInfo.name + lang.__('auto registered.');
							editable = false;
						}
						// 登録処理の場合でも強調表示する(V2.10以降)
						// 登録処理の場合は強調表示しない(V2.9以前)
						//highlight = false;
						
						//親IDは_orgidからUUIDになったため保留
						// 登録処理の場合、ID表示は不要
						//if(attrId=="_orgid") continue;

						// 登録処理の場合、UUID表示は不要
						if(attrId=="_uuid") continue;

						// 登録処理の場合、親ID表示は不要
						if(attrId=="st_parentfid") continue;
					}
					else { // 編集時
						// 親IDが設定時は編集不可
						if(editableByParentfid==false) editable = false;
					}
					// TODO: 閲覧不可の場合は折り畳みの状態で出す？

					if(visible) {
						// 属性値を取得
						if(typeof attrValues!="undefined" && attrValues!=null) {
							var attrValue = attrValues[attrId];
							if(typeof attrValue!="undefined") {
								attrInfo.value = attrValue;
							}
						}

						// 属性名に別名があれば設定する
						if(layerAttrInfo!=null && !!layerAttrInfo.name) attrInfo.name = layerAttrInfo.name;
						// 住所ボタンフラグがあれば設定する
						if(layerAttrInfo!=null && !!layerAttrInfo.addAddressButton) attrInfo.addAddressButton = true;
						// UTM自動入力
						if(layerAttrInfo != null && layerAttrInfo.utmcolumn) {
							attrInfo.utm = true;
							attrInfo.mgrsdigit = layerAttrInfo.mgrsdigit;
						}

						// 属性アイテムを追加
						var item = me.createFormItem(attrInfo, editable, highlight);
						attrItems.push(item);

						// 登録・更新対象の属性IDを保存（編集可のみ）
						if(editable) {
							attrIds.push(attrId);
						}

						// 公開フラグは本部権限がない場合、新規作成時はｅコミマップで設定してあるデフォルト値で変更できないようにする
						if(attrId=="_pub" && !SaigaiTask.Page.headoffice) item.readOnly=true;
					}
				}

				// 属性グループを追加しておく
				// MapAction.java の「// 属性グループを追加（DBには保存しない）」によって、
				// 地図レイヤ属性情報で設定したグループが layerInfo に入っている
				for (var key in layerInfo.attrInfos){
					// 表示属性（status:1）かつ属性グループ（dataTypeId:group）の場合のみ追加
					if (layerInfo.attrInfos[key].status==1 && layerInfo.attrInfos[key].dataTypeId=='group') {
						var attrgrpItem = {
							fieldLabel: layerInfo.attrInfos[key].name,
							name: layerInfo.attrInfos[key].attrId,
							value: "",
							allowBlank: layerInfo.attrInfos[key].nullable,
							xtype: 'group',
							closed: layerInfo.attrInfos[key].closed,
							tips: layerInfo.attrInfos[key].tips
						}
						attrItems.push(attrgrpItem);
					}
				}

				// disporder順でソート
				attrItems.sort(function(attrItem1, attrItem2) {
					var attrId1 = attrItem1.name;
					var attrId2 = attrItem2.name;
					return layerInfo.evalAttrSort(attrId1, attrId2);
				});
//				// 登録処理の場合は必須を上に持ってくる
//				if(update==false) {
//				attrItems.sort(function(attrItem1, attrItem2) {
//				var attrId1 = attrItem1.name;
//				var attrId2 = attrItem2.name;
//				var attrInfo1 = attrInfoMap[attrId1];
//				var attrInfo2 = attrInfoMap[attrId2];
//				if(attrInfo1.nullable==attrInfo2.nullable) return 0;
//				else if(attrInfo1.nullable==false) return -1;
//				else return 1;
//				});
//				}

				// 属性グループ対応
				var existingAttrgrpFlg = false;		// 属性グループが存在するかのフラグ
				var nogroupingAttrItems = [];		// グルーピングしない属性
				var groupingAttrItems = [];			// グルーピングする属性
				var groupingAttrItemsArr = [];		// グルーピングする属性の配列（2次元配列）
				var _nogroupingLastAttrItems = [];	// グルーピングせず最後に表示する属性（「公開」「災害時」属性）
				var attrgrpItems = [];				// 属性グループのフィールドセット(グルーピングする属性を束ねたもの)
				var attrgrpCnt = 0;					// 属性グループの数

				for (var idx in attrItems){

					// グルーピングする属性／しない属性で分ける
					if (attrItems[idx].name=="_pub" || attrItems[idx].name=="trackdataid") {
						_nogroupingLastAttrItems.push(attrItems[idx]);
					}
					else if (existingAttrgrpFlg) {
						groupingAttrItems.push(attrItems[idx]);
						groupingAttrItemsArr[attrgrpCnt-1].push(attrItems[idx]);
					}
					else
						nogroupingAttrItems.push(attrItems[idx]);

					// 属性グループが存在していたら、フラグを立てる
					if (attrItems[idx].xtype=="group") {
						existingAttrgrpFlg = true;

						// 属性グループは、属性リストから除去しておく
						if (attrgrpCnt == 0)
							nogroupingAttrItems.splice(idx,1);
						else {
							var indexOfAttrgrp = groupingAttrItemsArr[attrgrpCnt-1].indexOf(attrItems[idx]);
							groupingAttrItemsArr[attrgrpCnt-1].splice(indexOfAttrgrp,1);
						}
						// 属性グループの数をインクリメント
						attrgrpCnt++;
						// グルーピングする属性の配列に空の配列を追加
						groupingAttrItemsArr.push([]);

						// 属性グループのフィールドセットを追加
						attrgrpItems.push({
							xtype: 'fieldset',
							title: '<div>'+attrItems[idx].fieldLabel+'<br><span style="color:dimgray; font-size: 10px">'+attrItems[idx].tips+'</span></div>',
							layout: 'anchor',
							defaults: {
								anchor: '100%'
							},
							collapsible: true,
							collapsed: attrItems[idx].closed,
							items: groupingAttrItemsArr[attrgrpCnt-1]
						});
					}
				}

				// グルーピングしない属性と属性グループのフィールドセット(グルーピングする属性を束ねたもの)を結合する
				var joingroupingAttrItems = [];
				for (var idx in nogroupingAttrItems)
					joingroupingAttrItems.push(nogroupingAttrItems[idx]);
				for (var idx in attrgrpItems)
					joingroupingAttrItems.push(attrgrpItems[idx]);
				for (var idx in _nogroupingLastAttrItems)
					joingroupingAttrItems.push(_nogroupingLastAttrItems[idx]);

				if(0<joingroupingAttrItems.length) {
					// 属性入力フィールドセットを追加
					items.push({
						xtype: 'fieldset',
						title: lang.__('Attribute'),
						layout: 'anchor',
						defaults: {
							anchor: '100%'
						},
						collapsible: true,
						items: joingroupingAttrItems
					});
				}
			}

			// 添付ファイルフォームを生成
			var contentsFileFormPanel = me.contentsFileFormPanel = new SaigaiTask.Map.view.ContentsFileFormPanel(stmap, content, {
				mid: mid,
				layerId: layerId,
				fid: fid,
				editable: true
			});

			// 添付ファイルフォームを追加
			items.push({
				xtype: 'fieldset',
				title: lang.__('Attachment<!--2-->'),
				layout: 'anchor',
				defaults: {
					anchor: '100%'
				},
				collapsible: true,
				items: contentsFileFormPanel.getFieldSetItems()
			});
		}

		// フォームを定義
		Ext.define('Fal.form.Panel', {
			extend: 'Ext.form.Panel',
			/** 必須のフィールドに赤色のアスタリスクを付けるフラグ */
			markupRequired: false,
			initComponent: function() {
				// 必須のフィールドに赤色のアスタリスクを付ける
				this.on('beforeadd', function(me, field){
					var fields = [];
					if(field.xtype=='fieldset'){
						fields = field.items.items;
					}
					else {
						fields.push(field);
					}

					for(var key in fields) {
						var f = fields[key];
						if (!f.allowBlank&&me.markupRequired) {
							f.labelSeparator += '<span style="color: rgb(255, 0, 0); padding-left: 2px;">*</span>';
						}
					}
				});
				this.callParent(arguments);
			}
		});

		// フォームを生成
		var formPanel = this.formPanel = Ext.create('Fal.form.Panel', {
			autoScroll: true,
			title: attrInfos.layerName,
			border: false,
			fieldDefaults: {
				labelWidth: 100,
				anchor: '100%'
			},
			url: update ? stmap.api.url.contentsUpdateURL : stmap.api.url.contentsCreateURL, //stmap.saigaitaskServer+'/contents/create/',
			markupRequired: true,
			defaultType: 'textfield',
			bodyPadding: 5,
			items: items
		});
	},

	toDoubleDigits: function(num) {
		num += "";
		if (num.length === 1) {
			num = "0" + num;
		}
		return num;
	},

	/**
	 * 属性情報から入力フォームを生成します.
	 * @param attrInfo 属性情報
	 * @param editable 編集フラグ
	 * @param highlight 強調表示フラグ
	 * @returns {Object} 入力フォームアイテム情報
	 */
	createFormItem: function(attrInfo, editable, highlight) {
		var me = this;

		// 属性の基本情報の設定
		var value = null;
		if(typeof attrInfo.value!="undefined") {
			value = attrInfo.value;
		}
		var item = {
			fieldLabel: attrInfo.name,
			name: attrInfo.attrId,
			value: value,
			allowBlank: attrInfo.nullable
		};
		// ハイライト
		if(typeof highlight=="undefined") {
			highlight = false;
		}
		if(highlight) {
			jQuery.extend(item, {
				border: 1,
				style: {
					borderColor: 'orangered',
					borderStyle: 'solid'
				}
			});
		}
		// 編集不可は表示のみ
		if(editable==false) {
			item.xtype = 'displayfield';
			return item;
		}
		// 属性の型の設定
		switch(attrInfo.dataTypeId) {
		// 文字
		case 'text':
			var fieldClass = attrInfo.length<=20 ? "Ext.form.field.Text" : "Ext.form.field.TextArea";

			// フィールドコンテナを定義
			item.xtype = 'fieldcontainer';
			item.combineErrors = true;
			item.msgTarget = 'side';
			item.layout = {
				type: "hbox",
				align: "stretch"
			};
			item.defaults = {
				hideLabel: true
			};
			item.items = [];

			// フィールドを追加
			var textField = Ext.create(fieldClass, {
				name: item.name,
				value: item.value,
				allowBlank: item.allowBlank,
				flex: 1
			});
			item.items.push(textField);

			// 住所ボタンを追加
			if(attrInfo.addAddressButton) {
				var addressButton = Ext.create("Ext.button.Button", {
					xtype: "button",
					width: 40,
					text: lang.__("Address"),
					handler: (function(textField) {
						return function() {
							me.formPanel.fireEvent("clickaddressbtn", {
								addressBtn: this,
								textField: textField
							});
						};
					})(textField)
				});
				item.items.push(addressButton);
			}

			// UTM確認ボタンを追加
			if(attrInfo.utm) {
				var utmButton = Ext.create("Ext.button.Button", {
					xtype: "button",
					width: 40,
					text: lang.__("check"),
					handler: (function(textField) {
						return function() {
							me.formPanel.fireEvent("clickutmbtn", {
								utmBtn: this,
								textField: textField,
								nDigits: attrInfo.mgrsdigit
							});
						};
					})(textField)
				});
				item.items.push(utmButton);
			}
			break;
		// 数値（整数）
		case 'integer':
			item.xtype = 'numberfield';
			item.allowDecimals = false;
			break;
		// 数値
		case 'float':
			item.xtype = 'numberfield';
			break;
		// 日付のみ
		case 'date':
			item.xtype = 'datefield';
			item.format = 'Y/m/d';
			//item.emptyText = 'yyyy/mm/dd';
			item.selectOnFocus = true;
			//item.editable = false;
			break;
		// 時間のみ
		case 'time':
			item.xtype = 'timefield';
			// eコミマップの「日付と時刻」（DATATYPE_DATETIME）のフォーマット(V2.9以前)
			//item.format = item.submitFormat = 'H:i:s';
			// eコミマップの「日付と時刻」（DATATYPE_DATETIME）のフォーマット(V2.10以降)
			item.format = item.submitFormat = 'H:i';
			item.selectOnFocus = true;
			//item.editable = false;
			item.increment = 10;
			break;
		// 日時
		case 'datetime':
			item.xtype = 'fieldcontainer';
			item.combineErrors = true;
			item.msgTarget = 'side';
			item.layout = 'fit';
			item.defaults = {
				flex: 1,
				hideLabel: true
			};
			item.items = [];
			var dateValue = null;
			var timeValue = null;
			var hourValue = null;
			var minuteValue = null;
			if(attrInfo.value!=null) {
				var datetime = attrInfo.value.split(" ");
				var cdate = new Date(attrInfo.value);
				for(var idx in datetime) {
					var val = datetime[idx];
					// 日付チェック
					if(val.match(/^\d{4}\/\d{1,2}\/\d{1,2}$/)) {
						dateValue = Ext.Date.format(cdate, "Y/m/d");
					}
					// 時刻チェック
					if(val.split(":").length==3) val = val.split(":")[0]+":"+val.split(":")[1];
					if(val.match(/^\d{1,2}:\d{1,2}$/)) {
						val = Ext.Date.format(cdate, "H:i");
						timeValue = val;
						hourValue = val.substring(0, 2);
						minuteValue = val.substring(3, 5);
					}
				}
			}
			// validator
			var validator = {
				dateField: null,
				hourField: null,
				minuteField: null,
				validate: function() {
					// すべて未入力ならOK
					if(!this.dateField.getValue() && !this.hourField.getValue() && !this.minuteField.getValue()) {
						return true;
					}
					// すべて入力済ならOK
					if(!!this.dateField.getValue() && !!this.hourField.getValue() && !!this.minuteField.getValue()) {
						return true;
					}

					// 未入力と入力済みが混在するならNG
					//return "日付と時間の両方を入力してください";
					return lang.__("Invalid date and time!");
				}
			};
			// 日付
			var dateAttrInfo = Ext.clone(attrInfo);
			dateAttrInfo.dataTypeId = "date";
			dateAttrInfo.value = dateValue;
			var dateItem = this.createFormItem(dateAttrInfo, editable, false);
			dateItem.fieldLabel = '';
			dateItem.border = 0; // ハイライトのキャンセル
			dateField = Ext.create("Ext.form.field.Date", dateItem);
			item.items.push(dateField);
			// 時間
			/*
			var timeAttrInfo = Ext.clone(attrInfo);
			timeAttrInfo.dataTypeId = "time";
			timeAttrInfo.value = timeValue;
			var timeItem = this.createFormItem(timeAttrInfo, editable, false);
			timeItem.fieldLabel = '';
			timeItem.border = 0; // ハイライトのキャンセル
			timeItem.validateOnBlur = false;
			timeItem.validateOnChange = false;
			timeItem.validator = function(value) {
				return validator.validate();
			};
			var timeField = Ext.create("Ext.form.field.Time", timeItem);
			*/
			var hourAttrInfo = Ext.clone(attrInfo);
			hourAttrInfo.dataTypeId = "hour";
			hourAttrInfo.value = hourValue;
			var hourItem = this.createFormItem(hourAttrInfo, editable, false);
			hourItem.border = 0; // ハイライトのキャンセル
			hourItem.hideLabel = true;
			hourItem.flex = 1; // for hbox layout
			// 日付と日時の３フォームでバリデーションするので、
			// blur/change時は検証せず登録ボタン押下時に検証する
			hourItem.validateOnBlur = false;
			hourItem.validateOnChange = false;
			hourItem.validator = function(value) {
				return validator.validate();
			};
			var hourField = Ext.create("Ext.form.ComboBox", hourItem);
			var minuteAttrInfo = Ext.clone(attrInfo);
			minuteAttrInfo.dataTypeId = "minute";
			minuteAttrInfo.value = minuteValue;
			var minuteItem = this.createFormItem(minuteAttrInfo, editable, false);
			minuteItem.border = 0; // ハイライトのキャンセル
			minuteItem.hideLabel = true;
			minuteItem.flex = 1; // for hbox layout
			// 日付と日時の３フォームでバリデーションするので、
			// blur/change時は検証せず登録ボタン押下時に検証する
			minuteItem.validateOnBlur = false;
			minuteItem.validateOnChange = false;
			minuteItem.validator = function(value) {
				return validator.validate();
			};
			var minuteField = Ext.create("Ext.form.ComboBox", minuteItem);

			validator.dateField = dateField;
			validator.hourField = hourField;
			validator.minuteField = minuteField;

			// 現在時刻ボタン
			var nowButton = Ext.create("Ext.button.Button", {
				xtype: "button",
				text: lang.__("Current time"),
				handler: (function(dateField, hourField, minuteField) {
					return function() {
						var now = new Date();
						dateField.setValue(now);
						//timeField.setValue(Ext.Date.format(now, "H:i"));
						var val = Ext.Date.format(now, "H:i");
						hourField.select(val.substring(0, val.indexOf(':')));
						//hourField.select(hourField.getStore().getAt(5));
						minuteField.select(val.substring(val.indexOf(':')+1));
					};
				})(dateField, hourField, minuteField)
			});
			var timecontainer = Ext.apply({}, hourItem, minuteItem);
			timecontainer.xtype = "fieldcontainer";
			timecontainer.layout = {
				type: "hbox",
				align: "stretch"
			};
			timecontainer.items = [hourField, minuteField, nowButton];
			item.items.push(timecontainer);
			break;
		case 'hour':
			item.xtype = 'combo';
			var data = [];
			data.push(["", ""]); //削除用（空文字）
			data.push(["", " "]); //削除用（半角SP）
			data.push(["", "　"]); //削除用（全角SP）
			for (var i = 0; i < 24; i++) {
				var v = this.toDoubleDigits(i);
				data.push([v, v]);
			}
			data.push(["", "　"]); //削除用（最後用）
			item.store = new Ext.data.SimpleStore({
				fields: ['value', 'display'],
				data: data,
				autoLoad: false
			});
			item.displayField = 'display';
			item.valueField = 'value';
			// 削除できるように編集可にしておく
			//item.editable = false; // 自由入力不可
			item.forceSelection = true; // 選択肢以外の入力不可
			item.selectOnFocus = true;
			//item.width = 20;
			break;
		case 'minute':
			item.xtype = 'combo';
			var data = [];
			data.push(["", ""]); //削除用（空文字）
			data.push(["", " "]); //削除用（半角SP）
			data.push(["", "　"]); //削除用（全角SP）
			for (var i = 0; i < 60; i++) {
				var v = this.toDoubleDigits(i);
				data.push([v, v]);
			}
			data.push(["", "　"]); //削除用（最後用）
			item.store = new Ext.data.SimpleStore({
				fields: ['value', 'display'],
				data: data,
				autoLoad: false
			});
			item.displayField = 'display';
			item.valueField = 'value';
			// 削除できるように編集可にしておく
			//item.editable = false; // 自由入力不可
			item.forceSelection = true; // 選択肢以外の入力不可
			item.selectOnFocus = true;
			//item.width = 20;
			break;
		case 'select':
			item.xtype = 'combo';
			var data = [];
			// JSONArray 文字列かどうか
			var jsonDataExps = null;
			try {jsonDataExps=jQuery.parseJSON(attrInfo.dataExp)} catch(e){/* do nothing */}
			if(jsonDataExps!=null) {
				for(var jsonDataExpsIdx in jsonDataExps) {
					var jsonDataExp = jsonDataExps[jsonDataExpsIdx];
					for(var key in jsonDataExp) {
						var val = jsonDataExp[key];
						data.push([key, val]);
					}
				}
			}
			else {
				// カンマ区切り
				var dataExps = attrInfo.dataExp.split(',');
				for(var dataExpsKey in dataExps) {
					var dataExp = dataExps[dataExpsKey];
					data.push([dataExp, dataExp]);
				}
			}
			if(item.allowBlank) {
				data.push(['', '　']);
			}
			else {
				// TODO: "null"が入ってしまうことがあるようなので修正する
				// 空欄不可かつ値がなかったらリストの最初を選択しておく
				if(typeof item.value=="undefined" || item.value==null || item.value=="") {
					if(0<data.length) {
						item.value = data[0][0];
					}
				}
			}
			item.store = new Ext.data.SimpleStore({
				fields: ['value', 'display'],
				data: data,
				autoLoad: false
			});
			item.displayField = 'display';
			item.valueField = 'value';
			item.editable = false; // 自由入力不可
			item.selectOnFocus = true;
			break;
		case 'checkbox':
			if(item.value == true) item.value = "○";
			item.xtype = 'checkbox';
			item.inputValue = attrInfo.dataExp;
			item.checked = item.value==item.inputValue;
			break;
		default:
			item.xtype = 'textfield';
		}
		return item;
	},

	getFormValue: function(formValues, name) {
		// 配列のパラメータはスペースで文字列を連結する
		var formValue = formValues[name];
		if(Ext.isArray(formValue)) {
			// datetime 日時型(date+hour+minute)（1つ目が日付フォーマットで、2つ目が時、３つ目が分） V2.10以降
			if (formValue[0].match(/^\d{4}\/\d{2}\/\d{2}$/) && formValue.length == 3) {
				formValues[name] = formValue[0]+" "+formValue[1]+":"+formValue[2];
			}
			// datetime 日時型(date+time) V2.9以前
			// datetime 日時型(date+hour+minute) で空欄の場合
			else {
				formValues[name] = formValue.join(" ");
			}
		}
		return formValues[name];
	},

	/**
	 * 登録・更新をリクエストします.
	 * @param {Object} optionParams 指定パラメータ
	 */
	submit: function(optionParams) {
		var me = this;
		var stmap = me.stmap;
		var params = me.params;
		var formPanel = me.formPanel;
		var form = formPanel.form;
		var layerInfo = me.layerInfo;

		// マスク
		var loadMask = new Ext.LoadMask(formPanel, {msg: lang.__("Now saving..<!--2-->")});
		loadMask.show();

		// WKTを取得する
		if(me.feature!=null) {
			params.wkt = stmap.getWKT(me.feature);
		}

		// 属性値を追加
		var formValues = form.getValues();
		var changeAttrIds = []; // 変更のあった属性IDリスト
		for(var attrIdsIdx in params.attrIds) {
			var attrId = params.attrIds[attrIdsIdx];

			var updatecolumnVal = me.getFormValue(formValues, attrId);
			var updatecolumn = attrId;

			// 編集前と同じデータのままの場合、更新不要とする（親子関係の連動機能で変更した属性のみ連動させるため）
			var updatecolumnValInit = me.initAttrValues[updatecolumn];
			if(updatecolumnValInit == updatecolumnVal) {
				console.debug("skip(noedit) "+updatecolumn+"="+updatecolumnVal);
			}
			else {
				changeAttrIds.push(attrId);
				
				// 公開フラグは、閲覧のために　公開・非公開　というテキストになっている。
				// リクエストパラメータ上は true/false で送信する
				if(attrId=="_pub") {
					updatecolumnVal = form.findField("_pub").checked;
				}

				params["v_"+updatecolumn] = updatecolumnVal; // 属性IDと予約パラメータの衝突回避のためv_を付ける　例）xパラメータなど
				console.debug(updatecolumn+"="+updatecolumnVal);
			}
		}
		params.attrIds = changeAttrIds;

		// ファイルのパラメータを追加
		params.fileList = JSON.stringify(me.contentsFileFormPanel.getJSONArray());

		// 下記の処理は不要。最終更新日カラムは手動入力する（V2.10以降）
//		// 登録/更新時に現在時刻を設定する（V2.9以前）
//		var attrInfos = layerInfo.attrInfos;
//		for(var idx in attrInfos) {
//			var attrInfo = attrInfos[idx];
//			var attrId = attrInfo.attrId;
//			if( // 登録時にアップデート
//				(me.update==false && attrInfo.updateInserted)
//				// 更新時にアップデート
//				|| (me.update && attrInfo.updateModified) ) {
//				var val = null;
//				switch(attrInfo.dataTypeId) {
//				case 'date':
//				case 'time':
//				case 'datetime':
//				case 'text':
//					val = Ext.Date.format(new Date(), "Y/m/d H:i:s");
//					break;
//				case 'integer':
//				case 'float':
//				case 'select':
//				case 'checkbox':
//				default:
//					// do nothing
//				}
//				if(val!=null) {
//					params[attrId] = val;
//					params.attrIds.push(attrId);
//				}
//			}
//		}

		// 公開フラグをセットは「属性値を追加」で対応済み。
		//var _pubField = form.findField("_pub");
		//if(!!_pubField) params["v_pub"] = _pubField.checked;

		// 引数に指定パラメータを指定した場合はそのパラメータをマージする
		SaigaiTask.Map.copy(params, optionParams);

		// 登録情報の登録処理を送信する
		params._csrf = SaigaiTask.ajaxcsrfToken;
		Ext.Ajax.request({
			url: form.url,
			params: params,
			success: function(response, options) {
				var result = JSON.parse(response.responseText);
				if(result.success) {
					stmap.dispatchEvent({type: stmap.EventType.successcontentssubmit,
						contentsFormPanel: me
					});
					var layer = layerInfo.getLayer();
					if(layer!=null) {
						if(typeof layer.refreshParams=="function") {
							return layer.refreshParams({
								nocache: true
							});
						}
					}
					stmap.redrawContentsLayer(0);
				}
				else {
					alert("ERROR:"+result.msg);
				}

				if(SaigaiTask.PageURL.params.oninsertFeature.match("redirecturl:")){
					var oninsertFeature = SaigaiTask.PageURL.params.oninsertFeature
					var url = oninsertFeature.slice(oninsertFeature.indexOf(":")+1);
					if(confirm(lang.__("Move to {0}", url))){
						location.href=url;
					}
				}else if(SaigaiTask.PageURL.params.oninsertFeature.match("close")){
					// windowcloseの前にalertを挟まないと登録失敗する
					// 原因追及の必要あり
					//alert("windowを閉じます");
					window.open('about:blank','_self').close()
				}
			},
			failure: function() {
				alert(lang.__("Registration not completed."));
			},
			callback: function() {
				loadMask.hide();
			}
		});
	},

	/**
	 * 情報日時の更新忘れ防止（未入力チェック）地図版
	 * @see list.jsp 一覧版
	 * @see saigaitask.detail.js カルテ版
	 */
	isUpdatecolumnNoinput: function() {
		var me = this;
		var stmap = me.stmap;
		//var params = me.params;
		var formPanel = me.formPanel;
		var form = formPanel.form;
		var layerInfo = me.layerInfo;
		var formValues = form.getValues();

		// 更新日時項目が編集可能かチェック
		var updatecolumn = layerInfo.updatecolumn;
		if(!updatecolumn) return false; // 更新日時項目が未設定

		// 編集可能な更新日時項目が無い場合
		if( (updatecolumn in formValues)==false ) return false;

		// 編集したデータのチェック
		// 編集したデータなし
		// ※地図画面ではフォームにある属性を全て保存する仕組み

		// 編集可能な更新日時項目が有るが未入力な場合
		var formValues = form.getValues();
		var updatecolumnVal = me.getFormValue(formValues, updatecolumn);
		// 空欄の場合は、「   」半角スペース３つになるためトリムかけておく
		updatecolumnVal = updatecolumnVal.trim();

		// 更新時
		if(me.update) {
			// 編集前と同じデータのままの場合、未入力とする
			var updatecolumnValInit = me.initAttrValues[updatecolumn];
			if(updatecolumnValInit == updatecolumnVal) {
				return true;
			}
		}
		// 登録時
		else {
			// 空欄のままの場合、未入力とする
			if(updatecolumnVal=="") {
				return true;
			}
		}

		// 編集可能な更新日時項目が有るが入力済な場合
		return false;
	}

};
