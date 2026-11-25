ALTER TABLE tablemaster_info ADD COLUMN aiflagtype Integer not null default 4;
COMMENT ON COLUMN tablemaster_info.aiflagtype IS 'AIフラグ種別';