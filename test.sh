#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "${BASH_SOURCE[0]}")"
source scripts/dependencies.sh

if [[ ! -f out/app.jar ]]; then
  printf 'Сначала выполните ./build.sh\n' >&2
  exit 1
fi

junit_jar=libs/junit-platform-console-standalone-1.11.4.jar
fetch_dependency "$junit_jar" org/junit/platform/junit-platform-console-standalone/1.11.4/junit-platform-console-standalone-1.11.4.jar

check_imports() {
  local folder="src/main/kotlin/$1"
  local forbidden="$2"
  local status=0
  if [[ ! -d "$folder" ]]; then
    printf 'FAIL: каталог слоя не найден: %s\n' "$folder" >&2
    exit 1
  fi
  grep -rE --include='*.kt' "^[[:space:]]*import[[:space:]]+($forbidden)" "$folder" || status=$?
  case "$status" in
    0) printf 'FAIL: недопустимая зависимость в %s\n' "$folder" >&2; exit 1 ;;
    1) ;;
    *) printf 'FAIL: не удалось проверить импорты в %s\n' "$folder" >&2; exit "$status" ;;
  esac
}
check_imports domain '(application|infrastructure|presentation)\.|java\.|kotlinx\.'
check_imports application '(infrastructure|presentation)\.|java\.|kotlinx\.'
check_imports presentation 'infrastructure\.'
check_imports infrastructure 'presentation\.'
printf 'Правила зависимостей между слоями соблюдены.\n'

java_options=()
if [[ -n "${LAB_JACOCO_AGENT_OPTION:-}" ]]; then
  java_options+=("$LAB_JACOCO_AGENT_OPTION")
fi

stage="$(mktemp -d out/.test.XXXXXX)"
trap 'rm -rf -- "$stage"' EXIT
kotlinc src/test/kotlin -jvm-target 11 -cp "out/app.jar:$junit_jar" -d "$stage/tests.jar"
java "${java_options[@]}" -jar "$junit_jar" execute --disable-ansi-colors --disable-banner --details summary \
  --class-path "out/app.jar:$stage/tests.jar" --scan-class-path "$stage/tests.jar" --fail-if-no-tests

pass=0
total=0
check() {
  local expected="$1"
  local description="$2"
  local actual=0
  shift 2
  total=$((total + 1))
  java "${java_options[@]}" -jar out/app.jar "$@" >"$stage/cli.log" 2>&1 || actual=$?
  if [[ "$actual" -eq "$expected" ]]; then
    printf 'OK   %s\n' "$description"
    pass=$((pass + 1))
  else
    printf 'FAIL %s (ожидалось %s, получено %s)\n' "$description" "$expected" "$actual"
    cat "$stage/cli.log"
  fi
}

alice=(--login alice --password qwerty)
bob=(--login bob --password 12345)
carol=(--login carol --password secret)

check 0 'alice читает ресурс по унаследованному праву' "${alice[@]}" -a read -r A.B.C -v 10
check 1 'длинный флаг справки' --help
check 1 'короткий флаг справки' -h
check 2 'неверный пароль' -l alice -p wrong -a read -r A -v 1
check 3 'несуществующий логин' -l nobody -p wrong -a read -r A -v 1
check 4 'неизвестное действие' "${alice[@]}" -a fly -r A -v 1
check 5 'bob не может писать в A.B.C' "${bob[@]}" -a write -r A.B.C -v 1
check 6 'несуществующий ресурс' "${alice[@]}" -a read -r A.B.X -v 1
check 7 'неверный символ в сегменте' "${alice[@]}" -a read -r A.B-C -v 1
check 8 'лимит вложенного ресурса превышен' "${alice[@]}" -a read -r A.B.C -v 11
check 0 'alice выполняет действие на A.B' "${alice[@]}" -a execute -r A.B -v 50
check 0 'bob читает A' "${bob[@]}" -a read -r A -v 100
check 0 'carol наследует запись в D.E' "${carol[@]}" -a write -r D.E -v 20
check 0 'alice наследует execute в A.B.C' "${alice[@]}" -a execute -r A.B.C -v 0
check 7 'пропущен обязательный параметр' "${alice[@]}" -a read -r A
check 7 'отрицательный объём' "${alice[@]}" -a read -r A -v -1
check 7 'пустой сегмент пути' "${alice[@]}" -a read -r A..B -v 1
check 0 'действие в верхнем регистре' "${alice[@]}" -a READ -r A -v 1
check 5 'права другой ветки отсутствуют' "${alice[@]}" -a read -r D -v 1
check 8 'лимит дочернего ресурса D.E' "${carol[@]}" -a write -r D.E -v 21
check 7 'формат проверяется до действия' "${alice[@]}" -a fly -r A..B -v 1
check 4 'действие проверяется до логина' -l nobody -p wrong -a fly -r A -v 1
check 2 'пароль проверяется до существования ресурса' -l alice -p wrong -a read -r X -v 1
check 5 'права проверяются раньше лимита' "${bob[@]}" -a write -r A.B.C -v 11
check 127 'неизвестная опция обрабатывается kotlinx-cli' --unknown
check 127 'нецелый объём обрабатывается kotlinx-cli' "${alice[@]}" -a read -r A -v abc

printf '%s/%s проверок CLI прошло.\n' "$pass" "$total"
[[ "$pass" -eq "$total" ]]
