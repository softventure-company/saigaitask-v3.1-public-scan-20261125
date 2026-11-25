CREATE TABLE kafkatopic_info
(
	id bigserial NOT NULL PRIMARY KEY,
	localgovinfoid bigint,
	consumertopic text,
	note text,
	valid boolean
);
COMMENT ON TABLE kafkatopic_info IS 'Kafka topic情報';
COMMENT ON COLUMN kafkatopic_info.id IS 'ID';
COMMENT ON COLUMN kafkatopic_info.localgovinfoid IS '自治体ID';
COMMENT ON COLUMN kafkatopic_info.consumertopic IS 'Consumer topic';
COMMENT ON COLUMN kafkatopic_info.note IS '備考';
COMMENT ON COLUMN kafkatopic_info.valid IS '有効・無効';


CREATE TABLE kafkalayer_info
(
	id bigserial NOT NULL PRIMARY KEY,
	localgovinfoid bigint,
	producertopic text,
	filterexpr text,
	layerexpr text,
	importmode integer,
	note text,
	valid boolean
);
COMMENT ON TABLE kafkalayer_info IS 'Kafkaレイヤ情報';
COMMENT ON COLUMN kafkalayer_info.id IS 'ID';
COMMENT ON COLUMN kafkalayer_info.localgovinfoid IS '自治体ID';
COMMENT ON COLUMN kafkalayer_info.producertopic IS 'Producer topic';
COMMENT ON COLUMN kafkalayer_info.filterexpr IS '配信対象';
COMMENT ON COLUMN kafkalayer_info.layerexpr IS 'レイヤ識別';
COMMENT ON COLUMN kafkalayer_info.importmode IS 'SIP4D-ZIP取込モード';
COMMENT ON COLUMN kafkalayer_info.note IS '備考';
COMMENT ON COLUMN kafkalayer_info.valid IS '有効・無効';
