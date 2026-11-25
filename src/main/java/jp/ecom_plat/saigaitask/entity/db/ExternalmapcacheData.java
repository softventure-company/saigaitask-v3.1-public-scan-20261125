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
 * 外部地図情報のキャッシュデータ
 * 
 */
@Entity
@Table(name = "externalmapcache_data")
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.EntityModelFactoryImpl"}, date = "2019/04/18 16:18:41")
@lombok.Getter @lombok.Setter
public class ExternalmapcacheData implements Serializable {

    private static final long serialVersionUID = 1L;

    /** idプロパティ */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(precision = 19, nullable = false, unique = true)
    public Long id;

    /** 自治体ID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long localgovinfoid;

    /** メタデータID */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String metadataid;

    /** CKANリソースID */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String ckanresourceid;

    /** 訓練用フラグ */
    @Column(length = 1, nullable = true, unique = false)
    public Boolean training;

    /** メタデータ（JSON形式） */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String metadatajson;

    /** WMS GetCapabilities URL */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String wmscapsurl;

    /** レイヤ情報（JSON形式） */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String layerinfojson;
}