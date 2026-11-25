#! /bin/bash

# SaigaiTask.js を圧縮します。


SCRIPT_DIR=$(cd $(dirname ${BASH_SOURCE:-$0}); pwd)
cd ${SCRIPT_DIR}
#cd /usr/local/apache-tomcat-7/webapps/SaigaiTask/js/SaigaiTaskJS/build/

# RHEL9 python/python3/python3.9
# RHEL8 python2/python2.7/python3/python3.6
# RHEL7 python/python2/python2.7
python3 --version >/dev/null 2>&1 && alias python=python3
# OL8 python3/python3.9  非対応:python3.11
python3.9 --version >/dev/null 2>&1 && alias python=python3.9
python2 --version >/dev/null 2>&1 && alias python=python2

build_py="build.py"
python --version | grep "Python 3" > /dev/null && build_py="build.py3"

echo "compress $(pwd)/SaigaiTask.js,"
python $build_py full SaigaiTask.min.js
echo "merge only $(pwd)/SaigaiTask-debug-all.js"
python $build_py -c none full SaigaiTask-debug-all.js

cd ../lib

mkdir -p backup

bkdate=$(date +%Y%m%d%H%M)
echo "backup $(pwd)/backup/SaigaiTask-BAK-${bkdate}.js, $(pwd)/backup/SaigaiTask-debug-all-BAK-${bkdate}.js"
mv SaigaiTask.js  backup/SaigaiTask-BAK-$bkdate.js
mv SaigaiTask-debug-all.js backup/SaigaiTask-debug-all-BAK-$bkdate.js

echo "replace $(pwd)/SaigaiTask.js, $(pwd)/SaigaiTask-debug-all.js"
cp -p ../build/SaigaiTask.min.js SaigaiTask.js
cp -p ../build/SaigaiTask-debug-all.js SaigaiTask-debug-all.js
