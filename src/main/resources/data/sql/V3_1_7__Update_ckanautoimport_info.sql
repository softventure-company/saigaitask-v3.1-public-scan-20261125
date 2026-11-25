ALTER TABLE ckanautoimport_info DROP COLUMN alertquery;
ALTER TABLE ckanautoimport_info DROP COLUMN alertmenuinfoid;
ALTER TABLE ckanautoimport_info ADD COLUMN alertlayer boolean DEFAULT false;

COMMENT ON COLUMN ckanautoimport_info.query IS '検索条件';
COMMENT ON COLUMN ckanautoimport_info.menuinfoid IS 'メニューID';
COMMENT ON COLUMN ckanautoimport_info.alertlayer IS 'アラートレイヤ';
