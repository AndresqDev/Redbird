package me.qiooip.lazarus.modules.staffcommands.bukkit.command;

import me.qiooip.lazarus.modules.staffcommands.api.StaffFormatting;
import me.qiooip.lazarus.modules.staffcommands.api.StaffMessages;
import me.qiooip.lazarus.modules.staffcommands.api.StaffWorld;
import org.bukkit.Location;
import org.bukkit.World.Environment;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Objects;

public final class SetSpawnCommandHandler extends StaffCommand {

    private final StaffFormatting formatting;
    private final StaffWorld world;

    public SetSpawnCommandHandler(
        StaffMessages messages,
        StaffFormatting formatting,
        StaffWorld world
    ) {
        super(messages, "lazarus.setspawn", true);
        this.formatting = Objects.requireNonNull(formatting, "formatting");
        this.world = Objects.requireNonNull(world, "world");
    }

    @Override
    protected void executeCommand(CommandSender sender, String[] args) {
        Player player = (Player) sender;

        if(args.length == 0) {
            this.sendUsage(player);
            return;
        }

        switch(args[0].toLowerCase()) {
            case "world": {
                this.setSpawn(player, Environment.NORMAL, "WORLD");
                return;
            }
            case "nether": {
                this.setSpawn(player, Environment.NETHER, "NETHER");
                return;
            }
            case "end": {
                this.setSpawn(player, Environment.THE_END, "END");
                return;
            }
            default: this.sendUsage(player);
        }
    }

    private void setSpawn(Player player, Environment environment, String world) {
        if(player.getWorld().getEnvironment() != environment) {
            player.sendMessage(this.messages.prefix() + this.messages.setSpawnNotInWorld()
                .replace("<world>", this.formatting.capitalize(world.toLowerCase()))
                .replace("<world>", world.toLowerCase()));
            return;
        }

        Location location = player.getLocation();

        this.world.setWorldSpawn(environment, location);
        this.world.fireSpawnSet(player, environment, location);

        int x = location.getBlockX();
        int y = location.getBlockY();
        int z = location.getBlockZ();

        player.sendMessage(this.messages.prefix() + this.messages.setSpawnSpawnSet()
            .replace("<world>", this.formatting.capitalize(world.toLowerCase()))
            .replace("<x>", String.valueOf(x))
            .replace("<y>", String.valueOf(y))
            .replace("<z>", String.valueOf(z)));

        this.world.saveSpawn(world, location);
    }

    private void sendUsage(Player player) {
        for(String line : this.messages.setSpawnUsage()) {
            player.sendMessage(line);
        }
    }
}
