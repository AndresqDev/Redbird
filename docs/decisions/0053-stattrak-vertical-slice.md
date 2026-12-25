# ADR 0053: corte de Stattrak

- Estado: aceptada, verificada en servidor real
- Fecha: 2026-12-25

## Contexto

`StattrakHandler` (en `handlers/death`, registrado por `HandlerManager`) tenía un `Pattern.compile("\\d+")` y ningún estado, comando ni mensaje. `onPlayerDeathEvent` (`@EventHandler` sin `ignoreCancelled`) obtenía la víctima y su killer: si era nulo o igual a la víctima retornaba; tomaba `killer.getItemInHand()`, retornaba si era nulo o `Material.AIR`, y llamaba a `updateStattrakLore(victima, killer, item)`. Ese método retornaba si `!Config.STATTRAK_ENABLED` o si `item.getType().name()` no estaba en `Config.STATTRAK_TRACKING_ITEMS` (lista configurada convertida a mayúsculas en `Config`). Si `!item.getItemMeta().hasLore()` o `!hasStattrak(item)`, llamaba a `setNewStattrakItem`, que fijaba la lore del ítem a `["", STATTRAK_KILLS_FORMAT.replace("<kills>", "1"), "", killLine]`. `getKillCount` tomaba `kills = KILLS_FORMAT.replace("<kills>", "")`, buscaba la primera línea de la lore que empezara por `kills`, le aplicaba `Color.strip` y el regex de dígitos, retornando el primer número o 0; `hasStattrak` era `getKillCount != 0`. `getKillLine` construía `FastDateFormat.getInstance(Config.DATE_FORMAT, Config.TIMEZONE, Locale.ENGLISH).format(System.currentTimeMillis())` y aplicaba `STATTRAK_KILL_STRING.replace("<player>", victim).replace("<killer>", killer).replace("<date>", fecha)`.

Con stattrak existente, `updateStattrakLore` tomaba `itemMeta`/`lore` y calculaba `index = lore.indexOf(KILLS_FORMAT.replace("<kills>", count))`; según `lore.size() - (index + 1)`: caso 2 reemplazaba la línea de kills por `count + 1` y agregaba la nueva kill line en `lore.size() - 1`; caso 3 la agregaba en `lore.size() - 2`; caso 4 la agregaba en `lore.size() - 3` y eliminaba la última línea; otros tamaños no modificaban la lista. En todos los casos aplicaba `itemMeta.setLore(lore)` y `item.setItemMeta(itemMeta)`.

## Decisión

- `modules/stattrak` contiene `StattrakSettings` (`enabled`, `killsFormat`, `killString`, `trackingItems`), `StattrakClock`, `StattrakDateFormatter`; `StattrakService` (implementa `Listener`); y `StattrakModule`.
- `StattrakService` conserva el `Pattern` de dígitos, el orden de comprobaciones, la detección de lore existente por prefijo tras `ChatColor.stripColor` (equivalente a `Color.strip`), el reinicio a cuatro líneas cuando no hay lore o el contador es 0, los casos 2/3/4 de inserción/eliminación y la escritura final de lore/meta incluso cuando el switch no modifica la lista.
- Adaptadores: `LegacyStattrakSettings` lee en vivo `Config.STATTRAK_ENABLED`, `STATTRAK_KILLS_FORMAT`, `STATTRAK_KILL_STRING` y `STATTRAK_TRACKING_ITEMS`; `LegacyStattrakClock` usa `System.currentTimeMillis()`; `LegacyStattrakDateFormatter` usa `FastDateFormat.getInstance(Config.DATE_FORMAT, Config.TIMEZONE, Locale.ENGLISH).format(timestamp)`.
- `StattrakModule` arranca/parada el servicio y su listener; no registra comandos. En `Lazarus` se añade `stattrakModule` después de `headDropModule` y antes de `handlerManager`; `startStattrakModule()` construye el módulo con los adaptadores y `BukkitListenerRegistrar`, y `disableManagers` ejecuta `core.stop("stattrak")` tras `headdrop`. Se elimina `StattrakHandler` de `HandlerManager` y se borra la clase legada; no había campo/getter ni comando asociado.

## Rarezas preservadas

- `STAT_TRAK.ENABLED` se consulta en cada `updateStattrakLore`; con `false` no se toca la lore, no se consulta el reloj/formateador y el ítem permanece igual. La lista `TRACKING_ITEMS` se compara con `item.getType().name()`; un ítem no listado (por ejemplo `STONE`) no recibe lore ni incrementa nada.
- El evento exige killer no nulo y distinto de la víctima; con mano nula o `AIR` no hace nada. Un ítem rastreado sin lore (o con lore sin contador parseable) se inicializa a cuatro líneas: `["", "<KILLS_FORMAT con 1>", "", "<killLine>"]`. La kill line reemplaza en orden `<player>` por la víctima, `<killer>` por el killer y `<date>` por la fecha; los reemplazos son en cascada (un `<killer>` insertado desde el nombre de la víctima se sustituye en el segundo paso, y un `<date>` insertado desde el nombre del killer se sustituye en el tercero). El reloj y el formateador se consultan aunque `KILL_STRING` no contenga `<date>`.
- Con un contador existente, los casos dependen del tamaño de la lore menos `index + 1`: tamaño 4/índice 1 suma una línea nueva antes de la última; tamaño 5 la inserta dos antes del final; tamaño 6 la inserta tres antes y elimina la última (manteniendo el máximo de 6 líneas tras el cuarto y siguientes kills). Otros tamaños solo reescriben la misma lore sin cambios. El contador se lee repetidamente durante el cálculo, pero se actualiza a `count + 1`.
- Los ajustes, el formato de kills, la cadena de kill y el reloj/formateador se leen en cada uso; no hay mensajes, comandos, estado persistente, recarga en caliente ni timers propios. El formato y la cadena configurados llegan traducidos por `ConfigFile` y los códigos de color se eliminan con `ChatColor.stripColor` para extraer el contador.

## Verificación

- `mvn test` en la VPS: **1617/1617** pruebas verdes (19 nuevas de Stattrak sobre las 1598 previas).
- JAR de Redbird probado: `sha256 1b23a7bb7ddb2e4d24d49a7b256a3f9f20227f248fd0171f10bd47d7946fdee3`.
- Suite `stattrak` (2 escenarios): dorados del legado 4/4 GOLDEN en 42,7 s (Paper 20,8 s, Spigot 21,9 s), con trazas idénticas entre servidores (`cross-server-diffs: []`).
- Control legado en la VPS: 4/4 PASS en 43,0 s (Paper 21,1 s, Spigot 21,9 s).
- Redbird en la VPS: 4/4 PASS en 43,3 s (Paper 21,2 s, Spigot 22,1 s), sin diferencias frente a los dorados. Los escenarios confirman lore vacía inicial, primera kill con 4 líneas, segunda kill con contador 2 y línea nueva delante, STONE no rastreado sin lore y configuración deshabilitada sin cambios.

## Límites conocidos

- Los escenarios reales cubren el lore inicial vacío, la primera kill (4 líneas), la segunda kill (incremento y nueva línea), la kill con `STONE` no rastreada usando otro jugador (`StoneKiller`) y la configuración `STAT_TRAK.ENABLED: false`; se sobrescribe `STAT_TRAK.KILL_STRING` sin `<date>` para evitar la fecha dinámica en dorados. Las ramas de tercer/cuarto kill y poda, lore preexistente sin contador, killer nulo/igual, mano nula/AIR, reemplazos en cascada, cambios en vivo, anotación de evento y adaptadores de ajustes/reloj/formateador se cubren en unitarias. El arnés añade `rbh lore <player> <slot>` para inspeccionar nombre y lore escapada; `rbh attack`, `rbh give`, `rbh hold`, `rbh tp` y `rbh block` son existentes. Se desactivan `DEATH_SIGN.ENABLED` y `HEAD_DROP.ENABLED` en los escenarios para aislar la lore de Stattrak de otros drops de muerte.
