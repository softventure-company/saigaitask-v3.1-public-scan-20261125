CREATE TABLE aimapquestion_data
(
	id bigserial NOT NULL PRIMARY KEY,
	localgovinfoid bigint,
	trackdataid bigint,
	questiontext text,
	questiontime timestamp without time zone,
	status text,
	progress double precision
);
COMMENT ON TABLE aimapquestion_data IS 'AIマップ質問データ';
COMMENT ON COLUMN aimapquestion_data.id IS '相談ID';
COMMENT ON COLUMN aimapquestion_data.localgovinfoid IS '自治体ID';
COMMENT ON COLUMN aimapquestion_data.trackdataid IS '災害ID';
COMMENT ON COLUMN aimapquestion_data.questiontext IS '質問文';
COMMENT ON COLUMN aimapquestion_data.questiontime IS '相談日時';
COMMENT ON COLUMN aimapquestion_data.status IS '状態';
COMMENT ON COLUMN aimapquestion_data.progress IS '進捗［%］';