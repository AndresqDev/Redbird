package me.qiooip.lazarus.modules.chat.support;

import me.qiooip.lazarus.modules.chat.api.ChatApi;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeChatApi implements ChatApi {

    public String prefix = "&c[P] ";
    public final List<Player> prefixPlayers = new ArrayList<>();
    public final List<Player> lffPlayers = new ArrayList<>();

    @Override
    public String prefix(Player player) {
        this.prefixPlayers.add(player);
        return this.prefix;
    }

    @Override
    public void performLffCommand(Player player) {
        this.lffPlayers.add(player);
    }
}
