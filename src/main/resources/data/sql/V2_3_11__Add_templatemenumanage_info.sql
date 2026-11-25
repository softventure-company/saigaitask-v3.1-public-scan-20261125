/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */

-- テンプレートメニュー管理
CREATE TABLE templatemenumanage_data (
    id bigserial not null primary key,
    localgovinfoid bigint,
    trackdataid bigint,
    menutasktypeinfoid bigint
);

COMMENT ON TABLE templatemenumanage_data IS 'テンプレートメニュー管理';
COMMENT ON COLUMN templatemenumanage_data.id IS 'ID';
COMMENT ON COLUMN templatemenumanage_data.localgovinfoid IS '自治体ID';
COMMENT ON COLUMN templatemenumanage_data.trackdataid IS '記録ID';
COMMENT ON COLUMN templatemenumanage_data.menutasktypeinfoid IS 'タスク種別ID';

-- 多言語化対応

INSERT INTO multilangmes_info VALUES (DEFAULT,1,'Template base layer','Template base layer');
INSERT INTO multilangmes_info VALUES (DEFAULT,2,'Template base layer','テンプレートベースレイヤ');
INSERT INTO multilangmes_info VALUES (DEFAULT,1,'Additional Information','Additional Information');
INSERT INTO multilangmes_info VALUES (DEFAULT,2,'Additional Information','追加情報');
INSERT INTO multilangmes_info VALUES (DEFAULT,1,'Template menu','Template menu');
INSERT INTO multilangmes_info VALUES (DEFAULT,2,'Template menu','テンプレートメニュー');
INSERT INTO multilangmes_info VALUES (DEFAULT,1,'Task type info(Templete)','Task type info(Templete)');
INSERT INTO multilangmes_info VALUES (DEFAULT,2,'Task type info(Templete)','タスク種別情報（テンプレート）');
INSERT INTO multilangmes_info VALUES (DEFAULT,1,'Task type info(Generated from template)','Task type info(Generated from template)');
INSERT INTO multilangmes_info VALUES (DEFAULT,2,'Task type info(Generated from template)','タスク種別情報（テンプレートから生成）');
INSERT INTO multilangmes_info VALUES (DEFAULT,1,'Task type info by disaster','Task type info by disaster');
INSERT INTO multilangmes_info VALUES (DEFAULT,2,'Task type info by disaster','災害別タスク種別情報');
INSERT INTO multilangmes_info VALUES (DEFAULT,1,'Menu added to additional information tag.','Menu added to additional information tag.');
INSERT INTO multilangmes_info VALUES (DEFAULT,2,'Menu added to additional information tag.','追加情報タグにメニューを追加しました。');
INSERT INTO multilangmes_info VALUES (DEFAULT,1,'Failed to add menu.','Failed to add menu.');
INSERT INTO multilangmes_info VALUES (DEFAULT,2,'Failed to add menu.','メニューの追加に失敗しました。');
INSERT INTO multilangmes_info VALUES (DEFAULT,1,'A layer whose layer name is template base layer is not registered in the Table master info.','A layer whose layer name is template base layer is not registered in the Table master info.');
INSERT INTO multilangmes_info VALUES (DEFAULT,2,'A layer whose layer name is template base layer is not registered in the Table master info.','レイヤ名称が「テンプレートベースレイヤ」であるレイヤがテーブルマスタ情報に登録されていません。');
INSERT INTO multilangmes_info VALUES (DEFAULT,1,'Data whose template flag is 1 is not registered in the Task type info(Templete).','Data whose template flag is 1 is not registered in the Task type info(Templete).');
INSERT INTO multilangmes_info VALUES (DEFAULT,2,'Data whose template flag is 1 is not registered in the Task type info(Templete).','タスク種別（テンプレート）にテンプレートフラグが1のデータが登録されていません。');
INSERT INTO multilangmes_info VALUES (DEFAULT,1,'Do you want to add a menu?','Do you want to add a menu?');
INSERT INTO multilangmes_info VALUES (DEFAULT,2,'Do you want to add a menu?','メニューを追加しますか?');
INSERT INTO multilangmes_info VALUES (DEFAULT,1,'Please set the name of the menu to be added to the additional information tab.','Please set the name of the menu to be added to the additional information tab.');
INSERT INTO multilangmes_info VALUES (DEFAULT,2,'Please set the name of the menu to be added to the additional information tab.','追加情報タブに追加するメニューの名称を設定して下さい。');
INSERT INTO multilangmes_info VALUES (DEFAULT,1,'Do you want to delete a menu?','Do you want to delete a menu?');
INSERT INTO multilangmes_info VALUES (DEFAULT,2,'Do you want to delete a menu?','メニューを削除しますか?');
INSERT INTO multilangmes_info VALUES (DEFAULT,1,'Menu deleted from additional information tag.','Menu deleted from additional information tag.');
INSERT INTO multilangmes_info VALUES (DEFAULT,2,'Menu deleted from additional information tag.','追加情報タグからメニューを削除しました。');
INSERT INTO multilangmes_info VALUES (DEFAULT,1,'Failed to delete menu.','Failed to delete menu.');
INSERT INTO multilangmes_info VALUES (DEFAULT,2,'Failed to delete menu.','メニューの削除に失敗しました。');
INSERT INTO multilangmes_info VALUES (DEFAULT,1,'Specified menu task info is invalid.','Specified menu task info is invalid.');
INSERT INTO multilangmes_info VALUES (DEFAULT,2,'Specified menu task info is invalid.','指定されたメニュータスク情報が不正です。');
INSERT INTO multilangmes_info VALUES (DEFAULT,1,'Specified menu task info can not delete by this operation.','Specified menu task info can not delete by this operation.');
INSERT INTO multilangmes_info VALUES (DEFAULT,2,'Specified menu task info can not delete by this operation.','指定されたメニュータスク情報はこの操作では削除できません。');


