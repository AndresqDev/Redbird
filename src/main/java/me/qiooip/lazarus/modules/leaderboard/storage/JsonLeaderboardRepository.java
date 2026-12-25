package me.qiooip.lazarus.modules.leaderboard.storage;

import me.qiooip.lazarus.handlers.leaderboard.cache.FactionCacheHolder;
import me.qiooip.lazarus.handlers.leaderboard.cache.PlayerCacheHolder;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardJsonCodec;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardLoadResult;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardRepository;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

public final class JsonLeaderboardRepository implements LeaderboardRepository {

    private final File playersFile;
    private final File factionsFile;
    private final LeaderboardJsonCodec codec;

    public JsonLeaderboardRepository(File playersFile, File factionsFile, LeaderboardJsonCodec codec) {
        this.playersFile = Objects.requireNonNull(playersFile, "playersFile");
        this.factionsFile = Objects.requireNonNull(factionsFile, "factionsFile");
        this.codec = Objects.requireNonNull(codec, "codec");
    }

    @Override
    public LeaderboardLoadResult load() {
        PlayerCacheHolder players = this.loadHolder(this.playersFile, PlayerCacheHolder.class,
            new PlayerCacheHolder());
        FactionCacheHolder factions = this.loadHolder(this.factionsFile, FactionCacheHolder.class,
            new FactionCacheHolder());
        return new LeaderboardLoadResult(players, factions);
    }

    @Override
    public void save(PlayerCacheHolder players, FactionCacheHolder factions) {
        if(players != null) {
            File file = getOrCreateFile(this.playersFile);
            writeString(file, this.codec.serialize(players, PlayerCacheHolder.class));
        }

        if(factions != null) {
            File file = getOrCreateFile(this.factionsFile);
            writeString(file, this.codec.serialize(factions, FactionCacheHolder.class));
        }
    }

    private <T> T loadHolder(File file, Class<T> type, T defaultValue) {
        String content = readWholeFile(getOrCreateFile(file));
        return content == null ? defaultValue : this.codec.deserialize(content, type);
    }

    private static File getOrCreateFile(File file) {
        File parent = file.getParentFile();

        if(!parent.exists()) {
            parent.mkdir();
        }

        if(!file.exists()) {
            try {
                file.createNewFile();
            } catch(IOException error) {
                error.printStackTrace();
            }
        }

        return file;
    }

    private static void writeString(File file, String content) {
        try(BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(
            new FileOutputStream(file), StandardCharsets.UTF_8))) {
            writer.write(content);
        } catch(IOException error) {
            error.printStackTrace();
        }
    }

    private static String readWholeFile(File file) {
        try(BufferedReader reader = new BufferedReader(new InputStreamReader(
            new FileInputStream(file), StandardCharsets.UTF_8))) {
            StringBuilder builder = new StringBuilder();
            String line;

            while((line = reader.readLine()) != null) {
                builder.append(line);
            }

            return builder.length() != 0 ? builder.toString() : null;
        } catch(IOException error) {
            error.printStackTrace();
            return null;
        }
    }
}
