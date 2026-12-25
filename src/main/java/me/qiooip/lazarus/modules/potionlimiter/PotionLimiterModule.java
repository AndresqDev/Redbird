package me.qiooip.lazarus.modules.potionlimiter;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.potionlimiter.api.PotionLimiterApi;
import me.qiooip.lazarus.modules.potionlimiter.api.PotionLimiterMessages;
import me.qiooip.lazarus.modules.potionlimiter.api.PotionLimiterPotions;
import me.qiooip.lazarus.modules.potionlimiter.api.PotionLimiterScheduler;
import me.qiooip.lazarus.modules.potionlimiter.api.PotionLimits;
import me.qiooip.lazarus.modules.potionlimiter.bukkit.PotionLimiterService;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.potion.Potion;
import org.bukkit.potion.PotionEffect;

public final class PotionLimiterModule implements Module, PotionLimiterApi {

    private final PotionLimiterService service;

    public PotionLimiterModule(
        PotionLimits limits,
        PotionLimiterMessages messages,
        PotionLimiterPotions potions,
        PotionLimiterScheduler scheduler,
        ListenerRegistrar listenerRegistrar
    ) {
        this.service = new PotionLimiterService(limits, messages, potions, scheduler,
            listenerRegistrar);
    }

    @Override
    public String name() {
        return "potionlimiter";
    }

    @Override
    public void start() {
        this.service.start();
    }

    @Override
    public void stop() {
        this.service.stop();
    }

    @Override
    public boolean shouldNotCancelEffect(Potion potion) {
        return this.service.shouldNotCancelEffect(potion);
    }

    @Override
    public boolean shouldNotCancelEffect(PotionEffect effect) {
        return this.service.shouldNotCancelEffect(effect);
    }
}
