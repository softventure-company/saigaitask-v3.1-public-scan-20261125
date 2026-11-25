ALTER TABLE group_info ADD COLUMN metadatapopup boolean default true;
COMMENT ON COLUMN group_info.metadatapopup IS 'メタデータ更新通知';
