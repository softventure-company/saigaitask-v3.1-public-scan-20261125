CREATE TABLE statusmonitor_info (
	id bigserial not null primary key,
	localgovinfoid bigint,
	reloadintervalminute integer,
    disporder integer
);
COMMENT ON TABLE statusmonitor_info IS  '状況モニター情報';
COMMENT ON COLUMN statusmonitor_info.id IS  'ID';
COMMENT ON COLUMN statusmonitor_info.localgovinfoid IS  '自治体ID';
COMMENT ON COLUMN statusmonitor_info.reloadintervalminute IS  '更新間隔（分）';
COMMENT ON COLUMN statusmonitor_info.disporder IS  '表示順';

CREATE TABLE statusmonitoritem_info (
	id bigserial not null primary key,
	statusmonitorinfoid bigint,
	tablemasterinfoid bigint,
	calculation text,
	valid boolean default false not null,
	note text,
    disporder integer
);
COMMENT ON TABLE statusmonitoritem_info IS  '状況モニター項目情報';
COMMENT ON COLUMN statusmonitoritem_info.id IS  'ID';
COMMENT ON COLUMN statusmonitoritem_info.statusmonitorinfoid IS  '状況モニター情報ID';
COMMENT ON COLUMN statusmonitoritem_info.tablemasterinfoid IS  'テーブルID';
COMMENT ON COLUMN statusmonitoritem_info.calculation IS  '演算';
COMMENT ON COLUMN statusmonitoritem_info.valid IS  '有効・無効';
COMMENT ON COLUMN statusmonitoritem_info.note IS  '備考';
COMMENT ON COLUMN statusmonitoritem_info.disporder IS  '表示順';
