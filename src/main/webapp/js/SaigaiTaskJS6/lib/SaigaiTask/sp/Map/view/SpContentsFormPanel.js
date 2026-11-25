
/**
 * @requires SaigaiTask/Map/view/ContentsFormPanel.js
 * @requires SaigaiTask/sp/Map.js
 */
SaigaiTask.sp.Map.view.SpContentsFormPanel = new SaigaiTask.Class(SaigaiTask.Map.view.ContentsFormPanel, {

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
			var register = $("#sp-registername").text();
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
					items.push({
						xtype: 'label',
						text: lang.__("Cannot edit because parent ID is set."),
						style: {
							color: "red"
						}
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
				editable: layerInfo.editable
			});

			var imageView = contentsFileFormPanel.imageView;
			imageView.clearListeners();
			imageView.addListener('itemclick', function(dv, record, item, index, e, eOpts) {
				var url = record.data.url;
				var ext = FalUtil.getFileExt(url);
				// 画像の場合はプレビュー表示
				if (ext.match(/jpg|gif|png|jpeg|file/)) {
					//FalUtil.showImageWindow(url);
					var url = SaigaiTask.contextPath + '/sp/image?url=' + encodeURIComponent(url);
					open(url);
				} else {
					FalUtil.downloadFile({
						url: url
					});
				}
			});

			// 添付ファイルフォームを追加
			items.push({
				xtype: 'fieldset',
				title: lang.__('Attachment<!--2-->'),
				layout: 'anchor',
				defaults: {
					anchor: '100%'
				},
				collapsible: false,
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

	/**
	 * 属性情報から入力フォームを生成します.
	 * @param attrInfo 属性情報
	 * @param editable 編集フラグ
	 * @param highlight 強調表示フラグ
	 * @returns {Object} 入力フォームアイテム情報
	 */
	createFormItem: function(attrInfo, editable, highlight) {

		// スーパークラスの同名のメソッドを呼出す
		item = SaigaiTask.Map.view.ContentsFormPanel.prototype.createFormItem.call(this, attrInfo, editable, highlight);

		switch(attrInfo.dataTypeId) {
		case 'select':
		case 'hour':
		case 'minute':
			// 一覧以外の画面部分を暗くする
			item.listeners = {
				expand: function() {
					$('body').append($('<div class="sp-select-mask"></div>'));
				},
				collapse: function() {
					$('div.sp-select-mask').remove();
				}
			};
			break;
		}

		return item;
	}

});
