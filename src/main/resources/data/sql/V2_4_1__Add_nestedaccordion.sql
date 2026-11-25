
ALTER TABLE menutable_info ADD COLUMN accordion2attrid text;
ALTER TABLE menutable_info ADD COLUMN accordion2name text;
ALTER TABLE menutable_info ADD COLUMN accordion2open boolean;
ALTER TABLE menutable_info ADD COLUMN accordion3attrid text;
ALTER TABLE menutable_info ADD COLUMN accordion3name text;
ALTER TABLE menutable_info ADD COLUMN accordion3open boolean;

COMMENT ON COLUMN menutable_info.accordionattrid IS 'アコーディオン（第１階層）属性ID';
COMMENT ON COLUMN menutable_info.accordionname IS 'アコーディオン（第１階層）属性名';
COMMENT ON COLUMN menutable_info.accordionopen IS 'アコーディオン（第１階層）初期開放';
COMMENT ON COLUMN menutable_info.accordion2attrid IS 'アコーディオン（第２階層）属性ID';
COMMENT ON COLUMN menutable_info.accordion2name IS 'アコーディオン（第２階層）属性名';
COMMENT ON COLUMN menutable_info.accordion2open IS 'アコーディオン（第２階層）初期開放';
COMMENT ON COLUMN menutable_info.accordion3attrid IS 'アコーディオン（第３階層）属性ID';
COMMENT ON COLUMN menutable_info.accordion3name IS 'アコーディオン（第３階層）属性名';
COMMENT ON COLUMN menutable_info.accordion3open IS 'アコーディオン（第３階層）初期開放';
