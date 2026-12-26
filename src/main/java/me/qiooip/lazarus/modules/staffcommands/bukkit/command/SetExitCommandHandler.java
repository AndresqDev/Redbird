package me.qiooip.lazarus.modules.staffcommands.bukkit.command;

import me.qiooip.lazarus.modules.staffcommands.api.StaffFormatting;
import me.qiooip.lazarus.modules.staffcommands.api.StaffMessages;
import me.qiooip.lazarus.modules.staffcommands.api.StaffWorld;
import org.bukkit.Location;
import org.bukkit.World.Environment;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Objects;

public final class SetExitCommandHandler extends StaffCommand {

    private final StaffFormatting formatting;
    private final StaffWorld world;

    public SetExitCommandHandler(
        StaffMessages messages,
        StaffFormatting formatting,
        StaffWorld world
    ) {
        super(messages, "lazarus.setexit", true);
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
            case "nether":
                this.setExit(player, Environment.NETHER, "NETHER");
                return;
            case "end": {
                this.setExit(player, Environment.THE_END, "END");
                return;
            }
            default: this.sendUsage(player);
        }
    }

    private void setExit(Player player, Environment environment, String world) {
        Location location = player.getLocation();
        this.world.setWorldExit(environment, location);
        this.world.fireExitSet(player, environment, location);

        String worldName = this.formatting.worldName(player.getWorld());
        int x = location.getBlockX();
        int y = location.getBlockY();
        int z = location.getBlockZ();

        player.sendMessage(this.messages.prefix() + this.messages.setExitExitSet()
            .replace("<worldName>", this.formatting.capitalize(world.toLowerCase()))
            .replace("<world>", worldName)
            .replace("<x>", String.valueOf(x))
            .replace("<y>", String.valueOf(y))
            .replace("<z>", String.valueOf(z)));

        this.world.saveExit(world, location);
    }

    private void sendUsage(Player player) {
        for(String line : this.messages.setExitUsage()) {
            player.sendMessage(line);
        }
    }
}
