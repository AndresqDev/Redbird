package me.qiooip.lazarus.modules.salvage.bukkit;

import me.qiooip.lazarus.modules.salvage.api.SalvageMessage;
import me.qiooip.lazarus.modules.salvage.support.FakeSalvageDrops;
import me.qiooip.lazarus.modules.salvage.support.FakeSalvageItems;
import me.qiooip.lazarus.modules.salvage.support.FakeSalvageMessages;
import me.qiooip.lazarus.modules.salvage.support.FakeSalvageRandom;
import me.qiooip.lazarus.modules.salvage.support.FakeSalvageRecipes;
import me.qiooip.lazarus.modules.salvage.support.TestSalvagePlayer;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SalvageServiceTest {

    private FakeSalvageItems items;
    private FakeSalvageRecipes recipes;
    private FakeSalvageDrops drops;
    private FakeSalvageRandom random;
    private FakeSalvageMessages messages;
    private SalvageService service;
    private TestSalvagePlayer player;
    private ItemStack sword;

    @BeforeEach
    void setUp() {
        this.items = new FakeSalvageItems();
        this.recipes = new FakeSalvageRecipes();
        this.drops = new FakeSalvageDrops();
        this.random = new FakeSalvageRandom();
        this.messages = new FakeSalvageMessages()
            .put(SalvageMessage.SALVAGE_SALVAGED, "SALVAGED <item> <durability>")
            .put(SalvageMessage.SALVAGE_INGREDIENT_FORMAT, " <amount>x <material>");
        this.service = new SalvageService(this.items, this.recipes, this.drops, this.random,
            this.messages);
        this.player = new TestSalvagePlayer("Player");
        this.sword = mock(ItemStack.class);
        this.items.reference = mock(ItemStack.class);
        this.items.names.put(Material.IRON_SWORD, "IronSword");
        this.items.names.put(Material.DIAMOND, "Diamond");
        this.items.names.put(Material.STICK, "Stick");
        this.items.names.put(Material.ENCHANTED_BOOK, "EnchantedBook");
        when(this.sword.getType()).thenReturn(Material.IRON_SWORD);
        when(this.sword.getDurability()).thenReturn((short) 0);
        when(this.player.asPlayer().getItemInHand()).thenReturn(this.sword);
    }

    private ItemStack ingredient(Material material, int amount) {
        ItemStack item = mock(ItemStack.class);
        when(item.getType()).thenReturn(material);
        when(item.getAmount()).thenReturn(amount);
        return item;
    }

    @Test
    void noShapedRecipeReturnsWithoutRemovingOrMessaging() {
        this.recipes.ingredients = null;

        this.service.handleSalvage(this.player.asPlayer());

        assertEquals(Collections.singletonList(this.items.reference), this.recipes.references);
        assertEquals(Collections.singletonList(this.sword), this.items.cloned);
        assertTrue(this.items.removed.isEmpty());
        assertTrue(this.drops.items.isEmpty());
        assertTrue(this.player.messages().isEmpty());
        assertEquals(0, this.random.calls);
    }

    @Test
    void salvagesFullDurabilitySwordIntoIngredientsAndMessages() {
        when(this.sword.getDurability()).thenReturn((short) 0);
        this.recipes.ingredients = Arrays.asList(this.ingredient(Material.DIAMOND, 2), null,
            this.ingredient(Material.STICK, 1));

        this.service.handleSalvage(this.player.asPlayer());

        assertEquals(Collections.singletonList(this.player.asPlayer()), this.items.removed);
        assertEquals(Arrays.asList(Material.DIAMOND, Material.STICK), this.items.createdMaterials);
        assertEquals(Arrays.asList(2, 1), this.items.createdAmounts);
        assertEquals(2, this.drops.items.size());
        assertEquals(Collections.singletonList("SALVAGED IronSword 100.0"),
            this.player.messages().subList(0, 1));
        assertEquals(" 2x Diamond\n 1x Stick", this.player.messages().get(1));
        assertEquals(0, this.random.calls);
    }

    @Test
    void partialDurabilityRoundsAndClampsIngredientsAndFormatsPercentage() {
        when(this.sword.getDurability()).thenReturn((short) 50);
        this.recipes.ingredients = Arrays.asList(this.ingredient(Material.DIAMOND, 2),
            this.ingredient(Material.STICK, 1));

        this.service.handleSalvage(this.player.asPlayer());

        assertEquals(Arrays.asList(2, 1), this.items.createdAmounts);
        assertEquals("SALVAGED IronSword 80.0", this.player.messages().get(0));

        this.items.createdAmounts.clear();
        this.player.clearMessages();
        when(this.sword.getDurability()).thenReturn((short) 247);
        this.service.handleSalvage(this.player.asPlayer());
        assertEquals(Arrays.asList(1, 1), this.items.createdAmounts);
        assertEquals("SALVAGED IronSword 1.2", this.player.messages().get(0));
    }

    @Test
    void enchantedItemDropsBookWithSelectedEnchantmentAndMessageLine() {
        when(this.sword.getDurability()).thenReturn((short) 0);
        Map<Enchantment, Integer> enchants = new LinkedHashMap<>();
        enchants.put(Enchantment.DAMAGE_ALL, 2);
        enchants.put(Enchantment.DURABILITY, 3);
        when(this.sword.getEnchantments()).thenReturn(enchants);
        this.random.value = 1;
        this.recipes.ingredients = Arrays.asList(this.ingredient(Material.DIAMOND, 2));

        this.service.handleSalvage(this.player.asPlayer());

        assertEquals(1, this.random.calls);
        assertEquals(2, this.random.bound);
        assertEquals(Arrays.asList(Enchantment.DURABILITY), this.items.createdEnchantments);
        assertEquals(Arrays.asList(3), this.items.createdLevels);
        assertEquals(2, this.drops.items.size());
        assertEquals(" 2x Diamond\n 1x EnchantedBook", this.player.messages().get(1));
    }

    @Test
    void ingredientsOfSameMaterialAreSummedAndEnumeratedInMaterialOrder() {
        when(this.sword.getDurability()).thenReturn((short) 0);
        this.recipes.ingredients = Arrays.asList(this.ingredient(Material.STICK, 1),
            this.ingredient(Material.DIAMOND, 2), this.ingredient(Material.STICK, 1),
            this.ingredient(Material.DIAMOND, 1));

        this.service.handleSalvage(this.player.asPlayer());

        assertEquals(Arrays.asList(Material.DIAMOND, Material.STICK), this.items.createdMaterials);
        assertEquals(Arrays.asList(3, 2), this.items.createdAmounts);
        assertEquals(" 3x Diamond\n 2x Stick", this.player.messages().get(1));
    }

    @Test
    void messagesAndItemNamesAreReadLiveOnEachCall() {
        when(this.sword.getDurability()).thenReturn((short) 0);
        this.recipes.ingredients = Arrays.asList(this.ingredient(Material.DIAMOND, 2));

        this.service.handleSalvage(this.player.asPlayer());
        this.player.clearMessages();
        this.items.names.put(Material.IRON_SWORD, "RenamedSword");
        this.items.names.put(Material.DIAMOND, "RenamedDiamond");
        this.messages.put(SalvageMessage.SALVAGE_SALVAGED, "NEW <item> <durability>");
        this.messages.put(SalvageMessage.SALVAGE_INGREDIENT_FORMAT, "<amount> of <material>");
        this.service.handleSalvage(this.player.asPlayer());

        assertEquals("NEW RenamedSword 100.0", this.player.messages().get(0));
        assertEquals("2 of RenamedDiamond", this.player.messages().get(1));
    }
}
