ALTER TABLE geojsonimport_info ADD COLUMN ttid text;
ALTER TABLE geojsonimport_info ADD COLUMN mapid bigint;
ALTER TABLE geojsonimport_info ADD COLUMN geojsonimportinfoid bigint;
ALTER TABLE geojsonimport_info ADD COLUMN menuinfoid bigint;
COMMENT ON COLUMN geojsonimport_info.ttid IS 'TTID';
COMMENT ON COLUMN geojsonimport_info.mapid IS 'マップID';
COMMENT ON COLUMN geojsonimport_info.geojsonimportinfoid IS 'GeoJSONインポート情報ID';
COMMENT ON COLUMN geojsonimport_info.menuinfoid IS 'メニュー情報ID';

COMMENT ON COLUMN mapmaster_info.sip4dimportmapid IS '地図追加専用マップID';
