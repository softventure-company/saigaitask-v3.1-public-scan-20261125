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
import jakarta.persistence.Table;

/**
 * 状況モニター項目情報
 * 
 */
@Entity
@Table(name = "statusmonitoritem_info")
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.EntityModelFactoryImpl"}, date = "2019/01/31 17:19:43")
@lombok.Getter @lombok.Setter
public class StatusmonitoritemInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(precision = 19, nullable = false, unique = true)
    public Long id;

    /** 状況モニター項目ID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long statusmonitorinfoid;

    /** テーブルID */
    @Column(length = 2147483647, nullable = true, unique = false)
    public Long tablemasterinfoid;

    /** 演算 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String calculation;

    /** 有効／無効 */
    @Column(length = 1, nullable = false, unique = false)
    public Boolean valid;

    /** 備考 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String note;
    
    /** 表示順 */
    @Column(precision = 10, nullable = true, unique = false)
    public Integer disporder;

    /** 状況モニター情報 */
    @ManyToOne
    @JoinColumn(name="statusmonitorinfoid")
    public StatusmonitorInfo statusmonitorInfo;
    
    /** テーブルマスタ情報 */
    @ManyToOne
    @JoinColumn(name="tablemasterinfoid")
    public TablemasterInfo tablemasterInfo;
}