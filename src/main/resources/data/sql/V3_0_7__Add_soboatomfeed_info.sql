
CREATE TABLE soboatomfeed_info
(
	id bigserial NOT NULL PRIMARY KEY,
	localgovinfoid bigint,
	title text,
	url text,
	soboauthinfoid bigint,
	note text,
	disporder int,
	valid boolean
);
COMMENT ON TABLE soboatomfeed_info IS 'SOBO Atomフィード情報';
COMMENT ON COLUMN soboatomfeed_info.id IS 'ID';
COMMENT ON COLUMN soboatomfeed_info.localgovinfoid IS '自治体ID';
COMMENT ON COLUMN soboatomfeed_info.title IS 'タイトル';
COMMENT ON COLUMN soboatomfeed_info.url IS 'URL';
COMMENT ON COLUMN soboatomfeed_info.soboauthinfoid IS 'SBO認証情報ID';
COMMENT ON COLUMN soboatomfeed_info.note IS '備考';
COMMENT ON COLUMN soboatomfeed_info.disporder IS '表示順';
COMMENT ON COLUMN soboatomfeed_info.valid IS '有効・無効';
