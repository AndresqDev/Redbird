package me.qiooip.lazarus.modules.factions.compat;

import com.google.gson.Gson;
import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyClaimsEconomy;
import me.qiooip.lazarus.compat.lazarus.LegacyClaimsGlass;
import me.qiooip.lazarus.compat.lazarus.LegacyClaimsJsonCodec;
import me.qiooip.lazarus.compat.lazarus.LegacyClaimsJsonFiles;
import me.qiooip.lazarus.compat.lazarus.LegacyClaimsMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyClaimsSettings;
import me.qiooip.lazarus.compat.lazarus.LegacySelectionMessages;
import me.qiooip.lazarus.compat.lazarus.LegacySelectionSettings;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.config.ConfigFile;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.claim.Claim;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.factions.claim.FactionMap;
import me.qiooip.lazarus.glass.GlassInfo;
import me.qiooip.lazarus.glass.GlassManager;
import me.qiooip.lazarus.glass.GlassManager.GlassType;
import me.qiooip.lazarus.modules.economy.api.EconomyApi;
import me.qiooip.lazarus.modules.factions.api.ClaimsApi;
import me.qiooip.lazarus.modules.factions.api.FactionMapApi;
import me.qiooip.lazarus.modules.factions.api.GlassApi;
import me.qiooip.lazarus.modules.factions.api.GlassKind;
import me.qiooip.lazarus.modules.factions.api.GlassVisual;
import me.qiooip.lazarus.modules.factions.api.SelectionApi;
import me.qiooip.lazarus.selection.Selection;
import me.qiooip.lazarus.selection.SelectionCheck;
import me.qiooip.lazarus.selection.SelectionManager;
import me.qiooip.lazarus.selection.SelectionType;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyClaimsGlassSelectionAdaptersTest {

    private Object previousLazarus;
    private Object previousClaimManager;

    @BeforeEach
    void setUp() throws Exception {
        this.previousLazarus = getStatic(Lazarus.class, "instance");
        this.previousClaimManager = getStatic(ClaimManager.class, "instance");
    }

    @AfterEach
    void tearDown() throws Exception {
        setStatic(Lazarus.class, "instance", this.previousLazarus);
        setStatic(ClaimManager.class, "instance", this.previousClaimManager);
    }

    @Test
    void claimsSettingsReadConfigFieldsLive() {
        int oldMap = Config.FACTION_MAP_RADIUS;
        int oldMin = Config.FACTION_MIN_CLAIM_SIZE;
        int oldMax = Config.FACTION_MAX_CLAIM_SIZE;
        int oldBuffer = Config.FACTION_CLAIM_BUFFER;
        double oldPrice = Config.FACTION_CLAIM_PRICE_PER_BLOCK;
        double oldMultiplier = Config.FACTION_UNCLAIM_PRICE_MULTIPLIER;
        boolean oldMust = Config.FACTION_CLAIMS_MUST_BE_CONNECTED;
        boolean oldRoads = Config.FACTION_CLAIM_BUFFER_IGNORE_ROADS;
        Map<World.Environment, Integer> oldWarzone = Config.WARZONE_RADIUS;
        try {
            Config.FACTION_MAP_RADIUS = 11;
            Config.FACTION_MIN_CLAIM_SIZE = 3;
            Config.FACTION_MAX_CLAIM_SIZE = 42;
            Config.FACTION_CLAIM_BUFFER = 7;
            Config.FACTION_CLAIM_PRICE_PER_BLOCK = 1.25D;
            Config.FACTION_UNCLAIM_PRICE_MULTIPLIER = 0.25D;
            Config.FACTION_CLAIMS_MUST_BE_CONNECTED = false;
            Config.FACTION_CLAIM_BUFFER_IGNORE_ROADS = false;
            Config.WARZONE_RADIUS = new EnumMap<>(World.Environment.class);
            Config.WARZONE_RADIUS.put(World.Environment.NORMAL, 55);
            LegacyClaimsSettings settings = new LegacyClaimsSettings();
            assertEquals(11, settings.mapRadius());
            assertEquals(3, settings.minClaimSize());
            assertEquals(42, settings.maxClaimSize());
            assertEquals(7, settings.claimBuffer());
            assertEquals(1.25D, settings.claimPricePerBlock());
            assertEquals(0.25D, settings.unclaimPriceMultiplier());
            assertFalse(settings.claimsMustBeConnected());
            assertFalse(settings.claimBufferIgnoreRoads());
            assertEquals(55, settings.warzoneRadius(World.Environment.NORMAL));
            Config.FACTION_MAP_RADIUS = 12;
            assertEquals(12, settings.mapRadius());
        } finally {
            Config.FACTION_MAP_RADIUS = oldMap;
            Config.FACTION_MIN_CLAIM_SIZE = oldMin;
            Config.FACTION_MAX_CLAIM_SIZE = oldMax;
            Config.FACTION_CLAIM_BUFFER = oldBuffer;
            Config.FACTION_CLAIM_PRICE_PER_BLOCK = oldPrice;
            Config.FACTION_UNCLAIM_PRICE_MULTIPLIER = oldMultiplier;
            Config.FACTION_CLAIMS_MUST_BE_CONNECTED = oldMust;
            Config.FACTION_CLAIM_BUFFER_IGNORE_ROADS = oldRoads;
            Config.WARZONE_RADIUS = oldWarzone;
        }
    }

    @Test
    void claimsAndSelectionMessagesReadLanguageFieldsLive() {
        String oldPrefix = Language.FACTION_PREFIX;
        String oldWarzone = Language.FACTIONS_CLAIM_CANNOT_CLAIM_WARZONE;
        String oldRefund = Language.FACTIONS_UNCLAIM_CLAIM_MONEY_REFUNDED;
        String oldMap = Language.FACTIONS_MAP_DISABLED;
        String oldPrefix2 = Language.PREFIX;
        String oldOne = Language.SELECTION_LOCATION_ONE_SET;
        String oldTwo = Language.SELECTION_LOCATION_TWO_SET;
        try {
            Language.FACTION_PREFIX = "FP";
            Language.FACTIONS_CLAIM_CANNOT_CLAIM_WARZONE = "war";
            Language.FACTIONS_UNCLAIM_CLAIM_MONEY_REFUNDED = "ref";
            Language.FACTIONS_MAP_DISABLED = "map";
            Language.PREFIX = "P";
            Language.SELECTION_LOCATION_ONE_SET = "one";
            Language.SELECTION_LOCATION_TWO_SET = "two";
            LegacyClaimsMessages messages = new LegacyClaimsMessages();
            assertEquals("FP", messages.factionPrefix());
            assertEquals("war", messages.claimCannotClaimWarzone());
            assertEquals("ref", messages.unclaimClaimMoneyRefunded());
            assertEquals("map", messages.mapDisabled());
            Language.FACTION_PREFIX = "FP2";
            assertEquals("FP2", messages.factionPrefix());
            LegacySelectionMessages selectionMessages = new LegacySelectionMessages();
            assertEquals("P", selectionMessages.prefix());
            assertEquals("one", selectionMessages.locationOneSet());
            assertEquals("two", selectionMessages.locationTwoSet());
            Language.SELECTION_LOCATION_TWO_SET = "changed";
            assertEquals("changed", selectionMessages.locationTwoSet());
        } finally {
            Language.FACTION_PREFIX = oldPrefix;
            Language.FACTIONS_CLAIM_CANNOT_CLAIM_WARZONE = oldWarzone;
            Language.FACTIONS_UNCLAIM_CLAIM_MONEY_REFUNDED = oldRefund;
            Language.FACTIONS_MAP_DISABLED = oldMap;
            Language.PREFIX = oldPrefix2;
            Language.SELECTION_LOCATION_ONE_SET = oldOne;
            Language.SELECTION_LOCATION_TWO_SET = oldTwo;
        }
    }

    @Test
    void selectionSettingsReadConfigFileKeysLive() throws Exception {
        Lazarus lazarus = mock(Lazarus.class);
        ConfigFile config = mock(ConfigFile.class);
        when(lazarus.getConfig()).thenReturn(config);
        when(config.getString("CLAIM_WAND.MATERIAL_ID")).thenReturn("294:0");
        when(config.getString("CLAIM_WAND.NAME")).thenReturn("Name");
        when(config.getStringList("CLAIM_WAND.LORE")).thenReturn(Arrays.asList("a", "b"));
        setStatic(Lazarus.class, "instance", lazarus);
        LegacySelectionSettings settings = new LegacySelectionSettings();

        assertEquals("294:0", settings.wandMaterial("CLAIM"));
        assertEquals("Name", settings.wandName("CLAIM"));
        assertEquals(Arrays.asList("a", "b"), settings.wandLore("CLAIM"));
        when(config.getString("SELECTION_WAND.MATERIAL_ID")).thenReturn("280:0");
        assertEquals("280:0", settings.wandMaterial("SELECTION"));
    }

    @Test
    void claimsGlassAdapterDelegatesWithLegacyGlassInfoAndFilter() throws Exception {
        Lazarus lazarus = mock(Lazarus.class);
        GlassManager glassManager = mock(GlassManager.class);
        when(lazarus.getGlassManager()).thenReturn(glassManager);
        setStatic(Lazarus.class, "instance", lazarus);
        Player player = mock(Player.class);
        World world = mock(World.class);
        Location location = new Location(world, 1.5D, 64D, 2.5D);
        LegacyClaimsGlass adapter = new LegacyClaimsGlass();

        adapter.generateSelectionPillar(player, location, Material.DIAMOND_BLOCK, (byte) 5);

        ArgumentCaptor<GlassInfo> infoCaptor = ArgumentCaptor.forClass(GlassInfo.class);
        verify(glassManager).generateGlassVisual(eq(player), infoCaptor.capture());
        GlassInfo info = infoCaptor.getValue();
        assertEquals(GlassType.CLAIM_SELECTION, info.getType());
        assertEquals(location, info.getLocation());
        assertEquals(Material.DIAMOND_BLOCK, info.getMaterial());
        assertEquals((byte) 5, info.getData());

        adapter.clearSelectionVisuals(player);
        verify(glassManager).clearGlassVisuals(player, GlassType.CLAIM_SELECTION);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<Predicate<GlassInfo>> predicateCaptor = ArgumentCaptor.forClass(Predicate.class);
        adapter.clearSelectionVisualsAt(player, location);
        verify(glassManager).clearGlassVisuals(eq(player), eq(GlassType.CLAIM_SELECTION), predicateCaptor.capture());
        Predicate<GlassInfo> predicate = predicateCaptor.getValue();
        assertTrue(predicate.test(new GlassInfo(GlassType.CLAIM_SELECTION,
            new Location(world, 1.5D, 10D, 2.5D), Material.AIR, (byte) 0)));
        assertFalse(predicate.test(new GlassInfo(GlassType.CLAIM_SELECTION,
            new Location(world, 9.5D, 64D, 2.5D), Material.AIR, (byte) 0)));

        adapter.generateMapPillar(player, location, Material.GOLD_ORE, (byte) 14);
        ArgumentCaptor<GlassInfo> mapCaptor = ArgumentCaptor.forClass(GlassInfo.class);
        verify(glassManager, org.mockito.Mockito.times(2)).generateGlassVisual(eq(player), mapCaptor.capture());
        assertTrue(mapCaptor.getAllValues().stream().anyMatch(value -> value.getType() == GlassType.CLAIM_MAP));
        adapter.clearMapVisuals(player);
        verify(glassManager).clearGlassVisuals(player, GlassType.CLAIM_MAP);
    }

    @Test
    void claimsEconomyAdapterDelegatesToEconomyManager() throws Exception {
        Lazarus lazarus = mock(Lazarus.class);
        EconomyApi economy = mock(EconomyApi.class);
        when(lazarus.getEconomyManager()).thenReturn(economy);
        setStatic(Lazarus.class, "instance", lazarus);
        OfflinePlayer offline = mock(OfflinePlayer.class);

        new LegacyClaimsEconomy().addBalance(offline, 42);

        verify(economy).addBalance(offline, 42);
    }

    @Test
    void claimsJsonFilesAndCodecRoundTripClaims(@TempDir Path tempDir) throws Exception {
        Path factions = tempDir.resolve("factions");
        LegacyClaimsJsonFiles files = new LegacyClaimsJsonFiles(factions.toFile());
        assertNull(files.readClaims());
        files.writeClaims("[{\"worldName\":\"world\"}]");
        assertEquals("[{\"worldName\":\"world\"}]", files.readClaims());
        assertTrue(Files.exists(factions.resolve("claims.json")));

        Gson gson = new Gson();
        LegacyClaimsJsonCodec codec = new LegacyClaimsJsonCodec(() -> gson);
        Claim claim = new Claim();
        UUID owner = UUID.randomUUID();
        claim.setOwnerId(owner);
        claim.setWorldName("world");
        claim.setMinX(1);
        claim.setMaxX(5);
        claim.setMinZ(2);
        claim.setMaxZ(6);
        String encoded = codec.encodeClaims(Collections.singletonList(claim));
        assertTrue(!encoded.contains("id"));
        List<Claim> decoded = codec.decodeClaims(encoded);
        assertEquals(1, decoded.size());
        assertEquals(owner, decoded.get(0).getOwnerId());
        assertEquals(5, decoded.get(0).getMaxX());
    }

    @Test
    void claimManagerFacadeDelegatesToClaimsApiAndSetsInstance() {
        ClaimsApi api = mock(ClaimsApi.class);
        FactionMapApi mapApi = mock(FactionMapApi.class);
        when(api.getFactionMap()).thenReturn(mapApi);
        Claim claim = mock(Claim.class);
        Player player = mock(Player.class);
        when(api.getClaims()).thenReturn(Collections.singletonList(claim));

        ClaimManager facade = new ClaimManager(api);

        assertSame(facade, ClaimManager.getInstance());
        assertSame(claim, facade.getClaims().get(0));
        facade.getFactionMap().showFactionMap(player);
        verify(mapApi).showFactionMap(player);
        facade.getFactionMap().removeFromMapUsers(player);
        verify(mapApi).removeFromMapUsers(player);
        facade.getFactionMap().disable();
        verify(mapApi).disable();
        facade.saveClaims(true);
        verify(api).saveClaims(true);
        facade.deleteAllPlayerFactionClaims();
        verify(api).deleteAllPlayerFactionClaims();
        facade.disable();
        verify(api).disable();
    }

    @Test
    void glassManagerFacadeTranslatesLegacyAndModuleModels() {
        GlassApi api = mock(GlassApi.class);
        Player player = mock(Player.class);
        Location location = new Location(mock(World.class), 1.5D, 64D, 2.5D);
        GlassVisual visual = new GlassVisual(GlassKind.CLAIM_WALL, location, Material.STAINED_GLASS, (byte) 14);
        when(api.getGlassAt(player, location)).thenReturn(visual);
        GlassManager facade = new GlassManager(api);

        GlassInfo info = facade.getGlassAt(player, location);
        assertEquals(GlassType.CLAIM_WALL, info.getType());
        assertEquals(location, info.getLocation());
        assertEquals(Material.STAINED_GLASS, info.getMaterial());
        assertEquals((byte) 14, info.getData());

        facade.generateGlassVisual(player, new GlassInfo(GlassType.CLAIM_SELECTION,
            location, Material.DIAMOND_BLOCK, (byte) 5));
        ArgumentCaptor<GlassVisual> visualCaptor = ArgumentCaptor.forClass(GlassVisual.class);
        verify(api).generateGlassVisual(eq(player), visualCaptor.capture());
        assertEquals(GlassKind.CLAIM_SELECTION, visualCaptor.getValue().getKind());
        assertEquals(Material.DIAMOND_BLOCK, visualCaptor.getValue().getMaterial());
        assertEquals((byte) 5, visualCaptor.getValue().getData());

        facade.clearGlassVisuals(player, GlassType.CLAIM_MAP);
        verify(api).clearGlassVisuals(player, GlassKind.CLAIM_MAP);
        facade.onPlayerQuit(new org.bukkit.event.player.PlayerQuitEvent(player, "quit"));
        verify(api).clearGlassInfo(player);
        facade.disable();
        verify(api).disable();
    }

    @Test
    void selectionManagerFacadeDelegatesToSelectionApi() {
        SelectionApi api = mock(SelectionApi.class);
        Player player = mock(Player.class);
        Selection selection = mock(Selection.class);
        SelectionCheck check = (selectionValue, checkedPlayer, block) -> true;
        when(api.getSelection(player)).thenReturn(selection);
        SelectionManager facade = new SelectionManager(api);

        assertSame(selection, facade.getSelection(player));
        facade.toggleSelectionProcess(player, SelectionType.CLAIM, check);
        verify(api).toggleSelectionProcess(player, SelectionType.CLAIM, check);
        facade.removeSelectionProcess(player);
        verify(api).removeSelectionProcess(player);
        facade.disable();
        verify(api).disable();
        facade.onPlayerLeaveFaction(null);
        verify(api).onPlayerLeaveFaction(null);
    }

    @Test
    void facadesHaveNoAutoAttachedConstructorsAndLegacyMongoBootstrapIsRemoved() {
        assertThrows(NoSuchMethodException.class, () -> ClaimManager.class.getDeclaredConstructor());
        assertThrows(NoSuchMethodException.class, () -> GlassManager.class.getDeclaredConstructor());
        assertThrows(NoSuchMethodException.class, () -> SelectionManager.class.getDeclaredConstructor());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.database.impl.MongoClaimManager"));
    }

    private static Object getStatic(Class<?> type, String name) throws Exception {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field.get(null);
    }

    private static void setStatic(Class<?> type, String name, Object value) throws Exception {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        field.set(null, value);
    }
}
