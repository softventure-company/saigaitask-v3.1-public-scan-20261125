#!/bin/sh

SCRIPT_DIR=$(cd $(dirname ${BASH_SOURCE:-$0}); pwd)
cd $SCRIPT_DIR

######################################
# 共通設定
######################################

# Open-XedgeのURL
export SAIGAITASK_URL=http://localhost:8080/SaigaiTask

# 管理者(admin)のパスワード
export SAIGAITASK_ADMIN_PASSWORD=admin

######################################
# 自治体セットアッパー設定
######################################

#-------------------------------------
# 【システム設定】

# システム名称
export SAIGAITASK_INITSETUP_PARAM_SYSTEMNAME=Open-Xedge

# ドメイン名
export SAIGAITASK_INITSETUP_PARAM_DOMAIN=sip4d-sys2.example.org

# アラーム確認の間隔(秒)
export SAIGAITASK_INITSETUP_PARAM_ALARMINTERVAL=120

#-------------------------------------
# 【自治体情報】

## 自治体種別「県」の場合
## 自治体種別 1:県
#export SAIGAITASK_INITSETUP_PARAM_LOCALGOVTYPEID=1
## 県名
#export SAIGAITASK_INITSETUP_PARAM_PREF=OO県
## 県コード(地方公共団体コード 2桁)
#export SAIGAITASK_INITSETUP_PARAM_PREFCODE=00
## 備考
#export SAIGAITASK_INITSETUP_PARAM_NOTE=

## 自治体種別「市区町村」の場合
## 自治体種別 2:市区町村
#export SAIGAITASK_INITSETUP_PARAM_LOCALGOVTYPEID=2
## 県名
#export SAIGAITASK_INITSETUP_PARAM_PREF=OO県
## 県コード(地方公共団体コード 2桁)
#export SAIGAITASK_INITSETUP_PARAM_PREFCODE=00
## 市区町村名
#export SAIGAITASK_INITSETUP_PARAM_CITY=OO市
## 市区町村コード(地方公共団体コード 3桁)
#export SAIGAITASK_INITSETUP_PARAM_CITYCODE=000
## 備考
#export SAIGAITASK_INITSETUP_PARAM_NOTE=

# 自治体種別「その他」の場合
# 自治体種別 3:その他
export SAIGAITASK_INITSETUP_PARAM_LOCALGOVTYPEID=3
# 組織名
export SAIGAITASK_INITSETUP_PARAM_PREF=OO組織
# 備考
export SAIGAITASK_INITSETUP_PARAM_NOTE=


#-------------------------------------
# 【設定のインポート】

# インポート方法
# 0: インポートしない
# 1: 自治体設定とマスタマップのインポート
# 2: 自治体設定とマスタマップのインポートと、システムマスタの入れ替え
export SAIGAITASK_INITSETUP_PARAM_IMPORTMODE=1

# パスワード
# ※インポートで作成される『班』と『課』に対してパスワードを初期設定します。
export SAIGAITASK_INITSETUP_PARAM_PASSWORD=admin

# eコミマップユーザアカウント
# ※インポートで作成される『班』と『課』に対してeコミマップユーザアカウントを初期設定します。
export SAIGAITASK_INITSETUP_PARAM_ECOMUSER=admin

# 設定テンプレート
# インポートする場合は設定テンプレートのファイルパスを指定します。
export SAIGAITASK_INITSETUP_PARAM_TEMPLATEFILE=/tmp/saigaitask-export-V2.9.0b-localgovinfoid1-20240216165155.zip
#export SAIGAITASK_INITSETUP_PARAM_TEMPLATEFILE=/tmp/saigaitask-export-V2.8.0b-localgovinfoid1-20221223205903.zip

# マスタマップの復元先　0:新規作成の場合
export SAIGAITASK_INITSETUP_PARAM_RESTOREMODE=0
# サイト名称
export SAIGAITASK_INITSETUP_PARAM_SITENAME=

## マスタマップの復元先　1:選択の場合
#export SAIGAITASK_INITSETUP_PARAM_RESTOREMODE=1
## サイトID
#export SAIGAITASK_INITSETUP_PARAM_MAPRESTORECOMMUNITYID=0
## グループID
## グループIDを指定しない場合はサイト全体に復元されます。
#export SAIGAITASK_INITSETUP_PARAM_MAPRESTOREGROUPID=0

sh setupper.sh
