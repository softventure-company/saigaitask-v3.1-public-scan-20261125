#! /bin/bash

##############################################################
# ダンプ設定
##############################################################

echo "Open-Xedgeのスキーマと初期化データをダンプします."

# 出力ファイル
file=SaigaiTask-init.dmp
# スキーマダンプファイル
schema_file=SaigaiTask-init-schema.dmp
# データダンプファイル
data_file=SaigaiTask-init-data.dmp
# drop用ファイル
drop_file=SaigaiTask-drop.dmp

# eコミマップテーブルを除外
excludes+=" --exclude-table=_*"
excludes+=" --exclude-table=legend"

# 登録情報レイヤを除外
excludes+=" --exclude-table=c[0-9]*"

# デフォルト項目レイヤを除外
excludes+=" --exclude-table=d[0-9]*"

# PostGISのテーブルを除外
excludes+=" --exclude-table=geography_columns"
excludes+=" --exclude-table=geometry_base"
excludes+=" --exclude-table=geometry_columns"
excludes+=" --exclude-table=spatial_ref_sys"

echo "以下のパターンを除いてテーブルのスキーマをダンプします."
echo "  -> $excludes"

##############################################################
# スキーマのダンプ実行
##############################################################
pg_dump \
 -U postgres \
 --schema-only \
 --encoding=UTF-8 \
 --file=${schema_file} \
 ${excludes} \
 ecommap_saigaitask

# EXTENSION, TYPE, FUNCTION, AGGREGATE, OPERATOR, CAST の定義をコメントアウトします.
# CREATE EXTENSION の定義が始まる行番号を取得
begin=`grep -n "Name: plpgsql; Type: EXTENSION; Schema: -; Owner:" ${schema_file} | head -n 1 | sed -e 's/^\([0-9]*\)\(.*\)/\1/'`
begin=`expr ${begin} - 1`
# CREATE CAST の定義が終わる行番号を取得
end=`grep -n "CREATE CAST" ${schema_file} | tail -n 1 | sed -e 's/^\([0-9]*\)\(.*\)/\1/'`

# コメントアウト実行
echo "EXTENSION, TYPE, FUNCTION, AGGREGATE, OPERATOR, CAST の定義をコメントアウトします.($begin行目から $end行目まで)"
sed -e "${begin},${end}s/^/--/g" ${schema_file} > ${schema_file}.tmp
mv ${schema_file}.tmp ${schema_file}

# drop 用ダンプファイルを作成
tables=`cat ${schema_file} | sed -e 's/^CREATE TABLE \(.*\) .*$/\1/' | uniq`
cat ${schema_file} | sed -n '/^CREATE TABLE/p' | sed -e 's/^CREATE TABLE \(.*\) .*$/\1/' | uniq | sed -e 's/^/DROP TABLE /g' | sed -e 's/$/;/g' > ${drop_file}

##############################################################
# データのダンプ実行
##############################################################
# Open-Xedgeの設定と定型文とデータを削除
excludes+=" --exclude-table=*_info"
excludes+=" --exclude-table=*_template"
excludes+=" --exclude-table=*_data"
excludes+=" --exclude-table=*_history"
# Facebook のAPIキーはコピーしない
excludes+=" --exclude-table=facebook_master"
# Twitter のAPIキーはコピーしない
excludes+=" --exclude-table=twitter_master"

# 不要なテーブルを除いてデータをダンプする
pg_dump \
 -U postgres \
 --data-only \
 --encoding=UTF-8 \
 --file=${data_file}.tmp \
 ${excludes} \
 ecommap_saigaitask

# excludeで指定してもシーケンスが残ってしまうため
# 必要なテーブルを　table 変数に取得する
tables=`grep "INSERT INTO" ${data_file}.tmp | sed -e 's/^INSERT INTO \(.*\) VALUES .*$/\1/' | uniq`
#echo "BEGIN データのダンプ対象となるテーブル"
#echo "${tables}"
#echo "END データのダンプ対象となるテーブル"
table=`echo "${tables}" | sed -e 's/^/ -t /g'`

# exclude指定ではなく、
# 必要なテーブルを -t オプションで指定してダンプする
pg_dump \
 -U postgres \
 --data-only \
 --encoding=UTF-8 \
 ${table} \
 --file=${data_file} \
 ecommap_saigaitask

# 以下のテーブルがダンプされるはず
# alarmtype_master
# disaster_master
# houseunit_master
# localgovtype_master
# menutype_master
# meteolandslidearea_master
# meteorainarea_master
# meteoriver_master
# meteoriverarea_master
# meteoseismicarea1_master
# meteotatsumakiarea_master
# meteotsunamiarea_master
# meteotype_master
# meteovolcano_master
# meteowarnarea_master
# noticetemplatetype_master
# noticetype_master
# pagebutton_master
# safetystate_master
# station_master
# tablecolumn_master

# localgov_info の初期データを追記
cat >> ${data_file} <<EOF
INSERT INTO localgov_info(id, valid) VALUES (0, false);
EOF

# group_info の初期データを追記
cat >> ${data_file} <<EOF
INSERT INTO group_info (id, localgovinfoid, name, password, admin, headoffice, disporder, valid) VALUES (0, 0, 'システム管理', 'ISMvKXpXpadDiUoOSoAfww==', true, false, 1, true);
EOF

# mapmaster_info の初期データを追記
cat >> ${data_file} <<EOF
INSERT INTO mapmaster_info VALUES (0, 0, 0, 0, 0);
EOF

# tablemaster_info の初期データを追記
#echo "COPY tablemaster_info FROM stdin;" >> ${data_file}
#psql -U postgres ecommap_saigaitask -c "COPY (SELECT * FROM tablemaster_info where mapmasterinfoid=0) TO STDOUT;" >> ${data_file}
#echo "\." >> ${data_file}
#SEQUENCE_DUMP=`psql -U postgres ecommap_saigaitask -c "SELECT 'SELECT pg_catalog.setval(''' || sequence_name || ''', ' || last_value || ', true);' FROM tablemaster_info_id_seq;" | grep SELECT`
#echo ${SEQUENCE_DUMP} >> ${data_file}
cat >> ${data_file} <<EOF
INSERT INTO tablemaster_info VALUES (1, 0, '', 'stationorder_data', '体制発令', '', false, '', 'registtime', '', '', 4, '');
INSERT INTO tablemaster_info VALUES (2, 0, '', 'assemblestate_data', '職員参集状況', '', false, '', 'registtime', '', '', 4, '');
INSERT INTO tablemaster_info VALUES (3, 0, '', 'headoffice_data', '本部会議録', '', false, '', 'registtime', '', '', 4, '');
INSERT INTO tablemaster_info VALUES (4, 0, '', 'disastercasualties_data', '被災状況人的被害データ', '', false, '', 'registtime', '', '', 4, '');
INSERT INTO tablemaster_info VALUES (5, 0, '', 'disasterhouse_data', '被災状況住家被害（棟）デ ータ', '', false, '', 'registtime', '', '', 4, '');
INSERT INTO tablemaster_info VALUES (6, 0, '', 'disasterhousehold_data', '被災状況住家被害（世帯）データ', '', false, '', 'registtime', '', '', 4, '');
INSERT INTO tablemaster_info VALUES (7, 0, '', 'disasterhouseregident_data', '被災状況住家被害（人）データ', '', false, '', 'registtime', '', '', 4, '');
INSERT INTO tablemaster_info VALUES (8, 0, '', 'disasterroad_data', '被災状況土木害データ', '', false, '', 'registtime', '', '', 4, '');
INSERT INTO tablemaster_info VALUES (9, 0, '', 'disasterlifeline_data', '被災状況ライフライン被害', '', false, '', 'registtime', '', '', 4, '');
INSERT INTO tablemaster_info VALUES (10, 0, '', 'disasterhospital_data', '被災状況保健被害', '', false, '', 'registtime', '', '', 4, '');
INSERT INTO tablemaster_info VALUES (11, 0, '', 'disasterfarm_data', '被災状況農林被害', '', false, '', 'registtime', '', '', 4, '');
INSERT INTO tablemaster_info VALUES (12, 0, '', 'disasterwelfare_data', '被災状況民政被害', '', false, '', 'registtime', '', '', 4, '');
INSERT INTO tablemaster_info VALUES (13, 0, '', 'disasterschool_data', '被災状況文教被害', '', false, '', 'registtime', '', '', 4, '');
INSERT INTO tablemaster_info VALUES (14, 0, '', 'disasterbuild_data', '被災状況非住家被害', '', false, '', 'registtime', '', '', 4, '');
INSERT INTO tablemaster_info VALUES (15, 0, '', 'disasterfire_data', '被災状況火災発生', '', false, '', 'registtime', '', '', 4, '');
INSERT INTO tablemaster_info VALUES (16, 0, '', 'report_data', '4号様式報告一覧', '', false, '', 'registtime', '', '', 4, '');
SELECT SETVAL('tablemaster_info_id_seq', 16);
EOF

# 本部会議の初期データ
cat >> ${data_file} <<EOF
INSERT INTO menulogin_info (id, groupid, disasterid, valid) VALUES (0, 0, 0, true);
SELECT SETVAL('menulogin_info_id_seq', 1);
INSERT INTO menuprocess_info(id, menulogininfoid, name, visible, disporder, valid) VALUES (1, 0, '本部会議', false, 1, true);
SELECT SETVAL('menuprocess_info_id_seq', 1);
INSERT INTO menutasktype_info(id, localgovinfoid, name, disporder) VALUES (1, 0, '本部会議', 1);
SELECT SETVAL('menutasktype_info_id_seq', 1);
INSERT INTO menutask_info(id, menuprocessinfoid, menutasktypeinfoid, name, visible, disporder, valid) VALUES (1, 1, 1, '本部会議', false, 1, true);
SELECT SETVAL('menutask_info_id_seq', 1);
INSERT INTO menu_info (id, menutasktypeinfoid, menutypeid, name, helphref, visible, valid) VALUES (1, 1, 2, '本部会議（非表示）', '', false, true);
INSERT INTO menu_info (id, menutasktypeinfoid, menutypeid, name, helphref, visible, valid) VALUES (2, 1, 2, '会議録の登録', '', true, true);
INSERT INTO menu_info (id, menutasktypeinfoid, menutypeid, name, helphref, visible, valid) VALUES (3, 1, 2, '会議録の変更', '', true, true);
INSERT INTO menu_info (id, menutasktypeinfoid, menutypeid, name, helphref, visible, valid) VALUES (4, 1, 2, '対応状況', '', true, true);
SELECT SETVAL('menu_info_id_seq', 4);
INSERT INTO menutaskmenu_info (id, menutaskinfoid, menuinfoid, disporder) VALUES (1, 1, 1, 1);
INSERT INTO menutaskmenu_info (id, menutaskinfoid, menuinfoid, disporder) VALUES (2, 1, 2, 2);
INSERT INTO menutaskmenu_info (id, menutaskinfoid, menuinfoid, disporder) VALUES (3, 1, 3, 3);
INSERT INTO menutaskmenu_info (id, menutaskinfoid, menuinfoid, disporder) VALUES (4, 1, 4, 4);
SELECT SETVAL('menutaskmenu_info_id_seq', 4);
INSERT INTO menutable_info (id, menuinfoid, tablemasterinfoid, addable, deletable, totalable) VALUES (1, 1, 3, false, false, false);
INSERT INTO menutable_info (id, menuinfoid, tablemasterinfoid, addable, deletable, totalable) VALUES (2, 2, 3, true, false, false);
INSERT INTO menutable_info (id, menuinfoid, tablemasterinfoid, addable, deletable, totalable) VALUES (3, 3, 3, false, true, false);
INSERT INTO menutable_info (id, menuinfoid, tablemasterinfoid, addable, deletable, totalable) VALUES (4, 4, 3, false, false, false);
SELECT SETVAL('menutable_info_id_seq', 4);
INSERT INTO tablelistcolumn_info (id, menutableinfoid, attrid, name, editable, highlight, grouping, sortable, defaultsort, uploadable, loggable, disporder) VALUES (1, 1, 'name', '会議名', false, false, false, true, -1, false, false, 1);
INSERT INTO tablelistcolumn_info (id, menutableinfoid, attrid, name, editable, highlight, grouping, sortable, defaultsort, uploadable, loggable, disporder) VALUES (2, 1, 'meetingtime', '開催日時', false, false, false, true, -1, false, false, 1);
INSERT INTO tablelistcolumn_info (id, menutableinfoid, attrid, name, editable, highlight, grouping, sortable, defaultsort, uploadable, loggable, disporder) VALUES (3, 1, 'filepath', 'ファイル名', false, false, false, true, -1, true, false, 1);
INSERT INTO tablelistcolumn_info (id, menutableinfoid, attrid, name, editable, highlight, grouping, sortable, defaultsort, uploadable, loggable, disporder) VALUES (4, 1, 'note', '備考', false, false, false, true, -1, false, false, 1);
INSERT INTO tablelistcolumn_info (id, menutableinfoid, attrid, name, editable, highlight, grouping, sortable, defaultsort, uploadable, loggable, disporder) VALUES (5, 2, 'name', '会議名', false, false, false, true, -1, false, false, 1);
INSERT INTO tablelistcolumn_info (id, menutableinfoid, attrid, name, editable, highlight, grouping, sortable, defaultsort, uploadable, loggable, disporder) VALUES (6, 2, 'meetingtime', '開催日時', false, false, false, true, -1, false, false, 1);
INSERT INTO tablelistcolumn_info (id, menutableinfoid, attrid, name, editable, highlight, grouping, sortable, defaultsort, uploadable, loggable, disporder) VALUES (7, 2, 'filepath', 'ファイル名', false, false, false, true, -1, true, false, 1);
INSERT INTO tablelistcolumn_info (id, menutableinfoid, attrid, name, editable, highlight, grouping, sortable, defaultsort, uploadable, loggable, disporder) VALUES (8, 2, 'note', '備考', false, false, false, true, -1, false, false, 1);
INSERT INTO tablelistcolumn_info (id, menutableinfoid, attrid, name, editable, highlight, grouping, sortable, defaultsort, uploadable, loggable, disporder) VALUES (9, 3, 'name', '会議名', true, true, false, true, -1, false, false, 1);
INSERT INTO tablelistcolumn_info (id, menutableinfoid, attrid, name, editable, highlight, grouping, sortable, defaultsort, uploadable, loggable, disporder) VALUES (10, 3, 'meetingtime', '開催日時', true, true, false, true, -1, false, false, 1);
INSERT INTO tablelistcolumn_info (id, menutableinfoid, attrid, name, editable, highlight, grouping, sortable, defaultsort, uploadable, loggable, disporder) VALUES (11, 3, 'filepath', 'ファイル名', false, false, false, true, -1, true, false, 1);
INSERT INTO tablelistcolumn_info (id, menutableinfoid, attrid, name, editable, highlight, grouping, sortable, defaultsort, uploadable, loggable, disporder) VALUES (12, 3, 'note', '備考', true, true, false, true, -1, false, false, 1);
INSERT INTO tablelistcolumn_info (id, menutableinfoid, attrid, name, editable, highlight, grouping, sortable, defaultsort, uploadable, loggable, disporder) VALUES (13, 4, 'name', '会議名', false, false, false, true, -1, false, false, 1);
INSERT INTO tablelistcolumn_info (id, menutableinfoid, attrid, name, editable, highlight, grouping, sortable, defaultsort, uploadable, loggable, disporder) VALUES (14, 4, 'meetingtime', '開催日時', false, false, false, true, -1, false, false, 1);
INSERT INTO tablelistcolumn_info (id, menutableinfoid, attrid, name, editable, highlight, grouping, sortable, defaultsort, uploadable, loggable, disporder) VALUES (15, 4, 'filepath', 'ファイル名', false, false, false, true, -1, true, false, 1);
INSERT INTO tablelistcolumn_info (id, menutableinfoid, attrid, name, editable, highlight, grouping, sortable, defaultsort, uploadable, loggable, disporder) VALUES (16, 4, 'note', '備考', false, false, false, true, -1, false, false, 1);
SELECT SETVAL('tablelistcolumn_info_id_seq', 16);
INSERT INTO pagemenubutton_info (id, menuinfoid, pagebuttonid, enable, disporder) VALUES (1, 1, 5, false, 1);
INSERT INTO pagemenubutton_info (id, menuinfoid, pagebuttonid, enable, disporder) VALUES (2, 1, 2, false, 2);
INSERT INTO pagemenubutton_info (id, menuinfoid, pagebuttonid, enable, disporder) VALUES (3, 1, 3, false, 3);
INSERT INTO pagemenubutton_info (id, menuinfoid, pagebuttonid, enable, disporder) VALUES (4, 1, 4, false, 4);
INSERT INTO pagemenubutton_info (id, menuinfoid, pagebuttonid, enable, disporder) VALUES (5, 1, 10, false, 5);
INSERT INTO pagemenubutton_info (id, menuinfoid, pagebuttonid, enable, disporder) VALUES (6, 2, 5, true, 1);
INSERT INTO pagemenubutton_info (id, menuinfoid, pagebuttonid, enable, disporder) VALUES (7, 2, 2, false, 2);
INSERT INTO pagemenubutton_info (id, menuinfoid, pagebuttonid, enable, disporder) VALUES (8, 2, 3, false, 3);
INSERT INTO pagemenubutton_info (id, menuinfoid, pagebuttonid, enable, disporder) VALUES (9, 2, 4, true, 4);
INSERT INTO pagemenubutton_info (id, menuinfoid, pagebuttonid, enable, disporder) VALUES (10, 2, 10, true, 5);
INSERT INTO pagemenubutton_info (id, menuinfoid, pagebuttonid, enable, disporder) VALUES (11, 3, 5, false, 1);
INSERT INTO pagemenubutton_info (id, menuinfoid, pagebuttonid, enable, disporder) VALUES (12, 3, 2, false, 2);
INSERT INTO pagemenubutton_info (id, menuinfoid, pagebuttonid, enable, disporder) VALUES (13, 3, 3, false, 3);
INSERT INTO pagemenubutton_info (id, menuinfoid, pagebuttonid, enable, disporder) VALUES (14, 3, 4, true, 4);
INSERT INTO pagemenubutton_info (id, menuinfoid, pagebuttonid, enable, disporder) VALUES (15, 3, 10, true, 5);
INSERT INTO pagemenubutton_info (id, menuinfoid, pagebuttonid, enable, disporder) VALUES (16, 4, 5, false, 1);
INSERT INTO pagemenubutton_info (id, menuinfoid, pagebuttonid, enable, disporder) VALUES (17, 4, 2, true, 2);
INSERT INTO pagemenubutton_info (id, menuinfoid, pagebuttonid, enable, disporder) VALUES (18, 4, 3, true, 3);
INSERT INTO pagemenubutton_info (id, menuinfoid, pagebuttonid, enable, disporder) VALUES (19, 4, 4, false, 4);
INSERT INTO pagemenubutton_info (id, menuinfoid, pagebuttonid, enable, disporder) VALUES (20, 4, 10, false, 5);
SELECT SETVAL('pagemenubutton_info_id_seq', 20);
EOF

# 気象XSLTの初期データ
cat >> ${data_file} <<EOF
INSERT INTO meteoxslt_info (id, localgovinfoid, meteotypeid, filepath) VALUES (1, 0, 1, 'kishoukeihouChuihou.xsl');
INSERT INTO meteoxslt_info (id, localgovinfoid, meteotypeid, filepath) VALUES (2, 0, 2, 'shindoSokuhou.xsl');
INSERT INTO meteoxslt_info (id, localgovinfoid, meteotypeid, filepath) VALUES (3, 0, 3, 'tsunamikeihouChuihou.xsl');
INSERT INTO meteoxslt_info (id, localgovinfoid, meteotypeid, filepath) VALUES (4, 0, 4, 'shingenShindoJouhou.xsl');
INSERT INTO meteoxslt_info (id, localgovinfoid, meteotypeid, filepath) VALUES (5, 0, 5, 'shiteiKasenKouzuiYohou.xsl');
INSERT INTO meteoxslt_info (id, localgovinfoid, meteotypeid, filepath) VALUES (6, 0, 6, 'dosyasaigaiKeikaiJouhou.xsl');
INSERT INTO meteoxslt_info (id, localgovinfoid, meteotypeid, filepath) VALUES (7, 0, 7, 'kirokutekiTanjikanOoameJouhou.xsl');
INSERT INTO meteoxslt_info (id, localgovinfoid, meteotypeid, filepath) VALUES (8, 0, 8, 'tastumakiChuuiJouhou.xsl');
INSERT INTO meteoxslt_info (id, localgovinfoid, meteotypeid, filepath) VALUES (9, 0, 9, 'funkakeihouYohou.xsl');
SELECT SETVAL('meteoxslt_info_id_seq', 9);
EOF


##############################################################
# ダンプ結果をファイル出力
##############################################################
# スキーマとデータを１つのダンプファイルにする
cat ${schema_file} ${data_file} > ${file}
# ついでにバックアップも作成しておく
date=`date +%Y%m%d%H%M`;
cp -p ${file} ${file}.${date}

echo "======================================================="
echo "${file}にダンプしました."
echo "ほかに以下のダンプファイルも生成されています."
echo "バックアップ： ${file}.${date}"
echo "スキーマのみ： ${schema_file}"
echo "データのみ： ${data_file}"
echo "drop： ${drop_file}"
echo "======================================================="
