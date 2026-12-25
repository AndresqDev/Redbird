package me.qiooip.lazarus.modules.salvage.bukkit;

import com.google.common.collect.Iterables;
import me.qiooip.lazarus.modules.salvage.api.SalvageApi;
import me.qiooip.lazarus.modules.salvage.api.SalvageDrops;
import me.qiooip.lazarus.modules.salvage.api.SalvageItems;
import me.qiooip.lazarus.modules.salvage.api.SalvageMessage;
import me.qiooip.lazarus.modules.salvage.api.SalvageMessages;
import me.qiooip.lazarus.modules.salvage.api.SalvageRandom;
import me.qiooip.lazarus.modules.salvage.api.SalvageRecipes;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import java.util.StringJoiner;

public final class SalvageService implements SalvageApi {

    private final SalvageItems items;
    private final SalvageRecipes recipes;
    private final SalvageDrops drops;
    private final SalvageRandom random;
    private final SalvageMessages messages;

    public SalvageService(
        SalvageItems items,
        SalvageRecipes recipes,
        SalvageDrops drops,
        SalvageRandom random,
        SalvageMessages messages
    ) {
        this.items = Objects.requireNonNull(items, "items");
        this.recipes = Objects.requireNonNull(recipes, "recipes");
        this.drops = Objects.requireNonNull(drops, "drops");
        this.random = Objects.requireNonNull(random, "random");
        this.messages = Objects.requireNonNull(messages, "messages");
    }

    @Override
    public void handleSalvage(Player player) {
        ItemStack handItem = player.getItemInHand();
        ItemStack recipeReference = this.items.cloneWithZeroDurability(handItem);

        List<ItemStack> ingredients = this.recipes.shapedRecipeIngredients(recipeReference);
        if(ingredients == null) return;

        this.items.removeOneItem(player);

        double salvagePercentage = (double) (handItem.getType().getMaxDurability()
            - handItem.getDurability()) / handItem.getType().getMaxDurability();

        Map<Material, Integer> toAdd = new EnumMap<>(Material.class);

        ingredients.stream().filter(Objects::nonNull).forEach(ingredient -> toAdd.put(ingredient
            .getType(), toAdd.getOrDefault(ingredient.getType(), 0) + ingredient.getAmount()));

        StringJoiner message = new StringJoiner("\n");

        toAdd.forEach((material, amount) -> {
            int roundedAmount = (int) Math.round(Math.max(1, amount * salvagePercentage));
            ItemStack itemStack = this.items.createItem(material, roundedAmount);

            this.drops.addToInventoryOrDrop(player, itemStack);

            message.add(this.messages.message(SalvageMessage.SALVAGE_INGREDIENT_FORMAT)
                .replace("<amount>", String.valueOf(itemStack.getAmount()))
                .replace("<material>", this.items.itemName(itemStack)));
        });

        this.dropRandomEnchantedBook(player, handItem, message);

        player.sendMessage(this.messages.message(SalvageMessage.SALVAGE_SALVAGED)
            .replace("<item>", this.items.itemName(handItem))
            .replace("<durability>", String.valueOf((double) Math.round(salvagePercentage * 100 * 100d) / 100d)));

        player.sendMessage(message.toString());
    }

    private void dropRandomEnchantedBook(Player player, ItemStack handItem, StringJoiner message) {
        Set<Entry<Enchantment, Integer>> enchantments = handItem.getEnchantments().entrySet();
        if(enchantments.isEmpty()) return;

        int randomEntry = this.random.nextInt(enchantments.size());
        Entry<Enchantment, Integer> enchantment = Iterables.get(enchantments, randomEntry);

        ItemStack bookItemStack = this.items.createEnchantedBook(enchantment.getKey(),
            enchantment.getValue());

        this.drops.addToInventoryOrDrop(player, bookItemStack);

        message.add(this.messages.message(SalvageMessage.SALVAGE_INGREDIENT_FORMAT)
            .replace("<amount>", "1")
            .replace("<material>", this.items.itemName(bookItemStack)));
    }
}
