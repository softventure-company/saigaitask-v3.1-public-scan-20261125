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
 * SOBO出力設定
 * 
 */
@Entity
@Table(name = "soboexport_info")
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.EntityModelFactoryImpl"}, date = "2025/06/27 7:13:37")
@lombok.Getter @lombok.Setter
public class SoboexportInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(precision = 19, nullable = false, unique = true)
    public Long id;

    /** 自治体ID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long localgovinfoid;

    /** 都道府県コード */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String prefcode;

    /** 都道府県名 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String prefname;

    /** 発信システムアカウント */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String systemaccount;

    /** 情報発信者 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String senderaccount;

    /** 情報責任者 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String informationofficertag;

    /** 出典*/
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String sourcecredit;

    /** URL*/
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String url;

    /** SOBO認証情報ID*/
    @Column(precision = 19, nullable = true, unique = false)
    public Long soboauthinfoid;

    /** ローカルディレクトリ*/
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String directory;

    /** 備考*/
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String note;

    /** 有効・無効 */
    @Column(length = 1, nullable = true, unique = false)
    public Boolean valid;

    /** 地方自治体情報 */
    @ManyToOne
    @JoinColumn(name="localgovinfoid")
    public LocalgovInfo localgovInfo;

    /** SOBO認証情報 */
    @ManyToOne
    @JoinColumn(name="soboauthinfoid")
    public SoboauthInfo soboauthInfo;
}