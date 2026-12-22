#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
export JAVA_HOME="$(/usr/libexec/java_home -v 21)"
export PATH="$JAVA_HOME/bin:$PATH"
./mvnw -q -DskipTests test-compile dependency:build-classpath -Dmdep.includeScope=test -Dmdep.outputFile=target/presentation-classpath.txt
exec "$JAVA_HOME/bin/java" -Duser.timezone=Asia/Phnom_Penh -cp "target/test-classes:target/classes:$(cat target/presentation-classpath.txt)" com.sums.university.support.PresentationDemoApplication "$@"
