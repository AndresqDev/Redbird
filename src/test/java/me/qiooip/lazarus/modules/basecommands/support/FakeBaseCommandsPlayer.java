package me.qiooip.lazarus.modules.basecommands.support;

import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.mockito.ArgumentMatchers;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class FakeBaseCommandsPlayer {

    public final String name;
    public final UUID uuid;
    public boolean online = true;
    public boolean playedBefore = true;
    public long lastPlayed;
    public boolean op;
    public final Set<String> permissions = new HashSet<>();
    public final List<String> messages = new ArrayList<>();
    public final List<Location> teleportedLocations = new ArrayList<>();
    public final List<Player> teleportedTargets = new ArrayList<>();
    public final List<Location> droppedLocations = new ArrayList<>();
    public final List<Location> workbenchLocations = new ArrayList<>();
    public boolean workbenchForced;
    public final List<Inventory> openedInventories = new ArrayList<>();
    public final List<ItemStack> addedItems = new ArrayList<>();
    public boolean teleportResult = true;
    public String kickedReason;
    public int updateInventoryCalls;
    public int clearCalls;
    public int armorNullCalls;
    public int getItemInHandCalls;
    public int getLocationCalls;
    public GameMode gameMode = GameMode.SURVIVAL;
    public int level;
    public int foodLevel = 20;
    public double health = 20.0D;
    public double maxHealth = 20.0D;
    public boolean allowFlight;
    public boolean flying;
    public float flySpeed = 0.1F;
    public float walkSpeed = 0.2F;
    public ItemStack hand;
    public Location location;
    public World world;
    public ItemStack[] contents = new ItemStack[36];
    public ItemStack[] armor = new ItemStack[4];
    public org.bukkit.block.Block targetBlock;

    private final Player player;
    private final PlayerInventory inventory;
    private final Inventory enderChest;

    public FakeBaseCommandsPlayer(String name, World world) {
        this.name = name;
        this.uuid = UUID.nameUUIDFromBytes(("basecommands-player:" + name).getBytes());
        this.world = world;
        this.location = new Location(world, 0.5D, 64.0D, 0.5D);
        this.inventory = this.createInventory();
        this.enderChest = this.createEnderChest();
        this.player = this.createPlayer();
    }

    public Player asPlayer() {
        return this.player;
    }

    public PlayerInventory inventory() {
        return this.inventory;
    }

    public FakeBaseCommandsPlayer permission(String permission) {
        this.permissions.add(permission);
        return this;
    }

    public FakeBaseCommandsPlayer op() {
        this.op = true;
        return this;
    }

    public FakeBaseCommandsPlayer location(double x, double y, double z) {
        this.location = new Location(this.world, x, y, z);
        return this;
    }

    public FakeBaseCommandsPlayer setContents(ItemStack... items) {
        this.contents = new ItemStack[36];
        for(int index = 0; index < items.length; index++) {
            this.contents[index] = items[index];
        }
        return this;
    }

    public FakeBaseCommandsPlayer fillContents() {
        Arrays.fill(this.contents, new ItemStack(Material.STONE));
        return this;
    }

    public void clearMessages() {
        this.messages.clear();
    }

    public List<String> messages() {
        return this.messages;
    }

    private Player createPlayer() {
        Player mockPlayer = mock(Player.class);

        when(mockPlayer.getName()).thenAnswer(invocation -> this.name);
        when(mockPlayer.getDisplayName()).thenAnswer(invocation -> this.name);
        when(mockPlayer.getUniqueId()).thenAnswer(invocation -> this.uuid);
        when(mockPlayer.hasPermission(anyString())).thenAnswer(invocation ->
            this.permissions.contains(invocation.getArgument(0)) || this.op);
        when(mockPlayer.isPermissionSet(anyString())).thenAnswer(invocation ->
            this.permissions.contains(invocation.getArgument(0)));
        when(mockPlayer.isOp()).thenAnswer(invocation -> this.op);
        doAnswer(invocation -> {
            this.op = invocation.getArgument(0);
            return null;
        }).when(mockPlayer).setOp(anyBoolean());
        doAnswer(invocation -> {
            this.messages.add(invocation.getArgument(0));
            return null;
        }).when(mockPlayer).sendMessage(anyString());
        doAnswer(invocation -> {
            this.messages.addAll(Arrays.asList(invocation.getArgument(0)));
            return null;
        }).when(mockPlayer).sendMessage(any(String[].class));
        when(mockPlayer.isOnline()).thenAnswer(invocation -> this.online);
        when(mockPlayer.hasPlayedBefore()).thenAnswer(invocation -> this.playedBefore);
        when(mockPlayer.getLastPlayed()).thenAnswer(invocation -> this.lastPlayed);
        when(mockPlayer.getWorld()).thenAnswer(invocation -> this.world);
        when(mockPlayer.getLocation()).thenAnswer(invocation -> {
            this.getLocationCalls++;
            return this.location.clone();
        });
        doAnswer(invocation -> {
            Object target = invocation.getArgument(0);
            if(target instanceof Location) {
                Location requested = ((Location) target).clone();
                this.teleportedLocations.add(requested);
                if(this.teleportResult) {
                    this.location = requested;
                }
                return this.teleportResult;
            }
            Player targetPlayer = (Player) target;
            this.teleportedTargets.add(targetPlayer);
            if(this.teleportResult) {
                this.location = targetPlayer.getLocation().clone();
            }
            return this.teleportResult;
        }).when(mockPlayer).teleport(any(Location.class));
        doAnswer(invocation -> {
            Player targetPlayer = invocation.getArgument(0);
            this.teleportedTargets.add(targetPlayer);
            if(this.teleportResult) {
                this.location = targetPlayer.getLocation().clone();
            }
            return this.teleportResult;
        }).when(mockPlayer).teleport(any(Entity.class));
        when(mockPlayer.getGameMode()).thenAnswer(invocation -> this.gameMode);
        doAnswer(invocation -> {
            this.gameMode = invocation.getArgument(0);
            return null;
        }).when(mockPlayer).setGameMode(any(GameMode.class));
        when(mockPlayer.getLevel()).thenAnswer(invocation -> this.level);
        doAnswer(invocation -> {
            this.level = invocation.getArgument(0);
            return null;
        }).when(mockPlayer).setLevel(anyInt());
        when(mockPlayer.getFoodLevel()).thenAnswer(invocation -> this.foodLevel);
        doAnswer(invocation -> {
            this.foodLevel = invocation.getArgument(0);
            return null;
        }).when(mockPlayer).setFoodLevel(anyInt());
        when(mockPlayer.getAllowFlight()).thenAnswer(invocation -> this.allowFlight);
        doAnswer(invocation -> {
            this.allowFlight = invocation.getArgument(0);
            return null;
        }).when(mockPlayer).setAllowFlight(anyBoolean());
        when(mockPlayer.isFlying()).thenAnswer(invocation -> this.flying);
        doAnswer(invocation -> {
            this.flying = invocation.getArgument(0);
            return null;
        }).when(mockPlayer).setFlying(anyBoolean());
        when(mockPlayer.getFlySpeed()).thenAnswer(invocation -> this.flySpeed);
        doAnswer(invocation -> {
            this.flySpeed = invocation.getArgument(0);
            return null;
        }).when(mockPlayer).setFlySpeed(anyFloat());
        when(mockPlayer.getWalkSpeed()).thenAnswer(invocation -> this.walkSpeed);
        doAnswer(invocation -> {
            this.walkSpeed = invocation.getArgument(0);
            return null;
        }).when(mockPlayer).setWalkSpeed(anyFloat());
        when(mockPlayer.getItemInHand()).thenAnswer(invocation -> {
            this.getItemInHandCalls++;
            return this.hand;
        });
        doAnswer(invocation -> {
            this.hand = invocation.getArgument(0);
            return null;
        }).when(mockPlayer).setItemInHand(any());
        when(mockPlayer.getInventory()).thenAnswer(invocation -> this.inventory);
        when(mockPlayer.getEnderChest()).thenAnswer(invocation -> this.enderChest);
        doAnswer(invocation -> {
            this.openedInventories.add(invocation.getArgument(0));
            return null;
        }).when(mockPlayer).openInventory(any(Inventory.class));
        doAnswer(invocation -> {
            this.workbenchLocations.add(invocation.getArgument(0));
            this.workbenchForced = invocation.getArgument(1);
            return null;
        }).when(mockPlayer).openWorkbench(any(Location.class), anyBoolean());
        when(mockPlayer.getTargetBlock(ArgumentMatchers.<HashSet<Byte>>isNull(), anyInt()))
            .thenAnswer(invocation -> this.targetBlock);
        doAnswer(invocation -> {
            this.kickedReason = invocation.getArgument(0);
            return null;
        }).when(mockPlayer).kickPlayer(anyString());
        doAnswer(invocation -> {
            this.updateInventoryCalls++;
            return null;
        }).when(mockPlayer).updateInventory();
        doAnswer(invocation -> null).when(mockPlayer).closeInventory();
        when(mockPlayer.toString()).thenReturn("FakePlayer:" + this.name);
        return mockPlayer;
    }

    private PlayerInventory createInventory() {
        return (PlayerInventory) Proxy.newProxyInstance(
            PlayerInventory.class.getClassLoader(),
            new Class<?>[]{PlayerInventory.class},
            (proxy, method, args) -> {
                switch(method.getName()) {
                    case "getContents":
                        return Arrays.copyOf(this.contents, this.contents.length);
                    case "setContents": {
                        ItemStack[] value = (ItemStack[]) args[0];
                        this.contents = new ItemStack[36];
                        if(value != null) {
                            System.arraycopy(value, 0, this.contents, 0,
                                Math.min(value.length, this.contents.length));
                        }
                        return null;
                    }
                    case "getArmorContents":
                        return Arrays.copyOf(this.armor, this.armor.length);
                    case "setArmorContents": {
                        ItemStack[] value = (ItemStack[]) args[0];
                        if(value == null) {
                            this.armorNullCalls++;
                            this.armor = new ItemStack[4];
                        } else {
                            this.armor = new ItemStack[4];
                            System.arraycopy(value, 0, this.armor, 0,
                                Math.min(value.length, this.armor.length));
                        }
                        return null;
                    }
                    case "firstEmpty":
                        for(int index = 0; index < this.contents.length; index++) {
                            if(this.contents[index] == null
                                || this.contents[index].getType() == Material.AIR) {
                                return index;
                            }
                        }
                        return -1;
                    case "addItem": {
                        Map<Integer, ItemStack> leftover = new HashMap<>();
                        ItemStack[] items = args.length == 1 && args[0] instanceof ItemStack[]
                            ? (ItemStack[]) args[0]
                            : new ItemStack[0];
                        for(ItemStack item : items) {
                            if(item == null) continue;
                            this.addedItems.add(item);
                            int slot = this.firstEmptySlot();
                            if(slot >= 0) {
                                this.contents[slot] = item;
                            } else {
                                leftover.put(slot, item);
                            }
                        }
                        return new HashMap<>(leftover);
                    }
                    case "clear":
                        if(args == null || args.length == 0) {
                            this.clearCalls++;
                            Arrays.fill(this.contents, null);
                        } else {
                            int slot = (Integer) args[0];
                            if(slot >= 0 && slot < this.contents.length) {
                                this.contents[slot] = null;
                            }
                        }
                        return null;
                    case "getItem": {
                        int slot = (Integer) args[0];
                        return slot >= 0 && slot < this.contents.length ? this.contents[slot] : null;
                    }
                    case "setItem": {
                        int slot = (Integer) args[0];
                        if(slot >= 0 && slot < this.contents.length) {
                            this.contents[slot] = (ItemStack) args[1];
                        }
                        return null;
                    }
                    case "getSize":
                        return 36;
                    case "getName":
                        return "Inventory";
                    case "getItemInHand":
                        return this.hand;
                    case "setItemInHand":
                        this.hand = (ItemStack) args[0];
                        return null;
                    case "getHolder":
                        return this.player;
                    case "equals":
                        return proxy == args[0];
                    case "hashCode":
                        return System.identityHashCode(proxy);
                    case "toString":
                        return "FakePlayerInventory:" + this.name;
                    default:
                        return TestBaseCommandsMeta.defaultValue(method.getReturnType());
                }
            });
    }

    private int firstEmptySlot() {
        for(int index = 0; index < this.contents.length; index++) {
            if(this.contents[index] == null
                || this.contents[index].getType() == Material.AIR) {
                return index;
            }
        }
        return -1;
    }

    private Inventory createEnderChest() {
        return (Inventory) Proxy.newProxyInstance(
            Inventory.class.getClassLoader(),
            new Class<?>[]{Inventory.class},
            (proxy, method, args) -> {
                switch(method.getName()) {
                    case "getName":
                        return "Ender Chest";
                    case "getSize":
                        return 27;
                    case "equals":
                        return proxy == args[0];
                    case "hashCode":
                        return System.identityHashCode(proxy);
                    case "toString":
                        return "FakeEnderChest:" + this.name;
                    default:
                        return TestBaseCommandsMeta.defaultValue(method.getReturnType());
                }
            });
    }
}
