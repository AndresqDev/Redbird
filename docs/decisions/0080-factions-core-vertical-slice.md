# ADR 0080: corte de Facciones (núcleo y persistencia)

- Estado: aceptada, verificada en servidor real
- Fecha: 2026-12-26

## Contexto

`FactionsManager` (686 líneas) concentraba el estado en memoria de facciones y jugadores (`factions`, `factionNames` `TreeMap` case-insensitive, `players`, `chatSpy`, `stuckInit`, `saveTask`), el alta/baja/membresía/roles, alianzas, DTR/raidable, home, rally, foco, chat, eventos de dominio, tareas de guardado y la persistencia JSON (`factions.json`/`players.json` vía Gson y `FileUtils`). `MongoFactionsManager` heredaba de `FactionsManager` y sustituía carga/guardado/borrado por documentos Mongo (`factions`/`players`, `_id` UUID, `type` solo para facciones sistema, `home` con `LocationUtils`, color con `&`, `bulkWrite`/upsert y borrados asíncronos disparados por eventos). Los modelos y eventos públicos (`Faction`, `FactionPlayer`, `PlayerFaction`, `SystemFaction` y subclases, `Role`/`Relation`/`ChatType`, `factions/event/*`) son consumidos por comandos, claims, listeners, scoreboard, tab, timers y otros managers.

En esta ola se extrae el núcleo y la persistencia de Facciones a `modules/factions` sin migrar todavía `claim/` (ADR 0081), `commands/`/`listeners/` (ADR 0082) ni reescribir modelos/eventos congelados, manteniendo idéntico comportamiento observable y los ~190 consumidores legados mediante una fachada congelada `FactionsManager`.

## Decisión

- **Núcleo y puertos**: `modules/factions` contiene `FactionsModule` (`Module` + `FactionsApi`), `FactionsService` (estado y lógica de negocio/handlers), `domain/FactionDtrRules` (fallback `-6.5` de raidable), almacenamiento (`JsonFactionsStorage`, `MongoFactionsStorage`, `MongoFactionDocuments`) y puertos explícitos en `api/`: `FactionsApi`, `FactionsStorage`, `FactionsLoadResult`, `FactionsSettings`, `FactionsMessages`, `FactionsScheduler`/`FactionsTask`, `FactionsServer`, `FactionsTimers`, `FactionsClaims`, `FactionsScoreboards`, `FactionsLog`, `FactionsJsonFiles`, `FactionsJsonCodec`, `FactionsMongoCollections`, `FactionsLocations`, `FactionsListeners`/`FactionsDeathbanHandler`. Todo se inyecta por constructor; no hay estado estático mutable en el módulo.
- **Modelos/eventos congelados**: `factions/Faction.java`, `FactionPlayer.java`, `type/**`, `enums/**` y `event/**` no se modifican. `FactionsService` los usa y dispara los mismos eventos (los constructores legados siguen llamando a `Bukkit.getPluginManager().callEvent`), conservando orden, cancelabilidad y estado observado por listeners.
- **Fachada `FactionsManager`**: queda `implements Listener` con `private static FactionsManager instance`, `getInstance()` y `attach(FactionsApi)`; delega todos los métodos públicos en `FactionsApi` (`factions`, `factionNames`, `players`, `chatSpy`, `stuckInit`, consultas, membresía, alianzas, DTR, create/disband, save, reset/delete, `removeKothFactionsWithoutKoths`, etc.). `disable()` delega en `Module.stop()` de la API adjunta. Para que la rama funcione sin tocar `Lazarus`, el constructor sin argumentos auto-adjunta y arranca el módulo JSON (`LegacyFactionsWiring.createJsonModule`) y `MongoFactionsManager` deja de heredar de `FactionsManager`: es un bootstrap que crea el módulo Mongo, adjunta la fachada y lo arranca.
- **Adaptadores `compat/lazarus/LegacyFactions*.java`**: traducen en vivo Config (`LegacyFactionsSettings`), Language (`LegacyFactionsMessages`), `Tasks`/`BukkitTask` (`LegacyFactionsScheduler`), Bukkit (`LegacyFactionsServer`), `TimerManager`/`CooldownTimer`/`DtrRegenTimer`/`FactionFreezeTimer`/`FactionRallyTimer`/`HomeTimer`/`StringUtils` (`LegacyFactionsTimers`), `ClaimManager`/`FactionMap` (`LegacyFactionsClaims`), `ScoreboardManager` (`LegacyFactionsScoreboards`), `Lazarus.log` (`LegacyFactionsLog`), `FileUtils` (`LegacyFactionsJsonFiles`), Gson/GsonUtils (`LegacyFactionsJsonCodec`), `MongoManager` (`LegacyFactionsMongoCollections`), `LocationUtils` (`LegacyFactionsLocations`), los 3 listeners legados + wrapper de `PlayerDeathbanEvent` (`LegacyFactionsListeners`/`LegacyFactionsDeathbanListener`) y el cableado (`LegacyFactionsWiring`). Las búsquedas de singletons legacy son perezosas para respetar el orden de arranque (el módulo arranca antes de `ClaimManager`/`TimerManager`).
- **Persistencia**: la lógica JSON/Mongo vive en el módulo detrás de `FactionsStorage`. JSON conserva `factions.json`/`players.json`, codec Gson con adaptadores por tipo, orden de campos, `transient` excluidos, colores `§`/`&`, huérfanos y guardado por `FileUtils`. Mongo conserva colecciones, `_id` UUID, campos y orden (`_id`, `name`, `deathban`, ...; sistemas con `type`), `home` como string de `LocationUtils`, color `&` al guardar, `bulkWrite` con `ReplaceOneModel` upsert `ordered(false)`, omisión de guardado con mapa vacío/nulo, `drop()` en `deleteAllPlayerFactions`, borrados `Tasks.async` en disband/leave y NPE por unboxing de campos faltantes.
- **Eventos/handlers**: `FactionsService` implementa `Listener` con los handlers de `FactionsManager` (`onFactionCreate`, `onFactionRename`, `onFactionDisband`, `onPlayerJoinFaction`, `onPlayerLeaveFaction`, `onFactionDtrChange` MONITOR, `onFactionRally`, `onFactionChat`, `onPlayerJoin` HIGH, `onPlayerQuit`) con sus mismas anotaciones (`ignoreCancelled`/prioridad). El handler de `PlayerDeathbanEvent` se conserva como wrapper compat que delega en `FactionsDeathbanHandler.shouldCancelDeathban(Player)` del servicio (el módulo no puede depender de `deathban.event` por ArchitectureTest). Los borrados Mongo por evento se ejecutan desde los mismos handlers del servicio a través de `FactionsStorage.onFactionDisband`/`onPlayerLeave`. Los 3 listeners legados (`BlockEventListener`, `EntityEventListener`, `PlayerEventListener`) quedan intactos y se registran/desregistran mediante `LegacyFactionsListeners` (se migran en 0082).
- **ArchitectureTest**: se sustituye la prohibición global `me.qiooip.lazarus.factions..` para `..modules..` por `modulesDoNotDependOnFactionsLegacyImplementation`, que bloquea solo la implementación legacy: `me.qiooip.lazarus.factions.FactionsManager`, `me.qiooip.lazarus.factions.claim..` (Claim/ClaimManager/FactionMap), `me.qiooip.lazarus.factions.commands..`, `me.qiooip.lazarus.factions.listeners..` y `me.qiooip.lazarus.database.impl.MongoFactionsManager` (además de `database..` ya bloqueado). Los modelos/enums/eventos congelados quedan permitidos al módulo; el resto de reglas (Bukkit fuera de `domain`, sin compat/legacy config/timers/etc., sin Lombok, sin estáticos mutables) permanece.
- **Pruebas**: 69 pruebas nuevas con dobles/fakes propios (Mockito solo para interfaces Bukkit/Mongo): dominio DTR (2), almacenamiento JSON/Mongo (4+14), servicio (22), eventos (8), módulo/fachada (6), adaptadores legacy (12) y persistencia JSON real ida-vuelta con Gson y ficheros (1). Incluyen ciclo start/stop, fallos, autoguardado, eventos cancelados, rarezas y documentos Mongo.

## Rarezas preservadas

- **Arranque/apagado y autoguardado**: `FactionsModule.start()` carga facciones, carga jugadores, crea facciones por defecto si faltan por nombre (`Spawn`, `NorthRoad`, `EastRoad`, `SouthRoad`, `WestRoad`, `Conquest`, `DTC`, `MountainFaction("Glowstone")`, `MountainFaction("Ore")`), arranca `Tasks.asyncTimer` con retardo=periodo=`FACTIONS_AUTO_SAVE*60*20` ticks (guarda facciones `log=true,onDisable=false`, jugadores y `saveClaims(true)` con los separadores de log) y registra el listener del servicio y después los 3 listeners legados+wrapper. `stop()` guarda facciones con `onDisable=true` (convierte `§`→`&` en `SystemFaction` mutando el objeto) y jugadores, limpia mapas/`chatSpy`/`stuckInit`, cancela `saveTask` y desregistra listeners, todo idempotente; el orden real de apagado exige `ClaimManager.disable()` antes y `TimerManager.disable()` después. Los logs de carga JSON solo se emiten si el fichero tenía contenido; Mongo los emite siempre y descarta jugadores sin facción (JSON los conserva en `players.json`).
- **Nombres y facciones por defecto**: `factionNames` es `TreeMap(String.CASE_INSENSITIVE_ORDER)`; `isNameTaken` busca en el mapa; `createPlayerFaction`/`createSystemFaction`/`createDefaultFaction` no validan duplicados por sí mismos; la carga añade nombres y aplica `additionalFactionSetup` (`RoadFaction.setupDisplayName`, traducción `&`→`§` de color de sistemas, `SpawnFaction` fuerza `safezone=true` y `deathban=false`). `createSystemFaction(name, DEFAULT)` crea `SystemFaction`, cualquier otro valor (incluido null) crea `KothFaction`.
- **Eventos antes de mutar y cancelación**: `FactionCreateEvent` se dispara antes de crear y su cancelación devuelve false/null; `createPlayerFaction` ignora la cancelación de `PlayerJoinFactionEvent` (lo dispara con `new` y no comprueba `isCancelled`), mientras `joinFaction` sí la respeta y además ejecuta `players.remove(uuid)` aunque el jugador no estuviera en `players`. `leaveFaction`/`kickPlayer` respetan cancelación de `PlayerLeaveFactionEvent` (`LEAVE`/`KICK`); `kickPlayer` solo decrementa `onlineMemberCount` si `player.isOnline()`. `FactionDisbandEvent` cancelado devuelve false sin tocar nada; si procede, quita facción/nombre, llama a `ClaimManager.removeAllClaims(..., DISBAND)`, cancela freeze de PlayerFaction, dispara `PlayerLeaveFactionEvent(DISBAND)` por miembro (ignorando su cancelación) y quita de `players`, sin quitar miembros de `PlayerFaction.members` ni ajustar `onlineMemberCount`, y quita el UUID de `allies` en sus aliadas. `disbandFaction(UUID)` devuelve true si la facción no existe. `FactionRelationChangeEvent` cancelado devuelve false; aceptar añade UUID simétricamente y quita invitaciones (puede duplicar UUID si se repite); remover quita solo la primera ocurrencia. `renameCooldown` se aplica en el handler del evento salvo `forceRename`; el evento cancelado no actualiza `factionNames`. `FactionDtrChangeEvent` no permite cambiar `newDtr` (solo cancelar) y se dispara antes de asignar, así que los listeners ven el DTR antiguo.
- **DTR/raidable/congelación**: `getMaxDtr()` = `FACTION_DTR_SOLO_FACTION_DTR` con 0/1 miembros; si no `min(FACTION_MAX_DTR, miembros * FACTION_DTR_PER_PLAYER)`. `setDtr(x)` normaliza `x<0` a `max(FACTION_MIN_DTR,x)`, `x>=0` a `min(maxDtr,x)`, redondea a 2 decimales y solo dispara evento/asigna si el redondeado difiere del actual. `isRaidable()` es `dtr <= 0`. La carga/`setDtrOnLoad` asigna sin clamp ni evento. `setAllRaidable` usa `FACTION_MIN_DTR >= 0 ? -6.5 : FACTION_MIN_DTR`. El handler MONITOR de `FactionDtrChangeEvent` añade la facción a `DtrRegenTimer` si `newDtr < maxDtr` o la quita si `>= maxDtr`; `onPlayerJoinFaction` agenda `Tasks.sync` para añadir con el DTR leído en ejecución; `onPlayerLeaveFaction` (salvo `DISBAND`) agenda `Tasks.sync` para clamp a `maxDtr` si excede. `onFactionDisband` cancela freeze/rally por UUID, quita de `DtrRegenTimer` y actualiza foco/tab async; el disband vuelve a cancelar freeze después de claims. `FactionDataChangeEvent` se dispara siempre en `changeKills/changePoints/changeKothsCapped/changeBalance` (no cancelable, incluso sin cambio); `changePoints` aplica `max(0,valor)` salvo `FACTION_TOP_ALLOW_NEGATIVE_POINTS`, `incrementPoints` suma `abs(valor)`. `onDeath` aplica pérdida por entorno salvo kitmap+flag, activa freeze y suma `FACTION_TOP_DEATH`; los comandos admin usan `abs`.
- **Home/rally/foco/chat/spy/stuck**: `checkHomeTeleports` solo cancela `HomeTimer` activo de miembros y envía `FACTION_PREFIX + mensaje`; `/f sethome` exige `CO_LEADER+` y claim propio, asigna antes de disparar `FactionSetHomeEvent` no cancelable. `FactionRallyEvent(ADD)` activa `FactionRallyTimer` (si duración >0 y no activo); `REMOVE` lo cancela por UUID; el evento no es cancelable y la expiración no re-dispara `REMOVE`. `focusFaction`/`unfocusFaction` y `focusPlayer`/`unfocusPlayer` mantienen estado transitorio en `PlayerFaction`; `unfocus` respeta cancelación de `FactionUnfocusedEvent`/`PlayerUnfocusedEvent`; `unfocusPlayer` limpia antes de comprobar online y no actualiza scoreboards si está offline; `focusing` puede quedar huérfano en el foco anterior; `FactionFocusedEvent.focusedFactionUuid` lleva UUID de facción o jugador y `PlayerFocusedEvent` no se emite. `FactionChatEvent` cancelable; el espía recibe `FACTIONS_CHATSPY_FORMAT` con `<format>` reemplazado, sin comprobar null de `Bukkit.getPlayer(uuid)` (NPE si el espía quedó offline); `chatSpy`/`stuckInit` no se persisten. `hasExceededStuckLimit` compara `distanceSquared` directamente con `FACTION_STUCK_ALLOWED_MOVEMENT_RADIUS` y produce NPE si no hay entrada. `toggleChatSpy` alterna y avisa con prefijo.
- **Join/quit y muerte**: `onPlayerJoin` (HIGH) incrementa `onlineMemberCount`, avisa a la facción y, con `SHOW_FACTION_INFO_ON_JOIN`, agenda `showInformation` async; si un jugador ya estaba online al cargar (`loadPlayers`) y luego entra, el contador se duplica como en legado. `onPlayerQuit` quita de `FactionMap` (vía puerto claims), limpia `chatSpy`/`stuckInit`, decrementa contador y avisa; no cancela `HomeTimer`/`StuckTimer` (lo hace `PlayerEventListener`). `showInformation` mantiene el NPE si hay UUID aliado obsoleto. `PlayerDeathbanEvent` cancelable solo actúa con facción `autoRevive` y `lives > 0`, cancelando y restando 1 vida; el wrapper respeta `ignoreCancelled`.
- **Persistencia JSON vs Mongo**: JSON escribe siempre (incluso mapas vacíos) y `disable()` normaliza colores de sistemas a `&`; autoguardado y `/f save` pueden escribir `§`. `deleteAllPlayerFactions` JSON borra `players.json`, limpia `players`, elimina facciones no sistema de mapas y sobrescribe `factions.json`; Mongo hace `drop()` de `players` y `factions` y reinserta solo las sistema (si quedan; si el mapa queda vacío no escribe). `MongoFactionsStorage.writeFactions/writePlayers` devuelve false sin escribir con mapa nulo/vacío (sin log); JSON devuelve true y loguea. Los borrados Mongo de disband/leave se programan en `Tasks.async` sin espera y leen `members.keySet()` al ejecutarse; los borrados no se disparan con `LeaveReason.DISBAND`; no hay atomicidad JSON ni bloqueo frente a autoguardado/`/f save`/`disable`. En Mongo `factionFromDocument` usa `getInteger/getDouble/getBoolean` sin defaults (NPE por unboxing si falta campo), `get("allies", new ArrayList<>())`, `type` nulo implica `PlayerFaction`, y `Color.translate` al cargar más `additionalFactionSetup` al iniciar.

## Integración requerida

La integración se aplicó en `c067f4a`; la verificación final se repitió tras estabilizar los dobles de test en `766df2a` y `a05320e`.

La rama mantiene el comportamiento legado sin editar archivos compartidos: `new FactionsManager()` (JSON) y `new MongoFactionsManager()` (Mongo) auto-adjuntan y arrancan el módulo. Para cablearlo explícitamente en `Lazarus` y pasar a gestión por `Core` (+ tests de bootstrap), aplicar este parche mínimo (el `core` ya existe antes de `setupDatastore()`):

```java
// imports nuevos
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsClaims;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsJsonCodec;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsJsonFiles;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsListeners;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsLocations;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsLog;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsMongoCollections;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsScoreboards;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsServer;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsTimers;
import me.qiooip.lazarus.modules.factions.FactionsModule;
import me.qiooip.lazarus.modules.factions.api.FactionsScheduler;
import me.qiooip.lazarus.modules.factions.storage.JsonFactionsStorage;
import me.qiooip.lazarus.modules.factions.storage.MongoFactionsStorage;

// campo nuevo (después de los campos de managers existentes)
private FactionsModule factionsModule;
```

```java
private void setupDatastore() {
    if(Datastore.DATASTORE == Datastore.JSON) {
        FactionsModule module = new FactionsModule(
            new JsonFactionsStorage(new LegacyFactionsJsonFiles(), new LegacyFactionsJsonCodec()),
            new LegacyFactionsSettings(),
            new LegacyFactionsMessages(),
            new LegacyFactionsScheduler(),
            new LegacyFactionsServer(),
            new LegacyFactionsTimers(),
            new LegacyFactionsClaims(),
            new LegacyFactionsScoreboards(),
            new LegacyFactionsLog(),
            new BukkitListenerRegistrar(this),
            new LegacyFactionsListeners(this));
        FactionsManager.attach(module);
        this.factionsModule = module;
        this.core.register(module);
        this.core.start();
        new ClaimManager();
        this.startProfilesModule(new JsonProfileStore(Config.USERDATA_DIR,
            new LegacyProfileJsonCodec(this.getGson())));
    } else {
        this.mongoManager = new MongoManager();
        FactionsScheduler scheduler = new LegacyFactionsScheduler();
        FactionsModule module = new FactionsModule(
            new MongoFactionsStorage(new LegacyFactionsMongoCollections(), new LegacyFactionsLocations(), scheduler),
            new LegacyFactionsSettings(),
            new LegacyFactionsMessages(),
            scheduler,
            new LegacyFactionsServer(),
            new LegacyFactionsTimers(),
            new LegacyFactionsClaims(),
            new LegacyFactionsScoreboards(),
            new LegacyFactionsLog(),
            new BukkitListenerRegistrar(this),
            new LegacyFactionsListeners(this));
        FactionsManager.attach(module);
        this.factionsModule = module;
        this.core.register(module);
        this.core.start();
        new MongoClaimManager();
        this.startProfilesModule(new MongoProfileStore(this.mongoManager.getUserdataRepo(), new SettingsCodec()));
    }
    new TimerManager();
}
```

Alternativa concisa usando el helper ya incluido en compat (equivale al bloque anterior; `createMongoModule` crea su propio `LegacyFactionsScheduler` compartido entre servicio y storage):
`FactionsModule module = LegacyFactionsWiring.createJsonModule(this);` o `createMongoModule(this)`, seguido de `FactionsManager.attach(module); this.factionsModule = module; this.core.register(module); this.core.start();`.

- **Orden obligatorio**: el módulo debe arrancar en `setupDatastore()` antes de construir `ClaimManager`/`MongoClaimManager`, antes de `ProfilesModule` y antes de `TimerManager`, y la fachada debe estar adjunta (`FactionsManager.attach`) antes de `module.start()` (los modelos congelados resuelven `FactionsManager.getInstance()` durante la carga de jugadores y eventos). Al cablear explícitamente hay que **eliminar** las llamadas actuales `new FactionsManager();` y `new MongoFactionsManager();` de `Lazarus` para no arrancar dos instancias/duplicar listeners; `MongoFactionsManager` puede borrarse en la limpieza posterior (0088) una vez migrado `Lazarus`.
- **Apagado**: conservar el orden exacto `ClaimManager.getInstance().disable();` → `FactionsManager.getInstance().disable();` (o `this.core.stop("factions");`, equivalente) → `TimerManager.getInstance().disable();` → `core.stop("profiles")` etc. `FactionsManager.disable()` delega en `module.stop()`; el `module.stop()` es idempotente, de modo que el `core.stop()` final no vuelve a guardar ni a limpiar. No mover `core.stop("factions")` a `disableManagers()` porque debe ejecutarse antes de `TimerManager.disable()`.
- **Mongo**: `MongoFactionsStorage` recibe `LegacyFactionsMongoCollections` (que resuelve `Lazarus.getInstance().getMongoManager().getFactionsRepo()/getPlayersRepo()` en cada uso), `LegacyFactionsLocations` y el `FactionsScheduler` compartido; el adaptador de borrado asíncrono reutiliza `Tasks.async` vía `LegacyFactionsScheduler`. No queda herencia `MongoFactionsManager extends FactionsManager`.
- **Limpieza futura**: cuando 0081/0082 migren claims/comandos/listeners, sustituir las llamadas directas a `FactionsManager` por `FactionsApi` y retirar `LegacyFactionsClaims`/`LegacyFactionsListeners` y la fachada.

## Verificación

- `mvn -B test` y `mvn -B package` en la VPS: **2170/2170** pruebas verdes (69 nuevas de este corte: 12 adaptadores legacy, 1 persistencia JSON real, 22 servicio, 8 eventos, 4 storage JSON, 14 storage Mongo, 6 módulo/fachada y 2 dominio). `ArchitectureTest`: 15/15 verde (incluye la nueva regla de lista negra). JAR de rama: `sha256 5218a5bbac0ab7b0de7079c5fbf3f483587e20501b61d5b93061e50ac19d84d9` (`/tmp/rb-factions-core/target/Lazarus.jar`).
- Dorados del legado (`Lazarus-1.4.6-baseline.jar`): 6/6 GOLDEN en 227,1 s (Paper 1.8.8 108,9 s; Spigot 1.7.10 118,1 s); las 3 trazas son idénticas entre servidores (`paper` vs `spigot` comparadas ignorando el campo `server`). Escenarios en `verification/scenarios/factions/scenarios.js`:
  - `factions-commands-roles-relations-chat`: crear/duplicado, invite/join, promote/demote, kick (capitán y líder), leave, rejoin tras invite, rename, open, join público, ally/ally accept/already/unally, focus/unfocus, friendlyfire, announcement, modos de chat (`faction`/`ally`/`public`), chat de facción, permiso denegado y `/f save`.
  - `factions-dtr-freeze-home-rally-focus-chatspy`: `setdtr`/`adddtr`/`removedtr`, `show`, `setfreeze 60s`/`thaw`, claim fixture, `sethome`, `home` desde safezone con `where`, `rally`/`removerally`, focus/unfocus, `chatspy` on/off + chat de facción, desconexión y save, con overrides `FACTION_MAX_ALLIES`, `FACTION_RALLY.*`.
  - `factions-json-persistence-restart`: sethome, announcement, friendlyfire, autorevive, open, stats admin (`setdtr` con clamp a 1.8, adddtr, setpoints, setbalance, setlives, setkills), `color Spawn &c`, invite/join, `/f save`, `stop`, `restart`, reconexión, `show` con campos persistidos, `show Spawn` con color, `home` desde spawn y `where` en 110.5.
- Control de dorados con JAR legado (sin `--write-golden`): 6/6 PASS en 149,1 s (Paper 73,9 s; Spigot 75,2 s).
- Control de dorados con JAR de la rama (auto-adjunto): 6/6 PASS en 151,1 s (Paper 73,8 s; Spigot 77,2 s), sin diferencias frente a los dorados.
- Integración en `Lazarus` aplicada en `c067f4a`: `setupDatastore` crea el módulo con `LegacyFactionsWiring` (JSON o Mongo), adjunta `FactionsManager`, lo registra en `Core` antes de `ClaimManager` y de `ProfilesModule`; se eliminan `new FactionsManager()`/`new MongoFactionsManager()` y el apagado conserva `ClaimManager.disable()` → `FactionsManager.disable()` → `TimerManager.disable()`.
- `mvn -B package` en la VPS con el cableado final: **2471/2471** pruebas verdes.
- JAR integrado: `sha256 34cf2d47d55ab978f2d0289124b369274de6858801b44e166a9e429e848aa407`.
- Suite `factions` contra el JAR integrado: **6/6 PASS** en 176,5 s (Paper 3/3 en 74,2 s; Spigot 3/3 en 102,4 s), sin diferencias frente a los dorados.
- Nota de infraestructura de pruebas: se sustituyeron los mocks Mockito de `Projectile`/`ThrownPotion` y los `mock(Server.class)` por dobles deterministas (`TestProjectile`, `TestServerProxy`) porque los métodos sintéticos 1.7 del jar de Paper 1.8.8 provocaban fallos intermitentes de `AbstractMethodError` según el orden de métodos resueltos por la JVM; los 2471 tests quedaron estables en ejecuciones repetidas.

## Límites conocidos

- El backend Mongo no se ejecuta en los escenarios reales (no hay Mongo en el fixture de servidores reales); su mapeo de documentos, bulkWrite, upsert, drops y borrados async se cubre con 14 pruebas unitarias con colecciones/cursor simulados y dobles propios. El arranque real con `DATASTORE=MONGO` queda pendiente de una verificación con instancia Mongo.
- Tras la integración, `MongoFactionsManager` queda como bootstrap sin uso desde `Lazarus`; su retiro corresponde a la limpieza de bootstrap (ADR 0088).
- Los escenarios reales no ejercitan expiraciones de timers (freeze/rally/home warmup/stuck), pérdida de DTR por muerte/combate, cancelación de `HomeTimer` al perder claim, `showInformation` con aliado obsoleto, doble incremento de `onlineMemberCount` al recargar con jugadores online, monedas/economía de facción, ni todas las ramas de permisos de los 71 subcomandos; se cubren por unitarias o quedan para ADR 0081/0082/0083.
- Los 3 listeners legados de facciones (`BlockEventListener`, `EntityEventListener`, `PlayerEventListener`) y `claim/`/`commands/` permanecen sin migrar por alcance (0081/0082); el módulo los registra a través de `LegacyFactionsListeners` y conserva sus interacciones por la fachada y `FactionsClaims`.
- La fachada congela la superficie pública usada por consumidores (incluidos `getFactions/getFactionNames/getPlayers/getChatSpy/getStuckInit`); no expone los antiguos getters Lombok de ficheros/`saveTask` ni los métodos protegidos `loadFactions/loadPlayers/additionalFactionSetup/stripFactionColor`, ahora internos del módulo. `MongoFactionsManager` deja de ser subclase de `FactionsManager` (solo bootstrap legacy). Al cablear explícitamente el módulo en `Lazarus` deben retirarse los constructores auto-adjuntos para evitar doble arranque.
- Los modelos congelados siguen llamando internamente a singletons legacy (`FactionsManager`, `TimerManager`, `ScoreboardManager`, `Lazarus`, etc.); eliminarlos requiere los cortes de modelos/timers/scoreboard/tab posteriores.
- Se conservan las condiciones de carrera y falta de atomicidad heredadas: autoguardado/`/f save` concurrentes con `disable` sobre JSON, `DtrRegenTimer`/freeze desde hilos de timer, y borrados Mongo async pendientes si el servidor se apaga inmediatamente.

## Estado tras ADR 0088

- Se retiraron `database/impl/MongoFactionsManager` y el constructor sin argumentos auto-adjunto de `FactionsManager`; el adjunto explícito sigue siendo `FactionsManager.attach(FactionsApi)`. `Lazarus` compone `FactionsModule` en `setupDatastore()` y lo apaga con `core.stop("factions")` en el orden `claims` → `factions` → `timers` → `profiles`. Las menciones anteriores a auto-adjuntos, reflexión y limpieza pendiente en 0088 son históricas; los datos de verificación de este ADR no se modificaron.
