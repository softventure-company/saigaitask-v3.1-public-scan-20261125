/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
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
 * メニューテーブル情報
 *
 */
@Entity
@Table(name = "menutable_info")
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.EntityModelFactoryImpl"}, date = "2013/07/16 14:47:33")
@lombok.Getter @lombok.Setter
public class MenutableInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(precision = 19, nullable = false, unique = true)
    public Long id;

    /** メニューID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long menuinfoid;

    /** テーブルID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long tablemasterinfoid;

    /** 追加フラグ */
    @Column(length = 1, nullable = true, unique = false)
    public Boolean addable;

    /** 削除フラグ */
    @Column(length = 1, nullable = true, unique = false)
    public Boolean deletable;

    /** 合計フラグ */
    @Column(length = 1, nullable = true, unique = false)
    public Boolean totalable;

    /** 削除フラグ */
    @Column(length = 1, nullable = false, unique = false)
    public Boolean deleted;

    /** アコーディオン（第１階層）属性ID */
    @Column(length = 1, nullable = true, unique = false)
    public String accordionattrid;

    /** アコーディオン（第１階層）属性名*/
    @Column(length = 1, nullable = true, unique = false)
    public String accordionname;

    /** アコーディオン（第１階層）初期解放 */
    @Column(length = 1, nullable = true, unique = false)
    public Boolean accordionopen;

    /** アコーディオンン（第２階層）属性ID */
    @Column(length = 1, nullable = true, unique = false)
    public String accordion2attrid;

    /** アコーディオン（第２階層）属性名*/
    @Column(length = 1, nullable = true, unique = false)
    public String accordion2name;

    /** アコーディオンン（第２階層）初期解放 */
    @Column(length = 1, nullable = true, unique = false)
    public Boolean accordion2open;

    /** アコーディオン（第３階層）属性ID */
    @Column(length = 1, nullable = true, unique = false)
    public String accordion3attrid;

    /** アコーディオン（第３階層）属性名*/
    @Column(length = 1, nullable = true, unique = false)
    public String accordion3name;

    /** アコーディオン（第３階層）初期解放 */
    @Column(length = 1, nullable = true, unique = false)
    public Boolean accordion3open;

    /** 表示順 */
    @Column(precision = 10, nullable = true, unique = false)
    public Integer disporder;

    /** 遷移先文字列カラム */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String pagesearchattrid;

    /** テーブルマスター情報 */
    @ManyToOne
    @JoinColumn(name="tablemasterinfoid")
    public TablemasterInfo tablemasterInfo;

    /** メニュー情報 */
    @ManyToOne
    @JoinColumn(name="menuinfoid")
    public MenuInfo menuInfo;

    /** テーブルリスト項目情報リスト */
    @OneToMany(mappedBy = "menutableInfo")
    public List<TablelistcolumnInfo> tablelistcolumnInfoList;

    /** 地図レイヤ情報リスト */
    @OneToMany(mappedBy = "menutableInfo")
    public List<MaplayerInfo> maplayerInfoList;

    /** アコーディオンの情報を配列で取得 */
    @lombok.Getter @lombok.Setter
    public class AccordionInfo {
        public String attrid;
        public String name;
        public Boolean open;
        public AccordionInfo(String attrid, String name, Boolean open) {
        	this.attrid = attrid;
        	this.name = name;
        	this.open = open;
        }
    }   	
    public AccordionInfo[] getAccordionInfo() {
     	if (accordion2attrid != null && !accordionattrid.isEmpty())
    		if (accordionattrid != null && !accordion2attrid.isEmpty())
    			if (accordion3attrid != null && !accordion3attrid.isEmpty())
					return new AccordionInfo[] {
						new AccordionInfo(accordionattrid, accordionname, accordionopen),
						new AccordionInfo(accordion2attrid, accordion2name, accordion2open),
						new AccordionInfo(accordion3attrid, accordion3name, accordion3open)
    				};
    			else
					return new AccordionInfo [] {
						new AccordionInfo(accordionattrid, accordionname, accordionopen),
						new AccordionInfo(accordion2attrid, accordion2name, accordion2open)
    				};
			else
				return new AccordionInfo [] {
					new AccordionInfo(accordionattrid, accordionname, accordionopen)
				};
    	else
    		return new AccordionInfo[] {
    		};
    }
}
