# ADR 0044: corte de Purge

- Estado: aceptada, verificada en servidor real
- Fecha: 2026-12-25

## Contexto

`PurgeHandler` (en `handlers/timer`) no tenía listeners ni estado: `isActive()` consultaba `TimerManager.getPurgeTimer().isActive(PURGE_TIMER)`; `isPreTaskOrActive()` consultaba `timer.isActive()`; `startPrePurgeTask(sender, initialDelay, purgeDuration)` rechazaba con `PREFIX + PURGE_ALREADY_RUNNING` si había tarea/activo, si no llamaba `timer.activate(INITIAL_DELAY, initialDelay, purgeDuration)` y enviaba mediante `Messages.sendMessage` `PURGE_STARTED` con `<time>` formateado por `StringUtils.formatDurationWords(initialDelay * 1000L)`; `startPurge(delay)` activaba `PURGE_TIMER` con `delay` y `-1` y difundía `PURGE_BROADCAST_START`; `stopPurge(sender)` respondía `PREFIX + PURGE_NOT_RUNNING` si no había tarea/activo, o cancelaba el temporizador y difundía `PURGE_BROADCAST_STOP`. `PurgeCommand` extendía `BaseCommand("purge", "lazarus.purge")` (sin `playerOnly`): comprobaba permiso, aceptaba `stop` (1 argumento, sin distinguir mayúsculas) y `start <initialDelay> <duration>` (3 argumentos exactos), parseando ambos con `StringUtils.parseSeconds`; si alguno daba `-1` enviaba `Language.KIT_PREFIX + Language.COMMANDS_INVALID_DURATION` (no `PREFIX`), y en cualquier otro caso enviaba `PURGE_COMMAND_USAGE` línea a línea. Su tabulación heredaba el completado de jugadores de `Command.tabComplete`, filtrado por permiso del comando en el servidor. `PurgeTimer` (sin cambios) guarda el tipo de temporizador, llama en `INITIAL_DELAY` a `Lazarus.getInstance().getPurgeHandler().startPurge(purgeDuration)` y en `PURGE_TIMER` difunde `Language.PURGE_ENDED`; `BlockEventListener` consulta `getPurgeHandler().isActive()`.

## Decisión

- `modules/purge` contiene `PurgeApi`, `PurgeMessage`/`PurgeMessages`, `PurgeFormatter`, `PurgeDurationParser`, `PurgeBroadcasts`, `PurgeTimers` y `PurgeServer`; `PurgeService` (implementa `PurgeApi`); `PurgeCommandHandler`/`PurgeTabCompletion`; y `PurgeModule` (implementa `Module` y `PurgeApi`).
- `PurgeService` conserva el orden y los mensajes exactos (prefijo normal para ya activo/no activo, prefijo de kit sólo en duración inválida, difusión sin prefijo en inicio/parada), el formateo de duraciones, las lecturas en vivo de mensajes/formateador, y no añade estado propio: todo el estado temporal permanece en `PurgeTimer` sin modificar.
- `PurgeCommandHandler` reproduce `BaseCommand` (permiso antes de parsear; sin restricción de consola), `stop`/`start` con comparación sin mayúsculas y aridad exacta, el mensaje de duración inválida con `kitPrefix`, las líneas de uso y el tab completion con filtro de permiso y jugadores visibles ordenados.
- Adaptadores: `LegacyPurgeMessages` lee en vivo `Language.PREFIX`, `Language.KIT_PREFIX`, los campos `PURGE_*`, `COMMANDS_NO_PERMISSION` y `COMMANDS_INVALID_DURATION`, y devuelve `Language.PURGE_COMMAND_USAGE`; `LegacyPurgeFormatter` delega en `StringUtils.formatDurationWords(seconds * 1000L)`; `LegacyPurgeDurationParser` en `StringUtils.parseSeconds`; `LegacyPurgeBroadcasts` en `Messages.sendMessage`; `LegacyPurgeTimers` resuelve `TimerManager.getInstance().getPurgeTimer()` en cada operación y delega `isActive(INITIAL/PURGE)`, `activate` y `cancel`; `LegacyPurgeServer` devuelve `new ArrayList<>(Bukkit.getOnlinePlayers())`.
- `PurgeModule` registra `purge` sin aliases mediante `CommandRegistrar` y delega la API en el servicio. `Lazarus` declara `purgeHandler` como `PurgeApi` (para que `PurgeTimer` y `BlockEventListener` sigan usando `getPurgeHandler()` sin cambios) y `purgeModule` después de `cobwebRemoverModule` y antes de `handlerManager`; `startPurgeModule()` construye el módulo con los adaptadores y `BukkitCommandRegistrar`, asigna ambos campos y `disableManagers` ejecuta `core.stop("purge")` tras `cobwebremover`. Se eliminan `PurgeHandler` de `HandlerManager` y `PurgeCommand` de `CommandManager`, y se borran las clases legadas.

## Rarezas preservadas

- `PurgeCommand` no es sólo para jugadores: consola/RCON con permiso pueden ejecutarlo; sin permiso responden `COMMANDS_NO_PERMISSION`. Los éxitos de `start`/`stop` no envían mensaje al emisor, sólo difusión global; `stop` inactivo y `start` ya activo responden sólo al emisor. `start`/`stop` ignoran mayúsculas; argumentos extra o aridad incorrecta muestran la ayuda.
- `parseSeconds` conserva sus rarezas: enteros con `Math.abs` (un `-5` equivale a `5`), `"0s"` y `"0"` producen `0`, valores inválidos `-1`, sufijos compuestos `1h1m` suman; duración inválida usa `Language.KIT_PREFIX` en lugar de `Language.PREFIX`.
- `PurgeTimer.activate(INITIAL_DELAY, delay, duration)` fija el tipo antes de llamar a `SystemTimer.activate`, que retorna sin programar si `delay <= 0`: el handler difunde `PURGE_STARTED` con `0 seconds`, pero el temporizador queda inactivo y `stop` responde `PURGE_NOT_RUNNING`. Un `stop` con tarea/activo cancela el temporizador y difunde `PURGE_BROADCAST_STOP`. El callback de expiración de `INITIAL_DELAY` sigue llamando a `Lazarus.getInstance().getPurgeHandler().startPurge(...)` (ahora `PurgeApi`) y `PURGE_TIMER` sigue difundiendo `PURGE_ENDED` desde `PurgeTimer` sin cambios.
- La tabulación sin permiso devuelve vacío; tras el grant completa jugadores visibles ordenados alfabéticamente sin distinguir mayúsculas usando el último argumento como prefijo, y vacío sin argumentos.

## Verificación

- `mvn test` en la VPS: **1418/1418** pruebas verdes (24 nuevas de Purge sobre las 1394 previas).
- JAR de Redbird probado: `sha256 730be325a4af617b78ba4e35f0f116bf51ee95487f4283155450c0428bd0d804`.
- Suite `purge` (2 escenarios): dorados del legado 4/4 GOLDEN en 45,8 s (Paper 22,3 s, Spigot 23,5 s), con trazas idénticas entre servidores (`cross-server-diffs: []`).
- Control legado en la VPS: 4/4 PASS en 46,1 s (Paper 22,7 s, Spigot 23,4 s).
- Redbird en la VPS: 4/4 PASS en 46,0 s (Paper 22,7 s, Spigot 23,3 s), sin diferencias frente a los dorados. Los escenarios confirman permisos, tabulación, ayuda, prefijo de kit en duración inválida, difusión de inicio/parada, ya activo/no activo, RCON con duraciones compuestas, formatos `1m`/`1h`/`-5`/`0s`/`0` y la rareza de retardo inicial cero (difunde `0 seconds` pero el temporizador queda inactivo y `stop` responde no activo).

## Límites conocidos

- Los escenarios reales cubren permisos, tabulación, ayuda, `stop` inactivo, duración inválida con prefijo de kit, inicio/parada con difusión, ya activo, consola RCON con duraciones compuestas, formatos `1m`/`1h`/`-5`/`0s`/`0` y la rareza de retardo inicial cero; no esperan la expiración real de 1 s del temporizador (el callback y los tipos se cubren con el adaptador unitario sobre `PurgeTimer`, que no se modifica). No hay persistencia ni listeners propios que cubrir.
