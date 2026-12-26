package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsMessages;
import java.util.List;
import java.util.Map;

public final class LegacyFactionsCommandsMessages implements FactionsCommandsMessages {

    @Override
    public String commandsCommandNotFound() {
        return Language.COMMANDS_COMMAND_NOT_FOUND;
    }

    @Override
    public String commandsForPlayersOnly() {
        return Language.COMMANDS_FOR_PLAYERS_ONLY;
    }

    @Override
    public String commandsInvalidDuration() {
        return Language.COMMANDS_INVALID_DURATION;
    }

    @Override
    public String commandsInvalidNumber() {
        return Language.COMMANDS_INVALID_NUMBER;
    }

    @Override
    public String commandsNoPermission() {
        return Language.COMMANDS_NO_PERMISSION;
    }

    @Override
    public String commandsPlayerNotFound() {
        return Language.COMMANDS_PLAYER_NOT_FOUND;
    }

    @Override
    public String commandsPlayerNotOnline() {
        return Language.COMMANDS_PLAYER_NOT_ONLINE;
    }

    @Override
    public String factionsAbilitiesDisabled() {
        return Language.FACTIONS_ABILITIES_DISABLED;
    }

    @Override
    public String factionsAbilitiesEnabled() {
        return Language.FACTIONS_ABILITIES_ENABLED;
    }

    @Override
    public String factionsAbilitiesNotSystemFaction() {
        return Language.FACTIONS_ABILITIES_NOT_SYSTEM_FACTION;
    }

    @Override
    public String factionsAbilitiesUsage() {
        return Language.FACTIONS_ABILITIES_USAGE;
    }

    @Override
    public String factionsAddDtrChangedFaction() {
        return Language.FACTIONS_ADD_DTR_CHANGED_FACTION;
    }

    @Override
    public String factionsAddDtrChangedSender() {
        return Language.FACTIONS_ADD_DTR_CHANGED_SENDER;
    }

    @Override
    public String factionsAddDtrUsage() {
        return Language.FACTIONS_ADD_DTR_USAGE;
    }

    @Override
    public String factionsAlliesDisabled() {
        return Language.FACTIONS_ALLIES_DISABLED;
    }

    @Override
    public String factionsAllyAccepted() {
        return Language.FACTIONS_ALLY_ACCEPTED;
    }

    @Override
    public String factionsAllyAlreadyAllies() {
        return Language.FACTIONS_ALLY_ALREADY_ALLIES;
    }

    @Override
    public String factionsAllyCannotAllySelf() {
        return Language.FACTIONS_ALLY_CANNOT_ALLY_SELF;
    }

    @Override
    public String factionsAllyMaxAlliesOthers() {
        return Language.FACTIONS_ALLY_MAX_ALLIES_OTHERS;
    }

    @Override
    public String factionsAllyMaxAlliesSelf() {
        return Language.FACTIONS_ALLY_MAX_ALLIES_SELF;
    }

    @Override
    public String factionsAllyRequestedOthers() {
        return Language.FACTIONS_ALLY_REQUESTED_OTHERS;
    }

    @Override
    public String factionsAllyRequestedSelf() {
        return Language.FACTIONS_ALLY_REQUESTED_SELF;
    }

    @Override
    public String factionsAllyRequestAlreadySent() {
        return Language.FACTIONS_ALLY_REQUEST_ALREADY_SENT;
    }

    @Override
    public String factionsAllyUsage() {
        return Language.FACTIONS_ALLY_USAGE;
    }

    @Override
    public String factionsAlreadyInFactionOthers() {
        return Language.FACTIONS_ALREADY_IN_FACTION_OTHERS;
    }

    @Override
    public String factionsAlreadyInFactionSelf() {
        return Language.FACTIONS_ALREADY_IN_FACTION_SELF;
    }

    @Override
    public String factionsAnnouncementMessage() {
        return Language.FACTIONS_ANNOUNCEMENT_MESSAGE;
    }

    @Override
    public String factionsAnnouncementRemoved() {
        return Language.FACTIONS_ANNOUNCEMENT_REMOVED;
    }

    @Override
    public String factionsAnnouncementUsage() {
        return Language.FACTIONS_ANNOUNCEMENT_USAGE;
    }

    @Override
    public String factionsAutoReviveDisabled() {
        return Language.FACTIONS_AUTO_REVIVE_DISABLED;
    }

    @Override
    public String factionsAutoReviveEnabled() {
        return Language.FACTIONS_AUTO_REVIVE_ENABLED;
    }

    @Override
    public String factionsBalanceMessage() {
        return Language.FACTIONS_BALANCE_MESSAGE;
    }

    @Override
    public String factionsBlockedFactionName() {
        return Language.FACTIONS_BLOCKED_FACTION_NAME;
    }

    @Override
    public String factionsCannotDemoteSelf() {
        return Language.FACTIONS_CANNOT_DEMOTE_SELF;
    }

    @Override
    public String factionsCannotDisbandWhileRegenerating() {
        return Language.FACTIONS_CANNOT_DISBAND_WHILE_REGENERATING;
    }

    @Override
    public String factionsCannotJoinWhileRegenerating() {
        return Language.FACTIONS_CANNOT_JOIN_WHILE_REGENERATING;
    }

    @Override
    public String factionsCannotLeaveWhileInOwnClaim() {
        return Language.FACTIONS_CANNOT_LEAVE_WHILE_IN_OWN_CLAIM;
    }

    @Override
    public String factionsCannotLeaveWhileRegenerating() {
        return Language.FACTIONS_CANNOT_LEAVE_WHILE_REGENERATING;
    }

    @Override
    public String factionsCannotPromoteSelf() {
        return Language.FACTIONS_CANNOT_PROMOTE_SELF;
    }

    @Override
    public String factionsCannotUnclaimAllWhileRegenerating() {
        return Language.FACTIONS_CANNOT_UNCLAIM_ALL_WHILE_REGENERATING;
    }

    @Override
    public String factionsCannotUnclaimWhileRegenerating() {
        return Language.FACTIONS_CANNOT_UNCLAIM_WHILE_REGENERATING;
    }

    @Override
    public String factionsChatCommandChanged() {
        return Language.FACTIONS_CHAT_COMMAND_CHANGED;
    }

    @Override
    public String factionsClaimCanClaimOnlyInOverworld() {
        return Language.FACTIONS_CLAIM_CAN_CLAIM_ONLY_IN_OVERWORLD;
    }

    @Override
    public String factionsClaimClaimingWandReceived() {
        return Language.FACTIONS_CLAIM_CLAIMING_WAND_RECEIVED;
    }

    @Override
    public String factionsClaimClaimClaimed() {
        return Language.FACTIONS_CLAIM_CLAIM_CLAIMED;
    }

    @Override
    public String factionsClaimClaimNotConnected() {
        return Language.FACTIONS_CLAIM_CLAIM_NOT_CONNECTED;
    }

    @Override
    public String factionsClaimForClaimClaimed() {
        return Language.FACTIONS_CLAIM_FOR_CLAIM_CLAIMED;
    }

    @Override
    public String factionsClaimForClaimOverlapping() {
        return Language.FACTIONS_CLAIM_FOR_CLAIM_OVERLAPPING;
    }

    @Override
    public String factionsClaimForMakeASelection() {
        return Language.FACTIONS_CLAIM_FOR_MAKE_A_SELECTION;
    }

    @Override
    public String factionsClaimForNotSystemFaction() {
        return Language.FACTIONS_CLAIM_FOR_NOT_SYSTEM_FACTION;
    }

    @Override
    public String factionsClaimForSetBothPositions() {
        return Language.FACTIONS_CLAIM_FOR_SET_BOTH_POSITIONS;
    }

    @Override
    public String factionsClaimForUsage() {
        return Language.FACTIONS_CLAIM_FOR_USAGE;
    }

    @Override
    public String factionsClaimInventoryFull() {
        return Language.FACTIONS_CLAIM_INVENTORY_FULL;
    }

    @Override
    public String factionsClaimMaxClaimsExceeded() {
        return Language.FACTIONS_CLAIM_MAX_CLAIMS_EXCEEDED;
    }

    @Override
    public String factionsClaimNotEnoughMoney() {
        return Language.FACTIONS_CLAIM_NOT_ENOUGH_MONEY;
    }

    @Override
    public String factionsClaimSpawnTooClose() {
        return Language.FACTIONS_CLAIM_SPAWN_TOO_CLOSE;
    }

    @Override
    public String factionsClearClaimsClearedFaction() {
        return Language.FACTIONS_CLEAR_CLAIMS_CLEARED_FACTION;
    }

    @Override
    public String factionsClearClaimsClearedSender() {
        return Language.FACTIONS_CLEAR_CLAIMS_CLEARED_SENDER;
    }

    @Override
    public String factionsClearClaimsHomeTeleportCancelled() {
        return Language.FACTIONS_CLEAR_CLAIMS_HOME_TELEPORT_CANCELLED;
    }

    @Override
    public String factionsClearClaimsUsage() {
        return Language.FACTIONS_CLEAR_CLAIMS_USAGE;
    }

    @Override
    public String factionsColorChanged() {
        return Language.FACTIONS_COLOR_CHANGED;
    }

    @Override
    public String factionsColorDoesntExist() {
        return Language.FACTIONS_COLOR_DOESNT_EXIST;
    }

    @Override
    public String factionsColorNotSystemFaction() {
        return Language.FACTIONS_COLOR_NOT_SYSTEM_FACTION;
    }

    @Override
    public String factionsColorUsage() {
        return Language.FACTIONS_COLOR_USAGE;
    }

    @Override
    public String factionsCreated() {
        return Language.FACTIONS_CREATED;
    }

    @Override
    public String factionsCreateUsage() {
        return Language.FACTIONS_CREATE_USAGE;
    }

    @Override
    public String factionsDeathbanChanged() {
        return Language.FACTIONS_DEATHBAN_CHANGED;
    }

    @Override
    public String factionsDeathbanNotSystemFaction() {
        return Language.FACTIONS_DEATHBAN_NOT_SYSTEM_FACTION;
    }

    @Override
    public String factionsDeathbanUsage() {
        return Language.FACTIONS_DEATHBAN_USAGE;
    }

    @Override
    public String factionsDemoteDemoted() {
        return Language.FACTIONS_DEMOTE_DEMOTED;
    }

    @Override
    public String factionsDemoteMinDemote() {
        return Language.FACTIONS_DEMOTE_MIN_DEMOTE;
    }

    @Override
    public String factionsDemoteUsage() {
        return Language.FACTIONS_DEMOTE_USAGE;
    }

    @Override
    public String factionsDepositCanNotDepositZero() {
        return Language.FACTIONS_DEPOSIT_CAN_NOT_DEPOSIT_ZERO;
    }

    @Override
    public String factionsDepositDeposited() {
        return Language.FACTIONS_DEPOSIT_DEPOSITED;
    }

    @Override
    public String factionsDepositNotEnoughMoney() {
        return Language.FACTIONS_DEPOSIT_NOT_ENOUGH_MONEY;
    }

    @Override
    public String factionsDepositUsage() {
        return Language.FACTIONS_DEPOSIT_USAGE;
    }

    @Override
    public String factionsDisbanded() {
        return Language.FACTIONS_DISBANDED;
    }

    @Override
    public String factionsDisbandRaidableDeny() {
        return Language.FACTIONS_DISBAND_RAIDABLE_DENY;
    }

    @Override
    public String factionsEnderpearlsDisabled() {
        return Language.FACTIONS_ENDERPEARLS_DISABLED;
    }

    @Override
    public String factionsEnderpearlsEnabled() {
        return Language.FACTIONS_ENDERPEARLS_ENABLED;
    }

    @Override
    public String factionsEnderpearlsNotSystemFaction() {
        return Language.FACTIONS_ENDERPEARLS_NOT_SYSTEM_FACTION;
    }

    @Override
    public String factionsEnderpearlsUsage() {
        return Language.FACTIONS_ENDERPEARLS_USAGE;
    }

    @Override
    public String factionsFactionAlreadyExists() {
        return Language.FACTIONS_FACTION_ALREADY_EXISTS;
    }

    @Override
    public String factionsFactionDoesntExist() {
        return Language.FACTIONS_FACTION_DOESNT_EXIST;
    }

    @Override
    public String factionsFocusAlreadyFocusing() {
        return Language.FACTIONS_FOCUS_ALREADY_FOCUSING;
    }

    @Override
    public String factionsFocusCannotFocus() {
        return Language.FACTIONS_FOCUS_CANNOT_FOCUS;
    }

    @Override
    public List<String> factionsFocusFocused() {
        return Language.FACTIONS_FOCUS_FOCUSED;
    }

    @Override
    public String factionsFocusUsage() {
        return Language.FACTIONS_FOCUS_USAGE;
    }

    @Override
    public String factionsForceDemotedFaction() {
        return Language.FACTIONS_FORCE_DEMOTED_FACTION;
    }

    @Override
    public String factionsForceDemotedSender() {
        return Language.FACTIONS_FORCE_DEMOTED_SENDER;
    }

    @Override
    public String factionsForceDemoteCannotDemoteLeader() {
        return Language.FACTIONS_FORCE_DEMOTE_CANNOT_DEMOTE_LEADER;
    }

    @Override
    public String factionsForceDemoteMinDemote() {
        return Language.FACTIONS_FORCE_DEMOTE_MIN_DEMOTE;
    }

    @Override
    public String factionsForceDemoteUsage() {
        return Language.FACTIONS_FORCE_DEMOTE_USAGE;
    }

    @Override
    public String factionsForceJoined() {
        return Language.FACTIONS_FORCE_JOINED;
    }

    @Override
    public String factionsForceJoinUsage() {
        return Language.FACTIONS_FORCE_JOIN_USAGE;
    }

    @Override
    public String factionsForceKickedOthers() {
        return Language.FACTIONS_FORCE_KICKED_OTHERS;
    }

    @Override
    public String factionsForceKickedSelf() {
        return Language.FACTIONS_FORCE_KICKED_SELF;
    }

    @Override
    public String factionsForceKickedSender() {
        return Language.FACTIONS_FORCE_KICKED_SENDER;
    }

    @Override
    public String factionsForceKickCannotKickLeader() {
        return Language.FACTIONS_FORCE_KICK_CANNOT_KICK_LEADER;
    }

    @Override
    public String factionsForceKickUsage() {
        return Language.FACTIONS_FORCE_KICK_USAGE;
    }

    @Override
    public String factionsForceLeaderAlreadyLeader() {
        return Language.FACTIONS_FORCE_LEADER_ALREADY_LEADER;
    }

    @Override
    public String factionsForceLeaderChangedFaction() {
        return Language.FACTIONS_FORCE_LEADER_CHANGED_FACTION;
    }

    @Override
    public String factionsForceLeaderChangedSender() {
        return Language.FACTIONS_FORCE_LEADER_CHANGED_SENDER;
    }

    @Override
    public String factionsForceLeaderUsage() {
        return Language.FACTIONS_FORCE_LEADER_USAGE;
    }

    @Override
    public String factionsForcePromotedFaction() {
        return Language.FACTIONS_FORCE_PROMOTED_FACTION;
    }

    @Override
    public String factionsForcePromotedSender() {
        return Language.FACTIONS_FORCE_PROMOTED_SENDER;
    }

    @Override
    public String factionsForcePromoteMaxPromote() {
        return Language.FACTIONS_FORCE_PROMOTE_MAX_PROMOTE;
    }

    @Override
    public String factionsForcePromoteUsage() {
        return Language.FACTIONS_FORCE_PROMOTE_USAGE;
    }

    @Override
    public String factionsForceRenamed() {
        return Language.FACTIONS_FORCE_RENAMED;
    }

    @Override
    public String factionsForceRenameSameName() {
        return Language.FACTIONS_FORCE_RENAME_SAME_NAME;
    }

    @Override
    public String factionsForceRenameUsage() {
        return Language.FACTIONS_FORCE_RENAME_USAGE;
    }

    @Override
    public String factionsFriendlyFireToggledOff() {
        return Language.FACTIONS_FRIENDLY_FIRE_TOGGLED_OFF;
    }

    @Override
    public String factionsFriendlyFireToggledOn() {
        return Language.FACTIONS_FRIENDLY_FIRE_TOGGLED_ON;
    }

    @Override
    public Map<Integer, List<String>> factionsHelpPages() {
        return Language.FACTIONS_HELP_PAGES;
    }

    @Override
    public String factionsHelpPageNotFound() {
        return Language.FACTIONS_HELP_PAGE_NOT_FOUND;
    }

    @Override
    public String factionsHomeCannotTeleportAlreadyTeleporting() {
        return Language.FACTIONS_HOME_CANNOT_TELEPORT_ALREADY_TELEPORTING;
    }

    @Override
    public String factionsHomeCannotTeleportInCombat() {
        return Language.FACTIONS_HOME_CANNOT_TELEPORT_IN_COMBAT;
    }

    @Override
    public String factionsHomeCannotTeleportInEnemyTerritory() {
        return Language.FACTIONS_HOME_CANNOT_TELEPORT_IN_ENEMY_TERRITORY;
    }

    @Override
    public String factionsHomeCannotTeleportWithPvpTimer() {
        return Language.FACTIONS_HOME_CANNOT_TELEPORT_WITH_PVP_TIMER;
    }

    @Override
    public String factionsHomeNotSet() {
        return Language.FACTIONS_HOME_NOT_SET;
    }

    @Override
    public String factionsHomeTaskStarted() {
        return Language.FACTIONS_HOME_TASK_STARTED;
    }

    @Override
    public String factionsHomeTeleported() {
        return Language.FACTIONS_HOME_TELEPORTED;
    }

    @Override
    public String factionsInvitedOthers() {
        return Language.FACTIONS_INVITED_OTHERS;
    }

    @Override
    public String factionsInvitedSelf() {
        return Language.FACTIONS_INVITED_SELF;
    }

    @Override
    public String factionsInviteAlreadyInvited() {
        return Language.FACTIONS_INVITE_ALREADY_INVITED;
    }

    @Override
    public String factionsInviteFactionFull() {
        return Language.FACTIONS_INVITE_FACTION_FULL;
    }

    @Override
    public String factionsInviteHoverText() {
        return Language.FACTIONS_INVITE_HOVER_TEXT;
    }

    @Override
    public String factionsInviteUsage() {
        return Language.FACTIONS_INVITE_USAGE;
    }

    @Override
    public String factionsJoined() {
        return Language.FACTIONS_JOINED;
    }

    @Override
    public String factionsJoinFactionFull() {
        return Language.FACTIONS_JOIN_FACTION_FULL;
    }

    @Override
    public String factionsJoinUsage() {
        return Language.FACTIONS_JOIN_USAGE;
    }

    @Override
    public String factionsKickedOthers() {
        return Language.FACTIONS_KICKED_OTHERS;
    }

    @Override
    public String factionsKickedSelf() {
        return Language.FACTIONS_KICKED_SELF;
    }

    @Override
    public String factionsKickUsage() {
        return Language.FACTIONS_KICK_USAGE;
    }

    @Override
    public String factionsLeaderAlreadyLeader() {
        return Language.FACTIONS_LEADER_ALREADY_LEADER;
    }

    @Override
    public String factionsLeaderLeaderChanged() {
        return Language.FACTIONS_LEADER_LEADER_CHANGED;
    }

    @Override
    public String factionsLeaderLeave() {
        return Language.FACTIONS_LEADER_LEAVE;
    }

    @Override
    public String factionsLeaderUsage() {
        return Language.FACTIONS_LEADER_USAGE;
    }

    @Override
    public String factionsLeftOthers() {
        return Language.FACTIONS_LEFT_OTHERS;
    }

    @Override
    public String factionsLeftSelf() {
        return Language.FACTIONS_LEFT_SELF;
    }

    @Override
    public String factionsListFactionFormat() {
        return Language.FACTIONS_LIST_FACTION_FORMAT;
    }

    @Override
    public List<String> factionsListFooter() {
        return Language.FACTIONS_LIST_FOOTER;
    }

    @Override
    public List<String> factionsListHeader() {
        return Language.FACTIONS_LIST_HEADER;
    }

    @Override
    public String factionsListPageNotFound() {
        return Language.FACTIONS_LIST_PAGE_NOT_FOUND;
    }

    @Override
    public String factionsLivesDeposited() {
        return Language.FACTIONS_LIVES_DEPOSITED;
    }

    @Override
    public String factionsLivesDepositNotEnoughLives() {
        return Language.FACTIONS_LIVES_DEPOSIT_NOT_ENOUGH_LIVES;
    }

    @Override
    public String factionsLivesDepositUsage() {
        return Language.FACTIONS_LIVES_DEPOSIT_USAGE;
    }

    @Override
    public String factionsLivesOthers() {
        return Language.FACTIONS_LIVES_OTHERS;
    }

    @Override
    public String factionsLivesRevived() {
        return Language.FACTIONS_LIVES_REVIVED;
    }

    @Override
    public String factionsLivesReviveNotDeathbanned() {
        return Language.FACTIONS_LIVES_REVIVE_NOT_DEATHBANNED;
    }

    @Override
    public String factionsLivesReviveNotEnoughLives() {
        return Language.FACTIONS_LIVES_REVIVE_NOT_ENOUGH_LIVES;
    }

    @Override
    public String factionsLivesReviveUsage() {
        return Language.FACTIONS_LIVES_REVIVE_USAGE;
    }

    @Override
    public String factionsLivesSelf() {
        return Language.FACTIONS_LIVES_SELF;
    }

    @Override
    public String factionsLivesWithdrawn() {
        return Language.FACTIONS_LIVES_WITHDRAWN;
    }

    @Override
    public String factionsLivesWithdrawNotEnoughLives() {
        return Language.FACTIONS_LIVES_WITHDRAW_NOT_ENOUGH_LIVES;
    }

    @Override
    public String factionsLivesWithdrawUsage() {
        return Language.FACTIONS_LIVES_WITHDRAW_USAGE;
    }

    @Override
    public String factionsMustBeLeader() {
        return Language.FACTIONS_MUST_BE_LEADER;
    }

    @Override
    public String factionsNameNotAlphanumeric() {
        return Language.FACTIONS_NAME_NOT_ALPHANUMERIC;
    }

    @Override
    public String factionsNameTooBig() {
        return Language.FACTIONS_NAME_TOO_BIG;
    }

    @Override
    public String factionsNameTooShort() {
        return Language.FACTIONS_NAME_TOO_SHORT;
    }

    @Override
    public String factionsNotInvited() {
        return Language.FACTIONS_NOT_INVITED;
    }

    @Override
    public String factionsNotInFaction() {
        return Language.FACTIONS_NOT_IN_FACTION;
    }

    @Override
    public String factionsNotInFactionOthers() {
        return Language.FACTIONS_NOT_IN_FACTION_OTHERS;
    }

    @Override
    public String factionsNotInFactionSelf() {
        return Language.FACTIONS_NOT_IN_FACTION_SELF;
    }

    @Override
    public String factionsNoPermission() {
        return Language.FACTIONS_NO_PERMISSION;
    }

    @Override
    public String factionsNoPermissionRole() {
        return Language.FACTIONS_NO_PERMISSION_ROLE;
    }

    @Override
    public String factionsOpenClosed() {
        return Language.FACTIONS_OPEN_CLOSED;
    }

    @Override
    public String factionsOpenCooldown() {
        return Language.FACTIONS_OPEN_COOLDOWN;
    }

    @Override
    public String factionsOpenOpened() {
        return Language.FACTIONS_OPEN_OPENED;
    }

    @Override
    public String factionsPromoteMaxPromote() {
        return Language.FACTIONS_PROMOTE_MAX_PROMOTE;
    }

    @Override
    public String factionsPromotePromoted() {
        return Language.FACTIONS_PROMOTE_PROMOTED;
    }

    @Override
    public String factionsPromoteUsage() {
        return Language.FACTIONS_PROMOTE_USAGE;
    }

    @Override
    public String factionsRallySet() {
        return Language.FACTIONS_RALLY_SET;
    }

    @Override
    public String factionsRemovedFaction() {
        return Language.FACTIONS_REMOVED_FACTION;
    }

    @Override
    public String factionsRemovedSender() {
        return Language.FACTIONS_REMOVED_SENDER;
    }

    @Override
    public String factionsRemoveCannotRemoveThisType() {
        return Language.FACTIONS_REMOVE_CANNOT_REMOVE_THIS_TYPE;
    }

    @Override
    public String factionsRemoveClaimNoClaim() {
        return Language.FACTIONS_REMOVE_CLAIM_NO_CLAIM;
    }

    @Override
    public String factionsRemoveClaimRemovedFaction() {
        return Language.FACTIONS_REMOVE_CLAIM_REMOVED_FACTION;
    }

    @Override
    public String factionsRemoveClaimRemovedSender() {
        return Language.FACTIONS_REMOVE_CLAIM_REMOVED_SENDER;
    }

    @Override
    public String factionsRemoveDtrChangedFaction() {
        return Language.FACTIONS_REMOVE_DTR_CHANGED_FACTION;
    }

    @Override
    public String factionsRemoveDtrChangedSender() {
        return Language.FACTIONS_REMOVE_DTR_CHANGED_SENDER;
    }

    @Override
    public String factionsRemoveDtrUsage() {
        return Language.FACTIONS_REMOVE_DTR_USAGE;
    }

    @Override
    public String factionsRemoveRallyNotSet() {
        return Language.FACTIONS_REMOVE_RALLY_NOT_SET;
    }

    @Override
    public String factionsRemoveRallyRemoved() {
        return Language.FACTIONS_REMOVE_RALLY_REMOVED;
    }

    @Override
    public String factionsRemoveUsage() {
        return Language.FACTIONS_REMOVE_USAGE;
    }

    @Override
    public String factionsRenamed() {
        return Language.FACTIONS_RENAMED;
    }

    @Override
    public String factionsRenameSameName() {
        return Language.FACTIONS_RENAME_SAME_NAME;
    }

    @Override
    public String factionsRenameUsage() {
        return Language.FACTIONS_RENAME_USAGE;
    }

    @Override
    public String factionsSafezoneChanged() {
        return Language.FACTIONS_SAFEZONE_CHANGED;
    }

    @Override
    public String factionsSafezoneNotSystemFaction() {
        return Language.FACTIONS_SAFEZONE_NOT_SYSTEM_FACTION;
    }

    @Override
    public String factionsSafezoneUsage() {
        return Language.FACTIONS_SAFEZONE_USAGE;
    }

    @Override
    public String factionsSaved() {
        return Language.FACTIONS_SAVED;
    }

    @Override
    public String factionsSetBalanceChangedFaction() {
        return Language.FACTIONS_SET_BALANCE_CHANGED_FACTION;
    }

    @Override
    public String factionsSetBalanceChangedSender() {
        return Language.FACTIONS_SET_BALANCE_CHANGED_SENDER;
    }

    @Override
    public String factionsSetBalanceUsage() {
        return Language.FACTIONS_SET_BALANCE_USAGE;
    }

    @Override
    public String factionsSetDtrChangedFaction() {
        return Language.FACTIONS_SET_DTR_CHANGED_FACTION;
    }

    @Override
    public String factionsSetDtrChangedSender() {
        return Language.FACTIONS_SET_DTR_CHANGED_SENDER;
    }

    @Override
    public String factionsSetDtrUsage() {
        return Language.FACTIONS_SET_DTR_USAGE;
    }

    @Override
    public String factionsSetFreezeChangedFaction() {
        return Language.FACTIONS_SET_FREEZE_CHANGED_FACTION;
    }

    @Override
    public String factionsSetFreezeChangedSender() {
        return Language.FACTIONS_SET_FREEZE_CHANGED_SENDER;
    }

    @Override
    public String factionsSetFreezeUsage() {
        return Language.FACTIONS_SET_FREEZE_USAGE;
    }

    @Override
    public String factionsSetHomeHomeSet() {
        return Language.FACTIONS_SET_HOME_HOME_SET;
    }

    @Override
    public String factionsSetHomeNotInOwnClaim() {
        return Language.FACTIONS_SET_HOME_NOT_IN_OWN_CLAIM;
    }

    @Override
    public String factionsSetKillsChangedFaction() {
        return Language.FACTIONS_SET_KILLS_CHANGED_FACTION;
    }

    @Override
    public String factionsSetKillsChangedSender() {
        return Language.FACTIONS_SET_KILLS_CHANGED_SENDER;
    }

    @Override
    public String factionsSetKillsUsage() {
        return Language.FACTIONS_SET_KILLS_USAGE;
    }

    @Override
    public String factionsSetLivesChangedFaction() {
        return Language.FACTIONS_SET_LIVES_CHANGED_FACTION;
    }

    @Override
    public String factionsSetLivesChangedSender() {
        return Language.FACTIONS_SET_LIVES_CHANGED_SENDER;
    }

    @Override
    public String factionsSetLivesUsage() {
        return Language.FACTIONS_SET_LIVES_USAGE;
    }

    @Override
    public String factionsSetPointsChangedFaction() {
        return Language.FACTIONS_SET_POINTS_CHANGED_FACTION;
    }

    @Override
    public String factionsSetPointsChangedSender() {
        return Language.FACTIONS_SET_POINTS_CHANGED_SENDER;
    }

    @Override
    public String factionsSetPointsUsage() {
        return Language.FACTIONS_SET_POINTS_USAGE;
    }

    @Override
    public String factionsShowHoverText() {
        return Language.FACTIONS_SHOW_HOVER_TEXT;
    }

    @Override
    public String factionsStuckAlreadyTeleporting() {
        return Language.FACTIONS_STUCK_ALREADY_TELEPORTING;
    }

    @Override
    public String factionsStuckInOwnClaim() {
        return Language.FACTIONS_STUCK_IN_OWN_CLAIM;
    }

    @Override
    public String factionsStuckOnlyFromEnemyClaims() {
        return Language.FACTIONS_STUCK_ONLY_FROM_ENEMY_CLAIMS;
    }

    @Override
    public String factionsStuckOnlyInOverworld() {
        return Language.FACTIONS_STUCK_ONLY_IN_OVERWORLD;
    }

    @Override
    public String factionsStuckTaskStarted() {
        return Language.FACTIONS_STUCK_TASK_STARTED;
    }

    @Override
    public String factionsSystemCreated() {
        return Language.FACTIONS_SYSTEM_CREATED;
    }

    @Override
    public String factionsSystemCreateUsage() {
        return Language.FACTIONS_SYSTEM_CREATE_USAGE;
    }

    @Override
    public String factionsSystemListFactionFormat() {
        return Language.FACTIONS_SYSTEM_LIST_FACTION_FORMAT;
    }

    @Override
    public String factionsSystemListFooter() {
        return Language.FACTIONS_SYSTEM_LIST_FOOTER;
    }

    @Override
    public List<String> factionsSystemListHeader() {
        return Language.FACTIONS_SYSTEM_LIST_HEADER;
    }

    @Override
    public String factionsSystemRenamed() {
        return Language.FACTIONS_SYSTEM_RENAMED;
    }

    @Override
    public String factionsSystemRenameCannotRenameThisType() {
        return Language.FACTIONS_SYSTEM_RENAME_CANNOT_RENAME_THIS_TYPE;
    }

    @Override
    public String factionsSystemRenameNotSystemFaction() {
        return Language.FACTIONS_SYSTEM_RENAME_NOT_SYSTEM_FACTION;
    }

    @Override
    public String factionsSystemRenameSameName() {
        return Language.FACTIONS_SYSTEM_RENAME_SAME_NAME;
    }

    @Override
    public String factionsSystemRenameUsage() {
        return Language.FACTIONS_SYSTEM_RENAME_USAGE;
    }

    @Override
    public String factionsThawChangedFaction() {
        return Language.FACTIONS_THAW_CHANGED_FACTION;
    }

    @Override
    public String factionsThawChangedSender() {
        return Language.FACTIONS_THAW_CHANGED_SENDER;
    }

    @Override
    public String factionsThawUsage() {
        return Language.FACTIONS_THAW_USAGE;
    }

    @Override
    public String factionsTpHereTeleportedFaction() {
        return Language.FACTIONS_TP_HERE_TELEPORTED_FACTION;
    }

    @Override
    public String factionsTpHereTeleportedSender() {
        return Language.FACTIONS_TP_HERE_TELEPORTED_SENDER;
    }

    @Override
    public String factionsTpHereUsage() {
        return Language.FACTIONS_TP_HERE_USAGE;
    }

    @Override
    public String factionsUnallyNotAllies() {
        return Language.FACTIONS_UNALLY_NOT_ALLIES;
    }

    @Override
    public String factionsUnallyRemoved() {
        return Language.FACTIONS_UNALLY_REMOVED;
    }

    @Override
    public String factionsUnallyUsage() {
        return Language.FACTIONS_UNALLY_USAGE;
    }

    @Override
    public String factionsUnclaimed() {
        return Language.FACTIONS_UNCLAIMED;
    }

    @Override
    public String factionsUnclaimedAll() {
        return Language.FACTIONS_UNCLAIMED_ALL;
    }

    @Override
    public String factionsUnclaimAllHomeTeleportCancelled() {
        return Language.FACTIONS_UNCLAIM_ALL_HOME_TELEPORT_CANCELLED;
    }

    @Override
    public String factionsUnclaimAllNoClaims() {
        return Language.FACTIONS_UNCLAIM_ALL_NO_CLAIMS;
    }

    @Override
    public String factionsUnclaimHomeTeleportCancelled() {
        return Language.FACTIONS_UNCLAIM_HOME_TELEPORT_CANCELLED;
    }

    @Override
    public String factionsUnclaimNotOwner() {
        return Language.FACTIONS_UNCLAIM_NOT_OWNER;
    }

    @Override
    public String factionsUnclaimNoClaims() {
        return Language.FACTIONS_UNCLAIM_NO_CLAIMS;
    }

    @Override
    public String factionsUnfocusFactionDoesntExist() {
        return Language.FACTIONS_UNFOCUS_FACTION_DOESNT_EXIST;
    }

    @Override
    public String factionsUnfocusNotFocusing() {
        return Language.FACTIONS_UNFOCUS_NOT_FOCUSING;
    }

    @Override
    public String factionsUnfocusUnfocused() {
        return Language.FACTIONS_UNFOCUS_UNFOCUSED;
    }

    @Override
    public String factionsUninviteAll() {
        return Language.FACTIONS_UNINVITE_ALL;
    }

    @Override
    public String factionsUninviteNotInvited() {
        return Language.FACTIONS_UNINVITE_NOT_INVITED;
    }

    @Override
    public String factionsUninviteUninvited() {
        return Language.FACTIONS_UNINVITE_UNINVITED;
    }

    @Override
    public String factionsUninviteUsage() {
        return Language.FACTIONS_UNINVITE_USAGE;
    }

    @Override
    public String factionsWithdrawNotEnoughMoney() {
        return Language.FACTIONS_WITHDRAW_NOT_ENOUGH_MONEY;
    }

    @Override
    public String factionsWithdrawUsage() {
        return Language.FACTIONS_WITHDRAW_USAGE;
    }

    @Override
    public String factionsWithdrawWithdrawn() {
        return Language.FACTIONS_WITHDRAW_WITHDRAWN;
    }

    @Override
    public String factionPrefix() {
        return Language.FACTION_PREFIX;
    }

    @Override
    public String leaderboardsCommandFooter() {
        return Language.LEADERBOARDS_COMMAND_FOOTER;
    }

    @Override
    public String leaderboardsCommandHeader() {
        return Language.LEADERBOARDS_COMMAND_HEADER;
    }

    @Override
    public String leaderboardsFactionCommandUsage() {
        return Language.LEADERBOARDS_FACTION_COMMAND_USAGE;
    }

    @Override
    public String leaderboardsNoLeaderboards() {
        return Language.LEADERBOARDS_NO_LEADERBOARDS;
    }

    @Override
    public String leaderboardsTypeDoesntExist() {
        return Language.LEADERBOARDS_TYPE_DOESNT_EXIST;
    }

    @Override
    public String prefix() {
        return Language.PREFIX;
    }
}
