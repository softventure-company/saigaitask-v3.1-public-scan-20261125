/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
package jp.ecom_plat.saigaitask.entity.db;

import java.io.Serializable;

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
 * CKAN自動インポート検索情報
 */
@Entity
@Table(name = "ckanautoimport_info")
@lombok.Getter @lombok.Setter
public class CkanautoimportInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(precision = 19, nullable = false, unique = true)
    public Long id;

    /** 自治体ID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long localgovinfoid;

    /** 通常レイヤ検索条件 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String query;

    /** 通常メニューID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long menuinfoid;

    /** アラートレイヤ */
    @Column(nullable = true, unique = false)
    public Boolean alertlayer;

    /** 有効・無効 */
    @Column(nullable = true, unique = false)
    public Boolean valid;

    /** 最終ポーリング日時 */
    @Column(nullable = true, unique = false)
    public String lastpolling;

    /** 地方自治体情報 */
    @ManyToOne
    @JoinColumn(name="localgovinfoid")
    public LocalgovInfo localgovInfo;
}
