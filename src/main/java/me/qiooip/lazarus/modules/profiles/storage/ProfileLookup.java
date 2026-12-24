package me.qiooip.lazarus.modules.profiles.storage;

import me.qiooip.lazarus.userdata.Userdata;

public final class ProfileLookup {

    private static final ProfileLookup MISSING = new ProfileLookup(ProfileLookupStatus.MISSING, null);
    private static final ProfileLookup UNREADABLE = new ProfileLookup(ProfileLookupStatus.UNREADABLE, null);

    private final ProfileLookupStatus status;
    private final Userdata userdata;

    private ProfileLookup(ProfileLookupStatus status, Userdata userdata) {
        this.status = status;
        this.userdata = userdata;
    }

    public static ProfileLookup missing() {
        return MISSING;
    }

    public static ProfileLookup unreadable() {
        return UNREADABLE;
    }

    public static ProfileLookup read(Userdata userdata) {
        return new ProfileLookup(ProfileLookupStatus.READ, userdata);
    }

    public ProfileLookupStatus getStatus() {
        return this.status;
    }

    public Userdata getUserdata() {
        return this.userdata;
    }
}
