%~d0
cd %~p0

mkdir SaigaiTaskJS

mkdir SaigaiTaskJS\lib
xcopy /S /Y ..\lib SaigaiTaskJS\lib

mkdir SaigaiTaskJS\css
xcopy /S /Y ..\css SaigaiTaskJS\css
copy ..\LICENSE.txt SaigaiTaskJS\

copy SaigaiTask.js SaigaiTaskJS\
copy SaigaiTask-debug-all.js SaigaiTaskJS\
