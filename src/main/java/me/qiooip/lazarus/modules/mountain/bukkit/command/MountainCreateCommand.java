package me.qiooip.lazarus.modules.mountain.bukkit.command;

import me.qiooip.lazarus.games.mountain.MountainType;
import me.qiooip.lazarus.modules.mountain.api.MountainApi;
import me.qiooip.lazarus.modules.mountain.api.MountainMessage;
import me.qiooip.lazarus.modules.mountain.api.MountainMessages;
import me.qiooip.lazarus.modules.mountain.api.MountainSelection;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;

final class MountainCreateCommand extends MountainSubCommand {

    private final MountainSelection selection;

    MountainCreateCommand(
        MountainApi api,
        MountainMessages messages,
        String prefix,
        MountainSelection selection
    ) {
        super(api, messages, prefix, "create", Collections.singletonList("new"), "lazarus.mountain.create", true);
        this.selection = selection;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if(args.length == 0) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(MountainMessage.CREATE_USAGE));
            return;
        }

        MountainType type;
        try {
            type = MountainType.valueOf(args[0].toUpperCase());
        } catch(IllegalArgumentException e) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(MountainMessage.EXCEPTION_INCORRECT_TYPE));
            return;
        }

        MountainSelection.CreateResult result = this.selection.createArea((Player) sender, type, this.api);

        switch(result.getOutcome()) {
            case SELECTION_STARTED:
                sender.sendMessage(this.messages.prefix() + this.messages.message(MountainMessage.CREATE_MAKE_A_SELECTION));
                return;
            case POSITIONS_MISSING:
                sender.sendMessage(this.messages.prefix() + this.messages.message(MountainMessage.CREATE_SET_BOTH_POSITIONS));
                return;
            case OVERLAPPING:
                sender.sendMessage(this.messages.prefix() + this.messages.message(MountainMessage.CREATE_CLAIM_OVERLAPPING));
                return;
            case CREATED:
                sender.sendMessage(this.messages.prefix() + this.messages.message(MountainMessage.CREATE_CREATED)
                    .replace("<id>", String.valueOf(result.getMountainId())));
                return;
            default:
                return;
        }
    }
}
