package me.qiooip.lazarus.modules.kits.domain;

public enum KitType {
    NORMAL,
    KITMAP,
    SPECIAL;

    public static KitType fromName(String name) {
        try {
            return KitType.valueOf(name);
        } catch (IllegalArgumentException error) {
            return null;
        }
    }
}
