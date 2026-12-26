package me.qiooip.lazarus.modules.topcommands.support;

import me.qiooip.lazarus.modules.topcommands.api.TopCommandsConfig;

public final class FakeTopCommandsConfig implements TopCommandsConfig {

    public boolean listShowVanishedStaff;
    public String listNoStaffOnline = "NoStaff";
    public int reportCooldown = 60;
    public int requestCooldown = 60;
    public int listShowCalls;
    public int noStaffCalls;

    @Override
    public boolean listShowVanishedStaff() {
        this.listShowCalls++;
        return this.listShowVanishedStaff;
    }

    @Override
    public String listNoStaffOnline() {
        this.noStaffCalls++;
        return this.listNoStaffOnline;
    }

    @Override
    public int reportCooldown() {
        return this.reportCooldown;
    }

    @Override
    public int requestCooldown() {
        return this.requestCooldown;
    }
}
