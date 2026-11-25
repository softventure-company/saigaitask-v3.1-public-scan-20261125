-- マルチ描画スタイル機能
ALTER TABLE maplayer_info ADD COLUMN styleid text;
COMMENT ON COLUMN maplayer_info.styleid IS 'スタイルID';