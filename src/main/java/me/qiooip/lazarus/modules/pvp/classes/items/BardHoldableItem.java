package me.qiooip.lazarus.modules.pvp.classes.items;

public class BardHoldableItem extends ClickableItem {

    private int distanceSquared;
    private boolean canBardHimself;

    public int getDistanceSquared() { return this.distanceSquared; }
    public void setDistanceSquared(int distanceSquared) { this.distanceSquared = distanceSquared; }
    public boolean isCanBardHimself() { return this.canBardHimself; }
    public void setCanBardHimself(boolean canBardHimself) { this.canBardHimself = canBardHimself; }
}
