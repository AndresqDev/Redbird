package me.qiooip.lazarus.lunarclient.cooldown;

import me.qiooip.lazarus.modules.lunarclient.bukkit.LunarCooldownService;

import java.util.Objects;

public class CooldownManager {

    private final LunarCooldownService service;

    public CooldownManager(LunarCooldownService service) {
        this.service = Objects.requireNonNull(service, "service");
    }

    public void disable() {
        this.service.disable();
    }
}
