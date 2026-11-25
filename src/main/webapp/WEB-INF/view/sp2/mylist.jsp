<%-- 20261007 SV ADD START --%>
<%-- 過去の自分の投稿一覧（投稿者IDクッキーで絞り込み。一覧 → 詳細 → 再編集／削除） --%>
<!DOCTYPE html>
<html class="sp2-html">
  <head>
    <meta charset="utf-8" />
    <meta name="viewport" content="width=device-width,initial-scale=1" />
    <meta name="_csrf" content="${_csrf.token}" />
    <meta name="_csrf_header" content="${_csrf.headerName}" />

    <script src="${f:url('/js/jquery-1.12.5-sec.min.js')}" type="text/javascript"></script>
    <script type="text/javascript" src="${f:url('/js/jquery-ui-1.10.3/ui/minified/jquery-ui.min.js')}"></script>
    <script src="${f:url('/js/ol6/ol.js')}"></script>
    <link rel="stylesheet" type="text/css" href="${f:url('/js/jquery-ui-1.10.3/themes/base/minified/jquery-ui.min.css')}" />
    <link rel="stylesheet" type="text/css" href="${f:url('/js/ol6/ol.css')}">
    <link rel="stylesheet" type="text/css" href="${f:url('/css/sp2.css')}"  type="text/css" />

    <script type="text/javascript">
    $(function() {
        var csrf = $("meta[name='_csrf']").attr("content");
        var SP2 = {
            mapId: ${empty sp2MapId ? 0 : sp2MapId},
            menuKyuujo: ${MENUID_KYUUJO},
            menuBussi: ${MENUID_BUSSI},
            menuSonota: ${MENUID_SONOTA},
            attr: {
                message: '${f:h(ATTR_MESSAGE)}',
                name: '${f:h(ATTR_NAME)}',
                status: '${f:h(ATTR_STATUS)}',
                address: '${f:h(ATTR_ADDRESS)}',
                hidden: '${f:h(ATTR_HIDDEN)}'
            },
            posterCookie: '${f:h(POSTER_COOKIE)}'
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

        // 投稿者ID（クッキー。無ければ投稿していないので空）
        var getPosterId = function() {
            var m = document.cookie.match(new RegExp('(?:^|; )' + SP2.posterCookie + '=([^;]*)'));
            return m ? decodeURIComponent(m[1]) : '';
        };
        var posterId = getPosterId();

        // ダイアログ
        var dialog = function(text, buttons) {
            $('#sp2-dialog .sp2-dialog-text').html(text);
            $('#sp2-dialog').dialog({ modal: true, title: '', minWidth: fontSize * 26, buttons: buttons });
        };
        var confirm = function(text, callback) {
            dialog(text, [
                { text: 'ＯＫ', click: function() { $(this).dialog('close'); callback(); } },
                { text: 'キャンセル', click: function() { $(this).dialog('close'); } }
            ]);
        };
        var notice = function(text) {
            dialog(text, [{ text: '閉じる', click: function() { $(this).dialog('close'); } }]);
        };

        var goto = function(url) {
            loading.show();
            location.href = url;
        };

        // 対応状況のバッジ
        var statusBadge = function(status) {
            var cls = status == '対応済み' ? 'sp2-badge-done' : (status == '対応中' ? 'sp2-badge-doing' : 'sp2-badge-todo');
            return $('<span class="sp2-badge ' + cls + '">').text(status || '未対応');
        };

        // 画面の切り替え
        var showPage = function(id) {
            $('#sp2-list-page,#sp2-detail-page').hide();
            $(id).show();
        };

        //-------------------------------------------------------------
        // 一覧
        //-------------------------------------------------------------
        var posts = [];
        var loadList = function() {
            var list = $('#sp2-list').empty();
            if (!posterId) {
                list.append($('<div class="sp2-list-empty">').text('この端末からの投稿はありません'));
                return;
            }
            loading.show();
            $.ajax({
                dataType: 'json',
                type: 'GET',
                url: "${f:url('/sp2/api/myposts')}",
                data: { posterid: posterId },
                success: function(data) {
                    loading.hide();
                    if (!data.success) {
                        notice('一覧を取得できませんでした');
                        return;
                    }
                    posts = data.posts;
                    if (!posts.length) {
                        list.append($('<div class="sp2-list-empty">').text('この端末からの投稿はありません'));
                        return;
                    }
                    posts.forEach(function(post, idx) {
                        var item = $('<div class="sp2-list-item">').attr('data-idx', idx);
                        item.append($('<div class="sp2-list-left">')
                            .append($('<div class="sp2-list-date">').text(post.date))
                            .append($('<div class="sp2-list-time">').text(post.time)));
                        item.append($('<div class="sp2-list-right">')
                            .append($('<div class="sp2-list-category">').text(post.category))
                            .append(statusBadge(post.status)));
                        list.append(item);
                    });
                },
                error: function() {
                    loading.hide();
                    notice('一覧を取得できませんでした');
                }
            });
        };
        $('#sp2-list').on('click', '.sp2-list-item', function() {
            showDetail(posts[$(this).attr('data-idx')]);
        });

        //-------------------------------------------------------------
        // 詳細
        //-------------------------------------------------------------
        var current = null;
        var detailMap = null;
        var markerLayer = null;
        //20261026 SV ADD START
        // 再編集（位置・写真）の状態
        var editMode = false;
        var movedLonLat = null;   // 編集中に地図タップで移動した位置 [経度, 緯度]（動かしていなければ null）
        var editFiles = [];       // 編集中の添付写真 [[URL, タイトル], ...]
        var filesChanged = false; // 写真を追加・削除したか
        //20261026 ADD END

        // 詳細の地図（地理院タイル＋ピン）
        var initDetailMap = function() {
            if (detailMap) return;
            markerLayer = new ol.layer.Vector({ source: new ol.source.Vector() });
            detailMap = new ol.Map({
                target: 'sp2-detail-map',
                controls: [new ol.control.Attribution({ collapsible: false })],
                interactions: ol.interaction.defaults({ mouseWheelZoom: false, pinchRotate: false }),
                layers: [
                    new ol.layer.Tile({
                        source: new ol.source.XYZ({
                            url: 'https://cyberjapandata.gsi.go.jp/xyz/std/{z}/{x}/{y}.png',
                            attributions: '<a href="https://maps.gsi.go.jp/development/ichiran.html" target="_blank">地理院タイル</a>'
                        })
                    }),
                    markerLayer
                ],
                view: new ol.View({ center: [0, 0], zoom: 15 })
            });
            //20261026 SV ADD START
            // 再編集中は地図タップでピンを移動できるようにする（保存済みの住所属性はそのまま残す）
            detailMap.on('singleclick', function(evt) {
                if (!editMode) return;
                var lonlat = ol.proj.toLonLat(evt.coordinate);
                movedLonLat = lonlat;
                showMarker(lonlat[0], lonlat[1], current.menuid);
            });
            //20261026 ADD END
        };
        var showMarker = function(lon, lat, menuid) {
            var iconImage = menuid == SP2.menuKyuujo ? 'pin1_red.png' : (menuid == SP2.menuBussi ? 'pin1_blue.png' : 'pin1_green.png');
            var coord = ol.proj.fromLonLat([lon, lat]);
            var feature = new ol.Feature(new ol.geom.Point(coord));
            feature.setStyle(new ol.style.Style({
                image: new ol.style.Icon({
                    src: "${f:url('/images/sp2/')}" + iconImage,
                    scale: 0.5,
                    size: [60, 110],
                    anchor: [0.5, 0.90909]
                })
            }));
            markerLayer.getSource().clear();
            markerLayer.getSource().addFeature(feature);
            detailMap.getView().setCenter(coord);
            detailMap.updateSize();
        };

        var showDetail = function(post) {
            current = post;
            $('#sp2-detail-date').text(post.date);
            $('#sp2-detail-time').text(post.time);
            $('#sp2-detail-category').text(post.category);
            $('#sp2-detail-status').empty().append(statusBadge(post.status));
            $('#sp2-detail-message').text(post.message);
            $('#sp2-detail-address').text(post.address || '').toggle(!!post.address);
            $('#sp2-detail-hidden').toggle(!!post.hidden);
            $('#sp2-detail-photo').empty();
            setEditMode(false);
            showPage('#sp2-detail-page');
            initDetailMap();
            if (post.lon != null && post.lat != null) showMarker(post.lon, post.lat, post.menuid);

            // 写真は登録情報取得 API から取得する
            loading.show();
            $.ajax({
                dataType: 'json',
                type: 'GET',
                url: "${f:url('/sp2/api/mypost/get')}",
                data: { layer: post.layer, fid: post.fid, mid: SP2.mapId, posterid: posterId },
                success: function(data) {
                    loading.hide();
                    if (!data.success) return;
                    var files = data.files || [];
                    //20261026 SV UPDATE START 写真を編集（削除・再添付）できるよう、ファイルリストを保持して描画は renderPhotos で行う
                    //for (var i = 0; i < files.length; i += 2) {
                    //    $('#sp2-detail-photo').append($('<img>').attr('src', files[i]));
                    //}
                    // 登録情報の files は [URL, タイトル, URL, タイトル, ...] の並び
                    current.files = [];
                    for (var i = 0; i < files.length; i += 2) {
                        current.files.push([files[i], files[i + 1] || '']);
                    }
                    renderPhotos(false);
                    //20261026 UPDATE END
                },
                error: function() {
                    loading.hide();
                }
            });
        };

        //20261026 SV ADD START
        //-------------------------------------------------------------
        // 写真の表示・編集（編集モード中は削除・追加が可能。「再投稿」で確定）
        //-------------------------------------------------------------
        var renderPhotos = function(editing) {
            var area = $('#sp2-detail-photo').empty();
            var list = editing ? editFiles : (current && current.files ? current.files : []);
            list.forEach(function(file, idx) {
                var item = $('<span class="sp2-photo-item">').append($('<img>').attr('src', file[0]));
                if (editing) {
                    item.append($('<span class="sp2-photo-delete" title="削除">').html('&#10005;').on('click', function() {
                        editFiles.splice(idx, 1);
                        filesChanged = true;
                        renderPhotos(true);
                    }));
                }
                area.append(item);
            });
        };

        // 「写真を追加」（アップロードは即時行い、投稿への添付は「再投稿」で確定する）
        $('#sp2-photo-add').on('click', function() {
            $('#sp2-edit-file').trigger('click');
        });
        $('#sp2-edit-file').on('change', function(evt) {
            var file = evt.target.files[0];
            if (!file) return;
            var formData = new FormData();
            formData.set('layer', current.layer);
            formData.set('mid', SP2.mapId);
            formData.set('files[0].title', '');
            formData.set('files[0].formFile', file);
            formData.set('_csrf', csrf);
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
                        editFiles.push(data.fileList[0]);
                        filesChanged = true;
                        renderPhotos(true);
                        notice('写真をアップロードしました<br>「再投稿」を押すと反映されます');
                    }
                    else {
                        notice('写真をアップロードできませんでした<br>' + $('<div>').text(data.msg || '').html());
                    }
                    $('#sp2-edit-file').val('');
                },
                error: function() {
                    loading.hide();
                    notice('写真をアップロードできませんでした');
                    $('#sp2-edit-file').val('');
                }
            });
        });
        //20261026 ADD END

        // 再編集
        var setEditMode = function(editing) {
            $('#sp2-detail-message').toggle(!editing);
            $('#sp2-detail-edit').toggle(!editing);
            $('#sp2-detail-textarea').toggle(editing);
            $('#sp2-detail-repost').toggle(editing);
            if (editing) {
                $('#sp2-detail-textarea').val(current.message).focus();
            }
            //20261026 SV ADD START 位置（地図タップ）と写真（削除・追加）も編集できるようにする
            editMode = editing;
            movedLonLat = null;
            filesChanged = false;
            editFiles = current && current.files ? current.files.slice() : [];
            $('#sp2-detail-map-hint').toggle(editing);
            $('#sp2-photo-add').toggle(editing);
            renderPhotos(editing);
            //20261026 ADD END
        };
        $('#sp2-detail-edit').on('click', function() { setEditMode(true); });
        $('#sp2-detail-repost').on('click', function() {
            var message = $('#sp2-detail-textarea').val();
            confirm('再投稿します<br>よろしいですか？', function() {
                var data = { layer: current.layer, mid: SP2.mapId, fid: current.fid, attrIds: [SP2.attr.message], posterid: posterId, _csrf: csrf };
                data['v_' + SP2.attr.message] = message;
                //20261026 SV ADD START
                // 位置を動かした場合のみ図形を更新する（保存済みの住所属性は変更しない）
                if (movedLonLat) data.wkt = 'POINT(' + movedLonLat[0] + ' ' + movedLonLat[1] + ')';
                // 写真を追加・削除した場合のみファイルリストを置き換える
                if (filesChanged) data.fileList = JSON.stringify(editFiles);
                //20261026 ADD END
                loading.show();
                $.ajax({
                    dataType: 'json',
                    type: 'POST',
                    traditional: true,
                    url: "${f:url('/sp2/api/mypost/update')}",
                    data: data,
                    success: function(res) {
                        loading.hide();
                        if (res.success) {
                            current.message = message;
                            //20261026 SV ADD START
                            if (movedLonLat) {
                                current.lon = movedLonLat[0];
                                current.lat = movedLonLat[1];
                            }
                            if (filesChanged) current.files = editFiles.slice();
                            //20261026 ADD END
                            $('#sp2-detail-message').text(message);
                            setEditMode(false);
                            notice('再投稿しました');
                            // 履歴レイヤは更新で地物IDが変わるため一覧を取り直す
                            loadList();
                        }
                        else {
                            notice('再投稿できませんでした<br>' + $('<div>').text(res.msg || res.message || '').html());
                        }
                    },
                    error: function() {
                        loading.hide();
                        notice('再投稿できませんでした');
                    }
                });
            });
        });

        // 削除
        $('#sp2-detail-delete').on('click', function() {
            confirm('この投稿を削除します<br>よろしいですか？', function() {
                loading.show();
                $.ajax({
                    dataType: 'json',
                    type: 'POST',
                    url: "${f:url('/sp2/api/mypost/delete')}",
                    data: { layer: current.layer, mid: SP2.mapId, fid: current.fid, posterid: posterId, _csrf: csrf },
                    success: function(res) {
                        loading.hide();
                        if (res.success) {
                            notice('削除しました');
                            showPage('#sp2-list-page');
                            loadList();
                        }
                        else {
                            notice('削除できませんでした<br>' + $('<div>').text(res.message || '').html());
                        }
                    },
                    error: function() {
                        loading.hide();
                        notice('削除できませんでした');
                    }
                });
            });
        });

        // 戻る
        $('#sp2-list-back').on('click', function() { goto("${f:url('/sp2/index')}"); });
        $('#sp2-detail-back').on('click', function() { showPage('#sp2-list-page'); });

        loadList();
    });
    </script>
  </head>

  <body class="sp2-body">

    <%-- 一覧 --%>
    <div id="sp2-list-page" class="sp2-page-div sp2-page-list">
      <div class="sp2-bar">過去の自分の投稿一覧</div>
      <div id="sp2-list" class="sp2-list"></div>
      <div id="sp2-list-back" class="sp2-bar sp2-bar-button">戻る</div>
    </div>

    <%-- 詳細 --%>
    <div id="sp2-detail-page" class="sp2-page-div sp2-page-list" style="display:none;">
      <div class="sp2-bar sp2-bar-left">
        <div id="sp2-detail-date" class="sp2-list-date"></div>
        <div id="sp2-detail-time" class="sp2-list-time"></div>
      </div>
      <div class="sp2-detail-sheet">
        <div class="sp2-detail-head">
          <span id="sp2-detail-category" class="sp2-detail-category"></span>
          <span id="sp2-detail-status"></span>
          <span id="sp2-detail-delete" class="sp2-trash" title="削除">&#128465;</span>
        </div>
        <div id="sp2-detail-map" class="sp2-detail-map"></div>
        <%-- 20261026 SV ADD START --%>
        <div id="sp2-detail-map-hint" class="sp2-map-hint" style="display:none;">地図をタップすると位置を変更できます</div>
        <%-- 20261026 ADD END --%>
        <div class="sp2-detail-label">
          <span>要請内容</span>
          <span id="sp2-detail-edit" class="sp2-edit-button">再編集</span>
          <span id="sp2-detail-repost" class="sp2-edit-button" style="display:none;">再投稿</span>
        </div>
        <div id="sp2-detail-message" class="sp2-detail-message"></div>
        <textarea id="sp2-detail-textarea" class="sp2-detail-textarea" style="display:none;"></textarea>
        <div id="sp2-detail-address" class="sp2-detail-address" style="display:none;"></div>
        <div id="sp2-detail-hidden" class="sp2-detail-hidden" style="display:none;">『状況地図』には表示していません</div>
        <div id="sp2-detail-photo" class="sp2-photo"></div>
        <%-- 20261026 SV ADD START --%>
        <span id="sp2-photo-add" class="sp2-edit-button sp2-photo-add" style="display:none;">写真を追加</span>
        <input type="file" id="sp2-edit-file" accept="image/*" style="display:none;" />
        <%-- 20261026 ADD END --%>
      </div>
      <div id="sp2-detail-back" class="sp2-bar sp2-bar-button">戻る</div>
    </div>

    <%-- ローディング表示 --%>
    <div class="sp2-loading" style="display:none;"></div>

    <%-- ダイアログ --%>
    <div id="sp2-dialog" style="display:none; font-size:1rem;">
      <div class="sp2-dialog-text"></div>
    </div>
  </body>
</html>
<%-- 20261007 ADD END --%>
