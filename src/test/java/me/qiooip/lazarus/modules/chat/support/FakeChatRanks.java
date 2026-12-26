package me.qiooip.lazarus.modules.chat.support;

import me.qiooip.lazarus.modules.chat.api.ChatRanks;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeChatRanks implements ChatRanks {

    public String rankName = "RANK";
    public String tag = "&b[T] ";
    public String prefix = "&c[P] ";
    public String nameColor = "&e";
    public String suffix = "&7[S]";
    public String chatColor = "&a";
    public final List<String> calls = new ArrayList<>();

    @Override
    public String rankName(Player player) {
        this.calls.add("rankName");
        return this.rankName;
    }

    @Override
    public String tag(Player player) {
        this.calls.add("tag");
        return this.tag;
    }

    @Override
    public String prefix(Player player) {
        this.calls.add("prefix");
        return this.prefix;
    }

    @Override
    public String nameColor(Player player) {
        this.calls.add("nameColor");
        return this.nameColor;
    }

    @Override
    public String suffix(Player player) {
        this.calls.add("suffix");
        return this.suffix;
    }

    @Override
    public String chatColor(Player player) {
        this.calls.add("chatColor");
        return this.chatColor;
    }
}
