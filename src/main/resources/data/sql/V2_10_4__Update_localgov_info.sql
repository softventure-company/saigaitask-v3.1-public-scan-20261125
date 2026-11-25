
alter table localgov_info add column sitecode text;
COMMENT ON COLUMN localgov_info.sitecode IS 'サイトコード';
alter table localgov_info add column organization text;
COMMENT ON COLUMN localgov_info.sitecode IS '組織種別'
