/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
 

-- CSV登録機能追加により、ボタン名称をCSV出力からCSVに変更
UPDATE pagebutton_master SET  name='CSV', href='javascript:openLayerReportDialog()' WHERE id=11;