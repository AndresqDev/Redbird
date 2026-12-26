# ADR 0085: corte vertical de Scoreboard

- Estado: aceptada, verificada en servidor real e integrada
- Fecha: 2026-12-26
- Base: `86f3776` (ADR 0083 y claims/glass/selection integrados)

## Contexto

El subsistema de scoreboard legacy (11 archivos, 1608 líneas) concentraba `ScoreboardManager`, `PlayerScoreboard_1_7/1_8`, `ScoreboardBase_1_7/1_8`, `ScoreboardReflection_1_7/1_8`, `ScoreboardUpdater`/`ScoreboardUpdaterImpl` y los contratos `PlayerScoreboard`, `ScoreboardInput` y `ScoreboardUpdater`. `ScoreboardManager` mantenía `ConcurrentHashMap<UUID, PlayerScoreboard>`, `HashSet<UUID> staffSb` (pese a no ser concurrente), el updater y once handlers de Bukkit/Facciones; su constructor construía el updater, programaba la carga de jugadores online y registraba el listener. El updater legacy creaba un `ScheduledThreadPoolExecutor(2)` llamado `Scoreboard Thread - %d`, con `setRemoveOnCancelPolicy(true)`, tarea fija de 100 ms programada 10 ticks después de arrancar y captura en constructor de las funciones de placeholder de Conquista, KoTH y foco de facción. El paquete `scoreboard` era consumido por facciones (`PlayerFaction`, comandos de facciones), habilidades/clases (`PlayerScoreboard`), timers (`CustomTimer`, `ScoreboardTimer`), SOTW, staff (`StaffTabRelations`), staff commands (`StaffScoreboard`), timers scoreboard, adaptadores compat existentes y tests que inyectan `ScoreboardManager.instance` por reflexión.

El `ArchitectureTest` de partida ya estaba preparado para este corte: permite los modelos congelados `scoreboard.PlayerScoreboard`, `scoreboard.ScoreboardInput`, `scoreboard.task.ScoreboardUpdater`, `tab.PlayerTab`, `tab.module.TabModule`, `tab.module.ParametrizedTabModule` y `tab.task.TabUpdater`, y bloquea paquetes/implementaciones legacy (`scoreboard.base/nms/reflection`, `ScoreboardManager`, `ScoreboardUpdaterImpl`, `tab.nms/reflection/module.impl`, `TabManager`, `TabUpdaterImpl`, `lunarclient.LunarClientManager/CooldownManager/WaypointManager/TeamViewTask`). No se modificó `ArchitectureTest.java`.

## Decisión

### Módulo y API explícita

- Nuevo paquete `me.qiooip.lazarus.modules.display` con dos `Module` explícitos que comparten `api/domain/nms`:
  - `ScoreboardModule` (`name() = "scoreboard"`) compone `ScoreboardService` y expone `service()`.
  - `TabModule` (`name() = "tab"`) compone `TabService` y expone `service()`.
- `modules/display/api` contiene contratos explícitos de frontera: `DisplayServer`, `DisplayScheduler`, `DisplayFormatting`, `DisplayNms`/`DisplayClient`, `DisplayFactions`, `DisplayClaims`, `DisplayStaff`, `DisplayProfiles`, `DisplayLunar`, `ScoreboardSettings`, `ScoreboardMessages`, `ScoreboardTimers`, `ScoreboardAbilities`, `ScoreboardPvpClass`, `ScoreboardSotw`, `DisplayGames`, `ConquestView`, `RunningKothView`, `TabConfig` y los lookups de tarea `ScoreboardLookup`/`TabLookup`.
- `modules/display/domain` es Java puro sin Bukkit: `PlaceholderTemplate` (parseo exacto de `ServerUtils.parsePlaceholderFunction`), `ScoreboardEntry` (sin `equals`/`hashCode`, identidad como `ScoreboardInput`), `ScoreboardEntries` (reparto 16/32 y truncado de tiempo a 16), `TabLineSplitter` (reparto 16/color en índice 15 y cola de colores inyectada) y `CompassDirection` (tabla de 8 direcciones).
- `modules/display/nms` contiene la implementación real de protocolo: `ScoreboardBase_1_7/1_8`, `PlayerScoreboard_1_7/1_8`, `ScoreboardReflection_1_7/1_8`, `TabReflection_1_7/1_8`, `DisplayNmsFactory`, `DisplaySkins`, `ReflectionFields` y la costura `PacketSink` para inyectar envío de paquetes en pruebas; en producción el sink es nulo y se usa la ruta CraftPlayer original.

### Servicio, fachada y ciclo de vida

- `ScoreboardService` reproduce `ScoreboardManager`: `ConcurrentHashMap` de scoreboards, `HashSet` de `staffSb`, updater por defecto, carga inicial programada con `scheduler.sync(...)` en `start()`, alta/baja, toggles de staff con los mensajes de `Language.PREFIX + STAFF_SCOREBOARD_*`, actualizaciones async (`Tasks.async`), once handlers con las mismas anotaciones/prioridades (`ignoreCancelled = true` en eventos de facción), `fixInvisibilityForPlayer` con `ServerUtils.getEffect`, `updateFactionPlayer` y `updateTabRelations` con las tres sobrecargas. `start()` registra el listener del servicio; `stop()` cancela el updater, desregistra todos los scoreboards y limpia el mapa sin limpiar `staffSb` ni `setUpdater`; también desregistra el listener del módulo (el legado no lo hacía porque `disable()` coincidía con `disablePlugin`).
- `scoreboard.ScoreboardManager` queda como fachada congelada `Listener` + `ManagerEnabler`: conserva `private static ScoreboardManager instance`, `getInstance()`, constructores sin argumentos (auto-adjunto) y `(ScoreboardModule)`, `attach(ScoreboardModule)`, getters `getScoreboards/getStaffSb/getUpdater`, todos los métodos públicos y los once handlers delegando al servicio con las mismas anotaciones. Los tests existentes que inyectan `instance` por reflexión y los adaptadores `LegacyStaffTabRelations`, `LegacyFactionsScoreboards`, `LegacySotwScoreboard`, `LegacyTimersScoreboard`, `LegacyStaffCommandsScoreboards` siguen funcionando sin cambios.
- `scoreboard.task.ScoreboardUpdater` y `PlayerScoreboard`/`ScoreboardInput` se conservan congelados sin modificar. `scoreboard.task.ScoreboardUpdaterImpl` queda como envoltorio fino de delegación al updater del módulo porque `ArchitectureTest` referencia su literal de clase; el constructor histórico `(Lazarus, ScoreboardManager)` sigue existiendo.

### Updater y placeholders

- `modules/display/scoreboard/ScoreboardUpdaterImpl` implementa `ScoreboardUpdater`: captura en constructor las funciones `conquestFactionFunction`, `kothNameFunction` y `factionFocusFunction` a partir de los ajustes vivos en ese instante; programa `setupTasks` con `syncLater(..., 10L)`; crea `ScheduledThreadPoolExecutor(2, newThreadFactory("Scoreboard Thread - %d"))` con `setRemoveOnCancelPolicy(true)` y `scheduleAtFixedRate(this, 0, 100, MILLISECONDS)`; `cancel()` cancela el futuro y hace `shutdownNow()`.
- `run()` conserva el orden exacto: `clear()` de cada scoreboard, salida si no hay scoreboard o userdata, `update()` y `continue` si el jugador tiene scoreboard desactivado, luego staff (`staffMode`/`vanish` con `isStaffSb`), misceláneas (kitmap o claim, `CustomTimer.handleScoreboardUpdate`, reboot), conquista (entradas roja/azul/verde/amarilla, hasta 3 facciones con `CONQUEST_FACTION_FORMAT`), juegos (rey, DTC, KOTH en ejecución con `KOTH_PLACEHOLDER`, dragón), timers de scoreboard (recorrido por `getScoreboardTimers` con la distinción `SystemTimer/SotwTimer/PlayerTimer`), facciones (foco y rally con/sin Y), clase PvP, habilidades (global + activas), `addLinesAndFooter()`, `setUpdate(true)` si procede y `update()`. El try/catch envuelve el bucle completo: una excepción por jugador aborta el tick y se imprime stacktrace, igual que el legado.

### Jugadores, protocolo y rarezas preservadas

- `PlayerScoreboard_1_7/1_8` conservan: objetivo `lazarus` tipo dummy en sidebar, título de config, equipos `§8§3members`, `§8§4allies`, `§8§2archers`, `§8§1focused`, `§8§5enemies`, `§8§6sotw`, `§8§7staff` con prefijos de config y `canSeeFriendlyInvisibles`; invisibilidad 1.7 intenta `registerNewTeam(String, boolean)` por reflexión con nombre `§8§7invis` y fallback nulo silencioso (rareza de Spigot 1.7), mientras 1.8 usa `§8§8invis` con `NameTagVisibility.NEVER`; tamaño máximo 11 con footer activo y 13 sin él; `add` ignora vacíos y excedentes, trunca el tiempo a 16 y divide valores <=16, <=32 y >32 (últimos 32 en dos mitades); `addLine` respeta `AFTER_EVERY_SECTION`, `lastLine` y tamaño; `addEmptyLine` usa el color vivo de línea; `addLinesAndFooter` inserta la línea azul al inicio, quita la última si footer activo y `lastLine`, añade reset `§b§r`, footer partido o entero y línea verde si no es invisible; `entryCache` compara por identidad (`ScoreboardEntry` sin equals), conserva `EMPTY_INPUT` estático, limpia cache al reducir entradas y emite `resetScore` para entradas desaparecidas; `unregister` desregistra objetivos/equipos, resetea scores NMS y anula `player`; `updateTabRelations` aplica el orden staff/personaje propio/sin facción (invis, archer, sotw, enemies) y con facción (invis fuera de miembro/aliado, focused, member, ally, archer, sotw, enemy), usa prefijos de equipo para Lunar y llama `overrideNametag` solo con `LUNAR_CLIENT_API_ENABLED` y `NAMETAGS_ENABLED`.
- La antigua constante estática `SB_LINE = Config.SCOREBOARD_LINE_COLOR + ChatColor.STRIKETHROUGH + "------"` se conserva mediante `LegacyDisplayScoreboardSettings.LinePrefix` (clase anidada con `static final` inicializada perezosamente en la primera llamada a `linePrefix()`, que coincide con la carga de `PlayerScoreboard`); `lineColor()` sigue leyéndose vivo para `addEmptyLine`, reproduciendo la rareza de recarga de `/lazarus reload`.
- `ScoreboardBase_1_7/1_8` conservan la resolución de scoreboard (`player.getScoreboard() == main ? newScoreboard() : player.getScoreboard()`), la construcción reflectiva de `CraftScoreboard(new ScoreboardServer(server))` y los packets por `CraftPlayer.playerConnection.sendPacket`, con `packetHandler` nulo sin envío. `ScoreboardReflection_1_7/1_8` replican exactamente los nombres de campos y acciones (1.7 acción entera `0`/`2`; 1.8 `EnumScoreboardAction.CHANGE`/acción `2` y campo `h` de equipo). Los `MethodHandle` se conservan en campos `static final` asignados en bloque estático con la misma tolerancia a fallos (impresión de stacktrace y handles nulos).

### Adaptadores compat e integración con NmsUtils

- Nuevos adaptadores en `compat/lazarus`: `LegacyDisplayWiring` (factoría de ambos módulos y de los updaters de fachada), `LegacyDisplayScoreboardSettings`, `LegacyDisplayScoreboardMessages`, `LegacyDisplayServer`, `LegacyDisplayScheduler`, `LegacyDisplayFormatting`, `LegacyDisplayNms`, `LegacyDisplayNmsInstances`, `LegacyDisplayFactions`, `LegacyDisplayClaims`, `LegacyDisplayStaff`, `LegacyDisplayProfiles`, `LegacyDisplayLunar`, `LegacyDisplaySotw`, `LegacyDisplayGames`, `LegacyDisplayScoreboardTimers`, `LegacyDisplayScoreboardAbilities`, `LegacyDisplayScoreboardPvpClass` y `LegacyTabConfig`. Todos leen Config/Language/ConfigFile/Facciones/Claims/Timers/Staff/Perfiles/Userdata/Juegos/Lunar en vivo en cada llamada, salvo las capturas que el legado hacía en constructor o en carga de clase; `LegacyDisplayGames.runningKoths()` devuelve una vista perezosa sobre la lista viva y `LegacyDisplayScoreboardTimers` recorre los timers en el mismo orden con las mismas comprobaciones de instancia.
- `NmsUtils_1_7`/`NmsUtils_1_8` solo cambian en las secciones de scoreboard/tab/factorías: `getNewPlayerScoreboard` delega en `LegacyDisplayNmsInstances.scoreboard1_7/1_8`, `getNewPlayerTab` en `tab1_7/1_8` y `getPlayerScoreboard` en `playerScoreboard1_7/1_8`; se eliminan los `new PlayerScoreboard_*`/`new PlayerTab_*` y el `newScoreboard()` privado duplicado, que pasa a `ScoreboardBase_*`. `getClientVersion`, `sendHeaderAndFooter` y `getBukkitExecutor` se conservan intactos y se consumen desde el módulo a través de `LegacyDisplayNms`/`LegacyDisplayServer`. Las secciones de abilities/classes/hologram/handlers de `NmsUtils` no se tocan y `NmsUtils.java` no requiere cambios.

## Rarezas preservadas

- Orden exacto de secciones del scoreboard y de sus llamadas a getters/placeholders; captura de las tres funciones de placeholder en constructor, de `SB_LINE` al cargar la implementación y de `TabConfig` al construir el gestor de tab.
- `staffSb` no se limpia en `disable()`; `isStaffSb` devuelve `!staffSb.contains(uuid)`; el toggle invierte el estado y envía el mensaje contrario al nombre del estado resultante (`ENABLED` al quitarlo, `DISABLED` al añadirlo), como el legado.
- Carga inicial de jugadores online mediante `Tasks.sync` (no inmediata), alta/baja y actualizaciones de relaciones mediante `Tasks.async`, `PlayerJoinEvent` en el executor de Bukkit y `PlayerQuitEvent` asíncrono.
- `PlayerScoreboard` conserva el `maxSize` 11/13, la comparación por identidad de entradas, el truncado de tiempo a 16, los cortes 16/32, el footer con reset y línea verde condicional, las líneas invisibles y los equipos de relación con prefijos de color; 1.7 mantiene la rareza de `§8§7invis` por reflexión y 1.8 la de `§8§8invis` con `NEVER`.
- `ScoreboardUpdaterImpl` conserva hilo `Scoreboard Thread - %d`, 2 hilos, `setRemoveOnCancelPolicy`, arranque 10 ticks después, periodo 100 ms, impresión de stacktrace y cancelación con `shutdownNow`, incluido el hecho de que el `cancel()` del wrapper no limpia funciones capturadas.
- Los nombres/acciones de packets 1.7 y 1.8 se mantienen idénticos, incluidos los `MethodHandle` de setters privados y los campos de `PacketPlayOutPlayerInfo`/`PacketPlayOutScoreboardScore`/`PacketPlayOutScoreboardTeam`.

## Pruebas y verificación

- `mvn -B package` en la VPS (`/tmp/rb-display`, JDK 8, Maven 3.9.9) con el arnés recompilado: **2780/2780** pruebas verdes (73 nuevas sobre las 2707 previas; `ArchitectureTest` 22/22).
- Pruebas nuevas en `src/test/java/me/qiooip/lazarus/modules/display/**`: dominio (`PlaceholderTemplate`, `ScoreboardEntries`, `TabLineSplitter`/`CompassDirection`), `ScoreboardServiceTest`, `ScoreboardUpdaterImplTest`, `TabUpdaterImplTest`, `TabServiceTest`, módulos de tab, protocolos NMS 1.7/1.8 (packets y jugadores con `CraftScoreboard` real y `PacketSink`), adaptadores compat, wiring y fachadas. Se usan dobles propios para scheduler/servidor/settings/timers/juegos y Mockito solo para tipos Bukkit/Facciones/Userdata; no se usan mocks de clases NMS selladas.
- Suite real `display` (3 escenarios, 6 ejecuciones) contra el JAR de la rama con auto-adjunto: **6/6 PASS** en 114,2 s (Paper 1.8.8 3/3 en 55,2 s; Spigot 1.7.10 3/3 en 59,0 s) y reconstrucción final del commit **6/6 PASS** en 96,5 s (Paper 3/3 en 47,6 s; Spigot 3/3 en 48,9 s), sin modificar `verification/scenarios/display/**`, dorados ni `normalize.js`.
- Control legado de la misma suite con `Lazarus-1.4.6-baseline.jar`: **6/6 PASS** en 96,6 s (Paper 3/3 en 47,0 s; Spigot 3/3 en 49,6 s).
- Regresión adicional con la suite `staff` existente (usa tab/scoreboard/vanish/staff mode) contra el JAR de la rama: **10/10 PASS** en 217,0 s (Paper 5/5 en 108,2 s; Spigot 5/5 en 108,8 s).
- Artefactos verificados: `target/Lazarus.jar` (reconstrucción final) `sha256 0783630ec9a9e2cf544ff5219f858a28e49acb08729aba7c34ca8f497d461d76`; `verification/harness-plugin/target/RedbirdHarness.jar` `sha256 ff01b2073225d111a16322879fd349d13004bb2347b0898052069df0a05d25f6`.

## Integración requerida

Aplicada en `c3923c04`; se conserva como referencia exacta.

La rama funcionaba sin tocar `Lazarus` porque `new ScoreboardManager()` y `new TabManager()` autoadjuntos crean, adjuntan y arrancan sus módulos (verificado con el JAR de rama y la suite display). Para pasar a gestión explícita por `Core`, aplicar este parche exacto en `src/main/java/me/qiooip/lazarus/Lazarus.java` (la rama no lo modifica por propiedad compartida):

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

En `setupManagers()`, al inicio del bucle `for(Field field : this.getClass().getDeclaredFields())` (antes de la rama de `GlassManager`; la posición del campo `scoreboardManager` determina el momento de arranque, igual que el legado):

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

En `setupManagers()`, sustituir el bloque final:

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

En `onDisable()`, sustituir las dos primeras líneas de apagado:

```java
this.scoreboardManager.disable();
if(Config.TAB_ENABLED) this.tabManager.disable();
```

por:

```java
this.core.stop("scoreboard");
if(Config.TAB_ENABLED) this.core.stop("tab");
```

Orden obligatorio: `scoreboard` arranca en la posición del campo `scoreboardManager` (después de facciones/claims/glass/selection/timers/staff y antes de tab, igual que el legado), `tab` arranca al final del bucle si `Config.TAB_ENABLED`, y el apagado conserva `scoreboard` → `tab` → `ClaimManager.disable()` → `FactionsManager.disable()` → `TimerManager.disable()` → `core.stop("profiles")`. `ScoreboardManager.attach`/`TabManager.attach` fijan las fachadas estáticas; los constructores sin argumentos siguen existiendo como auto-adjunto de compatibilidad y no se invocan en este parche. No se modifican `Lazarus`, `README.md`, `pom.xml`, `docs/refactor-backlog.md`, `verification/**` ni `ArchitectureTest.java` en este corte.

- **Integración aplicada (`c3923c04`)**: se aplicó el parche de `Lazarus.java` (imports, campos `scoreboardModule`/`tabModule`, arranque de `ScoreboardModule` y `TabModule` con `attach`, apagado con `core.stop("scoreboard")`/`core.stop("tab")`); `NmsUtils_1_7/1_8` ya venían actualizados en la rama.
- `mvn -B package` en la VPS (`/tmp/rb-display-integration`) con el cableado final: **2959/2959** pruebas verdes; `ArchitectureTest` 22/22.
- JAR integrado: `sha256 906bcefbd2ab86cedacac047917f94f1db3fd9edc6e58803817735616682ff34`.
- Suites reales contra el JAR integrado: `display` **6/6 PASS** en 107,9 s (Paper 3/3 en 53,6 s; Spigot 3/3 en 54,2 s); `staff` **10/10 PASS** en 201,4 s (Paper 5/5 en 100,3 s; Spigot 5/5 en 101,2 s); `factionscommands` **6/6 PASS** en 167,7 s (Paper 3/3 en 83,2 s; Spigot 3/3 en 84,5 s), sin diferencias frente a los dorados.
## Límites conocidos

- Los mocks de Mockito no pueden crear subclases de `CraftPlayer`/`EntityPlayer` por el sellado de paquetes NMS; las pruebas de protocolo usan `CraftScoreboard` real por reflexión, `Player` simulado, `Player`/`PacketSink` explícito y packets NMS reales. La ruta real `CraftPlayer.getHandle().playerConnection.sendPacket` y los paquetes de scoreboard/tab se verifican en los servidores reales con la suite display y staff.
- No se ejecutó `--write-golden` ni se añadieron escenarios nuevos: se reutilizan los 3 escenarios y 6 dorados existentes de `verification/scenarios/display/**`; `/lazarus reload` no se ejercita en real (sí se cubren las capturas en constructor y en `LinePrefix` con pruebas unitarias).
- El adaptador `LegacyDisplayLunar` es una delegación fina a `LunarClientAPI.overrideNametag`; la integración real con Lunar Client (presencia de API/plugin y nametags) corresponde al ADR 0087, y las pruebas unitarias del módulo usan el puerto `DisplayLunar` simulado. En los escenarios reales la API Lunar no está activa.
- Las rarezas de hilos (nombres exactos, core pool, política de cancelación) se comprueban con `FakeDisplayScheduler` y fábricas de hilos no arrancadas en unitarias, y el calendario real de 10 ticks/100 ms se valida indirectamente en los escenarios reales; no se fuerza una carrera de ticks en servidor real.
- `scoreboard.task.ScoreboardUpdaterImpl` permanece como envoltorio de compatibilidad para compilar el `ArchitectureTest` actual; su retirada definitiva corresponde a la limpieza del ADR 0088.

## Estado tras ADR 0088

- Se retiraron el wrapper legacy `scoreboard/task/ScoreboardUpdaterImpl`, las factorías `LegacyDisplayWiring.createScoreboardUpdater`/`createTabUpdater` y el constructor sin argumentos auto-adjunto de `ScoreboardManager`. Quedan `ScoreboardUpdater` congelado, `ScoreboardManager.attach(ScoreboardModule)` y la implementación interna `modules/display/scoreboard/ScoreboardUpdaterImpl`. `ArchitectureTest` dejó de referenciar clases borradas (21 reglas). Los datos de verificación de este ADR son históricos y no se modificaron.
