// map2.js の OpenLayers 6 版

var mapobj_header;

var initMyMap = function(id, searchcallback) {
	var minzoomlevel = 4;
	var maxzoomlevel = 15;
	var mapobj;

	var search = new ol.interaction.SearchBox({
	    afterSearchBox: function(b) {
            addPolygonFromBounds(b, mapobj);
        }
    });

	var view = new ol.View({
		center: ol.proj.fromLonLat([136.9, 36]),
		projection: 'EPSG:3857',
		zoom: 5,
		constrainResolution: true,
		maxZoom: maxzoomlevel,
		minZoom: minzoomlevel
	});
    mapobj = new ol.RangeMap({
		target: document.getElementById(id),
		view: view,
		controls_: [],
		interactions: ol.interaction.defaults({
			altShiftDragRotate: false,
			pinchRotate: false
		}).getArray().concat([
			search
		]),
	});
    search.deactivate();
	mapobj.addLayer(new ol.layer.Tile({
		source: new ol.source.XYZ({
			url: "http://cyberjapandata.gsi.go.jp/xyz/std/{z}/{x}/{y}.png",
			attributions: ["<a href='http://maps.gsi.go.jp/development/ichiran.html' target='_blank'>" + lang.__("Geographical Survey Institute Tile") + "</a>"],
			maxzoom: 18
		}),
		visible: true
	}));
	mapobj.addLayer(new ol.layer.Tile({
		source: new ol.source.XYZ({
			url: "http://tile.openstreetmap.org/{z}/{x}/{y}.png",
			attributions: ["map data &copy; <a href='http://osm.org/copyright' target='_blank'>OpenStreetMap</a> contributors"],
			maxzoom: 18
		}),
		visible: false
	}));
	mapobj.searchBoxControl = search;
 	return mapobj;
};
var analizeZoomLevel = function(left, bottom, right, top, map) {
	/*
    var gmap = map.getLayersByName("google");
    if (gmap.length == 0)
        return;
    var b = new OpenLayers.Bounds(left, bottom, right, top).transform(new OpenLayers.Projection("EPSG:4326"), new OpenLayers.Projection("EPSG:900913"));
    var w = map.div.clientWidth?map.div.clientWidth:map.div.offsetWidth;
    var h = map.div.clientHeight?map.div.clientHeight:map.div.offsetHeight;
    var dw = b.right - b.left;
    var dh = b.top - b.bottom;
    var level = 0;
    for (var i=maxzoomlevel; minzoomlevel<=i; i--) {
        if ((w-10)*gmap[0].RESOLUTIONS[i] < dw || (h-10)*gmap[0].RESOLUTIONS[i] < dh) {
            continue;
        }
        level = i;
        break;
    }
    level = level - minzoomlevel;
    return level;
	*/
};

// ol.Map のサブクラス
ol.RangeMap = function SearchBox(option) {
	ol.Map.call(this, option);
};
ol.inherits(ol.RangeMap, ol.Map);
ol.RangeMap.prototype.getBounds = function() {
	var vector = getVectorLayer(this)
	if (!vector.length)
		return null;
	var features = vector[0].getSource().getFeatures();
	if (!features.length)
		return null;
	var bounds = features[0].getGeometry().transform("EPSG:3857", "EPSG:4326").getExtent();
	return { left: bounds[0], bottom: bounds[1], right: bounds[2], top: bounds[3] };
};
ol.RangeMap.prototype.setCenterByLonlat = function(center, zoom) {
	if (zoom != null)
		this.getView().setZoom(zoom);
	this.getView().setCenter(ol.proj.fromLonLat(center));
};
// OpenLayers 2 との互換用
ol.RangeMap.prototype.layers = [0, 1];
ol.RangeMap.prototype.setBaseLayer = function(layer) {
	var layers = this.getAllLayers();
	layers[0].setVisible(layer == 0);
	layers[1].setVisible(layer == 1);
};

// ol.interaction.DragBox のサブクラス
ol.interaction.SearchBox = function SearchBox(option) {
	var self = this;
	ol.interaction.DragBox.call(this);
	this.on('boxstart', function(evt) {
		self.start = evt.coordinate;
	});
	this.on('boxend', function(evt) {
		var bounds = [
			Math.min(self.start[0], evt.coordinate[0]),
			Math.min(self.start[1], evt.coordinate[1]),
			Math.max(self.start[0], evt.coordinate[0]),
			Math.max(self.start[1], evt.coordinate[1])
		];
		option.afterSearchBox(bounds);
	});
};
ol.inherits(ol.interaction.SearchBox, ol.interaction.DragBox);
// OpenLayers 2 との互換用
ol.interaction.SearchBox.prototype.activate = function() {
	this.setActive(true);
};
ol.interaction.SearchBox.prototype.deactivate = function() {
	this.setActive(false);
};
$('head').append('<style> .ol-dragbox { border-color: red; border-width: 2px; } </style>');

var initVectorLayer = function(map) {
    var vector = getVectorLayer(map);
    if (!vector || vector.length == 0) {
        vector = new ol.layer.Vector({
			source: new ol.source.Vector(),
			style: new ol.style.Style({
				fill: new ol.style.Fill({
					color: 'rgba(255,160,0,0.4)',
				}),
				stroke: new ol.style.Stroke({
					color: 'rgba(255,160,0,1.0)',
				}),
			})
        });
        map.addLayer(vector);
    }
    return vector;
};
var addPolygonFromRect = function(left, bottom, right, top, map) {
    var b = [left, bottom, right, top];
	b = ol.proj.transformExtent(b, "EPSG:4326", "EPSG:3857");
    addPolygonFromBounds(b, map);
};
var addPolygonFromBounds = function(bounds, map) {
	var feature = new ol.Feature({
		geometry: ol.geom.Polygon.fromExtent(bounds)
	});
	addPolygon(feature, map);
};
var addPolygon = function(feature, map) {
    initVectorLayer(map);
    removePolygon(map);
    var vector = getVectorLayer(map);
    if (vector && vector.length == 1) {
        vector[0].getSource().addFeatures([feature]);
    }
};
var removePolygon = function(map) {
    var vector = getVectorLayer(map);
    if (vector && vector.length == 1) {
        vector[0].getSource().clear();
    }
};
var getSearchBoxControl = function(map) {
	return [map.searchBoxControl];
};
var getVectorLayer = function(map) {
	var layers = [];
	map.getAllLayers().forEach(function(layer) {
		if (layer instanceof ol.layer.Vector)
			layers.push(layer);
	});
	return layers;
};

var WKTPOLYGONPATTERN = /POLYGON\(\(([0-9\.]+ +[0-9\.]+ *, *){4}[0-9\.]+ +[0-9\.]{1,} *\)\)/i;
var BBOXPATTERN = /([0-9\.]+ *, *){3}[0-9\.]+ */i;

var isWKTPolygon = function(wkt) {
	return wkt.match(WKTPOLYGONPATTERN);
}

var isBBox = function(bBox) {
	return bBox.match(BBOXPATTERN);
}

var parseWKTPologon = function(wkt) {
	if (isWKTPolygon(wkt)) {
		wkt = wkt.replace(/POLYGON\(\(|\)\)/i, "");
		var parts = wkt.split(",");
		var i;
		for (i = 0; i < parts.length; i++) {
			parts[i] = parts[i].trim();
			parts[i] = parts[i].replace(/  /, " ");
		}

		var box = {left:0, right:0, top:0, bottom:0};

		if (parts.length == 5) {
			var tokens = parts[0].split(" ");
			box.left = parseFloat(tokens[0]);
			box.top = parseFloat(tokens[1]);

			tokens = parts[2].split(" ");
			box.right = parseFloat(tokens[0]);
			box.bottom = parseFloat(tokens[1]);

			return box;
		}
		else
			return null;
	}
	else
		return null;
}

var parseBBox = function(bBox) {
	if (isBBox(bBox)) {
		bBox = bBox.replace(/ /, "");
		var tokens = bBox.split(",");
		var box = {left:0, right:0, top:0, bottom:0};

		if (tokens.length == 4) {
			box.left = parseFloat(tokens[0]);
			box.top = parseFloat(tokens[1]);
			box.right = parseFloat(tokens[2]);
			box.bottom = parseFloat(tokens[3]);
			return box;
		}
		else
			return null;
	}
	else
		return null;
}

var rangeMapGetBounds = function(map) {
	var vector = getVectorLayer(map)
    var bounds = vector[0].getSource().getFeatures()[0].getGeometry().transform("EPSG:3857", "EPSG:4326").getExtent();
	return { left: bounds[0], bottom: bounds[1], right: bounds[2], top: bounds[3] };
}
