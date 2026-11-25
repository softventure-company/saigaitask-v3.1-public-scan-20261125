
/**
 * 端末位置送信
 */

SaigaiTask.locationInfo = {

	/** 「移動しない」以外の移動方法が選択されている */
	moving: null,

	/**
	 * 送信開始
	 */
	start: function(config, mapid, moving) {
		SaigaiTask.locationInfo.moving = moving;
		var lastCoords = null;
		var lastSend = 0;
		var lastXicsRead = 0;
		//var lastDialog = 0;
		var lastAlerts = {};

		setInterval(function() {
			if (!SaigaiTask.locationInfo.moving)
				return;
			navigator.geolocation.getCurrentPosition(
				function(pos) {
					var coords = pos.coords;
					// 前回の送信から移動した距離を求める
					var distance = null;
					if (lastCoords) {
						//distance = ol.sphere.getDistance(
						distance = SaigaiTask.locationInfo.distance(
							[lastCoords.longitude, lastCoords.latitude],
							[coords.longitude, coords.latitude], 6378137.);
					}
					// 規定以上の距離を移動したか、一定時間以上経過した場合に送信する
					var xicsOnly = false;
					var now = new Date().getTime();
					if (!lastCoords || distance > Number(config.DEVICELOCATION_MIN_DISTANCE) ||
						lastSend + config.DEVICELOCATION_MAX_IINTERVAL * 1000 <= now ||
						(xicsOnly = true) &&
						lastXicsRead + config.DEVICELOCATION_MAX_XICS_INTERVAL * 1000 <= now) {
						$.ajax(SaigaiTask.contextPath + '/page/map/location/update', {
							method: 'POST',
							dataType: 'json',
							data: {
								longitude: coords.longitude,
								latitude: coords.latitude,
								mapid: mapid,
								xicsOnly: xicsOnly
							},
							success: function(data, textStatus, jqXHR) {
								if (data.alert.alert) {
									// アラートダイアログを表示
									//if (lastDialog + config.DEVICELOCATION_ALERT_INHIBIT_PERIOD * 1000 <= now) {
										SaigaiTask.locationInfo.alert(data.alert.alerts, config, lastAlerts);
									//	lastDialog = now;
									//}
								}
								else {
									//lastDialog = 0;
								}
							},
							error: function(jqXHR, status, errorThrown) {
								if (!window.closed)
									alert(lang.__("An error occurred. ({0})", jqXHR.status + ' ' + status) + "\n" + errorThrown);
							}
						});
						lastCoords = coords;
						if (!xicsOnly)
							lastSend = now;
						lastXicsRead = now;

						// 現在位置マーカーの位置を更新する
						if (window.map && window.map.ecommaps && window.map.ecommaps.length) {
							var ecommap = window.map.ecommaps[0];
							if (ecommap.myLocationLayer)
								ecommap.moveToMyLocation(true)
						}
					}
				},
				function(error) {
					console.error('error: ', error);
				},
				{
					enableHighAccuracy: true
				}
			);

		}, config.DEVICELOCATION_MIN_IINTERVAL * 1000);

		if (config.DEVICELOCATION_ALERT_SOUND) {
			SaigaiTask.locationInfo.sound = new Audio(SaigaiTask.contextPath + config.DEVICELOCATION_ALERT_SOUND);
		}

		// 「最大化」した画面に現在位置を表示する
		if (window.opener && window.opener.map && window.opener.map.ecommaps &&
			window.opener.map.ecommaps.length && window.opener.map.ecommaps[0].myLocationLayer) {
			Ext.onReady(function() {
				window.map.ecommaps[0].moveToMyLocation(true);
			});
		}
	},

	/**
	 * 端末位置アラート表示
	 */
	alert: function(alerts, config, lastAlerts) {

		// 前回のアラートが表示されている場合は何もしない
		if ($('#noty_top_layout_container').length)
			return;
		var now = new Date().getTime();

		// 重複アラートの除去
		var newAlerts = {};
		alerts.forEach(function(data, i) {
			var key = data.message + '\n' + data.url;
			var newAlert = newAlerts[key];
			// すでに優先順序が高いアラートが見つかっている場合は除外する
			if (newAlert && SaigaiTask.locationInfo.compaerAlert(newAlert, data) <= 0)
				return;
			newAlerts[key] = data;
		});

		// アラートを表示する
		var bell = false
		Object.keys(newAlerts).forEach(function(key, i) {
			var data = newAlerts[key];
			var lastaAlert = lastAlerts[key];
			// 前回のアラートより優先順序が高い場合は無条件に表示する
			if (lastaAlert && SaigaiTask.locationInfo.compaerAlert(lastaAlert, data) <= 0 &&
				// 前回のアラートから一定時間経過していない場合は表示しない
				lastaAlert.time + config.DEVICELOCATION_ALERT_INHIBIT_PERIOD * 1000 > now)
				return;
			data.time = now;
			lastAlerts[key] = data;

			// アラート表示
			var _noty = noty({
				text: '<span class="alert-close-button" style="float:right; font-weight:bold;">×</span>'
					+ '<span>' + data.message.replace(/\r*\n/g, "<br>") + '</span>',
				layout: 'top',
				theme: 'defaultTheme',
				timeout: false,
				closeWith: ['click'],
				callback: {
					onShow: function() {
						// スタイルの設定
						var notyMessage = $('#noty_top_layout_container .noty_message').eq(i);
						notyMessage.css({
							'background-color': (
								data.alertLevel == 'RED' ? config.DEVICELOCATION_DIALOG_RED :
									data.alertLevel == 'YELLOW' ? config.DEVICELOCATION_DIALOG_YELLOW :
									data.alertLevel == 'INFO' ? color = config.DEVICELOCATION_DIALOG_BLUE : ''
							),
							'font-size': (
								data.size == '大' ? config.DEVICELOCATION_FONTSIZE_L :
									data.size == '中' ? config.DEVICELOCATION_FONTSIZE_M :
									data.size == '小' ? config.DEVICELOCATION_FONTSIZE_S : ''
							) + 'px',
							'line-height': '1.2em'
						});
					}
				}
			});

			// URL を表示
			if (data.url) {
				$('#noty_top_layout_container .noty_bar').eq(i).on('click', function(evt) {
					window.open(data.url, '_blank');
				});
			}

			// ×ボタン
			$('.alert-close-button').eq(i).on('click', function(evt) {
				evt.stopPropagation();
				_noty.close();
			});

			// 音を鳴らす？
			bell ||= data.bell == 'true'
		});

		// 音を鳴らす
		if (bell && SaigaiTask.locationInfo.sound) {
			SaigaiTask.locationInfo.sound.play();
		}

	},

	/**
	 * ２点間の距離を求める
	 */
	distance: function(xy1, xy2, r) {
		var x1 = xy1[0] * Math.PI / 180.0;
		var y1 = xy1[1] * Math.PI / 180.0;
		var x2 = xy2[0] * Math.PI / 180.0;
		var y2 = xy2[1] * Math.PI / 180.0;
		var dx = (x1 - x2) * Math.cos((y1 + y2) * 0.5);
		var dy = y1 - y2;
		return r * Math.sqrt(dx * dx + dy * dy);
	},

	/**
	 * アラートを優先順序に従って比較する
	 */
	compaerAlert: function(alert1, alert2) {
		const ALERT_PRIORITY=[
			["bell",["true","false"]],
			["alertLevel",["RED","YELLOW","INFO"]],
			["size",["大","中","小"]]
		];

		for (var [key, order] of ALERT_PRIORITY) {
			var v1 = alert1[key];
			var v2 = alert2[key];
			if (v1 !== v2) {
				return [...order, v1].indexOf(v1) - [...order, v2].indexOf(v2);
			}
		}
		return 0;
	}
};
