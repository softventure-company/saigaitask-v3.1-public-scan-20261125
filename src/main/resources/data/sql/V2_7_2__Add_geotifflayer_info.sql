CREATE TABLE geotifflayer_info (
 	id bigserial not null primary key,
 	localgovinfoid bigint,
 	name text,
	filename text,
	filepath text,
	bbox text,
	minzoom int,
	maxzoom int,
	tilestatus int,
	tilecreated timestamp,
	trackdataid bigint,
	registtime timestamp,
    disporder int,
    valid boolean default true,
    deleted boolean not null default false
);
COMMENT ON TABLE  geotifflayer_info IS 'GeoTIFFレイヤ情報';
COMMENT ON COLUMN geotifflayer_info.id IS 'ID';
COMMENT ON COLUMN geotifflayer_info.localgovinfoid IS '自治体ID';
COMMENT ON COLUMN geotifflayer_info.name IS 'レイヤ名';
COMMENT ON COLUMN geotifflayer_info.filename IS 'ファイル名';
COMMENT ON COLUMN geotifflayer_info.filepath IS 'ファイルパス';
COMMENT ON COLUMN geotifflayer_info.bbox IS 'BBOX';
COMMENT ON COLUMN geotifflayer_info.minzoom IS '最小ズームレベル';
COMMENT ON COLUMN geotifflayer_info.maxzoom IS '最大ズームレベル';
COMMENT ON COLUMN geotifflayer_info.tilestatus IS 'タイルステータス';
COMMENT ON COLUMN geotifflayer_info.tilecreated IS 'タイル作成日時';
COMMENT ON COLUMN geotifflayer_info.trackdataid IS '記録データID';
COMMENT ON COLUMN geotifflayer_info.registtime IS '登録日時';
COMMENT ON COLUMN geotifflayer_info.disporder IS '表示順';
COMMENT ON COLUMN geotifflayer_info.valid IS '有効・無効';
COMMENT ON COLUMN geotifflayer_info.deleted IS '削除フラグ';

-- 外部参照制約
-- ALTER TABLE geotifflayer_info ADD CONSTRAINT geotifflayer_info_fkey1 FOREIGN KEY (localgovinfoid) REFERENCES localgov_info (id);
