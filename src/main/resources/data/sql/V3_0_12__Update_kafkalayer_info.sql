ALTER TABLE kafkalayer_info DROP COLUMN layerexpr;
ALTER TABLE kafkalayer_info DROP COLUMN note;
ALTER TABLE kafkalayer_info RENAME COLUMN responseexpr TO responsemetadata;
COMMENT ON COLUMN kafkalayer_info.responsemetadata IS '返信メタデータ';

ALTER TABLE kafkatopic_info DROP COLUMN note;
