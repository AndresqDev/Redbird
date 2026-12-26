package me.qiooip.lazarus.modules.staffcommands.support;

import me.qiooip.lazarus.modules.staffcommands.api.StaffScoreboards;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeStaffScoreboards implements StaffScoreboards {

    public final List<String> toggled = new ArrayList<>();

    @Override
    public void toggleStaffScoreboard(Player player) {
        this.toggled.add(player.getName());
    }
}
