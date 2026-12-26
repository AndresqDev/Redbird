# ADR 0070: corte de EnchantLimiter

- Estado: aceptada, verificada en servidor real
- Fecha: 2026-12-25

## Contexto

`EnchantLimiterHandler` se añadía siempre en `HandlerManager` e implementaba `Listener`. En su constructor leía `Lazarus.getLimitersFile().getSection("ENCHANTMENT_LIMITER")` y por cada clave con nivel distinto de `-1` guardaba un `EnchantLimit` con `Enchantment.getByName(clave)` y el nivel; `disable()` vaciaba la lista. `onEnchantItem(EnchantItemEvent)` (`ignoreCancelled=true`) recorría los límites y, sobre `event.getEnchantsToAdd()`, eliminaba la entrada y, si el nivel del límite era `>=1`, la reinsertaba con ese nivel cuando el nivel a añadir superaba el límite. `onInventoryClick(InventoryClickEvent)` (`ignoreCancelled=true`) solo actuaba con `clickedInventory` de tipo `ANVIL` y `slotType == RESULT`: si el item tenía `EnchantmentStorageMeta`, llamaba a `updateEnchantmentBook`; si tenía lore y contenía `Config.UNREPAIRABLE_ITEM_LORE`, cancelaba el evento y enviaba `PREFIX + UNREPAIRABLE_ITEM_MESSAGE`; si el lore no contenía esa cadena o el item no tenía lore/metadatos, llamaba a `updateEnchantments`. `updateEnchantments(player, item)` reducía o eliminaba encantamientos por encima del límite (`nivel > 0` reaplicaba el nivel con `try/catch IllegalArgumentException`), y si `player != null` llamaba a `ItemUtils.updateInventory(player)`; `updateEnchantmentBook` hacía lo equivalente sobre `EnchantmentStorageMeta` (`removeStoredEnchant`/`addStoredEnchant`) y llamaba a `ItemUtils.updateInventory(player)` y `book.setItemMeta(meta)`. `onPlayerFish` comprobaba `event.getCaught() instanceof ItemStack` y actualizaba encantamientos; `onEntityDeath` recorría los drops de entidades no jugadoras actualizando sus encantamientos. No había comando ni API externa.

## Decisión

- `modules/enchantlimiter` contiene `EnchantLimiterRules` (`load`), `EnchantLimiterRule`, `EnchantLimiterSettings` (`unrepairableLore`), `EnchantLimiterMessages`, `EnchantLimiterItems` (`updateInventory`), `EnchantLimiterService` y `EnchantLimiterModule`.
- El servicio conserva las anotaciones y prioridades (`ignoreCancelled` en enchanter/interact/fish, sin él en muerte), el orden de ramas del anvil (libro antes que lore, lore no reparable antes que actualización), el manejo tolerante de `IllegalArgumentException`, la actualización de inventario solo con jugador no nulo y el vaciado de límites al parar.
- Adaptadores: `LegacyEnchantLimiterRules` lee la sección de `Lazarus.getLimitersFile()` saltando `-1` y devuelve reglas con nombre/nivel; el servicio resuelve `Enchantment.getByName` al construir; `LegacyEnchantLimiterSettings` lee `Config.UNREPAIRABLE_ITEM_LORE`; `LegacyEnchantLimiterMessages` lee `Language.PREFIX`/`UNREPAIRABLE_ITEM_MESSAGE`; `LegacyEnchantLimiterItems` llama a `ItemUtils.updateInventory`.
- En `Lazarus` se declara `enchantLimiterModule` después de `enderPearlModule` y antes de `handlerManager` (preservando que el limitador de encantamientos procesa drops antes que otros listeners posteriores), se construye con adaptadores y `BukkitListenerRegistrar`, y `disableManagers` ejecuta `core.stop("enchantlimiter")` tras `enderpearl` y antes de `handlerManager.disable()`. Se elimina `EnchantLimiterHandler` de `HandlerManager` y se borra la clase.

## Rarezas preservadas

- Un límite `-1` no se carga; un límite `0` elimina el encantamiento (`removeEnchantment`/`removeStoredEnchant`) y no reaplica; un límite positivo clampa el nivel solo si el nivel actual es mayor. Los encantamientos no listados o dentro del límite no se tocan. En `EnchantItemEvent` los niveles `<= límite` permanecen y el mapa se modifica in-place en el orden de la lista de límites.
- En anvil, un `ENCHANTED_BOOK` se procesa antes de la comprobación de lore: un libro con lore `Unrepairable` se actualiza y no se cancela. Un item normal con lore que contiene `UNREPAIRABLE_ITEM_LORE` se cancela y avisa; si el lore no lo contiene, se actualiza sin cancelar. Un item sin metadatos o sin lore se actualiza directamente. La búsqueda de `UNREPAIRABLE_ITEM_LORE` es por igualdad exacta de línea en `getLore().contains(...)`.
- `onPlayerFish` mantiene la comprobación literal `!(event.getCaught() instanceof ItemStack)`: en la API Bukkit `getCaught()` devuelve `Entity`, por lo que en servidor real la rama es inalcanzable y no modifica nada; se conserva tal cual (y se documenta como rareza heredada). `onEntityDeath` ignora jugadores, items nulos, `AIR` y sin encantamientos; los drops con encantamientos se actualizan sin `updateInventory`.
- La resolución de límites usa `Enchantment.getByName` en el constructor; en tests unitarios sin servidor se registran encantamientos de prueba propios mediante `Enchantment.registerEnchantment` para evitar el registro vacío. En servidor real se usan los encantamientos de CraftBukkit.
- El arnés real añade `rbh anvil <player> <material> <enchantment> <level> [lore]`: crea el item (libro con `EnchantmentStorageMeta` cuando corresponde), lo coloca en el slot resultado 2 de un inventario `ANVIL` y dispara un `InventoryClickEvent` real con `SlotType.RESULT` usando una vista `AnvilView` propia (el `player.openInventory` de Spigot 1.7 no exponía el inventario custom en la vista). El resultado imprime material, encantamientos normales/almacenados, lore y `cancelled`.

## Verificación

- `mvn test` en la VPS: **1962/1962** pruebas verdes (17 nuevas de EnchantLimiter sobre las 1945 previas).
- JAR de Redbird probado: `sha256 855800813a11a5447d9cd92f513a6698faf86986958e9130e23f397ce97f1e5e`.
- Suite `enchantlimiter` (2 escenarios): dorados del legado 4/4 GOLDEN en 30,0 s (Paper 14,6 s, Spigot 15,4 s), con trazas idénticas entre servidores (`cross-server-diffs: []`).
- Control legado en la VPS: 4/4 PASS en 30,0 s (Paper 14,5 s, Spigot 15,6 s).
- Redbird en la VPS: 4/4 PASS en 31,1 s (Paper 15,4 s, Spigot 15,8 s), sin diferencias frente a los dorados.

## Límites conocidos

- Los escenarios reales cubren el clic en resultado de yunque para espada/armadura/libro: clamp a límite positivo, eliminación con límite 0, encantamientos no listados y `-1`, lore no reparable cancelado con mensaje, lore distinto actualizado, libro con encantamiento almacenado clamp/eliminación y libro con lore no reparable actualizado antes de la comprobación de lore. `EnchantItemEvent`, `onEntityDeath`, `onPlayerFish`, excepciones de `addEnchantment`, `IllegalArgumentException` de reaplicación, `updateInventory` nulo/no nulo, reglas con nombre inválido y adaptadores se cubren en unitarias con dobles.
