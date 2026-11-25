ALTER TABLE tablemaster_info ADD COLUMN imported boolean default false;
COMMENT ON COLUMN tablemaster_info.imported IS '地図追加専用マップのレイヤ';

ALTER TABLE maplayer_info ADD COLUMN opacity real default 1.0;
COMMENT ON COLUMN maplayer_info.opacity IS '透明度';
