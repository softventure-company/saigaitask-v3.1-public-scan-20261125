ALTER TABLE soboexportlayer_info ADD COLUMN sourcecredit text;
COMMENT ON COLUMN soboexportlayer_info.sourcecredit IS '出典';
