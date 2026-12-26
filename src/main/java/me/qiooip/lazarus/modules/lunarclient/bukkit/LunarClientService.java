package me.qiooip.lazarus.modules.lunarclient.bukkit;

import me.qiooip.lazarus.modules.lunarclient.api.LunarClientEvents;
import me.qiooip.lazarus.modules.lunarclient.api.LunarModSettings;
import me.qiooip.lazarus.modules.lunarclient.api.LunarPackets;
import me.qiooip.lazarus.modules.lunarclient.api.LunarPresence;
import me.qiooip.lazarus.modules.lunarclient.api.LunarServerRule;
import me.qiooip.lazarus.modules.lunarclient.api.LunarServerRuleEntry;
import me.qiooip.lazarus.modules.lunarclient.api.LunarSettings;
import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public final class LunarClientService implements LunarClientEvents, LunarPresence {

    private final LunarSettings settings;
    private final LunarPackets packets;
    private final Set<UUID> players;
    private final Set<ServerRulePacket> serverRules;
    private LunarModSettings modSettings;

    public LunarClientService(LunarSettings settings, LunarPackets packets) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.packets = Objects.requireNonNull(packets, "packets");
        this.players = new HashSet<>();
        this.serverRules = new LinkedHashSet<>();
    }

    public void initialize() {
        this.setupServerRules();
        this.modSettings = new LunarModSettings(this.settings.forceDisabledMods());
    }

    private void setupServerRules() {
        for(LunarServerRuleEntry entry : this.settings.serverRules()) {
            LunarServerRule rule;

            try {
                rule = LunarServerRule.valueOf(entry.getKey());
            } catch(IllegalArgumentException error) {
                continue;
            }

            if(entry.isString()) {
                this.serverRules.add(new ServerRulePacket(rule, entry.getStringValue()));
            } else {
                this.serverRules.add(new ServerRulePacket(rule, entry.getBooleanValue()));
            }
        }
    }

    @Override
    public boolean isOnLunarClient(UUID uuid) {
        return this.players.contains(uuid);
    }

    public boolean isOnLunarClient(Player player) {
        return this.isOnLunarClient(player.getUniqueId());
    }

    @Override
    public Set<UUID> getPlayers() {
        return this.players;
    }

    @Override
    public void onPlayerRegister(Player player) {
        this.players.add(player.getUniqueId());
        this.sendRules(player);

        if(!this.settings.forceDisabledMods().isEmpty()) {
            this.packets.sendModSettings(player, this.modSettings);
        }
    }

    @Override
    public void onPlayerUnregister(Player player) {
        this.players.remove(player.getUniqueId());
    }

    @Override
    public void onStaffModeToggle(Player player, boolean enable) {
        if(!this.settings.staffModulesEnabled()) return;

        if(enable) {
            this.packets.giveAllStaffModules(player);
        } else {
            this.packets.disableAllStaffModules(player);
        }
    }

    private void sendRules(Player player) {
        for(ServerRulePacket packet : this.serverRules) {
            if(packet.isString()) {
                this.packets.sendServerRule(player, packet.getRule(), packet.getStringValue());
            } else {
                this.packets.sendServerRule(player, packet.getRule(), packet.getBooleanValue());
            }
        }
    }

    public void disable() {
        this.players.clear();
    }

    public LunarModSettings getModSettings() {
        return this.modSettings;
    }

    public Set<ServerRulePacket> getServerRules() {
        return this.serverRules;
    }

    public static final class ServerRulePacket {

        private final LunarServerRule rule;
        private final boolean string;
        private final String stringValue;
        private final boolean booleanValue;

        private ServerRulePacket(LunarServerRule rule, String stringValue) {
            this.rule = rule;
            this.string = true;
            this.stringValue = stringValue;
            this.booleanValue = false;
        }

        private ServerRulePacket(LunarServerRule rule, boolean booleanValue) {
            this.rule = rule;
            this.string = false;
            this.stringValue = null;
            this.booleanValue = booleanValue;
        }

        public LunarServerRule getRule() {
            return this.rule;
        }

        public boolean isString() {
            return this.string;
        }

        public String getStringValue() {
            return this.stringValue;
        }

        public boolean getBooleanValue() {
            return this.booleanValue;
        }
    }
}
