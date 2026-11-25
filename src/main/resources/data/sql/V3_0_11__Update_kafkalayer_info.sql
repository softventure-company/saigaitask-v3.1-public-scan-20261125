ALTER TABLE kafkalayer_info ADD COLUMN responseexpr text;
COMMENT ON COLUMN kafkalayer_info.responseexpr IS '返信メッセージ';
