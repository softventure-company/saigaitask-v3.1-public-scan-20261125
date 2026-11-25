/* Copyright (c) 2009 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */

/** 
 * @class 
 * <span class="ja">
 * eコミマップ埋め込み地図用凡例. 
 * </span><span class="en">
 * Legend for embedding map
 * </span>
 *
 * SaigaiTaskJS圧縮時に下記のクラスは不要なため外す
 * @ requires ol/control/Control.js
 * @ requires dojo/fx.js
 */
ol.control.MapLayerSwitcher = function MapLayerSwitcher(opt_options)
{
	var self = this;
	var options = opt_options || {};
	
	self.collapsed_ = options.collapsed !== undefined ? options.collapsed : true;

	self.collapsedLabel_ = document.createElement('span');
	self.collapsedLabel_.innerHTML = lang.__('Legend<!--2-->');

	self.openedLabel_ = document.createElement('span');
	self.openedLabel_.innerHTML = '\u00BB';
	
	var button = document.createElement('button');
	button.appendChild(self.collapsed_ ? self.collapsedLabel_ : self.openedLabel_);
	button.style.display = 'block';
	button.style.width = 'auto';
	button.style.minWidth = '1.3em';
	button.style.padding = '0 4px';
	button.style.float = 'right';
	
	self.contents_ = document.createElement('div');
	self.contents_.style.display = self.collapsed_ ? 'none' : 'inline';
	self.contents_.innerHTML = "凡例";
	
	self.divs = {};
	/** <span class="ja">凡例パネルを初期生成</span><span class="en">Create legend panel for the first time</span> */
	//<span class="ja">凡例Div</span><span class="en">Legend DIV</span>
	self.layersDiv = document.createElement("div");
	self.layersDiv.id = self.id + "_layersDiv";
	self.layersDiv.className = "layersDiv legend_block";
	
	//<span class="ja">メモレイヤdiv</span><span class="en">DIV for memo layer</span>
	var div;
	div = document.createElement("div");
	self.divs.memo = div;
	div.className = "memoDiv";
	self.layersDiv.appendChild(div);
	
	//<span class="ja">登録情報div</span><span class="en">DIV for registered information</span>
	div = document.createElement("div");
	self.divs.contents = div;
	div.className = "contentsDiv";
	self.layersDiv.appendChild(div);
	
	//<span class="ja">KMLレイヤdiv</span><span class="en">DIV for KML layer</span>
	div = document.createElement("div");
	self.divs.kml = div;
	div.className = "kmlDiv";
	self.layersDiv.appendChild(div);
	
	//<span class="ja">主題図div</span><span class="en">DIV for thematic map</span>
	div = document.createElement("div");
	self.divs.ref = div;
	div.className = "refDiv";
	self.layersDiv.appendChild(div);
	
	//<span class="ja">背景図div</span><span class="en">DIV for background map</span>
	div = document.createElement("div");
	self.divs.overlay = div;
	div.className = "overlayDiv";
	self.layersDiv.appendChild(div);
	div = document.createElement("div");
	self.divs.base = div;
	div.className =  "baseDiv";
	self.layersDiv.appendChild(div);
	
	self.contents_.appendChild(self.layersDiv);
	
	/**
	 * ボタンクリック時のハンドラ
	 */
	var buttonClicked = function (event) {
		event.preventDefault();
		if (self.collapsed_) {
			button.replaceChild(self.openedLabel_, self.collapsedLabel_);
		} else {
			button.replaceChild(self.collapsedLabel_, self.openedLabel_);
		}
		self.collapsed_ = !self.collapsed_;
		self.contents_.style.display = self.collapsed_ ? 'none' : 'inline';
	}

	button.addEventListener('click', buttonClicked, false);

	var element = document.createElement('span');
	element.className = 'legend-control ol-unselectable ol-control';
	element.style.top = (options.top>=0?options.top:5)+"px";
	element.style.right = "5px";
	element.style.maxHeight = "80%";
	element.style.overflow = "auto";
	element.appendChild(button);
	element.appendChild(self.contents_);

	ol.control.Control.call(this, {
		element: element,
		target: options.target
	});
};
ol.inherits(ol.control.MapLayerSwitcher, ol.control.Control);
