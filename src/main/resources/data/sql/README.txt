
このディレクトリについて
------------------------
2014年3月31日 に公開したバージョンのDBをV1として,
DBの変更をバージョン付けしたSQLファイルに保存する.


DB自動更新の仕組み
------------------
Flyway というモジュールを使っています。
Tomcat 起動時に InitService.initDatabase() によって、
更新用SQLディレクトリにあるSQLがファイル名のバージョン番号によって
順番に実行されていきます。
http://flywaydb.org/documentation/api/

インストールの初回起動ログ(saigaitask.log)
> [INFO ] 2015/02/25 11:34:00 [localhost-startStop-1] startup
> [INFO ] 2015/02/25 11:34:00 [localhost-startStop-1] データベースの初期化
> [INFO ] 2015/02/25 11:34:01 [localhost-startStop-1] DBバージョンベースライン: 0.0
> [INFO ] 2015/02/25 11:34:27 [localhost-startStop-1] DBバージョン: 0.0->1.1.12
> [INFO ] 2015/02/25 11:34:27 [localhost-startStop-1] 管理画面のサイドメニューを更新しました.
> [INFO ] 2015/02/25 11:34:27 [localhost-startStop-1] eコミJarライブラリ DBバージョン: 2.1.6
> [INFO ] 2015/02/25 11:34:27 [localhost-startStop-1] eコミDBバージョン: 2.1.6
> [INFO ] 2015/02/25 11:34:27 [localhost-startStop-1] 対応しているeコミマップです。
> [INFO ] 2015/02/25 11:34:27 [localhost-startStop-1] eコミディレクトリ: /home/map/webpapps/map

更新用SQLは下記のディレクトリに配置してください。
　src/main/resources/data/sql

SQLファイル名はFlywayに従って下記のようにお願いします。
　V<バージョン>__<説明>.sql

バージョン付けは、危機管理クラウドのリリースバージョンでSQLを作ってください。
（例）v1.0(市町村版)
　V1__Base_20140331.sql

もし、更新用SQLが複数ある場合は、さらにマイナーバージョンを付加してください。
（例）v1.1(都道府県版)
　V1_1_1__Add_disastersummary.sql
　V1_1_2__Add_publiccommons.sql



開発方法
-----------
開発についてお願いが２点あります。（追加作業１、追加作業２）

開発用の設定ファイルでは、DB自動更新(dbMigration)は無効にしてありますので、
Tomcat起動時のDB自動更新は実行されないようにしています。
src/main/resources/app.dicon
>   <component name="initService" class="jp.ecom_plat.saigaitask.service.InitService">
>       <initMethod name="init">
>           <!-- dbMigration --><arg>false</arg>
>       </initMethod>
>       <destroyMethod name="destroy" />
>   </component>
※ mvn package で作成した warファイルではDB自動更新は有効になります

今まで通りDB変更はメールでアナウンスし、
開発者が手動でSQLの実行をお願いします。
それと今回から更新用SQLの作成(※追加作業１）をお願いします。

開発段階では、ブランチをきるタイミングなどで、
更新用SQLのバージョン付けに迷うかもしれません。
開発中は適当な番号付けをして、
リリースの段階（trunkにマージする段階）で、
マージする更新用SQLが、trunkにすでにある更新用SQLのバージョンよりも新しくなるように
更新用SQLのバージョン調整を忘れずに行う(※追加作業２）ようお願いいたします。

更新用SQLは、JDBCが対応していないCOPY文の使用は避けて、
INSERT文を使用するようにお願いします。



多言語化用DB更新SQL
--------------------
別のテーブル定義変更とは混ぜずに
multilangmes_info のレコード追加は必ず別ファイルで用意する。

防災科研クラウドサーバはリリースを待たずに
開発途中のバージョンで更新をかけることがあります。
そのときに multilangmes_info のレコードを丸ごといれかえる必要が出てくるためです。

ファイル名はわかりやすくするため、
「Add_multilangmes_XXX」といったファイル名にする。
例：Vバージョン__Add_multilangmes_XXX.sql
　　V1_4_11__Add_multilangmes_lasterdataupload.sql

リストアする場合は下記のように実行します。
  echo "DROP TABLE multilangmes_info;" | cat - V1_4_2_* V1_4_11_* V1_4_13_* V1_4_16_* V2_0_1_* | psql -U postgres ecommap_saigaitask




エラーについて
--------------

エラーメッセージ
> Caused by: org.flywaydb.core.api.FlywayException: Validate failed. Found differences between applied migrations and available migrations: Migration on the classpath has not been applied to database: 1.1.13
都道府県対応版(v1.1) で本来は v1.1.13 としてDB更新されるはずだったが、
ファイル名の先頭が大文字ではなく、小文字のvになっていたため反映されなかった。
すでに V1.1.14 は反映されているため、 V1.1.15 として再度、発行した。
都道府県対応版(v1.1) からバージョンアップする場合、V1.1.13 があると上記のエラーが出てしまう。
そのため、V1.1.13 は欠番として、ファイルだけ残しておく。
