/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
 

-- 新CSV出力機能を既存の ID11:CSV出力ボタン で使えるようにする
UPDATE pagebutton_master SET  name='CSV出力', href='javascript:openLayerReportDialog()' WHERE id=11;
UPDATE en.pagebutton_master SET  name='CSV', href='javascript:openLayerReportDialog()' WHERE id=11;


-- 旧CSV出力機能を新しく ID19:旧CSV出力ボタン で残しておく
INSERT INTO pagebutton_master VALUES (19, '旧CSV出力', 'javascript:csvDialog()', 19);
SELECT pg_catalog.setval('pagebutton_master_id_seq', 19, true);

INSERT INTO en.pagebutton_master VALUES (19, 'CSV(old)', 'javascript:csvDialog()', 19);
SELECT pg_catalog.setval('en.pagebutton_master_id_seq', 19, true);


