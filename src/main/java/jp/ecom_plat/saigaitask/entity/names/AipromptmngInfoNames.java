package jp.ecom_plat.saigaitask.entity.names;

import jp.ecom_plat.saigaitask.entity.EntityNameInterface;
import jp.ecom_plat.saigaitask.entity.db.AdminbackupData;
import jp.ecom_plat.saigaitask.entity.db.AipromptmngInfo;
import org.seasar.extension.jdbc.name.PropertyName;

public class AipromptmngInfoNames implements EntityNameInterface {

	@Override
	public String entityName() {
		return "AIプロンプト管理";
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
	 * typeのプロパティ名を返します。
	 * 
	 * @return typeのプロパティ名
	 */
	public static PropertyName<Integer> type() {
		return new PropertyName<Integer>("type");
	}

	/**
	 * textのプロパティ名を返します。
	 * 
	 * @return textのプロパティ名
	 */
	public static PropertyName<String> text() {
		return new PropertyName<String>("text");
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

	public static class _AipromptmngInfoNames extends PropertyName<AdminbackupData> {

		/**
		 * インスタンスを構築します。
		 */
		public _AipromptmngInfoNames() {
		}

		/**
		 * インスタンスを構築します。
		 * 
		 * @param name 名前
		 */
		public _AipromptmngInfoNames(final String name) {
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
		public _AipromptmngInfoNames(final PropertyName<?> parent, final String name) {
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
		 * typeのプロパティ名を返します。
		 * 
		 * @return typeのプロパティ名
		 */
		public PropertyName<Integer> type() {
			return new PropertyName<Integer>(this, "type");
		}

		/**
		 * textのプロパティ名を返します。
		 * 
		 * @return textのプロパティ名
		 */
		public PropertyName<String> text() {
			return new PropertyName<String>("text");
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
		 * noteのプロパティ名を返します。
		 * 
		 * @return noteのプロパティ名
		 */
		public PropertyName<String> note() {
			return new PropertyName<String>("note");
		}

		/**
		 * validのプロパティ名を返します。
		 * 
		 * @return validのプロパティ名
		 */
		public PropertyName<Boolean> valid() {
			return new PropertyName<Boolean>("valid");
		}
	}

}
