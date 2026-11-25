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
 * SOBO出力レイヤ設定
 * 
 */
@Entity
@Table(name = "soboexportlayer_info")
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.EntityModelFactoryImpl"}, date = "2025/06/27 7:14:33")
@lombok.Getter @lombok.Setter
public class SoboexportlayerInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(precision = 19, nullable = false, unique = true)
    public Long id;

    /** SOBO出力情報ID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long soboexportinfoid;

    /** SIP4D情報種別情報ID*/
    @Column(precision = 19, nullable = true, unique = false)
    public Long sip4dinfotypeinfoid;

    /** SOBO-WEBデータタイプ */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String datatype;

    /** 災害対応基本共有情報分類 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String eeiclass;

    /** 災害対応基本共有情報細分 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String eeisubdivision;

    /** 1次利用可能範囲 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String usepossibility;

    /** 2次利用可能範囲 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String secondaryusepossibility;

    /** 3次利用可否 */
    @Column(length = 1, nullable = true, unique = false)
    public Boolean tertiaryusepossibility;

    /** アーカイブ限定フラグ */
    @Column(length = 1, nullable = true, unique = false)
    public Boolean isarchiveonly;

    /** 備考*/
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String note;

    /** 最終更新時刻*/
    @Column(nullable = true, unique = false)
    public Timestamp lastupdated;

    /** 有効・無効 */
    @Column(length = 1, nullable = true, unique = false)
    public Boolean valid;

    /** SIP4D情報種別情報 */
    @ManyToOne
    @JoinColumn(name="sip4dinfotypeinfoid")
    public Sip4dinfotypeInfo sip4dinfotypeInfo;
}
