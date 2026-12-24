package me.qiooip.lazarus.modules.staff.support;

import me.qiooip.lazarus.modules.staff.api.StaffEvents;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeStaffEvents implements StaffEvents {

    public final List<Toggle> toggles = new ArrayList<>();

    @Override
    public void toggleStaffMode(Player player, boolean enable) {
        this.toggles.add(new Toggle(player, enable));
    }

    public static final class Toggle {

        public final Player player;
        public final boolean enable;

        private Toggle(Player player, boolean enable) {
            this.player = player;
            this.enable = enable;
        }
    }
}
