package me.qiooip.lazarus.modules.basecommands.bukkit.command;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandMessage;
import me.qiooip.lazarus.modules.basecommands.bukkit.BaseCommandsContext;
import org.bukkit.World.Environment;
import org.bukkit.command.CommandSender;

public final class TimeCommandHandler extends BaseCommandHandler {

    private final long time;
    private final BaseCommandMessage messageKey;

    public TimeCommandHandler(
        BaseCommandsContext context,
        String permission,
        long time,
        BaseCommandMessage message
    ) {
        super(context, permission, false);
        this.time = time;
        this.messageKey = message;
    }

    @Override
    protected void handle(CommandSender sender, String[] args) {
        this.context().server().worlds().stream()
            .filter(world -> world.getEnvironment() == Environment.NORMAL)
            .forEach(world -> world.setTime(this.time));

        sender.sendMessage(this.message(this.messageKey));
    }
}
