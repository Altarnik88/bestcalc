#!/bin/sh
#
# Minimal POSIX Gradle wrapper launcher. It starts the wrapper jar in
# gradle/wrapper, which downloads the Gradle version pinned in
# gradle/wrapper/gradle-wrapper.properties.
#
app_path=$0
while [ -h "$app_path" ]; do
    ls=$(ls -ld -- "$app_path")
    link=${ls#*' -> '}
    case $link in
        /*) app_path=$link ;;
        *) app_path=${app_path%/*}/$link ;;
    esac
done
APP_HOME=$(cd "${app_path%/*}" > /dev/null && pwd -P) || exit

if [ -n "$JAVA_HOME" ]; then
    JAVACMD=$JAVA_HOME/bin/java
else
    JAVACMD=java
fi
if ! command -v "$JAVACMD" > /dev/null 2>&1; then
    echo "ERROR: java not found. Install JDK 17 and set JAVA_HOME." >&2
    exit 1
fi

CLASSPATH=$APP_HOME/gradle/wrapper/gradle-wrapper.jar
exec "$JAVACMD" -Xmx64m -Xms64m -Dorg.gradle.appname=gradlew $JAVA_OPTS $GRADLE_OPTS \
    -classpath "$CLASSPATH" org.gradle.wrapper.GradleWrapperMain "$@"
