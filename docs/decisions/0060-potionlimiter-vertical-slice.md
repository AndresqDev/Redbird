# ADR 0060: corte de PotionLimiter

- Estado: aceptada, verificada en servidor real
- Fecha: 2026-12-25

## Contexto

`PotionLimiterHandler` (registrado en `HandlerManager`, `Listener`) cargaba en su constructor la sección `POTION_LIMITER` de `plugins/Lazarus/limiters.yml`: recorría las claves, ignoraba las que tuvieran `LEVEL == -1`, y por cada una creaba un límite con `PotionEffectType.getByName(tipo)`, `LEVEL` y `EXTENDED`. `disable()` vaciaba la lista. `shouldNotCancelEffect(Potion)` devolvía `true` si el objeto era nulo; si no, recorría `potion.getEffects()`: si algún tipo no tenía límite devolvía `true` inmediatamente; si el límite tenía nivel `0` o `(amplifier + 1) > level` devolvía `false`; si la poción tenía duración extendida y el límite no admitía extendidas devolvía `false`; al terminar devolvía `true`. `shouldNotCancelEffect(PotionEffect)` devolvía `true` si no había límite y, si había, `level != 0 && (amplifier + 1) <= level`. `onPotionBrew` (`ignoreCancelled=true`): clonaba el ingrediente del `BrewerInventory`, copiaba hasta tres pociones originales clonadas y programaba `Tasks.sync` para revisar las pociones resultantes: saltaba nulas o con `durability == 0`, y si `shouldNotCancelEffect(Potion.fromItemStack(...))` era falso restauraba la poción original en ese slot. `onPlayerItemConsume` (`ignoreCancelled=true`, prioridad `LOW`) ignoraba objetos que no fueran `POTION` o con `durability == 0`; si la poción no estaba permitida cancelaba el evento, dejaba la mano en `Material.AIR` y enviaba `PREFIX + POTION_LIMITER_DENY_MESSAGE`. `onPotionSplash` (`ignoreCancelled=true`) cancelaba el evento si la poción no estaba permitida y, solo si el lanzador era jugador, limpiaba la mano y enviaba el mismo mensaje. `Lazarus` tenía un campo `potionLimiterHandler` sin uso externo.

## Decisión

- `modules/potionlimiter` contiene `PotionLimit`, `PotionLimits` (`load`), `PotionLimiterApi` (`shouldNotCancelEffect` para `Potion` y `PotionEffect`), `PotionLimiterMessages` (`denyMessage`), `PotionLimiterPotions` (`fromItemStack`), `PotionLimiterScheduler` (`runSync`), `PotionLimiterService` (implementa la API y `Listener`), `PotionLimiterModule`.
- `PotionLimiterService` carga los límites una sola vez en el constructor a partir del puerto `PotionLimits`, conserva las mismas comparaciones y orden de retorno, y replica literalmente las tres ramas de eventos con las mismas anotaciones (`ignoreCancelled`, `LOW` en consume), incluyendo el clon del ingrediente antes de comprobar nulos, la restauración síncrona de pociones originales y la limpieza de mano/mensaje solo para jugadores en splash. `stop()` vacía los límites y desregistra el listener; `start()` lo registra.
- El puerto `PotionLimiterPotions` aísla la conversión estática `Potion.fromItemStack(ItemStack)`; `LegacyPotionLimiterPotions` delega en ella.
- Adaptadores: `LegacyPotionLimits` lee la sección `POTION_LIMITER` de `LimitersFile` con el mismo filtro `LEVEL == -1` y orden de claves; `LegacyPotionLimiterMessages` devuelve `Language.PREFIX + Language.POTION_LIMITER_DENY_MESSAGE` en vivo; `LegacyPotionLimiterScheduler` envuelve `Tasks.sync`.
- `PotionLimiterModule` arranca/para el servicio y expone la API. En `Lazarus` se declara `potionLimiterModule` entre `rebootModule` y `handlerManager`, se construye con los adaptadores y `BukkitListenerRegistrar`, y `disableManagers` ejecuta `core.stop("potionlimiter")`. Se elimina `PotionLimiterHandler` de `HandlerManager`, su campo en `Lazarus` y la clase legada; no había comando ni getter usado.

## Rarezas preservadas

- El archivo `limiters.yml` se lee en la construcción del módulo, no en cada evento: cambios posteriores del archivo no afectan a los límites en memoria. Un `LEVEL: -1` omite el tipo por completo (equivale a sin límite); un `LEVEL: 0` desactiva cualquier poción de ese efecto; `EXTENDED` solo se consulta para pociones extendidas y no para `PotionEffect` sueltos.
- En `shouldNotCancelEffect(Potion)`, encontrar un efecto sin límite devuelve `true` de inmediato y no evalúa los efectos restantes; el orden de `getEffects()` importa. Una poción con efectos vacíos también devuelve `true`. En `shouldNotCancelEffect(PotionEffect)` un límite de nivel `0` devuelve `false` aunque el amplificador sea `0`.
- En `onPotionBrew`, el clon del ingrediente se ejecuta aunque no se use; si el ingrediente es nulo el evento lanza `NullPointerException` antes de programar la tarea. Los slots nulos no se clonan ni se restauran; los slots con `durability == 0` se omiten en la tarea síncrona. El límite se evalúa contra la poción resultante de la maceración, no contra la original.
- En `onPlayerItemConsume`, la cancelación deja la mano en aire y envía el mensaje de denegación solo si la poción está denegada; una poción permitida no modifica el inventario ni la mano. En `onPotionSplash`, el evento se cancela siempre que la poción esté denegada, pero la mano y el mensaje solo se tocan si el lanzador es un `Player`.
- **Codificación de pociones en 1.7/1.8**: los datos de durabilidad se interpretan con `Potion.fromDamage` y `Potion.toDamageValue` del servidor; por ejemplo `8202` (Slow I normal) se permite, `8266` (bit extendido) se deniega con `SLOW.EXTENDED: false`, `8201` (Strength I) se deniega por `INCREASE_DAMAGE.LEVEL: 0`, `8196` (Poison I) se permite con nivel 1 y `8260` extendida se deniega. El dato `8234` (codificación de nivel II) resulta **permitido** por el mapeo legacy de `PotionBrewer`/efectos en ambos servidores; se conserva y queda fijado en los dorados en lugar de corregirlo. El escenario personalizado cambia `SLOW` a nivel 2 extendido, `INCREASE_DAMAGE` a `-1` y `POISON` a nivel 0, confirmando la recarga de límites desde `limiters.yml` al arrancar.
- En el arnés real `rbh consume` construye el `PlayerItemConsumeEvent` con un `ItemStack` sintético y no consume el objeto real; el inventario del jugador solo cambia cuando el handler denegado limpia la mano (`setItemInHand(AIR)`), lo que permite observar la diferencia entre permitido y denegado.

## Verificación

- `mvn test` en la VPS: **1772/1772** pruebas verdes (19 nuevas de PotionLimiter sobre las 1753 previas).
- JAR de Redbird probado: `sha256 13b62ef5caf976e1e66036088613d65239ecde32d8859d18e1096b6c2b3923dc`.
- Suite `potionlimiter` (2 escenarios): dorados del legado 4/4 GOLDEN (Paper 27,3 s, Spigot 27,6 s, total 54,9 s), con trazas idénticas entre servidores (`cross-server-diffs: []`).
- Control legado en la VPS: 4/4 PASS en 55,4 s (Paper 27,6 s, Spigot 27,8 s).
- Redbird en la VPS: 4/4 PASS en 55,7 s (Paper 27,7 s, Spigot 28,0 s), sin diferencias frente a los dorados.

## Límites conocidos

- Los escenarios reales cubren la ruta `PlayerItemConsumeEvent` con datos permitidos/denegados, extensión, nivel 0, agua (`durability 0`), limpieza de mano, mensaje de denegación y límites personalizados desde `limiters.yml`; las rutas `BrewEvent` y `PotionSplashEvent`, la decisión directa sobre `Potion`/`PotionEffect`, carga única de límites y adaptadores se cubren con dobles unitarios (incluido `LegacyPotionLimits` inyectando el mapa `byName` de `PotionEffectType` y `PotionLimiterPotions` verificando la delegación en `Potion.fromItemStack`). No se ejecuta una maceración real con stand de pociones ni un lanzamiento real de poción salpicada; el adaptador `setup`/registro del brew y splash queda cubierto por código y anotaciones.
