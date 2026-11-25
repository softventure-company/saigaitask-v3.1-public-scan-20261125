ALTER TABLE tablemaster_info ADD COLUMN alerttime integer;
COMMENT ON COLUMN tablemaster_info.alerttime IS '更新通知時間(分)';