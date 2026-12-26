package me.qiooip.lazarus.modules.display.support;

import me.qiooip.lazarus.modules.display.api.ScoreboardMessages;

public final class FakeScoreboardMessages implements ScoreboardMessages {

    public String enabled = "enabled-message";
    public String disabled = "disabled-message";

    @Override
    public String staffScoreboardEnabled() {
        return this.enabled;
    }

    @Override
    public String staffScoreboardDisabled() {
        return this.disabled;
    }
}
