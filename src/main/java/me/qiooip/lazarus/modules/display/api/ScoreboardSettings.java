package me.qiooip.lazarus.modules.display.api;

public interface ScoreboardSettings {

    String title();

    String lineColor();

    String linePrefix();

    boolean lineInvisible();

    boolean lineAfterEverySection();

    boolean footerEnabled();

    String footerPlaceholder();

    String teammateColor();

    String allyColor();

    String enemyColor();

    String archerTaggedColor();

    String focusedColor();

    String sotwColor();

    String staffModeColor();

    String claimPlaceholder();

    boolean kitmapModeEnabled();

    String kitmapStatsTitlePlaceholder();

    String kitmapStatsKillsPlaceholder();

    String kitmapStatsDeathsPlaceholder();

    String kitmapStatsBalancePlaceholder();

    String kitmapStatsKillstreakPlaceholder();

    String rebootPlaceholder();

    String conquestPlaceholder();

    String conquestFactionFormat();

    String kothPlaceholder();

    String dtcPlaceholder();

    String enderDragonPlaceholder();

    String factionFocusTitlePlaceholder();

    String factionFocusDtrPlaceholder();

    String factionFocusHqPlaceholder();

    String factionFocusOnlinePlaceholder();

    String factionRallyTitlePlaceholder();

    String factionRallyWorldPlaceholder();

    String factionRallyLocationPlaceholder();

    boolean factionRallyIncludeYCoordinate();

    String staffModePlaceholder();

    String vanishPlaceholder();

    String visibilityPlaceholder();

    String chatModePlaceholder();

    String gameModePlaceholder();

    String onlinePlaceholder();

    String staffSbVanished();

    String staffSbVisible();

    String staffSbStaffChat();

    String staffSbGlobal();

    String staffSbSurvival();

    String staffSbCreative();

    String abilitiesTitlePlaceholder();

    String abilitiesGlobalCooldownPlaceholder();

    String kingTitlePlaceholder();

    String kingKingPlaceholder();

    String kingTimeLastedPlaceholder();

    String kingWorldPlaceholder();

    String kingLocationPlaceholder();

    boolean lunarEnabled();

    boolean lunarNametagsEnabled();

    String lunarNametagsFaction();
}
