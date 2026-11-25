/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */

ALTER TABLE postingphotolayer_info ADD COLUMN disastertype_attrid text;
COMMENT ON COLUMN postingphotolayer_info.disastertype_attrid IS 'コピー先被害種別属性ID';
