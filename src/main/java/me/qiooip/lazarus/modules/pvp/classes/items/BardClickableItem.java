package me.qiooip.lazarus.modules.pvp.classes.items;

public class BardClickableItem extends ClickableItem {

    private int energyNeeded;
    private int distance;
    private int distanceSquared;
    private int cooldown;
    private boolean canBardHimself;
    private boolean applyToEnemy;
    private String chatColor;

    public int getEnergyNeeded() { return this.energyNeeded; }
    public void setEnergyNeeded(int energyNeeded) { this.energyNeeded = energyNeeded; }
    public int getDistance() { return this.distance; }
    public void setDistance(int distance) { this.distance = distance; }
    public int getDistanceSquared() { return this.distanceSquared; }
    public void setDistanceSquared(int distanceSquared) { this.distanceSquared = distanceSquared; }
    @Override public int getCooldown() { return this.cooldown; }
    @Override public void setCooldown(int cooldown) { this.cooldown = cooldown; }
    public boolean isCanBardHimself() { return this.canBardHimself; }
    public void setCanBardHimself(boolean canBardHimself) { this.canBardHimself = canBardHimself; }
    public boolean isApplyToEnemy() { return this.applyToEnemy; }
    public void setApplyToEnemy(boolean applyToEnemy) { this.applyToEnemy = applyToEnemy; }
    public String getChatColor() { return this.chatColor; }
    public void setChatColor(String chatColor) { this.chatColor = chatColor; }
}
