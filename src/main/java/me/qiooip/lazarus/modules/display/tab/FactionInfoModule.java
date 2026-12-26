package me.qiooip.lazarus.modules.display.tab;

import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.display.api.DisplayFactions;
import me.qiooip.lazarus.modules.display.api.TabConfig;
import me.qiooip.lazarus.tab.PlayerTab;
import me.qiooip.lazarus.tab.module.TabModule;

public class FactionInfoModule extends TabModule {

    private final DisplayFactions factions;
    private String[][] factionInfo;

    public FactionInfoModule(TabConfig config, DisplayFactions factions) {
        this(config.section("FACTION_INFO_MODULE"), factions);
    }

    private FactionInfoModule(TabConfig.Section section, DisplayFactions factions) {
        super(section.getBoolean("ENABLED"), section.getInt("START_SLOT"));

        this.factions = factions;
        this.factionInfo = new String[2][2];

        this.factionInfo[0] = section.getStringList("NO_FACTION").toArray(new String[2]);
        this.factionInfo[1] = section.getStringList("IN_FACTION").toArray(new String[2]);

        for(int i = 0; i < 2; i++) {
            this.factionInfo[1][i] = this.factionInfo[1][i].replace("<dtr>", "").replace("<home>", "");
        }
    }

    @Override
    public void apply(PlayerTab tab) {
        PlayerFaction faction = this.factions.getPlayerFaction(tab.getPlayer());

        if(faction == null) {
            tab.set(this.startSlot, this.factionInfo[0][0]);
            tab.set(this.startSlot + 1, this.factionInfo[0][1]);
            return;
        }

        tab.set(this.startSlot, this.factionInfo[1][0] + faction.getDtrString() + "&7/" + faction.getMaxDtrString());
        tab.set(this.startSlot + 1, this.factionInfo[1][1] + faction.getHomeString());
    }
}
