package me.qiooip.lazarus.modules.leaderboard.support;

import me.qiooip.lazarus.handlers.leaderboard.type.LeaderboardType;
import me.qiooip.lazarus.modules.leaderboard.api.FactionBoardType;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardEventListener;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardEvents;
import me.qiooip.lazarus.modules.leaderboard.api.PlayerBoardType;

import java.util.ArrayList;
import java.util.List;

public final class FakeLeaderboardEvents implements LeaderboardEvents {

    public LeaderboardEventListener listener;
    public int bindCalls;
    public int unbindCalls;
    public RuntimeException bindFailure;
    public RuntimeException unbindFailure;
    public final List<PlayerBoardType> playerUpdates = new ArrayList<>();
    public final List<FactionBoardType> factionUpdates = new ArrayList<>();
    public final List<LeaderboardType> legacyUpdates = new ArrayList<>();

    @Override
    public void bind(LeaderboardEventListener listener) {
        this.bindCalls++;
        if(this.bindFailure != null) {
            throw this.bindFailure;
        }
        this.listener = listener;
    }

    @Override
    public void unbind() {
        this.unbindCalls++;
        if(this.unbindFailure != null) {
            throw this.unbindFailure;
        }
        this.listener = null;
    }

    @Override
    public void fireUpdate(PlayerBoardType type) {
        this.playerUpdates.add(type);
    }

    @Override
    public void fireUpdate(FactionBoardType type) {
        this.factionUpdates.add(type);
    }

    @Override
    public void fireUpdate(LeaderboardType type) {
        this.legacyUpdates.add(type);
    }
}
