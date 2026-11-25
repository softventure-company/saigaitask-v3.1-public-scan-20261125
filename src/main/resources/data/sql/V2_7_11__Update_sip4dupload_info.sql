ALTER TABLE sip4dupload_info ADD COLUMN note text;
COMMENT ON COLUMN sip4dupload_info.note IS 'データ内容の記述';
