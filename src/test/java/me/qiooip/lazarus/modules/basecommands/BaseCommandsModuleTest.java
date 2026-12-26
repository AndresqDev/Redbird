package me.qiooip.lazarus.modules.basecommands;

import me.qiooip.lazarus.modules.basecommands.support.BaseCommandsFixture;
import me.qiooip.lazarus.modules.basecommands.support.FakeCommandRegistrar;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BaseCommandsModuleTest {

    @Test
    void nameAndExactCommandRegistrationOrderAliases() {
        BaseCommandsFixture fixture = new BaseCommandsFixture();
        FakeCommandRegistrar registrar = new FakeCommandRegistrar();
        BaseCommandsModule module = new BaseCommandsModule(fixture.settings, fixture.messages,
            fixture.server, fixture.items, fixture.nms, fixture.profiles, fixture.timers,
            fixture.combatLoggers, fixture.events, fixture.broadcasts, fixture.async, fixture.text,
            fixture.clock, fixture.vitals, registrar);

        assertEquals("basecommands", module.name());
        module.start();
        module.stop();

        Map<String, List<String>> expected = new LinkedHashMap<>();
        expected.put("adventure", Collections.singletonList("gma"));
        expected.put("back", Collections.emptyList());
        expected.put("broadcast", Collections.singletonList("bc"));
        expected.put("broadcastraw", Collections.singletonList("bcraw"));
        expected.put("clearinventory", Arrays.asList("ci", "clearinv"));
        expected.put("craft", Collections.singletonList("workbench"));
        expected.put("creative", Collections.singletonList("gmc"));
        expected.put("day", Collections.emptyList());
        expected.put("enchant", Collections.emptyList());
        expected.put("enderchest", Collections.singletonList("ec"));
        expected.put("experience", Arrays.asList("exp", "xp"));
        expected.put("feed", Collections.singletonList("eat"));
        expected.put("fly", Collections.emptyList());
        expected.put("gamemode", Collections.singletonList("gm"));
        expected.put("give", Collections.emptyList());
        expected.put("god", Collections.emptyList());
        expected.put("heal", Collections.emptyList());
        expected.put("ignore", Collections.emptyList());
        expected.put("item", Collections.singletonList("i"));
        expected.put("kickall", Collections.emptyList());
        expected.put("killall", Collections.emptyList());
        expected.put("kill", Collections.emptyList());
        expected.put("more", Collections.emptyList());
        expected.put("night", Collections.emptyList());
        expected.put("ping", Collections.emptyList());
        expected.put("rename", Collections.emptyList());
        expected.put("repair", Collections.singletonList("fix"));
        expected.put("seen", Collections.emptyList());
        expected.put("spawner", Collections.emptyList());
        expected.put("speed", Collections.emptyList());
        expected.put("survival", Collections.singletonList("gms"));
        expected.put("teleportall", Collections.singletonList("tpall"));
        expected.put("teleport", Collections.singletonList("tp"));
        expected.put("teleporthere", Arrays.asList("tphere", "s"));
        expected.put("teleportposition", Arrays.asList("teleportpos", "tppos"));
        expected.put("top", Collections.emptyList());
        expected.put("world", Collections.emptyList());

        assertEquals(expected.size(), registrar.registrations.size());
        List<String> names = new ArrayList<>();
        for(FakeCommandRegistrar.Registration registration : registrar.registrations) {
            names.add(registration.name);
            assertEquals(expected.get(registration.name), registration.aliases, registration.name);
            assertNotNull(registration.handler);
            assertTrue(registration.handler.getClass().getPackage().getName()
                .endsWith(".modules.basecommands.bukkit.command"));
        }
        assertEquals(new ArrayList<>(expected.keySet()), names);
    }
}
