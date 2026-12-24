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

La VPS ya usa `127.0.0.1:25575`, por lo que el checkout remoto de `verification/real_server/servers.json` usa `25580` (juego) y `25585` (RCON) para `smoke.js` y `player_cli.js`. El runner de escenarios no reutiliza esos puertos: elige puertos libres únicos por plantilla y por escenario, y el fixture fija `server-ip=127.0.0.1` para que juego y RCON escuchen sólo en loopback. Las trazas doradas no incluyen puertos.

No se debe confirmar el cambio de puertos de `servers.json` en Git para el entorno local.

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
node verification/scenarios/runner.js \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

La ejecución completa tarda alrededor de 8–9 minutos. El resultado debe ser `56/56 PASS` (28 escenarios en Paper 1.8.8 y 28 en PaperSpigot 1.7.10). El timeout de 20 s acota el costo de la carrera de arranque RCON de Paper 1.8.8, que el runner reintenta hasta tres veces.

Resultado verificado el 2026-12-24 con el JAR de Redbird (`sha256 8a596dab...`): Paper 1.8.8 28/28, Spigot 1.7.10 28/28, total 56/56 en 512,0 s.

## Suite `profiles`

```bash
node verification/scenarios/runner.js --suite profiles \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

Dorados del legado generados en la VPS (12/12 GOLDEN, 171,6 s); control del legado 12/12 PASS (198,3 s). Con el JAR de Redbird del corte de Profiles (`sha256 d5e29f8b...`): Paper 1.8.8 6/6, Spigot 1.7.10 6/6, total 12/12 PASS en 173,2 s. La regresión posterior de Kits dio 56/56 PASS en 435,9 s. `mvn test` en la VPS: 148/148.

## Suite `economy`

```bash
node verification/scenarios/runner.js --suite economy \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

Dorados del legado: 18/18 GOLDEN (217,9 s); control del legado 18/18 PASS (243,8 s). Con el JAR de Redbird del corte de Economy (`sha256 de0dbb2adecfec2af2ee9d281c445df433adefb1f21c9e16cfe258acf6f82371`): 18/18 PASS en 269,0 s. Regresiones: Profiles 12/12 PASS (172,3 s) y Kits 56/56 PASS (514,1 s). `mvn test` en la VPS: 185/185 (Mockito 3.12.4 añadido solo para pruebas).

## Suite `signshops`

```bash
node verification/scenarios/runner.js --suite signshops \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite. Dorados del legado: 22/22 GOLDEN (249,7 s); control del legado 22/22 PASS (249,5 s). Con el JAR de Redbird del corte SignShop (`sha256 11af12f61472fcea0bec369651f4cde70d1a1f343e923c4dc8b8d79c24a5d0be`): 22/22 PASS en 224,1 s. Regresiones: Economy 18/18 PASS (244,1 s), Profiles 12/12 PASS (198,3 s), Kits 56/56 PASS (460,5 s). `mvn test` en la VPS: 223/223.

## Suite `schedule`

```bash
node verification/scenarios/runner.js --suite schedule \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

Dorados del legado: 20/20 GOLDEN (Paper 150,4 s, Spigot 105,6 s, total 256,0 s); control del legado 20/20 PASS (232,6 s). Con el JAR de Redbird del corte Schedule (`sha256 8d9c3a32eef7dfc9822100dbdd07f61d31542f4b3cc89edaeb7300451088d295`): 20/20 PASS en 206,2 s. `mvn test` en la VPS: 277/277.

## Limpieza

Al terminar no deben quedar procesos `node verification/scenarios/runner.js` ni servidores Java de los fixtures. Los directorios temporales viven bajo `verification/out/` (ignorado por Git).
