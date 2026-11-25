/**
 * ArcGISレイヤ
 * @requires SaigaiTask/Map/Layer.js
 * @requires SaigaiTask/Map/Layer/Type.js
 */
SaigaiTask.Map.Layer.ArcGIS93Rest = new SaigaiTask.Class(ol.layer.Image, {

	/**
	 * レイヤ情報
	 * @type {SaigaiTask.Map.Layer.LayerInfo}
	 */
	layerInfo: null,

	params: null,

	/**
	 *
	 * @param {SaigaiTask.Map.Layer.LayerInfo} layerInfo レイヤ情報
	 */
	initialize: function(layerInfo) {

		// 引数を処理
		var me = this;
		me.layerInfo = layerInfo;

		// 表示するレイヤのvisibility初期化
		for(var childLayerInfoKey in layerInfo.children) {
			var childLayerInfo = layerInfo.children[childLayerInfoKey];
			if(typeof childLayerInfo.visibility=="undefined") {
				childLayerInfo.visibility = true;
			}
			childLayerInfo.parent = layerInfo;
		}

		// layerInfoからWMS初期化パラメータを生成
		var name = layerInfo.name;
		var url = layerInfo.wmsCapabilitiesURL;
		var times = "";
		// timeプロパティを取得
		if( url != null && url.indexOf("time=") != -1 ){
			// time=以降の文字列にする
			var time_param1 = url.substring(url.indexOf("time=")+5, url.length);
			var sep_int = time_param1.indexOf("&");
			times = sep_int == -1 ? time_param1 : time_param1.substring(0, sep_int);
			url = url.replace("me.times", "");
		}

		var params = this.params = {
			TRANSPARENT: true
		};
		if(layerInfo.featuretypeId!=null) {
			params.layers = layerInfo.featuretypeId;
		}
		var options = {
			isBaseLayer: SaigaiTask.Map.Layer.Type.isBaseLayerType(layerInfo.type),
			time: times
		};
		//time: "1419141600000%2C1420629592000" time: encodeURIComponent(times)
		if(layerInfo.ecommap!=null) {
			options.isBaseLayer = layerInfo.ecommap.isBaseLayerInfo(layerInfo);
		}

		// WMSレイヤの初期化
		me._super({source: new ol.source.ImageArcGISRest({ratio:1, params:tb_parseQuery(url.split("\?")[1]), url: url.replace('/export','').split("\?")[0]})});
		me.refreshParams();

		layerInfo.layer = this;
	},

	/**
	 * WMSリクエストパラメータを再読み込みします.
	 * @param {Object} option
	 * @param {Boolean} option.nocache キャッシュ使用フラグ
	 */
	refreshParams: function(option) {
		var me = this;
		me._refreshParams(option);
		me.dispatchEvent("refreshParams");
	},

	_refreshParams: function(option) {
		var defaultOption = {
			nocache: false
		};
		if(typeof option=="undefined") option = {};
		Ext.applyIf(option, defaultOption);

		// レイヤ情報からパラメータを作成し反映
		SaigaiTask.Map.copy(this.params, this.getParams());
		// キャッシュを読み込まないように乱数を更新
		if(option.nocache) {
			this.params._olSalt = Math.random();
		}

		console.log("params "+this.layerInfo.name);
		console.log(this.params);
		this.setVisible(this.layerInfo.visibility);
/*
		// LAYERSが指定されていないとエラーになるためレイヤ自体を非表示にする
		if(typeof this.params.LAYERS=="undefined" ||
				this.params.LAYERS.length==0) {
			this.setVisible(false);
		}
		else {
			this.setVisible(this.layerInfo.visibility);
		}
*/
		console.log("visibility");
		console.log(this.getVisible());

		console.log("opacity");
		console.log(this.opacity);

		console.log(this);

	},

	/**
	 * レイヤ情報からWMSリクエストパラメータを取得します.
	 * 子レイヤ情報のパラメータはカンマ区切りの文字列に変換します.
	 * @returns {Object} パラメータ
	 */
	getParams: function() {

		var params = $.extend(true, {}, this.layerInfo.params);

		var getParamsRecursive = function(params, layerInfo) {
			// 内部ノード
			if(0<layerInfo.children.length) {
				for(var key in layerInfo.children) {
					var child = layerInfo.children[key];
					getParamsRecursive(params, child);
				}
			}
			// 葉ノード
			else {
				/// param をコピー
				if(layerInfo.visibility) {
					layerInfo.mergeParams(params);
				}
			}
		};

		if(0<this.layerInfo.children.length) {
			getParamsRecursive(params, this.layerInfo);
		}

		// 整形
		for(var key in params) {
			var param = params[key];
			// 葉ノードの配列パラメータをCSV文字列に変換
			if($.isArray(param)) {
				params[key] = param.reverse().join(",");
			}
			// JSONオブジェクトをJSON文字列に変換
			else if(typeof param=="object") {
				params[key] = JSON.stringify(param);
			}
		}

		return params;
	},

	/**
	 * WMSのLAYERSパラメータを生成します.
	 * featuretypeIdが設定されていればそれを返します.
	 * childLayerInfoが設定されている場合はvisibilityがtrueのもののみ取得できます.
	 * @deprecated
	 * @returns {String} LAYERSパラメータ
	 */
	buildLayersParam: function() {
		var me = this;
		var info = me.layerInfo;
		// 表示するレイヤIDを取得する
		var layers = [];

		// featuretypeId が設定されているならそれを返す
		if(typeof info.featuretypeId !="undefined") {
			return info.featuretypeId;
		}

		// childLayerInfos が設定されているなら visibility をみて返す
		for(var childLayerInfoKey in info.childLayerInfos) {
			var childLayerInfo = info.childLayerInfos[childLayerInfoKey];
			if(childLayerInfo.visibility==true) {
				layers.push(childLayerInfo.featuretypeId);
			}
		}
		return layers.join(",");
	},

	/**
	 * WMSのLAYERSのvisibilityを設定します.
	 * @deprecated
	 * @param {String} featuretypeId
	 * @param {Boolean} visibility
	 */
	setLayersParamVisibility: function(featuretypeId, visibility) {
		var me = this;
		var info = me.layerInfo;
		for(var childLayerInfoKey in info.childLayerInfos) {
			var childLayerInfo = info.childLayerInfos[childLayerInfoKey];
			// 指定フィーチャタイプIDならばvisibilityを設定
			if(childLayerInfo.featuretypeId == featuretypeId) {
				childLayerInfo.visibility = visibility;
				break;
			}
		}
	}
});
SaigaiTask.Map.Layer.ArcGIS93Rest.type = SaigaiTask.Map.Layer.Type.EXTERNAL_MAP_ARCGIS_LAYERS;
