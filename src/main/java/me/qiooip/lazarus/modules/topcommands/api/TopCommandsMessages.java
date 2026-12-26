package me.qiooip.lazarus.modules.topcommands.api;

import java.util.List;

public interface TopCommandsMessages {

    String prefix();

    String factionPrefix();

    String commandsForPlayersOnly();

    String commandsNoPermission();

    String commandsPlayerNotOnline();

    String commandsInvalidNumber();

    List<String> coordsMessage();

    List<String> helpMessage();

    String pluginReloadMessage();

    String focusUsage();

    String focusAlreadyFocusing();

    String focusCannotFocus();

    List<String> focusFocused();

    String factionsNotInFactionSelf();

    String factionsNotInFactionOthers();

    String factionsNoPermission();

    String unfocusNotFocusing();

    String unfocusUnfocused();

    List<String> listCommand();

    String tellLocationMessage();

    String reportUsage();

    String reportReported();

    String reportCooldown();

    String reportCooldownExpired();

    List<String> reportFormat();

    String requestUsage();

    String requestRequested();

    String requestCooldown();

    String requestCooldownExpired();

    List<String> requestFormat();

    List<String> spawnCreditsPlayerUsage();

    List<String> spawnCreditsAdminUsage();

    String spawnCreditsAmountChanged();

    String spawnCreditsAmountChangedStaff();

    String spawnCreditsAmountCheckSelf();

    String spawnCreditsAmountCheckOthers();
}
