package me.qiooip.lazarus.modules.display.support;

import me.qiooip.lazarus.modules.display.api.ScoreboardSettings;

public final class FakeScoreboardSettings implements ScoreboardSettings {

    public String title = "§cTitle";
    public String lineColor = "§7";
    public String linePrefix = "§7§m------";
    public boolean lineInvisible;
    public boolean lineAfterEverySection = true;
    public boolean footerEnabled = true;
    public String footerPlaceholder = "§7footer";
    public String teammateColor = "§a";
    public String allyColor = "§d";
    public String enemyColor = "§c";
    public String archerTaggedColor = "§4";
    public String focusedColor = "§b";
    public String sotwColor = "§6";
    public String staffModeColor = "§7";
    public String claimPlaceholder = "§cClaim: ";
    public boolean kitmapModeEnabled;
    public String kitmapStatsTitlePlaceholder = "§4Info";
    public String kitmapStatsKillsPlaceholder = "§cKills: ";
    public String kitmapStatsDeathsPlaceholder = "§cDeaths: ";
    public String kitmapStatsBalancePlaceholder = "§cBalance: ";
    public String kitmapStatsKillstreakPlaceholder = "§cKS: ";
    public String rebootPlaceholder = "§4Reboot: ";
    public String conquestPlaceholder = "§5Conquest";
    public String conquestFactionFormat = "§b<faction>§7: §c";
    public String kothPlaceholder = "<kothName>§7: §c";
    public String dtcPlaceholder = "§cDTC: ";
    public String enderDragonPlaceholder = "§6Dragon: ";
    public String factionFocusTitlePlaceholder = "§6§l<focusedFaction>";
    public String factionFocusDtrPlaceholder = " §cDTR: §e";
    public String factionFocusHqPlaceholder = " §cHQ: §e";
    public String factionFocusOnlinePlaceholder = " §cOnline: §e";
    public String factionRallyTitlePlaceholder = "§dRally";
    public String factionRallyWorldPlaceholder = " §fWorld: §c";
    public String factionRallyLocationPlaceholder = " §fLoc: §c";
    public boolean factionRallyIncludeYCoordinate;
    public String staffModePlaceholder = "§eStaff";
    public String vanishPlaceholder = "§eVanish";
    public String visibilityPlaceholder = "§9Vis: ";
    public String chatModePlaceholder = "§9Chat: ";
    public String gameModePlaceholder = "§9Game: ";
    public String onlinePlaceholder = "§9Online: ";
    public String staffSbVanished = "§aVanished";
    public String staffSbVisible = "§cVisible";
    public String staffSbStaffChat = "§aStaffChat";
    public String staffSbGlobal = "§cGlobal";
    public String staffSbSurvival = "§cSurvival";
    public String staffSbCreative = "§aCreative";
    public String abilitiesTitlePlaceholder = "§9Abilities";
    public String abilitiesGlobalCooldownPlaceholder = "§cGlobal: ";
    public String kingTitlePlaceholder = "§6King";
    public String kingKingPlaceholder = " §fKing: §c";
    public String kingTimeLastedPlaceholder = " §fLasted: §c";
    public String kingWorldPlaceholder = " §fWorld: §c";
    public String kingLocationPlaceholder = " §fLoc: §c";
    public boolean lunarEnabled;
    public boolean lunarNametagsEnabled;
    public String lunarNametagsFaction = "§7[<faction>|<dtr>] ";

    @Override
    public String title() {
        return this.title;
    }

    @Override
    public String lineColor() {
        return this.lineColor;
    }

    @Override
    public String linePrefix() {
        return this.linePrefix;
    }

    @Override
    public boolean lineInvisible() {
        return this.lineInvisible;
    }

    @Override
    public boolean lineAfterEverySection() {
        return this.lineAfterEverySection;
    }

    @Override
    public boolean footerEnabled() {
        return this.footerEnabled;
    }

    @Override
    public String footerPlaceholder() {
        return this.footerPlaceholder;
    }

    @Override
    public String teammateColor() {
        return this.teammateColor;
    }

    @Override
    public String allyColor() {
        return this.allyColor;
    }

    @Override
    public String enemyColor() {
        return this.enemyColor;
    }

    @Override
    public String archerTaggedColor() {
        return this.archerTaggedColor;
    }

    @Override
    public String focusedColor() {
        return this.focusedColor;
    }

    @Override
    public String sotwColor() {
        return this.sotwColor;
    }

    @Override
    public String staffModeColor() {
        return this.staffModeColor;
    }

    @Override
    public String claimPlaceholder() {
        return this.claimPlaceholder;
    }

    @Override
    public boolean kitmapModeEnabled() {
        return this.kitmapModeEnabled;
    }

    @Override
    public String kitmapStatsTitlePlaceholder() {
        return this.kitmapStatsTitlePlaceholder;
    }

    @Override
    public String kitmapStatsKillsPlaceholder() {
        return this.kitmapStatsKillsPlaceholder;
    }

    @Override
    public String kitmapStatsDeathsPlaceholder() {
        return this.kitmapStatsDeathsPlaceholder;
    }

    @Override
    public String kitmapStatsBalancePlaceholder() {
        return this.kitmapStatsBalancePlaceholder;
    }

    @Override
    public String kitmapStatsKillstreakPlaceholder() {
        return this.kitmapStatsKillstreakPlaceholder;
    }

    @Override
    public String rebootPlaceholder() {
        return this.rebootPlaceholder;
    }

    @Override
    public String conquestPlaceholder() {
        return this.conquestPlaceholder;
    }

    @Override
    public String conquestFactionFormat() {
        return this.conquestFactionFormat;
    }

    @Override
    public String kothPlaceholder() {
        return this.kothPlaceholder;
    }

    @Override
    public String dtcPlaceholder() {
        return this.dtcPlaceholder;
    }

    @Override
    public String enderDragonPlaceholder() {
        return this.enderDragonPlaceholder;
    }

    @Override
    public String factionFocusTitlePlaceholder() {
        return this.factionFocusTitlePlaceholder;
    }

    @Override
    public String factionFocusDtrPlaceholder() {
        return this.factionFocusDtrPlaceholder;
    }

    @Override
    public String factionFocusHqPlaceholder() {
        return this.factionFocusHqPlaceholder;
    }

    @Override
    public String factionFocusOnlinePlaceholder() {
        return this.factionFocusOnlinePlaceholder;
    }

    @Override
    public String factionRallyTitlePlaceholder() {
        return this.factionRallyTitlePlaceholder;
    }

    @Override
    public String factionRallyWorldPlaceholder() {
        return this.factionRallyWorldPlaceholder;
    }

    @Override
    public String factionRallyLocationPlaceholder() {
        return this.factionRallyLocationPlaceholder;
    }

    @Override
    public boolean factionRallyIncludeYCoordinate() {
        return this.factionRallyIncludeYCoordinate;
    }

    @Override
    public String staffModePlaceholder() {
        return this.staffModePlaceholder;
    }

    @Override
    public String vanishPlaceholder() {
        return this.vanishPlaceholder;
    }

    @Override
    public String visibilityPlaceholder() {
        return this.visibilityPlaceholder;
    }

    @Override
    public String chatModePlaceholder() {
        return this.chatModePlaceholder;
    }

    @Override
    public String gameModePlaceholder() {
        return this.gameModePlaceholder;
    }

    @Override
    public String onlinePlaceholder() {
        return this.onlinePlaceholder;
    }

    @Override
    public String staffSbVanished() {
        return this.staffSbVanished;
    }

    @Override
    public String staffSbVisible() {
        return this.staffSbVisible;
    }

    @Override
    public String staffSbStaffChat() {
        return this.staffSbStaffChat;
    }

    @Override
    public String staffSbGlobal() {
        return this.staffSbGlobal;
    }

    @Override
    public String staffSbSurvival() {
        return this.staffSbSurvival;
    }

    @Override
    public String staffSbCreative() {
        return this.staffSbCreative;
    }

    @Override
    public String abilitiesTitlePlaceholder() {
        return this.abilitiesTitlePlaceholder;
    }

    @Override
    public String abilitiesGlobalCooldownPlaceholder() {
        return this.abilitiesGlobalCooldownPlaceholder;
    }

    @Override
    public String kingTitlePlaceholder() {
        return this.kingTitlePlaceholder;
    }

    @Override
    public String kingKingPlaceholder() {
        return this.kingKingPlaceholder;
    }

    @Override
    public String kingTimeLastedPlaceholder() {
        return this.kingTimeLastedPlaceholder;
    }

    @Override
    public String kingWorldPlaceholder() {
        return this.kingWorldPlaceholder;
    }

    @Override
    public String kingLocationPlaceholder() {
        return this.kingLocationPlaceholder;
    }

    @Override
    public boolean lunarEnabled() {
        return this.lunarEnabled;
    }

    @Override
    public boolean lunarNametagsEnabled() {
        return this.lunarNametagsEnabled;
    }

    @Override
    public String lunarNametagsFaction() {
        return this.lunarNametagsFaction;
    }
}
