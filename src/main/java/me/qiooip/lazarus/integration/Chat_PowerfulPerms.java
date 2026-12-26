package me.qiooip.lazarus.integration;

import com.github.gustav9797.PowerfulPerms.PowerfulPerms;
import me.qiooip.lazarus.modules.chat.api.ChatRanks;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class Chat_PowerfulPerms implements ChatRanks {

    private final PowerfulPerms powerfulPerms;

    public Chat_PowerfulPerms() {
        this.powerfulPerms = (PowerfulPerms) Bukkit.getServer().getPluginManager().getPlugin("PowerfulPerms");
    }

    @Override
    public String rankName(Player player) {
        return this.powerfulPerms.getPermissionManager().getPermissionPlayer(player.getUniqueId()).getPrimaryGroup().getName();
    }

    @Override
    public String tag(Player player) {
        return "";
    }

    @Override
    public String prefix(Player player) {
        return this.powerfulPerms.getPermissionManager().getPermissionPlayer(player.getUniqueId()).getPrefix();
    }

    @Override
    public String nameColor(Player player) {
        return "";
    }

    @Override
    public String suffix(Player player) {
        return this.powerfulPerms.getPermissionManager().getPermissionPlayer(player.getUniqueId()).getSuffix();
    }

    @Override
    public String chatColor(Player player) {
        return "";
    }
}
