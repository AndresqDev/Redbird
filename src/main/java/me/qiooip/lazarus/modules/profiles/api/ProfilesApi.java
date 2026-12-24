package me.qiooip.lazarus.modules.profiles.api;

import me.qiooip.lazarus.userdata.Userdata;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.UUID;

public interface ProfilesApi {

    Userdata getUserdata(Player player);

    Userdata getUserdata(UUID uuid);

    Userdata getUserdata(OfflinePlayer player);

    void saveUserdata(UUID uuid, boolean remove);

    void saveUserdata(Userdata userdata);

    void deleteAllUserdata();
}
