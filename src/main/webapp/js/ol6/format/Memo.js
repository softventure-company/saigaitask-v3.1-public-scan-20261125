/* Copyright (c) 2009 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, availible at the root
 * application directory.
 */
/**
 * メモ描画のKML読み込み用
 * テキストの解像度連動に対応
 * フォントサイズはKML保存されないため、保存時にscaleに変換し、読込み時はフォントサイズに戻してscaleは1にする
 * テキストスタイルは ol.format.KMLのiconStyleParser()で点とラベルのスタイルで読み込まれる → オーバーライドできないためreadPlacemark_()の後処理で修正
 * ol.format.KML修正で テキストの BackgroundStroke BackgroundFill は保存読み込みに対応

 * */
ol.format.Memo = function Memo(opt_options)
{
	var options = opt_options || {};
	
	this.view = options.view;
	
	/** default KML Font */
	this.FONTTYPE = "bold";
	this.FONTSIZE = 16;
	this.FONTFAMILY = "Helvetica";
	
	options.showPointNames = true;
	
	ol.format.KML.call(this, options);
}
ol.inherits(ol.format.Memo, ol.format.KML);

/** KML読込み zIndexを設定
 * KML.js標準だとテキストが上になってしまう */
ol.format.Memo.prototype.readFeaturesFromNode = function(node, objectStack) {
	var features = ol.format.KML.prototype.readFeaturesFromNode.call(this, node, objectStack);
	//zIndex設定
	if (features) {
		for (var i=features.length-1; i>=0; i--) {
			var feature = features[i];
			var styleFunction = feature.getStyleFunction();
			var styles;
			if (styleFunction) {
				styles = styleFunction(feature, 0);
				if (styles && styles[0]) {
					styles[0].setZIndex(i);
				}
			}
			this.setTextStyle(feature);
		}
	}
	return features;
}

/** Placemark読込み */
ol.format.Memo.prototype.setTextStyle = function(feature)
{
	var styleFunction = feature.getStyleFunction();
	var styles;
	if (styleFunction) styles = styleFunction(feature, 0);
	if (!styles) return feature;

	//memo.kmlのファイル側を修正できれば以下は不要
	// find memo/ -name *.kml | xargs sed -i 's|photo\.jsp%3F|photo.jsp?|g'
	/*if (styles) {
		const style = Array.isArray(styles) ? styles[0] : styles;
		const imageStyle = style.getImage();
		if (imageStyle) {
			//photo.jsp%3F → photo.jsp? に置換
			imageStyle.iconImage_.src_ = imageStyle.iconImage_.src_.replace(/photo\.jsp%3F/i, "photo.jsp?");
		}
	}*/
	
	if (styles.getText) {
		var name = feature.get('name');
		//nameがあったらTextとしてMemoTextStyleに入れ替え
		if (name) {
			//featureにoptionとして登録
			var description = feature.get("description");
			try { feature.option = JSON.parse(description); } catch (e) { }
			//テキストスタイルを調整
			var textStyle = styles.getText();
			if (textStyle) {
				//textStyle.setFont(textStyle.getFont().replace(" Helvetica"," sans-serif"));
				textStyle.setStroke(null);
				textStyle.setOffsetX(0);
				textStyle.setOffsetY(0);
				textStyle.setPadding([1,1,1,1]);
				textStyle.setTextBaseline("top");
				//scaleはフォントサイズに変更
				var scale = textStyle.getScale();
				if (scale != 1) {
					textStyle.setFont(this.FONTTYPE+" "+(this.FONTSIZE*scale)+"px "+this.FONTFAMILY);
					textStyle.setScale(1);
				}
				textStyle.setText(textStyle.getText().replace(/\\n/g, "\n"));
				feature.set('name', textStyle.getText());//属性側も改行に変換 描画には使用しない
				
				var baseStyle = new ol.style.Style({text:textStyle});
				//ol.format.KML修正で BackgroundStroke BackgroundFill は設定されている前提
				if (textStyle.getBackgroundStroke()) baseStyle.setStroke(textStyle.getBackgroundStroke());
				if (textStyle.getBackgroundFill()) baseStyle.setFill(textStyle.getBackgroundFill());
				feature.setStyle(this.createTextStyleFunction(baseStyle));
			}
		}
	}
	return feature;
};

/** テキスト表示用のStyleFunction生成 */
ol.format.Memo.prototype.createTextStyleFunction = function(baseStyle)
{
	var self = this;
	return function (feature){
		var textStyle = baseStyle.getText();
		//表示解像度に合せてscale変更
		var rate = 1;
		if (feature.option && feature.option.reso && !feature.option.resofix) {
			rate = feature.option.reso/self.view.getResolution();
			textStyle.setScale(rate);
			var padding = 1*rate;
			textStyle.setPadding([padding,padding,padding,padding]);
		}
		return [ baseStyle ];
	}
}
/** KML出力
 * テキストの枠と背景色 → style.setStroke() style.setFill() で設定しておく
 * 改行の処理を行う <name>テスト\n１\n２\n３</name>
 * 
 * writePlacemarkはKML_SERIALIZERSで定義されていて継承できないため文字列化後に改行を置換
 */
ol.format.Memo.prototype.writeFeatures = function(features, opt_options)
{
	var str = ol.format.KML.prototype.writeFeatures.call(this, features, opt_options);
	//KML文字列に対して改行を\nに置換
	str = str.replace(/\n/g, "\\n");
	return str;
}

/** pushSerializeAndPopを利用しているためwriteLabelStyleの置き換えができない
 * 先にフォントサイズに合わせてfeatures内のテキストスタイルのscale設定してKMLにはscaleで設定されるようにする
 * 縮尺連動の場合はgetScale()で解像度に連動したscaleが取得されないようにfeature.options.resofixフラグを一時的に設定 */
ol.format.Memo.prototype.writeFeaturesNode = function(features, opt_options)
{
	for (var i=0; i<features.length; i++) {
		var feature = features[i];
		if (!feature) continue;
		if (!feature.get('name')) continue;
		if (!feature.getStyleFunction()) continue;
		var styles = feature.getStyleFunction()(feature, 0);
		if (styles) {
			var style = Array.isArray(styles) ? styles[0] : styles;
			var textStyle = style.getText();
			if (textStyle) {
				var font = textStyle.getFont();
				if (font) {
					var scale = 1;
					var size = parseInt(font.replace(/^.+ (\d+)px .+/, "$1"))
					if (!isNaN(size)) scale = size/this.FONTSIZE;
					textStyle.setScale(scale);
					//縮尺連動用にフラグ設定
					if (feature.option && feature.option.reso) feature.option.resofix = true;
				}
			}
		}
	}
	
	var kml = ol.format.KML.prototype.writeFeaturesNode.call(this, features, opt_options);
	
	//scaleは1に戻す
	for (var i=0; i<features.length; i++) {
		var feature = features[i];
		if (!feature) continue;
		if (!feature.get('name')) continue;
		if (!feature.getStyleFunction()) continue;
		var styles = feature.getStyleFunction()(feature, 0);
		if (styles) {
			var style = Array.isArray(styles) ? styles[0] : styles;
			var textStyle = style.getText();
			if (textStyle) {
				textStyle.setScale(1);
				//縮尺連動用フラグ削除
				if (feature.option && feature.option.reso) delete feature.option.resofix;
			}
		}
	}
	
	return kml;
}
