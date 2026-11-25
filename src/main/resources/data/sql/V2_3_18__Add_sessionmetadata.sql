CREATE TABLE sessionmetadata_data (
	id bigserial not null primary key,
	localgovinfoid bigint,
	loginname text,
	trackdataid bigint,
	metadata text,
	trainingmetadata text

);
COMMENT ON COLUMN sessionmetadata_data.localgovinfoid IS '自治体ID';
COMMENT ON COLUMN sessionmetadata_data.loginname IS 'ログイン名';
COMMENT ON COLUMN sessionmetadata_data.trackdataid IS '記録ID';
COMMENT ON COLUMN sessionmetadata_data.metadata IS 'メタデータ';
COMMENT ON COLUMN sessionmetadata_data.trainingmetadata IS '訓練メタデータ';
