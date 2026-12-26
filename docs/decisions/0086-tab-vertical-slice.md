# ADR 0086: corte vertical de Tab

- Estado: aceptada, verificada en servidor real e integrada
- Fecha: 2026-12-26
- Base: `86f3776` (ADR 0083 y claims/glass/selection integrados)

## Contexto

El subsistema de tab legacy (13 archivos, 1096 líneas) concentraba `TabManager`, `TabUpdater`/`TabUpdaterImpl`, `PlayerTab_1_7/1_8`, `TabReflection_1_7/1_8`, los contratos `PlayerTab`, `TabModule`, `ParametrizedTabModule` y `TabUpdater`, y los módulos `FactionInfoModule`, `NextKothModule` y `PlayerListModule`. `TabManager` construía el updater y `PlayerListModule` en su constructor, cargaba los jugadores online de forma síncrona, enviaba cabecera/pie a clientes `>= 47` y registraba sus seis handlers de eventos de facción/jugador. El updater configurable creaba un `ScheduledThreadPoolExecutor(1)` llamado `Tab Thread - %d` con `setRemoveOnCancelPolicy(true)`, tarea fija de 200 ms programada 10 ticks después, un contador global `AtomicInteger` con `% 5`, líneas iniciales y placeholders leídos de `tab.yml` en construcción y los módulos integrados `FactionInfoModule` y `NextKothModule`; `PlayerListModule` se invocaba aparte desde el gestor. El paquete `tab` era consumido por comandos de facciones (`updateFactionPlayerList`), `Lazarus` (`TAB_ENABLED`, `tab.yml`) y los adaptadores/updaters de scoreboard/tab; `PlayerTab` es el contrato que usan los módulos de tab y `TabManager` es el punto de entrada de comandos y tests legacy.

El `ArchitectureTest` ya permitía los modelos/contratos `tab.PlayerTab`, `tab.module.TabModule`, `tab.module.ParametrizedTabModule` y `tab.task.TabUpdater`, y bloqueaba `tab.nms`, `tab.reflection`, `tab.module.impl`, `TabManager` y `TabUpdaterImpl` para código de `modules`. No se modificó `ArchitectureTest.java`.

## Decisión

### Módulo, dominio y contratos compartidos

- El paquete `modules/display` compartido con el ADR 0085 contiene `TabModule` (`Module`, `name() = "tab"`) y `TabService` en `modules/display/tab`; reutiliza los puertos comunes `DisplayServer`, `DisplayScheduler`, `DisplayNms`/`DisplayClient`, `DisplayFormatting`, `DisplayFactions`, `DisplayClaims`, `DisplayStaff`, `DisplayProfiles`, `DisplayGames`, `TabConfig` y los adaptadores de vista de juegos (`RunningKothView`, `DisplayGames`) y formato.
- `TabConfig` encapsula el `ConfigFile` `tab.yml` capturado en la construcción (equivalente al acceso legacy a `Lazarus.getInstance().getTabFile()`): `list(path)` delega en `ConfigFile.getStringList` (traducido, como el legado) y `section(path)` devuelve una vista de `ConfigurationSection` con métodos crudos (`getBoolean/getInt/getString/getStringList`), reproduciendo la asimetría legacy entre columnas traducidas y secciones crudas.
- Se conservan `tab.PlayerTab` y `tab.task.TabUpdater` sin modificar. `tab.module.TabModule` y `tab.module.ParametrizedTabModule` se mantienen como contratos abstractos congelados para módulos externos; se retiró Lombok y se añadió un constructor protegido `(boolean enabled, int startSlot)` para los módulos integrados, manteniendo el constructor público `(String configSection)` que lee `tab.yml` como el legado. `modules/display/tab/FactionInfoModule`, `NextKothModule` y `PlayerListModule` extienden esos contratos y consumen la configuración por `TabConfig`.
- `modules/display/tab/TabUpdaterImpl` implementa `TabUpdater` (el contrato legacy) y reproduce el updater real; `TabService` implementa `TabLookup` y el listener con los seis handlers legacy.

### Servicio, fachada y ciclo de vida

- `TabService` reproduce `TabManager`: construye primero el updater (que programa `setupTasks` a 10 ticks y carga columnas/módulos), inicializa el mapa `ConcurrentHashMap<UUID, PlayerTab>`, crea `PlayerListModule` y en `start()` carga los jugadores online de forma síncrona antes de registrar el listener; `stop()` cancela el updater, desregistra solo los tabs de jugadores online (dejando sin desregistrar los offline, rareza legacy), limpia el mapa y desregistra el listener del módulo.
- `TabManager` queda como fachada congelada `Listener`: conserva las constantes públicas `VALUE`/`SIGNATURE`, `attach(TabModule)`, constructor sin argumentos auto-adjunto, getters `getTab/getUpdater`, `loadTab`, `removeTab`, `registerTabModule(me.qiooip.lazarus.tab.module.TabModule)`, `updateFactionPlayerList`, `setUpdater`, `disable`, y los seis handlers `onFactionRename`, `onPlayerJoinFaction`, `onPlayerLeaveFaction`, `onFactionDisband`, `onPlayerJoin`, `onPlayerQuit` con las mismas anotaciones/prioridades delegando al servicio. Se añadió `getInstance()` estático además del campo `instance` para el patrón de fachadas; los consumidores existentes no se modifican.
- `tab.task.TabUpdaterImpl` queda como envoltorio fino de delegación al updater del módulo porque `ArchitectureTest` referencia su literal de clase; el constructor histórico `(TabManager)` sigue existiendo.

### Updater, módulos y rarezas preservadas

- `modules/display/tab/TabUpdaterImpl` crea `ScheduledThreadPoolExecutor(1, newThreadFactory("Tab Thread - %d"))`, `setRemoveOnCancelPolicy(true)`, `scheduleAtFixedRate(this, 0, 200, MILLISECONDS)`, y programa el arranque con `syncLater(..., 10L)`. Mantiene `HashMap` para `updates` e `initialSet`, `AtomicInteger counter` global, `locationSlot`/`locationFunction` mutables y `oldLinesCount` compartido por todas las tablas del módulo.
- `loadInitialSet` recorre `LEFT`, `CENTER`, `RIGHT`, `FAR_RIGHT` incrementando el slot por cada línea (incluidas vacías/placeholders) y guarda solo líneas no vacías sin `<...>`; `loadUpdates` hace lo mismo una segunda vez, interpreta `<location>` como función `temp + "(" + blockX + ", " + blockZ + ") [" + dirección + "]"` con la tabla de 8 direcciones y `Math.round(yaw / 45f) & 7`, y descarta líneas sin placeholder conocido (`<kills>`, `<deaths>`, `<lives>`, `<balance>`, `<faction>`, `<online>`); `<online>` usa `max(online - vanishedAmount, 0) + "/" + maxPlayers` vivo.
- `run()` recorre `server.onlinePlayers()`, ignora jugadores sin tab, incrementa el contador global solo tras esa comprobación, ejecuta módulos habilitados y `updates` cuando `counter % 5 == 0` y aplica la línea de localización en cada tick si existe; el try/catch rodea el bucle entero y una excepción aborta el tick con stacktrace, como el legado.
- `FactionInfoModule` conserva el orden ENABLED/START_SLOT, la lectura de listas crudas `NO_FACTION`/`IN_FACTION`, el `toArray(new String[2])` con posible relleno nulo y el recorte de `<dtr>`/`<home>` solo en la fila de facción, y el `apply` con prefijo `dtr + "&7/" + maxDtr` y `home` sin facción o con facción.
- `NextKothModule` captura listas y funciones en constructor; `NONE_SCHEDULED` devuelve líneas constantes; `SCHEDULED` detecta en orden `<startTime>` (formato `StringUtils.formatMillis(start - now)`), `<eventName>` y literal; `RUNNING_KOTH` detecta en orden `<capTime>`, `<location>`, `<world>`, `<kothName>` y literal; `apply` prioriza KOTH en ejecución (`firstRunningKoth`), luego evento programado o ninguno, y limpia con cadenas vacías las líneas sobrantes cuando `linesCount < oldLinesCount` usando el contador compartido.
- `PlayerListModule` conserva `START_SLOT`, `NUMBER_OF_PLAYERS`, `FACTION_NAME_COLOR`, `PLAYER_COLOR`, la limpieza de `startSlot..startSlot+numberOfPlayers+1` inclusive, el orden por rol descendente (`m2.role.ordinal - m1.role.ordinal`), filtro de miembros con `getPlayer() != null`, límite y formato `playerColor + role.prefix + name`; `apply(tab)` sin parámetro resuelve la facción por `DisplayFactions` y `clearFactionPlayerList(null)` es no-op.
- `TabService.loadTab` crea el tab con `DisplayNms.newPlayerTab`, lo guarda, llama `updater.initialSet(tab)`, envía cabecera/pie solo si `clientVersion >= 47` y programa en async la aplicación de `PlayerListModule` a los miembros online de la facción; `removeTab` desregistra el tab, lo quita y re-aplica la lista de facción a los online (incluida la rareza de NPE legacy si algún tab online es nulo); los eventos de facción usan las mismas tareas async y `onPlayerJoin` programa `loadTab` a 5 ticks; `onPlayerLeaveFaction(DISBAND)` se ignora; `onFactionDisband` limpia las listas de facción de los online.
- `PlayerTab_1_7/1_8` conservan protocolo y rarezas: 80 `GameProfile` con skin en blanco vía `DisplaySkins`/`TabReflection` para versión `>=47` (con `List` en 1.7 y array en 1.8); en versiones `<47` envían removals de jugadores online y en 1.8 programan adds `asyncLater(5L)`, mientras 1.7 no los reprograma; 1.7 limita `index > 60` con `clientVersion < 47` y usa siempre equipos/prefijo-sufijo (split en 16 o 15 si hay `§` en índice 15 y `getLastColors`), 1.8 con `>=47` usa `UPDATE_DISPLAY_NAME` y con `<47` equipos con el mismo split; nombres de equipo por `ChatColor.values()[index/10] + [index%10] + RESET`; `unregister` solo envía removals si la versión es `>=47`; `set` traduce `&`, ignora líneas repetidas por `contents` y trunca el sufijo a 16. Los wrappers `TabReflection_1_7/1_8` mantienen exactamente los setters reflectivos de `PacketPlayOutPlayerInfo` y sus acciones `0/4` en 1.7 y `ADD_PLAYER/REMOVE_PLAYER/UPDATE_DISPLAY_NAME` en 1.8; la cabecera/pie sigue usando `sendHeaderAndFooter` de `NmsUtils` a través de `LegacyDisplayNms`.

### Adaptadores compat e integración con NmsUtils

- `compat/lazarus/LegacyDisplayWiring.createTabModule(Plugin)` construye `LegacyTabConfig` sobre `Lazarus.getInstance().getTabFile()` y cablea `TabConfig`, `DisplayServer/Scheduler/Nms/Formatting/Factions/Claims/Staff/Profiles/Games` y `BukkitListenerRegistrar`; `createTabUpdater(TabManager)` construye el updater del módulo para el envoltorio legacy. Todos los adaptadores leen Config/Language/Facciones/Claims/Staff/Perfiles/Juegos en vivo; `LegacyTabConfig` captura el `ConfigFile` actual en su construcción, igual que el legado.
- `NmsUtils_1_7/1_8` usan `LegacyDisplayNmsInstances.tab1_7/1_8` para `getNewPlayerTab`, `scoreboard1_7/1_8` para `getNewPlayerScoreboard` y `playerScoreboard1_7/1_8` para `getPlayerScoreboard`, conservando `getClientVersion`, `sendHeaderAndFooter` y `getBukkitExecutor` sin cambios y sin tocar abilities/classes/handlers. `NmsUtils.java` no se modifica.

## Rarezas preservadas

- Hilo único `Tab Thread - %d`, arranque a 10 ticks, periodo 200 ms, política de cancelación, contador global `%5`, `HashMap` de updates/initialSet, línea de localización evaluada cada tick, `oldLinesCount` compartido entre tablas, orden de prioridad KOTH/evento/ninguno y limpieza de sobrantes con huecos.
- Configuración de `tab.yml` capturada en construcción: `FactionInfoModule`/`NextKothModule`/`PlayerListModule` leen sus secciones crudas (sin traducir `&`) y el updater lee columnas traducidas; `PlayerTab.set` vuelve a traducir al aplicar. La recarga de archivos no afecta a instancias ya construidas, como en el legado.
- Lista de facciones: limpieza de rango con extremo extra `startSlot + numberOfPlayers + 1`, orden de roles descendente, filtrado por miembro online, límite `limit(numberOfPlayers)`, color/rol/nombre concatenados y reaplicación en eventos de facción; rareza de NPE al aplicar a un tab nulo se mantiene.
- Protocolo de tab 1.7/1.8: 80 entradas, 60/80 arrays de equipos, perfiles con textura vacía, `§` en índice 15, truncados de 16, `UPDATE_DISPLAY_NAME` solo 1.8 `>=47`, `removePlayersFromTab` con delay de 5 ticks solo 1.8, `index > 60` ignorado en clientes antiguos y `unregister` condicionado a `>=47`. `VALUE`/`SIGNATURE` de skin se duplican exactamente en `DisplaySkins` y permanecen también en la fachada `TabManager`.
- La detección de versión de cliente sigue viniendo de `NmsUtils.getClientVersion` (ViaVersion/ProtocolSupport/47 en 1.8 y NetworkManager en 1.7) a través de `DisplayClient`, y la petición de cabecera/pie sigue en `NmsUtils.sendHeaderAndFooter`.

## Pruebas y verificación

- `mvn -B package` en la VPS (`/tmp/rb-display`, JDK 8, Maven 3.9.9) con el arnés recompilado: **2780/2780** pruebas verdes (73 nuevas sobre las 2707 previas; `ArchitectureTest` 22/22).
- Pruebas nuevas de tab en `src/test/java/me/qiooip/lazarus/modules/display/**`: `TabServiceTest`, `TabUpdaterImplTest`, `FactionInfoModuleTest`, `NextKothModuleTest`, `PlayerListModuleTest`, pruebas NMS de `PlayerTab` 1.7/1.8 (paquetes de perfiles, removals, display name, delay 5 ticks, límites de índice, split de líneas), `DisplayFacadesTest`, `LegacyDisplaySettingsAdaptersTest`, `LegacyDisplayServiceAdaptersTest`, `LegacyDisplayGamesAdapterTest`, `LegacyDisplayWiringTest` y dobles de dominio (`PlaceholderTemplate`, `TabLineSplitter`, `CompassDirection`). Se usan dobles propios para scheduler/servidor/config/facciones/juegos; Mockito solo para tipos Bukkit/Facciones/Userdata; no se mockean clases NMS selladas.
- Suite real `display` (3 escenarios, 6 ejecuciones) contra el JAR de la rama con auto-adjunto: **6/6 PASS** en 114,2 s (Paper 1.8.8 3/3 en 55,2 s; Spigot 1.7.10 3/3 en 59,0 s), sin tocar escenarios, dorados ni `normalize.js`.
- Control legado de la misma suite con `Lazarus-1.4.6-baseline.jar`: **6/6 PASS** en 96,6 s (Paper 3/3 en 47,0 s; Spigot 3/3 en 49,6 s).
- Regresión con la suite `staff` existente (incluye vanish/tab relations/staff mode) contra el JAR de la rama: **10/10 PASS** en 217,0 s (Paper 5/5 en 108,2 s; Spigot 5/5 en 108,8 s).
- Artefactos: `target/Lazarus.jar` (reconstrucción final) `sha256 0783630ec9a9e2cf544ff5219f858a28e49acb08729aba7c34ca8f497d461d76`; `verification/harness-plugin/target/RedbirdHarness.jar` `sha256 ff01b2073225d111a16322879fd349d13004bb2347b0898052069df0a05d25f6`.

## Integración requerida

Aplicada en `c3923c04`; se conserva como referencia exacta.

La rama funcionaba sin modificar `Lazarus` porque `new TabManager()` (y `new ScoreboardManager()`) autoadjuntos crean, adjuntan y arrancan sus módulos; verificado con el JAR de rama y las suites display/staff. Para gestión explícita por `Core`, aplicar este parche exacto en `src/main/java/me/qiooip/lazarus/Lazarus.java` (archivo propiedad del lead):

```java
import me.qiooip.lazarus.compat.lazarus.LegacyDisplayWiring;
import me.qiooip.lazarus.modules.display.ScoreboardModule;
import me.qiooip.lazarus.modules.display.TabModule;
```

Campos nuevos junto a `@Setter private TabManager tabManager;`:

```java
private ScoreboardModule scoreboardModule;
private TabModule tabModule;
```

En `setupManagers()`, al inicio del bucle `for(Field field : this.getClass().getDeclaredFields())` (antes de la rama de `GlassManager`; el campo `scoreboardManager` conserva la posición legacy de arranque):

```java
if(field.getType() == ScoreboardManager.class) {
    field.setAccessible(true);
    this.scoreboardModule = LegacyDisplayWiring.createScoreboardModule(this);
    this.scoreboardManager = ScoreboardManager.attach(this.scoreboardModule);
    this.core.register(this.scoreboardModule);
    this.core.start();
    field.set(this, this.scoreboardManager);
    continue;
}
```

En `setupManagers()`, sustituir:

```java
if(Config.TAB_ENABLED) {
    this.tabManager = new TabManager();
}
```

por:

```java
if(Config.TAB_ENABLED) {
    this.tabModule = LegacyDisplayWiring.createTabModule(this);
    this.tabManager = TabManager.attach(this.tabModule);
    this.core.register(this.tabModule);
    this.core.start();
}
```

En `onDisable()`, sustituir:

```java
this.scoreboardManager.disable();
if(Config.TAB_ENABLED) this.tabManager.disable();
```

por:

```java
this.core.stop("scoreboard");
if(Config.TAB_ENABLED) this.core.stop("tab");
```

Orden obligatorio: `scoreboard` arranca en la posición del campo `scoreboardManager` (tras facciones/claims/glass/selection/timers/staff), `tab` arranca al final del bucle si `Config.TAB_ENABLED`, y `onDisable()` mantiene `scoreboard` → `tab` → `ClaimManager.disable()` → `FactionsManager.disable()` → `TimerManager.disable()` → `core.stop("profiles")` antes de `disableManagers()`. Los constructores sin argumentos autoadjuntos se conservan para compatibilidad y no se usan con este parche. No se editan `Lazarus`, `README.md`, `pom.xml`, `docs/refactor-backlog.md`, `verification/**` ni `ArchitectureTest.java` en este corte.

- **Integración aplicada (`c3923c04`)**: se aplicó el parche de `Lazarus.java` (imports, campos `scoreboardModule`/`tabModule`, arranque de `ScoreboardModule` y `TabModule` con `attach`, apagado con `core.stop("scoreboard")`/`core.stop("tab")`); `NmsUtils_1_7/1_8` ya venían actualizados en la rama.
- `mvn -B package` en la VPS (`/tmp/rb-display-integration`) con el cableado final: **2959/2959** pruebas verdes; `ArchitectureTest` 22/22.
- JAR integrado: `sha256 906bcefbd2ab86cedacac047917f94f1db3fd9edc6e58803817735616682ff34`.
- Suites reales contra el JAR integrado: `display` **6/6 PASS** en 107,9 s (Paper 3/3 en 53,6 s; Spigot 3/3 en 54,2 s); `staff` **10/10 PASS** en 201,4 s (Paper 5/5 en 100,3 s; Spigot 5/5 en 101,2 s); `factionscommands` **6/6 PASS** en 167,7 s (Paper 3/3 en 83,2 s; Spigot 3/3 en 84,5 s), sin diferencias frente a los dorados.
## Límites conocidos

- Las pruebas de protocolo usan `CraftScoreboard` real por reflexión, `Player` simulado y `PacketSink`, porque Mockito no puede generar subclases en paquetes NMS sellados; los paquetes reales y el envío por `CraftPlayer` se verifican en servidores reales con las suites display y staff. Las ramas `<47` de `removePlayersFromTab` con jugadores online no se ejecutan en los escenarios reales de Paper 1.8.8/Spigot 1.7.10 (ambos usan protocolo 47/5; 1.7.10 usa versión 5 en el bot, por lo que sí se ejerce el setup de 60 entradas y la rama de índice >60 en unitarias, mientras el delay de 5 ticks de 1.8 se cubre con el scheduler falso).
- No se añadieron escenarios/dorados nuevos ni se tocó `normalize.js`; se reutilizan los 3 escenarios y 6 dorados de display, más la regresión staff. No se probó `/lazarus reload` en servidor real; las capturas de configuración se cubren en unitarias (`LegacyTabConfig` y módulos).
- La rama `Lunar`/nametags del protocolo de tab (no aplica a `PlayerTab`, sí al scoreboard) y la integración Lunar real quedan para ADR 0087; aquí solo se valida la delegación de `LegacyDisplayLunar`.
- `tab.task.TabUpdaterImpl` permanece como envoltorio legacy por la referencia de clase de `ArchitectureTest`; su retirada corresponde a la limpieza del ADR 0088.

## Estado tras ADR 0088

- Se retiraron `tab/TabManager.java` y el wrapper legacy `tab/task/TabUpdaterImpl`; `TabModule`/`TabService` son la única vía de ciclo de vida y `updateFactionPlayerList` se invoca con `Lazarus.getInstance().getTabModule().service().updateFactionPlayerList(...)`. Se conservan `PlayerTab`, `TabUpdater`, los contratos `tab/module/*` y `LegacyDisplayWiring.createTabModule`. `ArchitectureTest` dejó de referenciar `TabManager`/`TabUpdaterImpl` (21 reglas). Los datos de verificación de este ADR son históricos y no se modificaron.
