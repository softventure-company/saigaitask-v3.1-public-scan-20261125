ALTER TABLE tablelistcolumn_info ADD COLUMN utm boolean default false;
COMMENT ON COLUMN tablelistcolumn_info.utm IS 'UTM自動入力';

ALTER TABLE localgov_info ADD COLUMN testflgmode integer;
COMMENT ON COLUMN localgov_info.testflgmode IS 'SIP4D訓練フラグ（0:自動,1:訓練,2:試験）';

ALTER TABLE sip4dinfotype_info ADD COLUMN columnsjson text;
COMMENT ON COLUMN sip4dinfotype_info.columnsjson IS '属性定義ファイル';
