ALTER TABLE tablemaster_info ADD COLUMN alertarea boolean;
ALTER TABLE tablemaster_info ADD COLUMN devicelocation boolean;
ALTER TABLE tablemaster_info ADD COLUMN alertmessage boolean;
COMMENT ON COLUMN tablemaster_info.alertarea IS 'アラート範囲レイヤ';
COMMENT ON COLUMN tablemaster_info.devicelocation IS '端末位置レイヤ';
COMMENT ON COLUMN tablemaster_info.alertmessage IS 'アラートメッセージレイヤ';
