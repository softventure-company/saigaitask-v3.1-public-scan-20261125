package jp.ecom_plat.saigaitask.entity.names;

import jakarta.annotation.Generated;

import jp.ecom_plat.saigaitask.entity.EntityNameInterface;
import jp.ecom_plat.saigaitask.entity.db.JsonimportlayerInfo;
import jp.ecom_plat.saigaitask.entity.names.JsonimportapiInfoNames._JsonimportapiInfoNames;
import jp.ecom_plat.saigaitask.entity.names.TablemasterInfoNames._TablemasterInfoNames;
import org.seasar.extension.jdbc.name.PropertyName;

/**
 * {@link JsonimportlayerInfo}のプロパティ名の集合です。
 * 
 */
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.NamesModelFactoryImpl"}, date = "2018/09/20 16:24:02")
public class JsonimportlayerInfoNames implements EntityNameInterface {

	@Override
	public String entityName() {
		return "JSON import layer info";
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
     * jsonimportapiinfoidのプロパティ名を返します。
     * 
     * @return jsonimportapiinfoidのプロパティ名
     */
    public static PropertyName<Long> jsonimportapiinfoid() {
        return new PropertyName<Long>("jsonimportapiinfoid");
    }

    /**
     * categoryのプロパティ名を返します。
     * 
     * @return categoryのプロパティ名
     */
    public static PropertyName<String> category() {
        return new PropertyName<String>("category");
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
     * noattrのプロパティ名を返します。
     * 
     * @return noattrのプロパティ名
     */
    public static PropertyName<String> noattr() {
        return new PropertyName<String>("noattr");
    }

    /**
     * contentsattrのプロパティ名を返します。
     * 
     * @return contentsattrのプロパティ名
     */
    public static PropertyName<String> contentsattr() {
        return new PropertyName<String>("contentsattr");
    }

    /**
     * categorytextattrのプロパティ名を返します。
     * 
     * @return categorytextattrのプロパティ名
     */
    public static PropertyName<String> categorytextattr() {
        return new PropertyName<String>("categorytextattr");
    }

    /**
     * subjectattrのプロパティ名を返します。
     * 
     * @return subjectattrのプロパティ名
     */
    public static PropertyName<String> subjectattr() {
        return new PropertyName<String>("subjectattr");
    }

    /**
     * receptiondatetimeattrのプロパティ名を返します。
     * 
     * @return receptiondatetimeattrのプロパティ名
     */
    public static PropertyName<String> receptiondatetimeattr() {
        return new PropertyName<String>("receptiondatetimeattr");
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
     * jsonimportapiInfoのプロパティ名を返します。
     * 
     * @return jsonimportapiInfoのプロパティ名
     */
    public static _JsonimportapiInfoNames jsonimportapiInfo() {
        return new _JsonimportapiInfoNames("jsonimportapiInfo");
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
    public static class _JsonimportlayerInfoNames extends PropertyName<JsonimportlayerInfo> {

        /**
         * インスタンスを構築します。
         */
        public _JsonimportlayerInfoNames() {
        }

        /**
         * インスタンスを構築します。
         * 
         * @param name
         *            名前
         */
        public _JsonimportlayerInfoNames(final String name) {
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
        public _JsonimportlayerInfoNames(final PropertyName<?> parent, final String name) {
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
         * jsonimportapiinfoidのプロパティ名を返します。
         *
         * @return jsonimportapiinfoidのプロパティ名
         */
        public PropertyName<Long> jsonimportapiinfoid() {
            return new PropertyName<Long>(this, "jsonimportapiinfoid");
        }

        /**
         * categoryのプロパティ名を返します。
         *
         * @return categoryのプロパティ名
         */
        public PropertyName<String> category() {
            return new PropertyName<String>(this, "category");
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
         * noattrのプロパティ名を返します。
         *
         * @return noattrのプロパティ名
         */
        public PropertyName<String> noattr() {
            return new PropertyName<String>(this, "noattr");
        }

        /**
         * contentsattrのプロパティ名を返します。
         *
         * @return contentsattrのプロパティ名
         */
        public PropertyName<String> contentsattr() {
            return new PropertyName<String>(this, "contentsattr");
        }

        /**
         * categorytextattrのプロパティ名を返します。
         *
         * @return categorytextattrのプロパティ名
         */
        public PropertyName<String> categorytextattr() {
            return new PropertyName<String>(this, "categorytextattr");
        }

        /**
         * subjectattrのプロパティ名を返します。
         *
         * @return subjectattrのプロパティ名
         */
        public PropertyName<String> subjectattr() {
            return new PropertyName<String>(this, "subjectattr");
        }

        /**
         * receptiondatetimeattrのプロパティ名を返します。
         *
         * @return receptiondatetimeattrのプロパティ名
         */
        public PropertyName<String> receptiondatetimeattr() {
            return new PropertyName<String>(this, "receptiondatetimeattr");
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
         * jsonimportapiInfoのプロパティ名を返します。
         * 
         * @return jsonimportapiInfoのプロパティ名
         */
        public _JsonimportapiInfoNames jsonimportapiInfo() {
            return new _JsonimportapiInfoNames(this, "jsonimportapiInfo");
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