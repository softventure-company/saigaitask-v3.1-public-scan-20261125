//20261007 SV ADD START
package jp.ecom_plat.saigaitask.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import jakarta.annotation.Resource;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.seasar.extension.jdbc.JdbcManager;
import org.seasar.framework.beans.util.BeanMap;
import org.seasar.framework.util.StringUtil;

import jp.ecom_plat.map.db.ExMapDB;
import jp.ecom_plat.map.db.LayerInfo;
import jp.ecom_plat.saigaitask.util.TimeUtil;

/**
 * 簡易スマホサイト（sp2）用のサービスクラス.
 * 「過去の自分の投稿一覧」のために、投稿者ID属性で地物テーブルを検索する。
 */
@org.springframework.stereotype.Service
public class Sp2Service extends BaseService {

	Logger logger = LogManager.getLogger(Sp2Service.class);

	@Resource protected JdbcManager jdbcManager;
	@Resource protected TableService tableService;

	/**
	 * 投稿者IDが一致する現在有効な投稿を新しい順に取得する.
	 * 履歴レイヤの場合は現在時刻で有効な行だけを対象にする。
	 * @param layerId レイヤID（＝テーブル名）
	 * @param posterAttrId 投稿者IDを保存している属性ID
	 * @param posterId 投稿者ID（ブラウザが生成した UUID）
	 * @param attrIds 取得する属性IDのリスト
	 * @return 行のリスト（gid, _orgid, created, modified, lon, lat, 各属性）
	 */
	public List<BeanMap> findPostsByPoster(String layerId, String posterAttrId, String posterId, List<String> attrIds) {
		if (StringUtil.isEmpty(posterId) || !isSafeId(layerId) || !isSafeId(posterAttrId)) {
			return new ArrayList<BeanMap>();
		}

		StringBuilder cols = new StringBuilder();
		cols.append("gid, _orgid, created, modified, time_from, ");
		cols.append("st_x(st_centroid(the_geom)) AS lon, st_y(st_centroid(the_geom)) AS lat");
		for (String attrId : attrIds) {
			if (!isSafeId(attrId)) continue;
			// レイヤによって無い属性（例：種別は救助レイヤのみ）は空文字で返す
			if (tableService.isExistsColumn(layerId, attrId)) {
				cols.append(", \"").append(attrId).append("\"");
			}
			else {
				cols.append(", '' AS \"").append(attrId).append("\"");
			}
		}

		String timeQuery = "";
		LayerInfo layerInfo = TableService.getLayerInfo(layerId);
		if (layerInfo != null && LayerInfo.TimeSeriesType.HISTORY.equals(layerInfo.timeSeriesType)) {
			timeQuery = ExMapDB.getTimeQuery(layerInfo, new Date[]{TimeUtil.newDate()});
		}

		String sql = "SELECT " + cols + " FROM \"" + layerId + "\""
				+ " WHERE \"" + posterAttrId + "\" = ? " + timeQuery
				+ " ORDER BY created DESC";
		return jdbcManager.selectBySql(BeanMap.class, sql, posterId).getResultList();
	}

	/**
	 * 地物の投稿者IDが一致するか（＝本人の投稿か）を判定する.
	 * @param layerId レイヤID
	 * @param gid 地物ID
	 * @param posterAttrId 投稿者ID属性
	 * @param posterId 投稿者ID
	 * @return 本人の投稿なら true
	 */
	public boolean isOwner(String layerId, long fid, String posterAttrId, String posterId) {
		if (StringUtil.isEmpty(posterId) || !isSafeId(layerId) || !isSafeId(posterAttrId)) {
			return false;
		}
		// 履歴レイヤでは地物ID（fid）は _orgid を指す（更新のたびに gid が変わるため）。
		// gid と _orgid のどちらで指定されても判定できるようにし、現在有効な行を優先する。
		String where = "gid = ?";
		Object[] params = new Object[]{ fid };
		if (tableService.isExistsColumn(layerId, "_orgid")) {
			where = "(gid = ? OR _orgid = ?)";
			params = new Object[]{ fid, fid };
		}
		String sql = "SELECT \"" + posterAttrId + "\" AS poster FROM \"" + layerId + "\" WHERE " + where + " ORDER BY gid DESC";
		List<BeanMap> rows = jdbcManager.selectBySql(BeanMap.class, sql, params).getResultList();
		if (rows.isEmpty()) return false;
		Object poster = rows.get(0).get("poster");
		return poster != null && posterId.equals(poster.toString());
	}

	/**
	 * SQL に埋め込む識別子（レイヤID・属性ID）が英数字とアンダースコアだけかを確認する.
	 */
	private boolean isSafeId(String id) {
		return id != null && id.matches("[A-Za-z0-9_]+");
	}
}
//20261007 ADD END
