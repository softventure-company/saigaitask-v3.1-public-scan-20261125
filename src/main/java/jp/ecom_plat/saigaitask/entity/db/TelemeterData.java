/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
package jp.ecom_plat.saigaitask.entity.db;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.List;

import jakarta.annotation.Generated;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/**
 * テレメータデータ
 * 
 */
@Entity
@Table(name = "telemeter_data")
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.EntityModelFactoryImpl"}, date = "2014/02/20 19:39:28")
@lombok.Getter @lombok.Setter
@lombok.ToString(exclude={"judgeresultstyleDataList"})
public class TelemeterData implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(precision = 19, nullable = false, unique = true)
    public Long id;

    /** 観測所コード */
    @Column(precision = 19, nullable = true, unique = false)
    public Long code;

    /** データ項目コード */
    @Column(precision = 10, nullable = true, unique = false)
    public Integer itemcode;

    /** コンテンツコード */
    @Column(precision = 10, nullable = true, unique = false)
    public Integer contentscode;

    /** 観測時刻 */
    @Column(nullable = true, unique = false)
    public Timestamp observtime;

    /** 値 */
    @Column(precision = 17, scale = 17, nullable = true, unique = false)
    public Double val;
    
    @OneToMany(mappedBy = "telemeterData")
    public List<JudgeresultstyleData> judgeresultstyleDataList;
}
