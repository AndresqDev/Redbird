package me.qiooip.lazarus.modules.staff.support;

import me.qiooip.lazarus.modules.staff.api.VanishApi;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class FakeVanishApi implements VanishApi {

    public final Set<UUID> vanished = new HashSet<>();
    public final List<Player> toggled = new ArrayList<>();
    public final List<Player> hiddenStaffToggles = new ArrayList<>();
    public final List<Player> buildToggles = new ArrayList<>();

    public FakeVanishApi vanish(TestStaffPlayer player) {
        this.vanished.add(player.getUniqueId());
        return this;
    }

    @Override
    public void toggleVanish(Player player) {
        this.toggled.add(player);
    }

    @Override
    public boolean isVanished(Player player) {
        return this.vanished.contains(player.getUniqueId());
    }

    @Override
    public boolean isVanished(UUID uuid) {
        return this.vanished.contains(uuid);
    }

    @Override
    public List<UUID> getAllVanished() {
        return new ArrayList<>(this.vanished);
    }

    @Override
    public void toggleHideStaff(Player player) {
        this.hiddenStaffToggles.add(player);
    }

    @Override
    public void toggleVanishBuild(Player player) {
        this.buildToggles.add(player);
    }

    @Override
    public int vanishedAmount() {
        return this.vanished.size();
    }
}
