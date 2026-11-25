CREATE TABLE tile_data (
 	id bigserial not null primary key,
 	mapurl text,
 	startzoomlevel double precision,
 	endzoomlevel double precision,
 	startlat double precision,
 	startlon double precision,
 	endlat double precision,
 	endlon double precision,
 	filepath text,
 	downloadtime timestamp,
 	xyzurl text
);
COMMENT ON TABLE  tile_data IS 'タイルデータ';
COMMENT ON COLUMN tile_data.id IS 'ID';
COMMENT ON COLUMN tile_data.mapurl IS 'マップurl';
COMMENT ON COLUMN tile_data.startzoomlevel IS '開始ズームレベル';
COMMENT ON COLUMN tile_data.endzoomlevel IS '終了ズームレベル';
COMMENT ON COLUMN tile_data.startlat IS '始点緯度';
COMMENT ON COLUMN tile_data.startlon IS '始点経度';
COMMENT ON COLUMN tile_data.endlat IS '終点緯度';
COMMENT ON COLUMN tile_data.endlon IS '終点経度';
COMMENT ON COLUMN tile_data.filepath IS 'ファイルパス';
COMMENT ON COLUMN tile_data.downloadtime IS 'ダウンロード日時';
COMMENT ON COLUMN tile_data.xyzurl IS 'XYZURL';