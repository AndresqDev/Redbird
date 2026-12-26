package me.qiooip.lazarus.modules.topcommands.bukkit.command;

import me.qiooip.lazarus.modules.topcommands.api.TopCommandsMessages;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsMinerEffects;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsScheduler;
import org.bukkit.command.CommandSender;

import java.util.Objects;

public final class MinerEffectsCommandHandler extends TopCommandHandler {

    private final TopCommandsMinerEffects minerEffects;

    public MinerEffectsCommandHandler(
        TopCommandsMessages messages,
        TopCommandsScheduler scheduler,
        TopCommandsMinerEffects minerEffects
    ) {
        super(messages, scheduler, null, false, false);
        this.minerEffects = Objects.requireNonNull(minerEffects, "minerEffects");
    }

    @Override
    protected void run(CommandSender sender, String[] args) {
        TopCommandsMinerEffects.EffectInfo effect = this.minerEffects.effectInfo();

        if(effect != null) {
            effect.sendEffectInfo(sender);
        }
    }
}
