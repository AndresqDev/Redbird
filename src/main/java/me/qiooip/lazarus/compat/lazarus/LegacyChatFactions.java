package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.chat.api.ChatFaction;
import me.qiooip.lazarus.modules.chat.api.ChatFactions;
import org.bukkit.entity.Player;

public final class LegacyChatFactions implements ChatFactions {

    @Override
    public ChatFaction getPlayerFaction(Player player) {
        PlayerFaction faction = FactionsManager.getInstance().getPlayerFaction(player);
        return faction == null ? null : faction::getName;
    }
}
