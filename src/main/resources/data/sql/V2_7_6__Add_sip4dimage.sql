
ALTER TABLE sip4dupload_info ADD COLUMN raster boolean;
COMMENT ON COLUMN sip4dupload_info.raster IS 'true:ラスター false:ベクター';

ALTER TABLE sip4dinfotype_info ADD COLUMN geotifflayerinfoid bigint;
COMMENT ON COLUMN sip4dinfotype_info.geotifflayerinfoid IS 'GeoTIFFレイヤ情報ID';
