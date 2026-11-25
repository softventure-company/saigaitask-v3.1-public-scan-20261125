ALTER TABLE maplayerattr_info ADD COLUMN closed boolean DEFAULT false;
COMMENT ON COLUMN maplayerattr_info.closed IS 'グループ折り畳み';

ALTER TABLE maplayerattr_info ADD COLUMN tips boolean;
COMMENT ON COLUMN maplayerattr_info.tips IS 'Tips';
