
ALTER TABLE geotifflayer_info ADD COLUMN sip4dstatus integer;

COMMENT ON COLUMN geotifflayer_info.sip4dstatus IS 'SIP4Dステータス';

