package jp.ecom_plat.saigaitask.entity.names;

import jakarta.annotation.Generated;

import jp.ecom_plat.saigaitask.entity.EntityNameInterface;
import jp.ecom_plat.saigaitask.entity.db.XicstableData;
import org.seasar.extension.jdbc.name.PropertyName;

/**
 * {@link XicstableData}のプロパティ名の集合です。
 * 
 */
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.NamesModelFactoryImpl"}, date = "2025/07/17 14:27:44")
public class XicstableDataNames implements EntityNameInterface {

	@Override
	public String entityName() {
		return "X-ICS table data";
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
     * tablenameのプロパティ名を返します。
     * 
     * @return tablenameのプロパティ名
     */
    public static PropertyName<String> tablename() {
        return new PropertyName<String>("tablename");
    }

    /**
     * nodeidのプロパティ名を返します。
     * 
     * @return nodeidのプロパティ名
     */
    public static PropertyName<String> nodeid() {
        return new PropertyName<String>("nodeid");
    }

    /**
     * timeupdateのプロパティ名を返します。
     * 
     * @return timeupdateのプロパティ名
     */
    public static PropertyName<Long> timeupdate() {
        return new PropertyName<Long>("timeupdate");
    }

    /**
     * @author S2JDBC-Gen
     */
    public static class _XicstableDataNames extends PropertyName<XicstableData> {

        /**
         * インスタンスを構築します。
         */
        public _XicstableDataNames() {
        }

        /**
         * インスタンスを構築します。
         * 
         * @param name
         *            名前
         */
        public _XicstableDataNames(final String name) {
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
        public _XicstableDataNames(final PropertyName<?> parent, final String name) {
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
         * tablenameのプロパティ名を返します。
         *
         * @return tablenameのプロパティ名
         */
        public PropertyName<String> tablename() {
            return new PropertyName<String>(this, "tablename");
        }

        /**
         * nodeidのプロパティ名を返します。
         *
         * @return nodeidのプロパティ名
         */
        public PropertyName<String> nodeid() {
            return new PropertyName<String>(this, "nodeid");
        }

        /**
         * timeupdateのプロパティ名を返します。
         *
         * @return timeupdateのプロパティ名
         */
        public PropertyName<Long> timeupdate() {
            return new PropertyName<Long>(this, "timeupdate");
        }
    }
}
