package jp.ecom_plat.saigaitask.dto;

/**
 * UNDO用動作保存クラス（時系列レイヤのみ）
 */
public class UndoDto {

	/** テーブルID */
	public Long tablemasterinfoid;
	
	/** レイヤID */
	public String layerid;
	
	/** _orgid */
	public Long orgid;
	
	/** gid 削除の場合はnull */
	public Long gid;
	
	/** 動作モード */
	public Integer editmode;
	
	/** 新規作成 */
	public static final Integer CREATE = 1;
	
	/** 編集 */
	public static final Integer MODIFY = 2;
	
	/** 削除 */
	public static final Integer DELETE = 3;
}
