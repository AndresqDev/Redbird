package me.qiooip.lazarus.integration;

import me.qiooip.lazarus.modules.chat.api.ChatRanks;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.tyrannyofheaven.bukkit.zPermissions.ZPermissionsService;

public class Chat_zPermissions implements ChatRanks {

    private final ZPermissionsService service;

    public Chat_zPermissions() {
        this.service = Bukkit.getServicesManager().load(ZPermissionsService.class);
    }

    @Override
    public String rankName(Player player) {
        return this.service.getPlayerPrimaryGroup(player.getUniqueId());
    }

    @Override
    public String tag(Player player) {
        return "";
    }

    @Override
    public String prefix(Player player) {
        return this.service.getPlayerPrefix(player.getUniqueId());
    }

    @Override
    public String nameColor(Player player) {
        return "";
    }

    @Override
    public String suffix(Player player) {
        return this.service.getPlayerSuffix(player.getUniqueId());
    }

    @Override
    public String chatColor(Player player) {
        return "";
    }
}
