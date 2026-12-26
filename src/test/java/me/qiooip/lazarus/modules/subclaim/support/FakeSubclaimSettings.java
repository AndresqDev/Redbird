package me.qiooip.lazarus.modules.subclaim.support;

import me.qiooip.lazarus.modules.subclaim.api.SubclaimSettings;

public final class FakeSubclaimSettings implements SubclaimSettings {

    public String title = "[Subclaim]";
    public String leader = "Leader";
    public String coLeaders = "CoLeaders";
    public String captains = "Captains";

    @Override
    public String signTitle() {
        return this.title;
    }

    @Override
    public String leaderOnly() {
        return this.leader;
    }

    @Override
    public String coLeadersOnly() {
        return this.coLeaders;
    }

    @Override
    public String captainsOnly() {
        return this.captains;
    }
}
