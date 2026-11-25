# ビルド方法
----

## Nodejs
- Nodejs 14 (10はビルドエラーになるので注意)  
`dnf module -y reset nodejs`  
`dnf module -y enable nodejs:14`  
`dnf module -y install nodejs:14`  

## npmパッケージ
`npm install -g webpack`  
`npm install -g rollup`  
`npm install -g buble`  

## OpenLayers 6.12.0

- ソース解凍  
`unzip openlayers-6.12.0.zip`  
`cd openlayers-6.12.0`  



- メモ描画の文字対応  
KMLのLabelStyleの入出力で BackgroundStroke BackgroundFill に対応  
ol6 の src/ol/format/KML.js を プロジェクト内の webapps/map/ol6/format/KML.js で上書きしたあとにビルド  

※以下の修正がされている  
createFeatureStyleFunction()  

```
        var textStyle = nameStyle.getText();
        textStyle.setBackgroundStroke(featureStyle[0].getStroke());
        textStyle.setBackgroundFill(featureStyle[0].getFill());
```

writeStyle()  

```
      properties['LineStyle'] = styles.pointStyles[0].getBackgroundStroke();
      styles.pointStyles[0].setFill(styles.pointStyles[0].getBackgroundFill());
      properties['PolyStyle'] = styles.pointStyles[0];
```

- ビルド  
`npm install`  
`npm run build-legacy`  

----

## ol-Google-Maps
- ソース解凍  
`tar zxvf ol3-google-maps-1.7.1.tar.gz`  
`cd ol3-google-maps-1.7.1`  


- packace.jsonのolバージョンを修正する  
	`"ol": "6.0.0"` → `"ol": "6.12.0"`


- src/olgm/util.jsの不具合を修正 (view.setMinZoom()で縮尺がずれる不具合)  

	export function getZoomFromResolution(resolution, minZoom) {
	  return Math.log(RESOLUTIONS[0] / resolution) / Math.log(2);
	}

- node_modules/ol/proj.js を修正 (sourceがnullになる不具合)  

	export function getTransform(source, destination) {
	  const sourceProjection = get(source);
	  const destinationProjection = get(destination);
	  return getTransformFromProjections(sourceProjection ? sourceProjection : source, destinationProjection ? destinationProjection : destination);
	}

- ビルド  
`npm install`  
`npm run build-legacy`  

### olgm.cssのフォント設定修正
	body div.gm-style {font:inherit}

----
##ol-ext の単体ビルド (gulpを利用)
- ソース解凍  
`unzip ol-ext-master.zip`  
`cd ol-ext-master`  


- 関連ツールインストール  
`sudo npm install -g gulp`  
`npm install gulp-concat`  
`npm install gulp-minify`  
`npm install gulp-header`  
`npm install gulp-autoprefixer`  
`npm install gulp-cssmin`  
`npm install undertaker`  


- glupfile.js を修正して必要なjsのみビルドする  

	// Build js
	gulp.task("js", function() {
	  gulp.src([
	    "./src/interaction/Transform.js"
	  ])

- ビルド  
`gulp prepublish`  
`gulp dist`  
`gulp postpublish`  


- dist/ol-ext.js ol-ext.css をリネームして利用  
- ol.ext.inherits は 自前の ol.inherits に変更  

