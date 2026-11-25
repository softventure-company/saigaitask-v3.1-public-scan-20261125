package jp.ecom_plat.saigaitask.entity.names;

import jakarta.annotation.Generated;

import jp.ecom_plat.saigaitask.entity.EntityNameInterface;
import jp.ecom_plat.saigaitask.entity.db.SessionmetadataData;
import org.seasar.extension.jdbc.name.PropertyName;

/**
 * {@link SessionmetadataData}のプロパティ名の集合です。
 * 
 */
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.NamesModelFactoryImpl"}, date = "2019/02/28 16:25:53")
public class SessionmetadataDataNames implements EntityNameInterface {

	@Override
	public String entityName() {
		return "session metadata";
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
     * loginnameのプロパティ名を返します。
     * 
     * @return loginnameのプロパティ名
     */
    public static PropertyName<String> loginname() {
        return new PropertyName<String>("loginname");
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
     * metadataのプロパティ名を返します。
     * 
     * @return metadataのプロパティ名
     */
    public static PropertyName<String> metadata() {
        return new PropertyName<String>("metadata");
    }

    /**
     * trainingmetadataのプロパティ名を返します。
     * 
     * @return trainingmetadataのプロパティ名
     */
    public static PropertyName<String> trainingmetadata() {
        return new PropertyName<String>("trainingmetadata");
    }

    /**
     * @author S2JDBC-Gen
     */
    public static class _SessionmetadataDataNames extends PropertyName<SessionmetadataData> {

        /**
         * インスタンスを構築します。
         */
        public _SessionmetadataDataNames() {
        }

        /**
         * インスタンスを構築します。
         * 
         * @param name
         *            名前
         */
        public _SessionmetadataDataNames(final String name) {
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
        public _SessionmetadataDataNames(final PropertyName<?> parent, final String name) {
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
         * loginnameのプロパティ名を返します。
         *
         * @return loginnameのプロパティ名
         */
        public PropertyName<String> loginname() {
            return new PropertyName<String>(this, "loginname");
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
         * metadataのプロパティ名を返します。
         *
         * @return metadataのプロパティ名
         */
        public PropertyName<String> metadata() {
            return new PropertyName<String>(this, "metadata");
        }

        /**
         * trainingmetadataのプロパティ名を返します。
         *
         * @return trainingmetadataのプロパティ名
         */
        public PropertyName<String> trainingmetadata() {
            return new PropertyName<String>(this, "trainingmetadata");
        }
    }
}