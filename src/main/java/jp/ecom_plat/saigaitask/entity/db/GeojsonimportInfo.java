package jp.ecom_plat.saigaitask.entity.db;

import java.io.Serializable;
import jakarta.annotation.Generated;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * GeoJSON取込設定
 * 
 */
@Entity
@Table(name = "geojsonimport_info")
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.EntityModelFactoryImpl"}, date = "2018/10/18 16:10:18")
@lombok.Getter @lombok.Setter
public class GeojsonimportInfo implements Serializable {

    /** ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(precision = 19, nullable = false, unique = true)
    public Long id;

    /** 自治体ID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long localgovinfoid;

    /** tablemasterinfoidプロパティ */
    @Column(precision = 19, nullable = true, unique = false)
    public Long tablemasterinfoid;

    /** URL */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String url;

    /** 認証キー */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String authkey;

    /** 間隔 */
    @Column(precision = 10, nullable = true, unique = false)
    public Integer interval;

    /** 有効/無効 */
    @Column(length = 1, nullable = true, unique = false)
    public Boolean valid;

    /** 備考 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String note;

    /** 前回の更新 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String lastmodified;

    /** フラグ */
    @Column(precision = 10, nullable = true, unique = false)
    public Integer flag;

    /** LINESTRING用テーブルID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long linestringtableid;

    /** POLYGON用テーブルID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long polygontableid;

    /** MULTIPOINT用テーブルID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long multipointtableid;

    /** MULTILINESTRING用テーブルID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long multilinestringtableid;

    /** MULTIPOLYGON用テーブルID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long multipolygontableid;

    /** GeoJSON リソースID */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String resourceid;

    /** CKAN ポーリング間隔 */
    @Column(precision = 10, nullable = true, unique = false)
    public Integer pollinginterval;

    /** 記録ID */
	@Column(precision = 19, nullable = true, unique = false)
    public Long trackdataid;

    /** 1:GEOJSON 2:ISUT_ZIP */
	@Column(precision = 10, nullable = false, unique = false)
    public Integer format = 1;

    /** FTPユーザ */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String ftpuser;

    /** FTPパスワード */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String ftppassword;

    /** リソース名 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String resourcename;

    /** POINT用レイヤID */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String pointlayerid;

    /** LINESTRING用レイヤID */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String linestringlayerid;

    /** PLYGON用レイヤID */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String polygonlayerid;

    /** MULTIPOINT用レイヤID */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String multipointlayerid;

    /** MULTILINESTRING用レイヤID */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String multilinestringlayerid;

    /** MULTIPLYGON用レイヤID */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String multipolygonlayerid;

    /** グループレイヤID */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String grouplayerid;
    
    /** 凡例フォルダ名 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String foldername;

    /** 情報日時 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String informationdate;

    /** TTID */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String ttid;

    /** マップID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long mapid;

    /** GeojsonimportInfo ID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long geojsonimportinfoid;

    /** メニューID*/
    @Column(precision = 19, nullable = true, unique = false)
    public Long menuinfoid;

    /** SIP4D-ZIP取込モード*/
    @Column(precision = 10, nullable = false, unique = false)
    public Integer importmode = 0;

    /** 地方自治体情報 */
    @ManyToOne
    @JoinColumn(name="localgovinfoid")
    public LocalgovInfo localgovInfo;

    /** テーブルマスター情報 */
    @ManyToOne
    @JoinColumn(name="tablemasterinfoid")
    public TablemasterInfo tablemasterInfo;

    /** 線テーブル情報 */
    @ManyToOne
    @JoinColumn(name="linestringtableid")
    public TablemasterInfo linestringtableInfo;

    /** 面テーブル情報 */
    @ManyToOne
    @JoinColumn(name="polygontableid")
    public TablemasterInfo polygontableInfo;

    /** 点（複数）テーブル情報 */
    @ManyToOne
    @JoinColumn(name="multipointtableid")
    public TablemasterInfo multipointtableInfo;

    /** 線（複数）テーブル情報 */
    @ManyToOne
    @JoinColumn(name="multilinestringtableid")
    public TablemasterInfo multilinestringtableInfo;

    /** 面（複数）テーブル情報 */
    @ManyToOne
    @JoinColumn(name="multipolygontableid")
    public TablemasterInfo multipolygontableInfo;

    /** 記録データ */
	@ManyToOne
	@JoinColumn(name="trackdataid")
	public TrackData trackData;

    public String getLayerId(String geomType) {
		return switch (geomType) {
		case "POINT" -> pointlayerid;
		case "LINESTRING" -> linestringlayerid;
		case "POLYGON" -> polygonlayerid;
		case "MULTIPOINT" -> multipointlayerid;
		case "MULTILINESTRING" -> multilinestringlayerid;
		case "MULTIPOLYGON" -> multipolygonlayerid;
		default -> "";
		};
    }
    
    public void setLayerId(String geomType, String layerId) {
		switch (geomType) {
		case "POINT":
			pointlayerid = layerId;
			break;
		case "LINESTRING":
			linestringlayerid = layerId;
			break;
		case "POLYGON":
			polygonlayerid = layerId;
			break;
		case "MULTIPOINT":
			multipointlayerid = layerId;
			break;
		case "MULTILINESTRING":
			multilinestringlayerid = layerId;
			break;
		case "MULTIPOLYGON":
			multipolygonlayerid = layerId;
			break;
		}
    }
}
