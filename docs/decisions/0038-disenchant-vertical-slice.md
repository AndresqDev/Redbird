# ADR 0038: corte de Disenchant

- Estado: aceptada, verificada en servidor real
- Fecha: 2026-12-25

## Contexto

`DisenchantHandler` (en `handlers`, registrado por `HandlerManager`) tenía un listener `@EventHandler(ignoreCancelled = true)` de prioridad normal sobre `PlayerInteractEvent`. Retornaba si la acción no era `LEFT_CLICK_BLOCK` o si el jugador estaba en `GameMode.CREATIVE`; luego si `!event.hasItem()` o el ítem no era `Material.ENCHANTED_BOOK`; luego si el bloque cliqueado no era `Material.ENCHANTMENT_TABLE`. Si todo coincidía, cancelaba el evento, reemplazaba el ítem en mano con `new ItemBuilder(Material.BOOK).build()` y enviaba `Language.PREFIX + Language.BOOK_DISENCHANT`. No tenía estado, constructor, `disable()`, comandos, API externa ni persistencia.

## Decisión

- `modules/disenchant` contiene `DisenchantItems` (`createBook()`), `DisenchantMessage` (`BOOK_DISENCHANT`), `DisenchantMessages`, `DisenchantService` (implementa `Listener`) y `DisenchantModule`.
- `DisenchantService` conserva el orden exacto de guardas (acción/`GameMode` consultando el modo sólo tras `LEFT_CLICK_BLOCK`, `hasItem`/tipo de ítem, tipo de bloque cliqueado), cancela antes de reemplazar el ítem, reemplaza con el resultado del puerto y luego envía el mensaje; el listener se registra/desregistra una sola vez con `start()`/`stop()` y tolera paradas repetidas y fallos de registro.
- Adaptadores: `LegacyDisenchantItems` devuelve `new ItemBuilder(Material.BOOK).build()` en cada llamada; `LegacyDisenchantMessages` lee en vivo `Language.PREFIX` y `Language.BOOK_DISENCHANT`.
- `DisenchantModule` arranca y detiene el servicio; no registra comandos. `Lazarus` declara `disenchantModule` después de `disabledBlocksModule` y antes de `handlerManager`, lo construye en `startDisenchantModule()` con los adaptadores y `BukkitListenerRegistrar`, y ejecuta `core.stop("disenchant")` tras `disabledblocks` en `disableManagers`. Se elimina `DisenchantHandler` de `HandlerManager` y se borra la clase legada.
- El arnés amplía `rbh interact <jugador> <x> <y> <z> [left]` con un sexto argumento opcional `left` que emite `Action.LEFT_CLICK_BLOCK`; sin él sigue emitiendo `RIGHT_CLICK_BLOCK` como antes, por lo que los dorados previos no cambian.

## Rarezas preservadas

- La desencantación sólo ocurre con clic izquierdo sobre mesa de encantamiento, en supervivencia (u otro modo distinto de creativo), con un libro encantado en la mano; clic derecho, creativo, mano vacía, otros ítems y otros bloques se ignoran sin cancelar ni avisar.
- El evento se cancela antes de mutar la mano y de enviar el mensaje; el libro resultante es un `Material.BOOK` nuevo, cantidad 1, durabilidad 0, sin nombre ni lore, creado por el puerto en cada interacción. La segunda interacción con el libro ya plano no hace nada.
- `ignoreCancelled = true` omite eventos ya cancelados; la prioridad es `NORMAL`. El mensaje y el ítem se leen en vivo en cada evento (los adaptadores leen los campos estáticos de `Language` y reconstruyen el libro).

## Verificación

- `mvn test` en la VPS: **1303/1303** pruebas verdes (15 nuevas de Disenchant sobre las 1288 previas).
- JAR de Redbird probado: `sha256 14cc37553befd3b35631a25d12f5d51d47052de67adeeabd615fac673edd8572`.
- Suite `disenchant` (2 escenarios): dorados del legado 4/4 GOLDEN en 44,9 s (Paper 22,0 s, Spigot 23,0 s), con trazas idénticas entre servidores (`cross-server-diffs: []`).
- Control legado en la VPS: 4/4 PASS en 44,8 s (Paper 22,2 s, Spigot 22,6 s).
- Redbird en la VPS: 4/4 PASS en 45,0 s (Paper 22,1 s, Spigot 22,9 s), sin diferencias frente a los dorados. Los escenarios confirman inventario `ENCHANTED_BOOK` antes y `BOOK` después, mensaje exacto, segundo clic con libro plano ignorado, creativo/clic derecho/ítem/bloque/mano vacía ignorados.

## Límites conocidos

- Los escenarios reales cubren éxito con inventario antes/después, segundo clic con libro plano, `/gamemode` creativo, clic derecho, piedra en mano, bloque de piedra, mano vacía y mensaje exacto; eventos previamente cancelados, lecturas en vivo de puertos y orden setItemInHand/mensaje se cubren en unitarias. No hay comandos, configuración ni persistencia que cubrir.
