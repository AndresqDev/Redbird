package me.qiooip.lazarus.modules.topcommands.support;

import me.qiooip.lazarus.modules.topcommands.api.TopCommandsMinerEffects;
import org.bukkit.command.CommandSender;

import java.util.ArrayList;
import java.util.List;

public final class FakeTopCommandsMinerEffects implements TopCommandsMinerEffects {

    public final List<CommandSender> senders = new ArrayList<>();
    public boolean present = true;
    public int calls;

    @Override
    public EffectInfo effectInfo() {
        this.calls++;
        if(!this.present) {
            return null;
        }
        return new EffectInfo() {
            @Override
            public void sendEffectInfo(CommandSender sender) {
                FakeTopCommandsMinerEffects.this.senders.add(sender);
            }
        };
    }
}
