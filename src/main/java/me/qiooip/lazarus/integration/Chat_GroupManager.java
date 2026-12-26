package me.qiooip.lazarus.integration;

import me.qiooip.lazarus.modules.chat.api.ChatRanks;
import org.anjocaido.groupmanager.GroupManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class Chat_GroupManager implements ChatRanks {

    private final GroupManager groupManager;

    public Chat_GroupManager() {
        this.groupManager = (GroupManager) Bukkit.getServer().getPluginManager().getPlugin("GroupManager");
    }

    @Override
    public String rankName(Player player) {
        return this.groupManager.getWorldsHolder().getWorldPermissions(player).getGroup(player.getName());
    }

    @Override
    public String tag(Player player) {
        return "";
    }

    @Override
    public String prefix(Player player) {
        return this.groupManager.getWorldsHolder().getWorldPermissions(player).getUserPrefix(player.getName());
    }

    @Override
    public String nameColor(Player player) {
        return "";
    }

    @Override
    public String suffix(Player player) {
        return this.groupManager.getWorldsHolder().getWorldPermissions(player).getUserSuffix(player.getName());
    }

    @Override
    public String chatColor(Player player) {
        return "";
    }
}
