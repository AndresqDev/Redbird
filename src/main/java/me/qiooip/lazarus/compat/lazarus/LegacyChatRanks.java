package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.integration.Chat_AquaCore;
import me.qiooip.lazarus.integration.Chat_Atom;
import me.qiooip.lazarus.integration.Chat_Basic;
import me.qiooip.lazarus.integration.Chat_Chronium;
import me.qiooip.lazarus.integration.Chat_Core;
import me.qiooip.lazarus.integration.Chat_GroupManager;
import me.qiooip.lazarus.integration.Chat_HestiaCore;
import me.qiooip.lazarus.integration.Chat_LuckPerms;
import me.qiooip.lazarus.integration.Chat_Mizu;
import me.qiooip.lazarus.integration.Chat_NCore;
import me.qiooip.lazarus.integration.Chat_PermissionsEx;
import me.qiooip.lazarus.integration.Chat_PowerfulPerms;
import me.qiooip.lazarus.integration.Chat_Spark;
import me.qiooip.lazarus.integration.Chat_UltraPermissions;
import me.qiooip.lazarus.integration.Chat_Zoom;
import me.qiooip.lazarus.integration.Chat_Zoot;
import me.qiooip.lazarus.integration.Chat_mCore;
import me.qiooip.lazarus.integration.Chat_zPermissions;
import me.qiooip.lazarus.modules.chat.api.ChatRanks;
import me.qiooip.lazarus.modules.chat.bukkit.EmptyChatRanks;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

public final class LegacyChatRanks implements ChatRanks {

    private final ChatRanks delegate;

    public LegacyChatRanks() {
        this(Bukkit.getPluginManager(), defaultProviders());
    }

    public LegacyChatRanks(PluginManager pluginManager) {
        this(pluginManager, defaultProviders());
    }

    public LegacyChatRanks(PluginManager pluginManager, Map<String, Supplier<ChatRanks>> providers) {
        this.delegate = select(pluginManager, providers);
    }

    public static Map<String, Supplier<ChatRanks>> defaultProviders() {
        Map<String, Supplier<ChatRanks>> providers = new LinkedHashMap<>();
        providers.put("AquaCore", Chat_AquaCore::new);
        providers.put("AtomAPI", Chat_Atom::new);
        providers.put("Chronium", Chat_Chronium::new);
        providers.put("CoreAPI", Chat_Basic::new);
        providers.put("Core", Chat_Core::new);
        providers.put("GroupManager", Chat_GroupManager::new);
        providers.put("HestiaCore", Chat_HestiaCore::new);
        providers.put("LuckPerms", Chat_LuckPerms::new);
        providers.put("mCore", Chat_mCore::new);
        providers.put("MizuAPI", Chat_Mizu::new);
        providers.put("NCore", Chat_NCore::new);
        providers.put("PermissionsEx", Chat_PermissionsEx::new);
        providers.put("PowerfulPerms", Chat_PowerfulPerms::new);
        providers.put("Spark", Chat_Spark::new);
        providers.put("UltraPermissions", Chat_UltraPermissions::new);
        providers.put("Zoom", Chat_Zoom::new);
        providers.put("Zoot", Chat_Zoot::new);
        providers.put("zPermissions", Chat_zPermissions::new);
        return providers;
    }

    private static ChatRanks select(PluginManager pluginManager, Map<String, Supplier<ChatRanks>> providers) {
        for(Map.Entry<String, Supplier<ChatRanks>> entry : providers.entrySet()) {
            if(pluginManager.isPluginEnabled(entry.getKey())) {
                return entry.getValue().get();
            }
        }

        return new EmptyChatRanks();
    }

    @Override
    public String rankName(Player player) {
        return this.delegate.rankName(player);
    }

    @Override
    public String tag(Player player) {
        return this.delegate.tag(player);
    }

    @Override
    public String prefix(Player player) {
        return this.delegate.prefix(player);
    }

    @Override
    public String nameColor(Player player) {
        return this.delegate.nameColor(player);
    }

    @Override
    public String suffix(Player player) {
        return this.delegate.suffix(player);
    }

    @Override
    public String chatColor(Player player) {
        return this.delegate.chatColor(player);
    }
}
