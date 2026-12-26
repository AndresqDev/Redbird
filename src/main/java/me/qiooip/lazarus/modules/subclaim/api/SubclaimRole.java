package me.qiooip.lazarus.modules.subclaim.api;

public enum SubclaimRole {

    MEMBER,
    CAPTAIN,
    CO_LEADER,
    LEADER;

    public boolean isAtLeast(SubclaimRole role) {
        return this.ordinal() >= role.ordinal();
    }
}
