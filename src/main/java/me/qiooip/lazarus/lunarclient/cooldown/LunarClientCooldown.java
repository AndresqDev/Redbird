package me.qiooip.lazarus.lunarclient.cooldown;

import com.lunarclient.bukkitapi.cooldown.LCCooldown;
import org.bukkit.Material;

import java.util.concurrent.TimeUnit;

public class LunarClientCooldown {

    private String name;
    private Material material;

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Material getMaterial() {
        return this.material;
    }

    public void setMaterial(Material material) {
        this.material = material;
    }

    public LCCooldown createCooldown(int duration) {
        return new LCCooldown(this.name, duration, TimeUnit.SECONDS, this.material);
    }

    public LCCooldown clearCooldown() {
        return new LCCooldown(this.name, 1, TimeUnit.SECONDS, this.material);
    }
}
