#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
STUB_ROOT="$ROOT/build-support/stubs"

if [ -z "${JAVA_HOME:-}" ]; then
  if [ -x /home/andresq/.local/toolchains/jdk8/bin/javac ]; then
    export JAVA_HOME=/home/andresq/.local/toolchains/jdk8
  elif command -v javac >/dev/null 2>&1; then
    JAVA_HOME="$(dirname "$(dirname "$(command -v javac)")")"
    export JAVA_HOME
  else
    echo "javac not found" >&2
    exit 1
  fi
fi
export PATH="$JAVA_HOME/bin:$PATH"

if [ -n "${MVN:-}" ]; then
  MVN_BIN="$MVN"
elif [ -x /home/andresq/.local/maven/apache-maven-3.9.9/bin/mvn ]; then
  MVN_BIN=/home/andresq/.local/maven/apache-maven-3.9.9/bin/mvn
else
  MVN_BIN="$(command -v mvn)"
fi

SPIGOT8_JAR="${SPIGOT8_JAR:-$HOME/.m2/repository/org/spigotmc/spigot-8/1.8.8/spigot-8-1.8.8.jar}"
if [ ! -f "$SPIGOT8_JAR" ]; then
  echo "missing spigot-8 jar: $SPIGOT8_JAR" >&2
  exit 1
fi

TMP_DIR="$(mktemp -d)"
trap 'rm -rf "$TMP_DIR"' EXIT

install_stub() {
  local dir="$1"
  local group="$2"
  local artifact="$3"
  local version="$4"
  local classes="$TMP_DIR/classes/$artifact-$version"
  local jarfile="$TMP_DIR/jars/$artifact-$version.jar"

  rm -rf "$classes"
  mkdir -p "$classes" "$(dirname "$jarfile")"

  find "$STUB_ROOT/$dir" -name '*.java' -print | sort | while IFS= read -r source; do
    printf '%s\0' "$source"
  done | xargs -0 "$JAVA_HOME/bin/javac" -source 1.8 -target 1.8 -encoding UTF-8 -cp "$SPIGOT8_JAR" -d "$classes"

  "$JAVA_HOME/bin/jar" cf "$jarfile" -C "$classes" .
  "$MVN_BIN" -q -o -B org.apache.maven.plugins:maven-install-plugin:3.1.2:install-file \
    -Dfile="$jarfile" \
    -DgroupId="$group" \
    -DartifactId="$artifact" \
    -Dversion="$version" \
    -Dpackaging=jar \
    -DgeneratePom=true
}

install_stub spigot-api org.spigotmc spigot-api 1.7-Custom
install_stub groupmanager org.anjocaido groupmanager 1.0
install_stub atom-api com.broustudio atom-api 1.0
install_stub mcore me.abhi mcore 1.24
install_stub mizu-api com.broustudio mizu-api 1.0
install_stub ncore-api me.absurd nCore-api 1.0
install_stub powerfulperms com.gustav9797 powerfulperms 1.0
install_stub spark com.voltanemc spark 1.1
install_stub hestia me.quartz hestia 1.0
install_stub zpermissions org.tyrannyofheaven zpermissions 1.0
install_stub aquacore-api me.activated.core aquacore-api 1.0
install_stub zoot com.minexd zoot 1.0
install_stub core-api land.potion core-api 1.0
install_stub basic-api com.broustudio Basic-API 1.0
install_stub ultrapermissions me.TechsCode UltraPermissions 1.0
install_stub frozed-core club.frozed core 1.0
install_stub protocolsupport protocolsupport protocolsupport 1.0
install_stub viaversion us.myles viaversion 2.2.3
