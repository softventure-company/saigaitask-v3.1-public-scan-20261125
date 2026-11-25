/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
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
 * メニュータスク情報
 *
 */
@Entity
@Table(name = "menutask_info")
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.EntityModelFactoryImpl"}, date = "2013/07/09 10:52:25")
@lombok.Getter @lombok.Setter
public class MenutaskInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(precision = 19, nullable = false, unique = true)
    public Long id;

    /** プロセスID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long menuprocessinfoid;

    /** タスク種別 */
    @Column(precision = 19, nullable = true, unique = false)
    public Long menutasktypeinfoid;

    /** 名称 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String name;

    /** 重要フラグ */
    @Column(length = 1, nullable = true, unique = false)
    public Boolean important = false;

    /** 表示・非表示 */
    @Column(length = 1, nullable = true, unique = false)
    public Boolean visible;

    /** 表示順 */
    @Column(precision = 10, nullable = true, unique = false)
    public Integer disporder;

    /** 備考 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String note;

    /** 有効・無効 */
    @Column(length = 1, nullable = true, unique = false)
    public Boolean valid;

    /** 削除フラグ */
    @Column(length = 1, nullable = false, unique = false)
    public Boolean deleted;

    /** メニュープロセス情報 */
    @ManyToOne
    @JoinColumn(name="menuprocessinfoid")
    public MenuprocessInfo menuprocessInfo;

    /** タスク種別情報 */
    @ManyToOne
    @JoinColumn(name="menutasktypeinfoid")
    public MenutasktypeInfo menutasktypeInfo;

    /** メニュー情報リスト */
    @OneToMany(mappedBy="menutaskInfo")
    public List<MenutaskmenuInfo> menutaskmenuInfos;
}
