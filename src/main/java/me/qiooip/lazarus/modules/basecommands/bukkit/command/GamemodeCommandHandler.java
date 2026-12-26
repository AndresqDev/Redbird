package me.qiooip.lazarus.modules.basecommands.bukkit.command;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandMessage;
import me.qiooip.lazarus.modules.basecommands.bukkit.BaseCommandsContext;
import org.bukkit.GameMode;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class GamemodeCommandHandler extends BaseCommandHandler {

    public GamemodeCommandHandler(BaseCommandsContext context) {
        super(context, "lazarus.gamemode", false);
    }

    @Override
    protected void handle(CommandSender sender, String[] args) {
        if(args.length != 1 && args.length != 2) {
            sender.sendMessage(this.message(BaseCommandMessage.GAMEMODE_USAGE));
            return;
        }

        if(args.length == 1) {
            if(!this.checkConsoleSender(sender)) return;

            Player player = (Player) sender;
            String gamemode = this.getGamemodeName(args[0]);

            if(gamemode == null) {
                player.sendMessage(this.message(BaseCommandMessage.GAMEMODE_INVALID_GAMEMODE));
                return;
            }

            player.setGameMode(GameMode.valueOf(gamemode));
            player.sendMessage(this.message(BaseCommandMessage.GAMEMODE_MESSAGE_SELF,
                "<gamemode>", gamemode.toLowerCase()));
            return;
        }

        Player target = this.context().server().player(args[1]);
        if(!this.checkPlayer(sender, target, args[1])) return;

        String gamemode = this.getGamemodeName(args[0]);

        if(gamemode == null) {
            sender.sendMessage(this.message(BaseCommandMessage.GAMEMODE_INVALID_GAMEMODE));
            return;
        }

        target.setGameMode(GameMode.valueOf(gamemode));
        target.sendMessage(this.message(BaseCommandMessage.GAMEMODE_MESSAGE_SELF,
            "<gamemode>", gamemode.toLowerCase()));
        sender.sendMessage(this.message(BaseCommandMessage.GAMEMODE_MESSAGE_OTHERS,
            "<player>", target.getName(), "<gamemode>", gamemode.toLowerCase()));
    }

    private String getGamemodeName(String arg) {
        switch(arg.toLowerCase()) {
            case "0":
            case "s":
            case "survival":
                return "SURVIVAL";
            case "1":
            case "c":
            case "creative":
                return "CREATIVE";
            case "2":
            case "a":
            case "adventure":
                return "ADVENTURE";
            case "3":
            case "spectator": {
                if(this.context().nms().isSpigot18()) {
                    return "SPECTATOR";
                }
            }
            default:
                return null;
        }
    }
}
