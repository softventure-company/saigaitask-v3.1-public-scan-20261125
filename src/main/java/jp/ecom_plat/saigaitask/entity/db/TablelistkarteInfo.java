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
 * TablelistkarteInfoエンティティクラス
 *
 */
@Entity
@Table(name = "tablelistkarte_info")
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.EntityModelFactoryImpl"}, date = "2016/11/02 12:23:51")
@lombok.Getter @lombok.Setter
public class TablelistkarteInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(precision = 19, nullable = false, unique = true)
    public Long id;

    /** メニューテーブルID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long menutableinfoid;

    /** テーブル項目名 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String attrid;

    /** 名称 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String name;

    /** 編集可 */
    @Column(length = 1, nullable = true, unique = false)
    public Boolean editable;

    /** 強調表示 */
    @Column(length = 1, nullable = true, unique = false)
    public Boolean highlight;

    /** グループ折り畳み */
    @Column(length = 1, nullable = true, unique = false)
    public Boolean closed;

    /** 表示順 */
    @Column(precision = 10, nullable = true, unique = false)
    public Integer disporder;

    /** Tips */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String tips;

    /** メニューテーブル情報 */
    @ManyToOne
    @JoinColumn(name="menutableinfoid")
    public MenutableInfo menutableInfo;
}
