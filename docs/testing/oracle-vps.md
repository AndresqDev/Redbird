# Ejecución pesada en la VPS Oracle

- Fecha: 2026-12-24
- Host: `ssh main` (`lmgg2006`, kernel Oracle, `aarch64`, 4 vCPU, 24 GB RAM)
- Directorio remoto: `/home/andresq/IdeaProjects/Redbird`

Las compilaciones completas, los servidores de prueba y las pasadas de escenarios se ejecutan en esta VPS para no cargar la máquina local.

## Toolchain remoto

- JDK 8 Temurin `1.8.0_514` para `aarch64` en `/home/andresq/.local/toolchains/jdk8`.
- Maven 3.9.9 en `/home/andresq/.local/maven/apache-maven-3.9.9`.
- Node `v24.21.0` y npm del sistema.
- Dependencias Node instaladas con `npm ci` en `verification/real_server` (ignoradas por Git).

## Puertos

La VPS ya usa `127.0.0.1:25575`, por lo que el checkout remoto de `verification/real_server/servers.json` usa:

- Juego: `25580`
- RCON: `25585`

Las trazas doradas no incluyen puertos, así que la comparación es independiente de este cambio local del remoto. No se debe confirmar ese cambio en Git para el entorno local.

El fixture escribe `server-ip=127.0.0.1` en `server.properties` para que tanto el puerto de juego como RCON escuchen solo en loopback y no queden expuestos a escaneos de Internet durante las pruebas.

## Preparación remota

```bash
ssh main
cd ~/IdeaProjects/Redbird
export PEX_JAR=$HOME/.cache/redbird-artifacts/PermissionsEx-1.23.4.jar
./scripts/build-baseline.sh
export JAVA_HOME=$HOME/.local/toolchains/jdk8
export PATH="$JAVA_HOME/bin:$HOME/.local/maven/apache-maven-3.9.9/bin:$PATH"
mvn -q -B -f verification/harness-plugin/pom.xml package
cd verification/real_server && npm ci --no-audit --no-fund && cd ../..
```

El build remoto usa los JARs de servidor copiados desde local en `/home/andresq/IdeaProjects/redbird-test-servers` y el JAR legado en `/home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar`.

## Comparación de escenarios

```bash
cd ~/IdeaProjects/Redbird
nohup node verification/scenarios/runner.js \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all > /tmp/redbird-kits-redbird.log 2>&1 &
```

La ejecución completa tarda alrededor de 8–9 minutos. El resultado debe ser `56/56 PASS` (28 escenarios en Paper 1.8.8 y 28 en PaperSpigot 1.7.10).

## Limpieza

Al terminar no deben quedar procesos `node verification/scenarios/runner.js` ni servidores Java de los fixtures. Los directorios temporales viven bajo `verification/out/` (ignorado por Git).
