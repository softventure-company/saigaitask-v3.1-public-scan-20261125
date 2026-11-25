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
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/**
 * JSON連携更新対象レイヤテーブル
 * 
 */
@Entity
@Table(name = "jsonimportlayer_info")
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.EntityModelFactoryImpl"}, date = "2018/09/20 15:10:14")
@lombok.Getter @lombok.Setter
public class JsonimportlayerInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(precision = 19, nullable = false, unique = true)
    public Long id;

    /** jsonimportapiinfoidプロパティ */
    @Column(precision = 19, nullable = true, unique = false)
    public Long jsonimportapiinfoid;

    /** 区分 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String category;

    /** テーブルID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long tablemasterinfoid;

    /** 整理番号属性 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String noattr;

    /** Contents属性 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String contentsattr;

    /** Category_text属性 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String categorytextattr;

    /** Subject属性 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String subjectattr;

    /** 受信日時属性 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String receptiondatetimeattr;

    /** 備考 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String note;

    /** JSON連携API設定 */
    @ManyToOne
    @JoinColumn(name="jsonimportapiinfoid")
    public JsonimportapiInfo jsonimportapiInfo;

    /** テーブルマスタ情報リスト */
    @ManyToOne
    @JoinColumn(name="tablemasterinfoid")
    public TablemasterInfo tablemasterInfo;
}