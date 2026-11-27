#!/bin/sh
#
# Gradle start up script for POSIX. Launches the Gradle wrapper, which downloads the
# distribution named in gradle/wrapper/gradle-wrapper.properties and runs the build.
#

APP_HOME=$( cd "${0%"${0##*/}"}." > /dev/null && pwd -P ) || exit
APP_BASE_NAME=${0##*/}

warn () { echo "$*"; } >&2
die () { echo; echo "$*"; echo; exit 1; } >&2

if [ -n "$JAVA_HOME" ]; then
    if [ -x "$JAVA_HOME/jre/sh/java" ]; then
        JAVACMD=$JAVA_HOME/jre/sh/java
    else
        JAVACMD=$JAVA_HOME/bin/java
    fi
    [ -x "$JAVACMD" ] || die "ERROR: JAVA_HOME is set to an invalid directory: $JAVA_HOME"
else
    JAVACMD=java
    command -v java > /dev/null 2>&1 || die "ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH."
fi

CLASSPATH=$APP_HOME/gradle/wrapper/gradle-wrapper.jar

exec "$JAVACMD" \
    -Dorg.gradle.appname="$APP_BASE_NAME" \
    -classpath "$CLASSPATH" \
    org.gradle.wrapper.GradleWrapperMain \
    "$@"
