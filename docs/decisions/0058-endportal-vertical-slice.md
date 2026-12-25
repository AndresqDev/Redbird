# ADR 0058: corte de EndPortal

- Estado: aceptada, verificada en servidor real
- Fecha: 2026-12-25

## Contexto

`EndPortalHandler` (registrado en `HandlerManager`, sin escuchar eventos) solo exponía `createSelectionCheck()`, que devolvía un `SelectionCheck` usado por `EndPortalCommand`. La comprobación recibía `Selection`, jugador y bloque: si el bloque no era `ENDER_PORTAL_FRAME` enviaba `ENDPORTAL_NOT_END_PORTAL_FRAME` y devolvía falso; si faltaba alguna posición devolvía verdadero; si las dos posiciones tenían distinta `Y` enviaba `ENDPORTAL_WRONG_ELEVATION` y devolvía falso; si `sizeX()` o `sizeZ()` (diferencia absoluta de coordenadas de bloque) estaban fuera de `[2, 4]` enviaba `ENDPORTAL_SELECTION_TOO_BIG_OR_SMALL` y devolvía falso; en caso válido recorría de forma inclusiva el rectángulo entre ambas posiciones en la altura y mundo de la primera y cambiaba a `ENDER_PORTAL` todo bloque que no fuera `ENDER_PORTAL_FRAME`, eliminaba el proceso de selección con `SelectionManager.removeSelectionProcess(player)` y devolvía verdadero. `EndPortalCommand` (`endportal`, permiso `lazarus.endportal`, solo jugadores) alternaba el proceso con `toggleSelectionProcess(player, SelectionType.SELECTION, handler.createSelectionCheck())` y enviaba `ENDPORTAL_SELECTOR_ADDED_TO_INVENTORY`. El `SelectionManager` legacy gestiona la varita (`SELECTION_WAND`), cancela el clic, guarda/restaura copias de la selección cuando el check falla y envía `SELECTION.LOCATION_ONE_SET`/`LOCATION_TWO_SET` cuando el check devuelve verdadero. `SelectionManager` también elimina la varita al completar o al volver a ejecutar `/endportal`.

## Decisión

- Al residir la lógica en `modules/endportal`, que no puede depender del paquete legacy `selection`, se definen puertos propios: `EndPortalApi` (`startSelection(Player)`), `EndPortalSelection` (`areBothPositionsSet`, `positionOne`, `positionTwo`), `EndPortalSelectionCheck` y `EndPortalSelections` (`toggleSelection`, `removeSelection`); `EndPortalMessages`/`EndPortalMessage` cubren prefijo, mensajes de consola, permiso y los tres textos de validación.
- `EndPortalService` implementa `EndPortalApi` y contiene la validación y conversión con el mismo orden de guardas, límites `[2, 4]` inclusivos, recorrido inclusivo X/Z, mundo y `Y` de la primera posición, preservación de marcos y llamada final a `EndPortalSelections.removeSelection`; el puerto de selección conserva el comportamiento del `SelectionManager` legacy sin reimplementarlo.
- `EndPortalCommandHandler` registra el comando `endportal` sin alias: comprueba primero `ConsoleCommandSender` para `COMMANDS_FOR_PLAYERS_ONLY`, luego `sender.hasPermission("lazarus.endportal")` antes de castear a `Player` para `COMMANDS_NO_PERMISSION`, después delega en `startSelection` y envía `SELECTOR_ADDED_TO_INVENTORY`; `tabComplete` devuelve `null`. El registro respeta `Config.DISABLED_LAZARUS_COMMANDS` mediante `BukkitCommandRegistrar`.
- Adaptadores: `LegacyEndPortalMessages` lee `Language.PREFIX`, `COMMANDS_FOR_PLAYERS_ONLY`, `COMMANDS_NO_PERMISSION` y los tres `ENDPORTAL_*` en vivo; `LegacyEndPortalSelection` envuelve `Selection`; `LegacyEndPortalSelections` llama a `SelectionManager.toggleSelectionProcess(player, SelectionType.SELECTION, ...)` envolviendo el check con `LegacyEndPortalSelection` y a `removeSelectionProcess(player)`.
- `EndPortalModule` registra el comando al arrancar y no tiene listener ni estado propio; `stop()` es vacío. En `Lazarus` se declara `endPortalModule` entre `spawnTeleportModule` y `handlerManager`, se construye con `LegacyEndPortalMessages`, `LegacyEndPortalSelections` y `BukkitCommandRegistrar`, y `disableManagers` ejecuta `core.stop("endportal")`. Se elimina `EndPortalHandler` de `HandlerManager` y `EndPortalCommand` de `CommandManager`, se borran ambas clases y el campo `endPortalHandler`/getter generado.

## Rarezas preservadas

- El tipo de bloque se valida antes que cualquier estado de selección y antes de comprobar si existen dos posiciones; un clic sobre un bloque que no sea marco siempre falla con `NOT_END_PORTAL_FRAME` aunque la selección esté incompleta. El primer marco válido devuelve verdadero sin modificar bloques (el manager envía `LOCATION_ONE_SET`).
- La altura se compara con `getBlockY()` de ambas posiciones; el tamaño usa diferencia absoluta de bloques, por lo que `2` y `4` son válidos y `0`, `1`, `5` no. La conversión usa el mundo y la altura de la posición uno, recorre de mínimo a máximo inclusive en X y Z y no toca bloques fuera del rectángulo; los marcos existentes permanecen y cualquier otro bloque (aire, piedra, obsidiana) pasa a `ENDER_PORTAL`.
- Cuando el check devuelve falso, `SelectionManager` restaura la copia previa al clic: conserva la posición uno válida anterior y descarta la posición dos rechazada, sin retirar la varita. Cuando devuelve verdadero, el propio handler elimina el proceso de selección (retira la varita) y el manager aún envía el mensaje de `LOCATION_TWO_SET`; tras ello los clics ya no se cancelan ni se procesan como selección.
- `/endportal` alterna el proceso: si ya existía una selección, elimina la varita anterior y añade una nueva, dejando una sola varita en inventario y la selección reiniciada. El permiso se comprueba en tiempo de ejecución sobre el `CommandSender` antes de castear a jugador; la consola/RCON recibe primero el aviso de solo jugadores. El comando no declara alias y su tab completion es nulo.
- En RCON, la traza del servidor real no captura el mensaje enviado a `ConsoleCommandSender` (`console-endportal-players-only` queda con salida vacía), aunque la rama está cubierta por prueba unitaria; no se modifica el comportamiento.

## Verificación

- `mvn test` en la VPS: **1729/1729** pruebas verdes (18 nuevas de EndPortal sobre las 1711 previas).
- JAR de Redbird probado: `sha256 95eb8f8b74ff6c7719a4683971d137edff41a7bd520bb3b24be4d167f90d3638`.
- Suite `endportal` (2 escenarios): dorados del legado 4/4 GOLDEN en 45,9 s (Paper 22,7 s, Spigot 23,3 s), con trazas idénticas entre servidores (`cross-server-diffs: []`).
- Control legado en la VPS: 4/4 PASS en 45,9 s (Paper 22,2 s, Spigot 23,6 s).
- Redbird en la VPS: 4/4 PASS en 46,5 s (Paper 23,1 s, Spigot 23,5 s), sin diferencias frente a los dorados.

## Límites conocidos

- Los escenarios reales usan el arnés existente (`rbh interact`, `setblock`, `block`, `hold`, `inventory`, `perm`): cubren permiso denegado y concedido, varita en slot 0, bloque no marco, tamaño inválido y altura inválida con rollback, retoggle con una sola varita, creación válida sobre rectángulo 3×3 con centro de piedra convertido, marcos preservados, bloque exterior intacto, retirada de varita y clic posterior no cancelado. Las ramas de consola, permiso en `CommandSender` no jugador, tamaños límite adicionales y delegación de adaptadores se cubren en unitarias con dobles; no se generan estructuras de portal válidas para viajar al End ni se prueba el `SelectionManager` en eventos de salida/muerte/claim.
