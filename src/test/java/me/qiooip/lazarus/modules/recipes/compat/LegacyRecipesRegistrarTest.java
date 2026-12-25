package me.qiooip.lazarus.modules.recipes.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyRecipesRegistrar;
import me.qiooip.lazarus.modules.recipes.support.TestBukkitServer;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.ShapelessRecipe;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class LegacyRecipesRegistrarTest {

    @Test
    void registersShapelessAndShapedRecipesThroughBukkit() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            LegacyRecipesRegistrar registrar = new LegacyRecipesRegistrar();

            registrar.registerShapeless(Material.SPECKLED_MELON, 1,
                Arrays.asList(Material.MELON, Material.GOLD_NUGGET));
            registrar.registerShaped(Material.CHAINMAIL_HELMET, 1,
                new String[]{"AAA", "A A", "   "}, 'A', Material.IRON_FENCE);

            ArgumentCaptor<Recipe> captor = ArgumentCaptor.forClass(Recipe.class);
            verify(server.server(), times(2)).addRecipe(captor.capture());
            List<Recipe> recipes = captor.getAllValues();
            ShapelessRecipe shapeless = (ShapelessRecipe) recipes.get(0);
            assertEquals(Material.SPECKLED_MELON, shapeless.getResult().getType());
            assertEquals(1, shapeless.getResult().getAmount());
            assertEquals(Material.MELON, shapeless.getIngredientList().get(0).getType());
            assertEquals(Material.GOLD_NUGGET, shapeless.getIngredientList().get(1).getType());
            ShapedRecipe shaped = (ShapedRecipe) recipes.get(1);
            assertEquals(Material.CHAINMAIL_HELMET, shaped.getResult().getType());
            assertEquals(1, shaped.getResult().getAmount());
            assertEquals("AAA", shaped.getShape()[0]);
            assertEquals("A A", shaped.getShape()[1]);
            assertEquals("   ", shaped.getShape()[2]);
            ItemStack ingredient = shaped.getIngredientMap().get('A');
            assertEquals(Material.IRON_FENCE, ingredient.getType());
        }
    }
}
