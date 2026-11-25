ALTER TABLE summarylist_info ADD COLUMN geomsummary integer;
COMMENT ON COLUMN summarylist_info.geomsummary IS '図形集計';
