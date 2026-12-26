# ADR 0077: corte de comandos base

- Estado: aceptada, verificada en servidor real
- Fecha: 2026-12-26

## Contexto

`CommandManager` registraba 37 comandos de `commands/base` después de las habilidades, el lote staff y los comandos superiores. Todos heredaban de `BaseCommand` (`extends BukkitCommand`): el envoltorio común comprobaba primero `forPlayersOnly` contra `ConsoleCommandSender`, después el permiso base con `Language.PREFIX + Language.COMMANDS_NO_PERMISSION` y, si `executeAsync` estaba activo, programaba la ejecución con `Tasks.async`. El valor de retorno siempre era `true`. Solo `SeenCommand` activaba `executeAsync`; el resto ejecutaba en el hilo principal. Los comandos sobrescribían `tabComplete` únicamente en `EnchantCommand`, `KillallCommand` y `SpawnerCommand`; el resto devolvía `null` y dejaba actuar al fallback de `DynamicBukkitCommand`/`BukkitCommand`.

Los 37 comandos eran: `Adventure`, `Back`, `Broadcast`, `BroadcastRaw`, `ClearInventory`, `Craft`, `Creative`, `Day`, `Enchant`, `Enderchest`, `Experience`, `Feed`, `Fly`, `Gamemode`, `Give`, `God`, `Heal`, `Ignore`, `Item`, `Kickall`, `Killall`, `Kill`, `More`, `Night`, `Ping`, `Rename`, `Repair`, `Seen`, `Spawner`, `Speed`, `Survival`, `TeleportAll`, `Teleport`, `TeleportHere`, `TeleportPosition`, `Top` y `World`. Sus dependencias externas eran `Config`, `Language`, `StringUtils`, `Color`, `Messages`, `ItemUtils`, `ItemBuilder`, `PlayerUtils`, `NmsUtils`, `Tasks`, `Userdata`/`ProfilesApi`, `TimerManager` (`CombatTagTimer`), `CombatLoggerApi` y `LazarusKickEvent`.

## Decisión

- `modules/basecommands` contiene `BaseCommandsModule` (`name() = "basecommands"`), `BaseCommandsContext` y un handler `CommandHandler` por comando (`FixedGamemodeCommandHandler` agrupa Adventure/Creative/Survival y `TimeCommandHandler` agrupa Day/Night). `BaseCommandHandler` replica el envoltorio de `BaseCommand`: `forPlayersOnly` antes de permiso, permiso base antes de `handle`, `executeAsync` solo en `SeenCommandHandler`, y `tabComplete` por defecto `null`.
- Puertos en `modules/basecommands/api`: `BaseCommandsSettings` (flags de `Config`), `BaseCommandsMessages` (mensajes y líneas de uso de `Language`), `BaseCommandsServer` (jugadores online/offline, mundos), `BaseCommandsItems` (`ItemUtils.parseItem`/`getItemName`/`isRepairable`/`updateInventory`, `PlayerUtils.removeSplashFromInventory` y `ItemBuilder` para renombrar), `BaseCommandsNms` (`isSpigot18`, `toggleInvulnerable`, `isInvulnerable`, `getPing`), `BaseCommandsProfiles`/`BaseCommandsProfile` (`Userdata.getLastLocation`, `isIgnoring`, `addIgnoring`, `removeIgnoring`), `BaseCommandsTimers` (`CombatTagTimer.isActive`), `BaseCommandsCombatLoggers` (`CombatLoggerApi.setKickAll`), `BaseCommandsEvents` (evento `LazarusKickEvent` con tipo `KICKALL`), `BaseCommandsBroadcasts` (`Messages.sendMessage`), `BaseCommandsAsync` (`Tasks.async`), `BaseCommandsText` (`Color.translate`, `StringUtils.joinArray`, `getEnchantName`, `getEntityName`, `formatDurationWords`, `isInteger`, `ENCHANTMENT_NAMES`), `BaseCommandsClock` (`System.currentTimeMillis`) y `BaseCommandsVitals` (`Player.getMaxHealth`/`setHealth`).
- Adaptadores en `compat/lazarus/LegacyBaseCommands*.java`: leen `Config`/`Language` en vivo y delegan en las utilidades/singletons legados en cada llamada. Los adaptadores de servidor, mensajes globales, eventos, scheduler, inventario y salud aceptan además una dependencia funcional inyectable para pruebas; el constructor sin argumentos conserva la delegación legada real.
- La registración se hace en `BaseCommandsModule.start()` mediante `CommandRegistrar` con el mismo orden, nombres, alias, permisos y `forPlayersOnly` que `CommandManager`, y `stop()` no desregistra comandos (el `CommandRegistrar` no expone baja y `CommandManager.disable()` tampoco los quitaba del `CommandMap`), igual que el legado. `BukkitCommandRegistrar` sigue filtrando `Config.DISABLED_LAZARUS_COMMANDS` por nombre.

## Rarezas preservadas

- **Envoltorio BaseCommand**: en todos los comandos el orden es `forPlayersOnly && sender instanceof ConsoleCommandSender` (mensaje `COMMANDS_FOR_PLAYERS_ONLY`) → permiso base si no es nulo (mensaje `COMMANDS_NO_PERMISSION`) → ejecución síncrona o `Tasks.async` (solo `seen`). Los comandos con `forPlayersOnly=false` que además tienen rama self (`feed`, `heal`, `fly`, `god`, `ping`, `adventure`/`creative`/`survival`, `clearinventory`) hacen `checkConsoleSender` dentro de la rama sin argumentos, de modo que la consola con permiso base recibe `COMMANDS_FOR_PLAYERS_ONLY`, no `NO_PERMISSION`. `ignore` no tiene permiso base y es player-only. `Ignore` usa `player == target` por identidad y obtiene el perfil después de comprobar el destino; `Back`, en cambio, obtiene el perfil antes de mirar `lastLocation`.
- **Gamemode**: `/gamemode` acepta uno o dos argumentos; con dos valida primero el jugador destino (`COMMANDS_PLAYER_NOT_ONLINE` con `args[1]`) y después el modo, y no comprueba `lazarus.gamemode.others` (solo el permiso base `lazarus.gamemode`). Adventure/Creative/Survival usan modo fijo y sí exigen `lazarus.gamemode.others` para objetivo. Los nombres aceptados por `/gamemode` son `0/s/survival`, `1/c/creative`, `2/a/adventure` y `3/spectator`; `spectator` solo resuelve si `NmsUtils.isSpigot18()` es verdadero y en caso contrario cae en modo inválido. `GamemodeCommand` conserva la lectura perezosa de `isSpigot18` solo en la rama spectator.
- **Enchant**: valida `args.length < 2`, después mano (`ITEMS_NOT_HOLDING`), después número (`COMMANDS_INVALID_NUMBER`); el nivel es `Math.abs(Integer.parseInt(args[1]))`, por lo que `Integer.MIN_VALUE` sigue siendo negativo. El límite `> 7` solo se aplica a no-operadores. El nombre se resuelve con `StringUtils.getEnchantName(uppercase)` y `Enchantment.getByName`; desconocido produce `ENCHANT_DOESNT_EXIST` con el argumento original. Nivel `0` elimina el encantamiento y usa `getItemName(item)` y `StringUtils.getEnchantName(enchantment)`; nivel distinto de cero llama `addUnsafeEnchantment`. El tab completa `StringUtils.ENCHANTMENT_NAMES` con `startsWith(args[0].toUpperCase())` solo con un argumento y permiso `lazarus.enchant`, devolviendo `null` en cualquier otro caso.
- **Give/Item/More**: `Give` valida destino antes de parsear ítem, parsea antes de validar cantidad, usa `64` por defecto y `Integer.parseInt` sin `Math.abs`; si el inventario está lleno exige `Config.KITMAP_MODE_ENABLED && Config.KITMAP_KILLSTREAK_ENABLED` y usa `drop = !PlayerUtils.removeSplashFromInventory(target.getInventory())`; si `drop` es verdadero suelta con `dropItemNaturally(target.getLocation(), item)` y si no añade con `addItem` y `ItemUtils.updateInventory` (síncrono). Los mensajes llaman a `getItemName(item)` una vez para el emisor y otra para el destino. `Item` parsea antes de validar cantidad, valida cantidad antes de comprobar inventario lleno y actualiza inventario síncrono; ambos conservan cantidades negativas/cero tal cual. `More` ignora argumentos, lee `getItemInHand()` dos veces y fija la cantidad a `64`.
- **Rename/Repair**: `Rename` ignora el argumento 0 en la lista negra (recorre desde `i=1`, en minúsculas y sin traducir), comprueba longitud sobre el nombre ya traducido y lee `Config.RENAME_MAX_LENGTH` dos veces (condición y mensaje); aplica `new ItemBuilder(item).setName(newName).getItemMeta()`, que traduce de nuevo los códigos de color. `Repair hand` exige mano no vacía y `ItemUtils.isRepairable(type)` antes de fijar durabilidad `0`; `Repair all` repara contenidos no nulos/no aire que sean reparables y **todos** los contendidos de armadura no nulos/no aire sin comprobar `isRepairable`; los argumentos extra se ignoran y cualquier acción desconocida muestra `REPAIR_USAGE`.
- **Enderchest/Craft**: `Enderchest` evalúa `Config.COMBAT_TAG_DISABLE_ENDERCHESTS && TimerManager.getInstance().getCombatTagTimer().isActive(player)` antes de mirar argumentos y antes del permiso `lazarus.enderchest.others`, por lo que un jugador etiquetado en combate recibe el aviso aunque pida la enderchest de otro. Sin argumentos abre la propia; con argumento exige `lazarus.enderchest.others`, resuelve el destino y abre la enderchest del destino para el emisor sin mensaje adicional. `Craft` ignora argumentos y llamadas repetidas y abre workbench con `openWorkbench(player.getLocation(), true)` sin comprobar el retorno.
- **Back/Ignore/Seen**: `Back` llama `profile.lastLocation()` dos veces (comprobación de nulo y `teleport`) y no envía mensaje si `teleport` devuelve `false`. `Seen` se programa asíncronamente tras el permiso base; sin argumentos muestra uso; consulta `Bukkit.getOfflinePlayer`, comprueba `isOnline()` antes que `hasPlayedBefore()`, usa `System.currentTimeMillis()` en cada rama y `StringUtils.formatDurationWords(now - getLastPlayed())`; en no encontrado usa `args[0]` crudo como `<player>`.
- **Experience/Speed**: `Experience` exige tres argumentos o muestra la lista de uso; despacha `add`/`remove`/`set` en minúsculas; busca destino antes de validar número; `remove` satura a `0`; los mensajes van al emisor (no al destino) y los argumentos extra se ignoran. `Speed` es player-only, captura `player.isFlying()` antes de validar el número, usa `Math.abs`, límite `> 10`, `amount * 0.1f` y textos `fly`/`walk`; `0` y valores negativos se conservan con su valor absoluto.
- **Fly/God/Feed/Heal/Ping**: las ramas self leen el estado después de alternarlo (`getAllowFlight`, `isInvulnerable`) y las ramas others repiten la lectura para el mensaje del destino y el del emisor; `God` llama `NmsUtils` fresco en cada lectura. `Feed` fija comida `20`; `Heal` fija `getMaxHealth()`; los mensajes `*_OTHERS` incluyen `<player>` con el nombre del destino. `Ping` usa `NmsUtils.getPing` y `String.valueOf`; su rama others exige `lazarus.ping.others`.
- **Kickall/Killall**: `Kickall` construye el motivo con `Color.translate("&c" + StringUtils.joinArray(args, " ", 1))`, activa `CombatLoggerApi.setKickAll(true)`, itera una instantánea de online filtrando `!hasPermission("lazarus.staff")`, crea un `LazarusKickEvent` tipo `KICKALL` por jugador y solo expulsa si no está cancelado, desactiva `setKickAll(false)` y difunde `KICKALL_STAFF_MESSAGE` por `Messages.sendMessage` (sin `try/finally`, igual que el legado). `Killall` despacha `all/mobs/animals/items` con predicados `Creature || Item`, `Monster`, `Animals` e `Item`; para tipos personaliza `EntityType.valueOf(upper)` (dos veces en el legado), muestra el nombre con `StringUtils.getEntityName(type.name())`, recorre todos los mundos de `Bukkit.getWorlds()`, elimina con `entity.remove()` y cuenta; su tabulación requiere `lazarus.killall`, un argumento y ordena alfabéticamente la unión de `ALL/MOBS/ANIMALS/ITEMS` y `EntityType` `isSpawnable()` con prefijo en mayúsculas.
- **Spawner**: `Spawner` es player-only, valida el `EntityType` antes de buscar bloque, usa `getTargetBlock((HashSet<Byte>) null, 5)`, exige bloque `MOB_SPAWNER` no nulo, actualiza `CreatureSpawner.setSpawnedType` y `update()` y responde con `entityType.name()` en mayúsculas. El tab requiere `lazarus.spawner`, un argumento y filtra `EntityType.isAlive()` con prefijo en mayúsculas y orden natural.
- **Teleport/TeleportHere/TeleportAll/TeleportPosition/Top/World**: `tp` solo confirma si `player.teleport(target)` devuelve `true`; `tphere` no envía ningún mensaje si `target.teleport(player)` es `false`; `tpall` excluye al emisor por identidad (`online != player`) y solo avisa a cada destino si su `teleport(player)` devuelve `true`, pero siempre envía `TELEPORT_ALL_MESSAGE` al emisor; `teleportposition` conserva el permiso con errata `lazarus.teleporposition`, valida los tres enteros con cortocircuito, aplica límite `Math.abs(x) >= 30000000 || Math.abs(z) >= 30000000` sin límite para `y` (por lo que `Integer.MIN_VALUE` pasa por el `abs` negativo), clona la ubicación, fija x/y/z y suma `(0.5, 0, 0.5)` antes de teletransportar. `Top` llama `player.getLocation()` tres veces (altura y luego pitch/yaw) y solo confirma si el teletransporte funciona. `World` usa primero `StringUtils.isInteger(args[0])`: numérico calcula `Math.abs`, compara con `Bukkit.getWorlds().size() - 1` y consulta `Bukkit.getWorlds().get(worldId)` (dos lecturas de `getWorlds()`), dejando que un índice negativo lance `IndexOutOfBoundsException` como en el legado; no envía confirmación al teletransportar y con nombre usa `Bukkit.getWorld(args[0])` con `WORLD_DOESNT_EXIST` y `<name>` crudo si no existe.
- **Day/Night/Broadcast/ClearInventory**: `Day`/`Night` ignoran argumentos y recorren solo mundos `NORMAL` fijando `0`/`14400` y saludando al emisor. `Broadcast`/`BroadcastRaw` unen desde índice 1 con `" "`, traducen colores y envían por `Messages.sendMessage`; `Broadcast` antepone `Language.BROADCAST_PREFIX` sin traducir y `BroadcastRaw` no. `ClearInventory` limpia contenido y pone armadura a `null` en self y en destino; el permiso others es `lazarus.clearinventory.others`.

## Integración requerida

Aplicada en `1f2093e`; la corrección de tabulación del módulo se aplicó en `9e79f5f`.

1. En `src/main/java/me/qiooip/lazarus/Lazarus.java` añadir imports:
   - `me.qiooip.lazarus.modules.basecommands.BaseCommandsModule`
   - `me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsAsync`
   - `me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsBroadcasts`
   - `me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsClock`
   - `me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsCombatLoggers`
   - `me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsEvents`
   - `me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsItems`
   - `me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsMessages`
   - `me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsNms`
   - `me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsProfiles`
   - `me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsServer`
   - `me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsSettings`
   - `me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsText`
   - `me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsTimers`
   - `me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsVitals`

   `BukkitCommandRegistrar`, `Config` y `NmsUtils` ya están importados.

2. Declarar el módulo **después** de `private FactionsCommandExecutor factionsCommandExecutor;` (y por tanto después de `private CommandManager commandManager;`) y antes de los campos de handlers/módulos posteriores:

```java
private BaseCommandsModule baseCommandsModule;
```

   Con el orden de campos actual, esto arranca el módulo justo después de que el bucle reflectivo de `setupManagers()` haya construido `CommandManager` y `FactionsCommandExecutor`, manteniendo el orden legado respecto a staff/superiores y evitando colisiones de nombres/alias (no hay ningún nombre ni alias base que choque con otros comandos de módulos o legados; el `CommandMap` de Bukkit resuelve nombres por última escritura y alias por primera, pero el conjunto es disjunto). No es necesario conservar el orden exacto frente a módulos posteriores para el despacho, pero declararlo aquí reproduce el orden histórico.

3. En `setupManagers()`, añadir la rama explícita antes del fallback de `ManagerEnabler`/`SubCommandExecutor`:

```java
if(field.getType() == BaseCommandsModule.class) {
    this.startBaseCommandsModule();
    continue;
}
```

4. Añadir el método de arranque:

```java
private void startBaseCommandsModule() {
    BaseCommandsModule module = new BaseCommandsModule(
        new LegacyBaseCommandsSettings(),
        new LegacyBaseCommandsMessages(),
        new LegacyBaseCommandsServer(),
        new LegacyBaseCommandsItems(),
        new LegacyBaseCommandsNms(),
        new LegacyBaseCommandsProfiles(),
        new LegacyBaseCommandsTimers(),
        new LegacyBaseCommandsCombatLoggers(),
        new LegacyBaseCommandsEvents(),
        new LegacyBaseCommandsBroadcasts(),
        new LegacyBaseCommandsAsync(),
        new LegacyBaseCommandsText(),
        new LegacyBaseCommandsClock(),
        new LegacyBaseCommandsVitals(),
        new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(),
            () -> Config.DISABLED_LAZARUS_COMMANDS));

    this.core.register(module);
    this.core.start();
    this.baseCommandsModule = module;
}
```

5. En `disableCommandManagers()` detener el módulo antes o después de `commandManager.disable()` (ambos `stop()` son no-op sobre el `CommandMap`; se recomienda antes para liberar el módulo de `Core`):

```java
private void disableCommandManagers() {
    this.core.stop("basecommands");
    this.commandManager.disable();
    this.factionsCommandExecutor.disable();
}
```

6. En `src/main/java/me/qiooip/lazarus/commands/manager/CommandManager.java` eliminar el import `me.qiooip.lazarus.commands.base.*` y las 37 líneas `this.commands.add(new ...Command());` de `AdventureCommand` a `WorldCommand` (bloque actual líneas 60-96). Mantener el resto de comandos, `BaseCommand` y la infraestructura.

7. Borrar los 37 archivos legados `src/main/java/me/qiooip/lazarus/commands/base/*.java` (la carpeta completa) una vez quitadas las referencias de `CommandManager`. No hay más referencias en `src/main` ni `src/test` fuera de `commands/base`.

## Verificación

- `mvn test` en la VPS: **2150/2150** pruebas verdes (50 nuevas de BaseCommands sobre las 2100 previas): 1 de módulo, 35 de handlers de comandos y 14 de adaptadores; `ArchitectureTest` verde (14/14).
- `mvn -B package` en la VPS: BUILD SUCCESS; JAR de la rama generado en `/tmp/rb-basecommands/target/Lazarus.jar`.
- Suite `basecommands` (4 escenarios, 417 pasos): dorados del legado en Paper 1.8.8 y Spigot 1.7.10; trazas idénticas entre servidores (`steps` comparados sin diferencias). Tiempos de dorado: Paper 34,7 s + 47,0 s + 48,4 s + 35,4 s (165,5 s), Spigot 35,1 s + 46,7 s + 48,6 s + 34,7 s (165,1 s).
  - `basecommands-permissions-usage-console-and-tab`: denegaciones de los 37 comandos, `ignore` sin permiso, tabulación concedida/denegada de enchant/killall/spawner, consola vía `rbh console` (player-only), consola directa RCON (usage/day/night/broadcast/experience/killall/kickall/give) y RCON `tp`/player-only.
  - `basecommands-items-enchant-repair-rename-give-and-enderchest`: item/give/clearinventory, enchant (2, 0, 8 no-op, desconocido, número inválido y hueco vacío), more, rename con longitud/lista negra/color, repair hand/all, craft/enderchest abiertos y enderchest de Target con ítem colocado, experience y spawner con bloque real.
  - `basecommands-movement-time-gamemode-and-state`: gma/gmc/gms/gm, destinos, errores de gamemode, day/night, fly/god/feed/heal/speed (caminando y volando), kill usage/not found, seen usage/not found, back sin ubicación y retorno, tppos con límites y suma 0.5, tp/tphere/tpall, world por nombre/número/99/missing, top, perfil `ignoring` tras desconexión e ignore toggle.
  - `basecommands-kickall-killall-combat-enderchest-and-kitmap`: enderchest bloqueada en combate y liberada tras respawn, kickall con Staff protegido y `await-kick` de Player/Target, killall bat/mobs/animals/all/items con conteos y `rbh entitycount`, give en kitmap con inventario lleno: quita poción splash y entrega, segundo give suelta ítem, killall items lo elimina, `rbh online` final.
- Los pasos masivos de jugador usan `rbh run <player> <comando>` para evitar el límite anti-spam de chat del servidor; cada escenario conserva además pasos `chat` reales de jugador y pasos RCON directos/`rbh console`.
- Control legado con `Lazarus-1.4.6-baseline.jar` sin `--write-golden`: **8/8 PASS** (Paper 4/4 en 191,9 s, Spigot 4/4 en 168,0 s; total 359,9 s).
- Control del JAR de la rama (`/tmp/rb-basecommands/target/Lazarus.jar`, `sha256 4af3dd7d1659e4cb889e5b8b9cfbdb9c26991c2f53a92b6512d0ece1d439781a`) sin `--write-golden`: **8/8 PASS** (Paper 4/4 en 190,5 s, Spigot 4/4 en 166,4 s; total 356,9 s); los comandos legados siguen activos en esta rama hasta aplicar la integración del lead.
- Integración aplicada en `1f2093e`: `BaseCommandsModule` arranca tras `CommandManager`/`FactionsCommandExecutor`, se detiene al inicio de `disableCommandManagers`, se retiran las 37 altas de `CommandManager` y se borran los 37 comandos legados.
- Corrección necesaria detectada por la suite integrada (`9e79f5f`): en el módulo, `BaseCommandHandler.tabComplete` comprueba el permiso del comando antes de delegar en la tabulación (equivale al filtro previo de `SimpleCommandMap` sobre `Command.getPermission()`), y las sobrescrituras de Enchant/Killall/Spawner devuelven lista vacía cuando no aplican. El legado devolvía `null` y `SimpleCommandMap` lo interpretaba como sin sugerencias; antes de la corrección, `DynamicBukkitCommand` caía al fallback de `BukkitCommand.tabComplete` y ofrecía nombres de jugadores online en denegaciones o argumentos extra.
- `mvn -B package` en la VPS con el cableado final: **2521/2521** pruebas verdes (2471 previas + 50 nuevas de BaseCommands).
- JAR integrado: `sha256 518055e9ced5cd85c9b46e5be11084f0aa0bd6aee1350b923acfa39b70d218cd`.
- Suite `basecommands` contra el JAR integrado tras la corrección: **8/8 PASS** en 317,0 s (Paper 4/4 en 157,8 s; Spigot 4/4 en 159,2 s), sin diferencias frente a los dorados.

## Límites conocidos

- Los escenarios reales evitan ramas dependientes del reloj o del ping (`Seen` online/offline con duración variable, `Ping` con valor variable), `spectator`/modo 3 (difiere entre 1.7.10 y 1.8.8), la destrucción completa de entidades en mundos no cargados y los branches de inventario completo sin kitmap; esas ramas quedan cubiertas por las pruebas unitarias y de adaptadores.
- La creación real de `LazarusKickEvent`, `Bukkit.getOnlinePlayers`/`getWorld`/`getOfflinePlayer`, `Messages.sendMessage`, `Tasks.async` y `ItemUtils.updateInventory` se ejerce en los escenarios reales; en unitarios los adaptadores prueban la delegación mediante constructores funcionales o singletons simulados para evitar el conflicto de métodos puente de las APIs híbridas 1.7/1.8 de Spigot.
