
alter table geojsonimport_info add column foldername text;
COMMENT ON COLUMN geojsonimport_info.foldername IS '凡例フォルダ名';
