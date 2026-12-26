package me.qiooip.lazarus.tab;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyDisplayWiring;
import me.qiooip.lazarus.factions.event.FactionDisbandEvent;
import me.qiooip.lazarus.factions.event.FactionRenameEvent;
import me.qiooip.lazarus.factions.event.PlayerJoinFactionEvent;
import me.qiooip.lazarus.factions.event.PlayerLeaveFactionEvent;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.display.TabModule;
import me.qiooip.lazarus.modules.display.tab.TabService;
import me.qiooip.lazarus.tab.task.TabUpdater;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Objects;

public class TabManager implements Listener {

    public static final String VALUE = "eyJ0aW1lc3RhbXAiOjE0MTEyNjg3OTI3NjUsInByb2ZpbGVJZCI6IjNmYmVjN2RkMGE1ZjQwYmY5ZDExODg1YTU0NTA3MTEyIiwicHJvZmlsZU5hbWUiOiJsYXN0X3VzZXJuYW1lIiwidGV4dHVyZXMiOnsiU0tJTiI6eyJ1cmwiOiJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzg0N2I1Mjc5OTg0NjUxNTRhZDZjMjM4YTFlM2MyZGQzZTMyOTY1MzUyZTNhNjRmMzZlMTZhOTQwNWFiOCJ9fX0=";
    public static final String SIGNATURE = "u8sG8tlbmiekrfAdQjy4nXIcCfNdnUZzXSx9BE1X5K27NiUvE1dDNIeBBSPdZzQG1kHGijuokuHPdNi/KXHZkQM7OJ4aCu5JiUoOY28uz3wZhW4D+KG3dH4ei5ww2KwvjcqVL7LFKfr/ONU5Hvi7MIIty1eKpoGDYpWj3WjnbN4ye5Zo88I2ZEkP1wBw2eDDN4P3YEDYTumQndcbXFPuRRTntoGdZq3N5EBKfDZxlw4L3pgkcSLU5rWkd5UH4ZUOHAP/VaJ04mpFLsFXzzdU4xNZ5fthCwxwVBNLtHRWO26k/qcVBzvEXtKGFJmxfLGCzXScET/OjUBak/JEkkRG2m+kpmBMgFRNtjyZgQ1w08U6HHnLTiAiio3JswPlW5v56pGWRHQT5XWSkfnrXDalxtSmPnB5LmacpIImKgL8V9wLnWvBzI7SHjlyQbbgd+kUOkLlu7+717ySDEJwsFJekfuR6N/rpcYgNZYrxDwe4w57uDPlwNL6cJPfNUHV7WEbIU1pMgxsxaXe8WSvV87qLsR7H06xocl2C0JFfe2jZR4Zh3k9xzEnfCeFKBgGb4lrOWBu1eDWYgtKV67M2Y+B3W5pjuAjwAxn0waODtEn/3jKPbc/sxbPvljUCw65X+ok0UUN1eOwXV5l2EGzn05t3Yhwq19/GxARg63ISGE8CKw=";

    private static TabManager instance;

    private final TabModule module;
    private final TabService service;

    public TabManager() {
        this(LegacyDisplayWiring.createTabModule(Lazarus.getInstance()));
        this.module.start();
    }

    public TabManager(TabModule module) {
        this.module = Objects.requireNonNull(module, "module");
        this.service = module.service();
        instance = this;
    }

    public static TabManager attach(TabModule module) {
        return new TabManager(module);
    }

    public static TabManager getInstance() {
        return instance;
    }

    public void disable() {
        this.module.stop();
    }

    public void setUpdater(TabUpdater tabUpdater) {
        this.service.setUpdater(tabUpdater);
    }

    public TabUpdater getUpdater() {
        return this.service.getUpdater();
    }

    public void loadTab(Player player) {
        this.service.loadTab(player);
    }

    public void removeTab(Player player) {
        this.service.removeTab(player);
    }

    public PlayerTab getTab(Player player) {
        return this.service.getTab(player);
    }

    public void registerTabModule(me.qiooip.lazarus.tab.module.TabModule tabModule) {
        this.service.registerTabModule(tabModule);
    }

    public void updateFactionPlayerList(PlayerFaction faction) {
        this.service.updateFactionPlayerList(faction);
    }

    @EventHandler(ignoreCancelled = true)
    public void onFactionRename(FactionRenameEvent event) {
        this.service.onFactionRename(event);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerJoinFaction(PlayerJoinFactionEvent event) {
        this.service.onPlayerJoinFaction(event);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerLeaveFaction(PlayerLeaveFactionEvent event) {
        this.service.onPlayerLeaveFaction(event);
    }

    @EventHandler(ignoreCancelled = true)
    public void onFactionDisband(FactionDisbandEvent event) {
        this.service.onFactionDisband(event);
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        this.service.onPlayerJoin(event);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        this.service.onPlayerQuit(event);
    }
}
