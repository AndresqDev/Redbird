package me.qiooip.lazarus.modules.basecommands.bukkit.command;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandMessage;
import me.qiooip.lazarus.modules.basecommands.bukkit.BaseCommandsContext;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class FeedCommandHandler extends BaseCommandHandler {

    public FeedCommandHandler(BaseCommandsContext context) {
        super(context, "lazarus.feed", false);
    }

    @Override
    protected void handle(CommandSender sender, String[] args) {
        if(args.length == 0) {
            if(!this.checkConsoleSender(sender)) return;

            Player player = (Player) sender;
            player.setFoodLevel(20);
            player.sendMessage(this.message(BaseCommandMessage.FEED_MESSAGE_SELF));
            return;
        }

        if(!this.checkPermission(sender, "lazarus.feed.others")) return;

        Player target = this.context().server().player(args[0]);
        if(!this.checkPlayer(sender, target, args[0])) return;

        target.setFoodLevel(20);
        target.sendMessage(this.message(BaseCommandMessage.FEED_MESSAGE_SELF));
        sender.sendMessage(this.message(BaseCommandMessage.FEED_MESSAGE_OTHERS,
            "<player>", target.getName()));
    }
}
