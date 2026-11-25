CREATE TABLE soboexport_info (
	id bigserial primary key,
	localgovinfoid bigint,
	prefcode text,
	prefname text,
	systemaccount text,
	senderaccount text,
	informationofficertag text,
	valid boolean,
	note text
);
COMMENT ON TABLE soboexport_info IS 'SOBO出力設定';
COMMENT ON COLUMN soboexport_info.id IS 'ID';
COMMENT ON COLUMN soboexport_info.localgovinfoid IS '自治体ID';
COMMENT ON COLUMN soboexport_info.prefcode IS '都道府県コード';
COMMENT ON COLUMN soboexport_info.prefname IS '都道府県名';
COMMENT ON COLUMN soboexport_info.systemaccount IS '発信システムアカウント';
COMMENT ON COLUMN soboexport_info.senderaccount IS '情報発信者';
COMMENT ON COLUMN soboexport_info.informationofficertag IS '情報責任者';
COMMENT ON COLUMN soboexport_info.valid IS '有効・無効';
COMMENT ON COLUMN soboexport_info.note IS '備考';

CREATE TABLE soboexportlayer_info (
	id bigserial primary key,
	soboexportinfoid bigint,
	sip4dinfotypeinfoid bigint,
	datatype text,
	eeiclass text,
	eeisubdivision text,
	usepossibility text,
	secondaryusepossibility text,
	tertiaryusepossibility boolean,
	isarchiveonly boolean,
	lastupdated timestamp,
	valid boolean,
	note text
);
COMMENT ON TABLE soboexportlayer_info IS 'SOBO出力レイヤ設定';
COMMENT ON COLUMN soboexportlayer_info.id IS 'ID';
COMMENT ON COLUMN soboexportlayer_info.soboexportinfoid IS 'SOBO出力情報ID';
COMMENT ON COLUMN soboexportlayer_info.sip4dinfotypeinfoid IS 'SIP4D情報種別情報ID';
COMMENT ON COLUMN soboexportlayer_info.datatype IS 'SOBO-WEBデータタイプ';
COMMENT ON COLUMN soboexportlayer_info.eeiclass IS '災害対応基本共有情報分類';
COMMENT ON COLUMN soboexportlayer_info.eeisubdivision IS '災害対応基本共有情報細分';
COMMENT ON COLUMN soboexportlayer_info.usepossibility IS '1次利用可能範囲';
COMMENT ON COLUMN soboexportlayer_info.secondaryusepossibility IS '2次利用可能範囲';
COMMENT ON COLUMN soboexportlayer_info.tertiaryusepossibility IS '3次利用可否';
COMMENT ON COLUMN soboexportlayer_info.isarchiveonly IS 'アーカイブ限定フラグ';
COMMENT ON COLUMN soboexportlayer_info.lastupdated IS '最終更新時刻';
COMMENT ON COLUMN soboexportlayer_info.valid IS '有効・無効';
COMMENT ON COLUMN soboexportlayer_info.note IS '備考';
