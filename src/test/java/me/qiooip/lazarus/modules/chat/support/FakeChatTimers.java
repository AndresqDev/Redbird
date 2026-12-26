package me.qiooip.lazarus.modules.chat.support;

import me.qiooip.lazarus.modules.chat.api.ChatCooldown;
import me.qiooip.lazarus.modules.chat.api.ChatTimers;

public final class FakeChatTimers implements ChatTimers {

    public final FakeChatCooldown cooldown = new FakeChatCooldown();
    public int calls;

    @Override
    public ChatCooldown cooldown() {
        this.calls++;
        return this.cooldown;
    }
}
