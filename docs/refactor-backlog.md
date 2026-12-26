# Cierre del refactor Redbird

- Fecha: 2026-12-26
- Rama: `refactor/redbird`
- Estado: inventario pendiente cerrado; todos los cortes estructurales ADR 0004–0088 integrados.

## Resumen

El inventario histórico de pendientes (chat, comandos, facciones, claims, timers, habilidades/clases PvP, scoreboard, tab, Lunar Client y persistencia/bootstrap) quedó resuelto por los cortes verticales sucesivos:

| Área | ADR |
|---|---|
| Kits, perfiles, economía, schedule, loot, hologram, staff, deathban, DTC, king, mountain, restore, koth, conquest, dragon, leaderboard, stats, warps, notes, freeze, staffchat, chatcontrol, blockedcommands, filter, messaging, settings, foundore, bottle, inventory, border, logout, disabledblocks, disenchant, expamplifier, goldenapple, netherportaltrap, recipes, cobwebremover, purge, reclaim, autosmelt, salvage, mapkit, deathsign, signelevator, rankrevive, headdrop, stattrak, crowbar, killstreak, combattag, spawnteleport, endportal, reboot, potionlimiter, kitmap, portal, entitylimiter, minecartelevator, mobstack, rankannouncer, eotw, combatlogger, enderpearl, enchantlimiter, deathmessage, subclaim, sotw, pvpprot, dynamic | 0004–0075 |
| Chat, basecommands, staffcommands, topcommands | 0076–0079 |
| Facciones núcleo, claims/glass/selection, comandos y listeners de facciones | 0080–0082 |
| Timers | 0083 |
| Habilidades y clases PvP | 0084 |
| Scoreboard y Tab | 0085–0086 |
| Lunar Client | 0087 |
| Persistencia y bootstrap (cierre) | 0088 |

## Estado final (ADR 0088)

- `Lazarus` compone explícitamente todos los módulos en el orden heredado, sin reflexión ni `ManagerEnabler`; `setupDatastore()` arranca facciones, claims, perfiles y timers, y `setupManagers()` arranca los módulos de managers, tab (si `TAB_ENABLED`) y Lunar Client (si procede). `finishStartup()` emite el log final y fija `fullyEnabled=true`.
- El apagado usa `Core` en el orden observable `scoreboard` → `tab` → `claims` → `factions` → `timers` → `profiles` → `disableManagers()` → `disableGameManagers()` → `disableCommandManagers()` → `economy` → `core.stop()`; después `MongoManager.disable()` y `NmsUtils.disable()`. Todos los módulos arrancados tienen una parada explícita única.
- Se retiraron los restos sin consumidores: `MongoConfig` (plegado en `MongoManager`), `MongoFactionsManager`, `MongoClaimManager`, `CommandManager`/`BaseCommand`/`SubCommand`/`SubCommandExecutor`, `HandlerManager`/`Handler`, `ManagerEnabler`, `TabManager`, wrappers legacy `ScoreboardUpdaterImpl`/`TabUpdaterImpl`, y la fachada/modelos/wrappers legacy de Lunar Client salvo `CooldownType`.
- Las fachadas congeladas (`FactionsManager`, `ClaimManager`, `GlassManager`, `SelectionManager`, `TimerManager`, `ScoreboardManager`) y los modelos/eventos públicos permanecen; los constructores auto-adjuntos se retiraron y el cableado usa `attach(...)` explícito.
- `LegacyFactionsCommandsIntegrations` actualiza la lista de jugadores de facción mediante `Lazarus.getInstance().getTabModule().service().updateFactionPlayerList(...)`.
- `integration/spigot` se conserva: `DynamicEvent` lo instala en tiempo de ejecución (`LegacyDynamicRuntime.installListeners`) y no es código muerto.
- Inventario y documentación de sistema se mantienen como referencia histórica con notas de estado ADR 0088; la guía de cierre y verificación está en `docs/decisions/0088-bootstrap-and-persistence-cleanup.md`.

## Verificación de cierre

- `mvn -B package` en la VPS: BUILD SUCCESS, 3071/3071 pruebas verdes, `ArchitectureTest` 21/21.
- Escenarios reales contra el JAR de la rama: ver resultados en `docs/decisions/0088-bootstrap-and-persistence-cleanup.md`.
