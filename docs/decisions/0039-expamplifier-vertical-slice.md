# ADR 0039: corte de ExpAmplifier

- Estado: aceptada, verificada en servidor real
- Fecha: 2026-12-25

## Contexto

`ExpAmplifierHandler` (en `handlers`, registrado por `HandlerManager`) tenía dos listeners de prioridad normal. `EntityDeathEvent` (sin `ignoreCancelled`): si `event.getEntity().getKiller() != null`, tomaba `Player player = event.getEntity().getKiller()`, `ItemStack item = player.getItemInHand()` y, si el ítem no era nulo y contenía `Enchantment.LOOT_BONUS_MOBS`, calculaba `amplifier = level * Config.EXP_AMPLIFIER_LOOTING` y hacía `event.setDroppedExp(event.getDroppedExp() * amplifier)`. `BlockBreakEvent` (`ignoreCancelled = true`): tomaba `event.getPlayer().getItemInHand()`, y si el ítem no era nulo y contenía `Enchantment.LOOT_BONUS_BLOCKS`, calculaba `amplifier = level * Config.EXP_AMPLIFIER_FORTUNE` y hacía `event.setExpToDrop(event.getExpToDrop() * amplifier)`. No tenía estado, comandos, API externa ni persistencia. Los multiplicadores por defecto en `config.yml` son `EXPERIENCE_AMPLIFIER.LOOTING: 3` y `FORTUNE: 3`.

## Decisión

- `modules/expamplifier` contiene `ExpAmplifierSettings` (`lootingMultiplier()`, `fortuneMultiplier()`), `ExpAmplifierService` (implementa `Listener`) y `ExpAmplifierModule`.
- `ExpAmplifierService` conserva ambos listeners con sus anotaciones (`EntityDeathEvent` sin `ignoreCancelled`, `BlockBreakEvent` con `ignoreCancelled = true`, prioridad `NORMAL`), las comprobaciones de killer/ítem/encantamiento, el cálculo multiplicativo `nivel * multiplicador` y la mutación de `droppedExp`/`expToDrop` sin cancelar el evento; el registro/desregistro del listener es único y tolera paradas repetidas y fallos de registro.
- `LegacyExpAmplifierSettings` lee en vivo `Config.EXP_AMPLIFIER_LOOTING` y `Config.EXP_AMPLIFIER_FORTUNE`.
- `ExpAmplifierModule` arranca y detiene el servicio; no registra comandos. `Lazarus` declara `expAmplifierModule` después de `disenchantModule` y antes de `handlerManager`, lo construye en `startExpAmplifierModule()` con el adaptador y `BukkitListenerRegistrar`, y ejecuta `core.stop("expamplifier")` tras `disenchant` en `disableManagers`. Se elimina `ExpAmplifierHandler` de `HandlerManager` y se borra la clase legada.
- El arnés añade `rbh breakexp <jugador> <x> <y> <z> <exp>`: crea un `BlockBreakEvent` real, fija `expToDrop` inicial al valor indicado antes de disparar el evento, rompe el bloque si no se cancela y responde con bloque original, cancelación, bloque posterior y `expToDrop` resultante. `rbh break` queda intacto para no alterar dorados previos.

## Rarezas preservadas

- El multiplicador es `nivel de encantamiento * Config.EXP_AMPLIFIER_*`; con nivel 0 o sin encantamiento no se aplica. Un `expToDrop` inicial 0 permanece 0. No hay comprobación de creativo, de tipo de bloque ni de si el bloque realmente suelta experiencia; looting no afecta a bloques y fortune no afecta a muertes de entidades.
- Un ítem nulo o sin el encantamiento correspondiente deja el evento intacto. En muerte de entidad sin killer se retorna sin consultar multiplicadores. `onBlockBreak` ignora eventos ya cancelados por la anotación.
- Los dos multiplicadores se leen en vivo del puerto en cada evento; los valores de configuración se pueden sobrescribir por escenario (`EXPERIENCE_AMPLIFIER.FORTUNE`).

## Verificación

- `mvn test` en la VPS: **1316/1316** pruebas verdes (13 nuevas de ExpAmplifier sobre las 1303 previas).
- JAR de Redbird probado: `sha256 482aeb2a11bf404d71baa0a48315e6cbffcbc7280dfc1e376856798666b4b458`.
- Suite `expamplifier` (2 escenarios): dorados del legado 4/4 GOLDEN en 47,4 s (Paper 23,5 s, Spigot 23,9 s), con trazas idénticas entre servidores (`cross-server-diffs: []`).
- Control legado en la VPS: 4/4 PASS en 47,5 s (Paper 22,8 s, Spigot 24,7 s).
- Redbird en la VPS: 4/4 PASS en 48,4 s (Paper 24,0 s, Spigot 24,3 s), sin diferencias frente a los dorados. Los escenarios confirman `expToDrop=30`, `7`, `5`, `30`, `20` y `9` según nivel, configuración y encantamiento.

## Límites conocidos

- Los escenarios reales cubren `BlockBreakEvent` con fortuna 2 y configuración 3 (`5 * 2 * 3 = 30`), sin encantamiento (`7`), sólo looting (`5`), configuración `FORTUNE: 5` con fortuna 3 (`2 * 3 * 5 = 30`) y fortuna 1 (`4 * 1 * 5 = 20`), y sin encantamiento (`9`), además de bloque roto a `AIR`; la rama `EntityDeathEvent` con killer/looting, ítems nulos, ausencia de encantamiento, multiplicadores en vivo y anotaciones se cubren en unitarias, ya que el arnés no simula muertes de entidades con botín de experiencia controlado. No hay comandos, permisos ni persistencia que cubrir.
