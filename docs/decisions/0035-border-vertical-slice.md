# ADR 0035: corte de Border

- Estado: aceptada, verificada en servidor real
- Fecha: 2026-12-25

## Contexto

`BorderHandler` (en `handlers`, registrado por `HandlerManager` tras `BlockedCommands`) definía `isInsideBorder(Location)` como `Math.abs(location.getBlockX()) <= Config.BORDER_SIZE.get(location.getWorld().getEnvironment()) && Math.abs(location.getBlockZ()) <= border`. Sus listeners con `ignoreCancelled = true`: `CreatureSpawnEvent` cancelaba si la ubicación estaba fuera; `BlockPlaceEvent` y `BlockBreakEvent` cancelaban y enviaban `PREFIX + BORDER_BLOCK_PLACE_DENY`/`BORDER_BLOCK_BREAK_DENY` si el bloque estaba fuera; `PlayerBucketFillEvent` (método legado `onBucketEmpty`) y `PlayerBucketEmptyEvent` cancelaban con `BORDER_BUCKET_FILL_DENY`/`BORDER_BUCKET_EMPTY_DENY` si `getBlockClicked().getLocation()` estaba fuera; `PlayerPortalEvent` (`priority = MONITOR`) cancelaba con `BORDER_TELEPORT_DENY` si `getTo()` estaba fuera; `PlayerTeleportEvent` (`priority = MONITOR`) dejaba pasar si `getTo()` estaba dentro, si `getFrom()` estaba fuera ajustaba una copia de `from`: si `abs(x) > abs(z)` fijaba `x` a `x > 0 ? Math.min(border, x) - 1 : Math.max(border, x) + 1`, si no fijaba `z` análogamente, y llamaba `event.setTo(newTo)`; si `from` estaba dentro cancelaba y enviaba `BORDER_TELEPORT_DENY`; `PlayerMoveEvent` (`priority = MONITOR`) retornaba si `from` y `to` tenían el mismo `blockX`/`blockZ`, dejaba pasar si `to` estaba dentro, y si estaba fuera expulsaba del vehículo (`player.eject()`), revertía `event.setTo(from)` y enviaba `BORDER_REACHED_BORDER`. No tenía estado, comandos, API externa ni `disable()`.

## Decisión

- `modules/border` contiene `BorderSettings`, `BorderMessage`/`BorderMessages`, `BorderService` (implementa `Listener`) y `BorderModule`.
- `BorderService` conserva `isInsideBorder` con coordenadas de bloque y tamaño por entorno leído del puerto, los ocho listeners con sus prioridades (`MONITOR` en portal/teleport/move), mensajes y orden exacto de comprobaciones (incluido el ajuste de `to` clonando `from` y la asimetría de `Math.min`/`Math.max`), y el registro/desregistro único del listener con `start()`/`stop()`.
- Puertos y adaptadores: `LegacyBorderSettings` lee en vivo `Config.BORDER_SIZE.get(environment)`; `LegacyBorderMessages` lee en vivo `Language.PREFIX` y los campos `BORDER_*`.
- `BorderModule` se declara en `Lazarus` antes de `HandlerManager` (después de `blockedCommandsModule`) para registrar sus listeners antes de los handlers legados, preservando la posición temprana que tenía en `HandlerManager`; `startBorderModule()` construye el módulo con los adaptadores y `BukkitListenerRegistrar`; `disableManagers` detiene `core.stop("border")` tras `blockedcommands`. Se elimina `BorderHandler` y su alta en `HandlerManager`; no hay cambios en `CommandManager`.

## Rarezas preservadas

- El interior se calcula con `getBlockX()`/`getBlockZ()` (suelo) y `Math.abs(block) <= border`; por ello una coordenada como `-100.9` tiene bloque `-101` y queda fuera con borde 100 mientras `100.9` tiene bloque `100` y queda dentro. El tamaño depende del entorno del mundo (`OVERWORLD`/`NETHER`/`END`) y se lee en vivo.
- En teletransporte, si el destino está fuera y el origen también, no se cancela: se modifica el destino a una copia del **origen** (no del destino) moviendo sólo el eje dominante (`abs(x) > abs(z)` -> X, si no Z) al valor `border - 1` para origen positivo o `border + 1` para origen no positivo (incluido negativo: `Math.max(border, negativo) + 1 = border + 1`); si el origen está dentro, se cancela y se avisa. Un portal hacia fuera cancela y avisa; hacia dentro no. En movimiento, los cambios dentro del mismo bloque (`blockX`/`blockZ`) se ignoran; si el bloque cambia y el destino está fuera se expulsa al pasajero, se revierte `to` a `from` y se avisa `BORDER_REACHED_BORDER` (incluso si `from` ya estaba fuera).
- Los bloqueos de colocación/rotura usan la ubicación del bloque (no la del jugador), y los de cubo la ubicación de `blockClicked`; los mensajes llevan `Language.PREFIX` vivo. `CreatureSpawnEvent` cancela sin mensaje. `stop()` desregistra una sola vez y tolera paradas repetidas y fallos de arranque; no hay estado persistente.
- En los escenarios reales se fija `WARZONE_RADIUS.OVERWORLD: 8` para que las coordenadas de prueba no caigan en la zona protegida de Warzone (que cancelaba con su propio mensaje) y se usa un borde de 500 (el spawn del mundo está en `z=-387`, dentro) para evitar diferencias de posición inicial entre Paper y Spigot; la rama de ajuste fuera->fuera se cubre con unitarias.

## Verificación

- `mvn test` en la VPS: **1248/1248** pruebas verdes (15 nuevas de Border sobre las 1233 previas).
- JAR de Redbird probado: `sha256 12056cc40c565cd0c48bb44d30b1c258721b0fb05a7ea8694a7b2b4203882901`.
- Suite `border` (2 escenarios): dorados del legado 4/4 GOLDEN en 43,0 s (Paper 21,3 s, Spigot 21,6 s), con trazas idénticas entre servidores (`cross-server-diffs: []`).
- Control legado en la VPS: 4/4 PASS en 43,1 s (Paper 21,1 s, Spigot 22,0 s).
- Redbird en la VPS: 4/4 PASS en 42,7 s (Paper 21,1 s, Spigot 21,5 s), sin diferencias frente a los dorados.

## Límites conocidos

- Los escenarios reales cubren colocación/rotura dentro, en el límite y fuera, mensajes a Admin y Player, teletransporte interior->exterior cancelado con `where` sin cambios, interior->interior permitido y límite del borde; los eventos de criatura, cubo, portal, movimiento, ajuste fuera->fuera (ejes X/Z, signo negativo y empate), cambio de entorno y adaptadores se cubren con unitarias y dobles. El spawn inicial fuera de un borde pequeño produce diferencias de ajuste entre versiones del servidor en el propio legado, por lo que no se fija en dorados.
