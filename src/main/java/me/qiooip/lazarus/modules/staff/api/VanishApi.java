package me.qiooip.lazarus.modules.staff.api;

import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;

public interface VanishApi {

    void toggleVanish(Player player);

    boolean isVanished(Player player);

    boolean isVanished(UUID uuid);

    List<UUID> getAllVanished();

    void toggleHideStaff(Player player);

    void toggleVanishBuild(Player player);

    int vanishedAmount();
}
