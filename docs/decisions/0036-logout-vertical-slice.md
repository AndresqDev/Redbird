# ADR 0036: corte de Logout

- Estado: aceptada, verificada en servidor real
- Fecha: 2026-12-25

## Contexto

`LogoutHandler` (en `handlers/timer`, registrado por `HandlerManager`) escuchaba `PlayerMoveEvent` y `PlayerTeleportEvent` con `ignoreCancelled = true` y prioridad normal: si el temporizador `LogoutTimer` estaba activo y `from`/`to` cambiaban de `blockX` o `blockZ`, cancelaba el temporizador y enviaba `PREFIX + LOGOUT_TELEPORT_CANCELLED_MOVED`; los cambios dentro del mismo bloque (incluido Y) no hacían nada. `EntityDamageEvent` con `ignoreCancelled = true`: sólo para entidades `Player` con temporizador activo, cancelaba el temporizador y enviaba `PREFIX + LOGOUT_TELEPORT_CANCELLED_DAMAGED` sin cancelar el evento de daño. `PlayerQuitEvent` sin `ignoreCancelled`: si estaba activo, cancelaba el temporizador en silencio. El temporizador real `LogoutTimer` (infraestructura de timers existente) programa el callback sincronizado que marca metadata `logout`, construye `LazarusKickEvent` con `KickType.LOGOUT` y `Language.LOGOUT_KICK_MESSAGE` y, si no se cancela, expulsa al jugador con ese mensaje.

`LogoutCommand` extendía `BaseCommand("logout", "lazarus.logout", true)`. `BaseCommand.execute` enviaba `COMMANDS_FOR_PLAYERS_ONLY` a `ConsoleCommandSender` antes de comprobar el permiso, y `COMMANDS_NO_PERMISSION` si faltaba `lazarus.logout`; luego el comando hacía `(Player) sender`, consultaba `LogoutTimer.isActive`, enviaba `PREFIX + LOGOUT_ALREADY_RUNNING` si estaba activo, o activaba el temporizador y enviaba `PREFIX + LOGOUT_START_MESSAGE` reemplazando `<seconds>` por `Config.LOGOUT_DELAY`. Ignoraba argumentos extra. No sobrescribía `tabComplete`: heredaba el completado por defecto de jugadores en línea de `Command.tabComplete` (prefijo del último argumento, ordenación `CASE_INSENSITIVE_ORDER`, respetando `canSee` para un emisor jugador), filtrado por el permiso del comando en la capa de comandos del servidor. `CommandManager` registraba el comando; `HandlerManager` registraba el listener en el bloque de handlers.

## Decisión

- `modules/logout` contiene los puertos `LogoutApi`, `LogoutMessage`/`LogoutMessages`, `LogoutSettings`, `LogoutTimers` y `LogoutServer`; `LogoutService` (implementa `LogoutApi` y `Listener`); `LogoutCommandHandler`/`LogoutTabCompletion`; y `LogoutModule` (implementa `Module` y `LogoutApi`).
- `LogoutService` conserva los cuatro listeners con sus anotaciones exactas (`ignoreCancelled = true` para move/teleport/damage, sin `ignoreCancelled` para quit; prioridad `NORMAL`), la comprobación de bloque por `blockX`/`blockZ`, los mensajes con prefijo y el orden de cancelación/aviso, el daño sólo a jugadores y el silencio de salida. El registro/desregistro del listener es único con `start()`/`stop()` y tolera paradas repetidas o fallo de registro.
- `LogoutCommandHandler` reproduce las comprobaciones de `BaseCommand` (consola antes de permiso; permiso antes de castear; jugador no consola con permiso alcanza `(Player)`), el mensaje de inicio leyendo `LogoutSettings.delay()` en vivo, el aviso de tarea ya activa y el tab completion con el mismo algoritmo de `Command.tabComplete`, con el filtro de permiso que el servidor aplicaba al comando legado.
- Adaptadores: `LegacyLogoutSettings` lee `Config.LOGOUT_DELAY` en vivo; `LegacyLogoutMessages` lee `Language.PREFIX` y los campos `LOGOUT_*`, `COMMANDS_NO_PERMISSION` y `COMMANDS_FOR_PLAYERS_ONLY`; `LegacyLogoutTimers` resuelve `TimerManager.getInstance().getLogoutTimer()` en cada operación y delega `isActive`/`activate`/`cancel` (el `LogoutTimer` existente no se modifica); `LegacyLogoutServer` devuelve `new ArrayList<>(Bukkit.getOnlinePlayers())` para la tabulación.
- `LogoutModule` arranca el servicio y registra `logout` sin aliases mediante `CommandRegistrar` (respetando `DISABLED_LAZARUS_COMMANDS`); `stop()` desregistra el listener y no deshabilita el temporizador (lo gestiona `TimerManager`).
- `Lazarus` declara `logoutModule` después de `borderModule` y antes de `handlerManager` (orden de arranque temprano), construye el módulo en `startLogoutModule()` con los adaptadores y `BukkitListenerRegistrar`/`BukkitCommandRegistrar`, y detiene `core.stop("logout")` tras `border` en `disableManagers`. Se eliminan `LogoutHandler` y `LogoutCommand` de `HandlerManager` y `CommandManager`; no se añade getter de API porque ningún código legado lo consumía (Lombok genera `getLogoutModule()`).

## Rarezas preservadas

- `/logout` acepta y ignora argumentos extra; el mensaje de inicio usa segundos literales de `LOGOUT_DELAY` y se lee en el momento del comando.
- Un emisor que no es `ConsoleCommandSender` ni `Player` (por ejemplo RCON, que no implementa `ConsoleCommandSender`) y tiene permiso llega al cast `(Player)` y lanza `ClassCastException`, igual que el legado; uno sin permiso recibe `COMMANDS_NO_PERMISSION`. La consola recibe `COMMANDS_FOR_PLAYERS_ONLY` antes de comprobar el permiso.
- El temporizador se cancela por movimiento/teletransporte sólo cuando cambia `blockX` o `blockZ`; un teletransporte al mismo bloque no cancela. El daño no cancela el evento, sólo el logout. La salida cancela el temporizador sin mensaje. El expirado exitoso marca metadata `logout` antes de `player.kickPlayer`, lo que conserva la omisión de logger de combate del legado.
- La tabulación muestra jugadores en línea ordenados sin distinguir mayúsculas, oculta los que el jugador emisor no puede ver, usa el último argumento como prefijo y devuelve lista vacía sin argumentos; sin permiso devuelve vacío, igual que el filtrado del servidor sobre `BaseCommand`.
- En los dorados reales el éxito se prueba con `LOGOUT_DELAY: 2` y `await-kick`, verificando el motivo de expulsión y que el jugador queda offline; las cancelaciones se prueban con `LOGOUT_DELAY: 10` y teletransportes al mismo bloque y a otro bloque, además de salida/reentrada antes de expirar.

## Verificación

- `mvn test` en la VPS: **1273/1273** pruebas verdes (25 nuevas de Logout sobre las 1248 previas).
- JAR de Redbird probado: `sha256 6aac5cbaf267fbfe02c7371df61ce4c1216313fc3a15bc35f46ee49499cc4aa6`.
- Suite `logout` (2 escenarios): dorados del legado 4/4 GOLDEN en 51,3 s (Paper 25,4 s, Spigot 25,9 s), con trazas idénticas entre servidores (`cross-server-diffs: []`).
- Control legado en la VPS: 4/4 PASS en 50,9 s (Paper 25,1 s, Spigot 25,8 s).
- Redbird en la VPS: 4/4 PASS en 51,6 s (Paper 24,9 s, Spigot 26,7 s), sin diferencias frente a los dorados. La suite confirma además que `/logout ` sin permiso devuelve tabulación vacía y que tras el grant completan los jugadores en línea, y que la expulsión diferida deja al jugador offline.

## Límites conocidos

- Los escenarios reales cubren permiso, tabulación denegada y concedida, mensajes de inicio/repetido, expulsión diferida con `await-kick` para jugador y op, cancelación por teletransporte al mismo bloque y a otro bloque, cancelación por salida y reinicio tras cancelar; el movimiento real del bot no se simula (el mismo camino `checkPlayerMove` se ejercita vía teletransporte) y el daño no se genera en escenarios; ambos caminos se cubren con unitarias. El cast de RCON se cubre en unitarias para no forzar una excepción en la traza dorada.
