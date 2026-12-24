package me.qiooip.lazarus.modules.staff.support;

import me.qiooip.lazarus.modules.staff.api.StaffCapzones;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeStaffCapzones implements StaffCapzones {

    public final List<CapzoneToggle> toggles = new ArrayList<>();

    @Override
    public void togglePlayerCapzone(Player player, boolean join) {
        this.toggles.add(new CapzoneToggle(player, join));
    }

    public static final class CapzoneToggle {

        public final Player player;
        public final boolean join;

        private CapzoneToggle(Player player, boolean join) {
            this.player = player;
            this.join = join;
        }
    }
}
