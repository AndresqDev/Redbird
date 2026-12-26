package me.qiooip.lazarus.modules.topcommands.support;

import me.qiooip.lazarus.modules.topcommands.api.TopCommandsFormatter;
import org.bukkit.Location;

import java.util.ArrayList;
import java.util.List;

public final class FakeTopCommandsFormatter implements TopCommandsFormatter {

    public final List<JoinCall> joinCalls = new ArrayList<>();
    public final List<Location> worldLocations = new ArrayList<>();
    public final List<Location> locationLocations = new ArrayList<>();
    public final List<String> integerChecks = new ArrayList<>();
    public String worldName = "World";
    public String locationName = "10, 64, 20";
    public boolean integerResult = true;

    @Override
    public String joinArray(String[] array, String delimiter, int start) {
        this.joinCalls.add(new JoinCall(array.clone(), delimiter, start));
        if(array.length < start) return "";
        StringBuilder builder = new StringBuilder();
        for(int index = start - 1; index < array.length; index++) {
            if(index > start - 1) builder.append(delimiter);
            builder.append(array[index]);
        }
        return builder.toString();
    }

    @Override
    public String worldName(Location location) {
        this.worldLocations.add(location);
        return this.worldName;
    }

    @Override
    public String locationName(Location location) {
        this.locationLocations.add(location);
        return this.locationName;
    }

    @Override
    public boolean isInteger(String value) {
        this.integerChecks.add(value);
        return this.integerResult;
    }

    public static final class JoinCall {

        public final String[] array;
        public final String delimiter;
        public final int start;

        private JoinCall(String[] array, String delimiter, int start) {
            this.array = array;
            this.delimiter = delimiter;
            this.start = start;
        }
    }
}
