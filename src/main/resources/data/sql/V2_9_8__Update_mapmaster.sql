ALTER TABLE mapmaster_info ADD COLUMN trainingmapid text;
COMMENT ON COLUMN mapmaster_info.trainingmapid IS '訓練地図ID';
