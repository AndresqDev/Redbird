package me.qiooip.lazarus.platform.bukkit.commands;

import me.qiooip.lazarus.modules.kits.support.TestConsoleSender;
import org.bukkit.command.Command;
import org.bukkit.command.CommandException;
import org.bukkit.command.CommandMap;
import org.bukkit.command.CommandSender;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BukkitCommandRegistrarTest {

    @Test
    void registersDynamicCommandWithFallbackPrefixAndDelegatesExecutionAndCompletion() {
        FakeCommandMap commandMap = new FakeCommandMap();
        RecordingHandler handler = new RecordingHandler();
        BukkitCommandRegistrar registrar = new BukkitCommandRegistrar(commandMap, () -> Collections.emptySet());

        registrar.register("kit", Collections.singletonList("kits"), handler);

        assertEquals(1, commandMap.registrations.size());
        assertEquals("lazarus", commandMap.fallbackPrefix);
        Command command = commandMap.registered;
        assertNotNull(command);
        assertEquals("kit", command.getName());
        assertEquals(Collections.singletonList("kits"), command.getAliases());
        assertNull(command.getPermission());

        TestConsoleSender sender = new TestConsoleSender();
        String[] args = new String[] {"create", "Foo", "NORMAL", "10"};
        assertTrue(command.execute(sender, "kit", args));
        assertSame(sender, handler.sender);
        assertEquals("kit", handler.label);
        assertSame(args, handler.args);
        assertTrue(handler.executeResult);

        List<String> completion = Arrays.asList("create", "delay");
        handler.completion = completion;
        assertSame(completion, command.tabComplete(sender, "kit", new String[] {"c"}));
        assertEquals("kit", handler.alias);
        assertEquals(1, handler.completionArgs.length);

        handler.completion = null;
        List<String> fallback = command.tabComplete(sender, "kit", new String[0]);
        assertNotNull(fallback);
        assertTrue(fallback.isEmpty());
    }

    @Test
    void disabledNameFilterIsReadAtRegistrationTime() {
        FakeCommandMap commandMap = new FakeCommandMap();
        Set<String> disabled = new HashSet<>();
        disabled.add("kit");
        BukkitCommandRegistrar registrar = new BukkitCommandRegistrar(commandMap, () -> disabled);
        RecordingHandler handler = new RecordingHandler();

        registrar.register("kit", Collections.singletonList("kits"), handler);
        assertNull(commandMap.registered);
        assertTrue(commandMap.registrations.isEmpty());

        disabled.clear();
        registrar.register("kit", Collections.singletonList("kits"), handler);
        assertNotNull(commandMap.registered);
        assertEquals(1, commandMap.registrations.size());
        Command kitCommand = commandMap.registered;

        disabled.add("other");
        registrar.register("other", Collections.emptyList(), handler);
        assertSame(kitCommand, commandMap.registered);
        assertEquals(1, commandMap.registrations.size());

        disabled.clear();
        disabled.add("kit");
        registrar.register("kit", Collections.singletonList("kits"), handler);
        assertSame(kitCommand, commandMap.registered);
        assertEquals(1, commandMap.registrations.size());
    }

    @Test
    void constructorRejectsMissingCommandMapOrDisabledSupplier() {
        assertThrows(NullPointerException.class, () -> new BukkitCommandRegistrar(null, () -> Collections.emptySet()));
        assertThrows(NullPointerException.class, () -> new BukkitCommandRegistrar(new FakeCommandMap(), null));
    }

    private static final class RecordingHandler implements CommandHandler {

        private CommandSender sender;
        private String label;
        private String[] args;
        private String alias;
        private String[] completionArgs;
        private boolean executeResult = true;
        private List<String> completion;

        @Override
        public boolean execute(CommandSender sender, String label, String[] args) {
            this.sender = sender;
            this.label = label;
            this.args = args;
            return this.executeResult;
        }

        @Override
        public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
            this.alias = alias;
            this.completionArgs = args;
            return this.completion;
        }
    }

    private static final class FakeCommandMap implements CommandMap {

        private final List<Command> registrations = new ArrayList<>();
        private String fallbackPrefix;
        private Command registered;

        @Override
        public void registerAll(String fallbackPrefix, List<Command> commands) {
            for (Command command : commands) {
                this.register(fallbackPrefix, command);
            }
        }

        @Override
        public boolean register(String label, String fallbackPrefix, Command command) {
            return this.register(fallbackPrefix, command);
        }

        @Override
        public boolean register(String fallbackPrefix, Command command) {
            this.fallbackPrefix = fallbackPrefix;
            this.registered = command;
            this.registrations.add(command);
            return true;
        }

        @Override
        public boolean dispatch(CommandSender sender, String cmdLine) throws CommandException {
            return false;
        }

        @Override
        public void clearCommands() {
            this.registrations.clear();
            this.registered = null;
        }

        @Override
        public Command getCommand(String name) {
            return this.registered != null && this.registered.getName().equals(name) ? this.registered : null;
        }

        @Override
        public List<String> tabComplete(CommandSender sender, String cmdLine) throws IllegalArgumentException {
            return Collections.emptyList();
        }
    }
}
