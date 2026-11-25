/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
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
 * テレメータファイル情報
 *
 */
@Entity
@Table(name = "telemeterfile_data")
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.EntityModelFactoryImpl"}, date = "2014/02/20 19:38:55")
@lombok.Getter @lombok.Setter
public class TelemeterfileData implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(precision = 19, nullable = false, unique = true)
    public Long id;

    /** 管理事務所ID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long telemeterofficeinfoid;

    /** ファイル名 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String filename;

    /** 取得時間 */
    @Column(nullable = true, unique = false)
    public Timestamp observtime;

    /** テレメータファイル情報 */
    @ManyToOne
    @JoinColumn(name="telemeterofficeinfoid")
    public TelemeterofficeInfo telemeterofficeInfo;
}
