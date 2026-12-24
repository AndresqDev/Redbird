package me.qiooip.lazarus.modules.kits.bukkit;

import me.qiooip.lazarus.modules.kits.domain.KitType;
import me.qiooip.lazarus.modules.kits.storage.KitItemCodec;
import me.qiooip.lazarus.modules.kits.storage.KitRecord;

public final class KitDataMapper {

    private final KitItemCodec codec;

    public KitDataMapper(KitItemCodec codec) {
        this.codec = codec;
    }

    public KitData fromRecord(KitRecord record) {
        KitType kitType = KitType.fromName(record.getType());
        if (kitType == null) return null;

        KitData kit = new KitData();
        kit.setType(kitType);
        kit.setName(record.getName());
        kit.setDelay(record.getDelay());
        kit.setPermission("lazarus.kit." + record.getName());
        kit.setContents(this.codec.fromBase64(record.getContents()));
        kit.setArmor(this.codec.fromBase64(record.getArmor()));
        return kit;
    }

    public KitRecord toRecord(KitData kit) {
        return new KitRecord(kit.getName(), kit.getType().name(), kit.getDelay(),
            this.codec.toBase64(kit.getContents()), this.codec.toBase64(kit.getArmor()));
    }
}
