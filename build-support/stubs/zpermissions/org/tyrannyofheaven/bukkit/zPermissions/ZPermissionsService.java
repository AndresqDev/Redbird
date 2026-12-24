package org.tyrannyofheaven.bukkit.zPermissions;

import java.util.UUID;

public interface ZPermissionsService {
    String getPlayerPrimaryGroup(UUID uuid);

    String getPlayerPrefix(UUID uuid);

    String getPlayerSuffix(UUID uuid);
}
