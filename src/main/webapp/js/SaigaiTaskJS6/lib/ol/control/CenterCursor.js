/* Copyright (c) 2009 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
/** センターカーソル
 * 
 * @class
 */
ol.control.CenterCursor = function CenterCursor(opt_options)
{
	var self = this;
	var options = opt_options || {};
	
	var size = 23;
	var opacity = 0.6;
	var color = 'red';
	var bgColor = 'white';
	
	createLine = function(left, top, w, h, color)
	{
		var line = document.createElement("div");
		var s = line.style;
		s.position = "absolute";
		s.overflow = "hidden";
		s.top = top+"px";
		s.left = left+"px";
		s.width = w+"px";
		s.height = h+"px";
		s.backgroundColor = color;
		return line;
	};
	
	var cursor = document.createElement("div");
	cursor.className = "CenterCursor";
	var s = cursor.style;
	s.width = s.height = "1px";
	s.position = "absolute";
	s.opacity = opacity;
	s.top = "50%";
	s.left = "50%";
	var half = Math.floor(size/2.0);
	s.marginLeft = "-"+half+"px";
	s.marginTop = "-"+half+"px";
	
	cursor.appendChild(createLine(0,     half-1, half-3,3, bgColor));
	cursor.appendChild(createLine(half+4,half-1, half-3,3, bgColor));
	cursor.appendChild(createLine(half-1,0,      3,half-3, bgColor));
	cursor.appendChild(createLine(half-1,half+4, 3,half-3, bgColor));
	cursor.appendChild(createLine(1,     half,      half-4,1, color));
	cursor.appendChild(createLine(half+4,half, half-4,1, color));
	cursor.appendChild(createLine(half,1,      1,half-4, color));
	cursor.appendChild(createLine(half,half+4, 1,half-4, color));
	
	ol.control.Control.call(this, {
		element: cursor,
		target: options.target
	});
};
ol.inherits(ol.control.CenterCursor, ol.control.Control);
