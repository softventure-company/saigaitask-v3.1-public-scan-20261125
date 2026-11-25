package jp.ecom_plat.saigaitask.entity.names;

import jakarta.annotation.Generated;

import jp.ecom_plat.saigaitask.entity.EntityNameInterface;
import jp.ecom_plat.saigaitask.entity.db.ExternalmapcacheData;
import org.seasar.extension.jdbc.name.PropertyName;

/**
 * {@link ExternalmapcacheData}のプロパティ名の集合です。
 * 
 */
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.NamesModelFactoryImpl"}, date = "2019/04/25 11:30:15")
public class ExternalmapcacheDataNames implements EntityNameInterface {

	@Override
	public String entityName() {
		return "External map cache data";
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
     * metadataidのプロパティ名を返します。
     * 
     * @return metadataidのプロパティ名
     */
    public static PropertyName<String> metadataid() {
        return new PropertyName<String>("metadataid");
    }

    /**
     * ckanresourceidのプロパティ名を返します。
     * 
     * @return ckanresourceidのプロパティ名
     */
    public static PropertyName<String> ckanresourceid() {
        return new PropertyName<String>("ckanresourceid");
    }

    /**
     * trainingのプロパティ名を返します。
     * 
     * @return trainingのプロパティ名
     */
    public static PropertyName<Boolean> training() {
        return new PropertyName<Boolean>("training");
    }

    /**
     * metadatajsonのプロパティ名を返します。
     * 
     * @return metadatajsonのプロパティ名
     */
    public static PropertyName<String> metadatajson() {
        return new PropertyName<String>("metadatajson");
    }

    /**
     * wmscapsurlのプロパティ名を返します。
     * 
     * @return wmscapsurlのプロパティ名
     */
    public static PropertyName<String> wmscapsurl() {
        return new PropertyName<String>("wmscapsurl");
    }

    /**
     * layerinfojsonのプロパティ名を返します。
     * 
     * @return layerinfojsonのプロパティ名
     */
    public static PropertyName<String> layerinfojson() {
        return new PropertyName<String>("layerinfojson");
    }

    /**
     * @author S2JDBC-Gen
     */
    public static class _ExternalmapcacheDataNames extends PropertyName<ExternalmapcacheData> {

        /**
         * インスタンスを構築します。
         */
        public _ExternalmapcacheDataNames() {
        }

        /**
         * インスタンスを構築します。
         * 
         * @param name
         *            名前
         */
        public _ExternalmapcacheDataNames(final String name) {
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
        public _ExternalmapcacheDataNames(final PropertyName<?> parent, final String name) {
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
         * metadataidのプロパティ名を返します。
         *
         * @return metadataidのプロパティ名
         */
        public PropertyName<String> metadataid() {
            return new PropertyName<String>(this, "metadataid");
        }

        /**
         * ckanresourceidのプロパティ名を返します。
         *
         * @return ckanresourceidのプロパティ名
         */
        public PropertyName<String> ckanresourceid() {
            return new PropertyName<String>(this, "ckanresourceid");
        }

        /**
         * trainingのプロパティ名を返します。
         *
         * @return trainingのプロパティ名
         */
        public PropertyName<Boolean> training() {
            return new PropertyName<Boolean>(this, "training");
        }

        /**
         * metadatajsonのプロパティ名を返します。
         *
         * @return metadatajsonのプロパティ名
         */
        public PropertyName<String> metadatajson() {
            return new PropertyName<String>(this, "metadatajson");
        }

        /**
         * wmscapsurlのプロパティ名を返します。
         *
         * @return wmscapsurlのプロパティ名
         */
        public PropertyName<String> wmscapsurl() {
            return new PropertyName<String>(this, "wmscapsurl");
        }

        /**
         * layerinfojsonのプロパティ名を返します。
         *
         * @return layerinfojsonのプロパティ名
         */
        public PropertyName<String> layerinfojson() {
            return new PropertyName<String>(this, "layerinfojson");
        }
    }
}