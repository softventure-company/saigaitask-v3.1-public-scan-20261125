<%@include file="../common/lang_resource.jsp" %>
<%-- 20261007 SV UPDATE START --%>
<%-- 画面全体を作り直したため、元のソースはこのコメント内にそのまま残す（元の見出しコメントは入れ子にできないため [ ] に置き換えている）
<!DOCTYPE html>
<html class="sp2-html">
  <head>
    <meta charset="utf-8" />
    <meta name="viewport" content="width=device-width,initial-scale=1" />
    <meta name="_csrf" content="${_csrf.token}" />
    <meta name="_csrf_header" content="${_csrf.headerName}" />

    <script src="${f:url('/js/jquery-1.12.5-sec.min.js')}" type="text/javascript"></script>
    <script type="text/javascript" src="${f:url('/js/jquery-ui-1.10.3/ui/minified/jquery-ui.min.js')}"></script>
    <script src="${f:url('/js/ext-4.2.1.883/ext-all.js')}"></script>
    <script src="${f:url('/js/ext-4.2.1.883/ux/DataView/LabelEditor.js')}"></script>
    <script src="${f:url('/js/ext-4.2.1.883/ux/DataView/DragSelector.js')}"></script>
    <script src="${f:url('/js/ext-4.2.1.883/locale/ext-lang-ja.js')}"></script>
    <script src="${f:url('/js/ol6/ol.js')}"></script>
    <script src="${f:url('/js/ol6/ol6_wrapper.js')}"></script>
    <script src="${f:url('/js/ol6/olgm.js')}"></script>
    <script src="${f:url('/js/ol6/proj/proj4.js')}"></script>
    <script src="${f:url('/js/ol6/proj/defs.js')}"></script>
    <script src="${f:url('/js/ol6/format/Memo.js')}"></script>
    <script src="${f:url('/js/noty/jquery.noty.js')}"></script>
    <script src="${f:url('/js/noty/layouts/top.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/ol/control/CenterCursor.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/ol/source/GSI.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/ol/interaction/Transform.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/ol/sp/interaction/Transform.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/falutil.js')}"></script>

	<script type="text/javascript">
    var SaigaiTask = {
        contextPath: "<%=request.getContextPath()%>",
        ajaxcsrfToken: $("meta[name='_csrf']").attr("content")
    };
    </script>

    <script src="${f:url('/js/saigaitask.pageurl.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Class.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/sp/Map.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/EcommapInfo.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/Icon.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/Layer.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/Layer/Type.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/Layer/LayerInfo.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/Layer/AttrInfo.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/Layer/WMSLayer.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/Layer/GoogleLayer.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/Layer/WebtisLayer.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/Layer/Memo.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/Layer/DrawLayer.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/Layer/TimeSeriesType.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/sp/Map/Layer/SpDrawLayer.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/control.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/control/SnapControl.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/util.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/util/CommonUtil.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/API.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/view.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/view/ContentsFormPanel.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/sp/Map/view/SpContentsFormPanel.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/sp/Map/view/SpContentsFormWindow.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/view/ContentsFileFormPanel.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/view/DrawToolbar.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/sp/Map/view/SpDrawToolbar.js')}"></script>

    <link rel="stylesheet" type="text/css" href="${f:url('/js/jquery-ui-1.10.3/themes/base/minified/jquery-ui.min.css')}" />
    <link rel="stylesheet" type="text/css" href="${f:url('/js/ol6/ol.css')}">
    <link rel="stylesheet" type="text/css" href="${f:url('/css/sp2.css')}"  type="text/css" />

    <script type="text/javascript">
    $(function() {
	    var ecommapInfo = ${mapDto.ecommapInfoJSON};
	    var options = ${pageDto.formJSON};

        // フォントサイズを設定
        var fontSize;
        var setFontSize = function() {
            fontSize = $(window).height() * 0.016 + $(window).width() * 0.002;
            $('html').css('font-size', fontSize + 'px');
        };
        window.addEventListener("resize", function(e) {
            setFontSize();
        });
        setFontSize();

	    // 地図の初期化
	    SaigaiTask.PageURL.setInitParams(options);
	    var map = window.map = new SaigaiTask.sp.Map('sp2-map', {
	        ecommapInfo: ecommapInfo,
	        api: new SaigaiTask.Map.SaigaiTask2API(SaigaiTask.contextPath),
	        icon: new SaigaiTask.Map.Icon("${f:url('/js/SaigaiTaskJS6/css')}"),
	        initHome: true
        });

        // attribution 以外の control を削除
        var controls = [];
        map.map.getControls().forEach(function(control) {
	        var attribution = control instanceof ol.control.Attribution;
	        if (!attribution)
	            controls.push(control);
        });
        controls.forEach(function(control) {
	        map.map.removeControl(control);
        });

        // 地物の新規登録
        <c:if test="${page=='tizu' || page=='ima' || page=='teikyou' || page=='joukyou'}">
        var ecommap = map.ecommaps[0];
        var layerInfo = ecommap.getLayerInfosByTypes([SaigaiTask.Map.Layer.Type.LOCAL])[0];
        var contentsFormWindow = new SaigaiTask.sp.Map.view.SpContentsFormWindow({
	        stmap: map,
	        layerInfo: layerInfo,
	        drawGeometryOnly: false
        });
        var drawToolbar = contentsFormWindow.drawToolbar;
	    var drawLayer = drawToolbar.drawLayer;

        // 登録フォームを非表示にする
        var regform = $(contentsFormWindow.window.getEl().dom);
        regform.hide();

        // 点移動のアイコンを設定
        var setStyle = function(menuId) {
            var iconImage = menuId == ${MENUID_KYUUJO} ? 'pin1_red.png' :
                            menuId == ${MENUID_BUSSI} ? 'pin1_blue.png' :
                            menuId == ${MENUID_SONOTA} ? 'pin1_green.png' : '';
            var style = new ol.style.Style({
	            image: new ol.style.Icon({
                    src: "${f:url('/images/sp2/')}" + iconImage,
                    scale: 0.5,
                    size:[60, 110],
                    anchor:[0.5, 0.90909]
                })
            });
            drawLayer.layer.setStyle(style);
        };
        setStyle(${menuid});

        // 現在位置を取得
        var loading = $('.sp2-loading');
        <c:if test="${page=='ima' || page=='teikyou'}">
        loading.show();
	    navigator.geolocation.getCurrentPosition(
		    function(position) {
                loading.hide();
		        if (!position || !position.coords || position.coords.longitude == null || position.coords.latitude == null) {
		            alert('現在位置を取得できません');
		            return;
		        }
                var lonlat = [position.coords.longitude, position.coords.latitude];
		        var coord = ol.proj.transform(lonlat, "EPSG:4326", "EPSG:3857");
		        // 地図の中心を移動する
                map.map.getView().setCenter(coord);
                // 点を移動する
                drawLayer.moveSinglePoint(coord);
            },
		    // エラー
		    function(error) {
                loading.hide();
		        alert('現在位置を取得できません：code=' + error.code);
            },
		    // オプション
		    {
		        enableHighAccuracy: true,
		        timeout: 10000,
		        maximumAge: 0
		    }
	    );
        </c:if>

	    // 手動で移動できないようにする
        <c:if test="${page=='ima' || page=='joukyou'}">
	    drawLayer.setDragFeatureControlActivation(false);
	    drawLayer.singlePointMoveClickHandler.setActive(false);
        <c:if test="${page=='ima'}">
        map.clickHandler.setActive(false);
        </c:if>
        </c:if>

        // 「状況地図」では点アイコンを非表示にする
        <c:if test="${page=='joukyou'}">
        drawLayer.layer.setVisible(false);
        </c:if>
        </c:if>

        // 地物を追加する
        var submit = function(layerInfo, wkt, callback) {
            confirm('登録します<br>よろしいですか？', function() {
	            $.ajax({
	                dataType: 'json',
	                type: 'POST',
	                url: "${f:url('/page/map/ecommap/contents/create')}",
	                data: {
                        layer: layerInfo.layerId,
                        mid: layerInfo.ecommap.mapInfo.mapId,
                        attrIds: 'attr0',
	                    v_attr0: $('#input-message').val(),
                        wkt: wkt,
                        fileList: files.length ? JSON.stringify(files) : undefined,
                        _csrf: SaigaiTask.ajaxcsrfToken
	                },
	                success: function(data) {
                        if (data.success) {
                            callback();
                        }
                        else {
	                        alert('ERROR: ' + data.msg);
                        }
                    },
	                error: function(XMLHttpRequest, textStatus, errorThrown) {
	                    alert(lang.__("Registration not completed."));
                    }
                })
            });
        };

        // 地物クリック時に情報を表示する
        SaigaiTask.sp.Map.view.SpContentsFormWindow.prototype = {
	        initialize: function(option) {
                <c:if test="${page=='joukyou'}">
                setStyle(${layerIdIToMenuId}[option.layerInfo.layerId]);
                option.content.attrs.forEach(function(attr) {
                    if (attr.attrId == 'attr0') {
                        $('#sp2-detail-text').text(attr.attrValue);
                    }
                });
                $('#sp2-photo').empty();
                for (var i = 0; i < option.content.files.length; i += 2) {
                    var url = option.content.files[i];
                    $('#sp2-photo').append('<img src="' + url + '">');
                }
               $('#sp2-detail').show();
                var lonlat = option.feature.getGeometry().getCoordinates();
		        var coord = ol.proj.transform(lonlat, "EPSG:4326", "EPSG:3857");
                drawLayer.moveSinglePoint(coord);
                </c:if>
            }
        };
        $('#sp2-detail').on('click', function() {
            $('#sp2-detail').hide();
            drawLayer.layer.setVisible(false);
        });

        // 地図をクリックしたときにポップアップを閉じる
        map.popupManager = {
            closeAll: function() {
                $('#sp2-detail').hide();
                drawLayer.layer.setVisible(false);
            }
        };

	    // 地物クリックの検知範囲を、ピンアイコンの形状に合うように調整する
	    var searchContentsByBbox = SaigaiTask.Map.prototype.searchContentsByBbox;
	    SaigaiTask.Map.prototype.searchContentsByBbox = function(bbox, options) {
		    // bbox の中心の座標（クリック位置）
		    var lonlat = [(bbox[0] + bbox[2]) * 0.5, (bbox[1] + bbox[3]) * 0.5];
		    var coord = ol.proj.transform(lonlat, "EPSG:4326", "EPSG:3857");
            var pixel = map.map.getPixelFromCoordinate(coord);
            // 検知範囲を設定
            var pixels = [[pixel[0] - 20, pixel[1] + 40], [pixel[0] + 20, pixel[1] - 10]];
            var coords = [map.map.getCoordinateFromPixel(pixels[0]), map.map.getCoordinateFromPixel(pixels[1])];
            var bboxCoord = [coords[0][0], coords[0][1], coords[1][0], coords[1][1]];
		    var bboxLonlat = ol.proj.transformExtent(bboxCoord, "EPSG:3857", "EPSG:4326");
		    searchContentsByBbox.call(map, bboxLonlat, options);
	    };

        $('.sp2-file').on('click', function() {
            $('#input-file').trigger('click');
        });

        // ファイルアップロード
        var files = [];
        $('#input-file').on('change', function(evt) {
            confirm('登録します<br>よろしいですか？', function() {
                var file = evt.target.files[0];
                var formData = new FormData();
                formData.set('layer', layerInfo.layerId);
                formData.set('mid', layerInfo.ecommap.mapInfo.mapId);
                formData.set('files[0].title', '');
                formData.set('files[0].formFile', file);
                formData.set('_csrf', SaigaiTask.ajaxcsrfToken);
	            $.ajax({
	                dataType: 'json',
	                type: 'POST',
	                url: "${f:url('/page/map/ecommap/contents/uploadFile/')}",
	                data: formData,
                    processData: false,
                    contentType: false,
	                success: function(data) {
                        if (data.success) {
                            files.push(data.fileList[0]);
                        }
                        alert(JSON.stringify(data.msg));
                        $('#input-file').val('');
                    },
	                error: function(XMLHttpRequest, textStatus, errorThrown) {
	                    alert(lang.__("Registration not completed."));
                    }
                });
            });
        });

        // 確認ダイアログ
        var confirm = function(text, callback) {
            $('#sp2-dialog .sp2-dialog-text').html(text);
            $('#sp2-dialog').dialog({
                modal: true,
                title: '',
                minWidth: fontSize * 26,
                buttons: [{
                    text: 'ＯＫ',
                    click: function() {
                        $(this).dialog('close');
                        callback();
                    }
                }, {
                    text: 'キャンセル',
                    click: function() {
                        $(this).dialog('close');
                    }
                }]
            });
        };

        // 画面遷移
        var goto = function(url) {
            loading.show();
            location.href = url;
        }

        // 「メニューに戻る」
        $('#return-menu,#return-menu2').on('click', function() {
	        goto("${f:url('/sp2/index')}");
        });

        // 救助：「今の場所に救助要請」
        $('#kyuujo-ima').on('click', function() {
            goto("${f:url('/sp2/map/ima')}?menuid=${MENUID_KYUUJO}");
        });

        // 救助：「地図から場所を指定」
        $('#kyuujo-tizu').on('click', function() {
            goto("${f:url('/sp2/map/tizu')}?menuid=${MENUID_KYUUJO}");
        });

        // 救助：「要請する」
        $('#kyuujo-yousei').on('click', function() {
            var feature = drawToolbar.getDrawFeature('POINT');
            submit(layerInfo, map.getWKT(feature), function() {
                $('#kyuujo-map').hide();
                $('#kyuujo-complete').show();
            });
        });

        // 救助：「戻る」
        $('#kyuujo-menu').on('click', function(evt) {
	        goto("${f:url('/sp2/index')}?menuid=${MENUID_KYUUJO}");
            evt.preventDefault();
        });

        // 救助：「状況地図（救助）」
        $('#kyuujo-joukyou').on('click', function() {
            goto("${f:url('/sp2/map/joukyou')}?menuid=${MENUID_KYUUJO}");
        });

        // 物資：「物資情報を提供する」
        $('#bussi-teikyou').on('click', function() {
            var feature = drawToolbar.getDrawFeature('POINT');
            submit(layerInfo, map.getWKT(feature), function() {
                $('#bussi-map').hide();
                $('#bussi-complete').show();
            });
        });

        // 物資：「戻る」
        $('#bussi-menu').on('click', function(evt) {
	        goto("${f:url('/sp2/index')}?menuid=${MENUID_BUSSI}");
            evt.preventDefault();
        });

        // 物資：「状況地図（物資）」
        $('#bussi-joukyou').on('click', function() {
            goto("${f:url('/sp2/map/joukyou')}?menuid=${MENUID_BUSSI}");
        });

        // その他：「物資情報を提供する」
        $('#sonota-teikyou').on('click', function() {
            var feature = drawToolbar.getDrawFeature('POINT');
            submit(layerInfo, map.getWKT(feature), function() {
                $('#sonota-map').hide();
                $('#sonota-complete').show();
            });
        });

        // その他：「状況地図（その他）」
        $('#sonota-joukyou').on('click', function() {
            goto("${f:url('/sp2/map/joukyou')}?menuid=${MENUID_SONOTA}");
        });
    });
    </script>
  </head>

  <body class="sp2-body">

    [ファイルアップロード]
    <input type="file" id="input-file" style="display:none;">

    [救助]
    <c:if test="${menuid==MENUID_KYUUJO}">
      <div id="kyuujo-map" class="sp2-page-div">
        <c:if test="${page=='ima'}">
          <div class="sp2-title">救助を求める<br>今の場所の救助要請</div>
          <input type="button" id="kyuujo-yousei" class="sp2-button" value="要請する">
          <div id="sp2-map" class="sp2-map" style="height:50%;"></div>
          <input type="text" id="input-message" class="sp2-input" placeholder="メッセージを入力">
          <input type="button" class="sp2-button sp2-file" value="写真を添付">
          <input type="button" id="kyuujo-tizu" class="sp2-button" value="地図から場所を指定">
          <div id="kyuujo-menu" class="sp2-title">戻る</div>
        </c:if>

        <c:if test="${page=='tizu'}">
          <div class="sp2-title">救助を求める<br>地図から場所を指定</div>
          <input type="button" id="kyuujo-yousei" class="sp2-button" value="要請する">
          <div id="sp2-map" class="sp2-map" style="height:50%;"></div>
          <input type="text" id="input-message" class="sp2-input" placeholder="メッセージを入力">
          <input type="button" class="sp2-button sp2-file" value="写真を添付">
          <input type="button" id="kyuujo-ima" class="sp2-button" value="今の場所に救助要請">
          <div id="kyuujo-menu" class="sp2-title">戻る</div>
        </c:if>

        <c:if test="${page=='joukyou'}">
          <div class="sp2-title">状況地図（救助）</div>
          <div id="sp2-map" class="sp2-map" style="height:80%;"></div>
          <div id="kyuujo-menu" class="sp2-title">戻る</div>
        </c:if>
      </div>

      <div id="kyuujo-complete" class="sp2-page-div" style="display:none;">
        <div class="sp2-title">救助を求める</div>
        <div class="sp2-title">救助を要請しました<br>「状況地図」から<br>確認できます</div>
        <input type="button" id="kyuujo-joukyou" class="sp2-button" value="状況地図（救助）">
        <div id="return-menu" class="sp2-title">メニューに戻る</div>
      </div>
    </c:if>

    [物資]
    <c:if test="${menuid==MENUID_BUSSI}">
      <div id="bussi-map" class="sp2-page-div">
        <c:if test="${page=='teikyou'}">
          <div class="sp2-title">物資情報<br>物資情報を提供</div>
          <input type="button" id="bussi-teikyou" class="sp2-button" value="物資情報を提供する">
          <div id="sp2-map" class="sp2-map" style="height:56%;"></div>
          <input type="text" id="input-message" class="sp2-input" placeholder="メッセージを入力">
          <input type="button" class="sp2-button sp2-file" value="写真を添付">
          <div id="bussi-menu" class="sp2-title">戻る</div>
        </c:if>

        <c:if test="${page=='joukyou'}">
          <div class="sp2-title">状況地図（物資）</div>
          <div id="sp2-map" class="sp2-map" style="height:80%;"></div>
          <div id="bussi-menu" class="sp2-title">戻る</div>
        </c:if>
      </div>

      <div id="bussi-complete" class="sp2-page-div" style="display:none;">
        <div class="sp2-title">物資情報<br>物資情報を提供</div>
        <div class="sp2-title">物資情報を提供しました<br>「状況地図」から<br>確認できます</div>
        <input type="button" id="bussi-joukyou" class="sp2-button" value="状況地図（物資）">
        <div id="return-menu" class="sp2-title">メニューに戻る</div>
      </div>
    </c:if>

    [その他]
    <c:if test="${menuid==MENUID_SONOTA}">
      <div id="sonota-map" class="sp2-page-div">
        <c:if test="${page=='teikyou'}">
          <div class="sp2-title">その他</div>
          <input type="button" id="sonota-teikyou" class="sp2-button" value="その他の情報を提供">
          <div id="sp2-map" class="sp2-map" style="height:60%;"></div>
          <input type="text" id="input-message" class="sp2-input" placeholder="メッセージを入力">
          <input type="button" class="sp2-button sp2-file" value="写真を添付">
          <div id="return-menu" class="sp2-title">メニューに戻る</div>
        </c:if>

        <c:if test="${page=='joukyou'}">
          <div class="sp2-title">状況地図（その他）</div>
          <div id="sp2-map" class="sp2-map" style="height:80%;"></div>
          <div id="return-menu2" class="sp2-title">メニューに戻る</div>
        </c:if>
      </div>

      <div id="sonota-complete" class="sp2-page-div" style="display:none;">
        <div class="sp2-title">その他</div>
        <div class="sp2-title">その他の情報を<br>提供しました<br>「状況地図」から<br>確認できます</div>
        <input type="button" id="sonota-joukyou" class="sp2-button" value="状況地図（その他）">
        <div id="return-menu" class="sp2-title">メニューに戻る</div>
      </div>
    </c:if>

    [状況地図]
    <c:if test="${menuid==MENUID_ALL}">
      <div id="joukyou" class="sp2-page-div">
        <div class="sp2-title">状況地図</div>
        <div id="sp2-map" class="sp2-map" style="height:80%;"></div>
        <div id="return-menu2" class="sp2-title">メニューに戻る</div>
      </div>
    </c:if>

    [詳細情報]
    <c:if test="${page=='joukyou'}">
      <div id="sp2-detail" class="sp2-detail" style="display:none;">
        <div>
          <div id="sp2-detail-text" class="sp2-detail-text"></div>
          <div id="sp2-photo" class="sp2-photo"></div>
        </div>
      </div>
    </c:if>

    [ローディング表示]
    <div class="sp2-loading" style="display:none;"></div>

    [ダイアログ]
    <div id="sp2-dialog"  style="display:none; font-size:1rem;">
      <div class="sp2-dialog-text"></div>
    </div>
  </body>
</html>
--%>
<%-- カテゴリ（kyuujo/bussi/sonota/all）と画面種別（ima/tizu/nyuuryoku/joukyou）から文言を決める --%>
<c:set var="cat" value="${menuid==MENUID_KYUUJO ? 'kyuujo' : (menuid==MENUID_BUSSI ? 'bussi' : (menuid==MENUID_SONOTA ? 'sonota' : 'all'))}"/>
<c:set var="isPost" value="${page=='ima' || page=='tizu' || page=='nyuuryoku'}"/>
<c:choose>
  <c:when test="${cat=='kyuujo'}">
    <c:set var="title1" value="${kind=='bussi' ? '物資を依頼する' : '避難の手助けを求める'}"/>
    <c:set var="imaLabel" value="今の場所で要請"/>
    <c:set var="submitLabel" value="要請する"/>
    <c:set var="doneText" value="助けを要請しました"/>
    <c:set var="joukyouTitle" value="状況地図（救助）"/>
    <c:set var="pinImage" value="pin1_red.png"/>
  </c:when>
  <c:when test="${cat=='bussi'}">
    <c:set var="title1" value="物資情報"/>
    <c:set var="imaLabel" value="今の場所で提供"/>
    <c:set var="submitLabel" value="物資情報を提供する"/>
    <c:set var="doneText" value="物資情報を提供しました"/>
    <c:set var="joukyouTitle" value="状況地図（物資）"/>
    <c:set var="pinImage" value="pin1_blue.png"/>
  </c:when>
  <c:when test="${cat=='sonota'}">
    <c:set var="title1" value="その他の情報"/>
    <c:set var="imaLabel" value="今の場所で共有"/>
    <c:set var="submitLabel" value="その他の情報を共有する"/>
    <c:set var="doneText" value="その他の情報を共有しました"/>
    <c:set var="joukyouTitle" value="状況地図（その他）"/>
    <c:set var="pinImage" value="pin1_green.png"/>
  </c:when>
  <c:otherwise>
    <c:set var="title1" value="状況地図"/>
    <c:set var="joukyouTitle" value="状況地図"/>
    <c:set var="pinImage" value=""/>
  </c:otherwise>
</c:choose>
<c:set var="pageSub" value="${page=='ima' ? imaLabel : (page=='tizu' ? '地図から場所を指定' : (page=='nyuuryoku' ? '入力して場所を指定' : ''))}"/>
<%-- 戻り先（カテゴリのサブメニュー） --%>
<c:set var="backUrl" value="${f:url('/sp2/index')}?menuid=${menuid}${empty kind ? '' : '&kind='}${kind}"/>
<!DOCTYPE html>
<html class="sp2-html">
  <head>
    <meta charset="utf-8" />
    <meta name="viewport" content="width=device-width,initial-scale=1" />
    <meta name="_csrf" content="${_csrf.token}" />
    <meta name="_csrf_header" content="${_csrf.headerName}" />

    <script src="${f:url('/js/jquery-1.12.5-sec.min.js')}" type="text/javascript"></script>
    <script type="text/javascript" src="${f:url('/js/jquery-ui-1.10.3/ui/minified/jquery-ui.min.js')}"></script>
    <script src="${f:url('/js/ext-4.2.1.883/ext-all.js')}"></script>
    <script src="${f:url('/js/ext-4.2.1.883/ux/DataView/LabelEditor.js')}"></script>
    <script src="${f:url('/js/ext-4.2.1.883/ux/DataView/DragSelector.js')}"></script>
    <script src="${f:url('/js/ext-4.2.1.883/locale/ext-lang-ja.js')}"></script>
    <script src="${f:url('/js/ol6/ol.js')}"></script>
    <script src="${f:url('/js/ol6/ol6_wrapper.js')}"></script>
    <script src="${f:url('/js/ol6/olgm.js')}"></script>
    <script src="${f:url('/js/ol6/proj/proj4.js')}"></script>
    <script src="${f:url('/js/ol6/proj/defs.js')}"></script>
    <script src="${f:url('/js/ol6/format/Memo.js')}"></script>
    <script src="${f:url('/js/noty/jquery.noty.js')}"></script>
    <script src="${f:url('/js/noty/layouts/top.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/ol/control/CenterCursor.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/ol/source/GSI.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/ol/interaction/Transform.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/ol/sp/interaction/Transform.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/falutil.js')}"></script>

	<script type="text/javascript">
    var SaigaiTask = {
        contextPath: "<%=request.getContextPath()%>",
        ajaxcsrfToken: $("meta[name='_csrf']").attr("content")
    };
    </script>

    <script src="${f:url('/js/saigaitask.pageurl.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Class.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/sp/Map.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/EcommapInfo.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/Icon.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/Layer.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/Layer/Type.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/Layer/LayerInfo.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/Layer/AttrInfo.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/Layer/WMSLayer.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/Layer/GoogleLayer.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/Layer/WebtisLayer.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/Layer/Memo.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/Layer/DrawLayer.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/Layer/TimeSeriesType.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/sp/Map/Layer/SpDrawLayer.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/control.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/control/SnapControl.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/util.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/util/CommonUtil.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/API.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/view.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/view/ContentsFormPanel.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/sp/Map/view/SpContentsFormPanel.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/sp/Map/view/SpContentsFormWindow.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/view/ContentsFileFormPanel.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/Map/view/DrawToolbar.js')}"></script>
    <script src="${f:url('/js/SaigaiTaskJS6/lib/SaigaiTask/sp/Map/view/SpDrawToolbar.js')}"></script>

    <link rel="stylesheet" type="text/css" href="${f:url('/js/jquery-ui-1.10.3/themes/base/minified/jquery-ui.min.css')}" />
    <link rel="stylesheet" type="text/css" href="${f:url('/js/ol6/ol.css')}">
    <link rel="stylesheet" type="text/css" href="${f:url('/css/sp2.css')}"  type="text/css" />

    <%-- 住所入力画面のジオコーディングはサーバ側（/sp2/api/geocode）で Google Geocoding API を呼ぶ。
         ブラウザに API キーは渡さない。Google 以外のジオコーダは想定しない（20261008 変更） --%>

    <script type="text/javascript">
    $(function() {
        // 画面の設定（サーバ側 Sp2IndexAction から渡される）
        var SP2 = {
            cat: '${cat}',
            page: '${page}',
            menuid: ${empty menuid ? 0 : menuid},
            kind: '${f:h(kind)}',
            kindValue: '${f:h(kindValue)}',
            layerId: '${f:h(sp2LayerId)}',
            mapId: ${empty sp2MapId ? 0 : sp2MapId},
            attr: {
                message: '${f:h(ATTR_MESSAGE)}',
                name: '${f:h(ATTR_NAME)}',
                status: '${f:h(ATTR_STATUS)}',
                poster: '${f:h(ATTR_POSTER)}',
                address: '${f:h(ATTR_ADDRESS)}',
                kind: '${f:h(ATTR_KIND)}',
                hidden: '${f:h(ATTR_HIDDEN)}'
            },
            statusDefault: '${f:h(STATUS_DEFAULT)}',
            detailAttrs: '${f:h(DETAIL_ATTRS)}'.split(',').filter(function(s) { return s.length > 0; }),
            posterCookie: '${f:h(POSTER_COOKIE)}',
            hiddenCql: "${HIDDEN_CQL}",
            pinImage: '${pinImage}'
        };

        // フォントサイズを設定
        var fontSize;
        var setFontSize = function() {
            fontSize = $(window).height() * 0.016 + $(window).width() * 0.002;
            $('html').css('font-size', fontSize + 'px');
        };
        window.addEventListener("resize", function(e) {
            setFontSize();
        });
        setFontSize();

        var loading = $('.sp2-loading');

        // 投稿者ID（ブラウザごとに UUID を生成してクッキーに保存する）
        var getPosterId = function() {
            var m = document.cookie.match(new RegExp('(?:^|; )' + SP2.posterCookie + '=([^;]*)'));
            if (m) return decodeURIComponent(m[1]);
            var id;
            if (window.crypto && crypto.randomUUID) {
                id = crypto.randomUUID();
            }
            else {
                id = 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, function(c) {
                    var r = Math.random() * 16 | 0;
                    return (c == 'x' ? r : (r & 3 | 8)).toString(16);
                });
            }
            document.cookie = SP2.posterCookie + '=' + encodeURIComponent(id) + '; path=/; max-age=' + (60 * 60 * 24 * 365 * 10) + '; SameSite=Lax';
            return id;
        };

        // 確認ダイアログ
        var confirm = function(text, callback) {
            $('#sp2-dialog .sp2-dialog-text').html(text);
            $('#sp2-dialog').dialog({
                modal: true,
                title: '',
                minWidth: fontSize * 26,
                buttons: [{
                    text: 'ＯＫ',
                    click: function() {
                        $(this).dialog('close');
                        callback();
                    }
                }, {
                    text: 'キャンセル',
                    click: function() {
                        $(this).dialog('close');
                    }
                }]
            });
        };

        // 通知ダイアログ（閉じるボタンのみ）
        var notice = function(text) {
            $('#sp2-dialog .sp2-dialog-text').html(text);
            $('#sp2-dialog').dialog({
                modal: true,
                title: '',
                minWidth: fontSize * 26,
                buttons: [{
                    text: '閉じる',
                    click: function() {
                        $(this).dialog('close');
                    }
                }]
            });
        };

        // 画面遷移
        var goto = function(url) {
            loading.show();
            location.href = url;
        };

        //-------------------------------------------------------------
        // 地図（住所入力画面以外）
        //-------------------------------------------------------------
        var map = null, ecommap = null, layerInfo = null, drawToolbar = null, drawLayer = null;
        <c:if test="${page!='nyuuryoku'}">
	    var ecommapInfo = ${mapDto.ecommapInfoJSON};
	    var options = ${pageDto.formJSON};

	    // 地図の初期化
	    SaigaiTask.PageURL.setInitParams(options);
	    map = window.map = new SaigaiTask.sp.Map('sp2-map', {
	        ecommapInfo: ecommapInfo,
	        api: new SaigaiTask.Map.SaigaiTask2API(SaigaiTask.contextPath),
	        icon: new SaigaiTask.Map.Icon("${f:url('/js/SaigaiTaskJS6/css')}"),
	        initHome: true
        });

        // attribution 以外の control を削除
        var controls = [];
        map.map.getControls().forEach(function(control) {
	        var attribution = control instanceof ol.control.Attribution;
	        if (!attribution)
	            controls.push(control);
        });
        controls.forEach(function(control) {
	        map.map.removeControl(control);
        });

        ecommap = map.ecommaps[0];
        layerInfo = ecommap.getLayerInfosByTypes([SaigaiTask.Map.Layer.Type.LOCAL])[0];
        if (!SP2.layerId && layerInfo) SP2.layerId = layerInfo.layerId;
        if (!SP2.mapId && layerInfo) SP2.mapId = layerInfo.ecommap.mapInfo.mapId;

        // 「状況地図で非表示」の投稿を地図画像から除く（WMS に CQL_FILTER を付ける）
        // 登録情報レイヤは1つの WMS リクエスト（LAYERS=c34,c33,c32）にまとめられるため、
        // GeoServer の仕様に合わせて LAYERS の数だけ同じフィルタを「;」区切りで並べる
        var applyHiddenFilter = function(layer) {
            try {
                var src = layer.getSource();
                var layersParam = src.getParams().LAYERS || '';
                var n = layersParam ? layersParam.split(',').length : 0;
                if (!n) return;
                var cql = [];
                for (var i = 0; i < n; i++) cql.push(SP2.hiddenCql);
                src.updateParams({ CQL_FILTER: cql.join(';') });
            } catch (e) {
                console.warn(e);
            }
        };
        var wmsLayers = [];
        ecommap.contentsLayers.forEach(function(li) {
            var layer = li.getLayer();
            if (layer && layer.getSource && wmsLayers.indexOf(layer) < 0) wmsLayers.push(layer);
        });
        wmsLayers.forEach(function(layer) {
            applyHiddenFilter(layer);
            // レイヤのパラメータが再構築された（refreshParams）あとにも再適用する
            if (layer.on) layer.on('refreshParams', function() { applyHiddenFilter(layer); });
        });

        var contentsFormWindow = new SaigaiTask.sp.Map.view.SpContentsFormWindow({
	        stmap: map,
	        layerInfo: layerInfo,
	        drawGeometryOnly: false
        });
        drawToolbar = contentsFormWindow.drawToolbar;
	    drawLayer = drawToolbar.drawLayer;

        // 登録フォーム（ExtJS）を非表示にする
        var regform = $(contentsFormWindow.window.getEl().dom);
        regform.hide();

        // 点移動のアイコンを設定
        var setStyle = function(menuId) {
            var iconImage = menuId == ${MENUID_KYUUJO} ? 'pin1_red.png' :
                            menuId == ${MENUID_BUSSI} ? 'pin1_blue.png' :
                            menuId == ${MENUID_SONOTA} ? 'pin1_green.png' : '';
            var style = new ol.style.Style({
	            image: new ol.style.Icon({
                    src: "${f:url('/images/sp2/')}" + iconImage,
                    scale: 0.5,
                    size:[60, 110],
                    anchor:[0.5, 0.90909]
                })
            });
            drawLayer.layer.setStyle(style);
        };
        setStyle(${menuid});

        // 現在位置を取得
        <c:if test="${page=='ima'}">
        loading.show();
	    navigator.geolocation.getCurrentPosition(
		    function(position) {
                loading.hide();
		        if (!position || !position.coords || position.coords.longitude == null || position.coords.latitude == null) {
		            alert('現在位置を取得できません');
		            return;
		        }
                var lonlat = [position.coords.longitude, position.coords.latitude];
		        var coord = ol.proj.transform(lonlat, "EPSG:4326", "EPSG:3857");
		        // 地図の中心を移動する
                map.map.getView().setCenter(coord);
                // 点を移動する
                drawLayer.moveSinglePoint(coord);
            },
		    // エラー
		    function(error) {
                loading.hide();
		        alert('現在位置を取得できません：code=' + error.code);
            },
		    // オプション
		    {
		        enableHighAccuracy: true,
		        timeout: 10000,
		        maximumAge: 0
		    }
	    );
        </c:if>

	    // 手動で移動できないようにする
        <c:if test="${page=='ima' || page=='joukyou'}">
	    drawLayer.setDragFeatureControlActivation(false);
	    drawLayer.singlePointMoveClickHandler.setActive(false);
        <c:if test="${page=='ima'}">
        map.clickHandler.setActive(false);
        </c:if>
        </c:if>

        // 「状況地図」では点アイコンを非表示にする
        <c:if test="${page=='joukyou'}">
        drawLayer.layer.setVisible(false);
        </c:if>

        // 地物クリック時に情報を表示する
        SaigaiTask.sp.Map.view.SpContentsFormWindow.prototype = {
	        initialize: function(option) {
                <c:if test="${page=='joukyou'}">
                var attrs = {};
                option.content.attrs.forEach(function(attr) {
                    attrs[attr.attrId] = { name: attr.attrName, value: attr.attrValue };
                });
                // 「状況地図で非表示」の投稿は表示しない
                if (attrs[SP2.attr.hidden] && attrs[SP2.attr.hidden].value == '1') {
                    return;
                }
                setStyle(${layerIdIToMenuId}[option.layerInfo.layerId]);
                // メッセージ（全文）
                var message = attrs[SP2.attr.message] ? attrs[SP2.attr.message].value : '';
                $('#sp2-detail-text').text(message);
                // 本部の対応状況
                var status = attrs[SP2.attr.status] ? attrs[SP2.attr.status].value : '';
                $('#sp2-detail-status').remove();
                if (status) {
                    $('#sp2-detail-text').after($('<div id="sp2-detail-status" class="sp2-detail-status">').append(statusBadge(status)));
                }
                // その他の属性（SaigaiTask.properties の SP2_DETAIL_ATTRS）
                $('#sp2-detail-attrs').empty();
                SP2.detailAttrs.forEach(function(attrId) {
                    if (attrId == SP2.attr.message || attrId == SP2.attr.status || attrId == SP2.attr.hidden || attrId == SP2.attr.poster) return;
                    var attr = attrs[attrId];
                    if (!attr || !attr.value) return;
                    $('#sp2-detail-attrs').append($('<div class="sp2-detail-attr">').text(attr.name + '：' + attr.value));
                });
                // 写真
                $('#sp2-photo').empty();
                for (var i = 0; i < option.content.files.length; i += 2) {
                    var url = option.content.files[i];
                    $('#sp2-photo').append($('<img>').attr('src', url));
                }
                $('#sp2-detail').show();
                var lonlat = option.feature.getGeometry().getCoordinates();
		        var coord = ol.proj.transform(lonlat, "EPSG:4326", "EPSG:3857");
                drawLayer.moveSinglePoint(coord);
                </c:if>
            }
        };
        $('#sp2-detail').on('click', function() {
            $('#sp2-detail').hide();
            drawLayer.layer.setVisible(false);
        });

        // 地図をクリックしたときにポップアップを閉じる
        map.popupManager = {
            closeAll: function() {
                $('#sp2-detail').hide();
                drawLayer.layer.setVisible(false);
            }
        };

	    // 地物クリックの検知範囲を、ピンアイコンの形状に合うように調整する
	    var searchContentsByBbox = SaigaiTask.Map.prototype.searchContentsByBbox;
	    SaigaiTask.Map.prototype.searchContentsByBbox = function(bbox, options) {
		    // bbox の中心の座標（クリック位置）
		    var lonlat = [(bbox[0] + bbox[2]) * 0.5, (bbox[1] + bbox[3]) * 0.5];
		    var coord = ol.proj.transform(lonlat, "EPSG:4326", "EPSG:3857");
            var pixel = map.map.getPixelFromCoordinate(coord);
            // 検知範囲を設定
            var pixels = [[pixel[0] - 20, pixel[1] + 40], [pixel[0] + 20, pixel[1] - 10]];
            var coords = [map.map.getCoordinateFromPixel(pixels[0]), map.map.getCoordinateFromPixel(pixels[1])];
            var bboxCoord = [coords[0][0], coords[0][1], coords[1][0], coords[1][1]];
		    var bboxLonlat = ol.proj.transformExtent(bboxCoord, "EPSG:3857", "EPSG:4326");
		    searchContentsByBbox.call(map, bboxLonlat, options);
	    };
        </c:if>

        // 対応状況のバッジ
        var statusBadge = function(status) {
            var cls = status == '対応済み' ? 'sp2-badge-done' : (status == '対応中' ? 'sp2-badge-doing' : 'sp2-badge-todo');
            return $('<span class="sp2-badge ' + cls + '">').text(status);
        };

        //-------------------------------------------------------------
        // 投稿（ima / tizu / nyuuryoku）
        //-------------------------------------------------------------
        <c:if test="${isPost}">
        // 添付写真
        var files = [];
        $('.sp2-file').on('click', function() {
            $('#input-file').trigger('click');
        });
        $('#input-file').on('change', function(evt) {
            var file = evt.target.files[0];
            if (!file) return;
            var formData = new FormData();
            formData.set('layer', SP2.layerId);
            formData.set('mid', SP2.mapId);
            formData.set('files[0].title', '');
            formData.set('files[0].formFile', file);
            formData.set('_csrf', SaigaiTask.ajaxcsrfToken);
            loading.show();
            $.ajax({
                dataType: 'json',
                type: 'POST',
                url: "${f:url('/page/map/ecommap/contents/uploadFile/')}",
                data: formData,
                processData: false,
                contentType: false,
                success: function(data) {
                    loading.hide();
                    if (data.success) {
                        files.push(data.fileList[0]);
                        // 添付した写真をサムネイル表示する
                        $('#sp2-thumbs').append($('<img>').attr('src', data.fileList[0][0]));
                        notice('“写真をアップロードしました”');
                    }
                    else {
                        notice('写真をアップロードできませんでした<br>' + $('<div>').text(data.msg || '').html());
                    }
                    $('#input-file').val('');
                },
                error: function(XMLHttpRequest, textStatus, errorThrown) {
                    loading.hide();
                    notice('写真をアップロードできませんでした');
                    $('#input-file').val('');
                }
            });
        });

        // 登録する属性を組み立てる
        var buildData = function(wkt) {
            var data = { attrIds: [] };
            var put = function(attrId, value) {
                data.attrIds.push(attrId);
                data['v_' + attrId] = value == null ? '' : value;
            };
            put(SP2.attr.message, $('#input-message').val());
            put(SP2.attr.name, $('#input-name').val());
            put(SP2.attr.poster, getPosterId());
            put(SP2.attr.status, SP2.statusDefault);
            put(SP2.attr.hidden, $('#input-hidden').is(':checked') ? '1' : '0');
            if (SP2.cat == 'kyuujo') put(SP2.attr.kind, SP2.kindValue);
            if (SP2.page == 'nyuuryoku') put(SP2.attr.address, buildAddress());
            data.layer = SP2.layerId;
            data.mid = SP2.mapId;
            data.wkt = wkt;
            if (files.length) data.fileList = JSON.stringify(files);
            data._csrf = SaigaiTask.ajaxcsrfToken;
            return data;
        };

        // 地物を追加する（placeText があれば確認ダイアログに場所を表示する）
        var submit = function(wkt, callback, placeText) {
            var text = '登録します<br>よろしいですか？';
            if (placeText) text = '場所：' + $('<div>').text(placeText).html() + '<br>' + text;
            confirm(text, function() {
                loading.show();
	            $.ajax({
	                dataType: 'json',
	                type: 'POST',
                    traditional: true,
	                url: "${f:url('/page/map/ecommap/contents/create')}",
	                data: buildData(wkt),
	                success: function(data) {
                        loading.hide();
                        if (data.success) {
                            callback();
                        }
                        else {
	                        alert('ERROR: ' + data.msg);
                        }
                    },
	                error: function(XMLHttpRequest, textStatus, errorThrown) {
                        loading.hide();
	                    alert(lang.__("Registration not completed."));
                    }
                });
            });
        };

        // 「要請する」「物資情報を提供する」「その他の情報を共有する」
        $('#sp2-submit').on('click', function() {
            <c:choose>
            <c:when test="${page=='nyuuryoku'}">
            // 住所から座標を求めてから登録する
            var address = buildAddress();
            if (!address) {
                alert('住所を入力してください');
                return;
            }
            geocode(address, function(lonlat, placeText) {
                submit('POINT(' + lonlat[0] + ' ' + lonlat[1] + ')', showComplete, placeText);
            });
            </c:when>
            <c:otherwise>
            var feature = drawToolbar.getDrawFeature('POINT');
            submit(map.getWKT(feature), showComplete);
            </c:otherwise>
            </c:choose>
        });

        // 完了画面
        var showComplete = function() {
            $('#sp2-post').hide();
            $('#sp2-complete').show();
        };
        </c:if>

        //-------------------------------------------------------------
        // 住所入力（nyuuryoku）
        //-------------------------------------------------------------
        <c:if test="${page=='nyuuryoku'}">
        var buildAddress = function() {
            return ($('#input-pref').val() + $('#input-city').val() + $('#input-chome').val() + $('#input-building').val()).replace(/\s+/g, '');
        };

        // ジオコーダ：サーバ経由で Google Geocoding API を呼ぶ（/sp2/api/geocode）。Google 以外は想定しない
        var googleGeocode = function(address, onOk, onNotFound, onError) {
            $.ajax({
                dataType: 'json',
                type: 'GET',
                url: "${f:url('/sp2/api/geocode')}",
                data: { address: address },
                success: function(data) {
                    if (data.success) onOk(data);
                    else if (data.status == 'ZERO_RESULTS') onNotFound();
                    else onError(data.status || data.message || '');
                },
                error: function() { onError(''); }
            });
        };

        // 郵便番号から住所を補完する
        var zipLookup = function() {
            var zip = ($('#input-zip1').val() + $('#input-zip2').val()).replace(/[^0-9]/g, '');
            if (zip.length != 7) return;
            googleGeocode(zip.slice(0, 3) + '-' + zip.slice(3), function(a) {
                $('#input-pref').val(a.pref);
                $('#input-city').val(a.city);
                if (!$('#input-chome').val()) $('#input-chome').val(a.town);
                $('#input-chome').focus();
            }, function() {
                notice('郵便番号に該当する住所が見つかりません');
            }, function(status) {
                notice('郵便番号の検索に失敗しました' + (status ? '（' + status + '）' : ''));
            });
        };
        $('#input-zip1,#input-zip2').on('input', function() {
            if ($('#input-zip1').val().length >= 3 && $('#input-zip2').val().length >= 4) zipLookup();
        });

        // 住所から座標を求める（callback には [lon, lat] と Google が特定した住所を渡す）
        var geocode = function(address, callback) {
            loading.show();
            googleGeocode(address, function(a) {
                loading.hide();
                callback([a.lon, a.lat], (a.formatted || '').replace(/^日本[、, ]*/, ''));
            }, function() {
                loading.hide();
                notice('住所から場所を特定できませんでした<br>住所を見直してください');
            }, function(status) {
                loading.hide();
                notice('住所の検索に失敗しました' + (status ? '（' + status + '）' : ''));
            });
        };
        </c:if>

        //-------------------------------------------------------------
        // 画面遷移
        //-------------------------------------------------------------
        // 「戻る」（カテゴリのサブメニューへ）
        $('#sp2-back').on('click', function(evt) {
            goto("${backUrl}");
            evt.preventDefault();
        });
        // 「メニューに戻る」
        $('#return-menu').on('click', function() {
	        goto("${f:url('/sp2/index')}");
        });
        // 完了画面：「状況地図」
        $('#sp2-joukyou').on('click', function() {
            goto("${f:url('/sp2/map/joukyou')}?menuid=${menuid}${empty kind ? '' : '&kind='}${kind}");
        });
        // 完了画面：「過去の自分の投稿一覧」
        $('#sp2-mylist').on('click', function() {
            goto("${f:url('/sp2/mylist')}");
        });
    });
    </script>
  </head>

  <body class="sp2-body">

    <%-- ファイルアップロード --%>
    <input type="file" id="input-file" accept="image/*" style="display:none;">

    <%-- 投稿画面（今の場所／地図から場所を指定） --%>
    <c:if test="${page=='ima' || page=='tizu'}">
      <div id="sp2-post" class="sp2-page-div">
        <div class="sp2-title">${title1}<br>${pageSub}</div>
        <input type="button" class="sp2-button sp2-file" value="写真を添付">
        <div class="sp2-map-wrap">
          <div id="sp2-map" class="sp2-map"></div>
          <div id="sp2-thumbs" class="sp2-thumbs"></div>
        </div>
        <input type="text" id="input-message" class="sp2-input" placeholder="メッセージを入力">
        <input type="text" id="input-name" class="sp2-input" placeholder="お名前を入力">
        <label class="sp2-check"><input type="checkbox" id="input-hidden">『状況地図』で、他の人に情報を表示しない</label>
        <input type="button" id="sp2-submit" class="sp2-button sp2-button-primary" value="${submitLabel}">
        <div id="sp2-back" class="sp2-title">戻る</div>
      </div>
    </c:if>

    <%-- 投稿画面（入力して場所を指定） --%>
    <c:if test="${page=='nyuuryoku'}">
      <div id="sp2-post" class="sp2-page-div sp2-page-form">
        <div class="sp2-title">${title1}<br>${pageSub}</div>
        <div class="sp2-form-row">
          <label>郵便番号 〒</label>
          <input type="tel" id="input-zip1" class="sp2-input sp2-input-zip" maxlength="3" inputmode="numeric">
          <span class="sp2-form-sep">−</span>
          <input type="tel" id="input-zip2" class="sp2-input sp2-input-zip2" maxlength="4" inputmode="numeric">
        </div>
        <div class="sp2-form-row"><label>都道府県</label><input type="text" id="input-pref" class="sp2-input"></div>
        <div class="sp2-form-row"><label>市区町村</label><input type="text" id="input-city" class="sp2-input"></div>
        <div class="sp2-form-row"><label>丁目・番地</label><input type="text" id="input-chome" class="sp2-input"></div>
        <div class="sp2-form-row"><label>建築名</label><input type="text" id="input-building" class="sp2-input"></div>
        <input type="text" id="input-message" class="sp2-input" placeholder="メッセージを入力">
        <input type="text" id="input-name" class="sp2-input" placeholder="お名前を入力">
        <input type="button" class="sp2-button sp2-file" value="写真を添付">
        <div id="sp2-thumbs" class="sp2-thumbs sp2-thumbs-inline"></div>
        <label class="sp2-check"><input type="checkbox" id="input-hidden">『状況地図』で、他の人に情報を表示しない</label>
        <input type="button" id="sp2-submit" class="sp2-button sp2-button-primary" value="${submitLabel}">
        <div id="sp2-back" class="sp2-title">戻る</div>
      </div>
    </c:if>

    <%-- 完了画面 --%>
    <c:if test="${isPost}">
      <div id="sp2-complete" class="sp2-page-div" style="display:none;">
        <div class="sp2-title">${title1}</div>
        <div class="sp2-title sp2-complete-text">${doneText}<br>「状況地図」と<br>「過去の自分の投稿一覧」から<br>確認できます</div>
        <div class="sp2-button-group">
          <input type="button" id="sp2-joukyou" class="sp2-button" value="状況地図">
          <input type="button" id="sp2-mylist" class="sp2-button" value="過去の自分の投稿一覧">
        </div>
        <div id="return-menu" class="sp2-title">メニューに戻る</div>
      </div>
    </c:if>

    <%-- 状況地図 --%>
    <c:if test="${page=='joukyou'}">
      <div id="sp2-joukyou-page" class="sp2-page-div">
        <div class="sp2-title">${joukyouTitle}</div>
        <div id="sp2-map" class="sp2-map" style="height:80%;"></div>
        <c:choose>
          <c:when test="${cat=='all'}"><div id="return-menu" class="sp2-title">メニューに戻る</div></c:when>
          <c:otherwise><div id="sp2-back" class="sp2-title">戻る</div></c:otherwise>
        </c:choose>
      </div>

      <%-- 詳細情報 --%>
      <div id="sp2-detail" class="sp2-detail" style="display:none;">
        <div id="sp2-detail-body">
          <div id="sp2-detail-text" class="sp2-detail-text"></div>
          <div id="sp2-detail-attrs" class="sp2-detail-attrs"></div>
          <div id="sp2-photo" class="sp2-photo"></div>
        </div>
      </div>
    </c:if>

    <%-- ローディング表示 --%>
    <div class="sp2-loading" style="display:none;"></div>

    <%-- ダイアログ --%>
    <div id="sp2-dialog"  style="display:none; font-size:1rem;">
      <div class="sp2-dialog-text"></div>
    </div>
  </body>
</html>
<%-- 20261007 UPDATE END --%>
