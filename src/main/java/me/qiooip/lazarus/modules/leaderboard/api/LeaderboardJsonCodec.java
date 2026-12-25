package me.qiooip.lazarus.modules.leaderboard.api;

public interface LeaderboardJsonCodec {

    <T> T deserialize(String content, Class<T> type);

    String serialize(Object value, Class<?> type);
}
