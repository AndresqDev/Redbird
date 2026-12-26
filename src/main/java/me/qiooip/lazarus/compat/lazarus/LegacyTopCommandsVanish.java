package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.staff.api.VanishApi;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsVanish;
import org.bukkit.entity.Player;

public final class LegacyTopCommandsVanish implements TopCommandsVanish {

    @Override
    public Vanish vanish() {
        VanishApi manager = Lazarus.getInstance().getVanishManager();
        return new Vanish() {
            @Override
            public boolean isVanished(Player player) {
                return manager.isVanished(player);
            }

            @Override
            public int vanishedAmount() {
                return manager.vanishedAmount();
            }
        };
    }
}
