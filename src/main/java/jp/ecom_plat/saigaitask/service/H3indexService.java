package jp.ecom_plat.saigaitask.service;

import java.io.IOException;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Envelope;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.io.ParseException;
import org.locationtech.jts.io.WKTReader;

import com.uber.h3core.H3Core;

import jp.ecom_plat.saigaitask.util.Config;

@org.springframework.stereotype.Service
public class H3indexService {
	protected static final int MAX_RESOLUTION  = Integer.parseInt(Config.getString("XICS_H3_MAX_RESOLUTION", "6"));

	/**
	 * Coordinage 配列より、すべての頂点を含む最小のセルを求める
	 * @param center
	 * @param coodinates
	 * @param maxResolution
	 * @return
	 * @throws IOException
	 */
	public long coordinatesToCell(Coordinate center, Coordinate[] coodinates, int maxResolution) throws IOException {
		H3Core h3 = H3Core.newInstance();
		if (maxResolution < 0)
			maxResolution = MAX_RESOLUTION;
		long centerCell = 0;

		for (int resolution = maxResolution; resolution >= 0; resolution--) {
			centerCell = h3.latLngToCell(center.getY(), center.getX(), resolution);
			boolean allInside = true;
			for (Coordinate coordinate : coodinates) {
				long cell = h3.latLngToCell(coordinate.getY(), coordinate.getX(), resolution);
				if (cell != centerCell) {
					allInside = false;
					break;
				}
			}
			if (allInside)
				break;
		}
		return centerCell;
	}

	/**
	 * WKT より H3 インデックスを求める
	 * @param wkt
	 * @return
	 * @throws IOException
	 * @throws ParseException
	 */
	public long wktToCell(String wkt) throws IOException, ParseException {
		Geometry geom = new WKTReader().read(wkt);
		return geomToCell(geom);
	}

	/**
	 * Geometry より H3 インデックスを求める
	 * @param geom
	 * @return
	 * @throws IOException
	 */
	public long geomToCell(Geometry geom) throws IOException {
		Envelope env = geom.getEnvelopeInternal();
		Coordinate center = env.centre(); //
		return coordinatesToCell(center, geom.getCoordinates(), -1);
	}

	/**
	 * 経度・緯度より H3 インデックスを求める
	 * @param longuitude
	 * @param latitude
	 * @return
	 * @throws IOException
	 */
	public long lonlatToCell(double longuitude, double latitude) throws IOException {
		Coordinate coodinate = new Coordinate(longuitude, latitude);
		return coordinatesToCell(coodinate, new Coordinate[0], -1);
	}
}
