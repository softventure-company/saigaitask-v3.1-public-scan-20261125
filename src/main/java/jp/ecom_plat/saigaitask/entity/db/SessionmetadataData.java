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
 * SessionmetadataDataエンティティクラス
 * 
 */
@Entity
@Table(name = "sessionmetadata_data")
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.EntityModelFactoryImpl"}, date = "2019/02/28 14:37:25")
@lombok.Getter @lombok.Setter
public class SessionmetadataData implements Serializable {

    private static final long serialVersionUID = 1L;

    /** idプロパティ */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(precision = 19, nullable = false, unique = true)
    public Long id;

    /** 自治体ID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long localgovinfoid;

    /** ログイン名 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String loginname;

    /** 記録ID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long trackdataid;

    /** メタデータ */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String metadata = "{}";

    /** 訓練メタデータ */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String trainingmetadata = "{}";
}