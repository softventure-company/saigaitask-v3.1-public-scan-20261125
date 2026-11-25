/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */

-- テーブルCSV項目情報
CREATE TABLE tablecsvcolumn_info (
	id bigserial not null primary key,
	tablemasterinfoid bigint,
	attrid text,
	attrexplain text
);

COMMENT ON TABLE tablecsvcolumn_info IS 'テーブルCSV項目情報';
COMMENT ON COLUMN tablecsvcolumn_info.id IS 'ID';
COMMENT ON COLUMN tablecsvcolumn_info.tablemasterinfoid IS 'テーブルID';
COMMENT ON COLUMN tablecsvcolumn_info.attrid IS '属性項目名';
COMMENT ON COLUMN tablecsvcolumn_info.attrexplain IS '項目説明';