package me.qiooip.redbird.harness;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.permissions.PermissionAttachment;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class HarnessPlugin extends JavaPlugin {

    private final Map<UUID, List<PermissionAttachment>> attachments = new HashMap<>();

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage("Usage: /rbh <perm|run|online>");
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
        sender.sendMessage("Unknown harness command: " + args[0]);
        return true;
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

    private List<String> onlineNames() {
        List<String> names = new ArrayList<>();
        for (Player player : Bukkit.getOnlinePlayers()) {
            names.add(player.getName());
        }
        return names;
    }
}
