ALTER TABLE track_data add column extent text;
COMMENT ON COLUMN track_data.extent IS '活動範囲設定';
