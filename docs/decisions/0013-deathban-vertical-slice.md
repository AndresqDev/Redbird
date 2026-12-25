# ADR 0013: corte de Deathban

- Estado: aceptada, verificada en servidor real
- Fecha: 2026-12-24

## Contexto

`DeathbanManager` concentraba el mapa de deathbans en memoria, la persistencia `deathbans/deathbans.json`, la lista de jugadores en confirmación de revivir, las reglas de tiempo de ban por permiso, los comandos `deathban` y `lives`, y los listeners de muerte y pre-login. También colaboraba con `ClaimManager`, `InventoryRestoreManager`, `EotwHandler`, `Messages`, `UserdataManager`, `StringUtils`, `Tasks`, el evento público `PlayerDeathbanEvent` y `LazarusKickEvent`. El modelo `Deathban` se serializaba con el Gson del plugin mediante `GsonUtils.DEATHBAN_TYPE`.

## Decisión

- `modules/deathban` contiene las APIs `DeathbanApi`, `DeathbanRepository`, `DeathbanJsonCodec`, `DeathbanLoadResult`, `DeathbanSettings`, `DeathbanMessages`, `DeathbanLives` y `DeathbanServer`, el dominio `BanTimeRule`, el repositorio `JsonDeathbanRepository`, el servicio `DeathbanService`, los comandos Bukkit `DeathbanCommand` y `LivesCommand` y el módulo `DeathbanModule`.
- `Deathban` y `PlayerDeathbanEvent` permanecen congelados en sus paquetes legados `me.qiooip.lazarus.deathban` y `me.qiooip.lazarus.deathban.event`; `GsonUtils.DEATHBAN_TYPE` no cambia.
- `Lazarus.getDeathbanManager()` pasa a devolver `DeathbanApi` y `Lazarus.getDeathbanModule()` expone el módulo. El bootstrap crea `JsonDeathbanRepository` sobre `Config.DEATHBAN_DIR/deathbans.json` con `LegacyDeathbanJsonCodec`, `LegacyDeathbanSettings`, `LegacyDeathbanMessages`, `LegacyDeathbanLives`, `LegacyDeathbanServer`, `BukkitListenerRegistrar`, `BukkitCommandRegistrar` y `Clock.systemUTC()`.
- `LegacyDeathbanJsonCodec` usa el Gson del plugin y `GsonUtils.DEATHBAN_TYPE`; `LegacyDeathbanLives` usa `ProfilesApi.getUserdata` por `OfflinePlayer` o UUID; `LegacyDeathbanServer` delega facciones/claims, restauración de inventario, `PlayerDeathbanEvent`, `LazarusKickEvent` con `KickType.DEATHBAN`, `EotwHandler`, `Messages` a `lazarus.staff`, `StringUtils.getLocationNameWithWorld`, `Bukkit.getOfflinePlayer`, planificadores y logs.
- `JsonDeathbanRepository` reproduce `FileUtils.getOrCreateFile`, `readWholeFile` y `writeString`: crea el archivo vacío al cargar, elimina saltos de línea al leer, escribe UTF-8 y registra las mismas excepciones; sólo anuncia la carga si el contenido no es nulo.
- `DeathbanService` replica las comprobaciones de `deathbanPlayer`, la selección del primer permiso coincidente en `DEATHBAN.BAN_TIMES`, el guardado asíncrono en `revivePlayer`/`deleteAllDeathbans`, el kick 20 ticks después, el flujo de confirmación de pre-login con consumo de vida, los mensajes y los comandos `deathban check/revive` y `lives check/revive/send/add/set`.
- Los comandos se registran desde `DeathbanModule` con los mismos nombres, aliases vacíos, permisos, reglas de consola y ejecución asíncrona; `DeathbanCommand` comprueba `lazarus.deathban` síncronamente antes de programar la ejecución, mientras `LivesCommand` programa todo el despacho.
- `DeathbanModule` se arranca en la posición del antiguo `deathbanManager` y se detiene con `core.stop("deathban")` en `disableManagers`; se eliminan `DeathbanManager`, `commands/staff/DeathbanCommand` y `commands/staff/LivesCommand`, y `CommandManager` deja de registrarlos.

## Rarezas preservadas

- El mapa de deathbans no se guarda al morir ni al consumir una vida en la confirmación de pre-login: sólo se persiste al apagar el módulo, al revivir por UUID/comando o al borrar todos los deathbans. Si un ban ya persistido se consume en pre-login, el archivo conserva la entrada hasta el siguiente guardado.
- `deathbanPlayer` guarda el inventario para restaurar antes de comprobar `DEATHBAN.ENABLED`, bypass, modo kitmap, facción deathban o cancelación de `PlayerDeathbanEvent`; con `time == 0` guarda inventario y dispara el evento pero no crea ban ni kick.
- El kick tras morir usa `getBanTime(player)` (duración estática según permiso), mientras `checkStatus` y el pre-login usan la duración restante hasta `bannedUntil`; en el kick y en el pre-login el tiempo se formatea con `DurationFormatUtils.formatDurationWords`.
- `getBanTime` recorre las reglas en el orden de claves de `DEATHBAN.BAN_TIMES` y devuelve la primera coincidencia; un operador con todos los permisos coincide con la primera regla (30 minutos por defecto) en lugar de `DEATHBAN.DEFAULT_BAN_TIME`.
- El pre-login sin EOTW deja pasar a un jugador con ban expirado y sin entrada en el mapa; con EOTW activo bloquea tanto bans activos como entradas expiradas retenidas en el mapa. Con vidas positivas alterna entre expulsión con aviso de confirmación y permitir el login consumiendo una vida; con vidas cero expulsa con el mensaje de ban.
- `lives revive` comprueba primero si el objetivo está deathbanned y después las vidas del emisor; `lives send` valida número y autoenvío antes de comprobar cero vidas, toma valor absoluto del monto pero conserva el argumento crudo en `lives add/set`; las notificaciones al objetivo sólo se envían si está online.
- `lives check` sin objetivo rechaza `ConsoleCommandSender`, pero la variante con objetivo no lo rechaza; el pre-login y los comandos usan `OfflinePlayer.hasPlayedBefore()`/`isOnline()` para resolver jugadores desconocidos.
- El gasto de vidas por `lives send` o `lives revive` usa las operaciones de perfil existentes; `checkStatus` conserva la rama `Unbanned` inalcanzable en el flujo normal porque antes exige `isDeathBanned`.
- Los jugadores expulsados estando muertos conservan en su archivo de jugador la salud cero; al reconectar tras un revivir pueden entrar muertos hasta enviar el paquete de respawn. La suite real usa `rbh respawn` para continuar el ciclo de muertes.

## Verificación

- `mvn test` en la VPS: **524/524** pruebas verdes (57 nuevas de Deathban; incluye servicio, eventos, comandos, repositorio/codec, adaptadores legados, módulo y arquitectura).
- JAR de Redbird probado: `sha256 a5786d7b763fde35cc3facc095822d3ce93bb7f89769bce20660721977719e4f`.
- Suite `deathban` (6 escenarios): dorados del legado 12/12 GOLDEN (Paper 118,3 s, Spigot 154,0 s, total 272,4 s), con trazas idénticas entre servidores (`cross-server-diffs: []`).
- Control legado en la VPS: 12/12 PASS en 266,5 s (Paper 118,3 s, Spigot 148,2 s).
- Redbird en la VPS con el JAR anterior: 12/12 PASS en 242,9 s (Paper 119,1 s, Spigot 123,7 s), sin diferencias frente a los dorados.

## Límites conocidos

- `/hardreset deathbans` exige `ConsoleCommandSender` y no puede invocarse desde RCON; el consumidor se verifica por compilación y `DeathbanService.deleteAllDeathbans` en pruebas unitarias.
- Las respuestas de consola de `/lives` y `/deathban` se envían en tareas asíncronas y no se capturan de forma fiable por RCON; se verifican en pruebas unitarias con `TestConsoleSender`, y en servidor real se capturan los mensajes dirigidos a jugadores y los efectos de estado.
- El EOTW real requiere un KOTH `EOTW` configurado y no se monta en el fixture; el mensaje y el bloqueo de pre-login se cubren con un puerto EOTW falso y en pruebas unitarias.
- Los archivos JSON corruptos o con `null` se cubren con repositorio/codec falsos en pruebas unitarias; en servidor real se cubre el archivo vacío, el guardado tras `stop`, la carga tras `restart` y el guardado vacío tras revivir.
