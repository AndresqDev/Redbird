package me.qiooip.lazarus.modules.spawnteleport.bukkit.command;

import me.qiooip.lazarus.modules.spawnteleport.api.SpawnTeleportApi;
import me.qiooip.lazarus.modules.spawnteleport.api.SpawnTeleportMessage;
import me.qiooip.lazarus.modules.spawnteleport.api.SpawnTeleportMessages;
import me.qiooip.lazarus.modules.spawnteleport.api.SpawnTeleportSettings;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.Location;
import org.bukkit.World.Environment;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public final class SpawnCommandHandler implements CommandHandler {

    private static final String STAFF_PERMISSION = "lazarus.spawn";

    private final SpawnTeleportApi api;
    private final SpawnTeleportSettings settings;
    private final SpawnTeleportMessages messages;

    public SpawnCommandHandler(
        SpawnTeleportApi api,
        SpawnTeleportSettings settings,
        SpawnTeleportMessages messages
    ) {
        this.api = api;
        this.settings = settings;
        this.messages = messages;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(sender instanceof ConsoleCommandSender) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(
                SpawnTeleportMessage.COMMANDS_FOR_PLAYERS_ONLY));
            return true;
        }

        Player player = (Player) sender;

        if(player.hasPermission(STAFF_PERMISSION)) {
            this.teleportStaffToSpawn(player, args);
            return true;
        }

        if(this.settings.kitmapModeEnabled()) {
            this.api.startKitmapSpawnTeleport(player);
        } else {
            this.api.startSpawnCreditsTeleport(player);
        }
        return true;
    }

    private void teleportStaffToSpawn(Player player, String[] args) {
        Environment environment = this.getWorldEnvironment(args);
        String worldName = this.settings.worldName(environment);
        Location spawn = this.settings.worldSpawn(environment);

        if(spawn == null) {
            player.sendMessage(this.messages.prefix() + this.messages.message(
                SpawnTeleportMessage.SPAWN_DOESNT_EXIST).replace("<world>", worldName));
            return;
        }

        if(player.teleport(spawn)) {
            player.sendMessage(this.messages.prefix() + this.messages.message(
                SpawnTeleportMessage.SPAWN_TELEPORTED).replace("<world>", worldName));
        }
    }

    private Environment getWorldEnvironment(String[] args) {
        if(args.length == 0) {
            return Environment.NORMAL;
        }

        switch(args[0].toLowerCase()) {
            case "nether": return Environment.NETHER;
            case "end": return Environment.THE_END;
            default: return Environment.NORMAL;
        }
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        return null;
    }
}
