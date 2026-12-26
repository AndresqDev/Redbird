package me.qiooip.lazarus.modules.basecommands.api;

import org.bukkit.Location;
import org.bukkit.entity.Player;

public interface BaseCommandsProfile {

    Location lastLocation();

    boolean isIgnoring(Player target);

    void addIgnoring(Player target);

    void removeIgnoring(Player target);
}
