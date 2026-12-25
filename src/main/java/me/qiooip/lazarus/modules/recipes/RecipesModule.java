package me.qiooip.lazarus.modules.recipes;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.recipes.api.RecipesRegistrar;
import me.qiooip.lazarus.modules.recipes.api.RecipesSettings;
import me.qiooip.lazarus.modules.recipes.api.RecipesUpdater;
import me.qiooip.lazarus.modules.recipes.bukkit.RecipesService;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;

public final class RecipesModule implements Module {

    private final RecipesService service;

    public RecipesModule(
        RecipesSettings settings,
        RecipesRegistrar registrar,
        RecipesUpdater updater,
        ListenerRegistrar listenerRegistrar
    ) {
        this.service = new RecipesService(settings, registrar, updater, listenerRegistrar);
    }

    @Override
    public String name() {
        return "recipes";
    }

    @Override
    public void start() {
        this.service.start();
    }

    @Override
    public void stop() {
        this.service.stop();
    }
}
