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
 * SIP4Dアップロード情報
 * 
 */
@Entity
@Table(name = "sip4dupload_info")
@Generated(value = {"S2JDBC-Gen 2.4.48", "org.seasar.extension.jdbc.gen.internal.model.EntityModelFactoryImpl"}, date = "2020/12/17 14:13:01")
@lombok.Getter @lombok.Setter
public class Sip4duploadInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(precision = 19, nullable = false, unique = true)
    public Long id;

    /** 自治体ID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long localgovinfoid;

    /** プロトコル名称 */
    @Column(length = 2147483647, nullable = true, unique = false)
    public String name;

    /** SFTP送信先 */
    @Column(length = 2147483647, nullable = true, unique = false)
    public String sftphost;

    /** SFTPユーザ */
    @Column(length = 2147483647, nullable = true, unique = false)
    public String sftpuser;

    /** 送信先ポート番号 */
    @Column(precision = 10, nullable = true, unique = false)
    public Integer sftpport;

    /** 送信先ディレクトリ */
    @Column(length = 2147483647, nullable = true, unique = false)
    public String sftpdirectory;

    /** 定期応答ディレクトリ */
    @Column(length = 2147483647, nullable = true, unique = false)
    public String periodicdatadir;

    /** 公開鍵認証の private key */
    @Column(length = 2147483647, nullable = true, unique = false)
    public String sftpprivatekey;

    /** URL */
    @Column(length = 2147483647, nullable = true, unique = false)
    public String url;

    /** ユーザ名 */
    @Column(length = 2147483647, nullable = true, unique = false)
    public String username;

    /** パスワード */
    @Column(length = 2147483647, nullable = true, unique = false)
    public String password;

    /** ファイルディレクトリ */
    @Column(length = 2147483647, nullable = true, unique = false)
    public String filedirectory;

    /** 提供元コード */
    @Column(length = 2147483647, nullable = true, unique = false)
    public String providercode;

    /** 実行間隔 */
    @Column(precision = 10, nullable = true, unique = false)
    public Integer interval;

    /**　ZIPファイル名の日付 */
    @Column(length = 2147483647, nullable = true, unique = false)
    public String filenamedate;

    /** ZIPファイル名の通番 */
    @Column(precision = 10, nullable = true, unique = false)
    public Integer filenamecount;

    /** ラスター/ベクター */
    @Column(length = 1, nullable = true, unique = false)
    public Boolean raster;

    /** 有効/無効 */
    @Column(length = 1, nullable = true, unique = false)
    public Boolean valid;

    /** 作成者 */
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

    /** ライセンスID */
    @Column(length = 2147483647, nullable = true, unique = false)
    public String licenseid;

    /** 検索タグ */
    @Column(length = 2147483647, nullable = true, unique = false)
    public String tags;

    /** データを利用する際の注意事項 */
    @Column(length = 2147483647, nullable = true, unique = false)
    public String remark;

    /** ライセンスに関する記載 */
    @Column(length = 2147483647, nullable = true, unique = false)
    public String licensenote;

    /** データ内容の記述 */
    @Column(length = 2147483647, nullable = true, unique = false)
    public String note;

    /** 地方自治体情報 */
    @ManyToOne
    @JoinColumn(name="localgovinfoid")
    public LocalgovInfo localgovInfo;
}