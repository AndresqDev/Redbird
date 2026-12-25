# ADR 0037: corte de DisabledBlocks

- Estado: aceptada, verificada en servidor real
- Fecha: 2026-12-25

## Contexto

`DisabledBlocksHandler` (en `handlers/block`, registrado por `HandlerManager`) tenía un único listener `@EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)` sobre `BlockPlaceEvent`. Obtenía `player = event.getPlayer()` y `block = event.getBlock()`; si `!player.isOp() && Config.DISABLED_BLOCK_PLACEMENT.contains(block.getType())`, resolvía el nombre con `ItemUtils.getMaterialName(block.getType())`, enviaba `Language.PREFIX + Language.BLOCKS_PLACEMENT_DISABLED.replace("<block>", blockName)` y cancelaba el evento. No tenía estado, constructor, `disable()`, comandos ni API; `Config.DISABLED_BLOCK_PLACEMENT` se cargaba al inicio desde la lista `DISABLED_BLOCK_PLACEMENT` parseando cada entrada con `ItemUtils.parseItem` y guardando el `Material` resultante en un `Set<Material>`. `ItemUtils.getMaterialName` consultaba el mapa `ITEMS_BY_MATERIAL` construido desde `items.yml` (`id:0` -> nombre de clave del archivo; para `137:0` el valor es `CommandBlock`).

## Decisión

- `modules/disabledblocks` contiene los puertos `DisabledBlocksSettings` (`isDisabled(Material)`), `DisabledBlocksFormatter` (`materialName(Material)`), `DisabledBlocksMessage` (`BLOCKS_PLACEMENT_DISABLED`) y `DisabledBlocksMessages`; `DisabledBlocksService` (implementa `Listener`) y `DisabledBlocksModule`.
- `DisabledBlocksService` conserva el listener con prioridad `LOWEST` e `ignoreCancelled = true`, el orden exacto (`player`/`block`, cortocircuito por `player.isOp()` antes de consultar el conjunto, formateo del nombre, mensaje antes de cancelar) y el reemplazo de `<block>` mediante `replace`; el registro/desregistro del listener es único con `start()`/`stop()` y tolera paradas repetidas y fallos de registro.
- Adaptadores: `LegacyDisabledBlocksSettings` consulta en vivo `Config.DISABLED_BLOCK_PLACEMENT.contains(material)`; `LegacyDisabledBlocksFormatter` delega en `ItemUtils.getMaterialName(material)`; `LegacyDisabledBlocksMessages` lee en vivo `Language.PREFIX` y `Language.BLOCKS_PLACEMENT_DISABLED`.
- `DisabledBlocksModule` arranca y detiene el servicio; no registra comandos. `Lazarus` declara `disabledBlocksModule` después de `logoutModule` y antes de `handlerManager`, lo construye en `startDisabledBlocksModule()` con los adaptadores y `BukkitListenerRegistrar`, y ejecuta `core.stop("disabledblocks")` tras `logout` en `disableManagers`. Se elimina `DisabledBlocksHandler` de `HandlerManager` y se borra la clase legada.
- El arnés añade un modo opcional en `rbh place <jugador> <x> <y> <z> <material> placed` (séptimo argumento `placed`) que replica el orden real del servidor: fija el tipo del bloque al material colocado antes de construir el evento, conserva el `BlockState` original como estado reemplazado y revierte tipo/datos si el evento se cancela. Sin el séptimo argumento, el comportamiento anterior de `rbh place` queda intacto para no alterar dorados previos.

## Rarezas preservadas

- Un operador (`player.isOp()`) omite por completo la comprobación del conjunto: no consulta el puerto, no formatea, no recibe mensaje y el evento no se cancela.
- Un no operador en creativo también queda sujeto a la restricción; el handler legado no comprueba `GameMode`. Sólo se restringe colocar: romper un bloque deshabilitado no está limitado por este listener.
- El nombre del material se resuelve con el mapa de `items.yml` de `ItemUtils` (`CommandBlock`), no con `StringUtils.getMaterialName` (que produciría `command block`).
- El mensaje se envía antes de `setCancelled(true)`; `replace` sustituye todas las apariciones de `<block>`. El conjunto de configuración se lee en vivo en cada evento. La anotación `ignoreCancelled = true` hace que un evento ya cancelado por otro listener no se procese; la prioridad `LOWEST` conserva el orden temprano del legado.

## Verificación

- `mvn test` en la VPS: **1288/1288** pruebas verdes (15 nuevas de DisabledBlocks sobre las 1273 previas).
- JAR de Redbird probado: `sha256 1c4084d542828aa753fc97b7e4958416adbc7de46bbf4756080509704397c0f8`.
- Suite `disabledblocks` (2 escenarios): dorados del legado 4/4 GOLDEN en 35,1 s (Paper 17,2 s, Spigot 17,9 s), con trazas idénticas entre servidores (`cross-server-diffs: []`).
- Control legado en la VPS: 4/4 PASS en 35,5 s (Paper 17,5 s, Spigot 18,0 s).
- Redbird en la VPS: 4/4 PASS en 35,3 s (Paper 17,3 s, Spigot 18,0 s), sin diferencias frente a los dorados. Los escenarios confirman la denegación con mensaje `You are not allowed to place CommandBlock!`, cancelación con reversión a `AIR` o al bloque previo, materiales permitidos (`STONE`, `BEDROCK`), bypass de Admin op, comportamiento en creativo/supervivencia y que romper un `COMMAND` no está restringido.

## Límites conocidos

- Los escenarios usan la lista por defecto (`137:0` -> `COMMAND`) porque el fixture de overrides sólo reemplaza escalares y no listas YAML; cambios en vivo del conjunto de configuración se cubren en unitarias (`LegacyDisabledBlocksSettingsTest`). Los escenarios usan el nuevo modo `placed` para probar bloque tipo colocado, cancelación con reversión a `AIR`/bloque previo, mensaje exacto `CommandBlock`, bypass de op, materiales permitidos (`STONE`, `BEDROCK`), creativo/supervivencia, `/gamemode` y rotura libre. Eventos ya cancelados y el orden exacto del short-circuit se cubren en unitarias de servicio; no hay comandos ni persistencia que cubrir.
