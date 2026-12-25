# ADR 0043: corte de CobwebRemover

- Estado: aceptada, verificada en servidor real
- Fecha: 2026-12-25

## Contexto

`CobwebRemoveHandler` (en `handlers/block`) sólo se añadía a `HandlerManager` si `Config.COBWEB_REMOVER_ENABLED` era verdadero al arrancar: `if(Config.COBWEB_REMOVER_ENABLED) this.handlers.add(new CobwebRemoveHandler());`. Su constructor creaba un `ConcurrentHashMap<Location, Long>` y una tarea `CobwebRemovalTask extends BukkitRunnable` que se programaba asíncronamente con `runTaskTimerAsynchronously(Lazarus.getInstance(), 0L, 20L)`. `disable()` recorría las claves poniendo cada bloque a `Material.AIR`, limpiaba el mapa y cancelaba la tarea. `scheduleForRemoval(Location)` guardaba `System.currentTimeMillis() + Config.COBWEB_REMOVER_REMOVE_AFTER * 1000L`. Los listeners `BlockPlaceEvent` y `BlockBreakEvent` (`ignoreCancelled = true`, prioridad normal) comprobaban `Config.COBWEB_REMOVER_ENABLED` y `block.getType() == Material.WEB`: colocar programaba la ubicación y romper la eliminaba del mapa. Cada ejecución de la tarea asíncrona recorría el iterador del mapa retirando hasta 50 entradas con expiración `<= System.currentTimeMillis()` (consultado por entrada), y luego llamaba a `Tasks.sync(...)` para poner esos bloques a `Material.AIR`. No tenía comandos, mensajes, API externa ni persistencia.

## Decisión

- `modules/cobwebremover` contiene los puertos `CobwebRemoverSettings` (`enabled()`, `removeAfterSeconds()`), `CobwebRemoverClock` (`currentTimeMillis()`), `CobwebRemoverTask` (`cancel()`) y `CobwebRemoverScheduler` (`runAsyncTimer`, `sync`); `CobwebRemoverService` (implementa `Listener`) y `CobwebRemoverModule`.
- `CobwebRemoverService.start()` lee `settings.enabled()` una vez: si es falso no registra el listener ni programa la tarea (equivalente a la construcción condicional legada); si es verdadero registra el listener y programa la tarea asíncrona con retardo 0 y periodo 20 ticks. `stop()` desregistra el listener, pone a `AIR` los bloques pendientes, limpia el mapa y cancela la tarea una sola vez (idempotente). El mapa es `ConcurrentHashMap<Location, Long>`, el límite es 50, la expiración usa reloj y multiplicador de configuración en vivo, y cada tick programa `sync` incluso si la lista está vacía. Los listeners conservan `ignoreCancelled = true`, prioridad normal, el orden de comprobaciones (`enabled` antes del tipo de bloque) y el comportamiento de colocar/romper.
- Adaptadores: `LegacyCobwebRemoverSettings` lee en vivo `Config.COBWEB_REMOVER_ENABLED` y `Config.COBWEB_REMOVER_REMOVE_AFTER`; `LegacyCobwebRemoverClock` devuelve `System.currentTimeMillis()`; `LegacyCobwebRemoverScheduler` programa la tarea con `Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, task, delay, period)` y devuelve un `CobwebRemoverTask` que cancela el `BukkitTask`, mientras `sync` delega en `Tasks.sync(task::run)`.
- `CobwebRemoverModule` se declara en `Lazarus` después de `recipesModule` y antes de `handlerManager`, se construye en `startCobwebRemoverModule()` con los adaptadores y `BukkitListenerRegistrar`, y se detiene con `core.stop("cobwebremover")` tras `recipes`. Se elimina la alta condicional de `CobwebRemoveHandler` en `HandlerManager` y se borra la clase legada.

## Rarezas preservadas

- Si `COBWEB_REMOVER.ENABLED` es falso al arrancar no se registra listener ni tarea; cambiar la configuración a verdadero después no arranca el removedor (igual que la ausencia del handler legado). Si está habilitado al arrancar y se deshabilita después, el listener y la tarea siguen activos pero las comprobaciones en vivo impiden programar/retirar por eventos; los bloques ya programados siguen expirando.
- Romper una telaraña elimina su entrada pendiente del mapa; si el bloque se reemplaza luego por otro material antes de la expiración, la tarea ya no lo borra. La tarea elimina como máximo 50 entradas por tick; las restantes se procesan en ticks posteriores. La limpieza de `stop()` pone a `AIR` incluso bloques aún no expirados y cancela la tarea.
- La tarea es asíncrona (`runTaskTimerAsynchronously`, retardo 0, periodo 20) y los cambios de bloque se aplican mediante `utils.Tasks.sync`; el reloj y la configuración se leen en vivo al programar y en cada comprobación de expiración. Los eventos no envían mensajes ni cancelan.

## Verificación

- `mvn test` en la VPS: **1394/1394** pruebas verdes (21 nuevas de CobwebRemover sobre las 1373 previas).
- JAR de Redbird probado: `sha256 8a505fddb6acee7a41a50ded7c2912f3a7bdfccb757168d5a7a9061ffd9fb5ea`.
- Suite `cobwebremover` (2 escenarios): dorados del legado 4/4 GOLDEN en 40,1 s (Paper 19,8 s, Spigot 20,3 s), con trazas idénticas entre servidores (`cross-server-diffs: []`).
- Control legado en la VPS: 4/4 PASS en 40,0 s (Paper 19,6 s, Spigot 20,4 s).
- Redbird en la VPS: 4/4 PASS en 41,6 s (Paper 20,2 s, Spigot 21,4 s), sin diferencias frente a los dorados. Los escenarios confirman que la telaraña expira a `AIR` tras el tick asíncrono, que romperla y reemplazarla por `STONE` conserva el `STONE`, y que `ENABLED: false` al arranque deja la telaraña intacta hasta romperla.

## Límites conocidos

- Los escenarios reales cubren expiración de una telaraña con `REMOVE_AFTER: 1` tras `wait` de 2500 ms (tick asíncrono de 1 s), cancelación de expiración al romper y reemplazar por `STONE` (permanece `STONE`), y configuración `ENABLED: false` al arranque (la telaraña permanece y se rompe normalmente). El límite de 50 por tick, el orden/concurrencia del mapa, la limpieza al parar, el cambio en vivo de configuración, el reloj, el programador y las anotaciones se cubren en unitarias; no hay comandos, mensajes ni persistencia que cubrir.
