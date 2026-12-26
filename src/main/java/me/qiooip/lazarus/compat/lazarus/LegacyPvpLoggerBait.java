package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.pvp.api.PvpLoggerBait;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Villager;
import org.bukkit.entity.Villager.Profession;

public final class LegacyPvpLoggerBait implements PvpLoggerBait {

    @Override
    public LivingEntity spawn(Location location, String playerName, boolean skeleton, int villagerProfession,
                              String nameFormat) {
        LivingEntity entity;
        if(skeleton) {
            entity = (LivingEntity) location.getWorld().spawnEntity(location, EntityType.SKELETON);
        } else {
            Villager villager = (Villager) location.getWorld().spawnEntity(location, EntityType.VILLAGER);
            villager.setProfession(Profession.getProfession(villagerProfession));
            entity = villager;
        }

        entity.setCustomName(nameFormat.replace("<player>", playerName));
        entity.setCustomNameVisible(true);
        return entity;
    }
}
