# ADR 0052: corte de HeadDrop

- Estado: aceptada, verificada en servidor real
- Fecha: 2026-12-25

## Contexto

`HeadDropHandler` (en `handlers/death`, registrado por `HandlerManager`) escuchaba tres eventos sin estado ni comandos. `onPlayerDeath` (`@EventHandler` sin `ignoreCancelled`) retornaba si `!Config.HEAD_DROP_ENABLED`, si el jugador no tenía killer o el killer era el mismo jugador, o si el killer no tenía `lazarus.headdrop`; luego tomaba `player.getLocation()`, construía `Config.HEAD_DROP_NAME_FORMAT.replace("<player>", player.getName())`, creaba un `ItemBuilder(Material.SKULL_ITEM, 1, 3).setName(...).setSkullOwner(player.getName()).build()` y lo soltaba con `location.getWorld().dropItemNaturally(location, skullDrop)`. `onBlockBreak` (`ignoreCancelled = true`) retornaba si `!Config.HEAD_DROP_ENABLED`, si el bloque no era `Material.SKULL` o si `((Skull) block.getState()).hasOwner()` era falso; si era un cráneo con dueño cancelaba el evento, soltaba un cráneo con nombre usando `skull.getOwner()` y dueño `skull.getOwner()`, y ponía el bloque a `Material.AIR`. `onPlayerInteract` (`ignoreCancelled = true`) retornaba si `!Config.HEAD_DROP_ENABLED`, la acción no era `RIGHT_CLICK_BLOCK` o el bloque cliqueado no era `Material.SKULL`; si `skull.getOwner() == null` retornaba; en caso contrario enviaba a `event.getPlayer()` `Language.HEAD_DROP_CLICK_MESSAGE.replace("<player>", skull.getOwner())` sin prefijo. No consultaba permiso ni cancelaba la interacción.

## Decisión

- `modules/headdrop` contiene `HeadDropSettings` (`enabled`, `nameFormat`), `HeadDropMessage`/`HeadDropMessages`, `HeadDropItems`, `HeadDropDrops`; `HeadDropService` (implementa `Listener`); y `HeadDropModule`.
- `HeadDropService` conserva anotaciones/prioridades, orden de comprobaciones y mutaciones, el uso de `hasOwner()` en rotura frente a `getOwner() == null` en interacción, la falta de prefijo en el mensaje de clic, la lectura en vivo de ajustes/mensaje y el registro/desregistro único del listener.
- Adaptadores: `LegacyHeadDropSettings` lee `Config.HEAD_DROP_ENABLED` y `Config.HEAD_DROP_NAME_FORMAT`; `LegacyHeadDropItems` construye `new ItemBuilder(Material.SKULL_ITEM, 1, 3).setName(name).setSkullOwner(owner).build()`; `LegacyHeadDropDrops` usa `location.getWorld().dropItemNaturally(location, item)`; `LegacyHeadDropMessages` lee `Language.HEAD_DROP_CLICK_MESSAGE`.
- `HeadDropModule` arranca/parada el servicio y su listener; no registra comandos. En `Lazarus` se añade `headDropModule` después de `rankReviveModule` y antes de `handlerManager`; `startHeadDropModule()` construye el módulo con los adaptadores y `BukkitListenerRegistrar`, y `disableManagers` ejecuta `core.stop("headdrop")` tras `rankrevive`. Se elimina `HeadDropHandler` de `HandlerManager` y se borra la clase legada; no había campo/getter ni comando asociado.

## Rarezas preservadas

- `HEAD_DROP_ENABLED` controla los tres eventos: con `false` no se sueltan cráneos al morir, un cráneo con dueño se rompe normalmente (`cancelled=false`), no se protege ni se suelta cráneo al romperlo, y el clic derecho sobre un cráneo con dueño no envía mensaje. Un cráneo sin dueño nunca se protege ni se suelta al romper (`hasOwner()` falso), independientemente del modo.
- Al morir, el drop exige killer no nulo, distinto de la víctima y con permiso `lazarus.headdrop`; el cráneo se suelta en la ubicación de la víctima con nombre `HEAD_DROP_NAME_FORMAT` sustituyendo `<player>` por el nombre de la víctima y dueño igual al nombre de la víctima. No requiere permiso al jugador que rompe un cráneo ni al que interactúa. Si el drop se produce, convive con otros drops del `PlayerDeathEvent` (por ejemplo, el cartel de `DeathSign` si está habilitado); el escenario de HeadDrop desactiva `DEATH_SIGN.ENABLED` para aislar el cráneo.
- Al romper un cráneo con dueño se cancela el evento, se suelta el cráneo con el nombre configurado y el mismo dueño, y se pone el bloque a `AIR`; el evento queda cancelado y el bloque desaparece. Al interactuar con clic derecho sobre un cráneo con dueño se envía `HEAD_DROP_CLICK_MESSAGE` con `<player>` sustituido por el dueño, sin prefijo ni cancelación del evento; clic izquierdo y otros bloques se ignoran.
- Los ajustes, el formato del nombre y el mensaje se leen en cada llamada; los nombres pasan por `Color.translate` dentro de `ItemBuilder.setName` (y `ConfigFile` ya traduce el formato). Sin comandos, estado persistente, recarga en caliente ni timers propios.

## Verificación

- `mvn test` en la VPS: **1598/1598** pruebas verdes (17 nuevas de HeadDrop sobre las 1581 previas).
- JAR de Redbird probado: `sha256 6e8fdc42b5dffa8f2f0ef615b621ff733770f361ae272ac7cf4b194016051832`.
- Suite `headdrop` (2 escenarios): dorados del legado 4/4 GOLDEN en 71,0 s (Paper 47,6 s, Spigot 23,4 s), con trazas idénticas entre servidores (`cross-server-diffs: []`).
- Control legado en la VPS: 4/4 PASS en 70,8 s (Paper 47,7 s, Spigot 23,1 s).
- Redbird en la VPS: 4/4 PASS en 71,1 s (Paper 47,9 s, Spigot 23,2 s), sin diferencias frente a los dorados. Los escenarios confirman mensaje de clic sin prefijo, clic izquierdo/piedra ignorados, protección y drop de cráneo con dueño, drop con permiso `SKULL_ITEM data=3` con nombre `§bvictimtwo's head` y dueño `victimtwo`, ausencia de drop sin permiso y configuración deshabilitada sin mensaje/protección/drop.

## Límites conocidos

- Los escenarios reales cubren clic derecho sobre cráneo con dueño con mensaje, clic izquierdo y piedra ignorados, rotura protegida de cráneo con dueño (`cancelled=true after=AIR`), drop de cráneo al matar (con permiso del killer, nombre `§b<player>'s head`, `SKULL_ITEM data=3`), ausencia de drop sin permiso, y configuración `HEAD_DROP.ENABLED: false` (sin mensaje, rotura permitida y sin drop al morir). La rama sin dueño, auto-killer, killer nulo, cambios en vivo, anotaciones y adaptadores de ajustes/ítems/drop/mensaje se cubren en unitarias con dobles. El arnés incorpora `rbh skull <player> <x> <y> <z> <owner>` y `rbh nearby <player> <radius>` para crear cráneos con dueño persistente y listar ítems cercanos; en los escenarios se fuerza la carga del chunk con `rbh block` antes de soltar ítems porque `World.addEntity` descarta entidades en chunks no cargados, y se usa un nombre de víctima en minúsculas porque el servidor 1.7 normaliza el dueño del cráneo a minúsculas mientras 1.8 conserva el caso.
