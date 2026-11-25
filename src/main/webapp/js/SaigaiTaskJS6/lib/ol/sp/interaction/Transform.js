/**
 * PC 版の Transform クラスを継承
 * @requires ol/interaction/Transform.js
 */

ol.sp = {
    interaction: {}
};

ol.sp.interaction.Transform = function(options) {
	ol.interaction.Transform.call(this, options);
};
ol.inherits(ol.sp.interaction.Transform, ol.interaction.Transform);

ol.sp.interaction.Transform.prototype.handleEvent = function(mapBrowserEvent) {
	// 地物ドラッグ時の不具合（画面全体がスクロールする等）対応
	mapBrowserEvent.originalEvent.preventDefault();
	return ol.interaction.Transform.prototype.handleEvent.call(this, mapBrowserEvent);
};

ol.sp.interaction.Transform.prototype.setDefaultStyle = function(options) {
  options = options || {}
  //MOD color & size
  var stroke = new ol.style.Stroke({ color: [0,0,0,1], width: 1 });
  var strokedash = new ol.style.Stroke({ color: [0,0,255,1], width: 1.5, lineDash:[4,4] });
  var fill0 = new ol.style.Fill({ color:[0,0,255,0.01] });
  var fill = new ol.style.Fill({ color:[255,255,255,1] });
  var circle = new ol.style.RegularShape({
      fill: new ol.style.Fill({ color:[0,255,0,1] }),
      stroke: stroke,
      radius: this.isTouch ? 12 : 5,
      points: 15
    });
  circle.getAnchor()[0] = this.isTouch ? -10 : -5;
  var bigpt = new ol.style.RegularShape({
      fill: fill,
      stroke: stroke,
      radius: this.isTouch ? 16 : 5,
      points: 4,
      angle: Math.PI/4
    });
  var smallpt = new ol.style.RegularShape({
      fill: fill,
      stroke: stroke,
      radius: this.isTouch ? 12 : 4,
      points: 4,
      angle: Math.PI/4
    });
	function createStyle (img, stroke, fill) {
    return [ new ol.style.Style({image:img, stroke:stroke, fill:fill}) ];
  }
  /** Style for handles */
  // ドラッグは平行移動のみ
  this.style = {
      'default': createStyle (bigpt, strokedash, fill0),
  };
  this.drawSketch_();

  // タッチの検知範囲を大きくする
  this.setProperties({ hitTolerance: 20 });
}
