# Arnés de jugador contra servidores reales

- Fecha: 2026-12-24
- Alcance: prototipo de jugador automatizado para Spigot 1.7.10 y Paper 1.8.8 en modo offline, con control RCON del servidor.
- Estado: funcionando y verificado contra ambos servidores con `Lazarus-1.4.6-baseline.jar`.

## Objetivo

Permitir que las pruebas de integración de Redbird ejecuten comandos y eventos como un jugador real conectado, capturen los mensajes recibidos y el estado del servidor, y lo detengan de forma limpia por RCON. El arnés complementa a `verification/server_smoke.py` (que solo ejecuta comandos de consola) y servirá de base para escenarios con trazas doradas.

## Arquitectura

Todo el código del arnés vive en `verification/real_server/`.

| Archivo | Responsabilidad |
|---|---|
| `package.json`, `package-lock.json` | Fijan `minecraft-protocol` y su árbol exacto de dependencias. |
| `servers.json` | Configuración de host, puerto de juego `25570`, RCON `25575`/`redbird`, JDK 8, JAR legado y datos de cada servidor. |
| `rcon.js` | Cliente RCON propio en Node, sin dependencia adicional: autenticación (tipo 3), comandos (tipo 2), tramas little-endian y cierre. |
| `bot.js` | `PlayerBot`: crea el cliente con `minecraft-protocol`, espera el paquete de login de juego, envía `chat`, captura paquetes `chat` y `kick_disconnect`, extrae texto de componentes JSON o legacy, mantiene el estado de display por bot (scoreboard, equipos, título/subtítulo y player list/tab) y desconecta limpiamente. |
| `server.js` | `MinecraftServer`: lanza Java 8 con el directorio del servidor como `cwd`, redirige stdout/stderr a un log, espera RCON con reintentos, ejecuta comandos y detiene con RCON `stop` verificando el código de salida. Mantiene `stdin` como tubería abierta. |
| `smoke.js` | Prueba de humo de extremo a extremo: copia el JAR, arranca el servidor, conecta el bot, ejecuta comandos de jugador, comprueba respuestas y presencia en RCON, desconecta, consulta estado y detiene el servidor. Escribe una traza JSON. |
| `player_cli.js` | Utilidad para conectarse a un servidor ya arrancado, ejecutar comandos de jugador, enviar comandos RCON opcionales y opcionalmente detener el servidor con `--stop-server`. |

### Captura de estado de display (scoreboard y tab)

`PlayerBot` mantiene un estado de display independiente por conexión y expone `getDisplaySnapshot()` para el step `display` del motor de escenarios (formato exacto en `docs/testing/scenario-runner.md`). El estado se actualiza con los paquetes de `minecraft-protocol` 1.68.0:

- `scoreboard_objective` (crear, actualizar o eliminar objetivo; en 1.8 incluye `type` como criterio, en 1.7 no existe ese campo), `scoreboard_display_objective` (slot 0 `list`, 1 `sidebar`, 2 `belowName`), `scoreboard_score` (acción 0 fija/actualiza score y acción 1 lo elimina) y `scoreboard_team` (modos 0 crear, 1 eliminar, 2 actualizar prefijo/sufijo/visibilidad, 3 añadir miembros y 4 quitar miembros).
- `player_info`: en 1.8 despacha `add_player`, `update_display_name` y `remove_player` con UUID; en 1.7 el paquete solo trae `playerName`, `online` y `ping`, por lo que no hay `displayName` ni UUID y las líneas de la tab se pintan mediante los equipos `§x§y§r` (prefijo/sufijo) del scoreboard.
- `playerlist_header` y `title`: solo existen en el protocolo 1.8. En 1.7 `minecraft-protocol` no define esos paquetes y el servidor 1.7 no envía cabecera/pie de tab (el plugin solo llama a `sendHeaderAndFooter` si la versión de cliente es >= 47); el snapshot degrada a `playerList.header/footer = null`, `title = null` y `subtitle = null`. El JAR legado no emite `title` en 1.8 tampoco.

Normalización y omisiones deliberadas del snapshot:

- Se omiten los campos volátiles o no relevantes: `ping`, UUID (incluidos los UUID aleatorios v4 de los perfiles falsos de la tab 1.8), `properties`/skins, gamemode, tiempos de título y `friendlyFire`/color de equipo. Los textos se canonizan a formato `§` mediante `formatMessage` (componentes JSON de 1.8 y strings legacy), sin añadir normalizadores nuevos a `normalize.js`.
- Los equipos y sus miembros se ordenan alfabéticamente y los scores por valor descendente y entrada; el orden de las entradas de `playerList.entries` conserva el orden de primera inserción de paquetes. Al añadir un miembro a un equipo se elimina de los demás equipos para reflejar la exclusividad del `Scoreboard` cliente.
- En Spigot 1.7 el plugin elimina a los jugadores reales de la tab al cargarla (`PlayerTab_1_7.removePlayersFromTab`) y los `player_info` reales pueden reaparecer según la carrera de paquetes de join; para que las trazas sean deterministas, en protocolo 1.7 el snapshot solo expone las entradas estables respaldadas por un equipo homónimo (las 60 filas de tab), omitiendo esas entradas reales volátiles. Los equipos y filas de tab de 1.7 siguen visibles en `scoreboard.teams` y `playerList.entries`.
- Las eliminaciones de score con `scoreName` vacío (el `resetScore` legado usa un `PacketPlayOutScoreboardScore` con objetivo `""`) no borran entradas de `lazarus` en el cliente y se conservan como líneas obsoletas visibles; es una rareza del legado que la suite `display` fija.

### Plugin `RedbirdHarness` en el servidor

Los escenarios de `verification/scenarios/` cargan además `plugins/RedbirdHarness.jar` (código en `verification/harness-plugin/`), que expone comandos `rbh` por consola RCON para dirigir al jugador simulado y disparar eventos reales. Entre ellos:

- `rbh interact <player> <x> <y> <z> [left] [sneak]`: construye y dispara `PlayerInteractEvent` sobre el bloque indicado. Sin opciones usa `Action.RIGHT_CLICK_BLOCK` y conserva el comportamiento original; `left` usa `Action.LEFT_CLICK_BLOCK` (por ejemplo, para la varita de claim o interacciones de clic izquierdo) y `sneak` fija `player.setSneaking(true)` antes de construir y disparar el evento, restaurando el estado anterior de `isSneaking()` en un bloque `finally` aunque el evento lance una excepción. Ambos modos son opcionales, se pueden combinar en cualquier orden (`left sneak` o `sneak left`) y la respuesta mantiene el formato `interact <player> <x> <y> <z> block=<tipo> cancelled=<bool> useInteractedBlock=<resultado>`.
- El resto de comandos `rbh` (`perm`, `tp`, `where`, `give`, `inventory`, `sign`, `break`, `place`, `hold`, `openinv`, `click`, `kill`, `respawn`, `staffstate`, etc.) y los kinds de `state` del motor de escenarios (`factions-json`, `factions-players-json`, `claims-json`, `timers-yaml`, etc.) se documentan en `docs/testing/scenario-runner.md`.

Flujo de `smoke.js`:

1. Copia `Lazarus-1.4.6-baseline.jar` a `<servidor>/plugins/Lazarus.jar` salvo `--no-copy-plugin`.
2. Arranca el servidor con Java 8 y espera a que RCON autentique.
3. Ejecuta `list` por RCON antes de conectar.
4. Conecta `PlayerBot` en modo offline con el nombre y la versión configurados; espera el login.
5. Ejecuta cada comando de jugador, espera el primer mensaje de chat posterior y recolecta los mensajes durante `--settle-ms`.
6. Consulta `list` con el jugador conectado, desconecta el bot, vuelve a consultar `list`, ejecuta `lazarus` por consola RCON y detiene el servidor con `stop`.
7. Falla si algún comando no recibió respuesta, si el plugin no quedó habilitado en el log o si el servidor no salió con código 0.

## Comandos

Instalación local (genera `node_modules/`, ignorado por Git):

```bash
cd verification/real_server
npm install --no-audit --no-fund
```

Prueba de humo contra ambos servidores, en secuencia:

```bash
cd verification/real_server
npm run smoke -- --server all
```

Contra un solo servidor:

```bash
node smoke.js --server paper-1.8.8
node smoke.js --server spigot-1.7.10
```

Opciones principales de `smoke.js`:

- `--server paper-1.8.8|spigot-1.7.10|all` (o lista separada por comas)
- `--username HarnessBot`
- `--command /lazarus` repetible
- `--settle-ms 750`, `--timeout-ms 12000`, `--startup-timeout-ms 90000`
- `--plugin-jar <ruta>`, `--no-copy-plugin`
- `--out-dir verification/out/real_server`
- `--config verification/real_server/servers.json`

Jugador contra un servidor ya arrancado:

```bash
cd verification/real_server
node player_cli.js \
  --version 1.7.10 \
  --username CliProbe \
  --command /lazarus \
  --rcon-command list \
  --stop-server \
  --trace ../out/real_server/player-cli-spigot-1.7.10.json
```

`player_cli.js` acepta `--host`, `--port`, `--version`, `--username`, `--command` repetible, `--rcon-command` repetible, `--rcon-port`, `--rcon-password`, `--settle-ms`, `--timeout-ms`, `--stop-server` y `--trace <archivo>`.

Las trazas y logs de ejecución quedan en `verification/out/real_server/`, que está ignorado por Git.

## Versiones y dependencias

- Node: `v26.13.1`
- npm: `12.2.3`
- `minecraft-protocol`: `1.68.0` (fijado exacto en `package.json` y `package-lock.json`)
- `minecraft-data`: `3.120.0`
- `protodef`: `1.19.0`
- `prismarine-chat`: `1.13.0`
- JDK de servidores: Temurin `1.8.0_512` en `/home/andresq/.local/toolchains/jdk8`
- JAR verificado: `/home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar`
  - SHA-256: `bd6e48c9722989191051fb248b6278748e9f72658a04e474da7fce782a090039`

`minecraft-protocol` 1.68.0 declara `1.7` y `1.8.8` entre sus versiones soportadas. El arnés traduce `1.7.10` a la versión de protocolo `1.7` (protocolo 5); `1.8.8` usa protocolo 47. No se necesita autenticación porque ambos servidores tienen `online-mode=false`.

Configuración específica por servidor en `servers.json`:

- `paper-1.8.8`: `/home/andresq/IdeaProjects/redbird-test-servers/paper-1.8.8`, arranque con `-cp server.jar:shims.jar org.bukkit.craftbukkit.Main nogui`.
- `spigot-1.7.10`: `/home/andresq/IdeaProjects/redbird-test-servers/spigot-1.7.10`, arranque con `-jar server.jar nogui`.

## Evidencia de ejecución

### Prueba de humo en ambos servidores

Comando:

```bash
cd /home/andresq/IdeaProjects/Redbird/verification/real_server
node smoke.js --server all
```

Resultado (`exit 0`):

```text
[paper-1.8.8] PASS minecraft=1.8.8 protocol=1.8.8 pluginEnabled=true exit=0
[paper-1.8.8] command=/lazarus responded=true response="------------------------------------------\n Lazarus core made by: qIooIp\n Plugin version: 1.4.6\n------------------------------------------"
[spigot-1.7.10] PASS minecraft=1.7.10 protocol=1.7 pluginEnabled=true exit=0
[spigot-1.7.10] command=/lazarus responded=true response="------------------------------------------\n Lazarus core made by: qIooIp\n Plugin version: 1.4.6\n------------------------------------------"
```

Paper 1.8.8:

- Log: `Starting minecraft server version 1.8.8`
- Servidor: `CraftBukkit version git-PaperSpigot-445 (MC: 1.8.8) (Implementing API version 1.8.8-R0.1-SNAPSHOT)`
- Plugin: `Enabled. Took 1903 ms.`
- Login de juego del bot: `{"entityId":24,"gameMode":0,"dimension":0,"difficulty":1,"maxPlayers":20,"levelType":"flat","reducedDebugInfo":false}`
- Comando enviado: `/lazarus` en `2026-12-24T17:03:13.630Z`
- Respuesta capturada por chat: `------------------------------------------\n Lazarus core made by: qIooIp\n Plugin version: 1.4.6\n------------------------------------------`
- RCON `list`: `0/20` antes de conectar, `1/20` con el bot dentro, `0/20` tras desconectar.
- RCON `lazarus`: `Lazarus core made by: qIooIp` / `Plugin version: 1.4.6` (con códigos `§`).
- Salida del servidor por RCON `stop`: código `0`.
- Traza: `verification/out/real_server/smoke-paper-1.8.8.json`

Spigot/PaperSpigot 1.7.10:

- Log: `Starting minecraft server version 1.7.10`
- Servidor: `CraftBukkit version git-PaperSpigot-a925999 (MC: 1.7.10) (Implementing API version 1.7.10-R0.1-SNAPSHOT)`
- Plugin: `Enabled. Took 826 ms.`
- Login de juego del bot: `{"entityId":23,"gameMode":0,"dimension":0,"difficulty":1,"maxPlayers":20,"levelType":"flat"}`
- Comando enviado: `/lazarus` en `2026-12-24T17:03:34.540Z`
- Respuesta capturada por chat: `------------------------------------------\n Lazarus core made by: qIooIp\n Plugin version: 1.4.6\n------------------------------------------`
- RCON `list`: `0/20` antes de conectar, `1/20` con el bot dentro, `0/20` tras desconectar.
- RCON `lazarus`: `Lazarus core made by: qIooIp` / `Plugin version: 1.4.6` (con códigos `§`).
- Salida del servidor por RCON `stop`: código `0`.
- Traza: `verification/out/real_server/smoke-spigot-1.7.10.json`

### Utilidad de jugador sobre Spigot 1.7.10

Comando ejecutado contra un servidor arrancado por `server.js`:

```bash
node player_cli.js --version 1.7.10 --username CliProbe \
  --command /lazarus --rcon-command list --stop-server \
  --trace ../out/real_server/player-cli-spigot-1.7.10.json
```

Resultado (`exit 0`, salida del servidor `0`):

- Comando: `/lazarus`
- Respuesta: `------------------------------------------\n Lazarus core made by: qIooIp\n Plugin version: 1.4.6\n------------------------------------------`
- RCON `list`: `1/20` con `CliProbe` conectado.
- RCON `stop`: `Stopping the server..`
- Mensajes capturados: bienvenida del plugin, permisos de kit y salida de `/lazarus`.
- Traza: `verification/out/real_server/player-cli-spigot-1.7.10.json`

## Limitaciones

- **Jugador simulado, no cliente real**: `minecraft-protocol` no renderiza el mundo ni valida efectos visuales (hologramas, partículas, dragón, GUIs). El estado de display de scoreboard/tab/títulos se reconstruye desde los paquetes recibidos y se expone con el step `display`, pero no se renderiza como en un cliente gráfico; en 1.7 la cabecera/pie de tab y los títulos no son observables porque el protocolo no define esos paquetes.
- **Versiones legacy**: el arnés apunta a 1.7.10 (protocolo 5, vía versión `1.7` de `minecraft-protocol`) y 1.8.8 (protocolo 47). No hay chat firmado ni claves de sesión porque esos servidores no los usan; si se agrega una versión moderna habrá que manejar chat firmado y el estado de configuración.
- **Diferencias de protocolo**: en 1.7.10 el paquete de chat no trae `position` y el login no trae `reducedDebugInfo`; en 1.8.8 ambos existen. El bot ya contempla esos campos opcionales y extrae texto de componentes JSON y de formato legacy con `§`.
- **Cobertura de captura actual**: `bot.js` registra `chat`, `kick_disconnect` y el estado de display (`scoreboard_*`, `player_info`, `playerlist_header`, `title`). Otros paquetes (action bar, inventarios, entidades, sonidos, hologramas) y mensajes de plugin siguen requiriendo listeners adicionales antes de usarlo para caracterización completa.
- **Respuestas y tiempos**: `smoke.js` espera el primer mensaje posterior al comando y recolecta durante `--settle-ms`; mensajes más tardíos o asíncronos pueden requerir esperas específicas del escenario. También filtra el eco del propio jugador (`<username>`) y mensajes vacíos.
- **Permisos y estado persistente**: el bot entra como jugador offline sin permisos especiales. Comandos como `/f create` modifican datos persistentes en `plugins/Lazarus`; los escenarios deberán restaurar una copia limpia o usar un directorio de datos aislado.
- **Puertos y concurrencia**: ambos servidores usan `25570` y RCON `25575`, por lo que no deben ejecutarse a la vez. `smoke.js --server all` los ejecuta en secuencia.
- **Consola de 1.7.10 y EOF**: si el servidor 1.7.10 se lanza desde una shell con `stdin` cerrado o `/dev/null`, el lector de consola entra en un bucle de `Unknown command` y consume CPU. `server.js` evita el problema manteniendo `stdin` como tubería abierta; para lanzarlo manualmente hay que usar `server.js` o una fuente de `stdin` que no llegue a EOF.
- **Dependencia de red local y JDK 8**: requiere los servidores de prueba en `/home/andresq/IdeaProjects/redbird-test-servers`, el JDK 8 en `/home/andresq/.local/toolchains/jdk8` y los puertos libres.
- **Sin limpieza automática de datos**: `smoke.js` no borra `plugins/Lazarus`; si un escenario necesita estado inicial determinista, la limpieza debe hacerse explícitamente antes de arrancar.

## Cómo construir escenarios y captura de trazas

1. **Ampliar `PlayerBot`** para emitir un registro ordenado de paquetes relevantes con marca de tiempo y payload normalizado. Ya están cubiertos chat, desconexión y estado de display (scoreboard, equipos, tab/player list y títulos/subtítulos); quedan action bar, inventario, entidades, sonidos y mensajes de plugin.
2. **Definir escenarios declarativos** con identificador estable, versión de servidor, nombre de jugador, pasos (conectar, esperar evento, enviar comando o chat, click de inventario, esperar mensaje, consultar estado por RCON, desconectar) y aserciones. El mismo escenario debe poder ejecutarse contra el JAR legado y contra Redbird con los mismos identificadores, según ADR 0001.
3. **Capturar trazas doradas** en JSON versionado: metadatos de runtime y servidor, versión del plugin, paquetes recibidos normalizados, respuestas RCON, estado de jugadores y resultado final. Normalizar campos volátiles como timestamps, IDs de entidad, coordenadas de spawn y tiempos de plugin.
4. **Comparar legado contra Redbird** con un diff de trazas que ignore solo campos declarados volátiles; cualquier diferencia restante debe clasificarse antes de aceptar el cambio.
5. **Aislar estado** por escenario: restaurar `plugins/Lazarus` antes de cada corrida y usar nombres de jugador únicos o limpiar `usercache.json`/datos de jugador.
6. **Mantener el smoke como puerta rápida**: `npm run smoke -- --server all` debe seguir pasando con el JAR legado y con el JAR refactorizado antes de ejecutar escenarios más largos.
