package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.pvp.api.PvpMetadata;
import me.qiooip.lazarus.utils.PlayerUtils;
import org.bukkit.entity.Entity;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.metadata.MetadataValue;

import java.util.List;

public final class LegacyPvpMetadata implements PvpMetadata {

    @Override
    public void setTrue(Entity entity, String key) {
        entity.setMetadata(key, PlayerUtils.TRUE_METADATA_VALUE);
    }

    @Override
    public boolean has(Entity entity, String key) {
        return entity.hasMetadata(key);
    }

    @Override
    public void remove(Entity entity, String key) {
        entity.removeMetadata(key, Lazarus.getInstance());
    }

    @Override
    public void setFloat(Entity entity, String key, float value) {
        entity.setMetadata(key, new FixedMetadataValue(Lazarus.getInstance(), value));
    }

    @Override
    public float getFloat(Entity entity, String key) {
        List<MetadataValue> values = entity.getMetadata(key);
        return values.isEmpty() ? 0F : values.get(0).asFloat();
    }
}
