package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.deathmessage.api.DeathMessageMessages;
import me.qiooip.lazarus.modules.deathmessage.api.DeathMessageType;

public final class LegacyDeathMessageMessages implements DeathMessageMessages {

    @Override
    public String playerNameFormat() {
        return Language.DEATHMESSAGE_PLAYER_NAME_FORMAT;
    }

    @Override
    public String killerNameFormat() {
        return Language.DEATHMESSAGE_KILLER_NAME_FORMAT;
    }

    @Override
    public String message(DeathMessageType type) {
        switch(type) {
            case BLOCK_EXPLOSION: return Language.DEATHMESSAGE_REASON_BLOCK_EXPLOSION;
            case CONTACT: return Language.DEATHMESSAGE_REASON_CONTACT;
            case CUSTOM: return Language.DEATHMESSAGE_REASON_CUSTOM;
            case COMBATLOGGER_KILLER: return Language.DEATHMESSAGE_REASON_COMBATLOGGER_KILLER;
            case COMBATLOGGER: return Language.DEATHMESSAGE_REASON_COMBATLOGGER;
            case DROWNING: return Language.DEATHMESSAGE_REASON_DROWNING;
            case ENTITY_ATTACK_ENTITY: return Language.DEATHMESSAGE_REASON_ENTITY_ATTACK_ENTITY;
            case ENTITY_ATTACK_PLAYER_ITEM: return Language.DEATHMESSAGE_REASON_ENTITY_ATTACK_PLAYER_ITEM;
            case ENTITY_ATTACK_PLAYER_NO_ITEM: return Language.DEATHMESSAGE_REASON_ENTITY_ATTACK_PLAYER_NO_ITEM;
            case ENTITY_EXPLOSION: return Language.DEATHMESSAGE_REASON_ENTITY_EXPLOSION;
            case FALL: return Language.DEATHMESSAGE_REASON_FALL;
            case FALL_KILLER: return Language.DEATHMESSAGE_REASON_FALL_KILLER;
            case FALLING_BLOCK: return Language.DEATHMESSAGE_REASON_FALLING_BLOCK;
            case FIRE: return Language.DEATHMESSAGE_REASON_FIRE;
            case FIRE_TICK: return Language.DEATHMESSAGE_REASON_FIRE_TICK;
            case LAVA: return Language.DEATHMESSAGE_REASON_LAVA;
            case LIGHTNING: return Language.DEATHMESSAGE_REASON_LIGHTNING;
            case MAGIC: return Language.DEATHMESSAGE_REASON_MAGIC;
            case MELTING: return Language.DEATHMESSAGE_REASON_MELTING;
            case POISON: return Language.DEATHMESSAGE_REASON_POISON;
            case PROJECTILE_ENTITY: return Language.DEATHMESSAGE_REASON_PROJECTILE_ENTITY;
            case PROJECTILE_PLAYER_ITEM: return Language.DEATHMESSAGE_REASON_PROJECTILE_PLAYER_ITEM;
            case PROJECTILE_PLAYER_NO_ITEM: return Language.DEATHMESSAGE_REASON_PROJECTILE_PLAYER_NO_ITEM;
            case STARVATION: return Language.DEATHMESSAGE_REASON_STARVATION;
            case SUFFOCATION: return Language.DEATHMESSAGE_REASON_SUFFOCATION;
            case SUICIDE: return Language.DEATHMESSAGE_REASON_SUICIDE;
            case THORNS: return Language.DEATHMESSAGE_REASON_THORNS;
            case VOID: return Language.DEATHMESSAGE_REASON_VOID;
            case VOID_KILLER: return Language.DEATHMESSAGE_REASON_VOID_KILLER;
            case WITHER: return Language.DEATHMESSAGE_REASON_WITHER;
            default: throw new IllegalArgumentException("Unknown death message: " + type);
        }
    }
}
