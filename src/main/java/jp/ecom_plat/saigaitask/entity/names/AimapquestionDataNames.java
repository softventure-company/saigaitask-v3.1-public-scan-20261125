package jp.ecom_plat.saigaitask.entity.names;

import java.sql.Timestamp;

import jp.ecom_plat.saigaitask.entity.EntityNameInterface;
import jp.ecom_plat.saigaitask.entity.db.AimapquestionData;

import org.seasar.extension.jdbc.name.PropertyName;

/**
 * {@link AimapquestionData}のプロパティ名の集合です。
 *
 */
public class AimapquestionDataNames implements EntityNameInterface {

	@Override
	public String entityName() {
		return "AI map question data";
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
	 * questiontextのプロパティ名を返します。
	 *
	 * @return questiontextのプロパティ名
	 */
	public static PropertyName<String> questiontext() {
		return new PropertyName<String>("questiontext");
	}

	/**
	 * questiontimeのプロパティ名を返します。
	 *
	 * @return questiontimeのプロパティ名
	 */
	public static PropertyName<Timestamp> questiontime() {
		return new PropertyName<Timestamp>("questiontime");
	}

	/**
	 * statusのプロパティ名を返します。
	 *
	 * @return statusのプロパティ名
	 */
	public static PropertyName<String> status() {
		return new PropertyName<String>("status");
	}

	/**
	 * progressのプロパティ名を返します。
	 *
	 * @return progressのプロパティ名
	 */
	public static PropertyName<Double> progress() {
		return new PropertyName<Double>("progress");
	}

	public static class _AimapquestionDataNames extends PropertyName<AimapquestionData> {

		/**
		 * インスタンスを構築します。
		 */
		public _AimapquestionDataNames() {
		}

		/**
		 * インスタンスを構築します。
		 *
		 * @param name
		 *            名前
		 */
		public _AimapquestionDataNames(final String name) {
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
		public _AimapquestionDataNames(final PropertyName<?> parent, final String name) {
			super(parent, name);
		}

		public PropertyName<Long> id() {
			return new PropertyName<Long>(this, "id");
		}

		public PropertyName<Long> localgovinfoid() {
			return new PropertyName<Long>(this, "localgovinfoid");
		}

		public PropertyName<Long> trackdataid() {
			return new PropertyName<Long>(this, "trackdataid");
		}

		public PropertyName<String> questiontext() {
			return new PropertyName<String>(this, "questiontext");
		}

		public PropertyName<Timestamp> questiontime() {
			return new PropertyName<Timestamp>(this, "questiontime");
		}

		public PropertyName<String> status() {
			return new PropertyName<String>(this, "status");
		}

		public PropertyName<Double> progress() {
			return new PropertyName<Double>(this, "progress");
		}
	}
}
