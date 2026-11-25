/**
 *
 * @requires SaigaiTask/Map/view.js
 * @deprecated V2.8
 */
SaigaiTask.Map.view.GeocodingToolbar = function() {
	this.initialize.apply(this, arguments);
};
SaigaiTask.Map.view.GeocodingToolbar.prototype = {
	tbar: null,
	map: null,
	addressField: null,
	resultAddressField: null,
	resultAddressFieldTip: null,

	/**
	 * コンストラクタ
	 */
	initialize: function(map) {
		var me = this;
		me.map = map;
		var olmap = map.map;
		var footerTbarItems = [];
		// 地図を移動のインタフェースを追加
		var addressField = me.addressField = Ext.create("Ext.form.field.Text", {
			//emptyText: "移動したい地名を入力", // フォーカス時に消えてくれないことがあるため使用しない
			enableKeyEvents: true,
			listeners: {
				afterrender: function(field, event) {
					// エンターキーで送信しないようにする
					var el = field.getEl();
					$(el.dom).keydown(function(event) {
						if(event.keyCode==13) {
							event.preventDefault();
							return false;
						}
					});
				},
				specialkey: function(field, e, eOpts) {
					if(e.getKey()==e.ENTER) {
						me.fireJumpAddressButton();
					}
				}
			}
		});
		var jumpAddressButton = Ext.create("Ext.button.Button", {
			text : lang.__('Move map'),
			tooltip: lang.__("Move to the location of entered address or of self defense force code"),
			margin : "0 5 0 5",
			listeners: {
				click: function() {
					if (!addressField.value || !addressField.value.match(/\S/g))
						Ext.MessageBox.alert(lang.__('Move map'), lang.__("Destination not entered!"));
					else
						me.fireJumpAddressButton();
				}
			}
		});
		footerTbarItems.push(addressField);
		footerTbarItems.push(jumpAddressButton);
		// 中心位置の住所を取得インタフェースを追加
		var resultAddressField = me.resultAddressField = Ext.create("Ext.form.Label", {
			text: lang.__("Due to display crumbled on IE, messages are displayed beforehand."),
			hidden: true // ダミーのtext が見えないように隠す
		});
		var rgeocodeButton = Ext.create("Ext.button.Button", {
			text : lang.__('Get address of center position'),
			tooltip: lang.__("The address of map center is displayed."),
			margin : "0 5 0 5",
			listeners: {
				click: function() {
					// 地図の中心位置
					var center = olmap.getView().getCenter();
					center = ol.proj.transform(center, olmap.getView().getProjection(), ol.proj.get("EPSG:4326"));

					me.map.geocode(center)
					.done(function(results) {
						var result = results[0];
						me.updateAddress(result);
					})
					.fail(function(results, status) {
						alert(lang.__("Failed to get address.")+status);
					});
				}
			}
		});
		footerTbarItems.push("-");
		footerTbarItems.push(rgeocodeButton);
		footerTbarItems.push(resultAddressField);
		var footerTbar = Ext.create("Ext.toolbar.Toolbar", {
			dock: "bottom",
			items: footerTbarItems
		});
		me.tbar = footerTbar;
	},

	/**
	 * 逆ジオコード結果の住所を更新します.
	 * @param result Googleジオコーダの1件分の検索結果
	 */
	updateAddress: function(result) {
		var me = this;
		// 住所を取得
		var addr = null;
		if(result instanceof String) {
			addr = result;
		}
		if(result instanceof Object) {
			addr = me.map.getFormattedAddress(result);
		}

		// ラベル更新
		me.updateResultAddress(addr);
	},

	/**
	 * 住所検索結果フィールドのラベルを更新する
	 * @param {String} addr ラベルに設定する文字列
	 */
	updateResultAddress: function(addr) {
		var me = this;
		// ラベル更新
		me.resultAddressField.setText(addr);
		// 最初はダミーのtextが入っていて、非表示になっていることがあるので、表示させる
		if(me.resultAddressField.isHidden()) {
			me.resultAddressField.show();
		}
		if(me.resultAddressFieldTip==null) {
			me.resultAddressFieldTip = Ext.create('Ext.tip.ToolTip', {
				target: me.resultAddressField.getEl()
			});
		}
		me.resultAddressFieldTip.update(addr);
	},

	/**
	 * 「地図を移動」ボタンを実行します.
	 */
	fireJumpAddressButton: function() {
		var me = this;
		var map = me.map;
		var olmap = map.map;
		var addressField = me.addressField;
		var address = addressField.getValue();

		var option = {
			address: address,
			updateResultAddress: function(label) {
				me.updateResultAddress(label);
			},
			onmoveAddress: function(result) {
				me.updateAddress(result);
			}
		};

		map.move(option);
	}
};
