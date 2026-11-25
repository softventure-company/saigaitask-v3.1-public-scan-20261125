
SaigaiTask.UtmCoord = {

	/** UTM表記のチェック */
	checkUtm: function(utm, center, menuid, nDigits, callback) {
		var url = SaigaiTask.contextPath + '/page/map/utmcheck';
		var data = {
			text: utm,
			menuid: menuid,
			center: center,
			ndigits: nDigits
		};
		$.ajax({
			dataType: "json",
			type: "POST",
			cache: false,
			url: url,
			data: data,
			success: function(result) {
				if(!result.success) {
					alert("ERROR: "+ (result.msg ? result.msg : ''));
					return;
				}
				callback(result);
			},
			error: function(XMLHttpRequest, textStatus, errorThrown) {
				alert("ERROR: "+ XMLHttpRequest.status + ' ' + textStatus + ' ' + errorThrown.message);
			}
		});
	},

	/** 指定された経度緯度を中心とする直径10mの円を生成する */
	makeCircleGeomUtm: function(zone, lonlat) {
		var RADIUS = 5.01; // 半径（m）

		// 指定された zone に対応する UTM 座標系で Circle を生成する
		var epsg = 'EPSG:' + (32600 + Number(zone));
		var center = ol.proj.fromLonLat(lonlat, epsg);
		var geom = new ol.geom.Circle(center, RADIUS, 'XY');
		return { geom: geom, epsg: epsg };
	},

	/** 円の Geometry を取得する */
	getCircleGeom: function(zone, lonlat) {
		var ret = SaigaiTask.UtmCoord.makeCircleGeomUtm (zone, lonlat);
		return ret.geom.transform(ret.epsg, 'EPSG:4326');
	},

	/** ジオメトリタイプに応じた WKT を返す */
	getWkt: function(zone, lonlat, geomtype) {
		var geom;
		switch (geomtype) {
		case 'POINT':
			geom = new ol.geom.Point(lonlat, 'XY');
			break;
		case 'MULTIPOINT':
			geom = new ol.geom.MultiPoint([lonlat], 'XY');
			break
		case 'POLYGON':
			var ret = SaigaiTask.UtmCoord.makeCircleGeomUtm(zone, lonlat);
			var polygon = ol.geom.Polygon.fromCircle(ret.geom);
			geom = polygon.transform(ret.epsg, 'EPSG:4326');
			break;
		case 'MULTIPOLYGON':
			var ret = SaigaiTask.UtmCoord.makeCircleGeomUtm(zone, lonlat);
			var polygon = ol.geom.Polygon.fromCircle(ret.geom);
			var multipolygon = new ol.geom.MultiPolygon([polygon], 'XY');
			geom = multipolygon.transform(ret.epsg, 'EPSG:4326');
			break;
		default:
			return null;
		}
		return (new ol.format.WKT()).writeGeometry(geom);
	}

};
