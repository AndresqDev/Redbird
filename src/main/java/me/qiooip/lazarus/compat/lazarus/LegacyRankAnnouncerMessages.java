package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.rankannouncer.api.RankAnnouncerMessages;

import java.util.List;

public final class LegacyRankAnnouncerMessages implements RankAnnouncerMessages {

    @Override
    public String delimiter() {
        return Language.ONLINE_RANK_ANNOUNCER_DELIMITER;
    }

    @Override
    public List<String> lines() {
        return Language.ONLINE_RANK_ANNOUNCER_MESSAGE;
    }
}
