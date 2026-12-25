# ADR 0014: corte de DTC

- Estado: aceptada, verificada en servidor real
- Fecha: 2026-12-24

## Contexto

`DtcManager` mezclaba el estado del núcleo DTC (`DtcData`), la persistencia `games/dtc.json`, los comandos `/dtc` (`area`, `info`, `loot`, `set`, `sethealth`, `start`, `stop`, `teleport`), el listener de ruptura del núcleo y el listener de recompensas `DtcEventListener`. Dependía de `ClaimManager`/`SelectionManager`, `LootManager`, `FactionsManager`, `Messages`, `StringUtils`, `FileUtils` y los eventos públicos `DtcStartEvent`, `DtcStopEvent` y `DtcDestroyedEvent`. El modelo `DtcData` se serializa con el Gson del plugin y el adaptador global de `Location`.

## Decisión

- `modules/dtc` contiene la API `DtcApi`, los puertos `DtcMessages`/`DtcMessage`, `DtcSettings`, `DtcBroadcasts`, `DtcLocationFormatter`, `DtcEvents`, `DtcRewards`, `DtcSelection` y `DtcLoot`, el almacenamiento `DtcRepository`/`DtcJsonCodec`/`JsonDtcRepository`, el servicio `DtcService`, los comandos Bukkit y `DtcModule`.
- `DtcData` y los eventos públicos `DtcStartEvent`, `DtcStopEvent` y `DtcDestroyedEvent` permanecen congelados en `me.qiooip.lazarus.games.dtc` y `me.qiooip.lazarus.games.dtc.event`.
- `Lazarus.getDtcManager()` pasa a devolver `DtcApi` y `Lazarus.getDtcModule()` expone el módulo; `WaypointManager` y `ScoreboardUpdaterImpl` consumen `DtcApi`. El bootstrap crea `JsonDtcRepository` sobre `Config.GAMES_DIR/dtc.json` con `LegacyDtcJsonCodec`, `LegacyDtcSettings`, `LegacyDtcMessages`, `LegacyDtcBroadcasts`, `LegacyDtcLocationFormatter`, `LegacyDtcEvents`, `LegacyDtcRewards`, `LegacyDtcSelection`, `LegacyDtcLoot`, `BukkitListenerRegistrar`, `BukkitCommandRegistrar` y `Clock.systemUTC()`.
- `LegacyDtcJsonCodec` usa el Gson del plugin y `DtcData.class`; `LegacyDtcEvents` dispara los eventos congelados y registra el listener de recompensas a través de `ListenerRegistrar`; `LegacyDtcRewards` entrega el loot `DTC` y suma `Config.FACTION_TOP_DTC_DESTROY` a la facción del ganador si existe; `LegacyDtcSelection` replica la comprobación de selección `SYSTEM_CLAIM`, solapamiento y alta de claim de la facción `DTC`; `LegacyDtcLoot` abre el inventario de loot `DTC`.
- `JsonDtcRepository` reproduce `FileUtils.getOrCreateFile`, `readWholeFile` y `writeString`: crea el archivo vacío al cargar, elimina saltos de línea al leer, escribe UTF-8 y registra las mismas excepciones; un archivo vacío produce un `DtcData` nuevo.
- `DtcService` replica el estado activo, el bloque de obsidiana al iniciar, el bloque de aire al parar, las rupturas restantes, el mensaje de salud por intervalo, la victoria con sonido/mensaje/evento/recompensa, el alta/baja dinámica del listener de bloques y el guardado al deshabilitar el módulo.
- Los comandos se registran desde `DtcModule` como `dtc` con alias `destroythecore` y las mismas reglas de uso, permisos, `playerOnly`, orden de validaciones, aliases y tab completion; `DtcCommandExecutor` captura el prefijo al construirse mientras los subcomandos leen `Language.DTC_PREFIX` en vivo.
- `DtcModule` se arranca en la posición del antiguo `DtcManager` (después de `EnderDragonManager` y antes de `KillTheKingManager`) y se detiene con `core.stop("dtc")` en `disableGameManagers`; se eliminan `DtcManager`, `DtcEventListener` y `games/dtc/commands/*`, y `Lazarus` deja de declarar `dtcCommandExecutor`.

## Rarezas preservadas

- `games/dtc.json` sólo se escribe al deshabilitar el módulo: `/dtc set`, `start`, `stop`, `sethealth` y las rupturas mutan memoria y no guardan. Un archivo de 0 bytes carga un `DtcData` nuevo con `location=null`; un archivo con `null` deja `dtcData` nulo y el siguiente guardado no escribe nada; al guardar con `location=null` se serializa `{"location": null}`.
- `breaksLeft` y `startTime` son `transient`: el estado activo no se persiste. Al deshabilitar con DTC activo se guarda primero y después se ejecuta `stopDtc(null)` (bloque a aire, baja del listener y `DtcStopEvent`), por lo que el archivo conserva la ubicación aunque el bloque ya no exista.
- `startDtc` exige ubicación; si falta responde `START_NOT_SETUP`. Si existe, registra el listener del manager sin comprobar si ya estaba activo, activa el estado, convierte el bloque en obsidiana, fija `breaksLeft` y `startTime`, dispara `DtcStartEvent` y anuncia las líneas `DTC_START_STARTED` con ubicación y cantidad. `/dtc start` sin argumentos usa `DTC.CORE_BREAKS`; con argumento valida entero y pasa el valor crudo (incluidos `0` y negativos). Con DTC activo `/dtc start` responde `ALREADY_RUNNING` antes de validar argumentos.
- `stopDtc` desactiva, pone el bloque a aire, quita el listener y dispara `DtcStopEvent` si el ganador es nulo o `DtcDestroyedEvent` si hay ganador. El listener de recompensas reacciona al evento destruido: entrega el loot `DTC` y suma puntos de facción cuando el ganador pertenece a una facción de jugador. El comando `/dtc stop` emite el broadcast `STOPPED` después de disparar el evento.
- El listener de bloques compara la ubicación exacta del bloque con la ubicación del núcleo; al coincidir cancela siempre el evento y decrementa `breaksLeft`. Si el resultado es `<= 0`, reproduce `Sound.WITHER_DEATH` en el núcleo, emite `DTC_DESTROYED` con la duración `startTime`→ahora formateada por `StringUtils.formatDurationWords` y llama a `stopDtc(winner)`. Si no, y `DTC.BREAK_MESSAGE_INTERVAL` no es cero, emite el mensaje de salud cuando `breaksLeft % intervalo == 0`.
- `sethealth` comprueba uso vacío, después estado activo y sólo entonces el número; usa `Math.max(1, Math.abs(valor))` y anuncia el valor normalizado. `info` muestra siempre `DTC.CORE_BREAKS` configurado, no las rupturas restantes actuales.
- `set` exige mirar un bloque de obsidiana a 5 bloques (`getTargetBlock`); si no está activo convierte el bloque en aire, y si está activo lo conserva. `teleport` ignora argumentos y teletransporta a la ubicación del núcleo con `+0.5`, `+2`, `+0.5`; `loot` es sólo para jugadores y abre el inventario `DTC`; `area` usa el proceso de selección `SYSTEM_CLAIM` y el claim de la facción `DTC`.
- El ejecutor comprueba `playerOnly` con `sender instanceof ConsoleCommandSender` antes que el permiso; un emisor RCON (`RemoteConsoleCommandSender`) no implementa `ConsoleCommandSender`, rareza heredada que puede provocar el mismo fallo al invocar subcomandos de jugador desde RCON. Los subcomandos ignoran argumentos extra salvo donde se indica; `tabComplete` sólo responde para un argumento y filtra por permiso.

## Verificación

- `mvn test` en la VPS: **572/572** pruebas verdes (48 nuevas de DTC; incluye servicio, eventos, comandos, repositorio/codec, módulo y adaptadores legados).
- JAR de Redbird probado: `sha256 e23481ffbf5135795b4d7426a2d9c9e141c252c2b0b477bfced42a46b2af1045`.
- Suite `dtc` (3 escenarios): dorados del legado 6/6 GOLDEN (Paper 69,5 s, Spigot 103,4 s, total 172,9 s), con trazas idénticas entre servidores (`cross-server-diffs: []`).
- Control legado en la VPS: 6/6 PASS en 141,6 s (Paper 69,5 s, Spigot 72,1 s).
- Redbird en la VPS con el JAR anterior: 6/6 PASS en 142,6 s (Paper 69,8 s, Spigot 72,8 s), sin diferencias frente a los dorados.

## Límites conocidos

- La creación completa de área DTC requiere el proceso de selección de dos posiciones; los escenarios reales cubren el inicio del proceso y los mensajes, mientras que los resultados `POSITIONS_MISSING`, `OVERLAPPING`, `CLAIM_FAILED` y `CREATED` se cubren con el puerto falso en pruebas unitarias.
- El EOTW y el arranque programado de DTC (`LegacyScheduledEventStarter`/`Schedule`) no se ejercitan en escenarios DTC; el contrato de `DtcApi.startDtc` compila y se prueba en unitarias.
- No se inspecciona el sonido en el cliente ni la puntuación de facción en un escenario con facción de jugador creada; el sonido se verifica en unitarias con un mundo simulado y las recompensas se cubren con adaptadores y pruebas unitarias.
- Los subcomandos `playerOnly` invocados por RCON no se incluyen en escenarios por la excepción heredada de `RemoteConsoleCommandSender`; su comportamiento de consola se cubre con `ConsoleCommandSender` en unitarias.
