package jp.ecom_plat.saigaitask.entity.db;

import java.io.Serializable;
import jakarta.annotation.Generated;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

/**
 * XICSテーブル情報
 * 
 */
@Entity
@Table(name = "xicstable_data")
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.EntityModelFactoryImpl"}, date = "2025/07/17 14:26:29")
public class XicstableData implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(precision = 19, nullable = false, unique = true)
    public Long id;

    /** テーブル名 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String tablename;

    /** ノードID */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String nodeid;

    /** 前回の更新時刻 */
    @Column(precision = 19, nullable = true, unique = false)
    public Long timeupdate;
}