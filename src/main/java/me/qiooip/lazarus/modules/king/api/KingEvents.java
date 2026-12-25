package me.qiooip.lazarus.modules.king.api;

import org.bukkit.entity.Player;

import java.util.function.BiConsumer;

public interface KingEvents {

    void fireKingKilled(Player king, Player killer);

    void bindKilledListener(BiConsumer<Player, Player> listener);

    void unbindKilledListener();
}
