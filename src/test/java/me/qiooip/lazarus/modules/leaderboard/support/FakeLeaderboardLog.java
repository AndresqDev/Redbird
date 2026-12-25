package me.qiooip.lazarus.modules.leaderboard.support;

import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardLog;

import java.util.ArrayList;
import java.util.List;

public final class FakeLeaderboardLog implements LeaderboardLog {

    public final List<String> messages = new ArrayList<>();

    @Override
    public void log(String message) {
        this.messages.add(message);
    }
}
