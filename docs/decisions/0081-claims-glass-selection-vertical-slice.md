# ADR 0081: corte de Claims, Glass y Selection

- Estado: aceptada, verificada en servidor real
- Fecha: 2026-12-26
- Base: `9d63505` (ADR 0080 integrado)

## Contexto

`ClaimManager` (554 líneas) concentraba el índice de claims (`claims`, `claimCache` como `HashBasedTable`, facciones efímeras `WarzoneFaction`/`WildernessFaction` y `FactionMap`), la resolución de territorio, precios/reembolsos, selección de claims con varita, `getSafeLocation`, `getClaimsInSelection`, persistencia JSON/Mongo y sus dos handlers de `FactionClaimChangeEvent`. `MongoClaimManager` heredaba de `ClaimManager` y sustituía carga/guardado/borrado por documentos Mongo. `GlassManager` (237 líneas) mantenía la caché visual por jugador, el `GlassUpdater` en un `ScheduledThreadPoolExecutor` de 2 hilos, los muros de safezone/claim y los listeners de salida. `SelectionManager` (201 líneas) cargaba las varitas desde `config.yml`, mantenía `Selection` por jugador y sus listeners de interacción, rotura, daño, drop, cambio de mundo, salida de facción, muerte y quit. `FactionMap` implementaba el mapa de facciones y pilares de 20 materiales.

Estos managers son consumidos por ~190 referencias legadas y por tests que inyectan `ClaimManager.instance` por reflexión; los modelos/eventos públicos (`Claim`, `FactionMap`, `GlassInfo`, `Selection`, `SelectionCheck`, `SelectionType`, `FactionClaimChangeEvent`) deben conservar su superficie y su comportamiento. El corte debía extraer la implementación real a `modules/factions` con puertos explícitos y adaptadores compat que leen Config/Language en vivo, manteniendo las fachadas congeladas y el auto-adjunto para que la rama funcione sin editar `Lazarus`.

## Decisión

### Módulo

- `modules/factions/api/` añade los contratos explícitos:
  - Claims: `ClaimsApi`, `FactionMapApi`, `FactionMapClaims`, `ClaimsStorage`, `ClaimsLoadResult`, `ClaimsSettings`, `ClaimsMessages`, `ClaimsFactions`, `ClaimsSelection`, `ClaimsGlass`, `ClaimsEconomy`, `ClaimsServer`, `ClaimsScheduler`, `ClaimsJsonFiles`, `ClaimsJsonCodec`, `ClaimsMongoCollections`, `TerritoryFormat`.
  - Glass: `GlassApi`, `GlassKind`, `GlassVisual`, `GlassSettings`, `GlassClaims`, `GlassFactions`, `GlassTimers`, `GlassScheduler`, `GlassWorld`, `GlassPlayers`.
  - Selection: `SelectionApi`, `SelectionSettings`, `SelectionItems`, `SelectionGlass`, `SelectionScheduler`, `SelectionServer`, `SelectionMessages`, `SelectionLog`.
- `modules/factions/claims/`: `ClaimsModule` (`Module` + `ClaimsApi`, `name() = "claims"`), `ClaimsService` (lógica de claims, eventos, reembolsos, safe locations, interacción de varita) y `FactionMapService` (`FactionMapApi`, mapa de 20 materiales y pilares).
- `modules/factions/glass/`: `GlassModule` (`Module` + `GlassApi`, `name() = "glass"`) y `GlassService` (caché visual, `GlassUpdater`, muros y `GlassThread - %d` en executor de 2 hilos).
- `modules/factions/selection/`: `SelectionModule` (`Module` + `SelectionApi`, `name() = "selection"`) y `SelectionService` (varitas, selecciones, listeners).
- `modules/factions/domain/`: `ClaimCache` (`HashBasedTable` con clave nombre de mundo y `hash(x,z)`) y `ClaimRules` (precio truncado y comprobación de dos esquinas de warzone).
- `modules/factions/storage/`: `JsonClaimsStorage` y `MongoClaimsStorage` (documentos, `_id`, upsert, `drop`, borrado async).

### Fachadas y modelos congelados

- `factions/claim/Claim.java`, `glass/GlassInfo.java`, `selection/SelectionCheck.java`, `selection/SelectionType.java` y `factions/event/FactionClaimChangeEvent.java` no se modifican.
- `selection/Selection.java` conserva campos y métodos, elimina Lombok y abre su constructor a `public` para que `SelectionService` pueda construirlo; el resto de su API no cambia.
- `ClaimManager` queda como fachada no final con `private static ClaimManager instance`, `getInstance()`, `attach(ClaimsApi)` y constructores `ClaimManager()` (auto JSON) y `ClaimManager(ClaimsApi)`; delega toda la API pública (`getClaims`, `getClaimsFile`, `getClaimCache`, `getFactionMap`, `getWarzone`, `getWilderness`, `disable`, `getFactionAt`, `getClaimAt`, `addClaim`, `removeClaim`, `removeAllClaims`, `deleteAllPlayerFactionClaims`, `saveClaims`, `isSelectionConnected`, `canClaimSelection`, `getClaimPrice`, `getSafeLocation` x2, `getClaimsInSelection` x2, `onPlayerInteract`, `onFactionClaimChange`). No mantiene herencia ni estado de dominio.
- `FactionMap` queda como fachada de `FactionMapApi` con sus métodos públicos `disable`, `removeFromMapUsers` y `showFactionMap`; la implementación y el estado (`mapMaterials`, `mapUsers`) viven en `FactionMapService`.
- `GlassManager` queda como fachada `ManagerEnabler` + `Listener` que conserva el enum anidado `GlassType` (mismos nombres/orden) y traduce entre `GlassInfo`/`GlassType` legados y `GlassVisual`/`GlassKind` del módulo; conserva constructor público sin argumentos, `attach(GlassApi)`, `disable`, `getGlassAt`, `generateGlassVisual`, `clearGlassVisuals` x2 y `onPlayerQuit`.
- `SelectionManager` queda como fachada `ManagerEnabler` + `Listener` con constructor público sin argumentos, `attach(SelectionApi)`, `disable`, `getSelection`, `removeSelectionProcess`, `toggleSelectionProcess` y los ocho handlers delegados con las mismas anotaciones/prioridades.
- `database/impl/MongoClaimManager` deja de heredar de `ClaimManager`: es un bootstrap sin estado de dominio que crea `LegacyClaimsWiring.createMongoModule(this)`, adjunta la fachada con `ClaimManager.attach` y arranca el módulo. Puede eliminarse cuando el cableado explícito de `Lazarus` deje de invocarlo.

### Auto-adjunto y almacenamiento

- `new ClaimManager()` crea y arranca el módulo JSON con `LegacyClaimsWiring.createJsonModule(plugin)`. `new MongoClaimManager()` crea/arranca el módulo Mongo con `LegacyClaimsWiring.createMongoModule(plugin)` y adjunta `ClaimManager`. `new GlassManager()` y `new SelectionManager()` crean y arrancan sus módulos con `LegacyGlassWiring`/`LegacySelectionWiring`. `Lazarus` sigue instanciando las fachadas por reflexión (`ManagerEnabler`) y llamando a `ClaimManager.getInstance().disable()`, `glassManager.disable()` y `selectionManager.disable()` sin cambios.
- Los puertos de Config/Language/Utensilios/Facciones/Timers/Economía/Glass/Selection/Bukkit/Tasks se implementan en `compat/lazarus/`:
  - Claims: `LegacyClaimsWiring`, `LegacyClaimsSettings`, `LegacyClaimsMessages`, `LegacyClaimsFactions`, `LegacyClaimsSelection`, `LegacyClaimsGlass`, `LegacyClaimsEconomy`, `LegacyClaimsServer`, `LegacyClaimsScheduler`, `LegacyClaimsFormat`, `LegacyClaimsJsonFiles`, `LegacyClaimsJsonCodec`, `LegacyClaimsMongoCollections`; reutiliza `LegacyFactionsLog`.
  - Glass: `LegacyGlassWiring`, `LegacyGlassSettings`, `LegacyGlassClaims`, `LegacyGlassFactions`, `LegacyGlassTimers`, `LegacyGlassScheduler`, `LegacyGlassWorld`, `LegacyGlassPlayers`.
  - Selection: `LegacySelectionWiring`, `LegacySelectionSettings`, `LegacySelectionItems`, `LegacySelectionGlass`, `LegacySelectionScheduler`, `LegacySelectionServer`, `LegacySelectionMessages`, `LegacySelectionLog`.
- Los adaptadores leen `Config`/`Language` en vivo en cada llamada, delegan en los managers legados o módulos ya migrados (`FactionsManager`, `TimerManager`, `EconomyManager`, `GlassManager`, `SelectionManager`, `ClaimManager`, `ItemUtils`, `ItemBuilder`, `StringUtils`, `FileUtils`, `GsonUtils`, `Tasks`, `Bukkit`) y conservan la resolución perezosa para respetar el orden de arranque. `LegacyFactionsClaims` existente no requiere cambios: resuelve la fachada `ClaimManager` ya adjunta en tiempo de uso.
- Persistencia: JSON conserva `factions/claims.json`, creación del fichero, carga con huérfanos retenidos en memoria, reescritura de toda la lista, omisión de log si el fichero no tenía contenido y log de guardado aunque la lista esté vacía. Mongo conserva colección `claims`, campos `_id/ownerId/worldName/minX/maxX/minZ/maxZ`, cast de `UUID`, NPE por unboxing de enteros ausentes, descarte de huérfanos al cargar, `bulkWrite` con `ReplaceOneModel` upsert `ordered(false)`, retorno sin escribir con lista vacía/nula, `_id` no asignado a `Claim` nuevos, `drop()` + reinserción en `deleteAllPlayerFactionClaims` y borrado async por `_id` desde el handler de evento con la lista viva.

### ArchitectureTest

Se actualizó solo la lista negra de implementaciones legacy y se añadieron tres reglas exactas para claims/glass/selection y cuatro de preparación (15 → 22 tests):

- En `modulesDoNotDependOnLegacyPackages` se eliminaron `me.qiooip.lazarus.glass..` y `me.qiooip.lazarus.selection..` para permitir los modelos congelados.
- En `modulesDoNotDependOnFactionsLegacyImplementation` se eliminó `me.qiooip.lazarus.factions.claim..`; siguen bloqueadas `me.qiooip.lazarus.factions.FactionsManager`, `me.qiooip.lazarus.factions.commands..`, `me.qiooip.lazarus.factions.listeners..` y `me.qiooip.lazarus.database.impl.MongoFactionsManager`.
- Nuevas reglas exactas: `modulesDoNotDependOnLegacyClaimManager` (`me.qiooip.lazarus.factions.claim.ClaimManager`), `modulesDoNotDependOnLegacyGlassManager` (`me.qiooip.lazarus.glass.GlassManager`) y `modulesDoNotDependOnLegacySelectionManager` (`me.qiooip.lazarus.selection.SelectionManager`).
- `MongoClaimManager` sigue bloqueado por la regla existente `me.qiooip.lazarus.database..` de `modulesDoNotDependOnLegacyPackages`.
- Quedan permitidos para el módulo los modelos congelados `factions.claim.Claim`, `factions.claim.FactionMap`, `glass.GlassInfo`, `glass.GlassManager$GlassType`, `selection.Selection`, `selection.SelectionCheck` y `selection.SelectionType`; no se tocaron las reglas de dominio sin Bukkit, módulos sin compat/legacy, campos estáticos mutables ni Lombok.
- **Preparación de cortes siguientes (0084 y posteriores de scoreboard/tab/lunarclient)**: se retiraron de `modulesDoNotDependOnLegacyPackages` las entradas genéricas `abilities..`, `classes..`, `scoreboard..`, `tab..` y `lunarclient..`, sustituidas por blacklists mínimas para que los próximos módulos puedan usar modelos/eventos congelados sin abrir implementaciones legacy:
  - `modulesDoNotDependOnAbilitiesAndClassesLegacyImplementation` bloquea `abilities.commands..`, `abilities.type..`, `abilities.reflection..`, `abilities.utils..`, `classes.items..` y `classes.utils..`; `modulesDoNotDependOnAbilitiesAndClassesLegacyConcreteImplementations` bloquea exactamente `abilities.AbilitiesManager`, `classes.manager.PvpClassManager`, `classes.Archer`, `Bard`, `Bomber`, `Mage`, `Miner` y `Rogue`. Quedan permitidos `abilities.AbilityType`, `AbilityItem`, `abilities.event..`, `classes.manager.PvpClassType`, `classes.manager.PvpClass` y `classes.event..`.
  - `modulesDoNotDependOnScoreboardTabAndLunarClientLegacyImplementation` bloquea `scoreboard.base..`, `scoreboard.nms..`, `scoreboard.reflection..`, `tab.nms..`, `tab.reflection..` y `tab.module.impl..`; `modulesDoNotDependOnScoreboardTabAndLunarClientLegacyConcreteImplementations` bloquea exactamente `scoreboard.ScoreboardManager`, `scoreboard.task.ScoreboardUpdaterImpl`, `tab.TabManager`, `tab.task.TabUpdaterImpl`, `lunarclient.LunarClientManager`, `lunarclient.cooldown.CooldownManager`, `lunarclient.waypoint.WaypointManager` y `lunarclient.task.TeamViewTask`. Quedan permitidos `scoreboard.PlayerScoreboard`, `scoreboard.ScoreboardInput`, `tab.PlayerTab` y los enums/modelos de `lunarclient` no listados.
  - Las reglas exactas usan `dependOnClassesThat().belongToAnyOf(...)` (equivalencia exacta de clase y sus anidadas), de modo que no bloquean modelos/eventos del mismo paquete; `ArchitectureTest` pasa de 15 a 22 reglas (7 nuevas: 3 de claims/glass/selection y 4 de preparación).

## Rarezas preservadas

- **Caché e índice**: clave por `worldName` (`getName()`, no UUID de mundo), `hash(x,z) = (long) x << 32 | z & 0xFFFFFFFFL`, consultas ignorando Y; `cacheClaim` recorre `[minX,maxX]×[minZ,maxZ]` inclusivo y el último `put` gana en solapes; `uncacheClaim` borra todo el rectángulo sin comprobar valor previo (deja huecos con solapes); `addClaim` no valida solapes/warzone/saldo; `removeClaim`/`removeAllClaims` disparan eventos antes de mutar.
- **Selección de claims**: `getClaimsInSelection` muestrea con paso `FACTION_MIN_CLAIM_SIZE` desde mínimos y prueba además `maxX`/`maxZ` y `(maxX,maxZ)`, devolviendo `HashSet` no determinista; claims pequeños/desalineados pueden no detectarse. `isWarzone` solo comprueba las dos esquinas `(minX,minZ)` y `(maxX,maxZ)`; `canClaimSelection` muestra mensaje de warzone solo con `claimChunk=true`, luego overlapping siempre, y buffer solo si falla; `FACTION_CLAIM_BUFFER_IGNORE_ROADS` acepta `RoadFaction`; `isSelectionConnected` clona y expande en 1 cada claim existente y prueba cuatro esquinas y punto medio de cada lado del nuevo; devuelve true si no hay claims o `MUST_BE_CONNECTED=false`.
- **Precio y reembolso**: `getClaimPrice = (int)(claimSize * pricePerBlock)` sobre `sizeX*sizeZ` (diferencia, sin +1); `/f claimchunk` cobra 15×15 aunque el chunk cubra 16×16; `/f claim` usa `selection.sizeX()*selection.sizeZ()` y exige `balance >= price` (permite 0); cancelación del evento en `addClaim` evita gasto; `removeClaim`/`removeAllClaims(UNCLAIM_ALL)` y `DISBAND` reembolsan `(int)(Σ precio * UNCLAIM_PRICE_MULTIPLIER)` en `Tasks.async`; `DISBAND` paga al `OfflinePlayer` líder vía economía y `removeAllClaims(DISBAND)` muta aunque el evento esté cancelado; `/f clearclaims` y `/f removeclaim` reembolsan; NPE en tarea async si la facción no tiene `LEADER`.
- **Eventos**: `FactionClaimChangeEvent` se dispara en el constructor con la lista viva de la facción en `removeAllClaims`; `ClaimManager` y Mongo usan `@EventHandler(ignoreCancelled=true)`; un tercero puede cancelar y bloquear `addClaim`/`removeClaim`/`removeAllClaims` salvo `DISBAND`; `removeAllClaims` vacía con iterador la misma lista que el evento expone; Mongo itera la lista viva dentro de la tarea async (ve la lista vacía y no borra documentos de `UNCLAIM_ALL`/`DISBAND`); `/f unclaim` del dueño jugador se comporta igual que reembolso normal.
- **Territorio/ubicaciones seguras**: `getFactionAt` devuelve `claim.getOwner()` si hay caché, si no `warzone` cuando `|x|<=radio && |z|<=radio` (radio por entorno `WARZONE_RADIUS`) y `wilderness` en otro caso; `getFirstSafePosition` usa `x = maxX < 0 ? minX-2 : maxX+2`, `z = maxZ < 0 ? minZ-2 : maxZ+2` y la Y más alta de esa columna; ambas `getSafeLocation` iteran sin límite mientras haya claim en la ubicación y fijan la Y más alta al final; `getSafeLocation(Player)` suma ±1 en X/Z (0 usa -1) solo si `Location.equals` coincide con la original, usando `player.getWorld()` para la altura final; claims huérfanos no se cachean en carga JSON pero permanecen en la lista y se reescriben.
- **Varita y Selection**: `/f claim` exige CO_LEADER+, facción, límites de claims, mundo NORMAL, hueco en inventario y estar fuera del radio de warzone de NORMAL, entrega varita CLAIM y avisa; `onPlayerInteract` cancela cualquier acción con la varita cuando hay selección CLAIM (incluidos clics no de bloque), `LEFT_CLICK + sneak` valida posiciones/conexión/solape/saldo y reclama; `LEFT_CLICK_BLOCK`/`RIGHT_CLICK_BLOCK` validan mundo NORMAL, `WildernessFaction` y min/max de la selección, actualizan posiciones, muestran precio y programan en async limpieza de glass + pilares; `RIGHT_CLICK_AIR` limpia selección y glass; las varitas se construyen desde `CLAIM_WAND`/`SELECTION_WAND` (fallback `GOLD_HOE` con log) y `SYSTEM_CLAIM`/`EVENT_CLAIM` comparten la varita de `SELECTION`; `SelectionManager` procesa interacciones no CLAIM, `onBlockBreak`, daño con varita, drop (cancelación + tarea sync que resuelve jugador entonces + limpieza async solo CLAIM), cambio de mundo, salida de facción (solo CLAIM), muerte (quita varita de drops) y quit; `disable()` quita varitas solo a jugadores online y limpia selecciones.
- **Glass y FactionMap**: `GlassManager` registra listener externo al construir, programa `setupTasks` a 10 ticks, crea executor de 2 hilos `Glass Thread - %d`, agenda `GlassUpdater` cada 100 ms con último bloque por jugador, `isEqual` compara mundo por identidad y bloques X/Y/Z; `generateGlassVisual` ignora chunks no cargados, espera `getChunkAtAsync` y solo reemplaza bloques en `{AIR, LONG_GRASS, DOUBLE_PLANT, YELLOW_FLOWER, RED_ROSE, VINE}`; `clearGlassVisuals` restaura tipo/data del bloque solo en chunks cargados y elimina entradas descargadas; muros `SPAWN_WALL`/`CLAIM_WALL` usan radio 5 y alto 4, filtran `RoadFaction`/safezone/`PVP_PROTECTION_CAN_ENTER_OWN_CLAIM`, y generan `STAINED_GLASS:14`; `FactionMap` usa exactamente 20 materiales en orden, `HashSet` de `mapUsers`, alterna mensaje de desactivado/limpieza, no añade usuario si no hay claims, asigna material por dueño en orden de iteración del `HashSet` (más de 20 dueños lanza `ArrayIndexOutOfBoundsException`) y `showPillars` genera pilares de `y=0` a `blockY+60` con material base en `i%4==0` y `STAINED_GLASS` con data 1 (safezone), 3 (sistema), 5 (facción propia), 14 (otra); selección usa `DIAMOND_BLOCK`/`STAINED_GLASS:5`.
- **Persistencia y Mongo**: JSON retiene huérfanos al cargar y los reescribe; `saveClaims` JSON escribe siempre (si lista no nula) y loguea si `log=true`; Mongo omite escritura/lectura si lista nula/vacía, asigna `ObjectId` nuevo en documento sin `claim.setId`, borra async sin espera, `drop()` completo en `deleteAllPlayerFactionClaims` y reinserción de restantes (los claims sistema reinsertados con `id` nulo vuelven sin `_id`); `deleteAllPlayerFactionClaims` en JSON/Mongo no limpia `Faction.claims` ni llama a `owner.removeClaim`, y considera borrables todos los no `SystemFaction` incluidos huérfanos; autoguardado/`/f save`/`disable` conservan carreras y falta de atomicidad.
- **Auto-adjunto**: los constructores sin argumentos siguen creando y arrancando los módulos, por lo que `Lazarus` sin tocar mantiene el comportamiento; `ClaimManager.getInstance()` conserva el campo estático `instance` para inyección por reflexión.

## Integración requerida

Aplicada en `86f3776`; se conserva como referencia exacta.

La rama funciona sin editar `Lazarus` mediante auto-adjunto. Para cablear explícitamente los tres módulos en `Core` y evitar dobles instancias, aplicar este parche mínimo en `Lazarus` (archivo compartido, propiedad del lead):

```java
// imports nuevos
import me.qiooip.lazarus.compat.lazarus.LegacyClaimsWiring;
import me.qiooip.lazarus.compat.lazarus.LegacyGlassWiring;
import me.qiooip.lazarus.compat.lazarus.LegacySelectionWiring;
import me.qiooip.lazarus.modules.factions.claims.ClaimsModule;
import me.qiooip.lazarus.modules.factions.glass.GlassModule;
import me.qiooip.lazarus.modules.factions.selection.SelectionModule;

// campos nuevos
private ClaimsModule claimsModule;
private GlassModule glassModule;
private SelectionModule selectionModule;

// en setupDatastore(), rama JSON: sustituir new ClaimManager(); por
this.claimsModule = LegacyClaimsWiring.createJsonModule(this);
ClaimManager.attach(this.claimsModule);
this.core.register(this.claimsModule);
this.core.start();

// en setupDatastore(), rama Mongo: sustituir new MongoClaimManager(); por
this.claimsModule = LegacyClaimsWiring.createMongoModule(this);
ClaimManager.attach(this.claimsModule);
this.core.register(this.claimsModule);
this.core.start();

// al inicio del bucle de campos de setupManagers(), antes de los if de módulos:
if(field.getType() == GlassManager.class) {
    field.setAccessible(true);
    this.glassModule = LegacyGlassWiring.createModule(this);
    this.glassManager = new GlassManager(this.glassModule);
    this.core.register(this.glassModule);
    this.core.start();
    field.set(this, this.glassManager);
    continue;
}
if(field.getType() == SelectionManager.class) {
    field.setAccessible(true);
    this.selectionModule = LegacySelectionWiring.createModule(this);
    this.selectionManager = new SelectionManager(this.selectionModule);
    this.core.register(this.selectionModule);
    this.core.start();
    field.set(this, this.selectionManager);
    continue;
}

// en onDisable()/disableManagers(): conservar el orden existente y sustituir
// this.glassManager.disable(); por this.core.stop("glass");
// this.selectionManager.disable(); por this.core.stop("selection");
```

- **Orden**: Facciones debe estar adjunta y arrancada antes de `ClaimsModule.start()` (la carga de claims resuelve `claim.getOwner()` vía `FactionsManager`). `ClaimsManager.attach` debe ejecutarse antes de que el módulo de claims arranque y antes de `TimerManager`, `ProfilesModule` y cualquier listener de jugador; el parche lo hace en `setupDatastore()` tras `FactionsModule`. `GlassManager` y `SelectionManager` se construyen en el mismo punto del bucle de campos que el legado (campos `glassManager` y `selectionManager`), pero con módulos explícitos registrados en `Core`.
- **Apagado**: `ClaimManager.getInstance().disable()` detiene el módulo de claims (idempotente) y conserva el orden `ClaimManager` → `FactionsManager` → `TimerManager` → `core.stop("profiles")`; en `disableManagers()` `core.stop("glass")` y `core.stop("selection")` sustituyen a las llamadas directas de fachada en el mismo orden. El `core.stop()` final no repite guardado/limpieza porque los `stop()` de los módulos son idempotentes.
- **Adaptadores**: `LegacyFactionsClaims` existente sigue siendo válido sin cambios; resuelve `ClaimManager.getInstance()` en el momento de uso, ya adjunto al módulo de claims. El resto de adaptadores compat existentes (`LegacyDeathbanServer`, `LegacyPvpProtClaims`, `LegacyDynamicClaims`, `LegacySubclaimFactions`, etc.) siguen funcionando a través de las fachadas `ClaimManager`/`SelectionManager`/`GlassManager` sin ediciones.
- **Borrados/dependencias**: al aplicar el parche se eliminan de `Lazarus` las llamadas `new ClaimManager()`, `new MongoClaimManager()` y el import de `MongoClaimManager`; `MongoClaimManager` puede borrarse en la limpieza (ya no tiene consumidores). Las fachadas `ClaimManager`, `GlassManager`, `SelectionManager` y `FactionMap` permanecen para los ~190 consumidores hasta los cortes de comandos/listeners (0082) y limpieza (0088); los constructores auto-adjuntos pueden retirarse cuando todos los tests y llamadas pasen a `attach(...)`.

## Verificación

- `mvn -B package` en la VPS (`/tmp/rb-claims`, JDK 8, Maven 3.9.9): **2584/2584** pruebas verdes (`BUILD SUCCESS`). Sobre las 2521 previas se añadieron 56 pruebas unitarias nuevas y 7 reglas ArchUnit (22/22 en `ArchitectureTest`: 3 de claims/glass/selection y 4 de preparación de cortes siguientes):
  - `ClaimsServiceTest` (17): carga JSON/Mongo con huérfanos, log, warzone, precio, caché/solape, cancelación/DISBAND, `removeAllClaims` vacío, `deleteAllPlayerFactionClaims` con colgantes, muestreo, conexión, buffer/roads, safe location con signo/bucle, reembolsos y NPE de líder, hook de evento, interacción de varita (sin selección, limpieza, compra).
  - `FactionMapServiceTest` (4): toggle/limpieza, sin claims, asignación de materiales/pilares, límite de 20 dueños.
  - `JsonClaimsStorageTest` (4) y `MongoClaimsStorageTest` (7): carga/escritura, `_id` no asignado, lista vacía, `drop`, borrado async con lista viva y NPE de campos.
  - `GlassServiceTest` (6): arranque/thread de `setupTasks`, generación con chunks/bloques sobrescritos, limpieza con restauración/descarga, predicado, muros por timers/claims y filtros.
  - `SelectionServiceTest` (8): carga de varitas/fallback, toggle/remove/limpieza async, interacción/check y copia restaurada, bloqueo de rotura, daño/drop, muerte/quit/mundo/facción, `disable`.
  - `LegacyClaimsGlassSelectionAdaptersTest` (10): Config/Language en vivo, delegación de glass/economía, round-trip JSON de claims, fachadas `ClaimManager`/`GlassManager`/`SelectionManager` y `MongoClaimManager` sin herencia.
- JAR final de la rama: `sha256 b457343145ecac92840c7e386ccd75ec2ac66e6b05db2a49baba514a3fbfc071` (`/tmp/rb-claims/target/Lazarus.jar`).
- Escenarios reales nuevos en `verification/scenarios/claims/scenarios.js` (3 escenarios, dorados por servidor en `verification/scenarios/claims/golden/<servidor>/`):
  - `claims-wand-chunk-price-unclaim-refund`: `/f claim` y varita con `rbh interact ... sneak`, `/f claimchunk`, solape y tamaño mínimo, saldo insuficiente, compra por $12, `/f unclaim` y `/f unclaimall` con reembolsos ($56 y $6), `/f balance`, rechazo por warzone, `/f save` y resumen `claims-json`/`factions-json`.
  - `claims-map-stuck-protection-and-warzone`: `rbh break`/`rbh place` en safezone, claim aliado/ajeno y wilderness, `/f map` sin claims/con claim/desactivado, `/f stuck` en claim propio, wilderness y claim enemigo, cancelación por movimiento>5, `/f claimchunk` rechazado por warzone.
  - `claims-claimfor-removeclaim-clearclaims-persistence`: `/f claimfor Spawn` con selección SYSTEM_CLAIM y varita, `rbh inventory`/`hold`/`interact left`, `/f removeclaim` y `/f clearclaims` con reembolsos ($100 y $25), errores de uso/inexistente/vacío, `/f save`, resúmenes `claims-json`/`factions-json`, `stop`/`restart`, rejoin y verificación de claim sistema persistido, claim de facción borrado y saldo $125.
- Generación de dorados con JAR legado (`Lazarus-1.4.6-baseline.jar`): **6/6 GOLDEN** en 153,0 s (Paper 1.8.8 88,0 s; Spigot 1.7.10 65,0 s).
- Control de dorados con JAR legado (sin `--write-golden`): **6/6 PASS** en 123,4 s (Paper 62,0 s; Spigot 61,4 s).
- Control de dorados con JAR final de la rama: **6/6 PASS** en 118,4 s (Paper 58,4 s; Spigot 60,0 s), sin diferencias frente a los dorados.
- Se comprobó que no hay comentarios en el Java/JS nuevo o migrado, que `modules/factions` no usa Lombok ni campos estáticos mutables y que `ArchitectureTest` bloquea las implementaciones legacy mientras permite los modelos congelados.
- Integración aplicada en `86f3776`: `ClaimsModule` se crea/adjunta/arranca en `setupDatastore()` tras `FactionsModule` (JSON y Mongo); `GlassModule` y `SelectionModule` se crean y arrancan en el bucle de campos de `setupManagers()` sustituyendo sus managers legacy; `disableManagers()` usa `core.stop("glass")` y `core.stop("selection")`; `onDisable()` conserva `ClaimManager.getInstance().disable()` antes de Factions/Timers.
- `mvn -B package` en la VPS con el cableado final (incluye además Timers): **2707/2707** pruebas verdes; `ArchitectureTest` 22/22.
- JAR integrado: `sha256 fbf492d67128673fa863f94d4a1e6b5541ebabbcbf4a2cdf5e3d6988775d35ee`.
- Suite `claims` contra el JAR integrado: **6/6 PASS** en 125,1 s (Paper 3/3 en 59,6 s; Spigot 3/3 en 65,5 s), sin diferencias frente a los dorados.
- Las cuatro reglas adicionales de `ArchitectureTest` preparadas en este corte (abilities/classes, scoreboard/tab y lunarclient) permitieron lanzar en paralelo los cortes 0084–0087 con fronteras explícitas.

## Límites conocidos

- El backend Mongo no se ejecuta en los escenarios reales (no hay instancia Mongo en el fixture); su carga/guardado/upsert/`drop`/borrado async y rarezas de `_id` se cubren con pruebas unitarias con colecciones/cursor simulados. El arranque real con `DATASTORE=MONGO` queda pendiente de verificación con Mongo.
- Los escenarios verifican mensajes/estado observable; no inspeccionan los paquetes de bloques de glass/pilares (`rbh map` no consulta bloques virtuales enviados por `sendBlockChange`), colores/data de pilares ni el estado visual de la varita más allá de inventario/sostener/interactuar. Esas ramas se cubren con `GlassServiceTest`, `ClaimsServiceTest`, `FactionMapServiceTest` y los adaptadores.
- Los escenarios no disparan `FactionClaimChangeEvent` cancelado, disolución (`DISBAND` con reembolso al líder offline/NPE sin líder), borrado `deleteAllPlayerFactionClaims`, huérfanos JSON, `onClaimRemove` Mongo, quiebras de `GlassUpdater`/hilos ni condiciones de carrera; se cubren con las pruebas unitarias y adaptadores.
- No se ejercitan en servidor real los listeners de selección de muerte/drop/quit/cambio de mundo/salida de facción ni la limpieza de varitas de `SelectionManager.disable()`; están cubiertos por `SelectionServiceTest`.
- La integración explícita en `Lazarus` quedó aplicada y verificada en servidor real. `MongoClaimManager` permanece como bootstrap sin heredar y puede retirarse en la limpieza 0088; los constructores auto-adjuntos de las fachadas se conservan hasta que los consumidores 0082/0088 dejen de usarlos.
- Los modelos congelados `Claim` y `GlassInfo` conservan Lombok por ser archivos no modificados; `Selection` sí quedó sin Lombok al abrir su constructor. Las fachadas conservan las carreras/operaciones asíncronas legadas (autoguardado, `/f save`, `disable`, `Tasks.async`) sin añadir atomicidad ni bloqueos.

## Estado tras ADR 0088

- Se retiraron `database/impl/MongoClaimManager` y los constructores sin argumentos auto-adjuntos de `ClaimManager`, `GlassManager` y `SelectionManager`; se eliminó `ManagerEnabler`. Quedan los constructores explícitos con API y `attach(...)`, y `Lazarus` arranca/guarda los módulos con composición explícita y `core.stop("claims")`/`core.stop("glass")`/`core.stop("selection")`. La lista negra de `ArchitectureTest` se actualizó al eliminar `MongoFactionsManager`; el resto de datos de verificación de este ADR es histórico y no se modificó.
