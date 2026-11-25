/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
 
INSERT INTO pagebutton_master VALUES (18, '変更反映', 'javascript:saveData_slimerDialog()', 18);
SELECT pg_catalog.setval('pagebutton_master_id_seq', 18, true);

INSERT INTO en.pagebutton_master VALUES (18, 'Modify', 'javascript:saveData_slimerDialog()', 18);
SELECT pg_catalog.setval('en.pagebutton_master_id_seq', 18, true);
