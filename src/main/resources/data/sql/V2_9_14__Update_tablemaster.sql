ALTER TABLE tablemaster_info ADD COLUMN traininglayerid text;
COMMENT ON COLUMN tablemaster_info.traininglayerid IS '訓練レイヤID';
ALTER TABLE tablemaster_info ADD COLUMN trainingtablename text;
COMMENT ON COLUMN tablemaster_info.trainingtablename IS '訓練テーブル名';