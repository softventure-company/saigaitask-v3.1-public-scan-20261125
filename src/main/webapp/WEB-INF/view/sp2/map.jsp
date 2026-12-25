<%@include file="../common/lang_resource.jsp" %>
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

    <%-- ファイルアップロード --%>
    <input type="file" id="input-file" style="display:none;">

    <%-- 救助 --%>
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

    <%-- 物資 --%>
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

    <%-- その他 --%>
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

    <%-- 状況地図 --%>
    <c:if test="${menuid==MENUID_ALL}">
      <div id="joukyou" class="sp2-page-div">
        <div class="sp2-title">状況地図</div>
        <div id="sp2-map" class="sp2-map" style="height:80%;"></div>
        <div id="return-menu2" class="sp2-title">メニューに戻る</div>
      </div>
    </c:if>

    <%-- 詳細情報 --%>
    <c:if test="${page=='joukyou'}">
      <div id="sp2-detail" class="sp2-detail" style="display:none;">
        <div>
          <div id="sp2-detail-text" class="sp2-detail-text"></div>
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

