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
 * テンプレートメニュー管理
 * 
 */
@Entity
@Table(name = "templatemenumanage_data")
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.EntityModelFactoryImpl"}, date = "2018/10/12 15:29:48")
public class TemplatemenumanageData implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(precision = 19, nullable = false, unique = true)
    public Long id;

    /** 自治体ID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long localgovinfoid;

    /** 記録ID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long trackdataid;

    /** タスク種別ID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long menutasktypeinfoid;

    /** 自治体情報 */
    @ManyToOne
    @JoinColumn(name="localgovinfoid", referencedColumnName="id")
    public LocalgovInfo localgovInfo;

    /** 記録データ */
    @ManyToOne
    @JoinColumn(name="trackdataid", referencedColumnName="id")
    public TrackData trackData;

    /** タスク種別 */
    @ManyToOne
    @JoinColumn(name="menutasktypeinfoid", referencedColumnName="id")
    public MenutasktypeInfo menutasktypeInfo;

}