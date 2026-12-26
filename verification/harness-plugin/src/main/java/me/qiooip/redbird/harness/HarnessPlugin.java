package me.qiooip.redbird.harness;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.block.Sign;
import org.bukkit.block.Skull;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.permissions.PermissionAttachment;
import org.bukkit.plugin.java.JavaPlugin;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

public final class HarnessPlugin extends JavaPlugin implements Listener {

    private final Map<UUID, List<PermissionAttachment>> attachments = new HashMap<>();

    @Override
    public void onEnable() {
        Bukkit.getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage("Usage: /rbh <perm|run|console|online|inventory|tp|where|clear|has|give|armor|sign|interact|break|breakexp|place|hold|openinv|setopen|closeinv|click|staffstate|cansee|bantime|kill|respawn|lookat|drop|food|consume|attack|damage|block|setblock|recipes|signlines|skull|nearby|lore|spawner|holo|world|dragonhit|portal|spawn|entitycount|vehicle|stack|living|killliving|rankannounce|eotw|eotwstart|health|pearl|anvil>");
            return true;
        }
        if (args[0].equalsIgnoreCase("online")) {
            sender.sendMessage("Online: " + String.join(", ", onlineNames()));
            return true;
        }
        if (args[0].equalsIgnoreCase("perm")) {
            handlePermission(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("run")) {
            handleRun(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("console")) {
            handleConsole(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("inventory")) {
            handleInventory(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("tp")) {
            handleTeleport(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("where")) {
            handleWhere(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("world")) {
            handleWorld(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("dragonhit")) {
            handleDragonHit(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("holo")) {
            handleHolograms(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("portal")) {
            handlePortal(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("spawn")) {
            handleSpawn(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("entitycount")) {
            handleEntityCount(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("vehicle")) {
            handleVehicle(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("stack")) {
            handleStack(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("living")) {
            handleLiving(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("killliving")) {
            handleKillLiving(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("rankannounce")) {
            handleRankAnnounce(sender);
            return true;
        }
        if (args[0].equalsIgnoreCase("eotw")) {
            handleEotw(sender);
            return true;
        }
        if (args[0].equalsIgnoreCase("eotwstart")) {
            handleEotwStart(sender);
            return true;
        }
        if (args[0].equalsIgnoreCase("health")) {
            handleHealth(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("pearl")) {
            handlePearl(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("anvil")) {
            handleAnvil(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("staffstate")) {
            handleStaffState(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("cansee")) {
            handleCanSee(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("bantime")) {
            handleBanTime(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("kill")) {
            handleKill(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("respawn")) {
            handleRespawn(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("lookat")) {
            handleLookAt(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("drop")) {
            handleDrop(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("food")) {
            handleFood(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("consume")) {
            handleConsume(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("attack")) {
            handleAttack(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("damage")) {
            handleDamage(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("block")) {
            handleBlockQuery(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("setblock")) {
            handleSetBlock(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("recipes")) {
            handleRecipes(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("openinv")) {
            handleOpenInventory(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("setopen")) {
            handleSetOpen(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("closeinv")) {
            handleCloseInventory(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("hold")) {
            handleHold(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("place")) {
            handlePlace(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("clear")) {
            handleClear(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("has")) {
            handleHas(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("give")) {
            handleGive(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("armor")) {
            handleArmor(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("click")) {
            handleClick(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("sign")) {
            handleSign(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("interact")) {
            handleInteract(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("break")) {
            handleBreak(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("breakexp")) {
            handleBreakExp(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("signlines")) {
            handleSignLines(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("skull")) {
            handleSkull(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("nearby")) {
            handleNearby(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("lore")) {
            handleLore(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("spawner")) {
            handleSpawner(sender, args);
            return true;
        }

        sender.sendMessage("Unknown harness command: " + args[0]);
        return true;
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        List<PermissionAttachment> playerAttachments = this.attachments.remove(event.getPlayer().getUniqueId());
        if (playerAttachments == null) {
            return;
        }
        for (PermissionAttachment attachment : playerAttachments) {
            event.getPlayer().removeAttachment(attachment);
        }
    }

    private void handlePermission(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage("Usage: /rbh perm <player> <grant|revoke|reset> [node]");
            return;
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        String action = args[2].toLowerCase();
        if (action.equals("reset")) {
            List<PermissionAttachment> playerAttachments = this.attachments.remove(player.getUniqueId());
            if (playerAttachments != null) {
                for (PermissionAttachment attachment : playerAttachments) {
                    player.removeAttachment(attachment);
                }
            }
            player.recalculatePermissions();
            sender.sendMessage("Permissions reset for " + player.getName());
            return;
        }
        if (args.length < 4 || (!action.equals("grant") && !action.equals("revoke"))) {
            sender.sendMessage("Usage: /rbh perm <player> <grant|revoke|reset> [node]");
            return;
        }
        PermissionAttachment attachment = player.addAttachment(this);
        attachment.setPermission(args[3], action.equals("grant"));
        this.attachments.computeIfAbsent(player.getUniqueId(), key -> new ArrayList<>()).add(attachment);
        player.recalculatePermissions();
        sender.sendMessage(action + " " + args[3] + " for " + player.getName());
    }

    private void handleRun(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage("Usage: /rbh run <player> <command...>");
            return;
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        String commandLine = String.join(" ", Arrays.copyOfRange(args, 2, args.length));
        boolean handled = Bukkit.dispatchCommand(player, commandLine);
        sender.sendMessage("dispatch " + player.getName() + " /" + commandLine + " handled=" + handled);
    }

    private void handleConsole(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage("Usage: /rbh console <command...>");
            return;
        }
        String commandLine = String.join(" ", Arrays.copyOfRange(args, 1, args.length));
        List<String> messages = new ArrayList<>();
        ConsoleCommandSender console = (ConsoleCommandSender) Proxy.newProxyInstance(
            ConsoleCommandSender.class.getClassLoader(),
            new Class<?>[] { ConsoleCommandSender.class },
            (proxy, method, methodArgs) -> {
                String name = method.getName();
                if (name.equals("sendMessage")) {
                    if (methodArgs != null && methodArgs.length == 1) {
                        Object value = methodArgs[0];
                        if (value instanceof String) {
                            messages.add((String) value);
                        } else if (value instanceof String[]) {
                            Collections.addAll(messages, (String[]) value);
                        }
                    }
                    return null;
                }
                if (name.equals("getName")) return "Console";
                if (name.equals("getServer")) return Bukkit.getServer();
                if (name.equals("hasPermission") || name.equals("isPermissionSet")
                    || name.equals("isOp")) {
                    return true;
                }
                if (name.equals("getEffectivePermissions")) return Collections.emptySet();
                if (name.equals("getUniqueId")) return new UUID(0L, 0L);
                if (name.equals("toString")) return "HarnessConsole";
                if (name.equals("hashCode")) return System.identityHashCode(proxy);
                if (name.equals("equals")) return proxy == methodArgs[0];
                Class<?> returnType = method.getReturnType();
                if (returnType == boolean.class) return false;
                if (returnType == int.class) return 0;
                return null;
            });
        Bukkit.dispatchCommand(console, commandLine);
        for (String message : messages) {
            sender.sendMessage(message);
        }
    }

    private void handleInventory(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage("Usage: /rbh inventory <player>");
            return;
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        List<String> lines = new ArrayList<>();
        for (int slot = 0; slot < 36; slot++) {
            appendItem(lines, slot, player.getInventory().getItem(slot));
        }
        ItemStack[] armor = player.getInventory().getArmorContents();
        for (int index = 0; index < armor.length; index++) {
            appendItem(lines, 36 + index, armor[index]);
        }
        sender.sendMessage("inventory " + player.getName() + " count=" + lines.size());
        for (String line : lines) {
            sender.sendMessage(line);
        }
    }

    private void appendItem(List<String> lines, int slot, ItemStack item) {
        if (item == null || item.getType() == null || item.getType().name().equals("AIR")) {
            return;
        }
        String displayName = "-";
        String enchantments = "-";
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            if (meta.hasDisplayName()) {
                displayName = meta.getDisplayName();
            }
            if (meta.hasEnchants()) {
                Map<String, Integer> sorted = new TreeMap<>();
                for (Map.Entry<Enchantment, Integer> entry : meta.getEnchants().entrySet()) {
                    sorted.put(entry.getKey().getName(), entry.getValue());
                }
                List<String> parts = new ArrayList<>();
                for (Map.Entry<String, Integer> entry : sorted.entrySet()) {
                    parts.add(entry.getKey() + ":" + entry.getValue());
                }
                enchantments = String.join(",", parts);
            }
        }
        lines.add("slot=" + slot + ";type=" + item.getType().name() + ";data=" + item.getDurability()
            + ";amount=" + item.getAmount() + ";name=" + displayName + ";enchants=" + enchantments);
    }

    private void handleTeleport(CommandSender sender, String[] args) {
        if (args.length < 5) {
            sender.sendMessage("Usage: /rbh tp <player> <x> <y> <z>");
            return;
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        int x;
        int y;
        int z;
        try {
            x = Integer.parseInt(args[2]);
            y = Integer.parseInt(args[3]);
            z = Integer.parseInt(args[4]);
        } catch (NumberFormatException error) {
            sender.sendMessage("Invalid coordinates");
            return;
        }
        Location target = new Location(player.getWorld(), x + 0.5D, y, z + 0.5D, 0.0F, 0.0F);
        player.teleport(target);
        sender.sendMessage("teleport " + player.getName() + " " + x + " " + y + " " + z);
    }

    private void handleClear(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage("Usage: /rbh clear <player>");
            return;
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        player.getInventory().clear();
        player.getInventory().setArmorContents(new ItemStack[4]);
        player.updateInventory();
        sender.sendMessage("cleared " + player.getName());
    }

    private void handleHas(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage("Usage: /rbh has <player> <node>");
            return;
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        sender.sendMessage("has " + player.getName() + " " + args[2] + " " + player.hasPermission(args[2]));
    }

    private void handleGive(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage("Usage: /rbh give <player> <material> [amount] [data]");
            return;
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        Material material = parseMaterial(args[2]);
        if (material == null || material == Material.AIR) {
            sender.sendMessage("Unknown material: " + args[2]);
            return;
        }
        int amount = 1;
        if (args.length >= 4) {
            try {
                amount = Integer.parseInt(args[3]);
            } catch (NumberFormatException error) {
                sender.sendMessage("Invalid amount: " + args[3]);
                return;
            }
            if (amount <= 0) {
                sender.sendMessage("Invalid amount: " + args[3]);
                return;
            }
        }
        int data = 0;
        if (args.length >= 5) {
            try {
                data = Integer.parseInt(args[4]);
            } catch (NumberFormatException error) {
                sender.sendMessage("Invalid data: " + args[4]);
                return;
            }
            if (data < 0 || data > Short.MAX_VALUE) {
                sender.sendMessage("Invalid data: " + args[4]);
                return;
            }
        }
        ItemStack item = new ItemStack(material, amount, (short) data);
        Map<Integer, ItemStack> leftover = player.getInventory().addItem(item);
        int leftoverAmount = 0;
        for (ItemStack remaining : leftover.values()) {
            if (remaining != null) {
                leftoverAmount += remaining.getAmount();
            }
        }
        player.updateInventory();
        sender.sendMessage("gave " + player.getName() + " " + material.name() + " amount=" + amount
            + " data=" + data + " leftover=" + leftoverAmount);
    }

    private void handleArmor(CommandSender sender, String[] args) {
        if (args.length < 4) {
            sender.sendMessage("Usage: /rbh armor <player> <slot> <material>");
            return;
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        int slot;
        try {
            slot = Integer.parseInt(args[2]);
        } catch (NumberFormatException error) {
            sender.sendMessage("Invalid armor slot: " + args[2]);
            return;
        }
        if (slot < 0 || slot > 3) {
            sender.sendMessage("Invalid armor slot: " + args[2]);
            return;
        }
        Material material = parseMaterial(args[3]);
        if (material == null) {
            sender.sendMessage("Unknown material: " + args[3]);
            return;
        }
        PlayerInventory inventory = player.getInventory();
        ItemStack[] armor = inventory.getArmorContents();
        ItemStack[] updated = new ItemStack[4];
        if (armor != null) {
            System.arraycopy(armor, 0, updated, 0, Math.min(armor.length, updated.length));
        }
        updated[slot] = material == Material.AIR ? null : new ItemStack(material);
        inventory.setArmorContents(updated);
        player.updateInventory();
        sender.sendMessage("armor " + player.getName() + " slot=" + slot + " type=" + material.name());
    }

    private void handleClick(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage("Usage: /rbh click <player> <slot|outside>");
            return;
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        if (args[2].equalsIgnoreCase("outside")) {
            InventoryView view = player.getOpenInventory();
            InventoryClickEvent event = new InventoryClickEvent(view, InventoryType.SlotType.OUTSIDE,
                InventoryView.OUTSIDE, ClickType.LEFT, InventoryAction.PICKUP_ALL);
            Bukkit.getPluginManager().callEvent(event);
            sender.sendMessage("click " + player.getName() + " slot=outside slotType=OUTSIDE cancelled="
                + event.isCancelled() + " item=- name=-");
            return;
        }
        int slot;
        try {
            slot = Integer.parseInt(args[2]);
        } catch (NumberFormatException error) {
            sender.sendMessage("Invalid slot: " + args[2]);
            return;
        }
        InventoryView view = player.getOpenInventory();
        InventoryClickEvent event = new InventoryClickEvent(view, InventoryType.SlotType.CONTAINER,
            slot, ClickType.LEFT, InventoryAction.PICKUP_ALL);
        Bukkit.getPluginManager().callEvent(event);
        ItemStack item = event.getCurrentItem();
        String material = item == null ? "-" : item.getType().name();
        String displayName = "-";
        if (item != null && item.getItemMeta() != null && item.getItemMeta().hasDisplayName()) {
            displayName = escapeText(item.getItemMeta().getDisplayName());
        }
        sender.sendMessage("click " + player.getName() + " slot=" + slot + " slotType=CONTAINER cancelled="
            + event.isCancelled() + " item=" + material + " name=" + displayName);
    }

    private void handleSign(CommandSender sender, String[] args) {
        if (args.length < 6) {
            sender.sendMessage("Usage: /rbh sign <player> <x> <y> <z> [raw] <line0>|<line1>|<line2>|<line3>");
            return;
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        int[] coordinates = parseCoordinates(args, 2);
        if (coordinates == null) {
            sender.sendMessage("Invalid coordinates");
            return;
        }
        boolean raw = args.length >= 7 && args[5].equalsIgnoreCase("raw");
        String[] lines = parseSignLines(args, raw ? 6 : 5, raw);
        if (lines == null) {
            sender.sendMessage("Invalid lines: expected 4 pipe-separated lines");
            return;
        }
        World world = player.getWorld();
        Block block = world.getBlockAt(coordinates[0], coordinates[1], coordinates[2]);
        if (block.getType() != Material.SIGN_POST) {
            block.setType(Material.SIGN_POST);
        }
        BlockState state = block.getState();
        if (!(state instanceof Sign)) {
            sender.sendMessage("Not a sign block at " + coordinates[0] + " " + coordinates[1] + " " + coordinates[2]);
            return;
        }
        SignChangeEvent event = new SignChangeEvent(block, player, lines);
        Bukkit.getPluginManager().callEvent(event);
        String[] finalLines = event.getLines();
        Sign sign = (Sign) block.getState();
        for (int index = 0; index < 4; index++) {
            sign.setLine(index, finalLines[index]);
        }
        sign.update();
        sender.sendMessage("sign " + coordinates[0] + " " + coordinates[1] + " " + coordinates[2]
            + " cancelled=" + event.isCancelled() + " lines=" + String.join("|", finalLines));
    }

    private void handleInteract(CommandSender sender, String[] args) {
        if (args.length < 5) {
            sender.sendMessage("Usage: /rbh interact <player> <x> <y> <z> [left] [sneak]");
            return;
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        int[] coordinates = parseCoordinates(args, 2);
        if (coordinates == null) {
            sender.sendMessage("Invalid coordinates");
            return;
        }
        Action action = Action.RIGHT_CLICK_BLOCK;
        boolean sneak = false;
        for (int index = 5; index < args.length; index++) {
            if (args[index].equalsIgnoreCase("left")) {
                action = Action.LEFT_CLICK_BLOCK;
            } else if (args[index].equalsIgnoreCase("sneak")) {
                sneak = true;
            }
        }
        Block block = player.getWorld().getBlockAt(coordinates[0], coordinates[1], coordinates[2]);
        boolean wasSneaking = player.isSneaking();
        if (sneak) {
            player.setSneaking(true);
        }
        PlayerInteractEvent event;
        try {
            event = new PlayerInteractEvent(player, action,
                player.getItemInHand(), block, BlockFace.UP);
            Bukkit.getPluginManager().callEvent(event);
        } finally {
            if (sneak) {
                player.setSneaking(wasSneaking);
            }
        }
        sender.sendMessage("interact " + player.getName() + " " + coordinates[0] + " " + coordinates[1] + " "
            + coordinates[2] + " block=" + block.getType().name() + " cancelled=" + event.isCancelled()
            + " useInteractedBlock=" + event.useInteractedBlock().name());
    }

    private void handleBreak(CommandSender sender, String[] args) {
        if (args.length < 5) {
            sender.sendMessage("Usage: /rbh break <player> <x> <y> <z>");
            return;
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        int[] coordinates = parseCoordinates(args, 2);
        if (coordinates == null) {
            sender.sendMessage("Invalid coordinates");
            return;
        }
        Block block = player.getWorld().getBlockAt(coordinates[0], coordinates[1], coordinates[2]);
        String originalType = block.getType().name();
        BlockBreakEvent event = new BlockBreakEvent(block, player);
        Bukkit.getPluginManager().callEvent(event);
        if (!event.isCancelled()) {
            block.setType(Material.AIR);
        }
        sender.sendMessage("break " + player.getName() + " " + coordinates[0] + " " + coordinates[1] + " "
            + coordinates[2] + " block=" + originalType + " cancelled=" + event.isCancelled()
            + " after=" + block.getType().name());
    }

    private void handleBreakExp(CommandSender sender, String[] args) {
        if (args.length < 6) {
            sender.sendMessage("Usage: /rbh breakexp <player> <x> <y> <z> <exp>");
            return;
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        int[] coordinates = parseCoordinates(args, 2);
        if (coordinates == null) {
            sender.sendMessage("Invalid coordinates");
            return;
        }
        int initialExp;
        try {
            initialExp = Integer.parseInt(args[5]);
        } catch (NumberFormatException error) {
            sender.sendMessage("Invalid exp: " + args[5]);
            return;
        }
        Block block = player.getWorld().getBlockAt(coordinates[0], coordinates[1], coordinates[2]);
        String originalType = block.getType().name();
        BlockBreakEvent event = new BlockBreakEvent(block, player);
        event.setExpToDrop(initialExp);
        Bukkit.getPluginManager().callEvent(event);
        if (!event.isCancelled()) {
            block.setType(Material.AIR);
        }
        sender.sendMessage("breakexp " + player.getName() + " " + coordinates[0] + " " + coordinates[1] + " "
            + coordinates[2] + " block=" + originalType + " cancelled=" + event.isCancelled()
            + " after=" + block.getType().name() + " expToDrop=" + event.getExpToDrop());
    }

    private void handleSignLines(CommandSender sender, String[] args) {
        if (args.length < 4) {
            sender.sendMessage("Usage: /rbh signlines <x> <y> <z>");
            return;
        }
        int[] coordinates = parseCoordinates(args, 1);
        if (coordinates == null) {
            sender.sendMessage("Invalid coordinates");
            return;
        }
        World world = resolveWorld();
        if (world == null) {
            sender.sendMessage("World not loaded");
            return;
        }
        Block block = world.getBlockAt(coordinates[0], coordinates[1], coordinates[2]);
        BlockState state = block.getState();
        String linesText = "";
        if (state instanceof Sign) {
            linesText = String.join("|", ((Sign) state).getLines());
        }
        sender.sendMessage("signlines " + coordinates[0] + " " + coordinates[1] + " " + coordinates[2]
            + " type=" + block.getType().name() + " lines=" + linesText);
    }

    private void handleStaffState(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage("Usage: /rbh staffstate <player>");
            return;
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        try {
            Object plugin = lazarusInstance();
            Object staffManager = plugin.getClass().getMethod("getStaffModeManager").invoke(plugin);
            Object vanishManager = plugin.getClass().getMethod("getVanishManager").invoke(plugin);
            boolean staff = (Boolean) staffManager.getClass().getMethod("isInStaffMode", Player.class)
                .invoke(staffManager, player);
            boolean vanished = (Boolean) vanishManager.getClass().getMethod("isVanished", Player.class)
                .invoke(vanishManager, player);
            int vanishedAmount = (Integer) vanishManager.getClass().getMethod("vanishedAmount")
                .invoke(vanishManager);
            sender.sendMessage("staffstate player=" + player.getName() + " staff=" + staff
                + " vanished=" + vanished + " vanishedCount=" + vanishedAmount
                + " gamemode=" + player.getGameMode().name());
        } catch (InvocationTargetException error) {
            Throwable cause = error.getCause() == null ? error : error.getCause();
            sender.sendMessage("staffstate error=" + cause.getClass().getSimpleName());
        } catch (ReflectiveOperationException error) {
            sender.sendMessage("staffstate reflect-error=" + error.getClass().getSimpleName());
        }
    }

    private void handleBanTime(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage("Usage: /rbh bantime <player>");
            return;
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        try {
            Object plugin = lazarusInstance();
            Object deathbanManager = plugin.getClass().getMethod("getDeathbanManager").invoke(plugin);
            int millis = (Integer) deathbanManager.getClass().getMethod("getBanTime", Player.class)
                .invoke(deathbanManager, player);
            sender.sendMessage("bantime player=" + player.getName() + " millis=" + millis);
        } catch (InvocationTargetException error) {
            Throwable cause = error.getCause() == null ? error : error.getCause();
            sender.sendMessage("bantime error=" + cause.getClass().getSimpleName());
        } catch (ReflectiveOperationException error) {
            sender.sendMessage("bantime reflect-error=" + error.getClass().getSimpleName());
        }
    }

    private void handleKill(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage("Usage: /rbh kill <player>");
            return;
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        clearLoginInvulnerability(player);
        player.setNoDamageTicks(0);
        player.damage(1000.0D);
        sender.sendMessage("killed " + player.getName());
    }

    private void handleRespawn(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage("Usage: /rbh respawn <player>");
            return;
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        if (player.isDead()) {
            player.spigot().respawn();
            sender.sendMessage("respawned " + player.getName());
            return;
        }
        player.setHealth(player.getMaxHealth());
        sender.sendMessage("healed " + player.getName());
    }

    private void handleBlockQuery(CommandSender sender, String[] args) {
        if (args.length < 4) {
            sender.sendMessage("Usage: /rbh block <x> <y> <z>");
            return;
        }
        int[] coordinates = parseCoordinates(args, 1);
        if (coordinates == null) {
            sender.sendMessage("Invalid coordinates");
            return;
        }
        World world = Bukkit.getWorld("world");
        if (world == null) {
            sender.sendMessage("World not found: world");
            return;
        }
        sender.sendMessage("block " + coordinates[0] + " " + coordinates[1] + " " + coordinates[2]
            + " type=" + world.getBlockAt(coordinates[0], coordinates[1], coordinates[2]).getType().name());
    }

    private void handleSetBlock(CommandSender sender, String[] args) {
        if (args.length < 5) {
            sender.sendMessage("Usage: /rbh setblock <x> <y> <z> <material>");
            return;
        }
        int[] coordinates = parseCoordinates(args, 1);
        if (coordinates == null) {
            sender.sendMessage("Invalid coordinates");
            return;
        }
        Material material = parseMaterial(args[4]);
        if (material == null) {
            sender.sendMessage("Unknown material: " + args[4]);
            return;
        }
        World world = Bukkit.getWorld("world");
        if (world == null) {
            sender.sendMessage("World not found: world");
            return;
        }
        Block block = world.getBlockAt(coordinates[0], coordinates[1], coordinates[2]);
        boolean raw = args.length >= 6 && args[5].equalsIgnoreCase("raw");
        if (raw) {
            block.setTypeIdAndData(material.getId(), (byte) 0, false);
        } else {
            block.setType(material);
        }
        sender.sendMessage("setblock " + coordinates[0] + " " + coordinates[1] + " " + coordinates[2]
            + " type=" + block.getType().name());
    }

    private void handleRecipes(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage("Usage: /rbh recipes <material> [data] [ingredient]");
            return;
        }
        Material material = parseMaterial(args[1]);
        if (material == null) {
            sender.sendMessage("Unknown material: " + args[1]);
            return;
        }
        int data = 0;
        if (args.length >= 3) {
            try {
                data = Integer.parseInt(args[2]);
            } catch (NumberFormatException error) {
                sender.sendMessage("Invalid data: " + args[2]);
                return;
            }
        }
        Material ingredientFilter = null;
        if (args.length >= 4) {
            ingredientFilter = parseMaterial(args[3]);
            if (ingredientFilter == null) {
                sender.sendMessage("Unknown ingredient: " + args[3]);
                return;
            }
        }
        ItemStack target = new ItemStack(material, 1, (short) data);
        List<String> lines = new ArrayList<>();
        for (Recipe recipe : Bukkit.getRecipesFor(target)) {
            if (ingredientFilter != null && !this.recipeContainsIngredient(recipe, ingredientFilter)) {
                continue;
            }
            lines.add(this.describeRecipe(recipe));
        }
        java.util.Collections.sort(lines);
        sender.sendMessage("recipes " + material.name() + " data=" + data + " count=" + lines.size());
        for (String line : lines) {
            sender.sendMessage(line);
        }
    }

    private boolean recipeContainsIngredient(Recipe recipe, Material ingredient) {
        if (recipe instanceof ShapedRecipe) {
            for (ItemStack item : ((ShapedRecipe) recipe).getIngredientMap().values()) {
                if (item != null && item.getType() == ingredient) {
                    return true;
                }
            }
        }
        if (recipe instanceof ShapelessRecipe) {
            for (ItemStack item : ((ShapelessRecipe) recipe).getIngredientList()) {
                if (item != null && item.getType() == ingredient) {
                    return true;
                }
            }
        }
        return false;
    }

    private String describeRecipe(Recipe recipe) {
        ItemStack result = recipe.getResult();
        String resultText = result == null ? "null" : result.getType().name() + "("
            + result.getDurability() + ")x" + result.getAmount();
        if (recipe instanceof ShapedRecipe) {
            ShapedRecipe shaped = (ShapedRecipe) recipe;
            TreeMap<Character, ItemStack> ingredients = new TreeMap<>();
            if (shaped.getIngredientMap() != null) {
                for (Map.Entry<Character, ItemStack> entry : shaped.getIngredientMap().entrySet()) {
                    if (entry.getKey() != null && entry.getValue() != null) {
                        ingredients.put(entry.getKey(), entry.getValue());
                    }
                }
            }
            StringBuilder builder = new StringBuilder("shaped result=").append(resultText)
                .append(" shape=").append(String.join("|", shaped.getShape())).append(" ingredients=");
            for (Map.Entry<Character, ItemStack> entry : ingredients.entrySet()) {
                builder.append(entry.getKey()).append("=").append(entry.getValue().getType().name())
                    .append(";");
            }
            return builder.toString();
        }
        if (recipe instanceof ShapelessRecipe) {
            ShapelessRecipe shapeless = (ShapelessRecipe) recipe;
            TreeMap<String, Integer> counts = new TreeMap<>();
            if (shapeless.getIngredientList() != null) {
                for (ItemStack ingredient : shapeless.getIngredientList()) {
                    if (ingredient == null) {
                        continue;
                    }
                    counts.merge(ingredient.getType().name(), 1, Integer::sum);
                }
            }
            StringBuilder builder = new StringBuilder("shapeless result=").append(resultText)
                .append(" ingredients=");
            for (Map.Entry<String, Integer> entry : counts.entrySet()) {
                builder.append(entry.getKey()).append(":").append(entry.getValue()).append(";");
            }
            return builder.toString();
        }
        return "other result=" + resultText;
    }

    private void handleLookAt(CommandSender sender, String[] args) {
        if (args.length < 5) {
            sender.sendMessage("Usage: /rbh lookat <player> <x> <y> <z>");
            return;
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        int x;
        int y;
        int z;
        try {
            x = Integer.parseInt(args[2]);
            y = Integer.parseInt(args[3]);
            z = Integer.parseInt(args[4]);
        } catch (NumberFormatException error) {
            sender.sendMessage("Invalid coordinates");
            return;
        }
        Location current = player.getLocation();
        double dx = x + 0.5D - current.getX();
        double dy = y + 0.5D - (current.getY() + player.getEyeHeight());
        double dz = z + 0.5D - current.getZ();
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        current.setYaw((float) Math.toDegrees(Math.atan2(-dx, dz)));
        current.setPitch((float) Math.toDegrees(-Math.atan2(dy, horizontal)));
        player.teleport(current);
        sender.sendMessage("lookat " + player.getName() + " " + x + " " + y + " " + z);
    }

    private void handleDrop(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage("Usage: /rbh drop <player>");
            return;
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        ItemStack hand = player.getItemInHand();
        boolean fromHand = hand != null && hand.getType() != Material.AIR;
        ItemStack item = fromHand ? hand : null;
        if (item == null) {
            for (ItemStack candidate : player.getInventory().getContents()) {
                if (candidate != null && candidate.getType() != Material.AIR) {
                    item = candidate;
                    break;
                }
            }
        }
        if (item == null) {
            sender.sendMessage("drop player=" + player.getName() + " item=NONE cancelled=true");
            return;
        }
        Item entity = player.getWorld().dropItem(player.getLocation(), item.clone());
        PlayerDropItemEvent event = new PlayerDropItemEvent(player, entity);
        Bukkit.getPluginManager().callEvent(event);
        entity.remove();
        if (!event.isCancelled()) {
            if (fromHand) {
                player.setItemInHand(null);
            } else {
                player.getInventory().removeItem(item);
            }
        }
        sender.sendMessage("drop player=" + player.getName() + " item=" + item.getType().name()
            + " cancelled=" + event.isCancelled());
    }

    private void handleFood(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage("Usage: /rbh food <player> <level>");
            return;
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        int level;
        try {
            level = Integer.parseInt(args[2]);
        } catch (NumberFormatException error) {
            sender.sendMessage("Invalid level: " + args[2]);
            return;
        }
        FoodLevelChangeEvent event = new FoodLevelChangeEvent(player, level);
        Bukkit.getPluginManager().callEvent(event);
        if (!event.isCancelled()) {
            player.setFoodLevel(event.getFoodLevel());
        }
        sender.sendMessage("food player=" + player.getName() + " level=" + level
            + " cancelled=" + event.isCancelled() + " result=" + event.getFoodLevel());
    }

    private void handleConsume(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage("Usage: /rbh consume <player> <material> [data]");
            return;
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        Material material = parseMaterial(args[2]);
        if (material == null) {
            sender.sendMessage("Unknown material: " + args[2]);
            return;
        }
        int data = 0;
        if (args.length >= 4) {
            try {
                data = Integer.parseInt(args[3]);
            } catch (NumberFormatException error) {
                sender.sendMessage("Invalid data: " + args[3]);
                return;
            }
        }
        ItemStack item = new ItemStack(material, 1, (short) data);
        PlayerItemConsumeEvent event = new PlayerItemConsumeEvent(player, item);
        Bukkit.getPluginManager().callEvent(event);
        sender.sendMessage("consume player=" + player.getName() + " material=" + material.name()
            + " data=" + data + " cancelled=" + event.isCancelled());
    }

    private void handleAttack(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage("Usage: /rbh attack <attacker> <target>");
            return;
        }
        Player attacker = Bukkit.getPlayerExact(args[1]);
        if (attacker == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        Player target = Bukkit.getPlayerExact(args[2]);
        if (target == null) {
            sender.sendMessage("Player not online: " + args[2]);
            return;
        }
        clearLoginInvulnerability(target);
        target.setNoDamageTicks(0);
        target.damage(1000.0D, attacker);
        sender.sendMessage("attack attacker=" + attacker.getName() + " target=" + target.getName());
    }

    private void handlePearl(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage("Usage: /rbh pearl <player> <launch|hit|state> [normal|fake|fast] [refund]");
            return;
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        String mode = args[2].toLowerCase(Locale.ROOT);
        if (mode.equals("state")) {
            try {
                Object timerManager = Class.forName("me.qiooip.lazarus.timer.TimerManager")
                    .getMethod("getInstance").invoke(null);
                Object timer = invokeNoArg(timerManager, "getEnderPearlTimer");
                boolean active = (Boolean) timer.getClass()
                    .getMethod("isActive", Player.class).invoke(timer, player);
                int pearls = 0;
                for (ItemStack item : player.getInventory().getContents()) {
                    if (item != null && item.getType() == Material.ENDER_PEARL) {
                        pearls += item.getAmount();
                    }
                }
                sender.sendMessage("pearl state timer=" + active
                    + " refundTag=" + player.hasMetadata("enderpearlRefund")
                    + " pearls=" + pearls);
            } catch(Exception error) {
                sender.sendMessage("pearl error=" + error.getClass().getSimpleName());
            }
            return;
        }
        if (!mode.equals("launch") && !mode.equals("hit")) {
            sender.sendMessage("Unknown pearl mode: " + mode);
            return;
        }
        org.bukkit.entity.Projectile pearl;
        try {
            pearl = createEnderPearl(player);
        } catch(Exception error) {
            Throwable cause = error.getCause() == null ? error : error.getCause();
            sender.sendMessage("pearl error=" + cause.getClass().getSimpleName());
            return;
        }
        if (mode.equals("launch")) {
            org.bukkit.event.entity.ProjectileLaunchEvent event =
                new org.bukkit.event.entity.ProjectileLaunchEvent(pearl);
            Bukkit.getPluginManager().callEvent(event);
            sender.sendMessage("pearl launch cancelled=" + event.isCancelled());
            return;
        }
        String type = args.length >= 4 ? args[3].toLowerCase(Locale.ROOT) : "normal";
        boolean refund = args.length >= 5 && args[4].equalsIgnoreCase("refund");
        if (refund) {
            try {
                Object plugin = lazarusInstance();
                player.setMetadata("enderpearlRefund",
                    new org.bukkit.metadata.FixedMetadataValue(
                        (org.bukkit.plugin.Plugin) plugin, Boolean.TRUE));
            } catch(ReflectiveOperationException error) {
                pearl.remove();
                sender.sendMessage("pearl error=" + error.getClass().getSimpleName());
                return;
            }
        }
        if (type.equals("fake")) {
            pearl.setMetadata("fakePearl",
                new org.bukkit.metadata.FixedMetadataValue(this, Boolean.TRUE));
        } else if (type.equals("fast")) {
            pearl.setMetadata("fastPearl",
                new org.bukkit.metadata.FixedMetadataValue(this, Boolean.TRUE));
        }
        org.bukkit.event.entity.ProjectileHitEvent hit =
            new org.bukkit.event.entity.ProjectileHitEvent(pearl);
        Bukkit.getPluginManager().callEvent(hit);
        sender.sendMessage("pearl hit type=" + type + " refund=" + refund);
    }

    private org.bukkit.entity.Projectile createEnderPearl(Player player) throws Exception {
        Object nmsPlayer = player.getClass().getMethod("getHandle").invoke(player);
        Object nmsWorld = player.getWorld().getClass().getMethod("getHandle").invoke(player.getWorld());
        Class<?> pearlClass = Class.forName(nmsPlayer.getClass().getPackage().getName()
            + ".EntityEnderPearl");
        java.lang.reflect.Constructor<?> constructor = null;
        for(java.lang.reflect.Constructor<?> candidate : pearlClass.getConstructors()) {
            Class<?>[] parameters = candidate.getParameterTypes();
            if (parameters.length == 2 && parameters[1].isAssignableFrom(nmsPlayer.getClass())) {
                constructor = candidate;
                break;
            }
        }
        if (constructor == null) {
            throw new IllegalStateException("missing constructor");
        }
        Object nmsPearl = constructor.newInstance(nmsWorld, nmsPlayer);
        Object bukkitEntity = nmsPearl.getClass().getMethod("getBukkitEntity").invoke(nmsPearl);
        return (org.bukkit.entity.Projectile) bukkitEntity;
    }

    private void handleAnvil(CommandSender sender, String[] args) {
        if (args.length < 5) {
            sender.sendMessage("Usage: /rbh anvil <player> <material> <enchantment> <level> [lore]");
            return;
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        Material material = parseMaterial(args[2]);
        if (material == null || material == Material.AIR) {
            sender.sendMessage("Unknown material: " + args[2]);
            return;
        }
        org.bukkit.enchantments.Enchantment enchantment =
            org.bukkit.enchantments.Enchantment.getByName(args[3].toUpperCase(Locale.ROOT));
        if (enchantment == null) {
            sender.sendMessage("Unknown enchantment: " + args[3]);
            return;
        }
        int level;
        try {
            level = Integer.parseInt(args[4]);
        } catch (NumberFormatException error) {
            sender.sendMessage("Invalid level: " + args[4]);
            return;
        }
        ItemStack item = new ItemStack(material);
        if (material == Material.ENCHANTED_BOOK) {
            ItemMeta meta = item.getItemMeta();
            ((org.bukkit.inventory.meta.EnchantmentStorageMeta) meta)
                .addStoredEnchant(enchantment, level, true);
            item.setItemMeta(meta);
        } else {
            item.addUnsafeEnchantment(enchantment, level);
        }
        if (args.length >= 6) {
            ItemMeta meta = item.getItemMeta();
            meta.setLore(Collections.singletonList(args[5]));
            item.setItemMeta(meta);
        }
        Inventory anvil = Bukkit.createInventory(null,
            org.bukkit.event.inventory.InventoryType.ANVIL);
        anvil.setItem(2, item);
        org.bukkit.inventory.InventoryView view = new AnvilView(player, anvil);
        org.bukkit.event.inventory.InventoryClickEvent event =
            new org.bukkit.event.inventory.InventoryClickEvent(view,
                org.bukkit.event.inventory.InventoryType.SlotType.RESULT, 2,
                org.bukkit.event.inventory.ClickType.LEFT,
                org.bukkit.event.inventory.InventoryAction.PICKUP_ALL);
        Bukkit.getPluginManager().callEvent(event);
        ItemStack result = view.getTopInventory().getItem(2);
        String enchants = "-";
        String stored = "-";
        String lore = "-";
        if (result != null) {
            Map<String, Integer> values = new TreeMap<>();
            for (Map.Entry<org.bukkit.enchantments.Enchantment, Integer> entry
                : result.getEnchantments().entrySet()) {
                values.put(entry.getKey().getName(), entry.getValue());
            }
            if (!values.isEmpty()) {
                List<String> parts = new ArrayList<>();
                for (Map.Entry<String, Integer> entry : values.entrySet()) {
                    parts.add(entry.getKey() + ":" + entry.getValue());
                }
                enchants = String.join(",", parts);
            }
            ItemMeta meta = result.getItemMeta();
            if (meta instanceof org.bukkit.inventory.meta.EnchantmentStorageMeta) {
                Map<String, Integer> storedValues = new TreeMap<>();
                for (Map.Entry<org.bukkit.enchantments.Enchantment, Integer> entry
                    : ((org.bukkit.inventory.meta.EnchantmentStorageMeta) meta)
                    .getStoredEnchants().entrySet()) {
                    storedValues.put(entry.getKey().getName(), entry.getValue());
                }
                if (!storedValues.isEmpty()) {
                    List<String> parts = new ArrayList<>();
                    for (Map.Entry<String, Integer> entry : storedValues.entrySet()) {
                        parts.add(entry.getKey() + ":" + entry.getValue());
                    }
                    stored = String.join(",", parts);
                }
            }
            if (meta != null && meta.hasLore() && meta.getLore() != null) {
                lore = escapeText(String.join(";", meta.getLore()));
            }
        }
        sender.sendMessage("anvil material=" + (result == null ? "-" : result.getType().name())
            + " enchants=" + enchants + " stored=" + stored + " lore=" + lore
            + " cancelled=" + event.isCancelled());
    }

    private static final class AnvilView extends org.bukkit.inventory.InventoryView {

        private final Player player;
        private final Inventory top;

        private AnvilView(Player player, Inventory top) {
            this.player = player;
            this.top = top;
        }

        @Override
        public Inventory getTopInventory() {
            return this.top;
        }

        @Override
        public Inventory getBottomInventory() {
            return this.player.getInventory();
        }

        @Override
        public org.bukkit.entity.HumanEntity getPlayer() {
            return this.player;
        }

        @Override
        public org.bukkit.event.inventory.InventoryType getType() {
            return org.bukkit.event.inventory.InventoryType.ANVIL;
        }
    }

    private void handleHealth(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage("Usage: /rbh health <player>");
            return;
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        sender.sendMessage("health player=" + player.getName() + " health="
            + player.getHealth() + " max=" + player.getMaxHealth());
    }

    private void handleDamage(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage("Usage: /rbh damage <player> <amount>");
            return;
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        double amount;
        try {
            amount = Double.parseDouble(args[2]);
        } catch (NumberFormatException error) {
            sender.sendMessage("Invalid amount: " + args[2]);
            return;
        }
        if (!Double.isFinite(amount) || amount <= 0.0D) {
            sender.sendMessage("Invalid amount: " + args[2]);
            return;
        }
        clearLoginInvulnerability(player);
        player.setNoDamageTicks(0);
        player.damage(amount, player);
        sender.sendMessage("damage player=" + player.getName() + " amount=" + amount);
    }

    private void clearLoginInvulnerability(Player player) {
        try {
            Object handle = player.getClass().getMethod("getHandle").invoke(player);
            Class<?> type = handle.getClass();
            while(type != null) {
                try {
                    java.lang.reflect.Field field = type.getDeclaredField("invulnerableTicks");
                    field.setAccessible(true);
                    field.setInt(handle, 0);
                    return;
                } catch(NoSuchFieldException error) {
                    type = type.getSuperclass();
                }
            }
        } catch(ReflectiveOperationException error) {
            throw new IllegalStateException(error);
        }
    }

    private void handleCanSee(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage("Usage: /rbh cansee <viewer> <target>");
            return;
        }
        Player viewer = Bukkit.getPlayerExact(args[1]);
        if (viewer == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        Player target = Bukkit.getPlayerExact(args[2]);
        if (target == null) {
            sender.sendMessage("Player not online: " + args[2]);
            return;
        }
        sender.sendMessage("cansee viewer=" + viewer.getName() + " target=" + target.getName()
            + " canSee=" + viewer.canSee(target));
    }

    private void handleOpenInventory(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage("Usage: /rbh openinv <player>");
            return;
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        Inventory inventory = player.getOpenInventory().getTopInventory();
        sender.sendMessage("openinv player=" + player.getName() + " name=" + inventory.getName()
            + " size=" + inventory.getSize());
        for (int slot = 0; slot < inventory.getSize(); slot++) {
            ItemStack item = inventory.getItem(slot);
            if (item == null || item.getType() == null || item.getType().name().equals("AIR")) {
                continue;
            }
            String displayName = "-";
            ItemMeta meta = item.getItemMeta();
            if (meta != null && meta.hasDisplayName()) {
                displayName = meta.getDisplayName();
            }
            sender.sendMessage("  slot=" + slot + " type=" + item.getType().name()
                + " data=" + item.getDurability() + " amount=" + item.getAmount()
                + " name=" + escapeText(displayName));
        }
    }

    private void handleSkull(CommandSender sender, String[] args) {
        if (args.length < 6) {
            sender.sendMessage("Usage: /rbh skull <player> <x> <y> <z> <owner>");
            return;
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        int[] coordinates = parseCoordinates(args, 2);
        if (coordinates == null) {
            sender.sendMessage("Invalid coordinates");
            return;
        }
        String owner = args[5];
        Block block = player.getWorld().getBlockAt(coordinates[0], coordinates[1], coordinates[2]);
        block.setType(Material.SKULL);
        BlockState state = block.getState();
        if (!(state instanceof Skull)) {
            sender.sendMessage("Not a skull block at " + coordinates[0] + " " + coordinates[1] + " " + coordinates[2]);
            return;
        }
        Skull skull = (Skull) state;
        boolean applied = skull.setOwner(owner);
        boolean persisted = false;
        try {
            java.lang.reflect.Field profileField = skull.getClass().getDeclaredField("profile");
            profileField.setAccessible(true);
            Object profile = profileField.get(skull);
            Object tileEntity = block.getWorld().getClass()
                .getMethod("getTileEntityAt", int.class, int.class, int.class)
                .invoke(block.getWorld(), coordinates[0], coordinates[1], coordinates[2]);
            if (profile != null && tileEntity != null) {
                for(java.lang.reflect.Field field : tileEntity.getClass().getDeclaredFields()) {
                    if(field.getType().isInstance(profile)) {
                        field.setAccessible(true);
                        field.set(tileEntity, profile);
                        persisted = true;
                        break;
                    }
                }
            }
        } catch(ReflectiveOperationException error) {
            persisted = false;
        }
        if (!persisted) {
            skull.update();
        }
        BlockState refreshed = block.getState();
        String refreshedOwner = refreshed instanceof Skull ? ((Skull) refreshed).getOwner() : "-";
        sender.sendMessage("skull " + coordinates[0] + " " + coordinates[1] + " " + coordinates[2]
            + " owner=" + skull.getOwner() + " applied=" + applied + " persisted=" + persisted
            + " refreshedOwner=" + refreshedOwner);
    }

    private void handleNearby(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage("Usage: /rbh nearby <player> <radius>");
            return;
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        double radius;
        try {
            radius = Double.parseDouble(args[2]);
        } catch (NumberFormatException error) {
            sender.sendMessage("Invalid radius: " + args[2]);
            return;
        }
        List<String> lines = new ArrayList<>();
        for (Entity entity : player.getNearbyEntities(radius, radius, radius)) {
            if (!(entity instanceof Item)) {
                continue;
            }
            ItemStack item = ((Item) entity).getItemStack();
            String displayName = "-";
            String owner = "-";
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                if (meta.hasDisplayName()) {
                    displayName = escapeText(meta.getDisplayName());
                }
                if (meta instanceof SkullMeta && ((SkullMeta) meta).hasOwner()) {
                    owner = ((SkullMeta) meta).getOwner();
                }
            }
            String data = item.getType() == Material.MOB_SPAWNER
                ? "-" : String.valueOf(item.getDurability());
            lines.add("type=" + item.getType().name() + ";data=" + data
                + ";amount=" + item.getAmount() + ";name=" + displayName + ";owner=" + owner);
        }
        Collections.sort(lines);
        sender.sendMessage("nearby " + player.getName() + " count=" + lines.size() + " dead=" + player.isDead()
            + " killer=" + (player.getKiller() == null ? "-" : player.getKiller().getName()));
        for (String line : lines) {
            sender.sendMessage("item " + line);
        }
    }

    private void handleLore(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage("Usage: /rbh lore <player> <slot>");
            return;
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        int slot;
        try {
            slot = Integer.parseInt(args[2]);
        } catch (NumberFormatException error) {
            sender.sendMessage("Invalid slot: " + args[2]);
            return;
        }
        if (slot < 0 || slot >= player.getInventory().getSize()) {
            sender.sendMessage("Invalid slot: " + args[2]);
            return;
        }
        ItemStack item = player.getInventory().getItem(slot);
        if (item == null || item.getType() == null || item.getType() == Material.AIR) {
            sender.sendMessage("lore player=" + player.getName() + " slot=" + slot + " type=- lore=-");
            return;
        }
        String displayName = "-";
        StringBuilder loreText = new StringBuilder("-");
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            if (meta.hasDisplayName()) {
                displayName = escapeText(meta.getDisplayName());
            }
            if (meta.hasLore() && meta.getLore() != null) {
                List<String> escaped = new ArrayList<>();
                for (String line : meta.getLore()) {
                    escaped.add(escapeText(line));
                }
                loreText.setLength(0);
                loreText.append(String.join("|", escaped));
            }
        }
        sender.sendMessage("lore player=" + player.getName() + " slot=" + slot + " type="
            + item.getType().name() + " data=" + item.getDurability() + " amount=" + item.getAmount()
            + " name=" + displayName + " lore=" + loreText);
    }

    private void handleSpawner(CommandSender sender, String[] args) {
        if (args.length < 6) {
            sender.sendMessage("Usage: /rbh spawner <player> <x> <y> <z> <entityType>");
            return;
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        int[] coordinates = parseCoordinates(args, 2);
        if (coordinates == null) {
            sender.sendMessage("Invalid coordinates");
            return;
        }
        EntityType entityType;
        try {
            entityType = EntityType.valueOf(args[5].toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException error) {
            sender.sendMessage("Invalid entity type: " + args[5]);
            return;
        }
        Block block = player.getWorld().getBlockAt(coordinates[0], coordinates[1], coordinates[2]);
        block.setType(Material.MOB_SPAWNER);
        BlockState state = block.getState();
        if (!(state instanceof CreatureSpawner)) {
            sender.sendMessage("Not a spawner block at " + coordinates[0] + " " + coordinates[1] + " " + coordinates[2]);
            return;
        }
        CreatureSpawner spawner = (CreatureSpawner) state;
        spawner.setSpawnedType(entityType);
        spawner.update();
        BlockState refreshed = block.getState();
        EntityType stored = refreshed instanceof CreatureSpawner
            ? ((CreatureSpawner) refreshed).getSpawnedType() : null;
        sender.sendMessage("spawner " + coordinates[0] + " " + coordinates[1] + " " + coordinates[2]
            + " type=" + (stored == null ? "-" : stored.name()));
    }

    private void handleSetOpen(CommandSender sender, String[] args) {
        if (args.length < 4) {
            sender.sendMessage("Usage: /rbh setopen <player> <slot> <material> [amount] [data]");
            return;
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        int slot;
        try {
            slot = Integer.parseInt(args[2]);
        } catch (NumberFormatException error) {
            sender.sendMessage("Invalid slot: " + args[2]);
            return;
        }
        Material material = parseMaterial(args[3]);
        if (material == null || material == Material.AIR) {
            sender.sendMessage("Unknown material: " + args[3]);
            return;
        }
        int amount = 1;
        if (args.length >= 5) {
            try {
                amount = Integer.parseInt(args[4]);
            } catch (NumberFormatException error) {
                sender.sendMessage("Invalid amount: " + args[4]);
                return;
            }
            if (amount <= 0) {
                sender.sendMessage("Invalid amount: " + args[4]);
                return;
            }
        }
        int data = 0;
        if (args.length >= 6) {
            try {
                data = Integer.parseInt(args[5]);
            } catch (NumberFormatException error) {
                sender.sendMessage("Invalid data: " + args[5]);
                return;
            }
            if (data < 0 || data > Short.MAX_VALUE) {
                sender.sendMessage("Invalid data: " + args[5]);
                return;
            }
        }
        Inventory inventory = player.getOpenInventory().getTopInventory();
        if (slot < 0 || slot >= inventory.getSize()) {
            sender.sendMessage("Invalid slot: " + args[2]);
            return;
        }
        inventory.setItem(slot, new ItemStack(material, amount, (short) data));
        player.updateInventory();
        sender.sendMessage("setopen player=" + player.getName() + " slot=" + slot + " type="
            + material.name() + " amount=" + amount + " data=" + data);
    }

    private void handleCloseInventory(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage("Usage: /rbh closeinv <player>");
            return;
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        Inventory inventory = player.getOpenInventory().getTopInventory();
        String name = inventory.getName();
        player.closeInventory();
        sender.sendMessage("closeinv player=" + player.getName() + " name=" + name);
    }

    private void handleHold(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage("Usage: /rbh hold <player> <slot>");
            return;
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        int slot;
        try {
            slot = Integer.parseInt(args[2]);
        } catch (NumberFormatException error) {
            sender.sendMessage("Invalid slot: " + args[2]);
            return;
        }
        if (slot < 0 || slot >= player.getInventory().getSize()) {
            sender.sendMessage("Invalid slot: " + args[2]);
            return;
        }
        ItemStack item = player.getInventory().getItem(slot);
        player.setItemInHand(item);
        player.updateInventory();
        String material = item == null ? "-" : item.getType().name();
        String displayName = "-";
        if (item != null && item.getItemMeta() != null && item.getItemMeta().hasDisplayName()) {
            displayName = escapeText(item.getItemMeta().getDisplayName());
        }
        sender.sendMessage("hold player=" + player.getName() + " slot=" + slot
            + " type=" + material + " name=" + displayName);
    }

    private void handlePlace(CommandSender sender, String[] args) {
        if (args.length < 6) {
            sender.sendMessage("Usage: /rbh place <player> <x> <y> <z> <material>");
            return;
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        int[] coordinates = parseCoordinates(args, 2);
        if (coordinates == null) {
            sender.sendMessage("Invalid coordinates");
            return;
        }
        Material material = parseMaterial(args[5]);
        if (material == null || material == Material.AIR) {
            sender.sendMessage("Unknown material: " + args[5]);
            return;
        }
        World world = player.getWorld();
        Block block = world.getBlockAt(coordinates[0], coordinates[1], coordinates[2]);
        BlockState state = block.getState();
        Material previousType = block.getType();
        byte previousData = block.getData();
        boolean placedState = args.length >= 7 && args[6].equalsIgnoreCase("placed");
        if (placedState) {
            block.setType(material);
        }
        ItemStack hand = player.getItemInHand();
        if (hand == null || hand.getType() == Material.AIR) {
            hand = new ItemStack(material);
        }
        BlockPlaceEvent event = new BlockPlaceEvent(block, state, block.getRelative(BlockFace.DOWN),
            hand, player, true);
        Bukkit.getPluginManager().callEvent(event);
        if (!event.isCancelled()) {
            block.setType(material);
        } else if (placedState) {
            block.setType(previousType);
            block.setData(previousData);
        }
        sender.sendMessage("place player=" + player.getName() + " " + coordinates[0] + " "
            + coordinates[1] + " " + coordinates[2] + " material=" + material.name()
            + " cancelled=" + event.isCancelled() + " after=" + block.getType().name());
    }

    private void handleWhere(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage("Usage: /rbh where <player>");
            return;
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        sender.sendMessage("where " + player.getName() + " " + describeLocation(player.getLocation()));
    }

    private void handleWorld(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage("Usage: /rbh world <player> <world> [x y z]");
            return;
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        World world = Bukkit.getWorld(args[2]);
        if (world == null) {
            sender.sendMessage("World not found: " + args[2]);
            return;
        }
        Location target;
        if (args.length >= 6) {
            int[] coordinates = parseCoordinates(args, 3);
            if (coordinates == null) {
                sender.sendMessage("Invalid coordinates");
                return;
            }
            target = new Location(world, coordinates[0] + 0.5D, coordinates[1],
                coordinates[2] + 0.5D, 0.0F, 0.0F);
        } else {
            target = world.getSpawnLocation().clone();
            target.setYaw(0.0F);
            target.setPitch(0.0F);
        }
        player.teleport(target);
        player.setAllowFlight(true);
        player.setFlying(true);
        sender.sendMessage("world " + player.getName() + " " + world.getName() + " "
            + target.getX() + " " + target.getY() + " " + target.getZ());
    }

    private void handleDragonHit(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage("Usage: /rbh dragonhit <player> <amount>");
            return;
        }
        Player attacker = Bukkit.getPlayerExact(args[1]);
        if (attacker == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        double amount;
        try {
            amount = Double.parseDouble(args[2]);
        } catch (NumberFormatException error) {
            sender.sendMessage("Invalid amount: " + args[2]);
            return;
        }
        LivingEntity target = null;
        double bestDistance = Double.MAX_VALUE;
        for (Entity entity : attacker.getWorld().getEntities()) {
            if (entity.getType() != EntityType.ENDER_DRAGON) continue;
            if (!(entity instanceof LivingEntity)) continue;
            if (entity.isDead()) continue;
            double distance = entity.getLocation().distanceSquared(attacker.getLocation());
            if (target == null || distance < bestDistance
                || (distance == bestDistance && entity.getEntityId() < target.getEntityId())) {
                target = (LivingEntity) entity;
                bestDistance = distance;
            }
        }
        if (target == null) {
            sender.sendMessage("dragonhit none");
            return;
        }
        try {
            Object handle = target.getClass().getMethod("getHandle").invoke(target);
            Object playerHandle = attacker.getClass().getMethod("getHandle").invoke(attacker);
            String packageName = handle.getClass().getSuperclass().getPackage().getName();
            Class<?> damageSource = Class.forName(packageName + ".DamageSource");
            Class<?> entityHuman = Class.forName(packageName + ".EntityHuman");
            Object source = damageSource.getMethod("playerAttack", entityHuman).invoke(null, playerHandle);
            Object[] children = (Object[]) handle.getClass().getField("children").get(handle);
            Object head = children[0];
            handle.getClass().getMethod("a", head.getClass(), damageSource, float.class)
                .invoke(handle, head, source, (float) amount);
        } catch (ReflectiveOperationException error) {
            sender.sendMessage("dragonhit error=" + error.getClass().getSimpleName());
            return;
        }
        sender.sendMessage("dragonhit target=" + target.getType().name());
    }

    private void handleSpawn(CommandSender sender, String[] args) {
        if (args.length < 5) {
            sender.sendMessage("Usage: /rbh spawn <type> <x> <y> <z> [keep]");
            return;
        }
        EntityType type;
        try {
            type = EntityType.valueOf(args[1].toUpperCase(java.util.Locale.ROOT));
        } catch (IllegalArgumentException error) {
            sender.sendMessage("Unknown entity type: " + args[1]);
            return;
        }
        int[] coordinates = new int[3];
        try {
            coordinates[0] = Integer.parseInt(args[2]);
            coordinates[1] = Integer.parseInt(args[3]);
            coordinates[2] = Integer.parseInt(args[4]);
        } catch (NumberFormatException error) {
            sender.sendMessage("Invalid coordinates");
            return;
        }
        World world = Bukkit.getWorld("world");
        if (world == null) {
            sender.sendMessage("World not found: world");
            return;
        }
        Location location = new Location(world, coordinates[0] + 0.5D, coordinates[1],
            coordinates[2] + 0.5D);
        Entity entity = world.spawnEntity(location, type);
        boolean alive = entity != null && !entity.isDead();
        String resultType = entity == null ? "null" : entity.getType().name();
        boolean keep = args.length >= 6 && args[5].equalsIgnoreCase("keep");
        if (alive && !keep) {
            entity.remove();
        }
        sender.sendMessage("spawn type=" + type.name() + " entity=" + resultType
            + " alive=" + alive + " kept=" + (alive && keep));
    }

    private void handleEntityCount(CommandSender sender, String[] args) {
        if (args.length < 4) {
            sender.sendMessage("Usage: /rbh entitycount <player> <radius> <type>");
            return;
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        double radius;
        try {
            radius = Double.parseDouble(args[2]);
        } catch (NumberFormatException error) {
            sender.sendMessage("Invalid radius: " + args[2]);
            return;
        }
        EntityType type;
        try {
            type = EntityType.valueOf(args[3].toUpperCase(java.util.Locale.ROOT));
        } catch (IllegalArgumentException error) {
            sender.sendMessage("Unknown entity type: " + args[3]);
            return;
        }
        int count = 0;
        for (Entity entity : player.getNearbyEntities(radius, radius, radius)) {
            if (!entity.isDead() && entity.getType() == type) {
                count++;
            }
        }
        sender.sendMessage("entitycount player=" + player.getName() + " type=" + type.name()
            + " count=" + count);
    }

    private void handleRankAnnounce(CommandSender sender) {
        try {
            Object plugin = Class.forName("me.qiooip.lazarus.Lazarus")
                .getMethod("getInstance").invoke(null);
            try {
                Class<?> legacyClass = Class.forName(
                    "me.qiooip.lazarus.handlers.rank.RankAnnouncerHandler");
                Object manager = getField(plugin, "handlerManager");
                Object handler = manager.getClass().getMethod("getHandler", Class.class)
                    .invoke(manager, legacyClass);
                if (handler != null) {
                    java.lang.reflect.Method method = handler.getClass()
                        .getDeclaredMethod("sendRankAnnouncementMessage");
                    method.setAccessible(true);
                    method.invoke(handler);
                    sender.sendMessage("rankannounce active=true result=sent");
                } else {
                    sender.sendMessage("rankannounce active=false result=skipped");
                }
                return;
            } catch(ClassNotFoundException legacyMissing) {
                Object module = getField(plugin, "rankAnnouncerModule");
                boolean active = (Boolean) module.getClass().getMethod("isActive")
                    .invoke(module);
                if (active) {
                    module.getClass().getMethod("announceNow").invoke(module);
                }
                sender.sendMessage("rankannounce active=" + active
                    + " result=" + (active ? "sent" : "skipped"));
            }
        } catch(Exception error) {
            sender.sendMessage("rankannounce error=" + error.getClass().getSimpleName());
        }
    }

    private void handleEotw(CommandSender sender) {
        try {
            Object plugin = Class.forName("me.qiooip.lazarus.Lazarus")
                .getMethod("getInstance").invoke(null);
            Object handler = plugin.getClass().getMethod("getEotwHandler").invoke(plugin);
            boolean active = (Boolean) invokeNoArg(handler, "isActive");
            Object timerManager = Class.forName("me.qiooip.lazarus.timer.TimerManager")
                .getMethod("getInstance").invoke(null);
            Object eotwTimer = invokeNoArg(timerManager, "getEotwTimer");
            boolean timerActive = (Boolean) invokeNoArg(eotwTimer, "isActive");
            Object kothManager = plugin.getClass().getMethod("getKothManager").invoke(plugin);
            Object runningKoth = kothManager.getClass()
                .getMethod("getRunningKoth", String.class).invoke(kothManager, "EOTW");
            Object factionsManager = Class.forName("me.qiooip.lazarus.factions.FactionsManager")
                .getMethod("getInstance").invoke(null);
            Object spawn = factionsManager.getClass()
                .getMethod("getFactionByName", String.class).invoke(factionsManager, "Spawn");
            boolean spawnSafezone = spawn != null
                && (Boolean) invokeNoArg(spawn, "isSafezone");
            boolean spawnDeathban = spawn != null
                && (Boolean) invokeNoArg(spawn, "isDeathban");
            sender.sendMessage("eotw active=" + active + " timer=" + timerActive
                + " koth=" + (runningKoth != null));
            sender.sendMessage("eotw spawn safezone=" + spawnSafezone
                + " deathban=" + spawnDeathban);
            Map<?, ?> factions = (Map<?, ?>) factionsManager.getClass()
                .getMethod("getFactions").invoke(factionsManager);
            Map<String, Object[]> playerFactions = new TreeMap<>();
            for(Object faction : factions.values()) {
                try {
                    Method dtrMethod = faction.getClass().getMethod("getDtr");
                    Method raidableMethod = faction.getClass().getMethod("isRaidable");
                    String name = String.valueOf(invokeNoArg(faction, "getName"));
                    playerFactions.put(name, new Object[] {
                        dtrMethod.invoke(faction), raidableMethod.invoke(faction)
                    });
                } catch(NoSuchMethodException ignored) {
                }
            }
            List<String> factionLines = new ArrayList<>();
            for(Map.Entry<String, Object[]> entry : playerFactions.entrySet()) {
                double dtr = ((Number) entry.getValue()[0]).doubleValue();
                factionLines.add(entry.getKey() + "(dtr="
                    + String.format(Locale.ROOT, "%.2f", dtr)
                    + ",raidable=" + entry.getValue()[1] + ")");
            }
            sender.sendMessage("factions " + (factionLines.isEmpty()
                ? "none" : String.join(", ", factionLines)));
            Object pvpTimer = invokeNoArg(timerManager, "getPvpProtTimer");
            Method pvpActive = pvpTimer.getClass().getMethod("isActive", Player.class);
            Map<String, Boolean> pvpStates = new TreeMap<>();
            for(Player player : Bukkit.getOnlinePlayers()) {
                pvpStates.put(player.getName(),
                    (Boolean) pvpActive.invoke(pvpTimer, player));
            }
            List<String> pvpLines = new ArrayList<>();
            for(Map.Entry<String, Boolean> entry : pvpStates.entrySet()) {
                pvpLines.add(entry.getKey() + "=" + entry.getValue());
            }
            sender.sendMessage("pvp " + (pvpLines.isEmpty()
                ? "none" : String.join(", ", pvpLines)));
        } catch(Exception error) {
            sender.sendMessage("eotw error=" + error.getClass().getSimpleName());
        }
    }

    private void handleEotwStart(CommandSender sender) {
        try {
            Object plugin = Class.forName("me.qiooip.lazarus.Lazarus")
                .getMethod("getInstance").invoke(null);
            Object handler = plugin.getClass().getMethod("getEotwHandler").invoke(plugin);
            handler.getClass().getMethod("startEotw", int.class).invoke(handler, 0);
            sender.sendMessage("eotwstart done");
        } catch(Exception error) {
            sender.sendMessage("eotwstart error=" + error.getClass().getSimpleName());
        }
    }

    private void handleStack(CommandSender sender, String[] args) {
        if (args.length < 5) {
            sender.sendMessage("Usage: /rbh stack <type> <x> <y> <z>");
            return;
        }
        EntityType type;
        try {
            type = EntityType.valueOf(args[1].toUpperCase(java.util.Locale.ROOT));
        } catch (IllegalArgumentException error) {
            sender.sendMessage("Unknown entity type: " + args[1]);
            return;
        }
        int[] coordinates = new int[3];
        try {
            coordinates[0] = Integer.parseInt(args[2]);
            coordinates[1] = Integer.parseInt(args[3]);
            coordinates[2] = Integer.parseInt(args[4]);
        } catch (NumberFormatException error) {
            sender.sendMessage("Invalid coordinates");
            return;
        }
        World world = Bukkit.getWorld("world");
        if (world == null) {
            sender.sendMessage("World not found: world");
            return;
        }
        Location location = new Location(world, coordinates[0] + 0.5D, coordinates[1],
            coordinates[2] + 0.5D);
        Entity spawned = world.spawnEntity(location, type);
        if (!(spawned instanceof org.bukkit.entity.LivingEntity)) {
            if (spawned != null) {
                spawned.remove();
            }
            sender.sendMessage("stack type=" + type.name() + " living=false");
            return;
        }
        org.bukkit.event.entity.CreatureSpawnEvent event =
            new org.bukkit.event.entity.CreatureSpawnEvent(
                (org.bukkit.entity.LivingEntity) spawned,
                org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NATURAL);
        Bukkit.getPluginManager().callEvent(event);
        sender.sendMessage("stack type=" + type.name() + " cancelled=" + event.isCancelled()
            + " spawnedAlive=" + !spawned.isDead());
    }

    private void handleLiving(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage("Usage: /rbh living <player> <radius>");
            return;
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        double radius;
        try {
            radius = Double.parseDouble(args[2]);
        } catch (NumberFormatException error) {
            sender.sendMessage("Invalid radius: " + args[2]);
            return;
        }
        List<String> lines = new ArrayList<>();
        for (Entity entity : player.getNearbyEntities(radius, radius, radius)) {
            if (!(entity instanceof org.bukkit.entity.LivingEntity)) {
                continue;
            }
            org.bukkit.entity.LivingEntity living = (org.bukkit.entity.LivingEntity) entity;
            String name = living.getCustomName() == null ? "-" : escapeText(living.getCustomName());
            lines.add("living type=" + entity.getType().name() + ";name=" + name
                + ";visible=" + living.isCustomNameVisible() + ";dead=" + entity.isDead());
        }
        Collections.sort(lines);
        sender.sendMessage("living player=" + player.getName() + " count=" + lines.size());
        for (String line : lines) {
            sender.sendMessage(line);
        }
    }

    private void handleKillLiving(CommandSender sender, String[] args) {
        if (args.length < 4) {
            sender.sendMessage("Usage: /rbh killliving <player> <radius> <type>");
            return;
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        double radius;
        try {
            radius = Double.parseDouble(args[2]);
        } catch (NumberFormatException error) {
            sender.sendMessage("Invalid radius: " + args[2]);
            return;
        }
        EntityType type;
        try {
            type = EntityType.valueOf(args[3].toUpperCase(java.util.Locale.ROOT));
        } catch (IllegalArgumentException error) {
            sender.sendMessage("Unknown entity type: " + args[3]);
            return;
        }
        org.bukkit.entity.LivingEntity target = null;
        for (Entity entity : player.getNearbyEntities(radius, radius, radius)) {
            if (!(entity instanceof org.bukkit.entity.LivingEntity)) {
                continue;
            }
            if (entity.getType() != type || entity.isDead()) {
                continue;
            }
            if (target == null || entity.getEntityId() < target.getEntityId()) {
                target = (org.bukkit.entity.LivingEntity) entity;
            }
        }
        if (target == null) {
            sender.sendMessage("killliving type=" + type.name() + " found=false");
            return;
        }
        target.damage(1000.0D);
        sender.sendMessage("killliving type=" + type.name() + " found=true dead="
            + target.isDead());
    }

    private void handleVehicle(CommandSender sender, String[] args) {
        if (args.length < 6) {
            sender.sendMessage("Usage: /rbh vehicle <player> <enter|exit> <x> <y> <z>");
            return;
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        String action = args[2].toLowerCase(java.util.Locale.ROOT);
        if (!action.equals("enter") && !action.equals("exit")) {
            sender.sendMessage("Invalid action: " + args[2]);
            return;
        }
        int[] coordinates = new int[3];
        try {
            coordinates[0] = Integer.parseInt(args[3]);
            coordinates[1] = Integer.parseInt(args[4]);
            coordinates[2] = Integer.parseInt(args[5]);
        } catch (NumberFormatException error) {
            sender.sendMessage("Invalid coordinates");
            return;
        }
        World world = Bukkit.getWorld("world");
        if (world == null) {
            sender.sendMessage("World not found: world");
            return;
        }
        Location location = new Location(world, coordinates[0] + 0.5D, coordinates[1],
            coordinates[2] + 0.5D);
        Entity spawned = world.spawnEntity(location, EntityType.MINECART);
        if (!(spawned instanceof org.bukkit.entity.Minecart)) {
            if (spawned != null) {
                spawned.remove();
            }
            sender.sendMessage("vehicle action=" + action + " vehicle=null alive=false");
            return;
        }
        org.bukkit.entity.Minecart minecart = (org.bukkit.entity.Minecart) spawned;
        boolean wasSneaking = player.isSneaking();
        boolean cancelled;
        if (action.equals("enter")) {
            player.setSneaking(true);
            org.bukkit.event.vehicle.VehicleEnterEvent event =
                new org.bukkit.event.vehicle.VehicleEnterEvent(minecart, player);
            Bukkit.getPluginManager().callEvent(event);
            player.setSneaking(wasSneaking);
            cancelled = event.isCancelled();
        } else {
            org.bukkit.event.vehicle.VehicleExitEvent event =
                new org.bukkit.event.vehicle.VehicleExitEvent(minecart, player);
            Bukkit.getPluginManager().callEvent(event);
            cancelled = event.isCancelled();
        }
        minecart.remove();
        sender.sendMessage("vehicle action=" + action + " player=" + player.getName()
            + " vehicle=MINECART alive=true cancelled=" + cancelled
            + " where=" + describeLocation(player.getLocation()));
    }

    private void handlePortal(CommandSender sender, String[] args) {
        if (args.length < 9) {
            sender.sendMessage("Usage: /rbh portal <player> <cause> <fromX> <fromY> <fromZ> <toX> <toY> <toZ>");
            return;
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            sender.sendMessage("Player not online: " + args[1]);
            return;
        }
        org.bukkit.event.player.PlayerTeleportEvent.TeleportCause cause;
        try {
            cause = org.bukkit.event.player.PlayerTeleportEvent.TeleportCause
                .valueOf(args[2].toUpperCase(java.util.Locale.ROOT));
        } catch (IllegalArgumentException error) {
            sender.sendMessage("Invalid cause: " + args[2]);
            return;
        }
        int[] from = new int[3];
        int[] to = new int[3];
        try {
            from[0] = Integer.parseInt(args[3]);
            from[1] = Integer.parseInt(args[4]);
            from[2] = Integer.parseInt(args[5]);
            to[0] = Integer.parseInt(args[6]);
            to[1] = Integer.parseInt(args[7]);
            to[2] = Integer.parseInt(args[8]);
        } catch (NumberFormatException error) {
            sender.sendMessage("Invalid coordinates");
            return;
        }
        World world = Bukkit.getWorld("world");
        if (world == null) {
            sender.sendMessage("World not found: world");
            return;
        }
        Location fromLocation = new Location(world, from[0], from[1], from[2]);
        Location toLocation = new Location(world, to[0], to[1], to[2]);
        org.bukkit.event.player.PlayerPortalEvent event =
            new org.bukkit.event.player.PlayerPortalEvent(player, fromLocation, toLocation,
                null, cause);
        Bukkit.getPluginManager().callEvent(event);
        sender.sendMessage("portal player=" + player.getName() + " cause=" + cause.name()
            + " cancelled=" + event.isCancelled() + " travelAgent=" + event.useTravelAgent()
            + " to=" + describeLocation(event.getTo()));
    }

    private void handleHolograms(CommandSender sender, String[] args) {
        if (args.length < 2 || args[1].equalsIgnoreCase("dump")) {
            dumpHolograms(sender);
            return;
        }
        if (args[1].equalsIgnoreCase("update")) {
            if (args.length < 5) {
                sender.sendMessage("Usage: /rbh holo update <type> <name> <value>");
                return;
            }
            updateLeaderboard(sender, args[2], args[3], parseInteger(args[4]));
            return;
        }
        sender.sendMessage("Unknown holo command: " + args[1]);
    }

    private void dumpHolograms(CommandSender sender) {
        try {
            Object plugin = lazarusInstance();
            Object manager = plugin.getClass().getMethod("getHologramManager").invoke(plugin);
            Object result = manager == null ? null : manager.getClass().getMethod("getHolograms").invoke(manager);
            if (result == null) {
                sender.sendMessage("holo list=null");
                return;
            }
            List<?> holograms = (List<?>) result;
            sender.sendMessage("holo count=" + holograms.size());
            for (Object hologram : holograms) {
                dumpHologram(sender, hologram);
            }
        } catch (InvocationTargetException error) {
            Throwable cause = error.getCause() == null ? error : error.getCause();
            sender.sendMessage("holo error=" + cause.getClass().getSimpleName());
        } catch (ReflectiveOperationException error) {
            sender.sendMessage("holo reflect-error=" + error.getClass().getSimpleName());
        }
    }

    private void dumpHologram(CommandSender sender, Object hologram) throws ReflectiveOperationException {
        String type = hologram.getClass().getSimpleName();
        Object id = invokeNoArg(hologram, "getId");
        Object location = invokeNoArg(hologram, "getLocation");
        String line = "holo id=" + id + " type=" + type + " location=" + describeLocation((Location) location);
        if (type.equals("StaticHologram")) {
            Object lines = invokeNoArg(hologram, "getLines");
            line += " lines=" + ((List<?>) lines).size();
            sender.sendMessage(line);
            List<?> values = (List<?>) lines;
            for (int index = 0; index < values.size(); index++) {
                sender.sendMessage("  line[" + index + "]=" + escapeText(String.valueOf(values.get(index))));
            }
        } else {
            Object leaderboardType = getField(hologram, "leaderboardType");
            line += " lines=null leaderboardType=" + (leaderboardType == null ? "null" : ((Enum<?>) leaderboardType).name());
            sender.sendMessage(line);
        }
        List<?> entries = (List<?>) invokeNoArg(hologram, "getEntries");
        for (int index = 0; index < entries.size(); index++) {
            Object entry = entries.get(index);
            Object message = invokeNoArg(entry, "getMessage");
            Object entryLocation = invokeNoArg(entry, "getLocation");
            sender.sendMessage("  entry[" + index + "] message=" + escapeText(String.valueOf(message))
                + " location=" + describeLocation((Location) entryLocation));
        }
    }

    private void updateLeaderboard(CommandSender sender, String hologramType, String name, int value) {
        if (value == Integer.MIN_VALUE) {
            sender.sendMessage("holo update invalid");
            return;
        }
        try {
            boolean playerType = hologramType.toLowerCase(Locale.ROOT).startsWith("player");
            String prefix = playerType ? "player" : "faction";
            String suffix = hologramType.substring(prefix.length());
            String enumClass = "me.qiooip.lazarus.handlers.leaderboard.type."
                + (playerType ? "PlayerLeaderboardType" : "FactionLeaderboardType");
            Object leaderboardType = Class.forName(enumClass).getMethod("getByName", String.class).invoke(null, suffix);
            if (leaderboardType == null) {
                sender.sendMessage("holo update unknown-type=" + hologramType);
                return;
            }
            Object leaderboard = leaderboardType.getClass().getMethod("getLeaderboard").invoke(leaderboardType);
            UUID key = UUID.nameUUIDFromBytes(("rbh:" + name).getBytes(StandardCharsets.UTF_8));
            boolean found = false;
            for (Object entry : (Iterable<?>) leaderboard) {
                Object entryName = invokeNoArg(entry, "getName");
                if (String.valueOf(entryName).equalsIgnoreCase(name)) {
                    key = (UUID) invokeNoArg(entry, "getKey");
                    found = true;
                    break;
                }
            }
            Object plugin = lazarusInstance();
            Object handler = plugin.getClass().getMethod("getLeaderboardHandler").invoke(plugin);
            Class<?> typeInterface = Class.forName("me.qiooip.lazarus.handlers.leaderboard.type.LeaderboardType");
            Method update = handler.getClass().getDeclaredMethod("updateCacheValue", typeInterface,
                UUID.class, String.class, int.class);
            update.setAccessible(true);
            update.invoke(handler, leaderboardType, key, name, value);
            sender.sendMessage("holo update type=" + hologramType + " name=" + name + " value=" + value
                + " found=" + found);
        } catch (InvocationTargetException error) {
            Throwable cause = error.getCause() == null ? error : error.getCause();
            sender.sendMessage("holo update error=" + cause.getClass().getSimpleName());
        } catch (ReflectiveOperationException error) {
            sender.sendMessage("holo update reflect-error=" + error.getClass().getSimpleName());
        }
    }

    private Object lazarusInstance() throws ReflectiveOperationException {
        Class<?> lazarus = Class.forName("me.qiooip.lazarus.Lazarus");
        return lazarus.getMethod("getInstance").invoke(null);
    }

    private static Object invokeNoArg(Object target, String methodName) throws ReflectiveOperationException {
        return target.getClass().getMethod(methodName).invoke(target);
    }

    private static Object getField(Object target, String fieldName) throws ReflectiveOperationException {
        Class<?> type = target.getClass();
        while (type != null) {
            try {
                java.lang.reflect.Field field = type.getDeclaredField(fieldName);
                field.setAccessible(true);
                return field.get(target);
            } catch (NoSuchFieldException error) {
                type = type.getSuperclass();
            }
        }
        throw new NoSuchFieldException(fieldName);
    }

    private static String describeLocation(Location location) {
        if (location == null) {
            return "null";
        }
        String world = location.getWorld() == null ? "null" : location.getWorld().getName();
        return String.format(Locale.ROOT, "%s:%.3f,%.3f,%.3f", world, location.getX(), location.getY(),
            location.getZ());
    }

    private static String escapeText(String text) {
        return text.replace("\\", "\\\\").replace("\u00a7", "\\u00A7").replace("\n", "\\n");
    }

    private int parseInteger(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException error) {
            return Integer.MIN_VALUE;
        }
    }

    private int[] parseCoordinates(String[] args, int start) {
        try {
            return new int[] {
                Integer.parseInt(args[start]),
                Integer.parseInt(args[start + 1]),
                Integer.parseInt(args[start + 2])
            };
        } catch (NumberFormatException error) {
            return null;
        }
    }

    private String[] parseSignLines(String[] args, int start, boolean raw) {
        String value = String.join(" ", Arrays.copyOfRange(args, start, args.length));
        String[] parts = value.split("\\|", -1);
        if (parts.length != 4) {
            return null;
        }
        if (raw) {
            return parts;
        }
        for (int index = 0; index < parts.length; index++) {
            parts[index] = ChatColor.translateAlternateColorCodes('&', parts[index]);
        }
        return parts;
    }

    private Material parseMaterial(String token) {
        Material material = null;
        try {
            material = Material.matchMaterial(token);
        } catch (RuntimeException error) {
            material = null;
        }
        if (material != null) {
            return material;
        }
        try {
            return Material.valueOf(token.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException error) {
            return null;
        }
    }

    private World resolveWorld() {
        World world = Bukkit.getWorld("world");
        if (world != null) {
            return world;
        }
        List<World> worlds = Bukkit.getWorlds();
        if (worlds.isEmpty()) {
            return null;
        }
        return worlds.get(0);
    }

    private List<String> onlineNames() {
        List<String> names = new ArrayList<>();
        for (Player player : Bukkit.getOnlinePlayers()) {
            names.add(player.getName());
        }
        return names;
    }
}
