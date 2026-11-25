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
 * GeoJSON出力設定
 * 
 */
@Entity
@Table(name = "geojsonexport_info")
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.EntityModelFactoryImpl"}, date = "2018/10/18 15:39:39")
@lombok.Getter @lombok.Setter
public class GeojsonexportInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(precision = 19, nullable = false, unique = true)
    public Long id;

    /** 自治体ID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long localgovinfoid;

    /** テーブルID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long tablemasterinfoid;

    /** SFTP URL */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String url;

    /** SFTP ポート番号 */
    @Column(precision = 10, nullable = true, unique = false)
    public Integer port;

    /** SFTP ユーザ名 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String userid;

    /** SFTP パスワード */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String password;

    /** 間隔 */
    @Column(precision = 10, nullable = true, unique = false)
    public Integer interval;

    /** 保存形式 */
    @Column(precision = 10, nullable = true, unique = false)
    public Integer saveformat;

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

    /** ファイル形式 */
    @Column(precision = 10, nullable = true, unique = false)
    public Integer fileformat;

    /** 地方自治体情報 */
    @ManyToOne
    @JoinColumn(name="localgovinfoid")
    public LocalgovInfo localgovInfo;

    /** テーブルマスター情報 */
    @ManyToOne
    @JoinColumn(name="tablemasterinfoid")
    public TablemasterInfo tablemasterInfo;
}