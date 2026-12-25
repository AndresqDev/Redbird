# ADR 0046: corte de AutoSmelt

- Estado: aceptada, verificada en servidor real
- Fecha: 2026-12-25

## Contexto

`AutoSmeltHandler` (en `handlers/block`, registrado por `HandlerManager`) escuchaba `BlockBreakEvent` con `ignoreCancelled = true` y prioridad normal: si el jugador estaba en `GameMode.CREATIVE` retornaba y si no llamaba a `handleAutoSmelt(player, block, event)`. `handleAutoSmelt` (público, también usado por `MountainData` con un `Cancellable`) comprobaba permiso `lazarus.autosmelt`, obtenía `player.getItemInHand()` y retornaba falso si era nulo o tenía `Enchantment.SILK_TOUCH`; calculaba `xpToDrop = ThreadLocalRandom.current().nextInt(3, 6)` antes de mirar el bloque; si el bloque era `Material.IRON_ORE` o `Material.GOLD_ORE`, ponía el bloque a `Material.AIR`, creaba un `ItemBuilder(Material.IRON_INGOT/GOLD_INGOT).build()`, llamaba a `handleItemDrops` (si `SotwHandler.isActive()` usaba `PlayerUtils.addToInventoryOrDropToFloor`, si no `block.getWorld().dropItemNaturally(block.getLocation(), drop)`; en ambos casos `player.giveExp(xpToDrop)`), incrementaba la estadística `Statistic.MINE_BLOCK` con `NmsUtils.increaseStatistic`, cancelaba el evento y retornaba verdadero; para otros bloques retornaba falso. No tenía estado, comandos, mensajes ni configuración propia.

## Decisión

- `modules/autosmelt` contiene `AutoSmeltApi` (`handleAutoSmelt(Player, Block, Cancellable)`), `AutoSmeltRandom`, `AutoSmeltItems`, `AutoSmeltDrops`, `AutoSmeltStatistics`, `AutoSmeltExperience`, `AutoSmeltSotw`; `AutoSmeltService` (implementa `AutoSmeltApi` y `Listener`) y `AutoSmeltModule` (implementa `Module` y `AutoSmeltApi`).
- `AutoSmeltService` conserva la anotación `ignoreCancelled = true`, la prioridad normal, el bypass de creativo antes de permiso, el orden permiso -> herramienta nula/Silk Touch -> aleatorio -> tipo de bloque, el orden exacto de mutaciones (bloque a `AIR`, creación del lingote, drops con rama SOTW, experiencia, estadística y `setCancelled(true)`), los límites `nextInt(3, 6)`, el consumo del aleatorio incluso para bloques no mena y el registro/desregistro único del listener.
- Adaptadores: `LegacyAutoSmeltRandom` usa `ThreadLocalRandom.current().nextInt(least, bound)`; `LegacyAutoSmeltItems` usa `new ItemBuilder(material).build()`; `LegacyAutoSmeltDrops` usa `block.getWorld().dropItemNaturally(block.getLocation(), item)` y `PlayerUtils.addToInventoryOrDropToFloor(player, item)`; `LegacyAutoSmeltStatistics` usa `NmsUtils.getInstance().increaseStatistic(player, Statistic.MINE_BLOCK, material)`; `LegacyAutoSmeltExperience` llama `player.giveExp(amount)`; `LegacyAutoSmeltSotw` consulta `Lazarus.getInstance().getSotwHandler().isActive()`.
- `AutoSmeltModule` arranca y detiene el servicio; no registra comandos. En `Lazarus`, el campo existente `autoSmeltHandler` pasa de `AutoSmeltHandler` a `AutoSmeltApi` (se asigna al módulo para que `MountainData` siga usando `getAutoSmeltHandler().handleAutoSmelt(...)`) y se añade `autoSmeltModule` después de `reclaimModule` y antes de `handlerManager`; `startAutoSmeltModule()` construye el módulo con todos los adaptadores y `BukkitListenerRegistrar`, y `disableManagers` ejecuta `core.stop("autosmelt")` tras `reclaim`. Se elimina `AutoSmeltHandler` de `HandlerManager` y se borra la clase legada.

## Rarezas preservadas

- El modo creativo se omite antes de comprobar permiso o herramienta. Sin `lazarus.autosmelt`, o con mano nula o `SILK_TOUCH`, se retorna falso sin cancelar ni mutar el bloque. El número aleatorio `3..5` se genera aunque el bloque no sea mena (`STONE` consume una llamada al azar y retorna falso).
- Para hierro/oro se pone el bloque a `AIR` antes de crear el lingote; el drop depende de SOTW activo (`addToInventoryOrDropToFloor`) o inactivo (`dropItemNaturally`), se otorga la experiencia al jugador, se incrementa la estadística `MINE_BLOCK` del material original y recién entonces se cancela el evento. No se envían mensajes ni se modifica inventario fuera de las ramas de drop.
- `handleAutoSmelt` sigue siendo público en la API para `MountainData`, que pasa su propio `Cancellable`; la cancelación se aplica al evento recibido, no sólo a `BlockBreakEvent`.

## Verificación

- `mvn test` en la VPS: **1457/1457** pruebas verdes (20 nuevas de AutoSmelt sobre las 1437 previas).
- JAR de Redbird probado: `sha256 626e5263ddbf2188d26c3eb0f7facf7e54b32e27bab9838c261b0ea9fe190650`.
- Suite `autosmelt` (2 escenarios): dorados del legado 4/4 GOLDEN en 43,4 s (Paper 21,6 s, Spigot 21,8 s), con trazas idénticas entre servidores (`cross-server-diffs: []`).
- Control legado en la VPS: 4/4 PASS en 42,3 s (Paper 20,7 s, Spigot 21,6 s).
- Redbird en la VPS: 4/4 PASS en 42,9 s (Paper 21,4 s, Spigot 21,5 s), sin diferencias frente a los dorados. Los escenarios confirman `cancelled=true after=AIR` para hierro y oro con permiso u op, `cancelled=false` sin permiso, con Silk Touch y en creativo, y `STONE` sin cancelar.

## Límites conocidos

- Los escenarios reales cubren permiso con hierro/oro (`cancelled=true after=AIR`), piedra sin cancelar, ausencia de permiso (`cancelled=false`), Silk Touch (`cancelled=false`), op con permiso por defecto (`cancelled=true`) y creativo (`cancelled=false`); los drops reales, experiencia, estadística, rama SOTW, límites del aleatorio, herramienta nula, consumo de azar en no-mena, orden de mutaciones y anotaciones se cubren en unitarias con dobles (el runner no observa entidades de drop ni puntos de experiencia). No hay comandos, mensajes, configuración ni persistencia que cubrir.
