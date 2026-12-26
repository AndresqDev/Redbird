package me.qiooip.lazarus.modules.chat.support;

import me.qiooip.lazarus.modules.chat.api.ChatFaction;
import me.qiooip.lazarus.modules.chat.api.ChatFactions;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeChatFactions implements ChatFactions {

    public ChatFaction faction;
    public final List<Player> lookups = new ArrayList<>();

    @Override
    public ChatFaction getPlayerFaction(Player player) {
        this.lookups.add(player);
        return this.faction;
    }
}
