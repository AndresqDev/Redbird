package me.qiooip.lazarus.modules.economy.support;

import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.userdata.Userdata;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class FakeProfilesApi implements ProfilesApi {

    private final Map<UUID, Userdata> users = new HashMap<>();
    private final List<String> lookups = new ArrayList<>();

    public void put(UUID uuid, Userdata userdata) {
        this.users.put(uuid, userdata);
    }

    public Userdata get(UUID uuid) {
        return this.users.get(uuid);
    }

    public List<String> lookups() {
        return this.lookups;
    }

    @Override
    public Userdata getUserdata(Player player) {
        return this.getUserdata((OfflinePlayer) player);
    }

    @Override
    public Userdata getUserdata(UUID uuid) {
        return this.users.get(uuid);
    }

    @Override
    public Userdata getUserdata(OfflinePlayer player) {
        this.lookups.add(player.getName());
        return this.users.get(player.getUniqueId());
    }

    @Override
    public void saveUserdata(UUID uuid, boolean remove) {
        throw new UnsupportedOperationException("saveUserdata");
    }

    @Override
    public void saveUserdata(Userdata userdata) {
        throw new UnsupportedOperationException("saveUserdata");
    }

    @Override
    public void deleteAllUserdata() {
        throw new UnsupportedOperationException("deleteAllUserdata");
    }
}
