package me.qiooip.lazarus.modules.economy.support;

import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;

import java.util.ArrayList;
import java.util.List;

public final class FakeCommandRegistrar implements CommandRegistrar {

    private final List<Registration> registrations = new ArrayList<>();
    private String failOnName;

    public List<Registration> registrations() {
        return this.registrations;
    }

    public void failOnName(String failOnName) {
        this.failOnName = failOnName;
    }

    @Override
    public void register(String name, List<String> aliases, CommandHandler handler) {
        this.registrations.add(new Registration(name, new ArrayList<>(aliases), handler));
        if (name.equals(this.failOnName)) {
            throw new IllegalStateException("register failed");
        }
    }

    public static final class Registration {

        private final String name;
        private final List<String> aliases;
        private final CommandHandler handler;

        private Registration(String name, List<String> aliases, CommandHandler handler) {
            this.name = name;
            this.aliases = aliases;
            this.handler = handler;
        }

        public String name() {
            return this.name;
        }

        public List<String> aliases() {
            return this.aliases;
        }

        public CommandHandler handler() {
            return this.handler;
        }
    }
}
