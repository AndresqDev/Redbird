package me.qiooip.lazarus.modules.mapkit.support;

import me.qiooip.lazarus.modules.mapkit.api.MapkitCodec;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class FakeMapkitCodec implements MapkitCodec {

    public ItemStack[] decoded;
    public String encoded = "encoded";
    public final List<String> decodeInputs = new ArrayList<>();
    public final List<ItemStack[]> encodeInputs = new ArrayList<>();
    public RuntimeException decodeFailure;
    public RuntimeException encodeFailure;

    @Override
    public ItemStack[] decode(String data) {
        this.decodeInputs.add(data);
        if(this.decodeFailure != null) {
            throw this.decodeFailure;
        }
        return this.decoded;
    }

    @Override
    public String encode(ItemStack[] contents) {
        this.encodeInputs.add(contents);
        if(this.encodeFailure != null) {
            throw this.encodeFailure;
        }
        return this.encoded;
    }
}
