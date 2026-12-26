package me.qiooip.lazarus.compat.lazarus;

import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.cooldown.LCCooldown;
import com.lunarclient.bukkitapi.nethandler.LCPacket;
import com.lunarclient.bukkitapi.nethandler.client.LCPacketModSettings;
import com.lunarclient.bukkitapi.nethandler.client.LCPacketServerRule;
import com.lunarclient.bukkitapi.nethandler.client.LCPacketTeammates;
import com.lunarclient.bukkitapi.nethandler.client.obj.ModSettings;
import com.lunarclient.bukkitapi.nethandler.client.obj.ServerRule;
import com.lunarclient.bukkitapi.object.LCWaypoint;
import me.qiooip.lazarus.modules.lunarclient.api.LunarModOption;
import me.qiooip.lazarus.modules.lunarclient.api.LunarModSettings;
import me.qiooip.lazarus.modules.lunarclient.api.LunarPackets;
import me.qiooip.lazarus.modules.lunarclient.api.LunarServerRule;
import me.qiooip.lazarus.modules.lunarclient.api.LunarWaypoint;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public final class LegacyLunarPackets implements LunarPackets {

    @Override
    public void sendServerRule(Player player, LunarServerRule rule, String value) {
        LunarClientAPI.getInstance().sendPacket(player, createServerRulePacket(rule, value));
    }

    @Override
    public void sendServerRule(Player player, LunarServerRule rule, boolean value) {
        LunarClientAPI.getInstance().sendPacket(player, createServerRulePacket(rule, value));
    }

    @Override
    public void sendModSettings(Player player, LunarModSettings settings) {
        LunarClientAPI.getInstance().sendPacket(player, createModSettingsPacket(settings));
    }

    @Override
    public void giveAllStaffModules(Player player) {
        LunarClientAPI.getInstance().giveAllStaffModules(player);
    }

    @Override
    public void disableAllStaffModules(Player player) {
        LunarClientAPI.getInstance().disableAllStaffModules(player);
    }

    @Override
    public void sendWaypoint(Player player, LunarWaypoint waypoint) {
        LunarClientAPI.getInstance().sendWaypoint(player, toLcWaypoint(waypoint));
    }

    @Override
    public void removeWaypoint(Player player, LunarWaypoint waypoint) {
        LunarClientAPI.getInstance().removeWaypoint(player, toLcWaypoint(waypoint));
    }

    @Override
    public void sendCooldown(Player player, String name, int durationSeconds, Material material) {
        createCooldown(name, durationSeconds, material).send(player);
    }

    @Override
    public void clearCooldown(Player player, String name, Material material) {
        createCooldown(name, 1, material).clear(player);
    }

    @Override
    public void sendTeammates(Player player, Map<UUID, Map<String, Double>> positions) {
        LCPacket packet = createTeammatesPacket(positions);
        LunarClientAPI.getInstance().sendPacket(player, packet);
    }

    public static LCPacketServerRule createServerRulePacket(LunarServerRule rule, String value) {
        return new LCPacketServerRule(toServerRule(rule), value);
    }

    public static LCPacketServerRule createServerRulePacket(LunarServerRule rule, boolean value) {
        return new LCPacketServerRule(toServerRule(rule), value);
    }

    public static LCCooldown createCooldown(String name, int durationSeconds, Material material) {
        return new LCCooldown(name, durationSeconds, TimeUnit.SECONDS, material);
    }

    public static LCPacketTeammates createTeammatesPacket(Map<UUID, Map<String, Double>> positions) {
        return positions == null ? null : new LCPacketTeammates(null, 2000L, positions);
    }

    public static LCPacketModSettings createModSettingsPacket(LunarModSettings settings) {
        ModSettings modSettings = new ModSettings();

        for(Map.Entry<String, LunarModOption> entry : settings.getOptions().entrySet()) {
            LunarModOption option = entry.getValue();
            modSettings.addModSetting(entry.getKey(),
                new ModSettings.ModSetting(option.isEnabled(), new HashMap<>(option.getProperties())));
        }

        return new LCPacketModSettings(modSettings);
    }

    private static ServerRule toServerRule(LunarServerRule rule) {
        return ServerRule.valueOf(rule.name());
    }

    private static LCWaypoint toLcWaypoint(LunarWaypoint waypoint) {
        return new LCWaypoint(waypoint.getName(), waypoint.getLocation(), waypoint.getRgbColor(), waypoint.isForced());
    }
}
