package me.qiooip.lazarus.modules.factions.commands.support;

import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsMessages;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class FakeCommandsMessages implements FactionsCommandsMessages {

    public String commandsCommandNotFound = "commandsCommandNotFound";

    @Override
    public String commandsCommandNotFound() {
        return this.commandsCommandNotFound;
    }

    public String commandsForPlayersOnly = "commandsForPlayersOnly";

    @Override
    public String commandsForPlayersOnly() {
        return this.commandsForPlayersOnly;
    }

    public String commandsInvalidDuration = "commandsInvalidDuration";

    @Override
    public String commandsInvalidDuration() {
        return this.commandsInvalidDuration;
    }

    public String commandsInvalidNumber = "commandsInvalidNumber";

    @Override
    public String commandsInvalidNumber() {
        return this.commandsInvalidNumber;
    }

    public String commandsNoPermission = "commandsNoPermission";

    @Override
    public String commandsNoPermission() {
        return this.commandsNoPermission;
    }

    public String commandsPlayerNotFound = "commandsPlayerNotFound";

    @Override
    public String commandsPlayerNotFound() {
        return this.commandsPlayerNotFound;
    }

    public String commandsPlayerNotOnline = "commandsPlayerNotOnline";

    @Override
    public String commandsPlayerNotOnline() {
        return this.commandsPlayerNotOnline;
    }

    public String factionsAbilitiesDisabled = "factionsAbilitiesDisabled";

    @Override
    public String factionsAbilitiesDisabled() {
        return this.factionsAbilitiesDisabled;
    }

    public String factionsAbilitiesEnabled = "factionsAbilitiesEnabled";

    @Override
    public String factionsAbilitiesEnabled() {
        return this.factionsAbilitiesEnabled;
    }

    public String factionsAbilitiesNotSystemFaction = "factionsAbilitiesNotSystemFaction";

    @Override
    public String factionsAbilitiesNotSystemFaction() {
        return this.factionsAbilitiesNotSystemFaction;
    }

    public String factionsAbilitiesUsage = "factionsAbilitiesUsage";

    @Override
    public String factionsAbilitiesUsage() {
        return this.factionsAbilitiesUsage;
    }

    public String factionsAddDtrChangedFaction = "factionsAddDtrChangedFaction";

    @Override
    public String factionsAddDtrChangedFaction() {
        return this.factionsAddDtrChangedFaction;
    }

    public String factionsAddDtrChangedSender = "factionsAddDtrChangedSender";

    @Override
    public String factionsAddDtrChangedSender() {
        return this.factionsAddDtrChangedSender;
    }

    public String factionsAddDtrUsage = "factionsAddDtrUsage";

    @Override
    public String factionsAddDtrUsage() {
        return this.factionsAddDtrUsage;
    }

    public String factionsAlliesDisabled = "factionsAlliesDisabled";

    @Override
    public String factionsAlliesDisabled() {
        return this.factionsAlliesDisabled;
    }

    public String factionsAllyAccepted = "factionsAllyAccepted";

    @Override
    public String factionsAllyAccepted() {
        return this.factionsAllyAccepted;
    }

    public String factionsAllyAlreadyAllies = "factionsAllyAlreadyAllies";

    @Override
    public String factionsAllyAlreadyAllies() {
        return this.factionsAllyAlreadyAllies;
    }

    public String factionsAllyCannotAllySelf = "factionsAllyCannotAllySelf";

    @Override
    public String factionsAllyCannotAllySelf() {
        return this.factionsAllyCannotAllySelf;
    }

    public String factionsAllyMaxAlliesOthers = "factionsAllyMaxAlliesOthers";

    @Override
    public String factionsAllyMaxAlliesOthers() {
        return this.factionsAllyMaxAlliesOthers;
    }

    public String factionsAllyMaxAlliesSelf = "factionsAllyMaxAlliesSelf";

    @Override
    public String factionsAllyMaxAlliesSelf() {
        return this.factionsAllyMaxAlliesSelf;
    }

    public String factionsAllyRequestedOthers = "factionsAllyRequestedOthers";

    @Override
    public String factionsAllyRequestedOthers() {
        return this.factionsAllyRequestedOthers;
    }

    public String factionsAllyRequestedSelf = "factionsAllyRequestedSelf";

    @Override
    public String factionsAllyRequestedSelf() {
        return this.factionsAllyRequestedSelf;
    }

    public String factionsAllyRequestAlreadySent = "factionsAllyRequestAlreadySent";

    @Override
    public String factionsAllyRequestAlreadySent() {
        return this.factionsAllyRequestAlreadySent;
    }

    public String factionsAllyUsage = "factionsAllyUsage";

    @Override
    public String factionsAllyUsage() {
        return this.factionsAllyUsage;
    }

    public String factionsAlreadyInFactionOthers = "factionsAlreadyInFactionOthers";

    @Override
    public String factionsAlreadyInFactionOthers() {
        return this.factionsAlreadyInFactionOthers;
    }

    public String factionsAlreadyInFactionSelf = "factionsAlreadyInFactionSelf";

    @Override
    public String factionsAlreadyInFactionSelf() {
        return this.factionsAlreadyInFactionSelf;
    }

    public String factionsAnnouncementMessage = "factionsAnnouncementMessage";

    @Override
    public String factionsAnnouncementMessage() {
        return this.factionsAnnouncementMessage;
    }

    public String factionsAnnouncementRemoved = "factionsAnnouncementRemoved";

    @Override
    public String factionsAnnouncementRemoved() {
        return this.factionsAnnouncementRemoved;
    }

    public String factionsAnnouncementUsage = "factionsAnnouncementUsage";

    @Override
    public String factionsAnnouncementUsage() {
        return this.factionsAnnouncementUsage;
    }

    public String factionsAutoReviveDisabled = "factionsAutoReviveDisabled";

    @Override
    public String factionsAutoReviveDisabled() {
        return this.factionsAutoReviveDisabled;
    }

    public String factionsAutoReviveEnabled = "factionsAutoReviveEnabled";

    @Override
    public String factionsAutoReviveEnabled() {
        return this.factionsAutoReviveEnabled;
    }

    public String factionsBalanceMessage = "factionsBalanceMessage";

    @Override
    public String factionsBalanceMessage() {
        return this.factionsBalanceMessage;
    }

    public String factionsBlockedFactionName = "factionsBlockedFactionName";

    @Override
    public String factionsBlockedFactionName() {
        return this.factionsBlockedFactionName;
    }

    public String factionsCannotDemoteSelf = "factionsCannotDemoteSelf";

    @Override
    public String factionsCannotDemoteSelf() {
        return this.factionsCannotDemoteSelf;
    }

    public String factionsCannotDisbandWhileRegenerating = "factionsCannotDisbandWhileRegenerating";

    @Override
    public String factionsCannotDisbandWhileRegenerating() {
        return this.factionsCannotDisbandWhileRegenerating;
    }

    public String factionsCannotJoinWhileRegenerating = "factionsCannotJoinWhileRegenerating";

    @Override
    public String factionsCannotJoinWhileRegenerating() {
        return this.factionsCannotJoinWhileRegenerating;
    }

    public String factionsCannotLeaveWhileInOwnClaim = "factionsCannotLeaveWhileInOwnClaim";

    @Override
    public String factionsCannotLeaveWhileInOwnClaim() {
        return this.factionsCannotLeaveWhileInOwnClaim;
    }

    public String factionsCannotLeaveWhileRegenerating = "factionsCannotLeaveWhileRegenerating";

    @Override
    public String factionsCannotLeaveWhileRegenerating() {
        return this.factionsCannotLeaveWhileRegenerating;
    }

    public String factionsCannotPromoteSelf = "factionsCannotPromoteSelf";

    @Override
    public String factionsCannotPromoteSelf() {
        return this.factionsCannotPromoteSelf;
    }

    public String factionsCannotUnclaimAllWhileRegenerating = "factionsCannotUnclaimAllWhileRegenerating";

    @Override
    public String factionsCannotUnclaimAllWhileRegenerating() {
        return this.factionsCannotUnclaimAllWhileRegenerating;
    }

    public String factionsCannotUnclaimWhileRegenerating = "factionsCannotUnclaimWhileRegenerating";

    @Override
    public String factionsCannotUnclaimWhileRegenerating() {
        return this.factionsCannotUnclaimWhileRegenerating;
    }

    public String factionsChatCommandChanged = "factionsChatCommandChanged";

    @Override
    public String factionsChatCommandChanged() {
        return this.factionsChatCommandChanged;
    }

    public String factionsClaimCanClaimOnlyInOverworld = "factionsClaimCanClaimOnlyInOverworld";

    @Override
    public String factionsClaimCanClaimOnlyInOverworld() {
        return this.factionsClaimCanClaimOnlyInOverworld;
    }

    public String factionsClaimClaimingWandReceived = "factionsClaimClaimingWandReceived";

    @Override
    public String factionsClaimClaimingWandReceived() {
        return this.factionsClaimClaimingWandReceived;
    }

    public String factionsClaimClaimClaimed = "factionsClaimClaimClaimed";

    @Override
    public String factionsClaimClaimClaimed() {
        return this.factionsClaimClaimClaimed;
    }

    public String factionsClaimClaimNotConnected = "factionsClaimClaimNotConnected";

    @Override
    public String factionsClaimClaimNotConnected() {
        return this.factionsClaimClaimNotConnected;
    }

    public String factionsClaimForClaimClaimed = "factionsClaimForClaimClaimed";

    @Override
    public String factionsClaimForClaimClaimed() {
        return this.factionsClaimForClaimClaimed;
    }

    public String factionsClaimForClaimOverlapping = "factionsClaimForClaimOverlapping";

    @Override
    public String factionsClaimForClaimOverlapping() {
        return this.factionsClaimForClaimOverlapping;
    }

    public String factionsClaimForMakeASelection = "factionsClaimForMakeASelection";

    @Override
    public String factionsClaimForMakeASelection() {
        return this.factionsClaimForMakeASelection;
    }

    public String factionsClaimForNotSystemFaction = "factionsClaimForNotSystemFaction";

    @Override
    public String factionsClaimForNotSystemFaction() {
        return this.factionsClaimForNotSystemFaction;
    }

    public String factionsClaimForSetBothPositions = "factionsClaimForSetBothPositions";

    @Override
    public String factionsClaimForSetBothPositions() {
        return this.factionsClaimForSetBothPositions;
    }

    public String factionsClaimForUsage = "factionsClaimForUsage";

    @Override
    public String factionsClaimForUsage() {
        return this.factionsClaimForUsage;
    }

    public String factionsClaimInventoryFull = "factionsClaimInventoryFull";

    @Override
    public String factionsClaimInventoryFull() {
        return this.factionsClaimInventoryFull;
    }

    public String factionsClaimMaxClaimsExceeded = "factionsClaimMaxClaimsExceeded";

    @Override
    public String factionsClaimMaxClaimsExceeded() {
        return this.factionsClaimMaxClaimsExceeded;
    }

    public String factionsClaimNotEnoughMoney = "factionsClaimNotEnoughMoney";

    @Override
    public String factionsClaimNotEnoughMoney() {
        return this.factionsClaimNotEnoughMoney;
    }

    public String factionsClaimSpawnTooClose = "factionsClaimSpawnTooClose";

    @Override
    public String factionsClaimSpawnTooClose() {
        return this.factionsClaimSpawnTooClose;
    }

    public String factionsClearClaimsClearedFaction = "factionsClearClaimsClearedFaction";

    @Override
    public String factionsClearClaimsClearedFaction() {
        return this.factionsClearClaimsClearedFaction;
    }

    public String factionsClearClaimsClearedSender = "factionsClearClaimsClearedSender";

    @Override
    public String factionsClearClaimsClearedSender() {
        return this.factionsClearClaimsClearedSender;
    }

    public String factionsClearClaimsHomeTeleportCancelled = "factionsClearClaimsHomeTeleportCancelled";

    @Override
    public String factionsClearClaimsHomeTeleportCancelled() {
        return this.factionsClearClaimsHomeTeleportCancelled;
    }

    public String factionsClearClaimsUsage = "factionsClearClaimsUsage";

    @Override
    public String factionsClearClaimsUsage() {
        return this.factionsClearClaimsUsage;
    }

    public String factionsColorChanged = "factionsColorChanged";

    @Override
    public String factionsColorChanged() {
        return this.factionsColorChanged;
    }

    public String factionsColorDoesntExist = "factionsColorDoesntExist";

    @Override
    public String factionsColorDoesntExist() {
        return this.factionsColorDoesntExist;
    }

    public String factionsColorNotSystemFaction = "factionsColorNotSystemFaction";

    @Override
    public String factionsColorNotSystemFaction() {
        return this.factionsColorNotSystemFaction;
    }

    public String factionsColorUsage = "factionsColorUsage";

    @Override
    public String factionsColorUsage() {
        return this.factionsColorUsage;
    }

    public String factionsCreated = "factionsCreated";

    @Override
    public String factionsCreated() {
        return this.factionsCreated;
    }

    public String factionsCreateUsage = "factionsCreateUsage";

    @Override
    public String factionsCreateUsage() {
        return this.factionsCreateUsage;
    }

    public String factionsDeathbanChanged = "factionsDeathbanChanged";

    @Override
    public String factionsDeathbanChanged() {
        return this.factionsDeathbanChanged;
    }

    public String factionsDeathbanNotSystemFaction = "factionsDeathbanNotSystemFaction";

    @Override
    public String factionsDeathbanNotSystemFaction() {
        return this.factionsDeathbanNotSystemFaction;
    }

    public String factionsDeathbanUsage = "factionsDeathbanUsage";

    @Override
    public String factionsDeathbanUsage() {
        return this.factionsDeathbanUsage;
    }

    public String factionsDemoteDemoted = "factionsDemoteDemoted";

    @Override
    public String factionsDemoteDemoted() {
        return this.factionsDemoteDemoted;
    }

    public String factionsDemoteMinDemote = "factionsDemoteMinDemote";

    @Override
    public String factionsDemoteMinDemote() {
        return this.factionsDemoteMinDemote;
    }

    public String factionsDemoteUsage = "factionsDemoteUsage";

    @Override
    public String factionsDemoteUsage() {
        return this.factionsDemoteUsage;
    }

    public String factionsDepositCanNotDepositZero = "factionsDepositCanNotDepositZero";

    @Override
    public String factionsDepositCanNotDepositZero() {
        return this.factionsDepositCanNotDepositZero;
    }

    public String factionsDepositDeposited = "factionsDepositDeposited";

    @Override
    public String factionsDepositDeposited() {
        return this.factionsDepositDeposited;
    }

    public String factionsDepositNotEnoughMoney = "factionsDepositNotEnoughMoney";

    @Override
    public String factionsDepositNotEnoughMoney() {
        return this.factionsDepositNotEnoughMoney;
    }

    public String factionsDepositUsage = "factionsDepositUsage";

    @Override
    public String factionsDepositUsage() {
        return this.factionsDepositUsage;
    }

    public String factionsDisbanded = "factionsDisbanded";

    @Override
    public String factionsDisbanded() {
        return this.factionsDisbanded;
    }

    public String factionsDisbandRaidableDeny = "factionsDisbandRaidableDeny";

    @Override
    public String factionsDisbandRaidableDeny() {
        return this.factionsDisbandRaidableDeny;
    }

    public String factionsEnderpearlsDisabled = "factionsEnderpearlsDisabled";

    @Override
    public String factionsEnderpearlsDisabled() {
        return this.factionsEnderpearlsDisabled;
    }

    public String factionsEnderpearlsEnabled = "factionsEnderpearlsEnabled";

    @Override
    public String factionsEnderpearlsEnabled() {
        return this.factionsEnderpearlsEnabled;
    }

    public String factionsEnderpearlsNotSystemFaction = "factionsEnderpearlsNotSystemFaction";

    @Override
    public String factionsEnderpearlsNotSystemFaction() {
        return this.factionsEnderpearlsNotSystemFaction;
    }

    public String factionsEnderpearlsUsage = "factionsEnderpearlsUsage";

    @Override
    public String factionsEnderpearlsUsage() {
        return this.factionsEnderpearlsUsage;
    }

    public String factionsFactionAlreadyExists = "factionsFactionAlreadyExists";

    @Override
    public String factionsFactionAlreadyExists() {
        return this.factionsFactionAlreadyExists;
    }

    public String factionsFactionDoesntExist = "factionsFactionDoesntExist";

    @Override
    public String factionsFactionDoesntExist() {
        return this.factionsFactionDoesntExist;
    }

    public String factionsFocusAlreadyFocusing = "factionsFocusAlreadyFocusing";

    @Override
    public String factionsFocusAlreadyFocusing() {
        return this.factionsFocusAlreadyFocusing;
    }

    public String factionsFocusCannotFocus = "factionsFocusCannotFocus";

    @Override
    public String factionsFocusCannotFocus() {
        return this.factionsFocusCannotFocus;
    }

    public List<String> factionsFocusFocused = new ArrayList<>();

    @Override
    public List<String> factionsFocusFocused() {
        return this.factionsFocusFocused;
    }

    public String factionsFocusUsage = "factionsFocusUsage";

    @Override
    public String factionsFocusUsage() {
        return this.factionsFocusUsage;
    }

    public String factionsForceDemotedFaction = "factionsForceDemotedFaction";

    @Override
    public String factionsForceDemotedFaction() {
        return this.factionsForceDemotedFaction;
    }

    public String factionsForceDemotedSender = "factionsForceDemotedSender";

    @Override
    public String factionsForceDemotedSender() {
        return this.factionsForceDemotedSender;
    }

    public String factionsForceDemoteCannotDemoteLeader = "factionsForceDemoteCannotDemoteLeader";

    @Override
    public String factionsForceDemoteCannotDemoteLeader() {
        return this.factionsForceDemoteCannotDemoteLeader;
    }

    public String factionsForceDemoteMinDemote = "factionsForceDemoteMinDemote";

    @Override
    public String factionsForceDemoteMinDemote() {
        return this.factionsForceDemoteMinDemote;
    }

    public String factionsForceDemoteUsage = "factionsForceDemoteUsage";

    @Override
    public String factionsForceDemoteUsage() {
        return this.factionsForceDemoteUsage;
    }

    public String factionsForceJoined = "factionsForceJoined";

    @Override
    public String factionsForceJoined() {
        return this.factionsForceJoined;
    }

    public String factionsForceJoinUsage = "factionsForceJoinUsage";

    @Override
    public String factionsForceJoinUsage() {
        return this.factionsForceJoinUsage;
    }

    public String factionsForceKickedOthers = "factionsForceKickedOthers";

    @Override
    public String factionsForceKickedOthers() {
        return this.factionsForceKickedOthers;
    }

    public String factionsForceKickedSelf = "factionsForceKickedSelf";

    @Override
    public String factionsForceKickedSelf() {
        return this.factionsForceKickedSelf;
    }

    public String factionsForceKickedSender = "factionsForceKickedSender";

    @Override
    public String factionsForceKickedSender() {
        return this.factionsForceKickedSender;
    }

    public String factionsForceKickCannotKickLeader = "factionsForceKickCannotKickLeader";

    @Override
    public String factionsForceKickCannotKickLeader() {
        return this.factionsForceKickCannotKickLeader;
    }

    public String factionsForceKickUsage = "factionsForceKickUsage";

    @Override
    public String factionsForceKickUsage() {
        return this.factionsForceKickUsage;
    }

    public String factionsForceLeaderAlreadyLeader = "factionsForceLeaderAlreadyLeader";

    @Override
    public String factionsForceLeaderAlreadyLeader() {
        return this.factionsForceLeaderAlreadyLeader;
    }

    public String factionsForceLeaderChangedFaction = "factionsForceLeaderChangedFaction";

    @Override
    public String factionsForceLeaderChangedFaction() {
        return this.factionsForceLeaderChangedFaction;
    }

    public String factionsForceLeaderChangedSender = "factionsForceLeaderChangedSender";

    @Override
    public String factionsForceLeaderChangedSender() {
        return this.factionsForceLeaderChangedSender;
    }

    public String factionsForceLeaderUsage = "factionsForceLeaderUsage";

    @Override
    public String factionsForceLeaderUsage() {
        return this.factionsForceLeaderUsage;
    }

    public String factionsForcePromotedFaction = "factionsForcePromotedFaction";

    @Override
    public String factionsForcePromotedFaction() {
        return this.factionsForcePromotedFaction;
    }

    public String factionsForcePromotedSender = "factionsForcePromotedSender";

    @Override
    public String factionsForcePromotedSender() {
        return this.factionsForcePromotedSender;
    }

    public String factionsForcePromoteMaxPromote = "factionsForcePromoteMaxPromote";

    @Override
    public String factionsForcePromoteMaxPromote() {
        return this.factionsForcePromoteMaxPromote;
    }

    public String factionsForcePromoteUsage = "factionsForcePromoteUsage";

    @Override
    public String factionsForcePromoteUsage() {
        return this.factionsForcePromoteUsage;
    }

    public String factionsForceRenamed = "factionsForceRenamed";

    @Override
    public String factionsForceRenamed() {
        return this.factionsForceRenamed;
    }

    public String factionsForceRenameSameName = "factionsForceRenameSameName";

    @Override
    public String factionsForceRenameSameName() {
        return this.factionsForceRenameSameName;
    }

    public String factionsForceRenameUsage = "factionsForceRenameUsage";

    @Override
    public String factionsForceRenameUsage() {
        return this.factionsForceRenameUsage;
    }

    public String factionsFriendlyFireToggledOff = "factionsFriendlyFireToggledOff";

    @Override
    public String factionsFriendlyFireToggledOff() {
        return this.factionsFriendlyFireToggledOff;
    }

    public String factionsFriendlyFireToggledOn = "factionsFriendlyFireToggledOn";

    @Override
    public String factionsFriendlyFireToggledOn() {
        return this.factionsFriendlyFireToggledOn;
    }

    public Map<Integer, List<String>> factionsHelpPages = new HashMap<>();

    @Override
    public Map<Integer, List<String>> factionsHelpPages() {
        return this.factionsHelpPages;
    }

    public String factionsHelpPageNotFound = "factionsHelpPageNotFound";

    @Override
    public String factionsHelpPageNotFound() {
        return this.factionsHelpPageNotFound;
    }

    public String factionsHomeCannotTeleportAlreadyTeleporting = "factionsHomeCannotTeleportAlreadyTeleporting";

    @Override
    public String factionsHomeCannotTeleportAlreadyTeleporting() {
        return this.factionsHomeCannotTeleportAlreadyTeleporting;
    }

    public String factionsHomeCannotTeleportInCombat = "factionsHomeCannotTeleportInCombat";

    @Override
    public String factionsHomeCannotTeleportInCombat() {
        return this.factionsHomeCannotTeleportInCombat;
    }

    public String factionsHomeCannotTeleportInEnemyTerritory = "factionsHomeCannotTeleportInEnemyTerritory";

    @Override
    public String factionsHomeCannotTeleportInEnemyTerritory() {
        return this.factionsHomeCannotTeleportInEnemyTerritory;
    }

    public String factionsHomeCannotTeleportWithPvpTimer = "factionsHomeCannotTeleportWithPvpTimer";

    @Override
    public String factionsHomeCannotTeleportWithPvpTimer() {
        return this.factionsHomeCannotTeleportWithPvpTimer;
    }

    public String factionsHomeNotSet = "factionsHomeNotSet";

    @Override
    public String factionsHomeNotSet() {
        return this.factionsHomeNotSet;
    }

    public String factionsHomeTaskStarted = "factionsHomeTaskStarted";

    @Override
    public String factionsHomeTaskStarted() {
        return this.factionsHomeTaskStarted;
    }

    public String factionsHomeTeleported = "factionsHomeTeleported";

    @Override
    public String factionsHomeTeleported() {
        return this.factionsHomeTeleported;
    }

    public String factionsInvitedOthers = "factionsInvitedOthers";

    @Override
    public String factionsInvitedOthers() {
        return this.factionsInvitedOthers;
    }

    public String factionsInvitedSelf = "factionsInvitedSelf";

    @Override
    public String factionsInvitedSelf() {
        return this.factionsInvitedSelf;
    }

    public String factionsInviteAlreadyInvited = "factionsInviteAlreadyInvited";

    @Override
    public String factionsInviteAlreadyInvited() {
        return this.factionsInviteAlreadyInvited;
    }

    public String factionsInviteFactionFull = "factionsInviteFactionFull";

    @Override
    public String factionsInviteFactionFull() {
        return this.factionsInviteFactionFull;
    }

    public String factionsInviteHoverText = "factionsInviteHoverText";

    @Override
    public String factionsInviteHoverText() {
        return this.factionsInviteHoverText;
    }

    public String factionsInviteUsage = "factionsInviteUsage";

    @Override
    public String factionsInviteUsage() {
        return this.factionsInviteUsage;
    }

    public String factionsJoined = "factionsJoined";

    @Override
    public String factionsJoined() {
        return this.factionsJoined;
    }

    public String factionsJoinFactionFull = "factionsJoinFactionFull";

    @Override
    public String factionsJoinFactionFull() {
        return this.factionsJoinFactionFull;
    }

    public String factionsJoinUsage = "factionsJoinUsage";

    @Override
    public String factionsJoinUsage() {
        return this.factionsJoinUsage;
    }

    public String factionsKickedOthers = "factionsKickedOthers";

    @Override
    public String factionsKickedOthers() {
        return this.factionsKickedOthers;
    }

    public String factionsKickedSelf = "factionsKickedSelf";

    @Override
    public String factionsKickedSelf() {
        return this.factionsKickedSelf;
    }

    public String factionsKickUsage = "factionsKickUsage";

    @Override
    public String factionsKickUsage() {
        return this.factionsKickUsage;
    }

    public String factionsLeaderAlreadyLeader = "factionsLeaderAlreadyLeader";

    @Override
    public String factionsLeaderAlreadyLeader() {
        return this.factionsLeaderAlreadyLeader;
    }

    public String factionsLeaderLeaderChanged = "factionsLeaderLeaderChanged";

    @Override
    public String factionsLeaderLeaderChanged() {
        return this.factionsLeaderLeaderChanged;
    }

    public String factionsLeaderLeave = "factionsLeaderLeave";

    @Override
    public String factionsLeaderLeave() {
        return this.factionsLeaderLeave;
    }

    public String factionsLeaderUsage = "factionsLeaderUsage";

    @Override
    public String factionsLeaderUsage() {
        return this.factionsLeaderUsage;
    }

    public String factionsLeftOthers = "factionsLeftOthers";

    @Override
    public String factionsLeftOthers() {
        return this.factionsLeftOthers;
    }

    public String factionsLeftSelf = "factionsLeftSelf";

    @Override
    public String factionsLeftSelf() {
        return this.factionsLeftSelf;
    }

    public String factionsListFactionFormat = "factionsListFactionFormat";

    @Override
    public String factionsListFactionFormat() {
        return this.factionsListFactionFormat;
    }

    public List<String> factionsListFooter = new ArrayList<>();

    @Override
    public List<String> factionsListFooter() {
        return this.factionsListFooter;
    }

    public List<String> factionsListHeader = new ArrayList<>();

    @Override
    public List<String> factionsListHeader() {
        return this.factionsListHeader;
    }

    public String factionsListPageNotFound = "factionsListPageNotFound";

    @Override
    public String factionsListPageNotFound() {
        return this.factionsListPageNotFound;
    }

    public String factionsLivesDeposited = "factionsLivesDeposited";

    @Override
    public String factionsLivesDeposited() {
        return this.factionsLivesDeposited;
    }

    public String factionsLivesDepositNotEnoughLives = "factionsLivesDepositNotEnoughLives";

    @Override
    public String factionsLivesDepositNotEnoughLives() {
        return this.factionsLivesDepositNotEnoughLives;
    }

    public String factionsLivesDepositUsage = "factionsLivesDepositUsage";

    @Override
    public String factionsLivesDepositUsage() {
        return this.factionsLivesDepositUsage;
    }

    public String factionsLivesOthers = "factionsLivesOthers";

    @Override
    public String factionsLivesOthers() {
        return this.factionsLivesOthers;
    }

    public String factionsLivesRevived = "factionsLivesRevived";

    @Override
    public String factionsLivesRevived() {
        return this.factionsLivesRevived;
    }

    public String factionsLivesReviveNotDeathbanned = "factionsLivesReviveNotDeathbanned";

    @Override
    public String factionsLivesReviveNotDeathbanned() {
        return this.factionsLivesReviveNotDeathbanned;
    }

    public String factionsLivesReviveNotEnoughLives = "factionsLivesReviveNotEnoughLives";

    @Override
    public String factionsLivesReviveNotEnoughLives() {
        return this.factionsLivesReviveNotEnoughLives;
    }

    public String factionsLivesReviveUsage = "factionsLivesReviveUsage";

    @Override
    public String factionsLivesReviveUsage() {
        return this.factionsLivesReviveUsage;
    }

    public String factionsLivesSelf = "factionsLivesSelf";

    @Override
    public String factionsLivesSelf() {
        return this.factionsLivesSelf;
    }

    public String factionsLivesWithdrawn = "factionsLivesWithdrawn";

    @Override
    public String factionsLivesWithdrawn() {
        return this.factionsLivesWithdrawn;
    }

    public String factionsLivesWithdrawNotEnoughLives = "factionsLivesWithdrawNotEnoughLives";

    @Override
    public String factionsLivesWithdrawNotEnoughLives() {
        return this.factionsLivesWithdrawNotEnoughLives;
    }

    public String factionsLivesWithdrawUsage = "factionsLivesWithdrawUsage";

    @Override
    public String factionsLivesWithdrawUsage() {
        return this.factionsLivesWithdrawUsage;
    }

    public String factionsMustBeLeader = "factionsMustBeLeader";

    @Override
    public String factionsMustBeLeader() {
        return this.factionsMustBeLeader;
    }

    public String factionsNameNotAlphanumeric = "factionsNameNotAlphanumeric";

    @Override
    public String factionsNameNotAlphanumeric() {
        return this.factionsNameNotAlphanumeric;
    }

    public String factionsNameTooBig = "factionsNameTooBig";

    @Override
    public String factionsNameTooBig() {
        return this.factionsNameTooBig;
    }

    public String factionsNameTooShort = "factionsNameTooShort";

    @Override
    public String factionsNameTooShort() {
        return this.factionsNameTooShort;
    }

    public String factionsNotInvited = "factionsNotInvited";

    @Override
    public String factionsNotInvited() {
        return this.factionsNotInvited;
    }

    public String factionsNotInFaction = "factionsNotInFaction";

    @Override
    public String factionsNotInFaction() {
        return this.factionsNotInFaction;
    }

    public String factionsNotInFactionOthers = "factionsNotInFactionOthers";

    @Override
    public String factionsNotInFactionOthers() {
        return this.factionsNotInFactionOthers;
    }

    public String factionsNotInFactionSelf = "factionsNotInFactionSelf";

    @Override
    public String factionsNotInFactionSelf() {
        return this.factionsNotInFactionSelf;
    }

    public String factionsNoPermission = "factionsNoPermission";

    @Override
    public String factionsNoPermission() {
        return this.factionsNoPermission;
    }

    public String factionsNoPermissionRole = "factionsNoPermissionRole";

    @Override
    public String factionsNoPermissionRole() {
        return this.factionsNoPermissionRole;
    }

    public String factionsOpenClosed = "factionsOpenClosed";

    @Override
    public String factionsOpenClosed() {
        return this.factionsOpenClosed;
    }

    public String factionsOpenCooldown = "factionsOpenCooldown";

    @Override
    public String factionsOpenCooldown() {
        return this.factionsOpenCooldown;
    }

    public String factionsOpenOpened = "factionsOpenOpened";

    @Override
    public String factionsOpenOpened() {
        return this.factionsOpenOpened;
    }

    public String factionsPromoteMaxPromote = "factionsPromoteMaxPromote";

    @Override
    public String factionsPromoteMaxPromote() {
        return this.factionsPromoteMaxPromote;
    }

    public String factionsPromotePromoted = "factionsPromotePromoted";

    @Override
    public String factionsPromotePromoted() {
        return this.factionsPromotePromoted;
    }

    public String factionsPromoteUsage = "factionsPromoteUsage";

    @Override
    public String factionsPromoteUsage() {
        return this.factionsPromoteUsage;
    }

    public String factionsRallySet = "factionsRallySet";

    @Override
    public String factionsRallySet() {
        return this.factionsRallySet;
    }

    public String factionsRemovedFaction = "factionsRemovedFaction";

    @Override
    public String factionsRemovedFaction() {
        return this.factionsRemovedFaction;
    }

    public String factionsRemovedSender = "factionsRemovedSender";

    @Override
    public String factionsRemovedSender() {
        return this.factionsRemovedSender;
    }

    public String factionsRemoveCannotRemoveThisType = "factionsRemoveCannotRemoveThisType";

    @Override
    public String factionsRemoveCannotRemoveThisType() {
        return this.factionsRemoveCannotRemoveThisType;
    }

    public String factionsRemoveClaimNoClaim = "factionsRemoveClaimNoClaim";

    @Override
    public String factionsRemoveClaimNoClaim() {
        return this.factionsRemoveClaimNoClaim;
    }

    public String factionsRemoveClaimRemovedFaction = "factionsRemoveClaimRemovedFaction";

    @Override
    public String factionsRemoveClaimRemovedFaction() {
        return this.factionsRemoveClaimRemovedFaction;
    }

    public String factionsRemoveClaimRemovedSender = "factionsRemoveClaimRemovedSender";

    @Override
    public String factionsRemoveClaimRemovedSender() {
        return this.factionsRemoveClaimRemovedSender;
    }

    public String factionsRemoveDtrChangedFaction = "factionsRemoveDtrChangedFaction";

    @Override
    public String factionsRemoveDtrChangedFaction() {
        return this.factionsRemoveDtrChangedFaction;
    }

    public String factionsRemoveDtrChangedSender = "factionsRemoveDtrChangedSender";

    @Override
    public String factionsRemoveDtrChangedSender() {
        return this.factionsRemoveDtrChangedSender;
    }

    public String factionsRemoveDtrUsage = "factionsRemoveDtrUsage";

    @Override
    public String factionsRemoveDtrUsage() {
        return this.factionsRemoveDtrUsage;
    }

    public String factionsRemoveRallyNotSet = "factionsRemoveRallyNotSet";

    @Override
    public String factionsRemoveRallyNotSet() {
        return this.factionsRemoveRallyNotSet;
    }

    public String factionsRemoveRallyRemoved = "factionsRemoveRallyRemoved";

    @Override
    public String factionsRemoveRallyRemoved() {
        return this.factionsRemoveRallyRemoved;
    }

    public String factionsRemoveUsage = "factionsRemoveUsage";

    @Override
    public String factionsRemoveUsage() {
        return this.factionsRemoveUsage;
    }

    public String factionsRenamed = "factionsRenamed";

    @Override
    public String factionsRenamed() {
        return this.factionsRenamed;
    }

    public String factionsRenameSameName = "factionsRenameSameName";

    @Override
    public String factionsRenameSameName() {
        return this.factionsRenameSameName;
    }

    public String factionsRenameUsage = "factionsRenameUsage";

    @Override
    public String factionsRenameUsage() {
        return this.factionsRenameUsage;
    }

    public String factionsSafezoneChanged = "factionsSafezoneChanged";

    @Override
    public String factionsSafezoneChanged() {
        return this.factionsSafezoneChanged;
    }

    public String factionsSafezoneNotSystemFaction = "factionsSafezoneNotSystemFaction";

    @Override
    public String factionsSafezoneNotSystemFaction() {
        return this.factionsSafezoneNotSystemFaction;
    }

    public String factionsSafezoneUsage = "factionsSafezoneUsage";

    @Override
    public String factionsSafezoneUsage() {
        return this.factionsSafezoneUsage;
    }

    public String factionsSaved = "factionsSaved";

    @Override
    public String factionsSaved() {
        return this.factionsSaved;
    }

    public String factionsSetBalanceChangedFaction = "factionsSetBalanceChangedFaction";

    @Override
    public String factionsSetBalanceChangedFaction() {
        return this.factionsSetBalanceChangedFaction;
    }

    public String factionsSetBalanceChangedSender = "factionsSetBalanceChangedSender";

    @Override
    public String factionsSetBalanceChangedSender() {
        return this.factionsSetBalanceChangedSender;
    }

    public String factionsSetBalanceUsage = "factionsSetBalanceUsage";

    @Override
    public String factionsSetBalanceUsage() {
        return this.factionsSetBalanceUsage;
    }

    public String factionsSetDtrChangedFaction = "factionsSetDtrChangedFaction";

    @Override
    public String factionsSetDtrChangedFaction() {
        return this.factionsSetDtrChangedFaction;
    }

    public String factionsSetDtrChangedSender = "factionsSetDtrChangedSender";

    @Override
    public String factionsSetDtrChangedSender() {
        return this.factionsSetDtrChangedSender;
    }

    public String factionsSetDtrUsage = "factionsSetDtrUsage";

    @Override
    public String factionsSetDtrUsage() {
        return this.factionsSetDtrUsage;
    }

    public String factionsSetFreezeChangedFaction = "factionsSetFreezeChangedFaction";

    @Override
    public String factionsSetFreezeChangedFaction() {
        return this.factionsSetFreezeChangedFaction;
    }

    public String factionsSetFreezeChangedSender = "factionsSetFreezeChangedSender";

    @Override
    public String factionsSetFreezeChangedSender() {
        return this.factionsSetFreezeChangedSender;
    }

    public String factionsSetFreezeUsage = "factionsSetFreezeUsage";

    @Override
    public String factionsSetFreezeUsage() {
        return this.factionsSetFreezeUsage;
    }

    public String factionsSetHomeHomeSet = "factionsSetHomeHomeSet";

    @Override
    public String factionsSetHomeHomeSet() {
        return this.factionsSetHomeHomeSet;
    }

    public String factionsSetHomeNotInOwnClaim = "factionsSetHomeNotInOwnClaim";

    @Override
    public String factionsSetHomeNotInOwnClaim() {
        return this.factionsSetHomeNotInOwnClaim;
    }

    public String factionsSetKillsChangedFaction = "factionsSetKillsChangedFaction";

    @Override
    public String factionsSetKillsChangedFaction() {
        return this.factionsSetKillsChangedFaction;
    }

    public String factionsSetKillsChangedSender = "factionsSetKillsChangedSender";

    @Override
    public String factionsSetKillsChangedSender() {
        return this.factionsSetKillsChangedSender;
    }

    public String factionsSetKillsUsage = "factionsSetKillsUsage";

    @Override
    public String factionsSetKillsUsage() {
        return this.factionsSetKillsUsage;
    }

    public String factionsSetLivesChangedFaction = "factionsSetLivesChangedFaction";

    @Override
    public String factionsSetLivesChangedFaction() {
        return this.factionsSetLivesChangedFaction;
    }

    public String factionsSetLivesChangedSender = "factionsSetLivesChangedSender";

    @Override
    public String factionsSetLivesChangedSender() {
        return this.factionsSetLivesChangedSender;
    }

    public String factionsSetLivesUsage = "factionsSetLivesUsage";

    @Override
    public String factionsSetLivesUsage() {
        return this.factionsSetLivesUsage;
    }

    public String factionsSetPointsChangedFaction = "factionsSetPointsChangedFaction";

    @Override
    public String factionsSetPointsChangedFaction() {
        return this.factionsSetPointsChangedFaction;
    }

    public String factionsSetPointsChangedSender = "factionsSetPointsChangedSender";

    @Override
    public String factionsSetPointsChangedSender() {
        return this.factionsSetPointsChangedSender;
    }

    public String factionsSetPointsUsage = "factionsSetPointsUsage";

    @Override
    public String factionsSetPointsUsage() {
        return this.factionsSetPointsUsage;
    }

    public String factionsShowHoverText = "factionsShowHoverText";

    @Override
    public String factionsShowHoverText() {
        return this.factionsShowHoverText;
    }

    public String factionsStuckAlreadyTeleporting = "factionsStuckAlreadyTeleporting";

    @Override
    public String factionsStuckAlreadyTeleporting() {
        return this.factionsStuckAlreadyTeleporting;
    }

    public String factionsStuckInOwnClaim = "factionsStuckInOwnClaim";

    @Override
    public String factionsStuckInOwnClaim() {
        return this.factionsStuckInOwnClaim;
    }

    public String factionsStuckOnlyFromEnemyClaims = "factionsStuckOnlyFromEnemyClaims";

    @Override
    public String factionsStuckOnlyFromEnemyClaims() {
        return this.factionsStuckOnlyFromEnemyClaims;
    }

    public String factionsStuckOnlyInOverworld = "factionsStuckOnlyInOverworld";

    @Override
    public String factionsStuckOnlyInOverworld() {
        return this.factionsStuckOnlyInOverworld;
    }

    public String factionsStuckTaskStarted = "factionsStuckTaskStarted";

    @Override
    public String factionsStuckTaskStarted() {
        return this.factionsStuckTaskStarted;
    }

    public String factionsSystemCreated = "factionsSystemCreated";

    @Override
    public String factionsSystemCreated() {
        return this.factionsSystemCreated;
    }

    public String factionsSystemCreateUsage = "factionsSystemCreateUsage";

    @Override
    public String factionsSystemCreateUsage() {
        return this.factionsSystemCreateUsage;
    }

    public String factionsSystemListFactionFormat = "factionsSystemListFactionFormat";

    @Override
    public String factionsSystemListFactionFormat() {
        return this.factionsSystemListFactionFormat;
    }

    public String factionsSystemListFooter = "factionsSystemListFooter";

    @Override
    public String factionsSystemListFooter() {
        return this.factionsSystemListFooter;
    }

    public List<String> factionsSystemListHeader = new ArrayList<>();

    @Override
    public List<String> factionsSystemListHeader() {
        return this.factionsSystemListHeader;
    }

    public String factionsSystemRenamed = "factionsSystemRenamed";

    @Override
    public String factionsSystemRenamed() {
        return this.factionsSystemRenamed;
    }

    public String factionsSystemRenameCannotRenameThisType = "factionsSystemRenameCannotRenameThisType";

    @Override
    public String factionsSystemRenameCannotRenameThisType() {
        return this.factionsSystemRenameCannotRenameThisType;
    }

    public String factionsSystemRenameNotSystemFaction = "factionsSystemRenameNotSystemFaction";

    @Override
    public String factionsSystemRenameNotSystemFaction() {
        return this.factionsSystemRenameNotSystemFaction;
    }

    public String factionsSystemRenameSameName = "factionsSystemRenameSameName";

    @Override
    public String factionsSystemRenameSameName() {
        return this.factionsSystemRenameSameName;
    }

    public String factionsSystemRenameUsage = "factionsSystemRenameUsage";

    @Override
    public String factionsSystemRenameUsage() {
        return this.factionsSystemRenameUsage;
    }

    public String factionsThawChangedFaction = "factionsThawChangedFaction";

    @Override
    public String factionsThawChangedFaction() {
        return this.factionsThawChangedFaction;
    }

    public String factionsThawChangedSender = "factionsThawChangedSender";

    @Override
    public String factionsThawChangedSender() {
        return this.factionsThawChangedSender;
    }

    public String factionsThawUsage = "factionsThawUsage";

    @Override
    public String factionsThawUsage() {
        return this.factionsThawUsage;
    }

    public String factionsTpHereTeleportedFaction = "factionsTpHereTeleportedFaction";

    @Override
    public String factionsTpHereTeleportedFaction() {
        return this.factionsTpHereTeleportedFaction;
    }

    public String factionsTpHereTeleportedSender = "factionsTpHereTeleportedSender";

    @Override
    public String factionsTpHereTeleportedSender() {
        return this.factionsTpHereTeleportedSender;
    }

    public String factionsTpHereUsage = "factionsTpHereUsage";

    @Override
    public String factionsTpHereUsage() {
        return this.factionsTpHereUsage;
    }

    public String factionsUnallyNotAllies = "factionsUnallyNotAllies";

    @Override
    public String factionsUnallyNotAllies() {
        return this.factionsUnallyNotAllies;
    }

    public String factionsUnallyRemoved = "factionsUnallyRemoved";

    @Override
    public String factionsUnallyRemoved() {
        return this.factionsUnallyRemoved;
    }

    public String factionsUnallyUsage = "factionsUnallyUsage";

    @Override
    public String factionsUnallyUsage() {
        return this.factionsUnallyUsage;
    }

    public String factionsUnclaimed = "factionsUnclaimed";

    @Override
    public String factionsUnclaimed() {
        return this.factionsUnclaimed;
    }

    public String factionsUnclaimedAll = "factionsUnclaimedAll";

    @Override
    public String factionsUnclaimedAll() {
        return this.factionsUnclaimedAll;
    }

    public String factionsUnclaimAllHomeTeleportCancelled = "factionsUnclaimAllHomeTeleportCancelled";

    @Override
    public String factionsUnclaimAllHomeTeleportCancelled() {
        return this.factionsUnclaimAllHomeTeleportCancelled;
    }

    public String factionsUnclaimAllNoClaims = "factionsUnclaimAllNoClaims";

    @Override
    public String factionsUnclaimAllNoClaims() {
        return this.factionsUnclaimAllNoClaims;
    }

    public String factionsUnclaimHomeTeleportCancelled = "factionsUnclaimHomeTeleportCancelled";

    @Override
    public String factionsUnclaimHomeTeleportCancelled() {
        return this.factionsUnclaimHomeTeleportCancelled;
    }

    public String factionsUnclaimNotOwner = "factionsUnclaimNotOwner";

    @Override
    public String factionsUnclaimNotOwner() {
        return this.factionsUnclaimNotOwner;
    }

    public String factionsUnclaimNoClaims = "factionsUnclaimNoClaims";

    @Override
    public String factionsUnclaimNoClaims() {
        return this.factionsUnclaimNoClaims;
    }

    public String factionsUnfocusFactionDoesntExist = "factionsUnfocusFactionDoesntExist";

    @Override
    public String factionsUnfocusFactionDoesntExist() {
        return this.factionsUnfocusFactionDoesntExist;
    }

    public String factionsUnfocusNotFocusing = "factionsUnfocusNotFocusing";

    @Override
    public String factionsUnfocusNotFocusing() {
        return this.factionsUnfocusNotFocusing;
    }

    public String factionsUnfocusUnfocused = "factionsUnfocusUnfocused";

    @Override
    public String factionsUnfocusUnfocused() {
        return this.factionsUnfocusUnfocused;
    }

    public String factionsUninviteAll = "factionsUninviteAll";

    @Override
    public String factionsUninviteAll() {
        return this.factionsUninviteAll;
    }

    public String factionsUninviteNotInvited = "factionsUninviteNotInvited";

    @Override
    public String factionsUninviteNotInvited() {
        return this.factionsUninviteNotInvited;
    }

    public String factionsUninviteUninvited = "factionsUninviteUninvited";

    @Override
    public String factionsUninviteUninvited() {
        return this.factionsUninviteUninvited;
    }

    public String factionsUninviteUsage = "factionsUninviteUsage";

    @Override
    public String factionsUninviteUsage() {
        return this.factionsUninviteUsage;
    }

    public String factionsWithdrawNotEnoughMoney = "factionsWithdrawNotEnoughMoney";

    @Override
    public String factionsWithdrawNotEnoughMoney() {
        return this.factionsWithdrawNotEnoughMoney;
    }

    public String factionsWithdrawUsage = "factionsWithdrawUsage";

    @Override
    public String factionsWithdrawUsage() {
        return this.factionsWithdrawUsage;
    }

    public String factionsWithdrawWithdrawn = "factionsWithdrawWithdrawn";

    @Override
    public String factionsWithdrawWithdrawn() {
        return this.factionsWithdrawWithdrawn;
    }

    public String factionPrefix = "factionPrefix";

    @Override
    public String factionPrefix() {
        return this.factionPrefix;
    }

    public String leaderboardsCommandFooter = "leaderboardsCommandFooter";

    @Override
    public String leaderboardsCommandFooter() {
        return this.leaderboardsCommandFooter;
    }

    public String leaderboardsCommandHeader = "leaderboardsCommandHeader";

    @Override
    public String leaderboardsCommandHeader() {
        return this.leaderboardsCommandHeader;
    }

    public String leaderboardsFactionCommandUsage = "leaderboardsFactionCommandUsage";

    @Override
    public String leaderboardsFactionCommandUsage() {
        return this.leaderboardsFactionCommandUsage;
    }

    public String leaderboardsNoLeaderboards = "leaderboardsNoLeaderboards";

    @Override
    public String leaderboardsNoLeaderboards() {
        return this.leaderboardsNoLeaderboards;
    }

    public String leaderboardsTypeDoesntExist = "leaderboardsTypeDoesntExist";

    @Override
    public String leaderboardsTypeDoesntExist() {
        return this.leaderboardsTypeDoesntExist;
    }

    public String prefix = "prefix";

    @Override
    public String prefix() {
        return this.prefix;
    }
}
