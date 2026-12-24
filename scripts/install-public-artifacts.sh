#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
CACHE="${REDBIRD_ARTIFACT_CACHE:-$HOME/.cache/redbird-artifacts}"
mkdir -p "$CACHE"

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

install_artifact() {
  local file="$1"
  local group="$2"
  local artifact="$3"
  local version="$4"
  "$MVN_BIN" -q -B org.apache.maven.plugins:maven-install-plugin:3.1.2:install-file \
    -Dfile="$file" -DgroupId="$group" -DartifactId="$artifact" -Dversion="$version" \
    -Dpackaging=jar -DgeneratePom=true
}

download_checked() {
  local url="$1"
  local target="$2"
  local expected="$3"
  if [ -f "$target" ] && [ "$(sha256sum "$target" | cut -d' ' -f1)" = "$expected" ]; then
    return
  fi
  curl -fsSL -o "$target.part" "$url"
  local actual
  actual="$(sha256sum "$target.part" | cut -d' ' -f1)"
  if [ "$actual" != "$expected" ]; then
    rm -f "$target.part"
    echo "checksum mismatch for $url: $actual" >&2
    exit 1
  fi
  mv "$target.part" "$target"
}

resolve_paper() {
  local minecraft="$1"
  local url="$2"
  local checksum="$3"
  local output="$4"
  local paperclip="$CACHE/paper-$minecraft-paperclip.jar"
  download_checked "$url" "$paperclip" "$checksum"
  if [ -f "$output" ]; then
    return
  fi
  local work
  work="$(mktemp -d)"
  printf 'eula=false\n' > "$work/eula.txt"
  (
    cd "$work"
    timeout 120 "$JAVA_HOME/bin/java" -Xms128M -Xmx512M -jar "$paperclip" nogui > paperclip.log 2>&1 || true
  )
  local patched="$work/cache/patched_$minecraft.jar"
  if [ ! -f "$patched" ]; then
    echo "paperclip did not produce $patched" >&2
    cat "$work/paperclip.log" >&2 || true
    rm -rf "$work"
    exit 1
  fi
  cp "$patched" "$output"
  rm -rf "$work"
}

PAPER_188="$CACHE/paper-1.8.8-445-patched.jar"
resolve_paper 1.8.8 \
  "https://fill-data.papermc.io/v1/objects/7ff6d2cec671ef0d95b3723b5c92890118fb882d73b7f8fa0a2cd31d97c55f86/paper-1.8.8-445.jar" \
  "7ff6d2cec671ef0d95b3723b5c92890118fb882d73b7f8fa0a2cd31d97c55f86" \
  "$PAPER_188"

PAPER_1710="$CACHE/paper-1.7.10-2025-patched.jar"
resolve_paper 1.7.10 \
  "https://fill-data.papermc.io/v1/objects/33772078d92e9dbb027602da016524ef29af5b4c12eaddac1fe2465b01108185/paper-1.7.10-2025.jar" \
  "33772078d92e9dbb027602da016524ef29af5b4c12eaddac1fe2465b01108185" \
  "$PAPER_1710"

install_artifact "$PAPER_188" org.spigotmc spigot-8 1.8.8
install_artifact "$PAPER_1710" org.spigotmc spigot 1.7-Custom

VAULT="$CACHE/VaultAPI-1.7.jar"
download_checked "https://jitpack.io/com/github/MilkBowl/VaultAPI/1.7/VaultAPI-1.7.jar" "$VAULT" \
  "47f6a400a8ab22012e6a320f7bfc63621ce4a246e1c60502ff7fc91d532d2601"
install_artifact "$VAULT" net.milkbowl vault 1.7.2

LUNAR="$CACHE/LunarClient-BukkitAPI-1.0.1.jar"
download_checked "https://jitpack.io/com/github/LunarClient/BukkitAPI/v1.0.1/BukkitAPI-v1.0.1.jar" "$LUNAR" \
  "2026b9d02711342adab7ab330c13f3f95975092c76ece41cb7da9cedc0cada86"
install_artifact "$LUNAR" com.lunarclient bukkitapi 1.0-SNAPSHOT

PEX_DEFAULT="/home/andresq/Descargas/HCF/plugins/PermissionsEx-1.23.4.jar"
PEX="${PEX_JAR:-$PEX_DEFAULT}"
if [ ! -f "$PEX" ]; then
  echo "PermissionsEx 1.23.4 jar not found; set PEX_JAR" >&2
  exit 1
fi
install_artifact "$PEX" ru.tehkode pex 1.0

echo "public artifacts installed"
