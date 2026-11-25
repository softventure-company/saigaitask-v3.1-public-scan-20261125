package jp.ecom_plat.saigaitask.entity.names;

import jp.ecom_plat.saigaitask.entity.EntityNameInterface;

import java.sql.Timestamp;
import jakarta.annotation.Generated;
import jp.ecom_plat.saigaitask.entity.db.GeotifflayerInfo;
import jp.ecom_plat.saigaitask.entity.names.LocalgovInfoNames._LocalgovInfoNames;
import jp.ecom_plat.saigaitask.entity.names.TrackDataNames._TrackDataNames;

import org.seasar.extension.jdbc.name.PropertyName;

/**
 * {@link GeotifflayerInfo}のプロパティ名の集合です。
 * 
 */
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.NamesModelFactoryImpl"}, date = "2021/12/03 11:57:53")
public class GeotifflayerInfoNames implements EntityNameInterface {

    @Override
    public String entityName() {
        return "GeoTIFFレイヤ情報";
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
     * filenameのプロパティ名を返します。
     * 
     * @return filenameのプロパティ名
     */
    public static PropertyName<String> filename() {
        return new PropertyName<String>("filename");
    }

    /**
     * filepathのプロパティ名を返します。
     * 
     * @return filepathのプロパティ名
     */
    public static PropertyName<String> filepath() {
        return new PropertyName<String>("filepath");
    }

    /**
     * bboxのプロパティ名を返します。
     * 
     * @return bboxのプロパティ名
     */
    public static PropertyName<String> bbox() {
        return new PropertyName<String>("bbox");
    }

    /**
     * minzoomのプロパティ名を返します。
     * 
     * @return minzoomのプロパティ名
     */
    public static PropertyName<Integer> minzoom() {
        return new PropertyName<Integer>("minzoom");
    }

    /**
     * maxzoomのプロパティ名を返します。
     * 
     * @return maxzoomのプロパティ名
     */
    public static PropertyName<Integer> maxzoom() {
        return new PropertyName<Integer>("maxzoom");
    }

    /**
     * tilestatusのプロパティ名を返します。
     * 
     * @return tilestatusのプロパティ名
     */
    public static PropertyName<Integer> tilestatus() {
        return new PropertyName<Integer>("tilestatus");
    }

    /**
     * tilecreatedのプロパティ名を返します。
     * 
     * @return tilecreatedのプロパティ名
     */
    public static PropertyName<Timestamp> tilecreated() {
        return new PropertyName<Timestamp>("tilecreated");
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
     * registtimeのプロパティ名を返します。
     * 
     * @return registtimeのプロパティ名
     */
    public static PropertyName<Timestamp> registtime() {
        return new PropertyName<Timestamp>("registtime");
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
     * validのプロパティ名を返します。
     * 
     * @return validのプロパティ名
     */
    public static PropertyName<Boolean> valid() {
        return new PropertyName<Boolean>("valid");
    }

    /**
     * deletedのプロパティ名を返します。
     * 
     * @return deletedのプロパティ名
     */
    public static PropertyName<Boolean> deleted() {
        return new PropertyName<Boolean>("deleted");
    }

    /**
     * localgovinfoのプロパティ名を返します。
     * 
     * @return localgovinfoのプロパティ名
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
     * @author S2JDBC-Gen
     */
    public static class _GeotifflayerInfoNames extends PropertyName<GeotifflayerInfo> {

        /**
         * インスタンスを構築します。
         */
        public _GeotifflayerInfoNames() {
        }

        /**
         * インスタンスを構築します。
         * 
         * @param name
         *            名前
         */
        public _GeotifflayerInfoNames(final String name) {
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
        public _GeotifflayerInfoNames(final PropertyName<?> parent, final String name) {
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
         * filenameのプロパティ名を返します。
         *
         * @return filenameのプロパティ名
         */
        public PropertyName<String> filename() {
            return new PropertyName<String>(this, "filename");
        }

        /**
         * filepathのプロパティ名を返します。
         *
         * @return filepathのプロパティ名
         */
        public PropertyName<String> filepath() {
            return new PropertyName<String>(this, "filepath");
        }

        /**
         * bboxのプロパティ名を返します。
         *
         * @return bboxのプロパティ名
         */
        public PropertyName<String> bbox() {
            return new PropertyName<String>(this, "bbox");
        }

        /**
         * minzoomのプロパティ名を返します。
         *
         * @return minzoomのプロパティ名
         */
        public PropertyName<Integer> minzoom() {
            return new PropertyName<Integer>(this, "minzoom");
        }

        /**
         * maxzoomのプロパティ名を返します。
         *
         * @return maxzoomのプロパティ名
         */
        public PropertyName<Integer> maxzoom() {
            return new PropertyName<Integer>(this, "maxzoom");
        }

        /**
         * tilestatusのプロパティ名を返します。
         *
         * @return tilestatusのプロパティ名
         */
        public PropertyName<Integer> tilestatus() {
            return new PropertyName<Integer>(this, "tilestatus");
        }

        /**
         * tilecreatedのプロパティ名を返します。
         *
         * @return tilecreatedのプロパティ名
         */
        public PropertyName<Timestamp> tilecreated() {
            return new PropertyName<Timestamp>(this, "tilecreated");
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
         * registtimeのプロパティ名を返します。
         *
         * @return registtimeのプロパティ名
         */
        public PropertyName<Timestamp> registtime() {
            return new PropertyName<Timestamp>(this, "registtime");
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
         * validのプロパティ名を返します。
         *
         * @return validのプロパティ名
         */
        public PropertyName<Boolean> valid() {
            return new PropertyName<Boolean>(this, "valid");
        }

        /**
         * deletedのプロパティ名を返します。
         *
         * @return deletedのプロパティ名
         */
        public PropertyName<Boolean> deleted() {
            return new PropertyName<Boolean>(this, "deleted");
        }

        /**
         * localgovinfoのプロパティ名を返します。
         * 
         * @return localgovinfoのプロパティ名
         */
        public _LocalgovInfoNames localgovInfo() {
            return new _LocalgovInfoNames(this, "localgovInfo");
        }

        /**
         * trackDataのプロパティ名を返します。
         *
         * @return trackDataのプロパティ名
         */
        public _TrackDataNames trackData() {
            return new _TrackDataNames(this, "trackData");
        }
    }
}
