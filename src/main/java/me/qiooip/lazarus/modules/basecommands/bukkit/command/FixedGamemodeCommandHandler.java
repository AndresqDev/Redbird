package me.qiooip.lazarus.modules.basecommands.bukkit.command;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandMessage;
import me.qiooip.lazarus.modules.basecommands.bukkit.BaseCommandsContext;
import org.bukkit.GameMode;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class FixedGamemodeCommandHandler extends BaseCommandHandler {

    private final GameMode gameMode;
    private final String gameModeName;

    public FixedGamemodeCommandHandler(
        BaseCommandsContext context,
        GameMode gameMode,
        String gameModeName
    ) {
        super(context, "lazarus.gamemode", false);
        this.gameMode = gameMode;
        this.gameModeName = gameModeName;
    }

    @Override
    protected void handle(CommandSender sender, String[] args) {
        if(args.length == 0) {
            if(!this.checkConsoleSender(sender)) return;

            Player player = (Player) sender;
            player.setGameMode(this.gameMode);
            player.sendMessage(this.message(BaseCommandMessage.GAMEMODE_MESSAGE_SELF,
                "<gamemode>", this.gameModeName));
            return;
        }

        if(!this.checkPermission(sender, "lazarus.gamemode.others")) return;

        Player target = this.context().server().player(args[0]);
        if(!this.checkPlayer(sender, target, args[0])) return;

        target.setGameMode(this.gameMode);
        target.sendMessage(this.message(BaseCommandMessage.GAMEMODE_MESSAGE_SELF,
            "<gamemode>", this.gameModeName));
        sender.sendMessage(this.message(BaseCommandMessage.GAMEMODE_MESSAGE_OTHERS,
            "<player>", target.getName(), "<gamemode>", this.gameModeName));
    }
}
