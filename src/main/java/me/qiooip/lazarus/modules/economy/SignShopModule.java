package me.qiooip.lazarus.modules.economy;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.economy.api.EconomyApi;
import me.qiooip.lazarus.modules.economy.api.SignShopMessages;
import me.qiooip.lazarus.modules.economy.api.SignShopScheduler;
import me.qiooip.lazarus.modules.economy.api.SignShopSettings;
import me.qiooip.lazarus.modules.economy.bukkit.SignShopItems;
import me.qiooip.lazarus.modules.economy.bukkit.SignShopListener;
import me.qiooip.lazarus.modules.economy.bukkit.SignShopService;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;

import java.util.Objects;

public final class SignShopModule implements Module {

    private final SignShopService service;
    private final SignShopListener listener;
    private final ListenerRegistrar listenerRegistrar;

    private boolean listenerRegistered;

    public SignShopModule(
        EconomyApi economy,
        SignShopSettings settings,
        SignShopMessages messages,
        SignShopItems items,
        SignShopScheduler scheduler,
        ListenerRegistrar listenerRegistrar
    ) {
        this.service = new SignShopService(economy, settings, messages, items, scheduler);
        this.listener = new SignShopListener(this.service);
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
    }

    @Override
    public String name() {
        return "sign-shop";
    }

    @Override
    public void start() {
        this.service.start();
        this.listenerRegistrar.register(this.listener);
        this.listenerRegistered = true;
    }

    @Override
    public void stop() {
        try {
            this.service.stop();
        } finally {
            if(this.listenerRegistered) {
                this.listenerRegistrar.unregister(this.listener);
                this.listenerRegistered = false;
            }
        }
    }
}
