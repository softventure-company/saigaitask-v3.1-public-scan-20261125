ALTER TABLE kafkalayer_info ADD COLUMN downloadurl text;
ALTER TABLE kafkalayer_info ADD COLUMN ttid text;
COMMENT ON COLUMN kafkalayer_info.downloadurl IS 'ダウンロードURL';
COMMENT ON COLUMN kafkalayer_info.ttid IS 'TTID';
