package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.entitylimiter.api.EntityLimits;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.EntityType;

import java.util.EnumSet;
import java.util.Set;
import java.util.stream.Collectors;

public final class LegacyEntityLimits implements EntityLimits {

    @Override
    public Set<EntityType> load() {
        ConfigurationSection section = Lazarus.getInstance().getLimitersFile()
            .getSection("ENTITY_LIMITER");

        return section.getKeys(false).stream()
            .filter(typeName -> !section.getBoolean(typeName))
            .map(EntityType::valueOf)
            .collect(Collectors.toCollection(() -> EnumSet.noneOf(EntityType.class)));
    }
}
