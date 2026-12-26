package me.qiooip.lazarus.modules.basecommands.bukkit.command;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandMessage;
import me.qiooip.lazarus.modules.basecommands.bukkit.BaseCommandsContext;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class ExperienceCommandHandler extends BaseCommandHandler {

    public ExperienceCommandHandler(BaseCommandsContext context) {
        super(context, "lazarus.experience", false);
    }

    @Override
    protected void handle(CommandSender sender, String[] args) {
        if(args.length < 3) {
            this.messages().experienceUsage().forEach(sender::sendMessage);
            return;
        }

        switch(args[0].toLowerCase()) {
            case "add": {
                Player target = this.context().server().player(args[1]);

                if(!this.checkPlayer(sender, target, args[1])) return;
                if(!this.checkNumber(sender, args[2])) return;

                int level = Math.abs(Integer.parseInt(args[2]));

                target.setLevel(target.getLevel() + level);

                sender.sendMessage(this.message(BaseCommandMessage.EXPERIENCE_ADDED,
                    "<player>", target.getName(), "<level>", String.valueOf(level)));
                return;
            }
            case "remove": {
                Player target = this.context().server().player(args[1]);

                if(!this.checkPlayer(sender, target, args[1])) return;
                if(!this.checkNumber(sender, args[2])) return;

                int level = Math.abs(Integer.parseInt(args[2]));

                target.setLevel(Math.max(0, target.getLevel() - level));

                sender.sendMessage(this.message(BaseCommandMessage.EXPERIENCE_REMOVED,
                    "<player>", target.getName(), "<level>", String.valueOf(level)));
                return;
            }
            case "set": {
                Player target = this.context().server().player(args[1]);

                if(!this.checkPlayer(sender, target, args[1])) return;
                if(!this.checkNumber(sender, args[2])) return;

                int level = Math.abs(Integer.parseInt(args[2]));

                target.setLevel(level);

                sender.sendMessage(this.message(BaseCommandMessage.EXPERIENCE_SET,
                    "<player>", target.getName(), "<level>", String.valueOf(level)));
                return;
            }
            default:
                this.messages().experienceUsage().forEach(sender::sendMessage);
        }
    }
}
