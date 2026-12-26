# Formatos de datos y persistencia del legado Lazarus

> Nota de estado (ADR 0088): este inventario describe el baseline legado congelado (`legacy-base`, 2026-12-24) y se conserva como referencia de caracterización. En el estado final los managers legados fueron sustituidos por módulos con dependencias explícitas: `MongoConfig` se integró en `MongoManager`; `MongoFactionsManager`/`MongoClaimManager` se sustituyeron por los almacenes de `modules/factions/storage` y el almacenamiento Mongo de perfiles por `modules/profiles/storage/MongoProfileStore`; `HandlerManager`/`Handler`, `CommandManager`/`BaseCommand`/`SubCommand`/`SubCommandExecutor` y `ManagerEnabler` se eliminaron; `Lazarus.setupManagers()` ya no usa reflexión ni constructores auto-adjuntos; `TabManager` se eliminó (`TabModule.service()`), igual que los wrappers legacy de scoreboard/tab y la fachada/modelos Lunar excepto `CooldownType` congelado.

Alcance: managers que leen/escriben archivos o Mongo, adaptadores Gson, `FileUtils`, `TimerManager` y managers de juegos. Los archivos YAML de configuración están inventariados en `configuration.md`/`config-keys.csv`; aquí se detalla su estado persistido cuando corresponde (`timers.yml`, `utilities.yml`, `kits.yml`).

## 1. Topología de almacenamiento

`DATASTORE` (en `config.yml`, leído por `utils/Datastore`) decide solo entre `JSON` y `MONGO` para **facciones, jugadores de facción, claims y userdata**. Todo lo demás es siempre local en `<dataFolder>`.

| Ruta / colección | Formato | Dueño | Carga | Guardado / borrado |
|---|---|---|---|---|
| `factions/factions.json` | JSON (array `{type,data}`) | `FactionsManager` | constructor | autoguardado cada `FACTIONS_AUTO_SAVE` min; `disable()`; `/f save`; hardreset |
| `factions/players.json` | JSON (array) | `FactionsManager` | constructor (tras factions) | mismo autoguardado; `disable()`; `/f save`; hardreset |
| `factions/claims.json` | JSON (array) | `ClaimManager` | constructor | autoguardado de facciones; `disable()`; `/f save`; hardreset |
| Mongo `factions`, `players`, `claims`, `userdata` | Documentos BSON | `modules/factions/storage/MongoFactionsStorage`, `MongoClaimsStorage` y `modules/profiles/storage/MongoProfileStore` | constructor / login / consulta offline | autoguardado + `disable()` + eventos async de borrado |
| `userdata/<uuid>.json` | JSON objeto | `UserdataManager` | `AsyncPlayerPreLogin`, jugadores online al arrancar, `getUserdata(OfflinePlayer)` | `PlayerQuitEvent` async; `disable()`; hardreset |
| `deathbans/deathbans.json` | JSON mapa UUID→objeto | `DeathbanManager` | constructor | `disable()`; revivir/borrar async; **alta de ban solo memoria** |
| `restore/<uuid>.json` | JSON objeto (`contents`,`armor`) | `InventoryRestoreManager` | constructor (escaneo de directorio) | `disable()`; borrado al restaurar; limpieza por antigüedad al arrancar |
| `holograms/holograms.json` | JSON array | `HologramManager` | 20 ticks después de enable | `disable()` |
| `leaderboards/players.json`, `leaderboards/factions.json` | JSON objeto con 4 rankings | `LeaderboardHandler` | constructor del handler | `disable()` |
| `games/koths.json` | JSON array | `KothManager` | constructor | `disable()` |
| `games/conquest.json` | JSON objeto | `ConquestManager` | constructor | `disable()` |
| `games/dtc.json` | JSON objeto | `DtcManager` | constructor | `disable()` |
| `games/mountains.json` | JSON array | `MountainManager` | constructor | `disable()` |
| `games/loot.json` | JSON array (`items` Base64) | `LootManager` | constructor | `disable()`; `removeLoot` inmediato |
| `games/schedule.json` | JSON array | `ScheduleManager` | constructor | `disable()`; borrar/limpiar; crear solo memoria |
| `timers.yml` | YAML | `TimerManager` | constructor de cada timer | `TimerManager.disable()`; hardreset `timers` |
| `utilities.yml` | YAML | `Config`, handlers y `EnderDragonManager` | `Config()` / constructores | comandos de spawn/exit/dragón inmediatos; warps en `disable()`; mapkit al cerrar editor/`disable()` |
| `kits.yml` | YAML con Base64 | `KitsManager` | constructor | `disable()`; `removeKit` inmediato |
| Caches de scoreboard/tab | Memoria | `ScoreboardService` (`ScoreboardModule`)/`TabService` (`TabModule`) | — | no se persisten; solo `scoreboard.yml`/`tab.yml` son configuración |

`FileUtils`:

- Escribe UTF-8 con `BufferedWriter`/`FileOutputStream` (sobrescritura directa, no atómica, sin backup).
- `readWholeFile` lee línea a línea y **concatena sin `\n`**; devuelve `null` si el archivo está vacío o no se puede leer. Un archivo vacío creado por `getOrCreateFile` se interpreta como “sin datos”. Para JSON es válido porque los saltos entre tokens son insignificantes y los saltos internos de strings van escapados por Gson.
- `getOrCreateFile` crea el directorio padre con `mkdir()` (no `mkdirs()`) y un archivo vacío si no existe.

## 2. Gson y adaptadores

`Lazarus.registerGson()` construye un único `Gson` 2.9.0:

- `setPrettyPrinting()`, `serializeNulls()`, `enableComplexMapKeySerialization()`.
- `excludeFieldsWithModifiers(Modifier.TRANSIENT, Modifier.STATIC)`: los campos `transient` no se escriben y no se leen.
- Adaptadores registrados:
  - `PlayerTypeAdapter` para `GsonUtils.PLAYER_TYPE` (`Map<UUID,FactionPlayer>`): serializa como array de `FactionPlayer`; deserializa a `HashMap<UUID,FactionPlayer>` usando `fplayer.getUuid()`.
  - `FactionTypeAdapter` para `GsonUtils.FACTION_TYPE` (`Map<UUID,Faction>`): array de `{ "type": "<clase>", "data": { ... } }`. `type` se resuelve con `GsonUtils.getFactionType`/`getFactionClass`, que solo soporta `ConquestFaction`, `DtcFaction`, `KothFaction`, `MountainFaction`, `PlayerFaction`, `RoadFaction`, `SpawnFaction`, `SystemFaction`. Un tipo desconocido lanza `RuntimeException`.
  - `LootTypeAdapter` para `GsonUtils.LOOT_TYPE` (`List<LootData>`): serializa cada `LootData` por reflexión y añade `"items": "<base64>"` con `InventoryUtils.itemStackArrayToBase64(loot.getInventory().getContents())`. Al leer, ignora el `items` del objeto para el campo (es `transient`), decodifica Base64, recorta a `LOOT_INVENTORY_SIZE`, crea el inventario con `LOOT_INVENTORY_NAME` sustituyendo `<event>` por el nombre, fija `items` filtrado y enlaza el `KothData` del mismo nombre si existe.
  - `LocationTypeAdapter` para `Location`: string `mundo|x|y|z|yaw|pitch` de `LocationUtils` (coordenadas redondeadas a 3 decimales; yaw/pitch a 2). Al deserializar devuelve `null` si la cadena está vacía o el mundo no está cargado; lanza excepción si faltan partes.
  - `RestoreTypeAdapter` para `InventoryData`: `{ "contents": "<base64>", "armor": "<base64>" }`; campos ausentes se tratan como Base64 nulo/vacío.
  - `SettingsTypeAdapter` para `Settings`: serializa a un string de 8 bits en el orden `foundOre, sounds, messages, scoreboard, deathMessages, publicChat, cobble, lightning` (`1`/`0`); al leer, cadena vacía/ausente crea `new Settings()` (todo `true`) y cualquier carácter distinto de `'0'` es `true`. Una cadena de menos de 8 caracteres lanza `StringIndexOutOfBoundsException`.
- Existen `MountainTypeAdapter` y `RuntimeTypeAdapterFactory` en `utils/gson`, pero **no están registrados** en `registerGson()`. `MountainTypeAdapter` es código muerto; no se usa para `mountains.json`.
- No hay adaptador para `LocalDateTime` (`ScheduleData.time`) ni para la jerarquía abstracta `Hologram`; ambos se serializan por reflexión (ver riesgos).
- `InventoryUtils.itemStackArrayToBase64` usa `BukkitObjectOutputStream`: escribe `int length` y luego cada `ItemStack` (`null` incluido); `encodeLines` pliega en líneas Base64. Array nulo/vacío → `""`; decodificar `null`/`""` → `ItemStack[0]`; Base64 corrupto → `IllegalStateException`.

## 3. Facciones, jugadores y claims (JSON y Mongo)

### `factions/factions.json`

Array de objetos `{ "type": "PlayerFaction|ConquestFaction|DtcFaction|KothFaction|MountainFaction|RoadFaction|SpawnFaction|SystemFaction", "data": { ... } }`.

Campos de `data` (todos los no `transient` de la jerarquía):

```text
Faction (base):        id (UUID), name (String), deathban (boolean)
PlayerFaction:         dtr (double), announcement (String|null), balance (int), lives (int),
                       points (int), kills (int), kothsCapped (int), home (Location|null),
                       open (boolean), autoRevive (boolean), friendlyFire (boolean),
                       allies (List<UUID>)
SystemFaction:         color (String), safezone (boolean), enderpearls (boolean), abilities (boolean)
```

No se serializan: `claims`, `members`, `onlineMemberCount`, `playerInvitations`, `allyInvitations`, `focusedPlayer`, `focusedFaction`, `focusing`, `rallyLocation`, `renameCooldown`, `openChangeCooldown`, `RoadFaction.displayName` (todos `transient`).

- `loadFactions()` lee el array, llena `factions` y `factionNames`, y ejecuta `additionalFactionSetup`: traduce color de `SystemFaction`, marca `SpawnFaction` como `safezone=true`/`deathban=false`, y prepara `RoadFaction.displayName`. Después crea facciones sistema por defecto (`Spawn`, 4 roads, `Conquest`, `DTC`, `MountainFaction("Glowstone")`, `MountainFaction("Ore")`) si faltan por nombre.
- `saveFactions(log, onDisable)`: si `onDisable` convierte `§` en `&` en colores de `SystemFaction` antes de escribir; en guardados intermedios el color puede quedar con `§`. Al recargar, `Color.translate` solo transforma `&` (deja `§` intacto).
- Escritura JSON y Mongo se hacen de forma **síncrona** en el hilo que llama; el autoguardado corre en un timer async (`Tasks.asyncTimer`, periodo `FACTIONS_AUTO_SAVE * 60 * 20` ticks, primera ejecución tras el periodo). `disable()` guarda en el hilo principal.
- `deleteAllPlayerFactions()` borra `players.json` y reescribe `factions.json` solo con facciones sistema (en Mongo hace `drop()` de `players` y `factions` y vuelve a insertar las sistema).

### `factions/players.json`

Array de `FactionPlayer`: `{ "uuid": UUID, "factionId": UUID, "role": "MEMBER|CAPTAIN|CO_LEADER|LEADER", "chatType": "PUBLIC|ALLY|FACTION" }`.

- Se carga después de facciones; para cada entrada con facción existente añade el miembro a la `PlayerFaction` y recalcula `onlineMemberCount` si está online. En JSON las entradas huérfanas permanecen en el `Map` (no se añaden a facción, pero se vuelven a escribir al guardar); en Mongo se descartan de memoria.
- `savePlayers` escribe todo el mapa; el autoguardado y `disable()` lo persisten.

### `factions/claims.json`

Array de `Claim`: `{ "ownerId": UUID, "worldName": String, "minX": int, "maxX": int, "minZ": int, "maxZ": int }`. El campo `id` (`ObjectId`) es `transient`, por lo que **no existe en JSON**.

- Al cargar solo se cachean/añaden a la facción los claims cuyo `ownerId` resuelve a una facción existente; los huérfanos quedan en la lista JSON y se reescriben al guardar. El árbol de claims (`claimCache`) es memoria derivada.
- En JSON no hay borrado por archivo: al soltar/deshacer claims se eliminan de la lista y se persiste en el siguiente autoguardado o `disable()`/`/f save`.

### Esquemas Mongo (`claims`, `factions`, `players`, `userdata`)

`MongoManager` se crea solo si `DATASTORE == MONGO`; lee `MONGO.*` una vez en su constructor (la antigua clase `MongoConfig` se plegó en `MongoManager` en ADR 0088) y abre el cliente con `retryWrites(true)`, `maxConnectionIdleTime=60s`, `MONGO.DATABASE_NAME`; si `USE_CONNECTION_STRING` es true ignora IP/puerto/auth. Cierra el cliente en `disable()` después de que los managers guarden. No se crean índices ni migraciones.

| Colección | `_id` | Campos y tipos BSON |
|---|---|---|
| `claims` | `ObjectId` | `ownerId` (UUID binario), `worldName` (String), `minX`/`maxX`/`minZ`/`maxZ` (int) |
| `factions` (PlayerFaction, sin `type`) | UUID | `name` (String), `deathban` (bool), `dtr` (double), `announcement` (String|null), `balance` (int), `lives` (int), `points` (int), `kills` (int), `kothsCapped` (int), `home` (String location|null), `open` (bool), `autoRevive` (bool), `friendlyFire` (bool), `allies` (array de UUID) |
| `factions` (SystemFaction, con `type`) | UUID | `type` (String: `ConquestFaction`, `DtcFaction`, `KothFaction`, `MountainFaction`, `RoadFaction`, `SpawnFaction`, `SystemFaction`), `name` (String), `deathban` (bool), `safezone` (bool), `enderpearls` (bool), `abilities` (bool), `color` (String, `§` reemplazado por `&`) |
| `players` | UUID | `factionId` (UUID), `role` (String), `chatType` (String) |
| `userdata` | UUID | `name` (String), `kills`/`deaths`/`killstreak`/`highestKillstreak`/`balance`/`lives`/`spawnCredits` (int), `reclaimUsed` (bool), `settings` (String 8 bits), `ignoring` (array de UUID), `notes` (array de String), `lastKills` (array de String), `lastDeaths` (array de String), `kitDelays` (objeto `String -> long`) |

- `factionFromDocument` distingue facción de jugador por `type == null`; para sistemas hace `newInstance()` de la clase mapeada y lee `color` con `Color.translate` (por eso guarda `§`→`&`). `allies` se lee con default `new ArrayList<>()`. No hay defaults para el resto de campos: si faltan, los `getInteger`/`getBoolean`/`getDouble` devuelven `null` y el unboxing lanza NPE.
- `saveFactions`/`savePlayers` en Mongo hacen `bulkWrite` con `ReplaceOneModel` y `upsert(true)` sobre `_id`; si la colección en memoria está vacía o `null`, retornan sin escribir (no limpian la colección). Se ejecutan de forma síncrona (el autoguardado los llama desde el timer async; `disable()` desde el hilo principal).
- Borrados Mongo: `FactionDisbandEvent` dispara `Tasks.async` que borra los documentos de `players` de todos los miembros (si es PlayerFaction) y el documento de `factions`; `PlayerLeaveFactionEvent` (excepto motivo `DISBAND`) borra el documento del jugador async; `FactionClaimChangeEvent` de tipo distinto de `CLAIM` borra cada claim async con `_id`.
- `deleteAllPlayerFactions()` en Mongo hace `drop()` de `players` y `factions`, limpia el mapa de facciones de jugador y guarda solo las sistema; `deleteAllPlayerFactionClaims()` saca claims de jugadores del mapa, hace `drop()` de `claims` y `saveClaims` reinserta solo los claims sistema restantes.
- Los UUID se pasan como `java.util.UUID` al driver 3.10.2 sin configurar `UuidRepresentation` explícita (se usa el codec por defecto del driver); no hay índices secundarios.

## 4. Userdata y userdata Mongo

### `userdata/<uuid>.json`

Objeto `Userdata`:

```text
uuid (UUID)                     name (String)
kills (int)                     deaths (int)
killstreak (int)                highestKillstreak (int)
balance (int)                   lives (int)
spawnCredits (int)              reclaimUsed (boolean)
settings (String codificado por SettingsTypeAdapter; orden: foundOre, sounds, messages,
          scoreboard, deathMessages, publicChat, cobble, lightning)
ignoring (List<UUID>)           notes (List<String>)
lastKills (List<String>)        lastDeaths (List<String>)
kitDelays (Map<String, Long>)
```

- `lastLocation` es `transient`: no se guarda; `BackCommand` solo dispone de la última ubicación de la sesión actual.
- Usuario nuevo (`new Userdata(uuid, name)`): `kills=0`, `deaths=0`, `killstreak=0`, `highestKillstreak=0`, `balance = Config.DEFAULT_BALANCE_PLAYER` (200), `lives = Config.DEFAULT_LIVES` (0), `spawnCredits = Config.SPAWN_CREDITS_INITIAL_SPAWN_CREDITS` (0), `settings` todos `true`, listas/mapas vacíos.
- `lastKills`/`lastDeaths` guardan hasta 5 strings con formato `fecha (DD.MM HH:mm:ss por Config.DATE_FORMAT/TIMEZONE) + " - " + mensaje` (colores normalizados `§`→`&`); son el único historial de kills/deaths.
- `notes` es la lista de notas de staff; `ignoring` lista UUID ignorados; `kitDelays` guarda `nombreKit -> epoch ms` (`-1` = cooldown permanente/de un solo uso). Al salir se eliminan entradas caducadas (`delay != -1 && delay < now`) antes de guardar.
- Carga: al `AsyncPlayerPreLogin` (y jugadores online al arrancar) crea un `Userdata` nuevo si no existe archivo; si existe, deserializa y llama a `checkUsernameChange(userdata, name)`: si el nombre cambió, actualiza `userdata.name` y dispara `PlayerUsernameChangeEvent` (sin guardar inmediatamente). Ese evento actualiza los rankings de jugadores en `LeaderboardHandler`; no hay archivo de historial de nombres adicional.
- `getUserdata(OfflinePlayer)` carga de disco si no está en memoria y cachea el objeto en el `Map`; `disable()` guarda todo el mapa en memoria sin quitarlo y luego lo limpia.
- `saveUserdata` se llama en `PlayerQuitEvent` dentro de `Tasks.async(...)` y en `disable()` de forma síncrona; `saveUserdata(Userdata)` escribe un archivo concreto. No hay autoguardado periódico de userdata.
- `deleteAllUserdata()` JSON hace `Config.USERDATA_DIR.delete()` (el directorio suele no estar vacío, por lo que `delete()` devuelve `false` y los archivos pueden permanecer en disco), limpia el mapa y recrea `Userdata` para jugadores online.

### Mongo `userdata`

`userdataToDocument`/`userdataFromDocument` usan los mismos nombres y tipos indicados en la tabla Mongo (`_id` = UUID). `settings` se guarda como el mismo string de 8 bits; `ignoring`/`notes`/`lastKills`/`lastDeaths`/`kitDelays` se guardan como arrays/mapa nativos. `loadUserdata` lee de Mongo (default `new ArrayList<>()`/`new HashMap<>()` solo para esas colecciones; los enteros/booleanos no tienen default), cachea en `ConcurrentHashMap` y llama a `checkUsernameChange`; si no hay documento crea `Userdata` en memoria sin insertarlo hasta que se guarde. `saveUserdata` hace `replaceOne` con `upsert(true)`; con `remove=true` quita del mapa tras escribir. `deleteAllUserdata()` hace `drop()` de la colección `userdata`, limpia memoria y recrea objetos para online (sin insertar hasta guardar). Al ser `UserdataManager` el que programa el guardado en `PlayerQuitEvent` con `Tasks.async`, en Mongo el guardado de salida también es async; en `disable()` es síncrono.

## 5. Deathbans, restauración y rankings

### `deathbans/deathbans.json`

Mapa JSON `{ "<uuid>": { "bannedUntil": long epoch ms, "reason": String, "location": String } }` (claves UUID serializadas como propiedades de objeto por `enableComplexMapKeySerialization`). `location` usa `x, y, z (mundo)`.

- Al cargar se eliminan de memoria los bans caducados (`bannedUntil <= now`), pero no se reescribe el archivo hasta el siguiente guardado.
- `saveDeathbans` se llama en `disable()` y de forma async en `revivePlayer` y `deleteAllDeathbans`. No hay guardado inmediato al crear un ban en `deathbanPlayer` ni al revivir con vidas durante el pre-login: el nuevo `Deathban` o el borrado solo quedan en memoria hasta el siguiente guardado/`disable()`.
- `DEATHBAN.BAN_TIMES` se carga una vez al construir el manager; `getBanTime` recorre las entradas en orden YAML y usa la primera cuyo permiso tenga el jugador, con fallback `DEATHBAN.DEFAULT_BAN_TIME` × 60.000 ms.

### `restore/<uuid>.json`

Objeto `{ "contents": "<base64>", "armor": "<base64>" }` escrito por `RestoreTypeAdapter` (`InventoryData`). Un archivo por UUID (el último guardado sobrescribe al anterior).

- Al arrancar, `InventoryRestoreManager` lista `restore/`: borra archivos cuya fecha de creación tenga más de `INVENTORY_RESTORE.FILE_CACHE` horas, lee los restantes y asume que el nombre es `<uuid>.json` (`UUID.fromString` puede fallar con archivos ajenos). Solo guarda `inventories` en memoria al morir (`saveInventoryUponDeath` si `INVENTORY_RESTORE.ENABLED`); el archivo se escribe en `disable()`. Al restaurar un jugador online se aplican contents/armor, se quita del mapa y se borra el archivo inmediatamente.

### `leaderboards/players.json` y `leaderboards/factions.json`

Objetos con 4 listas cada uno, serializadas por `LeaderboardHandler` con Gson:

```text
players.json:  { topKills, topDeaths, topBalance, topHighestKillstreak }
factions.json: { topKills, topPoints, topBalance, topKothsCapped }
```

Cada lista es un array de entradas `UuidCacheEntry<Integer>`: `{ "key": "<uuid>", "name": "...", "value": <int>, "timestamp": <long> }` (`CacheEntry` declara `key, name, value, timestamp`; `UuidCacheEntry` añade el constructor con `timestamp = ahora`). `ConcurrentSkipListSet` serializa como array y en memoria ordena por valor descendente, timestamp ascendente y clave. Solo se mantienen los 10 primeros (`pollLast()`).

- Se cargan en el constructor de `LeaderboardHandler` (handler creado al final de `setupHandlers`) y solo se escriben en `disable()`/`saveCache()`; `deleteAllLeaderboards()` limpia las listas en memoria pero no borra los archivos hasta el siguiente guardado.
- Se actualizan en caliente por `UserdataValueChangeEvent` (kills, deaths, balance, highestKillstreak), `FactionDataChangeEvent` (kills, points, balance, kothsCapped), `PlayerUsernameChangeEvent` y `FactionRenameEvent`; `FactionDisbandEvent` recalcula rankings de facciones de forma async. No tienen relación con Mongo: son siempre JSON local.

## 6. Juegos

### `games/koths.json`

Array de `KothData`: `{ "name": String, "factionId": UUID, "captime": int, "factionPoints": int, "cuboid": Cuboid }`; `Cuboid` es `{ "worldName": String, "minX", "maxX", "minY", "maxY", "minZ", "maxZ": int }`. `color` y `loot` son `transient` (no se guardan). `loot` se enlaza por nombre desde `LootTypeAdapter.deserialize` (`connectKoth`).

- Al cargar elimina koths sin facción (`koth.getFaction() == null`), inicializa `color` desde la facción sistema, pone `factionPoints = Config.FACTION_TOP_KOTH_CAP` si viene `0`, y elimina `KothFaction` sin koth asociado. El estado de koths en ejecución (`RunningKoth`, tiempos, capping) no se persiste.
- Solo guarda en `disable()`; crear/borrar/iniciar koth no guarda inmediatamente. `deleteKoth` elimina también la facción, el loot y el schedule del mismo nombre.

### `games/conquest.json`

Objeto `ConquestData`: `{ "cuboids": { "RED": Cuboid|null, "BLUE": Cuboid|null, "YELLOW": Cuboid|null, "GREEN": Cuboid|null } }` (el `EnumMap<ZoneType,Cuboid>` se serializa como objeto con claves de enum; `serializeNulls` escribe `null` en zonas no configuradas). La facción se resuelve por nombre `"Conquest"` (`getFaction()`), no es un campo.

- Al cargar hace `conquest.getFaction().setDeathban(true)` (si no existe la facción Conquest, NPE). `startConquest` la marca `deathban=false`; `stopConquest(false)` la vuelve a `true`. No persiste puntos, capzones ni conquista en curso. Solo guarda en `disable()`.

### `games/dtc.json`

Objeto `DtcData`: `{ "location": Location|null }` (string de ubicación o `null`). `breaksLeft` y `startTime` son `transient`: no se persisten el estado activo ni las rupturas restantes. Al deshabilitar guarda y si estaba activo ejecuta `stopDtc(null)` (pone el bloque a aire, no guarda `active`). Solo guarda en `disable()`; fijar ubicación/start/stop no guarda al instante.

### `games/mountains.json`

Array de `MountainData` serializado por reflexión (Gson sin `MountainTypeAdapter`): `{ "id": int, "type": "GLOWSTONE|ORE", "factionId": UUID, "cuboid": Cuboid, "materials": { "<locationString>": "MATERIAL", ... } }`.

- `cuboid.center` es `transient`; `materials` **no** es `transient`: es un mapa completo de cada bloque que coincide con el tipo de montaña (`Location` → `Material`), serializado con claves de ubicación. Puede ser muy grande y depende de que los mundos estén cargados al deserializar (`LocationTypeAdapter` devuelve `null` si falta el mundo).
- `MountainManager.loadMountains()` deserializa, elimina montañas cuya facción no exista (`getFaction() == null`) y registra listeners, pero no llama a `cacheMaterials()`; asume que `materials` vino del JSON. `MountainRespawnTask` reinicia su contador en cada arranque.
- Solo guarda en `disable()`. Crear/borrar/actualizar montaña no guarda al instante; borrar renumera IDs. `MountainTypeAdapter` existe pero no está registrado, así que no filtra mundos ausentes.

### `games/loot.json`

Array de objetos serializados por `LootTypeAdapter`: `{ "name": String, "amount": int, "items": "<base64>" }`. `LootData.inventory` e `items` son `transient`; el adaptador añade `items` y lo reconstruye al cargar. `amount = -1` significa usar `LOOT.DEFAULT_REWARD_AMOUNT`.

- Al cargarse se recorta el array a `LOOT_INVENTORY_SIZE`, se crea el inventario con nombre `LOOT_INVENTORY_NAME.replace("<event>", name)`, se filtran ítems de aire y se enlaza el koth homónimo. Tras cargar, `setupDefaultLoot()` crea en memoria loot por defecto `Conquest`, `EnderDragon` y `DTC` si faltan (no guarda hasta el siguiente guardado).
- Guarda en `disable()` y en `removeLoot()` (inmediato). Editar el inventario en el juego actualiza `items` en memoria; no guarda al cerrar el editor, solo en el siguiente `disable()`/borrado.

### `games/schedule.json`

Array de `ScheduleData`: `{ "id": int, "name": String, "timeString": "HH:mm", "time": <LocalDateTime> }`. Gson 2.9 sin adaptador de Java Time serializa `LocalDateTime` por reflexión con la forma `{ "date": { "year": int, "month": int, "day": int }, "time": { "hour": int, "minute": int, "second": int, "nano": int } }` (obtenida de los campos internos de `LocalDate`/`LocalTime`).

- `loadSchedules` lee el array; `calculateScheduleOffsets()` avanza las fechas una semana mientras estén en el pasado y reordena (mutación en memoria que se persiste en el siguiente guardado). `cacheNextEventSchedule()` calcula el próximo evento.
- `saveSchedules` se invoca en `disable()`, `removeSchedule(save=true)`, `removeScheduleByName` y `clearSchedule`; `createSchedule` **no** guarda inmediatamente. `ScheduleTask` corre async cada segundo y solo dispara a segundo 0 si coincide día/hora/minuto; `Conquest`, `DTC`, `EnderDragon` o el koth con ese nombre (si el koth no existe, borra el schedule y guarda).

### Otros juegos y estado en memoria

- `EnderDragonManager`: no tiene archivo propio. La ubicación de spawn se guarda en `utilities.yml` key `ENDER_DRAGON_SPAWN` (`setSpawnLocation` guarda inmediato); el loot es el `LootData` llamado `EnderDragon` en `games/loot.json`; el dragón activo/estado no se persiste y se detiene en `disable()`.
- `KillTheKingManager`: sin persistencia (solo `active`, `startTime`, `kingPlayer` en memoria; se cancela al deshabilitar).
- `ScoreboardService`/`TabService`: solo caches en memoria (`Map<UUID, PlayerScoreboard>`, `staffSb`, `Map<UUID, PlayerTab>`); no escriben archivos de estado.

## 7. Temporizadores (`timers.yml`)

`TimerManager` crea `new ConfigFile("timers.yml")` en su constructor (copia el recurso por defecto con 10 secciones vacías si falta) y guarda en `disable()` con `timersFile.save()`. Cada timer persistente escribe su estado en `disable()`.

| Clave de `timers.yml` | Tipo de timer | Formato persistido | Carga |
|---|---|---|---|
| `PvpProtTimer` | `PlayerTimer` especial | sección mapa `UUID -> milliseconds` restantes (activos y pausados en la misma sección) | `PvpProtTimer.loadTimer()` mete todas las entradas en `paused`; si el jugador está online y fuera de safezone lo reactiva con `pause(player,false)`; en safezone/offline queda pausado |
| `AppleTimer`, `GAppleTimer`, `RankReviveTimer` | `PlayerTimer` persistente | sección mapa `UUID -> milliseconds` restantes (`future.getDelay(MS)`) | `PlayerTimer.loadTimer()` recorre claves y llama `activate(uuid, (int) ms / 1000)`; si el jugador está online el timer queda activo |
| `EotwTimer`, `SotwTimer`, `KeySaleTimer`, `SaleTimer`, `PurgeTimer` | `SystemTimer` persistente | escalar entero con **segundos** restantes cuando está activo; `null`/ausente si no | `SystemTimer.loadTimer()` lee `getInt(nombre)` (el `{}` por defecto da 0) y activa si >0 |
| `FactionFreezeTimer` | `SystemTimer` con override (aunque `persistable=false`) | sección mapa `UUID de facción -> milliseconds` restantes | carga si la facción existe, `activate(faccion, (int) ms / 1000)`; al expirar reactiva DTR regen y avisa a la facción |

- Temporizadores **no** persistentes (no leen ni escriben `timers.yml`): `CombatTagTimer`, `EnderPearlTimer`, `ArcherTagTimer`, `HomeTimer`, `LogoutTimer`, `StuckTimer`, `TeleportTimer`, `PvpClassWarmupTimer`, `AbilitiesTimer`, `GlobalAbilitiesTimer`, `DtrRegenTimer`, `FactionRallyTimer`, `CooldownTimer` (tabla de cooldowns por jugador+clave), `CustomTimer`.
- `PlayerTimer.loadTimer` hace `(int) section.getLong(key) / 1000`: el cast a `int` ocurre antes de dividir; valores superiores a `Integer.MAX_VALUE` ms (~24,8 días) desbordan.
- `PvpProtTimer` guarda `super.saveTimer()` y luego reescribe las entradas de `paused`; `SystemTimer.saveTimer()` activo escribe segundos y si no está activo hace `set(nombre, null)` (elimina la clave del YAML en vez de dejar `{}`). `PurgeTimer` no persiste su `PurgeTimerType`, por lo que tras recargar pierde si era `INITIAL_DELAY` o `PURGE_TIMER`; además `EotwTimer.loadTimer` usa `SystemTimer.activate(int)` y no ejecuta el callback de `EotwHandler.startEotw` (mientras que `SotwTimer` sí sobrescribe `activate(int)` y sí ejecuta su callback al expirar).
- `TimerManager.deleteAllTimers()` deshabilita los timers de scoreboard, `CooldownTimer`, `RankReviveTimer` y `CustomTimer`, borra `timers.yml` y crea un `ConfigFile("timers.yml")` nuevo (recurso por defecto). No deshabilita `FactionFreezeTimer` ni `DtrRegenTimer`; si había facciones congeladas, pueden reaparecer al guardar posteriormente en el archivo nuevo.

## 8. `utilities.yml`, `kits.yml` y estado auxiliar

### `utilities.yml`

- `WORLD_SPAWN`, `NETHER_SPAWN`, `END_SPAWN`, `NETHER_EXIT`, `END_EXIT`, `ENDER_DRAGON_SPAWN`: strings de ubicación `LocationUtils` (`mundo|x|y|z|yaw|pitch`). `Config()` lee los cinco primeros en `WORLD_SPAWNS`/`WORLD_EXITS` (vacío → `null`); `EnderDragonManager` lee `ENDER_DRAGON_SPAWN` directamente. `SetSpawnCommand`, `SetExitCommand` y `EnderDragonManager.setSpawnLocation` hacen `set(...)` y `save()` inmediato.
- `MAPKIT_ITEMS`: Base64 de `ItemStack[]`; `MapkitHandler` lo carga en su constructor, lo guarda al cerrar el inventario en modo edición y en `disable()`.
- `WARPS`: mapa `nombre -> locationString`; `WarpsHandler` lo carga en su constructor, guarda en `disable()`/`saveWarps()`; `SetWarpCommand`/`DeleteWarpCommand` añaden/borran en memoria y **no** llaman a `saveWarps()` inmediatamente (se pierde si el servidor no se apaga limpiamente).

### `kits.yml`

- Mapa de nivel superior `NombreKit -> { type, delay, contents, armor }`; `type` es `NORMAL`, `KITMAP` o `SPECIAL`; `delay`: `-1` de un solo uso, `0` sin cooldown, `>0` segundos; `contents`/`armor`: Base64 generado por `InventoryUtils.itemStackArrayToBase64` (incluye longitud y objetos Bukkit).
- `KitsManager` carga todos los kits en el constructor (`KitType.fromName(null)` lanza NPE si falta `type`), deriva el permiso `lazarus.kit.<nombre>` (no está en YAML), y en `saveKits()` reescribe `type`, `delay`, `contents`, `armor` de todos los kits. `removeKit` borra la clave y guarda inmediatamente; crear/editar solo modifica memoria y se persiste en `disable()` (o en un guardado completo posterior). `loadKitFormats` lee `KITS.KIT_SIGN_FORMAT_OVERRIDES` de `config.yml`.

## 9. Riesgos y defectos de persistencia

1. **Pérdida por caída**: la mayoría de managers de juegos, hologramas, leaderboards, kits, warps, restauración, muerte/ban y userdata solo escriben en `disable()` o en eventos puntuales. Un crash/`kill -9` pierde altas/ediciones de koths, conquista, DTC, montañas, loot, schedules, hologramas, leaderboards, warps y kits. Deathban recién creado y userdata de jugadores online solo se persisten al guardar/`disable()` (userdata además en `PlayerQuitEvent` async).
2. **Claims Mongo duplicados / borrado inefectivo**: `MongoClaimsStorage.claimToDocument` genera un `ObjectId` nuevo cuando `claim.getId() == null` pero **no lo asigna** a `claim`. Cada autoguardado/guardado posterior de un claim nuevo inserta un documento adicional con otro `_id`; al deshacerse, `onClaimRemove` hace `deleteOne(eq("_id", claim.getId()))` con `id` nulo si el claim no vino precargado de Mongo, por lo que no borra los documentos insertados. Además `deleteAllPlayerFactionClaims` hace `drop()` de toda la colección (incluidos claims sistema) y reinserta solo los que quedan en memoria.
3. **Hologramas no deserializables**: `GsonUtils.HOLOGRAMS_TYPE` es `List<Hologram>` y no hay `RuntimeTypeAdapterFactory` ni discriminador registrado. Al guardar se escriben campos de la subclase (`lines` para `StaticHologram`, `leaderboardType` para `LeaderboardHologram`), pero al cargar Gson intenta instanciar la clase abstracta `Hologram` (falla con `Unable to create instance...` / `Abstract class can't be instantiated`), y no podría distinguir la subclase. Además `HologramManager` carga 20 ticks después de enable, sin try/catch, y solo guarda en `disable()`.
4. **Montañas**: `materials` no es `transient` y serializa un mapa enorme `Location -> Material`; si el mundo no está cargado al leer, `LocationTypeAdapter` devuelve `null` como clave; `loadMountains` no recalcula `materials` si faltan. `MountainTypeAdapter` no está registrado. `MountainData` no tiene constructor sin argumentos y depende de la asignación reflexiva de Gson/Unsafe.
5. **ScheduleData y Java Time**: `LocalDateTime` se serializa con campos internos de `LocalDate`/`LocalTime` (formato no portable y acoplado al JDK). En Java 8 funciona por reflexión; en Java 9+ (por ejemplo Java 21 sin `--add-opens java.base/java.time=ALL-UNNAMED`) Gson 2.9 falla al intentar acceder a `java.time.LocalDateTime#date`. Cambiar de JDK o de Gson rompe `games/schedule.json`.
6. **Userdata y configuraciones parciales**: `Userdata` deserializado sin todas las claves deja listas/mapas/`settings` en `null` y provoca NPE; `settings` solo admite la cadena de bits (un objeto `{foundOre:...}` antiguo rompe `SettingsTypeAdapter`); `checkUsernameChange` modifica el nombre en memoria y no guarda hasta la salida. `deleteAllUserdata()` JSON intenta borrar el directorio no vacío con `File.delete()`, que normalmente falla y deja archivos en disco. En Mongo `getUserdata(OfflinePlayer)` hace lectura síncrona en el hilo llamante.
7. **Borrados asíncronos y cierre Mongo**: los deletes de Mongo en eventos (`faction disband`, `player leave`, `claim remove`) usan `Tasks.async` sin espera; un `disable()` inmediato puede cerrar el cliente con tareas pendientes y perder borrados. En JSON los borrados de facciones/claims/usuarios no son inmediatos salvo hardreset; los archivos se reescriben en bloque en el siguiente guardado. Los `save*` Mongo retornan si la colección está vacía y no vacían la base de datos.
8. **Mongo sin validación/migración**: no hay índices ni migraciones; `factionFromDocument`/`*FromDocument` usan `getInteger`/`getDouble`/`getBoolean` sin defaults y lanzan NPE si faltan campos o llegan tipos inesperados; `UUID` depende del codec por defecto del driver 3.10.2. Un documento de sistema con `type` desconocido lanza en `getFactionClass`. El color de sistema en Mongo se guarda con `&`, pero en JSON los autoguardados intermedios pueden dejar `§`.
9. **Relación entre managers por orden de construcción**: `LootTypeAdapter.deserialize` llama a `KothManager` para enlazar loot por nombre; `KothManager.loadKoths` usa `FactionsManager`; `PvpProtTimer.loadTimer` usa `ClaimManager`; `ScheduleManager` depende de `KothManager`/`ConquestManager`/`DtcManager`/`EnderDragonManager` al disparar. El orden actual depende del orden explícito de `Lazarus.setupManagers()` (equivalente al orden de campos heredado); reordenar la inicialización puede causar NPE o loot sin enlazar.
10. **Guardado no atómico y concurrencia**: `FileUtils.writeString` trunca y escribe el archivo destino directamente; el autoguardado async de facciones puede coincidir con `/f save` o `disable()` sin bloqueo, y no hay archivos temporales/backups. `readWholeFile` elimina saltos de línea (si un JSON contuviera un salto literal sin escapar, se corrompería; Gson los escapa).
11. **Timers**: el cast `(int) long` antes de dividir en `PlayerTimer.loadTimer` desborda a partir de ~24,8 días; `PurgeTimer` pierde su tipo; `EotwTimer` no ejecuta el callback de inicio de EOTW al recargar; `deleteAllTimers` no deshabilita `FactionFreezeTimer` y puede resucitar su sección. Los timers no persistentes (`CombatTag`, `EnderPearl`, `Home`, `Logout`, cooldowns, `Custom`, etc.) se pierden por completo al reiniciar.
12. **Kits/utilities**: `KitType.fromName(null)` lanza NPE si a un kit le falta `type`; `removeKit` guarda solo lo que ya estaba en el `ConfigFile`, por lo que un kit recién creado aún no escrito no aparece en ese guardado parcial; `WarpsHandler` no guarda al añadir/borrar warp; `MapkitHandler` solo guarda al cerrar edición/`disable()`. `MountainManager`/`HologramManager`/`KitsManager` dependen de `new ConfigFile(...)` en su constructor (no se recargan con `/lazarus reload`).
13. **Leaderboards**: solo se guardan en `disable()`; `deleteAllLeaderboards()` limpia memoria pero no archivos hasta el siguiente guardado; si se reinicia antes, los rankings viejos vuelven. `LeaderboardHandler` usa `ConcurrentSkipListSet` con `compareTo` por valor/timestamp/clave; entradas con el mismo valor y timestamp se desempatan por UUID, pero el orden guardado no es un historial completo, solo top 10.
14. **Nombres/historial**: no existe archivo de historial de nombres; solo `Userdata.name` y `lastKills`/`lastDeaths` (máx. 5). El cambio de nombre durante la carga no se persiste hasta el guardado de salida/`disable()`.
