# Inventario de configuración del legado Lazarus

> Nota de estado (ADR 0088): este inventario describe el baseline legado congelado (`legacy-base`, 2026-12-24) y se conserva como referencia de caracterización. En el estado final los managers legados fueron sustituidos por módulos con dependencias explícitas: `MongoConfig` se integró en `MongoManager`; `MongoFactionsManager`/`MongoClaimManager` se sustituyeron por los almacenes de `modules/factions/storage` y el almacenamiento Mongo de perfiles por `modules/profiles/storage/MongoProfileStore`; `HandlerManager`/`Handler`, `CommandManager`/`BaseCommand`/`SubCommand`/`SubCommandExecutor` y `ManagerEnabler` se eliminaron; `Lazarus.setupManagers()` ya no usa reflexión ni constructores auto-adjuntos; `TabManager` se eliminó (`TabModule.service()`), igual que los wrappers legacy de scoreboard/tab y la fachada/modelos Lunar excepto `CooldownType` congelado.

Alcance: `src/main/resources/*.yml`, `config/ConfigFile.java`, `config/Config.java`, `config/Language.java`, `utils/Datastore.java`, `database/MongoManager.java` (la lectura de `MONGO.*` se integró en `MongoManager` en ADR 0088) y puntos de arranque/reload en `Lazarus.java` y `modules/topcommands`.

## 1. Recursos YAML y `config-keys.csv`

`config-keys.csv` contiene una fila por cada ruta de clave YAML de los 12 recursos, incluidas las claves contenedoras `map`/`list`. Columnas: `file,key,type,value_or_empty`.

- `key` usa `.` como separador de claves anidadas; las listas de mapas usarían `[indice]` (no existen en estos YAML).
- `type` es `map`, `list`, `string`, `int`, `double`, `boolean` o `null`.
- `value_or_empty` solo lleva valor para escalares: booleanos como `true`/`false`, saltos de línea escapados como `\n` y valores de más de 160 caracteres truncados con `...` (afecta sobre todo a los Base64 de `kits.yml`). Los nodos `map`/`list` dejan la columna vacía.
- Se incluyó `language.yml` completo porque la extracción es automática y cabe sin problema (1.601 rutas). No hay claves duplicadas `file+key`.

| Archivo | Filas CSV | Hojas escalares | Propósito / consumidor principal |
|---|---:|---:|---|
| `abilities.yml` | 359 | 247 | 27 habilidades + `DENY_USAGE`, `DENY_USAGE_DISTANCE`, `GLOBAL_COOLDOWN`; `AbilitiesManager`/`AbilityItem` y `Config` |
| `classes.yml` | 282 | 225 | 6 clases PvP (`ARCHER_CLASS`…`BOMBER_CLASS`); `Config` y `PvpClassUtils` |
| `config.yml` | 666 | 452 | Ajustes generales, Mongo, facciones, juegos, kits, handlers; `Config`, `Datastore`, `MongoManager` y lectores por sección |
| `items.yml` | 572 | 572 | Mapa `Nombre -> "id:data"`; `ItemUtils.setupItemStackMaps()` |
| `kits.yml` | 45 | 36 | 9 kits con `type`, `delay`, `contents`, `armor` Base64; `KitsManager` |
| `language.yml` | 1.601 | 1.124 | 180 secciones de prefijos/mensajes; `Language` |
| `limiters.yml` | 130 | 104 | `ENCHANTMENT_LIMITER`, `POTION_LIMITER`, `ENTITY_LIMITER`; handlers de límites |
| `scoreboard.yml` | 76 | 68 | Título, línea, footer, placeholders; `Config` |
| `tab.yml` | 24 | 10 | Header/footer, módulos y columnas del tab; `Config`, `TabModule`/`TabService` y módulos |
| `timers.yml` | 10 | 0 | Estado persistido de temporizadores; `TimerManager` |
| `utilities.yml` | 8 | 7 | Spawns, salidas, spawn del dragón, mapkit, warps; `Config` y handlers/manager del dragón |
| `plugin.yml` | 6 | 4 | Metadatos y dependencias del plugin |
| **Total** | **3.779** | **2.849** | 696 nodos `map`, 234 `list`, 2.127 `string`, 431 `int`, 16 `double`, 275 `boolean` |

## 2. `plugin.yml`

- `name: Lazarus`, `version: 1.4.6`, `main: me.qiooip.lazarus.Lazarus`, `author: qIooIp`.
- `loadbefore`: `ShopGUIPlus`.
- `softdepend` (23): `AquaCore`, `AtomAPI`, `Chronium`, `CoreAPI`, `Core`, `GroupManager`, `HestiaCore`, `LuckPerms`, `mCore`, `MizuAPI`, `NCore`, `PermissionsEx`, `PowerfulPerms`, `Spark`, `UltraPermissions`, `Zoom`, `Zoot`, `zPermissions`, `Vault`, `ViaVersion`, `ProtocolSupport`, `MineIsland`, `LunarClientAPI`.
- No declara `depend`. Vault se registra como proveedor de economía si está habilitado (`registerVaultSupport()`).
- Desajuste conocido: `plugin.yml` declara `LunarClientAPI`, pero `Lazarus.checkLunarClient()` y `LegacyLunarWiring.createModuleIfEnabled` comprueban `isPluginEnabled("LunarClient-API")`. Con `LUNAR_CLIENT_API_ENABLED: true` y el plugin con el otro nombre, Lazarus se deshabilita y no crea `LunarModule`.

## 3. Carga de configuración (`ConfigFile`, `Config`, `Language`)

### `ConfigFile`

`ConfigFile extends YamlConfiguration`.

- Constructor `ConfigFile(String name)`: apunta a `<dataFolder>/<name>`. Si no existe, llama a `saveResource(name, false)` (copia el recurso embebido, sin sobrescribir archivos existentes) y luego hace `load(file)`.
- Si falla la carga (`IOException` o `InvalidConfigurationException`), registra el error enmarcado y lanza `RuntimeException`. En `onEnable` eso deshabilita el plugin; en usos posteriores (`KitsManager`, `TimerManager`, reload) no hay recuperación específica.
- `save()` escribe el YAML actual en disco; un `IOException` solo imprime stacktrace.
- Valores por defecto propios:
  - `getInt(path)` → `super.getInt(path, 0)`.
  - `getDouble(path)` → `super.getDouble(path, 0.0)`.
  - `getBoolean(path)` → `super.getBoolean(path, false)`.
  - `getString(path)` → `super.getString(path, "")` y después `Color.translate(...)` (`ChatColor.translateAlternateColorCodes('&', ...)`).
  - `getStringList(path)` → lista vacía si falta y traduce cada línea con `Color.translate`.
- `getSection(path)` delega en `YamlConfiguration` y puede devolver `null`; muchos consumidores hacen `section.getKeys(false)` sin comprobar `null` (riesgo de NPE si se elimina una sección).
- Las lecturas hechas con `ConfigurationSection.getString/...` (por ejemplo `section.getString("X")`) **no** traducen colores; solo lo hacen `ConfigFile.getString`/`getStringList`. Varios consumidores traducen después explícitamente con `Color.translate`.
- La sobrecarga `getInt(path, default)` no está sobrescrita; se usa en `COMBAT_LOGGER.VILLAGER_PROFESSION` con default `2`.

### Orden de inicialización y estáticos

1. `Lazarus.onEnable()` fija `instance`, `Config.START_TIME`, inicializa NMS y carga en orden: `config.yml`, `language.yml`, `scoreboard.yml`, `tab.yml`, `classes.yml`, `limiters.yml`, `abilities.yml`, `items.yml`, `utilities.yml` (todos como `ConfigFile`).
2. El primer acceso a `Datastore.DATASTORE` (al imprimir el datastore) ejecuta su bloque estático: lee `DATASTORE` con `getConfig().getString("DATASTORE")` y hace `Datastore.valueOf(value)`. Solo acepta exactamente `JSON` o `MONGO`; cualquier otro valor o excepción de `valueOf` cae a `JSON`. No se recarga sin reiniciar.
3. `beforeInit()` ejecuta `ChatHandler.setup()`, `ItemUtils.setupItemStackMaps()` (lee `items.yml`), `PlayerUtils.setupMetadataValue()`, `registerGson()`, `registerVaultSupport()`, `new Config()` y `new Language()`.
4. `Config` y `Language` son clases de utilidades estáticas: sus constructores rellenan campos `public static` releyendo los `ConfigFile`. Si se llama de nuevo a `new Config()` (reload), se reasignan los estáticos; los managers/handlers que copiaron valores en su constructor no se reconstruyen.
5. `checkLunarClient()` comprueba `LUNAR_CLIENT_API_ENABLED` y `LunarClient-API`; si falta, deshabilita el plugin.
6. `setupDatastore()` crea y arranca `FactionsModule` y `ClaimsModule` (JSON o Mongo con `MongoManager`), `ProfilesModule` y `TimersModule`, adjuntando las fachadas `FactionsManager`/`ClaimManager`/`TimerManager` antes de `core.start()`; `timers.yml` se carga en `TimersModule.start()`.
7. `setupManagers()` arranca explícitamente los 79 módulos de managers en el orden heredado (sin reflexión ni `ManagerEnabler`); `TabModule` solo se crea si `TAB_ENABLED` y `LunarModule` si `LUNAR_CLIENT_API_ENABLED` y el plugin `LunarClient-API` está habilitado. `finishStartup()` emite el log final y fija `fullyEnabled=true`.

### Reload (`/lazarus reload`)

`LazarusCommand.reloadConfigs()` vuelve a crear `ConfigFile` para `config.yml`, `language.yml`, `scoreboard.yml`, `tab.yml`, `classes.yml`, `limiters.yml` e `items.yml`, y ejecuta `new Config()` y `new Language()`.

- **No** recarga `abilities.yml` ni `utilities.yml`.
- **No** recarga `kits.yml` ni `timers.yml` (los gestionan `KitsManager`/`TimerManager`, que no se recrean).
- **No** reinicializa `Datastore`, `MongoManager` (lectura de `MONGO.*`), handlers de límites, ítems de staff/settings/stats, rangos, recompensas de killstreak, habilidades, kits, timers ni managers de juego. Cambiar `DATASTORE`/`MONGO.*` requiere reinicio.
- Los módulos de `tab.yml` leen secciones en su construcción; `TabModule` captura el `ConfigFile` y `modules/display/tab/TabUpdaterImpl` lee las listas `LEFT/CENTER/RIGHT/FAR_RIGHT` de ese `TabConfig`. En general, tras reload solo se actualizan los estáticos de `Config`/`Language` y los consumidores que lean el `ConfigFile` en caliente.

## 4. `config.yml`: secciones, defaults y semántica

### Conexión y núcleo

| Clave | Default | Notas |
|---|---|---|
| `LICENCE` | `""` | Presente en YAML; no hay ninguna lectura en el código Java. |
| `DATASTORE` | `"JSON"` | Leído por `Datastore`; `JSON` o `MONGO` exactos; inválido → `JSON`; solo al arrancar. |
| `MONGO.USE_CONNECTION_STRING` | `false` | Si es `true` usa `MONGO.CONNECTION_STRING` e ignora IP/puerto/credenciales. |
| `MONGO.CONNECTION_STRING` | `""` | `ConnectionString` directa. |
| `MONGO.SERVER_IP` / `SERVER_PORT` | `localhost` / `27017` | Solo si no se usa connection string. |
| `MONGO.DATABASE_NAME` | `hcf` | Base de datos. |
| `MONGO.AUTH.ENABLED` / `USER` / `PASSWORD` | `true` / `""` / `""` | Credencial `createCredential(USER, DATABASE_NAME, PASSWORD)` si auth activa y no hay connection string. |
| `TIMEZONE` | `Europe/Zagreb` | `TimeZone.getTimeZone`; sin validación explícita (un valor inválido cae al fallback del JDK, GMT). |
| `DATE_FORMAT` | `dd.MM HH:mm:ss` | `SimpleDateFormat` para historiales y logs. |
| `SEND_TO_HUB_ON_KICK.ENABLED` / `HUBS` | `false` / `["Hub"]` | Envío al hub al expulsar. |
| `JOIN_WELCOME_MESSAGE_ENABLED` | `true` | Mensaje de bienvenida. |
| `COMMANDS_COOLDOWN` | `2` | Segundos. |
| `DEFAULT_CHAT_DELAY` | `0` | Segundos. |
| `CHAT_FORMAT.*` | `ENABLED: true`, `USE_PLAYER_DISPLAY_NAME: false`, formatos con `&` | Formato de chat y faction. |
| `LUNAR_CLIENT_API_ENABLED` | `false` | Requiere plugin `LunarClient-API`; ver desajuste en `plugin.yml`. |
| `FORCED_WAYPOINTS_ENABLED`, `STAFF_MODULES_ENABLED`, `TEAM_VIEW_ENABLED`, `COOLDOWNS_ENABLED` | `true` | Flags de módulos Lunar. |
| `FORCED_WAYPOINTS` | 13 waypoints (`SPAWN`, `NETHER_SPAWN`, `END_SPAWN`, `CONQUEST_*`, `KOTH`, `DTC`, `END_EXIT`, `FACTION_RALLY`, `FACTION_HOME`, `FOCUSED_FACTION_HOME`) | `NAME`, `COLOR` hex, `FORCED`; lo lee `LunarWaypointService` a través de `LegacyLunarSettings`. |
| `COOLDOWNS` | 6 entradas (`APPLE`, `COMBAT_TAG`, `ENDERPEARL`, `HOME`, `LOGOUT`, `STUCK`) | `NAME`, `MATERIAL_ID`; lo lee `LunarCooldownService` a través de `LegacyLunarSettings`. |
| `NAMETAGS.ENABLED` / `FACTION` | `true` / `"&6[<faction> &7\u2503 <dtr>&6]"` | Nametags Lunar. |
| `SERVER_RULES` | `MINIMAP_STATUS: NEUTRAL`, `LEGACY_ENCHANTING: true`, `SERVER_HANDLES_WAYPOINTS: true` | Lo lee `LunarClientService` a través de `LegacyLunarSettings`. |
| `FORCE_DISABLED_MODS` | `["skyblockAddons"]` | Lista de mods. |
| `DISABLED_LAZARUS_COMMANDS` / `DISABLED_FACTION_SUBCOMMANDS` | `["cmd1","cmd2"]` / `["subcmd1","subcmd2"]` | Se normalizan a minúsculas. |
| `ONLINE_RANK_ANNOUNCER_ENABLED` / `INTERVAL` | `true` / `600` | `ONLINE_RANK_ANNOUNCER.<n>` (`PERMISSION`, `RANK_PREFIX`) lo lee `RankAnnouncerHandler` por sección. |
| `REDUCED_DURABILITY_LOSS.*` / `REDUCED_DURABILITY_MATERIALS` | `true`, `30%`, 21 entradas `id:data` (20 materiales únicos) | Lista parseada con `ItemUtils.parseItem`; entradas inválidas se descartan. |
| `CLAIM_WAND` / `SELECTION_WAND` | `MATERIAL_ID: "294:0"`, `NAME`, `LORE` | Leídos por `SelectionManager`; material por defecto si falla el parseo: `GOLD_HOE`. |

### Facciones, claims y relaciones

| Clave | Default | Notas |
|---|---|---|
| `FACTIONS_AUTO_SAVE` | `30` | Minutos; tarea async cada `valor * 60 * 20` ticks. |
| `SHOW_FACTION_INFO_ON_JOIN` | `true` | Información al entrar. |
| `FACTION_DTR.DTR_PER_PLAYER` / `MAX_DTR` / `MIN_DTR` / `SOLO_FACTION_DTR` | `0.9` / `6.5` / `-6.5` / `1.1` | DTR por jugador, máximo, mínimo y facción solo. |
| `FACTION_DTR.REGEN_PER_MINUTE` / `FREEZE_DURATION` | `0.1` / `45` | Regen por minuto; congelación en minutos. |
| `FACTION_DTR.DTR_DEATH_LOSS` | `OVERWORLD: 1`, `NETHER: 0.5`, `END: 1` | Pérdida por mundo. |
| `FACTION_DTR.DTR_CHARACTERS.*` | `FULL_DTR`, `REGENERATING`, `FROZEN` con `&` | Símbolos de scoreboard. |
| `FACTION_PLAYER.FACTION_LIMIT` | `15` | Límite de miembros. |
| `FACTION_PLAYER.JOIN/LEAVE/DISBAND/UNCLAIM_WHILE_FROZEN` | `false` / `true` / `false` / `false` | Restricciones con facción congelada. |
| `FACTION_PLAYER.LEAVE_WHILE_IN_OWN_CLAIM`, `PLAYERS_TAKE_OWN_DAMAGE`, `ALLY_FRIENDLY_FIRE` | `false`, `true`, `false` | Reglas PvP/claims. |
| `FACTION_PLAYER.WARZONE_BREAK_AFTER.OVERWORLD` / `NETHER` | `300` / `200` | Bloques/condición de ruptura en warzone. |
| `FACTION_PVP_CLASS_LIMIT.*` | `ARCHER: 3`, `BARD: 2`, `MINER: -1`, `ROGUE: 2`, `MAGE: 2`, `BOMBER: 2` | `-1` sin límite; si falta una clave, `ConfigFile.getInt` devuelve `0`. |
| `FACTION_MAX_ALLIES` | `0` | `0` desactiva alianzas. |
| `FACTION_MAP_RADIUS` | `32` | Radio de pilares del mapa de claims. |
| `FACTION_CLAIM.MUST_BE_CONNECTED` / `MAX_CLAIMS` / `CLAIMS_PER_PLAYER` | `true` / `6` / `1` | Límites de claims. |
| `FACTION_CLAIM.MIN_CLAIM_SIZE` / `MAX_CLAIM_SIZE` / `CLAIM_BUFFER` | `5` / `40` / `2` | Tamaño y buffer. |
| `FACTION_CLAIM.CLAIM_BUFFER_IGNORE_ROADS` | `true` | Ignora buffer junto a roads. |
| `FACTION_CLAIM.CLAIM_PRICE_PER_BLOCK` / `UNCLAIM_PRICE_MULTIPLIER` | `0.5` / `0.5` | Precio y reembolso. |
| `FACTION_CLAIM.LIQUID_FLOW_FROM_WILDERNESS_TO_CLAIMS` | `false` | Flujo de líquidos. |
| `WARZONE_RADIUS.OVERWORLD/NETHER/END` | `1000` / `500` / `500` | Radio de warzone por mundo. |
| `FACTION_TOP.*` | `ALLOW_NEGATIVE_POINTS: true`, `KILL: 5`, `DEATH: -5`, `KOTH_CAP: 20`, `CONQUEST_CAP: 100`, `DTC_DESTROY: 30` | Puntos de ranking de facción. |
| `FACTION_RALLY.EXPIRE_AFTER` / `INCLUDE_Y_COORDINATE` | `600` / `true` | Rally en segundos. |
| `SYSTEM_FACTION_NAMES.WILDERNESS` / `WARZONE` | `&2Wilderness` / `&4Warzone` | Nombres de facciones sistema. |
| `HOME_WARMUP.*` | `OVERWORLD: 10`, `NETHER: 30`, `END: 30`, `ENEMY_TERRITORY: 20` | Segundos. |
| `DENY_HOME_TELEPORT_FROM_ENEMY_TERRITORY` | `true` | Deniega home en territorio enemigo. |
| `FACTION_STUCK.WARMUP` | `60` | Segundos. |
| `FACTION_STUCK.ALLOWED_MOVEMENT_RADIUS` | `5` | **Se eleva al cuadrado al cargar** (`5 -> 25`) y se compara con `distanceSquared`. |
| `FACTION_CREATE_COOLDOWN` / `FACTION_RENAME_COOLDOWN` / `FACTION_OPEN_CHANGE_COOLDOWN` | `30` / `30` / `30` | Segundos. |
| `FACTION_NAME.MINIMUM_LENGTH` / `MAXIMUM_LENGTH` / `DISALLOWED_NAMES` | `3` / `15` / 4 nombres | Lista normalizada a minúsculas. |
| `RELATION_COLORS.*` | `TEAMMATE_COLOR: &a`, `ALLY_COLOR: &d`, `ENEMY_COLOR: &c`, `ARCHER_TAGGED_COLOR: &4`, `FOCUSED_COLOR: &b&l`, `SOTW_COLOR: &6`, `STAFF_MODE_COLOR: &8[&bS&8] &b` | Colores de relaciones. |

### Juegos, economía y kits

| Clave | Default | Notas |
|---|---|---|
| `CONQUEST.*` | `CAP_TIME: 30`, `POINTS_PER_CAP: 1`, `DEATH_PENALTY: 20`, `POINTS_TO_WIN: 300`, `ALLOW_NEGATIVE_POINTS: false` | `CONQUEST_CAPPED_SIGN` (`ENABLED: true`, `NAME`, `LORE`) también se carga en `Config`. |
| `DTC.CORE_BREAKS` / `BREAK_MESSAGE_INTERVAL` | `300` / `50` | Rupturas de núcleo y frecuencia de anuncio. |
| `KOTH.DEFAULT_CAP_TIME` / `CAPPING_MESSAGE_INTERVAL` / `NOBODY_CAPPING_MESSAGE_INTERVAL` / `ANTI_SPAM_MESSAGE_DELAY` / `MAX_RUNNING_KOTHS_AT_THE_SAME_TIME` | `900` / `30` / `60` / `3` / `2` | `ANTI_SPAM_MESSAGE_DELAY` se multiplica por `1000` al cargar (queda en ms). `KOTH_CAPPED_SIGN` (`ENABLED`, `NAME`, `LORE`) se carga en `Config`. |
| `KILL_THE_KING.*` | `DENY_ITEM_DROP: true`, `AUTO_REWARD_ENABLED: true`, `REWARD` con 2 comandos | Recompensa al asesino del rey. |
| `MOUNTAIN_RESPAWN_INTERVAL` / `MOUNTAIN_MESSAGE_INTERVAL` | `1800` / `300` | Segundos. |
| `ENDER_DRAGON.NAME` / `HEALTH` | `&5&lEnder dragon` / `600` | Nombre y vida del dragón. |
| `LOOT.DEFAULT_REWARD_AMOUNT` / `RANDOMIZE_REWARDS` / `INVENTORY_NAME` / `INVENTORY_SIZE` | `1` / `false` / `&3&l<event>'s &4&lloot` / `9` | Tamaño de inventario de loot. |
| `SCHEDULE.LIST_EVENT_AMOUNT` | `3` | Eventos mostrados en `/schedule next`. |
| `MAX_BALANCE` / `DEFAULT_BALANCE.PLAYER` / `DEFAULT_BALANCE.FACTION` | `1000000` / `200` / `0` | Economía. |
| `BUY_SIGN.LINES` / `SELL_SIGN.LINES` | 4 líneas cada uno | Plantillas de carteles. |
| `KITMAP_MODE.*` | `ENABLED: false`, `DISABLE_DEATHBAN: true`, `DISABLE_DTR_LOSS: false`, `DISABLE_ITEM_DROP_IN_SAFEZONE: true`, `PVP_TIMER_ENABLED: false`, `SPAWN_TELEPORT_DELAY: 10` | Modo kitmap. |
| `KITMAP_CLEAR_ITEMS.*` | `ENABLED: true`, `INTERVAL: 30` | Limpieza de ítems en segundos. |
| `KITMAP_KILL_REWARD.*` | `ENABLED: true`, `COMMANDS` con `econ give <player> 150` | Recompensa por kill. |
| `KITMAP_KILLSTREAK.*` | `ENABLED: true`, `KILLS` con umbrales `3,5,10,15,20,25` | La sección `KILLS` la lee `KillstreakHandler`; claves no enteras se ignoran. |
| `KITS.FIRST_JOIN_KIT_ENABLED` / `FIRST_JOIN_KIT` / `KIT_SIGN_FORMAT` | `true` / `Starter` / 4 líneas | `KIT_SIGN_FORMAT_OVERRIDES` (7 kits) la lee `KitsManager` directamente. |
| `INVENTORY_RESTORE.ENABLED` / `FILE_CACHE` | `true` / `48` | Restauración de inventario; caché en horas. |
| `DEATHBAN.ENABLED` / `DEFAULT_BAN_TIME` | `true` / `180` | Minutos de ban por defecto. `DEATHBAN.BAN_TIMES` (`30..90` con permisos) la lee `DeathbanManager` por sección, en orden de inserción. |
| `DEFAULT_LIVES` | `0` | Vidas iniciales de usuario nuevo. |

### Handlers, staff y utilidades

| Clave | Default | Notas |
|---|---|---|
| `PLAYER_SETTINGS.INVENTORY_NAME` / `INVENTORY_SIZE` | `&4&lYour settings` / `45` | La sección `PLAYER_SETTINGS.SETTINGS` (8 ítems) la lee `SettingsHandler` directamente. |
| `CHAIN_ARMOR_RECIPE.ENABLED` / `MATERIAL` | En `config.yml`: `true` / `IRON_FENCE` | **Bug de lectura:** `Config` lee `CHAIN_ARMOR_RECIPE` desde `classes.yml`, no desde `config.yml`. Como `classes.yml` no define esa sección, el valor efectivo es `ENABLED=false` y `MATERIAL=null` salvo que se añada a `classes.yml`. |
| `BLOCKED_COMMANDS.DISABLE_COLON` / `COMMANDS` | `true` / 7 comandos | Comandos bloqueados. |
| `BOTTLE.DROP_ON_DEATH` / `NAME` / `LORE` | `true` / `&6&lExp Bottle` / 2 líneas | Botella de experiencia. |
| `BREWING_SPEED_MULTIPLIER` / `FURNACE_SPEED_MULTIPLIER` | `3` / `3` | Multiplicadores. |
| `COBWEB_REMOVER.*` | `ENABLED: true`, `REMOVE_AFTER: 30` | Eliminación de telarañas. |
| `COMBAT_LOGGER.*` | `TYPE: SKELETON`, `TIME: 15`, `VILLAGER_PROFESSION: 2`, `NAME_FORMAT` | Tipo desconocido → `SKELETON`; profesión usa `getInt(path, 2)` (default 2). |
| `COMBAT_TAG.*` | `DURATION: 30`, `DISABLE_END_ENTRY: false`, `DISABLE_ENDERCHESTS: false`, `PLACE_BLOCKS: true`, `BREAK_BLOCKS: true`, `DISABLED_COMMANDS: ["/spawn"]` | Etiqueta de combate. |
| `CROWBAR.*` | `MATERIAL_ID: "294:0"`, `SPAWNER_USES: 1`, `PORTAL_USES: 6`, `DISABLE_IN_WARZONE: false` | Ítem y usos de crowbar. |
| `DEATH_SIGN.*` | `ENABLED: true`, `NAME`, `LORE` | Carteles de muerte. |
| `ENDER_PEARL.*` | `COOLDOWN_ENABLED: true`, `COOLDOWN_TIME: 15`, `REFUND_ENDER_PEARL_ON_CANCEL: true` | Cooldown de perla. |
| `EOTW_TIMER.CLEAR_DEATHBANS_ON_START` | `true` | Limpia deathbans al iniciar EOTW. |
| `EXPERIENCE_AMPLIFIER.LOOTING` / `FORTUNE` | `3` / `3` | Amplificadores de experiencia. |
| `FOUND_ORE.ENABLED` | `true` | Mensajes de mineral encontrado. |
| `FREEZE.MESSAGE_INTERVAL` / `DISABLED_COMMANDS` | `10` / 5 comandos | Congelación de staff. |
| `GLISTERING_MELON.EASY_CRAFTING` | `true` | Crafteo fácil. |
| `GOLDEN_APPLE.NORMAL.*` / `ENCHANTED.*` | `ON_SCOREBOARD: true`, `COOLDOWN: 120` / `true`, `7200` | Cooldowns en segundos. |
| `HEAD_DROP.ENABLED` / `SKULL_NAME_FORMAT` | `true` / `&b<player>'s head` | Cabezas al morir. |
| `LFF_COMMAND.COOLDOWN` | `300` | Segundos. |
| `LIST_COMMAND.NO_STAFF_ONLINE` / `SHOW_VANISHED_STAFF` | `No staff` / `false` | Lista de jugadores. |
| `LOGOUT_DELAY` | `30` | Segundos. |
| `MAPKIT.INVENTORY_NAME` / `INVENTORY_SIZE` | `&4&lMapKit` / `54` | Inventario de mapkit. |
| `MINECART_ELEVATOR.*` | `ENABLED: true`, `DISABLED_IN_COMBAT: true`, `OWN_CLAIM_ONLY: false` | Elevadores de vagoneta. |
| `MOB_STACK.*` | `ENABLED: true`, `COLOR: RED`, `RADIUS: 15`, `MAX_AMOUNT: 200`, `ENTITIES` 5 | Nombres de entidades normalizados a mayúsculas. |
| `PVP_PROTECTION.DURATION` / `DISABLE_END_ENTRY` / `CAN_ENTER_OWN_CLAIM` | `3600` / `false` / `false` | Protección PvP. `DISABLED_ITEMS` y `PICKUP_DENY_ITEMS` existen en YAML pero no se cargan en `Config` ni se usan para poblar `PvpProtHandler` (listas vacías). |
| `RANK_REVIVE_COMMAND.<n>` | 2 rangos (`ENABLED` no; `RANK_NAME`, `PERMISSION`, `COOLDOWN: 30/60`) | Leído por `RankReviveHandler` por sección. |
| `RECLAIM_COMMAND.<n>` | 2 rangos con `RANK_NAME`, `PERMISSION`, `COMMANDS` | Leído por `ReclaimHandler` por sección. |
| `RENAME_COMMAND.MAX_LENGTH` / `BLACKLISTED_WORDS` | `64` / 2 palabras | Palabras normalizadas a minúsculas. |
| `REPORT_COMMAND.COOLDOWN` / `REQUEST_COMMAND.COOLDOWN` | `60` / `60` | Segundos. |
| `SIGN_ELEVATOR.*` | `ENABLED: true`, `DISABLED_IN_COMBAT: true`, `OWN_CLAIM_ONLY: false`, `ELEVATOR_UP/DOWN` 4 líneas | Carteles elevador. |
| `SOTW_TIMER.*` | `DEFAULT_TIME: 120`, `SPAWN_MOBS_FROM_SPAWNERS_ONLY: true`, `HIDE_PLAYERS: true` | Minutos por defecto. |
| `SPAWN_CREDITS.*` | `INITIAL_SPAWN_CREDITS: 0`, `SPAWN_TELEPORT_DELAY: 10` | Créditos de spawn. |
| `STAFF_MODE.STAFF_MODE_ON_JOIN_ENABLED` | `false` | Staff mode al entrar. `STAFF_MODE_ITEMS` (8 ítems) lo lee `StaffModeManager` por sección. |
| `STATS_COMMAND.INVENTORY_NAME` / `INVENTORY_SIZE` | `&cStats &7- &6<player>` / `45` | `STATS_COMMAND.INVENTORY_ITEMS` (10 ítems) lo lee `StatsHandler`. |
| `STAT_TRAK.*` | `ENABLED: true`, `KILLS_FORMAT`, `KILL_STRING`, `TRACKING_ITEMS` (5 espadas) | `TRACKING_ITEMS` a mayúsculas. |
| `STRENGTH_NERF.*` | `ENABLED: true`, `STRENGTH_1_NERF_PERCENTAGE: 40`, `STRENGTH_2_NERF_PERCENTAGE: 50`, `REMOVE_STRENGTH_ON_END_ENTER: true` | Nerf de fuerza. |
| `SUBCLAIMS.*` | `SIGN_TITLE`, `LEADER_ONLY`, `CO_LEADERS_ONLY`, `CAPTAINS_ONLY` | Subclaims. |
| `UNREPAIRABLE_ITEM_LORE` | `&cUnrepairable` | Lore de ítems no reparables. |
| `VANISH.VANISH_ON_JOIN_ENABLED` | `true` | Vanish al entrar. |

### Cambios de unidades y lecturas erróneas en `Config`

- `FACTION_STUCK_ALLOWED_MOVEMENT_RADIUS = radio * radio`.
- `KOTH_ANTI_SPAM_MESSAGE_DELAY = segundos * 1000L`.
- `BARD_MAX_ENERGY` y `MAGE_MAX_ENERGY = valor * 1000` (leídos de `classes.yml`).
- `DENY_SPAWNER_PLACE_IN_NETHER` se lee de `DENY_SPAWNER_PLACE.IN_END` (no de `IN_NETHER`): `IN_END` controla ambos campos.
- `CHAIN_ARMOR_RECIPE` se lee de `classes.yml` (ver tabla anterior).
- `Config` lee `abilities.yml`, `scoreboard.yml`, `tab.yml`, `classes.yml` y `utilities.yml` además de `config.yml`; no existen secciones `CHAIN_ARMOR_RECIPE` en `classes.yml` ni `MONGO`/`DATASTORE` en `Config`.

## 5. Resto de recursos YAML

### `abilities.yml`

- Secciones globales: `DENY_USAGE` (por mundo), `DENY_USAGE_DISTANCE.<mundo>.ENABLED/BLOCKS`, `GLOBAL_COOLDOWN.ENABLED/DURATION` (default `true`/`10`), leídas en `Config`.
- 27 habilidades con `ENABLED`, `DISPLAY_NAME`, `COOLDOWN`, `ITEM` (`ENCHANTED_GLOW`, `MATERIAL_ID`, `NAME`, `LORE`) y claves específicas por habilidad (`EFFECTS`, `DURATION`, `RADIUS`, `HITS`, `DISTANCE`, `VECTOR`, etc.). Las lee `AbilityItem.loadAbilityData` mediante `abilitiesFile.getSection(...)`; si la sección o el ítem no se pueden cargar, registra error y no activa la habilidad. Si falta sección, en `AbilityItem` se comprueba `section == null`, pero `AbilitiesManager` no recrea habilidades en reload.

### `classes.yml`

- Seis clases: `ARCHER_CLASS`, `BARD_CLASS`, `MINER_CLASS`, `ROGUE_CLASS`, `MAGE_CLASS`, `BOMBER_CLASS`.
- Claves comunes: `ENABLED` (todas `true`), `WARMUP` (`10`), `PASSIVE_EFFECTS` (efecto → nivel), `CLICKABLE_POTION_EFFECTS` (Archer/Rogue), `CLICKABLE_ITEMS`/`HOLDABLE_ITEMS` (Bard/Mage), `POTION_EFFECT_REWARDS` (Miner), `BACKSTAB`/`EFFECTS` (Rogue), `TNT_GUN`/`KNOCKBACK` (Bomber).
- `Config` solo lee `enabled`, `warmup`, `ARCHER_CLASS.ARCHER_TAG.*`, `BARD_CLASS.MAX_ENERGY`/`COMBAT_TAG_ON_CLICKABLE_ITEM`, `ROGUE_CLASS.BACKSTAB.*`, `MAGE_CLASS.MAX_ENERGY`/`COMBAT_TAG_ON_CLICKABLE_ITEM`, `BOMBER_CLASS.COMBAT_TAG_ON_TNT_USE` y (erróneamente) `CHAIN_ARMOR_RECIPE`.
- El resto lo leen `PvpClassUtils`, `Miner` y `Rogue` con `getSection` directo; `CHAT_COLOR` se traduce con `Color.translate` en `PvpClassUtils` (con default `&b`). Efectos pasivos usan `nivel - 1` como amplificador.

### `items.yml`

- 572 entradas `Nombre: "id:data"` (por ejemplo `Stone: "1:0"`), con nombres duplicados de material/datos para aliases.
- `ItemUtils.setupItemStackMaps()` se ejecuta antes de `new Config()` y crea `ITEMS_BY_NAME` (case-insensitive) y `ITEMS_BY_MATERIAL` (`id:data -> nombre`). `ItemUtils.parseItem` acepta nombre, `Material` por nombre o `id:data` numérico; entradas inválidas se filtran en listas de `Config`.

### `kits.yml`

- 9 kits: `Archer`, `Bard`, `Diamond`, `Builder`, `Rogue`, `Mage`, `Bomber`, `King`, `Starter`.
- Forma por kit: `type` (`NORMAL`, `KITMAP`, `SPECIAL`), `delay` (`-1` de un solo uso, `0` sin cooldown, `>0` segundos), `contents` y `armor` en Base64 (`BukkitObjectOutputStream`, con `writeInt(length)` y objetos `ItemStack`).
- `KitsManager` carga el archivo con `new ConfigFile("kits.yml")` (no se recarga con `/lazarus reload`), deriva `permission = "lazarus.kit." + nombre`, y en `saveKits()` reescribe `type`, `delay`, `contents`, `armor` de todos los kits. `KitType.fromName` captura `IllegalArgumentException` pero no `NullPointerException`: un kit sin `type` rompe la carga.
- `removeKit` borra la clave y guarda de inmediato; crear/editar kit solo modifica memoria y se persiste en `disable()`/siguiente guardado completo.

### `language.yml`

- 180 claves de primer nivel; `Language` asigna campos estáticos con `getString`/`getStringList` (por lo que heredan traducción de color y defaults vacíos). Incluye prefijos (`PREFIX`, `FACTION_PREFIX`, `KIT_PREFIX`, etc.), mensajes por comando/sección y `WORLD_NAMES`.
- `FACTIONS.HELP_COMMAND.PAGES.<n>` se carga dinámicamente en `Language.FACTIONS_HELP_PAGES` (mapa `Integer -> List<String>`).
- Todas las rutas y valores escalares están en `config-keys.csv`.

### `limiters.yml`

- `ENCHANTMENT_LIMITER`: valor `-1` = sin cambio, `0` = deshabilitar encantamiento, `>0` = nivel máximo. `EnchantLimiterHandler` ignora `-1`.
- `POTION_LIMITER.<EFECTO>`: `LEVEL` (`-1` sin cambio, `0` deshabilita, `>0` nivel máximo) y `EXTENDED` (si `false`, prohíbe pociones extendidas de ese efecto). `PotionLimiterHandler` ignora `LEVEL == -1`.
- `ENTITY_LIMITER.<ENTIDAD>`: `true` permite spawn, `false` lo bloquea; `EntityLimiterHandler` construye un `EnumSet` con las entradas `false`.
- Los tres handlers leen las secciones una sola vez en su constructor; `/reload` no recarga sus límites. Secciones faltantes provocan NPE en `getSection(...)`.

### `scoreboard.yml`

- `SCOREBOARD_TITLE`, `SCOREBOARD_LINE.COLOR/INVISIBLE/AFTER_EVERY_SECTION` (default `&7`/`false`/`true`), `SCOREBOARD_FOOTER.ENABLED/PLACEHOLDER` (`true`/`&7lazarus.com`), y placeholders de staff, rally, PvP, eventos, kits, cooldowns y demás.
- Todo se carga en campos estáticos de `Config` durante `new Config()`. Las placeholders vacías desactivan su línea. No hay caché persistente de scoreboards.

### `tab.yml`

- `TAB_ENABLED: true`; `TAB_HEADER` y `TAB_FOOTER` son listas que `Config` une con `\n`.
- Secciones de módulos: `FACTION_INFO_MODULE`, `PLAYER_LIST_MODULE`, `NEXT_KOTH_MODULE` (`ENABLED`, `START_SLOT`, textos/lore), y columnas `LEFT`, `CENTER`, `RIGHT`, `FAR_RIGHT` (20 líneas cada una).
- `TabModule`/`TabService` solo se instancia si `TAB_ENABLED` al arrancar; los módulos de tab leen `ENABLED`/`START_SLOT` en su constructor. No hay persistencia de tab.

### `timers.yml`

- Recurso por defecto con 10 secciones vacías: `PvpProtTimer`, `AppleTimer`, `GAppleTimer`, `RankReviveTimer`, `EotwTimer`, `SotwTimer`, `KeySaleTimer`, `SaleTimer`, `PurgeTimer`, `FactionFreezeTimer`.
- Es estado de ejecución escrito por `TimerManager` al deshabilitar y leído al crear `TimerManager`; el formato exacto y los temporizadores persistentes están en `data-formats.md`.

### `utilities.yml`

- `WORLD_SPAWN`, `NETHER_SPAWN`, `END_SPAWN`, `NETHER_EXIT`, `END_EXIT`, `ENDER_DRAGON_SPAWN`: cadenas de ubicación con formato `world|x|y|z|yaw|pitch` (vacías por defecto). Las de spawns/salidas las lee `Config`; `ENDER_DRAGON_SPAWN` la lee `EnderDragonManager` directamente. `SetSpawnCommand`/`SetExitCommand`/`EnderDragonManager.setSpawnLocation` guardan el YAML inmediatamente.
- `MAPKIT_ITEMS`: Base64 de `ItemStack[]` (inventario completo); lo carga/guarda `MapkitHandler` al editar/cerrar o en `disable()`.
- `WARPS`: mapa `nombre -> ubicación`; lo carga `WarpsHandler` y lo guarda en `disable()` (añadir/borrar warp no guarda inmediatamente).

## 6. Riesgos de configuración detectados

1. `CHAIN_ARMOR_RECIPE` está en `config.yml` pero se lee de `classes.yml`; la receta personalizada queda desactivada por defecto.
2. `DENY_SPAWNER_PLACE.IN_NETHER` se ignora; se usa `IN_END` para ambos mundos.
3. `/lazarus reload` no recarga `abilities.yml`, `utilities.yml`, `kits.yml`, `timers.yml` ni reinicializa handlers/managers que copiaron configuración; `DATASTORE`/`MONGO` tampoco cambian sin reinicio.
4. Muchas secciones se leen con `getSection(...).getKeys(...)` sin comprobar `null`: borrar una sección requerida (`DEATHBAN.BAN_TIMES`, `PLAYER_SETTINGS.SETTINGS`, `STAFF_MODE_ITEMS`, `KITMAP_KILLSTREAK.KILLS`, `POTION_LIMITER`, etc.) puede lanzar NPE.
5. `Color.translate` solo se aplica en `ConfigFile.getString/getStringList`; valores leídos por `ConfigurationSection` dependen de que el consumidor traduzca. `&` en lugar de `§` es el formato de entrada esperado.
6. `PVP_PROTECTION.DISABLED_ITEMS` y `PICKUP_DENY_ITEMS` no se cargan en el código legado; las listas de `PvpProtHandler` quedan vacías. `LICENCE` tampoco se lee.
7. `plugin.yml` declara `LunarClientAPI` pero el código comprueba `LunarClient-API`.
8. Valores enum inválidos (`DATASTORE`, `COMBAT_LOGGER.TYPE`, `KitType`, `FACTION_PVP_CLASS_LIMIT` faltante, etc.) caen a defaults o fallan; `FACTION_PVP_CLASS_LIMIT` ausente devuelve `0` en vez de `-1`.
9. `Config` depende de que `Lazarus.getConfig()` exista y de que `new Config()` se ejecute después de los `ConfigFile`; `Datastore` se inicializa de forma perezosa y queda fijado para toda la vida del proceso.
