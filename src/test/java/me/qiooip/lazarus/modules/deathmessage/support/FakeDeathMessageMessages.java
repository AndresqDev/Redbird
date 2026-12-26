package me.qiooip.lazarus.modules.deathmessage.support;

import me.qiooip.lazarus.modules.deathmessage.api.DeathMessageMessages;
import me.qiooip.lazarus.modules.deathmessage.api.DeathMessageType;

import java.util.EnumMap;
import java.util.Map;

public final class FakeDeathMessageMessages implements DeathMessageMessages {

    public String playerNameFormat = "<player>[<kills>]";
    public String killerNameFormat = "<killer>[<kills>]";
    public final Map<DeathMessageType, String> values = new EnumMap<>(DeathMessageType.class);

    public FakeDeathMessageMessages() {
        for(DeathMessageType type : DeathMessageType.values()) {
            this.values.put(type, "<player>:" + type.name());
        }
        this.values.put(DeathMessageType.ENTITY_ATTACK_PLAYER_ITEM,
            "<player> killed by <killer> with <item>");
        this.values.put(DeathMessageType.ENTITY_ATTACK_PLAYER_NO_ITEM,
            "<player> killed by <killer>");
        this.values.put(DeathMessageType.ENTITY_ATTACK_ENTITY,
            "<player> killed by <entity>");
        this.values.put(DeathMessageType.PROJECTILE_PLAYER_ITEM,
            "<player> shot by <killer> with <item>");
        this.values.put(DeathMessageType.PROJECTILE_PLAYER_NO_ITEM,
            "<player> shot by <killer>");
        this.values.put(DeathMessageType.PROJECTILE_ENTITY,
            "<player> shot by <entity>");
        this.values.put(DeathMessageType.FALL, "<player> fell");
        this.values.put(DeathMessageType.FALL_KILLER, "<player> fell by <killer>");
        this.values.put(DeathMessageType.VOID, "<player> void");
        this.values.put(DeathMessageType.VOID_KILLER, "<player> void by <killer>");
        this.values.put(DeathMessageType.BLOCK_EXPLOSION, "<player> tnt");
        this.values.put(DeathMessageType.ENTITY_EXPLOSION, "<player> explosion");
    }

    @Override
    public String playerNameFormat() {
        return this.playerNameFormat;
    }

    @Override
    public String killerNameFormat() {
        return this.killerNameFormat;
    }

    @Override
    public String message(DeathMessageType type) {
        return this.values.get(type);
    }
}
