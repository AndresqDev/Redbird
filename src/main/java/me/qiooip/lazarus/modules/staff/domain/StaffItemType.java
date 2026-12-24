package me.qiooip.lazarus.modules.staff.domain;

public enum StaffItemType {

    VANISH_ON,
    VANISH_OFF,
    TELEPORTER,
    INV_INSPECT,
    WORLD_EDIT_WAND,
    BETTER_VIEW,
    FREEZE,
    RANDOM_TELEPORT;

    public boolean fireOnEntityInteract() {
        switch(this) {
            case INV_INSPECT:
            case FREEZE:
                return true;
            default:
                return false;
        }
    }

    public static StaffItemType getByName(String name, boolean throwOnNull) {
        for(StaffItemType itemType : values()) {
            if(itemType.name().equalsIgnoreCase(name)) {
                return itemType;
            }
        }

        if(throwOnNull) {
            throw new IllegalArgumentException("StaffItemType with name = " + name + " doesn't exist!");
        } else {
            return null;
        }
    }
}
