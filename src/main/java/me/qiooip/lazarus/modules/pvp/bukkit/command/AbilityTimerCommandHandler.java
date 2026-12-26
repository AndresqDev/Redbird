package me.qiooip.lazarus.modules.pvp.bukkit.command;

import me.qiooip.lazarus.modules.pvp.abilities.AbilitiesService;
import me.qiooip.lazarus.modules.pvp.abilities.AbilityItem;
import me.qiooip.lazarus.modules.pvp.api.AbilityType;
import me.qiooip.lazarus.modules.pvp.api.PvpMessages;
import me.qiooip.lazarus.modules.pvp.api.PvpPlayers;
import me.qiooip.lazarus.modules.pvp.api.PvpTimers;
import me.qiooip.lazarus.modules.pvp.domain.TextFormat;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class AbilityTimerCommandHandler implements CommandHandler {

    private final AbilitiesService abilities;
    private final PvpMessages messages;
    private final PvpPlayers players;
    private final PvpTimers timers;

    public AbilityTimerCommandHandler(AbilitiesService abilities, PvpMessages messages, PvpPlayers players,
                                      PvpTimers timers) {
        this.abilities = abilities;
        this.messages = messages;
        this.players = players;
        this.timers = timers;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(!sender.hasPermission("lazarus.abilitytimer")) {
            sender.sendMessage(this.messages.text("PREFIX") + this.messages.text("COMMANDS.NO_PERMISSION"));
            return true;
        }

        if(args.length < 3) {
            sender.sendMessage(this.messages.text("PREFIX")
                + this.messages.text("ABILITIES.ABILITY_TIMER_COMMAND.USAGE"));
            return true;
        }

        Player target = this.players.getPlayer(args[0]);
        if(target == null) {
            sender.sendMessage(this.messages.text("PREFIX")
                + this.messages.text("COMMANDS.PLAYER_NOT_ONLINE").replace("<player>", args[0]));
            return true;
        }

        AbilityType type = AbilityType.getByName(args[1]);
        if(type == null) {
            sender.sendMessage(this.messages.text("PREFIX")
                + this.messages.text("ABILITIES.ABILITY_TIMER_COMMAND.NOT_FOUND").replace("<name>", args[1]));
            return true;
        }

        AbilityItem ability = this.abilities.getEnabledAbilities().get(type);
        if(ability == null) {
            sender.sendMessage(this.messages.text("PREFIX")
                + this.messages.text("ABILITIES.ABILITY_TIMER_COMMAND.NOT_ENABLED")
                    .replace("<name>", type.getName()));
            return true;
        }

        int duration = TextFormat.parseSeconds(args[2]);
        if(duration == -1) {
            sender.sendMessage(this.messages.text("PREFIX") + this.messages.text("COMMANDS.INVALID_DURATION"));
            return true;
        }

        if(this.timers.isAbilityActive(target, type)) {
            this.timers.cancelAbility(target, type);
        }

        if(duration > 0) {
            this.timers.activateAbility(target, type, duration,
                this.messages.text("ABILITIES_PREFIX")
                    + this.messages.text("ABILITIES.ABILITY_COOLDOWN.EXPIRED")
                        .replace("<ability>", ability.getDisplayName()));
        }

        sender.sendMessage(this.messages.text("PREFIX")
            + this.messages.text("ABILITIES.ABILITY_TIMER_COMMAND.CHANGED_SENDER")
                .replace("<player>", target.getName())
                .replace("<abilityName>", ability.getDisplayName())
                .replace("<time>", args[2].toLowerCase()));

        String changed = this.messages.text("ABILITIES.ABILITY_TIMER_COMMAND.CHANGED");
        if(!changed.isEmpty()) {
            target.sendMessage(this.messages.text("PREFIX") + changed
                .replace("<abilityName>", ability.getDisplayName())
                .replace("<time>", args[2].toLowerCase())
                .replace("<sender>", sender.getName()));
        }
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        if(args.length != 2 || !sender.hasPermission("lazarus.abilitytimer")) return null;

        List<String> completions = new ArrayList<>();
        for(AbilityType type : this.abilities.getEnabledAbilities().keySet()) {
            String name = type.getName().toUpperCase();
            if(!name.startsWith(args[1].toUpperCase())) continue;
            completions.add(name);
        }
        return completions;
    }
}
