package me.qiooip.lazarus.modules.disabledblocks.support;

import me.qiooip.lazarus.modules.disabledblocks.api.DisabledBlocksSettings;
import org.bukkit.Material;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class FakeDisabledBlocksSettings implements DisabledBlocksSettings {

    public final Set<Material> disabled = new HashSet<>();
    public final List<Material> checked = new ArrayList<>();

    @Override
    public boolean isDisabled(Material material) {
        this.checked.add(material);
        return this.disabled.contains(material);
    }
}
