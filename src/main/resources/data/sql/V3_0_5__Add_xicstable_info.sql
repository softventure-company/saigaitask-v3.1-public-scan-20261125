CREATE TABLE xicstable_data (
	id bigserial not null primary key,
	tablename text,
	nodeid text,
	timeupdate bigint
);
COMMENT ON TABLE  xicstable_data IS 'XICSテーブル情報';
COMMENT ON COLUMN xicstable_data.id IS 'ID';
COMMENT ON COLUMN xicstable_data.tablename IS 'テーブル名';
COMMENT ON COLUMN xicstable_data.nodeid IS 'ノードID';
COMMENT ON COLUMN xicstable_data.timeupdate IS '前回の更新時刻';
