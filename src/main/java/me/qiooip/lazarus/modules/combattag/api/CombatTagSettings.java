package me.qiooip.lazarus.modules.combattag.api;

import java.util.List;

public interface CombatTagSettings {

    boolean disableEndEntry();

    boolean disableEnderchests();

    boolean placeBlocks();

    boolean breakBlocks();

    List<String> disabledCommands();
}
