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
 * SIP4D情報種別情報
 *
 */
@Entity
@Table(name = "sip4dinfotype_info")
@Generated(value = {"S2JDBC-Gen 2.4.48", "org.seasar.extension.jdbc.gen.internal.model.EntityModelFactoryImpl"}, date = "2020/12/17 14:14:09")
@lombok.Getter @lombok.Setter
public class Sip4dinfotypeInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(precision = 19, nullable = false, unique = true)
    public Long id;

    /** SIP4Dアップロード情報ID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long sip4duploadinfoid;

    /** エントリ名 */
    @Column(length = 2147483647, nullable = true, unique = false)
    public String entryname;

    /** テーブルマスタID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long tablemasterinfoid;

    /** 記録ID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long trackdataid;

    /** メタデータのタイトル */
    @Column(length = 2147483647, nullable = true, unique = false)
    public String title;

    /** 情報種別コード */
    @Column(length = 2147483647, nullable = true, unique = false)
    public String infotypecode;

    /** 防災情報のカテゴリ */
    @Column(length = 2147483647, nullable = true, unique = false)
    public String category;

    /** 地理空間データ形式 */
    @Column(length = 2147483647, nullable = true, unique = false)
    public String payloadtype;

    /** 作成者名 */
    @Column(length = 2147483647, nullable = true, unique = false)
    public String authorname;

    /** 作成者のe-mailアドレス */
    @Column(length = 2147483647, nullable = true, unique = false)
    public String authoremail;

    /** メンテナー名 */
    @Column(length = 2147483647, nullable = true, unique = false)
    public String maintainername;

    /** メンテナーのE-mailアドレス */
    @Column(length = 2147483647, nullable = true, unique = false)
    public String maintaineremail;

    /** 公開フラグ */
    @Column(length = 2147483647, nullable = true, unique = false)
    public String openflg;

    /** 同一の情報を識別するためのID */
    @Column(length = 2147483647, nullable = true, unique = false)
    public String ttid;

    /** ライセンスID */
    @Column(length = 2147483647, nullable = true, unique = false)
    public String licenseid;

    /** 検索タグ */
    @Column(length = 2147483647, nullable = true, unique = false)
    public String tags;

    /** クレジットタイトル */
    @Column(length = 2147483647, nullable = true, unique = false)
    public String credit;

    /** データ内容の記述 */
    @Column(length = 2147483647, nullable = true, unique = false)
    public String note;

    /** 検索条件 */
    @Column(length = 2147483647, nullable = true, unique = false)
    public String searchcondition;

    /** 訓練フラグ */
    @Column(length = 1, nullable = true, unique = false)
    public Boolean training;

    /** 有効/無効 */
    @Column(length = 1, nullable = true, unique = false)
    public Boolean valid;

    /** 属性定義ファイル */
    @Column(length = 2147483647, nullable = true, unique = false)
    public String columnsjson;

    /** 地物属性更新時刻付加 */
    @Column(length = 1, nullable = true, unique = false)
    public Boolean addfeaturetimestamp;

    /** 生成元（0:公開view,1:元レイヤ） */
    @Column(precision = 10, nullable = true, unique = false)
    public Integer sourcelayer;

    /** GeoTIFFレイヤ情報ID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long geotifflayerinfoid;

    /** 情報日時 */
    @Column(length = 2147483647, nullable = true, unique = false)
    public String informationdate;

    /** データを利用する際の注意事項 */
    @Column(length = 2147483647, nullable = true, unique = false)
    public String remark;

    /** ライセンスに関する記載 */
    @Column(length = 2147483647, nullable = true, unique = false)
    public String licensenote;

    /** SIP4Dアップロード設定 */
    @ManyToOne
    @JoinColumn(name="sip4duploadinfoid")
    public Sip4duploadInfo sip4duploadInfo;

    /** テーブルマスタ情報リスト */
    @ManyToOne
    @JoinColumn(name="tablemasterinfoid")
    public TablemasterInfo tablemasterInfo;

    /** Geotiffレイヤ情報リスト */
    @ManyToOne
    @JoinColumn(name="geotifflayerinfoid")
    public GeotifflayerInfo geotifflayerInfo;
}