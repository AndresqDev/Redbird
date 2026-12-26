# ADR 0078: corte de comandos de staff

- Estado: aceptada, verificada en servidor real
- Fecha: 2026-12-26

## Contexto

`CommandManager` registraba 16 comandos de `commands/staff`: `CopyInventoryCommand`, `CustomTimerCommand`, `ExitCommand`, `HardResetCommand`, `LagCommand`, `LastDeathsCommand`, `LastKillsCommand`, `PlaytimeCommand`, `SaleCommand`, `SetExitCommand`, `SetReclaimCommand`, `SetSlotsCommand`, `SetSpawnCommand`, `StaffScoreboardCommand`, `TimerCommand` y `ViewDistanceCommand`.

Todos extendían `BaseCommand`, que aplicaba `forPlayersOnly` comprobando `sender instanceof ConsoleCommandSender` antes del permiso, comprobaba el permiso con `Language.PREFIX + Language.COMMANDS_NO_PERMISSION` y devolvía siempre `true`. Ninguno activaba `executeAsync`. Sus dependencias directas eran `Language`, `Config`, `StringUtils`, `Color`, `Messages`, `LocationUtils`, `Lazarus` (log, archivo `utilities.yml`, `UserdataManager`, `DeathbanManager`, `LeaderboardHandler`), `TimerManager` (`CustomTimer`, `SaleTimer`, `KeySaleTimer`, `PlayerTimer`, `PvpProtTimer`), `FactionsManager`, `ClaimManager`, `ScoreboardManager`, `NmsUtils`, `ExitSetEvent`, `SpawnSetEvent` y `Bukkit` (`getPlayer`, `getOnlinePlayers`, `getWorlds`, `getViewDistance`, `spigot().getTPS`, planificador).

Los comandos también dependían del `setPermission` del `Command` de Bukkit para que `SimpleCommandMap.tabComplete` negara la tabulación a quien no tuviera el permiso, y de `Command.tabComplete` como fallback de nombres de jugadores en línea (excepto `HardResetCommand`, que devolvía `null` fuera de su rama de consola).

## Decisión

- `modules/staffcommands` contiene `StaffCommandsModule`, los 16 handlers en `bukkit/command/`, la base `StaffCommand` y 16 puertos en `api/`: `StaffMessages`, `StaffFormatting`, `StaffServer`, `StaffClock`, `StaffMemory`, `StaffWorld`, `StaffUserdata`, `StaffReset`, `StaffCustomTimers`, `StaffSaleTimers`, `StaffPlayerTimers`/`StaffPlayerTimer`, `StaffScoreboards`, `StaffBroadcasts`, `StaffScheduler`/`StaffTask`.
- `StaffCommand` replica el orden de `BaseCommand`: `forPlayersOnly` (solo `ConsoleCommandSender`) → permiso → ejecución. Para tabulación replica el filtro previo de `SimpleCommandMap.testPermissionSilent`: si el emisor no tiene el permiso del comando devuelve lista vacía; con permiso delega en `tabCompleteCommand`, que por defecto devuelve `null` para que `DynamicBukkitCommand` use `Command.tabComplete` (nombres de jugadores en línea visibles, ordenados sin distinguir mayúsculas).
- `StaffCommandsModule.start()` registra los 16 comandos con `CommandRegistrar` en el mismo orden, nombres y alias que `CommandManager`: `copyinv` (`cpi`), `customtimer`, `exit`, `hardreset`, `lag` (`memory`, `mem`), `lastdeaths`, `lastkills`, `playtime`, `sale`, `setexit`, `setreclaim`, `setslots` (`slots`), `setspawn`, `staffscoreboard` (`staffsb`), `timer`, `viewdistance` (`vd`). `stop()` es vacío: el legado no cancelaba la tarea de `viewdistance` ni desregistraba comandos.
- Adaptadores en `compat/lazarus/`:
  - `LegacyStaffCommandsMessages`: lee en vivo los campos de `Language`.
  - `LegacyStaffCommandsFormatting`: delega en `StringUtils` (`parseSeconds`, `isInteger`, `isBoolean`, `formatDurationWords`, `getWorldName`, `capitalize`) y `Color.translate`.
  - `LegacyStaffCommandsServer`: `Bukkit.getPlayer(String/UUID)`, copia de `Bukkit.getOnlinePlayers()`, `Bukkit.getWorlds()`, `Bukkit.getViewDistance()`, `Bukkit.spigot().getTPS()[0]`, `NmsUtils.changeServerSlots/setViewDistance` y `player.spigot().setViewDistance`.
  - `LegacyStaffCommandsClock`: `System.currentTimeMillis()` y `Config.START_TIME` en vivo.
  - `LegacyStaffCommandsMemory`: `Runtime` en MB con división entera `/1024/1024`.
  - `LegacyStaffCommandsWorld`: `Config.WORLD_EXITS/WORLD_SPAWNS` en vivo, construcción de `ExitSetEvent`/`SpawnSetEvent` (su constructor dispara el evento), `utilitiesFile.set/save` con `LocationUtils.locationToString` y claves `NETHER_EXIT`, `END_EXIT`, `WORLD_SPAWN`, `NETHER_SPAWN`, `END_SPAWN`. Llama a `Lazarus.getInstance().getUtilitiesFile()` dos veces como el legado.
  - `LegacyStaffCommandsUserdata`: `ProfilesApi.getUserdata(Player)` para `lastKills`, `lastDeaths`, `setReclaimUsed` (devuelve `isReclaimUsed()` tras el setter) y `deleteAllUserdata`.
  - `LegacyStaffCommandsReset`: `Lazarus.log`, `ClaimManager.deleteAllPlayerFactionClaims`, `FactionsManager.deleteAllPlayerFactions/resetPlayerFactionPoints`, `Lazarus.getDeathbanManager().deleteAllDeathbans(true)`, `Lazarus.getLeaderboardHandler().deleteAllLeaderboards`, `TimerManager.deleteAllTimers`.
  - `LegacyStaffCommandsCustomTimers`: `TimerManager.getCustomTimer().listActiveTimers/cancel/activate` con los mismos argumentos.
  - `LegacyStaffCommandsSaleTimers`: `SaleTimer` cuando el tipo es `Store` (sin distinguir mayúsculas) y `KeySaleTimer` en cualquier otro caso; `isActive/activate/cancel/getDynamicTimeLeft`.
  - `LegacyStaffCommandsPlayerTimers`: `StringUtils.getPlayerTimerByName`; envuelve `PlayerTimer` y distingue `PvpProtTimer` para llamar a `activate(player, delay, location)`.
  - `LegacyStaffCommandsScoreboards`: `ScoreboardManager.toggleStaffScoreboard`.
  - `LegacyStaffCommandsBroadcasts`: `Messages.sendMessage`.
  - `LegacyStaffCommandsScheduler`: `Bukkit.getScheduler().runTaskTimer(Lazarus.getInstance(), action, delay, period)` y devuelve el `StaffTask` que cancela el `BukkitTask`.
- No se añadió ningún normalizador ni se editó `verification/scenarios/lib/normalize.js`. Los escenarios evitan valores dinámicos: no ejecutan `/lag` con éxito ni `/playtime` con éxito, y usan `timers.yml` con `SaleTimer`/`KeySaleTimer` activos, `/sale ... 0` (tiempo `00:00` determinista) y perfiles con historiales fijos.

## Rarezas preservadas

- **Base y permisos**: `forPlayersOnly` solo rechaza `ConsoleCommandSender` (no cualquier emisor no jugador) y se evalúa antes del permiso; el permiso usa `COMMANDS_NO_PERMISSION`; el `cast` a `Player` ocurre después de las guardas. `HardResetCommand` comprueba permiso antes de `COMMANDS_FOR_CONSOLE_ONLY`. La tabulación sin permiso devuelve lista vacía, replicando el corte de `SimpleCommandMap`.
- **CopyInventory**: sin argumentos envía uso; busca el objetivo con `Bukkit.getPlayer(args[0])` y copia `contents` y después `armorContents`; el mensaje usa el nombre del objetivo.
- **CustomTimer**: con menos de 4 argumentos, `list` delega siempre; `cancel`/`stop` exigen al menos 2 argumentos y si el timer no existe responden `CUSTOM_TIMER_NOT_RUNNING` con el nombre original; cualquier otra forma envía el uso. Con 4 o más argumentos solo `start` (sin distinguir mayúsculas) parsea el último argumento y pasa el array original completo a `CustomTimer.activate`; duración `-1` envía `COMMANDS_INVALID_DURATION`.
- **Exit**: sin argumentos o con cualquier texto distinto de `nether` apunta a `THE_END` (incluido `end`, `overworld` o basura); el nombre de mundo sale de `Language.WORLD_NAMES_*`; si el destino es nulo envía `EXIT_DOESNT_EXIST`; si `teleport` devuelve `false` no envía nada.
- **HardReset**: el orden de `all` es claims → facciones → userdata → deathbans → leaderboards → timers, entre dos logs `&4===&c...&4===`; `playerfactions` intercala claims y facciones; `userdata` y `factions` usan los managers legados (deleción no recursiva del directorio de perfiles incluida); la tabulación solo completa en consola con exactamente un argumento, filtrando con `args[0].toLowerCase()` sobre una lista fija; fuera de esa rama el resultado efectivo es lista vacía.
- **Lag**: TPS se limita a 20.0 por arriba y se redondea con `Math.round(tps * 100d) / 100d`; el uptime se formatea una vez; los mundos se unen con `\n` en el orden de `Bukkit.getWorlds()`; los valores de memoria se vuelven a consultar por cada línea; el orden de reemplazo es `tps`, `uptime`, `max_memory`, `allocated_memory`, `free_memory`, `worlds`.
- **LastDeaths/LastKills**: lista vacía envía `NO_*_YET`; lista con elementos envía línea vacía, cabecera, una línea por entrada con `Color.translate`, y línea vacía final; los campos de formato y placeholders son los distintos del legado (`<deathMessage>` frente a `<killMessage>`, `LAST_DEATHS_HEADER_FORMAT` frente a `LAST_KILLS_COMMAND_HEADER_FORMAT`).
- **Playtime**: `PLAY_ONE_TICK * 50` se pasa a `StringUtils.formatDurationWords`; el nombre del objetivo se reemplaza después del tiempo.
- **Sale**: las formas no contempladas caen silenciosamente (por ejemplo `/sale start STORE` con 2 argumentos o `/sale stop STORE extra`); el tipo se normaliza con `toUpperCase()` pero los mensajes usan `Store`/`Key`; `isActive` se comprueba antes de parsear la duración; `SALE_STARTED` se difunde sin prefijo y `SALE_STOPPED` con prefijo; una duración `0` no programa el timer pero difunde `SALE_STARTED` con el tiempo dinámico de un timer inactivo (`00:00`); las difusiones usan `Messages.sendMessage` (consola y todos los jugadores en línea).
- **SetExit/SetSpawn**: primero se actualiza el mapa de `Config`, después se dispara el evento (en el constructor), después se envía el mensaje y por último se guarda `utilities.yml`. `SetExit` usa como `<worldName>` el entorno capitalizado del subcomando (`Nether`/`End`) y como `<world>` el nombre del mundo actual del jugador; `SetSpawn` comprueba el entorno del mundo del jugador y su mensaje de error aplica dos `.replace("<world>", ...)` seguidos (el segundo no encuentra el placeholder tras el primero); las claves de archivo son mayúsculas (`WORLD_SPAWN`, `NETHER_EXIT`, etc.) y se guarda con el serializador de `LocationUtils`.
- **SetReclaim**: valida objetivo antes que el booleano; el booleano debe ser `true`/`false` sin distinguir mayúsculas; el mensaje depende de `isReclaimUsed()` devuelto por el `Userdata` real tras el setter.
- **SetSlots**: `Math.abs(Integer.parseInt(...))` conserva el desbordamiento de `Integer.MIN_VALUE` (sigue negativo); cada línea de `SET_SLOTS_MESSAGE` se difunde por separado con `Messages` (que ignora cadenas vacías).
- **StaffScoreboard**: ignora argumentos y delega en `ScoreboardManager`; los mensajes de encendido/apagado y el estado permanecen en el manager legado.
- **Timer**: busca el timer antes de parsear la duración; si es desconocido responde `TIMER_NOT_CHANGEABLE`; `isActive` se consulta después de parsear; cancela si estaba activo; solo activa si la duración es `> 0`; para `PvpProtTimer` usa la activación con la ubicación del objetivo; los mensajes usan `args[1]`/`args[2]` en minúsculas pero la búsqueda y el parseo reciben los argumentos originales; al objetivo solo se le envía `TIMER_CHANGED` si la cadena no está vacía, después del mensaje al emisor. La tabulación con exactamente 2 argumentos y permiso devuelve `APPLE`, `COMBAT`, `ENDERPEARL`, `GAPPLE`, `PVPPROT` filtrando con `startsWith(args[1].toUpperCase())`; en cualquier otro caso usa el fallback de nombres de jugadores en línea.
- **ViewDistance**: el estado `running` es por handler; el constructor de la tarea fija la distancia del servidor antes de hacer la instantánea de UUID, marca `running = true` y programa cada tick; el mensaje de inicio consulta el número de jugadores en línea por cada línea de `VIEW_DISTANCE_STARTED` (división entera `/20`); cada tick elimina el primer UUID aunque el jugador ya no esté conectado; la tarea se cancela y envía `VIEW_DISTANCE_FINISHED` en el tick siguiente a quedar vacía, y solo después pone `running = false` (si el envío lanza, sigue marcada como en ejecución). No se cancela al parar el módulo.

## Integración requerida

La integración se aplicó en `67b4cdc` y se conserva aquí como referencia exacta.

1. En `Lazarus.java` añadir imports:
```java
import me.qiooip.lazarus.modules.staffcommands.StaffCommandsModule;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsBroadcasts;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsClock;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsCustomTimers;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsFormatting;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsMemory;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsPlayerTimers;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsReset;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsSaleTimers;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsScoreboards;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsServer;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsUserdata;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsWorld;
```
2. Declarar el campo exactamente después de `private ScheduleModule scheduleModule;` y antes de `private CommandManager commandManager;`:
```java
private ScheduleModule scheduleModule;
private StaffCommandsModule staffCommandsModule;
```
La posición hace que `setupManagers()` recorra el campo después de los módulos de juego y antes de instanciar `CommandManager`; los managers legados que usan los adaptadores ya existen desde `setupDatastore()`/`beforeInit()`. El orden de registro entre los 16 comandos es el del legado; no hay colisiones de nombre ni alias con `AbilityCommand`/`AbilityTimerCommand`, los comandos superiores ni los base, así que el orden relativo frente a ellos no es observable. Si se prefiere conservar literalmente el orden antiguo (Ability antes que staff), habría que sacar las habilidades de `CommandManager`, pero no es necesario.
3. Añadir en `setupManagers()` la rama de arranque, por ejemplo después de la rama de `MountainModule` y antes del bloque genérico de `ManagerEnabler`:
```java
if(field.getType() == StaffCommandsModule.class) {
    this.startStaffCommandsModule();
    continue;
}
```
4. Añadir el método de arranque (junto a `startScheduleModule()`):
```java
private void startStaffCommandsModule() {
    StaffCommandsModule module = new StaffCommandsModule(
        new LegacyStaffCommandsMessages(),
        new LegacyStaffCommandsFormatting(),
        new LegacyStaffCommandsServer(),
        new LegacyStaffCommandsClock(),
        new LegacyStaffCommandsMemory(),
        new LegacyStaffCommandsWorld(),
        new LegacyStaffCommandsUserdata(),
        new LegacyStaffCommandsReset(),
        new LegacyStaffCommandsCustomTimers(),
        new LegacyStaffCommandsSaleTimers(),
        new LegacyStaffCommandsPlayerTimers(),
        new LegacyStaffCommandsScoreboards(),
        new LegacyStaffCommandsBroadcasts(),
        new LegacyStaffCommandsScheduler(),
        new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(),
            () -> Config.DISABLED_LAZARUS_COMMANDS));

    this.core.register(module);
    this.core.start();
    this.staffCommandsModule = module;
}
```
5. En `disableManagers()` añadir `this.core.stop("staffcommands");` (por ejemplo inmediatamente después de `this.core.stop("subclaim");`). `StaffCommandsModule.stop()` es no-op y no cambia el orden observable.
6. En `commands/manager/CommandManager.java`:
   - eliminar `import me.qiooip.lazarus.commands.staff.*;`
   - eliminar las 16 líneas `this.commands.add(new ...());` de `CopyInventoryCommand` a `ViewDistanceCommand` (líneas 30–45 actuales).
   - El log de arranque de `CommandManager` pasa de 67 a 51 comandos si no se ajusta; es la única diferencia de consola conocida.
7. Borrar los 16 archivos legados de `src/main/java/me/qiooip/lazarus/commands/staff/`: `CopyInventoryCommand.java`, `CustomTimerCommand.java`, `ExitCommand.java`, `HardResetCommand.java`, `LagCommand.java`, `LastDeathsCommand.java`, `LastKillsCommand.java`, `PlaytimeCommand.java`, `SaleCommand.java`, `SetExitCommand.java`, `SetReclaimCommand.java`, `SetSlotsCommand.java`, `SetSpawnCommand.java`, `StaffScoreboardCommand.java`, `TimerCommand.java`, `ViewDistanceCommand.java`. No quedan otras referencias en `src/main` ni `src/test` (las pruebas de otros módulos solo referencian comandos de staff ya migrados anteriormente).
8. No requiere cambios en `pom.xml`, `README.md`, `HandlerManager`, `normalize.js` ni en los escenarios de otros cortes. Tras integrar, los adaptadores que tocan managers aún no migrados son los que habrá que actualizar en ADR 0080–0085: `LegacyStaffCommandsReset` (Facciones/Claims/Timers/Deathbans/Leaderboards), `LegacyStaffCommandsUserdata` (Perfiles), `LegacyStaffCommandsCustomTimers`/`SaleTimers`/`PlayerTimers` (Timers), `LegacyStaffCommandsScoreboards` (Scoreboard), `LegacyStaffCommandsServer` (NMS/Bukkit), `LegacyStaffCommandsWorld` (Config/eventos/utilities).

## Verificación

- `mvn -q -B -f verification/harness-plugin/pom.xml package && mvn -B package` en la VPS: **2247/2247** pruebas verdes (2100 previas + 147 nuevas: 16 clases de handlers, `StaffCommandsModuleTest` y 6 clases de adaptadores). `ArchitectureTest` verde: sin dependencias de `modules` hacia paquetes legados/compat, sin campos estáticos mutables no `final` y sin Lombok en código nuevo.
- JAR de la rama: `sha256 7527c9a53416be5ec13bc3ccd9877a34000809ee54e4b6aadfe8816575485b92`.
- Suite `staffcommands` (3 escenarios × 2 servidores): dorados del legado 6/6 `GOLDEN` con `Lazarus-1.4.6-baseline.jar`. La plantilla de mundo inicial necesitó más de 20 s en un `verification/out` vacío; con la plantilla ya creada, la generación definitiva con `--startup-timeout-ms 20000` fue 6/6. Las trazas de Paper 1.8.8 y Spigot 1.7.10 son idénticas salvo el campo `server` (`cross-server-diffs: 0`).
- Control legado sin `--write-golden` en la VPS: **6/6 PASS** (Paper 3/3, 96,6 s; Spigot 3/3, 84,8 s; total 181,4 s).
- Control con el JAR de la rama (`/tmp/rb-staffcommands/target/Lazarus.jar`): **6/6 PASS** (Paper 3/3, 81,0 s; Spigot 3/3, 84,3 s; total 165,3 s). En la rama los comandos legados siguen activos porque `Lazarus`/`CommandManager` están reservados al lead; estos controles validan los dorados, no la activación del módulo nuevo. La activación del módulo queda cubierta por las 147 pruebas unitarias/de adaptadores y debe revalidarse con la suite completa tras aplicar el parche de integración.
- Integración aplicada en `67b4cdc`: `StaffCommandsModule` arranca tras `MountainModule` y antes de `CommandManager`, se detiene con `core.stop("staffcommands")`, se retiran las 16 altas de `CommandManager` y se borran los 16 comandos legados.
- `mvn -B package` en la VPS con el cableado final: **2298/2298** pruebas verdes (2151 previas + 147 nuevas).
- JAR integrado: `sha256 0a86aea7bab5af189f6860a31cfca3c3783c34ba462aa5ce2bb40f8beae00bed`.
- Suite `staffcommands` contra el JAR integrado: **6/6 PASS** en 164,3 s (Paper 3/3 en 81,5 s; Spigot 3/3 en 82,9 s), sin diferencias frente a los dorados.
- Escenarios:
  - `staffcommands-usage-permissions-history-and-tab`: permisos denegados de los 16 comandos, guardas de consola, usos y errores, `customtimer` (inicio/listado/parada/cancelación), historiales `lastdeaths`/`lastkills` con fixture de perfil, `setreclaim` con estado persistido tras parada, `sale` (formas silenciosas, tipos inválidos, duración inválida y `start ... 0` con `00:00`), `exit`/`setexit`/`setspawn` (usos y guardas de mundo), `timer` (set/clear), `viewdistance` (uso, inválido y tarea completa), `staffscoreboard` (alias `staffsb`) y tabulación (permisos, fallback de jugadores, nombres de timer, HardReset en consola no disponible desde bot).
  - `staffcommands-inventory-teleports-and-sale-lifecycle`: `copyinv`/`cpi` con contenido y armadura, `setexit nether`/`end`, `exit nether` y `exit` por defecto a End, `setspawn world` y mensajes de mundo incorrecto, `timers.yml` con `SaleTimer`/`KeySaleTimer` activos (ya en ejecución, parada y difusión), `start ... 0` con `00:00`, y persistencia tras `restart` de `WORLD_SPAWN`, `NETHER_EXIT` y `END_EXIT` verificada con `/spawn`, `/exit` y `rbh where`.
  - `staffcommands-hardreset-branches-and-state`: `rbh console hardreset` (uso y desconocido), `playerfactions` verificado con `rbh eotw` (facción `Team` antes, `factions none` después; claims de fixture eliminados por el adaptador), `timers` con `customtimer` activo que desaparece, `userdata` que vacía `lastkills` y reinicia los perfiles al parar, `deathbans` con estado JSON antes/después y `leaderboards` con caché antes y vacío tras parar.

## Límites conocidos

- La integración quedó aplicada y verificada en servidor real; los comandos legados de `commands/staff` fueron eliminados y el módulo nuevo registra los 16 comandos con sus alias originales.
- No se ejercitan en escenarios reales los comandos con salida dinámica: `/lag` con éxito (TPS, uptime, memoria, chunks y entidades), `/playtime` con éxito (ticks), `/sale start` con duración positiva (tiempo restante dinámico) y `/timer` con `PVPPROT` sobre localizaciones cambiantes. Se cubren con pruebas unitarias y de adaptadores.
- `/setslots` con éxito no se incluye en los escenarios porque en Spigot 1.7.10 el `NmsUtils_1_7.changeServerSlots` legado lanza `NoSuchMethodError` (`CraftServer.getHandle`); el corte conserva esa llamada y la rareza mediante `LegacyStaffCommandsServer`. Los escenarios cubren uso y número inválido; la delegación de éxito está en las pruebas.
- Las ramas `hardreset factionpoints` y `hardreset all` se prueban en unitarias (orden exacto de llamadas), no en escenarios; `playerfactions`, `timers`, `userdata`, `deathbans` y `leaderboards` sí están en escenario. La eliminación de claims de `playerfactions` se verifica en la unitaria/adaptador, no por estado de archivo en escenario.
- `DynamicBukkitCommand` no fija `getPermission()` en el `Command` registrado (limitación de la plataforma compartida); el handler replica la comprobación de ejecución y el corte de tabulación. Consumidores externos que consulten directamente `Command.getPermission()` verán `null`.
- La salida de consola de `CommandManager` indicará 51 comandos en vez de 67 tras retirar las 16 líneas; no afecta a mensajes de jugador ni a los dorados.
- `StaffScoreboardCommand` sigue delegando en `ScoreboardManager` legado y `HardReset` en `TimerManager`/`FactionsManager`/`ClaimManager`/perfiles/deathbans/leaderboards legados o de módulos ya migrados; al completar ADR 0080–0085 habrá que actualizar los adaptadores correspondientes.
