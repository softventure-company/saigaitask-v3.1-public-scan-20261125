package jp.ecom_plat.saigaitask.entity.names;

import jakarta.annotation.Generated;

import jp.ecom_plat.saigaitask.entity.EntityNameInterface;
import jp.ecom_plat.saigaitask.entity.db.CkanpresetdataInfo;
import jp.ecom_plat.saigaitask.entity.names.CkanmetadatadefaultInfoNames._CkanmetadatadefaultInfoNames;
import jp.ecom_plat.saigaitask.entity.names.TablemasterInfoNames._TablemasterInfoNames;
import org.seasar.extension.jdbc.name.PropertyName;

/**
 * {@link CkanpresetdataInfo}のプロパティ名の集合です。
 * 
 */
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.NamesModelFactoryImpl"}, date = "2019/03/25 13:42:17")
public class CkanpresetdataInfoNames implements EntityNameInterface {

	@Override
	public String entityName() {
		return "CKAN preset data info";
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
     * ckanmetadatadefaultinfoidのプロパティ名を返します。
     * 
     * @return ckanmetadatadefaultinfoidのプロパティ名
     */
    public static PropertyName<Long> ckanmetadatadefaultinfoid() {
        return new PropertyName<Long>("ckanmetadatadefaultinfoid");
    }

    /**
     * tablemasterinfoidのプロパティ名を返します。
     * 
     * @return tablemasterinfoidのプロパティ名
     */
    public static PropertyName<Long> tablemasterinfoid() {
        return new PropertyName<Long>("tablemasterinfoid");
    }

    /**
     * titleのプロパティ名を返します。
     * 
     * @return titleのプロパティ名
     */
    public static PropertyName<String> title() {
        return new PropertyName<String>("title");
    }

    /**
     * noteのプロパティ名を返します。
     * 
     * @return noteのプロパティ名
     */
    public static PropertyName<String> note() {
        return new PropertyName<String>("note");
    }

    /**
     * tagsのプロパティ名を返します。
     * 
     * @return tagsのプロパティ名
     */
    public static PropertyName<String> tags() {
        return new PropertyName<String>("tags");
    }

    /**
     * ckanmetadatadefaultInfoのプロパティ名を返します。
     * 
     * @return ckanmetadatadefaultInfoのプロパティ名
     */
    public static _CkanmetadatadefaultInfoNames ckanmetadatadefaultInfo() {
        return new _CkanmetadatadefaultInfoNames("ckanmetadatadefaultInfo");
    }

    /**
     * tablemasterInfoのプロパティ名を返します。
     * 
     * @return tablemasterInfoのプロパティ名
     */
    public static _TablemasterInfoNames tablemasterInfo() {
        return new _TablemasterInfoNames("tablemasterInfo");
    }

    /**
     * @author S2JDBC-Gen
     */
    public static class _CkanpresetdataInfoNames extends PropertyName<CkanpresetdataInfo> {

        /**
         * インスタンスを構築します。
         */
        public _CkanpresetdataInfoNames() {
        }

        /**
         * インスタンスを構築します。
         * 
         * @param name
         *            名前
         */
        public _CkanpresetdataInfoNames(final String name) {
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
        public _CkanpresetdataInfoNames(final PropertyName<?> parent, final String name) {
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
         * ckanmetadatadefaultinfoidのプロパティ名を返します。
         *
         * @return ckanmetadatadefaultinfoidのプロパティ名
         */
        public PropertyName<Long> ckanmetadatadefaultinfoid() {
            return new PropertyName<Long>(this, "ckanmetadatadefaultinfoid");
        }

        /**
         * tablemasterinfoidのプロパティ名を返します。
         *
         * @return tablemasterinfoidのプロパティ名
         */
        public PropertyName<Long> tablemasterinfoid() {
            return new PropertyName<Long>(this, "tablemasterinfoid");
        }

        /**
         * titleのプロパティ名を返します。
         *
         * @return titleのプロパティ名
         */
        public PropertyName<String> title() {
            return new PropertyName<String>(this, "title");
        }

        /**
         * noteのプロパティ名を返します。
         *
         * @return noteのプロパティ名
         */
        public PropertyName<String> note() {
            return new PropertyName<String>(this, "note");
        }

        /**
         * tagsのプロパティ名を返します。
         *
         * @return tagsのプロパティ名
         */
        public PropertyName<String> tags() {
            return new PropertyName<String>(this, "tags");
        }

        /**
         * ckanmetadatadefaultInfoのプロパティ名を返します。
         * 
         * @return ckanmetadatadefaultInfoのプロパティ名
         */
        public _CkanmetadatadefaultInfoNames ckanmetadatadefaultInfo() {
            return new _CkanmetadatadefaultInfoNames(this, "ckanmetadatadefaultInfo");
        }

        /**
         * tablemasterInfoのプロパティ名を返します。
         * 
         * @return tablemasterInfoのプロパティ名
         */
        public _TablemasterInfoNames tablemasterInfo() {
            return new _TablemasterInfoNames(this, "tablemasterInfo");
        }
    }
}