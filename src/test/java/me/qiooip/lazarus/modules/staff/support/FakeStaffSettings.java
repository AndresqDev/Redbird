package me.qiooip.lazarus.modules.staff.support;

import me.qiooip.lazarus.modules.staff.api.StaffItemConfig;
import me.qiooip.lazarus.modules.staff.api.StaffSettings;

import java.util.ArrayList;
import java.util.List;

public final class FakeStaffSettings implements StaffSettings {

    public boolean staffModeOnJoinEnabled;
    public boolean vanishOnJoinEnabled;
    public boolean listShowVanishedStaff;
    public String listNoStaffOnline = "NoStaff";
    public final List<StaffItemConfig> items = new ArrayList<>();
    public int staffItemsCalls;
    public RuntimeException staffItemsFailure;

    public FakeStaffSettings addItem(StaffItemConfig config) {
        this.items.add(config);
        return this;
    }

    @Override
    public boolean staffModeOnJoinEnabled() {
        return this.staffModeOnJoinEnabled;
    }

    @Override
    public boolean vanishOnJoinEnabled() {
        return this.vanishOnJoinEnabled;
    }

    @Override
    public boolean listShowVanishedStaff() {
        return this.listShowVanishedStaff;
    }

    @Override
    public String listNoStaffOnline() {
        return this.listNoStaffOnline;
    }

    @Override
    public List<StaffItemConfig> staffItems() {
        this.staffItemsCalls++;
        if(this.staffItemsFailure != null) {
            throw this.staffItemsFailure;
        }
        return new ArrayList<>(this.items);
    }
}
