/* Copyright (c) 2009 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */

ol.control.HomeButton = function HomeButton(opt_options)
{
	var self = this;
	var options = opt_options || {};
	
	var button = document.createElement('button');
	
	if (options.extent) {
		var ex = options.extent;
		//ズームレベルがずれないように95%に変更
		self.extent = [ex[0]+(ex[2]-ex[0])*0.05, ex[1]+(ex[3]-ex[1])*0.05, ex[2]-(ex[2]-ex[0])*0.05, ex[3]-(ex[3]-ex[1])*0.05];
	}
	if (options.callback) {
		this.callback = options.callback;
	}
	/**
	 * ボタンクリック時のハンドラ
	 */
	var buttonClicked = function (event) {
		event.preventDefault();
		if (self.callback) self.callback(event);
		else self.getMap().getView().fit(self.extent);
	}

	button.addEventListener('click', buttonClicked, false);

	var element = document.createElement('span');
	element.className = 'homebutton-control ol-unselectable ol-control';
	element.style.top = options.top ? options.top : "22em";
	element.style.left = ".5em";
	element.style.maxHeight = "80%";
	element.style.overflow = "auto";
	element.appendChild(button);

	ol.control.Control.call(this, {
		element: element,
		target: options.target
	});
};
ol.inherits(ol.control.HomeButton, ol.control.Control);
