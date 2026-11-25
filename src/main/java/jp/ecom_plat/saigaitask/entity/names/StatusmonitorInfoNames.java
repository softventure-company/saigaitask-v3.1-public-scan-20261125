package jp.ecom_plat.saigaitask.entity.names;

import jakarta.annotation.Generated;

import jp.ecom_plat.saigaitask.entity.EntityNameInterface;
import jp.ecom_plat.saigaitask.entity.db.StatusmonitorInfo;
import jp.ecom_plat.saigaitask.entity.names.LocalgovInfoNames._LocalgovInfoNames;
import jp.ecom_plat.saigaitask.entity.names.StatusmonitoritemInfoNames._StatusmonitoritemInfoNames;
import jp.ecom_plat.saigaitask.entity.names.UserInfoNames._UserInfoNames;

import org.seasar.extension.jdbc.name.PropertyName;

/**
 * {@link StatusmonitorInfo}のプロパティ名の集合です。
 * 
 */
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.NamesModelFactoryImpl"}, date = "2019/03/04 19:30:18")
public class StatusmonitorInfoNames implements EntityNameInterface {

	@Override
	public String entityName() {
		return "Status monitor info";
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
     * reloadintervalminuteのプロパティ名を返します。
     * 
     * @return reloadintervalminuteのプロパティ名
     */
    public static PropertyName<Integer> reloadintervalminute() {
        return new PropertyName<Integer>("reloadintervalminute");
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
     * localgovInfoのプロパティ名を返します。
     *
     * @return localgovInfoのプロパティ名
     */
    public static _LocalgovInfoNames localgovInfo() {
        return new _LocalgovInfoNames("localgovInfo");
    }

    /**
     * statusmonitoritemInfoListのプロパティ名を返します。
     *
     * @return statusmonitoritemInfoListのプロパティ名
     */
    public static _StatusmonitoritemInfoNames statusmonitoritemInfoList() {
        return new _StatusmonitoritemInfoNames("statusmonitoritemInfoList");
    }

    /**
     * @author S2JDBC-Gen
     */
    public static class _StatusmonitorInfoNames extends PropertyName<StatusmonitorInfo> {

        /**
         * インスタンスを構築します。
         */
        public _StatusmonitorInfoNames() {
        }

        /**
         * インスタンスを構築します。
         * 
         * @param name
         *            名前
         */
        public _StatusmonitorInfoNames(final String name) {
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
        public _StatusmonitorInfoNames(final PropertyName<?> parent, final String name) {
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
         * reloadintervalminuteのプロパティ名を返します。
         *
         * @return reloadintervalminuteのプロパティ名
         */
        public PropertyName<Integer> reloadintervalminute() {
            return new PropertyName<Integer>(this, "reloadintervalminute");
        }

        /**
         * disporderのプロパティ名を返します。
         *
         * @return disporderのプロパティ名
         */
        public PropertyName<Integer> disporder() {
            return new PropertyName<Integer>(this, "disporder");
        }
        
        /**
         * localgovInfoのプロパティ名を返します。
         *
         * @return localgovInfoのプロパティ名
         */
        public _LocalgovInfoNames localgovInfo() {
            return new _LocalgovInfoNames("localgovInfo");
        }

        /**
         * statusmonitoritemInfoListのプロパティ名を返します。
         *
         * @return statusmonitoritemInfoListのプロパティ名
         */
        public static _StatusmonitoritemInfoNames statusmonitoritemInfoList() {
            return new _StatusmonitoritemInfoNames("statusmonitoritemInfoList");
        }
    }
}