package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.deathban.api.DeathbanLives;
import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import org.bukkit.OfflinePlayer;

import java.util.UUID;

public final class LegacyDeathbanLives implements DeathbanLives {

    private final ProfilesApi profiles;

    public LegacyDeathbanLives(ProfilesApi profiles) {
        this.profiles = profiles;
    }

    @Override
    public int getLives(OfflinePlayer player) {
        return this.profiles.getUserdata(player).getLives();
    }

    @Override
    public int getLives(UUID uuid) {
        return this.profiles.getUserdata(uuid).getLives();
    }

    @Override
    public void addLives(OfflinePlayer player, int amount) {
        this.profiles.getUserdata(player).addLives(amount);
    }

    @Override
    public void setLives(OfflinePlayer player, int amount) {
        this.profiles.getUserdata(player).setLives(amount);
    }

    @Override
    public void subtractLives(OfflinePlayer player, int amount) {
        this.profiles.getUserdata(player).subtractLives(amount);
    }

    @Override
    public void subtractLives(UUID uuid, int amount) {
        this.profiles.getUserdata(uuid).subtractLives(amount);
    }
}
