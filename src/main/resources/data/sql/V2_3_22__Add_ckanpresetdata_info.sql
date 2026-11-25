CREATE TABLE ckanpresetdata_info (
	id bigserial not null primary key,
	ckanmetadatadefaultinfoid bigint not null,
	tablemasterinfoid bigint,
	title text,
	note text,
	tags text
);
COMMENT ON TABLE ckanpresetdata_info IS  'CKANプリセットデータ情報';
COMMENT ON COLUMN ckanpresetdata_info.ckanmetadatadefaultinfoid IS 'CKANメタデータデフォルト設定情報ID';
COMMENT ON COLUMN ckanpresetdata_info.tablemasterinfoid IS 'テーブルID';
COMMENT ON COLUMN ckanpresetdata_info.title IS 'タイトル';
COMMENT ON COLUMN ckanpresetdata_info.note IS '要約';
COMMENT ON COLUMN ckanpresetdata_info.tags  IS '検索タグ';
