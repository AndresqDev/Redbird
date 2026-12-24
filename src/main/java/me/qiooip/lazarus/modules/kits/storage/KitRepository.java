package me.qiooip.lazarus.modules.kits.storage;

import java.util.List;

public interface KitRepository {

    List<KitRecord> load();

    void saveAll(List<KitRecord> kits);

    void remove(String name);
}
