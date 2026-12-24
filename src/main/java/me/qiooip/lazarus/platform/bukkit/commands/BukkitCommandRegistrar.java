package me.qiooip.lazarus.platform.bukkit.commands;

import org.bukkit.command.CommandMap;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;

public final class BukkitCommandRegistrar implements CommandRegistrar {

    private static final String FALLBACK_PREFIX = "lazarus";

    private final CommandMap commandMap;
    private final Supplier<Set<String>> disabledCommands;

    public BukkitCommandRegistrar(CommandMap commandMap, Supplier<Set<String>> disabledCommands) {
        this.commandMap = Objects.requireNonNull(commandMap, "commandMap");
        this.disabledCommands = Objects.requireNonNull(disabledCommands, "disabledCommands");
    }

    @Override
    public void register(String name, List<String> aliases, CommandHandler handler) {
        if (this.disabledCommands.get().contains(name)) {
            return;
        }
        this.commandMap.register(FALLBACK_PREFIX, new DynamicBukkitCommand(name, aliases, handler));
    }
}
