package me.qiooip.lazarus.modules.subclaim.support;

import me.qiooip.lazarus.modules.subclaim.api.SubclaimMessages;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class FakeSubclaimMessages implements SubclaimMessages {

    public String prefix = "P";
    public String created = "created <player> <x> <y> <z>";
    public String noDestroySign = "NO_DESTROY_SIGN";
    public String noDestroySubclaim = "NO_DESTROY_SUBCLAIM";
    public String noOpen = "NO_OPEN";
    public String notOwnClaim = "NOT_OWN";
    public String exists = "EXISTS";
    public String mustLeader = "MUST_LEADER";
    public String mustCoLeader = "MUST_CO_LEADER";
    public String mustCaptain = "MUST_CAPTAIN";
    public String notInFaction = "NOT_FACTION";
    public String noPermission = "NO_PERM";
    public List<String> command = new ArrayList<>(Arrays.asList("c1", "c2"));

    @Override public String prefix() { return this.prefix; }
    @Override public String successfullyCreated() { return this.created; }
    @Override public String canNotDestroySign() { return this.noDestroySign; }
    @Override public String canNotDestroySubclaim() { return this.noDestroySubclaim; }
    @Override public String canNotOpen() { return this.noOpen; }
    @Override public String notInOwnClaim() { return this.notOwnClaim; }
    @Override public String alreadyExists() { return this.exists; }
    @Override public String mustBeLeader() { return this.mustLeader; }
    @Override public String mustBeCoLeader() { return this.mustCoLeader; }
    @Override public String mustBeCaptain() { return this.mustCaptain; }
    @Override public String notInFaction() { return this.notInFaction; }
    @Override public String noPermission() { return this.noPermission; }
    @Override public List<String> commandMessage() { return this.command; }
}
