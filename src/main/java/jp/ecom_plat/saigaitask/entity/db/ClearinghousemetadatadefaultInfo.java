/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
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
 * メタデータデフォルト設定情報
 * 
 */
@Entity
@Table(name = "clearinghousemetadatadefault_info")
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.EntityModelFactoryImpl"}, date = "2013/08/19 12:19:57")
@lombok.Getter @lombok.Setter
public class ClearinghousemetadatadefaultInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(precision = 19, nullable = false, unique = true)
    public Long id;

    /** 自治体ID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long localgovinfoid;

    /** 接頭語 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String prefix;

    /** 接尾後 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String suffix;

    /** 問合せ先 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String reference;

    /** 電話番号 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String telno;

    /** 郵便番号 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String postcode;

    /** 都道府県名 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String adminarea;

    /** 市区町村名 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String city;

    /** 都道府県コード */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String adminareacode;

    /** 市区町村コード */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String citycode;

    /** 町名、番地、ビル名等 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String deliverypoint;

    /** 電子メールアドレス */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String email;

    /** 問い合わせ先のHP等のURL */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String linkage;

    /** localgovinfo関連プロパティ */
    @ManyToOne
    @JoinColumn(name = "localgovinfoid", referencedColumnName = "id")
    public LocalgovInfo localgovInfo;
}
