package me.qiooip.lazarus.modules.salvage.compat;

import me.qiooip.lazarus.compat.lazarus.LegacySalvageRecipes;
import me.qiooip.lazarus.modules.salvage.support.TestBukkitServer;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.ShapelessRecipe;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LegacySalvageRecipesTest {

    @Test
    void returnsFirstShapedRecipeIngredientsOrNull() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            ItemStack reference = mock(ItemStack.class);
            ItemStack diamond = mock(ItemStack.class);
            ItemStack stick = mock(ItemStack.class);
            Recipe shapeless = mock(ShapelessRecipe.class);
            ShapedRecipe shaped = mock(ShapedRecipe.class);
            Map<Character, ItemStack> map = new LinkedHashMap<>();
            map.put('A', diamond);
            map.put('B', stick);
            when(shaped.getIngredientMap()).thenReturn(map);
            when(server.server().getRecipesFor(any(ItemStack.class)))
                .thenReturn(Arrays.asList(shapeless, shaped));
            LegacySalvageRecipes recipes = new LegacySalvageRecipes();

            List<ItemStack> ingredients = recipes.shapedRecipeIngredients(reference);

            assertEquals(Arrays.asList(diamond, stick), ingredients);

            when(server.server().getRecipesFor(any(ItemStack.class)))
                .thenReturn(new ArrayList<Recipe>());
            assertNull(recipes.shapedRecipeIngredients(reference));
        }
    }
}
