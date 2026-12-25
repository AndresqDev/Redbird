package me.qiooip.lazarus.modules.recipes.bukkit;

import me.qiooip.lazarus.modules.recipes.api.RecipesRegistrar;
import me.qiooip.lazarus.modules.recipes.api.RecipesSettings;
import me.qiooip.lazarus.modules.recipes.api.RecipesUpdater;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.CraftItemEvent;

import java.util.Arrays;
import java.util.Objects;

public final class RecipesService implements Listener {

    private final RecipesSettings settings;
    private final RecipesRegistrar registrar;
    private final RecipesUpdater updater;
    private final ListenerRegistrar listenerRegistrar;
    private boolean listenerRegistered;

    public RecipesService(
        RecipesSettings settings,
        RecipesRegistrar registrar,
        RecipesUpdater updater,
        ListenerRegistrar listenerRegistrar
    ) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.registrar = Objects.requireNonNull(registrar, "registrar");
        this.updater = Objects.requireNonNull(updater, "updater");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
    }

    public void start() {
        this.registerChainArmorRecipes();
        this.registerGlisteringMelonRecipe();
        this.listenerRegistrar.register(this);
        this.listenerRegistered = true;
    }

    public void stop() {
        if(this.listenerRegistered) {
            this.listenerRegistrar.unregister(this);
            this.listenerRegistered = false;
        }
    }

    private void registerChainArmorRecipes() {
        if(!this.settings.chainArmorRecipeEnabled()) return;

        Material material = this.settings.chainArmorMaterial();

        this.registrar.registerShaped(Material.CHAINMAIL_HELMET, 1,
            new String[]{"AAA", "A A", "   "}, 'A', material);
        this.registrar.registerShaped(Material.CHAINMAIL_CHESTPLATE, 1,
            new String[]{"A A", "AAA", "AAA"}, 'A', material);
        this.registrar.registerShaped(Material.CHAINMAIL_LEGGINGS, 1,
            new String[]{"AAA", "A A", "A A"}, 'A', material);
        this.registrar.registerShaped(Material.CHAINMAIL_BOOTS, 1,
            new String[]{"   ", "A A", "A A"}, 'A', material);
    }

    private void registerGlisteringMelonRecipe() {
        if(!this.settings.glisteringMelonEasyCrafting()) return;

        this.registrar.registerShapeless(Material.SPECKLED_MELON, 1,
            Arrays.asList(Material.MELON, Material.GOLD_NUGGET));
    }

    @EventHandler(ignoreCancelled = true)
    public void onCraftItem(CraftItemEvent event) {
        if(!(event.getWhoClicked() instanceof Player)) return;
        if(event.getRecipe().getResult().getType() != Material.SPECKLED_MELON) return;

        Player player = (Player) event.getWhoClicked();
        this.updater.updateInventory(player);
    }
}
