package me.qiooip.lazarus.modules.staffcommands.bukkit.command;

import me.qiooip.lazarus.modules.staffcommands.api.StaffFormatting;
import me.qiooip.lazarus.modules.staffcommands.api.StaffMessages;
import me.qiooip.lazarus.modules.staffcommands.api.StaffWorld;
import org.bukkit.Location;
import org.bukkit.World.Environment;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Objects;

public final class ExitCommandHandler extends StaffCommand {

    private final StaffFormatting formatting;
    private final StaffWorld world;

    public ExitCommandHandler(
        StaffMessages messages,
        StaffFormatting formatting,
        StaffWorld world
    ) {
        super(messages, "lazarus.exit", true);
        this.formatting = Objects.requireNonNull(formatting, "formatting");
        this.world = Objects.requireNonNull(world, "world");
    }

    @Override
    protected void executeCommand(CommandSender sender, String[] args) {
        Player player = (Player) sender;
        this.teleportToExit(player, args);
    }

    private void teleportToExit(Player player, String[] args) {
        Environment environment = this.getWorldEnvironment(args);
        String worldName = this.formatting.worldName(environment);
        Location exit = this.world.worldExit(environment);

        if(exit == null) {
            player.sendMessage(this.messages.prefix() + this.messages.exitDoesntExist()
                .replace("<world>", worldName));
            return;
        }

        if(player.teleport(exit)) {
            player.sendMessage(this.messages.prefix() + this.messages.exitTeleported()
                .replace("<world>", worldName));
        }
    }

    private Environment getWorldEnvironment(String[] args) {
        if(args.length == 0) {
            return Environment.THE_END;
        }

        if(args[0].equalsIgnoreCase("nether")) {
            return Environment.NETHER;
        } else {
            return Environment.THE_END;
        }
    }
}
