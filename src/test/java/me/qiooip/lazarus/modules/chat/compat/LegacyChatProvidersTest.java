package me.qiooip.lazarus.modules.chat.compat;

import com.broustudio.CoreAPI.CoreAPI;
import com.broustudio.CoreAPI.RankManager;
import com.broustudio.CoreAPI.TagManager;
import com.github.gustav9797.PowerfulPerms.PowerfulPerms;
import com.github.gustav9797.PowerfulPermsAPI.Group;
import com.github.gustav9797.PowerfulPermsAPI.PermissionManager;
import com.github.gustav9797.PowerfulPermsAPI.PermissionPlayer;
import me.absurd.ncore.NCore;
import me.absurd.ncore.NCoreAPI;
import me.absurd.ncore.UseApi;
import me.activated.core.api.player.PlayerData;
import me.activated.core.api.rank.RankData;
import me.activated.core.plugin.AquaCoreAPI;
import me.qiooip.lazarus.integration.Chat_AquaCore;
import me.qiooip.lazarus.integration.Chat_Basic;
import me.qiooip.lazarus.integration.Chat_GroupManager;
import me.qiooip.lazarus.integration.Chat_HestiaCore;
import me.qiooip.lazarus.integration.Chat_LuckPerms;
import me.qiooip.lazarus.integration.Chat_NCore;
import me.qiooip.lazarus.integration.Chat_PowerfulPerms;
import me.qiooip.lazarus.integration.Chat_zPermissions;
import me.qiooip.lazarus.modules.chat.support.TestChatBukkitServer;
import me.qiooip.lazarus.modules.chat.support.TestChatPlayer;
import me.quartz.hestia.HestiaAPI;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.cacheddata.CachedDataManager;
import net.luckperms.api.cacheddata.CachedMetaData;
import net.luckperms.api.context.ContextManager;
import net.luckperms.api.model.user.User;
import net.luckperms.api.model.user.UserManager;
import net.luckperms.api.query.QueryOptions;
import org.anjocaido.groupmanager.GroupManager;
import org.anjocaido.groupmanager.dataholder.worlds.WorldsHolder;
import org.anjocaido.groupmanager.permissions.AnjoPermissionsHandler;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;
import org.tyrannyofheaven.bukkit.zPermissions.ZPermissionsService;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LegacyChatProvidersTest {

    @Test
    void aquaCoreReadsRankTagColorsAndFallsBackToHighestRankChatColor() {
        AquaCoreAPI old = AquaCoreAPI.INSTANCE;
        try {
            AquaCoreAPI api = mock(AquaCoreAPI.class);
            RankData rank = mock(RankData.class);
            PlayerData data = mock(PlayerData.class);
            TestChatPlayer player = new TestChatPlayer("Player");
            when(api.getPlayerRank(player.getUniqueId())).thenReturn(rank);
            when(api.getTagFormat(player.asPlayer())).thenReturn("&bTAG ");
            when(api.getPlayerNameColor(player.getUniqueId())).thenReturn(ChatColor.YELLOW);
            when(api.getPlayerData(player.getUniqueId())).thenReturn(data);
            when(rank.getName()).thenReturn("Admin");
            when(rank.getPrefix()).thenReturn("&c[Admin] ");
            when(rank.getSuffix()).thenReturn("&7[S]");
            when(data.getChatColor()).thenReturn(ChatColor.RED, ChatColor.RED, (ChatColor) null);
            when(data.getHighestRank()).thenReturn(rank);
            when(rank.getChatColor()).thenReturn(ChatColor.GOLD);
            AquaCoreAPI.INSTANCE = api;
            Chat_AquaCore provider = new Chat_AquaCore();

            assertEquals("Admin", provider.rankName(player.asPlayer()));
            assertEquals("&bTAG ", provider.tag(player.asPlayer()));
            assertEquals("&c[Admin] ", provider.prefix(player.asPlayer()));
            assertEquals(ChatColor.YELLOW.toString(), provider.nameColor(player.asPlayer()));
            assertEquals("&7[S]", provider.suffix(player.asPlayer()));
            assertEquals(ChatColor.RED.toString(), provider.chatColor(player.asPlayer()));
            assertEquals(ChatColor.GOLD.toString(), provider.chatColor(player.asPlayer()));
        } finally {
            AquaCoreAPI.INSTANCE = old;
        }
    }

    @Test
    void basicProviderHandlesNullTagPrefixAndNameColor() {
        CoreAPI old = CoreAPI.plugin;
        try {
            CoreAPI plugin = new CoreAPI();
            RankManager ranks = mock(RankManager.class);
            TagManager tags = mock(TagManager.class);
            plugin.rankManager = ranks;
            plugin.tagManager = tags;
            CoreAPI.plugin = plugin;
            TestChatPlayer player = new TestChatPlayer("Player");
            when(ranks.getRank(player.getUniqueId())).thenReturn("Member");
            when(tags.getTagDisplay(player.getUniqueId())).thenReturn(null, "&aTAG");
            when(ranks.getRankPrefix(player.getUniqueId())).thenReturn(null, "&7");
            when(ranks.getRankColor(player.getUniqueId())).thenReturn(null, "&f");
            Chat_Basic provider = new Chat_Basic();

            assertEquals("Member", provider.rankName(player.asPlayer()));
            assertEquals("", provider.tag(player.asPlayer()));
            assertEquals("", provider.prefix(player.asPlayer()));
            assertEquals("", provider.nameColor(player.asPlayer()));
            assertEquals("", provider.suffix(player.asPlayer()));
            assertEquals("", provider.chatColor(player.asPlayer()));

            assertEquals("&aTAG", provider.tag(player.asPlayer()));
            assertEquals("&7", provider.prefix(player.asPlayer()));
            assertEquals("&f", provider.nameColor(player.asPlayer()));
        } finally {
            CoreAPI.plugin = old;
        }
    }

    @Test
    void hestiaProviderDelegatesRankFields() {
        HestiaAPI old = HestiaAPI.instance;
        try {
            HestiaAPI api = mock(HestiaAPI.class);
            TestChatPlayer player = new TestChatPlayer("Player");
            when(api.getRank(player.getUniqueId())).thenReturn("Rank");
            when(api.getTag(player.getUniqueId())).thenReturn("Tag");
            when(api.getRankPrefix(player.getUniqueId())).thenReturn("[Rank] ");
            when(api.getRankColor(player.getUniqueId())).thenReturn(ChatColor.GREEN);
            when(api.getRankSuffix(player.getUniqueId())).thenReturn("[S]");
            HestiaAPI.instance = api;
            Chat_HestiaCore provider = new Chat_HestiaCore();

            assertEquals("Rank", provider.rankName(player.asPlayer()));
            assertEquals("Tag", provider.tag(player.asPlayer()));
            assertEquals("[Rank] ", provider.prefix(player.asPlayer()));
            assertEquals(ChatColor.GREEN.toString(), provider.nameColor(player.asPlayer()));
            assertEquals("[S]", provider.suffix(player.asPlayer()));
            assertEquals("", provider.chatColor(player.asPlayer()));
        } finally {
            HestiaAPI.instance = old;
        }
    }

    @Test
    void nCoreHandlesNullValuesWithEmptyStrings() {
        NCoreAPI old = NCore.api;
        try {
            NCoreAPI api = new NCoreAPI();
            UseApi useApi = mock(UseApi.class);
            api.useApi = useApi;
            NCore.api = api;
            TestChatPlayer player = new TestChatPlayer("Player");
            when(useApi.getRank(player.getUniqueId())).thenReturn(null, "Mod");
            when(useApi.getTag(player.getUniqueId())).thenReturn(null, "Tag");
            when(useApi.getPrefix(player.getUniqueId())).thenReturn(null, "Pref");
            when(useApi.getNameColor(player.getUniqueId())).thenReturn(null, "Color");
            when(useApi.getSuffix(player.getUniqueId())).thenReturn(null, "Suf");
            Chat_NCore provider = new Chat_NCore();

            assertEquals("", provider.rankName(player.asPlayer()));
            assertEquals("", provider.tag(player.asPlayer()));
            assertEquals("", provider.prefix(player.asPlayer()));
            assertEquals("", provider.nameColor(player.asPlayer()));
            assertEquals("", provider.suffix(player.asPlayer()));
            assertEquals("", provider.chatColor(player.asPlayer()));

            assertEquals("Mod", provider.rankName(player.asPlayer()));
            assertEquals("Tag", provider.tag(player.asPlayer()));
            assertEquals("Pref", provider.prefix(player.asPlayer()));
            assertEquals("Color", provider.nameColor(player.asPlayer()));
            assertEquals("Suf", provider.suffix(player.asPlayer()));
        } finally {
            NCore.api = old;
        }
    }

    @Test
    void groupManagerProviderReadsWorldPermissions() {
        TestChatPlayer player = new TestChatPlayer("Player");
        try(TestChatBukkitServer server = TestChatBukkitServer.install()) {
            GroupManager groupManager = mock(GroupManager.class);
            WorldsHolder worldsHolder = mock(WorldsHolder.class);
            AnjoPermissionsHandler handler = mock(AnjoPermissionsHandler.class);
            when(server.pluginManager().getPlugin("GroupManager")).thenReturn(groupManager);
            when(groupManager.getWorldsHolder()).thenReturn(worldsHolder);
            when(worldsHolder.getWorldPermissions(player.asPlayer())).thenReturn(handler);
            when(handler.getGroup("Player")).thenReturn("Admin");
            when(handler.getUserPrefix("Player")).thenReturn("P");
            when(handler.getUserSuffix("Player")).thenReturn("S");
            Chat_GroupManager provider = new Chat_GroupManager();

            assertEquals("Admin", provider.rankName(player.asPlayer()));
            assertEquals("", provider.tag(player.asPlayer()));
            assertEquals("P", provider.prefix(player.asPlayer()));
            assertEquals("", provider.nameColor(player.asPlayer()));
            assertEquals("S", provider.suffix(player.asPlayer()));
            assertEquals("", provider.chatColor(player.asPlayer()));
        }
    }

    @Test
    void powerfulPermsProviderReadsPermissionPlayer() {
        TestChatPlayer player = new TestChatPlayer("Player");
        try(TestChatBukkitServer server = TestChatBukkitServer.install()) {
            PowerfulPerms plugin = mock(PowerfulPerms.class);
            PermissionManager manager = mock(PermissionManager.class);
            PermissionPlayer permissionPlayer = mock(PermissionPlayer.class);
            Group group = mock(Group.class);
            when(server.pluginManager().getPlugin("PowerfulPerms")).thenReturn(plugin);
            when(plugin.getPermissionManager()).thenReturn(manager);
            when(manager.getPermissionPlayer(player.getUniqueId())).thenReturn(permissionPlayer);
            when(permissionPlayer.getPrimaryGroup()).thenReturn(group);
            when(group.getName()).thenReturn("Mod");
            when(permissionPlayer.getPrefix()).thenReturn("P");
            when(permissionPlayer.getSuffix()).thenReturn("S");
            Chat_PowerfulPerms provider = new Chat_PowerfulPerms();

            assertEquals("Mod", provider.rankName(player.asPlayer()));
            assertEquals("", provider.tag(player.asPlayer()));
            assertEquals("P", provider.prefix(player.asPlayer()));
            assertEquals("", provider.nameColor(player.asPlayer()));
            assertEquals("S", provider.suffix(player.asPlayer()));
            assertEquals("", provider.chatColor(player.asPlayer()));
        }
    }

    @Test
    void zPermissionsProviderReadsService() {
        TestChatPlayer player = new TestChatPlayer("Player");
        try(TestChatBukkitServer server = TestChatBukkitServer.install()) {
            ZPermissionsService service = mock(ZPermissionsService.class);
            when(server.servicesManager().load(ZPermissionsService.class)).thenReturn(service);
            when(service.getPlayerPrimaryGroup(player.getUniqueId())).thenReturn("Mod");
            when(service.getPlayerPrefix(player.getUniqueId())).thenReturn("P");
            when(service.getPlayerSuffix(player.getUniqueId())).thenReturn("S");
            Chat_zPermissions provider = new Chat_zPermissions();

            assertEquals("Mod", provider.rankName(player.asPlayer()));
            assertEquals("", provider.tag(player.asPlayer()));
            assertEquals("P", provider.prefix(player.asPlayer()));
            assertEquals("", provider.nameColor(player.asPlayer()));
            assertEquals("S", provider.suffix(player.asPlayer()));
            assertEquals("", provider.chatColor(player.asPlayer()));
        }
    }

    @Test
    void luckPermsProviderReadsUserMetadataAndThrowsWithLegacyMessages() {
        TestChatPlayer player = new TestChatPlayer("Player");
        try(TestChatBukkitServer server = TestChatBukkitServer.install()) {
            final String[] prefix = new String[] {"&cP", null};
            final String[] suffix = new String[] {null, "&7S"};
            final int[] prefixCall = new int[] {0};
            final int[] suffixCall = new int[] {0};
            final User[] userHolder = new User[] {null};
            final Optional<QueryOptions>[] optionsHolder = new Optional[] {Optional.empty()};
            QueryOptions options = proxy(QueryOptions.class, (proxy, method, args) -> null);
            CachedMetaData metadata = proxy(CachedMetaData.class, (proxy, method, args) -> {
                if(method.getName().equals("getPrefix")) {
                    int index = Math.min(prefixCall[0]++, prefix.length - 1);
                    return prefix[index];
                }
                if(method.getName().equals("getSuffix")) {
                    int index = Math.min(suffixCall[0]++, suffix.length - 1);
                    return suffix[index];
                }
                return null;
            });
            CachedDataManager cachedData = proxy(CachedDataManager.class, (proxy, method, args) -> {
                if(method.getName().equals("getMetaData")) return metadata;
                return null;
            });
            User user = proxy(User.class, (proxy, method, args) -> {
                if(method.getName().equals("getPrimaryGroup")) return "Admin";
                if(method.getName().equals("getCachedData")) return cachedData;
                return null;
            });
            ContextManager contextManager = proxy(ContextManager.class, (proxy, method, args) -> {
                if(method.getName().equals("getQueryOptions")) return optionsHolder[0];
                return null;
            });
            UserManager userManager = proxy(UserManager.class, (proxy, method, args) -> {
                if(method.getName().equals("getUser")) return userHolder[0];
                return null;
            });
            LuckPerms luckPerms = proxy(LuckPerms.class, (proxy, method, args) -> {
                if(method.getName().equals("getUserManager")) return userManager;
                if(method.getName().equals("getContextManager")) return contextManager;
                return null;
            });
            when(server.servicesManager().load(LuckPerms.class)).thenReturn(luckPerms);
            Chat_LuckPerms provider = new Chat_LuckPerms();

            userHolder[0] = null;
            IllegalArgumentException missing = assertThrows(IllegalArgumentException.class,
                () -> provider.rankName(player.asPlayer()));
            assertEquals("LuckPerms user for Player could not be found", missing.getMessage());
            assertThrows(IllegalArgumentException.class,
                () -> provider.prefix(player.asPlayer()));

            userHolder[0] = user;
            optionsHolder[0] = Optional.empty();
            IllegalArgumentException context = assertThrows(IllegalArgumentException.class,
                () -> provider.prefix(player.asPlayer()));
            assertEquals("LuckPerms context of Player could not be loaded", context.getMessage());

            optionsHolder[0] = Optional.of(options);
            assertEquals("Admin", provider.rankName(player.asPlayer()));
            assertEquals("", provider.tag(player.asPlayer()));
            assertEquals("&cP", provider.prefix(player.asPlayer()));
            assertEquals("", provider.prefix(player.asPlayer()));
            assertEquals("", provider.suffix(player.asPlayer()));
            assertEquals("&7S", provider.suffix(player.asPlayer()));
            assertEquals("", provider.nameColor(player.asPlayer()));
            assertEquals("", provider.chatColor(player.asPlayer()));
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> T proxy(Class<T> type, java.lang.reflect.InvocationHandler handler) {
        return (T) java.lang.reflect.Proxy.newProxyInstance(type.getClassLoader(),
            new Class<?>[] {type}, (proxy, method, args) -> {
                if(method.getName().equals("equals")) return proxy == args[0];
                if(method.getName().equals("hashCode")) return System.identityHashCode(proxy);
                if(method.getName().equals("toString")) return type.getSimpleName() + "Proxy";
                return handler.invoke(proxy, method, args);
            });
    }

    @Test
    void allIntegrationProvidersImplementChatRanks() throws Exception {
        for(String name : new String[] {
            "Chat_AquaCore", "Chat_Atom", "Chat_Basic", "Chat_Chronium", "Chat_Core",
            "Chat_GroupManager", "Chat_HestiaCore", "Chat_LuckPerms", "Chat_mCore",
            "Chat_Mizu", "Chat_NCore", "Chat_PermissionsEx", "Chat_PowerfulPerms",
            "Chat_Spark", "Chat_UltraPermissions", "Chat_Zoom", "Chat_Zoot",
            "Chat_zPermissions"}) {
            Class<?> type = Class.forName("me.qiooip.lazarus.integration." + name);
            assertEquals(true, me.qiooip.lazarus.modules.chat.api.ChatRanks.class.isAssignableFrom(type));
            assertEquals(true, type.getDeclaredConstructor().getModifiers() > 0);
        }
    }
}
