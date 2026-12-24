package me.qiooip.lazarus.modules.kits.domain;

import java.util.Objects;

public final class KitAccessPolicy {

    private final boolean kitmapEnabled;

    public KitAccessPolicy(boolean kitmapEnabled) {
        this.kitmapEnabled = kitmapEnabled;
    }

    public boolean canUse(KitType type, boolean operator, boolean hasKitPermission, boolean hasWildcardPermission) {
        Objects.requireNonNull(type, "type");
        if (operator) {
            return true;
        }
        if (type == KitType.SPECIAL) {
            return false;
        }
        if (type == KitType.KITMAP) {
            return this.kitmapEnabled;
        }
        return hasKitPermission || hasWildcardPermission;
    }
}
