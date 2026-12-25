package me.qiooip.lazarus.modules.koth.bukkit.command;

import me.qiooip.lazarus.games.koth.KothData;
import me.qiooip.lazarus.modules.koth.api.KothApi;
import me.qiooip.lazarus.modules.koth.api.KothMessage;
import me.qiooip.lazarus.modules.koth.api.KothMessages;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;

final class KothTeleportCommand extends KothSubCommand {

    private final KothApi api;
    private final KothMessages messages;

    KothTeleportCommand(KothApi api, KothMessages messages) {
        super("teleport", Collections.singletonList("tp"), "lazarus.koth.teleport", true, false);
        this.api = api;
        this.messages = messages;
    }

    @Override
    void execute(CommandSender sender, String[] args) {
        if(args.length == 0) {
            sender.sendMessage(this.messages.kothPrefix() + this.messages.message(KothMessage.KOTH_TELEPORT_USAGE));
            return;
        }

        KothData koth = this.api.getKoth(args[0]);

        if(koth == null) {
            sender.sendMessage(this.messages.kothPrefix() + this.messages.message(KothMessage.KOTH_EXCEPTION_DOESNT_EXIST)
                .replace("<koth>", args[0]));
            return;
        }

        ((Player) sender).teleport(koth.getCuboid().getCenter());
    }
}
