package me.qiooip.lazarus.compat.lazarus;

import com.lunarclient.bukkitapi.event.LCPlayerRegisterEvent;
import com.lunarclient.bukkitapi.event.LCPlayerUnregisterEvent;
import me.qiooip.lazarus.modules.lunarclient.api.LunarClientEvents;
import me.qiooip.lazarus.staffmode.event.StaffModeToggleEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.Objects;

public final class LegacyLunarClientListener implements Listener {

    private final LunarClientEvents events;

    public LegacyLunarClientListener(LunarClientEvents events) {
        this.events = Objects.requireNonNull(events, "events");
    }

    @EventHandler
    public void onPlayerRegisterLC(LCPlayerRegisterEvent event) {
        this.events.onPlayerRegister(event.getPlayer());
    }

    @EventHandler
    public void onPlayerUnregisterLC(LCPlayerUnregisterEvent event) {
        this.events.onPlayerUnregister(event.getPlayer());
    }

    @EventHandler
    public void onStaffModeToggle(StaffModeToggleEvent event) {
        this.events.onStaffModeToggle(event.getPlayer(), event.isEnable());
    }
}
