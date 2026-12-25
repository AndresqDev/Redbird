# ADR 0028: corte de BlockedCommands

- Estado: aceptada, verificada en servidor real
- Fecha: 2026-12-25

## Contexto

`BlockedCommandsHandler` (en `handlers/chat`, registrado por `HandlerManager`) escuchaba `PlayerCommandPreprocessEvent` con `ignoreCancelled = true`. Si el jugador tenía `lazarus.blockedcommands.bypass` retornaba sin actuar; después partía `event.getMessage()` con `split(" ", 2)` y comprobaba primero si `args[0]` contenía `":"` y `Config.BLOCKED_COMMANDS_DISABLE_COLON` estaba activo, en cuyo caso cancelaba el evento y enviaba `Language.PREFIX + Language.DISABLED_COMMANDS_COLON_DISABLED` y retornaba. Si no, cancelaba y enviaba `Language.PREFIX + Language.DISABLED_COMMANDS_MESSAGE` cuando `args[0]` coincidía (case-insensitive) con alguna entrada de `Config.BLOCKED_COMMANDS`; los argumentos extra y los nombres con namespace sin `":"` o con la comprobación de colon desactivada seguían el flujo normal. No tenía estado propio, comandos ni `disable()`.

## Decisión

- `modules/blockedcommands` contiene `BlockedCommandsSettings`, `BlockedCommandsMessages`, `BlockedCommandsService` (implementa `Listener`) y `BlockedCommandsModule`.
- `BlockedCommandsService` reproduce el orden exacto del listener: permiso de bypass, `split(" ", 2)`, rama de colon con retorno temprano, coincidencia case-insensitive del primer token contra la lista y cancelación con mensaje; `start()` registra el listener y `stop()` lo desregistra una sola vez.
- Puertos y adaptadores: `LegacyBlockedCommandsSettings` lee en vivo `Config.BLOCKED_COMMANDS_DISABLE_COLON` y `Config.BLOCKED_COMMANDS`; `LegacyBlockedCommandsMessages` lee en vivo `Language.PREFIX`, `Language.DISABLED_COMMANDS_COLON_DISABLED` y `Language.DISABLED_COMMANDS_MESSAGE`. El módulo no expone API porque no tenía estado ni consumidores externos en el legado.
- `BlockedCommandsModule` se declara en `Lazarus` antes de `HandlerManager` para que el módulo arranque y registre su listener antes de los handlers legados (y antes de los módulos posteriores como `Freeze`), preservando el orden de `PlayerCommandPreprocessEvent`; `startBlockedCommandsModule()` construye el módulo con los adaptadores y `BukkitListenerRegistrar`; `disableManagers` detiene `core.stop("blockedcommands")` tras `chatcontrol`. Se elimina `BlockedCommandsHandler` y su alta en `HandlerManager`; no hay cambios en `CommandManager`.

## Rarezas preservadas

- La comprobación de bypass se hace antes que cualquier otra y también omite la rama de colon. El mensaje del evento incluye la barra inicial, por lo que la lista por defecto (`/op`, `/reload`, `/rl`, `/restart`, `/plugins`, `/pl`, `/icanhasbukkit`) se compara contra el primer token con barra; la comparación es `equalsIgnoreCase` exacta del primer token, de modo que `/OP extra` coincide pero `/opx` no.
- Cualquier primer token que contenga `":"` (incluidos `/minecraft:op`, `/lazarus:chat` y `/:weird`) se bloquea con el mensaje de colon cuando `DISABLE_COLON` está activo, antes de consultar la lista de comandos bloqueados. Con `DISABLE_COLON: false` la rama de colon no actúa y un comando con namespace como `/lazarus:chat` llega al despacho normal (la lista no coincide con `/op`, etc.); los comandos bloqueados sin namespace siguen bloqueándose. Los mensajes usan `Language.PREFIX` vivo y la configuración se lee en cada evento.
- `stop()` desregistra el listener una sola vez y tolera paradas repetidas y fallos de arranque; el módulo no tiene estado en memoria ni persistencia.

## Verificación

- `mvn test` en la VPS: **1095/1095** pruebas verdes (14 nuevas de BlockedCommands sobre las 1081 previas).
- JAR de Redbird probado: `sha256 6d996ee72ce4330c80661580c37374fcfa95ae87384a6f4991970e581cf850c7`.
- Suite `blockedcommands` (2 escenarios): dorados del legado 4/4 GOLDEN en 43,8 s (Paper 21,7 s, Spigot 22,1 s), con trazas idénticas entre servidores (`cross-server-diffs: []`).
- Control legado en la VPS: 4/4 PASS en 43,8 s (Paper 21,2 s, Spigot 22,6 s).
- Redbird en la VPS: 4/4 PASS en 44,0 s (Paper 21,7 s, Spigot 22,3 s), sin diferencias frente a los dorados.

## Límites conocidos

- Los escenarios reales cubren la lista por defecto, mayúsculas y argumentos extra, comandos permitidos, bloqueo de colon, bypass concedido y revocado, despacho con namespace por RCON/Admin y `BLOCKED_COMMANDS.DISABLE_COLON: false`; los portes de configuración/mensajes en vivo y la coincidencia exacta del primer token se cubren con pruebas unitarias y dobles de puertos.
