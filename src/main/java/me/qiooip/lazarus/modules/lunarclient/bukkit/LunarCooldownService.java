package me.qiooip.lazarus.modules.lunarclient.bukkit;

import me.qiooip.lazarus.modules.lunarclient.api.LunarCooldownSetting;
import me.qiooip.lazarus.modules.lunarclient.api.LunarCooldownType;
import me.qiooip.lazarus.modules.lunarclient.api.LunarCooldowns;
import me.qiooip.lazarus.modules.lunarclient.api.LunarItems;
import me.qiooip.lazarus.modules.lunarclient.api.LunarPackets;
import me.qiooip.lazarus.modules.lunarclient.api.LunarPlayers;
import me.qiooip.lazarus.modules.lunarclient.api.LunarPresence;
import me.qiooip.lazarus.modules.lunarclient.api.LunarSettings;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class LunarCooldownService implements LunarCooldowns {

    private final LunarSettings settings;
    private final LunarItems items;
    private final LunarPlayers players;
    private final LunarPackets packets;
    private final LunarPresence presence;
    private final Map<LunarCooldownType, CooldownDefinition> cooldowns;

    public LunarCooldownService(
        LunarSettings settings,
        LunarItems items,
        LunarPlayers players,
        LunarPackets packets,
        LunarPresence presence
    ) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.items = Objects.requireNonNull(items, "items");
        this.players = Objects.requireNonNull(players, "players");
        this.packets = Objects.requireNonNull(packets, "packets");
        this.presence = Objects.requireNonNull(presence, "presence");
        this.cooldowns = new HashMap<>();
        this.setupCooldowns();
    }

    private void setupCooldowns() {
        for(LunarCooldownSetting setting : this.settings.cooldowns()) {
            Material material = this.items.parseMaterial(setting.getMaterialId());
            if(material == null) continue;

            LunarCooldownType type = LunarCooldownType.valueOf(setting.getKey());
            this.cooldowns.put(type, new CooldownDefinition(setting.getName(), material));
        }
    }

    private void addCooldown(UUID uuid, LunarCooldownType type, int duration) {
        if(!this.presence.isOnLunarClient(uuid)) return;

        CooldownDefinition cooldown = this.cooldowns.get(type);
        if(cooldown == null) return;

        Player player = this.players.getPlayer(uuid);
        if(player != null) this.packets.sendCooldown(player, cooldown.name, duration, cooldown.material);
    }

    private void removeCooldown(UUID uuid, LunarCooldownType type) {
        if(!this.presence.isOnLunarClient(uuid)) return;

        CooldownDefinition cooldown = this.cooldowns.get(type);
        if(cooldown == null) return;

        Player player = this.players.getPlayer(uuid);
        if(player != null) this.packets.clearCooldown(player, cooldown.name, cooldown.material);
    }

    @Override
    public void onTimerActivate(UUID uuid, int delay, LunarCooldownType type) {
        if(type == null) return;
        this.addCooldown(uuid, type, delay);
    }

    @Override
    public void onTimerCancel(UUID uuid, LunarCooldownType type) {
        if(type == null) return;
        this.removeCooldown(uuid, type);
    }

    @Override
    public void onTimerExpire(UUID uuid, LunarCooldownType type) {
        if(type == null) return;
        this.removeCooldown(uuid, type);
    }

    public void disable() {
        this.cooldowns.clear();
    }

    private static final class CooldownDefinition {

        private final String name;
        private final Material material;

        private CooldownDefinition(String name, Material material) {
            this.name = name;
            this.material = material;
        }
    }
}
