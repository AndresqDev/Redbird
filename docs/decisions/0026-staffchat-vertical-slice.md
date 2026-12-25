# ADR 0026: corte de StaffChat

- Estado: aceptada, verificada en servidor real
- Fecha: 2026-12-25

## Contexto

`StaffChatHandler` (en `handlers/staff`, registrado por `HandlerManager`) guardaba en una `List<UUID>` los jugadores con staff chat activado. `toggleStaffChat` alternaba la entrada y enviaba `Language.PREFIX + STAFF_CHAT_ENABLED` o `PREFIX + STAFF_CHAT_DISABLED` al jugador. Su listener `onAsyncPlayerChatEvent` (prioridad `LOWEST`, `ignoreCancelled = true`) comprobaba si el jugador tenía el modo activo; si carecía del permiso `lazarus.staffchat` eliminaba su UUID sin cancelar el evento, y si lo tenía cancelaba el evento y difundía `Language.STAFF_CHAT_FORMAT.replace("<player>", ...).replace("<message>", ...)` mediante `Messages.sendMessage(message, "lazarus.staffchat")`. `onPlayerQuit` eliminaba el UUID al salir y `disable()` limpiaba la lista. `StaffChatCommand` (`staffchat`, alias `sc`, `staffc`, `schat`, permiso `lazarus.staffchat`, `playerOnly`) comprobaba primero `ConsoleCommandSender` (mediante `BaseCommand`), después el permiso, hacía el cast a `Player`, alternaba el modo sin argumentos o unía todos los argumentos con `StringUtils.joinArray(args, " ", 1)` y difundía el formato a `lazarus.staffchat`. No sobrescribía `tabComplete`: el servidor filtraba por permiso y aplicaba el fallback de jugadores visibles. `ScoreboardUpdaterImpl` consultaba `Lazarus.getStaffChatHandler().isStaffChatEnabled(player)`.

## Decisión

- `modules/staffchat` contiene `StaffChatApi`, `StaffChatMessages`, `StaffChatBroadcasts`, `StaffChatFormatter`, `StaffChatService` (implementa `StaffChatApi` y `Listener`), `StaffChatCommandHandler`, `StaffChatTabCompletion` y `StaffChatModule`.
- `StaffChatService` conserva el conjunto de UUID activos (equivalente a la lista legada para pertenencia/borrado), el registro/desregistro único del listener, `toggleStaffChat` con mensajes prefijados, `sendStaffChat` con reemplazo secuencial de `<player>` y `<message>`, el listener `AsyncPlayerChatEvent` con prioridad `LOWEST` e `ignoreCancelled = true` (sin permiso elimina el estado sin cancelar; con permiso cancela y difunde), la limpieza por `PlayerQuitEvent` y la limpieza del estado en `stop()`.
- Puertos y adaptadores: `LegacyStaffChatMessages` lee en vivo `Language.PREFIX`, `COMMANDS_NO_PERMISSION`, `COMMANDS_FOR_PLAYERS_ONLY`, `STAFF_CHAT_ENABLED`, `STAFF_CHAT_DISABLED` y `STAFF_CHAT_FORMAT`; `LegacyStaffChatBroadcasts` delega en `Messages.sendMessage(message, "lazarus.staffchat")`; `LegacyStaffChatFormatter` delega en `StringUtils.joinArray(args, delimiter, start)`.
- `StaffChatCommandHandler` reproduce el orden de `BaseCommand`: `ConsoleCommandSender` responde `PREFIX + COMMANDS_FOR_PLAYERS_ONLY` antes de permiso; después permiso `lazarus.staffchat` con `PREFIX + COMMANDS_NO_PERMISSION`; después cast a `Player`; sin argumentos delega en `toggleStaffChat`; con argumentos une desde el inicio 1 con delimitador `" "` y delega en `sendStaffChat`. `tabComplete` devuelve lista vacía sin permiso o sin argumentos y, con permiso, usa `StaffChatTabCompletion` sobre jugadores online visibles por el último argumento, prefijo `startsWithIgnoreCase` y orden `CASE_INSENSITIVE_ORDER`.
- `StaffChatModule` registra `staffchat` con alias `sc`, `staffc` y `schat`. `Lazarus` sustituye `StaffChatHandler staffChatHandler` por `StaffChatApi staffChatHandler` y `StaffChatModule staffChatModule` en la zona de handlers; `startStaffChatModule()` construye el módulo con adaptadores, `BukkitListenerRegistrar` y `BukkitCommandRegistrar`; `disableManagers` detiene `core.stop("staffchat")` tras `freeze`; `getStaffChatHandler()` devuelve la API (usada por `ScoreboardUpdaterImpl`) y `getStaffChatModule()` el módulo. Se eliminan `StaffChatHandler` y `StaffChatCommand` y sus altas en `HandlerManager`/`CommandManager`.

## Rarezas preservadas

- El formato de staff no lleva prefijo (`&8[&aStaff&8] &c<player>&7: &7<message>` por defecto) y se difunde sólo a consola y jugadores con `lazarus.staffchat`; los mensajes de activación/desactivación sí llevan `Language.PREFIX`. Los reemplazos son secuenciales sobre la plantilla: `<player>` se sustituye primero y el valor de `<message>` no se vuelve a procesar.
- `StaffChatCommand` responde `FOR_PLAYERS_ONLY` a `ConsoleCommandSender` antes de comprobar permiso; un emisor que no es `ConsoleCommandSender` ni `Player` (como RCON) con permiso alcanza el cast `(Player)` y lanza `ClassCastException` como el legado, dejando la respuesta RCON vacía. Sin argumentos alterna el modo; con argumentos envía el mensaje directo sin alternar y une todos los argumentos desde el índice 1 (`joinArray` traduce el delimitador con `Color.translate`).
- El listener de chat tiene prioridad `LOWEST` e `ignoreCancelled = true`: se ejecuta antes que `ChatControlHandler` (prioridad normal) y `ChatHandler`; un jugador con staff chat activo y permiso cancela el evento antes de la comprobación de mute, por lo que su mensaje llega sólo a `lazarus.staffchat` aunque el chat esté muteado. Si al jugador se le revoca `lazarus.staffchat` mientras tiene el modo activo, el listener elimina su estado sin cancelar el evento, de modo que el mensaje sigue el flujo normal (y, si el chat está muteado, recibe el aviso de mute). Al salir el jugador se elimina su UUID y al desactivar el módulo se limpia el estado; no hay persistencia.
- La tabulación replica el filtro de permisos y el fallback de jugadores visibles del servidor legado: sin permiso o sin argumentos devuelve lista vacía; con permiso y último argumento (incluido vacío tras un espacio) completa jugadores online visibles por el emisor con `startsWithIgnoreCase` y orden `CASE_INSENSITIVE_ORDER`. `stop()` desregistra el listener una sola vez y tolera paradas repetidas y fallos de arranque.

## Verificación

- `mvn test` en la VPS: **1049/1049** pruebas verdes (24 nuevas de StaffChat sobre las 1025 previas).
- JAR de Redbird probado: `sha256 2727960f792dd9e15ddc1868fdf568be448886327a21e6e9fcd14d8e338adfa3`.
- Suite `staffchat` (2 escenarios): dorados del legado 4/4 GOLDEN en 69,3 s (Paper 34,4 s, Spigot 34,9 s), con trazas idénticas entre servidores (`cross-server-diffs: []`).
- Control legado en la VPS: 4/4 PASS en 95,1 s (Paper 59,7 s, Spigot 35,4 s).
- Redbird en la VPS: 4/4 PASS en 70,1 s (Paper 34,5 s, Spigot 35,6 s), sin diferencias frente a los dorados.

## Límites conocidos

- Los escenarios reales cubren permisos, alias, consola/RCON, activación/desactivación, mensajes directos, difusión selectiva por `lazarus.staffchat`, revocación de permiso con estado activo, chat público con `CHAT_FORMAT.ENABLED: false`, interacción de prioridad con `/chat mute`, limpieza al salir/reconectar y tabulación filtrada; el scoreboard que consulta la API, los eventos cancelados y los adaptadores se cubren con compilación, pruebas unitarias y dobles de puertos.
