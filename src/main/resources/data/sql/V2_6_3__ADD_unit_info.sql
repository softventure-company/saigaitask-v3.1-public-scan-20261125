--logo image file

ALTER TABLE unit_info add column logoimagefile text;
COMMENT ON COLUMN unit_info.logoimagefile  IS 'ロゴ画像ファイル';