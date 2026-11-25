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
 * 通知グループ連絡先情報
 *
 */
@Entity
@Table(name = "noticegroupaddress_info")
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.EntityModelFactoryImpl"}, date = "2013/07/10 12:25:21")
@lombok.Getter @lombok.Setter
public class NoticegroupaddressInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(precision = 19, nullable = false, unique = true)
    public Long id;

    /** メールグループ情報 */
    @Column(precision = 19, nullable = true, unique = false)
    public Long noticegroupinfoid;

    /** 連絡先ID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long noticeaddressinfoid;

    /** 通知連絡先情報 */
    @ManyToOne
    @JoinColumn(name="noticeaddressinfoid")
    public NoticeaddressInfo noticeaddressInfo;

    /** 通知グループ情報 */
    @ManyToOne
    @JoinColumn(name="noticegroupinfoid")
    public NoticegroupInfo noticegroupInfo;
}
