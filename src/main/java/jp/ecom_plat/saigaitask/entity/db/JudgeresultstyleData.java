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
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * データ判定結果スタイルデータ
 * 
 */
@Entity
@Table(name = "judgeresultstyle_data")
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.EntityModelFactoryImpl"}, date = "2014/03/08 10:31:35")
@lombok.Getter @lombok.Setter
public class JudgeresultstyleData implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(precision = 19, nullable = false, unique = true)
    public Long id;

    /** データ判定結果スタイルID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long judageresultstyleinfoid;

    /** 観測値ID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long telemeterdataid;

    @ManyToOne
    @JoinColumn(name="telemeterdataid")
    public TelemeterData telemeterData;

    @ManyToOne
    @JoinColumn(name="judageresultstyleinfoid")
    public JudgeresultstyleInfo judgeresultstyleInfo;
}
