/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
package jp.ecom_plat.saigaitask.entity.names;

import jakarta.annotation.Generated;

import jp.ecom_plat.saigaitask.entity.EntityNameInterface;
import jp.ecom_plat.saigaitask.entity.db.CkanautoimportInfo;
import jp.ecom_plat.saigaitask.entity.names.LocalgovInfoNames._LocalgovInfoNames;

import org.seasar.extension.jdbc.name.PropertyName;

/**
 * {@link CkanautoimportInfo}のプロパティ名の集合です。
 */
@Generated(value = {"manual"}, date = "2026/08/24")
public class CkanautoimportInfoNames implements EntityNameInterface {

    @Override
    /**
     * エンティティ名を返します。
     *
     * @return エンティティ名
     */
    public String entityName() {
        return "CKAN auto import info";
    }

    /**
     * idのプロパティ名を返します。
     *
     * @return idのプロパティ名
     */
    public static PropertyName<Long> id() {
        return new PropertyName<Long>("id");
    }

    /**
     * localgovinfoidのプロパティ名を返します。
     *
     * @return localgovinfoidのプロパティ名
     */
    public static PropertyName<Long> localgovinfoid() {
        return new PropertyName<Long>("localgovinfoid");
    }

    /**
     * queryのプロパティ名を返します。
     *
     * @return queryのプロパティ名
     */
    public static PropertyName<String> query() {
        return new PropertyName<String>("query");
    }

    /**
     * menuinfoidのプロパティ名を返します。
     *
     * @return menuinfoidのプロパティ名
     */
    public static PropertyName<Long> menuinfoid() {
        return new PropertyName<Long>("menuinfoid");
    }

    /**
     * alertlayerのプロパティ名を返します。
     *
     * @return alertlayerのプロパティ名
     */
    public static PropertyName<Boolean> alertlayer() {
        return new PropertyName<Boolean>("alertlayer");
    }

    /**
     * validのプロパティ名を返します。
     *
     * @return validのプロパティ名
     */
    public static PropertyName<Boolean> valid() {
        return new PropertyName<Boolean>("valid");
    }

    /**
     * lastpollingのプロパティ名を返します。
     *
     * @return lastpollingのプロパティ名
     */
    public static PropertyName<String> lastpolling() {
        return new PropertyName<String>("lastpolling");
    }

    /**
     * localgovInfoのプロパティ名を返します。
     *
     * @return localgovInfoのプロパティ名
     */
    public static _LocalgovInfoNames localgovInfo() {
        return new _LocalgovInfoNames("localgovInfo");
    }

    /**
     * @author S2JDBC-Gen
     */
    public static class _CkanautoimportInfoNames extends PropertyName<CkanautoimportInfo> {

        /**
         * インスタンスを構築します。
         */
        public _CkanautoimportInfoNames() {
        }

        /**
         * インスタンスを構築します。
         *
         * @param name
         *            名前
         */
        public _CkanautoimportInfoNames(final String name) {
            super(name);
        }

        /**
         * インスタンスを構築します。
         *
         * @param parent
         *            親
         * @param name
         *            名前
         */
        public _CkanautoimportInfoNames(final PropertyName<?> parent, final String name) {
            super(parent, name);
        }

        /**
         * idのプロパティ名を返します。
         *
         * @return idのプロパティ名
         */
        public PropertyName<Long> id() {
            return new PropertyName<Long>(this, "id");
        }

        /**
         * localgovinfoidのプロパティ名を返します。
         *
         * @return localgovinfoidのプロパティ名
         */
        public PropertyName<Long> localgovinfoid() {
            return new PropertyName<Long>(this, "localgovinfoid");
        }

        /**
         * queryのプロパティ名を返します。
         *
         * @return queryのプロパティ名
         */
        public PropertyName<String> query() {
            return new PropertyName<String>(this, "query");
        }

        /**
         * menuinfoidのプロパティ名を返します。
         *
         * @return menuinfoidのプロパティ名
         */
        public PropertyName<Long> menuinfoid() {
            return new PropertyName<Long>(this, "menuinfoid");
        }

        /**
         * alertlayerのプロパティ名を返します。
         *
         * @return alertlayerのプロパティ名
         */
        public PropertyName<Boolean> alertlayer() {
            return new PropertyName<Boolean>(this, "alertlayer");
        }

        /**
         * validのプロパティ名を返します。
         *
         * @return validのプロパティ名
         */
        public PropertyName<Boolean> valid() {
            return new PropertyName<Boolean>(this, "valid");
        }

        /**
         * lastpollingのプロパティ名を返します。
         *
         * @return lastpollingのプロパティ名
         */
        public PropertyName<String> lastpolling() {
            return new PropertyName<String>(this, "lastpolling");
        }

        /**
         * localgovInfoのプロパティ名を返します。
         *
         * @return localgovInfoのプロパティ名
         */
        public _LocalgovInfoNames localgovInfo() {
            return new _LocalgovInfoNames(this, "localgovInfo");
        }
    }
}
