#!/bin/bash
#
# OL5変換処理をすべて実行する場合
# @cmd sh upgrade_ol5.sh
# @cmd sh upgrade_ol5.sh all
#
# 特定の変換処理だけ実行する場合
# @cmd sh upgrade_ol5.sh kmllayer


SCRIPT_DIR=$(cd $(dirname ${BASH_SOURCE:-$0}); pwd)
SAIGAITASK_HOME=$(cd $SCRIPT_DIR; cd ../..; pwd)

echo SAIGAITASK_HOME=$SAIGAITASK_HOME
cd $SAIGAITASK_HOME


allJavaScript() {
    #echo $(ls -1 ./js/saigaitask.*.js) $(find ./js/SaigaiTaskJS5/lib/ -name "*.js") 
    echo $(ls -1 ./js/saigaitask.*.js | grep -v "disconnect") $(find ./js/SaigaiTaskJS5/lib/ -name "*.js") 
}
deleteFile() {
	if [ -e $1 ];then
		echo "$1 を削除"
		rm -fr $1
	fi
}
deleteLineBetween() {
    pattern1=$1
    pattern2=$2
    f=$3
    total=$(cat $f | wc -l)
    l1=$(grep -n "$pattern1" $f | cut -d ":" -f1)
    echo "l1=$l1"
    [ -z "$l1" ] && return
    l2=$(tail -n $(( $total - $l1 )) $f | grep -n "$pattern2" | cut -d ":" -f1 | head -n 1)
    echo "l2=$l2"
    
    sed -i "$l1,$(( $l1 + $l2)) d;" $f
}
downloadEcommapFile() {
	ecommap_url=http://ol5.ecommap.fal/map
	#path=ol5/build/ol.js
	path=$1
	name=$(basename $path)
	dest=$2
	f=$dest/$name
	if [ ! -e $f ];then
		mkdir -p $(dirname $f)
		wget $ecommap_url/$path -O $f
	fi
}


case "${1:-all}" in
    all)
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5
		if [ -e $f ] ; then
			echo "$f は存在します"
		else
			echo "$f を SaigaiTaskJS をコピーして作成します"
			cp -pr $SAIGAITASK_HOME/js/SaigaiTaskJS $f
		fi

		deleteFile $SAIGAITASK_HOME/js/SaigaiTaskJS5/build/SaigaiTask-debug-all.js
		deleteFile $SAIGAITASK_HOME/js/SaigaiTaskJS5/build/SaigaiTask.min.js
		deleteFile $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask-debug-all.js
		deleteFile $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask.min.js
		deleteFile $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/backup
		deleteFile $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/OpenLayers
		#deleteFile $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/OpenLayers/Format/KMLStyle.js
		#deleteFile $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/OpenLayers/Format/KMLStyleUtil.js

		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/css/images/zoom-world-mini.png
		[ ! -e $f ] && cp $SAIGAITASK_HOME/js/OpenLayers/img/zoom-world-mini.png $f
 
		downloadEcommapFile ol5/build/ol.js $SAIGAITASK_HOME/js/ol5/build
		downloadEcommapFile ol5/build/olgm.js $SAIGAITASK_HOME/js/ol5/build
		downloadEcommapFile ol5/proj/proj4.js $SAIGAITASK_HOME/js/ol5/proj
		downloadEcommapFile ol5/proj/defs.js $SAIGAITASK_HOME/js/ol5/proj
		downloadEcommapFile ol5/source/GSI.js $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/ol/source
		downloadEcommapFile ol5/source/GeoSpaceCDS.js $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/ol/source
		downloadEcommapFile ol5/control/CenterCursor.js $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/ol/control
		downloadEcommapFile ol5/control/HomeButton.js $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/ol/control
		downloadEcommapFile ol5/format/Memo.js $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/ol/format
		downloadEcommapFile ol5/interaction/DrawRegular.js $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/ol/interaction
		downloadEcommapFile ol5/interaction/Transform.js $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/ol/interaction
		downloadEcommapFile ol5/css/ol.css $SAIGAITASK_HOME/js/ol5/css
		downloadEcommapFile ol5/css/olgm.css $SAIGAITASK_HOME/js/ol5/css
		downloadEcommapFile ol5/css/HomeButton.css $SAIGAITASK_HOME/js/ol5/css

		f=$SAIGAITASK_HOME/WEB-INF/view/page/map/head.jsp
		grep -n "ol5/build/ol.js" $f
		if [ $? -eq 1 ];then
			echo "$f に ol5 関連の js,css のロードを 地図機能のJavascript の上に追加します"
#			cat > code.txt <<EOF
#<script src="http://ol5.ecommap.fal/map/ol5/build/ol.js"></script>
#<script src="http://ol5.ecommap.fal/map/ol5/build/olgm.js"></script>
#<script src="http://ol5.ecommap.fal/map/ol5/proj/proj4.js"></script>
#<script src="http://ol5.ecommap.fal/map/ol5/proj/defs.js"></script>
#<script src="http://ol5.ecommap.fal/map/ol5/source/GSI.js"></script>
#<script src="http://ol5.ecommap.fal/map/ol5/source/GeoSpaceCDS.js"></script>
#<script src="http://ol5.ecommap.fal/map/ol5/control/CenterCursor.js"></script>
#<script src="http://ol5.ecommap.fal/map/ol5/control/HomeButton.js"></script>
#<script src="http://ol5.ecommap.fal/map/ol5/format/Memo.js"></script>
#<script src="http://ol5.ecommap.fal/map/ol5/interaction/DrawRegular.js"></script>
#<script src="http://ol5.ecommap.fal/map/ol5/interaction/Transform.js"></script>
#
#<style type="text/css" media="all">
#@import "http://ol5.ecommap.fal/map/ol5/css/ol.css";
#@import "http://ol5.ecommap.fal/map/ol5/css/olgm.css";
#@import "http://ol5.ecommap.fal/map/ol5/css/HomeButton.css";
#</style>
#EOF
			cat > code.txt <<'EOF'
	<script src="${f:url('/js/ol5/build/ol.js')}"></script>
	<script src="${f:url('/js/ol5/build/olgm.js')}"></script>
	<script src="${f:url('/js/ol5/proj/proj4.js')}"></script>
	<script src="${f:url('/js/ol5/proj/defs.js')}"></script>

	<style type="text/css" media="all">
	@import "${f:url('/js/ol5/css/ol.css')}";
	@import "${f:url('/js/ol5/css/olgm.css')}";
	@import "${f:url('/js/ol5/css/HomeButton.css')}";
	</style>

EOF
			sed -i "/地図機能のJavascript/i INSERT_CODE" $f
			sed -i "/INSERT_CODE/r code.txt" $f
			sed -i "/INSERT_CODE/d" $f
			rm -f code.txt
		fi


		f=js/SaigaiTaskJS5/lib/SaigaiTask.js
		path="ol/source/GSI.js"; grep $path $f || sed -i "/jsFiles =/a\\\\               \"$path\"," $f
		path="ol/source/GeoSpaceCDS.js"; grep $path $f || sed -i "/jsFiles =/a\\\\               \"$path\"," $f
		path="ol/control/CenterCursor.js"; grep $path $f || sed -i "/jsFiles =/a\\\\               \"$path\"," $f
		path="ol/control/HomeButton.js"; grep $path $f || sed -i "/jsFiles =/a\\\\               \"$path\"," $f
		path="ol/format/Memo.js"; grep $path $f || sed -i "/jsFiles =/a\\\\               \"$path\"," $f
		path="ol/interaction/DrawRegular.js"; grep $path $f || sed -i "/jsFiles =/a\\\\               \"$path\"," $f
		path="ol/interaction/Transform.js"; grep $path $f || sed -i "/jsFiles =/a\\\\               \"$path\"," $f

		grep "SaigaiTask/Class.js" $f
		if [ $? -eq 1 ]; then
			echo "SaigaiTask.js に SaigaiTask/Class.js のロードを追加"
			sed -i $'/SaigaiTask.Map.js/i\\\\               "SaigaiTask/Class.js",' $f
		else
			echo "SaigaiTask.js に SaigaiTask/Class.js のロードは追加済み"
		fi


		f=$SAIGAITASK_HOME/WEB-INF/view/page/map/head.jsp
		echo "$f で SaigaiTaskJS5 をロードするように変更"
		sed -i "s#/SaigaiTaskJS/#/SaigaiTaskJS5/#g" $f
		allJavaScript | xargs sed -i "s#/SaigaiTaskJS/#/SaigaiTaskJS5/#g"

		f=$SAIGAITASK_HOME/WEB-INF/view/page/map/head.jsp
		echo "$f で proj4js, OpenLayers2 のロードを廃止"
		sed -i "/proj4js/d" $f
		sed -i "/OpenLayers/d" $f

		echo "SaigaiTask.Class"
		f=js/SaigaiTaskJS5/lib/SaigaiTask/Class.js
		if [ ! -e $f ]; then
			cat > $f <<EOF
SaigaiTask.Class = function(extendsClazz, clazz) {
    if(arguments.length==1) {
	clazz = extendsClazz;
	extendsClazz = null;
    }


    if(extendsClazz) {
	clazz.__proto__ = extendsClazz;
	clazz.prototype = Object.create( extendsClazz && extendsClazz.prototype );
    }

//    return function() {
//	clazz.initialize.apply(this, arguments);
//    };

    var C = clazz.initialize;
    if ( extendsClazz ) C.__proto__ = extendsClazz;
    C.prototype = Object.create( extendsClazz && extendsClazz.prototype );
    C.prototype.constructor = C;

    for(var property in clazz) {
	var value = clazz[property];
        if (value !== undefined) {
            C.prototype[property] = value;
        }	
    }

    C.prototype._super = function() {
	extendsClazz.prototype.constructor.apply(this, arguments);
	return this;
    }

    return C;
};
EOF
		fi
		f=js/SaigaiTaskJS5/lib/SaigaiTask.js
		grep "SaigaiTask/Class.js" $f
		if [ $? -eq 1 ]; then
			echo "SaigaiTask.js に SaigaiTask/Class.js のロードを追加"
			sed -i $'/SaigaiTask.Map.js/i\\\\               "SaigaiTask/Class.js",' $f
		else
			echo "SaigaiTask.js に SaigaiTask/Class.js のロードは追加済み"
		fi

		
		f=js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		insert_code='@requires SaigaiTask/Class.js'
		grep "$insert_code" $f || sed -i "/@class/i\\\\ * $insert_code" $f

		num=$(allJavaScript | xargs grep "OpenLayers.Class" | wc -l)
		if [ $num -gt 0 ]; then
			echo "TODO: OpenLayers.Class -> SaigaiTask.Class : $num"
			allJavaScript | xargs grep "OpenLayers.Class"
		fi
		num=$(allJavaScript | xargs grep "triggerEvent" | wc -l)
		if [ $num -gt 0 ]; then
			echo "TODO: events.triggerEvent -> dispatchEvent : $num"
			allJavaScript | xargs grep "triggerEvent"
		fi
		# とりあえず WMSLayer.js だけ。あとで *.js に変更する
		#f=$(find $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/ -name "WMSLayer.js")
		allJavaScript | xargs sed -i "s/events.triggerEvent(/dispatchEvent(/g"
		allJavaScript | xargs sed -i "s/OpenLayers.Class/SaigaiTask.Class/g"
		;;&

	all | format)
		echo "ol.format の変換"
		find $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/ -name "*.js" | xargs sed -i "s/OpenLayers.Format.KMLStyle/ol.format.Memo/g"
		find $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/ -name "*.js" | xargs sed -i "s/internalProjection: internalProjection/view: stmap.map.getView()/g"
		find $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/ -name "*.js" | xargs sed -i "s/OpenLayers.Format.GML/ol.format.GML/g"
		allJavaScript | xargs sed -i "s/OpenLayers.Geometry.fromWKT/new ol.format.WKT().readGeometry/g"
		allJavaScript | xargs sed -i "s/new OpenLayers.Format.WKT/new ol.format.WKT/g"
		allJavaScript | xargs sed -i "s/wktFormat.write(feature)/wktFormat.writeFeature(feature)/g"
		allJavaScript | xargs sed -i "s/wktFormat.read(wkt)/wktFormat.readFeature(wkt)/g"
		allJavaScript | xargs sed -i "s/wktFormat.read(result.wkt)/wktFormat.readFeature(result.wkt)/g"

		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		sed -i 's/wktFormat.writeFeature(feature);/wktFormat.writeFeature(feature.getGeometry() instanceof ol.geom.Circle ? (function(){feature.setGeometry(ol.geom.Polygon.fromCircle(feature.getGeometry())); return feature;})() : feature);/g' $f
		;;&

	all | control)
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		echo "ol.control の変換"
		find $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/ -name "*.js" | xargs sed -i "s/new OpenLayers.Control.CenterCursor()/new ol.control.CenterCursor()/g"
		sed -i "/centerCursorControl.moveCenter();/d" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		find $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/ -name "*.js" | xargs sed -i "s/new OpenLayers.Control.ScaleBar()/new ol.control.ScaleLine()/g"
		find $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/ -name "*.js" | xargs sed -i "s/new OpenLayers.Control.MousePosition({/new ol.control.MousePosition({projection: 'EPSG:4326', coordinateFormat: ol.coordinate.createStringXY(5),/g"
		sed -i "s/new SaigaiTask.Map.control.MousePosition60({/new ol.control.MousePosition({projection: 'EPSG:4326', coordinateFormat: ol.coordinate.toStringHDMS,/g" $f
		echo "Delete SaigaiTask.Map.control.MousePosition60"
		sed -i '/MousePosition60.js/d' $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask.js
		deleteFile $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/control/MousePosition60.js


		echo "ol.Map の変換"
		find $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/ -name "*.js" | xargs sed -i "s/OpenLayers.Map/ol.Map/g"
		allJavaScript | xargs sed -i "s/map.events.on/map.on/g"
		#echo $f | xargs sed -i "s/stmap.on/stmap.events.on/g"
		allJavaScript | xargs sed -i "s/layer.events.on/layer.on/g"
		#find $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/ -name "MapPanel.js" | xargs sed -i "s/map.on/map.events.on/g"
		allJavaScript | xargs sed -i "s/\.map\.on(/.map_on(/g"
		find $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/ -name "*.js" | xargs sed -i "s/setOptions/setProperties/g"

		echo "OpenLayers.Util.extend -> SaigaiTask.Map.extend"
		allJavaScript | xargs sed -i "s/OpenLayers.Util.extend/SaigaiTask.Map.copy/g"

		echo "TODO: OpenLayers.Geometry.Curve -> ???"
		echo "OpenLayers.Geometry.Point -> ol.geom.Point"
		allJavaScript | xargs sed -i "s/OpenLayers.Geometry.Point/ol.geom.Point/g"
		echo "OpenLayers.Geometry.Collection -> ol.geom.GeometryCollection"
		allJavaScript | xargs sed -i "s/OpenLayers.Geometry.Collection/ol.geom.GeometryCollection/g"
		echo "OpenLayers.Geometry.LinearRing -> ol.geom.LinearRing"
		allJavaScript | xargs sed -i "s/OpenLayers.Geometry.LinearRing/ol.geom.LinearRing/g"
		echo "OpenLayers.Geometry.LineString -> ol.geom.LineString"
		allJavaScript | xargs sed -i "s/OpenLayers.Geometry.LineString/ol.geom.LineString/g"
		echo "OpenLayers.Geometry.Polygon -> ol.geom.Polygon"
		allJavaScript | xargs sed -i "s/OpenLayers.Geometry.Polygon/ol.geom.Polygon/g"
		echo "OpenLayers.Geometry.MultiPoint -> ol.geom.Multipoint"
		allJavaScript | xargs sed -i "s/OpenLayers.Geometry.MultiPoint/ol.geom.Multipoint/g"
		echo "OpenLayers.Geometry.MultiLineString -> ol.geom.MultiLineString"
		allJavaScript | xargs sed -i "s/OpenLayers.Geometry.MultiLineString/ol.geom.MultiLineString/g"
		echo "OpenLayers.Geometry.MultiPolygon -> ol.geom.MultiPolygon"
		allJavaScript | xargs sed -i "s/OpenLayers.Geometry.MultiPolygon/ol.geom.MultiPolygon/g"

		echo "new SaigaiTask.Class(OpenLayers.Control -> new SaigaiTask.Class(ol.control.Control"
		allJavaScript | xargs sed -i "s/new SaigaiTask.Class(OpenLayers.Control/new SaigaiTask.Class(ol.control.Control/g"
		for f in $(find $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/control -name *.js); do

			insert_code="this._super"
			insert_on="initialize:"
			grep -n "$insert_code" $f
			if [ $? -eq 1 ];then
				echo "$insert_code を $insert_on の下に追加します"
				cat > code.txt <<EOF

		this._super({element:document.createElement("div")});

EOF
				sed -i "/$insert_on/a INSERT_CODE" $f
				sed -i "/INSERT_CODE/r code.txt" $f
				sed -i "/INSERT_CODE/d" $f
				rm -f code.txt
			fi

#			grep "this._super" $f > /dev/null 2>&1
#			if [ $? -eq 0 ] ; then
#				echo "this._super はすでに追加済みです"
#			else
#				sed -i "/initialize:/a \t\tthis._super({element:document.createElement(\"div\")});" $f
#				echo "this._super を追加しました"
#			fi

			sed -i "/initialize.apply/d" $f

			sed -i "s/new SaigaiTask.Class({/new SaigaiTask.Class(ol.control.Control, {/g" $f
		done

		echo "OpenLayers.Events は廃止"
		allJavaScript | xargs sed -i "/new OpenLayers.Events/d"
		allJavaScript | xargs sed -i "/events:/d"
		allJavaScript | xargs sed -i "/\.events.extensions/d"

		allJavaScript | xargs sed -i "s/map.getLonLatFromPixel(new OpenLayers.Pixel(\([^)]*\))/map.getCoordinateFromPixel([\1]/g"
		#./js/SaigaiTaskJS5/lib/SaigaiTask/Map/Layer/DrawLayer.js:57:        var lonlat = stmap.map.getLonLatFromPixel(new OpenLayers.Pixel(evt.xy.x, evt.xy.y));
		#./js/SaigaiTaskJS5/lib/SaigaiTask/Map/view/ContextMenu.js:37:        me.lonlat = stmap.map.getLonLatFromPixel(new OpenLayers.Pixel(xy.x, xy.y));
		#./js/SaigaiTaskJS5/lib/SaigaiTask/Map.js:780:                            var lb = this.map.getLonLatFromPixel(new OpenLayers.Pixel(evt.xy.x-this.clickBuffer, evt.xy.y+this.clickBuffer));
		#./js/SaigaiTaskJS5/lib/SaigaiTask/Map.js:781:                            var rt = this.map.getLonLatFromPixel(new OpenLayers.Pixel(evt.xy.x+this.clickBuffer, evt.xy.y-this.clickBuffer));
		echo "TODO:map.getLonLatFromPixel(xy)"
		#./js/saigaitask.disconnect.js:218:                var minXY = this.map.getLonLatFromPixel({
		#./js/saigaitask.disconnect.js:222:                var maxXY = this.map.getLonLatFromPixel({
		#./js/saigaitask.disconnect.js:234:                var center = this.map.getLonLatFromPixel(
		#./js/SaigaiTaskJS5/lib/SaigaiTask/Map.js:477:           var lonlat = me.map.getLonLatFromPixel(me.controls['mouseposition'].lastXy);

		echo "OpenLayers.Control.Navigation は不要なので削除"
		sed -i "/me.addControl(new OpenLayers.Control.Navigation({/d" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		sed -i "/zoomWheelEnabled: true,/d" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		sed -i "/handleRightClicks: true,/d" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		sed -i "/zoomBoxKeyMask: OpenLayers.Handler.MOD_ALT/d" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		sed -i "/}), me.getNavigationControlKey());/d" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		sed -i "/OpenLayers.Control.Navigation が内部で自動で登録する OpenLayers.Control.DragPan の/d" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		sed -i "/penLayers.Handler.Drag が mousedown, touchstart などのイベントでデフォルトでpropagation(伝播）しないようになっている。/d" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		sed -i "/タブレットなどのタッチ操作の場合に touchstart, touchend による擬似clickイベントがハンドラ順序によっては起動されない。/d" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		sed -i "/clickHandlerが OpenLayers.Handler.Drag よりも後になった場合でもイベントを伝播させるために stopDown を false (changed from Default:true) とする./d" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		sed -i "/他のところで OpenLayers.Handler.Drag を使用する場合は stopDown に注意すること/d" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		sed -i "/me.controls.navigation.dragPan.handler.stopDown = false;/d" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js

		echo "OpenLayers.Control.PanZoom は不要なので削除"
		sed -i "/var panZoom = new OpenLayers.Control.PanZoom();/d" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		sed -i "/SaigaiTask.Map.extendZoomWorld(panZoom);/d" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		sed -i "/me.addControl(panZoom,/d" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		;;&

	all | layer)
		echo layer
		echo "ol.layer の変換"
		# (base) [root@docker SaigaiTask.hardlink]# find js/SaigaiTaskJS5/lib/SaigaiTask/ -name "*.js" | xargs grep -H "OpenLayers.Layer.WMS"
		# js/SaigaiTaskJS5/lib/SaigaiTask/Map/Layer/WMSLayer.js:SaigaiTask.Map.Layer.WMSLayer = new OpenLayers.Class(OpenLayers.Layer.WMS, {
		# js/SaigaiTaskJS5/lib/SaigaiTask/Map/Layer/WMSLayer.js:          OpenLayers.Layer.WMS.prototype.initialize.apply(this, [name, url, params, options]);
		# js/SaigaiTaskJS5/lib/SaigaiTask/Map/Layer/WMSLayer.js:          var url = OpenLayers.Layer.WMS.prototype.getURL.call(this, bounds);
		find $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/ -name "*.js" | xargs sed -i "s/OpenLayers.Layer.WMS/ol.layer.Tile/g"
		find $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/ -name "*.js" | xargs sed -i "s/ol.layer.Tile.prototype.initialize/ol.layer.Tile.prototype.constructor/g"
		find $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/ -name "*.js" | xargs sed -i "s/OpenLayers.Layer.Vector/ol.layer.Vector/g"
		find $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/ -name "*.js" | xargs sed -i "s/setVisibility/setVisible/g"
		find $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/ -name "*.js" | xargs sed -i "s/getVisibility/getVisible/g"
		find $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/ -name "*.js" | xargs sed -i "s/instanceof OpenLayers.Layer/instanceof ol.layer.Base/g"

		echo "layer.redraw の変換"
		sed -i "s/this.redraw(true);/this.getSource().updateParams({_salt:new Date().getTime()});/g" js/SaigaiTaskJS5/lib/SaigaiTask/Map/Layer/WMSLayer.js

		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/Layer/WMSLayer.js
		echo $f
		insert_code="new ol.source.TileWMS"
		insert_on="WMSレイヤの初期化"
		grep -n "$insert_code" $f
		if [ $? -eq 1 ];then
			echo "$insert_code を $insert_on の下に追加します"
			cat > code.txt <<EOF
		var options = {
			source: new ol.source.TileWMS({
				url:url,
				params:params,
				ratio:1,
				serverType:'geoserver',
				transition:0,
				cacheSize:0,
				attributions: layerInfo.getAttribution()
			})
		};
EOF
			sed -i "/$insert_on/a INSERT_CODE" $f
			sed -i "/INSERT_CODE/r code.txt" $f
			sed -i "/INSERT_CODE/d" $f
			rm -f code.txt
		fi
		sed -i "s/\[name, url, params, options\]/[options]/g" $f
		sed -i '/attribution:/d' $f

		echo "clickHandler"
		find $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/ -name "*.js" | xargs sed -i "/clickHandler.activate/d"
		find $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/ -name "*.js" | xargs sed -i "/clickHandler.deactivate/d"
		;;&
		
	all | map)
		echo "SaigaiTask.Map"
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		sed -i "/CommonUtil.loadLibrary/d" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		grep "//this.init" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		if [ $? -eq 1 ];then
			sed -i "s#this.init#//this.init#g" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		fi
		grep "DUMMY_MAP" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		if [ $? -eq 1 ];then
			echo "DUMMY_MAPを追加します"
			sed -i "/this.init/a \/*DUMMY_MAP*\/this.map=new ol.Map({target:div, layers: [new ol.layer.Tile({source: new ol.source.OSM()})], view:new ol.View({center: [0, 0],zoom: 0})});" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		fi
		grep "SaigaiTask.Map.prototype" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		if [ $? -eq 0 ];then
			echo "TODO: SaigaiTask.Mapをクラス化してください：SaigaiTask.Map = new SaigaiTask.Class(ol.Object, {"
			sed -i "s/SaigaiTask.Map.prototype = {/SaigaiTask.Map = new SaigaiTask.Class(ol.Object, {/g" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
			lineNum=$(grep -n "^};" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js | cut -d ':'  -f1 | tail -n 1)
			sed -i "${lineNum} s/^};/});/g" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
			sed -i "s/init:/initialize:/g" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
			sed -i "s/me.map = new ol.Map(div, mapOptions);/\/*DUMMY_MAP*\/this.map=new ol.Map({target:div, layers: [new ol.layer.Tile({source: new ol.source.OSM()})], view:new ol.View({center: [0, 0],zoom: 0})});/g" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
			sed -i "/initialize:/a 		this._super();" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		fi
		sed -i "s/new ol.layer.Tile({source: new ol.source.OSM()})//g" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		sed -i "/return this.map.setBaseLayer(layer);/d" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		sed -i "s#this.map.setBaseLayer#this.setBaseLayer#g" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		sed -i "/new SaigaiTask.Map.Layer.LayerInfo/d" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		sed -i "s/baseLayerInfo.visibility = /baseLayerInfo.setVisibility/g" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		grep 'this.map.baseLayer = layer;' $f || sed -i '/layer.layerInfo.visibility = true;/a\\t\t\tthis.map.baseLayer = layer;' $f
		sed -i "s/me.map.addLayers/me.addLayers/g" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		#grep -e "[^/]*me.initHome();" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		#if [ $? -eq 0 ];then
		#    echo "me.initHomeをコメントアウトします"
		#    sed -i "s#me.initHome();#//me.initHome();#g" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		#fi
		#sed -i 's/"loadstart"/"preload"/g' $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		#sed -i 's/"loadend"/"rendercomplete"/g' $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		l1=$(grep -n "SaigaiTask.Map = function(div, options){" js/SaigaiTaskJS5/lib/SaigaiTask/Map.js | cut -d ":" -f1)
		l2=$(grep -n "SaigaiTask.Map = new SaigaiTask.Class" js/SaigaiTaskJS5/lib/SaigaiTask/Map.js | cut -d ":" -f1)
		if [ ! -z "$l1" ]; then
			if [ $l2 -gt $l1 ]; then
				echo "SaigaiTask.Map.paramなどの関数をファイル末尾に移動"
				sed -n "$l1,$(($l2 - 1)) p;" js/SaigaiTaskJS5/lib/SaigaiTask/Map.js > tmp.txt
				sed -i "$l1,$(($l2 - 1)) d;" js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
				cat tmp.txt >> js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
				rm -f tmp.txt
			fi
		fi
		deleteLineBetween "SaigaiTask.Map = function(div, options){" "^}" js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		grep -n "^[^A-z]*on: function" $f
		if [ $? -eq 1 ];then
			echo "Map.onをonMapClickの上に追加します"
			cat > code.txt <<EOF
	on: function(type, listener) {
		// Objectでも設定可能にする
		if(arguments.length==1) {
			var arg = arguments[0];
			if(typeof arg=="object") {
				for(var type in arg) {
					var listener = arg[type];
					ol.Observable.prototype.on.apply(this, [type, listener]);
				}
			}
		}
		else {
			ol.Observable.prototype.on.apply(this, [type, listener]);
		}
	},

EOF
			sed -i "/onMapClick:/i INSERT_CODE" $f
			sed -i "/INSERT_CODE/r code.txt" $f
			sed -i "/INSERT_CODE/d" $f
			rm -f code.txt
		fi
		grep -n "^[^A-z]*map_on: function" $f
		if [ $? -eq 1 ];then
			echo "Map.map_onをonMapClickの上に追加します"
			cat > code.txt <<EOF
	/* ol.Map.on でもObjectで設定可能にする */
	map_on: function(type, listener) {
		// Objectでも設定可能にする
		if(arguments.length==1) {
			var arg = arguments[0];
			if(typeof arg=="object") {
				for(var type in arg) {
					var listener = arg[type];
					ol.Map.prototype.on.apply(this.map, [type, listener]);
				}
			}
		}
		else {
			ol.Map.prototype.on.apply(this.map, [type, listener]);
		}
	},

EOF
			sed -i "/onMapClick:/i INSERT_CODE" $f
			sed -i "/INSERT_CODE/r code.txt" $f
			sed -i "/INSERT_CODE/d" $f
			rm -f code.txt
		fi
		echo "geocodeGoogle"
		sed -i 's/if(!!opt.CLASS_NAME)/if(!!(opt.CLASS_NAME=(opt instanceof ol.geom.Geometry ? "ol.geom.Point" : opt instanceof Array ? "Array": null)))/g' $f
		grep -n "case \"Array\"" $f
		if [ $? -eq 1 ];then
			echo "case \"Array\" を case \"\[lon, lat\]\" の上に追加します"
			cat > code.txt <<EOF
				case "Array":
					var coord = opt;
					var lat = coord[1];
					var lng = coord[0];
					option.latLng = new google.maps.LatLng(lat, lng);
					break;
EOF
			sed -i "/case \"\[lon, lat\]\":/i INSERT_CODE" $f
			sed -i "/INSERT_CODE/r code.txt" $f
			sed -i "/INSERT_CODE/d" $f
			rm -f code.txt
		fi
		echo "zoomToExtent"
		sed -i "s/if(this.map.baseLayer)/if(this.map.getLayers().getLength()!=0)/g" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		sed -i "s/closest/nearest/g" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		sed -i "s/this.map.zoomToExtent(bounds,nearest)/this.map.getView().fit(bounds, {nearest:nearest})/g" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		sed -i 's/OpenLayers option/ol.Map option/g' $f
		sed -i 's/OpenLayersラッパー/ol.Mapラッパー/g' $f
		insert_code="getControl:"
		insert_on="getNavigationControlKey:"
		grep -n "$insert_code" $f
		if [ $? -eq 1 ];then
			echo "$insert_code を $insert_on の下に追加します"
			cat > code.txt <<EOF

	getControl: function(controlClass) {
		var me = this;
		var control = null;
		me.map.getControls().forEach(function(_control){
			if(_control instanceof controlClass) {
				control = _control;
			}
		});
		return control;
	},

	getInteraction: function(interactionClass) {
		var me = this;
		var interaction = null;
		me.map.getInteractions().forEach(function(_interaction){
			if(_interaction instanceof interactionClass) {
				interaction = _interaction;
			}
		});
		return interaction;
	},

	getDoubleClickZoomInteraction: function() {
		var me = this;
		if(!me.interactions) me.interactions = {};
		var key = "doubleClickZoom";
		var interactionClass = ol.interaction.DoubleClickZoom;
		if(!me.interactions[key]) {
			me.interactions[key] = me.getInteraction(interactionClass);
		}
		return me.interactions[key];
	},
EOF
			sed -i "/$insert_on/i INSERT_CODE" $f
			sed -i "/INSERT_CODE/r code.txt" $f
			sed -i "/INSERT_CODE/d" $f
			rm -f code.txt
		fi
		;;&

	all | layerinfo)
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/Layer/LayerInfo.js
		echo "$f"
		echo "LayerInfo.setVisibility"
		grep  "setVisibility:" $f
		if [ $? -eq 1 ];then
			echo "LayerInfo.setVisibilityを追加します"
			cat > code.txt <<EOF
	setVisibility: function(visibility) {
	    this.visibility = visibility;
	    var layer = this.getLayer();
	    if(!!layer) layer.setVisible(visibility);
	},

EOF
			sed -i "/CLASS_NAME/i INSERT_CODE" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/Layer/LayerInfo.js
			sed -i "/INSERT_CODE/r code.txt" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/Layer/LayerInfo.js
			sed -i "/INSERT_CODE/d" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/Layer/LayerInfo.js
			rm -f code.txt
		fi
		sed -i 's/OpenLayers.Layerを取得します./ol.Layerを取得します./g' $f
		sed -i '/地図が表示されていない状態で/d' $f
		sed -i '/OpenLayers.Tileにlayerが渡らず/d' $f
		grep  "getAttribution:" $f
		if [ $? -eq 1 ];then
			echo "LayerInfo.getAttributionを追加します"
			cat > code.txt <<EOF
	getAttribution: function() {
		if(!!this.attribution) {
			return this.attribution;
		}
		if(this.parent!=null) {
			return this.parent.getAttribution();
		}
		return null;
	},

EOF
			sed -i "/CLASS_NAME/i INSERT_CODE" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/Layer/LayerInfo.js
			sed -i "/INSERT_CODE/r code.txt" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/Layer/LayerInfo.js
			sed -i "/INSERT_CODE/d" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/Layer/LayerInfo.js
			rm -f code.txt
		fi
		;;&

	
	all | projection)
		echo "new OpenLayers.Projection( -> ol.proj.get("
		allJavaScript | xargs sed -i "s/new OpenLayers.Projection(/ol.proj.get(/g"
		echo "map.getProjectionObject() -> map.getView().getProjection()"
		allJavaScript | xargs sed -i "s/getProjectionObject()/getView().getProjection()/g"
		allJavaScript | xargs sed -i "s/bounds.clone().transform(/ol.proj.transformExtent(bounds, /g"

		echo ".map.getCenter() -> .map.getView().getCenter()"
		f=$(find ./js/SaigaiTaskJS5/lib/ -name "*.js")
		f=$(allJavaScript)
		echo $f | xargs sed -i "s/\.map\.getCenter()/.map.getView().getCenter()/g"
		echo $f | xargs sed -i "s/center\.transform(/ol.proj.transform(center, /g"
		echo $f | xargs sed -i "s/olmap\.getCenter()/olmap.getView().getCenter()/g"
		sed -i 's/if(center==null)/if(center==null || isNaN(center[0]) || isNaN(center[1]))/g' $f

		echo "return this.map.setCenter(lonlat, zoomLevel); -> return this.map.setCenter(lonlat, zoomLevel);"
		echo $(find ./js/SaigaiTaskJS5/lib/ -name "*.js") | xargs sed -i "s/return this.map.setCenter(lonlat, zoomLevel);/this.map.getView().setCenter(lonlat); this.map.getView().setZoom(zoomLevel); return;/g"
		allJavaScript | xargs sed -i 's/; this.map.getView().setZoom(zoomLevel);/; if(!!zoomLevel)this.map.getView().setZoom(zoomLevel);/g' $f
		echo "me.map.setCenter(lonlat, 15); -> me.map.getView().setCenter(lonlat); me.map.getView().setZoom(15);"
		echo $(find ./js/SaigaiTaskJS5/lib/ -name "*.js") | xargs sed -i "s/me.map.setCenter(lonlat, 15);/me.map.getView().setCenter(lonlat); me.map.getView().setZoom(15);/g"


		echo ".map.getZoom() -> .map.getView().getZoom()"
		#echo $(find ./js/SaigaiTaskJS5/lib/ -name "*.js") | xargs sed -i "s/\.map\.getZoom()/.map.getView().getZoom()/g"
		allJavaScript | xargs sed -i "s/\.map\.getZoom()/.map.getView().getZoom()/g"

		echo "new OpenLayers.LonLat(lon, lat) -> [lon, lat]"
		#sed -i "s#new OpenLayers.LonLat((lb.lon+rt.lon)/2, (lb.lat+rt.lat)/2)#[(lb.lon+rt.lon)/2, (lb.lat+rt.lat)/2]#g" $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		echo $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js | xargs sed -i "s/new OpenLayers.LonLat(\(.*\))/[\1]/g"
		echo $SAIGAITASK_HOME/js/saigaitask.page.map.js | xargs sed -i "s/new OpenLayers.LonLat(Number(lon), Number(lat));/[Number(lon), Number(lat)];/g"
		allJavaScript | xargs sed -i "s/new OpenLayers.LonLat(\([^)]*\))/[\1]/g"
		allJavaScript | xargs sed -i "s/OpenLayers.LonLat/[lon, lat]/g"

		echo "lonlat.transform(proj1, proj2) -> ol.proj.transform(lonlat, proj1, proj2)"
		allJavaScript | xargs sed -i "s/lonlat.transform(\([^)]*\))/ol.proj.transform(lonlat, \1)/g"

		echo "new OpenLayers.Bounds(l, b, r, t) -> [l, b, r, t]"
		echo $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/view/PrintPreviewWindow.js | xargs sed -i "s/new OpenLayers.Bounds(\(.*\))/[\1]/g"
		allJavaScript | xargs sed -i "s/new OpenLayers.Bounds(\([^)]*\))/[\1]/g"
		allJavaScript | xargs sed -i "s/OpenLayers.Bounds/[l, b, r, t]/g"

		allJavaScript | xargs sed -i "s/point.x/point.getCoordinates()[0]/g"
		allJavaScript | xargs sed -i "s/point.y/point.getCoordinates()[1]/g"

		echo "center.lon -> center[0]"
		allJavaScript | xargs sed -i "s/center.lon/center[0]/g"
		echo "center.lat -> center[1]"
		allJavaScript | xargs sed -i "s/center.lat/center[1]/g"
		echo "marker.lonlat.lon"
		allJavaScript | xargs sed -i "s/marker.lonlat.lon/marker.getGeometry().getCoordinates()[0]/g"
		echo "marker.lonlat.lat"
		allJavaScript | xargs sed -i "s/marker.lonlat.lat/marker.getGeometry().getCoordinates()[1]/g"
		echo "marker.lonlat"
		allJavaScript | xargs sed -i "s/marker.lonlat/marker.getGeometry()/g"
		echo ".lon[; ,+-] -> [0]"
		allJavaScript | xargs sed -i "s/\.lon\([; ,+-]\)/[0]\1/g"
		echo ".lat[; ,+-] -> [1]"
		allJavaScript | xargs sed -i "s/\.lat\([; ,+-]\)/[1]\1/g"
		echo ".lat] -> [1]]"
		allJavaScript | xargs sed -i "s/\.lat]/[1]]/g"
		echo ".lon) -> [0])"
		allJavaScript | xargs sed -i "s/\.lon)/[0])/g"
		echo ".lat) -> [1])"
		allJavaScript | xargs sed -i "s/\.lat)/[1])/g"
		echo 'lonlat\["lon"\] -> lonlat[0]'
		allJavaScript | xargs sed -i 's/lonlat\["lon"\]/lonlat[0]/g'
		echo 'lonlat\["lat"\] -> lonlat[1]'
		allJavaScript | xargs sed -i 's/lonlat\["lat"\]/lonlat[1]/g'
		echo "center.clone()"
		allJavaScript | xargs sed -i "s/center.clone()/center/g"

		echo "evt.xy.x -> evt.coordinate[0]"
		allJavaScript | xargs sed -i "s/evt.xy.x/evt.coordinate[0]/g"
		echo "evt.xy.y -> evt.coordinate[1]"
		allJavaScript | xargs sed -i "s/evt.xy.y/evt.coordinate[1]/g"

		echo "restrictedExtent"
		allJavaScript | xargs sed -i "s/\[-20037508.34,-20037508.34,20037508.34,20037508.34\].transform(/ol.proj.transformExtent(\[-20037508.34,-20037508.34,20037508.34,20037508.34\],/g"
		allJavaScript | xargs sed -i "s/restrictedExtent.clone().transform(/ol.proj.transformExtent(restrictedExtent, /g"
		allJavaScript | xargs sed -i "s/restrictedExtent:/extent:/g"
		allJavaScript | xargs sed -i "s/me.map.setProperties({extent:/me.map.getView().options_.extent =/g"
		allJavaScript | xargs sed -i "s/restrictedExtent, degProj, ol.proj.get(\"EPSG:\"+ecommap.epsg))});/restrictedExtent, degProj, ol.proj.get(\"EPSG:\"+ecommap.epsg)); me.map.getView().applyOptions_(me.map.getView().options_);/g"

		echo "Extent.left -> Extent[0]"
		allJavaScript | xargs sed -i "s/Extent.left/Extent[0]/g"
		echo "Extent.bottom -> Extent[1]"
		allJavaScript | xargs sed -i "s/Extent.bottom/Extent[1]/g"
		echo "Extent.right -> Extent[2]"
		allJavaScript | xargs sed -i "s/Extent.right/Extent[2]/g"
		echo "Extent.top -> Extent[3]"
		allJavaScript | xargs sed -i "s/Extent.top/Extent[3]/g"

		echo "bounds.left -> bounds[0]"
		allJavaScript | xargs sed -i "s/bounds.left/bounds[0]/g"
		echo "bounds.bottom -> bounds[1]"
		allJavaScript | xargs sed -i "s/bounds.bottom/bounds[1]/g"
		echo "bounds.right -> bounds[2]"
		allJavaScript | xargs sed -i "s/bounds.right/bounds[2]/g"
		echo "bounds.top -> bounds[3]"
		allJavaScript | xargs sed -i "s/bounds.top/bounds[3]/g"

		echo "bbox.left -> bbox[0]"
		allJavaScript | xargs sed -i "s/bbox.left/bbox[0]/g"
		echo "bbox.bottom -> bbox[1]"
		allJavaScript | xargs sed -i "s/bbox.bottom/bbox[1]/g"
		echo "bbox.right -> bbox[2]"
		allJavaScript | xargs sed -i "s/bbox.right/bbox[2]/g"
		echo "bbox.top -> bbox[3]"
		allJavaScript | xargs sed -i "s/bbox.top/bbox[3]/g"

		echo "position.left -> position[0]"
		allJavaScript | xargs sed -i "s/position.left/position[0]/g"
		echo "position.bottom -> position[1]"
		allJavaScript | xargs sed -i "s/position.bottom/position[1]/g"
		echo "position.right -> position[2]"
		allJavaScript | xargs sed -i "s/position.right/position[2]/g"
		echo "position.top -> position[3]"
		allJavaScript | xargs sed -i "s/position.top/position[3]/g"

		echo "OpenLayers.Style -> ol.style.Style"
		allJavaScript | xargs sed -i "s/OpenLayers.Style/ol.style.Style/g"
		allJavaScript | xargs sed -i "s/ol.style.StyleMap/ol.style.Style/g"
		allJavaScript | xargs sed -i "s/layer.styleMap.styles\['default'\].defaultStyle/layer.getStyle()/g"
		allJavaScript | xargs sed -i 's/externalGraphic: \(.*\)("editingIconURL")/image: new ol.style.Icon({src: \1("editingIconURL"), size:[19,32], anchor:[0.5,1]})/g'
		;;&

	all | osmlayer)
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/Layer/OSMLayer.js
		echo $f
		sed -i 's/new SaigaiTask.Class(OpenLayers.Layer.OSM/new SaigaiTask.Class(ol.layer.Tile/g' $f
		sed -i 's/OpenLayers.Layer.OSM.prototype.initialize.*/this._super({source: new ol.source.OSM()});/g' $f
		;;&

	all | googlelayer)
		echo "SaigaiTask/Map/Layer/GoogleLayer.js"
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/Layer/GoogleLayer.js
		sed -i 's/SaigaiTask.Class(OpenLayers.Layer.Google/SaigaiTask.Class(olgm.layer.Google/g' $f
		sed -i 's/options.type/options.mapTypeId/g' $f
		sed -i 's/OpenLayers.Layer.Google.prototype.initialize.apply(this, \[name, options\]);/this._super(options);/g' $f
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		insert_code="this.olGM.activate();"
		insert_on="this.baseLayer\[layerInfo.layerId\] = layer;"
		grep -n "$insert_code" $f
		if [ $? -eq 1 ];then
			echo "$insert_code を $insert_on の下に追加します"
			cat > code.txt <<EOF

		// Googleレイヤがある場合、olgmを有効化
		if(layerInfo.type==SaigaiTask.Map.Layer.Type.GOOGLE && !this.olGM) {
			this.olGM = new olgm.OLGoogleMaps({map:this.map});
			this.olGM.activate();
		}
EOF
			sed -i "/$insert_on/a INSERT_CODE" $f
			sed -i "/INSERT_CODE/r code.txt" $f
			sed -i "/INSERT_CODE/d" $f
			rm -f code.txt
		fi

		f=$SAIGAITASK_HOME/WEB-INF/view/page/map/head.jsp
		sed -i 's/指定したものがない場合は一番近いージョンとなる/指定したものがない場合も最新バージョンとなる.メジャーバージョンだけの場合は一番古いバージョンになる/g' $f
		sed -i 's#15/11/18 support version: 3.21.12, 3.22.12a, 3.23.0#19/06/27 support version: 3.36#g' $f
		sed -i 's#3\.23#3.36#g' $f
		;;&

	all | kmllayer)
		echo "SaigaiTask/Map/Layer/KMLLayer.js"
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/Layer/KMLLayer.js
		echo initialize
		sed -i 's/ol.layer.Vector.prototype.initialize.apply(this, \[layerInfo.name, options\]);/this._super(options);/g' $f
		grep -n "source:" $f || sed -i '/visibility: layerInfo.visibility,/i \\t\t\tsource: new ol.source.Vector({attributions: layerInfo.getAttribution()}),' $f
		sed -i 's/visibility: layerInfo.visibility,/visibility: layerInfo.visibility/g' $f
		sed -i '/attribution:/d' $f
		echo loadKMLFeature
		grep -n "feature.getGeometry().transform" $f || sed -i "/var feature = features\[i\];/a \\\t\t\t\t\tif(!!feature.getGeometry()) feature.getGeometry().transform('EPSG:4326', map.map.getView().getProjection());" $f
		sed -i 's/kmlFormat.read(/kmlFormat.readFeatures(/g' $f
		# ol.format.Memoの場合、descriptionはJSON文字列が必須.
		# 普通のKMLの場合、descriptionはただのテキストの場合もあるのでKMLLayerは ol.format.KMLを使う
		sed -i 's/me.kmlFormat = new ol.format.Memo({/me.kmlFormat = new ol.format.KML({/g' $f
		sed -i 's/kmlLayer.redraw()/kmlLayer.getSource().refresh()/g' $f
		sed -i 's/events\.on/events_on/g' $f
		insert_code="events_on:"
		insert_on="loadKMLFeature:"
		grep -n "$insert_code" $f
		if [ $? -eq 1 ];then
			echo "$insert_code を $insert_on の上に追加します"
			cat > code.txt <<EOF
	/* ol.layer.Vector.on でもObjectで設定可能にする */
	events_on: function(type, listener) {
		// Objectでも設定可能にする
		if(arguments.length==1) {
			var arg = arguments[0];
			if(typeof arg=="object") {
				for(var type in arg) {
					var listener = arg[type];
					ol.layer.Vector.prototype.on.apply(this, [type, listener]);
				}
			}
		}
		else {
			ol.layer.Vector.prototype.on.apply(this, [type, listener]);
		}
	},

EOF
			sed -i "/$insert_on/i INSERT_CODE" $f
			sed -i "/INSERT_CODE/r code.txt" $f
			sed -i "/INSERT_CODE/d" $f
			rm -f code.txt
		fi
		sed -i 's/me\.visibility/me.getVisible()/g' $f
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		#sed -i '/KMLLayer は OpenLayers.Control.SelectFeature に追加するため、addLayerの必要なし/d' $f
		#sed -i 's/layer.CLASS_NAME!="SaigaiTask.Map.Layer.KMLLayer"/true/g' $f
		insert_code="new SaigaiTask.Map.view.KMLPopup"
		insert_on="検索対象のレイヤIDを取得"
		grep -n "$insert_code" $f
		if [ $? -eq 1 ];then
			echo "$insert_code を $insert_on の上に追加します"
			cat > code.txt <<EOF
		// KMLポップアップ
		var kmlLayerInfos = this.ecommaps[0].getLayerInfosByTypes([SaigaiTask.Map.Layer.Type.KML]);
		for(var idx in kmlLayerInfos) {
			var kmlLayerInfo = kmlLayerInfos[idx];
			if(!kmlLayerInfo.searchable) continue;
			var kmlLayer = kmlLayerInfo.getLayer();
			if(!kmlLayer.getVisible()) continue;
			var coord = ol.proj.transform(center, 'EPSG:4326', me.map.getView().getProjection());
			var kmlFeatures = kmlLayer.getSource().getFeaturesAtCoordinate(coord);
			if(0<kmlFeatures.length) {
				var kmlPopup = new SaigaiTask.Map.view.KMLPopup(me);
				kmlPopup.show(kmlFeatures[0], kmlLayerInfo);
				break;
			}
		}

EOF
			sed -i "/$insert_on/i INSERT_CODE" $f
			sed -i "/INSERT_CODE/r code.txt" $f
			sed -i "/INSERT_CODE/d" $f
			rm -f code.txt
		fi
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/view/KMLPopup.js
		sed -i 's/feature.getGeometry().getBounds().getCenterLonLat().clone();/ol.extent.getCenter(feature.getGeometry().getExtent());/g' $f
		allJavaScript | xargs sed -i 's/feature.attributes.name/feature.get("name")/g'
		allJavaScript | xargs sed -i 's/feature.attributes.description/feature.get("description")/g'
		allJavaScript | xargs sed -i 's/feature.attributes\[key\]/feature.get(key)/g'
		grep -n "panelWidth: panel.width," $f || sed -i '/items: \[panel\],/i \\t\t\t\tpanelWidth: panel.width,' $f
		sed -i 's/epsg!=4326) ol.proj.transform(lonlat/epsg!=4326) lonlat = ol.proj.transform(lonlat/g' $f
		echo "kmlSelectControl は不要なので削除"
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/Layer/DrawLayer.js
		sed -i "/kmlSelect/d" $f
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/Layer/KMLLayer.js
		sed -i "/@type {OpenLayers.Control.SelectFeature}/d" $f
		sed -i "/kmlSelectControl: null,/d" $f
		sed -i '/me.kmlSelectControl = stmap.controls\["kmlSelectControl"\];/d' $f
		sed -i "/me.kmlSelectControl.unselectAll();/d" $f
		sed -i "/クリック可能なら SelectControl に追加/,/}/d" $f
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		deleteLineBetween "KMLなどのベクタレイヤの地物のクリック用" "addControl(kmlSelectControl" $f
		sed -i "/KMLなどのベクタレイヤの地物のクリック用/,/addControl(kmlSelectControl/d" $f
		#sed -i "/SelectFeature の clickFeature が呼ばれた場合/,/^		}$/d" $f
		deleteLineBetween "SelectFeature の clickFeature が呼ばれた場合" "^		}" $f
		sed -i "/地図ポップアップ無効時にKMLのポップアップも無効にする/d" $f
		sed -i "/var kmlSelectControl = this.controls.kmlSelectControl;/d" $f
		sed -i "/if(kmlSelectControl.active) {/,/}/d" $f
		sed -i "/clickHandler の後に kmlSelectControl を有効にしないと/d" $f
		sed -i "/KMLフィーチャクリックとclickHandlerの両方のイベントが発生するので注意/d" $f
		sed -i "/KMLSelectControlがすでに有効になっている場合は一旦無効にして再度有効化する/d" $f
		sed -i "/if(kmlSelectControl.active) {/,/}/d" $f
		sed -i "/kmlSelectControl.activate();/d" $f
		sed -i "/addInteraction(kmlSelectControl);/d" $f
		;;&

	all | xyzlayer)
		echo "SaigaiTask/Map/Layer/XYZLayer.js"
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/Layer/XYZLayer.js
		sed -i 's/new SaigaiTask.Class(OpenLayers.Layer.XYZZoom, {/new SaigaiTask.Class(ol.layer.Tile, {/g' $f
		sed -i '/var options/,/};/d' $f
		sed -i '/options.maxZoomLevel/d' $f
		sed -i 's#OpenLayers.Layer.XYZZoom.prototype.initialize.apply.*#INSERT_CODE#g' $f
		grep -n "INSERT_CODE" $f
		if [ $? -eq 0 ];then
			cat > code.txt <<EOF
		this._super({
			source: new ol.source.XYZ({
				url: layerInfo.wmsURL.replace(/\${/g, "{"),
				attributions: layerInfo.getAttribution()
			}),
			maxZoom:18
		});
EOF
			sed -i "/INSERT_CODE/r code.txt" $f
			sed -i "/INSERT_CODE/d" $f
			rm -f code.txt
		fi
		;;&

	all | webtislayer)
		echo "SaigaiTask/Map/Layer/WebtisLayer.js"
		cat > $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/Layer/WebtisLayer.js <<EOF
/**
 * WEBTIS Layer (電子国土)
 * 標準的なXYZ座標系の地理院タイルと呼ばれる仕様ができた.
 * @ requires ol.layer.Tile
 * @requires SaigaiTask/Map/Layer.js
 * @requires SaigaiTask/Map/Layer/Type.js
 */
SaigaiTask.Map.Layer.WebtisLayer = new SaigaiTask.Class(ol.layer.Tile, {
	layerInfo:null,
	initialize: function(layerInfo) {
		layerInfo.layer = this;
		this.layerInfo = layerInfo;
		this._super({source: new ol.source.GSI({type:layerInfo.featuretypeId})});
	}
});

SaigaiTask.Map.Layer.WebtisLayer.type = SaigaiTask.Map.Layer.Type.WEBTIS;
EOF

		echo "SaigaiTask/Map/view/HeaderToolbar.js"
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/view/HeaderToolbar.js
		sed -i 's/map.events.register("loadendecommap", map,/map.on("loadendecommap",/g' $f

		echo "SaigaiTask/Map/view/LegendPanel.js"
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/view/LegendPanel.js
		sed -i 's/.dispatchEvent("legendinitialize", {/.dispatchEvent({ type: "legendinitialize",/g' $f
		allJavaScript | xargs sed -i 's/.dispatchEvent("\([^"]*\)", {/.dispatchEvent({ type: "\1",/g'
		;;&

	all | tilecachelayer)
		echo tilecachelayer
		echo "eコミマップはTileCacheLayerの処理がコメントアウトされ、WMSレイヤ扱いになっている。"
		echo "TileCacheLayerは削除して、WMSLayerを使うようにする"
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/Layer/TileCacheLayer.js
		deleteFile $f
		sed -i '/TileCacheLayer.js/d' $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask.js
		;;&

	all | vectorlayer)
		echo vectorlayer
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/VectorLayer.js
		echo "SaigaiTask/Map/VectorLayer.js は未使用なので削除"
		deleteFile $f
		sed -i '/VectorLayer.js/d' $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask.js
		;;&

	all | pagemap)
		echo "saigaitask.page.map.js"
		f=$SAIGAITASK_HOME/js/saigaitask.page.map.js
		grep  "rendercomplete" $f
		if [ $? -eq 1 ];then
			echo "rendercompleteを追加します"
			cat > code.txt <<'EOF'
	map.map.once("rendercomplete", function() {
		$('#content').unmask();
	});
EOF
			sed -i "/map.map_on/i INSERT_CODE" $f
			sed -i "/INSERT_CODE/r code.txt" $f
			sed -i "/INSERT_CODE/d" $f
			rm -f code.txt
		fi
		grep "ズームボタンをズームバーに変更する." $f
		if [ $? -eq 0 ];then
			sed -i "/ズームボタンをズームバーに変更する./i DELETE_BEGIN" $f
			sed -i "/ eコミマップ情報を初期化/i DELETE_END" $f
			deleteLineBetween "DELETE_BEGIN" "DELETE_END" $f
		fi
		sed -i 's/OpenLayersのイベントハンドラ/ol.Mapのイベントハンドラ/g' $f

		echo "OpenLayers.Feature.Vector -> ol.Feature ※引数が変わったので要調整"
		allJavaScript | xargs sed -i 's/OpenLayers.Feature.Vector/ol.Feature/g'

		echo "OpenLayers.Projection -> ol.proj.Projection"
		allJavaScript | xargs sed -i "s/OpenLayers.Projection/ol.proj.Projection/g"

		echo "map.getResolutionForZoom -> map.getView().getResolutionForZoom"
		allJavaScript | xargs sed -i "s/map.getResolutionForZoom/map.getView().getResolutionForZoom/g"

		echo ".map.zoomTo -> .map.getView().setZoom"
		allJavaScript | xargs sed -i "s/\.map.zoomTo/.map.getView().setZoom/g"

		echo "\"zoomend\" -> \"moveend\""
		allJavaScript | xargs sed -i "s/\"zoomend\"/\"moveend\"/g"
		echo "\"move\": -> \"moveend\":"
		allJavaScript | xargs sed -i "s/\"move\":/\"moveend\":/g"

		f=$SAIGAITASK_HOME/js/saigaitask.page.map.js
		pattern="ズーム時にパラメータに保存する"
		grep -B 1 "$pattern" $f | grep "moveend"
		if [ $? -eq 0 ]; then
			l1=$(grep -n "$pattern" $f | cut -d ":" -f1)
			sed -i "$(( $l1 - 2 )),$(( $l1 - 1)) d;" $f
		fi
		sed -i 's/changelayer/rendercomplete/g' $f
		;;&

	all | singleclick)
		echo singleclick
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		echo $f | xargs sed -i "s/lb\.transform(/lb=ol.proj.transform(lb, /g"
		echo $f | xargs sed -i "s/rt\.transform(/rt=ol.proj.transform(rt, /g"
		echo $f | xargs sed -i "s/this.map.displayProjection/ol.proj.get(\"EPSG:4326\")/g"
		sed -i 's/me.dispatchEvent(me.EventType.clicksearch, args);/args.type=me.EventType.clicksearch; me.dispatchEvent(args);/g' $f
		sed -i 's/this.map.getCoordinateFromPixel//g' $f
		sed -i 's/var lb = \(.*\)coordinate\[1\]+\(.*\)/var lb = \1coordinate[1]-\2/g' $f
		sed -i 's/var rt = \(.*\)coordinate\[1\]-\(.*\)/var rt = \1coordinate[1]+\2/g' $f
		echo $f | xargs sed -i "s/-this.clickBuffer/-(this.clickBuffer*me.map.getView().getResolution())/g"
		echo $f | xargs sed -i "s/+this.clickBuffer/+(this.clickBuffer*me.map.getView().getResolution())/g"
		grep  "me.clickHandler = function(evt) {" $f
		if [ $? -eq 1 ];then
			echo "me.clickHandler = function(evt) {を追加します"
			cat > code.txt <<'EOF'
		me.clickHandler = function(evt) {
			me.onMapClick(evt);
		}
		me.map_on('singleclick', me.clickHandler);
		me.clickHandler_active = true;
EOF
			sed -i "/WFSProxyの初期化/i INSERT_CODE" $f
			sed -i "/INSERT_CODE/r code.txt" $f
			sed -i "/INSERT_CODE/d" $f
			rm -f code.txt
		fi
		insert_code='if(!this.clickHandler_active) return;'
		insert_on="onMapClick:"
		grep -n "$insert_code" $f
		if [ $? -eq 1 ];then
			echo "$insert_code を $insert_on の下に追加します"
			cat > code.txt <<EOF
		if(!this.clickHandler_active) return;

EOF
			sed -i "/$insert_on/a INSERT_CODE" $f
			sed -i "/INSERT_CODE/r code.txt" $f
			sed -i "/INSERT_CODE/d" $f
			rm -f code.txt
		fi
		;;&

	all | popup)
		echo "popup"
		allJavaScript | xargs sed -i "s/popupLonLat.transform(/ol.proj.transform(popupLonLat, /g"
		allJavaScript | xargs sed -i 's/popup.show()/$(popup.getElement()).show()/g'
		allJavaScript | xargs sed -i 's/popup.hide()/$(popup.getElement()).hide()/g'
		allJavaScript | xargs sed -i 's/map.removePopup(/map.removeOverlay(/g'
		allJavaScript | xargs sed -i '/popup.setSize(/d'
		deleteLineBetween "new OpenLayers.Popup.FramedCloud" '$(popup.getElement()).hide();' js/SaigaiTaskJS5/lib/SaigaiTask/Map/view/Popup.js
		grep -n "new ol.Overlay({" $f
		if [ $? -eq 1 ];then
			echo "new ol.Overlay を追加します"
			cat > code.txt <<'EOF'
		var popup = me.popup = new ol.Overlay({
			element: $("<div id='"+popupId+"'></div>").get(0),
			autoPan: true,
			autoPanAnimation: { duration: 250  }
		});
		olmap.addOverlay(popup);
		popup.setPosition(popupLonLat);
EOF
			sed -i "/popupLonLat = ol.proj.transform/a INSERT_CODE" $f
			sed -i "/INSERT_CODE/r code.txt" $f
			sed -i "/INSERT_CODE/d" $f
			rm -f code.txt
		fi
		grep -n "// onmouseup を上書き" $f
		if [ $? -eq 0 ];then
			echo "TODO:// onmouseup を上書き を削除すること"
		fi
		sed -i '/OpenLayers.Size/d' $f
		sed -i 's/OpenLayersのポップアップ/ol5のポップアップ/g' $f
		sed -i 's/@type {OpenLayers.Popup}/@type {ol.Overlay}/g' $f
		echo popup.panIntoView はずれるのでやめる
		sed -i 's/[^\/]popup.panIntoView();/	\/\/popup.panIntoView();/g' $f
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/control/PopupManager.js
		sed -i "s/OpenLayers.Popup/ol.Overlay/g" $f
		;;&

	all | contextmenu)
		echo "contextmenu"
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/view/ContextMenu.js
		sed -i 's/var xy = evt.getMousePosition(e);/var xy = {x:e.clientX, y:e.clientY};/g' $f
		sed -i 's/lonlat = lonlat.clone().transform(/lonlat = ol.proj.transform(lonlat, /g' $f
		;;&

	all | arcgislayer)
		echo "ArcGIS93Rest"
		allJavaScript | xargs sed -i '/redraw(true)/d'
		#allJavaScript | xargs sed -i "s/OpenLayers.Layer.ArcGIS93Rest.prototype.initialize.apply(this, \[{source: new ol.source.TileWMS({url:url, params:params, ratio:1, serverType:'geoserver', transition:0, cacheSize:0})}\]);/me._super({source: new ol.source.ImageArcGISRest({ratio:1, params:tb_parseQuery(url.split(\"\\\?\")[1]), url: url.replace('\/export','').split(\"\\\?\")[0]})});/g"
		allJavaScript | xargs sed -i 's/OpenLayers.Layer.ArcGIS93Rest/ol.layer.Image/g'
		allJavaScript | xargs sed -i "s/ol.layer.Image.prototype.initialize.apply(this, \[name, url, params, options\]);/me._super({source: new ol.source.ImageArcGISRest({ratio:1, params:tb_parseQuery(url.split(\"\\\?\")[1]), url: url.replace('\/export','').split(\"\\\?\")[0]})});/g"
		;;&

	all | control)
		echo "control.activate()"
		allJavaScript | xargs sed -i "s/\([^ \t]*\)\.activate()/me.stmap.map.addInteraction(\1)/g"
		allJavaScript | xargs sed -i "s#addInteraction(//drawLayer#addInteraction(drawLayer#g"
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		sed -i "s/me.stmap.map.addInteraction(this.olGM);/this.olGM.activate();/g" $f
		allJavaScript | xargs sed -i 's/control.active;/control.getActive();/g'
		echo "control.deactivate()"
		allJavaScript | xargs sed -i "s/\([^ \t]*\)\.deactivate()/me.stmap.map.removeInteraction(\1)/g"
		;;&

	
	all | drawlayer)
		echo "DrawLayer"
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/Layer/DrawLayer.js
		allJavaScript | xargs sed -i "s/.styleMap.styles\['default'\].defaultStyle = \([^ ;]*\)/.setStyle(\1)/g"
		allJavaScript | xargs sed -i "s/return style;/return style instanceof ol.style.Style ? style : new ol.style.Style(style);/g"
		sed -i 's/"Draw Layer"/{source: new ol.source.Vector()}/g' $f
		sed -i 's/drawControl.drawFeature(geometry)/this.layer.getSource().addFeature(new ol.Feature({geometry:geometry}));/g' $f
		sed -i 's/layer.destroy()/layer.dispose()/g' $f
		sed -i 's/ol.geom.Point(lon,lat)/ol.geom.Point([lon,lat])/g' $f
		sed -i 's/me.stmap.map.removeInteraction(\(.*\)\.singlePointMoveClickHandler)/me.stmap.map.un("singleclick", \1.singlePointMoveClickHandler.callbacks.click)/g' $f
		sed -i 's/stmap.map.getCoordinateFromPixel(\[evt.coordinate\[0\], evt.coordinate\[1\]\]);/evt.coordinate/g' $f
		grep -n "^[^A-z]*layer_source_on: function" $f
		if [ $? -eq 1 ];then
			echo "DrawLayer.layer_source_onをinitDrawの上に追加します"
			cat > code.txt <<EOF
	/* ol.source.Source.on でもObjectで設定可能にする */
	layer_source_on: function(type, listener) {
		// Objectでも設定可能にする
		if(arguments.length==1) {
			var arg = arguments[0];
			if(typeof arg=="object") {
				for(var type in arg) {
					var listener = arg[type];
					this.layer.getSource().on(type, listener);
				}
			}
		}
		else {
			this.layer.getSource().on(type, listener);
		}
	},

EOF
			sed -i "/initDraw:/i INSERT_CODE" $f
			sed -i "/INSERT_CODE/r code.txt" $f
			sed -i "/INSERT_CODE/d" $f
			rm -f code.txt
		fi
		sed -i 's/layer.on/me.layer_source_on/g' $f
		sed -i 's/"featureadded"/"addfeature"/g' $f
		sed -i 's/featureremoved/removefeature/g' $f
		sed -i 's/featuremodified/changefeature/g' $f
		sed -i 's/feature.move(lonlat)/feature.getGeometry().setCoordinates([lonlat[0], lonlat[1]])/g' $f
		sed -i '/fillColor: "#FFFFFF"/,/fillOpacity: 0.4/c\\t\t\tfill: new ol.style.Fill({color:[255,255,255,0.4]}),' $f
		sed -i '/strokeColor:/,/strokeDashstyle:/c\\t\t\tstroke: new ol.style.Stroke({color:"#0000FF", width:2}),' $f
		sed -i '/fontSize:/,/labelAlign:/c\\t\t\ttext: new ol.style.Text({font:"bold 16px Helvetica", offsetX:0, offsetY:0, padding:[2,2,2,2], textAlign:"left", textBaseline:"top"}),' $f
		sed -i '/graphicWidth:/,/graphicOpacity:/c\\t\t\tzIndex:null' $f
		sed -i 's/zIndex:null/zIndex_:null/g' $f
		sed -i 's/getGeometry().CLASS_NAME/getGeometry().getType()/g' $f
		sed -i 's/geometry.CLASS_NAME/geometry.getType()/g' $f
		sed -i 's/case "ol.geom.\(.*\)":/case "\1":/g' $f
		sed -i "s/modifyStyleMap.styles.default.defaultStyle/layer.getStyle()/g" $f
		sed -i "s/new SaigaiTask.Class(SaigaiTask.Map.Layer.DrawLayerSelectDrag, {/new SaigaiTask.Class(SaigaiTask.Map.Layer.Memo, {/g" $f
		sed -i "s#SaigaiTask/Map/Layer/DrawLayerSelectDrag.js#SaigaiTask/Map/Layer/Memo.js#g" $f
		sed -i 's/layer.getStyle() = me.getDrawControlStyle();/layer.setStyle(me.getDrawControlStyle());/g' $f
		sed -i '/style = {};/d' $f
		sed -i 's/Ext.apply(style, me.layer.getStyle());/style = me.layer.getStyle(); style.setImage(null);/g' $f
		#sed -i 's/me.userStyle = {};/me.userStyle = new ol.style.Style()/g' $f
		insert_code="this._super(me.layer);"
		insert_on="me.userStyle = {};"
		grep -n "$insert_code" $f
		if [ $? -eq 1 ];then
			echo "$insert_code を $insert_on の下に追加します"
			cat > code.txt <<EOF

		this._super(me.layer);
EOF
			sed -i "/$insert_on/a INSERT_CODE" $f
			sed -i "/INSERT_CODE/r code.txt" $f
			sed -i "/INSERT_CODE/d" $f
			rm -f code.txt
		fi
		
		echo "drawControls active";
		sed -i 's/return control.getActive();/return $.inArray(control, this.stmap.map.getControls())!=-1 \&\& control.getActive();/g' $f
		sed -i 's/me.controls = {};/me.controls = drawControls;/g' $f
		sed -i '/me.addControl(control, key);/d' $f
		insert_code="選択コントロール解除の場合に選択状態をクリア"
		insert_on="return me.stmap.map.removeInteraction(control);"
		grep -n "$insert_code" $f
		if [ $? -eq 1 ];then
			echo "$insert_code を $insert_on の上に追加します"
			cat > code.txt <<EOF
			// 選択コントロール解除の場合に選択状態をクリア
			if(control==me.controls.selectFeature
			   || control==me.controls.selectDragFeature
			   //|| control==me.controls.selectDragFeatureBox
			  ) {
				me.clearFeatureSelection();
			}
EOF
			sed -i "/$insert_on/i INSERT_CODE" $f
			sed -i "/INSERT_CODE/r code.txt" $f
			sed -i "/INSERT_CODE/d" $f
			rm -f code.txt
		fi
		grep 'control.set("active", activation);' $f || sed -i '/if(activation)return me.stmap.map.addInteraction(control);/i\\t\tcontrol.set("active", activation); \/\/ control.setActive(activation) だと、選択Boxの選択状態がクリアされてしまう' $f
		sed -i '/cloneTextFeature: function(feature) {/,/	},/d' $f

		echo "drawControls"
		sed -i 's/text: new OpenLayers.Control.DrawFeature(layer, OpenLayers.Handler.Point, {/text: new ol.interaction.Draw({source:layer.getSource(), type:"Point", stopClick:true})/g' $f
		sed -i '/featureAdded:function/,/})/c\\t\t\t\t.on("drawend", function(e){ me._startTextEdit(e.feature); }).target,' $f
		sed -i 's/point:   new OpenLayers.Control.DrawFeature(layer,OpenLayers.Handler.Point),/point: new ol.interaction.Draw({source:layer.getSource(), type:"Point", stopClick:true}),/g' $f
		sed -i 's/line:    new OpenLayers.Control.DrawFeature(layer,OpenLayers.Handler.Path),/line: new ol.interaction.Draw({source:layer.getSource(), type:"LineString", stopClick:true}),/g' $f
		sed -i 's/freeline:    new OpenLayers.Control.DrawFeature(layer,OpenLayers.Handler.Path, {/freeline: new ol.interaction.Draw({source:layer.getSource(), type:"LineString", freehand:true, stopClick:true/g' $f
		sed -i '/handlerOptions: {$/,/}/d' $f
		sed -i 's/polygon: new OpenLayers.Control.DrawFeature(layer,OpenLayers.Handler.Polygon),/polygon: new ol.interaction.Draw({source:layer.getSource(), type:"Polygon", stopClick:true}),/g' $f
		sed -i 's/circle: new OpenLayers.Control.DrawFeature(layer,OpenLayers.Handler.RegularPolygon, {/circle: new ol.interaction.Draw({source:layer.getSource(), type:"Circle", stopClick:true/g' $f
		sed -i '/handlerOptions: {sides: 40}/,/^				}/d' $f
		sed -i '/callbacks: {/,/^				}/d' $f
		sed -i 's/box:     new OpenLayers.Control.DrawFeature(layer,OpenLayers.Handler.RegularPolygon, {/box: new ol.interaction.Draw({source:layer.getSource(), type:"Circle", geometryFunction:ol.interaction.Draw.createBox, stopClick:true,/g' $f
		sed -i '/handlerOptions: {$/,/}/d' $f
		sed -i 's/modifyFeature: new OpenLayers.Control.ModifyFeature(layer),/modifyFeature: new ol.interaction.Modify({source:layer.getSource()}),/g' $f
		sed -i 's#selectFeature: new OpenLayers.Control.SelectFeature(layer),#selectFeature: new ol.interaction.Transform({layers:[layer], translateFeature:true, addCondition:function(e){ return e.originalEvent.shiftKey; } }), /* ol-ext */#g' $f
		sed -i 's#selectDragFeature: new OpenLayers.Control.SelectDragFeature(layer, {#selectDragFeature: new ol.interaction.Transform({layers:[layer], translateFeature:true, addCondition:function(e){ return e.originalEvent.shiftKey; }})  /* ol-ext */#g' $f
		sed -i '/onSelect:function/d' $f
		sed -i '/onUnselect:function/d' $f
		sed -i '/onDblClick:function/d' $f
		sed -i '/onKeyDown:function/d' $f
		sed -i '/\/\/onStart:function/d' $f
		sed -i '/onStart: function/,/},/d' $f
		sed -i '/onDrag:function/d' $f
		sed -i '/onComplete:function(pixel){/,/},/d' $f
		sed -i 's#selectDragFeatureBox: new OpenLayers.Control.SelectDragFeature(layer, {#selectDragFeatureBox: new ol.interaction.DragBox({layers:[layer]}) //SELECTは有効にしたまま#g' $f
		sed -i "s/clickout.*})/.on(\"boxend\", function(e){ me.selectBoxFeature(e, this.getGeometry().getExtent()); me.changeEditControl('SELECT'); }).target \/\/選択後SELECTに戻す/g" $f
		sed -i '/clickout/,/})/c\\t\t\t\t.on("dblclick", function(e){ me.checkTextEdit(e.feature, e); }).target' $f
		grep '.on("translatestart"' $f || sed -i '/.on("dblclick"/a\\t\t\t\t.on("translatestart", function(e){ me.handleTransform(e); }).target' $f
		grep '.on("translateend"'   $f || sed -i '/.on("translatestart"/a\\t\t\t\t.on("translateend", function(e){ me.handleTransform(e); }).target' $f
		grep '.on("rotatestart"' $f || sed -i '/.on("translateend"/a\\t\t\t\t.on("rotatestart", function(e){ me.handleTransform(e); }).target' $f
		grep '.on("rotateend"'   $f || sed -i '/.on("rotatestart"/a\\t\t\t\t.on("rotateend", function(e){ me.handleTransform(e); }).target' $f
		grep '.on("scalestart"' $f || sed -i '/.on("rotateend"/a\\t\t\t\t.on("scalestart", function(e){ me.handleTransform(e); }).target' $f
		grep '.on("scaleend"'   $f || sed -i '/.on("scalestart"/a\\t\t\t\t.on("scaleend", function(e){ me.handleTransform(e); }).target,' $f
		sed -i 's#dragFeature: new OpenLayers.Control.DragFeature(layer, {#dragFeature: new ol.interaction.Transform({layers:[layer], translateFeature:true, addCondition:function(e){ return e.originalEvent.shiftKey; } /* ol-ext */#g' $f
		sed -i '/onComplete: function(feature,pixel){/,/^				}/d' $f
		echo "Delete virtualStyle"
		sed -i '/フィーチャ編集コントローラ設定/d' $f
		sed -i '/virtualStyle/d' $f
		sed -i '/テキストメモ用の選択ボタンの初期化/d' $f
		sed -i '/DrawLayerSelectDrag.prototype.initialize/d' $f
		sed -i 's/this.layer.getStyle() = style;/this.layer.setStyle(style);/g' $f
		sed -i '/フィーチャ編集モード/d' $f
		sed -i '/control.mode = OpenLayers.Control.ModifyFeature.RESHAPE;/d' $f
		sed -i '/フィーチャがあれば選択状態にする/d' $f
		sed -i '/if(0<me.layer.getSource().getFeatures().length) {/,/}/d' $f
		sed -i 's/@param {OpenLayers.Feature}/@param {ol.Overlay}/g' $f

		echo "addfeature setStyle"
		sed -i 's/if(!f.style) {/if(!f.getStyle()) {/g' $f
		sed -i 's/f.style = new Object();/me.historyControl.ignoreSave = true; f.setStyle(me.layer.getStyle().clone()); me.historyControl.ignoreSave = false;/g' $f
		sed -i '/var style = me.layer.getStyle();/,/}/d' $f
		sed -i '/マウスカーソルをポインタにする/d' $f
		sed -i '/f.style.cursor="pointer";/d' $f
		
		echo "userStyle"
		sed -i 's/Ext.apply(style, me.userStyle);/me.applyUserStyle(style);/g' $f
		insert_code="applyUserStyle:"
		insert_on="getDrawLayerFeatureByIndex:"
		grep -n "$insert_code" $f
		if [ $? -eq 1 ];then
			echo "$insert_code を $insert_on の上に追加します"
			cat > code.txt <<EOF

	applyUserStyle: function(style) {
		return this.applyStyle(style, this.userStyle);
	},
	applyFeatureStyle: function(feature, applyStyle) {
		var me = this;
		var style = feature.getStyle();
		if(typeof style=="function") style = me.getFeatureStyle(feature);
		return me.applyStyle(style, applyStyle);
	},
	applyStyle: function(style, applyStyle) {
		var me = this;
		if(!applyStyle) return;
		if("strokeColor" in applyStyle) {
			style.getStroke().setColor(applyStyle.strokeColor);
		}
		if("strokeWidth" in applyStyle) {
			if(applyStyle.strokeWidth==0) {
				style.getStroke().setWidth(0.0001);
			}
			else style.getStroke().setWidth(applyStyle.strokeWidth);
		}
		if("fillColor" in applyStyle) {
			var pre = style.getFill().getColor();
			var rgba = me.toRGBA(applyStyle.fillColor, pre.length>3?pre[3]:null);
			style.getFill().setColor(rgba);
		}
		if("fillOpacity" in applyStyle) {
			var color = style.getFill().getColor();
			color[3] = applyStyle.fillOpacity;
			style.getFill().setColor(rgba);
		}
		if("fontColor" in applyStyle) {
			style.getText().getFill().setColor(applyStyle.fontColor);
		}
		if("fontSize" in applyStyle) {
			var font = this.FONTTYPE+" "+applyStyle.fontSize+"px "+this.FONTFAMILY;
			style.getText().setFont(font);
		}
		return style;
	},

EOF
			sed -i "/$insert_on/i INSERT_CODE" $f
			sed -i "/INSERT_CODE/r code.txt" $f
			sed -i "/INSERT_CODE/d" $f
			rm -f code.txt
		fi
		insert_code="setSelectedFeatureStyle:"
		insert_on="getDrawLayerFeatureByIndex:"
		grep -n "$insert_code" $f
		if [ $? -eq 1 ];then
			echo "$insert_code を $insert_on の上に追加します"
			cat > code.txt <<EOF

	setSelectedFeatureStyle: function(changeStyleFunc) {
		var me = this;
		var memoLayer = me.memoLayer;
		var features = me.controls.SELECT.getFeatures();
		for (var i=0; i<features.length; i++) {
			var f = features[i];
			var beforeFeature = me.cloneTextFeature(f);
			changeStyleFunc(f);
			me.layer.getSource().refresh();
	        me.layer.getSource().dispatchEvent({
				type: "changefeature",
	        	feature: f,
	        	afterFeature: me.cloneTextFeature(f),
	        	beforeFeature: beforeFeature
	        });
		}
	},

EOF
			sed -i "/$insert_on/i INSERT_CODE" $f
			sed -i "/INSERT_CODE/r code.txt" $f
			sed -i "/INSERT_CODE/d" $f
			rm -f code.txt
		fi
		sed -i 's/コントローラをOpenLayersに追加する/コントローラをol.Mapに追加する/g' $f
		sed -i 's/@param {OpenLayers.Control} control コントローラ/@param {ol.control.Control} control コントローラ/g' $f
		echo DrawLayer.drawFeatureByGeometry
		sed -i '/OpenLayers.Geometry.Multi/,/^		}/c INSERT_CODE' $f
		grep 'INSERT_CODE' $f
		if [ $? -eq 0 ];then
			cat > code.txt <<EOF
		var isMulti = geometry.getType().indexOf("Multi")==0;
		if(isMulti) {
			var geoms = geometry["get"+geometry.getType().replace("Multi","")+"s"]();
			for(var idx in geoms) {
				me.drawFeatureByGeometry(geoms[idx]);
			}
		}
EOF
			sed -i "/INSERT_CODE/r code.txt" $f
			sed -i "/INSERT_CODE/d" $f
			rm -f code.txt
		fi

		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/Layer/DrawLayerSelectDrag.js
		sed -i "s/new OpenLayers.Layer.Markers('memoSelect')/new ol.layer.Vector({source:new ol.source.Vector()})/g" $f
		deleteFile $f
		#sed -i '/DrawLayerSelectDrag.js/d' $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask.js
		sed -i 's/DrawLayerSelectDrag.js/Memo.js/g' $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask.js
		echo "DrawToolbar"
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/view/DrawToolbar.js
		deleteLineBetween 'control.events.register("deactivate", null, function() {' '});' $f
		sed -i 's/control.events.register("activate", null, function() {/control.on("change:active", function() {/g' $f
		sed -i 's/button.toggle(true);/button.toggle(control.getActive());/g' $f
		sed -i 's/<drawLayer/<me.drawLayer/g' $f
		sed -i 's/drawControl.events.register("featureadded", map, onFeatureAdded);/me.drawLayer.layer_source_on("addfeature", onFeatureAdded);/g' $f
		sed -i 's/drawControl.events.unregister("featureadded", map, onFeatureAdded);/me.drawLayer.layer.getSource().un("addfeature", onFeatureAdded);/g' $f
		sed -i 's/.layer.styleMap.styles.default.defaultStyle.strokeWidth;/.layer.getStyle().getStroke().getWidth();/g' $f
		sed -i "s/drawLayer.modifyStyleMap.styles\['default'\].defaultStyle.fillOpacity/drawLayer.layer.getStyle().getFill().getColor()[3]/g" $f
		sed -i 's/polygon.components/polygon.getLinearRings()/g' $f
		sed -i 's/line.components/line.getCoordinates()/g' $f
		sed -i 's/getCoordinates()\[0\].clone()/getCoordinates()[0]/g' $f
		sed -i 's/getCoordinates()\[1\].clone()/getCoordinates()[1]/g' $f
		sed -i 's/Point\.x/Point[0]/g' $f
		sed -i 's/Point\.y/Point[1]/g' $f
		sed -i 's/line1.equals(line2)/JSON.stringify(line1.getCoordinates())==JSON.stringify(line2.getCoordinates())/g' $f
		sed -i 's/me.drawLayer.layer.styleMap.styles.default.defaultStyle.fontSize/(function(){div=$("<div>");div.css("font",me.drawLayer.layer.getStyle().getText().getFont());return Number.parseInt(div.css("font-size"))})()/g' $f
		sed -i 's#southPoint.equals(line.getCoordinates()#JSON.stringify(southPoint)==JSON.stringify(line.getCoordinates()#g' $f
		sed -i 's#northPoint.equals(line.getCoordinates()#JSON.stringify(northPoint)==JSON.stringify(line.getCoordinates()#g' $f
		echo "描画時のスタイルを変更　は一旦削除"
		sed -i "s#me.drawLayer.layer.styleMap.styles\['temporary'\]#//drawLayer.layer.styleMap.styles['temporary']#g" $f
		#sed -i 's/getStyle().strokeColor = "#"+color;/getStyle().getStroke().setColor("#"+color);/g' $f
		#sed -i '/getStyle().strokeColor = "#"+color;/d' $f
		sed -i 's/layer.getStyle().strokeColor = "#"+color;/defaultStyle.getStroke().setColor("#"+color);/g' $f
		#sed -i 's/getStyle().strokeWidth = strokeWidth;/getStyle().getStroke().setWidth(strokeWidth);/g' $f
		#sed -i '/getStyle().strokeWidth = strokeWidth;/d' $f
		sed -i 's/layer.getStyle().strokeWidth = strokeWidth;/defaultStyle.getStroke().setWidth(strokeWidth);/g' $f
		#sed -i 's/me.drawLayer.layer.getStyle().fontSize = fontSize;/me.drawLayer.setFontSize(fontSize);/g' $f
		sed -i '/me.drawLayer.layer.getStyle().fontSize = fontSize;/d' $f
		#sed -i 's/me.drawLayer.layer.getStyle().fontColor = "#"+color;/me.drawLayer.setFontColor("#"+color);/g' $f
		sed -i '/me.drawLayer.layer.getStyle().fontColor = "#"+color;/d' $f
		#sed -i 's/me.drawLayer.layer.getStyle().fillColor = "#"+color;/me.drawLayer.setFillColor("#"+color);/g' $f
		sed -i '/me.drawLayer.layer.getStyle().fillColor = "#"+color;/d' $f
		#sed -i 's/me.drawLayer.layer.getStyle().fillOpacity= opacity;/me.drawLayer.setFillOpacity(opacity);/g' $f
		sed -i '/me.drawLayer.layer.getStyle().fillOpacity= opacity;/d' $f
		sed -i 's/me.drawLayer.layer.selectedFeatures.length/me.drawLayer.controls.SELECT.getFeatures().length/g' $f
		echo "setSelectedFeatureStyle(changestylefunc)"
		#sed -i 's/f.style.strokeColor = "#"+color;/f.getStyle().getStroke().setColor("#"+color);/g' $f
		#sed -i 's/f.style.strokeColor = "#"+color;/me.drawLayer.setDrawColor("#"+color);/g' $f
		sed -i 's/f.style.strokeColor = "#"+color;/me.drawLayer.applyFeatureStyle(f, {strokeColor: "#"+color});/g' $f
		#sed -i 's/f.style.strokeWidth = strokeWidth;/f.getStyle().getStroke().setWidth(strokeWidth);/g' $f
		#sed -i 's/f.style.strokeWidth = strokeWidth;/me.drawLayer.setLineWidth(strokeWidth);/g' $f
		sed -i 's/f.style.strokeWidth = strokeWidth;/me.drawLayer.applyFeatureStyle(f, {strokeWidth: strokeWidth});/g' $f
		#sed -i 's/f.style.fontColor = "#"+color;/var styleFunc = f.getStyle(); var baseStyle = styleFunc(f)[0]; baseStyle.getText().getFill().setColor("#"+color);/g' $f
		sed -i 's/f.style.fontColor = "#"+color;/me.drawLayer.setFontColor("#"+color);/g' $f
		#sed -i 's/f.style.fontSize = fontSize;/var styleFunc = f.getStyle(); var baseStyle = styleFunc(f)[0]; baseStyle.getText().setFont(me.drawLayer.FONTTYPE+" "+size+"px "+me.drawLayer.FONTFAMILY);/g' $f
		sed -i 's/f.style.fontSize = fontSize;/me.drawLayer.setFontSize(fontSize);/g' $f
		sed -i '/me.drawLayer.setLabelBackground(f)/d' $f
		sed -i 's/f.style.fillColor = "#"+color;/me.drawLayer.setFillColor("#"+color);/g' $f
		sed -i 's/f.style.fillOpacity = opacity;/me.drawLayer.setFillOpacity(opacity);/g' $f
		echo intersectButton
		sed -i 's/geometry.CLASS_NAME.split(".")\[2\]/geometry.getType()/g' $f
		sed -i 's/features.geometry/features.getGeometry()/g' $f
		sed -i 's/geometry = feature.getGeometry();/geometry = feature.getGeometry();/g' $f
		sed -i 's/wkt = null;/wkt = me.map.getWKT(feature);/g' $f
		sed -i '/features.getGeometry().transform/d' $f
		sed -i '/wktFormat.writeFeature/d' $f
		echo mergeFeatures
		grep 'feature.getGeometry().appendPoint(features\[i\].getGeometry());' $f
		if [ $? -eq 1 ]; then
			sed -i '/if (geomType.match(\/\^MULTI\/)) {/,/^		} else {/c INSERT_CODE' $f
			grep 'INSERT_CODE' $f
			cat > code.txt <<EOF
		if (geomType.match(/^MULTI/)) {
			switch(geomType) {
			case "MULTIPOINT" :
				feature = new ol.Feature(new ol.geom.MultiPoint([]));
				for (var i=0; i<features.length; i++) {
					feature.getGeometry().appendPoint(features[i].getGeometry());
				}
				break;
			case "MULTILINESTRING" :
				feature = new ol.Feature(new ol.geom.MultiLineString([]));
				for (var i=0; i<features.length; i++) {
					feature.getGeometry().appendLineString(features[i].getGeometry());
				}
				break;
			case "MULTIPOLYGON" :
				feature = new ol.Feature(new ol.geom.MultiPolygon([]));
				for (var i=0; i<features.length; i++) {
					feature.getGeometry().appendPolygon(features[i].getGeometry());
				}
				break;
			}
		
			feature.fid = features[0].fid;
			feature.layer = features[0].layer;
		} else {
EOF
			sed -i "/INSERT_CODE/r code.txt" $f
			sed -i "/INSERT_CODE/d" $f
			rm -f code.txt
		fi
		echo convertPseudoGeometry
		echo  ポリゴンレイヤでの擬似ポイントに変換
		sed -i 's/layer.projection/map.map.getView().getProjection()/g' $f
		sed -i 's/p\.y/p.getCoordinates()[1]/g' $f
		sed -i 's/northPoint\[1\] = \(.*\);/northPoint.setCoordinates($.extend(northPoint.getCoordinates(), {1:\1}))/g' $f
		sed -i 's/southPoint\[1\] = \(.*\);/southPoint.setCoordinates($.extend(southPoint.getCoordinates(), {1:\1}))/g' $f
		sed -i 's/\[southPoint, northPoint, northPoint, southPoint\]/[southPoint.getCoordinates(), northPoint.getCoordinates(), northPoint.getCoordinates(), southPoint.getCoordinates()]/g' $f
		sed -i 's/new ol.geom.Polygon(\[ring\])/new ol.geom.Polygon([ring.getCoordinates()])/g' $f
		echo ポリゴンレイヤでの擬似ラインに変換
		#sed -i '/var points = /d' $f
		#sed -i 's/new ol.geom.LinearRing(points)/geometry/g' $f
		sed -i 's/geometry.components/geometry.getCoordinates()/g' $f
		echo ポリゴンレイヤでの擬似サークルに変換
		insert_code="var polygon = ol.geom.Polygon.fromCircle(geometry);"
		insert_on="Polygon が擬似ポイントなら元に戻す"
		grep -n "$insert_code" $f
		if [ $? -eq 1 ];then
			echo "$insert_code を $insert_on の上に追加します"
			cat > code.txt <<EOF
			// ポリゴンレイヤでの擬似サークルに変換
			else if(geometry.getType()=="Circle") {
				var polygon = ol.geom.Polygon.fromCircle(geometry);
				return polygon;
			}
EOF
			sed -i "/$insert_on/i INSERT_CODE" $f
			sed -i "/INSERT_CODE/r code.txt" $f
			sed -i "/INSERT_CODE/d" $f
			rm -f code.txt
		fi
		echo Polygon が擬似ポイントなら元に戻す
		sed -i 's/northPoint.transform(map/ol.proj.transform(northPoint, map/g' $f
		sed -i 's/southPoint.transform(map/ol.proj.transform(southPoint, map/g' $f
		sed -i 's/var line = geometry.getCoordinates()\[0\];/var line = geometry.getLinearRings()[0];/g' $f
		sed -i 's/southPoint.clone();/new ol.geom.Point(southPoint);/g' $f
		echo getDrawFeature
		sed -i 's/feature.getGeometry() = pseudoGeom;/feature.setGeometry(pseudoGeom);/g' $f
		echo selectDragFeatureButton
		sed -i '/Delete selected features by DELETE key/d' $f
		sed -i 's/To select more than one, press Ctrl key./※複数選択するにはShiftキーを押してください。/g' $f
		sed -i '/Move selected features by arrow keys./d' $f

		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/view/ContentsFormWindow.js
		sed -i 's/var stmap = option.stmap/var stmap = me.stmap = option.stmap/g' $f
		sed -i "s/me.stmap.map.addInteraction(drawLayer.singlePointMoveClickHandler);/me.stmap.map.on('singleclick', drawLayer.singlePointMoveClickHandler.callbacks.click);/g" $f
		sed -i 's/geometry.components/geometry["get"+geometry.getType().replace("Multi","")+"s"]()/g' $f
		#sed -i 's/dragFeature: true,/dragFeature: false,/g' $f
		#grep 'selectDragFeature:' $f || sed -i '/dragFeature:/a\\t\t\tselectDragFeature: true,' $f
		#grep 'removeSelectedFeature:' $f || sed -i '/removeFeature:/i\\t\t\tremoveSelectedFeature: true,' $f

		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/view/ContentsFormPanel.js
		#sed -i 's/stmap.dispatchEvent(stmap.EventType.successcontentssubmit, {/jQuery.extend(new Event(stmap.EventType.successcontentssubmit), {/g' $f
		sed -i 's/stmap.dispatchEvent(stmap.EventType.successcontentssubmit, {/stmap.dispatchEvent({type: stmap.EventType.successcontentssubmit,/g' $f

		echo "layer.features -> layer.getSource().getFeatures()"
		allJavaScript | xargs sed -i "s/layer.features/layer.getSource().getFeatures()/g"
		echo "feature.geometry -> feature.getGeometry()"
		allJavaScript | xargs sed -i "s/feature.geometry/feature.getGeometry()/g"
		echo ".removeAllFeatures() -> .getSource().clear()"
		#allJavaScript | xargs sed -i "s/.removeAllFeatures();/.getSource().clear(); me.drawLayer.clearFeatureSelection();/g"
		allJavaScript | xargs sed -i "s/.removeAllFeatures();/.getSource().clear();/g"
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/view/DrawToolbar.js		
		sed -i 's/me.drawLayer.layer.getSource().clear();/var drawLayer = me.drawLayer; drawLayer.layer.getSource().clear(); drawLayer.clearFeatureSelection();/g' $f
		echo "geomety.centroid() -> ol.extend.getCenter(geometry.getExtent())"
		allJavaScript | xargs sed -i 's/\([^ ]*\)\.getCentroid()/ol.extent.getCenter(\1.getExtent())/g'


		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/Layer/Memo.js
		cat > $f <<"EOF"
/**
 * 描画レイヤ（地物選択関係）
 * @see ecommap : webapps/map/map/widgets/memo/memo.js
 * @requires SaigaiTask/Map/Layer.js
 */
SaigaiTask.Map.Layer.Memo = new SaigaiTask.Class({

	/** 追加時の形状ID 点 */
	POINT : 10,
	/** 追加時の形状ID 線 */
	LINESTRING : 20,
	/** 追加時の形状ID 面 */
	POLYGON : 30,
	/** 追加時の形状ID 文字 */
	TEXT : 40,
	/** 追加時の形状ID 画像 */
	PHOTO : 60,
	/** 追加時の形状ID フォルダ（未使用） */
	GROUP : 100,

	initialize: function(memoLayer) {
		var me = this;
		var stmap = me.stmap;
		var eMap = this.eMap = {
			map: this.stmap.map,
			//getLabelSize: Open Layers.Format.KMLStyleUtil.getLabelSize,
			isFocus: this.stmap.isFocus,
			memoFormat: new ol.format.Memo({ extractStyles: true, view: this.stmap.map.getView() }),
			memoLayer: memoLayer
		};
		this.controls.SELECT = this.controls.selectDragFeature;

		//<span class="ja">初期化</span><span class="en">Initialization</span>
		this.memoFormat = eMap.memoFormat;
		this.FONTTYPE = "bold";
		this.FONTSIZE = 14;
		this.FONTFAMILY = "Helvetica";

		var self = this;

		//<span class="ja">メモレイヤを格納 地図にはonload.jsで追加済み</span><span class="en">Save memo layer    Already inserted onload.js to map</span>
		this.memoLayer = this.eMap.memoLayer;

		//<span class="ja">選択用レイヤ</span><span class="en">Layer for selection</span>
		//this.memoSelectLayer = new Open Layers.Layer.Markers('memoSelect');
		//this.stmap.map.addLayer(this.memoSelectLayer);
		//this.selectIcon = new Open Layers.Icon(stmap.icon.getURL("pointnodeIconURL"), new Open Layers.Size(9,9), new Open Layers.Pixel(-5,-5));

		var source = this.memoLayer.getSource();
		//ジオメトリがないFeatureは削除する
		source.on("addfeature", function(e){ if (!e.feature.getGeometry()) source.removeFeature(feature); });

		this.defaultStyle = new ol.style.Style({
			fill: new ol.style.Fill({color:[255,255,255,0.4]}),
			stroke: new ol.style.Stroke({color:"#0000FF", width:2}),
			image: new ol.style.Icon({src:stmap.icon.getURL("editingIconURL"), size:[19,32], anchor:[0.5,1]}),
			text: new ol.style.Text({font:this.FONTTYPE+" "+this.FONTSIZE+"px "+this.FONTFAMILY, offsetX:0, offsetY:0, padding:[2,2,2,2], textAlign:"left", textBaseline:"top"})
		});
		this.memoLayer.setStyle(this.defaultStyle);

		//<span class="ja">初期状態の色設定 ボタンの色も変更される</span><span class="en">Set color for initialization    Also change the buttons' color</span>
		//this.setFontColor("#0000FF");
		//this.setDrawColor("#0000FF");
		//this.setFillColor("#FFFFFF");
		//this.setIcon('widgets/memo/icons/pin01.png',31,48,-15,-48);
		//this.setFontSize(14);

		var selectDragFeature = me.controls.selectDragFeature;
		selectDragFeature.on(
			"deactivate", function() {
				// 選択を無効にしたら、選択マーカをクリアする
				me.clearFeatureSelection();
			}
		);
		// 地図を移動・拡縮したら、テキスト編集を終了する
		stmap.map.on(
			"moveend", function() {
				if(selectDragFeature.active) {
					$(".memo_text_div textarea").blur();
				}
			}
		);
		

		me.layer.on({
			"historychange": function(option) {
				if(option.operation=="undo"
					|| option.operation=="redo" ) {
					// undo/redo時に選択マーカをクリアする
					me.clearFeatureSelection();

					// 選択コントロールが有効な場合、選択中にする
					if(me.activeDrawKey=="selectDragFeature") {
						me.getSelectDragFeatureControl().select(option.feature);

						// undo/redo時に選択マーカをリセットする
						me.resetFeatureSelection(me.memoLayer);
					}
					
				}
			}
		});
	},
	
	////////////////////////////////////////////////////////////////
	//	<span class="ja">選択</span><span class="en">Selection</span>
	////////////////////////////////////////////////////////////////
	/** 範囲選択 */
	selectBoxFeature : function(e, extent)
	{
		//Shiftキーが押されていなければ選択クリア
		if (!e.mapBrowserEvent.originalEvent.shiftKey) this.controls.SELECT.select();
		this.controls.SELECT.selectFeatures(this.memoLayer.getSource().getFeaturesInExtent(extent));
	},
	
	/*isSelected : function(feature)
	{
		var sf = this.memoLayer.selectedFeatures;
		for (var i=sf.length-1; i>=0; i--) {
			if (sf[i] == feature) return true;
		}
		return false;
	},*/
	/** <span class="ja">SelectFeatureを使わずに選択状態にする</span><span class="en">Set Selection state without using SelectFeature </span> */
	selectFeature : function(feature)
	{
		this.memoLayer.selectedFeatures.push(feature);
		this._featureSelected(feature);
	},
	
	/** <span class="ja">Featureが選択されたときのスタイルを変更 <br/> 複数選択時は一つづつ呼ばれる</span><span class="en">Change the styles used when Features are selected</span> */
	clearFeatureSelection : function()
	{
		//this.controls.SELECT.select();
		// clear selection on removefeature
		var me = this;
		var control = me.getDrawControl(me.activeDrawKey);
		if(control instanceof ol.interaction.Transform) control.select();
	},
	
	/** 選択マーカーをリセット
	 * @param layer {ol.layer.Layer} 選択している図形のあるレイヤ */
	resetFeatureSelection : function(layer)
	{
		var selected = layer.selectedFeatures;
		if (selected) {
			for (var i=selected.length-1; i>=0; i--) {
				this._featureUnselected(selected[i]);
				this._featureSelected(selected[i]);
			}
		}
	},
	
	/** SelectFeatureControlから呼ばれる
	 * Featureが選択されたときに選択ノードのマーカー表示
	 * 図形の場合も外説矩形にマーカー表示
	 * 複数選択時はfeatureごとに呼ばれる
	 * @param feature 選択されたFeature
	 * @deprecated */
	_featureSelected : function(feature, noControl)
	{
	},
	/** Featureの選択が解除されたときのスタイルを変更
	 * 複数選択時はfeatureごとに呼ばれる
	 * @param feature 選択解除されたFeature */
	_featureUnselected : function(feature, noControl)
	{
		if (this.dragMarker) this.dragMarker.deactivate();
		var markers = this.memoSelectLayer.markers;
		for (var i=markers.length-1; i>=0; i--) {
			if (markers[i].linkid == feature.id) {
				this.memoSelectLayer.removeMarker(markers[i]);
			}
		}
	},
	/** 選択マーカーを追加.
	 * マーカーのドラッグイベントもここで定義
	 * @param feature 選択されているFeature マーカーの linkidにfeature.idを格納
	 * @param lonlat マーカーの座標（メルカトルならメートル）
	 * @param icon マーカーに表示するアイコン cloneして別のimgDivにしておく
	 * @param cursor マーカー上のカーソル形状
	 * @deprecated */
	_addSelectMarker : function(control, feature, lonlat, icon, cursor)
	{
	},
	
	/** 選択ノードドラッグ開始
	 * @parama marker ドラッグ開始されたマーカー
	 * @deprecated */
	_nodeDragStart : function(marker, layer)
	{
	},
	/** 選択ノードドラッグ
	 * @parama marker ドラッグ中のマーカー
	 * @deprecated */
	_nodeDrag : function(marker, layer)
	{
	},
	/** 選択ノードドラッグ完了
	 * @parama marker ドラッグ完了したマーカー
	 * @deprecated */
	_nodeDragComplete : function(marker, layer)
	{
	},
	/** 開始点と終了店の外接矩形内にfeatureをリサイズ
	 * @param feature リサイズするFeature
	 * @param originGeometry ドラッグ開始時の地図座標範囲 前回のリサイズ時のマウス位置も記録する
	 * @param lonlat マウス位置の地図座標 */
	resizeFeature : function(feature, originGeometry, lonlat, layer)
	{
		try {
			var geometry = feature.geometry;
			var dx0 = originGeometry.prevLon - originGeometry.x;
			var dy0 = originGeometry.prevLat - originGeometry.y;
			var dx1 = lonlat.lon - originGeometry.x;
			var dy1 = lonlat.lat - originGeometry.y;
			if (dx0 == 0 || dy0 == 0 || dx1 == 0 || dy1 == 0) return;
			originGeometry.prevLon = lonlat.lon;
			originGeometry.prevLat = lonlat.lat;
			var scale = dy1 / dy0;
			var ratio = (dx1 / dx0) / scale;
			//console.log(dx1+" , "+dy1+" , "+dx0+" , "+dy0+" , "+scale+" , "+ratio);
			geometry.resize(scale, originGeometry, ratio);
			layer.drawFeature(feature);
			//Point内の変数に移動前のlonlat格納
		} catch (e) { console.error(e); }
	},
	
	/** 地図画面上でキーが押された時の処理
	 * 選択Featureの移動と削除 */
	_onKeyDown : function(evt)
	{
		var offset = 4 * this.memoLayer.getResolution();
		switch (evt.keyCode) {
		case dojo.keys.LEFT_ARROW:
			this.moveSelectedFeature(-offset, 0); break;
		case dojo.keys.DOWN_ARROW:
			this.moveSelectedFeature(0, -offset); break;
		case dojo.keys.RIGHT_ARROW:
			this.moveSelectedFeature(offset, 0); break;
		case dojo.keys.UP_ARROW:
			this.moveSelectedFeature(0, offset); break;
		case dojo.keys.DELETE:
			//削除 コントロールでマウス下のFeatureもクリア
			this.removeSelectedFeature();
			break;
		}
		//var control = this.controls[this.editMode];
		//if (control.outFeatureByKey) control.outFeatureByKey();
	},
	
	/** 選択されているFeatureを移動
	 * @param xOffset 横移動量 マイナスが左
	 * @param yOffset 縦移動量 マイナスが上 */
	moveSelectedFeature : function(xOffset, yOffset)
	{
		var me = this;
		var selected = this.memoLayer.selectedFeatures;
		for (var i=selected.length-1; i>=0; i--) {
			var feature = selected[i];
			var geometry = feature.geometry;
			if (geometry) {
				var beforeFeature = me.cloneTextFeature(feature);
				
				geometry.move(xOffset, yOffset);
				this.memoLayer.drawFeature(feature);
				this._featureUnselected(feature);
				this._featureSelected(feature);
				
				
				// 地物の移動イベントをトリガーする
				var event = {
					type: "featuremoved",
					feature: feature,
					afterFeature: me.cloneTextFeature(feature),
					beforeFeature: beforeFeature
				};
				me.layer.events.triggerEvent(event.type, event);
			}
		}
	},

	/** <span class="ja">凡例と地図からFeature削除</span><span class="en">Delete Feature from legend and map</span>
	 * @return 選択済が無い場合はtrue */
	removeSelectedFeature : function(force)
	{
		try {
		var features = this.controls.SELECT.getFeatures();
		//console.log(features);
		if (features.length == 0) return true;
		
		/*
		if (!confirm(lang.__('Delete selected note?'))) {
			return;
		}
		*/
		for (var i=0; i<features.length; i++) {
			this.memoLayer.getSource().removeFeature(features[i]);
		}
		this.clearFeatureSelection();
		
		//<span class="ja">リスト更新</span><span class="en">Update list</span>
		if (this.dataGrid) this.showList();
		
		} catch (e) { console.error(e); }
	},

	////////////////////////////////////////////////////////////////
	//	<span class="ja">メモ編集モード</span><span class="en">Memo editing mode</span>
	preExButton : null,
	
	/**
	 * @param mode {String} <span class="ja">mode文字列 nullならすべて無効</span><span class="en">"mode" string  If null, disable all</span>
	 * @param mode style 追加指定ボタンでのスタイル指定
	 * @param mode exButton 追加指定ボタン トグル制御用
	 * */
	changeEditControl : function(mode, style, exButton)
	{
		var me = this;
		if(mode=="SELECT") {
			me.setSelectDragFeatureControlActivation(true);
			// テキスト入力モードでは、地図クリック時にポップアップを出さないようにする
			me.stmap.clickHandler_active=false;
			// 遅延させて地図クリックを有効に戻す
			// ※遅延させないと、このクリックイベントも拾われてしまうため
			setTimeout(function() {
				me.stmap.clickHandler.active=true;
			}, 500);		
		}
		/*
		//<span class="ja">同じなら何もしない</span><span class="en">Do nothing if modes are the same</span>
		if ((this.editMode == mode || !exButton) && exButton && this.preExButton == exButton) {
			//this.editMode = null;
			return;
		}
		
		try {
		//スタイル指定
		if (style) {
			if (style.icon) this.setIcon(style.icon, style.size[0], style.size[1], style.size[2], style.size[3]);
			if (style.width) this.setLineWidth(style.width);
			if (style.color) this.setDrawColor(style.color);
			if (style.fill) this.setFillColor(style.fill);
			if (style.opacity) this.setFillOpacity(style.opacity);
			if (style.fontcolor) this.setFontColor(style.fontcolor);
			if (style.fontsize) this.setFontSize(style.fontsize);
		}
		
		//<span class="ja">選択削除</span><span class="en">Clear the selection</span>
		if ((this.editMode=='SELECT' || this.editMode=='SELECTBOX') && (mode == 'SELECT' || mode == 'SELECTBOX')) {
		} else {
			this.clearFeatureSelection();
		}
		
		for(key in this.controls) {
			this.controls[key].deactivate();
			
			var button = this.modeButtons[key];
			if (button) button.domNode.className = "toggle_button";
		}
		if (this.preExButton) {
			this.preExButton.domNode.className = "toggle_button";
			this.preExButton = null;
		}
		
		this.editMode = mode;
		
		if (mode && this.controls[mode]) {
			this.controls[mode].activate();
			
			if (exButton) {
				exButton.domNode.className = "toggle_button toggled";
				this.preExButton = exButton;
			}
			else this.modeButtons[mode].domNode.className = "toggle_button toggled";
			
			//<span class="ja">モードに応じたスタイルに変更</span><span class="en">Change the styles which are suitable to the mode</span>
			
			var defaultStyle = this.memoLayer.styleMap.styles['default'].defaultStyle;
			
			switch (mode) {
			case 'SELECT':
			case 'REMOVE':
				//this.setStyleGraphic(defaultStyle, "icons/pointnode.png", 9, 9, -5, -5);
				break;
			case 'LINE':
			case 'POLYGON':
			case 'MODIFY':
			case 'PHOTO':
				this.setStyleGraphic(defaultStyle, "icons/pointnode.png", 9, 9, -5, -5, 1);
				break;
			case 'RESIZE':
				this.setStyleGraphic(defaultStyle, "icons/resize.png", 24, 24, -12, -12, 1);
				break;
			case 'ROTATE':
				this.setStyleGraphic(defaultStyle, "icons/rotate.png", 24, 24, -12, -12, 1);
				break;
			}
			
			//<span class="ja">メモレイヤが非表示なら表示する</span><span class="en">If the memo layer is invisible, display it</span>
			document.getElementById("memoVisible").set('checked',true);
			
		}
		} catch (e) { console.error(e); }
		*/
	},
	
	/** featureの先頭のスタイルを取得 無ければnull */
	getFeatureStyle : function(feature)
	{
		var styleFunction = feature.getStyleFunction();
		if (styleFunction) {
			var styles = styleFunction(feature, 0);
			if (styles && styles.length > 0 && styles[0]) {
				return styles[0];
			}
		}
		return null;
	},
	createPointStyle : function()
	{
		var style = this.defaultStyle.clone();
		style.setStroke(null);
		style.setFill(null);
		style.setText(null);
		style.setImage(new ol.style.Icon({
			src : this.iconInfo.src,
			size : this.iconInfo.size,
			anchor : this.iconInfo.anchor,
			scale: this.iconSize/Math.max(this.iconInfo.size[0],this.iconInfo.size[1])
		}));
		return style;
	},
	createPolygonStyle : function()
	{
		var style = this.defaultStyle.clone();
		style.setImage(null);
		style.setText(null);
		return style;
	},
	createTextStyle : function(text)
	{
		var style = this.defaultStyle.clone();
		style.setImage(null);
		var textStyle = style.getText();
		textStyle.setText(text);
		textStyle.setBackgroundStroke(style.getStroke());
		textStyle.setBackgroundFill(style.getFill());
		textStyle.setPadding([2,2,2,2]);
		return style;
	},

	/** <span class="ja">メモの形状名称を返却</span><span class="en">Return geometry name of the memo</span> */
	getGeomName : function(feature)
	{
		var geom = feature.geometry;
		if (!geom) return lang._('Nothing');
		if (geom.CLASS_NAME.match(/Point$/)) {
			if (this.isText(feature)) return lang._('Font');
			return lang._('Point<!--2-->');
		}
		if (geom.CLASS_NAME.match(/LineString$/)) return lang._('Line');
		if (geom.CLASS_NAME.match(/Polygon$/)) return lang._('Polygon');
	},
	
	////////////////////////////////////////////////////////////////
	//	<span class="ja">テキスト編集</span><span class="en">Edit text</span>
	////////////////////////////////////////////////////////////////
	isText : function(feature)
	{
		var styleFunction = feature.getStyleFunction();
		if (styleFunction) {
			var styles = styleFunction(feature, 0);
			if (styles.length == 0) return false;
			if (!styles[0].getText()) return false;
			if (styles[0].getText().getText()) return true;
		}
		return false;
	},
	checkTextEdit : function(feature, e)
	{
		if (!feature) return;
		if (this.isText(feature)) {
			this._startTextEdit(feature, true);
			// dblclickでズームしないようにする
			if(!!e && typeof e.evt.stopPropagation=="function") e.evt.stopPropagation();
			e.propagationStopped = true;
			var doubleClickZoomInteraction = this.stmap.getDoubleClickZoomInteraction();
			doubleClickZoomInteraction.setActive(false);
			setTimeout(function(){doubleClickZoomInteraction.setActive(true);}, 100);
		}
	},
	/** テキスト編集を終了しないフラグ */
	_textNoClose : false,
	_startTextEdit : function(feature, modified)
	{
		var me = this;
		try {
		//<span class="ja">追加時はモード変更</span><span class="en">Change mode when inserting</span>
		if (!modified) this.changeEditControl('SELECT');
		
		var self = this;
		
		// テキストエリアで編集時にクリックイベントが地図に行かないようにviewportの外に定義
		var parentDiv = this.eMap.map.getViewport().parentElement;
		var px = this.eMap.map.getPixelFromCoordinate(feature.getGeometry().getCoordinates());
		
		var div = dojo.create("div", {className:"memo_text_div"});
		div.style.left = px[0]+"px";
		div.style.top = px[1]+"px";
		
		//文字サイズ連動設定を取得
		var textFixed = false;
		var description = feature.get("description");
		if (description) {
			try {
				var option = dojo.fromJson(description);
				if (option.reso) textFixed = true;
			} catch (e) {}
		}
		
		//<span class="ja">テキストエリア追加</span><span class="en">Insert textarea element</span>
		var textarea = this.textarea = me.createExtTextArea({
			rows: 1,
			cols: 10,
			trim: true,
			value: modified ? feature.get("name").replace(/\\n/g, "\n") : null,
			div: div
		});
		var textChk = document.createElement("input"); textChk.type="checkbox"; textChk.checked=textFixed;// new dijit.form.CheckBox({checked:textFixed});
		var label = dojo.create("label", {style:"background-color:white; cursor:pointer;"});
		var labelDiv = dojo.create("div");
		var span = dojo.create("span",{innerHTML:lang.__("Resize with map scale"), style:"padding:0 2px;"});
		label.appendChild(textChk);
		label.appendChild(span);
		labelDiv.appendChild(label);
		div.appendChild(labelDiv);
		//クリックで閉じないようにフラグを立てる
		span.onmouseover = function(){ self._textNoClose = true; };
		textChk.onmouseover = span.onmouseover;
		span.onmouseout = function(){ self._textNoClose = false; textarea.focus(); };
		textChk.onmouseout = span.onmouseout;
		// 縮尺更新のチェックボックスを追加
		if(modified && textFixed) {
			var updateChk = document.createElement("input"); updateChk.type="checkbox"; updateChk.checked=false;
			var updateLabel = dojo.create("label", {style:"background-color:white; cursor:pointer;"});
			var updateLabelDiv = dojo.create("div");
			var updateSpan = dojo.create("span",{innerHTML:lang.__("Update scale"), style:"padding:0 2px;"});
			var s=document.createElement("span"); s.innerHTML="("; updateLabel.appendChild(s);
			updateLabel.appendChild(updateSpan);
			updateLabel.appendChild(updateChk);
			var s=document.createElement("span"); s.innerHTML=")"; updateLabel.appendChild(s);
			labelDiv.appendChild(updateLabel);
			div.appendChild(updateLabelDiv);
			updateChk.onmouseover = span.onmouseover;
			updateChk.onmouseout = span.onmouseout;
			updateSpan.onmouseover = span.onmouseover;
			updateSpan.onmouseout = span.onmouseout;
		}
		
		//テキストからフォーカスが外れたら編集終了
		textarea.onblur = function(){ if (self._textNoClose) return; self._endTextEdit(div, textarea, textChk, feature, modified, updateChk); };
		me.stmap.map.once('singleclick', function(){ textarea.blur(); });
		
		parentDiv.appendChild(div);
		textarea.focus();
		
		} catch (e) { console.error(e); }
	},
	_endTextEdit : function(div, textarea, textChk, feature, modified, updateChk)
	{
		var me = this;
		me.historyControl.ignoreSave = true;
		var beforeFeature = me.cloneTextFeature(feature);

		try {
		var parentDiv = this.eMap.map.getViewport().parentElement;
		var label = textarea.value;
		var textFixed = textChk.checked;
		var textFixedUpdate = !!updateChk ? (updateChk.checked||!textFixed) : true;
		//textarea.destroy();
		//textChk.destroy();
		parentDiv.removeChild(div);
		
		//<span class="ja">空文字なら削除して終了</span><span class="en">Delete the spaces and finish</span>
		if (!label || dojo.trim(label) == "") {
			this.clearFeatureSelection();
			this.memoLayer.removeFeatures(feature);
			return;
		}
		
		feature.set("name", label);

		if (modified) {
			var style = this.getFeatureStyle(feature);
			style.getText().setText(label);
			//this.memoLayer.eraseFeatures([feature]);
			this._featureModified(feature);
		}
		else {
			var style = this.createTextStyle(label);
			feature.setStyle(this.eMap.memoFormat.createTextStyleFunction(style));
			//<span class="ja">追加前に選択削除</span><span class="en">Remove the selection before inserting</span>
			this._featureAdded(this.TEXT, feature);
		}
		
		//連動設定
		if(textFixedUpdate) {
			this.setTextZoomOption(feature, false, !textFixed);
		}
		
		} catch (e) { console.error(e); }
		
		var afterFeature = me.cloneTextFeature(feature);

		me.historyControl.ignoreSave = false;

		if(me.isTextChanged(beforeFeature, afterFeature)) {
			// 地物の移動イベントをトリガーする
			var event = {
				type: "featuremoved",
				feature: feature,
				afterFeature: afterFeature,
				beforeFeature: beforeFeature
			};
			me.layer.getSource().dispatchEvent(event);
		}
	},
	
	isTextChanged: function(feature1, feature2) {
		var getTextFixed = function(feature) {
			//文字サイズ連動設定を取得
			var textFixed = false;
			if (feature.get("description")) {
				try {
					var option = dojo.fromJson(feature.get("description"));
					if (option.reso) textFixed = option.reso;
				} catch (e) {}
			}
			return textFixed;
		};
		var getTextLabel = function(feature) {
			var label = null;
			if (feature.get("name")) {
				label = feature.get("name");
			}
			return label;
		};
		if(getTextLabel(feature1)!=getTextLabel(feature2)) return true;
		if(getTextFixed(feature1)!=getTextFixed(feature2)) return true;
		return false;
	},

	cloneTextFeature: function(feature) {
		var clone = null;
		if(!!feature) {
			clone = feature.clone();
			// copy data
			var key = "name"; clone.set(key, feature.get(key));
			var key = "description"; clone.set(key, feature.get(key));
			// copy style
			if(feature.getStyle() instanceof ol.style.Style) {
				clone.setStyle(feature.getStyle().clone());
			}
			else clone.setStyle(feature.getStyle());
			if(typeof feature.getStyle()=="function") {
				clone.baseStyle = (feature.getStyle())(feature)[0].clone();
			}
		}
		return clone;
	},
	copyFeatureStyle: function(from, to) {
		var style = from.getStyle();
		if(style instanceof ol.style.Style) style = style.clone();
		to.setStyle(style);

		if(typeof style=="function") {
			var fromBaseStyle = from.baseStyle;
			var toBaseStyle = to.getStyle()(to)[0];
			if(!!fromBaseStyle.getGeometry()) toBaseStyle.setGeometry(fromBaseStyle.getGeometry().clone());
			if(!!fromBaseStyle.getFill()) toBaseStyle.setFill(fromBaseStyle.getFill().clone());
			if(!!fromBaseStyle.getImage()) toBaseStyle.setImage(fromBaseStyle.getImage().clone());
			if(!!fromBaseStyle.getStroke()) toBaseStyle.setStroke(fromBaseStyle.getStroke().clone());
			if(!!fromBaseStyle.getText()) toBaseStyle.setText(fromBaseStyle.getText().clone());
			if(!!fromBaseStyle.getZIndex()) toBaseStyle.setZIndex(fromBaseStyle.getZIndex());
		}
	},
	copyFeatureAttribute: function(from, to) {
		var keys = ["name", "description"]
		for(var idx in keys) {
			var key = keys[idx];
			to.set(key, from.get(key));
		}
	},

	createExtTextArea: function(option) {
		/*
		var textarea = document.createElement("textarea");
		if(option.value!=null) textarea.value = option.value;
		option.div.append(textarea);
		*/
		var exTextarea = Ext.create("Ext.form.field.TextArea", {
			//grow: true, // automatically grow and shrink to its content
			//rows: option.rows,
			//cols: option.cols,
			//resizable: true,
			renderTo: option.div,
			value: option.value
		});
		var textarea = exTextarea.inputEl.dom;
		var basic = Ext.create('Ext.create', 'Ext.resizer.Resizer', {
	        target: exTextarea.inputEl,
	        width: 200,
	        height: 100,
	        minWidth:50,
	        minHeight:20
		});
		
		return textarea;
	},
	
	/*setLabelBackground : function(feature)
	{
		var fontSize = parseInt(feature.style.fontSize);
		if (!fontSize) try { feature.style.fontSize.replace(/px$/,""); } catch (e) {};
		if (!fontSize) this.kmlFormat.FONTSIZE;
		var size = this.eMap.getLabelSize(feature.attributes.name.replace(/\\n/g, "<br/>"), fontSize, feature.style.fontWeight);
		this.setStyleGraphic(feature.style, null, size.w, size.h, 0, 0);
	},*/
	
	////////////////////////////////////////////////////////////////
	//	<span class="ja">追加 削除 変更</span><span class="en">Insert  Delete  Change</span>
	////////////////////////////////////////////////////////////////
	/** <span class="ja">凡例と地図のFeatureが追加された時の処理 <br/> (作図コントロールでmemoLayerには追加されている)</span><span class="en">Processing when legend and map's features are inserted</span>
	 * @param type <span class="ja">ジオメトリ形状のタイプ</span><span class="en">Type of geometry shapes</span>
	 * @param feature <span class="ja">追加されたol.Feature</span><span class="en">The inserted ol.Feature</span> */
	_featureAdded : function(type, feature)
	{
		console.log(feature);
		
		//<span class="ja">地図のメモレイヤにフィーチャ追加</span><span class="en">Insert feature into map's memo layer</span>
		//feature.fid = fid;
		feature.set("description", "{created:"+new Date().getTime()+"}");
		
		//<span class="ja">デフォルトスタイルをFeatureのスタイルにコピー</span><span class="en">Copy default styles to Feature's styles</span>
		//デフォルトスタイルをFeatureのスタイルにコピー
		/*if (type != this.PHOTO) {
			var defaultStyle = this.memoLayer.styleMap.styles['default'].defaultStyle;
			feature.style = dojo.clone(defaultStyle);
		}*/
		//feature.style.memo = true; //メモFeatureフラグ設定
		
		//<span class="ja">個別スタイルを調整</span><span class="en">Adjust the styles individually</span>
		switch (type) {
		case this.POINT:
			var size = this.iconInfo.size;
			var anchor = this.iconInfo.anchor;
			//選択済のアイコンサイズで追加
			if (this.iconSize > 0) {
				var scale = this.iconSize/Math.max(size[0], size[1]);
			}
			feature.setStyle(this.createPointStyle());
			//KML出力用のscaleをstyle.graphicScaleに設定
			//this._adjustIconScale(this.iconStyle);
			//this.memoLayer.drawFeature(feature);
			break;
		case this.PHOTO:
			//this.memoLayer.drawFeature(feature);
			break;
		case this.TEXT:
			//<span class="ja">改行がXMLでは消えるので "\\n" に変更</span><span class="en">Because the breakline characters in XML are ignored, convert them to "\\n"</span>
			//feature.getProperties().properties.name = feature.getProperties().properties.name.replace(/\n/g, "\\n");
			//<span class="ja">選択用の背景</span><span class="en">Background of the selection</span>
			//this.setLabelBackground(feature);
			//feature.style.label = feature.getProperties().properties.name;
			//feature.style.strokeWidth = 1;//<span class="ja">線幅は最初は１</span><span class="en">Set initialized stroke width to 1</span>
			//this.memoLayer.drawFeature(feature);
			break;
		case this.LINESTRING:
		case this.FREELINE:
		case this.POLYGON:
			feature.setStyle(this.createPolygonStyle());
			break;
		}
		
		//最前面に表示
		this.setMaxZIndex(feature);
		
		//再描画
		this.memoLayer.getSource().refresh();
		
		//<span class="ja">追加中のFeatureに設定</span><span class="en">Set to adding Feature</span>
		this.addingFeature = feature;
		
		//<span class="ja">モード変更</span><span class="en">Change mode</span>
		//this.changeEditControl('SELECT');
		
		//this.clearFeatureSelection();
		//this.selectFeature(feature);
		
		//<span class="ja">リスト更新</span><span class="en">Update the list</span>
		if (this.dataGrid) this.showList();
	},

	/** <span class="ja">フィーチャ変更時に呼び出し</span><span class="en">Call this function when modifying feature</span>
	 * @param <span class="ja">変更されたol.Feature </span><span class="en">The modified ol.Feature</span>*/
	_featureModified : function(feature)
	{
		var json = {};
		try { json = dojo.fromJson(feature.get("description")); } catch (e) {}
		json.modified = new Date().getTime();
		feature.set("description",  dojo.toJson(json));
		//<span class="ja">リスト更新</span><span class="en">Update list</span>
		if (this.dataGrid) this.showList();
	},

	/** 選択中のフィーチャの更新情報を設定し図形一覧も更新
	 *  フィーチャ変更時に呼び出し
	 * @param 変更されたol.Feature */
	_selectedFeaturesModified : function()
	{
		var selected = this.selectedFeatures.getArray();
		for (var i=selected.length-1; i>=0; i--) {
			this._featureModified(selected[i], true);
		}
		//リスト更新
		if (this.dataGrid) this.showList();
	},
	
	
	////////////////////////////////////////////////////////////////
	//	<span class="ja">スタイル</span><span class="en">Style</span>
	////////////////////////////////////////////////////////////////
	/** <span class="ja">最前面または最背面に移動</span><span class="en">Move to top or bottom</span> */
	changeOrderToEnds :function(toTop)
	{
		try {
			var features = this.memoLayer.getSource().getFeatures();
			var styles = [];
			for (var i=0; i<features.length; i++) {
				styles.push(this.getFeatureStyle(features[i]));
			}
			var selectedFeatures = this.controls.SELECT.getFeatures();
			var selectedStyles = [];
			for (var i=0; i<selectedFeatures.length; i++) {
				selectedStyles.push(this.getFeatureStyle(selectedFeatures[i]));
			}
			//小さい順に並び替え
			styles.sort(function(a,b){
				var z1 = a.getZIndex();
				var z2 = b.getZIndex();
				return (z1||0) - (z2||0);
			});
			selectedStyles.sort(function(a,b){
				var z1 = a.getZIndex();
				var z2 = b.getZIndex();
				return (z1||0) - (z2||0);
			});
			if (toTop) {
				//zIndex変更 0～
				for (var i=0; i<styles.length; i++) {
					styles[i].setZIndex(i);
				}
				//zIndex変更 feature数より大きい値を再設定
				for (var i=0; i<selectedStyles.length; i++) {
					selectedStyles[i].setZIndex(i+styles.length+1);
				}
			} else {
				//zIndex変更 選択数より大きい数字
				for (var i=0; i<styles.length; i++) {
					styles[i].setZIndex(i+selectedStyles.length);
				}
				//zIndex変更 0～
				for (var i=0; i<selectedStyles.length; i++) {
					selectedStyles[i].setZIndex(i);
				}
			}

			//<span class="ja">再描画</span><span class="en">Redraw</span>
			this.memoLayer.getSource().refresh();
		} catch (e) { console.error(e); }
	},
	/** 追加したFeatureを最前面に設定する */
	setMaxZIndex : function(feature)
	{
		var zmax = 0;
		var features = this.memoLayer.getSource().getFeatures();
		for (var i=0; i<features.length; i++) {
			var style = this.getFeatureStyle(features[i]);
			if (style && style.getZIndex() > zmax) zmax = style.getZIndex();
		}
		var style = this.getFeatureStyle(feature);
		if (!style) {
			style = new ol.style.Style();
			feature.setStyle(style);
		}
		style.setZIndex(zmax+1);
	},
	
	/** <span class="ja">図形種別変更 </span><span class="en">Set shape type</span>*/
	setShapeType : function(mode, iconClass)
	{
		this.shapeType = mode;
		document.getElementById('memoSHAPE').iconNode.className = "dijitReset dijitInline "+iconClass;
		this.changeEditControl(mode);
	},
	
	toRGBA : function(color, opacity)
	{
		if (opacity === undefined || opacity === null) opacity = 1;
		var rgba;
		if (!color || color.length < 4) {
			value = alpha + '000000';
		} else if (color.length < 7) {
			//#FFF
			var r = color.slice(1, 2);
			var g = color.slice(2, 3);
			var b = color.slice(3, 4);
			rgba = [parseInt(r+r,16), parseInt(g+g,16), parseInt(b+b,16), opacity];
		} else {
			//#FFFFFF
			var r = color.slice(1, 3);
			var g = color.slice(3, 5);
			var b = color.slice(5, 7);
			rgba = [parseInt(r,16), parseInt(g,16), parseInt(b,16), opacity];
		}
		return rgba;
	},
	
	/** <span class="ja">アイコン変更</span><span class="en">Set icon</span> */
	setIcon : function(iconURL, w, h, x, y)
	{
		//<span class="ja">アイコンスタイル設定</span><span class="en">Set icon styles</span>
		this.iconStyle = {externalGraphic:iconURL, graphicWidth:w, graphicHeight:h, graphicXOffset:x, graphicYOffset: y};
		
		//<span class="ja">選択済みのFeatureの色を設定</span><span class="en">Set color for the Features which are already selected</span>
		var features = this.memoLayer.selectedFeatures;
		for (var i in features) {
			var feature = features[i];
			var style = feature.style;
			//点のみ
			if (feature.geometry.CLASS_NAME.match(/Point$/)) {
				if (!this.isText(feature) && !this.isPhoto(feature)) {
					var scale = 1;
					if (style.externalGraphic) {
						//変更前のサイズ
						var size = Math.max(style.graphicWidth, style.graphicHeight);
						//アイコン変更＋サイズ変更
						var scale = size/Math.max(w, h);
					}
					style.externalGraphic = iconURL;
					style.graphicWidth = w*scale;
					style.graphicHeight = h*scale;
					style.graphicXOffset = x*scale;
					style.graphicYOffset = y*scale;
					this.memoLayer.drawFeature(features[i]);
					this._adjustIconScale(style);
				}
			}
		}
		
		/*
		//var iconUrl = "url("+iconFile.replace(/\.png$/, "_s.png")+")";
		var url = "url("+iconURL+")";
		document.getElementById('memoIcon').iconNode.style.backgroundImage = url;
		document.getElementById('memoPOINT').iconNode.style.backgroundImage = url;
		document.getElementById('memoIconList').onCancel();
		*/
	},
	
	/** アイコンサイズ変更
	 * @param size アイコンサイズ */
	setIconSize : function(size)
	{
		if (size > 0) {
		//追加時のアイコンサイズ
		this.iconSize = size;
		
		//選択済みのFeatureの文字サイズを設定
		var features = this.memoLayer.selectedFeatures;
		for (var i=0; i<features.length; i++) {
			//点のみアイコンサイズ変更
			if (features[i].geometry.CLASS_NAME.match(/Point$/)) {
				var style = features[i].style;
				if (style.externalGraphic) {
					//変更前アイコンサイズ
					var scale = size/Math.max(style.graphicWidth, style.graphicHeight);
					console.log(scale);
					style.graphicWidth *= scale;
					style.graphicHeight *= scale;
					style.graphicXOffset *= scale;
					style.graphicYOffset *= scale;
					style.graphicScale *= scale;
				} else {
					style.pointRadius = size;
				}
				this.memoLayer.drawFeature(features[i]);
			}
		}
		//var icon = dojo.byId('memoIconSize').firstChild;
		//icon.className = icon.className.replace(/iconSize\d+/, "iconSize"+size);
		}
	},
	
	/** KML出力用のアイコンのscaleをstyle.graphicScaleに設定 */
	_adjustIconScale : function(style)
	{
		var img = new Image();
		img.onload = function() {
			style.graphicScale = Math.max(style.graphicWidth)/this.width;
		};
		img.src = style.externalGraphic;
		if (img.width) {
			style.graphicScale = Math.max(style.graphicWidth)/img.width;
		}
	},

	/**
	 * @since SaigaiTask-2.2
	 */
/*
	setSelectedFeatureStyle: function(changeStyleFunc) {
		var me = this;
		var memoLayer = me.memoLayer;
		var features = memoLayer.selectedFeatures;
		for (var i=0; i<features.length; i++) {
			var f = features[i];
			var beforeFeature = me.cloneTextFeature(f);
			changeStyleFunc(f);
			memoLayer.drawFeature(f);
	        me.layer.getSource().dispatchEvent("changefeature", {
	        	type: "changefeature",
	        	feature: f,
	        	afterFeature: me.cloneTextFeature(f),
	        	beforeFeature: beforeFeature
	        });
		}
	},
*/
	
	/** <span class="ja">文字色変更</span><span class="en">Change text color</span>
	 * @param color <span class="ja">#RRGGBB 形式の文字列</span><span class="en">String in #RRGGBB format</span> */
	setFontColor : function(color)
	{
		//<span class="ja">デフォルトに設定</span><span class="en">Set default value</span>
		var rgba = this.toRGBA(color);
		this.defaultStyle.getText().getFill().setColor(rgba);
		
		//<span class="ja">選択済みのFeatureの色を設定</span><span class="en">Set color for the Features which are already selected</span>
		var features = this.controls.SELECT.getFeatures();
		for (var i=0; i<features.length; i++) {
			var style = this.getFeatureStyle(features[i]);
			style.getText().getFill().setColor(rgba);
		}
		this.memoLayer.getSource().refresh();
		//document.getElementById('memoFontColor').iconNode.style.backgroundColor = color;
	},
	/** <span class="ja">線色変更</span><span class="en">Change stroke color</span>
	 * @param color <span class="ja">#RRGGBB 形式の文字列</span><span class="en">String in #RRGGBB format</span> */
	/** <span class="ja">線色変更</span><span class="en">Change stroke color</span>
	 * @param color <span class="ja">#RRGGBB 形式の文字列</span><span class="en">String in #RRGGBB format</span> */
	setDrawColor : function(color)
	{
		//<span class="ja">デフォルトに設定</span><span class="en">Set default value</span>
		var pre = this.defaultStyle.getStroke().getColor();
		var rgba = this.toRGBA(color, pre.length>3?pre[3]:null);
		this.defaultStyle.getStroke().setColor(rgba);
		
		//<span class="ja">選択済みのFeatureの色を設定</span><span class="en">Set color for the Features which are already selected</span>
		var features = this.controls.SELECT.getFeatures();
		for (var i=0; i<features.length; i++) {
			var style = this.getFeatureStyle(features[i]);
			style.getStroke().setColor([rgba[0],rgba[1],rgba[2],rgba[3]]); //clone
		}
		this.memoLayer.getSource().refresh();
		//document.getElementById('memoDrawColor').iconNode.style.backgroundColor = color;
	},
	/** <span class="ja">線幅変更</span><span class="en">Change stroke width</span>
	 * @param width <span class="ja">0～10の整数</span><span class="en">Integer in 0～10</span> */
	setLineWidth : function(width)
	{
		//<span class="ja">デフォルトに設定</span><span class="en">Set default value</span>
		this.defaultStyle.getStroke().setWidth(width);
		
		//<span class="ja">選択済みのFeatureの色を設定</span><span class="en">Set color for the Features which are already selected</span>
		var features = this.controls.SELECT.getFeatures();
		for (var i=0; i<features.length; i++) {
			var style = this.getFeatureStyle(features[i]);
			style.getStroke().setWidth(width); //clone
		}
		this.memoLayer.getSource().refresh();
		//var icon = dojo.byId('memoLineWidth').firstChild;
		//icon.className = icon.className.replace(/lineWidth\d+/, "lineWidth"+Math.min(10, width));
	},
	/** <span class="ja">面の色変更</span><span class="en">Change area color</span>
	 * @param color <span class="ja">#RRGGBB 形式の文字列</span><span class="en">String in #RRGGBB format</span> */
	setFillColor : function(color)
	{
		//<span class="ja">デフォルトに設定</span><span class="en">Set default value</span>
		var pre = this.defaultStyle.getFill().getColor();
		var rgba = this.toRGBA(color, pre.length>3?pre[3]:null);
		this.defaultStyle.getFill().setColor(rgba);
		
		//<span class="ja">選択済みのFeatureの色を設定</span><span class="en">Set color for the Features which are already selected</span>
		var features = this.controls.SELECT.getFeatures();
		for (var i=0; i<features.length; i++) {
			var style = this.getFeatureStyle(features[i]);
			style.getFill().setColor([rgba[0],rgba[1],rgba[2],rgba[3]]); //clone
		}
		this.memoLayer.getSource().refresh();
		//dojo.byId('memoFillColor').firstChild.style.backgroundColor = color;
	},
	/** <span class="ja">塗潰し不透明度</span><span class="en">Set fill opacity</span>
	 * @param opacity 0.0～1.0 */
	setFillOpacity : function(opacity)
	{
		//<span class="ja">デフォルトに設定</span><span class="en">Set default value</span>
		var color = this.defaultStyle.getFill().getColor();
		color[3] = opacity;
		this.defaultStyle.getFill().setColor(color);
		
		//<span class="ja">選択済みのFeatureの色を設定</span><span class="en">Set color for the Features which are already selected</span>
		var features = this.controls.SELECT.getFeatures();
		for (var i=0; i<features.length; i++) {
			var style = this.getFeatureStyle(features[i]);
			var color = style.getFill().getColor();
			color[3] = opacity;
			style.getFill().setColor(color);
		}
		this.memoLayer.getSource().refresh();
	},
	/** <span class="ja">線幅変更</span><span class="en">Change stroke width</span>
	 * @param width <span class="ja">0～10の整数</span><span class="en">Integer in 0～10</span> */
	setFontSize : function(size)
	{
		var font = this.FONTTYPE+" "+size+"px "+this.FONTFAMILY;
		//<span class="ja">デフォルトに設定</span><span class="en">Set default value</span>
		this.defaultStyle.getText().setFont(font);
		
		//<span class="ja">選択済みのFeatureの文字サイズを設定</span><span class="en">Set font size for the Features which are already selected</span>
		var features = this.controls.SELECT.getFeatures();
		for (var i=0; i<features.length; i++) {
			var f = features[i];
			if (f.get("name")) {
				var style = this.getFeatureStyle(f);
				style.getText().setFont(font);
				/*if (f.get("description")) {
					this.setTextZoomOption(f, true);
				}*/
			}
		}
		this.memoLayer.getSource().refresh();
		//var icon = dojo.byId('memoFontSize').firstChild;
		//icon.className = icon.className.replace(/fontSize\d+/, "fontSize"+size);
	},
	/** テキストサイズ連動のオプションをdescriptionに設定 */
	setTextZoomOption : function(feature, update, remove)
	{
		try {
		var option = {};
		try { option = dojo.fromJson(feature.get("description")); } catch (e) {}
		//基準解像度設定
		if (update) {
			//設定されている場合は解像度更新
			if (option.reso) option.reso = this.memoLayer.getResolution();
		} else {
			//有効と無効を切り替える
			if (remove) {
				if (option.reso) delete option.reso;
			} else {
				option.reso = this.eMap.map.getView().getResolution();
			}
		}
		feature.set("description", dojo.toJson(option));
		feature.option = option; //getStyle内で利用する
		} catch (e) { console.error(e); }
	},
	
	/** <span class="ja">凡例名称と地図のFeatureスタイルを更新</span><span class="en">Update styles of legend name and map's Feature</span> */
	updateStyle : function(type, feature, form)
	{
		//<span class="ja">地図のメモレイヤのフィーチャ更新</span><span class="en">Change feature of map's memo layer</span>
		
		
		this.changeEditControl(null);
		
		//<span class="ja">KMLに保存</span><span class="en">Save to KML</span>
		
	},

	handleTransform: function(e) {
		var me = this;

		//type: select | rotatestart | rotating | rotateend | translatestart | translating | translateend | scalestart | scaling | scaleend
		var type = e.type;
		
		switch(type) {
		case "rotatestart":
		case "translatestart":
		case "scalestart":
			me.historyControl.ignoreSave = true; 
			break;
		case "rotateend":
		case "translateend":
		case "scaleend":
			me.historyControl.ignoreSave = false; 

			//feature: 
			var features = e.features;
			//oldgeom:
			var oldgeoms = e.oldgeoms;
			for(var idx in features) {
				var feature = features[idx];
				var oldgeom = oldgeoms[idx];
				var beforeFeature = feature.clone();
				beforeFeature.setGeometry(oldgeom);
				
				// 地物の移動イベントをトリガーする
				var event = {
					type: "featuremoved",
					feature: feature,
					afterFeature: me.cloneTextFeature(feature),
					beforeFeature: beforeFeature
				};
				me.layer.getSource().dispatchEvent(event);
			}
			break;
		}

	},

	CLASS_NAME: "SaigaiTask.Map.Layer.Memo"
});
EOF

		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/control/DrawLayerHistoryControl.js
		sed -i 's/layer.on({/drawLayer.layer_source_on({/g' $f
		sed -i 's/featureadded/addfeature/g' $f
		sed -i 's/featureremoved/removefeature/g' $f
		sed -i 's/featuremodified/changefeature/g' $f
		sed -i 's/layer.removeFeatures(\[info.feature\]);/layer.getSource().removeFeature(info.feature);/g' $f
		sed -i 's/\([fF]eature\).geometry/\1.getGeometry()/g' $f
		sed -i 's/feature.style = \(.*\);/feature.setStyle(\1);/g' $f
		sed -i 's/feature.getGeometry() = \(.*\);/feature.setGeometry(\1);/g' $f
		#sed -i 's/$.extend({}, info.beforeFeature.style)/info.beforeFeature.getStyle() instanceof ol.style.Style ? info.beforeFeature.getStyle().clone() : info.beforeFeature.getStyle()/g' $f
		#sed -i 's/$.extend({}, info.afterFeature.style)/info.afterFeature.getStyle() instanceof ol.style.Style ? info.afterFeature.getStyle().clone() : info.afterFeature.getStyle()/g' $f
		sed -i 's/info.feature.setStyle(.* info.beforeFeature.*/me.drawLayer.copyFeatureStyle(info.beforeFeature, info.feature);/g' $f
		sed -i 's/info.feature.setStyle(.* info.afterFeature.*/me.drawLayer.copyFeatureStyle(info.afterFeature, info.feature);/g' $f
		sed -i 's/info.feature.attributes.*beforeFeature.*/me.drawLayer.copyFeatureStyle(info.beforeFeature, info.feature);/g' $f
		sed -i 's/info.feature.attributes.*afterFeature.*/me.drawLayer.copyFeatureStyle(info.afterFeature, info.feature);/g' $f

		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/control/RakugakiControl.js
		sed -i 's/kmlFormat.write(features)/kmlFormat.writeFeatures(features, {dataProjection:"EPSG:4326", featureProjection:me.stmap.map.getView().getProjection()});/g' $f

		;;&

	all | snap)
		echo snap
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/control/SnapControl.js
		echo $f
		sed -i "s/new OpenLayers.Control.Snapping/new ol.interaction.Snap/g" $f
		sed -i "/stmap.addControl(snap)/d" $f
		sed -i "s/snap.setLayer(layer);/snap.setProperties({source:layer.getSource()});/g" $f
		sed -i "s/targets: targets/source: new ol.source.Vector()/g" $f
		sed -i 's/wfsLayer.destroy()/wfsLayer.dispose()/g' $f
		sed -i 's/styleMap/style/g' $f
		sed -i 's/fillOpacity: 0/fill: new ol.style.Fill({color: "rgba(255, 255, 255, 0)"})/g' $f
		sed -i 's/strokeOpacity: 0/stroke: new ol.style.Stroke({color: "rgba(255, 255, 255, 0)"})/g' $f
		sed -i 's/null, {/{/g' $f # fids引数は廃止
		echo snap -> snaps
		sed -i 's/OpenLayers.Control.Snapping/Array<ol.interaction.Snap>/g' $f
		sed -i 's/snap: null/snaps: null/g' $f
		echo initialize
		sed -i 's/var targets/var snaps = me.snaps/g' $f
		sed -i '/targets.push({/,/});/c\\t\t\tsnaps.push(new ol.interaction.Snap({source:wfsLayer.getSource()}));' $f
		sed -i '/snap = me.snap =/,/addInteraction(snap)/d' $f
		echo setLayer
		sed -i '/スナップ編集用レイヤを設定する/d' $f
		sed -i '/param layer/d' $f
		sed -i '/setLayer:/,/	},/d' $f
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/Layer/DrawLayer.js
		echo $f
		sed -i '/スナップの編集レイヤに描画レイヤを設定/d' $f
		sed -i '/me.snapControl.setLayer(me.layer);/d' $f
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/control/SnapControl.js
		echo $f
		grep 'setActive:' $f
		if [ $? -eq 1 ];then
			sed -i '/* 終了処理/c INSERT_CODE' $f
			cat > code.txt <<EOF
	 * ol.interaction.Snap は他の描画インタラクションより後に追加する必要があるため、
	 * 他の描画インタラクションを追加した後に、このメソッドでSnapを追加し直す。
	 */
	setActive: function(activation) {
		var me = this;
		var stmap = me.stmap;
		var olmap = stmap.map;

		// @see https://openlayers.org/en/latest/examples/snap.html
		// The snap interaction must be added after the Modify and Draw interactions
		// in order for its map browser event handlers to be fired first. Its handlers
		// are responsible of doing the snapping.

		// ol.interaction.Snap は他のより後にaddInteractionしないといけないようなので、
		// 有効化する際に、一旦removeInteractionして再度追加する。

		for(var idx in me.snaps) {
			var snap = me.snaps[idx];
			olmap.removeInteraction(snap);
			if(activation) {
				olmap.addInteraction(snap);
			}
		}
	},

	/**
	 * 終了処理
EOF
			sed -i "/INSERT_CODE/r code.txt" $f
			sed -i "/INSERT_CODE/d" $f
			rm -f code.txt
		fi
		insert_code='me.setActive(false);'
		insert_on='スナップWFSレイヤをすべて取り除く'
		grep "$insert_code" $f || sed -i "/$insert_on/i\\\t\t$insert_code" $f
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/Layer/DrawLayer.js
		echo $f
		sed -i 's/return me.stmap.map.addInteraction(control);/ { var ret=me.stmap.map.addInteraction(control); me.snapControl.setActive(true); return ret;}/g' $f

		;;&

	all)
		echo "geometry isMulti"
		allJavaScript | xargs sed -i 's#geometry.CLASS_NAME.match(/^OpenLayers.Geometry.Multi/)!=null#geometry.getType().indexOf("Multi")==0#g'
		allJavaScript | xargs sed -i 's/geometry.CLASS_NAME=="ol.geom.Point"/geometry.getType()=="Point"/g'
		allJavaScript | xargs sed -i 's/geometry.CLASS_NAME=="ol.geom.LineString"/geometry.getType()=="LineString"/g'
		allJavaScript | xargs sed -i 's/geometry.CLASS_NAME=="ol.geom.Polygon"/geometry.getType()=="Polygon"/g'

		echo "RakugakiWindow"
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/view/RakugakiWindow.js
		#sed -i "s/selectDragFeature: true/selectDragFeature: false/g" $f
		sed -i "s/selectDragFeature: false/selectDragFeature: true/g" $f
		sed -i "s/selectRangeFeature: true/selectRangeFeature: false/g" $f
		sed -i "s/selectRangeFeature: false/selectRangeFeature: true/g" $f
		;;&

	all|popup)
		echo "Popup"
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/view/Popup.js
		sed -i "/onmouseup を上書き/,/};/d" $f
		sed -i "/popup.events.on({/,/});/d" $f
		#sed -i "/var popup = me.popup = new ol.Overlay({/,/});/d" $f
		#sed -i "/ol.proj.transform(popupLonLat/a var popup = me.popup = me.createPopup(stmap, olmap, options);" $f
		#sed -i "/var popupId = /d" $f
		sed -i "s#<div id='\"+popupId+\"'></div>#<div id='\"+popupId+\"' class='ol-popup'></div>#g" $f
		sed -i "/center.clone()/d" $f
		sed -i "s/popupLonLat = popupLonLat.transform(/var popupLonLat = ol.proj.transform(center, /g" $f


		echo "map.getSize().w -> map.getSize()[0]"
		allJavaScript | xargs sed -i 's/map.getSize().w/map.getSize()[0]/g'
		echo "map.getSize().y -> map.getSize()[1]"
		allJavaScript | xargs sed -i 's/map.getSize().y/map.getSize()[1]/g'
		;;&
	
	all | css)
		echo "map.css"
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/css/map.css
		grep -n "ol-popup" $f
		if [ $? -eq 1 ];then
			echo "ol5 popup css を map.css に追加します"
			cat >> $f <<'EOF'

/* ol5 popup */
.ol-popup {
    position: absolute;
    background-color: white;
    -webkit-filter: drop-shadow(0 1px 4px rgba(0,0,0,0.2));
    filter: drop-shadow(0 1px 4px rgba(0,0,0,0.2));
    padding: 8px;
    border-radius: 8px;
    border: 1px solid #cccccc;
    bottom: 20px;
    left: -30px;
}
.ol-popup.left {
    right: -30px;
    left: auto;
}
.ol-popup.bottom {
    top: 15px;
    bottom: auto;
}
.ol-popup:after, .ol-popup:before {
    top: 100%;
    border: solid transparent;
    content: " ";
    height: 0;
    width: 0;
    position: absolute;
    pointer-events: none;
}
.ol-popup:before {
    border-top-color: #cccccc;
    border-width: 15px;
    left: 25px;
    margin-left: -11px;
}
.ol-popup:after {
    border-top-color: white;
    border-width: 14px;
    left: 25px;
    margin-left: -10px;
}
.ol-popup.left:before {
    left: auto;
    right: 25px;
    margin-left: auto;
    margin-right: -11px;
}
.ol-popup.left:after {
    left: auto;
    right: 25px;
    margin-left: auto;
    margin-right: -10px;
}
.ol-popup.bottom:before {
    top:-30px;
    border-top-color: transparent;
    border-bottom-color: #cccccc;
    border-width: 15px;
    margin-bottom: 2px;
}
.ol-popup.bottom:after  {
    top:-28px;
    border-top-color: transparent;
    border-bottom-color: white;
    border-width: 14px;
}
EOF
		fi	    
		grep -n ".ol-viewport .ol-mouse-position" $f
		if [ $? -eq 1 ];then
			echo ".ol-viewport .ol-mouse-position を map.css に追加します"
			cat >> $f <<'EOF'

/* MousePosition */
.ol-viewport .ol-mouse-position {
	left: 8px;
	bottom: 32px;
	right: auto;
	top: auto;
	font-size: 80%;
}
EOF
		fi

		echo Measure CSS
		grep -n "tooltip-measure" $f
		if [ $? -eq 1 ];then
			echo "tooltip-measure を map.css に追加します"
			cat >> $f <<EOF
.tooltip {
	position: relative;
	background: rgba(0, 0, 0, 0.5);
	border-radius: 4px;
	color: white;
	padding: 4px 8px;
	opacity: 0.7;
	white-space: nowrap;
}
.tooltip-measure {
	opacity: 1;
	font-weight: bold;
}
.tooltip-static {
	background-color: #ffcc33;
	color: black;
	border: 1px solid white;
}
.tooltip-measure:before,
.tooltip-static:before {
	border-top: 6px solid rgba(0, 0, 0, 0.5);
	border-right: 6px solid transparent;
	border-left: 6px solid transparent;
	content: "";
	position: absolute;
	bottom: -6px;
	margin-left: -7px;
	left: 50%;
}
.tooltip-static:before {
	border-top-color: #ffcc33;
}
EOF
		fi

		;;&

	all | layertype)
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/Layer/Type.js
		sed -i 's/eコミのOpenLayers.Layer/eコミの/g' $f
		sed -i 's/OpenLayers.Layer.XYZTile/XYZ/g' $f
		;;&

	all | refcontentspopup)
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/view/RefContentsPopup.js
		sed -i 's/gmlFormat.read(/gmlFormat.readFeatures(/g' $f
		sed -i '/OpenLayers.Element.hide/d' $f
		;;&

	all | contentspopup)
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/view/ContentsPopup.js
		sed -i 's/stmap.dispatchEvent(stmap.EventType.successcontentsdelete, {/stmap.dispatchEvent({type: stmap.EventType.successcontentsdelete,/g' $f
		;;&

	all | model)
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/model.js
		sed -i 's/OpenLayersの投影法/ol.Mapの投影法/g' $f
		;;&

	all | pagelist)
		f=$SAIGAITASK_HOME/js/saigaitask.page.list.js
		sed -i 's/OpenLayers.Mapのdivを生成する/ol.Mapのdivを生成する/g' $f
		;;&

	all | pdf)
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/control/PdfControl.js
		echo $f
		sed -i 's/stmap.map.getProjection()/stmap.map.getView().getProjection().getCode()/g' $f
		sed -i 's/map.map.getExtent()/map.map.getView().calculateExtent()/g' $f
		
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/Layer/PdfRangeLayer.js
		echo $f
		sed -i 's/ol.layer.Vector.prototype.initialize.apply(this, \[name\]);/this._super({ source:new ol.source.Vector() });/g' $f
		sed -i '/LayerSwitcher/d' $f
		sed -i '/styleMap/,/});/d' $f
		insert_code="layer.setStyle"
		insert_on="スタイルを赤枠にする"
		grep -n "$insert_code" $f
		if [ $? -eq 1 ];then
			echo "$insert_code を $insert_on の下に追加します"
			cat > code.txt <<EOF
			layer.setStyle(
				new ol.style.Style({
					fill: new ol.style.Fill({ color: "#FFFFFF", opacity: 0.25 }),
					stroke: new ol.style.Stroke({ color: "#FF0000", opacity: 1, width: 2 })
				})
			);
EOF
			sed -i "/$insert_on/a INSERT_CODE" $f
			sed -i "/INSERT_CODE/r code.txt" $f
			sed -i "/INSERT_CODE/d" $f
			rm -f code.txt
		fi
		sed -i "s/new OpenLayers.Layer.Markers('rangeNode');/new ol.layer.Vector({ source:new ol.source.Vector() });/g" $f
		sed -i 's/new OpenLayers.Icon(stmap.icon.getURL("pointnodeIconURL"), new OpenLayers.Size(9,9), new OpenLayers.Pixel(-5,-5));/new ol.style.Icon({ src:stmap.icon.getURL("pointnodeIconURL"), size:[9,9]});/g' $f
		insert_code="printRangeNodeLayer.setStyle("
		insert_on="pointnodeIconURL"
		grep -n "$insert_code" $f
		if [ $? -eq 1 ];then
			echo "$insert_code を $insert_on の下に追加します"
			cat > code.txt <<EOF
			this.printRangeNodeLayer.setStyle(
				new ol.style.Style({ image: this.printRangeNode })
			);
EOF
			sed -i "/$insert_on/a INSERT_CODE" $f
			sed -i "/INSERT_CODE/r code.txt" $f
			sed -i "/INSERT_CODE/d" $f
			rm -f code.txt
		fi
		sed -i '/self.dragNodeMarker =/,/addInteraction(this.dragImageNodeMarker);/d' $f
		sed -i 's/clearMarkers()/getSource().clear()/g' $f
		sed -i 's/var map = this.map;/var map = this.printPreviewWindow.stmap.map;/g' $f
		sed -i 's/map.getExtent()/map.getView().calculateExtent()/g' $f
		sed -i 's/removeFeatures(\[\(.*\)\])/getSource().removeFeature(\1)/g' $f
		sed -i 's/geometry.getBounds()/getGeometry().getExtent()/g' $f
		sed -i 's/this.getPageRange(bbox).toGeometry().components\[0\].components;/(function(bbox){return [[bbox[0],bbox[1]],[bbox[0],bbox[3]],[bbox[2],bbox[3]],[bbox[2],bbox[1]],[bbox[0],bbox[1]]];})(this.getPageRange(bbox));/g' $f
		sed -i '/points\[0\].clone()/d' $f
		sed -i 's/new ol.Feature(new ol.geom.LineString(points), null,/new ol.Feature({geometry: new ol.geom.LineString(points),/g' $f
		sed -i 's/{strokeColor:"#FF0000", strokeOpacity:0.7, strokeWidth:4, cursor:'\''pointer'\''});/style: new ol.style.Style({ cursor:'\''pointer'\'', stroke:new ol.style.Stroke({color:"#FF0000", opacity:0.7, width:4}) }) });/g' $f
		sed -i 's/bbox.getWidth();/ol.extent.getWidth(bbox);/g' $f
		sed -i 's/bbox.getHeight();/ol.extent.getHeight(bbox);/g' $f
		sed -i 's/this.addFeatures(\[this.printFeature\]);/this.getSource().addFeature(this.printFeature);/g' $f
		echo moveToFront
		sed -i 's/map.setLayerIndex(layer, map.layers.length);/map.removeLayer(layer);/g' $f
		sed -i 's/map.resetLayersZIndex();/map.addLayer(layer);/g' $f
		sed -i 's/me.stmap/me.printPreviewWindow.stmap/g' $f
		sed -i 's/this.map/this.printPreviewWindow.stmap.map/g' $f
		sed -i 's/me.printPreviewWindow.stmap/this.printPreviewWindow.stmap/g' $f
		echo setPrintRangeNode
		sed -i 's/var lonLat = {};/var lonLat = [];/g' $f
		sed -i 's/getBounds()/getExtent()/g' $f
		sed -i 's/((this.dragEvent == "pdf") ? this.dragNodeMarker : this.dragImageNodeMarker), //g' $f
		sed -i 's/\[lonLat\[0\], lonLat\[1\]\]/lonLat/g' $f
		sed -i "s/tag = {math : 'y', pos : 'tl'};/tag = {math : 'xy', pos : 'tl'};/g" $f
		sed -i "s/tag = {math : 'y', pos : 'tr'};/tag = {math : 'xy', pos : 'tr'};/g" $f
		sed -i "s/tag = {math : 'y', pos : 'bl'};/tag = {math : 'xy', pos : 'bl'};/g" $f
		sed -i "s/tag = {math : 'y', pos : 'br'};/tag = {math : 'xy', pos : 'br'};/g" $f

		echo addPrintRangeNode
		sed -i 's/addPrintRangeNode : function(control, /addPrintRangeNode : function(/g' $f
		sed -i '/icon.imageDiv.style.cursor/d' $f
		sed -i 's/new OpenLayers.Marker(lonlat, icon);/new ol.Feature({ geometry: new ol.geom.Point(lonlat), image:icon });/g' $f
		sed -i 's/addMarker(marker);/getSource().addFeature(marker);/g' $f
		sed -i '/if (control) {/,/marker.dispatchEvent("mouseout");/d' $f
		sed -i '/this.moveControl = new OpenLayers.Control.DragFeature/,/});/d' $f
		insert_code="this.moveControl = new ol.interaction.Translate"
		insert_on="stmap.map.addControl(this.moveControl);"
		grep -n "$insert_code" $f
		if [ $? -eq 1 ];then
			echo "$insert_code を $insert_on の上に追加します"
			cat > code.txt <<EOF
		this.moveControl = new ol.interaction.Translate({
			layers: [this.pdfRangeLayer, this.printRangeNodeLayer],
			handleMoveEvent: function(evt){
				var self = this;
				var feature = evt.map.forEachFeatureAtPixel(evt.pixel, function(feature, layer) {
					if (self.layerFilter_(layer)) return feature;
				});
				var element = evt.map.getTargetElement();
				if (feature) {
					var cursor = "pointer";
					if (feature.cursor) cursor = feature.cursor; //feature.cursorにスタイルがセットされていた場合
					if (element.style.cursor != cursor) {
						if (this.defaultCursor_ === undefined) this.defaultCursor_ = element.style.cursor;
						element.style.cursor = cursor;
					}
				} else {
					element.style.cursor = this.defaultCursor_;
				}
			}
		});
		this.moveControl.on("translatestart", function(e){
			if (!e.features) return;
			var feature = e.features.getArray()[0];
			if (feature == self.printFeature) self.moveFeatureStart(e, feature);
			else self.nodeDragStart(feature, self.printFeature);
		});
		this.moveControl.on("translating", function(e){
			if (!e.features) return;
			var feature = e.features.getArray()[0];
			if (feature == self.printFeature) return;
			else self.nodeDrag(feature, self.printFeature);
		});
		this.moveControl.on("translateend", function(e){
			if (!e.features) return;
			var feature = e.features.getArray()[0];
			if (feature == self.printFeature) self.moveFeatureEnd(e, feature);
			else self.nodeDragComplete(self.printFeature);
		});
EOF
			sed -i "/$insert_on/i INSERT_CODE" $f
			sed -i "/INSERT_CODE/r code.txt" $f
			sed -i "/INSERT_CODE/d" $f
			rm -f code.txt
		fi
		echo  nodeDragStart
		sed -i 's/nodeDragStart : function(marker, layer)/nodeDragStart : function(feature, rangeFeature)/g' $f
		sed -i '/var feature = layer.getFeatureById/d' $f
		sed -i 's/marker/feature/g' $f
		sed -i 's/this.resizeOrigin = new ol.geom.Point(x,y);/this.resizeOrigin = [x,y];/g' $f
		sed -i 's/this.resizeOrigin.prevLon = feature.getGeometry().getCoordinates()\[0\];/var lonlat = ol.extent.getCenter(feature.getGeometry().getExtent());/g' $f
		sed -i 's/this.resizeOrigin.prevLat = feature.getGeometry().getCoordinates()\[1\];/this.resizePrev = lonlat;/g' $f
		sed -i '/選択解除と他のノードの非表示/,/印刷縮尺Selectを指定しないに変更する/d' $f
		grep "印刷縮尺Selectを指定しないに変更する" $f || sed -i '/var printscaleSelect = $("#printscale", this.pdfRangeDialog.getEl().dom);/i\\t\t\t\/\/ 印刷縮尺Selectを指定しないに変更する' $f
		sed -i 's/y = ((bounds\[1\] - bounds\[3\]) \/ 2) + bounds\[3\];/y = ((bounds[3] - bounds[1]) \/ 2) + bounds[1];/g' $f
		grep -A1 '外枠取得' $f | grep 'rangeFeature'
		if [ $? -eq 1 ];then
			echo replace 外枠取得
			sed -i '/外枠取得/,/始点取得/c INSERT_CODE' $f
			cat > code.txt <<EOF
			//外枠取得
			var bounds = rangeFeature.getGeometry().getExtent();
			//始点取得
EOF
			sed -i "/INSERT_CODE/r code.txt" $f
			sed -i "/INSERT_CODE/d" $f
			rm -f code.txt
		fi
		
		echo resizeFeature
		sed -i 's/resizeFeature : function(feature, originGeometry, lonlat, layer ,tag)/resizeFeature : function(feature, rangeFeature, tag)/g' $f
		sed -i '/var dx0 = originGeometry/,/var dy1/c\\t\t\tvar lonlat = geometry.getFirstCoordinate();' $f
		sed -i '/param originGeometry/d' $f
		sed -i '/originGeometry.prev/d' $f
		sed -i 's/var scale ;/var scale = 0;/g' $f
		grep 'if (tag.math != "x") {' $f
		if [ $? -eq 1 ];then
			echo replace resizeFeature
			sed -i '/縦ベース/,/layer.drawFeature(feature);/c INSERT_CODE' $f
			cat > code.txt <<EOF
			// 縦ベース
			if (tag.math != "x") {
				var dy0 = this.resizePrev[1] - this.resizeOrigin[1];
				if (dy0 != 0) {
					var dy1 = lonlat[1] - this.resizeOrigin[1];
					scale = dy1 / dy0;
				}
			}
			// 横ベース
			if (tag.math != "y") {
				var dx0 = this.resizePrev[0] - this.resizeOrigin[0];
				if (dx0 != 0) {
					var dx1 = lonlat[0] - this.resizeOrigin[0];
					if (scale == 0) scale = dx1 / dx0;
					//else scale = Math.max(scale, dx1 / dx0);
				}
			}
			
			if (scale <= 0 || scale == 1) return;
			
			this.resizePrev = lonlat;
			rangeFeature.getGeometry().scale(scale, scale, this.resizeOrigin);
EOF
			sed -i "/INSERT_CODE/r code.txt" $f
			sed -i "/INSERT_CODE/d" $f
			rm -f code.txt
		fi
		echo nodeDrag
		sed -i 's/nodeDrag : function(feature, layer)/nodeDrag : function(feature, rangeFeature)/g' $f
		sed -i '/var lonlat = feature.getGeometry();/d' $f
		sed -i 's/this.resizeFeature(feature, this.resizeOrigin, lonlat, layer ,feature.tag);/this.resizeFeature(feature, rangeFeature, feature.tag);/g' $f
		echo nodeDragComplete
		sed -i 's/nodeDragComplete : function(feature, layer)/nodeDragComplete : function(rangeFeature)/g' $f
		sed -i 's/this.setPrintRangeNode(((this.dragEvent == "pdf") ? this.printFeature:this.imageRangeFeature));/this.setPrintRangeNode(rangeFeature);/g' $f
		echo getRangeScale
		sed -i 's/new ol.geom.Point((bounds\[2\]+bounds\[0\])\/2, (bounds\[1\]+bounds\[3\])\/2)/new ol.geom.Point([(bounds[2]+bounds[0])\/2, (bounds[1]+bounds[3])\/2])/g' $f
		sed -i 's/new ol.geom.Point(bounds\[0\], (bounds\[1\]+bounds\[3\])\/2)/new ol.geom.Point([bounds[0], (bounds[1]+bounds[3])\/2])/g' $f
		sed -i 's/new ol.geom.Point(bounds\[2\], (bounds\[1\]+bounds\[3\])\/2)/new ol.geom.Point([bounds[2], (bounds[1]+bounds[3])\/2])/g' $f
		#lonLatPt.x, lonLatPt.y
		#left.x, left.y
		#right.x, right.y
		sed -i 's/\.x/.getFirstCoordinate()[0]/g' $f
		sed -i 's/\.y/.getFirstCoordinate()[1]/g' $f
		echo insertRange
		sed -i 's/getExtent().toBBOX()/getExtent().toString()/g' $f
		sed -i '/self.closeRangeSaveDialog();/d' $f
		echo showRangeListDialog
		sed -i 's/me.map/stmap.map/g' $f
		sed -i 's/getView().setZoomExtent(bounds.scale(0.95));/getView().fit([bounds[0]+(bounds[2]-bounds[0])*0.05, bounds[1]+(bounds[3]-bounds[1])*0.05, bounds[2]-(bounds[2]-bounds[0])*0.05, bounds[3]-(bounds[3]-bounds[1])*0.05]);/g' $f
		sed -i '/this.onRangeListSelect();/d' $f
		sed -i '/this.initRangeList();/d' $f

		echo setScaleRange
		insert_code="scaleBounds:"
		insert_on="showPrintRange:"
		grep -n "$insert_code" $f
		if [ $? -eq 1 ];then
			echo "$insert_code を $insert_on の上に追加します"
			cat > code.txt <<EOF
	scaleBounds: function(bounds, scale) {
		var geom = ol.geom.Polygon.fromExtent(bounds);
		geom.scale(scale);
		return geom.getExtent();
	},
EOF
			sed -i "/$insert_on/i INSERT_CODE" $f
			sed -i "/INSERT_CODE/r code.txt" $f
			sed -i "/INSERT_CODE/d" $f
			rm -f code.txt
		fi
		sed -i 's/bounds.scale(inputScale\/scale);/me.scaleBounds(bounds, inputScale\/scale);/g' $f
		sed -i 's/map.zoomToExtent(bounds);/map.getView().fit(bounds);/g' $f

		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/view/PrintPreviewWindow.js
		echo $f
		echo createWindow > exportImageButton > handler
		sed -i 's/\[params.bbox.split(",")\]/params.bbox.split(",").map(function(elem){ return parseFloat(elem); });/g' $f
		sed -i 's/map.getResolution()/map.getView().getResolution()/g' $f
		sed -i 's/bounds.getWidth()/ol.extent.getWidth(bounds)/g' $f
		sed -i 's/bounds.getHeight()/ol.extent.getHeight(bounds)/g' $f
		sed -i 's/bounds.transform(mapProj, wgs84Proj)/ol.proj.transformExtent(bounds, mapProj, wgs84Proj)/g' $f
		sed -i 's/wgs84ProjBounds.toBBOX();/wgs84ProjBounds.toString();/g' $f
		echo showPrintRange
		sed -i 's/bounds = \[bbox\[0\], bbox\[1\], bbox\[2\], bbox\[3\]\];/bounds = [parseFloat(bbox[0]), parseFloat(bbox[1]),parseFloat(bbox[2]), parseFloat(bbox[3])];/g' $f
		;;&

	all | measure)
		echo measure
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/view/Measure.js
		echo $f
		cat > $f <<'EOF'
/**
 *
 *  @requires SaigaiTask/Map/view.js
 *  距離面積計測機能
 */

SaigaiTask.Map.view.Measure = function() {
	this.initialize.apply(this, arguments);
};
SaigaiTask.Map.view.Measure.prototype = {

	/**
	 * @type {SaigaiTask.Map}
	 */
	map: null,

	/** 計測結果表示用 */
	measureLayer : null,

	/** 描画予定の図形種別 */
	/** 計測interaction */
	draw : null, 
	
	/** Overlays on map */
	measureTooltips : null,
	
	/**
	 * SIP4D 計測ツールダイアログ
	 * @type {jQuery.Dialog}
	 */
	dialog: null,
	dialogMode: null,

	/**
	 * 外周表示フラグ
	 * @type {Boolean}
	 */
	perimeter: false,

	listeners: null,

	closeOnContentsFormWindowDestroy: true,

	/**
	 * コンストラクタ
	 */
	initialize: function(map) {
		var me = this;
		me.map = map;
		me.map.components.measure = me;
		me.measureTooltips = [];
		me.listeners = {};
		// イベントの設定
		me.onEvent();
		me.closeDialog();
		/*
		  me.measure = Ext.create("Ext.button.Button", {
		  //text : '距離面積計測',
		  icon: map.icon.getURL("rulerIconURL"),
		  //margin : "0 5 0 5",
		  tooltip: '距離面積計測',
		  listeners: {
		  click: function() {
		  me.showMenu();
		  //me.onEvent();
		  }
		  }
		  });
		*/
	},

	isShowContentsFormWindow: function() {
		var me = this;
		var map = me.map;

		// check contentsFormWindow
		var contentsFormWindow = map.components.contentsFormWindow;
		if(typeof contentsFormWindow== "undefined") return false;
		if(contentsFormWindow == null) return false;
		//!!contentsFormWindow

		// check drawLayer
		var drawLayer = contentsFormWindow.drawToolbar.drawLayer;
		return drawLayer.layer.getVisible();
	},

	/** 各種イベントの設定**/
	onEvent : function(){
		var me = this;
		/* 計測モードで描画したものを計測 */
		if(!me.isShowContentsFormWindow()){
			// 距離を計測
			$(document).on('click','#measure_type_dist',function(){
				me.startMeasureDist();
			});
			// 面積を計測
			$(document).on('click','#measure_type_area',function(){
				me.startMeasureArea();
			});
			// 人口と世帯数表示
			$(document).on('click','#measure_type_people',function(){
				me.startMeasurePeople();
			});
		}
		/* 新規登録で描画したものを計測 */
		else{
			me.onEventContentsFormWindow();
		}
	},

	offEvent : function(){
		var me = this;
		$(document).off('click','#measure_type_dist');
		$(document).off('click','#measure_type_area');
		$(document).off('click','#measure_type_people');
	},

	/** 距離計測開始 */
	startMeasureDist : function()
	{
		var me = this;
		me.featureMode = "DIST";
		me.initMeasureLayer();
		me.setPanelVisible('DIST');
		$("#measure_dist").attr('value', "0");
		$("#measure_dist_units").attr('value', "");
		me._startMeasure(false);
	},
	/** 面積計測開始 */
	startMeasureArea : function()
	{
		var me = this;
		// 面積と人口を切り替える時は初期化しないようにする
		if(me.featureMode != "PEOPLE"){
			me.initMeasureLayer();
			me._startMeasure(true);
			$("#measure_area").attr('value', "0");
			$("#measure_area_units").attr('value', "");
		}
		me.featureMode = "AREA";
		me.setPanelVisible('AREA');
		//this.setPanelVisible('OUTER');
	},
	/** 人口数計測開始 */
	startMeasurePeople : function()
	{
		var me = this;
		// 面積と人口を切り替える時は初期化しないようにする
		if(me.featureMode != "AREA"){
			me.initMeasureLayer();
			me._startMeasure(true);
			$("#measure_people").attr('value', "0");
			$("#measure_house").attr('value', "0");
		}
		me.featureMode = "PEOPLE";
		me.setPanelVisible('PEOPLE');

	},
	startMeasureContentsForm: function() {
		var me = this;
		// ツールボックスの計測ダイアログを表示中の場合
		if(me.dialogMode=="TOOLBOX") {
			me.stopMeasure();
			me.closeOnContentsFormWindowDestroy = false;
		}
		// 計測ダイアログを新規で開いた場合
		else {
			me.closeOnContentsFormWindowDestroy = true;
		}
		// イベントを初期化
		me.onEvent();
	},
	/** SIP4D登録レイヤの計測イベント設定 */
	onEventContentsFormWindow : function()
	{
		var me = this;
		var map = me.map;
		var contentsFormWindow = map.components.contentsFormWindow;
		var drawToolbar = contentsFormWindow.drawToolbar;
		var drawLayer = drawToolbar.drawLayer;
		var features = drawLayer.drawFeatures;
		var linebtn, polygonbtn, circlebtn, modifybtn;

		for(i = 0;i < drawToolbar.tbarItems.length; i++){
			if(drawToolbar.tbarItems[i].iconCls == "draw-line-icon")
				linebtn = drawToolbar.tbarItems[i];
			if(drawToolbar.tbarItems[i].iconCls == "draw-polygon-icon")
				polygonbtn = drawToolbar.tbarItems[i];
			if(drawToolbar.tbarItems[i].iconCls == "draw-circle-icon")
				circlebtn = drawToolbar.tbarItems[i];
		}

		// ダイアログ表示済みの場合、表示内容を変更
		if(me.getActive() && me.dialogMode=="TOOLBOX") {
			me.showMenu("CONTENTSFORM");
		}

		// 登録情報ウィンドウを閉じた際のイベント
		contentsFormWindow.window.on("destroy", function() {
			if(!contentsFormWindow.destroyMeasure) {
				if(me.closeOnContentsFormWindowDestroy) {
					me.closeDialog();
				}
				else {
					// 表示内容をTOOLBOXに戻す
					me.showMenu("TOOLBOX");
				}
				// destroy済みフラグ
				contentsFormWindow.destroyMeasure = true;
			}
		});

		// DrawlayerのインタラクションにMeasureイベント追加
		if(!drawLayer.initMeasure){
			// 面・円・線の描画
			// ol.interaction.Draw
			var drawControlKeys = ["line", "freeline", "polygon", "circle"];
			for(var idx in drawControlKeys) {
				var drawControlKey = drawControlKeys[idx];
				var drawControl = drawLayer.getDrawControl(drawControlKey);
				drawControl.on('drawstart', function(evt){me.onMeasureStart(evt);}, this);
				drawControl.on('drawend', function(evt){me.onMeasureEnd(evt);}, this);
			}
			// 移動、回転、変形
			// ol.interaction.Transform
			var drawControlKeys = ["dragFeature", "selectFeature", "selectDragFeature"];
			for(var idx in drawControlKeys) {
				var drawControlKey = drawControlKeys[idx];
				var drawControl = drawLayer.getDrawControl(drawControlKey);
				drawControl.on('translatestart', function(evt){me.onMeasureStart(evt);}, this);
				drawControl.on('translateend', function(evt){me.onMeasureEnd(evt);}, this);
				drawControl.on('rotatestart', function(evt){me.onMeasureStart(evt);}, this);
				drawControl.on('rotateend', function(evt){me.onMeasureEnd(evt);}, this);
				drawControl.on('scalestart', function(evt){me.onMeasureStart(evt);}, this);
				drawControl.on('scaleend', function(evt){me.onMeasureEnd(evt);}, this);
			}
			// 編集
			// ol.interaction.Modify
			var drawControlKeys = ["modifyFeature"];
			for(var idx in drawControlKeys) {
				var drawControlKey = drawControlKeys[idx];
				var drawControl = drawLayer.getDrawControl(drawControlKey);
				drawControl.on('modifystart', function(evt){me.onMeasureStart(evt);}, this);
				drawControl.on('modifyend', function(evt){me.onMeasureEnd(evt);}, this);
			}
			

			drawLayer.layer_source_on({
				"removefeature" : function(evt) {
					// ツールチップがあれば削除
					me.removeMeasureTooltip(evt.feature);
					// ダイアログの結果表示を更新する
					var feature = evt.feature;
					if(!!feature.measure) {
						var keys = [];
						if("dist" in feature.measure) keys.push("dist");
						if("area" in feature.measure) keys.push("area");
						if("people" in feature.measure) keys.push("people");
						if("house" in feature.measure) keys.push("house");
						me.updateDialogResult(keys);
					}
				}
			});
			drawLayer.initMeasure = true;
		}
	},
	initMeasureLayer : function()
	{
		if (!this.measureLayer) {
			this.measureLayer = new ol.layer.Vector({
				source: new ol.source.Vector(),
				style: new ol.style.Style({
					fill: new ol.style.Fill({
						color: 'rgba(255, 255, 255, 0.2)'
					}),
					stroke: new ol.style.Stroke({
						color: '#ffcc33',
						width: 2
					}),
					image: new ol.style.Circle({
						radius: 7,
						fill: new ol.style.Fill({
							color: '#ffcc33'
						})
					})
				})
			});
			this.map.map.addLayer(this.measureLayer);
		}
		else this.clearResult();
		this.measureLayer.setVisible(true);
	},

	stopMeasure : function()
	{
		this.map.clickHandler_active=true;
		//ラジオを未選択に
		//$("#measure_type_dist").attr("checked", false);
		//$("#measure_type_area").attr("checked", false);
		//this.setPanelVisible();
		//$("#measure_widget").toggle();
		this._deactivateMeasure();
		if(!!this.measureLayer) this.measureLayer.setVisible(false);
		this.clearResult();
		//$('#measure').dialog('close');
	},

	clearResult: function()
	{
		// ツールチップ削除
		var measureTooltip = null;
		while((measureTooltip=this.measureTooltips.pop())!=null) {
			var feature = measureTooltip.feature;
			this.removeMeasureTooltip(feature);
		}
		// 計測レイヤのフィーチャ削除
		if(!!this.measureLayer) this.measureLayer.getSource().clear();
		//this.measureTooltips = [];
	},
	

	setPanelVisible : function(type)
	{
		var distDisplay = type=="DIST" ? "block" : "none";
		var areaDisplay = type=="AREA" ? "block" : "none";
		//var outerDisplay = type=="OUTER" ? "" : "none";
		var peopleDisplay = type=="PEOPLE" ? "block" : "none";
		var controlDisplay = type ? "block" : "none";
		$("#measure_dist_span").css('display',distDisplay);
		$("#measure_area_span").css('display',areaDisplay);
		//$("#measure_outer_span").css('display',outerDisplay);
		$("#measure_people_span").css('display',peopleDisplay);
		$("#measure_control_span").css('display',controlDisplay);
	},

	addCenterMeasure : function()
	{
		var lonlat = this.map.map.getView().getCenter();
		this._addMeasurePoint(lonlat[0], lonlat[1]);
	},
	undoMeasurePoint : function()
	{
		this._undoMeasurePoint();
	},

	////////////////////////////////
	//	計測
	/** 計測開始 */
	_startMeasure : function(area)
	{
		var me = this;

		this.map.clickHandler_active=false;

		this.map.map.removeInteraction(this.draw);
		this.addInteraction(area);
	},
	
	calcLength: function(line) {
		var length = ol.sphere.getLength(line);
		return length;
	},
	/**
	 * Format length output.
	 * @param {module:ol/geom/LineString~LineString} line The line.
	 * @return {string} The formatted length.
	 */
	formatLength : function(length) {
		// ジオメトリが渡された場合
		if (length instanceof ol.geom.LineString) {
			var line = length;
			length = this.calcLength(line);
		}
		// 2桁で丸める: (Math.round(radius * 100) / 100)
		var output;
		if (length > 100) {
			output = (Math.round(length / 1000 * 100) / 100) +
				' ' + 'km';
		} else {
			output = (Math.round(length * 100) / 100) +
				' ' + 'm';
		}
		return output;
	},
	
	calcArea: function(polygon) {
		var area = ol.sphere.getArea(polygon);
		return area;
	},
	/**
	 * Format area output.
	 * @param {module:ol/geom/Polygon~Polygon} polygon The polygon.
	 * @return {string} Formatted area.
	 */
	formatArea : function(area) {
		// ジオメトリが渡された場合
		if (area instanceof ol.geom.Polygon) {
			var polygon = area;
			area = this.calcArea(polygon);
		}
		// 2桁で丸める: (Math.round(radius * 100) / 100)
		var output;
		if (area > 10000) {
			output = (Math.round(area / 1000000 * 100) / 100) +
				' ' + 'km<sup>2</sup>';
		} else {
			output = (Math.round(area * 100) / 100) +
				' ' + 'm<sup>2</sup>';
		}
		return output;
	},
	
	calcRadius: function(circle) {
		var radius = circle.getRadius();
		return radius;
	},
	formatRadius : function(radius) {
		// ジオメトリが渡された場合
		if (radius instanceof ol.geom.Circle) {
			var circle = radius;
			radius = this.calcRadius(circle);
		}
		// 2桁で丸める: (Math.round(radius * 100) / 100)
		var output;
		if (radius > 10000) {
			output = (Math.round(radius / 1000 * 100) / 100) +
				' ' + 'km';
		} else {
			output = (Math.round(radius * 100) / 100) +
				' ' + 'm';
		}
		return output;
	},
	
	/** 距離面積計測インタラクション追加 */
	addInteraction : function(area)
	{
		var self = this;
		this.draw = new ol.interaction.Draw({
			source: this.measureLayer.getSource(),
			type: (area ? 'Polygon' : 'LineString'),
			style: new ol.style.Style({
				fill: new ol.style.Fill({
					color: 'rgba(255, 255, 255, 0.2)'
				}),
				stroke: new ol.style.Stroke({
					color: 'rgba(0, 0, 0, 0.5)',
					lineDash: [10, 10],
					width: 2
				}),
				image: new ol.style.Circle({
					radius: 5,
					stroke: new ol.style.Stroke({
						color: 'rgba(0, 0, 0, 0.7)'
					}),
					fill: new ol.style.Fill({
						color: 'rgba(255, 255, 255, 0.2)'
					})
				})
			})
		});
		this.map.map.addInteraction(this.draw);
		
		this.draw.on('drawstart', function(evt){self.onMeasureStart(evt);}, this);
		this.draw.on('drawend', function(evt){self.onMeasureEnd(evt);}, this);
	},

	/**
	 * @param feature
	 */
	createMeasureTooltip : function(feature, elOpts, overlayOpts) {
		var self = this;
		/**
		 * The measure tooltip element.
		 * @type {Element}
		 * measureTooltipElement
		 *
		 * Overlay to show the measurement.
		 * @type {module:ol/Overlay}
		 * feature.measureTooltip
		 */
	
		var insert = !feature.measureTooltipElement;
		var update = !insert;
		//if (update) {
		//feature.measureTooltipElement.parentNode.removeChild(feature.measureTooltipElement);
		//}
		if (insert) {
			feature.measureTooltipElement = document.createElement('div');
			//feature.measureTooltipElement.className = 'tooltip tooltip-measure';
			//feature.measureTooltipElement.innerHTML = html;
			if(!!elOpts) $.extend(feature.measureTooltipElement, elOpts);
			feature.measureTooltip = new ol.Overlay($.extend({
				element: feature.measureTooltipElement,
				offset: [0, -15],
				positioning: 'bottom-center'
			}, overlayOpts));
			feature.measureTooltip.feature = feature;
			self.map.map.addOverlay(feature.measureTooltip);
			self.measureTooltips.push(feature.measureTooltip);
		}
		if (update) {
			//if(!!html) feature.measureTooltipElement.innerHTML = html
			//if(!!coord) feature.measureTooltip.setPosition(coord);
			if(!!elOpts) $.extend(feature.measureTooltipElement, elOpts);
			if(!!overlayOpts) {
				for(var key in overlayOpts) {
					feature.measureTooltip.set(key, overlayOpts[key]);
				}
			}
		}
	},

	removeMeasureTooltip : function(feature) {
		var me = this;
		// ツールチップがあれば削除
		if(!!feature.measureTooltip) {
			me.measureTooltips = $.grep(me.measureTooltips, function(value) {
				return value != feature.measureTooltip;
			});
			me.map.map.removeOverlay(feature.measureTooltip);
			feature.measureTooltip = null;
			feature.measureTooltipElement = null;
		}
	},

	showMeasureTooltip : function(feature) {
		var me = this;

		var output = [];
		var measure = feature.measure;
		if("radius" in measure) output.push(lang.__("半径：")+me.formatRadius(measure.radius));
		if("area" in measure) output.push(lang.__("面積：")+me.formatArea(measure.area));
		if("perimeter" in measure) output.push(lang.__("外周：")+me.formatLength(measure.perimeter));
		if("dist" in measure) output.push(lang.__("距離：")+me.formatLength(measure.dist));
		
		// ツールチップがなければ生成
		if(feature.meastureTooltipElement==null) {
			me.createMeasureTooltip(feature, {className:'tooltip tooltip-measure', innerHTML:output.join("<br>")}, {position:measure.tooltipCoord});
		}
	},

	getActive: function() {
		// Measureの有効状態をdialog表示状態で判定
		var dialog = this.dialog;
		return !!dialog && dialog.css('display')!='none';
	},

	onMeasureStart : function(evt)
	{
		//console.log("Measure.onMeasureStart "+evt.type);
		var self = this;
		var listeners = self.listeners.onMeaureProgress = [];
		var interaction = evt.target;
		// 面・円・線の描画
		if(interaction instanceof ol.interaction.Draw) {
			var feature = evt.feature;
			var listener = feature.getGeometry().on('change', function(evt) { self.onMeasureProgress(evt, feature); });
			listeners.push(listener);
		}
		// 移動、回転、変形
		else if(interaction instanceof ol.interaction.Transform) {
			
			var listenerType = null;
			if(evt.type=="translatestart") listenerType = "translating";
			if(evt.type=="rotatestart") listenerType = "rotating";
			if(evt.type=="scalestart") listenerType = "scaling";

			// clear old listener
			if(!!interaction.onMeasureProgressListeners) {
				var clearListeners = interaction.onMeasureProgressListeners;
				for(var idx in clearListeners) {
					var clearListener = clearListeners[idx];
					interaction.un(listenerType, clearListener);
				}
				interaction.onMeasureProgressListeners = [];
			}
			
			// for-loopのためlistener初期化関数を定義
			var makeListener = function(feature) {
				var listener = function(evt) { self.onMeasureProgress(evt, feature); };
				if(!interaction.onMeasureProgressListeners) interaction.onMeasureProgressListeners=[];
				interaction.onMeasureProgressListeners.push(listener);
				return interaction.on(listenerType, listener);
			}

			//var features = evt.features;
			var features = [evt.feature];
			for(var idx in features) {
				var feature = features[idx];
				// 移動・編集の場合、ツールチップがあるので削除する
				self.removeMeasureTooltip(feature);
				var listener = makeListener(feature);
				listeners.push(listener);
			}
		}
		// 編集
		else if(interaction instanceof ol.interaction.Modify) {
			// for-loopのためlistener初期化関数を定義
			var makeListener = function(feature) {
				return feature.getGeometry().on('change', function(evt) { self.onMeasureProgress(evt, feature); });
			}

			//var features = evt.features.getArray();
			var features = self.getModifyFeatures(interaction);
			for(var idx in features) {
				var feature = features[idx];
				// 移動・編集の場合、ツールチップがあるので削除する
				self.removeMeasureTooltip(feature);
				var listener = makeListener(feature);
				listeners.push(listener);
			}
		}
	},

	/**
	 * 編集中のフィーチャのみを取得する.
	 * @param interaction {ol.interaction.Modify}
	 */
	getModifyFeatures: function(interaction) {
		var features = [];
		// evt.features.getArray() だとすべてのフィーチャのため、
		// 編集していないフィーチャも入っている。
		// 内部データのdragSegments_から編集しているフィーチャのみ取得する
		// @see handleDragEvent https://github.com/openlayers/openlayers/blob/v5.3.0/src/ol/interaction/Modify.js#L697
		var dragSegments = interaction.dragSegments_;
		for(var i=0, ii=dragSegments.length; i<ii; ++i) {
			var dragSegment = dragSegments[i];
			var segmentData = dragSegment[0];
			var feature = segmentData.feature;
			features.push(feature);
		}
		return features;
	},

	onMeasureProgress : function(evt, feature) {
		//console.log("Measure.onMeasureProgress "+evt.type);
		var self = this;
		var geom = feature.getGeometry();
		// 計測結果はフィーチャに保存する
		var measure = feature.measure = {};
		// 円の半径は常に計測
		if (geom instanceof ol.geom.Circle) {
			// 半径
			measure.radius  = self.calcRadius(geom);
			// 面積計測のため、Circle は Polygon に変換
			geom = ol.geom.Polygon.fromCircle(geom);
			measure.tooltipCoord = geom.getInteriorPoint().getCoordinates();
		}
		// 面積・距離は有効の場合に計測する
		if(self.getActive()) {
			// 面・円の面積
			if (geom instanceof ol.geom.Polygon) {
				// 面積
				measure.area = self.calcArea(geom);
				measure.tooltipCoord = geom.getInteriorPoint().getCoordinates();
				// 外周
				if(self.perimeter) {
					measure.perimeter = self.calcLength(new ol.geom.LineString(geom.getLinearRing(0).getCoordinates()));
				}
			}
			// 線の距離
			if (geom instanceof ol.geom.LineString) {
				measure.dist = self.calcLength(geom);
				measure.tooltipCoord = geom.getLastCoordinate();
			}
		}
		self.showMeasureTooltip(feature);
		//evt.stopPropagation();
		//evt.preventDefault();
	},

	onMeasureEnd : function(evt)
	{
		//console.log("Measure.onMeasureEnd "+evt.type);
		var self = this;
		var features = [];

		var interaction = evt.target;
		// 面・円・線の描画
		if(interaction instanceof ol.interaction.Draw) {
			var feature = evt.feature;
			features.push(feature);
		}
		// 移動、回転、変形
		else if(interaction instanceof ol.interaction.Transform) {
			features = evt.features;
		}
		// 編集
		else if(interaction instanceof ol.interaction.Modify) {
			//features = evt.features.getArray();
			features = self.getModifyFeatures(interaction);
		}

		for(var idx in features) {
			var feature = features[idx];
			// 移動の場合にツールチップ無い場合があるので無視する
			if(!feature.measureTooltipElement) continue;
			if(feature.measureTooltipElement.className.indexOf('tooltip-static')!=-1) continue;
			feature.measureTooltipElement.className = 'tooltip tooltip-static';
			feature.measureTooltip.setOffset([0, -7]);
			if(self.getActive()) {
				self.measureComplete(evt, feature);
			}
			// unset tooltip so that a new one can be created
			//feature.measureTooltipElement = null;
			//self.createMeasureTooltip(feature);
		}

		// onMeasureProgressリスナを解除
		var listeners = self.listeners.onMeasureProgress;
		for(var idx in listeners) {
			var listener = listeners[idx];
			ol.Observable.unByKey(listener);
		}
	},

	/** <span class="ja">計測点追加時のCallback</span><span class="en">Callback function when inserting measure point</span> */
	measureCallback : function(event)
	{
		//console.log(event);
		dijit.byId("measure_dist").set('value', Math.floor(event.measure*1000)/1000.0);
		dojo.byId("measure_dist_units").innerHTML = event.units;
		dijit.byId("measure_area").set('value', Math.floor(event.measure*1000)/1000.0);
		dojo.byId("measure_area_units").innerHTML = event.units;
	},
	/** ダブルクリックで計測完了時のCallback */
	measureComplete : function(event, feature)
	{

		var me = this;
		var self = this;
		setTimeout(function(){me._deactivateMeasure();}, 100);

		// ツールボックスで計測中の場合は、
		// 結果はダイアログに表示するので
		// ツールチップは無しにする
		if(!me.isShowContentsFormWindow()){
			me.removeMeasureTooltip(feature);
		}

		// ダイアログの結果表示を更新する
		var keys = [];
		// 距離が更新された場合
		if("dist" in feature.measure) keys.push("dist");
		// 面積が更新された場合
		if("area" in feature.measure) keys.push("area");
		me.updateDialogResult(keys);

		// Open-Xedge、人口計測
		var geom = feature.getGeometry();
		if (geom instanceof ol.geom.Circle) {
			// 面積計測のため、Circle は Polygon に変換
			geom = ol.geom.Polygon.fromCircle(geom);
		}
		if (geom instanceof ol.geom.Polygon) {
			// 描画完了時に演算する
			var polygons = me.map.getWKT(feature);
			var ajaxData = new GetDatas(SaigaiTask.contextPath+"/page/decisionsupport/JSON_WKTAreaPeople", "wkts="+polygons, SaigaiTask.csrfToken);
			ajaxData.doAjax()
				.done(function(data, statusText, jqXHR){
					// 人口
					feature.measure.people = 'people' in data ? data.people : 0;
					// 世帯数
					feature.measure.house = 'house' in data ? data.house : 0;
					
					// ツールチップに人口計測結果を追加
					if(me.featureMode == "PEOPLE" || me.isShowContentsFormWindow()){
						// 人口計測結果はspan要素をテキスト化する
						//var span = $("#measure_people_span").clone();
						// input要素を値に変換
						//$("input", span).replaceWith(function(){return $(this).val();});
						//var peopleText = span.text().trim().replace(/\n/g,'<br>');
						var peopleText = lang.__("人口(推定)：")+separateComma(feature.measure.people)+lang.__("人");
						peopleText += "<br>"+lang.__("世帯数(推定)：")+separateComma(feature.measure.house);
						var measureTooltipElement = feature.measureTooltipElement;
						measureTooltipElement.innerHTML += '<br>'+peopleText;
					}

					// ダイアログの結果表示を更新する
					var keys = ["people", "house"];
					me.updateDialogResult(keys);
				}).fail(function(jqXHR, statusText, errorThrown){
					console.log("JSON_BBOXAreaPeople is error! StatusCode=" + jqXHR.status);
				});
		}
	},

	updateDialogResult: function(keys) {
		var me = this;
		var self = this;

		// 合計値を0で初期化
		var totals = {};
		keys.forEach(function(key) {
			totals[key] = 0;
		});

		// 合計値を計算
		for(var idx in me.measureTooltips) {
			var measureTooltip = me.measureTooltips[idx];
			var feature = measureTooltip.feature;
			var measure = feature.measure;
			for(var key in totals) {
				if(key in measure) {
					totals[key] += measure[key];
				}
			}
		}
		
		// ダイアログの結果表示に合計値をセット
		for(var key in totals) {
			var total = totals[key];
			var result = 0;
			var unit = "";
			if(key=="dist") {
				var output = self.formatLength(total);
				// 数値と単位に分割
				result = output.split(" ")[0];
				unit = output.split(" ")[1];
			}
			else if(key=="area") {
				var aoutput = self.formatArea(total);
				// 数値と単位に分割
				result = aoutput.split(" ")[0];
				unit = aoutput.split(" ")[1].replace("<sup>2</sup>","");
			}
			else if(key=="people" || key=="house") {
				result = separateComma(total);
			}
			$("#measure_"+key).attr('value', result);
			$("#measure_"+key+"_units").html(unit);
		}
		
	},

	/** 計測を終了 */
	_deactivateMeasure : function()
	{
		this.map.map.removeInteraction(this.draw);
	},

	/**
	 * 距離・面積計測を行うためのメニューを表示します
	 */
	showMenu: function(type) {
		var me = this;
		var self = this;
		
		// ダイアログ初期化処理
		if($('#measure').length==0) {
			$('#content_main').append('<div id="measure" style="display:none;">');
			$('#measure').dialog({
				title: lang.__("Measure distance and area"),
				autoOpen: true,
				position: {
					my: "top",
					at: "top",
					of: window
				},
				buttons: [{
					text: lang.__("Close"),
					click: function() {
						self.closeDialog();
					}
				}],
				close: function(){
					self.closeDialog();
				}
			});
		}

		me.dialog = $('#measure');
		var isOpen = me.getActive();
		if(!isOpen) me.dialog.dialog("open");

		// type未指定の場合、ユーザがダイアログ表示
		if(!type) {
			// 登録フォームが表示されていれば登録するジオメトリの計測
			if(me.isShowContentsFormWindow()) {
				type="CONTENTSFORM";
			}
			// 登録フォームが表示されていなければ、計測用のジオメトリを描画し計測
			else type="TOOLBOX";
		}

		// ダイアログの表示内容を変更
		me.dialogMode = type;
		if(type=="TOOLBOX"){
			$('#measure').load(SaigaiTask.PageURL.baseurl + 'measure/measure/', function(responseText, textStatus, jqXHR){
				if(!me.isShowContentsFormWindow()){
					self.onEvent();
				}
			});
		}
		else if(type=="CONTENTSFORM"){
			$('#measure').load(SaigaiTask.PageURL.baseurl + 'measure/measure/', function(responseText, textStatus, jqXHR) {
				self.onEvent();
				// ラジオを消す
				$("#buttons").attr("style","display:none")
				// 距離INPUT表示
				$("#measure_dist_span").css('display',"block");
				// 面積INPUT表示
				$("#measure_area_span").css('display',"block");
				// 人口INPUT表示
				$("#measure_people_span").css('display',"block");
				// 計測結果の初期化(距離は有効数字4桁、面積は有効数字6桁)
				dist = 0;
				dist = dist.toPrecision(4);
				area = 0;
				area = area.toPrecision(6);
				$("#measure_dist").attr('value', dist);
				$("#measure_area").attr('value', area);
				$("#measure_people").attr('value', "0");
				$("#measure_house").attr('value', "0");

				// 描画済みのフィーチャがあれば計測
				var contentsFormWindow = map.components.contentsFormWindow;
				var drawToolbar = contentsFormWindow.drawToolbar;
				var features = drawToolbar.drawLayer.layer.getSource().getFeatures();
				for(var idx in features) {
					var feature = features[idx];
					var evt = {type: "showMenu"};
					me.onMeasureProgress(evt, feature);
					feature.measureTooltipElement.className = 'tooltip tooltip-static';
					feature.measureTooltip.setOffset([0, -7]);
					self.measureComplete(evt, feature);
				}
			});
		}

		$('#buttons').css('display', 'none');
	},
	closeDialog: function() {
		var me = this;
		var self = this;
		self.stopMeasure();
		self.offEvent();
		$('#measure').dialog('destroy');
		$('#measure').remove();
		self.dialog = null;
		me.closeOnContentsFormWindowDestroy = true;
		me.dialogMode = null;
	}
}

// Ajax用クラス
function GetDatas(){
	this.initialize.apply(this, arguments);
}
GetDatas.prototype = {
	initialize : function(url, param, token){
		this.url = url;
		this.param = param;
		this.token = token;
	},
	doAjax : function(){
		var jqXHR = $.ajax({
			url : this.url,
			headers: {"X-CSRF-Token":this.token},
			dataType : "json",
			data : this.param,
			contentType: "application/x-www-form-urlencoded; charset=UTF-8"
		});
		return jqXHR.promise();
	}
}

/*
 * 数値のカンマ区切り(正規表現)
 */
function separateComma(num){
	return String(num).replace( /(\d)(?=(\d\d\d)+(?!\d))/g, '$1,');
}
EOF
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/view/ContentsFormWindow.js
		sed -i 's/new SaigaiTask.Map.view.Measure(stmap)/me.stmap.components.measure/g' $f
		sed -i 's/measure.stopMeasure();/if(!!measure) measure.startMeasureContentsForm();/g' $f
		;;&

	all | submap)
		echo "submap"
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/view/MainPanel.js
		echo $f
		sed -i '/ズームバーをズームだけにする/,/LayerSwitcher()/c\\t\t\tsubmap.setCenter(map.getCenter(), map.map.getView().getZoom());' $f
		sed -i 's/me.stmap.map/me.map.map/g' $f
		sed -i 's/addInteraction/addControl/g' $f
		sed -i 's/removeInteraction/removeControl/g' $f
		sed -i 's/src.events.on/src.on/g' $f
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/control/SyncControl.js
		cat > $f <<'EOF'
/**
 * 複数地図の同期を制御するクラスです.
 * @requires SaigaiTask/Map/control.js
 */
SaigaiTask.Map.control.SyncControl = new SaigaiTask.Class(ol.control.Control, {

	/**
	 * @type {SaigaiTask.Map}
	 */
	stmap: null,

	/**
	 * 中心位置を同期するかどうかのフラグ
	 * @type {Boolean}
	 */
	syncCenter: true,

	/**
	 * 縮尺を同期するかどうかのフラグ
	 * @type {Boolean}
	 */
	syncZoom: true,

	/**
	 * 同期グループ
	 * @type {Array<Map>}
	 */
	group: null,

	/**
	 * 同期状態
	 * @type {Object}
	 */
	state: null,

	initialize: function(stmap) {

		this._super({element:document.createElement("div")});

		var me = this;
		me.stmap = stmap;
		me.group = [stmap];
		me.state = {
			/** 移動中 */
			moving: false
		};

		var olmap = stmap.map;
		olmap.on({
			"moveend": function() {
				me.moveEnd();
			},
			"moveend": function() {
				me.zoomEnd();
			}
		});

		me.isZoomEnd_zoom = olmap.getView().getZoom();
		olmap.on("moveend", function(evt){
			if(me.isZoomEnd()) {
				me.zoomEnd();
			}
			else {
				me.moveEnd();
			}
		});

	},

	isZoomEnd: function() {
		var me = this;
		var stmap = me.stmap;
		var olmap = stmap.map;
		var zoom = olmap.getView().getZoom();
		try {
			return me.isZoomEnd_zoom != zoom;
		}
		finally {
			me.isZoomEnd_zoom = zoom;
		}
	},

	getActive: function() {
		// 地図にaddControl済みならactive
		return !!this.getMap();
	},

	/**
	 * グループをマージして1つにします
	 * @param {SaigaiTask.Map.control.SyncControl}
	 */
	mergeGroup: function(syncControl) {
		var me = this;
		var concatGroup = me.group.concat(syncControl.group);
		me.group = syncControl.group = concatGroup;
		syncControl.state = me.state;
	},

	/**
	 * グループから取り除きます
	 * @param {SaigaiTask.Map.control.SyncControl}
	 */
	removeGroup: function(syncControl) {
		var me = this;
		me.group = jQuery.grep(me.group, function(value) {
			return value != syncControl.stmap;
		});
	},

	/**
	 * 地図移動時のハンドラです.
	 */
	moveEnd: function() {
		var me = this;
		var state = me.state;
		if(me.getActive() && state.moving==false) {
			state.moving = true;
			//console.log("move end");
			var group = me.group;
			for(var idx in group) {
				var stmap = group[idx];
				// 動かした地図自身なら同期処理はやる必要がない.
				if(me.stmap==stmap) continue;
				// 中心位置を同期
				var center = me.stmap.getCenter();
				//console.log(center);
				stmap.setCenter(center);
				//console.log(stmap.getCenter());
			}
			state.moving = false;
		}
	},

	/**
	 * 地図移動時のハンドラです.
	 */
	zoomEnd: function() {
		var me = this;
		var state = me.state;
		if(me.getActive() && state.moving==false) {
			state.moving = true;
			var group = me.group;
			for(var idx in group) {
				var stmap = group[idx];
				// 動かした地図自身なら同期処理はやる必要がない.
				if(me.stmap==stmap) continue;
				var center = me.stmap.getCenter();
				// ズームレベルを同期
				// resolution(解像度)でやるべき？
				var zoom = me.stmap.map.getView().getZoom();
				stmap.setCenter(center, zoom);
			}
			state.moving = false;
		}
	}
});
EOF
		;;&

	all | home)
		echo home
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		echo $f
		sed -i 's/homeLocation.center.equals(center)/(JSON.stringify(homeLocation.center)==JSON.stringify(center))/g' $f
		insert_code="ズームコントロールにホームボタンを追加"
		insert_on="マウス位置の座標を取得"
		grep -n "$insert_code" $f
		if [ $? -eq 1 ];then
			echo "$insert_code を $insert_on の上に追加します"
			cat > code.txt <<EOF
		// ズームコントロールにホームボタンを追加
		me.map.getControls().forEach(function(control) {
			if(control instanceof ol.control.Zoom) {
				// Home Button
				var button=document.createElement("button");
				button.className="ol-zoom-out";
				button.type="button";
				button.title="Zoom out";
				button.style["text-align"]="center";
				//button.innerText=String.fromCodePoint(0x1f3e0);
				button.innerHTML='<img'+
					' src="'+SaigaiTask.contextPath+'/js/SaigaiTaskJS5/css/images/zoom-world-mini.png"'+
					' title="'+lang.__("Move to the initial display position.")+'"'+
					' alt="'+String.fromCodePoint(0x1f3e0)+'"'+
					' style="width:17px; height:17px;">';
				button.onclick = function() {
					me.map.zoomWorld();
				};
				// ZoomIn(+)とZoomOut(-)の間に追加する
				var zoomOutButton = control.element.getElementsByClassName("ol-zoom-out")[0];
				control.element.insertBefore(button, zoomOutButton);
			}
		});

EOF
			sed -i "/$insert_on/i INSERT_CODE" $f
			sed -i "/INSERT_CODE/r code.txt" $f
			sed -i "/INSERT_CODE/d" $f
			rm -f code.txt
		fi
		sed -i '/SaigaiTask.Map.extendZoom/,/^};/d' $f
		sed -i '/PanZoom/d' $f
		;;&

	all | map)
		echo scaleline
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		echo $f
		sed -i '/縮尺バーを表示/d' $f
		sed -i '/ScaleLine/d' $f
		;;&

	all | map)
		echo attribution
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		echo $f
		sed -i '/帰属先を表示/d' $f
		sed -i '/OpenLayers.Control.Attribution/d' $f
		echo LayerScale
		sed -i '/Layer Scale/d' $f
		echo getLayerScale
		sed -i '/レイヤの標準スケールを返却 設定されていない場合は/d' $f
		sed -i '/getLayerScale:/,/},/d' $f
		echo getLayerScaleZoom
		sed -i '/縮尺に応じたズームレベルを返却/d' $f
		sed -i '/getLayerScaleZoom:/,/},/d' $f
		echo ol.Mapラッパーメソッド
		sed -i 's/コントローラをOpenLayersに追加する/コントローラをMapに追加する/g' $f
		echo toMapResolution
		sed -i 's/OpenLayers.INCHES_PER_UNIT.dd/ol.proj.Units.METERS_PER_UNIT.degrees/g' $f
		sed -i 's/OpenLayers.INCHES_PER_UNIT\[this.map.units\]/ol.proj.Units.METERS_PER_UNIT[this.mapProj.getUnits()]/g' $f
		echo ol.Map option
		sed -i '/issues\/1302/,/フィルタ有地図画面で発生していた/d' $f
		;;&

	all | geoutil)
		echo geoutil
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/util/GeoUtil.js
		deleteFile $f
		sed -i '/GeoUtil.js/d' $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask.js
		;;&

	all | selectfeature)
		echo selectefature
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/control/SelectFeatureControl.js
		echo $f
		sed -i 's/evt.shiftKey/evt.originalEvent.shiftKey/g' $f
		echo "me.layer"
		insert_code="強調表示レイヤの初期化処理"
		insert_on="強調表示レイヤの登録"
		grep -n 'me.layer = new ol.layer.Vector("Selected Feature Layer", {' $f
		if [ $? -eq 0 ];then
			sed -i '/me.layer = new ol.layer.Vector("Selected Feature Layer", {/,/});/d' $f
			echo "$insert_code を $insert_on の下に追加します"
			cat > code.txt <<EOF
		me.layer = new ol.layer.Vector({
			source: new ol.source.Vector(),
			style: new ol.style.Style({
				fill: new ol.style.Fill({color:[255,255,255,0.5]}),
				stroke: new ol.style.Stroke({color:"#FFFF00", width:2}),
				image: new ol.style.Icon({src:stmap.icon.getURL("selectingIconURL"), size:[19,32], anchor:[0.5,1]}),
				text: new ol.style.Text({font:this.FONTTYPE+" "+this.FONTSIZE+"px "+this.FONTFAMILY, offsetX:0, offsetY:0, padding:[2,2,2,2], textAlign:"left", textBaseline:"top"})
			})
		});
EOF
			sed -i "/$insert_on/a INSERT_CODE" $f
			sed -i "/INSERT_CODE/r code.txt" $f
			sed -i "/INSERT_CODE/d" $f
			rm -f code.txt
		fi
		sed -i 's/me.layer.refresh();/me.layer.getSource().refresh();/g' $f
		allJavaScript | xargs sed -i 's/centroid.x/centroid[0]/g'
		allJavaScript | xargs sed -i 's/centroid.y/centroid[1]/g'
		grep "center = ol.proj.transform" $f || sed -i 's/ol.proj.transform(center/center = ol.proj.transform(center/g' $f
		sed -i 's/layer.removeFeatures(\[feature\])/layer.getSource().removeFeature(feature)/g' $f
		sed -i '/APIProperty: events/,/OpenLayers.Layer.events/d' $f
		;;&

	all | map)
		echo toFront
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		echo $f
		grep 'removeLayer' $f
		if [ $? -eq 1 ];then
			sed -i '/toFront:/,/},/c INSERT_CODE' $f
			cat > code.txt <<EOF
	toFront: function(layer) {
		var me = this;
		var map = me.map;
		map.removeLayer(layer);
		map.addLayer(layer);
	},
EOF
			sed -i "/INSERT_CODE/r code.txt" $f
			sed -i "/INSERT_CODE/d" $f
			rm -f code.txt
		fi
		;;&

	all | map)
		echo delete alllayerloadend
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		echo $f
		sed -i '/レイヤ追加時の共通処理/,/^		});/d' $f
		f=$SAIGAITASK_HOME/js/saigaitask.page.map.js
		sed -i '/"alllayerloadend":/,/},/d' $f
		;;&

	all | sessionlayout)
		echo sessionlayout
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/control/SessionLayout.js
		deleteFile $f
		sed -i '/SessionLayout.js/d' $SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask.js
		;;&

	all | map)
		echo map
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		echo $f
		sed -i 's/OpenLayers.Layer または SaigaiTask.Map.Layer.LayerInfo/ol.layer.Layer または SaigaiTask.Map.Layer.LayerInfo/g' $f
		sed -i 's/KMLLayer は OpenLayers.Control.SelectFeature に追加するため、addLayerの必要なし/KMLLayer はKMLレイヤ内部で追加済みのため、addLayerの必要なし/g' $f
		;;&

	all | map)
		echo map
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		echo $f
		sed -i '/WFSProxyの初期化/d' $f
		sed -i '/OpenLayers.ProxyHost/d' $f
		echo addWFSLayer
		grep 'addWFSLayer: function(url, featureType, featureNS, filter, styleMap){' $f
		if [ $? -eq 0 ];then
			sed -i '/addWFSLayer: function(url, featureType, featureNS, filter, styleMap){/,/^	},/c INSERT_CODE' $f
			cat > code.txt <<EOF
	addWFSLayer: function(url, featureType, featureNS, filter, style){
		var me = this;

		var vectorSource = new ol.source.Vector({
			format: new ol.format.GeoJSON(),
			loader: function(extent, resolution, projection) {
				var proj = projection.getCode();
				var proxyURL = me.api.url.wfsProxyURL+encodeURIComponent(url);
				var featureRequest = new ol.format.WFS().writeGetFeature({
					srsName: 'EPSG:'+me.epsg,
					featureNS: featureNS,
					//featurePrefix: featureNS,
					featureTypes: [featureType],
					outputFormat: 'application/json',
					geometryName: 'the_geom',
					bbox: extent,
					filter: filter
				});
				var body = new XMLSerializer().serializeToString(featureRequest);
				var xhr = new XMLHttpRequest();
				xhr.open('POST', proxyURL);
				var onError = function() {
					//vectorSource.removeLoadedExtent(extent);
				}
				xhr.onerror = onError;
				xhr.onload = function() {
					if (xhr.status == 200) {
						vectorSource.addFeatures(
							vectorSource.getFormat().readFeatures(xhr.responseText));
					} else {
						onError();
					}
				}
				xhr.send(body);
			},
			strategy: ol.loadingstrategy.bbox
		});

		var wfs = new ol.layer.Vector({
			source: vectorSource,
			style: style
		});
		this.map.addLayer(wfs);
		return wfs;
	},
EOF
			sed -i "/INSERT_CODE/r code.txt" $f
			sed -i "/INSERT_CODE/d" $f
			rm -f code.txt
		fi
		echo addContentsWFSLayer
		sed -i '/@param fids/d' $f
		sed -i 's/fids,//g' $f
		sed -i '/OpenLayers.Filter.FeatureId/d' $f
		sed -i '/fids =/d' $f
		sed -i '/if(fids!=null) {/,/		}/d' $f
		grep 'filter = new OpenLayers.Filter.Logical({' $f
		if [ $? -eq 0 ];then
			sed -i '/filter = new OpenLayers.Filter.Logical({/,/			});/c INSERT_CODE' $f
			cat > code.txt <<EOF
			filter = ol.format.filter.and(
				ol.format.filter.lessThanOrEqualTo("time_from", iso8601Time),
				ol.format.filter.greaterThanOrEqualTo("time_to", iso8601Time)
			);
EOF
			sed -i "/INSERT_CODE/r code.txt" $f
			sed -i "/INSERT_CODE/d" $f
			rm -f code.txt
		fi
		sed -i 's/styleMap/style/g' $f
		sed -i '/if(style==null) {/,/^		}/d' $f
		;;&

	all | singleclick)
		echo singleclick
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map/Layer/DrawLayer.js
		echo $f
		sed -i '/new OpenLayers.Handler.Click/,/		);/c INSERT_CODE' $f
		grep 'INSERT_CODE' $f
		if [ $? -eq 0 ];then
			cat > code.txt <<'EOF'
		me.singlePointMoveClickHandler = stmap.addSingleClickHandler(function(evt) {
			var lonlat = evt.coordinate;
			var ret = me.moveSinglePoint(lonlat);
			var feature = ret.feature;
			$("."+feature.fid).change();
			return ret;
		});
EOF
			sed -i "/INSERT_CODE/r code.txt" $f
			sed -i "/INSERT_CODE/d" $f
			rm -f code.txt
		fi
		sed -i 's/me.*\.un("singleclick", \(.*.singlePointMoveClickHandler\).*/\1.setActive(false);/g' $f
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		echo $f
		insert_code='addSingleClickHandler:'
		insert_on="onMapClick:"
		grep -n "$insert_code" $f
		if [ $? -eq 1 ];then
			echo "$insert_code を $insert_on の上に追加します"
			cat > code.txt <<EOF
	addSingleClickHandler: function(listener) {
		var me = this;
		var handler = {};
		handler.listener = listener;
		handler.type = 'singleclick';
		handler.active = null;
		handler.getActive = function() { return handler.active; };
		handler.setActive = function(active) {
			handler.active = active;
			if(handler.active) me.map.on(handler.type, handler.listener);
			else me.map.un(handler.type, handler.listener);
		};
		handler.setActive(true);
		return handler;
	},

EOF
			sed -i "/$insert_on/i INSERT_CODE" $f
			sed -i "/INSERT_CODE/r code.txt" $f
			sed -i "/INSERT_CODE/d" $f
			rm -f code.txt
		fi
		sed -i '/new OpenLayers.Handler.Click/,/me.clickHandler_active = true;/c INSERT_CODE' $f
		grep 'INSERT_CODE' $f
		if [ $? -eq 0 ];then
			cat > code.txt <<'EOF'
		me.clickHandler = me.addSingleClickHandler(function(evt) {
			me.onMapClick(evt);
		});
EOF
			sed -i "/INSERT_CODE/r code.txt" $f
			sed -i "/INSERT_CODE/d" $f
			rm -f code.txt
		fi
		insert_code='if(!this.clickHandler.getActive()) return;'
		insert_on="onMapClick:"
		grep -n "$insert_code" $f
		if [ $? -eq 1 ];then
			echo "$insert_code を $insert_on の下に追加します"
			cat > code.txt <<EOF
		$insert_code

EOF
			sed -i "/$insert_on/a INSERT_CODE" $f
			sed -i "/INSERT_CODE/r code.txt" $f
			sed -i "/INSERT_CODE/d" $f
			rm -f code.txt
		fi
		sed -i '/.*.clickHandler_active) return;/d' $f
		allJavaScript | xargs sed -i 's/clickHandler_active=\(.*\);/clickHandler.setActive(\1);/g' $f
		allJavaScript | xargs sed -i 's/me.*on(.singleclick., \(.*.singlePointMoveClickHandler\).*/\1.setActive(true);/g'
		;;&

	all | decision)
		echo decision
		f=$SAIGAITASK_HOME/js/saigaitask.page.decisionSupport.js
		echo $f
		sed -i 's/\/\/ OpenLayers/\/\/ ol.Map/g' $f
		sed -i 's/new OpenLayers.Layer.Vector(lang.__("Decision support"))/new ol.layer.Vector({source:new ol.source.Vector()})/g' $f
		sed -i 's/layer.redraw()/layer.getSource().refresh()/g' $f
		sed -i 's/wktFormat.read(/wktFormat.readFeature(/g' $f
		sed -i '/layer.styleMap = new ol.style.Style();/,/layer.getStyle() = style;/c INSERT_CODE' $f
		grep 'INSERT_CODE' $f
		if [ $? -eq 0 ];then
			cat > code.txt <<'EOF'
			var editingImage = new ol.style.Icon({src:stmap.icon.getURL("editingIconURL"), size:[19,32], anchor:[0.5,1]});
			var selectingImage = new ol.style.Icon({src:stmap.icon.getURL("selectingIconURL"), size:[19,32], anchor:[0.5,1]});
			layer.setStyle(new ol.style.Style({
				fill: new ol.style.Fill({color:[255,255,255,0.4]}),
				stroke: new ol.style.Stroke({color:"#0000FF", width:2}),
				image: editingImage,
				text: new ol.style.Text({font:this.FONTTYPE+" "+this.FONTSIZE+"px "+this.FONTFAMILY, offsetX:0, offsetY:0, padding:[2,2,2,2], textAlign:"left", textBaseline:"top"})
			}));
EOF
			sed -i "/INSERT_CODE/r code.txt" $f
			sed -i "/INSERT_CODE/d" $f
			rm -f code.txt
		fi
		sed -i '/コントロール追加/,/addInteraction(selectFeature);/d' $f
		sed -i "/feature.style = new Object();/,/}/c\\\t\t\t\t\t\t\tfeature.setStyle(layer.getStyle().clone());" $f
		sed -i "s/feature.style\['externalGraphic'\] = stmap.icon.getURL(\"selectingIconURL\");/feature.getStyle().setImage(selectingImage);/g" $f
		;;&

	all | map)
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask/Map.js
		echo $f
		echo redrawContentsLayer
		grep 'var reloaded = !!layer ? me.redrawLayer(layer) : false;' $f
		if [ $? -eq 1 ];then
			sed -i '/if($.isNumeric(obj)) {/,/^		}/c INSERT_CODE' $f
			cat > code.txt <<'EOF'
		if($.isNumeric(obj)) {
			var ecommapIdx = obj;
			var ecommap = me.ecommaps[ecommapIdx];
            var reloadedLayers = []; // 処理済み
		    var layerInfos = ecommap.contentsLayers;
		    for(var idx in layerInfos) {
			    var contentsLayerInfo = layerInfos[idx];
			    var layer = "getLayer" in contentsLayerInfo ? contentsLayerInfo.getLayer() : null;
			    // 処理済みの場合
			    if(layer!=null && reloadedLayers.indexOf(layer)!=-1) {
				    continue;
				}
			    else reloadedLayers.push(layer);
			    // リロード
			    var reloaded = !!layer ? me.redrawLayer(layer) : false;
			    // リロードできなかった場合は、子レイヤのリロードを行う
			    if(!reloaded) {
				    for(var idx in contentsLayerInfo.children) {
					    var child = contentsLayerInfo.children[idx];
					    var childLayer = "getLayer" in child ? child.getLayer() : null;
					    // 処理済みの場合
					    if(reloadedLayerInfos.indexOf(childLayer)!=-1) {
						    continue;
						}
					    else reloadedLayerInfos.push(childLayer);
					    // リロード
					    reloaded = me.redrawLayer(childLayer);
					}
				}
			}
		}
EOF
			sed -i "/INSERT_CODE/r code.txt" $f
			sed -i "/INSERT_CODE/d" $f
			rm -f code.txt
		fi
		;;&
	all | compressjs)
		f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/build/compress_js.sh
		sed -i "s/python /python2 /g" $f
		;;&
esac


echo "jsdoc の修正"
allJavaScript | xargs sed -i 's/{OpenLayers.Geometry}/{ol.geom.Geometry}/g'
allJavaScript | xargs sed -i 's/{OpenLayers.Layer}/{ol.layer.Layer}/g'
allJavaScript | xargs sed -i 's/{OpenLayers.Layer.Layer}/{ol.layer.Layer}/g'
allJavaScript | xargs sed -i '/{OpenLayers.Events}/d'
allJavaScript | xargs sed -i 's/OpenLayersを利用した地図クライアントのクラス/ol5を利用した地図クライアントのクラス/g'
allJavaScript | xargs sed -i 's/OpenLayersのイベントクラス/イベントクラス/g'
allJavaScript | xargs sed -i 's/OpenLayersの投影法のEPSGコード/地図投影法のEPSGコード/g'
allJavaScript | xargs sed -i 's/OpenLayersにしたい divのID/地図表示する divのID/g'
allJavaScript | xargs sed -i 's/OpenLayers オブジェクト/ol.Mapオブジェクト/g'
allJavaScript | xargs sed -i 's/@type {Object.<String, OpenLayers.Control>}/@type {Object.<String, ol.control.Control>}/g'
allJavaScript | xargs sed -i 's/初期化 OpenLayersを準備する/初期化/g'
allJavaScript | xargs sed -i 's/@param {String} div OpenLayersにしたい divのID./@param {String} div 地図表示する divのID./g'


echo "/js/SaigaiTaskJS5/lib/SaigaiTask.js の調整"
f=$SAIGAITASK_HOME/js/SaigaiTaskJS5/lib/SaigaiTask.js
sed -i '/OpenLayers/d' $f
allJavaScript | xargs sed -i 's/kmlFormat.read(kmlString)/kmlFormat.readFeatures(kmlString, {dataProjection:"EPSG:4326", featureProjection:me.stmap.map.getView().getProjection()})/g'
allJavaScript | xargs sed -i 's/ayer\.addFeatures/ayer.getSource().addFeatures/g'

echo "OpenLayersキーワード検索"
allJavaScript | xargs grep "OpenLayers"
allJavaScript | xargs grep "OpenLayers" | wc -l

echo "TODO: clone()"
#allJavaScript | xargs grep "clone()"
#allJavaScript | xargs grep "clone()" | wc -l

