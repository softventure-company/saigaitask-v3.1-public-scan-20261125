--logo image file

ALTER TABLE group_info add column logoimagefile text;
COMMENT ON COLUMN group_info.logoimagefile  IS 'ロゴ画像ファイル';