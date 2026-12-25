# ADR 0063: corte de EntityLimiter

- Estado: aceptada, verificada en servidor real
- Fecha: 2026-12-25

## Contexto

`EntityLimiterHandler` (registrado siempre en `HandlerManager`, `Listener`) cargaba en su constructor la sección `ENTITY_LIMITER` de `limiters.yml`: tomaba las claves cuyo booleano era falso, las convertía con `EntityType.valueOf` y las guardaba en un `EnumSet` (vacío si no había ninguna); `disable()` vaciaba el conjunto. `onEntitySpawn(EntitySpawnEvent)` (`ignoreCancelled=true`, prioridad `LOWEST`) cancelaba si el tipo de la entidad estaba deshabilitado. `onEntitySpawn(VehicleCreateEvent)` (prioridad `LOWEST`, sin `ignoreCancelled`) eliminaba el vehículo si su tipo estaba deshabilitado. `onCreatureSpawn(CreatureSpawnEvent)` (`ignoreCancelled=true`, prioridad `LOWEST`) retornaba sin hacer nada si la razón era `CUSTOM`; si `Config.MOBS_SPAWN_ONLY_FROM_SPAWNERS` estaba activo y la razón no pertenecía a `ServerUtils.ALLOWED_SPAWN_REASONS` (`SPAWNER_EGG`, `EGG`, `SPAWNER`, `BREEDING`, `CUSTOM`, `SLIME_SPLIT`), cancelaba y retornaba; si el número de entidades del chunk de la entidad superaba `Config.MOB_LIMIT_PER_CHUNK`, cancelaba. No tenía API externa, comando ni campo en `Lazarus`.

## Decisión

- `modules/entitylimiter` contiene `EntityLimits` (`load`), `EntityLimiterSettings` (`mobsSpawnOnlyFromSpawners`, `mobLimitPerChunk`, `isAllowedSpawnReason`), `EntityLimiterService` (`Listener`), `EntityLimiterModule`.
- `EntityLimiterService` carga los tipos deshabilitados una vez en el constructor a partir de `EntityLimits` (copia `EnumSet` o conjunto vacío), los limpia en `stop()`, registra/desregistra el listener en `start()`/`stop()` y replica las tres ramas de eventos con las mismas prioridades, `ignoreCancelled`, orden de guardas y mensajes/acciones (incluida la eliminación del vehículo y la comprobación de tamaño del chunk).
- Adaptadores: `LegacyEntityLimits` lee `Lazarus.getLimitersFile().getSection("ENTITY_LIMITER")`, filtra claves con booleano falso y las convierte a `EntityType`; `LegacyEntityLimiterSettings` lee en vivo `Config.MOBS_SPAWN_ONLY_FROM_SPAWNERS`, `Config.MOB_LIMIT_PER_CHUNK` y consulta `ServerUtils.ALLOWED_SPAWN_REASONS`.
- `EntityLimiterModule` arranca/para el servicio. En `Lazarus` se declara `entityLimiterModule` tras `portalModule` y antes de `handlerManager`, se construye con `LegacyEntityLimits`, `LegacyEntityLimiterSettings` y `BukkitListenerRegistrar`, y `disableManagers` ejecuta `core.stop("entitylimiter")` tras `portal`. Se elimina `EntityLimiterHandler` de `HandlerManager` y se borra la clase legada; no había comando ni campo/getter.

## Rarezas preservadas

- Los tipos deshabilitados se leen una sola vez al construir el módulo, no en cada evento; `stop()` vacía el conjunto, por lo que tras parar el módulo deja de cancelar aunque el listener se hubiera registrado antes. Con el archivo por defecto todas las claves de `ENTITY_LIMITER` son `true` y el conjunto queda vacío.
- `EntitySpawnEvent` y `CreatureSpawnEvent` tienen `ignoreCancelled=true` y prioridad `LOWEST`; `VehicleCreateEvent` no tiene `ignoreCancelled` y elimina el vehículo en lugar de cancelar (el evento no es cancelable). En `CreatureSpawnEvent` la razón `CUSTOM` tiene prioridad sobre el filtro de spawners y sobre el límite de chunk; con `MOBS_SPAWN_ONLY_FROM_SPAWNERS` activo, las razones no permitidas se cancelan antes de mirar el límite de entidades; el límite solo cancela si `entidadesEnChunk > MOB_LIMIT_PER_CHUNK` (igual al límite no cancela).
- En el arnés real añadido para verificar el corte, `World.spawnEntity(location, type)` crea la entidad con razón `CUSTOM` en el chunk ya cargado del spawn del jugador; si el evento se cancela o la entidad no queda viva, `isDead()` es verdadero y `rbh spawn` informa `alive=false`, mientras que una entidad permitida con `keep` queda viva y `rbh entitycount` la cuenta. El primer intento de escenario en coordenadas `100,100` tras `rbh tp` dio `alive=false` para todas las entidades porque el chunk aún no estaba cargado (`World.addEntity` marca `dead` si el chunk no está cargado); se corrigió el escenario usando el chunk inicialmente cargado del spawn (`193,-387`), sin normalizador ni cambio de plugin. Los tipos prohibidos se prueban con `CHICKEN: false` y `BOAT: false` en un `limiters.yml` completo; el barco deshabilitado no queda vivo.

## Verificación

- `mvn test` en la VPS: **1820/1820** pruebas verdes (12 nuevas de EntityLimiter sobre las 1808 previas).
- JAR de Redbird probado: `sha256 f80a6ac9b4f68a760476e303ca8edf5e170764075108761a0be430c4a4937f99`.
- Suite `entitylimiter` (2 escenarios): dorados del legado 4/4 GOLDEN en 29,5 s (Paper 14,2 s, Spigot 15,3 s), con trazas idénticas entre servidores (`cross-server-diffs: []`).
- Control legado en la VPS: 4/4 PASS en 55,0 s (Paper 14,4 s, Spigot 40,6 s por arranque lento puntual).
- Redbird en la VPS: 4/4 PASS en 30,5 s (Paper 14,6 s, Spigot 15,9 s), sin diferencias frente a los dorados.

## Límites conocidos

- Los escenarios reales cubren la carga por defecto con todas las entidades permitidas, un archivo personalizado deshabilitando `CHICKEN` y `BOAT`, el alta real de `COW`/`CHICKEN`/`BOAT`, el conteo cercano con `rbh entitycount` y la diferencia entre entidad viva y cancelada/eliminada. Las ramas de `CreatureSpawnEvent` (`CUSTOM`, filtro de razones permitidas, límite por chunk), `VehicleCreateEvent`, el orden de prioridades y los adaptadores se cubren en unitarias con dobles; en servidor real `World.spawnEntity` usa razón `CUSTOM`, por lo que el filtro de spawners y el límite por chunk no se ejercitan allí.
