package me.qiooip.lazarus.modules.enchantlimiter;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.enchantlimiter.api.EnchantLimiterItems;
import me.qiooip.lazarus.modules.enchantlimiter.api.EnchantLimiterMessages;
import me.qiooip.lazarus.modules.enchantlimiter.api.EnchantLimiterRules;
import me.qiooip.lazarus.modules.enchantlimiter.api.EnchantLimiterSettings;
import me.qiooip.lazarus.modules.enchantlimiter.bukkit.EnchantLimiterService;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;

public final class EnchantLimiterModule implements Module {

    private final EnchantLimiterService service;

    public EnchantLimiterModule(
        EnchantLimiterRules rules,
        EnchantLimiterSettings settings,
        EnchantLimiterMessages messages,
        EnchantLimiterItems items,
        ListenerRegistrar listenerRegistrar
    ) {
        this.service = new EnchantLimiterService(rules, settings, messages, items,
            listenerRegistrar);
    }

    @Override
    public String name() {
        return "enchantlimiter";
    }

    @Override
    public void start() {
        this.service.start();
    }

    @Override
    public void stop() {
        this.service.stop();
    }
}
