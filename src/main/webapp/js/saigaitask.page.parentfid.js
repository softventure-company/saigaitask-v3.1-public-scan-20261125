/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */

/**
 * 親IDの初期化
 */
SaigaiTask.Page.Parentfid = function(options) {
	this.initialize(options);
};

SaigaiTask.Page.Parentfid.prototype = {
	
}


/** 親地物情報 */
SaigaiTask.Page.Parentfid.parentinfo = null;
SaigaiTask.Page.Parentfid.setParentInfo = function(layerId, fid, uuid) {
	// 親地物情報を更新
	SaigaiTask.Page.Parentfid.parentinfo = {
		layerId: layerId,
		fid: fid,
		uuid: uuid
	};

	// 親ID（地物親子関係）を更新
	SaigaiTask.Page.Parentfid.updateParentChildRelation();
};

/** 子地物情報 */
SaigaiTask.Page.Parentfid.childinfo = null;
SaigaiTask.Page.Parentfid.setChildInfo = function(layerId, fid, uuid) {
	// 子地物情報を更新
	SaigaiTask.Page.Parentfid.childinfo = {
		layerId: layerId,
		fid: fid,
		uuid: uuid
	};

	// 親ID（地物親子関係）を更新
	SaigaiTask.Page.Parentfid.updateParentChildRelation();
};

/**
 * 親ID（地物親子関係）を更新
 */
SaigaiTask.Page.Parentfid.updateParentChildRelation = function() {
	var parentinfo = SaigaiTask.Page.Parentfid.parentinfo;
	var childinfo = SaigaiTask.Page.Parentfid.childinfo;

	// どちらか選択中なら、マウスカーソルをポインタに変更（デバッグ用）
	//document.body.style.cursor='pointer';

	// 親地物、子地物どちらか未設定なら親ID設定はキャンセル
	if(parentinfo==null) {
		noty({
			text: lang.__("Child selected. Please select the parent next."),
			//type: 'success',
			timeout: 1000, // 1秒で自動的に閉じる
			layout: 'top'
		});
		return false;
	}
	if(childinfo==null) {
		noty({
			text: lang.__("Parent selected. Please select the child next."),
			//type: 'success',
			timeout: 1000, // 1秒で自動的に閉じる
			layout: 'top'
		});
		return false;
	}

	// レイヤIDが異なる場合はキャンセル
	if(parentinfo.layerId!=childinfo.layerId) {
		return false;
	}


	var ret = SaigaiTask.Page.Parentfid.updateParentfid({
		layer: childinfo.layerId,
		fid: childinfo.fid,
		// 地図画面はUUIDあり。リスト画面はUUIDがnullのため、レイヤID.fidで設定し、サーバ側でUUIDに変換する
		st_parentfid: parentinfo.uuid!=null ? parentinfo.uuid : parentinfo.layerId+"."+parentinfo.fid
	});

    return ret;
}


/**
 * 親ID（地物親子関係）を更新
 * @param {String} layer レイヤID
 * @param {String} fid 地物ID
 * @param {String} st_parentfid 親ID　地図画面はUUIDあり。リスト画面はUUIDがnullのため、レイヤID.fidで設定し、サーバ側でUUIDに変換する
 */
SaigaiTask.Page.Parentfid.updateParentfid = function(opts) {

	// 時間指定中なら更新禁止とする
	if(!!SaigaiTask.PageURL.getTime()) {
		alert(lang.__("Cannot be used during time specification."));
		return false;
	}

	var params = {
		layer: opts.layer,
		fid: opts.fid,
		attrIds: ["st_parentfid"],
		v_st_parentfid: opts.st_parentfid
	};

	// 親ID（地物親子関係）を更新
	try {
		// マスク
		var loadMask = new Ext.LoadMask(document.body, {msg: lang.__("Now saving..<!--2-->")});
		loadMask.show();
		
		// 登録情報の登録処理を送信する
		params._csrf = SaigaiTask.ajaxcsrfToken;
		Ext.Ajax.request({
			url: SaigaiTask.contextPath+"/page/map/ecommap/contents/update",
			params: params,
			success: function(response, options) {
				var result = JSON.parse(response.responseText);
				if(result.success) {
					noty({
						text: opts.st_parentfid=="" ? lang.__("Parent removed") : lang.__("Parent-child relationship set"),
						//type: 'success',
						timeout: 1000, // 1秒で自動的に閉じる
						layout: 'top'
					});
				}
				else {
					alert("ERROR:"+result.msg);
				}

			},
			failure: function() {
				alert(lang.__("Registration not completed."));
			},
			callback: function() {
				loadMask.hide();

				// 親地物・子地物情報をクリア
				SaigaiTask.Page.Parentfid.parentinfo = null;
				SaigaiTask.Page.Parentfid.childinfo = null;
			}
		});
	} catch(e) {
		console.log(e);
	}
}

/**
 * 親ID（地物親子関係）をクリア
 */
SaigaiTask.Page.Parentfid.clearParentfid = function(layer, fid) {

	var ret = SaigaiTask.Page.Parentfid.updateParentfid({
		layer: layer,
		fid: fid,
		st_parentfid: ""
	});

    return ret;	
}
