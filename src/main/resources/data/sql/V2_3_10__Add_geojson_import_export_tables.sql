
CREATE TABLE geojsonimport_info (
	id bigserial not null primary key,
	localgovinfoid bigint,
	tablemasterinfoid bigint,
	url text,
	authkey text,
	"interval" integer,
	valid boolean,
	note text,
	lastmodified text
);
COMMENT ON TABLE geojsonimport_info  IS 'GeoJSON取込設定';
COMMENT ON COLUMN geojsonimport_info.id  IS 'ID';
COMMENT ON COLUMN geojsonimport_info.localgovinfoid  IS '自治体ID';
COMMENT ON COLUMN geojsonimport_info.tablemasterinfoid  IS 'テーブルID';
COMMENT ON COLUMN geojsonimport_info.url IS 'URL';
COMMENT ON COLUMN geojsonimport_info.authkey  IS '認証キー';
COMMENT ON COLUMN geojsonimport_info."interval"  IS '間隔';
COMMENT ON COLUMN geojsonimport_info.valid  IS '有効/無効';
COMMENT ON COLUMN geojsonimport_info.note  IS '備考';
COMMENT ON COLUMN geojsonimport_info.lastmodified  IS '前回の更新';


CREATE TABLE geojsonexport_info (
	id bigserial not null primary key,
	localgovinfoid bigint,
	tablemasterinfoid bigint,
	url text,
	port integer,
	userid text,
	password text,
	"interval" integer,
	saveformat integer,
	valid boolean,
	note text,
	lastmodified text
);
COMMENT ON TABLE geojsonexport_info  IS 'GeoJSON出力設定';
COMMENT ON COLUMN geojsonexport_info.id  IS 'ID';
COMMENT ON COLUMN geojsonexport_info.localgovinfoid  IS '自治体ID';
COMMENT ON COLUMN geojsonexport_info.tablemasterinfoid  IS 'テーブルID';
COMMENT ON COLUMN geojsonexport_info.url  IS 'SFTP URL';
COMMENT ON COLUMN geojsonexport_info.port  IS 'SFTP ポート番号';
COMMENT ON COLUMN geojsonexport_info.userid  IS 'SFTP ユーザ名';
COMMENT ON COLUMN geojsonexport_info.password  IS 'SFTP パスワード';
COMMENT ON COLUMN geojsonexport_info."interval"  IS '間隔';
COMMENT ON COLUMN geojsonexport_info.saveformat  IS '保存形式';
COMMENT ON COLUMN geojsonexport_info.valid  IS '有効/無効';
COMMENT ON COLUMN geojsonexport_info.note  IS '備考';
COMMENT ON COLUMN geojsonexport_info.lastmodified  IS '前回の更新';
