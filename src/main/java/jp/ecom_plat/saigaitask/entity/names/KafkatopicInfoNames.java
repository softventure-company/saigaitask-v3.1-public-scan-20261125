/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
package jp.ecom_plat.saigaitask.entity.names;

import jakarta.annotation.Generated;

import jp.ecom_plat.saigaitask.entity.EntityNameInterface;
import jp.ecom_plat.saigaitask.entity.db.KafkatopicInfo;
import org.seasar.extension.jdbc.name.PropertyName;

/**
 * {@link KafkatopicInfo}のプロパティ名の集合です。
 */
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.NamesModelFactoryImpl"}, date = "2026/06/29 12:00:00")
public class KafkatopicInfoNames implements EntityNameInterface {

    @Override
    public String entityName() {
        return "Kafka topic info";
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
     * consumertopicのプロパティ名を返します。
     *
     * @return consumertopicのプロパティ名
     */
    public static PropertyName<String> consumertopic() {
        return new PropertyName<String>("consumertopic");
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
     * @author S2JDBC-Gen
     */
    public static class _KafkatopicInfoNames extends PropertyName<KafkatopicInfo> {

        /**
         * インスタンスを構築します。
         */
        public _KafkatopicInfoNames() {
        }

        /**
         * インスタンスを構築します。
         *
         * @param name 名前
         */
        public _KafkatopicInfoNames(final String name) {
            super(name);
        }

        /**
         * インスタンスを構築します。
         *
         * @param parent 親
         * @param name 名前
         */
        public _KafkatopicInfoNames(final PropertyName<?> parent, final String name) {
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
         * consumertopicのプロパティ名を返します。
         *
         * @return consumertopicのプロパティ名
         */
        public PropertyName<String> consumertopic() {
            return new PropertyName<String>(this, "consumertopic");
        }

        /**
         * validのプロパティ名を返します。
         *
         * @return validのプロパティ名
         */
        public PropertyName<Boolean> valid() {
            return new PropertyName<Boolean>(this, "valid");
        }
    }
}
