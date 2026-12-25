package me.qiooip.lazarus.modules.koth.bukkit.command;

import me.qiooip.lazarus.modules.koth.api.KothApi;
import org.bukkit.command.CommandSender;

import java.util.Collections;

final class KothListCommand extends KothSubCommand {

    private final KothApi api;

    KothListCommand(KothApi api) {
        super("list", Collections.emptyList(), null, false, true);
        this.api = api;
    }

    @Override
    void execute(CommandSender sender, String[] args) {
        this.api.listKoths(sender);
    }
}
