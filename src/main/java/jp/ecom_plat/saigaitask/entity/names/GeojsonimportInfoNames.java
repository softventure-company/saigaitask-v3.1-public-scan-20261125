package jp.ecom_plat.saigaitask.entity.names;

import jakarta.annotation.Generated;

import org.seasar.extension.jdbc.name.PropertyName;

import jp.ecom_plat.saigaitask.entity.EntityNameInterface;
import jp.ecom_plat.saigaitask.entity.db.GeojsonimportInfo;
import jp.ecom_plat.saigaitask.entity.names.LocalgovInfoNames._LocalgovInfoNames;
import jp.ecom_plat.saigaitask.entity.names.TablemasterInfoNames._TablemasterInfoNames;
import jp.ecom_plat.saigaitask.entity.names.TrackDataNames._TrackDataNames;

/**
 * {@link GeojsonimportInfo}のプロパティ名の集合です。
 * 
 */
@Generated(value = {"S2JDBC-Gen 2.4.45", "org.seasar.extension.jdbc.gen.internal.model.NamesModelFactoryImpl"}, date = "2019/09/19 8:16:29")
public class GeojsonimportInfoNames implements EntityNameInterface {

	@Override
	public String entityName() {
		return "GeoJSON import setting";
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
     * tablemasterinfoidのプロパティ名を返します。
     * 
     * @return tablemasterinfoidのプロパティ名
     */
    public static PropertyName<Long> tablemasterinfoid() {
        return new PropertyName<Long>("tablemasterinfoid");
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
     * authkeyのプロパティ名を返します。
     * 
     * @return authkeyのプロパティ名
     */
    public static PropertyName<String> authkey() {
        return new PropertyName<String>("authkey");
    }

    /**
     * intervalのプロパティ名を返します。
     * 
     * @return intervalのプロパティ名
     */
    public static PropertyName<Integer> interval() {
        return new PropertyName<Integer>("interval");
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
     * noteのプロパティ名を返します。
     * 
     * @return noteのプロパティ名
     */
    public static PropertyName<String> note() {
        return new PropertyName<String>("note");
    }

    /**
     * lastmodifiedのプロパティ名を返します。
     * 
     * @return lastmodifiedのプロパティ名
     */
    public static PropertyName<String> lastmodified() {
        return new PropertyName<String>("lastmodified");
    }

    /**
     * flagのプロパティ名を返します。
     * 
     * @return flagのプロパティ名
     */
    public static PropertyName<Integer> flag() {
        return new PropertyName<Integer>("flag");
    }

    /**
     * linestringtableidのプロパティ名を返します。
     * 
     * @return linestringtableidのプロパティ名
     */
    public static PropertyName<Long> linestringtableid() {
        return new PropertyName<Long>("linestringtableid");
    }

    /**
     * polygontableidのプロパティ名を返します。
     * 
     * @return polygontableidのプロパティ名
     */
    public static PropertyName<Long> polygontableid() {
        return new PropertyName<Long>("polygontableid");
    }

    /**
     * multipointtableidのプロパティ名を返します。
     * 
     * @return multipointtableidのプロパティ名
     */
    public static PropertyName<Long> multipointtableid() {
        return new PropertyName<Long>("multipointtableid");
    }

    /**
     * multilinestringtableidのプロパティ名を返します。
     * 
     * @return multilinestringtableidのプロパティ名
     */
    public static PropertyName<Long> multilinestringtableid() {
        return new PropertyName<Long>("multilinestringtableid");
    }

    /**
     * multipolygontableidのプロパティ名を返します。
     * 
     * @return multipolygontableidのプロパティ名
     */
    public static PropertyName<Long> multipolygontableid() {
        return new PropertyName<Long>("multipolygontableid");
    }

    /**
     * resourceidのプロパティ名を返します。
     * 
     * @return resourceidのプロパティ名
     */
    public static PropertyName<String> resourceid() {
        return new PropertyName<String>("resourceid");
    }

    /**
     * pollingintervalのプロパティ名を返します。
     * 
     * @return pollingintervalのプロパティ名
     */
    public static PropertyName<Integer> pollinginterval() {
        return new PropertyName<Integer>("pollinginterval");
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
     * formatのプロパティ名を返します。
     * 
     * @return formatのプロパティ名
     */
    public static PropertyName<Integer> format() {
        return new PropertyName<Integer>("format");
    }

    /**
     * ftpuserのプロパティ名を返します。
     * 
     * @return ftpuserのプロパティ名
     */
    public static PropertyName<String> ftpuser() {
        return new PropertyName<String>("ftpuser");
    }

    /**
     * ftppasswordのプロパティ名を返します。
     * 
     * @return ftppasswordのプロパティ名
     */
    public static PropertyName<String> ftppassword() {
        return new PropertyName<String>("ftppassword");
    }

    /**
     * resourcenameのプロパティ名を返します。
     * 
     * @return resourcenameのプロパティ名
     */
    public static PropertyName<String> resourcename() {
        return new PropertyName<String>("resourcename");
    }

    /**
     * pointlayeridのプロパティ名を返します。
     * 
     * @return pointlayeridのプロパティ名
     */
    public static PropertyName<String> pointlayerid() {
        return new PropertyName<String>("pointlayerid");
    }

    /**
     * linestringlayeridのプロパティ名を返します。
     * 
     * @return linestringlayeridのプロパティ名
     */
    public static PropertyName<String> linestringlayerid() {
        return new PropertyName<String>("linestringlayerid");
    }

    /**
     * polygonlayeridのプロパティ名を返します。
     * 
     * @return polygonlayeridのプロパティ名
     */
    public static PropertyName<String> polygonlayerid() {
        return new PropertyName<String>("polygonlayerid");
    }

    /**
     * multipointlayeridのプロパティ名を返します。
     * 
     * @return multipointlayeridのプロパティ名
     */
    public static PropertyName<String> multipointlayerid() {
        return new PropertyName<String>("multipointlayerid");
    }

    /**
     * multilinestringlayeridのプロパティ名を返します。
     * 
     * @return multilinestringlayeridのプロパティ名
     */
    public static PropertyName<String> multilinestringlayerid() {
        return new PropertyName<String>("multilinestringlayerid");
    }

    /**
     * multipolygonlayeridのプロパティ名を返します。
     * 
     * @return multipolygonlayeridのプロパティ名
     */
    public static PropertyName<String> multipolygonlayerid() {
        return new PropertyName<String>("multipolygonlayerid");
    }

    /**
     * grouplayeridのプロパティ名を返します。
     * 
     * @return grouplayeridのプロパティ名
     */
    public static PropertyName<String> grouplayerid() {
        return new PropertyName<String>("grouplayerid");
    }

    /**
     * foldernameのプロパティ名を返します。
     * 
     * @return foldernameのプロパティ名
     */
    public static PropertyName<String> foldername() {
        return new PropertyName<String>("foldername");
    }

    /**
     * informationdateのプロパティ名を返します。
     * 
     * @return informationdateのプロパティ名
     */
    public static PropertyName<String> informationdate() {
        return new PropertyName<String>("informationdate");
    }

    /**
     * ttidのプロパティ名を返します。
     * 
     * @return ttidのプロパティ名
     */
    public static PropertyName<String> ttid() {
        return new PropertyName<String>("ttid");
    }

    /**
     * mapidのプロパティ名を返します。
     * 
     * @return mapidのプロパティ名
     */
    public static PropertyName<Long> mapid() {
        return new PropertyName<Long>("mapid");
    }
    /**
     * geojsonimportinfoidのプロパティ名を返します。
     * 
     * @return geojsonimportinfoidのプロパティ名
     */
    public static PropertyName<Long> geojsonimportinfoid() {
        return new PropertyName<Long>("geojsonimportinfoid");
    }

    /**
     * menuinfoidのプロパティ名を返します。
     *
     * @return menuinfoidのプロパティ名
     */
    public static PropertyName<Long> menuinfoid() {
        return new PropertyName<Long>("menuinfoid");
    }

    /**
     * importmodeのプロパティ名を返します。
     *
     * @return importmodeのプロパティ名
     */
    public static PropertyName<Integer> importmode() {
        return new PropertyName<Integer>("importmode");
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
     * tablemasterInfoのプロパティ名を返します。
     * 
     * @return tablemasterInfoのプロパティ名
     */
    public static _TablemasterInfoNames tablemasterInfo() {
        return new _TablemasterInfoNames("tablemasterInfo");
    }

    /**
     * linestringtableInfoのプロパティ名を返します。
     * 
     * @return linestringtableInfoのプロパティ名
     */
    public static _TablemasterInfoNames linestringtableInfo() {
        return new _TablemasterInfoNames("linestringtableInfo");
    }

    /**
     * polygontableInfoのプロパティ名を返します。
     * 
     * @return polygontableInfoのプロパティ名
     */
    public static _TablemasterInfoNames polygontableInfo() {
        return new _TablemasterInfoNames("polygontableInfo");
    }

    /**
     * multipointtableInfoのプロパティ名を返します。
     * 
     * @return multipointtableInfoのプロパティ名
     */
    public static _TablemasterInfoNames multipointtableInfo() {
        return new _TablemasterInfoNames("multipointtableInfo");
    }

    /**
     * multilinestringtableInfoのプロパティ名を返します。
     * 
     * @return multilinestringtableInfoのプロパティ名
     */
    public static _TablemasterInfoNames multilinestringtableInfo() {
        return new _TablemasterInfoNames("multilinestringtableInfo");
    }

    /**
     * multipolygontableInfoのプロパティ名を返します。
     * 
     * @return multipolygontableInfoのプロパティ名
     */
    public static _TablemasterInfoNames multipolygontableInfo() {
        return new _TablemasterInfoNames("multipolygontableInfo");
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
    public static class _GeojsonimportInfoNames extends PropertyName<GeojsonimportInfo> {

        /**
         * インスタンスを構築します。
         */
        public _GeojsonimportInfoNames() {
        }

        /**
         * インスタンスを構築します。
         * 
         * @param name
         *            名前
         */
        public _GeojsonimportInfoNames(final String name) {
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
        public _GeojsonimportInfoNames(final PropertyName<?> parent, final String name) {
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
         * tablemasterinfoidのプロパティ名を返します。
         *
         * @return tablemasterinfoidのプロパティ名
         */
        public PropertyName<Long> tablemasterinfoid() {
            return new PropertyName<Long>(this, "tablemasterinfoid");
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
         * authkeyのプロパティ名を返します。
         *
         * @return authkeyのプロパティ名
         */
        public PropertyName<String> authkey() {
            return new PropertyName<String>(this, "authkey");
        }

        /**
         * intervalのプロパティ名を返します。
         *
         * @return intervalのプロパティ名
         */
        public PropertyName<Integer> interval() {
            return new PropertyName<Integer>(this, "interval");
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
         * noteのプロパティ名を返します。
         *
         * @return noteのプロパティ名
         */
        public PropertyName<String> note() {
            return new PropertyName<String>(this, "note");
        }

        /**
         * lastmodifiedのプロパティ名を返します。
         *
         * @return lastmodifiedのプロパティ名
         */
        public PropertyName<String> lastmodified() {
            return new PropertyName<String>(this, "lastmodified");
        }

        /**
         * flagのプロパティ名を返します。
         *
         * @return flagのプロパティ名
         */
        public PropertyName<Integer> flag() {
            return new PropertyName<Integer>(this, "flag");
        }

        /**
         * linestringtableidのプロパティ名を返します。
         *
         * @return linestringtableidのプロパティ名
         */
        public PropertyName<Long> linestringtableid() {
            return new PropertyName<Long>(this, "linestringtableid");
        }

        /**
         * polygontableidのプロパティ名を返します。
         *
         * @return polygontableidのプロパティ名
         */
        public PropertyName<Long> polygontableid() {
            return new PropertyName<Long>(this, "polygontableid");
        }

        /**
         * multipointtableidのプロパティ名を返します。
         *
         * @return multipointtableidのプロパティ名
         */
        public PropertyName<Long> multipointtableid() {
            return new PropertyName<Long>(this, "multipointtableid");
        }

        /**
         * multilinestringtableidのプロパティ名を返します。
         *
         * @return multilinestringtableidのプロパティ名
         */
        public PropertyName<Long> multilinestringtableid() {
            return new PropertyName<Long>(this, "multilinestringtableid");
        }

        /**
         * multipolygontableidのプロパティ名を返します。
         *
         * @return multipolygontableidのプロパティ名
         */
        public PropertyName<Long> multipolygontableid() {
            return new PropertyName<Long>(this, "multipolygontableid");
        }

        /**
         * resourceidのプロパティ名を返します。
         *
         * @return resourceidのプロパティ名
         */
        public PropertyName<String> resourceid() {
            return new PropertyName<String>(this, "resourceid");
        }

        /**
         * pollingintervalのプロパティ名を返します。
         *
         * @return pollingintervalのプロパティ名
         */
        public PropertyName<Integer> pollinginterval() {
            return new PropertyName<Integer>(this, "pollinginterval");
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
         * formatのプロパティ名を返します。
         *
         * @return formatのプロパティ名
         */
        public PropertyName<Integer> format() {
            return new PropertyName<Integer>(this, "format");
        }

        /**
         * ftpuserのプロパティ名を返します。
         *
         * @return ftpuserのプロパティ名
         */
        public PropertyName<String> ftpuser() {
            return new PropertyName<String>(this, "ftpuser");
        }

        /**
         * ftppasswordのプロパティ名を返します。
         *
         * @return ftppasswordのプロパティ名
         */
        public PropertyName<String> ftppassword() {
            return new PropertyName<String>(this, "ftppassword");
        }

        /**
         * resourcenameのプロパティ名を返します。
         *
         * @return resourcenameのプロパティ名
         */
        public PropertyName<String> resourcename() {
            return new PropertyName<String>(this, "resourcename");
        }

        /**
         * pointlayeridのプロパティ名を返します。
         *
         * @return pointlayeridのプロパティ名
         */
        public PropertyName<String> pointlayerid() {
            return new PropertyName<String>(this, "pointlayerid");
        }

        /**
         * linestringlayeridのプロパティ名を返します。
         *
         * @return linestringlayeridのプロパティ名
         */
        public PropertyName<String> linestringlayerid() {
            return new PropertyName<String>(this, "linestringlayerid");
        }

        /**
         * polygonlayeridのプロパティ名を返します。
         *
         * @return polygonlayeridのプロパティ名
         */
        public PropertyName<String> polygonlayerid() {
            return new PropertyName<String>(this, "polygonlayerid");
        }

        /**
         * multipointlayeridのプロパティ名を返します。
         *
         * @return multipointlayeridのプロパティ名
         */
        public PropertyName<String> multipointlayerid() {
            return new PropertyName<String>(this, "multipointlayerid");
        }

        /**
         * multilinestringlayeridのプロパティ名を返します。
         *
         * @return multilinestringlayeridのプロパティ名
         */
        public PropertyName<String> multilinestringlayerid() {
            return new PropertyName<String>(this, "multilinestringlayerid");
        }

        /**
         * multipolygonlayeridのプロパティ名を返します。
         *
         * @return multipolygonlayeridのプロパティ名
         */
        public PropertyName<String> multipolygonlayerid() {
            return new PropertyName<String>(this, "multipolygonlayerid");
        }

        /**
         * grouplayeridのプロパティ名を返します。
         *
         * @return grouplayeridのプロパティ名
         */
        public PropertyName<String> grouplayerid() {
            return new PropertyName<String>(this, "grouplayerid");
        }

        /**
         * foldernameのプロパティ名を返します。
         *
         * @return foldernameのプロパティ名
         */
        public PropertyName<String> foldername() {
            return new PropertyName<String>(this, "foldername");
        }

        /**
         * informationdateのプロパティ名を返します。
         *
         * @return informationdateのプロパティ名
         */
        public PropertyName<String> informationdate() {
            return new PropertyName<String>(this, "informationdate");
        }

        /**
         * ttidのプロパティ名を返します。
         *
         * @return ttidのプロパティ名
         */
        public PropertyName<String> ttid() {
            return new PropertyName<String>(this, "ttid");
        }

        /**
         * mapidのプロパティ名を返します。
         *
         * @return mapidのプロパティ名
         */
        public PropertyName<Long> mapid() {
            return new PropertyName<Long>(this, "mapid");
        }

        /**
         * geojsonimportinfoidのプロパティ名を返します。
         *
         * @return geojsonimportinfoidのプロパティ名
         */
        public PropertyName<Long> geojsonimportinfoid() {
            return new PropertyName<Long>(this, "geojsonimportinfoid");
        }

        /**
         * menuinfoidのプロパティ名を返します。
         *
         * @return menuinfoidのプロパティ名
         */
        public PropertyName<Long> menuinfoid() {
            return new PropertyName<Long>(this, "menuinfoid");
        }

        /**
         * importmodeのプロパティ名を返します。
         *
         * @return importmodeのプロパティ名
         */
        public PropertyName<Integer> importmode() {
            return new PropertyName<Integer>(this, "importmode");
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
         * tablemasterInfoのプロパティ名を返します。
         * 
         * @return tablemasterInfoのプロパティ名
         */
        public _TablemasterInfoNames tablemasterInfo() {
            return new _TablemasterInfoNames(this, "tablemasterInfo");
        }

        /**
         * linestringtableInfoのプロパティ名を返します。
         * 
         * @return linestringtableInfoのプロパティ名
         */
        public _TablemasterInfoNames linestringtableInfo() {
            return new _TablemasterInfoNames(this, "linestringtableInfo");
        }

        /**
         * polygontableInfoのプロパティ名を返します。
         * 
         * @return polygontableInfoのプロパティ名
         */
        public _TablemasterInfoNames polygontableInfo() {
            return new _TablemasterInfoNames(this, "polygontableInfo");
        }

        /**
         * multipointtableInfoのプロパティ名を返します。
         * 
         * @return multipointtableInfoのプロパティ名
         */
        public _TablemasterInfoNames multipointtableInfo() {
            return new _TablemasterInfoNames(this, "multipointtableInfo");
        }

        /**
         * multilinestringtableInfoのプロパティ名を返します。
         * 
         * @return multilinestringtableInfoのプロパティ名
         */
        public _TablemasterInfoNames multilinestringtableInfo() {
            return new _TablemasterInfoNames(this, "multilinestringtableInfo");
        }

        /**
         * multipolygontableInfoのプロパティ名を返します。
         * 
         * @return multipolygontableInfoのプロパティ名
         */
        public _TablemasterInfoNames multipolygontableInfo() {
            return new _TablemasterInfoNames(this, "multipolygontableInfo");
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
