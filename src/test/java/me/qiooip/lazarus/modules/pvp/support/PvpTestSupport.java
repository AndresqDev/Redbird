package me.qiooip.lazarus.modules.pvp.support;

import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Statistic;
import org.bukkit.World;
import org.bukkit.World.Environment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class PvpTestSupport {

    private static final Map<Player, State> STATES = new IdentityHashMap<>();

    private PvpTestSupport() {
    }

    public static final class State {
        public final UUID uuid = UUID.randomUUID();
        public String name;
        public World world;
        public Location location;
        public PlayerInventory inventory;
        public GameMode gameMode = GameMode.SURVIVAL;
        public double health = 20.0D;
        public double maxHealth = 20.0D;
        public int foodLevel = 20;
        public ItemStack itemInHand;
        public final List<String> messages = new ArrayList<>();
        public final List<Location> teleports = new ArrayList<>();
        public final List<String> damageCalls = new ArrayList<>();
        public final List<Entity> nearby = new ArrayList<>();
        public final Map<PotionEffectType, PotionEffect> potionEffects = new HashMap<>();
        public final List<PotionEffectType> removedPotionEffects = new ArrayList<>();
        public final Map<String, Integer> statistics = new HashMap<>();
        public final List<Vector> velocities = new ArrayList<>();
        public final List<String> sounds = new ArrayList<>();
        public boolean playedBefore;
        public int updateInventoryCalls;
        public int entityId = 100;
    }

    public static State state(Player player) {
        State state = STATES.get(player);
        if(state == null) throw new IllegalArgumentException("not a test player");
        return state;
    }

    public static World world(String name) {
        World world = mock(World.class);
        when(world.getName()).thenReturn(name);
        when(world.getEnvironment()).thenReturn(Environment.NORMAL);
        when(world.getEntities()).thenReturn(Collections.emptyList());
        return world;
    }

    public static Player player(PvpFakes.Players players, String name) {
        World world;
        if(players != null) {
            if(players.world == null) players.world = world("world");
            world = players.world;
        } else {
            world = world("world");
        }
        State state = new State();
        state.name = name;
        state.world = world;
        state.location = new Location(world, 0, 64, 0);
        PlayerInventory inventory = mock(PlayerInventory.class);
        when(inventory.getArmorContents()).thenReturn(new ItemStack[] { null, null, null, null });
        when(inventory.getContents()).thenReturn(new ItemStack[36]);
        when(inventory.getItem(0)).thenReturn(null);
        when(inventory.firstEmpty()).thenReturn(0);
        state.inventory = inventory;

        Player player = mock(Player.class);
        STATES.put(player, state);
        when(player.getUniqueId()).thenReturn(state.uuid);
        when(player.getName()).thenReturn(name);
        when(player.getWorld()).thenAnswer(invocation -> state.world);
        when(player.getInventory()).thenReturn(inventory);
        when(player.getLocation()).thenAnswer(invocation -> state.location.clone());
        when(player.getEyeLocation()).thenAnswer(invocation -> state.location.clone().add(0, 1, 0));
        when(player.getGameMode()).thenAnswer(invocation -> state.gameMode);
        when(player.getFoodLevel()).thenAnswer(invocation -> state.foodLevel);
        when(player.getItemInHand()).thenAnswer(invocation -> state.itemInHand);
        when(player.getEntityId()).thenAnswer(invocation -> state.entityId);
        when(player.hasPlayedBefore()).thenAnswer(invocation -> state.playedBefore);
        when(player.getStatistic(any(org.bukkit.Statistic.class), any(Material.class)))
            .thenAnswer(invocation -> state.statistics.getOrDefault(
                invocation.getArgument(0) + ":" + invocation.getArgument(1), 0));
        when(player.getStatistic(any(org.bukkit.Statistic.class), any(org.bukkit.entity.EntityType.class)))
            .thenAnswer(invocation -> state.statistics.getOrDefault(
                invocation.getArgument(0) + ":" + invocation.getArgument(1), 0));
        when(player.getActivePotionEffects()).thenAnswer(invocation ->
            new ArrayList<>(state.potionEffects.values()));
        when(player.hasPotionEffect(any(PotionEffectType.class))).thenAnswer(invocation ->
            state.potionEffects.containsKey(invocation.getArgument(0)));
        when(player.hasMetadata(any())).thenReturn(false);
        when(player.getMetadata(any())).thenReturn(Collections.emptyList());
        when(player.getNearbyEntities(anyDouble(), anyDouble(), anyDouble()))
            .thenAnswer(invocation -> new ArrayList<>(state.nearby));
        when(player.isOnline()).thenReturn(true);
        when(player.isValid()).thenReturn(true);
        when(player.getVelocity()).thenAnswer(invocation -> state.velocities.isEmpty() ? new Vector() :
            state.velocities.get(state.velocities.size() - 1));
        doAnswer(invocation -> {
            state.health = ((Number) invocation.getArgument(0)).doubleValue();
            return null;
        }).when(player).setHealth(anyDouble());
        doAnswer(invocation -> {
            state.maxHealth = ((Number) invocation.getArgument(0)).doubleValue();
            return null;
        }).when(player).setMaxHealth(anyDouble());
        doAnswer(invocation -> {
            state.foodLevel = invocation.getArgument(0);
            return null;
        }).when(player).setFoodLevel(anyInt());
        doAnswer(invocation -> {
            state.itemInHand = invocation.getArgument(0);
            return null;
        }).when(player).setItemInHand(any());
        doAnswer(invocation -> {
            state.messages.add(invocation.getArgument(0));
            return null;
        }).when(player).sendMessage(anyString());
        doAnswer(invocation -> {
            state.messages.add(invocation.getArgument(0));
            return null;
        }).when(player).sendMessage(any(String[].class));
        doAnswer(invocation -> {
            Location target = invocation.getArgument(0);
            state.teleports.add(target);
            state.location = target.clone();
            return true;
        }).when(player).teleport(any(Location.class));
        doAnswer(invocation -> {
            state.damageCalls.add("damage:" + (invocation.getArguments().length == 0 ? "0" :
                invocation.getArgument(0)));
            return null;
        }).when(player).damage(anyDouble());
        doAnswer(invocation -> {
            state.sounds.add(String.valueOf((Object) invocation.getArgument(1)));
            return null;
        }).when(player).playSound(any(Location.class), any(org.bukkit.Sound.class), anyFloat(), anyFloat());
        doAnswer(invocation -> {
            state.velocities.add(invocation.getArgument(0));
            return null;
        }).when(player).setVelocity(any(Vector.class));
        doAnswer(invocation -> {
            state.updateInventoryCalls++;
            return null;
        }).when(player).updateInventory();
        doAnswer(invocation -> {
            PotionEffect effect = invocation.getArgument(0);
            state.potionEffects.put(effect.getType(), effect);
            return true;
        }).when(player).addPotionEffect(any(PotionEffect.class));
        doAnswer(invocation -> {
            state.removedPotionEffects.add(invocation.getArgument(0));
            state.potionEffects.remove(invocation.getArgument(0));
            return true;
        }).when(player).removePotionEffect(any(PotionEffectType.class));
        doAnswer(invocation -> {
            state.health = ((Number) invocation.getArgument(0)).doubleValue();
            return null;
        }).when(player).setHealth(anyInt());
        doAnswer(invocation -> {
            state.maxHealth = ((Number) invocation.getArgument(0)).doubleValue();
            return null;
        }).when(player).setMaxHealth(anyInt());

        if(players != null) {
            players.add(player);
        }
        return player;
    }

    public static ItemStack item(Material material) {
        return item(material, (short) 0);
    }

    public static ItemStack item(Material material, short durability) {
        ItemStack item = mock(ItemStack.class);
        ItemMeta meta = mock(ItemMeta.class);
        when(item.getType()).thenReturn(material);
        when(item.getDurability()).thenReturn(durability);
        when(item.getAmount()).thenReturn(1);
        when(item.getItemMeta()).thenReturn(meta);
        when(meta.hasDisplayName()).thenReturn(false);
        when(meta.hasLore()).thenReturn(false);
        when(item.clone()).thenReturn(item);
        return item;
    }

    public static ItemStack armor(Material material) {
        return item(material);
    }

    public static void equipFullArmor(Player player, Material helmet, Material chestplate, Material leggings,
                                      Material boots) {
        PlayerInventory inventory = state(player).inventory;
        ItemStack[] pieces = new ItemStack[] { armor(boots), armor(leggings), armor(chestplate), armor(helmet) };
        when(inventory.getArmorContents()).thenReturn(pieces);
    }

    public static void setLocation(Player player, Location location) {
        state(player).location = location.clone();
    }

    public static void setNearby(Player player, Entity... entities) {
        State state = state(player);
        state.nearby.clear();
        Collections.addAll(state.nearby, entities);
    }

    public static void setStatistic(Player player, Statistic statistic, Material material, int value) {
        state(player).statistics.put(statistic + ":" + material, value);
    }

    public static PlayerInteractEvent interact(Player player, ItemStack item, Action action) {
        PlayerInteractEvent event = new PlayerInteractEvent(player, action, item, null, null);
        event.setUseInteractedBlock(org.bukkit.event.Event.Result.DEFAULT);
        event.setUseItemInHand(org.bukkit.event.Event.Result.DEFAULT);
        return event;
    }

    public static PlayerInteractEvent interactBlock(Player player, ItemStack item, Action action,
                                                    org.bukkit.block.Block block) {
        PlayerInteractEvent event = new PlayerInteractEvent(player, action, item, block,
            org.bukkit.block.BlockFace.UP);
        event.setUseInteractedBlock(org.bukkit.event.Event.Result.DEFAULT);
        event.setUseItemInHand(org.bukkit.event.Event.Result.DEFAULT);
        return event;
    }

    public static PlayerInteractEvent interactPhysical(Player player, org.bukkit.block.Block block) {
        PlayerInteractEvent event = new PlayerInteractEvent(player, Action.PHYSICAL, null, block,
            org.bukkit.block.BlockFace.UP);
        event.setUseInteractedBlock(org.bukkit.event.Event.Result.DEFAULT);
        event.setUseItemInHand(org.bukkit.event.Event.Result.DEFAULT);
        return event;
    }

    public static EntityDamageByEntityEvent damage(Player attacker, Entity target) {
        EntityDamageByEntityEvent event = mock(EntityDamageByEntityEvent.class);
        when(event.getDamager()).thenReturn(attacker);
        when(event.getEntity()).thenReturn(target);
        return event;
    }

    public static org.bukkit.entity.Arrow arrow(Player shooter) {
        final Object[] proxy = new Object[1];
        org.bukkit.entity.Arrow arrow = (org.bukkit.entity.Arrow) java.lang.reflect.Proxy.newProxyInstance(
            org.bukkit.entity.Arrow.class.getClassLoader(), new Class<?>[] { org.bukkit.entity.Arrow.class },
            (instance, method, args) -> {
                String name = method.getName();
                Class<?> returnType = method.getReturnType();
                if(name.equals("getShooter")) return shooter;
                if(name.equals("getLocation")) return shooter.getLocation().clone();
                if(name.equals("getUniqueId")) return UUID.randomUUID();
                if(name.equals("getEntityId")) return 600;
                if(name.equals("equals")) return proxy[0] == args[0];
                if(name.equals("hashCode")) return System.identityHashCode(proxy[0]);
                if(name.equals("toString")) return "TestArrow";
                if(returnType == boolean.class) return false;
                if(returnType == byte.class) return (byte) 0;
                if(returnType == short.class) return (short) 0;
                if(returnType == int.class) return 0;
                if(returnType == long.class) return 0L;
                if(returnType == float.class) return 0F;
                if(returnType == double.class) return 0D;
                if(returnType == char.class) return (char) 0;
                return null;
            });
        proxy[0] = arrow;
        return arrow;
    }

    private static final Map<Projectile, Location> PROJECTILE_LOCATIONS = new IdentityHashMap<>();

    public static Projectile projectile(Player shooter) {
        final Location[] location = { shooter.getLocation().clone() };
        final UUID uuid = UUID.randomUUID();
        final Object[] proxy = new Object[1];
        Projectile projectile = (Projectile) java.lang.reflect.Proxy.newProxyInstance(
            Projectile.class.getClassLoader(), new Class<?>[] { Projectile.class },
            (instance, method, args) -> {
                String name = method.getName();
                Class<?> returnType = method.getReturnType();
                if(name.equals("getShooter")) return shooter;
                if(name.equals("getLocation")) return PROJECTILE_LOCATIONS.get(proxy[0]).clone();
                if(name.equals("getEntityId")) return 500;
                if(name.equals("getType")) return org.bukkit.entity.EntityType.ARROW;
                if(name.equals("getUniqueId")) return uuid;
                if(name.equals("hasMetadata")) return false;
                if(name.equals("getMetadata")) return Collections.emptyList();
                if(name.equals("setMetadata") || name.equals("removeMetadata")) return null;
                if(name.equals("equals")) return proxy[0] == args[0];
                if(name.equals("hashCode")) return System.identityHashCode(proxy[0]);
                if(name.equals("toString")) return "TestProjectile";
                if(returnType == boolean.class) return false;
                if(returnType == byte.class) return (byte) 0;
                if(returnType == short.class) return (short) 0;
                if(returnType == int.class) return 0;
                if(returnType == long.class) return 0L;
                if(returnType == float.class) return 0F;
                if(returnType == double.class) return 0D;
                if(returnType == char.class) return (char) 0;
                if(List.class.isAssignableFrom(returnType)) return Collections.emptyList();
                if(Collection.class.isAssignableFrom(returnType)) return Collections.emptyList();
                return null;
            });
        proxy[0] = projectile;
        PROJECTILE_LOCATIONS.put(projectile, location[0]);
        return projectile;
    }

    public static void setProjectileLocation(Projectile projectile, Location location) {
        PROJECTILE_LOCATIONS.put(projectile, location.clone());
    }

    public static Player scriptedPlayer(PvpFakes.Players players, String name) {
        World world;
        if(players != null) {
            if(players.world == null) players.world = world("world");
            world = players.world;
        } else {
            world = world("world");
        }
        State state = new State();
        state.name = name;
        state.world = world;
        state.location = new Location(world, 0, 64, 0);
        PlayerInventory inventory = mock(PlayerInventory.class);
        when(inventory.getArmorContents()).thenReturn(new ItemStack[] { null, null, null, null });
        when(inventory.getContents()).thenReturn(new ItemStack[36]);
        when(inventory.getItem(0)).thenReturn(null);
        when(inventory.firstEmpty()).thenReturn(0);
        state.inventory = inventory;
        Player player = mock(Player.class, invocation -> {
            String methodName = invocation.getMethod().getName();
            Object[] args = invocation.getArguments();
            Class<?> returnType = invocation.getMethod().getReturnType();
            switch(methodName) {
                case "equals": return invocation.getMock() == args[0];
                case "hashCode": return System.identityHashCode(invocation.getMock());
                case "toString": return "TestPlayer(" + state.name + ")";
                case "getUniqueId": return state.uuid;
                case "getName": return state.name;
                case "getWorld": return state.world;
                case "getInventory": return state.inventory;
                case "getLocation": return state.location.clone();
                case "getEyeLocation": return state.location.clone().add(0, 1, 0);
                case "getGameMode": return state.gameMode;
                case "getHealth": return returnType == double.class ? state.health : (int) state.health;
                case "getMaxHealth": return returnType == double.class ? state.maxHealth : (int) state.maxHealth;
                case "setHealth": state.health = ((Number) args[0]).doubleValue(); return null;
                case "setMaxHealth": state.maxHealth = ((Number) args[0]).doubleValue(); return null;
                case "getFoodLevel": return state.foodLevel;
                case "setFoodLevel": state.foodLevel = (Integer) args[0]; return null;
                case "getItemInHand": case "getItemInHandItem": return state.itemInHand;
                case "setItemInHand": state.itemInHand = (ItemStack) args[0]; return null;
                case "getStatistic": return state.statistics.getOrDefault(args[0] + ":" + args[1], 0);
                case "getActivePotionEffects": case "getPotionEffects":
                    return new ArrayList<>(state.potionEffects.values());
                case "hasPotionEffect": return state.potionEffects.containsKey(args[0]);
                case "getPotionEffect": return state.potionEffects.get(args[0]);
                case "addPotionEffect":
                    state.potionEffects.put(((PotionEffect) args[0]).getType(), (PotionEffect) args[0]);
                    return true;
                case "removePotionEffect":
                    state.removedPotionEffects.add((PotionEffectType) args[0]);
                    state.potionEffects.remove(args[0]);
                    return true;
                case "hasMetadata": return false;
                case "getMetadata": return Collections.emptyList();
                case "setMetadata": case "removeMetadata": return null;
                case "getNearbyEntities": return new ArrayList<>(state.nearby);
                case "sendMessage":
                    if(args != null && args.length > 0 && args[0] instanceof String) {
                        state.messages.add((String) args[0]);
                    }
                    return null;
                case "teleport":
                    state.teleports.add((Location) args[0]);
                    state.location = ((Location) args[0]).clone();
                    return true;
                case "damage":
                    state.damageCalls.add("damage:" + (args == null || args.length == 0 ? "0" : args[0]));
                    return null;
                case "playSound": state.sounds.add(String.valueOf(args[1])); return null;
                case "setVelocity": state.velocities.add((Vector) args[0]); return null;
                case "getVelocity": return state.velocities.isEmpty() ? new Vector() :
                    state.velocities.get(state.velocities.size() - 1);
                case "updateInventory": state.updateInventoryCalls++; return null;
                case "getEntityId": return state.entityId;
                case "hasPlayedBefore": return state.playedBefore;
                case "isOnline": case "isValid": return true;
                default: break;
            }
            if(returnType == boolean.class) return false;
            if(returnType == byte.class) return (byte) 0;
            if(returnType == short.class) return (short) 0;
            if(returnType == int.class) return 0;
            if(returnType == long.class) return 0L;
            if(returnType == float.class) return 0F;
            if(returnType == double.class) return 0D;
            if(returnType == char.class) return (char) 0;
            if(List.class.isAssignableFrom(returnType)) return Collections.emptyList();
            if(Set.class.isAssignableFrom(returnType)) return Collections.emptySet();
            if(Collection.class.isAssignableFrom(returnType)) return Collections.emptyList();
            if(returnType == ItemStack[].class) return new ItemStack[0];
            if(returnType == Entity[].class) return new Entity[0];
            return null;
        });
        STATES.put(player, state);
        if(players != null) players.add(player);
        return player;
    }

}
