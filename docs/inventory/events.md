# Inventario de eventos y handlers (`@EventHandler`)

- Generado: 2026-12-24
- Rama: `refactor/redbird`
- Fuente: `src/main/java/me/qiooip/lazarus` (655 archivos Java; 413 anotaciones `@EventHandler` en 110 archivos y 111 clases listener, incluida la clase anidada `GlassManager.GlassUpdater`)
- Inventario tabular completo: [`events.csv`](events.csv) (413 filas, 9 columnas)
- En las tablas de este documento, las rutas son relativas a `src/main/java/me/qiooip/lazarus/`.

> Nota de estado (ADR 0088): este inventario describe el baseline legado congelado (`legacy-base`, 2026-12-24) y se conserva como referencia de caracterización. En el estado final los managers legados fueron sustituidos por módulos con dependencias explícitas: `MongoConfig` se integró en `MongoManager`; `MongoFactionsManager`/`MongoClaimManager` se sustituyeron por los almacenes de `modules/factions/storage` y el almacenamiento Mongo de perfiles por `modules/profiles/storage/MongoProfileStore`; `HandlerManager`/`Handler`, `CommandManager`/`BaseCommand`/`SubCommand`/`SubCommandExecutor` y `ManagerEnabler` se eliminaron; `Lazarus.setupManagers()` ya no usa reflexión ni constructores auto-adjuntos; `TabManager` se eliminó (`TabModule.service()`), igual que los wrappers legacy de scoreboard/tab y la fachada/modelos Lunar excepto `CooldownType` congelado.

En `events.csv`, las filas de handlers eliminados en ADR 0088 apuntan ya a sus equivalentes activos: `ClaimsService`/`FactionsService`, `LegacyLunarClientListener`/`LegacyLunarTimers`/`LegacyLunarWaypointListener` y `TabService`.

## Resumen total

| Métrica | Total |
|---|---:|
| Handlers `@EventHandler` | 413 |
| Clases listener con handlers | 111 |
| Archivos con handlers | 110 |
| Tipos de evento distintos | 113 |
| `priority` explícita en la anotación | 72 |
| `ignoreCancelled = true` explícito | 249 |
| `ignoreCancelled = false` (valor por defecto, ninguno explícito) | 164 |

## Totales por prioridad e `ignoreCancelled`

| Prioridad | Total | `ignoreCancelled=true` | `ignoreCancelled=false` | % del total |
|---|---:|---:|---:|---:|
| `LOWEST` | 20 | 14 | 6 | 4.8% |
| `LOW` | 16 | 13 | 3 | 3.9% |
| `NORMAL` | 341 | 202 | 139 | 82.6% |
| `HIGH` | 7 | 4 | 3 | 1.7% |
| `HIGHEST` | 11 | 3 | 8 | 2.7% |
| `MONITOR` | 18 | 13 | 5 | 4.4% |
| **Total** | **413** | **249** | **164** | **100.0%** |

Notas de la anotación:
- `NORMAL` es el valor por defecto; no hay ningún `@EventHandler(priority = EventPriority.NORMAL)` explícito. Las 341 filas `NORMAL` provienen de anotaciones sin `priority` o solo con `ignoreCancelled = true`.
- Las 72 prioridades explícitas se reparten en `LOWEST` (20), `LOW` (16), `HIGH` (7), `HIGHEST` (11) y `MONITOR` (18).
- No existe ningún `ignoreCancelled = false` escrito explícitamente: las 164 filas con `false` son el valor por defecto de la anotación.
- 249 handlers (60.3%) ignoran eventos ya cancelados; 164 (39.7%) siguen procesándose aunque otra capa haya cancelado el evento.

## Tabla de tipos de evento

Orden de ejecución de Bukkit: `LOWEST → LOW → NORMAL → HIGH → HIGHEST → MONITOR`. La columna «Orden» muestra solo las prioridades presentes para ese evento, en ese orden. La columna `IC=true` cuenta `ignoreCancelled = true`; el resto hasta el total son `false`.

| Evento | Total | LOWEST | LOW | NORMAL | HIGH | HIGHEST | MONITOR | IC=true | Orden |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---|
| `PlayerQuitEvent` | 31 | 1 | 0 | 27 | 0 | 0 | 3 | 0 | LOWEST → NORMAL → MONITOR |
| `PlayerInteractEvent` | 30 | 0 | 2 | 20 | 2 | 5 | 1 | 15 | LOW → NORMAL → HIGH → HIGHEST → MONITOR |
| `BlockBreakEvent` | 28 | 2 | 2 | 22 | 1 | 0 | 1 | 27 | LOWEST → LOW → NORMAL → HIGH → MONITOR |
| `PlayerJoinEvent` | 22 | 0 | 2 | 19 | 1 | 0 | 0 | 0 | LOW → NORMAL → HIGH |
| `EntityDamageByEntityEvent` | 21 | 4 | 4 | 9 | 1 | 2 | 1 | 18 | LOWEST → LOW → NORMAL → HIGH → HIGHEST → MONITOR |
| `PlayerDeathEvent` | 20 | 0 | 1 | 18 | 0 | 0 | 1 | 0 | LOW → NORMAL → MONITOR |
| `BlockPlaceEvent` | 15 | 3 | 0 | 12 | 0 | 0 | 0 | 12 | LOWEST → NORMAL |
| `PlayerTeleportEvent` | 13 | 1 | 0 | 6 | 0 | 2 | 4 | 9 | LOWEST → NORMAL → HIGHEST → MONITOR |
| `InventoryClickEvent` | 12 | 0 | 2 | 10 | 0 | 0 | 0 | 12 | LOW → NORMAL |
| `EntityDamageEvent` | 10 | 0 | 1 | 9 | 0 | 0 | 0 | 10 | LOW → NORMAL |
| `PlayerMoveEvent` | 9 | 1 | 0 | 4 | 0 | 0 | 4 | 9 | LOWEST → NORMAL → MONITOR |
| `FactionDisbandEvent` | 8 | 0 | 0 | 8 | 0 | 0 | 0 | 8 | NORMAL |
| `SignChangeEvent` | 8 | 0 | 0 | 8 | 0 | 0 | 0 | 4 | NORMAL |
| `PlayerLeaveFactionEvent` | 7 | 0 | 0 | 7 | 0 | 0 | 0 | 7 | NORMAL |
| `PlayerPortalEvent` | 7 | 1 | 0 | 3 | 0 | 2 | 1 | 7 | LOWEST → NORMAL → HIGHEST → MONITOR |
| `PlayerDropItemEvent` | 6 | 1 | 0 | 5 | 0 | 0 | 0 | 6 | LOWEST → NORMAL |
| `PlayerPickupItemEvent` | 6 | 0 | 0 | 6 | 0 | 0 | 0 | 6 | NORMAL |
| `ProjectileLaunchEvent` | 6 | 0 | 0 | 5 | 1 | 0 | 0 | 6 | NORMAL → HIGH |
| `CreatureSpawnEvent` | 5 | 1 | 0 | 4 | 0 | 0 | 0 | 5 | LOWEST → NORMAL |
| `EntityDeathEvent` | 5 | 0 | 0 | 5 | 0 | 0 | 0 | 0 | NORMAL |
| `PlayerJoinFactionEvent` | 5 | 0 | 0 | 5 | 0 | 0 | 0 | 5 | NORMAL |
| `AsyncPlayerChatEvent` | 4 | 1 | 1 | 1 | 0 | 0 | 1 | 4 | LOWEST → LOW → NORMAL → MONITOR |
| `FactionRenameEvent` | 4 | 0 | 0 | 4 | 0 | 0 | 0 | 4 | NORMAL |
| `FoodLevelChangeEvent` | 4 | 0 | 0 | 4 | 0 | 0 | 0 | 4 | NORMAL |
| `InventoryCloseEvent` | 4 | 0 | 0 | 4 | 0 | 0 | 0 | 1 | NORMAL |
| `PlayerCommandPreprocessEvent` | 4 | 0 | 0 | 4 | 0 | 0 | 0 | 4 | NORMAL |
| `PlayerItemConsumeEvent` | 4 | 0 | 1 | 3 | 0 | 0 | 0 | 4 | LOW → NORMAL |
| `PlayerRespawnEvent` | 4 | 1 | 0 | 2 | 1 | 0 | 0 | 0 | LOWEST → NORMAL → HIGH |
| `AsyncPlayerPreLoginEvent` | 3 | 1 | 0 | 2 | 0 | 0 | 0 | 0 | LOWEST → NORMAL |
| `EntityTargetEvent` | 3 | 0 | 0 | 3 | 0 | 0 | 0 | 3 | NORMAL |
| `FactionClaimChangeEvent` | 3 | 0 | 0 | 3 | 0 | 0 | 0 | 3 | NORMAL |
| `FactionCreateEvent` | 3 | 0 | 0 | 3 | 0 | 0 | 0 | 3 | NORMAL |
| `PlayerBucketEmptyEvent` | 3 | 0 | 0 | 3 | 0 | 0 | 0 | 3 | NORMAL |
| `PlayerBucketFillEvent` | 3 | 0 | 0 | 3 | 0 | 0 | 0 | 3 | NORMAL |
| `PotionEffectExpireEvent` | 3 | 0 | 0 | 3 | 0 | 0 | 0 | 1 | NORMAL |
| `ProjectileHitEvent` | 3 | 0 | 0 | 3 | 0 | 0 | 0 | 0 | NORMAL |
| `CraftItemEvent` | 2 | 0 | 0 | 2 | 0 | 0 | 0 | 2 | NORMAL |
| `FactionDtrChangeEvent` | 2 | 0 | 0 | 1 | 0 | 0 | 1 | 2 | NORMAL → MONITOR |
| `FactionRallyEvent` | 2 | 0 | 0 | 2 | 0 | 0 | 0 | 0 | NORMAL |
| `LCPlayerRegisterEvent` | 2 | 0 | 0 | 2 | 0 | 0 | 0 | 0 | NORMAL |
| `LCPlayerUnregisterEvent` | 2 | 0 | 0 | 2 | 0 | 0 | 0 | 0 | NORMAL |
| `PlayerChangedWorldEvent` | 2 | 0 | 0 | 2 | 0 | 0 | 0 | 2 | NORMAL |
| `PlayerInteractEntityEvent` | 2 | 0 | 0 | 2 | 0 | 0 | 0 | 2 | NORMAL |
| `PotionEffectAddEvent` | 2 | 0 | 0 | 2 | 0 | 0 | 0 | 1 | NORMAL |
| `PotionEffectRemoveEvent` | 2 | 0 | 0 | 2 | 0 | 0 | 0 | 1 | NORMAL |
| `PotionSplashEvent` | 2 | 0 | 0 | 2 | 0 | 0 | 0 | 2 | NORMAL |
| `AbilityActivatedEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | NORMAL |
| `BlockBurnEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 1 | NORMAL |
| `BlockDispenseEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 1 | NORMAL |
| `BlockFadeEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 1 | NORMAL |
| `BlockFormEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 1 | NORMAL |
| `BlockFromToEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 1 | NORMAL |
| `BlockIgniteEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 1 | NORMAL |
| `BlockPistonExtendEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 1 | NORMAL |
| `BlockPistonRetractEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 1 | NORMAL |
| `BrewEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 1 | NORMAL |
| `ChunkLoadEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | NORMAL |
| `ChunkUnloadEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 1 | NORMAL |
| `ConquestCappedEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | NORMAL |
| `ConquestStartEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | NORMAL |
| `ConquestStopEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | NORMAL |
| `DtcDestroyedEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | NORMAL |
| `DtcStartEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | NORMAL |
| `DtcStopEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | NORMAL |
| `EnchantItemEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 1 | NORMAL |
| `EnderpearlLandEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | NORMAL |
| `EntityChangeBlockEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 1 | NORMAL |
| `EntityCreatePortalEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 1 | NORMAL |
| `EntityExplodeEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 1 | NORMAL |
| `EntityShootBowEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | NORMAL |
| `EntitySpawnEvent` | 1 | 1 | 0 | 0 | 0 | 0 | 0 | 1 | LOWEST |
| `EquipmentSetEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | NORMAL |
| `ExitSetEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | NORMAL |
| `FactionChatEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 1 | NORMAL |
| `FactionDataChangeEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | NORMAL |
| `FactionFocusedEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | NORMAL |
| `FactionRelationChangeEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 1 | NORMAL |
| `FactionSetHomeEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | NORMAL |
| `FactionUnfocusedEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 1 | NORMAL |
| `FurnaceBurnEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 1 | NORMAL |
| `HangingBreakByEntityEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 1 | NORMAL |
| `HangingPlaceEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 1 | NORMAL |
| `InventoryMoveItemEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 1 | NORMAL |
| `KingKilledEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | NORMAL |
| `KothCappedEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | NORMAL |
| `KothStartEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | NORMAL |
| `KothStopEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | NORMAL |
| `LazarusKickEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 1 | NORMAL |
| `LeaderboardUpdateEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | NORMAL |
| `LeavesDecayEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 1 | NORMAL |
| `PlayerDeathbanEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 1 | NORMAL |
| `PlayerFishEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 1 | NORMAL |
| `PlayerItemDamageEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 1 | NORMAL |
| `PlayerItemHeldEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 1 | NORMAL |
| `PlayerLoginEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | NORMAL |
| `PlayerUsernameChangeEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | NORMAL |
| `PlayerVelocityEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 1 | NORMAL |
| `ProjectileAbilityActivatedEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | NORMAL |
| `PvpClassEquipEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 1 | NORMAL |
| `PvpClassUnequipEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | NORMAL |
| `ScheduleClearEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | NORMAL |
| `ScheduleCreateEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | NORMAL |
| `ScheduleDeleteEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | NORMAL |
| `SpawnSetEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | NORMAL |
| `StaffModeToggleEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | NORMAL |
| `TimerActivateEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 1 | NORMAL |
| `TimerCancelEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | NORMAL |
| `TimerExpireEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | NORMAL |
| `UserdataValueChangeEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | NORMAL |
| `VehicleCreateEvent` | 1 | 1 | 0 | 0 | 0 | 0 | 0 | 0 | LOWEST |
| `VehicleEnterEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 1 | NORMAL |
| `VehicleExitEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 1 | NORMAL |
| `WeatherChangeEvent` | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 1 | NORMAL |

## Clases con más handlers

Se listan las 25 clases con 5 o más handlers (el resto: 10 clases con 4, 17 con 3, 26 con 2 y 33 con 1).

| Clase (FQN) | Archivo | Total | LOWEST | LOW | NORMAL | HIGH | HIGHEST | MONITOR |
|---|---|---:|---:|---:|---:|---:|---:|---:|
| `me.qiooip.lazarus.handlers.DynamicEventHandler` | `handlers/DynamicEventHandler.java` | 22 | 0 | 0 | 22 | 0 | 0 | 0 |
| `me.qiooip.lazarus.factions.listeners.BlockEventListener` | `factions/listeners/BlockEventListener.java` | 19 | 0 | 0 | 18 | 1 | 0 | 0 |
| `me.qiooip.lazarus.compat.lazarus.LegacyLunarWaypointListener` | `compat/lazarus/LegacyLunarWaypointListener.java` | 17 | 0 | 0 | 17 | 0 | 0 | 0 |
| `me.qiooip.lazarus.handlers.timer.PvpProtHandler` | `handlers/timer/PvpProtHandler.java` | 14 | 2 | 1 | 10 | 1 | 0 | 0 |
| `me.qiooip.lazarus.staffmode.VanishManager` | `staffmode/VanishManager.java` | 14 | 3 | 1 | 10 | 0 | 0 | 0 |
| `me.qiooip.lazarus.factions.listeners.PlayerEventListener` | `factions/listeners/PlayerEventListener.java` | 12 | 0 | 2 | 7 | 0 | 1 | 2 |
| `me.qiooip.lazarus.staffmode.StaffModeManager` | `staffmode/StaffModeManager.java` | 12 | 3 | 1 | 8 | 0 | 0 | 0 |
| `me.qiooip.lazarus.factions.FactionsManager` | `factions/FactionsManager.java` | 11 | 0 | 0 | 9 | 1 | 0 | 1 |
| `me.qiooip.lazarus.handlers.staff.FreezeHandler` | `handlers/staff/FreezeHandler.java` | 11 | 0 | 1 | 10 | 0 | 0 | 0 |
| `me.qiooip.lazarus.scoreboard.ScoreboardManager` | `scoreboard/ScoreboardManager.java` | 11 | 0 | 0 | 11 | 0 | 0 | 0 |
| `me.qiooip.lazarus.classes.manager.PvpClassManager` | `classes/manager/PvpClassManager.java` | 9 | 0 | 0 | 9 | 0 | 0 | 0 |
| `me.qiooip.lazarus.handlers.BorderHandler` | `handlers/BorderHandler.java` | 8 | 0 | 0 | 5 | 0 | 0 | 3 |
| `me.qiooip.lazarus.handlers.timer.CombatTagHandler` | `handlers/timer/CombatTagHandler.java` | 8 | 1 | 0 | 6 | 1 | 0 | 0 |
| `me.qiooip.lazarus.handlers.timer.SotwHandler` | `handlers/timer/SotwHandler.java` | 8 | 0 | 2 | 5 | 1 | 0 | 0 |
| `me.qiooip.lazarus.selection.SelectionManager` | `selection/SelectionManager.java` | 8 | 1 | 0 | 7 | 0 | 0 | 0 |
| `me.qiooip.lazarus.games.conquest.ConquestManager` | `games/conquest/ConquestManager.java` | 7 | 0 | 0 | 5 | 0 | 0 | 2 |
| `me.qiooip.lazarus.modules.display.tab.TabService` | `modules/display/tab/TabService.java` | 6 | 0 | 0 | 6 | 0 | 0 | 0 |
| `me.qiooip.lazarus.abilities.type.InvisibilityAbility` | `abilities/type/InvisibilityAbility.java` | 5 | 0 | 0 | 5 | 0 | 0 | 0 |
| `me.qiooip.lazarus.classes.Archer` | `classes/Archer.java` | 5 | 0 | 0 | 4 | 0 | 1 | 0 |
| `me.qiooip.lazarus.games.koth.KothManager` | `games/koth/KothManager.java` | 5 | 0 | 0 | 3 | 0 | 0 | 2 |
| `me.qiooip.lazarus.handlers.InventoryHandler` | `handlers/InventoryHandler.java` | 5 | 0 | 0 | 5 | 0 | 0 | 0 |
| `me.qiooip.lazarus.handlers.block.SubclaimHandler` | `handlers/block/SubclaimHandler.java` | 5 | 0 | 0 | 5 | 0 | 0 | 0 |
| `me.qiooip.lazarus.handlers.leaderboard.LeaderboardHandler` | `handlers/leaderboard/LeaderboardHandler.java` | 5 | 0 | 0 | 5 | 0 | 0 | 0 |
| `me.qiooip.lazarus.handlers.timer.EnderPearlHandler` | `handlers/timer/EnderPearlHandler.java` | 5 | 0 | 0 | 3 | 1 | 0 | 1 |
| `me.qiooip.lazarus.kits.KitsManager` | `kits/KitsManager.java` | 5 | 0 | 1 | 4 | 0 | 0 | 0 |

## Eventos disparados manualmente (`Bukkit.getPluginManager().callEvent`)

Hay 49 usos de `Bukkit.getPluginManager().callEvent(this)` en el código, todos dentro del constructor de su propia clase de evento. No existe ningún `callEvent` directo fuera de los constructores. Por tanto, **todo evento custom se dispara al construirse con `new`**, de forma síncrona en el hilo que construye el objeto.

- Clases de evento que llaman a `callEvent` en su constructor: **49**.
- Eventos con al menos un sitio de instanciación: **48**.
- Sitios totales `new <Evento>(...)`: **82**.
- `PlayerFocusedEvent` define el `callEvent` en su constructor, pero no tiene ningún `new PlayerFocusedEvent(...)` en el código: evento sin emisor visible.
- `FactionEvent` es la clase base abstracta y no dispara eventos por sí misma.

| Evento | FQN | Constructor con `callEvent` | Sitios de instanciación (`new`) | Nº |
|---|---|---|---|---:|
| `AbilityActivatedEvent` | `me.qiooip.lazarus.abilities.event.AbilityActivatedEvent` | `abilities/event/AbilityActivatedEvent.java:30` | `abilities/AbilitiesManager.java:171,226` | 2 |
| `CombatLoggerSpawnEvent` | `me.qiooip.lazarus.handlers.event.CombatLoggerSpawnEvent` | `handlers/event/CombatLoggerSpawnEvent.java:20` | `handlers/logger/CombatLoggerHandler.java:72` | 1 |
| `ConquestCappedEvent` | `me.qiooip.lazarus.games.conquest.event.ConquestCappedEvent` | `games/conquest/event/ConquestCappedEvent.java:25` | `games/conquest/RunningConquest.java:95` | 1 |
| `ConquestStartEvent` | `me.qiooip.lazarus.games.conquest.event.ConquestStartEvent` | `games/conquest/event/ConquestStartEvent.java:19` | `games/conquest/ConquestManager.java:94` | 1 |
| `ConquestStopEvent` | `me.qiooip.lazarus.games.conquest.event.ConquestStopEvent` | `games/conquest/event/ConquestStopEvent.java:14` | `games/conquest/ConquestManager.java:110` | 1 |
| `DtcDestroyedEvent` | `me.qiooip.lazarus.games.dtc.event.DtcDestroyedEvent` | `games/dtc/event/DtcDestroyedEvent.java:21` | `games/dtc/DtcManager.java:97` | 1 |
| `DtcStartEvent` | `me.qiooip.lazarus.games.dtc.event.DtcStartEvent` | `games/dtc/event/DtcStartEvent.java:18` | `games/dtc/DtcManager.java:82` | 1 |
| `DtcStopEvent` | `me.qiooip.lazarus.games.dtc.event.DtcStopEvent` | `games/dtc/event/DtcStopEvent.java:18` | `games/dtc/DtcManager.java:95` | 1 |
| `ExitSetEvent` | `me.qiooip.lazarus.handlers.event.ExitSetEvent` | `handlers/event/ExitSetEvent.java:25` | `commands/staff/SetExitCommand.java:46` | 1 |
| `FactionChatEvent` | `me.qiooip.lazarus.factions.event.FactionChatEvent` | `factions/event/FactionChatEvent.java:23` | `factions/commands/player/ChatCommand.java:56`<br>`factions/listeners/PlayerEventListener.java:272` | 2 |
| `FactionClaimChangeEvent` | `me.qiooip.lazarus.factions.event.FactionClaimChangeEvent` | `factions/event/FactionClaimChangeEvent.java:25` | `factions/claim/ClaimManager.java:163,176,192` | 3 |
| `FactionCreateEvent` | `me.qiooip.lazarus.factions.event.FactionCreateEvent` | `factions/event/FactionCreateEvent.java:22` | `factions/FactionsManager.java:397,417` | 2 |
| `FactionDataChangeEvent` | `me.qiooip.lazarus.factions.event.FactionDataChangeEvent` | `factions/event/FactionDataChangeEvent.java:23` | `factions/type/PlayerFaction.java:266,279,305,314` | 4 |
| `FactionDisbandEvent` | `me.qiooip.lazarus.factions.event.FactionDisbandEvent` | `factions/event/FactionDisbandEvent.java:21` | `factions/FactionsManager.java:442` | 1 |
| `FactionDtrChangeEvent` | `me.qiooip.lazarus.factions.event.FactionDtrChangeEvent` | `factions/event/FactionDtrChangeEvent.java:22` | `factions/type/PlayerFaction.java:224` | 1 |
| `FactionFocusedEvent` | `me.qiooip.lazarus.factions.event.FactionFocusedEvent` | `factions/event/FactionFocusedEvent.java:19` | `factions/type/PlayerFaction.java:329,370` | 2 |
| `FactionRallyEvent` | `me.qiooip.lazarus.factions.event.FactionRallyEvent` | `factions/event/FactionRallyEvent.java:24` | `factions/commands/player/RallyCommand.java:45`<br>`factions/commands/player/RemoveRallyCommand.java:38` | 2 |
| `FactionRelationChangeEvent` | `me.qiooip.lazarus.factions.event.FactionRelationChangeEvent` | `factions/event/FactionRelationChangeEvent.java:25` | `factions/FactionsManager.java:376,388` | 2 |
| `FactionRenameEvent` | `me.qiooip.lazarus.factions.event.FactionRenameEvent` | `factions/event/FactionRenameEvent.java:25` | `factions/Faction.java:43` | 1 |
| `FactionSetHomeEvent` | `me.qiooip.lazarus.factions.event.FactionSetHomeEvent` | `factions/event/FactionSetHomeEvent.java:21` | `factions/commands/player/SetHomeCommand.java:49` | 1 |
| `FactionUnfocusedEvent` | `me.qiooip.lazarus.factions.event.FactionUnfocusedEvent` | `factions/event/FactionUnfocusedEvent.java:22` | `factions/type/PlayerFaction.java:387` | 1 |
| `FreezePlayerEvent` | `me.qiooip.lazarus.handlers.event.freeze.FreezePlayerEvent` | `handlers/event/freeze/FreezePlayerEvent.java:27` | `handlers/staff/FreezeHandler.java:62,110` | 2 |
| `KingKilledEvent` | `me.qiooip.lazarus.games.king.event.KingKilledEvent` | `games/king/event/KingKilledEvent.java:21` | `games/king/KillTheKingManager.java:139` | 1 |
| `KothCappedEvent` | `me.qiooip.lazarus.games.koth.event.KothCappedEvent` | `games/koth/event/KothCappedEvent.java:22` | `games/koth/RunningKoth.java:63` | 1 |
| `KothKnockedEvent` | `me.qiooip.lazarus.games.koth.event.KothKnockedEvent` | `games/koth/event/KothKnockedEvent.java:24` | `games/koth/RunningKoth.java:97` | 1 |
| `KothStartEvent` | `me.qiooip.lazarus.games.koth.event.KothStartEvent` | `games/koth/event/KothStartEvent.java:19` | `games/koth/KothManager.java:158` | 1 |
| `KothStartedCappingEvent` | `me.qiooip.lazarus.games.koth.event.KothStartedCappingEvent` | `games/koth/event/KothStartedCappingEvent.java:22` | `games/koth/RunningKoth.java:81` | 1 |
| `KothStopEvent` | `me.qiooip.lazarus.games.koth.event.KothStopEvent` | `games/koth/event/KothStopEvent.java:19` | `games/koth/KothManager.java:166` | 1 |
| `LazarusKickEvent` | `me.qiooip.lazarus.handlers.event.LazarusKickEvent` | `handlers/event/LazarusKickEvent.java:24` | `commands/base/KickallCommand.java:31`<br>`deathban/DeathbanManager.java:324`<br>`handlers/staff/RebootHandler.java:81`<br>`timer/scoreboard/LogoutTimer.java:31` | 4 |
| `LeaderboardUpdateEvent` | `me.qiooip.lazarus.handlers.leaderboard.event.LeaderboardUpdateEvent` | `handlers/leaderboard/event/LeaderboardUpdateEvent.java:18` | `handlers/leaderboard/LeaderboardHandler.java:103,178` | 2 |
| `PlayerDeathbanEvent` | `me.qiooip.lazarus.deathban.event.PlayerDeathbanEvent` | `deathban/event/PlayerDeathbanEvent.java:19` | `deathban/DeathbanManager.java:300` | 1 |
| `PlayerFocusedEvent` | `me.qiooip.lazarus.factions.event.PlayerFocusedEvent` | `factions/event/PlayerFocusedEvent.java:19` | — (sin emisor) | 0 |
| `PlayerJoinFactionEvent` | `me.qiooip.lazarus.factions.event.PlayerJoinFactionEvent` | `factions/event/PlayerJoinFactionEvent.java:21` | `factions/FactionsManager.java:334,405` | 2 |
| `PlayerLeaveFactionEvent` | `me.qiooip.lazarus.factions.event.PlayerLeaveFactionEvent` | `factions/event/PlayerLeaveFactionEvent.java:23` | `factions/FactionsManager.java:352,365,456` | 3 |
| `PlayerUnfocusedEvent` | `me.qiooip.lazarus.factions.event.PlayerUnfocusedEvent` | `factions/event/PlayerUnfocusedEvent.java:22` | `factions/type/PlayerFaction.java:346` | 1 |
| `PlayerUsernameChangeEvent` | `me.qiooip.lazarus.userdata.event.PlayerUsernameChangeEvent` | `userdata/event/PlayerUsernameChangeEvent.java:20` | `userdata/UserdataManager.java:111` | 1 |
| `ProjectileAbilityActivatedEvent` | `me.qiooip.lazarus.abilities.event.ProjectileAbilityActivatedEvent` | `abilities/event/ProjectileAbilityActivatedEvent.java:28` | `abilities/type/AggressivePearlAbility.java:87`<br>`abilities/type/ScramblerAbility.java:76`<br>`abilities/type/SwitcherAbility.java:93`<br>`abilities/type/WebGunAbility.java:86` | 4 |
| `PvpClassEquipEvent` | `me.qiooip.lazarus.classes.event.PvpClassEquipEvent` | `classes/event/PvpClassEquipEvent.java:26` | `classes/manager/PvpClass.java:88` | 1 |
| `PvpClassUnequipEvent` | `me.qiooip.lazarus.classes.event.PvpClassUnequipEvent` | `classes/event/PvpClassUnequipEvent.java:23` | `classes/manager/PvpClass.java:120` | 1 |
| `ScheduleClearEvent` | `me.qiooip.lazarus.games.schedule.event.ScheduleClearEvent` | `games/schedule/event/ScheduleClearEvent.java:12` | `games/schedule/ScheduleManager.java:217` | 1 |
| `ScheduleCreateEvent` | `me.qiooip.lazarus.games.schedule.event.ScheduleCreateEvent` | `games/schedule/event/ScheduleCreateEvent.java:18` | `games/schedule/ScheduleManager.java:149` | 1 |
| `ScheduleDeleteEvent` | `me.qiooip.lazarus.games.schedule.event.ScheduleDeleteEvent` | `games/schedule/event/ScheduleDeleteEvent.java:18` | `games/schedule/ScheduleManager.java:169` | 1 |
| `SpawnSetEvent` | `me.qiooip.lazarus.handlers.event.SpawnSetEvent` | `handlers/event/SpawnSetEvent.java:25` | `commands/staff/SetSpawnCommand.java:59` | 1 |
| `StaffModeToggleEvent` | `me.qiooip.lazarus.staffmode.event.StaffModeToggleEvent` | `staffmode/event/StaffModeToggleEvent.java:21` | `staffmode/StaffModeManager.java:122,135` | 2 |
| `TimerActivateEvent` | `me.qiooip.lazarus.timer.event.TimerActivateEvent` | `timer/event/TimerActivateEvent.java:28` | `timer/type/PlayerTimer.java:85,106`<br>`timer/type/SystemTimer.java:60,69` | 4 |
| `TimerCancelEvent` | `me.qiooip.lazarus.timer.event.TimerCancelEvent` | `timer/event/TimerCancelEvent.java:23` | `timer/type/PlayerTimer.java:119`<br>`timer/type/SystemTimer.java:78` | 2 |
| `TimerExpireEvent` | `me.qiooip.lazarus.timer.event.TimerExpireEvent` | `timer/event/TimerExpireEvent.java:23` | `timer/type/PlayerTimer.java:165,178`<br>`timer/type/SystemTimer.java:109,122` | 4 |
| `UnfreezePlayerEvent` | `me.qiooip.lazarus.handlers.event.freeze.UnfreezePlayerEvent` | `handlers/event/freeze/UnfreezePlayerEvent.java:27` | `handlers/staff/FreezeHandler.java:82,135` | 2 |
| `UserdataValueChangeEvent` | `me.qiooip.lazarus.userdata.event.UserdataValueChangeEvent` | `userdata/event/UserdataValueChangeEvent.java:23` | `userdata/Userdata.java:75,89,103,108` | 4 |

Hilos de disparo relevantes de estos eventos (ver `tasks-and-async.md`):
- `TimerActivateEvent` y `TimerCancelEvent` se construyen en el hilo llamador (habitualmente el hilo principal); `TimerExpireEvent` se construye desde el hilo del `ScheduledThreadPoolExecutor` de `TimerManager` (`timer/type/PlayerTimer.java:163,176` y `timer/type/SystemTimer.java:107,120`).
- `FactionDtrChangeEvent` puede construirse desde `Tasks.async` en la regeneración de DTR (`timer/cooldown/DtrRegenTimer.java:60-63` → `factions/type/PlayerFaction.java:224`).
- `FactionChatEvent` se construye desde el handler `AsyncPlayerChatEvent` (`factions/listeners/PlayerEventListener.java:272`) y desde el comando de chat de facción (`factions/commands/player/ChatCommand.java:56`).
- `AbilityActivatedEvent` y `ProjectileAbilityActivatedEvent` se construyen desde handlers de interacción/daño y desde abilities (`abilities/AbilitiesManager.java:171,226`, `abilities/type/*.java`).
- `LeaderboardUpdateEvent` se dispara desde `LeaderboardHandler.java:103,178`; el handler `HologramManager.onLeaderboardUpdate` actualiza el holograma (`hologram/HologramManager.java:305`).

## Notas sobre handlers que cancelan o modifican estado

### Cancelación

- **151 handlers (36.6%)** ejecutan `event.setCancelled(true)` en algún camino; pertenecen a **55 clases**. Ningún handler llama a `event.setCancelled(false)`.
- **151** es el total de handlers con cancelación explícita; el CSV permite filtrar por `description` o cruzar `source_file:line`.

Eventos con más handlers que cancelan:

| Evento | Handlers que cancelan |
|---|---:|
| `PlayerInteractEvent` | 17 |
| `BlockBreakEvent` | 16 |
| `InventoryClickEvent` | 12 |
| `EntityDamageByEntityEvent` | 10 |
| `BlockPlaceEvent` | 9 |
| `PlayerDropItemEvent` | 6 |
| `PlayerPickupItemEvent` | 6 |
| `EntityDamageEvent` | 6 |
| `PlayerTeleportEvent` | 5 |
| `SignChangeEvent` | 4 |
| `CreatureSpawnEvent` | 4 |
| `PlayerCommandPreprocessEvent` | 4 |

### Modificación de datos del evento

Además de cancelar, 39 handlers distintos modifican campos del evento (4 de ellos también cancelan). El desglose por operación detectada en el cuerpo cubre las 39 filas:

| Operación sobre el evento | Handlers | Ejemplos (archivo:línea) |
|---|---:|---|
| `event.setTo(...)` | 8 | `integration/spigot/CustomSpigotListener.java:102`, `handlers/BorderHandler.java:74`, `handlers/BorderHandler.java:97` y 5 más |
| `event.setLine(...)` / `setLines(...)` | 5 | `handlers/DynamicEventHandler.java:252`, `handlers/block/SubclaimHandler.java:140`, `handlers/elevator/SignElevatorHandler.java:103` y 2 más |
| Drops (`event.getDrops()`) | 6 | `games/king/KillTheKingManager.java:131`, `handlers/limiter/EnchantLimiterHandler.java:158`, `handlers/timer/SotwHandler.java:203` y 3 más |
| `event.setDamage(...)` | 3 | `integration/spigot/DefaultSpigotListener.java:59`, `classes/Archer.java:141`, `classes/Rogue.java:125` |
| `event.setUseInteractedBlock/setUseItemInHand(...)` | 4 | `handlers/timer/EnderPearlHandler.java:87`, `handlers/elevator/SignElevatorHandler.java:135`, `abilities/AbilitiesManager.java:154` y 1 más |
| `event.setResult/disallow/allow(...)` | 4 | `deathban/DeathbanManager.java:338`, `userdata/UserdataManager.java:128`, `handlers/DynamicEventHandler.java:317` y 1 más |
| `event.setExpToDrop/DroppedExp/FoodLevel/Saturation/Level(...)` | 3 | `handlers/ExpAmplifierHandler.java:15`, `handlers/ExpAmplifierHandler.java:29`, `handlers/timer/PvpProtHandler.java:122` |
| `event.setDeathMessage(...)` | 2 | `handlers/death/DeathMessageHandler.java:27`, `handlers/death/DeathMessageHandler.java:46` |
| `event.setRespawnLocation(...)` | 1 | `handlers/DynamicEventHandler.java:279` |
| `event.setIntensity(...)` | 1 | `factions/listeners/PlayerEventListener.java:291` |
| `event.setJoinMessage/setQuitMessage(...)` | 2 | `handlers/DynamicEventHandler.java:336`, `handlers/DynamicEventHandler.java:355` |

Otros efectos de estado detectados en los cuerpos (cuenta de handlers):

| Efecto | Handlers | Observación |
|---|---:|---|
| Envío de mensajes/notificaciones (`sendMessage` o `Messages`) | 102 | Retroalimentación al jugador o staff; a menudo precedidos de cancelación. |
| Teletransporte (`teleport(...)`) | 10 | Mueve jugadores en handlers de movimiento, portal, respawn o ascensores. |
| Drops de items (`dropItem...`) | 10 | Suelta cabezas, botellas, carteles o recompensas. |
| Pociones/efectos (`PotionEffect`, `addPotionEffect`, `removePotionEffect`) | 11 | Incluye reaplicación de efectos de clase, limpieza y restauración. |
| Uso de `Tasks.*` | 38 | 19 usan `async`/`asyncLater`/`asyncTimer`; 17 usan `sync` (algunos usan ambos). Ver `tasks-and-async.md`. |
| Uso de `Executor.execute` | 3 | `ScoreboardManager.onPlayerJoin`, `NmsUtils_1_7.onPlayerJoin`, `NmsUtils_1_8.onPlayerJoin`. |

### Patrones de riesgo y observaciones

- **MONITOR no es de solo lectura en 8 handlers**: aunque `MONITOR` se usa convencionalmente para observar, estos handlers cancelan o modifican el evento:

| Handler | Evento | Prioridad | Modificación |
|---|---|---|---|
| `handlers/BorderHandler.java:66` | `PlayerPortalEvent` | `MONITOR` | setCancelled(true) |
| `handlers/BorderHandler.java:74` | `PlayerTeleportEvent` | `MONITOR` | setCancelled(true), setTo(...) |
| `handlers/BorderHandler.java:97` | `PlayerMoveEvent` | `MONITOR` | setTo(from) |
| `handlers/timer/EnderPearlHandler.java:87` | `PlayerInteractEvent` | `MONITOR` | setUseItemInHand(DENY) |
| `handlers/death/DeathMessageHandler.java:46` | `PlayerDeathEvent` | `MONITOR` | setDeathMessage(null) |
| `handlers/chat/ChatHandler.java:131` | `AsyncPlayerChatEvent` | `MONITOR` | setCancelled(true) y reformatea/distribuye |
| `factions/listeners/PlayerEventListener.java:127` | `PlayerMoveEvent` | `MONITOR` | setTo(from) |
| `factions/listeners/PlayerEventListener.java:138` | `PlayerTeleportEvent` | `MONITOR` | setCancelled(true) en negativa de perla |

- **Seis handlers cancelan y además programan trabajo asíncrono/sincronizado**: `handlers/restore/InventoryRestoreManager.java:125`, `staffmode/StaffModeManager.java:285`, `kits/KitsManager.java:300`, `factions/listeners/BlockEventListener.java:265`, `factions/claim/ClaimManager.java:456`, `selection/SelectionManager.java:162`.
- **Handlers con `ignoreCancelled=false` y efectos laterales**: 164 handlers procesan también eventos ya cancelados; destacan los 139 `NORMAL` por defecto y handlers de entrada/salida, muerte, chat y timer que no dependen de cancelación. Revisar en `events.csv` la columna `ignore_cancelled`.
- **Prioridades altas/bajas concentradas**: `AbilitiesManager.onPlayerInteract` y `onEntityDamageByEntity` usan `HIGH`/`HIGHEST` para interceptar items de habilidad; `FreezeHandler`, `StaffModeManager` y `VanishManager` usan `LOWEST` en bloqueos de construcción/daño para ejecutar antes que otras capas. En contraste, `BlockEventListener` usa `HIGH` en `onPlayerInteract` y `BorderHandler` usa `MONITOR` para movimiento/teletransporte/portal, donde ya modifica el resultado.
- **Drops y mensajes de muerte mutados**: seis `EntityDeathEvent`/`PlayerDeathEvent` modifican drops (`KillTheKingManager.java:131`, `EnchantLimiterHandler.java:158`, `SotwHandler.java:203`, `DeathSignHandler.java:60`, `StaffModeManager.java:260`, `SelectionManager.java:189`) y dos `PlayerDeathEvent` modifican el mensaje (`DeathMessageHandler.java:27,46`).
- **Cobertura de eventos custom**: los handlers también escuchan eventos custom disparados por constructores (por ejemplo `FactionClaimChangeEvent`, `FactionDisbandEvent`, `FactionRenameEvent`, `PlayerJoinFactionEvent`, `PlayerLeaveFactionEvent`, `FactionDtrChangeEvent`, `FactionRallyEvent`, `FactionCreateEvent`, `FactionChatEvent`, `TimerActivateEvent/Cancel/Expire`, `AbilityActivatedEvent`, `ProjectileAbilityActivatedEvent`, `LeaderboardUpdateEvent`, `LazarusKickEvent`, `FreezePlayerEvent/UnfreezePlayerEvent`, `StaffModeToggleEvent`, `Schedule*Event`, `Dtc*Event`, `Koth*Event`, `Conquest*Event`, `KingKilledEvent`, `SpawnSetEvent/ExitSetEvent`, `PlayerDeathbanEvent`, `CombatLoggerSpawnEvent`, `PvpClassEquip/UnequipEvent`, `PlayerUsernameChangeEvent`, `UserdataValueChangeEvent`, `LCPlayerRegister/UnregisterEvent`).

