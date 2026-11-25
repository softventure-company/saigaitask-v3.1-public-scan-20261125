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
 * 被災状況住家被害（人）データ
 * 
 */
@Entity
@Table(name = "disasterhouseregident_data")
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.EntityModelFactoryImpl"}, date = "2014/01/21 9:51:01")
@lombok.Getter @lombok.Setter
public class DisasterhouseregidentData implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(precision = 19, nullable = false, unique = true)
    public Long id;

    /** 記録ID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long trackdataid;

    /** 全壊 */
    @Column(precision = 10, nullable = true, unique = false)
    public Integer houseall;

    /** 半壊 */
    @Column(precision = 10, nullable = true, unique = false)
    public Integer househalf;

    /** 一部破損 */
    @Column(precision = 10, nullable = true, unique = false)
    public Integer housepart;

    /** 床上浸水 */
    @Column(precision = 10, nullable = true, unique = false)
    public Integer houseupper;

    /** 床下浸水 */
    @Column(precision = 10, nullable = true, unique = false)
    public Integer houselower;

    /** 備考 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String note;

    /** 登録日時 */
    @Column(nullable = true, unique = false)
    public Timestamp registtime;

    @ManyToOne
	@JoinColumn(name = "trackdataid")
	public TrackData trackData;
}
