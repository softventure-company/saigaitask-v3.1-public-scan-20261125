CREATE TABLE externalmapcache_data (
	id bigserial not null primary key,
	localgovinfoid bigint,
	metadataid text,
	ckanresourceid text,
	training boolean,
	metadatajson text,
	wmscapsurl text,
	layerinfojson text

);
CREATE INDEX externalmapcache_data_metadataid_idx ON externalmapcache_data (metadataid);
COMMENT ON TABLE externalmapcache_data IS '外部地図情報のキャッシュデータ';
COMMENT ON COLUMN externalmapcache_data.id IS 'ID';
COMMENT ON COLUMN externalmapcache_data.localgovinfoid IS '自治体ID';
COMMENT ON COLUMN externalmapcache_data.metadataid IS 'メタデータID';
COMMENT ON COLUMN externalmapcache_data.ckanresourceid IS 'CKANリソースID';
COMMENT ON COLUMN externalmapcache_data.training IS '訓練用フラグ';
COMMENT ON COLUMN externalmapcache_data.metadatajson IS 'メタデータ（JSON形式）';
COMMENT ON COLUMN externalmapcache_data.wmscapsurl IS 'WMS GetCapabilities URL';
COMMENT ON COLUMN externalmapcache_data.layerinfojson IS 'レイヤ情報（JSON形式）';

CREATE INDEX externalmapdata_info_menuinfoid_idx ON externalmapdata_info (menuinfoid);
