# ADR 0065: corte de MobStack

- Estado: aceptada, verificada en servidor real
- Fecha: 2026-12-25

## Contexto

`MobStackHandler` se añadía condicionalmente en `HandlerManager` cuando `Config.MOB_STACK_ENABLED` era verdadero (por defecto `true`). `disable()` recorría los mundos y eliminaba las entidades `Monster` con `isCustomNameVisible()`. `onCreatureSpawn` (`ignoreCancelled=true`) retornaba si la razón era `CUSTOM`; si no, para cada entidad cercana en `Config.MOB_STACK_RADIUS` llamaba a `stackEntity(nearby, entity)`. `onChunkLoad` recorría las entidades del chunk y llamaba a `stackEntity(nearby, entity)` para cada cercana dentro del radio. `onEntityDeath` ignoraba jugadores y llamaba a `unstackEntity(entity)`. `stackEntity` exigía dos `LivingEntity`, mismo tipo, no muertas, tipos contenidos en `Config.MOB_STACK_ENTITIES`, que `NmsUtils.isCombatLogger` fuera falso en ambas y que ninguna tuviera metadata `loggerBait`; calculaba `oldAmount` del nombre (`ChatColor.stripColor(name.replace("x",""))` + entero) y `newAmount` (1 o el del apilado), sumaba `oldAmount == 0 ? newAmount + 1 : oldAmount + newAmount`, retornaba si superaba `Config.MOB_STACK_MAX_AMOUNT`, eliminaba `toStack`, y renombraba `stackOn` a `ChatColor.valueOf(Config.MOB_STACK_COLOR) + "x" + finalAmount` con nombre visible. `unstackEntity` leía el tamaño; si era `> 1`, creaba una nueva entidad en la ubicación con el mismo tipo y nombre `x(size-1)` visible y, si era `Ageable`, la marcaba adulta. No había API externa, comando ni campo en `Lazarus`.

## Decisión

- `modules/mobstack` contiene `MobStackSettings`, `MobStackLoggers` (`isCombatLogger`), `MobStackWorlds` (`worlds`), `MobStackService` (`Listener`) y `MobStackModule`.
- El servicio solo registra el listener si `settings.enabled()`; `stop()` elimina solo `Monster` con nombre visible en todos los mundos, desregistra una vez y no hace nada si nunca arrancó. Conserva las tres ramas de eventos, guardas, parseo tolerante de nombres, suma de cantidades, límite máximo, creación de entidad al morir y `setAdult` para `Ageable`.
- Adaptadores: `LegacyMobStackSettings` lee en vivo `Config.MOB_STACK_ENABLED`, `MOB_STACK_COLOR`, `MOB_STACK_RADIUS`, `MOB_STACK_ENTITIES` y `MOB_STACK_MAX_AMOUNT`; `LegacyMobStackLoggers` delega en `NmsUtils.getInstance().isCombatLogger(entity)`; `LegacyMobStackWorlds` devuelve `Bukkit.getWorlds()`.
- `MobStackModule` delega `start`/`stop`. En `Lazarus` se declara `mobStackModule` **después** de `handlerManager` y `kitmapModule` (el handler legado estaba en `HandlerManager` después de Subclaim y antes de RankAnnouncer; los módulos con listeners que deben ejecutarse antes se mantienen antes en el registro), se construye con adaptadores y `BukkitListenerRegistrar`, y `disableManagers` ejecuta `core.stop("mobstack")` tras `kitmap`. Se elimina la creación condicional de `MobStackHandler` en `HandlerManager` y se borra la clase legada.

## Rarezas preservadas

- Con `MOB_STACK.ENABLED: false` no se registra listener ni se ejecuta limpieza al parar; con `true` el arranque registra el listener y la parada limpia monstruos visibles antes de desregistrar. El borrado solo afecta a `Monster` con `isCustomNameVisible()`, no a otros `LivingEntity` ni a monstruos con nombre oculto.
- `onCreatureSpawn` solo procesa razones distintas de `CUSTOM`; la pila comprueba primero `LivingEntity`/tipo/muerte, después la lista blanca de tipos, luego logger de combate y metadata `loggerBait`, y finalmente las cantidades y el máximo. El nombre se interpreta eliminando todos los caracteres `x` y los códigos de color; un nombre no numérico cuenta como 0. El límite se compara con `>` (igual al máximo permitido). Al apilar, `toStack` se elimina y `stackOn` recibe el nombre con color y visibilidad; un nombre preexistente inválido se trata como 0 y produce `x2` con un nuevo `x1`.
- `onEntityDeath` no toca jugadores; con tamaño `<= 1` o sin nombre no crea entidad. Con tamaño `3` crea una entidad nueva con nombre `x2` visible y la marca adulta si es `Ageable`, dejando la entidad muerta original para el resto del tick. El arnés real muestra ambas entradas temporalmente en `rbh living` (`dead=true` para la original) porque la eliminación de la entidad muerta ocurre después; el dorado lo fija igual en ambos servidores.
- En `rbh living`, el arnés compilado contra 1.8 llamaba a `Entity.getCustomName()` sobre la interfaz `Entity`, método ausente en la API runtime de Spigot 1.7 (`NoSuchMethodError` y salida vacía). Se corrigió el arnés casteando a `LivingEntity` antes de consultar nombre/visibilidad, que sí existe en 1.7; no se normalizó ninguna diferencia. Las entidades se crean en el chunk cargado del spawn para evitar el `dead` de `World.addEntity` en chunks no cargados.

## Verificación

- `mvn test` en la VPS: **1852/1852** pruebas verdes (16 nuevas de MobStack sobre las 1836 previas).
- JAR de Redbird probado: `sha256 ddc400880ae250f1060a2f4abfac20569761e6dbcaf8e6183a1217612f4aff83`.
- Suite `mobstack` (2 escenarios): dorados del legado 4/4 GOLDEN en 29,4 s (Paper 14,8 s, Spigot 14,7 s), con trazas idénticas entre servidores (`cross-server-diffs: []`).
- Control legado en la VPS: 4/4 PASS en 54,6 s (Paper 39,7 s por arranque lento, Spigot 14,9 s).
- Redbird en la VPS: 4/4 PASS en 29,8 s (Paper 14,7 s, Spigot 15,1 s), sin diferencias frente a los dorados.

## Límites conocidos

- Los escenarios reales cubren el modo por defecto con apilado de dos vacas (`x2` visible), no apilado de una al morir la apilada (`x1`), y el modo deshabilitado con dos vacas sin nombre que no se apilan ni se desapilan al morir una. Las guardas de tipo/muerte/lista blanca/logger/`loggerBait`, cantidades combinadas, máximo, nombre inválido, `Ageable.setAdult`, `ChunkLoadEvent`, limpieza de monstruos visibles y adaptadores se cubren en unitarias con dobles; no se prueba el apilado automático por spawn natural real ni la carga de chunk con entidades apilables.
