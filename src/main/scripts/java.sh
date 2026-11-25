#!/bin/sh

jars="";
for i in `ls webapp/WEB-INF/lib/*.jar`
do
    jars=$jars":"$i;
done

cp=webapp/WEB-INF/classes:$jars

echo $JAVA_HOME/bin/java -cp $cp $*
$JAVA_HOME/bin/java -cp $cp $*
