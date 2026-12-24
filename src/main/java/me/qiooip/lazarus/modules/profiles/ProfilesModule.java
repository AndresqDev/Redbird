package me.qiooip.lazarus.modules.profiles;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.profiles.api.ProfileEvents;
import me.qiooip.lazarus.modules.profiles.api.ProfileFactory;
import me.qiooip.lazarus.modules.profiles.api.ProfileLog;
import me.qiooip.lazarus.modules.profiles.api.ProfileMessages;
import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.modules.profiles.bukkit.ProfilesListener;
import me.qiooip.lazarus.modules.profiles.bukkit.ProfilesService;
import me.qiooip.lazarus.modules.profiles.storage.ProfileStore;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import me.qiooip.lazarus.userdata.Userdata;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class ProfilesModule implements Module, ProfilesApi {

    private final ProfilesService service;
    private final ProfilesListener listener;
    private final ListenerRegistrar listenerRegistrar;

    private boolean listenerRegistered;

    public ProfilesModule(
        ProfileStore store,
        ProfileFactory factory,
        ProfileEvents events,
        ProfileMessages messages,
        ProfileLog log,
        Supplier<Collection<? extends Player>> onlinePlayers,
        Consumer<Runnable> asyncRunner,
        ListenerRegistrar listenerRegistrar
    ) {
        this.service = new ProfilesService(store, factory, events, messages, log, onlinePlayers, asyncRunner);
        this.listener = new ProfilesListener(this.service);
        this.listenerRegistrar = listenerRegistrar;
    }

    @Override
    public String name() {
        return "profiles";
    }

    @Override
    public void start() {
        this.service.loadOnlinePlayers();
        this.listenerRegistrar.register(this.listener);
        this.listenerRegistered = true;
    }

    @Override
    public void stop() {
        try {
            this.service.disable();
        } finally {
            if(this.listenerRegistered) {
                this.listenerRegistrar.unregister(this.listener);
                this.listenerRegistered = false;
            }
        }
    }

    @Override
    public Userdata getUserdata(Player player) {
        return this.service.getUserdata(player);
    }

    @Override
    public Userdata getUserdata(UUID uuid) {
        return this.service.getUserdata(uuid);
    }

    @Override
    public Userdata getUserdata(OfflinePlayer player) {
        return this.service.getUserdata(player);
    }

    @Override
    public void saveUserdata(UUID uuid, boolean remove) {
        this.service.saveUserdata(uuid, remove);
    }

    @Override
    public void saveUserdata(Userdata userdata) {
        this.service.saveUserdata(userdata);
    }

    @Override
    public void deleteAllUserdata() {
        this.service.deleteAllUserdata();
    }
}
