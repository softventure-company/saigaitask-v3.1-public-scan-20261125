
alter table localgov_info add column archivetype int4 default 1;
COMMENT ON COLUMN localgov_info.archivetype IS '会議録保存種別';
