/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
package jp.ecom_plat.saigaitask.entity.names;

import jakarta.annotation.Generated;

import jp.ecom_plat.saigaitask.entity.EntityNameInterface;
import jp.ecom_plat.saigaitask.entity.db.KafkalayerInfo;
import org.seasar.extension.jdbc.name.PropertyName;

/**
 * {@link KafkaInfo}のプロパティ名の集合です。
 */
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.NamesModelFactoryImpl"}, date = "2026/06/25 12:00:00")
public class KafkalayerInfoNames implements EntityNameInterface {

    @Override
    public String entityName() {
        return "Kafka layer info";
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
     * producertopicのプロパティ名を返します。
     *
     * @return producertopicのプロパティ名
     */
    public static PropertyName<String> producertopic() {
        return new PropertyName<String>("producertopic");
    }

    /**
     * filterexprのプロパティ名を返します。
     *
     * @return filterexprのプロパティ名
     */
    public static PropertyName<String> filterexpr() {
        return new PropertyName<String>("filterexpr");
    }

    /**
     * downloadurlのプロパティ名を返します。
     *
     * @return downloadurlのプロパティ名
     */
    public static PropertyName<String> downloadurl() {
        return new PropertyName<String>("downloadurl");
    }

    /**
     * ttidのプロパティ名を返します。
     *
     * @return ttidのプロパティ名
     */
    public static PropertyName<String> ttid() {
        return new PropertyName<String>("ttid");
    }

    /**
     * importmodeのプロパティ名を返します。
     *
     * @return importmodeのプロパティ名
     */
    public static PropertyName<Integer> importmode() {
        return new PropertyName<Integer>("importmode");
    }

    /**
     * responsemetadataのプロパティ名を返します。
     *
     * @return responsemetadataのプロパティ名
     */
    public static PropertyName<String> responsemetadata() {
        return new PropertyName<String>("responsemetadata");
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
    public static class _KafkalayerInfoNames extends PropertyName<KafkalayerInfo> {

        /**
         * インスタンスを構築します。
         */
        public _KafkalayerInfoNames() {
        }

        /**
         * インスタンスを構築します。
         *
         * @param name 名前
         */
        public _KafkalayerInfoNames(final String name) {
            super(name);
        }

        /**
         * インスタンスを構築します。
         *
         * @param parent 親
         * @param name 名前
         */
        public _KafkalayerInfoNames(final PropertyName<?> parent, final String name) {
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
         * producertopicのプロパティ名を返します。
         *
         * @return producertopicのプロパティ名
         */
        public PropertyName<String> producertopic() {
            return new PropertyName<String>(this, "producertopic");
        }

        /**
         * filterexprのプロパティ名を返します。
         *
         * @return filterexprのプロパティ名
         */
        public PropertyName<String> filterexpr() {
            return new PropertyName<String>(this, "filterexpr");
        }

        /**
         * downloadurlのプロパティ名を返します。
         *
         * @return downloadurlのプロパティ名
         */
        public PropertyName<String> downloadurl() {
            return new PropertyName<String>(this, "downloadurl");
        }

        /**
         * ttidのプロパティ名を返します。
         *
         * @return ttidのプロパティ名
         */
        public PropertyName<String> ttid() {
            return new PropertyName<String>(this, "ttid");
        }

        /**
         * importmodeのプロパティ名を返します。
         *
         * @return importmodeのプロパティ名
         */
        public PropertyName<Integer> importmode() {
            return new PropertyName<Integer>(this, "importmode");
        }

        /**
         * responsemetadataのプロパティ名を返します。
         *
         * @return responsemetadataのプロパティ名
         */
        public PropertyName<String> responsemetadata() {
            return new PropertyName<String>(this, "responsemetadata");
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
