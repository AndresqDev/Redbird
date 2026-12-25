package me.qiooip.lazarus.modules.koth.bukkit.command;

import me.qiooip.lazarus.games.koth.KothData;
import me.qiooip.lazarus.modules.koth.api.KothApi;
import me.qiooip.lazarus.modules.koth.api.KothMessage;
import me.qiooip.lazarus.modules.koth.api.KothMessages;
import org.bukkit.command.CommandSender;

import java.util.Collections;

final class KothDeleteCommand extends KothSubCommand {

    private final KothApi api;
    private final KothMessages messages;

    KothDeleteCommand(KothApi api, KothMessages messages) {
        super("delete", Collections.singletonList("remove"), "lazarus.koth.delete", false, false);
        this.api = api;
        this.messages = messages;
    }

    @Override
    void execute(CommandSender sender, String[] args) {
        if(args.length == 0) {
            sender.sendMessage(this.messages.kothPrefix() + this.messages.message(KothMessage.KOTH_REMOVE_USAGE));
            return;
        }

        KothData koth = this.api.getKoth(args[0]);

        if(koth == null) {
            sender.sendMessage(this.messages.kothPrefix() + this.messages.message(KothMessage.KOTH_EXCEPTION_DOESNT_EXIST)
                .replace("<koth>", args[0]));
            return;
        }

        this.api.deleteKoth(sender, koth);
        sender.sendMessage(this.messages.kothPrefix() + this.messages.message(KothMessage.KOTH_REMOVE_REMOVED)
            .replace("<koth>", koth.getName()));
    }
}
