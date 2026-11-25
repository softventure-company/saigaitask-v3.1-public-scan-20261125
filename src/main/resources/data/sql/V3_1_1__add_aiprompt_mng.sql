CREATE TABLE aipromptmng_info
(
	id bigserial NOT NULL PRIMARY KEY,
	type int,  
	text text, 
    disporder int, 
	note text, 
	valid boolean
);
COMMENT ON TABLE aipromptmng_info IS 'AIプロンプト管理';
COMMENT ON COLUMN aipromptmng_info.id IS 'ID';
COMMENT ON COLUMN aipromptmng_info.type IS '種別';
COMMENT ON COLUMN aipromptmng_info.text IS '本文';
COMMENT ON COLUMN aipromptmng_info.disporder IS '表示順';
COMMENT ON COLUMN aipromptmng_info.note IS '備考';
COMMENT ON COLUMN aipromptmng_info.valid IS '有効・無効';