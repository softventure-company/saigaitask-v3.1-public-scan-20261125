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
 * データ判定結果スタイル情報
 *
 */
@Entity
@Table(name = "judgeresultstyle_info")
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.EntityModelFactoryImpl"}, date = "2014/03/08 10:30:48")
@lombok.Getter @lombok.Setter
@lombok.ToString(exclude={"judgeresultstyleDataList"})
public class JudgeresultstyleInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(precision = 19, nullable = false, unique = true)
    public Long id;

    /** データ判定管理ID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long judgemaninfoid;

    /** スタイル文字列 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String style;

    /** 備考 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String note;

    /** 有効・無効 */
    @Column(length = 1, nullable = true, unique = false)
    public Boolean valid;

    @OneToMany(mappedBy = "judgeresultstyleInfo")
    public List<JudgeresultstyleData> judgeresultstyleDataList;

    /** データ判定管理情報 */
    @ManyToOne
    @JoinColumn(name="judgemaninfoid")
    public JudgemanInfo judgemanInfo;
}
