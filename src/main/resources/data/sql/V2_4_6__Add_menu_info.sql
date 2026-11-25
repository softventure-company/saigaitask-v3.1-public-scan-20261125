ALTER TABLE menu_info ADD COLUMN multidisp boolean;
COMMENT ON COLUMN menu_info.multidisp IS 'マルチ表示';