#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "${BASH_SOURCE[0]}")"
source scripts/dependencies.sh

if [[ ! -f out/app.jar ]]; then
  printf 'Сначала выполните ./build.sh\n' >&2
  exit 1
fi

jacoco_version=0.8.13
agent=libs/jacocoagent.jar
cli=libs/jacococli.jar
fetch_dependency "$agent" "org/jacoco/org.jacoco.agent/$jacoco_version/org.jacoco.agent-$jacoco_version-runtime.jar"
fetch_dependency "$cli" "org/jacoco/org.jacoco.cli/$jacoco_version/org.jacoco.cli-$jacoco_version-nodeps.jar"

stage="$(mktemp -d out/.coverage.XXXXXX)"
trap 'rm -rf -- "$stage"' EXIT
mkdir -p "$stage/classes"

# Все процессы тестов дописывают данные в один отчёт; агент инструментирует только код проекта.
LAB_JACOCO_AGENT_OPTION="-javaagent:$agent=destfile=$stage/jacoco.exec,includes=MainKt:application.*:domain.*:infrastructure.*:presentation.*" bash ./test.sh

# JaCoCo сверяет классы с тем же JAR, который выполнялся при тестировании.
app_jar="$PWD/out/app.jar"
(
  cd "$stage/classes"
  jar xf "$app_jar" MainKt.class application domain infrastructure presentation
)
java -jar "$cli" report "$stage/jacoco.exec" \
  --classfiles "$stage/classes" --sourcefiles src/main/kotlin --xml "$stage/jacoco.xml"

mkdir -p out/coverage
rm -rf -- out/coverage/classes
mv -- "$stage/classes" "$stage/jacoco.xml" out/coverage/
printf 'Отчёт покрытия: out/coverage/jacoco.xml\n'
