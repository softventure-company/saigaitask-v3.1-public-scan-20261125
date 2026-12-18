package jp.ecom_plat.saigaitask.entity.db;

import java.io.Serializable;
import java.util.List;

import jakarta.annotation.Generated;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/**
 * SOBO認証情報
 * 
 */
@Entity
@Table(name = "soboauth_info")
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.EntityModelFactoryImpl"}, date = "2025/07/04 15:30:04")
@lombok.Getter @lombok.Setter
public class SoboauthInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(precision = 19, nullable = false, unique = true)
    public Long id;

    /** 自治体ID*/
    @Column(precision = 19, nullable = true, unique = false)
    public Long localgovinfoid;

    /** 名称 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String name;

    /** SFTPプライベートキーファイル */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String sftpprivatekeyfile;

    /** SFTPユーザID */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String sftpuserid;

    /** HTTPSクライアント証明書 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String httpsclientcert;

    /** HTTPS証明書のパスワード */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String httpsclientcertpass;

    /** 備考 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String note;

    /** 地方自治体情報 */
    @ManyToOne
    @JoinColumn(name="localgovinfoid")
    public LocalgovInfo localgovInfo;

}