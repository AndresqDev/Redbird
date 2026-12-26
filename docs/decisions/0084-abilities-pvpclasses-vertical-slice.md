# ADR 0084: Habilidades y clases PvP (vertical slice)

- Estado: aceptada (módulo implementado en paralelo; integración pendiente de serializar por el lead)
- Fecha: 2026-12-26
- Base: `86f37760` (`refactor/redbird`)
- Alcance: `abilities/**` y `classes/**` (55 archivos legados, ~5608 líneas) migrados a `modules/pvp`, con adaptadores nuevos en `compat/lazarus`, pruebas unitarias/de módulo, escenarios reales con dorados legados y este ADR.

## Contexto

Las habilidades (`/ability`, `/abilitytimer`, 27 tipos, items, reflection NMS, utilidades y comandos) y las clases PvP (`PvpClassManager`, `PvpClass`, Archer/Bard/Miner/Rogue/Mage/Bomber, items, `PvpClassUtils`, `PotionEffectRestorer`) eran el último bloque de dominio PvP fuera de `modules`. Dependían directamente de `Lazarus`, `Config`, `Language`, `TimerManager`, `ClaimManager`, `FactionsManager`, `StaffModeApi`, `SotwApi`, `ScoreboardManager`, `NmsUtils`, `ItemUtils`, `Tasks`, `PlayerUtils`, `StringUtils`, `Messages` y eventos públicos congelados.

Las reglas de `ArchitectureTest` ya permiten a los módulos depender de los modelos/eventos congelados (`abilities.AbilityType`, `abilities.AbilityItem`, `abilities.event..`, `classes.manager.PvpClassType`, `classes.manager.PvpClass`, `classes.event..`) y bloquean las implementaciones concretas (`AbilitiesManager`, `PvpClassManager`, Archer/Bard/Bomber/Mage/Miner/Rogue, `abilities.type/commands/reflection/utils`, `classes.items/utils`). En esta rama el código legado permanece operativo para no romper consumidores existentes ni el control real; `modules/pvp` se implementa completo en paralelo.

## Decisión

Se crea el módulo `me.qiooip.lazarus.modules.pvp` con puertos propios y sin estado estático mutable, sin Lombok y sin comentarios en código nuevo:

- `api/`: `PvpApi` (fachada de consumo), `PvpVisibility`, `PvpSettings`, `PvpConfigFiles`, `PvpMessages`, `PvpTimers`, `PvpClaims`, `PvpFactions`/`PvpFaction`, `PvpNms`, `PvpPotions`, `PvpScheduler`/`PvpTask`, `PvpMetadata`, `PvpItems`, `PvpPlayers`, `PvpServer`, `PvpSotw`, `PvpStaff`, `PvpScoreboards`/`PvpScoreboard`, `PvpLoggerBait`, `PvpEvents`/`PvpEventConsumer`, `PvpClock`, `PvpRandom`, `PvpPorts`, `AbilityType`, `PvpClassType`.
- `domain/`: `EnergyPool` (BardPower/MagePower), `PotionEffectDecision` (regla de amplificador/duración y cola de restauración, 12000 ticks), `TextFormat` (`formatDurationWords`, `parseSeconds`).
- `abilities/`: `AbilityItem` base, `AbilityText`, `AbilityUtils`, `AbilitiesService`, 27 tipos en `abilities/type` (AggressivePearl, AntiAbilityBall, AntiRedstone, AntiTrapStar, Cocaine, Combo, Decoy, ExoticBone, FakePearl, FastPearl, GuardianAngel, Invisibility, LoggerBait, LuckyIngot, PocketBard, PotionCounter, PrePearl, Rage, RageBrick, Rocket, Scrambler, SecondChance, StarvationFlesh, Switcher, SwitchStick, TankIngot, WebGun).
- `classes/`: `PvpClass` base, `PvpClassManagerService`, `PotionEffectRestorer`, `PvpClassUtils`, Archer, Bard, Miner, Rogue, Mage, Bomber, items (`ClickableItem`, `BardClickableItem`, `BardHoldableItem`, `MageClickableItem`, `BomberTntGun`).
- `bukkit/command/`: `AbilityCommandHandler`, `AbilityTimerCommandHandler` sobre `CommandRegistrar`.
- `pvp/`: `PvpService` y `PvpModule` (implementa `Module` y `PvpApi`).
- Adaptadores nuevos en `compat/lazarus/`: `LegacyPvpSettings`, `LegacyPvpConfigFiles`, `LegacyPvpMessages`, `LegacyPvpTimers`, `LegacyPvpClaims`, `LegacyPvpFactions`/`LegacyPvpFaction`, `LegacyPvpNms`, `LegacyPvpScheduler`, `LegacyPvpMetadata`, `LegacyPvpItems`, `LegacyPvpPlayers`, `LegacyPvpServer`, `LegacyPvpSotw`, `LegacyPvpStaff`, `LegacyPvpScoreboards`/`LegacyPvpScoreboard`, `LegacyPvpLoggerBait`, `LegacyPvpEvents`, `LegacyPvpClock`, `LegacyPvpRandom`, `LegacyPvpTypes`.

La fachada `PvpApi` expone lo que consumen los bordes legados: `isAbilityItem`, `getAbilityItem`, `getAbilityItemByType`, `enderPearlCooldown`, `enderPearlActivatesTimer`, `refundEnderPearlAbility`, `isArmorHidden`, `reapplyHiddenArmor`, `removePlayerPotionEffect`, `getWarmupOrActivePvpClass`, `getActivePvpClass`, `sendMinerEffectInfo`.

## Rarezas preservadas

Habilidades:

- Hash de item de habilidad: `Objects.hash(displayName, lore)`; `getAbilityItem` exige `hasItemMeta`, `hasDisplayName` y `hasLore`; `isAbilityItem` no comprueba metadata (NPE legado si no hay meta).
- Solo habilidades con `ENABLED: true` entran en los mapas; `section` inexistente o item no parseable se registra con los mensajes legados y deja la habilidad fuera.
- `DISPLAY_NAME` de configuración se aplica al `AbilityType` (en el módulo `setDisplayName`; el wrapper congelado sincroniza el enum legado en integración).
- `ITEM` se construye con `ItemBuilder`: nombre traducido, lore traducida, glow falso opcional; `MATERIAL_ID` vía `ItemUtils.parseItem`.
- `+` `handleAbilityRefund` cancela timer global y de habilidad, añade el item sin comprobar hueco y solo mensajea si `message != null`.
- `sendDelayedMessage` trunca a 1 segundo por jugador y por habilidad (AntiRedstone físico); Combo/Rage usan timer de cooldown con callback; Bard usa 4 segundos para holdables.
- `AbilityActivatedEvent` se dispara antes de comprobar timers; si se cancela en interact se hace `setUseItemInHand(DENY)`, en damage se retorna sin cancelar el daño.
- `removeOneItem=false` exactamente en AggressivePearl, FakePearl, FastPearl, Scrambler, Switcher y WebGun (Decoy mantiene `true` como en el código legado real); el resto `true`.
- `onItemClick`/`onPlayerItemHit` que devuelven `true` consumen item, activan timer global y timer de habilidad con el mensaje de expiración; los que devuelven `false` no lo hacen.
- Orden de carga fijo de las 27 habilidades; registro de listeners de habilidad en orden de enum de `EnumMap` y luego el listener `AbilitiesService` (prioridades/ignoreCancelled idénticos a los originales).
- Timer global respeta `GLOBAL_COOLDOWN.ENABLED` para activación normal; AntiAbilityBall usa `activate(target, duration)` explícito (misma semántica que el timer legado); `WebGun` usa la clave de cooldown `"PrePearl"`; `PrePearl` usa `"PrePearl"` y reactiva enderpearl solo si `ENDER_PEARL.COOLDOWN_ENABLED && ACTIVATE_ENDERPEARL_TIMER`.
- `FastPearl` reduce el cooldown a `ENDERPEARL_COOLDOWN` si el jugador tiene metadata `fastPearl` y la elimina; `FakePearl` bloquea teletransporte y, con `ACTIVATE_ENDERPEARL_TIMER` y cooldown activo, cancela y reactiva el timer en `Tasks.sync`; `SecondChance` solo consume si el timer de enderpearl está activo.
- `WebGun`: solo rellena bloques AIR en el cuadrado del radio (`floor/ceil`), coloca `WEB` y al expirar ejecuta limpieza síncrona; si el evento de proyectil se cancela, limpia metadata y no construye telarañas.
- `Scrambler`/`Switcher`: metadata `scrambler`/`switcher` en jugador y proyectil; daño cancelado siempre; `Scrambler` con `LOWEST` sin `ignoreCancelled`; baraja hotbar de 9 slots con `airItem` para nulos; `Switcher` cambia posiciones e intercambia solo si distancia/claim/pvp/sotw/facción lo permiten; refund con `handleAbilityRefund` en safezone/pvpprot/sotw; mensajes de teammates/aliados.
- `AntiTrapStar`: cache `target -> damager` con expiración `HIT_CACHE*s`; uso fallido no cancela; al expirar cooldown `Tasks.sync` teletransporta al jugador a la ubicación del objetivo y avisa; `TARGET_ACTIVATED` usa el nombre del objetivo (rareza legado).
- `AntiRedstone`, `ExoticBone`, `StarvationFlesh`: `hits = HITS - 1`; tabla Guava `damager,target -> restantes`; el golpe final activa, elimina entrada y devuelve `true`; `AntiRedstone`/`ExoticBone` bloquean bloques/clickables con mensajes síncronos o diferidos; `StarvationFlesh` consulta `PvpPotions.hasActivePvpClass(target)` cuando `CLASSES=false`, fija hambre y avisa a ambos.
- `LuckyIngot` usa `ThreadLocalRandom.nextInt() > percentage` (puede ser negativo, preservando el sesgo); efectos positivos/negativos desde config.
- `PocketBard` aplica efectos a miembros de facción en el mismo mundo dentro de distancia (distancia al cuadrado) y cuenta compañeros; sin facción solo a sí mismo. `PocketBardAbility` aplica a `member != player` con identidad de jugador.
- `Rage` cuenta golpes recibidos (target del evento); `Combo` cuenta golpes propios (damager); ambos aplican duración `min(maximum*20, base + perHit * hits * 20)` al expirar y no limpian el mapa hasta `disable`.
- `RageBrick`/`TankIngot`: filtran staff/vanish, safezone, pvp protection, misma facción y aliados; extienden duración por enemigo elegible hasta el máximo.
- `Rocket`: vector `(x,y,z)` tras multiplicar la mirada por `MULTIPLY`; cancela solo el primer daño de caída tras el impulso.
- `GuardianAngel`: cura al máximo y cancela cooldown al recibir daño con vida `<= HEALTH` (el daño no se cancela); umbral se muestra como `health / 2.0`.
- `Invisibility`: efecto `INVISIBILITY` con duración `DURATION*20` y amplificador 1; oculta armadura; al mostrarse por daño/quit/muerte/expiración llama al restorer (forzado) y `updateArmor(false)`; expiración detecta id NMS 14; reconexión re-oculta si estaba offline.
- `Decoy`: `DURATION*20` se pasa como delay de cooldown (rareza legado 1200s); oculta armadura; al mostrarse no usa restorer; daño cancela cooldown y avisa; quit/join/death limpian y re-ocultan.
- `LoggerBait`: spawn skeleton o villager según `COMBAT_LOGGER_TYPE`, profesión configurada, nombre `COMBAT_LOGGER_NAME_FORMAT`, metadata `loggerBait`, `SLOW` duración `Integer.MAX_VALUE` amplificador 128, oculta al jugador con `InvisibilityAbility.hidePlayer` por `DURATION*20`; `disable` elimina entidades rastreadas; muerte elimina del set.
- `PrePearl`: guarda ubicación (clone), `playEffect(EXPLOSION_HUGE, 1, 32)`, cooldown `TELEPORT_AFTER` con teleport síncrono; quit cancela cooldown.

Clases PvP:

- `PvpClassManagerService` construye primero `PotionEffectRestorer` y luego las clases en orden fijo Archer, Bard, Miner, Rogue, Mage, Bomber (solo si su flag `ENABLED` está activo). `start()` registra restorer, listeners de clases en ese orden, ejecuta limpieza/chequeo online, registra el manager y enlaza eventos de facción; `stop()` desregistra en orden inverso y deshabilita.
- `addPotionEffect`: sin efecto → `nms.addPotionEffect`; con efecto → comparar amplificador y duración (`PotionEffectDecision.shouldApply`): amplificador menor rechaza, amplificador igual y duración menor rechaza, igual o mejor añade.
- `onPvpClassEquip`: crea `BardPower`/`MagePower` antes de consultar facción y límite; si límite alcanzado cancela evento y avisa sin retirar el poder recién creado. Sin facción no incrementa límite. `onPvpClassUnequip` elimina poderes y decrementa con `getOrDefault(id, 1) - 1`; sin facción no decrementa.
- Límite de facción: `null` o `-1` sin límite; `getOrDefault(factionId, -1) >= limit`; disband solo afecta `PlayerFaction`; join facción desactiva si límite y avisa; leave ignora `DISBAND` y jugador nulo.
- Leche (`PlayerItemConsumeEvent`, ignoreCancelled): `Tasks.sync` reaplica efectos pasivos y, para Miner, bonos por diamantes.
- `onPlayerJoin`: elimina efectos con duración `>= 12000`, guarda snapshot de efectos y, si `hasPlayedBefore()`, revisa equipamiento de todas las clases. `onPlayerQuit`: elimina cache del restorer, conserva el warmup activo igual que el legado (el wrapper `PvpClassWarmupTimer.isActive(Player)` nunca consultaba la tabla de warmups), desactiva la clase activa y limpia delays de mensajes de Bard.
- `checkEquipmentChange`: armadura completa e inactivo → si `warmup <= 0` activa directo; si `warmup > 0` activa timer de warmup y avisa; armadura incompleta → si warmup activo cancela y avisa; si clase activa desactiva y avisa. `activateClass` exige jugador online, armadura completa y evento no cancelado; aplica efectos vía `NmsUtils` y bonos de Miner; `deactivateClass(disable=false)` quita del set, elimina efectos infinitos (y bonos Miner) y dispara `PvpClassUnequipEvent`.
- `PotionEffectRestorer`: cache de 23 posiciones indexada por `potionEffectType.getId() - 1`; snapshot en constructor con jugadores online; `INFINITE_DURATION=12000`; cola de restauración guarda efecto actual si (`toAddAmp == currentAmp && diff < 5`) no se cumple y (`currentDuration < 12000 && toAddAmp <= currentAmp`) no se cumple; corrige duración restando `abs(now - timestamp)/50` ticks; restaura en `Tasks.sync` al expirar; `removePlayerEffect` quita o restaura según restorer; eventos `add/expire/remove` con `ignoreCancelled=true`; snapshot y cache se actualizan también en `remove` síncrono.
- `Archer`: clickables `CLICKABLE_POTION_EFFECTS` (clave de cooldown = material), tag con flecha metadata `arrowForce` (FixedMetadataValue con fuerza float, lectura 0 si ausente), configuración `CAN_TAG_OTHER_ARCHERS`, `REQUIRE_FULL_FORCE` (<0.5 rechaza), `DURATION`, multiplicador de daño; respawn cancela tag; `EntityShootBowEvent` guarda fuerza; mensajes y `updateTabRelations`.
- `Bard`: energía `BardPower` (currentTimeMillis, tope `MAX_ENERGY`, `withdrawPower`), clickables/holdables desde config, `combatTag` en clickable o enemigo, teclas de cooldown `BARD_BUFF`, feedback de energía/cooldown, holdable task síncrona cada 20 ticks (delay 0), mensajes diferidos 4s, `canBard` (staff/vanish, pvp timer, safezone, sotw), aplicar a facción/compañeros/enemigos/self, `MESSAGE_*`, scoreboard energía/cooldown y `onPlayerItemHeld`.
- `Mage`: energía `MagePower`, `MAGE_BUFF`, clickables `CLICKABLE_ITEMS`, `APPLY_TO_HIMSELF`, filtros staff/safezone/pvpprot/aliados/compañeros, `COMBAT_TAG_ON_CLICKABLE_ITEM`, mensajes y scoreboard.
- `Miner`: bonos `POTION_EFFECT_REWARDS` (nombre, diamantes, efectos), `getDiamondData(amount)` devuelve todos los `<= amount`; display `Builder` si `KITMAP_MODE_ENABLED`; `/minereffects` usa `MINER_EFFECT_COMMAND` y ordena por diamantes; `BlockBreakEvent` de `DIAMOND_ORE` en survival con estadística +1 aplica efectos del escalón exacto y difunde `MINER_CLASS.EFFECT_REWARD`; scoreboard muestra contador de diamantes si no kitmap.
- `Rogue`: clickables con cooldown por material, craft de armadura `CHAINMAIL_*` fuerza `ItemUtils.updateInventory` (sync); backstab con `GOLD_SWORD` (config), ángulo `<1.4`, daño `DAMAGE*2`, `DamageModifier.ARMOR=0`, sonido, consume item, cooldown `BACKSTAB`, efectos configurados vía NMS directo.
- `Bomber`: `BomberTntGun` (`TNT_GUN`), `isTntGun` por tipo/durabilidad, `canShootTnt` filtra staff/pvpprot/safezone/sotw, spawn `TNTPrimed` con fuse/velocity/`BOMBER_TNT`, combat tag opcional, cooldown `BOMBER_TNT_GUN`, daño de TNT marca metadata al jugador, `PlayerVelocityEvent` normaliza y aplica `min(pow(y + kbYMultiplier, 1.2), kbMaxY)` cancelando el evento.
- Scoreboard de clase: activo añade `ChatColor.BLUE`, placeholder activo y display name (Builder si kitmap para Miner) más líneas específicas; warmup añade línea azul y placeholder/entrada del timer de warmup.

Comandos:

- `/ability` (`lazarus.ability`, alias `abilities`): permiso comprobado antes de argumentos; valida jugador online, inventario no lleno, tipo por nombre case-insensitive, habilitado, cantidad entera con `Math.abs`; cantidad solo con exactamente 3 argumentos (extra ignorado); item clonado con `setAmount`; mensajes de idioma exactos; tab completions de habilidades habilitadas en mayúsculas.
- `/abilitytimer` (`lazarus.abilitytimer`, alias `abilitiestimer`): permiso, jugador, tipo, habilitado, duración con `parseSeconds`; cancela timer existente, activa si duración >0 con mensaje de expiración; mensajes al emisor y al objetivo (el mensaje al objetivo se omite si el texto de idioma está vacío); tab completions equivalentes.

## Integración requerida

Aplicada en `e6e9b49d` (con el ajuste de compatibilidad `fe8a19c6`); se conserva como referencia exacta. La rama original no cableaba `modules/pvp` en `Lazarus` ni borraba el legado.

### 1. Modelos congelados y borrados

Quedan congelados en `abilities/` y `classes/`:

- `abilities/AbilityType.java`: mantener enum, hacer `displayName` no final y añadir `public void setDisplayName(String displayName)`.
- `abilities/AbilityItem.java`: reemplazar la clase abstracta por wrapper concreto sobre el `AbilityItem` del módulo:

```java
package me.qiooip.lazarus.abilities;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class AbilityItem {

    private final me.qiooip.lazarus.modules.pvp.abilities.AbilityItem delegate;

    public AbilityItem(me.qiooip.lazarus.modules.pvp.abilities.AbilityItem delegate) {
        this.delegate = delegate;
        AbilityType legacy = AbilityType.valueOf(delegate.getType().name());
        legacy.setDisplayName(delegate.getType().getDisplayName());
    }

    public AbilityType getType() { return AbilityType.valueOf(this.delegate.getType().name()); }
    public String getConfigSection() { return this.delegate.getConfigSection(); }
    public String getDisplayName() { return this.delegate.getDisplayName(); }
    public int getCooldown() { return this.delegate.getCooldown(); }
    public boolean isEnabled() { return this.delegate.isEnabled(); }
    public ItemStack getItem() { return this.delegate.getItem(); }
    public boolean isRemoveOneItem() { return this.delegate.isRemoveOneItem(); }
    public boolean isProjectileAbility() { return this.delegate.isProjectileAbility(); }
    public List<String> getActivationMessage() { return this.delegate.getActivationMessage(); }
    public void sendActivationMessage(Player player) { this.delegate.sendActivationMessage(player); }
    public void removeOneItem(Player player) { this.delegate.removeOneItem(player); }
    public void handleAbilityRefund(Player player, String message) {
        this.delegate.handleAbilityRefund(player, message);
    }
    public me.qiooip.lazarus.modules.pvp.abilities.AbilityItem delegate() { return this.delegate; }
}
```

- `abilities/event/AbilityActivatedEvent.java` y `ProjectileAbilityActivatedEvent.java`: se conservan sin cambios (usan el `AbilityItem` congelado).
- `classes/manager/PvpClassType.java`: enum congelado sin cambios.
- `classes/manager/PvpClass.java`: reemplazar la clase abstracta por wrapper concreto sobre `modules.pvp.classes.PvpClass`:

```java
package me.qiooip.lazarus.classes.manager;

import me.qiooip.lazarus.compat.lazarus.LegacyPvpScoreboard;
import me.qiooip.lazarus.scoreboard.PlayerScoreboard;
import org.bukkit.entity.Player;

import java.util.UUID;

public class PvpClass {

    private final me.qiooip.lazarus.modules.pvp.classes.PvpClass delegate;

    public PvpClass(me.qiooip.lazarus.modules.pvp.classes.PvpClass delegate) {
        this.delegate = delegate;
    }

    public String getName() { return this.delegate.getName(); }
    public String getDisplayName() { return this.delegate.getDisplayName(); }
    public boolean isActive(Player player) { return this.delegate.isActive(player); }
    public void activateClass(UUID uuid) { this.delegate.activateClass(uuid); }
    public void checkEquipmentChange(Player player) { this.delegate.checkEquipmentChange(player); }
    public void applyScoreboardLines(Player player, PlayerScoreboard scoreboard) {
        this.delegate.applyScoreboardLines(player, new LegacyPvpScoreboard(scoreboard));
    }
    public void applyActiveScoreboardLines(Player player, PlayerScoreboard scoreboard) {
        this.delegate.applyActiveScoreboardLines(player, new LegacyPvpScoreboard(scoreboard));
    }
    public me.qiooip.lazarus.modules.pvp.classes.PvpClass delegate() { return this.delegate; }
}
```

- `classes/event/PvpClassEquipEvent.java` y `PvpClassUnequipEvent.java`: se conservan sin cambios (usan `PvpClass` congelado).

Borrados exactos tras actualizar consumidores:

```bash
rm -r src/main/java/me/qiooip/lazarus/abilities/commands \
      src/main/java/me/qiooip/lazarus/abilities/reflection \
      src/main/java/me/qiooip/lazarus/abilities/type \
      src/main/java/me/qiooip/lazarus/abilities/utils \
      src/main/java/me/qiooip/lazarus/classes/items \
      src/main/java/me/qiooip/lazarus/classes/utils
rm src/main/java/me/qiooip/lazarus/abilities/AbilitiesManager.java \
   src/main/java/me/qiooip/lazarus/classes/manager/PvpClassManager.java \
   src/main/java/me/qiooip/lazarus/classes/Archer.java \
   src/main/java/me/qiooip/lazarus/classes/Bard.java \
   src/main/java/me/qiooip/lazarus/classes/Bomber.java \
   src/main/java/me/qiooip/lazarus/classes/Mage.java \
   src/main/java/me/qiooip/lazarus/classes/Miner.java \
   src/main/java/me/qiooip/lazarus/classes/Rogue.java
```

Antes de borrar `abilities/reflection`, mover las dos clases a `compat/lazarus` para el NMS (parche 2):

```bash
git mv src/main/java/me/qiooip/lazarus/abilities/reflection/AbilitiesReflection_1_7.java \
       src/main/java/me/qiooip/lazarus/compat/lazarus/LegacyPvpReflection_1_7.java
git mv src/main/java/me/qiooip/lazarus/abilities/reflection/AbilitiesReflection_1_8.java \
       src/main/java/me/qiooip/lazarus/compat/lazarus/LegacyPvpReflection_1_8.java
```

En ambos archivos cambiar el paquete a `me.qiooip.lazarus.compat.lazarus`, renombrar la clase a `LegacyPvpReflection_1_7`/`LegacyPvpReflection_1_8` y dejar el mismo cuerpo (imports de `ReflectionUtils`, NMS y `CraftPlayer` incluidos).

### 2. `NmsUtils_1_7.java` y `NmsUtils_1_8.java`

En `NmsUtils_1_7.java`:

```diff
-import me.qiooip.lazarus.abilities.AbilitiesManager;
-import me.qiooip.lazarus.abilities.AbilityType;
-import me.qiooip.lazarus.abilities.reflection.AbilitiesReflection_1_7;
-import me.qiooip.lazarus.abilities.type.DecoyAbility;
-import me.qiooip.lazarus.abilities.type.InvisibilityAbility;
+import me.qiooip.lazarus.compat.lazarus.LegacyPvpReflection_1_7;
```
```diff
-        Lazarus.getInstance().getPvpClassManager().getPotionEffectRestorer()
-            .removePlayerEffect(player, toRemove.getType());
+        Lazarus.getInstance().getPvpApi().removePlayerPotionEffect(player, toRemove.getType());
```
```diff
-        AbilitiesManager manager = AbilitiesManager.getInstance();
-
-        InvisibilityAbility invisibilityAbility = (InvisibilityAbility) manager.getAbilityItemByType(AbilityType.INVISIBILITY);
-        if(invisibilityAbility != null) {
-            invisibilityAbility.hidePlayers(player);
-        }
-
-        DecoyAbility decoyAbility = (DecoyAbility) manager.getAbilityItemByType(AbilityType.DECOY);
-        if(decoyAbility != null) {
-            decoyAbility.hidePlayers(player);
-        }
+        Lazarus.getInstance().getPvpApi().reapplyHiddenArmor(player);
```
```diff
-            PacketPlayOutEntityEquipment equipment = AbilitiesReflection_1_7.createEquipmentPacket(player, slot, remove);
+            PacketPlayOutEntityEquipment equipment = LegacyPvpReflection_1_7.createEquipmentPacket(player, slot, remove);
```
```diff
-            int entityId = AbilitiesReflection_1_7.getEntityId(equipmentPacket);
+            int entityId = LegacyPvpReflection_1_7.getEntityId(equipmentPacket);
...
-            AbilitiesManager manager = AbilitiesManager.getInstance();
-
-            InvisibilityAbility invisibilityAbility = (InvisibilityAbility) manager.getAbilityItemByType(AbilityType.INVISIBILITY);
-            DecoyAbility decoyAbility = (DecoyAbility) manager.getAbilityItemByType(AbilityType.DECOY);
-
-            boolean shouldCancel = (invisibilityAbility != null && invisibilityAbility.getPlayers().contains(sender.getUniqueID()))
-                || (decoyAbility != null && decoyAbility.getPlayers().contains(sender.getUniqueID()));
+            me.qiooip.lazarus.modules.pvp.api.PvpApi pvpApi = Lazarus.getInstance().getPvpApi();
+            boolean shouldCancel = pvpApi != null && (sender instanceof EntityPlayer)
+                && pvpApi.isArmorHidden((Player) sender.getBukkitEntity());
...
-                int slot = AbilitiesReflection_1_7.getSlot(equipmentPacket);
-                net.minecraft.server.v1_7_R4.ItemStack itemStack = AbilitiesReflection_1_7.getItemStack(equipmentPacket);
+                int slot = LegacyPvpReflection_1_7.getSlot(equipmentPacket);
+                net.minecraft.server.v1_7_R4.ItemStack itemStack = LegacyPvpReflection_1_7.getItemStack(equipmentPacket);
```

En `NmsUtils_1_8.java` los mismos reemplazos con `LegacyPvpReflection_1_8`, `AbilitiesReflection_1_8` y `world.a(entityId)` equivalentes:

```diff
-import me.qiooip.lazarus.abilities.AbilitiesManager;
-import me.qiooip.lazarus.abilities.AbilityType;
-import me.qiooip.lazarus.abilities.reflection.AbilitiesReflection_1_8;
-import me.qiooip.lazarus.abilities.type.DecoyAbility;
-import me.qiooip.lazarus.abilities.type.InvisibilityAbility;
+import me.qiooip.lazarus.compat.lazarus.LegacyPvpReflection_1_8;
```
```diff
-        Lazarus.getInstance().getPvpClassManager().getPotionEffectRestorer()
-            .removePlayerEffect(player, toRemove.getType());
+        Lazarus.getInstance().getPvpApi().removePlayerPotionEffect(player, toRemove.getType());
...
-        AbilitiesManager manager = AbilitiesManager.getInstance();
-        InvisibilityAbility invisibilityAbility = (InvisibilityAbility) manager.getAbilityItemByType(AbilityType.INVISIBILITY);
-        if(invisibilityAbility != null) invisibilityAbility.hidePlayers(player);
-        DecoyAbility decoyAbility = (DecoyAbility) manager.getAbilityItemByType(AbilityType.DECOY);
-        if(decoyAbility != null) decoyAbility.hidePlayers(player);
+        Lazarus.getInstance().getPvpApi().reapplyHiddenArmor(player);
...
-            PacketPlayOutEntityEquipment equipment = AbilitiesReflection_1_8.createEquipmentPacket(player, slot, remove);
+            PacketPlayOutEntityEquipment equipment = LegacyPvpReflection_1_8.createEquipmentPacket(player, slot, remove);
...
-            int entityId = AbilitiesReflection_1_8.getEntityId(equipmentPacket);
+            int entityId = LegacyPvpReflection_1_8.getEntityId(equipmentPacket);
...
-            boolean shouldCancel = ... Invisibility/Decoy ...
+            me.qiooip.lazarus.modules.pvp.api.PvpApi pvpApi = Lazarus.getInstance().getPvpApi();
+            boolean shouldCancel = pvpApi != null
+                && pvpApi.isArmorHidden((Player) sender.getBukkitEntity());
...
-                int slot = AbilitiesReflection_1_8.getSlot(equipmentPacket);
-                net.minecraft.server.v1_8_R3.ItemStack itemStack = AbilitiesReflection_1_8.getItemStack(equipmentPacket);
+                int slot = LegacyPvpReflection_1_8.getSlot(equipmentPacket);
+                net.minecraft.server.v1_8_R3.ItemStack itemStack = LegacyPvpReflection_1_8.getItemStack(equipmentPacket);
```

### 3. CombatLogger NMS (4 archivos)

En `SkeletonCombatLogger_1_7.java`, `SkeletonCombatLogger_1_8.java`, `VillagerCombatLogger_1_7.java` y `VillagerCombatLogger_1_8.java`:

```diff
-                Lazarus.getInstance().getPvpClassManager().getPotionEffectRestorer()
-                    .removePlayerEffect(player, effect.getType());
+                Lazarus.getInstance().getPvpApi().removePlayerPotionEffect(player, effect.getType());
```

### 4. Adaptadores existentes

`compat/lazarus/LegacyEnderPearlAbilities.java`:

```java
package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.enderpearl.api.EnderPearlAbilities;
import me.qiooip.lazarus.modules.enderpearl.api.EnderPearlLaunch;
import me.qiooip.lazarus.modules.enderpearl.api.EnderPearlRefund;
import me.qiooip.lazarus.modules.pvp.api.PvpApi;
import me.qiooip.lazarus.utils.item.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class LegacyEnderPearlAbilities implements EnderPearlAbilities {

    @Override
    public EnderPearlLaunch prepareLaunch(Player player, ItemStack itemInHand, int defaultCooldown) {
        PvpApi pvpApi = Lazarus.getInstance().getPvpApi();
        int cooldown = pvpApi.enderPearlCooldown(player, itemInHand, defaultCooldown);
        boolean activateTimer = pvpApi.enderPearlActivatesTimer(itemInHand);
        return new EnderPearlLaunch(cooldown, activateTimer);
    }

    @Override
    public ItemStack refundItem(Player player, EnderPearlRefund refund) {
        switch(refund) {
            case FAKE_PEARL:
                return Lazarus.getInstance().getPvpApi().refundEnderPearlAbility(player, "FAKE_PEARL");
            case FAST_PEARL:
                return Lazarus.getInstance().getPvpApi().refundEnderPearlAbility(player, "FAST_PEARL");
            default:
                return new ItemBuilder(Material.ENDER_PEARL).build();
        }
    }
}
```

`compat/lazarus/LegacyTopCommandsMinerEffects.java`:

```java
package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.pvp.api.PvpApi;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsMinerEffects;
import org.bukkit.command.CommandSender;

public final class LegacyTopCommandsMinerEffects implements TopCommandsMinerEffects {

    @Override
    public EffectInfo effectInfo() {
        PvpApi pvpApi = Lazarus.getInstance().getPvpApi();
        return new EffectInfo() {
            @Override
            public void sendEffectInfo(CommandSender sender) {
                pvpApi.sendMinerEffectInfo(sender);
            }
        };
    }
}
```

`LegacyCombatLoggerProtections.java` no requiere cambios: solo depende de `TimerManager`, `SotwHandler`, `StaffModeApi` y `ClaimManager`, que permanecen.

`LegacyPvpEvents.java` (ya nuevo en esta rama) cambia sus dos mapeos para no usar los managers borrados:

```diff
-import me.qiooip.lazarus.abilities.AbilitiesManager;
...
     private AbilityItem legacyAbility(me.qiooip.lazarus.modules.pvp.abilities.AbilityItem abilityItem) {
-        return AbilitiesManager.getInstance().getAbilityItemByType(
-            LegacyPvpTypes.abilityType(abilityItem.getType()));
+        return new AbilityItem(abilityItem);
     }

     private PvpClass legacyClass(me.qiooip.lazarus.modules.pvp.classes.PvpClass pvpClass) {
-        return Lazarus.getInstance().getPvpClassManager().getPvpClassByName(pvpClass.getName());
+        return new PvpClass(pvpClass);
     }
```

`LegacyTimersAbility` y `LegacyTimersPvpClass` no cambian: operan sobre `AbilityType` y `PvpClass` congelados.

### 5. `CommandManager.java` y `Lazarus.java`

`CommandManager.java`: retirar los dos comandos de habilidades (los registra `PvpModule.start()` con el mismo `BukkitCommandRegistrar` y `Config.DISABLED_LAZARUS_COMMANDS`):

```diff
-import me.qiooip.lazarus.abilities.commands.AbilityCommand;
-import me.qiooip.lazarus.abilities.commands.AbilityTimerCommand;
...
-        this.commands.add(new AbilityCommand());
-        this.commands.add(new AbilityTimerCommand());
```

`Lazarus.java`:

```diff
-import me.qiooip.lazarus.abilities.AbilitiesManager;
-import me.qiooip.lazarus.classes.manager.PvpClassManager;
+import me.qiooip.lazarus.modules.pvp.PvpModule;
+import me.qiooip.lazarus.modules.pvp.api.PvpApi;
...
-    private PvpClassManager pvpClassManager;
+    private PvpModule pvpModule;
...
-    private AbilitiesManager abilitiesManager;
     private ScoreboardManager scoreboardManager;
```

En `setupManagers()` antes del bloque genérico de `ManagerEnabler`:

```java
if(field.getType() == PvpModule.class) {
    this.startPvpModule();
    continue;
}
```

Método nuevo:

```java
public PvpApi getPvpApi() {
    return this.pvpModule;
}

private void startPvpModule() {
    BukkitListenerRegistrar listenerRegistrar = new BukkitListenerRegistrar(this);
    BukkitCommandRegistrar commandRegistrar = new BukkitCommandRegistrar(
        NmsUtils.getInstance().getCommandMap(), () -> Config.DISABLED_LAZARUS_COMMANDS);

    PvpModule module = new PvpModule(
        new LegacyPvpSettings(), new LegacyPvpConfigFiles(), new LegacyPvpMessages(),
        new LegacyPvpTimers(), new LegacyPvpClaims(), new LegacyPvpFactions(), new LegacyPvpNms(),
        new LegacyPvpScheduler(), new LegacyPvpMetadata(), new LegacyPvpItems(), new LegacyPvpPlayers(),
        new LegacyPvpServer(), new LegacyPvpSotw(), new LegacyPvpStaff(), new LegacyPvpScoreboards(),
        new LegacyPvpLoggerBait(), new LegacyPvpEvents(listenerRegistrar), new LegacyPvpClock(),
        new LegacyPvpRandom(), listenerRegistrar, commandRegistrar);

    for(me.qiooip.lazarus.modules.pvp.api.AbilityType type
        : me.qiooip.lazarus.modules.pvp.api.AbilityType.values()) {
        me.qiooip.lazarus.abilities.AbilityType.valueOf(type.name()).setDisplayName(type.getDisplayName());
    }

    this.pvpModule = module;
    this.core.register(module);
    this.core.start();
}
```

El campo `pvpModule` debe quedar en la posición del antiguo `pvpClassManager` (antes de `SelectionManager` y `ScoreboardManager`) para conservar el orden de arranque `pvp -> ScoreboardManager -> TabManager -> LunarClientManager`; las dependencias de `PvpModule` (timers, archivos de config, NmsUtils) ya están inicializadas en `setupDatastore()`/`onEnable()`.

En `disableManagers()`:

```diff
         this.core.stop("kits");
-        this.pvpClassManager.disable();
+        this.core.stop("pvp");
         this.core.stop("selection");
...
         this.core.stop("topcommands");
-        this.abilitiesManager.disable();
```

### 6. Consumidores y listeners

- `factions/listeners/PlayerEventListener.java`: sin cambios. Sigue escuchando los eventos congelados `AbilityActivatedEvent`/`ProjectileAbilityActivatedEvent`; `event.getAbilityItem().handleAbilityRefund(...)` se delega en el wrapper congelado.
- `scoreboard/task/ScoreboardUpdaterImpl.java`: sustituir la consulta al manager legado:

```diff
-import me.qiooip.lazarus.classes.manager.PvpClass;
+import me.qiooip.lazarus.compat.lazarus.LegacyPvpScoreboard;
+import me.qiooip.lazarus.modules.pvp.classes.PvpClass;
...
     private void applyPvpClassPlaceholders(Player player, PlayerScoreboard scoreboard) {
-        PvpClass pvpClass = this.instance.getPvpClassManager().getWarmupOrActivePvpClass(player);
+        PvpClass pvpClass = this.instance.getPvpApi().getWarmupOrActivePvpClass(player);

         if(pvpClass != null) {
-            pvpClass.applyScoreboardLines(player, scoreboard);
+            pvpClass.applyScoreboardLines(player, new LegacyPvpScoreboard(scoreboard));
         }
     }
```

- `PvpClassWarmupTimer` y `LegacyTimersPvpClass`: siguen compilando contra `PvpClass` congelado; no se usan desde el módulo (que habla directo con `TimersService.pvpClassWarmupTimer()`), pero se conservan para el resto de consumidores de timers.
- `ArchitectureTest.java`: al desaparecer las clases concretas importadas (`AbilitiesManager`, `PvpClassManager`, Archer/Bard/Bomber/Mage/Miner/Rogue), eliminar esos imports y la regla `modulesDoNotDependOnAbilitiesAndClassesLegacyConcreteImplementations`; las rutas de implementación ya quedan bloqueadas por `modulesDoNotDependOnAbilitiesAndClassesLegacyImplementation` y las 21 reglas restantes siguen permitiendo modelos congelados sin permitir implementaciones concretas. Parche exacto:

```diff
-import me.qiooip.lazarus.abilities.AbilitiesManager;
-import me.qiooip.lazarus.classes.Archer;
-import me.qiooip.lazarus.classes.Bard;
-import me.qiooip.lazarus.classes.Bomber;
-import me.qiooip.lazarus.classes.Mage;
-import me.qiooip.lazarus.classes.Miner;
-import me.qiooip.lazarus.classes.Rogue;
-import me.qiooip.lazarus.classes.manager.PvpClassManager;
...
-    @ArchTest
-    static final ArchRule modulesDoNotDependOnAbilitiesAndClassesLegacyConcreteImplementations = noClasses()
-        .that().resideInAPackage("..modules..")
-        .should().dependOnClassesThat().belongToAnyOf(
-            AbilitiesManager.class,
-            PvpClassManager.class,
-            Archer.class,
-            Bard.class,
-            Bomber.class,
-            Mage.class,
-            Miner.class,
-            Rogue.class
-        );
```

La regla `modulesDoNotDependOnAbilitiesAndClassesLegacyImplementation` se mantiene tal cual (sus nombres de paquete siguen siendo válidos aunque las carpetas se borren), por lo que los módulos no pueden volver a depender de `abilities.commands/type/reflection/utils` ni `classes.items/utils`. `AbilityType`, `AbilityItem`, eventos, `PvpClassType`, `PvpClass` y eventos de clases siguen permitidos como contrato congelado.

### Ajustes de integración aplicados

- `LegacyDisplayScoreboardPvpClass` (rama 0085/0086 paralela) se adaptó a `PvpApi` y `LegacyPvpScoreboard`, sin usar `PvpClassManager`.
- `StaffModuleTest` retiró la aserción obsoleta sobre el campo legado `abilitiesManager`.
- `FactionsPlayerListenerTest`/`TestProjectile` usan proxy para `ThrownPotion` en lugar de Mockito para evitar el `AbstractMethodError` de firmas puente sintéticas de Bukkit 1.8.8.
- `PvpClassManagerService.onPlayerQuit` no cancela warmups: reproduce el comportamiento efectivo del legado (`PvpClassWarmupTimer.isActive(Player)` heredado de `PlayerTimer` nunca consultaba la tabla de warmups). El test del módulo se ajustó y se añadió el escenario real `abilities-warmup-quit-rejoin-preserves-warmup` con dorados del legado (4 escenarios, 8 dorados).

## Verificación

- Suite completa en VPS (JDK8 + Maven 3.9.9, copia privada `/tmp/rb-abilities`): `mvn -B package` => **2821 tests, 0 fallos, 0 errores, 0 omitidos; `ArchitectureTest` 22/22**; JAR sombreado generado.
- Pruebas nuevas (114 tests): `DomainTest` (parseo de duración, formato, decisión de pociones, energía), `AbilitiesServiceTest` (carga de 27, hash/guards, activación interact/damage, cancelaciones, timers globales/habilidad, refund, flags removeOneItem, delay 1s), `AbilitiesCommandsTest` (matriz de `/ability` y `/abilitytimer`, tab completions), `AbilityBehaviorsTest` (comportamiento y rarezas de las 27 habilidades), `PvpClassManagerTest` (orden, regla `addPotionEffect`, límites de facción, leche, join/quit, warmup, scoreboard, equip/unequip, stop), `PotionEffectRestorerTest` (cache 23, 12000, diff 5, expiración/remove, condición de clase activa), `ClassBehaviorsTest` (Archer, Bard, Bomber, Mage, Miner, Rogue), `PvpModuleTest` (ciclo, orden de listeners, comandos, `PvpApi`), `CompatAdaptersTest` (settings/mensajes/fachada de facción/scoreboard/tipos).
- **Integración aplicada (`e6e9b49d` + `fe8a19c6`)**: `mvn -B package` en la VPS (`/tmp/rb-pvp-integration`): **3072/3072** pruebas verdes; `ArchitectureTest` **21/21** tras retirar la regla de implementaciones concretas borradas. JAR integrado final: `sha256 6f0c814abfa0057564d71df735807b2523e3d7086f92bc3cdf76de2dad4d234e`.
- **Escenarios integrados**: suite `abilities` con 4 escenarios x 2 servidores: **8/8 PASS** en 166,6 s (Paper 4/4 en 82,0 s; Spigot 4/4 en 84,6 s), incluido `abilities-warmup-quit-rejoin-preserves-warmup` (2 dorados nuevos generados con el JAR legado). Regresiones reales con el JAR integrado previo al ajuste `fe8a19c6` (solo afecta a la salida durante warmup): `display` 6/6 PASS en 121,9 s, `enderpearl` 4/4 PASS en 63,2 s, `topcommands` 8/8 PASS en 143,7 s, `combatlogger` 6/6 PASS en 71,9 s y `factions` 6/6 PASS en 150,9 s.
- Escenarios originales de la rama en `verification/scenarios/abilities/scenarios.js` (3 escenarios x 2 servidores = 6 trazas):
  1. `abilities-commands-timers-and-cocaine-activation`: matriz de errores de `/ability` y `/abilitytimer`, tab completions, consumo de Cocaine, `/abilitytimer` set/clear, espera de expiración global y segunda activación.
  2. `pvp-classes-armor-warmup-activation-and-miner-effects`: armadura leather por reconnect inicia warmup Archer, wait 11.5s y daño 5 con resistencia (20 -> 18.559999), retirada de armadura, reconnect sin warmup, armadura gold inicia warmup Bard y `/minereffects` por consola y jugador.
  3. `abilities-second-chance-enderpearl-cooldown-flow`: SecondChance no consume sin timer de enderpearl, consume y cancela el timer cuando está activo, estado del timer y inventario.
- Dorados generados con el JAR legado base (`Lazarus-1.4.6-baseline.jar`) bajo `flock /tmp/redbird-scenarios.lock` para `paper-1.8.8` y `spigot-1.7.10` en `verification/scenarios/abilities/golden/**`. Control legado posterior sin `--write-golden`: **6/6** (`BASELINE_EXIT=0`; paper-1.8.8 3/3 y spigot-1.7.10 3/3). Control del JAR de esta rama (`target/Lazarus.jar`, legado aún activo en la rama): **6/6** (`BRANCH_EXIT=0`; paper-1.8.8 3/3 y spigot-1.7.10 3/3).

## Límites conocidos

- La integración se aplicó en `e6e9b49d`; los escenarios originales de la rama se conservaron y se añadió el escenario de warmup/quit para cubrir la compatibilidad exacta del legado.
- El scout indicó que `onPlayerQuit` con warmup activo debe cancelar y retornar; el legado real no cancela (el wrapper `PvpClassWarmupTimer.isActive(Player)` heredado de `PlayerTimer` no consulta la tabla de warmups). La integración conserva el comportamiento efectivo del legado y lo fija con `abilities-warmup-quit-rejoin-preserves-warmup`: tras rejoin antes de expirar, la clase se activa en el vencimiento original (daño mitigado por resistencia).
- `Decoy` no marca `removeOneItem=false` en el código legado real, aunque el resumen del scout lo listaba; se conserva `true` para no cambiar el consumo. AggressivePearl sí lo marca `false` y se conserva.
- Los wrappers congelados `AbilityItem`/`PvpClass` se crean por evento; si un consumidor externo compara identidades de instancia entre eventos debe usar el delegate o actualizar el wrapper según necesidad.
- Los escenarios no pueden capturar mensajes emitidos exclusivamente durante una espera (`wait`) porque el runner toma el cursor de mensajes por paso; la activación de Archer se verifica por el daño mitigado con resistencia.
