/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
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
 * Eコミグループ投稿先設定
 *
 */
@Entity
@Table(name = "ecomgwpostdefault_info")
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.EntityModelFactoryImpl"}, date = "2014/04/04 11:42:14")
@lombok.Getter @lombok.Setter
public class EcomgwpostdefaultInfo implements Serializable {

	private static final long serialVersionUID = 1L;

    /** ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(precision = 19, nullable = false, unique = true)
    public Long id;

    /** 通知デフォルトID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long noticedefaultinfoid;

    /** eコミグループウェア投稿先情報ID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long ecomgwpostinfoid;

    /** デフォルトON/OFF */
    @Column(length = 1, nullable = true, unique = false)
    public Boolean defaulton;

    /** Facebook投稿先デフォルト情報 */
    @ManyToOne
    @JoinColumn(name="ecomgwpostinfoid")
    public EcomgwpostInfo ecomgwpostInfo;

    /** 通知デフォルト情報 */
    @ManyToOne
    @JoinColumn(name="noticedefaultinfoid")
    public NoticedefaultInfo noticedefaultInfo;

    /** メニュー情報 */
    @ManyToOne
    @JoinColumn(name="noticedefaultinfoid")
    public MenuInfo menuInfo;
}
