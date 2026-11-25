
ALTER TABLE externaltabledata_info ADD COLUMN disporder int;
COMMENT ON COLUMN externaltabledata_info.disporder IS '表示順';


UPDATE externaltabledata_info
SET disporder=map.disporder
FROM externalmapdata_info map
WHERE externaltabledata_info.menuinfoid=map.menuinfoid
AND externaltabledata_info.metadataid=map.metadataid;
