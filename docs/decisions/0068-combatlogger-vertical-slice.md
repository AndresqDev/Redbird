# ADR 0068: corte de CombatLogger

- Estado: aceptada, verificada en servidor real
- Fecha: 2026-12-25

## Contexto

`CombatLoggerHandler` se añadía siempre en `HandlerManager` e implementaba `Listener`. En su constructor creaba el mapa `UUID -> CombatLogger` y llamaba a `NmsUtils.getInstance().registerCombatLogger(Config.COMBAT_LOGGER_TYPE)`. En `onPlayerJoin` eliminaba la metadata `"Logout"` con el plugin `Lazarus`, sacaba el logger del mapa por UUID y, si existía, fijaba la salud al `getCombatLoggerHealth()`, teletransportaba al jugador a `getCombatLoggerLocation()`, llamaba a `handleEffectChanges(player)` y ejecutaba `removeCombatLogger()`. `onPlayerQuit` con prioridad `LOWEST` retornaba si `kickAll`, salud `== 0.0` o permiso `lazarus.combatlogger.bypass`; si tenía metadata `"logout"` la eliminaba y retornaba; luego retornaba si `PvpProtTimer.isActive(player)`, si `SotwHandler.isUnderSotwProtection(player)`, si `StaffModeManager.isInStaffModeOrVanished(player)` o si la facción en la ubicación del jugador era `safezone`; finalmente disparaba `CombatLoggerSpawnEvent(player)` y, si no estaba cancelado, guardaba `NmsUtils.spawnCombatLogger(world, player, Config.COMBAT_LOGGER_TYPE)` en el mapa. `disable()` recorría los loggers y llamaba a `removeCombatLogger()` y vaciaba el mapa. `setKickAll(boolean)` era usado por `KickallCommand`, `removeCombatLogger(UUID)` por las clases NMS (`SkeletonCombatLogger_1_7/1_8`, `VillagerCombatLogger_1_7/1_8`) al expirar su tarea o morir, y `Lazarus` exponía `getCombatLoggerHandler()`.

## Decisión

- `modules/combatlogger` contiene `CombatLoggerApi` (`removeCombatLogger`, `setKickAll`), `CombatLoggerHandle` (`removeCombatLogger`, `getCombatLoggerHealth`, `getCombatLoggerLocation`, `handleEffectChanges`), `CombatLoggers` (`registerType`, `spawn`), `CombatLoggerEvents` (`isSpawnCancelled`), `CombatLoggerProtections` (`isZeroHealth`, `isPvpProtectionActive`, `isUnderSotwProtection`, `isInStaffModeOrVanished`, `isSafezone`), `CombatLoggerMetadata` (`removeLoginLogoutMetadata`, `hasLogoutMetadata`, `removeLogoutMetadata`), `CombatLoggerService` (`Listener`) y `CombatLoggerModule`.
- `CombatLoggerService` conserva el orden exacto de `onPlayerJoin`, la cadena de guardas con cortocircuito de `onPlayerQuit` (incluida la comprobación de salud cero y la limpieza de metadata antes de las protecciones), el mapa de handles, la prioridad `LOWEST` en quit y la prioridad normal en join, y `stop()` elimina los handles almacenados, vacía el mapa y desregistra el listener. `start()` registra primero el tipo de logger en NMS y después el listener; ambas operaciones son idempotentes por el flag `started`.
- Adaptadores: `LegacyCombatLoggers` registra/crea mediante `NmsUtils` con `Config.COMBAT_LOGGER_TYPE` y envuelve el `CombatLogger` legado en un `LegacyHandle`; `LegacyCombatLoggerEvents` dispara `CombatLoggerSpawnEvent`; `LegacyCombatLoggerProtections` usa `Player.getHealth() == 0.0`, `PvpProtTimer`, `SotwHandler.isUnderSotwProtection`, `StaffModeManager.isInStaffModeOrVanished` y `ClaimManager.getFactionAt(...).isSafezone()`; `LegacyCombatLoggerMetadata` usa `Lazarus.getInstance()` como plugin de metadata (`"Logout"`/`"logout"`).
- `CombatLoggerModule` delega API y ciclo de vida. En `Lazarus` se declara `combatLoggerModule` inmediatamente antes de `handlerManager` (tras `minecartElevatorModule`) para registrar el listener justo antes de los handlers legados restantes, se construye con los adaptadores y `BukkitListenerRegistrar`, `combatLoggerHandler` pasa a tipo `CombatLoggerApi` y `disableManagers` ejecuta `core.stop("combatlogger")` antes de `handlerManager.disable()`. Se elimina `CombatLoggerHandler` de `HandlerManager` y se borra la clase; se conservan `CombatLogger` y `CombatLoggerType` porque los usan las clases NMS y `Config`.

## Rarezas preservadas

- La salud cero se comprueba como `player.getHealth() == 0.0` a través del puerto `CombatLoggerProtections.isZeroHealth` (necesario además para evitar el fallo de Mockito con el getter duplicado `double`/`int` en la API Spigot compile-time); el orden `kickAll -> salud cero -> bypass -> metadata logout -> pvp -> sotw -> staff/vanish -> safezone -> evento` se mantiene con cortocircuito en cada paso. Un jugador con metadata `"logout"` solo la elimina y no genera logger; la metadata `"Logout"` se elimina siempre al entrar, incluso sin logger almacenado.
- `removeCombatLogger(UUID)` extrae y devuelve el handle del mapa (o `null`); las clases NMS lo usan al expirar el logger y para retirarlo. Si el handle ya fue retirado externamente, un join posterior limpia la metadata `"Logout"` pero no restaura salud/posición ni llama al handle. Si el evento `CombatLoggerSpawnEvent` está cancelado no se llama a `spawn` ni se guarda entrada.
- `stop()` itera los valores almacenados y llama a `removeCombatLogger()` antes de desregistrar; si nunca se llamó a `start()` no hace nada. Los handles envueltos delegan las cuatro operaciones en el `CombatLogger` legado y `spawn` devuelve `null` si NMS devuelve `null`.
- El logger real es un esqueleto (`SKELETON` por defecto) con nombre visible `§7(CombatLogger) §c<player>`; la tarea NMS de `COMBAT_LOGGER.TIME` llama al `removeCombatLogger(UUID)` del API y elimina la entidad. En el rejoin, el jugador conserva la salud almacenada y la ubicación del logger, y la entidad desaparece.
- Con `kickAll` activo (por `/kickall`), el quit de los jugadores expulsados no crea logger; al terminar el comando se restablece `kickAll=false`. El path de metadata `"logout"` y el evento cancelado se cubren en unitarias; en real se cubre el evento normal, expiración, rejoin, `/kickall` y la supresión por protección PvP hasta `/pvp enable`.

## Verificación

- `mvn test` en la VPS: **1923/1923** pruebas verdes (24 nuevas de CombatLogger sobre las 1899 previas).
- JAR de Redbird probado: `sha256 7b3ff6b56c4ec9f5ff557b1c254c3c6ea0f2a4d06b534a010f90b67a41a469ed`.
- Suite `combatlogger` (3 escenarios): dorados del legado 6/6 GOLDEN en 69,9 s (Paper 34,6 s, Spigot 35,2 s), con trazas idénticas entre servidores (`cross-server-diffs: []`).
- Control legado en la VPS: 6/6 PASS en 69,2 s (Paper 33,9 s, Spigot 35,3 s).
- Redbird en la VPS: 6/6 PASS en 70,9 s (Paper 34,8 s, Spigot 36,1 s), sin diferencias frente a los dorados.

## Límites conocidos

- Los escenarios reales cubren el spawn de esqueleto con nombre visible al salir en arena sin protecciones, la eliminación automática a los 2 s (`COMBAT_LOGGER.TIME: 2`), la salud 15.0 y posición restauradas al rejoin con retirada del esqueleto, `/kickall` sin logger, y la supresión por protección PvP activa con `/pvp enable` permitiendo después el spawn. El path de metadata `"logout"`, salud cero, bypass, sotw, staff/vanish, safezone, evento cancelado, `VILLAGER`, efectos de pociones, muerte del logger NMS y NMS `removeCombatLogger` se cubren en unitarias con dobles; el adaptador `isZeroHealth` delega en `Player.getHealth()` real en servidor.
