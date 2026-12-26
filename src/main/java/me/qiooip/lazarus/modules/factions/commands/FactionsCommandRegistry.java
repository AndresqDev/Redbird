package me.qiooip.lazarus.modules.factions.commands;

import me.qiooip.lazarus.modules.factions.commands.command.ChatPlayerCommands;
import me.qiooip.lazarus.modules.factions.commands.command.ClaimAdminCommands;
import me.qiooip.lazarus.modules.factions.commands.command.ClaimPlayerCommands;
import me.qiooip.lazarus.modules.factions.commands.command.DtrAdminCommands;
import me.qiooip.lazarus.modules.factions.commands.command.EconomyPlayerCommands;
import me.qiooip.lazarus.modules.factions.commands.command.FocusPlayerCommands;
import me.qiooip.lazarus.modules.factions.commands.command.ForceAdminCommands;
import me.qiooip.lazarus.modules.factions.commands.command.HomePlayerCommands;
import me.qiooip.lazarus.modules.factions.commands.command.InfoPlayerCommands;
import me.qiooip.lazarus.modules.factions.commands.command.LivesPlayerCommands;
import me.qiooip.lazarus.modules.factions.commands.command.MembershipCommands;
import me.qiooip.lazarus.modules.factions.commands.command.RallyPlayerCommands;
import me.qiooip.lazarus.modules.factions.commands.command.RelationCommands;
import me.qiooip.lazarus.modules.factions.commands.command.SettingsPlayerCommands;
import me.qiooip.lazarus.modules.factions.commands.command.StatsAdminCommands;
import me.qiooip.lazarus.modules.factions.commands.command.SystemAdminCommands;
import me.qiooip.lazarus.modules.factions.commands.command.UtilityAdminCommands;

import java.util.Arrays;
import java.util.List;

final class FactionsCommandRegistry {

    private FactionsCommandRegistry() {
    }

    static List<FactionSubCommand> createCommands(FactionsCommandContext context) {
        return Arrays.asList(
            new SystemAdminCommands.AbilitiesCommand(context),
            new DtrAdminCommands.AddDtrCommand(context),
            new UtilityAdminCommands.ChatSpyCommand(context),
            new ClaimAdminCommands.ClaimForCommand(context),
            new ClaimAdminCommands.ClearClaimsCommand(context),
            new SystemAdminCommands.ColorCommand(context),
            new SystemAdminCommands.DeathbanCommand(context),
            new SystemAdminCommands.EnderpearlsCommand(context),
            new ForceAdminCommands.ForceDemoteCommand(context),
            new ForceAdminCommands.ForceJoinCommand(context),
            new ForceAdminCommands.ForceKickCommand(context),
            new ForceAdminCommands.ForceLeaderCommand(context),
            new ForceAdminCommands.ForcePromoteCommand(context),
            new ForceAdminCommands.ForceRenameCommand(context),
            new ClaimAdminCommands.RemoveClaimCommand(context),
            new SystemAdminCommands.RemoveCommand(context),
            new DtrAdminCommands.RemoveDtrCommand(context),
            new SystemAdminCommands.SafezoneCommand(context),
            new UtilityAdminCommands.SaveCommand(context),
            new StatsAdminCommands.SetBalanceCommand(context),
            new DtrAdminCommands.SetDtrCommand(context),
            new DtrAdminCommands.SetFreezeCommand(context),
            new StatsAdminCommands.SetKillsCommand(context),
            new StatsAdminCommands.SetLivesCommand(context),
            new StatsAdminCommands.SetPointsCommand(context),
            new SystemAdminCommands.SystemCreateCommand(context),
            new SystemAdminCommands.SystemListCommand(context),
            new SystemAdminCommands.SystemRenameCommand(context),
            new DtrAdminCommands.ThawCommand(context),
            new UtilityAdminCommands.TpHereCommand(context),
            new RelationCommands.AllyCommand(context),
            new ChatPlayerCommands.AnnouncementCommand(context),
            new SettingsPlayerCommands.AutoReviveCommand(context),
            new EconomyPlayerCommands.BalanceCommand(context),
            new ChatPlayerCommands.ChatCommand(context),
            new ClaimPlayerCommands.ClaimChunkCommand(context),
            new ClaimPlayerCommands.ClaimCommand(context),
            new MembershipCommands.CreateCommand(context),
            new MembershipCommands.DemoteCommand(context),
            new EconomyPlayerCommands.DepositCommand(context),
            new MembershipCommands.DisbandCommand(context),
            new FocusPlayerCommands.FocusCommand(context),
            new SettingsPlayerCommands.FriendlyFireCommand(context),
            new InfoPlayerCommands.HelpCommand(context),
            new HomePlayerCommands.HomeCommand(context),
            new MembershipCommands.InviteCommand(context),
            new MembershipCommands.JoinCommand(context),
            new MembershipCommands.KickCommand(context),
            new MembershipCommands.LeaderCommand(context),
            new MembershipCommands.LeaveCommand(context),
            new InfoPlayerCommands.ListCommand(context),
            new LivesPlayerCommands.LivesCommand(context),
            new LivesPlayerCommands.LivesDepositCommand(context),
            new LivesPlayerCommands.LivesReviveCommand(context),
            new LivesPlayerCommands.LivesWithdrawCommand(context),
            new ClaimPlayerCommands.MapCommand(context),
            new SettingsPlayerCommands.OpenCommand(context),
            new MembershipCommands.PromoteCommand(context),
            new RallyPlayerCommands.RallyCommand(context),
            new RallyPlayerCommands.RemoveRallyCommand(context),
            new MembershipCommands.RenameCommand(context),
            new HomePlayerCommands.SetHomeCommand(context),
            new InfoPlayerCommands.ShowCommand(context),
            new HomePlayerCommands.StuckCommand(context),
            new InfoPlayerCommands.TopCommand(context),
            new RelationCommands.UnallyCommand(context),
            new ClaimPlayerCommands.UnclaimAllCommand(context),
            new ClaimPlayerCommands.UnclaimCommand(context),
            new FocusPlayerCommands.UnfocusCommand(context),
            new MembershipCommands.UninviteCommand(context),
            new EconomyPlayerCommands.WithdrawCommand(context)
        );
    }
}
