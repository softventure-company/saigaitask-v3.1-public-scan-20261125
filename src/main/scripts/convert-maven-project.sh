#! /bin/bash

# このスクリプトは、SaigaiTask.zip を Mavenプロジェクトに変換するものです。
# このスクリプトは、SaigaiTask.zipと同じフォルダに配置して実行してください。
# 例）saigaitask-installer.tar.gz の展開フォルダの中
# # ls -1 saigaitask-installer-2.1.1
# SaigaiTask.zip
# convert-maven-project.sh*
# tomcat8

SCRIPT_DIR=$(cd $(dirname ${BASH_SOURCE:-$0}); pwd)

cd $SCRIPT_DIR

basedir=$SCRIPT_DIR/saigaitask

if [ -e $basedir ];
then
    echo "Mavenプロジェクトフォルダがすでに存在します。"
    echo "basedir: $basedir"
    exit 1
fi

mkdir -p $basedir

cd $basedir
mkdir -p src/main/java
mkdir -p src/main/resources
mkdir -p src/main/webapp

echo "SaigaiTask.zip をMavenプロジェクトのディレクトリ構成に変換"
cd $basedir
cd src/main/webapp/
unzip -q $SCRIPT_DIR/SaigaiTask.zip 
mv WEB-INF/src/* ../java/
mv WEB-INF/classes/*.properties ../resources/
mv WEB-INF/classes/*.txt ../resources/
mv WEB-INF/classes/*.xsl ../resources/
mv WEB-INF/classes/*.wsdl ../resources/
mv WEB-INF/classes/*.dicon ../resources/
mv WEB-INF/classes/*.xslt ../resources/
mv WEB-INF/classes/META-INF ../resources/
#ls -lha WEB-INF/classes/
#ls -lha ../resources/
mv WEB-INF/classes/data ../resources/
#ls -lha ../resources/
#ls -lha
mv META-INF/maven/jp.ecom_plat.saigaitask/SaigaiTask2/pom.xml ../../../

echo "Mavenローカルリポジトリの作成"
cd $basedir
mkdir -p repo/jp/ecom_plat/ecommap/2.5.x-2.2.1-SNAPSHOT/
cp -p src/main/webapp/WEB-INF/lib/ecommap-2.5.x-2.2.1-SNAPSHOT.jar repo/jp/ecom_plat/ecommap/2.5.x-2.2.1-SNAPSHOT/
mkdir -p repo/org/geoserver/geoserver/2.1.4
wget -q "https://github.com/geoserver/geoserver/blob/2.1.4/src/pom.xml" -O repo/org/geoserver/geoserver/2.1.4/geoserver-2.1.4.pom
mkdir -p repo/org/geoserver/main/2.1.4/
cp -p src/main/webapp/WEB-INF/lib/main-2.1.4.jar repo/org/geoserver/main/2.1.4/
cd repo/org/geoserver/main/2.1.4/
#unzip -l main-2.1.4.jar 
unzip -q main-2.1.4.jar  META-INF/maven/org.geoserver/main/pom.xml
mv META-INF/maven/org.geoserver/main/pom.xml pom.xml
rm -fr META-INF

echo "src/deprecated/java Spring移行により廃止されたクラス用のソースフォルダを作成"
cd $basedir
mkdir -p src/deprecated/java
cd src/deprecated/java/
wget -q http://sastruts.seasar.org/download/2011-08-13/sa-struts-1.0.4-sp9.zip
unzip -q sa-struts-1.0.4-sp9.zip 
mkdir -p org/seasar/struts/annotation
mkdir -p org/seasar/struts/enums
mv sa-struts/src/main/java/org/seasar/struts/annotation/Arg.java org/seasar/struts/annotation/
mv sa-struts/src/main/java/org/seasar/struts/annotation/IntegerType.java org/seasar/struts/annotation/
mv sa-struts/src/main/java/org/seasar/struts/annotation/LongType.java org/seasar/struts/annotation/
mv sa-struts/src/main/java/org/seasar/struts/annotation/Msg.java org/seasar/struts/annotation/
mv sa-struts/src/main/java/org/seasar/struts/annotation/Validator.java org/seasar/struts/annotation/
mv sa-struts/src/main/java/org/seasar/struts/enums/SaveType.java org/seasar/struts/enums/
rm -fr sa-struts
rm -f sa-struts-1.0.4-sp9.zip

echo "テスト用の格納フォルダを作成"
cd $basedir
mkdir -p src/test/java

echo "プロダクション用の設定ファイル格納フォルダを作成"
cd $basedir
mkdir -p src/product/resources

echo "不要な SaigaiTaskJSの .project は削除"
cd $basedir
rm -f src/main/webapp/js/SaigaiTaskJS/.project

echo "Mavenプロジェクトの作成完了"
echo 
echo "下記のようなコマンドで war を作成することができます。"
echo "cd $basedir"
echo "JAVA_HOME=/usr/java/jdk1.8.0_141 /usr/local/apache-maven-3.5.2/bin/mvn clean install -U -DskipTests=true"
echo 
echo "---"
echo 
echo "# STSへのインポートについて"
echo "STS では、「一般＞フォルダーまたはアーカイブからプロジェクト」でインポートしてください。"
echo "## ビルダーの設定"
echo "インポート後、JSPのEL構文エラーなどのJSP問題のエラーが大量に出る場合は、"
echo "プロジェクトのプロパティを開き、ビルダーを開き設定を確認してください。"
echo "・Javaビルダー"
echo "・ファセット・プロジェクト検証ビルダー"
echo "・Springプロジェクトビルダー"
echo "・Mavenプロジェクトビルダー"
echo "上記４つ以外のビルダーはチェックを外してください。（検証とタイトル空欄のもの）"
echo "エラーを一旦右クリックで全て削除し、プロジェクト＞クリーンでプロジェクトをビルドしなおしてください。"
echo
echo "# 起動について"
echo "Bootダッシュボードから起動します。"
echo "初回起動時は　SpringBootS2jdbcDemoApplication　を選択してください。"
echo
echo "# STSのセットアップについて" 
echo "## テキストファイルエンコードの設定"
echo "Ajaxレスポンスの日本語が文字化けする問題の対応"
echo "設定－一般－ワークスペース：テキスト・ファイル・エンコード：UTF-8"
echo 
echo "## STSにLombokプラグインをインストール"
echo "https://projectlombok.org/download.html からインストールしてください。"
echo 
echo "## pom.xmlで「ライフサイクル構成でカバーされていないプラグインの実行」というエラーが発生する場合"
echo "ビルドプラグインの svn-revision-number-maven-plugin で発生することがあります。"
echo "SVNチェックアウト時以外は不要なため、コメントアウトしてください。"
