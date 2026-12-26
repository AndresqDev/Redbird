package me.qiooip.lazarus.modules.pvp.classes;

import me.qiooip.lazarus.modules.pvp.abilities.AbilityText;
import me.qiooip.lazarus.modules.pvp.api.PvpPorts;
import me.qiooip.lazarus.modules.pvp.classes.items.BardClickableItem;
import me.qiooip.lazarus.modules.pvp.classes.items.BardHoldableItem;
import me.qiooip.lazarus.modules.pvp.classes.items.BomberTntGun;
import me.qiooip.lazarus.modules.pvp.classes.items.ClickableItem;
import me.qiooip.lazarus.modules.pvp.classes.items.MageClickableItem;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.List;

public final class PvpClassUtils {

    private PvpClassUtils() {
    }

    public static List<PotionEffect> loadPassiveEffects(PvpClass pvpClass, String value, PvpPorts ports) {
        List<PotionEffect> effects = new ArrayList<>();
        String sectionName = pvpClass.getName().toUpperCase() + "_CLASS." + value;
        ConfigurationSection section = ports.config().classes().getConfigurationSection(sectionName);

        section.getKeys(false).forEach(potion -> {
            PotionEffectType type = PotionEffectType.getByName(potion);
            if(type == null) return;

            effects.add(new PotionEffect(type, Integer.MAX_VALUE, section.getInt(potion) - 1));
        });

        return effects;
    }

    public static List<ClickableItem> loadClickableItems(PvpClass pvpClass, PvpPorts ports) {
        List<ClickableItem> clickables = new ArrayList<>();
        String sectionName = pvpClass.getName().toUpperCase() + "_CLASS.CLICKABLE_POTION_EFFECTS";
        ConfigurationSection potionSection = ports.config().classes().getConfigurationSection(sectionName);

        potionSection.getKeys(false).forEach(potion -> {
            PotionEffectType type = PotionEffectType.getByName(potion);
            if(type == null) return;

            ItemStack itemStack = ports.items().parseItem(potionSection.getString(potion + ".MATERIAL_ID"));
            if(itemStack == null) return;

            ClickableItem clickable = new ClickableItem();
            clickable.setItem(itemStack);
            clickable.setCooldown(potionSection.getInt(potion + ".COOLDOWN"));
            clickable.setPotionEffect(new PotionEffect(type, potionSection.getInt(potion + ".DURATION") * 20,
                potionSection.getInt(potion + ".LEVEL") - 1));
            clickables.add(clickable);
        });

        return clickables;
    }

    public static List<MageClickableItem> loadMageClickableItems(PvpPorts ports) {
        List<MageClickableItem> items = new ArrayList<>();
        ConfigurationSection potionSection = ports.config().classes()
            .getConfigurationSection("MAGE_CLASS.CLICKABLE_ITEMS");

        potionSection.getKeys(false).forEach(potion -> {
            ItemStack itemStack = ports.items().parseItem(potionSection.getString(potion + ".MATERIAL_ID"));
            if(itemStack == null) return;

            MageClickableItem mageItem = new MageClickableItem();
            mageItem.setCooldown(0);
            mageItem.setItem(itemStack);
            mageItem.setCooldown(potionSection.getInt(potion + ".COOLDOWN"));
            mageItem.setApplyToHimself(potionSection.getBoolean(potion + ".APPLY_TO_HIMSELF"));
            mageItem.setEnergyNeeded(potionSection.getInt(potion + ".ENERGY_NEEDED"));
            mageItem.setChatColor(AbilityText.translate(potionSection.getString(potion + ".CHAT_COLOR", "&b")));
            mageItem.setPotionEffect(new PotionEffect(PotionEffectType.getByName(potion),
                potionSection.getInt(potion + ".DURATION") * 20, potionSection.getInt(potion + ".LEVEL") - 1));
            int distance = potionSection.getInt(potion + ".DISTANCE");
            mageItem.setDistance(distance);
            mageItem.setDistanceSquared(distance * distance);
            items.add(mageItem);
        });

        return items;
    }

    public static List<BardClickableItem> loadBardClickableItems(PvpPorts ports) {
        List<BardClickableItem> items = new ArrayList<>();
        ConfigurationSection potionSection = ports.config().classes()
            .getConfigurationSection("BARD_CLASS.CLICKABLE_ITEMS");

        potionSection.getKeys(false).forEach(potion -> {
            ItemStack itemStack = ports.items().parseItem(potionSection.getString(potion + ".MATERIAL_ID"));
            if(itemStack == null) return;

            BardClickableItem bardItem = new BardClickableItem();
            bardItem.setCooldown(0);
            bardItem.setItem(itemStack);
            bardItem.setApplyToEnemy(potionSection.getBoolean(potion + ".APPLY_TO_ENEMY"));
            bardItem.setCooldown(potionSection.getInt(potion + ".COOLDOWN"));
            bardItem.setCanBardHimself(potionSection.getBoolean(potion + ".CAN_BARD_HIMSELF"));
            bardItem.setEnergyNeeded(potionSection.getInt(potion + ".ENERGY_NEEDED"));
            bardItem.setChatColor(AbilityText.translate(potionSection.getString(potion + ".CHAT_COLOR", "&b")));
            bardItem.setPotionEffect(new PotionEffect(PotionEffectType.getByName(potion),
                potionSection.getInt(potion + ".DURATION") * 20, potionSection.getInt(potion + ".LEVEL") - 1));
            int distance = potionSection.getInt(potion + ".DISTANCE");
            bardItem.setDistance(distance);
            bardItem.setDistanceSquared(distance * distance);
            items.add(bardItem);
        });

        return items;
    }

    public static List<BardHoldableItem> loadBardHoldableItems(PvpPorts ports) {
        List<BardHoldableItem> items = new ArrayList<>();
        ConfigurationSection potionSection = ports.config().classes()
            .getConfigurationSection("BARD_CLASS.HOLDABLE_ITEMS");

        potionSection.getKeys(false).forEach(potion -> {
            ItemStack itemStack = ports.items().parseItem(potionSection.getString(potion + ".MATERIAL_ID"));
            if(itemStack == null) return;

            BardHoldableItem bardItem = new BardHoldableItem();
            bardItem.setCooldown(0);
            bardItem.setItem(itemStack);
            bardItem.setCanBardHimself(potionSection.getBoolean(potion + ".CAN_BARD_HIMSELF"));
            bardItem.setPotionEffect(new PotionEffect(PotionEffectType.getByName(potion),
                potionSection.getInt(potion + ".DURATION") * 20, potionSection.getInt(potion + ".LEVEL") - 1));
            int distance = potionSection.getInt(potion + ".DISTANCE");
            bardItem.setDistanceSquared(distance * distance);
            items.add(bardItem);
        });

        return items;
    }

    public static BomberTntGun loadBomberTntGun(PvpPorts ports) {
        ConfigurationSection section = ports.config().classes().getConfigurationSection("BOMBER_CLASS.TNT_GUN");
        ItemStack itemStack = ports.items().parseItem(section.getString("MATERIAL_ID"));

        if(itemStack == null) {
            ports.server().log("&cBomber TNT gun failed to load!");
            return null;
        }

        return new BomberTntGun()
            .setItem(itemStack)
            .setCooldown(section.getInt("COOLDOWN"))
            .setFuseTicks(section.getInt("FUSE_TICKS"))
            .setTntVelocity(section.getDouble("TNT_VELOCITY"))
            .setKbMaxY(section.getDouble("KNOCKBACK.MAX_Y_VELOCITY"))
            .setKbYMultiplier(section.getDouble("KNOCKBACK.Y_MULTIPLIER"));
    }
}
