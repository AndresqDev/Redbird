package me.qiooip.lazarus.modules.chat.api;

public interface ChatSettings {

    boolean chatFormatEnabled();

    boolean usePlayerDisplayName();

    String chatFormat();

    String chatFormatWithFaction();

    int lffCommandCooldown();
}
