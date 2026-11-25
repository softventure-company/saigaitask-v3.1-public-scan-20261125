/**
 * 1件分のKML情報をポップアップ表示するクラスです.
 * @class SaigaiTask.Map.view.KMLPopup
 * @requires SaigaiTask/Map/view/Popup.js
 * @see eMapBase.openKMLPopup
 */
SaigaiTask.Map.view.KMLPopup = new SaigaiTask.Class(SaigaiTask.Map.view.Popup, {

	stmap: null,

	initialize: function(stmap) {
		this.stmap = stmap;
	},

	show: function(feature, layerInfo) {
		var me = this;
		var stmap = me.stmap;
		if(stmap.popupManager!=null) {
			stmap.popupManager.closeAll();
		}

		try {
			var lonlat = ol.extent.getCenter(feature.getGeometry().getExtent());
			//<span class="ja">Featureは地図座標なので一旦緯度経度に戻す</span>
			//<span class="en">Because feature is map coordinate, return to longtitude-latitude once </span>
			if (me.stmap.epsg!=4326) lonlat = ol.proj.transform(lonlat, me.stmap.map.getView().getProjection(), ol.proj.get("EPSG:4326"));

			var popupDiv = document.createElement('div');
			var div, span;

			//Attrs
			div = document.createElement('div');
			div.className = "popup_attr";
			//<span class="ja">aタグはtargetとhrefのみにする</span><span class="en">Set only 'target' and 'href' for 'A' tag</span>
			if (feature.get("description")) {
				div.innerHTML = (feature.get("name") ? "<h3>"+SaigaiTask.Map.util.CommonUtil.escapeXml(feature.get("name"))+"</h3>" : "")
					+feature.get("description").replace(/<\s*a\s+/ig, '<a target="_blank" ').replace(/onclick\s*=\s*"[^"]*"/ig,'');
				//attrDiv.style.width = w+"px";
			} else if (feature.get("name")) {
				div.innerHTML = "<h3>"+SaigaiTask.Map.util.CommonUtil.escapeXml(feature.get("name"))+"</h3>";
			}

			try {
				var tbody = null;
				var td;
				for (var key in feature.attributes) {
					if (key != "name" && key != "description" && key != "styleUrl") {
						if (feature.get(key).value) {
							if (!tbody) tbody = document.createElement('tbody');
							var attrTr = document.createElement('tr');
							td = document.createElement('td');
							attrTr.appendChild(td);
							td.innerHTML = key;
							td = document.createElement('td');
							td.innerHTML = feature.get(key).value;
							attrTr.appendChild(td);
							tbody.appendChild(attrTr);
						}
					}
				}
				if (tbody) {
					table = document.createElement('table');
					table.cellSpacing = 0;
					table.cellPadding = 0;
					table.appendChild(tbody);
					div.appendChild(table);
				}
			} catch (e) {}

			popupDiv.appendChild(div);

			// DIV用のパネル（ヘッダーなし）
			var panel = Ext.create('Ext.panel.Panel', {
				width: 200,
				contentEl: popupDiv
			});

			// ExtPopupのオプション
			var option = {
				map: me.stmap,
				olmap: me.stmap.map,
				center: lonlat,
				panelWidth: panel.width,
				items: [panel],
				title: layerInfo.name,
				pinned: false
			};
			//var extPopup = new SaigaiTask.Map.view.Popup();
			//var popup = extPopup.showExtPopup(option);
			me.showExtPopup(option);
		} catch (e) { console.error(e); }
	},

	CLASS_NAME: "SaigaiTask.Map.view.KMLPopup"
});