package me.qiooip.lazarus.modules.topcommands.support;

import me.qiooip.lazarus.modules.topcommands.api.TopCommandsVanish;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class FakeTopCommandsVanish implements TopCommandsVanish {

    public final Set<UUID> vanished = new HashSet<>();
    public final List<UUID> checked = new ArrayList<>();
    public int vanishedAmount;
    public int vanishCalls;
    public int isVanishedCalls;
    public int vanishedAmountCalls;

    @Override
    public Vanish vanish() {
        this.vanishCalls++;
        return new Vanish() {
            @Override
            public boolean isVanished(Player player) {
                FakeTopCommandsVanish.this.isVanishedCalls++;
                FakeTopCommandsVanish.this.checked.add(player.getUniqueId());
                return FakeTopCommandsVanish.this.vanished.contains(player.getUniqueId());
            }

            @Override
            public int vanishedAmount() {
                FakeTopCommandsVanish.this.vanishedAmountCalls++;
                return FakeTopCommandsVanish.this.vanishedAmount;
            }
        };
    }
}
