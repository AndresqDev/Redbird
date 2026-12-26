package me.qiooip.lazarus.lunarclient;

import com.lunarclient.bukkitapi.event.LCPlayerRegisterEvent;
import com.lunarclient.bukkitapi.event.LCPlayerUnregisterEvent;
import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyLunarWiring;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.lunarclient.cooldown.CooldownManager;
import me.qiooip.lazarus.lunarclient.task.TeamViewTask;
import me.qiooip.lazarus.lunarclient.waypoint.WaypointManager;
import me.qiooip.lazarus.modules.lunarclient.LunarModule;
import me.qiooip.lazarus.modules.lunarclient.api.LunarApi;
import me.qiooip.lazarus.staffmode.event.StaffModeToggleEvent;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public class LunarClientManager implements Listener {

    private final LunarApi api;
    private final CooldownManager cooldownManager;
    private final WaypointManager waypointManager;
    private final TeamViewTask teamViewTask;

    public LunarClientManager() {
        this(createStartedModule());
    }

    public LunarClientManager(LunarApi api) {
        this.api = Objects.requireNonNull(api, "api");

        if(api instanceof LunarModule) {
            LunarModule module = (LunarModule) api;
            this.cooldownManager = module.getCooldownService() == null ? null
                : new CooldownManager(module.getCooldownService());
            this.waypointManager = module.getWaypointService() == null ? null
                : new WaypointManager(module.getWaypointService());
            this.teamViewTask = module.getTeamViewService() == null ? null
                : new TeamViewTask(module.getTeamViewService());
        } else {
            this.cooldownManager = null;
            this.waypointManager = null;
            this.teamViewTask = null;
        }
    }

    private static LunarModule createStartedModule() {
        LunarModule module = LegacyLunarWiring.createModule(Lazarus.getInstance());
        module.start();
        return module;
    }

    public static LunarClientManager attach(LunarApi api) {
        return new LunarClientManager(api);
    }

    public CooldownManager getCooldownManager() {
        return this.cooldownManager;
    }

    public WaypointManager getWaypointManager() {
        return this.waypointManager;
    }

    public TeamViewTask getTeamViewTask() {
        return this.teamViewTask;
    }

    public Set<UUID> getPlayers() {
        return this.api.getPlayers();
    }

    public void disable() {
        if(!(this.api instanceof Module)) {
            throw new IllegalStateException("Attached LunarApi is not a Module");
        }

        ((Module) this.api).stop();
    }

    public boolean isOnLunarClient(UUID uuid) {
        return this.api.isOnLunarClient(uuid);
    }

    public boolean isOnLunarClient(Player player) {
        return this.api.isOnLunarClient(player);
    }

    public void onPlayerRegisterLC(LCPlayerRegisterEvent event) {
        this.api.onPlayerRegister(event.getPlayer());
    }

    public void onPlayerUnregisterLC(LCPlayerUnregisterEvent event) {
        this.api.onPlayerUnregister(event.getPlayer());
    }

    public void onStaffModeToggle(StaffModeToggleEvent event) {
        this.api.onStaffModeToggle(event.getPlayer(), event.isEnable());
    }
}
