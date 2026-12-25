package me.qiooip.lazarus.modules.entitylimiter.api;

import org.bukkit.entity.EntityType;

import java.util.Set;

public interface EntityLimits {

    Set<EntityType> load();
}
