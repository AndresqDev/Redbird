package me.qiooip.lazarus.modules.staffchat.api;

public interface StaffChatMessages {

    String prefix();

    String commandsNoPermission();

    String commandsForPlayersOnly();

    String enabled();

    String disabled();

    String format();
}
