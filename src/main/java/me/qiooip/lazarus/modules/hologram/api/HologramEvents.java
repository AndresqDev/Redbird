package me.qiooip.lazarus.modules.hologram.api;

import me.qiooip.lazarus.modules.hologram.domain.LeaderboardKind;

import java.util.function.Consumer;

public interface HologramEvents {

    void bind(Consumer<LeaderboardKind> listener);

    void unbind();
}
