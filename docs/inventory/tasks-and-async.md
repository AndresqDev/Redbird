# Inventario de tareas programadas, hilos y concurrencia

- Generado: 2026-12-24
- Rama: `refactor/redbird`
- Base: `src/main/java/me/qiooip/lazarus` (655 clases Java)
- Rutas de este documento relativas a `src/main/java/me/qiooip/lazarus/` salvo que se indique otra cosa.
- Documento relacionado: [`events.md`](events.md) y [`events.csv`](events.csv).

> Nota de estado (ADR 0088): este inventario describe el baseline legado congelado (`legacy-base`, 2026-12-24) y se conserva como referencia de caracterización. En el estado final los managers legados fueron sustituidos por módulos con dependencias explícitas: `MongoConfig` se integró en `MongoManager`; `MongoFactionsManager`/`MongoClaimManager` se sustituyeron por los almacenes de `modules/factions/storage` y el almacenamiento Mongo de perfiles por `modules/profiles/storage/MongoProfileStore`; `HandlerManager`/`Handler`, `CommandManager`/`BaseCommand`/`SubCommand`/`SubCommandExecutor` y `ManagerEnabler` se eliminaron; `Lazarus.setupManagers()` ya no usa reflexión ni constructores auto-adjuntos; `TabManager` se eliminó (`TabModule.service()`), igual que los wrappers legacy de scoreboard/tab y la fachada/modelos Lunar excepto `CooldownType` congelado.

### Estado final de hilos y apagado (ADR 0088)

- Los ejecutores dedicados viven en `modules/timers` (`Timer Thread - %d`, 1 hilo), `modules/display` (`Scoreboard Thread - %d`, 2 hilos; `Tab Thread - %d`, 1 hilo) y `modules/factions/glass` (`Glass Thread - %d`, 2 hilos), con los mismos nombres, periodos y política de cancelación.
- `Lazarus.onDisable()` apaga por `Core` en orden: `scoreboard` → `tab` → `claims` → `factions` → `timers` → `profiles`, después `disableManagers()`/`disableGameManagers()`/`disableCommandManagers()`, `economy` y el `core.stop()` final; luego `MongoManager.disable()` y `NmsUtils.disable()`. Los 85 módulos arrancados tienen un `core.stop` explícito y ninguno se detiene dos veces.
- `ScoreboardUpdaterImpl`/`TabUpdaterImpl` de `modules/display` son las implementaciones activas; los wrappers legacy `scoreboard/task/ScoreboardUpdaterImpl` y `tab/task/TabUpdaterImpl`, `LunarClientManager`, `CooldownManager`, `WaypointManager`, `TeamViewTask` y `TabManager` fueron eliminados; `LegacyLunarTimers`/`LegacyLunarWaypointListener`/`LegacyLunarClientListener` registran los listeners del módulo Lunar.

## Resumen de mecanismos

| Mecanismo | Llamadas / instancias | Hilo de ejecución | Notas |
|---|---:|---|---|
| `Tasks.sync` | 42 | Hilo principal (Bukkit sync) | Envoltorio de `runTask` (`utils/Tasks.java:22`) |
| `Tasks.syncLater` | 13 | Hilo principal diferido | Envoltorio de `runTaskLater` (`utils/Tasks.java:26`) |
| `Tasks.syncTimer` | 0 | — | Definido en `utils/Tasks.java:30`, sin usos en el código |
| `Tasks.async` | 52 | Pool async de Bukkit | Envoltorio de `runTaskAsynchronously` (`utils/Tasks.java:34`) |
| `Tasks.asyncLater` | 4 | Pool async de Bukkit (diferido) | Envoltorio de `runTaskLaterAsynchronously` (`utils/Tasks.java:38`) |
| `Tasks.asyncTimer` | 3 | Pool async de Bukkit (periódico) | Envoltorio de `runTaskTimerAsynchronously` (`utils/Tasks.java:42`) |
| **Total llamadas a `Tasks.*`** | **114** | — | — |
| `Bukkit.getScheduler().runTask*` directo fuera de `Tasks.java` | 0 | — | Las únicas 6 llamadas al scheduler están dentro de `utils/Tasks.java:22,26,30,34,38,42` |
| Subclases/instancias de `BukkitRunnable` | 13 clases | Mixto main/async | 13 constructor-programación (`runTaskTimer*`) |
| `ScheduledThreadPoolExecutor` propios | 4 ejecutores (6 hilos) | Executors dedicados | `modules/timers` (1), `modules/display` scoreboard (2) y tab (1), `modules/factions/glass` (2) |
| Executor de `CraftScheduler` por reflexión | 2 copias NMS (`1_7`, `1_8`) | Executor interno de Bukkit | `NmsUtils_1_7.java:833` y `NmsUtils_1_8.java:794`; usado por 4 sitios |
| `new Thread(...)` | 1 | Hilo shutdown hook (daemon) | `handlers/staff/RebootHandler.java:92-107` |
| Handlers `@EventHandler` con frontera directa a `Tasks.*` o `Executor.execute` | 41 | Mixto | 38 con `Tasks.*` + 3 con executor; ver sección específica |

## Fachada `Tasks` (`utils/Tasks.java`)

| Método | `file:line` | Llamada real a Bukkit | Hilo | Retardo / periodo | Retorno |
|---|---|---|---|---|---|
| `sync(Callable)` | `utils/Tasks.java:22` | `Bukkit.getScheduler().runTask(plugin, callable::call)` | Principal | 0 ticks (siguiente tick) | `void` |
| `syncLater(Callable, long)` | `utils/Tasks.java:26` | `runTaskLater(plugin, callable::call, delay)` | Principal | parámetro `delay` (ticks) | `BukkitTask` |
| `syncTimer(Callable, long, long)` | `utils/Tasks.java:30` | `runTaskTimer(plugin, callable::call, delay, value)` | Principal | `delay` ticks; periodo `value` ticks | `BukkitTask` (`syncTimer` sin usos) |
| `async(Callable)` | `utils/Tasks.java:34` | `runTaskAsynchronously(plugin, callable::call)` | Pool async Bukkit | 0 ticks | `void` |
| `asyncLater(Callable, long)` | `utils/Tasks.java:38` | `runTaskLaterAsynchronously(plugin, callable::call, delay)` | Pool async Bukkit | `delay` ticks | `BukkitTask` |
| `asyncTimer(Callable, long, long)` | `utils/Tasks.java:42` | `runTaskTimerAsynchronously(plugin, callable::call, delay, value)` | Pool async Bukkit | `delay` ticks; periodo `value` ticks | `BukkitTask` |

`Tasks.newThreadFactory` (`utils/Tasks.java:13-19`) usa `ThreadFactoryBuilder` de Guava para nombrar hilos; la sobrecarga con `UncaughtExceptionHandler` no tiene llamadas visibles. Todos los `Tasks.*` se resuelven contra la instancia `Lazarus` actual (plugin).

## `BukkitRunnable` (13 clases)

| Clase | Fuente | Llamada de programación | Hilo | Retardo / periodo | Propietario / instanciación | Cancelación visible |
|---|---|---|---|---|---|---|
| `MountainRespawnTask` | games/mountain/task/MountainRespawnTask.java:15 (constructor :22) | `runTaskTimerAsynchronously(plugin, 0L, 20L)` | Async Bukkit | 0 ticks; periodo 20L ticks (1 s) | `MountainManager.pasteTask` creado en `games/mountain/MountainManager.java:36` | `MountainManager.java:43` (`disable`) |
| `RunningConquest` | games/conquest/RunningConquest.java:28 (constructor :55) | `runTaskTimerAsynchronously(plugin, 0L, 20L)` | Async Bukkit | 0 ticks; periodo 20L ticks (1 s) | `ConquestManager.runningConquest` creado en `games/conquest/ConquestManager.java:92` | `ConquestManager.java:107` (`stopConquest`); `RunningConquest.handleWin` llama `Tasks.sync` en `:94` |
| `ScheduleTask` | games/schedule/ScheduleTask.java:18 (constructor :30) | `runTaskTimerAsynchronously(plugin, 0L, 20L)` | Async Bukkit | 0 ticks; periodo 20L ticks (1 s) | `ScheduleManager.scheduleTask` creado en `games/schedule/ScheduleManager.java:92` | `ScheduleManager.java:70` (`disable` vía `cancelScheduleTask` `:96`); `:214` (`clearSchedule`); `:166` |
| `FurnaceUpdateTask` | integration/spigot/DefaultSpigotListener.java:97 (constructor :103) | `runTaskTimer(plugin, 0L, 2L)` | Principal | 0 ticks; periodo 2L ticks (0,1 s) | Creado en el handler `onFurnaceBurn` `integration/spigot/DefaultSpigotListener.java:79` (sin campo) | Auto-cancelación en `:111` cuando `burnTime <= 1` |
| `BrewingUpdateTask` | integration/spigot/DefaultSpigotListener.java:116 (constructor :119) | `runTaskTimer(plugin, 0L, 2L)` | Principal | 0 ticks; periodo 2L ticks (0,1 s) | Creado en el constructor `integration/spigot/DefaultSpigotListener.java:35` (sin campo) | Sin cancelación visible (referencia perdida) |
| `BardHoldableTask` | classes/Bard.java:292 (constructor :295) | `runTaskTimer(plugin, 0L, 20L)` | Principal | 0 ticks; periodo 20L ticks (1 s) | `Bard.holdableTask` creado en `classes/Bard.java:65` | `classes/Bard.java:77` (`disable`) |
| `HologramRenderTask` | hologram/task/HologramRenderTask.java:16 (constructor :23) | `runTaskTimerAsynchronously(plugin, 0L, 40L)` | Async Bukkit | 0 ticks; periodo 40L ticks (2 s) | `HologramManager.renderTask` creado en `hologram/HologramManager.java:46` | `HologramManager.java:55` (`disable`) |
| `ChangeDistanceTask` | commands/staff/ViewDistanceCommand.java:50 (constructor :65) | `runTaskTimer(plugin, 0L, 1L)` | Principal | 0 ticks; periodo 1L tick (0,05 s) | Creado desde el comando en `commands/staff/ViewDistanceCommand.java:44` (variable local) | Auto-cancelación en `:71` al vaciar la lista de jugadores; sin handle externo |
| `CobwebRemovalTask` | handlers/block/CobwebRemoveHandler.java:67 (constructor :70) | `runTaskTimerAsynchronously(plugin, 0L, 20L)` | Async Bukkit | 0 ticks; periodo 20L ticks (1 s) | `CobwebRemoveHandler.removalTask` creado en `handlers/block/CobwebRemoveHandler.java:32` | `handlers/block/CobwebRemoveHandler.java:41` (`disable`); cambios de bloque vía `Tasks.sync` `:86` |
| `RebootTask` | handlers/staff/RebootHandler.java:42 (constructor :50) | `runTaskTimerAsynchronously(plugin, 0L, 20L)` | Async Bukkit | 0 ticks; periodo 20L ticks (1 s) | `RebootHandler.rebootTask` creado en `handlers/staff/RebootHandler.java:28` (`startReboot`) | `handlers/staff/RebootHandler.java:32` (`cancelReboot`) y auto-cancelación `:56`; lanza `Tasks.sync` `:58` y `syncLater` shutdown `:63` |
| `FrozenTask` | handlers/staff/FreezeHandler.java:266 (constructor :272) | `runTaskTimerAsynchronously(plugin, 0L, Config.FREEZE_MESSAGE_INTERVAL * 20L)` | Async Bukkit | 0 ticks; periodo `Config.FREEZE_MESSAGE_INTERVAL * 20L` ticks | Mapa `FreezeHandler.frozen` creado en `handlers/staff/FreezeHandler.java:65` | Cancelada en `:85` (`unfreezePlayer`) y `:257` (`onPlayerQuit`); `disable()` `:48-50` solo limpia el mapa sin cancelar |
| `ItemClearTask` | handlers/kitmap/KitmapHandler.java:77 (constructor :80) | `runTaskTimer(plugin, 0L, Config.KITMAP_CLEAR_ITEMS_INTERVAL * 20L)` | Principal | 0 ticks; periodo `Config.KITMAP_CLEAR_ITEMS_INTERVAL * 20L` ticks | `KitmapHandler.itemClearTask` creado en `handlers/kitmap/KitmapHandler.java:33` si `KITMAP_CLEAR_ITEMS_ENABLED` | `handlers/kitmap/KitmapHandler.java:41` (`disable`); elimina items vía `Tasks.async` `:88` |
| `TeamViewTask` | lunarclient/task/TeamViewTask.java:21 (constructor :24) | `runTaskTimerAsynchronously(plugin, 0L, 20L)` | Async Bukkit | 0 ticks; periodo 20L ticks (1 s) | `LunarClientManager.teamViewTask` creado en `lunarclient/LunarClientManager.java:52` si está habilitado | `lunarclient/LunarClientManager.java:73` (`disable`) |

## Executors propios y otros hilos

| Executor / hilo | Creación (`file:line`) | Hilos / factoría | Tarea programada | Hilo y cadencia | Cancelación / apagado |
|---|---|---|---|---|---|
| `TimerManager.executor` | `timer/TimerManager.java:79` | 1 hilo, `Tasks.newThreadFactory("Timer Thread - %d")`; `setRemoveOnCancelPolicy(true)` en `:80` | 12 `schedule`/`scheduleAtFixedRate` en 9 clases de timer (ver sección) | `Timer Thread - 1` | `TimerManager.disable()` `:90-117`; `executor.shutdownNow()` `:117`; futuros cancelados por `disable`/`cancel` de cada timer |
| `ScoreboardUpdaterImpl.executor` | `scoreboard/task/ScoreboardUpdaterImpl.java:71` | 2 hilos, `"Scoreboard Thread - %d"`; `setRemoveOnCancelPolicy` `:72` | `scheduleAtFixedRate(this, 0L, 100L, MILLISECONDS)` `:74` | 2 hilos propios; cada 100 ms | `ScoreboardUpdaterImpl.cancel()` `:77-79` (`updater.cancel(true)` y `shutdownNow`) llamada desde `ScoreboardManager.java:63,70` |
| `TabUpdaterImpl.executor` | `tab/task/TabUpdaterImpl.java:61` | 1 hilo, `"Tab Thread - %d"`; `setRemoveOnCancelPolicy` `:62` | `scheduleAtFixedRate(this, 0L, 200L, MILLISECONDS)` `:64` | 1 hilo propio; cada 200 ms | `TabUpdaterImpl.cancel()` `:67-69` llamada desde `TabManager.java:48,59` |
| `GlassManager.executor` | `glass/GlassManager.java:56` | 2 hilos, `"Glass Thread - %d"`; `setRemoveOnCancelPolicy` `:57` | `scheduleAtFixedRate(new GlassUpdater(), 0L, 100L, MILLISECONDS)` `:59` | 2 hilos propios; cada 100 ms | `GlassManager.disable()` `:62-66` (`updater.cancel(true)`, `shutdownNow`) llamado en `Lazarus.java:288` |
| Executor interno de `CraftScheduler` (reflexión) | `utils/nms/NmsUtils_1_7.java:828-835` (campo `:833`) y `utils/nms/NmsUtils_1_8.java:789-796` (campo `:794`); invocado en constructores `:119`/`:131` | Executor privado de `Bukkit.getScheduler()`; sin factory propia | `ScoreboardManager.java:233`, `NmsUtils_1_7.java:846`, `NmsUtils_1_8.java:807` (y `NmsUtils.java:32` campo `bukkitExecutor`) | Hilo del scheduler interno de Bukkit; `execute(...)` directo | No se apaga desde el plugin; `NmsUtils.disable()` solo desinyecta (`1_7:149-151`, `1_8:172-174`) |
| Hilo shutdown hook | `handlers/staff/RebootHandler.java:92` | `new Thread(...)` daemon (`:106`), registrado con `Runtime.addShutdownHook` `:107` | Ejecuta script de reinicio al apagar (`:93-103`) | Hilo de shutdown de JVM | No se cancela; se registra cada reinicio programado (`setupRestartScript` `:89-108`) |

### `TimerManager`: executor de un solo hilo

- `TimerManager` crea **un único `ScheduledThreadPoolExecutor(1, "Timer Thread - %d")`** en `timer/TimerManager.java:79`, con `setRemoveOnCancelPolicy(true)` en `:80`.
- Ese mismo executor se pasa a **24 instancias de timer**: 3 de abilities/warmup (`:82-84`), 13 scoreboard timers + 2 manzanas (`:137-152`), y 6 de facciones/cooldown/custom (`:159-165`). Todos comparten el único hilo; los callbacks se serializan y un callback lento (I/O, paquetes, Bukkit API) bloquea las expiraciones del resto.
- Solo 9 clases llaman directamente a `executor.schedule*` (12 sitios); el resto hereda `PlayerTimer`/`SystemTimer`.
- Los callbacks capturan `Throwable` y hacen `printStackTrace()` (`PlayerTimer.java:169-171`, `SystemTimer.java:113-115`, etc.), por lo que los errores no cancelan el timer ni se propagan.

| Sitio `executor.schedule*` | Timer / propietario | Llamada y retardo | Callback y contacto con Bukkit/persistencia |
|---|---|---|---|
| `timer/type/PlayerTimer.java:163` | `PlayerTimer.scheduleExpiry(uuid, delay)` (base de todos los `PlayerTimer`) | `schedule(cb, delay, TimeUnit.SECONDS)`; `delay` en segundos | En `Timer Thread`: `new TimerExpireEvent(uuid, this)` (`:165`, dispara `callEvent` en hilo del timer), `players.remove`, `sendMessage` (`:155-159`: `Bukkit.getPlayer` + `player.sendMessage`). |
| `timer/type/PlayerTimer.java:176` | `PlayerTimer.scheduleExpiry(uuid, delay, Callable)` | `schedule(cb, delay, SECONDS)` | Igual que anterior + `callable.call()` (`:181`) en `Timer Thread`: el callable de `ArcherTagTimer`, `CombatTagTimer`, `PvpProtTimer`, `SotwTimer`, etc. puede tocar Bukkit; `HomeTimer`/`StuckTimer`/`TeleportTimer`/`LogoutTimer`/`PvpClassWarmupTimer` envuelven su trabajo en `Tasks.sync`. |
| `timer/type/SystemTimer.java:107` | `SystemTimer.scheduleExpiry(delay)` | `schedule(cb, delay, SECONDS)` | `new TimerExpireEvent(null, this)` (`:109`) + `Messages.sendMessage(expiryMessage)` (`:112`) en `Timer Thread`. |
| `timer/type/SystemTimer.java:120` | `SystemTimer.scheduleExpiry(delay, Callable)` | `schedule(cb, delay, SECONDS)` | `new TimerExpireEvent(null, this)` (`:122`) + `callable.call()` (`:125`) en `Timer Thread` (`EotwTimer`, `PurgeTimer`, `SotwTimer`, `DtrRegenTimer` override). |
| `timer/cooldown/CooldownTimer.java:93` | `CooldownTimer.scheduleExpiry(uuid, cooldown, delay, message)` | `schedule(cb, delay, SECONDS)` | `cooldowns.remove`; `Bukkit.getPlayer(uuid)` + `player.sendMessage(message)` (`:99-100`) en `Timer Thread`. |
| `timer/cooldown/CooldownTimer.java:108` | `CooldownTimer.scheduleExpiry(..., Callable)` | `schedule(cb, delay, SECONDS)` | `cooldowns.remove` + `callable.call()` + `Bukkit.getPlayer`/`sendMessage` (`:115-116`) en `Timer Thread` (los callables de abilities suelen envolver `Tasks.sync`). |
| `timer/abilities/AbilitiesTimer.java:119` | `AbilitiesTimer.scheduleExpiry` | `schedule(cb, delay, SECONDS)` | `cooldowns.remove`; `Bukkit.getPlayer` + `sendMessage` (`:124-125`) en `Timer Thread`. |
| `timer/scoreboard/PvpClassWarmupTimer.java:85` | `PvpClassWarmupTimer.scheduleExpiry` (override de `PlayerTimer`) | `schedule(cb, delay, SECONDS)` | `warmups.remove` + `callable.call()` (`:88`); el callable es `Tasks.sync(...)` (`:44`) que sí pasa al hilo principal. |
| `timer/cooldown/DtrRegenTimer.java:68` | `DtrRegenTimer.scheduleExpiry` (override de `SystemTimer`) | `scheduleAtFixedRate(cb, 1L, 1L, TimeUnit.MINUTES)` | Cada minuto llama `handleDtrUpdate` → `Tasks.async` (`:60`) → `faction.setDtr`; el evento `FactionDtrChangeEvent` se dispara en el pool async. |
| `timer/cooldown/FactionRallyTimer.java:72` | `FactionRallyTimer.scheduleExpiry` (override) | `schedule(cb, delay, SECONDS)` | `handleRallyRemove`: `setRallyLocation(null)` + `playerFaction.sendMessage` (`:65-67`) en `Timer Thread`. |
| `timer/cooldown/FactionFreezeTimer.java:106` | `FactionFreezeTimer.scheduleExpiry` (override) | `schedule(cb, delay, SECONDS)` | `handleUnfreeze`: `DtrRegenTimer.addFaction` + `playerFaction.sendMessage` (`:91-101`) en `Timer Thread`. |
| `timer/custom/CustomTimer.java:89` | `CustomTimer.scheduleExpiry` | `schedule(cb, delay, SECONDS)` | `removeByName(name, false)` (`:91`); sin llamadas directas a Bukkit en el callback. |

Callbacks concretos de timers que tocan Bukkit desde `Timer Thread` (además de los base):

| Callback | Archivo:línea | Contacto fuera del hilo principal |
|---|---|---|
| `ArcherTagTimer.activate` lambda | timer/scoreboard/ArcherTagTimer.java:33-37 | `Bukkit.getPlayer` y `ScoreboardManager.updateTabRelations` (que a su vez programa `Tasks.async`) en `Timer Thread`. |
| `CombatTagTimer.activate` lambda | timer/scoreboard/CombatTagTimer.java:41-45 | `Bukkit.getPlayer` y `GlassManager.clearGlassVisuals` → `player.sendBlockChange` (`glass/GlassManager.java:132`). |
| `PvpProtTimer.activate` lambda | timer/scoreboard/PvpProtTimer.java:75-80 | `GlassManager.clearGlassVisuals` → `player.sendBlockChange` al expirar; `clearGlassVisuals` también desde `cancel` (`:120`, hilo llamador). |
| `SotwTimer.activate` override | timer/scoreboard/SotwTimer.java:23-27 | `showSotwInvisiblePlayers()` (Bukkit showPlayer), `updateTabRelations` y `Messages.sendMessage` en `Timer Thread`. |
| `EotwTimer.activate` override | timer/scoreboard/EotwTimer.java:21 | `ShowedHandler.startEotw` en `Timer Thread`: mensajes, `KothManager.startKoth`, `FactionsManager.setAllRaidable`, `Bukkit.getOnlinePlayers` y `player.sendMessage` (`handlers/timer/EotwHandler.java:52-82`). |
| `PurgeTimer.activate` override | timer/scoreboard/PurgeTimer.java:24-26 | `Messages.sendMessage` o `PurgeHandler.startPurge` (mensajes) en `Timer Thread`. |
| `HomeTimer` / `StuckTimer` / `TeleportTimer` / `LogoutTimer` | timer/scoreboard/HomeTimer.java:27; StuckTimer.java:28; TeleportTimer.java:26,31; LogoutTimer.java:28 | Envuelven el trabajo Bukkit en `Tasks.sync` (salto al hilo principal), pero el `TimerExpireEvent` previo de `PlayerTimer` ya se dispara en `Timer Thread`. |
| `PlayerTimer.sendMessage` | timer/type/PlayerTimer.java:155-159 | `Bukkit.getPlayer` + `player.sendMessage` desde `Timer Thread` en cada expiración con `expiryMessage`. |
| `CooldownManager.onTimerExpire` handler | lunarclient/cooldown/CooldownManager.java:91-99 (remove `:65-74`) | Se ejecuta en `Timer Thread` por `TimerExpireEvent`; `Bukkit.getPlayer` + `LunarClientCooldown.clearCooldown().clear(player)` (paquete Lunar) fuera del hilo principal. |
| `DtrRegenTimer.handleDtrUpdate` | timer/cooldown/DtrRegenTimer.java:60-63 | `Task.async` dentro del callback del executor; `faction.setDtr` dispara `FactionDtrChangeEvent` desde pool async. |

Persistencia de timers: `timers.yml` se crea/salva en `timer/TimerManager.java:77,115` (hilo principal en enable/disable). `PlayerTimer.loadTimer/saveTimer` (`timer/type/PlayerTimer.java:45-59`), `SystemTimer.loadTimer/saveTimer` (`timer/type/SystemTimer.java:33-49`), `PvpProtTimer.loadTimer/saveTimer` (`timer/scoreboard/PvpProtTimer.java:35-59`) y `FactionFreezeTimer.loadTimer/saveTimer` (`timer/cooldown/FactionFreezeTimer.java:37-58`) leen/escriben `timers.yml`; la carga ocurre en constructores (`TimerManager` en enable) y el guardado en `disable()` (hilo principal), no en `Timer Thread`.

## Llamadas síncronas a `Tasks` (`sync` y `syncLater`, 55)

| `file:line` | Llamada | Hilo | Retardo / periodo | Propósito / propietario | Cancelación visible |
|---|---|---|---|---|---|
| `deathban/DeathbanManager.java:310` | `Tasks.syncLater(...)` | Principal (diferido, `runTaskLater`) | 20L ticks (1 s) | `DeathbanManager.deathbanPlayer`: ejecuta `kickPlayer` tras el retraso | N/A (única ejecución) |
| `games/mountain/task/MountainRespawnTask.java:46` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | `MountainRespawnTask.run`: hace respawn de todas las montañas en el hilo principal | Dentro de `MountainRespawnTask`; tarea cancelada en `games/mountain/MountainManager.java:43` |
| `games/koth/RunningKoth.java:62` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | `RunningKoth.handleWin`: dispara `KothCappedEvent` y detiene el KOTH | N/A (única ejecución) |
| `games/conquest/RunningConquest.java:94` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | `RunningConquest.handleWin`: dispara `ConquestCappedEvent` y detiene Conquest | N/A (única ejecución) |
| `games/schedule/ScheduleTask.java:49` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | `ScheduleTask.run`: inicia el evento programado que coincide con la hora actual | N/A (única ejecución; la tarea periódica se cancela en `games/schedule/ScheduleManager.java:96,214`) |
| `classes/manager/PvpClassManager.java:227` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | `PvpClassManager.onPlayerItemConsume`: reaplica efectos de la clase PvP tras beber leche | N/A (única ejecución) |
| `classes/utils/PotionEffectRestorer.java:100` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | `PotionEffectRestorer.handleEffectRestore`: añade efecto de poción restaurado | N/A (única ejecución) |
| `classes/utils/PotionEffectRestorer.java:195` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | `PotionEffectRestorer.onPotionEffectRemove`: refresca la caché de efectos del jugador | N/A (única ejecución) |
| `hologram/HologramManager.java:41` | `Tasks.syncLater(...)` | Principal (diferido, `runTaskLater`) | 20L ticks (1 s) | Constructor de `HologramManager`: ejecuta `enable()` (carga hologramas y crea `HologramRenderTask`) | N/A (única ejecución) |
| `scoreboard/task/ScoreboardUpdaterImpl.java:67` | `Tasks.syncLater(...)` | Principal (diferido, `runTaskLater`) | 10L ticks (0,5 s) | Constructor de `ScoreboardUpdaterImpl`: ejecuta `setupTasks()` y crea el `ScheduledThreadPoolExecutor` de 2 hilos | Resultado cancelado vía `ScoreboardUpdaterImpl.cancel()` (`:77-79`), invocado en `ScoreboardManager.java:63,70` |
| `scoreboard/ScoreboardManager.java:57` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | Constructor de `ScoreboardManager`: carga el scoreboard de todos los jugadores online | N/A (única ejecución) |
| `tab/task/TabUpdaterImpl.java:57` | `Tasks.syncLater(...)` | Principal (diferido, `runTaskLater`) | 10L ticks (0,5 s) | Constructor de `TabUpdaterImpl`: ejecuta `setupTasks()` y crea el `ScheduledThreadPoolExecutor` de 1 hilo | Resultado cancelado vía `TabUpdaterImpl.cancel()` (`:67-69`), invocado en `TabManager.java:48,59` |
| `tab/TabManager.java:153` | `Tasks.syncLater(...)` | Principal (diferido, `runTaskLater`) | 5L ticks (0,25 s) | `TabManager.onPlayerJoin`: carga la tab del jugador 5 ticks después de entrar | N/A (única ejecución) |
| `timer/scoreboard/HomeTimer.java:27` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | `HomeTimer.activate`: callback del timer ejecuta `LocationUtils.teleportWithChunkLoad` en el hilo principal | Future del `PlayerTimer`; cancelable con `HomeTimer.cancel(player)` / `PlayerTimer.disable()` (`timer/type/PlayerTimer.java:41,121`) |
| `timer/scoreboard/LogoutTimer.java:28` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | `LogoutTimer.activate`: callback del timer marca metadata, dispara `LazarusKickEvent` y expulsa al jugador | Future del `PlayerTimer`; cancelable con `LogoutTimer.cancel(player)` (p. ej. `handlers/timer/LogoutHandler.java:25,46,54`) |
| `timer/scoreboard/PvpClassWarmupTimer.java:44` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | `PvpClassWarmupTimer.activate`: callback del timer activa la clase PvP en el hilo principal | Future en `warmups`; cancelable con `cancel(player, clase)` (`:47-53`) o `disable()` (`:30-33`) |
| `timer/scoreboard/TeleportTimer.java:26` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | `TeleportTimer.activate(player, delay, location)`: callback teletransporta en el hilo principal | Future del `PlayerTimer`; cancelable con `TeleportTimer.cancel(player)` (p. ej. `handlers/kitmap/KitmapHandler.java:74`) |
| `timer/scoreboard/TeleportTimer.java:31` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | `TeleportTimer.activate(player, delay, location, callable)`: callback ejecuta acción y teletransporta | Future del `PlayerTimer`; cancelable con `TeleportTimer.cancel(player)` |
| `timer/scoreboard/StuckTimer.java:28` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | `StuckTimer.activate`: callback ejecuta `LocationUtils.teleportWithChunkLoad` en el hilo principal | Future del `PlayerTimer`; cancelable con `StuckTimer.cancel(player)` (p. ej. `factions/listeners/PlayerEventListener.java:244,383`) |
| `glass/GlassManager.java:51` | `Tasks.syncLater(...)` | Principal (diferido, `runTaskLater`) | 10L ticks (0,5 s) | Constructor de `GlassManager`: ejecuta `setupTasks()` y crea el `ScheduledThreadPoolExecutor` de 2 hilos | Resultado cancelado en `GlassManager.disable()` (`:62-66`) |
| `handlers/block/CobwebRemoveHandler.java:86` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | `CobwebRemovalTask.run`: elimina bloques de telaraña caducados en el hilo principal | Dentro de `CobwebRemovalTask`; tarea cancelada en `handlers/block/CobwebRemoveHandler.java:41` (`disable`) |
| `handlers/limiter/PotionLimiterHandler.java:99` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | `PotionLimiterHandler.onPotionBrew`: restaura pociones cuyo efecto está bloqueado | N/A (única ejecución) |
| `handlers/staff/RebootHandler.java:58` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | `RebootTask.run`: expulsa jugadores y prepara script de reinicio | Dentro de `RebootTask`, cancelada en `:32` (`cancelReboot`) y `:56` (fin de cuenta atrás) |
| `handlers/staff/RebootHandler.java:63` | `Tasks.syncLater(...)` | Principal (diferido, `runTaskLater`) | 20L ticks (1 s) | `RebootTask.run`: apaga el servidor 20 ticks después del aviso final | No cancelable: `RebootTask.cancel()` (`:56`) no cancela este `syncLater` |
| `handlers/logger/nms/VillagerCombatLogger_1_8.java:75` | `Tasks.syncLater(...)` | Principal (diferido, `runTaskLater`) | `Config.COMBAT_LOGGER_TIME * 20L` ticks | Constructor de `VillagerCombatLogger_1_8`: elimina el logger y su entidad tras `Config.COMBAT_LOGGER_TIME * 20L` ticks | Campo `removeTask`; cancelado en `:84` (`removeCombatLogger`) y `:278` (`die`) |
| `handlers/logger/nms/VillagerCombatLogger_1_7.java:75` | `Tasks.syncLater(...)` | Principal (diferido, `runTaskLater`) | `Config.COMBAT_LOGGER_TIME * 20L` ticks | Constructor de `VillagerCombatLogger_1_7`: elimina el logger y su entidad tras `Config.COMBAT_LOGGER_TIME * 20L` ticks | Campo `removeTask`; cancelado en `:84` y `:288` (`die`) |
| `handlers/logger/nms/SkeletonCombatLogger_1_7.java:83` | `Tasks.syncLater(...)` | Principal (diferido, `runTaskLater`) | `Config.COMBAT_LOGGER_TIME * 20L` ticks | Constructor de `SkeletonCombatLogger_1_7`: elimina el logger y su entidad tras `Config.COMBAT_LOGGER_TIME * 20L` ticks | Campo `removeTask`; cancelado en `:92` y `:291` (`die`) |
| `handlers/logger/nms/SkeletonCombatLogger_1_8.java:74` | `Tasks.syncLater(...)` | Principal (diferido, `runTaskLater`) | `Config.COMBAT_LOGGER_TIME * 20L` ticks | Constructor de `SkeletonCombatLogger_1_8`: elimina el logger y su entidad tras `Config.COMBAT_LOGGER_TIME * 20L` ticks | Campo `removeTask`; cancelado en `:83` y `:272` (`die`) |
| `handlers/timer/EotwHandler.java:116` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | `EotwHandler.onFactionCreate`: fija el DTR mínimo de la facción creada | N/A (única ejecución) |
| `handlers/timer/PvpProtHandler.java:185` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | `PvpProtHandler.onFactionClaimChange`: pausa la protección PvP de jugadores en claims afectados | N/A (única ejecución) |
| `handlers/timer/PvpProtHandler.java:264` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | `PvpProtHandler.onPlayerRespawn`: reubica al jugador si el respawn cae en claim prohibido | N/A (única ejecución) |
| `handlers/restore/InventoryRestoreManager.java:139` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | `InventoryRestoreManager.onInventoryClick`: cierra inventario al pulsar Close Preview | N/A (única ejecución) |
| `handlers/restore/InventoryRestoreManager.java:153` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | `InventoryRestoreManager.onInventoryClick`: cierra inventario tras Rollback Inventory | N/A (única ejecución) |
| `handlers/rank/RankAnnouncerHandler.java:31` | `Tasks.syncLater(...)` | Principal (diferido, `runTaskLater`) | 10L ticks (0,5 s) | Constructor de `RankAnnouncerHandler`: ejecuta `setupAnnouncementTask()` 10 ticks después | N/A (única ejecución) |
| `handlers/elevator/MinecartElevatorHandler.java:86` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | `MinecartElevatorHandler.onVehicleExit`: teletransporta al jugador al salir del minecart | N/A (única ejecución) |
| `handlers/portal/NetherPortalTrapHandler.java:38` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | `NetherPortalTrapHandler.onPlayerInteract`: envía cambio de bloque falso para desatascar portal | N/A (única ejecución por bloque) |
| `handlers/DynamicEventHandler.java:96` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | `DynamicEventHandler.onPlayerItemConsume`: elimina la botella vacía tras consumir poción | N/A (única ejecución) |
| `staffmode/StaffModeManager.java:297` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | `StaffModeManager.onPreviewInventoryClick`: cierra inventario de preview | N/A (única ejecución) |
| `kits/KitsManager.java:318` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | `KitsManager.onInventoryClick`: cierra el editor de kits | N/A (única ejecución) |
| `kits/KitsManager.java:337` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | `KitsManager.onInventoryClick`: cierra el editor de kits | N/A (única ejecución) |
| `kits/KitsManager.java:348` | `Tasks.syncLater(...)` | Principal (diferido, `runTaskLater`) | 5L ticks (0,25 s) | `KitsManager.onPlayerJoin`: entrega kit de primera entrada 5 ticks después | N/A (única ejecución) |
| `factions/listeners/BlockEventListener.java:277` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | `BlockEventListener.onStickyPistonExtend`: restaura el bloque extendido tras el pistón | N/A (única ejecución) |
| `factions/FactionsManager.java:603` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | `FactionsManager.onPlayerJoinFaction`: añade la facción al `DtrRegenTimer` | N/A (única ejecución) |
| `factions/FactionsManager.java:612` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | `FactionsManager.onPlayerLeaveFaction`: limita el DTR al máximo de la facción | N/A (única ejecución) |
| `lunarclient/waypoint/WaypointManager.java:125` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | `WaypointManager.onFactionPlayerUnfocused`: actualiza waypoint de home enfocada | N/A (única ejecución) |
| `abilities/type/PrePearlAbility.java:56` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | `PrePearlAbility.onItemClick`: callback del `CooldownTimer` teletransporta al jugador | Callback del `CooldownTimer`; futuro cancelable vía `CooldownTimer.cancel(player, "PrePearl")` / `disable` |
| `abilities/type/AntiTrapStarAbility.java:84` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | `AntiTrapStarAbility.activateAbilityOnTarget`: callback del `CooldownTimer` teletransporta al objetivo | Callback del `CooldownTimer`; futuro cancelable vía `CooldownTimer.cancel` / `disable` |
| `abilities/type/WebGunAbility.java:118` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | `WebGunAbility.handleCobwebCreation`: callback del `CooldownTimer` elimina las telarañas creadas | Callback del `CooldownTimer`; futuro cancelable vía `CooldownTimer.cancel` / `disable` |
| `abilities/type/DecoyAbility.java:68` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | `DecoyAbility.hidePlayer`: callback del `CooldownTimer` vuelve a mostrar al jugador | Callback del `CooldownTimer`; futuro cancelable vía `CooldownTimer.cancel` / `disable` |
| `abilities/type/FakePearlAbility.java:55` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | `FakePearlAbility.onItemClick`: activa el `EnderPearlTimer` en el hilo principal | N/A (única ejecución) |
| `utils/nms/NmsUtils_1_8.java:394` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | `NmsUtils_1_8.addPotionEffect`: añade efecto NMS llamando a `entityPlayer.addEffect` | N/A (única ejecución) |
| `utils/nms/NmsUtils_1_7.java:366` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | `NmsUtils_1_7.addPotionEffect`: añade efecto NMS llamando a `entityPlayer.addEffect` | N/A (única ejecución) |
| `utils/LocationUtils.java:17` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | `LocationUtils.teleportWithChunkLoad`: callback de carga async de chunk teletransporta en el hilo principal | Callback de `getChunkAtAsync`; no se guarda handle |
| `utils/item/ItemUtils.java:37` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | `ItemUtils.updateInventory`: fuerza `player.updateInventory()` en el hilo principal | N/A (única ejecución) |
| `selection/SelectionManager.java:170` | `Tasks.sync(...)` | Principal (siguiente tick, `runTask`) | 0 ticks (inmediato / siguiente tick) | `SelectionManager.onPlayerDropItem`: elimina la varita de selección tras soltarla | N/A (única ejecución) |

## Llamadas asíncronas a `Tasks` (`async`, `asyncLater`, `asyncTimer`, 59)

| `file:line` | Llamada | Hilo | Retardo / periodo | Propósito / propietario | Cancelación visible |
|---|---|---|---|---|---|
| `deathban/DeathbanManager.java:116` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `DeathbanManager.deleteAllDeathbans`: persiste deathbans en JSON (`saveDeathbans(false)`) | N/A (única ejecución) |
| `deathban/DeathbanManager.java:125` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `DeathbanManager.revivePlayer`: persiste deathbans en JSON tras revivir (`saveDeathbans(false)`) | N/A (única ejecución) |
| `games/koth/KothManager.java:182` | `Tasks.asyncTimer(...)` | Async (periódico, `runTaskTimerAsynchronously`) | delay 0L, periodo 20L ticks (1 s) | `KothManager.startTickTask`: tick periódico de todos los `RunningKoth` | `tickTask.cancel()` en `games/koth/KothManager.java:192` (`cancelTickTask`, al no quedar KOTHs o en `stopAllKoths`) |
| `games/conquest/ConquestManager.java:166` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `ConquestManager.onFactionCreate`: busca líder de la facción creada y activa su capzone | N/A (única ejecución) |
| `games/schedule/commands/ScheduleCommandExecutor.java:31` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `ScheduleCommandExecutor.execute`: lista próximos eventos programados | N/A (única ejecución) |
| `games/schedule/commands/ScheduleCommandExecutor.java:55` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `ScheduleCommandExecutor.execute`: ejecuta subcomando programado de forma asíncrona | N/A (única ejecución) |
| `hologram/Hologram.java:114` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `Hologram.refreshForViewersAsync`: refresca el holograma para sus viewers | N/A (única ejecución) |
| `hologram/Hologram.java:128` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `Hologram.forEachViewerAsync`: aplica una acción a los viewers del holograma | N/A (única ejecución) |
| `hologram/HologramManager.java:312` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `HologramManager.onPlayerJoin`: renderiza o elimina hologramas para el jugador que entra | N/A (única ejecución) |
| `scoreboard/ScoreboardManager.java:117` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `ScoreboardManager.updateTabRelations(player, lunarOnly)`: actualiza relación en todos los scoreboards | N/A (única ejecución) |
| `scoreboard/ScoreboardManager.java:125` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `ScoreboardManager.updateTabRelations(players, lunarOnly)`: actualiza relaciones de tab en todos los scoreboards | N/A (única ejecución) |
| `scoreboard/ScoreboardManager.java:133` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `ScoreboardManager.updateTabRelations(updateFor, toUpdate, lunarOnly)`: actualiza relaciones de tab de varios jugadores | N/A (única ejecución) |
| `scoreboard/ScoreboardManager.java:156` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `ScoreboardManager.updateFactionPlayer`: actualiza relaciones de tab de la facción del jugador | N/A (única ejecución) |
| `scoreboard/ScoreboardManager.java:238` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `ScoreboardManager.onPlayerQuit`: elimina el scoreboard del jugador que sale | N/A (única ejecución) |
| `userdata/UserdataManager.java:142` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `UserdataManager.onPlayerQuit`: guarda el userdata del jugador en JSON y lo quita de memoria | N/A (única ejecución) |
| `tab/nms/PlayerTab_1_8.java:152` | `Tasks.asyncLater(...)` | Async (diferido, `runTaskLaterAsynchronously`) | 5L ticks (0,25 s) | `PlayerTab_1_8.removePlayersFromTab`: reenvía paquetes `PacketPlayOutPlayerInfo` diferidos | N/A (única ejecución) |
| `tab/TabManager.java:76` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `TabManager.loadTab`: aplica la lista de facción a las tabs de los miembros online | N/A (única ejecución) |
| `tab/TabManager.java:120` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `TabManager.onFactionRename`: actualiza la lista de facción en las tabs | N/A (única ejecución) |
| `tab/TabManager.java:125` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `TabManager.onPlayerJoinFaction`: actualiza la lista de facción en las tabs | N/A (única ejecución) |
| `tab/TabManager.java:132` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `TabManager.onPlayerLeaveFaction`: actualiza lista de facción y limpia la tab del jugador que sale | N/A (única ejecución) |
| `tab/TabManager.java:147` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `TabManager.onFactionDisband`: limpia la lista de facción en las tabs de los miembros online | N/A (única ejecución) |
| `tab/TabManager.java:158` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `TabManager.onPlayerQuit`: elimina la tab del jugador que sale | N/A (única ejecución) |
| `timer/cooldown/DtrRegenTimer.java:60` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `DtrRegenTimer.handleDtrUpdate`: regenera DTR de facciones en `Tasks.async` (dispara `FactionDtrChangeEvent`) | Tarea fija del timer cancelada en `DtrRegenTimer.cancel()` (`:28-32`) / `TimerManager.disable()` (`timer/TimerManager.java:107`) |
| `database/impl/MongoFactionsManager.java:244` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `MongoFactionsManager.onFactionDisbandMongo`: borra en Mongo jugadores y facción disuelta | N/A (única ejecución) |
| `database/impl/MongoFactionsManager.java:260` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `MongoFactionsManager.onPlayerLeaveFactionMongo`: borra el jugador en Mongo al salir de facción | N/A (única ejecución) |
| `database/impl/MongoClaimManager.java:120` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `MongoClaimManager.onClaimRemove`: borra en Mongo los claims eliminados | N/A (única ejecución) |
| `commands/SotwCommand.java:43` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `SotwCommand.execute`: alterna la invisibilidad SOTW de jugadores | N/A (única ejecución) |
| `commands/manager/SubCommandExecutor.java:97` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `SubCommandExecutor.execute`: ejecuta el subcomando async sin esperar al hilo principal | N/A (única ejecución) |
| `commands/manager/BaseCommand.java:110` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `BaseCommand.execute`: ejecuta el comando async sin esperar al hilo principal | N/A (única ejecución) |
| `handlers/leaderboard/LeaderboardHandler.java:244` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `LeaderboardHandler.onFactionDisband`: elimina la facción del leaderboard | N/A (única ejecución) |
| `handlers/logger/nms/VillagerCombatLogger_1_8.java:243` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `VillagerCombatLogger_1_8.die`: obtiene `OfflinePlayer` y actualiza userdata (muerte/racha) | N/A (única ejecución) |
| `handlers/logger/nms/VillagerCombatLogger_1_8.java:274` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `VillagerCombatLogger_1_8.die`: guarda datos de la entidad (`saveData`) | N/A (única ejecución) |
| `handlers/logger/nms/VillagerCombatLogger_1_7.java:253` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `VillagerCombatLogger_1_7.die`: obtiene `OfflinePlayer` y actualiza userdata | N/A (única ejecución) |
| `handlers/logger/nms/VillagerCombatLogger_1_7.java:284` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `VillagerCombatLogger_1_7.die`: guarda datos de la entidad (`saveData`) | N/A (única ejecución) |
| `handlers/logger/nms/SkeletonCombatLogger_1_7.java:256` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `SkeletonCombatLogger_1_7.die`: obtiene `OfflinePlayer` y actualiza userdata | N/A (única ejecución) |
| `handlers/logger/nms/SkeletonCombatLogger_1_7.java:287` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `SkeletonCombatLogger_1_7.die`: guarda datos de la entidad (`saveData`) | N/A (única ejecución) |
| `handlers/logger/nms/SkeletonCombatLogger_1_8.java:237` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `SkeletonCombatLogger_1_8.die`: obtiene `OfflinePlayer` y actualiza userdata | N/A (única ejecución) |
| `handlers/logger/nms/SkeletonCombatLogger_1_8.java:268` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `SkeletonCombatLogger_1_8.die`: guarda datos de la entidad (`saveData`) | N/A (única ejecución) |
| `handlers/timer/SotwHandler.java:78` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `SotwHandler.startSotwTimer`: aplica invisibilidad SOTW a los jugadores online | N/A (única ejecución) |
| `handlers/timer/SotwHandler.java:96` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `SotwHandler.stopSotwTimer`: vuelve a mostrar jugadores invisibles de SOTW | N/A (única ejecución) |
| `handlers/kitmap/KitmapHandler.java:88` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `ItemClearTask.run`: elimina entidades `Item` del mundo (llamada por mundo) | Dentro de `ItemClearTask`; tarea cancelada en `handlers/kitmap/KitmapHandler.java:41` (`disable`) |
| `handlers/rank/RankAnnouncerHandler.java:85` | `Tasks.asyncTimer(...)` | Async (periódico, `runTaskTimerAsynchronously`) | delay 0L, periodo `Config.ONLINE_RANK_ANNOUNCER_INTERVAL * 20L` ticks | `RankAnnouncerHandler.setupAnnouncementTask`: programa anuncio periódico de rangos online | Campo `announcementTask`; cancelado en `handlers/rank/RankAnnouncerHandler.java:39` (`disable`) |
| `factions/type/PlayerFaction.java:331` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `PlayerFaction.focusPlayer`: actualiza relaciones en scoreboards de miembros | N/A (única ejecución) |
| `factions/type/PlayerFaction.java:352` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `PlayerFaction.unfocusPlayer`: actualiza relaciones en scoreboards de miembros | N/A (única ejecución) |
| `factions/type/PlayerFaction.java:372` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `PlayerFaction.focusFaction`: actualiza relaciones de tab en scoreboards de miembros | N/A (única ejecución) |
| `factions/type/PlayerFaction.java:394` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `PlayerFaction.unfocusFaction`: actualiza relaciones de tab en scoreboards de miembros | N/A (única ejecución) |
| `factions/FactionsManager.java:467` | `Tasks.asyncTimer(...)` | Async (periódico, `runTaskTimerAsynchronously`) | delay = periodo = `Config.FACTIONS_AUTO_SAVE * 60 * 20` ticks (`interval` en `FactionsManager.java:465`) | `FactionsManager.startSaveTask`: autoguardado periódico de facciones, jugadores y claims (JSON) | Campo `saveTask`; cancelado en `factions/FactionsManager.java:124` (`disable`) |
| `factions/FactionsManager.java:543` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `FactionsManager.updateFocusInfoOnDisband`: actualiza relaciones de tab de enemigos y propios | N/A (única ejecución) |
| `factions/FactionsManager.java:669` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `FactionsManager.onPlayerJoin`: muestra información de facción al jugador | N/A (única ejecución) |
| `factions/claim/ClaimManager.java:443` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `ClaimManager.checkSelectionUpdate`: limpia glass visual y envía pilares de selección | N/A (única ejecución) |
| `factions/claim/ClaimManager.java:497` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `ClaimManager.onPlayerInteract`: limpia glass visual de selección de claim | N/A (única ejecución) |
| `factions/claim/ClaimManager.java:522` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `ClaimManager.onPlayerInteract`: limpia glass visual de selección de claim | N/A (única ejecución) |
| `factions/claim/ClaimManager.java:537` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `ClaimManager.onFactionClaimChange`: acredita reembolso de claims y avisa al líder | N/A (única ejecución) |
| `economy/SignShopManager.java:181` | `Tasks.asyncLater(...)` | Async (diferido, `runTaskLaterAsynchronously`) | 40L ticks (2 s) | `SignShopManager.onPlayerInteract`: reenvía las líneas del cartel al jugador 40 ticks después | Guardado en tabla `signUpdate`; si existe una tarea previa para jugador+cartel se cancela en `:180`; `disable()` limpia la tabla (`:59-62`) sin cancelar futuros pendientes |
| `utils/nms/NmsUtils_1_8.java:168` | `Tasks.asyncLater(...)` | Async (diferido, `runTaskLaterAsynchronously`) | 20L ticks (1 s) | Constructor de `NmsUtils_1_8`: inyecta el interceptor de paquetes en todos los jugadores online | N/A (única ejecución) |
| `utils/nms/NmsUtils_1_8.java:812` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `NmsUtils_1_8.onPlayerQuit`: desinyecta el interceptor de paquetes del jugador | N/A (única ejecución) |
| `utils/nms/NmsUtils_1_7.java:145` | `Tasks.asyncLater(...)` | Async (diferido, `runTaskLaterAsynchronously`) | 20L ticks (1 s) | Constructor de `NmsUtils_1_7`: inyecta el interceptor de paquetes en todos los jugadores online | N/A (única ejecución) |
| `utils/nms/NmsUtils_1_7.java:851` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `NmsUtils_1_7.onPlayerQuit`: desinyecta el interceptor de paquetes del jugador | N/A (única ejecución) |
| `selection/SelectionManager.java:99` | `Tasks.async(...)` | Async (pool Bukkit, `runTaskAsynchronously`) | 0 ticks (inmediato / siguiente tick) | `SelectionManager.removeClaimingWand`: limpia glass visual de selección de claim | N/A (única ejecución) |

## Llamadas asíncronas que tocan Bukkit, eventos o persistencia

Las 59 llamadas asíncronas (`Tasks.async`, `asyncLater`, `asyncTimer`) y su contacto con APIs de Bukkit, eventos o persistencia. Todas las entradas de esta tabla están en el pool async de Bukkit; los `asyncTimer` se repiten según el periodo indicado en la tabla anterior.

| Sitio async (`file:line`) | Tipo de contacto | Detalle |
|---|---|---|
| `deathban/DeathbanManager.java:116` | Persistencia JSON | `saveDeathbans(false)` escribe `deathbans.json` con Gson (`deathban/DeathbanManager.java:79-84`). |
| `deathban/DeathbanManager.java:125` | Persistencia JSON | `saveDeathbans(false)` escribe `deathbans.json` con Gson (`deathban/DeathbanManager.java:79-84`). |
| `games/koth/KothManager.java:182` | Bukkit API | `asyncTimer` cada segundo llama `RunningKoth.tick`: `player.sendMessage` (`RunningKoth.java:147`) y `Messages.sendMessage` (`:130,150`) desde el pool async. |
| `games/conquest/ConquestManager.java:166` | Bukkit API | Lee `Player`/ubicación/estado (`ConquestManager.java:132-139`, `RunningConquest.java:105-117`) y puede enviar mensajes de facción (`RunningConquest.java:100-102`) desde async. |
| `games/schedule/commands/ScheduleCommandExecutor.java:31` | Bukkit API (mensajes) | `ScheduleManager.listNextSchedules` llama `sender.sendMessage` (`games/schedule/ScheduleManager.java:223-243`) en el pool async. |
| `games/schedule/commands/ScheduleCommandExecutor.java:55` | Comando async | Ejecuta `sub.execute(...)` fuera del hilo principal; el subcomando puede tocar Bukkit API según su implementación. |
| `hologram/Hologram.java:114` | Bukkit/NMS | `refreshForViewers` usa `Bukkit.getPlayer` y paquetes NMS de holograma (`Hologram.java:72-101,106-125`). |
| `hologram/Hologram.java:128` | Bukkit/NMS | `forEachViewer` usa `Bukkit.getPlayer` y ejecuta el callback sobre `Player` (`Hologram.java:117-125`). |
| `hologram/HologramManager.java:312` | Bukkit/NMS | `renderOrRemoveHolograms` accede a jugador/hologramas y envía o elimina paquetes NMS (`hologram/task/HologramRenderTask.java:28-46`). |
| `scoreboard/ScoreboardManager.java:117` | Bukkit/NMS (scoreboard) | Actualiza `PlayerScoreboard.updateRelation` (relaciones/tab y paquetes) desde async. |
| `scoreboard/ScoreboardManager.java:125` | Bukkit/NMS (scoreboard) | Actualiza `PlayerScoreboard.updateTabRelations` en todos los scoreboards desde async. |
| `scoreboard/ScoreboardManager.java:133` | Bukkit/NMS (scoreboard) | Actualiza relaciones de tab de varios `PlayerScoreboard` desde async. |
| `scoreboard/ScoreboardManager.java:156` | Bukkit/NMS (scoreboard) | Actualiza relaciones/tab del `PlayerScoreboard` de la facción desde async. |
| `scoreboard/ScoreboardManager.java:238` | Bukkit/NMS (scoreboard) | `removeScoreboard` desregistra el scoreboard del jugador (`ScoreboardManager.java:85-91`) desde async. |
| `userdata/UserdataManager.java:142` | Persistencia JSON | `saveUserdata` escribe `userdata/<uuid>.json` y elimina el objeto de memoria (`userdata/UserdataManager.java:63-75`). |
| `tab/nms/PlayerTab_1_8.java:152` | NMS | Envía paquetes `PacketPlayOutPlayerInfo` diferidos con `NmsUtils.sendPacket` (`tab/nms/PlayerTab_1_8.java:152-155`). |
| `tab/TabManager.java:76` | Bukkit/NMS (tab) | Aplica módulos de tab (`PlayerTab`, paquetes NMS) a jugadores online (`tab/TabManager.java:76-83`). |
| `tab/TabManager.java:120` | Bukkit/NMS (tab) | `updateFactionPlayerList` actualiza `PlayerTab`/paquetes NMS de facción. |
| `tab/TabManager.java:125` | Bukkit/NMS (tab) | `updateFactionPlayerList` actualiza `PlayerTab`/paquetes NMS de facción. |
| `tab/TabManager.java:132` | Bukkit/NMS (tab) | Actualiza lista de facción y limpia `PlayerTab` del jugador (`tab/TabManager.java:132-138`). |
| `tab/TabManager.java:147` | Bukkit/NMS (tab) | Limpia la lista de facción en las tabs de todos los miembros online (`tab/TabManager.java:147-148`). |
| `tab/TabManager.java:158` | Bukkit/NMS (tab) | `removeTab` desregistra `PlayerTab` (envía paquetes NMS) y reaplica listas (`tab/TabManager.java:87-101`). |
| `timer/cooldown/DtrRegenTimer.java:60` | Evento Bukkit async | `faction.setDtr` construye `FactionDtrChangeEvent` (`factions/type/PlayerFaction.java:224`) y dispara `callEvent` desde el pool async; también modifica `DtrRegenTimer`/timers. |
| `database/impl/MongoFactionsManager.java:244` | Persistencia Mongo | `playersRepo.deleteOne` por miembro y `factionsRepo.deleteOne` (`database/impl/MongoFactionsManager.java:244-253`). |
| `database/impl/MongoFactionsManager.java:260` | Persistencia Mongo | `playersRepo.deleteOne` del jugador que sale (`database/impl/MongoFactionsManager.java:260-261`). |
| `database/impl/MongoClaimManager.java:120` | Persistencia Mongo | `claimsRepo.deleteOne` por claim (`database/impl/MongoClaimManager.java:120-121`). |
| `commands/SotwCommand.java:43` | Bukkit API (jugadores) | `toggleSotwInvisibility` usa `Bukkit.getOnlinePlayers`, `hidePlayer`/`showPlayer` (`handlers/timer/SotwHandler.java:132-156`). |
| `commands/manager/SubCommandExecutor.java:97` | Comando async | Ejecuta `sub.execute(...)` en el pool async; puede tocar Bukkit API según el subcomando. |
| `commands/manager/BaseCommand.java:110` | Comando async | Ejecuta `this.execute(sender, args)` en el pool async para comandos marcados `executeAsync`; puede tocar Bukkit API. |
| `handlers/leaderboard/LeaderboardHandler.java:244` | Evento Bukkit async | `removeFactionOnDisband` → `reCacheFactionsOnDisband` → `new LeaderboardUpdateEvent` (`handlers/leaderboard/LeaderboardHandler.java:103,178`) despachado async; el handler `HologramManager.onLeaderboardUpdate` (`hologram/HologramManager.java:305-308`) actualiza hologramas en async. |
| `handlers/logger/nms/VillagerCombatLogger_1_8.java:243` | Bukkit API + evento async | `Bukkit.getOfflinePlayer` + `userdata.updateDeathStats/resetKillstreak`; `updateDeathStats` dispara `UserdataValueChangeEvent` (`userdata/Userdata.java:92-103`) desde async. |
| `handlers/logger/nms/VillagerCombatLogger_1_8.java:274` | Persistencia entidad | `entityPlayer.getBukkitEntity().saveData()` (NMS/Bukkit) en async. |
| `handlers/logger/nms/VillagerCombatLogger_1_7.java:253` | Bukkit API + evento async | `Bukkit.getOfflinePlayer` + userdata (`updateDeathStats` dispara `UserdataValueChangeEvent`) en async. |
| `handlers/logger/nms/VillagerCombatLogger_1_7.java:284` | Persistencia entidad | `entityPlayer.getBukkitEntity().saveData()` en async. |
| `handlers/logger/nms/SkeletonCombatLogger_1_7.java:256` | Bukkit API + evento async | `Bukkit.getOfflinePlayer` + userdata (`updateDeathStats` dispara `UserdataValueChangeEvent`) en async. |
| `handlers/logger/nms/SkeletonCombatLogger_1_7.java:287` | Persistencia entidad | `entityPlayer.getBukkitEntity().saveData()` en async. |
| `handlers/logger/nms/SkeletonCombatLogger_1_8.java:237` | Bukkit API + evento async | `Bukkit.getOfflinePlayer` + userdata (`updateDeathStats` dispara `UserdataValueChangeEvent`) en async. |
| `handlers/logger/nms/SkeletonCombatLogger_1_8.java:268` | Persistencia entidad | `entityPlayer.getBukkitEntity().saveData()` en async. |
| `handlers/timer/SotwHandler.java:78` | Bukkit API (jugadores) | `toggleSotwInvisibility` usa `Bukkit.getOnlinePlayers` y `hidePlayer`/`showPlayer` (`handlers/timer/SotwHandler.java:132-156`). |
| `handlers/timer/SotwHandler.java:96` | Bukkit API (jugadores) | `showSotwInvisiblePlayers` usa `Bukkit.getOnlinePlayers` y `showPlayer` (`handlers/timer/SotwHandler.java:132-138`). |
| `handlers/kitmap/KitmapHandler.java:88` | Bukkit API (entidades) | `entity.remove()` sobre entidades `Item` (`handlers/kitmap/KitmapHandler.java:88-92`) desde async. |
| `handlers/rank/RankAnnouncerHandler.java:85` | Bukkit API (jugadores/mensajes) | `sendRankAnnouncementMessage` itera `Bukkit.getOnlinePlayers`, consulta permisos y llama `player.sendMessage` (`handlers/rank/RankAnnouncerHandler.java:61-81`) cada intervalo async. |
| `factions/type/PlayerFaction.java:331` | Bukkit/NMS (scoreboard) | Actualiza `PlayerScoreboard` de miembros (`factions/type/PlayerFaction.java:331-342`) desde async. |
| `factions/type/PlayerFaction.java:352` | Bukkit/NMS (scoreboard) | Actualiza `PlayerScoreboard` de miembros (`:352-360`) desde async. |
| `factions/type/PlayerFaction.java:372` | Bukkit/NMS (scoreboard) | Actualiza relaciones de tab de `PlayerScoreboard` (`:372-383`) desde async. |
| `factions/type/PlayerFaction.java:394` | Bukkit/NMS (scoreboard) | Actualiza relaciones de tab de `PlayerScoreboard` (`:394-402`) desde async. |
| `factions/FactionsManager.java:467` | Persistencia JSON | `asyncTimer` llama `saveFactions`/`savePlayers`/`ClaimManager.saveClaims`, que escriben JSON (`factions/FactionsManager.java:145-158,185-194`; `factions/claim/ClaimManager.java:111-119`). |
| `factions/FactionsManager.java:543` | Bukkit/NMS (scoreboard) | Llama `ScoreboardManager.updateTabRelations` (que a su vez programa otro `Tasks.async` en `scoreboard/ScoreboardManager.java:133`). |
| `factions/FactionsManager.java:669` | Bukkit API (mensajes/OfflinePlayer) | `faction.showInformation` llama `Bukkit.getOfflinePlayer`, userdata y `sender.sendMessage` (`factions/type/PlayerFaction.java:421-463`) desde async. |
| `factions/claim/ClaimManager.java:443` | Bukkit API (bloques) | `GlassManager.clearGlassVisuals` y `sendSelectionPillars` terminan en `player.sendBlockChange` (`glass/GlassManager.java:132`; `factions/claim/ClaimManager.java:368-377`) desde async. |
| `factions/claim/ClaimManager.java:497` | Bukkit API (bloques) | `GlassManager.clearGlassVisuals` → `player.sendBlockChange` (`glass/GlassManager.java:132`) desde async. |
| `factions/claim/ClaimManager.java:522` | Bukkit API (bloques) | `GlassManager.clearGlassVisuals` → `player.sendBlockChange` (`glass/GlassManager.java:132`) desde async. |
| `factions/claim/ClaimManager.java:537` | Bukkit API + economía | `Bukkit.getOfflinePlayer`, `EconomyManager.addBalance`, `player.sendMessage` (`factions/claim/ClaimManager.java:537-552`) desde async. |
| `economy/SignShopManager.java:181` | Bukkit API (jugador) | `player.sendSignChange(...)` en `asyncLater` a 40 ticks (`economy/SignShopManager.java:181`). |
| `utils/nms/NmsUtils_1_8.java:168` | Bukkit/NMS | `Bukkit.getOnlinePlayers` + `injectPacketInterceptor` (canal NMS por jugador) en `asyncLater`. |
| `utils/nms/NmsUtils_1_8.java:812` | NMS | `deinjectPacketInterceptor` modifica el pipeline de red NMS del jugador fuera del hilo principal. |
| `utils/nms/NmsUtils_1_7.java:145` | Bukkit/NMS | `Bukkit.getOnlinePlayers` + `injectPacketInterceptor` (canal NMS por jugador) en `asyncLater`. |
| `utils/nms/NmsUtils_1_7.java:851` | NMS | `deinjectPacketInterceptor` modifica el pipeline de red NMS del jugador fuera del hilo principal. |
| `selection/SelectionManager.java:99` | Bukkit API (bloques) | `GlassManager.clearGlassVisuals` → `player.sendBlockChange` (`glass/GlassManager.java:132`) desde async. |

### `BukkitRunnable` y updaters asíncronos que tocan Bukkit

| Tarea / updater | Programación | Contacto Bukkit/NMS o persistencia fuera del hilo principal |
|---|---|---|
| `MountainRespawnTask.run` | `runTaskTimerAsynchronously(..., 0L, 20L)` `games/mountain/task/MountainRespawnTask.java:22` | `Messages.sendMessage` en `:43-44` desde hilo async; el respawn real se hace con `Tasks.sync` `:46`. |
| `RunningConquest.run` | `runTaskTimerAsynchronously(..., 0L, 20L)` `games/conquest/RunningConquest.java:55` | `Messages.sendMessage` en `handleWin` `:90-93` (llamado desde `run` `:142-156`) y mensajes de facción `:100-102` desde async; el cierre/evento se hace con `Tasks.sync` `:94`. |
| `RunningKoth.tick` | `Tasks.asyncTimer` `games/koth/KothManager.java:182` | `Messages.sendMessage` y `player.sendMessage` en `games/koth/RunningKoth.java:130,147,150`. |
| `HologramRenderTask.run` | `runTaskTimerAsynchronously(..., 0L, 40L)` `hologram/task/HologramRenderTask.java:23` | Itera `Bukkit.getOnlinePlayers()`, consulta ubicaciones/mundos y envía paquetes NMS de holograma (`:64-90`). |
| `RebootTask.run` | `runTaskTimerAsynchronously(..., 0L, 20L)` `handlers/staff/RebootHandler.java:50` | `broadcast()` → `Messages.sendMessage` `:72-75` en async; el kick y script se ejecutan en `Tasks.sync` `:58` y el shutdown en `syncLater` `:63`. |
| `FrozenTask.run` | `runTaskTimerAsynchronously(..., 0L, Config.FREEZE_MESSAGE_INTERVAL * 20L)` `handlers/staff/FreezeHandler.java:272` | `Bukkit.getPlayer` + `player.sendMessage` (`Language.FROZEN_MESSAGE`) `:276-280` desde async. |
| `TeamViewTask.run` | `runTaskTimerAsynchronously(..., 0L, 20L)` `lunarclient/task/TeamViewTask.java:24` | Recorre `Bukkit.getOnlinePlayers`, lee mundo/ubicaciones de miembros y envía paquetes `LCPacketTeammates` (`:63-89`). |
| `ScoreboardUpdaterImpl.run` | executor propio de 2 hilos, cada 100 ms (`scoreboard/task/ScoreboardUpdaterImpl.java:74`) | Itera `Bukkit.getOnlinePlayers()` y actualiza `PlayerScoreboard` (paquetes/líneas) en `:83-...`. |
| `TabUpdaterImpl.run` | executor propio de 1 hilo, cada 200 ms (`tab/task/TabUpdaterImpl.java:64`) | Itera `Bukkit.getOnlinePlayers()` y aplica módulos/líneas a `PlayerTab` (paquetes NMS) en `:81-...`. |
| `GlassUpdater.run` | executor propio de 2 hilos, cada 100 ms (`glass/GlassManager.java:59`) | Itera `Bukkit.getOnlinePlayers()`, lee ubicaciones y llama `handlePlayerMove` → `generateGlassVisual` → `player.sendBlockChange` (`:222-236`, `:98-104`). Además `GlassUpdater` es `Listener` con `@EventHandler onPlayerQuit` (`:216-219`) que muta `HashMap` desde el hilo principal mientras `run` lo recorre. |

## Fronteras `@EventHandler` / trabajo asíncrono

Hay **41 métodos anotados con `@EventHandler`** que cruzan directamente una frontera de programación (38 usan `Tasks.*` y 3 usan `Executor.execute`; ningún método usa ambos). Se listan todos:

| Handler (`file:line`) | Evento | Método | Frontera |
|---|---|---|---|
| `games/conquest/ConquestManager.java:164` | `FactionCreateEvent` | `onFactionCreate` | `Tasks.async` |
| `classes/manager/PvpClassManager.java:223` | `PlayerItemConsumeEvent` | `onPlayerItemConsume` | `Tasks.sync` |
| `classes/utils/PotionEffectRestorer.java:188` | `PotionEffectRemoveEvent` | `onPotionEffectRemove` | `Tasks.sync` |
| `hologram/HologramManager.java:310` | `PlayerJoinEvent` | `onPlayerJoin` | `Tasks.async` |
| `scoreboard/ScoreboardManager.java:231` | `PlayerJoinEvent` | `onPlayerJoin` | `NmsUtils.getBukkitExecutor().execute` |
| `scoreboard/ScoreboardManager.java:236` | `PlayerQuitEvent` | `onPlayerQuit` | `Tasks.async` |
| `userdata/UserdataManager.java:137` | `PlayerQuitEvent` | `onPlayerQuit` | `Tasks.async` |
| `tab/TabManager.java:117` | `FactionRenameEvent` | `onFactionRename` | `Tasks.async` |
| `tab/TabManager.java:123` | `PlayerJoinFactionEvent` | `onPlayerJoinFaction` | `Tasks.async` |
| `tab/TabManager.java:128` | `PlayerLeaveFactionEvent` | `onPlayerLeaveFaction` | `Tasks.async` |
| `tab/TabManager.java:142` | `FactionDisbandEvent` | `onFactionDisband` | `Tasks.async` |
| `tab/TabManager.java:151` | `PlayerJoinEvent` | `onPlayerJoin` | `Tasks.syncLater` |
| `tab/TabManager.java:156` | `PlayerQuitEvent` | `onPlayerQuit` | `Tasks.async` |
| `database/impl/MongoClaimManager.java:116` | `FactionClaimChangeEvent` | `onClaimRemove` | `Tasks.async` |
| `database/impl/MongoFactionsManager.java:240` | `FactionDisbandEvent` | `onFactionDisbandMongo` | `Tasks.async` |
| `database/impl/MongoFactionsManager.java:256` | `PlayerLeaveFactionEvent` | `onPlayerLeaveFactionMongo` | `Tasks.async` |
| `handlers/DynamicEventHandler.java:91` | `PlayerItemConsumeEvent` | `onPlayerItemConsume` | `Tasks.sync` |
| `handlers/limiter/PotionLimiterHandler.java:86` | `BrewEvent` | `onPotionBrew` | `Tasks.sync` |
| `handlers/leaderboard/LeaderboardHandler.java:239` | `FactionDisbandEvent` | `onFactionDisband` | `Tasks.async` |
| `handlers/timer/EotwHandler.java:112` | `FactionCreateEvent` | `onFactionCreate` | `Tasks.sync` |
| `handlers/timer/PvpProtHandler.java:180` | `FactionClaimChangeEvent` | `onFactionClaimChange` | `Tasks.sync` |
| `handlers/timer/PvpProtHandler.java:255` | `PlayerRespawnEvent` | `onPlayerRespawn` | `Tasks.sync` |
| `handlers/restore/InventoryRestoreManager.java:125` | `InventoryClickEvent` | `onInventoryClick` | `Tasks.sync` x2 |
| `handlers/elevator/MinecartElevatorHandler.java:75` | `VehicleExitEvent` | `onVehicleExit` | `Tasks.sync` |
| `handlers/portal/NetherPortalTrapHandler.java:21` | `PlayerInteractEvent` | `onPlayerInteract` | `Tasks.sync` |
| `staffmode/StaffModeManager.java:285` | `InventoryClickEvent` | `onPreviewInventoryClick` | `Tasks.sync` |
| `kits/KitsManager.java:300` | `InventoryClickEvent` | `onInventoryClick` | `Tasks.sync` x2 |
| `kits/KitsManager.java:341` | `PlayerJoinEvent` | `onPlayerJoin` | `Tasks.syncLater` |
| `factions/FactionsManager.java:600` | `PlayerJoinFactionEvent` | `onPlayerJoinFaction` | `Tasks.sync` |
| `factions/FactionsManager.java:606` | `PlayerLeaveFactionEvent` | `onPlayerLeaveFaction` | `Tasks.sync` |
| `factions/FactionsManager.java:660` | `PlayerJoinEvent` | `onPlayerJoin` | `Tasks.async` |
| `factions/listeners/BlockEventListener.java:265` | `BlockPistonExtendEvent` | `onStickyPistonExtend` | `Tasks.sync` |
| `factions/claim/ClaimManager.java:456` | `PlayerInteractEvent` | `onPlayerInteract` | `Tasks.async` x2 |
| `factions/claim/ClaimManager.java:526` | `FactionClaimChangeEvent` | `onFactionClaimChange` | `Tasks.async` |
| `lunarclient/waypoint/WaypointManager.java:123` | `FactionUnfocusedEvent` | `onFactionPlayerUnfocused` | `Tasks.sync` |
| `economy/SignShopManager.java:163` | `PlayerInteractEvent` | `onPlayerInteract` | `Tasks.asyncLater` |
| `utils/nms/NmsUtils_1_7.java:844` | `PlayerJoinEvent` | `onPlayerJoin` | `bukkitExecutor.execute` |
| `utils/nms/NmsUtils_1_7.java:849` | `PlayerQuitEvent` | `onPlayerQuit` | `Tasks.async` |
| `utils/nms/NmsUtils_1_8.java:805` | `PlayerJoinEvent` | `onPlayerJoin` | `bukkitExecutor.execute` |
| `utils/nms/NmsUtils_1_8.java:810` | `PlayerQuitEvent` | `onPlayerQuit` | `Tasks.async` |
| `selection/SelectionManager.java:162` | `PlayerDropItemEvent` | `onPlayerDropItem` | `Tasks.sync` |

Fronteras indirectas y otras observaciones:
- `DefaultSpigotListener.onFurnaceBurn` (`integration/spigot/DefaultSpigotListener.java:75`) instancia `FurnaceUpdateTask` (BukkitRunnable síncrono, `runTaskTimer(..., 0L, 2L)`) desde un handler.
- `FreezeHandler.onPlayerJoin` (`handlers/staff/FreezeHandler.java:240`) puede crear un `FrozenTask` asíncrono vía `freezeAllPlayer`; el comando `freeze` crea `FrozenTask` en `handlers/staff/FreezeHandler.java:65`.
- `CombatLoggerHandler.onPlayerQuit` (`handlers/logger/CombatLoggerHandler.java:57`) crea el combat logger; los constructores de logger NMS programan `removeTask` con `Tasks.syncLater` (`handlers/logger/nms/*:74/75/83`).
- Cualquier handler que active un timer (`PvpProtTimer.activate`, `CombatTagTimer.activate`, `EnderPearlTimer.activate`, `TeleportTimer.activate`, `HomeTimer.activate`, `StuckTimer.activate`, etc.) programa un `ScheduledFuture` en el `Timer Thread`; la activación y `TimerActivateEvent` ocurren en el hilo llamador, pero la expiración y `TimerExpireEvent` ocurren en `Timer Thread` (ver sección del executor de `TimerManager`).
- Callbacks de carga asíncrona de chunk: `utils/LocationUtils.java:17` (`getChunkAtAsync` → `Tasks.sync` para teletransportar) y `glass/GlassManager.java:98-104` (callback de `getChunkAtAsync` llama `player.sendBlockChange` y `addGlassInfo`).
- Eventos custom disparados desde hilos no principales: `TimerExpireEvent` (Timer Thread), `FactionDtrChangeEvent` (async por `DtrRegenTimer.java:60-62` → `PlayerFaction.java:224`), `LeaderboardUpdateEvent` (async por `LeaderboardHandler.java:244` → `:103/178`) y `UserdataValueChangeEvent` (async por `Userdata.java:103` desde loggers `*.java:243/253/256/237`). Sus handlers se ejecutan en ese hilo (por ejemplo `CooldownManager.onTimerExpire` en `lunarclient/cooldown/CooldownManager.java:91`, `HologramManager.onLeaderboardUpdate` en `hologram/HologramManager.java:305`).

## Apagado y cancelación

### Orden de apagado del plugin

- `Lazarus.onDisable()` en el estado final (ADR 0088): `core.stop("scoreboard")` → `core.stop("tab")` (si tab habilitado) → `core.stop("claims")` → `core.stop("factions")` → `core.stop("timers")` → `core.stop("profiles")` → `disableManagers()` → `disableGameManagers()` → `disableCommandManagers()` → `core.stop("economy")` → `core.stop()` → `mongoManager.disable()` → `NmsUtils.disable()`. No quedan llamadas directas a fachadas ni `handlerManager`/`commandManager`.

| Sitio de apagado / cancelación | Acción | Alcance |
|---|---|---|
| `timer/TimerManager.java:90-117` | `disable()` guarda timers, llama `disable()` en 21 de las 24 instancias de timer (líneas `:91-112`), limpia `scoreboardTimers`, `timersFile.save()` `:115` y `executor.shutdownNow()` `:117`. No llama a `disable()` en `teleportTimer`, `abilitiesTimer` ni `globalAbilitiesTimer`; el `shutdownNow()` corta sus futuros pendientes, pero no ejecuta su limpieza/`saveTimer()`. | Todo `TimerManager`; los futuros cancelados por cada timer. |
| `timer/TimerManager.java:120-130` | `deleteAllTimers()` desactiva scoreboard timers + `cooldownTimer`, `rankReviveTimer`, `customTimer`, borra `timers.yml` y lo recrea; no apaga el executor. | Comando de limpieza de timers; los timers de facciones/abilities no se listan aquí. |
| `timer/type/PlayerTimer.java:38-43` | `disable()` hace `saveTimer()` y `future.cancel(true)` para todos los jugadores; `clear()`. | PlayerTimer y subclases (`Apple`, `GApple`, `EnderPearl`, `CombatTag`, `ArcherTag`, `Home`, `Stuck`, `Teleport`, `Logout`, `PvpProt`, `Sale`/sistema no; `PvpProt` override). |
| `timer/type/PlayerTimer.java:116-121` | `cancel(UUID)` dispara `TimerCancelEvent` y `players.remove(uuid).cancel(true)`. | Cancelación por jugador; base de `HomeTimer`, `StuckTimer`, `TeleportTimer`, `LogoutTimer`, `PvpProtTimer`, `CombatTagTimer`, `ArcherTagTimer`, etc. |
| `timer/type/SystemTimer.java:28-31,75-81` | `disable()` guarda y llama `cancel()`; `cancel()` dispara `TimerCancelEvent`, `timer.cancel(true)` y `timer = null`. | SystemTimer y subclases (`SaleTimer`, `KeySaleTimer`, `SotwTimer`, `EotwTimer`, `PurgeTimer`, `FactionRallyTimer`, `FactionFreezeTimer`, `DtrRegenTimer` override). |
| `timer/scoreboard/PvpProtTimer.java:61-65` | `clearPvpProtections()` cancela todos los futuros de jugadores y limpia `paused`. | Llamado desde `KitmapHandler` constructor (`handlers/kitmap/KitmapHandler.java:37`). |
| `timer/scoreboard/PvpClassWarmupTimer.java:30-33,47-53` | `disable()` cancela futuros de `warmups`; `cancel(player, clase)` cancela el futuro concreto. | Warmups de clases PvP. |
| `timer/abilities/AbilitiesTimer.java:40-43,54-61` | `disable()` cancela futuros de `cooldowns`; `cancel(player, abilityType)` cancela el futuro concreto. | Cooldowns de abilities. |
| `timer/cooldown/CooldownTimer.java:29-32,52-59` | `disable()` cancela futuros de `cooldowns`; `cancel(player, cooldown)` cancela el futuro concreto. | Cooldowns genéricos/abilities. |
| `timer/cooldown/DtrRegenTimer.java:28-32` | `cancel()` cancela el `timer` fijo y limpia `regeneratingFactions`. | Regeneración de DTR; llamado por `TimerManager.disable` y `EotwHandler.java:82`. |
| `timer/cooldown/FactionRallyTimer.java:28-31,43-50` | `disable()` cancela futuros de `factions`; `cancel(uuid/faccion)` cancela futuro. | Rally de facciones; también `FactionsManager.java:590` al disolver. |
| `timer/cooldown/FactionFreezeTimer.java:29-34,72-79` | `disable()` guarda y cancela futuros; `cancel(uuid/faccion)` cancela futuro. | Freeze de DTR; también `FactionsManager.java:453,589`, `ThawCommand.java:30`. |
| `timer/custom/CustomTimer.java:33-36,124-129` | `disable()` cancela todos los `CustomTimerData`; `CustomTimerData.cancel()` hace `timer.cancel(true)`. | Timers custom. |
| `scoreboard/task/ScoreboardUpdaterImpl.java:77-79` | `cancel()` cancela `updater` y `executor.shutdownNow()`. | Invocado por `ScoreboardManager.java:63` (`disable`) y `:70` (`setUpdater`). |
| `tab/task/TabUpdaterImpl.java:67-69` | `cancel()` cancela `updater`, `executor.shutdownNow()` y limpia `updates`/`initialSet`. | Invocado por `TabManager.java:48` (`disable`) y `:59` (`setUpdater`). |
| `glass/GlassManager.java:62-66` | `disable()` limpia `glassCache`, cancela `updater.cancel(true)` y `executor.shutdownNow()`. | Llamado en `Lazarus.java:288`. |
| `utils/nms/NmsUtils_1_7.java:149-151` y `NmsUtils_1_8.java:172-174` | `disable()` desinyecta el interceptor en todos los jugadores online. | Llamado en `Lazarus.java:279`. |
| `games/mountain/MountainManager.java:43` | `pasteTask.cancel()`. | `MountainRespawnTask`. |
| `games/conquest/ConquestManager.java:107` | `runningConquest.cancel()`. | `RunningConquest`; vía `stopConquest` (`disable` `:55`). |
| `games/koth/KothManager.java:192` | `tickTask.cancel()` (`cancelTickTask`). | `Tasks.asyncTimer` de tick de KOTH; también `stopKoth`/`stopAllKoths` y `disable` `:68`. |
| `games/schedule/ScheduleManager.java:70,96,166,214` | `cancelScheduleTask()` o `scheduleTask.cancel()` directo en `clearSchedule`. | `ScheduleTask` async; `disable` `:70`. |
| `integration/spigot/DefaultSpigotListener.java:111` | `this.cancel()` cuando `burnTime <= 1`. | `FurnaceUpdateTask`; `BrewingUpdateTask` no tiene cancelación. |
| `classes/Bard.java:77` | `holdableTask.cancel()`. | `BardHoldableTask` en `Bard.disable()`. |
| `hologram/HologramManager.java:55` | `renderTask.cancel()`. | `HologramRenderTask` en `disable()`. |
| `commands/staff/ViewDistanceCommand.java:71` | `this.cancel()` al vaciar la lista de jugadores. | `ChangeDistanceTask` (sin cancelación externa). |
| `handlers/block/CobwebRemoveHandler.java:41` | `removalTask.cancel()`. | `CobwebRemovalTask` en `disable()`. |
| `handlers/staff/RebootHandler.java:32,56` | `rebootTask.cancel()` en `cancelReboot` y auto-cancelación al llegar a 0. | `RebootTask`; el `Tasks.syncLater` de shutdown `:63` no se cancela. |
| `handlers/staff/FreezeHandler.java:48-50,85,257` | `disable()` solo hace `frozen.clear()`; cancelación real en `:85` (`unfreezePlayer`) y `:257` (`onPlayerQuit`). | `FrozenTask`; `disable()` no cancela tareas pendientes. |
| `handlers/kitmap/KitmapHandler.java:41` | `itemClearTask.cancel()`. | `ItemClearTask` en `disable()`. |
| `lunarclient/LunarClientManager.java:73` | `teamViewTask.cancel()`. | `TeamViewTask` en `disable()`. |
| `handlers/logger/nms/VillagerCombatLogger_1_8.java:84,278`; `VillagerCombatLogger_1_7.java:84,288`; `SkeletonCombatLogger_1_7.java:92,291`; `SkeletonCombatLogger_1_8.java:83,272` | `removeTask.cancel()` en `removeCombatLogger()` y en `die()`. | Tareas `syncLater` de eliminación de loggers. |
| `handlers/rank/RankAnnouncerHandler.java:39` | `announcementTask.cancel()`. | `asyncTimer` de anuncios en `disable()`. |
| `factions/FactionsManager.java:124` | `saveTask.cancel()`. | `asyncTimer` de autoguardado en `disable()` (después de `saveFactions`/`savePlayers`). |
| `economy/SignShopManager.java:59-62,180` | Cada nueva tarea cancela la anterior `:180`; `disable()` solo limpia `signCache` y `signUpdate` sin cancelar futuros pendientes. | `asyncLater` de `sendSignChange`. |
| `handlers/staff/RebootHandler.java:92-107` | `new Thread` daemon registrado como shutdown hook ejecuta el script de reinicio (`Runtime.exec`). | Hilo JVM de shutdown; no cancelable. |

### Hallazgos operativos

- **Hilo principal vs async**: `Tasks.async/asyncLater/asyncTimer` ejecutan en el pool async de Bukkit, pero numerosos call sites tocan APIs de Bukkit/NMS o escriben persistencia (tabla anterior). En particular scoreboard/tab/glass/hologram usan paquetes NMS y jugadores desde hilos async; `GlassUpdater` además mezcla un `@EventHandler` (hilo principal) con su `HashMap` recorrido por el executor.
- **Timer Thread**: todos los timers comparten un solo hilo; las expiraciones disparan `TimerExpireEvent` en ese hilo y varios callbacks llaman directamente a `Bukkit.getPlayer`, `sendMessage`, `sendBlockChange` o `Messages.sendMessage`. Los timers que envuelven su trabajo en `Tasks.sync` (`HomeTimer`, `StuckTimer`, `TeleportTimer`, `LogoutTimer`, `PvpClassWarmupTimer`) solo protegen el cuerpo del callback, no la emisión previa de `TimerExpireEvent` ni el mensaje de expiración de `PlayerTimer`/`SystemTimer`.
- **Persistencia asíncrona**: `DeathbanManager` (2 sitios `Tasks.async`), `UserdataManager` (`saveUserdata` async), `FactionsManager.saveTask` (`asyncTimer` de facciones/jugadores/claims JSON), `MongoFactionsManager`/`MongoClaimManager` (`deleteOne` async) y los 4 `saveData()` de combat loggers escriben datos desde hilos async. En `Lazarus.onDisable` las escrituras de `FactionsManager`, `ClaimManager` y `UserdataManager` se hacen en el hilo principal y luego `TimerManager.disable()` apaga su executor.
- **Eventos custom desde hilos no principales**: `TimerExpireEvent` en `Timer Thread`; `FactionDtrChangeEvent` y `UserdataValueChangeEvent` en el pool async; `LeaderboardUpdateEvent` en async desde `LeaderboardHandler.java:244`. Sus listeners deben considerarse código ejecutado fuera del hilo principal (por ejemplo `CooldownManager.onTimerExpire`, `HologramManager.onLeaderboardUpdate`, `LeaderboardHandler.onUserdataValueChange`/`onFactionDataChange`).
- **Cancelaciones incompletas / referencias perdidas**: `TimerManager.disable()` no llama a `disable()` de `teleportTimer`, `abilitiesTimer` ni `globalAbilitiesTimer` (solo los corta con `shutdownNow()`); `BrewingUpdateTask` es permanente y no guarda handle; `FreezeHandler.disable()` no cancela `FrozenTask`; `SignShopManager.disable()` limpia `signUpdate` sin cancelar tareas; `RebootHandler` programa `Bukkit.getServer().shutdown()` con `syncLater` no cancelable; `Tasks.sync`/`syncLater` de una sola ejecución no guardan `BukkitTask` en la mayoría de sitios.

