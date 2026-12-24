#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

if [ -z "${JAVA_HOME:-}" ]; then
  if [ -x /home/andresq/.local/toolchains/jdk8/bin/javac ]; then
    export JAVA_HOME=/home/andresq/.local/toolchains/jdk8
  else
    echo "JAVA_HOME must point to JDK 8" >&2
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

"$ROOT/scripts/install-public-artifacts.sh"
"$ROOT/scripts/install-compile-artifacts.sh"
"$MVN_BIN" -B -DskipTests -f "$ROOT/pom.xml" clean package
sha256sum "$ROOT/target/Lazarus.jar"
