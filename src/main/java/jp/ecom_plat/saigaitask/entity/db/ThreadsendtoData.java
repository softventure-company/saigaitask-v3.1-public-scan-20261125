/* Copyright (c) 2015 National Research Institute for Earth Science and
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
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * スレッド送信先データ
 * 
 */
@Entity
@Table(name = "threadsendto_data")
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.EntityModelFactoryImpl"}, date = "2014/08/05 18:35:47")
@lombok.Getter @lombok.Setter
public class ThreadsendtoData implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(precision = 19, nullable = false, unique = true)
    public Long id;

    /** スレッドID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long threaddataid;

    /** 班ID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long groupid;

    /** 最終更新時間（既読とした時間） */
    @Column(nullable = true, unique = false)
    public Timestamp updatetime;

    /** 課ID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long unitid;
    
    /** スレッド */
    @ManyToOne
    @JoinColumn(name="threaddataid")
    public ThreadData threadData;
    
    /** 班情報 */
    @ManyToOne
    @JoinColumn(name="groupid")
    public GroupInfo groupInfo;
}
