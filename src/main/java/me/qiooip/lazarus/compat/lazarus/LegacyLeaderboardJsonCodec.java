package me.qiooip.lazarus.compat.lazarus;

import com.google.gson.Gson;
import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardJsonCodec;

public final class LegacyLeaderboardJsonCodec implements LeaderboardJsonCodec {

    @Override
    public <T> T deserialize(String content, Class<T> type) {
        Gson gson = Lazarus.getInstance().getGson();
        return gson.fromJson(content, type);
    }

    @Override
    public String serialize(Object value, Class<?> type) {
        Gson gson = Lazarus.getInstance().getGson();
        return gson.toJson(value, type);
    }
}
