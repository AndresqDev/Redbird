package me.qiooip.lazarus.modules.staffcommands.support;

import me.qiooip.lazarus.modules.staffcommands.api.StaffFormatting;
import org.bukkit.World;
import org.bukkit.World.Environment;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class FakeStaffFormatting implements StaffFormatting {

    public final Map<String, Integer> seconds = new HashMap<>();
    public final Map<Environment, String> environmentNames = new EnumMap<>(Environment.class);
    public final Map<World, String> worldNames = new HashMap<>();
    public final List<Long> durationInputs = new ArrayList<>();
    public final List<String> translateInputs = new ArrayList<>();
    public final List<String> parseInputs = new ArrayList<>();

    @Override
    public int parseSeconds(String value) {
        this.parseInputs.add(value);
        if(!this.seconds.containsKey(value)) {
            throw new IllegalStateException("Unexpected parseSeconds input: " + value);
        }
        return this.seconds.get(value);
    }

    @Override
    public boolean isInteger(String value) {
        try {
            Integer.parseInt(value);
            return true;
        } catch(NumberFormatException error) {
            return false;
        }
    }

    @Override
    public boolean isBoolean(String value) {
        return "true".equalsIgnoreCase(value) || "false".equalsIgnoreCase(value);
    }

    @Override
    public String formatDurationWords(long duration) {
        this.durationInputs.add(duration);
        return "D(" + duration + ")";
    }

    @Override
    public String worldName(Environment environment) {
        return this.environmentNames.getOrDefault(environment, "ENV(" + environment.name() + ")");
    }

    @Override
    public String worldName(World world) {
        return this.worldNames.getOrDefault(world, "WORLD(" + world.getName() + ")");
    }

    @Override
    public String capitalize(String value) {
        return String.valueOf(value.charAt(0)).toUpperCase() + value.substring(1);
    }

    @Override
    public String translate(String text) {
        this.translateInputs.add(text);
        return "T(" + text + ")";
    }
}
