CREATE TABLE ckanautoimport_info
(
	id bigserial NOT NULL PRIMARY KEY,
	localgovinfoid bigint,
	query text,
	alertquery text,
	menuinfoid bigint,
	alertmenuinfoid bigint,
	valid boolean
);
COMMENT ON TABLE ckanautoimport_info IS 'CKAN自動取込情報';
COMMENT ON COLUMN ckanautoimport_info.id IS 'ID';
COMMENT ON COLUMN ckanautoimport_info.localgovinfoid IS '自治体ID';
COMMENT ON COLUMN ckanautoimport_info.query IS '通常レイヤ検索条件';
COMMENT ON COLUMN ckanautoimport_info.alertquery IS 'アラートレイヤ検索条件';
COMMENT ON COLUMN ckanautoimport_info.menuinfoid IS '通常メニューID';
COMMENT ON COLUMN ckanautoimport_info.alertmenuinfoid IS 'アラートメニューID';
COMMENT ON COLUMN ckanautoimport_info.valid IS '有効・無効';
