package jp.ecom_plat.saigaitask.util;


import java.util.Hashtable;
import java.util.Vector;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.log4j.Logger;
import org.geotools.geometry.jts.JTSFactoryFinder;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.LinearRing;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.Polygon;
import org.locationtech.jts.geom.util.GeometryCombiner;
import jp.ecom_plat.map.util.GeometryUtils;

public class MgrsUtil
{
	// Logger
	private static Logger logger = Logger.getLogger(MgrsUtil.class.getName());
	
	final long TRANMERC_NO_ERROR = 0x0000;
	final long TRANMERC_LAT_ERROR = 0x0001;
	final long TRANMERC_LON_ERROR = 0x0002;

	final long TRANMERC_A_ERROR = 0x0040;
	final long TRANMERC_INV_F_ERROR = 0x0080;
	final long TRANMERC_ORIGIN_LAT_ERROR = 0x0010;
	final long TRANMERC_CENT_MER_ERROR = 0x0020;
	final long TRANMERC_SCALE_FACTOR_ERROR = 0x0100;
	final long TRANMERC_LON_WARNING = 0x0200;
	
	final double MAX_DELTA_LONG = ((PI * 90)/180.0);       /* 90 degrees in radians */
	final double MIN_SCALE_FACTOR = 0.3;
	final double MAX_SCALE_FACTOR = 3.0;
	
	/* Ellipsoid Parameters, default to WGS 84  */
	private double TranMerc_a = 6378137.0;              /* Semi-major axis of ellipsoid in meters */
	private double TranMerc_f = 1 / 298.257223563;      /* Flattening of ellipsoid  */
	private double TranMerc_es = 0.0066943799901413800; /* Eccentricity (0.08181919084262188000) squared */
	private double TranMerc_ebs = 0.0067394967565869;   /* Second Eccentricity squared */

	/* Transverse_Mercator projection Parameters */
	private double TranMerc_Origin_Lat = 0.0;           /* Latitude of origin in radians */
	private double TranMerc_Origin_Long = 0.0;          /* Longitude of origin in radians */
	private double TranMerc_False_Northing = 0.0;       /* False northing in meters */
	private double TranMerc_False_Easting = 0.0;        /* False easting in meters */
	private double TranMerc_Scale_Factor = 1.0;         /* Scale factor  */

	/* Isometeric to geodetic latitude parameters, default to WGS 84 */
	private double TranMerc_ap = 6367449.1458008;
	private double TranMerc_bp = 16038.508696861;
	private double TranMerc_cp = 16.832613334334;
	private double TranMerc_dp = 0.021984404273757;
	private double TranMerc_ep = 3.1148371319283e-005;

	/* Maximum variance for easting and northing values for WGS 84. */
	private double TranMerc_Delta_Easting = 40000000.0;
	private double TranMerc_Delta_Northing = 40000000.0;
	
	
	private long zone = 0;
	private String hemisphere = null;
	private double easting = 0;
	private double northing = 0;
	private String MGRS_Ellipsoid_Code = "WE";
	
	//
	private int in_precision = 0;
	
	
	private static int getUtmEpsg(String mgrs)
	{
		int epsg = 32600;
		epsg += Integer.parseInt((String)mgrs.substring(0,2));
		return epsg;
	}
	
	private static int getUtmEpsg(double lon, double lat, int epsg)
	{
		int utmEpsg = -1;
		try {
			//緯度経度に変換
			Point p = GeometryUtils.getTransformPoint(lon, lat, epsg, 4326);
			//経度⇒ゾーン番号
			int zone = (int)((180 + p.getX())/6 + 0.5);
			utmEpsg = 32600 + zone;
		}
		catch (Exception e) {
			logger.error(e);
		}
		return utmEpsg;
	}
	
	
	///////////////////////////////////////
	// MGRS ==> lon,lat
	///////////////////////////////////////
	public static double[] toLatLon(String mgrs)
	{
		MgrsUtil mgrsUtil = new MgrsUtil();
		double[] latlon = mgrsUtil.Convert_MGRS_To_Geodetic(mgrs);
		
		//radian ==> degree
		latlon[0] = latlon[0] * 180.0/Math.PI;
		latlon[1] = latlon[1] * 180.0/Math.PI;
		
		return latlon;
	}
	
	public double[] Convert_MGRS_To_Geodetic(String mgrs)
	{
		double[] latlon = new double[2];
		
		boolean zone_exists = checkZone(mgrs);
		
		if (zone_exists){
			convertMgrsToUTM(mgrs);
			setUTMParameters(MGRS_a, MGRS_f, 0);
			latlon = this.Convert_UTM_To_Geodetic();
		}
		
		return latlon;
	}
	
	private void convertMgrsToUTM(String mgrs)
	{
		double min_northing;
		double northing_offset;
		long ltr2_low_value;
		long ltr2_high_value;
		double pattern_offset;
		double upper_lat_limit;     /* North latitude limits based on 1st letter  */
		double lower_lat_limit;     /* South latitude limits based on 1st letter  */
		double grid_easting;        /* Easting for 100,000 meter grid square      */
		double grid_northing;       /* Northing for 100,000 meter grid square     */
		long[] letters = new long[3];
		//long in_precision;
		double latitude = 0.0;
		double longitude = 0.0;
		double divisor = 1.0;
		long utm_error_code = MGRS_NO_ERROR;
		long error_code = MGRS_NO_ERROR;
		
		
		Break_MGRS_String(mgrs, letters);
		
		if (zone == 0){
			//error_code |= MGRS_STRING_ERROR;
		}
		else{
			if (error_code == MGRS_NO_ERROR){
				if ((letters[0] == LETTER_X) && ((zone == 32) || (zone == 34) || (zone == 36))){
					//error_code |= MGRS_STRING_ERROR;
				}
				else
				{
					if (letters[0] < LETTER_N)
						hemisphere = "S";
					else
						hemisphere = "N";
				}
				
		        //Get_Grid_Values(zone, &ltr2_low_value, &ltr2_high_value, &pattern_offset);
				double[] values = new double[3];
				this.getGridValues(zone, values);
				ltr2_low_value = (long)values[0];
				ltr2_high_value = (long)values[1];
				pattern_offset = values[2];

		        if (error_code == MGRS_NO_ERROR){
		        	double row_letter_northing = (double)(letters[2]) * ONEHT;
		        	grid_easting = (double)((letters[1]) - ltr2_low_value + 1) * ONEHT;
		        	
		        	if ((ltr2_low_value == LETTER_J) && (letters[1] > LETTER_O))
		        		grid_easting = grid_easting - ONEHT;

		        	if (letters[2] > LETTER_O)
		        		row_letter_northing = row_letter_northing - ONEHT;

		        	if (letters[2] > LETTER_I)
		        		row_letter_northing = row_letter_northing - ONEHT; 

		        	if (row_letter_northing >= TWOMIL)
		        		row_letter_northing = row_letter_northing - TWOMIL;

		        	//error_code = Get_Latitude_Band_Min_Northing(letters[0], &min_northing, &northing_offset);
		        	double[] ret = Get_Latitude_Band_Min_Northing((int)letters[0]);
		        	min_northing = ret[0];
		        	northing_offset = ret[1];
		        	
		        	if (error_code == MGRS_NO_ERROR){
		        		grid_northing = row_letter_northing - pattern_offset;
		        		
		        		if(grid_northing < 0)
		        			grid_northing += TWOMIL;
		            
		        		grid_northing += northing_offset;

		        		if(grid_northing < min_northing)
		        			grid_northing += TWOMIL;

		        		easting = grid_easting + easting;
		        		northing = grid_northing + northing;

		        		setUTMParameters(MGRS_a, MGRS_f, 0);
		        		
		        		if (utm_error_code == MGRS_NO_ERROR){
		        			double[] latlon = Convert_UTM_To_Geodetic();
		        			latitude = latlon[0];
		        			longitude = latlon[1];
		        			
		        			if (utm_error_code == MGRS_NO_ERROR){
		        				divisor = Math.pow(10.0, in_precision);
		        				double[] northAndSouth = Get_Latitude_Range((int)letters[0]/*, &upper_lat_limit, &lower_lat_limit*/);
		        				upper_lat_limit = northAndSouth[0];
		        				lower_lat_limit = northAndSouth[1];
		        			}
		        		}
		        	}
		        }
			}
		}
	}
	
	private double[] Get_Latitude_Range(int letter)
	{
		double[] northAndSouth = new double[2];
		
		if ((letter >= LETTER_C) && (letter <= LETTER_H)){
			northAndSouth[0] = Latitude_Band_Table[letter-2].north * DEG_TO_RAD;
			northAndSouth[1] = Latitude_Band_Table[letter-2].south * DEG_TO_RAD;
		}
		else if ((letter >= LETTER_J) && (letter <= LETTER_N))
		{
			northAndSouth[0] = Latitude_Band_Table[letter-3].north * DEG_TO_RAD;
			northAndSouth[1] = Latitude_Band_Table[letter-3].south * DEG_TO_RAD;
		}
		else if ((letter >= LETTER_P) && (letter <= LETTER_X))
		{
			northAndSouth[0] = Latitude_Band_Table[letter-4].north * DEG_TO_RAD;
			northAndSouth[1] = Latitude_Band_Table[letter-4].south * DEG_TO_RAD;
		}
		return northAndSouth;
	}
	
	private double[] Convert_UTM_To_Geodetic(/*long Zone,char Hemisphere, double Easting, double Northing, double *Latitude, double *Longitude*/)
	{
		final long MIN_EASTING = 100000;
		final long MAX_EASTING = 900000;
		final long MIN_NORTHING = 0;
		final long MAX_NORTHING = 10000000;
		
		double[] latlon = new double[2];
		
		long Error_Code = UTM_NO_ERROR;
		double Origin_Latitude = 0;
		double Central_Meridian = 0;
		double False_Easting = 500000;
		double False_Northing = 0;
		double Scale = 0.9996;

		if ((zone < 1) || (zone > 60)) return null;
		if ( !hemisphere.equals("S") && !hemisphere.equals("N") ) return null;
		if ((easting < MIN_EASTING) || (easting > MAX_EASTING)) return null;
		if ((northing < MIN_NORTHING) || (northing > MAX_NORTHING)) return null;
		
		if (Error_Code == UTM_NO_ERROR){ /* no errors */
			if (zone >= 31)
				Central_Meridian = ((6 * zone - 183) * PI / 180.0 /*+ 0.00000005*/);
			else
				Central_Meridian = ((6 * zone + 177) * PI / 180.0 /*+ 0.00000005*/);
			if (hemisphere.equals("S"))
				False_Northing = 10000000;
			this.setTransverseMercatorParameters(UTM_a, UTM_f, Origin_Latitude, Central_Meridian, False_Easting, False_Northing, Scale);
			latlon = Convert_Transverse_Mercator_To_Geodetic(easting, northing);
		}
		
		return latlon;
	}
	
	private double[] Convert_Transverse_Mercator_To_Geodetic(double easting, double northing)
	{
		double[] latlon = new double[2];
		
		double c;       /* Cosine of latitude                          */
		double de;      /* Delta easting - Difference in Easting (Easting-Fe)    */
		double dlam;    /* Delta longitude - Difference in Longitude       */
		double eta;     /* constant - TranMerc_ebs *c *c                   */
		double eta2;
		double eta3;
		double eta4;
		double ftphi;   /* Footpoint latitude                              */
		int    i;       /* Loop iterator                   */
		double s;       /* Sine of latitude                        */
		double sn;      /* Radius of curvature in the prime vertical       */
		double sr;      /* Radius of curvature in the meridian             */
		double t;       /* Tangent of latitude                             */
		double tan2;
		double tan4;
		double t10;     /* Term in coordinate conversion formula - GP to Y */
		double t11;     /* Term in coordinate conversion formula - GP to Y */
		double t12;     /* Term in coordinate conversion formula - GP to Y */
		double t13;     /* Term in coordinate conversion formula - GP to Y */
		double t14;     /* Term in coordinate conversion formula - GP to Y */
		double t15;     /* Term in coordinate conversion formula - GP to Y */
		double t16;     /* Term in coordinate conversion formula - GP to Y */
		double t17;     /* Term in coordinate conversion formula - GP to Y */
		double tmd;     /* True Meridional distance                        */
		double tmdo;    /* True Meridional distance for latitude of origin */
		long Error_Code = TRANMERC_NO_ERROR;
		
		if ((easting < (TranMerc_False_Easting - TranMerc_Delta_Easting)) ||(easting > (TranMerc_False_Easting + TranMerc_Delta_Easting))){ /* Easting out of range  */
			//Error_Code |= TRANMERC_EASTING_ERROR;
		}
		if ((northing < (TranMerc_False_Northing - TranMerc_Delta_Northing)) || (northing > (TranMerc_False_Northing + TranMerc_Delta_Northing))){ /* Northing out of range */
			//Error_Code |= TRANMERC_NORTHING_ERROR;
		}

		if (Error_Code == TRANMERC_NO_ERROR){
		    /* True Meridional Distances for latitude of origin */
			tmdo = SPHTMD(TranMerc_Origin_Lat);
			
			/*  Origin  */
			tmd = tmdo +  (northing - TranMerc_False_Northing) / TranMerc_Scale_Factor; 

		    /* First Estimate */
			sr = SPHSR(0.e0);
			ftphi = tmd/sr;

			for (i = 0; i < 5 ; i++){
				t10 = SPHTMD (ftphi);
				sr = SPHSR(ftphi);
				ftphi = ftphi + (tmd - t10) / sr;
			}

			/* Radius of Curvature in the meridian */
			sr = SPHSR(ftphi);

			/* Radius of Curvature in the meridian */
			sn = SPHSN(ftphi);

			/* Sine Cosine terms */
		    s = Math.sin(ftphi);
		    c = Math.cos(ftphi);

		    /* Tangent Value  */
		    t = Math.tan(ftphi);
		    tan2 = t * t;
		    tan4 = tan2 * tan2;
		    eta = TranMerc_ebs * Math.pow(c,2);
		    eta2 = eta * eta;
		    eta3 = eta2 * eta;
		    eta4 = eta3 * eta;
		    de = easting - TranMerc_False_Easting;
		    if (Math.abs(de) < 0.0001)
		      de = 0.0;

		    /* Latitude */
		    t10 = t / (2.e0 * sr * sn * Math.pow(TranMerc_Scale_Factor, 2));
		    t11 = t * (5.e0  + 3.e0 * tan2 + eta - 4.e0 * Math.pow(eta,2)
		               - 9.e0 * tan2 * eta) / (24.e0 * sr * Math.pow(sn,3) 
		                                       * Math.pow(TranMerc_Scale_Factor,4));
		    t12 = t * (61.e0 + 90.e0 * tan2 + 46.e0 * eta + 45.E0 * tan4
		               - 252.e0 * tan2 * eta  - 3.e0 * eta2 + 100.e0 
		               * eta3 - 66.e0 * tan2 * eta2 - 90.e0 * tan4
		               * eta + 88.e0 * eta4 + 225.e0 * tan4 * eta2
		               + 84.e0 * tan2* eta3 - 192.e0 * tan2 * eta4)
		          / ( 720.e0 * sr * Math.pow(sn,5) * Math.pow(TranMerc_Scale_Factor, 6) );
		    t13 = t * ( 1385.e0 + 3633.e0 * tan2 + 4095.e0 * tan4 + 1575.e0 
		                * Math.pow(t,6))/ (40320.e0 * sr * Math.pow(sn,7) * Math.pow(TranMerc_Scale_Factor,8));
		    latlon[0] = ftphi - Math.pow(de,2) * t10 + Math.pow(de,4) * t11 - Math.pow(de,6) * t12 
		                + Math.pow(de,8) * t13;

		    t14 = 1.e0 / (sn * c * TranMerc_Scale_Factor);

		    t15 = (1.e0 + 2.e0 * tan2 + eta) / (6.e0 * Math.pow(sn,3) * c * 
		    		Math.pow(TranMerc_Scale_Factor,3));

		    t16 = (5.e0 + 6.e0 * eta + 28.e0 * tan2 - 3.e0 * eta2
		           + 8.e0 * tan2 * eta + 24.e0 * tan4 - 4.e0 
		           * eta3 + 4.e0 * tan2 * eta2 + 24.e0 
		           * tan2 * eta3) / (120.e0 * Math.pow(sn,5) * c  
		                             * Math.pow(TranMerc_Scale_Factor,5));

		    t17 = (61.e0 +  662.e0 * tan2 + 1320.e0 * tan4 + 720.e0 
		           * Math.pow(t,6)) / (5040.e0 * Math.pow(sn,7) * c 
		                          * Math.pow(TranMerc_Scale_Factor,7));

		    /* Difference in Longitude */
		    dlam = de * t14 - Math.pow(de,3) * t15 + Math.pow(de,5) * t16 - Math.pow(de,7) * t17;

		    /* Longitude */
		    latlon[1] = TranMerc_Origin_Long + dlam;

//		    if((fabs)(*Latitude) > (90.0 * PI / 180.0))
//		      Error_Code |= TRANMERC_NORTHING_ERROR;

		    if((latlon[1]) > (PI)){
		    	latlon[1] -= (2 * PI);
//		    	if((fabs)(latlon[1]) > PI)
//		    		//Error_Code |= TRANMERC_EASTING_ERROR;
		    }
		    else if(latlon[1] < (-PI)){
		    	latlon[1] += (2 * PI);
//		    	if((fabs)(*Longitude) > PI)
//		    		//Error_Code |= TRANMERC_EASTING_ERROR;
		    }

		    if (Math.abs(dlam) > (9.0 * PI / 180) * Math.cos(latlon[0]))
		    { /* Distortion will result if Longitude is more than 9 degrees from the Central Meridian at the equator */
		    	/* and decreases to 0 degrees at the poles */
		    	/* As you move towards the poles, distortion will become more significant */
		    	Error_Code |= TRANMERC_LON_WARNING;
		    }
		}
		
		return latlon;
	}
	
	private double[] Get_Latitude_Band_Min_Northing(int letter/*, double* min_northing, double* northing_offset*/)
	{
		double[] ret = new double[2];
		
		if ((letter >= LETTER_C) && (letter <= LETTER_H))
		{
			ret[0] = Latitude_Band_Table[letter-2].min_northing;
			ret[1] = Latitude_Band_Table[letter-2].northing_offset;
		}
		else if ((letter >= LETTER_J) && (letter <= LETTER_N))
		{
			ret[0] = Latitude_Band_Table[letter-3].min_northing;
			ret[1] = Latitude_Band_Table[letter-3].northing_offset;
		}
		else if ((letter >= LETTER_P) && (letter <= LETTER_X))
		{
			ret[0] = Latitude_Band_Table[letter-4].min_northing;
			ret[1] = Latitude_Band_Table[letter-4].northing_offset;
		}
		
		return ret;
	}
	
	private void Break_MGRS_String (String mgrs, long[] letters)
	{
		int num_digits;
		long num_letters;
		int i = 0;
		int j = 0;
		long error_code = MGRS_NO_ERROR;

		while (mgrs.charAt(i) == ' ') i++;  /* skip any leading blanks */
		
		j = i;
		while(Character.isDigit(mgrs.charAt(i))) i++;
		num_digits = i - j;
		if (num_digits <= 2)
			if (num_digits > 0){
				//char[] zone_string = new char[3];
				/* get zone */
				//strncpy (zone_string, MGRS+j, 2);
				//zone_string[2] = 0;
				String zone_string = mgrs.substring(j,j+2);
				zone = Integer.parseInt(zone_string);
				
				//sscanf (zone_string, "%ld", zone);  
				
				if ((zone < 1) || (zone > 60)){
					//error_code |= MGRS_STRING_ERROR;
				}
			}
			else{
				zone = 0;
			}
		else{
			//error_code |= MGRS_STRING_ERROR;
		}
		j = i;
		
		while( mgrs.length() > i && Character.isLetter(mgrs.charAt(i))) i++;
		
		num_letters = i - j;
			
		if (num_letters == 3){
			/* get letters */
			//letters[0] = ( toupper(MGRS[j]) - (long)'A');
			letters[0] = ( Character.toUpperCase(mgrs.charAt(j)) - (long)'A');
			if ((letters[0] == LETTER_I) || (letters[0] == LETTER_O)){
				//error_code |= MGRS_STRING_ERROR;
			}
			//letters[1] = (toupper(MGRS[j+1]) - (long)'A');
			letters[1] = ( Character.toUpperCase(mgrs.charAt(j+1)) - (long)'A');
			if ((letters[1] == LETTER_I) || (letters[1] == LETTER_O)){
				//error_code |= MGRS_STRING_ERROR;
			}
			//letters[2] = (toupper(MGRS[j+2]) - (long)'A');
			letters[2] = ( Character.toUpperCase(mgrs.charAt(j+2)) - (long)'A');
		    if ((letters[2] == LETTER_I) || (letters[2] == LETTER_O)){
		    	//error_code |= MGRS_STRING_ERROR;
		    }
		}
		else{
			//error_code |= MGRS_STRING_ERROR;
		}
		
		j = i;
//		while (Character.isDigit(mgrs.charAt(i))) i++;
		i = mgrs.length();
		num_digits = i - j;
		
		if ((num_digits <= 10) && (num_digits%2 == 0)){
			int n;
			//char east_string[6];
			//char north_string[6];
			String east_string = null;
			String north_string = null;
			long east;
			long north;
			double multiplier;
			/* get easting & northing */
			n = num_digits/2;
			this.in_precision = n;
			
			if (n > 0){
				//strncpy (east_string, MGRS+j, n);
				//east_string[n] = 0;
				//sscanf (east_string, "%ld", &east);
				east_string = mgrs.substring(j,j+n);
				east = Long.parseLong(east_string);
				
				//strncpy (north_string, MGRS+j+n, n);
				//north_string[n] = 0;
				//sscanf (north_string, "%ld", &north);
				north_string = mgrs.substring(j+n,j+n+n);
				north = Long.parseLong(north_string);
				
				multiplier = Math.pow(10.0, 5 - n);
				easting = east * multiplier;
				northing = north * multiplier;
			}
		    else{
		    	easting = 0.0;
		    	northing = 0.0;
		    }
		}
		else{
			//error_code |= MGRS_STRING_ERROR;
		}
	}
	
	public static boolean checkZone(String mgrs)
	{
		boolean zone_exists = false;
		
		int i = 0;
		int j = 0;
		int num_digits = 0;
		
		while (mgrs.charAt(i) == ' ') i++;
		
		j = i;
		while (Character.isDigit(mgrs.charAt(i))) i++;
		num_digits = i - j;
		if (num_digits <= 2){
			if (num_digits > 0){
				zone_exists = true;
			}
		    else{
		    	zone_exists = false;
		    }
		}
		
		return zone_exists;
	}
	
	
	
	
	
	///////////////////////////////////////
	// lon,lat ===> MGRS
	///////////////////////////////////////
	
	final int LETTER_A =  0;   /* ARRAY INDEX FOR LETTER A               */
	final int LETTER_B =  1;   /* ARRAY INDEX FOR LETTER B               */
	final int LETTER_C =  2;   /* ARRAY INDEX FOR LETTER C               */
	final int LETTER_D =  3;   /* ARRAY INDEX FOR LETTER D               */
	final int LETTER_E =  4;   /* ARRAY INDEX FOR LETTER E               */
	final int LETTER_F =  5;   /* ARRAY INDEX FOR LETTER F               */
	final int LETTER_G =  6;   /* ARRAY INDEX FOR LETTER G               */
	final int LETTER_H =  7;   /* ARRAY INDEX FOR LETTER H               */
	final int LETTER_I =  8;   /* ARRAY INDEX FOR LETTER I               */
	final int LETTER_J =  9;   /* ARRAY INDEX FOR LETTER J               */
	final int LETTER_K = 10;   /* ARRAY INDEX FOR LETTER K               */
	final int LETTER_L = 11;   /* ARRAY INDEX FOR LETTER L               */
	final int LETTER_M = 12;   /* ARRAY INDEX FOR LETTER M               */
	final int LETTER_N = 13;   /* ARRAY INDEX FOR LETTER N               */
	final int LETTER_O = 14;   /* ARRAY INDEX FOR LETTER O               */
	final int LETTER_P = 15;   /* ARRAY INDEX FOR LETTER P               */
	final int LETTER_Q = 16;   /* ARRAY INDEX FOR LETTER Q               */
	final int LETTER_R = 17;   /* ARRAY INDEX FOR LETTER R               */
	final int LETTER_S = 18;   /* ARRAY INDEX FOR LETTER S               */
	final int LETTER_T = 19;   /* ARRAY INDEX FOR LETTER T               */
	final int LETTER_U = 20;   /* ARRAY INDEX FOR LETTER U               */
	final int LETTER_V = 21;   /* ARRAY INDEX FOR LETTER V               */
	final int LETTER_W = 22;   /* ARRAY INDEX FOR LETTER W               */
	final int LETTER_X = 23;   /* ARRAY INDEX FOR LETTER X               */
	final int LETTER_Y = 24;   /* ARRAY INDEX FOR LETTER Y               */
	final int LETTER_Z = 25;   /* ARRAY INDEX FOR LETTER Z               */

	static double MGRS_a = 6378137.0; /* Semi-major axis of ellipsoid in meters */
	static double MGRS_f = 1 / 298.257223563; /* Flattening of ellipsoid */

	static double UPS_a = 6378137.0; /* Semi-major axis of ellipsoid in meters */
	static double UPS_f = 1 / 298.257223563; /* Flattening of ellipsoid */
	
	static double PI = 3.14159265358979323e0;
	static double PI_OVER_2 = (PI / 2.0);
	static double PI_Over_4 = (PI / 4.0);
	static double TWO_PI = (2.0 * PI);
	static double MAX_ORIGIN_LAT = ((81.114528 * PI) / 180.0);
	static double UPS_Origin_Latitude = MAX_ORIGIN_LAT;
	static double UPS_Origin_Longitude = 0.0;
	static double UPS_False_Easting = 2000000;
	static double UPS_False_Northing = 2000000;
	
	static double Polar_a = 6378137.0;
	static double Polar_f = 1 / 298.257223563; /* Flattening of ellipsoid */
	static double two_Polar_a = 12756274.0; /* 2.0 * Polar_a */

	static double Southern_Hemisphere = 0;                /* Flag variable */
	static double Polar_Origin_Lat = ((PI * 90) / 180);   /* Latitude of origin in radians */
	static double Polar_Origin_Long = 0.0;                /* Longitude of origin in radians */
	static double Polar_False_Easting = 0.0;              /* False easting in meters */
	static double Polar_False_Northing = 0.0;             /* False northing in meters */
	static double Polar_a_mc = 6378137.0;                 /* Polar_a * mc */
	
	static double es = 0.08181919084262188000;            /* Eccentricity of ellipsoid    */
	static double es_OVER_2 = .040909595421311;           /* es / 2.0 */
	
	static double tc = 1.0;
	static double e4 = 1.0033565552493;
	
	static double Polar_Delta_Easting = 12713601.0;
	static double Polar_Delta_Northing = 12713601.0;
	
	static int MGRS_LETTERS = 3;  /* NUMBER OF LETTERS IN MGRS              */
	static double TWOMIL = 2000000.e0;    /* TWO MILLION                           */
	static double ONEHT  = 100000.e0;    /* ONE HUNDRED THOUSAND                  */
	
	
	
	public static Hashtable<String, Geometry> getPolygons(Vector<String> vecMgrs, int precision, int dstEpsg)
	{
		Hashtable<String, Geometry> hashPolygon = new  Hashtable<String, Geometry>();
		 
		Hashtable<String, Point> hashPoint = new Hashtable<String,Point>();
		for(String mgrs : vecMgrs){
			int utmEpsg = getUtmEpsg(mgrs);
			
			double[] latlon = MgrsUtil.toLatLon(mgrs);
			Point point = null;
			try {
				// to UTM
				point = GeometryUtils.getTransformPoint(latlon[1], latlon[0], 4326, utmEpsg);
				hashPoint.put(mgrs, point);
			}catch (Exception e) { e.printStackTrace(); }
		}
		
		GeometryFactory factory = JTSFactoryFinder.getGeometryFactory(null);
		for(String mgrs : hashPoint.keySet() ){
			Point point = hashPoint.get(mgrs);
			
			//メッシュ作成
			//矩形の角に近いMGRSコード(xxxxx9999999999,)を生成し、その緯度経度から不足している1mを加える。
			if(precision >= 0){
				//mgrsコードを9で埋める
				String mgrs1 = mgrs.substring(0,5)
						+ org.apache.commons.lang3.StringUtils.rightPad(mgrs.substring(5,5+precision),5,"0")
						+ org.apache.commons.lang3.StringUtils.rightPad(mgrs.substring(5+precision,5+precision*2),5,"9");
				
				String mgrs2 = mgrs.substring(0,5)
						+ org.apache.commons.lang3.StringUtils.rightPad(mgrs.substring(5,5+precision),5,"9")
						+ org.apache.commons.lang3.StringUtils.rightPad(mgrs.substring(5+precision,5+precision*2),5,"9");
				
				String mgrs3 = mgrs.substring(0,5)
						+ org.apache.commons.lang3.StringUtils.rightPad(mgrs.substring(5,5+precision),5,"9")
						+ org.apache.commons.lang3.StringUtils.rightPad(mgrs.substring(5+precision,5+precision*2),5,"0");
				
				double[] latlon1 = MgrsUtil.toLatLon(mgrs1);	//4326
				double[] latlon2 = MgrsUtil.toLatLon(mgrs2);	//4326
				double[] latlon3 = MgrsUtil.toLatLon(mgrs3);	//4326
				
				Vector<Point> vecPoint = new Vector<Point>();
				Point[] points = new Point[4];
				try {
					double unit = 1.0d;
					int utmEpsg = getUtmEpsg(mgrs);
					
					points[0] = GeometryUtils.getTransformPoint(point.getX(), point.getY(), utmEpsg, dstEpsg);
					points[1] = GeometryUtils.getTransformPoint(latlon1[1], latlon1[0], 4326, utmEpsg);
					points[1] = GeometryUtils.getTransformPoint(points[1].getX(), points[1].getY()+unit, utmEpsg, dstEpsg);
					points[2] = GeometryUtils.getTransformPoint(latlon2[1], latlon2[0], 4326, utmEpsg);
					points[2] = GeometryUtils.getTransformPoint(points[2].getX()+unit, points[2].getY()+unit, utmEpsg, dstEpsg);
					points[3] = GeometryUtils.getTransformPoint(latlon3[1], latlon3[0], 4326, utmEpsg);
					points[3] = GeometryUtils.getTransformPoint(points[3].getX()+unit, points[3].getY(), utmEpsg, dstEpsg);
					
					for(Point p : points) vecPoint.add(p);
				}
				catch (Exception e) {
					e.printStackTrace();
				}
				
				//凸包(convex hull)
				Geometry geom = GeometryCombiner.combine(vecPoint).convexHull();
				hashPolygon.put(mgrs, geom);
			}
		}
		
		return hashPolygon;
	}
	
	
	public static Polygon getPolygon(String mgrs)
	{
		int precision = 0;
		Pattern p = Pattern.compile("([0-9]+)([A-Z]+)([0-9]*)");		
		Matcher m = p.matcher(mgrs);
		if(m.find()){
			precision = m.group(3).length() / 2;
		}
		return MgrsUtil.getPolygon(mgrs,precision,4326);
	}
	
	public static Polygon getPolygon(String mgrs, int precision, int dstEpsg)
	{
		double[] latlon = MgrsUtil.toLatLon(mgrs);
		int utmEpsg = MgrsUtil.getUtmEpsg(mgrs);
		
		//グリッド単位(メートル)
		double unit = Math.pow(10, 5-precision);
		
		double x1 = 0;
		double y1 = 0;
		double x2 = 0;
		double y2 = 0;
		try {
			GeometryFactory factory = new GeometryFactory();
			// 基準点(UTM)
			Point utmPoint1 = GeometryUtils.getTransformPoint(latlon[1], latlon[0], 4326, utmEpsg);
			// 対角の点(UTM)
			Point utmPoint2 = factory.createPoint(new Coordinate(utmPoint1.getX()+unit, utmPoint1.getY()+unit));
			//地図の座標系へ変換
			Point p1 = GeometryUtils.getTransformPoint(latlon[1], latlon[0], 4326, dstEpsg);
			Point p2 = GeometryUtils.getTransformPoint(utmPoint2.getX(), utmPoint2.getY(), utmEpsg, dstEpsg);
			//logger.debug("p1:"+p1);
			//logger.debug("p2:"+p2);
			
			x1 = p1.getX();
			y1 = p1.getY();
			x2 = p2.getX();
			y2 = p2.getY();
		}
		catch (Exception e) {
			e.printStackTrace();
		}

		GeometryFactory geometryFactory = JTSFactoryFinder.getGeometryFactory(null);
		Coordinate[] coords = new Coordinate[] {new Coordinate(x1, y1), new Coordinate(x2, y1), new Coordinate(x2, y2), new Coordinate(x1, y2), new Coordinate(x1, y1) };
		LinearRing ring = geometryFactory.createLinearRing( coords );
		Polygon polygon = geometryFactory.createPolygon(ring, null);
		
		return polygon;
	}
	
	/**
	 * bbox内に含まれるMGRSコードを取得する
	 * 
	 * @param bbox
	 * @param precision
	 * @return
	 * @throws Exception 
	 */
	public static Vector<String> getMGRSs(double[] bbox, int precision)
	{
		Vector<String> vecMgrsCode = new Vector<String>();
		if(precision < 0) return vecMgrsCode;
		
		//座標からSRIDを取得
		int utmEpsg = MgrsUtil.getUtmEpsg(bbox[0], bbox[1], 3857);
		if(utmEpsg < 0) return null;
		
		// to UTM
		Point p1 = null;
		Point p2 = null;
		try {
			p1 = GeometryUtils.getTransformPoint(bbox[0],bbox[1],3857,utmEpsg);
			p2 = GeometryUtils.getTransformPoint(bbox[2],bbox[3],3857,utmEpsg);
		}
		catch (Exception e1) {
			e1.printStackTrace();
			return null;
		}
		
		double minLon = (p1.getX() < p2.getX()) ? p1.getX() : p2.getX();
		double maxLon = (p1.getX() > p2.getX()) ? p1.getX() : p2.getX();
		double minLat = (p1.getY() < p2.getY()) ? p1.getY() : p2.getY();
		double maxLat = (p1.getY() > p2.getY()) ? p1.getY() : p2.getY();
		
		//MGRSコードの凡そのグリッド間隔(メートル)
		double gInterval = Math.pow(10, 5-precision);
		//MGRSコードを検索する間隔(メートル)
		//※この間隔が短いと検索に時間がかかり、長いと検索するMGRSコードに抜けが出るため、適当な数値で割ったものを使う。
		double sInterval = gInterval/10;
		
		//余分に検索する
		minLon = minLon - gInterval;
		minLat = minLat - gInterval;
		maxLon = maxLon + gInterval;
		maxLat = maxLat + gInterval;
		
		try{
			String mgrs = null;
			//
			for(double lon=minLon; lon<maxLon;){
				for(double lat=minLat; lat<maxLat;){
					//UTM ==> WGS84
					Point p = GeometryUtils.getTransformPoint(lon,lat,utmEpsg,4326);
					
					//MGRSコード取得
					if(precision == 0){
						mgrs = MgrsUtil.toMGRS(p.getY(), p.getX(), 1);
						mgrs = mgrs.substring(0,5);
					}
					else{
						mgrs = MgrsUtil.toMGRS(p.getY(), p.getX(), precision);
					}
					
					if( mgrs != null && !vecMgrsCode.contains(mgrs) ){
						vecMgrsCode.add(mgrs);
					}
					lat = lat + sInterval;
				}
				lon = lon + sInterval;
			}
		}
		catch(Exception e){
			e.printStackTrace();
			logger.error(e);
		}
		
		return vecMgrsCode;
	}
	
	//
	protected static int[] parseEastingAndNorthing(String mgrs)
	{
		if(mgrs == null) return null;
		if(mgrs.length() < 7) return null;
		
		String eastingAndNorthingStr = mgrs.substring(5);
		if(eastingAndNorthingStr.length() % 2 != 0) return null;
		
		String eastingStr = eastingAndNorthingStr.substring(0,eastingAndNorthingStr.length()/2);
		String northingStr = eastingAndNorthingStr.substring(eastingAndNorthingStr.length()/2);
		
		int[] eastingAndNorthing = new int[2];
		try{
			eastingAndNorthing[0] = Integer.parseInt(eastingStr);
			eastingAndNorthing[1] = Integer.parseInt(northingStr);
		}
		catch(Exception e){
			e.printStackTrace();
		}
		
		return eastingAndNorthing;
	}
	
	public static String toMGRS(double latitude, double longitude)
	{
		return MgrsUtil.toMGRS(latitude,longitude,/*precision*/ 5);
	}
	
	public static String toMGRS(double latitude, double longitude, int precision)
	{
		MgrsUtil mgrsUtil = new MgrsUtil();
		
		//degree ==> radian
		double lat = latitude * Math.PI / 180.0;
		double lon = longitude * Math.PI / 180.0;
		
		return mgrsUtil.convertGeodeticToMGRS(lat, lon, precision);
	}
	
	public String convertGeodeticToMGRS(double latitude, double longitude, long precision)
	{
		setUTMParameters(MGRS_a, MGRS_f, 0);
		convertGeodeticToUTM(latitude, longitude /*, zone, hemisphere, easting, northing*/);
		return UTM_To_MGRS (zone, hemisphere, longitude, latitude, /*easting, northing,*/ precision);
	}
	
	
	final double DEG_TO_RAD = 0.017453292519943295; /* PI/180                      */
	final double RAD_TO_DEG = 57.29577951308232087; /* 180/PI                      */
	
	final long	MGRS_NO_ERROR = 0x0000;
	
	
	private String UTM_To_MGRS (long zone, String hemisphere, double longitude, double latitude, /**double easting, double northing,*/ long precision)
	{
		
		String ret = null;
		
		double pattern_offset;      /* Northing offset for 3rd letter               */
		double grid_easting;        /* Easting used to derive 2nd letter of MGRS   */
		double grid_northing;       /* Northing used to derive 3rd letter of MGRS  */
		long ltr2_low_value;        /* 2nd letter range - low number               */
		long ltr2_high_value;       /* 2nd letter range - high number              */
		int[] letters = new int[3];  /* Number location of 3 letters in alphabet    */
		double divisor;
		double rounded_easting;
		long temp_error_code = MGRS_NO_ERROR;
		long error_code = MGRS_NO_ERROR;
		
		
		divisor = Math.pow(10.0, (5 - precision));
		rounded_easting = Round_MGRS(easting/divisor) * divisor;

		/* Special check for rounding to (truncated) eastern edge of zone 31V */
		if ((zone == 31) && (((latitude >= 56.0 * DEG_TO_RAD) && (latitude < 64.0 * DEG_TO_RAD)) && ((longitude >= 3.0 * DEG_TO_RAD) || (rounded_easting >= 500000.0))))
		{ /* Reconvert to UTM zone 32 */
			setUTMParameters(MGRS_a, MGRS_f, 32);
			convertGeodeticToUTM(latitude, longitude);
	    
			/* Round easting value using new easting */
			easting = Round_MGRS (easting/divisor) * divisor;
		}
		else{
			easting = rounded_easting;
		}

		/* Round northing values */
		northing = Round_MGRS (northing/divisor) * divisor;

		if( latitude <= 0.0 && northing == 1.0e7)
		{
			latitude = 0.0;
			northing = 0.0;
		}
	  
	  
		double[] values = new double[3];
		getGridValues(zone, values);
		ltr2_low_value = (long)values[0];
		ltr2_high_value= (long)values[1];
		pattern_offset = values[2];
	  
		letters[0] = getLatitudeLetter(latitude);
	  
		if (error_code == MGRS_NO_ERROR)
		{
			grid_northing = northing;

			while (grid_northing >= TWOMIL)
			{
				grid_northing = grid_northing - TWOMIL; 
			}
			grid_northing = grid_northing + pattern_offset;
			if(grid_northing >= TWOMIL)
				grid_northing = grid_northing - TWOMIL;

			letters[2] = (int)(grid_northing / ONEHT); 
			if (letters[2] > LETTER_H)
				letters[2] = letters[2] + 1;

			if (letters[2] > LETTER_N)
				letters[2] = letters[2] + 1;

			grid_easting = easting;
			if (((letters[0] == LETTER_V) && (zone == 31)) && (grid_easting == 500000.0))
				grid_easting = grid_easting - 1.0; /* SUBTRACT 1 METER */

			letters[1] = (int)ltr2_low_value + ((int)(grid_easting / ONEHT) -1); 
			if ((ltr2_low_value == LETTER_J) && (letters[1] > LETTER_N))
				letters[1] = letters[1] + 1;
			
			
			try{
				ret = makeMGRSString(zone, letters, grid_easting, northing, precision);
			}
			catch(Exception e){
				e.printStackTrace();
				logger.error(e);
			}
		}
		return ret;
	}
	
	
	private String makeMGRSString(long zone, int[] letters, double easting, double northing, long precision) throws Exception
	{
		StringBuffer mgrs = new StringBuffer();
		double divisor;
		long east;
		long north;
		String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
		long error_code = MGRS_NO_ERROR;

		if (zone > 0){
			//i = sprintf (MGRS+i,"%2.2ld",zone);
			mgrs.append( String.format("%02d", zone) );
		}
		else{
			//strncpy(MGRS, "  ", 2);  // 2 spaces
			mgrs.append("  ");
		}
		
		for (int j=0;j<3;j++){
		    mgrs.append( alphabet.charAt(letters[j]) );
		}
		
		if(precision > 0){
			
			divisor = Math.pow(10.0, (5 - precision));
		
			//easting = fmod (easting, 100000.0);
			easting = easting % 100000.0;
		
			if (easting >= 99999.5)
				easting = 99999.0;
			east = (long)(easting/divisor);
		
			//i += sprintf (MGRS+i, "%*.*ld", precision, precision, east);
			mgrs.append( String.format("%0"+precision+"d",east) );
		
			//northing = fmod (northing, 100000.0);
			northing = northing % 100000.0;
		
			if (northing >= 99999.5)
				northing = 99999.0;
			north = (long)(northing/divisor);
		
			//i += sprintf (MGRS+i, "%*.*ld", precision, precision, north);
			mgrs.append( String.format("%0"+precision+"d",north) );
		}
		
		return mgrs.toString();
	}
	
	private int getLatitudeLetter(double latitude)
	{
		int letter = -1;
		double temp = 0.0;
		long error_code = MGRS_NO_ERROR;
		double lat_deg = latitude * RAD_TO_DEG;
		
		if (lat_deg >= 72 && lat_deg < 84.5){
			letter = LETTER_X;
		}
		else if (lat_deg > -80.5 && lat_deg < 72)
		{
			temp = ((latitude + (80.0 * DEG_TO_RAD)) / (8.0 * DEG_TO_RAD)) + 1.0e-12;
			letter = Latitude_Band_Table[(int)temp].letter;
		}
		
		return letter;
	}
	
	
	private void getGridValues (long zone, double[] values /**long* ltr2_low_value, long* ltr2_high_value, double *pattern_offset*/)
	{
		final String CLARKE_1866 = "CC";
		final String CLARKE_1880 = "CD";
		final String BESSEL_1841 = "BR";
		final String BESSEL_1841_NAMIBIA = "BN";
		
		long set_number;    /* Set number (1-6) based on UTM zone number */
		boolean aa_pattern;    /* Pattern based on ellipsoid code */
		
		set_number = zone % 6;
		
		if (set_number == 0) set_number = 6;
		
		if ( MGRS_Ellipsoid_Code.equals(CLARKE_1866) || MGRS_Ellipsoid_Code.equals(CLARKE_1880) || 
			MGRS_Ellipsoid_Code.equals(BESSEL_1841) || MGRS_Ellipsoid_Code.equals(BESSEL_1841_NAMIBIA)){
			  aa_pattern = false;
		}
		else{
			aa_pattern = true;
		}
		  
		if ((set_number == 1) || (set_number == 4)){
			values[0] = LETTER_A;
			values[1] = LETTER_H;
		}
		else if ((set_number == 2) || (set_number == 5)){
			values[0] = LETTER_J;
			values[1] = LETTER_R;
		}
		else if ((set_number == 3) || (set_number == 6)){
			  values[0] = LETTER_S;
			  values[1] = LETTER_Z;
		}

		/* False northing at A for second letter of grid square */
		if (aa_pattern){
			if ((set_number % 2) ==  0){
		    	values[2] = 500000.0;
			}
			else{
		    	values[2] = 0.0;
			}
		}
		else{
			if ((set_number % 2) == 0){
				values[2] =  1500000.0;
		    }
		    else{
		    	values[2] = 1000000.00;
		    }
		}
	}
	
	private long Round_MGRS (double value)
	{
		double ivalue;
		long ival;
		
		//double fraction = modf (value, &ivalue);
		ivalue = Math.floor(value);
		double fraction = (value - ivalue);
		
		ival = (long)(ivalue);
		if ((fraction > 0.5) || ((fraction == 0.5) && (ival%2 == 1))){
			ival++;
		}
		return (ival);
	}

	private double UTM_a = 6378137.0;         /* Semi-major axis of ellipsoid in meters  */
	private double UTM_f = 1 / 298.257223563; /* Flattening of ellipsoid                 */
	private long   UTM_Override = 0;          /* Zone override flag                      */
	
	//
	private void setUTMParameters(double a, double f, long override)
	{
		//double inv_f = 1 / f;
	    UTM_a = a;
	    UTM_f = f;
	    UTM_Override = override;
	}
	
	
	final long UTM_NO_ERROR = 0x0000;
	final long UTM_LAT_ERROR = 0x0001;
	final long UTM_LON_ERROR = 0x0002;
	final long UTM_ZONE_OVERRIDE_ERROR = 0x0040;
	
	private void convertGeodeticToUTM (double latitude, double longitude/**, long zone, String hemisphere, double easting, double northing*/)
	{
		final double MIN_LAT = ( (-80.5 * PI) / 180.0 );
		final double MAX_LAT = ( (84.5 * PI) / 180.0 );
		
		  long Lat_Degrees;
		  long Long_Degrees;
		  long temp_zone;
		  long Error_Code = UTM_NO_ERROR;
		  double Origin_Latitude = 0;
		  double Central_Meridian = 0;
		  double False_Easting = 500000;
		  double False_Northing = 0;
		  double Scale = 0.9996;
		  
		  if ((latitude < MIN_LAT) || (latitude > MAX_LAT))
		  { /* Latitude out of range */
		    Error_Code |= UTM_LAT_ERROR;
		  }
		  if ((longitude < -PI) || (longitude > (2*PI)))
		  { /* Longitude out of range */
		    Error_Code |= UTM_LON_ERROR;
		  }
		  if (Error_Code == UTM_NO_ERROR)
		  { /* no errors */
		    if((latitude > -1.0e-9) && (latitude < 0))
		      latitude = 0.0;
		    if (longitude < 0)
		      longitude += (2*PI) + 1.0e-10;

	      
		    Lat_Degrees = (long)(latitude * 180.0 / PI);
		    Long_Degrees = (long)(longitude * 180.0 / PI);

		    if (longitude < PI)
		      temp_zone = (long)(31 + ((longitude * 180.0 / PI) / 6.0));
		    else
		      temp_zone = (long)(((longitude * 180.0 / PI) / 6.0) - 29);

		    if (temp_zone > 60)
		      temp_zone = 1;
		    /* UTM special cases */
		    if ((Lat_Degrees > 55) && (Lat_Degrees < 64) && (Long_Degrees > -1)
		        && (Long_Degrees < 3))
		      temp_zone = 31;
		    if ((Lat_Degrees > 55) && (Lat_Degrees < 64) && (Long_Degrees > 2)
		        && (Long_Degrees < 12))
		      temp_zone = 32;
		    if ((Lat_Degrees > 71) && (Long_Degrees > -1) && (Long_Degrees < 9))
		      temp_zone = 31;
		    if ((Lat_Degrees > 71) && (Long_Degrees > 8) && (Long_Degrees < 21))
		      temp_zone = 33;
		    if ((Lat_Degrees > 71) && (Long_Degrees > 20) && (Long_Degrees < 33))
		      temp_zone = 35;
		    if ((Lat_Degrees > 71) && (Long_Degrees > 32) && (Long_Degrees < 42))
		      temp_zone = 37;

		    if (UTM_Override > 0)
		    {
		      if ((temp_zone == 1) && (UTM_Override == 60))
		        temp_zone = UTM_Override;
		      else if ((temp_zone == 60) && (UTM_Override == 1))
		        temp_zone = UTM_Override;
		      else if ((Lat_Degrees > 71) && (Long_Degrees > -1) && (Long_Degrees < 42))
		      {
		        if (((temp_zone-2) <= UTM_Override) && (UTM_Override <= (temp_zone+2)))
		          temp_zone = UTM_Override;
		        else
		          Error_Code = UTM_ZONE_OVERRIDE_ERROR;
		      }
		      else if (((temp_zone-1) <= UTM_Override) && (UTM_Override <= (temp_zone+1)))
		        temp_zone = UTM_Override;
		      else
		        Error_Code = UTM_ZONE_OVERRIDE_ERROR;
		    }
		    if (Error_Code == UTM_NO_ERROR)
		    {
		      if (temp_zone >= 31)
		        Central_Meridian = (6 * temp_zone - 183) * PI / 180.0;
		      else
		        Central_Meridian = (6 * temp_zone + 177) * PI / 180.0;
		      zone = temp_zone;
		      if (latitude < 0)
		      {
		        False_Northing = 10000000;
		        hemisphere = "S";
		      }
		      else{
		        hemisphere = "N";
		      }
		      
		      setTransverseMercatorParameters(UTM_a, UTM_f, Origin_Latitude, Central_Meridian, False_Easting, False_Northing, Scale);
		      
		      
		      double[] eastingAndNorthing = new double[2];
		      
		      //Convert_Geodetic_To_Transverse_Mercator(latitude, longitude, easting, northing);
		      convertGeodeticToTransverseMercator(latitude, longitude, eastingAndNorthing);
		      easting = eastingAndNorthing[0];
		      northing = eastingAndNorthing[1];
			}
		}
	}
	
	
	
	
	public void setTransverseMercatorParameters(double a, double f, double Origin_Latitude, double Central_Meridian, double False_Easting, double False_Northing, double Scale_Factor)
	{
		final double MAX_LAT = ((PI * 89.99)/180.0);
		
		  double tn;        /* True Meridianal distance constant  */
		  double tn2;
		  double tn3;
		  double tn4;
		  double tn5;
		  double dummy_northing = 0;
		  double TranMerc_b; /* Semi-minor axis of ellipsoid, in meters */
		  double inv_f = 1 / f;
		  long Error_Code = TRANMERC_NO_ERROR;

		  if (a <= 0.0)
		  { /* Semi-major axis must be greater than zero */
		    Error_Code |= TRANMERC_A_ERROR;
		  }
		  if ((inv_f < 250) || (inv_f > 350))
		  { /* Inverse flattening must be between 250 and 350 */
		    Error_Code |= TRANMERC_INV_F_ERROR;
		  }
		  if ((Origin_Latitude < -PI_OVER_2) || (Origin_Latitude > PI_OVER_2))
		  { /* origin latitude out of range */
		    Error_Code |= TRANMERC_ORIGIN_LAT_ERROR;
		  }
		  if ((Central_Meridian < -PI) || (Central_Meridian > (2*PI)))
		  { /* origin longitude out of range */
		    Error_Code |= TRANMERC_CENT_MER_ERROR;
		  }
		  if ((Scale_Factor < MIN_SCALE_FACTOR) || (Scale_Factor > MAX_SCALE_FACTOR))
		  {
		    Error_Code |= TRANMERC_SCALE_FACTOR_ERROR;
		  }
		  if (Error_Code == TRANMERC_NO_ERROR)
		  { /* no errors */
		    TranMerc_a = a;
		    TranMerc_f = f;
		    TranMerc_Origin_Lat = Origin_Latitude;
		    if (Central_Meridian > PI)
		      Central_Meridian -= (2*PI);
		    TranMerc_Origin_Long = Central_Meridian;
		    TranMerc_False_Northing = False_Northing;
		    TranMerc_False_Easting = False_Easting; 
		    TranMerc_Scale_Factor = Scale_Factor;

		    /* Eccentricity Squared */
		    TranMerc_es = 2 * TranMerc_f - TranMerc_f * TranMerc_f;
		    /* Second Eccentricity Squared */
		    TranMerc_ebs = (1 / (1 - TranMerc_es)) - 1;

		    TranMerc_b = TranMerc_a * (1 - TranMerc_f);    
		    /*True meridianal constants  */
		    tn = (TranMerc_a - TranMerc_b) / (TranMerc_a + TranMerc_b);
		    tn2 = tn * tn;
		    tn3 = tn2 * tn;
		    tn4 = tn3 * tn;
		    tn5 = tn4 * tn;

		    TranMerc_ap = TranMerc_a * (1.e0 - tn + 5.e0 * (tn2 - tn3)/4.e0
		                                + 81.e0 * (tn4 - tn5)/64.e0 );
		    TranMerc_bp = 3.e0 * TranMerc_a * (tn - tn2 + 7.e0 * (tn3 - tn4)
		                                       /8.e0 + 55.e0 * tn5/64.e0 )/2.e0;
		    TranMerc_cp = 15.e0 * TranMerc_a * (tn2 - tn3 + 3.e0 * (tn4 - tn5 )/4.e0) /16.0;
		    TranMerc_dp = 35.e0 * TranMerc_a * (tn3 - tn4 + 11.e0 * tn5 / 16.e0) / 48.e0;
		    TranMerc_ep = 315.e0 * TranMerc_a * (tn4 - tn5) / 512.e0;
		    

		    //double[] eastingAndNorthing = new double[]{TranMerc_Delta_Easting,TranMerc_Delta_Northing};
		    double[] eastingAndNorthing = new double[2];
		    
		    //Convert_Geodetic_To_Transverse_Mercator(MAX_LAT, MAX_DELTA_LONG + Central_Meridian, TranMerc_Delta_Easting,TranMerc_Delta_Northing );
		    convertGeodeticToTransverseMercator(MAX_LAT, MAX_DELTA_LONG + Central_Meridian, eastingAndNorthing );
		    TranMerc_Delta_Easting = eastingAndNorthing[0];
		    TranMerc_Delta_Northing = eastingAndNorthing[1];
		    
		    eastingAndNorthing = new double[]{TranMerc_Delta_Easting,dummy_northing};
		    //Convert_Geodetic_To_Transverse_Mercator(0, MAX_DELTA_LONG + Central_Meridian, TranMerc_Delta_Easting, dummy_northing);
		    convertGeodeticToTransverseMercator(0, MAX_DELTA_LONG + Central_Meridian, eastingAndNorthing);
		    TranMerc_Delta_Easting = eastingAndNorthing[0];
		    dummy_northing = eastingAndNorthing[1];
		    
		    TranMerc_Delta_Northing++;
		    TranMerc_Delta_Easting++;
		}
		
	}
	
	public void convertGeodeticToTransverseMercator(double latitude, double longitude, double[] eastingAndNorthing)
	{
		final double MAX_LAT = ((PI * 89.99)/180.0);
		
		  double c;       /* Cosine of latitude                          */
		  double c2;
		  double c3;
		  double c5;
		  double c7;
		  double dlam;    /* Delta longitude - Difference in Longitude       */
		  double eta;     /* constant - TranMerc_ebs *c *c                   */
		  double eta2;
		  double eta3;
		  double eta4;
		  double s;       /* Sine of latitude                        */
		  double sn;      /* Radius of curvature in the prime vertical       */
		  double t;       /* Tangent of latitude                             */
		  double tan2;
		  double tan3;
		  double tan4;
		  double tan5;
		  double tan6;
		  double t1;      /* Term in coordinate conversion formula - GP to Y */
		  double t2;      /* Term in coordinate conversion formula - GP to Y */
		  double t3;      /* Term in coordinate conversion formula - GP to Y */
		  double t4;      /* Term in coordinate conversion formula - GP to Y */
		  double t5;      /* Term in coordinate conversion formula - GP to Y */
		  double t6;      /* Term in coordinate conversion formula - GP to Y */
		  double t7;      /* Term in coordinate conversion formula - GP to Y */
		  double t8;      /* Term in coordinate conversion formula - GP to Y */
		  double t9;      /* Term in coordinate conversion formula - GP to Y */
		  double tmd;     /* True Meridional distance                        */
		  double tmdo;    /* True Meridional distance for latitude of origin */
		  long    Error_Code = TRANMERC_NO_ERROR;
		  double temp_Origin;
		  double temp_Long;

		  if ((latitude < -MAX_LAT) || (latitude > MAX_LAT))
		  {  /* Latitude out of range */
		    Error_Code|= TRANMERC_LAT_ERROR;
		  }
		  if (longitude > PI)
		    longitude -= (2 * PI);
		  if ((longitude < (TranMerc_Origin_Long - MAX_DELTA_LONG))
		      || (longitude > (TranMerc_Origin_Long + MAX_DELTA_LONG)))
		  {
		    if (longitude < 0)
		      temp_Long = longitude + 2 * PI;
		    else
		      temp_Long = longitude;
		    if (TranMerc_Origin_Long < 0)
		      temp_Origin = TranMerc_Origin_Long + 2 * PI;
		    else
		      temp_Origin = TranMerc_Origin_Long;
		    if ((temp_Long < (temp_Origin - MAX_DELTA_LONG))
		        || (temp_Long > (temp_Origin + MAX_DELTA_LONG)))
		      Error_Code|= TRANMERC_LON_ERROR;
		  }
		  if (Error_Code == TRANMERC_NO_ERROR)
		  { /* no errors */

		    /* 
		     *  Delta Longitude
		     */
		    dlam = longitude - TranMerc_Origin_Long;

		    //if (fabs(dlam) > (9.0 * PI / 180))
		    if (Math.abs(dlam) > (9.0 * PI / 180))
		    { /* Distortion will result if Longitude is more than 9 degrees from the Central Meridian */
		      Error_Code |= TRANMERC_LON_WARNING;
		    }

		    if (dlam > PI)
		      dlam -= (2 * PI);
		    if (dlam < -PI)
		      dlam += (2 * PI);
		    //if (fabs(dlam) < 2.e-10)
		    if (Math.abs(dlam) < 2.e-10)
		      dlam = 0.0;

		    s = Math.sin(latitude);
		    c = Math.cos(latitude);
		    c2 = c * c;
		    c3 = c2 * c;
		    c5 = c3 * c2;
		    c7 = c5 * c2;
		    t = Math.tan(latitude);
		    tan2 = t * t;
		    tan3 = tan2 * t;
		    tan4 = tan3 * t;
		    tan5 = tan4 * t;
		    tan6 = tan5 * t;
		    eta = TranMerc_ebs * c2;
		    eta2 = eta * eta;
		    eta3 = eta2 * eta;
		    eta4 = eta3 * eta;

		    /* radius of curvature in prime vertical */
		    sn = SPHSN(latitude);

		    /* True Meridianal Distances */
		    tmd = SPHTMD(latitude);

		    /*  Origin  */
		    tmdo = SPHTMD (TranMerc_Origin_Lat);

		    /* northing */
		    t1 = (tmd - tmdo) * TranMerc_Scale_Factor;
		    t2 = sn * s * c * TranMerc_Scale_Factor/ 2.e0;
		    t3 = sn * s * c3 * TranMerc_Scale_Factor * (5.e0 - tan2 + 9.e0 * eta 
		                                                + 4.e0 * eta2) /24.e0; 

		    t4 = sn * s * c5 * TranMerc_Scale_Factor * (61.e0 - 58.e0 * tan2
		                                                + tan4 + 270.e0 * eta - 330.e0 * tan2 * eta + 445.e0 * eta2
		                                                + 324.e0 * eta3 -680.e0 * tan2 * eta2 + 88.e0 * eta4 
		                                                -600.e0 * tan2 * eta3 - 192.e0 * tan2 * eta4) / 720.e0;

		    t5 = sn * s * c7 * TranMerc_Scale_Factor * (1385.e0 - 3111.e0 * 
		                                                tan2 + 543.e0 * tan4 - tan6) / 40320.e0;

		    eastingAndNorthing[1] = TranMerc_False_Northing + t1 + Math.pow(dlam,2.e0) * t2
		                + Math.pow(dlam,4.e0) * t3 + Math.pow(dlam,6.e0) * t4
		                + Math.pow(dlam,8.e0) * t5; 

		    /* Easting */
		    t6 = sn * c * TranMerc_Scale_Factor;
		    t7 = sn * c3 * TranMerc_Scale_Factor * (1.e0 - tan2 + eta ) /6.e0;
		    t8 = sn * c5 * TranMerc_Scale_Factor * (5.e0 - 18.e0 * tan2 + tan4
		                                            + 14.e0 * eta - 58.e0 * tan2 * eta + 13.e0 * eta2 + 4.e0 * eta3 
		                                            - 64.e0 * tan2 * eta2 - 24.e0 * tan2 * eta3 )/ 120.e0;
		    t9 = sn * c7 * TranMerc_Scale_Factor * ( 61.e0 - 479.e0 * tan2
		                                             + 179.e0 * tan4 - tan6 ) /5040.e0;

		    eastingAndNorthing[0] = TranMerc_False_Easting + dlam * t6 + Math.pow(dlam,3.e0) * t7 
		               + Math.pow(dlam,5.e0) * t8 + Math.pow(dlam,7.e0) * t9;
		  }
	}
	
	private double SPHTMD(double Latitude)
	{
		return ((double) (TranMerc_ap * Latitude - TranMerc_bp * Math.sin(2.e0 * Latitude) + TranMerc_cp * Math.sin(4.e0 * Latitude)  - TranMerc_dp * Math.sin(6.e0 * Latitude) + TranMerc_ep * Math.sin(8.e0 * Latitude) ) );
	}
	
	private double SPHSN(double Latitude)
	{
		return ((double) (TranMerc_a / Math.sqrt( 1.e0 - TranMerc_es * Math.pow(Math.sin(Latitude), 2))));
	}

	private double SPHSR(double Latitude)
	{
		return ((double) (TranMerc_a * (1.e0 - TranMerc_es) / Math.pow(DENOM(Latitude), 3)));
	}
	
	private double DENOM(double Latitude)
	{
		return ((double) (Math.sqrt(1.e0 - TranMerc_es * Math.pow(Math.sin(Latitude),2))));
	}
	
	/*
	final UPS_Constant[] UPS_Constant_Table = {
		new UPS_Constant(LETTER_A, LETTER_J, LETTER_Z, LETTER_Z, 800000.0, 800000.0),
		new UPS_Constant(LETTER_B, LETTER_A, LETTER_R, LETTER_Z, 2000000.0, 800000.0),
		new UPS_Constant(LETTER_Y, LETTER_J, LETTER_Z, LETTER_P, 800000.0, 1300000.0),
		new UPS_Constant(LETTER_Z, LETTER_A, LETTER_J, LETTER_P, 2000000.0, 1300000.0)
	};
	*/
	
	/**
	private class UPS_Constant
	{
		private long letter;            // letter representing latitude band
		private long ltr2_low_value;    // 2nd letter range - low number
		private long ltr2_high_value;   // 2nd letter range - high number
		private long ltr3_high_value;   // 3rd letter range - high number (UPS) 
		private double false_easting;   // False easting based on 2nd letter
		private double false_northing;  // False northing based on 3rd letter
		
		public UPS_Constant(long letter,long ltr2_low_value,long ltr2_high_value,long ltr3_high_value,double false_easting,double false_northing)
		{
			this.letter = letter;
			this.ltr2_low_value = ltr2_low_value;
			this.ltr2_high_value = ltr2_high_value;
			this.ltr3_high_value = ltr3_high_value;
			this.false_easting = false_easting;
			this.false_northing = false_northing;
		}
	}
	*/
	
	final Latitude_Band[] Latitude_Band_Table = {
		new Latitude_Band(LETTER_C, 1100000.0, -72.0, -80.5, 0.0),
		new Latitude_Band(LETTER_D, 2000000.0, -64.0, -72.0, 2000000.0),
		new Latitude_Band(LETTER_E, 2800000.0, -56.0, -64.0, 2000000.0),
		new Latitude_Band(LETTER_F, 3700000.0, -48.0, -56.0, 2000000.0),
		new Latitude_Band(LETTER_G, 4600000.0, -40.0, -48.0, 4000000.0),
		new Latitude_Band(LETTER_H, 5500000.0, -32.0, -40.0, 4000000.0),
		new Latitude_Band(LETTER_J, 6400000.0, -24.0, -32.0, 6000000.0),
		new Latitude_Band(LETTER_K, 7300000.0, -16.0, -24.0, 6000000.0),
		new Latitude_Band(LETTER_L, 8200000.0, -8.0, -16.0, 8000000.0),
		new Latitude_Band(LETTER_M, 9100000.0, 0.0, -8.0, 8000000.0),
		new Latitude_Band(LETTER_N, 0.0, 8.0, 0.0, 0.0),
		new Latitude_Band(LETTER_P, 800000.0, 16.0, 8.0, 0.0),
		new Latitude_Band(LETTER_Q, 1700000.0, 24.0, 16.0, 0.0),
		new Latitude_Band(LETTER_R, 2600000.0, 32.0, 24.0, 2000000.0),
		new Latitude_Band(LETTER_S, 3500000.0, 40.0, 32.0, 2000000.0),
		new Latitude_Band(LETTER_T, 4400000.0, 48.0, 40.0, 4000000.0),
		new Latitude_Band(LETTER_U, 5300000.0, 56.0, 48.0, 4000000.0),
		new Latitude_Band(LETTER_V, 6200000.0, 64.0, 56.0, 6000000.0),
		new Latitude_Band(LETTER_W, 7000000.0, 72.0, 64.0, 6000000.0),
		new Latitude_Band(LETTER_X, 7900000.0, 84.5, 72.0, 6000000.0)
	};	
	
	private class Latitude_Band
	{
		private int letter;            /* letter representing latitude band  */
		private double min_northing;    /* minimum northing for latitude band */       
		private double north;           /* upper latitude for latitude band   */
		private double south;           /* lower latitude for latitude band   */
		private double northing_offset; /* latitude band northing offset      */
		
		public Latitude_Band(int letter,double min_northing,double north,double south,double northing_offset)
		{
			this.letter = letter;
			this.min_northing = min_northing;
			this.north = north;
			this.south = south;
			this.northing_offset = northing_offset;
		}
	}
	
	public static void main(String[] args)
	{
		System.setProperty("org.geotools.referencing.forceXY", "true");//これ重要!!
		try {
			//int epsg = MgrsUtil.getUtmEpsg(9705668.1021875,2817774.6103125,900913);
			//System.out.println(epsg);
		}
		catch (Exception e) {
			// TODO 自動生成された catch ブロック
			e.printStackTrace();
		}
	}
}
