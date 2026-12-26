package me.qiooip.lazarus.modules.dynamic.api;

import java.util.List;

public interface DynamicMessages {

    String prefix();

    String spawnerPlaceNether();

    String spawnerPlaceEnd();

    String spawnerBreakNether();

    String spawnerBreakEnd();

    String commandsCooldown();

    String playerAlreadyOnline();

    String joinFullServerMessage();

    List<String> joinWelcomeMessage();

    String staffJoinMessage();

    String staffQuitMessage();
}
