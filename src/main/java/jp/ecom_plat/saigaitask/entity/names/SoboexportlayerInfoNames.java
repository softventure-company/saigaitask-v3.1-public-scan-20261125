package jp.ecom_plat.saigaitask.entity.names;

import java.sql.Timestamp;

import jakarta.annotation.Generated;

import jp.ecom_plat.saigaitask.entity.EntityNameInterface;
import jp.ecom_plat.saigaitask.entity.db.SoboexportlayerInfo;
import jp.ecom_plat.saigaitask.entity.names.LocalgovInfoNames._LocalgovInfoNames;
import jp.ecom_plat.saigaitask.entity.names.Sip4dinfotypeInfoNames._Sip4dinfotypeInfoNames;

import org.seasar.extension.jdbc.name.PropertyName;

/**
 * {@link SoboexportlayerInfo}のプロパティ名の集合です。
 * 
 */
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.NamesModelFactoryImpl"}, date = "2025/06/27 7:16:48")
public class SoboexportlayerInfoNames implements EntityNameInterface {

	@Override
	public String entityName() {
		return "Sobo exportlayer info";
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
     * soboexportinfoidのプロパティ名を返します。
     * 
     * @return soboexportinfoidのプロパティ名
     */
    public static PropertyName<Long> soboexportinfoid() {
        return new PropertyName<Long>("soboexportinfoid");
    }

    /**
     * sip4dinfotypeinfoidのプロパティ名を返します。
     *
     * @return sip4dinfotypeinfoidのプロパティ名
     */
    public static PropertyName<Long> sip4dinfotypeinfoid() {
        return new PropertyName<Long>("sip4dinfotypeinfoid");
    }

    /**
     * datatypeのプロパティ名を返します。
     * 
     * @return datatypeのプロパティ名
     */
    public static PropertyName<String> datatype() {
        return new PropertyName<String>("datatype");
    }

    /**
     * eeiclassのプロパティ名を返します。
     * 
     * @return eeiclassのプロパティ名
     */
    public static PropertyName<String> eeiclass() {
        return new PropertyName<String>("eeiclass");
    }

    /**
     * eeisubdivisionのプロパティ名を返します。
     * 
     * @return eeisubdivisionのプロパティ名
     */
    public static PropertyName<String> eeisubdivision() {
        return new PropertyName<String>("eeisubdivision");
    }

    /**
     * usepossibilityのプロパティ名を返します。
     * 
     * @return usepossibilityのプロパティ名
     */
    public static PropertyName<String> usepossibility() {
        return new PropertyName<String>("usepossibility");
    }

    /**
     * secondaryusepossibilityのプロパティ名を返します。
     * 
     * @return secondaryusepossibilityのプロパティ名
     */
    public static PropertyName<String> secondaryusepossibility() {
        return new PropertyName<String>("secondaryusepossibility");
    }

    /**
     * tertiaryusepossibilityのプロパティ名を返します。
     * 
     * @return tertiaryusepossibilityのプロパティ名
     */
    public static PropertyName<Boolean> tertiaryusepossibility() {
        return new PropertyName<Boolean>("tertiaryusepossibility");
    }

    /**
     * isarchiveonlyのプロパティ名を返します。
     * 
     * @return isarchiveonlyのプロパティ名
     */
    public static PropertyName<Boolean> isarchiveonly() {
        return new PropertyName<Boolean>("isarchiveonly");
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
     * lastupdatedのプロパティ名を返します。
     *
     * @return lastupdatedのプロパティ名
     */
    public static PropertyName<Timestamp> lastupdated() {
        return new PropertyName<Timestamp>("lastupdated");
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
     * sip4dinfotypeInfoのプロパティ名を返します。
     * 
     * @return sip4dinfotypeInfoのプロパティ名
     */
    public static _Sip4dinfotypeInfoNames sip4dinfotypeInfo() {
        return new _Sip4dinfotypeInfoNames("sip4dinfotypeInfo");
    }

    /**
     * @author S2JDBC-Gen
     */
    public static class _SoboexportlayerInfoNames extends PropertyName<SoboexportlayerInfo> {

        /**
         * インスタンスを構築します。
         */
        public _SoboexportlayerInfoNames() {
        }

        /**
         * インスタンスを構築します。
         * 
         * @param name
         *            名前
         */
        public _SoboexportlayerInfoNames(final String name) {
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
        public _SoboexportlayerInfoNames(final PropertyName<?> parent, final String name) {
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
         * soboexportinfoidのプロパティ名を返します。
         *
         * @return soboexportinfoidのプロパティ名
         */
        public PropertyName<Long> soboexportinfoid() {
            return new PropertyName<Long>(this, "soboexportinfoid");
        }

        /**
         * sip4dinfotypeinfoidのプロパティ名を返します。
         *
         * @return sip4dinfotypeinfoidのプロパティ名
         */
        public PropertyName<Long> sip4dinfotypeinfoid() {
            return new PropertyName<Long>(this, "sip4dinfotypeinfoid");
        }

        /**
         * datatypeのプロパティ名を返します。
         *
         * @return datatypeのプロパティ名
         */
        public PropertyName<String> datatype() {
            return new PropertyName<String>(this, "datatype");
        }

        /**
         * eeiclassのプロパティ名を返します。
         *
         * @return eeiclassのプロパティ名
         */
        public PropertyName<String> eeiclass() {
            return new PropertyName<String>(this, "eeiclass");
        }

        /**
         * eeisubdivisionのプロパティ名を返します。
         *
         * @return eeisubdivisionのプロパティ名
         */
        public PropertyName<String> eeisubdivision() {
            return new PropertyName<String>(this, "eeisubdivision");
        }

        /**
         * usepossibilityのプロパティ名を返します。
         *
         * @return usepossibilityのプロパティ名
         */
        public PropertyName<String> usepossibility() {
            return new PropertyName<String>(this, "usepossibility");
        }

        /**
         * secondaryusepossibilityのプロパティ名を返します。
         *
         * @return secondaryusepossibilityのプロパティ名
         */
        public PropertyName<String> secondaryusepossibility() {
            return new PropertyName<String>(this, "secondaryusepossibility");
        }

        /**
         * tertiaryusepossibilityのプロパティ名を返します。
         *
         * @return tertiaryusepossibilityのプロパティ名
         */
        public PropertyName<Boolean> tertiaryusepossibility() {
            return new PropertyName<Boolean>(this, "tertiaryusepossibility");
        }

        /**
         * isarchiveonlyのプロパティ名を返します。
         *
         * @return isarchiveonlyのプロパティ名
         */
        public PropertyName<Boolean> isarchiveonly() {
            return new PropertyName<Boolean>(this, "isarchiveonly");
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
         * lastupdatedのプロパティ名を返します。
         *
         * @return lastupdatedのプロパティ名
         */
        public PropertyName<Timestamp> lastupdated() {
            return new PropertyName<Timestamp>(this, "lastupdated");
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
         * sip4dinfotypeInfoのプロパティ名を返します。
         * 
         * @return sip4dinfotypeInfoのプロパティ名
         */
        public _Sip4dinfotypeInfoNames sip4dinfotypeInfo() {
            return new _Sip4dinfotypeInfoNames(this, "sip4dinfotypeInfo");
        }
    }
}