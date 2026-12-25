# ADR 0062: corte de Portal

- Estado: aceptada, verificada en servidor real
- Fecha: 2026-12-25

## Contexto

`PortalHandler` (registrado en `HandlerManager`, `Listener`, sin estado ni referencias externas) tenía dos listeners de `PlayerPortalEvent`. `onNetherPortal` (`ignoreCancelled=true`, prioridad `LOWEST`): si `Config.NETHER_PORTAL_TRANSLATION_ENABLED` estaba activo y la causa era `TeleportCause.NETHER_PORTAL`, desde mundo `NORMAL` clonaba `event.getFrom()`, cambiaba el mundo al de `event.getTo()`, dividía X y Z por `Config.NETHER_PORTAL_TRANSLATION_VALUE` y llamaba a `event.setTo`; desde mundo `NETHER` hacía lo mismo multiplicando X y Z; en otros entornos no tocaba nada. `onPlayerPortal` (`ignoreCancelled=true`, prioridad `HIGHEST`): con entorno `NORMAL` y causa `END_PORTAL` fijaba el destino a `Config.WORLD_SPAWNS.get(Environment.THE_END)` o al spawn del mundo destino si era nulo; con `THE_END` y `END_PORTAL` usaba `Config.WORLD_EXITS.get(Environment.THE_END)` o el spawn del destino; con `NETHER` y `NETHER_PORTAL` consultaba `ClaimManager.getInstance().getFactionAt(event.getFrom())` y solo si era `instanceof SpawnFaction` llamaba a `event.useTravelAgent(false)` y fijaba `WORLD_EXITS.get(Environment.NETHER)` o el spawn del destino; con `NORMAL` y `NETHER_PORTAL` hacía lo propio con `WORLD_SPAWNS.get(Environment.NETHER)`. El resto de combinaciones no cambiaba el evento.

## Decisión

- `modules/portal` contiene `PortalSettings` (flag y valor de traducción, spawn/exit de End y Nether), `PortalClaims` (`isSpawnClaim(Location)`) y `PortalService` (`Listener`) más `PortalModule`.
- `PortalService` conserva ambas anotaciones y todo el orden de ramas y guardas, incluyendo el retorno temprano si la facción en el origen no es `SpawnFaction`, la llamada a `useTravelAgent(false)` solo en esas ramas, el uso del mundo de `event.getTo()` en la traducción y los fallbacks a `toWorld.getSpawnLocation()`.
- Adaptadores: `LegacyPortalSettings` lee en vivo los dos campos `Config.NETHER_PORTAL_TRANSLATION_*`, `Config.WORLD_SPAWNS` y `Config.WORLD_EXITS` para Nether/End; `LegacyPortalClaims` comprueba `ClaimManager.getInstance().getFactionAt(location) instanceof SpawnFaction`.
- `PortalModule` registra el listener al arrancar y lo desregistra al parar. En `Lazarus` se declara `portalModule` entre `potionLimiterModule` y `handlerManager`, se construye con `LegacyPortalSettings`, `LegacyPortalClaims` y `BukkitListenerRegistrar`, y `disableManagers` ejecuta `core.stop("portal")` tras `potionlimiter`. Se elimina `PortalHandler` de `HandlerManager` y se borra la clase legada; no había comando ni campo/getter.

## Rarezas preservadas

- La traducción Nether solo se aplica con la causa exacta `NETHER_PORTAL` y el flag activo; ocurre en prioridad `LOWEST`, por lo que puede ser sobrescrita después por `onPlayerPortal` (`HIGHEST`) si el origen está en un claim `SpawnFaction`: en ese caso el destino final es `NETHER_SPAWN`/`NETHER_EXIT` o el spawn del mundo destino, no la coordenada traducida. Si el flag está desactivado, `onNetherPortal` retorna sin tocar el evento y `onPlayerPortal` decide únicamente por claim para `NORMAL`+`NETHER_PORTAL`.
- La traducción normal divide X/Z usando el mundo de `event.getTo()` para el destino, conserva Y y no modifica `event.getFrom()`; la de Nether multiplica. Si el valor configurado fuera `0`, se conserva la aritmética original (sin guarda añadida).
- En `onPlayerPortal`, el tipo de bloqueo es por `instanceof SpawnFaction` sobre la facción del origen; un claim de otro tipo o wilderness no modifica el evento ni llama a `useTravelAgent(false)`. Las ramas `THE_END`/`NORMAL` con `END_PORTAL` no consultan claims.
- En el servidor real, `World.spawnEntity`/api no permite crear mundos Nether/End (el fixture usa `allow-nether=false`), por lo que el comando nuevo del arnés `rbh portal <player> <cause> <fromX> <fromY> <fromZ> <toX> <toY> <toZ>` crea un `PlayerPortalEvent` con origen y destino en `world` y causa indicada; así se cubren las ramas desde entorno `NORMAL` (traducción, End spawn, claim Spawn, fallback al spawn del mundo). Las ramas desde `NETHER`/`THE_END`, `NETHER_EXIT`, `END_EXIT` y el valor 0 se cubren en unitarias con mundos simulados. El constructor del evento con `TravelAgent` nulo hace que `useTravelAgent()` devuelva `false` aunque el flag interno sea verdadero; por eso el escenario verifica el destino y las unitarias usan un `TravelAgent` simulado para distinguir la llamada a `useTravelAgent(false)`.

## Verificación

- `mvn test` en la VPS: **1808/1808** pruebas verdes (14 nuevas de Portal sobre las 1794 previas).
- JAR de Redbird probado: `sha256 fe0c95880d18e1ab71a4386dc8cea32bac5866aed005d4d7329a03b5b31923c1`.
- Suite `portal` (2 escenarios): dorados del legado 4/4 GOLDEN (Paper 13,7 s, Spigot 13,4 s, total 27,1 s), con trazas idénticas entre servidores (`cross-server-diffs: []`).
- Control legado en la VPS: 4/4 PASS en 26,4 s (Paper 13,0 s, Spigot 13,4 s).
- Redbird en la VPS: 4/4 PASS en 26,5 s (Paper 12,7 s, Spigot 13,8 s), sin diferencias frente a los dorados.

## Límites conocidos

- Los escenarios reales cubren traducción normal con valor 2, `END_PORTAL` normal con `END_SPAWN`, causa desconocida sin cambios, `NETHER_PORTAL` con flag desactivado fuera de claim (destino intacto), dentro de claim `SpawnFaction` (destino `NETHER_SPAWN`) y `END_PORTAL` con `END_SPAWN` vacío usando el spawn del mundo destino. Las ramas de mundo `NETHER`/`THE_END`, `NETHER_EXIT`, `END_EXIT`, `useTravelAgent(false)`, fallback de Nether y adaptadores se cubren en unitarias con dobles; no se ejecuta un viaje real de portal ni se generan mundos Nether/End.
