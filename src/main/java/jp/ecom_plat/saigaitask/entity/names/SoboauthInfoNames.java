package jp.ecom_plat.saigaitask.entity.names;

import jakarta.annotation.Generated;

import jp.ecom_plat.saigaitask.entity.EntityNameInterface;
import jp.ecom_plat.saigaitask.entity.db.SoboauthInfo;
import jp.ecom_plat.saigaitask.entity.names.LocalgovInfoNames._LocalgovInfoNames;
import org.seasar.extension.jdbc.name.PropertyName;

/**
 * {@link SoboauthInfo}のプロパティ名の集合です。
 * 
 */
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.NamesModelFactoryImpl"}, date = "2025/07/05 16:09:49")
public class SoboauthInfoNames implements EntityNameInterface {

	@Override
	public String entityName() {
		return "Sobo authentication info";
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
     * nameのプロパティ名を返します。
     * 
     * @return nameのプロパティ名
     */
    public static PropertyName<String> name() {
        return new PropertyName<String>("name");
    }

    /**
     * sftpprivatekeyfileのプロパティ名を返します。
     * 
     * @return sftpprivatekeyfileのプロパティ名
     */
    public static PropertyName<String> sftpprivatekeyfile() {
        return new PropertyName<String>("sftpprivatekeyfile");
    }

    /**
     * sftpuseridのプロパティ名を返します。
     * 
     * @return sftpuseridのプロパティ名
     */
    public static PropertyName<String> sftpuserid() {
        return new PropertyName<String>("sftpuserid");
    }

    /**
     * httpsclientcertのプロパティ名を返します。
     * 
     * @return httpsclientcertのプロパティ名
     */
    public static PropertyName<String> httpsclientcert() {
        return new PropertyName<String>("httpsclientcert");
    }

    /**
     * httpsclientcertpassのプロパティ名を返します。
     * 
     * @return httpsclientcertpassのプロパティ名
     */
    public static PropertyName<String> httpsclientcertpass() {
        return new PropertyName<String>("httpsclientcertpass");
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
    public static class _SoboauthInfoNames extends PropertyName<SoboauthInfo> {

        /**
         * インスタンスを構築します。
         */
        public _SoboauthInfoNames() {
        }

        /**
         * インスタンスを構築します。
         * 
         * @param name
         *            名前
         */
        public _SoboauthInfoNames(final String name) {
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
        public _SoboauthInfoNames(final PropertyName<?> parent, final String name) {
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
         * nameのプロパティ名を返します。
         *
         * @return nameのプロパティ名
         */
        public PropertyName<String> name() {
            return new PropertyName<String>(this, "name");
        }

        /**
         * sftpprivatekeyfileのプロパティ名を返します。
         *
         * @return sftpprivatekeyfileのプロパティ名
         */
        public PropertyName<String> sftpprivatekeyfile() {
            return new PropertyName<String>(this, "sftpprivatekeyfile");
        }

        /**
         * sftpuseridのプロパティ名を返します。
         *
         * @return sftpuseridのプロパティ名
         */
        public PropertyName<String> sftpuserid() {
            return new PropertyName<String>(this, "sftpuserid");
        }

        /**
         * httpsclientcertのプロパティ名を返します。
         *
         * @return httpsclientcertのプロパティ名
         */
        public PropertyName<String> httpsclientcert() {
            return new PropertyName<String>(this, "httpsclientcert");
        }

        /**
         * httpsclientcertpassのプロパティ名を返します。
         *
         * @return httpsclientcertpassのプロパティ名
         */
        public PropertyName<String> httpsclientcertpass() {
            return new PropertyName<String>(this, "httpsclientcertpass");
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
         * localgovInfoのプロパティ名を返します。
         * 
         * @return localgovInfoのプロパティ名
         */
        public _LocalgovInfoNames localgovInfo() {
            return new _LocalgovInfoNames(this, "localgovInfo");
        }
    }
}