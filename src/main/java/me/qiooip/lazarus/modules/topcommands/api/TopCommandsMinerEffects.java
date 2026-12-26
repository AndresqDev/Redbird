package me.qiooip.lazarus.modules.topcommands.api;

import org.bukkit.command.CommandSender;

public interface TopCommandsMinerEffects {

    EffectInfo effectInfo();

    interface EffectInfo {

        void sendEffectInfo(CommandSender sender);
    }
}
