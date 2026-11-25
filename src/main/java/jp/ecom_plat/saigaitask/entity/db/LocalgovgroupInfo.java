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
 * 自治体グループ情報
 * 
 */
@Entity
@Table(name = "localgovgroup_info")
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.EntityModelFactoryImpl"}, date = "2018/10/09 12:13:37")
@lombok.Getter @lombok.Setter
public class LocalgovgroupInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(precision = 19, nullable = false, unique = true)
    public Long id;

    /** 自治体グループ名 */
    @Lob
    @Column(length = 2147483647, nullable = true, unique = false)
    public String name;

    /** 親自治体ID */
    @Column(precision = 19, nullable = true, unique = false)
    public Long localgovinfoid;

    /** 表示順 */
    @Column(precision = 10, nullable = true, unique = false)
    public Integer disporder;

    /** 有効・無効 */
    @Column(length = 1, nullable = true, unique = false)
    public Boolean valid;

    /** 削除フラグ */
    @Column(length = 1, nullable = false, unique = false)
    public Boolean deleted;

    /** localgovinfo関連プロパティ */
    @ManyToOne
    @JoinColumn(name = "localgovinfoid", referencedColumnName = "id")
    public LocalgovInfo localgovInfo;

    /** localgovgroupmemberInfoList関連プロパティ */
    @OneToMany(mappedBy = "localgovgroupinfo")
    public List<LocalgovgroupmemberInfo> localgovgroupmemberInfoList;
}