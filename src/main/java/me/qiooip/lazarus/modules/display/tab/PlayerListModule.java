package me.qiooip.lazarus.modules.display.tab;

import me.qiooip.lazarus.factions.FactionPlayer;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.display.api.DisplayFactions;
import me.qiooip.lazarus.modules.display.api.TabConfig;
import me.qiooip.lazarus.tab.PlayerTab;
import me.qiooip.lazarus.tab.module.ParametrizedTabModule;

import java.util.Comparator;
import java.util.concurrent.atomic.AtomicInteger;

public class PlayerListModule extends ParametrizedTabModule<PlayerFaction> {

    private static final Comparator<FactionPlayer> COMPARATOR
        = (m1, m2) -> m2.getRole().ordinal() - m1.getRole().ordinal();

    private final DisplayFactions factions;
    private int numberOfPlayers;
    private String factionColor;
    private String playerColor;

    public PlayerListModule(TabConfig config, DisplayFactions factions) {
        this(config.section("PLAYER_LIST_MODULE"), factions);
    }

    private PlayerListModule(TabConfig.Section section, DisplayFactions factions) {
        super(section.getBoolean("ENABLED"), section.getInt("START_SLOT"));

        this.factions = factions;
        this.numberOfPlayers = section.getInt("NUMBER_OF_PLAYERS");
        this.factionColor = section.getString("FACTION_NAME_COLOR");
        this.playerColor = section.getString("PLAYER_COLOR");
    }

    @Override
    public void apply(PlayerTab tab) {
        this.apply(tab, this.factions.getPlayerFaction(tab.getPlayer()));
    }

    @Override
    public void apply(PlayerTab tab, PlayerFaction faction) {
        this.clearFactionPlayerList(tab);

        tab.set(this.startSlot, this.factionColor + faction.getName());
        AtomicInteger count = new AtomicInteger(this.startSlot + 1);

        faction.getMembers().values().stream()
            .filter(member -> member.getPlayer() != null)
            .sorted(COMPARATOR).limit(this.numberOfPlayers)
        .forEach(member ->
            tab.set(count.getAndIncrement(), this.playerColor + member.getRole().getPrefix() + member.getName())
        );
    }

    public void clearFactionPlayerList(PlayerTab tab) {
        if(tab == null) return;

        for(int i = this.startSlot; i <= this.startSlot + this.numberOfPlayers + 1; i++) {
            tab.set(i, "");
        }
    }
}
