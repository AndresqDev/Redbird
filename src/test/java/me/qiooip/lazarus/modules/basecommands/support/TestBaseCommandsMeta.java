package me.qiooip.lazarus.modules.basecommands.support;

import org.bukkit.Material;
import org.bukkit.inventory.meta.ItemMeta;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

public final class TestBaseCommandsMeta {

    private final Material material;
    private final ItemMeta proxy;
    private String displayName;

    public TestBaseCommandsMeta(Material material) {
        this.material = material;
        this.proxy = (ItemMeta) Proxy.newProxyInstance(
            ItemMeta.class.getClassLoader(),
            new Class<?>[]{ItemMeta.class},
            (proxyInstance, method, args) -> this.invoke(proxyInstance, method, args));
    }

    public void copyFrom(ItemMeta meta) {
        if(meta != null && meta.hasDisplayName()) {
            this.displayName = meta.getDisplayName();
        }
    }

    public String getDisplayName() {
        return this.displayName;
    }

    public ItemMeta asMeta() {
        return this.proxy;
    }

    private Object invoke(Object proxyInstance, Method method, Object[] args) {
        switch(method.getName()) {
            case "setDisplayName":
                this.displayName = (String) args[0];
                return null;
            case "hasDisplayName":
                return this.displayName != null;
            case "getDisplayName":
                return this.displayName;
            case "clone":
                TestBaseCommandsMeta clone = new TestBaseCommandsMeta(this.material);
                clone.displayName = this.displayName;
                return clone.asMeta();
            case "equals":
                return proxyInstance == args[0];
            case "hashCode":
                return System.identityHashCode(proxyInstance);
            case "toString":
                return "TestBaseCommandsMeta:" + this.material + ":" + this.displayName;
            default:
                return defaultValue(method.getReturnType());
        }
    }

    public static Object defaultValue(Class<?> type) {
        if(type == boolean.class) return false;
        if(type == int.class) return 0;
        if(type == long.class) return 0L;
        if(type == double.class) return 0.0D;
        if(type == float.class) return 0.0F;
        if(type == short.class) return (short) 0;
        if(type == byte.class) return (byte) 0;
        if(type == char.class) return (char) 0;
        return null;
    }
}
