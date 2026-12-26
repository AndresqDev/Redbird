package me.qiooip.lazarus.modules.pvp.api;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

public interface PvpLoggerBait {

    LivingEntity spawn(Location location, String playerName, boolean skeleton, int villagerProfession,
                       String nameFormat);
}
