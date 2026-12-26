# Inventario y coordinación del refactor pendiente

- Fecha: 2026-12-26
- Base: `refactor/redbird` en `586b7b4`
- Estado verificado de partida: 2100/2100 pruebas, suites verdes en Paper 1.8.8 y Spigot 1.7.10.

## Objetivo

Cerrar la migración estructural de Lazarus/Redbird sin cambiar comportamiento observable. Cada corte conserva el patrón de los ADR 0004–0075: módulo con puertos propios, adaptadores en `compat/lazarus`, pruebas unitarias y de arquitectura, al menos dos escenarios reales con dorado legado en ambos servidores, control legado y comparación Redbird, ADR y documentación.

## Inventario pendiente

### 1. Chat global y prefijos de rango

- `handlers/chat/ChatHandler.java` (159 líneas): handler activo, `setup()` estático, detección ordenada de 18 plugins de rangos y formateo de `AsyncPlayerChatEvent` con formato global, facción, color de chat, consola, ignore y visibilidad.
- `integration/Chat_*.java` (18 clases, 595 líneas): `AquaCore`, `Atom`, `Basic`, `Chronium`, `Core`, `GroupManager`, `HestiaCore`, `LuckPerms`, `mCore`, `Mizu`, `NCore`, `PermissionsEx`, `PowerfulPerms`, `Spark`, `UltraPermissions`, `Zoom`, `Zoot`, `zPermissions`.
- Cargadores actuales de `ChatHandler`: `HandlerManager`, `Lazarus.beforeInit/setupHandlers` (`ChatHandler.setup()`), `compat/lazarus/LegacyMessagingPrefix`, `LegacyReclaimChatPrefix`, `LegacyDynamicChat`, `commands/LffCommand`, `scoreboard/task/ScoreboardUpdaterImpl`.
- `HandlerManager` queda sin handlers tras este corte.

### 2. Comandos genéricos y administrativos

`CommandManager` registra 67 comandos; quedan 65 fuera de habilidades. Se agrupan en cuatro lotes:

- Base (37, `commands/base/`): `Adventure`, `Back`, `Broadcast`, `BroadcastRaw`, `ClearInventory`, `Craft`, `Creative`, `Day`, `Enchant`, `Enderchest`, `Experience`, `Feed`, `Fly`, `Gamemode`, `Give`, `God`, `Heal`, `Ignore`, `Item`, `Kickall`, `Killall`, `Kill`, `More`, `Night`, `Ping`, `Rename`, `Repair`, `Seen`, `Spawner`, `Speed`, `Survival`, `TeleportAll`, `Teleport`, `TeleportHere`, `TeleportPosition`, `Top`, `World`.
- Staff (16, `commands/staff/`): `CopyInventory`, `CustomTimer`, `Exit`, `HardReset`, `Lag`, `LastDeaths`, `LastKills`, `Playtime`, `Sale`, `SetExit`, `SetReclaim`, `SetSlots`, `SetSpawn`, `StaffScoreboard`, `Timer`, `ViewDistance`.
- Superiores (12, `commands/`): `Coords`, `Focus`, `Help`, `Lazarus`, `Lff`, `List`, `MinerEffects`, `Report`, `Request`, `SpawnCredits`, `TellLocation`, `Unfocus`. `Lff` depende del chat y se incluye en ese corte.
- Habilidades (2, `abilities/commands/`): `AbilityCommand`, `AbilityTimerCommand`.

Además, `commands/manager/CommandManager.java`, `BaseCommand`, `SubCommandExecutor` y `SubCommand` son la infraestructura común pendiente de retirar cuando los lotes estén migrados.

### 3. Facciones y claims

- Núcleo de facciones: 41 archivos fuera de comandos, 3783 líneas; incluye `Faction`, `FactionPlayer`, `FactionsManager`, 11 tipos, 3 enums, 17 eventos, `Claim`, `ClaimManager`, `FactionMap`, 3 listeners y los dos managers Mongo (`MongoFactionsManager`, `MongoClaimManager`). Los modelos y eventos públicos deben conservarse congelados si otros consumidores los exponen.
- Comandos de facciones: 72 archivos, 4020 líneas; `FactionsCommandExecutor` con alias `f/factions/t/team/teams`, 30 subcomandos admin y 41 de jugador.
- Dependencias directas de facciones/claims: 190 archivos legados fuera de `compat`/`modules`; 24 adaptadores ya existentes en `compat/lazarus` para módulos migrados.
- Subsistemas visuales asociados: `glass` (2 archivos, 255 líneas) y `selection` (4 archivos, 298 líneas), usados por claims, juego y comandos de área.
- Persistencia: `factions/factions.json`, `factions/players.json`, `factions/claims.json` y colecciones Mongo equivalentes; autoguardado, `/f save`, reembolsos y borrados asíncronos.

### 4. Timers

- 32 archivos, 2172 líneas: `TimerManager`, `Timer`, `PlayerTimer`, `SystemTimer`, `ScoreboardTimer`, 3 eventos públicos, 13 timers de scoreboard, 6 cooldown/facción, 2 de habilidades, `PurgeTimer`, `CustomTimer`, etc.
- Persistencia `timers.yml` para 10 secciones con rarezas de carga/guardado y `disable()` incompleto.
- Consumidores: 12 adaptadores `Legacy*Timers` ya existentes, además de comandos `/timer`, `/customtimer`, `/sale`, `/abilitytimer`, `/hardreset timers`, `/eotw`, `/sotw`, `/purge`, `/rankrevive`, `/logout`, `/f setfreeze|thaw|rally`, facciones, habilidades, scoreboard y Lunar Client.

### 5. Habilidades y clases PvP

- `abilities`: 37 archivos, 3427 líneas; manager, items, tipos, reflection 1.7/1.8, eventos públicos y comandos.
- `classes`: 18 archivos, 2181 líneas; `PvpClassManager`, `PvpClass`, `Archer`, `Bard`, `Bomber`, `Mage`, `Miner`, `Rogue`, items clicables y eventos públicos.
- Referencias cruzadas con timers, facciones/claims, scoreboard, Lunar Client, NMS de CombatLogger y `MinerEffectsCommand`.

### 6. Scoreboard y Tab

- `scoreboard`: 11 archivos, 1608 líneas; manager, NMS/reflection 1.7/1.8, `ScoreboardInput`, tarea actualizadora y `ScoreboardUpdaterImpl` con lecturas de timers, facciones, juegos, habilidades, chat y estadísticas.
- `tab`: 13 archivos, 1096 líneas; manager, NMS/reflection 1.7/1.8, tarea y módulos (`FactionInfoModule`, `NextKothModule`, `PlayerListModule`).
- Dependencias con timers, facciones, claims, chat, juegos, kits y ajustes; `TAB_ENABLED` controla su ciclo de vida.

### 7. Lunar Client

- 8 archivos, 859 líneas: `LunarClientManager`, `CooldownManager`, `WaypointManager`, `TeamViewTask` y modelos de cooldown/waypoint.
- Escucha eventos de timers, facciones, Koth/Conquest/DTC y expone waypoints y team view; depende de la presencia de `LunarClient-API`.

### 8. Persistencia y cierre de bootstrap

- `database`: `MongoManager`, `MongoConfig`, `MongoFactionsManager`, `MongoClaimManager`; tras migrar facciones/claims y perfiles queda por retirar o encapsular lo que sobre.
- `integration/spigot`: `CustomSpigotListener` y `DefaultSpigotListener`, todavía referenciados por el runtime de `DynamicEvent` y por usos residuales.
- `Lazarus` (2376 líneas): composición por reflexión, orden de campos, `setupHandlers`, `disableManagers`, `disableGameManagers` y `setupDatastore`; se reduce a medida que se integran los cortes.
- `HandlerManager` y `CommandManager` se retiran o vacían al completar chat y comandos.
- `config` (3 archivos, 4300 líneas), `utils` (28 archivos, 3895 líneas), modelos/eventos públicos de `games`, `userdata`, `handlers/event`, `handlers/leaderboard`, `handlers/logger`, `staffmode` y eventos públicos de timers/clases quedan congelados mientras sean contrato de API o soporte compartido; su retirada se decide al final.

## Orden recomendado

1. Chat (ADR 0076) y lotes de comandos genéricos (ADR 0077–0079), que son hojas con adaptadores claros.
2. Facciones núcleo y persistencia (ADR 0080); claims, glass y selection (ADR 0081); comandos y listeners de facciones (ADR 0082).
3. Timers (ADR 0083), actualizando todos los `Legacy*Timers` y consumidores.
4. Habilidades y clases PvP (ADR 0084), incluidos sus comandos.
5. Scoreboard (ADR 0085) y Tab (ADR 0086).
6. Lunar Client (ADR 0087).
7. Limpieza de Mongo, bootstrap y utilidades residuales (ADR 0088).

## Coordinación de agentes

- Como máximo cinco subagentes simultáneos.
- Un responsable de edición por archivo. Los archivos compartidos (`Lazarus.java`, `CommandManager.java`, `HandlerManager.java`, `README.md`, `pom.xml`) los integra el lead de forma serializada; cada agente entrega el parche de integración exacto.
- Cada agente trabaja en su worktree y sincroniza una copia privada en la VPS (`/tmp/rb-<slice>`) mediante `rsync`; las ejecuciones de servidores reales se serializan con `flock /tmp/redbird-scenarios.lock`.
- Cada corte entrega código, pruebas, al menos dos escenarios reales con dorados legados de ambos servidores, ADR con secciones de contexto, decisión, rarezas, verificación y límites, y nota de integración.
- No se añaden comentarios en Java/JS nuevo o migrado; sin Lombok en código nuevo; sin estado estático mutable en módulos nuevos; dependencias explícitas.
