package me.qiooip.lazarus.testsupport;

import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.inventory.ItemStack;

import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

public final class TestProjectile {

    private final Object proxy;
    private final AtomicInteger removeCalls;
    private final Set<String> metadata;
    private Location location;

    private TestProjectile(Class<?> type, EntityType entityType, Object shooter, ItemStack item, Set<String> metadata) {
        this.removeCalls = new AtomicInteger();
        this.metadata = metadata;
        UUID uuid = UUID.randomUUID();
        Object[] reference = new Object[1];
        this.proxy = Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] { type },
            (instance, method, args) -> {
                String name = method.getName();
                if(name.equals("getType")) return entityType;
                if(name.equals("getShooter")) return shooter;
                if(name.equals("getLocation")) return this.location;
                if(name.equals("getItem")) return item;
                if(name.equals("hasMetadata")) return this.metadata.contains(args[0]);
                if(name.equals("getUniqueId")) return uuid;
                if(name.equals("remove")) {
                    this.removeCalls.incrementAndGet();
                    return null;
                }
                if(name.equals("equals")) return reference[0] == args[0];
                if(name.equals("hashCode")) return System.identityHashCode(reference[0]);
                if(name.equals("toString")) return "TestProjectile";
                Class<?> returnType = method.getReturnType();
                if(!returnType.isPrimitive()) return null;
                if(returnType == boolean.class) return false;
                if(returnType == char.class) return (char) 0;
                if(returnType == byte.class) return (byte) 0;
                if(returnType == short.class) return (short) 0;
                if(returnType == int.class) return 0;
                if(returnType == long.class) return 0L;
                if(returnType == float.class) return 0F;
                return 0D;
            });
        reference[0] = this.proxy;
    }

    public static TestProjectile create(EntityType entityType, Object shooter) {
        return new TestProjectile(Projectile.class, entityType, shooter, null, new HashSet<>());
    }

    public static TestProjectile thrownPotion(ItemStack item, Object shooter) {
        return new TestProjectile(ThrownPotion.class, EntityType.SPLASH_POTION, shooter, item, new HashSet<>());
    }

    public TestProjectile metadata(String... keys) {
        this.metadata.addAll(Arrays.asList(keys));
        return this;
    }

    public TestProjectile location(Location location) {
        this.location = location;
        return this;
    }

    public Projectile projectile() {
        return (Projectile) this.proxy;
    }

    public ThrownPotion thrownPotion() {
        return (ThrownPotion) this.proxy;
    }

    public int removeCalls() {
        return this.removeCalls.get();
    }
}
