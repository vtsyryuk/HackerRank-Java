#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
build=build
mkdir -p "$build"/{deps,main,test}
fetch() {
    local path="$1" target="$build/deps/${1##*/}"
    if [[ ! -s "$target" ]]; then
        curl -fsSL --retry 2 "${MAVEN_CENTRAL:-https://repo.maven.apache.org/maven2}/$path" -o "$target.tmp"
        mv "$target.tmp" "$target"
    fi
}
fetch org/junit/platform/junit-platform-console-standalone/1.11.4/junit-platform-console-standalone-1.11.4.jar
fetch org/jacoco/org.jacoco.agent/0.8.13/org.jacoco.agent-0.8.13-runtime.jar
fetch org/jacoco/org.jacoco.cli/0.8.13/org.jacoco.cli-0.8.13-nodeps.jar
junit="$build/deps/junit-platform-console-standalone-1.11.4.jar"
rm -rf "$build/main" "$build/test"
mkdir -p "$build"/{main,test}
javac --release 17 -d "$build/main" src/main/java/prep/*.java
javac --release 17 -cp "$junit:$build/main" -d "$build/test" src/test/java/prep/*.java
java -javaagent:"$build/deps/org.jacoco.agent-0.8.13-runtime.jar=destfile=$build/jacoco.exec,append=false" \
    -jar "$junit" execute --class-path "$build/main:$build/test" --scan-class-path --fail-if-no-tests
java -jar "$build/deps/org.jacoco.cli-0.8.13-nodeps.jar" report "$build/jacoco.exec" \
    --classfiles "$build/main" --sourcefiles src/main/java --html "$build/coverage" --xml "$build/coverage.xml"
python3 - "$build/coverage.xml" <<'PY'
import sys
import xml.etree.ElementTree as ET
report = ET.parse(sys.argv[1]).getroot()
for counter in report.findall('counter'):
    if counter.attrib['type'] in ('LINE', 'BRANCH'):
        print(counter.attrib)
        if int(counter.attrib['missed']):
            sys.exit(1)
PY
