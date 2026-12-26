# Runner de escenarios diferenciales de Kits

- Fecha: 2026-12-24
- Alcance: `verification/scenarios/**`, `verification/real_server/**`, `verification/harness-plugin/**` (arnés) y `verification/out/**` (ignorado por Git).
- Estado: 28 escenarios ejecutados contra `Lazarus-1.4.6-baseline.jar` en Paper 1.8.8 y Spigot 1.7.10; trazas doradas generadas por servidor y comparaciones completas verificadas.

## Objetivo

Ejecutar escenarios declarativos de Kits contra servidores Spigot/Paper reales usando el jugador simulado y el control RCON de `verification/real_server/`, capturar una traza JSON normalizada y compararla contra una traza dorada obtenida del JAR legado. El mismo escenario debe poder ejecutarse contra el JAR legado y contra el JAR refactorizado con `--plugin-jar`, manteniendo los mismos identificadores de escenario y el mismo formato de traza (ADR 0001).

El runner es diferencial: no declara aserciones sueltas, sino que fija el comportamiento observable completo de cada paso (mensajes de chat con formato y texto plano, respuestas RCON, tab completion y archivos de estado seleccionados). Cualquier diferencia no normalizada falla la comparación.

## Arquitectura

| Archivo | Responsabilidad |
|---|---|
| `verification/scenarios/runner.js` | CLI, selección de suite/servidores/escenarios (`--suite`, por defecto `kits`), manejo de señales, generación de plantilla de mundo, escritura de dorados, comparación con `diffValues`, resumen por servidor y código de salida. |
| `verification/scenarios/lib/engine.js` | `ScenarioEngine`: prepara el fixture, arranca/detiene el servidor, ejecuta pasos `connect`, `disconnect`, `login-attempt`, `await-kick`, `chat`, `rcon`, `tab`, `display`, `state`, `stop`, `restart` y `wait`, y construye la traza. Incluye los resúmenes deterministas `summarizeFactionsJson`, `summarizeFactionPlayersJson`, `summarizeClaimsJson` y `summarizeTimersYaml`; el paso `display` delega en `PlayerBot.getDisplaySnapshot()`. |
| `verification/scenarios/lib/fixture.js` | Aislamiento por escenario: directorio de ejecución limpio, copia de JARs, `server.properties`, `ops.json`, recursos YAML del plugin, overrides de configuración, archivos del escenario y plantilla de mundo compartida. |
| `verification/scenarios/lib/yaml.js` | Reemplazo de escalares YAML por ruta punteada, resumen de `kits.yml` (`nombre`, `type`, `delay`) y parser YAML mínimo para `timers.yml`. |
| `verification/scenarios/lib/profile.js` | Resumen determinista de `userdata/<uuid>.json` para `state` con `kind: "profile"`: campos seleccionados sin timestamps y `kitDelays` clasificados como `permanent`, `future` o `expired`. |
| `verification/scenarios/lib/ports.js` | Asignación de puertos libres por plantilla/escenario y comprobación de disponibilidad mediante bind TCP antes de arrancar. |
| `verification/scenarios/lib/normalize.js` | Único normalizador explícito de trazas: duración restante en el mensaje de cooldown, hora/duración de Schedule y duraciones variables de Deathban, DTC, Mountain y uptime de victoria de KoTH/Conquest. |
| `verification/scenarios/kits/scenarios.js` | Definición de los 28 escenarios de Kits. |
| `verification/scenarios/kits/golden/<servidor>/<escenario>.json` | Trazas doradas versionadas, una por servidor y escenario. |
| `verification/scenarios/profiles/scenarios.js` | Definición de los 6 escenarios de perfiles/userdata. |
| `verification/scenarios/profiles/golden/<servidor>/<escenario>.json` | Trazas doradas de `profiles` (6 por servidor, generadas con el JAR legado en la VPS). |
| `verification/scenarios/chat/scenarios.js`, `staffcommands/scenarios.js`, `topcommands/scenarios.js`, `basecommands/scenarios.js`, `timers/scenarios.js`, `abilities/scenarios.js`, `claims/scenarios.js`, `factions/scenarios.js`, `factionscommands/scenarios.js`, `lunar/scenarios.js`, `schedule/scenarios.js`, `loot/scenarios.js`, `hologram/scenarios.js`, `staff/scenarios.js`, `deathban/scenarios.js`, `dtc/scenarios.js`, `king/scenarios.js`, `mountain/scenarios.js`, `restore/scenarios.js`, `koth/scenarios.js`, `conquest/scenarios.js`, `dragon/scenarios.js`, `leaderboard/scenarios.js`, `stats/scenarios.js`, `warps/scenarios.js`, `notes/scenarios.js`, `freeze/scenarios.js`, `staffchat/scenarios.js`, `chatcontrol/scenarios.js`, `blockedcommands/scenarios.js`, `filter/scenarios.js`, `messaging/scenarios.js`, `settings/scenarios.js`, `foundore/scenarios.js`, `bottle/scenarios.js`, `inventory/scenarios.js`, `border/scenarios.js`, `logout/scenarios.js`, `disabledblocks/scenarios.js`, `disenchant/scenarios.js`, `expamplifier/scenarios.js`, `goldenapple/scenarios.js`, `netherportaltrap/scenarios.js`, `recipes/scenarios.js`, `cobwebremover/scenarios.js`, `purge/scenarios.js`, `reclaim/scenarios.js`, `autosmelt/scenarios.js`, `salvage/scenarios.js`, `mapkit/scenarios.js`, `deathsign/scenarios.js`, `signelevator/scenarios.js`, `rankrevive/scenarios.js`, `headdrop/scenarios.js`, `stattrak/scenarios.js`, `crowbar/scenarios.js`, `killstreak/scenarios.js`, `combattag/scenarios.js`, `spawnteleport/scenarios.js`, `endportal/scenarios.js`, `reboot/scenarios.js`, `potionlimiter/scenarios.js`, `kitmap/scenarios.js`, `portal/scenarios.js`, `entitylimiter/scenarios.js`, `minecartelevator/scenarios.js`, `mobstack/scenarios.js`, `rankannouncer/scenarios.js`, `eotw/scenarios.js`, `combatlogger/scenarios.js`, `enderpearl/scenarios.js`, `enchantlimiter/scenarios.js`, `deathmessage/scenarios.js`, `subclaim/scenarios.js`, `sotw/scenarios.js`, `pvpprot/scenarios.js`, `dynamic/scenarios.js` | Definiciones de las suites de Chat, StaffCommands, TopCommands, BaseCommands, Timers, Claims, Factions, FactionsCommands, Lunar, Abilities, Schedule, Loot, Hologram, Staff, Deathban, DTC, King, Mountain, Restore, KoTH, Conquest, Dragon, Leaderboard, Stats, Warps, Notes, Freeze, StaffChat, ChatControl, BlockedCommands, Filter, Messaging, Settings, FoundOre, Bottle, Inventory, Border, Logout, DisabledBlocks, Disenchant, ExpAmplifier, GoldenApple, NetherPortalTrap, Recipes, CobwebRemover, Purge, Reclaim, AutoSmelt, Salvage, Mapkit, DeathSign, SignElevator, RankRevive, HeadDrop, Stattrak, Crowbar, Killstreak, CombatTag, SpawnTeleport, EndPortal, Reboot, PotionLimiter, Kitmap, Portal, EntityLimiter, MinecartElevator, MobStack, RankAnnouncer, EOTW, CombatLogger, EnderPearl, EnchantLimiter, DeathMessage, Subclaim, SOTW, PvpProt y DynamicEvent. |
| `verification/scenarios/<suite>/golden/<servidor>/<escenario>.json` | Trazas doradas versionadas de cada suite (Schedule 10×2, Loot 8×2, Hologram 7×2, Staff 5×2, Deathban 6×2, DTC 3×2, King 3×2, Mountain 2×2, Restore 4×2, KoTH 4×2, Conquest 4×2, Dragon 4×2, Leaderboard 3×2, Stats 2×2, Warps 2×2, Notes 2×2, Freeze 2×2, StaffChat 2×2, ChatControl 2×2, BlockedCommands 2×2, Filter 2×2, Messaging 2×2, Settings 2×2, FoundOre 2×2, Bottle 2×2, Inventory 2×2, Border 2×2, Logout 2×2, DisabledBlocks 2×2, Disenchant 2×2, ExpAmplifier 2×2, GoldenApple 2×2, NetherPortalTrap 2×2, Recipes 2×2, CobwebRemover 2×2, Purge 2×2, Reclaim 2×2, AutoSmelt 2×2, Salvage 2×2, Mapkit 2×2, DeathSign 2×2, SignElevator 2×2, RankRevive 2×2, HeadDrop 2×2, Stattrak 2×2, Crowbar 2×2, Killstreak 2×2, CombatTag 2×2, SpawnTeleport 4×2, EndPortal 2×2, Reboot 2×2, PotionLimiter 2×2, Kitmap 2×2, Portal 2×2, EntityLimiter 2×2, MinecartElevator 2×2, MobStack 2×2, RankAnnouncer 3×2, EOTW 3×2, CombatLogger 3×2, EnderPearl 2×2, EnchantLimiter 2×2, DeathMessage 2×2, Subclaim 2×2, SOTW 2×2, PvpProt 2×2, DynamicEvent 2×2, Chat 2×2, StaffCommands 3×2, TopCommands 4×2, BaseCommands 4×2, Timers 3×2, Claims 3×2, Factions 3×2, FactionsCommands 3×2, Lunar 2×2, Abilities 4×2). |
| `verification/scenarios/display/scenarios.js`, `verification/scenarios/display/golden/<servidor>/<escenario>.json` | Suite `display` (3 escenarios de scoreboard/tab) y sus 6 dorados versionados. |
| `verification/real_server/bot.js`, `server.js`, `rcon.js` | Arnés de jugador, proceso Java y cliente RCON reutilizados. `bot.js` mantiene por bot el estado de scoreboard/equipos/títulos/player list/tab para el step `display`. |
| `verification/harness-plugin/` | Plugin `RedbirdHarness` (`rbh online`, `perm`, `inventory`, `tp`, `where`, `clear`, `has`, `run`, `give`, `armor`, `sign` (con modo opcional `raw` antes de las cuatro líneas para no traducir `&`; sin él traduce colores), `interact`, `break`, `signlines`, `holo dump/update`, `staffstate`, `cansee`, `openinv`, `click`, `hold`, `place` (con modo opcional `placed` para fijar el tipo del bloque antes del evento), `interact` (con modos opcionales `left` para `LEFT_CLICK_BLOCK` y `sneak` para fijar `setSneaking(true)` durante el evento y restaurar el estado previo), `breakexp`, `bantime`, `kill`, `respawn`, `lookat`, `drop`, `food`, `consume`, `attack`, `block`, `setblock` (con modo opcional `raw`), `recipes`; limpieza de attachments en `PlayerQuitEvent`). Su JAR compilado se toma de `verification/harness-plugin/target/RedbirdHarness.jar`. |

Flujo de `runner.js`:

1. Parsea argumentos y valida el JAR del plugin y el JAR del arnés.
2. Por cada servidor seleccionado, obtiene o genera la plantilla de mundo en `verification/out/scenarios/templates/<servidor>/` (marcador `.ready`).
3. Por cada escenario, elige un par de puertos libres en loopback, crea un `runtimeDir` limpio en `verification/out/scenarios/runtime/<servidor>/<escenario>/`, arranca el servidor, espera RCON y `rbh online`, ejecuta los pasos y guarda la traza. Si el arranque RCON falla por la carrera conocida de Paper 1.8.8, reintenta el arranque hasta seis veces.
4. En modo `--write-golden` escribe `verification/scenarios/<suite>/golden/<servidor>/<escenario>.json`. En modo comparación lee el dorado, aplica `diffValues` y, si falla, guarda la traza actual en `verification/out/scenarios/actual/<servidor>/<escenario>.json` e imprime hasta 20 diferencias.
5. En `finally` fuerza la limpieza del servidor y borra el `runtimeDir` salvo `--keep-runtime`. Las señales `SIGINT`/`SIGTERM` detienen el motor o el servidor generador de plantilla activo.

## Aislamiento y reproducibilidad del fixture

- **Directorio limpio por escenario**: `prepareFixture` borra y recrea `verification/out/scenarios/runtime/<servidor>/<escenario>/`. Nada se reutiliza entre escenarios salvo la plantilla de mundo y los JARs de servidor/arnés.
- **Sin dependencia de datos persistentes del servidor de pruebas**: de `/home/andresq/IdeaProjects/redbird-test-servers/<servidor>/` solo se leen `server.jar` y, en Paper 1.8.8, `shims.jar`; no se usan sus plugins, mundos, logs, `server.properties`, `ops.json`, `usercache.json` ni `plugins/Lazarus`. Los JARs se enlazan duro si es posible y si no se copian.
- **Plantilla de mundo**: se genera una sola vez por servidor con el servidor "vanilla" (sin plugins) y se guarda en `verification/out/scenarios/templates/<servidor>/` con marca `.ready`. Usa `level-type=FLAT`, `level-seed=1337`, `allow-nether=false`, `generate-structures=false`, `view-distance=4`, `max-players=20`, `online-mode=false`, `pvp=true`, `spawn-protection=0`, `enable-rcon=true`, puertos libres elegidos para la plantilla y contraseña/JDK/host tomados de `servers.json`. Solo se copian los directorios de mundo (`world`, `world_nether`, `world_the_end`) al runtime del escenario. El generador se mata si falla el arranque o la parada.
- **Plugin y arnés**: el JAR bajo prueba se copia como `plugins/Lazarus.jar` y el arnés como `plugins/RedbirdHarness.jar`. Los recursos `.yml` de la raíz del JAR del plugin (`config.yml`, `language.yml`, `kits.yml`, etc.) se extraen a `plugins/Lazarus/` antes de aplicar overrides.
- **Overrides de configuración**: `prepareFixture` recibe el `config` del escenario, lo ordena y reemplaza escalares por ruta punteada en `config.yml`. Siempre fuerza `COMMANDS_COOLDOWN: 0` para desactivar el cooldown global de comandos de 2 s del `DynamicEventHandler` y evitar mensajes de "command cooldown" que enmascaren las respuestas de Kits. Los escenarios usan por defecto `KITS.FIRST_JOIN_KIT_ENABLED: false`; se activa en los tres escenarios `kit-first-join-*` y `KITMAP_MODE.ENABLED: true` en `kit-kitmap-mode-on-outside` y `kit-kitmap-mode-on-inside`. La lista de overrides aplicados se incluye en `trace.config`.
- **Ops y permisos**: `ops.json` se genera a partir de los jugadores del escenario con `op: true` usando el UUID offline (`OfflinePlayer:<nombre>` MD5). Los jugadores no operadores reciben permisos mediante attachments temporales con `rbh perm <jugador> grant|revoke|reset <nodo>`; el arnés elimina los attachments en `PlayerQuitEvent`, por lo que al reconectar se parte de cero.
- **Fixture de zona segura**: solo `kit-kitmap-mode-on-inside` aporta `scenario.files`: `plugins/Lazarus/factions/factions.json` con `SpawnFaction` (`id 00000000-0000-0000-0000-000000000001`, `safezone: true`) y `plugins/Lazarus/factions/claims.json` con un claim `0..63` en el mundo `world` para ese dueño. Se escribe después de extraer recursos y copiar el mundo. El resto de escenarios no asume claims persistidos.
- **Reinicios**: los pasos `stop` y `restart` reutilizan intencionalmente el mismo `runtimeDir` para verificar persistencia en `kits.yml` y userdata. El siguiente escenario vuelve a partir de un directorio limpio.
- **Puertos**: de `verification/real_server/servers.json` se toman host, contraseña RCON y JDK; los puertos de juego y RCON se eligen libres en cada ejecución de la plantilla y de cada escenario mediante `findFreePort` sobre `127.0.0.1`. Esto evita reutilizar un puerto que quedó en `TIME_WAIT` entre escenarios. Además, `server.properties` fija `server-ip=127.0.0.1`, de modo que juego y RCON sólo escuchan en loopback y no quedan expuestos en una VPS pública. Antes de cada arranque se ejecuta `waitForPortsFree` sobre los puertos elegidos. Los escenarios se ejecutan en secuencia estricta.
- **Carrera de arranque RCON en Paper 1.8.8**: el servidor inicia el hilo RCON antes de marcar su bandera de activo; ocasionalmente el hilo ve la bandera en falso, cierra el `ServerSocket` y termina aunque el log ya haya impreso `RCON running on ...`. El cliente recibe `ECONNREFUSED`. No es una diferencia del plugin: el runner mata el servidor fallido, espera y reintenta el arranque hasta seis veces; los logs de intentos quedan como `<escenario>.log` y `<escenario>-startN.log`. En la VPS conviene usar `--startup-timeout-ms 20000` para que cada intento fallido cueste 20 s y no 90 s.

## Formato de traza normalizada

Cada dorado es un JSON con esta forma:

```json
{
  "scenario": "kit-first-join-op",
  "server": "paper-1.8.8",
  "config": {
    "COMMANDS_COOLDOWN": 0,
    "KITS.FIRST_JOIN_KIT_ENABLED": true
  },
  "steps": [
    { "id": "server-start", "action": "server-start", "rcon": "Online: " },
    { "id": "join-first", "action": "connect", "player": "Admin", "messages": { "Admin": [ { "formatted": "...", "plain": "..." } ] } }
  ]
}
```

- **Sin timestamps ni metadatos volátiles**: no se guardan fechas, `timestamp`, `sender`, `position`, `raw`, IDs de entidad, tiempos de arranque del plugin, rutas absolutas ni hashes de JAR. `trace.server` es el identificador lógico del servidor y `trace.config` son solo los overrides aplicados.
- **Mensajes de chat**: cada mensaje capturado por el bot se reduce a `{ formatted, plain }`.
  - `formatted` conserva colores y estilos como códigos `§` canónicos. El bot parsea componentes JSON (1.8.8/1.7.10 entregan componentes JSON de chat), fusiona runs adyacentes con el mismo estilo y emite `§r` al volver a estilo por defecto. Si un servidor enviara texto legacy sin JSON, se conserva tal cual.
  - `plain` elimina los códigos `§[0-9a-fk-or]`.
  - Los mensajes se recolectan por jugador desde un cursor tomado antes de cada paso: un jugador nuevo parte de 0 y los ya conectados reciben solo lo ocurrido durante el paso (incluidos broadcasts de join/quit o mensajes a otros jugadores).
- **RCON**: las respuestas de todos los paquetes de una misma petición se concatenan en orden de petición. `normalizeRcon` convierte `\r\n` y `\r` en `\n` y elimina saltos finales, conservando saltos internos y códigos `§` si el emisor los incluye. El cliente soporta respuestas multipaquete (los servidores 1.7/1.8 dividen respuestas de más de 4096 caracteres en tramas con el mismo `requestId`) con una espera de drenaje de 100 ms.
- **Inventarios por RCON**: `rbh inventory <jugador>` imprime una cabecera `inventory <jugador> count=N` y luego las líneas de slots en orden fijo: slots 0..35 del inventario y después armadura 36..39 desde `getArmorContents()`. Los encantamientos se ordenan con `TreeMap` por nombre y se separan por comas. Este orden es determinista y no depende del orden interno de Bukkit.
- **Estado de archivos**: `kind: kits-yaml` resume `kits.yml` en un array ordenado según el archivo con `{name, type, delay}` por kit; ignora Base64 de `contents`/`armor`, comentarios y formato YAML. `kind: exists` devuelve solo `exists`. `kind: profile` resume `userdata/<uuid>.json` con `{uuid, name, kills, deaths, killstreak, highestKillstreak, balance, lives, spawnCredits, reclaimUsed, settings, ignoring, notes, lastKills, lastDeaths, kitDelays}`; omite `lastLocation` y cualquier campo volátil, y convierte cada valor de `kitDelays` en `permanent` (`-1`), `future` (mayor que ahora) o `expired` (resto), ordenando las claves. Si el archivo no existe devuelve `exists: false` y `profile: null`. `kind: schedule` resume `games/schedule.json` con `{exists, empty, schedules}` ordenado por `id`; `kind: loot` resume `games/loot.json` con `{exists, empty, entries}` ordenado por nombre y sin Base64; `kind: hologram` resume `holograms/holograms.json` con `{exists, empty, entries}` en orden de archivo y `{id, location, type, lines, leaderboardType}`. Los kinds opt-in añadidos para Facciones, Claims y Timers se detallan en la tabla siguiente; no cambian el formato de los kinds existentes.

### Kinds de `state` para Facciones, Claims y Timers

Todos los kinds nuevos devuelven `{path, kind, exists, empty, messages}` más el campo de resumen indicado (`factions`, `players`, `claims` o `sections`). Si el archivo no existe o está vacío, `exists`/`empty` lo reflejan y el resumen es `[]`; un JSON mal formado falla el paso con el error de parseo del motor y una raíz o entrada de tipo incorrecto falla con un mensaje explícito (`<archivo> is not an array`, `<archivo> entry <n> is not an object`, etc.). Los campos ausentes o `null` se conservan como `null`. Para hacer deterministas los UUID aleatorios v4 que genera `UUID.randomUUID()` al crear facciones (por ejemplo, las facciones sistema por defecto o una facción creada con `/f create`), se sustituyen por alias locales del archivo `faction-1`, `faction-2`, ... asignados en el orden documentado; los UUID deterministas de fixtures u offline (v3 u otros que no sean v4 RFC 4122) se conservan literales para poder comprobar referencias entre archivos. Los alias de facciones aleatorias son locales a cada archivo resumen y no deben compararse entre archivos distintos.

| Kind | Archivo típico y campo de resumen | Formato exacto y orden |
|---|---|---|
| `factions-json` | `plugins/Lazarus/factions/factions.json` → `factions` | Array ordenado por `name`, `type`, `deathban`, `color`, `safezone` y luego por id (los UUID aleatorios v4 se aliasan); cada entrada es `{id, name, type, deathban, color, safezone}`. `type` es el tipo serializado (`PlayerFaction`, `SpawnFaction`, `RoadFaction`, `SystemFaction`, `ConquestFaction`, `DtcFaction`, `KothFaction`, `MountainFaction`); `color` conserva literalmente `§`/`&` para verificar `stripFactionColor`; `color` y `safezone` son `null` cuando el JSON no los trae (por ejemplo, en `PlayerFaction`). `claims` no se incluye porque es `transient` en `Faction` y no se serializa en `factions.json`; los claims se verifican con `claims-json`. |
| `factions-players-json` | `plugins/Lazarus/factions/players.json` → `players` | Array ordenado por `uuid`, `factionId`, `role`, `chatType`; cada entrada es `{uuid, factionId, role, chatType}`. `uuid` se conserva literal; `factionId` aleatorio v4 se aliasa por orden de primera aparición; las entradas huérfanas permanecen visibles y los campos `transient` (invitaciones, cooldowns) no aparecen. |
| `claims-json` | `plugins/Lazarus/factions/claims.json` → `claims` | Array ordenado por `worldName`, `minX`, `maxX`, `minZ`, `maxZ`, `ownerId`; cada entrada es `{ownerId, worldName, minX, maxX, minZ, maxZ}`. Se omiten `_id`/`id` (ObjectId de Mongo) y cualquier otro campo; `ownerId` aleatorio v4 se aliasa por orden de primera aparición. |
| `timers-yaml` | `plugins/Lazarus/timers.yml` → `sections` | Array ordenado por nombre de sección; cada sección es `{name, type: "map", keys}` para secciones con mapa (incluida `{}` vacía, con `keys: []`) o `{name, type, positive?, value?}` para escalares. En `type: "map"`, `keys` es un array ordenado por `key`, `type`, `positive`, `value` con `{key, type, positive? , value?}`: los UUID aleatorios v4 de la clave se sustituyen por `<random-uuid>` (repetido si hay varias), `type` es `number`/`boolean`/`string`/`null`/`map`/`list`; para números dinámicos se omite el valor exacto y solo se incluye `positive` (`> 0`); booleanos y cadenas incluyen `value`. En escalares, los números dinámicos (segundos restantes de `EotwTimer`, `SotwTimer`, `KeySaleTimer`, `SaleTimer`, `PurgeTimer`) solo exponen `type: "number"` y `positive`, sin el número exacto; los `null` quedan como `type: "null"`. Una raíz que no sea un mapeo o una línea YAML mal formada falla con `timers.yml ...`. |

Los kinds `factions-json`, `factions-players-json`, `claims-json` y `timers-yaml` son opt-in: los escenarios existentes que usan otros kinds no cambian sus trazas doradas.
- **Tab completion**: `matches` es el array de sugerencias devuelto por el paquete `tab_complete`, sin reordenar ni filtrar en Node.
- **Pasos**:
  - `connect`: `player`, `messages` de todos los jugadores del escenario.
  - `disconnect`: `player`, `messages` (incluye la instantánea del jugador que se va antes de borrarlo del mapa).
  - `chat`: `player`, `command`, `messages`.
  - `rcon`: `command`, `output`, `messages`.
  - `tab`: `player`, `text`, `matches`.
  - `display`: `player`, `display` (snapshot determinista de scoreboard, equipos, título/subtítulo y player list/tab; sin `messages`). Detalle y formato exacto en la sección siguiente.
  - `state`: `path`, `kind`, `exists`, `empty` y `factions`/`players`/`claims`/`sections` u otro campo de resumen según el `kind` (`kits`, `profile`, `schedules`, `entries`, etc.), `messages`.
  - `stop`: `disconnected` (orden de conexión) y `exitCode`.
  - `restart`: `rcon` con el `rbh online` inicial.
  - `wait`: `ms` transcurridos; espera explícita sin capturar mensajes, usada solo para ventanas de expiración acotadas.

### Step `display`

Step opt-in para capturar el estado de display del cliente simulado sin ejecutar comandos ni enviar paquetes. No cambia el formato de los pasos existentes y no se usa en ninguna suite previa.

```json
{
  "id": "display-leader-after-focus",
  "action": "display",
  "player": "Leader",
  "options": { "settleMs": 1200 }
}
```

- **Entrada**: `player` debe estar conectado; si no, el paso falla con `player not connected: <player>`. `options.settleMs` (o `step.settleMs` si no hay `options`) es opcional: número no negativo de milisegundos que se espera antes de tomar la instantánea; un valor inválido falla con `invalid display settleMs: <valor>`. El campo `options` no se copia a la traza.
- **Salida**: `{ id, action: "display", player, display }`. El paso no incluye `messages`; los mensajes siguen capturándose en los pasos `connect`/`chat`/`rcon`/etc. No altera los pasos existentes ni sus dorados.

Formato exacto de `display`:

```json
{
  "id": "display-leader",
  "action": "display",
  "player": "Leader",
  "display": {
    "scoreboard": {
      "objectives": [
        {
          "name": "lazarus",
          "displayName": "§d§lHCF §8(§cMap I§8)",
          "criterion": "integer",
          "slot": "sidebar",
          "scores": [
            { "entry": "§1§7§m------", "score": 5 },
            { "entry": "§c§lClaim§7: ", "score": 4 }
          ]
        }
      ],
      "teams": [
        {
          "name": "§8§3members",
          "displayName": "§8§3members",
          "prefix": "§a",
          "suffix": "",
          "nametagVisibility": "always",
          "members": ["Leader", "Member"]
        }
      ]
    },
    "title": null,
    "subtitle": null,
    "playerList": {
      "header": "\n§5§lLazarus HCF core\n",
      "footer": "\n§bMC-Market: §r§fhttps://www.mc-market.org/resources/11362\n",
      "entries": [
        { "name": "Leader", "displayName": null }
      ]
    }
  }
}
```

Reglas de construcción y determinismo:

- **Textos**: todos los campos de texto (`displayName`, `prefix`, `suffix`, `header`, `footer`, `title`, `subtitle` y `playerList.entries[].displayName`) se guardan como texto formateado canónico con códigos `§` usando el mismo parser de componentes JSON/legacy que los mensajes de chat (`formatMessage`), pero sin el objeto `plain` y sin pasar por `normalize.js`.
- **Objetivos** (`scoreboard.objectives`, ordenados por `name`): cada uno tiene `name` (nombre interno), `displayName`, `criterion` (campo `type` de `scoreboard_objective` en 1.8; `null` en 1.7 porque el paquete no lo trae), `slot` (`list`, `sidebar`, `belowName`, `slot-<n>` o `null` si no está en ningún display slot) y `scores` (pares `{entry, score}` ordenados por `score` descendente y luego por `entry` ascendente, que es el orden visible en el sidebar). Se actualizan con acciones crear/modificar/eliminar de `scoreboard_objective`, `scoreboard_display_objective` y `scoreboard_score`. Una eliminación de score solo se aplica si `scoreName` coincide con un objetivo existente; el `resetScore` del legado envía objetivo `""` y por tanto las entradas antiguas permanecen visibles en el cliente (rarezas fijadas en `display-staff-vanish-placeholders`).
- **Equipos** (`scoreboard.teams`, ordenados por `name`): `name` es el nombre de equipo del paquete, `displayName` el campo `name` del paquete, `prefix`/`suffix`, `nametagVisibility` (`nameTagVisibility` en 1.8; `null` en 1.7) y `members` (lista única ordenada alfabéticamente). Se procesan los modos crear/eliminar/actualizar/añadir/quitar; al añadir un miembro a un equipo se elimina de cualquier otro equipo para reproducir la exclusividad del scoreboard cliente. No se capturan `friendlyFire`, `color`, `ping` ni UUID.
- **Título/subtítulo**: `title`/`subtitle` reflejan el último paquete `title` de 1.8 (acciones 0/1; 3 limpia título y 4 limpia ambos); en 1.7 y con el JAR legado que no emite títulos quedan `null`.
- **Player list/tab**: `playerList.header` y `footer` salen de `playerlist_header` (solo 1.8; en 1.7 quedan `null` porque el protocolo no define el paquete y el servidor solo envía cabecera/pie a clientes >= 47). `entries` es una lista de `{name, displayName}` en orden de primera inserción de paquetes (sin reordenar): en 1.8 incluye jugadores reales y las 80 entradas falsas de la tab con su `displayName` actualizado por `update_display_name`; en 1.7 `displayName` es siempre `null` (el paquete 1.7 solo trae `playerName`/`online`/`ping`) y las líneas de la tab viven en `scoreboard.teams` (`§x§y§r` con prefijo/sufijo). Para hacer determinista 1.7 frente a la carrera de `player_info` reales con la limpieza de tab del plugin, el snapshot 1.7 solo incluye entradas respaldadas por un equipo homónimo (las 60 filas estables de tab) y omite las entradas reales volátiles; en 1.8 no se filtra ninguna entrada.
- **Omitidos por volátiles**: `ping`, UUID (incluidos los UUID v4 aleatorios de perfiles falsos de 1.8), propiedades/skins, gamemode, tiempos de título y cualquier timestamp. El estado es por bot y no se comparte entre conexiones.

## Normalizadores

Existe un único normalizador explícito en `verification/scenarios/lib/normalize.js`, aplicado a `formatted` y `plain` de cada mensaje antes de escribir o comparar la traza:

```text
^(.*You cannot use kit .*?for: (?:§[0-9a-fk-or])*)(.+)$
  -> $1<duration>
```

- **Qué normaliza**: el sufijo de duración restante en el mensaje `KITS.EXCEPTION.COOLDOWN` (`You cannot use kit <kit> for: <time>`), las duraciones dinámicas de denegación de manzana (`You are on golden apple cooldown for: <time>` / `You are on super golden apple cooldown for: <time>`) y de los mensajes de comando `/goldenapple`/`/gapple` (`Normal golden apple cooldown: <time>` / `Enchanted golden apple cooldown: <time>`), conservando prefijos, colores y el resto del texto. Los mensajes de inicio de cooldown (`Starting cooldown at ...`) usan valores fijos de configuración y no se normalizan.
- **Por qué es necesario**: el legado calcula `<time>` con `DurationFormatUtils.formatDurationWords(availableAt - System.currentTimeMillis(), true, true)`. Aunque el kit `SlowKit` tenga demora fija de 3600 s, el tiempo restante real varía con milisegundos/segundos transcurridos entre el uso y el mensaje y puede cruzar de `59 minutes 59 seconds` a `59 minutes 58 seconds` o `1 hour` según la carga del host. Sin este normalizador la traza sería flaky.
- **Qué no se normaliza**: los mensajes de `/kit delay` imprimen duraciones derivadas de un valor de entrada fijo (`0 seconds`, `1 second`, `59 minutes 59 seconds`, `1 hour`, `30 minutes`, `1 day`, `1 hour 30 minutes`, `-1 seconds`, etc.) y se comparan literalmente. Tampoco se normalizan nombres de kits, colores, orden de listas, contenidos de inventarios, respuestas RCON ni diferencias entre servidores. Cualquier diferencia semántica restante debe fallar.

Medidas de determinismo que no son normalizadores:

- Los escenarios de primer ingreso esperan el mensaje del kit programado 5 ticks después del join con `waitForChat` (timeout 5 s) en lugar de dormir un tiempo fijo.
- Tras cada `disconnect`, el motor espera a que `rbh online` ya no liste al jugador y añade 500 ms para que termine el guardado async de userdata en `PlayerQuitEvent` antes de permitir un rejoin o un `stop`.
- Cada paso `chat`/`rcon` espera a la respuesta y luego a una ventana de silencio (`waitForQuiet`, 120 ms por defecto) para capturar mensajes adicionales sin depender de sleeps largos.
- Las listas de kits se ordenan en el plugin; el arnés imprime inventarios y encantamientos en orden fijo; el resumen de `kits.yml` preserva el orden de inserción estable del archivo.
- `COMMANDS_COOLDOWN=0` evita el cooldown global de comandos; `server.properties` y plantilla de mundo usan semilla y configuración fijas; los puertos se comprueban antes de cada arranque.

Diferencias entre servidores no normalizadas: cada servidor tiene su propio dorado. Se observó una diferencia real y determinista: en Spigot 1.7.10 la aplicación del kit `Archer` dispara mensajes de warmup de clase PvP (`Archer class warming up.` y, al dar otro kit, `Archer class warmup cancelled!`) en `kit-kitmap-mode-on-inside` y `kit-give-console-bypass`; Paper 1.8.8 no los emite. El resto de mensajes, tab completion, respuestas RCON e inventarios (count=40 en Archer) coinciden entre ambos servidores en los 28 escenarios.

## Comandos

Requisitos: Node con dependencias instaladas en `verification/real_server/` (`node_modules` está ignorado), JDK 8 en `/home/andresq/.local/toolchains/jdk8`, servidores en `/home/andresq/IdeaProjects/redbird-test-servers/paper-1.8.8` y `spigot-1.7.10`, y `verification/harness-plugin/target/RedbirdHarness.jar`. Si se modifica el plugin del arnés, hay que recompilarlo (`mvn -f verification/harness-plugin/pom.xml package`).

Instalar dependencias Node (solo si hace falta):

```bash
cd /home/andresq/IdeaProjects/Redbird/verification/real_server
npm install --no-audit --no-fund
```

Listar escenarios:

```bash
cd /home/andresq/IdeaProjects/Redbird
node verification/scenarios/runner.js --list
```

Generar los dorados finales con el JAR legado en ambos servidores:

```bash
cd /home/andresq/IdeaProjects/Redbird
node verification/scenarios/runner.js \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --write-golden
```

Comparar contra los dorados en ambos servidores (sin `--write-golden`):

```bash
cd /home/andresq/IdeaProjects/Redbird
node verification/scenarios/runner.js \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all
```

Comparar contra el JAR refactorizado de Redbird:

```bash
node verification/scenarios/runner.js \
  --plugin-jar /ruta/al/lazarus-refactorizado.jar \
  --server all --scenario all
```

Opciones útiles: `--suite kits|profiles`, `--server paper-1.8.8|spigot-1.7.10|all|lista,con,comas`, `--scenario id|id1,id2|all`, `--harness-jar <ruta>`, `--golden-dir <ruta>`, `--out-dir <ruta>`, `--keep-runtime`, `--verbose`, `--startup-timeout-ms 90000`, `--list`. `--suite` es opcional y por defecto usa `kits`, de modo que los comandos existentes y las rutas `verification/scenarios/kits/golden` no cambian; cada suite descubre su `verification/scenarios/<suite>/scenarios.js` y sus dorados por defecto en `verification/scenarios/<suite>/golden`.

El código de salida es `0` solo si todos los escenarios comparados pasan (o todos los dorados se escriben sin error). El modo comparación sale con `1` si falta un dorado, hay diferencias o un paso falla. Las salidas de ejecución (logs, runtime, plantilla, trazas actuales de fallos) quedan en `verification/out/scenarios/`, ignorado por Git.

Antes de ejecutar escenarios conviene mantener la puerta rápida del arnés (`cd verification/real_server && npm run smoke -- --server all`). Los escenarios y el smoke usan los mismos puertos y no deben ejecutarse a la vez.

## Matriz de escenarios (28)

Todos los escenarios usan `COMMANDS_COOLDOWN=0`, `KITS.FIRST_JOIN_KIT_ENABLED=false` salvo indicación, mundo plantilla limpio y arnés `RedbirdHarness`.

| ID | Propósito | Jugadores / configuración | Cobertura principal |
|---|---|---|---|
| `kit-usage-op` | Uso de `/kit`, alias y ayuda de edición para op | Admin (op) | `/kit` y `/kits` muestran ayuda admin; `/kit edit` sin args y con kit inexistente. |
| `kit-usage-player` | Uso de `/kit`, alias y kit inexistente para no op | Player | Ayuda de jugador; `/kits`; `/kit NoSuchKit`. |
| `kit-list-noperm` | `list` exige `lazarus.kits.list` antes de informar vacío | Player | `/kit list` sin permiso; grant de `lazarus.kits.list`; lista vacía. |
| `kit-list-permission-colors` | Permiso específico, colores de cooldown y kit Starter de un solo uso | Player | Lista vacía, grant de `lazarus.kit.Starter`, lista verde, uso, inventario (2 ítems), lista roja, segundo uso rechazado y mismo inventario. |
| `kit-list-wildcard-reconnect` | Wildcard de kits, permiso de lista no implícito, orden y reset al salir | Admin (op), Wild | `lazarus.kit.*` sin `lazarus.kits.list` da error de permiso; con ambos, lista ordenada `Alpha, Beta, Starter`; tras reconectar se pierden permisos y la lista vuelve a vacío al regrantar solo `list`. |
| `kit-list-op-special-bypass` | Op ve todos los kits ordenados y omite el color de cooldown | Admin (op) | Lista inicial de 9 kits; uso de `King` (`-1`); la lista sigue verde por bypass implícito de op. |
| `kit-list-sorting` | Orden ASCII sensible a mayúsculas | Admin (op) | Crea `_Under`, `Zeta`, `Alpha`, `alpha`, `Beta`, `beta` y lista todo en orden ASCII. |
| `kit-create-valid-invalid` | `create` válido, inválido, minúsculas, faltantes y extra | Admin (op) | 11 variantes de `/kit create` (args faltantes, `NORMAL`, `KITMAP`, tipos en minúsculas, tipos inválidos/`SPECIAL`, demora inválida, argumento extra) y lista resultante. |
| `kit-create-duplicate-quirk` | Rareza de duplicados y tipo en `create` | Admin (op) | `/kit create Starter NORMAL 9` no detecta duplicado porque busca `args[1]` (`NORMAL`); crea kit `NORMAL`; luego bloquea `Fresh NORMAL` pero permite `Fresh KITMAP`; lista con `Starter` duplicado. |
| `kit-delay-values` | Valores, unidades, errores y persistencia de `delay` al apagar | Admin (op) | Crea `DelayKit` y ejecuta 16 casos (`0`, `1`, `3599`, `1h`, `30m`, `1d`, `1h30m`, `0s`, `-1`, `-5`, `abc`, `5q`, faltantes, kit desconocido, argumento extra); `stop` y resumen de `kits.yml`. |
| `kit-remove-cases` | `remove` correcto, desconocido, especial, uso y permiso | Admin (op), Player | No op denegado; uso; kit inexistente; `King` especial protegido; elimina `TempKit`; segundo intento; lista final. |
| `kit-args-and-case` | Mayúsculas de subcomando, búsqueda de kit, eco de demora y extras | Admin (op) | `/kit LIST`; crea `MixedCase`; `/kit delay mixedcase 1 extra` imprime el nombre crudo; uso con mayúsculas y extra; `edit` faltante/desconocido; `remove MIXEDCASE extra` usa nombre canónico; lista. |
| `kit-use-delay-zero` | Demora 0 nunca entra en cooldown | Admin (op), Player | Crea `ZeroKit` 0; lista; dos usos consecutivos con lista verde entre ambos. |
| `kit-use-cooldown-bypass` | Cooldown activo, color rojo, bypass y bypass implícito de op | Admin (op), Player | Op usa `SlowKit` (3600 s) dos veces; Player usa, ve rojo, recibe mensaje de cooldown normalizado; grant `lazarus.kits.delay.bypass` vuelve verde y permite usar. |
| `kit-names-tricky` | Nombres mixtos, largo y búsqueda sin distinguir mayúsculas | Admin (op), Player | Crea `MiXeD_Case` y nombre largo; Admin usa el largo en minúsculas; Player con permiso exacto usa `mixed_case`; lista. |
| `kit-give-player-to-other` | `give` de jugador a otro, destinos/kits inválidos, uso y permiso | Admin (op), Receiver | Da `Starter` a Receiver (inventario 2); jugador/kit inexistentes; argumentos faltantes; Receiver sin permiso; segundo give duplica ítems; inventarios RCON. |
| `kit-give-console-bypass` | `give` de consola omite acceso, demora y zona segura | Receiver | Consola da `Starter`, `Archer` fuera de zona segura y `King`; inventarios (2 y 40 ítems); destino/kit faltantes. En 1.7.10 incluye mensajes de warmup de clase PvP. |
| `kit-console-commands` | Ejecución de consola frente a subcomandos solo-jugador | — | `kit` (ayuda admin de consola), `list/edit/create` solo jugador, kit conocido solo jugador, kit desconocido, `delay Starter 1h`, `remove` desconocido/`King`, `give` a jugador ausente. |
| `kit-kitmap-mode-off` | Kits KITMAP denegados con modo desactivado sin importar permisos | Player | Lista vacía; `Archer` denegado sin permiso, con permiso específico y con wildcard; wildcard solo lista `Starter` normal; `King` denegado. |
| `kit-kitmap-mode-on-outside` | Modo kitmap activo fuera de zona segura | Player; `KITMAP_MODE.ENABLED=true` | TP a `2000 4 2000`; lista los 7 kits KITMAP; `Archer` rechazado por no estar en safezone; inventario vacío. |
| `kit-kitmap-mode-on-inside` | Modo kitmap activo dentro de claim segura | Player; `KITMAP_MODE.ENABLED=true`; fixture de facción/claim | TP a `16 4 16` (mensajes de salida/entrada de Warzone/Spawn); lista KITMAP; `Archer` entregado; inventario de 40 ítems; `Archer` rojo en lista; warmup PvP en 1.7.10. |
| `kit-first-join-op` | Bypass implícito de op en primer ingreso y reconexión | Admin (op); `FIRST_JOIN_KIT_ENABLED=true` | Autoentrega de `Starter` 5 ticks tras join; inventario 2; uso manual vuelve a entregar por bypass implícito; lista; reconexión no autoentrega; uso posterior funciona; inventario persistido. |
| `kit-first-join-player` | Primer ingreso de no op falla por permiso | Player; `FIRST_JOIN_KIT_ENABLED=true` | Autoentrega intenta `Starter` y muestra mensaje de permiso; inventario vacío; uso manual denegado; grant de `list` y lista vacía. |
| `kit-first-join-disabled` | Primer ingreso desactivado no entrega `Starter` | Admin (op); `FIRST_JOIN_KIT_ENABLED=false` | Join sin autoentrega; inventario vacío; uso manual entrega `Starter` y llena inventario. |
| `kit-persistence-restart` | Kits creados se guardan al deshabilitar; remove guarda inmediato | Admin (op) | Crea `PersistKit`/`RemovedKit`, cambia demora de `Starter` a 7, remueve `RemovedKit` y `Rogue`; `kits.yml` en ejecución ya no tiene `Rogue` pero no tiene `PersistKit` y conserva `Starter=-1`; tras `stop` aparecen `PersistKit` y `Starter=7`; tras `restart` persiste; lista final. |
| `kit-persistence-userdata-restart` | Permisos se limpian al salir y kit de un solo uso persiste tras reinicio | Player | Grant `list`+`Starter`, uso e inventario 2; quit, `stop` y `restart`; rejoin sin permisos (lista denegada); regrant `list`+`Starter`; `Starter` rojo; segundo uso da mensaje de un solo uso. |
| `kit-tab-complete` | Tab completion de subcomandos filtrado por permisos | Admin (op), Player | Admin: `/kit ` (6 subcomandos), `cr`, `l`, `St` (vacío por no completar nombres); grant de `list` a Player; Player: `/kit ` (`list`) y `/kit c` (vacío). |
| `kit-admin-permissions-non-op` | No op carece de permisos de administración | Player | `create`, `delay`, `remove`, `edit` y `give` devuelven permiso denegado; grant de `list` y lista vacía. |

## Suite `profiles`

La suite `verification/scenarios/profiles/scenarios.js` contiene 6 escenarios centrados en userdata/perfiles, ejecutados con el mismo motor, fixture aislado, configuración por defecto (`COMMANDS_COOLDOWN=0`, `KITS.FIRST_JOIN_KIT_ENABLED=false`) y contrato diferencial que Kits:

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `profile-new-player-defaults` | Defaults de jugador nuevo y persistencia en JSON | Player: join, `/balance`, quit, snapshot `profile` tras quit, reconexión, stop/restart, snapshot tras restart y `/spawncredits check`; verifica contadores a 0, `balance=200`, `lives=0`, `spawnCredits=0`, `reclaimUsed=false`, `settings="11111111"`, listas vacías y `kitDelays={}`. |
| `profile-settings-toggles` | Respuestas exactas y bits de settings | Player: `togglecobble` denegado sin `lazarus.cobble`, grant, los 8 toggles a OFF (`togglecobble`, `togglechat`, `togglefoundore`, `togglelightning`, `togglemsg`, `togglesounds`, `toggledeathmessages`, `togglescoreboard`), snapshot `settings="00000000"`, quit/stop/restart y los 8 toggles a ON tras reconectar. |
| `profile-ignore-target` | Lista `ignoring` y recarga tras reinicio | Player, Target: uso, auto-ignore, objetivo inexistente, enable/disable/enable de `Target`, snapshot con UUID de `Target`, stop/restart y disable tras rejoin. |
| `profile-read-commands` | Lecturas de perfil online/offline/desconocido | Admin, Player: `/balance` propio, `/balance Player` online y offline, `/balance Ghost`, permisos de `lastkills`/`lastdeaths`, historiales vacíos, objetivo offline en `lastkills`, `/spawncredits check` y `/lives check`. |
| `profile-kit-delays-persistence` | `kitDelays` persistentes y purga de caducados al salir | Admin, Player: crea `DelayKit` (3600 s) y `ExpireKit` (1 s), usa `Starter`/`DelayKit`/`ExpireKit`, espera explícita de 1500 ms, quit; snapshot sin `ExpireKit` y con `DelayKit=future`, `Starter=permanent`; stop/restart/rejoin y mensajes de cooldown/one-time. |
| `profile-hardreset-userdata-quirk` | `/hardreset userdata` por consola y rareza de borrado JSON | Admin, Player: Admin op recibe mensaje de solo consola, Player no op permiso denegado, RCON `hardreset userdata`; snapshots de ambos archivos tras el reset (siguen en disco), tras stop (archivo offline conserva datos; archivo del online se sobrescribe con defaults) y tras restart; toggles posteriores confirman la recarga. |

Notas de la suite `profiles`:

- **Estado `profile`**: los escenarios usan `state` con `kind: "profile"` sobre `plugins/Lazarus/userdata/<offline-uuid>.json` (UUID offline calculado por `lib/fixture.js` con MD5 de `OfflinePlayer:<nombre>`). El resumen excluye `lastLocation` y timestamps; `kitDelays` solo compara claves y categorías `permanent`/`future`/`expired`, no el epoch ms exacto. No se añadió ningún normalizador nuevo a `lib/normalize.js`; el mensaje de cooldown de kit sigue usando el normalizador `<duration>` existente.
- **Espera de expiración**: `profile-kit-delays-persistence` usa el paso explícito `wait` de 1500 ms para superar la demora de 1 s del kit `ExpireKit` antes del quit; es la única espera fija añadida y queda registrada en la traza (`action: "wait"`).
- **GUIs excluidas**: `/settings` y `/stats` abren inventarios que el jugador simulado (`minecraft-protocol`) no inspecciona; se excluyen de la suite y se cubren mediante comandos toggle y comandos de lectura de perfil.
- **Dorados generados**: `verification/scenarios/profiles/golden/` contiene 6 trazas por servidor (12 en total), generadas en la VPS con el JAR legado el 2026-12-24 (Paper 1.8.8 83,4 s; Spigot 1.7.10 88,2 s). La comparación de control del legado contra esos dorados dio 12/12 PASS en 198,3 s; la comparación posterior del JAR de Redbird dio 12/12 PASS en 173,2 s (Paper 84,6 s; Spigot 88,5 s). No se ejecutó `--write-golden` con el JAR refactorizado.

```bash
node verification/scenarios/runner.js --suite profiles --list
node verification/scenarios/runner.js --suite profiles \
  --plugin-jar /home/andresq/IdeaProjects/Redbird/target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

La opción `--write-golden` debe usarse solo con el JAR legado cuando se agreguen escenarios nuevos; en comparación normal se omite.

## Suite `economy`

La suite `verification/scenarios/economy/scenarios.js` contiene 9 escenarios centrados en los comandos y la persistencia de la economía legacy (`/balance`, `/pay` y `/economy`), ejecutados con el mismo motor, fixture aislado, configuración por defecto (`MAX_BALANCE=1000000`, `DEFAULT_BALANCE.PLAYER=200`, `KITS.FIRST_JOIN_KIT_ENABLED=false` y `COMMANDS_COOLDOWN=0` forzado por el fixture) y contrato diferencial que las suites Kits y Profiles. El runner descubre la suite automáticamente por la presencia de `verification/scenarios/economy/scenarios.js` y lee sus dorados por defecto en `verification/scenarios/economy/golden/<servidor>/<escenario>.json`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `economy-balance-read` | Lecturas de `/balance`, alias y consola | Admin (op), Player, Target: saldo propio inicial 200 con `/balance`, `/bal` y `/money`; `/balance <jugador>` online, offline tras quit, con argumento extra y objetivo nunca jugado; RCON `balance` sin args, con objetivo online y con objetivo offline. |
| `economy-pay-basic` | Uso, objetivos y notificaciones de `/pay` | Payer, Receiver, OfflineTarget: intento por RCON de consola; uso sin args y con args faltantes; objetivo nunca jugado; pago exitoso a jugador online y a jugador offline tras quit; argumento extra; saldos y notificaciones al emisor y al objetivo online. |
| `economy-pay-values` | Validaciones y `all` en `/pay` | Payer, Receiver: pago `0`, negativo, texto inválido, decimal, entero desbordado, fondos insuficientes; pago `all` que deja al emisor en 0 y suma al receptor; `all` con saldo 0; pago de 1 con saldo 0; saldos finales. |
| `economy-pay-self` | Auto-pago e identidad de `Bukkit.getOfflinePlayer` | Player: `/pay Player 10` con el nombre exacto y variantes de mayúsculas (`player`, `PLAYER`); saldo y snapshot de perfil tras quit. |
| `economy-pay-limit` | Límite `MAX_BALANCE` en `/pay` | Admin (op), Payer, Target: `/economy set Target 999950`; pago de 100 rechazado sin cambiar saldos; pago de 50 lleva al límite exacto 1000000; pago de 1 al límite falla y conserva saldos. |
| `economy-pay-persistence` | Persistencia de pagos online/offline entre reinicios | Payer, Receiver, OfflineTarget: pago online y pago a objetivo offline; snapshots `profile` tras quit, antes de stop, tras stop y tras restart; el archivo del objetivo offline conserva el saldo anterior hasta `disable()`; reconexión de los tres jugadores y `/balance`. |
| `economy-admin-access-usage` | Permiso, alias, consola y errores de `/economy` | Admin (op), Player: denegación a no op por `/economy`, `/eco` y `/econ`; grant de `lazarus.economy`; uso sin args y con args insuficientes; número inválido, decimal y objetivo inexistente; acción desconocida; RCON de consola con `economy`, `eco` y `econ` y verificación de saldo; notificaciones al objetivo online. |
| `economy-admin-online-target` | Operaciones administrativas sobre objetivo online | Admin (op), Player: `give`, `add`, `remove` y `set`; valores negativos con `Math.abs`; clamp a `MAX_BALANCE` en `give`/`add`/`set`; clamp a 0 en `remove`; rareza de `Integer.MIN_VALUE`; mensajes de staff y notificaciones al objetivo online; snapshots `profile` tras quit, stop y restart; reconexión y `/balance`. |
| `economy-admin-offline-target` | Operaciones administrativas sobre objetivo offline | Admin (op), OfflineTarget: `give`, `add`, `remove` y `set` con negativos sobre objetivo offline sin notificación al objetivo; `/balance` lee el saldo en caché; el archivo en disco conserva el saldo previo antes de stop; snapshots tras stop y restart; reconexión y `/balance`. |

Notas de la suite `economy`:

- **Consola por RCON y comandos asíncronos**: los comandos de economía marcan `setExecuteAsync(true)`. Además, el emisor de RCON en Bukkit 1.7/1.8 es `RemoteConsoleCommandSender`, que no implementa `ConsoleCommandSender`. En el legado esto hace que la salida de consola de `/balance` y `/economy` se emita después de la respuesta RCON (y que `/balance` sin argumentos o `/pay` desde RCON fallen en la tarea async al castear a `Player`). La suite incluye esos pasos para fijar el comportamiento observable real del legado; las trazas doradas de la VPS deben revisarse para confirmar la salida exacta. No se añadió ningún normalizador nuevo.
- **`DISABLED_LAZARUS_COMMANDS` no cubierto**: `verification/scenarios/lib/yaml.js` (`overrideScalar`) solo reemplaza escalares YAML y no listas, por lo que no se añadió un escenario que desactive comandos de economía mediante configuración.
- **Persistencia offline**: las modificaciones a un objetivo offline quedan en la caché de `Userdata` y no se escriben hasta `UserdataManager.disable()` en el `stop`; los snapshots antes y después de stop fijan esa rareza. Los snapshots `profile` excluyen timestamps y `lastLocation`, y comparan el saldo exacto.
- **Auto-pago**: el escenario `economy-pay-self` no asume el resultado de la comparación `player == target`; fija en la traza el comportamiento real del legado para el nombre exacto y para variantes de mayúsculas.
- **Dorados generados y verificados**: `verification/scenarios/economy/golden/` contiene 9 trazas por servidor (18 en total), generadas en la VPS con el JAR legado el 2026-12-24 (Paper 106,6 s; Spigot 111,3 s; total 217,9 s). La comparación de control del legado dio 18/18 PASS (243,8 s) y la comparación del JAR de Redbird del corte de Economy dio 18/18 PASS (Paper 131,5 s; Spigot 137,6 s; total 269,0 s). Los tiempos incluyen reintentos acotados por la carrera RCON. La salida exacta de RCON y los casteos asíncronos quedaron fijados por las trazas del legado; no se añadió ningún normalizador nuevo.

```bash
node verification/scenarios/runner.js --suite economy --list

node verification/scenarios/runner.js --suite economy \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --write-golden --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite economy \
  --plugin-jar /ruta/al/lazarus-refactorizado.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

Al igual que en el resto de suites, `--write-golden` debe usarse solo con el JAR legado; en comparación normal se omite.

## Suite `signshops`

La suite `verification/scenarios/signshops/scenarios.js` contiene 11 escenarios centrados en la tienda de carteles legacy (`SignShopManager`) y su integración con la economía, ejecutados con el mismo motor, fixture aislado y contrato diferencial que las suites Kits, Profiles y Economy. El runner descubre la suite automáticamente y lee sus dorados por defecto en `verification/scenarios/signshops/golden/<servidor>/<escenario>.json`. Los dorados están generados con el JAR legado en la VPS (22/22 GOLDEN; Paper 135,7 s, Spigot 113,9 s). Control del legado: 22/22 PASS (249,5 s). Redbird: 22/22 PASS (Paper 110,8 s, Spigot 113,3 s, total 224,1 s).

Configuración y fixture comunes:

- Overrides por defecto: `KITS.FIRST_JOIN_KIT_ENABLED=false` y `WARZONE_RADIUS.OVERWORLD=8` (el fixture fuerza además `COMMANDS_COOLDOWN=0`). La reducción de `WARZONE_RADIUS.OVERWORLD` deja las coordenadas fijas `(10,4,10)` y `(12,4,10)` en wilderness para que `BlockBreakEvent` de `rbh break` no sea cancelado por la protección de facciones al invalidar la caché; el resto de la suite no asume claims ni teleports.
- Coordenadas fijas en el mundo flat de la plantilla: `SIGN_A=(10,4,10)` y `SIGN_B=(12,4,10)`, ambas en el chunk inicial cargado y a `y=4`. Los comandos con jugador (`sign`, `interact`, `break`) usan el mundo del jugador; `signlines` usa el mundo llamado `world` o, si no existe, el primer mundo cargado. Los jugadores no se mueven.
- Configuración de carteles: `BUY_SIGN.LINES` y `SELL_SIGN.LINES` traducen `&a[Buy]`/`&c[Sell]` a `§a[Buy]`/`§c[Sell]`. La creación reconoce `[buy]`/`[sell]` sin distinguir mayúsculas y reescribe las cuatro líneas con la plantilla; la interacción exige que la línea 0 del cartel sea exactamente la línea 0 traducida de la config. Cuando se edita un cartel ya cacheado sin permiso de creación, las líneas nuevas deben llevar ya el código de color de la config.
- Los mensajes de la tienda de carteles enviados con `player.sendSignChange` no son paquetes de chat y el bot no los captura; los escenarios verifican estado observable: saldo con `/balance`, inventario con `rbh inventory`, líneas del cartel con `rbh signlines` y, en `signshop-buy-success`, el saldo persistido en el snapshot `profile` tras desconectar. Los mensajes de error de creación (`INVALID_MATERIAL`, `INVALID_AMOUNT`, `INVALID_PRICE`) sí se envían con `player.sendMessage` y quedan capturados como chat.
- La actualización asíncrona de líneas programada por `onPlayerInteract` (40 ticks) no se espera con pasos `wait`: el estado consultado es síncrono y el bot ignora los paquetes de actualización de cartel.

### Comandos nuevos del arnés `rbh`

El arnés `RedbirdHarness` (API Spigot 1.8.8, compatible en ejecución con 1.7.10) añade estos comandos. Todas las respuestas van al `CommandSender` (consola RCON) y no se envían al chat de los jugadores; los listeners reales del plugin sí pueden enviar mensajes al jugador como parte del comportamiento probado.

| Comando | Comportamiento y respuesta |
|---|---|
| `rbh give <player> <material> [amount] [data]` | Añade `amount` (por defecto 1) ítems del material indicado (nombre Bukkit o id numérico vía `Material.matchMaterial`, con fallback a `Material.valueOf`) con durabilidad `data` (por defecto 0). Rechaza material desconocido, `amount <= 0` o `data` inválido. Respuesta correcta: `gave <player> <MATERIAL> amount=<n> data=<d> leftover=<restantes>`. |
| `rbh sign <player> <x> <y> <z> <line0>\|<line1>\|<line2>\|<line3>` | Coloca `Material.SIGN_POST` si el bloque no lo es ya, construye `SignChangeEvent(block, player, lines)`, lo dispara con `callEvent`, escribe las líneas resultantes en el estado `Sign` y llama a `update()`. Las líneas se separan por `\|` con `split(-1)`, por lo que las líneas vacías se conservan (por ejemplo `[buy]\|Diamond\|\|100`); los códigos `&` se traducen a `§` antes del evento. Respuesta: `sign <x> <y> <z> cancelled=<bool> lines=<l0>\|<l1>\|<l2>\|<l3>`. Un error de cantidad de líneas responde `Invalid lines: expected 4 pipe-separated lines`. |
| `rbh interact <player> <x> <y> <z> [left] [sneak]` | Construye y dispara `PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK, player.getItemInHand(), block, BlockFace.UP)`; los modos opcionales se pueden pasar en cualquier orden: `left` usa `Action.LEFT_CLICK_BLOCK` y `sneak` fija `player.setSneaking(true)` antes de construir y disparar el evento y restaura el estado previo de `isSneaking()` en un bloque `finally`. Sin opciones mantiene exactamente el comportamiento anterior. Respuesta sin cambios: `interact <player> <x> <y> <z> block=<tipo> cancelled=<bool> useInteractedBlock=<resultado>`. |
| `rbh break <player> <x> <y> <z>` | Construye y dispara `BlockBreakEvent(block, player)`; si no queda cancelado fija el bloque a `Material.AIR`. Respuesta: `break <player> <x> <y> <z> block=<tipo original> cancelled=<bool> after=<tipo final>`. |
| `rbh signlines <x> <y> <z>` | Devuelve las líneas almacenadas en el estado `Sign` del bloque: `signlines <x> <y> <z> type=<tipo> lines=<l0>\|<l1>\|<l2>\|<l3>` (si no es un cartel, `lines=` vacío). |

### Matriz de escenarios (11)

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `signshop-create-buy-permission` | Creación de cartel de compra con y sin permiso, líneas vacías, normalización de precio y material | Player: `rbh sign` sin permiso deja `[buy]\|Diamond\|\|100` intacto; grant de `lazarus.economy.sign.create`; `[buy]\|Diamond\|x16\|$-100` se formatea a `§a[Buy]\|Diamond\|16\|$100`; `[BUY]\|DiamondChestplate\|2\|$300` usa el id `311:0` por longitud del nombre; `signlines` confirma ambas líneas. |
| `signshop-create-invalid` | Mensajes de material/cantidad/precio inválidos, líneas intactas y sin caché residual | Creator con permiso: intentos con `NotAMaterial`, `abc` en cantidad y `abc` en precio; captura de los tres mensajes de chat, verificación de líneas sin cambios tras cada intento y creación válida posterior en la misma ubicación. |
| `signshop-create-sell` | Creación y formateo de cartel de venta | Creator con permiso: `[SeLl]\|264\|x3\|$150` se normaliza a líneas `§c[Sell]\|Diamond\|3\|$150` y se verifica con `signlines`. |
| `signshop-buy-success` | Compra correcta con saldo y hueco libre | Admin (op), Buyer: `/economy set Buyer 500`, `rbh clear`, cartel `OrangeWool` 4 por 80; `rbh interact` descuenta a 420, añade `WOOL data=1 amount=4` en slot 0, líneas intactas y snapshot `profile` tras quit con saldo 420. |
| `signshop-buy-no-space` | Compra sin hueco libre | Admin (op), Buyer: 36 llamadas `rbh give Buyer STONE 64` llenan los 36 slots; interacción deja saldo 500, inventario de 36 stacks sin cambios y líneas intactas. |
| `signshop-buy-cannot-afford` | Compra con saldo insuficiente | Admin (op), Buyer: `/economy set Buyer 50` frente a cartel de precio 100; interacción deja saldo 50, inventario vacío y líneas intactas. |
| `signshop-sell-success` | Venta con pila exacta | Admin (op), Seller: cartel `OrangeWool` 4 por 100; `rbh give Seller WOOL 4 1`; interacción suma 100 al saldo (200→300), elimina los ítems y conserva líneas. |
| `signshop-sell-partial-fractional` | Venta parcial, truncamiento entero y no llevar ítems | Admin (op), Seller: cartel `Diamond` 3 por 100; vender 2 paga 66 (truncado) y vender 1 paga 33; interacción posterior sin ítems no cambia saldo (299) ni inventario. |
| `signshop-sell-supply-and-data` | Venta limitada por `Math.min` y datos distintos | Admin (op), Seller: cartel `Diamond` 3 por 100 con 5 diamantes vende 3 y deja 2 (saldo 300); cartel `OrangeWool` 4 por 100 con `WOOL data=0` (data distinto de 1) paga 0 y no quita ítems. |
| `signshop-cache-quirk` | Caché por ubicación tras editar líneas y rebote hasta romper | Admin (op), Creator (permiso), Buyer: creación BUY 16/100, compra, limpieza, edición sin permiso con `&c[Sell]\|Diamond\|1\|$999` (el arnés traduce `&c` a `§c`), nueva interacción compra con la caché antigua (saldo 300, 16 diamantes); `rbh break` borra caché, recreación SELL 1/$999, venta de 1 diamante lleva el saldo a 1299. |
| `signshop-crowbar` | Rama especial `Crowbar` de compra y venta | Admin (op), Buyer: cartel `[buy]|Crowbar|1|50` entrega el ítem personalizado (`GOLD_HOE data=0 amount=1 name=§3§lCrowbar` en `rbh inventory`, saldo 150); cartel `[sell]|Crowbar|1|30` lo vende y deja saldo 180 e inventario vacío. |

Notas de la suite `signshops`:

- **Caché y `rbh sign` sin permiso**: la edición de líneas del quirk se hace con `Buyer` (sin `lazarus.economy.sign.create`) para que `onSignChange` retorne antes de reescribir desde la caché; el arnés traduce `&` a `§` para que la línea 0 quede exactamente como `Config.SELL_SIGN_LINES.get(0)` sin depender del charset de entrada de RCON. En la recreación se usa `Creator` con permiso para que la creación formatee y cree la nueva entrada de caché.
- **Exclusiones**: no se prueban persistencia en disco de la caché (es solo memoria), actualizaciones visuales asíncronas de líneas ni paquetes de cartel; tampoco se cubre la edición de carteles por comandos de otros plugins. El caso `Crowbar` se incluye porque la creación/compra/venta es determinista y el resumen de `rbh inventory` conserva nombre y material.
- **Resultados VPS y formato confirmado**: 22 dorados del legado generados sin diferencias entre servidores (Paper 135,7 s; Spigot 113,9 s). Control del legado: 22/22 PASS (249,5 s). Redbird: 22/22 PASS (Paper 110,8 s; Spigot 113,3 s; total 224,1 s). Regresiones posteriores: Economy 18/18, Profiles 12/12 y Kits 56/56; una pasada de SignShops sufrió un fallo de arranque RCON de Paper 1.8.8 y el escenario aislado pasó; se amplió el reintento de arranque a seis intentos.
- **Estado de dorados**: generados y verificados en la VPS con el JAR legado. El JAR del arnés (`verification/harness-plugin/target/RedbirdHarness.jar`) se recompila en la VPS antes de ejecutar la suite. Comandos:

```bash
mvn -f verification/harness-plugin/pom.xml package

node verification/scenarios/runner.js --suite signshops --list

node verification/scenarios/runner.js --suite signshops \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --write-golden --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite signshops \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

`--write-golden` debe usarse solo con el JAR legado; la comparación normal omite esa opción y exige que existan los 22 dorados (11 por servidor) en `verification/scenarios/signshops/golden/`.

## Suite `schedule`

La suite `verification/scenarios/schedule/scenarios.js` contiene 10 escenarios centrados en los comandos y la persistencia legacy del calendario (`ScheduleManager`, `schedule.json`), ejecutados con el mismo motor, fixture aislado, configuración por defecto (`KITS.FIRST_JOIN_KIT_ENABLED=false` y `COMMANDS_COOLDOWN=0` forzado por el fixture) y contrato diferencial que las suites Kits, Profiles, Economy y SignShops. El runner descubre la suite automáticamente y lee sus dorados por defecto en `verification/scenarios/schedule/golden/<servidor>/<escenario>.json` (20 dorados generados con el JAR legado; Paper 150,4 s, Spigot 105,6 s). Control del legado: 20/20 PASS (232,6 s). Redbird: 20/20 PASS (Paper 100,4 s, Spigot 105,9 s, total 206,2 s).

Alcance cubierto: ayuda y uso de `/schedule` para op, jugador sin permisos, jugador con `lazarus.schedule.admin` y consola RCON; validaciones y formatos de `create`; días ingleses, `daily` y `all`; horas `HH` y `HH:mm`; aliases `new` y `remove`; `list` y `next` vacíos y poblados con formatos de admin/jugador y respuestas asíncronas; `delete` válido, inválido, inexistente y renumeración de IDs; `clear` vacío y poblado con broadcast a `lazarus.staff`; concesión individual de permisos y reset al reconectar; persistencia de altas no guardadas hasta `stop`, borrado/limpieza con guardado inmediato y recarga tras `restart`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `schedule-usage-permissions` | Ayuda/uso y denegaciones de subcomandos | Admin (op), Player: `/schedule` de admin y de jugador; `list`/`next` vacíos; `create`/`new`/`delete`/`remove`/`clear` denegados por permiso; subcomando desconocido; grant de `lazarus.schedule.admin` cambia la ayuda de `/schedule` a la de admin sin habilitar `create`. |
| `schedule-create-validation` | Validaciones de `create`, rareza de colon extra e IDs tras rechazos | Admin (op): argumentos faltantes, evento desconocido, día inválido, horas `24:00`/`24`/`-1`, minutos `60`, textos inválidos, `:30`, `12:30:45` aceptado conservando `timeString` y parseando `12:30`, hora sola `09` como `09:00`; lista final con IDs 1 y 2. |
| `schedule-create-valid-days-times` | Eventos especiales, mayúsculas, días y formatos de hora | Admin (op), Player: `Conquest`, `DTC`, `EnderDragon` y variantes de mayúsculas/minúsculas conservando el nombre crudo; días mezclados; `7`→`7:00`, `08:05`, `7:5`; argumento extra ignorado; `list` en formato admin y jugador. |
| `schedule-create-daily-all` | Expansión `daily`/`all` y orden estable por día | Admin (op): `Conquest daily 6` genera 7 mensajes de éxito con IDs 1..7 y lista por día; `clear`; `DTC ALL 18` reinicia IDs 1..7 y lista por día. |
| `schedule-list-next-format` | `list` y `next` poblados, formatos y consola | Admin (op), Player: único evento `Conquest Sunday 20:00`; `list` admin con ID y jugador sin ID; `next` admin/jugador y `/schedule` sin args de jugador con duración normalizada; RCON `schedule` (ayuda admin síncrona), `schedule list` y `schedule next` asíncronos. |
| `schedule-delete-renumber` | Borrado, errores, aliases y renumeración | Admin (op): eventos en días distintos con IDs no alineados al orden de días; `/schedule delete` sin args, no numérico, `99`, `0`, `-1`; borrado de ID 1 con argumento extra renombra 2→1 y 3→2; alias `remove`; lista tras cada paso; recreación con ID 1 tras quedar vacío. |
| `schedule-clear-behavior` | `clear` vacío/poblado, permiso y broadcast staff | Admin (op), Staff (grant `lazarus.staff`), Player: `clear` vacío; denegación a Staff sin `lazarus.schedule.clear`; altas en memoria; snapshot de archivo aún vacío; `clear` poblado con broadcast solo a Admin y Staff (no a Player); archivo guardado como `[]`; lista vacía. |
| `schedule-permission-grants` | Permisos individuales, formato admin, reset al reconectar | Player: `list`/`next` sin permiso; grants sucesivos de `create`, `delete`, `clear`, `staff` y `admin`; aliases `new`/`remove`; formato admin de `list`; `next` poblado; `clear` con broadcast propio; reconexión limpia attachments y vuelve a denegar `create` y a mostrar `next` vacío en `/schedule`. |
| `schedule-persistence-restart` | Persistencia y rarezas de guardado | Admin (op): archivo inicial vacío; altas en memoria no guardadas; `list`; `delete` guarda de inmediato; alta posterior sin guardar; `stop` guarda todo; `restart` recarga y conserva `list`; borrado guarda; `next` con un solo evento; `clear` guarda `[]`; segundo `stop`/`restart` y `list` vacío. |
| `schedule-console-commands` | Comandos de consola por RCON y broadcast de `clear` | Staff (grant `lazarus.staff`): RCON `schedule`, subcomando desconocido, `create` inválido/válido, `list`/`next` asíncronos, `delete` válido/inexistente/no numérico, alias `remove`/`new`, `clear` poblado con broadcast a Staff y `clear` vacío. |

Notas de la suite `schedule`:

- **Normalizadores nuevos**: se añadieron dos normalizadores explícitos en `verification/scenarios/lib/normalize.js`, aplicados a `formatted` y `plain`:
  - `SCHEDULE_CURRENT_TIME`: `^(.*Current time is: )(.+)$` -> `$1<current-time>`. Normaliza solo el valor formateado de `LocalDateTime.now(Config.TIMEZONE.toZoneId()).format(EEEE, dd.MM HH:mm:ss)` en la línea `SCHEDULE_LIST_CURRENT_TIME` de `list`. Conserva prefijo, color y texto `Current time is: `; el día, la fecha y la hora actuales no se comparan. Las etiquetas de día de las secciones de `list` sí se comparan literalmente.
  - `SCHEDULE_NEXT_DURATION`: `^(.*starts in: (?:\u00a7[0-9a-fk-or])*)(.+)$` -> `$1<duration>`. Normaliza solo el token `<time>` de `UPCOMING_EVENTS_FORMAT` en `next` y en `/schedule` sin args de no admin, calculado con `StringUtils.formatMillis(current.until(schedule.getTime(), ChronoUnit.MILLIS))`. Conserva ID posicional, nombre del evento, prefijo, textos y códigos de color; la duración restante exacta no se compara y queda cubierta por las pruebas unitarias del módulo nuevo. No se normalizan nombres, colores, orden de líneas, formatos de admin/jugador, mensajes de error ni respuestas RCON.
- **Determinismo frente a la fecha real**: `createSchedule` calcula fechas de la semana actual y `cacheNextEventSchedule`/`calculateScheduleOffsets` avanzan +7 días las fechas pasadas y reordenan la lista, por lo que el orden cronológico de dos eventos del mismo día puede cambiar según el día/hora de ejecución. Los escenarios usan como máximo un evento por día de la semana en cada `list`, `next` y snapshot (o un solo evento antes de `next`), y separan `daily`/`all` con `clear` para no mezclar dos eventos del mismo día. Los snapshots de estado ordenan las entradas por `id` para no depender del orden serializado tras `calculateScheduleOffsets`.
- **Estado `schedule`**: los escenarios usan `state` con `kind: "schedule"` sobre `plugins/Lazarus/games/schedule.json`. El resumen devuelve `{exists, empty, schedules}` donde `empty` distingue el archivo recién creado de 0 bytes (`true`, tras arrancar o crear sin guardar) de un archivo guardado con `[]` (`false`, tras `clear`/`disable`), y `schedules` es un array ordenado por `id` con `{id, name, timeString, hasTime}`. Omite el valor exacto de `time` (`LocalDateTime` serializado por reflexión con campos de fecha variables) y solo comprueba su presencia con `hasTime`.
- **Exclusiones**: no se prueba el disparo real de tareas de `ScheduleTask` (requiere esperar el segundo 0, arranca managers de Conquest/DTC/EnderDragon o KOTH y puede borrar schedules de KOTH inexistentes), ni la creación/eliminación de un KOTH con limpieza de schedules homónimos (requiere selección, facción, loot y datos de juego), ni el valor exacto de `LocalDateTime` en `schedule.json`, ni la variación de `SCHEDULE.LIST_EVENT_AMOUNT`, ni tab completion de `/schedule`. La validación de eventos KOTH existentes no se cubre porque el fixture no crea KOTHs; sí se cubren los tres eventos especiales siempre reconocidos y el rechazo de un evento desconocido.
- **Resultados VPS y formato confirmado**: 20 dorados del legado generados sin diferencias entre servidores (Paper 150,4 s; Spigot 105,6 s). Control del legado: 20/20 PASS (232,6 s). Redbird: 20/20 PASS (Paper 100,4 s; Spigot 105,9 s; total 206,2 s). Los dos normalizadores y el estado `schedule` se validaron contra ambos servidores.
- **Estado de dorados**: generados y verificados en la VPS con el JAR legado (`verification/scenarios/schedule/golden/` contiene 10 trazas por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite schedule --list

node verification/scenarios/runner.js --suite schedule \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --write-golden --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite schedule \
  --plugin-jar /ruta/al/lazarus-refactorizado.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

Al igual que en el resto de suites, `--write-golden` debe usarse solo con el JAR legado; la comparación normal omite esa opción y exigirá los 20 dorados (10 por servidor) en `verification/scenarios/schedule/golden/`.

## Suite `loot`

La suite `verification/scenarios/loot/scenarios.js` contiene 8 escenarios centrados en los comandos y la persistencia legacy de recompensas (`LootManager`, `LootCommandExecutor` y `plugins/Lazarus/games/loot.json`), ejecutados con el mismo motor, fixture aislado, configuración por defecto (`KITS.FIRST_JOIN_KIT_ENABLED=false`, `LOOT.DEFAULT_REWARD_AMOUNT=1` y `COMMANDS_COOLDOWN=0` forzado por el fixture) y contrato diferencial que las suites Kits, Profiles, Economy, SignShops y Schedule. El runner descubre la suite automáticamente y leerá sus dorados por defecto en `verification/scenarios/loot/golden/<servidor>/<escenario>.json`.

Alcance cubierto: ayuda/uso de `/loot` para op, jugador sin `lazarus.loot.admin` y consola RCON; subcomando desconocido; denegaciones de permiso de `clear` (`lazarus.loot.clear`), `edit` (`lazarus.loot.edit`) y `setamount` (`lazarus.loot.setamount`), y grants individuales incluido `lazarus.loot.admin`; `list` por defecto en memoria con entradas ordenadas (`Conquest`, `DTC`, `EnderDragon`), `itemcount=1` del ítem `COOKIE` por defecto y `amount=-1` mostrado como `LOOT.DEFAULT_REWARD_AMOUNT`; respuesta asíncrona de `list` con esperas de silencio (`waitForQuiet`); validaciones de `clear` (sin args, loot desconocido, búsqueda sin distinguir mayúsculas, argumento extra, mensaje con nombre canónico y lista posterior con 0 ítems); `setamount` (sin args, falta de monto, loot desconocido, no numérico, decimal, negativo con `Math.abs`, `-1` que guarda `1` en lugar del centinela, cero, mayúsculas/minúsculas y argumento extra) con mensaje que conserva el argumento crudo; smoke de `view`/`edit` con validaciones, apertura de inventario sin inspección de GUI, permanencia online y desconexión limpia; y persistencia: cambios de `clear`/`setamount` solo en memoria hasta `stop`, guardado en `disable()`, recarga tras `restart`, defaults recreados en memoria si falta el archivo o si el JSON guardado está vacío.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `loot-usage-permissions` | Uso, subcomando desconocido, permisos y consola | Admin (op), Player: `/loot` muestra ayuda admin a Admin/op y ayuda jugador a Player; `/loot bogus`; denegaciones iniciales de `clear`, `edit` y `setamount` con y sin args; grants sucesivos de `clear`, `edit`, `setamount` y `admin` cambian el resultado de cada subcomando (uso o loot inexistente) sin habilitar los demás; RCON `loot`, `loot bogus`, `loot clear`, `loot clear UnknownLoot`, `loot edit`, `loot edit UnknownLoot`, `loot setamount`, `loot setamount Conquest`, `loot setamount UnknownLoot 5` y `loot list` asíncrono. |
| `loot-list-default-async` | Lista por defecto, orden, ítem y monto, archivo inicial | Admin (op), Player: snapshot inicial `loot` de `games/loot.json` como archivo de 0 bytes (`exists=true`, `empty=true`, `entries=[]`); `/loot list` para Admin y Player con respuestas asíncronas capturadas con `quietMs=500` (cabecera, título, `Conquest`/`DTC`/`EnderDragon` con `1 items` y `Reward amount: 1`, pie); RCON `loot list` asíncrono; snapshot posterior confirma que listar no guarda. |
| `loot-clear-cases` | Validaciones, mayúsculas y efecto de `clear` | Admin (op): `/loot clear` sin args (uso); loot desconocido; `/loot clear conquest` mensaje con nombre canónico `Conquest`; lista con `Conquest` en `0 items` y el resto en `1`; `/loot clear dtc ignored` (mayúsculas/minúsculas y extra); `/loot clear CONQUEST` repetido sobre inventario ya vacío; lista final; snapshot de archivo aún vacío en ejecución. |
| `loot-clear-persistence-restart` | Persistencia de `clear` hasta `stop` y defaults tras `restart` | Admin (op): snapshot inicial 0 bytes; `clear conquest`; snapshot en ejecución sigue vacío; lista muestra `Conquest` con 0 ítems; `stop` guarda JSON con las 3 entradas ordenadas y `amount=-1`; `restart` y snapshot con entradas cargadas; rejoin y lista confirma `Conquest` 0 ítems y `DTC`/`EnderDragon` todavía presentes (enlace `LootTypeAdapter` sin KOTHs en el fixture). |
| `loot-setamount-cases` | Validaciones, `Math.abs`, eco crudo y visualización | Admin (op); override `LOOT.DEFAULT_REWARD_AMOUNT=9`: lista inicial muestra 9 para el centinela `-1`; `setamount` sin args, solo loot, loot desconocido, `abc`, `1.5`; `-5` responde `-5` pero lista muestra `5`; `-1` responde `-1` y guarda `1` (lista muestra `1`, no 9); `DTC 0`; `enderdragon 7 ignored` responde con nombre canónico `EnderDragon` y guarda `7`; lista final `Conquest=1`, `DTC=0`, `EnderDragon=7`; snapshot de archivo aún vacío. |
| `loot-setamount-persistence-restart` | Persistencia de `setamount` hasta `stop` y `restart` | Admin (op): snapshot inicial 0 bytes; `Conquest -5` y `DTC 0`; snapshot en ejecución vacío; lista previa a `stop` (`Conquest=5`, `DTC=0`, `EnderDragon=1`); `stop` y snapshot con `amount` `5`, `0` y `-1`; `restart`, snapshot y lista tras rejoin con los mismos valores. |
| `loot-view-edit-smoke` | Smoke de `view`/`edit`, consola y ciclo de vida sin clics de GUI | Player (no op), Admin (op): `/loot view` sin args y loot desconocido; `/loot view conquest` abre inventario sin mensaje, `rbh online` confirma que Player sigue online y se desconecta limpiamente; RCON `loot view`/`loot edit` sin args, desconocido y válido; Admin `/loot edit` sin args, desconocido y `/loot edit conquest` abre GUI y marca edición en memoria; `rbh online` con Admin; snapshot de archivo vacío; `stop` con edición activa (disable guarda y limpia `editingLoot`) y snapshot de archivo guardado con las 3 entradas. |
| `loot-empty-json-defaults-restart` | Archivo `[]` guardado frente a archivo 0 bytes y creación de defaults | Admin (op); fixture `plugins/Lazarus/games/loot.json` con `[]\n`: snapshot inicial `exists=true`, `empty=false`, `entries=[]` (distinto del archivo de 0 bytes); `/loot list` muestra los 3 defaults creados en memoria; snapshot sigue en `[]`; `stop` guarda las 3 entradas; `restart` las recarga; rejoin y lista confirma los defaults. |

Notas de la suite `loot`:

- **Sin normalizadores nuevos**: los mensajes de `loot` no dependen de la hora ni de duraciones variables; `LOOT_SET_AMOUNT_CHANGED` conserva el argumento crudo escrito por el jugador (por ejemplo `-5`) y `list` formatea valores fijos, por lo que no se añadió nada a `lib/normalize.js`. Las respuestas asíncronas de `loot list` se esperan con `quietMs` explícito (`500` ms) y `maxSettleMs` acotado (`2200` ms en chat, `1500` ms en RCON); no se usan pasos `wait` fijos.
- **Estado `loot`**: los escenarios usan `state` con `kind: "loot"` sobre `plugins/Lazarus/games/loot.json`. El resumen devuelve `{path, kind, exists, empty, entries}` donde `empty` distingue un archivo recién creado de 0 bytes (`true`, antes del primer `stop`) de un JSON guardado (`false`, por ejemplo `[]` o el array con entradas), y `entries` es un array ordenado por `name` con `{name, amount, itemsBase64Length}`. No se incluye ni compara la cadena Base64 de `items`; `itemsBase64Length` es solo una longitud determinista de esa cadena que permite observar el cambio entre el inventario por defecto y uno vaciado sin exponer su contenido. No se decodifica el inventario Bukkit ni se afirma un conteo de ítems desde el archivo; el conteo visible se verifica con `/loot list`.
- **Memoria frente a disco**: el archivo `games/loot.json` se crea de 0 bytes al arrancar y `loot.json` se escribe solo en `LootManager.disable()` (`stop`); `clear` y `setamount` mutan solo memoria mientras el servidor corre. Los escenarios fijan esa rareza con snapshots antes y después de `stop`/`restart` y con la lista en ejecución. Un archivo guardado con `[]` no equivale a un archivo de 0 bytes: con `[]` los defaults se recrean en memoria por `setupDefaultLoot()` y se persisten recién en el siguiente `stop`.
- **Exclusiones**: no se prueban clics ni cierre de GUI (`InventoryClickEvent`/`InventoryCloseEvent` no son accionables por el bot de `minecraft-protocol`, que no inspecciona inventarios abiertos); la edición/cierre y el mensaje `LOOT_EDIT_EDITED` deben cubrirse en pruebas unitarias del módulo refactorizado. Tampoco se prueba la entrega de recompensas mediante Koth, Conquest, DTC o EnderDragon (requiere eventos y estado de juego que el fixture no crea), ni `removeLoot` a través del borrado de una partida KOTH (no hay subcomando `/loot remove` que lo exponga). El enlace de `LootTypeAdapter.connectKoth` se ejercita solo hasta donde llega la carga normal con `KothManager` sin KOTHs cargados. No se cubren tab completion de `/loot`, variaciones de `LOOT.INVENTORY_SIZE`, `LOOT.RANDOMIZE_REWARDS` ni `LOOT.INVENTORY_NAME`.
- **Resultados VPS y formato confirmado**: los 16 dorados del legado se generaron sin diferencias entre servidores (Paper 123,3 s; Spigot 127,5 s). El control del legado dio 16/16 PASS (275,0 s) y Redbird 16/16 PASS (Paper 97,2 s; Spigot 103,0 s; total 200,2 s). Los mensajes con códigos `§`, la salida RCON vacía de `loot list`, las denegaciones de consola, la apertura silenciosa de `view`/`edit`, el archivo inicial de 0 bytes, el fixture `[]` y la longitud Base64 estable quedaron fijados por las trazas. En `loot-usage-permissions` y `loot-setamount-cases` se añadió `chatDelayMs: 350` para evitar el `disconnect.spam` de Spigot.
- **Estado de dorados**: 16 dorados generados con el JAR legado y versionados en `verification/scenarios/loot/golden/` (8 por servidor).

```bash
node verification/scenarios/runner.js --suite loot --list

node verification/scenarios/runner.js --suite loot \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --write-golden --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite loot \
  --plugin-jar /ruta/al/lazarus-refactorizado.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

Al igual que en el resto de suites, `--write-golden` debe usarse solo con el JAR legado; la comparación normal omite esa opción y exigirá los 16 dorados en `verification/scenarios/loot/golden/`.

## Suite `hologram`

La suite `verification/scenarios/hologram/scenarios.js` contiene 7 escenarios centrados en los comandos y el estado en memoria de hologramas (`HologramManager`, `Hologram`/`StaticHologram`/`LeaderboardHologram` y `plugins/Lazarus/holograms/holograms.json`), ejecutados con el mismo motor, fixture aislado, configuración por defecto (`KITS.FIRST_JOIN_KIT_ENABLED=false` y `COMMANDS_COOLDOWN=0` forzado por el fixture) y contrato diferencial que las suites anteriores. El runner descubre la suite automáticamente y lee sus dorados por defecto en `verification/scenarios/hologram/golden/<servidor>/<escenario>.json`.

Alcance cubierto: ayuda/uso de `/hologram`, alias `holo`, subcomando desconocido, permisos `lazarus.holograms`, reglas `playerOnly`, prefijos capturados/en vivo, validaciones de número entero, `Math.abs` frente a IDs crudos, alias de subcomandos y tab completion; creación de hologramas estáticos y de leaderboard con ubicación del ojo; edición completa de líneas (`addline`, `insertline`, `updateline`, `removeline`) incluyendo `EMPTY`, límites `0..size-1`, colores `&`, desplazamiento de ubicaciones y refresco asíncrono; `list` ordenado con formato y nombres de mundo; `teleporthere` y `teleport` verificados con `rbh where`; borrado con renumeración; layouts de leaderboard con cabeceras, pies, entradas reales y 10 líneas numeradas con relleno vacío; actualización por `LeaderboardUpdateEvent` a partir del caché real; y persistencia: `holograms.json` creado de 0 bytes, guardado solo en `stop()`, formato Gson exacto con `location`, `lines` o `leaderboardType`, carga de archivo de 0 bytes y `[]`, y bug legado de deserialización de archivo no vacío que deja la lista `null` y no guarda al siguiente `stop()`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `holo-usage-permissions` | Uso, permisos, consola, números, alias y tab completion | Admin (op), Player: `/hologram` y `/holo` para admin y jugador sin permiso; subcomando desconocido antes del permiso; denegaciones de `list`, `create`, `delete`; grant de `lazarus.holograms`; usos de todos los subcomandos con prefijo capturado o en vivo y rareza de `teleport` mostrando el uso de `teleporthere`; números inválidos y IDs inexistentes incluyendo alias `remove`, `tp` y `tphere`; `list` vacío y con argumento extra; tab completion con prefijo, mayúsculas y sin alias; comandos de consola RCON con reglas `playerOnly`, permiso y validaciones. |
| `holo-static-lines` | Edición de líneas, listado, teletransporte y borrado | Admin (op) en `10.5,70,10.5`: `create normal`; snapshots `rbh holo dump` tras cada cambio; `addline` con color y `EMPTY`; `insertline` válido y fuera de rango (`99`, `0`); `updateline` válido, fuera de rango y `EMPTY`; `removeline` válido y fuera de rango; `list`; `rbh tp` y `rbh where`; `teleporthere` mueve el holograma a la ubicación del ojo del jugador; `teleport` mueve al jugador a la ubicación del holograma; errores de ID inexistente en todas las operaciones; snapshot del archivo en ejecución (vacío) y tras `delete`/`stop` (`[]`). |
| `holo-leaderboard-cache` | Layouts de leaderboard desde caché y serialización | Admin (op); fixtures `leaderboards/players.json` (Alice 100, Bob 50) y `factions.json` (FactionOne 42): `create playerKills`, `playerDeaths` vacío, `FactionPoints` con mayúsculas, tipo inválido y `normal`; `rbh holo dump` verifica cabeceras, pies, líneas de entradas y 10 posiciones numeradas; `list`; snapshot de archivo mientras corre (vacío) y tras `stop` con los 4 hologramas, campos `lines` y `leaderboardType` y ubicaciones serializadas. |
| `holo-leaderboard-update` | Evento de actualización de leaderboard y rarezas de caché | Admin (op); fixture `players.json` con Alice 10: `create playerKills`; `rbh holo update` actualiza Alice y dispara el evento (línea actualizada in situ); añadir Bob a la caché sin evento no modifica el holograma (rareza de `updateCacheValue`); actualizar Alice reordena y escribe dos líneas; actualizar Bob reordena de nuevo. |
| `holo-restart-load-bug` | Bug legado de carga de JSON no vacío | Admin (op); fixture `players.json` con Alice: crea holograma normal con línea de color y un leaderboard; snapshot del archivo vacío en ejecución; `stop` guarda dos entradas (`lines` y `leaderboardType`); `restart` con archivo no vacío falla al deserializar la clase abstracta; tras esperar 20 ticks `rbh holo dump` devuelve `holo list=null`; el segundo `stop` no sobrescribe el archivo (sigue con las dos entradas). |
| `holo-empty-file-startup` | Arranque con archivo de 0 bytes | Admin (op); fixture `holograms.json` vacío: tras el enable diferido `rbh holo dump` muestra `holo count=0`; `create normal` crea ID 1; `stop` guarda una entrada estática. |
| `holo-empty-json-startup` | Arranque con `[]` y sobrescritura en `stop` | Admin (op); fixture `holograms.json` con `[]\n`: tras el enable diferido `rbh holo dump` muestra `holo count=0`; `create normal` crea ID 1; `list`; `stop` sobrescribe el archivo con la entrada creada. |

Notas de la suite `hologram`:

- **Arnés nuevo**: `HarnessPlugin` añade `rbh where <jugador>` (ubicación redondeada a 3 decimales) y `rbh holo dump` / `rbh holo update <tipo> <nombre> <valor>` por reflexión sobre `Lazarus`, el manager de hologramas, el modelo y `LeaderboardHandler`. `dump` imprime tipo, ID, ubicación, líneas y entradas con ubicación, omitiendo IDs de entidad aleatorios; `update` reutiliza la clave existente si encuentra el nombre y llama al método privado `updateCacheValue`, el mismo camino que usan los eventos de leaderboard. El JAR del arnés se recompila en la VPS antes de generar dorados.
- **Estado `hologram`**: los escenarios usan `state` con `kind: "hologram"` sobre `plugins/Lazarus/holograms/holograms.json`. El resumen devuelve `{path, kind, exists, empty, entries}` con `empty` verdadero para archivo de 0 bytes y `entries` con `{id, location, type, lines, leaderboardType}` en el orden del array; para estáticos `type` es `static` con `lines` y `leaderboardType` `null`; para leaderboards `type` es `leaderboard` con `lines` `null` y el nombre del enum. Se conserva la cadena de ubicación del `LocationTypeAdapter` legado.
- **Tiempos de enable**: `HologramManager` legado y `HologramModule` cargan 20 ticks después de `onEnable`; los escenarios incluyen un `wait` de 1500 ms antes de la primera operación y tras `restart`. `holo-usage-permissions` usa `chatDelayMs: 800` porque Spigot/Paper expulsó al bot por `disconnect.spam` con 350 ms en esa secuencia larga de comandos.
- **Exclusiones**: no se inspeccionan paquetes NMS ni el render visual del cliente; el bot no captura entidades de holograma. No se cubre el refresco visual de viewers en escenarios de servidor (sí en pruebas unitarias con el puerto `HologramPackets`), ni la edición de hologramas cargados en caliente (el legado no puede cargarlos), ni `/lazarus reload`, ni la interacción con otros managers que usen `LeaderboardUpdateEvent` fuera del caché de jugadores; los escenarios de leaderboard cubren `playerKills` y `factionPoints` y la actualización de `playerKills`.
- **Resultados VPS y formato confirmado**: 14 dorados del legado generados en la VPS (7 por servidor) sin diferencias entre Paper 1.8.8 y Spigot 1.7.10. La primera pasada falló solo en `holo-usage-permissions` por `disconnect.spam` con `chatDelayMs: 350`; al subirlo a 800 y regenerar ese escenario pasó en Paper 34,5 s y Spigot 35,7 s. Control del legado: 14/14 PASS (Paper 108,2 s; Spigot 114,5 s; total 222,6 s). Redbird: 14/14 PASS (Paper 111,7 s; Spigot 112,1 s; total 223,8 s).
- **Estado de dorados**: 14 dorados generados con el JAR legado y versionados en `verification/scenarios/hologram/golden/` (7 por servidor). Comandos:

```bash
mvn -f verification/harness-plugin/pom.xml package

node verification/scenarios/runner.js --suite hologram --list

node verification/scenarios/runner.js --suite hologram \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --write-golden --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite hologram \
  --plugin-jar /ruta/al/lazarus-refactorizado.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `staff`

La suite `verification/scenarios/staff/scenarios.js` contiene 5 escenarios centrados en `StaffModeManager`, `VanishManager` y sus comandos, ejecutados con el mismo motor, fixture aislado y contrato diferencial. Por defecto fija `VANISH.VANISH_ON_JOIN_ENABLED: false` (el recurso base lo trae en `true`) para aislar las pruebas de visibilidad; el escenario de arranque lo activa junto con `STAFF_MODE.STAFF_MODE_ON_JOIN_ENABLED`. El runner descubre la suite automáticamente y lee sus dorados por defecto en `verification/scenarios/staff/golden/<servidor>/<escenario>.json`.

Alcance cubierto: permisos y denegaciones de `staffmode`/`staff`/`mod`, `vanish`/`v`, `hidestaff`, `inventoryinspect`/`invinspect`/`invi`/`ii`, `randomteleport`/`randomtp`/`rtp` y `list`; reglas de consola y de jugador; concesión individual de permisos y broadcasts a `lazarus.staff`; toggle de staff mode con guardado/restauración de inventario, armadura y gamemode, ítems de `STAFF_MODE_ITEMS` según estado de vanish y omisión de materiales inválidos; interacción con ítems de staff (`VANISH_ON`/`VANISH_OFF`) con comando y reemplazo; restricciones de bloques/daño/interacción; vista previa de inventario con `rbh openinv`; visibilidad de jugadores vanidos con `rbh cansee`; `hidestaff`; `vanish build`; bloqueo de bloques, buckets/ítems y cofres silenciosos; filtrado de `/list`; y arranque automático con staff mode + vanish en el mismo join.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `staff-usage-permissions` | Comandos, aliases, permisos, consola, grants y vista previa | Admin (op), Player (no op), Plain (no op): denegaciones iniciales de los cinco comandos de staff y `/list`; `/list` de Admin; toggles de `staffmode`, `vanish` y `vanish build` con snapshots `rbh staffstate`, `rbh inventory`, `rbh cansee`; `hidestaff`; comandos de consola RCON con reglas `playerOnly`, args faltantes y target online; grants sucesivos a Player de `lazarus.vanish`, `lazarus.vanish.others`, `lazarus.staff`, `lazarus.staffmode`, `lazarus.staffmode.others`, `lazarus.invinspect` y `lazarus.randomteleport`; `/v` alias; ocultación de Player vanido a Admin; `/vanish Admin` y `/staffmode Admin` como Player; `rbh tp`, `rbh where` y `/rtp` con solo dos jugadores online; `/inventoryinspect Admin` y layout de `Inventory preview` con `rbh openinv`. |
| `staff-mode-lifecycle` | Inventario, ítems, restricciones, vanish por ítem y restauración | Admin (op), Target (no op con grants): `rbh give` de diamantes; `/staffmode` de Target; `rbh inventory` con ítems de staff; `rbh hold` del ítem `VANISH_ON` (slot 6); bloqueo de `rbh place`/`rbh break` en staff mode; `rbh interact` con el ítem Vanish que ejecuta `/vanish`, cambia el ítem a `VANISH_OFF` y activa vanish; segundo `rbh interact` desactiva vanish y restaura `VANISH_ON`; salida de staff mode con `rbh inventory` restaurado; `/inventoryinspect Target` de Admin y `rbh openinv` con placeholder, salud/hambre, calavera y botón de cierre. |
| `staff-vanish-visibility` | Vanish, visibilidad, hide staff, vanish a otros y `/list` | Admin (op), Staff (no op), Plain (no op): `/list` inicial; grants a Staff de `lazarus.vanish`, `lazarus.staff` y `lazarus.vanish.others`; `/vanish` de Staff con `rbh staffstate` y `rbh cansee` desde Plain/Admin; `/list` mientras hay vanish (excluye al vanido del conteo y del listado de staff); `hidestaff` de Admin oculta y muestra a Staff vanido; `/vanish Admin` de Staff con broadcasts a Staff y visibilidad desde Plain; apagado de vanish y `/list` final. |
| `staff-vanish-interactions` | Bloqueos, bypass de build, ítems, cofre silencioso y bloques clicables | Admin (op), Staff (no op con grant `lazarus.vanish`): `/vanish`; `rbh place`/`rbh break` denegados; `/vanish build` permite place/break; nuevo `place` deja bloque; tras apagar build, `break` vuelve a denegarse; `rbh give`/`rbh hold` de perla e interact denegado por `VANISH_INTERACT_DENY`; Admin coloca cofre y Staff interactúa abriendo `Silent View` (verificado con `rbh openinv`); Admin coloca lever y la interacción de Staff vanido se deniega; `/vanish` off y `place`/`break` permitidos. |
| `staff-join-startup` | Orden de handlers de join con staff mode y vanish automáticos | Admin (op), Plain (no op); overrides `STAFF_MODE.STAFF_MODE_ON_JOIN_ENABLED: true` y `VANISH.VANISH_ON_JOIN_ENABLED: true`: Admin entra en staff mode y vanish en el mismo join; `rbh staffstate` confirma ambos flags y `gamemode=CREATIVE`; `rbh inventory` confirma el ítem `VANISH_ON` (rareza de orden: staff mode se habilita antes que vanish); al entrar Plain sin permisos se oculta Admin vanido (`rbh cansee`); desconexión de Admin con ambos estados activos. |

Notas de la suite `staff`:

- **Arnés nuevo**: `HarnessPlugin` añade `rbh staffstate <jugador>` (modo staff, vanish, contador de vanidos y gamemode por reflexión sobre `getStaffModeManager`/`getVanishManager`), `rbh cansee <viewer> <target>`, `rbh openinv <jugador>` (título, tamaño e ítems visibles del inventario superior abierto), `rbh hold <jugador> <slot>` (mueve la ranura caliente y sostiene el ítem) y `rbh place <jugador> <x> <y> <z> <material>` (dispara `BlockPlaceEvent` y coloca el bloque si no se cancela). Se reutilizan `rbh give`, `rbh inventory`, `rbh break`, `rbh interact`, `rbh tp` y `rbh perm`.
- **Estado `staff` sin archivo**: no hay persistencia en disco; los escenarios fijan el estado en memoria con `rbh staffstate`, `rbh cansee`, `rbh inventory` y `rbh openinv`. El inventario de staff incluye nombres con códigos `§` y durabilidades; el resumen de `openinv` omite el lore (que contiene playtime variable) y conserva tipo, datos, cantidad y nombre.
- **Aislamiento del join automático**: el recurso base trae `VANISH_ON_JOIN_ENABLED=true`, por lo que sin override los operadores aparecerían vanidos al conectar (como ya ocurre en las suites anteriores). La suite fija el override a `false` salvo en `staff-join-startup`, que captura la combinación y el orden de listeners.
- **Coordenadas fuera del Warzone**: el radio de Warzone por defecto es 1000; las pruebas de colocación/rotura usan `x/z=1100` y alrededores para que el único cancelador sea Staff/Vanish y no el listener de claims (en coordenadas cercanas al spawn el mensaje sería `You cannot build in the territory of Warzone.`).
- **Exclusiones**: no se renderizan entidades ocultas ni se inspeccionan paquetes de colisión; no hay Koth/Conquest activos en los escenarios, por lo que el toggle de capzones se cubre en pruebas unitarias; los clics en el botón de cierre de la vista previa, la niebla de agacharse ante cofres, daño/objetivo/recogida/soltado y el resto de ítems de staff quedan cubiertos por pruebas unitarias con eventos reales.
- **Dorados y resultados VPS (2026-12-24)**: 10/10 dorados generados con el JAR legado en `verification/scenarios/staff/golden/paper-1.8.8/` y `verification/scenarios/staff/golden/spigot-1.7.10/`, con trazas idénticas entre servidores (`cross-server-diffs: []`). Control legado 10/10 PASS en 225,8 s (Paper 97,1 s, Spigot 128,7 s). Redbird con el JAR del corte de Staff (`sha256 5bb08da808f0301553719ce2ad9f01e743c9fe958208314c854c3230869cc94b`): 10/10 PASS en 275,6 s (Paper 97,2 s, Spigot 178,3 s), sin diferencias frente a los dorados.
- **Comandos de ejecución**:

```bash
mvn -f verification/harness-plugin/pom.xml package

node verification/scenarios/runner.js --suite staff --list

node verification/scenarios/runner.js --suite staff \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --write-golden --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite staff \
  --plugin-jar /ruta/al/lazarus-refactorizado.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `deathban`

La suite `verification/scenarios/deathban/scenarios.js` contiene 6 escenarios centrados en `DeathbanManager`, `plugins/Lazarus/deathbans/deathbans.json` y los comandos `deathban`/`lives`, ejecutados con el mismo motor, fixture aislado y contrato diferencial. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false` y `VANISH.VANISH_ON_JOIN_ENABLED: false`; el escenario de kitmap activa `KITMAP_MODE.ENABLED` y `KITMAP_MODE.DISABLE_DEATHBAN`, y el de configuración desactiva `DEATHBAN.ENABLED`. El runner descubre la suite automáticamente y lee sus dorados por defecto en `verification/scenarios/deathban/golden/<servidor>/<escenario>.json`.

Alcance cubierto: permisos y usos de `/deathban` (`check`/`revive`) y `/lives` (`check`/`revive`/`send`/`add`/`set`); `lazarus.deathban`, `lazarus.lives.add` y `lazarus.lives.set`; jugadores desconocidos, offline, autoenvío, números inválidos, montos negativos con `Math.abs`, eco crudo de argumentos, cero vidas y vidas insuficientes; actualización de vidas propias y de otros, notificaciones a online/offline y persistencia del perfil tras `stop`; muerte real con `PlayerDeathEvent`, mensaje de muerte formateado, inventario/configuración de muerte, kick diferido 20 ticks y `LazarusKickEvent`, comprobación de estado y trayectoria `deathban check <player>`; flujo de pre-login con kick de confirmación, consumo de vida al reintentar, mensaje de ban sin vidas y revivir con vidas de otro jugador; persistencia JSON creada vacía al arrancar, guardado sólo en `stop`/revivir, carga tras `restart` y archivo vacío tras revivir; territorio deathban (facción `Spawn` con claim no deathban), permiso de bypass y tiempos de ban por permiso (`lazarus.deathban.45`/`90`, orden de reglas y rareza de operador con primera regla); configuración `DEATHBAN.ENABLED=false` y modo kitmap con `KITMAP_MODE.DISABLE_DEATHBAN=true`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `deathban-commands-permissions` | Comandos, permisos, usos, vidas y persistencia de perfil | Admin (op), Player (no op), Target (no op): denegación inicial de `/deathban`; grant de `lazarus.deathban`; usos, `check`/`revive` sobre Target/Ghost, subcomando desconocido y args extra; comprobaciones de Admin; `/lives check` propio y ajeno; denegaciones y grants de `lazarus.lives.add`/`set`; `add`/`set` con y sin argumentos, montos negativos, notificaciones al objetivo y checks; `lives send` inválido, autoenvío, insuficiente, positivo, negativo, vidas cero y objetivo offline; `lives revive` no deathbanned y jugadores fantasma en todos los subcomandos; usos de `/lives`; quit de Target, snapshot de perfil, `add`/`send` offline sin notificación y snapshot tras `stop` con las vidas persistidas. |
| `deathban-lifecycle-persistence` | Muerte, kick, check, JSON, reinicio y revivir | Admin (op), Target (no op): teleport a wilderness; `rbh kill`; `await-kick` con mensaje de ban y razón del mensaje de muerte; `/deathban check Target` con duración normalizada; snapshot JSON vacío antes del primer guardado; intento de login expulsado; `stop` guarda la entrada; `restart` la carga; intento de login expulsado de nuevo; rejoin de Admin, check tras reinicio, `revive` con broadcast a staff, guardado asíncrono vacío y login permitido tras revivir. |
| `deathban-lives-confirmation` | Confirmación de pre-login, consumo de vida, cero vidas y revive con vidas | Admin (op), Target (no op), Friend (no op): set de 2 vidas a Target; muerte y kick; primer intento de login expulsado con aviso de confirmación; snapshot JSON vacío (sin guardado al morir); segundo intento permitido que consume una vida; rejoin y `rbh respawn` (rareza de salud 0 guardada al expulsar un muerto); check de 1 vida y no deathbanned; set a 0 vidas, segunda muerte, kick, intento de login expulsado sin aviso de confirmación; `/lives revive Target` de Friend con 0 vidas (falla), grant de 1 vida, revive con consumo, check de Friend con 0 vidas, check de Admin no deathbanned, guardado vacío y login/rejoin final de Target con 0 vidas. |
| `deathban-territory-and-ban-times` | Territorio no deathban, bypass y reglas de tiempo | Admin (op), Target (no op), Bypass (no op); fixture de facción `Spawn` con `deathban=false` y claim `0..63`; `rbh bantime` para Admin op (primera regla 30 min), Bypass sin permisos (default 180 min), Target con `lazarus.deathban.45`, ambos permisos `45` y `90` (gana la primera regla) y `lazarus.deathban.bypass`; muerte de Target dentro del claim `Spawn` sin deathban y `rbh where` confirma que sigue online; muerte de Bypass en wilderness con bypass y `rbh where`; reset/relogin de Target, muerte en wilderness, kick, check con ubicación/reason y snapshot JSON vacío. |
| `deathban-disabled-config` | Deathban desactivado por configuración | Admin (op), Target (no op); override `DEATHBAN.ENABLED: false`: muerte de Target, espera de la ventana de kick, check de Admin como no deathbanned, `rbh where` confirma que sigue online, snapshot JSON vacío y `stop` guarda `{}` vacío. |
| `deathban-kitmap-disabled` | Modo kitmap con deathban desactivado | Admin (op), Target (no op); overrides `KITMAP_MODE.ENABLED: true` y `KITMAP_MODE.DISABLE_DEATHBAN: true`: misma secuencia de muerte sin sanción, check, `rbh where`, snapshot JSON vacío y `stop`. |

Notas de la suite `deathban`:

- **Arnés y motor nuevos**: `HarnessPlugin` añade `rbh kill <jugador>` (limpia `invulnerableTicks` de login y `noDamageTicks`, aplica `damage(1000)`), `rbh respawn <jugador>` (`player.spigot().respawn()` si está muerto, o restaura salud si está vivo) y `rbh bantime <jugador>` (invoca `DeathbanApi.getBanTime` por reflexión). `engine.js` añade `login-attempt` (intenta login real, captura el kick de login o permite y desconecta), `await-kick` (espera el paquete de kick de un jugador conectado, lo expone normalizado y lo retira del mapa de bots), `state` con `kind: "deathban"` y `summarizeDeathbanJson`; `bot.js` guarda el último paquete `disconnect`/`kick_disconnect` en `bot.kick` y emite `kick`. El JAR del arnés se recompila en la VPS antes de generar dorados.
- **Estado `deathban`**: `{path, kind, exists, empty, entries}` sobre `plugins/Lazarus/deathbans/deathbans.json`; `entries` es un array ordenado por UUID con `{uuid, reason, location, hasBannedUntil, active}`. Se omite `bannedUntil` exacto (variable con la hora) y se conserva `reason` con los códigos `§` del mensaje de muerte formateado, `location` con el formato `StringUtils.getLocationNameWithWorld` (`1100, 4, 1100 (World)`) y `active` calculado contra `Date.now()`. El archivo recién creado queda `empty=true`; tras `stop` con mapa vacío queda `empty=false` y `entries=[]`.
- **Normalizadores de duración**: `lib/normalize.js` añade `DEATHBAN_BAN_DURATION` para `<duration>` en mensajes `deathbanned ... for: <time>` (kick de muerte, pre-login y confirmación) y `DEATHBAN_CHECK_DURATION` para la línea `Duration:` de `deathban check`, conservando `Unbanned` si aparece. La duración estática por permiso se verifica de forma determinista con `rbh bantime` (`millis`), no con el texto del mensaje.
- **Rareza de salud cero al expulsar un muerto**: el servidor guarda el archivo de jugador con salud 0 al expulsar a un jugador deathbanned; tras `restart`/revivir, un login permitido puede entrar muerto. Los escenarios usan `rbh respawn` antes de volver a matar al mismo jugador; esto está aislado como paso observado y no altera la lógica del plugin.
- **Habilitación de ventanas y RCON**: `deathban-commands-permissions` usa `chatDelayMs: 450`; el resto usa 350 ms. Las respuestas de `/lives` y `/deathban` por RCON son asíncronas y no se capturan de forma fiable; los escenarios usan chat de jugadores con permisos concedidos y `rbh` síncrono, y dejan las respuestas de consola a las pruebas unitarias.
- **Exclusiones**: no se monta un KOTH `EOTW` para probar el mensaje de kick/pre-login de EOTW (sí en pruebas unitarias con puerto falso); no se prueba `/hardreset deathbans` porque exige `ConsoleCommandSender` y RCON no lo implementa (se cubre `deleteAllDeathbans` en unitarias); no se cubren eventos `PlayerDeathbanEvent`/`LazarusKickEvent` cancelados en servidor real (sí en unitarias del adaptador).
- **Dorados y resultados VPS (2026-12-24)**: 12/12 dorados generados con el JAR legado en `verification/scenarios/deathban/golden/paper-1.8.8/` y `verification/scenarios/deathban/golden/spigot-1.7.10/` (Paper 118,3 s, Spigot 154,0 s, total 272,4 s), con trazas idénticas entre servidores (`cross-server-diffs: []`). Control legado 12/12 PASS en 266,5 s (Paper 118,3 s, Spigot 148,2 s). Redbird con el JAR del corte de Deathban (`sha256 a5786d7b763fde35cc3facc095822d3ce93bb7f89769bce20660721977719e4f`): 12/12 PASS en 242,9 s (Paper 119,1 s, Spigot 123,7 s), sin diferencias frente a los dorados.
- **Comandos de ejecución**:

```bash
mvn -f verification/harness-plugin/pom.xml package

node verification/scenarios/runner.js --suite deathban --list

node verification/scenarios/runner.js --suite deathban \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --write-golden --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite deathban \
  --plugin-jar /ruta/al/lazarus-refactorizado.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `dtc`

La suite `verification/scenarios/dtc/scenarios.js` contiene 3 escenarios centrados en `DtcManager`, `plugins/Lazarus/games/dtc.json` y el comando `/dtc` (`destroythecore`), ejecutados con el mismo motor, fixture aislado y contrato diferencial. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false` y `VANISH.VANISH_ON_JOIN_ENABLED: false`; los escenarios de runtime y set activan `DTC.CORE_BREAKS: 5` y `DTC.BREAK_MESSAGE_INTERVAL: 2`. El runner descubre la suite automáticamente y lee sus dorados por defecto en `verification/scenarios/dtc/golden/<servidor>/<escenario>.json`.

Alcance cubierto: usos de `/dtc` para admin (`lazarus.dtc.admin`) y jugador; alias `destroythecore`; subcomando desconocido; permisos `lazarus.dtc.{start,stop,sethealth,area,set,teleport,admin}` y concesiones individuales; `info` sin/configurado con ubicación formateada y `DTC.CORE_BREAKS`; `start` sin core, con valor por defecto, argumento explícito, número inválido, argumento extra y estado ya activo; `stop` no activo/activo con broadcast; `sethealth` uso vacío, orden activo antes de número, números inválidos, `Math.abs` y mínimo 1; `teleport` sin core y con core incluyendo desplazamiento `+0.5/+2/+0.5`; `set` sin obsidiana, con obsidiana apuntada por `rbh lookat` en estado inactivo (bloque a aire) y activo (bloque conservado); `loot` con apertura del inventario `DTC` y `rbh openinv`; `area` iniciando selección; tab completion con y sin permisos, prefijos y alias; respuestas RCON síncronas; muerte del núcleo por `BlockBreakEvent` con `rbh break`, intervalo de salud, victoria con broadcast normalizado, sonido/recompensa de loot en inventario real, baja del listener tras `stop`, y persistencia de `dtc.json`: archivo vacío, guardado sólo al `stop` del servidor, formato de `Location` y recarga tras `restart`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `dtc-usage-permissions` | Comandos, permisos, consola, tab completion y loot | Admin (op), Player (no op): `/dtc` y `/destroythecore`; subcomando desconocido; `info` no configurado; denegaciones de `start`, `stop`, `sethealth`, `area`, `set`, `tp`; `loot` con apertura de `§3§lDTC's §4§lloot` y `rbh openinv`; tab completion sin permisos (`info`, `loot`), prefijo `s` vacío y alias `tp` vacío; `info`/`stop`/`start`/`sethealth`/`teleport`/`set` de Admin en estado vacío; comandos RCON `dtc`, `destroythecore`, `dtc bogus`, `dtc info`, `dtc start`, `dtc stop`, `dtc sethealth`, `dtc sethealth 5`; grants individuales a Player de `start`, `stop`, `sethealth`, `area`, `set`, `teleport` y `admin`; tab completion con todos los permisos, prefijo `T`; `stop` y snapshot `dtc.json` con `location=null`. |
| `dtc-runtime-events-rewards` | Inicio, salud, rupturas, victoria, loot, listener y persistencia | Admin (op), Player (no op); fixture `dtc.json` con ubicación `world` `1100.0` `4.0` `1100.0` `0.0` `0.0`: `state` inicial; `info` y `teleport` (con `rbh where`); `start` por defecto (5), repetidos y con argumento; `rbh break` en el núcleo con bloque obsidiana, cancelación, mensaje de salud en `4`, silencio en `3`; `sethealth` inválido, `-3`, `0` y `2`; rupturas hasta `0` con broadcast de destrucción normalizado a `<duration>`, bloque a aire, listener retirado, `rbh inventory Player` con la cookie de loot; `stop`/`info`/snapshot tras ganar; `start 2` y `stop` con broadcast; `rbh break` posterior con `block=AIR cancelled=false`; `start abc`; `stop` del servidor y snapshot; `restart`, snapshot, rejoin de Admin, `info`, `start` y `stop`. |
| `dtc-set-and-persistence` | `set` con obsidiana, `set` activo y persistencia de archivo vacío | Admin (op), Player (no op); fixture `dtc.json` de 0 bytes: `state` inicial (`empty=true`, `location=null`); `info`/`start` no configurados; teleport cerca, `rbh place` de obsidiana y `rbh lookat`; `/dtc set` inactivo con mensaje, bloque a aire confirmado por `rbh break`; `info` configurado; `teleport`; `start 3`; `rbh break` con salud `2`; `rbh lookat` y `/dtc set` activo con mensaje y bloque conservado; ruptura con salud `1`; `stop` con broadcast y bloque a aire; `rbh break` posterior con listener retirado; snapshot antes del `stop` del servidor con archivo aún vacío; `stop` con guardado de la ubicación; `restart`, snapshot, rejoin de Admin, `info`, `start` y `stop`. |

Notas de la suite `dtc`:

- **Arnés y motor nuevos**: `HarnessPlugin` añade `rbh lookat <jugador> <x> <y> <z>` (calcula yaw/pitch hacia el centro del bloque y teletransporta al jugador para que `getTargetBlock` apunte a la obsidiana); se reutilizan `rbh place`, `rbh break`, `rbh tp`, `rbh where`, `rbh inventory` y `rbh openinv`. `engine.js` añade `state` con `kind: "dtc"` y `summarizeDtcJson`; `lib/normalize.js` añade `DTC_DESTROYED_DURATION` para normalizar la duración variable del mensaje de destrucción.
- **Estado `dtc`**: `{path, kind, exists, empty, location}` sobre `plugins/Lazarus/games/dtc.json`; `location` es la cadena del `LocationTypeAdapter` (`world|1100.0|4.0|1100.0|0.0|0.0`) o `null`. `empty` distingue el archivo de 0 bytes del JSON guardado (`{"location": null}` o con ubicación).
- **Comandos silenciosos**: `/dtc loot` y `/dtc teleport` pueden no enviar chat; en los escenarios sin mensaje se usan `expectResponse: false` (`silentChat`) para no agotar el timeout de chat. `/dtc teleport` desde spawn a wilderness sí emite los avisos de claim de `PlayerEventListener`, que quedan fijados en la traza.
- **Exclusiones**: no se recorren las ramas `POSITIONS_MISSING`, `OVERLAPPING`, `CLAIM_FAILED` y `CREATED` de `/dtc area` en servidor real (sí el primer mensaje de selección y las ramas en pruebas unitarias con el puerto falso); no se prueba `/dtc loot` ni otros subcomandos `playerOnly` por RCON por la rareza heredada de `RemoteConsoleCommandSender`; no se cubre la puntuación de facción en escenario real con facción de jugador (sí en unitarias del adaptador de recompensas).
- **Dorados y resultados VPS (2026-12-24)**: 6/6 dorados generados con el JAR legado en `verification/scenarios/dtc/golden/paper-1.8.8/` y `verification/scenarios/dtc/golden/spigot-1.7.10/` (Paper 69,5 s, Spigot 103,4 s, total 172,9 s), con trazas idénticas entre servidores (`cross-server-diffs: []`). Control legado 6/6 PASS en 141,6 s (Paper 69,5 s, Spigot 72,1 s). Redbird con el JAR del corte de DTC (`sha256 e23481ffbf5135795b4d7426a2d9c9e141c252c2b0b477bfced42a46b2af1045`): 6/6 PASS en 142,6 s (Paper 69,8 s, Spigot 72,8 s), sin diferencias frente a los dorados.
- **Estado de dorados**: 6 dorados versionados en `verification/scenarios/dtc/golden/` (3 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite dtc --list

node verification/scenarios/runner.js --suite dtc \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --write-golden --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite dtc \
  --plugin-jar /ruta/al/lazarus-refactorizado.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `king`

La suite `verification/scenarios/king/scenarios.js` contiene 3 escenarios centrados en `KillTheKingManager`, el comando `/killtheking` (`ktk`, `king`) y `KingKilledEvent`, ejecutados con el mismo motor, fixture aislado y contrato diferencial. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0` y `DEATHBAN.ENABLED: false` para aislar el combate y las recompensas; el escenario de configuración desactiva `KILL_THE_KING.DENY_ITEM_DROP` y `KILL_THE_KING.AUTO_REWARD_ENABLED`. El runner descubre la suite automáticamente y lee sus dorados por defecto en `verification/scenarios/king/golden/<servidor>/<escenario>.json`.

Alcance cubierto: usos de `/killtheking`, `/ktk` y `/king` para admin (`lazarus.killtheking.admin`) y jugador; subcomando desconocido; permisos `lazarus.killtheking.{start,stop}`; respuestas RCON síncronas; tab completion con y sin permisos, prefijos y alias; `start` sin argumentos, jugador desconocido, estado ya activo, comprobación de activo antes de buscar jugador, inicio con kit `King` real y broadcast de ubicación; rareza del uso de jugador capturado en arranque aunque el rey esté activo; `stop` no activo/activo con broadcast y limpieza de inventario/armadura; caída de ítem con `rbh drop` (denegada al rey, permitida a otro jugador y permitida al rey con `DENY_ITEM_DROP=false`); cambio de hambre con `rbh food` (siempre denegado al rey); muerte del rey con `rbh attack` (drops limpiados, `KingKilledEvent`, broadcast `KING_KING_SLAIN`, recompensa por consola con `give` al asesino y `AUTO_REWARD_ENABLED` encendido/apagado).

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `king-usage-permissions` | Comandos, aliases, permisos, consola, tab completion y captura de uso | Admin (op), Player (no op): `/killtheking`, `/ktk`, `/king`; tab completion sin permisos (`[]`), admin (`start`, `stop`), prefijo `s`, alias `/ktk `; subcomando desconocido; denegaciones de `start`/`stop`; `start` sin args, `stop` no activo y `start Ghost`; RCON `killtheking`, `ktk`, `killtheking bogus`, `killtheking start`, `killtheking stop`, `killtheking start Ghost`; grants individuales a Player de `start`, `stop` y `admin`; `start Ghost`, `stop` no activo, uso admin y tab completion con todos los permisos. |
| `king-lifecycle-events` | Inicio, kit, restricciones, parada, muerte y recompensa | Admin (op), Player (no op); teleport de Player a `1100, 4, 1100`: `start Player` con broadcast y `rbh inventory` del kit `King`; `/king` de Player mostrando el uso capturado "not running"; `start` repetido y `start Ghost` con rey activo; RCON `killtheking start Ghost`; `rbh hold`/`rbh drop` del rey (cancelado con mensaje), de Admin (permitido) con diamante; `rbh food` del rey (cancelado) y de Admin (permitido); `stop` con broadcast e inventario vacío; `stop` repetido; segundo `start`; `rbh attack Admin Player` con mensaje de muerte, recompensa `give Cookie` en inventario de Admin y broadcast de rey asesinado; `stop` final no activo. |
| `king-config-disabled` | Caída permitida y recompensa automática desactivada | Admin (op), Player (no op); overrides `KILL_THE_KING.DENY_ITEM_DROP: false` y `KILL_THE_KING.AUTO_REWARD_ENABLED: false`: `start Player`; `rbh hold`/`rbh drop` del rey permitido y `rbh inventory` sin el ítem soltado; `rbh food` del rey sigue cancelado; `stop` y `start`; `rbh attack Admin Player` con broadcast de asesinato, sin comando de recompensa y `rbh inventory Admin` vacío; `stop` final no activo. |

Notas de la suite `king`:

- **Arnés nuevo**: `HarnessPlugin` añade `rbh drop <jugador>` (dispara `PlayerDropItemEvent` real con una entidad temporal y quita el ítem de la mano/inventario si no se cancela), `rbh food <jugador> <nivel>` (dispara `FoodLevelChangeEvent` y aplica el nivel si no se cancela) y `rbh attack <atacante> <objetivo>` (limpia la invulnerabilidad de login, aplica `damage(1000, atacante)` y deja el asesino en el evento de muerte). Se reutilizan `rbh tp`, `rbh give`, `rbh hold` y `rbh inventory`.
- **Aislamiento de combate**: los escenarios fijan `PVP_PROTECTION.DURATION: 0` para que el daño de jugador a jugador no sea cancelado por la protección de join, y `DEATHBAN.ENABLED: false` para que la muerte del rey no dispare deathban/kick. El evento de muerte conserva el flujo real de `KillTheKingManager`/`KingService` sin interferencias de otros sistemas.
- **Recompensa por defecto**: `KILL_THE_KING.REWARD` incluye un comando `luckperms` y `give <player> COOKIE 1`; sin LuckPerms instalado el primero se registra como desconocido en consola y el segundo entrega la cookie, que queda verificada en `rbh inventory Admin`.
- **Sin normalizadores nuevos**: ningún mensaje capturado de King depende del reloj; el tiempo del scoreboard no se captura en trazas y el formateo de duración se cubre en unitarias. La única duración potencialmente variable de DTC sigue normalizada por `lib/normalize.js`.
- **Exclusiones**: no se cubre la muerte sin asesino en escenario real (sí en unitarias), ni el placeholder visual del scoreboard, ni el estado del rey tras reconexión (no hay persistencia), ni el comando `luckperms` real.
- **Dorados y resultados VPS (2026-12-24)**: 6/6 dorados generados con el JAR legado en `verification/scenarios/king/golden/paper-1.8.8/` y `verification/scenarios/king/golden/spigot-1.7.10/` (Paper 42,4 s, Spigot 74,7 s, total 117,1 s), con trazas idénticas entre servidores (`cross-server-diffs: []`). Control legado 6/6 PASS en 86,2 s (Paper 42,6 s, Spigot 43,6 s). Redbird con el JAR del corte de King (`sha256 b8a0ea3781b6486c10abb24c5c312dd948fceab9d4538273a8f94714cab13209`): 6/6 PASS en 86,4 s (Paper 42,9 s, Spigot 43,6 s), sin diferencias frente a los dorados.
- **Estado de dorados**: 6 dorados versionados en `verification/scenarios/king/golden/` (3 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite king --list

node verification/scenarios/runner.js --suite king \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --write-golden --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite king \
  --plugin-jar /ruta/al/lazarus-refactorizado.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `mountain`

La suite `verification/scenarios/mountain/scenarios.js` contiene 2 escenarios centrados en `MountainManager`, `games/mountains.json`, `MountainData` y el comando `/mountain`, ejecutados con el mismo motor, fixture aislado y contrato diferencial. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false` y `VANISH.VANISH_ON_JOIN_ENABLED: false`; los escenarios incluyen un fixture de facciones `MountainFaction` para `Glowstone` y `Ore` con UUID fijos (necesario para que `MountainData.getFaction()` resuelva al cargar) y el escenario de runtime aporta `mountains.json` con una montaña GLOWSTONE y otra ORE con `materials` vacío. El runner descubre la suite automáticamente y lee sus dorados por defecto en `verification/scenarios/mountain/golden/<servidor>/<escenario>.json`.

Alcance cubierto: usos de `/mountain` para admin (`lazarus.mountain.admin`) y jugador; subcomando desconocido; permisos `lazarus.mountain.{create,delete,respawn,tp,time,update}` y listado sin permiso; concesiones individuales; tab completion con y sin permisos, prefijos y `list`; creación con tipo inválido, inicio de selección, segundos puntos faltantes; aliases `new`, `remove`, `tp`; validaciones de número entero, uso e id inexistente; respuestas RCON síncronas y rareza de `playerOnly` desde RCON; `list` admin/jugador ordenado por tipo; `time` vacío y con tiempo restante normalizado; `teleport` al centro del cúbico (verificado con `rbh where`); `update` con bloques reales colocados por `rbh setblock`; `respawn` restaurando bloques (`rbh block`); `delete` con renumeración y conservación de bloques; persistencia: archivo vacío -> `[]`, guardado sólo al `stop` del servidor, materiales serializados como `LocationString -> Material`, carga tras `restart` y conservación de bloques del mundo.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `mountain-usage-permissions` | Comandos, permisos, aliases, consola, tab completion y persistencia vacía | Admin (op), Player (no op); fixture de facciones; `mountains.json` se crea vacío: `/mountain` de Player (uso capturado de "no mountains") y Admin; tab con permisos (`list`) y admin (todos), prefijos `t`/`re`; subcomando desconocido; denegaciones de `create`, `delete`, `respawn`, `tp`, `time`, `update`; `list` vacío; `create` sin args, tipo inválido, inicio de selección y posiciones faltantes; alias `new`; `delete`/`remove`, `respawn`, `update`, `teleport`/`tp` con usos, números inválidos e ids inexistentes; `time` y `list` vacíos; RCON `mountain`, `mountain bogus`, `mountain create`, `mountain new ore`, `mountain tp 9`, `mountain list`, `mountain time`, `mountain delete`, `mountain delete abc`, `mountain delete 9`, `mountain respawn 9`, `mountain update 9`; grants sucesivos a Player de `create`, `delete`, `respawn`, `tp`, `update` y `time` con comandos sobre selección/inexistentes; tab con todos los permisos; `stop` y snapshot `[]`; `restart`, snapshot y `list` vacío. |
| `mountain-runtime-and-persistence` | Listado, tiempo, teletransporte, update, respawn, borrado y persistencia | Admin (op), Player (no op); `mountains.json` con GLOWSTONE id 1 (`1100..1101`, `4..5`, `1100..1100`) y ORE id 2 (`1102..1102`, `4..5`, `1102..1102`), `materials:{}`: snapshot inicial, `rbh block` AIR, `list` admin/jugador, `time` normalizado, `tp 1` + `rbh where`; `rbh setblock` GLOWSTONE en dos bloques, `update 1`, snapshot sin guardar aún, reemplazo por STONE, `respawn 1` con broadcast y dos `rbh block` restaurados; `stop`/snapshot con `materials` serializados y `restart`; rejoin de Admin y bloque restaurado por la tarea; `delete 1` con mensaje, `list` mostrando ORE renumerada a id 1 y bloque GLOWSTONE conservado; `tp 1` + `where` al centro ORE; `respawn 1` y `update 1`; snapshots antes/después del `stop` final; `restart`, snapshot, rejoin de Admin, `list`, `rbh block` del bloque GLOWSTONE persistido y del ORE AIR, `time` normalizado y `respawn 1`. |

Notas de la suite `mountain`:

- **Arnés y motor nuevos**: `HarnessPlugin` añade `rbh block <x> <y> <z>` (consulta el tipo de bloque en el mundo `world` sin disparar eventos) y `rbh setblock <x> <y> <z> <material>` (fija el bloque directamente para preparar `update`/`respawn`). `engine.js` añade `state` con `kind: "mountain"` y `summarizeMountainJson` (entradas ordenadas por id, cúbico y `materials` como pares clave/valor ordenados); `lib/normalize.js` añade `MOUNTAIN_NEXT_RESPAWN` para normalizar el tiempo restante de `mountain time`.
- **Fixture de facciones**: `FACTION_FILES` declara `MountainFaction` `Glowstone` (UUID `...0011`, color `&6`) y `Ore` (UUID `...0012`, color `&b`); sin esas facciones `MountainManager.loadMountains()` elimina las montañas por `getFaction()==null`.
- **Tiempo y tarea**: al haber montañas cargadas, la tarea asíncrona hace su primera pasada antes de que los bots se conecten y fija el próximo respawn; los mensajes de tiempo restante se normalizan a `<duration>`. La línea `MOUNTAIN_RESPAWNED` con los minutos configurados no es variable y se conserva.
- **Exclusiones**: no se cubre la creación completa con dos posiciones de selección en servidor real (sí el puerto falso y el adaptador en unitarias), ni la rotura de bloques del listener congelado `MountainData` (auto smelt, drops NMS, SOTW, toque de seda); los escenarios verifican bloques con `rbh block`/`rbh setblock`. No se prueba `MountainTypeAdapter` ni un archivo con `null`.
- **Dorados y resultados VPS (2026-12-24)**: 4/4 dorados generados con el JAR legado en `verification/scenarios/mountain/golden/paper-1.8.8/` y `verification/scenarios/mountain/golden/spigot-1.7.10/` (Paper 90,7 s, Spigot 73,2 s, total 163,9 s), con trazas idénticas entre servidores (`cross-server-diffs: []`). Control legado 4/4 PASS en 156,9 s (Paper 64,7 s, Spigot 92,2 s). Redbird con el JAR del corte de Mountain (`sha256 de02d5629cfcc1d9d3bac098cefec64e206d3fffa90718d0342d3356595ed8a1`): 4/4 PASS en 157,3 s (Paper 64,6 s, Spigot 92,7 s), sin diferencias frente a los dorados.
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/mountain/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite mountain --list

node verification/scenarios/runner.js --suite mountain \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --write-golden --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite mountain \
  --plugin-jar /ruta/al/lazarus-refactorizado.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `restore`

La suite `verification/scenarios/restore/scenarios.js` contiene 4 escenarios centrados en `InventoryRestoreManager`, los archivos `restore/<uuid>.json`, `InventoryData`/`RestoreTypeAdapter` y el comando `/inventoryrestore`, ejecutados con el mismo motor, fixture aislado y contrato diferencial. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false` y `VANISH.VANISH_ON_JOIN_ENABLED: false`; los escenarios de runtime aportan una facción `SpawnFaction` segura con claim `0..63` para que las muertes no terminen en deathban/kick mientras `DeathbanService` sigue invocando el guardado real de inventario. El runner descubre la suite automáticamente y lee sus dorados por defecto en `verification/scenarios/restore/golden/<servidor>/<escenario>.json`.

Alcance cubierto: permisos (`lazarus.invrestore`), uso sin argumentos, aliases `invrestore`/`lastinv`/`invrollback`, argumentos extra ignorados, jugador objetivo inexistente, objetivo online sin datos, tabulación por defecto de Bukkit con prefijos, respuestas RCON sin argumentos y comportamiento de `playerOnly` con `ConsoleCommandSender`/RCON; captura real del inventario en `PlayerDeathEvent` con espada, ítems apilados y armadura colocada por `rbh armor`; vista previa de 54 slots con contenidos, armadura en `45..48`, placeholders `36..44`/`49..51` y botones `52`/`53` inspeccionada con `rbh openinv`; clics en placeholder, slot vacío, fuera de inventario (`OUTSIDE`), cierre y rollback mediante `rbh click`; rollback con objetivo desconectado (mensaje `PLAYER_NOT_ONLINE`, sin borrar datos ni restaurar), reconexión, rollback online con restauración de inventario/armadura, difusión a `lazarus.staff` (Admin/Other) y mensaje directo al objetivo; borrado inmediato del archivo al restaurar; guardado sólo en `stop`, carga tras `restart` con longitudes de Base64 idénticas entre servidores, rollback tras reinicio, persistencia vacía sin archivos y configuración `INVENTORY_RESTORE.ENABLED: false`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `restore-commands-permissions` | Comandos, permisos, aliases, búsquedas, tabulación y persistencia vacía | Admin (op), Player (no op); sin archivos: denegación inicial de Player, grant de `lazarus.invrestore`, usos con el nombre y los tres aliases, búsqueda de `Ghost` con y sin argumentos extra, `Player`/`Other` sin datos, uso y búsquedas de Admin, tabulación de `Player`/`Admin` con prefijos, RCON `inventoryrestore` y `lastinv`, comprobación de que `restore/` no existe antes/después de `stop`, `restart` y rejoin de ambos con respuestas de "sin datos" (Player sin permiso persistente). |
| `restore-preview-rollback` | Vista previa, clics, rollback offline/online y difusión staff | Admin (op), Player (no op), Other (no op, con `lazarus.staff`): safezone, `give` de espada/cookie/flechas, `armor` de casco/pechera/botas, inventario antes de morir, `kill`, `respawn`, `clear`, inventario vacío; apertura de vista previa y `rbh openinv` completo; clics en `36` (placeholder), `10` (vacío), `outside`, `52` (cierre) y espera; nueva vista previa, desconexión de Player, clic en `53` (rollback offline con mensaje sólo a Admin), espera y reconexión con inventario vacío; nueva vista previa, clic en `53` online (restaura inventario/armadura, Admin y Other reciben difusión staff, Player recibe mensaje directo), inventario restaurado y comprobación de archivo inexistente; `stop`/`restart` y verificación de que los datos restaurados no reaparecen. |
| `restore-persistence-restart` | Guardado en `stop`, carga tras `restart` y borrado tras rollback | Admin (op), Player (no op): safezone, espada/cookie y botas/casco con `armor`, inventario antes de morir, `kill`, `respawn`, `clear`; archivo ausente antes de `stop`, presencia y longitudes `contentsLength`/`armorLength` tras `stop` y tras `restart`; rejoin con inventario vacío; vista previa restaurada con `rbh openinv`, rollback con clic `53` y mensajes, inventario restaurado, archivo borrado; `stop`/`restart` adicionales con archivo ausente y nueva comprobación de "sin datos" con ambos jugadores reconectados. |
| `restore-disabled-config` | Configuración `INVENTORY_RESTORE.ENABLED: false` | Admin (op), Player (no op); safezone, espada, `kill`, `respawn`, `clear`; inventario vacío, archivo ausente antes/después de `stop` y `restart`, y respuestas de "sin datos" antes y después de reiniciar. |

Notas de la suite `restore`:

- **Arnés y motor nuevos**: `HarnessPlugin` añade `rbh armor <player> <slot> <material>` (índice `0..3` del array de armadura de `PlayerInventory`) y `rbh click <player> <slot|outside>` (emite un `InventoryClickEvent` con `ClickType.LEFT`/`InventoryAction.PICKUP_ALL` sobre `player.getOpenInventory()`, `SlotType.CONTAINER` o `SlotType.OUTSIDE`, y responde con `cancelled`, tipo y nombre del ítem). `engine.js` añade `state` con `kind: "restore"` y `summarizeRestoreJson` (`exists`, `empty`, longitudes de `contents`/`armor` en Base64) y `lib/normalize.js` no necesitó cambios.
- **Muerte sin deathban**: la facción `Spawn` (`deathban: false`) con claim `0..63` permite que `rbh kill` dispare `PlayerDeathEvent` y `DeathbanService.deathbanPlayer` guarde el inventario antes de salir por territorio no deathban; el jugador queda muerto y se revive con `rbh respawn` + `rbh clear` para observar la restauración.
- **Momento de escritura**: el repositorio no escribe al morir; el archivo sólo aparece tras `stop`. `restore-preview-rollback` confirma que tras restaurar en memoria ningún archivo reaparece en `stop`/`restart`; `restore-persistence-restart` confirma el ciclo escritura/carga/borrado con Base64 idéntico en Paper 1.8.8 y Spigot 1.7.10.
- **Exclusiones**: no se envejecen archivos para probar `FILE_CACHE` en servidor real (sí con reloj mutable en unitarias), no se simulan paquetes de ventana de cliente real (se emite el evento Bukkit desde el arnés), no se prueba un archivo corrupto con armadura corta ni un objetivo online por RCON que provoque el cast a `Player`; esas ramas quedan congeladas y cubiertas por las pruebas de servicio/adaptador.
- **Dorados y resultados VPS (2026-12-25)**: 8/8 dorados generados con el JAR legado en `verification/scenarios/restore/golden/paper-1.8.8/` y `verification/scenarios/restore/golden/spigot-1.7.10/` (Paper 83,1 s, Spigot 87,3 s, total 170,3 s), con trazas idénticas entre servidores (`cross-server-diffs: []`). Control legado 8/8 PASS en 170,4 s (Paper 83,0 s, Spigot 87,4 s). Redbird con el JAR del corte de Restore (`sha256 0c48b83faada72f0080db655d1ee0f66c7d9409a01b277a649779125fbe5b035`): 8/8 PASS en 197,7 s (Paper 109,6 s, Spigot 88,1 s), sin diferencias frente a los dorados.
- **Estado de dorados**: 8 dorados versionados en `verification/scenarios/restore/golden/` (4 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite restore --list

node verification/scenarios/runner.js --suite restore \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --write-golden --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite restore \
  --plugin-jar /ruta/al/lazarus-refactorizado.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `koth`

La suite `verification/scenarios/koth/scenarios.js` contiene 4 escenarios centrados en `KothManager`, `RunningKoth`, `KothEventListeners`, `games/koths.json`, el comando `/koth` y los carteles de cap, ejecutados con el mismo motor, fixture aislado y contrato diferencial. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0` y `DEATHBAN.ENABLED: false`; los escenarios con datos aportan `KothFaction` `Alpha`/`Beta`, `koths.json` con cuboides `1100..1102`/`1110..1112` y `loot.json` con loot vacío para ambos nombres. El runner descubre la suite automáticamente y lee sus dorados por defecto en `verification/scenarios/koth/golden/<servidor>/<escenario>.json`.

Alcance cubierto: uso de `/koth` para Admin (`lazarus.koth.admin`) y jugador; subcomando desconocido; denegaciones de los 13 subcomandos por permiso y grants sucesivos a Player; aliases `new`, `remove`, `setpoints`, `tp`; validaciones de uso, koth inexistente, no en ejecución y número/duración inválidos; respuestas de consola RCON (uso, usos de subcomandos, `stopall` y `list` asíncrono con salida vacía); tabulación con y sin permisos, prefijos y orden de subcomandos; carga de fixture con puntos `0` inicializados a `FACTION_TOP.KOTH_CAP: 25`, koths con puntos no nulos conservados, orden de `list` y placeholders; `startingtime`, `factionpoints`, `settime`, `list`, `teleport`/`tp` con `rbh where`, `loot` con `rbh openinv`; `start` con duración por defecto/explicita, ya en ejecución y máximo alcanzado (prioridad del máximo); `stop`, `stopall` y `end` con difusión; `delete` con retirada de facción/loot/schedule y estado `loot.json`; persistencia diferida (archivo sin cambios hasta `stop`), guardado en `stop`, carga tras `restart`, borrado final y archivo vacío; `RunningKoth`: entrada a capzone con `YOU_STARTED_CAPPING`/`SOMEONE_STARTED_CAPPING`, salida con `KNOCKED`, reentrada, `end` y victoria con broadcast de `CAPPED_NO_FACTION`, `KothCappedEvent`, entrega de cartel en inventario, parada automática y reinicio/parada posterior; carteles: detección de línea `§ecapped by`, cancelación de `SignChangeEvent`, rotura con drops/cancelación y bloque no coincidente.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `koth-commands-permissions` | Comandos, permisos, aliases, consola, tabulación y persistencia vacía | Admin (op), Player (no op); sin koths: usos admin/jugador, desconocido, denegaciones de todos los subcomandos con permisos y aliases, `list` asíncrono vacío, `loot` uso/inexistente; comandos Admin sobre `Ghost` incluyendo inicio de selección de `create` y posiciones faltantes; tabulación de Player y Admin con prefijos; RCON de uso/unknown/subcomandos/`stopall`/`list`; grants sucesivos a Player y uso con todos; snapshots `koths.json` vacío antes/después de `stop` y tras `restart`, rejoin y `list` vacío. |
| `koth-runtime-commands` | Listado con fixture, configuración, inicio/límites, parada, loot, teleport, borrado y persistencia | Admin (op), Player (no op); fixture Alpha/Beta y loot vacío con `FACTION_TOP.KOTH_CAP: 25`: `list` admin/jugador, `create`/`new` sobre existentes, `area`/`delete`/`end`/`settime` sobre `Ghost`, no en ejecución, `startingtime 45` y listado `45s`, `factionpoints 30` con broadcast, número inválido, `tp Alpha` + `where` al centro, `loot Alpha` + `openinv` para ambos, `start Alpha`/`Beta` con límite máximo y orden de comprobaciones, `settime 30`/inválido, `stop Beta`, `stopall` y repetido, `start`/`stop Alpha`, `delete Beta` con estado de `loot.json`, `list` restante, archivo antes de `stop` sin cambios, `stop`/`restart` con Alpha modificada persistida, borrado final y reinicio vacío. |
| `koth-capping-knock-and-win` | Capping, knock, victoria, recompensa de cartel y ciclo posterior | Admin (op), Player (no op); fixture Alpha/Beta con intervalos de mensajes 0 y anti-spam 0: `start Alpha 60`, teletransporte de Player dentro (mensajes de inicio de cap), fuera (`KNOCKED`), dentro de nuevo, `end` + `COLLECT` capturando `ENDED` y líneas de `CAPPED_NO_FACTION` con uptime normalizado, inventario de Player con `SIGN` `KoTH Cap Sign`, `stop` no en ejecución, salida de Player, `start Alpha 5`, `stop Alpha`, `stopall` vacío y snapshot de `koths.json` tras `stop`. |
| `koth-capped-sign-blocks` | Detección, cambio y rotura de carteles de cap | Admin (op), Player (no op); `setblock SIGN_POST`, `rbh sign` con línea `§ecapped by` en cartel nuevo (no cancela) y en cartel existente (cancela y conserva líneas), `rbh break` cancela/rompe el cartel coincidente y deja `AIR`, cartel con línea no coincidente no se cancela y se rompe normalmente. |

Notas de la suite `koth`:

- **Arnés y motor**: no se añadieron comandos nuevos al arnés; se reutilizan `rbh sign`, `rbh signlines`, `rbh break`, `rbh setblock`, `rbh openinv`, `rbh inventory`, `rbh tp` y `rbh where`. `engine.js` añade `state` con `kind: "koth"` y `summarizeKothJson` (entradas ordenadas por nombre con `name`, `factionId`, `captime`, `factionPoints` y `cuboid`); `lib/normalize.js` añade `KOTH_CAPPED_UPTIME`, restringido a líneas de bloque con valor de duración (`* <uptime>`).
- **Fixture de facciones y loot**: las facciones `KothFaction` con UUID fijos permiten que `KothData.getFaction()` resuelva al cargar; `loot.json` aporta entradas `Alpha`/`Beta` vacías para que `LootTypeAdapter` enlace `KothData.loot` sin NPE al cap; el loot por defecto de `LootService` se crea al arrancar y se persiste en el borrado de loot.
- **Tiempo y orden**: los intervalos de capping y de nadie capturando se ponen a 0 en los escenarios de runtime/capping para evitar mensajes periódicos variables; en `koth-capping-knock-and-win` el mensaje `ENDED` y la victoria se capturan en un único paso RCON con `quietMs` amplio, normalizando sólo el uptime. En el resto de escenarios el tiempo de `RunningKoth` no es visible en la traza.
- **Exclusiones**: creación completa mediante dos posiciones de selección, éxito de `/koth area` con claim, colocación de cartel con item meta real y recompensa de loot/facción con jugador en facción se cubren con unitarias y dobles de puertos; los escenarios reales cubren la entrega de cartel en inventario, cambio/rotura de carteles y el resto de flujos.
- **Dorados y resultados VPS (2026-12-25)**: 8/8 dorados generados con el JAR legado en `verification/scenarios/koth/golden/paper-1.8.8/` y `verification/scenarios/koth/golden/spigot-1.7.10/` (Paper 109,0 s, Spigot 114,0 s, total 223,0 s), con trazas idénticas entre servidores (`cross-server-diffs: []`). Control legado 8/8 PASS en 221,8 s (Paper 109,2 s, Spigot 112,6 s). Redbird con el JAR del corte de KoTH (`sha256 537d68941113264bacb63054fb3459bf1dbca79c52e9a79a9d66d6343f8e992c`): 8/8 PASS en 224,1 s (Paper 110,0 s, Spigot 114,1 s), sin diferencias frente a los dorados.
- **Estado de dorados**: 8 dorados versionados en `verification/scenarios/koth/golden/` (4 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite koth --list

node verification/scenarios/runner.js --suite koth \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --write-golden --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite koth \
  --plugin-jar /ruta/al/lazarus-refactorizado.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `conquest`

La suite `verification/scenarios/conquest/scenarios.js` contiene 4 escenarios centrados en `ConquestManager`, `RunningConquest`, `ConquestEventListener`, `games/conquest.json`, el comando `/conquest` y los carteles de cap, ejecutados con el mismo motor, fixture aislado y contrato diferencial. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0` y `DEATHBAN.ENABLED: false`; los escenarios con datos aportan `conquest.json` con cúbicos `RED` (`1100..1102`), `BLUE` (`1110..1112`), `GREEN` (`1120..1122`) y `YELLOW` (`1130..1132`), y una `PlayerFaction` `Team` con `players.json` que incluye a Player como líder para ejercitar capping y recompensas. El runner descubre la suite automáticamente y lee sus dorados por defecto en `verification/scenarios/conquest/golden/<servidor>/<escenario>.json`.

Alcance cubierto: uso de `/conquest` admin/jugador, subcomando desconocido, permisos/aliases (`tp`) y grants; `info` sin permiso y `NOT_SETUP`; `loot` de jugador/admin con apertura de `Conquest's loot`; `start`/`stop`/`NOT_RUNNING`/`NOT_SETUP`; `setcapzone` uso, zona inválida, inicio de selección, posiciones faltantes; `area` inicio de selección, posiciones faltantes; `teleport`/`tp` uso, zona inválida, zona no definida, centro con `rbh where`; respuestas RCON de uso/info/start/stop/teleport/setcapzone/setpoints; tabulación con/sin permisos, prefijos y orden; fixtures con `info` de localizaciones/captime/puntos, `setpoints` con facción inexistente/número inválido/clamp; `stop`/reinicio/`stop`; capping real de `Team` en `RED` con mensaje de inicio de capping, puntos por tick, `CONQUEST_CAPPED` con uptime normalizado, entrega de loot por defecto y cartel `Conquest Cap Sign`, parada automática, `start`/`stop` posteriores; detección/notificación de carteles `§dcapped by`, cancelación de `SignChangeEvent`, rotura con drop y bloque no coincidente; persistencia de `conquest.json` antes/después de `stop` y tras `restart`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `conquest-commands-permissions` | Comandos, permisos, consola, tabulación y persistencia vacía | Admin (op), Player (no op); sin fixture: usos, desconocido, denegaciones por permiso y alias `tp`, `info` y `start`/`stop`/`setpoints`/`setcapzone`/`teleport` en estados vacíos, `loot` + `openinv`, inicio de selección/posiciones faltantes de `setcapzone` y `area`, RCON de uso/unknown/info/start/stop/usage subcomandos, tabulación y grants sucesivos a Player, snapshots `conquest.json` vacío antes de `stop`, objeto con zonas nulas tras `stop`/`restart`, rejoin e `info` tras reinicio. |
| `conquest-runtime-info-and-persistence` | Info con fixture, teletransporte, inicio/stop, setpoints y persistencia | Admin (op), Player (no op), fixture `conquest.json` + `Team`: snapshots iniciales, `info` admin/jugador con localizaciones/30s/3 puntos, `tp red` + `where` al centro, salida de Admin, `start`, `start` repetido, `setpoints Team 2`/`999` (clamp a 2)/`abc`/`Ghost`/uso, `stop` y repetido, `loot Team`/`Conquest` + `openinv`, `stop`/`restart` con `conquest.json` persistido, `info` tras reinicio, `start`/`stop` y estado final. |
| `conquest-capping-win-and-sign` | Capping de facción, puntos, victoria, loot/cartel y parada automática | Admin (op), Player (no op), fixture con `Team`: `start`, `setpoints Team 2`, teletransporte de Player a `RED` (mensaje de inicio de capping), espera con captura de líneas `CONQUEST_CAPPED` y uptime normalizado, inventario con `COOKIE` de loot por defecto y `SIGN` `Conquest Cap Sign`, `stop` no en ejecución, salida de Player, `start`/`stop` posteriores y snapshot final. |
| `conquest-capped-sign-blocks` | Detección, cambio y rotura de carteles de Conquest | Admin (op), Player (no op); `setblock SIGN_POST`, `rbh sign` con línea `§dcapped by` nueva (no cancela) y existente (cancela), `rbh break` cancela/rompe el cartel coincidente y deja `AIR`, cartel no coincidente no cancela y se rompe. |

Notas de la suite `conquest`:

- **Arnés y motor**: no se añadieron comandos nuevos al arnés; se reutilizan `rbh sign`, `rbh signlines`, `rbh break`, `rbh setblock`, `rbh openinv`, `rbh inventory`, `rbh tp` y `rbh where`. `engine.js` añade `state` con `kind: "conquest"` y `summarizeConquestJson` (resumen de `cuboids` para `RED`/`BLUE`/`GREEN`/`YELLOW` con `null` o `worldName/minX/maxX/minY/maxY/minZ/maxZ`); `lib/normalize.js` reutiliza `KOTH_CAPPED_UPTIME` (líneas con bloque y duración), que también normaliza `<uptime>` en `CONQUEST_CAPPED` sin tocar la línea `* <faction>`.
- **Fixture de facción**: `Team` es una `PlayerFaction` con UUID fijo y `players.json` con el UUID offline de Player como `LEADER`; la facción sistema `Conquest` la crea `FactionsManager.setupInitialFactions()` y se usa para `setDeathban`/claim e info.
- **Tiempo y captura**: en `conquest-capping-win-and-sign` se fija `CAP_TIME: 1`, `POINTS_PER_CAP: 1`, `POINTS_TO_WIN: 3` y `setpoints Team 2` para que un tick de capping alcance la victoria; la salida `CONQUEST_CAPPED` se captura con un paso RCON `quietMs: 1800`/`maxSettleMs: 8000`, y `wait`/`inventory` posteriores confirman loot y cartel. En los escenarios sin capping los intervalos de tick no producen mensajes porque no hay jugadores en capzones.
- **Exclusiones**: la finalización de selecciones de `area`/`setcapzone` con dos posiciones, la penalización por muerte sobre puntos de facción, los listeners de creación/disbandición de facción y la colocación de cartel se cubren con unitarias y dobles de puertos; los escenarios reales cubren inicio de selección/posiciones faltantes, victoria, recompensas visibles, cambio/rotura de carteles y resto de flujos.
- **Resultados VPS y formato confirmado**: 8 dorados del legado generados sin diferencias entre servidores (Paper 79,8 s; Spigot 80,9 s; total 160,7 s; `cross-server-diffs: []`). Control del legado: 8/8 PASS (Paper 79,0 s; Spigot 81,3 s; total 160,3 s). Redbird: 8/8 PASS (Paper 79,0 s; Spigot 83,1 s; total 162,0 s). La captura de `CONQUEST_CAPPED` se fijó con `quietMs: 3000`/`maxSettleMs: 8000` en el teletransporte de `conquest-capping-win-and-sign` para absorber la fase de la tarea asíncrona de 20 ticks; un control legado previo con `quietMs: 1800` dio 7/8 y motivó la ventana ampliada. La línea de uptime se normaliza con `KOTH_CAPPED_UPTIME`; el resto de la salida de victoria se conserva.
- **Estado de dorados**: 8 dorados versionados en `verification/scenarios/conquest/golden/` (4 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite conquest --list

node verification/scenarios/runner.js --suite conquest \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite conquest \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `dragon`

La suite `verification/scenarios/dragon/scenarios.js` contiene 4 escenarios centrados en `EnderDragonManager`/`DragonService`, `EnderDragon_1_7`/`1_8`, `/dragon`, el spawn en `utilities.yml` y la muerte/recompensa del dragón. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0` y `DEATHBAN.ENABLED: false`. El fixture de spawn usa `utilities.yml` completo con `ENDER_DRAGON_SPAWN: "world|1100.5|10.0|1100.5|0.0|0.0"`; el escenario de spawn en el End usa coordenadas fijas `world_the_end 0 100 0` y el arnés activa vuelo para que la localización no varíe por la altura del spawn de la plantilla entre servidores. El arnés añade `rbh world <player> <world> [x y z]` (teletransporte de mundo con vuelo activado) y `rbh dragonhit <player> <amount>` (busca el `ENDER_DRAGON` vivo del mundo del atacante y golpea su parte de cabeza vía reflexión NMS con `DamageSource.playerAttack`). El runner descubre la suite automáticamente y lee dorados en `verification/scenarios/dragon/golden/<servidor>/<escenario>.json`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `dragon-commands-permissions` | Uso, alias, permisos, consola, tabulación y loot | Admin (op), Player (no op); sin fixture: usos de `/dragon` y `/enderdragon`, subcomando desconocido, `info` sin spawn, tabulación con/sin permisos y prefijos, denegaciones de los 6 subcomandos restringidos, `loot` para ambos con `openinv`, usos/estados `sethealth`/`setspawn`/`start`/`stop`/`tp` en Admin y consola RCON, grants sucesivos a Player y repetición de comandos/tabulación. |
| `dragon-info-start-stop-and-persistence` | Fixture de spawn, info, start/stop, sethealth, teleport y reinicio | Admin (op), Player (no op); fixture `utilities.yml` y config `HEALTH: 777`, `NAME: "&5&lTest Dragon"`: `info` de ambos, carga de chunk y salida de Admin, `start`, `start` repetido, `sethealth` sin args/abc/100/900/-5/consola 700, `/dragon tp`, `stop`/repetido, `start`/`stop` y `restart` con `info` persistido. |
| `dragon-kill-broadcast-loot-and-auto-stop` | Daño de jugador, muerte NMS, top damagers, loot y parada automática | Admin (op), Player (no op); fixture `utilities.yml`, config `HEALTH: 10`, `LOOT.DEFAULT_REWARD_AMOUNT: 1`: carga de chunk/salida de Admin, `start`, espera de entidad, `rbh dragonhit Player 1000` con captura del broadcast `ENDER_DRAGON_ENDED`, espera de recompensa, `inventory Player` con `COOKIE`, `stop` no en ejecución e `info` posterior. |
| `dragon-setspawn-end-and-persistence` | Setspawn real en el End y persistencia | Admin (op); `info` sin spawn, `rbh world Admin world_the_end 0 100 0`, `/dragon setspawn`, `info` con `0, 100, 0 (End)`, salida volando a `world_the_end 100 100 100`, `start` con `End 0, 0`, `stop`, `restart`, rejoin e `info` persistido. |

Notas de la suite `dragon`:

- **Arnés y motor**: no se añadieron estados nuevos al motor ni normalizadores; las salidas son deterministas con los fixtures y coordenadas fijas. `rbh world` activa vuelo (`setAllowFlight`/`setFlying`) para fijar la altura en el End.
- **Daño NMS**: `rbh dragonhit` obtiene el handle del jugador y del dragón, construye `DamageSource.playerAttack` y llama a `EntityEnderDragon.a(children[0], source, amount)` reflejando el nombre de paquete NMS de la superclase, de modo que funciona igual en `v1_7_R4` y `v1_8_R3`.
- **Resultados VPS y formato confirmado**: 8 dorados del legado generados sin diferencias entre servidores (Paper 71,4 s; Spigot 74,0 s; total 145,4 s; `cross-server-diffs: []`). El primer intento con spawn de End `0,0,0`/`0,50,0` mostró la única diferencia de altura de plantilla y se corrigió con coordenadas fijas y vuelo. Control del legado: 8/8 PASS (Paper 72,8 s; Spigot 74,2 s; total 147,0 s). Redbird: 8/8 PASS (Paper 73,4 s; Spigot 75,0 s; total 148,4 s). El broadcast de muerte, los top damagers, el loot por defecto y la parada automática se confirmaron en ambas versiones NMS `1.7.10` y `1.8.8`.
- **Estado de dorados**: 8 dorados versionados en `verification/scenarios/dragon/golden/` (4 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite dragon --list

node verification/scenarios/runner.js --suite dragon \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite dragon \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `leaderboard`

La suite `verification/scenarios/leaderboard/scenarios.js` contiene 3 escenarios centrados en `LeaderboardHandler`/`LeaderboardService`, los comandos `/leaderboard` y `top*`, `/f top`, las cachés `plugins/Lazarus/leaderboards/{players,factions}.json` y los eventos de perfil/hologramas. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0`, `DEATHBAN.ENABLED: false` y `KITMAP_MODE.ENABLED: false`; el escenario de fixture activa kitmap y aporta cachés con empates/valores negativos y dos `PlayerFaction` para `/f top`. El motor añade `state` con `kind: "leaderboard"` (`summarizeLeaderboardJson` resume `topKills`, `topDeaths`, `topBalance`, `topHighestKillstreak`, `topPoints` y `topKothsCapped` como `{key,name,value}` sin timestamp). El arnés no requiere cambios: `rbh holo update` sigue usando `updateCacheValue` declarado en `LeaderboardModule`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `leaderboard-commands-permissions` | Uso, alias, permisos, consola, tabulación y kitmap | Admin (op), Player (no op); sin fixture: denegaciones de los cinco comandos, usos/alias `/leaderboard`/`/lb`, tipo desconocido, listas vacías, `killstreak`/`topkillstreak` con kitmap desactivado, tabulación sin/con permiso, fallback de jugadores con argumentos extra en `leaderboard` y `topkills`, RCON de todos los comandos, grants sucesivos y repetición de comandos/tabulación. |
| `leaderboard-fixture-lists-faction-top-and-persistence` | Listas con fixture, empates, `/f top` y persistencia | Admin (op), Player (no op); fixture `players.json` (Alice, Bob/Carol empatados 50, Rich 250, Poor -5, Streaker 7), `factions.json` (FactionOne/FactionTwo empatadas 42) y `factions.json` de facciones: listas de jugador por comando y `top*`, `/f top points/kills/balance/koths/unknown/usage`, grants a Player, RCON, estados iniciales/tras stop/tras restart y listas tras reinicio. |
| `leaderboard-kill-events-holograms-and-persistence` | Eventos reales de kill/death/killstreak, hologramas y persistencia | Admin (op), Player (no op); config kitmap activo: creación de hologramas `playerKills`/`playerDeaths`, `dump` inicial, `rbh attack Admin Player` dos veces con `rbh respawn`, listas de kills/deaths/killstreak antes/después, `dump` de hologramas actualizado, snapshot de jugadores antes/después de stop y tras restart, listas persistidas. |

Notas de la suite `leaderboard`:

- **Estado y formato**: `plugins/Lazarus/leaderboards/*.json` se crea vacío al arrancar el módulo; el snapshot previo a `stop` en kill puede ser `null` (archivo de 0 bytes) y se versiona así. Los timestamps se excluyen del resumen para no fijar milisegundos de altas nuevas; los empates del fixture usan timestamps fijos.
- **Resultados VPS y formato confirmado**: 6 dorados del legado generados sin diferencias entre servidores (Paper 75,1 s; Spigot 78,0 s; total 153,1 s; `cross-server-diffs: []`). Control del legado: 6/6 PASS (Paper 74,6 s; Spigot 78,6 s; total 153,3 s). Redbird: 6/6 PASS (Paper 74,9 s; Spigot 79,2 s; total 154,1 s). El primer intento de dorados en Paper mostró la tabulación con fallback de Bukkit (`/lb kills ` y `/topkills ` devuelven jugadores online) y la actualización real de hologramas por eventos de kill; se añadieron pasos de tabulación de fallback y se regeneraron los dorados. La regresión de la suite `hologram` con el JAR de Redbird dio 14/14 PASS (Paper 109,9 s; Spigot 113,9 s; total 223,8 s).
- **Estado de dorados**: 6 dorados versionados en `verification/scenarios/leaderboard/golden/` (3 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite leaderboard --list

node verification/scenarios/runner.js --suite leaderboard \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite leaderboard \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `stats`

La suite `verification/scenarios/stats/scenarios.js` contiene 2 escenarios centrados en `StatsHandler`/`StatsService` y `/stats` (`ores`): apertura de inventarios propios y de objetivo, nombres/valores de `Userdata`, slots de minerales y cancelación de clics. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0` y `DEATHBAN.ENABLED: false`; el escenario de fixture aporta `Userdata` de Player (kills 7, deaths 3, balance 450) y sobrescribe `STATS_COMMAND.INVENTORY_NAME`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `stats-commands-permissions-and-inventory` | Permisos, alias, apertura propia/ajena, clics y tabulación | Admin (op), Player (no op); denegaciones de Player, `/stats` propio de Admin con `openinv`/clics en slots de kills/deaths/outside, `/stats Ghost extra`, `/stats Player extra`, `openinv` del inventario de Player, clic de Player sin estar viendo, tabulación, grant de `lazarus.stats`, estadísticas propias de Player, alias `/ores`, salida/reentrada y reapertura. |
| `stats-fixture-values-and-target-cache` | Valores de fixture, nombre customizable y caché por objetivo | Admin (op), Player (no op), Target (no op); fixture de perfil de Player y `STATS_COMMAND.INVENTORY_NAME`: `/stats Player` de Admin con `openinv` y clics en slots 12/14/33/44, `/stats` de Player, `/stats` de Target, `/stats Target` de Admin, salida de Target, `/stats Target` offline y reentrada con nueva apertura. |

Notas de la suite `stats`:

- **Arnés y motor**: no requiere cambios de motor ni del arnés; se reutilizan `rbh openinv`, `rbh click`, `rbh perm` y los comandos de chat existentes.
- **Resultados VPS y formato confirmado**: 4 dorados del legado generados sin diferencias entre servidores (Paper 33,2 s; Spigot 34,1 s; total 67,3 s; `cross-server-diffs: []`). El escenario de inventario mostró rarezas legadas: el clic de Admin en el inventario de Player no se cancela porque abrir el nuevo inventario dispara `InventoryCloseEvent` del anterior y saca a Admin de `viewingStats`; además las aperturas con `chat` normal no envían respuesta y se cambió a `silentChat`. Quedan cubiertos los valores por defecto, el fixture de `Userdata`, el nombre customizable y los slots. Control del legado: 4/4 PASS (Paper 33,2 s; Spigot 34,7 s; total 67,9 s). Redbird: 4/4 PASS (Paper 33,6 s; Spigot 34,9 s; total 68,5 s).
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/stats/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite stats --list

node verification/scenarios/runner.js --suite stats \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite stats \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `warps`

La suite `verification/scenarios/warps/scenarios.js` contiene 2 escenarios centrados en `WarpsHandler`/`WarpService`, los comandos `/warp`/`/warps`, `/setwarp` y `/deletewarp`/`/delwarp`, y la sección `WARPS` de `utilities.yml`. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0` y `DEATHBAN.ENABLED: false`; el segundo escenario aporta un `utilities.yml` con `Spawn`, `Arena` y `arena` duplicado case-insensitive.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `warps-commands-permissions-and-persistence` | Permisos, alias, consola, tabulación, CRUD, teletransporte y persistencia | Admin (op), Player (no op); denegaciones de Player, `/warp`/`/warps` vacío, warp inexistente, `setwarp` sin args/creación/duplicado case-insensitive, listado, `/warp arena`/`/warp FFA`, `rbh where`, borrado case-insensitive, tabulación de `/warp` y `/setwarp` con/sin permiso y con args extra, RCON de listado/inexistente/usos/borrado, grants a Player, creación/duplicado/teleporte de `Persist`, stop/restart, listado y teletransporte persistidos y borrado final. |
| `warps-fixture-load-duplicates-teleport-and-save` | Fixture `WARPS`, duplicado case-insensitive, coordenadas, sobreescritura y guardado | Admin (op); `utilities.yml` con `Spawn` (100.5,64,100.5), `Arena` (200.5,64,200.5, yaw 45) y `arena` (300.5): listado `Arena, Spawn`, `/warp ARENA` y `/warp spawn` con `rbh where` (el duplicado conserva la primera entrada), tabulación y prefijos, borrado y recreación de `Spawn` en 150,4,150, duplicado de `ARENA`, listado, teletransporte, stop/restart y comprobación de ambos warps persistidos con `rbh where`. |

Notas de la suite `warps`:

- **Arnés y motor**: sin cambios; se usan `rbh where`, `rbh tp`, `rbh perm` y chats existentes. La persistencia se comprueba mediante listados y teletransportes tras reiniciar, sin estado nuevo del motor.
- **Resultados VPS y formato confirmado**: 4 dorados del legado generados sin diferencias entre servidores (Paper 46,5 s; Spigot 48,2 s; total 94,7 s; `cross-server-diffs: []`). Se confirmaron el listado vacío sin prefijo, los mensajes con nombre crudo/capitalizado, el fallback de jugadores de `/setwarp` y el guardado de `WARPS` en `utilities.yml`. Control del legado: 4/4 PASS (Paper 46,7 s; Spigot 49,4 s; total 96,1 s). Redbird: 4/4 PASS (Paper 46,7 s; Spigot 49,8 s; total 96,5 s).
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/warps/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite warps --list

node verification/scenarios/runner.js --suite warps \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite warps \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `notes`

La suite `verification/scenarios/notes/scenarios.js` contiene 2 escenarios centrados en `NotesHandler`/`NotesService` y `/notes`: difusión de notas al entrar, permisos, formas de `check`/`add`/`remove`, RCON, tabulación, notas vacías y persistencia. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0` y `DEATHBAN.ENABLED: false`; el primer escenario aporta un `Userdata` de Player con notas `first note`/`second note`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `notes-commands-permissions-broadcasts-and-persistence` | Comandos, permisos, consola, notas y persistencia | Admin (op), Player (no op); fixture de Player con dos notas: difusión al entrar, usos/argumentos `check`/`add`/`remove` inválidos, offline, `add` con palabras extra y nota vacía, `remove` 0/3/negativo/segundo, chequeos sucesivos, permiso denegado a Player, tabulación antes/después de grant, RCON de uso/check/add/remove, `ADD`/`NOTES` mayúsculas, desconexión, stop/restart, reentrada con difusión de notas persistidas y borrado final. |
| `notes-empty-join-and-console-lifecycle` | Entrada sin notas, ciclo por consola y redifusión | Admin (op), Player (no op); sin fixture: entrada de Player sin notas (sin difusión de notas), `check` vacío, `notes add` por RCON, desconexión/reentrada con difusión de una nota, `notes remove` por RCON, check y reentrada sin notas otra vez. |

Notas de la suite `notes`:

- **Arnés y motor**: sin cambios; se usan chats, `rbh perm` y RCON existentes. La difusión al entrar se captura en los mensajes de Admin (op con `lazarus.staff`) y los comandos RCON ejercitan `add/check/remove`.
- **Resultados VPS y formato confirmado**: 4 dorados del legado generados sin diferencias entre servidores (Paper 42,1 s; Spigot 44,9 s; total 86,9 s; `cross-server-diffs: []`). Control del legado: 4/4 PASS (Paper 42,3 s; Spigot 43,6 s; total 85,8 s). Redbird: 4/4 PASS (Paper 41,9 s; Spigot 43,7 s; total 85,5 s).
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/notes/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite notes --list

node verification/scenarios/runner.js --suite notes \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite notes \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `freeze`

La suite `verification/scenarios/freeze/scenarios.js` contiene 2 escenarios centrados en `FreezeHandler`/`FreezeService`, los comandos `/freeze`/`/ss` y `/freezeall`/`/ssall`, los mensajes y las restricciones de congelado. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0`, `DEATHBAN.ENABLED: false` y `FREEZE.MESSAGE_INTERVAL: 3600` para que la tarea asíncrona de retardo 0 envíe una sola vez el mensaje de congelado durante el escenario.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `freeze-commands-permissions-messages-and-restrictions` | Comandos, permisos, mensajes, restricciones, bypass, consola y salida | Admin (op), Player (no op); denegaciones de `/freeze`, `/ss`, `/freezeall` y `/ssall`, uso, offline, tabulación con/sin permiso y con argumentos extra; `/ss Player` con difusión a staff y mensaje inicial de congelado; comandos deshabilitados `/f home`, `/F HoMe` y `/logout`; rotura/colocación/interacción/drop/click cancelados e inventario conservado; ataques con atacante y víctima congelados y mensajes a atacante; desbloqueo tras `/freeze`; grants de `lazarus.freeze` y `lazarus.freeze.bypass`, autoconngelado/autodescongelado, bloqueo de bypass a terceros, RCON `freeze`, salida estando congelado con aviso a staff, reentrada no congelada y rotura permitida. |
| `freezeall-lifecycle-staff-bypass-console-and-restart` | Ciclo de `/freezeall`, omisión de staff, entrada/salida, permisos, consola y reinicio | Admin (op), Player, Staff (con `lazarus.staff`), Late; denegaciones sin permiso, `/ssall extra` y `/freezeall`, difusión a todos, bloqueo de Player y omisión de Staff con rotura/colocación, `/freeze` ignorado durante `freezeAll`, entrada de Late congelado, salida de Late congelado con aviso a staff, reentrada congelada y descongelado general; grant de `lazarus.freezeall` a Player con `/freezeall` y `/ssall`, ciclo por RCON `freezeall`, congelado previo al `stop`/`restart` y comprobación de estado limpio tras reiniciar. |

Notas de la suite `freeze`:

- **Arnés y motor**: sin cambios; se usan `rbh perm`, `rbh setblock`/`break`/`place`/`interact`/`drop`/`click`/`attack`/`inventory`/`block`/`online` y chats existentes. La tarea asíncrona de retardo 0 entrega el mensaje inicial de congelado dentro de los pasos `quietChat`/`quietRcon`; con `FREEZE.MESSAGE_INTERVAL: 3600` no hay repeticiones durante el escenario.
- **Resultados VPS y formato confirmado**: 4 dorados del legado generados sin diferencias entre servidores (Paper 51,0 s; Spigot 52,2 s; total 103,2 s; `cross-server-diffs: []`). Se confirmaron los mensajes de staff con prefijo y los broadcasts `FREEZE_ALL`/`UNFREEZE_ALL` sin prefijo, el nombre `Rcon` de consola, la tabulación filtrada por permiso con jugadores visibles y las restricciones canceladas. Control del legado: 4/4 PASS (Paper 51,1 s; Spigot 52,1 s; total 103,2 s). Redbird: 4/4 PASS (Paper 51,2 s; Spigot 77,7 s; total 128,9 s).
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/freeze/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite freeze --list

node verification/scenarios/runner.js --suite freeze \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite freeze \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `staffchat`

La suite `verification/scenarios/staffchat/scenarios.js` contiene 2 escenarios centrados en `StaffChatHandler`/`StaffChatService`, `/staffchat`/`/sc`/`/staffc`/`/schat`, la difusión selectiva por `lazarus.staffchat` y la prioridad del listener frente a `/chat mute`. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0`, `DEATHBAN.ENABLED: false` y `CHAT_FORMAT.ENABLED: false` para observar el chat vanilla y la cancelación de staff chat sin la capa de formato.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `staffchat-commands-aliases-and-permission-flow` | Comandos, alias, permisos, mensajes directos, difusión y limpieza | Admin (op), Player, Staff; denegaciones sin permiso, RCON `staffchat`, grant a Staff, activación y mensaje de Admin, activación/desactivación de Staff, chat público, mensajes directos por `schat`/`staffc`/`sc`, grant a Player y recepción selectiva, activación de Player, revocación mientras está activo con mensaje público posterior, reactivación, tabulación con/sin permiso y con argumentos extra, desconexión/reconexión con verificación de estado limpio y reactivación final. |
| `staffchat-priority-mute-and-toggle-interaction` | Prioridad del listener frente a mute y estado tras revocación | Admin (op), Player, Staff; grants de `lazarus.staffchat`, mute por `/chat mute`, chat público muteado con aviso, activación de staff chat, mensajes staff mientras el chat está muteado (sin aviso de mute), revocación de permiso mientras está muteado y activo (elimina estado y cae en el aviso de mute), re-grant con estado ya limpio, desmuteo, mensaje público, reactivación, mensaje directo de Admin, desactivación y mensaje público final. |

Notas de la suite `staffchat`:

- **Arnés y motor**: sin cambios; se usan chats normales, `rbh perm`, `tab` y RCON existentes. El chat normal se observa con `CHAT_FORMAT.ENABLED: false` para que la cancelación de `StaffChatService` y el mute de `ChatControlHandler` sean deterministas entre servidores.
- **Resultados VPS y formato confirmado**: 4 dorados del legado generados sin diferencias entre servidores (Paper 34,4 s; Spigot 34,9 s; total 69,3 s; `cross-server-diffs: []`). Se confirmaron la difusión selectiva por `lazarus.staffchat`, el formato sin prefijo, los mensajes prefijados de activación/desactivación, la respuesta RCON vacía por `playerOnly`, la tabulación filtrada y la prioridad del listener frente a `/chat mute`. Control del legado: 4/4 PASS (Paper 59,7 s; Spigot 35,4 s; total 95,1 s). Redbird: 4/4 PASS (Paper 34,5 s; Spigot 35,6 s; total 70,1 s).
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/staffchat/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite staffchat --list

node verification/scenarios/runner.js --suite staffchat \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite staffchat \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `chatcontrol`

La suite `verification/scenarios/chatcontrol/scenarios.js` contiene 2 escenarios centrados en `ChatControlHandler`/`ChatControlService`, `/chat` y la interacción del listener con `ChatHandler`. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0`, `DEATHBAN.ENABLED: false` y `CHAT_FORMAT.ENABLED: true`; el segundo escenario sobrescribe `CHAT_FORMAT.ENABLED: false` y usa `chatDelayMs: 0`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `chatcontrol-commands-permissions-and-format-enabled` | Comandos, permisos, uso, delay, mute, foundore, clear y RCON con formato activo | Admin (op), Player, Staff; denegaciones sin permiso, todas las formas de usage, retardo inválido, grant a Staff, tabulación con/sin permiso, `/chat delay 0s` y `/chat delay 10 extra`, mensaje de chat que activa el cooldown con formato activo, mute y mensaje muteado, toggle foundore con mayúsculas y extra, unmute, reset de delay, grants de `lazarus.chatcontrol.clear.bypass`, `/chat clear` sin nuevas líneas, usage/mute/unmute/delay inválido por RCON. |
| `chatcontrol-mute-delay-and-bypass-without-format` | Mute, bypass de mute, activación/reset de delay sin formato | Admin (op), Player, Staff; grant a Staff, mute con aviso al jugador sin difusión, grant/revoke de `lazarus.chatcontrol.mute.bypass` con mensaje público permitido, unmute, chat público, `/chat delay 10` con activación de cooldown en el primer mensaje, `/chat delay 0` y mensaje público posterior con el cooldown aún vivo pero ignorado por `delay == 0`. |

Notas de la suite `chatcontrol`:

- **Arnés y motor**: sin cambios; se usan chats normales, `rbh perm`, `tab` y RCON existentes. El escenario con formato activo conserva el formato por defecto de `ChatHandler`; el segundo desactiva el formato para observar la cancelación vanilla del mute y el cooldown sin mensajes dinámicos. La suite evita el aviso de cooldown activo (`<seconds>` decimal dependiente del reloj real), cubierto por unitarias con doble de cooldown.
- **Resultados VPS y formato confirmado**: 4 dorados del legado generados sin diferencias entre servidores (Paper 28,8 s; Spigot 30,1 s; total 58,9 s; `cross-server-diffs: []`). Se confirmaron las formas de usage, la tabulación filtrada, `delay 0s`/`delay 10` con duración formateada, la activación de cooldown sin aviso dinámico, mute/mute bypass, la interacción con `ChatHandler` con y sin formato, toggle foundore, clear con bypass y RCON. Control del legado: 4/4 PASS (Paper 29,2 s; Spigot 29,9 s; total 59,0 s). Redbird: 4/4 PASS (Paper 29,9 s; Spigot 30,6 s; total 60,5 s).
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/chatcontrol/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite chatcontrol --list

node verification/scenarios/runner.js --suite chatcontrol \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite chatcontrol \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `blockedcommands`

La suite `verification/scenarios/blockedcommands/scenarios.js` contiene 2 escenarios centrados en `BlockedCommandsHandler`/`BlockedCommandsService` y las reglas de bloqueo de comandos. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0` y `DEATHBAN.ENABLED: false`; el segundo escenario sobrescribe `BLOCKED_COMMANDS.DISABLE_COLON: false`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `blockedcommands-default-colon-and-permissions` | Lista por defecto, colon, comandos permitidos y bypass | Admin (op), Player; bloqueo de `/op`, `/OP extra`, `/reload`, `/rl`, `/restart`, `/plugins`, `/pl` e `/icanhasbukkit`, `/chat` permitido hasta el comando, bloqueo de colon en `/minecraft:op`, `/lazarus:chat` y `/:weird`, despacho de `/lazarus:chat` por Admin con bypass, grant/revoke de `lazarus.blockedcommands.bypass` a Player con despacho namespaced y nuevo bloqueo de colon al revocar. |
| `blockedcommands-colon-disabled-config` | Colón desactivado con namespace y lista aún activa | Admin (op), Player; `BLOCKED_COMMANDS.DISABLE_COLON: false`: `/lazarus:chat` y `/lazarus:freeze` de Player llegan al despacho y responden permiso, `/op` y `/OP extra` siguen bloqueados, `/chat` permitido y `/lazarus:freeze` de Admin muestra la usage. |

Notas de la suite `blockedcommands`:

- **Arnés y motor**: sin cambios; se usan chats con comandos, `rbh perm` y RCON existentes. No requiere estado nuevo del motor ni archivos fixture.
- **Resultados VPS y formato confirmado**: 4 dorados del legado generados sin diferencias entre servidores (Paper 21,7 s; Spigot 22,1 s; total 43,8 s; `cross-server-diffs: []`). Se confirmaron los mensajes de lista por defecto, el bloqueo de colon en tokens con `:`, la excepción por bypass, el despacho con namespace y el comportamiento con `DISABLE_COLON: false`. Control del legado: 4/4 PASS (Paper 21,2 s; Spigot 22,6 s; total 43,8 s). Redbird: 4/4 PASS (Paper 21,7 s; Spigot 22,3 s; total 44,0 s).
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/blockedcommands/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite blockedcommands --list

node verification/scenarios/runner.js --suite blockedcommands \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite blockedcommands \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `filter`

La suite `verification/scenarios/filter/scenarios.js` contiene 2 escenarios centrados en `FilterHandler`/`FilterService` y `/filter`. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0` y `DEATHBAN.ENABLED: false`; el segundo escenario usa `chatDelayMs: 700` para evitar el límite de spam de comandos seguidos del bot.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `filter-commands-permissions-usage-and-tab` | Permisos, formas de usage, tabulación, toggle/clear y flujo de comandos | Admin (op), Player, Staff; denegaciones sin permiso, RCON `filter list` (cast `playerOnly`), todas las formas de usage, ítem inválido, listado vacío, grant a Player, tabulación con/sin permiso, toggle off/on, clear, add `IronOre`, add `stone extra`, listado de dos, remove `STONE extra`, listado de uno y remove final. |
| `filter-item-resolution-list-formatting-and-duplicates` | Resolución de nombres/ids, duplicados, formato de listado, borrado y toggle | Admin (op), Player con `lazarus.filter`; resolución por nombre de `items.yml` (`IronOre`, `OrangeWool`, `InkSack`), enum (`IRON_ORE`), minúsculas (`wool`), id/data (`35:1`, `351:4`), duplicados por tipo, formato `Iron ore, Wool, Ink sack`, entradas inválidas (`invalid`, `35:abc`, `9999`), remove por nombre/enum, lista vacía, clear, remove posterior, borrado inválido y toggle off/on con lista vacía. |

Notas de la suite `filter`:

- **Arnés y motor**: sin cambios; se usan chats con comandos, `rbh perm`, `tab` y RCON existentes. El listener de recogida no se ejercita en escenarios reales porque el arnés no tiene acción de pickup; se cubre en unitarias con `PlayerPickupItemEvent` e `Item` simulados.
- **Resultados VPS y formato confirmado**: 4 dorados del legado generados sin diferencias entre servidores (Paper 45,1 s; Spigot 72,0 s; total 117,1 s; `cross-server-diffs: []`). Se confirmaron las formas de usage, la tabulación filtrada, RCON `playerOnly` vacío, la resolución de nombres de `items.yml`/enum/id, duplicados por tipo, listado con orden y capitalización legada, toggle, clear y argumentos extra. Control del legado: 4/4 PASS (Paper 45,1 s; Spigot 46,0 s; total 91,1 s). Redbird: 4/4 PASS (Paper 70,4 s; Spigot 46,8 s; total 117,2 s).
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/filter/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite filter --list

node verification/scenarios/runner.js --suite filter \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite filter \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `messaging`

La suite `verification/scenarios/messaging/scenarios.js` contiene 2 escenarios centrados en `MessagingHandler`/`MessagingService`, `/message`/`/msg`/`/m`/`/tell`, `/reply`/`/r`, `/socialspy`/`/chatspy` y `/togglemessages`/`/togglemsg`/`/tmsg`/`/togglepm`/`/tpm` y `/togglesounds`/`/tsounds`. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0`, `DEATHBAN.ENABLED: false` y `chatDelayMs: 500`; el segundo escenario aporta un `Userdata` de `Ignorer` con `settings: "11111111"` e `ignoring` con el UUID de Player.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `messaging-commands-replies-socialspy-and-toggles` | Comandos, alias, replies, social spy, toggles y persistencia | Admin (op), Player, Target; usage vacío/una arg, offline, aliases `msg`/`m`/`tell`, reply y `r`, usage de reply, social spy denegado y alternado, spy con mensaje de emisor y de reply, grant de `lazarus.socialspy` y spy consigo mismo, todos los alias de toggles de mensajes, bloqueo de mensajes con aviso, toggles de sonidos, perfil `10011111` tras desconectar y persistencia al reconectar con desbloqueo. |
| `messaging-ignoring-vanish-and-quit-cleanup` | Ignorados, vanish y limpieza al salir | Admin (op), Player, Target, Ignorer; vanish de Admin con bloqueo a no-staff y permiso posterior de Player, mensajes en ambos sentidos, `/reply nobody` que conserva respuesta previa a Admin, mensaje a Ignorer ignorado sin recepción ni reply nueva, ignorar respuesta de vuelta, social spy y recepción en Target, salida/reentrada de Target sin spy ni reply previa, reply de Player conservada, mensaje nuevo y reply a Target offline con `NOBODY`. |

Notas de la suite `messaging`:

- **Arnés y motor**: sin cambios; se usan chats con comandos, `rbh perm`, `state profile` y RCON existentes. El caso `/reply` sin respuesta previa (`replies.get` null) difiere entre Spigot 1.7.10 (NPE interna) y Paper 1.8.8 (`NOBODY`) en el propio legado; se excluye de los dorados para mantener `cross-server-diffs: []` y se cubre en unitarias con servidor simulado.
- **Resultados VPS y formato confirmado**: 4 dorados del legado generados sin diferencias entre servidores (Paper 54,3 s; Spigot 56,0 s; total 110,3 s; `cross-server-diffs: []`). Se confirmaron los formatos sin prefijo, alias, reply, social spy, toggles y persistencia de settings (`10011111`), fixture de ignorados, vanish con y sin `lazarus.staff`, limpieza de social spy al salir/reconectar y `NOBODY` al responder a objetivo offline. Control del legado: 4/4 PASS (Paper 54,0 s; Spigot 55,4 s; total 109,4 s). Redbird: 4/4 PASS (Paper 54,6 s; Spigot 55,0 s; total 109,6 s).
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/messaging/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite messaging --list

node verification/scenarios/runner.js --suite messaging \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite messaging \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `settings`

La suite `verification/scenarios/settings/scenarios.js` contiene 2 escenarios centrados en `SettingsHandler`/`SettingsService`, `/settings` y las toggles de ajustes. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0` y `DEATHBAN.ENABLED: false`; el segundo escenario sobrescribe `PLAYER_SETTINGS.INVENTORY_NAME: "&bCustom settings"` y `PLAYER_SETTINGS.INVENTORY_SIZE: 54`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `settings-commands-inventory-and-clicks` | Comando `/settings`, inventario, clics y toggles desde GUI | Admin (op), Player; denegación sin permiso, RCON `settings`, apertura de `/settings extra`, `openinv` con los ocho ítems por defecto, click outside y slot vacío, clics en messages (off/on), deathmessages, cobble, lightning y scoreboard con mensajes de toggle, y `openinv` posterior. |
| `settings-toggle-commands-aliases-and-persistence` | Toggles, alias, permisos, tabulación, configuración personalizada y persistencia | Admin (op), Player; denegación de `togglecobble`, tabulación con/sin permiso de `togglechat`, `togglecobble` y `settings`, grant de `lazarus.cobble`, tres alias por toggle con extra en algunos, perfil `01100000` tras salir, reconexión con re-grant de cobble y toggles a ON, apertura de `/settings` con nombre `&bCustom settings` y tamaño 54 verificados por `openinv`. |

Notas de la suite `settings`:

- **Arnés y motor**: sin cambios; se usan chats con comandos, `rbh perm`, `rbh openinv`, `rbh click`, `state profile`, `tab` y RCON existentes. El lore de los ítems no se imprime en `openinv` (sólo tipo, datos, cantidad y nombre); los clics reales sí ejercitan `InventoryClickEvent`, `player.chat(command)` y la reconstrucción del ítem.
- **Resultados VPS y formato confirmado**: 4 dorados del legado generados sin diferencias entre servidores (Paper 35,3 s; Spigot 36,2 s; total 71,5 s; `cross-server-diffs: []`). Se confirmaron los nombres/materiales/slots del inventario por defecto, clics con `player.chat(command)` y cancelación, outside y slot vacío, toggles y aliases, tabulación, perfil `01100000`, persistencia con re-grant de cobble y configuración personalizada de nombre/tamaño. Control del legado: 4/4 PASS (Paper 35,3 s; Spigot 36,2 s; total 71,5 s). Redbird: 4/4 PASS (Paper 35,9 s; Spigot 37,1 s; total 73,0 s).
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/settings/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite settings --list

node verification/scenarios/runner.js --suite settings \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite settings \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `foundore`

La suite `verification/scenarios/foundore/scenarios.js` contiene 2 escenarios centrados en `FoundOreHandler`/`FoundOreService`, el conteo DFS de diamantes, receptores, toggles, colocación, creatividad, orden con Freeze y configuración. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0` y `DEATHBAN.ENABLED: false`; el segundo escenario sobrescribe `FOUND_ORE.ENABLED: false`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `foundore-messages-count-settings-and-place` | Conteo, receptores, toggles, colocación, creativo, orden con Freeze | Admin (op), Player; grant `lazarus.foundore.receive`, clúster de 3 diamantes con mensaje `[3]` a ambos, Player `/togglefoundore` off y clúster `[2]` suprimido para Player, on y clúster visible, Player off rompiendo como breaker (recibe igualmente `[2]`), `/chat toggle foundore` off/on con diamante aislado `[1]`, diamante colocado (`rbh place`) y roto (mensaje `[1]` por pérdida de metadata con `setType`), `/gamemode 1` con omisión creativa, `/gamemode 0`, `/freeze Player` y rotura de clúster por jugador congelado (FoundOre emite `[2]` y Freeze cancela `cancelled=true`), unfreeze. |
| `foundore-disabled-config` | Configuración deshabilitada | Admin (op), Player; `FOUND_ORE.ENABLED: false`: clúster roto y diamante colocado/roto sin mensajes de found ore. |

Notas de la suite `foundore`:

- **Arnés y motor**: sin cambios; se usan `rbh setblock`/`break`/`place`, `rbh perm`, chats, Freeze y `/gamemode` existentes. El dorado confirmó que `rbh place` marca en `BlockPlaceEvent` pero `setType` posterior elimina la metadata, de modo que romper ese diamante emite `[1]`; el salto por metadata marcada se cubre en unitarias y con los vecinos marcados por el DFS. La rotura con jugador congelado fija el orden `FoundOre -> Freeze`.
- **Resultados VPS y formato confirmado**: 4 dorados del legado generados sin diferencias entre servidores (Paper 26,0 s; Spigot 27,2 s; total 53,3 s; `cross-server-diffs: []`). Se confirmaron conteos `[3]`, `[2]` y `[1]`, supresión por `foundOre`, excepción del rompedor, gating de ChatControl, colocación con pérdida de metadata tras `setType`, omisión creativa, orden `FoundOre -> Freeze` con jugador congelado (`cancelled=true` y mensaje `[2]`) y configuración deshabilitada. Control del legado: 4/4 PASS (Paper 26,5 s; Spigot 27,0 s; total 53,5 s). Redbird: 4/4 PASS (Paper 26,7 s; Spigot 52,8 s; total 79,4 s).
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/foundore/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite foundore --list

node verification/scenarios/runner.js --suite foundore \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite foundore \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `bottle`

La suite `verification/scenarios/bottle/scenarios.js` contiene 2 escenarios centrados en `BottleHandler`/`BottleService`, `/bottle`, `/fillbottle` y la integración de llenado con el `InventoryHandler` legado. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0` y `DEATHBAN.ENABLED: false`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `bottle-commands-permissions-and-interact` | Comandos, permisos, tabulación, creación, interacción y muerte | Admin (op), Player; denegaciones, tabulación con/sin permiso, RCON `bottle`, usage, número inválido, nivel 0/insuficiente, `/experience add`, `/bottle 4` y `/bottle 6` silenciosos, inventario con dos botellas, `rbh hold`/`rbh interact` consumiendo la botella de 4 niveles (`cancelled=true`), inventario restante, `/bottle 5` fallido y `/bottle 4` exitoso, `/fillbottle` sin cristal, `/experience add 7`, `rbh kill`/`rbh respawn` y `/bottle 1` fallido. |
| `fillbottle-chest-variants-and-permissions` | Llenado de cofre, permisos y variantes de mano | Admin (op), Player; grant de `lazarus.fillbottle` a Player, tabulación, sin botella de cristal, objetivo no cofre, cofre colocado y `rbh tp`/`rbh lookat`, llenado de 2 y 25 huecos, cofre lleno, limpieza y piedra en mano. |

Notas de la suite `bottle`:

- **Arnés y motor**: sin cambios; se usan chats, `rbh give`/`inventory`/`hold`/`interact`/`clear`/`place`/`tp`/`lookat`/`kill`/`respawn`, `tab` y RCON existentes. `/bottle` exitoso no envía chat y se ejecuta con `silentChat`; el drop físico de muerte no se inspecciona, se verifica el reinicio de nivel con `/bottle` posterior. `/fillbottle` delega todavía en el `InventoryHandler` legado.
- **Resultados VPS y formato confirmado**: 4 dorados del legado generados sin diferencias entre servidores (Paper 28,8 s; Spigot 29,3 s; total 58,1 s; `cross-server-diffs: []`). Se confirmaron usage, número inválido, nivel 0/insuficiente, creación silenciosa, inventario con dos botellas, consumo en interacción devolviendo niveles, llenado de cofre 2/25, cofre lleno, permisos y tabulación. Control del legado: 4/4 PASS (Paper 29,0 s; Spigot 29,8 s; total 58,8 s). Redbird: 4/4 PASS (Paper 54,5 s; Spigot 29,8 s; total 84,3 s).
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/bottle/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite bottle --list

node verification/scenarios/runner.js --suite bottle \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite bottle \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `inventory`

La suite `verification/scenarios/inventory/scenarios.js` contiene 2 escenarios centrados en `InventoryHandler`/`InventoryService`, `/invsee`, `/fillbottle` (a través del puerto de Bottle) y el manejo de `cobble`. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0` y `DEATHBAN.ENABLED: false`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `inventory-invsee-permissions-and-clicks` | Comando `/invsee`, permisos, tabulación, inventario y clics | Admin (op), Player; denegación sin permiso, tabulación con/sin permiso, RCON `invsee`, grant de `lazarus.invsee`, usage, offline, tres diamantes en Admin, `/invsee Admin extra` silencioso, `openinv` de Player con `container.inventory` y diamantes, clic cancelado sin `lazarus.invsee.edit`, grant de edición y clic permitido, clic outside de Admin. |
| `inventory-cobble-and-fillbottle-integration` | Integración de `/fillbottle` y rotura con cobble | Admin (op), Player; `/fillbottle` sin cristal, cofre colocado con `rbh tp`/`lookat`, llenado de 2 a través del puerto de Bottle, `/togglecobble` off con rotura de `STONE` y `COBBLESTONE` (`cancelled=true after=AIR`), consulta `rbh block` AIR, toggle on con rotura normal (`cancelled=false`), toggle off + creativo (omisión, `cancelled=false`), vuelta a supervivencia con `cancelled=true`, toggle final on. |

Notas de la suite `inventory`:

- **Arnés y motor**: sin cambios; se usan chats, `silentChat`, `rbh give`/`openinv`/`click`/`block`/`setblock`/`break`/`place`/`tp`/`lookat`, `tab` y RCON existentes. La recogida de cobblestone no se ejercita en escenarios reales (el arnés no tiene acción de pickup); se cubre en unitarias con `PlayerPickupItemEvent` simulado.
- **Resultados VPS y formato confirmado**: 4 dorados del legado generados sin diferencias entre servidores (Paper 25,2 s; Spigot 26,7 s; total 51,9 s; `cross-server-diffs: []`). Se confirmaron `/invsee` con usage/offline/apertura silenciosa, `container.inventory` de 36 slots, cancelación de clic sin `lazarus.invsee.edit` y permiso de edición; `/fillbottle` a través del puerto de Bottle; y rotura de `STONE`/`COBBLESTONE` con `cobble` apagado (`cancelled=true after=AIR`), encendido y creativo. El primer control Redbird detectó y corrigió el orden de validación de `/invsee` antes del cast (`8cbeaea`). Control del legado: 4/4 PASS (Paper 25,1 s; Spigot 26,3 s; total 51,4 s). Redbird: 4/4 PASS (Paper 25,8 s; Spigot 26,1 s; total 51,9 s).
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/inventory/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite inventory --list

node verification/scenarios/runner.js --suite inventory \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite inventory \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `border`

La suite `verification/scenarios/border/scenarios.js` contiene 2 escenarios centrados en `BorderHandler`/`BorderService`, bloqueos de bloque y teletransporte respecto al borde. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0`, `DEATHBAN.ENABLED: false`, `BORDER_SIZE.OVERWORLD: 500` y `WARZONE_RADIUS.OVERWORLD: 8`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `border-inside-outside-place-break-and-teleport` | Colocación, rotura y teletransporte dentro/fuera del borde | Admin (op), Player; `rbh tp` y `where` dentro, `place`/`break` permitidos en 10,70,10, `place` y `break` denegados fuera con mensajes, `rbh block` confirma bloque intacto, teletransporte interior->exterior cancelado con `where` sin cambios, colocación en el límite 500 permitida, teletransportes interiores y al límite 499. |
| `border-boundary-blocks-and-teleports` | Límite 500/501, ambos jugadores y teletransportes en el borde | Admin (op), Player; teletransporte interior, `place`/`break` en 500 permitidos, `place`/`break` en 501 denegados con mensajes a Admin, `place` fuera denegado a Player, teletransporte a 500,70,500 permitido, teletransporte a 501,70,501 cancelado con `where` en 500,5, teletransporte de Player al interior y `place`/`break` interiores permitidos. |

Notas de la suite `border`:

- **Arnés y motor**: sin cambios; se usan chats con comandos, `rbh tp`/`where`/`place`/`break`/`setblock`/`block` y RCON existentes. `WARZONE_RADIUS.OVERWORLD: 8` evita que la protección de Warzone cancele las pruebas interiores; el borde pequeño con spawn fuera se evitó en dorados por diferencias de ajuste entre Paper y Spigot en el propio legado (cubierto en unitarias).
- **Resultados VPS y formato confirmado**: 4 dorados del legado generados sin diferencias entre servidores (Paper 21,3 s; Spigot 21,6 s; total 43,0 s; `cross-server-diffs: []`). Se confirmaron bloqueos de colocación/rotura dentro, en el límite y fuera con mensajes, bloques intactos, teletransportes interior->exterior cancelados con `where` sin cambios, límite 500 permitido, 501 denegado para Admin/Player y spawn sin eventos de movimiento. Control del legado: 4/4 PASS (Paper 21,1 s; Spigot 22,0 s; total 43,1 s). Redbird: 4/4 PASS (Paper 21,1 s; Spigot 21,5 s; total 42,7 s).
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/border/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite border --list

node verification/scenarios/runner.js --suite border \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite border \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `logout`

La suite `verification/scenarios/logout/scenarios.js` contiene 2 escenarios centrados en `LogoutHandler`/`LogoutService` y `/logout`. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0` y `DEATHBAN.ENABLED: false`; cada escenario fija su `LOGOUT_DELAY` (2 s para probar la expulsión y 10 s para las cancelaciones).

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `logout-command-permissions-tab-and-expiry` | Permisos, tabulación, mensajes y expulsión diferida de `/logout` | Admin (op), Player; denegación sin permiso, tabulación vacía sin permiso, tabulación de Admin y de Player tras grant de `lazarus.logout`, prefijos y argumento extra, mensaje de inicio con 2 segundos, aviso de tarea ya activa, `await-kick` del jugador con motivo `You have been safely logged out.`, `rbh where` confirma offline, inicio y expulsión de Admin, `rbh where` de Admin offline. |
| `logout-cancellations-by-teleport-and-quit` | Cancelación por movimiento/teletransporte y salida | Admin (op), Player con grant; teletransporte a 100,70,100, `/logout`, teletransporte al mismo bloque (sin cancelar), segundo `/logout` (ya activa), teletransporte a 100,70,101 que cancela con mensaje de movimiento, reinicio tras cancelar, desconexión con logout activo (cancela el temporizador en silencio), reentrada y nuevo grant, `/logout` reinicia (prueba cancelación al salir), segundo teletransporte a otro bloque que cancela de nuevo y reinicio final con 10 s. |

Notas de la suite `logout`:

- **Arnés y motor**: sin cambios; se usan chats con comandos, `rbh perm`, `rbh tp`, `rbh where`, `tab` y `await-kick` existentes. El bot no simula movimiento real; el mismo camino `checkPlayerMove` se ejercita con `rbh tp`. El cast de RCON y el daño se cubren en unitarias.
- **Resultados VPS y formato confirmado**: pendiente de la pasada en curso.
- **Estado de dorados**: pendiente de cierre en la VPS. Comandos:

```bash
node verification/scenarios/runner.js --suite logout --list

node verification/scenarios/runner.js --suite logout \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite logout \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `disabledblocks`

La suite `verification/scenarios/disabledblocks/scenarios.js` contiene 2 escenarios centrados en `DisabledBlocksHandler`/`DisabledBlocksService`, el bloqueo de colocación de `COMMAND` (configuración por defecto `DISABLED_BLOCK_PLACEMENT: ["137:0"]`) y el bypass de operador. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0` y `DEATHBAN.ENABLED: false`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `disabledblocks-denial-allow-and-break` | Denegación, materiales permitidos, bypass de op, reemplazo fallido y rotura | Admin (op), Player (no op); `rbh place ... placed` de `COMMAND` por Player cancelado con mensaje y bloque `AIR`, `STONE` permitido, `COMMAND` por Admin permitido, consulta `rbh block` `COMMAND`, reemplazo de `STONE` por `COMMAND` como Player cancelado con `STONE` preservado, rotura de `COMMAND` por Player permitida con bloque a `AIR`. |
| `disabledblocks-creative-and-op-matrix` | Creativo y supervivencia para no operador, operador y materiales no deshabilitados | Admin (op), Player (no op); `/gamemode 1 Player` con mensajes a ambos, `COMMAND` denegado en creativo y `BEDROCK` permitido, `/gamemode 0 Player`, `COMMAND` denegado en supervivencia, `STONE` permitido, `COMMAND` y `BEDROCK` permitidos para Admin. |

Notas de la suite `disabledblocks`:

- **Arnés y motor**: se añade el séptimo argumento opcional `placed` a `rbh place`; sin él el comando mantiene el comportamiento previo. El modo `placed` fija el bloque al material antes del `BlockPlaceEvent`, conserva el estado reemplazado y revierte si se cancela, reproduciendo el servidor real. Se reutilizan `rbh block`, `rbh break` y `/gamemode`.
- **Resultados VPS y formato confirmado**: pendiente de la pasada en curso.
- **Estado de dorados**: pendiente de cierre en la VPS. Comandos:

```bash
node verification/scenarios/runner.js --suite disabledblocks --list

node verification/scenarios/runner.js --suite disabledblocks \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite disabledblocks \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `disenchant`

La suite `verification/scenarios/disenchant/scenarios.js` contiene 2 escenarios centrados en `DisenchantHandler`/`DisenchantService`, el clic izquierdo con libro encantado sobre mesa de encantamiento y sus guardas. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0` y `DEATHBAN.ENABLED: false`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `disenchant-converts-book-and-handles-plain-book` | Conversión de libro encantado y segundo clic con libro plano | Admin (op), Player; `rbh setblock` de `ENCHANTMENT_TABLE`, `rbh give`/`hold`/`inventory` antes con `ENCHANTED_BOOK`, `rbh interact ... left` que cancela con mensaje `Removed all enchantments from this book.`, inventario después con `BOOK`, segundo `interact ... left` con el libro plano que no cancela ni avisa, `hold` confirma `BOOK`. |
| `disenchant-guards-creative-action-item-and-block` | Guardas de creativo, clic derecho, ítem y bloque | Admin (op), Player; `/gamemode 1 Player`, libro encantado en mesa no convierte en creativo; vuelta a supervivencia, clic derecho ignorado; `STONE` en mesa ignorada; libro encantado sobre `STONE` ignorado; éxito en mesa con mensaje y `BOOK`; mano vacía en mesa ignorada. |

Notas de la suite `disenchant`:

- **Arnés y motor**: se añade el sexto argumento opcional `left` a `rbh interact`; sin él mantiene `RIGHT_CLICK_BLOCK`. Se reutilizan `rbh setblock`, `give`, `hold`, `clear`, `inventory`, `interact` y `/gamemode`.
- **Resultados VPS y formato confirmado**: pendiente de la pasada en curso.
- **Estado de dorados**: pendiente de cierre en la VPS. Comandos:

```bash
node verification/scenarios/runner.js --suite disenchant --list

node verification/scenarios/runner.js --suite disenchant \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite disenchant \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `expamplifier`

La suite `verification/scenarios/expamplifier/scenarios.js` contiene 2 escenarios centrados en `ExpAmplifierHandler`/`ExpAmplifierService` y el multiplicador de experiencia al romper bloques con fortuna. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0` y `DEATHBAN.ENABLED: false`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `expamplifier-fortune-break-multiplier` | Fortuna con `FORTUNE: 3`, sin encantamiento y sólo looting | Admin (op), Player con `lazarus.enchant`; pico de diamante con `/enchant fortune 2`, `rbh breakexp ... 5` deja `expToDrop=30` y bloque `AIR`; pico sin encantamiento deja `7`; pico con `/enchant looting 2` deja `5`. |
| `expamplifier-fortune-config-override-and-levels` | Override `FORTUNE: 5` y niveles 3/1/sin encantamiento | Admin (op), Player con `lazarus.enchant`; fortuna 3 sobre exp inicial 2 deja `30`; fortuna 1 sobre 4 deja `20`; pico sin encantamiento sobre 9 deja `9`. |

Notas de la suite `expamplifier`:

- **Arnés y motor**: se añade `rbh breakexp <jugador> <x> <y> <z> <exp>` que fija `expToDrop` inicial antes del `BlockBreakEvent` y reporta el resultado; `rbh break` no cambia. Se reutilizan `rbh give`, `rbh clear`, `rbh hold`, `rbh setblock`, `rbh block`, `rbh perm` y `/enchant`.
- **Resultados VPS y formato confirmado**: pendiente de la pasada en curso.
- **Estado de dorados**: pendiente de cierre en la VPS. Comandos:

```bash
node verification/scenarios/runner.js --suite expamplifier --list

node verification/scenarios/runner.js --suite expamplifier \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite expamplifier \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `goldenapple`

La suite `verification/scenarios/goldenapple/scenarios.js` contiene 2 escenarios centrados en `GoldenAppleHandler`/`GoldenAppleService`, `/goldenapple`/`/gapple` y los temporizadores de manzanas. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0` y `DEATHBAN.ENABLED: false`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `goldenapple-consume-cooldowns-deny-and-command` | Consumo normal/encantado, denegación, ítems ignorados y comando con alias y tabulación | Admin (op), Player; `GOLDEN_APPLE.NORMAL.COOLDOWN: 120` y `ENCHANTED.COOLDOWN: 7200`; `rbh consume` normal inicia con `02:00`, segundo consumo cancela con mensaje de denegación normalizado; encantada inicia con `02:00:00`, segundo consumo cancela con denegación normalizada; `APPLE` y `GOLDEN_APPLE` data 2 ignorados; `/goldenapple` sin permiso, tabulación vacía, grant de `lazarus.goldenapple`, tabulación del prefijo, `/goldenapple extra` y `/gapple` muestran ambos mensajes normalizados, Admin op sin cooldowns. |
| `goldenapple-zero-cooldowns-permissions-and-tab` | Configuración en cero, permisos, alias y tabulación | Admin (op), Player; cooldowns `0/0`; denegación de `/goldenapple`, tabulación vacía, grant, tabulación con ambos jugadores, `/goldenapple` sin cooldowns, consumos normal/encantado sin activar temporizador ni mensaje, `/gapple` y Admin sin cooldowns. |

Notas de la suite `goldenapple`:

- **Arnés y motor**: se añade `rbh consume <jugador> <material> [data]` que dispara un `PlayerItemConsumeEvent` real con `ItemStack` del material/data indicados. Se reutilizan `rbh perm` y `tab`. El normalizador añade duraciones dinámicas específicas para las denegaciones de manzana y los mensajes de comando; los mensajes de inicio conservan la duración fija de configuración.
- **Resultados VPS y formato confirmado**: pendiente de la pasada en curso.
- **Estado de dorados**: pendiente de cierre en la VPS. Comandos:

```bash
node verification/scenarios/runner.js --suite goldenapple --list

node verification/scenarios/runner.js --suite goldenapple \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite goldenapple \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `netherportaltrap`

La suite `verification/scenarios/netherportaltrap/scenarios.js` contiene 2 escenarios centrados en `NetherPortalTrapHandler`/`NetherPortalTrapService`, el clic derecho sobre portal estando dentro de portal y sus guardas. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0` y `DEATHBAN.ENABLED: false`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `netherportaltrap-right-click-in-portal-and-leave` | Clic derecho dentro del portal, clic izquierdo y fuera del portal | Admin (op), Player; `rbh setblock` de `PORTAL` en pies, ojos y lateral (1099), `rbh tp` al portal, `rbh where`, `rbh interact` derecho con mensaje de portal, clic izquierdo sin mensaje, salida a 100,70,100 y clic derecho al portal sin mensaje. |
| `netherportaltrap-requires-feet-and-eye-portal` | Requisito de portal en pies y ojos | Admin (op), Player; portal sólo en pies ignorado, portal en ojos añadido y clic derecho con mensaje, jugador en 1100,69,1100 con portal sólo en ojos ignorado, salida y `rbh where`. |

Notas de la suite `netherportaltrap`:

- **Arnés y motor**: se añade el modo opcional `raw` a `rbh setblock` (`setTypeIdAndData(..., false)`) para sembrar bloques `PORTAL` sin física; se usan `rbh setblock ... raw`, `rbh tp`, `rbh where` e `rbh interact` (derecho por defecto e izquierdo con `left`). El runner no inspecciona paquetes `block_change`; los cambios de bloque y el orden se cubren en unitarias.
- **Resultados VPS y formato confirmado**: pendiente de la pasada en curso.
- **Estado de dorados**: pendiente de cierre en la VPS. Comandos:

```bash
node verification/scenarios/runner.js --suite netherportaltrap --list

node verification/scenarios/runner.js --suite netherportaltrap \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite netherportaltrap \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `recipes`

La suite `verification/scenarios/recipes/scenarios.js` contiene 2 escenarios centrados en `CustomRecipeHandler`/`GlisteringMelonHandler`/`RecipesService`, el registro de recetas de malla y melón y la actualización al craftear. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0` y `DEATHBAN.ENABLED: false`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `recipes-default-chain-armor-and-melon` | Recetas por defecto de melón y ausencia de malla personalizada | Admin (op); `rbh recipes SPECKLED_MELON` muestra `count=2` (vanilla shaped + custom shapeless `GOLD_NUGGET:1;MELON:1`), `rbh recipes CHAINMAIL_HELMET/CHESTPLATE/LEGGINGS/BOOTS 0 IRON_FENCE` devuelve `count=0` en las cuatro, `rbh recipes BEDROCK` `count=0`. |
| `recipes-melon-disabled-config` | Deshabilitar receta fácil de melón | Admin (op); override `GLISTERING_MELON.EASY_CRAFTING: false`: `SPECKLED_MELON` queda en `count=1` (sólo vanilla shaped) y la consulta de malla filtrada por `IRON_FENCE` sigue en `count=0`. |

Notas de la suite `recipes`:

- **Arnés y motor**: se añade `rbh recipes <material> [data] [ingredient]` con resumen ordenado de recetas de `Bukkit.getRecipesFor` y filtro opcional de ingrediente. Se usa para evitar la receta vanilla de malla con `FIRE` de Spigot 1.7, ausente en Paper 1.8, y para verificar la rareza legada de `CHAIN_ARMOR_RECIPE` (se lee de `classes.yml`, donde falta la sección por defecto). No se simula crafting real.
- **Resultados VPS y formato confirmado**: pendiente de la pasada en curso.
- **Estado de dorados**: pendiente de cierre en la VPS. Comandos:

```bash
node verification/scenarios/runner.js --suite recipes --list

node verification/scenarios/runner.js --suite recipes \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite recipes \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `cobwebremover`

La suite `verification/scenarios/cobwebremover/scenarios.js` contiene 2 escenarios centrados en `CobwebRemoveHandler`/`CobwebRemoverService`, la expiración de telarañas y la cancelación al romper. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0` y `DEATHBAN.ENABLED: false`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `cobwebremover-removes-expired-web-and-break-cancels` | Expiración de telaraña y cancelación al romper/reemplazar | Admin (op); `COBWEB_REMOVER.REMOVE_AFTER: 1`; `rbh place ... WEB placed` en 1100 y 1101, consultas `WEB`, rotura de 1101, colocación de `STONE` en 1101, espera de 2500 ms y consultas: 1100 pasa a `AIR`, 1101 permanece `STONE`. |
| `cobwebremover-disabled-at-startup-leaves-web` | Deshabilitado al arranque | Admin (op); `COBWEB_REMOVER.ENABLED: false` y `REMOVE_AFTER: 1`; `WEB` en 1102 permanece `WEB` tras 2500 ms, rotura normal a `AIR`. |

Notas de la suite `cobwebremover`:

- **Arnés y motor**: sin cambios en este corte; se usan `rbh place ... placed` (modo introducido en DisabledBlocks), `rbh break`, `rbh block` y `wait`. La tarea asíncrona de periodo 20 ticks puede ejecutarse hasta ~1 s después de expirar; la espera de 2500 ms cubre la ventana.
- **Resultados VPS y formato confirmado**: pendiente de la pasada en curso.
- **Estado de dorados**: pendiente de cierre en la VPS. Comandos:

```bash
node verification/scenarios/runner.js --suite cobwebremover --list

node verification/scenarios/runner.js --suite cobwebremover \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite cobwebremover \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `purge`

La suite `verification/scenarios/purge/scenarios.js` contiene 2 escenarios centrados en `PurgeHandler`/`PurgeService`, `PurgeCommand` y `PurgeTimer` (sin modificar). Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0` y `DEATHBAN.ENABLED: false`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `purge-command-permissions-usage-start-already-and-stop` | Permisos, ayuda, difusión, ya activo, parada, consola y tabulación | Admin (op), Player; denegación sin permiso, tabulación vacía, ayuda de Admin por aridad/uso, `stop` inactivo, inicio inválido (`nope`) con prefijo de kit, grant de `lazarus.purge`, tabulación con ambos jugadores y prefijo, `/purge START 3600 3600` con difusión `1 hour` a ambos, segundo `/purge start 10 10` con ya activo, `/purge STOP` con cancelación difundida, `stop` de nuevo inactivo, RCON `purge start 1h 1m` y `purge stop` con difusión a ambos. |
| `purge-duration-formats-negative-and-zero-initial-delay` | Formatos de duración, negativos, segundos y retardo inicial cero | Admin (op); `/purge start 1m 2m` difunde `1 minute` y stop; `1h 2h` difunde `1 hour` y stop; `-5 10` difunde `5 seconds` y stop; `0s 10` y `0 10` difunden `0 seconds` y el stop responde no activo (temporizador no programado por retardo `<=0`). |

Notas de la suite `purge`:

- **Arnés y motor**: sin cambios en este corte; se usan chats, RCON `purge`, `rbh perm` y `tab` existentes. No se esperan expiraciones reales de temporizador: las duraciones largas (60/3600 s) se cancelan y el retardo cero se prueba por su rareza sin programar tarea.
- **Resultados VPS y formato confirmado**: pendiente de la pasada en curso.
- **Estado de dorados**: pendiente de cierre en la VPS. Comandos:

```bash
node verification/scenarios/runner.js --suite purge --list

node verification/scenarios/runner.js --suite purge \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite purge \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `reclaim`

La suite `verification/scenarios/reclaim/scenarios.js` contiene 2 escenarios centrados en `ReclaimHandler`/`ReclaimService`, `/reclaim`, sus rangos por permiso y la persistencia de `reclaimUsed`. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0` y `DEATHBAN.ENABLED: false`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `reclaim-permissions-ruby-reward-and-persistence` | Permisos, recompensa Ruby, ya usado y persistencia | Admin (op), Player; denegación sin permiso, tabulación de jugadores, grant de `lazarus.reclaim.ruby`, `/reclaim` con broadcast `Ruby` y `CONSOLE added 2 lives`, inventario vacío, `/lives check` 2, segundo `/reclaim extra` ya usado, perfil tras salida/parada/reinicio con `reclaimUsed: true` y `lives: 2`, reingreso, grant y `/reclaim` ya usado tras reinicio. |
| `reclaim-rank-priority-both-permissions-and-op` | Prioridad Supreme con ambos permisos y op | Admin (op), Both; grants Ruby y luego Supreme, tabulación, `/reclaim` elige Supreme (`4 lives`, broadcast), `/reclaim extra` ya usado, `/reclaim` de Admin op elige Supreme, inventario vacío, `/lives check` 4, perfil de Both con `reclaimUsed: true` y `lives: 4`. |

Notas de la suite `reclaim`:

- **Arnés y motor**: sin cambios en este corte; se usan chats, `tab`, `rbh perm`, `rbh inventory`, `state profile` (ya soporta `reclaimUsed`), `stop`/`restart` y `rbh online` indirecto. No se inspeccionan drops ni se simula inventario abierto.
- **Resultados VPS y formato confirmado**: pendiente de la pasada en curso.
- **Estado de dorados**: pendiente de cierre en la VPS. Comandos:

```bash
node verification/scenarios/runner.js --suite reclaim --list

node verification/scenarios/runner.js --suite reclaim \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite reclaim \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `autosmelt`

La suite `verification/scenarios/autosmelt/scenarios.js` contiene 2 escenarios centrados en `AutoSmeltHandler`/`AutoSmeltService`, la permisión de autosmelt y los bypass. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0` y `DEATHBAN.ENABLED: false`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `autosmelt-permissions-iron-gold-and-stone` | Permiso, hierro, oro y piedra | Admin (op), Player con `lazarus.autosmelt` y pico de diamante; `IRON_ORE` y `GOLD_ORE` cancelan con `after=AIR`, `STONE` no cancela (`after=AIR`) y consultas `rbh block` confirman `AIR`. |
| `autosmelt-creative-no-permission-silk-touch-and-op` | Sin permiso, Silk Touch, op y creativo | Admin (op), Player; Player sin permiso no cancela `IRON_ORE`; Admin con `/enchant silk_touch 1` no cancela; Admin con pico normal (permiso implícito de op) cancela `IRON_ORE`; `/gamemode 1` creativo no cancela. |

Notas de la suite `autosmelt`:

- **Arnés y motor**: sin cambios en este corte; se usan `rbh give`/`hold`/`clear`/`setblock`/`break`/`block`/`perm` y `/enchant`/`/gamemode`. Los drops de entidades y la experiencia no se registran en la traza; sí se verifica `cancelled` y `after=AIR`.
- **Resultados VPS y formato confirmado**: 4 dorados del legado generados sin diferencias entre servidores (Paper 21,6 s; Spigot 21,8 s; total 43,4 s; `cross-server-diffs: []`). Se confirmaron `IRON_ORE` y `GOLD_ORE` con `cancelled=true after=AIR` para jugador con permiso y op, `STONE` con `cancelled=false after=AIR`, y `IRON_ORE` con `cancelled=false` sin permiso, con Silk Touch o en creativo. Control del legado: 4/4 PASS (Paper 20,7 s; Spigot 21,6 s; total 42,3 s). Redbird: 4/4 PASS (Paper 21,4 s; Spigot 21,5 s; total 42,9 s).
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/autosmelt/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite autosmelt --list

node verification/scenarios/runner.js --suite autosmelt \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite autosmelt \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `salvage`

La suite `verification/scenarios/salvage/scenarios.js` contiene 2 escenarios centrados en `SalvageHandler`/`SalvageService`, `/salvage`, su permiso y la conversión de ítems en ingredientes. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0` y `DEATHBAN.ENABLED: false`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `salvage-console-permissions-tab-and-non-salvageable` | Consola/RCON, permisos, tabulación y ítems no salvables | Admin (op), Player; RCON `salvage` con salida vacía (rareza de cast), `/salvage` denegado sin permiso, tabulación vacía sin permiso y jugadores visibles con permiso (`/salvage `, prefijo y argumento extra), grant de `lazarus.salvage`, piedra y mano vacía con `SALVAGE_NOT_SALVAGEABLE`. |
| `salvage-durability-enchantments-args-and-inventory` | Durabilidad, encantamiento, argumentos y pila | Admin (op); espada de diamante llena (`100.0%`, 2 diamantes + 1 palo), espada de hierro con daño 50 (`80.0%`, 2 lingotes + 1 palo, `/salvage extra args`), espada casi rota con daño 1545 (`1.02%`, mínimo 1 de cada ingrediente), espada encantada con `sharpness 1` (ingredientes + `ENCHANTED_BOOK`), pila de 2 espadas (queda 1 espada y los ingredientes en slots siguientes), inventarios antes/después. |

Notas de la suite `salvage`:

- **Arnés y motor**: sin cambios en este corte; se usan `rbh give` (con `amount` y `data`/durabilidad), `hold`, `clear`, `perm`, `inventory`, chats `/salvage` y `/enchant sharpness 1`, `tab` y `rcon`. El inventario del arnés muestra el libro como `ENCHANTED_BOOK` con `enchants=-` porque no despliega encantamientos almacenados; el encantamiento almacenado se verifica en unitarias.
- **Resultados VPS y formato confirmado**: 4 dorados del legado generados sin diferencias entre servidores (Paper 23,9 s; Spigot 25,1 s; total 49,0 s; `cross-server-diffs: []`). Se confirmaron RCON con salida vacía, permiso denegado y concedido, tabulación vacía/visible con prefijo y argumento extra, `STONE`/mano vacía no salvables, porcentajes `100.0%`, `80.0%` y `1.02%` con ingredientes y mínimos, libro `ENCHANTED_BOOK`, pila de 2 espadas con resto en slot 0 e inventarios antes/después. Control del legado: 4/4 PASS (Paper 23,9 s; Spigot 25,8 s; total 49,7 s). Redbird: 4/4 PASS (Paper 24,5 s; Spigot 25,7 s; total 50,2 s).
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/salvage/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite salvage --list

node verification/scenarios/runner.js --suite salvage \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite salvage \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `mapkit`

La suite `verification/scenarios/mapkit/scenarios.js` contiene 2 escenarios centrados en `MapkitHandler`/`MapkitService`, `/mapkit`, la edición del inventario y su persistencia en `utilities.yml`. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0` y `DEATHBAN.ENABLED: false`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `mapkit-command-permissions-tab-and-editing` | Comando, permisos, tabulación, clic y edición | Admin (op), Player; RCON `mapkit` con salida vacía (rareza de cast), `/mapkit` denegado sin permiso, tabulación vacía/visible con prefijo, grant de `lazarus.mapkit`, `/mapkit edit` denegado sin `lazarus.mapkit.edit`, apertura de `§4§lMapKit` tamaño 54, clic no-editor cancelado, cierre sin edición sin mensaje, `/mapkit edit` de Admin con clic permitido, `rbh setopen` + `openinv`, cierre con mensaje `MAPKIT_EDIT_MESSAGE`, reapertura y clic cancelado tras consumir edición, cambio sin edición y cierre sin mensaje. |
| `mapkit-edit-persistence-and-shutdown-save` | Configuración, persistencia por cierre y guardado al apagar | Admin (op) con `MAPKIT.INVENTORY_NAME: "&aKit"` y `MAPKIT.INVENTORY_SIZE: 9`; `/mapkit edit`, título `§aKit` tamaño 9, ítems en slots 0 y 8, cierre con mensaje, `stop`/`restart`, reapertura y verificación de `DIAMOND` 3 y `GOLD_INGOT` 2 persistidos, cambio sin edición a `EMERALD` 5 seguido de cierre sin mensaje, `stop`/`restart` y verificación de `EMERALD` 5 persistido por el guardado de apagado. |

Notas de la suite `mapkit`:

- **Arnés y motor**: se añadieron `rbh setopen <player> <slot> <material> [amount] [data]` y `rbh closeinv <player>` a `RedbirdHarness`; no cambian el comportamiento de los subcomandos existentes. Los escenarios usan `openinv`, `setopen`, `closeinv`, `click`, `tab`, `/mapkit`, `/mapkit edit`, `stop` y `restart`; no se simula el movimiento de ítems mediante clics reales del cliente, sino la modificación del inventario superior abierto y la cancelación del evento de clic.
- **Resultados VPS y formato confirmado**: 4 dorados del legado generados sin diferencias entre servidores (Paper 34,4 s; Spigot 37,1 s; total 71,5 s; `cross-server-diffs: []`). Se confirmaron título `§4§lMapKit` tamaño 54 por defecto, título `§aKit` tamaño 9 con configuración, clics `cancelled=true/false` según permiso/edición, mensaje `MAPKIT_EDIT_MESSAGE` al cerrar editando, ausencia de mensaje en cierres sin edición, persistencia de `DIAMOND` 3 y `GOLD_INGOT` 2 tras reinicio y de `EMERALD` 5 tras el guardado de apagado. Control del legado: 4/4 PASS (Paper 34,6 s; Spigot 35,8 s; total 70,4 s). Redbird: 4/4 PASS (Paper 35,8 s; Spigot 36,9 s; total 72,7 s).
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/mapkit/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite mapkit --list

node verification/scenarios/runner.js --suite mapkit \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite mapkit \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `deathsign`

La suite `verification/scenarios/deathsign/scenarios.js` contiene 2 escenarios centrados en `DeathSignHandler`/`DeathSignService`, la identificación de carteles de muerte, su protección y la lore configurable. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0` y `DEATHBAN.ENABLED: false`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `deathsign-sign-change-cancel-and-break-protection` | Identificación por segunda línea, cancelación de cambios y rotura | Player; alta de cartel con `killer`/`killed` (`cancelled=false` en el primer cambio), segundo `rbh sign` sobre cartel existente (`cancelled=true`), reset a línea `killed`, `rbh break` protegido (`cancelled=true after=AIR`), consulta `AIR`, cartel con `Killed` mayúscula que no se reconoce (`cancelled=false` en cambios y rotura), consulta `AIR`. |
| `deathsign-custom-lore-disabled-still-protects` | Lore personalizada por override de lista y enabled false | Admin (op) con `DEATH_SIGN.ENABLED: false`, `DEATH_SIGN.NAME: "&cCustomSign"`, `DEATH_SIGN.LORE: [l0, slain, l2, l3]`; cartel con segunda línea `slain` cancela segundo cambio y protege rotura aunque enabled sea false; cartel con `killed` de la lore por defecto no se reconoce y se rompe normalmente. |

Notas de la suite `deathsign`:

- **Arnés y motor**: sin cambios en `RedbirdHarness`; se usan los subcomandos existentes `rbh sign`, `rbh break` y `rbh block`. Se amplió `verification/scenarios/lib/yaml.js` para aceptar valores de lista en overrides de configuración y retirar las entradas de bloque previas, necesario para `DEATH_SIGN.LORE`.
- **Resultados VPS y formato confirmado**: 4 dorados del legado generados sin diferencias entre servidores (Paper 16,2 s; Spigot 17,2 s; total 33,5 s; `cross-server-diffs: []`). Se confirmaron cancelación de `SignChangeEvent` sólo sobre carteles existentes con segunda línea igual a la lore configurada, protección/rotura con `after=AIR`, coincidencia exacta case-sensitive, lore personalizada `slain` y protección activa aun con `DEATH_SIGN.ENABLED: false`. Control del legado: 4/4 PASS (Paper 15,9 s; Spigot 17,1 s; total 32,9 s). Redbird: 4/4 PASS (Paper 16,5 s; Spigot 17,0 s; total 33,5 s).
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/deathsign/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite deathsign --list

node verification/scenarios/runner.js --suite deathsign \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite deathsign \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `signelevator`

La suite `verification/scenarios/signelevator/scenarios.js` contiene 2 escenarios centrados en `SignElevatorHandler`/`SignElevatorService`, la creación de carteles elevador y los teletransportes verticales. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0` y `DEATHBAN.ENABLED: false`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `signelevator-create-teleport-and-break` | Creación, teletransporte arriba/abajo, sin destino, clic izquierdo y rotura | Player; `rbh tp` a 1200/70/1100, plataforma de piedra en 1150/71/1100, `rbh sign [e]\|up\|\|` transforma líneas y mensaje de creado, `rbh interact` teletransporta a 1150.5/72/1100.5 con `useInteractedBlock=DENY`, signo `[elevator]\|down\|\|` con plataforma en 1160/67/1100 teletransporta a 1160.5/68/1100.5, signo sin destino envía `Could not find valid teleport location!` y mantiene posición, clic izquierdo da `ALLOW` sin mover, rotura `cancelled=false after=AIR` con mensaje de destruido. |
| `signelevator-disabled-config-ignores-events` | Configuración deshabilitada | Player con `SIGN_ELEVATOR.ENABLED: false`; `rbh sign [e]\|up\|\|` deja las líneas sin formato y sin mensaje, `rbh interact` da `cancelled=false useInteractedBlock=ALLOW` y no mueve (`rbh where` en 1200.5/70/1100.5), `rbh break` sin mensaje y bloque queda `AIR`. |

Notas de la suite `signelevator`:

- **Arnés y motor**: sin cambios en este corte; se usan `rbh sign`, `rbh setblock`, `rbh interact`, `rbh where`, `rbh tp`, `rbh break` y `rbh block` existentes. En el escenario de creación, `rbh tp` al wilderness produce los mensajes de facción `Leaving Warzone (Deathban)` / `Entering Wilderness (Deathban)` del legado.
- **Resultados VPS y formato confirmado**: 4 dorados del legado generados sin diferencias entre servidores (Paper 17,7 s; Spigot 18,4 s; total 36,1 s; `cross-server-diffs: []`). Se confirmaron líneas `[§bElevator§0]|Up||` y `[§bElevator§0]|Down||`, mensajes de creado/destruido, `useInteractedBlock=DENY` con teleport a las coordenadas esperadas, mensaje de destino inválido sin mover, clic izquierdo ignorado y configuración deshabilitada sin transformar ni mover. Control del legado: 4/4 PASS (Paper 17,4 s; Spigot 18,5 s; total 35,8 s). Redbird: 4/4 PASS (Paper 18,4 s; Spigot 18,9 s; total 37,2 s).
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/signelevator/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite signelevator --list

node verification/scenarios/runner.js --suite signelevator \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite signelevator \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `rankrevive`

La suite `verification/scenarios/rankrevive/scenarios.js` contiene 2 escenarios centrados en `RankReviveHandler`/`RankReviveService`, `/rankrevive`, sus permisos/rangos y la revivencia ligada a deathban. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false` y `PVP_PROTECTION.DURATION: 0`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `rankrevive-command-permissions-usage-cooldown-and-persistence` | Uso, permisos, revivir, cooldown y persistencia | Admin (op), Player, Target; `/rankrevive` sin argumentos, `/rankrevive Ghost` desconocido, `Target` vivo sin permiso y luego con permiso (`NOT_DEATHBANNED`), tabulación de jugadores visibles, revoke, `rbh tp`/`rbh kill`/`await-kick` de Target, denegación baneado, grant de `lazarus.rankrevive.ruby`, `/rankrevive Target` con broadcast Ruby, archivo de deathbans vacío, segundo `/rankrevive Target` con cooldown normalizado `<duration>`, y `login-attempt` permitido tras revivir. |
| `rankrevive-rank-priority-supreme-and-op` | Prioridad Ruby/Supreme y op | Admin (op), Both (Ruby+Supreme), Supreme (sólo Supreme), Target; Target baneado tres veces con reingreso/respawn entre medias; Both usa Ruby con argumento extra, Supreme usa Supreme y Admin op usa Ruby por orden de configuración; broadcasts recibidos por todos los jugadores en línea. |

Notas de la suite `rankrevive`:

- **Arnés y motor**: sin cambios en este corte; se usan `rbh perm grant/revoke`, `rbh tp`, `rbh kill`, `rbh respawn`, `await-kick`, `login-attempt`, chats y `tab` existentes. `verification/scenarios/lib/normalize.js` añade `RANK_REVIVE_DURATION` para normalizar la duración dinámica `MM:SS` del mensaje `RANK_REVIVE_COOLDOWN_ACTIVE`.
- **Resultados VPS y formato confirmado**: 4 dorados del legado generados sin diferencias entre servidores (Paper 38,8 s; Spigot 40,3 s; total 79,1 s; `cross-server-diffs: []`). Se confirmaron `Usage: /rankrevive <player>`, `Player Ghost has never played before!`, denegación `You do not have rank revive ability!`, `Player Target is not deathbanned!`, broadcast `[*] <player> has used their <rankName> rank to revive Target.`, cooldown normalizado, prioridad Ruby con ambos permisos/op, Supreme con permiso sólo supreme, reingreso permitido y archivo de deathbans vacío. Control del legado: 4/4 PASS (Paper 38,7 s; Spigot 40,1 s; total 78,8 s). Redbird: 4/4 PASS (Paper 39,1 s; Spigot 40,7 s; total 79,8 s).
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/rankrevive/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite rankrevive --list

node verification/scenarios/runner.js --suite rankrevive \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite rankrevive \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `headdrop`

La suite `verification/scenarios/headdrop/scenarios.js` contiene 2 escenarios centrados en `HeadDropHandler`/`HeadDropService`, el cráneo con dueño, el mensaje de clic, la protección al romper y el drop al morir. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0`, `DEATHBAN.ENABLED: false` y `DEATH_SIGN.ENABLED: false` (para aislar el cráneo de otros drops de muerte).

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `headdrop-enabled-interact-break-and-death-drop` | Interacción, rotura protegida y drop al morir | Admin (op), Player, VictimOne, victimtwo; `rbh skull` en 1150/70/1100 dueño Owner, clic derecho muestra `This is Owner.` sin cancelar, clic izquierdo y piedra ignorados, `rbh break` protegido (`cancelled=true after=AIR`) y bloque AIR, `rbh tp` + carga de chunk + `rbh attack` de Player sin permiso sobre VictimOne (`nearby` count=0), grant de `lazarus.headdrop`, `has` true, `rbh attack` sobre victimtwo con chunk cargado y `nearby victimtwo` count=1 con `SKULL_ITEM data=3 name=§bvictimtwo's head owner=victimtwo`. |
| `headdrop-disabled-config-ignores-skull-and-death` | Configuración deshabilitada | Player, VictimOne con `HEAD_DROP.ENABLED: false`; `rbh skull` con dueño Owner, clic derecho sin mensaje, `rbh break` permitido (`cancelled=false after=AIR`), grant de `lazarus.headdrop`, ataque con chunk cargado y `nearby` count=0. |

Notas de la suite `headdrop`:

- **Arnés y motor**: se añadieron `rbh skull <player> <x> <y> <z> <owner>` (crea un cráneo con perfil persistido) y `rbh nearby <player> <radius>` (lista ítems cercanos con tipo/data/amount/name/owner y línea de estado `dead`/`killer`). Los escenarios fuerzan la carga del chunk con `rbh block` antes de soltar ítems y usan el nombre de víctima en minúsculas `victimtwo` para que el dueño del cráneo coincida entre 1.7 y 1.8; `rbh break`/`rbh interact`/`rbh attack`/`rbh tp` y `rbh perm` son existentes.
- **Resultados VPS y formato confirmado**: 4 dorados del legado generados sin diferencias entre servidores (Paper 47,6 s; Spigot 23,4 s; total 71,0 s; `cross-server-diffs: []`). Se confirmaron mensaje de clic sin prefijo, clic izquierdo/piedra ignorados, rotura protegida `cancelled=true after=AIR`, drop con permiso `SKULL_ITEM` data 3 nombre `§bvictimtwo's head` owner `victimtwo`, ausencia de drop sin permiso y configuración deshabilitada sin mensaje ni protección ni drop. Control del legado: 4/4 PASS (Paper 47,7 s; Spigot 23,1 s; total 70,8 s). Redbird: 4/4 PASS (Paper 47,9 s; Spigot 23,2 s; total 71,1 s).
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/headdrop/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite headdrop --list

node verification/scenarios/runner.js --suite headdrop \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite headdrop \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `stattrak`

La suite `verification/scenarios/stattrak/scenarios.js` contiene 2 escenarios centrados en `StattrakHandler`/`StattrakService`, la lore de kills en la mano del killer y el filtro de ítems rastreados. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0`, `DEATHBAN.ENABLED: false`, `DEATH_SIGN.ENABLED: false`, `HEAD_DROP.ENABLED: false` y `STAT_TRAK.KILL_STRING: "&e<player> &fwas slain by &e<killer>"` (sin `<date>` para dorados deterministas).

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `stattrak-increments-frames-and-untracked-item` | Primera/segunda kill, lore y filtro de ítem | Player, VictimOne, VictimTwo, VictimThree, StoneKiller; `rbh give`/`hold` DIAMOND_SWORD, `rbh lore` antes, dos `rbh attack` con carga de chunk y `rbh lore` tras cada kill (`kills 1`, `kills 2` con línea nueva delante), `StoneKiller` con STONE ataca a VictimThree y su lore sigue vacía mientras la espada de Player conserva `kills 2`. |
| `stattrak-disabled-config-ignores-kill` | Configuración deshabilitada | Player (DIAMOND_SWORD), VictimOne con `STAT_TRAK.ENABLED: false`; ataque y `rbh lore` siguen vacíos. |

Notas de la suite `stattrak`:

- **Arnés y motor**: se añadió `rbh lore <player> <slot>` (muestra tipo/data/amount/name y lore escapada unida por `|`); se usan `rbh give`, `rbh hold`, `rbh tp`, `rbh block` y `rbh attack` existentes. El atacante de STONE es un jugador separado (`StoneKiller`).
- **Resultados VPS y formato confirmado**: 4 dorados del legado generados sin diferencias entre servidores (Paper 20,8 s; Spigot 21,9 s; total 42,7 s; `cross-server-diffs: []`). Se confirmaron lore vacía inicial, `|§6§lKills§7: §b1||§eVictimOne §fwas slain by §ePlayer`, `kills 2`, nueva línea insertada antes de la primera, STONE sin lore y enabled false sin cambios. Control del legado: 4/4 PASS (Paper 21,1 s; Spigot 21,9 s; total 43,0 s). Redbird: 4/4 PASS (Paper 21,2 s; Spigot 22,1 s; total 43,3 s).
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/stattrak/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite stattrak --list

node verification/scenarios/runner.js --suite stattrak \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite stattrak \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `crowbar`

La suite `verification/scenarios/crowbar/scenarios.js` contiene 2 escenarios centrados en `CrowbarHandler`/`CrowbarService`, `/crowbar`, la confiscación de spawners/marcos de portal y el agotamiento de usos. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0`, `DEATHBAN.ENABLED: false`, `DEATH_SIGN.ENABLED: false` y `HEAD_DROP.ENABLED: false`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `crowbar-command-permissions-give-spawner-portal-and-blocks` | Comando, permisos, entrega, spawner, marco, usos 0 y bloques | Admin (op), Player; `/crowbar` denegado, usos por Admin, `give Ghost`, `give Player` (mensajes a ambos), lore inicial `GOLD_HOE`, `MOB_SPAWNER` PIG, `ENDER_PORTAL_FRAME`, `GRASS`, `STONE`; clic izquierdo en spawner rompe y actualiza usos 0/6, segundo spawner ZOMBIE con 0 usos conserva bloque, marco de portal rompe y actualiza 0/5, `GRASS` cancela sin tocar, `STONE` permitido, `rbh nearby` lista `ENDER_PORTAL_FRAME` y `MOB_SPAWNER` `§a§lPIG Spawner`. |
| `crowbar-custom-uses-name-and-deplete-to-air` | Nombre/usos/color personalizados y agotamiento | Admin (op) con `CROWBAR.SPAWNER_USES: 2`, `PORTAL_USES: 3`, `NAME: "&c&lCustomCrowbar"`, `SPAWNER_NAME_COLOR: "&b&l"`; lore personalizada, alternancia spawner/marco con actualización 1/3, 1/2, 0/2, 0/1, tercer marco deja mano vacía (`lore=-`), bloque AIR, spawner extra no se rompe al no tener crowbar, `rbh nearby` con 3 marcos y spawners `§b§lSKELETON Spawner`/`§b§lZOMBIE Spawner`. |

Notas de la suite `crowbar`:

- **Arnés y motor**: se añadió `rbh spawner <player> <x> <y> <z> <entityType>` (crea bloque spawner con tipo fijado) y se reutilizan `rbh lore`, `hold`, `setblock`, `interact`, `block`, `tp`, `nearby` y `perm`. `rbh nearby` muestra `data=-` para ítems `MOB_SPAWNER` para normalizar la diferencia de representación 1.7/1.8.
- **Resultados VPS y formato confirmado**: 4 dorados del legado generados sin diferencias entre servidores (Paper 27,4 s; Spigot 28,3 s; total 55,8 s; `cross-server-diffs: []`). Se confirmaron mensajes de comando, lore/name del crowbar, ruptura y drops con nombres coloreados, usos actualizados, usos 0, cancelación en `GRASS`, no cancelación en `STONE`, agotamiento a mano vacía y drops cercanos. Control del legado: 4/4 PASS (Paper 53,1 s; Spigot 28,2 s; total 81,2 s). Redbird: 4/4 PASS (Paper 27,9 s; Spigot 54,3 s; total 82,2 s).
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/crowbar/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite crowbar --list

node verification/scenarios/runner.js --suite crowbar \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite crowbar \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `killstreak`

La suite `verification/scenarios/killstreak/scenarios.js` contiene 2 escenarios centrados en `KillstreakHandler`/`KillstreakService`, las recompensas por racha y el reinicio al morir. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0`, `DEATHBAN.ENABLED: false`, `DEATH_SIGN.ENABLED: false`, `HEAD_DROP.ENABLED: false`, `KITMAP_MODE.ENABLED: true`, `KITMAP_CLEAR_ITEMS.ENABLED: false`, `KITMAP_KILL_REWARD.ENABLED: false`, `KITMAP_KILLSTREAK.ENABLED: true`, `KITMAP_KILLSTREAK.KILLS.3: ["give <player> 1 2"]`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `killstreak-reward-at-three-kills-and-death-reset` | Tres kills, recompensa e inventario, muerte con racha y perfiles | Player, VictimOne/Two/Three, VictimKiller; tres `rbh attack` de Player con inventario vacío antes de la tercera, recompensa `give <player> 1 2` visible en inventario (`STONE` 2) y broadcast de racha 3, `rbh attack VictimKiller Player` con mensaje de pérdida de 3 kills, perfiles tras salir (`Player`: kills 3, deaths 1, killstreak 0, highestKillstreak 3; `VictimKiller`: kills 1, killstreak 1). |
| `killstreak-disabled-config-ignores-kills-and-rewards` | Configuración deshabilitada | Player, tres víctimas con `KITMAP_KILLSTREAK.ENABLED: false`; tres kills sin recompensa, inventario vacío, perfil con killstreak 0 y highest 0. |

Notas de la suite `killstreak`:

- **Arnés y motor**: sin cambios; se usan `rbh attack`, `rbh inventory`, `disconnect` y `state profile`. `verification/scenarios/lib/profile.js` normaliza los timestamps `dd.MM HH:mm:ss - ` de `lastKills`/`lastDeaths` a `<date> - `.
- **Resultados VPS y formato confirmado**: 4 dorados del legado generados sin diferencias entre servidores (Paper 20,1 s; Spigot 21,6 s; total 41,7 s; `cross-server-diffs: []`). Se confirmaron recompensa al tercer kill con `STONE` 2, broadcast `Player recibió recompensa por 3 kills`, mensaje de pérdida al morir, perfiles persistidos y deshabilitado sin cambios. Control del legado: 4/4 PASS (Paper 46,5 s; Spigot 21,3 s; total 67,8 s). Redbird: 4/4 PASS (Paper 21,4 s; Spigot 22,4 s; total 43,8 s).
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/killstreak/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite killstreak --list

node verification/scenarios/runner.js --suite killstreak \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite killstreak \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `combattag`

La suite `verification/scenarios/combattag/scenarios.js` contiene 2 escenarios centrados en `CombatTagHandler`/`CombatTagService`, las restricciones durante el tag y su limpieza al respirar. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0`, `DEATHBAN.ENABLED: false`, `DEATH_SIGN.ENABLED: false` y `HEAD_DROP.ENABLED: false`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `combattag-restrictions-command-break-place-enderchest-and-respawn` | Restricciones activas y respawn | Player, Victim con `DISABLE_ENDERCHESTS: true`, `PLACE_BLOCKS: false`, `BREAK_BLOCKS: false`, `DISABLE_END_ENTRY: true`; `rbh attack` etiqueta, `rbh setblock`/`interact` en `ENDER_CHEST` deniega al atacante, `rbh respawn Victim` limpia su tag y permite cofre a la víctima, denegación de cofre/rotura/colocación para Player y `/spawn` denegado. |
| `combattag-disabled-restrictions-allow-actions` | Flags permisivos | Player, Victim con `DISABLE_ENDERCHESTS: false`, `PLACE_BLOCKS: true`, `BREAK_BLOCKS: true`, `DISABLED_COMMANDS: []`; tras el ataque cofre, rotura y colocación se permiten. |

Notas de la suite `combattag`:

- **Arnés y motor**: sin cambios; se usan `rbh attack`, `setblock`, `interact`, `break`, `place`, `respawn` y chat existentes.
- **Resultados VPS y formato confirmado**: 4 dorados del legado generados sin diferencias entre servidores (Paper 17,2 s; Spigot 18,0 s; total 35,3 s; `cross-server-diffs: []`). Se confirmaron mensajes `You cannot use enderchest/break blocks/place blocks while in combat!` y `This command is disabled during pvp!`, cancelaciones y respawn que retira el tag. Control del legado: 4/4 PASS (Paper 17,3 s; Spigot 17,6 s; total 34,8 s). Redbird: 4/4 PASS (Paper 17,7 s; Spigot 18,3 s; total 36,0 s).
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/combattag/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite combattag --list

node verification/scenarios/runner.js --suite combattag \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite combattag \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Evidencia y resultados

Entorno: 2026-12-24, JDK 8 Temurin `1.8.0_512` en `/home/andresq/.local/toolchains/jdk8`, `Lazarus-1.4.6-baseline.jar` con SHA-256 `bd6e48c9722989191051fb248b6278748e9f72658a04e474da7fce782a090039`, Paper 1.8.8 y Spigot 1.7.10 en `/home/andresq/IdeaProjects/redbird-test-servers/`.

### Generación de dorados

Comando:

```bash
node verification/scenarios/runner.js \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --write-golden
```

Resultado (`exit 0`):

```text
[paper-1.8.8] summary passed=28 failed=0 total=28 elapsed=248.9s
[spigot-1.7.10] summary passed=28 failed=0 total=28 elapsed=256.5s
summary passed=56 failed=0 total=56 elapsed=505.4s
```

Se generaron 56 dorados (28 por servidor) en `verification/scenarios/kits/golden/paper-1.8.8/` y `verification/scenarios/kits/golden/spigot-1.7.10/`.

### Comparaciones completas contra el JAR legado

Comando (sin `--write-golden`):

```bash
node verification/scenarios/runner.js \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all
```

Comparación 1 (`exit 0`, 56/56 PASS):

```text
[paper-1.8.8] summary passed=28 failed=0 total=28 elapsed=250.7s
[spigot-1.7.10] summary passed=28 failed=0 total=28 elapsed=266.3s
summary passed=56 failed=0 total=56 elapsed=517.0s
```

Comparación 2 consecutiva (`exit 0`, 56/56 PASS):

```text
[paper-1.8.8] summary passed=28 failed=0 total=28 elapsed=256.2s
[spigot-1.7.10] summary passed=28 failed=0 total=28 elapsed=268.9s
summary passed=56 failed=0 total=56 elapsed=525.1s
```

Las dos pasadas consecutivas dieron 56/56 PASS sin diferencias ni flakes; el tiempo total de una pasada completa en ambos servidores quedó entre 517.0 s y 525.1 s.

### Regresiones del arnés

El smoke y `player_cli` se ejecutaron después de las comparaciones para confirmar que los cambios en `bot.js`, `rcon.js` y `server.js` no rompieron el arnés base.

`cd verification/real_server && npm run smoke -- --server all` (`exit 0`):

```text
[paper-1.8.8] PASS minecraft=1.8.8 protocol=1.8.8 pluginEnabled=true exit=0
[paper-1.8.8] command=/lazarus responded=true response="------------------------------------------\n Lazarus core made by: qIooIp\n Plugin version: 1.4.6\n------------------------------------------"
[spigot-1.7.10] PASS minecraft=1.7.10 protocol=1.7 pluginEnabled=true exit=0
[spigot-1.7.10] command=/lazarus responded=true response="------------------------------------------\n Lazarus core made by: qIooIp\n Plugin version: 1.4.6\n------------------------------------------"
```

`player_cli` contra Paper 1.8.8 arrancado con `server.js` y JAR legado (`exit 0`, parada del servidor `exitCode=0`):

```bash
cd verification/real_server
node player_cli.js --version 1.8.8 --username CliProbe \
  --command /lazarus --rcon-command list --stop-server \
  --trace /home/andresq/IdeaProjects/Redbird/verification/out/real_server/player-cli-paper.json
```

Resultado: `/lazarus` respondió con el bloque de versión `1.4.6` (4 mensajes), RCON `list` devolvió `1/20` con `CliProbe` conectado, RCON `stop` devolvió `Stopping the server`, el servidor terminó con código 0 y la traza quedó en `verification/out/real_server/player-cli-paper.json`. Al finalizar no quedaron servidores Java de los escenarios ni del smoke en ejecución.

## Cómo agregar escenarios

1. Definir el escenario en `verification/scenarios/kits/scenarios.js` con `scenario(id, description, { config, players, files, steps })`. Los helpers disponibles son `connect`, `disconnect`, `chat`, `rcon`, `tab`, `state`, `stop`, `restart` y `grant`.
2. Declarar jugadores (`{ name, op }`). Los no op parten sin permisos; otorgar nodos explícitamente con `grant` (`rbh perm`) y recordar que se limpian al desconectar. Mantener nombres estables porque aparecen en las trazas.
3. Preferir configuración por overrides (`config`) y archivos de fixture (`files`) antes que depender de datos del servidor de pruebas. `COMMANDS_COOLDOWN=0` ya se aplica siempre.
4. Diseñar pasos cuyo resultado sea determinista: comandos y valores fijos, esperar eventos con `waitForChat` o `waitForQuiet` en lugar de sleeps arbitrarios, usar `rbh inventory` para inventarios y `state` para archivos. Evitar timestamps, coordenadas, tiempos restantes variables o salidas dependientes de concurrencia.
5. Probar primero en un directorio temporal y ambos servidores, por ejemplo:
   ```bash
   node verification/scenarios/runner.js --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
     --server paper-1.8.8,spigot-1.7.10 --scenario nuevo,existente --write-golden \
     --golden-dir /tmp/golden-nuevo --out-dir /tmp/out-nuevo
   ```
   Ejecutar al menos dos veces en modo comparación (`--golden-dir /tmp/golden-nuevo`, sin `--write-golden`) para detectar flakiness.
6. Regenerar los dorados versionados solo con el JAR legado y de forma intencional; si un escenario cambia, regenerar su dorado en ambos servidores y revisar la nueva traza.
7. Solo si aparece una diferencia realmente volátil y no accionable, agregar un normalizador mínimo y específico en `lib/normalize.js` y documentar aquí el motivo y el alcance exacto. No normalizar mensajes completos ni diferencias semánticas. Si hay que tocar el plugin del arnés, recompilar `RedbirdHarness.jar`.

## Suite `spawnteleport`

La suite `verification/scenarios/spawnteleport/scenarios.js` contiene 4 escenarios centrados en `SpawnTeleportHandler`/`SpawnTeleportService` y `SpawnCommand`/`SpawnCommandHandler`: créditos y su descuento, teletransporte retardado, cancelaciones por movimiento/daño, ruta kitmap, teletransporte inmediato de staff por entorno, spawns ausentes y consola. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0`, `DEATHBAN.ENABLED: false`, `DEATH_SIGN.ENABLED: false` y `HEAD_DROP.ENABLED: false`; los fixtures de `utilities.yml` definen `WORLD_SPAWN` en `world|1200.5|4.0|1200.5|0.0|0.0`, `NETHER_SPAWN`/`END_SPAWN` en `1210.5`/`1220.5` o cadenas vacías.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `spawnteleport-credits-success-decrement-and-not-enough` | Créditos, delay y persistencia | Player con `SPAWN_CREDITS.INITIAL_SPAWN_CREDITS: 1`, `SPAWN_CREDITS.SPAWN_TELEPORT_DELAY: 1`; `/spawncredits check` inicial 1, `/spawn`, espera 2000 ms, `rbh where` en spawn, créditos 0, `/spawn` responde falta de créditos y `state profile` tras parada confirma `spawnCredits: 0`. |
| `spawnteleport-already-teleporting-and-cancellations` | Guardas y cancelaciones | Player con 2 créditos, delay 3 y `COMBAT_TAG.DURATION: 1`; segundo `/spawn` responde ya teletransportando, `rbh tp Player 100 4 100` cancela por movimiento y deja créditos 2, nuevo `/spawn` se cancela con `rbh damage Player 1` (emite `EntityDamageEvent` real), tras 3400 ms sigue en `world:100.500,4.000,100.500`, créditos 2 y perfil final con `spawnCredits: 2`. |
| `spawnteleport-kitmap-mode-and-staff-immediate-teleports` | Kitmap y staff | Admin op y Player con `KITMAP_MODE.ENABLED: true`, `KITMAP_MODE.SPAWN_TELEPORT_DELAY: 1` y `INITIAL_SPAWN_CREDITS: 0`; `/spawn` de Admin teletransporta directo a World, `/spawn nether` a Nether, `/spawn end` a End, argumento desconocido a World; Player sin créditos usa kitmap, espera 2000 ms y aparece en `world:1200.500,4.000,1200.500` con créditos 0. |
| `spawnteleport-missing-spawns-and-console` | Spawns ausentes y consola | Admin y Player con 1 crédito y `utilities.yml` sin spawns; `/spawn` de Player responde `Spawn for world world does not exist.` sin consumir créditos (sigue 1), Admin recibe `World`/`Nether`/`End` según argumento y `rcon spawn` devuelve la respuesta de consola sin ejecutar teletransporte. |

Notas de la suite `spawnteleport`:

- **Arnés y motor**: se añade `rbh damage <player> <amount>`, que limpia invulnerabilidad/`noDamageTicks` y llama `player.damage(amount, player)` para disparar `EntityDamageEvent` de Bukkit (el `player.damage(double)` directo no lo emite). `rbh tp`, `rbh where`, `state profile`, `wait`, `chat` y `rcon` existentes cubren el resto.
- **Resultados VPS y formato confirmado**: 8 dorados del legado generados sin diferencias entre servidores (Paper 43,5 s, Spigot 44,9 s, total 88,4 s; `cross-server-diffs: []`). Se confirmaron mensajes de inicio/ya teletransportando/cancelación por movimiento y daño, textos de spawn inexistente (`world` crudo para jugador y `World`/`Nether`/`End` para staff), teletransporte kitmap y descuento persistido de créditos. El daño por entidad activa CombatTag, por eso el escenario fija `COMBAT_TAG.DURATION: 1` y espera 3400 ms antes de `/spawncredits check`; los mensajes de salida/entrada de Wilderness/Warzone en `rbh tp` provienen de los listeners de facciones y son idénticos en ambos servidores.
- **Estado de dorados**: 8 dorados versionados en `verification/scenarios/spawnteleport/golden/` (4 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite spawnteleport --list

node verification/scenarios/runner.js --suite spawnteleport \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite spawnteleport \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `endportal`

La suite `verification/scenarios/endportal/scenarios.js` contiene 2 escenarios centrados en `EndPortalHandler`/`EndPortalService` y `EndPortalCommand`/`EndPortalCommandHandler`: permiso, varita de selección, validaciones y creación de portal. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0`, `DEATHBAN.ENABLED: false`, `DEATH_SIGN.ENABLED: false` y `HEAD_DROP.ENABLED: false`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `endportal-command-permissions-and-invalid-selections` | Comando, varita y rollbacks | Admin op y Player; `/endportal` de Player denegado, `rcon endportal` ejecutado, Admin recibe varita `GOLD_HOE` en slot 0 (`§cSelection Wand`), clic sobre `STONE` da `NOT_END_PORTAL_FRAME`, primer marco fija posición uno, segundo marco a distancia 1 da `SELECTION_TOO_BIG_OR_SMALL`, marco en `Y` distinta da `WRONG_ELEVATION`, retoggle de Admin deja una sola varita y conceder `lazarus.endportal` a Player le permite obtener otra. |
| `endportal-valid-selection-converts-region-and-removes-wand` | Conversión válida y limpieza | Admin op; marcos en `(1200,5,1200)` y `(1202,5,1202)` con `STONE` en centro y bloque externo en `(1203,5,1200)`; clics izquierdo/derecho crean portal en todo el rectángulo 3×3, preservan ambos marcos, convierten centro/bordes a `ENDER_PORTAL`, dejan intacto el bloque exterior, `rbh inventory` queda vacío y un clic posterior ya no se cancela (`cancelled=false`, `useInteractedBlock=ALLOW`). |

Notas de la suite `endportal`:

- **Arnés y motor**: sin cambios; se usan `rbh interact`, `rbh setblock`, `rbh block`, `rbh hold`, `rbh inventory` y `rbh perm` existentes.
- **Resultados VPS y formato confirmado**: 4 dorados del legado generados sin diferencias entre servidores (Paper 22,7 s, Spigot 23,3 s, total 45,9 s; `cross-server-diffs: []`). Se confirmaron mensajes de permiso, selector añadido, ubicación uno/dos, marco inválido, tamaño y elevación; el nombre con color de la varita se muestra como `§cSelection Wand` en inventario y `\u00A7cSelection Wand` en `hold`. La salida RCON de `endportal` en consola queda vacía en la traza; la rama de mensaje a consola está cubierta por unitarias.
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/endportal/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite endportal --list

node verification/scenarios/runner.js --suite endportal \\
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \\
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite endportal \\
  --plugin-jar target/Lazarus.jar \\
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `reboot`

La suite `verification/scenarios/reboot/scenarios.js` contiene 2 escenarios centrados en `RebootHandler`/`RebootService` y `RebootCommand`/`RebootCommandHandler`: permisos, usage, duración, broadcasts, cancelación y alias. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0`, `DEATHBAN.ENABLED: false`, `DEATH_SIGN.ENABLED: false` y `HEAD_DROP.ENABLED: false`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `reboot-command-permissions-usage-start-already-and-cancel` | Comando, permisos y cancelación | Admin op y Player; Player sin permiso recibe denegación, tras `rbh perm` obtiene usage en `/reboot`, subcomando desconocido, `start` sin duración, `cancel`/`stop` no activo e duración inválida; `/reboot start 60` difunde `Server rebooting in 1 minute` a ambos, Admin recibe ya reiniciando, `/reboot cancel` difunde cancelación, segunda cancelación da no activo, espera 1200 ms y confirma que no quedan broadcasts. |
| `reboot-duration-formats-aliases-extra-args-and-op-bypass` | Formatos, alias y RCON | Admin op y Player con permiso; `rcon reboot` captura usage por consola, `/reboot start 75 extra` difunde `1 minute 15 seconds`, Admin con `STOP extra` cancela por bypass de op, `CaNcEl` ya no activo, `/reboot start 1h` difunde `1 hour`, cancelación, espera 1200 ms y cancelación final no activa. |

Notas de la suite `reboot`:

- **Arnés y motor**: sin cambios; se usan `rbh perm`, chat, RCON, `wait` existentes.
- **Resultados VPS y formato confirmado**: 4 dorados del legado generados sin diferencias entre servidores (Paper 24,6 s, Spigot 24,7 s, total 49,3 s; `cross-server-diffs: []`). Los broadcasts de cuenta atrás se capturan en los pasos de chat de ambos bots; las duraciones se formatean como `1 minute`, `1 minute 15 seconds` y `1 hour`; el usage por RCON incluye los códigos de color. No se inicia un reinicio hasta cero para no apagar el fixture.
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/reboot/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite reboot --list

node verification/scenarios/runner.js --suite reboot \\
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \\
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite reboot \\
  --plugin-jar target/Lazarus.jar \\
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `potionlimiter`

La suite `verification/scenarios/potionlimiter/scenarios.js` contiene 2 escenarios centrados en `PotionLimiterHandler`/`PotionLimiterService` mediante `rbh consume` y `limiters.yml`. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0`, `DEATHBAN.ENABLED: false`, `DEATH_SIGN.ENABLED: false` y `HEAD_DROP.ENABLED: false`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `potionlimiter-default-limits-consume-and-hand-clearing` | Límites por defecto | Player; `rbh give POTION`/`hold`/`consume` e `inventory`: Slow I `8202` permitida y conserva inventario; Slow extendida `8266` denegada, mensaje y mano vaciada; dato `8234` permitido según mapeo legacy; Strength `8201` denegada por nivel 0; agua `0` permitida (sin tocar inventario); Poison I `8196` permitida; Poison extendida `8260` denegada y limpia mano. |
| `potionlimiter-custom-limits-extended-levels-and-disabled` | Límites personalizados | Player con `limiters.yml` completo propio: `SLOW LEVEL 2 EXTENDED true`, `INCREASE_DAMAGE -1`, `POISON LEVEL 0 EXTENDED true`; Slow extendida `8266` y `8234` permitidas, Strength `8201` permitida por `-1`, Poison `8196` y extendida `8260` denegadas con mensaje y mano vaciada. |

Notas de la suite `potionlimiter`:

- **Arnés y motor**: sin cambios; se usan `rbh clear`, `give`, `hold`, `consume`, `inventory` y `wait` existentes. `rbh consume` construye un `PlayerItemConsumeEvent` sintético con `ItemStack(POTION, 1, data)`; el inventario solo cambia cuando el handler denegado limpia la mano.
- **Resultados VPS y formato confirmado**: 4 dorados del legado generados sin diferencias entre servidores (Paper 27,3 s, Spigot 27,6 s, total 54,9 s; `cross-server-diffs: []`). Se confirmó que el dato `8234` es permitido por el mapeo legacy de efectos pese a su codificación de nivel II; se documenta como rareza y no se corrige. Los mensajes de denegación muestran `This potion effect is disabled!`.
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/potionlimiter/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite potionlimiter --list

node verification/scenarios/runner.js --suite potionlimiter \\
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \\
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite potionlimiter \\
  --plugin-jar target/Lazarus.jar \\
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `kitmap`

La suite `verification/scenarios/kitmap/scenarios.js` contiene 2 escenarios centrados en el `KitmapHandler`/`KitmapService` en modo kitmap: drop en safezone, spawn de primer ingreso y recompensa de muerte. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0`, `DEATHBAN.ENABLED: false`, `DEATH_SIGN.ENABLED: false`, `HEAD_DROP.ENABLED: false`, `KITMAP_MODE.ENABLED: true`, `KITMAP_CLEAR_ITEMS.ENABLED: false` y `KITMAP_KILLSTREAK.ENABLED: false`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `kitmap-safezone-item-drop-denied-and-outside-allowed` | Drop en safezone y wilderness | Player con fixture `SpawnFaction`/claim `0..63`; `rbh tp Player 16 4 16` dentro de safezone, `rbh drop Player` cancelado con mensaje `You cannot drop items in safezone during kitmap mode!` e inventario conserva la piedra; tras `rbh tp Player 2000 4 2000`, drop permitido y inventario vacío. |
| `kitmap-first-join-spawn-drop-flag-off-and-kill-reward` | Spawn, flag de drop y recompensa | Player y Victim con `KITMAP_MODE.DISABLE_ITEM_DROP_IN_SAFEZONE: false`, `KITMAP_KILL_REWARD.ENABLED: true`, `KITMAP_KILL_REWARD.COMMANDS: ["give <player> 1"]` y `WORLD_SPAWN: world|16.5|4.0|16.5`; ambos aparecen en `world:16.500,4.000,16.500`, drop dentro de safezone permitido, teletransporte a wilderness (`Player 2000,4,2000`, `Victim 2000,4,2002`), `rbh attack Player Victim` dispara la recompensa y el inventario de Player contiene 64 de piedra. |

Notas de la suite `kitmap`:

- **Arnés y motor**: sin cambios; se usan `rbh tp`, `give`, `hold`, `drop`, `attack`, `inventory`, `where` y fixtures de facciones/claims/utilities existentes.
- **Resultados VPS y formato confirmado**: 4 dorados del legado generados sin diferencias entre servidores (Paper 17,4 s, Spigot 18,5 s, total 35,9 s; `cross-server-diffs: []`). El spawn inicial por defecto del fixture está fuera del claim `0..63`, por eso el primer escenario teletransporta a `16,4,16`; en el segundo el primer ingreso usa `WORLD_SPAWNS` dentro de safezone. El ataque dentro de safezone es cancelado por facciones, así que el escenario mueve ambos jugadores a wilderness antes de matar; `/give Player 1` entrega 64 de piedra según Spigot. La regresión del escenario kitmap de `spawnteleport` confirma el orden de mensajes de ingreso al registrar el listener después de `HandlerManager`.
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/kitmap/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite kitmap --list

node verification/scenarios/runner.js --suite kitmap \\
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \\
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite kitmap \\
  --plugin-jar target/Lazarus.jar \\
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `portal`

La suite `verification/scenarios/portal/scenarios.js` contiene 2 escenarios centrados en `PortalHandler`/`PortalService`, usando el nuevo comando `rbh portal` para emitir `PlayerPortalEvent` desde el mundo normal. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0`, `DEATHBAN.ENABLED: false`, `DEATH_SIGN.ENABLED: false` y `HEAD_DROP.ENABLED: false`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `portal-translation-end-spawn-and-empty-target` | Traducción y End spawn | Player con `NETHER_PORTAL_POSITION_TRANSLATION.ENABLED: true`, `VALUE: 2` y `END_SPAWN: world|80.5|70.0|90.5`; `rbh portal` `NETHER_PORTAL` desde `(100,65,200)` a `(0,64,0)` deja destino `world:50.000,65.000,100.000`; `END_PORTAL` deja `world:80.500,70.000,90.500`; causa `PLUGIN` mantiene destino `world:5.000,64.000,6.000`. |
| `portal-spawn-claim-and-translation-disabled` | Claim Spawn y fallback | Player con flag de traducción desactivado, fixture `SpawnFaction`/claim `0..63` y `NETHER_SPAWN: world|12.5|70.0|13.5`, `END_SPAWN: ""`; `NETHER_PORTAL` desde fuera `(100,64,100)` mantiene destino `world:1.000,64.000,1.000`; desde dentro `(10,64,10)` usa `world:12.500,70.000,13.500`; `END_PORTAL` sin spawn cae al spawn del mundo `world:193.000,4.000,-387.000`. |

Notas de la suite `portal`:

- **Arnés y motor**: se añade `rbh portal <player> <cause> <fromX> <fromY> <fromZ> <toX> <toY> <toZ>`, que construye un `PlayerPortalEvent` en `world` con el `TravelAgent` nulo y devuelve `portal player=... cause=... cancelled=... travelAgent=... to=...`. El constructor con agente nulo hace que `useTravelAgent()` sea siempre falso en la traza; el destino es la evidencia observable en servidor real.
- **Resultados VPS y formato confirmado**: 4 dorados del legado generados sin diferencias entre servidores (Paper 13,7 s, Spigot 13,4 s, total 27,1 s; `cross-server-diffs: []`). Se confirmaron la división X/Z por 2, `END_SPAWN`, causa desconocida intacta, claim `SpawnFaction` en Nether, destino intacto fuera de claim con flag apagado y fallback al spawn del mundo.
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/portal/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite portal --list

node verification/scenarios/runner.js --suite portal \\
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \\
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite portal \\
  --plugin-jar target/Lazarus.jar \\
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `entitylimiter`

La suite `verification/scenarios/entitylimiter/scenarios.js` contiene 2 escenarios centrados en `EntityLimiterHandler`/`EntityLimiterService` mediante los comandos nuevos del arnés `rbh spawn` y `rbh entitycount`. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0`, `DEATHBAN.ENABLED: false`, `DEATH_SIGN.ENABLED: false` y `HEAD_DROP.ENABLED: false`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `entitylimiter-default-allows-spawns` | Todo permitido | Player; en el chunk del spawn (`193,-387`) `rbh spawn COW/CHICKEN/BOAT ... keep` devuelve `alive=true kept=true` y `rbh entitycount Player 5 <TYPE>` devuelve 1 para cada tipo. |
| `entitylimiter-custom-disables-chicken-and-boat` | Tipos deshabilitados | Player con `limiters.yml` completo donde `ENTITY_LIMITER.CHICKEN: false` y `BOAT: false`; `COW` sigue `alive=true` y cuenta 1, mientras `CHICKEN` y `BOAT` devuelven `alive=false kept=false` y cuentan 0. |

Notas de la suite `entitylimiter`:

- **Arnés y motor**: se añaden `rbh spawn <type> <x> <y> <z> [keep]` (invoca `world.spawnEntity`, informa `type`, `entity`, `alive`, `kept` y elimina la entidad si no se pide `keep`) y `rbh entitycount <player> <radius> <type>` (cuenta entidades vivas del tipo cerca del jugador). Las entidades se crean en el chunk ya cargado del spawn porque `world.spawnEntity` en un chunk no cargado marca la entidad muerta; los intentos en `100,100` tras teletransporte dieron `alive=false` para todos y no se usaron como dorados.
- **Resultados VPS y formato confirmado**: 4 dorados del legado generados sin diferencias entre servidores (Paper 14,2 s, Spigot 15,3 s, total 29,5 s; `cross-server-diffs: []`). El archivo por defecto permite `COW`, `CHICKEN` y `BOAT`; el personalizado deshabilita `CHICKEN` y `BOAT` y solo `COW` queda viva.
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/entitylimiter/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite entitylimiter --list

node verification/scenarios/runner.js --suite entitylimiter \\
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \\
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite entitylimiter \\
  --plugin-jar target/Lazarus.jar \\
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `minecartelevator`

La suite `verification/scenarios/minecartelevator/scenarios.js` contiene 2 escenarios centrados en `MinecartElevatorHandler`/`MinecartElevatorService` mediante el nuevo comando `rbh vehicle`. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0`, `DEATHBAN.ENABLED: false`, `DEATH_SIGN.ENABLED: false` y `HEAD_DROP.ENABLED: false`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `minecart-elevator-enter-exit-and-combat-denial` | Entrada, salida y combate | Player con `MINECART_ELEVATOR` default; `FENCE_GATE` en `(194,5,-389)` y `STONE` en `(194,6,-389)`; `enter` devuelve `cancelled=true` y `where=world:194.500,7.000,-388.500`; tras teletransportar a `(193,4,-387)`, `exit` programa el teletransporte síncrono y `wait 250` + `where` confirma `world:194.500,7.000,-388.500`; `rbh damage Player 1` activa combat tag y el siguiente `enter` se cancela con mensaje `Elevator is disabled while in combat!` sin mover al jugador. |
| `minecart-elevator-no-valid-location-combat-flag-off-and-non-gate` | Sin destino, flag de combate y bloque inválido | Player con `MINECART_ELEVATOR.DISABLED_IN_COMBAT: false`; fence gate sin bloque sólido encima, `rbh damage`, `enter` devuelve `cancelled=true` y mensaje vacío (`MINECART_ELEVATOR_NO_VALID_LOCATION` es `""` por defecto) sin mover; `enter` sobre `STONE` en `(195,5,-389)` devuelve `cancelled=false` y no mueve. |

Notas de la suite `minecartelevator`:

- **Arnés y motor**: se añade `rbh vehicle <player> <enter|exit> <x> <y> <z>`, que crea un `Minecart` real en el bloque, activa sneaking temporalmente en `enter`, dispara el evento real, restaura el estado, elimina el carrito y reporta `cancelled` y `where`.
- **Resultados VPS y formato confirmado**: 4 dorados del legado generados sin diferencias entre servidores (Paper 16,1 s, Spigot 17,0 s, total 33,1 s; `cross-server-diffs: []`). Se confirmaron el teleport a `y+2`, la salida síncrona diferida, la denegación por combat tag con evento cancelado, el mensaje vacío de no ubicación, el flag de combate desactivado y el bloque no fence gate ignorado.
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/minecartelevator/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite minecartelevator --list

node verification/scenarios/runner.js --suite minecartelevator \\
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \\
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite minecartelevator \\
  --plugin-jar target/Lazarus.jar \\
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `mobstack`

La suite `verification/scenarios/mobstack/scenarios.js` contiene 2 escenarios centrados en `MobStackHandler`/`MobStackService`. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0`, `DEATHBAN.ENABLED: false`, `DEATH_SIGN.ENABLED: false` y `HEAD_DROP.ENABLED: false`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `mobstack-enabled-stack-and-unstack-on-death` | Apilado y desapilado | Player con `MOB_STACK.ENABLED: true`; `rbh spawn COW 194 4 -387 keep` y `rbh living` muestra una vaca sin nombre; `rbh stack COW 195 4 -387` dispara `CreatureSpawnEvent` natural y deja `spawnedAlive=false`; `rbh living` muestra una vaca `name=§cx2;visible=true;dead=false`; `rbh killliving` dispara muerte y `rbh living` muestra `§cx1` viva y `§cx2` muerta. |
| `mobstack-disabled-leaves-entities-separate` | Modo deshabilitado | Player con `MOB_STACK.ENABLED: false`; tras `spawn` y `stack` quedan dos vacas `name=-;visible=false;dead=false`; tras matar una, la otra sigue sin nombre y la muerta permanece en la lista (`dead=true`). |

Notas de la suite `mobstack`:

- **Arnés y motor**: se añaden `rbh stack <type> <x> <y> <z>` (crea entidad con `spawnEntity` y dispara `CreatureSpawnEvent` con razón `NATURAL`), `rbh living <player> <radius>` y `rbh killliving <player> <radius> <type>` (daña la entidad viva de menor id). En `rbh living` el nombre se consulta tras castear a `LivingEntity` para compatibilidad runtime 1.7.
- **Resultados VPS y formato confirmado**: 4 dorados del legado generados sin diferencias entre servidores (Paper 14,8 s, Spigot 14,7 s, total 29,4 s; `cross-server-diffs: []`). Se confirmó el nombre rojo `§cx2`/`§cx1` visible, la eliminación de la entidad apilada, la creación de la nueva vaca al morir y la ausencia total de apilado con el flag apagado.
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/mobstack/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite mobstack --list

node verification/scenarios/runner.js --suite mobstack \\
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \\
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite mobstack \\
  --plugin-jar target/Lazarus.jar \\
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `rankannouncer`

La suite `verification/scenarios/rankannouncer/scenarios.js` contiene 3 escenarios centrados en `RankAnnouncerHandler`/`RankAnnouncerService` usando `rbh rankannounce`. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0`, `DEATHBAN.ENABLED: false`, `DEATH_SIGN.ENABLED: false` y `HEAD_DROP.ENABLED: false`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `rankannouncer-default-permissions-order-and-op-exclusion` | Rangos por defecto y permisos | Admin op, Player, Ruby y Stranger; Admin y Player reciben permiso `supreme`, Ruby `ruby`; `rbh rankannounce` difunde a los cuatro online `Online donators: (Supreme) Player, (Ruby) Ruby` (Admin op quedó excluido como donante, Stranger sin permiso también); tras revocar `supreme` a Player, el segundo anuncio muestra solo `(Ruby) Ruby`. |
| `rankannouncer-custom-config-multiple-permissions` | Configuración personalizada | Player con `ONLINE_RANK_ANNOUNCER.1/2.PERMISSION` y `RANK_PREFIX` personalizados y ambos permisos; el anuncio muestra `Online donators: [ONE] Player, [TWO] Player`, incluyendo al mismo jugador una vez por rango. |
| `rankannouncer-disabled-skips-announcement` | Modo desactivado | Player con `ONLINE_RANK_ANNOUNCER_ENABLED: false`; `rbh rankannounce` devuelve `rankannounce active=false result=skipped` y no envía mensajes. |

Notas de la suite `rankannouncer`:

- **Arnés y motor**: se añade `rbh rankannounce`, que invoca por reflexión el anuncio del handler legado o de `rankAnnouncerModule.announceNow()` en Redbird según `isActive()`, devolviendo `active=true result=sent` o `active=false result=skipped`. Evita depender del temporizador de 600 s.
- **Resultados VPS y formato confirmado**: 6 dorados del legado generados sin diferencias entre servidores (Paper 20,6 s, Spigot 22,3 s, total 42,9 s; `cross-server-diffs: []`). Los mensajes de plantilla incluyen las líneas vacías y el texto de tienda; el color de los prefijos se traduce a códigos `§` y se conserva el orden de la sección.
- **Estado de dorados**: 6 dorados versionados en `verification/scenarios/rankannouncer/golden/` (3 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite rankannouncer --list

node verification/scenarios/runner.js --suite rankannouncer \\
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \\
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite rankannouncer \\
  --plugin-jar target/Lazarus.jar \\
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `eotw`

La suite `verification/scenarios/eotw/scenarios.js` contiene 3 escenarios centrados en `EotwHandler`/`EotwCommand` y su módulo. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0`, `DEATHBAN.ENABLED: false`, `DEATH_SIGN.ENABLED: false` y `HEAD_DROP.ENABLED: false`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `eotw-commands-permissions-and-missing-koth` | Comando, permisos y koth ausente | Admin op y Player; Player recibe `lazarus.eotw`; `/eotw` muestra usage, `/eotw stop` responde `not active`, `/eotw start 5` desde jugador responde consola-only, argumentos extra muestran usage; con proxy de consola `eotw stop/start` responden `not active`, `usage`, duración inválida con prefijo de kit y `NO_EOTW_KOTH`; `rbh eotwstart` sin koth envía el aviso solo a Admin (`lazarus.staff`); `rbh eotw` muestra `active=false timer=false koth=false`, Spawn en `safezone=true deathban=false`, sin facciones y PvP inactivo; tras revocar permiso, Player recibe `NO_PERMISSION`. |
| `eotw-timer-expiry-effects-wartime-faction-and-stop` | Inicio, efectos, facción en EOTW y parada | Admin y Player con `PVP_PROTECTION.DURATION: 3600`, koth EOTW, facción KothFaction EOTW, PlayerFaction Team y deathban de `Ghost`; `rbh eotw` inicial muestra `active=false timer=false koth=false`, Spawn `true/false`, `Team(dtr=1.10,raidable=false)` y `pvp Admin=true, Player=true`; `rbh eotwstart` inicia el koth y los mensajes de broadcast/cancelación de PvP; el estado pasa a `active=true koth=true`, Spawn `false/true`, `Team(dtr=-6.50,raidable=true)`, `pvp false`; el deathban se vacía (`entries=0`); `/f create Wartime` dispara `FactionCreateEvent` y `Wartime` aparece como `dtr=-6.50,raidable=true`; `eotw start 5` responde `already active`; `eotw stop` restaura `active=false koth=false`, Spawn `true/false`, ambas facciones a `dtr=1.10,raidable=false`, y el segundo stop responde `not active`. |
| `eotw-pretimer-cancel-zero-start-and-disabled-deathban-clear` | Pre-timer, cancelación, inicio 0 y muertebans preservados | Admin y Player con `EOTW_TIMER.CLEAR_DEATHBANS_ON_START: false`, koth EOTW, facción Team y deathban de `Ghost`; `eotw start 1` difunde el timer y al expirar `rbh eotw` muestra `active=true koth=true`, `Team(dtr=-6.50,raidable=true)`, Spawn `false/true`, mientras el deathban sigue en `entries=1`; `eotw stop` restaura estado y DTR; `eotw start 3` deja `active=false timer=true koth=false`, un segundo `eotw start 3` responde `already active`, `eotw stop` cancela y tras 3,5 s el estado sigue inactivo; `eotw start 0` difunde `TIMER_STARTED` con `0 seconds` pero deja `timer=false active=false koth=false` y el stop posterior responde `not active`. |

Notas de la suite `eotw`:

- **Arnés y motor**: se añaden `rbh eotw` (sonda por reflexión de estado activo/timer/koth, Spawn, facciones de jugador con DTR/raidable y PvP por online), `rbh console <comando>` (despacha con un `ConsoleCommandSender` proxy que captura y reenvía las respuestas al RCON) y `rbh eotwstart` (invoca directamente `startEotw(0)` para capturar difusión y mensajes de forma determinista). El remitente RCON real no supera `instanceof ConsoleCommandSender`, por lo que los comandos consola-only se ejecutan vía `rbh console`.
- **Resultados VPS y formato confirmado**: 6 dorados del legado generados sin diferencias entre servidores (Paper 39,5 s, Spigot 40,7 s, total 80,2 s; `cross-server-diffs: []`). Se confirmaron `§cx2`-style mensajes de EOTW con prefijos y colores traducidos, broadcast de inicio/parada, cancelación de PvP, limpieza/preservación de deathbans, DTR mínimo/máximo y el efecto `eotw start 0` sin temporizador.
- **Estado de dorados**: 6 dorados versionados en `verification/scenarios/eotw/golden/` (3 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite eotw --list

node verification/scenarios/runner.js --suite eotw \\
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \\
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite eotw \\
  --plugin-jar target/Lazarus.jar \\
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `combatlogger`

La suite `verification/scenarios/combatlogger/scenarios.js` contiene 3 escenarios centrados en `CombatLoggerHandler` y su módulo. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0`, `DEATHBAN.ENABLED: false`, `DEATH_SIGN.ENABLED: false` y `HEAD_DROP.ENABLED: false`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `combatlogger-spawn-timer-removal-and-kickall` | Spawn, expiración y kickall | Admin y Player en `193,4,-387` con `COMBAT_LOGGER.TIME: 2`; antes de salir `rbh living Admin 10` ve al Player; al desconectar aparece `living type=SKELETON;name=§7(CombatLogger) §cPlayer;visible=true;dead=false`; tras 2,6 s `count=0`; al reconectar y ejecutar Admin `/kickall test`, Player es expulsado (`test`) y `rbh living` queda en `count=0`. |
| `combatlogger-rejoin-restores-health-and-location` | Rejoin restaura estado | Admin y Player en `193,4,-387` con `COMBAT_LOGGER.TIME: 30`; salud inicial `20.0`, `rbh damage Player 5` deja `15.0`; al salir aparece el esqueleto; al reconectar aparece `where Player world:193.500,4.000,-386.500`, `health Player ... health=15.0 max=20.0` y `rbh living Admin` ve solo `type=PLAYER`, sin esqueleto. |
| `combatlogger-pvp-protection-suppresses-until-disabled` | Supresión por PvP | Admin y Player con `PVP_PROTECTION.DURATION: 3600`; al salir con protección activa `rbh living Admin` da `count=0`; al reconectar, `rbh perm Player grant lazarus.pvp` y `/pvp enable` desactivan la protección (`You have disabled your pvp protection!`); la siguiente salida crea el esqueleto (`name=§7(CombatLogger) §cPlayer`). |

Notas de la suite `combatlogger`:

- **Arnés y motor**: se añade `rbh health <player>` (`health player=<name> health=<double> max=<double>`); `rbh living` existente muestra el esqueleto del logger con `type=SKELETON`, nombre con colores escapados y visibilidad. El escenario de rejoin usa `rbh damage` y `rbh where` existentes.
- **Resultados VPS y formato confirmado**: 6 dorados del legado generados sin diferencias entre servidores (Paper 34,6 s, Spigot 35,2 s, total 69,9 s; `cross-server-diffs: []`). Se confirmó que el esqueleto aparece en `getNearbyEntities`, que la tarea de 2 s lo elimina vía `removeCombatLogger(UUID)`, que `/kickall` no deja logger y que la protección PvP activa bloquea el spawn hasta `/pvp enable`.
- **Estado de dorados**: 6 dorados versionados en `verification/scenarios/combatlogger/golden/` (3 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite combatlogger --list

node verification/scenarios/runner.js --suite combatlogger \\
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \\
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite combatlogger \\
  --plugin-jar target/Lazarus.jar \\
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `enderpearl`

La suite `verification/scenarios/enderpearl/scenarios.js` contiene 2 escenarios centrados en `EnderPearlHandler` y su módulo. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0`, `DEATHBAN.ENABLED: false`, `DEATH_SIGN.ENABLED: false` y `HEAD_DROP.ENABLED: false`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `enderpearl-cooldown-launch-interact-refund-and-death` | Cooldown, denegación, refund y muerte | Player con `ENDER_PEARL.COOLDOWN_TIME: 30` y `REFUND_ENDER_PEARL_ON_CANCEL: true`; estado inicial `timer=false refundTag=false pearls=0`; `rbh pearl Player launch` devuelve `cancelled=false` y activa `timer=true`; `rbh interact` con perla en mano sobre piedra envía `You cannot use enderpearl for <seconds> more seconds!`; `rbh pearl Player hit normal refund` añade una perla (`pearls=2`, `refundTag=false`); `rbh kill` + `rbh respawn` dejan `timer=false` y `pearls=0`. |
| `enderpearl-disabled-cooldown-and-refund` | Cooldown y refund desactivados | Player con `COOLDOWN_ENABLED: false` y `REFUND_ENDER_PEARL_ON_CANCEL: false`; el lanzamiento no activa timer (`timer=false`), el interact no deniega ni envía mensaje, y el impacto con `refund=true` deja `refundTag=true` y `pearls=1` sin añadir perla. |

Notas de la suite `enderpearl`:

- **Arnés y motor**: se añade `rbh pearl <player> <launch|hit|state> [normal|fake|fast] [refund]`: `state` refleja por reflexión el estado de `EnderPearlTimer`, `enderpearlRefund` y número de perlas en inventario; `launch`/`hit` crean una entidad NMS `EntityEnderPearl(World, EntityLiving)` por reflexión (evitando el NPE de `World.spawnEntity(..., ENDER_PEARL)` en Paper 1.8.8 sin shooter) y disparan los eventos reales; `hit ... refund` fija la metadata `enderpearlRefund` con el plugin `Lazarus`. El mensaje de denegación se normaliza en `lib/normalize.js` (`<seconds>`).
- **Resultados VPS y formato confirmado**: 4 dorados del legado generados sin diferencias entre servidores (Paper 43,2 s con arranque lento puntual de 25 s en el segundo escenario, Spigot 18,2 s, total 61,4 s; `cross-server-diffs: []`). Se confirmó `pearl launch cancelled=false`, `timer=true` tras lanzar, el mensaje denegado normalizado, el refund normal `pearls=1→2`, la cancelación del timer al morir y el comportamiento con cooldown/refund desactivados.
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/enderpearl/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite enderpearl --list

node verification/scenarios/runner.js --suite enderpearl \\
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \\
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite enderpearl \\
  --plugin-jar target/Lazarus.jar \\
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `enchantlimiter`

La suite `verification/scenarios/enchantlimiter/scenarios.js` contiene 2 escenarios centrados en `EnchantLimiterHandler` y su módulo. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0`, `DEATHBAN.ENABLED: false`, `DEATH_SIGN.ENABLED: false` y `HEAD_DROP.ENABLED: false`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `enchantlimiter-anvil-limits-lore-and-books` | Límites, lore y libros | Player con `limiters.yml` (`DAMAGE_ALL: 1`, `FIRE_ASPECT: 0`, `PROTECTION_ENVIRONMENTAL: 2`, `ARROW_INFINITE: -1`, `DURABILITY: -1`) y `UNREPAIRABLE_ITEM_LORE: Unrepairable`; espada `DAMAGE_ALL 5` queda en `DAMAGE_ALL:1`; `FIRE_ASPECT 2` queda sin encantamiento; `DURABILITY 5` permanece; peto `PROTECTION_ENVIRONMENTAL 4` queda en 2; lore `Unrepairable` cancela con `This item is not repairable!` y mantiene `DAMAGE_ALL:5`; lore `OtherLore` reduce a `1`; libro `DAMAGE_ALL 4` queda `stored=DAMAGE_ALL:1`; libro `FIRE_ASPECT 3` queda `stored=-`; libro `DAMAGE_ALL 4` con lore `Unrepairable` actualiza a `stored=DAMAGE_ALL:1` sin cancelar. |
| `enchantlimiter-minus-one-and-unlisted-enchants-stay` | `-1` y no listados | Player con `limiters.yml` (`DAMAGE_ALL: -1`, `FIRE_ASPECT: 1`); `DAMAGE_ALL 5` permanece 5, `FIRE_ASPECT 4` queda en 1, `PROTECTION_ENVIRONMENTAL 4` no listado permanece 4, y lore `KeepLore` mantiene `DAMAGE_ALL:5` sin cancelar. |

Notas de la suite `enchantlimiter`:

- **Arnés y motor**: se añade `rbh anvil <player> <material> <enchantment> <level> [lore]`, que crea el item (libro con `EnchantmentStorageMeta` si es `ENCHANTED_BOOK`) en el slot resultado de un `Inventory` `ANVIL` y dispara un `InventoryClickEvent` real con `SlotType.RESULT` sobre una `AnvilView` propia; imprime `anvil material=... enchants=... stored=... lore=... cancelled=...`. El mensaje de lore no reparable se captura en `messages`.
- **Resultados VPS y formato confirmado**: 4 dorados del legado generados sin diferencias entre servidores (Paper 14,6 s, Spigot 15,4 s, total 30,0 s; `cross-server-diffs: []`). Se confirmaron el clamp y borrado de encantamientos, la precedencia de libros sobre lore, la cancelación con mensaje y los límites `-1`/no listados.
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/enchantlimiter/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite enchantlimiter --list

node verification/scenarios/runner.js --suite enchantlimiter \\
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \\
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite enchantlimiter \\
  --plugin-jar target/Lazarus.jar \\
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `deathmessage`

La suite `verification/scenarios/deathmessage/scenarios.js` contiene 2 escenarios centrados en `DeathMessageHandler` y su módulo. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0`, `DEATHBAN.ENABLED: false`, `DEATH_SIGN.ENABLED: false` y `HEAD_DROP.ENABLED: false`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `deathmessage-kill-attack-item-and-setting` | Ataque con ítem, mano vacía y toggle | Admin, Player y Viewer; Viewer apaga `/toggledeathmessages` (`You have toggled off death messages.`); Admin con espada de diamante en mano mata a Player con `rbh attack`: `Player[0] was slain by Admin[1] using Diamond Sword.` llega a Admin y Player y no a Viewer; Viewer lo reactiva; Player (mano vacía) mata a Admin: `Admin[1] was slain by Player[1].` llega a los tres; `rbh kill Viewer` produce `Viewer[0] died.` para los tres. |
| `deathmessage-setting-suppresses-and-restores-custom-kills` | Supresión y restauración | Admin, Player y Viewer; con el toggle apagado `rbh kill Player` muestra `Player[0] died.` solo a Admin y Player; tras reactivarlo el segundo `rbh kill Player` llega también a Viewer. |

Notas de la suite `deathmessage`:

- **Arnés y motor**: no requiere comandos nuevos; usa `rbh attack`, `rbh kill`, `rbh respawn`, `rbh give`, `rbh hold` y el comando existente `/toggledeathmessages` del módulo Settings. El mensaje se captura como mensaje de chat de cada bot; la salida RCON contiene el resultado de los comandos.
- **Resultados VPS y formato confirmado**: 4 dorados del legado generados sin diferencias entre servidores (Paper 18,4 s, Spigot 19,9 s, total 38,3 s; `cross-server-diffs: []`). Se confirmaron los formatos con kills, el ítem en mano (`Diamond Sword`), la exclusión del espectador con `deathMessages=false`, el mensaje `CUSTOM` y su restauración.
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/deathmessage/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite deathmessage --list

node verification/scenarios/runner.js --suite deathmessage \\
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \\
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite deathmessage \\
  --plugin-jar target/Lazarus.jar \\
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `subclaim`

La suite `verification/scenarios/subclaim/scenarios.js` contiene 2 escenarios centrados en `SubclaimHandler` y `SubclaimCommand`. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0`, `DEATHBAN.ENABLED: false`, `DEATH_SIGN.ENABLED: false` y `HEAD_DROP.ENABLED: false`. El fixture declara la facción `Team` (`Admin` líder, `Player` capitán y `Member` miembro) y el claim `100..120` en `world`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `subclaim-sign-permissions-and-chest-access` | Permisos, creación, apertura y rotura | Admin, Player, Member y Viewer; `/subclaim` sin permiso (`You have no permission for this command!`), grant `lazarus.subclaim` y tutorial completo; cartel de Viewer sin facción no cancelado (`You are not in a faction.`); Admin crea `[subclaim]|leader` en `110,4,110` y difunde `Player Admin created subclaimed chest at 110, 4, 110.`; apertura denegada a Member y Player y permitida a Admin; Viewer detenido por protección de claim (`You cannot do this in the territory of Team.`); bypass `lazarus.subclaim.bypass` permite abrir a Member y se revoca; rotura de cofre denegada a Member y permitida a Admin tras retirar el cartel; rotura de cartel denegada a Member y Player (ramas `leader` y `captain`) y permitida a Admin. |
| `subclaim-role-variants-default-names-and-claim-guards` | Roles, nombres por defecto y límites de claim | Admin, Player y Member; capitán denegado al crear `leader` y `coleader`; líder crea `officer` (línea final `Captains`), Member no abre y Player sí; líder crea `default` con línea vacía y la fija a `Admin`, Member no abre y Admin/Player sí; miembro crea `default` con línea `note` sin cambios ni cancelación; duplicado en el mismo cofre cancelado (`There is already a subclaim on this chest.`); cartel fuera de claim (`200,4,110`) cancelado (`Must be in your own claim!`). |

Notas de la suite `subclaim`:

- **Arnés y motor**: no requiere comandos nuevos; usa `rbh setblock`, `rbh sign` (4 líneas separadas por `|`), `rbh interact`, `rbh break` y `rbh perm` (grant/revoke). Las líneas finales del cartel, la cancelación de eventos y `useInteractedBlock` salen por RCON; los mensajes de chat/territorio se capturan por bot.
- **Resultados VPS y formato confirmado**: 4 dorados del legado generados sin diferencias entre servidores (Paper 25,5 s, Spigot 25,7 s, total 51,2 s; `cross-server-diffs: []`). Se confirmaron las líneas con colores del título (`§3Subclaim§0`) y de los roles configurados (`§cLeader`, `§aCaptains`), los mensajes de creación a los tres miembros de la facción, las denegaciones por rol y las cancelaciones de apertura/rotura.
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/subclaim/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite subclaim --list

node verification/scenarios/runner.js --suite subclaim \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite subclaim \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `sotw`

La suite `verification/scenarios/sotw/scenarios.js` contiene 2 escenarios centrados en `SotwHandler`, `SotwTimer` y `SotwCommand`. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0`, `DEATHBAN.ENABLED: false`, `DEATH_SIGN.ENABLED: false` y `HEAD_DROP.ENABLED: false`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `sotw-commands-permissions-and-timer-lifecycle` | Comandos, permisos, consola, timer, duraciones y toggles | Admin (op), Player; `SOTW_TIMER.DEFAULT_TIME: 2` y `HIDE_PLAYERS: false`; usos jugador/admin, denegaciones `start`/`stop`/`hideplayers`/`enable`, `time` sin timer, consola `sotw enable` (`This command is for player use only!`) y `sotw start`/`sotw stop`; inicio por defecto `00:02:00`, ya activo, `time` normalizado `<time>`, grant `lazarus.sotw.enable` y `enable`/`already enabled`, `stop` activo y no activo, duración inválida, `90` (`00:01:30`), `0` (`00:00:00` sin timer activo y `time`/`stop` no activos), y `hideplayers` encendido/apagado. |
| `sotw-protection-hiding-damage-and-block-break` | Visibilidad safezone, daño protegido y autoinventario | Admin, Player con claim `Spawn` safezone `100..120`; `cansee` inicial, teletransporte de Admin a safezone (Player deja de verlo y Admin sigue viendo a Player), teletransporte de Player (ambos se ocultan), salidas a wilderness (mostrado y asimetría), toggles `hideplayers` en wilderness, nueva ocultación/mostrado por teletransporte, ataque entre protegidos sin daño (`20.0`), Player habilitado contra Admin protegido sin daño, ambos habilitados con daño `1` (`19.0`), `rbh break` de `STONE` con autoinventario (`cancelled=true after=AIR`, `DIAMOND_PICKAXE` data `1` y `COBBLESTONE` en slot 1), `stop` y daño posterior (`18.0`). |

Notas de la suite `sotw`:

- **Arnés y motor**: no requiere comandos nuevos; usa `rbh tp`, `rbh cansee`, `rbh attack`, `rbh damage`, `rbh health`, `rbh give`, `rbh hold`, `rbh clear`, `rbh setblock`, `rbh break`, `rbh block`, `rbh inventory`, `rbh perm` y `rbh console`. Se usa el fixture de facción `Spawn` con claim `100..120` para la safezone.
- **Normalizador**: se añadió `SOTW_TIME_LEFT` en `verification/scenarios/lib/normalize.js`, que sustituye solo el valor dinámico de `Remaining SOTW timer time is: <time>` por `<time>` conservando prefijo y colores.
- **Rareza asíncrona del legado**: `start`/`stop`/`hideplayers` mutan visibilidad en `Tasks.async`; en los servidores reales, un `hidePlayer`/`showPlayer` que cambia el tracker desde ese hilo lanza `IllegalStateException: Asynchronous player tracker update!` y aborta la tarea. Los escenarios evitan esa ruta (ocultación/mostrado por teletransporte síncrono y toggles en wilderness sin objetivos en safezone); las pruebas unitarias cubren la rama y el comportamiento se conserva sin corregir.
- **Resultados VPS y formato confirmado**: 4 dorados del legado generados sin diferencias entre servidores (Paper 41,3 s, Spigot 42,7 s, total 84,0 s; `cross-server-diffs: []`). Se confirmaron los usos, mensajes de permiso/consola, difusión de inicio/fin, `time` normalizado, `start 0`, la visibilidad asimétrica, el daño `20.0 -> 19.0 -> 18.0` y el inventario tras la rotura (`DIAMOND_PICKAXE` data `1`, `COBBLESTONE`).
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/sotw/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite sotw --list

node verification/scenarios/runner.js --suite sotw \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite sotw \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `pvpprot`

La suite `verification/scenarios/pvpprot/scenarios.js` contiene 2 escenarios centrados en `PvpProtHandler`, `PvpProtTimer` y `PvpCommand`. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `DEATHBAN.ENABLED: false`, `DEATH_SIGN.ENABLED: false` y `HEAD_DROP.ENABLED: false`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `pvpprot-commands-and-timer-lifecycle` | Comandos, permisos, consola y ciclo del timer | Admin (op) y Player con `PVP_PROTECTION.DURATION: 3600`; `/pvp` sin permiso, grant `lazarus.pvp`, usos jugador/admin, consola `pvp` y `pvp enable` (`This command is for player use only!`), `time` activo normalizado `<time>` con argumento extra, subcomando desconocido, `enable` de Player y Admin con `You have disabled your pvp protection!`, y `time`/`enable` posteriores con `Your pvp protection is not active!`. |
| `pvpprot-protection-damage-food-portal-and-claim-teleport` | Protección de comida, ataques, portal, claims y daño | Admin y Player con `DISABLE_END_ENTRY: true`, `CAN_ENTER_OWN_CLAIM: false` y claim `Team` `1000..1020`; `rbh food Player 5` protegido da `result=20`; ataque entre protegidos cancela y avisa al atacante (`health=20.0`); `rbh portal Player END_PORTAL` desde `NORMAL` cancela con mensaje, lo suprime en el segundo portal y lo reenvía tras `wait` 3200 ms; `rbh tp Admin 1010 4 1010` con protección se cancela y `where` sigue en `193.000,4.000,-387.000`; `/pvp enable` de Admin permite el teletransporte (`1010.500,4.000,1010.500`) y avisa de salida/entrada de territorio; ataque de Admin sin protección contra Player protegido cancela con `You cannot attack Player while their pvp protection is active!`; Player protegido tampoco entra al claim; al desactivar Player, `rbh damage 1` baja a `19.0`, `rbh food 5` da `5` y el portal sin protección da `cancelled=false`. |

Notas de la suite `pvpprot`:

- **Arnés y motor**: no requiere comandos nuevos; usa `rbh perm`, `rbh food`, `rbh health`, `rbh attack`, `rbh damage`, `rbh portal`, `rbh tp`, `rbh where`, `rbh console` y el comando existente `/pvp`. Se usa el fixture de facción `Team` y claim `1000..1020`.
- **Normalizador**: se añadió `PVP_PROT_TIME_LEFT` en `verification/scenarios/lib/normalize.js`, que sustituye solo el valor dinámico de `Your pvp protection time is: <time>` por `<time>` conservando prefijo y colores.
- **Resultados VPS y formato confirmado**: 4 dorados del legado generados sin diferencias entre servidores (Paper 30,1 s, Spigot 31,1 s, total 61,2 s; `cross-server-diffs: []`). Se confirmaron los mensajes de permiso/consola, el tiempo normalizado, `food` 20 vs 5, los avisos de ataque en ambas ramas, el throttle de 3 s del portal, el bloqueo de teletransporte a claim, la salida/entrada de territorio y la salud `20.0 -> 19.0`.
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/pvpprot/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite pvpprot --list

node verification/scenarios/runner.js --suite pvpprot \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite pvpprot \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `dynamic`

La suite `verification/scenarios/dynamic/scenarios.js` contiene 2 escenarios centrados en `DynamicEventHandler` y su módulo. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0`, `DEATHBAN.ENABLED: false`, `DEATH_SIGN.ENABLED: false` y `HEAD_DROP.ENABLED: false`.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `dynamic-sign-color-interact-glitch-and-bottle` | Color de carteles, interacción glitch y botella | Admin (op), Player; `REMOVE_EMPTY_BOTTLE_ON_POTION_USE: true`; `rbh sign ... raw &aHello|&bWorld||` sin permiso conserva `&`; grant `lazarus.sign.color` lo traduce a `§aHello|§bWorld||` y `signlines` lo confirma; op traduce `&cAdmin|line2||`; BOW en valla cancela clic derecho (`cancelled=true useInteractedBlock=DENY`) y no clic izquierdo; DIAMOND_SWORD cancela; STICK no cancela; poción `POTION` data `8202` (Slow I permitida): dos `rbh consume` dejan la pila 2→1→0; agua data `0` no se elimina. |
| `dynamic-join-quit-messages-and-respawn-spawn` | Ingreso, salida y reaparición | Admin, Player y Staff con `utilities.yml` `WORLD_SPAWN: world\|20.5\|4.0\|20.5...`; bienvenidas con `<rankPrefix>` vacío; `[Join] Admin` para op; grant `lazarus.staff` a Player y `disconnect` muestra `[Quit] Player`; rejoin muestra `[Join] Player`; `rbh kill Player` y `rbh respawn Player` dejan `where` en `world:20.500,4.000,20.500`. |

Notas de la suite `dynamic`:

- **Arnés y motor**: se añadió el modo opcional `raw` a `rbh sign <player> <x> <y> <z> raw <líneas>` para no traducir `&` antes de disparar `SignChangeEvent`; sin `raw` se conserva la traducción previa. Se usan además `rbh signlines`, `rbh setblock`, `rbh give`, `rbh clear`, `rbh hold`, `rbh interact`, `rbh consume`, `rbh inventory`, `rbh perm`, `rbh kill`, `rbh respawn` y `rbh where`. No se añadió normalizador.
- **Resultados VPS y formato confirmado**: 4 dorados del legado generados sin diferencias entre servidores (Paper 27,1 s, Spigot 27,9 s, total 55,0 s; `cross-server-diffs: []`). Se confirmaron las líneas `raw`/traducidas, las cancelaciones de interacción por ítem/acción, la retirada de pociones permitidas, los mensajes de unión/salida y el destino de reaparición configurado.
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/dynamic/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite dynamic --list

node verification/scenarios/runner.js --suite dynamic \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite dynamic \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `chat`

La suite `verification/scenarios/chat/scenarios.js` contiene 2 escenarios centrados en `ChatService`/`ChatModule` y `LffCommandHandler`. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0`, `DEATHBAN.ENABLED: false` y `CHAT_FORMAT.ENABLED: true`.

| ID | Propósito | Cobertura |
|---|---|---|
| `chat-global-format-colors-visibility-and-staff` | Formato global, colores, visibilidad, ignore y staff | `Admin`, `Player`, `Private`, `Ignorer`, `Staff`; formato por defecto, mensaje `&a` sin permiso literal y con `lazarus.chat.color` traducido, filtros `settings`/ignore, bypass de visibilidad para emisor con `lazarus.staff` y permiso de color. |
| `chat-faction-format-and-lff-command` | Formato de facción y `/lff` | `Player` líder y `Member` capitán de `Team`; `§aTeam` para miembros y `§cTeam` para `Admin`/`Staff`, denegación de `/lff` por permiso/facción/consola y difusión de tres líneas con `lazarus.lff`. |

Notas de la suite `chat`:

- **Arnés y motor**: no requiere cambios de arnés ni normalizador nuevo; usa `connect`, `chat`, `rcon`, `rbh perm` y `stop`. El cooldown activo de `/lff` no se dispara en escenarios porque `<seconds>` es dinámico; queda cubierto en pruebas unitarias.
- **Resultados VPS**: dorados del legado 4/4 GOLDEN en 55,5 s; control legado 4/4 PASS en 56,6 s; JAR integrado (`sha256 8e43aba9f6a36e9dd430dcd0049602e7b046f89f73918d4474fa08791f829f6a`) 4/4 PASS en 78,1 s (Paper 32,3 s, Spigot 45,8 s). `mvn test` en la VPS: 2151/2151.
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/chat/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite chat --list

node verification/scenarios/runner.js --suite chat \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite chat \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `staffcommands`

La suite `verification/scenarios/staffcommands/scenarios.js` contiene 3 escenarios centrados en los 16 comandos migrados a `modules/staffcommands`. Por defecto fija los valores habituales de aislamiento y `COMMANDS_COOLDOWN: 0`.

| ID | Propósito | Cobertura |
|---|---|---|
| `staffcommands-usage-permissions-history-and-tab` | Permisos, usos, historiales y tabulación | Denegaciones sin permiso de los 16 comandos, guardas de consola, usos y errores, `customtimer`, `lastdeaths`/`lastkills` con fixture de perfil, `setreclaim`, `sale` con `00:00`, `exit`/`setexit`/`setspawn`, `timer`, `viewdistance`, `staffscoreboard` y tabulación con permisos/fallback de jugadores. |
| `staffcommands-inventory-teleports-and-sale-lifecycle` | Inventario, teletransportes y ventas | `copyinv`/`cpi`, `setexit nether`/`end`, `exit` por defecto a End, `setspawn world`, `timers.yml` con `SaleTimer`/`KeySaleTimer` activos, parada y difusión, y persistencia tras `restart`. |
| `staffcommands-hardreset-branches-and-state` | Ramas de `hardreset` | `playerfactions`, `timers`, `userdata`, `deathbans` y `leaderboards` con estado JSON/perfil antes y después de parar. |

Notas de la suite `staffcommands`:

- **Arnés y motor**: no requiere cambios de arnés ni normalizador nuevo. Evita salidas dinámicas (`/lag` y `/playtime` exitosos, `/sale` con duración positiva y `/timer` con `PVPPROT` quedan en unitarias).
- **Resultados VPS**: dorados del legado 6/6 GOLDEN; control legado 6/6 PASS en 181,4 s; JAR integrado (`sha256 0a86aea7bab5af189f6860a31cfca3c3783c34ba462aa5ce2bb40f8beae00bed`) 6/6 PASS en 164,3 s (Paper 81,5 s, Spigot 82,9 s). `mvn test` en la VPS: 2298/2298.
- **Estado de dorados**: 6 dorados versionados en `verification/scenarios/staffcommands/golden/` (3 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite staffcommands --list

node verification/scenarios/runner.js --suite staffcommands \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite staffcommands \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `topcommands`

La suite `verification/scenarios/topcommands/scenarios.js` contiene 4 escenarios centrados en los 11 comandos superiores migrados a `modules/topcommands`. Por defecto fija los valores habituales de aislamiento y `COMMANDS_COOLDOWN: 0`.

| ID | Propósito | Cobertura |
|---|---|---|
| `topcommands-coords-help-miner-lazarus-permissions` | Coordenadas, ayuda, efectos de minero y `/lazarus` | Permisos/op/no-op, ayuda, coordenadas, `MinerEffects` y recarga de `Lazarus` con mensajes constantes. |
| `topcommands-focus-unfocus-telllocation-faction` | Foco y ubicación de facción | Facciones/claims de fixture, `/focus`, `/unfocus` y `/telllocation`. |
| `topcommands-report-request-spawncredits-permissions` | Reportes, peticiones y créditos | `REPORT/REQUEST_COOLDOWN=0`, permisos y `SPAWN_CREDITS.INITIAL`. |
| `topcommands-list-vanish-show-and-disabled-command` | Lista, vanish y comando deshabilitado | `LIST_COMMAND.*`, vanish de staff y `DISABLED_LAZARUS_COMMANDS`. |

Notas de la suite `topcommands`:

- **Arnés y motor**: sin cambios de arnés ni normalizador nuevo. Los dorados del legado y el JAR integrado son idénticos entre servidores.
- **Resultados VPS**: dorados del legado 8/8 GOLDEN; control legado 8/8 PASS en 157,4 s; JAR integrado (`sha256 3ae62bb39cce208bc0651773f2052d4208304d9922dd12e5c541b6822aa0d492`) 8/8 PASS en 145,2 s (Paper 72,0 s, Spigot 73,2 s). `mvn test` en la VPS: 2401/2401.
- **Estado de dorados**: 8 dorados versionados en `verification/scenarios/topcommands/golden/` (4 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite topcommands --list

node verification/scenarios/runner.js --suite topcommands \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite topcommands \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `factions`

La suite `verification/scenarios/factions/scenarios.js` contiene 3 escenarios centrados en el núcleo y la persistencia de Facciones (ADR 0080), todavía con los comandos y listeners legados ejecutando contra la fachada.

| ID | Propósito | Cobertura |
|---|---|---|
| `factions-commands-roles-relations-chat` | Ciclo de vida, roles, relaciones y chat | Crear/duplicado, invite/join, promote/demote, kick, leave, rejoin, rename, open, ally/accept/already/unally, focus/unfocus, friendlyfire, announcement, modos de chat, chat de facción, permiso denegado y `/f save`. |
| `factions-dtr-freeze-home-rally-focus-chatspy` | DTR, freeze, home, rally, foco y chatspy | `setdtr`/`adddtr`/`removedtr`, show, freeze/thaw, claim de fixture, sethome/home, rally/removerally, focus/unfocus, chatspy y desconexión con save. |
| `factions-json-persistence-restart` | Persistencia JSON y reinicio | Home, announcement, friendlyfire, autorevive, open, stats admin, color, invite/join, save, stop/restart, show, color de `Spawn` y home tras reinicio. |

Notas de la suite `factions`:

- **Arnés y motor**: sin cambios específicos de esta suite; los kinds `factions-json`/`factions-players-json`/`claims-json`/`timers-yaml` añadidos después sirven a los cortes siguientes.
- **Resultados VPS**: dorados del legado 6/6 GOLDEN; control legado 6/6 PASS en 149,1 s; JAR integrado (`sha256 34cf2d47d55ab978f2d0289124b369274de6858801b44e166a9e429e848aa407`) 6/6 PASS en 176,5 s (Paper 74,2 s, Spigot 102,4 s). `mvn test` en la VPS: 2471/2471.
- **Estado de dorados**: 6 dorados versionados en `verification/scenarios/factions/golden/` (3 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite factions --list

node verification/scenarios/runner.js --suite factions \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite factions \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `basecommands`

La suite `verification/scenarios/basecommands/scenarios.js` contiene 4 escenarios centrados en los 37 comandos base migrados a `modules/basecommands`. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0`, `DEATHBAN.ENABLED: false`, `DEATH_SIGN.ENABLED: false`, `HEAD_DROP.ENABLED: false` y `chatDelayMs: 500`.

| ID | Propósito | Cobertura |
|---|---|---|
| `basecommands-permissions-usage-console-and-tab` | Permisos, consola, usos y tabulación | Denegaciones de los 37 comandos, `ignore`, tabulación concedida/denegada de enchant/killall/spawner (incluidos argumentos extra), consola vía `rbh console`/RCON directo y `tp`. |
| `basecommands-items-enchant-repair-rename-give-and-enderchest` | Ítems, encantamientos, renombrado y cofres | `item`, `give`, `clearinventory`, `enchant`, `more`, `rename` con longitud/lista negra/color, `repair`, `craft`, `enderchest`, `experience` y `spawner`. |
| `basecommands-movement-time-gamemode-and-state` | Movimiento, tiempo, gamemode y estado | `gma`/`gmc`/`gms`/`gm`, `day`/`night`, `fly`/`god`/`feed`/`heal`/`speed`, `kill`, `seen`, `back`, `tppos`, `tp`, `tphere`, `tpall`, `world`, `top`, `ignore` y perfil. |
| `basecommands-kickall-killall-combat-enderchest-and-kitmap` | Kickall, killall, combate y kitmap | `enderchest` bloqueada en combate, `kickall` con Staff protegido, `killall` por tipos y conteos, `give` en kitmap con inventario lleno y `killall items`. |

Notas de la suite `basecommands`:

- **Arnés y motor**: sin cambios de arnés ni normalizador nuevo; usa `rbh run`, `rbh console`, `rbh inventory`, `rbh give`, `rbh hold`, `rbh clear`, `rbh openinv`, `rbh closeinv`, `rbh entitycount`, `rbh online`, `rbh staffstate` y `rbh where`, además de pasos `chat` y `tab`.
- **Resultados VPS**: dorados del legado 8/8 GOLDEN; control legado 8/8 PASS; JAR integrado (`sha256 518055e9ced5cd85c9b46e5be11084f0aa0bd6aee1350b923acfa39b70d218cd`) 8/8 PASS en 317,0 s (Paper 157,8 s, Spigot 159,2 s). `mvn test` en la VPS: 2521/2521.
- **Corrección de integración**: `BaseCommandHandler.tabComplete` filtra por permiso antes de delegar y las sobrescrituras de Enchant/Killall/Spawner devuelven lista vacía cuando no aplican, reproduciendo el filtro y el `null` del legado sin caer al fallback de nombres online de `BukkitCommand`.
- **Estado de dorados**: 8 dorados versionados en `verification/scenarios/basecommands/golden/` (4 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite basecommands --list

node verification/scenarios/runner.js --suite basecommands \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite basecommands \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `display`

La suite `verification/scenarios/display/scenarios.js` contiene 3 escenarios centrados en el estado observable de Scoreboard y Tab (ADR 0085/0086) mediante el step `display`. Usa el mismo motor, fixture aislado y contrato diferencial que el resto de suites; no modifica `normalize.js`, no añade comandos al plugin del arnés y no cambia los dorados existentes. Por defecto fija `KITS.FIRST_JOIN_KIT_ENABLED: false`, `VANISH.VANISH_ON_JOIN_ENABLED: false`, `PVP_PROTECTION.DURATION: 0`, `DEATHBAN.ENABLED: false`, `DEATH_SIGN.ENABLED: false`, `HEAD_DROP.ENABLED: false` y `SHOW_FACTION_INFO_ON_JOIN: false`. Todos los pasos `display` usan `options.settleMs: 1200` para esperar los ciclos del updater de tab (200 ms × 5 iteraciones con un jugador) y del updater de scoreboard (100 ms) antes de fotografiar el estado.

| ID | Propósito | Jugadores / cobertura |
|---|---|---|
| `display-default-join-quit-relations` | Scoreboard por defecto, tab header/footer, layout de tab y equipos de relación en join/quit | Admin (op), Enemy: objetivo `lazarus` con título, criterio, slot y líneas (Claim/Warzone, footer), equipos `§8§3members`/`§8§5enemies`/resto de relación y `invis` con `never`, header/footer de 1.8, 80 filas falsas + entradas reales en 1.8 y 60 filas de tab en 1.7; snapshots antes/después de join y quit (incluida la entrada obsoleta en `enemies` tras el quit). |
| `display-faction-relations-focus-tab` | Facción, claim, hogar, alianza, foco, rename y módulos de tab | Leader/Member (Team), Ally (AllyTeam), Enemy: fixture de facciones/claims con DTR lleno (1.8 y 1.1 para evitar regeneración), teleport a claim `100..120`, `/f sethome`, `/f ally` mutuo, `/f focus AllyTeam`, `/f unfocus`, `/f rename Renamed` y quit de Ally; snapshots de Leader y Ally con Claim en scoreboard, DTR/Home/PlayerList/NextKoth en tab, cambios de `teams` (`allies`, `enemies`, `focused`) y `Claim` renombrado. |
| `display-staff-vanish-placeholders` | Placeholders de staff/vanish y toggle de staff scoreboard | Admin (op): `/vanish`, `/staffmode`, `/staffscoreboard` y vuelta a normal; snapshots con `Vanish Mode`, `Staff Mode`, `Visibility`, `ChatMode`, `GameMode`, `Online` y conservación de líneas obsoletas del legado (por el `resetScore` con objetivo vacío). |

Notas de la suite `display`:

- **Determinismo**: no se usan timers activos, tiempos de uptime ni ping; el fixture de facciones fija DTR en el máximo (`1.8` para Team de 2 miembros, `1.1` para AllyTeam solo) para que `DtrRegenTimer` no cambie el tab entre pasos; los dorados no dependen de UUID aleatorios ni de `ping`. En 1.7 se documenta y filtra la carrera de `player_info` reales descrita en la sección del step `display`. No se añadió ningún normalizador a `normalize.js`.
- **Límites de captura**: en 1.7 `playerList.header`/`footer`, `title`/`subtitle`, `criterion` y `nametagVisibility` son `null` y `entries` solo muestra las filas estables de tab; las líneas de tab de 1.7 se verifican en `scoreboard.teams`. En 1.8 se capturan objetivo, equipos, cabecera/pie y entradas reales/falsas; el JAR legado no emite títulos. Solo se guarda el estado final tras `settleMs`, no la secuencia de paquetes ni el render gráfico.
- **Dorados y resultados VPS (2026-12-26)**: `verification/scenarios/display/golden/` contiene 6 dorados (3 por servidor). Generación con JAR legado: 6/6 GOLDEN en 141,0 s (Paper 1.8.8 83,6 s; Spigot 1.7.10 57,4 s). Control del legado sin `--write-golden`: 6/6 PASS en 141,4 s (Paper 82,8 s; Spigot 58,5 s). Regresión de la suite `chat` con JAR legado: 4/4 PASS en 53,6 s (Paper 25,3 s; Spigot 28,3 s). No se ejecutó `--write-golden` con el JAR refactorizado.
- **Resultados integrados (ADR 0085/0086, commit `c3923c04`)**: JAR integrado `sha256 906bcefbd2ab86cedacac047917f94f1db3fd9edc6e58803817735616682ff34`; suite `display` 6/6 PASS en 107,9 s (Paper 53,6 s; Spigot 54,2 s); regresiones `staff` 10/10 PASS en 201,4 s y `factionscommands` 6/6 PASS en 167,7 s; `mvn test` en la VPS 2959/2959 (`ArchitectureTest` 22/22).

```bash
node verification/scenarios/runner.js --suite display --list

node verification/scenarios/runner.js --suite display \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --write-golden --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite display \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `timers`

La suite `verification/scenarios/timers/scenarios.js` contiene 3 escenarios centrados en el motor y fachadas de `modules/timers`. Por defecto fija los valores habituales de aislamiento y `COMMANDS_COOLDOWN: 0`.

| ID | Propósito | Cobertura |
|---|---|---|
| `timers-player-commands-custom-and-sale-lifecycle` | Comandos de jugador, custom y ventas | `/timer` para APPLE/COMBAT/ENDERPEARL/GAPPLE/PVPPROT, `/pvp time`, `/customtimer start/list` con duplicados y cancelación case-insensitive, `/sale start/stop` STORE/KEY y `state timers-yaml`. |
| `timers-factions-freeze-thaw-and-rally-expiry` | Freeze/thaw y rally | Grants, `/f setfreeze ... 60s`, `/f thaw`, `setfreeze 0`, expiración de freeze/rally, `/f removerally` y persistencia en `timers.yml`. |
| `timers-persistence-restart-and-hardreset` | Persistencia y reset | `timers.yml` con las 10 secciones, carga de timers/ventas, custom no persistente, `restart`, `/hardreset timers` por consola y estado final. |

Notas de la suite `timers`:

- **Arnés y motor**: sin cambios de arnés; usa los kinds `timers-yaml` y el normalizador existente `PVP_PROT_TIME_LEFT`; no se editó `normalize.js`.
- **Resultados VPS**: dorados del legado 6/6 GOLDEN en 154,3 s; control legado 6/6 PASS en 178,6 s; JAR integrado (`sha256 d68836993f3177392fa90abacaf9f186f1c19fd8ba3557f936458e2879bb2810`) 6/6 PASS en 129,0 s (Paper 62,0 s, Spigot 67,0 s). `mvn test` en la VPS: 2644/2644.
- **Estado de dorados**: 6 dorados versionados en `verification/scenarios/timers/golden/` (3 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite timers --list

node verification/scenarios/runner.js --suite timers \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite timers \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `claims`

La suite `verification/scenarios/claims/scenarios.js` contiene 3 escenarios centrados en Claims, Glass y Selection (ADR 0081), con los comandos y listeners legados aún activos en el control.

| ID | Propósito | Cobertura |
|---|---|---|
| `claims-wand-chunk-price-unclaim-refund` | Varita, claimchunk, precios y reembolsos | `/f claim` + `rbh interact ... sneak`, `/f claimchunk`, solape/tamaño mínimo, saldo insuficiente, compra por $12, unclaim/unclaimall con reembolsos ($56/$6), balance, rechazo warzone, `/f save` y resúmenes `claims-json`/`factions-json`. |
| `claims-map-stuck-protection-and-warzone` | Mapa, stuck y protección | `rbh break`/`rbh place` en safezone/claim aliado/ajeno/wilderness, `/f map`, `/f stuck` en claim propio/wilderness/enemigo, cancelación por movimiento, claimchunk en warzone. |
| `claims-claimfor-removeclaim-clearclaims-persistence` | Claims de sistema y persistencia | `/f claimfor Spawn` con selección SYSTEM_CLAIM, inventario/varita, removeclaim/clearclaims con reembolsos, errores, save, `stop`/`restart`, rejoin y verificación de claims/saldo. |

Notas de la suite `claims`:

- **Arnés y motor**: usa los kinds `claims-json`/`factions-json` y `rbh interact ... sneak`; sin normalizador nuevo.
- **Resultados VPS**: dorados del legado 6/6 GOLDEN en 153,0 s; control legado 6/6 PASS en 123,4 s; JAR integrado (`sha256 fbf492d67128673fa863f94d4a1e6b5541ebabbcbf4a2cdf5e3d6988775d35ee`) 6/6 PASS en 125,1 s (Paper 59,6 s, Spigot 65,5 s). `mvn test` en la VPS: 2707/2707.
- **Estado de dorados**: 6 dorados versionados en `verification/scenarios/claims/golden/` (3 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite claims --list

node verification/scenarios/runner.js --suite claims \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite claims \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `lunar`

La suite `verification/scenarios/lunar/scenarios.js` contiene 2 escenarios que fijan el camino seguro sin plugin LunarClient-API en los servidores de prueba.

| ID | Propósito | Cobertura |
|---|---|---|
| `lunar-disabled-default-join-display-tab` | Arranque con Lunar deshabilitado | `LUNAR_CLIENT_API_ENABLED: false`; join/display/tab sin cambios. |
| `lunar-disabled-staff-mode-events-base` | Flags activos sin plugin | `STAFF_MODULES_ENABLED`, `TEAM_VIEW_ENABLED`, `COOLDOWNS_ENABLED` y `FORCED_WAYPOINTS_ENABLED` activos con `LUNAR_CLIENT_API_ENABLED: false`; comandos/eventos base y display sin cambios. |

Notas de la suite `lunar`:

- **Arnés y motor**: sin cambios de arnés ni normalizador; usa los pasos `display` y comandos base.
- **Resultados VPS**: dorados del legado 4/4 GOLDEN en 60,1 s; control legado 4/4 PASS en 47,8 s; JAR integrado (`sha256 a5152ce0ad4f93a9fe9d71599a2f469e6c6f4442186d3a05b913e96c59674a5d`) 4/4 PASS en 49,9 s (Paper 24,4 s, Spigot 25,5 s). `mvn test` en la VPS: 2759/2759.
- **Límite**: LunarClient-API no está instalado; reglas, mods, cooldowns, waypoints, team view y nametags se cubren con unitarias/adaptadores.
- **Estado de dorados**: 4 dorados versionados en `verification/scenarios/lunar/golden/` (2 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite lunar --list

node verification/scenarios/runner.js --suite lunar \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite lunar \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `abilities`

La suite `verification/scenarios/abilities/scenarios.js` contiene 4 escenarios sobre habilidades, clases PvP, comandos de habilidades y compatibilidad de warmup (ADR 0084).

| ID | Propósito | Cobertura |
|---|---|---|
| `abilities-commands-timers-and-cocaine-activation` | Comandos, tabulación y activación de habilidades | Errores de `/ability` y `/abilitytimer` por jugador y consola, tabulación, entrega con `rbh console ability`, Cocaine con consumo/cooldown global, `abilitytimer` set/clear y segunda activación tras expirar. |
| `pvp-classes-armor-warmup-activation-and-miner-effects` | Clases PvP, armadura, warmup y efectos de Minero | Armadura leather por reconexión inicia warmup de Archer y mitiga daño tras expirar, armadura incompleta sin clase, armadura gold inicia warmup Bard, `/minereffects` por consola y jugador. |
| `abilities-second-chance-enderpearl-cooldown-flow` | SecondChance y cooldown de enderpearl | SecondChance no se consume sin timer de enderpearl, lo consume y cancela el cooldown cuando está activo y muestra el estado del timer/inventario. |
| `abilities-warmup-quit-rejoin-preserves-warmup` | Warmup conservado al salir y reconectar | Equipar leather, reconectar para iniciar warmup de Archer, salir durante el warmup, reconectar antes de expirar y comprobar daño mitigado tras el vencimiento original (comportamiento legado exacto). |

Notas de la suite `abilities`:

- **Arnés y motor**: sin cambios de arnés ni normalizador; usa `rbh armor`, `rbh damage`, `rbh health`, `rbh inventory`, `rbh hold`, `rbh interact`, `rbh console`, `rbh pearl`, `connect`/`disconnect` y `wait`.
- **Resultados VPS**: dorados del legado 4×2 en `verification/scenarios/abilities/golden/` (generación del nuevo escenario de warmup: 2/2 GOLDEN en 41,8 s); control legado original 6/6 PASS; JAR integrado final (`sha256 6f0c814abfa0057564d71df735807b2523e3d7086f92bc3cdf76de2dad4d234e`): **8/8 PASS** en 166,6 s (Paper 4/4 en 82,0 s; Spigot 4/4 en 84,6 s). `mvn test` en la VPS: 3072/3072 (`ArchitectureTest` 21/21).
- **Estado de dorados**: 8 dorados versionados (4 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite abilities --list

node verification/scenarios/runner.js --suite abilities \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite abilities \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Suite `factionscommands`

La suite `verification/scenarios/factionscommands/scenarios.js` contiene 3 escenarios que recorren los comandos `/f` y los listeners de Facciones (ADR 0082).

| ID | Propósito | Cobertura |
|---|---|---|
| `factionscommands-core-membership-relations-chat-and-tab` | Comandos de jugador, relaciones, chat y tabulación | Ayuda/páginas/errores, create/duplicado/nombres inválidos/bloqueados, show, announcement, friendlyfire, autorevive, open, invite/join/kick/leave, promote/demote/leader, list, ally/unally, focus/unfocus, chat de facción por comando y canal real, rename, tabulación raíz con permisos y alias, save y disband. |
| `factionscommands-admin-dtr-home-rally-claims-chatspy-and-restart` | Comandos admin, claims, hogar, rally y persistencia | abilities/deathban/enderpearls/safezone, color, setdtr/adddtr/removedtr, setbalance/setpoints/setlives/setkills, setfreeze/thaw, show, sethome/home/where, rally/removerally, focus/unfocus, chatspy, claim/claimchunk/unclaim/unclaimall, removeclaim/clearclaims, save, snapshots JSON y stop/restart. |
| `factionscommands-protection-safezone-wilderness-entity-and-roles` | Protección de listeners y roles | break/place/interact en wilderness, claim propia, claim enemiga y safezone, comida y ataque en safezone/wilderness, promoción de rol y snapshots `factions-json`/`factions-players-json`/`claims-json`. |

Notas de la suite `factionscommands`:

- **Arnés y motor**: sin cambios de arnés ni normalizador; usa los kinds `factions-json`/`factions-players-json`/`claims-json` y comandos/eventos de Bukkit.
- **Resultados VPS**: dorados del legado 6/6 GOLDEN en 195,4 s; control legado 6/6 PASS en 165,9 s; JAR de rama 6/6 PASS en 171,2 s; JAR integrado (`sha256 9c7e18c21c6ef149038257e06deae0de2e9d011b614a9bd7dee5ad95c8d88a34`) 6/6 PASS en 185,1 s (Paper 90,8 s, Spigot 94,2 s). `mvn test` en la VPS: 2886/2886 (`ArchitectureTest` 22/22).
- **Estado de dorados**: 6 dorados versionados en `verification/scenarios/factionscommands/golden/` (3 por servidor). Comandos:

```bash
node verification/scenarios/runner.js --suite factionscommands --list

node verification/scenarios/runner.js --suite factionscommands \
  --plugin-jar /home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar \
  --server all --scenario all --startup-timeout-ms 20000

node verification/scenarios/runner.js --suite factionscommands \
  --plugin-jar target/Lazarus.jar \
  --server all --scenario all --startup-timeout-ms 20000
```

## Rarezas de Kits observadas

Las siguientes rarezas del JAR legado quedan fijadas por escenarios y no se corrigen durante la refactorización:

1. **Bypass de op por permisos por defecto de Bukkit**: `plugin.yml` no declara nodos de permiso, y Bukkit aplica `Permission.DEFAULT_PERMISSION` (OP) a permisos no registrados. Por eso un op tiene implícitamente `lazarus.kits.admin`, los permisos de subcomandos (`lazarus.kits.list`, `create`, `delay`, `remove`, `edit`, `give`), `lazarus.kit.*` y `lazarus.kits.delay.bypass`. Además `KitsManager.hasKitPermission` devuelve `true` directamente para `player.isOp()`. Consecuencias fijadas: un op ve todos los kits (incluidos `KITMAP`/`SPECIAL` aunque kitmap esté desactivado), puede usar `King` y `Starter` repetidamente pese a tener demora `-1`, y la lista no cambia a rojo para él. Evidencia: `kit-list-op-special-bypass`, `kit-use-cooldown-bypass`, `kit-first-join-op`, `kit-usage-op`.
2. **Typo en el uso de `delay`**: el mensaje `KITS.SET_DELAY_COMMAND.USAGE` dice `/kit setdelay <kit> <delay>`, pero el subcomando real es `/kit delay`. Evidencia: `kit-delay-values` pasos `delay-13` y `delay-14`.
3. **Nombre crudo escrito por el jugador en el mensaje de `delay`**: `KitDelayCommand` busca el kit sin distinguir mayúsculas (`getKit(args[0])`), pero reemplaza `<kit>` con `args[0]` sin normalizar y `<delay>` con `DurationFormatUtils.formatDurationWords(delay * 1000, true, true)`. `/kit delay mixedcase 1 extra` responde `mixedcase's delay has been set to 1 second.` y además ignora argumentos extra. Evidencia: `kit-args-and-case` (`delay-lowercase-echo`), `kit-delay-values` (`delay-16`).
4. **`lazarus.kits.list` no se implica desde `lazarus.kit.*`**: el wildcard de kits solo se consulta dentro de `hasKitPermission` para acceder a kits `NORMAL`; `/kit list` sigue sujeto al permiso del subcomando `lazarus.kits.list`. Un jugador con solo `lazarus.kit.*` recibe `You have no permission for this command!` al listar. Evidencia: `kit-list-wildcard-reconnect` (`wild-list-without-list-permission`); al reconectar y regrantar solo `list`, sin el wildcard, la lista vuelve a `You have no kits to use right now!`.
5. **Orden ASCII sensible a mayúsculas**: `listKits` ordena con `Comparator.comparing(KitData::getName)` (comparación natural de `String`, ASCII) mientras `getKit` busca con `equalsIgnoreCase`. Los nombres mixtos se ordenan con mayúsculas antes que minúsculas y `_` entre `Z` y `a` (por ejemplo `Alpha`, `Beta`, `Starter`, `Zeta`, `_Under`, `alpha`, `beta`). Evidencia: `kit-list-sorting`.
6. **Kits creados solo se guardan al deshabilitar; `remove` guarda de inmediato**: `createKit`, `setDelay` y la edición mutan solo memoria y `kits.yml` se guarda completo en `disable()`. `removeKit` quita el kit de memoria, hace `kitsFile.set(nombre, null)` y llama a `save()` en ese momento. Evidencia: `kit-persistence-restart`: mientras el servidor corre, `Rogue` ya desapareció de `kits.yml` por el remove inmediato, pero `PersistKit` no está y `Starter` sigue con `delay: -1`; tras `stop` aparecen `PersistKit` y `Starter: 7`; tras `restart` persisten.
7. **Temporización del kit de primer ingreso**: `PlayerJoinEvent` programa `giveKit` con `Tasks.syncLater(..., 5L)` (5 ticks, ~250 ms) solo si `KITS.FIRST_JOIN_KIT_ENABLED` está activo y `!player.hasPlayedBefore()`; la tarea llama al `giveKit` normal, con chequeo de permiso y cooldown. Un no op recibe el mensaje de falta de permiso y ningún ítem; un op sí recibe `Starter` y, por el bypass implícito, puede volver a usarlo manualmente. Al reconectar `hasPlayedBefore()` es `true`, por lo que no se autoentrega; el inventario y `kitDelays` del jugador persisten. Evidencia: `kit-first-join-op`, `kit-first-join-player`, `kit-first-join-disabled`.
8. **Otras rarezas fijadas**: `create` comprueba duplicados con `getKit(args[1])` (el argumento de tipo) en lugar del nombre nuevo, acepta tipos en minúsculas porque los pasa a mayúsculas, rechaza `SPECIAL` y usa el nombre crudo de `args[0]` para crear; `duration` interpreta negativos con `Math.abs` salvo el centinela `-1`; `remove` usa el nombre canónico del kit en el mensaje; `King` (`SPECIAL`) no se puede remover; la consola puede ejecutar `delay`, `remove` y `give`, pero `create`, `edit`, `list` y `/kit <nombre>` son solo para jugadores; en modo kitmap desactivado los `KITMAP` se deniegan aunque se tenga permiso específico o wildcard; en modo kitmap activo la lista muestra los `KITMAP` y el uso exige safezone, mientras `kit give` de consola omite esa comprobación. Evidencia: `kit-create-duplicate-quirk`, `kit-delay-values`, `kit-remove-cases`, `kit-console-commands`, `kit-kitmap-mode-off`, `kit-kitmap-mode-on-outside`, `kit-kitmap-mode-on-inside`, `kit-give-console-bypass`.

## Limitaciones

- **Costo**: cada escenario arranca y detiene un servidor Java completo (6–18 s por escenario); una pasada completa de 28 escenarios en ambos servidores tarda ~8–10 minutos. Los puertos libres por escenario permitirían paralelizar en el futuro, pero el runner actual es secuencial.
- **Dependencias locales**: requiere los JARs de servidor en `/home/andresq/IdeaProjects/redbird-test-servers`, JDK 8, `unzip` en `PATH`, Node con `minecraft-protocol` instalado y el JAR del arnés compilado. `servers.json` es la fuente de host, contraseña RCON, JDK y JAR legado; los puertos de cada servidor de prueba son dinámicos.
- **Plantilla cacheada**: la plantilla de mundo usa semilla y configuración fijas, pero se guarda bajo `verification/out/` (ignorado). Si se borra, se regenera; el spawn de la plantilla actual queda fuera del claim seguro `0..63`, lo que produce los mensajes de salida/entrada de Warzone/Spawn en `kit-kitmap-mode-on-inside`. Un cambio de JAR de servidor o de generación podría cambiar coordenadas de spawn, aunque la traza no las registra.
- **Jugador simulado**: `minecraft-protocol` no renderiza mundos, GUIs, partículas ni clics de inventario. El step `display` reconstruye el estado observable de scoreboard/tab/títulos desde los paquetes recibidos, pero no el render gráfico; los escenarios de Kits cubren comandos, permisos, cooldowns, listas, kitmap, primer ingreso, persistencia, tab completion e inventarios por RCON, y la suite `display` cubre el estado de display. No se cubren edición de inventario GUI, carteles ni eventos de bloque/entidad.
- **Respuestas RCON grandes**: el cliente soporta respuestas fragmentadas en tramas de 4096 caracteres, pero los inventarios actuales (máximo ~2,6 KB en `Archer`) caben en una trama; no hay un escenario que fuerce multipaquete real. El drenaje usa 100 ms de espera tras la última trama.
- **Normalizador de cooldown**: el valor numérico de la duración restante no se compara (se sustituye por `<duration>`); sí se comparan el kit, el texto y los colores. Los mensajes de `/kit delay` con valores fijos sí comparan la duración textual completa.
- **Ventana de cooldown de kits KITMAP**: `Archer` tiene demora de 5 s y se espera que la lista siguiente ocurra dentro de esa ventana; en condiciones de extrema lentitud del host podría expirar antes del paso `list-after-archer` y fallar la comparación. Lo mismo aplica a `SlowKit` con 3600 s si el proceso superara una hora entre pasos (no esperado).
- **Concurrencia de userdata**: el legado guarda userdata en `PlayerQuitEvent` de forma asíncrona; el motor añade 500 ms tras confirmar la salida por `rbh online` para reducir la carrera de rejoin/stop, pero no elimina matemáticamente una pausa prolongada del pool async.
- **Solo servidores legacy offline**: soporta protocolo 1.7 y 1.8.8 en modo offline; no cubre versiones modernas con chat firmado ni autenticación online.
- **Dorados acoplados al legado**: los dorados se generan únicamente con `Lazarus-1.4.6-baseline.jar`; ejecutar `--write-golden` con otro JAR sobrescribiría la referencia. Cualquier cambio intencional de configuración del fixture o de pasos exige regenerar dorados en ambos servidores y revisar que las diferencias cross-version sigan siendo las esperadas.
