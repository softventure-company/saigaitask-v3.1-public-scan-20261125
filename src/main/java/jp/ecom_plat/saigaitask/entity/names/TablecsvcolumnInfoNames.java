/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
package jp.ecom_plat.saigaitask.entity.names;

import jakarta.annotation.Generated;

import jp.ecom_plat.saigaitask.entity.EntityNameInterface;
import jp.ecom_plat.saigaitask.entity.db.TablecsvcolumnInfo;
import jp.ecom_plat.saigaitask.entity.names.TablemasterInfoNames._TablemasterInfoNames;
import jp.ecom_plat.saigaitask.util.SaigaiTaskDBLang;

import org.seasar.extension.jdbc.name.PropertyName;

/**
 * {@link TablecsvcolumnInfo}のプロパティ名の集合です。
 *
 */
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.NamesModelFactoryImpl"}, date = "2022/01/25 12:53:28")
public class TablecsvcolumnInfoNames implements EntityNameInterface {
	@jakarta.annotation.Resource protected SaigaiTaskDBLang lang;

	@Override
	public String entityName() {
		return ("Table csv column info");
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
     * tablemasterinfoidのプロパティ名を返します。
     *
     * @return tablemasterinfoidのプロパティ名
     */
    public static PropertyName<Long> tablemasterinfoid() {
        return new PropertyName<Long>("tablemasterinfoid");
    }

    /**
     * attridのプロパティ名を返します。
     * 
     * @return attridのプロパティ名
     */
    public static PropertyName<String> attrid() {
    	return new PropertyName<String>("attrid");
    }

    /**
     * attrexplainのプロパティ名を返します。
     * 
     * @return attrexplainのプロパティ名
     */
    public static PropertyName<String> attrexplain() {
    	return new PropertyName<String>("attrexplain");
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
    public static class _TablecsvcolumnInfoNames extends PropertyName<TablecsvcolumnInfo> {

        /**
         * インスタンスを構築します。
         */
        public _TablecsvcolumnInfoNames() {
        }

        /**
         * インスタンスを構築します。
         *
         * @param name
         *            名前
         */
        public _TablecsvcolumnInfoNames(final String name) {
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
        public _TablecsvcolumnInfoNames(final PropertyName<?> parent, final String name) {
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
         * tablemasterinfoidのプロパティ名を返します。
         *
         * @return tablemasterinfoidのプロパティ名
         */
        public PropertyName<Long> tablemasterinfoid() {
            return new PropertyName<Long>(this, "tablemasterinfoid");
        }

        /**
         * attridのプロパティ名を返します。
         * 
         * @return attridのプロパティ名
         */
        public PropertyName<String> attrid() {
        	return new PropertyName<String>(this, "attrid");
        }
        
        /**
         * attrexplainのプロパティ名を返します。
         * 
         * @return attrexplainのプロパティ名
         */
        public PropertyName<String> attrexplain() {
        	return new PropertyName<String>(this, "attrexplain");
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
