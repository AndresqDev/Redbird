package me.qiooip.lazarus.modules.pvp.abilities;

import me.qiooip.lazarus.modules.pvp.api.AbilityType;
import me.qiooip.lazarus.modules.pvp.bukkit.command.AbilityCommandHandler;
import me.qiooip.lazarus.modules.pvp.bukkit.command.AbilityTimerCommandHandler;
import me.qiooip.lazarus.modules.pvp.support.PvpFakes;
import me.qiooip.lazarus.modules.pvp.support.PvpTestFixture;
import me.qiooip.lazarus.modules.pvp.support.PvpTestSupport;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AbilitiesCommandsTest {

    private static final java.util.Map<CommandSender, List<String>> MESSAGES =
        new java.util.IdentityHashMap<>();

    private static CommandSender sender(String... permissions) {
        Set<String> allowed = new HashSet<>(Arrays.asList(permissions));
        CommandSender sender = mock(CommandSender.class);
        when(sender.getName()).thenReturn("Console");
        when(sender.hasPermission(anyString())).thenAnswer(invocation ->
            allowed.contains(invocation.getArgument(0)));
        List<String> messages = new ArrayList<>();
        MESSAGES.put(sender, messages);
        doAnswer(invocation -> {
            messages.add(invocation.getArgument(0));
            return null;
        }).when(sender).sendMessage(anyString());
        return sender;
    }

    @Test
    void abilityCommandPermissionUsageAndTargetValidation() {
        PvpTestFixture fixture = new PvpTestFixture();
        fixture.start();
        AbilityCommandHandler handler = this.handler(fixture, "ability", AbilityCommandHandler.class);
        CommandSender noPerm = sender();
        Player target = fixture.player("Target");

        assertTrue(handler.execute(noPerm, "ability", new String[] { "Target", "Cocaine" }));
        assertTrue(messages(noPerm).get(0).contains("permission"));

        CommandSender admin = sender("lazarus.ability");
        assertTrue(handler.execute(admin, "ability", new String[] { "Target" }));
        assertTrue(messages(admin).get(0).contains("Usage"));

        assertTrue(handler.execute(admin, "ability", new String[] { "Missing", "Cocaine" }));
        assertTrue(messages(admin).get(1).contains("Missing"));
        assertTrue(messages(admin).get(1).contains("not online"));
    }

    @Test
    void abilityCommandInventoryFullNotFoundNotEnabledAndInvalidNumber() {
        PvpTestFixture fixture = new PvpTestFixture(f -> f.config.abilities.set("COCAINE.ENABLED", false));
        fixture.start();
        AbilityCommandHandler handler = this.handler(fixture, "ability", AbilityCommandHandler.class);
        CommandSender admin = sender("lazarus.ability");
        Player target = fixture.player("Target");
        when(target.getInventory().firstEmpty()).thenReturn(-1);

        handler.execute(admin, "ability", new String[] { "Target", "Cocaine" });
        assertTrue(messages(admin).get(0).contains("inventory is full"));
        assertTrue(messages(admin).get(0).contains("Target"));

        when(target.getInventory().firstEmpty()).thenReturn(0);
        handler.execute(admin, "ability", new String[] { "Target", "NoSuch" });
        assertTrue(messages(admin).get(1).contains("not found"));
        assertTrue(messages(admin).get(1).contains("NoSuch"));

        handler.execute(admin, "ability", new String[] { "Target", "Cocaine" });
        assertTrue(messages(admin).get(2).contains("not enabled"));
        assertTrue(messages(admin).get(2).contains("Cocaine"));

        handler.execute(admin, "ability", new String[] { "Target", "Rage", "NaN" });
        assertTrue(messages(admin).get(3).contains("integer"));
        verify(target.getInventory(), never()).addItem(any());
    }

    @Test
    void abilityCommandGivesClonedItemWithAbsoluteAmountAndIgnoresExtraArgs() {
        PvpTestFixture fixture = new PvpTestFixture();
        fixture.start();
        AbilityCommandHandler handler = this.handler(fixture, "ability", AbilityCommandHandler.class);
        CommandSender admin = sender("lazarus.ability");
        Player target = fixture.player("Target");

        handler.execute(admin, "ability", new String[] { "Target", "Cocaine", "-5" });
        ArgumentCaptor<org.bukkit.inventory.ItemStack> captor =
            ArgumentCaptor.forClass(org.bukkit.inventory.ItemStack.class);
        verify(target.getInventory()).addItem(captor.capture());
        verify(captor.getValue()).setAmount(5);
        String message = messages(admin).get(0);
        assertTrue(message.contains("5"));
        assertTrue(message.contains("Target"));
        assertTrue(message.contains("Cocaine"));

        handler.execute(admin, "ability", new String[] { "Target", "Cocaine", "3", "extra" });
        verify(target.getInventory(), org.mockito.Mockito.times(2)).addItem(any());
        assertTrue(messages(admin).get(1).contains("1"));
    }

    @Test
    void abilityCommandTabCompletionMatchesEnabledTypesOnly() {
        PvpTestFixture fixture = new PvpTestFixture(f -> f.config.abilities.set("COCAINE.ENABLED", false));
        fixture.start();
        AbilityCommandHandler handler = this.handler(fixture, "ability", AbilityCommandHandler.class);
        CommandSender admin = sender("lazarus.ability");
        CommandSender noPerm = sender();

        assertNull(handler.tabComplete(admin, "ability", new String[] { "Target" }));
        assertNull(handler.tabComplete(noPerm, "ability", new String[] { "Target", "c" }));
        List<String> completions = handler.tabComplete(admin, "ability", new String[] { "Target", "c" });
        assertTrue(completions.contains("COMBO"));
        assertTrue(completions.contains("COCAINE") == false);
        assertTrue(completions.contains("COMBO"));
        assertTrue(handler.tabComplete(admin, "ability", new String[] { "Target", "x" }).isEmpty());
    }

    @Test
    void abilityTimerCommandValidatesPermissionUsageTargetAbilityAndDuration() {
        PvpTestFixture fixture = new PvpTestFixture(f -> f.config.abilities.set("COCAINE.ENABLED", false));
        fixture.start();
        AbilityTimerCommandHandler handler = this.handler(fixture, "abilitytimer",
            AbilityTimerCommandHandler.class);
        CommandSender noPerm = sender();
        assertTrue(handler.execute(noPerm, "abilitytimer", new String[] { "Target", "Rage", "10" }));
        assertTrue(messages(noPerm).get(0).contains("permission"));

        CommandSender admin = sender("lazarus.abilitytimer");
        Player target = fixture.player("Target");

        handler.execute(admin, "abilitytimer", new String[] { "Target", "Rage" });
        assertTrue(messages(admin).get(0).contains("Usage"));

        handler.execute(admin, "abilitytimer", new String[] { "Missing", "Rage", "10" });
        assertTrue(messages(admin).get(1).contains("not online"));

        handler.execute(admin, "abilitytimer", new String[] { "Target", "NoSuch", "10" });
        assertTrue(messages(admin).get(2).contains("not found"));

        handler.execute(admin, "abilitytimer", new String[] { "Target", "Cocaine", "10" });
        assertTrue(messages(admin).get(3).contains("not enabled"));

        handler.execute(admin, "abilitytimer", new String[] { "Target", "Rage", "invalid" });
        assertTrue(messages(admin).get(4).contains("valid"));
        assertTrue(messages(admin).get(4).contains("duration"));

        fixture.timers.activeAbilities.computeIfAbsent(target.getUniqueId(),
            key -> new java.util.HashSet<>()).add(AbilityType.RAGE);
        handler.execute(admin, "abilitytimer", new String[] { "Target", "Rage", "15s" });
        assertTrue(fixture.timers.isAbilityActive(target, AbilityType.RAGE));
        assertEquals(15, fixture.timers.abilityDelays.get(target.getUniqueId() + ":RAGE"));
        assertTrue(messages(admin).get(5).contains("Target"));
        assertTrue(messages(admin).get(5).contains("15s"));
        assertTrue(PvpTestSupport.state(target).messages.get(0).contains("Console"));

        fixture.messages.overrides.put("ABILITIES.ABILITY_TIMER_COMMAND.CHANGED", "");
        handler.execute(admin, "abilitytimer", new String[] { "Target", "Rage", "0s" });
        assertTrue(!fixture.timers.isAbilityActive(target, AbilityType.RAGE));
        assertEquals(1, PvpTestSupport.state(target).messages.size());
    }

    @Test
    void abilityTimerTabCompletionAndPermissionGate() {
        PvpTestFixture fixture = new PvpTestFixture();
        fixture.start();
        AbilityTimerCommandHandler handler = this.handler(fixture, "abilitytimer",
            AbilityTimerCommandHandler.class);
        CommandSender admin = sender("lazarus.abilitytimer");

        assertNull(handler.tabComplete(admin, "abilitytimer", new String[] { "Target" }));
        assertNull(handler.tabComplete(sender(), "abilitytimer", new String[] { "Target", "r" }));
        List<String> completions = handler.tabComplete(admin, "abilitytimer", new String[] { "Target", "r" });
        assertTrue(completions.contains("RAGE"));
        assertTrue(completions.contains("RAGEBRICK"));
        assertTrue(completions.contains("ROCKET"));
        assertTrue(completions.contains("COCAINE") == false);
    }

    private <T extends CommandHandler> T handler(PvpTestFixture fixture, String name, Class<T> type) {
        for(PvpFakes.CommandRegistry.Registration registration : fixture.commands.registrations) {
            if(registration.name.equals(name)) return type.cast(registration.handler);
        }
        throw new AssertionError("missing command " + name);
    }

    private static List<String> messages(CommandSender sender) {
        return MESSAGES.get(sender);
    }


}
