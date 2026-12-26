package me.qiooip.lazarus.modules.subclaim.api;

import java.util.List;

public interface SubclaimMessages {

    String prefix();

    String successfullyCreated();

    String canNotDestroySign();

    String canNotDestroySubclaim();

    String canNotOpen();

    String notInOwnClaim();

    String alreadyExists();

    String mustBeLeader();

    String mustBeCoLeader();

    String mustBeCaptain();

    String notInFaction();

    String noPermission();

    List<String> commandMessage();
}
