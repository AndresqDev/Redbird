package com.voltanemc.spark.player;

import com.voltanemc.spark.player.prefix.Prefix;
import com.voltanemc.spark.player.rank.Rank;
import java.util.UUID;

public class SparkPlayer {
    public static SparkPlayer getByUUID(UUID uuid) {
        throw new UnsupportedOperationException();
    }

    public Rank getActiveRank() {
        throw new UnsupportedOperationException();
    }

    public Prefix getActivePrefix() {
        throw new UnsupportedOperationException();
    }

    public String getChatColor() {
        throw new UnsupportedOperationException();
    }
}
