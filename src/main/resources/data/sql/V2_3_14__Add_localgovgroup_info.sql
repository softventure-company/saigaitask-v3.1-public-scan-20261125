ALTER TABLE thread_data ADD COLUMN localgovgroupinfoid bigint;
COMMENT ON COLUMN thread_data.localgovgroupinfoid IS '自治体グループID';
