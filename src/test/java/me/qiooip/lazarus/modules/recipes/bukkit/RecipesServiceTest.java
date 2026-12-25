package me.qiooip.lazarus.modules.recipes.bukkit;

import me.qiooip.lazarus.modules.recipes.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.recipes.support.FakeRecipesRegistrar;
import me.qiooip.lazarus.modules.recipes.support.FakeRecipesSettings;
import me.qiooip.lazarus.modules.recipes.support.FakeRecipesUpdater;
import org.bukkit.Material;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RecipesServiceTest {

    private FakeRecipesSettings settings;
    private FakeRecipesRegistrar registrar;
    private FakeRecipesUpdater updater;
    private FakeListenerRegistrar listeners;
    private RecipesService service;

    @BeforeEach
    void setUp() {
        this.settings = new FakeRecipesSettings();
        this.registrar = new FakeRecipesRegistrar();
        this.updater = new FakeRecipesUpdater();
        this.listeners = new FakeListenerRegistrar();
        this.service = new RecipesService(this.settings, this.registrar, this.updater, this.listeners);
    }

    @AfterEach
    void tearDown() {
        this.service.stop();
    }

    private Recipe recipe(Material resultType) {
        Recipe recipe = mock(Recipe.class);
        ItemStack result = mock(ItemStack.class);
        when(result.getType()).thenReturn(resultType);
        when(recipe.getResult()).thenReturn(result);
        return recipe;
    }

    private CraftItemEvent craft(Recipe recipe, HumanEntity who) {
        InventoryView view = mock(InventoryView.class);
        when(view.getPlayer()).thenReturn(who);
        when(view.getTopInventory()).thenReturn(mock(Inventory.class));
        when(view.getBottomInventory()).thenReturn(mock(Inventory.class));
        return new CraftItemEvent(recipe, view, InventoryType.SlotType.RESULT, 0,
            ClickType.LEFT, InventoryAction.PICKUP_ALL);
    }

    @Test
    void startStopRegisterUnregisterOnceAndListenerFailure() {
        this.settings.glisteringMelon = false;
        this.settings.chainArmor = false;

        this.service.start();
        assertEquals(Collections.singletonList(this.service), this.listeners.registered);
        this.service.stop();
        assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
        this.service.stop();
        assertEquals(1, this.listeners.unregistered.size());

        FakeListenerRegistrar failedListeners = new FakeListenerRegistrar();
        failedListeners.failOnRegisterCall = 0;
        RecipesService failed = new RecipesService(this.settings, this.registrar,
            this.updater, failedListeners);
        try {
            failed.start();
        } catch(IllegalStateException ignored) {
        }
        failed.stop();
        assertTrue(failedListeners.registered.isEmpty());
        assertTrue(failedListeners.unregistered.isEmpty());
    }

    @Test
    void startRegistersChainArmorInOrderThenMelonThenListener() {
        this.settings.chainArmorMaterial = Material.IRON_FENCE;

        this.service.start();

        assertEquals(Arrays.asList("shaped:CHAINMAIL_HELMET", "shaped:CHAINMAIL_CHESTPLATE",
            "shaped:CHAINMAIL_LEGGINGS", "shaped:CHAINMAIL_BOOTS", "shapeless:SPECKLED_MELON"),
            this.registrar.order);
        assertEquals(4, this.registrar.shaped.size());
        assertEquals(1, this.registrar.shapeless.size());
        assertEquals("AAA", this.registrar.shaped.get(0).shape[0]);
        assertEquals("A A", this.registrar.shaped.get(0).shape[1]);
        assertEquals("   ", this.registrar.shaped.get(0).shape[2]);
        assertEquals("A A", this.registrar.shaped.get(1).shape[0]);
        assertEquals("AAA", this.registrar.shaped.get(1).shape[1]);
        assertEquals("AAA", this.registrar.shaped.get(1).shape[2]);
        assertEquals("AAA", this.registrar.shaped.get(2).shape[0]);
        assertEquals("A A", this.registrar.shaped.get(2).shape[1]);
        assertEquals("A A", this.registrar.shaped.get(2).shape[2]);
        assertEquals("   ", this.registrar.shaped.get(3).shape[0]);
        assertEquals("A A", this.registrar.shaped.get(3).shape[1]);
        assertEquals("A A", this.registrar.shaped.get(3).shape[2]);
        for(FakeRecipesRegistrar.ShapedCall call : this.registrar.shaped) {
            assertEquals(1, call.amount);
            assertEquals('A', call.key);
            assertEquals(Material.IRON_FENCE, call.ingredient);
        }
        FakeRecipesRegistrar.ShapelessCall melon = this.registrar.shapeless.get(0);
        assertEquals(Material.SPECKLED_MELON, melon.result);
        assertEquals(1, melon.amount);
        assertEquals(Arrays.asList(Material.MELON, Material.GOLD_NUGGET), melon.ingredients);
        assertEquals(Collections.singletonList(this.service), this.listeners.registered);
    }

    @Test
    void flagsDisableRecipesIndependently() {
        this.settings.chainArmor = false;
        this.service.start();
        assertEquals(Collections.singletonList("shapeless:SPECKLED_MELON"), this.registrar.order);
        this.service.stop();

        this.settings.chainArmor = true;
        this.settings.glisteringMelon = false;
        this.registrar.order.clear();
        this.service.start();
        assertEquals(Arrays.asList("shaped:CHAINMAIL_HELMET", "shaped:CHAINMAIL_CHESTPLATE",
            "shaped:CHAINMAIL_LEGGINGS", "shaped:CHAINMAIL_BOOTS"), this.registrar.order);
        this.service.stop();

        this.registrar.order.clear();
        this.registrar.shaped.clear();
        this.registrar.shapeless.clear();
        this.settings.chainArmor = false;
        this.service.start();
        assertTrue(this.registrar.order.isEmpty());
        assertTrue(this.registrar.shaped.isEmpty());
        assertTrue(this.registrar.shapeless.isEmpty());
    }

    @Test
    void craftMelonByPlayerCallsUpdaterWithoutCancelling() {
        Player player = mock(Player.class);
        CraftItemEvent event = this.craft(this.recipe(Material.SPECKLED_MELON), player);

        this.service.onCraftItem(event);

        assertFalse(event.isCancelled());
        assertEquals(Collections.singletonList(player), this.updater.updated);
    }

    @Test
    void craftOtherResultOrNonPlayerIsIgnored() {
        Player player = mock(Player.class);
        this.service.onCraftItem(this.craft(this.recipe(Material.APPLE), player));
        HumanEntity human = mock(HumanEntity.class);
        this.service.onCraftItem(this.craft(this.recipe(Material.SPECKLED_MELON), human));

        assertTrue(this.updater.updated.isEmpty());
    }

    @Test
    void eventHandlerAnnotationMatchesLegacy() throws Exception {
        Method method = RecipesService.class.getMethod("onCraftItem", CraftItemEvent.class);
        EventHandler annotation = method.getAnnotation(EventHandler.class);

        assertEquals(true, annotation.ignoreCancelled());
        assertEquals(EventPriority.NORMAL, annotation.priority());
    }
}
