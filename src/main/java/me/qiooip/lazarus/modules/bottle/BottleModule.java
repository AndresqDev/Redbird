package me.qiooip.lazarus.modules.bottle;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.bottle.api.BottleApi;
import me.qiooip.lazarus.modules.bottle.api.BottleFilling;
import me.qiooip.lazarus.modules.bottle.api.BottleFormatter;
import me.qiooip.lazarus.modules.bottle.api.BottleItems;
import me.qiooip.lazarus.modules.bottle.api.BottleMessages;
import me.qiooip.lazarus.modules.bottle.api.BottleSettings;
import me.qiooip.lazarus.modules.bottle.bukkit.BottleService;
import me.qiooip.lazarus.modules.bottle.bukkit.command.BottleCommandHandler;
import me.qiooip.lazarus.modules.bottle.bukkit.command.FillBottleCommandHandler;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Collections;
import java.util.Objects;

public final class BottleModule implements Module, BottleApi {

    private final BottleService service;
    private final BottleMessages messages;
    private final BottleItems items;
    private final BottleFormatter formatter;
    private final BottleFilling filling;
    private final CommandRegistrar commandRegistrar;

    public BottleModule(
        BottleSettings settings,
        BottleMessages messages,
        BottleItems items,
        BottleFormatter formatter,
        BottleFilling filling,
        ListenerRegistrar listenerRegistrar,
        CommandRegistrar commandRegistrar
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.items = Objects.requireNonNull(items, "items");
        this.formatter = Objects.requireNonNull(formatter, "formatter");
        this.filling = Objects.requireNonNull(filling, "filling");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
        this.service = new BottleService(settings, messages, items, listenerRegistrar);
    }

    @Override
    public String name() {
        return "bottle";
    }

    @Override
    public void start() {
        this.service.start();
        this.commandRegistrar.register("bottle", Collections.emptyList(),
            new BottleCommandHandler(this, this.messages, this.items, this.formatter));
        this.commandRegistrar.register("fillbottle", Collections.emptyList(),
            new FillBottleCommandHandler(this, this.messages));
    }

    @Override
    public void stop() {
        this.service.stop();
    }

    @Override
    public ItemStack getBottle(Player player, int level) {
        return this.service.getBottle(player, level);
    }

    @Override
    public void fillWaterBottles(Player player) {
        this.filling.fillWaterBottles(player);
    }
}
