package me.qiooip.lazarus.integration;

import me.qiooip.lazarus.modules.chat.api.ChatRanks;
import org.bukkit.entity.Player;
import ru.tehkode.permissions.bukkit.PermissionsEx;

import java.util.List;

public class Chat_PermissionsEx implements ChatRanks {

    @Override
    public String rankName(Player player) {
        List<String> groups = PermissionsEx.getUser(player).getParentIdentifiers();
        return !groups.isEmpty() ? groups.get(0) : "";
    }

    @Override
    public String tag(Player player) {
        return "";
    }

    @Override
    public String prefix(Player player) {
        return PermissionsEx.getUser(player).getPrefix();
    }

    @Override
    public String nameColor(Player player) {
        return "";
    }

    @Override
    public String suffix(Player player) {
        return PermissionsEx.getUser(player).getSuffix();
    }

    @Override
    public String chatColor(Player player) {
        return "";
    }
}
