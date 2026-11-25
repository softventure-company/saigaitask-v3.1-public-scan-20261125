package jp.ecom_plat.saigaitask.entity.names;

import jakarta.annotation.Generated;

import jp.ecom_plat.saigaitask.entity.EntityNameInterface;
import jp.ecom_plat.saigaitask.entity.db.StatusmonitoritemInfo;
import jp.ecom_plat.saigaitask.entity.names.LocalgovInfoNames._LocalgovInfoNames;
import jp.ecom_plat.saigaitask.entity.names.StatusmonitorInfoNames._StatusmonitorInfoNames;
import jp.ecom_plat.saigaitask.entity.names.TablemasterInfoNames._TablemasterInfoNames;

import org.seasar.extension.jdbc.name.PropertyName;

/**
 * {@link StatusmonitoritemInfo}のプロパティ名の集合です。
 * 
 */
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.NamesModelFactoryImpl"}, date = "2019/02/01 9:02:53")
public class StatusmonitoritemInfoNames implements EntityNameInterface {

	@Override
	public String entityName() {
		return "Status monitor item info";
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
     * statusmonitorinfoidのプロパティ名を返します。
     * 
     * @return statusmonitorinfoidのプロパティ名
     */
    public static PropertyName<Long> statusmonitorinfoid() {
        return new PropertyName<Long>("statusmonitorinfoid");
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
     * calculationのプロパティ名を返します。
     * 
     * @return calculationのプロパティ名
     */
    public static PropertyName<String> calculation() {
        return new PropertyName<String>("calculation");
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
     * noteのプロパティ名を返します。
     * 
     * @return noteのプロパティ名
     */
    public static PropertyName<String> note() {
        return new PropertyName<String>("note");
    }
    
    /**
     * disporderのプロパティ名を返します。
     *
     * @return disporderのプロパティ名
     */
    public static PropertyName<Integer> disporder() {
        return new PropertyName<Integer>("disporder");
    }

    /**
     * statusmonitorInfoのプロパティ名を返します。
     *
     * @return statusmonitorInfoのプロパティ名
     */
    public static _StatusmonitorInfoNames statusmonitorInfo() {
        return new _StatusmonitorInfoNames("statusmonitorInfo");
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
    public static class _StatusmonitoritemInfoNames extends PropertyName<StatusmonitoritemInfo> {

        /**
         * インスタンスを構築します。
         */
        public _StatusmonitoritemInfoNames() {
        }

        /**
         * インスタンスを構築します。
         * 
         * @param name
         *            名前
         */
        public _StatusmonitoritemInfoNames(final String name) {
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
        public _StatusmonitoritemInfoNames(final PropertyName<?> parent, final String name) {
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
         * statusmonitorinfoidのプロパティ名を返します。
         *
         * @return statusmonitorinfoidのプロパティ名
         */
        public PropertyName<Long> statusmonitorinfoid() {
            return new PropertyName<Long>(this, "statusmonitorinfoid");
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
         * calculationのプロパティ名を返します。
         *
         * @return calculationのプロパティ名
         */
        public PropertyName<String> calculation() {
            return new PropertyName<String>(this, "calculation");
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
         * noteのプロパティ名を返します。
         *
         * @return noteのプロパティ名
         */
        public PropertyName<String> note() {
            return new PropertyName<String>(this, "note");
        }
        
        /**
         * disporderのプロパティ名を返します。
         *
         * @return disporderのプロパティ名
         */
        public PropertyName<Integer> disporder() {
            return new PropertyName<Integer>("disporder");
        }

        /**
         * statusmonitorInfoのプロパティ名を返します。
         *
         * @return statusmonitorInfoのプロパティ名
         */
        public _StatusmonitorInfoNames statusmonitorInfo() {
            return new _StatusmonitorInfoNames("statusmonitorInfo");
        }
        
        /**
         * tablemasterInfoのプロパティ名を返します。
         *
         * @return tablemasterInfoのプロパティ名
         */
        public _TablemasterInfoNames tablemasterInfo() {
            return new _TablemasterInfoNames("tablemasterInfo");
        }

    }
}