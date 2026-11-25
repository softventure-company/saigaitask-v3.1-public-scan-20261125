
if (typeof window.SaigaiTask == "undefined") {
	window.SaigaiTask = {};
}

SaigaiTask.CkanSearch = {
	generateListItemHtml : function(result) {
		var html = '';

		// marked の結果を改行なしで表示する
		var renderer = new marked.Renderer;
		renderer.paragraph = function (text) {
			return text + ' ';
		};
		renderer.heading = function(text, level, raw, slugger) {
			return text + ' ';
		};
		renderer.list = function(body, ordered, start) {
			return body;
		};
		renderer.listitem = function(text, task, checked) {
			return text + ' ';
		};
		renderer.blockquote = function(quote) {
			return quote;
		};
 		renderer.table = function(header, body) {
			return header + ' ' + body;
		};
		renderer.tablerow = function(content) {
			return content;
		};
		renderer.tablecell = function(content, flags) {
			return content + ' ';
		};
		renderer.br = function() {
			return ' ';
		};

		// 概要
		var abstract = marked(result.notes || '', { renderer: renderer });

		// 200 文字の制限（HTML タグは文字数に含めない）
		(function() {
			var from = 0;
			var total = 0;
			var len = abstract.length;
			while (from < len) {
				var to = abstract.indexOf('<', from);
				var next;
				if (to >= 0) {
					next = abstract.indexOf('>', to + 1) + 1;
					if (next < 1)
						next = len;
				}
				else {
					to = len;
					next = len;
				}
				if (total + (to - from) > 200) {
					abstract = abstract.substring(0, from + (200 - total)) + '...';
					break;
				}
				total += to - from;
				from = next;
			}
//			html += "<tr><td style='width:1000px; '></td></tr>";
		})();
		html += "<tr>";
		html += 	"<td";
		if (!result.thumbnail_url) {
			html += 	" colspan='2'";
		}
		else {
			// サムネイルを右寄せにするため
			html += 	" style='width:1000px;'";
		}
		html += 	">";
		html += 		"<table class='csw_records' width='100%'>";
		html += 			"<tr>";
		html += 				"<td class='title'><div style=\"float:left;\">";

		// 非公開
		if (result['private']) {
			html += 			"<img src='data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAABIAAAASCAYAAABWzo5XAAAABHNCSVQICAgIfAhkiAAAAAlwSFlzAAAOxAAADsQBlSsOGwAAABl0RVh0U29mdHdhcmUAd3d3Lmlua3NjYXBlLm9yZ5vuPBoAAACkSURBVDiN7dE9DkFBFAXgL2IBzwqEDaixC9HJ24Vl2ICVKBRaEgqLoBShewoKI5HJeEEUJE5yc2fOOfdkfniMDiY44hDW7RJ/En2csME41DZwvWdDathjjuyOz7DALuIfIsdZ+hqdoA1ioZIw10NfJbRl6I1ngqqhFwmtiDylQW/hY0H3RxyhhWbYT0vmcnSxxjAWZ64/8krNbsPf90b/oF8MugCr0iUR8Wt4LAAAAABJRU5ErkJggg==' style='margin: 0 2px;' />";
		}

		// 取込可能リソース
		if (result.wmsCount > 0) {
			html += 			"<img src='data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAABIAAAASCAYAAABWzo5XAAAABHNCSVQICAgIfAhkiAAAAAlwSFlzAAAI3QAACN0BTa+92AAAABl0RVh0U29mdHdhcmUAd3d3Lmlua3NjYXBlLm9yZ5vuPBoAAAC9SURBVDiN3dIxSgNREMbxn0HUXGJbLaw8Sw7gNjlDDmBrLalsTSeyi4UnyA20yglCKhEsXIt9S55hXX3PRvLBwAcz35+BGYZ1hybU49Dg6AfQceSP/gL6tfYY9J1mmGNle7U1nnCdArrAawTp6i30kjTBxw6oTIV0uoogN7kQOMACS1+fs3fwEmd4wW3PzAnG2PT0SpziGSrt6nXGxnXIVv/vIQ8jX2CamC9iUBP8ufabc9SM8ID3TICQvf8EQSQpIZISddwAAAAASUVORK5CYII=' style='margin: 0 2px;' />";
		}
		html +=					"</div><div style=\"float:left;\">"

		// タイトル
		html += 					"<a id='linkDetail_" + result.id + "' href='#' style='font-size:1.5em;'>" + result.title + "</a>";

		// 作成者、情報日時
		if (result.author || result.information_date) {
			html += '<br><span style="font-size:1.2em;">';
			if (result.author)
				html += result.author;
			if (result.information_date)
				html += '&nbsp(' + result.information_date + ')';
			html += '</span>';
		}

		html += 				"</div></td>";
		html += 			"</tr>";

		// リソース
		if (result.resources.length > 0) {
			var formats = {};
			html += 		"<tr><td>";
			for (var j = 0; j < result.resources.length; j++) {
				var format = result.resources[j].format;
				if (formats[format])
					continue;
				html +=			"<div style='background-color:#AAAAAA; color:#FFFFFF; margin:4px 3px; padding: 0 4px; border-radius:3px; font-weight: bold; text-shadow: 0 -1px 0 rgba(0,0,0,0.25); float:left;'>";
				html +=			format;
				html +=			"</div>";
				formats[format] = true;
			}
			html += 		"</td></tr>";
		}

		// 概要
		html += 			"</tr>";
		html += 				"<td class='abstract markdowntext-list'>";
		html += 					abstract;
		html += 				"</td>";
		html += 			"</tr>";

		html += 		"</table>";
		html += 	"</td>";

		// サムネイル
		if(result.thumbnail_url) {
			html += 	"<td>";
			html += 		"<img id='linkDetailImage_" + result.id + "' class='preview' width='128' src='" + result.thumbnail_url + "'>";
			html += 	"</td>";
		}

		html += "</tr>";
		return html;
	}
};
