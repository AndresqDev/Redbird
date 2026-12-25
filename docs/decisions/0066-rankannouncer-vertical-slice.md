# ADR 0066: corte de RankAnnouncer

- Estado: aceptada, verificada en servidor real
- Fecha: 2026-12-25

## Contexto

`RankAnnouncerHandler` se registraba condicionalmente en `HandlerManager` cuando `Config.ONLINE_RANK_ANNOUNCER_ENABLED` era verdadero (por defecto `true`). En su constructor construía una lista de `RankAnnouncementData` leyendo `Lazarus.getConfig().getSection("ONLINE_RANK_ANNOUNCER")`: por cada clave guardaba `PERMISSION` y `RANK_PREFIX` pasado por `Color.translate`; después programaba `Tasks.syncLater(this::setupAnnouncementTask, 10L)`. `setupAnnouncementTask` programaba `Tasks.asyncTimer(() -> sendRankAnnouncementMessage(), 0L, Config.ONLINE_RANK_ANNOUNCER_INTERVAL * 20L)`. `sendRankAnnouncementMessage` creaba un `LinkedHashMap` permiso→lista en el orden de la lista de rangos, recorría `Bukkit.getOnlinePlayers()` y, por cada jugador y rango, si `!player.isOp() && player.hasPermission(permission)` añadía `rankPrefix + player.getName()` a la lista del permiso; unía todas las listas con `Language.ONLINE_RANK_ANNOUNCER_DELIMITER` y, si el resultado no era vacío, por cada línea de `Language.ONLINE_RANK_ANNOUNCER_MESSAGE` reemplazaba `<donators>` y la enviaba a todos los jugadores online (consultando `Bukkit.getOnlinePlayers()` de nuevo por línea). `disable()` vaciaba la lista y cancelaba la tarea de anuncio si existía. No había API externa, comando ni campo en `Lazarus`.

## Decisión

- `modules/rankannouncer` contiene `RankAnnouncement`, `RankAnnouncerSettings` (`enabled`, `intervalSeconds`), `RankAnnouncements` (`load`), `RankAnnouncerScheduler`/`RankAnnouncerTask`, `RankAnnouncerPlayers`, `RankAnnouncerMessages`, `RankAnnouncerApi` (`isActive`, `announceNow`), `RankAnnouncerService` y `RankAnnouncerModule`.
- El servicio no carga datos ni programa tareas si `enabled` es falso; al arrancar carga la lista, programa `scheduleLater(10)` y marca activo; `stop` limpia datos, cancela la tarea asíncrona si fue creada y desactiva; conserva el `LinkedHashMap`, la exclusión de operadores, el orden de rangos, el `StringJoiner`, la reconstrucción de la lista de online por línea y el envío global también a operadores y jugadores sin rango.
- `announceNow()` es una entrada de API usada por el arnés para disparar la misma lógica de anuncio sin esperar al temporizador; no altera el camino programado y no hace nada si el módulo no está activo.
- Adaptadores: `LegacyRankAnnouncerSettings` lee `Config.ONLINE_RANK_ANNOUNCER_ENABLED`/`INTERVAL`; `LegacyRankAnnouncements` lee la sección de `Lazarus.getConfig()` y aplica `Color.translate` al prefijo; `LegacyRankAnnouncerScheduler` envuelve `Tasks.syncLater` y `Tasks.asyncTimer` devolviendo `BukkitTask::cancel`; `LegacyRankAnnouncerPlayers` devuelve copia de `Bukkit.getOnlinePlayers()`; `LegacyRankAnnouncerMessages` lee delimitador y líneas de `Language` en vivo.
- `RankAnnouncerModule` delega `start`/`stop` y expone la API. En `Lazarus` se declara `rankAnnouncerModule` después de `handlerManager`, `kitmapModule` y `mobStackModule`, se construye con los adaptadores y `disableManagers` ejecuta `core.stop("rankannouncer")` tras `mobstack`. Se elimina la creación condicional en `HandlerManager` y se borra `RankAnnouncerHandler`.

## Rarezas preservadas

- Con `ONLINE_RANK_ANNOUNCER_ENABLED: false` no se carga la sección, no se programa `syncLater`, `isActive()` es falso y no se envía nada; con `true` la carga y programación ocurren al arrancar. La tarea de `syncLater(10L)` no se cancela si el módulo se para antes de ejecutarse (igual que el legado, que no guardaba su handle); el handle guardado es solo el del `asyncTimer` creado por `setupAnnouncementTask`.
- El anuncio incluye solo jugadores no operadores con el permiso de cada rango; un mismo jugador con dos permisos aparece una vez por rango en el orden de la configuración. Los operadores y jugadores sin permisos no aparecen como donantes, pero sí reciben el broadcast global. Las listas de jugadores se reconstruyen con `Bukkit.getOnlinePlayers()` una vez para formar el texto y otra por cada línea a enviar.
- Si no hay ningún donante elegible, el `StringJoiner` queda vacío y no se envía ninguna línea (ni siquiera las vacías de la plantilla). Las líneas y el delimitador se leen en vivo desde `Language`, y el prefijo de rango ya traducido se carga al arrancar.
- El arnés añade `rbh rankannounce` con reflexión compatible con ambos JAR: en el legado busca `HandlerManager.getHandler(RankAnnouncerHandler.class)` y ejecuta `sendRankAnnouncementMessage`; en Redbird busca el campo `rankAnnouncerModule`, consulta `isActive()` y llama a `announceNow()`. En ambos casos devuelve `rankannounce active=true result=sent` cuando el handler existe/está activo y `active=false result=skipped` cuando el modo está desactivado, permitiendo comparar dorados sin depender del tiempo del temporizador.

## Verificación

- `mvn test` en la VPS: **1864/1864** pruebas verdes (12 nuevas de RankAnnouncer sobre las 1852 previas).
- JAR de Redbird probado: `sha256 c46f8edd2a3fb8e14c3263473d7ee7b21f7ac82760441e38d0c51c7e9c124776`.
- Suite `rankannouncer` (3 escenarios): dorados del legado 6/6 GOLDEN en 42,9 s (Paper 20,6 s, Spigot 22,3 s), con trazas idénticas entre servidores (`cross-server-diffs: []`).
- Control legado en la VPS: 6/6 PASS en 69,5 s (Paper 21,7 s, Spigot 47,7 s por arranque lento).
- Redbird en la VPS: 6/6 PASS en 45,1 s (Paper 22,1 s, Spigot 23,0 s), sin diferencias frente a los dorados.

## Límites conocidos

- Los escenarios reales cubren los rangos por defecto con permisos concedidos/revocados, exclusión de operador, jugador sin permisos, broadcast a todos los online, sección de configuración personalizada con dos rangos para el mismo jugador y modo desactivado con salida `active=false`. El temporizador periódico real (programación a 10 ticks y repetición asíncrona cada `INTERVAL * 20`), el estado inactivo sin carga, el envío vacío, los adaptadores y la cancelación se cubren en unitarias con dobles; no se espera el intervalo de 600 s en servidor real.
