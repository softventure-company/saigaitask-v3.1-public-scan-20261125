ALTER TABLE ckanmetadata_info ADD COLUMN layerpublic boolean;
UPDATE ckanmetadata_info SET layerpublic = true;
COMMENT ON COLUMN ckanmetadata_info.layerpublic IS 'レイヤ公開';

ALTER TABLE externalmapdata_info ADD COLUMN apikey text;
COMMENT ON COLUMN externalmapdata_info.apikey IS 'APIキー';
