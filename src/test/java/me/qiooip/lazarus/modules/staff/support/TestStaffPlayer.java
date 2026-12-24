package me.qiooip.lazarus.modules.staff.support;

import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Statistic;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.potion.PotionEffect;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestStaffPlayer {

    private final UUID uuid;
    private final String name;
    private final World world;
    private final Set<String> permissions = new HashSet<>();
    private final List<String> messages = new ArrayList<>();
    private final List<String> chats = new ArrayList<>();
    private final List<Inventory> openedInventories = new ArrayList<>();
    private final Set<Player> hidden = new HashSet<>();
    private final List<Entity> teleportedEntities = new ArrayList<>();
    private final List<PotionEffect> effects = new ArrayList<>();
    private final Player player;
    private final PlayerInventory inventory;
    private final Player.Spigot spigot;
    private ItemStack[] contents = new ItemStack[36];
    private ItemStack[] armor = new ItemStack[4];
    private GameMode gameMode = GameMode.SURVIVAL;
    private Location location;
    private ItemStack itemInHand;
    private boolean sneaking;
    private boolean collidesWithEntities = true;
    private int closeInventoryCalls;
    private int updateInventoryCalls;
    private int playTime;
    private double health = 20.0D;
    private int foodLevel = 20;

    @SuppressWarnings("unchecked")
    public TestStaffPlayer(String name, World world) {
        this.uuid = UUID.nameUUIDFromBytes(("staff-player:" + name).getBytes());
        this.name = name;
        this.world = world;
        this.location = new Location(world, 0.5D, 64.0D, 0.5D);
        this.player = mock(Player.class);
        this.inventory = mock(PlayerInventory.class);
        this.spigot = mock(Player.Spigot.class);

        when(this.player.getUniqueId()).thenReturn(this.uuid);
        when(this.player.getName()).thenReturn(name);
        when(this.player.getWorld()).thenReturn(world);
        when(this.player.getLocation()).thenAnswer(invocation -> this.location.clone());
        when(this.player.getEyeLocation()).thenAnswer(invocation -> this.location.clone().add(0, 1.62D, 0));
        when(this.player.getInventory()).thenReturn(this.inventory);
        when(this.player.getGameMode()).thenAnswer(invocation -> this.gameMode);
        doAnswer(invocation -> {
            this.gameMode = invocation.getArgument(0);
            return null;
        }).when(this.player).setGameMode(any(GameMode.class));
        when(this.player.hasPermission(anyString()))
            .thenAnswer(invocation -> this.permissions.contains(invocation.getArgument(0)));
        when(this.player.isPermissionSet(anyString()))
            .thenAnswer(invocation -> this.permissions.contains(invocation.getArgument(0)));
        when(this.player.toString()).thenReturn("TestStaffPlayer:" + name);
        when(this.player.spigot()).thenReturn(this.spigot);
        doAnswer(invocation -> {
            this.collidesWithEntities = invocation.getArgument(0);
            return null;
        }).when(this.spigot).setCollidesWithEntities(anyBoolean());

        doAnswer(invocation -> {
            this.messages.add(invocation.getArgument(0));
            return null;
        }).when(this.player).sendMessage(anyString());
        doAnswer(invocation -> {
            this.messages.addAll(Arrays.asList((String[]) invocation.getArgument(0)));
            return null;
        }).when(this.player).sendMessage(any(String[].class));
        doAnswer(invocation -> {
            this.chats.add(invocation.getArgument(0));
            return null;
        }).when(this.player).chat(anyString());
        doAnswer(invocation -> {
            this.openedInventories.add(invocation.getArgument(0));
            return null;
        }).when(this.player).openInventory(any(Inventory.class));
        doAnswer(invocation -> {
            this.closeInventoryCalls++;
            return null;
        }).when(this.player).closeInventory();
        doAnswer(invocation -> {
            this.updateInventoryCalls++;
            return null;
        }).when(this.player).updateInventory();
        doAnswer(invocation -> {
            this.hidden.add(invocation.getArgument(0));
            return null;
        }).when(this.player).hidePlayer(any(Player.class));
        doAnswer(invocation -> {
            this.hidden.remove(invocation.getArgument(0));
            return null;
        }).when(this.player).showPlayer(any(Player.class));
        when(this.player.canSee(any(Player.class)))
            .thenAnswer(invocation -> !this.hidden.contains(invocation.getArgument(0)));
        doAnswer(invocation -> {
            this.location = ((Location) invocation.getArgument(0)).clone();
            return true;
        }).when(this.player).teleport(any(Location.class));
        doAnswer(invocation -> {
            this.teleportedEntities.add(invocation.getArgument(0));
            return true;
        }).when(this.player).teleport(any(Entity.class));

        when(this.player.getItemInHand()).thenAnswer(invocation -> this.itemInHand);
        doAnswer(invocation -> {
            this.itemInHand = invocation.getArgument(0);
            return null;
        }).when(this.player).setItemInHand(any(ItemStack.class));
        when(this.player.isSneaking()).thenAnswer(invocation -> this.sneaking);
        when(this.player.getHealth()).thenAnswer(invocation -> this.health);
        when(this.player.getFoodLevel()).thenAnswer(invocation -> this.foodLevel);
        when(this.player.getActivePotionEffects()).thenAnswer(invocation -> new ArrayList<>(this.effects));
        when(this.player.getStatistic(any(Statistic.class))).thenAnswer(invocation -> this.playTime);

        when(this.inventory.getContents()).thenAnswer(invocation -> Arrays.copyOf(this.contents, this.contents.length));
        doAnswer(invocation -> {
            ItemStack[] value = invocation.getArgument(0);
            Arrays.fill(this.contents, null);
            if(value != null) {
                System.arraycopy(value, 0, this.contents, 0, Math.min(value.length, this.contents.length));
            }
            return null;
        }).when(this.inventory).setContents(any());
        when(this.inventory.getArmorContents())
            .thenAnswer(invocation -> Arrays.copyOf(this.armor, this.armor.length));
        doAnswer(invocation -> {
            ItemStack[] value = invocation.getArgument(0);
            Arrays.fill(this.armor, null);
            if(value != null) {
                System.arraycopy(value, 0, this.armor, 0, Math.min(value.length, this.armor.length));
            }
            return null;
        }).when(this.inventory).setArmorContents(any());
        doAnswer(invocation -> {
            Arrays.fill(this.contents, null);
            return null;
        }).when(this.inventory).clear();
        doAnswer(invocation -> {
            int slot = invocation.getArgument(0);
            ItemStack item = invocation.getArgument(1);
            if(slot >= 0 && slot < this.contents.length) {
                this.contents[slot] = item;
            }
            return null;
        }).when(this.inventory).setItem(anyInt(), any());
        when(this.inventory.getItem(anyInt())).thenAnswer(invocation -> {
            int slot = invocation.getArgument(0);
            return slot >= 0 && slot < this.contents.length ? this.contents[slot] : null;
        });
        when(this.inventory.contains(any(Material.class))).thenAnswer(invocation -> {
            Material material = invocation.getArgument(0);
            for(ItemStack item : this.contents) {
                if(item != null && item.getType() == material) return true;
            }
            return false;
        });
    }

    public UUID getUniqueId() {
        return this.uuid;
    }

    public String getName() {
        return this.name;
    }

    public Player asPlayer() {
        return this.player;
    }

    public PlayerInventory inventory() {
        return this.inventory;
    }

    public TestStaffPlayer permission(String permission) {
        this.permissions.add(permission);
        return this;
    }

    public TestStaffPlayer contents(ItemStack... items) {
        this.contents = new ItemStack[36];
        System.arraycopy(items, 0, this.contents, 0, items.length);
        return this;
    }

    public TestStaffPlayer armor(ItemStack... items) {
        this.armor = new ItemStack[4];
        System.arraycopy(items, 0, this.armor, 0, items.length);
        return this;
    }

    public TestStaffPlayer gameMode(GameMode gameMode) {
        this.gameMode = gameMode;
        return this;
    }

    public TestStaffPlayer itemInHand(ItemStack item) {
        this.itemInHand = item;
        return this;
    }

    public ItemStack itemInHand() {
        return this.itemInHand;
    }

    public TestStaffPlayer sneaking(boolean sneaking) {
        this.sneaking = sneaking;
        return this;
    }

    public TestStaffPlayer playTime(int ticks) {
        this.playTime = ticks;
        return this;
    }

    public TestStaffPlayer health(double health) {
        this.health = health;
        return this;
    }

    public TestStaffPlayer foodLevel(int foodLevel) {
        this.foodLevel = foodLevel;
        return this;
    }

    public TestStaffPlayer effects(PotionEffect... values) {
        this.effects.clear();
        this.effects.addAll(Arrays.asList(values));
        return this;
    }

    public TestStaffPlayer location(double x, double y, double z) {
        this.location = new Location(this.world, x, y, z);
        return this;
    }

    public ItemStack[] contents() {
        return Arrays.copyOf(this.contents, this.contents.length);
    }

    public ItemStack[] armor() {
        return Arrays.copyOf(this.armor, this.armor.length);
    }

    public GameMode gameMode() {
        return this.gameMode;
    }

    public List<String> messages() {
        return this.messages;
    }

    public void clearMessages() {
        this.messages.clear();
    }

    public List<String> chats() {
        return this.chats;
    }

    public List<Inventory> openedInventories() {
        return this.openedInventories;
    }

    public boolean canSee(TestStaffPlayer target) {
        return !this.hidden.contains(target.asPlayer());
    }

    public boolean collidesWithEntities() {
        return this.collidesWithEntities;
    }

    public int closeInventoryCalls() {
        return this.closeInventoryCalls;
    }

    public int updateInventoryCalls() {
        return this.updateInventoryCalls;
    }

    public List<Entity> teleportedEntities() {
        return this.teleportedEntities;
    }

    public World getWorld() {
        return this.world;
    }

    public Location getLocation() {
        return this.location;
    }
}
