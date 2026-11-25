package jp.ecom_plat.saigaitask.entity.names;

import jakarta.annotation.Generated;

import jp.ecom_plat.saigaitask.entity.EntityNameInterface;
import jp.ecom_plat.saigaitask.entity.db.SoboexportInfo;
import jp.ecom_plat.saigaitask.entity.names.LocalgovInfoNames._LocalgovInfoNames;
import jp.ecom_plat.saigaitask.entity.names.SoboauthInfoNames._SoboauthInfoNames;

import org.seasar.extension.jdbc.name.PropertyName;

/**
 * {@link SoboexportInfo}のプロパティ名の集合です。
 * 
 */
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.NamesModelFactoryImpl"}, date = "2025/06/27 7:15:39")
public class SoboexportInfoNames implements EntityNameInterface {

	@Override
	public String entityName() {
		return "Sobo export info";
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
     * prefcodeのプロパティ名を返します。
     * 
     * @return prefcodeのプロパティ名
     */
    public static PropertyName<String> prefcode() {
        return new PropertyName<String>("prefcode");
    }

    /**
     * prefnameのプロパティ名を返します。
     * 
     * @return prefnameのプロパティ名
     */
    public static PropertyName<String> prefname() {
        return new PropertyName<String>("prefname");
    }

    /**
     * systemaccountのプロパティ名を返します。
     * 
     * @return systemaccountのプロパティ名
     */
    public static PropertyName<String> systemaccount() {
        return new PropertyName<String>("systemaccount");
    }

    /**
     * senderaccountのプロパティ名を返します。
     * 
     * @return senderaccountのプロパティ名
     */
    public static PropertyName<String> senderaccount() {
        return new PropertyName<String>("senderaccount");
    }

    /**
     * informationofficertagのプロパティ名を返します。
     * 
     * @return informationofficertagのプロパティ名
     */
    public static PropertyName<String> informationofficertag() {
        return new PropertyName<String>("informationofficertag");
    }

    /**
     * sourcecreditのプロパティ名を返します。
     *
     * @return sourcecreditのプロパティ名
     */
    public static PropertyName<String> sourcecredit() {
        return new PropertyName<String>("sourcecredit");
    }

    /**
     * urlのプロパティ名を返します。
     *
     * @return urlのプロパティ名
     */
    public static PropertyName<String> url() {
        return new PropertyName<String>("url");
    }

    /**
     * soboauthinfoidのプロパティ名を返します。
     *
     * @return soboauthinfoidのプロパティ名
     */
    public static PropertyName<Long> soboauthinfoid() {
        return new PropertyName<Long>("soboauthinfoid");
    }

    /**
     * directoryのプロパティ名を返します。
     *
     * @return directoryのプロパティ名
     */
    public static PropertyName<String> directory() {
        return new PropertyName<String>("directory");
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
     * validのプロパティ名を返します。
     * 
     * @return validのプロパティ名
     */
    public static PropertyName<Boolean> valid() {
        return new PropertyName<Boolean>("valid");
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
     * soboauthInfoのプロパティ名を返します。
     * 
     * @return soboauthInfoのプロパティ名
     */
    public static _SoboauthInfoNames soboauthInfo() {
        return new _SoboauthInfoNames("soboauthInfo");
    }

    /**
     * @author S2JDBC-Gen
     */
    public static class _SoboexportInfoNames extends PropertyName<SoboexportInfo> {

        /**
         * インスタンスを構築します。
         */
        public _SoboexportInfoNames() {
        }

        /**
         * インスタンスを構築します。
         * 
         * @param name
         *            名前
         */
        public _SoboexportInfoNames(final String name) {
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
        public _SoboexportInfoNames(final PropertyName<?> parent, final String name) {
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
         * prefcodeのプロパティ名を返します。
         *
         * @return prefcodeのプロパティ名
         */
        public PropertyName<String> prefcode() {
            return new PropertyName<String>(this, "prefcode");
        }

        /**
         * prefnameのプロパティ名を返します。
         *
         * @return prefnameのプロパティ名
         */
        public PropertyName<String> prefname() {
            return new PropertyName<String>(this, "prefname");
        }

        /**
         * systemaccountのプロパティ名を返します。
         *
         * @return systemaccountのプロパティ名
         */
        public PropertyName<String> systemaccount() {
            return new PropertyName<String>(this, "systemaccount");
        }

        /**
         * senderaccountのプロパティ名を返します。
         *
         * @return senderaccountのプロパティ名
         */
        public PropertyName<String> senderaccount() {
            return new PropertyName<String>(this, "senderaccount");
        }

        /**
         * informationofficertagのプロパティ名を返します。
         *
         * @return informationofficertagのプロパティ名
         */
        public PropertyName<String> informationofficertag() {
            return new PropertyName<String>(this, "informationofficertag");
        }

        /**
         * sourcecreditのプロパティ名を返します。
         *
         * @return sourcecreditのプロパティ名
         */
        public PropertyName<String> sourcecredit() {
            return new PropertyName<String>(this, "sourcecredit");
        }

        /**
         * urlのプロパティ名を返します。
         *
         * @return urlのプロパティ名
         */
        public PropertyName<String> url() {
            return new PropertyName<String>(this, "url");
        }

        /**
         * soboauthinfoidのプロパティ名を返します。
         *
         * @return soboauthinfoidのプロパティ名
         */
        public PropertyName<Long> soboauthinfoid() {
            return new PropertyName<Long>(this, "soboauthinfoid");
        }

        /**
         * directoryのプロパティ名を返します。
         *
         * @return directoryのプロパティ名
         */
        public PropertyName<String> directory() {
            return new PropertyName<String>(this, "directory");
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
         * validのプロパティ名を返します。
         *
         * @return validのプロパティ名
         */
        public PropertyName<Boolean> valid() {
            return new PropertyName<Boolean>(this, "valid");
        }

        /**
         * localgovInfoのプロパティ名を返します。
         *
         * @return localgovInfoのプロパティ名
         */
        public _LocalgovInfoNames localgovInfo() {
            return new _LocalgovInfoNames(this, "localgovInfo");
        }

        /**
         * soboauthInfoのプロパティ名を返します。
         *
         * @return localgovInfoのプロパティ名
         */
        public _SoboauthInfoNames soboauthInfo() {
            return new _SoboauthInfoNames(this, "soboauthInfo");
        }
    }
}