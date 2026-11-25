package jp.ecom_plat.saigaitask.entity.db;

import java.io.Serializable;
import java.sql.Timestamp;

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
 * GeoTIFFレイヤ情報
 * 
 */
@Entity
@Table(name = "geotifflayer_info")
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.EntityModelFactoryImpl"}, date = "2021/12/03 11:57:45")
@lombok.Getter @lombok.Setter
public class GeotifflayerInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /* タイル未作成 */
    public static final int TILESTATUS_NONE = 0;
    /* タイル作成中 */
    public static final int TILESTATUS_WIP = 1;
    /* タイル作成済 */
    public static final int TILESTATUS_DONE = 2;
    /* タイル作成エラー */
    public static final int TILESTATUS_ERROR = -1;

    /* SIP4Dアップロード未 */
    public static final int SIP4DSTATUS_NONE = 0;
    /* SIP4Dアップロード中 */
    public static final int SIP4DSTATUS_WIP = 1;
    /* SIP4Dアップロード済 */
    public static final int SIP4DSTATUS_DONE = 2;
    /* SIP4Dアップロードエラー */
    public static final int SIP4DSTATUS_ERROR = -1;

    /** ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(precision = 19, nullable = false, unique = true)
    public Long id;

    /** 自治体ID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long localgovinfoid;

    /** レイヤ名 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String name;

    /** ファイル名 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String filename;

    /** ファイルパス */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String filepath;

    /** BBOX */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String bbox;

    /** 最小ズームレベル */
    @Column(precision = 10, nullable = true, unique = false)
    public Integer minzoom;

    /** 最大ズームレベル */
    @Column(precision = 10, nullable = true, unique = false)
    public Integer maxzoom;

    /** タイルステータス */
    @Column(precision = 10, nullable = true, unique = false)
    public Integer tilestatus;

    /** タイル作成日時 */
    @Column(nullable = true, unique = false)
    public Timestamp tilecreated;

    /** 記録データID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long trackdataid;

    /** 登録日時 */
    @Column(nullable = true, unique = false)
    public Timestamp registtime;

    /** SIP4Dステータス */
    @Column(precision = 10, nullable = true, unique = false)
    public Integer sip4dstatus;

    /** 表示順 */
    @Column(precision = 10, nullable = true, unique = false)
    public Integer disporder;

    /** 有効・無効 */
    @Column(length = 1, nullable = true, unique = false)
    public Boolean valid;

    /** 削除フラグ */
    @Column(length = 1, nullable = false, unique = false)
    public Boolean deleted;

    /** localgovinfo関連プロパティ */
    @ManyToOne
    @JoinColumn(name = "localgovinfoid", referencedColumnName = "id")
    public LocalgovInfo localgovInfo;

    @ManyToOne
    @JoinColumn(name="trackdataid")
    public TrackData trackData;
}