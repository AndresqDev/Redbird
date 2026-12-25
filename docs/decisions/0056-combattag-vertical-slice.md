# ADR 0056: corte de CombatTag

- Estado: aceptada, verificada en servidor real
- Fecha: 2026-12-25

## Contexto

`CombatTagHandler` (en `handlers/timer`, registrado por `HandlerManager`) tenía un mapa `UUID -> Long` de retardos de mensaje. `sendDelayedMessage` omitía el mensaje si el UUID tenía un instante futuro y, si no, lo enviaba y guardaba `System.currentTimeMillis() + 3000`. `onEntityDamageByEntity` (`ignoreCancelled=true`, prioridad HIGH) ignoraba entidades no jugadoras; obtenía el atacante con `PlayerUtils.getAttacker(event)` (jugador o tirador de proyectil), retornaba si era nulo, estaba muerto él o la víctima, o si atacante==víctima y causa `FALL`; luego activaba `CombatTagTimer` para atacante y víctima. `onPlayerCommandPreprocess` (`ignoreCancelled=true`) bloqueaba si el jugador estaba activo y el mensaje (minúsculas) empezaba por algún comando de `Config.COMBAT_TAG_DISABLED_COMMANDS` (minúsculas), con mensaje `COMBAT_TAG_COMMAND_DENY`. `onBlockBreak`/`onBlockPlace` (`ignoreCancelled=true`) bloqueaban si activo y el flag respectivo (`Config.COMBAT_TAG_BREAK_BLOCKS`/`PLACE_BLOCKS`) estaba en falso, con `COMBAT_TAG_BLOCK_BREAK_DENY`/`PLACE_DENY`. `onPlayerPortal` (`ignoreCancelled=true`) bloqueaba portales `END_PORTAL` desde mundo NORMAL si `Config.COMBAT_TAG_DISABLE_END_ENTRY`, jugador activo, con mensaje retardado `COMBAT_TAG_END_PORTAL_TELEPORT_DENY`. `onPlayerInteract` (`ignoreCancelled=true`) bloqueaba clic derecho en `ENDER_CHEST` si `Config.COMBAT_TAG_DISABLE_ENDERCHESTS` y jugador activo, con `COMBAT_TAG_ENDERCHEST_DENY`. `onPlayerRespawn` (prioridad LOWEST) cancelaba el timer y `onPlayerQuit` eliminaba el retardo del UUID. Los mensajes usaban `Language.PREFIX`; `disable()` limpiaba el mapa.

## Decisión

- `modules/combattag` contiene `CombatTagApi` (`clear`), `CombatTagSettings`, `CombatTagTimers`, `CombatTagAttackers`, `CombatTagClock`, `CombatTagMessage`/`CombatTagMessages`; `CombatTagService` (implementa `CombatTagApi` y `Listener`); y `CombatTagModule`.
- `CombatTagService` conserva anotaciones/prioridades, el mapa de retardos (`currentTimeMillis + 3000`) y su limpieza en `clear()`/`stop()`/salida, el orden de guardas, la activación de timer sólo tras pasar las guardas, los flags/mensajes en vivo y el uso de `PlayerUtils.getAttacker` a través de puerto.
- Adaptadores: `LegacyCombatTagSettings` lee `Config.COMBAT_TAG_*`; `LegacyCombatTagTimers` delega en `TimerManager.getCombatTagTimer()` (`isActive`, `activate`, `cancel`); `LegacyCombatTagAttackers` delega en `PlayerUtils.getAttacker`; `LegacyCombatTagClock` usa `System.currentTimeMillis()`; `LegacyCombatTagMessages` lee `Language.PREFIX` y los cinco mensajes `COMBAT_TAG_*` en vivo.
- `CombatTagModule` arranca/parada el servicio; no registra comandos. En `Lazarus` se añade `combatTagModule` después de `killstreakModule` y antes de `handlerManager`; `startCombatTagModule()` construye el módulo con adaptadores y `BukkitListenerRegistrar`, y `disableManagers` ejecuta `core.stop("combattag")` tras `killstreak`. Se elimina `CombatTagHandler` de `HandlerManager` y se borra la clase legada; no había campo/getter ni comando asociado.

## Rarezas preservadas

- El tag se activa para atacante y víctima en daño jugador/proyectil de jugador si ambos vivos y no es auto-daño por caída; los mensajes de bloqueo usan el prefijo de `Language`; el bloqueo de comandos compara en minúsculas el prefijo del mensaje con la lista configurada. El bloqueo de portal END sólo aplica desde mundo NORMAL, con causa exacta `END_PORTAL`, flag activo y tag activo, y su mensaje se somete al retardo de 3 s por UUID; el resto de bloqueos no se retardan. El clic derecho en cofre de ender sólo se bloquea con flag activo, tag activo y tipo `ENDER_CHEST`; clic izquierdo u otros bloques no. El respawn cancela siempre el timer del jugador (incluso si no estaba activo, el adaptador llama a `cancel`); la salida elimina el retardo del UUID. Los flags y mensajes se leen en cada evento; no hay estado persistente, timers propios ni comandos.
- En el escenario real, tras `rbh attack` ambos quedan etiquetados; el respawn de la víctima limpia su tag y permite interactuar con el cofre de ender, mientras el atacante sigue bloqueado en comando `/spawn`, cofre, rotura y colocación; con flags permisivos las acciones se permiten.

## Verificación

- `mvn test` en la VPS: **1686/1686** pruebas verdes (15 nuevas de CombatTag sobre las 1671 previas).
- JAR de Redbird probado: `sha256 7224536da8e24a38b553568cefc489fdefff6354dbdb97e05c1a8ce1156b3c4b`.
- Suite `combattag` (2 escenarios): dorados del legado 4/4 GOLDEN en 35,3 s (Paper 17,2 s, Spigot 18,0 s), con trazas idénticas entre servidores (`cross-server-diffs: []`).
- Control legado en la VPS: 4/4 PASS en 34,8 s (Paper 17,3 s, Spigot 17,6 s).
- Redbird en la VPS: 4/4 PASS en 36,0 s (Paper 17,7 s, Spigot 18,3 s), sin diferencias frente a los dorados. Los escenarios confirman tag tras ataque, respawn que lo limpia, denegación de cofre/rotura/colocación/`/spawn` con flags restrictivos y permisividad con flags desactivados.

## Límites conocidos

- Los escenarios reales cubren ataque que etiqueta a ambos, respawn que limpia el tag de la víctima, denegación de cofre de ender/rotura/colocación/comando `/spawn` con flags restrictivos y permisividad con flags desactivados; las ramas de daño/proyectil/muertos/auto-caída, retardo de 3 s del portal End, otros bloques/acciones, limpieza por salida y adaptadores se cubren en unitarias con dobles. El arnés usa `rbh attack`, `setblock`, `interact`, `break`, `place`, `respawn` existentes; no se simula portal End ni paso del temporizador de 30 s en servidor real.
