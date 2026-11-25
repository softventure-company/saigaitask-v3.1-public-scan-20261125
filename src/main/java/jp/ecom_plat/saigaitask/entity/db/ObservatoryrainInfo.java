/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
package jp.ecom_plat.saigaitask.entity.db;

import java.io.Serializable;
import java.text.DecimalFormat;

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
 * 雨量観測地点情報
 *
 */
@Entity
@Table(name = "observatoryrain_info")
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.EntityModelFactoryImpl"}, date = "2014/02/24 19:22:25")
@lombok.Getter @lombok.Setter
public class ObservatoryrainInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(precision = 19, nullable = false, unique = true)
    public Long id;

    /** 自治体ID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long localgovinfoid;

    /** エリア番号 */
    @Column(precision = 10, nullable = true, unique = false)
    public Integer areacode;

    /** 管理事務所番号 */
    @Column(precision = 10, nullable = true, unique = false)
    public Integer officecode;

    /** 管理事務所名 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String officename;

    /** 所管機関コード */
    @Column(precision = 10, nullable = true, unique = false)
    public Integer jurisfacilitycode;

    /** 所管機関名 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String jurisfacilityname;

    /** 水系名 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String basin;

    /** 河川名 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String river;

    /** 観測所番号 */
    @Column(precision = 10, nullable = true, unique = false)
    public Integer obsrvtncode;

    /** 観測所名 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String name;

    /** ふりがな */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String readname;

    /** 緯度 */
    @Column(precision = 17, scale = 17, nullable = true, unique = false)
    public Double latitude;

    /** 経度 */
    @Column(precision = 17, scale = 17, nullable = true, unique = false)
    public Double longitude;

    /** 標高 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String altitude;

    /** 都道府県 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String prefname;

    /** 所在地 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String address;

    /** テーブルID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long tablemasterinfoid;

    /** フィーチャＩＤ */
    @Column(precision = 19, nullable = true, unique = false)
    public Long featureid;

    /** true:iframe, false:popup */
    @Column(length = 1, nullable = true, unique = false)
    public Boolean iframe;

    /** URL */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String url;

    /** 幅 */
    @Column(precision = 10, nullable = true, unique = false)
    public Integer width;

    /** 高さ */
    @Column(precision = 10, nullable = true, unique = false)
    public Integer height;

    /** 備考 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String note;

    /** 地方自治体情報 */
    @ManyToOne
    @JoinColumn(name="localgovinfoid")
    public LocalgovInfo localgovInfo;

    /** テーブルマスター情報 */
    @ManyToOne
    @JoinColumn(name="tablemasterinfoid")
    public TablemasterInfo tablemasterInfo;

    /**
     * @return 観測所フルコードを返す。
     */
    public Long getPointFullCode() {
    	try {
        	DecimalFormat df = new DecimalFormat("00000");
        	String code = ""+officecode+"001"+df.format(obsrvtncode);
        	return Long.parseLong(code);
		} catch (Exception e) {}
    	return null;
    }
}
