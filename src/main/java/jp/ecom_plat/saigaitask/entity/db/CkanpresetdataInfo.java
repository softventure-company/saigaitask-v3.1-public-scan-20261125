package jp.ecom_plat.saigaitask.entity.db;

import java.io.Serializable;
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
 * CKANプリセットデータ
 * 
 */
@Entity
@Table(name = "ckanpresetdata_info")
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.EntityModelFactoryImpl"}, date = "2019/03/25 10:26:29")
public class CkanpresetdataInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** idプロパティ */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(precision = 19, nullable = false, unique = true)
    public Long id;

    /** CKANメタデータデフォルト設定情報ID */
    @Column(precision = 19, nullable = false, unique = false)
    public Long ckanmetadatadefaultinfoid;

    /** テーブルID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long tablemasterinfoid;

    /** タイトル */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String title;

    /** 要約 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String note;

    /** 検索タグ */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String tags;

    /** CKANメタデータデフォルト設定情報 */
    @ManyToOne
    @JoinColumn(name="ckanmetadatadefaultinfoid")
    public CkanmetadatadefaultInfo ckanmetadatadefaultInfo;

    /** テーブルマスター情報 */
    @ManyToOne
    @JoinColumn(name="tablemasterinfoid")
    public TablemasterInfo tablemasterInfo;
}