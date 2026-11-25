package jp.ecom_plat.saigaitask.entity.names;

import jakarta.annotation.Generated;

import jp.ecom_plat.saigaitask.entity.EntityNameInterface;
import jp.ecom_plat.saigaitask.entity.db.TemplatemenumanageData;
import jp.ecom_plat.saigaitask.entity.names.TrackDataNames._TrackDataNames;
import jp.ecom_plat.saigaitask.entity.names.LocalgovInfoNames._LocalgovInfoNames;
import jp.ecom_plat.saigaitask.entity.names.MenutasktypeInfoNames._MenutasktypeInfoNames;

import org.seasar.extension.jdbc.name.PropertyName;

/**
 * {@link TemplatemenumanageData}のプロパティ名の集合です。
 * 
 */
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.NamesModelFactoryImpl"}, date = "2018/10/12 15:38:24")
public class TemplatemenumanageDataNames implements EntityNameInterface{

	@Override
	public String entityName() {
		return "Template menu manage";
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
     * trackdataidのプロパティ名を返します。
     * 
     * @return trackdataidのプロパティ名
     */
    public static PropertyName<Long> trackdataid() {
        return new PropertyName<Long>("trackdataid");
    }

    /**
     * menutasktypeinfoidのプロパティ名を返します。
     * 
     * @return menutasktypeinfoidのプロパティ名
     */
    public static PropertyName<Long> menutasktypeinfoid() {
        return new PropertyName<Long>("menutasktypeinfoid");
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
     * trackDataのプロパティ名を返します。
     * 
     * @return trackDataのプロパティ名
     */
    public static _TrackDataNames trackData() {
        return new _TrackDataNames("trackData");
    }

    /**
     * menutasktypeInfoのプロパティ名を返します。
     * 
     * @return menutasktypeInfoのプロパティ名
     */
    public static _MenutasktypeInfoNames menutasktypeInfo() {
        return new _MenutasktypeInfoNames("menutasktypeInfo");
    }

    /**
     * @author S2JDBC-Gen
     */
    public static class _TemplatemenumanageDataNames extends PropertyName<TemplatemenumanageData> {

        /**
         * インスタンスを構築します。
         */
        public _TemplatemenumanageDataNames() {
        }

        /**
         * インスタンスを構築します。
         * 
         * @param name
         *            名前
         */
        public _TemplatemenumanageDataNames(final String name) {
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
        public _TemplatemenumanageDataNames(final PropertyName<?> parent, final String name) {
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
         * trackdataidのプロパティ名を返します。
         *
         * @return trackdataidのプロパティ名
         */
        public PropertyName<Long> trackdataid() {
            return new PropertyName<Long>(this, "trackdataid");
        }

        /**
         * menutasktypeinfoidのプロパティ名を返します。
         *
         * @return menutasktypeinfoidのプロパティ名
         */
        public PropertyName<Long> menutasktypeinfoid() {
            return new PropertyName<Long>(this, "menutasktypeinfoid");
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
         * trackDataのプロパティ名を返します。
         * 
         * @return trackDataのプロパティ名
         */
        public _TrackDataNames trackData() {
            return new _TrackDataNames("trackData");
        }

        /**
         * menutasktypeInfoのプロパティ名を返します。
         * 
         * @return menutasktypeInfoのプロパティ名
         */
        public _MenutasktypeInfoNames menutasktypeInfo() {
            return new _MenutasktypeInfoNames("menutasktypeInfo");
        }
        
    }
}