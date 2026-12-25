# ADR 0032: corte de FoundOre

- Estado: aceptada, verificada en servidor real
- Fecha: 2026-12-25

## Contexto

`FoundOreHandler` (en `handlers/block`, registrado por `HandlerManager` entre `FilterHandler` y `FreezeHandler`) escuchaba `BlockPlaceEvent` y `BlockBreakEvent` con `ignoreCancelled = true`. Al colocar (`onBlockPlace`), si `Config.FOUND_ORE_ENABLED` estaba activo y el bloque era `Material.DIAMOND_ORE`, marcaba el bloque con `setMetadata("foundOre", PlayerUtils.TRUE_METADATA_VALUE)`. Al romper (`onBlockBreak`), si `Config.FOUND_ORE_ENABLED` estaba activo, el jugador no estaba en `GameMode.CREATIVE` y `Lazarus.getChatControlHandler().isShowFoundOre()` era `true`, tomaba `event.getBlock()`; si no era `DIAMOND_ORE` o ya tenía metadata `foundOre` retornaba. En caso contrario ejecutaba un DFS con `AtomicInteger count` sobre los 27 desplazamientos de `ItemUtils.BLOCK_RELATIVES` (incluido `{0,0,0}`): en cada nivel retornaba si `count >= 50`; por cada desplazamiento obtenía `block.getRelative(dx, dy, dz)`, ignoraba bloques que no fueran `DIAMOND_ORE` o ya marcados, incrementaba el contador, marcaba el bloque y recursaba. Después desmarcaba el bloque original con `removeMetadata("foundOre", Lazarus.getInstance())` y recorría `Bukkit.getOnlinePlayers()`: omitía a quien no tuviera `lazarus.foundore.receive`, y a los jugadores distintos del rompedor cuyo `Userdata.getSettings().isFoundOre()` fuera `false`; al resto enviaba `Language.FOUND_ORE_MESSAGE` reemplazando `<player>` por el nombre del rompedor y `<amount>` por el contador. No tenía estado, comandos, API externa ni `disable()`.

## Decisión

- `modules/foundore` contiene `FoundOreSettings`, `FoundOreMessages`, `FoundOreBlocks`, `FoundOrePlayers`, `FoundOreService` (implementa `Listener`) y `FoundOreModule`.
- `FoundOreService` reproduce el orden de comprobaciones, el marcado al colocar, el DFS con tope 50, el marcado/desmarcado de bloques, la excepción del rompedor respecto a `foundOre`, el filtro de permiso `lazarus.foundore.receive`, el reemplazo de mensaje y el registro/desregistro único del listener con `start()`/`stop()`. Inyecta `ChatControlApi` para consultar `isShowFoundOre()` y `ProfilesApi` para el `Userdata` de los receptores.
- Puertos y adaptadores: `LegacyFoundOreSettings` lee en vivo `Config.FOUND_ORE_ENABLED` y devuelve `ItemUtils.BLOCK_RELATIVES`; `LegacyFoundOreMessages` lee en vivo `Language.FOUND_ORE_MESSAGE`; `LegacyFoundOreBlocks` delega en `block.setMetadata("foundOre", PlayerUtils.TRUE_METADATA_VALUE)`, `block.hasMetadata("foundOre")` y `block.removeMetadata("foundOre", Lazarus.getInstance())`; `LegacyFoundOrePlayers` obtiene `Bukkit.getOnlinePlayers()`.
- `FoundOreModule` se declara en `Lazarus` entre `filterModule` y `freezeHandler`/`freezeModule`, preservando el orden de arranque y de registro de listeners `Filter -> FoundOre -> Freeze` del `HandlerManager` legado para eventos compartidos (`BlockBreakEvent`/`PlayerPickupItemEvent`); `startFoundOreModule()` construye el módulo con `this.userdataManager`, `this.chatControlHandler`, adaptadores y `BukkitListenerRegistrar`; `disableManagers` detiene `core.stop("foundore")` tras `filter`. Se elimina `FoundOreHandler` y su alta en `HandlerManager`; no hay cambios en `CommandManager`.

## Rarezas preservadas

- `BLOCK_RELATIVES` incluye `{0,0,0}`: el DFS cuenta el propio bloque de diamante además de los conectados (un diamante aislado cuenta 1), y comprueba `count >= 50` al inicio de cada iteración, por lo que el máximo difundido es 50 y los bloques restantes no se marcan. El orden de recorrido es el de `ItemUtils.BLOCK_RELATIVES` (x, y, z de -1 a 1); los bloques vecinos marcados permanecen con metadata `foundOre` y el bloque original se desmarca tras el DFS (aunque luego el servidor rompa el bloque). `onBlockPlace` marca el bloque de diamante colocado con metadata `foundOre`; en el flujo real del arnés (`callEvent` y después `setType`) el marcador no sobrevive al `setType`, por lo que romper ese bloque produce el mensaje normal con conteo 1 (observado en dorados); el salto por `hasMetadata("foundOre")` se aplica a bloques que conservan la metadata (por ejemplo vecinos marcados durante el DFS).
- `FOUND_ORE.ENABLED` se lee en cada evento: si es `false` no se marca al colocar ni se procesa la rotura. En `onBlockBreak` el orden es: habilitado, creativo (omite), `ChatControl.isShowFoundOre()` (omite si está desactivado con `/chat toggle foundore`), tipo/metadata y por último DFS, desmarcado y difusión. El rompedor con permiso `lazarus.foundore.receive` recibe el mensaje aunque su propia preferencia `foundOre` esté desactivada; los demás jugadores necesitan el permiso y `settings.foundOre = true`. `Language.FOUND_ORE_MESSAGE` se lee en vivo y no lleva `Language.PREFIX` adicional.
- Al conservar `FoundOre` antes de `Freeze` en el arranque, un jugador congelado que rompe un cúmulo de diamantes dispara primero `FoundOre` (mensaje y marcado/desmarcado) y después `Freeze` cancela la rotura (`cancelled=true`, bloque intacto), exactamente como en el legado; si el orden se invirtiera, `ignoreCancelled` en `FoundOre` impediría el mensaje. `FoundOreService.stop()` desregistra el listener una sola vez y tolera paradas repetidas y fallos de arranque; no tiene estado persistente.

## Verificación

- `mvn test` en la VPS: **1185/1185** pruebas verdes (13 nuevas de FoundOre sobre las 1172 previas).
- JAR de Redbird probado: `sha256 954aa2518f02379ad261a9d6535e054815214bdde2bba52637ee62e50713b117`.
- Suite `foundore` (2 escenarios): dorados del legado 4/4 GOLDEN en 53,3 s (Paper 26,0 s, Spigot 27,2 s), con trazas idénticas entre servidores (`cross-server-diffs: []`).
- Control legado en la VPS: 4/4 PASS en 53,5 s (Paper 26,5 s, Spigot 27,0 s).
- Redbird en la VPS: 4/4 PASS en 79,4 s (Paper 26,7 s, Spigot 52,8 s), sin diferencias frente a los dorados.

## Límites conocidos

- Los escenarios reales cubren clústeres de diamantes y conteo, preferencia `foundOre` de receptores, excepción del rompedor, permiso `lazarus.foundore.receive`, toggle de ChatControl, diamante colocado (metadata), modo creativo, interacción de orden con Freeze y configuración deshabilitada. El tope exacto de 50, el DFS con bloques simulados, el adaptador de metadata y los portes se cubren con pruebas unitarias y dobles.
