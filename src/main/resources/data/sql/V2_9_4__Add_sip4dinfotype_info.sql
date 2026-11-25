ALTER TABLE sip4dinfotype_info ADD payloadtype text;
COMMENT ON COLUMN sip4dinfotype_info.payloadtype IS '地理空間データ形式';
ALTER TABLE sip4dinfotype_info ADD addfeaturetimestamp boolean;
COMMENT ON COLUMN sip4dinfotype_info.addfeaturetimestamp IS '地物属性更新時刻付加';