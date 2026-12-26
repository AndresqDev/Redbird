package me.qiooip.lazarus.integration;

import me.TechsCode.UltraPermissions.UltraPermissions;
import me.TechsCode.UltraPermissions.storage.objects.User;
import me.qiooip.lazarus.modules.chat.api.ChatRanks;
import org.bukkit.entity.Player;

import java.util.Optional;

public class Chat_UltraPermissions implements ChatRanks {

    @Override
    public String rankName(Player player) {
        return "";
    }

    @Override
    public String tag(Player player) {
        return "";
    }

    @Override
    public String prefix(Player player) {
        Optional<User> userOptional = UltraPermissions.getAPI().getUsers().uuid(player.getUniqueId());
        return userOptional.map(user -> user.getPrefix().orElse("")).orElse("");
    }

    @Override
    public String nameColor(Player player) {
        return "";
    }

    @Override
    public String suffix(Player player) {
        Optional<User> userOptional = UltraPermissions.getAPI().getUsers().uuid(player.getUniqueId());
        return userOptional.map(user -> user.getSuffix().orElse("")).orElse("");
    }

    @Override
    public String chatColor(Player player) {
        return "";
    }
}
