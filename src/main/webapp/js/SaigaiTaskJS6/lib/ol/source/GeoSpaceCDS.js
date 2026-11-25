/* Copyright (c) 2009 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, availible at the root
 * application directory.
 */
/** ol.source for GeoSpace-CDS
 * @param opt_options {url: "http.../wmts/", layer:"road"|"aerial"|"satellite", format:"image/png"|"image/jpeg", key:"authorizeKey", maxZoom:19}
 */
ol.source.GeoSpaceCDS = function GeoSpaceCDS(opt_options)
{
	var options = opt_options || {};
	
	options.requestEncoding = "REST";
	options.wrapX = true;
	
	//options.maxZoom is not used in WMTS. MaxZoom controlled by resolutions array length.
	if (!options.maxZoom) options.maxZoom = 19;
	
	//url params
	options.version = "1.0.0";
	options.style = "default";
	if (options.key) options.dimensions = {KEY: options.key};
	options.matrixSet =  "EPSG3857";
	
	var matrixIds = [];
	var resolutions = [];
	for (var z=0; z<=options.maxZoom; z++) {
		matrixIds[z] = z;
		resolutions[z] = 156543.0339 / Math.pow(2, z);
	}
	options.tileGrid = new ol.tilegrid.WMTS({
		origin: [-20037508.34, 20037508.34],
		resolutions: resolutions,
		matrixIds: matrixIds
	});
	
	var ext = "png";
	if (options.format) {
		ext = options.format.replace("image/", "").replace("jpeg", "jpg");
	}
	
	if (options.url.substring(options.url.length-1) != "/") options.url += "/";
	if (options.key) {
		options.url += options.version+"/{layer}/{style}/{KEY}/{tilematrixset}/{TileMatrix}/{TileRow}/{TileCol}."+ext;
	} else {
		options.url += options.version+"/{layer}/{style}/{tilematrixset}/{TileMatrix}/{TileRow}/{TileCol}."+ext;
	}
	
	ol.source.WMTS.call(this, options);
}
ol.inherits(ol.source.GeoSpaceCDS, ol.source.WMTS);