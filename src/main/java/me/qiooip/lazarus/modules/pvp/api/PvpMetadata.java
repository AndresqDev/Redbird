package me.qiooip.lazarus.modules.pvp.api;

import org.bukkit.entity.Entity;

public interface PvpMetadata {

    void setTrue(Entity entity, String key);

    boolean has(Entity entity, String key);

    void remove(Entity entity, String key);

    void setFloat(Entity entity, String key, float value);

    float getFloat(Entity entity, String key);
}
