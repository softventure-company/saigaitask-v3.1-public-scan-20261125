ALTER TABLE group_info ADD COLUMN pagesearchstring text;
ALTER TABLE unit_info ADD COLUMN pagesearchstring text;
ALTER TABLE menutable_info ADD COLUMN pagesearchattrid text;
COMMENT ON COLUMN group_info.pagesearchstring IS '検索文字列';
COMMENT ON COLUMN unit_info.pagesearchstring IS '検索文字列';
COMMENT ON COLUMN menutable_info.pagesearchattrid IS '遷移先文字列カラム';
