package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.display.api.ScoreboardSettings;
import org.bukkit.ChatColor;

public final class LegacyDisplayScoreboardSettings implements ScoreboardSettings {

    @Override
    public String title() {
        return Config.SCOREBOARD_TITLE;
    }

    @Override
    public String lineColor() {
        return Config.SCOREBOARD_LINE_COLOR;
    }

    @Override
    public String linePrefix() {
        return LinePrefix.VALUE;
    }

    @Override
    public boolean lineInvisible() {
        return Config.SCOREBOARD_LINE_INVISIBLE;
    }

    @Override
    public boolean lineAfterEverySection() {
        return Config.SCOREBOARD_LINE_AFTER_EVERY_SECTION;
    }

    @Override
    public boolean footerEnabled() {
        return Config.SCOREBOARD_FOOTER_ENABLED;
    }

    @Override
    public String footerPlaceholder() {
        return Config.SCOREBOARD_FOOTER_PLACEHOLDER;
    }

    @Override
    public String teammateColor() {
        return Config.TEAMMATE_COLOR;
    }

    @Override
    public String allyColor() {
        return Config.ALLY_COLOR;
    }

    @Override
    public String enemyColor() {
        return Config.ENEMY_COLOR;
    }

    @Override
    public String archerTaggedColor() {
        return Config.ARCHER_TAGGED_COLOR;
    }

    @Override
    public String focusedColor() {
        return Config.FOCUSED_COLOR;
    }

    @Override
    public String sotwColor() {
        return Config.SOTW_COLOR;
    }

    @Override
    public String staffModeColor() {
        return Config.STAFF_MODE_COLOR;
    }

    @Override
    public String claimPlaceholder() {
        return Config.CLAIM_PLACEHOLDER;
    }

    @Override
    public boolean kitmapModeEnabled() {
        return Config.KITMAP_MODE_ENABLED;
    }

    @Override
    public String kitmapStatsTitlePlaceholder() {
        return Config.KITMAP_STATS_TITLE_PLACEHOLDER;
    }

    @Override
    public String kitmapStatsKillsPlaceholder() {
        return Config.KITMAP_STATS_KILLS_PLACEHOLDER;
    }

    @Override
    public String kitmapStatsDeathsPlaceholder() {
        return Config.KITMAP_STATS_DEATHS_PLACEHOLDER;
    }

    @Override
    public String kitmapStatsBalancePlaceholder() {
        return Config.KITMAP_STATS_BALANCE_PLACEHOLDER;
    }

    @Override
    public String kitmapStatsKillstreakPlaceholder() {
        return Config.KITMAP_STATS_KILLSTREAK_PLACEHOLDER;
    }

    @Override
    public String rebootPlaceholder() {
        return Config.REBOOT_PLACEHOLDER;
    }

    @Override
    public String conquestPlaceholder() {
        return Config.CONQUEST_PLACEHOLDER;
    }

    @Override
    public String conquestFactionFormat() {
        return Config.CONQUEST_FACTION_FORMAT;
    }

    @Override
    public String kothPlaceholder() {
        return Config.KOTH_PLACEHOLDER;
    }

    @Override
    public String dtcPlaceholder() {
        return Config.DTC_PLACEHOLDER;
    }

    @Override
    public String enderDragonPlaceholder() {
        return Config.ENDER_DRAGON_PLACEHOLDER;
    }

    @Override
    public String factionFocusTitlePlaceholder() {
        return Config.FACTION_FOCUS_TITLE_PLACEHOLDER;
    }

    @Override
    public String factionFocusDtrPlaceholder() {
        return Config.FACTION_FOCUS_DTR_PLACEHOLDER;
    }

    @Override
    public String factionFocusHqPlaceholder() {
        return Config.FACTION_FOCUS_HQ_PLACEHOLDER;
    }

    @Override
    public String factionFocusOnlinePlaceholder() {
        return Config.FACTION_FOCUS_ONLINE_PLACEHOLDER;
    }

    @Override
    public String factionRallyTitlePlaceholder() {
        return Config.FACTION_RALLY_TITLE_PLACEHOLDER;
    }

    @Override
    public String factionRallyWorldPlaceholder() {
        return Config.FACTION_RALLY_WORLD_PLACEHOLDER;
    }

    @Override
    public String factionRallyLocationPlaceholder() {
        return Config.FACTION_RALLY_LOCATION_PLACEHOLDER;
    }

    @Override
    public boolean factionRallyIncludeYCoordinate() {
        return Config.FACTION_RALLY_INCLUDE_Y_COORDINATE;
    }

    @Override
    public String staffModePlaceholder() {
        return Config.STAFFMODE_PLACEHOLDER;
    }

    @Override
    public String vanishPlaceholder() {
        return Config.VANISH_PLACEHOLDER;
    }

    @Override
    public String visibilityPlaceholder() {
        return Config.VISIBILITY_PLACEHOLDER;
    }

    @Override
    public String chatModePlaceholder() {
        return Config.CHATMODE_PLACEHOLDER;
    }

    @Override
    public String gameModePlaceholder() {
        return Config.GAMEMODE_PLACEHOLDER;
    }

    @Override
    public String onlinePlaceholder() {
        return Config.ONLINE_PLACEHOLDER;
    }

    @Override
    public String staffSbVanished() {
        return Config.STAFF_SB_VANISHED;
    }

    @Override
    public String staffSbVisible() {
        return Config.STAFF_SB_VISIBLE;
    }

    @Override
    public String staffSbStaffChat() {
        return Config.STAFF_SB_STAFFCHAT;
    }

    @Override
    public String staffSbGlobal() {
        return Config.STAFF_SB_GLOBAL;
    }

    @Override
    public String staffSbSurvival() {
        return Config.STAFF_SB_SURVIVAL;
    }

    @Override
    public String staffSbCreative() {
        return Config.STAFF_SB_CREATIVE;
    }

    @Override
    public String abilitiesTitlePlaceholder() {
        return Config.ABILITIES_TITLE_PLACEHOLDER;
    }

    @Override
    public String abilitiesGlobalCooldownPlaceholder() {
        return Config.ABILITIES_GLOBAL_COOLDOWN_PLACEHOLDER;
    }

    @Override
    public String kingTitlePlaceholder() {
        return Config.KING_TITLE_PLACEHOLDER;
    }

    @Override
    public String kingKingPlaceholder() {
        return Config.KING_KING_PLACEHOLDER;
    }

    @Override
    public String kingTimeLastedPlaceholder() {
        return Config.KING_TIME_LASTED_PLACEHOLDER;
    }

    @Override
    public String kingWorldPlaceholder() {
        return Config.KING_WORLD_PLACEHOLDER;
    }

    @Override
    public String kingLocationPlaceholder() {
        return Config.KING_LOCATION_PLACEHOLDER;
    }

    @Override
    public boolean lunarEnabled() {
        return Config.LUNAR_CLIENT_API_ENABLED;
    }

    @Override
    public boolean lunarNametagsEnabled() {
        return Config.LUNAR_CLIENT_API_NAMETAGS_ENABLED;
    }

    @Override
    public String lunarNametagsFaction() {
        return Config.LUNAR_CLIENT_API_NAMETAGS_FACTION;
    }

    private static final class LinePrefix {

        private static final String VALUE = Config.SCOREBOARD_LINE_COLOR + ChatColor.STRIKETHROUGH + "------";
    }
}
