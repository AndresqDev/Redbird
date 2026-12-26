package me.qiooip.lazarus.modules.topcommands.api;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.UUID;

public interface TopCommandsFactions {

    TopCommandsFaction playerFaction(Player player);

    boolean sameFaction(Player first, Player second);

    String roleName(TopCommandsRole role);

    interface TopCommandsFaction {

        boolean isMember(Player player);

        boolean hasRoleAtLeast(Player player, TopCommandsRole role);

        UUID focusedPlayer();

        void focusPlayer(Player target);

        void unfocusPlayer(OfflinePlayer target);

        void sendMessage(String message);
    }
}
