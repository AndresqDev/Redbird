# ADR 0015: corte de KillTheKing

- Estado: aceptada, verificada en servidor real
- Fecha: 2026-12-24

## Contexto

`KillTheKingManager` mantenía el estado activo, el jugador rey, el tiempo de inicio y los listeners de caída de ítem, cambio de hambre y muerte. Al iniciar aplicaba el kit `King` mediante `KitsApi`, anunciaba la ubicación y programaba restricciones; al morir el rey con asesino limpiaba drops, se detenía y disparaba el evento público `KingKilledEvent`, cuyo listener entregaba la recompensa configurada por consola y anunciaba `KING_KING_SLAIN`. También formateaba ubicación, mundo y tiempo transcurrido con `StringUtils`. Los comandos `/killtheking` (`ktk`, `king`) tenían subcomandos `start` y `stop` con validaciones propias y un uso de jugador capturado al construir el ejecutor.

## Decisión

- `modules/king` contiene la API `KingApi`, los puertos `KingMessages`/`KingMessage`, `KingSettings`, `KingBroadcasts`, `KingFormatter`, `KingRewards`, `KingEvents` y `KingPlayers`, el servicio `KingService`, los comandos Bukkit y `KingModule`.
- `KingKilledEvent` permanece congelado en `me.qiooip.lazarus.games.king.event`.
- `Lazarus.getKillTheKingManager()` pasa a devolver `KingApi` y `Lazarus.getKillTheKingModule()` expone el módulo; `ScoreboardUpdaterImpl` consume `KingApi`. El bootstrap crea `KingModule` con `this.kitsApi`, `LegacyKingSettings`, `LegacyKingMessages`, `LegacyKingBroadcasts`, `LegacyKingFormatter`, `LegacyKingRewards`, `LegacyKingEvents`, `LegacyKingPlayers`, `BukkitListenerRegistrar`, `BukkitCommandRegistrar` y `Clock.systemUTC()`.
- `KingService` registra su listener de caída/hambre/muerte y enlaza el listener de `KingKilledEvent` mediante `LegacyKingEvents` al iniciar el módulo; al detenerse desregistra ambos y limpia `active`/`kingPlayer` sin tocar inventario ni emitir avisos. `LegacyKingRewards` despacha los comandos de `KILL_THE_KING.REWARD` por consola si `AUTO_REWARD_ENABLED` está activo, reemplazando `<player>` por el asesino; `LegacyKingFormatter` replica `StringUtils.getLocationNameWithWorld`, `getWorldName`, `getLocationNameWithoutY` y las ramas de tiempo de `getTimeLasted`.
- Los comandos se registran desde `KingModule` como `killtheking` con aliases `ktk` y `king`; conservan permisos (`lazarus.killtheking.{admin,start,stop}`), orden de comprobaciones, prefijo capturado para desconocidos/permisos/jugador ausente, prefijo vivo en los mensajes de subcomandos y la captura del uso de jugador al construir el ejecutor.
- `KingModule` se arranca en la posición del antiguo `killTheKingManager` (después de `DtcModule` y antes de `KothManager`) y se detiene con `core.stop("king")` en `disableGameManagers`; se eliminan `KillTheKingManager` y `games/king/commands/*`.

## Rarezas preservadas

- El listener de caída/hambre/muerte está registrado siempre desde el arranque del módulo aunque no haya rey activo; cada handler comprueba `active` y la UUID del rey. El listener de `KingKilledEvent` se enlaza en el arranque y se desenlaza al detener el módulo; el evento sólo se dispara si el rey activo muere y `Player.getKiller()` no es nulo.
- Al iniciar, `startKillTheKing` activa, fija `startTime`, guarda el jugador, aplica el kit `King` con `KitsApi.applyKit` y anuncia `KING_START_STARTED` con la ubicación formateada. No comprueba si ya estaba activo; el comando `/killtheking start` sí comprueba activo antes de buscar al jugador.
- `start` comprueba primero argumentos vacíos (uso), después estado activo (`ALREADY_RUNNING`) y después `Bukkit.getPlayer(nombre)` (`COMMANDS_PLAYER_NOT_ONLINE`); ignora argumentos extra. `stop` comprueba estado activo, ejecuta `stopKillTheKing(false)` (limpia inventario y armadura) y anuncia `KING_STOP_STOPPED` con el nombre del emisor.
- `stopKillTheKing(true)` (muerte) no limpia inventario ni armadura; desactiva y olvida el rey. Al morir el rey se limpian los drops antes de detenerlo; si hay asesino se dispara `KingKilledEvent`, cuyo listener de recompensas entrega el botín sólo si `AUTO_REWARD_ENABLED` y anuncia las líneas `KING_KING_SLAIN` con `<king>` y `<killer>`.
- La caída de ítem del rey sólo se cancela si está activo, es su UUID y `DENY_ITEM_DROP` está activo; además actualiza el inventario y envía `EXCEPTION_ITEM_DROP_DENY`. El cambio de hambre del rey se cancela siempre que esté activo, independientemente de `DENY_ITEM_DROP`; entidades que no son jugador se ignoran.
- El uso de jugador de `/killtheking` se captura una sola vez al construir el ejecutor (cuando el módulo arranca sin rey, por lo que queda fijado como "not running" aunque el rey esté activo después); el uso de administrador lee `Language.KING_COMMAND_USAGE_ADMIN` en vivo. Los mensajes directos de subcomandos leen `Language.KING_PREFIX` en vivo; desconocidos, permisos y jugador ausente usan el prefijo capturado.
- `getTimeLasted` formatea el tiempo con las mismas ramas heredadas: menos de 60 s usa décimas de segundo redondeadas con sufijo `s` (por ejemplo `60.0s` para 59.999 ms), menos de una hora usa `mm:ss` y el resto `hh:mm:ss`. Los getters de rey asumen estado activo y fallan con NPE si se invocan sin rey, como en el legado.

## Verificación

- `mvn test` en la VPS: **605/605** pruebas verdes (33 nuevas de King; incluye servicio, eventos, comandos, módulo y adaptadores legados).
- JAR de Redbird probado: `sha256 b8a0ea3781b6486c10abb24c5c312dd948fceab9d4538273a8f94714cab13209`.
- Suite `king` (3 escenarios): dorados del legado 6/6 GOLDEN (Paper 42,4 s, Spigot 74,7 s, total 117,1 s), con trazas idénticas entre servidores (`cross-server-diffs: []`).
- Control legado en la VPS: 6/6 PASS en 86,2 s (Paper 42,6 s, Spigot 43,6 s).
- Redbird en la VPS con el JAR anterior: 6/6 PASS en 86,4 s (Paper 42,9 s, Spigot 43,6 s), sin diferencias frente a los dorados.

## Límites conocidos

- No se inspecciona el scoreboard ni el placeholder de tiempo restante; el formateo de duración se cubre en pruebas unitarias del adaptador.
- La muerte sin asesino se cubre en pruebas unitarias; los escenarios reales cubren muerte con asesino, recompensa encendida/apagada, caída de ítem permitida/denegada y hambre.
- El comando `luckperms` de la recompensa por defecto no existe en el fixture; el servidor registra el comando desconocido pero el comando `give` se ejecuta y entrega la cookie, que es lo que fija la traza.
- La caída de ítem y el cambio de hambre se ejercitan con `rbh drop`/`rbh food`, que disparan eventos Bukkit reales sobre el jugador; no se depende del cliente para soltar ítems ni para cambiar el hambre.
