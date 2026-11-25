CREATE TABLE sip4dupload_info (
	id bigserial not null primary key,
	localgovinfoid bigint,
	sftphost text,
	sftpuser text,
	sftpport integer,
	sftpdirectory text,
	periodicdatadir text,
	sftpprivatekey text,
	url text,
	username text,
	password text,
	providercode text,
	interval integer,
	filenamedate text,
	filenamecount integer,
	valid boolean
);
COMMENT ON TABLE sip4dupload_info IS 'SIP4Dアップロード情報';
COMMENT ON COLUMN sip4dupload_info.id IS 'ID';
COMMENT ON COLUMN sip4dupload_info.localgovinfoid IS '自治体ID';
COMMENT ON COLUMN sip4dupload_info.sftphost IS 'SFTP送信先';
COMMENT ON COLUMN sip4dupload_info.sftpport IS '送信先ポート番号';
COMMENT ON COLUMN sip4dupload_info.sftpdirectory IS '送信先ディレクトリ';
COMMENT ON COLUMN sip4dupload_info.periodicdatadir IS '定期応答ディレクトリ';
COMMENT ON COLUMN sip4dupload_info.sftpprivatekey IS '公開鍵認証の private key';
COMMENT ON COLUMN sip4dupload_info.url IS 'URL';
COMMENT ON COLUMN sip4dupload_info.username IS 'ユーザ名';
COMMENT ON COLUMN sip4dupload_info.password IS 'パスワード';
COMMENT ON COLUMN sip4dupload_info.providercode IS '提供元コード';
COMMENT ON COLUMN sip4dupload_info.interval IS '実行間隔';
COMMENT ON COLUMN sip4dupload_info.filenamedate IS 'ZIPファイル名の日付';
COMMENT ON COLUMN sip4dupload_info.filenamecount IS 'ZIPファイル名の通番';
COMMENT ON COLUMN sip4dupload_info.valid IS '有効無効';

CREATE TABLE sip4dinfotype_info (
	id bigserial not null primary key,
	sip4duploadinfoid bigint,
	entryname text,
	tablemasterinfoid bigint,
	trackdataid bigint,
	title text,
	infotypecode text,
	category text,
	authorname text,
	authoremail text,
	openflg text,
	ttid text,
	licenseid text,
	tags text,
	credit text,
	note text,
	searchcondition text,
	training boolean,
	valid boolean
);
COMMENT ON TABLE sip4dinfotype_info IS 'SIP4D情報種別情報';
COMMENT ON COLUMN sip4dinfotype_info.id IS 'ID';
COMMENT ON COLUMN sip4dinfotype_info.sip4duploadinfoid IS 'SIP4Dアップロード情報ID';
COMMENT ON COLUMN sip4dinfotype_info.entryname IS 'エントリ名';
COMMENT ON COLUMN sip4dinfotype_info.tablemasterinfoid IS 'テーブルマスタID';
COMMENT ON COLUMN sip4dinfotype_info.trackdataid IS '記録ID';
COMMENT ON COLUMN sip4dinfotype_info.title IS 'メタデータのタイトル';
COMMENT ON COLUMN sip4dinfotype_info.infotypecode IS '情報種別コード';
COMMENT ON COLUMN sip4dinfotype_info.category IS '防災情報のカテゴリ';
COMMENT ON COLUMN sip4dinfotype_info.authorname IS '作成者名';
COMMENT ON COLUMN sip4dinfotype_info.authoremail IS '作成者のe-mailアドレス';
COMMENT ON COLUMN sip4dinfotype_info.openflg IS '公開フラグ';
COMMENT ON COLUMN sip4dinfotype_info.ttid IS '同一の情報を識別するためのID';
COMMENT ON COLUMN sip4dinfotype_info.licenseid IS 'ライセンスID';
COMMENT ON COLUMN sip4dinfotype_info.tags IS '検索タグ';
COMMENT ON COLUMN sip4dinfotype_info.credit IS 'クレジットタイトル';
COMMENT ON COLUMN sip4dinfotype_info.note IS 'データ内容の記述';
COMMENT ON COLUMN sip4dinfotype_info.searchcondition IS '検索条件';
COMMENT ON COLUMN sip4dinfotype_info.training IS '訓練フラグ';
COMMENT ON COLUMN sip4dinfotype_info.valid IS '有効無効';
