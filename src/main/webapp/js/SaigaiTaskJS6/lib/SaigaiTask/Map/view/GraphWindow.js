/**
 * グラフウィンドウ
 * @require SaigaiTask/Map/view.js
 * @returns {SaigaiTask.Map.view.GraphWindow}
 */
SaigaiTask.Map.view.GraphWindow = function() {
	this.initialize.apply(this, arguments);
};

SaigaiTask.Map.view.GraphWindow.prototype = {

	stmap: null,

	/**
	 * @type {Ext.window.Window}
	 */
	window: null,

	/**
	 * @type {SaigaiTask.Map.view.ContentsFormPanel}
	 */
	contentsFormPanel: null,

	/**
	 * @type {SaigaiTask.Map.view.DrawToolbar}
	 */
	drawToolbar: null,

	/**
	 * @type {Map.view.Measure}
	 */
	measure: null,

	/**
	 * 登録情報ウィンドウを表示します.
	 * @param option.stmap 地図オブジェクト
	 * @param option.layerInfo レイヤ情報
	 * @param option.lonlat 経緯度(地図の投影法で)
	 * @param option.fid フィーチャID(更新時の場合指定)
	 * @param option.feature フィーチャ(EPSG:4326)(更新時の場合指定)
	 * @param option.content 登録情報(更新時の場合指定)
	 * @param option.drawGeometryOnly ジオメトリ描画モード（描画のみで登録処理しない）
	 */
	initialize: function(option) {
		var me = this;
		var stmap = me.stmap = option.stmap;
		var layerInfo = option.layerInfo;
		
		var dockedItems = [];

		// グラフツールバー
		var graphToolbar = null;
		var valueAttrId = null;
		{
			var data = [];
			var attrInfos = layerInfo.attrInfos;
			for(var idx in attrInfos) {
				var attrInfo = attrInfos[idx];
				var attrId = attrInfo.attrId;
				var visible = layerInfo.isVisibleAttr(attrId);

				// このメニューで非表示の場合は飛ばす
				if(visible==false) continue;
				
				// 属性の型でチェック
				switch(attrInfo.dataType) {
				case /*DATATYPE_INTEGER*/ 4:
				case /*DATATYPE_FLOAT*/ 6:
				case /*DATATYPE_SELECT_INTEGER*/ 11004:
					break;
				default:
					// 数値型以外は飛ばす
					continue;
				}

				// 初期値
				if(valueAttrId==null) valueAttrId = attrId;
				data.push({
					attrId: attrId,
					name: attrInfo.name
				})
			}
			var store = Ext.create('Ext.data.Store', {
				fields: ['attrId', 'name'],
				data: data
			});
			var combo = Ext.create('Ext.form.ComboBox', {
				store: store,
				queryMode: 'local',
				displayField: 'name',
				valueField: 'attrId',
				value: valueAttrId,
				editable: false,
				listeners: {
					change: function(combo, newValue, oldValue, eOpts){
						me.setAttrId(newValue);
					}
				}
			});
			graphToolbar = {
				xtype: "toolbar",
				dock: "top",
				items: [{
					xtype: 'tbtext',
					text: lang.__("graph data")
				}, combo]
			}
		}
		
		if(valueAttrId==null) {
			alert(lang.__("No valid attr to show."));
			return;
		}

		// 描画ツールバー
		var geomType = "POLYGON";
		var isMulti = false;
		var isPoint = false;
		var isPolygon = true;
		var isLinestring = false;
		var pseudo = /*擬似ポリゴン*/isPolygon; // 擬似ジオメトリフラグ
		var drawToolbar = me.drawToolbar = new SaigaiTask.Map.view.DrawToolbar(stmap, {
			init: false,
			label: lang.__("Range:"),
			geomType: geomType,
			renderTo: Ext.getBody(),
			drawPoint: false, //isPoint || isPolygon,
			drawPolygon: true, //isPolygon,
			drawCircle: false, //isPolygon,
			drawLine: false, //isLinestring || isPolygon,
			modifyFeature: false, //isPoint==false,
			dragFeature: false,
			removeFeature: true,
			//intersectLayerId: layerInfo.intersectionlayerid,
			//intersectLayerName: layerInfo.intersectionlayername,
			maxDrawNum: (isMulti ? Number.MAX_VALUE : 1)
		});
		// remove splitter
		var array = drawToolbar.tbarItems;
		while((idx=array.indexOf('-'))!=-1) { array.splice(idx, 1); }
		drawToolbar.tbarItems = array;

		// 描画時のイベント処理
		{
			var drawLayer = drawToolbar.drawLayer;
			drawLayer.layer_source_on({
				"addfeature": function(evt){
					var feature = evt.feature;
					var wkt = stmap.getWKT(feature);
					me.setWKT(wkt);
				},
				"removefeature": function(evt){
					var feature = evt.feature;
					me.setWKT("");
				},
				"changefeature": function(evt){
					var feature = evt.feature;
					var wkt = stmap.getWKT(feature);
					me.setWKT(wkt);
				}
			});
		}
		
		// dockedItems にツールバー２つ追加
		/*
		var tbar = drawToolbar.getSimpleToolbar();
		tbar.docked = "top";
		dockedItems.push(tbar);
		//dockedItems.push(graphToolbar);
		*/

		// tbar にグラフ表示データコンボボックスを追加
		var items = drawToolbar.tbarItems;
		items.push('-');
		items = items.concat(graphToolbar.items);
		drawToolbar.tbarItems = items;
		var tbar = drawToolbar.getSimpleToolbar();
		tbar.docked = "top";
		dockedItems.push(tbar);

		// 登録情報ウィンドウを初期化
		var layerId = layerInfo.layerId;
		var contentsFormPanel = null;
		var formPanel = null;
		var layerName = layerInfo.name;
		var drawGeometryOnly = true;

		// URL
		var ecommap = stmap.ecommaps[0];
		var mapId = ecommap.mapInfo.mapId;
		var layerId = layerInfo.layerId;
        var url = SaigaiTask.contextPath+"/page/map/ecommap/contents/graph?";
        url += "&mapId="+mapId;
        url += "&layer="+layerId;
        url += "&attrIds="+valueAttrId;

		// フォームのウィンドウを生成
		var win = null;
		win = me.window = Ext.create('Ext.window.Window', {
			title: layerName +' '+ lang.__('graph window'),
			width: 600, //height: 600,
			height: 300,
			maxWidth: document.body.clientWidth,
			maxHeight: document.body.clientHeight,
			collapsible: true,
			maximizable: true,
			//tbar: tbar,
			dockedItems: dockedItems,
			layout: 'fit',
			//items: drawGeometryOnly ? null : formPanel,
			//html: '<div id="graph">'+lang.__("Specify range.")+'</div>'+
			//	'<img src="http://localhost/map/legend?WIDTH=44&amp;HEIGHT=32&amp;cid=2&amp;mid=10&amp;layer=c61&amp;SCALE=1000&amp;1567479905392" class=" x-tree-icon x-tree-icon-leaf " style="background-image: url(&quot;http://localhost/map/legend?WIDTH=44&amp;HEIGHT=32&amp;cid=2&amp;mid=10&amp;layer=c61&amp;SCALE=1000&amp;1567479905392&quot;); width: auto; height: auto;">',
		    items : [{
		        xtype : "component",
		        autoEl : {
		            tag : "iframe",
		            src : url
		        }
		    }],
			listeners: {
				destroy: function() {
					me.drawToolbar.drawLayer.destroy();
				}
			}
		});

		// ウィンドウ表示
		win.show();
		win.alignTo(document, "tr", [-win.getWidth(), 0]);
	},
	
	getIFrame: function() {
		var me = this;
		var iframe = me.window.getContentTarget().dom.firstElementChild;
		return iframe;
	},
	
	setWKT: function(wkt) {
		var me = this;
		var iframe = me.getIFrame();
		$("#graphForm input[name=wkt]", iframe.contentDocument).val(wkt);
		$("#graphForm", iframe.contentDocument).submit();
	},
	
	setAttrId: function(attrId) {
		var me = this;
		var iframe = me.getIFrame();
		$("#graphForm input[name=attrIds]", iframe.contentDocument).val(attrId);
		$("#graphForm", iframe.contentDocument).submit();
	}
}