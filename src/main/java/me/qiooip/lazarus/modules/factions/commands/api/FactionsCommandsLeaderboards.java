package me.qiooip.lazarus.modules.factions.commands.api;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

public interface FactionsCommandsLeaderboards {

    Leaderboard findFactionLeaderboard(String name);

    interface Leaderboard {

        String getTitle();

        String getLineFormat();

        boolean isEmpty();

        List<Entry> getEntries();
    }

    final class Entry {

        private final UUID key;
        private final int value;

        public Entry(UUID key, int value) {
            this.key = key;
            this.value = value;
        }

        public UUID getKey() {
            return this.key;
        }

        public int getValue() {
            return this.value;
        }
    }

    default List<Entry> emptyEntries() {
        return Collections.emptyList();
    }
}
