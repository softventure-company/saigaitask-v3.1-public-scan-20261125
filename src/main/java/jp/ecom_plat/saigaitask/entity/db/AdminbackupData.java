/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
package jp.ecom_plat.saigaitask.entity.db;

import java.sql.Timestamp;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
@Table(name="adminbackup_data")
@lombok.Getter @lombok.Setter
public class AdminbackupData {

    /** ID */
    @Id
    @GeneratedValue
    public Long id;

    /** 自冶体ID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long localgovinfoid;

    /** 班ID */
    public Long groupid;

    /** 名称 */
    public String name;

    /** 管理者 */
    public Boolean admin;

    /** ファイルパス */
    public String path;

    /** 登録日時 */
    @Temporal(TemporalType.TIMESTAMP)
    public Timestamp registtime;


    @ManyToOne
    @JoinColumn(name="localgovinfoid")
    public LocalgovInfo localgovInfo;

    @ManyToOne
    @JoinColumn(name="groupid")
    public GroupInfo groupInfo;

}
