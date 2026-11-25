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
 * タイムラインメニューと表の対応
 *
 */
@Entity
@Table(name = "timelinetable_info")
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.EntityModelFactoryImpl"}, date = "2013/11/29 17:16:10")
@lombok.Getter @lombok.Setter
public class TimelinetableInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(precision = 19, nullable = false, unique = true)
    public Long id;

    /** タイムラインメニューID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long timelinemenuemasterid;

    /** テーブルマスターID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long tablemasterinfoid;

    /** column1プロパティ */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String column1;

    /** column2プロパティ */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String column2;

    /** column3プロパティ */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String column3;

    /** statecolumnプロパティ */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String statecolumn;

    /** テーブルマスター情報 */
    @ManyToOne
    @JoinColumn(name="tablemasterinfoid")
    public TablemasterInfo tablemasterInfo;

    /** タイムラインメニューマスタ */
    @ManyToOne
    @JoinColumn(name="timelinemenuemasterid")
    public TimelinemenueMaster timelinemenueMaster;

}