package me.qiooip.lazarus.modules.deathban.support;

import me.qiooip.lazarus.modules.deathban.api.DeathbanLives;
import org.bukkit.OfflinePlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class FakeDeathbanLives implements DeathbanLives {

    private final Map<UUID, Integer> lives = new HashMap<>();

    public FakeDeathbanLives set(UUID uuid, int amount) {
        this.lives.put(uuid, amount);
        return this;
    }

    public int stored(UUID uuid) {
        return this.lives.getOrDefault(uuid, 0);
    }

    @Override
    public int getLives(OfflinePlayer player) {
        return this.getLives(player.getUniqueId());
    }

    @Override
    public int getLives(UUID uuid) {
        return this.lives.getOrDefault(uuid, 0);
    }

    @Override
    public void addLives(OfflinePlayer player, int amount) {
        this.lives.put(player.getUniqueId(), this.getLives(player.getUniqueId()) + amount);
    }

    @Override
    public void setLives(OfflinePlayer player, int amount) {
        this.lives.put(player.getUniqueId(), amount);
    }

    @Override
    public void subtractLives(OfflinePlayer player, int amount) {
        this.lives.put(player.getUniqueId(), this.getLives(player.getUniqueId()) - amount);
    }

    @Override
    public void subtractLives(UUID uuid, int amount) {
        this.lives.put(uuid, this.getLives(uuid) - amount);
    }
}
