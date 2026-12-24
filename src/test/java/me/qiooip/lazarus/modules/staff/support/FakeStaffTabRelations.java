package me.qiooip.lazarus.modules.staff.support;

import me.qiooip.lazarus.modules.staff.api.StaffTabRelations;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeStaffTabRelations implements StaffTabRelations {

    public final List<Player> updated = new ArrayList<>();

    @Override
    public void updateTabRelations(Player player) {
        this.updated.add(player);
    }
}
