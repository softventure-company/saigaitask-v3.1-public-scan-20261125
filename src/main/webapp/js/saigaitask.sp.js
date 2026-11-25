
SaigaiTask.Page = {};

SaigaiTask.sp.initialize = function(div, ecommapInfo, option) {
	var me = this;
	var menuHeight = $('.sp-ul-menu').outerHeight();

	$('.sp-ul-menu').css('top', '-' + menuHeight + 'px');

	// メニューを閉じる
	var closeMenu = function() {
		if ($('div.sp-hamburger').hasClass('open')) {
			$('div.sp-hamburger').removeClass('open');
			$('.sp-ul-menu ul').hide();
			$('.sp-ul-menu').css('top', '-' + menuHeight + 'px');
		}
	}

	// ハンバーガーメニュークリック
	$('div.sp-hamburger').on('click', function(evt) {
		if ($(this).hasClass('open')) {
			closeMenu();
		}
		else {
			// 特定の機種でメニューが完全に閉じない問題の対応
			menuHeight = $('.sp-ul-menu').outerHeight();
			$('.sp-ul-menu').css('display', 'block');
			$(this).addClass('open');
			$('.sp-ul-menu').css({ top: '0' });
		}
	});

	// メニュー項目をクリック
	$('ul.sp-ul-menu li.sp-li').on('click', function(evt) {
		evt.stopPropagation();

		// サブメニューがある場合
		if ($(this).find('li').length > 0) {
			$(this).siblings().find('> ul').hide();
			var ul = $(this).find('> ul');
			ul.slideToggle(300);
		}

		// 最下層メニューの場合
		else {
			closeMenu();
			$('.sp-title').text($(this).data('name'));
			$.getScript(contextPath + '/sp/content?menuid=' + $(this).data('id'));
		}
	});

	// ログアウト
	var contextPath = SaigaiTask.contextPath;
	Ext.create('Ext.Button', {
		renderTo: $('li.sp-li-buttons')[0],
		id: 'sp-button-logout',
		text : lang.__('Logout'),
		handler: function() {
			window.location.href = contextPath + '/logout?type=sp';
		}
	});

	// メニューの最終行が２段になった場合のレイアウトの崩れ防止
	$('li.sp-li-buttons').append('<div style="clear:both;"></div>');

	// 地図がない場合
	if (!ecommapInfo)
		return;

	// 地図の初期化
    SaigaiTask.PageURL.setInitParams(option);
    var map = window.map = new SaigaiTask.sp.Map(div, {
        ecommapInfo: ecommapInfo,
		api: new SaigaiTask.Map.SaigaiTask2API(contextPath),
		icon: new SaigaiTask.Map.Icon(contextPath+"/js/SaigaiTaskJS6/css"),
		initHome: true,
		geocoder: option.geocoder
    });

	// ＋ボタン
	$('#sp-plus-button').on('click', function(evt) {
		closeMenu();

		// 編集中の場合は何もしない
		if (map.components.contentsFormWindow &&
			map.components.contentsFormWindow.window.isVisible())
			return;

		// 時間指定中なら登録禁止とする
		if(!!SaigaiTask.PageURL.getTime()) {
			alert(lang.__("Can't register during time set."));
			return;
		}

		// 編集可能な登録情報レイヤ情報を取得する
		var ecommap = map.ecommaps[0];
		var layerInfos = ecommap.getLayerInfosByTypes([SaigaiTask.Map.Layer.Type.LOCAL]);
		// 地物登録フォームのプリセットデータの取得
		if(SaigaiTask.PageURL.params.insertFeatureData!=undefined){
			var count = 0;
			for(var idx in layerInfos[0].attrInfos){
				var attrId = layerInfos[0].attrInfos[idx].attrId;
				var data = SaigaiTask.PageURL.params.insertFeatureData[attrId];
				if(data != undefined){
					content.attrs[count] = {attrId: attrId, attrValue: data};
					count++;
				}
			}
		}
		// 複数ある場合は優先順位の高いレイヤを選択する
		var addableLayerInfo = null;
		var maxPrio = 0;
		for(var idx in layerInfos) {
			var layerInfo = layerInfos[idx];
			if (layerInfo.addable && map.layerPriority[layerInfo.layerId] > maxPrio) {
				addableLayerInfo = layerInfo;
				maxPrio = map.layerPriority[layerInfo.layerId];
			}
		}
		// ない場合
		if (!addableLayerInfo) {
			alert(lang.__("There is no registration info to which data add"));
		}
		// 登録情報登録ウィンドウを表示
		else {
			$('#sp-animation-arrow').removeClass('standby');
			setTimeout(function() {
				$('#sp-animation-arrow').addClass('standby');
				SaigaiTask.sp.Map.showContentsFormWindow(map, addableLayerInfo, null);
			}, 500);
		}
	});

	// 「移動方法」を変更
	$('#sp-moveby-select').on('change', function(evt) {
		$.ajax({
			url : contextPath + '/page/updateMoveby',
			type : "POST",
			dataType : "json",
			data: {
				"moveby" : $(this).val()
			},
			success: function(data){
				//alert(data.moveby);
			},
			error : function(data){
				alert("Error");
			}
		});

		SaigaiTask.locationInfo.moving = $(this).prop("selectedIndex") > 0;
	});

	// 計測機能の実装
	var measure = new SaigaiTask.sp.Map.view.SpMeasure(map);

};

SaigaiTask.sp.Map.showContentsFormWindow = function(map, layerInfo, fid) {
	var lonlat = map.map.getView().getCenter(); // 地図の投影法で取得
	var feature = null;
	var drawGeometryOnly = !!SaigaiTask.PageURL.params.drawGeometry;

	try{
		if(SaigaiTask.PageURL.params.drawGeometrywkt != ""){
			var wkt = SaigaiTask.PageURL.params.drawGeometrywkt;
			var wktFormat = new ol.format.WKT();
			feature = wktFormat.readFeature(wkt);
			var centroid = ol.extent.getCenter(feature.getGeometry().getExtent());
			center = [centroid[0], centroid[1]];
			// センターに設定
			map.setCenter(center);
		}
	}catch(e) {
		alert(lang.__("Unable to get position info."));
		console.error(lang.__("Failed to get position info :")+layerId+"."+fid);
		console.error(e);
		return;
	}
	var formWin = new SaigaiTask.sp.Map.view.SpContentsFormWindow({
		stmap: map,
		layerInfo: layerInfo,
		fid: fid,
		feature: feature,
		lonlat: lonlat,
		content: null,
		drawGeometryOnly: drawGeometryOnly,
		collapsed: true
	});
	formWin.window.expand();
};

