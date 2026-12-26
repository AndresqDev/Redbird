package me.qiooip.lazarus.modules.display.support;

import me.qiooip.lazarus.modules.display.api.DisplayStaff;
import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.Set;

public final class FakeDisplayStaff implements DisplayStaff {

    public final Set<Player> staffMode = new HashSet<>();
    public final Set<Player> vanished = new HashSet<>();
    public final Set<Player> staffChat = new HashSet<>();
    public int vanishedAmount;

    @Override
    public boolean isInStaffMode(Player player) {
        return this.staffMode.contains(player);
    }

    @Override
    public boolean isVanished(Player player) {
        return this.vanished.contains(player);
    }

    @Override
    public boolean isStaffChatEnabled(Player player) {
        return this.staffChat.contains(player);
    }

    @Override
    public int vanishedAmount() {
        return this.vanishedAmount;
    }
}
