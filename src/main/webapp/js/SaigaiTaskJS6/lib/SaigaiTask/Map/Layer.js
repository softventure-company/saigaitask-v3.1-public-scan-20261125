/**
 * SaigaiTask.Map.Layerパッケージ
 * @requires SaigaiTask/Map.js
 */
SaigaiTask.Map.Layer = {
	/**
	 * レイヤ情報のレイヤ種別に合うレイヤクラスを探してレイヤを生成する.
	 * 該当するレイヤがなければＷＭＳレイヤで生成する
	 */
	newLayerFromLayerInfo: function(layerInfo) {
		var layer = null;
		if(layerInfo) {
			// レイヤ種別に対応するクラスがあればそれで生成する
			var type = layerInfo.type;
			for(var key in SaigaiTask.Map.Layer) {
				// レイヤクラスかチェック
				if(typeof SaigaiTask.Map.Layer[key]=="function" && typeof SaigaiTask.Map.Layer[key].type!="undefined") {
					// 複数対応のため配列にする
					var types = SaigaiTask.Map.Layer[key].type;
					if($.isArray(SaigaiTask.Map.Layer[key].type)==false) types = [SaigaiTask.Map.Layer[key].type];
					for(var typesIdx in types) {
						// レイヤ種別をチェック
						if(type==types[typesIdx]) {
							// 引数にlayerInfoを渡してレイヤを生成
							layer = new SaigaiTask.Map.Layer[key](layerInfo);
							break;
						}
					}
				}
			}
			// レイヤ種別で見つからない場合は
			// WMSレイヤを生成する
			if(layer==null) {
				layer = new SaigaiTask.Map.Layer.WMSLayer(layerInfo);
			}
		}
		return layer;
	}
};