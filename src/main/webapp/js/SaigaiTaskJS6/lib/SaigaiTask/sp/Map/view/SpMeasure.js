/**
 *
 *  @requires SaigaiTask/Map/view.js
 *  距離面積計測機能
 */

SaigaiTask.sp.Map.view.SpMeasure = function() {
	this.initialize.apply(this, arguments);
};
SaigaiTask.sp.Map.view.SpMeasure.prototype = {

	initialize: function(map) {
		var me = this;
		me.map = map;
		me.map.components.measure = me;
	},

	calcLength: function(line) {
		var length = ol.sphere.getLength(line);
		return length;
	},

	calcRadius: function(circle) {
		var radius = circle.getRadius(); // これは概算
		// メートル単位の座標系であれば、中心位置から最初の点までの距離を測る（正確）
		var me = this;
		if(me.map.map.getView().getProjection().getUnits()=='m') {
			var geom = ol.geom.Polygon.fromCircle(circle);
			var line = new ol.geom.LineString([circle.getCenter(), geom.getFirstCoordinate()]);
			radius = me.calcLength(line);
		}
		return radius;
	}

}

