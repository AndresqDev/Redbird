package me.qiooip.lazarus.modules.profiles.bukkit;

import me.qiooip.lazarus.modules.profiles.api.ProfileEvents;
import me.qiooip.lazarus.modules.profiles.api.ProfileFactory;
import me.qiooip.lazarus.modules.profiles.api.ProfileLog;
import me.qiooip.lazarus.modules.profiles.api.ProfileMessages;
import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.modules.profiles.storage.ProfileLookup;
import me.qiooip.lazarus.modules.profiles.storage.ProfileLookupStatus;
import me.qiooip.lazarus.modules.profiles.storage.ProfileStore;
import me.qiooip.lazarus.userdata.Userdata;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent.Result;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class ProfilesService implements ProfilesApi {

    private final Map<UUID, Userdata> userdata;
    private final ProfileStore store;
    private final ProfileFactory factory;
    private final ProfileEvents events;
    private final ProfileMessages messages;
    private final ProfileLog log;
    private final Supplier<Collection<? extends Player>> onlinePlayers;
    private final Consumer<Runnable> asyncRunner;

    public ProfilesService(
        ProfileStore store,
        ProfileFactory factory,
        ProfileEvents events,
        ProfileMessages messages,
        ProfileLog log,
        Supplier<Collection<? extends Player>> onlinePlayers,
        Consumer<Runnable> asyncRunner
    ) {
        this.userdata = new ConcurrentHashMap<>();
        this.store = store;
        this.factory = factory;
        this.events = events;
        this.messages = messages;
        this.log = log;
        this.onlinePlayers = onlinePlayers;
        this.asyncRunner = asyncRunner;
    }

    public void loadOnlinePlayers() {
        for(OfflinePlayer player : this.onlinePlayers.get()) {
            this.loadForLogin(player.getUniqueId(), player.getName());
        }
    }

    public void loadForLogin(UUID uuid, String name) {
        if(this.userdata.containsKey(uuid)) return;

        ProfileLookup lookup = this.store.find(uuid);

        if(lookup.getStatus() == ProfileLookupStatus.MISSING) {
            this.userdata.put(uuid, this.factory.create(uuid, name));
            return;
        }

        if(lookup.getStatus() == ProfileLookupStatus.UNREADABLE) return;

        Userdata loaded = lookup.getUserdata();

        this.userdata.put(uuid, loaded);
        this.checkUsernameChange(loaded, name);
    }

    public void handleAsyncPlayerPreLogin(AsyncPlayerPreLoginEvent event) {
        this.loadForLogin(event.getUniqueId(), event.getName());

        if(this.getUserdata(event.getUniqueId()) == null) {
            event.disallow(Result.KICK_OTHER, this.messages.userdataFailedToLoad());
        }
    }

    public void handlePlayerQuit(UUID uuid) {
        Userdata data = this.getUserdata(uuid);
        data.getKitDelays().values().removeIf(delay -> delay != -1 && delay < System.currentTimeMillis());

        this.asyncRunner.accept(() -> this.saveUserdata(uuid, true));
    }

    public void disable() {
        this.userdata.keySet().forEach(uuid -> this.saveUserdata(uuid, false));
        this.userdata.clear();
    }

    @Override
    public Userdata getUserdata(Player player) {
        return this.getUserdata(player.getUniqueId());
    }

    @Override
    public Userdata getUserdata(UUID uuid) {
        return this.userdata.get(uuid);
    }

    @Override
    public Userdata getUserdata(OfflinePlayer player) {
        if(this.userdata.containsKey(player.getUniqueId())) return this.getUserdata(player.getUniqueId());

        ProfileLookup lookup = this.store.find(player.getUniqueId());
        if(lookup.getStatus() != ProfileLookupStatus.READ) return null;

        Userdata loaded = lookup.getUserdata();
        this.userdata.put(player.getUniqueId(), loaded);

        return loaded;
    }

    @Override
    public void saveUserdata(UUID uuid, boolean remove) {
        Userdata userdata = this.getUserdata(uuid);
        if(userdata == null) return;

        this.store.save(uuid, userdata);
        if(remove) this.userdata.remove(uuid);
    }

    @Override
    public void saveUserdata(Userdata userdata) {
        if(userdata == null) return;

        this.store.save(userdata.getUuid(), userdata);
    }

    @Override
    public void deleteAllUserdata() {
        int deleted = this.userdata.size();

        this.store.deleteAll();
        this.userdata.clear();

        for(OfflinePlayer player : this.onlinePlayers.get()) {
            UUID uuid = player.getUniqueId();
            this.userdata.put(uuid, this.factory.create(uuid, player.getName()));
        }

        this.log.userdataDeleted(deleted);
    }

    private void checkUsernameChange(Userdata userdata, String name) {
        if(userdata.getName().equals(name)) return;

        userdata.setName(name);
        this.events.fireUsernameChange(userdata, name);
    }
}
