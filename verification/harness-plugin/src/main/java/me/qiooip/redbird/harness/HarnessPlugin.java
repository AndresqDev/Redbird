package me.qiooip.redbird.harness;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.permissions.PermissionAttachment;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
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
            sender.sendMessage("Usage: /rbh <perm|run|online|inventory|tp|clear|has>");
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
        if (args[0].equalsIgnoreCase("inventory")) {
            handleInventory(sender, args);
            return true;
        }
        if (args[0].equalsIgnoreCase("tp")) {
            handleTeleport(sender, args);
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

    private List<String> onlineNames() {
        List<String> names = new ArrayList<>();
        for (Player player : Bukkit.getOnlinePlayers()) {
            names.add(player.getName());
        }
        return names;
    }
}
