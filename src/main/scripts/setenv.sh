# @see /etc/systemd/system/tomcat11.service
# JAVA_HOME, CATALINA_HOME, UMASK, CATALINA_PID

## JAVA Options
MEM_OPTS="-server -Xms2g -Xmx2g -XX:MaxGCPauseMillis=200 -XX:MetaspaceSize=256m -XX:MaxMetaspaceSize=512m"
GC_OPTS="-XX:+UseZGC -XX:+ZGenerational -Xlog:gc*:file=${CATALINA_HOME}/logs/gc.log:time,uptime,level,tags:filecount=10,filesize=1M"
#GC_OPTS="${GC_OPTS} -XX:+HeapDumpOnOutOfMemoryError"

#LOCALE_OPTS="-Duser.language=ja -Duser.country=JP"
export JAVA_OPTS="${MEM_OPTS} -XX:-OmitStackTraceInFastThrow ${GC_OPTS} ${LOCALE_OPTS}"

# ecommap option
export JAVA_OPTS="${JAVA_OPTS} -Djava.awt.headless=true"

## CATALINA Options
#JMX_OPTS="-Dcom.sun.management.jmxremote=true -Dcom.sun.management.jmxremote.port=1099 -Dcom.sun.management.jmxremote.ssl=false -Dcom.sun.management.jmxremote.authenticate=false"
#JPDA_OPTS="-agentlib:jdwp=transport=dt_socket,address=8000,server=y,suspend=n"
export CATALINA_OPTS="-Djava.security.egd=file:/dev/./urandom ${JMX_OPTS} ${JPDA_OPTS}"
