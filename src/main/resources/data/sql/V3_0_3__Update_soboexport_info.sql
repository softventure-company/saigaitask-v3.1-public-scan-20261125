ALTER TABLE soboexportlayer_info DROP COLUMN sourcecredit;
ALTER TABLE soboexport_info ADD COLUMN sourcecredit text;
COMMENT ON COLUMN soboexport_info.sourcecredit IS '出典';
