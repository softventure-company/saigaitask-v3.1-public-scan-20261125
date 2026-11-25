
ALTER TABLE geojsonexport_info ADD COLUMN fileformat integer;
UPDATE geojsonexport_info SET fileformat = 1;

COMMENT ON COLUMN geojsonexport_info.fileformat IS 'ファイル形式';
