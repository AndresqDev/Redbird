package me.qiooip.lazarus.modules.pvp.classes.items;

public class MageClickableItem extends ClickableItem {

    private int energyNeeded;
    private int distance;
    private int distanceSquared;
    private int cooldown;
    private boolean applyToHimself;
    private String chatColor;

    public int getEnergyNeeded() { return this.energyNeeded; }
    public void setEnergyNeeded(int energyNeeded) { this.energyNeeded = energyNeeded; }
    public int getDistance() { return this.distance; }
    public void setDistance(int distance) { this.distance = distance; }
    public int getDistanceSquared() { return this.distanceSquared; }
    public void setDistanceSquared(int distanceSquared) { this.distanceSquared = distanceSquared; }
    @Override public int getCooldown() { return this.cooldown; }
    @Override public void setCooldown(int cooldown) { this.cooldown = cooldown; }
    public boolean isApplyToHimself() { return this.applyToHimself; }
    public void setApplyToHimself(boolean applyToHimself) { this.applyToHimself = applyToHimself; }
    public String getChatColor() { return this.chatColor; }
    public void setChatColor(String chatColor) { this.chatColor = chatColor; }
}
