package me.qiooip.lazarus.modules.chat.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyChatRanks;
import me.qiooip.lazarus.modules.chat.api.ChatRanks;
import me.qiooip.lazarus.modules.chat.support.FakeChatPluginManager;
import me.qiooip.lazarus.modules.chat.support.FakeChatRanks;
import me.qiooip.lazarus.modules.chat.support.TestChatBukkitServer;
import me.qiooip.lazarus.modules.chat.support.TestChatPlayer;
import org.bukkit.plugin.PluginManager;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyChatRanksTest {

    private static final List<String> PROVIDER_NAMES = Arrays.asList(
        "AquaCore", "AtomAPI", "Chronium", "CoreAPI", "Core", "GroupManager",
        "HestiaCore", "LuckPerms", "mCore", "MizuAPI", "NCore", "PermissionsEx",
        "PowerfulPerms", "Spark", "UltraPermissions", "Zoom", "Zoot", "zPermissions");

    private static final List<String> PROVIDER_CLASSES = Arrays.asList(
        "me.qiooip.lazarus.integration.Chat_AquaCore",
        "me.qiooip.lazarus.integration.Chat_Atom",
        "me.qiooip.lazarus.integration.Chat_Chronium",
        "me.qiooip.lazarus.integration.Chat_Basic",
        "me.qiooip.lazarus.integration.Chat_Core",
        "me.qiooip.lazarus.integration.Chat_GroupManager",
        "me.qiooip.lazarus.integration.Chat_HestiaCore",
        "me.qiooip.lazarus.integration.Chat_LuckPerms",
        "me.qiooip.lazarus.integration.Chat_mCore",
        "me.qiooip.lazarus.integration.Chat_Mizu",
        "me.qiooip.lazarus.integration.Chat_NCore",
        "me.qiooip.lazarus.integration.Chat_PermissionsEx",
        "me.qiooip.lazarus.integration.Chat_PowerfulPerms",
        "me.qiooip.lazarus.integration.Chat_Spark",
        "me.qiooip.lazarus.integration.Chat_UltraPermissions",
        "me.qiooip.lazarus.integration.Chat_Zoom",
        "me.qiooip.lazarus.integration.Chat_Zoot",
        "me.qiooip.lazarus.integration.Chat_zPermissions");

    @Test
    void defaultProviderOrderMatchesLegacyChain() {
        assertEquals(PROVIDER_NAMES, new ArrayList<>(LegacyChatRanks.defaultProviders().keySet()));
    }

    @Test
    void defaultProviderFactoriesMapToIntegrationClasses() {
        try(TestChatBukkitServer server = TestChatBukkitServer.install()) {
            Map<String, Supplier<ChatRanks>> providers = LegacyChatRanks.defaultProviders();
            for(int index = 0; index < PROVIDER_NAMES.size(); index++) {
                ChatRanks provider = providers.get(PROVIDER_NAMES.get(index)).get();
                assertEquals(PROVIDER_CLASSES.get(index), provider.getClass().getName());
                assertTrue(provider instanceof ChatRanks);
            }
        }
    }

    @Test
    void selectsFirstEnabledProviderAndSkipsRemainingChecksAndFactories() {
        List<String> queries = new ArrayList<>();
        List<String> created = new ArrayList<>();
        Map<String, Supplier<ChatRanks>> providers = new LinkedHashMap<>();
        for(String name : Arrays.asList("AquaCore", "AtomAPI", "Chronium")) {
            providers.put(name, () -> {
                created.add(name);
                FakeChatRanks ranks = new FakeChatRanks();
                ranks.prefix = name;
                return ranks;
            });
        }
        PluginManager pluginManager = FakeChatPluginManager.create(
            Arrays.asList("AtomAPI", "Chronium"), queries);

        LegacyChatRanks ranks = new LegacyChatRanks(pluginManager, providers);

        assertEquals(Arrays.asList("AquaCore", "AtomAPI"), queries);
        assertEquals(Collections.singletonList("AtomAPI"), created);
        assertEquals("AtomAPI", ranks.prefix(new TestChatPlayer("Player").asPlayer()));
    }

    @Test
    void selectsFirstEntryWhenSeveralPluginsAreEnabled() {
        List<String> queries = new ArrayList<>();
        List<String> created = new ArrayList<>();
        Map<String, Supplier<ChatRanks>> providers = new LinkedHashMap<>();
        for(String name : Arrays.asList("AquaCore", "AtomAPI", "Chronium")) {
            providers.put(name, () -> {
                created.add(name);
                FakeChatRanks ranks = new FakeChatRanks();
                ranks.rankName = name;
                return ranks;
            });
        }
        PluginManager pluginManager = FakeChatPluginManager.create(
            Arrays.asList("Chronium", "AquaCore"), queries);

        LegacyChatRanks ranks = new LegacyChatRanks(pluginManager, providers);

        assertEquals(Collections.singletonList("AquaCore"), queries);
        assertEquals(Collections.singletonList("AquaCore"), created);
        assertEquals("AquaCore", ranks.rankName(new TestChatPlayer("Player").asPlayer()));
    }

    @Test
    void fallsBackToEmptyRanksAndChecksEveryPluginWhenNoneEnabled() {
        List<String> queries = new ArrayList<>();
        List<String> created = new ArrayList<>();
        Map<String, Supplier<ChatRanks>> providers = new LinkedHashMap<>();
        for(String name : PROVIDER_NAMES) {
            providers.put(name, () -> {
                created.add(name);
                return new FakeChatRanks();
            });
        }
        PluginManager pluginManager = FakeChatPluginManager.create(Collections.emptyList(), queries);

        LegacyChatRanks ranks = new LegacyChatRanks(pluginManager, providers);
        TestChatPlayer player = new TestChatPlayer("Player");

        assertEquals(PROVIDER_NAMES, queries);
        assertTrue(created.isEmpty());
        assertEquals("", ranks.rankName(player.asPlayer()));
        assertEquals("", ranks.tag(player.asPlayer()));
        assertEquals("", ranks.prefix(player.asPlayer()));
        assertEquals("", ranks.nameColor(player.asPlayer()));
        assertEquals("", ranks.suffix(player.asPlayer()));
        assertEquals("", ranks.chatColor(player.asPlayer()));
    }

    @Test
    void delegatesAllMethodsToSelectedProviderInOrder() {
        List<String> queries = new ArrayList<>();
        FakeChatRanks provider = new FakeChatRanks();
        provider.rankName = "RN";
        provider.tag = "T";
        provider.prefix = "P";
        provider.nameColor = "NC";
        provider.suffix = "S";
        provider.chatColor = "CC";
        Map<String, Supplier<ChatRanks>> providers = new LinkedHashMap<>();
        providers.put("Only", () -> provider);
        LegacyChatRanks ranks = new LegacyChatRanks(
            FakeChatPluginManager.create(Collections.singletonList("Only"), queries), providers);
        TestChatPlayer player = new TestChatPlayer("Player");

        assertEquals("RN", ranks.rankName(player.asPlayer()));
        assertEquals("T", ranks.tag(player.asPlayer()));
        assertEquals("P", ranks.prefix(player.asPlayer()));
        assertEquals("NC", ranks.nameColor(player.asPlayer()));
        assertEquals("S", ranks.suffix(player.asPlayer()));
        assertEquals("CC", ranks.chatColor(player.asPlayer()));
        assertEquals(Arrays.asList("rankName", "tag", "prefix", "nameColor", "suffix", "chatColor"),
            provider.calls);
    }

    @Test
    void defaultConstructorSelectsFromBukkitPluginManager() {
        try(TestChatBukkitServer server = TestChatBukkitServer.install()) {
            assertNotNull(new LegacyChatRanks());
            assertNotNull(new LegacyChatRanks(server.pluginManager()));
        }
    }
}
