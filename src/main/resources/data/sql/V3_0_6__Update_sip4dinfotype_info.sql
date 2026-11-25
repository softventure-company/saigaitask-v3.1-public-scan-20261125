ALTER TABLE sip4dinfotype_info ADD COLUMN sourcelayer integer;
COMMENT ON COLUMN sip4dinfotype_info.sourcelayer IS '生成元（0:公開view,1:元レイヤ）';
