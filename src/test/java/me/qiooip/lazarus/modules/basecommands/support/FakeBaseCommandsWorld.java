package me.qiooip.lazarus.modules.basecommands.support;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

public final class FakeBaseCommandsWorld {

    public String name;
    public World.Environment environment = World.Environment.NORMAL;
    public long time;
    public int setTimeCalls;
    public final List<Entity> entities = new ArrayList<>();
    public Location highestLocation;
    public final List<Location> droppedLocations = new ArrayList<>();
    public final List<ItemStack> droppedItems = new ArrayList<>();
    private World world;

    public FakeBaseCommandsWorld(String name) {
        this.name = name;
    }

    public World asWorld() {
        if(this.world == null) {
            this.world = (World) Proxy.newProxyInstance(
                World.class.getClassLoader(),
                new Class<?>[]{World.class},
                (proxy, method, args) -> {
                    switch(method.getName()) {
                        case "getName":
                            return this.name;
                        case "getEnvironment":
                            return this.environment;
                        case "setTime":
                            this.time = (Long) args[0];
                            this.setTimeCalls++;
                            return null;
                        case "getEntities":
                            return new ArrayList<>(this.entities);
                        case "getHighestBlockAt":
                            return this.highestBlock();
                        case "dropItemNaturally":
                            this.droppedLocations.add((Location) args[0]);
                            this.droppedItems.add((ItemStack) args[1]);
                            return null;
                        case "equals":
                            return proxy == args[0];
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "toString":
                            return "FakeWorld:" + this.name;
                        default:
                            return TestBaseCommandsMeta.defaultValue(method.getReturnType());
                    }
                });
        }
        return this.world;
    }

    private Block highestBlock() {
        Location blockLocation = this.highestLocation == null
            ? new Location(this.asWorld(), 0.0D, 64.0D, 0.0D)
            : new Location(this.asWorld(), this.highestLocation.getX(),
                this.highestLocation.getY(), this.highestLocation.getZ());
        return TestBaseCommandsBlocks.block(this.asWorld(), Material.STONE, blockLocation, null);
    }
}
