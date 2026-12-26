package me.qiooip.lazarus.modules.staffcommands.bukkit.command;

import me.qiooip.lazarus.modules.staffcommands.api.StaffMessages;
import me.qiooip.lazarus.modules.staffcommands.api.StaffScoreboards;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Objects;

public final class StaffScoreboardCommandHandler extends StaffCommand {

    private final StaffScoreboards scoreboards;

    public StaffScoreboardCommandHandler(StaffMessages messages, StaffScoreboards scoreboards) {
        super(messages, "lazarus.staffscoreboard", true);
        this.scoreboards = Objects.requireNonNull(scoreboards, "scoreboards");
    }

    @Override
    protected void executeCommand(CommandSender sender, String[] args) {
        Player player = (Player) sender;
        this.scoreboards.toggleStaffScoreboard(player);
    }
}
