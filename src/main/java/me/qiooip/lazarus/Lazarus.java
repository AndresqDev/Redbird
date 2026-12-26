package me.qiooip.lazarus;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import lombok.Getter;
import lombok.Setter;
import me.qiooip.lazarus.commands.manager.CommandManager;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsCommandsWiring;
import me.qiooip.lazarus.compat.lazarus.LegacyDeathbanJsonCodec;
import me.qiooip.lazarus.compat.lazarus.LegacyDeathbanLives;
import me.qiooip.lazarus.compat.lazarus.LegacyDeathbanMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyDeathMessageItems;
import me.qiooip.lazarus.compat.lazarus.LegacyDeathMessageMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyDeathMessageProfiles;
import me.qiooip.lazarus.compat.lazarus.LegacyDeathbanServer;
import me.qiooip.lazarus.compat.lazarus.LegacyDeathbanSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyDtcBroadcasts;
import me.qiooip.lazarus.compat.lazarus.LegacyDtcEvents;
import me.qiooip.lazarus.compat.lazarus.LegacyDtcJsonCodec;
import me.qiooip.lazarus.compat.lazarus.LegacyDtcLocationFormatter;
import me.qiooip.lazarus.compat.lazarus.LegacyDtcLoot;
import me.qiooip.lazarus.compat.lazarus.LegacyDtcMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyDtcRewards;
import me.qiooip.lazarus.compat.lazarus.LegacyDtcSelection;
import me.qiooip.lazarus.compat.lazarus.LegacyDtcSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyCombatLoggerEvents;
import me.qiooip.lazarus.compat.lazarus.LegacyCombatLoggerMetadata;
import me.qiooip.lazarus.compat.lazarus.LegacyCombatLoggerProtections;
import me.qiooip.lazarus.compat.lazarus.LegacyCombatLoggers;
import me.qiooip.lazarus.compat.lazarus.LegacyConquestBroadcasts;
import me.qiooip.lazarus.compat.lazarus.LegacyEnchantLimiterItems;
import me.qiooip.lazarus.compat.lazarus.LegacyEnchantLimiterMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyEnchantLimiterRules;
import me.qiooip.lazarus.compat.lazarus.LegacyEnchantLimiterSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyEnderPearlAbilities;
import me.qiooip.lazarus.compat.lazarus.LegacyEnderPearlMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyEnderPearlSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyEnderPearlTags;
import me.qiooip.lazarus.compat.lazarus.LegacyEnderPearlTimers;
import me.qiooip.lazarus.compat.lazarus.LegacyConquestEvents;
import me.qiooip.lazarus.compat.lazarus.LegacyConquestFactions;
import me.qiooip.lazarus.compat.lazarus.LegacyConquestFormatter;
import me.qiooip.lazarus.compat.lazarus.LegacyConquestJsonCodec;
import me.qiooip.lazarus.compat.lazarus.LegacyConquestMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyConquestSelection;
import me.qiooip.lazarus.compat.lazarus.LegacyConquestSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyConquestSigns;
import me.qiooip.lazarus.compat.lazarus.LegacyDragonBroadcasts;
import me.qiooip.lazarus.compat.lazarus.LegacyDragonFactory;
import me.qiooip.lazarus.compat.lazarus.LegacyDragonFormatter;
import me.qiooip.lazarus.compat.lazarus.LegacyDragonMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyDragonPlayers;
import me.qiooip.lazarus.compat.lazarus.LegacyDragonSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyEotwBroadcasts;
import me.qiooip.lazarus.compat.lazarus.LegacyEotwDeathbans;
import me.qiooip.lazarus.compat.lazarus.LegacyEotwEvents;
import me.qiooip.lazarus.compat.lazarus.LegacyEotwFactions;
import me.qiooip.lazarus.compat.lazarus.LegacyEotwKoths;
import me.qiooip.lazarus.compat.lazarus.LegacyEotwMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyEotwPlayers;
import me.qiooip.lazarus.compat.lazarus.LegacyEotwScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacyEotwSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyEotwTime;
import me.qiooip.lazarus.compat.lazarus.LegacyEotwTimers;
import me.qiooip.lazarus.compat.lazarus.LegacyDragonSpawnStorage;
import me.qiooip.lazarus.compat.lazarus.LegacyLeaderboardEvents;
import me.qiooip.lazarus.compat.lazarus.LegacyLeaderboardFactions;
import me.qiooip.lazarus.compat.lazarus.LegacyLeaderboardJsonCodec;
import me.qiooip.lazarus.compat.lazarus.LegacyLeaderboardLog;
import me.qiooip.lazarus.compat.lazarus.LegacyLeaderboardMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyLeaderboardSettings;
import me.qiooip.lazarus.compat.lazarus.LegacySubclaimEotw;
import me.qiooip.lazarus.compat.lazarus.LegacySubclaimFactions;
import me.qiooip.lazarus.compat.lazarus.LegacySubclaimMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyDynamicBroadcasts;
import me.qiooip.lazarus.compat.lazarus.LegacyDynamicChat;
import me.qiooip.lazarus.compat.lazarus.LegacyDynamicClaims;
import me.qiooip.lazarus.compat.lazarus.LegacyDynamicColors;
import me.qiooip.lazarus.compat.lazarus.LegacyDynamicEvents;
import me.qiooip.lazarus.compat.lazarus.LegacyDynamicItems;
import me.qiooip.lazarus.compat.lazarus.LegacyDynamicMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyDynamicProfiles;
import me.qiooip.lazarus.compat.lazarus.LegacyDynamicRandom;
import me.qiooip.lazarus.compat.lazarus.LegacyDynamicRuntime;
import me.qiooip.lazarus.compat.lazarus.LegacyDynamicScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacyDynamicServer;
import me.qiooip.lazarus.compat.lazarus.LegacyDynamicSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyDynamicTimers;
import me.qiooip.lazarus.compat.lazarus.LegacyDynamicTransfer;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpProtAttackers;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpProtClaims;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpProtClock;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpProtEotw;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpProtEvents;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpProtItems;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpProtMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpProtScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpProtSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpProtTags;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpProtTimers;
import me.qiooip.lazarus.compat.lazarus.LegacySubclaimSettings;
import me.qiooip.lazarus.compat.lazarus.LegacySotwAttackers;
import me.qiooip.lazarus.compat.lazarus.LegacySotwBroadcasts;
import me.qiooip.lazarus.compat.lazarus.LegacySotwClaims;
import me.qiooip.lazarus.compat.lazarus.LegacySotwItems;
import me.qiooip.lazarus.compat.lazarus.LegacySotwMessages;
import me.qiooip.lazarus.compat.lazarus.LegacySotwPlayers;
import me.qiooip.lazarus.compat.lazarus.LegacySotwScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacySotwScoreboard;
import me.qiooip.lazarus.compat.lazarus.LegacySotwSettings;
import me.qiooip.lazarus.compat.lazarus.LegacySotwSpawns;
import me.qiooip.lazarus.compat.lazarus.LegacySotwTime;
import me.qiooip.lazarus.compat.lazarus.LegacySotwTimers;
import me.qiooip.lazarus.compat.lazarus.LegacyStatsInventories;
import me.qiooip.lazarus.compat.lazarus.LegacyStatsItems;
import me.qiooip.lazarus.compat.lazarus.LegacyStatsMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyStatsSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyLogoutMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyLogoutServer;
import me.qiooip.lazarus.compat.lazarus.LegacyLogoutSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyLogoutTimers;
import me.qiooip.lazarus.compat.lazarus.LegacyAutoSmeltDrops;
import me.qiooip.lazarus.compat.lazarus.LegacyAutoSmeltExperience;
import me.qiooip.lazarus.compat.lazarus.LegacyAutoSmeltItems;
import me.qiooip.lazarus.compat.lazarus.LegacyAutoSmeltRandom;
import me.qiooip.lazarus.compat.lazarus.LegacyAutoSmeltSotw;
import me.qiooip.lazarus.compat.lazarus.LegacyAutoSmeltStatistics;
import me.qiooip.lazarus.compat.lazarus.LegacyCombatTagAttackers;
import me.qiooip.lazarus.compat.lazarus.LegacyCombatTagClock;
import me.qiooip.lazarus.compat.lazarus.LegacyCombatTagMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyCombatTagSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyCombatTagTimers;
import me.qiooip.lazarus.compat.lazarus.LegacyKillstreakBroadcasts;
import me.qiooip.lazarus.compat.lazarus.LegacyKillstreakCommands;
import me.qiooip.lazarus.compat.lazarus.LegacyKillstreakMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyKillstreakProfiles;
import me.qiooip.lazarus.compat.lazarus.LegacyKillstreakRewards;
import me.qiooip.lazarus.compat.lazarus.LegacyKillstreakSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyCrowbarClaims;
import me.qiooip.lazarus.compat.lazarus.LegacyCrowbarItems;
import me.qiooip.lazarus.compat.lazarus.LegacyCrowbarMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyCrowbarServer;
import me.qiooip.lazarus.compat.lazarus.LegacyCrowbarSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyStattrakClock;
import me.qiooip.lazarus.compat.lazarus.LegacyStattrakDateFormatter;
import me.qiooip.lazarus.compat.lazarus.LegacyStattrakSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyHeadDropDrops;
import me.qiooip.lazarus.compat.lazarus.LegacyHeadDropItems;
import me.qiooip.lazarus.compat.lazarus.LegacyHeadDropMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyHeadDropSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyRebootBroadcasts;
import me.qiooip.lazarus.compat.lazarus.LegacyRebootMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyRebootScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacyRebootServer;
import me.qiooip.lazarus.compat.lazarus.LegacyRebootTime;
import me.qiooip.lazarus.compat.lazarus.LegacyKitmapClaims;
import me.qiooip.lazarus.compat.lazarus.LegacyKitmapCommands;
import me.qiooip.lazarus.compat.lazarus.LegacyKitmapMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyKitmapScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacyKitmapSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyKitmapTimers;
import me.qiooip.lazarus.compat.lazarus.LegacyKitmapWorlds;
import me.qiooip.lazarus.compat.lazarus.LegacyPortalClaims;
import me.qiooip.lazarus.compat.lazarus.LegacyPortalSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyPotionLimiterMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyPotionLimiterPotions;
import me.qiooip.lazarus.compat.lazarus.LegacyPotionLimiterScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacyPotionLimits;
import me.qiooip.lazarus.compat.lazarus.LegacyRankReviveBroadcasts;
import me.qiooip.lazarus.compat.lazarus.LegacyRankReviveDeathbans;
import me.qiooip.lazarus.compat.lazarus.LegacyRankReviveMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyRankReviveRanks;
import me.qiooip.lazarus.compat.lazarus.LegacyRankReviveServer;
import me.qiooip.lazarus.compat.lazarus.LegacyRankReviveTimers;
import me.qiooip.lazarus.compat.lazarus.LegacySignElevatorClaims;
import me.qiooip.lazarus.compat.lazarus.LegacySignElevatorCombat;
import me.qiooip.lazarus.compat.lazarus.LegacySignElevatorMessages;
import me.qiooip.lazarus.compat.lazarus.LegacySignElevatorSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyDeathSignClock;
import me.qiooip.lazarus.compat.lazarus.LegacyDeathSignDateFormatter;
import me.qiooip.lazarus.compat.lazarus.LegacyDeathSignItems;
import me.qiooip.lazarus.compat.lazarus.LegacyDeathSignSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyMapkitCodec;
import me.qiooip.lazarus.compat.lazarus.LegacyMapkitInventoryFactory;
import me.qiooip.lazarus.compat.lazarus.LegacyMapkitMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyMapkitServer;
import me.qiooip.lazarus.compat.lazarus.LegacyMapkitSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyMapkitStorage;
import me.qiooip.lazarus.compat.lazarus.LegacySalvageDrops;
import me.qiooip.lazarus.compat.lazarus.LegacySalvageItems;
import me.qiooip.lazarus.compat.lazarus.LegacySalvageMessages;
import me.qiooip.lazarus.compat.lazarus.LegacySalvageRandom;
import me.qiooip.lazarus.compat.lazarus.LegacySalvageRecipes;
import me.qiooip.lazarus.compat.lazarus.LegacySalvageServer;
import me.qiooip.lazarus.compat.lazarus.LegacyReclaimBroadcasts;
import me.qiooip.lazarus.compat.lazarus.LegacyReclaimChatPrefix;
import me.qiooip.lazarus.compat.lazarus.LegacyReclaimDispatcher;
import me.qiooip.lazarus.compat.lazarus.LegacyReclaimMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyReclaimRanks;
import me.qiooip.lazarus.compat.lazarus.LegacyReclaimServer;
import me.qiooip.lazarus.compat.lazarus.LegacyPurgeBroadcasts;
import me.qiooip.lazarus.compat.lazarus.LegacyPurgeDurationParser;
import me.qiooip.lazarus.compat.lazarus.LegacyPurgeFormatter;
import me.qiooip.lazarus.compat.lazarus.LegacyPurgeMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyPurgeServer;
import me.qiooip.lazarus.compat.lazarus.LegacyPurgeTimers;
import me.qiooip.lazarus.compat.lazarus.LegacyCobwebRemoverClock;
import me.qiooip.lazarus.compat.lazarus.LegacyCobwebRemoverScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacyCobwebRemoverSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyRecipesRegistrar;
import me.qiooip.lazarus.compat.lazarus.LegacyRecipesSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyRecipesUpdater;
import me.qiooip.lazarus.compat.lazarus.LegacyNetherPortalTrapMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyNetherPortalTrapScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacyGoldenAppleFormatter;
import me.qiooip.lazarus.compat.lazarus.LegacyGoldenAppleMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyGoldenAppleServer;
import me.qiooip.lazarus.compat.lazarus.LegacyGoldenAppleSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyGoldenAppleTimers;
import me.qiooip.lazarus.compat.lazarus.LegacyExpAmplifierSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyDisenchantItems;
import me.qiooip.lazarus.compat.lazarus.LegacyDisenchantMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyDisabledBlocksFormatter;
import me.qiooip.lazarus.compat.lazarus.LegacyDisabledBlocksMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyDisabledBlocksSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyBorderMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyBorderSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyInventoryItems;
import me.qiooip.lazarus.compat.lazarus.LegacyInventoryMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyInventoryServer;
import me.qiooip.lazarus.compat.lazarus.LegacyInventoryStatistics;
import me.qiooip.lazarus.compat.lazarus.LegacyBottleFilling;
import me.qiooip.lazarus.compat.lazarus.LegacyBottleFormatter;
import me.qiooip.lazarus.compat.lazarus.LegacyBottleItems;
import me.qiooip.lazarus.compat.lazarus.LegacyBottleMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyBottleSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyFoundOreBlocks;
import me.qiooip.lazarus.compat.lazarus.LegacyFoundOreMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyFoundOrePlayers;
import me.qiooip.lazarus.compat.lazarus.LegacyFoundOreSettings;
import me.qiooip.lazarus.compat.lazarus.LegacySettingsConfig;
import me.qiooip.lazarus.compat.lazarus.LegacySettingsInventories;
import me.qiooip.lazarus.compat.lazarus.LegacySettingsMessages;
import me.qiooip.lazarus.compat.lazarus.LegacySettingsServer;
import me.qiooip.lazarus.compat.lazarus.LegacyMessagingFormatter;
import me.qiooip.lazarus.compat.lazarus.LegacyMessagingMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyMessagingPrefix;
import me.qiooip.lazarus.compat.lazarus.LegacyMessagingServer;
import me.qiooip.lazarus.compat.lazarus.LegacyMessagingVanish;
import me.qiooip.lazarus.compat.lazarus.LegacyFilterFormatter;
import me.qiooip.lazarus.compat.lazarus.LegacyEndPortalMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyEndPortalSelections;
import me.qiooip.lazarus.compat.lazarus.LegacyEntityLimiterSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyEntityLimits;
import me.qiooip.lazarus.compat.lazarus.LegacyMinecartElevatorClaims;
import me.qiooip.lazarus.compat.lazarus.LegacyMinecartElevatorMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyMinecartElevatorScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacyMinecartElevatorSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyMinecartElevatorTimers;
import me.qiooip.lazarus.compat.lazarus.LegacyMobStackLoggers;
import me.qiooip.lazarus.compat.lazarus.LegacyMobStackSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyMobStackWorlds;
import me.qiooip.lazarus.compat.lazarus.LegacyRankAnnouncements;
import me.qiooip.lazarus.compat.lazarus.LegacyRankAnnouncerMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyRankAnnouncerPlayers;
import me.qiooip.lazarus.compat.lazarus.LegacyRankAnnouncerScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacyRankAnnouncerSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyFilterMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyBlockedCommandsMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyBlockedCommandsSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyChatControlBroadcasts;
import me.qiooip.lazarus.compat.lazarus.LegacyChatControlCooldowns;
import me.qiooip.lazarus.compat.lazarus.LegacyChatControlFormatter;
import me.qiooip.lazarus.compat.lazarus.LegacyChatControlMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyChatControlServer;
import me.qiooip.lazarus.compat.lazarus.LegacyChatControlSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyChatBroadcasts;
import me.qiooip.lazarus.compat.lazarus.LegacyChatColors;
import me.qiooip.lazarus.compat.lazarus.LegacyChatFactions;
import me.qiooip.lazarus.compat.lazarus.LegacyChatMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyChatProfiles;
import me.qiooip.lazarus.compat.lazarus.LegacyChatRanks;
import me.qiooip.lazarus.compat.lazarus.LegacyChatServer;
import me.qiooip.lazarus.compat.lazarus.LegacyChatSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyChatTimers;
import me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsAsync;
import me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsBroadcasts;
import me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsClock;
import me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsCombatLoggers;
import me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsEvents;
import me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsItems;
import me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsNms;
import me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsProfiles;
import me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsServer;
import me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsText;
import me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsTimers;
import me.qiooip.lazarus.compat.lazarus.LegacyBaseCommandsVitals;
import me.qiooip.lazarus.compat.lazarus.LegacyClaimsWiring;
import me.qiooip.lazarus.compat.lazarus.LegacyGlassWiring;
import me.qiooip.lazarus.compat.lazarus.LegacySelectionWiring;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsBroadcasts;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsClock;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsCustomTimers;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsFormatting;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsMemory;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsPlayerTimers;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsReset;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsSaleTimers;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsScoreboards;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsServer;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsUserdata;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsWorld;
import me.qiooip.lazarus.compat.lazarus.LegacyTopCommandsBroadcasts;
import me.qiooip.lazarus.compat.lazarus.LegacyTopCommandsClock;
import me.qiooip.lazarus.compat.lazarus.LegacyTopCommandsConfig;
import me.qiooip.lazarus.compat.lazarus.LegacyTopCommandsCooldowns;
import me.qiooip.lazarus.compat.lazarus.LegacyTopCommandsFactions;
import me.qiooip.lazarus.compat.lazarus.LegacyTopCommandsFormatter;
import me.qiooip.lazarus.compat.lazarus.LegacyTopCommandsMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyTopCommandsMinerEffects;
import me.qiooip.lazarus.compat.lazarus.LegacyTopCommandsPlugin;
import me.qiooip.lazarus.compat.lazarus.LegacyTopCommandsProfiles;
import me.qiooip.lazarus.compat.lazarus.LegacyTopCommandsScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacyTopCommandsServer;
import me.qiooip.lazarus.compat.lazarus.LegacyTopCommandsVanish;
import me.qiooip.lazarus.compat.lazarus.LegacySpawnTeleportMessages;
import me.qiooip.lazarus.compat.lazarus.LegacySpawnTeleportProfiles;
import me.qiooip.lazarus.compat.lazarus.LegacySpawnTeleportSettings;
import me.qiooip.lazarus.compat.lazarus.LegacySpawnTeleportTimers;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffChatBroadcasts;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffChatFormatter;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffChatMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyFreezeAttackers;
import me.qiooip.lazarus.compat.lazarus.LegacyFreezeBroadcasts;
import me.qiooip.lazarus.compat.lazarus.LegacyFreezeEffects;
import me.qiooip.lazarus.compat.lazarus.LegacyFreezeEvents;
import me.qiooip.lazarus.compat.lazarus.LegacyFreezeMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyFreezeScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacyFreezeServer;
import me.qiooip.lazarus.compat.lazarus.LegacyFreezeSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyNotesBroadcasts;
import me.qiooip.lazarus.compat.lazarus.LegacyNotesFormatter;
import me.qiooip.lazarus.compat.lazarus.LegacyNotesMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyStatsStatistics;
import me.qiooip.lazarus.compat.lazarus.LegacyWarpFormatter;
import me.qiooip.lazarus.compat.lazarus.LegacyWarpMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyWarpStorage;
import me.qiooip.lazarus.compat.lazarus.LegacyMountainBroadcasts;
import me.qiooip.lazarus.compat.lazarus.LegacyMountainClaims;
import me.qiooip.lazarus.compat.lazarus.LegacyMountainFormatter;
import me.qiooip.lazarus.compat.lazarus.LegacyMountainJsonCodec;
import me.qiooip.lazarus.compat.lazarus.LegacyMountainMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyMountainScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacyMountainSelection;
import me.qiooip.lazarus.compat.lazarus.LegacyMountainSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyKingBroadcasts;
import me.qiooip.lazarus.compat.lazarus.LegacyKingEvents;
import me.qiooip.lazarus.compat.lazarus.LegacyKingFormatter;
import me.qiooip.lazarus.compat.lazarus.LegacyKingMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyKingPlayers;
import me.qiooip.lazarus.compat.lazarus.LegacyKingRewards;
import me.qiooip.lazarus.compat.lazarus.LegacyKingSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyKothBroadcasts;
import me.qiooip.lazarus.compat.lazarus.LegacyKothFactions;
import me.qiooip.lazarus.compat.lazarus.LegacyKothFormatter;
import me.qiooip.lazarus.compat.lazarus.LegacyKothJsonCodec;
import me.qiooip.lazarus.compat.lazarus.LegacyKothMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyKothScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacyKothSelection;
import me.qiooip.lazarus.compat.lazarus.LegacyKothSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyKothSigns;
import me.qiooip.lazarus.compat.lazarus.LegacyEconomyMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyEconomySettings;
import me.qiooip.lazarus.compat.lazarus.LegacyHologramEvents;
import me.qiooip.lazarus.compat.lazarus.LegacyHologramJsonCodec;
import me.qiooip.lazarus.compat.lazarus.LegacyHologramLeaderboards;
import me.qiooip.lazarus.compat.lazarus.LegacyHologramLocationFormatter;
import me.qiooip.lazarus.compat.lazarus.LegacyHologramMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyHologramPackets;
import me.qiooip.lazarus.compat.lazarus.LegacyHologramPlayers;
import me.qiooip.lazarus.compat.lazarus.LegacyHologramScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacyKitMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyKitSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyLootJsonCodec;
import me.qiooip.lazarus.compat.lazarus.LegacyLootMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyLootSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyPlayerKitDelays;
import me.qiooip.lazarus.compat.lazarus.LegacyProfileEvents;
import me.qiooip.lazarus.compat.lazarus.LegacyProfileFactory;
import me.qiooip.lazarus.compat.lazarus.LegacyProfileJsonCodec;
import me.qiooip.lazarus.compat.lazarus.LegacyProfileLog;
import me.qiooip.lazarus.compat.lazarus.LegacyProfileMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyRestoreBroadcasts;
import me.qiooip.lazarus.compat.lazarus.LegacyRestoreJsonCodec;
import me.qiooip.lazarus.compat.lazarus.LegacyRestoreMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyRestorePlayers;
import me.qiooip.lazarus.compat.lazarus.LegacyRestoreScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacyRestoreSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyRestoreTypeAdapter;
import me.qiooip.lazarus.compat.lazarus.LegacyScheduleEvents;
import me.qiooip.lazarus.compat.lazarus.LegacyScheduleLog;
import me.qiooip.lazarus.compat.lazarus.LegacyScheduleMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyScheduleScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacyScheduleSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyScheduledEventStarter;
import me.qiooip.lazarus.compat.lazarus.LegacySignShopItems;
import me.qiooip.lazarus.compat.lazarus.LegacySignShopMessages;
import me.qiooip.lazarus.compat.lazarus.LegacySignShopScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacySignShopSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffAttackers;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffBroadcasts;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffCapzones;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffClickableBlocks;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffEvents;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffModeQuery;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffPlayers;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffTabRelations;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffTargetStats;
import me.qiooip.lazarus.compat.lazarus.LegacyTerritoryQuery;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.config.ConfigFile;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.database.MongoManager;
import me.qiooip.lazarus.compat.lazarus.LegacyDisplayWiring;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpClaims;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpClock;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpConfigFiles;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpEvents;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpFactions;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpItems;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpLoggerBait;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpMetadata;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpNms;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpPlayers;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpRandom;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpScoreboards;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpServer;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpSotw;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpStaff;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpTimers;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsWiring;
import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.compat.lazarus.LegacyTimersWiring;
import me.qiooip.lazarus.modules.display.ScoreboardModule;
import me.qiooip.lazarus.modules.display.TabModule;
import me.qiooip.lazarus.modules.pvp.PvpModule;
import me.qiooip.lazarus.modules.pvp.api.PvpApi;
import me.qiooip.lazarus.modules.factions.FactionsModule;
import me.qiooip.lazarus.modules.factions.claims.ClaimsModule;
import me.qiooip.lazarus.modules.factions.commands.FactionsCommandsModule;
import me.qiooip.lazarus.modules.factions.glass.GlassModule;
import me.qiooip.lazarus.modules.factions.selection.SelectionModule;
import me.qiooip.lazarus.modules.lunarclient.LunarModule;
import me.qiooip.lazarus.modules.timers.TimersModule;
import me.qiooip.lazarus.modules.conquest.ConquestModule;
import me.qiooip.lazarus.modules.conquest.api.ConquestApi;
import me.qiooip.lazarus.modules.conquest.storage.JsonConquestRepository;
import me.qiooip.lazarus.modules.dragon.DragonModule;
import me.qiooip.lazarus.modules.dragon.api.DragonApi;
import me.qiooip.lazarus.modules.leaderboard.LeaderboardModule;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardApi;
import me.qiooip.lazarus.modules.leaderboard.storage.JsonLeaderboardRepository;
import me.qiooip.lazarus.modules.stats.StatsModule;
import me.qiooip.lazarus.modules.logout.LogoutModule;
import me.qiooip.lazarus.modules.autosmelt.AutoSmeltModule;
import me.qiooip.lazarus.modules.autosmelt.api.AutoSmeltApi;
import me.qiooip.lazarus.modules.combattag.CombatTagModule;
import me.qiooip.lazarus.modules.killstreak.KillstreakModule;
import me.qiooip.lazarus.modules.killstreak.api.KillstreakApi;
import me.qiooip.lazarus.modules.crowbar.CrowbarModule;
import me.qiooip.lazarus.modules.crowbar.api.CrowbarApi;
import me.qiooip.lazarus.modules.stattrak.StattrakModule;
import me.qiooip.lazarus.modules.headdrop.HeadDropModule;
import me.qiooip.lazarus.modules.rankrevive.RankReviveModule;
import me.qiooip.lazarus.modules.rankrevive.api.RankReviveApi;
import me.qiooip.lazarus.modules.signelevator.SignElevatorModule;
import me.qiooip.lazarus.modules.deathsign.DeathSignModule;
import me.qiooip.lazarus.modules.mapkit.MapkitModule;
import me.qiooip.lazarus.modules.mapkit.api.MapkitApi;
import me.qiooip.lazarus.modules.salvage.SalvageModule;
import me.qiooip.lazarus.modules.salvage.api.SalvageApi;
import me.qiooip.lazarus.modules.reclaim.ReclaimModule;
import me.qiooip.lazarus.modules.reclaim.api.ReclaimApi;
import me.qiooip.lazarus.modules.purge.PurgeModule;
import me.qiooip.lazarus.modules.purge.api.PurgeApi;
import me.qiooip.lazarus.modules.cobwebremover.CobwebRemoverModule;
import me.qiooip.lazarus.modules.recipes.RecipesModule;
import me.qiooip.lazarus.modules.netherportaltrap.NetherPortalTrapModule;
import me.qiooip.lazarus.modules.goldenapple.GoldenAppleModule;
import me.qiooip.lazarus.modules.expamplifier.ExpAmplifierModule;
import me.qiooip.lazarus.modules.disenchant.DisenchantModule;
import me.qiooip.lazarus.modules.disabledblocks.DisabledBlocksModule;
import me.qiooip.lazarus.modules.border.BorderModule;
import me.qiooip.lazarus.modules.inventory.InventoryModule;
import me.qiooip.lazarus.modules.inventory.api.InventoryApi;
import me.qiooip.lazarus.modules.bottle.BottleModule;
import me.qiooip.lazarus.modules.bottle.api.BottleApi;
import me.qiooip.lazarus.modules.foundore.FoundOreModule;
import me.qiooip.lazarus.modules.settings.SettingsModule;
import me.qiooip.lazarus.modules.settings.api.SettingsApi;
import me.qiooip.lazarus.modules.messaging.MessagingModule;
import me.qiooip.lazarus.modules.messaging.api.MessagingApi;
import me.qiooip.lazarus.modules.endportal.EndPortalModule;
import me.qiooip.lazarus.modules.entitylimiter.EntityLimiterModule;
import me.qiooip.lazarus.modules.minecartelevator.MinecartElevatorModule;
import me.qiooip.lazarus.modules.mobstack.MobStackModule;
import me.qiooip.lazarus.modules.rankannouncer.RankAnnouncerModule;
import me.qiooip.lazarus.modules.filter.FilterModule;
import me.qiooip.lazarus.modules.filter.api.FilterApi;
import me.qiooip.lazarus.modules.blockedcommands.BlockedCommandsModule;
import me.qiooip.lazarus.modules.chatcontrol.ChatControlModule;
import me.qiooip.lazarus.modules.chatcontrol.api.ChatControlApi;
import me.qiooip.lazarus.modules.chat.ChatModule;
import me.qiooip.lazarus.modules.chat.api.ChatApi;
import me.qiooip.lazarus.modules.spawnteleport.SpawnTeleportModule;
import me.qiooip.lazarus.modules.staffchat.StaffChatModule;
import me.qiooip.lazarus.modules.staffchat.api.StaffChatApi;
import me.qiooip.lazarus.modules.freeze.FreezeModule;
import me.qiooip.lazarus.modules.freeze.api.FreezeApi;
import me.qiooip.lazarus.modules.notes.NotesModule;
import me.qiooip.lazarus.modules.notes.api.NotesApi;
import me.qiooip.lazarus.modules.stats.api.StatsApi;
import me.qiooip.lazarus.modules.warps.WarpModule;
import me.qiooip.lazarus.modules.warps.api.WarpsApi;
import me.qiooip.lazarus.modules.combatlogger.CombatLoggerModule;
import me.qiooip.lazarus.modules.combatlogger.api.CombatLoggerApi;
import me.qiooip.lazarus.modules.deathmessage.DeathMessageModule;
import me.qiooip.lazarus.modules.deathmessage.api.DeathMessageApi;
import me.qiooip.lazarus.modules.dtc.DtcModule;
import me.qiooip.lazarus.modules.dynamic.DynamicModule;
import me.qiooip.lazarus.modules.pvpprot.PvpProtModule;
import me.qiooip.lazarus.modules.subclaim.SubclaimModule;
import me.qiooip.lazarus.modules.sotw.SotwModule;
import me.qiooip.lazarus.modules.sotw.api.SotwApi;
import me.qiooip.lazarus.modules.enchantlimiter.EnchantLimiterModule;
import me.qiooip.lazarus.modules.enderpearl.EnderPearlModule;
import me.qiooip.lazarus.modules.eotw.EotwModule;
import me.qiooip.lazarus.modules.eotw.api.EotwApi;
import me.qiooip.lazarus.modules.dtc.api.DtcApi;
import me.qiooip.lazarus.modules.dtc.storage.JsonDtcRepository;
import me.qiooip.lazarus.modules.king.KingModule;
import me.qiooip.lazarus.modules.king.api.KingApi;
import me.qiooip.lazarus.modules.koth.KothModule;
import me.qiooip.lazarus.modules.koth.api.KothApi;
import me.qiooip.lazarus.modules.koth.storage.JsonKothRepository;
import me.qiooip.lazarus.modules.mountain.MountainModule;
import me.qiooip.lazarus.modules.mountain.api.MountainApi;
import me.qiooip.lazarus.modules.mountain.storage.JsonMountainRepository;
import me.qiooip.lazarus.glass.GlassManager;
import me.qiooip.lazarus.handlers.manager.Handler;
import me.qiooip.lazarus.handlers.manager.HandlerManager;
import me.qiooip.lazarus.integration.vault.Economy_Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyLunarWiring;
import me.qiooip.lazarus.modules.deathban.DeathbanModule;
import me.qiooip.lazarus.modules.deathban.api.DeathbanApi;
import me.qiooip.lazarus.modules.deathban.storage.JsonDeathbanRepository;
import me.qiooip.lazarus.modules.economy.EconomyModule;
import me.qiooip.lazarus.modules.economy.SignShopModule;
import me.qiooip.lazarus.modules.economy.api.EconomyApi;
import me.qiooip.lazarus.modules.hologram.HologramModule;
import me.qiooip.lazarus.modules.hologram.api.HologramApi;
import me.qiooip.lazarus.modules.hologram.storage.JsonHologramRepository;
import me.qiooip.lazarus.modules.kits.KitsModule;
import me.qiooip.lazarus.modules.kits.api.KitsApi;
import me.qiooip.lazarus.modules.kits.storage.Base64KitItemCodec;
import me.qiooip.lazarus.modules.kits.storage.YamlKitRepository;
import me.qiooip.lazarus.modules.loot.LootModule;
import me.qiooip.lazarus.modules.loot.api.LootApi;
import me.qiooip.lazarus.modules.loot.storage.JsonLootRepository;
import me.qiooip.lazarus.modules.reboot.RebootModule;
import me.qiooip.lazarus.modules.reboot.api.RebootApi;
import me.qiooip.lazarus.modules.kitmap.KitmapModule;
import me.qiooip.lazarus.modules.portal.PortalModule;
import me.qiooip.lazarus.modules.potionlimiter.PotionLimiterModule;
import me.qiooip.lazarus.modules.profiles.ProfilesModule;
import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.modules.profiles.storage.JsonProfileStore;
import me.qiooip.lazarus.modules.profiles.storage.MongoProfileStore;
import me.qiooip.lazarus.modules.profiles.storage.ProfileStore;
import me.qiooip.lazarus.modules.profiles.storage.SettingsCodec;
import me.qiooip.lazarus.modules.restore.RestoreModule;
import me.qiooip.lazarus.modules.restore.api.InventoryData;
import me.qiooip.lazarus.modules.restore.api.RestoreApi;
import me.qiooip.lazarus.modules.restore.storage.JsonRestoreRepository;
import me.qiooip.lazarus.modules.schedule.ScheduleModule;
import me.qiooip.lazarus.modules.schedule.api.ScheduleApi;
import me.qiooip.lazarus.modules.staffcommands.StaffCommandsModule;
import me.qiooip.lazarus.modules.basecommands.BaseCommandsModule;
import me.qiooip.lazarus.modules.topcommands.TopCommandsModule;
import me.qiooip.lazarus.modules.schedule.storage.JsonScheduleRepository;
import me.qiooip.lazarus.modules.staff.StaffModule;
import me.qiooip.lazarus.modules.staff.api.StaffModeApi;
import me.qiooip.lazarus.modules.staff.api.VanishApi;
import me.qiooip.lazarus.platform.bukkit.commands.BukkitCommandRegistrar;
import me.qiooip.lazarus.platform.bukkit.events.BukkitListenerRegistrar;
import me.qiooip.lazarus.scoreboard.ScoreboardManager;
import me.qiooip.lazarus.selection.SelectionManager;
import me.qiooip.lazarus.tab.TabManager;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.userdata.settings.Settings;
import me.qiooip.lazarus.utils.Color;
import me.qiooip.lazarus.utils.Datastore;
import me.qiooip.lazarus.utils.GsonUtils;
import me.qiooip.lazarus.utils.ManagerEnabler;
import me.qiooip.lazarus.utils.PlayerUtils;
import me.qiooip.lazarus.utils.gson.FactionTypeAdapter;
import me.qiooip.lazarus.utils.gson.LocationTypeAdapter;
import me.qiooip.lazarus.utils.gson.LootTypeAdapter;
import me.qiooip.lazarus.utils.gson.PlayerTypeAdapter;
import me.qiooip.lazarus.utils.gson.SettingsTypeAdapter;
import me.qiooip.lazarus.utils.item.ItemUtils;
import me.qiooip.lazarus.utils.nms.NmsUtils;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.time.Clock;

@Getter
public class Lazarus extends JavaPlugin {

    @Getter private static Lazarus instance;
    @Setter private boolean fullyEnabled;

    private Gson gson;

    @Setter private ConfigFile config;
    @Setter private ConfigFile language;
    @Setter private ConfigFile scoreboardFile;
    @Setter private ConfigFile tabFile;
    @Setter private ConfigFile classesFile;
    @Setter private ConfigFile limitersFile;
    @Setter private ConfigFile abilitiesFile;
    @Setter private ConfigFile itemsFile;
    private ConfigFile utilitiesFile;

    @Setter private MongoManager mongoManager;
    @Setter private ProfilesApi userdataManager;
    private DeathbanApi deathbanManager;
    private DeathbanModule deathbanModule;
    private EconomyApi economyManager;
    private EconomyModule economyModule;
    private GlassManager glassManager;
    private RestoreApi inventoryRestoreManager;
    private RestoreModule restoreModule;
    private KitsModule kitsModule;
    private FactionsModule factionsModule;
    private ClaimsModule claimsModule;
    private GlassModule glassModule;
    private SelectionModule selectionModule;
    private TimersModule timersModule;
    private Core core;
    private KitsApi kitsApi;
    private LunarModule lunarClientModule;
    private PvpModule pvpModule;
    private SelectionManager selectionManager;
    private SignShopModule signShopModule;
    private StaffModeApi staffModeManager;
    private VanishApi vanishManager;
    private StaffModule staffModule;
    private ScoreboardManager scoreboardManager;
    private ScoreboardModule scoreboardModule;
    private TabModule tabModule;
    @Setter private TabManager tabManager;
    private ChatControlApi chatControlHandler;
    private ChatControlModule chatControlModule;
    private ChatApi chatHandler;
    private ChatModule chatModule;
    private BlockedCommandsModule blockedCommandsModule;
    private BorderModule borderModule;
    private LogoutModule logoutModule;
    private DisabledBlocksModule disabledBlocksModule;
    private DisenchantModule disenchantModule;
    private ExpAmplifierModule expAmplifierModule;
    private GoldenAppleModule goldenAppleModule;
    private NetherPortalTrapModule netherPortalTrapModule;
    private RecipesModule recipesModule;
    private CobwebRemoverModule cobwebRemoverModule;
    private PurgeModule purgeModule;
    private ReclaimModule reclaimModule;
    private AutoSmeltModule autoSmeltModule;
    private SalvageModule salvageModule;
    private MapkitModule mapkitModule;
    private DeathSignModule deathSignModule;
    private SignElevatorModule signElevatorModule;
    private RankReviveModule rankReviveModule;
    private HeadDropModule headDropModule;
    private StattrakModule stattrakModule;
    private CrowbarModule crowbarModule;
    private KillstreakModule killstreakModule;
    private CombatTagModule combatTagModule;
    private SpawnTeleportModule spawnTeleportModule;
    private EndPortalModule endPortalModule;
    private RebootModule rebootModule;
    private PotionLimiterModule potionLimiterModule;
    private PortalModule portalModule;
    private EntityLimiterModule entityLimiterModule;
    private MinecartElevatorModule minecartElevatorModule;
    private CombatLoggerModule combatLoggerModule;
    private EnderPearlModule enderPearlModule;
    private EnchantLimiterModule enchantLimiterModule;
    private HandlerManager handlerManager;
    private DynamicModule dynamicModule;
    private DeathMessageModule deathMessageModule;
    private PvpProtModule pvpProtModule;
    private SotwModule sotwModule;
    private SubclaimModule subclaimModule;
    private KitmapModule kitmapModule;
    private MobStackModule mobStackModule;
    private RankAnnouncerModule rankAnnouncerModule;
    private EotwModule eotwModule;
    private LeaderboardApi leaderboardHandler;
    private LeaderboardModule leaderboardModule;
    private HologramApi hologramManager;
    private HologramModule hologramModule;

    private ConquestApi conquestManager;
    private ConquestModule conquestModule;
    private DragonApi enderDragonManager;
    private DragonModule dragonModule;
    private DtcApi dtcManager;
    private DtcModule dtcModule;
    private KingApi killTheKingManager;
    private KingModule killTheKingModule;
    private KothApi kothManager;
    private KothModule kothModule;
    private MountainApi mountainManager;
    private MountainModule mountainModule;
    private LootApi lootManager;
    private LootModule lootModule;
    private ScheduleModule scheduleModule;
    private TopCommandsModule topCommandsModule;
    private StaffCommandsModule staffCommandsModule;

    private CommandManager commandManager;
    private FactionsCommandsModule factionsCommandsModule;
    private BaseCommandsModule baseCommandsModule;

    private AutoSmeltApi autoSmeltHandler;
    private BottleApi bottleHandler;
    private BottleModule bottleModule;
    private CombatLoggerApi combatLoggerHandler;
    private CrowbarApi crowbarHandler;
    private DeathMessageApi deathMessageHandler;
    private EotwApi eotwHandler;
    private FilterApi filterHandler;
    private FilterModule filterModule;
    private FoundOreModule foundOreModule;
    private FreezeApi freezeHandler;
    private FreezeModule freezeModule;
    private InventoryApi inventoryHandler;
    private InventoryModule inventoryModule;
    private KillstreakApi killstreakHandler;
    private MapkitApi mapkitHandler;
    private MessagingApi messagingHandler;
    private MessagingModule messagingModule;
    private NotesApi notesHandler;
    private NotesModule notesModule;
    private PurgeApi purgeHandler;
    private RankReviveApi rankReviveHandler;
    private RebootApi rebootHandler;
    private ReclaimApi reclaimHandler;
    private SalvageApi salvageHandler;
    private SettingsApi settingsHandler;
    private SettingsModule settingsModule;
    private SotwApi sotwHandler;
    private StaffChatApi staffChatHandler;
    private StaffChatModule staffChatModule;
    private StatsApi statsHandler;
    private StatsModule statsModule;
    private WarpsApi warpsHandler;
    private WarpModule warpsModule;

    @Override
    public void onEnable() {
        instance = this;
        this.core = new Core(this.getLogger());

        Config.START_TIME = System.currentTimeMillis();
        NmsUtils.init();

        Bukkit.getMessenger().registerOutgoingPluginChannel(this, "BungeeCord");

        this.log("&3===&b=============================================&3===");
        this.log("- &bName&7: Lazarus");
        this.log("- &bVersion&7: " + this.getDescription().getVersion());
        this.log("- &bAuthor&7: qIooIp");

        try {
            this.config = new ConfigFile("config.yml");
            this.language = new ConfigFile("language.yml");
            this.scoreboardFile = new ConfigFile("scoreboard.yml");
            this.tabFile = new ConfigFile("tab.yml");
            this.classesFile = new ConfigFile("classes.yml");
            this.limitersFile = new ConfigFile("limiters.yml");
            this.abilitiesFile = new ConfigFile("abilities.yml");
            this.itemsFile = new ConfigFile("items.yml");
            this.utilitiesFile = new ConfigFile("utilities.yml");
        } catch(RuntimeException e) {
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }

        this.log("");
        this.log("- &7Using &c" + Datastore.DATASTORE + " &7datastore.");
        this.log("");

        this.beforeInit();

        if(!this.checkLunarClient()) return;

        try {
            this.setupDatastore();
            
            this.setupManagers();
            this.setupHandlers();
        } catch(Exception e) {
            this.log("&4===&c=============================================&4===");
            this.log("   &cError occurred while enabling Lazarus. Error:");
            this.log("");

            e.printStackTrace();

            this.log("");
            this.log("&4===&c=============================================&4===");
            if(this.core != null) {
                this.core.stop();
            }
            Bukkit.getPluginManager().disablePlugin(this);
        }
    }

    @Override
    public void onDisable() {
        if(!this.fullyEnabled) return;

        this.log("&3===&b=============================================&3===");
        this.log("- &7Disabling Lazarus " + this.getDescription().getVersion());
        this.log("");

        this.core.stop("scoreboard");
        if(Config.TAB_ENABLED) this.core.stop("tab");

        ClaimManager.getInstance().disable();
        FactionsManager.getInstance().disable();
        TimerManager.getInstance().disable();
        this.core.stop("profiles");

        this.disableManagers();
        this.disableGameManagers();
        this.disableCommandManagers();
        this.core.stop();

        if(Datastore.DATASTORE == Datastore.MONGO) {
            this.mongoManager.disable();
        }

        NmsUtils.getInstance().disable();
        Bukkit.getServicesManager().unregisterAll(this);

        this.log("&3===&b=============================================&3===");
    }

    private void disableManagers() {
        this.core.stop("deathban");
        this.core.stop("combatlogger");
        this.core.stop("enderpearl");
        this.core.stop("enchantlimiter");
        this.handlerManager.disable();
        this.core.stop("dynamic");
        this.core.stop("deathmessage");
        this.core.stop("pvpprot");
        this.core.stop("sotw");
        this.core.stop("subclaim");
        this.core.stop("staffcommands");
        this.core.stop("leaderboard");
        this.core.stop("stats");
        this.core.stop("warps");
        this.core.stop("notes");
        this.core.stop("freeze");
        this.core.stop("staffchat");
        this.core.stop("chatcontrol");
        this.core.stop("chat");
        this.core.stop("blockedcommands");
        this.core.stop("border");
        this.core.stop("logout");
        this.core.stop("disabledblocks");
        this.core.stop("disenchant");
        this.core.stop("expamplifier");
        this.core.stop("goldenapple");
        this.core.stop("netherportaltrap");
        this.core.stop("recipes");
        this.core.stop("cobwebremover");
        this.core.stop("purge");
        this.core.stop("reclaim");
        this.core.stop("autosmelt");
        this.core.stop("salvage");
        this.core.stop("mapkit");
        this.core.stop("deathsign");
        this.core.stop("signelevator");
        this.core.stop("rankrevive");
        this.core.stop("headdrop");
        this.core.stop("stattrak");
        this.core.stop("crowbar");
        this.core.stop("killstreak");
        this.core.stop("combattag");
        this.core.stop("spawnteleport");
        this.core.stop("endportal");
        this.core.stop("reboot");
        this.core.stop("potionlimiter");
        this.core.stop("portal");
        this.core.stop("entitylimiter");
        this.core.stop("minecartelevator");
        this.core.stop("kitmap");
        this.core.stop("mobstack");
        this.core.stop("rankannouncer");
        this.core.stop("eotw");
        this.core.stop("filter");
        this.core.stop("foundore");
        this.core.stop("bottle");
        this.core.stop("inventory");
        this.core.stop("messaging");
        this.core.stop("settings");
        this.core.stop("glass");
        this.core.stop("restore");
        this.core.stop("kits");
        this.core.stop("pvp");
        this.core.stop("selection");
        this.core.stop("sign-shop");
        this.core.stop("staff");
        this.core.stop("hologram");
        this.core.stop("topcommands");
        this.core.stop("lunarclient");
    }

    private void disableGameManagers() {
        this.core.stop("conquest");
        this.core.stop("dragon");
        this.core.stop("dtc");
        this.core.stop("king");
        this.core.stop("koth");
        this.core.stop("mountain");
        this.core.stop("loot");
        this.core.stop("schedule");
    }

    private void disableCommandManagers() {
        this.core.stop("basecommands");
        this.commandManager.disable();
        this.core.stop("factionscommands");
    }

    private void beforeInit() {
        ItemUtils.setupItemStackMaps();
        PlayerUtils.setupMetadataValue();

        this.registerGson();
        this.registerVaultSupport();

        new Config();
        new Language();

        if(Config.TAB_ENABLED && Bukkit.getMaxPlayers() < 60) {
            this.log("&4===&c=============================================&4===");
            this.log("     &cIncrease your slot number to at least 60");
            this.log("          &cfor your tab to work properly!");
            this.log("&4===&c=============================================&4===");
            this.log("");
        }
    }
    
    private boolean checkLunarClient() {
        if(Config.LUNAR_CLIENT_API_ENABLED && !Bukkit.getPluginManager().isPluginEnabled("LunarClient-API")) {
            this.log("&4===&c=============================================&4===");
            this.log("       &cLunar client support is enabled, but");
            this.log("            &cLunarClient-API is missing!");
            this.log("&4===&c=============================================&4===");
            Bukkit.getPluginManager().disablePlugin(this);
            return false;
        }
        
        return true;
    }

    private void setupDatastore() {
        if(Datastore.DATASTORE == Datastore.JSON) {
            FactionsModule module = LegacyFactionsWiring.createJsonModule(this);
            FactionsManager.attach(module);
            this.factionsModule = module;
            this.core.register(module);
            this.core.start();
            this.claimsModule = LegacyClaimsWiring.createJsonModule(this);
            ClaimManager.attach(this.claimsModule);
            this.core.register(this.claimsModule);
            this.core.start();
            this.startProfilesModule(new JsonProfileStore(Config.USERDATA_DIR,
                new LegacyProfileJsonCodec(this.getGson())));
        } else {
            this.mongoManager = new MongoManager();
            FactionsModule module = LegacyFactionsWiring.createMongoModule(this);
            FactionsManager.attach(module);
            this.factionsModule = module;
            this.core.register(module);
            this.core.start();
            this.claimsModule = LegacyClaimsWiring.createMongoModule(this);
            ClaimManager.attach(this.claimsModule);
            this.core.register(this.claimsModule);
            this.core.start();
            this.startProfilesModule(new MongoProfileStore(this.mongoManager.getUserdataRepo(), new SettingsCodec()));
        }

        TimersModule timersModule = LegacyTimersWiring.createModule();
        TimerManager.attach(timersModule);
        this.timersModule = timersModule;
        this.core.register(timersModule);
        this.core.start();
    }

    private void startProfilesModule(ProfileStore store) {
        ProfilesModule module = new ProfilesModule(
            store,
            new LegacyProfileFactory(),
            new LegacyProfileEvents(),
            new LegacyProfileMessages(),
            new LegacyProfileLog(),
            () -> Bukkit.getOnlinePlayers(),
            task -> Bukkit.getScheduler().runTaskAsynchronously(this, task),
            new BukkitListenerRegistrar(this));

        this.core.register(module);
        this.core.start();
        this.userdataManager = module;
    }

    private void setupManagers() throws Exception {
        for(Field field : this.getClass().getDeclaredFields()) {
            if(field.getType() == ScoreboardManager.class) {
                field.setAccessible(true);
                this.scoreboardModule = LegacyDisplayWiring.createScoreboardModule(this);
                this.scoreboardManager = ScoreboardManager.attach(this.scoreboardModule);
                this.core.register(this.scoreboardModule);
                this.core.start();
                field.set(this, this.scoreboardManager);
                continue;
            }
            if(field.getType() == GlassManager.class) {
                field.setAccessible(true);
                this.glassModule = LegacyGlassWiring.createModule(this);
                this.glassManager = new GlassManager(this.glassModule);
                this.core.register(this.glassModule);
                this.core.start();
                field.set(this, this.glassManager);
                continue;
            }
            if(field.getType() == SelectionManager.class) {
                field.setAccessible(true);
                this.selectionModule = LegacySelectionWiring.createModule(this);
                this.selectionManager = new SelectionManager(this.selectionModule);
                this.core.register(this.selectionModule);
                this.core.start();
                field.set(this, this.selectionManager);
                continue;
            }
            if(field.getType() == ChatControlModule.class) {
                this.startChatControlModule();
                continue;
            }
            if(field.getType() == ChatModule.class) {
                this.startChatModule();
                continue;
            }
            if(field.getType() == BlockedCommandsModule.class) {
                this.startBlockedCommandsModule();
                continue;
            }
            if(field.getType() == BorderModule.class) {
                this.startBorderModule();
                continue;
            }
            if(field.getType() == LogoutModule.class) {
                this.startLogoutModule();
                continue;
            }
            if(field.getType() == DisabledBlocksModule.class) {
                this.startDisabledBlocksModule();
                continue;
            }
            if(field.getType() == DisenchantModule.class) {
                this.startDisenchantModule();
                continue;
            }
            if(field.getType() == ExpAmplifierModule.class) {
                this.startExpAmplifierModule();
                continue;
            }
            if(field.getType() == GoldenAppleModule.class) {
                this.startGoldenAppleModule();
                continue;
            }
            if(field.getType() == NetherPortalTrapModule.class) {
                this.startNetherPortalTrapModule();
                continue;
            }
            if(field.getType() == RecipesModule.class) {
                this.startRecipesModule();
                continue;
            }
            if(field.getType() == CobwebRemoverModule.class) {
                this.startCobwebRemoverModule();
                continue;
            }
            if(field.getType() == PurgeModule.class) {
                this.startPurgeModule();
                continue;
            }
            if(field.getType() == ReclaimModule.class) {
                this.startReclaimModule();
                continue;
            }
            if(field.getType() == AutoSmeltModule.class) {
                this.startAutoSmeltModule();
                continue;
            }
            if(field.getType() == SalvageModule.class) {
                this.startSalvageModule();
                continue;
            }
            if(field.getType() == MapkitModule.class) {
                this.startMapkitModule();
                continue;
            }
            if(field.getType() == DeathSignModule.class) {
                this.startDeathSignModule();
                continue;
            }
            if(field.getType() == SignElevatorModule.class) {
                this.startSignElevatorModule();
                continue;
            }
            if(field.getType() == RankReviveModule.class) {
                this.startRankReviveModule();
                continue;
            }
            if(field.getType() == HeadDropModule.class) {
                this.startHeadDropModule();
                continue;
            }
            if(field.getType() == StattrakModule.class) {
                this.startStattrakModule();
                continue;
            }
            if(field.getType() == CrowbarModule.class) {
                this.startCrowbarModule();
                continue;
            }
            if(field.getType() == KillstreakModule.class) {
                this.startKillstreakModule();
                continue;
            }
            if(field.getType() == CombatTagModule.class) {
                this.startCombatTagModule();
                continue;
            }
            if(field.getType() == SpawnTeleportModule.class) {
                this.startSpawnTeleportModule();
                continue;
            }
            if(field.getType() == EndPortalModule.class) {
                this.startEndPortalModule();
                continue;
            }
            if(field.getType() == RebootModule.class) {
                this.startRebootModule();
                continue;
            }
            if(field.getType() == PotionLimiterModule.class) {
                this.startPotionLimiterModule();
                continue;
            }
            if(field.getType() == PortalModule.class) {
                this.startPortalModule();
                continue;
            }
            if(field.getType() == EntityLimiterModule.class) {
                this.startEntityLimiterModule();
                continue;
            }
            if(field.getType() == MinecartElevatorModule.class) {
                this.startMinecartElevatorModule();
                continue;
            }
            if(field.getType() == KitmapModule.class) {
                this.startKitmapModule();
                continue;
            }
            if(field.getType() == MobStackModule.class) {
                this.startMobStackModule();
                continue;
            }
            if(field.getType() == RankAnnouncerModule.class) {
                this.startRankAnnouncerModule();
                continue;
            }
            if(field.getType() == CombatLoggerModule.class) {
                this.startCombatLoggerModule();
                continue;
            }
            if(field.getType() == EnderPearlModule.class) {
                this.startEnderPearlModule();
                continue;
            }
            if(field.getType() == EnchantLimiterModule.class) {
                this.startEnchantLimiterModule();
                continue;
            }
            if(field.getType() == DynamicModule.class) {
                this.startDynamicModule();
                continue;
            }
            if(field.getType() == DeathMessageModule.class) {
                this.startDeathMessageModule();
                continue;
            }
            if(field.getType() == PvpProtModule.class) {
                this.startPvpProtModule();
                continue;
            }
            if(field.getType() == SotwModule.class) {
                this.startSotwModule();
                continue;
            }
            if(field.getType() == SubclaimModule.class) {
                this.startSubclaimModule();
                continue;
            }
            if(field.getType() == EotwModule.class) {
                this.startEotwModule();
                continue;
            }
            if(field.getType() == BottleModule.class) {
                this.startBottleModule();
                continue;
            }
            if(field.getType() == FilterModule.class) {
                this.startFilterModule();
                continue;
            }
            if(field.getType() == FoundOreModule.class) {
                this.startFoundOreModule();
                continue;
            }
            if(field.getType() == MessagingModule.class) {
                this.startMessagingModule();
                continue;
            }
            if(field.getType() == SettingsModule.class) {
                this.startSettingsModule();
                continue;
            }
            if(field.getType() == DeathbanModule.class) {
                this.startDeathbanModule();
                continue;
            }
            if(field.getType() == EconomyModule.class) {
                this.startEconomyModule();
                continue;
            }
            if(field.getType() == RestoreModule.class) {
                this.startRestoreModule();
                continue;
            }
            if(field.getType() == KitsModule.class) {
                this.startKitsModule();
                continue;
            }
            if(field.getType() == SignShopModule.class) {
                this.startSignShopModule();
                continue;
            }
            if(field.getType() == StaffModule.class) {
                this.startStaffModule();
                continue;
            }
            if(field.getType() == HologramModule.class) {
                this.startHologramModule();
                continue;
            }
            if(field.getType() == LootModule.class) {
                this.startLootModule();
                continue;
            }
            if(field.getType() == ScheduleModule.class) {
                this.startScheduleModule();
                continue;
            }
            if(field.getType() == ConquestModule.class) {
                this.startConquestModule();
                continue;
            }
            if(field.getType() == DragonModule.class) {
                this.startDragonModule();
                continue;
            }
            if(field.getType() == LeaderboardModule.class) {
                this.startLeaderboardModule();
                continue;
            }
            if(field.getType() == StatsModule.class) {
                this.startStatsModule();
                continue;
            }
            if(field.getType() == WarpModule.class) {
                this.startWarpsModule();
                continue;
            }
            if(field.getType() == NotesModule.class) {
                this.startNotesModule();
                continue;
            }
            if(field.getType() == FreezeModule.class) {
                this.startFreezeModule();
                continue;
            }
            if(field.getType() == InventoryModule.class) {
                this.startInventoryModule();
                continue;
            }
            if(field.getType() == StaffChatModule.class) {
                this.startStaffChatModule();
                continue;
            }
            if(field.getType() == DtcModule.class) {
                this.startDtcModule();
                continue;
            }
            if(field.getType() == KingModule.class) {
                this.startKingModule();
                continue;
            }
            if(field.getType() == KothModule.class) {
                this.startKothModule();
                continue;
            }
            if(field.getType() == MountainModule.class) {
                this.startMountainModule();
                continue;
            }
            if(field.getType() == StaffCommandsModule.class) {
                this.startStaffCommandsModule();
                continue;
            }
            if(field.getType() == TopCommandsModule.class) {
                this.startTopCommandsModule();
                continue;
            }
            if(field.getType() == BaseCommandsModule.class) {
                this.startBaseCommandsModule();
                continue;
            }
            if(field.getType() == FactionsCommandsModule.class) {
                this.startFactionsCommandsModule();
                continue;
            }
            if(field.getType() == PvpModule.class) {
                this.startPvpModule();
                continue;
            }
            if(!ManagerEnabler.class.isAssignableFrom(field.getType())) continue;

            field.setAccessible(true);

            Constructor<?> constructor = field.getType().getDeclaredConstructor();
            field.set(this, constructor.newInstance());
        }

        if(Config.TAB_ENABLED) {
            this.tabModule = LegacyDisplayWiring.createTabModule(this);
            this.tabManager = TabManager.attach(this.tabModule);
            this.core.register(this.tabModule);
            this.core.start();
        }

        this.startLunarClientModule();
    }

    public PvpApi getPvpApi() {
        return this.pvpModule;
    }

    private void startPvpModule() {
        BukkitListenerRegistrar listenerRegistrar = new BukkitListenerRegistrar(this);
        BukkitCommandRegistrar commandRegistrar = new BukkitCommandRegistrar(
            NmsUtils.getInstance().getCommandMap(), () -> Config.DISABLED_LAZARUS_COMMANDS);

        PvpModule module = new PvpModule(
            new LegacyPvpSettings(), new LegacyPvpConfigFiles(), new LegacyPvpMessages(),
            new LegacyPvpTimers(), new LegacyPvpClaims(), new LegacyPvpFactions(), new LegacyPvpNms(),
            new LegacyPvpScheduler(), new LegacyPvpMetadata(), new LegacyPvpItems(), new LegacyPvpPlayers(),
            new LegacyPvpServer(), new LegacyPvpSotw(), new LegacyPvpStaff(), new LegacyPvpScoreboards(),
            new LegacyPvpLoggerBait(), new LegacyPvpEvents(listenerRegistrar), new LegacyPvpClock(),
            new LegacyPvpRandom(), listenerRegistrar, commandRegistrar);

        for(me.qiooip.lazarus.modules.pvp.api.AbilityType type
            : me.qiooip.lazarus.modules.pvp.api.AbilityType.values()) {
            me.qiooip.lazarus.abilities.AbilityType.valueOf(type.name()).setDisplayName(type.getDisplayName());
        }

        this.pvpModule = module;
        this.core.register(module);
        this.core.start();
    }

    private void startLunarClientModule() {
        LunarModule module = LegacyLunarWiring.createModuleIfEnabled(this);
        if(module == null) return;

        this.core.register(module);
        this.core.start();
        this.lunarClientModule = module;
    }

    private void startConquestModule() {
        BukkitListenerRegistrar listenerRegistrar = new BukkitListenerRegistrar(this);
        ConquestModule module = new ConquestModule(
            new JsonConquestRepository(new File(Config.GAMES_DIR, "conquest.json"), new LegacyConquestJsonCodec()),
            new LegacyConquestSettings(),
            new LegacyConquestMessages(),
            new LegacyConquestBroadcasts(),
            new LegacyConquestFormatter(),
            new LegacyConquestFactions(),
            new LegacyConquestEvents(listenerRegistrar),
            new LegacyConquestSelection(),
            new LegacyConquestSigns(),
            () -> this.lootManager,
            listenerRegistrar,
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(), () -> Config.DISABLED_LAZARUS_COMMANDS));

        this.core.register(module);
        this.core.start();
        this.conquestModule = module;
        this.conquestManager = module;
    }

    private void startDragonModule() {
        DragonModule module = new DragonModule(
            new LegacyDragonSettings(),
            new LegacyDragonMessages(),
            new LegacyDragonBroadcasts(),
            new LegacyDragonFormatter(),
            new LegacyDragonFactory(),
            new LegacyDragonSpawnStorage(),
            new LegacyDragonPlayers(),
            () -> this.lootManager,
            new BukkitListenerRegistrar(this),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(), () -> Config.DISABLED_LAZARUS_COMMANDS));

        this.core.register(module);
        this.core.start();
        this.dragonModule = module;
        this.enderDragonManager = module;
    }

    private void startLeaderboardModule() {
        LeaderboardModule module = new LeaderboardModule(
            new JsonLeaderboardRepository(new File(Config.LEADERBOARDS_DIR, "players.json"),
                new File(Config.LEADERBOARDS_DIR, "factions.json"), new LegacyLeaderboardJsonCodec()),
            new LegacyLeaderboardSettings(),
            new LegacyLeaderboardMessages(),
            new LegacyLeaderboardEvents(new BukkitListenerRegistrar(this)),
            new LegacyLeaderboardFactions(),
            new LegacyLeaderboardLog(),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(), () -> Config.DISABLED_LAZARUS_COMMANDS));

        this.core.register(module);
        this.core.start();
        this.leaderboardModule = module;
        this.leaderboardHandler = module;
    }

    private void startStatsModule() {
        StatsModule module = new StatsModule(
            new LegacyStatsSettings(),
            new LegacyStatsMessages(),
            new LegacyStatsItems(),
            new LegacyStatsInventories(),
            new LegacyStatsStatistics(),
            this.userdataManager,
            new BukkitListenerRegistrar(this),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(), () -> Config.DISABLED_LAZARUS_COMMANDS));

        this.core.register(module);
        this.core.start();
        this.statsModule = module;
        this.statsHandler = module;
    }

    private void startWarpsModule() {
        WarpModule module = new WarpModule(
            new LegacyWarpStorage(),
            new LegacyWarpMessages(),
            new LegacyWarpFormatter(),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(), () -> Config.DISABLED_LAZARUS_COMMANDS));

        this.core.register(module);
        this.core.start();
        this.warpsModule = module;
        this.warpsHandler = module;
    }

    private void startNotesModule() {
        NotesModule module = new NotesModule(
            this.userdataManager,
            new LegacyNotesMessages(),
            new LegacyNotesFormatter(),
            new LegacyNotesBroadcasts(),
            new BukkitListenerRegistrar(this),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(), () -> Config.DISABLED_LAZARUS_COMMANDS));

        this.core.register(module);
        this.core.start();
        this.notesModule = module;
        this.notesHandler = module;
    }

    private void startFreezeModule() {
        FreezeModule module = new FreezeModule(
            new LegacyFreezeSettings(),
            new LegacyFreezeMessages(),
            new LegacyFreezeEvents(),
            new LegacyFreezeBroadcasts(),
            new LegacyFreezeServer(),
            new LegacyFreezeScheduler(this),
            new LegacyFreezeEffects(),
            new LegacyFreezeAttackers(),
            new BukkitListenerRegistrar(this),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(), () -> Config.DISABLED_LAZARUS_COMMANDS));

        this.core.register(module);
        this.core.start();
        this.freezeModule = module;
        this.freezeHandler = module;
    }

    private void startSettingsModule() {
        SettingsModule module = new SettingsModule(
            this.userdataManager,
            new LegacySettingsConfig(),
            new LegacySettingsMessages(),
            new LegacySettingsInventories(),
            new LegacySettingsServer(),
            new BukkitListenerRegistrar(this),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(), () -> Config.DISABLED_LAZARUS_COMMANDS));

        this.core.register(module);
        this.core.start();
        this.settingsModule = module;
        this.settingsHandler = module;
    }

    private void startMessagingModule() {
        MessagingModule module = new MessagingModule(
            this.userdataManager,
            new LegacyMessagingMessages(),
            new LegacyMessagingPrefix(this.chatHandler),
            new LegacyMessagingFormatter(),
            new LegacyMessagingServer(),
            new LegacyMessagingVanish(),
            new BukkitListenerRegistrar(this),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(), () -> Config.DISABLED_LAZARUS_COMMANDS));

        this.core.register(module);
        this.core.start();
        this.messagingModule = module;
        this.messagingHandler = module;
    }

    private void startInventoryModule() {
        InventoryModule module = new InventoryModule(
            this.userdataManager,
            new LegacyInventoryMessages(),
            new LegacyInventoryItems(),
            new LegacyInventoryStatistics(),
            new LegacyInventoryServer(),
            new BukkitListenerRegistrar(this),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(), () -> Config.DISABLED_LAZARUS_COMMANDS));

        this.core.register(module);
        this.core.start();
        this.inventoryModule = module;
        this.inventoryHandler = module;
    }

    private void startBottleModule() {
        BottleModule module = new BottleModule(
            new LegacyBottleSettings(),
            new LegacyBottleMessages(),
            new LegacyBottleItems(),
            new LegacyBottleFormatter(),
            new LegacyBottleFilling(),
            new BukkitListenerRegistrar(this),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(), () -> Config.DISABLED_LAZARUS_COMMANDS));

        this.core.register(module);
        this.core.start();
        this.bottleModule = module;
        this.bottleHandler = module;
    }

    private void startFoundOreModule() {
        FoundOreModule module = new FoundOreModule(
            this.userdataManager,
            this.chatControlHandler,
            new LegacyFoundOreSettings(),
            new LegacyFoundOreMessages(),
            new LegacyFoundOreBlocks(),
            new LegacyFoundOrePlayers(),
            new BukkitListenerRegistrar(this));

        this.core.register(module);
        this.core.start();
        this.foundOreModule = module;
    }

    private void startFilterModule() {
        FilterModule module = new FilterModule(
            new LegacyFilterMessages(),
            new LegacyFilterFormatter(),
            new BukkitListenerRegistrar(this),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(), () -> Config.DISABLED_LAZARUS_COMMANDS));

        this.core.register(module);
        this.core.start();
        this.filterModule = module;
        this.filterHandler = module;
    }

    private void startAutoSmeltModule() {
        AutoSmeltModule module = new AutoSmeltModule(
            new LegacyAutoSmeltRandom(),
            new LegacyAutoSmeltItems(),
            new LegacyAutoSmeltDrops(),
            new LegacyAutoSmeltStatistics(),
            new LegacyAutoSmeltExperience(),
            new LegacyAutoSmeltSotw(),
            new BukkitListenerRegistrar(this));

        this.core.register(module);
        this.core.start();
        this.autoSmeltModule = module;
        this.autoSmeltHandler = module;
    }

    private void startRankAnnouncerModule() {
        RankAnnouncerModule module = new RankAnnouncerModule(
            new LegacyRankAnnouncerSettings(),
            new LegacyRankAnnouncements(),
            new LegacyRankAnnouncerScheduler(),
            new LegacyRankAnnouncerPlayers(),
            new LegacyRankAnnouncerMessages());

        this.core.register(module);
        this.core.start();
        this.rankAnnouncerModule = module;
    }

    private void startCombatLoggerModule() {
        CombatLoggerModule module = new CombatLoggerModule(
            new LegacyCombatLoggers(),
            new LegacyCombatLoggerEvents(),
            new LegacyCombatLoggerProtections(),
            new LegacyCombatLoggerMetadata(),
            new BukkitListenerRegistrar(this));

        this.core.register(module);
        this.core.start();
        this.combatLoggerModule = module;
        this.combatLoggerHandler = module;
    }

    private void startEotwModule() {
        EotwModule module = new EotwModule(
            new LegacyEotwSettings(),
            new LegacyEotwKoths(),
            new LegacyEotwFactions(),
            new LegacyEotwDeathbans(),
            new LegacyEotwBroadcasts(),
            new LegacyEotwTimers(),
            new LegacyEotwPlayers(),
            new LegacyEotwScheduler(),
            new LegacyEotwEvents(new BukkitListenerRegistrar(this)),
            new LegacyEotwMessages(),
            new LegacyEotwTime(),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(),
                () -> Config.DISABLED_LAZARUS_COMMANDS));

        this.core.register(module);
        this.core.start();
        this.eotwModule = module;
        this.eotwHandler = module;
    }

    private void startEnderPearlModule() {
        EnderPearlModule module = new EnderPearlModule(
            new LegacyEnderPearlSettings(),
            new LegacyEnderPearlTimers(),
            new LegacyEnderPearlAbilities(),
            new LegacyEnderPearlTags(),
            new LegacyEnderPearlMessages(),
            new BukkitListenerRegistrar(this));

        this.core.register(module);
        this.core.start();
        this.enderPearlModule = module;
    }

    private void startEnchantLimiterModule() {
        EnchantLimiterModule module = new EnchantLimiterModule(
            new LegacyEnchantLimiterRules(),
            new LegacyEnchantLimiterSettings(),
            new LegacyEnchantLimiterMessages(),
            new LegacyEnchantLimiterItems(),
            new BukkitListenerRegistrar(this));

        this.core.register(module);
        this.core.start();
        this.enchantLimiterModule = module;
    }

    private void startDeathMessageModule() {
        DeathMessageModule module = new DeathMessageModule(
            new LegacyDeathMessageMessages(),
            new LegacyDeathMessageProfiles(),
            new LegacyDeathMessageItems(),
            new BukkitListenerRegistrar(this));

        this.core.register(module);
        this.core.start();
        this.deathMessageModule = module;
        this.deathMessageHandler = module;
    }

    private void startDynamicModule() {
        BukkitListenerRegistrar listenerRegistrar = new BukkitListenerRegistrar(this);
        DynamicModule module = new DynamicModule(
            new LegacyDynamicSettings(),
            new LegacyDynamicMessages(),
            new LegacyDynamicClaims(),
            new LegacyDynamicRuntime(),
            new LegacyDynamicItems(),
            new LegacyDynamicScheduler(),
            new LegacyDynamicProfiles(),
            new LegacyDynamicTimers(),
            new LegacyDynamicRandom(),
            new LegacyDynamicTransfer(),
            new LegacyDynamicServer(),
            new LegacyDynamicBroadcasts(),
            new LegacyDynamicColors(),
            new LegacyDynamicChat(this.chatHandler),
            new LegacyDynamicEvents(listenerRegistrar),
            listenerRegistrar);

        this.core.register(module);
        this.core.start();
        this.dynamicModule = module;
    }

    private void startPvpProtModule() {
        BukkitListenerRegistrar listenerRegistrar = new BukkitListenerRegistrar(this);
        PvpProtModule module = new PvpProtModule(
            new LegacyPvpProtSettings(),
            new LegacyPvpProtTimers(),
            new LegacyPvpProtAttackers(),
            new LegacyPvpProtItems(),
            new LegacyPvpProtMessages(),
            new LegacyPvpProtClaims(),
            new LegacyPvpProtEvents(listenerRegistrar),
            new LegacyPvpProtScheduler(),
            new LegacyPvpProtClock(),
            new LegacyPvpProtEotw(),
            new LegacyPvpProtTags(),
            listenerRegistrar,
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(),
                () -> Config.DISABLED_LAZARUS_COMMANDS));

        this.core.register(module);
        this.core.start();
        this.pvpProtModule = module;
    }

    private void startSotwModule() {
        SotwModule module = new SotwModule(
            new LegacySotwSettings(),
            new LegacySotwTimers(),
            new LegacySotwTime(),
            new LegacySotwClaims(),
            new LegacySotwPlayers(),
            new LegacySotwScoreboard(),
            new LegacySotwBroadcasts(),
            new LegacySotwScheduler(),
            new LegacySotwItems(),
            new LegacySotwSpawns(),
            new LegacySotwAttackers(),
            new LegacySotwMessages(),
            new BukkitListenerRegistrar(this),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(),
                () -> Config.DISABLED_LAZARUS_COMMANDS));

        this.core.register(module);
        this.core.start();
        this.sotwModule = module;
        this.sotwHandler = module;
    }

    private void startSubclaimModule() {
        SubclaimModule module = new SubclaimModule(
            new LegacySubclaimSettings(),
            new LegacySubclaimFactions(),
            new LegacySubclaimEotw(),
            new LegacySubclaimMessages(),
            new BukkitListenerRegistrar(this),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(),
                () -> Config.DISABLED_LAZARUS_COMMANDS));

        this.core.register(module);
        this.core.start();
        this.subclaimModule = module;
    }

    private void startMobStackModule() {
        MobStackModule module = new MobStackModule(
            new LegacyMobStackSettings(),
            new LegacyMobStackLoggers(),
            new LegacyMobStackWorlds(),
            new BukkitListenerRegistrar(this));

        this.core.register(module);
        this.core.start();
        this.mobStackModule = module;
    }

    private void startKitmapModule() {
        KitmapModule module = new KitmapModule(
            new LegacyKitmapSettings(),
            new LegacyKitmapTimers(),
            new LegacyKitmapClaims(),
            new LegacyKitmapCommands(),
            new LegacyKitmapMessages(),
            new LegacyKitmapScheduler(this),
            new LegacyKitmapWorlds(),
            new BukkitListenerRegistrar(this));

        this.core.register(module);
        this.core.start();
        this.kitmapModule = module;
    }

    private void startMinecartElevatorModule() {
        MinecartElevatorModule module = new MinecartElevatorModule(
            new LegacyMinecartElevatorSettings(),
            new LegacyMinecartElevatorClaims(),
            new LegacyMinecartElevatorTimers(),
            new LegacyMinecartElevatorMessages(),
            new LegacyMinecartElevatorScheduler(),
            new BukkitListenerRegistrar(this));

        this.core.register(module);
        this.core.start();
        this.minecartElevatorModule = module;
    }

    private void startEntityLimiterModule() {
        EntityLimiterModule module = new EntityLimiterModule(
            new LegacyEntityLimits(),
            new LegacyEntityLimiterSettings(),
            new BukkitListenerRegistrar(this));

        this.core.register(module);
        this.core.start();
        this.entityLimiterModule = module;
    }

    private void startPortalModule() {
        PortalModule module = new PortalModule(
            new LegacyPortalSettings(),
            new LegacyPortalClaims(),
            new BukkitListenerRegistrar(this));

        this.core.register(module);
        this.core.start();
        this.portalModule = module;
    }

    private void startPotionLimiterModule() {
        PotionLimiterModule module = new PotionLimiterModule(
            new LegacyPotionLimits(),
            new LegacyPotionLimiterMessages(),
            new LegacyPotionLimiterPotions(),
            new LegacyPotionLimiterScheduler(),
            new BukkitListenerRegistrar(this));

        this.core.register(module);
        this.core.start();
        this.potionLimiterModule = module;
    }

    private void startRebootModule() {
        RebootModule module = new RebootModule(
            new LegacyRebootMessages(),
            new LegacyRebootTime(),
            new LegacyRebootBroadcasts(),
            new LegacyRebootScheduler(this),
            new LegacyRebootServer(),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(),
                () -> Config.DISABLED_LAZARUS_COMMANDS));

        this.core.register(module);
        this.core.start();
        this.rebootModule = module;
        this.rebootHandler = module;
    }

    private void startEndPortalModule() {
        EndPortalModule module = new EndPortalModule(
            new LegacyEndPortalMessages(),
            new LegacyEndPortalSelections(),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(),
                () -> Config.DISABLED_LAZARUS_COMMANDS));

        this.core.register(module);
        this.core.start();
        this.endPortalModule = module;
    }

    private void startSpawnTeleportModule() {
        SpawnTeleportModule module = new SpawnTeleportModule(
            new LegacySpawnTeleportSettings(),
            new LegacySpawnTeleportProfiles(),
            new LegacySpawnTeleportTimers(),
            new LegacySpawnTeleportMessages(),
            new BukkitListenerRegistrar(this),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(), () -> Config.DISABLED_LAZARUS_COMMANDS));

        this.core.register(module);
        this.core.start();
        this.spawnTeleportModule = module;
    }

    private void startCombatTagModule() {
        CombatTagModule module = new CombatTagModule(
            new LegacyCombatTagSettings(),
            new LegacyCombatTagTimers(),
            new LegacyCombatTagAttackers(),
            new LegacyCombatTagClock(),
            new LegacyCombatTagMessages(),
            new BukkitListenerRegistrar(this));

        this.core.register(module);
        this.core.start();
        this.combatTagModule = module;
    }

    private void startKillstreakModule() {
        KillstreakModule module = new KillstreakModule(
            new LegacyKillstreakSettings(),
            new LegacyKillstreakRewards(),
            new LegacyKillstreakProfiles(),
            new LegacyKillstreakCommands(),
            new LegacyKillstreakBroadcasts(),
            new LegacyKillstreakMessages(),
            new BukkitListenerRegistrar(this));

        this.core.register(module);
        this.core.start();
        this.killstreakModule = module;
        this.killstreakHandler = module;
    }

    private void startCrowbarModule() {
        CrowbarModule module = new CrowbarModule(
            new LegacyCrowbarSettings(),
            new LegacyCrowbarItems(),
            new LegacyCrowbarMessages(),
            new LegacyCrowbarClaims(),
            new LegacyCrowbarServer(),
            new BukkitListenerRegistrar(this),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(), () -> Config.DISABLED_LAZARUS_COMMANDS));

        this.core.register(module);
        this.core.start();
        this.crowbarModule = module;
        this.crowbarHandler = module;
    }

    private void startStattrakModule() {
        StattrakModule module = new StattrakModule(
            new LegacyStattrakSettings(),
            new LegacyStattrakClock(),
            new LegacyStattrakDateFormatter(),
            new BukkitListenerRegistrar(this));

        this.core.register(module);
        this.core.start();
        this.stattrakModule = module;
    }

    private void startHeadDropModule() {
        HeadDropModule module = new HeadDropModule(
            new LegacyHeadDropSettings(),
            new LegacyHeadDropItems(),
            new LegacyHeadDropDrops(),
            new LegacyHeadDropMessages(),
            new BukkitListenerRegistrar(this));

        this.core.register(module);
        this.core.start();
        this.headDropModule = module;
    }

    private void startRankReviveModule() {
        RankReviveModule module = new RankReviveModule(
            new LegacyRankReviveRanks(),
            new LegacyRankReviveMessages(),
            new LegacyRankReviveTimers(),
            new LegacyRankReviveDeathbans(),
            new LegacyRankReviveBroadcasts(),
            new LegacyRankReviveServer(this),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(), () -> Config.DISABLED_LAZARUS_COMMANDS));

        this.core.register(module);
        this.core.start();
        this.rankReviveModule = module;
        this.rankReviveHandler = module;
    }

    private void startSignElevatorModule() {
        SignElevatorModule module = new SignElevatorModule(
            new LegacySignElevatorSettings(),
            new LegacySignElevatorMessages(),
            new LegacySignElevatorClaims(),
            new LegacySignElevatorCombat(),
            new BukkitListenerRegistrar(this));

        this.core.register(module);
        this.core.start();
        this.signElevatorModule = module;
    }

    private void startDeathSignModule() {
        DeathSignModule module = new DeathSignModule(
            new LegacyDeathSignSettings(),
            new LegacyDeathSignItems(),
            new LegacyDeathSignClock(),
            new LegacyDeathSignDateFormatter(),
            new BukkitListenerRegistrar(this));

        this.core.register(module);
        this.core.start();
        this.deathSignModule = module;
    }

    private void startMapkitModule() {
        MapkitModule module = new MapkitModule(
            new LegacyMapkitSettings(),
            new LegacyMapkitStorage(),
            new LegacyMapkitCodec(),
            new LegacyMapkitInventoryFactory(),
            new LegacyMapkitMessages(),
            new LegacyMapkitServer(),
            new BukkitListenerRegistrar(this),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(), () -> Config.DISABLED_LAZARUS_COMMANDS));

        this.core.register(module);
        this.core.start();
        this.mapkitModule = module;
        this.mapkitHandler = module;
    }

    private void startSalvageModule() {
        SalvageModule module = new SalvageModule(
            new LegacySalvageItems(),
            new LegacySalvageRecipes(),
            new LegacySalvageDrops(),
            new LegacySalvageRandom(),
            new LegacySalvageMessages(),
            new LegacySalvageServer(),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(), () -> Config.DISABLED_LAZARUS_COMMANDS));

        this.core.register(module);
        this.core.start();
        this.salvageModule = module;
        this.salvageHandler = module;
    }

    private void startReclaimModule() {
        ReclaimModule module = new ReclaimModule(
            this.userdataManager,
            new LegacyReclaimRanks(),
            new LegacyReclaimMessages(),
            new LegacyReclaimDispatcher(),
            new LegacyReclaimChatPrefix(this.chatHandler),
            new LegacyReclaimBroadcasts(),
            new LegacyReclaimServer(),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(), () -> Config.DISABLED_LAZARUS_COMMANDS));

        this.core.register(module);
        this.core.start();
        this.reclaimModule = module;
        this.reclaimHandler = module;
    }

    private void startPurgeModule() {
        PurgeModule module = new PurgeModule(
            new LegacyPurgeMessages(),
            new LegacyPurgeFormatter(),
            new LegacyPurgeTimers(),
            new LegacyPurgeBroadcasts(),
            new LegacyPurgeDurationParser(),
            new LegacyPurgeServer(),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(), () -> Config.DISABLED_LAZARUS_COMMANDS));

        this.core.register(module);
        this.core.start();
        this.purgeModule = module;
        this.purgeHandler = module;
    }

    private void startCobwebRemoverModule() {
        CobwebRemoverModule module = new CobwebRemoverModule(
            new LegacyCobwebRemoverSettings(),
            new LegacyCobwebRemoverClock(),
            new LegacyCobwebRemoverScheduler(this),
            new BukkitListenerRegistrar(this));

        this.core.register(module);
        this.core.start();
        this.cobwebRemoverModule = module;
    }

    private void startRecipesModule() {
        RecipesModule module = new RecipesModule(
            new LegacyRecipesSettings(),
            new LegacyRecipesRegistrar(),
            new LegacyRecipesUpdater(),
            new BukkitListenerRegistrar(this));

        this.core.register(module);
        this.core.start();
        this.recipesModule = module;
    }

    private void startNetherPortalTrapModule() {
        NetherPortalTrapModule module = new NetherPortalTrapModule(
            new LegacyNetherPortalTrapMessages(),
            new LegacyNetherPortalTrapScheduler(),
            new BukkitListenerRegistrar(this));

        this.core.register(module);
        this.core.start();
        this.netherPortalTrapModule = module;
    }

    private void startGoldenAppleModule() {
        GoldenAppleModule module = new GoldenAppleModule(
            new LegacyGoldenAppleSettings(),
            new LegacyGoldenAppleMessages(),
            new LegacyGoldenAppleFormatter(),
            new LegacyGoldenAppleTimers(),
            new LegacyGoldenAppleServer(),
            new BukkitListenerRegistrar(this),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(), () -> Config.DISABLED_LAZARUS_COMMANDS));

        this.core.register(module);
        this.core.start();
        this.goldenAppleModule = module;
    }

    private void startExpAmplifierModule() {
        ExpAmplifierModule module = new ExpAmplifierModule(
            new LegacyExpAmplifierSettings(),
            new BukkitListenerRegistrar(this));

        this.core.register(module);
        this.core.start();
        this.expAmplifierModule = module;
    }

    private void startDisenchantModule() {
        DisenchantModule module = new DisenchantModule(
            new LegacyDisenchantItems(),
            new LegacyDisenchantMessages(),
            new BukkitListenerRegistrar(this));

        this.core.register(module);
        this.core.start();
        this.disenchantModule = module;
    }

    private void startDisabledBlocksModule() {
        DisabledBlocksModule module = new DisabledBlocksModule(
            new LegacyDisabledBlocksSettings(),
            new LegacyDisabledBlocksMessages(),
            new LegacyDisabledBlocksFormatter(),
            new BukkitListenerRegistrar(this));

        this.core.register(module);
        this.core.start();
        this.disabledBlocksModule = module;
    }

    private void startLogoutModule() {
        LogoutModule module = new LogoutModule(
            new LegacyLogoutMessages(),
            new LegacyLogoutSettings(),
            new LegacyLogoutTimers(),
            new LegacyLogoutServer(),
            new BukkitListenerRegistrar(this),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(), () -> Config.DISABLED_LAZARUS_COMMANDS));

        this.core.register(module);
        this.core.start();
        this.logoutModule = module;
    }

    private void startBorderModule() {
        BorderModule module = new BorderModule(
            new LegacyBorderSettings(),
            new LegacyBorderMessages(),
            new BukkitListenerRegistrar(this));

        this.core.register(module);
        this.core.start();
        this.borderModule = module;
    }

    private void startBlockedCommandsModule() {
        BlockedCommandsModule module = new BlockedCommandsModule(
            new LegacyBlockedCommandsSettings(),
            new LegacyBlockedCommandsMessages(),
            new BukkitListenerRegistrar(this));

        this.core.register(module);
        this.core.start();
        this.blockedCommandsModule = module;
    }

    private void startChatModule() {
        ChatModule module = new ChatModule(
            new LegacyChatSettings(),
            new LegacyChatMessages(),
            new LegacyChatRanks(),
            new LegacyChatColors(),
            new LegacyChatFactions(),
            new LegacyChatProfiles(),
            new LegacyChatServer(),
            new LegacyChatBroadcasts(),
            new LegacyChatTimers(),
            new BukkitListenerRegistrar(this),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(),
                () -> Config.DISABLED_LAZARUS_COMMANDS));

        this.core.register(module);
        this.core.start();
        this.chatModule = module;
        this.chatHandler = module;
    }

    private void startChatControlModule() {
        ChatControlModule module = new ChatControlModule(
            new LegacyChatControlSettings(),
            new LegacyChatControlMessages(),
            new LegacyChatControlFormatter(),
            new LegacyChatControlBroadcasts(),
            new LegacyChatControlServer(),
            new LegacyChatControlCooldowns(),
            new BukkitListenerRegistrar(this),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(), () -> Config.DISABLED_LAZARUS_COMMANDS));

        this.core.register(module);
        this.core.start();
        this.chatControlModule = module;
        this.chatControlHandler = module;
    }

    private void startStaffChatModule() {
        StaffChatModule module = new StaffChatModule(
            new LegacyStaffChatMessages(),
            new LegacyStaffChatBroadcasts(),
            new LegacyStaffChatFormatter(),
            new BukkitListenerRegistrar(this),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(), () -> Config.DISABLED_LAZARUS_COMMANDS));

        this.core.register(module);
        this.core.start();
        this.staffChatModule = module;
        this.staffChatHandler = module;
    }

    private void startDeathbanModule() {
        DeathbanModule module = new DeathbanModule(
            new JsonDeathbanRepository(new File(Config.DEATHBAN_DIR, "deathbans.json"),
                new LegacyDeathbanJsonCodec()),
            new LegacyDeathbanSettings(),
            new LegacyDeathbanMessages(),
            new LegacyDeathbanLives(this.userdataManager),
            new LegacyDeathbanServer(this),
            new BukkitListenerRegistrar(this),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(), () -> Config.DISABLED_LAZARUS_COMMANDS),
            Clock.systemUTC());

        this.core.register(module);
        this.core.start();
        this.deathbanModule = module;
        this.deathbanManager = module;
    }

    private void startEconomyModule() {
        this.economyModule = new EconomyModule(
            this.userdataManager,
            new LegacyEconomyMessages(),
            new LegacyEconomySettings(),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(), () -> Config.DISABLED_LAZARUS_COMMANDS),
            task -> Bukkit.getScheduler().runTaskAsynchronously(this, task));

        this.core.register(this.economyModule);
        this.core.start();
        this.economyManager = this.economyModule;
    }

    private void startRestoreModule() {
        RestoreModule module = new RestoreModule(
            new JsonRestoreRepository(Config.RESTORE_DIR, new LegacyRestoreJsonCodec(), Clock.systemUTC()),
            new LegacyRestoreSettings(),
            new LegacyRestoreMessages(),
            new LegacyRestoreBroadcasts(),
            new LegacyRestorePlayers(),
            new LegacyRestoreScheduler(this),
            new BukkitListenerRegistrar(this),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(), () -> Config.DISABLED_LAZARUS_COMMANDS));

        this.core.register(module);
        this.core.start();
        this.restoreModule = module;
        this.inventoryRestoreManager = module;
    }

    private void startKitsModule() {
        this.kitsModule = new KitsModule(
            this,
            new YamlKitRepository(new File(this.getDataFolder(), "kits.yml"), () -> this.getResource("kits.yml")),
            new Base64KitItemCodec(),
            new LegacyKitMessages(),
            new LegacyKitSettings(),
            new LegacyPlayerKitDelays(this.userdataManager),
            new LegacyTerritoryQuery(ClaimManager.getInstance()),
            new LegacyStaffModeQuery(),
            new BukkitListenerRegistrar(this),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(), () -> Config.DISABLED_LAZARUS_COMMANDS));

        this.core.register(this.kitsModule);
        this.core.start();
        this.kitsApi = this.kitsModule;
    }

    private void startSignShopModule() {
        this.signShopModule = new SignShopModule(
            this.economyManager,
            new LegacySignShopSettings(),
            new LegacySignShopMessages(),
            new LegacySignShopItems(),
            new LegacySignShopScheduler(),
            new BukkitListenerRegistrar(this));

        this.core.register(this.signShopModule);
        this.core.start();
    }

    private void startStaffModule() {
        StaffModule module = new StaffModule(
            new LegacyStaffSettings(),
            new LegacyStaffMessages(),
            new LegacyStaffPlayers(),
            new LegacyStaffBroadcasts(),
            new LegacyStaffCapzones(),
            new LegacyStaffTabRelations(),
            new LegacyStaffTargetStats(),
            new LegacyStaffAttackers(),
            new LegacyStaffEvents(),
            new LegacyStaffScheduler(this),
            new LegacyStaffClickableBlocks(),
            new BukkitListenerRegistrar(this),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(), () -> Config.DISABLED_LAZARUS_COMMANDS));

        this.core.register(module);
        this.core.start();
        this.staffModule = module;
        this.staffModeManager = module;
        this.vanishManager = module;
    }

    private void startHologramModule() {
        HologramModule module = new HologramModule(
            new JsonHologramRepository(new File(Config.HOLOGRAMS_DIR, "holograms.json"), new LegacyHologramJsonCodec()),
            new LegacyHologramMessages(),
            new LegacyHologramLeaderboards(),
            new LegacyHologramPackets(),
            new LegacyHologramPlayers(),
            new LegacyHologramScheduler(this),
            new LegacyHologramEvents(new BukkitListenerRegistrar(this)),
            new LegacyHologramLocationFormatter(),
            new BukkitListenerRegistrar(this),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(), () -> Config.DISABLED_LAZARUS_COMMANDS));

        this.core.register(module);
        this.core.start();
        this.hologramModule = module;
        this.hologramManager = module;
    }

    private void startDtcModule() {
        DtcModule module = new DtcModule(
            new JsonDtcRepository(new File(Config.GAMES_DIR, "dtc.json"), new LegacyDtcJsonCodec()),
            new LegacyDtcSettings(),
            new LegacyDtcMessages(),
            new LegacyDtcBroadcasts(),
            new LegacyDtcLocationFormatter(),
            new LegacyDtcEvents(new BukkitListenerRegistrar(this)),
            new LegacyDtcRewards(),
            new LegacyDtcSelection(),
            new LegacyDtcLoot(),
            new BukkitListenerRegistrar(this),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(), () -> Config.DISABLED_LAZARUS_COMMANDS),
            Clock.systemUTC());

        this.core.register(module);
        this.core.start();
        this.dtcModule = module;
        this.dtcManager = module;
    }

    private void startKingModule() {
        KingModule module = new KingModule(
            this.kitsApi,
            new LegacyKingSettings(),
            new LegacyKingMessages(),
            new LegacyKingBroadcasts(),
            new LegacyKingFormatter(),
            new LegacyKingRewards(),
            new LegacyKingEvents(new BukkitListenerRegistrar(this)),
            new LegacyKingPlayers(),
            new BukkitListenerRegistrar(this),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(), () -> Config.DISABLED_LAZARUS_COMMANDS),
            Clock.systemUTC());

        this.core.register(module);
        this.core.start();
        this.killTheKingModule = module;
        this.killTheKingManager = module;
    }

    private void startKothModule() {
        KothModule module = new KothModule(
            new JsonKothRepository(new File(Config.GAMES_DIR, "koths.json"), new LegacyKothJsonCodec()),
            new LegacyKothSettings(),
            new LegacyKothMessages(),
            new LegacyKothBroadcasts(),
            new LegacyKothFormatter(),
            new LegacyKothFactions(),
            new LegacyKothSelection(),
            new LegacyKothSigns(),
            () -> this.lootManager,
            () -> this.scheduleModule,
            new BukkitListenerRegistrar(this),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(), () -> Config.DISABLED_LAZARUS_COMMANDS),
            new LegacyKothScheduler(this));

        this.core.register(module);
        this.core.start();
        this.kothModule = module;
        this.kothManager = module;
    }

    private void startMountainModule() {
        MountainModule module = new MountainModule(
            new JsonMountainRepository(new File(Config.GAMES_DIR, "mountains.json"), new LegacyMountainJsonCodec()),
            new LegacyMountainSettings(),
            new LegacyMountainMessages(),
            new LegacyMountainBroadcasts(),
            new LegacyMountainFormatter(),
            new LegacyMountainSelection(),
            new LegacyMountainClaims(),
            new BukkitListenerRegistrar(this),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(), () -> Config.DISABLED_LAZARUS_COMMANDS),
            new LegacyMountainScheduler(this),
            Clock.systemUTC());

        this.core.register(module);
        this.core.start();
        this.mountainModule = module;
        this.mountainManager = module;
    }

    private void startLootModule() {
        this.lootModule = new LootModule(
            new JsonLootRepository(new File(Config.GAMES_DIR, "loot.json"), new LegacyLootJsonCodec()),
            new LegacyLootSettings(),
            new LegacyLootMessages(),
            new BukkitListenerRegistrar(this),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(), () -> Config.DISABLED_LAZARUS_COMMANDS),
            task -> Bukkit.getScheduler().runTaskAsynchronously(this, task));

        this.core.register(this.lootModule);
        this.core.start();
        this.lootManager = this.lootModule;
    }

    private void startScheduleModule() {
        this.scheduleModule = new ScheduleModule(
            new JsonScheduleRepository(Config.GAMES_DIR),
            new LegacyScheduleSettings(),
            new LegacyScheduleMessages(),
            new LegacyScheduleEvents(new BukkitListenerRegistrar(this)),
            new LegacyScheduledEventStarter(),
            new LegacyScheduleScheduler(this),
            new LegacyScheduleLog(),
            Clock.systemUTC(),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(), () -> Config.DISABLED_LAZARUS_COMMANDS));

        this.core.register(this.scheduleModule);
        this.core.start();
    }

    public ScheduleApi getScheduleApi() {
        return this.scheduleModule;
    }

    private void startStaffCommandsModule() {
        StaffCommandsModule module = new StaffCommandsModule(
            new LegacyStaffCommandsMessages(),
            new LegacyStaffCommandsFormatting(),
            new LegacyStaffCommandsServer(),
            new LegacyStaffCommandsClock(),
            new LegacyStaffCommandsMemory(),
            new LegacyStaffCommandsWorld(),
            new LegacyStaffCommandsUserdata(),
            new LegacyStaffCommandsReset(),
            new LegacyStaffCommandsCustomTimers(),
            new LegacyStaffCommandsSaleTimers(),
            new LegacyStaffCommandsPlayerTimers(),
            new LegacyStaffCommandsScoreboards(),
            new LegacyStaffCommandsBroadcasts(),
            new LegacyStaffCommandsScheduler(),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(),
                () -> Config.DISABLED_LAZARUS_COMMANDS));

        this.core.register(module);
        this.core.start();
        this.staffCommandsModule = module;
    }

    private void startTopCommandsModule() {
        TopCommandsModule module = new TopCommandsModule(
            new LegacyTopCommandsMessages(),
            new LegacyTopCommandsConfig(),
            new LegacyTopCommandsServer(),
            new LegacyTopCommandsScheduler(),
            new LegacyTopCommandsClock(),
            new LegacyTopCommandsFormatter(),
            new LegacyTopCommandsBroadcasts(),
            new LegacyTopCommandsCooldowns(),
            new LegacyTopCommandsFactions(),
            new LegacyTopCommandsVanish(),
            new LegacyTopCommandsMinerEffects(),
            new LegacyTopCommandsProfiles(),
            new LegacyTopCommandsPlugin(),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(),
                () -> Config.DISABLED_LAZARUS_COMMANDS));

        this.core.register(module);
        this.core.start();
        this.topCommandsModule = module;
    }

    private void startBaseCommandsModule() {
        BaseCommandsModule module = new BaseCommandsModule(
            new LegacyBaseCommandsSettings(),
            new LegacyBaseCommandsMessages(),
            new LegacyBaseCommandsServer(),
            new LegacyBaseCommandsItems(),
            new LegacyBaseCommandsNms(),
            new LegacyBaseCommandsProfiles(),
            new LegacyBaseCommandsTimers(),
            new LegacyBaseCommandsCombatLoggers(),
            new LegacyBaseCommandsEvents(),
            new LegacyBaseCommandsBroadcasts(),
            new LegacyBaseCommandsAsync(),
            new LegacyBaseCommandsText(),
            new LegacyBaseCommandsClock(),
            new LegacyBaseCommandsVitals(),
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(),
                () -> Config.DISABLED_LAZARUS_COMMANDS));

        this.core.register(module);
        this.core.start();
        this.baseCommandsModule = module;
    }

    private void startFactionsCommandsModule() {
        FactionsCommandsModule module = LegacyFactionsCommandsWiring.create(
            this.factionsModule,
            new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(),
                () -> Config.DISABLED_LAZARUS_COMMANDS));
        this.core.register(module);
        this.core.start();
        this.factionsCommandsModule = module;
    }

    private void setupHandlers() throws Exception {
        for(Field field : this.getClass().getDeclaredFields()) {
            if(field.getType().getSuperclass() != Handler.class) continue;

            field.setAccessible(true);
            field.set(this, this.handlerManager.getHandler(field.getType()));
        }

        this.log("");
        this.log("- &bIssue tracker&7: github.com/qIooIp/Lazarus-Issues");
        this.log("- &bEnabled. Took &a" + (System.currentTimeMillis() - Config.START_TIME) + " &bms.");
        this.log("&3===&b=============================================&3===");

        this.fullyEnabled = true;
    }

    public void registerGson() {
        this.gson = new GsonBuilder().setPrettyPrinting().serializeNulls()
            .enableComplexMapKeySerialization().excludeFieldsWithModifiers(Modifier.TRANSIENT, Modifier.STATIC)
            .registerTypeAdapter(GsonUtils.PLAYER_TYPE, new PlayerTypeAdapter())
            .registerTypeAdapter(GsonUtils.FACTION_TYPE, new FactionTypeAdapter())
            .registerTypeAdapter(GsonUtils.LOOT_TYPE, new LootTypeAdapter())
            .registerTypeAdapter(Location.class, new LocationTypeAdapter())
            .registerTypeAdapter(InventoryData.class, new LegacyRestoreTypeAdapter())
            .registerTypeAdapter(Settings.class, new SettingsTypeAdapter())
        .create();
    }

    public void registerVaultSupport() {
        Plugin vaultPlugin = Bukkit.getPluginManager().getPlugin("Vault");
        if(vaultPlugin == null || !vaultPlugin.isEnabled()) return;

        Bukkit.getServicesManager().register(Economy.class, new Economy_Lazarus(), this, ServicePriority.Highest);
    }

    public void log(String message) {
        Bukkit.getConsoleSender().sendMessage(Color.translate(message));
    }

    public ClassLoader getPluginClassLoader() {
        return this.getClassLoader();
    }
}
