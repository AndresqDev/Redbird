package me.qiooip.lazarus.modules.basecommands.support;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.EntityType;

import java.lang.reflect.Proxy;
import java.util.function.Consumer;

public final class TestBaseCommandsBlocks {

    public static Block block(World world, Material material, Location location, BlockState state) {
        return (Block) Proxy.newProxyInstance(
            Block.class.getClassLoader(),
            new Class<?>[]{Block.class},
            (proxy, method, args) -> {
                switch(method.getName()) {
                    case "getType":
                        return material;
                    case "getWorld":
                        return world;
                    case "getLocation":
                        return location == null ? null : location.clone();
                    case "getState":
                        return state;
                    case "equals":
                        return proxy == args[0];
                    case "hashCode":
                        return System.identityHashCode(proxy);
                    case "toString":
                        return "TestBlock:" + material;
                    default:
                        return TestBaseCommandsMeta.defaultValue(method.getReturnType());
                }
            });
    }

    public static BlockState creatureSpawner(EntityType initial, Consumer<EntityType> setter,
        Runnable updater) {
        final EntityType[] current = new EntityType[]{initial};
        return (BlockState) Proxy.newProxyInstance(
            BlockState.class.getClassLoader(),
            new Class<?>[]{org.bukkit.block.CreatureSpawner.class},
            (proxy, method, args) -> {
                switch(method.getName()) {
                    case "getSpawnedType":
                        return current[0];
                    case "setSpawnedType":
                        current[0] = (EntityType) args[0];
                        setter.accept(current[0]);
                        return null;
                    case "update":
                        updater.run();
                        return true;
                    case "equals":
                        return proxy == args[0];
                    case "hashCode":
                        return System.identityHashCode(proxy);
                    case "toString":
                        return "TestCreatureSpawner:" + current[0];
                    default:
                        return TestBaseCommandsMeta.defaultValue(method.getReturnType());
                }
            });
    }
}
