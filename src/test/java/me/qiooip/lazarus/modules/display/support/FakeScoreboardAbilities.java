package me.qiooip.lazarus.modules.display.support;

import me.qiooip.lazarus.modules.display.api.ScoreboardAbilities;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class FakeScoreboardAbilities implements ScoreboardAbilities {

    public boolean active;
    public String timeLeft = "10s";
    public Map<String, String> abilities;
    public final List<String> events = new ArrayList<>();

    @Override
    public boolean isGlobalCooldownActive(Player player) {
        this.events.add("globalActive");
        return this.active;
    }

    @Override
    public String globalCooldownTimeLeft(Player player) {
        this.events.add("globalTime");
        return this.timeLeft;
    }

    @Override
    public Map<String, String> activeAbilities(Player player) {
        this.events.add("abilities");
        return this.abilities;
    }
}
