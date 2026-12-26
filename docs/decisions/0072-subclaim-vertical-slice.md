# ADR 0072: corte de Subclaim

- Estado: aceptada, verificada en servidor real
- Fecha: 2026-12-25

## Contexto

`SubclaimHandler` se añadía siempre en `HandlerManager` (entre `StattrakHandler` y `WarpsHandler`) e implementaba `Listener`. Protegía cofres y cofres trampa con carteles de subclaim:

- `onSignChange(SignChangeEvent)` ignoraba eventos cancelados, obtenía el bloque colgante con `getBlockAttachedTo` (`getState().getData()` como `Attachable` o `Relative DOWN`), exigía cofre o cofre trampa y primera línea `[subclaim]` o `[s]` sin distinguir mayúsculas. Sin facción enviaba `FACTIONS_NOT_IN_FACTION_SELF` sin cancelar; fuera de claim propio cancelaba con `SUBCLAIMS_NOT_IN_OWN_CLAIM`; si ya existía subclaim cancelaba con `SUBCLAIMS_ALREADY_EXISTS`. Según `lines[1].toLowerCase()`: `leader` exigía rol `LEADER` exacto (`SUBCLAIMS_MUST_BE_LEADER`), `coleader` rol `>= CO_LEADER` (`SUBCLAIMS_MUST_BE_CO_LEADER`), `officer`/`captain` rol `>= CAPTAIN` (`SUBCLAIMS_MUST_BE_CAPTAIN`); el resto solo continuaba si el rol era `>= CAPTAIN`, fijaba `line0` al título configurado y, si `lines[1]` era nula o vacía, la reemplazaba por el nombre del jugador. Al crear enviaba a toda la facción `PREFIX + SUBCLAIMS_SUCCESSFULLY_CREATED` reemplazando `<player>`, `<x>`, `<y>`, `<z>`.
- `getSubclaim(Block)` inspeccionaba las caras `UP`, `NORTH`, `EAST`, `SOUTH` y `WEST` buscando cartel `SIGN_POST`/`WALL_SIGN` cuyo `Attachable.getAttachedFace()` apuntara al cofre; en cofre doble probaba primero el lado izquierdo y luego el derecho; solo aceptaba carteles con línea 0 igual al título `SUBCLAIMS_SIGN_TITLE` ignorando mayúsculas.
- `onPlayerInteract(PlayerInteractEvent)` solo actuaba en `RIGHT_CLICK_BLOCK` sobre cofre/cofre trampa con subclaim. Saltaba con permiso `lazarus.subclaim.bypass`, EOTW activo, sin facción o si el bloque no estaba en la misma facción no raideable del jugador. Si línea 1 era `SUBCLAIMS_LEADER_ONLY` exigía `LEADER`; si `SUBCLAIMS_CO_LEADERS_ONLY`, `>= CO_LEADER`; si `SUBCLAIMS_CAPTAINS_ONLY`, `>= CAPTAIN`; en cualquier otro caso, si el nombre del jugador (truncado a 15 caracteres) no aparecía en líneas 1 a 3, exigía `>= CAPTAIN`. Al denegar cancelaba el evento con `SUBCLAIMS_CAN_NOT_OPEN`.
- `onBlockBreak(BlockBreakEvent)` protegía cofres con subclaim con las mismas guardas y ramas de rol, pero la rama final (línea 1 no configurada) siempre exigía `>= CAPTAIN` sin mirar nombres; denegaba con `SUBCLAIMS_CAN_NOT_DESTROY_SUBCLAIM`.
- `onSignBreakEvent(BlockBreakEvent)` saltaba con EOTW activo o bypass, solo actuaba sobre `WALL_SIGN`/`SIGN_POST` con línea 0 igual al título configurado, y con facción no raideable aplicaba las mismas ramas de rol que la rotura de cofre (la rama final exige `>= CAPTAIN`); denegaba con `SUBCLAIMS_CAN_NOT_DESTROY_SIGN`.
- `onInventoryMoveItem(InventoryMoveItemEvent)` tomaba la ubicación si el holder de origen era `Chest` o `DoubleChest`, exigía destino `InventoryType.HOPPER` y cancelaba si había subclaim en ese bloque.
- `SubclaimCommand` extendía `BaseCommand("subclaim", "lazarus.subclaim")`: sin permiso respondía `PREFIX + COMMANDS_NO_PERMISSION`; con permiso enviaba cada línea de `SUBCLAIM_MESSAGE`.

## Decisión

- `modules/subclaim` contiene `SubclaimModule`, `SubclaimService`, `SubclaimCommandHandler` y los puertos `SubclaimSettings` (`signTitle`, `leaderOnly`, `coLeadersOnly`, `captainsOnly`), `SubclaimFactions` (`hasFaction`, `isSameFactionAt`, `isSameNonRaidableFactionAt`, `role`, `sendFactionMessage`), `SubclaimEotw` (`isActive`), `SubclaimRole` (`MEMBER`, `CAPTAIN`, `CO_LEADER`, `LEADER` con `isAtLeast`) y `SubclaimMessages` (prefijo, mensajes y lista del comando).
- `SubclaimService` conserva los cinco listeners con `@EventHandler(ignoreCancelled = true)` y las prioridades por defecto, la búsqueda de cartel en cinco caras y cofre doble izquierdo/derecho, el truncado de nombres a 15 caracteres, las ramas de rol y nombres, el orden de guardas (bypass antes que EOTW, facción y claim) y las cancelaciones/mensajes exactos.
- `SubclaimCommandHandler` exige `lazarus.subclaim`, responde con `noPermission()` y envía las líneas de `commandMessage()` ignorando argumentos; `tabComplete` devuelve `null`.
- Adaptadores: `LegacySubclaimSettings` lee en vivo `Config.SUBCLAIMS_*`; `LegacySubclaimMessages` lee en vivo `Language.PREFIX`, `Language.SUBCLAIMS_*`, `Language.FACTIONS_NOT_IN_FACTION_SELF`, `Language.COMMANDS_NO_PERMISSION` y `Language.SUBCLAIM_MESSAGE`; `LegacySubclaimFactions` delega en `FactionsManager`, `ClaimManager` y `PlayerFaction`/`FactionPlayer` (mapea `Role` legado a `SubclaimRole`, compara por identidad y comprueba `isRaidable`), y `LegacySubclaimEotw` en `Lazarus.getInstance().getEotwHandler().isActive()`, ya respaldado por `EotwApi`.
- `SubclaimModule` registra el listener y el comando `subclaim` sin alias. En `Lazarus` se declara `subclaimModule` **después** de `handlerManager` y `deathMessageModule` y **antes** de `kitmapModule`; `startSubclaimModule` usa los cuatro adaptadores, `BukkitListenerRegistrar` y `BukkitCommandRegistrar`, y `disableManagers` ejecuta `core.stop("subclaim")` después de `handlerManager.disable()` y `core.stop("deathmessage")`. Se elimina `SubclaimHandler` de `HandlerManager`, `SubclaimCommand` de `CommandManager` y ambas clases legadas.

## Rarezas preservadas

- Un jugador sin facción que intenta crear un cartel recibe el aviso pero el evento **no** se cancela; un miembro sin rango en la rama `default` retorna sin cancelar ni modificar líneas (el cartel conserva `[subclaim]|nota||`). Los roles `officer` y `captain` comparten la misma rama y solo `leader` exige `LEADER` exacto.
- En la rama `default` de creación, un capitán o superior con línea 1 no vacía conserva el texto original de esa línea; con línea vacía se fija su propio nombre. La creación exitosa difunde el mensaje a toda la facción (no solo al creador) con las coordenadas del bloque.
- La apertura en la rama `default` permite a un miembro si su nombre truncado a 15 caracteres aparece en las líneas 1 a 3, pero la rotura de cofre o cartel en la rama `default` siempre exige rango `CAPTAIN` o superior, aunque el nombre figure en el cartel.
- La protección de cartel de subclaim (`onSignBreakEvent`) es independiente de la de cofre (`onBlockBreak`): al romper primero el cartel se aplica el mensaje de cartel; al romper primero el cofre se aplica el de cofre. Tras romper el cartel, romper el cofre deja de estar protegido.
- La búsqueda del cartel no revisa la cara inferior (`DOWN`); el título configurado con colores (`&3Subclaim&0`, almacenado como `§3Subclaim§0`) se escribe tal cual en `line0` y en los carteles comparados. Los colores de los valores de rol configurados (`§cLeader`, `§aCaptains`) se muestran en las líneas finales del cartel.
- `onPlayerInteract` solo registra la interacción `RIGHT_CLICK_BLOCK`; `onSignBreakEvent` se ejecuta aunque no haya subclaim en el cofre si el cartel lleva el título. El permiso de bypass es `lazarus.subclaim.bypass` y se consulta antes que EOTW y facción. El comando usa `COMMANDS_NO_PERMISSION`, no el mensaje de facción.
- En el arnés real, `rbh sign` dispara `SignChangeEvent` y luego persiste las líneas resultantes en el cartel; `rbh interact` y `rbh break` disparan eventos reales y exponen `cancelled` y `useInteractedBlock`. El claim del fixture (`100..120` en `world`) hace que el visitante sin facción sea detenido antes por la protección de claim (`You cannot do this in the territory of Team.`), por lo que la denegación por subclaim se prueba con miembros de la facción.

## Verificación

- `mvn test` en la VPS: **1997/1997** pruebas verdes (18 nuevas de Subclaim sobre las 1979 previas): 9 de `SubclaimService`, 2 del comando, 3 del módulo (incluido `core.stop("subclaim")` y la declaración en `Lazarus`) y 4 de adaptadores.
- JAR de Redbird probado: `sha256 f2b20f3863dfd62fc32be147a48af39a9fb8178983dca8078507c396a97a2aa8`.
- Suite `subclaim` (2 escenarios): dorados del legado 4/4 GOLDEN en 51,2 s (Paper 25,5 s, Spigot 25,7 s), con trazas idénticas entre servidores (`cross-server-diffs: []`).
- Control legado en la VPS: 4/4 PASS en 51,3 s (Paper 25,5 s, Spigot 25,8 s).
- Redbird en la VPS: 4/4 PASS en 51,9 s (Paper 25,7 s, Spigot 26,2 s), sin diferencias frente a los dorados.

## Límites conocidos

- Los escenarios reales cubren permiso/tutorial de `/subclaim`, aviso sin facción, creación de líder con color, denegaciones de rol (leader/coleader), creación de capitán con `officer`, apertura por líder/capitán/miembro, bypass, nombre por defecto vacío, no-op de miembro, duplicado, fuera de claim, rotura denegada/permitida de cofre y cartel. Los cofres trampa, cofres dobles, inventario `InventoryMoveItemEvent`, truncado de nombres largos, EOTW activo, oyentes de cartel en otras caras y ramas de nombre en línea 2/3 se cubren en unitarias con dobles.
