
ALTER TABLE externalmapdata_info ADD COLUMN ckanresourceid TEXT;

COMMENT ON COLUMN externalmapdata_info.ckanresourceid IS 'CKANリソースID';
