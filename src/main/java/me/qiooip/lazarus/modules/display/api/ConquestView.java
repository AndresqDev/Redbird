package me.qiooip.lazarus.modules.display.api;

import me.qiooip.lazarus.factions.type.PlayerFaction;

import java.util.Map;

public interface ConquestView {

    String redTimeEntry();

    String blueTimeEntry();

    String greenTimeEntry();

    String yellowTimeEntry();

    Map<PlayerFaction, Integer> factionPoints();
}
