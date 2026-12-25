package me.qiooip.lazarus.modules.recipes.support;

import me.qiooip.lazarus.modules.recipes.api.RecipesRegistrar;
import org.bukkit.Material;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class FakeRecipesRegistrar implements RecipesRegistrar {

    public final List<String> order = new ArrayList<>();
    public final List<ShapelessCall> shapeless = new ArrayList<>();
    public final List<ShapedCall> shaped = new ArrayList<>();

    @Override
    public void registerShapeless(Material result, int amount, List<Material> ingredients) {
        this.order.add("shapeless:" + result.name());
        this.shapeless.add(new ShapelessCall(result, amount, new ArrayList<>(ingredients)));
    }

    @Override
    public void registerShaped(Material result, int amount, String[] shape, char key, Material ingredient) {
        this.order.add("shaped:" + result.name());
        this.shaped.add(new ShapedCall(result, amount, shape.clone(), key, ingredient));
    }

    public static final class ShapelessCall {

        public final Material result;
        public final int amount;
        public final List<Material> ingredients;

        private ShapelessCall(Material result, int amount, List<Material> ingredients) {
            this.result = result;
            this.amount = amount;
            this.ingredients = ingredients;
        }
    }

    public static final class ShapedCall {

        public final Material result;
        public final int amount;
        public final String[] shape;
        public final char key;
        public final Material ingredient;

        private ShapedCall(Material result, int amount, String[] shape, char key, Material ingredient) {
            this.result = result;
            this.amount = amount;
            this.shape = shape;
            this.key = key;
            this.ingredient = ingredient;
        }
    }
}
