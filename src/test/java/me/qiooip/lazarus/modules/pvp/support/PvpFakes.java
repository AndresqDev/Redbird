package me.qiooip.lazarus.modules.pvp.support;

import me.qiooip.lazarus.modules.pvp.abilities.AbilityItem;
import me.qiooip.lazarus.modules.pvp.api.AbilityType;
import me.qiooip.lazarus.modules.pvp.api.PvpClaims;
import me.qiooip.lazarus.modules.pvp.api.PvpClock;
import me.qiooip.lazarus.modules.pvp.api.PvpConfigFiles;
import me.qiooip.lazarus.modules.pvp.api.PvpEventConsumer;
import me.qiooip.lazarus.modules.pvp.api.PvpEvents;
import me.qiooip.lazarus.modules.pvp.api.PvpFaction;
import me.qiooip.lazarus.modules.pvp.api.PvpFactions;
import me.qiooip.lazarus.modules.pvp.api.PvpItems;
import me.qiooip.lazarus.modules.pvp.api.PvpLoggerBait;
import me.qiooip.lazarus.modules.pvp.api.PvpMessages;
import me.qiooip.lazarus.modules.pvp.api.PvpMetadata;
import me.qiooip.lazarus.modules.pvp.api.PvpNms;
import me.qiooip.lazarus.modules.pvp.api.PvpPlayers;
import me.qiooip.lazarus.modules.pvp.api.PvpRandom;
import me.qiooip.lazarus.modules.pvp.api.PvpScheduler;
import me.qiooip.lazarus.modules.pvp.api.PvpScoreboard;
import me.qiooip.lazarus.modules.pvp.api.PvpScoreboards;
import me.qiooip.lazarus.modules.pvp.api.PvpServer;
import me.qiooip.lazarus.modules.pvp.api.PvpSettings;
import me.qiooip.lazarus.modules.pvp.api.PvpSotw;
import me.qiooip.lazarus.modules.pvp.api.PvpStaff;
import me.qiooip.lazarus.modules.pvp.api.PvpTask;
import me.qiooip.lazarus.modules.pvp.api.PvpTimers;
import me.qiooip.lazarus.modules.pvp.classes.PvpClass;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PotionEffectEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class PvpFakes {

    private PvpFakes() {
    }

    public static final class Settings implements PvpSettings {
        public boolean archerActivated = true;
        public boolean bardActivated = true;
        public boolean minerActivated = true;
        public boolean rogueActivated = true;
        public boolean mageActivated = true;
        public boolean bomberActivated = true;
        public int archerWarmup = 10;
        public int bardWarmup = 10;
        public int minerWarmup = 10;
        public int rogueWarmup = 10;
        public int mageWarmup = 10;
        public int bomberWarmup = 10;
        public boolean archerTagCanTagOtherArchers = false;
        public boolean archerTagRequireFullForce = false;
        public int archerTagDuration = 10;
        public double archerTagDamageMultiplier = 1.25D;
        public int bardMaxEnergy = 120000;
        public boolean bardCombatTagOnClickableItem = true;
        public Material rogueBackstabItem = Material.GOLD_SWORD;
        public int rogueBackstabDamage = 3;
        public int rogueBackstabCooldown = 10;
        public boolean rogueBackstabEffectsEnabled = true;
        public int mageMaxEnergy = 120000;
        public boolean mageCombatTagOnClickableItem = true;
        public boolean bomberCombatTagOnTntUse = true;
        public final Map<String, Integer> factionLimits = new HashMap<>();
        public boolean enderPearlCooldownEnabled = true;
        public boolean kitmapModeEnabled = false;
        public boolean combatLoggerSkeleton = true;
        public int combatLoggerVillagerProfession = 2;
        public String combatLoggerNameFormat = "&cLogger &7<player>";
        public String pvpClassActivePlaceholder = "active";
        public String cooldownPlaceholder = "cd";
        public String bardEnergyPlaceholder = "be";
        public String mageEnergyPlaceholder = "me";
        public String minerDiamondCountPlaceholder = "md";

        @Override public boolean archerActivated() { return this.archerActivated; }
        @Override public boolean bardActivated() { return this.bardActivated; }
        @Override public boolean minerActivated() { return this.minerActivated; }
        @Override public boolean rogueActivated() { return this.rogueActivated; }
        @Override public boolean mageActivated() { return this.mageActivated; }
        @Override public boolean bomberActivated() { return this.bomberActivated; }
        @Override public int archerWarmup() { return this.archerWarmup; }
        @Override public int bardWarmup() { return this.bardWarmup; }
        @Override public int minerWarmup() { return this.minerWarmup; }
        @Override public int rogueWarmup() { return this.rogueWarmup; }
        @Override public int mageWarmup() { return this.mageWarmup; }
        @Override public int bomberWarmup() { return this.bomberWarmup; }
        @Override public boolean archerTagCanTagOtherArchers() { return this.archerTagCanTagOtherArchers; }
        @Override public boolean archerTagRequireFullForce() { return this.archerTagRequireFullForce; }
        @Override public int archerTagDuration() { return this.archerTagDuration; }
        @Override public double archerTagDamageMultiplier() { return this.archerTagDamageMultiplier; }
        @Override public int bardMaxEnergy() { return this.bardMaxEnergy; }
        @Override public boolean bardCombatTagOnClickableItem() { return this.bardCombatTagOnClickableItem; }
        @Override public Material rogueBackstabItem() { return this.rogueBackstabItem; }
        @Override public int rogueBackstabDamage() { return this.rogueBackstabDamage; }
        @Override public int rogueBackstabCooldown() { return this.rogueBackstabCooldown; }
        @Override public boolean rogueBackstabEffectsEnabled() { return this.rogueBackstabEffectsEnabled; }
        @Override public int mageMaxEnergy() { return this.mageMaxEnergy; }
        @Override public boolean mageCombatTagOnClickableItem() { return this.mageCombatTagOnClickableItem; }
        @Override public boolean bomberCombatTagOnTntUse() { return this.bomberCombatTagOnTntUse; }
        @Override public Integer factionPvpClassLimit(String name) { return this.factionLimits.get(name); }
        @Override public boolean enderPearlCooldownEnabled() { return this.enderPearlCooldownEnabled; }
        @Override public boolean kitmapModeEnabled() { return this.kitmapModeEnabled; }
        @Override public boolean combatLoggerSkeleton() { return this.combatLoggerSkeleton; }
        @Override public int combatLoggerVillagerProfession() { return this.combatLoggerVillagerProfession; }
        @Override public String combatLoggerNameFormat() { return this.combatLoggerNameFormat; }
        @Override public String pvpClassActivePlaceholder() { return this.pvpClassActivePlaceholder; }
        @Override public String cooldownPlaceholder() { return this.cooldownPlaceholder; }
        @Override public String bardEnergyPlaceholder() { return this.bardEnergyPlaceholder; }
        @Override public String mageEnergyPlaceholder() { return this.mageEnergyPlaceholder; }
        @Override public String minerDiamondCountPlaceholder() { return this.minerDiamondCountPlaceholder; }
    }

    public static final class ConfigFiles implements PvpConfigFiles {
        public final YamlConfiguration abilities = PvpResources.load("abilities.yml");
        public final YamlConfiguration classes = PvpResources.load("classes.yml");

        @Override public YamlConfiguration abilities() { return this.abilities; }
        @Override public YamlConfiguration classes() { return this.classes; }
    }

    public static final class Messages implements PvpMessages {
        private final YamlConfiguration language = PvpResources.load("language.yml");
        public final Map<String, String> overrides = new HashMap<>();

        @Override
        public String text(String path) {
            if(this.overrides.containsKey(path)) return this.overrides.get(path);
            String raw = this.language.getString(path);
            return raw == null ? "" : ChatColor.translateAlternateColorCodes('&', raw);
        }

        @Override
        public List<String> lines(String path) {
            if(this.overrides.containsKey(path)) return Collections.singletonList(this.overrides.get(path));
            List<String> result = new ArrayList<>();
            for(String line : this.language.getStringList(path)) {
                result.add(ChatColor.translateAlternateColorCodes('&', line));
            }
            return result;
        }
    }

    public static final class Items implements PvpItems {
        public final List<ItemStack> created = new ArrayList<>();
        public final Map<UUID, Integer> amounts = new HashMap<>();
        public final List<Player> removed = new ArrayList<>();
        public final List<Player> updated = new ArrayList<>();

        private ItemStack stack(Material material, short durability, String displayName, List<String> lore) {
            ItemStack stack = mock(ItemStack.class);
            ItemMeta meta = mock(ItemMeta.class);
            when(stack.getItemMeta()).thenReturn(meta);
            when(stack.hasItemMeta()).thenReturn(true);
            when(stack.getType()).thenReturn(material);
            when(stack.getDurability()).thenReturn(durability);
            when(stack.getAmount()).thenReturn(1);
            when(stack.clone()).thenAnswer(invocation ->
                this.stack(material, durability, displayName, lore));
            when(meta.getDisplayName()).thenReturn(displayName);
            when(meta.hasDisplayName()).thenReturn(displayName != null);
            List<String> safeLore = lore == null ? Collections.emptyList() : new ArrayList<>(lore);
            when(meta.getLore()).thenReturn(lore == null ? null : safeLore);
            when(meta.hasLore()).thenReturn(lore != null);
            return stack;
        }

        @Override
        public ItemStack parseItem(String materialId) {
            try {
                String[] parts = materialId.split(":");
                int id = Integer.parseInt(parts[0]);
                short durability = parts.length > 1 ? Short.parseShort(parts[1]) : 0;
                return this.stack(materialFor(id), durability, null, null);
            } catch(RuntimeException exception) {
                return null;
            }
        }

        private static Material materialFor(int id) {
            switch(id) {
                case 263: return Material.COAL;
                case 265: return Material.IRON_INGOT;
                case 266: return Material.GOLD_INGOT;
                case 280: return Material.STICK;
                case 288: return Material.FEATHER;
                case 295: return Material.SEEDS;
                case 332: return Material.SLIME_BALL;
                case 341: return Material.SLIME_BALL;
                case 344: return Material.EGG;
                case 347: return Material.GOLD_NUGGET;
                case 351: return Material.INK_SACK;
                case 352: return Material.BONE;
                case 353: return Material.SUGAR;
                case 367: return Material.ROTTEN_FLESH;
                case 368: return Material.ENDER_PEARL;
                case 370: return Material.GHAST_TEAR;
                case 371: return Material.GOLD_NUGGET;
                case 375: return Material.SPIDER_EYE;
                case 377: return Material.BLAZE_POWDER;
                case 378: return Material.MAGMA_CREAM;
                case 383: return Material.MONSTER_EGG;
                case 399: return Material.NETHER_STAR;
                case 401: return Material.FIREWORK;
                case 405: return Material.NETHER_BRICK_ITEM;
                default: return Material.STONE;
            }
        }

        @Override
        public ItemStack createItem(ItemStack base, String name, List<String> lore, boolean glow) {
            String displayName = ChatColor.translateAlternateColorCodes('&', name);
            List<String> translatedLore = new ArrayList<>();
            for(String line : lore) {
                translatedLore.add(ChatColor.translateAlternateColorCodes('&', line));
            }
            ItemStack stack = this.stack(base.getType(), base.getDurability(), displayName, translatedLore);
            this.created.add(stack);
            return stack;
        }

        @Override
        public ItemStack potionItem(int durability) {
            return this.stack(Material.POTION, (short) durability, null, null);
        }

        @Override
        public ItemStack airItem() {
            return this.stack(Material.AIR, (short) 0, null, null);
        }

        @Override
        public int getItemAmount(Player player, ItemStack item) {
            return this.amounts.getOrDefault(player.getUniqueId(), 0);
        }

        @Override
        public void removeOneItem(Player player) {
            this.removed.add(player);
        }

        @Override
        public void updateInventory(Player player) {
            this.updated.add(player);
        }
    }

    public static final class Timers implements PvpTimers {
        public final Map<UUID, Set<AbilityType>> activeAbilities = new HashMap<>();
        public final Map<String, List<String>> abilityMessages = new HashMap<>();
        public final Map<String, Integer> abilityDelays = new HashMap<>();
        public final Set<UUID> globalActive = new HashSet<>();
        public final List<UUID> globalActivations = new ArrayList<>();
        public final List<Integer> globalDelays = new ArrayList<>();
        public final Map<UUID, Map<String, Cooldown>> cooldowns = new HashMap<>();
        public final Set<UUID> enderPearlActive = new HashSet<>();
        public final List<UUID> reactivatedEnderPearls = new ArrayList<>();
        public final Set<UUID> pvpProtActive = new HashSet<>();
        public final List<UUID> combatTagActivations = new ArrayList<>();
        public final Set<UUID> archerTagActive = new HashSet<>();
        public final Map<UUID, Map<String, Warmup>> warmups = new HashMap<>();
        public final List<String> cancelledWarmups = new ArrayList<>();
        public String warmupPlaceholder = "warmup";

        public static final class Cooldown {
            public boolean active;
            public int delay;
            public String message;
            public Runnable onExpire;
        }

        public static final class Warmup {
            public int delay;
            public Consumer<UUID> onExpire;
        }

        private String abilityKey(UUID uuid, AbilityType type) {
            return uuid + ":" + type;
        }

        private Cooldown cooldown(UUID uuid, String name) {
            return this.cooldowns.computeIfAbsent(uuid, key -> new HashMap<>())
                .computeIfAbsent(name, key -> new Cooldown());
        }

        @Override
        public boolean isAbilityActive(Player player, AbilityType type) {
            Set<AbilityType> types = this.activeAbilities.get(player.getUniqueId());
            return types != null && types.contains(type);
        }

        @Override
        public String abilityDynamicTimeLeft(Player player, AbilityType type) {
            return "3s";
        }

        @Override
        public void activateAbility(Player player, AbilityType type, int delay, String message) {
            this.activeAbilities.computeIfAbsent(player.getUniqueId(), key -> new HashSet<>()).add(type);
            String key = this.abilityKey(player.getUniqueId(), type);
            this.abilityMessages.computeIfAbsent(key, k -> new ArrayList<>()).add(message);
            this.abilityDelays.put(key, delay);
        }

        @Override
        public void cancelAbility(Player player, AbilityType type) {
            Set<AbilityType> types = this.activeAbilities.get(player.getUniqueId());
            if(types != null) types.remove(type);
        }

        @Override
        public boolean isGlobalActive(Player player) {
            return this.globalActive.contains(player.getUniqueId());
        }

        @Override
        public String globalTimeLeft(Player player) {
            return "10s";
        }

        @Override
        public void activateGlobal(Player player) {
            this.globalActive.add(player.getUniqueId());
            this.globalActivations.add(player.getUniqueId());
        }

        @Override
        public void activateGlobal(Player player, int delay) {
            this.globalActive.add(player.getUniqueId());
            this.globalActivations.add(player.getUniqueId());
            this.globalDelays.add(delay);
        }

        @Override
        public void cancelGlobal(Player player) {
            this.globalActive.remove(player.getUniqueId());
        }

        @Override
        public boolean isCooldownActive(Player player, String name) {
            return this.cooldown(player.getUniqueId(), name).active;
        }

        @Override
        public String cooldownTimeLeft(Player player, String name) {
            return "5";
        }

        @Override
        public String cooldownDynamicTimeLeft(Player player, String name) {
            return "5s";
        }

        @Override
        public void activateCooldown(Player player, String name, int delay, String message, Runnable onExpire) {
            Cooldown state = this.cooldown(player.getUniqueId(), name);
            if(delay <= 0 || state.active) return;
            state.active = true;
            state.delay = delay;
            state.message = message;
            state.onExpire = onExpire;
        }

        @Override
        public void cancelCooldown(Player player, String name) {
            this.cooldown(player.getUniqueId(), name).active = false;
        }

        @Override
        public boolean isEnderPearlActive(Player player) {
            return this.enderPearlActive.contains(player.getUniqueId());
        }

        @Override
        public void activateEnderPearl(Player player) {
            this.enderPearlActive.add(player.getUniqueId());
        }

        @Override
        public void reactivateEnderPearl(Player player) {
            this.enderPearlActive.remove(player.getUniqueId());
            this.reactivatedEnderPearls.add(player.getUniqueId());
            this.enderPearlActive.add(player.getUniqueId());
        }

        @Override
        public void cancelEnderPearl(Player player) {
            this.enderPearlActive.remove(player.getUniqueId());
        }

        @Override
        public boolean isPvpProtActive(Player player) {
            return this.pvpProtActive.contains(player.getUniqueId());
        }

        @Override
        public void activateCombatTag(UUID uuid) {
            this.combatTagActivations.add(uuid);
        }

        @Override
        public boolean isArcherTagActive(Player player) {
            return this.archerTagActive.contains(player.getUniqueId());
        }

        @Override
        public void activateArcherTag(UUID uuid) {
            this.archerTagActive.add(uuid);
        }

        @Override
        public void cancelArcherTag(Player player) {
            this.archerTagActive.remove(player.getUniqueId());
        }

        @Override
        public boolean isWarmupActive(Player player, String className) {
            Map<String, Warmup> map = this.warmups.get(player.getUniqueId());
            return map != null && map.containsKey(className);
        }

        @Override
        public String warmupTimeLeft(Player player, String className) {
            return "4";
        }

        @Override
        public String warmupScoreboardEntry(Player player, String className) {
            return "4s";
        }

        @Override
        public String warmupPlaceholder() {
            return this.warmupPlaceholder;
        }

        @Override
        public void activateWarmup(Player player, int delay, String className, Consumer<UUID> onExpire) {
            Map<String, Warmup> map = this.warmups.computeIfAbsent(player.getUniqueId(), key -> new HashMap<>());
            if(delay <= 0 || map.containsKey(className)) return;
            Warmup warmup = new Warmup();
            warmup.delay = delay;
            warmup.onExpire = onExpire;
            map.put(className, warmup);
        }

        @Override
        public void cancelWarmup(Player player, String className) {
            Map<String, Warmup> map = this.warmups.get(player.getUniqueId());
            if(map == null || !map.containsKey(className)) return;
            map.remove(className);
            this.cancelledWarmups.add(player.getName() + ":" + className);
        }

        public Cooldown cooldownState(Player player, String name) {
            return this.cooldown(player.getUniqueId(), name);
        }

        public void expireCooldown(Player player, String name) {
            Cooldown state = this.cooldown(player.getUniqueId(), name);
            state.active = false;
            if(state.onExpire != null) state.onExpire.run();
        }

        public void expireWarmup(Player player, String className) {
            Map<String, Warmup> map = this.warmups.get(player.getUniqueId());
            Warmup warmup = map == null ? null : map.remove(className);
            if(warmup != null && warmup.onExpire != null) warmup.onExpire.accept(player.getUniqueId());
        }
    }

    public static final class Claims implements PvpClaims {
        public final Set<UUID> safezones = new HashSet<>();
        public final List<Location> safezoneLocations = new ArrayList<>();

        @Override
        public boolean isSafezone(Player player) {
            return this.safezones.contains(player.getUniqueId());
        }

        @Override
        public boolean isSafezone(Location location) {
            return this.safezoneLocations.contains(location);
        }
    }

    public static final class Faction implements PvpFaction {
        public final UUID id;
        public final List<Player> online = new ArrayList<>();
        public final Set<UUID> allied = new HashSet<>();

        public Faction(UUID id) {
            this.id = id;
        }

        @Override public UUID id() { return this.id; }
        @Override public Collection<? extends Player> onlinePlayers() { return this.online; }
        @Override public boolean isAlly(PvpFaction other) { return other != null && this.allied.contains(other.id()); }

        @Override
        public boolean equals(Object other) {
            return other instanceof PvpFaction && this.id.equals(((PvpFaction) other).id());
        }

        @Override
        public int hashCode() {
            return this.id.hashCode();
        }
    }

    public static final class Factions implements PvpFactions {
        public final Map<UUID, Faction> byPlayer = new HashMap<>();
        public final Map<UUID, Faction> byId = new HashMap<>();

        @Override
        public PvpFaction playerFaction(Player player) {
            return player == null ? null : this.byPlayer.get(player.getUniqueId());
        }

        @Override
        public PvpFaction playerFaction(UUID uuid) {
            return uuid == null ? null : this.byPlayer.get(uuid);
        }

        public Faction create(UUID id) {
            Faction faction = new Faction(id);
            this.byId.put(id, faction);
            return faction;
        }

        public void assign(Player player, Faction faction) {
            this.byPlayer.put(player.getUniqueId(), faction);
        }
    }

    public static final class Nms implements PvpNms {
        public final List<AddedEffect> added = new ArrayList<>();
        public final List<Player> removedInfinite = new ArrayList<>();
        public final List<String> armorUpdates = new ArrayList<>();
        public final Map<UUID, Map<PotionEffectType, PotionEffect>> current = new HashMap<>();
        public final Set<Material> exotic = new HashSet<>();

        public static final class AddedEffect {
            public final Player player;
            public final PotionEffect effect;

            public AddedEffect(Player player, PotionEffect effect) {
                this.player = player;
                this.effect = effect;
            }
        }

        @Override
        public void addPotionEffect(Player player, PotionEffect effect) {
            this.added.add(new AddedEffect(player, effect));
        }

        @Override
        public PotionEffect getPotionEffect(Player player, PotionEffectType type) {
            Map<PotionEffectType, PotionEffect> map = this.current.get(player.getUniqueId());
            return map == null ? null : map.get(type);
        }

        @Override
        public void removeInfinitePotionEffect(Player player, PotionEffect effect) {
            this.removedInfinite.add(player);
        }

        @Override
        public void updateArmor(Player player, boolean remove) {
            this.armorUpdates.add(player.getName() + ":" + remove);
        }

        @Override
        public void updateArmorFor(Player viewer, Player target, boolean remove) {
            this.armorUpdates.add(viewer.getName() + "->" + target.getName() + ":" + remove);
        }

        @Override
        public Set<Material> exoticBoneClickables() {
            return this.exotic;
        }
    }

    public static final class Scheduler implements PvpScheduler {
        public final List<Runnable> syncTasks = new ArrayList<>();
        public final List<Timer> timers = new ArrayList<>();

        public static final class Timer {
            public final Runnable runnable;
            public final long delay;
            public final long period;
            public boolean cancelled;

            private Timer(Runnable runnable, long delay, long period) {
                this.runnable = runnable;
                this.delay = delay;
                this.period = period;
            }
        }

        @Override
        public void sync(Runnable task) {
            this.syncTasks.add(task);
        }

        @Override
        public PvpTask runSyncTimer(Runnable task, long delay, long period) {
            Timer timer = new Timer(task, delay, period);
            this.timers.add(timer);
            return () -> timer.cancelled = true;
        }

        public void runSyncTasks() {
            List<Runnable> tasks = new ArrayList<>(this.syncTasks);
            this.syncTasks.clear();
            for(Runnable task : tasks) task.run();
        }

        public void runTimers() {
            for(Timer timer : this.timers) {
                if(!timer.cancelled) timer.runnable.run();
            }
        }
    }

    public static final class Metadata implements PvpMetadata {
        public final Map<Entity, Map<String, Object>> values = new HashMap<>();

        @Override
        public void setTrue(Entity entity, String key) {
            this.values.computeIfAbsent(entity, k -> new HashMap<>()).put(key, Boolean.TRUE);
        }

        @Override
        public boolean has(Entity entity, String key) {
            Map<String, Object> map = this.values.get(entity);
            return map != null && map.containsKey(key);
        }

        @Override
        public void remove(Entity entity, String key) {
            Map<String, Object> map = this.values.get(entity);
            if(map != null) map.remove(key);
        }

        @Override
        public void setFloat(Entity entity, String key, float value) {
            this.values.computeIfAbsent(entity, k -> new HashMap<>()).put(key, value);
        }

        @Override
        public float getFloat(Entity entity, String key) {
            Map<String, Object> map = this.values.get(entity);
            Object value = map == null ? null : map.get(key);
            return value instanceof Number ? ((Number) value).floatValue() : 0F;
        }
    }

    public static final class Players implements PvpPlayers {
        public org.bukkit.World world;
        public final Map<UUID, Player> byId = new HashMap<>();
        public final Map<String, Player> byName = new HashMap<>();
        public final List<Entity> entities = new ArrayList<>();

        public void add(Player player) {
            this.byId.put(player.getUniqueId(), player);
            this.byName.put(player.getName(), player);
        }

        @Override public Player getPlayer(UUID uuid) { return this.byId.get(uuid); }
        @Override public Player getPlayer(String name) { return this.byName.get(name); }
        @Override public Collection<? extends Player> onlinePlayers() { return this.byId.values(); }
        @Override public void forEachEntity(Consumer<Entity> consumer) { this.entities.forEach(consumer); }
        @Override public double getHealth(Player player) { return PvpTestSupport.state(player).health; }
        @Override public double getMaxHealth(Player player) { return PvpTestSupport.state(player).maxHealth; }
        @Override public void setHealth(Player player, double health) {
            PvpTestSupport.state(player).health = health;
        }
    }

    public static final class Server implements PvpServer {
        public final List<String> logs = new ArrayList<>();
        public final List<String> broadcasts = new ArrayList<>();

        @Override public void log(String message) { this.logs.add(message); }
        @Override public void broadcast(String message) { this.broadcasts.add(message); }
    }

    public static final class Sotw implements PvpSotw {
        public final Set<UUID> protectedPlayers = new HashSet<>();

        @Override
        public boolean isUnderSotwProtection(Player player) {
            return this.protectedPlayers.contains(player.getUniqueId());
        }
    }

    public static final class Staff implements PvpStaff {
        public final Set<UUID> staff = new HashSet<>();

        @Override
        public boolean isInStaffModeOrVanished(Player player) {
            return this.staff.contains(player.getUniqueId());
        }
    }

    public static final class Scoreboards implements PvpScoreboards {
        public final List<String> updates = new ArrayList<>();

        @Override
        public void updateTabRelations(Player player, boolean lunarOnly) {
            this.updates.add(player.getName() + ":" + lunarOnly);
        }
    }

    public static final class Scoreboard implements PvpScoreboard {
        public final List<ChatColor> lines = new ArrayList<>();
        public final List<Entry> entries = new ArrayList<>();

        public static final class Entry {
            public final String placeholder;
            public final String value;

            public Entry(String placeholder, String value) {
                this.placeholder = placeholder;
                this.value = value;
            }
        }

        @Override public void addLine(ChatColor color) { this.lines.add(color); }
        @Override public void add(String placeholder, String value) { this.entries.add(new Entry(placeholder, value)); }
    }

    public static final class LoggerBait implements PvpLoggerBait {
        public LivingEntity entity;
        public int calls;
        public String playerName;
        public boolean skeleton;
        public int profession;
        public String nameFormat;

        @Override
        public LivingEntity spawn(Location location, String playerName, boolean skeleton,
                                  int villagerProfession, String nameFormat) {
            this.calls++;
            this.playerName = playerName;
            this.skeleton = skeleton;
            this.profession = villagerProfession;
            this.nameFormat = nameFormat;
            if(this.entity == null) {
                this.entity = mock(LivingEntity.class);
                when(this.entity.getEntityId()).thenReturn(77);
            }
            return this.entity;
        }
    }

    public static final class Events implements PvpEvents {
        public boolean cancelAbility;
        public boolean cancelProjectile;
        public boolean cancelClassEquip;
        public final List<FiredAbility> abilities = new ArrayList<>();
        public final List<FiredAbility> projectiles = new ArrayList<>();
        public final List<FiredClass> equips = new ArrayList<>();
        public final List<FiredClass> unequips = new ArrayList<>();
        public PvpEventConsumer consumer;
        public int bindCalls;
        public int unbindCalls;
        public PotionEffect nextPotionEffect;

        public static final class FiredAbility {
            public final Player player;
            public final AbilityItem ability;
            public final boolean projectile;

            public FiredAbility(Player player, AbilityItem ability, boolean projectile) {
                this.player = player;
                this.ability = ability;
                this.projectile = projectile;
            }
        }

        public static final class FiredClass {
            public final Player player;
            public final PvpClass pvpClass;

            public FiredClass(Player player, PvpClass pvpClass) {
                this.player = player;
                this.pvpClass = pvpClass;
            }
        }

        @Override
        public boolean fireAbilityActivated(Player player, Location location, AbilityItem abilityItem,
                                            boolean projectileAbility) {
            this.abilities.add(new FiredAbility(player, abilityItem, projectileAbility));
            return this.cancelAbility;
        }

        @Override
        public boolean fireProjectileAbilityActivated(Player player, Location location, AbilityItem abilityItem) {
            this.projectiles.add(new FiredAbility(player, abilityItem, true));
            return this.cancelProjectile;
        }

        @Override
        public boolean firePvpClassEquip(Player player, PvpClass pvpClass) {
            this.equips.add(new FiredClass(player, pvpClass));
            return this.cancelClassEquip;
        }

        @Override
        public void firePvpClassUnequip(Player player, PvpClass pvpClass) {
            this.unequips.add(new FiredClass(player, pvpClass));
        }

        @Override
        public PotionEffect getPotionEffect(PotionEffectEvent event) {
            return this.nextPotionEffect;
        }

        @Override
        public void bindFactionEvents(PvpEventConsumer consumer) {
            this.consumer = consumer;
            this.bindCalls++;
        }

        @Override
        public void unbindFactionEvents() {
            this.consumer = null;
            this.unbindCalls++;
        }

        public void factionDisband(UUID id, boolean playerFaction) {
            this.consumer.onFactionDisband(id, playerFaction);
        }

        public void joinFaction(Player player, PvpFaction faction) {
            this.consumer.onPlayerJoinFaction(player, faction);
        }

        public void leaveFaction(Player player, PvpFaction faction, boolean disband) {
            this.consumer.onPlayerLeaveFaction(player, faction, disband);
        }
    }

    public static final class Clock implements PvpClock {
        public long now = 1_000_000L;

        @Override
        public long currentTimeMillis() {
            return this.now;
        }

        public void advance(long millis) {
            this.now += millis;
        }
    }

    public static final class Random implements PvpRandom {
        public final Deque<Integer> values = new ArrayDeque<>();
        public int value;

        @Override
        public int nextInt() {
            return this.values.isEmpty() ? this.value : this.values.removeFirst();
        }
    }

    public static final class ListenerRegistry implements ListenerRegistrar {
        public final List<Listener> registered = new ArrayList<>();
        public final List<Listener> unregistered = new ArrayList<>();

        @Override
        public void register(Listener listener) {
            this.registered.add(listener);
        }

        @Override
        public void unregister(Listener listener) {
            this.unregistered.add(listener);
        }
    }

    public static final class CommandRegistry implements CommandRegistrar {
        public final List<Registration> registrations = new ArrayList<>();

        public static final class Registration {
            public final String name;
            public final List<String> aliases;
            public final CommandHandler handler;

            private Registration(String name, List<String> aliases, CommandHandler handler) {
                this.name = name;
                this.aliases = aliases;
                this.handler = handler;
            }
        }

        @Override
        public void register(String name, List<String> aliases, CommandHandler handler) {
            this.registrations.add(new Registration(name, new ArrayList<>(aliases), handler));
        }
    }
}
