
ALTER TABLE sip4dinfotype_info ADD COLUMN informationdate text;
ALTER TABLE sip4dinfotype_info ADD COLUMN remark text;
ALTER TABLE sip4dinfotype_info ADD COLUMN licensenote text;

COMMENT ON COLUMN sip4dinfotype_info.informationdate IS '情報日時';
COMMENT ON COLUMN sip4dinfotype_info.remark IS 'データを利用する際の注意事項';
COMMENT ON COLUMN sip4dinfotype_info.licensenote IS 'ライセンスに関する記載';
