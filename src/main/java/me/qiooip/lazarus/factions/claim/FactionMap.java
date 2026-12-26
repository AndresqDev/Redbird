package me.qiooip.lazarus.factions.claim;

import me.qiooip.lazarus.modules.factions.api.FactionMapApi;
import org.bukkit.entity.Player;

public class FactionMap {

    private final FactionMapApi api;

    FactionMap(FactionMapApi api) {
        this.api = api;
    }

    public void disable() {
        this.api.disable();
    }

    public void removeFromMapUsers(Player player) {
        this.api.removeFromMapUsers(player);
    }

    public void showFactionMap(Player player) {
        this.api.showFactionMap(player);
    }
}
