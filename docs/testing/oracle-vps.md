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

La ejecución completa tarda alrededor de 8–9 minutos. El resultado debe ser `56/56 PASS` (28 escenarios en Paper 1.8.8 y 28 en PaperSpigot 1.7.10). El timeout de 20 s acota el costo de la carrera de arranque RCON de Paper 1.8.8, que el runner reintenta hasta seis veces.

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

## Suite `loot`

```bash
node verification/scenarios/runner.js --suite loot \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

Dorados del legado: 16/16 GOLDEN (Paper 123,3 s, Spigot 127,5 s, total 250,8 s) tras añadir `chatDelayMs: 350` en los escenarios largos para evitar `disconnect.spam`; control del legado 16/16 PASS (275,0 s). Con el JAR de Redbird del corte Loot (`sha256 0990f50c9a6023d701cecbbee7f0d3571169f7ea6848a37570608081815e2468`): 16/16 PASS (Paper 97,2 s, Spigot 103,0 s, total 200,2 s). `mvn test` en la VPS: 318/318. Regresiones post-Loot con ese JAR: SignShops 22/22 PASS (250,6 s), Economy 18/18 PASS (267,1 s), Profiles 12/12 PASS (173,5 s), Kits 56/56 PASS (510,2 s) y Schedule 20/20 PASS (345,6 s).

## Suite `hologram`

```bash
node verification/scenarios/runner.js --suite hologram \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

Dorados del legado: 14/14 GOLDEN (Paper 7 escenarios; Spigot 7 escenarios; trazas idénticas entre servidores) tras subir `holo-usage-permissions` a `chatDelayMs: 800` para evitar `disconnect.spam`; control del legado 14/14 PASS (Paper 108,2 s, Spigot 114,5 s, total 222,6 s). Con el JAR de Redbird del corte Hologram (`sha256 21fdd629a127996e773875644a9812f24254e3f29a3e376199a45965316499ec`): 14/14 PASS (Paper 111,7 s, Spigot 112,1 s, total 223,8 s). `mvn test` en la VPS: 401/401. Regresiones post-Loot (JAR `0990f50c...`): SignShops 22/22, Economy 18/18, Profiles 12/12, Kits 56/56 y Schedule 20/20.

## Suite `staff`

```bash
node verification/scenarios/runner.js --suite staff \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite. Dorados del legado: 10/10 GOLDEN (5 escenarios por servidor, trazas idénticas entre Paper 1.8.8 y Spigot 1.7.10, `cross-server-diffs: []`). Control del legado 10/10 PASS en 225,8 s (Paper 97,1 s, Spigot 128,7 s). Con el JAR de Redbird del corte de Staff (`sha256 5bb08da808f0301553719ce2ad9f01e743c9fe958208314c854c3230869cc94b`): 10/10 PASS en 275,6 s (Paper 97,2 s, Spigot 178,3 s), sin diferencias. `mvn test` en la VPS: 467/467.

## Suite `deathban`

```bash
node verification/scenarios/runner.js --suite deathban \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite. Dorados del legado: 12/12 GOLDEN (6 escenarios por servidor; trazas idénticas entre Paper 1.8.8 y Spigot 1.7.10, `cross-server-diffs: []`; Paper 118,3 s, Spigot 154,0 s, total 272,4 s). Control legado 12/12 PASS en 266,5 s (Paper 118,3 s, Spigot 148,2 s). Con el JAR de Redbird del corte de Deathban (`sha256 a5786d7b763fde35cc3facc095822d3ce93bb7f89769bce20660721977719e4f`): 12/12 PASS en 242,9 s (Paper 119,1 s, Spigot 123,7 s), sin diferencias. `mvn test` en la VPS: 524/524.

## Suite `dtc`

```bash
node verification/scenarios/runner.js --suite dtc \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite. Dorados del legado: 6/6 GOLDEN (3 escenarios por servidor; trazas idénticas entre Paper 1.8.8 y Spigot 1.7.10, `cross-server-diffs: []`; Paper 69,5 s, Spigot 103,4 s, total 172,9 s). Control legado 6/6 PASS en 141,6 s (Paper 69,5 s, Spigot 72,1 s). Con el JAR de Redbird del corte de DTC (`sha256 e23481ffbf5135795b4d7426a2d9c9e141c252c2b0b477bfced42a46b2af1045`): 6/6 PASS en 142,6 s (Paper 69,8 s, Spigot 72,8 s), sin diferencias. `mvn test` en la VPS: 572/572.

## Suite `king`

```bash
node verification/scenarios/runner.js --suite king \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite. Dorados del legado: 6/6 GOLDEN (3 escenarios por servidor; trazas idénticas entre Paper 1.8.8 y Spigot 1.7.10, `cross-server-diffs: []`; Paper 42,4 s, Spigot 74,7 s, total 117,1 s). Control legado 6/6 PASS en 86,2 s (Paper 42,6 s, Spigot 43,6 s). Con el JAR de Redbird del corte de King (`sha256 b8a0ea3781b6486c10abb24c5c312dd948fceab9d4538273a8f94714cab13209`): 6/6 PASS en 86,4 s (Paper 42,9 s, Spigot 43,6 s), sin diferencias. `mvn test` en la VPS: 605/605.

## Suite `mountain`

```bash
node verification/scenarios/runner.js --suite mountain \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite. Dorados del legado: 4/4 GOLDEN (2 escenarios por servidor; trazas idénticas entre Paper 1.8.8 y Spigot 1.7.10, `cross-server-diffs: []`; Paper 90,7 s, Spigot 73,2 s, total 163,9 s). Control legado 4/4 PASS en 156,9 s (Paper 64,7 s, Spigot 92,2 s). Con el JAR de Redbird del corte de Mountain (`sha256 de02d5629cfcc1d9d3bac098cefec64e206d3fffa90718d0342d3356595ed8a1`): 4/4 PASS en 157,3 s (Paper 64,6 s, Spigot 92,7 s), sin diferencias. `mvn test` en la VPS: 646/646.

## Suite `restore`

```bash
node verification/scenarios/runner.js --suite restore \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite. Dorados del legado: 8/8 GOLDEN (4 escenarios por servidor; trazas idénticas entre Paper 1.8.8 y Spigot 1.7.10, `cross-server-diffs: []`; Paper 83,1 s, Spigot 87,3 s, total 170,3 s). Control legado 8/8 PASS en 170,4 s (Paper 83,0 s, Spigot 87,4 s). Con el JAR de Redbird del corte de Restore (`sha256 0c48b83faada72f0080db655d1ee0f66c7d9409a01b277a649779125fbe5b035`): 8/8 PASS en 197,7 s (Paper 109,6 s, Spigot 88,1 s), sin diferencias. `mvn test` en la VPS: 686/686.

## Suite `koth`

```bash
node verification/scenarios/runner.js --suite koth \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite. Dorados del legado: 8/8 GOLDEN (4 escenarios por servidor; trazas idénticas entre Paper 1.8.8 y Spigot 1.7.10, `cross-server-diffs: []`; Paper 109,0 s, Spigot 114,0 s, total 223,0 s). Control legado 8/8 PASS en 221,8 s (Paper 109,2 s, Spigot 112,6 s). Con el JAR de Redbird del corte de KoTH (`sha256 537d68941113264bacb63054fb3459bf1dbca79c52e9a79a9d66d6343f8e992c`): 8/8 PASS en 224,1 s (Paper 110,0 s, Spigot 114,1 s), sin diferencias. `mvn test` en la VPS: 751/751.

## Suite `conquest`

```bash
node verification/scenarios/runner.js --suite conquest \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite. Dorados del legado: 8/8 GOLDEN (4 escenarios por servidor; trazas idénticas entre Paper 1.8.8 y Spigot 1.7.10, `cross-server-diffs: []`; Paper 79,8 s, Spigot 80,9 s, total 160,7 s). Control legado: 8/8 PASS en 160,3 s (Paper 79,0 s, Spigot 81,3 s). Redbird con el JAR del corte (`sha256 879668745d3540463d631b8db9be91c528d51bb7ad962bf35be9055f814bcd04`): 8/8 PASS en 162,0 s (Paper 79,0 s, Spigot 83,1 s). La primera pasada del control legado dio 7/8 por una carrera del broadcast de cierre con la tarea asíncrona; el paso `teleport-player-red` usa ahora `quietMs: 3000` para capturarlo de forma determinista. `mvn test` en la VPS: 801/801.

## Suite `dragon`

```bash
node verification/scenarios/runner.js --suite dragon \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite. Dorados del legado: 8/8 GOLDEN (4 escenarios por servidor; trazas idénticas entre Paper 1.8.8 y Spigot 1.7.10, `cross-server-diffs: []`; Paper 71,4 s, Spigot 74,0 s, total 145,4 s). Control legado: 8/8 PASS en 147,0 s (Paper 72,8 s, Spigot 74,2 s). Redbird con el JAR del corte (`sha256 c4b884085c0fa61b872450ee79cd0fe765f42f0ae88f01330fe78f37983222b6`): 8/8 PASS en 148,4 s (Paper 73,4 s, Spigot 75,0 s). `mvn test` en la VPS: 854/854.

## Suite `leaderboard`

```bash
node verification/scenarios/runner.js --suite leaderboard \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite. Dorados del legado: 6/6 GOLDEN (3 escenarios por servidor; trazas idénticas entre Paper 1.8.8 y Spigot 1.7.10, `cross-server-diffs: []`; Paper 75,1 s, Spigot 78,0 s, total 153,1 s). Control legado: 6/6 PASS en 153,3 s (Paper 74,6 s, Spigot 78,6 s). Redbird con el JAR del corte (`sha256 f02226c365d0904ae7ffd1f2aea7c16b49468d0e6a9ba4568a1c838f9775ab3b`): 6/6 PASS en 154,1 s (Paper 74,9 s, Spigot 79,2 s). Regresión de `hologram` con Redbird: 14/14 PASS en 223,8 s (Paper 109,9 s, Spigot 113,9 s). `mvn test` en la VPS: 911/911.

## Suite `stats`

```bash
node verification/scenarios/runner.js --suite stats \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite. Dorados del legado: 4/4 GOLDEN (Paper 33,2 s, Spigot 34,1 s, total 67,3 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 67,9 s (Paper 33,2 s, Spigot 34,7 s). Redbird con el JAR del corte (`sha256 4a998cc97f63025239b830f5d67e9ae10d24e5a84fedaaa20436bca31e5f1d3f`): 4/4 PASS en 68,5 s (Paper 33,6 s, Spigot 34,9 s). `mvn test` en la VPS: 966/966.

## Suite `warps`

```bash
node verification/scenarios/runner.js --suite warps \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite. Dorados del legado: 4/4 GOLDEN (Paper 46,5 s, Spigot 48,2 s, total 94,7 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 96,1 s (Paper 46,7 s, Spigot 49,4 s). Redbird con el JAR del corte (`sha256 4a998cc97f63025239b830f5d67e9ae10d24e5a84fedaaa20436bca31e5f1d3f`): 4/4 PASS en 96,5 s (Paper 46,7 s, Spigot 49,8 s). `mvn test` en la VPS: 966/966 (30 nuevas de Stats y 25 nuevas de Warps).

## Suite `notes`

```bash
node verification/scenarios/runner.js --suite notes \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite. Dorados del legado: 4/4 GOLDEN (Paper 42,1 s, Spigot 44,9 s, total 86,9 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 85,8 s (Paper 42,3 s, Spigot 43,6 s). Redbird con el JAR del corte (`sha256 e46a3880dd3d06f1b29ca779d5937cb1b1a354767803be9468d69e97d124d8b3`): 4/4 PASS en 85,5 s (Paper 41,9 s, Spigot 43,7 s). `mvn test` en la VPS: 990/990 (24 nuevas de Notes).

## Suite `freeze`

```bash
node verification/scenarios/runner.js --suite freeze \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite. Dorados del legado: 4/4 GOLDEN (Paper 51,0 s, Spigot 52,2 s, total 103,2 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 103,2 s (Paper 51,1 s, Spigot 52,1 s). Redbird con el JAR del corte (`sha256 de8acac3c63bd8c95638c8b7a630b1ee687645cec313dfdc43649b473af332cd`): 4/4 PASS en 128,9 s (Paper 51,2 s, Spigot 77,7 s). `mvn test` en la VPS: 1025/1025 (35 nuevas de Freeze).

## Suite `staffchat`

```bash
node verification/scenarios/runner.js --suite staffchat \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite. Dorados del legado: 4/4 GOLDEN (Paper 34,4 s, Spigot 34,9 s, total 69,3 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 95,1 s (Paper 59,7 s, Spigot 35,4 s). Redbird con el JAR del corte (`sha256 2727960f792dd9e15ddc1868fdf568be448886327a21e6e9fcd14d8e338adfa3`): 4/4 PASS en 70,1 s (Paper 34,5 s, Spigot 35,6 s). `mvn test` en la VPS: 1049/1049 (24 nuevas de StaffChat).

## Suite `chatcontrol`

```bash
node verification/scenarios/runner.js --suite chatcontrol \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite. Dorados del legado: 4/4 GOLDEN (Paper 28,8 s, Spigot 30,1 s, total 58,9 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 59,0 s (Paper 29,2 s, Spigot 29,9 s). Redbird con el JAR del corte (`sha256 e94651060e4f3e5f1676164d60392a2de2bb543d9bd6e9df688f81532c113df3`): 4/4 PASS en 60,5 s (Paper 29,9 s, Spigot 30,6 s). `mvn test` en la VPS: 1081/1081 (32 nuevas de ChatControl).

## Suite `blockedcommands`

```bash
node verification/scenarios/runner.js --suite blockedcommands \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite. Dorados del legado: 4/4 GOLDEN (Paper 21,7 s, Spigot 22,1 s, total 43,8 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 43,8 s (Paper 21,2 s, Spigot 22,6 s). Redbird con el JAR del corte (`sha256 6d996ee72ce4330c80661580c37374fcfa95ae87384a6f4991970e581cf850c7`): 4/4 PASS en 44,0 s (Paper 21,7 s, Spigot 22,3 s). `mvn test` en la VPS: 1095/1095 (14 nuevas de BlockedCommands).

## Suite `filter`

```bash
node verification/scenarios/runner.js --suite filter \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite. Dorados del legado: 4/4 GOLDEN (Paper 45,1 s, Spigot 72,0 s, total 117,1 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 91,1 s (Paper 45,1 s, Spigot 46,0 s). Redbird con el JAR del corte (`sha256 27bd8f4fa414ae9c58973ac7606ad71f69b1345fdd2971fa920add4268f44bc6`): 4/4 PASS en 117,2 s (Paper 70,4 s, Spigot 46,8 s). `mvn test` en la VPS: 1119/1119 (24 nuevas de Filter).

## Suite `messaging`

```bash
node verification/scenarios/runner.js --suite messaging \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite. Dorados del legado: 4/4 GOLDEN (Paper 54,3 s, Spigot 56,0 s, total 110,3 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 109,4 s (Paper 54,0 s, Spigot 55,4 s). Redbird con el JAR del corte (`sha256 d58f9e847bdf787975dc65d949683d6b1c7e60b17cf409ce9942b5dff9426af7`): 4/4 PASS en 109,6 s (Paper 54,6 s, Spigot 55,0 s). `mvn test` en la VPS: 1149/1149 (30 nuevas de Messaging).

## Suite `settings`

```bash
node verification/scenarios/runner.js --suite settings \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite. Dorados del legado: 4/4 GOLDEN (Paper 35,3 s, Spigot 36,2 s, total 71,5 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 71,5 s (Paper 35,3 s, Spigot 36,2 s). Redbird con el JAR del corte (`sha256 035a48005126332057d82f4c5bf85e7b99ca61a7bba5d849f7280fad78030913`): 4/4 PASS en 73,0 s (Paper 35,9 s, Spigot 37,1 s). `mvn test` en la VPS: 1172/1172 (23 nuevas de Settings). Regresión de `profiles`: 12/12 PASS en 176,7 s (Paper 86,4 s, Spigot 90,4 s).

## Suite `foundore`

```bash
node verification/scenarios/runner.js --suite foundore \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite. Dorados del legado: 4/4 GOLDEN (Paper 26,0 s, Spigot 27,2 s, total 53,3 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 53,5 s (Paper 26,5 s, Spigot 27,0 s). Redbird con el JAR del corte (`sha256 954aa2518f02379ad261a9d6535e054815214bdde2bba52637ee62e50713b117`): 4/4 PASS en 79,4 s (Paper 26,7 s, Spigot 52,8 s). `mvn test` en la VPS: 1185/1185 (13 nuevas de FoundOre).

## Suite `bottle`

```bash
node verification/scenarios/runner.js --suite bottle \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite. Dorados del legado: 4/4 GOLDEN (Paper 28,8 s, Spigot 29,3 s, total 58,1 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 58,8 s (Paper 29,0 s, Spigot 29,8 s). Redbird con el JAR del corte (`sha256 0353c3f0964e076be5eae7e2e3b439772656b0e775cebc7a1273390412293525`): 4/4 PASS en 84,3 s (Paper 54,5 s, Spigot 29,8 s). `mvn test` en la VPS: 1209/1209 (24 nuevas de Bottle).

## Suite `inventory`

```bash
node verification/scenarios/runner.js --suite inventory \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite. Dorados del legado: 4/4 GOLDEN (Paper 25,2 s, Spigot 26,7 s, total 51,9 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 51,4 s (Paper 25,1 s, Spigot 26,3 s). Redbird con el JAR del corte (`sha256 8c482ac8e94eb902c7405b9fd4ace0fc5a370bffb6e1c39933e1bba44031413d`): 4/4 PASS en 51,9 s (Paper 25,8 s, Spigot 26,1 s). `mvn test` en la VPS: 1233/1233 (24 nuevas de Inventory).

## Suite `border`

```bash
node verification/scenarios/runner.js --suite border \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite. Dorados del legado: 4/4 GOLDEN (Paper 21,3 s, Spigot 21,6 s, total 43,0 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 43,1 s (Paper 21,1 s, Spigot 22,0 s). Redbird con el JAR del corte (`sha256 12056cc40c565cd0c48bb44d30b1c258721b0fb05a7ea8694a7b2b4203882901`): 4/4 PASS en 42,7 s (Paper 21,1 s, Spigot 21,5 s). `mvn test` en la VPS: 1248/1248 (15 nuevas de Border).

## Suite `logout`

```bash
node verification/scenarios/runner.js --suite logout \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite. Dorados del legado: 4/4 GOLDEN (Paper 25,4 s, Spigot 25,9 s, total 51,3 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 50,9 s (Paper 25,1 s, Spigot 25,8 s). Redbird con el JAR del corte (`sha256 6aac5cbaf267fbfe02c7371df61ce4c1216313fc3a15bc35f46ee49499cc4aa6`): 4/4 PASS en 51,6 s (Paper 24,9 s, Spigot 26,7 s). `mvn test` en la VPS: 1273/1273 (25 nuevas de Logout).

## Suite `disabledblocks`

```bash
node verification/scenarios/runner.js --suite disabledblocks \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite. Dorados del legado: 4/4 GOLDEN (Paper 17,2 s, Spigot 17,9 s, total 35,1 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 35,5 s (Paper 17,5 s, Spigot 18,0 s). Redbird con el JAR del corte (`sha256 1c4084d542828aa753fc97b7e4958416adbc7de46bbf4756080509704397c0f8`): 4/4 PASS en 35,3 s (Paper 17,3 s, Spigot 18,0 s). `mvn test` en la VPS: 1288/1288 (15 nuevas de DisabledBlocks).

## Suite `disenchant`

```bash
node verification/scenarios/runner.js --suite disenchant \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite. Dorados del legado: 4/4 GOLDEN (Paper 22,0 s, Spigot 23,0 s, total 44,9 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 44,8 s (Paper 22,2 s, Spigot 22,6 s). Redbird con el JAR del corte (`sha256 14cc37553befd3b35631a25d12f5d51d47052de67adeeabd615fac673edd8572`): 4/4 PASS en 45,0 s (Paper 22,1 s, Spigot 22,9 s). `mvn test` en la VPS: 1303/1303 (15 nuevas de Disenchant).

## Suite `expamplifier`

```bash
node verification/scenarios/runner.js --suite expamplifier \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite. Dorados del legado: 4/4 GOLDEN (Paper 23,5 s, Spigot 23,9 s, total 47,4 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 47,5 s (Paper 22,8 s, Spigot 24,7 s). Redbird con el JAR del corte (`sha256 482aeb2a11bf404d71baa0a48315e6cbffcbc7280dfc1e376856798666b4b458`): 4/4 PASS en 48,4 s (Paper 24,0 s, Spigot 24,3 s). `mvn test` en la VPS: 1316/1316 (13 nuevas de ExpAmplifier).

## Suite `goldenapple`

```bash
node verification/scenarios/runner.js --suite goldenapple \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite. Dorados del legado: 4/4 GOLDEN (Paper 19,6 s, Spigot 19,9 s, total 39,6 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 64,8 s (Paper 44,5 s por reintento de arranque RCON, Spigot 20,3 s). Redbird con el JAR del corte (`sha256 9271ebe2c6da789c7a07f3e3737cc157c9114d05c69ac09c5ee1d8e6bb62e948`): 4/4 PASS en 40,7 s (Paper 20,2 s, Spigot 20,5 s). `mvn test` en la VPS: 1345/1345 (29 nuevas de GoldenApple).

## Suite `netherportaltrap`

```bash
node verification/scenarios/runner.js --suite netherportaltrap \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite. Dorados del legado: 4/4 GOLDEN (Paper 17,5 s, Spigot 18,4 s, total 35,9 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 36,6 s (Paper 17,5 s, Spigot 19,1 s). Redbird con el JAR del corte (`sha256 0aab9cfaac9d6328a64cb3b6a06a1ee261b9d09cc998c828c242b4b64f6be5ba`): 4/4 PASS en 36,4 s (Paper 18,0 s, Spigot 18,4 s). `mvn test` en la VPS: 1359/1359 (14 nuevas de NetherPortalTrap).

## Suite `recipes`

```bash
node verification/scenarios/runner.js --suite recipes \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite. Dorados del legado: 4/4 GOLDEN (Paper 13,0 s, Spigot 14,2 s, total 27,2 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 27,4 s (Paper 13,4 s, Spigot 14,0 s). Redbird con el JAR del corte (`sha256 4191345dcd220c7a1c38ee5405a587f3b2b7338ab72644b5af0ee4836b07cd55`): 4/4 PASS en 28,5 s (Paper 14,2 s, Spigot 14,3 s). `mvn test` en la VPS: 1373/1373 (14 nuevas de Recipes).

## Suite `cobwebremover`

```bash
node verification/scenarios/runner.js --suite cobwebremover \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite. Dorados del legado: 4/4 GOLDEN (Paper 19,8 s, Spigot 20,3 s, total 40,1 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 40,0 s (Paper 19,6 s, Spigot 20,4 s). Redbird con el JAR del corte (`sha256 8a505fddb6acee7a41a50ded7c2912f3a7bdfccb757168d5a7a9061ffd9fb5ea`): 4/4 PASS en 41,6 s (Paper 20,2 s, Spigot 21,4 s). `mvn test` en la VPS: 1394/1394 (21 nuevas de CobwebRemover).

## Suite `purge`

```bash
node verification/scenarios/runner.js --suite purge \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite. Dorados del legado: 4/4 GOLDEN (Paper 22,3 s, Spigot 23,5 s, total 45,8 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 46,1 s (Paper 22,7 s, Spigot 23,4 s). Redbird con el JAR del corte (`sha256 730be325a4af617b78ba4e35f0f116bf51ee95487f4283155450c0428bd0d804`): 4/4 PASS en 46,0 s (Paper 22,7 s, Spigot 23,3 s). `mvn test` en la VPS: 1418/1418 (24 nuevas de Purge).

## Suite `reclaim`

```bash
node verification/scenarios/runner.js --suite reclaim \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite. Dorados del legado: 4/4 GOLDEN (Paper 26,8 s, Spigot 27,9 s, total 54,8 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 53,3 s (Paper 25,9 s, Spigot 27,4 s). Redbird con el JAR del corte (`sha256 fd43982f1308e691c6567e2f66f82c9651bfcb28ab030c1441000677006debaf`): 4/4 PASS en 54,5 s (Paper 26,7 s, Spigot 27,8 s). `mvn test` en la VPS: 1437/1437 (19 nuevas de Reclaim).

## Suite `autosmelt`

```bash
node verification/scenarios/runner.js --suite autosmelt \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite. Dorados del legado: 4/4 GOLDEN (Paper 21,6 s, Spigot 21,8 s, total 43,4 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 42,3 s (Paper 20,7 s, Spigot 21,6 s). Redbird con el JAR del corte (`sha256 626e5263ddbf2188d26c3eb0f7facf7e54b32e27bab9838c261b0ea9fe190650`): 4/4 PASS en 42,9 s (Paper 21,4 s, Spigot 21,5 s). `mvn test` en la VPS: 1457/1457 (20 nuevas de AutoSmelt).

## Suite `salvage`

```bash
node verification/scenarios/runner.js --suite salvage \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite. Dorados del legado: 4/4 GOLDEN (Paper 23,9 s, Spigot 25,1 s, total 49,0 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 49,7 s (Paper 23,9 s, Spigot 25,8 s). Redbird con el JAR del corte (`sha256 265ea6839e23dce59ea581a03d3ccc8429cdf2f5b6ec57c8e9b3cab934afc701`): 4/4 PASS en 50,2 s (Paper 24,5 s, Spigot 25,7 s). `mvn test` en la VPS: 1479/1479 (22 nuevas de Salvage).

## Suite `mapkit`

```bash
node verification/scenarios/runner.js --suite mapkit \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite; incorpora `rbh setopen` y `rbh closeinv`. Dorados del legado: 4/4 GOLDEN (Paper 34,4 s, Spigot 37,1 s, total 71,5 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 70,4 s (Paper 34,6 s, Spigot 35,8 s). Redbird con el JAR del corte (`sha256 90022401614221dd9151d57851019624e562fdb01525ba55515fcbb46edcf401`): 4/4 PASS en 72,7 s (Paper 35,8 s, Spigot 36,9 s). `mvn test` en la VPS: 1512/1512 (33 nuevas de Mapkit).

## Suite `deathsign`

```bash
node verification/scenarios/runner.js --suite deathsign \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite; no requiere cambios funcionales en este corte. Dorados del legado: 4/4 GOLDEN (Paper 16,2 s, Spigot 17,2 s, total 33,5 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 32,9 s (Paper 15,9 s, Spigot 17,1 s). Redbird con el JAR del corte (`sha256 d38152fe4acacdcaf2089b5a6f87aedebd4c79aa1886b8771cb98b02543c40cd`): 4/4 PASS en 33,5 s (Paper 16,5 s, Spigot 17,0 s). `mvn test` en la VPS: 1532/1532 (20 nuevas de DeathSign).

## Suite `signelevator`

```bash
node verification/scenarios/runner.js --suite signelevator \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite; no requiere cambios funcionales en este corte. Dorados del legado: 4/4 GOLDEN (Paper 17,7 s, Spigot 18,4 s, total 36,1 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 35,8 s (Paper 17,4 s, Spigot 18,5 s). Redbird con el JAR del corte (`sha256 e2e4582732a869fdacb8a557194f537e50de0fb55a8a1b616fdabd7a2c831187`): 4/4 PASS en 37,2 s (Paper 18,4 s, Spigot 18,9 s). `mvn test` en la VPS: 1554/1554 (22 nuevas de SignElevator).

## Suite `rankrevive`

```bash
node verification/scenarios/runner.js --suite rankrevive \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite; no requiere cambios funcionales en este corte. Dorados del legado: 4/4 GOLDEN (Paper 38,8 s, Spigot 40,3 s, total 79,1 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 78,8 s (Paper 38,7 s, Spigot 40,1 s). Redbird con el JAR del corte (`sha256 904d5a6911defba469f572bdf5ec8e9ecbc80a79ddd53d2542597a678ae61141`): 4/4 PASS en 79,8 s (Paper 39,1 s, Spigot 40,7 s). `mvn test` en la VPS: 1581/1581 (27 nuevas de RankRevive).

## Suite `headdrop`

```bash
node verification/scenarios/runner.js --suite headdrop \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite; incorpora `rbh skull` y `rbh nearby`. Dorados del legado: 4/4 GOLDEN (Paper 47,6 s, Spigot 23,4 s, total 71,0 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 70,8 s (Paper 47,7 s, Spigot 23,1 s). Redbird con el JAR del corte (`sha256 6e8fdc42b5dffa8f2f0ef615b621ff733770f361ae272ac7cf4b194016051832`): 4/4 PASS en 71,1 s (Paper 47,9 s, Spigot 23,2 s). `mvn test` en la VPS: 1598/1598 (17 nuevas de HeadDrop).

## Suite `stattrak`

```bash
node verification/scenarios/runner.js --suite stattrak \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite; incorpora `rbh lore`. Dorados del legado: 4/4 GOLDEN (Paper 20,8 s, Spigot 21,9 s, total 42,7 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 43,0 s (Paper 21,1 s, Spigot 21,9 s). Redbird con el JAR del corte (`sha256 1b23a7bb7ddb2e4d24d49a7b256a3f9f20227f248fd0171f10bd47d7946fdee3`): 4/4 PASS en 43,3 s (Paper 21,2 s, Spigot 22,1 s). `mvn test` en la VPS: 1617/1617 (19 nuevas de Stattrak).

## Suite `crowbar`

```bash
node verification/scenarios/runner.js --suite crowbar \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite; incorpora `rbh spawner`. Dorados del legado: 4/4 GOLDEN (Paper 27,4 s, Spigot 28,3 s, total 55,8 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 81,2 s (Paper 53,1 s, Spigot 28,2 s). Redbird con el JAR del corte (`sha256 ff1d8468171784ed29961b48367153723d4acd395ce162bd82ebf5a14bac8924`): 4/4 PASS en 82,2 s (Paper 27,9 s, Spigot 54,3 s). `mvn test` en la VPS: 1652/1652 (35 nuevas de Crowbar).

## Suite `killstreak`

```bash
node verification/scenarios/runner.js --suite killstreak \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite; no requiere cambios funcionales en este corte. Dorados del legado: 4/4 GOLDEN (Paper 20,1 s, Spigot 21,6 s, total 41,7 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 67,8 s (Paper 46,5 s, Spigot 21,3 s). Redbird con el JAR del corte (`sha256 4c4375897b0a4c2c37dd15ca440209b86a77c61deb81300f45f1d3fc49a7cf57`): 4/4 PASS en 43,8 s (Paper 21,4 s, Spigot 22,4 s). `mvn test` en la VPS: 1671/1671 (19 nuevas de Killstreak).

## Suite `combattag`

```bash
node verification/scenarios/runner.js --suite combattag \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite; no requiere cambios funcionales en este corte. Dorados del legado: 4/4 GOLDEN (Paper 17,2 s, Spigot 18,0 s, total 35,3 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 34,8 s (Paper 17,3 s, Spigot 17,6 s). Redbird con el JAR del corte (`sha256 7224536da8e24a38b553568cefc489fdefff6354dbdb97e05c1a8ce1156b3c4b`): 4/4 PASS en 36,0 s (Paper 17,7 s, Spigot 18,3 s). `mvn test` en la VPS: 1686/1686 (15 nuevas de CombatTag).

## Suite `spawnteleport`

```bash
node verification/scenarios/runner.js --suite spawnteleport \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite; incorpora `rbh damage <player> <amount>` con `player.damage(amount, player)`. Dorados del legado: 8/8 GOLDEN (Paper 43,5 s, Spigot 44,9 s, total 88,4 s; `cross-server-diffs: []`). Control legado: 8/8 PASS en 89,1 s (Paper 44,1 s, Spigot 45,0 s). Redbird con el JAR del corte (`sha256 79d0799d0d19aa8fdfc90bfb89c3aa96f052ac1d79edad2be63a2aa37ef69c24`): 8/8 PASS en 90,6 s (Paper 44,7 s, Spigot 45,9 s). `mvn test` en la VPS: 1711/1711 (25 nuevas de SpawnTeleport).

## Suite `endportal`

```bash
node verification/scenarios/runner.js --suite endportal \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite; no requiere cambios funcionales en este corte. Dorados del legado: 4/4 GOLDEN (Paper 22,7 s, Spigot 23,3 s, total 45,9 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 45,9 s (Paper 22,2 s, Spigot 23,6 s). Redbird con el JAR del corte (`sha256 95eb8f8b74ff6c7719a4683971d137edff41a7bd520bb3b24be4d167f90d3638`): 4/4 PASS en 46,5 s (Paper 23,1 s, Spigot 23,5 s). `mvn test` en la VPS: 1729/1729 (18 nuevas de EndPortal).

## Suite `reboot`

```bash
node verification/scenarios/runner.js --suite reboot \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite; no requiere cambios funcionales en este corte. Dorados del legado: 4/4 GOLDEN (Paper 24,6 s, Spigot 24,7 s, total 49,3 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 49,3 s (Paper 24,0 s, Spigot 25,3 s). Redbird con el JAR del corte (`sha256 1664a1061490fd00245cb2f380ebf8862672c2d5ce10d8d52a3672a43e8a9ac8`): 4/4 PASS en 49,9 s (Paper 24,6 s, Spigot 25,2 s). `mvn test` en la VPS: 1753/1753 (24 nuevas de Reboot).

## Suite `potionlimiter`

```bash
node verification/scenarios/runner.js --suite potionlimiter \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite; no requiere cambios funcionales en este corte. Dorados del legado: 4/4 GOLDEN (Paper 27,3 s, Spigot 27,6 s, total 54,9 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 55,4 s (Paper 27,6 s, Spigot 27,8 s). Redbird con el JAR del corte (`sha256 13b62ef5caf976e1e66036088613d65239ecde32d8859d18e1096b6c2b3923dc`): 4/4 PASS en 55,7 s (Paper 27,7 s, Spigot 28,0 s). `mvn test` en la VPS: 1772/1772 (19 nuevas de PotionLimiter).

## Suite `kitmap`

```bash
node verification/scenarios/runner.js --suite kitmap \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite; no requiere cambios funcionales en este corte. Dorados del legado: 4/4 GOLDEN (Paper 17,4 s, Spigot 18,5 s, total 35,9 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 35,9 s (Paper 17,9 s, Spigot 18,0 s). Redbird con el JAR del corte (`sha256 4b674444b06579cfce911570466e86b9889a1c6a0d961b7258cf8f91c7dab8e6`): 4/4 PASS en 36,4 s (Paper 17,9 s, Spigot 18,5 s). Regresión `spawnteleport-kitmap-mode-and-staff-immediate-teleports` con Redbird: 2/2 PASS (Paper 12,9 s, Spigot 13,1 s). `mvn test` en la VPS: 1794/1794 (22 nuevas de Kitmap).

## Suite `portal`

```bash
node verification/scenarios/runner.js --suite portal \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite; incorpora `rbh portal`. Dorados del legado: 4/4 GOLDEN (Paper 13,7 s, Spigot 13,4 s, total 27,1 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 26,4 s (Paper 13,0 s, Spigot 13,4 s). Redbird con el JAR del corte (`sha256 fe0c95880d18e1ab71a4386dc8cea32bac5866aed005d4d7329a03b5b31923c1`): 4/4 PASS en 26,5 s (Paper 12,7 s, Spigot 13,8 s). `mvn test` en la VPS: 1808/1808 (14 nuevas de Portal).

## Suite `entitylimiter`

```bash
node verification/scenarios/runner.js --suite entitylimiter \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite; incorpora `rbh spawn` y `rbh entitycount`. Dorados del legado: 4/4 GOLDEN (Paper 14,2 s, Spigot 15,3 s, total 29,5 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 55,0 s (Paper 14,4 s, Spigot 40,6 s por arranque lento). Redbird con el JAR del corte (`sha256 f80a6ac9b4f68a760476e303ca8edf5e170764075108761a0be430c4a4937f99`): 4/4 PASS en 30,5 s (Paper 14,6 s, Spigot 15,9 s). `mvn test` en la VPS: 1820/1820 (12 nuevas de EntityLimiter).

## Suite `minecartelevator`

```bash
node verification/scenarios/runner.js --suite minecartelevator \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite; incorpora `rbh vehicle`. Dorados del legado: 4/4 GOLDEN (Paper 16,1 s, Spigot 17,0 s, total 33,1 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 33,1 s (Paper 16,3 s, Spigot 16,8 s). Redbird con el JAR del corte (`sha256 c12c9e96322168cf40c30373007733cc5724699d99eeae1fcead7747470f90b7`): 4/4 PASS en 33,3 s (Paper 16,2 s, Spigot 17,1 s). `mvn test` en la VPS: 1836/1836 (16 nuevas de MinecartElevator).

## Suite `mobstack`

```bash
node verification/scenarios/runner.js --suite mobstack \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite; incorpora `rbh stack`, `rbh living` y `rbh killliving` además del ajuste `LivingEntity` para 1.7. Dorados del legado: 4/4 GOLDEN (Paper 14,8 s, Spigot 14,7 s, total 29,4 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 54,6 s (Paper 39,7 s por arranque lento, Spigot 14,9 s). Redbird con el JAR del corte (`sha256 ddc400880ae250f1060a2f4abfac20569761e6dbcaf8e6183a1217612f4aff83`): 4/4 PASS en 29,8 s (Paper 14,7 s, Spigot 15,1 s). `mvn test` en la VPS: 1852/1852 (16 nuevas de MobStack).

## Suite `rankannouncer`

```bash
node verification/scenarios/runner.js --suite rankannouncer \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite; incorpora `rbh rankannounce`. Dorados del legado: 6/6 GOLDEN (Paper 20,6 s, Spigot 22,3 s, total 42,9 s; `cross-server-diffs: []`). Control legado: 6/6 PASS en 69,5 s (Paper 21,7 s, Spigot 47,7 s por arranque lento). Redbird con el JAR del corte (`sha256 c46f8edd2a3fb8e14c3263473d7ee7b21f7ac82760441e38d0c51c7e9c124776`): 6/6 PASS en 45,1 s (Paper 22,1 s, Spigot 23,0 s). `mvn test` en la VPS: 1864/1864 (12 nuevas de RankAnnouncer).

## Suite `eotw`

```bash
node verification/scenarios/runner.js --suite eotw \\
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \\
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite; incorpora `rbh eotw`, `rbh console` y `rbh eotwstart`. Dorados del legado: 6/6 GOLDEN (Paper 39,5 s, Spigot 40,7 s, total 80,2 s; `cross-server-diffs: []`). Control legado: 6/6 PASS en 80,5 s (Paper 39,5 s, Spigot 41,1 s). Redbird con el JAR del corte (`sha256 a97de5a4d28ba648fddf41c0236b13a50fe404b81bd6f52330ea1038752051bd`): 6/6 PASS en 81,3 s (Paper 40,2 s, Spigot 41,1 s). `mvn test` en la VPS: 1899/1899 (35 nuevas de EOTW).

## Suite `combatlogger`

```bash
node verification/scenarios/runner.js --suite combatlogger \\
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \\
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite; incorpora `rbh health`. Dorados del legado: 6/6 GOLDEN (Paper 34,6 s, Spigot 35,2 s, total 69,9 s; `cross-server-diffs: []`). Control legado: 6/6 PASS en 69,2 s (Paper 33,9 s, Spigot 35,3 s). Redbird con el JAR del corte (`sha256 7b3ff6b56c4ec9f5ff557b1c254c3c6ea0f2a4d06b534a010f90b67a41a469ed`): 6/6 PASS en 70,9 s (Paper 34,8 s, Spigot 36,1 s). `mvn test` en la VPS: 1923/1923 (24 nuevas de CombatLogger).

## Suite `enderpearl`

```bash
node verification/scenarios/runner.js --suite enderpearl \\
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \\
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite; incorpora `rbh pearl`. Dorados del legado: 4/4 GOLDEN (Paper 43,2 s con arranque lento puntual, Spigot 18,2 s, total 61,4 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 36,7 s (Paper 18,0 s, Spigot 18,7 s). Redbird con el JAR del corte (`sha256 9977d27b89ceec011549bbca8393343dcda8d8a108050ad3409b4e96a1c77ab5`): 4/4 PASS en 37,3 s (Paper 18,4 s, Spigot 19,0 s). `mvn test` en la VPS: 1945/1945 (22 nuevas de EnderPearl).

## Suite `enchantlimiter`

```bash
node verification/scenarios/runner.js --suite enchantlimiter \\
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \\
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS (`mvn -q -B -f verification/harness-plugin/pom.xml package`) antes de correr la suite; incorpora `rbh anvil`. Dorados del legado: 4/4 GOLDEN (Paper 14,6 s, Spigot 15,4 s, total 30,0 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 30,0 s (Paper 14,5 s, Spigot 15,6 s). Redbird con el JAR del corte (`sha256 855800813a11a5447d9cd92f513a6698faf86986958e9130e23f397ce97f1e5e`): 4/4 PASS en 31,1 s (Paper 15,4 s, Spigot 15,8 s). `mvn test` en la VPS: 1962/1962 (17 nuevas de EnchantLimiter).

## Suite `deathmessage`

```bash
node verification/scenarios/runner.js --suite deathmessage \\
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \\
  --server all --scenario all --startup-timeout-ms 20000
```

No requiere cambios de arnés adicionales. Dorados del legado: 4/4 GOLDEN (Paper 18,4 s, Spigot 19,9 s, total 38,3 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 63,6 s (Paper 18,8 s, Spigot 44,8 s por arranque lento). Redbird con el JAR del corte (`sha256 fe09821aba252cc365841a7c6b2e58632266e15300cbd2c9e3851e6dac8d4320`): 4/4 PASS en 38,8 s (Paper 19,2 s, Spigot 19,6 s). `mvn test` en la VPS: 1979/1979 (17 nuevas de DeathMessage).

## Suite `subclaim`

```bash
node verification/scenarios/runner.js --suite subclaim \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

No requiere cambios de arnés adicionales. Dorados del legado: 4/4 GOLDEN (Paper 25,5 s, Spigot 25,7 s, total 51,2 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 51,3 s (Paper 25,5 s, Spigot 25,8 s). Redbird con el JAR del corte (`sha256 f2b20f3863dfd62fc32be147a48af39a9fb8178983dca8078507c396a97a2aa8`): 4/4 PASS en 51,9 s (Paper 25,7 s, Spigot 26,2 s). `mvn test` en la VPS: 1997/1997 (18 nuevas de Subclaim).

## Suite `sotw`

```bash
node verification/scenarios/runner.js --suite sotw \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

No requiere cambios de arnés adicionales; usa `rbh cansee`, `rbh setblock`, `rbh break`, `rbh give`, `rbh hold`, `rbh clear`, `rbh inventory`, `rbh block`, `rbh attack`, `rbh damage`, `rbh health`, `rbh tp` y `rbh console`. `lib/normalize.js` añade `SOTW_TIME_LEFT` para `<time>`. Dorados del legado: 4/4 GOLDEN (Paper 41,3 s, Spigot 42,7 s, total 84,0 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 83,2 s (Paper 41,0 s, Spigot 42,2 s). Redbird con el JAR del corte (`sha256 536b5cb81b36ac836d8bc19e93b38bbda3161e6dee63b3d679bb894e2ff0dd4c`): 4/4 PASS en 83,9 s (Paper 41,5 s, Spigot 42,5 s). `mvn test` en la VPS: 2036/2036 (39 nuevas de SOTW). La mutación asíncrona de visibilidad con tracker (que lanza `AsyncCatcher` en el legado) se evita en escenarios y se cubre en unitarias.

## Suite `pvpprot`

```bash
node verification/scenarios/runner.js --suite pvpprot \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

No requiere cambios de arnés adicionales; usa `rbh perm`, `rbh food`, `rbh health`, `rbh attack`, `rbh damage`, `rbh portal`, `rbh tp`, `rbh where` y `rbh console`. `lib/normalize.js` añade `PVP_PROT_TIME_LEFT` para `<time>`. Dorados del legado: 4/4 GOLDEN (Paper 30,1 s, Spigot 31,1 s, total 61,2 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 61,9 s (Paper 30,7 s, Spigot 31,2 s). Redbird con el JAR del corte (`sha256 4f8074e3a626e7e830511f19d628626a2a8bda1c881f715d8d210899fccf9eb4`): 4/4 PASS en 62,5 s (Paper 30,8 s, Spigot 31,7 s). `mvn test` en la VPS: 2070/2070 (34 nuevas de PvpProt).

## Suite `dynamic`

```bash
node verification/scenarios/runner.js --suite dynamic \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

El arnés `RedbirdHarness` debe recompilarse en la VPS antes de generar dorados: `rbh sign` añade el modo opcional `raw`. No hay normalizador nuevo. Dorados del legado: 4/4 GOLDEN (Paper 27,1 s, Spigot 27,9 s, total 55,0 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 54,6 s (Paper 27,0 s, Spigot 27,6 s). Redbird con el JAR del corte (`sha256 5af3cb1a8c758394a6072c7118e9998c42702f95934a2256c96a648abd30bd78`): 4/4 PASS en 55,2 s (Paper 26,8 s, Spigot 28,4 s). `mvn test` en la VPS: 2100/2100 (30 nuevas de DynamicEvent).

## Suite `chat`

```bash
node verification/scenarios/runner.js --suite chat \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

No requiere cambios de arnés ni normalizador nuevo. Dorados del legado: 4/4 GOLDEN en 55,5 s (Paper 24,6 s, Spigot 30,9 s; `cross-server-diffs: []`). Control legado: 4/4 PASS en 56,6 s (Paper 31,1 s, Spigot 25,4 s). Redbird con el JAR integrado (`sha256 8e43aba9f6a36e9dd430dcd0049602e7b046f89f73918d4474fa08791f829f6a`): 4/4 PASS en 78,1 s (Paper 32,3 s, Spigot 45,8 s). `mvn test` en la VPS: 2151/2151 (51 nuevas de Chat).

## Suite `staffcommands`

```bash
node verification/scenarios/runner.js --suite staffcommands \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

No requiere cambios de arnés ni normalizador nuevo. Dorados del legado: 6/6 GOLDEN (3 escenarios × 2 servidores). Control legado: 6/6 PASS en 181,4 s (Paper 96,6 s, Spigot 84,8 s). Redbird con el JAR integrado (`sha256 0a86aea7bab5af189f6860a31cfca3c3783c34ba462aa5ce2bb40f8beae00bed`): 6/6 PASS en 164,3 s (Paper 81,5 s, Spigot 82,9 s). `mvn test` en la VPS: 2298/2298 (147 nuevas de StaffCommands).

## Suite `topcommands`

```bash
node verification/scenarios/runner.js --suite topcommands \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

Sin cambios de arnés ni normalizador nuevo. Dorados del legado: 8/8 GOLDEN. Control legado: 8/8 PASS en 157,4 s. Redbird con el JAR integrado (`sha256 3ae62bb39cce208bc0651773f2052d4208304d9922dd12e5c541b6822aa0d492`): 8/8 PASS en 145,2 s (Paper 72,0 s, Spigot 73,2 s). `mvn test` en la VPS: 2401/2401 (103 nuevas de TopCommands).

## Suite `factions` (ADR 0080)

```bash
node verification/scenarios/runner.js --suite factions \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

Sin cambios de arnés ni normalizador nuevo para este corte. Dorados del legado: 6/6 GOLDEN (3 escenarios × 2 servidores). Control legado: 6/6 PASS en 149,1 s. Redbird con el JAR integrado (`sha256 34cf2d47d55ab978f2d0289124b369274de6858801b44e166a9e429e848aa407`): 6/6 PASS en 176,5 s (Paper 74,2 s, Spigot 102,4 s). `mvn test` en la VPS: 2471/2471. Los dobles deterministas `TestProjectile` y `TestServerProxy` eliminan la flakiness de Mockito frente a métodos sintéticos 1.7 de Paper 1.8.8.

## Suite `basecommands`

```bash
node verification/scenarios/runner.js --suite basecommands \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

Sin cambios de arnés ni normalizador nuevo. Dorados del legado: 8/8 GOLDEN. Control legado: 8/8 PASS en 359,9 s. Redbird con el JAR integrado tras la corrección de tabulación (`sha256 518055e9ced5cd85c9b46e5be11084f0aa0bd6aee1350b923acfa39b70d218cd`): 8/8 PASS en 317,0 s (Paper 157,8 s, Spigot 159,2 s). `mvn test` en la VPS: 2521/2521 (50 nuevas de BaseCommands).

## Suite `timers` (ADR 0083)

```bash
node verification/scenarios/runner.js --suite timers \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

Sin cambios de arnés ni normalizador nuevo para el corte. Dorados del legado: 6/6 GOLDEN en 154,3 s. Control legado: 6/6 PASS en 178,6 s. Redbird con el JAR integrado (`sha256 d68836993f3177392fa90abacaf9f186f1c19fd8ba3557f936458e2879bb2810`): 6/6 PASS en 129,0 s (Paper 62,0 s, Spigot 67,0 s). `mvn test` en la VPS: 2644/2644 (123 nuevas de Timers).

## Suite `display` (ADR 0085/0086)

```bash
node verification/scenarios/runner.js --suite display \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

Sin cambios de arnés ni normalizador nuevo. Dorados del legado: 6/6 GOLDEN en 141,0 s; control legado: 6/6 PASS en 141,4 s. Redbird con el JAR integrado (`sha256 906bcefbd2ab86cedacac047917f94f1db3fd9edc6e58803817735616682ff34`, commit `c3923c04`): 6/6 PASS en 107,9 s (Paper 53,6 s, Spigot 54,2 s). Regresiones con el mismo JAR: `staff` 10/10 PASS en 201,4 s y `factionscommands` 6/6 PASS en 167,7 s. `mvn test` en la VPS: 2959/2959 (73 nuevas de Display; `ArchitectureTest` 22/22).

## Suite `claims` (ADR 0081)

```bash
node verification/scenarios/runner.js --suite claims \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

Sin cambios de arnés ni normalizador nuevo. Dorados del legado: 6/6 GOLDEN en 153,0 s. Control legado: 6/6 PASS en 123,4 s. Redbird con el JAR integrado (`sha256 fbf492d67128673fa863f94d4a1e6b5541ebabbcbf4a2cdf5e3d6988775d35ee`): 6/6 PASS en 125,1 s (Paper 59,6 s, Spigot 65,5 s). `mvn test` en la VPS: 2707/2707 (56 nuevas de Claims + reglas ArchUnit de preparación).

## Suite `lunar` (ADR 0087)

```bash
node verification/scenarios/runner.js --suite lunar \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

Sin cambios de arnés ni normalizador nuevo. Dorados del legado: 4/4 GOLDEN en 60,1 s. Control legado: 4/4 PASS en 47,8 s. Redbird con el JAR integrado (`sha256 a5152ce0ad4f93a9fe9d71599a2f469e6c6f4442186d3a05b913e96c59674a5d`): 4/4 PASS en 49,9 s (Paper 24,4 s, Spigot 25,5 s). `mvn test` en la VPS: 2759/2759 (52 nuevas de Lunar). Límite: sin LunarClient-API instalado solo se verifica el camino deshabilitado; protocolo real en unitarias/adaptadores.

## Suite `factionscommands` (ADR 0082)

```bash
node verification/scenarios/runner.js --suite factionscommands \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

Sin cambios de arnés ni normalizador nuevo. Dorados del legado: 6/6 GOLDEN en 195,4 s. Control legado: 6/6 PASS en 165,9 s. JAR de rama: 6/6 PASS en 171,2 s. Redbird con el JAR integrado (`sha256 9c7e18c21c6ef149038257e06deae0de2e9d011b614a9bd7dee5ad95c8d88a34`) en `3309d3d3`: 6/6 PASS en 185,1 s (Paper 90,8 s, Spigot 94,2 s). `mvn test` en la VPS: 2886/2886 (127 nuevas netas de FactionsCommands; `ArchitectureTest` 22/22).

## Suite `abilities` (ADR 0084)

```bash
node verification/scenarios/runner.js --suite abilities \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

Sin cambios de arnés ni normalizador nuevo. Dorados del legado: 4×2 (6 originales + 2 del escenario `abilities-warmup-quit-rejoin-preserves-warmup`). Control legado original: 6/6 PASS. Redbird con el JAR integrado (`sha256 6f0c814abfa0057564d71df735807b2523e3d7086f92bc3cdf76de2dad4d234e`, commits `e6e9b49d`/`fe8a19c6`): 8/8 PASS en 166,6 s (Paper 82,0 s, Spigot 84,6 s). `mvn test` en la VPS: 3072/3072 (`ArchitectureTest` 21/21). Regresiones reales adicionales: display 6/6, enderpearl 4/4, topcommands 8/8, combatlogger 6/6, factions 6/6.

## Cierre ADR 0088 (bootstrap y persistencia)

Reconstrucción canónica en `/tmp/redbird-mountain-test` desde `origin/refactor/redbird` (HEAD `34c03532`): `mvn -B package` **3071/3071** pruebas verdes (`ArchitectureTest` 21/21) y `RedbirdHarness.jar` recompilado; JAR final `sha256 7403d253cac75fb19ee3b36baedba87a30d4057d867302caf99b4353158e6881`. En el árbol idéntico de la rama (`/tmp/rb-0088`, commit `baeab62a`), JAR `sha256 0cdecbabd904059395316650064ebfc6de0d1d08112abc720974242c3cd5e7f3`, las suites de cierre pasaron **42/42**: `display` 6/6, `abilities` 8/8, `factionscommands` 6/6, `factions` 6/6, `claims` 6/6, `timers` 6/6 y `lunar` 4/4, sin tocar dorados ni `normalize.js`. El cierre no requiere cambios de arnés ni de escenarios: se reutilizan los goldens versionados. Regresión final sobre el JAR canónico `7403d253...`: **28/28 suites PASS, 260/260 ejecuciones (130 escenarios x 2 servidores), 0 fallos** (`chat`, `basecommands`, `staff`, `economy`, `profiles`, `topcommands`, `combatlogger`, `enderpearl`, `dynamic`, `restore`, `koth`, `conquest`, `dragon`, `leaderboard`, `stats`, `goldenapple`, `eotw`, `sotw`, `pvpprot`, `subclaim`, `kitmap`, `kits`, `schedule`, `loot`, `hologram`, `warps`, `notes`, `freeze`).

## Limpieza

Al terminar no deben quedar procesos `node verification/scenarios/runner.js` ni servidores Java de los fixtures. Los directorios temporales viven bajo `verification/out/` (ignorado por Git).
