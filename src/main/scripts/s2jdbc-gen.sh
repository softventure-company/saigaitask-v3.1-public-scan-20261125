#! /bin/sh

#
# このスクリプトは WEB-INF 直下に配置して使用します。
#
# ```
# # change directory WEB-INF
# cd /usr/local/apache-tomcat-8/webapps/SaigaiTask/WEB-INF/;
#
# # wget s2jdbc-gen.sh
# export SVN_USER=<Please Input SVN User>
# export SVN_PASS=<Please Input SVN Password>
# wget http://$SVN_USER:$SVN_PASS@svn.ecom-plat.jp/repos/SaigaiTask/SaigaiTask2/branches/2.2/src/main/scripts/s2jdbc-gen.sh
#
# # execute s2jdbc-gen.sh
# sh s2jdbc-gen.sh
# ```

SCRIPT_DIR=$(cd $(dirname ${BASH_SOURCE:-$0}); pwd)

# 作業ディレクトリは WEB-INF を想定
cd $SCRIPT_DIR

## command argument defaults
targetDir=${targetDir:-"s2jdbc-gen-java"}
VERSION=${VERSION:-""}
SVN_USER=${SVN_USER:-""}
SVN_PASS=${SVN_PASS:-""}

# Database
export PGDATABASE=ecommap_saigaitask
export PGUSER=postgres

# SQL
function get_attr_sql() {
    table=$1
    cat <<EOF
SELECT DISTINCT
    a.attnum as num,
    a.attname as name,
    format_type(a.atttypid, a.atttypmod) as typ,
    a.attnotnull as notnull,
    com.description as comment,
    coalesce(i.indisprimary,false) as primary_key,
    def.adsrc as default
FROM pg_attribute a
JOIN pg_class pgc ON pgc.oid = a.attrelid
LEFT JOIN pg_index i ON
    (pgc.oid = i.indrelid AND i.indkey[0] = a.attnum)
LEFT JOIN pg_description com on
    (pgc.oid = com.objoid AND a.attnum = com.objsubid)
LEFT JOIN pg_attrdef def ON
    (a.attrelid = def.adrelid AND a.attnum = def.adnum)
WHERE a.attnum > 0 AND pgc.oid = a.attrelid
AND pg_table_is_visible(pgc.oid)
AND NOT a.attisdropped
AND pgc.relname = '${table}'
ORDER BY a.attnum
EOF
}

#【準備】
# 必要なミドルをインストール
which ant > /dev/null 2>&1
if [ ! $? -eq 0 ];
then
    yum install -y ant
    yum clean all
fi

# s2jdbc-genを取得
if [ ! -e lib/s2jdbc-gen*.jar ];
then
    wget http://s2container.seasar.org/download/2014-12-07/S2JDBC-Gen-2.4.48.zip
    yes | unzip S2JDBC-Gen-2.4.48.zip
    yes | cp -p s2jdbc-gen/lib/*.jar lib/
fi

# auto detect version
if [ -z $VERSION ];
then
    eval $(grep "SVN-Path" ../META-INF/MANIFEST.MF | sed "s/: /=/g" | sed "s/SVN-Path/SVN_PATH/g" | tr -d '\r' )
    echo $SVN_PATH
    VERSION=$(basename $SVN_PATH)
fi

# s2jdbc-gen.xmlをソース管理から取得
[ ! -e s2jdbc-gen-build.xml ] && wget http://${SVN_USER}:${SVN_PASS}@svn.ecom-plat.jp/repos/SaigaiTask/SaigaiTask2/branches/${VERSION}/s2jdbc-gen-build.xml
cd classes
# src/test/resources にある jdbc.dicon と s2jdbc.dicon を src/main/resources にコピーする
[ ! -e jdbc.dicon ] && wget http://${SVN_USER}:${SVN_PASS}@svn.ecom-plat.jp/repos/SaigaiTask/SaigaiTask2/branches/${VERSION}/src/test/resources/jdbc.dicon
[ ! -e s2jdbc.dicon ] && wget http://${SVN_USER}:${SVN_PASS}@svn.ecom-plat.jp/repos/SaigaiTask/SaigaiTask2/branches/${VERSION}/src/test/resources/s2jdbc.dicon
#  src/main/resources の "for PostgreSQL" のJDBC URLを設定する
[ ! -e convention.dicon ] && wget http://${SVN_USER}:${SVN_PASS}@svn.ecom-plat.jp/repos/SaigaiTask/SaigaiTask2/branches/${VERSION}/src/test/resources/convention.dicon
cd ..

# ※9.6だとJDBCに9.4のものを使うとうまくいかなくなる
if [ ! $(ls -1 lib/postgresql-9.*.jar | wc -l) -eq 0 ];
then
    echo 古い JDBC Driver が見つかりました。
    ls -lha lib/postgresql-9.*.jar
    echo PostgreSQL9.6を使用している場合、
    echo jdbcが postgresql-9.4.jar など古いものを使っているとエラーになります。
    cd lib
    rm -f postgresql-9.*.jar
    wget https://jdbc.postgresql.org/download/postgresql-42.2.2.jar
    cd ..
fi

echo s2jdbc-gen.xmlのパス調整
sed -i "s#src/main/webapp/WEB-INF/classes#classes#g" s2jdbc-gen-build.xml
sed -i "s#src/main/webapp/WEB-INF/lib#lib-provided#g" s2jdbc-gen-build.xml
sed -i "s#src/main/java#s2jdbc-gen-java#g" s2jdbc-gen-build.xml

echo Clean up $targetDir
[ -e $targetDir ] && rm -fr $targetDir

echo 【エンティティクラスの生成】
ant -f s2jdbc-gen-build.xml -DtableNamePattern="(.*_master|.*_info|.*_data|publiccommons.*|messages|notice_template)" gen-single-entity

echo 【エンティティクラスの調整】
echo @lombok.Getter @lombok.Setter を付与してエンティティのSpring対応を行う。
find  s2jdbc-gen-java/jp/ecom_plat/saigaitask/entity/db -name "*.java" | xargs sed -i -e "/public class/i @lombok.Getter @lombok.Setter\r"

echo 外部参照制約で自動生成した @ManyToOne のフィールド名が localgovinfo などになっているので、localgovInfo に修正する。
find  s2jdbc-gen-java/jp/ecom_plat/saigaitask/entity/db -name "*.java" | xargs sed -i "s/info;/Info;/g"
find  s2jdbc-gen-java/jp/ecom_plat/saigaitask/entity/db -name "*.java" | xargs sed -i "s/data;/Data;/g"
find  s2jdbc-gen-java/jp/ecom_plat/saigaitask/entity/db -name "*.java" | xargs sed -i "s/master;/Master;/g"

echo 【名前クラス・サービスクラスの生成】
ant -f s2jdbc-gen-build.xml -DgenerateNamesAggregateClass=true -DentityClassNamePattern=".*" gen-single-names

echo 【名前クラス関連の調整】
echo 名前クラスの多言語化対応を行う。
namesFiles=$(find $targetDir/jp/ecom_plat/saigaitask/entity/names -type f -name '*.java')
for namesFile in ${namesFiles[@]}
do
    #namesFile=s2jdbc-gen-java/jp/ecom_plat/saigaitask/entity/names/UnitInfoNames.java
    fileName=$(basename $namesFile)
    namesClassName=${fileName%.*}

    # check if Names-Aggregate
    [ $namesClassName = "Names" ] && continue;

    entityFile=$(echo $namesFile | sed -e "s/Names//g" | sed -e "s/names/db/g")
    if [ ! -e $entityFile ];
    then
	echo "Namesクラス$namesClassName に対応するEntityクラス $entityFile が存在しないためスキップします。"
	continue;
    fi

    tableComment=$(grep " \* " $entityFile | head -n 1 | sed -e "s/ \* //g" | tr -d '\r')
    grep "EntityNameInterface" $namesFile > /dev/null
    [ $? -eq 0 ] && continue

    # implements
    insert=$(cat <<EOF
public class ${namesClassName} implements EntityNameInterface {\r
\r
    @Override\r
    public String entityName() {\r
        return "${tableComment}";\r
    }\r
EOF
    )
    linenumber=$(grep -n "public class" $namesFile | cut -d ":" -f 1)
    linenumber=$(( $linenumber - 1 ))
    awk -v insert="$insert" "{print} NR==${linenumber}{print insert}" $namesFile > $namesFile.new
    sed -i -e "/public class ${namesClassName} {/d" $namesFile.new

    # import
    sed -i '/package/a import jp.ecom_plat.saigaitask.entity.EntityNameInterface;\r' $namesFile.new
    sed -i '/package/a \\r' $namesFile.new

    # dos-newline
    sed -i -e '/\r\n/!s/\n/\r\n/g' $namesFile.new

    # replace
    rm -f $namesFile
    mv $namesFile.new $namesFile
done

echo 【サービスクラス関連の調整】
echo @org.springframework.stereotype.Repository　を付与する
find s2jdbc-gen-java/jp/ecom_plat/saigaitask/service/ -name "*Service.java" | xargs sed -i -e "/public class/i @org.springframework.stereotype.Repository"
echo "TODO: import jp.ecom_plat.saigaitask.service.AbstractService; を追加する"

echo 【ActionFormクラス関連の調整】
actionFormDir=$targetDir/jp/ecom_plat/saigaitask/form/db
mkdir -p ${actionFormDir}
entityFiles=$(find $targetDir/jp/ecom_plat/saigaitask/entity/db -type f -name '*.java')
for entityFile in ${entityFiles[@]}
do
    fileName=$(basename $entityFile)
    entityClassName=${fileName%.*}

    table=$(grep "@Table" $entityFile | cut -d '"' -f2)

    actionFormFile=${actionFormDir}/${entityClassName}Form.java
    cat <<EOF > $actionFormFile
/* Copyright (c) 2013 National Research Institute for Earth Science and
 * Disaster Prevention (NIED).
 * This code is licensed under the GPL version 3 license, available at the root
 * application directory.
 */
package jp.ecom_plat.saigaitask.form.db;


@lombok.Getter @lombok.Setter
public class ${entityClassName}Form {

EOF

    get_actionform_field_sql=$(cat <<EOF
SELECT
    '    public String '||name||' = "'||CASE typ WHEN 'boolean' THEN COALESCE(b.default,'') ELSE '' END ||'";' as java_field
FROM (
$(get_attr_sql $table)
) b;
EOF
)
    psql -A -t -c "$get_actionform_field_sql"  >> $actionFormFile

    cat <<EOF >> $actionFormFile

}
EOF

    # dos newline
    sed -i "s/$/\r/g" $actionFormFile
done

echo saigaitask_databasedesign.html
cat <<EOF > saigaitask_databasedesign.html
<head>
  <style type="text/css">
    body, table { font-size: 10.5px; font-family: 'ＭＳ Ｐゴシック'; }
    table, th, td { border: 1px solid gray;}
    th { font-weight: bold; }
  </style>
</head>
<body>
EOF
get_table_sql=$(cat <<EOF
SELECT psut.relname
FROM pg_stat_user_tables psut
LEFT JOIN pg_description pd ON psut.relid=pd.objoid
WHERE objsubid=0
EOF
)
tables=("mobileqrcode_info")
psql -A -t -c "$get_table_sql" | while read -a table ;
do

    get_table_comment_sql=$(cat <<EOF
SELECT pd.description AS TABLE_COMMENT
FROM pg_stat_user_tables psut
LEFT JOIN pg_description pd ON psut.relid=pd.objoid
WHERE objsubid=0 AND psut.relname = '$table'
EOF
)
    tableComment=$(psql -A -t -c "$get_table_comment_sql")
    echo "  <ul><li>${tableComment}（${table}）</li></ul>" >> saigaitask_databasedesign.html
    echo "  <table>" >> saigaitask_databasedesign.html
    cat <<EOF >> saigaitask_databasedesign.html
    <thead>
      <tr>
        <th>項目名</th>
        <th>型</th>
        <th>備考</th>
      </tr>
    </thead>
EOF

    get_databasedesign_attr_sql=$(cat <<EOF
SELECT
    '<tr>'||
    '<td>'||name||'</td>'||
    '<td>'||CASE WHEN primary_key THEN replace(typ, 'int', 'serial')
                 ELSE typ
    END ||'</td>'||
    '<td>'||comment||'</td>'||
    '</tr>' as html_tr
FROM (
$(get_attr_sql $table)
) b;
EOF
)
    echo "    <tbody>" >> saigaitask_databasedesign.html
    psql -A -t -c "$get_databasedesign_attr_sql" >> saigaitask_databasedesign.html
    echo "    <tbody>" >> saigaitask_databasedesign.html
    echo "  </table>" >> saigaitask_databasedesign.html
    echo "  <br/>" >> saigaitask_databasedesign.html

    echo "  <table>" >> saigaitask_databasedesign.html
    cat <<EOF >> saigaitask_databasedesign.html
    <thead>
      <tr>
        <th>項目名</th>
        <th>型</th>
        <th>PrimaryKey</th>
        <th>Index</th>
        <th>必須</th>
        <th>Default</th>
      </tr>
    </thead>
EOF
    get_databasesql_attr_sql=$(cat <<EOF
SELECT
    '<tr>'||
    '<td>'||name||'</td>'||
    '<td>'||CASE WHEN primary_key THEN replace(typ, 'int', 'serial')
                 ELSE typ
    END ||'</td>'||
    '<td>'||CASE WHEN primary_key THEN '○' ELSE '' END ||'</td>'||
    '<td>'||'</td>'||
    '<td>'||CASE WHEN b.notnull THEN '○' ELSE '' END ||'</td>'||
    '<td>'||b.default||'</td>'||
    '</tr>' as html_tr
FROM (
$(get_attr_sql $table)
) b;
EOF
)
    echo "    <tbody>" >> saigaitask_databasedesign.html
    psql -A -t -c "$get_databasesql_attr_sql" >> saigaitask_databasedesign.html
    echo "    <tbody>" >> saigaitask_databasedesign.html
    echo "  </table>" >> saigaitask_databasedesign.html
    echo "  <br/>" >> saigaitask_databasedesign.html

    echo "  <table>" >> saigaitask_databasedesign.html
    echo "    <tbody>" >> saigaitask_databasedesign.html
    echo "    <tr><td><pre>" >> saigaitask_databasedesign.html
    pg_dump -s -t ${table} --no-owner \
      | grep -v "^--" \
      | grep -v "^SET" \
      | sed '/^\s*$/d' \
      >> saigaitask_databasedesign.html
    echo "    </pre></td></tr>" >> saigaitask_databasedesign.html
    echo "    <tbody>" >> saigaitask_databasedesign.html
    echo "  </table>" >> saigaitask_databasedesign.html
    echo "  <br/>" >> saigaitask_databasedesign.html
done

echo "</body>" >> saigaitask_databasedesign.html
