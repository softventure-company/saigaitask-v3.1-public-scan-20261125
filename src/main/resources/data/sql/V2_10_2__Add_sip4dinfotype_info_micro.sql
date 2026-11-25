CREATE TABLE sip4dinfotypemicro_info (
	id bigserial not null primary key,
	sip4duploadinfoid bigint,
	entryname text,
	tablemasterinfoid bigint,
	trackdataid bigint,
	title text,
	infotypecode text,
	category text,
	payloadtype text,
	authorname text,
	authoremail text,
	maintainername text,
	maintaineremail text,
	openflg text,
	ttid text,
	licenseid text,
	tags text,
	remark text,
	licensenote text,
	credit text,
	note text,
	searchcondition text,
	training boolean,
	addfeaturetimestamp boolean,
	valid boolean,
	columnsjson text,
	informationdate text
);
COMMENT ON TABLE sip4dinfotypemicro_info IS 'X同期用μSIP4D-ZIP情報';
COMMENT ON COLUMN sip4dinfotypemicro_info.id IS 'ID';
COMMENT ON COLUMN sip4dinfotypemicro_info.sip4duploadinfoid IS 'SIP4Dアップロード情報ID';
COMMENT ON COLUMN sip4dinfotypemicro_info.tablemasterinfoid IS 'テーブルマスタID';
COMMENT ON COLUMN sip4dinfotypemicro_info.trackdataid IS '記録ID';
COMMENT ON COLUMN sip4dinfotypemicro_info.title IS 'メタデータのタイトル';
COMMENT ON COLUMN sip4dinfotypemicro_info.entryname IS 'エントリ名';
COMMENT ON COLUMN sip4dinfotypemicro_info.infotypecode IS '情報種別コード';
COMMENT ON COLUMN sip4dinfotypemicro_info.category IS '防災情報のカテゴリ';
COMMENT ON COLUMN sip4dinfotypemicro_info.payloadtype IS '地理空間データ形式';
COMMENT ON COLUMN sip4dinfotypemicro_info.authorname IS '作成者名';
COMMENT ON COLUMN sip4dinfotypemicro_info.authoremail IS '作成者のe-mailアドレス';
COMMENT ON COLUMN sip4dinfotypemicro_info.maintainername IS 'メンテナー名';
COMMENT ON COLUMN sip4dinfotypemicro_info.maintaineremail IS 'メンテナーのe-mailアドレス';
COMMENT ON COLUMN sip4dinfotypemicro_info.openflg IS '公開フラグ';
COMMENT ON COLUMN sip4dinfotypemicro_info.ttid IS '同一の情報を識別するためのID';
COMMENT ON COLUMN sip4dinfotypemicro_info.licenseid IS 'ライセンスID';
COMMENT ON COLUMN sip4dinfotypemicro_info.tags IS '検索タグ';
COMMENT ON COLUMN sip4dinfotypemicro_info.remark IS 'データを利用する際の注意事項';
COMMENT ON COLUMN sip4dinfotypemicro_info.licensenote IS 'ライセンスに関する記載';
COMMENT ON COLUMN sip4dinfotypemicro_info.credit IS 'クレジットタイトル';
COMMENT ON COLUMN sip4dinfotypemicro_info.note IS 'データ内容の記述';
COMMENT ON COLUMN sip4dinfotypemicro_info.searchcondition IS '検索条件';
COMMENT ON COLUMN sip4dinfotypemicro_info.training IS '訓練フラグ';
COMMENT ON COLUMN sip4dinfotypemicro_info.addfeaturetimestamp IS '地物属性更新時刻付加(X-ICS)';
COMMENT ON COLUMN sip4dinfotypemicro_info.valid IS '非公開情報を含む(X-ICS)';
COMMENT ON COLUMN sip4dinfotypemicro_info.columnsjson IS '属性定義ファイル';
COMMENT ON COLUMN sip4dinfotypemicro_info.informationdate IS '情報日時';