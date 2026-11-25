#! /bin/bash

SCRIPT_DIR=$(cd $(dirname ${BASH_SOURCE:-$0}); pwd)
SAIGAITASK_HOME=$(cd $SCRIPT_DIR; cd ../..; pwd)
TOMCAT_HOME=$(cd $SAIGAITASK_HOME; cd ../..; pwd)

if [ -z "${TOMCAT_HOME}" ] ;then
    echo "TOMCAT_HOME required"
    exit 1
fi

#unzip_shapefile2104345486856211447
find ${TOMCAT_HOME}/temp/ -name 'unzip_*' -mtime +30 | xargs --no-run-if-empty rm -vrf 1> /dev/null

#setupper-import-5017272412816382422
find ${TOMCAT_HOME}/temp/ -name 'setupper-import-*' -mtime +30 | xargs --no-run-if-empty rm -vrf 1> /dev/null

#saigaitask-export-V2.3a-localgovinfoid170-20190319111222
find ${TOMCAT_HOME}/temp/ -name 'saigaitask-export-*' -mtime +30 | xargs --no-run-if-empty rm -vrf 1> /dev/null

#map_restore_8976517212623984513
find ${TOMCAT_HOME}/temp/ -name 'map_restore_*' -mtime +30 | xargs --no-run-if-empty rm -vrf 1> /dev/null

#MapBackup-8277637219939517960.zip
find ${TOMCAT_HOME}/temp/ -name 'MapBackup-*.zip' -mtime +30 | xargs --no-run-if-empty rm -vrf 1> /dev/null

#ecommap5392626295662752939.pdf
find ${TOMCAT_HOME}/temp/ -name 'ecommap*.pdf' -mtime +30 | xargs --no-run-if-empty rm -vrf 1> /dev/null

#report_6080716334615701057csv
find ${TOMCAT_HOME}/temp/ -name 'report_*csv' -mtime +30 | xargs --no-run-if-empty rm -vrf 1> /dev/null

#saigaitask-exceltemplate-localgovinfoid184
find ${TOMCAT_HOME}/temp/ -name 'saigaitask-exceltemplate-localgovinfoid*' -mtime +30 | xargs --no-run-if-empty rm -vrf 1> /dev/null

#dda96c2e-2ab0-4851-b334-51a4723cb6ce
find ${TOMCAT_HOME}/temp/ -name "*-*-*-*-*" -type d -empty -mtime +30 | xargs --no-run-if-empty rm -vrf 1> /dev/null

