ALTER TABLE tablemaster_info ADD COLUMN registernamecolumn text;
COMMENT ON COLUMN tablemaster_info.registernamecolumn IS '入力者項目名';
ALTER TABLE tablemaster_info ADD COLUMN controlnumbercolumn text;
COMMENT ON COLUMN tablemaster_info.controlnumbercolumn IS '管理番号項目名';