/**
 * 閉じるボタン付きのマスク表示
 */
SaigaiTask.maskWithCloseBtn = function(maskEl, label) {
	maskEl.mask(label);
	var maskMsgDiv = $('.loadmask-msg', maskEl);
	var closeBtn = $('<a href="#" class="ui-dialog-titlebar-close ui-corner-all ui-state-hover" role="button"'
						+'style="position:absolute; right:2px; top:2px;">'
						+'<span class="ui-icon ui-icon-closethick">close</span></a>'
						+'</a>');
	closeBtn.click(function(){ maskEl.unmask(); });
	maskMsgDiv.append(closeBtn);
};